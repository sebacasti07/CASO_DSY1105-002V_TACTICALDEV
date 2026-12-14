package com.example.caso_dsy1105_002v_tacticaldev.View

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caso_dsy1105_002v_tacticaldev.Model.Visita
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminVisitasScreen(
    listaVisitas: List<Visita>,
    onActualizarVisita: (Visita) -> Unit,
    onVolver: () -> Unit
) {
    var visitaACancelar by remember { mutableStateOf<Visita?>(null) }
    var visitaAReprogramar by remember { mutableStateOf<Visita?>(null) }
    var visitaAReactivar by remember { mutableStateOf<Visita?>(null) }

    var motivoAdminCancelacion by remember { mutableStateOf("") }
    var datosConfirmacionReprogramacion by remember { mutableStateOf<Pair<Visita, Pair<String, String>>?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TacticalTopBar(
                    title = "Gestión de Visitas Presenciales",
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
                if (listaVisitas.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay visitas presenciales registradas.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(listaVisitas) { visita ->
                            val esCancelada = visita.estado.contains("Cancelad", ignoreCase = true)
                            val badgeColor = if (esCancelada) RedSemantic else EmeraldSemantic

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
                                            text = "Visita ID: ${visita.visitaId}",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        StatusBadge(text = visita.estado, statusColor = badgeColor, maxLines = 1, softWrap = false)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("Fecha: ${visita.fecha} | Bloque: ${visita.bloqueHorario}", color = MaterialTheme.colorScheme.onSurface)
                                    Text("Minimarket ID: ${visita.minimarketId}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Motivo: ${visita.motivo}", color = MaterialTheme.colorScheme.onSurfaceVariant)

                                    if (visita.motivoReprogramacion.isNotBlank()) {
                                        Text(
                                            text = "Motivo Reprogramación: ${visita.motivoReprogramacion}",
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }

                                    if (visita.motivoCancelacion.isNotBlank()) {
                                        Text(
                                            text = "Motivo Cancelación: ${visita.motivoCancelacion}",
                                            color = RedSemantic,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (!esCancelada) {
                                            OutlinedButton(
                                                onClick = { visitaAReprogramar = visita },
                                                modifier = Modifier.weight(1f),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                            ) {
                                                Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Reprogramar", fontSize = 13.sp, maxLines = 1, softWrap = false)
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Button(
                                                onClick = { visitaACancelar = visita; motivoAdminCancelacion = "" },
                                                modifier = Modifier.weight(1f),
                                                colors = ButtonDefaults.buttonColors(containerColor = RedSemantic),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                            ) {
                                                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Cancelar", fontSize = 13.sp, maxLines = 1, softWrap = false, color = Color.White)
                                            }
                                        } else {
                                            Button(
                                                onClick = { visitaAReactivar = visita },
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSemantic),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Reactivar Visita", style = MaterialTheme.typography.labelMedium, color = Color.White)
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
    }

    visitaACancelar?.let { visita ->
        AlertDialog(
            onDismissRequest = { visitaACancelar = null },
            title = { Text("Cancelar Visita Presencial") },
            text = {
                Column {
                    Text("Ingresa el motivo de cancelación para notificar al usuario:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    TacticalTextField(
                        value = motivoAdminCancelacion,
                        onValueChange = { motivoAdminCancelacion = it },
                        label = "Motivo de Cancelación",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val visitaCancelada = visita.copy(
                            estado = "Cancelada por Administrador",
                            motivoCancelacion = motivoAdminCancelacion.trim()
                        )
                        onActualizarVisita(visitaCancelada)
                        visitaACancelar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedSemantic)
                ) {
                    Text("Confirmar Cancelación", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { visitaACancelar = null }) { Text("Volver", color = MaterialTheme.colorScheme.primary) } }
        )
    }

    visitaAReactivar?.let { visita ->
        AlertDialog(
            onDismissRequest = { visitaAReactivar = null },
            title = { Text("Reactivar Visita Presencial") },
            text = { Text("¿Estás seguro de que deseas reactivar esta visita? Pasará nuevamente a estado Pendiente.", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                Button(
                    onClick = {
                        val visitaReactivada = visita.copy(
                            estado = "Pendiente",
                            motivoCancelacion = ""
                        )
                        onActualizarVisita(visitaReactivada)
                        visitaAReactivar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSemantic)
                ) {
                    Text("Reactivar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { visitaAReactivar = null }) { Text("Cancelar", color = MaterialTheme.colorScheme.primary) } }
        )
    }

    visitaAReprogramar?.let { visita ->
        DialogoFormularioReprogramarVisitaTactical(
            visitaActual = visita,
            onDismiss = { visitaAReprogramar = null },
            onSolicitarConfirmacion = { nuevaFecha, nuevoBloque, motivo ->
                datosConfirmacionReprogramacion = Pair(visita.copy(motivoReprogramacion = motivo), Pair(nuevaFecha, nuevoBloque))
                visitaAReprogramar = null
            }
        )
    }

    datosConfirmacionReprogramacion?.let { (visita, par) ->
        val (nuevaFecha, nuevoBloque) = par
        AlertDialog(
            onDismissRequest = { datosConfirmacionReprogramacion = null },
            title = { Text("Confirmar Reprogramación") },
            text = { Text("¿Estás seguro de que deseas reprogramar esta visita presencial para el $nuevaFecha ($nuevoBloque)?", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TacticalPrimaryButton(
                    text = "Confirmar y Reprogramar",
                    onClick = {
                        val visitaActualizada = visita.copy(
                            fecha = nuevaFecha,
                            bloqueHorario = nuevoBloque,
                            estado = "Reprogramada por Admin"
                        )
                        onActualizarVisita(visitaActualizada)
                        datosConfirmacionReprogramacion = null
                    }
                )
            },
            dismissButton = { TextButton(onClick = { datosConfirmacionReprogramacion = null }) { Text("Cancelar", color = MaterialTheme.colorScheme.primary) } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoFormularioReprogramarVisitaTactical(
    visitaActual: Visita,
    onDismiss: () -> Unit,
    onSolicitarConfirmacion: (String, String, String) -> Unit
) {
    var fechaSeleccionadaMillis by remember { mutableStateOf<Long?>(null) }
    var bloqueHorario by remember { mutableStateOf(visitaActual.bloqueHorario.ifBlank { "09:00 - 12:00" }) }
    var motivoReprogramacion by remember { mutableStateOf("") }
    var mostrarDatePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()

    val fechaFormateada = remember(fechaSeleccionadaMillis) {
        fechaSeleccionadaMillis?.let {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            sdf.format(Date(it))
        } ?: visitaActual.fecha
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reprogramar Visita") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TacticalTextField(
                    value = fechaFormateada,
                    onValueChange = {},
                    label = "Nueva Fecha",
                    trailingIcon = {
                        IconButton(onClick = { mostrarDatePicker = true }) {
                            Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Seleccionar Bloque:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                listOf("09:00 - 12:00", "15:00 - 18:00").forEach { bloque ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = (bloqueHorario == bloque),
                            onClick = { bloqueHorario = bloque }
                        )
                        Text(text = bloque, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                TacticalTextField(
                    value = motivoReprogramacion,
                    onValueChange = { motivoReprogramacion = it },
                    label = "Motivo de la Reprogramación",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TacticalPrimaryButton(
                text = "Continuar",
                onClick = { onSolicitarConfirmacion(fechaFormateada, bloqueHorario, motivoReprogramacion.trim()) }
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = MaterialTheme.colorScheme.primary) } }
    )

    if (mostrarDatePicker) {
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    fechaSeleccionadaMillis = datePickerState.selectedDateMillis
                    mostrarDatePicker = false
                }) { Text("Aceptar", color = MaterialTheme.colorScheme.primary) }
            },
            dismissButton = { TextButton(onClick = { mostrarDatePicker = false }) { Text("Cancelar", color = MaterialTheme.colorScheme.primary) } }
        ) { DatePicker(state = datePickerState) }
    }
}
