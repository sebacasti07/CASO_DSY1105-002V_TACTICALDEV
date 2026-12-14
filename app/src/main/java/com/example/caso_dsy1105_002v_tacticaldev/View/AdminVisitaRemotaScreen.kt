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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.caso_dsy1105_002v_tacticaldev.Model.AsistenciaRemota
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminVisitaRemotaScreen(
    listaRemotas: List<AsistenciaRemota>,
    onActualizarRemota: (AsistenciaRemota) -> Unit,
    onVolver: () -> Unit
) {
    var remotaAEditar by remember { mutableStateOf<AsistenciaRemota?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TacticalTopBar(
                    title = "Gestión Visitas Remotas (Admin)",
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
                        Text("No hay solicitudes de asistencia remota.", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                        Text(
                                            text = "ID: ${remota.asistenciaId}",
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        StatusBadge(text = remota.estado, statusColor = EmeraldSemantic, maxLines = 1, softWrap = false)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("Cliente: ${remota.clienteNombre}", color = MaterialTheme.colorScheme.onSurface)
                                    Text("Fecha: ${remota.fecha} | Bloque: ${remota.bloqueHorario}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Motivo: ${remota.motivo}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Enlace Reunión: ${remota.enlaceReunion.ifBlank { "No asignado" }}", color = MaterialTheme.colorScheme.primary)

                                    Spacer(modifier = Modifier.height(10.dp))
                                    TacticalPrimaryButton(
                                        text = "Asignar Enlace",
                                        onClick = { remotaAEditar = remota },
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

    remotaAEditar?.let { remota ->
        var nuevoEnlace by remember { mutableStateOf(remota.enlaceReunion) }
        var nuevoEstado by remember { mutableStateOf(remota.estado) }

        AlertDialog(
            onDismissRequest = { remotaAEditar = null },
            title = { Text("Gestionar Asistencia Remota") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TacticalTextField(
                        value = nuevoEnlace,
                        onValueChange = { nuevoEnlace = it },
                        label = "Enlace de Reunión (Meet/Teams)",
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TacticalTextField(
                        value = nuevoEstado,
                        onValueChange = { nuevoEstado = it },
                        label = "Estado (Pendiente, Programada, Finalizada)",
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TacticalPrimaryButton(
                    text = "Guardar Cambios",
                    onClick = {
                        onActualizarRemota(
                            remota.copy(
                                enlaceReunion = nuevoEnlace.trim(),
                                estado = nuevoEstado.trim()
                            )
                        )
                        remotaAEditar = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { remotaAEditar = null }) { Text("Cancelar", color = MaterialTheme.colorScheme.primary) }
            }
        )
    }
}
