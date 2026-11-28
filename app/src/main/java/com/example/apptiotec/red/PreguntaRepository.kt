package com.example.apptiotec.red

import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

// El módulo no tiene pregunta (por ejemplo, el administrador la borró).
class SinPregunta : Exception("Este módulo no tiene pregunta por ahora.")

// Intermediario entre la app y la API: convierte las fallas en mensajes para el usuario.
class PreguntaRepository(private val api: ApiPreguntas = ApiPreguntas.instancia) {

    suspend fun obtener(moduloId: String): Result<PreguntaDto> =
        llamar {
            try {
                api.pregunta(moduloId)
            } catch (e: HttpException) {
                if (e.code() == 404) throw SinPregunta() else throw e
            }
        }

    suspend fun listar(): Result<List<PreguntaAdminDto>> = llamar { api.listar() }

    // Sin id crea una pregunta nueva; con id edita la existente.
    suspend fun guardar(id: String?, datos: PreguntaDatos): Result<Unit> =
        llamar {
            if (id == null) api.crear(datos) else api.actualizar(id, datos)
            Unit
        }

    suspend fun eliminar(id: String): Result<Unit> =
        llamar {
            val respuesta = api.eliminar(id)
            if (!respuesta.isSuccessful) throw HttpException(respuesta)
        }

    suspend fun responder(usuario: String, preguntaId: String, alternativa: Int): Result<ResultadoDto> =
        llamar { api.responder(RespuestaDto(usuario, preguntaId, alternativa)) }

    private suspend fun <T> llamar(bloque: suspend () -> T): Result<T> =
        try {
            Result.success(bloque())
        } catch (e: CancellationException) {
            throw e // se salió de la pantalla: no es un error
        } catch (e: SinPregunta) {
            Result.failure(e)
        } catch (e: HttpException) {
            Result.failure(Exception("El servidor respondió con un error (${e.code()})."))
        } catch (e: Exception) {
            Result.failure(Exception("No se pudo conectar con el servidor. Revisa que esté encendido."))
        }
}
