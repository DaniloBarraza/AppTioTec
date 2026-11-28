package com.example.apptiotec.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apptiotec.curso.CursoContenido
import com.example.apptiotec.red.PreguntaAdminDto
import com.example.apptiotec.red.PreguntaDatos
import com.example.apptiotec.ui.rememberConRedLocal
import com.example.apptiotec.validacion.Validador

// Qué formulario está abierto: de qué módulo y, si se edita, qué pregunta.
private data class Edicion(val moduloId: String, val pregunta: PreguntaAdminDto?)

// Gestión de las preguntas del servidor: agregar, editar y borrar.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPreguntasScreen(onVolver: () -> Unit) {
    val vm: AdminPreguntasViewModel = viewModel()
    val estado = vm.estado
    val conRedLocal = rememberConRedLocal()
    var edicion by remember { mutableStateOf<Edicion?>(null) }
    var porBorrar by remember { mutableStateOf<PreguntaAdminDto?>(null) }

    LaunchedEffect(Unit) { conRedLocal { vm.cargar() } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Preguntas") },
                navigationIcon = {
                    TextButton(onClick = { if (edicion != null) edicion = null else onVolver() }) {
                        Text("← Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (estado.ocupado) LinearProgressIndicator(Modifier.fillMaxWidth())
            estado.error?.let { Text("⚠ $it", color = MaterialTheme.colorScheme.error) }

            val abierta = edicion
            val preguntas = estado.preguntas
            if (abierta != null) {
                FormularioPregunta(
                    edicion = abierta,
                    ocupado = estado.ocupado,
                    onGuardar = { datos -> vm.guardar(abierta.pregunta?.id, datos) { edicion = null } }
                )
            } else if (preguntas == null) {
                if (!estado.ocupado) Button(onClick = { conRedLocal { vm.cargar() } }) { Text("Reintentar") }
            } else {
                CursoContenido.modulos.forEach { modulo ->
                    val pregunta = preguntas.firstOrNull { it.moduloId == modulo.id }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("${modulo.emoji} ${modulo.titulo}", style = MaterialTheme.typography.titleMedium)
                            Text(pregunta?.texto ?: "Sin pregunta")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (pregunta == null) {
                                    Button(onClick = { edicion = Edicion(modulo.id, null) }) { Text("Agregar") }
                                } else {
                                    OutlinedButton(onClick = { edicion = Edicion(modulo.id, pregunta) }) {
                                        Text("Editar")
                                    }
                                    OutlinedButton(onClick = { porBorrar = pregunta }, enabled = !estado.ocupado) {
                                        Text("Borrar")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    porBorrar?.let { pregunta ->
        AlertDialog(
            onDismissRequest = { porBorrar = null },
            title = { Text("¿Borrar la pregunta?") },
            text = { Text(pregunta.texto) },
            confirmButton = {
                TextButton(onClick = { vm.eliminar(pregunta.id); porBorrar = null }) { Text("Borrar") }
            },
            dismissButton = { TextButton(onClick = { porBorrar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun FormularioPregunta(edicion: Edicion, ocupado: Boolean, onGuardar: (PreguntaDatos) -> Unit) {
    val original = edicion.pregunta
    var texto by remember { mutableStateOf(original?.texto.orEmpty()) }
    var explicacion by remember { mutableStateOf(original?.explicacion.orEmpty()) }
    // Cuatro casillas; las que queden vacías no se envían.
    val opciones = remember {
        val iniciales = original?.opciones.orEmpty()
        mutableStateListOf(*Array(maxOf(4, iniciales.size)) { iniciales.getOrElse(it) { "" } })
    }
    var correcta by remember { mutableIntStateOf(original?.correcta ?: 0) }
    var intentado by remember { mutableStateOf(false) }

    val errorTexto = Validador.obligatorio(texto)
    val errorExplicacion = Validador.obligatorio(explicacion)
    val errorOpciones = Validador.alternativas(opciones, correcta)

    Text(
        if (original == null) "Nueva pregunta" else "Editar pregunta",
        style = MaterialTheme.typography.titleLarge
    )
    Campo("Pregunta", texto, if (intentado) errorTexto else null) { texto = it }

    Text("Alternativas (marca la correcta)")
    opciones.forEachIndexed { i, opcion ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = correcta == i, onClick = { correcta = i })
            OutlinedTextField(
                value = opcion,
                onValueChange = { opciones[i] = it },
                label = { Text("Alternativa ${i + 1}") },
                modifier = Modifier.weight(1f)
            )
        }
    }
    if (intentado && errorOpciones != null) {
        Text("⚠ $errorOpciones", color = MaterialTheme.colorScheme.error)
    }

    Campo("Explicación al acertar", explicacion, if (intentado) errorExplicacion else null) { explicacion = it }

    Button(
        enabled = !ocupado,
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            intentado = true
            if (errorTexto == null && errorExplicacion == null && errorOpciones == null) {
                val llenas = opciones.indices.filter { opciones[it].isNotBlank() }
                onGuardar(
                    PreguntaDatos(
                        moduloId = edicion.moduloId,
                        texto = texto.trim(),
                        opciones = llenas.map { opciones[it].trim() },
                        // La posición de la correcta puede cambiar al quitar las vacías.
                        correcta = llenas.indexOf(correcta),
                        explicacion = explicacion.trim()
                    )
                )
            }
        }
    ) { Text("Guardar") }
}

@Composable
private fun Campo(etiqueta: String, valor: String, error: String?, onCambio: (String) -> Unit) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        trailingIcon = if (error != null) {
            { Icon(Icons.Filled.Warning, contentDescription = "Error") }
        } else null,
        modifier = Modifier.fillMaxWidth()
    )
}
