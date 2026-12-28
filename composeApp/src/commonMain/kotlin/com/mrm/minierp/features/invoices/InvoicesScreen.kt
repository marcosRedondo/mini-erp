package com.mrm.minierp.features.invoices

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mrm.minierp.components.*
import com.mrm.minierp.database.ClientRepository
import com.mrm.minierp.database.InvoiceRepository
import com.mrm.minierp.models.InvoiceWithClient
import com.mrm.minierp.ui.theme.ErpColors
import com.mrm.minierp.utils.formatCurrency
import com.mrm.minierp.utils.toDisplayString

@Composable
fun InvoicesScreen(
    invoiceRepository: InvoiceRepository,
    clientRepository: ClientRepository,
    onBack: () -> Unit,
    onAddInvoice: () -> Unit,
    onEditInvoice: (Int) -> Unit
) {
    val pageSize = 15
    val invoices = remember { mutableStateListOf<InvoiceWithClient>() }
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

        val newInvoices = invoiceRepository.getInvoicesAdvancedPaged(
            clientIds = selectedClientIds.toList(),
            numberSearch = numberSearchQuery,
            contentSearch = contentSearchQuery,
            limit = pageSize,
            offset = offset
        )

        if (newInvoices.size < pageSize) {
            hasMore = false
        }

        invoices.addAll(newInvoices)
        offset += newInvoices.size
        isLoading = false
    }

    fun resetAndLoad() {
        invoices.clear()
        offset = 0
        hasMore = true
        totalMatchingCount = invoiceRepository.getTotalInvoicesCount(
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
                title = "Facturas",
                subtitle = "$totalMatchingCount ${if (totalMatchingCount == 1L) "factura" else "facturas"}",
                onBack = onBack
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddInvoice,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nueva factura", fontWeight = FontWeight.SemiBold) }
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
                    numberLabel = "Nº Factura"
                )

                if (invoices.isEmpty() && !isLoading) {
                    if (hasActiveFilters) {
                        ErpEmptyState(
                            icon = Icons.Default.SearchOff,
                            title = "Sin resultados",
                            subtitle = "Ninguna factura coincide con la búsqueda o los clientes seleccionados.",
                            actionLabel = "Limpiar filtros",
                            onAction = {
                                numberSearchQuery = ""
                                contentSearchQuery = ""
                                selectedClientIds.clear()
                            }
                        )
                    } else {
                        ErpEmptyState(
                            icon = Icons.Default.ReceiptLong,
                            title = "No hay facturas emitidas",
                            subtitle = "Crea una nueva factura desde cero o genera una directamente desde un presupuesto guardado.",
                            actionLabel = "Crear factura",
                            onAction = onAddInvoice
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
                            items(invoices, key = { it.invoice.id }) { item ->
                                val displayTotal = if (item.invoice.totalAmount != 0.0 || item.invoice.lines.isEmpty()) {
                                    item.invoice.totalAmount
                                } else {
                                    item.invoice.lines.sumOf { it.totalWithIva }
                                }

                                DocumentListCard(
                                    number = item.invoice.number,
                                    clientName = item.clientName,
                                    clientTaxId = item.clientTaxId,
                                    date = item.invoice.date,
                                    totalAmount = displayTotal,
                                    linesPreview = item.invoice.lines.map { line ->
                                        "${line.quantity.toDisplayString()}× ${line.concept.ifBlank { "Sin concepto" }} · ${formatCurrency(line.unitPrice)}"
                                    },
                                    totalLinesCount = item.invoice.lines.size,
                                    accentColor = ErpColors.InvoicesAccent,
                                    icon = Icons.Default.ReceiptLong,
                                    badgeText = if (item.invoice.quoteId != null) "De presupuesto" else null,
                                    badgeContainerColor = ErpColors.InfoContainer,
                                    badgeContentColor = ErpColors.OnInfoContainer,
                                    onClick = { onEditInvoice(item.invoice.id) }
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
