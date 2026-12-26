#!/bin/bash
# Builds the network helper app without Gradle (aapt2 + javac + d8) and signs it with the patch keystore. The helper
# serves the app that installed it (the keyboard) and apps with its signature. An installed one takes updates with that
# signature only.
# usage: build.sh        out/gif-helper-unsigned.apk; needs a JDK and the Android SDK (ANDROID_HOME)
#        build.sh sign   out/gif-helper-$VERSION.apk from it; needs KEYSTORE and Morphe Desktop's jar (MORPHE)
set -euo pipefail
ROOT=$(cd "$(dirname "$0")" && pwd)
SDK=${ANDROID_HOME:-$HOME/Android/Sdk}
TOOLS=$(ls -d "$SDK"/build-tools/* | sort -V | tail -1)
# Raise CODE (and HelperApk.VERSION in the extension) when what the helper serves changes.
CODE=${CODE:-4}
VERSION=${VERSION:-$CODE.0.0}
mkdir -p "$ROOT/out"
UNSIGNED=$ROOT/out/gif-helper-unsigned.apk

if [ "${1:-}" = sign ]; then
    # Morphe's keystore: BouncyCastle (BKS), its defaults (empty store password, alias and key password
    # "Morphe"); the BKS provider comes from its jar.
    java -cp "$TOOLS/lib/apksigner.jar:$MORPHE" com.android.apksigner.ApkSignerTool sign \
        --ks "$KEYSTORE" --ks-type BKS --ks-pass pass: --ks-key-alias Morphe --key-pass pass:Morphe \
        --provider-class org.bouncycastle.jce.provider.BouncyCastleProvider --v4-signing-enabled false \
        --out "$ROOT/out/gif-helper-$VERSION.apk" "$UNSIGNED"
    echo "Built $ROOT/out/gif-helper-$VERSION.apk"
    exit
fi

ANDROID_JAR=${ANDROID_JAR:-$SDK/platforms/android-35/android.jar}
B=$ROOT/build
rm -rf "$B" && mkdir -p "$B/classes" "$B/dex"
"$TOOLS/aapt2" link --manifest "$ROOT/AndroidManifest.xml" -I "$ANDROID_JAR" \
    --min-sdk-version 26 --target-sdk-version 35 --version-code "$CODE" --version-name "$VERSION" \
    -o "$B/unsigned.apk"
javac -source 11 -target 11 -Xlint:-options -cp "$ANDROID_JAR" -d "$B/classes" $(find "$ROOT/src" -name '*.java')
"$TOOLS/d8" --min-api 26 --lib "$ANDROID_JAR" --output "$B/dex" $(find "$B/classes" -name '*.class')
(cd "$B/dex" && zip -q "$B/unsigned.apk" classes.dex)
"$TOOLS/zipalign" -f -p 4 "$B/unsigned.apk" "$UNSIGNED"
rm -rf "$B"
echo "Built $UNSIGNED"
