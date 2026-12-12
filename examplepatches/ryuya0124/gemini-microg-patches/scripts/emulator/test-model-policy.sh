#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/../lib/common.sh"
[[ $# == 4 ]] || fail "Usage: $0 emulator-NNNN 8018ve|8219 BEFORE.apk AFTER.apk"
serial=$1
profile=$2
[[ $serial =~ ^emulator-[0-9]+$ ]] || fail "Use an emulator, not a physical device"
[[ $profile == 8018ve || $profile == 8219 ]] || fail "Use Google 17.80.18.ve or 17.82.19.ve"
require_file "$3"
require_file "$4"
sdk="$ANDROID_HOME/platforms/android-36/android.jar"
work=$(mktemp -d "$BUILD_DIR/model-policy.XXXXXXXX")
remote="/data/local/tmp/${work##*/}"
device() { adb -s "$serial" "$@" </dev/null; }
cleanup() {
  device shell "rm -f '$remote/probe.dex' '$remote/input.apk'; rmdir '$remote'" >/dev/null || true
  rm -rf -- "$work"
}
trap cleanup EXIT
mkdir "$work/classes" "$work/dex"
javac --release 8 -Xlint:-options -cp "$sdk" -d "$work/classes" "$ROOT/scripts/emulator/ModelPolicyProbe.java"
"$JAVA" -cp "$ROOT/tools/r8.jar" com.android.tools.r8.D8 --min-api 31 --lib "$sdk" \
  --output "$work/dex" "$work/classes/"*.class
device shell "mkdir '$remote'"
device push "$work/dex/classes.dex" "$remote/probe.dex"
device shell "chmod 444 '$remote/probe.dex'"
probe() {
  device push "$1" "$remote/input.apk"
  device shell "chmod 444 '$remote/input.apk'; CLASSPATH='$remote/probe.dex' app_process /system/bin ModelPolicyProbe '$remote/input.apk' '$remote' '$2' '$profile'" \
    | tr -d '\r' | tee "$work/$2.txt"
  grep -Fxq "PASS $profile $2" "$work/$2.txt"
  device shell "rm -f '$remote/input.apk'"
}
probe "$3" baseline
probe "$4" fixed
