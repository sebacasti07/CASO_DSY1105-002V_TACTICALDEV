package com.example.caso_dsy1105_002v_tacticaldev.View

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caso_dsy1105_002v_tacticaldev.Model.Venta
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendedorMisVentasScreen(
    listaMisVentas: List<Venta>,
    onDarDeBajaArriendo: (Venta) -> Unit,
    onVolver: () -> Unit
) {
    var arriendoAConfirmar by remember { mutableStateOf<Venta?>(null) }
    var expandido by remember { mutableStateOf(false) }
    var mostrarDialogoQrVenta by remember { mutableStateOf(false) }
    var ventaQrSeleccionada by remember { mutableStateOf<Venta?>(null) }

    val totalVendido = remember(listaMisVentas) {
        listaMisVentas
            .filter { it.estado != "Arriendo Finalizado" && it.estado != "Dado de Baja" }
            .sumOf { if (it.montoTotal > 0) it.montoTotal else it.total }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TacticalTopBar(
                    title = "Mis Ventas y Arriendos",
                    onNavigationClick = onVolver
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TacticalCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandido = !expandido },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Resumen Personal de Operaciones",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                                fontSize = 14.sp
                            )
                            Icon(
                                imageVector = if (expandido) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = if (expandido) "Ocultar resumen" else "Mostrar resumen",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        AnimatedVisibility(
                            visible = expandido,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Total Operaciones Registradas: ${listaMisVentas.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Monto Total Activo: $${String.format(Locale.getDefault(), "%,.0f", totalVendido)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                if (listaMisVentas.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Aún no has registrado ninguna venta o arriendo.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(listaMisVentas) { venta ->
                            val esArriendo = venta.tipoOperacion == "Arriendo"
                            val arriendoActivo = esArriendo && venta.estado != "Arriendo Finalizado" && venta.estado != "Dado de Baja"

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
                                        Text(
                                            text = "ID Operación: ${venta.ventaId}",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        StatusBadge(text = if (arriendoActivo) "Arriendo Activo" else venta.estado, statusColor = EmeraldSemantic, maxLines = 1, softWrap = false)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("Cliente: ${venta.clienteNombre}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Producto / Equipo: ${venta.productoNombre}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Cantidad: ${venta.cantidad} unidad(es) | Precio Unitario: $${String.format(Locale.getDefault(), "%,.0f", venta.precioUnitario)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        "Monto Total: $${String.format(Locale.getDefault(), "%,.0f", if (venta.montoTotal > 0) venta.montoTotal else venta.total)}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text("Fecha: ${venta.fecha} | Estado: ${venta.estado}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                    if (venta.descripcion.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Descripción: ${venta.descripcion}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }

                                    GaleriaFotos(fotosUrlsString = venta.fotosUrls)

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = {
                                            ventaQrSeleccionada = venta
                                            mostrarDialogoQrVenta = true
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Text("Ver QRs (${venta.cantidad})", color = Color.White, fontWeight = FontWeight.Bold)
                                    }

                                    if (arriendoActivo) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = { arriendoAConfirmar = venta },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = RedSemantic)
                                        ) {
                                            Text("Dar de Baja Arriendo", color = Color.White, fontWeight = FontWeight.Bold)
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

    arriendoAConfirmar?.let { arriendo ->
        AlertDialog(
            onDismissRequest = { arriendoAConfirmar = null },
            title = { Text("Confirmar Baja de Arriendo") },
            text = {
                Text(
                    "¿Estás seguro de que deseas dar de baja el arriendo del equipo '${arriendo.productoNombre}' para el cliente '${arriendo.clienteNombre}'?\n\n" +
                            "Esta acción marcará el contrato como finalizado y devolverá ${arriendo.cantidad} unidad(es) al stock disponible del inventario.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDarDeBajaArriendo(arriendo)
                        arriendoAConfirmar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedSemantic)
                ) {
                    Text("Confirmar Baja y Reponer Stock", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { arriendoAConfirmar = null }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }

    ventaQrSeleccionada?.let { venta ->
        val clienteId = venta.minimarketId
        val productoId = venta.repuestoId
        val tipo = venta.tipoOperacion
        val qrUnidades = (1..venta.cantidad).map { index ->
            "TACTICAL-OP:${venta.ventaId}-U$index|CLI:$clienteId|PROD:$productoId|TIPO:$tipo"
        }
        QrCarrouselModal(
            unidades = qrUnidades,
            clienteNombre = venta.clienteNombre,
            productoNombre = venta.productoNombre,
            tipoOperacion = tipo,
            onDismiss = {
                ventaQrSeleccionada = null
                mostrarDialogoQrVenta = false
            }
        )
    }
}
