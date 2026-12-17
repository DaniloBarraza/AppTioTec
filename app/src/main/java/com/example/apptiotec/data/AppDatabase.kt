package com.example.apptiotec.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// La base de datos: lista las tablas (entities) y expone los DAO.
@Database(entities = [Usuario::class, Progreso::class], version = 4, exportSchema = false)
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
                    // Migraciones: actualizan una BD ya creada sin borrar a los usuarios existentes.
                    .addMigrations(MIGRACION_2_4, MIGRACION_3_4)
                    // Si falta una migración, se borra y recrea la BD.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(UsuariosIniciales)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

// Un usuario de prueba por cada rol.
private class UsuarioDePrueba(val username: String, val clave: String, val perfil: String, val nombre: String)

private val USUARIOS_DE_PRUEBA = listOf(
    UsuarioDePrueba("admin", "admin123", "admin", "Administrador"),
    UsuarioDePrueba("instructor", "inst123", "instructor", "Instructor"),
    UsuarioDePrueba("estudiante", "estu123", "estudiante", "Estudiante"),
    UsuarioDePrueba("ale", "ale1", "visualizador", "Ale")
)

// Respuesta de seguridad de todos los usuarios de prueba.
private const val RESPUESTA_DE_PRUEBA = "azul"

// Agrega el usuario solo si ese nombre de usuario todavía no existe.
private fun SupportSQLiteDatabase.insertarUsuariosDePrueba() {
    USUARIOS_DE_PRUEBA.forEach { u ->
        execSQL(
            "INSERT INTO usuarios (username, password, perfil, nombre, preguntaSeguridad, respuestaSeguridad) " +
                "SELECT ?, ?, ?, ?, ?, ? " +
                "WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE username = ?)",
            arrayOf<Any?>(
                u.username, u.clave, u.perfil, u.nombre,
                PreguntasSeguridad.deLosUsuariosDePrueba, RESPUESTA_DE_PRUEBA, u.username
            )
        )
    }
}

// Agrega las columnas nuevas de la tabla usuarios y completa los datos de los que ya existían.
private fun SupportSQLiteDatabase.agregarDatosDePerfil() {
    execSQL("ALTER TABLE usuarios ADD COLUMN nombre TEXT NOT NULL DEFAULT ''")
    execSQL("ALTER TABLE usuarios ADD COLUMN preguntaSeguridad TEXT NOT NULL DEFAULT ''")
    execSQL("ALTER TABLE usuarios ADD COLUMN respuestaSeguridad TEXT NOT NULL DEFAULT ''")
    // Los usuarios anteriores toman su nombre de usuario como nombre.
    execSQL("UPDATE usuarios SET nombre = username WHERE nombre = ''")
    USUARIOS_DE_PRUEBA.forEach { u ->
        execSQL(
            "UPDATE usuarios SET nombre = ? WHERE username = ? AND nombre = username",
            arrayOf<Any?>(u.nombre, u.username)
        )
    }
    // Los usuarios de prueba reciben su pregunta y respuesta de seguridad.
    execSQL(
        "UPDATE usuarios SET preguntaSeguridad = ?, respuestaSeguridad = ? " +
            "WHERE preguntaSeguridad = '' AND username IN ('admin', 'instructor', 'estudiante', 'ale')",
        arrayOf<Any?>(PreguntasSeguridad.deLosUsuariosDePrueba, RESPUESTA_DE_PRUEBA)
    )
}

// Desde la versión 3 (ya tiene los 4 roles): solo faltan las columnas nuevas.
private val MIGRACION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) = db.agregarDatosDePerfil()
}

// Desde la versión 2 (solo admin y ale): columnas nuevas y usuarios de los otros roles.
private val MIGRACION_2_4 = object : Migration(2, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.agregarDatosDePerfil()
        db.insertarUsuariosDePrueba()
    }
}

// Se ejecuta UNA sola vez, cuando el archivo de la BD se crea por primera vez.
private object UsuariosIniciales : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) = db.insertarUsuariosDePrueba()
}
