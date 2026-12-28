package com.mrm.minierp.features.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mrm.minierp.UpdateManager
import com.mrm.minierp.components.ErpTopAppBar
import com.mrm.minierp.components.SectionCard
import com.mrm.minierp.components.VerticalScrollbar
import com.mrm.minierp.database.CompanyRepository
import com.mrm.minierp.database.SettingsManager
import com.mrm.minierp.models.Company
import com.mrm.minierp.pickDirectory
import com.mrm.minierp.pickImageAsBase64
import com.mrm.minierp.ui.theme.ErpColors
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

@OptIn(ExperimentalEncodingApi::class, ExperimentalResourceApi::class)
@Composable
fun SettingsScreen(
    companyRepository: CompanyRepository?,
    onStoragePathChanged: (String) -> Unit,
    onBack: () -> Unit
) {
    var storagePath by remember { mutableStateOf(SettingsManager.storagePath ?: "") }
    val hasStorage = storagePath.isNotBlank()

    var companyName by remember { mutableStateOf("") }
    var companyNif by remember { mutableStateOf("") }
    var companyPhone by remember { mutableStateOf("") }
    var companyEmail by remember { mutableStateOf("") }
    var companyAddress by remember { mutableStateOf("") }
    var companyLogoBase64 by remember { mutableStateOf<String?>(null) }

    val isInitialSetup by remember { mutableStateOf(SettingsManager.storagePath == null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val isEmailValid = companyEmail.isEmpty() ||
        Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$").matches(companyEmail.trim())
    val canSaveCompany = companyName.isNotBlank() && isEmailValid

    LaunchedEffect(companyRepository, storagePath) {
        if (companyRepository != null && hasStorage) {
            val company = companyRepository.getCompany()
            companyName = company.name
            companyNif = company.nif
            companyPhone = company.phone
            companyEmail = company.email
            companyAddress = company.address
            companyLogoBase64 = company.logoBase64

            if (companyName.isNotBlank() && isInitialSetup) {
                onBack()
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ErpTopAppBar(
                title = "Configuración",
                subtitle = if (isInitialSetup) "Configuración inicial" else "Almacenamiento y empresa",
                onBack = if (hasStorage) onBack else null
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
                    // Tarjeta 1: Almacenamiento
                    SectionCard(
                        title = "Almacenamiento de datos",
                        subtitle = "Carpeta donde se guarda la base de datos SQLite",
                        icon = Icons.Default.Storage,
                        headerTrailing = {
                            Surface(
                                color = if (hasStorage) ErpColors.SuccessContainer else ErpColors.TertiaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (hasStorage) "Conectado" else "Pendiente",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (hasStorage) ErpColors.OnSuccessContainer else ErpColors.OnTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    ) {
                        Text(
                            text = "Selecciona la carpeta donde se guardará la base de datos. Puedes elegir una carpeta sincronizada con Google Drive o OneDrive para tener copia automática.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Folder,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (hasStorage) storagePath else "Ninguna carpeta seleccionada",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (hasStorage) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    pickDirectory { path ->
                                        onStoragePathChanged(path)
                                        storagePath = path
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Carpeta de almacenamiento actualizada")
                                        }
                                    }
                                },
                                shape = MaterialTheme.shapes.small
                            ) {
                                Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (hasStorage) "Cambiar Carpeta" else "Seleccionar Carpeta")
                            }
                        }
                    }

                    // Tarjeta 2: Datos de Empresa
                    if (hasStorage) {
                        SectionCard(
                            title = "Datos de la empresa",
                            subtitle = "Esta información aparecerá en la cabecera de tus documentos PDF",
                            icon = Icons.Default.Business
                        ) {
                            OutlinedTextField(
                                value = companyName,
                                onValueChange = { companyName = it },
                                label = { Text("Nombre o razón social *") },
                                placeholder = { Text("Ej: Servicios Técnicos S.L.") },
                                leadingIcon = { Icon(Icons.Default.Business, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = MaterialTheme.shapes.small
                            )

                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val isCompact = maxWidth < 520.dp
                                if (isCompact) {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        OutlinedTextField(
                                            value = companyNif,
                                            onValueChange = { companyNif = it },
                                            label = { Text("NIF / CIF") },
                                            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = MaterialTheme.shapes.small
                                        )
                                        OutlinedTextField(
                                            value = companyPhone,
                                            onValueChange = { companyPhone = it },
                                            label = { Text("Teléfono") },
                                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                            modifier = Modifier.fillMaxWidth(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            singleLine = true,
                                            shape = MaterialTheme.shapes.small
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = companyNif,
                                            onValueChange = { companyNif = it },
                                            label = { Text("NIF / CIF") },
                                            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true,
                                            shape = MaterialTheme.shapes.small
                                        )
                                        OutlinedTextField(
                                            value = companyPhone,
                                            onValueChange = { companyPhone = it },
                                            label = { Text("Teléfono") },
                                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                            modifier = Modifier.weight(1f),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            singleLine = true,
                                            shape = MaterialTheme.shapes.small
                                        )
                                    }
                                }
                            }

                            Column {
                                OutlinedTextField(
                                    value = companyEmail,
                                    onValueChange = { companyEmail = it },
                                    label = { Text("Email de contacto") },
                                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    isError = !isEmailValid,
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.small
                                )
                                if (!isEmailValid) {
                                    Text(
                                        text = "Introduce un email válido",
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(start = 12.dp, top = 4.dp)
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = companyAddress,
                                onValueChange = { companyAddress = it },
                                label = { Text("Dirección fiscal") },
                                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = MaterialTheme.shapes.small
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                            // Sección Logo
                            Text(
                                text = "Logotipo de la empresa",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(88.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    val imageBitmap = remember(companyLogoBase64) {
                                        companyLogoBase64?.let { b64 ->
                                            try {
                                                Base64.decode(b64).decodeToImageBitmap()
                                            } catch (_: Exception) {
                                                null
                                            }
                                        }
                                    }
                                    if (imageBitmap != null) {
                                        Image(
                                            bitmap = imageBitmap,
                                            contentDescription = "Logo de empresa",
                                            modifier = Modifier.fillMaxSize().padding(6.dp),
                                            contentScale = ContentScale.Fit
                                        )
                                    } else {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.AddPhotoAlternate,
                                                contentDescription = null,
                                                modifier = Modifier.size(34.dp),
                                                tint = MaterialTheme.colorScheme.outline
                                            )
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilledTonalButton(
                                            onClick = {
                                                pickImageAsBase64 { base64 ->
                                                    if (base64 != null) {
                                                        companyLogoBase64 = base64
                                                    }
                                                }
                                            },
                                            shape = MaterialTheme.shapes.small
                                        ) {
                                            Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(if (companyLogoBase64 == null) "Subir Logo" else "Cambiar Logo")
                                        }
                                        if (companyLogoBase64 != null) {
                                            TextButton(
                                                onClick = { companyLogoBase64 = null },
                                                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                            ) {
                                                Text("Quitar")
                                            }
                                        }
                                    }
                                    Text(
                                        text = "Formato PNG o JPG recomendado",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = {
                                        if (companyRepository != null && canSaveCompany) {
                                            companyRepository.updateCompany(
                                                Company(
                                                    name = companyName.trim(),
                                                    nif = companyNif.trim(),
                                                    phone = companyPhone.trim(),
                                                    email = companyEmail.trim(),
                                                    address = companyAddress.trim(),
                                                    logoBase64 = companyLogoBase64
                                                )
                                            )
                                            if (isInitialSetup) {
                                                onBack()
                                            } else {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Datos de la empresa guardados")
                                                }
                                            }
                                        }
                                    },
                                    enabled = canSaveCompany,
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (isInitialSetup) "Finalizar Configuración" else "Guardar Datos")
                                }
                            }
                        }
                    }

                    // Nota informativa
                    Surface(
                        color = ErpColors.InfoContainer.copy(alpha = 0.6f),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, ErpColors.Info.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = ErpColors.Info, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Si cambias la carpeta, la aplicación cargará la base de datos existente en esa ubicación o creará una nueva automáticamente.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ErpColors.OnInfoContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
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
