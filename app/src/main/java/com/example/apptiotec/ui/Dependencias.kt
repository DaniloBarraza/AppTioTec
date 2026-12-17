package com.example.apptiotec.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.apptiotec.data.AppDatabase
import com.example.apptiotec.data.UsuarioRepository

// Arma el repositorio de usuarios con la base de datos Room. Lo usan las pantallas de cuenta
// (registro, recuperación y perfil) para crear su ViewModel.
@Composable
fun rememberUsuarioRepository(): UsuarioRepository {
    val contexto = LocalContext.current.applicationContext
    return remember { UsuarioRepository(AppDatabase.getInstance(contexto).usuarioDao()) }
}
