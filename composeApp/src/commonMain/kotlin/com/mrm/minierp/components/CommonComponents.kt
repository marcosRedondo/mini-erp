package com.mrm.minierp.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mrm.minierp.database.ClientRepository
import com.mrm.minierp.ui.theme.ErpColors
import com.mrm.minierp.utils.parseLocalDateOrNull
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ErpTopAppBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    backContentDescription: String = "Volver",
    actions: @Composable RowScope.() -> Unit = {}
) {
    Column {
        // Sutil línea superior de acento de marca (ámbar cobre)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(MaterialTheme.colorScheme.secondary)
        )
        TopAppBar(
            title = {
                BrandTitle {
                    Column {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            },
            navigationIcon = {
                if (onBack != null) {
                    TooltipIconButton(
                        tooltip = backContentDescription,
                        onClick = onBack,
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
                navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TooltipIconButton(
    tooltip: String,
    onClick: () -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = LocalContentColor.current
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = {
            PlainTooltip {
                Text(tooltip)
            }
        },
        state = rememberTooltipState(),
        modifier = modifier
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tooltip,
                tint = if (enabled) tint else tint.copy(alpha = 0.38f)
            )
        }
    }
}

@Composable
fun VipBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = ErpColors.VipContainer,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, ErpColors.VipGold.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = ErpColors.VipGold,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = "VIP",
                style = MaterialTheme.typography.labelSmall,
                color = ErpColors.OnVipContainer,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    icon: ImageVector? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    headerTrailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (title != null || headerTrailing != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (icon != null) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column {
                            if (title != null) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (!subtitle.isNullOrBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    headerTrailing?.invoke()
                }
            }
            content()
        }
    }
}

@Composable
fun ErpEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(80.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(38.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 360.dp)
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            FilledTonalButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun ClientFilterDialog(
    clientRepository: ClientRepository,
    selectedIds: List<Int>,
    onDismiss: () -> Unit,
    onFiltersChanged: (List<Int>) -> Unit
) {
    val allClients = remember { clientRepository.getAllClients() }
    val currentSelected = remember { mutableStateListOf<Int>().apply { addAll(selectedIds) } }
    var searchQuery by remember { mutableStateOf("") }

    val filteredClients = remember(allClients, searchQuery) {
        if (searchQuery.isBlank()) allClients
        else allClients.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.taxId.contains(searchQuery, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filtrar por Clientes", fontWeight = FontWeight.Bold)
                if (currentSelected.isNotEmpty()) {
                    TextButton(onClick = { currentSelected.clear() }) {
                        Text("Limpiar (${currentSelected.size})")
                    }
                }
            }
        },
        text = {
            if (allClients.isEmpty()) {
                Text("No hay clientes registrados.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Buscar cliente o CIF...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        trailingIcon = if (searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda", modifier = Modifier.size(18.dp))
                                }
                            }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.small
                    )

                    if (filteredClients.isEmpty()) {
                        Text(
                            "Ningún cliente coincide con \"$searchQuery\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                            items(filteredClients, key = { it.id }) { client ->
                                val isChecked = currentSelected.contains(client.id)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            if (isChecked) currentSelected.remove(client.id)
                                            else currentSelected.add(client.id)
                                        }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { checked ->
                                            if (checked) {
                                                if (!currentSelected.contains(client.id)) currentSelected.add(client.id)
                                            } else {
                                                currentSelected.remove(client.id)
                                            }
                                        }
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                client.name,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (client.isVip) {
                                                VipBadge()
                                            }
                                        }
                                        if (client.taxId.isNotBlank()) {
                                            Text(
                                                client.taxId,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onFiltersChanged(currentSelected.toList()) }) {
                Text(if (currentSelected.isEmpty()) "Ver todos" else "Aplicar (${currentSelected.size})")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DocumentSearchHeader(
    numberQuery: String,
    onNumberQueryChange: (String) -> Unit,
    contentQuery: String,
    onContentQueryChange: (String) -> Unit,
    selectedClientIds: List<Int>,
    clientRepository: ClientRepository,
    onOpenClientFilter: () -> Unit,
    onRemoveClient: (Int) -> Unit,
    onClearClients: () -> Unit,
    numberLabel: String = "Nº documento",
    contentLabel: String = "Concepto o detalle"
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isCompact = maxWidth < 520.dp
                if (isCompact) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = numberQuery,
                                onValueChange = onNumberQueryChange,
                                label = { Text(numberLabel) },
                                modifier = Modifier.weight(1f),
                                leadingIcon = { Icon(Icons.Default.Tag, null, modifier = Modifier.size(18.dp)) },
                                trailingIcon = if (numberQuery.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { onNumberQueryChange("") }) {
                                            Icon(Icons.Default.Close, "Limpiar", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                } else null,
                                singleLine = true,
                                shape = MaterialTheme.shapes.small
                            )
                            ClientFilterButton(
                                selectedCount = selectedClientIds.size,
                                onClick = onOpenClientFilter
                            )
                        }
                        OutlinedTextField(
                            value = contentQuery,
                            onValueChange = onContentQueryChange,
                            label = { Text(contentLabel) },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp)) },
                            trailingIcon = if (contentQuery.isNotEmpty()) {
                                {
                                    IconButton(onClick = { onContentQueryChange("") }) {
                                        Icon(Icons.Default.Close, "Limpiar", modifier = Modifier.size(18.dp))
                                    }
                                }
                            } else null,
                            singleLine = true,
                            shape = MaterialTheme.shapes.small
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = numberQuery,
                            onValueChange = onNumberQueryChange,
                            label = { Text(numberLabel) },
                            modifier = Modifier.weight(1f),
                            leadingIcon = { Icon(Icons.Default.Tag, null, modifier = Modifier.size(18.dp)) },
                            trailingIcon = if (numberQuery.isNotEmpty()) {
                                {
                                    IconButton(onClick = { onNumberQueryChange("") }) {
                                        Icon(Icons.Default.Close, "Limpiar", modifier = Modifier.size(18.dp))
                                    }
                                }
                            } else null,
                            singleLine = true,
                            shape = MaterialTheme.shapes.small
                        )
                        OutlinedTextField(
                            value = contentQuery,
                            onValueChange = onContentQueryChange,
                            label = { Text(contentLabel) },
                            modifier = Modifier.weight(1.6f),
                            leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp)) },
                            trailingIcon = if (contentQuery.isNotEmpty()) {
                                {
                                    IconButton(onClick = { onContentQueryChange("") }) {
                                        Icon(Icons.Default.Close, "Limpiar", modifier = Modifier.size(18.dp))
                                    }
                                }
                            } else null,
                            singleLine = true,
                            shape = MaterialTheme.shapes.small
                        )
                        ClientFilterButton(
                            selectedCount = selectedClientIds.size,
                            onClick = onOpenClientFilter,
                            showLabel = true
                        )
                    }
                }
            }

            if (selectedClientIds.isNotEmpty()) {
                val clients = remember(selectedClientIds.toList()) {
                    selectedClientIds.mapNotNull { id -> clientRepository.getClientById(id) }
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    clients.forEach { client ->
                        InputChip(
                            selected = true,
                            onClick = { onRemoveClient(client.id) },
                            label = { Text(client.name, style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = {
                                Icon(Icons.Default.Person, null, modifier = Modifier.size(14.dp))
                            },
                            trailingIcon = {
                                Icon(Icons.Default.Close, "Quitar filtro", modifier = Modifier.size(14.dp))
                            }
                        )
                    }
                    TextButton(
                        onClick = onClearClients,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Limpiar filtros", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun ClientFilterButton(
    selectedCount: Int,
    onClick: () -> Unit,
    showLabel: Boolean = false
) {
    val hasFilters = selectedCount > 0
    FilledTonalButton(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = if (hasFilters) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (hasFilters) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Icon(Icons.Default.FilterList, contentDescription = "Filtrar por cliente", modifier = Modifier.size(18.dp))
        if (showLabel || hasFilters) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = when {
                    showLabel && hasFilters -> "Clientes ($selectedCount)"
                    showLabel -> "Clientes"
                    else -> "$selectedCount"
                },
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Next,
    onNext: (() -> Unit)? = null
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val parsedDate = remember(value) { parseLocalDateOrNull(value) }
    val isError = value.isNotBlank() && parsedDate == null

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            placeholder = { Text("AAAA-MM-DD") },
            enabled = enabled,
            isError = isError,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small,
            trailingIcon = {
                if (enabled) {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Seleccionar fecha en calendario",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = imeAction),
            keyboardActions = KeyboardActions(onNext = { onNext?.invoke() })
        )
        if (isError) {
            Text(
                text = "Usa formato AAAA-MM-DD",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 12.dp, top = 2.dp)
            )
        }
    }

    if (showDatePicker) {
        val initialMillis = remember(parsedDate) {
            parsedDate?.atStartOfDayIn(TimeZone.UTC)?.toEpochMilliseconds()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val pickedDate: LocalDate = Instant
                                .fromEpochMilliseconds(millis)
                                .toLocalDateTime(TimeZone.UTC)
                                .date
                            onValueChange(pickedDate.toString())
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
