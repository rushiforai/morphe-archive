#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true ]]
case "${NICOID_OFFICIAL_RELEASE_APPROVED:-}:${GITHUB_REF:-}" in
  VERIFY:refs/heads/main|VERIFY:refs/heads/release/v2.6.3-prep|APPROVE:refs/heads/main) ;;
  *) exit 1 ;;
esac
grep -Fxq 'version = 2.6.3' gradle.properties
export JAVA_HOME="${JAVA_HOME_21_X64:?Java 21 toolchain required}"
export PATH="$JAVA_HOME/bin:$PATH"
java -version
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
release=porting/revisions/v2.6.3-release
bundle=patches/build/libs/patches-2.6.3.mpp
mkdir -p "$(dirname "$bundle")"
python3 "$release/reproduce.py" --cache "$w/inputs" --output "$bundle"
printf '%s  %s\n' '1483abb8db01e9bd3f6eb45b4a0722ecb2379659855be1d5312ed8dd5027ea69' "$bundle" | sha256sum -c -
python3 .github/scripts/verify_android_mpp.py "$bundle" 2.6.3
python3 "$release/test_manager_dex.py" "$bundle"
python3 .github/scripts/verify-release-mpp.py record 2.6.3 "$bundle"
python3 .github/scripts/verify-release-mpp.py check 2.6.3 "$bundle"
