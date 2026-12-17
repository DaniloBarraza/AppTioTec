package com.example.apptiotec.rol

import com.example.apptiotec.data.Usuario

// Un Rol define QUÉ puede hacer un usuario. Es una clase base (sealed = sus hijas están todas aquí).
// Por defecto no permite nada (mínimo privilegio); cada rol hijo "sobrescribe" (override)
// solo los permisos que le corresponden. Esa es la herencia y el polimorfismo del proyecto:
// el resto de la app pregunta "rol.puedeVerPanel" sin saber de qué rol concreto se trata.
sealed class Rol(val clave: String, val nombre: String) {

    open val puedeResponder: Boolean = false
    open val puedeVerPanel: Boolean = false
    open val puedeGestionarPreguntas: Boolean = false
    open val puedeVerAvanceDeTodos: Boolean = false
    open val puedeReiniciarProgreso: Boolean = false

    // Todo el curso, todo el panel.
    data object Admin : Rol("admin", "Administrador") {
        override val puedeResponder = true
        override val puedeVerPanel = true
        override val puedeGestionarPreguntas = true
        override val puedeVerAvanceDeTodos = true
        override val puedeReiniciarProgreso = true
    }

    // Gestiona preguntas y ve el avance de todos, pero no puede reiniciarlo.
    data object Instructor : Rol("instructor", "Instructor") {
        override val puedeResponder = true
        override val puedeVerPanel = true
        override val puedeGestionarPreguntas = true
        override val puedeVerAvanceDeTodos = true
    }

    // Hace el curso y responde las preguntas.
    data object Estudiante : Rol("estudiante", "Estudiante") {
        override val puedeResponder = true
    }

    // Solo lectura: ve el contenido, pero no responde ni guarda avance.
    data object Visualizador : Rol("visualizador", "Visualizador")

    companion object {
        // "by lazy": la lista se arma al usarla por primera vez. Si se armara al cargar la clase,
        // los roles hijos podrían quedar en null según cuál se use primero.
        val todos: List<Rol> by lazy { listOf(Admin, Instructor, Estudiante, Visualizador) }

        // Un perfil desconocido recibe el rol con menos permisos.
        fun desde(clave: String?): Rol = todos.firstOrNull { it.clave == clave } ?: Visualizador
    }
}

// El usuario guarda su perfil como texto en Room; esta propiedad lo convierte al Rol.
val Usuario.rol: Rol get() = Rol.desde(perfil)
