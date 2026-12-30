package com.mrm.minierp.features.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mrm.minierp.UpdateManager
import com.mrm.minierp.components.ErpTopAppBar
import com.mrm.minierp.components.TooltipIconButton
import com.mrm.minierp.components.VerticalScrollbar
import com.mrm.minierp.database.*
import com.mrm.minierp.models.Company
import com.mrm.minierp.ui.theme.ErpColors
import com.mrm.minierp.utils.formatCurrency
import com.mrm.minierp.utils.toSpanishFormat
import kotlinx.datetime.LocalDate
import minierp.composeapp.generated.resources.Res
import minierp.composeapp.generated.resources.mini_erp_symbol
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.painterResource
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

private data class RecentActivityItem(
    val id: Int,
    val typeLabel: String,
    val number: String,
    val clientName: String,
    val date: LocalDate,
    val totalAmount: Double,
    val accentColor: Color,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalEncodingApi::class, ExperimentalResourceApi::class)
@Composable
fun DashboardScreen(
    companyRepository: CompanyRepository,
    clientRepository: ClientRepository,
    quoteRepository: QuoteRepository,
    invoiceRepository: InvoiceRepository,
    deliveryNoteRepository: DeliveryNoteRepository,
    onNavigateToClients: () -> Unit,
    onNavigateToQuotes: () -> Unit,
    onNavigateToInvoices: () -> Unit,
    onNavigateToDeliveryNotes: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNewClient: () -> Unit,
    onNewQuote: () -> Unit,
    onNewInvoice: () -> Unit,
    onNewDeliveryNote: () -> Unit,
    onEditQuote: (Int) -> Unit,
    onEditInvoice: (Int) -> Unit,
    onEditDeliveryNote: (Int) -> Unit
) {
    val company by remember(companyRepository) { mutableStateOf(companyRepository.getCompany()) }
    val clients = remember(clientRepository) { clientRepository.getAllClients() }
    val vipCount = remember(clients) { clients.count { it.isVip } }
    val quotesCount = remember(quoteRepository) { quoteRepository.getTotalQuotesCount() }
    val invoicesCount = remember(invoiceRepository) { invoiceRepository.getTotalInvoicesCount() }
    val deliveryNotesCount = remember(deliveryNoteRepository) { deliveryNoteRepository.getTotalDeliveryNotesCount() }

    val recentItems = remember(quoteRepository, invoiceRepository, deliveryNoteRepository) {
        val q = quoteRepository.getRecentQuotesWithClient(3).map {
            RecentActivityItem(
                id = it.quote.id,
                typeLabel = "Presupuesto",
                number = it.quote.number,
                clientName = it.clientName,
                date = it.quote.date,
                totalAmount = it.quote.totalAmount,
                accentColor = ErpColors.QuotesAccent,
                icon = Icons.Default.Description,
                onClick = { onEditQuote(it.quote.id) }
            )
        }
        val i = invoiceRepository.getRecentInvoicesWithClient(3).map {
            RecentActivityItem(
                id = it.invoice.id,
                typeLabel = "Factura",
                number = it.invoice.number,
                clientName = it.clientName,
                date = it.invoice.date,
                totalAmount = it.invoice.totalAmount,
                accentColor = ErpColors.InvoicesAccent,
                icon = Icons.Default.ReceiptLong,
                onClick = { onEditInvoice(it.invoice.id) }
            )
        }
        val d = deliveryNoteRepository.getRecentDeliveryNotesWithClient(3).map {
            RecentActivityItem(
                id = it.deliveryNote.id,
                typeLabel = "Albarán",
                number = it.deliveryNote.number,
                clientName = it.clientName,
                date = it.deliveryNote.date,
                totalAmount = it.deliveryNote.totalAmount,
                accentColor = ErpColors.DeliveryAccent,
                icon = Icons.Default.LocalShipping,
                onClick = { onEditDeliveryNote(it.deliveryNote.id) }
            )
        }
        (i + q + d).sortedByDescending { it.date }.take(5)
    }

    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ErpTopAppBar(
                title = "MiniERP",
                subtitle = company.name.takeIf { it.isNotBlank() } ?: "Panel de gestión",
                actions = {
                    TooltipIconButton(
                        tooltip = "Configuración",
                        onClick = onNavigateToSettings,
                        icon = Icons.Default.Settings,
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 1200.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    // Cabecera de empresa y bienvenida
                    CompanyWelcomeCard(
                        company = company,
                        onOpenSettings = onNavigateToSettings
                    )

                    // Acciones rápidas de creación
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Acciones rápidas",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickActionChip(
                                label = "Nuevo Presupuesto",
                                icon = Icons.Default.PostAdd,
                                containerColor = ErpColors.QuotesAccentContainer,
                                contentColor = ErpColors.QuotesAccent,
                                onClick = onNewQuote
                            )
                            QuickActionChip(
                                label = "Nueva Factura",
                                icon = Icons.Default.ReceiptLong,
                                containerColor = ErpColors.InvoicesAccentContainer,
                                contentColor = ErpColors.InvoicesAccent,
                                onClick = onNewInvoice
                            )
                            QuickActionChip(
                                label = "Nuevo Albarán",
                                icon = Icons.Default.LocalShipping,
                                containerColor = ErpColors.DeliveryAccentContainer,
                                contentColor = ErpColors.DeliveryAccent,
                                onClick = onNewDeliveryNote
                            )
                            QuickActionChip(
                                label = "Nuevo Cliente",
                                icon = Icons.Default.PersonAdd,
                                containerColor = ErpColors.ClientsAccentContainer,
                                contentColor = ErpColors.ClientsAccent,
                                onClick = onNewClient
                            )
                        }
                    }

                    // Módulos principales con métricas
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Módulos de gestión",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val columns = when {
                                maxWidth >= 820.dp -> 3
                                maxWidth >= 520.dp -> 2
                                else -> 1
                            }

                            val modules = listOf(
                                DashboardModuleData(
                                    title = "Clientes",
                                    subtitle = "Cartera de clientes y contactos",
                                    metricValue = clients.size.toString(),
                                    metricLabel = if (vipCount > 0) "$vipCount VIP" else "registrados",
                                    icon = Icons.Default.People,
                                    accentColor = ErpColors.ClientsAccent,
                                    containerColor = ErpColors.ClientsAccentContainer,
                                    onClick = onNavigateToClients
                                ),
                                DashboardModuleData(
                                    title = "Presupuestos",
                                    subtitle = "Ofertas y conversión a factura",
                                    metricValue = quotesCount.toString(),
                                    metricLabel = if (quotesCount == 1L) "presupuesto" else "presupuestos",
                                    icon = Icons.Default.Description,
                                    accentColor = ErpColors.QuotesAccent,
                                    containerColor = ErpColors.QuotesAccentContainer,
                                    onClick = onNavigateToQuotes
                                ),
                                DashboardModuleData(
                                    title = "Facturas",
                                    subtitle = "Facturación e impresión PDF",
                                    metricValue = invoicesCount.toString(),
                                    metricLabel = if (invoicesCount == 1L) "factura" else "facturas",
                                    icon = Icons.Default.Receipt,
                                    accentColor = ErpColors.InvoicesAccent,
                                    containerColor = ErpColors.InvoicesAccentContainer,
                                    onClick = onNavigateToInvoices
                                ),
                                DashboardModuleData(
                                    title = "Albaranes",
                                    subtitle = "Entregas y notas de envío",
                                    metricValue = deliveryNotesCount.toString(),
                                    metricLabel = if (deliveryNotesCount == 1L) "albarán" else "albaranes",
                                    icon = Icons.Default.LocalShipping,
                                    accentColor = ErpColors.DeliveryAccent,
                                    containerColor = ErpColors.DeliveryAccentContainer,
                                    onClick = onNavigateToDeliveryNotes
                                ),
                                DashboardModuleData(
                                    title = "Configuración",
                                    subtitle = "Datos fiscales, logo y carpeta DB",
                                    metricValue = if (company.name.isNotBlank()) "Listo" else "Pendiente",
                                    metricLabel = "perfil de empresa",
                                    icon = Icons.Default.Settings,
                                    accentColor = ErpColors.SettingsAccent,
                                    containerColor = ErpColors.SettingsAccentContainer,
                                    onClick = onNavigateToSettings
                                )
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                modules.chunked(columns).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        rowItems.forEach { module ->
                                            DashboardModuleCard(
                                                module = module,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(columns - rowItems.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Actividad reciente
                    if (recentItems.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Documentos recientes",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                            ) {
                                Column {
                                    recentItems.forEachIndexed { idx, item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(onClick = item.onClick)
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(item.accentColor.copy(alpha = 0.12f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = item.icon,
                                                    contentDescription = null,
                                                    tint = item.accentColor,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = item.number,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = item.accentColor
                                                    )
                                                    Surface(
                                                        color = item.accentColor.copy(alpha = 0.1f),
                                                        shape = RoundedCornerShape(5.dp)
                                                    ) {
                                                        Text(
                                                            text = item.typeLabel,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = item.accentColor,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = item.clientName,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = formatCurrency(item.totalAmount),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = item.date.toSpanishFormat(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Icon(
                                                Icons.Default.ChevronRight,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        if (idx < recentItems.lastIndex) {
                                            HorizontalDivider(
                                                modifier = Modifier.padding(horizontal = 16.dp),
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Pie con versión
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "MiniERP v${UpdateManager.APP_VERSION}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            VerticalScrollbar(
                scrollState = scrollState,
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight()
            )
        }
    }
}

@OptIn(ExperimentalEncodingApi::class, ExperimentalResourceApi::class)
@Composable
private fun CompanyWelcomeCard(
    company: Company,
    onOpenSettings: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val logoBitmap = remember(company.logoBase64) {
                company.logoBase64?.let { b64 ->
                    try {
                        Base64.decode(b64).decodeToImageBitmap()
                    } catch (_: Exception) {
                        null
                    }
                }
            }

            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(14.dp),
                color = if (logoBitmap != null) MaterialTheme.colorScheme.primaryContainer else Color.White,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                if (logoBitmap != null) {
                    Image(
                        bitmap = logoBitmap,
                        contentDescription = "Logo de empresa",
                        modifier = Modifier.fillMaxSize().padding(4.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Image(
                        painter = painterResource(Res.drawable.mini_erp_symbol),
                        contentDescription = "MiniERP",
                        modifier = Modifier.fillMaxSize().padding(6.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (company.name.isNotBlank()) "Bienvenido, ${company.name}" else "Bienvenido a MiniERP",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val infoLine = listOfNotNull(
                    company.nif.takeIf { it.isNotBlank() }?.let { "NIF: $it" },
                    company.email.takeIf { it.isNotBlank() }
                ).joinToString(" · ")
                Text(
                    text = infoLine.ifBlank { "Gestiona clientes, presupuestos, facturas y albaranes desde un mismo lugar." },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (company.name.isBlank()) {
                FilledTonalButton(onClick = onOpenSettings) {
                    Text("Configurar")
                }
            }
        }
    }
}

@Composable
private fun QuickActionChip(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private data class DashboardModuleData(
    val title: String,
    val subtitle: String,
    val metricValue: String,
    val metricLabel: String,
    val icon: ImageVector,
    val accentColor: Color,
    val containerColor: Color,
    val onClick: () -> Unit
)

@Composable
private fun DashboardModuleCard(
    module: DashboardModuleData,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = module.onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(module.containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = module.icon,
                        contentDescription = null,
                        tint = module.accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = module.metricValue,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = module.accentColor
                    )
                    Text(
                        text = module.metricLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = module.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = module.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
