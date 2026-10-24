package com.example.apptiotec.data

import androidx.room.Entity

// Una fila por (usuario, página del curso). Si la fila existe, el usuario ya pasó por esa página.
// "correcta" solo importa en los quiz: false = respondió mal, true = respondió bien.
// En slides, videos y ejercicios siempre se guarda true.
@Entity(tableName = "progreso", primaryKeys = ["usuarioId", "paginaId"])
data class Progreso(
    val usuarioId: Int,
    val paginaId: String, // ej: "respaldos_3" = módulo "respaldos", página 3
    val correcta: Boolean
)

// Resultado de una consulta agrupada: cuántas páginas completó cada usuario.
data class ConteoUsuario(
    val usuarioId: Int,
    val completadas: Int
)
