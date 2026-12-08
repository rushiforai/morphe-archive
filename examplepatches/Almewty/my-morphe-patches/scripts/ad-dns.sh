#!/usr/bin/env bash
# Blocks or unblocks ad domains on the test phone through Android's Private DNS,
# so an ad patch can be tested the way the main phone runs it: on a network
# whose DNS blocks ad domains.
#
# Usage: scripts/ad-dns.sh on|off|status
#   on      Private DNS = dns.adguard-dns.com (blocks ad domains)
#   off     Private DNS off, as the phone is normally set
#   status  the current setting, and how an ad and a normal domain resolve
#
# Needs the phone's device lock (~/.android/device-locks/README.md). Run `off`
# before releasing it.
set -euo pipefail

SERIAL=${SERIAL:-9727e655}
ADB=${ADB:-$(command -v adb || echo "$LOCALAPPDATA/Android/Sdk/platform-tools/adb.exe")}
LOCK="$HOME/.android/device-locks/phone-$SERIAL.lock"

[ -d "$LOCK" ] || { echo "Take the device lock first: $LOCK" >&2; exit 1; }

adb() { "$ADB" -s "$SERIAL" "$@"; }

case "${1:-}" in
  on)
    adb shell settings put global private_dns_specifier dns.adguard-dns.com
    adb shell settings put global private_dns_mode hostname
    ;;
  off)
    adb shell settings put global private_dns_mode off
    adb shell settings delete global private_dns_specifier >/dev/null
    ;;
  status) ;;
  *)
    echo "Usage: $0 on|off|status" >&2
    exit 2
    ;;
esac

sleep 2
echo "private_dns_mode: $(adb shell settings get global private_dns_mode | tr -d '\r')"
for host in ads.unity3d.com www.google.com; do
  echo "$host: $(adb shell ping -c1 -W2 "$host" 2>&1 | head -1 | tr -d '\r')"
done
