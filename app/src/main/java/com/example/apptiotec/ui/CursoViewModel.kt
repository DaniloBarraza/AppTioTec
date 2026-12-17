package com.example.apptiotec.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.apptiotec.data.AppDatabase
import com.example.apptiotec.data.ConteoUsuario
import com.example.apptiotec.data.Progreso
import com.example.apptiotec.data.Usuario
import com.example.apptiotec.rol.Rol
import com.example.apptiotec.rol.rol
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ViewModel compartido por todas las pantallas del curso: sabe quién inició sesión
// y cuál es su progreso. Se crea una sola vez en MainActivity.
@OptIn(ExperimentalCoroutinesApi::class)
class CursoViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val progresoDao = db.progresoDao()
    private val usuarioDao = db.usuarioDao()

    // StateFlow = estado que se puede observar; las pantallas se redibujan cuando cambia.
    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario

    // Progreso del usuario actual. flatMapLatest: cada vez que cambia el usuario,
    // se "cambia de canal" y se observa el progreso del nuevo usuario en la BD.
    val progreso: StateFlow<List<Progreso>> = _usuario
        .flatMapLatest { u -> if (u == null) flowOf(emptyList()) else progresoDao.observar(u.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Para el panel del admin: cada usuario junto con sus páginas completadas.
    val resumenUsuarios: StateFlow<List<Pair<Usuario, Int>>> = combine(
        usuarioDao.listar(),
        progresoDao.conteoPorUsuario()
    ) { usuarios, conteos: List<ConteoUsuario> ->
        usuarios.map { u -> u to (conteos.firstOrNull { it.usuarioId == u.id }?.completadas ?: 0) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Rol del usuario actual. Las pantallas preguntan por permisos (rol.puedeVerPanel, etc.).
    // Sin sesión se asume el rol con menos permisos.
    val rol: Rol get() = _usuario.value?.rol ?: Rol.Visualizador

    fun iniciarSesion(usuario: Usuario) {
        _usuario.value = usuario
    }

    // Tras editar el perfil: la sesión sigue abierta, pero con los datos nuevos del mismo usuario.
    fun actualizarSesion(usuario: Usuario) {
        if (_usuario.value?.id == usuario.id) _usuario.value = usuario
    }

    fun cerrarSesion() {
        _usuario.value = null
    }

    // Guarda en la BD que el usuario pasó por una página (o respondió un quiz bien/mal).
    // Los roles de solo lectura no guardan avance.
    fun registrar(paginaId: String, correcta: Boolean = true) {
        val u = _usuario.value ?: return
        if (!rol.puedeResponder) return
        viewModelScope.launch {
            progresoDao.guardar(Progreso(u.id, paginaId, correcta))
        }
    }

    // Solo para quien tenga el permiso (admin): borra el avance de un usuario.
    fun reiniciarProgreso(usuarioId: Int) {
        if (!rol.puedeReiniciarProgreso) return
        viewModelScope.launch { progresoDao.reiniciar(usuarioId) }
    }
}
