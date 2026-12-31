# Reloj Segmentos — seven-segment desk clock for Android

**Turn an old Android phone or tablet into a bedside or desk clock.** Reloj Segmentos is a free, open-source, full-screen digital clock with classic seven-segment LED digits. It opens by itself when you plug in the charger and closes when you unplug it — similar to StandBy mode on iPhone, for any Android device from 8.0 up.

No ads, no accounts, no internet permission, under 100 KB.

[**Download the APK**](https://github.com/neomatrixcode/segclock/releases/latest) · [Español](#español) · [Privacy policy](PRIVACY.md) · [MIT license](LICENSE)

![Seven-segment digital clock running full screen on an Android phone, amber digits with seconds and date](store/graphics/phone-2.png)

![Reloj Segmentos on a 10-inch Android tablet used as a desk clock, white seven-segment digits on black](store/graphics/tablet10-1.png)

## Features

- **Full-screen seven-segment clock** that keeps the screen on, in landscape or following rotation.
- **Opens automatically when charging** and closes when unplugged — both optional.
- **Shows over the lock screen** without unlocking the device.
- **12-hour or 24-hour format**, with or without seconds.
- **Six LED colors:** white, red, green, amber, blue and cyan.
- **Date and day of the week.**
- **Automatic night dimming** from 22:00 to 7:00, so it works as a nightstand clock.
- **Burn-in protection:** the clock shifts a few pixels every minute, safe for AMOLED and OLED screens.
- **Private by design:** no network permission, no analytics, no third-party libraries.

Tap the screen once to open the settings.

## Install

1. Download `segclock-<version>.apk` from the [latest release](https://github.com/neomatrixcode/segclock/releases/latest).
2. Open it and allow installing apps from unknown sources when Android asks.
3. Open "Reloj Segmentos".

Requires Android 8.0 (API 26) or later. Tested on Android 8.1, 9 and 16, on a phone and on 7-inch and 10-inch tablets. The interface is in Spanish.

## FAQ

### How do I use an old Android phone or tablet as a clock?

Install the APK, leave the device on its charger and open the app. With "Abrir al conectar el cargador" enabled, the clock appears every time the device is plugged in, even from the lock screen.

### Is there a StandBy mode like the iPhone's for Android?

Android has no built-in equivalent on most devices. This app gives the same behavior for the clock: plug in the charger and a full-screen clock shows up; unplug it and it goes away.

### Will it damage an AMOLED screen?

The clock moves slightly every minute and dims at night to reduce burn-in. For a screen that stays on for months, a dim color and low brightness help further.

### Does it need internet or collect data?

No. The app does not request the internet permission, so it cannot send or receive anything. See the [privacy policy](PRIVACY.md).

### Why does it ask for the "display over other apps" permission?

Since Android 10 an app in the background cannot open a screen without it. The app uses it only to open its own clock when the charger is connected.

## Build from source

The project has no Gradle and no dependencies: one script calls the Android SDK tools directly (`aapt2`, `javac`, `d8`, `apksigner`). It is a small example of building an Android app and an Android App Bundle without Gradle.

```bash
bash build.sh
```

Requirements: JDK 17 and the Android SDK with `build-tools 34.0.0` and `platforms/android-35`.

The output is `build/segclock.apk`. If a `bundletool-all-*.jar` from <https://github.com/google/bundletool/releases> is in `tools/`, the script also builds `build/segclock.aab` for Google Play.

If `signing/keystore.properties` exists, the build is signed with that upload key; otherwise with the Android debug key. The file is not committed and has this format:

```properties
storeFile=upload.jks
storePassword=...
keyAlias=upload
```

### Install over ADB

```bash
adb install -r build/segclock.apk
adb shell am start -n io.github.neomatrixcode.segclock/.MainActivity
```

To enable opening on charger from the command line:

```bash
adb shell appops set io.github.neomatrixcode.segclock SYSTEM_ALERT_WINDOW allow
adb shell am start -n io.github.neomatrixcode.segclock/.MainActivity --ez autostart true
```

## Project layout

| Path | Contents |
|---|---|
| `src/.../ClockView.java` | Custom view that draws the seven-segment digits on a Canvas |
| `src/.../MainActivity.java` | Full-screen activity, settings and night dimming |
| `src/.../PowerService.java` | Foreground service that opens the clock when the charger is connected |
| `src/.../BootReceiver.java` | Restarts the service after reboot |
| `store/` | Google Play listing, graphics and publishing guide (Spanish) |

## Español

**Convierte un teléfono o una tableta Android vieja en un reloj de mesa o de buró.** Reloj Segmentos es un reloj digital gratuito y de código abierto, a pantalla completa, con dígitos de siete segmentos como los relojes LED clásicos. Se abre solo al conectar el cargador y se cierra al desconectarlo.

Sin anuncios, sin cuentas, sin permiso de internet y con menos de 100 KB.

### Funciones

- Reloj de siete segmentos a pantalla completa, con la pantalla siempre encendida.
- Se abre al conectar el cargador y se cierra al desconectarlo (ambas opciones se pueden apagar).
- Visible sobre la pantalla de bloqueo, sin desbloquear el dispositivo.
- Formato de 12 o 24 horas, con o sin segundos.
- Seis colores: blanco, rojo, verde, ámbar, azul y cian.
- Fecha y día de la semana.
- Brillo nocturno automático de 22:00 a 7:00.
- Protección contra quemado de pantalla: el reloj se desplaza unos píxeles cada minuto.

Un toque en la pantalla abre los ajustes.

### Instalar

1. Descarga el APK de la [última versión](https://github.com/neomatrixcode/segclock/releases/latest).
2. Ábrelo y permite la instalación de apps de origen desconocido cuando Android lo pida.
3. Abre "Reloj Segmentos".

Requiere Android 8.0 o superior. Probado en Android 8.1, 9 y 16.

### Compilar

```bash
bash build.sh
```

El proyecto no usa Gradle; el script llama directamente a las herramientas del SDK de Android. Los detalles están en [Build from source](#build-from-source), y la guía para publicar en Google Play en [store/PUBLICAR.md](store/PUBLICAR.md).

## License

[MIT](LICENSE).
