#!/usr/bin/env bash
# Verify the Imou patches apply to a supported APKS bundle before releasing.
# Usage: tools/check.sh /path/to/imou-stock.apks [patch-name]
set -euo pipefail
cd "$(dirname "$0")/.."
source tools/lib.sh

APK="${1:?Usage: tools/check.sh /path/to/imou-stock.apks [patch-name]}"
PATCH="${2:-Enable Imou premium}"
VERSION="$(cat VERSION)"
[ -f "$APK" ] || { echo "No such file: $APK" >&2; exit 1; }
ensure_toolchain
bash tools/build.sh "$VERSION"

mkdir -p "$TOOLS_DIR/tmp"
OUT="$TOOLS_DIR/check-output.apk"
rm -f "$OUT"

set +e
LOG="$(java -jar "$MORPHE_JAR" patch --unsigned \
    -p "$DIST_DIR/patches-$VERSION.mpp" \
    -e "$PATCH" \
    -o "$OUT" -t "$TOOLS_DIR/tmp" "$APK" 2>&1)"
STATUS=$?
set -e

printf '%s\n' "$LOG" | grep -E "Applied|ERROR|Error|error|fingerprint|Fingerprint|Exception|Saved" || true

if [ $STATUS -ne 0 ] || [ ! -f "$OUT" ]; then
    echo
    echo "Patch did NOT apply. Check the Imou patch entry and fingerprints."
    exit 1
fi
echo "OK: $PATCH applied to $(basename "$APK") -> $OUT"
