package com.example.apptiotec.data

import com.example.apptiotec.rol.Rol

// Resultado de intentar crear una cuenta.
sealed interface ResultadoRegistro {
    data object Exito : ResultadoRegistro
    data object UsuarioExistente : ResultadoRegistro
}

// Resultado de pedir la pregunta de seguridad de un usuario (primer paso de la recuperación).
sealed interface ResultadoPregunta {
    data class Encontrada(val pregunta: String) : ResultadoPregunta
    data object UsuarioInexistente : ResultadoPregunta
    data object SinPregunta : ResultadoPregunta
}

// Resultado de intentar cambiar la contraseña respondiendo la pregunta de seguridad.
sealed interface ResultadoRecuperacion {
    data object Exito : ResultadoRecuperacion
    data object UsuarioInexistente : ResultadoRecuperacion
    data object RespuestaIncorrecta : ResultadoRecuperacion
}

// Resultado de guardar los cambios del perfil.
sealed interface ResultadoPerfil {
    data class Exito(val usuario: Usuario) : ResultadoPerfil
    data object ClaveActualIncorrecta : ResultadoPerfil
    data object UsuarioInexistente : ResultadoPerfil
}

// La respuesta de seguridad se compara sin importar mayúsculas ni espacios sobrantes.
fun normalizarRespuesta(texto: String): String = texto.trim().lowercase()

// Intermediario entre las pantallas de cuenta y la tabla de usuarios (Room).
// Recibe el DAO por constructor para poder probarlo con un DAO falso.
class UsuarioRepository(private val dao: UsuarioDao) {

    // Crea una cuenta nueva con el rol de estudiante, salvo que el nombre de usuario ya exista.
    suspend fun registrar(
        username: String,
        clave: String,
        nombre: String,
        preguntaSeguridad: String,
        respuestaSeguridad: String
    ): ResultadoRegistro {
        if (dao.buscarPorUsername(username.trim()) != null) return ResultadoRegistro.UsuarioExistente
        dao.insertar(
            Usuario(
                username = username.trim(),
                password = clave,
                perfil = Rol.Estudiante.clave,
                nombre = nombre.trim(),
                preguntaSeguridad = preguntaSeguridad,
                respuestaSeguridad = normalizarRespuesta(respuestaSeguridad)
            )
        )
        return ResultadoRegistro.Exito
    }

    // Recuperación, paso 1: busca al usuario y devuelve la pregunta que eligió al registrarse.
    suspend fun preguntaDeSeguridad(username: String): ResultadoPregunta {
        val usuario = dao.buscarPorUsername(username.trim()) ?: return ResultadoPregunta.UsuarioInexistente
        return if (usuario.preguntaSeguridad.isBlank()) ResultadoPregunta.SinPregunta
        else ResultadoPregunta.Encontrada(usuario.preguntaSeguridad)
    }

    // Recuperación, paso 2: si la respuesta coincide con la guardada, actualiza la contraseña.
    suspend fun recuperarClave(username: String, respuesta: String, nuevaClave: String): ResultadoRecuperacion {
        val usuario = dao.buscarPorUsername(username.trim()) ?: return ResultadoRecuperacion.UsuarioInexistente
        val guardada = normalizarRespuesta(usuario.respuestaSeguridad)
        if (guardada.isEmpty() || normalizarRespuesta(respuesta) != guardada) {
            return ResultadoRecuperacion.RespuestaIncorrecta
        }
        dao.actualizar(usuario.copy(password = nuevaClave))
        return ResultadoRecuperacion.Exito
    }

    // Perfil: cambia el nombre y, si se entrega una clave nueva, también la contraseña
    // (solo si la clave actual es correcta). Devuelve el usuario ya actualizado.
    suspend fun actualizarPerfil(
        username: String,
        nombre: String,
        claveActual: String,
        claveNueva: String?
    ): ResultadoPerfil {
        val usuario = dao.buscarPorUsername(username) ?: return ResultadoPerfil.UsuarioInexistente
        if (claveNueva != null && claveActual != usuario.password) return ResultadoPerfil.ClaveActualIncorrecta
        val actualizado = usuario.copy(nombre = nombre.trim(), password = claveNueva ?: usuario.password)
        dao.actualizar(actualizado)
        return ResultadoPerfil.Exito(actualizado)
    }
}
