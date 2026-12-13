#!/usr/bin/env bash
# Stage the exact MPP that passed the Android 17 device check.
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true && "${GITHUB_REF:-}" == refs/heads/main ]]
[[ "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == APPROVE || "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == VERIFY ]]
grep -Fxq 'version = 2.4.6' gradle.properties

temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT
export GH_TOKEN="${GH_TOKEN:-${GITHUB_TOKEN:-}}"
if gh run download 49053048356 --repo "$GITHUB_REPOSITORY" --name nicoid-re-v2.4.6-recovery-mpp --dir "$temp"; then
  input="$temp/nicoid-re-v2.4.6-recovery.mpp"
else
  # After the Actions artifact expires, verify the same bytes from the public release.
  gh release download v2.4.6 --repo "$GITHUB_REPOSITORY" --pattern patches-2.4.6.mpp --dir "$temp"
  input="$temp/patches-2.4.6.mpp"
fi
printf '%s  %s\n' c1b5d107e27b49cf63c39b8d13d882ab8ca9b52bd59741a7d818785f745b2d41 "$input" | sha256sum --strict -c -
bundle=patches/build/libs/patches-2.4.6.mpp
test ! -e "$bundle"
install -D -m 0644 "$input" "$bundle"
bash .github/scripts/stage-v2.4.6-mpp.sh
python3 .github/scripts/verify-release-mpp.py record 2.4.6 "$bundle"
python3 .github/scripts/verify-v2.4.6-prepared-release.py 2.4.6
