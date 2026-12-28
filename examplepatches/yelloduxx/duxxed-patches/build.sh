#!/bin/bash
set -eu
cd "$(dirname "$0")"
: "${JAVA_HOME:=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home}"
: "${ANDROID_HOME:=$HOME/Library/Android/sdk}"
export JAVA_HOME ANDROID_HOME
export PATH="$JAVA_HOME/bin:$PATH"
compiler="${KOTLINC:-kotlinc}"
sdk="$ANDROID_HOME/build-tools/36.0.0"
mkdir -p build
jarfile="${MORPHE_JAR:-build/morphe-desktop-2.9.0-all.jar}"
if [ ! -s "$jarfile" ]; then
  curl -fL --retry 3 https://github.com/MorpheApp/morphe-desktop/releases/download/v2.9.0/morphe-desktop-2.9.0-all.jar -o "$jarfile"
fi
echo "3da858a137836cf0c98499183320d8689a4df90c7fc62e560156ff6c9d4b54bd  $jarfile" | shasum -a 256 -c -
tmp=$(mktemp -d "$PWD/build/work.XXXXXX")
trap 'rm -rf "$tmp"' EXIT
version=$(cat VERSION)
mkdir -p "$tmp/assets/META-INF/morphe"
cp -R assets/. "$tmp/assets/"
mkdir -p "$tmp/dex"
"$compiler" -J-Xmx1g -language-version 2.2 -no-stdlib -no-reflect -jvm-target 17 -classpath "$jarfile" -d "$tmp/code.jar" Common.kt Patches.kt
"$sdk/d8" --min-api 26 --lib "$ANDROID_HOME/platforms/android-36/android.jar" --classpath "$jarfile" --output "$tmp/dex" "$tmp/code.jar"
printf 'version=1\nmax-class-file-version=61\nduxxed.PatchesKt\n' > "$tmp/assets/META-INF/morphe/patch-classes"
printf 'Name: Едадил — Выбор версии\nVersion: %s\nAuthor: duxxed\nDescription: Edadeal 26.50.0 ARM and ARM64\n' "$version" > "$tmp/manifest"
jar ufm "$tmp/code.jar" "$tmp/manifest" -C "$tmp/assets" . -C "$tmp/dex" classes.dex
bundle="duxxed-patches-$version.mpp"
mv "$tmp/code.jar" "$bundle"
shasum -a 256 "$bundle" > SHA256SUMS
