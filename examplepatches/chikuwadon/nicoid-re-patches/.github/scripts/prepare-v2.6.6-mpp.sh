#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true ]]
case "${NICOID_OFFICIAL_RELEASE_APPROVED:-}:${GITHUB_REF:-}" in
  VERIFY:refs/heads/main|APPROVE:refs/heads/main) ;;
  *) exit 1 ;;
esac
grep -Fxq 'version = 2.6.6' gradle.properties
export JAVA_HOME="${JAVA_HOME_21_X64:?Java 21 toolchain required}"
export PATH="$JAVA_HOME/bin:$PATH"
java -version
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
release=porting/revisions/v2.6.6-release
cache="$w/patcher-candidate-inputs"
parent="$w/patches-2.6.6-dev.3.mpp"
bundle=patches/build/libs/patches-2.6.6.mpp
test ! -e "$bundle"
mkdir -p "$(dirname "$bundle")"
python3 -B "$release/build-parent.py" "$cache" "$parent"
python3 -B "$release/reproduce.py" --cache "$cache" --base-dev3 "$parent" --output "$bundle"
printf '%s  %s\n' 'e16c11e0c0f24728af828e295d265ae5c584ddf6afe7d4ab9606f0035b9d2063' "$bundle" | sha256sum -c -
python3 -B .github/scripts/verify_android_mpp.py "$bundle" 2.6.6
python3 -B "$release/verify.py" "$parent" "$bundle" --cache "$cache" --repo .
python3 -B "$release/test_manager_dex.py" "$bundle"
python3 -B .github/scripts/verify-release-mpp.py record 2.6.6 "$bundle"
python3 -B .github/scripts/verify-release-mpp.py check 2.6.6 "$bundle"
