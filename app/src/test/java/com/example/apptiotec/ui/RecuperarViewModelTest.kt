package com.example.apptiotec.ui

import com.example.apptiotec.data.ResultadoPregunta
import com.example.apptiotec.data.ResultadoRecuperacion
import com.example.apptiotec.data.UsuarioRepository
import com.example.apptiotec.ui.recuperar.RecuperarViewModel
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
class RecuperarViewModelTest {

    private val repo = mockk<UsuarioRepository>()
    private val pregunta = "¿Cuál es tu color favorito?"

    @BeforeTest
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun limpiar() = Dispatchers.resetMain()

    // ViewModel ya en la etapa 2: el usuario existe y se muestra su pregunta.
    private fun vmEnEtapaDos(): RecuperarViewModel {
        coEvery { repo.preguntaDeSeguridad("ale") } returns ResultadoPregunta.Encontrada(pregunta)
        return RecuperarViewModel(repo).apply {
            onUsername("ale")
            buscarUsuario(onFallo = {})
        }
    }

    private fun RecuperarViewModel.llenarDatosValidos() {
        onRespuesta("azul")
        onClave("Nueva-Clave-123!")
        onConfirmacion("Nueva-Clave-123!")
    }

    @Test
    fun `al buscar un usuario existente muestra su pregunta de seguridad`() {
        val vm = vmEnEtapaDos()

        assertEquals(pregunta, vm.pregunta)
        assertNull(vm.error)
    }

    @Test
    fun `un usuario inexistente muestra el error y no pasa a la etapa 2`() {
        coEvery { repo.preguntaDeSeguridad("nadie") } returns ResultadoPregunta.UsuarioInexistente
        val vm = RecuperarViewModel(repo)
        vm.onUsername("nadie")
        var fallo = false

        vm.buscarUsuario(onFallo = { fallo = true })

        assertTrue(fallo)
        assertNull(vm.pregunta)
        assertEquals("No existe un usuario con ese nombre", vm.error)
    }

    @Test
    fun `un usuario sin pregunta de seguridad no se puede recuperar`() {
        coEvery { repo.preguntaDeSeguridad("viejo") } returns ResultadoPregunta.SinPregunta
        val vm = RecuperarViewModel(repo)
        vm.onUsername("viejo")

        vm.buscarUsuario(onFallo = {})

        assertNull(vm.pregunta)
        assertNotNull(vm.error)
    }

    @Test
    fun `sin escribir el usuario no consulta el repositorio`() {
        val vm = RecuperarViewModel(repo)
        var fallo = false

        vm.buscarUsuario(onFallo = { fallo = true })

        assertTrue(fallo)
        assertNotNull(vm.errorUsername)
        coVerify(exactly = 0) { repo.preguntaDeSeguridad(any()) }
    }

    @Test
    fun `con la respuesta correcta cambia la contraseña y avisa`() {
        coEvery { repo.recuperarClave("ale", "azul", "Nueva-Clave-123!") } returns ResultadoRecuperacion.Exito
        val vm = vmEnEtapaDos()
        vm.llenarDatosValidos()
        var cambiada = false

        vm.cambiarClave(onExito = { cambiada = true }, onFallo = {})

        assertTrue(cambiada)
        assertNull(vm.error)
    }

    @Test
    fun `con una respuesta incorrecta muestra el error y no avisa`() {
        coEvery { repo.recuperarClave(any(), any(), any()) } returns ResultadoRecuperacion.RespuestaIncorrecta
        val vm = vmEnEtapaDos()
        vm.llenarDatosValidos()
        var cambiada = false
        var fallo = false

        vm.cambiarClave(onExito = { cambiada = true }, onFallo = { fallo = true })

        assertEquals(false, cambiada)
        assertTrue(fallo)
        assertEquals("La respuesta de seguridad no coincide", vm.error)
    }

    @Test
    fun `una contraseña nueva debil no llega al repositorio`() {
        val vm = vmEnEtapaDos()
        vm.onRespuesta("azul")
        vm.onClave("corta")
        vm.onConfirmacion("corta")
        var fallo = false

        vm.cambiarClave(onExito = {}, onFallo = { fallo = true })

        assertTrue(fallo)
        assertNotNull(vm.errorClave)
        coVerify(exactly = 0) { repo.recuperarClave(any(), any(), any()) }
    }

    @Test
    fun `usar otro usuario vuelve a la primera etapa`() {
        val vm = vmEnEtapaDos()
        vm.llenarDatosValidos()

        vm.cambiarUsuario()

        assertNull(vm.pregunta)
        assertEquals("", vm.respuesta)
        assertEquals("", vm.clave)
    }
}
