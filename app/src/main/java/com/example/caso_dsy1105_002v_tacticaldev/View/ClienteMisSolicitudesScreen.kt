package com.example.caso_dsy1105_002v_tacticaldev.View

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caso_dsy1105_002v_tacticaldev.Model.AsistenciaRemota
import com.example.caso_dsy1105_002v_tacticaldev.Model.Usuario
import com.example.caso_dsy1105_002v_tacticaldev.Model.Venta
import com.example.caso_dsy1105_002v_tacticaldev.Model.Visita
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

private fun calcularMinimoDiasHabiles(diasHabilesRequeridos: Int): Long {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }
    var diasContados = 0
    while (diasContados < diasHabilesRequeridos) {
        cal.add(Calendar.DAY_OF_YEAR, 1)
        if (cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
            diasContados++
        }
    }
    return cal.timeInMillis
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteMisSolicitudesScreen(
    listaCotizaciones: List<Venta>,
    listaVisitas: List<Visita>,
    listaRemotas: List<AsistenciaRemota>,
    clienteActual: Usuario? = null,
    onCancelarCotizacion: (Venta) -> Unit,
    onCancelarVisita: (Visita) -> Unit,
    onCancelarRemota: (AsistenciaRemota) -> Unit,
    onReagendarCotizacion: (Venta) -> Unit,
    onReagendarVisita: (Visita) -> Unit,
    onReagendarRemota: (AsistenciaRemota) -> Unit,
    onVolver: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val tabs = listOf("Cotizaciones", "Visitas Presenciales", "Visitas Remotas", "Mis Equipos")
    val pagerState = rememberPagerState { tabs.size }

    var visitaAReagendar by remember { mutableStateOf<Visita?>(null) }
    var remotaAReagendar by remember { mutableStateOf<AsistenciaRemota?>(null) }
    var ventaQrSeleccionada by remember { mutableStateOf<Venta?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TacticalTopBar(
                    title = "Mis Solicitudes Realizadas",
                    onNavigationClick = onVolver
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                ScrollableTabRow(
                    selectedTabIndex = pagerState.currentPage,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    edgePadding = 16.dp
                ) {
                    tabs.forEachIndexed { index, titulo ->
                        Tab(
                            selected = pagerState.currentPage == index,
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            },
                            text = {
                                Text(
                                    titulo,
                                    color = if (pagerState.currentPage == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (pagerState.currentPage == index) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        )
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        when (page) {
                        0 -> {
                            if (listaCotizaciones.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No tienes cotizaciones solicitadas.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(listaCotizaciones) { cot ->
                                        val esCotizada = cot.estado.equals("Cotizada", ignoreCase = true)
                                        val esCancelada = cot.estado.contains("Cancelad", ignoreCase = true)

                                        TacticalCard(modifier = Modifier.fillMaxWidth(), elevation = 2.dp) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "ID Cotización: ${cot.ventaId}",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.weight(1f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    StatusBadge(text = cot.estado, statusColor = if (esCancelada) RedSemantic else EmeraldSemantic, maxLines = 1, softWrap = false)
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text("Producto: ${cot.productoNombre}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("Cantidad: ${cot.cantidad}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("Monto Estimado: $${String.format(Locale.getDefault(), "%,.0f", if (cot.montoTotal > 0) cot.montoTotal else cot.total)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)

                                                Spacer(modifier = Modifier.height(10.dp))

                                                Column(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    if (esCotizada) {
                                                        Button(
                                                            onClick = {
                                                                onReagendarCotizacion(
                                                                    cot.copy(estado = "Pendiente de Despacho")
                                                                )
                                                            },
                                                            modifier = Modifier.fillMaxWidth(),
                                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSemantic),
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                                        ) {
                                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("Aprobar Cotización", style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1, softWrap = false)
                                                        }
                                                    }

                                                    if (!esCancelada) {
                                                        Button(
                                                            onClick = { onCancelarCotizacion(cot.copy(estado = "Cancelada por Cliente")) },
                                                            modifier = Modifier.fillMaxWidth(),
                                                            colors = ButtonDefaults.buttonColors(containerColor = RedSemantic),
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                                        ) {
                                                            Text("Cancelar", style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1, softWrap = false)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            if (listaVisitas.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No tienes visitas presenciales solicitadas.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(listaVisitas) { vis ->
                                        val esCancelada = vis.estado.contains("Cancelad", ignoreCase = true)

                                        TacticalCard(modifier = Modifier.fillMaxWidth(), elevation = 2.dp) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "ID Visita: ${vis.visitaId}",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.weight(1f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    StatusBadge(text = vis.estado, statusColor = if (esCancelada) RedSemantic else EmeraldSemantic, maxLines = 1, softWrap = false)
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text("Fecha: ${vis.fecha} | Bloque: ${vis.bloqueHorario}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("Motivo: ${vis.motivo}", color = MaterialTheme.colorScheme.onSurfaceVariant)

                                                Spacer(modifier = Modifier.height(10.dp))
                                                Column(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    if (!esCancelada) {
                                                        OutlinedButton(
                                                            onClick = { visitaAReagendar = vis },
                                                            modifier = Modifier.fillMaxWidth(),
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                                        ) {
                                                            Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("Reagendar", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                                                        }
                                                        Button(
                                                            onClick = { onCancelarVisita(vis.copy(estado = "Cancelada por Cliente", motivoCancelacion = "Cancelada por Cliente")) },
                                                            modifier = Modifier.fillMaxWidth(),
                                                            colors = ButtonDefaults.buttonColors(containerColor = RedSemantic),
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                                        ) {
                                                            Text("Cancelar", style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1, softWrap = false)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            if (listaRemotas.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No tienes asistencias remotas solicitadas.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(listaRemotas) { rem ->
                                        val esCancelada = rem.estado.contains("Cancelad", ignoreCase = true)

                                        TacticalCard(modifier = Modifier.fillMaxWidth(), elevation = 2.dp) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "ID Asistencia: ${rem.asistenciaId}",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.weight(1f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    StatusBadge(text = rem.estado, statusColor = if (esCancelada) RedSemantic else EmeraldSemantic, maxLines = 1, softWrap = false)
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text("Fecha: ${rem.fecha} | Bloque: ${rem.bloqueHorario}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("Motivo: ${rem.motivo}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("Enlace: ${rem.enlaceReunion.ifBlank { "Pendiente por asignar" }}", color = MaterialTheme.colorScheme.primary)

                                                Spacer(modifier = Modifier.height(10.dp))
                                                Column(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    if (!esCancelada) {
                                                        OutlinedButton(
                                                            onClick = { remotaAReagendar = rem },
                                                            modifier = Modifier.fillMaxWidth(),
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                                        ) {
                                                            Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("Reagendar", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                                                        }
                                                        Button(
                                                            onClick = { onCancelarRemota(rem.copy(estado = "Cancelada por Cliente", motivoCancelacion = "Cancelada por Cliente")) },
                                                            modifier = Modifier.fillMaxWidth(),
                                                            colors = ButtonDefaults.buttonColors(containerColor = RedSemantic),
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                                        ) {
                                                            Text("Cancelar", style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1, softWrap = false)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            val clienteId = clienteActual?.usuarioId ?: ""
                            val clienteEmail = clienteActual?.correo ?: ""
                            val clienteNombre = clienteActual?.primerNombre ?: ""

                            val equiposCliente = listaCotizaciones.filter { venta ->
                                (venta.tipoOperacion == "Venta Directa" || venta.tipoOperacion == "Arriendo") &&
                                        (venta.estado.equals("CERRADA", ignoreCase = true) || venta.estado.equals("Completado", ignoreCase = true)) &&
                                        (venta.clienteId.equals(clienteId, ignoreCase = true) ||
                                                venta.clienteEmail.equals(clienteEmail, ignoreCase = true) ||
                                                venta.clienteNombre.contains(clienteNombre, ignoreCase = true))
                            }

                            if (equiposCliente.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No tienes equipos registrados.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(equiposCliente) { cot ->
                                        val esArriendo = cot.tipoOperacion == "Arriendo"

                                        TacticalCard(modifier = Modifier.fillMaxWidth(), elevation = 2.dp) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "ID: ${cot.ventaId}",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.weight(1f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    StatusBadge(text = if (esArriendo) "Arriendo Activo" else cot.estado, statusColor = EmeraldSemantic, maxLines = 1, softWrap = false)
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text("Producto: ${cot.productoNombre}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("Cantidad: ${cot.cantidad} unidad(es)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("Tipo: ${cot.tipoOperacion}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("Fecha: ${cot.fecha}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                                Spacer(modifier = Modifier.height(10.dp))
                                                Button(
                                                    onClick = {
                                                        ventaQrSeleccionada = cot
                                                    },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                                ) {
                                                    Text("Ver QRs (${cot.cantidad})", color = Color.White, fontWeight = FontWeight.Bold)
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
        }
    }

    visitaAReagendar?.let { vis ->
        DialogoReagendarSolicitudTactical(
            fechaActual = vis.fecha,
            bloqueActual = vis.bloqueHorario,
            esRemota = false,
            onDismiss = { visitaAReagendar = null },
            onConfirmar = { nuevaFecha, nuevoBloque ->
                onReagendarVisita(vis.copy(fecha = nuevaFecha, bloqueHorario = nuevoBloque, estado = "Reagendada por Cliente"))
                visitaAReagendar = null
            }
        )
    }

    remotaAReagendar?.let { rem ->
        DialogoReagendarSolicitudTactical(
            fechaActual = rem.fecha,
            bloqueActual = rem.bloqueHorario,
            esRemota = true,
            onDismiss = { remotaAReagendar = null },
            onConfirmar = { nuevaFecha, nuevoBloque ->
                onReagendarRemota(rem.copy(fecha = nuevaFecha, bloqueHorario = nuevoBloque, estado = "Reagendada por Cliente"))
                remotaAReagendar = null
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
            onDismiss = { ventaQrSeleccionada = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoReagendarSolicitudTactical(
    fechaActual: String,
    bloqueActual: String,
    esRemota: Boolean,
    onDismiss: () -> Unit,
    onConfirmar: (String, String) -> Unit
) {
    var fechaSeleccionada by remember { mutableStateOf(fechaActual) }
    var fechaSeleccionadaMillis by remember { mutableStateOf<Long?>(null) }
    var diaSemanaSeleccionado by remember { mutableIntStateOf(Calendar.MONDAY) }
    var bloqueHorario by remember { mutableStateOf(bloqueActual.ifBlank { if (esRemota) "09:00 - 11:00" else "09:00 - 12:00" }) }
    var mostrarDatePicker by remember { mutableStateOf(false) }
    var errorFecha by remember { mutableStateOf<String?>(null) }

    val minTimeMillis = calcularMinimoDiasHabiles(2)

    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                if (utcTimeMillis < minTimeMillis) return false
                val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcTimeMillis }
                return cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY
            }
        }
    )

    val opcionesBloques = remember(esRemota, diaSemanaSeleccionado) {
        if (esRemota && diaSemanaSeleccionado == Calendar.SATURDAY) {
            listOf("09:00 - 11:00", "12:00 - 14:00")
        } else {
            listOf("09:00 - 12:00", "12:00 - 15:00", "15:00 - 18:00")
        }
    }

    LaunchedEffect(opcionesBloques) {
        if (bloqueHorario !in opcionesBloques) {
            bloqueHorario = opcionesBloques.first()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (esRemota) "Reagendar Asistencia Remota" else "Reagendar Visita Presencial") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TacticalTextField(
                    value = fechaSeleccionada,
                    onValueChange = {},
                    label = "Nueva Fecha",
                    isError = errorFecha != null,
                    errorMessage = errorFecha,
                    trailingIcon = {
                        IconButton(onClick = { mostrarDatePicker = true }) {
                            Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Seleccionar Nuevo Bloque:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                opcionesBloques.forEach { bloque ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = (bloqueHorario == bloque),
                            onClick = { bloqueHorario = bloque }
                        )
                        Text(text = bloque, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        },
        confirmButton = {
            TacticalPrimaryButton(
                text = "Confirmar",
                onClick = {
                    if (fechaSeleccionada.isBlank() || fechaSeleccionada == fechaActual && fechaSeleccionadaMillis == null) {
                        errorFecha = "Selecciona una fecha válida"
                        return@TacticalPrimaryButton
                    }
                    errorFecha = null
                    onConfirmar(fechaSeleccionada, bloqueHorario)
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = MaterialTheme.colorScheme.primary)
            }
        }
    )

    if (mostrarDatePicker) {
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = millis }
                        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply { timeZone = TimeZone.getTimeZone("UTC") }
                        fechaSeleccionada = sdf.format(Date(millis))
                        fechaSeleccionadaMillis = millis
                        diaSemanaSeleccionado = cal.get(Calendar.DAY_OF_WEEK)
                        errorFecha = null
                    }
                    mostrarDatePicker = false
                }) { Text("Aceptar", color = MaterialTheme.colorScheme.primary) }
            },
            dismissButton = { TextButton(onClick = { mostrarDatePicker = false }) { Text("Cancelar", color = MaterialTheme.colorScheme.primary) } }
        ) { DatePicker(state = datePickerState) }
    }
}
