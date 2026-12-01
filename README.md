# MotoCare

Control de mantenimiento para tu moto, **100% local**: sin cuenta, sin servidores y sin Internet
(la app ni siquiera declara el permiso de Internet). Todo se guarda en el teléfono.

## Qué incluye la etapa 1

- Varias motos, con foto opcional (o la silueta de su tipo), kilometraje actual y kilómetros por semana.
- Se puede editar la moto después de registrarla (marca, modelo, año, cilindraje, tipo, foto y kilometraje).
- Íconos propios para cada componente, en una cuadrícula de anillos de desgaste.
- Catálogo precargado de marcas y modelos frecuentes en Colombia, editable: al escribir una marca o
  modelo nuevo queda guardado.
- Consumibles con medidor de desgaste (verde, ámbar y rojo), frecuencias por cilindraje y
  frecuencia personalizable por consumible.
- Registro de cambios y revisiones (km, fecha, marca y referencia), historial y exportación como texto.
- Ajuste manual de kilómetros por consumible y menú principal editable.
- Recordatorios de SOAT, seguro y tecnomecánica.
- Avisos locales diarios (cambios pendientes y documentos por vencer).
- Respaldo y restauración en un archivo JSON.

Pendiente para la etapa 2: Explorar y Tutoriales, exportación a PDF, bloqueo con PIN o huella,
gestión del catálogo desde la app y extras opcionales (gastos, widget).

## Cómo obtener el APK con GitHub (sin instalar nada en tu computador)

1. Crea un repositorio nuevo en GitHub (puede ser privado).
2. Sube **todo el contenido de esta carpeta** a la rama `main`. Debe quedar `.github/workflows/build.yml`
   en la raíz del repositorio. Si subes los archivos arrastrándolos en la web de GitHub y la carpeta
   oculta `.github` no se sube, usa *Add file > Create new file*, escribe `.github/workflows/build.yml`
   y pega el contenido de ese archivo. También funciona con GitHub Desktop o con `git push`.
3. Entra a la pestaña **Actions**. El flujo "Compilar APK" arranca solo con cada subida
   (o lo lanzas a mano con *Run workflow*). Tarda unos 5 a 10 minutos la primera vez.
4. Abre la ejecución terminada y descarga el artefacto **MotoCare-APK** al final de la página.
5. Descomprímelo, pasa `app-release.apk` al teléfono e instálalo (Android te pedirá permitir
   instalar apps de esta fuente).

Los APK se firman con la llave `motocare.keystore` incluida en el repositorio. Como la llave es siempre la
misma, cada APK nuevo se instala encima del anterior sin borrar tus datos. Es suficiente para uso personal;
para publicar en Google Play crea una llave propia y privada (no la subas a GitHub).

Si la compilación falla, copia el error de la pestaña Actions y envíalo para corregirlo.

## Abrir el proyecto en Android Studio

Abre la carpeta con *File > Open*. Android Studio creará el *wrapper* de Gradle por su cuenta.
Requiere JDK 17.

## Cambiar el nombre de la app

- Nombre visible: `app/src/main/res/values/strings.xml` (`app_name`).
- Identificador del paquete: `applicationId` y `namespace` en `app/build.gradle.kts`.
  Si lo cambias, el `namespace` debe seguir coincidiendo con el paquete de las carpetas `com/motocare/app`.

## Frecuencias de referencia

Los kilometrajes de cambio que trae la app son valores generales por cilindraje
(`data/Plantillas.kt`). Contrástalos con el manual de tu moto y ajústalos desde cada consumible.
