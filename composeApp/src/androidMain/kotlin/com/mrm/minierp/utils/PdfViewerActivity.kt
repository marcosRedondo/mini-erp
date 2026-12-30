package com.mrm.minierp.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class PdfViewerActivity : ComponentActivity() {

    private var pdfRenderer: PdfRenderer? = null
    private var fileDescriptor: ParcelFileDescriptor? = null
    private val renderLock = Any()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pdfPath = intent.getStringExtra(EXTRA_PDF_PATH)
        val docTitle = intent.getStringExtra(EXTRA_TITLE) ?: "Documento PDF"
        val pdfFile = pdfPath?.let { File(it) }

        if (pdfFile == null || !pdfFile.exists()) {
            finish()
            return
        }

        try {
            fileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
            pdfRenderer = PdfRenderer(fileDescriptor!!)
        } catch (_: Exception) {
            closePdf()
            finish()
            return
        }

        val pageCount = pdfRenderer?.pageCount ?: 0

        setContent {
            MaterialTheme {
                PdfViewerScreen(
                    title = docTitle,
                    pageCount = pageCount,
                    onBack = { finish() },
                    onPrint = { printPdf(this, pdfFile, docTitle) },
                    onShare = { sharePdf(this, pdfFile, docTitle) },
                    renderPage = { index, targetWidthPx -> renderPageBitmap(index, targetWidthPx) }
                )
            }
        }
    }

    private suspend fun renderPageBitmap(pageIndex: Int, targetWidthPx: Int): ImageBitmap? =
        withContext(Dispatchers.IO) {
            synchronized(renderLock) {
                val renderer = pdfRenderer ?: return@withContext null
                if (pageIndex !in 0 until renderer.pageCount) return@withContext null
                try {
                    renderer.openPage(pageIndex).use { page ->
                        val clampedWidth = targetWidthPx.coerceIn(480, 2200)
                        val scale = clampedWidth.toFloat() / page.width.toFloat()
                        val height = (page.height * scale).toInt().coerceAtLeast(1)
                        val bitmap = Bitmap.createBitmap(clampedWidth, height, Bitmap.Config.ARGB_8888)
                        Canvas(bitmap).drawColor(AndroidColor.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap.asImageBitmap()
                    }
                } catch (_: Exception) {
                    null
                }
            }
        }

    private fun closePdf() {
        synchronized(renderLock) {
            try {
                pdfRenderer?.close()
            } catch (_: Exception) {
            }
            pdfRenderer = null
            try {
                fileDescriptor?.close()
            } catch (_: Exception) {
            }
            fileDescriptor = null
        }
    }

    override fun onDestroy() {
        closePdf()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_PDF_PATH = "extra_pdf_path"
        const val EXTRA_TITLE = "extra_title"

        fun createIntent(context: Context, file: File, title: String): Intent {
            return Intent(context, PdfViewerActivity::class.java).apply {
                putExtra(EXTRA_PDF_PATH, file.absolutePath)
                putExtra(EXTRA_TITLE, title)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PdfViewerScreen(
    title: String,
    pageCount: Int,
    onBack: () -> Unit,
    onPrint: () -> Unit,
    onShare: () -> Unit,
    renderPage: suspend (Int, Int) -> ImageBitmap?
) {
    val listState = rememberLazyListState()
    var zoom by remember { mutableStateOf(1f) }
    val density = LocalDensity.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val basePageWidthPx = with(density) { (screenWidthDp - 24).dp.roundToPx() }
    val currentPage by remember {
        derivedStateOf {
            (listState.firstVisibleItemIndex + 1).coerceIn(1, pageCount.coerceAtLeast(1))
        }
    }

    Scaffold(
        topBar = {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color(0xFFB85D19))
                )
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = title,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = Color(0xFF1F242D)
                            )
                            Text(
                                text = "Página $currentPage / $pageCount · ${(zoom * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF555D6B)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = Color(0xFF1F242D)
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onShare) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = "Compartir PDF",
                                tint = Color(0xFF555D6B)
                            )
                        }
                        IconButton(onClick = onPrint) {
                            Icon(
                                Icons.Default.Print,
                                contentDescription = "Imprimir PDF",
                                tint = Color(0xFF2B303A)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White
                    )
                )
                HorizontalDivider(color = Color(0xFFE2DDD4))
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFF525659))
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, gestureZoom, _ ->
                        if (gestureZoom != 1f) {
                            zoom = (zoom * gestureZoom).coerceIn(0.8f, 2.5f)
                        }
                    }
                }
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(pageCount) { pageIndex ->
                    var bitmap by remember(pageIndex, zoom) { mutableStateOf<ImageBitmap?>(null) }
                    val targetWidth = (basePageWidthPx * zoom).toInt().coerceIn(480, 2200)

                    LaunchedEffect(pageIndex, targetWidth) {
                        bitmap = renderPage(pageIndex, targetWidth)
                    }

                    val pageWidthDp = ((screenWidthDp - 24) * zoom).dp
                    Box(
                        modifier = Modifier
                            .width(pageWidthDp)
                            .defaultMinSize(minHeight = pageWidthDp * 1.414f)
                            .shadow(4.dp, RoundedCornerShape(2.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        val img = bitmap
                        if (img != null) {
                            Image(
                                bitmap = img,
                                contentDescription = "Página ${pageIndex + 1}",
                                modifier = Modifier.fillMaxWidth(),
                                contentScale = ContentScale.FillWidth
                            )
                        } else {
                            CircularProgressIndicator(
                                color = Color(0xFFB85D19),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }

            // Controles compactos de zoom
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xE62B303A),
                shadowElevation = 4.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    IconButton(
                        onClick = { zoom = (zoom - 0.25f).coerceAtLeast(0.8f) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Alejar", tint = Color.White)
                    }
                    TextButton(
                        onClick = { zoom = 1f },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text("${(zoom * 100).toInt()}%", color = Color.White)
                    }
                    IconButton(
                        onClick = { zoom = (zoom + 0.25f).coerceAtMost(2.5f) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Acercar", tint = Color.White)
                    }
                }
            }
        }
    }
}

private fun printPdf(context: Context, file: File, jobName: String) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
    val adapter = object : PrintDocumentAdapter() {
        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes?,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback,
            extras: Bundle?
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback.onLayoutCancelled()
                return
            }
            val info = PrintDocumentInfo.Builder(file.name)
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                .build()
            callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>?,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback
        ) {
            try {
                FileInputStream(file).use { input ->
                    FileOutputStream(destination.fileDescriptor).use { output ->
                        val buffer = ByteArray(8192)
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            if (cancellationSignal?.isCanceled == true) {
                                callback.onWriteCancelled()
                                return
                            }
                            output.write(buffer, 0, read)
                        }
                    }
                }
                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                callback.onWriteFailed(e.message)
            }
        }
    }
    printManager.print(jobName, adapter, null)
}

private fun sharePdf(context: Context, file: File, title: String) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, title)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Compartir PDF"))
}
