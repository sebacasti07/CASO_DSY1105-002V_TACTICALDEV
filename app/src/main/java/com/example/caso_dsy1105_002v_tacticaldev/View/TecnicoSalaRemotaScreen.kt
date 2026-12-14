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
import com.example.caso_dsy1105_002v_tacticaldev.Model.AsistenciaRemota
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TecnicoSalaRemotaScreen(
    listaRemotas: List<AsistenciaRemota>,
    onFinalizarReunion: (AsistenciaRemota) -> Unit,
    onVolver: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TacticalTopBar(
                    title = "Sala de Asistencia Remota",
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
                if (listaRemotas.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay reuniones o asistencias remotas programadas.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(listaRemotas) { remota ->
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
                                        Text("Cliente: ${remota.clienteNombre}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        StatusBadge(text = remota.estado, statusColor = EmeraldSemantic)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("Fecha: ${remota.fecha} | Bloque: ${remota.bloqueHorario}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Motivo: ${remota.motivo}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Enlace Reunión: ${remota.enlaceReunion.ifBlank { "Sin Enlace Generado" }}", color = MaterialTheme.colorScheme.primary)

                                    if (remota.estado != "Finalizada" && remota.estado != "Atendida") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        TacticalPrimaryButton(
                                            text = "Marcar Asistencia como Atendida",
                                            onClick = {
                                                onFinalizarReunion(remota.copy(estado = "Atendida"))
                                            },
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
    }
}
