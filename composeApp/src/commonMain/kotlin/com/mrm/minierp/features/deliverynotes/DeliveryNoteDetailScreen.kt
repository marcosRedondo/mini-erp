package com.mrm.minierp.features.deliverynotes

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
import com.mrm.minierp.database.*
import com.mrm.minierp.models.*
import com.mrm.minierp.utils.PdfGenerator
import com.mrm.minierp.utils.parseLocalDateOrNull
import com.mrm.minierp.utils.toDisplayString
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun DeliveryNoteDetailScreen(
    clientRepository: ClientRepository,
    deliveryNoteRepository: DeliveryNoteRepository,
    companyRepository: CompanyRepository,
    quoteRepository: QuoteRepository,
    invoiceRepository: InvoiceRepository,
    deliveryNote: DeliveryNote? = null,
    fromQuoteId: Int? = null,
    fromInvoiceId: Int? = null,
    onSave: (DeliveryNote) -> Unit,
    onCancel: () -> Unit,
    onDelete: (DeliveryNote) -> Unit = {},
    onCreateClient: () -> Unit,
    onNavigateToQuote: (Int) -> Unit = {},
    onNavigateToInvoice: (Int) -> Unit = {},
    onNavigateToDashboard: () -> Unit = {}
) {
    val pdfGenerator = remember { PdfGenerator() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    var clients by remember { mutableStateOf<List<Client>>(clientRepository.getAllClients()) }
    var selectedClient by remember {
        mutableStateOf<Client?>(deliveryNote?.let { d -> clients.find { it.id == d.clientId } })
    }

    val createdClientId = clientRepository.lastCreatedClientId
    LaunchedEffect(createdClientId) {
        clients = clientRepository.getAllClients()
        if (createdClientId != null && deliveryNote == null) {
            clients.find { it.id == createdClientId }?.let {
                selectedClient = it
            }
            clientRepository.clearLastCreatedClientId()
        }
    }

    val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }
    var deliveryNoteDate by remember { mutableStateOf(deliveryNote?.date?.toString() ?: today.toString()) }
    var notes by remember { mutableStateOf(deliveryNote?.notes ?: "") }
    var deliveryNoteNumber by remember { mutableStateOf(deliveryNote?.number ?: "") }
    var currentQuoteId by remember { mutableStateOf(deliveryNote?.quoteId ?: fromQuoteId) }
    var currentInvoiceId by remember { mutableStateOf(deliveryNote?.invoiceId ?: fromInvoiceId) }

    var nextKey by remember { mutableStateOf(0L) }

    val deliveryNoteLines = remember {
        mutableStateListOf<DeliveryNoteLineUIState>().apply {
            if (deliveryNote != null) {
                addAll(
                    deliveryNote.lines.map {
                        DeliveryNoteLineUIState(
                            key = nextKey++,
                            line = it,
                            quantityText = if (it.quantity == 0.0) "" else it.quantity.toDisplayString(),
                            unitPriceText = if (it.unitPrice == 0.0) "" else it.unitPrice.toDisplayString()
                        )
                    }
                )
            } else if (isEmpty()) {
                add(
                    DeliveryNoteLineUIState(
                        key = nextKey++,
                        line = DeliveryNoteLine(quantity = 1.0, concept = "", unitPrice = 0.0),
                        quantityText = "1",
                        unitPriceText = ""
                    )
                )
            }
        }
    }

    val totalAmount = deliveryNoteLines.sumOf { it.line.total }

    LaunchedEffect(fromQuoteId) {
        if (fromQuoteId != null && deliveryNote == null) {
            val quote = quoteRepository.getQuoteById(fromQuoteId)
            if (quote != null) {
                selectedClient = clients.find { it.id == quote.clientId }
                notes = quote.notes
                deliveryNoteLines.clear()
                quote.lines.forEach { qLine ->
                    deliveryNoteLines.add(
                        DeliveryNoteLineUIState(
                            key = nextKey++,
                            line = DeliveryNoteLine(
                                quantity = qLine.quantity,
                                concept = qLine.concept,
                                detail = qLine.detail,
                                sublines = qLine.sublines,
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

    LaunchedEffect(fromInvoiceId) {
        if (fromInvoiceId != null && deliveryNote == null && fromQuoteId == null) {
            val inv = invoiceRepository.getInvoiceById(fromInvoiceId)
            if (inv != null) {
                selectedClient = clients.find { it.id == inv.clientId }
                notes = inv.notes
                deliveryNoteLines.clear()
                inv.lines.forEach { iLine ->
                    deliveryNoteLines.add(
                        DeliveryNoteLineUIState(
                            key = nextKey++,
                            line = DeliveryNoteLine(
                                quantity = iLine.quantity,
                                concept = iLine.concept,
                                detail = iLine.detail,
                                sublines = iLine.sublines,
                                unitPrice = iLine.unitPrice
                            ),
                            quantityText = iLine.quantity.toDisplayString(),
                            unitPriceText = iLine.unitPrice.toDisplayString()
                        )
                    )
                }
            }
        }
    }

    LaunchedEffect(selectedClient, deliveryNoteDate) {
        val client = selectedClient
        if (client != null && deliveryNote == null) {
            parseLocalDateOrNull(deliveryNoteDate)?.let { validDate ->
                deliveryNoteNumber = deliveryNoteRepository.getNextDeliveryNoteNumber(client.id, validDate.year)
            }
        }
    }

    var associatedQuote by remember { mutableStateOf<Quote?>(null) }
    LaunchedEffect(currentQuoteId) {
        if (currentQuoteId != null) {
            associatedQuote = quoteRepository.getQuoteById(currentQuoteId!!)
        }
    }

    var associatedInvoice by remember { mutableStateOf<Invoice?>(null) }
    LaunchedEffect(currentInvoiceId) {
        if (currentInvoiceId != null) {
            associatedInvoice = invoiceRepository.getInvoiceById(currentInvoiceId!!)
        }
    }

    var showPrintMenu by remember { mutableStateOf(false) }

    val parsedDate = parseLocalDateOrNull(deliveryNoteDate)
    val canSave = selectedClient != null &&
        deliveryNoteNumber.isNotBlank() &&
        deliveryNoteLines.isNotEmpty() &&
        parsedDate != null

    val saveAction: () -> Unit = {
        val client = selectedClient
        when {
            client == null -> scope.launch { snackbarHostState.showSnackbar("Selecciona un cliente antes de guardar") }
            deliveryNoteNumber.isBlank() -> scope.launch { snackbarHostState.showSnackbar("El número de albarán es obligatorio") }
            parsedDate == null -> scope.launch { snackbarHostState.showSnackbar("Revisa el formato de la fecha (AAAA-MM-DD)") }
            deliveryNoteLines.isEmpty() -> scope.launch { snackbarHostState.showSnackbar("Añade al menos una línea al albarán") }
            else -> {
                onSave(
                    DeliveryNote(
                        id = deliveryNote?.id ?: 0,
                        clientId = client.id,
                        quoteId = currentQuoteId,
                        invoiceId = currentInvoiceId,
                        number = deliveryNoteNumber.trim(),
                        date = parsedDate,
                        totalAmount = totalAmount,
                        notes = notes,
                        lines = deliveryNoteLines.map { it.line }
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
                title = if (deliveryNote == null) "Nuevo Albarán" else "Editar Albarán",
                subtitle = deliveryNoteNumber.takeIf { it.isNotBlank() },
                onBack = onCancel,
                backContentDescription = "Volver",
                actions = {
                    TooltipIconButton(
                        tooltip = "Ir al Dashboard",
                        onClick = onNavigateToDashboard,
                        icon = Icons.Default.Home,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (deliveryNote != null) {
                        TooltipIconButton(
                            tooltip = "Eliminar albarán",
                            onClick = { showDeleteDialog = true },
                            icon = Icons.Default.Delete,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box {
                        TooltipIconButton(
                            tooltip = "Opciones de impresión PDF",
                            onClick = { showPrintMenu = true },
                            enabled = deliveryNote != null && selectedClient != null,
                            icon = Icons.Default.Print,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        DropdownMenu(
                            expanded = showPrintMenu,
                            onDismissRequest = { showPrintMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Con datos de empresa") },
                                onClick = {
                                    showPrintMenu = false
                                    val client = selectedClient
                                    if (deliveryNote != null && client != null) {
                                        val company = companyRepository.getCompany()
                                        val docToPrint = if (parsedDate != null) {
                                            deliveryNote.copy(
                                                number = deliveryNoteNumber.ifBlank { deliveryNote.number },
                                                date = parsedDate,
                                                totalAmount = totalAmount,
                                                notes = notes,
                                                lines = deliveryNoteLines.map { it.line }
                                            )
                                        } else deliveryNote
                                        pdfGenerator.generateDeliveryNotePdf(company, client, docToPrint, includeCompanyDetails = true)
                                        scope.launch { snackbarHostState.showSnackbar("PDF de albarán generado") }
                                    }
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Business, contentDescription = null)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Sin datos de empresa (valorado/anónimo)") },
                                onClick = {
                                    showPrintMenu = false
                                    val client = selectedClient
                                    if (deliveryNote != null && client != null) {
                                        val company = companyRepository.getCompany()
                                        val docToPrint = if (parsedDate != null) {
                                            deliveryNote.copy(
                                                number = deliveryNoteNumber.ifBlank { deliveryNote.number },
                                                date = parsedDate,
                                                totalAmount = totalAmount,
                                                notes = notes,
                                                lines = deliveryNoteLines.map { it.line }
                                            )
                                        } else deliveryNote
                                        pdfGenerator.generateDeliveryNotePdf(company, client, docToPrint, includeCompanyDetails = false)
                                        scope.launch { snackbarHostState.showSnackbar("PDF de albarán generado") }
                                    }
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Person, contentDescription = null)
                                }
                            )
                        }
                    }
                    TooltipIconButton(
                        tooltip = "Guardar albarán",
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
                linesTitle = "Líneas del albarán",
                linesCount = deliveryNoteLines.size,
                showIva = false,
                bannerContent = {
                    if (currentQuoteId != null) {
                        LinkedDocumentBanner(
                            title = "Albarán vinculado a presupuesto",
                            subtitle = associatedQuote?.let { "Presupuesto Nº ${it.number} (pulsa para abrir)" }
                                ?: "Pulsa para ver el presupuesto de origen",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            icon = Icons.Default.Description,
                            onClick = { onNavigateToQuote(currentQuoteId!!) }
                        )
                    }

                    if (currentInvoiceId != null) {
                        LinkedDocumentBanner(
                            title = "Albarán vinculado a factura",
                            subtitle = associatedInvoice?.let { "Factura Nº ${it.number} (pulsa para abrir)" }
                                ?: "Pulsa para ver la factura asociada",
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            onClick = { onNavigateToInvoice(currentInvoiceId!!) }
                        )
                    }
                },
                metadataContent = {
                    SectionCard(
                        title = "Datos del albarán",
                        icon = Icons.Default.LocalShipping,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        ClientSelector(
                            clients = clients,
                            selectedClient = selectedClient,
                            onClientSelected = { selectedClient = it },
                            onCreateClient = onCreateClient,
                            enabled = deliveryNote == null
                        )

                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val isCompact = maxWidth < 460.dp
                            if (isCompact) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = deliveryNoteNumber,
                                        onValueChange = { deliveryNoteNumber = it },
                                        label = { Text("Nº Albarán *") },
                                        modifier = Modifier.fillMaxWidth(),
                                        leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        singleLine = true,
                                        shape = MaterialTheme.shapes.small,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                                    )
                                    DatePickerField(
                                        value = deliveryNoteDate,
                                        onValueChange = { deliveryNoteDate = it },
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
                                        value = deliveryNoteNumber,
                                        onValueChange = { deliveryNoteNumber = it },
                                        label = { Text("Nº Albarán *") },
                                        modifier = Modifier.weight(1f),
                                        leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        singleLine = true,
                                        shape = MaterialTheme.shapes.small,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Right) })
                                    )
                                    DatePickerField(
                                        value = deliveryNoteDate,
                                        onValueChange = { deliveryNoteDate = it },
                                        label = "Fecha *",
                                        modifier = Modifier.weight(1.2f)
                                    )
                                }
                            }
                        }
                    }
                },
                linesContent = {
                    deliveryNoteLines.forEachIndexed { index, state ->
                        key(state.key) {
                            DocumentLineCard(
                                index = index,
                                concept = state.line.concept,
                                sublines = state.line.sublines,
                                quantityText = state.quantityText,
                                unitPriceText = state.unitPriceText,
                                lineSubtotal = state.line.total,
                                showIva = false,
                                readOnly = false,
                                onConceptChange = { newConcept ->
                                    deliveryNoteLines[index] = state.copy(line = state.line.copy(concept = newConcept))
                                },
                                onSublinesChange = { newSublines ->
                                    deliveryNoteLines[index] = state.copy(line = state.line.copy(sublines = newSublines))
                                },
                                onQuantityChange = { newQtyText ->
                                    val parsed = newQtyText.replace(",", ".").toDoubleOrNull() ?: 0.0
                                    deliveryNoteLines[index] = state.copy(
                                        line = state.line.copy(quantity = parsed),
                                        quantityText = newQtyText
                                    )
                                },
                                onUnitPriceChange = { newPriceText ->
                                    val parsed = newPriceText.replace(",", ".").toDoubleOrNull() ?: 0.0
                                    deliveryNoteLines[index] = state.copy(
                                        line = state.line.copy(unitPrice = parsed),
                                        unitPriceText = newPriceText
                                    )
                                },
                                onDelete = {
                                    deliveryNoteLines.removeAt(index)
                                }
                            )
                        }
                    }
                },
                addLineButton = {
                    FilledTonalButton(
                        onClick = {
                            deliveryNoteLines.add(
                                DeliveryNoteLineUIState(
                                    key = nextKey++,
                                    line = DeliveryNoteLine(quantity = 1.0, concept = "", unitPrice = 0.0),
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
                        title = "Observaciones de entrega",
                        icon = Icons.AutoMirrored.Filled.Notes,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Observaciones") },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 84.dp),
                            placeholder = { Text("Instrucciones de entrega, bultos o destinatario...") },
                            maxLines = 6,
                            shape = MaterialTheme.shapes.small
                        )
                    }
                },
                totalsContent = {
                    DocumentTotalsFooter(
                        subtotalAmount = totalAmount,
                        totalAmount = totalAmount,
                        totalLabel = "TOTAL ALBARÁN",
                        showTaxDetails = false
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
                        Text(if (deliveryNote == null) "Guardar Albarán" else "Guardar Cambios")
                    }
                }
            )
        }

        if (showDeleteDialog && deliveryNote != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                title = { Text("Eliminar Albarán") },
                text = { Text("¿Estás seguro de que quieres eliminar el albarán ${deliveryNote.number}? Esta acción no se puede deshacer.") },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteDialog = false
                            onDelete(deliveryNote)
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

data class DeliveryNoteLineUIState(
    val key: Long,
    val line: DeliveryNoteLine,
    val quantityText: String,
    val unitPriceText: String
)
