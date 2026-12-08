#!/usr/bin/env bash
set -euo pipefail
revision=$(cd "$(dirname "$0")" && pwd -P)
base=$(realpath "$1")
inputs=$(realpath "$2")
output=$(realpath -m "$3")
version=${4:-2.4.2-dev.1}
case "$version" in
    2.4.2-dev.1|2.4.2-dev.2|2.4.2-dev.3) ;;
    *) exit 2 ;;
esac
source_version="$version"
if [[ "$version" == 2.4.2-dev.3 ]]; then source_version=2.4.2-dev.2; fi
source_dir="$revision/../v$source_version"
temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT
mkdir -p "$temp/classes"
java -jar "$inputs/ecj.jar" -8 -g:none -proc:none -cp "$inputs/android.jar" -d "$temp/classes" \
    "$source_dir/SettingsCastActions.java" "$revision/compile-only/"*.java \
    "$revision/../v2.4.1-dev.7/compile-only/"{CastContext,CastSession,Session,SessionManager,SessionManagerListener}.java
java -cp "$inputs/r8.jar" com.android.tools.r8.D8 --min-api 28 --no-desugaring \
    --lib "$inputs/android.jar" --output "$temp" "$temp"/classes/e/e/a/SettingsCastActions*.class
python3 "$revision/build_candidate.py" "$base" "$inputs/smali" "$temp/classes.dex" "$output" "$version"
root=$(cd "$revision/../../.." && pwd -P)
python3 "$root/.github/scripts/verify_android_mpp.py" "$output" "$version"
