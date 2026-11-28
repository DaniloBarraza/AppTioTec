package com.example.apptiotec.ui

import com.example.apptiotec.red.PreguntaDto
import com.example.apptiotec.red.PreguntaRepository
import com.example.apptiotec.red.ResultadoDto
import com.example.apptiotec.ui.modulo.PreguntaViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PreguntaViewModelTest {

    private val pregunta = PreguntaDto("p-respaldos", "respaldos", "¿Pregunta?", listOf("a", "b"))
    private val repo = mockk<PreguntaRepository>()
    private val registrados = mutableListOf<Boolean>()

    @BeforeTest
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun limpiar() = Dispatchers.resetMain()

    private fun vmConPregunta(): PreguntaViewModel {
        coEvery { repo.obtener("respaldos") } returns Result.success(pregunta)
        return PreguntaViewModel(repo).apply { cargar("respaldos") }
    }

    @Test
    fun `carga la pregunta una sola vez`() {
        val vm = vmConPregunta()
        vm.cargar("respaldos")

        assertEquals(pregunta, vm.estado.pregunta)
        coVerify(exactly = 1) { repo.obtener("respaldos") }
    }

    @Test
    fun `si falla la carga se puede reintentar`() {
        coEvery { repo.obtener("respaldos") } returnsMany listOf(
            Result.failure(Exception("sin red")),
            Result.success(pregunta)
        )
        val vm = PreguntaViewModel(repo)

        vm.cargar("respaldos")
        assertEquals("sin red", vm.estado.error)

        vm.cargar("respaldos")
        assertNull(vm.estado.error)
        assertEquals(pregunta, vm.estado.pregunta)
    }

    @Test
    fun `al responder guarda el resultado y avisa`() {
        coEvery { repo.responder("ale", "p-respaldos", 1) } returns
            Result.success(ResultadoDto("1", true, "Bien"))
        val vm = vmConPregunta()

        vm.responder("ale", 1) { registrados += it }

        assertEquals(1, vm.estado.seleccion)
        assertEquals("Bien", vm.estado.resultado?.explicacion)
        assertEquals(listOf(true), registrados)
    }

    @Test
    fun `si falla el envio no registra avance y conserva la alternativa`() {
        coEvery { repo.responder(any(), any(), any()) } returns Result.failure(Exception("sin red"))
        val vm = vmConPregunta()

        vm.responder("ale", 1) { registrados += it }

        assertEquals(1, vm.estado.seleccion)
        assertNotNull(vm.estado.error)
        assertNull(vm.estado.resultado)
        assertEquals(emptyList(), registrados)
    }

    @Test
    fun `mientras envia ignora un segundo toque`() {
        val pendiente = CompletableDeferred<Result<ResultadoDto>>()
        coEvery { repo.responder(any(), any(), any()) } coAnswers { pendiente.await() }
        val vm = vmConPregunta()

        vm.responder("ale", 0) { registrados += it }
        vm.responder("ale", 1) { registrados += it }
        pendiente.complete(Result.success(ResultadoDto("1", false, "")))

        coVerify(exactly = 1) { repo.responder(any(), any(), any()) }
        assertEquals(0, vm.estado.seleccion)
        assertEquals(listOf(false), registrados)
    }
}
