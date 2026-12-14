package com.example.caso_dsy1105_002v_tacticaldev.View

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.caso_dsy1105_002v_tacticaldev.Model.Minimarket
import com.example.caso_dsy1105_002v_tacticaldev.Model.Rol
import com.example.caso_dsy1105_002v_tacticaldev.Model.Usuario
import com.example.caso_dsy1105_002v_tacticaldev.Util.SecurityUtils
import com.example.caso_dsy1105_002v_tacticaldev.Util.ValidationUtils
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsuariosScreen(
    listaUsuarios: List<Usuario>,
    listaMinimarkets: List<Minimarket> = emptyList(),
    onAgregarUsuario: (Usuario, Minimarket?, Minimarket?) -> Unit,
    onEliminarUsuario: (Usuario) -> Unit,
    onVolver: () -> Unit
) {
    var mostrarDialogoCrear by remember { mutableStateOf(false) }
    var usuarioAEditar by remember { mutableStateOf<Usuario?>(null) }
    var usuarioAEliminarConfirm by remember { mutableStateOf<Usuario?>(null) }

    var usuariosLocal by remember(listaUsuarios) { mutableStateOf(listaUsuarios) }
    LaunchedEffect(listaUsuarios) {
        usuariosLocal = listaUsuarios
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TacticalTopBar(
                    title = "Gestión de Usuarios",
                    onNavigationClick = onVolver
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { mostrarDialogoCrear = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Crear Usuario")
                        Text("Crear", fontWeight = FontWeight.Bold)
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                if (usuariosLocal.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay usuarios registrados.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        items(usuariosLocal, key = { it.usuarioId }) { usuario ->
                            val esAdminPrincipal = usuario.usuarioId == "USR-ADMIN-001"

                            TacticalCard(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = 2.dp
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "${usuario.primerNombre} ${usuario.apellido}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "RUT Cliente: ${usuario.rut}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Correo: ${usuario.correo}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Teléfono: ${usuario.telefono}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = Color.White.copy(alpha = 0.08f)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusBadge(
                                            text = "Rol: ${usuario.rol}",
                                            statusColor = TechCyanAccent,
                                            maxLines = 1,
                                            softWrap = false
                                        )

                                        if (!esAdminPrincipal) {
                                            Row {
                                                IconButton(onClick = { usuarioAEditar = usuario }) {
                                                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.primary)
                                                }
                                                IconButton(onClick = { usuarioAEliminarConfirm = usuario }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = RedSemantic)
                                                }
                                            }
                                        } else {
                                            StatusBadge(text = "Admin Principal", statusColor = EmeraldSemantic)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoCrear) {
        FormularioUsuarioDialogTactical(
            usuarioExistente = null,
            listaMinimarkets = listaMinimarkets,
            onDismiss = { mostrarDialogoCrear = false },
            onGuardar = { usuario, nuevoMinimarket, minimarketAEliminar ->
                usuariosLocal = listOf(usuario) + usuariosLocal.filterNot { it.usuarioId == usuario.usuarioId }
                onAgregarUsuario(usuario, nuevoMinimarket, minimarketAEliminar)
                mostrarDialogoCrear = false
            }
        )
    }

    usuarioAEditar?.let { usuario ->
        FormularioUsuarioDialogTactical(
            usuarioExistente = usuario,
            listaMinimarkets = listaMinimarkets,
            onDismiss = { usuarioAEditar = null },
            onGuardar = { usuarioActualizado, nuevoMinimarket, minimarketAEliminar ->
                usuariosLocal = usuariosLocal.map { if (it.usuarioId == usuarioActualizado.usuarioId) usuarioActualizado else it }
                if (usuariosLocal.none { it.usuarioId == usuarioActualizado.usuarioId }) {
                    usuariosLocal = listOf(usuarioActualizado) + usuariosLocal
                }
                onAgregarUsuario(usuarioActualizado, nuevoMinimarket, minimarketAEliminar)
                usuarioAEditar = null
            }
        )
    }

    usuarioAEliminarConfirm?.let { usuario ->
        AlertDialog(
            onDismissRequest = { usuarioAEliminarConfirm = null },
            title = { Text("Confirmar Eliminación") },
            text = { Text("¿Estás seguro de que deseas eliminar al usuario '${usuario.primerNombre} ${usuario.apellido}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        usuariosLocal = usuariosLocal.filterNot { it.usuarioId == usuario.usuarioId }
                        onEliminarUsuario(usuario)
                        usuarioAEliminarConfirm = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { usuarioAEliminarConfirm = null }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }
}

@Composable
private fun FormularioUsuarioDialogTactical(
    usuarioExistente: Usuario?,
    listaMinimarkets: List<Minimarket>,
    onDismiss: () -> Unit,
    onGuardar: (Usuario, Minimarket?, Minimarket?) -> Unit
) {
    val minimarketExistente = remember(usuarioExistente) {
        listaMinimarkets.find { it.rutCliente == usuarioExistente?.rut || it.rutComercial == usuarioExistente?.rut }
    }

    val esEdicion = usuarioExistente != null

    var rutCliente by remember { mutableStateOf(usuarioExistente?.rut ?: "") }
    var primerNombre by remember { mutableStateOf(usuarioExistente?.primerNombre ?: "") }
    var segundoNombre by remember { mutableStateOf(usuarioExistente?.segundoNombre ?: "") }
    var apellido by remember { mutableStateOf(usuarioExistente?.apellido ?: "") }
    var correo by remember { mutableStateOf(usuarioExistente?.correo ?: "") }
    var telefono by remember { mutableStateOf(usuarioExistente?.telefono ?: "") }
    var contrasena by remember { mutableStateOf("") }
    var confirmacionContrasena by remember { mutableStateOf("") }
    var mostrarContrasena by remember { mutableStateOf(false) }
    var rolSeleccionado by remember { mutableStateOf(usuarioExistente?.rol ?: Rol.CLIENTE) }

    var rutComercialMinimarket by remember { mutableStateOf(minimarketExistente?.rutComercial ?: "") }
    var nombreMinimarket by remember { mutableStateOf(minimarketExistente?.nombre ?: "") }
    var direccionMinimarket by remember { mutableStateOf(minimarketExistente?.direccion ?: "") }

    var errorRut by remember { mutableStateOf<String?>(null) }
    var errorPrimerNombre by remember { mutableStateOf<String?>(null) }
    var errorApellido by remember { mutableStateOf<String?>(null) }
    var errorCorreo by remember { mutableStateOf<String?>(null) }
    var errorTelefono by remember { mutableStateOf<String?>(null) }
    var errorContrasena by remember { mutableStateOf<String?>(null) }
    var errorConfirmacion by remember { mutableStateOf<String?>(null) }

    var errorRutMinimarket by remember { mutableStateOf<String?>(null) }
    var errorNombreMinimarket by remember { mutableStateOf<String?>(null) }
    var errorDireccionMinimarket by remember { mutableStateOf<String?>(null) }

    fun validarFormulario(): Boolean {
        errorRut = ValidationUtils.validarRut(rutCliente)
        errorPrimerNombre = ValidationUtils.validarSoloLetras(primerNombre, "Primer Nombre")
        errorApellido = ValidationUtils.validarSoloLetras(apellido, "Apellido")
        errorTelefono = ValidationUtils.validarTelefono(telefono)
        errorCorreo = ValidationUtils.validarCorreoPorRol(correo, rolSeleccionado)

        errorContrasena = ValidationUtils.validarContrasena(contrasena, esEdicion = esEdicion)
        errorConfirmacion = if (!esEdicion || contrasena.trim().isNotEmpty()) {
            ValidationUtils.validarConfirmacionContrasena(contrasena, confirmacionContrasena)
        } else null

        if (rolSeleccionado == Rol.CLIENTE) {
            errorRutMinimarket = ValidationUtils.validarRut(rutComercialMinimarket)
            errorNombreMinimarket = if (nombreMinimarket.isBlank()) "Ingresa el nombre del Minimarket" else null
            errorDireccionMinimarket = if (direccionMinimarket.isBlank()) "Ingresa la dirección del Minimarket" else null
        } else {
            errorRutMinimarket = null
            errorNombreMinimarket = null
            errorDireccionMinimarket = null
        }

        return errorRut == null && errorPrimerNombre == null && errorApellido == null &&
                errorTelefono == null && errorCorreo == null && errorContrasena == null &&
                errorConfirmacion == null && errorRutMinimarket == null &&
                errorNombreMinimarket == null && errorDireccionMinimarket == null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (usuarioExistente == null) "Crear Usuario" else "Editar Usuario") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TacticalTextField(
                    value = rutCliente,
                    onValueChange = { rutCliente = it; errorRut = null },
                    label = "RUT Cliente (12345678-K)",
                    isError = errorRut != null,
                    errorMessage = errorRut,
                    singleLine = true
                )

                TacticalTextField(
                    value = primerNombre,
                    onValueChange = { primerNombre = it; errorPrimerNombre = null },
                    label = "Primer Nombre",
                    isError = errorPrimerNombre != null,
                    errorMessage = errorPrimerNombre,
                    singleLine = true
                )

                TacticalTextField(
                    value = segundoNombre,
                    onValueChange = { segundoNombre = it },
                    label = "Segundo Nombre (Opcional)",
                    singleLine = true
                )

                TacticalTextField(
                    value = apellido,
                    onValueChange = { apellido = it; errorApellido = null },
                    label = "Apellido",
                    isError = errorApellido != null,
                    errorMessage = errorApellido,
                    singleLine = true
                )

                TacticalTextField(
                    value = correo,
                    onValueChange = { correo = it; errorCorreo = null },
                    label = "Correo Electrónico",
                    isError = errorCorreo != null,
                    errorMessage = errorCorreo,
                    singleLine = true
                )

                TacticalTextField(
                    value = telefono,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) {
                            telefono = input
                            errorTelefono = null
                        }
                    },
                    label = "Teléfono (Mínimo 8 dígitos)",
                    isError = errorTelefono != null,
                    errorMessage = errorTelefono,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                TacticalTextField(
                    value = contrasena,
                    onValueChange = { contrasena = it; errorContrasena = null },
                    label = if (esEdicion) "Nueva Contraseña (opcional)" else "Contraseña (Mín 8 caracteres)",
                    isError = errorContrasena != null,
                    errorMessage = errorContrasena,
                    singleLine = true,
                    visualTransformation = if (mostrarContrasena) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { mostrarContrasena = !mostrarContrasena }) {
                            Text(if (mostrarContrasena) "Ocultar" else "Mostrar", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                )

                TacticalTextField(
                    value = confirmacionContrasena,
                    onValueChange = { confirmacionContrasena = it; errorConfirmacion = null },
                    label = "Confirmar Contraseña",
                    isError = errorConfirmacion != null,
                    errorMessage = errorConfirmacion,
                    singleLine = true,
                    visualTransformation = if (mostrarContrasena) VisualTransformation.None else PasswordVisualTransformation()
                )

                Text("Rol:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Rol.entries.forEach { rol ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = (rolSeleccionado == rol),
                            onClick = { rolSeleccionado = rol }
                        )
                        Text(text = rol.name, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                AnimatedVisibility(
                    visible = rolSeleccionado == Rol.CLIENTE,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Datos del Minimarket:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        TacticalTextField(
                            value = rutComercialMinimarket,
                            onValueChange = { rutComercialMinimarket = it; errorRutMinimarket = null },
                            label = "RUT Comercial Minimarket",
                            isError = errorRutMinimarket != null,
                            errorMessage = errorRutMinimarket,
                            singleLine = true
                        )

                        TacticalTextField(
                            value = nombreMinimarket,
                            onValueChange = { nombreMinimarket = it; errorNombreMinimarket = null },
                            label = "Nombre del Minimarket",
                            isError = errorNombreMinimarket != null,
                            errorMessage = errorNombreMinimarket,
                            singleLine = true
                        )

                        TacticalTextField(
                            value = direccionMinimarket,
                            onValueChange = { direccionMinimarket = it; errorDireccionMinimarket = null },
                            label = "Dirección del Minimarket",
                            isError = errorDireccionMinimarket != null,
                            errorMessage = errorDireccionMinimarket,
                            singleLine = true
                        )
                    }
                }
            }
        },
        confirmButton = {
            TacticalPrimaryButton(
                text = "Guardar",
                onClick = {
                    if (validarFormulario()) {
                        val passFinal = if (esEdicion && contrasena.trim().isEmpty()) {
                            usuarioExistente!!.contrasena
                        } else {
                            SecurityUtils.hashPassword(contrasena.trim())
                        }

                        val usuarioGuardado = Usuario(
                            usuarioId = usuarioExistente?.usuarioId ?: ("USR-" + System.currentTimeMillis()),
                            rut = rutCliente.trim(),
                            primerNombre = primerNombre.trim(),
                            segundoNombre = segundoNombre.trim().ifBlank { null },
                            apellido = apellido.trim(),
                            correo = correo.trim().lowercase(),
                            telefono = telefono.trim(),
                            contrasena = passFinal,
                            rol = rolSeleccionado
                        )

                        val nuevoMinimarket = if (rolSeleccionado == Rol.CLIENTE) {
                            Minimarket(
                                minimarketId = minimarketExistente?.minimarketId ?: ("MIN-" + System.currentTimeMillis()),
                                rutCliente = rutCliente.trim(),
                                rutComercial = rutComercialMinimarket.trim(),
                                nombre = nombreMinimarket.trim(),
                                direccion = direccionMinimarket.trim(),
                                telefono = telefono.trim()
                            )
                        } else null

                        val minimarketAEliminar = if (rolSeleccionado != Rol.CLIENTE && minimarketExistente != null) {
                            minimarketExistente
                        } else null

                        onGuardar(usuarioGuardado, nuevoMinimarket, minimarketAEliminar)
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = MaterialTheme.colorScheme.primary) }
        }
    )
}
