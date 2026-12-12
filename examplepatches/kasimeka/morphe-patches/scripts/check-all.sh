#!/usr/bin/env bash
# Unified local verification & bug-finder runner for kasimeka/morphe-patches.
#
# Usage:
#   ./scripts/check-all.sh           # Fast suites + Gradle tests + Lint + buildAndroid (default)
#   ./scripts/check-all.sh --quick   # Pure-JDK runtime tests & AST bug finder only (~15s)
#   ./scripts/check-all.sh --latest  # Fast + verify-bindings.sh --latest against newest stock APK
#   ./scripts/check-all.sh --full    # Fast + verify-bindings.sh across all stock APKs

set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MODE="default"
GRADLE_OFFLINE="${GRADLE_OFFLINE:---offline}"

case "${1:-}" in
    --quick) MODE="quick" ;;
    --latest) MODE="latest" ;;
    --full) MODE="full" ;;
    "") ;;
    *)
        echo "Usage: $0 [--quick|--latest|--full]" >&2
        exit 2
        ;;
esac

cd "$REPO_ROOT"

echo "=== [1/3] Security Regression Suite ==="
sh tests/security/run.sh

echo "=== [2/3] Toolkit Export/Ledger/Flags Suite ==="
sh tests/toolkit/run.sh

echo "=== Extension contract with the patches (needs compiled debug classes) ==="
(cd "$REPO_ROOT" && ./gradlew $GRADLE_OFFLINE -q :extensions:shared:library:compileDebugKotlin :extensions:shared:library:compileDebugJavaWithJavac && sh tests/contract/run.sh)

echo "=== [3/3] Extension dead code, lint and format ==="
bash scripts/check-extensions.sh

if [[ "$MODE" == "quick" ]]; then
    echo
    echo "RESULT: QUICK CHECKS PASSED"
    exit 0
fi

echo "=== [6/7] Gradle Unit Tests, Lint & Build ==="
./gradlew :patches:test :patches:buildAndroid :extensions:shared:library:lintDebug $GRADLE_OFFLINE

if [[ "$MODE" == "latest" ]]; then
    echo "=== [7/7] Stock APK Binding Verification (Latest) ==="
    bash scripts/verify-bindings.sh --latest
elif [[ "$MODE" == "full" ]]; then
    echo "=== [7/7] Stock APK Binding Verification (All APKs) ==="
    bash scripts/verify-bindings.sh
fi

echo
echo "RESULT: ALL VERIFICATION CHECKS PASSED ($MODE)"
