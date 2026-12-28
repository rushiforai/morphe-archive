#!/usr/bin/env bash
# Starts a fresh fake event with PDGA Live on the Android emulator and a connected Pebble emulator.
# Usage: start.sh [basalt|chalk|...]   Options: FORMAT=D (doubles), TEE=3 (shotgun start), LEAGUE=1 (nine-hole league), AVD=<name>
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
root=$(cd "$here/../.." && pwd)
watch=${1:-basalt}
app=com.pdga.mobile
for sdk in "${ANDROID_HOME:-}" "$HOME/Android/Sdk"; do
  [ -x "$sdk/emulator/emulator" ] && break
done
avd=${AVD:-udisc-test}
out=$here/build
mkdir -p "$out"
export ANDROID_HOME=$sdk ANDROID_SDK_ROOT=$sdk DISPLAY=${DISPLAY:-:0}
export XAUTHORITY=${XAUTHORITY:-$(ls -t /run/user/$UID/.mutter-Xwaylandauth.* 2>/dev/null | head -1)}
phone() { adb -s emulator-5554 "$@"; }

if ! adb devices | grep -q '^emulator-5554'; then
  echo "Starting the Android emulator"
  setsid "$sdk/emulator/emulator" -avd "$avd" -no-snapshot -gpu swiftshader_indirect >"$out/emulator.log" 2>&1 &
fi
timeout 90 adb -s emulator-5554 wait-for-device || { tail -n 5 "$out/emulator.log"; exit 1; }
until [ "$(phone shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = 1 ]; do sleep 2; done

echo "Starting the fake server"
[ -d "$here/node_modules" ] || (cd "$here" && npm ci --silent)
old=$(ss -ltnp 'sport = :8787 or sport = :8788' | grep -oE 'pid=[0-9]+' | cut -d= -f2 | sort -u || true)
if [ -n "$old" ]; then kill $old; sleep 1; fi
setsid node "$here/server.js" >"$out/server.log" 2>&1 &
phone reverse tcp:8787 tcp:8787 >/dev/null

echo "Starting the $watch emulator"
pebble kill >/dev/null 2>&1 || true
install_watchapp() {
  (cd "$root/watchapps/pdga-live" && { [ -f build/pdga-live.pbw ] || pebble build; } &&
    timeout 60 pebble install --emulator "$watch") >"$out/watch.log" 2>&1
}
if ! install_watchapp; then
  echo "The watch emulator didn't start. Resetting its storage and retrying"
  pebble kill >/dev/null 2>&1 || true
  pkill -x qemu-pebble || true
  # Stopping an emulator while it writes can corrupt this file, and then the firmware never boots.
  for flash in ~/.local/share/pebble-sdk/*/"$watch"/qemu_spi_flash.bin; do mv "$flash" "$flash.bad"; done
  install_watchapp || { tail -5 "$out/watch.log"; exit 1; }
fi
read -r port pypkjs < <(python3 -c '
import json, sys
info = next(iter(json.load(open("/tmp/pb-emulator.json"))[sys.argv[1]].values()))
print(info["qemu"]["port"], info["pypkjs"]["pid"])' "$watch")
# Only one phone can be connected to the watch, and pypkjs acts as one.
kill "$pypkjs" 2>/dev/null || true
sleep 1
echo "$watch" >"$out/platform"
setsid python3 "$here/relay.py" 8788 "$port" 8789 >"$out/relay.log" 2>&1 &
phone reverse tcp:8788 tcp:8788 >/dev/null
phone shell am start -n coredevices.coreapp/.MainActivity >/dev/null 2>&1 || true
sleep 6
phone shell am broadcast -a coredevices.coreapp.ADD_QEMU_WATCH \
  -n coredevices.coreapp/coredevices.coreapp.debug.QemuSetupReceiver \
  --es host 127.0.0.1 --ei port 8788 >/dev/null
sleep 8

echo "Installing PDGA Live"
[ -f "$out/pdga-mock.apk" ] || "$here/build.sh"
phone install -r "$out/pdga-mock.apk" >/dev/null
phone shell pm clear "$app" >/dev/null
phone shell pm grant "$app" android.permission.POST_NOTIFICATIONS 2>/dev/null || true
phone shell am start -n "$app/.MainActivity" >/dev/null
echo "Ready. In PDGA Live: Scorecard tab, then start round 1."
