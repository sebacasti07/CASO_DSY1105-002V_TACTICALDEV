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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.caso_dsy1105_002v_tacticaldev.Model.InventarioRepuesto
import com.example.caso_dsy1105_002v_tacticaldev.Model.OrdenCompra
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCompraStockScreen(
    listaOrdenes: List<OrdenCompra>,
    listaInventario: List<InventarioRepuesto> = emptyList(),
    onRegistrarCompra: (OrdenCompra) -> Unit,
    onVolver: () -> Unit
) {
    var filtroTexto by remember { mutableStateOf("") }
    var mostrarModalCrear by remember { mutableStateOf(false) }

    val ordenesFiltradas = remember(filtroTexto, listaOrdenes) {
        if (filtroTexto.isBlank()) listaOrdenes
        else listaOrdenes.filter {
            it.proveedor.contains(filtroTexto, ignoreCase = true) ||
                    it.nombreRepuesto.contains(filtroTexto, ignoreCase = true) ||
                    it.estado.contains(filtroTexto, ignoreCase = true)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TacticalTopBar(
                    title = "Gestión Compra de Stock",
                    onNavigationClick = onVolver
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { mostrarModalCrear = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Registrar Compra")
                        Text("Comprar Stock", fontWeight = FontWeight.Bold)
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TacticalTextField(
                    value = filtroTexto,
                    onValueChange = { filtroTexto = it },
                    label = "Filtrar por Proveedor, Repuesto o Estado",
                    trailingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (ordenesFiltradas.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay órdenes de compra registradas.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(ordenesFiltradas) { orden ->
                            TacticalCard(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = 2.dp
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Orden: ${orden.ordenId}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                        StatusBadge(text = orden.estado, statusColor = EmeraldSemantic)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Proveedor: ${orden.proveedor}", color = MaterialTheme.colorScheme.onSurface)
                                    Text("Repuesto / Producto: ${orden.nombreRepuesto}", color = MaterialTheme.colorScheme.onSurface)
                                    Text("Cantidad Adquirida: ${orden.cantidad} unidades", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Precio Costo Unitario: $${String.format(Locale.getDefault(), "%,.0f", orden.precioCosto)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Monto Total Invertido: $${String.format(Locale.getDefault(), "%,.0f", orden.montoTotal)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text("Fecha Ingreso: ${orden.fecha}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarModalCrear) {
        DialogoNuevaCompraStockTactical(
            listaInventario = listaInventario,
            onDismiss = { mostrarModalCrear = false },
            onGuardar = { nuevaOrden ->
                onRegistrarCompra(nuevaOrden)
                mostrarModalCrear = false
            }
        )
    }
}

@Composable
private fun DialogoNuevaCompraStockTactical(
    listaInventario: List<InventarioRepuesto>,
    onDismiss: () -> Unit,
    onGuardar: (OrdenCompra) -> Unit
) {
    var itemSeleccionado by remember { mutableStateOf<InventarioRepuesto?>(null) }
    var proveedor by remember { mutableStateOf("") }
    var nombreRepuestoNuevo by remember { mutableStateOf("") }
    var cantidadTexto by remember { mutableStateOf("") }
    var precioCostoTexto by remember { mutableStateOf("") }

    var errorProveedor by remember { mutableStateOf<String?>(null) }
    var errorNombreRepuesto by remember { mutableStateOf<String?>(null) }
    var errorCantidad by remember { mutableStateOf<String?>(null) }
    var errorPrecioCosto by remember { mutableStateOf<String?>(null) }

    fun validar(): Boolean {
        errorProveedor = if (proveedor.isBlank()) "Ingresa el proveedor" else null
        val nombreFinal = if (itemSeleccionado != null) itemSeleccionado!!.nombreRepuesto.ifBlank { itemSeleccionado!!.nombre } else nombreRepuestoNuevo
        errorNombreRepuesto = if (nombreFinal.trim().isEmpty()) "El nombre del repuesto es obligatorio" else null
        val cant = cantidadTexto.toIntOrNull()
        errorCantidad = if (cant == null || cant <= 0) "Ingresa una cantidad mayor a 0" else null
        val costo = precioCostoTexto.toDoubleOrNull()
        errorPrecioCosto = if (costo == null || costo <= 0.0) "Ingresa un precio costo válido" else null

        return errorProveedor == null && errorNombreRepuesto == null && errorCantidad == null && errorPrecioCosto == null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Compra de Stock") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Seleccionar Ítem del Inventario:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = (itemSeleccionado == null),
                        onClick = { itemSeleccionado = null }
                    )
                    Text("Crear Nuevo Registro de Repuesto", color = MaterialTheme.colorScheme.onSurface)
                }

                listaInventario.forEach { item ->
                    val nombre = item.nombreRepuesto.ifBlank { item.nombre }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = (itemSeleccionado == item),
                            onClick = {
                                itemSeleccionado = item
                                errorNombreRepuesto = null
                            }
                        )
                        Text("$nombre (Stock actual: ${item.stockDisponible})", color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                TacticalTextField(
                    value = proveedor,
                    onValueChange = { proveedor = it; errorProveedor = null },
                    label = "Nombre del Proveedor",
                    isError = errorProveedor != null,
                    errorMessage = errorProveedor,
                    singleLine = true
                )

                AnimatedVisibility(
                    visible = itemSeleccionado == null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column {
                        TacticalTextField(
                            value = nombreRepuestoNuevo,
                            onValueChange = { nombreRepuestoNuevo = it; errorNombreRepuesto = null },
                            label = "Nombre Nuevo Repuesto / Producto",
                            isError = errorNombreRepuesto != null,
                            errorMessage = errorNombreRepuesto,
                            singleLine = true
                        )
                    }
                }

                TacticalTextField(
                    value = cantidadTexto,
                    onValueChange = { if (it.all { char -> char.isDigit() }) { cantidadTexto = it; errorCantidad = null } },
                    label = "Cantidad a Ingresar",
                    isError = errorCantidad != null,
                    errorMessage = errorCantidad,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                TacticalTextField(
                    value = precioCostoTexto,
                    onValueChange = { if (it.all { char -> char.isDigit() }) { precioCostoTexto = it; errorPrecioCosto = null } },
                    label = "Precio Costo Unitario ($)",
                    isError = errorPrecioCosto != null,
                    errorMessage = errorPrecioCosto,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TacticalPrimaryButton(
                text = "Guardar Compra",
                onClick = {
                    if (validar()) {
                        val cant = cantidadTexto.toInt()
                        val costo = precioCostoTexto.toDouble()
                        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        val fechaActual = sdf.format(Date())

                        val repId = itemSeleccionado?.repuestoId?.ifBlank { itemSeleccionado?.inventarioId } ?: ("REP-" + System.currentTimeMillis())
                        val nomRep = itemSeleccionado?.let { it.nombreRepuesto.ifBlank { it.nombre } } ?: nombreRepuestoNuevo.trim()

                        val nuevaOrden = OrdenCompra(
                            ordenId = "ORD-" + System.currentTimeMillis(),
                            proveedor = proveedor.trim(),
                            repuestoId = repId,
                            nombreRepuesto = nomRep,
                            cantidad = cant,
                            precioCosto = costo,
                            montoTotal = cant * costo,
                            fecha = fechaActual,
                            estado = "Completado"
                        )
                        onGuardar(nuevaOrden)
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = MaterialTheme.colorScheme.primary) }
        }
    )
}
