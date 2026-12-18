#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MODE="${1:-stacked}" # stacked | standalone
DEV_PKG="${DEV_PKG:-dev.coloros17.gboard.dev}"
DEV_NAME="${DEV_NAME:-Gboard ColorOS17}"
BASE_XAPK="$ROOT/tools/base/gboard-18.8.3.xapk"
MORPHE_JAR="$ROOT/tools/morphe-desktop.jar"
JASON_MPP="$ROOT/tools/gboard-patches-5.1.0.mpp"
KEYSTORE="$ROOT/tools/dev.keystore"
OUT_APK="$ROOT/build/gboard-coloros17-${MODE}.apk"

mkdir -p "$ROOT/build"

echo "==> [1/3] Building ColorOS 17 Morphe patch bundle (.mpp)..."
(cd "$ROOT" && ./gradlew :patches:buildAndroid)

OUR_MPP="$(ls -t "$ROOT"/patches/build/libs/*.mpp | head -n 1)"
echo "    Built: $OUR_MPP"

echo "==> [2/3] Patching Gboard ($MODE mode)..."
if [ "$MODE" = "standalone" ]; then
  java -jar "$MORPHE_JAR" patch \
    -p "$OUR_MPP" \
    --keystore "$KEYSTORE" \
    --keystore-password coloros17dev \
    --keystore-entry-alias coloros17 \
    --keystore-entry-password coloros17dev \
    --out "$OUT_APK" \
    "$BASE_XAPK"
else
  # Stacked with jasonwu1994/Gboard-patches (keeps Rambler / Advanced Voice, AI Writing, Clipboard, etc.)
  # Disables jasonwu's Frosted Glass & Rounded Keyboard Panel so ColorOS 17 cleanly owns the glass UI.
  java -jar "$MORPHE_JAR" patch \
    -p "$JASON_MPP" \
      -d "Frosted Glass" \
      -d "Rounded Keyboard Panel" \
      -e "Package Rename" \
        -O "package_name=$DEV_PKG" \
        -O "app_display_name=$DEV_NAME" \
    -p "$OUR_MPP" \
    --keystore "$KEYSTORE" \
    --keystore-password coloros17dev \
    --keystore-entry-alias coloros17 \
    --keystore-entry-password coloros17dev \
    --out "$OUT_APK" \
    "$BASE_XAPK"
fi

echo "==> [3/3] Installing to connected device via ADB..."
adb install -r "$OUT_APK"
echo "==> Done! Installed $OUT_APK ($DEV_PKG)"
