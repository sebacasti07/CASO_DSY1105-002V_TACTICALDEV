@file:Suppress("PackageName", "PackageDirectoryMismatch")
package com.example.caso_dsy1105_002v_tacticaldev.View

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.provider.MediaStore
import android.util.Size
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.util.Locale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.caso_dsy1105_002v_tacticaldev.Model.InventarioRepuesto
import com.example.caso_dsy1105_002v_tacticaldev.Model.Minimarket
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.util.concurrent.Executors

fun generarBitmapQr(data: String, width: Int = 300, height: Int = 300): Bitmap? {
    return try {
        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(data, BarcodeFormat.QR_CODE, width, height)
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bmp.setPixel(x, y, if (bitMatrix.get(x, y)) AndroidColor.BLACK else AndroidColor.WHITE)
            }
        }
        bmp
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Composable
fun QrCodeImage(
    data: String,
    modifier: Modifier = Modifier,
    sizeDp: Int = 100
) {
    val bitmap = remember(data) { generarBitmapQr(data, 300, 300) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Código QR: $data",
            modifier = modifier.size(sizeDp.dp)
        )
    }
}

data class QrOperacionInfo(
    val equipoNombre: String,
    val clienteNombre: String,
    val tipoOperacion: String
)

data class QrEquipoIncorrecto(
    val productoEscaneado: String,
    val equipoEsperadoNombre: String
)

@Composable
fun QrScannerDialog(
    listaInventario: List<InventarioRepuesto>,
    listaMinimarkets: List<Minimarket> = emptyList(),
    equipoEsperadoId: String? = null,
    equipoEsperadoNombre: String? = null,
    onProductoEscaneado: (InventarioRepuesto) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var tienePermisoCamara by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcherPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        tienePermisoCamara = concedido
        if (!concedido) {
            Toast.makeText(context, "Se requiere permiso de cámara para escanear códigos QR", Toast.LENGTH_LONG).show()
            onDismiss()
        }
    }

    LaunchedEffect(Unit) {
        if (!tienePermisoCamara) {
            launcherPermiso.launch(Manifest.permission.CAMERA)
        }
    }

    var productoDetectado by remember { mutableStateOf<InventarioRepuesto?>(null) }
    var escaneoPausado by remember { mutableStateOf(false) }
    var operacionInfo by remember { mutableStateOf<QrOperacionInfo?>(null) }
    var errorEscaneo by remember { mutableStateOf<String?>(null) }
    var verificacionOp by remember { mutableStateOf<QrOperacionInfo?>(null) }
    var colorBordeVisor by remember { mutableStateOf(Color(0xFF00E5FF)) }
    var equipoIncorrecto by remember { mutableStateOf<QrEquipoIncorrecto?>(null) }
    var equipoVerificadoVisita by remember { mutableStateOf<InventarioRepuesto?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (tienePermisoCamara) {
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx)
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(previewView.surfaceProvider)
                                }

                                val options = BarcodeScannerOptions.Builder()
                                    .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                                    .build()
                                val barcodeScanner = BarcodeScanning.getClient(options)

                                val imageAnalysis = ImageAnalysis.Builder()
                                    .setTargetResolution(Size(1280, 720))
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()

                                imageAnalysis.setAnalyzer(Executors.newSingleThreadExecutor()) { imageProxy ->
                                    @Suppress("UnsafeOptInUsageError")
                                    val mediaImage = imageProxy.image
                                    if (mediaImage != null && !escaneoPausado) {
                                        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                                        barcodeScanner.process(image)
                                            .addOnSuccessListener { barcodes ->
                                                for (barcode in barcodes) {
                                                    val rawValue = barcode.rawValue ?: ""
                                                    when {
                                                        rawValue.startsWith("TACTICAL-INV:") -> {
                                                            val invId = rawValue.removePrefix("TACTICAL-INV:")
                                                            val encontrado = listaInventario.find { it.inventarioId == invId || it.repuestoId == invId }
                                                            if (encontrado != null) {
                                                                escaneoPausado = true
                                                                if (equipoEsperadoId != null) {
                                                                    // Modo visita: validar que coincida con el equipo esperado
                                                                    if (encontrado.inventarioId != equipoEsperadoId && encontrado.repuestoId != equipoEsperadoId) {
                                                                        colorBordeVisor = Color.Red
                                                                        equipoIncorrecto = QrEquipoIncorrecto(
                                                                            productoEscaneado = encontrado.nombreRepuesto.ifBlank { encontrado.nombre },
                                                                            equipoEsperadoNombre = equipoEsperadoNombre ?: "Equipo esperado"
                                                                        )
                                                                    } else {
                                                                        colorBordeVisor = Color(0xFF00C853)
                                                                        equipoVerificadoVisita = encontrado
                                                                    }
                                                                } else {
                                                                    colorBordeVisor = Color(0xFF00E5FF)
                                                                    productoDetectado = encontrado
                                                                }
                                                                break
                                                            } else {
                                                                escaneoPausado = true
                                                                colorBordeVisor = Color.Red
                                                                errorEscaneo = "QR no válido: no corresponde a un producto o equipo registrado en TacticalDEV"
                                                                break
                                                            }
                                                        }
                                                        rawValue.startsWith("TACTICAL-OP:") -> {
                                                            escaneoPausado = true
                                                            val payload = rawValue.removePrefix("TACTICAL-OP:")
                                                            val parts = payload.split("|")
                                                            var clienteId = ""
                                                            var productoId = ""
                                                            var tipo = ""
                                                            parts.forEach { part ->
                                                                when {
                                                                    part.startsWith("CLI:") -> clienteId = part.removePrefix("CLI:")
                                                                    part.startsWith("PROD:") -> productoId = part.removePrefix("PROD:")
                                                                    part.startsWith("TIPO:") -> tipo = part.removePrefix("TIPO:")
                                                                }
                                                            }
                                                            val equipo = listaInventario.find { it.inventarioId == productoId || it.repuestoId == productoId }
                                                            val cliente = listaMinimarkets.find { it.minimarketId == clienteId }
                                                            if (equipo != null && cliente != null) {
                                                                if (equipoEsperadoId != null) {
                                                                    // Modo visita: validar que coincida con el equipo esperado
                                                                    if (equipo.inventarioId != equipoEsperadoId && equipo.repuestoId != equipoEsperadoId) {
                                                                        colorBordeVisor = Color.Red
                                                                        equipoIncorrecto = QrEquipoIncorrecto(
                                                                            productoEscaneado = equipo.nombreRepuesto.ifBlank { equipo.nombre },
                                                                            equipoEsperadoNombre = equipoEsperadoNombre ?: "Equipo esperado"
                                                                        )
                                                                    } else {
                                                                        colorBordeVisor = Color(0xFF00C853)
                                                                        equipoVerificadoVisita = equipo
                                                                    }
                                                                } else {
                                                                    colorBordeVisor = Color(0xFF00C853)
                                                                    operacionInfo = QrOperacionInfo(
                                                                        equipoNombre = equipo.nombreRepuesto.ifBlank { equipo.nombre },
                                                                        clienteNombre = cliente.nombre,
                                                                        tipoOperacion = tipo.ifBlank { "Operación" }
                                                                    )
                                                                }
                                                            } else {
                                                                colorBordeVisor = Color.Red
                                                                errorEscaneo = "QR no válido: no corresponde a un producto o equipo registrado en TacticalDEV"
                                                            }
                                                            break
                                                        }
                                                        else -> {
                                                            escaneoPausado = true
                                                            colorBordeVisor = Color.Red
                                                            errorEscaneo = "QR no válido: no corresponde a un producto o equipo registrado en TacticalDEV"
                                                            break
                                                        }
                                                    }
                                                }
                                            }
                                            .addOnCompleteListener {
                                                imageProxy.close()
                                            }
                                    } else {
                                        imageProxy.close()
                                    }
                                }

                                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                                try {
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageAnalysis)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Indicador de equipo esperado (cuando viene de una visita)
                    if (equipoEsperadoNombre?.isNotBlank() == true) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .statusBarsPadding()
                                .padding(top = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "Buscando QR de: $equipoEsperadoNombre",
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    // Visor Cuadrado Central con Canvas
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val canvasWidth = size.width
                        val canvasHeight = size.height
                        val boxSize = canvasWidth * 0.70f
                        val left = (canvasWidth - boxSize) / 2
                        val top = (canvasHeight - boxSize) / 2

                        val path = Path().apply {
                            addRoundRect(
                                androidx.compose.ui.geometry.RoundRect(
                                    left = left,
                                    top = top,
                                    right = left + boxSize,
                                    bottom = top + boxSize,
                                    cornerRadius = CornerRadius(24f, 24f)
                                )
                            )
                        }

                        clipPath(path, clipOp = ClipOp.Difference) {
                            drawRect(Color.Black.copy(alpha = 0.65f))
                        }

                        // Bordes resaltados (cian = escaneo, verde = válido, rojo = inválido)
                        drawPath(
                            path = path,
                            color = colorBordeVisor,
                            style = Stroke(width = 4.dp.toPx())
                        )
                    }

                    // Título e instrucciones encima
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Black.copy(alpha = 0.75f)
                        ) {
                            Text(
                                text = "Encuadra el código QR del producto",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                            )
                        }
                    }

                    // Botón Cerrar
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(16.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }

                // Diálogo de Confirmación de Producto Detectado
                productoDetectado?.let { prod ->
                    AlertDialog(
                        onDismissRequest = {
                            productoDetectado = null
                            escaneoPausado = false
                        },
                        title = { Text("Producto Detectado", fontWeight = FontWeight.Bold) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Nombre: ${prod.nombreRepuesto.ifBlank { prod.nombre }}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("ID Inventario: ${prod.inventarioId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Categoría: ${prod.categoria.ifBlank { prod.tipo }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Stock Disponible: ${prod.stockDisponible} un.", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("Precio Unitario: $${String.format(Locale.getDefault(), "%,.0f", prod.precioUnitario)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    onProductoEscaneado(prod)
                                    productoDetectado = null
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Seleccionar / Cargar a Informe", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                productoDetectado = null
                                escaneoPausado = false
                            }) {
                                Text("Escanear Otro", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    )
                }

                // Diálogo de información de operación (VENTA / ARRIENDO) escaneada por cliente
                operacionInfo?.let { info ->
                    AlertDialog(
                        onDismissRequest = {
                            operacionInfo = null
                            escaneoPausado = false
                        },
                        title = { Text("Operación Comercial", fontWeight = FontWeight.Bold) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Tipo: ${info.tipoOperacion}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("Cliente: ${info.clienteNombre}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Equipo: ${info.equipoNombre}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    operacionInfo = null
                                    escaneoPausado = false
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Aceptar y Cerrar", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                operacionInfo = null
                                escaneoPausado = false
                            }) {
                                Text("Escanear Otro", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    )
                }

                // Alerta de QR inválido (borde rojo del visor)
                errorEscaneo?.let {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .width(300.dp)
                            .padding(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "QR Inválido",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = {
                                    errorEscaneo = null
                                    colorBordeVisor = Color(0xFF00E5FF)
                                    escaneoPausado = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Reintentar", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Tarjeta de verificación de operación (borde verde del visor)
                verificacionOp?.let { info ->
                    Surface(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .width(300.dp)
                            .padding(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "✔ QR Corresponde — Equipo Verificado",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text("Tipo: ${info.tipoOperacion}", color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("Cliente: ${info.clienteNombre}", color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("Equipo: ${info.equipoNombre}", color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Button(
                                onClick = {
                                    verificacionOp = null
                                    colorBordeVisor = Color(0xFF00E5FF)
                                    escaneoPausado = false
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Confirmar", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Alerta de equipo incorrecto (visita) — borde rojo del visor
                equipoIncorrecto?.let { err ->
                    Surface(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .width(300.dp)
                            .padding(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "⚠ Equipo incorrecto",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "Escaneaste ${err.productoEscaneado}, pero esta visita corresponde a ${err.equipoEsperadoNombre}.",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = {
                                    equipoIncorrecto = null
                                    colorBordeVisor = Color(0xFF00E5FF)
                                    escaneoPausado = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Reintentar", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Tarjeta de equipo verificado para la visita (borde verde del visor)
                equipoVerificadoVisita?.let { prod ->
                    Surface(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .width(300.dp)
                            .padding(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "✔ Equipo verificado para esta visita",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text("Producto: ${prod.nombreRepuesto.ifBlank { prod.nombre }}", color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("ID: ${prod.inventarioId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Button(
                                onClick = {
                                    equipoVerificadoVisita = null
                                    colorBordeVisor = Color(0xFF00E5FF)
                                    escaneoPausado = false
                                    onProductoEscaneado(prod)
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Confirmar", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QrCarrouselModal(
    unidades: List<String>,
    clienteNombre: String,
    productoNombre: String,
    tipoOperacion: String,
    onDismiss: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val pagerState = rememberPagerState { unidades.size }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Barra superior con X de cerrar siempre visible
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .statusBarsPadding(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Códigos QR Generados",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Divider(modifier = Modifier.fillMaxWidth())

                // Información de la operación
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Cliente: $clienteNombre", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Equipo: $productoNombre", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Operación: $tipoOperacion", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                // Cuerpo central desplazable con carrusel HorizontalPager
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .padding(horizontal = 16.dp)
                    ) { page ->
                        val qrData = unidades[page]
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Unidad ${page + 1} de ${unidades.size}",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            QrCodeImage(data = qrData, sizeDp = 200)
                        }
                    }
                }

                // Botones fijos abajo: Compartir (PNG real) y Guardar (galería), luego Cerrar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .navigationBarsPadding(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val qrActual = unidades[pagerState.currentPage]
                            coroutineScope.launch {
                                val bitmap = generarBitmapQr(qrActual, 300, 300)
                                if (bitmap != null) {
                                    try {
                                        val shareDir = File(context.cacheDir, "shared_qr")
                                        shareDir.mkdirs()
                                        val shareFile = File(shareDir, "qr_share.png")
                                        val outputStream = java.io.FileOutputStream(shareFile)
                                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                                        outputStream.close()
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            shareFile
                                        )
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "image/png"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Compartir QR"))
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                        Toast.makeText(context, "Error al compartir QR", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Compartir",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    Button(
                        onClick = {
                            val qrActual = unidades[pagerState.currentPage]
                            val codigoUnico = qrActual.removePrefix("TACTICAL-OP:").replace("|", "_").replace(":", "_")
                            coroutineScope.launch {
                                val bitmap = generarBitmapQr(qrActual, 300, 300)
                                if (bitmap != null) {
                                    try {
                                        val values = ContentValues().apply {
                                            put(MediaStore.Images.Media.DISPLAY_NAME, "QR_$codigoUnico.png")
                                            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                                            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/TacticalDEV")
                                        }
                                        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                                        uri?.let { outputUri ->
                                            context.contentResolver.openOutputStream(outputUri)?.use { outputStream ->
                                                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                                            }
                                            Toast.makeText(context, "QR guardado en la galería (Pictures/TacticalDEV)", Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                        Toast.makeText(context, "Error al guardar QR en la galería", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Guardar",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .navigationBarsPadding()
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text(
                            text = "Cerrar",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
