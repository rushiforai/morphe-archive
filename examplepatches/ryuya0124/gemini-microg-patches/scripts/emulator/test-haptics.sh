#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/../lib/common.sh"
[[ $# -ge 2 && $1 =~ ^emulator-[0-9]+$ ]] || fail 'Usage: test-haptics.sh emulator-NNNN PATCHED_GOOGLE_APK ...'
serial=$1
shift
sdk="$ANDROID_HOME/platforms/android-36/android.jar"
work=$(mktemp -d "$BUILD_DIR/haptics.XXXXXXXX")
remote="/data/local/tmp/${work##*/}"
device() { adb -s "$serial" "$@" </dev/null; }
cleanup() {
  device shell "rm -f '$remote/check.dex' '$remote/base.apk' '$remote'/*.state; rmdir '$remote'" >/dev/null || true
  rm -rf -- "$work"
}
trap cleanup EXIT
mkdir "$work/classes" "$work/dex"
javac --release 8 -Xlint:-options -cp "$sdk" -d "$work/classes" "$ROOT/scripts/emulator/HapticsProbe.java"
"$JAVA" -cp "$ROOT/tools/r8.jar" com.android.tools.r8.D8 --min-api 31 --lib "$sdk" \
    --output "$work/dex" "$work/classes/"*.class
device shell "mkdir '$remote'"
device push "$work/dex/classes.dex" "$remote/check.dex" >/dev/null
device shell "chmod 444 '$remote/check.dex'"
for apk in "$@"; do
  require_file "$apk"
  device push "$apk" "$remote/base.apk" >/dev/null
  device shell "chmod 444 '$remote/base.apk'"
  for action in write read; do
    device shell "CLASSPATH='$remote/check.dex:$remote/base.apk' app_process /system/bin HapticsProbe '$remote' '$action'" | tr -d '\r' | tee "$work/report"
    grep -Fxq "PASS vibration $action" "$work/report"
  done
  device shell "rm -f '$remote/base.apk' '$remote'/*.state"
done
