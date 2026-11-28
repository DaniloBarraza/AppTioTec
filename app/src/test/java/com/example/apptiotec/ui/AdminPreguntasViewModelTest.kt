package com.example.apptiotec.ui

import com.example.apptiotec.red.PreguntaAdminDto
import com.example.apptiotec.red.PreguntaDatos
import com.example.apptiotec.red.PreguntaRepository
import com.example.apptiotec.ui.admin.AdminPreguntasViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AdminPreguntasViewModelTest {

    private val pregunta = PreguntaAdminDto("p-1", "respaldos", "T", listOf("a", "b"), 0, "x")
    private val datos = PreguntaDatos("respaldos", "T", listOf("a", "b"), 0, "x")
    private val repo = mockk<PreguntaRepository>()

    @BeforeTest
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun limpiar() = Dispatchers.resetMain()

    @Test
    fun `borrar vuelve a pedir la lista`() {
        coEvery { repo.listar() } returnsMany listOf(Result.success(listOf(pregunta)), Result.success(emptyList()))
        coEvery { repo.eliminar("p-1") } returns Result.success(Unit)
        val vm = AdminPreguntasViewModel(repo)
        vm.cargar()

        vm.eliminar("p-1")

        assertEquals(emptyList(), vm.estado.preguntas)
        coVerify(exactly = 1) { repo.eliminar("p-1") }
    }

    @Test
    fun `guardar con exito avisa a la pantalla`() {
        coEvery { repo.guardar(null, datos) } returns Result.success(Unit)
        coEvery { repo.listar() } returns Result.success(listOf(pregunta))
        val vm = AdminPreguntasViewModel(repo)
        var avisado = false

        vm.guardar(null, datos) { avisado = true }

        assertEquals(true, avisado)
        assertEquals(listOf(pregunta), vm.estado.preguntas)
    }

    @Test
    fun `si falla el guardado muestra el error y no cierra el formulario`() {
        coEvery { repo.guardar(null, datos) } returns Result.failure(Exception("sin red"))
        val vm = AdminPreguntasViewModel(repo)
        var avisado = false

        vm.guardar(null, datos) { avisado = true }

        assertEquals(false, avisado)
        assertEquals("sin red", vm.estado.error)
    }
}
