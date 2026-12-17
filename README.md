# TíoTec Preventivo

MVP Android (DSY1105 · Desarrollo de Aplicaciones Móviles, Duoc UC) que enseña seguridad digital a personas no especialistas mediante un **curso guiado**: módulos con slides deslizables, videos, quiz, formulario y ejercicios, con seguimiento de avance.

## Integrantes

- Danilo Barraza
- Gustavo Silva

## Funcionalidades

- **4 roles con distintos privilegios** (jerarquía `Rol` con herencia y polimorfismo, en `rol/Rol.kt`):

  | Rol | Responde actividades | Panel admin | Gestiona preguntas | Reinicia progreso |
  |---|---|---|---|---|
  | Admin | Sí | Sí | Sí | Sí |
  | Instructor | Sí | Sí (solo ver avance) | Sí | No |
  | Estudiante | Sí | No | No | No |
  | Visualizador | No (ve las actividades con opciones desactivadas) | No | No | No |

- **Inicio de sesión, registro de cuenta, recuperación de contraseña y edición de perfil**, guardados en Room con formularios validados:
  - Registro: usuario, nombre, contraseña (con barra de fortaleza) y pregunta de seguridad. Las cuentas nuevas son *estudiante*.
  - Recuperación: se responde la pregunta de seguridad y se define una contraseña nueva.
  - Perfil: cambiar el nombre y, opcionalmente, la contraseña (pide la actual).
- **Curso con 3 módulos**: Respaldos, Actualizaciones y Autenticación reforzada.
- **Páginas deslizables** (HorizontalPager) con slides, video, quiz, formulario y ejercicio. No se avanza sin completar la página actual.
- **Estado de avance persistente**: el curso se reanuda donde el usuario quedó; los módulos se desbloquean en orden.
- **Consumo de API REST propia**: una pregunta por módulo llega desde un backend Spring Boot y cada respuesta se envía y queda registrada.
- **API externa pública** (Pwned Passwords, vía Retrofit) para revisar si una contraseña apareció en filtraciones.
- **Resultados**: nivel de riesgo por módulo, recomendaciones y checklist de actividades pendientes.
- **Panel de administración**: avance de cada usuario, reinicio de progreso y gestión de preguntas (agregar, editar y borrar en el servidor), según el rol.
- **Recursos nativos**: notificaciones (recordatorios programados y aviso al completar un módulo) y vibración al fallar.
- **Animaciones**: transición entre slides, barras de progreso, aparición de mensajes y fortaleza de contraseña.

## Usuarios de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin123` | Admin |
| `instructor` | `inst123` | Instructor |
| `estudiante` | `estu123` | Estudiante |
| `ale` | `ale1` | Visualizador |

Respuesta de seguridad de todos ellos: `azul` (pregunta "¿Cuál es tu color favorito?").

## Endpoints

**API propia** (`AppMovilesBackend`, Spring Boot, datos en JSON; Swagger en `http://localhost:8080/swagger-ui.html`):

| Método | Ruta | Uso |
|---|---|---|
| GET | `/api/ping` | Comprobar que está arriba |
| GET | `/api/preguntas/{moduloId}` | Pregunta de un módulo (sin la respuesta correcta) |
| GET, POST | `/api/preguntas` | Listar y crear (admin/instructor) |
| PUT, DELETE | `/api/preguntas/{id}` | Editar o borrar |
| POST | `/api/respuestas` | Enviar una respuesta |
| GET | `/api/respuestas`, `/api/respuestas/{id}` | Consultar |
| PUT, DELETE | `/api/respuestas/{id}` | Editar o borrar |

**API externa**: Pwned Passwords, `GET https://api.pwnedpasswords.com/range/{prefijo}` (k-anonimato con los 5 primeros caracteres del hash SHA-1).

## Arquitectura

Kotlin · Jetpack Compose · Material Design 3 · MVVM · Room (SQLite) · Navigation Compose · Retrofit.

```
com.example.apptiotec
├── data/         Entidades, DAOs, base de datos Room y UsuarioRepository
├── rol/          Jerarquía de roles y sus permisos
├── curso/        Modelo y contenido del curso
├── validacion/   Reglas de validación (Kotlin puro, sin UI)
├── nativo/       Notificaciones y vibración
├── red/          Cliente de la API (Retrofit) y repositorio
└── ui/           Pantallas (login, registro, recuperar, perfil, home, modulo, resultados, admin) y ViewModels
```

## Cómo ejecutar

1. Instalar una versión reciente de Android Studio.
2. Abrir la carpeta raíz del proyecto (*File > Open*) y esperar la sincronización de Gradle.
3. Ejecutar en un emulador o teléfono con **Android 7.0 (API 24) o superior**.
4. Levantar la API (proyecto `AppMovilesBackend`, `.\mvnw.cmd spring-boot:run`). El emulador la usa en `http://10.0.2.2:8080/`; en un teléfono real, cambiar `URL_API` en `red/ApiPreguntas.kt`.
5. Iniciar sesión con alguno de los usuarios de prueba (ver arriba) o crear una cuenta nueva.

## Pruebas

`./gradlew testDebugUnitTest` ejecuta las pruebas unitarias (JUnit, kotlin.test, Kotest y MockK) sobre ViewModels, repositorios, roles y validaciones.

Cobertura (JaCoCo) de la lógica: `./gradlew informeCobertura`, informe en `app/build/reports/cobertura/index.html` (84 % de las líneas en la última medición).

## APK firmado

- APK: `app/release/app-release.apk`
- Keystore: `tiotec.jks` (raíz del proyecto); su configuración está en `app/build.gradle.kts` (`signingConfigs`).

> Todos los datos son ficticios, según las restricciones del caso.
