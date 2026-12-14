package com.example.caso_dsy1105_002v_tacticaldev.View

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.caso_dsy1105_002v_tacticaldev.Network.RetrofitClient
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendedorHomeScreen(
    onNavigateToCotizaciones: () -> Unit,
    onNavigateToRegistrarVenta: () -> Unit,
    onNavigateToInventario: () -> Unit,
    onNavigateToMisVentas: () -> Unit,
    onLogout: () -> Unit
) {
    var mostrarDialogoLogout by remember { mutableStateOf(false) }
    var valorUf by remember { mutableStateOf("Cargando valor UF...") }

    LaunchedEffect(Unit) {
        try {
            val response = withContext(Dispatchers.IO) {
                RetrofitClient.externalApiService.obtenerIndicadores()
            }
            if (response.isSuccessful) {
                val json = response.body()
                val ufValor = json?.getAsJsonObject("uf")?.get("valor")?.asDouble
                valorUf = if (ufValor != null) "$$ufValor" else "Valor UF no disponible"
            } else {
                valorUf = "Valor UF no disponible"
            }
        } catch (_: Exception) {
            valorUf = "Valor UF no disponible (Sin conexión)"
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
                    title = "Panel Vendedor - TacticalDEV",
                    actions = {
                        IconButton(onClick = { mostrarDialogoLogout = true }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = "Cerrar Sesión",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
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
                TacticalCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Indicador Económico del Día",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "Valor UF: $valorUf",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        StatusBadge(text = "VENDEDOR", statusColor = EmeraldSemantic)
                    }
                }

                Text(
                    text = "Gestión Comercial y Ventas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                VendedorMenuCard(
                    titulo = "Solicitudes de Cotización",
                    descripcion = "Revisa y responde cotizaciones requeridas por los clientes en tiempo real.",
                    icono = Icons.Default.ShoppingCart,
                    onClick = onNavigateToCotizaciones
                )

                VendedorMenuCard(
                    titulo = "Registrar Venta o Arriendo",
                    descripcion = "Procesa ventas directas o contratos de arriendo de maquinaria refrigerada.",
                    icono = Icons.Default.Edit,
                    onClick = onNavigateToRegistrarVenta
                )

                VendedorMenuCard(
                    titulo = "Gestión de Inventario",
                    descripcion = "Consulta la disponibilidad de equipos, precios de venta y arriendo asignados.",
                    icono = Icons.AutoMirrored.Filled.List,
                    onClick = onNavigateToInventario
                )

                VendedorMenuCard(
                    titulo = "Mis Ventas Realizadas",
                    descripcion = "Consulta el historial de todas las operaciones de venta y arriendo que has procesado.",
                    icono = Icons.Default.CheckCircle,
                    onClick = onNavigateToMisVentas
                )

                Spacer(modifier = Modifier.height(16.dp))

                TacticalOutlinedButton(
                    text = "Cerrar Sesión",
                    onClick = { mostrarDialogoLogout = true }
                )
            }
        }
    }

    if (mostrarDialogoLogout) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoLogout = false },
            title = { Text("Cerrar Sesión") },
            text = { Text("¿Está seguro de que desea cerrar sesión?") },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoLogout = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Sí, Cerrar Sesión", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoLogout = false }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }
}

@Composable
private fun VendedorMenuCard(titulo: String, descripcion: String, icono: ImageVector, onClick: () -> Unit) {
    TacticalCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        elevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icono,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
