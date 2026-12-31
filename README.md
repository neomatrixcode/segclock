# Reloj Segmentos

Reloj de mesa para Android con dígitos de siete segmentos a pantalla completa. Convierte un teléfono o una tableta vieja en un reloj que se enciende solo al conectar el cargador.

![Reloj en un teléfono](store/graphics/phone-2.png)

## Descargar

El APK firmado de cada versión está en [Releases](https://github.com/neomatrixcode/segclock/releases/latest). Para instalarlo hay que permitir la instalación de apps de origen desconocido en el dispositivo.

## Funciones

- Hora a pantalla completa, con la pantalla siempre encendida y visible sobre la pantalla de bloqueo.
- Formato de 12 o 24 horas, con o sin segundos.
- Seis colores: blanco, rojo, verde, ámbar, azul y cian.
- Fecha y día de la semana.
- Brillo nocturno automático de 22:00 a 7:00.
- Protección contra quemado: el reloj se desplaza unos píxeles cada minuto.
- Se abre al conectar el cargador y se cierra al desconectarlo (ambas opciones se pueden apagar).

Un toque en la pantalla abre los ajustes.

## Requisitos

- Android 8.0 (API 26) o superior. Probado en Android 8.1, 9 y 16.
- Para compilar: JDK 17 y el SDK de Android con `build-tools 34.0.0` y `platforms/android-35`.

## Compilar

El proyecto no usa Gradle; un script llama directamente a las herramientas del SDK.

```bash
bash build.sh
```

El resultado queda en `build/segclock.apk`. Si además hay un `bundletool-all-*.jar` en `tools/` (se descarga de <https://github.com/google/bundletool/releases>), también se genera `build/segclock.aab`, el formato que pide Google Play.

Si existe `signing/keystore.properties`, se firma con la clave de subida; si no, con la clave de depuración de Android.

`signing/keystore.properties` tiene este formato y no se sube al repositorio:

```properties
storeFile=upload.jks
storePassword=...
keyAlias=upload
```

## Instalar por ADB

```bash
adb install -r build/segclock.apk
adb shell am start -n io.github.neomatrixcode.segclock/.MainActivity
```

Para activar por comando la apertura al conectar el cargador:

```bash
adb shell appops set io.github.neomatrixcode.segclock SYSTEM_ALERT_WINDOW allow
adb shell am start -n io.github.neomatrixcode.segclock/.MainActivity --ez autostart true
```

## Estructura

| Ruta | Contenido |
|---|---|
| `src/.../ClockView.java` | Dibujo de los dígitos de siete segmentos |
| `src/.../MainActivity.java` | Pantalla completa, ajustes y brillo nocturno |
| `src/.../PowerService.java` | Servicio que abre el reloj al conectar el cargador |
| `src/.../BootReceiver.java` | Reactiva el servicio tras reiniciar |
| `store/` | Ficha, gráficos y guía para publicar en Google Play |
| `PRIVACY.md` | Política de privacidad |

## Publicación en Google Play

Los pasos y el material están en [store/PUBLICAR.md](store/PUBLICAR.md).

## Licencia

[MIT](LICENSE).
