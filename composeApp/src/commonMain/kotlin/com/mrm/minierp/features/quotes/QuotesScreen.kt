package com.mrm.minierp.features.quotes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mrm.minierp.components.*
import com.mrm.minierp.database.ClientRepository
import com.mrm.minierp.database.QuoteRepository
import com.mrm.minierp.models.QuoteWithClient
import com.mrm.minierp.ui.theme.ErpColors
import com.mrm.minierp.utils.formatCurrency
import com.mrm.minierp.utils.toDisplayString
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun QuotesScreen(
    quoteRepository: QuoteRepository,
    clientRepository: ClientRepository,
    onBack: () -> Unit,
    onAddQuote: () -> Unit,
    onEditQuote: (Int) -> Unit
) {
    val pageSize = 15
    val quotes = remember { mutableStateListOf<QuoteWithClient>() }
    val selectedClientIds = remember { mutableStateListOf<Int>() }
    var numberSearchQuery by remember { mutableStateOf("") }
    var contentSearchQuery by remember { mutableStateOf("") }

    var offset by remember { mutableStateOf(0) }
    var hasMore by remember { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(false) }
    var showFilterDialog by remember { mutableStateOf(false) }
    var totalMatchingCount by remember { mutableStateOf(0L) }

    val lazyListState = rememberLazyListState()
    val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }

    fun loadNextPage() {
        if (isLoading || !hasMore) return
        isLoading = true

        val newQuotes = quoteRepository.getQuotesAdvancedPaged(
            clientIds = selectedClientIds.toList(),
            numberSearch = numberSearchQuery,
            contentSearch = contentSearchQuery,
            limit = pageSize,
            offset = offset
        )

        if (newQuotes.size < pageSize) {
            hasMore = false
        }

        quotes.addAll(newQuotes)
        offset += newQuotes.size
        isLoading = false
    }

    fun resetAndLoad() {
        quotes.clear()
        offset = 0
        hasMore = true
        totalMatchingCount = quoteRepository.getTotalQuotesCount(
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
                title = "Presupuestos",
                subtitle = "$totalMatchingCount ${if (totalMatchingCount == 1L) "presupuesto" else "presupuestos"}",
                onBack = onBack
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddQuote,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nuevo presupuesto", fontWeight = FontWeight.SemiBold) }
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
                    numberLabel = "Nº Presupuesto"
                )

                if (quotes.isEmpty() && !isLoading) {
                    if (hasActiveFilters) {
                        ErpEmptyState(
                            icon = Icons.Default.SearchOff,
                            title = "Sin resultados",
                            subtitle = "Ningún presupuesto coincide con la búsqueda o los clientes seleccionados.",
                            actionLabel = "Limpiar filtros",
                            onAction = {
                                numberSearchQuery = ""
                                contentSearchQuery = ""
                                selectedClientIds.clear()
                            }
                        )
                    } else {
                        ErpEmptyState(
                            icon = Icons.Default.Description,
                            title = "No hay presupuestos todavía",
                            subtitle = "Crea tu primer presupuesto para enviarlo al cliente en PDF o convertirlo en factura.",
                            actionLabel = "Crear presupuesto",
                            onAction = onAddQuote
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
                            items(quotes, key = { it.quote.id }) { item ->
                                val isInvoiced = remember(item.quote.id) { quoteRepository.hasInvoice(item.quote.id) }
                                val isExpired = !isInvoiced && item.quote.expirationDate != null && item.quote.expirationDate < today
                                val displayTotal = if (item.quote.totalAmount != 0.0 || item.quote.lines.isEmpty()) {
                                    item.quote.totalAmount
                                } else {
                                    item.quote.lines.sumOf { it.totalWithIva }
                                }

                                val (badgeText, badgeBg, badgeFg) = when {
                                    isInvoiced -> Triple("Facturado", ErpColors.SuccessContainer, ErpColors.OnSuccessContainer)
                                    isExpired -> Triple("Caducado", ErpColors.ErrorContainer, ErpColors.OnErrorContainer)
                                    else -> Triple(null, ErpColors.InfoContainer, ErpColors.OnInfoContainer)
                                }

                                DocumentListCard(
                                    number = item.quote.number,
                                    clientName = item.clientName,
                                    clientTaxId = item.clientTaxId,
                                    date = item.quote.date,
                                    totalAmount = displayTotal,
                                    linesPreview = item.quote.lines.map { line ->
                                        "${line.quantity.toDisplayString()}× ${line.concept.ifBlank { "Sin concepto" }} · ${formatCurrency(line.unitPrice)}"
                                    },
                                    totalLinesCount = item.quote.lines.size,
                                    accentColor = ErpColors.QuotesAccent,
                                    icon = Icons.Default.Description,
                                    badgeText = badgeText,
                                    badgeContainerColor = badgeBg,
                                    badgeContentColor = badgeFg,
                                    onClick = { onEditQuote(item.quote.id) }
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
