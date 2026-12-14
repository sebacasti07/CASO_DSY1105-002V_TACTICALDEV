package com.example.caso_dsy1105_002v_tacticaldev.View

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.caso_dsy1105_002v_tacticaldev.Model.InventarioRepuesto
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TecnicoInventarioRepuestosScreen(
    listaInventario: List<InventarioRepuesto>,
    onVolver: () -> Unit
) {
    val repuestosSolamente = remember(listaInventario) {
        listaInventario.filter { item ->
            val esRepuesto = item.tipoItem.equals("Repuesto", ignoreCase = true) || item.tipoEquipo.isBlank()
            esRepuesto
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
                    title = "Inventario de Repuestos (Técnico)",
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
                if (repuestosSolamente.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay repuestos registrados en el inventario.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(repuestosSolamente) { rep ->
                            val stock = rep.stockDisponible
                            val nombreRep = rep.nombreRepuesto.ifBlank { rep.nombre }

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
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(nombreRep, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                        StatusBadge(text = "Stock: $stock un.", statusColor = if (stock < 5) RedSemantic else EmeraldSemantic)
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Categoría: ${rep.categoria.ifBlank { rep.tipo }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Ubicación Bodega: ${rep.bodegaUbicacion.ifBlank { "Bodega Central" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                    if (rep.descripcion.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("Descripción: ${rep.descripcion}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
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
