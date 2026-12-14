package com.example.caso_dsy1105_002v_tacticaldev.View

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caso_dsy1105_002v_tacticaldev.Model.InventarioRepuesto
import com.example.caso_dsy1105_002v_tacticaldev.Model.Minimarket
import com.example.caso_dsy1105_002v_tacticaldev.Model.Usuario
import com.example.caso_dsy1105_002v_tacticaldev.Model.Venta
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendedorRegistrarVentaScreen(
    vendedorActual: Usuario?,
    listaMinimarkets: List<Minimarket>,
    listaInventario: List<InventarioRepuesto>,
    onRegistrarOperacion: (Venta, InventarioRepuesto?) -> Unit,
    onVolver: () -> Unit
) {
    var tipoOperacion by remember { mutableStateOf("Venta Directa") }
    var minimarketSeleccionado by remember { mutableStateOf<Minimarket?>(null) }
    var productoSeleccionado by remember { mutableStateOf<InventarioRepuesto?>(null) }
    var cantidadTexto by remember { mutableStateOf("1") }
    var mostrarEscanerQr by remember { mutableStateOf(false) }

    var errorMinimarket by remember { mutableStateOf<String?>(null) }
    var errorProducto by remember { mutableStateOf<String?>(null) }
    var errorCantidad by remember { mutableStateOf<String?>(null) }
    var errorGeneral by remember { mutableStateOf<String?>(null) }
    var exitoMensaje by remember { mutableStateOf(false) }
    var mostrarDialogoQrVenta by remember { mutableStateOf(false) }
    var qrUnidadesVenta by remember { mutableStateOf(emptyList<String>()) }
    var clienteNombreQr by remember { mutableStateOf("") }
    var productoNombreQr by remember { mutableStateOf("") }
    var tipoOperacionQr by remember { mutableStateOf("") }

    val precioUnitarioAuto = remember(productoSeleccionado, tipoOperacion) {
        if (productoSeleccionado == null) 0.0
        else if (tipoOperacion == "Arriendo") productoSeleccionado!!.precioArriendo
        else productoSeleccionado!!.precioUnitario
    }

    val cantidadInt = cantidadTexto.toIntOrNull() ?: 0
    val montoTotalCalculado = cantidadInt * precioUnitarioAuto

    fun validarFormulario(): Boolean {
        errorMinimarket = if (minimarketSeleccionado == null) "Selecciona un Minimarket / Cliente" else null
        errorProducto = if (productoSeleccionado == null) "Selecciona un producto o equipo del inventario" else null

        val stockActual = productoSeleccionado?.stockDisponible ?: 0
        errorCantidad = when {
            cantidadInt <= 0 -> "Ingresa una cantidad mayor a 0"
            cantidadInt > stockActual -> "Stock insuficiente ($stockActual unidades disponibles)"
            else -> null
        }

        if (productoSeleccionado != null && precioUnitarioAuto <= 0) {
            errorGeneral = "El producto no tiene configurado un precio válido para $tipoOperacion."
            return false
        } else {
            errorGeneral = null
        }

        return errorMinimarket == null && errorProducto == null && errorCantidad == null
    }

    fun procesarRegistro() {
        if (!validarFormulario()) return

        val stockActual = productoSeleccionado!!.stockDisponible
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val fechaActual = sdf.format(Date())

        val nuevoStock = stockActual - cantidadInt
        val inventarioActualizado = productoSeleccionado!!.copy(
            stockDisponible = nuevoStock,
            cantidadDisponible = nuevoStock
        )

        val nombreProd = if (productoSeleccionado!!.nombreRepuesto.isNotBlank()) productoSeleccionado!!.nombreRepuesto else productoSeleccionado!!.nombre

        val nuevaVenta = Venta(
            ventaId = "VEN-" + System.currentTimeMillis(),
            vendedorId = vendedorActual?.usuarioId ?: "USR-VEN-DEFAULT",
            vendedorNombre = "${vendedorActual?.primerNombre ?: "Vendedor"} ${vendedorActual?.apellido ?: ""}".trim(),
            clienteNombre = minimarketSeleccionado?.nombre ?: "",
            minimarketId = minimarketSeleccionado?.minimarketId ?: "",
            repuestoId = productoSeleccionado?.inventarioId ?: "",
            productoNombre = nombreProd,
            tipoOperacion = tipoOperacion,
            cantidad = cantidadInt,
            precioUnitario = precioUnitarioAuto,
            total = montoTotalCalculado,
            montoTotal = montoTotalCalculado,
            fecha = fechaActual,
            estado = "Pendiente de Despacho",
            descripcion = productoSeleccionado?.descripcion ?: "",
            fotosUrls = productoSeleccionado?.fotosUrls ?: ""
        )

        onRegistrarOperacion(nuevaVenta, inventarioActualizado)
        exitoMensaje = false
        errorGeneral = null

        val clienteId = minimarketSeleccionado?.minimarketId ?: ""
        val clienteNombre = minimarketSeleccionado?.nombre ?: ""
        val productoId = productoSeleccionado?.inventarioId ?: ""
        val productoNombre = if (productoSeleccionado?.nombreRepuesto?.isNotBlank() == true) productoSeleccionado!!.nombreRepuesto else productoSeleccionado?.nombre ?: ""

        qrUnidadesVenta = (1..cantidadInt).map { index ->
            "TACTICAL-OP:${nuevaVenta.ventaId}-U$index|CLI:$clienteId|PROD:$productoId|TIPO:$tipoOperacion"
        }
        clienteNombreQr = clienteNombre
        productoNombreQr = productoNombre
        tipoOperacionQr = tipoOperacion
        mostrarDialogoQrVenta = true
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TacticalTopBar(
                    title = "Registrar Venta o Arriendo",
                    onNavigationClick = onVolver
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Tipo de Operación Comercial:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Row {
                    FilterChip(
                        selected = (tipoOperacion == "Venta Directa"),
                        onClick = { tipoOperacion = "Venta Directa" },
                        label = { Text("Venta Directa") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = (tipoOperacion == "Arriendo"),
                        onClick = { tipoOperacion = "Arriendo" },
                        label = { Text("Arriendo de Máquina") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }

                Text("Seleccionar Cliente / Minimarket:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                if (listaMinimarkets.isEmpty()) {
                    Text("No hay minimarkets registrados por Admin.", style = MaterialTheme.typography.bodySmall, color = RedSemantic)
                } else {
                    listaMinimarkets.forEach { mini ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = (minimarketSeleccionado == mini),
                                onClick = {
                                    minimarketSeleccionado = mini
                                    errorMinimarket = null
                                }
                            )
                            Text("${mini.nombre} (${mini.rutComercial})", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    errorMinimarket?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }

                if (mostrarEscanerQr) {
                    QrScannerDialog(
                        listaInventario = listaInventario,
                        onProductoEscaneado = { prod ->
                            productoSeleccionado = prod
                            errorProducto = null
                        },
                        onDismiss = { mostrarEscanerQr = false }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Seleccionar Producto / Equipo:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Button(
                        onClick = { mostrarEscanerQr = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("📷 Escanear QR", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                if (listaInventario.isEmpty()) {
                    Text("No hay stock en inventario.", style = MaterialTheme.typography.bodySmall, color = RedSemantic)
                } else {
                    listaInventario.forEach { inv ->
                        val stockDisp = inv.stockDisponible
                        val nombreMostrar = if (inv.nombreRepuesto.isNotBlank()) inv.nombreRepuesto else inv.nombre
                        val pVenta = inv.precioUnitario
                        val pArriendo = inv.precioArriendo

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = (productoSeleccionado == inv),
                                onClick = {
                                    productoSeleccionado = inv
                                    errorProducto = null
                                }
                            )
                            Text("$nombreMostrar [${inv.tipoItem}] (Stock: $stockDisp | Venta: $${pVenta.toInt()} | Arriendo: $${pArriendo.toInt()})", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    errorProducto?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }

                AnimatedVisibility(
                    visible = productoSeleccionado != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    productoSeleccionado?.let { prod ->
                        TacticalCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Vista previa del ítem seleccionado (${prod.tipoItem}):", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                if (prod.descripcion.isNotBlank()) {
                                    Text("Descripción: ${prod.descripcion}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                GaleriaFotos(fotosUrlsString = prod.fotosUrls)
                            }
                        }
                    }
                }

                TacticalTextField(
                    value = cantidadTexto,
                    onValueChange = {
                        if (it.all { char -> char.isDigit() }) {
                            cantidadTexto = it
                            errorCantidad = null
                        }
                    },
                    label = "Cantidad a procesar",
                    isError = errorCantidad != null,
                    errorMessage = errorCantidad,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                TacticalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Detalle del Cálculo Automático:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Precio Unitario Configurado ($tipoOperacion): $${String.format(Locale.getDefault(), "%,.0f", precioUnitarioAuto)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Cantidad seleccionada: $cantidadInt", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Monto Total a Cobrar: $${String.format(Locale.getDefault(), "%,.0f", montoTotalCalculado)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }

                AnimatedVisibility(
                    visible = errorGeneral != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    errorGeneral?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }
                }

                AnimatedVisibility(
                    visible = exitoMensaje,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    TacticalCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSemantic)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("$tipoOperacion registrada correctamente (Pendiente de Despacho).", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TacticalPrimaryButton(
                    text = "Confirmar y Procesar $tipoOperacion",
                    onClick = { procesarRegistro() },
                    modifier = Modifier.fillMaxWidth()
                )

                if (mostrarDialogoQrVenta) {
                    QrCarrouselModal(
                        unidades = qrUnidadesVenta,
                        clienteNombre = clienteNombreQr,
                        productoNombre = productoNombreQr,
                        tipoOperacion = tipoOperacionQr,
                        onDismiss = {
                            mostrarDialogoQrVenta = false
                            onVolver()
                        }
                    )
                }
            }
        }
    }
}
