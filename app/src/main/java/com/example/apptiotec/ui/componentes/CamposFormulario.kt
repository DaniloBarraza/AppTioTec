package com.example.apptiotec.ui.componentes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

// Componentes de formulario compartidos por el formulario del curso y las pantallas de cuenta
// (registro, recuperación de contraseña y perfil).

// Un campo de texto con ícono a la izquierda, y a la derecha un ícono de estado:
// ⚠ rojo si hay error, ✔ si el valor es válido. El mensaje aparece bajo el campo.
@Composable
fun CampoValidado(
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
        visualTransformation = if (oculto) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = Modifier.fillMaxWidth()
    )
}

// Barra animada: cambia de largo y de color según la fortaleza de la contraseña.
@Composable
fun BarraFortaleza(nivel: Int, visible: Boolean) {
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
