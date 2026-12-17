package com.example.apptiotec.validacion

// Reglas de validación en Kotlin puro: no conoce pantallas ni Compose.
// Cada función devuelve el mensaje de error, o null si el valor es válido.
object Validador {

    private val REGEX_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val REGEX_TELEFONO_CL = Regex("^(\\+?56)?9\\d{8}$") // móvil chileno: 9XXXXXXXX

    // --- Login ---
    fun usuario(valor: String): String? = when {
        valor.isBlank() -> "El usuario es obligatorio"
        valor.trim().length < 3 -> "Debe tener al menos 3 caracteres"
        else -> null
    }

    // En el login solo se exige que no esté vacía; las reglas de fortaleza son para crear una clave.
    fun claveLogin(valor: String): String? =
        if (valor.isEmpty()) "La contraseña es obligatoria" else null

    // --- Formulario de cuenta segura ---
    fun correo(valor: String): String? = when {
        valor.isBlank() -> "El correo es obligatorio"
        !REGEX_CORREO.matches(valor.trim()) -> "Ingresa un correo válido (ej: nombre@dominio.cl)"
        else -> null
    }

    fun clave(valor: String): String? = when {
        valor.isBlank() -> "La contraseña es obligatoria"
        valor.length < 12 -> "Debe tener al menos 12 caracteres (llevas ${valor.length})"
        valor.none { it.isUpperCase() } -> "Agrega al menos una letra mayúscula"
        valor.none { it.isDigit() } -> "Agrega al menos un número"
        valor.all { it.isLetterOrDigit() } -> "Agrega al menos un símbolo (ej: ! - _ #)"
        else -> null
    }

    fun confirmacion(clave: String, confirmacion: String): String? = when {
        confirmacion.isBlank() -> "Repite la contraseña"
        confirmacion != clave -> "Las contraseñas no coinciden"
        else -> null
    }

    fun telefono(valor: String): String? = when {
        valor.isBlank() -> "El teléfono es obligatorio"
        !REGEX_TELEFONO_CL.matches(valor.replace(" ", "")) -> "Ingresa un móvil válido (ej: 912345678)"
        else -> null
    }

    // --- Cuentas: registro, recuperación y perfil ---
    private val REGEX_USUARIO = Regex("^[A-Za-z0-9._-]+$")

    // Usuario de una cuenta nueva: las reglas del login más un conjunto de caracteres permitido.
    fun usuarioNuevo(valor: String): String? = usuario(valor)
        ?: if (!REGEX_USUARIO.matches(valor.trim())) "Solo letras, números, punto, guion y guion bajo" else null

    fun nombre(valor: String): String? = when {
        valor.isBlank() -> "El nombre es obligatorio"
        valor.trim().length < 2 -> "Debe tener al menos 2 caracteres"
        else -> null
    }

    fun respuestaSeguridad(valor: String): String? = when {
        valor.isBlank() -> "La respuesta es obligatoria"
        valor.trim().length < 3 -> "Debe tener al menos 3 caracteres"
        else -> null
    }

    // --- Panel de preguntas ---
    fun obligatorio(valor: String): String? =
        if (valor.isBlank()) "Este campo es obligatorio" else null

    // Debe haber al menos dos alternativas y la marcada como correcta debe tener texto.
    fun alternativas(opciones: List<String>, correcta: Int): String? = when {
        opciones.count { it.isNotBlank() } < 2 -> "Escribe al menos 2 alternativas"
        opciones.getOrNull(correcta).isNullOrBlank() -> "La alternativa marcada como correcta está vacía"
        else -> null
    }

    // Fortaleza de la contraseña de 0 a 4 (para la barra de color).
    fun fortaleza(clave: String): Int {
        var puntos = 0
        if (clave.length >= 12) puntos++
        if (clave.any { it.isUpperCase() } && clave.any { it.isLowerCase() }) puntos++
        if (clave.any { it.isDigit() }) puntos++
        if (clave.any { !it.isLetterOrDigit() }) puntos++
        return puntos
    }
}
