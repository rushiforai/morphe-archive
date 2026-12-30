#!/usr/bin/env bash
# On an ephemeral GitHub-hosted Ubuntu runner: bash smoke.sh SIGNED.apk PROBE-COPY.apk
set -euo pipefail
fail() { echo "SMOKE=FAIL $1" >&2; exit 1; }
[[ $# -ge 1 && $# -le 3 && -f $1 ]] || fail 'Expected signed TikTok and test APKs'
apk=$(realpath -- "$1")
profile=stock
if [[ $# -ge 2 ]]; then probe=$(realpath -- "$2"); profile=${3:-all}; fi
[[ $profile == all || $profile == stock ]] || fail 'Expected profile all or stock'
pkg=com.zhiliaoapp.musically
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:?Android SDK required}}
export PATH="$sdk/cmdline-tools/latest/bin:$sdk/platform-tools:$sdk/emulator:$PATH"
bt=$(find "$sdk/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -1)
[[ -x $bt/apksigner && -x $bt/aapt ]] || fail 'Android build tools unavailable'
cert() { "$bt/apksigner" verify --print-certs "$1" | sed -nE 's/^(Signer #1|V[0-9.]+ Signer:) certificate SHA-256 digest: ([[:xdigit:]]{64})$/\2/p' | sort -u; }
package() { "$bt/aapt" dump badging "$1" 2>/dev/null | sed -n "s/^package: name='\([^']*\)'.*/\1/p"; }
app_cert=$(cert "$apk") || fail 'APK signature invalid'
[[ -n $app_cert && $(package "$apk") == "$pkg" ]] || fail 'Invalid TikTok APK'
if [[ $profile != stock ]]; then
test_cert=$(cert "$probe") || fail 'Probe signature invalid'
[[ -n $app_cert && $app_cert == "$test_cert" ]] || fail 'Probe must use the same test key'
[[ $(package "$apk") == "$pkg" && $(package "$probe") == "$pkg" ]] || fail 'Unexpected APK package'
fi
[[ -c /dev/kvm ]] || fail 'KVM device missing'
if [[ ! -w /dev/kvm && ${RUNNER_ENVIRONMENT:-} == github-hosted ]]; then
    sudo -n chgrp "$(id -gn)" /dev/kvm
    sudo -n chmod g+rw /dev/kvm
fi
[[ -r /dev/kvm && -w /dev/kvm ]] || fail 'KVM permission denied'

tmp=$(mktemp -d)
cleanup() {
    if [[ -n ${emu:-} ]]; then
        kill "$emu" 2>/dev/null || true
        wait "$emu" 2>/dev/null || true
    fi
    rm -rf -- "$tmp"
}
trap cleanup EXIT
trap 'exit 130' INT TERM
export ANDROID_AVD_HOME="$tmp/avd" ANDROID_EMULATOR_HOME="$tmp"
mkdir -p "$ANDROID_AVD_HOME"
image="system-images;android-${API_LEVEL:-35};${IMAGE_TAG:-google_apis};x86_64"
echo "AVD_IMAGE=$image"
name="blueit_$$"
sdkmanager --sdk_root="$sdk" 'emulator' 'platform-tools' "$image" </dev/null >/dev/null
printf 'no\n' | avdmanager create avd -n "$name" -k "$image" -d pixel_2 >/dev/null
adb start-server
device() { timeout 30 adb -s emulator-5580 "$@"; }
if adb devices | grep -E '^emulator-5580[[:space:]]' >/dev/null; then fail 'AVD port in use'; fi
emulator -avd "$name" -port 5580 -accel on -gpu swiftshader -cores 2 -memory 3072 \
    -no-window -no-boot-anim -no-audio -no-snapshot -camera-front none -camera-back none \
    >"$tmp/emulator.log" 2>&1 &
emu=$!
deadline=$((SECONDS + 300))
until device emu avd name 2>/dev/null | tr -d '\r' | grep -Fx "$name" >/dev/null; do
    kill -0 "$emu" 2>/dev/null || fail 'AVD exited before identification'
    (( SECONDS < deadline )) || fail 'AVD identification timeout'
    sleep 3
done
until [[ $(device shell getprop sys.boot_completed 2>/dev/null | tr -d '\r') == 1 ]]; do
    kill -0 "$emu" 2>/dev/null || fail 'AVD exited during boot'
    (( SECONDS < deadline )) || fail 'AVD boot timeout'
    sleep 3
done
device emu avd name | tr -d '\r' | grep -Fx "$name" >/dev/null || fail 'Unexpected AVD identity'
abis=$(device shell getprop ro.product.cpu.abilist | tr -d '\r')
api=$(device shell getprop ro.build.version.sdk | tr -d '\r')
expected_api=${API_LEVEL:-35}
[[ $api == "${expected_api%%.*}" ]] || fail "Expected API $expected_api, got $api"
echo "API=$api"
echo "ABIs=$abis"
abi=${APK_ABI:-arm64-v8a}
[[ ,$abis, == *,"$abi",* ]] || fail "No $abi translation"
echo "ABI=$abi PASS"
# Android's first-use full-screen education window steals focus from the guest.
device shell settings put secure immersive_mode_confirmations confirmed
device shell settings put system screen_off_timeout 1800000
device shell svc power stayon true
device shell input keyevent KEYCODE_WAKEUP
device shell wm dismiss-keyguard
if [[ -n ${PREVIOUS_APK:-} ]]; then
    [[ $(cert "$PREVIOUS_APK") == "$app_cert" && $(package "$PREVIOUS_APK") == "$pkg" ]] || fail 'Upgrade signature or package mismatch'
    timeout 240 adb -s emulator-5580 install --abi "$abi" "$PREVIOUS_APK" || fail 'Previous version installation failed'
    # The optional Store-updates patch may change the installed version code.
    # Check the display version of the installed package, not the original APK's code.
    verify_installed_version() {
        device shell dumpsys package "$pkg" > "$tmp/package.txt"
        grep -E 'version(Name|Code)=' "$tmp/package.txt" | head -n 8
        grep -F "versionName=$1" "$tmp/package.txt" >/dev/null || fail "Version mismatch for $1"
    }
    verify_installed_version 46.7.3
    device shell am force-stop "$pkg"
    timeout 240 adb -s emulator-5580 install -r --abi "$abi" "$apk" || fail 'In-place upgrade failed'
    verify_installed_version 48.4.2
    echo 'UPGRADE=PASS 46.7.3 -> 48.4.2'
else
    timeout 240 adb -s emulator-5580 install --abi "$abi" "$apk" || fail 'APK installation failed'
fi
echo 'INSTALL=PASS'
device shell input keyevent KEYCODE_WAKEUP
device shell wm dismiss-keyguard

# Isolated clean AVD only. Report startup timing and exception types, never UI contents or account data.
python3 - "$pkg" "$profile" "${probe:-}" <<'PY'
import re, subprocess, sys, time

pkg, profile, probe = sys.argv[1:]
def fail(reason):
    diagnostics = subprocess.run(["adb", "-s", "emulator-5580", "logcat", "-b", "crash", "-d", "-t", "100"], capture_output=True, timeout=15, text=True, errors="replace")
    for line in diagnostics.stdout.splitlines():
        if re.search(r"Exception|Error|Fatal signal|Abort message|#0[0-4] pc|FATAL EXCEPTION|Process: com.zhiliaoapp", line):
            print(line[:320])
    if "instrumentation" in reason or "timeout am" in reason:
        for line in shell("dumpsys", "activity", "activities", optional=True).splitlines():
            if "topResumedActivity=" in line:
                print(line.strip()[:260], flush=True)
        for line in shell("logcat", "-d", "-s", "ActivityTaskManager:W", "ActivityManager:W", optional=True).splitlines():
            if ("com.zhiliaoapp" in line or "blueit.smoke" in line) and re.search("blocked|[Dd]enied|[Bb]ackground activity|[Ii]nstrumentation|start timeout", line):
                print(line[:220], flush=True)
    sys.exit("SMOKE=FAIL " + reason)

def shell(*args, optional=False, tty=False, timeout=45):
    try:
        opts = ["-tt"] if tty else []
        p = subprocess.run(["adb", "-s", "emulator-5580", "shell", *opts, *args],
                           capture_output=True, timeout=timeout, text=True, errors="replace")
    except subprocess.TimeoutExpired:
        fail("ADB timeout " + args[0])
    if p.returncode and not optional:
        fail("ADB failed: " + args[0])
    return p.stdout + p.stderr

def check_crashes():
    events = shell("logcat", "-b", "events", "-d", "-s", "am_crash:I", "am_anr:I")
    if pkg in events or pkg in shell("logcat", "-b", "crash", "-d"):
        fail("TikTok crash or ANR")

def healthy():
    check_crashes()
    pid = shell("pidof", pkg, optional=True).strip()
    if not pid.isdigit():
        fail("TikTok process missing")
    return pid

def focused():
    windows = shell("dumpsys", "window", "displays")
    targets = [line.strip() for line in windows.splitlines() if "mCurrentFocus=" in line]
    if not targets:
        targets = [line.strip() for line in shell("dumpsys", "window").splitlines() if "mCurrentFocus=" in line]
    if any(pkg + "/" in line for line in targets):
        return True
    if any("ImmersiveModeConfirmation" in line for line in targets):
        shell("input", "keyevent", "KEYCODE_BACK")
    if any("permissioncontroller" in line.lower() and "GrantPermissionsActivity" in line for line in targets):
        # Dismiss Android permission requests on the clean test device. Never grant them.
        shell("input", "keyevent", "KEYCODE_BACK")
    return False

def ui():
    return shell("uiautomator", "dump", "/dev/tty", optional=True, tty=True)

def launch(*args):
    return shell("am", "start", "-W", *args, optional=True)

entry = shell("cmd", "package", "resolve-activity", "--brief", "-a", "android.intent.action.MAIN",
              "-c", "android.intent.category.LAUNCHER", pkg).strip().splitlines()[-1]
if not re.fullmatch(re.escape(pkg) + r"/[.\w$]+", entry):
    fail("Unable to resolve launcher activity")
print("Launcher:", entry, flush=True)
start = launch("-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", "-n", entry)
print(start[:800], flush=True)
if "Status: ok" not in start and "Status: timeout" not in start:
    fail("Launcher failed")
# ARM64 translation can outlast Android's synchronous activity-start wait.
for _ in range(24):
    check_crashes()
    if focused() and shell("pidof", pkg, optional=True).strip().isdigit():
        break
    time.sleep(2)
pid = healthy()
for _ in range(5):
    time.sleep(4)
    if healthy() != pid:
        fail("Unexpected restart")
    focused()
if not focused():
    for service in (("window", "displays"), ("activity", "activities"), ("power",)):
        for line in shell("dumpsys", *service).splitlines():
            if any(k in line for k in ("mCurrentFocus=", "mFocusedApp=", "topResumedActivity=", "mWakefulness=")):
                print(line.strip()[:260], flush=True)
    fail("TikTok has no focused window")
if f'package="{pkg}"' not in ui():
    # A continuously animating feed can prevent UIAutomator from reaching idle.
    frames = shell("dumpsys", "gfxinfo", pkg)
    if not re.search(r"Total frames rendered:\s*[1-9]", frames):
        fail("No TikTok UI or rendered frames")
if healthy() != pid:
    fail("Process changed during UI check")
print("START=PASS UI=PASS", flush=True)

if profile == "stock":
    print("STOCK=PASS")
    sys.exit(0)

# Replace the tested APK with a disposable copy carrying only the in-process test harness.
shell("am", "force-stop", pkg)
# This is a private, newly created AVD. Keep app data out of the second cold launch.
subprocess.run(["adb", "-s", "emulator-5580", "uninstall", pkg], timeout=60, check=True)
subprocess.run(["adb", "-s", "emulator-5580", "install", "--abi", "arm64-v8a", probe],
               timeout=200, check=True)
# Exercise only offline fixtures in the separate probe copy. No external actions or consent clicks.
shell("cmd", "connectivity", "airplane-mode", "enable")
shell("svc", "wifi", "disable")
shell("logcat", "-c")
launch("-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", "-n", entry)
for _ in range(90):
    check_crashes()
    focused()
    result = shell("logcat", "-d", "-v", "raw", "-s", "BlueITProbe:I")
    if re.search(r"^CODE -?\d+$", result, re.M):
        break
    time.sleep(2)
for marker in re.findall(r"^phase=(\w+)", result, re.M):
    print("phase=" + marker, flush=True)
fields = dict(re.findall(r"^RESULT (\w+)=(.*)$", result, re.M))
for key in ("functions", "functionChecks", "functionFailures"):
    if re.fullmatch(r"[a-zA-Z0-9_,./-]{1,1200}", fields.get(key, "")):
        print(f"{key}={fields[key]}", flush=True)
sections = "8"
if (not re.search(r"^CODE -1$", result, re.M)
        or fields.get("probe") != "PASS" or fields.get("flags") != "27/27"
        or fields.get("tools") != "6/6" or fields.get("functions") != "38/38" or fields.get("sections") != sections):
    for key in ("stage", "flags", "mismatch", "failureType"):
        if re.fullmatch(r"[a-zA-Z0-9_,/]{1,800}", fields.get(key, "")):
            print(f"{key}={fields[key]}")
    print("code=", re.findall(r"^CODE (-?\d+)", result, re.M))
    fail("BlueIT instrumentation")
print(f"BLUEIT=PASS PROFILE={profile} FLAG_CHECKS=27/27 TOOL_SWITCHES=6/6 SECTIONS={sections}")
print("CRASH_CHECK=PASS")
PY
