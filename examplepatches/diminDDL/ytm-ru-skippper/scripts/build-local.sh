#!/bin/bash
set -euo pipefail
# Builds the bundle and patches a local APK with it and the official patches:
#   scripts/build-local.sh youtube-music-9.40.51.apk
# Every variable below can be overridden with an environment variable of the same name.
APK=$(realpath "${1:?Usage: build-local.sh <apk>}")
DESKTOP=${DESKTOP:-/tmp/morphe-desktop-2.10.0-dev.6-all.jar}
OFFICIAL_MPP=${OFFICIAL_MPP:-/tmp/patches-2.9.0-dev.9.mpp}
# A throwaway keystore for test installs, created if missing.
KEYSTORE=${KEYSTORE:-/tmp/ytm-ru-skippper-test.keystore}
# OFFICIAL=defaults applies the official default patches too, which include Settings > Morphe.
# OFFICIAL=minimal applies only MicroG support, so the skipper runs with its default settings.
OFFICIAL=${OFFICIAL:-defaults}
# A package name that starts with app.morphe. installs next to an existing patched app.
CLONE=${CLONE:-}
JAVA=${JAVA_HOME:+$JAVA_HOME/bin/}java

cd "$(dirname "$0")/.."
./gradlew :patches:buildAndroid
version=$(sed -n 's/^version *= *//p' gradle.properties)
output=$PWD/build/local
mkdir -p "$output"

if [ ! -f "$KEYSTORE" ]; then
    "${JAVA%java}keytool" -genkeypair -keystore "$KEYSTORE" -storetype PKCS12 -storepass android \
        -alias Morphe -keyalg RSA -validity 10000 -dname CN=test
fi

selection=()
official=(-e 'MicroG support')
if [ "$OFFICIAL" = minimal ]; then selection+=(--exclusive); fi
if [ -n "$CLONE" ]; then official+=(-e 'Clone app' -O "packageName=$CLONE"); fi
"$JAVA" -Xmx3g -jar "$DESKTOP" patch "${selection[@]}" --validate \
    -p "patches/build/libs/patches-$version.mpp" -e 'Auto-skip russian tracks' -e 'Playback metadata probe' \
    -p "$OFFICIAL_MPP" "${official[@]}" \
    --keystore="$KEYSTORE" --keystore-password=android --keystore-entry-password=android \
    -o "$output/ytm-ru-skippper-$version.apk" "$APK"
echo "Patched APK: $output/ytm-ru-skippper-$version.apk"
