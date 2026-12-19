#!/usr/bin/env bash
# Builds the stand-in app and applies the real patch bundle to it: cinema/build/harness-patched.apk
set -euo pipefail
cd "$(dirname "$0")"

android="$ANDROID_HOME/platforms/android-36/android.jar"
tools="$ANDROID_HOME/build-tools/36.0.0"
out="$PWD/../build/harness"
rm -rf "$out"
mkdir -p "$out/gen" "$out/classes" "$out/dex"

"$tools/aapt2" compile --dir res -o "$out/res.zip"
"$tools/aapt2" link -I "$android" --manifest AndroidManifest.xml --java "$out/gen" -o "$out/app.apk" "$out/res.zip"
javac --release 11 -Xlint:-options -classpath "$android" -d "$out/classes" $(find src "$out/gen" -name '*.java')
jar cf "$out/classes.jar" -C "$out/classes" .
java -cp "$tools/lib/d8.jar" com.android.tools.r8.D8 --min-api 30 --lib "$android" --output "$out/dex" "$out/classes.jar"
(cd "$out/dex" && zip -q ../app.apk classes.dex)
"$tools/zipalign" -f 4 "$out/app.apk" "$out/aligned.apk"
keytool -genkeypair -keystore "$out/test.jks" -storepass harness -alias test -keyalg RSA -validity 30 -dname CN=harness 2>/dev/null
"$tools/apksigner" sign --ks "$out/test.jks" --ks-pass pass:harness --out "$out/harness.apk" "$out/aligned.apk"

java -jar "$MORPHE_JAR" patch -p ../dist/israel-cinema-*.mpp -e "Israel Cinema" --force \
    -t "$out/tmp" -o "$PWD/../build/harness-patched.apk" "$out/harness.apk" 2>&1 | tee "$out/patch.log"
grep -q 'Israel Cinema' "$out/patch.log"
if grep -E "keeps Spotify's colors|wasn't found" "$out/patch.log"; then exit 1; fi
[ "$(grep -c 'Israel Cinema hook:' "$out/patch.log")" -eq 7 ]
"$tools/dexdump" -l plain "$PWD/../build/harness-patched.apk" | grep -q 'Lapp/israel/cinema/IsraelCinema;'
