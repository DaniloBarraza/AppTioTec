package com.example.apptiotec.ui.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apptiotec.data.Usuario
import com.example.apptiotec.nativo.Vibrador

// Un @Composable es una función que DESCRIBE cómo se ve la pantalla según el estado.
@Composable
fun LoginScreen(
    onLoginExitoso: (Usuario) -> Unit,
    onCrearCuenta: () -> Unit,
    onRecuperarClave: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel() // Compose crea/recupera el ViewModel
) {
    val contexto = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding() // evita quedar bajo la barra de estado
            .verticalScroll(rememberScrollState()) // en pantallas chicas se puede desplazar
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("TíoTec Preventivo", style = MaterialTheme.typography.headlineLarge)
        Text("Curso de seguridad digital", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(32.dp))

        // El campo muestra viewModel.username y avisa cada cambio con onValueChange.
        // Íconos: persona a la izquierda; a la derecha ⚠ si hay error o ✔ si es válido.
        OutlinedTextField(
            value = viewModel.username,
            onValueChange = viewModel::onUsernameChange,
            label = { Text("Usuario") },
            singleLine = true,
            isError = viewModel.errorUsername != null,
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            trailingIcon = {
                EstadoCampo(error = viewModel.errorUsername, tieneTexto = viewModel.username.isNotEmpty())
            },
            supportingText = { viewModel.errorUsername?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = viewModel.password,
            onValueChange = viewModel::onPasswordChange,
            label = { Text("Contraseña") },
            singleLine = true,
            isError = viewModel.errorPassword != null,
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            trailingIcon = {
                EstadoCampo(error = viewModel.errorPassword, tieneTexto = viewModel.password.isNotEmpty())
            },
            supportingText = { viewModel.errorPassword?.let { Text(it) } },
            visualTransformation = PasswordVisualTransformation(), // oculta con puntos
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        // Error general (credenciales incorrectas), con animación de aparición.
        AnimatedVisibility(visible = viewModel.error != null) {
            Text(
                viewModel.error ?: "",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                viewModel.login(
                    onExito = onLoginExitoso,
                    onFallo = { Vibrador.vibrar(contexto) } // vibra ante cualquier error
                )
            },
            enabled = !viewModel.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (viewModel.cargando) CircularProgressIndicator(Modifier.height(20.dp)) else Text("Ingresar")
        }

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onRecuperarClave) { Text("¿Olvidaste tu contraseña?") }
        TextButton(onClick = onCrearCuenta) { Text("¿No tienes cuenta? Crear cuenta") }
    }
}

// Ícono de estado del campo: ⚠ rojo si hay error, ✔ verde si tiene texto válido.
@Composable
private fun EstadoCampo(error: String?, tieneTexto: Boolean) {
    when {
        error != null -> Icon(
            Icons.Default.Warning,
            contentDescription = "Error",
            tint = MaterialTheme.colorScheme.error
        )
        tieneTexto -> Icon(
            Icons.Default.CheckCircle,
            contentDescription = "Válido",
            tint = Color(0xFF2E7D32)
        )
    }
}
