package com.example.apptiotec.data

// Preguntas entre las que el usuario elige al registrarse. Si olvida su contraseña,
// la respuesta que guardó sirve para comprobar que es él.
object PreguntasSeguridad {
    val opciones = listOf(
        "¿Cómo se llamaba tu primera mascota?",
        "¿En qué ciudad naciste?",
        "¿Cuál es tu color favorito?",
        "¿Cómo se llama tu mejor amigo de la infancia?"
    )

    // La que traen los usuarios de prueba.
    val deLosUsuariosDePrueba = opciones[2]
}
