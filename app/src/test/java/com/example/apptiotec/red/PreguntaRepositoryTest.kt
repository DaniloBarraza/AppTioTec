package com.example.apptiotec.red

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

// Pruebas estilo Kotest. MockK simula la API: no se necesita el servidor encendido.
class PreguntaRepositoryTest : StringSpec({

    val pregunta = PreguntaDto("p-respaldos", "respaldos", "¿Pregunta?", listOf("a", "b"))

    "obtener entrega la pregunta de la API" {
        val api = mockk<ApiPreguntas>()
        coEvery { api.pregunta("respaldos") } returns pregunta

        PreguntaRepository(api).obtener("respaldos").getOrNull() shouldBe pregunta
    }

    "responder envía usuario, pregunta y alternativa" {
        val api = mockk<ApiPreguntas>()
        coEvery { api.responder(any()) } returns ResultadoDto("1", true, "Bien")

        PreguntaRepository(api).responder("ale", "p-respaldos", 1).getOrNull()?.correcta shouldBe true

        coVerify { api.responder(RespuestaDto("ale", "p-respaldos", 1)) }
    }

    "sin conexión devuelve un mensaje entendible" {
        val api = mockk<ApiPreguntas>()
        coEvery { api.pregunta(any()) } throws IOException("timeout")

        val error = PreguntaRepository(api).obtener("respaldos").exceptionOrNull()

        error?.message.orEmpty() shouldContain "No se pudo conectar"
    }

    "un error del servidor muestra su código" {
        val api = mockk<ApiPreguntas>()
        coEvery { api.pregunta(any()) } throws HttpException(Response.error<Any>(500, "".toResponseBody()))

        val error = PreguntaRepository(api).obtener("otro").exceptionOrNull()

        error?.message.orEmpty() shouldContain "500"
    }

    "un módulo sin pregunta se distingue de un error" {
        val api = mockk<ApiPreguntas>()
        coEvery { api.pregunta(any()) } throws HttpException(Response.error<Any>(404, "".toResponseBody()))

        PreguntaRepository(api).obtener("respaldos").exceptionOrNull().shouldBeInstanceOf<SinPregunta>()
    }

    "eliminar llama a la API con el id" {
        val api = mockk<ApiPreguntas>()
        coEvery { api.eliminar("p-1") } returns Response.success(Unit)

        PreguntaRepository(api).eliminar("p-1").isSuccess shouldBe true

        coVerify { api.eliminar("p-1") }
    }
})
