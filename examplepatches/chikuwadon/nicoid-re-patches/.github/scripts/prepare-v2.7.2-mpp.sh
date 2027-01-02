#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true ]]
case "${NICOID_OFFICIAL_RELEASE_APPROVED:-}:${GITHUB_REF:-}" in
  VERIFY:refs/heads/main|APPROVE:refs/heads/main) ;;
  *) exit 1 ;;
esac
grep -Fxq 'version = 2.7.2' gradle.properties
export JAVA_HOME="${JAVA_HOME_21_X64:?JDK21 required}"
export PATH="$JAVA_HOME/bin:$PATH"
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
# Direct public-source build, including all actual owner checks, no private
# predecessor and no output upload. This command cannot publish a release.
python3 -B porting/patcher-compat/ci/current_build.py --build "$w/public-inputs"
bundle=patches/build/libs/patches-2.7.2.mpp
printf '%s  %s\n' 'b617940948c72e23ea14cc536ff1400ea914a8967e928397958d550eac236c90' "$bundle" | sha256sum -c -
python3 -B .github/scripts/verify-release-mpp.py record 2.7.2 "$bundle"
python3 -B .github/scripts/verify-release-mpp.py check 2.7.2 "$bundle"
