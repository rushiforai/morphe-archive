#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
# Use an installed Gradle 9.x on Android/Termux, or pinned Gradle on a normal Linux/macOS host.
if [[ -n "${GRADLE_BIN:-}" ]]; then g="$GRADLE_BIN"
elif command -v gradle >/dev/null; then g=gradle
else
  version=9.9.4
  cache="${XDG_CACHE_HOME:-$HOME/.cache}/widgetify-patches"
  mkdir -p "$cache"
  g="$cache/gradle-$version/bin/gradle"
  if [[ ! -f "$g" ]]; then
    archive="$cache/gradle-$version-bin.zip"
    curl -fL --retry 2 "https://services.gradle.org/distributions/gradle-$version-bin.zip" -o "$archive"
    printf '%s  %s\n' b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b "$archive" | sha256sum -c -
    unzip -qo "$archive" -d "$cache"
  fi
fi
java -version
"$g" :patches:buildAndroid --stacktrace
mpp="patches/build/libs/Widgetify-Patches-1.0.0.mpp"
[[ -s "$mpp" ]] || { echo 'No .mpp generated' >&2; exit 1; }
if [[ -d /storage/emulated/0/Download && -w /storage/emulated/0/Download ]]; then out=/storage/emulated/0/Download; else out="$PWD/out"; mkdir -p "$out"; fi
cp "$mpp" "$out/Widgetify-Patches-1.0.0.mpp"
printf 'MPP: %s\n' "$out/Widgetify-Patches-1.0.0.mpp"
