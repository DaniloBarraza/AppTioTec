package com.example.apptiotec.red

import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiExterna {

    // Consulta por prefijo SHA-1 (k-Anonimato): devuelve texto plano con sufijos y conteos
    @GET("range/{prefijo}")
    suspend fun buscarHash(@Path("prefijo") prefijo: String): ResponseBody

    companion object {
        val instancia: ApiExterna by lazy {
            Retrofit.Builder()
                .baseUrl("https://api.pwnedpasswords.com/")
                .build()
                .create(ApiExterna::class.java)
        }
    }
}