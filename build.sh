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

# --- Android App Bundle para Google Play (necesita tools/bundletool-all-*.jar) ---
BUNDLETOOL="$(ls tools/bundletool-all-*.jar 2>/dev/null | head -1 || true)"
if [ -z "$BUNDLETOOL" ]; then
    echo "Sin bundletool en tools/: se omite el .aab"
    exit 0
fi

# El bundle lleva el manifiesto y los recursos en formato protobuf.
"$BT/aapt2.exe" link --proto-format -o build/proto.apk -I "$JAR" \
    --manifest AndroidManifest.xml build/res.zip
mkdir -p build/module/manifest build/module/dex
(cd build/module && jar xf ../proto.apk \
    && mv AndroidManifest.xml manifest/AndroidManifest.xml \
    && cp ../dex/classes.dex dex/classes.dex \
    && jar cMf ../base.zip manifest dex res resources.pb)

java -jar "$BUNDLETOOL" build-bundle --modules=build/base.zip --output=build/segclock.aab --overwrite
KS_PASS="$KS_PASS" jarsigner -keystore "$KS" -storepass:env KS_PASS -keypass:env KS_PASS \
    -sigalg SHA256withRSA -digestalg SHA-256 build/segclock.aab "$KS_ALIAS" >/dev/null
java -jar "$BUNDLETOOL" validate --bundle=build/segclock.aab >/dev/null
ls -la build/segclock.aab
