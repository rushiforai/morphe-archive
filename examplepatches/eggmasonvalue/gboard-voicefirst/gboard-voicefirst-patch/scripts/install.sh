#!/usr/bin/env bash
set -euo pipefail

SCRIPTS_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
WORKSPACE_ROOT="$(cd "$SCRIPTS_DIR/../.." && pwd)"
OUT_APK="${1:-$WORKSPACE_ROOT/output/Gboard-Voice.apk}"

echo "==> Installing $OUT_APK side-by-side (com.topgboard.voicefirst)"
adb install -r "$OUT_APK"
adb shell am force-stop com.topgboard.voicefirst || true
echo "==> Installed! Available voice-first IME:"
adb shell ime list -a | grep -A 2 "com.topgboard.voicefirst" || true
