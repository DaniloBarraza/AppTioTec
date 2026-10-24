package com.example.apptiotec.ui.modulo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.apptiotec.validacion.Validador

// Estado y lógica del formulario "configura tu cuenta segura".
// La pantalla solo muestra estos valores; todas las reglas están en Validador.
class FormularioCuentaViewModel : ViewModel() {

    var correo by mutableStateOf("")
        private set
    var clave by mutableStateOf("")
        private set
    var confirmacion by mutableStateOf("")
        private set
    var telefono by mutableStateOf("")
        private set

    // Un campo muestra su error solo después de que el usuario lo tocó (o tras intentar enviar).
    private var correoTocado by mutableStateOf(false)
    private var claveTocada by mutableStateOf(false)
    private var confirmacionTocada by mutableStateOf(false)
    private var telefonoTocado by mutableStateOf(false)

    // Los errores se CALCULAN a partir del estado: siempre están al día con lo escrito.
    val errorCorreo: String? get() = if (correoTocado) Validador.correo(correo) else null
    val errorClave: String? get() = if (claveTocada) Validador.clave(clave) else null
    val errorConfirmacion: String?
        get() = if (confirmacionTocada) Validador.confirmacion(clave, confirmacion) else null
    val errorTelefono: String? get() = if (telefonoTocado) Validador.telefono(telefono) else null

    val fortaleza: Int get() = Validador.fortaleza(clave)

    fun onCorreo(valor: String) { correo = valor; correoTocado = true }
    fun onClave(valor: String) { clave = valor; claveTocada = true }
    fun onConfirmacion(valor: String) { confirmacion = valor; confirmacionTocada = true }
    fun onTelefono(valor: String) { telefono = valor; telefonoTocado = true }

    // Devuelve true si todo es válido. Si no, deja visibles los errores de todos los campos.
    fun enviar(): Boolean {
        correoTocado = true
        claveTocada = true
        confirmacionTocada = true
        telefonoTocado = true
        return Validador.correo(correo) == null &&
            Validador.clave(clave) == null &&
            Validador.confirmacion(clave, confirmacion) == null &&
            Validador.telefono(telefono) == null
    }
}
