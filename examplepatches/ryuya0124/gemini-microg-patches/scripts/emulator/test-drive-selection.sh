#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/../lib/common.sh"
[[ $# -ge 2 && $1 =~ ^emulator-[0-9]+$ ]] || fail 'Usage: test-drive-selection.sh emulator-NNNN PATCHED_GOOGLE_APK ...'
serial=$1
shift
sdk="$ANDROID_HOME/platforms/android-36/android.jar"
work=$(mktemp -d "$BUILD_DIR/drive.XXXXXXXX")
remote="/data/local/tmp/${work##*/}"
device() { adb -s "$serial" "$@" </dev/null; }
cleanup() {
  device shell "rm -f '$remote/check.dex' '$remote/base.apk'; rmdir '$remote'" >/dev/null || true
  rm -rf -- "$work"
}
trap cleanup EXIT
mkdir "$work/classes" "$work/dex"
ext="$ROOT/extensions/src/main/java/app/geminipatch/extension"
"$ROOT/scripts/lib/generate-labels.sh" "$work/labels"
javac --release 8 -Xlint:-options -cp "$sdk" -d "$work/classes" "$ext/MicrogConfig.java" "$ext"/Drive{Access,Catalog,Selection,Style}.java "$work/labels/DriveText.java" "$ROOT/scripts/emulator/DriveSelectionProbe.java"
"$JAVA" -cp "$ROOT/tools/r8.jar" com.android.tools.r8.D8 --min-api 31 --lib "$sdk" --classpath "$work/classes" \
    --output "$work/dex" "$work/classes/app/geminipatch/extension/DriveSelectionProbe.class"
device shell "mkdir '$remote'"
device push "$work/dex/classes.dex" "$remote/check.dex" >/dev/null
device shell "chmod 444 '$remote/check.dex'"
for apk in "$@"; do
  require_file "$apk"
  version=$("$ANDROID_HOME/build-tools/36.0.0/aapt2" dump badging "$apk" 2>/dev/null | sed -n "s/^package: .*versionName='\\([^']*\\)'.*/\\1/p")
  [[ $version =~ ^17[.][0-9]+[.][0-9]+[.](sa|ve)[.]arm64$ ]] || fail 'Unknown version'
  record="$ROOT/docs/versions/com.google.android.googlequicksearchbox/$version.json"
  owner=$(jq -er '.hooks.GEMINI_DRIVE_SELECTION.className[1:-1]' "$record")
  method=$(jq -er '.hooks.GEMINI_DRIVE_SELECTION.methodName' "$record")
  [[ $owner =~ ^[a-zA-Z0-9]+$ && $method =~ ^[a-zA-Z0-9]+$ ]] || fail "Unexpected class or method"
  device push "$apk" "$remote/base.apk" >/dev/null
  device shell "chmod 444 '$remote/base.apk'; CLASSPATH='$remote/check.dex:$remote/base.apk' app_process /system/bin app.geminipatch.extension.DriveSelectionProbe '$owner' '$method'" | tee "$work/report"
  grep -q "^PASS $owner " "$work/report"
  device shell "rm -f '$remote/base.apk'"
done
