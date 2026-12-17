package com.example.apptiotec.ui

import com.example.apptiotec.ui.modulo.FormularioCuentaViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FormularioCuentaViewModelTest {

    @Test
    fun `no muestra errores hasta que el usuario toca un campo`() {
        val vm = FormularioCuentaViewModel()
        assertNull(vm.errorCorreo)
        assertNull(vm.errorClave)
        assertNull(vm.errorConfirmacion)
        assertNull(vm.errorTelefono)
    }

    @Test
    fun `al escribir valores invalidos aparecen los errores de cada campo`() {
        val vm = FormularioCuentaViewModel()
        vm.onCorreo("no-es-correo")
        vm.onClave("corta")
        vm.onConfirmacion("otra")
        vm.onTelefono("123")

        assertEquals("no-es-correo", vm.correo)
        assertNotNull(vm.errorCorreo)
        assertNotNull(vm.errorClave)
        assertNotNull(vm.errorConfirmacion)
        assertNotNull(vm.errorTelefono)
    }

    @Test
    fun `enviar con el formulario vacio devuelve false y deja visibles los errores`() {
        val vm = FormularioCuentaViewModel()

        assertFalse(vm.enviar())
        assertNotNull(vm.errorCorreo)
        assertNotNull(vm.errorTelefono)
    }

    @Test
    fun `enviar con datos validos devuelve true`() {
        val vm = FormularioCuentaViewModel()
        vm.onCorreo("ana@correo.cl")
        vm.onClave("Tr3n-Azul-Cafe!")
        vm.onConfirmacion("Tr3n-Azul-Cafe!")
        vm.onTelefono("912345678")

        assertTrue(vm.enviar())
        assertTrue(vm.fortaleza > 0)
    }
}
