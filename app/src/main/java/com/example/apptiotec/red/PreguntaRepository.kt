package com.example.apptiotec.red

import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

// Intermediario entre la app y la API: convierte las fallas en mensajes para el usuario.
class PreguntaRepository(private val api: ApiPreguntas = ApiPreguntas.instancia) {

    suspend fun obtener(moduloId: String): Result<PreguntaDto> =
        llamar { api.pregunta(moduloId) }

    suspend fun responder(usuario: String, preguntaId: String, alternativa: Int): Result<ResultadoDto> =
        llamar { api.responder(RespuestaDto(usuario, preguntaId, alternativa)) }

    private suspend fun <T> llamar(bloque: suspend () -> T): Result<T> =
        try {
            Result.success(bloque())
        } catch (e: CancellationException) {
            throw e // se salió de la pantalla: no es un error
        } catch (e: HttpException) {
            Result.failure(Exception("El servidor respondió con un error (${e.code()})."))
        } catch (e: Exception) {
            Result.failure(Exception("No se pudo conectar con el servidor. Revisa que esté encendido."))
        }
}
