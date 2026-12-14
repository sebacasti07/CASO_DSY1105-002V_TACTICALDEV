package com.example.caso_dsy1105_002v_tacticaldev.View

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.caso_dsy1105_002v_tacticaldev.Model.Usuario
import com.example.caso_dsy1105_002v_tacticaldev.Model.Venta
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteMisEquiposScreen(
    listaVentas: List<Venta>,
    clienteActual: Usuario? = null,
    onVolver: () -> Unit
) {
    var ventaQrSeleccionada by remember { mutableStateOf<Venta?>(null) }

    val clienteId = clienteActual?.usuarioId ?: ""
    val clienteEmail = clienteActual?.correo ?: ""
    val clienteNombre = clienteActual?.primerNombre ?: ""

    val equiposCliente = listaVentas.filter { venta ->
        (venta.tipoOperacion == "Venta Directa" || venta.tipoOperacion == "Arriendo") &&
            (venta.clienteId.equals(clienteId, ignoreCase = true) ||
                venta.clienteEmail.equals(clienteEmail, ignoreCase = true) ||
                venta.clienteNombre.contains(clienteNombre, ignoreCase = true) ||
                (clienteEmail.equals("cliente@tacticaldev.cl", ignoreCase = true) &&
                    (venta.clienteNombre.contains("Minimarket", ignoreCase = true) ||
                        venta.clienteNombre.contains("Don Pepe", ignoreCase = true))))
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TacticalTopBar(
                    title = "Mis Equipos Adquiridos / Arrendados",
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
                if (equiposCliente.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aún no tienes equipos registrados por compras o arriendos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(equiposCliente) { venta ->
                            val esArriendo = venta.tipoOperacion == "Arriendo"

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
                                            text = venta.productoNombre.ifBlank { "Equipo" },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        StatusBadge(
                                            text = if (esArriendo) "Arriendo Activo" else "Venta",
                                            statusColor = EmeraldSemantic
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Producto: ${venta.productoNombre}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Modalidad: ${venta.tipoOperacion}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Cantidad: ${venta.cantidad} unidad(es)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Fecha: ${venta.fecha}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Estado: ${venta.estado}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = {
                                            ventaQrSeleccionada = venta
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Text("Ver QRs (${venta.cantidad})", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    ventaQrSeleccionada?.let { venta ->
        val ventaClienteId = venta.clienteId
        val productoId = venta.repuestoId
        val tipo = venta.tipoOperacion
        val qrUnidades = (1..venta.cantidad).map { index ->
            "TACTICAL-OP:${venta.ventaId}-U$index|CLI:$ventaClienteId|PROD:$productoId|TIPO:$tipo"
        }
        QrCarrouselModal(
            unidades = qrUnidades,
            clienteNombre = venta.clienteNombre,
            productoNombre = venta.productoNombre,
            tipoOperacion = tipo,
            onDismiss = { ventaQrSeleccionada = null }
        )
    }
}
