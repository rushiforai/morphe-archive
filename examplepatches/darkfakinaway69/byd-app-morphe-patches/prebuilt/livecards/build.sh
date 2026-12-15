#!/bin/sh
# Builds the Live cards drawn with Jetpack Compose (Material 3) into the patches' resources.
# A build of its own, not an extension: an extension's classes are merged into Maps, where Compose would meet Maps' own
# (renamed) androidx and has no resources. This one stays a package of its own: see docs/DETAILS.md,
# Live card: Car info.
# Needs ANDROID_HOME with platform android-37, and JDK 17 or newer.
set -e
here=$(cd "$(dirname "$0")" && pwd)
sh "$here/../../gradlew" -p "$here" --console=plain :app:assembleRelease
out="$here/../../patches/src/main/resources/livecards"
mkdir -p "$out"
cp "$here/app/build/outputs/apk/release/app-release-unsigned.apk" "$out/livecards.bin"
echo "Built $out/livecards.bin"
