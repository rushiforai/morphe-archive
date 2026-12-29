#!/usr/bin/env bash
# Use the same one-off, single-entry CI keystore as the patched APK. Never publish either APK.
set -euo pipefail
[[ $# == 2 && -f $1 && ! -e $2 ]] || { echo 'Usage: build-probe.sh TEMP_KEYSTORE NEW_PROBE_APK' >&2; exit 2; }
: "${PROBE_KS_PASS:?Provide the temporary keystore password in PROBE_KS_PASS}"
export PROBE_KEY_PASS="${PROBE_KEY_PASS:-$PROBE_KS_PASS}"
src=$(cd -- "$(dirname -- "$0")" && pwd)
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:?Android SDK required}}
bt=$(find "$sdk/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -1)
platform=$(find "$sdk/platforms" -mindepth 1 -maxdepth 1 -type d -name 'android-[0-9]*' | sort -V | tail -1)
lib="$platform/android.jar"
[[ -f $lib && -x $bt/aapt2 && -x $bt/d8 ]] || { echo 'Android SDK build tools and platform required' >&2; exit 1; }
tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT
mkdir "$tmp/classes" "$tmp/dex"
javac --release 8 -encoding UTF-8 -classpath "$lib" -d "$tmp/classes" "$src/BlueITProbe.java"
"$bt/d8" --min-api 26 --lib "$lib" --output "$tmp/dex" "$tmp"/classes/dev/blueit/smoke/*.class
"$bt/aapt2" link -I "$lib" --manifest "$src/AndroidManifest.xml" -o "$tmp/probe.apk"
zip -qj "$tmp/probe.apk" "$tmp/dex/classes.dex"
"$bt/zipalign" -f 4 "$tmp/probe.apk" "$tmp/aligned.apk"
"$bt/apksigner" sign --ks "$1" --ks-pass env:PROBE_KS_PASS --key-pass env:PROBE_KEY_PASS \
    --v4-signing-enabled false --out "$2" "$tmp/aligned.apk"
"$bt/apksigner" verify "$2"
