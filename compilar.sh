#!/bin/sh
# Compila y firma Aureola OS -> build/AureolaOS.apk
set -e
cd "$(dirname "$0")"
export JAVA_HOME=${JAVA_HOME:-/opt/android-studio/jbr}
export PATH=$JAVA_HOME/bin:$PATH
BT=${ANDROID_HOME:-$HOME/Android/Sdk}/build-tools/36.0.0
JAR=${ANDROID_HOME:-$HOME/Android/Sdk}/platforms/android-36/android.jar
K=${AUREOLA_CLAVES:-$HOME/.aureola-claves}
if [ ! -f $K/firma.jks ]; then
  mkdir -p $K && (umask 077; head -c 24 /dev/urandom | base64 > $K/firma.pass)
  keytool -genkeypair -keystore $K/firma.jks -storepass:file $K/firma.pass -alias nicos -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Aureola OS"
fi
# codigo QR de la direccion de comentarios (opcional, necesita qrencode)
URL=$(sed -n 's/^window.FEEDBACK="\(.*\)";$/\1/p' assets/config.js)
rm -f assets/qr.png
if [ -n "$URL" ] && command -v qrencode >/dev/null; then qrencode -o assets/qr.png -s 10 -m 1 "$URL"; fi
rm -rf build && mkdir -p build/classes build/dex
$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -I $JAR --manifest AndroidManifest.xml -A assets -o build/base.apk build/res.zip
javac -nowarn --release 11 -cp $JAR -d build/classes $(find src -name '*.java') 2>&1
$BT/d8 --min-api 28 --lib $JAR --output build/dex $(find build/classes -name '*.class')
(cd build/dex && zip -q ../base.apk classes.dex)
$BT/zipalign -f 4 build/base.apk build/aligned.apk
$BT/apksigner sign --ks $K/firma.jks --ks-pass file:$K/firma.pass --out build/AureolaOS.apk build/aligned.apk
ls -la build/AureolaOS.apk
