package com.mrm.minierp.features.invoices

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mrm.minierp.components.*
import com.mrm.minierp.database.ClientRepository
import com.mrm.minierp.database.CompanyRepository
import com.mrm.minierp.database.InvoiceRepository
import com.mrm.minierp.database.QuoteRepository
import com.mrm.minierp.models.Client
import com.mrm.minierp.models.Invoice
import com.mrm.minierp.models.InvoiceLine
import com.mrm.minierp.models.Quote
import com.mrm.minierp.utils.PdfGenerator
import com.mrm.minierp.utils.parseLocalDateOrNull
import com.mrm.minierp.utils.toDisplayString
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun InvoiceDetailScreen(
    clientRepository: ClientRepository,
    invoiceRepository: InvoiceRepository,
    companyRepository: CompanyRepository,
    quoteRepository: QuoteRepository,
    invoice: Invoice? = null,
    fromQuoteId: Int? = null,
    onSave: (Invoice) -> Unit,
    onCancel: () -> Unit,
    onDelete: (Invoice) -> Unit = {},
    onCreateClient: () -> Unit,
    onNavigateToQuote: (Int) -> Unit = {},
    onNavigateToDashboard: () -> Unit = {}
) {
    val pdfGenerator = remember { PdfGenerator() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    var clients by remember { mutableStateOf<List<Client>>(clientRepository.getAllClients()) }
    var selectedClient by remember {
        mutableStateOf<Client?>(invoice?.let { i -> clients.find { it.id == i.clientId } })
    }

    val createdClientId = clientRepository.lastCreatedClientId
    LaunchedEffect(createdClientId) {
        clients = clientRepository.getAllClients()
        if (createdClientId != null && invoice == null) {
            clients.find { it.id == createdClientId }?.let {
                selectedClient = it
            }
            clientRepository.clearLastCreatedClientId()
        }
    }

    val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }
    var invoiceDate by remember { mutableStateOf(invoice?.date?.toString() ?: today.toString()) }
    var notes by remember { mutableStateOf(invoice?.notes ?: "") }
    var invoiceNumber by remember { mutableStateOf(invoice?.number ?: "") }
    var currentQuoteId by remember { mutableStateOf(invoice?.quoteId ?: fromQuoteId) }

    var nextKey by remember { mutableStateOf(0L) }

    val invoiceLines = remember {
        mutableStateListOf<InvoiceLineUIState>().apply {
            if (invoice != null) {
                addAll(
                    invoice.lines.map {
                        InvoiceLineUIState(
                            key = nextKey++,
                            line = it,
                            quantityText = if (it.quantity == 0.0) "" else it.quantity.toDisplayString(),
                            unitPriceText = if (it.unitPrice == 0.0) "" else it.unitPrice.toDisplayString()
                        )
                    }
                )
            } else if (isEmpty()) {
                add(
                    InvoiceLineUIState(
                        key = nextKey++,
                        line = InvoiceLine(quantity = 1.0, concept = "", unitPrice = 0.0),
                        quantityText = "1",
                        unitPriceText = ""
                    )
                )
            }
        }
    }

    val totalAmount = invoiceLines.sumOf { it.line.totalWithIva }
    val subtotalAmount = invoiceLines.sumOf { it.line.totalWithoutIva }
    val ivaBreakdown = invoiceLines.groupBy { it.line.iva }.mapValues { (_, states) ->
        val base = states.sumOf { it.line.totalWithoutIva }
        val quota = states.sumOf { it.line.ivaAmount }
        Pair(base, quota)
    }

    LaunchedEffect(fromQuoteId) {
        if (fromQuoteId != null && invoice == null) {
            val quote = quoteRepository.getQuoteById(fromQuoteId)
            if (quote != null) {
                selectedClient = clients.find { it.id == quote.clientId }
                notes = quote.notes
                invoiceLines.clear()
                quote.lines.forEach { qLine ->
                    invoiceLines.add(
                        InvoiceLineUIState(
                            key = nextKey++,
                            line = InvoiceLine(
                                quantity = qLine.quantity,
                                concept = qLine.concept,
                                detail = qLine.detail,
                                sublines = qLine.sublines,
                                iva = qLine.iva,
                                unitPrice = qLine.unitPrice
                            ),
                            quantityText = qLine.quantity.toDisplayString(),
                            unitPriceText = qLine.unitPrice.toDisplayString()
                        )
                    )
                }
            }
        }
    }

    LaunchedEffect(selectedClient, invoiceDate) {
        val client = selectedClient
        if (client != null && invoice == null) {
            parseLocalDateOrNull(invoiceDate)?.let { validDate ->
                invoiceNumber = invoiceRepository.getNextInvoiceNumber(client.id, validDate.year)
            }
        }
    }

    var associatedQuote by remember { mutableStateOf<Quote?>(null) }
    LaunchedEffect(currentQuoteId) {
        if (currentQuoteId != null) {
            associatedQuote = quoteRepository.getQuoteById(currentQuoteId!!)
        }
    }

    val parsedDate = parseLocalDateOrNull(invoiceDate)
    val canSave = selectedClient != null &&
        invoiceNumber.isNotBlank() &&
        invoiceLines.isNotEmpty() &&
        parsedDate != null

    val saveAction: () -> Unit = {
        val client = selectedClient
        when {
            client == null -> scope.launch { snackbarHostState.showSnackbar("Selecciona un cliente antes de guardar") }
            invoiceNumber.isBlank() -> scope.launch { snackbarHostState.showSnackbar("El número de factura es obligatorio") }
            parsedDate == null -> scope.launch { snackbarHostState.showSnackbar("Revisa el formato de la fecha (AAAA-MM-DD)") }
            invoiceLines.isEmpty() -> scope.launch { snackbarHostState.showSnackbar("Añade al menos una línea a la factura") }
            else -> {
                onSave(
                    Invoice(
                        id = invoice?.id ?: 0,
                        clientId = client.id,
                        quoteId = currentQuoteId,
                        number = invoiceNumber.trim(),
                        date = parsedDate,
                        totalAmount = totalAmount,
                        notes = notes,
                        lines = invoiceLines.map { it.line }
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
                title = if (invoice == null) "Nueva Factura" else "Editar Factura",
                subtitle = invoiceNumber.takeIf { it.isNotBlank() },
                onBack = onCancel,
                backContentDescription = "Volver",
                actions = {
                    TooltipIconButton(
                        tooltip = "Ir al Dashboard",
                        onClick = onNavigateToDashboard,
                        icon = Icons.Default.Home,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (invoice != null) {
                        TooltipIconButton(
                            tooltip = "Eliminar factura",
                            onClick = { showDeleteDialog = true },
                            icon = Icons.Default.Delete,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TooltipIconButton(
                        tooltip = "Imprimir PDF",
                        onClick = {
                            val client = selectedClient
                            if (invoice != null && client != null) {
                                val company = companyRepository.getCompany()
                                val docToPrint = if (parsedDate != null) {
                                    invoice.copy(
                                        number = invoiceNumber.ifBlank { invoice.number },
                                        date = parsedDate,
                                        totalAmount = totalAmount,
                                        notes = notes,
                                        lines = invoiceLines.map { it.line }
                                    )
                                } else invoice
                                pdfGenerator.generateInvoicePdf(company, client, docToPrint)
                                scope.launch { snackbarHostState.showSnackbar("PDF de factura generado") }
                            }
                        },
                        enabled = invoice != null && selectedClient != null,
                        icon = Icons.Default.Print,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TooltipIconButton(
                        tooltip = "Guardar factura",
                        onClick = saveAction,
                        enabled = canSave,
                        icon = Icons.Default.Save,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            DocumentDetailWorkspace(
                linesTitle = "Líneas de factura",
                linesCount = invoiceLines.size,
                showIva = true,
                bannerContent = {
                    if (currentQuoteId != null) {
                        LinkedDocumentBanner(
                            title = "Factura vinculada a presupuesto",
                            subtitle = associatedQuote?.let { "Presupuesto Nº ${it.number} (pulsa para abrir)" }
                                ?: "Pulsa para ver el presupuesto de origen",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            icon = Icons.Default.Description,
                            onClick = { onNavigateToQuote(currentQuoteId!!) }
                        )
                    }
                },
                metadataContent = {
                    SectionCard(
                        title = "Datos de la factura",
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        ClientSelector(
                            clients = clients,
                            selectedClient = selectedClient,
                            onClientSelected = { selectedClient = it },
                            onCreateClient = onCreateClient,
                            enabled = invoice == null
                        )

                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val isCompact = maxWidth < 460.dp
                            if (isCompact) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = invoiceNumber,
                                        onValueChange = { invoiceNumber = it },
                                        label = { Text("Nº Factura *") },
                                        modifier = Modifier.fillMaxWidth(),
                                        leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        singleLine = true,
                                        shape = MaterialTheme.shapes.small,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                                    )
                                    DatePickerField(
                                        value = invoiceDate,
                                        onValueChange = { invoiceDate = it },
                                        label = "Fecha *",
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    OutlinedTextField(
                                        value = invoiceNumber,
                                        onValueChange = { invoiceNumber = it },
                                        label = { Text("Nº Factura *") },
                                        modifier = Modifier.weight(1f),
                                        leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        singleLine = true,
                                        shape = MaterialTheme.shapes.small,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Right) })
                                    )
                                    DatePickerField(
                                        value = invoiceDate,
                                        onValueChange = { invoiceDate = it },
                                        label = "Fecha *",
                                        modifier = Modifier.weight(1.2f)
                                    )
                                }
                            }
                        }
                    }
                },
                linesContent = {
                    invoiceLines.forEachIndexed { index, state ->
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
                                readOnly = false,
                                onConceptChange = { newConcept ->
                                    invoiceLines[index] = state.copy(line = state.line.copy(concept = newConcept))
                                },
                                onSublinesChange = { newSublines ->
                                    invoiceLines[index] = state.copy(line = state.line.copy(sublines = newSublines))
                                },
                                onQuantityChange = { newQtyText ->
                                    val parsed = newQtyText.replace(",", ".").toDoubleOrNull() ?: 0.0
                                    invoiceLines[index] = state.copy(
                                        line = state.line.copy(quantity = parsed),
                                        quantityText = newQtyText
                                    )
                                },
                                onUnitPriceChange = { newPriceText ->
                                    val parsed = newPriceText.replace(",", ".").toDoubleOrNull() ?: 0.0
                                    invoiceLines[index] = state.copy(
                                        line = state.line.copy(unitPrice = parsed),
                                        unitPriceText = newPriceText
                                    )
                                },
                                onIvaChange = { newIva ->
                                    invoiceLines[index] = state.copy(line = state.line.copy(iva = newIva))
                                },
                                onDelete = {
                                    invoiceLines.removeAt(index)
                                }
                            )
                        }
                    }
                },
                addLineButton = {
                    FilledTonalButton(
                        onClick = {
                            invoiceLines.add(
                                InvoiceLineUIState(
                                    key = nextKey++,
                                    line = InvoiceLine(quantity = 1.0, concept = "", unitPrice = 0.0),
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
                },
                notesContent = {
                    SectionCard(
                        title = "Observaciones",
                        icon = Icons.AutoMirrored.Filled.Notes,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Forma de pago / notas") },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 84.dp),
                            placeholder = { Text("IBAN, condiciones de pago o comentarios...") },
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
                primarySaveButton = {
                    Button(
                        onClick = saveAction,
                        enabled = canSave,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (invoice == null) "Guardar Factura" else "Guardar Cambios")
                    }
                }
            )
        }

        if (showDeleteDialog && invoice != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                title = { Text("Eliminar Factura") },
                text = { Text("¿Estás seguro de que quieres eliminar la factura ${invoice.number}? Esta acción no se puede deshacer.") },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteDialog = false
                            onDelete(invoice)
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

data class InvoiceLineUIState(
    val key: Long,
    val line: InvoiceLine,
    val quantityText: String,
    val unitPriceText: String
)
