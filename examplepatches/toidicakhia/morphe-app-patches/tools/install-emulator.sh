#!/usr/bin/env bash
# Install a Morphe-patched Locket 2.4.1 base APK on an x86_64 emulator.
#
# The APKMirror 2.4.1 set is split (base__abi, base__density). Morphe may
# rewrite the patched base versionCode (2147483647 in some runs, stock 676
# in others) while the stock splits always carry 676, so install-multiple
# rejects mismatched sets. This reads the patched base versionCode,
# rebuilds the x86_64 + xxhdpi splits with the same value, signs
# everything with the debug key, and installs all three APKs.
#
# Usage: tools/install-emulator.sh <patched-base.apk> <serial> [split-dir]
#   split-dir defaults to /tmp/opencode/zflip241 (dir holding the stock
#   split_config.*.apk files from the APKMirror download).
set -euo pipefail

PATCHED=${1:?usage: install-emulator.sh <patched-base.apk> <serial> [split-dir]}
SERIAL=${2:?usage: install-emulator.sh <patched-base.apk> <serial> [split-dir]}
SPLIT_DIR=${3:-/tmp/opencode/zflip241}
SDK=${ANDROID_HOME:-/home/tdck/Android/Sdk}
BT=$SDK/build-tools/36.0.0
KS=${KEYSTORE:-/home/tdck/.android/debug.keystore}
WORK=$(mktemp -d /tmp/opencode/locket-install.XXXXXX)

sign() { "$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --key-pass pass:android --out "$2" "$1" 2>/dev/null; }

"$BT/zipalign" -f 4 "$PATCHED" "$WORK/base-aligned.apk"
sign "$WORK/base-aligned.apk" "$WORK/base.apk"

BASE_VC=$("$BT/aapt" dump badging "$WORK/base.apk" 2>/dev/null | sed -n "s/.*versionCode='\([0-9]*\)'.*/\1/p" | head -1)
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
  apktool b "$WORK/$s" -o "$WORK/$s.apk" >/dev/null 2>&1
  sign "$WORK/$s.apk" "$WORK/split-$s.apk"
done

adb -s "$SERIAL" install-multiple "$WORK/base.apk" "$WORK/split-x86_64.apk" "$WORK/split-xxhdpi.apk"

# Video recording needs the mic permission declared + granted; the
# declared permission lets the in-app prompt work on real devices.
adb -s "$SERIAL" shell pm grant com.locket.Locket android.permission.RECORD_AUDIO || true
adb -s "$SERIAL" shell pm grant com.locket.Locket android.permission.CAMERA || true

echo "Installed. Staged APKs in $WORK"
