#!/usr/bin/env bash
# Regenerate patches-list.json from the built bundle.
# Usage: tools/gen-list.sh [version]
set -euo pipefail
cd "$(dirname "$0")/.."
source tools/lib.sh

VERSION="${1:-$(cat VERSION)}"
ensure_toolchain
[ -f "$BUILD_DIR/patches-classes.jar" ] || { echo "Run tools/build.sh $VERSION first." >&2; exit 1; }

rm -rf "$BUILD_DIR/genlist"
mkdir -p "$BUILD_DIR/genlist"
"$KOTLINC" -nowarn -classpath "$MORPHE_JAR" -d "$BUILD_DIR/genlist" tools/GenList.kt
java -cp "$BUILD_DIR/genlist:$MORPHE_JAR" tools.GenListKt \
    "$BUILD_DIR/patches-classes.jar" "$VERSION" patches-list.json
