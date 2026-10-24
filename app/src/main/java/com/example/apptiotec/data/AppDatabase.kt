package com.example.apptiotec.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

// La base de datos: lista las tablas (entities) y expone los DAO.
@Database(entities = [Usuario::class, Progreso::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun progresoDao(): ProgresoDao

    companion object {
        // Singleton: una sola instancia para toda la app.
        @Volatile // esto es para reflejar los cambios entre diferentes subprocesos
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) { // synchronized garantiza que si dos hilos intentan crear la BD a la vez, entre solo uno
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext, //usa el contexto de toda la app y no el de una pantalla, para no mantener viva una pantalla en memoria
                    AppDatabase::class.java,
                    "apptiotec.db"
                )
                    // Al cambiar la versión, se borra y recrea la BD.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(UsuariosIniciales)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

// Se ejecuta UNA sola vez, cuando el archivo de la BD se crea por primera vez.
// Aquí insertamos los dos usuarios de prueba.
private object UsuariosIniciales : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        db.execSQL("INSERT INTO usuarios (username, password, perfil) VALUES ('admin', 'admin123', 'admin')")
        db.execSQL("INSERT INTO usuarios (username, password, perfil) VALUES ('ale', 'ale1', 'visualizador')")
    }
}
