#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
src=extensions/extension/src/main/java/dev/filmcraft/extension/neofilm
tests=tests/color-lab
version=$(sed -nE 's/^version[[:space:]]*=[[:space:]]*([^[:space:]]+).*/\1/p' gradle.properties | head -n 1)
mkdir -p "$classes/gen/dev/filmcraft/extension"
cat > "$classes/gen/dev/filmcraft/extension/BuildConfig.java" <<EOF
package dev.filmcraft.extension;
public final class BuildConfig {
    public static final String FILMCRAFT_VERSION = "${version:-1.4.0-dev}";
}
EOF
javac -d "$classes" "$classes/gen/dev/filmcraft/extension/BuildConfig.java" \
    "$src"/{ColorLab,ColorLabCatalog,ColorLabSelection,NeoFilmPrefs,FilmCraftConfig,ExportFilenameHook,UpdateReminder}.java \
    "$tests"/android/{content,graphics,os,util}/*.java "$tests"/{film,lut3d}/*.java "$tests"/*Test.java
for suite in ColorLabTest PrefsTest NativeCubeTest NativeSelectionTest CompatibilityTest; do
    java -ea -cp "$classes" "dev.filmcraft.extension.neofilm.$suite"
done
