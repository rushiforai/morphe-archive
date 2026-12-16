#!/usr/bin/env bash
# Install a Morphe-patched Locket 2.5.1 base APK on an x86_64 emulator.
#
# The APKMirror 2.5.1 set is split (base__abi, base__density). Morphe may
# rewrite the patched base versionCode (2147483647 in some runs, stock 680
# in others) while the stock splits always carry 680, so install-multiple
# rejects mismatched sets. This reads the patched base versionCode,
# rebuilds the x86_64 + xxhdpi splits with the same value, signs
# everything with the debug key, and installs all three APKs.
#
# Usage: tools/install-emulator.sh <patched-base.apk> <serial> [split-dir]
#   split-dir defaults to $PWD/splits (dir holding the stock
#   split_config.*.apk files from the APKMirror download).
set -euo pipefail

PATCHED=${1:?usage: install-emulator.sh <patched-base.apk> <serial> [split-dir]}
SERIAL=${2:?usage: install-emulator.sh <patched-base.apk> <serial> [split-dir]}
SPLIT_DIR=${3:-$PWD/splits}
SDK=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}
BT=${BUILD_TOOLS_DIR:-}
if [ -z "$BT" ] && [ -d "$SDK/build-tools" ]; then
  latest_bt=$(for d in "$SDK/build-tools"/*; do if [ -d "$d" ]; then basename "$d"; fi; done | sort -t. -k1,1n -k2,2n -k3,3n | tail -n 1)
  if [ -n "$latest_bt" ]; then
    BT="$SDK/build-tools/$latest_bt"
  fi
fi
if [ -z "$BT" ] || [ ! -d "$BT" ]; then
  echo "Android build-tools not found under $SDK/build-tools" >&2
  exit 1
fi
KS=${KEYSTORE:-$HOME/.android/debug.keystore}
WORK=$(mktemp -d "${TMPDIR:-/tmp}/locket-install.XXXXXX")

sign() { "$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --key-pass pass:android --out "$2" "$1" 2>/dev/null; }

"$BT/zipalign" -f 4 "$PATCHED" "$WORK/base-aligned.apk"
sign "$WORK/base-aligned.apk" "$WORK/base.apk"

BADGING=$("$BT/aapt" dump badging "$WORK/base.apk" 2>/dev/null)
BASE_VC=$(sed -n "s/.*versionCode='\([0-9]*\)'.*/\1/p" <<< "$BADGING")
BASE_VC=${BASE_VC%%$'\n'*}
if [ -z "$BASE_VC" ]; then
  echo "Failed to read versionCode from $WORK/base.apk" >&2
  exit 1
fi
echo "Patched base versionCode: $BASE_VC"

for s in x86_64 xxhdpi; do
  apktool d -s -f "$SPLIT_DIR/split_config.$s.apk" -o "$WORK/$s" >/dev/null 2>&1
  BASE_VC="$BASE_VC" python3 - "$WORK/$s" <<'PY'
import os, re, sys, pathlib
root = pathlib.Path(sys.argv[1])
vc = os.environ["BASE_VC"]
yml = root / "apktool.yml"
yml.write_text(re.sub(r"versionCode: '[^']*'", f"versionCode: '{vc}'", yml.read_text()))
man = root / "AndroidManifest.xml"
man.write_text(re.sub(r'android:versionCode="[^"]*"', f'android:versionCode="{vc}"', man.read_text()))
PY
  apktool b "$WORK/$s" -o "$WORK/$s-unaligned.apk" >/dev/null 2>&1
  "$BT/zipalign" -p -f 4 "$WORK/$s-unaligned.apk" "$WORK/$s.apk"
  sign "$WORK/$s.apk" "$WORK/split-$s.apk"
done

adb -s "$SERIAL" install-multiple "$WORK/base.apk" "$WORK/split-x86_64.apk" "$WORK/split-xxhdpi.apk"

# Video recording needs the mic permission declared + granted; the
# declared permission lets the in-app prompt work on real devices.
adb -s "$SERIAL" shell pm grant com.locket.Locket android.permission.RECORD_AUDIO || true
adb -s "$SERIAL" shell pm grant com.locket.Locket android.permission.CAMERA || true

echo "Installed. Staged APKs in $WORK"
