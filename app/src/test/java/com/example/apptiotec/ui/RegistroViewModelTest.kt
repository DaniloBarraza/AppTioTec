package com.example.apptiotec.ui

import com.example.apptiotec.data.PreguntasSeguridad
import com.example.apptiotec.data.ResultadoRegistro
import com.example.apptiotec.data.UsuarioRepository
import com.example.apptiotec.ui.registro.RegistroViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class RegistroViewModelTest {

    private val repo = mockk<UsuarioRepository>()
    private val pregunta = PreguntasSeguridad.opciones.first()

    @BeforeTest
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun limpiar() = Dispatchers.resetMain()

    private fun vmConDatosValidos() = RegistroViewModel(repo).apply {
        onUsername("ana.torres")
        onNombre("Ana Torres")
        onClave("Tr3n-Azul-Cafe!")
        onConfirmacion("Tr3n-Azul-Cafe!")
        onRespuesta("Temuco")
    }

    @Test
    fun `con datos validos guarda la cuenta y avisa`() {
        coEvery { repo.registrar("ana.torres", "Tr3n-Azul-Cafe!", "Ana Torres", pregunta, "Temuco") } returns
            ResultadoRegistro.Exito
        val vm = vmConDatosValidos()
        var creada = false
        var fallo = false

        vm.registrar(onExito = { creada = true }, onFallo = { fallo = true })

        assertTrue(creada)
        assertEquals(false, fallo)
        assertEquals(false, vm.cargando)
        assertNull(vm.error)
    }

    @Test
    fun `con datos invalidos no llama al repositorio y muestra los errores`() {
        val vm = RegistroViewModel(repo)
        var fallo = false

        vm.registrar(onExito = {}, onFallo = { fallo = true })

        assertTrue(fallo)
        assertNotNull(vm.errorUsername)
        assertNotNull(vm.errorNombre)
        assertNotNull(vm.errorClave)
        assertNotNull(vm.errorConfirmacion)
        assertNotNull(vm.errorRespuesta)
        coVerify(exactly = 0) { repo.registrar(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `un campo muestra su error solo despues de tocarlo`() {
        val vm = RegistroViewModel(repo)
        assertNull(vm.errorUsername)

        vm.onUsername("a")

        assertNotNull(vm.errorUsername)
    }

    @Test
    fun `si el usuario ya existe muestra el error y no crea la cuenta`() {
        coEvery { repo.registrar(any(), any(), any(), any(), any()) } returns ResultadoRegistro.UsuarioExistente
        val vm = vmConDatosValidos()
        var creada = false
        var fallo = false

        vm.registrar(onExito = { creada = true }, onFallo = { fallo = true })

        assertEquals(false, creada)
        assertTrue(fallo)
        assertEquals("Ese nombre de usuario ya está en uso", vm.error)
    }

    @Test
    fun `si falla el guardado muestra un mensaje y deja reintentar`() {
        coEvery { repo.registrar(any(), any(), any(), any(), any()) } throws RuntimeException("disco lleno")
        val vm = vmConDatosValidos()
        var fallo = false

        vm.registrar(onExito = {}, onFallo = { fallo = true })

        assertTrue(fallo)
        assertEquals(false, vm.cargando)
        assertEquals("No se pudo crear la cuenta. Inténtalo de nuevo.", vm.error)
    }
}
