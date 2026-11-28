package com.example.apptiotec.curso

import com.example.apptiotec.data.Progreso
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class CursoTest : StringSpec({

    val modulos = CursoContenido.modulos
    val primero = modulos.first()
    val todoHecho = primero.paginas.indices.map { Progreso(1, primero.idPagina(it), true) }

    "sin progreso solo está desbloqueado el primer módulo" {
        primero.avance(emptyList()) shouldBe 0f
        modulos.desbloqueado(0, emptyList()) shouldBe true
        modulos.desbloqueado(1, emptyList()) shouldBe false
    }

    "terminar un módulo desbloquea el siguiente" {
        primero.avance(todoHecho) shouldBe 1f
        modulos.desbloqueado(1, todoHecho) shouldBe true
    }

    "una respuesta incorrecta no cuenta como avance" {
        primero.completadas(listOf(Progreso(1, primero.idPagina(3), false))) shouldBe 0
    }

    "cada módulo tiene su pregunta de la API en la cuarta página" {
        modulos.forEach { it.paginas[3] shouldBe Pagina.QuizRemoto(it.id) }
    }
})
