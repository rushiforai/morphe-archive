#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/lib/common.sh"
args=("$@")
while [[ "${1:-}" == --gemini || "${1:-}" == --morphe8 || "${1:-}" == --auto ]]; do shift; done
files=("$@")
[[ ${#files[@]} -gt 0 ]] || fail "Usage: $0 [--gemini] [--morphe8] [--auto] PATCHED_APK [...]"
for apk in "${files[@]}"; do require_file "$apk"; done
jar="$BUILD_DIR/VerifyGmsRouting.jar"
"$KOTLINC" "$ROOT/scripts/kotlin/VerifyGmsRouting.kt" -cp "$MORPHE_API" -d "$jar"
"$JAVA" -Xmx1400m -cp "$jar:$MORPHE_API" VerifyGmsRoutingKt "${args[@]}"
