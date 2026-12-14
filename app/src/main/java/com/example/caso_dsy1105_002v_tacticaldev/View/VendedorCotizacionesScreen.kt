package com.example.caso_dsy1105_002v_tacticaldev.View

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.caso_dsy1105_002v_tacticaldev.Model.Usuario
import com.example.caso_dsy1105_002v_tacticaldev.Model.Venta
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendedorCotizacionesScreen(
    vendedorActual: Usuario?,
    listaCotizaciones: List<Venta>,
    onResponderCotizacion: (Venta) -> Unit,
    onVolver: () -> Unit
) {
    var cotizacionAEditar by remember { mutableStateOf<Venta?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TacticalTopBar(
                    title = "Cotizaciones Solicitadas por Clientes",
                    onNavigationClick = onVolver
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                if (listaCotizaciones.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay solicitudes de cotización pendientes.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(listaCotizaciones) { cot ->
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
                                        Text("ID Cotización: ${cot.ventaId}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        StatusBadge(text = cot.estado, statusColor = EmeraldSemantic)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("Cliente: ${cot.clienteNombre}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Producto / Equipo: ${cot.productoNombre}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Cantidad: ${cot.cantidad}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (cot.detalle.isNotBlank()) {
                                        Text("Detalle: ${cot.detalle}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        "Monto Cotizado: $${String.format(Locale.getDefault(), "%,.0f", if (cot.montoTotal > 0) cot.montoTotal else cot.total)}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))
                                    TacticalPrimaryButton(
                                        text = "Responder / Fijar Precio",
                                        onClick = { cotizacionAEditar = cot },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    cotizacionAEditar?.let { cot ->
        var precioTexto by remember { mutableStateOf(if (cot.precioUnitario > 0) cot.precioUnitario.toInt().toString() else "") }
        var errorPrecio by remember { mutableStateOf<String?>(null) }

        fun validar(): Boolean {
            val pUnit = precioTexto.toDoubleOrNull()
            errorPrecio = if (pUnit == null || pUnit <= 0.0) "Ingresa un precio cotizado válido mayor a 0" else null
            return errorPrecio == null
        }

        AlertDialog(
            onDismissRequest = { cotizacionAEditar = null },
            title = { Text("Responder Cotización") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cliente: ${cot.clienteNombre}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Producto: ${cot.productoNombre} (${cot.cantidad} unidad/es)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TacticalTextField(
                        value = precioTexto,
                        onValueChange = {
                            if (it.all { char -> char.isDigit() }) {
                                precioTexto = it
                                errorPrecio = null
                            }
                        },
                        label = "Precio Unitario Cotizado ($)",
                        isError = errorPrecio != null,
                        errorMessage = errorPrecio,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TacticalPrimaryButton(
                    text = "Guardar y Responder",
                    onClick = {
                        if (validar()) {
                            val pUnit = precioTexto.toDouble()
                            val totalCalc = pUnit * cot.cantidad
                            val cotActualizada = cot.copy(
                                vendedorId = vendedorActual?.usuarioId ?: cot.vendedorId,
                                vendedorNombre = "${vendedorActual?.primerNombre ?: ""} ${vendedorActual?.apellido ?: ""}".trim(),
                                precioUnitario = pUnit,
                                total = totalCalc,
                                montoTotal = totalCalc,
                                estado = "Cotizada"
                            )
                            onResponderCotizacion(cotActualizada)
                            cotizacionAEditar = null
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { cotizacionAEditar = null }) { Text("Cancelar", color = MaterialTheme.colorScheme.primary) }
            }
        )
    }
}
