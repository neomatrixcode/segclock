#!/usr/bin/env bash
# Compila y firma el APK sin Gradle. Uso: bash build.sh
# Firma con signing/keystore.properties si existe (clave de subida); si no, con la clave de depuracion.
set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_SDK_ROOT:-$LOCALAPPDATA/Android/Sdk}"
BT="$SDK/build-tools/34.0.0"
JAR="$SDK/platforms/android-35/android.jar"

rm -rf build
mkdir -p build/gen build/classes build/dex

"$BT/aapt2.exe" compile --dir res -o build/res.zip
"$BT/aapt2.exe" link -o build/unaligned.apk -I "$JAR" --manifest AndroidManifest.xml \
    --java build/gen build/res.zip

javac -encoding UTF-8 -source 8 -target 8 -Xlint:-options -cp "$JAR" -d build/classes \
    $(find src build/gen -name '*.java')

"$BT/d8.bat" --release --lib "$JAR" --min-api 26 --output build/dex \
    $(find build/classes -name '*.class')

(cd build/dex && "$BT/aapt.exe" add ../unaligned.apk classes.dex >/dev/null)
"$BT/zipalign.exe" -f -p 4 build/unaligned.apk build/aligned.apk

if [ -f signing/keystore.properties ]; then
    # shellcheck disable=SC1091
    source signing/keystore.properties
    KS="signing/$storeFile"; KS_PASS="$storePassword"; KS_ALIAS="$keyAlias"
    echo "Firmando con la clave de subida"
else
    KS="$HOME/.android/debug.keystore"; KS_PASS="android"; KS_ALIAS="androiddebugkey"
    echo "Firmando con la clave de depuracion"
fi
KS_PASS="$KS_PASS" "$BT/apksigner.bat" sign --ks "$KS" --ks-pass env:KS_PASS --key-pass env:KS_PASS \
    --ks-key-alias "$KS_ALIAS" --out build/segclock.apk build/aligned.apk
"$BT/apksigner.bat" verify build/segclock.apk
ls -la build/segclock.apk
