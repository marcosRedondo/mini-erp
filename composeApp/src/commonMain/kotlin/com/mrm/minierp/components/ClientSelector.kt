package com.mrm.minierp.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mrm.minierp.models.Client
import com.mrm.minierp.ui.theme.ErpColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientSelector(
    clients: List<Client>,
    selectedClient: Client?,
    onClientSelected: (Client) -> Unit,
    onCreateClient: () -> Unit,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = if (enabled) expanded else false,
                onExpandedChange = { if (enabled) expanded = !expanded },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = selectedClient?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Cliente *") },
                    placeholder = { Text("Seleccionar cliente...") },
                    supportingText = if (selectedClient != null && selectedClient.taxId.isNotBlank()) {
                        { Text("CIF/NIF: ${selectedClient.taxId}") }
                    } else null,
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            imageVector = if (selectedClient?.isVip == true) Icons.Default.Star else Icons.Default.Person,
                            contentDescription = null,
                            tint = if (selectedClient?.isVip == true) ErpColors.VipGold else LocalContentColor.current
                        )
                    },
                    trailingIcon = {
                        if (enabled) ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    shape = MaterialTheme.shapes.small,
                    enabled = enabled,
                    singleLine = true
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    if (clients.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No hay clientes registrados") },
                            onClick = { expanded = false },
                            enabled = false
                        )
                    } else {
                        clients.forEach { client ->
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (client.isVip) Icons.Default.Star else Icons.Default.Person,
                                        contentDescription = null,
                                        tint = if (client.isVip) ErpColors.VipGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                text = {
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                client.name,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (client.isVip) {
                                                VipBadge()
                                            }
                                        }
                                        val details = listOfNotNull(
                                            client.taxId.takeIf { it.isNotBlank() },
                                            client.phone.takeIf { it.isNotBlank() }
                                        ).joinToString(" · ")
                                        if (details.isNotBlank()) {
                                            Text(
                                                details,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    onClientSelected(client)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            if (enabled) {
                TooltipBox(
                    positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                    tooltip = { PlainTooltip { Text("Crear nuevo cliente") } },
                    state = rememberTooltipState()
                ) {
                    FilledTonalIconButton(
                        onClick = onCreateClient,
                        modifier = Modifier.size(48.dp),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Crear nuevo cliente")
                    }
                }
            }
        }
    }
}
