#!/usr/bin/env bash
# Regenerate patches-bundle.json — the manifest Morphe Manager fetches from the
# repo root on `main` to discover the latest release of this patch source.
#
# Run after build.sh, before committing.
set -euo pipefail

REPO_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APKMOD="${APKMOD_ROOT:-/opt/data/home/.apkmod}"
JAVA="$APKMOD/jdk21/bin/java"
JAR="$APKMOD/lib/morphe-desktop-all.jar"
VERSION="$(sed -n 's/^version=//p' "$REPO_DIR/patches/patch-bundle.properties")"
MPP="morphe-patches-$VERSION.mpp"
PUB="$(cat "$REPO_DIR/morphe-signing.pub")"
REPO_SLUG="ryan-c-official/morphe-patches"

created="$(date -u +%Y-%m-%dT%H:%M:%S)"

# Single-line JSON, matching the shape the manager's ReleaseAsset reads:
# download_url, created_at, public_key, page_url, description, version.
"$JAVA" -cp "$JAR" "$REPO_DIR/scripts/WriteBundleJson.java" \
    "$REPO_DIR/patches-bundle.json" \
    "https://github.com/$REPO_SLUG/releases/download/v$VERSION/$MPP" \
    "https://github.com/$REPO_SLUG/releases/tag/v$VERSION" \
    "$VERSION" "$PUB" "$created" "$(cat "$REPO_DIR/CHANGELOG.md")"

echo "==> wrote $REPO_DIR/patches-bundle.json"
