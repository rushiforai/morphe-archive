#!/usr/bin/env bash
# Build the patches bundle and validate it against an original APK with morphe-desktop.
# No GitHub needed. Fingerprint resolution + a successful patch is the local pass bar.
# The result is signed with the debug key, with v1, v2 and v3 signatures.
# Runtime behavior (playback, geo, storage) still needs a real device install.
#
# Usage:
#   tools/local-test.sh <package> <version> <originals-dir>
# The originals folder holds the untouched APK, or all the split APKs, of that version.
# The debug keystore is read from $KEYSTORE (default: ~/.config/signing/android-debug/debug.keystore).
set -euo pipefail
cd "$(dirname "$0")/.."
REPO="$PWD"

[ $# -eq 3 ] || { echo "Usage: tools/local-test.sh <package> <version> <originals-dir>" >&2; exit 1; }
PKG="$1"
VER="$2"
ORIG_DIR="$(realpath "$3")"

export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/.local/share/android-sdk}"

[ -d "$ORIG_DIR" ] || { echo "No originals at $ORIG_DIR" >&2; exit 1; }

# morphe-desktop CLI, cached under XDG cache (never in the repo or home root).
CACHE="${XDG_CACHE_HOME:-$HOME/.cache}/morphe"
mkdir -p "$CACHE"
CLI="$(ls "$CACHE"/morphe-desktop-*-all.jar 2>/dev/null | sort -V | tail -1 || true)"
if [ -z "$CLI" ]; then
  echo "==> Fetching morphe-desktop CLI"
  gh release download --repo MorpheApp/morphe-desktop --pattern 'morphe-desktop-*-all.jar' --dir "$CACHE"
  CLI="$(ls "$CACHE"/morphe-desktop-*-all.jar | sort -V | tail -1)"
fi

echo "==> Building patches bundle"
./gradlew buildAndroid --no-daemon -q
# The patch bundle only, never the -sources or -javadoc artifacts the build also leaves behind.
MPP="$(ls "$REPO"/patches/build/libs/patches-*.mpp | grep -vE '\-(sources|javadoc)\.mpp$' | sort -V | tail -1)"

OUT_DIR="$REPO/build/local-test"
mkdir -p "$OUT_DIR"
BUNDLE="$OUT_DIR/$PKG-$VER.apks"
OUT="$OUT_DIR/$PKG-$VER-patched.apk"

echo "==> Bundling originals from $ORIG_DIR"
rm -f "$BUNDLE"
( cd "$ORIG_DIR" && zip -q -0 "$BUNDLE" ./*.apk )

KS="${KEYSTORE:-$HOME/.config/signing/android-debug/debug.keystore}"
echo "==> Patching and validating $PKG $VER"
java -jar "$CLI" patch -p "$MPP" --validate \
  --keystore "$KS" --keystore-password android \
  --keystore-entry-alias androiddebugkey --keystore-entry-password android \
  -o "$OUT" "$BUNDLE"

# morphe-desktop signs with APK Signature Scheme v2 only. Android 6 (API 23) needs a v1 (JAR)
# signature, so sign again with apksigner, same key, with v1, v2 and v3.
BUILD_TOOLS="$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)"
echo "==> Signing again with v1, v2 and v3"
"$BUILD_TOOLS/zipalign" -f -p 4 "$OUT" "$OUT.aligned"
"$BUILD_TOOLS/apksigner" sign --ks "$KS" --ks-pass pass:android --key-pass pass:android \
  --ks-key-alias androiddebugkey --v1-signing-enabled true --v2-signing-enabled true \
  --v3-signing-enabled true --min-sdk-version 23 --out "$OUT" "$OUT.aligned"
rm -f "$OUT.aligned" "$OUT.idsig"
"$BUILD_TOOLS/apksigner" verify --min-sdk-version 23 "$OUT"

echo
echo "==> OK. Patched APK: $OUT"
echo "    Install on the device:  adb -s <serial> install \"$OUT\""
