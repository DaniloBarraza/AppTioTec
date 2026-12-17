package com.example.apptiotec.rol

import com.example.apptiotec.data.Usuario
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

// Pruebas de los 4 roles: cada uno hereda de Rol y redefine sus permisos.
class RolTest {

    @Test
    fun `hay cuatro roles con claves distintas`() {
        assertEquals(4, Rol.todos.size)
        assertEquals(4, Rol.todos.map { it.clave }.toSet().size)
    }

    @Test
    fun `el admin puede todo`() {
        val rol = Rol.Admin
        assertTrue(rol.puedeResponder && rol.puedeVerPanel && rol.puedeGestionarPreguntas)
        assertTrue(rol.puedeVerAvanceDeTodos && rol.puedeReiniciarProgreso)
    }

    @Test
    fun `el instructor gestiona preguntas pero no reinicia el progreso`() {
        val rol = Rol.Instructor
        assertTrue(rol.puedeVerPanel && rol.puedeGestionarPreguntas && rol.puedeVerAvanceDeTodos)
        assertFalse(rol.puedeReiniciarProgreso)
    }

    @Test
    fun `el estudiante responde pero no ve el panel`() {
        val rol = Rol.Estudiante
        assertTrue(rol.puedeResponder)
        assertFalse(rol.puedeVerPanel || rol.puedeGestionarPreguntas || rol.puedeReiniciarProgreso)
    }

    @Test
    fun `el visualizador no puede hacer nada`() {
        val rol = Rol.Visualizador
        assertFalse(rol.puedeResponder)
        assertFalse(rol.puedeVerPanel || rol.puedeGestionarPreguntas)
        assertFalse(rol.puedeVerAvanceDeTodos || rol.puedeReiniciarProgreso)
    }

    @Test
    fun `solo admin e instructor entran al panel`() {
        val conPanel = Rol.todos.filter { it.puedeVerPanel }
        assertEquals(listOf(Rol.Admin, Rol.Instructor), conPanel)
    }

    @Test
    fun `un perfil desconocido recibe el rol con menos permisos`() {
        assertSame(Rol.Visualizador, Rol.desde("inventado"))
        assertSame(Rol.Visualizador, Rol.desde(null))
    }

    @Test
    fun `el perfil guardado en el usuario se convierte en su rol`() {
        assertSame(Rol.Instructor, Usuario(1, "ines", "clave", "instructor").rol)
        assertSame(Rol.Estudiante, Usuario(2, "eva", "clave", "estudiante").rol)
    }
}
