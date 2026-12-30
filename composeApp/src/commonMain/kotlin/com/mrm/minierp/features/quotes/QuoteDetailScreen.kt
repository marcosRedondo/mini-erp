package com.mrm.minierp.features.quotes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mrm.minierp.components.*
import com.mrm.minierp.database.ClientRepository
import com.mrm.minierp.database.CompanyRepository
import com.mrm.minierp.database.InvoiceRepository
import com.mrm.minierp.database.QuoteRepository
import com.mrm.minierp.models.Client
import com.mrm.minierp.models.Invoice
import com.mrm.minierp.models.Quote
import com.mrm.minierp.models.QuoteLine
import com.mrm.minierp.utils.PdfGenerator
import com.mrm.minierp.utils.parseLocalDateOrNull
import com.mrm.minierp.utils.toDisplayString
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuoteDetailScreen(
    clientRepository: ClientRepository,
    quoteRepository: QuoteRepository,
    companyRepository: CompanyRepository,
    quote: Quote? = null,
    onSave: (Quote) -> Unit,
    onCancel: () -> Unit,
    onDelete: (Quote) -> Unit = {},
    onCreateClient: () -> Unit,
    onGenerateInvoice: (Int) -> Unit = {},
    onGenerateDeliveryNote: (Int) -> Unit = {},
    invoiceRepository: InvoiceRepository? = null,
    onNavigateToInvoice: (Int) -> Unit = {},
    onNavigateToDashboard: () -> Unit = {}
) {
    val pdfGenerator = remember { PdfGenerator() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    var clients by remember { mutableStateOf(clientRepository.getAllClients()) }
    var selectedClient by remember {
        mutableStateOf(quote?.let { q -> clients.find { it.id == q.clientId } })
    }

    // Recargar clientes si se acaba de crear uno nuevo desde el selector
    val createdClientId = clientRepository.lastCreatedClientId
    LaunchedEffect(createdClientId) {
        clients = clientRepository.getAllClients()
        if (createdClientId != null && quote == null) {
            clients.find { it.id == createdClientId }?.let {
                selectedClient = it
            }
            clientRepository.clearLastCreatedClientId()
        }
    }

    val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }
    var quoteDate by remember { mutableStateOf(quote?.date?.toString() ?: today.toString()) }
    var expirationDate by remember {
        mutableStateOf(quote?.expirationDate?.toString() ?: today.plus(DatePeriod(months = 1)).toString())
    }
    var notes by remember { mutableStateOf(quote?.notes ?: "") }
    var quoteNumber by remember { mutableStateOf(quote?.number ?: "") }

    var nextKey by remember { mutableStateOf(0L) }
    var isLocked by remember { mutableStateOf(false) }
    var associatedInvoice by remember { mutableStateOf<Invoice?>(null) }

    LaunchedEffect(quote) {
        if (quote != null) {
            isLocked = quoteRepository.hasInvoice(quote.id)
            if (isLocked && invoiceRepository != null) {
                associatedInvoice = invoiceRepository.getInvoiceByQuoteId(quote.id)
            }
        }
    }

    val quoteLines = remember {
        mutableStateListOf<LineUIState>().apply {
            if (quote != null) {
                addAll(
                    quote.lines.map {
                        LineUIState(
                            key = nextKey++,
                            line = it,
                            quantityText = if (it.quantity == 0.0) "" else it.quantity.toDisplayString(),
                            unitPriceText = if (it.unitPrice == 0.0) "" else it.unitPrice.toDisplayString()
                        )
                    }
                )
            } else if (isEmpty()) {
                add(
                    LineUIState(
                        key = nextKey++,
                        line = QuoteLine(quantity = 1.0, concept = "", unitPrice = 0.0),
                        quantityText = "1",
                        unitPriceText = ""
                    )
                )
            }
        }
    }

    val totalAmount = quoteLines.sumOf { it.line.totalWithIva }
    val subtotalAmount = quoteLines.sumOf { it.line.totalWithoutIva }
    val ivaBreakdown = quoteLines.groupBy { it.line.iva }.mapValues { (_, states) ->
        val base = states.sumOf { it.line.totalWithoutIva }
        val quota = states.sumOf { it.line.ivaAmount }
        Pair(base, quota)
    }

    LaunchedEffect(selectedClient, quoteDate) {
        val client = selectedClient
        if (client != null && quote == null) {
            parseLocalDateOrNull(quoteDate)?.let { validDate ->
                quoteNumber = quoteRepository.getNextQuoteNumber(client.id, validDate.year)
            }
        }
    }

    val parsedDate = parseLocalDateOrNull(quoteDate)
    val parsedExpiration = if (expirationDate.isBlank()) null else parseLocalDateOrNull(expirationDate)
    val isExpirationValid = expirationDate.isBlank() || parsedExpiration != null
    val canSave = selectedClient != null &&
        quoteNumber.isNotBlank() &&
        quoteLines.isNotEmpty() &&
        parsedDate != null &&
        isExpirationValid &&
        !isLocked

    val saveAction: () -> Unit = {
        val client = selectedClient
        when {
            isLocked -> Unit
            client == null -> scope.launch { snackbarHostState.showSnackbar("Selecciona un cliente antes de guardar") }
            quoteNumber.isBlank() -> scope.launch { snackbarHostState.showSnackbar("El número de presupuesto es obligatorio") }
            parsedDate == null || !isExpirationValid -> scope.launch { snackbarHostState.showSnackbar("Revisa el formato de las fechas (AAAA-MM-DD)") }
            quoteLines.isEmpty() -> scope.launch { snackbarHostState.showSnackbar("Añade al menos una línea al presupuesto") }
            else -> {
                onSave(
                    Quote(
                        id = quote?.id ?: 0,
                        clientId = client.id,
                        number = quoteNumber.trim(),
                        date = parsedDate,
                        expirationDate = parsedExpiration,
                        totalAmount = totalAmount,
                        notes = notes,
                        lines = quoteLines.map { it.line }
                    )
                )
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ErpTopAppBar(
                title = if (quote == null) "Nuevo Presupuesto" else "Editar Presupuesto",
                subtitle = quoteNumber.takeIf { it.isNotBlank() },
                onBack = onCancel,
                backContentDescription = "Volver",
                actions = {
                    TooltipIconButton(
                        tooltip = "Ir al Dashboard",
                        onClick = onNavigateToDashboard,
                        icon = Icons.Default.Home,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (quote != null && !isLocked) {
                        TooltipIconButton(
                            tooltip = "Eliminar presupuesto",
                            onClick = { showDeleteDialog = true },
                            icon = Icons.Default.Delete,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TooltipIconButton(
                        tooltip = "Imprimir PDF",
                        onClick = {
                            val client = selectedClient
                            if (quote != null && client != null) {
                                val company = companyRepository.getCompany()
                                val docToPrint = if (parsedDate != null) {
                                    quote.copy(
                                        number = quoteNumber.ifBlank { quote.number },
                                        date = parsedDate,
                                        expirationDate = parsedExpiration ?: quote.expirationDate,
                                        totalAmount = totalAmount,
                                        notes = notes,
                                        lines = quoteLines.map { it.line }
                                    )
                                } else quote
                                pdfGenerator.generateQuotePdf(company, client, docToPrint)
                                scope.launch { snackbarHostState.showSnackbar("PDF de presupuesto generado") }
                            }
                        },
                        enabled = quote != null && selectedClient != null,
                        icon = Icons.Default.Print,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!isLocked) {
                        TooltipIconButton(
                            tooltip = "Guardar presupuesto",
                            onClick = saveAction,
                            enabled = canSave,
                            icon = Icons.Default.Save,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            DocumentDetailWorkspace(
                linesTitle = "Líneas del presupuesto",
                linesCount = quoteLines.size,
                showIva = true,
                bannerContent = {
                    if (isLocked) {
                        LinkedDocumentBanner(
                            title = "Presupuesto facturado y bloqueado",
                            subtitle = associatedInvoice?.let { "Factura asociada Nº ${it.number} (pulsa para abrir)" }
                                ?: "Este presupuesto ya tiene una factura asociada.",
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            icon = Icons.Default.Lock,
                            onClick = associatedInvoice?.let { inv -> { onNavigateToInvoice(inv.id) } }
                        )
                    }

                    if (quote != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                            )
                        ) {
                            FlowRow(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Acciones:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                                FilledTonalButton(
                                    onClick = { onGenerateInvoice(quote.id) },
                                    enabled = !isLocked
                                ) {
                                    Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isLocked) "Ya facturado" else "Generar Factura")
                                }
                                FilledTonalButton(
                                    onClick = { onGenerateDeliveryNote(quote.id) }
                                ) {
                                    Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Generar Albarán")
                                }
                            }
                        }
                    }
                },
                metadataContent = {
                    SectionCard(
                        title = "Datos del presupuesto",
                        icon = Icons.Default.Description,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        ClientSelector(
                            clients = clients,
                            selectedClient = selectedClient,
                            onClientSelected = { selectedClient = it },
                            onCreateClient = onCreateClient,
                            enabled = quote == null
                        )

                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val isCompact = maxWidth < 460.dp
                            if (isCompact) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = quoteNumber,
                                        onValueChange = { quoteNumber = it },
                                        enabled = !isLocked,
                                        label = { Text("Nº Presupuesto *") },
                                        modifier = Modifier.fillMaxWidth(),
                                        leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        singleLine = true,
                                        shape = MaterialTheme.shapes.small,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        DatePickerField(
                                            value = quoteDate,
                                            onValueChange = { quoteDate = it },
                                            label = "Fecha *",
                                            enabled = !isLocked,
                                            modifier = Modifier.weight(1f)
                                        )
                                        DatePickerField(
                                            value = expirationDate,
                                            onValueChange = { expirationDate = it },
                                            label = "Vencimiento",
                                            enabled = !isLocked,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = quoteNumber,
                                        onValueChange = { quoteNumber = it },
                                        enabled = !isLocked,
                                        label = { Text("Nº Presupuesto *") },
                                        modifier = Modifier.weight(1f),
                                        leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        singleLine = true,
                                        shape = MaterialTheme.shapes.small,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Right) })
                                    )
                                    DatePickerField(
                                        value = quoteDate,
                                        onValueChange = { quoteDate = it },
                                        label = "Fecha *",
                                        enabled = !isLocked,
                                        modifier = Modifier.weight(1f)
                                    )
                                    DatePickerField(
                                        value = expirationDate,
                                        onValueChange = { expirationDate = it },
                                        label = "Vencimiento",
                                        enabled = !isLocked,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                },
                linesContent = {
                    quoteLines.forEachIndexed { index, state ->
                        key(state.key) {
                            DocumentLineCard(
                                index = index,
                                concept = state.line.concept,
                                sublines = state.line.sublines,
                                quantityText = state.quantityText,
                                unitPriceText = state.unitPriceText,
                                iva = state.line.iva,
                                lineSubtotal = state.line.totalWithoutIva,
                                showIva = true,
                                readOnly = isLocked,
                                onConceptChange = { newConcept ->
                                    quoteLines[index] = state.copy(line = state.line.copy(concept = newConcept))
                                },
                                onSublinesChange = { newSublines ->
                                    quoteLines[index] = state.copy(line = state.line.copy(sublines = newSublines))
                                },
                                onQuantityChange = { newQtyText ->
                                    val parsed = newQtyText.replace(",", ".").toDoubleOrNull() ?: 0.0
                                    quoteLines[index] = state.copy(
                                        line = state.line.copy(quantity = parsed),
                                        quantityText = newQtyText
                                    )
                                },
                                onUnitPriceChange = { newPriceText ->
                                    val parsed = newPriceText.replace(",", ".").toDoubleOrNull() ?: 0.0
                                    quoteLines[index] = state.copy(
                                        line = state.line.copy(unitPrice = parsed),
                                        unitPriceText = newPriceText
                                    )
                                },
                                onIvaChange = { newIva ->
                                    quoteLines[index] = state.copy(line = state.line.copy(iva = newIva))
                                },
                                onDelete = {
                                    quoteLines.removeAt(index)
                                }
                            )
                        }
                    }
                },
                addLineButton = if (!isLocked) {
                    {
                        FilledTonalButton(
                            onClick = {
                                quoteLines.add(
                                    LineUIState(
                                        key = nextKey++,
                                        line = QuoteLine(quantity = 1.0, concept = "", unitPrice = 0.0),
                                        quantityText = "1",
                                        unitPriceText = ""
                                    )
                                )
                            },
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Añadir línea")
                        }
                    }
                } else null,
                notesContent = {
                    SectionCard(
                        title = "Observaciones",
                        icon = Icons.AutoMirrored.Filled.Notes,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            readOnly = isLocked,
                            label = { Text("Condiciones o notas") },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 84.dp),
                            placeholder = { Text("Plazo de entrega, condiciones especiales...") },
                            maxLines = 6,
                            shape = MaterialTheme.shapes.small
                        )
                    }
                },
                totalsContent = {
                    DocumentTotalsFooter(
                        subtotalAmount = subtotalAmount,
                        totalAmount = totalAmount,
                        ivaBreakdown = ivaBreakdown,
                        totalLabel = "TOTAL",
                        showTaxDetails = true
                    )
                },
                primarySaveButton = if (!isLocked) {
                    {
                        Button(
                            onClick = saveAction,
                            enabled = canSave,
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (quote == null) "Guardar Presupuesto" else "Guardar Cambios")
                        }
                    }
                } else null
            )
        }

        if (showDeleteDialog && quote != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                title = { Text("Eliminar Presupuesto") },
                text = { Text("¿Estás seguro de que quieres eliminar el presupuesto ${quote.number}? Esta acción no se puede deshacer.") },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteDialog = false
                            onDelete(quote)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Eliminar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

data class LineUIState(
    val key: Long,
    val line: QuoteLine,
    val quantityText: String,
    val unitPriceText: String
)
