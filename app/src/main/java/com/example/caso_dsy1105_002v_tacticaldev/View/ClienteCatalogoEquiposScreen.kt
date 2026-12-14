package com.example.caso_dsy1105_002v_tacticaldev.View

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.caso_dsy1105_002v_tacticaldev.Model.InventarioRepuesto
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteCatalogoEquiposScreen(
    listaInventario: List<InventarioRepuesto>,
    onSolicitarCotizacionClick: () -> Unit,
    onVolver: () -> Unit
) {
    var filtroTexto by remember { mutableStateOf("") }

    val listaFiltrada = remember(filtroTexto, listaInventario) {
        if (filtroTexto.isBlank()) listaInventario
        else listaInventario.filter {
            val nombre = it.nombreRepuesto.ifBlank { it.nombre }
            nombre.contains(filtroTexto, ignoreCase = true) ||
                    it.categoria.contains(filtroTexto, ignoreCase = true) ||
                    it.tipo.contains(filtroTexto, ignoreCase = true)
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
                    title = "Vitrina de Equipos y Repuestos",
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
                TacticalTextField(
                    value = filtroTexto,
                    onValueChange = { filtroTexto = it },
                    label = "Buscar en el catálogo...",
                    trailingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (listaFiltrada.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No hay equipos o repuestos disponibles en el catálogo.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(listaFiltrada) { item ->
                            val nombreMostrar = item.nombreRepuesto.ifBlank { item.nombre }
                            val stockDisp = item.stockDisponible

                            TacticalCard(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = 2.dp
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    GaleriaFotos(fotosUrlsString = item.fotosUrls)

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = nombreMostrar,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        StatusBadge(
                                            text = if (stockDisp > 0) "Disponible" else "Agotado",
                                            statusColor = if (stockDisp > 0) EmeraldSemantic else RedSemantic
                                        )
                                    }

                                    Text(
                                        "Categoría: ${item.categoria.ifBlank { item.tipo }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    if (item.descripcion.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = item.descripcion,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Precio Venta: $${String.format(Locale.getDefault(), "%,.0f", item.precioUnitario)}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                            if (item.precioArriendo > 0) {
                                                Text(
                                                    text = "Precio Arriendo: $${String.format(Locale.getDefault(), "%,.0f", item.precioArriendo)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TechCyanAccent,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        StatusBadge(
                                            text = "Stock: $stockDisp un.",
                                            statusColor = if (stockDisp > 0) EmeraldSemantic else RedSemantic,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    TacticalPrimaryButton(
                                        text = "Solicitar Cotización",
                                        onClick = onSolicitarCotizacionClick,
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
