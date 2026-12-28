#!/usr/bin/env bash
# No Gradle artifact is substituted for the canonical reviewed build.
set -euo pipefail
# The fixed candidate uses the JDK 21 ASM implementation for RewireCast.
# Keep the caller's Gradle/CodeQL JDK separate from this reproducible build.
export JAVA_HOME="${JAVA_HOME_21_X64:?Java 21 toolchain required for the canonical candidate}"
test -x "$JAVA_HOME/bin/java"
export PATH="$JAVA_HOME/bin:$PATH"
v=${1:-2.6.5-dev.1}
if [[ ! "$v" =~ ^2\.6\.5-dev\.([1-9][0-9]{0,2})$ ]]; then
  echo "Unsupported canonical candidate: $v" >&2; exit 1
fi
count="${BASH_REMATCH[1]}"
# Validate the complete contiguous chain before fetching or compiling anything.
for ((i=1;i<=count;i++)); do
  stage="2.6.5-dev.$i"
  test -f "porting/revisions/v$stage/reproduce.py"
done
cache="${RUNNER_TEMP:?}/patcher-candidate-inputs"
output="patches/build/libs/patches-$v.mpp"
base="$cache/patches-2.6.4.mpp"
mkdir -p "$cache" "$(dirname "$output")"
# Optional local warm path. Hosted CI reconstructs and validates from the published baseline. No private bundle is downloaded, published or persisted between jobs.
start=1
parent="$base"
if [[ "${GITHUB_ACTIONS:-}" != true && -n "${NICOID_VERIFIED_PARENT_DIR:-}" ]] && ((count>1)); then
  pv="2.6.5-dev.$((count-1))"
  local_parent="$NICOID_VERIFIED_PARENT_DIR/patches-$pv.mpp"
  if [[ -f "$local_parent" ]]; then
    parent="$cache/verified-$pv.mpp"
    python3 -B porting/patcher-compat/ci/import_parent.py "$local_parent" "$parent" "$pv"
    start=$count
  fi
fi
if ((start==1)); then
  curl --disable --fail --silent --show-error --location --proto '=https' --proto-redir '=https' \
    --retry 2 --connect-timeout 10 --max-time 120 --max-filesize 48000000 -o "$base" \
    'https://github.com/chikuwadon/nicoid-re-patches/releases/download/v2.6.4/patches-2.6.4.mpp'
  printf '%s  %s\n' d4d7e799cda55788c8fd52a1340c7db7e59939d7911f6ef9951ef3eec555e1c9 "$base" | sha256sum -c -
fi
# Reuse one checksum-verified parent per remaining stage.
for ((i=start;i<=count;i++)); do
  stage="2.6.5-dev.$i"
  # dev.10/11 have disjoint owners. Compile together only when used as an
  # intermediate AND their archived source is unmodified. Historical targets or
  # explicit sequential controls keep the original exact recipes.
  if ((i==10 && count>=12)) && [[ "${NICOID_SEQUENTIAL_HISTORY:-0}" != 1 ]] &&
     python3 -B porting/patcher-compat/ci/compact_dev10_11.py --eligible; then
    intermediate="$cache/verified-2.6.5-dev.11.mpp"
    python3 -B porting/patcher-compat/ci/compact_dev10_11.py "$parent" "$cache" "$intermediate"
    parent="$intermediate"
    i=11
    continue
  fi
  if [[ "$stage" == "$v" ]]; then
    python3 -B "porting/revisions/v$stage/reproduce.py" --base "$parent" --cache "$cache" --output "$output"
    break
  fi
  intermediate="$cache/verified-$stage.mpp"
  python3 -B "porting/revisions/v$stage/reproduce.py" --base "$parent" --cache "$cache" --output "$intermediate"
  parent="$intermediate"
done
python3 -B .github/scripts/verify_android_mpp.py "$output" "$v"
python3 -B porting/tests/test_mpp_archive_checks.py "$output" "$v"
python3 -B porting/patcher-compat/ci/test_canary.py
python3 -B porting/patcher-compat/ci/test_maven_runtime.py
python3 -B porting/patcher-compat/ci/test_current_eligible.py

if [[ "$v" == 2.6.5-dev.12 ]]; then
  rev="porting/revisions/v$v"
  python3 -B "$rev/verify_aggregate.py" --base "$parent" --candidate "$output" --cache "$cache"
  python3 -B "$rev/tests/test_indicator_host.py" --source "$rev/java/e/e/a/PlayingRows265.java" --cache "$cache/deps"
  python3 -B "$rev/tests/test_bridge.py" "$cache/deps/ecj.jar"
  python3 -B "$rev/tests/test_queue_rows.py" "$cache/deps/ecj.jar" "$rev/java/e/e/a/QueueDialog265.java" "$rev/java/e/e/a/SessionOrder265.java"
  classes=$(mktemp -d "$RUNNER_TEMP/nicoid-queue-tests.XXXXXX")
  java -jar "$cache/deps/ecj.jar" -8 -nowarn -proc:none -d "$classes" "$rev/java/e/e/a/SessionOrder265.java" "$rev/java/e/e/a/DestinationIndex265.java" "$rev/tests/SessionOrder265Test.java" "$rev/qa/IndependentSession265.java" "$rev/tests/DestinationIndex265Test.java"
  for suite in SessionOrder265Test IndependentSession265 DestinationIndex265Test; do java -Xverify:all -cp "$classes" "e.e.a.$suite"; done
fi
if [[ "$v" == 2.6.5-dev.13 ]]; then
  rev="porting/revisions/v$v"
  python3 -B "$rev/verify_aggregate.py" --base "$parent" --candidate "$output" --cache "$cache"
  bash "$rev/test_current.sh" "$cache"
fi
if [[ "$v" == 2.6.5-dev.14 ]]; then
  rev="porting/revisions/v$v"
  python3 -B "$rev/verify_aggregate.py" --base "$parent" --candidate "$output" --cache "$cache"
  bash "$rev/test_current.sh" "$cache"
fi
if [[ "$v" == 2.6.5-dev.15 ]]; then
  rev="porting/revisions/v$v"
  python3 -B "$rev/verify_aggregate.py" --base "$parent" --candidate "$output" --cache "$cache"
  bash "$rev/test_current.sh" "$cache"
fi
if [[ "$v" == 2.6.5-dev.16 ]]; then
  rev="porting/revisions/v$v"
  python3 -B "$rev/verify_aggregate.py" --base "$parent" --candidate "$output" --cache "$cache"
  bash "$rev/test_current.sh" "$cache"
fi
if [[ "$v" == 2.6.5-dev.17 ]]; then
  rev="porting/revisions/v$v"
  python3 -B "$rev/verify_aggregate.py" --base "$parent" --candidate "$output" --cache "$cache"
  bash "$rev/test_current.sh" "$cache"
fi
if [[ "$v" == 2.6.5-dev.18 ]]; then
  rev="porting/revisions/v$v"
  python3 -B "$rev/verify_aggregate.py" --base "$parent" --candidate "$output" --cache "$cache"
  # The dev.18 reconstruction already runs its focused source/owner suites.
fi
if [[ "$v" == 2.6.5-dev.19 ]]; then
  rev="porting/revisions/v$v"
  python3 -B "$rev/verify_aggregate.py" --base "$parent" --candidate "$output" --cache "$cache"
  # The dev.19 reconstruction already runs its focused source/owner suites.
fi
