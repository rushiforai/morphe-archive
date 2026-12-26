#!/usr/bin/env bash
# Use a disposable emulator with a matching ABI and density. Run build.sh first.
# ANDROID_SERIAL=emulator-5554 bash tests/android/run.sh slack.apkm xxhdpi
set -euo pipefail
cd "$(dirname "$0")/../.."
: "${ANDROID_SERIAL:?Select a disposable Android emulator}"
: "${ANDROID_HOME:?Set the SDK location}"
[[ $ANDROID_SERIAL == emulator-* && $(adb shell getprop ro.kernel.qemu) == 1 ]]
export PATH="$ANDROID_HOME/build-tools/${BUILD_TOOLS:-35.0.0}:$PATH"
archive="${1:?Supply a supported Slack APKM}"
density="${2:?Supply a density split such as xxhdpi}"
abi=$(adb shell getprop ro.product.cpu.abi | tr - _)
jar=work/platform/android-37.2/android.jar
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
for package in com.Slack slick.tests; do
	if adb shell pm path "$package" | grep -q '^package:'; then
		echo "Use a fresh emulator without $package installed." >&2
		exit 1
	fi
done
mkdir "$tmp/input" "$tmp/signed" "$tmp/classes"
unzip -q "$archive" base.apk "split_config.$abi.apk" "split_config.$density.apk" -d "$tmp/input"
digest=$(sha256sum "$tmp/input/base.apk" | cut -d' ' -f1)
grep -q "^$digest " scripts/slack.sha256
java -Xmx4g -jar work/morphe.jar patch --unsigned -p "${3:-dist/slick-android-0.0.0-dev.mpp}" \
	-o "$tmp/patched.apk" "$tmp/input/base.apk"
mv "$tmp/patched.apk" "$tmp/input/base.apk"

javac --release 11 -classpath "$jar" -d "$tmp/classes" tests/android/Plugins.java
java -cp work/r8.jar com.android.tools.r8.D8 --min-api 32 --lib "$jar" --output "$tmp" "$tmp"/classes/slick/tests/*.class
aapt2 link -o "$tmp/input/tests.apk" -I "$jar" --manifest tests/android/AndroidManifest.xml
(cd "$tmp" && zip -q input/tests.apk classes.dex)
keytool -genkeypair -keystore "$tmp/test.jks" -storepass android -keypass android -alias debug -dname CN=Test -keyalg RSA -validity 2
for input in "$tmp"/input/*.apk; do
	zipalign -P 16 -f 4 "$input" "$tmp/aligned.apk"
	apksigner sign --ks "$tmp/test.jks" --ks-pass pass:android --out "$tmp/signed/$(basename "$input")" "$tmp/aligned.apk"
done
adb install-multiple --no-incremental "$tmp/signed/base.apk" "$tmp"/signed/split_config.*.apk
trap 'adb uninstall com.Slack >/dev/null; rm -rf "$tmp"' EXIT
adb install --no-incremental "$tmp/signed/tests.apk"
trap 'adb uninstall slick.tests >/dev/null; adb uninstall com.Slack >/dev/null; rm -rf "$tmp"' EXIT
adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -p com.Slack
adb shell am instrument -w slick.tests/slick.tests.Plugins | tee "$tmp/results"
grep -qx 'INSTRUMENTATION_CODE: -1' "$tmp/results"
