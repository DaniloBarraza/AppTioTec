package com.example.apptiotec.ui.modulo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apptiotec.curso.Pagina
import com.example.apptiotec.nativo.Vibrador

// Formulario práctico del curso: el usuario configura una cuenta de PRUEBA.
// No se guarda ningún dato (el caso prohíbe datos sensibles): solo se valida el ejercicio.
@Composable
fun FormularioPage(
    pagina: Pagina.Formulario,
    yaResuelto: Boolean,
    onCompletado: () -> Unit,
    vm: FormularioCuentaViewModel = viewModel()
) {
    val contexto = LocalContext.current
    var enviado by remember { mutableStateOf(yaResuelto) }

    Text("📝 Formulario práctico", style = MaterialTheme.typography.labelLarge)
    Spacer(Modifier.height(8.dp))
    Text(pagina.titulo, style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(8.dp))
    Text(pagina.instruccion, style = MaterialTheme.typography.bodyMedium)
    Spacer(Modifier.height(16.dp))

    CampoValidado(
        valor = vm.correo,
        onCambio = vm::onCorreo,
        etiqueta = "Correo de recuperación (de prueba)",
        icono = Icons.Default.Email,
        error = vm.errorCorreo,
        teclado = KeyboardType.Email
    )
    Spacer(Modifier.height(8.dp))
    CampoValidado(
        valor = vm.clave,
        onCambio = vm::onClave,
        etiqueta = "Contraseña nueva",
        icono = Icons.Default.Lock,
        error = vm.errorClave,
        teclado = KeyboardType.Password // visible a propósito: es una cuenta de práctica
    )
    BarraFortaleza(vm.fortaleza, visible = vm.clave.isNotEmpty())
    Spacer(Modifier.height(8.dp))
    CampoValidado(
        valor = vm.confirmacion,
        onCambio = vm::onConfirmacion,
        etiqueta = "Repite la contraseña",
        icono = Icons.Default.Lock,
        error = vm.errorConfirmacion,
        teclado = KeyboardType.Password // visible a propósito: es una cuenta de práctica
    )
    Spacer(Modifier.height(8.dp))
    CampoValidado(
        valor = vm.telefono,
        onCambio = vm::onTelefono,
        etiqueta = "Teléfono de recuperación (de prueba)",
        icono = Icons.Default.Phone,
        error = vm.errorTelefono,
        teclado = KeyboardType.Phone
    )

    Spacer(Modifier.height(16.dp))
    Button(
        onClick = {
            if (vm.enviar()) {
                enviado = true
                onCompletado()
            } else {
                Vibrador.vibrar(contexto) // retroalimentación táctil ante el error
            }
        },
        enabled = !enviado,
        modifier = Modifier.fillMaxWidth()
    ) { Text(if (enviado) "Cuenta configurada ✔" else "Configurar cuenta") }

    AnimatedVisibility(visible = enviado) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            Text(
                "🎉 ¡Muy bien! Tu cuenta de prueba cumple con una autenticación reforzada. " +
                    "Desliza para continuar.",
                Modifier.padding(16.dp)
            )
        }
    }
}

// Un campo de texto con ícono a la izquierda, y a la derecha un ícono de estado:
// ⚠ rojo si hay error, ✔ si el valor es válido. El mensaje aparece bajo el campo.
@Composable
private fun CampoValidado(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    icono: ImageVector,
    error: String?,
    teclado: KeyboardType,
    oculto: Boolean = false
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        isError = error != null,
        leadingIcon = { Icon(icono, contentDescription = null) },
        trailingIcon = {
            when {
                error != null -> Icon(
                    Icons.Default.Warning,
                    contentDescription = "Error",
                    tint = MaterialTheme.colorScheme.error
                )
                valor.isNotEmpty() -> Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Válido",
                    tint = Color(0xFF2E7D32)
                )
            }
        },
        supportingText = { if (error != null) Text(error) },
        visualTransformation = if (oculto) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = Modifier.fillMaxWidth()
    )
}

// Barra animada: cambia de largo y de color según la fortaleza de la contraseña.
@Composable
private fun BarraFortaleza(nivel: Int, visible: Boolean) {
    val progreso by animateFloatAsState(nivel / 4f, label = "fortaleza")
    val color by animateColorAsState(
        when (nivel) {
            0, 1 -> Color(0xFFC62828)
            2 -> Color(0xFFEF6C00)
            3 -> Color(0xFF9E9D24)
            else -> Color(0xFF2E7D32)
        },
        label = "colorFortaleza"
    )
    val texto = listOf("Muy débil", "Débil", "Regular", "Buena", "Excelente")[nivel]

    AnimatedVisibility(visible = visible) {
        Column(Modifier.padding(top = 4.dp)) {
            LinearProgressIndicator(
                progress = { progreso },
                color = color,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )
            Text("Fortaleza: $texto", style = MaterialTheme.typography.labelSmall, color = color)
        }
    }
}
