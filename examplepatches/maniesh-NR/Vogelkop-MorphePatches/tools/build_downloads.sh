#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

# --release 8 alone does not stabilize javac's synthetic lambda numbering.
# Keep the Java compiler, D8 runtime and build-tools independent of PATH.
jdk=${DOWNLOADS_JAVA_HOME:-${JAVA_HOME_21_X64:-${JAVA_HOME_21_ARM64:-${JAVA_HOME:-}}}}
if [[ -z "$jdk" ]]; then
    jdk=$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")
fi
export JAVA_HOME="$jdk" PATH="$jdk/bin:$PATH" LC_ALL=C
if [[ ! -x "$jdk/bin/javac" || $("$jdk/bin/javac" -version 2>&1) != "javac 21."* ]]; then
    echo "Set DOWNLOADS_JAVA_HOME to a JDK 21 installation" >&2
    exit 1
fi
bt=${ANDROID_HOME:?}/build-tools/37.0.0
sdk="$ANDROID_HOME/platforms/android-36/android.jar"
if [[ ! -x "$bt/d8" || ! -f "$sdk" ]]; then
    echo "Install build-tools;37.0.0 and platforms;android-36 in ANDROID_HOME" >&2
    exit 1
fi
case ${1:-} in
    ""|--check) ;;
    *) echo "Usage: bash tools/build_downloads.sh [--check]" >&2; exit 2 ;;
esac
javac -version
"$bt/d8" --version
src=extensions/downloads/src/app/template/extension/downloads
dest=patches/src/main/resources/extensions/downloads.mpe
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
javac --release 8 -encoding UTF-8 -d "$tmp/test" "$src/DownloadPolicy.java" tools/DownloadPolicyTest.java
java -cp "$tmp/test" app.template.extension.downloads.DownloadPolicyTest
javac --release 8 -encoding UTF-8 -cp "$sdk" -d "$tmp/classes" "$src"/*.java
"$bt/d8" --lib "$sdk" --min-api 26 --output "$tmp" "$tmp"/classes/app/template/extension/downloads/*.class
if [[ ${1:-} == --check ]]; then
    sha256sum "$dest" "$tmp/classes.dex"
    cmp "$dest" "$tmp/classes.dex"
    echo "PASS downloads.mpe matches the clean build byte for byte"
else
    cp "$tmp/classes.dex" "$dest"
fi
