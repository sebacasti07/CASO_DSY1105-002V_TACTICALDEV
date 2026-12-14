package com.example.caso_dsy1105_002v_tacticaldev.View

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import android.content.Intent
import android.location.Geocoder
import android.net.Uri
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.caso_dsy1105_002v_tacticaldev.Model.AsistenciaRemota
import com.example.caso_dsy1105_002v_tacticaldev.Model.InventarioRepuesto
import com.example.caso_dsy1105_002v_tacticaldev.Model.Visita
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*
import java.util.concurrent.Executors

@SuppressLint("MissingPermission")
private fun obtenerUbicacionGpsReal(
    context: Context,
    onCoordenadasObtenidas: (lat: Double, lon: Double, gpsTexto: String) -> Unit,
    onDireccionObtenida: (direccion: String) -> Unit,
    onError: (mensaje: String) -> Unit
) {
    try {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

        if (!isGpsEnabled && !isNetworkEnabled) {
            onError("Activa la ubicación/GPS del teléfono e intenta nuevamente")
            return
        }

        var ubicacionReportada = false

        fun geocodificarDireccion(lat: Double, lon: Double) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val geocoder = Geocoder(context, Locale("es", "CL"))
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        geocoder.getFromLocation(lat, lon, 1) { addresses ->
                            val addr = addresses.firstOrNull()
                            val direccionReal = addr?.getAddressLine(0) ?: "${addr?.thoroughfare ?: ""} ${addr?.subThoroughfare ?: ""}, ${addr?.locality ?: ""}".trim(',', ' ')
                            if (direccionReal.isNotBlank()) {
                                CoroutineScope(Dispatchers.Main).launch {
                                    onDireccionObtenida(direccionReal)
                                }
                            }
                        }
                    } else {
                        @Suppress("DEPRECATION")
                        val addresses = geocoder.getFromLocation(lat, lon, 1)
                        val addr = addresses?.firstOrNull()
                        val direccionReal = addr?.getAddressLine(0) ?: "${addr?.thoroughfare ?: ""} ${addr?.subThoroughfare ?: ""}, ${addr?.locality ?: ""}".trim(',', ' ')
                        if (direccionReal.isNotBlank()) {
                            CoroutineScope(Dispatchers.Main).launch {
                                onDireccionObtenida(direccionReal)
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        fun reportarUbicacion(location: Location) {
            ubicacionReportada = true
            val lat = location.latitude
            val lon = location.longitude
            val gpsTexto = "Lat: ${String.format(Locale.US, "%.5f", lat)}, Lon: ${String.format(Locale.US, "%.5f", lon)}"

            CoroutineScope(Dispatchers.Main).launch {
                onCoordenadasObtenidas(lat, lon, gpsTexto)
            }
            geocodificarDireccion(lat, lon)
        }

        // 1. Check last known location immediately (<0.5s)
        val lastNetwork = if (isNetworkEnabled) locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) else null
        val lastGps = if (isGpsEnabled) locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER) else null
        val lastPassive = locationManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)

        val mejorUltimaUbicacion = listOfNotNull(lastNetwork, lastGps, lastPassive).maxByOrNull { it.time }
        if (mejorUltimaUbicacion != null) {
            reportarUbicacion(mejorUltimaUbicacion)
        }

        // 2. Request fresh location updates (NETWORK_PROVIDER is fast indoors)
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                reportarUbicacion(location)
                try { locationManager.removeUpdates(this) } catch (_: Exception) {}
            }
            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(p0: String?, p1: Int, p2: Bundle?) {}
            override fun onProviderEnabled(p0: String) {}
            override fun onProviderDisabled(p0: String) {}
        }

        if (isNetworkEnabled) {
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 1000L, 0f, listener)
        }
        if (isGpsEnabled) {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, listener)
        }

        // 3. Timeout after 6 seconds if no location was ever obtained
        CoroutineScope(Dispatchers.Main).launch {
            kotlinx.coroutines.delay(6000L)
            if (!ubicacionReportada) {
                try { locationManager.removeUpdates(listener) } catch (_: Exception) {}
                onError("Activa la ubicación/GPS del teléfono e intenta nuevamente")
            }
        }

    } catch (e: Exception) {
        e.printStackTrace()
        onError("Activa la ubicación/GPS del teléfono e intenta nuevamente")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TecnicoVisitasScreen(
    listaVisitas: List<Visita>,
    listaRemotas: List<AsistenciaRemota> = emptyList(),
    listaInventario: List<InventarioRepuesto> = emptyList(),
    onActualizarVisita: (Visita) -> Unit,
    onActualizarRemota: (AsistenciaRemota) -> Unit = {},
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    var visitaAEditar by remember { mutableStateOf<Visita?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TacticalTopBar(
                    title = "Visitas Técnicas en Terreno",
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
                        Text("No hay visitas técnicas presenciales programadas.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(listaVisitas) { visita ->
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
                                            text = "ID Visita: ${visita.visitaId}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        StatusBadge(text = visita.estado, statusColor = EmeraldSemantic, maxLines = 1, softWrap = false)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("Cliente: ${visita.clienteNombre}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Dirección: ${visita.direccion.ifBlank { "No especificada" }}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Fecha: ${visita.fecha} | Bloque: ${visita.bloqueHorario}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Motivo: ${visita.motivo}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    val equipoMostrar = visita.equipoNombre.ifBlank { "Equipo general / Por identificar" }
                                    val equipoIdMostrar = if (visita.equipoId.isBlank()) "" else " (${visita.equipoId})"
                                    Text(
                                        text = "Equipo a reparar: $equipoMostrar$equipoIdMostrar",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    if (visita.ubicacionGps.isNotBlank()) {
                                        Text("📍 GPS Registro: ${visita.ubicacionGps}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    if (visita.observacionesTecnico.isNotBlank()) {
                                        Text("Observaciones: ${visita.observacionesTecnico}", color = MaterialTheme.colorScheme.onSurface)
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = { visitaAEditar = visita },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Text(
                                            text = "Atender Visita",
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            softWrap = false,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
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

    visitaAEditar?.let { visita ->
        var obs by remember { mutableStateOf(visita.observacionesTecnico) }
        var gpsActual by remember { mutableStateOf(visita.ubicacionGps) }
        var mostrarEscanerQr by remember { mutableStateOf(false) }

        if (mostrarEscanerQr) {
            QrScannerDialog(
                listaInventario = listaInventario,
                equipoEsperadoId = visita.equipoId.ifBlank { null },
                equipoEsperadoNombre = visita.equipoNombre.ifBlank { null },
                onProductoEscaneado = { prod ->
                    val info = "Producto QR: ${prod.nombreRepuesto.ifBlank { prod.nombre }} (ID: ${prod.inventarioId})"
                    if (!obs.contains(prod.inventarioId)) {
                        obs = if (obs.isBlank()) info else "$obs | $info"
                    }
                    Toast.makeText(context, "Producto ${prod.nombreRepuesto.ifBlank { prod.nombre }} cargado al informe", Toast.LENGTH_LONG).show()
                },
                onDismiss = { mostrarEscanerQr = false }
            )
        }
        var latActual by remember { mutableDoubleStateOf(0.0) }
        var lonActual by remember { mutableDoubleStateOf(0.0) }
        var direccionGeocodificada by remember { mutableStateOf("") }
        var nuevoEstado by remember { mutableStateOf("Atendida") }
        var codigoQrEscaneado by remember { mutableStateOf("") }
        var fotoQrBitmap by remember { mutableStateOf<Bitmap?>(null) }

        fun ejecutarCapturaGps() {
            gpsActual = "Buscando ubicación..."
            obtenerUbicacionGpsReal(
                context = context,
                onCoordenadasObtenidas = { lat, lon, textoGps ->
                    latActual = lat
                    lonActual = lon
                    gpsActual = textoGps
                },
                onDireccionObtenida = { direccion ->
                    direccionGeocodificada = direccion
                    if (direccion.isNotBlank() && !obs.contains(direccion)) {
                        obs = if (obs.isBlank()) "Dirección GPS: $direccion" else "$obs | Dirección GPS: $direccion"
                    }
                },
                onError = { mensaje ->
                    if (latActual == 0.0 && lonActual == 0.0) {
                        gpsActual = "Sin registrar"
                    }
                    Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
                }
            )
        }

        val launcherPermisoUbicacion = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permisos ->
            val concedido = permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (concedido) {
                ejecutarCapturaGps()
            } else {
                Toast.makeText(context, "Activa la ubicación/GPS del teléfono e intenta nuevamente", Toast.LENGTH_LONG).show()
            }
        }

        val launcherCamaraQr = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicturePreview()
        ) { bitmap: Bitmap? ->
            if (bitmap != null) {
                fotoQrBitmap = bitmap
                codigoQrEscaneado = "QR-EQ-" + (1000..9999).random()
                Toast.makeText(context, "Foto del QR capturada correctamente", Toast.LENGTH_SHORT).show()
            }
        }

        val launcherPermisoCamara = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { concedido ->
            if (concedido) {
                launcherCamaraQr.launch(null)
            } else {
                Toast.makeText(context, "Se requiere permiso de cámara para escanear el QR", Toast.LENGTH_LONG).show()
            }
        }

        fun solicitarGps() {
            val tieneFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val tieneCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

            if (tieneFine || tieneCoarse) {
                ejecutarCapturaGps()
            } else {
                launcherPermisoUbicacion.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }

        fun abrirGoogleMaps() {
            if (latActual != 0.0 && lonActual != 0.0) {
                val uri = Uri.parse("geo:$latActual,$lonActual?q=$latActual,$lonActual")
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    setPackage("com.google.android.apps.maps")
                }
                try {
                    context.startActivity(intent)
                } catch (_: Exception) {
                    val genericIntent = Intent(Intent.ACTION_VIEW, uri)
                    context.startActivity(genericIntent)
                }
            } else {
                Toast.makeText(context, "Primero obtén la ubicación GPS", Toast.LENGTH_SHORT).show()
            }
        }

        fun abrirCamara() {
            val tieneCamara = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
            if (tieneCamara) {
                launcherCamaraQr.launch(null)
            } else {
                launcherPermisoCamara.launch(Manifest.permission.CAMERA)
            }
        }

        AlertDialog(
            onDismissRequest = { visitaAEditar = null },
            title = { Text("Atender Visita Presencial") },
            text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val equipoModal = visita.equipoNombre.ifBlank { "Equipo general / Por identificar" }
                    val equipoIdModal = if (visita.equipoId.isBlank()) "" else " (${visita.equipoId})"
                    Text(
                        text = "Equipo a reparar: $equipoModal$equipoIdModal",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (gpsActual.isNotBlank()) "GPS: $gpsActual" else "GPS: Sin registrar",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (direccionGeocodificada.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Dirección Real: $direccionGeocodificada",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { solicitarGps() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "📍 Obtener Ubicación GPS",
                            fontSize = 14.sp,
                            maxLines = 1,
                            softWrap = false,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (latActual != 0.0 && lonActual != 0.0) {
                        Button(
                            onClick = { abrirGoogleMaps() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Ver en Google Maps",
                                fontSize = 13.sp,
                                maxLines = 1,
                                softWrap = false,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    TacticalOutlinedButton(
                        text = "📷 Escanear QR Producto",
                        onClick = { mostrarEscanerQr = true }
                    )

                    fotoQrBitmap?.let { bmp ->
                        Text("Vista Previa Foto Capturada:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Foto QR Escaneada",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        )
                    }

                    if (codigoQrEscaneado.isNotBlank()) {
                        Text("Código QR: $codigoQrEscaneado", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    TacticalTextField(
                        value = obs,
                        onValueChange = { obs = it },
                        label = "Observaciones del Informe Técnico",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false
                    )

                    Text("Estado:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Row {
                        FilterChip(
                            selected = (nuevoEstado == "Atendida"),
                            onClick = { nuevoEstado = "Atendida" },
                            label = { Text("Atendida") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FilterChip(
                            selected = (nuevoEstado == "En Proceso"),
                            onClick = { nuevoEstado = "En Proceso" },
                            label = { Text("En Proceso") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            },
            confirmButton = {
                TacticalPrimaryButton(
                    text = "Guardar Informe",
                    onClick = {
                        val obsFinal = if (codigoQrEscaneado.isNotBlank()) "$obs [QR Equipo: $codigoQrEscaneado]".trim() else obs
                        onActualizarVisita(
                            visita.copy(
                                observacionesTecnico = obsFinal.trim(),
                                ubicacionGps = gpsActual,
                                estado = nuevoEstado
                            )
                        )
                        visitaAEditar = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { visitaAEditar = null }) { Text("Cancelar", color = MaterialTheme.colorScheme.primary) }
            }
        )
    }
}
