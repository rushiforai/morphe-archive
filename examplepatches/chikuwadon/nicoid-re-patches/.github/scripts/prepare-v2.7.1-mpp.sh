#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true ]]
case "${NICOID_OFFICIAL_RELEASE_APPROVED:-}:${GITHUB_REF:-}" in
  VERIFY:refs/heads/main|APPROVE:refs/heads/main) ;;
  *) exit 1 ;;
esac
grep -Fxq 'version = 2.7.1' gradle.properties
export JAVA_HOME="${JAVA_HOME_21_X64:?JDK21 required}"
export PATH="$JAVA_HOME/bin:$PATH"
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
# Direct public-source build, including all actual owner checks, no private
# predecessor and no output upload. This command cannot publish a release.
python3 -B porting/patcher-compat/ci/current_build.py --build "$w/public-inputs"
bundle=patches/build/libs/patches-2.7.1.mpp
printf '%s  %s\n' 'df5e2433dc3e728d468d175ea678f2e1c9dfb9b92b659f62b4be15f6f70b6b10' "$bundle" | sha256sum -c -
python3 -B .github/scripts/verify-release-mpp.py record 2.7.1 "$bundle"
python3 -B .github/scripts/verify-release-mpp.py check 2.7.1 "$bundle"
