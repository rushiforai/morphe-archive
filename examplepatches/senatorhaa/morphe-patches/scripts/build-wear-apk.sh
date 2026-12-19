#!/usr/bin/env bash
# Patches Clock for Wear OS from a stock APK you already have.
#
# Usage:
#   scripts/build-wear-apk.sh STOCK_WATCH_APK OUTPUT_DIR
#   scripts/build-wear-apk.sh --check-update
#
# Environment:
#   MORPHE_CLI_JAR           Morphe Desktop jar (the CLI). Required.
#   CLOCK_KEYSTORE           Keystore file used to sign. Required. Use the same one as for the phone app.
#   CLOCK_KEY_ALIAS          Key alias inside it. Default: Morphe
#   CLOCK_KEY_PASSWORD_FILE  File holding the key password (one line). Optional: the CLI asks or uses its default.
#   PATCHES_FILE             The .mpp patches bundle. Default: newest patches/build/libs/patches-*.mpp
#
# The stock APK must be Clock for Wear OS 6.12.195.877790408. The script checks this before patching and
# never downloads an APK. --check-update only reads the public release feed and prints a message.
set -euo pipefail

PACKAGE=com.google.android.deskclock
VERSION_NAME=6.12.195.877790408
VERSION_CODE=60326770
EXPECTED_SHA256=43589de67e44b1dfc2076e2a69e61171322fb788ea8faf628a548ddc24bf6545
FEED=https://www.apkmirror.com/apk/google-inc/clock-android-wear/feed/

here=$(cd "$(dirname "$0")/.." && pwd)
SDK=${ANDROID_HOME:-$HOME/Library/Android/sdk}
BUILD_TOOLS=${BUILD_TOOLS:-$(ls -d "$SDK"/build-tools/*/ | sort -V | tail -1)}
BUILD_TOOLS=${BUILD_TOOLS%/}

die() { echo "error: $*" >&2; exit 1; }

check_update() {
  local titles newest
  titles=$(curl -fsS -m 20 -A "clock-sync-version-check" "$FEED" 2>/dev/null \
    | grep -o '<title>Clock (Wear OS) [^<]*</title>' | sed -e 's/<[^>]*>//g' -e 's/ by Google.*//' ) \
    || { echo "warning: could not read the release feed, skipping the update check" >&2; return 0; }
  [ -n "$titles" ] || { echo "warning: the release feed had no Clock (Wear OS) entries" >&2; return 0; }
  newest=$(echo "$titles" | head -1)
  if echo "$newest" | grep -q "$VERSION_NAME"; then
    echo "up to date: $newest"
  else
    echo "newer build listed: $newest"
    echo "These patches are only checked against $VERSION_NAME. Download a newer build by hand from the release page if you want to try it."
  fi
}

if [ "${1:-}" = "--check-update" ]; then check_update; exit 0; fi

[ $# -eq 2 ] || die "usage: $0 STOCK_WATCH_APK OUTPUT_DIR  |  $0 --check-update"
input=$1; outdir=$2
[ -f "$input" ] || die "no such file: $input"
[ -n "${MORPHE_CLI_JAR:-}" ] && [ -f "$MORPHE_CLI_JAR" ] || die "set MORPHE_CLI_JAR to the Morphe Desktop jar"
[ -n "${CLOCK_KEYSTORE:-}" ] && [ -f "$CLOCK_KEYSTORE" ] || die "set CLOCK_KEYSTORE to the keystore file (the one that signs the phone app)"
patches=${PATCHES_FILE:-$(ls -t "$here"/patches/build/libs/patches-*.mpp 2>/dev/null | grep -v -e sources -e javadoc | head -1 || true)}
[ -n "$patches" ] && [ -f "$patches" ] || die "no patches bundle found, run ./gradlew :patches:buildAndroid or set PATCHES_FILE"

echo "Checking the input APK"
badging=$("$BUILD_TOOLS/aapt2" dump badging "$input" 2>/dev/null || true)
badging=$(printf '%s\n' "$badging" | sed -n 1p)
case "$badging" in
  *"name='$PACKAGE'"*"versionCode='$VERSION_CODE'"*"versionName='$VERSION_NAME'"*) ;;
  *) die "not Clock for Wear OS $VERSION_NAME (code $VERSION_CODE). Found: $badging" ;;
esac
actual=$(shasum -a 256 "$input" | cut -d' ' -f1)
[ "$actual" = "$EXPECTED_SHA256" ] || die "SHA-256 differs from the tested APK (expected $EXPECTED_SHA256, got $actual)"

mkdir -p "$outdir"
out="$outdir/Clock-Watch.apk"
rm -f "$out"
args=(patch --keystore "$CLOCK_KEYSTORE" --keystore-entry-alias "${CLOCK_KEY_ALIAS:-Morphe}"
  --patches "$patches" --exclusive -e "Change package name" -e "Allow non-Pixel watches"
  -o "$out")
if [ -n "${CLOCK_KEY_PASSWORD_FILE:-}" ]; then
  pw=$(cat "$CLOCK_KEY_PASSWORD_FILE")
  args+=(--keystore-password "$pw" --keystore-entry-password "$pw")
fi
tmp=$(mktemp -d); trap 'rm -rf "$tmp"' EXIT
java -jar "$MORPHE_CLI_JAR" "${args[@]}" -t "$tmp" "$input"
[ -f "$out" ] || die "patching produced no output"

echo "Verifying the result"
"$here/scripts/check-patched-clock.sh" watch "$out"
echo "Signing certificate (compare with the phone app):"
java -jar "$BUILD_TOOLS/lib/apksigner.jar" verify --print-certs "$out" 2>/dev/null | grep "SHA-256"
echo "Done: $out"
