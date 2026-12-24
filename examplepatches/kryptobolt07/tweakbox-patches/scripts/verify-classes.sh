#!/usr/bin/env bash
# Have Android's own compiler verify every class of a patched app. Morphe's --validate only proves that patches apply:
# a hook that reads the wrong register still builds, then crashes with a VerifyError when its screen opens.
#
# Usage: scripts/verify-classes.sh <patched.apk>...     needs a running rooted emulator (ANDROID_SERIAL picks one)
set -euo pipefail

(($#)) || { sed -n '5s/^# //p' "$0" >&2; exit 2; }
tmp=/data/local/tmp/tweakbox-verify
trap 'adb shell "su 0 rm -rf $tmp" >/dev/null 2>&1 || true' EXIT
status=0
for apk in "$@"; do
  adb shell "su 0 rm -rf $tmp; mkdir -p $tmp"
  adb push -q "$apk" "$tmp/app.apk" >/dev/null
  adb logcat -c
  # On success the output file exists. The exit code alone does not survive every su.
  adb shell "su 0 sh -c 'dex2oat=\$(ls /apex/com.android.art/bin/dex2oat64 /apex/com.android.art/bin/dex2oat 2>/dev/null | head -n1)
    \$dex2oat --dex-file=$tmp/app.apk --dex-location=$tmp/app.apk --oat-file=$tmp/app.oat \
      --instruction-set=\$(getprop ro.product.cpu.abi | sed s/arm64-v8a/arm64/) --compiler-filter=verify \
      --abort-on-hard-verifier-error --runtime-arg -Xmx1g && touch $tmp/done'" >/dev/null 2>&1 || true
  if [[ "$(adb shell "su 0 ls $tmp/done" 2>/dev/null | tr -d '\r')" == "$tmp/done" ]]; then
    echo "ok      $(basename "$apk")"
  else
    echo "FAILED  $(basename "$apk")"
    adb logcat -d | grep -v -- '--dex-file' | grep -E 'dex2oat.*(failed to verify|hard failure|error)' | sed 's/^.*\] //' | cut -c1-400 | head -n 10
    status=1
  fi
done
exit "$status"
