#!/usr/bin/env bash
# Verify the patch still applies to an app build before releasing.
# Usage: tools/check.sh /path/to/app.apk
set -euo pipefail
cd "$(dirname "$0")/.."
source tools/lib.sh

APK="${1:?Usage: tools/check.sh /path/to/app.apk}"
VERSION="$(cat VERSION)"
[ -f "$APK" ] || { echo "No such file: $APK" >&2; exit 1; }
ensure_toolchain
[ -f "$DIST_DIR/patches-$VERSION.mpp" ] || bash tools/build.sh "$VERSION"

mkdir -p "$TOOLS_DIR/tmp"
OUT="$TOOLS_DIR/check-output.apk"
rm -f "$OUT"

set +e
LOG="$(java -jar "$MORPHE_JAR" patch --unsigned \
    -p "$DIST_DIR/patches-$VERSION.mpp" \
    -e "Enable premium" \
    -o "$OUT" -t "$TOOLS_DIR/tmp" "$APK" 2>&1)"
STATUS=$?
set -e

printf '%s\n' "$LOG" | grep -E "Applied|ERROR|Error|error|fingerprint|Fingerprint|Exception|Saved" || true

if [ $STATUS -ne 0 ] || [ ! -f "$OUT" ]; then
    echo
    echo "Patch did NOT apply. If a fingerprint failed, update the matching entry in"
    echo "patches/src/main/kotlin/app/v1b3harshal/patches/vpngate/premium/Fingerprints.kt."
    exit 1
fi
echo "OK: patch applied to $(basename "$APK") -> $OUT"
