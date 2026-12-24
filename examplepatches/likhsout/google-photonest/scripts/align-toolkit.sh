#!/usr/bin/env bash
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
DEXLIB2_JAR=$(find "$HOME/.gradle/caches/modules-2/files-2.1" -name "smali-dexlib2*.jar" 2>/dev/null | grep -v sources | head -n 1)
GUAVA_JAR=$(find "$HOME/.gradle/caches/modules-2/files-2.1" -name "guava*.jar" 2>/dev/null | grep -v sources | head -n 1)
[[ -n "$DEXLIB2_JAR" && -n "$GUAVA_JAR" ]] || { echo "Error: smali-dexlib2/guava jars missing in ~/.gradle/caches (run ./gradlew build first)." >&2; exit 1; }

VERSION_ONLY=false
[[ "$1" == "--version-only" ]] && { VERSION_ONLY=true; shift; }
TARGET_APK="${1:-$(ls -1 "$REPO_DIR"/../stock_apks/*photos*.apk "$REPO_DIR"/stock_apks/*photos*.apk 2>/dev/null | sort -V | tail -n 1 || true)}"
[[ -n "$TARGET_APK" && -f "$TARGET_APK" ]] || { echo "Usage: $0 [--version-only] <path-to-photos.apk> [ToolkitMappings.java]" >&2; exit 1; }

BIN_DIR="$HOME/.cache/morphe-toolkit-aligner"; mkdir -p "$BIN_DIR"
if [[ ! -f "$BIN_DIR/app/morphe/scripts/ToolkitAligner.class" || "$SCRIPT_DIR/ToolkitAligner.java" -nt "$BIN_DIR/app/morphe/scripts/ToolkitAligner.class" ]]; then
  javac -cp "$DEXLIB2_JAR:$GUAVA_JAR" -d "$BIN_DIR" "$SCRIPT_DIR/ToolkitAligner.java"
fi

if [[ "$VERSION_ONLY" == true ]]; then
  java -cp "$BIN_DIR:$DEXLIB2_JAR:$GUAVA_JAR" app.morphe.scripts.ToolkitAligner --version-only "$TARGET_APK"
  exit 0
fi

MAPPINGS_FILE="${2:-$REPO_DIR/extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/toolkit/ToolkitMappings.java}"
java -cp "$BIN_DIR:$DEXLIB2_JAR:$GUAVA_JAR" app.morphe.scripts.ToolkitAligner "$TARGET_APK" "$MAPPINGS_FILE"
