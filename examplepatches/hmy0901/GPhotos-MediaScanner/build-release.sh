#!/usr/bin/env bash
set -euo pipefail

echo "=== Building Morphe Google Photos Independent Media Scanner (.mpp) ==="
./gradlew buildAndroid generatePatchesList test --no-daemon

MPP_FILE=$(ls patches/build/libs/patches-*.mpp | grep -vE 'sources|javadoc' | head -n 1)
mkdir -p release
cp -f "$MPP_FILE" "release/$(basename "$MPP_FILE")"

cd release
sha256sum "$(basename "$MPP_FILE")" > SHA256SUMS.txt
cat SHA256SUMS.txt
