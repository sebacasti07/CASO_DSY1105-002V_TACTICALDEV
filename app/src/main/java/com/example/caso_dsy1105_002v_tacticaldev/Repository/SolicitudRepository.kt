@file:Suppress("PackageName", "PackageDirectoryMismatch")
package com.example.caso_dsy1105_002v_tacticaldev.Repository

import com.example.caso_dsy1105_002v_tacticaldev.Database.SolicitudDao
import com.example.caso_dsy1105_002v_tacticaldev.Model.Solicitud
import com.example.caso_dsy1105_002v_tacticaldev.Network.RetrofitClient
import com.example.caso_dsy1105_002v_tacticaldev.Network.TacticalApiService
import kotlinx.coroutines.flow.Flow

class SolicitudRepository(
    val solicitudDao: SolicitudDao,
    private val apiService: TacticalApiService = RetrofitClient.springBootService
) {
    val todasLasSolicitudes: Flow<List<Solicitud>> = solicitudDao.obtenerTodasLasSolicitudes()

    fun obtenerSolicitudesPorCliente(clienteId: String): Flow<List<Solicitud>> {
        return solicitudDao.obtenerSolicitudesPorCliente(clienteId)
    }

    fun obtenerSolicitudesPorTipo(tipo: String): Flow<List<Solicitud>> {
        return solicitudDao.obtenerSolicitudesPorTipo(tipo)
    }

    suspend fun insertarSolicitud(solicitud: Solicitud) {
        try {
            solicitudDao.insertarSolicitud(solicitud)
        } catch (e: Exception) {
            e.printStackTrace()
            solicitudDao.insertarSolicitud(solicitud)
        }
    }

    suspend fun actualizarSolicitud(solicitud: Solicitud) {
        try {
            solicitudDao.actualizarSolicitud(solicitud)
        } catch (e: Exception) {
            e.printStackTrace()
            solicitudDao.actualizarSolicitud(solicitud)
        }
    }

    suspend fun eliminarSolicitud(solicitud: Solicitud) {
        try {
            solicitudDao.eliminarSolicitud(solicitud)
        } catch (e: Exception) {
            e.printStackTrace()
            solicitudDao.eliminarSolicitud(solicitud)
        }
    }
}
