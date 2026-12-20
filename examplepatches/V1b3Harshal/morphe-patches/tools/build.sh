#!/usr/bin/env bash
# Build dist/patches-<version>.mpp from the Kotlin sources.
# The bundle contains classes.dex (Morphe Manager 2.8+) and its manifest.
# Usage: tools/build.sh [version]
set -euo pipefail
cd "$(dirname "$0")/.."
source tools/lib.sh

VERSION="${1:-$(cat VERSION)}"
ensure_toolchain

echo "Compiling patches..."
rm -rf "$BUILD_DIR/classes" "$BUILD_DIR/dex"
mkdir -p "$BUILD_DIR/classes"
"$KOTLINC" -nowarn -jvm-target 11 -classpath "$MORPHE_JAR" \
    -d "$BUILD_DIR/classes" \
    patches/src/main/kotlin/app/v1b3harshal/patches/vpngate \
    patches/src/main/kotlin/app/v1b3harshal/patches/imou

# Keep a classes-only jar for tools/gen-list.sh, which runs on the desktop JVM.
jar cf "$BUILD_DIR/patches-classes.jar" -C "$BUILD_DIR/classes" .

echo "Dexing..."
mapfile -t CLASS_FILES < <(find "$BUILD_DIR/classes" -name '*.class' -print)
dex_classes "$BUILD_DIR/dex" "${CLASS_FILES[@]}"

{
    echo "Manifest-Version: 1.0"
    echo "Name: V1b3Harshal Patches"
    echo "Description: Custom Morphe patches for VPN Gate and Imou Life"
    echo "Version: $VERSION"
    echo "Timestamp: $(date +%s000)"
    echo "Source: https://github.com/V1b3Harshal/morphe-patches"
    echo "Author: V1b3Harshal"
    echo "Contact: https://github.com/V1b3Harshal"
    echo "Website: https://github.com/V1b3Harshal/morphe-patches"
    echo "License: GPLv3"
    pv="$(patcher_version)"
    [ -n "$pv" ] && echo "Patcher-Version: $pv"
} > "$MANIFEST"

mkdir -p "$DIST_DIR"
OUT="$DIST_DIR/patches-$VERSION.mpp"
rm -f "$OUT"
# Ship classes and classes.dex: Manager 2.8+ requires dex entries, while the
# desktop CLI and older managers load the class files.
jar cfm "$OUT" "$MANIFEST" \
    -C "$BUILD_DIR/classes" . \
    -C "$BUILD_DIR/dex" . \
    -C "$ROOT" extensions/imou-evidence.mpe
echo "Built $OUT"
