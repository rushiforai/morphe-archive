#!/usr/bin/env bash
set -uo pipefail
export ANDROID_SDK_ROOT="$PWD/sdk" ANDROID_HOME="$PWD/sdk" ANDROID_AVD_HOME="$PWD/avd" ANDROID_USER_HOME="$PWD/android-user" ANDROID_I_WANT_MY_TCG=yes
adb_bin="$ANDROID_HOME/platform-tools/adb"
"$adb_bin" start-server
"$ANDROID_HOME/emulator/emulator" -avd Audit36 -data "$PWD/device/userdata.img" -accel off -gpu swiftshader_indirect -no-window -show-kernel -no-audio -no-snapshot -no-boot-anim -no-metrics -port 5564 > device/emulator.log 2>&1 &
emulator_pid=$!
trap 'kill "$emulator_pid" 2>/dev/null || true' EXIT
adb() { timeout 90s "$adb_bin" -s emulator-5564 "$@"; }
boot=''
for n in $(seq 1 52); do
    boot=$(timeout 6s "$adb_bin" -s emulator-5564 shell -n getprop sys.boot_completed 2>/dev/null | tr -d '\r')
    [[ "$boot" == 1 ]] && break
    kill -0 "$emulator_pid" 2>/dev/null || exit 3
    if (( n % 8 == 0 )); then echo "Boot check $n"; "$adb_bin" devices; fi
    sleep 4
done
printf 'sys.boot_completed=%s\n' "$boot"
[[ "$boot" == 1 ]] || exit 4
adb shell -n getprop ro.build.version.sdk
adb shell -n svc wifi disable
adb shell -n svc data disable
adb install -r device/dev23-signed.apk || exit 5
adb install -r device/probe-signed.apk || exit 6
adb shell -n am instrument -w -e updateStage mark local.nicoid.audit/local.nicoid.audit.AuditInstrumentation
adb install -r device/dev24-signed.apk || exit 7
adb shell -n am instrument -w -e updateStage check local.nicoid.audit/local.nicoid.audit.AuditInstrumentation
adb shell -n am start -W -n com.sauzask.nicoid.hls/e.e.a.StartupRouter
adb shell -n logcat -d -t 1000 -s AndroidRuntime nicoid-audit ActivityTaskManager > device/app-logcat.log
adb shell -n dumpsys activity activities > device/activities.log
