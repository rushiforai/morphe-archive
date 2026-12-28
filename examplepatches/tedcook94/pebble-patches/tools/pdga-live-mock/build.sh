#!/usr/bin/env bash
# Builds build/pdga-mock.apk: PDGA Live with Pebble support and all traffic sent to the fake server.
# The mock patch is only in the source tree while this runs, so it can't end up in a release.
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
root=$(cd "$here/../.." && pwd)
patch_file=$root/patches/src/main/kotlin/app/pebblepatches/patches/pdgalive/DevMockPatch.kt
resources=$root/patches/src/main/resources/devmock
out=$here/build
mkdir -p "$out" "$resources"
trap 'rm -rf "$patch_file" "$resources" "$out/tmp"' EXIT
cp "$here/mock.js" "$resources/"
cp "$here/DevMockPatch.kt" "$patch_file"

cd "$root"
./gradlew buildAndroid --console=plain -q
version=$(sed -n 's/^version *= *//p' gradle.properties)
mv "patches/build/libs/patches-$version.mpp" "$out/mock.mpp"
java -jar apks/tools/morphe-desktop-*-all.jar patch -p "$out/mock.mpp" --keystore apks/morphe.keystore \
  -t "$out/tmp" -o "$out/pdga-mock.apk" apks/pdga-live/*.xapk
