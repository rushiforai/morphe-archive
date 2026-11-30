#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
src=extensions/extension/src/main/java/dev/filmcraft/extension/neofilm
javac -d "$classes" "$src"/{AnalogImperfectionsEngine,ColorLab,NeoFilmPrefs,FilmCraftConfig}.java \
    tests/color-lab/android/{content,graphics}/*.java tests/color-lab/PrefsTest.java \
    tests/analog/android/graphics/*.java tests/analog/AnalogTest.java
java -Djava.awt.headless=true -ea -cp "$classes" dev.filmcraft.extension.neofilm.AnalogTest "$@"
