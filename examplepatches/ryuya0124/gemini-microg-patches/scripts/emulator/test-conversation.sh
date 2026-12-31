#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/../lib/common.sh"
[[ $# == 4 || $# == 5 ]] || fail "Usage: $0 emulator-NNNN GOOGLE_VERSION BEFORE.apk|- AFTER.apk [baseline|pre-hebrew|hebrew]"
serial=$1
profile=$2
[[ $serial =~ ^emulator-[0-9]+$ ]] || fail "Use an emulator, not a physical device"
before=${5:-baseline}
[[ $before == baseline || $before == pre-hebrew || $before == hebrew ]] || fail "Invalid baseline"
version=$profile
if [[ $profile == 8219 ]]; then version=17.82.19.ve.arm64; fi
[[ $version =~ ^[0-9]+[.][0-9]+[.][0-9]+[.](sa|ve)[.]arm64$ ]] || fail "Use a supported Google version name"
json="$ROOT/docs/versions/com.google.android.googlequicksearchbox/$version.json"
if [[ $version == 17.82.19.ve.arm64 || $version == 17.82.15.ve.arm64 ]]; then
  json="$ROOT/docs/versions/retired/com.google.android.googlequicksearchbox/$version.json"
fi
require_file "$json"
[[ $3 == - ]] || require_file "$3"
require_file "$4"
sdk="$ANDROID_HOME/platforms/android-36/android.jar"
work=$(mktemp -d "$BUILD_DIR/conversation.XXXXXXXX")
remote="/data/local/tmp/${work##*/}"
device() { adb -s "$serial" "$@" </dev/null; }
cleanup() {
  device shell "rm -f '$remote/profile.json' '$remote/probe.dex' '$remote/input.apk'; rmdir '$remote'" >/dev/null || true
  rm -rf -- "$work"
}
trap cleanup EXIT
mkdir "$work/classes" "$work/dex"
javac -encoding UTF-8 --release 8 -Xlint:-options -cp "$sdk" -d "$work/classes" "$ROOT/scripts/emulator/ConversationProbe.java"
"$JAVA" -cp "$ROOT/tools/r8.jar" com.android.tools.r8.D8 --min-api 31 --lib "$sdk" \
  --output "$work/dex" "$work/classes/"*.class
device shell "mkdir '$remote'"
device push "$json" "$remote/profile.json"
device push "$work/dex/classes.dex" "$remote/probe.dex"
device shell "chmod 444 '$remote/probe.dex'"
probe() {
  device push "$1" "$remote/input.apk"
  device shell "chmod 444 '$remote/input.apk'; CLASSPATH='$remote/probe.dex' app_process /system/bin ConversationProbe '$remote/input.apk' '$remote' '$2' '$profile'" \
    | tr -d '\r' | tee "$work/$2.txt"
  grep -Fxq "PASS $profile $2" "$work/$2.txt"
  device shell "rm -f '$remote/input.apk'"
}
[[ $3 == - ]] || probe "$3" "$before"
probe "$4" fixed
