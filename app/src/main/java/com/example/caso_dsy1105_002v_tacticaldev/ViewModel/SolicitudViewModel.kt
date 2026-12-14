@file:Suppress("PackageName", "PackageDirectoryMismatch")
package com.example.caso_dsy1105_002v_tacticaldev.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caso_dsy1105_002v_tacticaldev.Model.Solicitud
import com.example.caso_dsy1105_002v_tacticaldev.Repository.SolicitudRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SolicitudViewModel(private val repository: SolicitudRepository) : ViewModel() {
    val todasLasSolicitudes: StateFlow<List<Solicitud>> = repository.todasLasSolicitudes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insertarSolicitud(solicitud: Solicitud) {
        viewModelScope.launch {
            repository.insertarSolicitud(solicitud)
        }
    }

    fun actualizarSolicitud(solicitud: Solicitud) {
        viewModelScope.launch {
            repository.actualizarSolicitud(solicitud)
        }
    }

    fun eliminarSolicitud(solicitud: Solicitud) {
        viewModelScope.launch {
            repository.eliminarSolicitud(solicitud)
        }
    }
}
