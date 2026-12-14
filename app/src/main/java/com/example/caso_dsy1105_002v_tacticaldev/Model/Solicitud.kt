@file:Suppress("PackageName", "PackageDirectoryMismatch")
package com.example.caso_dsy1105_002v_tacticaldev.Model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "solicitudes")
data class Solicitud(
    @PrimaryKey
    val id: String = "",
    val clienteId: String = "",
    val clienteNombre: String = "",
    val tipo: String = "PRESENCIAL", // "PRESENCIAL" o "REMOTA"
    val descripcion: String = "",
    val fecha: String = "",
    val estado: String = "PENDIENTE", // "PENDIENTE" por defecto
    val bloqueHorario: String = "",
    val direccion: String = "",
    val fotosUrls: String = "",
    val equipoId: String = "",
    val equipoNombre: String = ""
)
