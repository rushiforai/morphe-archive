#!/usr/bin/env bash
# Source reconstruction fallback. Use the exact historical development tree.
set -euo pipefail
repo=$(pwd -P)
w=$(realpath "$1")
out=$(realpath -m "$2")
src="$w/dev8-source"
build="$w/dev8-build"
mkdir -p "$build"
git worktree add --detach "$src" 8dc15a64da04f89fe192b51f1e0037c199a885ee
trap 'git -C "$repo" worktree remove --force "$src"' EXIT
cd "$src"
r="$src/porting/revisions/v2.3.0-release"
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
test -n "$sdk"
android="$sdk/platforms/android-37.2/android.jar"
if [[ ! -f "$android" ]]; then sdkmanager --install 'platforms;android-37.2'; fi
python3 "$r/tools/check_sources.py"
python3 "$r/tools/prepare_ci.py" "$build" --android-jar "$android"
# Retain the historical independent compile targets and reconstruction driver.
mkdir -p "$build/baseline-host" "$build/delivery"
git archive 16f637b55106b8cf3df790997efeae6ae9ea83e5 porting/revisions/v2.3.0-release/patch-implementation | tar -x -C "$build/baseline-host"
(cd "$build"; python3 "$r/tools/fetch_kotlin.py" tools/kotlin; bash "$r/tools/compile.sh" "$build/baseline-host/porting/revisions/v2.3.0-release/patch-implementation" compiled;
python3 "$r/tools/stage.py" "$build/smali" "$build/resources" 2.3.2-dev.2;
python3 "$r/pack.py" "$build/resources" "$build/compiled" "$build/delivery/nicoid-re-v2.3.2-dev.2.mpp" 2.3.2-dev.2)
# The integration stage checks exact reviewed dev.2 and reconstructs dev.3.
sed -i 's#https\\://services.gradle.org/distributions/gradle-9.9.3-bin.zip#https\\://downloads.gradle.org/distributions/gradle-9.9.3-bin.zip#' gradle/wrapper/gradle-wrapper.properties
sed -i 's/^networkTimeout=.*/networkTimeout=180000/' gradle/wrapper/gradle-wrapper.properties
sed -i 's/^retries=.*/retries=2/' gradle/wrapper/gradle-wrapper.properties
bash porting/revisions/v2.3.2-dev.3/build_integration.sh "$build"
bash porting/revisions/v2.3.2-dev.6/build_candidate.sh "$build"
bash porting/revisions/v2.3.2-dev.8/build_candidate.sh "$build"
candidate="$build/nicoid-re-v2.3.2-dev.8.mpp"
echo "9456572afe84057591c46eed60e39f595194db0787579cce07725ceafcec679e  $candidate" | sha256sum -c -
cp "$candidate" "$out"
