package com.example.apptiotec.ui.modulo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apptiotec.red.PreguntaDto
import com.example.apptiotec.red.PreguntaRepository
import com.example.apptiotec.red.ResultadoDto
import com.example.apptiotec.red.SinPregunta
import kotlinx.coroutines.launch

// Todo lo que la pantalla necesita saber para dibujar la pregunta.
data class EstadoPregunta(
    val cargando: Boolean = false,
    val enviando: Boolean = false,
    val pregunta: PreguntaDto? = null,
    val seleccion: Int? = null,
    val resultado: ResultadoDto? = null,
    val error: String? = null,
    val sinPregunta: Boolean = false
)

class PreguntaViewModel(
    private val repositorio: PreguntaRepository = PreguntaRepository()
) : ViewModel() {

    var estado by mutableStateOf(EstadoPregunta())
        private set

    // Pide la pregunta a la API. También sirve para "Reintentar".
    fun cargar(moduloId: String) {
        if (estado.cargando || estado.pregunta != null) return
        estado = EstadoPregunta(cargando = true)
        viewModelScope.launch {
            repositorio.obtener(moduloId)
                .onSuccess { estado = EstadoPregunta(pregunta = it) }
                .onFailure {
                    estado = if (it is SinPregunta) EstadoPregunta(sinPregunta = true)
                    else EstadoPregunta(error = it.message)
                }
        }
    }

    // Envía la alternativa elegida. alResponder solo se llama si el servidor la guardó.
    fun responder(usuario: String, alternativa: Int, alResponder: (Boolean) -> Unit) {
        val pregunta = estado.pregunta ?: return
        if (estado.enviando || estado.resultado?.correcta == true) return
        estado = estado.copy(enviando = true, seleccion = alternativa, resultado = null, error = null)
        viewModelScope.launch {
            repositorio.responder(usuario, pregunta.id, alternativa)
                .onSuccess {
                    estado = estado.copy(enviando = false, resultado = it)
                    alResponder(it.correcta)
                }
                .onFailure { estado = estado.copy(enviando = false, error = it.message) }
        }
    }
}
