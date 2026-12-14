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
import com.example.caso_dsy1105_002v_tacticaldev.Model.InventarioRepuesto
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendedorInventarioScreen(
    listaInventario: List<InventarioRepuesto>,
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
                    title = "Inventario Asignado por Admin",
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
                if (listaInventario.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay repuestos o equipos en el inventario.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(listaInventario) { inv ->
                            val stockDisp = inv.stockDisponible
                            val nombreMostrar = inv.nombreRepuesto.ifBlank { inv.nombre }

                            TacticalCard(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = 2.dp
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    GaleriaFotos(fotosUrlsString = inv.fotosUrls)

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(nombreMostrar, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("Categoría / Tipo: ${inv.categoria.ifBlank { inv.tipo }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                    if (inv.descripcion.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("Descripción: ${inv.descripcion}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    StatusBadge(
                                        text = "Stock Disponible: $stockDisp unidades",
                                        statusColor = if (stockDisp < 5) RedSemantic else EmeraldSemantic
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Precio Venta: $${String.format(Locale.getDefault(), "%,.0f", inv.precioUnitario)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text("Precio Arriendo: $${String.format(Locale.getDefault(), "%,.0f", inv.precioArriendo)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TechCyanAccent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
