package com.example.apptiotec.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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

    // Busca por nombre de usuario sin distinguir mayúsculas (así "Ana" y "ana" no se duplican).
    @Query("SELECT * FROM usuarios WHERE username = :username COLLATE NOCASE LIMIT 1")
    suspend fun buscarPorUsername(username: String): Usuario?

    // Registro: guarda un usuario nuevo y devuelve el id que Room le asignó.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: Usuario): Long

    // Recuperación de clave y modificación de perfil: reescribe la fila con el mismo id.
    @Update
    suspend fun actualizar(usuario: Usuario)
}
