package com.example.apptiotec.ui.recuperar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apptiotec.data.ResultadoPregunta
import com.example.apptiotec.data.ResultadoRecuperacion
import com.example.apptiotec.data.UsuarioRepository
import com.example.apptiotec.validacion.Validador
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Estado y lógica de "Recuperar contraseña". Tiene dos etapas:
//   1. el usuario escribe su nombre de usuario (pregunta == null)
//   2. se le muestra su pregunta de seguridad; responde y elige una contraseña nueva
class RecuperarViewModel(private val repositorio: UsuarioRepository) : ViewModel() {

    var username by mutableStateOf("")
        private set

    // Pregunta de seguridad del usuario. null = todavía estamos en la etapa 1.
    var pregunta by mutableStateOf<String?>(null)
        private set

    var respuesta by mutableStateOf("")
        private set
    var clave by mutableStateOf("")
        private set
    var confirmacion by mutableStateOf("")
        private set

    var cargando by mutableStateOf(false)
        private set

    // Error general (usuario inexistente, respuesta incorrecta...), distinto de los errores de cada campo.
    var error by mutableStateOf<String?>(null)
        private set

    private var usernameTocado by mutableStateOf(false)
    private var respuestaTocada by mutableStateOf(false)
    private var claveTocada by mutableStateOf(false)
    private var confirmacionTocada by mutableStateOf(false)

    val errorUsername: String? get() = if (usernameTocado) Validador.usuario(username) else null
    val errorRespuesta: String? get() = if (respuestaTocada) Validador.respuestaSeguridad(respuesta) else null
    val errorClave: String? get() = if (claveTocada) Validador.clave(clave) else null
    val errorConfirmacion: String?
        get() = if (confirmacionTocada) Validador.confirmacion(clave, confirmacion) else null

    val fortaleza: Int get() = Validador.fortaleza(clave)

    fun onUsername(valor: String) { username = valor; usernameTocado = true; error = null }
    fun onRespuesta(valor: String) { respuesta = valor; respuestaTocada = true; error = null }
    fun onClave(valor: String) { clave = valor; claveTocada = true }
    fun onConfirmacion(valor: String) { confirmacion = valor; confirmacionTocada = true }

    // Vuelve a la etapa 1 para probar con otro usuario.
    fun cambiarUsuario() {
        pregunta = null
        respuesta = ""
        clave = ""
        confirmacion = ""
        respuestaTocada = false
        claveTocada = false
        confirmacionTocada = false
        error = null
    }

    // Etapa 1: busca al usuario y muestra su pregunta de seguridad.
    fun buscarUsuario(onFallo: () -> Unit) {
        if (cargando) return
        usernameTocado = true
        if (Validador.usuario(username) != null) {
            onFallo()
            return
        }
        viewModelScope.launch {
            cargando = true
            error = null
            val resultado = try {
                repositorio.preguntaDeSeguridad(username)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            cargando = false
            when (resultado) {
                is ResultadoPregunta.Encontrada -> pregunta = resultado.pregunta
                ResultadoPregunta.UsuarioInexistente -> {
                    error = "No existe un usuario con ese nombre"
                    onFallo()
                }
                ResultadoPregunta.SinPregunta -> {
                    error = "Ese usuario no tiene pregunta de seguridad, no se puede recuperar la contraseña"
                    onFallo()
                }
                null -> {
                    error = "No se pudo consultar el usuario. Inténtalo de nuevo."
                    onFallo()
                }
            }
        }
    }

    // Etapa 2: comprueba la respuesta y guarda la contraseña nueva.
    fun cambiarClave(onExito: () -> Unit, onFallo: () -> Unit) {
        if (cargando) return
        respuestaTocada = true
        claveTocada = true
        confirmacionTocada = true
        if (Validador.respuestaSeguridad(respuesta) != null ||
            Validador.clave(clave) != null ||
            Validador.confirmacion(clave, confirmacion) != null
        ) {
            onFallo()
            return
        }
        viewModelScope.launch {
            cargando = true
            error = null
            val resultado = try {
                repositorio.recuperarClave(username, respuesta, clave)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            cargando = false
            when (resultado) {
                ResultadoRecuperacion.Exito -> onExito()
                ResultadoRecuperacion.RespuestaIncorrecta -> {
                    error = "La respuesta de seguridad no coincide"
                    onFallo()
                }
                ResultadoRecuperacion.UsuarioInexistente -> {
                    error = "No existe un usuario con ese nombre"
                    onFallo()
                }
                null -> {
                    error = "No se pudo cambiar la contraseña. Inténtalo de nuevo."
                    onFallo()
                }
            }
        }
    }
}
