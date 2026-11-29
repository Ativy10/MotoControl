# Motapp Local 1.0.0

Reconstrucción local-first inspirada en Motapp Bikers 2.0.2. Aplicación Android nativa con Kotlin, Jetpack Compose y Room/SQLite. No necesita cuenta, conexión, API ni servicios de Motapp.

## Qué incluye esta versión

- Varias motocicletas: alta, edición, selección y eliminación; marca/referencia/año/tipo/cilindraje y kilometraje.
- Panel Mi moto con selector de motocicleta, kilometraje actual, promedio semanal y consumibles.
- Catálogo inicial editable de consumibles y revisiones; permite añadir nombres propios.
- Seguimiento de frecuencia, último cambio, fecha, marca, referencia, selección de elementos principales y ajuste de kilómetros.
- Registro de cambio y de revisión, ambos con evento independiente en la hoja de vida.
- Hoja de vida filtrada por motocicleta y exportación CSV.
- Recordatorios locales por fecha de expedición y vencimiento.
- Notificaciones dentro de la aplicación y comprobación diaria en Android mediante WorkManager (permiso de notificaciones requerido para avisos en la bandeja).
- Talleres guardados localmente y registro de servicios en la hoja de vida.
- Exportación e importación del respaldo JSON, con confirmación antes de reemplazar datos.
- Persistencia Room/SQLite, sin dependencia de Internet.

## Importante: datos y reglas que no se recuperan del APK

El APK original contiene los formularios, las vistas, rutas, recursos visuales, servicios y parte de la lógica cliente, pero consulta al servidor el catálogo completo de motos, los consumibles por motocicleta, iconos y frecuencias predeterminadas. El porcentaje restante y los kilómetros restantes también llegan calculados desde el backend; el APK no permite verificar una fórmula completa.

Por eso Motapp Local incluye una lista inicial genérica editable (no representa el catálogo exacto del servidor) y las frecuencias parten en 0 hasta que el usuario las configure según el manual de su moto o del fabricante del componente. La fórmula incorporada como adaptación local es:

- km utilizados = kilometraje actual − kilometraje del último cambio.
- km restantes = frecuencia configurada + ajuste manual − km utilizados.
- porcentaje = 100 × km restantes / frecuencia configurada, limitado al intervalo 0–100.

Esta regla se documenta como comportamiento nuevo de Motapp Local, no como fórmula certificada de Motapp Bikers. En consumibles con frecuencia 0 no se calcula progreso ni se generan alertas.

## Secciones cuyo contenido remoto no puede incluirse offline

El listado comunitario de talleres, el catálogo de motocicletas, determinados detalles y videos/tutoriales dependían de servicios remotos. Esta versión sustituye el listado comunitario por talleres personales guardados en el dispositivo y ofrece guías/avisos locales. No reproduce videos ni contenido no incluido en el APK.

## Compilar el APK con GitHub Actions

No es necesario instalar Android Studio ni el Android SDK en tu computador.

1. Descomprime el ZIP.
2. Crea un repositorio nuevo en GitHub.
3. Sube **todo el contenido** de esta carpeta a la raíz del repositorio. La carpeta `.github` debe quedar visible en la raíz y no dentro de otra carpeta `MotappLocal`.
4. Haz clic en **Commit changes**.
5. Abre **Actions** y selecciona **Build Motapp Local APK**. El flujo corre al hacer push a `main`/`master`; también se puede iniciar con **Run workflow**.
6. Al finalizar, abre la ejecución y descarga el artefacto `motapp-local-debug-apk`.
7. Extrae `app-debug.apk` e instálalo en el teléfono.

> Si Android rechaza la instalación por conflicto de firma con una versión de prueba anterior, desinstala primero esa versión y luego instala el nuevo APK. La desinstalación borra los datos guardados por esa versión anterior; conserva cualquier dato que necesites antes de hacerlo.

## Requisitos de compilación

- JDK 17
- Gradle 8.9 (GitHub Actions lo instala)
- Android SDK Platform 35 (GitHub Actions lo instala)
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21

## Uso recomendado

1. Registra la motocicleta con el kilometraje actual y promedio semanal.
2. Añade los consumibles que quieres controlar.
3. Establece la frecuencia correcta para cada uno. No asumas que los valores del catálogo de sugerencias son intervalos de fábrica: no se precargan intervalos.
4. Indica la fecha y kilometraje del último cambio conocido.
5. Marca como principales los consumibles que deseas ver en el panel.
6. Cada vez que hagas un cambio o revisión, registra el evento con la fecha y kilometraje real.
7. Añade recordatorios y talleres usados.
8. Exporta copias de seguridad periódicamente. Restaurar un respaldo reemplaza los datos actuales.

## Estructura

- `app/src/main/java/com/motapp/local/data`: Room/SQLite y respaldo.
- `app/src/main/java/com/motapp/local/notifications`: notificación local diaria.
- `app/src/main/java/com/motapp/local`: interfaz y navegación.
- `.github/workflows/build.yml`: compilación en GitHub Actions.

## Estado de validación

El proyecto y sus archivos de configuración se generaron y revisaron estructuralmente en esta sesión. En este entorno no hay Android SDK ni Gradle instalados, por lo que **no se ejecutó una compilación real ni pruebas en dispositivo**. La compilación debe verificarse en la primera ejecución del flujo de GitHub Actions; si falla, el registro de Actions indicará la tarea y el error que habrá que corregir.
