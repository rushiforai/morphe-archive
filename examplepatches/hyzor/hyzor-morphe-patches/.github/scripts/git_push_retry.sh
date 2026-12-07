#!/usr/bin/env bash
# Push HEAD to a branch, surviving the git-service failures GitHub returns now and then.
#
# Two shapes are handled that a single `git push` does not survive:
#
#  - a transient 5xx ("remote: Internal Server Error", "[remote rejected] ... (failed)"),
#    which a retry after a rebase usually clears;
#  - a 5xx that updates the ref *and* reports the push as failed. The ref is what matters,
#    so after every failed push the remote is asked whether it already has our commit.
#
# Usage: git_push_retry.sh <branch> [attempts=5] [delay-seconds=10]
set -uo pipefail

branch="${1:?usage: git_push_retry.sh <branch> [attempts] [delay-seconds]}"
attempts="${2:-5}"
delay="${3:-10}"

for attempt in $(seq 1 "$attempts"); do
  if git push origin "HEAD:${branch}"; then
    echo "pushed to ${branch} on attempt ${attempt}"
    exit 0
  fi
  # A rejected report can still have updated the ref; ask the remote instead of guessing.
  if git fetch --quiet origin "${branch}" 2>/dev/null &&
    git merge-base --is-ancestor HEAD FETCH_HEAD; then
    echo "push to ${branch} reported an error but the ref landed; continuing"
    exit 0
  fi
  if [ "$attempt" -lt "$attempts" ]; then
    echo "push to ${branch} failed (attempt ${attempt} of ${attempts}); retrying in ${delay}s" >&2
    sleep "$delay"
    git pull --rebase --autostash --quiet origin "${branch}" >/dev/null 2>&1 || true
  fi
done

echo "push to ${branch} failed after ${attempts} attempts" >&2
exit 1
