#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
src=extensions/extension/src/main/java/dev/filmcraft/extension/neofilm
version=$(sed -nE 's/^version[[:space:]]*=[[:space:]]*([^[:space:]]+).*/\1/p' gradle.properties | head -n 1)
mkdir -p "$classes/gen/dev/filmcraft/extension"
cat > "$classes/gen/dev/filmcraft/extension/BuildConfig.java" <<EOF
package dev.filmcraft.extension;
public final class BuildConfig {
    public static final String FILMCRAFT_VERSION = "${version:-1.4.0-dev}";
}
EOF
javac -d "$classes" "$classes/gen/dev/filmcraft/extension/BuildConfig.java" \
    "$src"/{AnalogImperfectionsEngine,ColorLab,NeoFilmPrefs,FilmCraftConfig}.java \
    tests/color-lab/android/{content,graphics}/*.java tests/color-lab/PrefsTest.java \
    tests/analog/android/graphics/*.java tests/analog/AnalogTest.java
java -Djava.awt.headless=true -ea -cp "$classes" dev.filmcraft.extension.neofilm.AnalogTest "$@"
