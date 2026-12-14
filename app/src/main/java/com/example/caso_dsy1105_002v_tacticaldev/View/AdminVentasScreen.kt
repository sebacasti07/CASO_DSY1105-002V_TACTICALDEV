package com.example.caso_dsy1105_002v_tacticaldev.View

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caso_dsy1105_002v_tacticaldev.Model.Venta
import com.example.caso_dsy1105_002v_tacticaldev.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminVentasScreen(
    listaVentas: List<Venta>,
    onVolver: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var filtroBusqueda by remember { mutableStateOf("") }
    var resumenExpandido by remember { mutableStateOf(false) }

    val titulosTabs = listOf("Ventas y Arriendos", "Cotizaciones")
    val pagerState = rememberPagerState { titulosTabs.size }

    val ventasYArriendos = remember(listaVentas) {
        listaVentas.filter { it.tipoOperacion != "Cotización" && !it.estado.contains("Cotización", ignoreCase = true) }
    }

    val cotizaciones = remember(listaVentas) {
        listaVentas.filter { it.tipoOperacion == "Cotización" || it.estado.contains("Cotización", ignoreCase = true) }
    }

    val totalRecaudado = remember(ventasYArriendos) {
        ventasYArriendos.sumOf { if (it.montoTotal > 0) it.montoTotal else it.total }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TacticalTopBar(
                    title = "Gestión Comercial Administrador",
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
                    titulosTabs.forEachIndexed { index, titulo ->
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
                    val listaMostrarPage = if (page == 0) ventasYArriendos else cotizaciones
                    val listaFiltradaPage = remember(filtroBusqueda, listaMostrarPage) {
                        if (filtroBusqueda.isBlank()) listaMostrarPage
                        else listaMostrarPage.filter {
                            it.vendedorNombre.contains(filtroBusqueda, ignoreCase = true) ||
                                    it.productoNombre.contains(filtroBusqueda, ignoreCase = true) ||
                                    it.clienteNombre.contains(filtroBusqueda, ignoreCase = true) ||
                                    it.tipoOperacion.contains(filtroBusqueda, ignoreCase = true)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (page == 0) {
                        TacticalCard(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { resumenExpandido = !resumenExpandido },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Resumen Ventas y Arriendos Efectuados",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                        fontSize = 14.sp
                                    )
                                    Icon(
                                        imageVector = if (resumenExpandido) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = if (resumenExpandido) "Ocultar resumen" else "Mostrar resumen",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }

                                AnimatedVisibility(
                                    visible = resumenExpandido,
                                    enter = fadeIn() + expandVertically(),
                                    exit = fadeOut() + shrinkVertically()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(top = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            "Total Registros CERRADOS: ${ventasYArriendos.size}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "Monto Total Recaudado: $${String.format(Locale.getDefault(), "%,.0f", totalRecaudado)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    TacticalTextField(
                        value = filtroBusqueda,
                        onValueChange = { filtroBusqueda = it },
                        label = "Buscar por vendedor o cliente...",
                        trailingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    if (listaFiltradaPage.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(if (page == 0) "No hay registros de ventas ni arriendos." else "No hay cotizaciones registradas.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(listaFiltradaPage) { venta ->
                                TacticalCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    elevation = 2.dp
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "ID: ${venta.ventaId}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            StatusBadge(text = venta.tipoOperacion, statusColor = TechCyanAccent)
                                        }

                                        Text("Vendedor: ${if (venta.vendedorNombre.isNotBlank()) venta.vendedorNombre else "Cliente Directo / Web"}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        Text("Producto / Equipo: ${if (venta.productoNombre.isNotBlank()) venta.productoNombre else "Equipo de Refrigeración"}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Cliente / Local: ${venta.clienteNombre}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Cantidad: ${venta.cantidad} | Precio Unitario: $${String.format(Locale.getDefault(), "%,.0f", venta.precioUnitario)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Monto Total: $${String.format(Locale.getDefault(), "%,.0f", if (venta.montoTotal > 0) venta.montoTotal else venta.total)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text("Fecha: ${venta.fecha} | Estado: ${venta.estado}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                        if (venta.descripcion.isNotBlank()) {
                                            Text("Descripción: ${venta.descripcion}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }

                                        GaleriaFotos(fotosUrlsString = venta.fotosUrls)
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
