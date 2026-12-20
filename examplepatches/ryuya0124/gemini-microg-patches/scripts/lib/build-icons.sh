#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/../lib/common.sh"
: "${1:?Pass a temporary build directory}"
work="$1/icon-compile"
dest="$1/resources/extensions/icons"
mkdir -p "$dest" "$work/res/mipmap-anydpi-v26"
aapt="${AAPT2:-$ANDROID_HOME/build-tools/36.0.0/aapt2}"
if [[ ! -x "$aapt" ]]; then
  for tool in "$ANDROID_HOME"/build-tools/*/aapt2; do
    if [[ -x "$tool" ]]; then aapt="$tool"; fi
  done
fi
require_file "$aapt"
node "$ROOT/scripts/lib/icon-art.mjs" "$work/res/mipmap-anydpi-v26"
printf '%s\n' '<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="app.geminipatch.icons"><application/></manifest>' > "$work/AndroidManifest.xml"
"$aapt" compile --dir "$work/res" -o "$work/res.zip"
"$aapt" link -I "${ANDROID_JAR:-$ANDROID_HOME/platforms/android-36/android.jar}" --min-sdk-version 26 \
  --manifest "$work/AndroidManifest.xml" -o "$work/icons.apk" "$work/res.zip"
for file in "$work"/res/mipmap-anydpi-v26/*.xml; do
  name="${file##*/}"
  cp "$file" "$dest/$name"
  unzip -p "$work/icons.apk" "res/mipmap-anydpi-v26/$name" > "$dest/${name%.xml}.bin"
done
