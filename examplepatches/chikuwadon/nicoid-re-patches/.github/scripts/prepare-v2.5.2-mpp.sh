#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true && "${GITHUB_REF:-}" == refs/heads/main ]]
[[ "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == APPROVE || "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == VERIFY ]]
grep -Fxq 'version = 2.5.2' gradle.properties
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
export GH_TOKEN="${GH_TOKEN:-${GITHUB_TOKEN:-}}"
gh release download v2.5.1 --repo "$GITHUB_REPOSITORY" --pattern patches-2.5.1.mpp --dir "$w"
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$w" --smali-only
tools="$w/smali/tools"
ln -s "$tools/dexlib2.jar" "$tools/guava.jar" "$tools/assemble/"
bundle=patches/build/libs/patches-2.5.2.mpp
mkdir -p "$(dirname "$bundle")"
python3 porting/revisions/v2.5.2-release/restore.py "$w/patches-2.5.1.mpp" "$bundle" --tools "$tools/assemble"
printf '%s  %s\n' '8ed0e2a936d4af5c49b9ded6db9eb1c27f396f6fb65f51b4a94a84064b8fb611' "$bundle" | sha256sum -c -
python3 .github/scripts/verify_android_mpp.py "$bundle" 2.5.2
python3 .github/scripts/verify-release-mpp.py record 2.5.2 "$bundle"
python3 .github/scripts/verify-release-mpp.py check 2.5.2 "$bundle"
