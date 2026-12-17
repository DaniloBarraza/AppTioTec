package com.example.apptiotec.ui.home

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apptiotec.curso.CursoContenido
import com.example.apptiotec.curso.avance
import com.example.apptiotec.curso.completadas
import com.example.apptiotec.curso.desbloqueado
import com.example.apptiotec.nativo.Notificador
import com.example.apptiotec.rol.Rol
import com.example.apptiotec.rol.rol
import com.example.apptiotec.ui.CursoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    cursoVm: CursoViewModel,
    onAbrirModulo: (String) -> Unit,
    onResultados: () -> Unit,
    onPerfil: () -> Unit,
    onAdmin: () -> Unit,
    onCerrarSesion: () -> Unit,
    consejoVm: ConsejoViewModel = viewModel()
) {
    val usuario by cursoVm.usuario.collectAsState()
    val progreso by cursoVm.progreso.collectAsState()
    val modulos = CursoContenido.modulos
    val rol = usuario?.rol ?: Rol.Visualizador
    // Saluda por el nombre; si el usuario no tiene (cuentas antiguas), usa su nombre de usuario.
    val saludo = usuario?.let { it.nombre.ifBlank { it.username } } ?: ""

    val totalHechas = modulos.sumOf { it.completadas(progreso) }
    val avanceTotal = totalHechas.toFloat() / CursoContenido.totalPaginas
    val avanceAnimado by animateFloatAsState(avanceTotal, label = "avanceTotal")

    // --- Recordatorios (recurso nativo: notificaciones) ---
    val contexto = LocalContext.current
    var segundosPendientes by remember { mutableLongStateOf(0L) }

    fun programarYAvisar(segundos: Long) {
        Notificador.programarRecordatorio(contexto, segundos)
        val cuando = if (segundos < 3600) "en ${segundos / 60} min" else "en ${segundos / 3600} h"
        Toast.makeText(contexto, "Recordatorio programado $cuando", Toast.LENGTH_SHORT).show()
    }

    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) programarYAvisar(segundosPendientes)
        else Toast.makeText(contexto, "Sin permiso no podemos enviarte recordatorios", Toast.LENGTH_LONG).show()
    }

    fun programar(segundos: Long) {
        if (Notificador.tienePermiso(contexto)) {
            programarYAvisar(segundos)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            segundosPendientes = segundos
            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TíoTec Preventivo") },
                actions = { TextButton(onClick = onCerrarSesion) { Text("Salir") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Hola, $saludo 👋",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    "Perfil: ${rol.nombre}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(16.dp))
                Text("Tu avance en el curso: ${(avanceTotal * 100).toInt()}%")
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { avanceAnimado },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text("Módulos", style = MaterialTheme.typography.titleMedium)
            }

            itemsIndexed(modulos) { indice, modulo ->
                // Un rol de solo lectura puede abrir cualquier módulo (no tiene avance que respetar).
                val libre = !rol.puedeResponder || modulos.desbloqueado(indice, progreso)
                val av = modulo.avance(progreso)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (libre) 1f else 0.5f)
                        .clickable(enabled = libre) { onAbrirModulo(modulo.id) },
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (libre) modulo.emoji else "🔒", style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(modulo.titulo, style = MaterialTheme.typography.titleMedium)
                            Text(modulo.descripcion, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { av },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                if (libre) "${modulo.completadas(progreso)} de ${modulo.paginas.size} completadas"
                                else "Termina el módulo anterior para desbloquear",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("🔔 Recordatorio preventivo", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Te avisamos con una notificación para que retomes el curso.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { programar(60) }) { Text("En 1 min (demo)") }
                            OutlinedButton(onClick = { programar(24 * 3600) }) { Text("En 24 horas") }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                // --- Consumo de API Externa: Have I Been Pwned
                val estadoApi = consejoVm.estado
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("🔍 Verificador de claves filtradas", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Comprueba si una contraseña de prueba aparece en filtraciones reales de internet.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = estadoApi.clavePrueba,
                            onValueChange = consejoVm::onClaveChange,
                            label = { Text("Ej: 123456 o Tr3n-Azul!") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { consejoVm.verificar() },
                            enabled = estadoApi.clavePrueba.isNotBlank() && !estadoApi.cargando,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Verificar Contraseña")
                        }
                        if (estadoApi.cargando) {
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                        }
                        estadoApi.error?.let {
                            Spacer(Modifier.height(8.dp))
                            Text("⚠️ $it", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        estadoApi.apariciones?.let { total ->
                            Spacer(Modifier.height(8.dp))
                            if (total > 0) {
                                Text(
                                    "⚠️ ¡Insegura! Aparece en $total filtraciones públicas. No la uses.",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            } else {
                                Text(
                                    "✅ Segura: no aparece en filtraciones conocidas.",
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Button(onClick = onResultados, modifier = Modifier.fillMaxWidth()) {
                    Text("Ver mis resultados y recomendaciones")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onPerfil, modifier = Modifier.fillMaxWidth()) {
                    Text("👤 Mi perfil")
                }
                if (rol.puedeVerPanel) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = onAdmin, modifier = Modifier.fillMaxWidth()) {
                        Text("⚙️ Administración")
                    }
                }
            }
        }
    }
}