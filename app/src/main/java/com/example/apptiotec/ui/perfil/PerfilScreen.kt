package com.example.apptiotec.ui.perfil

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.apptiotec.data.Usuario
import com.example.apptiotec.nativo.Vibrador
import com.example.apptiotec.rol.rol
import com.example.apptiotec.ui.componentes.BarraFortaleza
import com.example.apptiotec.ui.componentes.CampoValidado
import com.example.apptiotec.ui.rememberUsuarioRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    usuario: Usuario,
    onPerfilActualizado: (Usuario) -> Unit,
    onVolver: () -> Unit
) {
    val contexto = LocalContext.current
    val repositorio = rememberUsuarioRepository()
    val vm: PerfilViewModel = viewModel(
        key = "perfil_${usuario.id}",
        factory = viewModelFactory { initializer { PerfilViewModel(repositorio, usuario) } }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil") },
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
            // Datos que no se pueden editar: identifican la cuenta y definen los permisos.
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Usuario: ${vm.username}", style = MaterialTheme.typography.titleMedium)
                    Text("Rol: ${usuario.rol.nombre}", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Datos personales", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            CampoValidado(
                valor = vm.nombre,
                onCambio = vm::onNombre,
                etiqueta = "Nombre",
                icono = Icons.Default.Person,
                error = vm.errorNombre,
                teclado = KeyboardType.Text
            )

            Spacer(Modifier.height(20.dp))
            Text("Cambiar contraseña (opcional)", style = MaterialTheme.typography.titleSmall)
            Text(
                "Déjalo vacío si solo quieres cambiar tu nombre.",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(8.dp))
            CampoValidado(
                valor = vm.claveActual,
                onCambio = vm::onClaveActual,
                etiqueta = "Contraseña actual",
                icono = Icons.Default.Lock,
                error = vm.errorClaveActual,
                teclado = KeyboardType.Password,
                oculto = true
            )
            Spacer(Modifier.height(8.dp))
            CampoValidado(
                valor = vm.claveNueva,
                onCambio = vm::onClaveNueva,
                etiqueta = "Contraseña nueva",
                icono = Icons.Default.Lock,
                error = vm.errorClaveNueva,
                teclado = KeyboardType.Password,
                oculto = true
            )
            BarraFortaleza(vm.fortaleza, visible = vm.claveNueva.isNotEmpty())
            Spacer(Modifier.height(8.dp))
            CampoValidado(
                valor = vm.confirmacion,
                onCambio = vm::onConfirmacion,
                etiqueta = "Repite la contraseña nueva",
                icono = Icons.Default.Lock,
                error = vm.errorConfirmacion,
                teclado = KeyboardType.Password,
                oculto = true
            )

            // Error general, con animación de aparición.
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
                    vm.guardar(
                        onExito = { actualizado ->
                            Toast.makeText(contexto, "Perfil actualizado", Toast.LENGTH_SHORT).show()
                            onPerfilActualizado(actualizado)
                        },
                        onFallo = { Vibrador.vibrar(contexto) } // vibra ante cualquier error
                    )
                },
                enabled = !vm.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (vm.cargando) CircularProgressIndicator(Modifier.height(20.dp)) else Text("Guardar cambios")
            }
        }
    }
}
