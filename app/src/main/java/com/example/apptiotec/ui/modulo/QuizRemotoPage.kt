package com.example.apptiotec.ui.modulo

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apptiotec.nativo.Vibrador

// Pregunta que viene de la API. Esta función solo dibuja; la lógica está en PreguntaViewModel.
@Composable
fun QuizRemotoPage(
    moduloId: String,
    usuario: String,
    yaResuelto: Boolean,
    onResponder: (Boolean) -> Unit
) {
    val vm: PreguntaViewModel = viewModel(key = "pregunta_$moduloId")
    val estado = vm.estado
    val contexto = LocalContext.current.applicationContext

    Text("❓ Quiz", style = MaterialTheme.typography.labelLarge)
    Spacer(Modifier.height(8.dp))

    // Aprobada en una visita anterior: no hace falta pedir nada a la API.
    if (yaResuelto && estado.resultado == null) {
        AvisoCard("✅ Ya respondiste correctamente esta pregunta.", esError = false)
        return
    }

    // Android 17+ pide permiso para llegar a un servidor de la red local.
    // Responda lo que responda el usuario, se intenta cargar: si lo negó, se verá el error.
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        vm.cargar(moduloId)
    }
    val pedirPregunta = {
        val faltaPermiso = Build.VERSION.SDK_INT >= 37 && ContextCompat.checkSelfPermission(
            contexto, Manifest.permission.ACCESS_LOCAL_NETWORK
        ) != PackageManager.PERMISSION_GRANTED
        if (faltaPermiso) pedirPermiso.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        else vm.cargar(moduloId)
    }

    LaunchedEffect(moduloId) { pedirPregunta() }

    val pregunta = estado.pregunta
    if (pregunta == null) {
        if (estado.error == null) {
            Text("Cargando pregunta…")
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(Modifier.fillMaxWidth())
        } else {
            AvisoCard("⚠ ${estado.error}", esError = true)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { pedirPregunta() }) { Text("Reintentar") }
        }
        return
    }

    val acerto = estado.resultado?.correcta == true
    val enviar = { alternativa: Int ->
        vm.responder(usuario, alternativa) { correcta ->
            if (!correcta) Vibrador.vibrar(contexto) // vibra al fallar
            onResponder(correcta)
        }
    }

    Text(pregunta.texto, style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(16.dp))

    pregunta.opciones.forEachIndexed { i, opcion ->
        Row(
            Modifier
                .fillMaxWidth()
                .selectable(
                    selected = estado.seleccion == i,
                    enabled = !estado.enviando && !acerto,
                    role = Role.RadioButton,
                    onClick = { enviar(i) }
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = estado.seleccion == i, onClick = null)
            Text(opcion, Modifier.padding(start = 12.dp))
        }
    }

    Spacer(Modifier.height(16.dp))
    if (estado.enviando) LinearProgressIndicator(Modifier.fillMaxWidth())

    AnimatedVisibility(visible = acerto) {
        AvisoCard("✅ ¡Correcto! ${estado.resultado?.explicacion.orEmpty()}", esError = false)
    }
    AnimatedVisibility(visible = estado.resultado?.correcta == false) {
        AvisoCard("❌ Incorrecto, inténtalo de nuevo.", esError = true)
    }

    val seleccion = estado.seleccion
    if (estado.error != null && seleccion != null) {
        AvisoCard("⚠ ${estado.error} Tu respuesta no se envió.", esError = true)
        Spacer(Modifier.height(12.dp))
        Button(onClick = { enviar(seleccion) }) { Text("Reintentar") }
    }
}

@Composable
private fun AvisoCard(texto: String, esError: Boolean) {
    val color = if (esError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
    Card(
        colors = CardDefaults.cardColors(containerColor = color),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(texto, Modifier.padding(16.dp))
    }
}
