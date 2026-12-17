package com.example.apptiotec.ui.registro

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apptiotec.data.PreguntasSeguridad
import com.example.apptiotec.data.ResultadoRegistro
import com.example.apptiotec.data.UsuarioRepository
import com.example.apptiotec.validacion.Validador
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Estado y lógica de la pantalla "Crear cuenta". La pantalla solo dibuja estos valores;
// las reglas están en Validador y el guardado lo hace el repositorio.
class RegistroViewModel(private val repositorio: UsuarioRepository) : ViewModel() {

    var username by mutableStateOf("")
        private set
    var nombre by mutableStateOf("")
        private set
    var clave by mutableStateOf("")
        private set
    var confirmacion by mutableStateOf("")
        private set
    var pregunta by mutableStateOf(PreguntasSeguridad.opciones.first())
        private set
    var respuesta by mutableStateOf("")
        private set

    var cargando by mutableStateOf(false)
        private set

    // Error general (por ejemplo, el usuario ya existe), distinto de los errores de cada campo.
    var error by mutableStateOf<String?>(null)
        private set

    // Un campo muestra su error solo después de que el usuario lo tocó (o tras intentar registrarse).
    private var usernameTocado by mutableStateOf(false)
    private var nombreTocado by mutableStateOf(false)
    private var claveTocada by mutableStateOf(false)
    private var confirmacionTocada by mutableStateOf(false)
    private var respuestaTocada by mutableStateOf(false)

    // Los errores se CALCULAN a partir del estado: siempre están al día con lo escrito.
    val errorUsername: String? get() = if (usernameTocado) Validador.usuarioNuevo(username) else null
    val errorNombre: String? get() = if (nombreTocado) Validador.nombre(nombre) else null
    val errorClave: String? get() = if (claveTocada) Validador.clave(clave) else null
    val errorConfirmacion: String?
        get() = if (confirmacionTocada) Validador.confirmacion(clave, confirmacion) else null
    val errorRespuesta: String? get() = if (respuestaTocada) Validador.respuestaSeguridad(respuesta) else null

    val fortaleza: Int get() = Validador.fortaleza(clave)

    fun onUsername(valor: String) { username = valor; usernameTocado = true; error = null }
    fun onNombre(valor: String) { nombre = valor; nombreTocado = true }
    fun onClave(valor: String) { clave = valor; claveTocada = true }
    fun onConfirmacion(valor: String) { confirmacion = valor; confirmacionTocada = true }
    fun onPregunta(valor: String) { pregunta = valor }
    fun onRespuesta(valor: String) { respuesta = valor; respuestaTocada = true }

    private fun todoValido(): Boolean =
        Validador.usuarioNuevo(username) == null &&
            Validador.nombre(nombre) == null &&
            Validador.clave(clave) == null &&
            Validador.confirmacion(clave, confirmacion) == null &&
            Validador.respuestaSeguridad(respuesta) == null

    // onExito se llama cuando la cuenta quedó guardada; onFallo ante cualquier error
    // (campos inválidos, usuario repetido o fallo al guardar) para que la pantalla vibre.
    fun registrar(onExito: () -> Unit, onFallo: () -> Unit) {
        if (cargando) return
        usernameTocado = true
        nombreTocado = true
        claveTocada = true
        confirmacionTocada = true
        respuestaTocada = true
        if (!todoValido()) {
            onFallo()
            return
        }
        viewModelScope.launch {
            cargando = true
            error = null
            val resultado = try {
                repositorio.registrar(username, clave, nombre, pregunta, respuesta)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            cargando = false
            when (resultado) {
                ResultadoRegistro.Exito -> onExito()
                ResultadoRegistro.UsuarioExistente -> {
                    error = "Ese nombre de usuario ya está en uso"
                    onFallo()
                }
                null -> {
                    error = "No se pudo crear la cuenta. Inténtalo de nuevo."
                    onFallo()
                }
            }
        }
    }
}
