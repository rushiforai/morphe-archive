#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/../lib/common.sh"
[[ $# == 2 ]] || fail 'Usage: test-assistant-policy.sh emulator-NNNN MATRIX.tsv (version, before APK, after APK)'
serial=$1
[[ $serial =~ ^emulator-[0-9]+$ ]] || fail "Use an emulator"
sdk="$ANDROID_HOME/platforms/android-36/android.jar"
work=$(mktemp -d "$BUILD_DIR/assistant.XXXXXXXX")
remote="/data/local/tmp/${work##*/}"
device() { adb -s "$serial" "$@" </dev/null; }
cleanup() {
  device shell "rm -f '$remote/probe.dex' '$remote/input.apk'; rmdir '$remote'" >/dev/null || true
  rm -rf -- "$work"
}
trap cleanup EXIT
mkdir "$work/classes" "$work/dex"
javac --release 8 -Xlint:-options -cp "$sdk" -d "$work/classes" "$ROOT/scripts/emulator/AssistantPolicyProbe.java"
"$JAVA" -cp "$ROOT/tools/r8.jar" com.android.tools.r8.D8 --min-api 31 --lib "$sdk" \
  --output "$work/dex" "$work/classes/"*.class
device shell "mkdir '$remote'"
device push "$work/dex/classes.dex" "$remote/probe.dex" >/dev/null
device shell "chmod 444 '$remote/probe.dex'"
probe() {
  require_file "$1"
  device push "$1" "$remote/input.apk" >/dev/null
  device shell "chmod 444 '$remote/input.apk'; CLASSPATH='$remote/probe.dex' app_process /system/bin AssistantPolicyProbe '$remote/input.apk' '$remote' '$2' '$version' $params '$clock' '$companion' '$policy' '$row'" \
    | tr -d '\r' | tee "$work/$2.txt"
  grep -Fxq "PASS $version $2" "$work/$2.txt"
  device shell "rm -f '$remote/input.apk'"
}
while IFS=$'\t' read -r version before after; do
  [[ $version =~ ^17\.[0-9]+\.[0-9]+\.(sa|ve)\.arm64$ ]] || fail "Invalid version"
  profile="$ROOT/docs/versions/com.google.android.googlequicksearchbox/$version.json"
  params=$(jq -er '.hooks | .GEMINI_ASSISTANT_ACTIVATION as $a | .GEMINI_MODEL_POLICY as $m |
    [$a.className, $a.values.checkerClass, $m.className, $m.values.policy, $m.values.incomingCatalog, $m.values.incomingAdvanced] | @sh' "$profile")
  case "$version" in
    17.88.*) clock=c; companion=e; policy=A ;;
    17.86.*) clock=c; companion=e; policy=B ;;
    17.84.*|17.85.*) clock=c; companion=d; policy=B ;;
    17.82.*) clock=c; companion=d; policy=C ;;
    *) fail "Check fixture fields for $version" ;;
  esac
  # Protobuf element type of the stored model catalog. Recheck the field e schema for new APKs.
  case "$version" in
    17.82.15.ve.arm64) row='Lhagh;' ;;
    17.82.19.ve.arm64) row='Lhagh;' ;;
    17.84.16.ve.arm64) row='Lhfjo;' ;;
    17.84.16.sa.arm64) row='Lhigu;' ;;
    17.88.13.ve.arm64) row='Lhmez;' ;;
    17.88.13.sa.arm64) row='Lhpcp;' ;;
    17.86.10.ve.arm64) row='Lhjue;' ;;
    17.86.10.sa.arm64|17.86.11.sa.arm64) row='Lhmvz;' ;;
    17.85.20.sa.arm64) row='Lhjyn;' ;;
    17.85.19.ve.arm64|17.85.20.ve.arm64) row='Lhhbq;' ;;
    *) fail "No model fixture for $version" ;;
  esac
  echo "Testing $version"
  probe "$before" baseline
  probe "$after" fixed
done < "$2"
