# Uniko Móvil

Aplicación Android (Kotlin + Jetpack Compose) del proyecto formativo **Uniko – Blusas a medida**.
SENA – ADSO – Ficha 3186635 – Evidencia GA8-220501096-AA2-EV02.

Consume la API REST de Uniko (https://uniko-integrado.onrender.com), que guarda los datos en MongoDB Atlas.

## Módulos
- Autenticación: iniciar sesión y registrarse.
- Clientes: consultar, buscar, registrar, actualizar y eliminar (con medidas).
- Pedidos: consultar, registrar, actualizar, cambiar estado y eliminar.

## Estructura (app/src/main/java/com/sena/unikomovil)
- `data/`: modelos, ApiClient (HTTP) y Repositorio.
- `ui/`: pantallas de Compose y EstadoApp.
- `util/`: validaciones y formato.
- Pruebas: `app/src/test/.../ValidacionesTest.kt` (16 pruebas).
- Diagramas: `docs/diagramas`.

## Cómo ejecutarla
1. Abrir la carpeta en Android Studio y esperar a que Gradle sincronice.
2. Elegir un emulador (por ejemplo Pixel 8) y pulsar Run.
3. APK listo para instalar: `apk/app-debug.apk`.
