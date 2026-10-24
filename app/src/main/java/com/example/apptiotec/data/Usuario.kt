package com.example.apptiotec.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// @Entity = esta clase es una TABLA. Cada propiedad es una columna
// y cada objeto Usuario es una fila
@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Int = 0, // Room asigna 1, 2, 3...
    val username: String,
    val password: String,
    val perfil: String
)
