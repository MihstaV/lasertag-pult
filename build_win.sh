#!/bin/bash
# Сборка APK на Windows (Git Bash) без Gradle: aapt + javac + d8 + apksigner.
#   bash build_win.sh   -> out/LT_Pult.apk
# Инструменты в %USERPROFILE%\tools: JDK 17 (Temurin), Android build-tools 34, platform android-23 (android.jar).
set -e
T="$(cygpath -u "$USERPROFILE")/tools"
JDK=$(ls -d "$T"/jdk-17* | head -1)
BT="$T/build-tools/android-14"
AJ="$T/android/android-6.0/android.jar"
export JAVA_HOME="$JDK" PATH="$JDK/bin:$PATH"
R=$(cd "$(dirname "$0")" && pwd)
B="$R/build"
KS="$R/release.keystore"
rm -rf "$B"
mkdir -p "$B/classes" "$B/gen" "$B/dex" "$R/out"

if [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -storepass "${KS_PASS:?set KS_PASS}" -keypass "${KS_PASS:?set KS_PASS}" -alias pult \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=LT Pult" > /dev/null
fi

"$BT/aapt.exe" package -f -m -J "$B/gen" -M "$R/AndroidManifest.xml" -S "$R/res" -I "$AJ"
find "$R/src" "$B/gen" -name '*.java' | while read -r f; do echo "\"$(cygpath -m "$f")\""; done > "$B/sources.txt"
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$AJ" -classpath "$(cygpath -w "$BT/core-lambda-stubs.jar")" -Xlint:-options -nowarn -d "$B/classes" @"$B/sources.txt"
(cd "$B/classes" && jar cf "$B/classes.jar" .)
"$BT/d8.bat" --release --min-api 21 --lib "$AJ" --output "$B/dex" "$B/classes.jar"
"$BT/aapt.exe" package -f -M "$R/AndroidManifest.xml" -S "$R/res" -I "$AJ" -F "$B/app.unsigned.apk"
(cd "$B/dex" && "$BT/aapt.exe" add "$B/app.unsigned.apk" classes.dex > /dev/null)
"$BT/zipalign.exe" -f 4 "$B/app.unsigned.apk" "$B/app.aligned.apk"
"$BT/apksigner.bat" sign --ks "$KS" --ks-pass pass:"${KS_PASS:?set KS_PASS}" --ks-key-alias pult --out "$R/out/LT_Pult.apk" "$B/app.aligned.apk"
"$BT/apksigner.bat" verify "$R/out/LT_Pult.apk" && echo "BUILD OK: $(stat -c %s "$R/out/LT_Pult.apk") bytes"
