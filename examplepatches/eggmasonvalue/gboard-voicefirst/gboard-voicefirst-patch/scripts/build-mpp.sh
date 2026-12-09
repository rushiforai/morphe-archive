#!/usr/bin/env bash
set -euo pipefail

SCRIPTS_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PATCH_ROOT="$(cd "$SCRIPTS_DIR/.." && pwd)"
WORKSPACE_ROOT="$(cd "$PATCH_ROOT/.." && pwd)"

TOOLS_DIR="${TOOLS_DIR:-$WORKSPACE_ROOT/tools}"
KOTLINC_BIN="${KOTLINC_BIN:-$TOOLS_DIR/kotlinc/bin/kotlinc}"
D8_BIN="${D8_BIN:-$TOOLS_DIR/sdk/build-tools/35.0.0/d8}"
ANDROID_JAR="${ANDROID_JAR:-$TOOLS_DIR/sdk/platforms/android-35/android.jar}"
PATCHER_JAR="${PATCHER_JAR:-$TOOLS_DIR/patcher.jar}"

BUILD_DIR="$PATCH_ROOT/build"
EXT_OUT="$BUILD_DIR/extension"
PATCH_CLASSES="$BUILD_DIR/patchclasses"
PATCH_DEX="$BUILD_DIR/patchdex"
MPP_STAGE="$BUILD_DIR/mpp"
MPP_OUT="$PATCH_ROOT/patches/GboardVoiceFirst.mpp"
VERSION="$(grep -E '^version\s*=' "$PATCH_ROOT/gradle.properties" | cut -d'=' -f2 | tr -d ' ')"

echo "==> 1/4 Building extension (.rve dex)"
mkdir -p "$EXT_OUT/classes" "$PATCH_CLASSES" "$PATCH_DEX" "$MPP_STAGE"
rm -rf "$EXT_OUT/classes"/*
find "$PATCH_ROOT/extensions/extension/src/main/java" -name "*.java" > "$BUILD_DIR/extension-sources.txt"
javac -nowarn -encoding UTF-8 -source 17 -target 17 \
    -d "$EXT_OUT/classes" -cp "$ANDROID_JAR" "@$BUILD_DIR/extension-sources.txt"
jar cf "$EXT_OUT/ext.jar" -C "$EXT_OUT/classes" .
"$D8_BIN" --release --min-api 29 --lib "$ANDROID_JAR" --output "$EXT_OUT" "$EXT_OUT/ext.jar"

echo "==> 2/4 Compiling Kotlin patches"
rm -rf "$PATCH_CLASSES"/*
find "$PATCH_ROOT/patches/src/main/kotlin" -name "*.kt" > "$BUILD_DIR/patch-sources.txt"
"$KOTLINC_BIN" -nowarn -Xcontext-parameters \
    -cp "$PATCHER_JAR" \
    -d "$PATCH_CLASSES" "@$BUILD_DIR/patch-sources.txt"

echo "==> 3/4 Building patch DEX"
rm -rf "$PATCH_DEX"/*
"$D8_BIN" --release --min-api 29 --lib "$PATCHER_JAR" --output "$PATCH_DEX" \
    $(find "$PATCH_CLASSES" -name "*.class")

echo "==> 4/4 Assembling $MPP_OUT"
rm -rf "$MPP_STAGE"/*
mkdir -p "$MPP_STAGE/extensions" "$MPP_STAGE/META-INF"

ABOUT_FILE="$PATCH_ROOT/patches/about.properties"
about_value() {
    sed -n "s/^$1=//p" "$ABOUT_FILE" | head -1
}

cat > "$MPP_STAGE/META-INF/MANIFEST.MF" <<EOF
Manifest-Version: 1.0
Name: $(about_value name)
Description: $(about_value description)
Version: $VERSION
Timestamp: $(date +%s000)
Source: $(about_value source)
Author: $(about_value author)
Contact: $(about_value contact)
Website: $(about_value website)
License: $(about_value license)
Patcher-Version: 1.8.0
EOF

cp "$PATCH_DEX/classes.dex" "$MPP_STAGE/classes.dex"
cp "$EXT_OUT/classes.dex" "$MPP_STAGE/extensions/voicefirst-extension.rve"
if [[ -f "$PATCH_CLASSES/META-INF/main.kotlin_module" ]]; then
    cp "$PATCH_CLASSES/META-INF/main.kotlin_module" "$MPP_STAGE/META-INF/patches.kotlin_module"
fi
cp -R "$PATCH_CLASSES/com" "$MPP_STAGE/com"
cp "$PATCH_ROOT/patches-list.json" "$PATCH_ROOT/patches-bundle.json" "$MPP_STAGE/"

mkdir -p "$(dirname "$MPP_OUT")"
rm -f "$MPP_OUT"
python3 - "$MPP_STAGE" "$MPP_OUT" <<'PY'
import os, sys, zipfile
stage, out = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(out, "w", compression=zipfile.ZIP_DEFLATED) as zf:
    for root, dirs, files in os.walk(stage):
        dirs.sort()
        for fn in sorted(files):
            full = os.path.join(root, fn)
            rel = os.path.relpath(full, stage)
            zf.write(full, rel)
PY
echo "==> Built $MPP_OUT ($(du -h "$MPP_OUT" | cut -f1))"
