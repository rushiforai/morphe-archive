#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true && "${GITHUB_REF:-}" == refs/heads/main ]]
[[ "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == APPROVE || "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == VERIFY ]]
grep -Fxq 'version = 2.5.5' gradle.properties
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
export GH_TOKEN="${GH_TOKEN:-${GITHUB_TOKEN:-}}"
gh release download v2.5.4 --repo "$GITHUB_REPOSITORY" --pattern patches-2.5.4.mpp --dir "$w"
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$w" --smali-only
tools="$w/smali/tools"
ln -s "$tools/dexlib2.jar" "$tools/guava.jar" "$tools/assemble/"
bundle=patches/build/libs/patches-2.5.5.mpp
mkdir -p "$(dirname "$bundle")"
release=porting/revisions/v2.5.5-release
python3 "$release/restore.py" "$w/patches-2.5.4.mpp" "$bundle" --tools "$tools/assemble" --ready "$w/ready"
python3 "$release/verify_refresh_routes.py" "$w/ready/helpers"
printf '%s  %s\n' '5fc3770191cb39c9bd80e9753b17a0ca8bae1b47423a4426b9cd2d3b4b782ee0' "$bundle" | sha256sum -c -
python3 .github/scripts/verify_android_mpp.py "$bundle" 2.5.5
python3 .github/scripts/verify-release-mpp.py record 2.5.5 "$bundle"
python3 .github/scripts/verify-release-mpp.py check 2.5.5 "$bundle"
