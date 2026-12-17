package com.example.apptiotec.ui.registro

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.apptiotec.data.PreguntasSeguridad
import com.example.apptiotec.nativo.Vibrador
import com.example.apptiotec.ui.componentes.BarraFortaleza
import com.example.apptiotec.ui.componentes.CampoValidado
import com.example.apptiotec.ui.rememberUsuarioRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    onCuentaCreada: () -> Unit,
    onVolver: () -> Unit
) {
    val contexto = LocalContext.current
    val repositorio = rememberUsuarioRepository()
    val vm: RegistroViewModel = viewModel(
        factory = viewModelFactory { initializer { RegistroViewModel(repositorio) } }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear cuenta") },
                navigationIcon = { TextButton(onClick = onVolver) { Text("← Volver") } }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text("Tu cuenta será de estudiante.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))

            CampoValidado(
                valor = vm.username,
                onCambio = vm::onUsername,
                etiqueta = "Usuario",
                icono = Icons.Default.Person,
                error = vm.errorUsername,
                teclado = KeyboardType.Text
            )
            Spacer(Modifier.height(8.dp))
            CampoValidado(
                valor = vm.nombre,
                onCambio = vm::onNombre,
                etiqueta = "Nombre",
                icono = Icons.Default.Person,
                error = vm.errorNombre,
                teclado = KeyboardType.Text
            )
            Spacer(Modifier.height(8.dp))
            CampoValidado(
                valor = vm.clave,
                onCambio = vm::onClave,
                etiqueta = "Contraseña",
                icono = Icons.Default.Lock,
                error = vm.errorClave,
                teclado = KeyboardType.Password,
                oculto = true
            )
            BarraFortaleza(vm.fortaleza, visible = vm.clave.isNotEmpty())
            Spacer(Modifier.height(8.dp))
            CampoValidado(
                valor = vm.confirmacion,
                onCambio = vm::onConfirmacion,
                etiqueta = "Repite la contraseña",
                icono = Icons.Default.Lock,
                error = vm.errorConfirmacion,
                teclado = KeyboardType.Password,
                oculto = true
            )

            Spacer(Modifier.height(16.dp))
            Text("Pregunta de seguridad", style = MaterialTheme.typography.titleSmall)
            Text(
                "Te servirá para recuperar tu contraseña si la olvidas.",
                style = MaterialTheme.typography.bodySmall
            )
            PreguntasSeguridad.opciones.forEach { opcion ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = vm.pregunta == opcion,
                            role = Role.RadioButton,
                            onClick = { vm.onPregunta(opcion) }
                        )
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = vm.pregunta == opcion, onClick = null)
                    Text(opcion, Modifier.padding(start = 12.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            CampoValidado(
                valor = vm.respuesta,
                onCambio = vm::onRespuesta,
                etiqueta = "Tu respuesta",
                icono = Icons.Default.Warning,
                error = vm.errorRespuesta,
                teclado = KeyboardType.Text
            )

            // Error general (usuario repetido, fallo al guardar), con animación de aparición.
            AnimatedVisibility(visible = vm.error != null) {
                Text(
                    vm.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    vm.registrar(
                        onExito = {
                            Toast.makeText(contexto, "Cuenta creada. Ya puedes iniciar sesión.", Toast.LENGTH_LONG).show()
                            onCuentaCreada()
                        },
                        onFallo = { Vibrador.vibrar(contexto) } // vibra ante cualquier error
                    )
                },
                enabled = !vm.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (vm.cargando) CircularProgressIndicator(Modifier.height(20.dp)) else Text("Crear cuenta")
            }
        }
    }
}
