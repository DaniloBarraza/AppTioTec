package com.example.apptiotec.ui

import com.example.apptiotec.red.ApiExterna
import com.example.apptiotec.ui.home.ConsejoViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.security.MessageDigest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody

@OptIn(ExperimentalCoroutinesApi::class)
class ConsejoViewModelTest {

    private val api = mockk<ApiExterna>()

    @BeforeTest
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun limpiar() = Dispatchers.resetMain()

    private fun sha1(t: String) = MessageDigest.getInstance("SHA-1").digest(t.toByteArray())
        .joinToString("") { "%02X".format(it) }

    // verificar() cambia a Dispatchers.IO (hilo real): se espera a que termine de cargar.
    private fun esperar(vm: ConsejoViewModel) = runBlocking {
        withTimeout(5_000) { while (vm.estado.cargando) delay(10) }
    }

    private fun cuerpo(texto: String) = texto.toResponseBody("text/plain".toMediaType())

    @Test
    fun `si el hash aparece en la lista informa cuantas veces`() {
        val hash = sha1("password")
        coEvery { api.buscarHash(hash.substring(0, 5)) } returns
            cuerpo("AAAAA:1\r\n${hash.substring(5)}:9545824\r\nBBBBB:3")
        val vm = ConsejoViewModel(api)
        vm.onClaveChange("password")

        vm.verificar()
        esperar(vm)

        assertEquals(9545824, vm.estado.apariciones)
        assertFalse(vm.estado.cargando)
        assertNull(vm.estado.error)
    }

    @Test
    fun `si el hash no aparece informa cero`() {
        coEvery { api.buscarHash(any()) } returns cuerpo("AAAAA:1")
        val vm = ConsejoViewModel(api)
        vm.onClaveChange("Tr3n-Azul-Cafe!")

        vm.verificar()
        esperar(vm)

        assertEquals(0, vm.estado.apariciones)
    }

    @Test
    fun `sin conexion muestra un error`() {
        coEvery { api.buscarHash(any()) } throws java.io.IOException("sin red")
        val vm = ConsejoViewModel(api)
        vm.onClaveChange("abc")

        vm.verificar()
        esperar(vm)

        assertNotNull(vm.estado.error)
        assertNull(vm.estado.apariciones)
        assertFalse(vm.estado.cargando)
    }

    @Test
    fun `con la clave vacia no consulta la API`() {
        val vm = ConsejoViewModel(api)
        vm.onClaveChange("   ")

        vm.verificar()

        coVerify(exactly = 0) { api.buscarHash(any()) }
    }
}
