package com.example.apptiotec.validacion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas JUnit de las reglas de los formularios.
class ValidadorTest {

    @Test
    fun usuarioExigeTresCaracteres() {
        assertNotNull(Validador.usuario(""))
        assertNotNull(Validador.usuario("al"))
        assertNull(Validador.usuario("ale"))
    }

    @Test
    fun correoConFormatoValido() {
        assertNotNull(Validador.correo("nombre@"))
        assertNull(Validador.correo("nombre@dominio.cl"))
    }

    @Test
    fun claveFuerte() {
        assertNotNull(Validador.clave("Corta1!"))
        assertNotNull(Validador.clave("sinmayuscula1!"))
        assertNotNull(Validador.clave("SinNumeroAqui!"))
        assertNotNull(Validador.clave("SinSimbolo1234"))
        assertNull(Validador.clave("Tr3n-Azul-Cafe!"))
    }

    @Test
    fun confirmacionDebeCoincidir() {
        assertNotNull(Validador.confirmacion("abc", "abd"))
        assertNull(Validador.confirmacion("abc", "abc"))
    }

    @Test
    fun telefonoMovilChileno() {
        assertNotNull(Validador.telefono("12345"))
        assertNull(Validador.telefono("+56 9 1234 5678"))
    }

    @Test
    fun alternativasDeUnaPregunta() {
        assertNotNull(Validador.alternativas(listOf("a", "", "", ""), 0))
        assertNotNull(Validador.alternativas(listOf("a", "b", "", ""), 2))
        assertNull(Validador.alternativas(listOf("a", "b", "", ""), 1))
    }

    @Test
    fun fortalezaVaDeCeroACuatro() {
        assertEquals(0, Validador.fortaleza(""))
        assertEquals(4, Validador.fortaleza("Tr3n-Azul-Cafe!"))
    }
}
