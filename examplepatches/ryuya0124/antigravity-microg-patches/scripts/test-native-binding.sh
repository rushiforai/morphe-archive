#!/usr/bin/env bash
# ローカル版の接続テストは使い捨てのエミュレーターに限定する。
set -euo pipefail
serial=${1:-}
apk=${2:-}
id=net.ryuya_dev.agbindcheck
device() { adb -s "$serial" "$@" </dev/null; }
if [[ "$serial" != --build-only ]]; then
    [[ "$serial" =~ ^emulator-[0-9]+$ && -f "$apk" ]] || {
        echo 'Usage: scripts/test-native-binding.sh --build-only | emulator-PORT path/to/local-debug-core.apk' >&2
        exit 2
    }
    [[ $(device shell getprop ro.kernel.qemu) == 1 && $(device shell getprop sys.boot_completed) == 1 ]] || exit 2
    [[ $(device shell dumpsys account | awk '/^ *Accounts: [0-9]+/{print $2}') == 0 ]] || exit 2
    device shell dumpsys package com.google.android.gms | grep 'flags=\[.*DEBUGGABLE' >/dev/null || exit 2
    installed=$(device shell pm path com.google.android.gms | sed 's/^package://' | tr -d '\r')
    [[ "$installed" =~ ^/data/app/[^[:space:]]+/base\.apk$ ]] || exit 2
    [[ $(device shell sha256sum "$installed" | awk '{print $1}') == "$(shasum -a 256 "$apk" | awk '{print $1}')" ]] || exit 2
    [[ -z $(device shell pm list packages "$id") ]] || exit 2
fi
root="$(cd "$(dirname "$0")/.." && pwd)"
src="$root/tests/native-binding"
kotlinc="$root/tools/kotlinc/bin/kotlinc"
api="$root/tools/morphe-desktop-api.jar"
[[ -x "$kotlinc" && -f "$api" && -f "$root/tools/r8.jar" ]] || {
    echo '先に scripts/build.sh で Kotlin コンパイラ、Morphe API、D8 を準備してください。' >&2
    exit 2
}
sdk=${ANDROID_HOME:?Set ANDROID_HOME}
bt="$sdk/build-tools/${BUILD_TOOLS_VERSION:-37.0.0}"
jar="$sdk/platforms/android-34/android.jar"
[[ -f "$jar" ]] || jar="$sdk/platforms/android-36/android.jar"
out=$(mktemp -d)
added=0
cleanup() {
    if [[ "$added" = 1 ]]; then device uninstall "$id" >/dev/null || echo 'Test package cleanup failed' >&2; fi
    [[ -n "$out" && "$out" != / ]] && rm -rf -- "$out"
}
trap cleanup EXIT
"$kotlinc" -jvm-target 1.8 -Xno-param-assertions -Xno-call-assertions -Xno-receiver-assertions \
    -cp "$jar" -d "$out/classes.jar" "$src/BindingTest.kt"
# Kotlin 2.5 のメタデータに対応する、拡張と同じバージョンの D8 を使う。
java -cp "$root/tools/r8.jar" com.android.tools.r8.D8 --min-api 33 --lib "$jar" --output "$out" "$out/classes.jar"
"$kotlinc" "$root/scripts/CheckRuntimeDex.kt" -cp "$api" -d "$out/verifier"
java -cp "$out/verifier:$api:$root/tools/kotlinc/lib/kotlin-stdlib.jar" CheckRuntimeDexKt "$out/classes.dex"
if [[ "$serial" == --build-only ]]; then exit 0; fi
"$bt/aapt2" link -I "$jar" --manifest "$src/AndroidManifest.xml" -o "$out/check.apk"
(cd "$out" && zip -q check.apk classes.dex)
"$bt/zipalign" -f 4 "$out/check.apk" "$out/aligned.apk"
# テストアプリ専用の使い捨て鍵を生成し、ローカル版の署名鍵と分離する。
keytool -genkeypair -keyalg RSA -keysize 2048 -validity 1 -alias test -keystore "$out/check.p12" \
    -storepass disposable -dname "CN=Local Instrumentation" >/dev/null 2>&1
"$bt/apksigner" sign --ks "$out/check.p12" --ks-pass pass:disposable --out "$out/test.apk" "$out/aligned.apk"
device install -t --no-streaming "$out/test.apk" >/dev/null
added=1
result=$(device shell am instrument -w "$id/.BindingTest" | tr -d '\r')
printf '%s\n' "$result"
grep -qx 'INSTRUMENTATION_CODE: -1' <<< "$result"
grep -qx 'INSTRUMENTATION_RESULT: unbound=true' <<< "$result"
