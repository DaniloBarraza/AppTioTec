package com.example.apptiotec.ui.modulo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.util.lerp
import com.example.apptiotec.nativo.Notificador
import com.example.apptiotec.nativo.Vibrador
import kotlin.math.absoluteValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apptiotec.curso.Modulo
import com.example.apptiotec.curso.Pagina
import com.example.apptiotec.curso.avance
import com.example.apptiotec.ui.CursoViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModuloScreen(
    modulo: Modulo,
    cursoVm: CursoViewModel,
    onVolver: () -> Unit
) {
    val progreso by cursoVm.progreso.collectAsState()
    val usuario by cursoVm.usuario.collectAsState()
    val hechas = progreso.filter { it.correcta }.map { it.paginaId }.toSet()
    val scope = rememberCoroutineScope()
    val contexto = LocalContext.current

    // Se abre en la primera página pendiente (así el curso "recuerda" dónde ibas).
    val paginaInicial = remember {
        modulo.paginas.indices.firstOrNull { modulo.idPagina(it) !in hechas } ?: 0
    }
    // PagerState = controla el "carrusel" de páginas que se deslizan.
    val pagerState = rememberPagerState(initialPage = paginaInicial, pageCount = { modulo.paginas.size })
    val actual = pagerState.currentPage
    // Un rol de solo lectura ve el contenido sin responder: puede avanzar libremente.
    val soloLectura = !cursoVm.rol.puedeResponder
    val paginaActualCompleta = modulo.idPagina(actual) in hechas || soloLectura
    val esUltima = actual == modulo.paginas.lastIndex

    // Las slides y videos cuentan como completadas apenas llegas a ellas.
    LaunchedEffect(actual) {
        val pagina = modulo.paginas[actual]
        if (pagina is Pagina.Slide || pagina is Pagina.Video) {
            cursoVm.registrar(modulo.idPagina(actual))
        }
    }

    val avanceAnimado by animateFloatAsState(modulo.avance(progreso), label = "avanceModulo")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${modulo.emoji} ${modulo.titulo}") },
                navigationIcon = { TextButton(onClick = onVolver) { Text("← Módulos") } }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            LinearProgressIndicator(
                progress = { avanceAnimado },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(8.dp)
            )
            Text(
                "Página ${actual + 1} de ${modulo.paginas.size}",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            HorizontalPager(
                state = pagerState,
                // No se puede deslizar hacia otra página hasta completar la actual (quiz/ejercicio).
                userScrollEnabled = paginaActualCompleta,
                modifier = Modifier.weight(1f)
            ) { indice ->
                val pagina = modulo.paginas[indice]
                val id = modulo.idPagina(indice)
                Column(
                    Modifier
                        .fillMaxSize()
                        // Transición entre slides: la página que se aleja se achica y se desvanece,
                        // y la que llega crece y aparece (según cuánto se ha deslizado).
                        .graphicsLayer {
                            val distancia = ((actual - indice) + pagerState.currentPageOffsetFraction)
                                .absoluteValue.coerceIn(0f, 1f)
                            alpha = lerp(1f, 0.2f, distancia)
                            scaleX = lerp(1f, 0.85f, distancia)
                            scaleY = lerp(1f, 0.85f, distancia)
                        }
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    val esInteractiva = pagina !is Pagina.Slide && pagina !is Pagina.Video
                    if (soloLectura && esInteractiva) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Text(
                                "👁 Tu perfil es de solo lectura: puedes ver esta actividad, pero no responderla.",
                                Modifier.padding(16.dp)
                            )
                        }
                    }
                    when (pagina) {
                        is Pagina.Formulario -> FormularioPage(
                            pagina = pagina,
                            yaResuelto = id in hechas,
                            soloLectura = soloLectura,
                            onCompletado = { cursoVm.registrar(id) }
                        )
                        is Pagina.Slide -> SlidePage(pagina)
                        is Pagina.Video -> VideoPage(pagina)
                        is Pagina.Quiz -> QuizPage(
                            pagina = pagina,
                            yaResuelto = id in hechas,
                            soloLectura = soloLectura,
                            onResponder = { ok -> cursoVm.registrar(id, ok) }
                        )
                        is Pagina.QuizRemoto -> QuizRemotoPage(
                            moduloId = pagina.moduloId,
                            usuario = usuario?.username.orEmpty(),
                            yaResuelto = id in hechas,
                            soloLectura = soloLectura,
                            onResponder = { ok -> cursoVm.registrar(id, ok) }
                        )
                        is Pagina.Ejercicio -> EjercicioPage(
                            pagina = pagina,
                            yaResuelto = id in hechas,
                            soloLectura = soloLectura,
                            onCompletado = { cursoVm.registrar(id) }
                        )
                    }
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { scope.launch { pagerState.animateScrollToPage(actual - 1) } },
                    enabled = actual > 0 && paginaActualCompleta
                ) { Text("← Anterior") }

                Button(
                    onClick = {
                        if (esUltima) {
                            // Recurso nativo: notificación al terminar el módulo (si hay permiso).
                            Notificador.mostrar(
                                contexto,
                                Notificador.ID_MODULO,
                                "🎉 ¡Módulo completado!",
                                "Terminaste \"${modulo.titulo}\". Revisa tus resultados y sigue con el siguiente."
                            )
                            onVolver()
                        } else scope.launch { pagerState.animateScrollToPage(actual + 1) }
                    },
                    enabled = paginaActualCompleta
                ) { Text(if (esUltima) "Finalizar ✔" else "Siguiente →") }
            }
        }
    }
}

@Composable
private fun SlidePage(pagina: Pagina.Slide) {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Text(pagina.emoji, fontSize = 72.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            pagina.titulo,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(pagina.texto, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun VideoPage(pagina: Pagina.Video) {
    // LocalUriHandler abre una URL con el navegador / app de YouTube del teléfono.
    val uriHandler = LocalUriHandler.current
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Text("🎬", fontSize = 72.sp)
        Spacer(Modifier.height(16.dp))
        Text(pagina.titulo, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(pagina.descripcion, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        Button(onClick = { uriHandler.openUri(pagina.url) }) { Text("▶ Ver video") }
    }
}

@Composable
private fun QuizPage(
    pagina: Pagina.Quiz,
    yaResuelto: Boolean,
    soloLectura: Boolean,
    onResponder: (Boolean) -> Unit
) {
    val contexto = LocalContext.current
    // remember: guarda la opción elegida mientras la página esté en pantalla.
    var seleccion by remember { mutableStateOf<Int?>(if (yaResuelto) pagina.correcta else null) }
    val acerto = seleccion == pagina.correcta
    val fallo = seleccion != null && !acerto

    Text("❓ Quiz", style = MaterialTheme.typography.labelLarge)
    Spacer(Modifier.height(8.dp))
    Text(pagina.pregunta, style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(16.dp))

    pagina.opciones.forEachIndexed { i, opcion ->
        Row(
            Modifier
                .fillMaxWidth()
                .selectable(
                    selected = seleccion == i,
                    enabled = !acerto && !soloLectura, // al acertar se bloquea
                    role = Role.RadioButton,
                    onClick = {
                        seleccion = i
                        val ok = i == pagina.correcta
                        if (!ok) Vibrador.vibrar(contexto) // vibra al fallar
                        onResponder(ok)
                    }
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = seleccion == i, onClick = null)
            Text(opcion, Modifier.padding(start = 12.dp))
        }
    }

    Spacer(Modifier.height(16.dp))
    // AnimatedVisibility: el mensaje aparece/desaparece con animación.
    AnimatedVisibility(visible = acerto) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("✅ ¡Correcto! ${pagina.explicacion}", Modifier.padding(16.dp))
        }
    }
    AnimatedVisibility(visible = fallo) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("❌ Incorrecto, inténtalo de nuevo.", Modifier.padding(16.dp))
        }
    }
}

@Composable
private fun EjercicioPage(
    pagina: Pagina.Ejercicio,
    yaResuelto: Boolean,
    soloLectura: Boolean,
    onCompletado: () -> Unit
) {
    // Lista de estados: un Boolean por cada paso (marcado / sin marcar).
    val marcados = remember { mutableStateListOf(*Array(pagina.pasos.size) { yaResuelto }) }
    val completo = marcados.all { it }

    Text("🛠 Ejercicio", style = MaterialTheme.typography.labelLarge)
    Spacer(Modifier.height(8.dp))
    Text(pagina.titulo, style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(8.dp))
    Text(pagina.instruccion, style = MaterialTheme.typography.bodyMedium)
    Spacer(Modifier.height(12.dp))

    pagina.pasos.forEachIndexed { i, paso ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = marcados[i],
                enabled = !soloLectura,
                onCheckedChange = { valor ->
                    marcados[i] = valor
                    // Cuando todos los pasos quedan marcados, se guarda el progreso.
                    if (marcados.all { it }) onCompletado()
                }
            )
            Text(paso, Modifier.padding(start = 4.dp))
        }
    }

    Spacer(Modifier.height(12.dp))
    Column(Modifier.animateContentSize()) {
        if (completo) Text("🎉 ¡Ejercicio completado!", style = MaterialTheme.typography.titleMedium)
        else Text("Marca todos los pasos para continuar.", style = MaterialTheme.typography.bodySmall)
    }
}
