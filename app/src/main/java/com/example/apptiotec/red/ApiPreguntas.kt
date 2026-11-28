package com.example.apptiotec.red

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// 10.0.2.2 es "el computador" visto desde el emulador.
// En un teléfono real, cambiar por la IP del computador en la red Wi-Fi.
const val URL_API = "http://10.0.2.2:8080/"

// DTO = los datos tal como viajan en JSON (mismos nombres que en el backend).
data class PreguntaDto(
    val id: String,
    val moduloId: String,
    val texto: String,
    val opciones: List<String>
)

data class RespuestaDto(val usuario: String, val preguntaId: String, val alternativa: Int)

data class ResultadoDto(val id: String, val correcta: Boolean, val explicacion: String)

// Panel de administración: la pregunta completa, con la respuesta correcta.
data class PreguntaAdminDto(
    val id: String,
    val moduloId: String,
    val texto: String,
    val opciones: List<String>,
    val correcta: Int,
    val explicacion: String
)

// Lo que se envía para crear o editar (el id lo pone el servidor).
data class PreguntaDatos(
    val moduloId: String,
    val texto: String,
    val opciones: List<String>,
    val correcta: Int,
    val explicacion: String
)

// Retrofit genera el código que llama a cada endpoint a partir de esta interfaz.
interface ApiPreguntas {

    @GET("api/preguntas/{moduloId}")
    suspend fun pregunta(@Path("moduloId") moduloId: String): PreguntaDto

    @POST("api/respuestas")
    suspend fun responder(@Body respuesta: RespuestaDto): ResultadoDto

    // --- Administración de preguntas ---
    @GET("api/preguntas")
    suspend fun listar(): List<PreguntaAdminDto>

    @POST("api/preguntas")
    suspend fun crear(@Body datos: PreguntaDatos): PreguntaAdminDto

    @PUT("api/preguntas/{id}")
    suspend fun actualizar(@Path("id") id: String, @Body datos: PreguntaDatos): PreguntaAdminDto

    @DELETE("api/preguntas/{id}")
    suspend fun eliminar(@Path("id") id: String): Response<Unit>

    companion object {
        // "lazy": se crea una sola vez, la primera vez que se usa.
        val instancia: ApiPreguntas by lazy {
            Retrofit.Builder()
                .baseUrl(URL_API)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiPreguntas::class.java)
        }
    }
}
