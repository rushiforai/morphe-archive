#!/usr/bin/env bash
set -euo pipefail
unset CINEMANA_GRADLE_OFFLINE
# Retry configuration only, never semantic-release publication.
for attempt in 1 2 3; do
  if ./gradlew help --no-daemon; then
    echo "Gradle online preflight passed."
    exit 0
  fi
  if (( attempt < 3 )); then sleep "$((attempt * 5))"; fi
done
result=0
./gradlew --offline :patches:buildAndroid :patches:generatePatchesList --no-daemon --rerun-tasks || result=$?
git restore --worktree -- patches-list.json
if (( result != 0 )); then
  echo "::error::Gradle upstream unavailable or build failed; existing dependency cache could not build this source offline."
  exit "$result"
fi
echo "Verified existing cache; switching Gradle invocations to offline mode."
echo "CINEMANA_GRADLE_OFFLINE=1" >> "${GITHUB_ENV:?CI environment required}"
