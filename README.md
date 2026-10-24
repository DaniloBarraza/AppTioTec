# TíoTec Preventivo

MVP Android (DSY1105 · Desarrollo de Aplicaciones Móviles, Duoc UC) que enseña seguridad digital a personas no especialistas mediante un **curso guiado**: módulos con slides deslizables, videos, quiz, formulario y ejercicios, con seguimiento de avance.

## Integrantes

- _Nombre Apellido 1_
- _Nombre Apellido 2_

## Funcionalidades

- **Login con perfiles** guardados en Room: `admin` (perfil admin) y `ale` (perfil visualizador).
- **Curso con 3 módulos**: Respaldos, Actualizaciones y Autenticación reforzada.
- **Páginas deslizables** (HorizontalPager) con slides, video, quiz, formulario y ejercicio. No se avanza sin completar la página actual.
- **Estado de avance persistente**: el curso se reanuda donde el usuario quedó; los módulos se desbloquean en orden.
- **Formulario validado** (módulo Autenticación): validación por campo con íconos, mensajes de error y barra de fortaleza de contraseña.
- **Resultados**: nivel de riesgo por módulo, recomendaciones y checklist de actividades pendientes.
- **Panel de administración** (solo perfil admin): avance de cada usuario y reinicio de progreso.
- **Recursos nativos**: notificaciones (recordatorios programados y aviso al completar un módulo) y vibración al fallar.
- **Animaciones**: transición entre slides, barras de progreso, aparición de mensajes y fortaleza de contraseña.

## Arquitectura

Kotlin · Jetpack Compose · Material Design 3 · MVVM · Room (SQLite) · Navigation Compose.

```
com.example.apptiotec
├── data/         Entidades, DAOs y base de datos Room
├── curso/        Modelo y contenido del curso
├── validacion/   Reglas de validación (Kotlin puro, sin UI)
├── nativo/       Notificaciones y vibración
└── ui/           Pantallas (login, home, modulo, resultados, admin) y ViewModels
```

## Cómo ejecutar

1. Instalar una versión reciente de Android Studio.
2. Abrir la carpeta raíz del proyecto (*File > Open*) y esperar la sincronización de Gradle.
3. Ejecutar en un emulador o teléfono con **Android 7.0 (API 24) o superior**.
4. Iniciar sesión con `admin` / `admin123` o `ale` / `ale1`.

> Todos los datos son ficticios, según las restricciones del caso.
