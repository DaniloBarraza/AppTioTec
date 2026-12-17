package com.example.apptiotec.data

import com.example.apptiotec.rol.Rol
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking

// MockK simula el DAO: no hace falta una base de datos real.
class UsuarioRepositoryTest {

    private val dao = mockk<UsuarioDao>()
    private val repositorio = UsuarioRepository(dao)

    @Test
    fun `registrar crea un estudiante con la respuesta normalizada`() = runBlocking<Unit> {
        val guardado = slot<Usuario>()
        coEvery { dao.buscarPorUsername("ana") } returns null
        coEvery { dao.insertar(capture(guardado)) } returns 7L

        val resultado = repositorio.registrar(" ana ", "Tr3n-Azul-Cafe!", " Ana Torres ", "¿En qué ciudad naciste?", "  Temuco ")

        assertEquals(ResultadoRegistro.Exito, resultado)
        assertEquals("ana", guardado.captured.username)
        assertEquals("Ana Torres", guardado.captured.nombre)
        assertEquals(Rol.Estudiante.clave, guardado.captured.perfil)
        assertEquals("temuco", guardado.captured.respuestaSeguridad)
    }

    @Test
    fun `registrar no guarda si el usuario ya existe`() = runBlocking<Unit> {
        coEvery { dao.buscarPorUsername("ale") } returns Usuario(1, "ale", "ale1", "visualizador")

        val resultado = repositorio.registrar("ale", "Tr3n-Azul-Cafe!", "Otra Ale", "¿En qué ciudad naciste?", "Temuco")

        assertEquals(ResultadoRegistro.UsuarioExistente, resultado)
        coVerify(exactly = 0) { dao.insertar(any()) }
    }

    @Test
    fun `la respuesta de seguridad ignora mayusculas y espacios`() {
        assertEquals("azul", normalizarRespuesta("  AzUl "))
    }

    // --- Recuperación de contraseña ---

    private val ale = Usuario(1, "ale", "ale1", "visualizador", "Ale", "¿Cuál es tu color favorito?", "azul")

    @Test
    fun `la pregunta de seguridad se entrega al usuario que existe`() = runBlocking<Unit> {
        coEvery { dao.buscarPorUsername("ale") } returns ale

        assertEquals(ResultadoPregunta.Encontrada("¿Cuál es tu color favorito?"), repositorio.preguntaDeSeguridad(" ale "))
    }

    @Test
    fun `pedir la pregunta de un usuario inexistente o sin pregunta lo avisa`() = runBlocking<Unit> {
        coEvery { dao.buscarPorUsername("nadie") } returns null
        coEvery { dao.buscarPorUsername("viejo") } returns ale.copy(username = "viejo", preguntaSeguridad = "")

        assertEquals(ResultadoPregunta.UsuarioInexistente, repositorio.preguntaDeSeguridad("nadie"))
        assertEquals(ResultadoPregunta.SinPregunta, repositorio.preguntaDeSeguridad("viejo"))
    }

    @Test
    fun `con la respuesta correcta se actualiza solo la contraseña`() = runBlocking<Unit> {
        val guardado = slot<Usuario>()
        coEvery { dao.buscarPorUsername("ale") } returns ale
        coEvery { dao.actualizar(capture(guardado)) } returns Unit

        val resultado = repositorio.recuperarClave("ale", "  AZUL ", "Nueva-Clave-123!")

        assertEquals(ResultadoRecuperacion.Exito, resultado)
        assertEquals(ale.copy(password = "Nueva-Clave-123!"), guardado.captured)
    }

    @Test
    fun `con una respuesta incorrecta no se cambia la contraseña`() = runBlocking<Unit> {
        coEvery { dao.buscarPorUsername("ale") } returns ale

        val resultado = repositorio.recuperarClave("ale", "rojo", "Nueva-Clave-123!")

        assertEquals(ResultadoRecuperacion.RespuestaIncorrecta, resultado)
        coVerify(exactly = 0) { dao.actualizar(any()) }
    }

    @Test
    fun `un usuario sin respuesta guardada no se puede recuperar`() = runBlocking<Unit> {
        coEvery { dao.buscarPorUsername("viejo") } returns ale.copy(username = "viejo", respuestaSeguridad = "")

        val resultado = repositorio.recuperarClave("viejo", "", "Nueva-Clave-123!")

        assertEquals(ResultadoRecuperacion.RespuestaIncorrecta, resultado)
        coVerify(exactly = 0) { dao.actualizar(any()) }
    }

    @Test
    fun `recuperar la clave de un usuario inexistente lo avisa`() = runBlocking<Unit> {
        coEvery { dao.buscarPorUsername("nadie") } returns null

        assertEquals(ResultadoRecuperacion.UsuarioInexistente, repositorio.recuperarClave("nadie", "azul", "Nueva-Clave-123!"))
    }

    // --- Modificación de perfil ---

    @Test
    fun `cambiar solo el nombre deja la contraseña igual`() = runBlocking<Unit> {
        val guardado = slot<Usuario>()
        coEvery { dao.buscarPorUsername("ale") } returns ale
        coEvery { dao.actualizar(capture(guardado)) } returns Unit

        val resultado = repositorio.actualizarPerfil("ale", "  Alejandra ", "", null)

        assertEquals(ResultadoPerfil.Exito(ale.copy(nombre = "Alejandra")), resultado)
        assertEquals("ale1", guardado.captured.password)
        assertEquals("Alejandra", guardado.captured.nombre)
    }

    @Test
    fun `cambiar la contraseña con la actual correcta la actualiza`() = runBlocking<Unit> {
        val guardado = slot<Usuario>()
        coEvery { dao.buscarPorUsername("ale") } returns ale
        coEvery { dao.actualizar(capture(guardado)) } returns Unit

        val resultado = repositorio.actualizarPerfil("ale", "Ale", "ale1", "Nueva-Clave-123!")

        assertEquals(ResultadoPerfil.Exito(ale.copy(password = "Nueva-Clave-123!")), resultado)
        assertEquals("Nueva-Clave-123!", guardado.captured.password)
    }

    @Test
    fun `con la contraseña actual incorrecta no se guarda nada`() = runBlocking<Unit> {
        coEvery { dao.buscarPorUsername("ale") } returns ale

        val resultado = repositorio.actualizarPerfil("ale", "Otro nombre", "equivocada", "Nueva-Clave-123!")

        assertEquals(ResultadoPerfil.ClaveActualIncorrecta, resultado)
        coVerify(exactly = 0) { dao.actualizar(any()) }
    }

    @Test
    fun `editar el perfil de una cuenta que ya no existe lo avisa`() = runBlocking<Unit> {
        coEvery { dao.buscarPorUsername("nadie") } returns null

        assertEquals(ResultadoPerfil.UsuarioInexistente, repositorio.actualizarPerfil("nadie", "X", "", null))
    }
}
