package com.example.apptiotec.curso

import com.example.apptiotec.data.Progreso

// ---- Modelo del curso ----
// "sealed interface" = una lista cerrada de tipos de página posibles.
// Cada módulo es una lista de páginas, y cada página es una de estas 4 cosas:
sealed interface Pagina {
    // Diapositiva de texto
    data class Slide(val titulo: String, val texto: String, val emoji: String) : Pagina

    // Video (se abre en el navegador / YouTube)
    data class Video(val titulo: String, val descripcion: String, val url: String) : Pagina

    // Pregunta de alternativas. "correcta" es el índice (0, 1, 2...) de la opción buena.
    data class Quiz(
        val pregunta: String,
        val opciones: List<String>,
        val correcta: Int,
        val explicacion: String
    ) : Pagina

    // Formulario práctico con campos validados (configurar una cuenta de prueba segura).
    data class Formulario(val titulo: String, val instruccion: String) : Pagina

    // Ejercicio práctico: una lista de pasos que el usuario va marcando.
    data class Ejercicio(val titulo: String, val instruccion: String, val pasos: List<String>) : Pagina
}

data class Modulo(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val emoji: String,
    val paginas: List<Pagina>
) {
    // Identificador único de cada página, el mismo que se guarda en la BD (tabla progreso).
    fun idPagina(indice: Int) = "${id}_$indice"
}

// ---- Cálculo de avance (a partir de lo guardado en la BD) ----

// Páginas completadas de un módulo. Una página cuenta si existe su fila con correcta = true.
fun Modulo.completadas(progreso: List<Progreso>): Int {
    val hechas = progreso.filter { it.correcta }.map { it.paginaId }.toSet()
    return paginas.indices.count { idPagina(it) in hechas }
}

// Avance del módulo entre 0f y 1f.
fun Modulo.avance(progreso: List<Progreso>): Float =
    if (paginas.isEmpty()) 0f else completadas(progreso).toFloat() / paginas.size

fun Modulo.terminado(progreso: List<Progreso>) = completadas(progreso) == paginas.size

// Un módulo se desbloquea cuando el anterior está terminado (el primero siempre está libre).
fun List<Modulo>.desbloqueado(indice: Int, progreso: List<Progreso>): Boolean =
    indice == 0 || this[indice - 1].terminado(progreso)

// ---- Contenido ----

object CursoContenido {

    val modulos: List<Modulo> = listOf(
        Modulo(
            id = "respaldos",
            titulo = "Respaldos",
            descripcion = "Protege tu información antes de perderla",
            emoji = "💾",
            paginas = listOf(
                Pagina.Slide(
                    "¿Qué es un respaldo?",
                    "Un respaldo (backup) es una copia de tus archivos importantes guardada en otro lugar. " +
                        "Si pierdes el teléfono, se daña o te infectas con un virus, puedes recuperar todo.",
                    "💾"
                ),
                Pagina.Slide(
                    "La regla 3-2-1",
                    "Mantén 3 copias de tus datos, en 2 tipos de almacenamiento distintos (por ejemplo, " +
                        "teléfono y nube) y 1 copia fuera de casa. Así un solo accidente no te deja sin nada.",
                    "🔢"
                ),
                Pagina.Video(
                    "Cómo hacer un respaldo",
                    "Video corto con los pasos para respaldar fotos y archivos.",
                    "https://www.youtube.com/results?search_query=como+hacer+respaldo+de+fotos+y+archivos+en+el+celular"
                ),
                Pagina.Quiz(
                    "¿Cuál es la mejor práctica de respaldo?",
                    listOf(
                        "Guardar todo solo en el teléfono",
                        "Tener copias en la nube y en un disco externo",
                        "Respaldar una vez al año",
                        "Enviarme los archivos por correo cada tanto"
                    ),
                    1,
                    "Tener copias en más de un lugar (nube + disco externo) evita perderlo todo por un solo fallo."
                ),
                Pagina.Quiz(
                    "¿Cada cuánto conviene respaldar tus archivos importantes?",
                    listOf("Nunca, no es necesario", "Solo cuando cambio de teléfono", "De forma periódica y automática"),
                    2,
                    "Lo ideal es automatizarlo (por ejemplo, semanal) para no depender de acordarte."
                ),
                Pagina.Ejercicio(
                    "Ejercicio: planifica tu respaldo",
                    "Sobre un dispositivo de prueba, marca cada paso a medida que lo realices.",
                    listOf(
                        "Identifiqué qué archivos son importantes (fotos, documentos)",
                        "Elegí un lugar de respaldo (nube o disco externo)",
                        "Activé el respaldo automático",
                        "Comprobé que puedo abrir un archivo respaldado"
                    )
                )
            )
        ),
        Modulo(
            id = "actualizaciones",
            titulo = "Actualizaciones",
            descripcion = "Mantén tus dispositivos al día",
            emoji = "🔄",
            paginas = listOf(
                Pagina.Slide(
                    "¿Por qué actualizar?",
                    "Las actualizaciones no solo traen novedades: corrigen fallas de seguridad que los " +
                        "atacantes conocen y aprovechan. Un equipo desactualizado es una puerta abierta.",
                    "🔄"
                ),
                Pagina.Slide(
                    "Qué mantener al día",
                    "Sistema operativo (Android, Windows), aplicaciones, navegador y antivirus. " +
                        "Activa las actualizaciones automáticas siempre que sea posible.",
                    "📱"
                ),
                Pagina.Video(
                    "Actualiza tu celular y tus apps",
                    "Cómo buscar e instalar actualizaciones paso a paso.",
                    "https://www.youtube.com/results?search_query=como+actualizar+android+y+aplicaciones"
                ),
                Pagina.Quiz(
                    "Tu teléfono muestra un aviso de actualización. ¿Qué haces?",
                    listOf(
                        "Lo ignoro, así funciona bien",
                        "Lo instalo cuando tengo Wi-Fi y batería",
                        "Lo desinstalo",
                        "Espero un año por si falla"
                    ),
                    1,
                    "Instalarla pronto cierra vulnerabilidades. Mejor con Wi-Fi y batería suficiente."
                ),
                Pagina.Quiz(
                    "Las actualizaciones automáticas sirven para...",
                    listOf("Gastar más batería", "Recibir correcciones de seguridad sin olvidarlas", "Borrar mis datos"),
                    1,
                    "Automatizar evita olvidos y reduce el tiempo que estás expuesto."
                ),
                Pagina.Ejercicio(
                    "Ejercicio: revisa tus actualizaciones",
                    "En un dispositivo de prueba, completa esta revisión.",
                    listOf(
                        "Busqué actualizaciones del sistema",
                        "Activé las actualizaciones automáticas de apps",
                        "Actualicé mi navegador",
                        "Anoté la fecha de la próxima revisión"
                    )
                )
            )
        ),
        Modulo(
            id = "autenticacion",
            titulo = "Autenticación reforzada",
            descripcion = "Contraseñas fuertes y verificación en dos pasos",
            emoji = "🔐",
            paginas = listOf(
                Pagina.Slide(
                    "Contraseñas fuertes",
                    "Una buena contraseña es larga (12+ caracteres), única para cada cuenta y mezcla letras, " +
                        "números y símbolos. Evita fechas de nacimiento o nombres.",
                    "🔑"
                ),
                Pagina.Slide(
                    "Verificación en dos pasos (2FA)",
                    "Además de tu contraseña, se pide un segundo factor: un código en tu teléfono o una app " +
                        "autenticadora. Aunque roben tu clave, no podrán entrar sin ese segundo paso.",
                    "🔐"
                ),
                Pagina.Video(
                    "Activa el 2FA en tus cuentas",
                    "Aprende a activar la verificación en dos pasos.",
                    "https://www.youtube.com/results?search_query=como+activar+verificacion+en+dos+pasos"
                ),
                Pagina.Quiz(
                    "¿Cuál es la contraseña más segura?",
                    listOf("123456", "mi_nombre2005", "Tr3n-Azul-Cafe-Luna!84", "password"),
                    2,
                    "Es larga, mezcla tipos de caracteres y no usa datos personales."
                ),
                Pagina.Quiz(
                    "¿Qué es el 2FA?",
                    listOf(
                        "Usar dos contraseñas iguales",
                        "Un segundo paso de verificación además de la contraseña",
                        "Tener dos cuentas"
                    ),
                    1,
                    "El 2FA añade un segundo factor (código, app o llave) a tu contraseña."
                ),
                Pagina.Quiz(
                    "¿Está bien usar la misma contraseña en todas tus cuentas?",
                    listOf("Sí, así no la olvido", "No, si se filtra una caen todas"),
                    1,
                    "Usa una distinta por cuenta; un gestor de contraseñas te ayuda a recordarlas."
                ),
                Pagina.Formulario(
                    "Configura una cuenta de prueba segura",
                    "Aplica lo aprendido: crea una contraseña fuerte y deja tus datos de recuperación. " +
                        "Usa datos ficticios, no se guardan."
                ),
                Pagina.Ejercicio(
                    "Ejercicio: refuerza una cuenta de prueba",
                    "Con una cuenta ficticia, marca cada paso.",
                    listOf(
                        "Activé la verificación en dos pasos",
                        "Guardé los códigos de respaldo en un lugar seguro",
                        "Probé iniciar sesión con el segundo paso"
                    )
                )
            )
        )
    )

    fun buscar(id: String): Modulo? = modulos.firstOrNull { it.id == id }

    val totalPaginas: Int get() = modulos.sumOf { it.paginas.size }
}
