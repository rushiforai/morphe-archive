#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/lib/common.sh"
files=("$@")
if [[ "${1:-}" == --gemini ]]; then files=("${@:2}"); fi
[[ ${#files[@]} -gt 0 ]] || fail "Usage: $0 [--gemini] PATCHED_APK [...]"
for apk in "${files[@]}"; do require_file "$apk"; done
jar="$BUILD_DIR/VerifyGmsRouting.jar"
"$KOTLINC" "$ROOT/scripts/kotlin/VerifyGmsRouting.kt" -cp "$MORPHE_API" -d "$jar"
"$JAVA" -Xmx1400m -cp "$jar:$MORPHE_API" VerifyGmsRoutingKt "$@"
