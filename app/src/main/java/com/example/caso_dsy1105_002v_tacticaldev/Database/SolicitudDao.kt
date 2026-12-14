@file:Suppress("PackageName", "PackageDirectoryMismatch")
package com.example.caso_dsy1105_002v_tacticaldev.Database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.caso_dsy1105_002v_tacticaldev.Model.Solicitud
import kotlinx.coroutines.flow.Flow

@Dao
interface SolicitudDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarSolicitud(solicitud: Solicitud)

    @Update
    suspend fun actualizarSolicitud(solicitud: Solicitud)

    @Delete
    suspend fun eliminarSolicitud(solicitud: Solicitud)

    @Query("SELECT * FROM solicitudes ORDER BY id DESC")
    fun obtenerTodasLasSolicitudes(): Flow<List<Solicitud>>

    @Query("SELECT * FROM solicitudes WHERE clienteId = :clienteId ORDER BY id DESC")
    fun obtenerSolicitudesPorCliente(clienteId: String): Flow<List<Solicitud>>

    @Query("SELECT * FROM solicitudes WHERE tipo = :tipo ORDER BY id DESC")
    fun obtenerSolicitudesPorTipo(tipo: String): Flow<List<Solicitud>>
}
