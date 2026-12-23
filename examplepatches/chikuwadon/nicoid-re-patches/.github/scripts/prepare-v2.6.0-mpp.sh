#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true && "${GITHUB_REF:-}" == refs/heads/main ]]
[[ "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == APPROVE || "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == VERIFY ]]
grep -Fxq 'version = 2.6.0' gradle.properties
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
export GH_TOKEN="${GH_TOKEN:-${GITHUB_TOKEN:-}}"
gh release download v2.5.6 --repo "$GITHUB_REPOSITORY" --pattern patches-2.5.6.mpp --dir "$w"
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$w" --smali-only
tools="$w/smali/tools"
mkdir "$w/jars"
find "$tools" -name "*.jar" -type f -exec ln -s {} "$w/jars/" \;

bundle=patches/build/libs/patches-2.6.0.mpp
mkdir -p "$(dirname "$bundle")"
release=porting/revisions/v2.6.0-release
parts=("$release"/overlay-parts/part-??)
[[ "${#parts[@]}" == 23 ]]
cat "${parts[@]}" > "$w/cumulative-overlay.zip"
printf '%s  %s\n' '777cd50d94673cb30f013f8eaed6233bb52a8709f0a66e87b1f4939c4f18b67c' "$w/cumulative-overlay.zip" | sha256sum -c -
python3 "$release/reconstruct.py" "$w/patches-2.5.6.mpp" "$bundle" "$w/jars" "$w/cumulative-overlay.zip"
printf '%s  %s\n' '69438668d5633b4468a18611fc350dbea679ccd4fc4c2e2b8a94824a5085b955' "$bundle" | sha256sum -c -
python3 .github/scripts/verify_android_mpp.py "$bundle" 2.6.0
python3 .github/scripts/verify-release-mpp.py record 2.6.0 "$bundle"
python3 .github/scripts/verify-release-mpp.py check 2.6.0 "$bundle"
