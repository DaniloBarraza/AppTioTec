package com.example.apptiotec.ui

import com.example.apptiotec.data.ResultadoPerfil
import com.example.apptiotec.data.Usuario
import com.example.apptiotec.data.UsuarioRepository
import com.example.apptiotec.ui.perfil.PerfilViewModel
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
class PerfilViewModelTest {

    private val repo = mockk<UsuarioRepository>()
    private val ale = Usuario(1, "ale", "ale1", "visualizador", "Ale", "¿Cuál es tu color favorito?", "azul")

    @BeforeTest
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun limpiar() = Dispatchers.resetMain()

    @Test
    fun `parte con el nombre actual del usuario`() {
        assertEquals("Ale", PerfilViewModel(repo, ale).nombre)
        // Una cuenta antigua sin nombre muestra su nombre de usuario.
        assertEquals("ale", PerfilViewModel(repo, ale.copy(nombre = "")).nombre)
    }

    @Test
    fun `cambiar solo el nombre no pide ni envia contraseña`() {
        val actualizado = ale.copy(nombre = "Alejandra")
        coEvery { repo.actualizarPerfil("ale", "Alejandra", "", null) } returns ResultadoPerfil.Exito(actualizado)
        val vm = PerfilViewModel(repo, ale)
        vm.onNombre("Alejandra")
        var recibido: Usuario? = null

        vm.guardar(onExito = { recibido = it }, onFallo = {})

        assertEquals(actualizado, recibido)
        assertNull(vm.error)
        assertNull(vm.errorClaveActual)
    }

    @Test
    fun `cambiar la contraseña envia la actual y la nueva`() {
        val actualizado = ale.copy(password = "Nueva-Clave-123!")
        coEvery { repo.actualizarPerfil("ale", "Ale", "ale1", "Nueva-Clave-123!") } returns ResultadoPerfil.Exito(actualizado)
        val vm = PerfilViewModel(repo, ale)
        vm.onClaveActual("ale1")
        vm.onClaveNueva("Nueva-Clave-123!")
        vm.onConfirmacion("Nueva-Clave-123!")
        var recibido: Usuario? = null

        vm.guardar(onExito = { recibido = it }, onFallo = {})

        assertEquals(actualizado, recibido)
        // Tras guardar, los campos de contraseña quedan vacíos.
        assertEquals("", vm.claveActual)
        assertEquals("", vm.claveNueva)
        assertEquals("", vm.confirmacion)
    }

    @Test
    fun `un nombre vacio no llega al repositorio`() {
        val vm = PerfilViewModel(repo, ale)
        vm.onNombre("")
        var fallo = false

        vm.guardar(onExito = {}, onFallo = { fallo = true })

        assertTrue(fallo)
        assertNotNull(vm.errorNombre)
        coVerify(exactly = 0) { repo.actualizarPerfil(any(), any(), any(), any()) }
    }

    @Test
    fun `si escribe una clave nueva debe escribir tambien la actual`() {
        val vm = PerfilViewModel(repo, ale)
        vm.onClaveNueva("Nueva-Clave-123!")
        vm.onConfirmacion("Nueva-Clave-123!")
        var fallo = false

        vm.guardar(onExito = {}, onFallo = { fallo = true })

        assertTrue(fallo)
        assertNotNull(vm.errorClaveActual)
        coVerify(exactly = 0) { repo.actualizarPerfil(any(), any(), any(), any()) }
    }

    @Test
    fun `una clave nueva debil o que no coincide no se guarda`() {
        val vm = PerfilViewModel(repo, ale)
        vm.onClaveActual("ale1")
        vm.onClaveNueva("corta")
        vm.onConfirmacion("otra")
        var fallo = false

        vm.guardar(onExito = {}, onFallo = { fallo = true })

        assertTrue(fallo)
        assertNotNull(vm.errorClaveNueva)
        assertNotNull(vm.errorConfirmacion)
        coVerify(exactly = 0) { repo.actualizarPerfil(any(), any(), any(), any()) }
    }

    @Test
    fun `con la contraseña actual incorrecta muestra el error y no avisa`() {
        coEvery { repo.actualizarPerfil(any(), any(), any(), any()) } returns ResultadoPerfil.ClaveActualIncorrecta
        val vm = PerfilViewModel(repo, ale)
        vm.onClaveActual("equivocada")
        vm.onClaveNueva("Nueva-Clave-123!")
        vm.onConfirmacion("Nueva-Clave-123!")
        var guardado = false
        var fallo = false

        vm.guardar(onExito = { guardado = true }, onFallo = { fallo = true })

        assertEquals(false, guardado)
        assertTrue(fallo)
        assertEquals("La contraseña actual no es correcta", vm.error)
    }
}
