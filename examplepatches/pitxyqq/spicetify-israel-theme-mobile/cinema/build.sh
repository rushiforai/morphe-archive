#!/usr/bin/env bash
# Builds the Israel Cinema patch bundle: cinema/dist/israel-cinema-<version>.mpp
#
# Needs Java 21 and these environment variables:
#   ANDROID_HOME  an Android SDK with platform 36 and build-tools 36.0.0
#   KOTLIN_HOME   a Kotlin 2.3 compiler
#   MORPHE_JAR    morphe-desktop-2.4.0-all.jar
set -euo pipefail
cd "$(dirname "$0")"

version="$(cat VERSION)"
android="$ANDROID_HOME/platforms/android-36/android.jar"
d8="$ANDROID_HOME/build-tools/36.0.0/lib/d8.jar"
out="$PWD/build"
rm -rf "$out" dist
mkdir -p "$out/extension" "$out/patch" "$out/bundle/extensions" dist

echo "== Effects"
find src/main -name '*.java' > "$out/sources.txt"
javac --release 11 -Xlint:-options -encoding UTF-8 -classpath "$android" -d "$out/extension" @"$out/sources.txt"
jar cf "$out/extension.jar" -C "$out/extension" .
java -cp "$d8" com.android.tools.r8.D8 --release --min-api 30 --lib "$android" --output "$out" "$out/extension.jar"
mv "$out/classes.dex" "$out/bundle/extensions/israel-cinema.dex"

echo "== Patch"
java -cp "$KOTLIN_HOME/lib/kotlin-compiler.jar" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
    -kotlin-home "$KOTLIN_HOME" -jvm-target 11 -Xmetadata-version=2.2.0 \
    -classpath "$MORPHE_JAR" -d "$out/patch" src/patch/*.kt
jar cf "$out/patch.jar" -C "$out/patch" .
# Morphe Desktop loads the JVM classes, and Morphe Manager on the phone loads classes.dex.
java -cp "$d8" com.android.tools.r8.D8 --release --min-api 26 --lib "$android" --classpath "$MORPHE_JAR" \
    --output "$out/bundle" "$out/patch.jar"

cat > "$out/MANIFEST.MF" <<MANIFEST
Name: Israel Cinema
Description: Cinematic effects for Spotify on Android
Version: $version
Source: https://github.com/pitxyqq/spicetify-israel-theme-mobile
Author: pitxyqq
MANIFEST
jar cfm "dist/israel-cinema-$version.mpp" "$out/MANIFEST.MF" -C "$out/patch" . -C "$out/bundle" .
ls -l dist
