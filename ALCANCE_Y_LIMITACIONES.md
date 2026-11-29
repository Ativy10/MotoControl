# Alcance ajustado — Motapp Local 1.0.0

## Referencia inspeccionada

APK `Motapp+Bikers_2.0.2_APKPure(2).apk`, compartida para esta reconstrucción. La aplicación de referencia contiene vistas y controladores Angular/Ionic, estilos, recursos gráficos, rutas y servicios remotos. Se reutilizó como evidencia para nombres y campos; la aplicación nueva se implementa nativamente en Android para operar localmente.

## Equivalencias y ajustes

| Área original | Implementación local | Estado |
|---|---|---|
| Welcome / Login / Sign Up / recuperación de contraseña | Se omite autenticación remota; inicio directo local | Adaptado a modo offline |
| Add Motorcycle / Add Kilometers | Alta manual y edición de moto y kilometraje | Implementado |
| Dashboard | Selector de moto, km actuales/promedio, consumibles y alertas | Implementado |
| Update Resources | Añadir consumibles uno por uno desde sugerencias editables o nombre libre | Adaptado; el catálogo remoto no está en APK |
| Add Info | Último cambio, fecha, marca, referencia; registrar cambio/revisión | Implementado |
| Customize Frequency | Frecuencia, restauración al valor base, ajuste +/− km | Implementado con fórmula local documentada |
| Advance / Edit Advance | Selección de consumibles principales; si no se marca ninguno se muestran todos | Implementado |
| History | Fecha, operación/consumo, km, marca/referencia, taller/notas/costo | Implementado; exportación CSV |
| Notifications | Alertas de consumibles a 10 % o menos y recordatorios en 15 días o menos | Implementado in-app y comprobación diaria Android |
| Reminders / Edit Reminders | Alta, edición, eliminación, fecha de expedición y vencimiento | Implementado |
| Profile / My motorcycles | Gestión de motos y ajustes locales, sin perfil/cuenta remota | Adaptado |
| Talleres / Nuevo Taller | Agenda personal con nombre, ciudad, teléfono, dirección y notas | Adaptado; directorio oficial/comunitario era remoto |
| Cambios | Registro local de servicio de taller en la hoja de vida | Adaptado |
| Explore | Información sobre contenido offline y datos propios | Adaptado; contenido original remoto no incluido |
| Tutorials | Guía local de uso | Adaptado; videos originales remotos no incluidos |
| Terms | Información de privacidad local | Adaptado; se excluyen términos remotos no disponibles |
| Detalles | Ficha editable del consumible con notas e historial | Adaptado; videos/galería remotos no incluidos |
| Backup | Respaldo JSON e importación; historial CSV | Implementado |

## Comportamiento de cálculo añadido

El cliente de Motapp recibía del servidor `porcentaje_restante_cambio`, `km_restante_cambio`, `frecuencia_cambio` y otros campos calculados. No se verificó en el código cliente una fórmula completa para recalcularlos. La aplicación local implementa una regla independiente y transparente: `kmRestantes = frecuenciaKm + ajusteKm - (kmActual - kmUltimoCambio)` y `porcentaje = limitar(100 * kmRestantes / frecuenciaKm, 0, 100)`. Los intervalos no se precargan: inician en cero. El usuario los debe ajustar con información válida para su moto.

## Limitaciones de esta entrega

- El catálogo de motos del servidor, marcas/modelos con imágenes y datos técnicos no viene embebido completo en el APK; se utiliza alta manual.
- El catálogo remoto de consumibles/frecuencias no viene embebido completo; se utiliza una lista semilla genérica, modificable y sin intervalos de fábrica.
- Explore, videos de Detalles y tutoriales remotos no están descargados en el APK; no se inventa ese material.
- Las alertas Android dependen del permiso `POST_NOTIFICATIONS` y de la ejecución diferida de WorkManager; el centro de alertas dentro de la app también está disponible.
- Esta es una reconstrucción funcional inspirada en la app original, no una copia binaria ni una restauración de la cuenta/servidor.
- No se ha ejecutado build real ni prueba en un teléfono en este entorno. El primer build GitHub Actions es un paso de validación pendiente.
