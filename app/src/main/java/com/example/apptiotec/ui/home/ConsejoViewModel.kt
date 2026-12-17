package com.example.apptiotec.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apptiotec.red.ApiExterna
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class EstadoConsejo(
    val clavePrueba: String = "",
    val cargando: Boolean = false,
    val apariciones: Int? = null,
    val error: String? = null
)

class ConsejoViewModel(
    private val api: ApiExterna = ApiExterna.instancia
) : ViewModel() {

    var estado by mutableStateOf(EstadoConsejo())
        private set

    fun onClaveChange(valor: String) {
        estado = estado.copy(clavePrueba = valor, apariciones = null, error = null)
    }

    fun verificar() {
        val clave = estado.clavePrueba
        if (clave.isBlank() || estado.cargando) return

        estado = estado.copy(cargando = true, apariciones = null, error = null)
        viewModelScope.launch {
            try {
                // 1. Calculamos el hash SHA-1 en mayúsculas (40 caracteres)
                val hash = sha1(clave)
                val prefijo = hash.substring(0, 5)
                val sufijo = hash.substring(5)

                // 2. Enviamos solo los primeros 5 caracteres a la API externa
                val cuerpo = withContext(Dispatchers.IO) {
                    api.buscarHash(prefijo).string()
                }

                // 3. Buscamos localmente si el resto del hash está en la lista filtrada
                val encontrada = cuerpo.lineSequence()
                    .map { it.split(":") }
                    .firstOrNull { it.size == 2 && it[0].equals(sufijo, ignoreCase = true) }

                val total = encontrada?.get(1)?.trim()?.toIntOrNull() ?: 0
                estado = estado.copy(cargando = false, apariciones = total)
            } catch (e: Exception) {
                estado = estado.copy(
                    cargando = false,
                    error = "Sin conexión a internet para consultar filtraciones."
                )
            }
        }
    }

    private fun sha1(texto: String): String {
        val bytes = MessageDigest.getInstance("SHA-1").digest(texto.toByteArray())
        return bytes.joinToString("") { "%02X".format(it) }
    }
}