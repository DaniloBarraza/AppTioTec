package com.example.apptiotec.validacion

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas JUnit de las reglas de las cuentas (registro, recuperación y perfil).
class ValidadorCuentasTest {

    @Test
    fun usuarioNuevoSoloAceptaCaracteresPermitidos() {
        assertNotNull(Validador.usuarioNuevo(""))
        assertNotNull(Validador.usuarioNuevo("ab"))
        assertNotNull(Validador.usuarioNuevo("ana torres"))
        assertNotNull(Validador.usuarioNuevo("ana@torres"))
        assertNull(Validador.usuarioNuevo("ana.torres_1"))
    }

    @Test
    fun nombreExigeDosCaracteres() {
        assertNotNull(Validador.nombre(" "))
        assertNotNull(Validador.nombre("A"))
        assertNull(Validador.nombre("Ana"))
    }

    @Test
    fun respuestaDeSeguridadExigeTresCaracteres() {
        assertNotNull(Validador.respuestaSeguridad(""))
        assertNotNull(Validador.respuestaSeguridad("ab"))
        assertNull(Validador.respuestaSeguridad("azul"))
    }
}
