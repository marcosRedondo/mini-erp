package com.mrm.minierp.utils

import org.apache.pdfbox.Loader
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.printing.PDFPageable
import org.apache.pdfbox.rendering.ImageType
import org.apache.pdfbox.rendering.PDFRenderer
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Cursor
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.Font
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.event.MouseWheelEvent
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.awt.image.BufferedImage
import java.awt.print.PrinterJob
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import javax.imageio.ImageIO
import javax.swing.BorderFactory
import javax.swing.Box
import javax.swing.BoxLayout
import javax.swing.JButton
import javax.swing.JFileChooser
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JSeparator
import javax.swing.SwingConstants
import javax.swing.SwingUtilities
import javax.swing.filechooser.FileNameExtensionFilter

object PdfViewerWindow {

    private val bgCanvas = Color(0x52, 0x56, 0x59)
    private val toolbarBg = Color(0xFF, 0xFF, 0xFF)
    private val borderColor = Color(0xE2, 0xDD, 0xD4)
    private val accentAmber = Color(0xB8, 0x5D, 0x19)
    private val primaryGraphite = Color(0x2B, 0x30, 0x3A)
    private val mutedText = Color(0x55, 0x5D, 0x6B)

    fun show(title: String, suggestedFileName: String, pdfBytes: ByteArray) {
        SwingUtilities.invokeLater {
            try {
                createAndShow(title, suggestedFileName, pdfBytes)
            } catch (e: Exception) {
                JOptionPane.showMessageDialog(
                    null,
                    "No se pudo abrir el visor de PDF:\n${e.message}",
                    "Error al abrir PDF",
                    JOptionPane.ERROR_MESSAGE
                )
            }
        }
    }

    private fun createAndShow(title: String, suggestedFileName: String, pdfBytes: ByteArray) {
        val document: PDDocument = Loader.loadPDF(pdfBytes)
        val renderer = PDFRenderer(document)
        val pageCount = document.numberOfPages.coerceAtLeast(1)
        val pdfLock = Any()
        var isClosed = false
        var currentZoom = 1.0f
        val minZoom = 0.5f
        val maxZoom = 2.5f
        val renderGeneration = AtomicInteger(0)
        val executor = Executors.newSingleThreadExecutor { r ->
            Thread(r, "MiniErp-PdfViewer").apply { isDaemon = true }
        }

        val frame = JFrame("MiniErp — $title").apply {
            defaultCloseOperation = JFrame.DISPOSE_ON_CLOSE
            minimumSize = Dimension(680, 520)
            size = Dimension(960, 820)
            setLocationRelativeTo(null)
            try {
                val iconStream = PdfViewerWindow::class.java.getResourceAsStream("/logo.png")
                if (iconStream != null) {
                    iconStream.use { iconImage = ImageIO.read(it) }
                }
            } catch (_: Exception) {
            }
        }

        // Contenedor vertical de páginas
        val pagesContainer = object : JPanel() {
            init {
                layout = BoxLayout(this, BoxLayout.Y_AXIS)
                background = bgCanvas
                border = BorderFactory.createEmptyBorder(20, 20, 24, 20)
            }
        }
        val pagePanels = mutableListOf<PdfPagePanel>()

        val scrollPane = JScrollPane(pagesContainer).apply {
            border = BorderFactory.createEmptyBorder()
            viewport.background = bgCanvas
            verticalScrollBar.unitIncrement = 24
            horizontalScrollBar.unitIncrement = 24
        }

        // Controles de la barra superior
        val zoomLabel = JLabel("100%").apply {
            font = Font("SansSerif", Font.BOLD, 12)
            foreground = primaryGraphite
            horizontalAlignment = SwingConstants.CENTER
            preferredSize = Dimension(48, 28)
        }
        val pageLabel = JLabel("Página 1 / $pageCount").apply {
            font = Font("SansSerif", Font.PLAIN, 12)
            foreground = mutedText
            border = BorderFactory.createEmptyBorder(0, 6, 0, 6)
        }

        fun updateCurrentPageLabel() {
            if (pagePanels.isEmpty()) return
            val viewRect = scrollPane.viewport.viewRect
            val viewCenterY = viewRect.y + viewRect.height / 3
            var currentPage = 1
            for ((idx, panel) in pagePanels.withIndex()) {
                val top = panel.y
                val bottom = top + panel.height
                if (viewCenterY in top..bottom) {
                    currentPage = idx + 1
                    break
                } else if (top > viewCenterY) {
                    currentPage = (idx).coerceAtLeast(1)
                    break
                } else {
                    currentPage = idx + 1
                }
            }
            pageLabel.text = "Página $currentPage / $pageCount"
        }

        fun scrollToPage(index: Int) {
            val safeIdx = index.coerceIn(0, pagePanels.lastIndex)
            if (pagePanels.isEmpty()) return
            val panel = pagePanels[safeIdx]
            scrollPane.viewport.viewPosition = java.awt.Point(
                scrollPane.viewport.viewPosition.x,
                (panel.y - 16).coerceAtLeast(0)
            )
            pageLabel.text = "Página ${safeIdx + 1} / $pageCount"
        }

        fun currentPageIndex(): Int {
            val viewCenterY = scrollPane.viewport.viewRect.y + scrollPane.viewport.viewRect.height / 3
            for ((idx, panel) in pagePanels.withIndex()) {
                if (viewCenterY <= panel.y + panel.height) return idx
            }
            return (pageCount - 1).coerceAtLeast(0)
        }

        fun renderPages(zoom: Float) {
            currentZoom = zoom.coerceIn(minZoom, maxZoom)
            zoomLabel.text = "${(currentZoom * 100).toInt()}%"
            val gen = renderGeneration.incrementAndGet()
            val dpi = (110f * currentZoom).coerceIn(55f, 260f)

            executor.submit {
                val rendered = mutableListOf<BufferedImage>()
                synchronized(pdfLock) {
                    if (isClosed) return@submit
                    for (i in 0 until document.numberOfPages) {
                        if (gen != renderGeneration.get() || isClosed) return@submit
                        val img = renderer.renderImageWithDPI(i, dpi, ImageType.RGB)
                        rendered.add(img)
                    }
                }
                SwingUtilities.invokeLater {
                    if (gen != renderGeneration.get() || isClosed) return@invokeLater
                    val oldScrollY = scrollPane.viewport.viewPosition.y
                    pagesContainer.removeAll()
                    pagePanels.clear()
                    rendered.forEachIndexed { idx, img ->
                        val pagePanel = PdfPagePanel(img).apply {
                            alignmentX = java.awt.Component.CENTER_ALIGNMENT
                        }
                        pagePanels.add(pagePanel)
                        pagesContainer.add(pagePanel)
                        if (idx < rendered.lastIndex) {
                            pagesContainer.add(Box.createVerticalStrut(18))
                        }
                    }
                    pagesContainer.revalidate()
                    pagesContainer.repaint()
                    SwingUtilities.invokeLater {
                        val maxY = (pagesContainer.height - scrollPane.viewport.height).coerceAtLeast(0)
                        scrollPane.viewport.viewPosition = java.awt.Point(0, oldScrollY.coerceIn(0, maxY))
                        updateCurrentPageLabel()
                    }
                }
            }
        }

        fun fitToWidth() {
            val availableWidth = (scrollPane.viewport.width - 72).coerceAtLeast(300)
            val firstPagePtWidth = synchronized(pdfLock) {
                if (isClosed) return
                document.getPage(0).mediaBox.width
            }
            // A 110 DPI, 1 pt = 110 / 72 px
            val basePxWidth = firstPagePtWidth * (110f / 72f)
            if (basePxWidth > 0f) {
                renderPages(availableWidth / basePxWidth)
            }
        }

        fun styleButton(text: String, isPrimary: Boolean = false, toolTip: String? = null): JButton {
            val baseBg = if (isPrimary) primaryGraphite else Color(0xF7, 0xF5, 0xF1)
            val hoverBg = if (isPrimary) Color(0x3B, 0x42, 0x50) else Color(0xEC, 0xE8, 0xE1)
            val pressBg = if (isPrimary) Color(0x1F, 0x24, 0x2D) else Color(0xE2, 0xDD, 0xD4)
            val disabledBg = if (isPrimary) Color(0x9E, 0xA3, 0xAC) else Color(0xF3, 0xF1, 0xED)
            val strokeColor = if (isPrimary) primaryGraphite else borderColor

            return object : JButton(text) {
                init {
                    font = Font("SansSerif", if (isPrimary) Font.BOLD else Font.PLAIN, 12)
                    foreground = if (isPrimary) Color.WHITE else primaryGraphite
                    isFocusPainted = false
                    isBorderPainted = false
                    isContentAreaFilled = false
                    isOpaque = false
                    isRolloverEnabled = true
                    cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    border = if (isPrimary) {
                        BorderFactory.createEmptyBorder(7, 16, 7, 16)
                    } else {
                        BorderFactory.createEmptyBorder(6, 11, 6, 11)
                    }
                    toolTipText = toolTip
                }

                override fun paintComponent(g: Graphics) {
                    val g2 = g.create() as Graphics2D
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
                    val bg = when {
                        !isEnabled -> disabledBg
                        model.isPressed -> pressBg
                        model.isRollover -> hoverBg
                        else -> baseBg
                    }
                    g2.color = bg
                    g2.fillRoundRect(0, 0, width - 1, height - 1, 8, 8)
                    if (!isPrimary) {
                        g2.color = strokeColor
                        g2.drawRoundRect(0, 0, width - 1, height - 1, 8, 8)
                    }
                    g2.dispose()
                    super.paintComponent(g)
                }
            }
        }

        val btnZoomOut = styleButton("−", toolTip = "Alejar (Ctrl + rueda)").apply {
            addActionListener { renderPages(currentZoom - 0.15f) }
        }
        val btnZoomIn = styleButton("+", toolTip = "Acercar (Ctrl + rueda)").apply {
            addActionListener { renderPages(currentZoom + 0.15f) }
        }
        val btnFit = styleButton("Ajustar", toolTip = "Ajustar al ancho de la ventana").apply {
            addActionListener { fitToWidth() }
        }
        val btnPrev = styleButton("◀", toolTip = "Página anterior").apply {
            addActionListener { scrollToPage(currentPageIndex() - 1) }
        }
        val btnNext = styleButton("▶", toolTip = "Página siguiente").apply {
            addActionListener { scrollToPage(currentPageIndex() + 1) }
        }

        val btnPrint = styleButton("Imprimir", isPrimary = true, toolTip = "Imprimir documento").apply {
            addActionListener {
                isEnabled = false
                executor.submit {
                    try {
                        val job = PrinterJob.getPrinterJob()
                        job.jobName = title
                        val shouldPrint = synchronized(pdfLock) {
                            if (isClosed) false else {
                                job.setPageable(PDFPageable(document))
                                job.printDialog()
                            }
                        }
                        if (shouldPrint) {
                            synchronized(pdfLock) {
                                if (!isClosed) job.print()
                            }
                        }
                    } catch (e: Exception) {
                        SwingUtilities.invokeLater {
                            JOptionPane.showMessageDialog(
                                frame,
                                "No se pudo imprimir el documento:\n${e.message}",
                                "Error de impresión",
                                JOptionPane.ERROR_MESSAGE
                            )
                        }
                    } finally {
                        SwingUtilities.invokeLater { isEnabled = true }
                    }
                }
            }
        }

        val btnSave = styleButton("Guardar PDF...", toolTip = "Guardar una copia en el equipo").apply {
            addActionListener {
                val chooser = JFileChooser().apply {
                    dialogTitle = "Guardar PDF"
                    selectedFile = File(suggestedFileName)
                    fileFilter = FileNameExtensionFilter("Documentos PDF (*.pdf)", "pdf")
                }
                if (chooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
                    var target = chooser.selectedFile
                    if (!target.name.lowercase().endsWith(".pdf")) {
                        target = File(target.parentFile, "${target.name}.pdf")
                    }
                    try {
                        target.writeBytes(pdfBytes)
                    } catch (e: Exception) {
                        JOptionPane.showMessageDialog(
                            frame,
                            "No se pudo guardar el archivo:\n${e.message}",
                            "Error al guardar",
                            JOptionPane.ERROR_MESSAGE
                        )
                    }
                }
            }
        }

        val btnClose = styleButton("Cerrar").apply {
            addActionListener { frame.dispose() }
        }

        // Construir barra superior con línea superior ámbar de marca
        val leftControls = JPanel(FlowLayout(FlowLayout.LEFT, 6, 8)).apply {
            background = toolbarBg
            add(btnZoomOut)
            add(zoomLabel)
            add(btnZoomIn)
            add(btnFit)
            add(Box.createHorizontalStrut(8))
            add(JSeparator(SwingConstants.VERTICAL).apply {
                preferredSize = Dimension(1, 22)
                foreground = borderColor
            })
            add(Box.createHorizontalStrut(4))
            add(btnPrev)
            add(pageLabel)
            add(btnNext)
        }

        val rightControls = JPanel(FlowLayout(FlowLayout.RIGHT, 8, 8)).apply {
            background = toolbarBg
            add(btnSave)
            add(btnPrint)
            add(btnClose)
        }

        val toolbar = JPanel(BorderLayout()).apply {
            background = toolbarBg
            border = BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accentAmber),
                BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor)
            )
            add(leftControls, BorderLayout.WEST)
            add(rightControls, BorderLayout.EAST)
        }

        scrollPane.viewport.addChangeListener { updateCurrentPageLabel() }
        scrollPane.addMouseWheelListener { e: MouseWheelEvent ->
            if (e.isControlDown) {
                e.consume()
                val delta = if (e.wheelRotation < 0) 0.15f else -0.15f
                renderPages(currentZoom + delta)
            }
        }

        frame.contentPane.layout = BorderLayout()
        frame.contentPane.add(toolbar, BorderLayout.NORTH)
        frame.contentPane.add(scrollPane, BorderLayout.CENTER)

        frame.addWindowListener(object : WindowAdapter() {
            override fun windowClosed(e: WindowEvent?) {
                synchronized(pdfLock) {
                    isClosed = true
                    try {
                        document.close()
                    } catch (_: Exception) {
                    }
                }
                executor.shutdownNow()
            }
        })

        frame.isVisible = true
        SwingUtilities.invokeLater { fitToWidth() }
    }

    private class PdfPagePanel(private val image: BufferedImage) : JPanel() {
        private val shadowOffset = 4

        init {
            isOpaque = false
            val dim = Dimension(image.width + shadowOffset, image.height + shadowOffset)
            preferredSize = dim
            minimumSize = dim
            maximumSize = dim
        }

        override fun paintComponent(g: Graphics) {
            super.paintComponent(g)
            val g2 = g.create() as Graphics2D
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            // Sombra suave bajo la hoja
            g2.color = Color(0, 0, 0, 65)
            g2.fillRect(shadowOffset, shadowOffset, image.width, image.height)
            // Página blanca
            g2.color = Color.WHITE
            g2.fillRect(0, 0, image.width, image.height)
            g2.drawImage(image, 0, 0, null)
            g2.dispose()
        }
    }
}
