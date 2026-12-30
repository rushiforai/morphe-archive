#!/usr/bin/env bash
# Waits for the editor checks (editor-checks.yml) of the commit a release is made from, and fails when they failed.
#
#   wait_for_editor_checks.sh [<commit>]     (needs GH_TOKEN, GITHUB_REPOSITORY, GITHUB_REF_NAME and the full history)
#   wait_for_editor_checks.sh --self-test
#
# The newest finished run that covers the commit decides: a run of a commit with the same files in PATHS, on any branch
# (a merge into main has the files its branch was checked with, so main's own run need not be waited for when they
# passed). A failure is final once no newer run is under way (it may be running again). A cancelled run says nothing (a
# newer push cancels the older run). When no run covers the commit, the checks are started once; a release is often
# started in the same second as the push, so a run not listed yet is waited for first.
set -uo pipefail

# the push paths of editor-checks.yml
PATHS=(editor extensions CHANGELOG.md patches-bundle.json .github/workflows/editor-checks.yml .github/scripts/wait_for_editor_checks.sh)
POLL=${POLL:-30} MINUTES=${MINUTES:-60}

runs() { # newest first: id, commit, status, conclusion
  gh api "repos/$GITHUB_REPOSITORY/actions/workflows/editor-checks.yml/runs?per_page=100" \
    --jq '.workflow_runs[] | [.id, .head_sha, .status, .conclusion // "-"] | join(" ")'
}
start() { gh workflow run editor-checks.yml --ref "$GITHUB_REF_NAME"; }
covers() { git cat-file -e "$1^{commit}" 2>/dev/null && git diff --quiet "$1" "$SHA" -- "${PATHS[@]}"; }
stop() { echo "::error::$1"; exit 1; }

wait_for_checks() {
  SHA=$(git rev-parse --verify "$1^{commit}") || stop "No commit $1."
  local end=$((SECONDS + MINUTES * 60)) missing=0 started="" list id sha status conclusion found
  while :; do
    if list=$(runs); then
      found=""
      while read -r id sha status conclusion; do
        [ -n "$id" ] && covers "$sha" || continue
        [ "$status" = completed ] || { found=${found:-$id}; continue; }
        case $conclusion in
          success) echo "Editor checks passed: run $id at ${sha:0:8}."; return 0 ;;
          cancelled | skipped | neutral | stale) ;;
          *) [ -z "$found" ] || break
            stop "Editor checks failed ($conclusion), nothing is released: https://github.com/$GITHUB_REPOSITORY/actions/runs/$id (once they pass there, run this release again)" ;;
        esac
      done <<< "$list"
      if [ -n "$found" ]; then missing=0; echo "Editor checks are running: run $found."
      else missing=$((missing + 1)); echo "No run of the editor checks covers ${SHA:0:8} yet."; fi
      if [ $missing -ge 3 ]; then
        [ -z "$started" ] || stop "The editor checks started for ${SHA:0:8} were cancelled or never ran, nothing is released."
        git fetch --quiet origin "$GITHUB_REF_NAME" && covers FETCH_HEAD || stop "$GITHUB_REF_NAME moved on from ${SHA:0:8}: start the release again."
        start || stop "The editor checks could not be started, nothing is released."
        started=yes missing=0; echo "Started them on $GITHUB_REF_NAME."
      fi
    fi
    [ $SECONDS -lt $end ] || stop "The editor checks were not done after $MINUTES minutes, nothing is released."
    sleep "$POLL"
  done
}

self_test() {
  local bad=0; tmp=$(mktemp -d); trap 'cd /; rm -rf "$tmp"' EXIT; cd "$tmp" || exit 1
  GITHUB_REPOSITORY=o/r GITHUB_REF_NAME=main POLL=0 MINUTES=1
  git init -q -b main . && git config user.name t && git config user.email t@t && git config core.autocrlf false && git remote add origin .
  put() { mkdir -p "$(dirname "$1")"; echo "$2" > "$1"; git add -A; git commit -q -m "$1"; git rev-parse HEAD; }
  local old new docs; old=$(put editor/a 1); new=$(put editor/a 2); docs=$(put README.md 1)
  # runs() answers with the next line of `answers` at each call ("/" between runs), and with the last one from then on
  runs() { local n; n=$(($(cat n) + 1)); echo $n > n; [ $n -le "$(wc -l < answers)" ] || n=$(wc -l < answers); local l; l=$(sed -n "${n}p" answers); [ "$l" != down ] && tr / '\n' <<< "$l"; }
  start() { echo x >> starts; }
  # expect <name> <0|1> <words of the answer> <times started> <commit> <answer>...
  expect() {
    local name=$1 want=$2 words=$3 starts=$4 commit=$5 out got; shift 5
    printf '%s\n' "$@" > answers; echo 0 > n; : > starts
    out=$(wait_for_checks "$commit" 2>&1); got=$?
    if [ $got != "$want" ] || [[ $out != *"$words"* ]] || [ "$(wc -l < starts)" -ne "$starts" ]; then bad=1; echo "FAIL $name: exit $got, started $(wc -l < starts) times: $out"; fi
  }
  expect "passed" 0 "run 1" 0 "$new" "1 $new completed success"
  expect "failed" 1 "failed (failure)" 0 "$new" "1 $new completed failure"
  expect "timed out" 1 "failed (timed_out)" 0 "$new" "1 $new completed timed_out"
  expect "still running, then passed" 0 "run 1" 0 "$new" "1 $new queued -" "1 $new in_progress -" "1 $new completed success"
  expect "still running, then failed" 1 "failed" 0 "$new" "1 $new in_progress -" "1 $new completed failure"
  expect "not listed yet" 0 "run 2" 0 "$new" "1 $old completed success" "2 $new queued -/1 $old completed success" "2 $new completed success"
  expect "a commit that started none: the run of the same editor files" 0 "run 1" 0 "$docs" "1 $new completed success"
  expect "a commit that started none, and they failed" 1 "failed" 0 "$docs" "1 $new completed failure"
  expect "another commit's pass does not count" 0 "run 2" 1 "$docs" "1 $old completed success" "" "" "2 $docs in_progress -" "2 $docs completed success"
  expect "the newest run decides" 1 "runs/2" 0 "$new" "2 $new completed failure/1 $new completed success"
  expect "passed on its branch, so main's own run is not waited for" 0 "run 1" 0 "$new" "2 $new in_progress -/1 $new completed success"
  expect "failed before, so the run under way is waited for" 0 "run 2" 0 "$new" "2 $new in_progress -/1 $new completed failure" "2 $new completed success/1 $new completed failure"
  expect "a cancelled run is passed over" 0 "run 1" 0 "$new" "2 $new completed cancelled/1 $new completed success"
  expect "cancelled, so started again" 0 "run 2" 1 "$new" "1 $new completed cancelled" "" "" "2 $new completed success"
  expect "the started one was cancelled too" 1 "cancelled or never ran" 1 "$new" "1 $new completed cancelled"
  expect "GitHub does not answer for a while" 0 "run 1" 0 "$new" down down down down "1 $new completed success"
  expect "the branch moved on" 1 "moved on" 0 "$old" "1 $new completed success"
  MINUTES=0; expect "too long" 1 "not done after" 0 "$new" "1 $new in_progress -"
  [ $bad = 0 ] && echo "wait_for_editor_checks: self-test passed"; return $bad
}

if [ "${1:-}" = --self-test ]; then self_test; else wait_for_checks "${1:-$GITHUB_SHA}"; fi
