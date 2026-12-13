#!/usr/bin/env bash
# Stage the exact MPP that passed the Android 17 device check.
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true && "${GITHUB_REF:-}" == refs/heads/main ]]
[[ "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == APPROVE || "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == VERIFY ]]
grep -Fxq 'version = 2.4.7' gradle.properties

temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT
export GH_TOKEN="${GH_TOKEN:-${GITHUB_TOKEN:-}}"
if gh run download 49057099610 --repo "$GITHUB_REPOSITORY" --name nicoid-re-v2.4.7-candidate-mpp --dir "$temp"; then
  input="$temp/nicoid-re-v2.4.7-candidate.mpp"
else
  # After the Actions artifact expires, verify the same bytes from the public release.
  gh release download v2.4.7 --repo "$GITHUB_REPOSITORY" --pattern patches-2.4.7.mpp --dir "$temp"
  input="$temp/patches-2.4.7.mpp"
fi
printf '%s  %s\n' 96f89107d39b5e6079e0d9f2770ce312acfb8499a1e4c076f96a0fe229a2360f "$input" | sha256sum --strict -c -
bundle=patches/build/libs/patches-2.4.7.mpp
test ! -e "$bundle"
install -D -m 0644 "$input" "$bundle"
python3 .github/scripts/verify-v2.4.7-prepared-release.py 2.4.7 --candidate "$bundle"
python3 .github/scripts/verify-release-mpp.py record 2.4.7 "$bundle"
python3 .github/scripts/verify-v2.4.7-prepared-release.py 2.4.7
