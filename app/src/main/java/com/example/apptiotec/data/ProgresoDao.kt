package com.example.apptiotec.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgresoDao {

    // REPLACE: si ya existía la fila (mismo usuario y página), se sobrescribe.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(progreso: Progreso)

    // Flow = "flujo" de datos: cada vez que la tabla cambia, emite la lista nueva automáticamente.
    // Así la pantalla se actualiza sola cuando guardamos el progreso.
    @Query("SELECT * FROM progreso WHERE usuarioId = :usuarioId")
    fun observar(usuarioId: Int): Flow<List<Progreso>>

    // Para el panel de administración: páginas completadas por cada usuario.
    @Query("SELECT usuarioId, COUNT(*) AS completadas FROM progreso WHERE correcta = 1 GROUP BY usuarioId")
    fun conteoPorUsuario(): Flow<List<ConteoUsuario>>

    // Reinicia el avance de un usuario (botón del admin).
    @Query("DELETE FROM progreso WHERE usuarioId = :usuarioId")
    suspend fun reiniciar(usuarioId: Int)
}
