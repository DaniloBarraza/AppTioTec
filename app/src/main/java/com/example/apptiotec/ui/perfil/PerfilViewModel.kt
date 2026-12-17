package com.example.apptiotec.ui.perfil

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apptiotec.data.ResultadoPerfil
import com.example.apptiotec.data.Usuario
import com.example.apptiotec.data.UsuarioRepository
import com.example.apptiotec.validacion.Validador
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Estado y lógica de "Mi perfil". El usuario puede cambiar su nombre y, si quiere,
// su contraseña (para eso debe escribir la actual). Si deja las tres claves vacías,
// solo se actualiza el nombre.
class PerfilViewModel(
    private val repositorio: UsuarioRepository,
    usuario: Usuario
) : ViewModel() {

    // El nombre de usuario no se puede cambiar: identifica la cuenta.
    val username: String = usuario.username

    var nombre by mutableStateOf(usuario.nombre.ifBlank { usuario.username })
        private set
    var claveActual by mutableStateOf("")
        private set
    var claveNueva by mutableStateOf("")
        private set
    var confirmacion by mutableStateOf("")
        private set

    var cargando by mutableStateOf(false)
        private set

    // Error general (por ejemplo, la clave actual no coincide).
    var error by mutableStateOf<String?>(null)
        private set

    private var nombreTocado by mutableStateOf(false)
    private var claveActualTocada by mutableStateOf(false)
    private var claveNuevaTocada by mutableStateOf(false)
    private var confirmacionTocada by mutableStateOf(false)

    // Si el usuario escribió algo en cualquiera de las tres claves, quiere cambiar la contraseña.
    private val quiereCambiarClave: Boolean
        get() = claveActual.isNotEmpty() || claveNueva.isNotEmpty() || confirmacion.isNotEmpty()

    val errorNombre: String? get() = if (nombreTocado) Validador.nombre(nombre) else null
    val errorClaveActual: String?
        get() = if (claveActualTocada && quiereCambiarClave) Validador.claveLogin(claveActual) else null
    val errorClaveNueva: String?
        get() = if (claveNuevaTocada && quiereCambiarClave) Validador.clave(claveNueva) else null
    val errorConfirmacion: String?
        get() = if (confirmacionTocada && quiereCambiarClave) Validador.confirmacion(claveNueva, confirmacion) else null

    val fortaleza: Int get() = Validador.fortaleza(claveNueva)

    fun onNombre(valor: String) { nombre = valor; nombreTocado = true; error = null }
    fun onClaveActual(valor: String) { claveActual = valor; claveActualTocada = true; error = null }
    fun onClaveNueva(valor: String) { claveNueva = valor; claveNuevaTocada = true }
    fun onConfirmacion(valor: String) { confirmacion = valor; confirmacionTocada = true }

    private fun todoValido(): Boolean =
        Validador.nombre(nombre) == null &&
            (!quiereCambiarClave ||
                (Validador.claveLogin(claveActual) == null &&
                    Validador.clave(claveNueva) == null &&
                    Validador.confirmacion(claveNueva, confirmacion) == null))

    // onExito recibe el usuario ya actualizado para que la sesión use los datos nuevos.
    fun guardar(onExito: (Usuario) -> Unit, onFallo: () -> Unit) {
        if (cargando) return
        nombreTocado = true
        claveActualTocada = true
        claveNuevaTocada = true
        confirmacionTocada = true
        if (!todoValido()) {
            onFallo()
            return
        }
        viewModelScope.launch {
            cargando = true
            error = null
            val resultado = try {
                repositorio.actualizarPerfil(
                    username = username,
                    nombre = nombre,
                    claveActual = claveActual,
                    claveNueva = if (quiereCambiarClave) claveNueva else null
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            cargando = false
            when (resultado) {
                is ResultadoPerfil.Exito -> {
                    // Los campos de contraseña se limpian; el nombre queda como se guardó.
                    nombre = resultado.usuario.nombre
                    claveActual = ""
                    claveNueva = ""
                    confirmacion = ""
                    claveActualTocada = false
                    claveNuevaTocada = false
                    confirmacionTocada = false
                    onExito(resultado.usuario)
                }
                ResultadoPerfil.ClaveActualIncorrecta -> {
                    error = "La contraseña actual no es correcta"
                    onFallo()
                }
                ResultadoPerfil.UsuarioInexistente -> {
                    error = "No se encontró tu cuenta"
                    onFallo()
                }
                null -> {
                    error = "No se pudo guardar el perfil. Inténtalo de nuevo."
                    onFallo()
                }
            }
        }
    }
}
