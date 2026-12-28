package com.mrm.minierp.features.deliverynotes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mrm.minierp.components.*
import com.mrm.minierp.database.ClientRepository
import com.mrm.minierp.database.DeliveryNoteRepository
import com.mrm.minierp.models.DeliveryNoteWithClient
import com.mrm.minierp.ui.theme.ErpColors
import com.mrm.minierp.utils.formatCurrency
import com.mrm.minierp.utils.toDisplayString

@Composable
fun DeliveryNotesScreen(
    deliveryNoteRepository: DeliveryNoteRepository,
    clientRepository: ClientRepository,
    onBack: () -> Unit,
    onAddDeliveryNote: () -> Unit,
    onEditDeliveryNote: (Int) -> Unit
) {
    val pageSize = 15
    val deliveryNotes = remember { mutableStateListOf<DeliveryNoteWithClient>() }
    val selectedClientIds = remember { mutableStateListOf<Int>() }
    var numberSearchQuery by remember { mutableStateOf("") }
    var contentSearchQuery by remember { mutableStateOf("") }

    var offset by remember { mutableStateOf(0) }
    var hasMore by remember { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(false) }
    var showFilterDialog by remember { mutableStateOf(false) }
    var totalMatchingCount by remember { mutableStateOf(0L) }

    val lazyListState = rememberLazyListState()

    fun loadNextPage() {
        if (isLoading || !hasMore) return
        isLoading = true

        val newNotes = deliveryNoteRepository.getDeliveryNotesAdvancedPaged(
            clientIds = selectedClientIds.toList(),
            numberSearch = numberSearchQuery,
            contentSearch = contentSearchQuery,
            limit = pageSize,
            offset = offset
        )

        if (newNotes.size < pageSize) {
            hasMore = false
        }

        deliveryNotes.addAll(newNotes)
        offset += newNotes.size
        isLoading = false
    }

    fun resetAndLoad() {
        deliveryNotes.clear()
        offset = 0
        hasMore = true
        totalMatchingCount = deliveryNoteRepository.getTotalDeliveryNotesCount(
            clientIds = selectedClientIds.toList(),
            numberSearch = numberSearchQuery,
            contentSearch = contentSearchQuery
        )
        loadNextPage()
    }

    LaunchedEffect(selectedClientIds.toList(), numberSearchQuery, contentSearchQuery) {
        resetAndLoad()
    }

    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisibleItemIndex = lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItemsCount = lazyListState.layoutInfo.totalItemsCount
            hasMore && !isLoading && totalItemsCount > 0 && lastVisibleItemIndex >= totalItemsCount - 2
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value) {
            loadNextPage()
        }
    }

    val hasActiveFilters = selectedClientIds.isNotEmpty() || numberSearchQuery.isNotBlank() || contentSearchQuery.isNotBlank()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ErpTopAppBar(
                title = "Albaranes",
                subtitle = "$totalMatchingCount ${if (totalMatchingCount == 1L) "albarán" else "albaranes"}",
                onBack = onBack
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddDeliveryNote,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nuevo albarán", fontWeight = FontWeight.SemiBold) }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(modifier = Modifier.widthIn(max = 1160.dp).fillMaxSize()) {
                DocumentSearchHeader(
                    numberQuery = numberSearchQuery,
                    onNumberQueryChange = { numberSearchQuery = it },
                    contentQuery = contentSearchQuery,
                    onContentQueryChange = { contentSearchQuery = it },
                    selectedClientIds = selectedClientIds.toList(),
                    clientRepository = clientRepository,
                    onOpenClientFilter = { showFilterDialog = true },
                    onRemoveClient = { selectedClientIds.remove(it) },
                    onClearClients = { selectedClientIds.clear() },
                    numberLabel = "Nº Albarán"
                )

                if (deliveryNotes.isEmpty() && !isLoading) {
                    if (hasActiveFilters) {
                        ErpEmptyState(
                            icon = Icons.Default.SearchOff,
                            title = "Sin resultados",
                            subtitle = "Ningún albarán coincide con la búsqueda o los clientes seleccionados.",
                            actionLabel = "Limpiar filtros",
                            onAction = {
                                numberSearchQuery = ""
                                contentSearchQuery = ""
                                selectedClientIds.clear()
                            }
                        )
                    } else {
                        ErpEmptyState(
                            icon = Icons.Default.LocalShipping,
                            title = "No hay albaranes registrados",
                            subtitle = "Crea tu primer albarán de entrega o genéralo directamente desde un presupuesto.",
                            actionLabel = "Crear albarán",
                            onAction = onAddDeliveryNote
                        )
                    }
                } else {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        LazyColumn(
                            state = lazyListState,
                            modifier = Modifier.fillMaxSize().padding(end = 10.dp),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(deliveryNotes, key = { it.deliveryNote.id }) { item ->
                                val displayTotal = if (item.deliveryNote.totalAmount != 0.0 || item.deliveryNote.lines.isEmpty()) {
                                    item.deliveryNote.totalAmount
                                } else {
                                    item.deliveryNote.lines.sumOf { it.total }
                                }

                                val (badgeText, badgeBg, badgeFg) = when {
                                    item.deliveryNote.invoiceId != null -> Triple("Facturado", ErpColors.SuccessContainer, ErpColors.OnSuccessContainer)
                                    item.deliveryNote.quoteId != null -> Triple("De presupuesto", ErpColors.InfoContainer, ErpColors.OnInfoContainer)
                                    else -> Triple(null, ErpColors.InfoContainer, ErpColors.OnInfoContainer)
                                }

                                DocumentListCard(
                                    number = item.deliveryNote.number,
                                    clientName = item.clientName,
                                    clientTaxId = item.clientTaxId,
                                    date = item.deliveryNote.date,
                                    totalAmount = displayTotal,
                                    linesPreview = item.deliveryNote.lines.map { line ->
                                        "${line.quantity.toDisplayString()}× ${line.concept.ifBlank { "Sin concepto" }} · ${formatCurrency(line.unitPrice)}"
                                    },
                                    totalLinesCount = item.deliveryNote.lines.size,
                                    accentColor = ErpColors.DeliveryAccent,
                                    icon = Icons.Default.LocalShipping,
                                    badgeText = badgeText,
                                    badgeContainerColor = badgeBg,
                                    badgeContentColor = badgeFg,
                                    onClick = { onEditDeliveryNote(item.deliveryNote.id) }
                                )
                            }

                            if (isLoading) {
                                item {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                                    }
                                }
                            }
                        }

                        VerticalScrollbar(
                            lazyListState = lazyListState,
                            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight()
                        )
                    }
                }
            }
        }
    }

    if (showFilterDialog) {
        ClientFilterDialog(
            clientRepository = clientRepository,
            selectedIds = selectedClientIds.toList(),
            onDismiss = { showFilterDialog = false },
            onFiltersChanged = { newIds ->
                selectedClientIds.clear()
                selectedClientIds.addAll(newIds)
                showFilterDialog = false
            }
        )
    }
}
