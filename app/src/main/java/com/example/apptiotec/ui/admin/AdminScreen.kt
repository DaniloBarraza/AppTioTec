package com.example.apptiotec.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.apptiotec.curso.CursoContenido
import com.example.apptiotec.rol.rol
import com.example.apptiotec.ui.CursoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(cursoVm: CursoViewModel, onPreguntas: () -> Unit, onVolver: () -> Unit) {
    val resumen by cursoVm.resumenUsuarios.collectAsState()
    val rol = cursoVm.rol

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Administración") },
                navigationIcon = { TextButton(onClick = onVolver) { Text("← Volver") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (rol.puedeGestionarPreguntas) {
                item {
                    Button(onClick = onPreguntas, modifier = Modifier.fillMaxWidth()) {
                        Text("📝 Gestionar preguntas")
                    }
                }
            }
            item {
                Text("Usuarios y avance del curso", style = MaterialTheme.typography.titleMedium)
            }
            items(resumen) { (usuario, completadas) ->
                val avance = completadas.toFloat() / CursoContenido.totalPaginas
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(usuario.username, style = MaterialTheme.typography.titleMedium)
                                Text("Perfil: ${usuario.rol.nombre}", style = MaterialTheme.typography.bodySmall)
                            }
                            if (rol.puedeReiniciarProgreso) {
                                OutlinedButton(onClick = { cursoVm.reiniciarProgreso(usuario.id) }) {
                                    Text("Reiniciar")
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { avance },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )
                        Text(
                            "$completadas de ${CursoContenido.totalPaginas} páginas (${(avance * 100).toInt()}%)",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}
