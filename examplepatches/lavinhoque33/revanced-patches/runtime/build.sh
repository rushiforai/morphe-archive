#!/usr/bin/env bash
# Copyright (C) 2026 lavinhoque33
# Licensed under the GNU General Public License v3.0.
# Written by lavinhoque33, 2026-12-13.
# Modified by lavin33, 2026-12-04.
set -euo pipefail

: "${ANDROID_HOME:?Set ANDROID_HOME}"
: "${RVX_RUNTIME_KEYSTORE:?Set the offline RVX Runtime keystore path}"
: "${RVX_RUNTIME_PASS_FILE:?Set the keystore password file path}"
out=$(realpath -m "${1:?Supply an output APK path}")
root=$(cd "$(dirname "$0")/.." && pwd)
tools="$ANDROID_HOME/build-tools/36.0.0"
android="$ANDROID_HOME/platforms/android-35/android.jar"
source_root="$root/runtime/src/main"
extension="$root/extensions/shared/src/main/java/app/morphe/extension"
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
mkdir "$work/classes"

javac --release 17 -encoding UTF-8 -classpath "$android" -d "$work/classes" \
    "$extension"/shared/runtime/*Protocol.java \
    "$extension"/music/patches/jam/ipc/{IJamBridge,IJamCompanion,Trust,BridgeProtocol}.java \
    "$source_root"/java/com/lavin33/rvx/runtime/*.java \
    "$source_root"/java/app/morphe/extension/music/patches/jam/JamBridgeService.java
jar cf "$work/runtime.jar" -C "$work/classes" .
"$tools/d8" --release --min-api 26 --lib "$android" --output "$work" "$work/runtime.jar"
"$tools/aapt2" link -I "$android" --manifest "$source_root/AndroidManifest.xml" \
    --min-sdk-version 26 --target-sdk-version 35 -o "$work/raw.apk"
zip -qj "$work/raw.apk" "$work/classes.dex" "$root/NOTICE" "$root/LICENSE" "$root/LICENSE-Reseam"
"$tools/zipalign" -f 4 "$work/raw.apk" "$work/aligned.apk"
"$tools/apksigner" sign --ks "$RVX_RUNTIME_KEYSTORE" --ks-pass "file:$RVX_RUNTIME_PASS_FILE" \
    --out "$work/signed.apk" "$work/aligned.apk"
certificate=e3f986bce143df860c272abf137a0dbcf70e11064efbb8189f35537d8543eb68
signers=$("$tools/apksigner" verify --print-certs "$work/signed.apk" |
    sed -nE 's/^Signer #[0-9]+ certificate SHA-256 digest: //p')
[[ $signers == "$certificate" ]] || { echo "Wrong RVX Runtime signing certificate" >&2; exit 1; }
mv "$work/signed.apk" "$out"
sha256sum "$out"
