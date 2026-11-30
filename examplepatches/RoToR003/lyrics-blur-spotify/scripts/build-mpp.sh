#!/usr/bin/env bash
# Build this patch as a .mpp bundle locally, mirroring CI (.github/workflows/build-mpp.yml):
#   1. clones southstar21dev/southstar21-patches (build toolchain only)
#   2. strips upstream sources so ONLY this repo's patches are bundled (scripts/prepare-upstream.sh)
#   3. copies this repo's patch sources into it (patches/ and extensions/ trees)
#   4. adds AppTarget("9.2.4.2644") as a verified Spotify target (scripts/add-app-target.py)
#   5. builds with the upstream Gradle wrapper
#   6. copies the produced bundle into ./out/
#
# Publishing still happens only via the workflow's manual dispatch. The bundle contains
# ONLY this repository's patch.
#

# Requirements on the machine:
#   - JDK 21 (the upstream CI uses Temurin 21)
#   - Android SDK (only for compiling the extension module; set ANDROID_HOME / ANDROID_SDK_ROOT)
#   - a GitHub token with read:packages (Morphe registry), passed as GITHUB_TOKEN / GITHUB_ACTOR
#
# Usage:
#   GITHUB_ACTOR=<you> GITHUB_TOKEN=<github-classic-token-with-read:packages> ./scripts/build-mpp.sh
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
UPSTREAM_URL="${UPSTREAM_URL:-https://github.com/southstar21dev/southstar21-patches}"
UPSTREAM_REF="${UPSTREAM_REF:-main}"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

echo "==> Cloning $UPSTREAM_URL ($UPSTREAM_REF)"
git clone --depth 1 --branch "$UPSTREAM_REF" "$UPSTREAM_URL" "$WORK/southstar21-patches"

echo "==> Stripping upstream sources (keep ONLY this repo's patches)"
bash "$REPO_ROOT/scripts/prepare-upstream.sh" "$WORK/southstar21-patches"

cd "$WORK/southstar21-patches"

echo "==> Copying patch files"
# Copy the whole patch + extension trees; the overlay may carry several patches.
if [ -d "$REPO_ROOT/patches" ]; then (cd "$REPO_ROOT/patches" && tar cf - .) | tar xf - -C patches; else echo "WARNING: no patches/ tree — overlay is empty"; fi
if [ -d "$REPO_ROOT/extensions/spotify" ]; then (cd "$REPO_ROOT/extensions/spotify" && tar cf - src) | tar xf - -C extensions/spotify; else echo "WARNING: no extensions/spotify tree — no extension code will be bundled"; fi

echo "==> Adding Spotify 9.2.4.2644 as a verified target"
python3 "$REPO_ROOT/scripts/add-app-target.py" \
   patches/src/main/kotlin/app/southstar21/patches/spotify/shared/Constants.kt

echo "==> Building .mpp (this needs the GitHub token and downloads Gradle + deps)"
./gradlew :patches:buildAndroid generatePatchesList --no-daemon

mkdir -p "$REPO_ROOT/out"
find patches/build/libs -name '*.mpp' -not -name '*-sources.mpp' -not -name '*-javadoc.mpp' \
  -exec cp {} "$REPO_ROOT/out/" \;

echo "==> Done. Bundle(s):"
ls -l "$REPO_ROOT/out/"
echo "Bundle(s) in ./out/ contain only this repository's patches. Publish via the workflow (workflow_dispatch) or add the .mpp manually (see README)."
