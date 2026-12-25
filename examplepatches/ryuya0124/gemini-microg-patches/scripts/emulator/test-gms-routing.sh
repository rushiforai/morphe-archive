#!/usr/bin/env bash
# Run on a disposable Android 14 AOSP emulator with only the target microG installed.
set -euo pipefail
source "$(dirname "$0")/../lib/common.sh"
[[ $# -ge 1 && $# -le 2 && "$1" =~ ^emulator-[0-9]+$ ]] || fail "Usage: $0 emulator-PORT [7|8]"
serial="$1"
case "${2:-7}" in
  7) provider=app.revanced.android.gms ;;
  8) provider=app.morphe.android.gms ;;
  *) fail "Select microG 7 or 8" ;;
esac
device() { adb -s "$serial" "$@" </dev/null; }
pkg=app.geminipatch.routing
installed="$(device shell pm list packages --user 0 | tr -d '\r')"
grep -Fxq "package:$provider" <<<"$installed" || fail "Install $provider first"
if grep -Fxq 'package:com.google.android.gms' <<<"$installed"; then fail "Use a clean AOSP image"; fi
if grep -Fxq "package:$pkg" <<<"$installed"; then fail "Probe already installed"; fi
work="$(mktemp -d "$BUILD_DIR/gms-routing.XXXXXXXX")"
cleanup() {
  if [[ -f "$work/installed" ]]; then device uninstall "$pkg" >/dev/null || true; fi
  rm -rf -- "$work"
}
trap cleanup EXIT
bt="$ANDROID_HOME/build-tools/36.0.0"
sdk="$ANDROID_HOME/platforms/android-36/android.jar"
cd "$work"
cat > AndroidManifest.xml <<EOF
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="app.geminipatch.routing">
  <queries><package android:name="$provider"/></queries>
  <application android:label="GMS routing probe" android:allowBackup="false"/>
  <instrumentation android:name=".RouteProbe" android:targetPackage="app.geminipatch.routing"/>
</manifest>
EOF
mkdir classes
javac --release 8 -Xlint:-options -cp "$sdk" -d classes "$ROOT/scripts/emulator/RouteProbe.java"
"$JAVA" -cp "$ROOT/tools/r8.jar" com.android.tools.r8.D8 --min-api 31 --lib "$sdk" --output . classes/app/geminipatch/routing/RouteProbe.class
"$bt/aapt2" link -I "$sdk" --min-sdk-version 31 --target-sdk-version 34 --manifest AndroidManifest.xml -o probe.apk
zip -q probe.apk classes.dex
keytool -genkeypair -noprompt -keystore probe.p12 -storepass android -keyalg RSA -alias probe -dname CN=Probe -validity 1 >/dev/null 2>&1
"$bt/apksigner" sign --ks probe.p12 --ks-pass pass:android probe.apk
device install --no-incremental probe.apk
touch installed
device shell am instrument -w -e provider "$provider" "$pkg/.RouteProbe" | tr -d '\r' | tee result.txt
grep -Fxq 'INSTRUMENTATION_CODE: -1' result.txt || fail "Probe failed"
