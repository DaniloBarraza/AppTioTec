package com.example.apptiotec.data

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// DAO (Data Access Object) = las operaciones permitidas sobre la tabla.
@Dao
interface UsuarioDao {

    // "suspend" = se ejecuta fuera del hilo principal, para no congelar la pantalla.
    // Devuelve el usuario si usuario y clave coinciden, o null si no existe.
    @Query("SELECT * FROM usuarios WHERE username = :username AND password = :password LIMIT 1")
    suspend fun login(username: String, password: String): Usuario?

    // Lista de todos los usuarios (la usa el panel de administración).
    @Query("SELECT * FROM usuarios ORDER BY id")
    fun listar(): Flow<List<Usuario>>
}
