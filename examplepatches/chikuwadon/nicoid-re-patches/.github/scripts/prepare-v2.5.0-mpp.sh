#!/usr/bin/env bash
# CI stages only the pinned stable MPP; it cannot publish.
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true && "${GITHUB_REF:-}" == refs/heads/main ]]
[[ "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == APPROVE || "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == VERIFY ]]
grep -Fxq 'version = 2.5.0' gradle.properties
temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT
export GH_TOKEN="${GH_TOKEN:-${GITHUB_TOKEN:-}}"
command -v zstd
gh release download v2.4.7 --repo "$GITHUB_REPOSITORY" --pattern patches-2.4.7.mpp --dir "$temp"
bundle=patches/build/libs/patches-2.5.0.mpp
test ! -e "$bundle"
mkdir -p "$(dirname "$bundle")"
python3 porting/revisions/v2.5.0-release/restore.py "$temp/patches-2.4.7.mpp" "$bundle"
python3 .github/scripts/verify_android_mpp.py "$bundle" 2.5.0
python3 .github/scripts/verify-release-mpp.py record 2.5.0 "$bundle"
python3 .github/scripts/verify-release-mpp.py check 2.5.0 "$bundle"
