#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true && "${GITHUB_REF:-}" == refs/heads/main ]]
[[ "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == APPROVE || "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == VERIFY ]]
grep -Fxq 'version = 2.6.1' gradle.properties
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
export GH_TOKEN="${GH_TOKEN:-${GITHUB_TOKEN:-}}"
gh release download v2.6.0 --repo "$GITHUB_REPOSITORY" --pattern patches-2.6.0.mpp --dir "$w"
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$w" --smali-only
tools="$w/smali/tools"
mkdir "$w/jars"
find "$tools" -name "*.jar" -type f -exec ln -s {} "$w/jars/" \;

bundle=patches/build/libs/patches-2.6.1.mpp
mkdir -p "$(dirname "$bundle")"
release=porting/revisions/v2.6.1-release
parts=("$release"/overlay-parts/part-??)
[[ "${#parts[@]}" == 24 ]]
cat "${parts[@]}" > "$w/cumulative-overlay.zip"
printf '%s  %s\n' 'b76ef087cce94ebe208e5361365f72be8fd981b36c1b249b1995c1d8a7851af6' "$w/cumulative-overlay.zip" | sha256sum -c -
python3 "$release/reconstruct.py" "$w/patches-2.6.0.mpp" "$bundle" "$w/jars" "$w/cumulative-overlay.zip"
printf '%s  %s\n' 'dc93be4ee4562886a41cc256eb482ece869b0099dbae184781d5788555f2adfd' "$bundle" | sha256sum -c -
python3 .github/scripts/verify_android_mpp.py "$bundle" 2.6.1
python3 .github/scripts/verify-release-mpp.py record 2.6.1 "$bundle"
python3 .github/scripts/verify-release-mpp.py check 2.6.1 "$bundle"
