@file:Suppress("PackageName", "PackageDirectoryMismatch")
package com.example.caso_dsy1105_002v_tacticaldev.Util

import android.content.Context
import android.widget.Toast
import com.example.caso_dsy1105_002v_tacticaldev.Database.AppDatabase
import com.example.caso_dsy1105_002v_tacticaldev.Model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DemoDataSeeder {
    suspend fun poblar(context: Context) {
        withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                val userDao = db.usuarioDao()
                val miniDao = db.minimarketDao()
                val repDao = db.repuestoDao()
                val solDao = db.solicitudDao()
                val ventaDao = db.ventaDao()

                // 1. Users (Upsert / Replace with valid password "Tactical@2026")
                val passDemo = SecurityUtils.hashPassword("Tactical@2026")
                val admin = Usuario("USR-ADMIN-001", "11111111-1", "Carlos", "Admin", "Mendoza", "admin@tacticaldev.cl", "911112222", passDemo, Rol.ADMINISTRADOR)
                val tecnico = Usuario("USR-TEC-001", "22222222-2", "Pedro", "Tec", "Pérez", "tecnico@tacticaldev.cl", "922223333", passDemo, Rol.TECNICO)
                val vendedor = Usuario("USR-VEN-001", "33333333-3", "Ana", "Ven", "Silva", "vendedor@tacticaldev.cl", "933334444", passDemo, Rol.VENDEDOR)
                val cliente = Usuario("USR-CLI-001", "44444444-4", "Juan", "Cli", "Soto", "cliente@tacticaldev.cl", "944445555", passDemo, Rol.CLIENTE)

                listOf(admin, tecnico, vendedor, cliente).forEach { u ->
                    userDao.insertarUsuario(u)
                }

                // 2. Minimarket for client
                val mini = Minimarket("MIN-001", "44444444-4", "12345678-9", "Minimarket Don Pepe", "Av. Principal 123, Santiago", "944445555")
                miniDao.insertarMinimarket(mini)

                // 3. Inventory (InventarioRepuesto)
                val inventarios = listOf(
                    InventarioRepuesto("INV-001", "REP-001", "Compresor Hermético 1/2 HP", "Compresor Hermético 1/2 HP", "Repuesto", "Repuesto", "", "Compresores", 15, 15, 85000.0, 0.0, "Santiago", "Compresor R134a", ""),
                    InventarioRepuesto("INV-002", "REP-002", "Termostato Digital STC-1000", "Termostato Digital STC-1000", "Repuesto", "Repuesto", "", "Controles", 30, 30, 25000.0, 0.0, "Santiago", "Termostato 220V", ""),
                    InventarioRepuesto("INV-003", "REP-003", "Válvula de Expansión Danfoss", "Válvula de Expansión Danfoss", "Repuesto", "Repuesto", "", "Válvulas", 20, 20, 45000.0, 0.0, "Santiago", "Válvula termostática", ""),
                    InventarioRepuesto("INV-004", "EQ-001", "Vitrina Refrigerada Vertical 400L", "Vitrina Refrigerada Vertical 400L", "Equipo", "Equipo", "Visicooler", "Vitrina", 8, 8, 650000.0, 45000.0, "Santiago", "Temperatura 0° a 8°C", ""),
                    InventarioRepuesto("INV-005", "EQ-002", "Cámara Modular de Frío 3x3", "Cámara Modular de Frío 3x3", "Equipo", "Equipo", "Cámara Fría", "Cámara", 3, 3, 2400000.0, 180000.0, "Santiago", "Panel de poliuretano", ""),
                    InventarioRepuesto("INV-006", "EQ-003", "Condensadora Industrial 2HP", "Condensadora Industrial 2HP", "Equipo", "Equipo", "Otro", "Condensadora", 5, 5, 980000.0, 75000.0, "Santiago", "Unidad condensadora exterior", "")
                )
                inventarios.forEach { inv ->
                    repDao.insertarInventario(inv)
                }

                // 4. Solicitudes
                val solicitudes = listOf(
                    Solicitud("SOL-001", "MIN-001", "Minimarket Don Pepe", "PRESENCIAL", "Revisión de temperatura en vitrina principal", "2025-05-10", "PENDIENTE", "09:00 - 12:00", "Av. Américo Vespucio 1450, Quilicura", "", "INV-004", "Vitrina Refrigerada Vertical 400L"),
                    Solicitud("SOL-002", "MIN-001", "Minimarket Don Pepe", "PRESENCIAL", "Mantención preventiva compresor", "2025-05-12", "EN_PROCESO", "12:00 - 15:00", "Av. Vicuña Mackenna 4300, Macul", "", "INV-001", "Compresor Hermético 1/2 HP"),
                    Solicitud("SOL-003", "MIN-001", "Minimarket Don Pepe", "REMOTA", "Configuración de parámetros termostato", "2025-05-08", "PENDIENTE", "09:00 - 11:00", "", ""),
                    Solicitud("SOL-004", "MIN-001", "Minimarket Don Pepe", "REMOTA", "Diagnóstico error sensor de frío", "2025-05-09", "EN_PROCESO", "15:00 - 18:00", "", "")
                )
                solicitudes.forEach { s ->
                    solDao.insertarSolicitud(s)
                }

                // 5. Cotizaciones y Ventas/Arriendos
                val ventas = listOf(
                    Venta("COT-001", "USR-VEN-001", "Ana Silva", "Minimarket Don Pepe", "MIN-001", "EQ-001", "Vitrina Refrigerada Vertical 400L", "Cotización", 1, 650000.0, 650000.0, 650000.0, "2025-05-01", "Pendiente", "", "Cotización equipo nuevo", "", ""),
                    Venta("COT-002", "USR-VEN-001", "Ana Silva", "Minimarket Don Pepe", "MIN-001", "REP-002", "Termostato Digital STC-1000", "Cotización", 2, 25000.0, 50000.0, 50000.0, "2025-05-02", "Cotizada", "", "Cotización repuestos", "", ""),
                    Venta("VEN-001", "USR-VEN-001", "Ana Silva", "Minimarket Don Pepe", "MIN-001", "REP-001", "Compresor Hermético 1/2 HP", "Venta Directa", 2, 85000.0, 170000.0, 170000.0, "2025-05-03", "CERRADA", "", "Venta directa", "", "", "USR-CLI-001", "cliente@tacticaldev.cl"),
                    Venta("VEN-002", "USR-VEN-001", "Ana Silva", "Minimarket Don Pepe", "MIN-001", "REP-002", "Termostato Digital STC-1000", "Arriendo", 1, 25000.0, 25000.0, 25000.0, "2025-05-04", "CERRADA", "", "Arriendo mensual", "", "", "USR-CLI-001", "cliente@tacticaldev.cl")
                )
                ventas.forEach { v ->
                    ventaDao.insertarVenta(v)
                }

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Datos de prueba cargados correctamente (Contraseña: Tactical@2026)", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Error al cargar datos demo: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
