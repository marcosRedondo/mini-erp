package com.mrm.minierp.features.clients

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mrm.minierp.components.ErpTopAppBar
import com.mrm.minierp.components.SectionCard
import com.mrm.minierp.components.TooltipIconButton
import com.mrm.minierp.components.VerticalScrollbar
import com.mrm.minierp.models.Client
import com.mrm.minierp.ui.theme.ErpColors

@Composable
fun ClientDetailScreen(
    client: Client? = null,
    onSave: (Client) -> Unit,
    onCancel: () -> Unit,
    onDelete: (Client) -> Unit = {},
    onNavigateToDashboard: () -> Unit = {}
) {
    var name by remember { mutableStateOf(client?.name ?: "") }
    var taxId by remember { mutableStateOf(client?.taxId ?: "") }
    var address by remember { mutableStateOf(client?.address ?: "") }
    var phone by remember { mutableStateOf(client?.phone ?: "") }
    var email by remember { mutableStateOf(client?.email ?: "") }
    var notes by remember { mutableStateOf(client?.notes ?: "") }
    var isVip by remember { mutableStateOf(client?.isVip ?: false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val isEmailValid = email.isEmpty() || Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$").matches(email.trim())
    val isFormValid = name.isNotBlank() && isEmailValid
    val scrollState = rememberScrollState()

    val saveAction = {
        if (isFormValid) {
            onSave(Client(client?.id ?: 0, name.trim(), taxId.trim(), address.trim(), phone.trim(), email.trim(), notes.trim(), isVip))
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ErpTopAppBar(
                title = if (client == null) "Nuevo Cliente" else "Editar Cliente",
                subtitle = if (client != null && name.isNotBlank()) name else null,
                onBack = onCancel,
                backContentDescription = "Volver",
                actions = {
                    TooltipIconButton(
                        tooltip = "Ir al Dashboard",
                        onClick = onNavigateToDashboard,
                        icon = Icons.Default.Home,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (client != null) {
                        TooltipIconButton(
                            tooltip = "Eliminar cliente",
                            onClick = { showDeleteDialog = true },
                            icon = Icons.Default.Delete,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TooltipIconButton(
                        tooltip = "Guardar cliente",
                        onClick = saveAction,
                        enabled = isFormValid,
                        icon = Icons.Default.Save,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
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
                    .padding(16.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 820.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SectionCard(
                        title = "Datos principales",
                        subtitle = "Los campos marcados con * son obligatorios",
                        icon = Icons.Default.Person
                    ) {
                        ClientTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = "Nombre o razón social *",
                            icon = Icons.Default.Person,
                            placeholder = "Nombre de la empresa o contacto",
                            isError = name.isBlank() && (taxId.isNotBlank() || phone.isNotBlank() || email.isNotBlank()),
                            errorMessage = if (name.isBlank()) "El nombre es obligatorio" else null
                        )

                        ClientTextField(
                            value = taxId,
                            onValueChange = { taxId = it },
                            label = "CIF / NIF",
                            icon = Icons.Default.Badge,
                            placeholder = "Ej: B12345678"
                        )

                        // Selector VIP destacado
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { isVip = !isVip },
                            shape = MaterialTheme.shapes.medium,
                            color = if (isVip) ErpColors.VipContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                1.dp,
                                if (isVip) ErpColors.VipGold.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (isVip) ErpColors.VipGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Column {
                                        Text(
                                            text = "Cliente VIP",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isVip) ErpColors.OnVipContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Destaca a este cliente en los listados y selectores",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = isVip,
                                    onCheckedChange = { isVip = it }
                                )
                            }
                        }
                    }

                    SectionCard(
                        title = "Contacto y dirección",
                        icon = Icons.Default.ContactPhone
                    ) {
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val isCompact = maxWidth < 520.dp
                            if (isCompact) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    ClientTextField(
                                        value = phone,
                                        onValueChange = { phone = it },
                                        label = "Teléfono",
                                        icon = Icons.Default.Phone,
                                        placeholder = "Ej: 600 123 456",
                                        keyboardType = KeyboardType.Phone
                                    )
                                    ClientTextField(
                                        value = email,
                                        onValueChange = { email = it },
                                        label = "Email",
                                        icon = Icons.Default.Email,
                                        placeholder = "cliente@empresa.com",
                                        keyboardType = KeyboardType.Email,
                                        isError = !isEmailValid,
                                        errorMessage = if (!isEmailValid) "Introduce un email válido" else null
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    ClientTextField(
                                        value = phone,
                                        onValueChange = { phone = it },
                                        label = "Teléfono",
                                        icon = Icons.Default.Phone,
                                        placeholder = "Ej: 600 123 456",
                                        modifier = Modifier.weight(1f),
                                        keyboardType = KeyboardType.Phone
                                    )
                                    ClientTextField(
                                        value = email,
                                        onValueChange = { email = it },
                                        label = "Email",
                                        icon = Icons.Default.Email,
                                        placeholder = "cliente@empresa.com",
                                        modifier = Modifier.weight(1f),
                                        keyboardType = KeyboardType.Email,
                                        isError = !isEmailValid,
                                        errorMessage = if (!isEmailValid) "Introduce un email válido" else null
                                    )
                                }
                            }
                        }

                        ClientTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = "Dirección fiscal / envío",
                            icon = Icons.Default.LocationOn,
                            placeholder = "Calle, número, código postal y ciudad"
                        )
                    }

                    SectionCard(
                        title = "Notas internas",
                        icon = Icons.Default.Notes
                    ) {
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Observaciones") },
                            placeholder = { Text("Horario de entrega, persona de contacto, condiciones habituales...") },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp),
                            shape = MaterialTheme.shapes.small
                        )
                    }

                    // Barra inferior de acciones clara
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onCancel,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text("Cancelar")
                        }
                        Button(
                            onClick = saveAction,
                            enabled = isFormValid,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (client == null) "Crear Cliente" else "Guardar Cambios")
                        }
                    }
                }
            }

            VerticalScrollbar(
                scrollState = scrollState,
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight()
            )
        }

        if (showDeleteDialog && client != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                title = { Text("Eliminar Cliente") },
                text = { Text("¿Estás seguro de que quieres eliminar a ${client.name}? Esta acción no se puede deshacer.") },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteDialog = false
                            onDelete(client)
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

@Composable
fun ClientTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = placeholder?.let { { Text(it) } },
            leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
            isError = isError,
            shape = MaterialTheme.shapes.small
        )
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
            )
        }
    }
}
