#!/usr/bin/env bash
set -uo pipefail
api=$1
avd=$2
port=$3
export ANDROID_HOME="$(realpath tools/android-sdk)" ANDROID_SDK_ROOT="$(realpath tools/android-sdk)" ANDROID_AVD_HOME="$(realpath tools/avd)" ANDROID_USER_HOME="$(realpath tools/android-user)" ANDROID_I_WANT_MY_TCG=yes
ADB="$ANDROID_HOME/platform-tools/adb"
base="logs/final-api$api"
"$ADB" start-server
"$ANDROID_HOME/emulator/emulator" -avd "$avd" -read-only -accel off -gpu swiftshader_indirect -no-window -no-audio -no-snapshot -no-boot-anim -no-metrics -port "$port" > "$base-emulator.log" 2>&1 &
pid=$!
trap 'kill "$pid" 2>/dev/null || true' EXIT
adb() { timeout 60s "$ADB" -s "emulator-$port" "$@"; }
shell() { adb shell -n "$@"; }
mkdir -p apks/device-evidence
for round in $(seq 1 36); do
  if [[ "$(timeout 5s "$ADB" -s "emulator-$port" shell -n getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == 1 ]]; then break; fi
  if ! kill -0 "$pid"; then tail -15 "$base-emulator.log"; exit 4; fi
  sleep 6
done
shell getprop sys.boot_completed > "$base-boot.log"
shell getprop ro.build.version.sdk >> "$base-boot.log"
shell svc wifi disable > "$base-offline.log" 2>&1
shell svc data disable >> "$base-offline.log" 2>&1
package=com.sauzask.nicoid.hls
for round in $(seq 1 20); do [[ -f apks/dev21-final.apk && -f apks/probe-final.apk ]] && break; sleep 3; done
sha256sum apks/{dev20,dev21-final,probe-final}.apk > "$base-inputs.log"
adb install -r apks/dev20.apk > "$base-install20.log" 2>&1
adb install -r apks/probe-final.apk > "$base-install-probe.log" 2>&1
shell am instrument -w -e updateStage mark local.nicoid.audit/local.nicoid.audit.AuditInstrumentation > "$base-probe20.log" 2>&1
shell logcat -d -t 900 -s AndroidRuntime nicoid-audit > "$base-probe20-logcat.log" 2>&1
adb install -r apks/dev21-final.apk > "$base-install21.log" 2>&1
shell am instrument -w -e updateStage check local.nicoid.audit/local.nicoid.audit.AuditInstrumentation > "$base-probe21.log" 2>&1
shell am start -n "$package/e.e.a.StartupRouter" > "$base-start21.log" 2>&1
sleep 8
shell dumpsys activity activities > "$base-activities.log" 2>&1
shell logcat -d -t 1400 -s AndroidRuntime nicoid-audit ActivityTaskManager ActivityManager > "$base-logcat.log" 2>&1
adb exec-out screencap -p < /dev/null > "apks/device-evidence/final-api$api.png"
adb emu kill > /dev/null 2>&1 || true
