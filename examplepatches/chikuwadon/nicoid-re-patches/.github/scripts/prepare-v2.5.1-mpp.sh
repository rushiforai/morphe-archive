#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true && "${GITHUB_REF:-}" == refs/heads/main ]]
[[ "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == APPROVE || "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == VERIFY ]]
grep -Fxq 'version = 2.5.1' gradle.properties
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
export GH_TOKEN="${GH_TOKEN:-${GITHUB_TOKEN:-}}"
gh release download v2.5.0 --repo "$GITHUB_REPOSITORY" --pattern patches-2.5.0.mpp --dir "$w"
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$w" --smali-only
tools="$w/smali/tools"
ln -s "$tools/dexlib2.jar" "$tools/guava.jar" "$tools/assemble/"
baseline="$w/patches-2.5.0.mpp"
for n in 1 2 3; do
  next="$w/dev.$n.mpp"
  python3 "porting/revisions/v2.5.1-dev.$n/build.py" --baseline "$baseline" --tools "$tools/assemble" --out "$next"
  baseline="$next"
done
bundle=patches/build/libs/patches-2.5.1.mpp
mkdir -p "$(dirname "$bundle")"
python3 porting/revisions/v2.5.1-release/promote.py --baseline "$baseline" --tools "$tools/assemble" --out "$bundle"
echo "aafc310383421e8114fa2c5d94c21ca962558ec86f163ea863613d65076e7020  $bundle" | sha256sum -c -
python3 .github/scripts/verify_android_mpp.py "$bundle" 2.5.1
python3 .github/scripts/verify-release-mpp.py record 2.5.1 "$bundle"
python3 .github/scripts/verify-release-mpp.py check 2.5.1 "$bundle"
