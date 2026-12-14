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
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteHomeScreen(
    onNavigateToSolicitarCotizacion: () -> Unit,
    onNavigateToSolicitarVisita: () -> Unit,
    onNavigateToSolicitarVisitaRemota: () -> Unit,
    onNavigateToMisSolicitudes: () -> Unit,
    onNavigateToMisEquipos: () -> Unit,
    onNavigateToCatalogoEquipos: () -> Unit,
    onLogout: () -> Unit
) {
    var mostrarDialogoLogout by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TacticalTopBar(
                    title = "Panel de Cliente - TacticalDEV",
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
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Portal de Clientes",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Solicita servicios, cotizaciones y revisa tus equipos",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusBadge(text = "CLIENTE", statusColor = EmeraldSemantic)
                    }
                }

                Text(
                    text = "Servicios y Solicitudes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                ClienteMenuCard(
                    titulo = "Solicitar Cotización",
                    descripcion = "Pide presupuesto para equipos o repuestos (2 días hábiles de anticipación).",
                    icono = Icons.Default.ShoppingCart,
                    onClick = onNavigateToSolicitarCotizacion
                )

                ClienteMenuCard(
                    titulo = "Solicitar Visita Presencial",
                    descripcion = "Agenda una revisión en tu local (Lunes a Viernes, 2 días hábiles de anticipación).",
                    icono = Icons.Default.LocationOn,
                    onClick = onNavigateToSolicitarVisita
                )

                ClienteMenuCard(
                    titulo = "Solicitar Visita Remota",
                    descripcion = "Atención a distancia (Lunes a Sábado, 1 día de anticipación).",
                    icono = Icons.Default.Phone,
                    onClick = onNavigateToSolicitarVisitaRemota
                )

                ClienteMenuCard(
                    titulo = "Mis Solicitudes",
                    descripcion = "Revisa el estado de tus solicitudes (Pendientes y Realizadas).",
                    icono = Icons.Default.DateRange,
                    onClick = onNavigateToMisSolicitudes
                )

                ClienteMenuCard(
                    titulo = "Mis Equipos",
                    descripcion = "Consulta el historial de tus equipos comprados y arrendados.",
                    icono = Icons.Default.Home,
                    onClick = onNavigateToMisEquipos
                )

                ClienteMenuCard(
                    titulo = "Catálogo Equipos",
                    descripcion = "Vitrina de equipos de refrigeración disponibles.",
                    icono = Icons.AutoMirrored.Filled.List,
                    onClick = onNavigateToCatalogoEquipos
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
private fun ClienteMenuCard(titulo: String, descripcion: String, icono: ImageVector, onClick: () -> Unit) {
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
