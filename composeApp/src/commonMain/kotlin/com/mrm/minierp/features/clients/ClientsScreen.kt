package com.mrm.minierp.features.clients

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mrm.minierp.components.ErpEmptyState
import com.mrm.minierp.components.ErpTopAppBar
import com.mrm.minierp.components.VerticalScrollbar
import com.mrm.minierp.components.VipBadge
import com.mrm.minierp.database.ClientRepository
import com.mrm.minierp.models.Client
import com.mrm.minierp.ui.theme.ErpColors

@Composable
fun ClientsScreen(
    repository: ClientRepository,
    forceRefresh: Int = 0,
    onBack: () -> Unit,
    onAddClient: () -> Unit,
    onClientClick: (Int) -> Unit
) {
    val allClients = remember(forceRefresh, repository) { repository.getAllClients() }
    val vipCount = remember(allClients) { allClients.count { it.isVip } }

    var searchQuery by remember { mutableStateOf("") }
    var onlyVip by remember { mutableStateOf(false) }

    val filteredClients = remember(allClients, searchQuery, onlyVip) {
        allClients.filter { client ->
            val matchesVip = !onlyVip || client.isVip
            val matchesQuery = searchQuery.isBlank() ||
                client.name.contains(searchQuery, ignoreCase = true) ||
                client.taxId.contains(searchQuery, ignoreCase = true) ||
                client.phone.contains(searchQuery, ignoreCase = true) ||
                client.email.contains(searchQuery, ignoreCase = true)
            matchesVip && matchesQuery
        }
    }

    val lazyListState = rememberLazyListState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ErpTopAppBar(
                title = "Clientes",
                subtitle = if (allClients.isEmpty()) "Sin registros" else "${allClients.size} clientes · $vipCount VIP",
                onBack = onBack
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClient,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                text = { Text("Nuevo cliente", fontWeight = FontWeight.SemiBold) }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.widthIn(max = 960.dp).fillMaxSize()
            ) {
                // Barra de búsqueda y filtro VIP
                if (allClients.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Buscar por nombre, CIF/NIF, teléfono o email...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                trailingIcon = if (searchQuery.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                } else null,
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.small
                            )

                            FilterChip(
                                selected = onlyVip,
                                onClick = { onlyVip = !onlyVip },
                                label = { Text("Solo VIP") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (onlyVip) ErpColors.VipGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            )
                        }
                    }
                }

                if (allClients.isEmpty()) {
                    ErpEmptyState(
                        icon = Icons.Default.PeopleOutline,
                        title = "Aún no tienes clientes",
                        subtitle = "Añade tu primer cliente para empezar a emitir presupuestos, facturas y albaranes rápidamente.",
                        actionLabel = "Añadir primer cliente",
                        onAction = onAddClient
                    )
                } else if (filteredClients.isEmpty()) {
                    ErpEmptyState(
                        icon = Icons.Default.SearchOff,
                        title = "Sin coincidencias",
                        subtitle = "No se encontraron clientes con los criterios de búsqueda aplicados.",
                        actionLabel = "Limpiar filtros",
                        onAction = {
                            searchQuery = ""
                            onlyVip = false
                        }
                    )
                } else {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        LazyColumn(
                            state = lazyListState,
                            modifier = Modifier.fillMaxSize().padding(end = 10.dp),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredClients, key = { it.id }) { client ->
                                ClientCard(
                                    client = client,
                                    onClick = { onClientClick(client.id) }
                                )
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClientCard(
    client: Client,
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
        border = BorderStroke(
            width = 1.dp,
            color = if (client.isVip) ErpColors.VipGold.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val initials = remember(client.name) {
                client.name.trim().split(Regex("\\s+"))
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercaseChar().toString() }
                    .ifBlank { "?" }
            }

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        if (client.isVip) ErpColors.VipContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (client.isVip) ErpColors.OnVipContainer else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = client.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (client.isVip) {
                        VipBadge()
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ClientMetaTag(
                        icon = Icons.Default.Badge,
                        text = client.taxId.ifBlank { "Sin CIF/NIF" },
                        muted = client.taxId.isBlank()
                    )
                    if (client.phone.isNotBlank()) {
                        ClientMetaTag(icon = Icons.Default.Phone, text = client.phone)
                    }
                    if (client.email.isNotBlank()) {
                        ClientMetaTag(icon = Icons.Default.Email, text = client.email)
                    }
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Ver detalles",
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ClientMetaTag(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    muted: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(13.dp),
            tint = if (muted) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = if (muted) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
