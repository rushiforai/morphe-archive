#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true ]]
case "${NICOID_OFFICIAL_RELEASE_APPROVED:-}:${GITHUB_REF:-}" in
  VERIFY:refs/heads/main|APPROVE:refs/heads/main) ;;
  *) exit 1 ;;
esac
grep -Fxq 'version = 2.6.5' gradle.properties
export JAVA_HOME="${JAVA_HOME_21_X64:?Java 21 toolchain required}"
export PATH="$JAVA_HOME/bin:$PATH"
java -version
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
release=porting/revisions/v2.6.5-release
dev=patches/build/libs/patches-2.6.5-dev.19.mpp
bundle=patches/build/libs/patches-2.6.5.mpp
test ! -e "$dev" && test ! -e "$bundle"
# Canonical cold build, never substituting a generic Gradle artifact or fetching
# a private dev MPP. Keep its private output out of the publication directory.
RUNNER_TEMP="$w" bash porting/patcher-compat/ci/build-candidate.sh 2.6.5-dev.19
cache="$w/patcher-candidate-inputs"
parent="$cache/verified-2.6.5-dev.19.mpp"
printf '%s  %s\n' '84f8406224983a7f5dd8315e3488b4047229f8d184e799ed730f7b15f6d58607' "$dev" | sha256sum -c -
mv "$dev" "$parent"
python3 -B "$release/reproduce.py" --cache "$cache" --base-dev19 "$parent" --output "$bundle"
printf '%s  %s\n' 'bf34b496fe0f1ec6c98193ee6c1981686404df3b32a404c0b1c19502d7263233' "$bundle" | sha256sum -c -
python3 -B .github/scripts/verify_android_mpp.py "$bundle" 2.6.5
python3 -B "$release/verify.py" "$parent" "$bundle" --cache "$cache" --repo .
python3 -B "$release/test_manager_dex.py" "$bundle"
python3 -B .github/scripts/verify-release-mpp.py record 2.6.5 "$bundle"
python3 -B .github/scripts/verify-release-mpp.py check 2.6.5 "$bundle"
