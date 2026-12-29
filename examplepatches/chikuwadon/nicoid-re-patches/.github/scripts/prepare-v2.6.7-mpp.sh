#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true ]]
case "${NICOID_OFFICIAL_RELEASE_APPROVED:-}:${GITHUB_REF:-}" in
  VERIFY:refs/heads/main|APPROVE:refs/heads/main) ;;
  *) exit 1 ;;
esac
grep -Fxq 'version = 2.6.7' gradle.properties
export JAVA_HOME="${JAVA_HOME_21_X64:?JDK21 required}"
export PATH="$JAVA_HOME/bin:$PATH"
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
# Direct public-source build, including all actual owner checks, no private
# predecessor and no output upload. This command cannot publish a release.
python3 -B porting/patcher-compat/ci/current_build.py --build "$w/public-inputs"
bundle=patches/build/libs/patches-2.6.7.mpp
printf '%s  %s\n' '8820177e66efe47005b78d8608646360c12386774b1dfd444fe4769b6517347f' "$bundle" | sha256sum -c -
python3 -B .github/scripts/verify-release-mpp.py record 2.6.7 "$bundle"
python3 -B .github/scripts/verify-release-mpp.py check 2.6.7 "$bundle"
