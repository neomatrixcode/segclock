# Guía para publicar en Google Play

Estado al 31 de diciembre de 2026.

## Lo que ya está listo

- [x] Identificador definitivo: `io.github.neomatrixcode.segclock` (no se puede cambiar después de publicar).
- [x] Versión 1.0.0 (`versionCode` 1), con API objetivo 36 (Android 16), que es la que Play exige a apps nuevas.
- [x] Clave de subida generada en `signing/upload.jks` (fuera del repositorio).
- [x] APK firmado con la clave de subida y probado en Android 8.1, 9 y 16.
- [x] Android App Bundle: `bash build.sh` genera `build/segclock.aab`, firmado con la clave de subida y validado con bundletool. Los APK que salen del bundle se probaron en Android 16.
- [x] Textos de la ficha: [listing-es.md](listing-es.md).
- [x] Icono, gráfico de funciones y capturas: [graphics/](graphics/).
- [x] Política de privacidad: [../PRIVACY.md](../PRIVACY.md).

## Lo que falta

- [ ] **Cuenta de desarrollador de Google Play.** Pago único de 25 USD y verificación de identidad en <https://play.google.com/console>.
- [ ] **Publicar la política de privacidad en una URL pública.** Este repositorio es privado, así que `PRIVACY.md` no sirve como enlace. Opciones: un gist público, GitHub Pages en otro repositorio o cualquier página web propia.
- [ ] **Prueba cerrada obligatoria.** Las cuentas personales nuevas deben hacer una prueba cerrada con al menos 12 testers durante 14 días antes de poder publicar en producción.

## Respaldar la clave de subida

`signing/upload.jks` y `signing/keystore.properties` existen solo en esta máquina. Guarda una copia de ambos en un lugar seguro (gestor de contraseñas o disco cifrado). Si se pierden, hay que pedir a Google un cambio de clave de subida para poder publicar actualizaciones.

Al crear la app en Play Console, acepta **Play App Signing**: Google guarda la clave de firma final y la tuya queda solo como clave de subida, que sí se puede reemplazar.

## Pasos en Play Console

1. **Crear la app.** Nombre "Reloj Segmentos: reloj de mesa", idioma español (Latinoamérica), tipo App, gratis.
2. **Ficha principal.** Copia los textos de [listing-es.md](listing-es.md) y sube los gráficos de [graphics/](graphics/).
3. **Contenido de la app.** Respuestas de la sección siguiente.
4. **Prueba cerrada.** Crea una versión, sube `build/segclock.aab`, añade los testers y envíala a revisión.
5. **Producción.** Tras los 14 días de prueba, solicita acceso a producción y publica.

## Respuestas para "Contenido de la app"

| Sección | Respuesta |
|---|---|
| Política de privacidad | La URL pública donde publiques `PRIVACY.md` |
| Anuncios | No contiene anuncios |
| Acceso a la app | Todas las funciones están disponibles sin restricciones |
| Clasificación de contenido | Categoría "Utilidad"; todas las preguntas del cuestionario en "No" |
| Público objetivo | 13 años o más (evita los requisitos adicionales de apps para niños) |
| Seguridad de los datos | No recopila ni comparte datos; no hay nada que cifrar ni que borrar |
| Apps gubernamentales, financieras, de salud o de noticias | No |
| ID de publicidad | No lo usa |

## Declaraciones de permisos

Play revisa dos permisos de esta app. Estas son las justificaciones.

### Servicio en primer plano de uso especial (`FOREGROUND_SERVICE_SPECIAL_USE`)

Play Console pide una descripción y un video corto que muestre la función.

```
La app es un reloj de mesa. Cuando el usuario activa la opción "Abrir al conectar el cargador", un servicio en primer plano espera el aviso del sistema de que se conectó el cargador y abre el reloj. Android no entrega ese aviso a apps cerradas, por lo que el servicio es necesario mientras la opción esté activa. El usuario lo enciende y lo apaga desde los ajustes de la app, y una notificación permanente indica que está activo. Ningún otro tipo de servicio en primer plano describe este caso de uso.
```

Video sugerido (30 segundos): abrir los ajustes, activar la opción, salir de la app, conectar el cargador y mostrar cómo se abre el reloj.

### Mostrar sobre otras apps (`SYSTEM_ALERT_WINDOW`)

```
Desde Android 10 una app en segundo plano no puede abrir una pantalla sin este permiso. La app lo usa únicamente para abrir su propio reloj a pantalla completa cuando se conecta el cargador, y solo si el usuario activó esa opción. No dibuja ventanas flotantes sobre otras apps.
```

## Siguientes versiones

Para cada actualización, sube `android:versionCode` en `AndroidManifest.xml` (2, 3, ...) y ajusta `android:versionName`.
