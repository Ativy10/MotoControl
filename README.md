# Motapp Local — prototipo Android 0.1.0

Proyecto nativo en Kotlin + Jetpack Compose + Room. Este proyecto puede compilarse en GitHub Actions sin instalar Android Studio ni Android SDK en tu computador.

## Compilación en la nube

El flujo de GitHub Actions está en `.github/workflows/build-android.yml`. Se ejecuta automáticamente al subir cambios y también se puede iniciar manualmente desde la pestaña **Actions**.

El flujo:
1. Prepara Java 17 y Android SDK API 35 en el servidor temporal de GitHub.
2. Instala Gradle 8.9 y genera allí los archivos oficiales del Gradle Wrapper.
3. Ejecuta `./gradlew :app:assembleDebug`.
4. Publica dos artefactos descargables: el APK debug y el proyecto fuente con Gradle Wrapper.

**No necesitas instalar Android SDK, Gradle ni Android Studio en tu PC.** Solo necesitas una cuenta de GitHub y subir el contenido de esta carpeta a un repositorio.

### Descargar el APK desde GitHub

1. Crea un repositorio nuevo en GitHub.
2. Sube a la raíz del repositorio todo el contenido de esta carpeta, incluida la carpeta oculta `.github`.
3. Abre la pestaña **Actions** del repositorio.
4. Entra en **Build Motapp Local APK** y selecciona la ejecución más reciente.
5. Cuando termine correctamente, baja hasta **Artifacts** y descarga `motapp-local-debug-apk`.
6. Extrae el ZIP descargado: dentro estará `app-debug.apk`.

También se publica `motapp-local-project-with-wrapper`, que contiene el código fuente con `gradlew`, `gradlew.bat` y `gradle-wrapper.jar` generados por Gradle en la compilación remota.

## Configuración técnica

- Android Gradle Plugin: 8.7.3
- Gradle Wrapper: 8.9
- Kotlin: 2.0.21
- Compose Compiler Gradle plugin: 2.0.21
- Compose BOM: 2024.12.01
- Room: 2.6.1
- `compileSdk`: 35
- `targetSdk`: 35
- `minSdk`: 26
- Java: 17

El SHA-256 de la distribución de Gradle 8.9 está fijado en `gradle-wrapper.properties`, conforme al checksum oficial de Gradle.

## Implementado en este hito
- Persistencia local Room con entidades de motocicletas, consumibles e historial de mantenimiento.
- DAO con consultas reactivas para motocicletas, consumibles e historial.
- Dashboard inicial: alta local de motocicleta, selección entre motocicletas, visualización y edición del kilometraje actual.
- Regla de visibilidad de consumibles verificada en la APK: si hay principales, mostrar solo principales; si no, mostrar todos.
- No requiere login, permisos de red ni servidor.

## Límites del prototipo
- Aún no se ha completado el catálogo de consumibles ni sus frecuencias; no se agregaron datos inventados.
- No se implementó todavía el cálculo de porcentaje/vida restante: la APK original delegaba ese cálculo al backend y la fórmula no está verificada.
- Las entidades para historial y registros de mantenimiento están modeladas, pero sus pantallas aún no están implementadas.
- Este ZIP contiene código fuente, no un APK. El APK se generará cuando ejecutes el flujo de GitHub Actions.
