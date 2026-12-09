#!/usr/bin/env bash
set -euo pipefail

OUT_DIR="${1:-/tmp/gboard-voice-verify}"
mkdir -p "$OUT_DIR"

echo "=== Installed package ==="
adb shell dumpsys package com.topgboard.voicefirst | grep -E "versionName|versionCode|firstInstallTime|lastUpdateTime" | head -n 6 || true
echo "=== Enabled IMEs ==="
adb shell ime list -s
echo "=== Default IME ==="
adb shell settings get secure default_input_method
echo "=== Recent errors/crashes for com.topgboard.voicefirst ==="
adb logcat -d -t 200 | grep -E "com\.topgboard\.voicefirst|AndroidRuntime|VoiceFirst|RamblerUndoStateMachine|AccessoryInputMode" | tail -n 40 || true
echo "=== Capturing screenshot ==="
adb exec-out screencap -p > "$OUT_DIR/screen.png"
echo "Saved: $OUT_DIR/screen.png"
