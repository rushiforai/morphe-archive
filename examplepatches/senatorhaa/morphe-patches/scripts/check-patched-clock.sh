#!/usr/bin/env bash
# Checks Clock APKs patched with these patches, without a device.
#
# Usage:
#   scripts/check-patched-clock.sh phone PATCHED_PHONE.apk
#   scripts/check-patched-clock.sh watch PATCHED_WATCH.apk
#   scripts/check-patched-clock.sh same-key PATCHED_PHONE.apk PATCHED_WATCH.apk
#
# Needs java and the Android SDK build-tools (aapt2, dexdump, lib/apksigner.jar).
# BUILD_TOOLS defaults to the newest build-tools in ANDROID_HOME (default ~/Library/Android/sdk).
set -euo pipefail

NEW_RE='dev\.senatorhaa\.clocksync'
OLD_RE='com\.google\.android\.deskclock'
SDK=${ANDROID_HOME:-$HOME/Library/Android/sdk}
BUILD_TOOLS=${BUILD_TOOLS:-$(ls -d "$SDK"/build-tools/*/ | sort -V | tail -1)}
BUILD_TOOLS=${BUILD_TOOLS%/}
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
failed=0

# expect DESCRIPTION EXPECTED ACTUAL
expect() {
  if [ "$2" = "$3" ]; then echo "ok   $1"; else echo "FAIL $1: expected $2, got $3"; failed=1; fi
}

# expect_count DESCRIPTION EXPECTED REGEX NAME: the number of lines of $work/NAME matching REGEX.
# On a mismatch it prints the matching lines (at most 5).
expect_count() {
  local actual
  actual=$(grep -cE -- "$3" "$work/$4" || true)
  if [ "$actual" = "$2" ]; then
    echo "ok   $1"
  else
    echo "FAIL $1: expected $2, got $actual"
    grep -E -- "$3" "$work/$4" | head -5 | sed 's/^[[:space:]]*/       | /' || true
    failed=1
  fi
}

apksigner() { java -jar "$BUILD_TOOLS/lib/apksigner.jar" "$@"; }

read_apk() {
  "$BUILD_TOOLS/aapt2" dump badging "$1" > "$work/badging" 2>/dev/null
  "$BUILD_TOOLS/aapt2" dump xmltree --file AndroidManifest.xml "$1" > "$work/manifest"
  "$BUILD_TOOLS/aapt2" dump resources "$1" > "$work/resources" 2>/dev/null
  mkdir -p "$work/dex"
  unzip -q -o "$1" 'classes*.dex' -d "$work/dex"
  "$BUILD_TOOLS/dexdump" -d "$work"/dex/classes*.dex > "$work/code" 2>/dev/null
}

check_common() {
  expect "signature verifies" 1 "$(apksigner verify "$1" >/dev/null 2>&1 && echo 1 || echo 0)"
  # Two watch classes look up ids with getIdentifier(name, "id", getPackageName()).
  expect_count "resource table package" 1 "^Package name=$NEW_RE " resources
  expect_count "provider authority" 1 "authorities\(0x[0-9a-f]+\)=\"$NEW_RE\.provider\"" manifest
  expect_count "old provider authorities" 0 "authorities\(0x[0-9a-f]+\)=\"$OLD_RE\." manifest
}

check_phone() {
  read_apk "$1"
  expect_count "package name and version" 1 "^package: name='$NEW_RE' versionCode='76133281'" badging
  check_common "$1"
  expect_count "original-package aliases removed" 0 'E: original-package' manifest
  expect_count "dynamic receiver permission" 2 "=\"$NEW_RE\.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION\"" manifest
  expect_count "alert broadcast permission" 1 "=\"$NEW_RE\.permission\.RECEIVE_ALERT_BROADCASTS\"" manifest
  expect_count "old permissions in manifest" 0 "=\"$OLD_RE\.(DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION|permission\.)" manifest
  expect_count "alert broadcast permission in code" 2 "const-string.*\"$NEW_RE\.permission\.RECEIVE_ALERT_BROADCASTS\"" code
  expect_count "old alert broadcast permission in code" 0 "const-string.*\"$OLD_RE\.permission\.RECEIVE_ALERT_BROADCASTS\"" code
}

check_watch() {
  read_apk "$1"
  expect_count "package name and version" 1 "^package: name='$NEW_RE' versionCode='60326770'" badging
  check_common "$1"
  expect_count "startup authority" 1 "authorities\(0x[0-9a-f]+\)=\"$NEW_RE\.androidx-startup\"" manifest
  expect_count "dynamic receiver permission" 1 "=\"$NEW_RE\.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION\"" manifest
  for pair in READ_PERMISSION:2 permission.REMOVE_ALARM:3 permission.DEBUG:2 permission.MUTATE_TIMER:5; do
    name=${pair%%:*}
    expect_count "wear permission $name" "${pair##*:}" "=\"$NEW_RE\.wear\.${name//./\\.}\"" manifest
  done
  expect_count "old permissions in manifest" 0 '="com\.google\.android\.(wearable\.)?deskclock\.([A-Z_]*PERMISSION|permission\.)' manifest
  expect_count "provider URIs in code" 3 "const-string.*\"content://$NEW_RE\.provider/" code
  expect_count "old provider URIs in code" 0 "const-string.*\"content://$OLD_RE\.provider/" code
  expect_count "Pixel Watch 2023 feature optional" 1 "^ *uses-feature-not-required: name='com\.google\.android\.feature\.PIXEL_WATCH_2023_EXPERIENCE'" badging
  expect_count "Pixel Watch feature checks in code" 0 'const-string.*"com\.google\.android\.feature\.(PIXEL_WATCH_EXPERIENCE|PIXEL_EXPERIENCE_WATCH)"' code
  # The stock app has 5 of these, the patch adds 3.
  expect_count "watch feature checks in code" 8 'const-string.*"android\.hardware\.type\.watch"' code
}

same_key() {
  local phone watch
  apksigner verify --print-certs "$1" > "$work/phone-certs" 2>&1 || true
  apksigner verify --print-certs "$2" > "$work/watch-certs" 2>&1 || true
  phone=$(awk '/certificate SHA-256 digest/ {print $NF; exit}' "$work/phone-certs")
  watch=$(awk '/certificate SHA-256 digest/ {print $NF; exit}' "$work/watch-certs")
  echo "phone certificate SHA-256: $phone"
  echo "watch certificate SHA-256: $watch"
  expect "certificate found" 1 "$([ -n "$phone" ] && echo 1 || echo 0)"
  expect "same signing certificate" "$phone" "$watch"
}

case "${1:-}" in
  phone) check_phone "$2" ;;
  watch) check_watch "$2" ;;
  same-key) same_key "$2" "$3" ;;
  *) sed -n '2,10p' "$0"; exit 2 ;;
esac
exit "$failed"
