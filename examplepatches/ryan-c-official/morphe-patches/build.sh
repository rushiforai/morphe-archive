#!/usr/bin/env bash
# Build a Morphe patch bundle (.mpp) from this repo's Kotlin sources.
#
# Produces everything Morphe Manager needs to consume the repo as a patch source:
#   build/morphe-patches-<version>.mpp   dex inside, Ed25519-signed
#   patches-bundle.json                  manifest the manager reads from `main`
#
# Requirements, all installed persistently under /opt/data/home/.apkmod:
#   lib/kotlin/kotlinc          Kotlin 2.5.0 compiler
#   jdk                         JDK 17 (class file 61; Morphe rejects newer)
#   lib/morphe-desktop-all.jar  patcher API + PatchBundleSignature + BouncyCastle
#   lib/bt30/android-11/d8      dexer (ART loads no class files)
#
# Usage: ./build.sh [output.mpp]
set -euo pipefail

REPO_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APKMOD="${APKMOD_ROOT:-/opt/data/home/.apkmod}"
KOTLINC="$APKMOD/lib/kotlin/kotlinc/bin/kotlinc"
export JAVA_HOME="$APKMOD/jdk"
JAVA="$JAVA_HOME/bin/java"
JAR="$JAVA_HOME/bin/jar"
D8="$APKMOD/lib/r8.jar"
PATCHER_JAR="$APKMOD/lib/morphe-desktop-all.jar"
SRC="$REPO_DIR/patches/src/main/kotlin"
EXT_SRC="$REPO_DIR/extensions/extension/src/main/java"
BUILD="$REPO_DIR/build"
STAGE="$BUILD/stage"
KEYFILE="${MORPHE_SIGNING_KEY:-$APKMOD/keystore/morphe-patches.pem}"
PUBFILE="$REPO_DIR/morphe-signing.pub"

export PATH="$JAVA_HOME/bin:$PATH"

VERSION="$(sed -n 's/^version=//p' "$REPO_DIR/patches/patch-bundle.properties")"
PATCHER_VERSION="$(sed -n 's/^patcherVersion=//p' "$REPO_DIR/patches/patch-bundle.properties")"
OUT="${1:-$BUILD/morphe-patches-$VERSION.mpp}"

rm -rf "$BUILD/kt" "$BUILD/dex" "$STAGE"
mkdir -p "$BUILD/kt" "$BUILD/dex" "$STAGE/META-INF/morphe"

echo "==> compiling Kotlin"
mapfile -t SOURCES < <(find "$SRC" -name '*.kt' -print)
"$KOTLINC" -nowarn -jvm-target 17 -cp "$PATCHER_JAR" \
    -d "$BUILD/kt" "${SOURCES[@]}"

echo "==> dexing (ART cannot load class files)"
# d8 ships as a plain jar here, so it is run through java rather than its wrapper.
"$JAVA" -cp "$D8" com.android.tools.r8.D8 --release --min-api 26 --classpath "$PATCHER_JAR" \
    --output "$BUILD/dex" \
    $(find "$BUILD/kt" -name '*.class' -print)
echo "==> staging bundle"
cp -r "$BUILD/kt/." "$STAGE/"
cp "$BUILD/dex/classes.dex" "$STAGE/classes.dex"

# Extension dex, loaded by extendWith("extensions/extension.mpe") in patches that
# need code the target app does not already have (e.g. Wispr Flow's
# RecognitionService). It is a plain dex stored at that path inside the .mpp - the
# patcher resolves it as a classpath resource through the bundle classloader.
echo "==> compiling extension"
mapfile -t EXT_SOURCES < <(find "$EXT_SRC" -name '*.java' -print)
rm -rf "$BUILD/ext-classes" "$BUILD/ext-dex"
mkdir -p "$BUILD/ext-classes" "$BUILD/ext-dex" "$STAGE/extensions"
# Prefer the newest installed platform; the extension only uses stable framework APIs.
ANDROID_JAR="$(ls -d "$APKMOD"/android-sdk/platforms/android-*/android.jar 2>/dev/null | sort -V | tail -1)"
[[ -n "$ANDROID_JAR" ]] || { echo "no android.jar under $APKMOD/android-sdk/platforms" >&2; exit 1; }
"$JAVA_HOME/bin/javac" -source 17 -target 17 -cp "$ANDROID_JAR" \
    -d "$BUILD/ext-classes" "${EXT_SOURCES[@]}"
"$JAVA" -cp "$D8" com.android.tools.r8.D8 --release --min-api 26 --classpath "$ANDROID_JAR" \
    --output "$BUILD/ext-dex" \
    $(find "$BUILD/ext-classes" -name '*.class' -print)
cp "$BUILD/ext-dex/classes.dex" "$STAGE/extensions/extension.mpe"

# One FQCN per line, after the two header lines. Generated, so a new patch file
# can never be forgotten here.
{
    echo "version=1"
    echo "max-class-file-version=61"
    find "$BUILD/kt" -name '*PatchKt.class' -o -name '*Kt.class' | sed \
        -e "s|$BUILD/kt/||" -e 's|/|.|g' -e 's|\.class$||' | sort
} > "$STAGE/META-INF/morphe/patch-classes"

cat > "$STAGE/META-INF/MANIFEST.MF" <<EOF
Manifest-Version: 1.0
Name: Ryan's Morphe Patches
Description: Custom Morphe patches
Version: $VERSION
Timestamp: $(date +%s000)
Source: https://github.com/ryan-c-official/morphe-patches
Author: ryan-c-official
Contact: https://github.com/ryan-c-official
Website: https://github.com/ryan-c-official/morphe-patches
License: GNU General Public License v3.0
Patcher-Version: $PATCHER_VERSION
EOF

echo "==> packaging (unsigned)"
UNSIGNED="$BUILD/unsigned.mpp"
( cd "$STAGE" && "$JAR" cfm "$UNSIGNED" META-INF/MANIFEST.MF classes.dex app META-INF/morphe extensions )

if [[ -f "$KEYFILE" ]]; then
    echo "==> signing (Ed25519)"
    cp "$UNSIGNED" "$OUT"
    "$JAVA" -cp "$PATCHER_JAR" "$REPO_DIR/scripts/SignBundle.java" "$OUT" "$KEYFILE" > "$BUILD/sign.out"
    sed -n 's/^public_key=//p' "$BUILD/sign.out" > "$PUBFILE"
    grep -q . "$PUBFILE" || { echo "signing produced no public key" >&2; exit 1; }
    echo "    public key -> $PUBFILE"
else
    echo "!! no signing key at $KEYFILE, leaving bundle UNSIGNED" >&2
    cp "$UNSIGNED" "$OUT"
fi

rm -f "$UNSIGNED"

echo "==> built $OUT"
"$JAVA_HOME/bin/jar" tf "$OUT" | grep -E 'META-INF/(MANIFEST|morphe)|\.dex$'
