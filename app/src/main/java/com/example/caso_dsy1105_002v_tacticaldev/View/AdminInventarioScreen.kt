package com.example.caso_dsy1105_002v_tacticaldev.View

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.caso_dsy1105_002v_tacticaldev.Model.InventarioRepuesto
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*
import java.io.File
import java.util.Locale

private fun guardarImagenLocal(context: Context, uri: Uri): String {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return uri.toString()
        val archivo = File(context.filesDir, "img_${System.currentTimeMillis()}_${(1000..9999).random()}.jpg")
        archivo.outputStream().use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        archivo.toURI().toString()
    } catch (_: Exception) {
        uri.toString()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminInventarioScreen(
    listaInventario: List<InventarioRepuesto>,
    onAgregarStock: (InventarioRepuesto) -> Unit,
    onEliminarStock: (InventarioRepuesto) -> Unit,
    onVolver: () -> Unit
) {
    var mostrarDialogoCrear by remember { mutableStateOf(false) }
    var itemAEditar by remember { mutableStateOf<InventarioRepuesto?>(null) }
    var itemAEliminarConfirm by remember { mutableStateOf<InventarioRepuesto?>(null) }
    var itemQrAmpliar by remember { mutableStateOf<InventarioRepuesto?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TacticalTopBar(
                    title = "Gestión de Inventario y Stock",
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
                        Icon(Icons.Default.Add, contentDescription = "Agregar Stock")
                        Text("Agregar", fontWeight = FontWeight.Bold)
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
                if (listaInventario.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay repuestos ni equipos en el inventario.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(listaInventario) { item ->
                            val stockActual = item.stockDisponible
                            val nombreMostrar = item.nombreRepuesto.ifBlank { item.nombre }
                            val esEquipo = item.tipoItem.equals("Equipo", ignoreCase = true)

                            TacticalCard(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = 2.dp
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    GaleriaFotos(fotosUrlsString = item.fotosUrls)

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = nombreMostrar.ifBlank { "Ítem Sin Nombre" },
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                StatusBadge(
                                                    text = if (esEquipo) "Equipo: ${item.tipoEquipo.ifBlank { "Refrigeración" }}" else "Repuesto",
                                                    statusColor = TechCyanAccent
                                                )
                                            }
                                            Text("ID Inventario: ${item.inventarioId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("Categoría: ${item.categoria.ifBlank { item.tipo }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }

                                        Row {
                                            IconButton(onClick = { itemAEditar = item }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.primary)
                                            }
                                            IconButton(onClick = { itemAEliminarConfirm = item }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = RedSemantic)
                                            }
                                        }
                                    }

                                    if (item.descripcion.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Descripción: ${item.descripcion}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Precio Venta: $${String.format(Locale.getDefault(), "%,.0f", item.precioUnitario)}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            if (item.precioArriendo > 0) {
                                                Text(
                                                    text = "Precio Arriendo: $${String.format(Locale.getDefault(), "%,.0f", item.precioArriendo)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TechCyanAccent
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            StatusBadge(
                                                text = "Stock: $stockActual un.",
                                                statusColor = if (stockActual < 5) RedSemantic else EmeraldSemantic,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }

                                        QrCodeImage(
                                            data = "TACTICAL-INV:${item.inventarioId}",
                                            sizeDp = 64,
                                            modifier = Modifier
                                                .clickable { itemQrAmpliar = item }
                                                .padding(start = 8.dp)
                                        )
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
        DialogoFormularioInventarioTactical(
            itemExistente = null,
            onDismiss = { mostrarDialogoCrear = false },
            onGuardar = { nuevo ->
                onAgregarStock(nuevo)
                mostrarDialogoCrear = false
            }
        )
    }

    itemAEditar?.let { item ->
        DialogoFormularioInventarioTactical(
            itemExistente = item,
            onDismiss = { itemAEditar = null },
            onGuardar = { itemActualizado ->
                onAgregarStock(itemActualizado)
                itemAEditar = null
            }
        )
    }

    itemQrAmpliar?.let { item ->
        AlertDialog(
            onDismissRequest = { itemQrAmpliar = null },
            title = { Text("Código QR del Producto", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(item.nombreRepuesto.ifBlank { item.nombre }, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("ID: ${item.inventarioId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    QrCodeImage(data = "TACTICAL-INV:${item.inventarioId}", sizeDp = 200)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Escaneable por Técnicos y Vendedores", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            },
            confirmButton = {
                TextButton(onClick = { itemQrAmpliar = null }) { Text("Cerrar", color = MaterialTheme.colorScheme.primary) }
            }
        )
    }

    itemAEliminarConfirm?.let { item ->
        AlertDialog(
            onDismissRequest = { itemAEliminarConfirm = null },
            title = { Text("Confirmar Eliminación") },
            text = { Text("¿Estás seguro de que deseas eliminar '${item.nombreRepuesto.ifBlank { item.nombre }}' del inventario?") },
            confirmButton = {
                Button(
                    onClick = {
                        onEliminarStock(item)
                        itemAEliminarConfirm = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemAEliminarConfirm = null }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }
}

@Composable
private fun DialogoFormularioInventarioTactical(
    itemExistente: InventarioRepuesto?,
    onDismiss: () -> Unit,
    onGuardar: (InventarioRepuesto) -> Unit
) {
    val context = LocalContext.current

    var tipoItem by remember { mutableStateOf(itemExistente?.tipoItem?.ifBlank { "Repuesto" } ?: "Repuesto") }
    var tipoEquipo by remember { mutableStateOf(itemExistente?.tipoEquipo?.ifBlank { "Visicooler" } ?: "Visicooler") }
    var nombre by remember { mutableStateOf(itemExistente?.let { it.nombreRepuesto.ifBlank { it.nombre } } ?: "") }
    var categoria by remember { mutableStateOf(itemExistente?.let { it.categoria.ifBlank { it.tipo } } ?: "General") }
    var cantidadTexto by remember { mutableStateOf(itemExistente?.stockDisponible?.toString() ?: "") }
    var precioVentaTexto by remember { mutableStateOf(itemExistente?.precioUnitario?.let { if (it > 0) it.toInt().toString() else "" } ?: "") }
    var precioArriendoTexto by remember { mutableStateOf(itemExistente?.precioArriendo?.let { if (it > 0) it.toInt().toString() else "" } ?: "") }
    var bodega by remember { mutableStateOf(itemExistente?.bodegaUbicacion?.ifBlank { "Bodega Central" } ?: "Bodega Central") }
    var descripcion by remember { mutableStateOf(itemExistente?.descripcion ?: "") }

    var errorNombre by remember { mutableStateOf<String?>(null) }
    var errorCantidad by remember { mutableStateOf<String?>(null) }
    var errorPrecioVenta by remember { mutableStateOf<String?>(null) }
    var errorPrecioArriendo by remember { mutableStateOf<String?>(null) }

    var listaFotos by remember {
        mutableStateOf(
            itemExistente?.fotosUrls?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
        )
    }

    val launcherFotos = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val nuevasFotos = uris.map { uri -> guardarImagenLocal(context, uri) }
            listaFotos = listaFotos + nuevasFotos
        }
    }

    val permisoGaleria = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val launcherPermisoGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            launcherFotos.launch("image/*")
        } else {
            Toast.makeText(context, "Se requiere permiso para acceder a las fotos de la galería", Toast.LENGTH_LONG).show()
        }
    }

    fun solicitarPermisoYSeleccionarFotos() {
        val tienePermiso = ContextCompat.checkSelfPermission(context, permisoGaleria) == PackageManager.PERMISSION_GRANTED
        if (tienePermiso) {
            launcherFotos.launch("image/*")
        } else {
            launcherPermisoGaleria.launch(permisoGaleria)
        }
    }

    val tiposEquipoOpciones = listOf("Visicooler", "Congeladora Horizontal", "Vitrina Refrigerada", "Conservadora", "Cámara Fría", "Otro")

    fun validar(): Boolean {
        errorNombre = if (nombre.isBlank()) "Ingresa el nombre del producto" else null
        val cant = cantidadTexto.toIntOrNull()
        errorCantidad = if (cant == null || cant <= 0) "Ingresa un stock mayor a 0" else null
        val precio = precioVentaTexto.toDoubleOrNull()
        errorPrecioVenta = if (precio == null || precio <= 0.0) "Ingresa un precio de venta mayor a 0" else null
        val pArriendo = precioArriendoTexto.toDoubleOrNull()
        errorPrecioArriendo = if (pArriendo == null || pArriendo <= 0.0) "Ingresa un precio de arriendo mayor a 0" else null

        return errorNombre == null && errorCantidad == null && errorPrecioVenta == null && errorPrecioArriendo == null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (itemExistente == null) "Agregar al Inventario" else "Editar Inventario / Precios") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Clasificación del Ítem:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = (tipoItem == "Repuesto"),
                        onClick = { tipoItem = "Repuesto" },
                        label = { Text("Repuesto", maxLines = 1, softWrap = false) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                    FilterChip(
                        selected = (tipoItem == "Equipo"),
                        onClick = { tipoItem = "Equipo" },
                        label = { Text("Equipo Refrigeración", maxLines = 1, softWrap = false) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }

                AnimatedVisibility(
                    visible = tipoItem == "Equipo",
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column {
                        Text("Tipo de Equipo:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        tiposEquipoOpciones.forEach { opcion ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = (tipoEquipo == opcion),
                                    onClick = { tipoEquipo = opcion }
                                )
                                Text(opcion, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                TacticalTextField(
                    value = nombre,
                    onValueChange = { nombre = it; errorNombre = null },
                    label = "Nombre del Producto / Equipo",
                    isError = errorNombre != null,
                    errorMessage = errorNombre,
                    singleLine = true
                )

                TacticalTextField(
                    value = categoria,
                    onValueChange = { categoria = it },
                    label = "Categoría",
                    singleLine = true
                )

                TacticalTextField(
                    value = cantidadTexto,
                    onValueChange = { if (it.all { char -> char.isDigit() }) { cantidadTexto = it; errorCantidad = null } },
                    label = "Stock Disponible",
                    isError = errorCantidad != null,
                    errorMessage = errorCantidad,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                TacticalTextField(
                    value = precioVentaTexto,
                    onValueChange = { if (it.all { char -> char.isDigit() }) { precioVentaTexto = it; errorPrecioVenta = null } },
                    label = "Precio Venta ($)",
                    isError = errorPrecioVenta != null,
                    errorMessage = errorPrecioVenta,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                TacticalTextField(
                    value = precioArriendoTexto,
                    onValueChange = { if (it.all { char -> char.isDigit() }) { precioArriendoTexto = it; errorPrecioArriendo = null } },
                    label = "Precio Arriendo ($)",
                    isError = errorPrecioArriendo != null,
                    errorMessage = errorPrecioArriendo,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                TacticalTextField(
                    value = bodega,
                    onValueChange = { bodega = it },
                    label = "Bodega / Ubicación",
                    singleLine = true
                )

                TacticalTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = "Descripción del Equipo / Repuesto",
                    singleLine = false
                )

                Text("Fotos del Equipo (Galería):", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                TacticalOutlinedButton(
                    text = "📷 Seleccionar Fotos de la Galería",
                    onClick = { solicitarPermisoYSeleccionarFotos() }
                )

                if (listaFotos.isNotEmpty()) {
                    Text("Fotos Adjuntadas (${listaFotos.size}):", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listaFotos) { fotoUri ->
                            Box(modifier = Modifier.size(80.dp)) {
                                TacticalCard(modifier = Modifier.fillMaxSize(), elevation = 1.dp) {
                                    AsyncImage(
                                        model = fotoUri,
                                        contentDescription = "Foto elegida",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                IconButton(
                                    onClick = { listaFotos = listaFotos.filter { it != fotoUri } },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Eliminar foto",
                                        tint = RedSemantic
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TacticalPrimaryButton(
                text = "Guardar",
                onClick = {
                    if (validar()) {
                        val cant = cantidadTexto.toInt()
                        val pVenta = precioVentaTexto.toDouble()
                        val pArriendo = precioArriendoTexto.toDoubleOrNull() ?: 0.0

                        val itemGuardado = InventarioRepuesto(
                            inventarioId = itemExistente?.inventarioId ?: ("INV-" + System.currentTimeMillis()),
                            repuestoId = itemExistente?.repuestoId ?: ("REP-" + System.currentTimeMillis()),
                            nombre = nombre.trim(),
                            nombreRepuesto = nombre.trim(),
                            tipo = categoria.trim(),
                            tipoItem = tipoItem,
                            tipoEquipo = if (tipoItem == "Equipo") tipoEquipo else "",
                            categoria = categoria.trim(),
                            cantidadDisponible = cant,
                            stockDisponible = cant,
                            precioUnitario = pVenta,
                            precioArriendo = pArriendo,
                            bodegaUbicacion = bodega.trim(),
                            descripcion = descripcion.trim(),
                            fotosUrls = listaFotos.joinToString(",")
                        )
                        onGuardar(itemGuardado)
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = MaterialTheme.colorScheme.primary) }
        }
    )
}
