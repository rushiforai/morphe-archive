#!/usr/bin/env bash
# Validate the stable v2.4.6 MPP built from the approved source tree.
set -euo pipefail
[[ "${GITHUB_ACTIONS:-}" == true && "${GITHUB_REF:-}" == refs/heads/main ]] || {
  echo "::error::Official staging requires main Actions" >&2; exit 1;
}
[[ "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == APPROVE || "${NICOID_OFFICIAL_RELEASE_APPROVED:-}" == VERIFY ]] || {
  echo "::error::Explicit approval or verification required" >&2; exit 1;
}
grep -Fxq 'version = 2.4.6' gradle.properties
mpp=patches/build/libs/patches-2.4.6.mpp
python3 .github/scripts/verify-v2.4.6-prepared-release.py 2.4.6 --candidate "$mpp"
sha256sum "$mpp"
