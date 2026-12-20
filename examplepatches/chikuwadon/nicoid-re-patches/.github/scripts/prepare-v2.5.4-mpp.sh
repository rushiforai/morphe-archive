#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true && "${GITHUB_REF:-}" == refs/heads/main ]]
[[ "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == APPROVE || "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == VERIFY ]]
grep -Fxq 'version = 2.5.4' gradle.properties
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
export GH_TOKEN="${GH_TOKEN:-${GITHUB_TOKEN:-}}"
gh release download v2.5.3 --repo "$GITHUB_REPOSITORY" --pattern patches-2.5.3.mpp --dir "$w"
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$w" --smali-only
tools="$w/smali/tools"
ln -s "$tools/dexlib2.jar" "$tools/guava.jar" "$tools/assemble/"
bundle=patches/build/libs/patches-2.5.4.mpp
mkdir -p "$(dirname "$bundle")"
python3 porting/revisions/v2.5.4-dev.1/build.py "$w/patches-2.5.3.mpp" "$w/dev1.mpp" --tools "$tools/assemble"
python3 porting/revisions/v2.5.4-release/build.py "$w/dev1.mpp" "$bundle" --tools "$tools/assemble" --ready "$w/ready"
python3 porting/revisions/v2.5.4-dev.1/check.py "$w/ready/helpers"
python3 porting/revisions/v2.5.4-dev.2/check.py "$w/ready/helpers"
printf '%s  %s\n' '63949dabf8815d9def5f92cc3efff9dc0d9ae86c9e31d4a97dff15b1308bfa52' "$bundle" | sha256sum -c -
python3 .github/scripts/verify_android_mpp.py "$bundle" 2.5.4
python3 .github/scripts/verify-release-mpp.py record 2.5.4 "$bundle"
python3 .github/scripts/verify-release-mpp.py check 2.5.4 "$bundle"
