#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true ]]
case "${NICOID_OFFICIAL_RELEASE_APPROVED:-}:${GITHUB_REF:-}" in
  VERIFY:refs/heads/main|APPROVE:refs/heads/main) ;;
  *) exit 1 ;;
esac
grep -Fxq 'version = 2.6.4' gradle.properties
export JAVA_HOME="${JAVA_HOME_21_X64:?Java 21 toolchain required}"
export PATH="$JAVA_HOME/bin:$PATH"
java -version
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
release=porting/revisions/v2.6.4-release
bundle=patches/build/libs/patches-2.6.4.mpp
mkdir -p "$(dirname "$bundle")"
python3 -B "$release/reproduce.py" --cache "$w/inputs" --output "$bundle"
printf '%s  %s\n' 'd4d7e799cda55788c8fd52a1340c7db7e59939d7911f6ef9951ef3eec555e1c9' "$bundle" | sha256sum -c -
python3 -B .github/scripts/verify_android_mpp.py "$bundle" 2.6.4
python3 -B "$release/verify.py" "$w/inputs/verified-2.6.4-dev.21.mpp" "$bundle" --cache "$w/inputs" --repo .
python3 -B "$release/test_manager_dex.py" "$bundle"
python3 .github/scripts/verify-release-mpp.py record 2.6.4 "$bundle"
python3 .github/scripts/verify-release-mpp.py check 2.6.4 "$bundle"
