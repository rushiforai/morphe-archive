#!/usr/bin/env bash
set -e -o pipefail
emulator="$ANDROID_HOME/emulator/emulator"
serial=emulator-5554
device_adb() { timeout 10s adb -s "$serial" "$@"; }
unavailable() {
  echo "::warning::Emulator unavailable: $1. Patch application checks still run."
  echo "ready=false" >> "$GITHUB_OUTPUT"
  exit 0
}
if [[ ! -c /dev/kvm ]] || ! sudo chmod a+rw /dev/kvm; then
  unavailable "KVM access failed"
fi
if ! sdkmanager 'emulator' 'system-images;android-35;google_apis;x86_64' >/dev/null 2>&1; then
  unavailable "Android emulator or system image installation failed"
fi
# QEMU links libpulse even when emulator audio is disabled.
if ! sudo apt-get update -qq || ! sudo apt-get install -y --no-install-recommends libpulse0; then
  unavailable "Emulator host library installation failed"
fi
if ! "$emulator" -version >/dev/null 2>&1; then
  unavailable "Emulator executable could not load"
fi
if ! "$emulator" -accel-check >/dev/null 2>&1; then
  unavailable "Emulator hardware acceleration check failed"
fi
# Make both SDK tools use the same per-run AVD location, removed by cleanup.
export ANDROID_USER_HOME="$RUNNER_TEMP/patch-health/android-user"
export ANDROID_EMULATOR_HOME="$ANDROID_USER_HOME"
export ANDROID_AVD_HOME="$ANDROID_USER_HOME/avd"
mkdir -p "$ANDROID_AVD_HOME"
if ! echo no | avdmanager create avd -n patch-health -k 'system-images;android-35;google_apis;x86_64' -p "$ANDROID_AVD_HOME/patch-health.avd" >/dev/null 2>&1; then
  unavailable "AVD creation failed"
fi
if [[ ! -f "$ANDROID_AVD_HOME/patch-health.ini" ]]; then
  unavailable "AVD metadata not created in explicit directory"
fi
# Use the current software renderer rather than deprecated swiftshader_indirect.
"$emulator" -avd patch-health -port 5554 -no-window -noaudio -no-snapshot -no-boot-anim -gpu software -accel on >"$RUNNER_TEMP/patch-health/emulator.log" 2>&1 &
emulator_pid=$!
deadline=$((SECONDS + 600))
while (( SECONDS < deadline )); do
  if ! kill -0 "$emulator_pid" 2>/dev/null; then
    unavailable "Emulator process exited before boot completed"
  fi
  if [[ "$(device_adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == 1 ]] &&
     device_adb shell pm path android 2>/dev/null | grep -q "^package:"; then
    if device_adb shell svc wifi disable >/dev/null 2>&1 &&
       device_adb shell svc data disable >/dev/null 2>&1; then
      echo "ANDROID_SERIAL=$serial" >> "$GITHUB_ENV"
      echo "ready=true" >> "$GITHUB_OUTPUT"
      echo "Emulator booted; package manager ready and network disabled."
      exit 0
    fi
    unavailable "Could not disable emulator network access"
  fi
  sleep 5
done
unavailable "Timed out waiting for Android boot and package manager readiness"
