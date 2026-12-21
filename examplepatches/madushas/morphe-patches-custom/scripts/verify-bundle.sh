#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

# Tests and other JAR-producing tasks must precede the final Android build. Otherwise the
# deliverable can be a JVM-only JAR with no classes.dex for Morphe Manager to import.
./gradlew :patches:test :patches:check :extensions:extension:testDebugUnitTest
# buildAndroid is rerun explicitly: after a generator or jar-producing task it can otherwise
# leave an incremental MPP without classes.dex, which Morphe Manager cannot use.
./gradlew :patches:buildAndroid --rerun

if [[ $# -gt 0 ]]; then
  MPP="$1"
else
  MPP="$(find patches/build/libs -maxdepth 1 -type f -name 'patches-*.mpp' \
    ! -name '*-sources.mpp' ! -name '*-javadoc.mpp' | sort -V | tail -1)"
fi

MPP="$(realpath "$MPP")"
VERSION="$(basename "$MPP" | sed -E 's/^patches-//; s/\.mpp$//')"
PATCH_LIST="${2:-$ROOT/patches-list.json}"

# The verifier hashes the final artifact after its own jar dependency completes.
# Pass -PexpectedSha256 manually for an independent clean-worktree comparison.
./gradlew :patches:verifyBundle \
  -Pbundle="$MPP" \
  -PpatchList="$PATCH_LIST" \
  -PexpectedVersion="$VERSION"
