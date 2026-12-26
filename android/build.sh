#!/usr/bin/env bash
# Compila el APK sin firmar con las herramientas oficiales del SDK de Android (sin Gradle ni dependencias).
# Uso: ANDROID_HOME=/ruta/al/sdk ./build.sh salida.apk
set -euo pipefail
OUT=$(realpath -m "${1:-LinkCraft-sin-firmar.apk}"); cd "$(dirname "$0")"; B=$(mktemp -d)
BT=$(ls -d "$ANDROID_HOME"/build-tools/3[4-9]* | sort -V | tail -1); PL=$(ls -d "$ANDROID_HOME"/platforms/android-3[5-9] | sort -V | head -1)/android.jar
V=$(grep -oP "GAME_VERSION = '\K[\d.]+" ../index.html); IFS=. read -r a b c <<< "$V.0.0"
CODE=$(( a * 10000 + b * 100 + ${c%%.*} ))
echo "LinkCraft $V (código $CODE) · $BT · $PL"
sed -e "s/@VCODE@/$CODE/" -e "s/@VNAME@/$V/" AndroidManifest.xml > "$B/AndroidManifest.xml"
cp -r assets "$B/assets"; cp ../index.html "$B/assets/index.html"
"$BT/aapt2" compile --dir res -o "$B/res.zip"
"$BT/aapt2" link -I "$PL" --manifest "$B/AndroidManifest.xml" -A "$B/assets" -o "$B/a.apk" "$B/res.zip"
mkdir -p "$B/cls" "$B/dex"
javac -source 11 -target 11 -Xlint:-options -encoding UTF-8 -classpath "$PL" -d "$B/cls" $(find src -name '*.java')
"$BT/d8" --release --min-api 21 --lib "$PL" --output "$B/dex" $(find "$B/cls" -name '*.class')
(cd "$B/dex" && zip -q "$B/a.apk" classes.dex)
"$BT/zipalign" -f -p 4 "$B/a.apk" "$OUT"
rm -rf "$B"; ls -l "$OUT"
