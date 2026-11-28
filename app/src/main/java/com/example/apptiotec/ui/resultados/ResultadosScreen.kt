package com.example.apptiotec.ui.resultados

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.apptiotec.curso.CursoContenido
import com.example.apptiotec.curso.Pagina
import com.example.apptiotec.ui.CursoViewModel

// Pantalla de "evaluación preventiva": convierte el avance en nivel de riesgo,
// recomendaciones y un checklist de acciones pendientes (lo que pide el caso).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultadosScreen(cursoVm: CursoViewModel, onVolver: () -> Unit) {
    val progreso by cursoVm.progreso.collectAsState()
    val hechas = progreso.filter { it.correcta }.map { it.paginaId }.toSet()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis resultados") },
                navigationIcon = { TextButton(onClick = onVolver) { Text("← Volver") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
        ) {
            items(CursoContenido.modulos) { modulo ->
                // Solo evaluamos las páginas que se "responden": quiz y ejercicios.
                val evaluables = modulo.paginas.indices.filter {
                    modulo.paginas[it] is Pagina.Quiz || modulo.paginas[it] is Pagina.QuizRemoto ||
                        modulo.paginas[it] is Pagina.Ejercicio ||
                        modulo.paginas[it] is Pagina.Formulario
                }
                val pendientes = evaluables.filter { modulo.idPagina(it) !in hechas }
                val ratio = (evaluables.size - pendientes.size).toFloat() / evaluables.size

                val (riesgo, colorRiesgo) = when {
                    ratio >= 0.8f -> "Riesgo BAJO" to MaterialTheme.colorScheme.primaryContainer
                    ratio >= 0.4f -> "Riesgo MEDIO" to MaterialTheme.colorScheme.tertiaryContainer
                    else -> "Riesgo ALTO" to MaterialTheme.colorScheme.errorContainer
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = colorRiesgo),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("${modulo.emoji} ${modulo.titulo}", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "$riesgo · ${evaluables.size - pendientes.size}/${evaluables.size} actividades",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.height(8.dp))
                        if (pendientes.isEmpty()) {
                            Text("✅ ¡Excelente! Vuelve a revisar este tema en 6 meses.")
                        } else {
                            Text("Pendiente (por prioridad):", style = MaterialTheme.typography.labelMedium)
                            pendientes.forEach { i ->
                                val texto = when (val p = modulo.paginas[i]) {
                                    is Pagina.Quiz -> "Repasar: ${p.pregunta}"
                                    is Pagina.QuizRemoto -> "Responder la pregunta del módulo"
                                    is Pagina.Ejercicio -> "Realizar: ${p.titulo}"
                                    is Pagina.Formulario -> "Completar: ${p.titulo}"
                                    else -> ""
                                }
                                Text("☐ $texto", Modifier.padding(top = 2.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
