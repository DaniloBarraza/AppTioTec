package com.example.apptiotec.ui.login

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.apptiotec.data.AppDatabase
import com.example.apptiotec.data.Usuario
import com.example.apptiotec.validacion.Validador
import kotlinx.coroutines.launch

// El ViewModel guarda el ESTADO de la pantalla y la lógica.
// Sobrevive a rotaciones de pantalla; la pantalla (Composable) solo "dibuja" este estado.
class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioDao = AppDatabase.getInstance(application).usuarioDao()

    // mutableStateOf = estado observable: cuando cambia, Compose redibuja solo lo necesario.
    // "private set" = la pantalla puede leerlo, pero solo el ViewModel lo modifica.
    var username by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var cargando by mutableStateOf(false)
        private set

    // Error general (credenciales incorrectas), distinto de los errores de cada campo.
    var error by mutableStateOf<String?>(null)
        private set

    // Un campo muestra su error solo después de que el usuario lo tocó (o tras intentar ingresar).
    private var usernameTocado by mutableStateOf(false)
    private var passwordTocada by mutableStateOf(false)

    // Errores calculados a partir del estado, con las reglas de Validador.
    val errorUsername: String? get() = if (usernameTocado) Validador.usuario(username) else null
    val errorPassword: String? get() = if (passwordTocada) Validador.claveLogin(password) else null

    // Eventos: la pantalla avisa "el usuario escribió algo" y el ViewModel actualiza el estado.
    fun onUsernameChange(valor: String) {
        username = valor
        usernameTocado = true
        error = null
    }

    fun onPasswordChange(valor: String) {
        password = valor
        passwordTocada = true
        error = null
    }

    // onExito recibe el Usuario si el login es correcto; onFallo avisa de cualquier error
    // (campos inválidos o credenciales incorrectas) para que la pantalla vibre.
    fun login(onExito: (Usuario) -> Unit, onFallo: () -> Unit) {
        usernameTocado = true
        passwordTocada = true
        if (Validador.usuario(username) != null || Validador.claveLogin(password) != null) {
            onFallo()
            return
        }
        // viewModelScope.launch = corrutina: consulta la BD sin bloquear la pantalla.
        viewModelScope.launch {
            cargando = true
            val usuario = usuarioDao.login(username.trim(), password)
            cargando = false
            if (usuario != null) {
                onExito(usuario)
            } else {
                error = "Usuario o contraseña incorrectos"
                onFallo()
            }
        }
    }
}
