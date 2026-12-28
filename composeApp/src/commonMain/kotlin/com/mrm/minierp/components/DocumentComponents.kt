package com.mrm.minierp.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mrm.minierp.ui.theme.ErpColors
import com.mrm.minierp.utils.formatCurrency
import com.mrm.minierp.utils.toSpanishFormat
import kotlinx.datetime.LocalDate

@Composable
fun DocumentListCard(
    number: String,
    clientName: String,
    clientTaxId: String,
    date: LocalDate,
    totalAmount: Double,
    linesPreview: List<String>,
    totalLinesCount: Int,
    accentColor: Color,
    icon: ImageVector,
    badgeText: String? = null,
    badgeContainerColor: Color = ErpColors.InfoContainer,
    badgeContentColor: Color = ErpColors.OnInfoContainer,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isCompact = maxWidth < 560.dp

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                // Franja lateral de color identificador
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .fillMaxHeight()
                        .background(accentColor)
                )

                if (isCompact) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = number,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!badgeText.isNullOrBlank()) {
                                    DocumentBadge(
                                        text = badgeText,
                                        containerColor = badgeContainerColor,
                                        contentColor = badgeContentColor
                                    )
                                }
                            }
                            Text(
                                text = formatCurrency(totalAmount),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = clientName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (clientTaxId.isNotBlank()) {
                                    Text(
                                        text = clientTaxId,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = date.toSpanishFormat(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (linesPreview.isNotEmpty()) {
                            LinesPreviewBox(
                                linesPreview = linesPreview,
                                totalLinesCount = totalLinesCount
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accentColor.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // Número + Cliente
                        Column(
                            modifier = Modifier.widthIn(min = 170.dp, max = 230.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = number,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!badgeText.isNullOrBlank()) {
                                    DocumentBadge(
                                        text = badgeText,
                                        containerColor = badgeContainerColor,
                                        contentColor = badgeContentColor
                                    )
                                }
                            }
                            Text(
                                text = clientName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (clientTaxId.isNotBlank()) {
                                Text(
                                    text = clientTaxId,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }

                        // Preview de conceptos
                        Box(modifier = Modifier.weight(1f)) {
                            if (linesPreview.isNotEmpty()) {
                                LinesPreviewBox(
                                    linesPreview = linesPreview,
                                    totalLinesCount = totalLinesCount
                                )
                            } else {
                                Text(
                                    text = "Sin líneas registradas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }

                        // Total, fecha y flecha
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = formatCurrency(totalAmount),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = date.toSpanishFormat(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = "Ver detalle",
                                    tint = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentBadge(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            maxLines = 1
        )
    }
}

@Composable
private fun LinesPreviewBox(
    linesPreview: List<String>,
    totalLinesCount: Int
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            linesPreview.take(2).forEach { line ->
                Text(
                    text = "• $line",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (totalLinesCount > 2) {
                Text(
                    text = "+ ${totalLinesCount - 2} línea${if (totalLinesCount - 2 == 1) "" else "s"} más",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun LinkedDocumentBanner(
    title: String,
    subtitle: String? = null,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector = Icons.Default.Info,
    onClick: (() -> Unit)? = null
) {
    Surface(
        color = containerColor,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = onClick)
                else Modifier
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = contentColor,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = contentColor.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            if (onClick != null) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = "Abrir documento vinculado",
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun DocumentDetailWorkspace(
    linesTitle: String,
    linesCount: Int,
    showIva: Boolean,
    bannerContent: @Composable () -> Unit,
    metadataContent: @Composable () -> Unit,
    linesContent: @Composable ColumnScope.() -> Unit,
    addLineButton: (@Composable () -> Unit)? = null,
    notesContent: @Composable () -> Unit,
    totalsContent: @Composable () -> Unit,
    primarySaveButton: (@Composable () -> Unit)? = null
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTwoPane = maxWidth >= 920.dp

        if (isTwoPane) {
            val linesScrollState = rememberScrollState()
            val sideScrollState = rememberScrollState()

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Panel izquierdo principal: Líneas (ocupa todo el alto disponible)
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    bannerContent()

                    Surface(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        shadowElevation = 1.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ListAlt,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = linesTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "$linesCount ${if (linesCount == 1) "concepto" else "conceptos"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                addLineButton?.invoke()
                            }

                            DocumentLinesTableHeader(showIva = showIva)

                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(linesScrollState)
                                        .padding(end = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    content = linesContent
                                )
                                VerticalScrollbar(
                                    scrollState = linesScrollState,
                                    modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight()
                                )
                            }
                        }
                    }
                }

                // Panel derecho: Datos, observaciones, totales y guardado
                Box(modifier = Modifier.width(350.dp).fillMaxHeight()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(sideScrollState)
                            .padding(end = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        metadataContent()
                        notesContent()
                        totalsContent()
                        primarySaveButton?.invoke()
                        Spacer(Modifier.height(4.dp))
                    }
                    VerticalScrollbar(
                        scrollState = sideScrollState,
                        modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight()
                    )
                }
            }
        } else {
            val mainScrollState = rememberScrollState()
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(mainScrollState)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            bannerContent()
                            metadataContent()

                            SectionCard(
                                title = linesTitle,
                                subtitle = "$linesCount ${if (linesCount == 1) "concepto" else "conceptos"}",
                                icon = Icons.AutoMirrored.Filled.ListAlt,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                    if (maxWidth >= 600.dp) {
                                        DocumentLinesTableHeader(showIva = showIva)
                                    }
                                }
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    content = linesContent
                                )
                                addLineButton?.invoke()
                            }

                            notesContent()
                            Spacer(Modifier.height(6.dp))
                        }
                    }

                    VerticalScrollbar(
                        scrollState = mainScrollState,
                        modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth()) {
                        totalsContent()
                    }
                }
            }
        }
    }
}

@Composable
fun DocumentLinesTableHeader(showIva: Boolean) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "#",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(34.dp)
            )
            Text(
                text = "Concepto",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Cant.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(68.dp)
            )
            Text(
                text = "Precio/u",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.width(96.dp)
            )
            if (showIva) {
                Text(
                    text = "IVA",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(70.dp)
                )
            }
            Text(
                text = if (showIva) "Subtotal" else "Total",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.width(96.dp)
            )
            Spacer(Modifier.width(64.dp))
        }
    }
}

@Composable
fun DocumentLineCard(
    index: Int,
    concept: String,
    sublines: List<String>,
    quantityText: String,
    unitPriceText: String,
    iva: Int = 21,
    lineSubtotal: Double,
    showIva: Boolean,
    readOnly: Boolean = false,
    onConceptChange: (String) -> Unit,
    onSublinesChange: (List<String>) -> Unit,
    onQuantityChange: (String) -> Unit,
    onUnitPriceChange: (String) -> Unit,
    onIvaChange: (Int) -> Unit = {},
    onDelete: () -> Unit
) {
    var pendingSublineFocusIndex by remember { mutableStateOf<Int?>(null) }
    val localFocusManager = LocalFocusManager.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f))
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 600.dp

            if (isWide) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.width(34.dp)
                        ) {
                            Text(
                                text = "#${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 5.dp)
                            )
                        }

                        ErpCompactTextField(
                            value = concept,
                            onValueChange = onConceptChange,
                            placeholder = "Concepto o descripción principal...",
                            readOnly = readOnly,
                            modifier = Modifier.weight(1f),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { localFocusManager.moveFocus(FocusDirection.Next) })
                        )

                        ErpCompactTextField(
                            value = quantityText,
                            onValueChange = onQuantityChange,
                            placeholder = "1",
                            readOnly = readOnly,
                            modifier = Modifier.width(68.dp).height(36.dp),
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { localFocusManager.moveFocus(FocusDirection.Next) })
                        )

                        ErpCompactTextField(
                            value = unitPriceText,
                            onValueChange = onUnitPriceChange,
                            placeholder = "0,00",
                            readOnly = readOnly,
                            modifier = Modifier.width(96.dp).height(36.dp),
                            textAlign = TextAlign.End,
                            fontSize = 13.sp,
                            suffix = "€",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { localFocusManager.moveFocus(FocusDirection.Next) })
                        )

                        if (showIva) {
                            IvaDropdownSelector(
                                iva = iva,
                                readOnly = readOnly,
                                onIvaChange = onIvaChange,
                                modifier = Modifier.width(70.dp).height(36.dp)
                            )
                        }

                        Surface(
                            modifier = Modifier.width(96.dp).height(36.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Text(
                                    text = formatCurrency(lineSubtotal),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.width(64.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!readOnly) {
                                TooltipIconButton(
                                    tooltip = "Añadir detalle / sublínea",
                                    onClick = {
                                        val nextIdx = sublines.size
                                        onSublinesChange(sublines + "")
                                        pendingSublineFocusIndex = nextIdx
                                    },
                                    icon = Icons.Default.SubdirectoryArrowRight,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                                TooltipIconButton(
                                    tooltip = "Eliminar línea",
                                    onClick = onDelete,
                                    icon = Icons.Default.DeleteOutline,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }

                    if (sublines.isNotEmpty()) {
                        LineSublinesBlock(
                            sublines = sublines,
                            readOnly = readOnly,
                            pendingFocusIndex = pendingSublineFocusIndex,
                            onClearPendingFocus = { pendingSublineFocusIndex = null },
                            onRequestFocusIndex = { pendingSublineFocusIndex = it },
                            onSublinesChange = onSublinesChange,
                            modifier = Modifier.padding(start = 42.dp, end = 64.dp)
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "#${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }

                        ErpCompactTextField(
                            value = concept,
                            onValueChange = onConceptChange,
                            placeholder = "Concepto o descripción principal...",
                            readOnly = readOnly,
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { localFocusManager.moveFocus(FocusDirection.Next) })
                        )

                        if (!readOnly) {
                            TooltipIconButton(
                                tooltip = "Eliminar línea",
                                onClick = onDelete,
                                icon = Icons.Default.DeleteOutline,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    if (sublines.isNotEmpty()) {
                        LineSublinesBlock(
                            sublines = sublines,
                            readOnly = readOnly,
                            pendingFocusIndex = pendingSublineFocusIndex,
                            onClearPendingFocus = { pendingSublineFocusIndex = null },
                            onRequestFocusIndex = { pendingSublineFocusIndex = it },
                            onSublinesChange = onSublinesChange,
                            modifier = Modifier.padding(start = 10.dp)
                        )
                    } else if (!readOnly) {
                        Row(modifier = Modifier.padding(start = 4.dp)) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        onSublinesChange(listOf(""))
                                        pendingSublineFocusIndex = 0
                                    },
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Default.SubdirectoryArrowRight,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        "Añadir detalle / sublínea",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(0.9f)) {
                            Text(
                                "Cantidad",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                            ErpCompactTextField(
                                value = quantityText,
                                onValueChange = onQuantityChange,
                                placeholder = "1",
                                readOnly = readOnly,
                                modifier = Modifier.fillMaxWidth().height(38.dp),
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { localFocusManager.moveFocus(FocusDirection.Next) })
                            )
                        }

                        Column(modifier = Modifier.weight(1.2f)) {
                            Text(
                                "Precio/u",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                            ErpCompactTextField(
                                value = unitPriceText,
                                onValueChange = onUnitPriceChange,
                                placeholder = "0,00",
                                readOnly = readOnly,
                                modifier = Modifier.fillMaxWidth().height(38.dp),
                                textAlign = TextAlign.End,
                                fontSize = 13.sp,
                                suffix = "€",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { localFocusManager.moveFocus(FocusDirection.Next) })
                            )
                        }

                        if (showIva) {
                            Column(modifier = Modifier.weight(0.9f)) {
                                Text(
                                    "IVA",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 3.dp)
                                )
                                IvaDropdownSelector(
                                    iva = iva,
                                    readOnly = readOnly,
                                    onIvaChange = onIvaChange,
                                    modifier = Modifier.fillMaxWidth().height(38.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1.2f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                if (showIva) "Subtotal" else "Total",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                            Surface(
                                modifier = Modifier.fillMaxWidth().height(38.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Text(
                                        text = formatCurrency(lineSubtotal),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IvaDropdownSelector(
    iva: Int,
    readOnly: Boolean,
    onIvaChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showIvaMenu by remember { mutableStateOf(false) }
    val ivas = listOf(4, 10, 21)

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp))
                .then(if (!readOnly) Modifier.clickable { showIvaMenu = true } else Modifier),
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$iva%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!readOnly) {
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        Icons.Default.ArrowDropDown,
                        contentDescription = "Cambiar IVA",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        DropdownMenu(
            expanded = showIvaMenu,
            onDismissRequest = { showIvaMenu = false }
        ) {
            ivas.forEach { option ->
                DropdownMenuItem(
                    text = { Text("$option%", fontWeight = if (option == iva) FontWeight.Bold else FontWeight.Normal) },
                    leadingIcon = if (option == iva) {
                        { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary) }
                    } else null,
                    onClick = {
                        onIvaChange(option)
                        showIvaMenu = false
                    }
                )
            }
        }
    }
}

@Composable
private fun LineSublinesBlock(
    sublines: List<String>,
    readOnly: Boolean,
    pendingFocusIndex: Int?,
    onClearPendingFocus: () -> Unit,
    onRequestFocusIndex: (Int) -> Unit,
    onSublinesChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Detalles (${sublines.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (!readOnly) {
                        Text(
                            text = "Pulsa Enter para añadir otro",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }

                sublines.forEachIndexed { sIndex, subline ->
                    val focusRequester = remember { FocusRequester() }

                    LaunchedEffect(pendingFocusIndex) {
                        if (pendingFocusIndex == sIndex) {
                            try {
                                focusRequester.requestFocus()
                            } catch (_: Exception) {
                            }
                            onClearPendingFocus()
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                        )

                        SublineEditableField(
                            value = subline,
                            onValueChange = { newValue ->
                                val updated = sublines.toMutableList()
                                updated[sIndex] = newValue
                                onSublinesChange(updated)
                            },
                            placeholder = "Escribe un detalle o especificación...",
                            readOnly = readOnly,
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(focusRequester),
                            onEnter = {
                                if (!readOnly) {
                                    val updated = sublines.toMutableList()
                                    updated.add(sIndex + 1, "")
                                    onSublinesChange(updated)
                                    onRequestFocusIndex(sIndex + 1)
                                }
                            }
                        )

                        if (!readOnly) {
                            if (sublines.size > 1) {
                                IconButton(
                                    onClick = {
                                        if (sIndex > 0) {
                                            val updated = sublines.toMutableList()
                                            val item = updated.removeAt(sIndex)
                                            updated.add(sIndex - 1, item)
                                            onSublinesChange(updated)
                                        }
                                    },
                                    enabled = sIndex > 0,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        Icons.Default.KeyboardArrowUp,
                                        contentDescription = "Subir detalle",
                                        modifier = Modifier.size(16.dp),
                                        tint = if (sIndex > 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (sIndex < sublines.lastIndex) {
                                            val updated = sublines.toMutableList()
                                            val item = updated.removeAt(sIndex)
                                            updated.add(sIndex + 1, item)
                                            onSublinesChange(updated)
                                        }
                                    },
                                    enabled = sIndex < sublines.lastIndex,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Bajar detalle",
                                        modifier = Modifier.size(16.dp),
                                        tint = if (sIndex < sublines.lastIndex) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    val updated = sublines.toMutableList()
                                    updated.removeAt(sIndex)
                                    onSublinesChange(updated)
                                },
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Eliminar detalle",
                                    modifier = Modifier.size(15.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                                )
                            }
                        }
                    }
                }

                if (!readOnly) {
                    TextButton(
                        onClick = {
                            val nextIdx = sublines.size
                            onSublinesChange(sublines + "")
                            onRequestFocusIndex(nextIdx)
                        },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Añadir otro detalle", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun DocumentTotalsFooter(
    subtotalAmount: Double,
    totalAmount: Double,
    ivaBreakdown: Map<Int, Pair<Double, Double>> = emptyMap(),
    totalLabel: String = "TOTAL",
    showTaxDetails: Boolean = true
) {
    var showBreakdown by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showTaxDetails) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Base imponible: ${formatCurrency(subtotalAmount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        if (ivaBreakdown.isNotEmpty()) {
                            TextButton(
                                onClick = { showBreakdown = !showBreakdown },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                modifier = Modifier.height(24.dp)
                            ) {
                                Text(
                                    text = if (showBreakdown) "Ocultar IVA" else "Ver desglose IVA",
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Icon(
                                    imageVector = if (showBreakdown) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    val totalIva = (totalAmount - subtotalAmount).coerceAtLeast(0.0)
                    Text(
                        text = "IVA: ${formatCurrency(totalIva)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (showBreakdown && ivaBreakdown.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ivaBreakdown.keys.sorted().forEach { type ->
                                val amounts = ivaBreakdown[type]!!
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        "IVA $type%",
                                        modifier = Modifier.weight(0.8f),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        "Base: ${formatCurrency(amounts.first)}",
                                        modifier = Modifier.weight(1.1f),
                                        textAlign = TextAlign.End,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    Text(
                                        "Cuota: ${formatCurrency(amounts.second)}",
                                        modifier = Modifier.weight(1.1f),
                                        textAlign = TextAlign.End,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = totalLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = formatCurrency(totalAmount),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ErpCompactTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    textAlign: TextAlign = TextAlign.Start,
    readOnly: Boolean = false,
    fontSize: TextUnit = 13.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    suffix: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor = when {
        readOnly -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        isFocused -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val backgroundColor = if (readOnly) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .onFocusChanged { isFocused = it.isFocused }
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .border(if (isFocused && !readOnly) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        textStyle = TextStyle(
            fontSize = fontSize,
            fontWeight = fontWeight,
            textAlign = textAlign,
            color = MaterialTheme.colorScheme.onSurface
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        singleLine = true,
        readOnly = readOnly,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        decorationBox = { innerTextField ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty() && !placeholder.isNullOrBlank()) {
                        Text(
                            text = placeholder,
                            fontSize = fontSize,
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = textAlign,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    innerTextField()
                }
                if (suffix != null) {
                    Text(
                        text = suffix,
                        fontSize = fontSize * 0.92f,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 4.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    )
}

@Composable
private fun SublineEditableField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    readOnly: Boolean = false,
    onEnter: () -> Unit = {}
) {
    var isFocused by remember { mutableStateOf(false) }
    val bgColor = when {
        readOnly -> Color.Transparent
        isFocused -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
    }
    val borderColor = when {
        readOnly -> Color.Transparent
        isFocused -> MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .onFocusChanged { isFocused = it.isFocused }
            .onPreviewKeyEvent { event ->
                if (!readOnly &&
                    event.type == KeyEventType.KeyDown &&
                    (event.key == Key.Enter || event.key == Key.NumPadEnter)
                ) {
                    onEnter()
                    true
                } else {
                    false
                }
            }
            .background(bgColor, RoundedCornerShape(6.dp))
            .border(if (isFocused && !readOnly) 1.dp else 0.75.dp, borderColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 9.dp, vertical = 6.dp),
        textStyle = TextStyle(
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        singleLine = true,
        readOnly = readOnly,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { onEnter() }),
        decorationBox = { innerTextField ->
            Box(modifier = Modifier.fillMaxWidth()) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.outline,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                innerTextField()
            }
        }
    )
}
