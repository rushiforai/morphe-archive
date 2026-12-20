#!/usr/bin/env bash
# Render the eight resources without installing or launching any app.
# Additional arguments are triples of patched APK, mipmap ID and expected design.
set -euo pipefail
source "$(dirname "$0")/../lib/common.sh"
[[ $# -ge 2 && $(( ($# - 2) % 3 )) == 0 ]] ||
  fail "Usage: $0 emulator-PORT PREVIEW.png [APK ID DESIGN]..."
serial="$1"
preview="$2"
shift 2
[[ "$serial" =~ ^emulator-[0-9]+$ ]] || fail "Use a local emulator"
device() { adb -s "$serial" "$@" </dev/null; }
work="$(mktemp -d)"
remote="/data/local/tmp/gemini-icons-${work##*/}"
cleanup() {
  device shell rm -rf "$remote" >/dev/null 2>&1 || true
  rm -rf -- "$work"
}
trap cleanup EXIT
device shell mkdir "$remote"
bash "$ROOT/scripts/lib/build-icons.sh" "$work"
android_jar="${ANDROID_JAR:-$ANDROID_HOME/platforms/android-36/android.jar}"
mkdir "$work/classes" "$work/dex"
javac --release 8 -cp "$android_jar" -d "$work/classes" "$ROOT/scripts/emulator/IconProbe.java"
"$JAVA" -cp "$ROOT/tools/r8.jar" com.android.tools.r8.D8 --min-api 31 --lib "$android_jar" \
  --output "$work/dex" "$work/classes/IconProbe.class"
device push "$work/dex/classes.dex" "$work/icon-compile/icons.apk" "$remote/"
device shell chmod 444 "$remote/classes.dex"
checks=()
count=0
previous=""
while (( $# )); do
  require_file "$1"
  [[ "$2" =~ ^0x[0-9a-fA-F]{8}$ && "$3" =~ ^(google|gemini)_[abce]$ ]] || fail "Invalid resource ID or icon"
  if [[ "$1" != "$previous" ]]; then
    count=$((count + 1))
    previous="$1"
    device push "$1" "$remote/$count.apk"
  fi
  checks+=("$remote/$count.apk" "$2" "$3")
  shift 3
done
device shell "CLASSPATH=$remote/classes.dex" app_process /system/bin IconProbe \
  "$remote/icons.apk" "$remote/preview.png" ${checks[@]+"${checks[@]}"}
device pull "$remote/preview.png" "$preview"
