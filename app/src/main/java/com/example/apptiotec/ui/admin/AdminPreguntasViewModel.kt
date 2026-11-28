package com.example.apptiotec.ui.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apptiotec.red.PreguntaAdminDto
import com.example.apptiotec.red.PreguntaDatos
import com.example.apptiotec.red.PreguntaRepository
import kotlinx.coroutines.launch

data class EstadoAdmin(
    val ocupado: Boolean = false,
    // null = todavía no se ha podido cargar la lista
    val preguntas: List<PreguntaAdminDto>? = null,
    val error: String? = null
)

class AdminPreguntasViewModel(
    private val repositorio: PreguntaRepository = PreguntaRepository()
) : ViewModel() {

    var estado by mutableStateOf(EstadoAdmin())
        private set

    fun cargar() = ejecutar { }

    fun guardar(id: String?, datos: PreguntaDatos, alTerminar: () -> Unit) =
        ejecutar(alTerminar) { repositorio.guardar(id, datos).getOrThrow() }

    fun eliminar(id: String) = ejecutar { repositorio.eliminar(id).getOrThrow() }

    // Hace el cambio y vuelve a pedir la lista, para mostrar lo que quedó en el servidor.
    private fun ejecutar(alTerminar: () -> Unit = {}, cambio: suspend () -> Unit) {
        if (estado.ocupado) return
        estado = estado.copy(ocupado = true, error = null)
        viewModelScope.launch {
            val resultado = runCatching { cambio() }
            if (resultado.isFailure) {
                estado = estado.copy(ocupado = false, error = resultado.exceptionOrNull()?.message)
                return@launch
            }
            alTerminar()
            repositorio.listar()
                .onSuccess { estado = EstadoAdmin(preguntas = it) }
                .onFailure { estado = estado.copy(ocupado = false, error = it.message) }
        }
    }
}
