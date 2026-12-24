#!/usr/bin/env bash
# Unified local verification runner for Airstrike200/google-photos-patches.
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
GRADLE_OFFLINE="${GRADLE_OFFLINE:---offline}"

cd "$REPO_ROOT"

echo "=== [1/2] Extension lint & format ==="
bash scripts/check-extensions.sh

echo "=== [2/2] Gradle Unit Tests, Lint & Build ==="
./gradlew :patches:test :patches:buildAndroid :extensions:shared:library:lintDebug $GRADLE_OFFLINE

echo
echo "RESULT: ALL CHECKS PASSED"
