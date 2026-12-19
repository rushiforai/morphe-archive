#!/usr/bin/env bash
# SPDX-FileCopyrightText: 2026 JoanComasFdz
# SPDX-License-Identifier: GPL-3.0-only
# A pull request from a fork, complemented by the owner (CONTRIBUTING.md, "A pull request from a fork"): the "E2E on the
# phone" workflow only plays a branch of this repository, and the e2e workflows only post on a PR whose branch is in it,
# so the commits that complement the PR (a scenario, a fix) go on a branch here first, and this script, run as the owner
# from a Codespace or any clone, takes them to the PR:
#   tools/e2e/fork-pr.sh push <PR number> <branch>
#     fast-forwards the PR's branch, in the fork, to <branch> of this repository. <branch> must start at the PR's head.
#   tools/e2e/fork-pr.sh post <PR number> <run id> [--message <what changed>] [--dry-run]
#     posts the recording of an "E2E on the phone" run (started with `video`) on the PR, as the workflow posts one on a
#     PR of this repository: makes its GIFs and MP4s (record.sh --gifs-only) in a throwaway worktree at the run's commit,
#     uploads them to the `prs-resources` pre-release and comments (the e2e tool's `post`). The run's commit must be the
#     PR's head, or in its history.
# Same file in both BaconReader patches repos. It needs gh signed in as the owner, not with a Codespace's own
# GITHUB_TOKEN, which can't write to the fork's branch or create releases: `env -u GITHUB_TOKEN gh auth login -h
# github.com -p https -w` once (the dev container's zsh says so at each start until it is done). The script ignores
# GITHUB_TOKEN. `post` also needs .NET 10 and ffmpeg (the dev container has both).
# Exit codes: 0 done, 1 a check failed (the PR, the run, the branch, gh's login), 2 a bad argument.
set -euo pipefail

usage() {
  sed -n '8,14p' "$0" | sed 's/^# \{0,1\}//' >&2
  exit 2
}

repo_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$repo_dir"
# owner/repo from origin's URL (github.com/<owner>/<repo>, or a proxy's …/<owner>/<repo>).
slug="$(git remote get-url origin | sed -E 's#\.git$##; s#/+$##' | awk -F'[/:]' '{print $(NF-1) "/" $NF}')"

# gh as the owner: a Codespace's GITHUB_TOKEN would win over the login.
unset GITHUB_TOKEN GH_TOKEN
gh_ready() {
  if ! command -v gh > /dev/null 2>&1; then
    echo "No gh CLI: install it (the dev container has it, .devcontainer/devcontainer.json)." >&2
    exit 1
  fi
  if ! gh auth token -h github.com > /dev/null 2>&1; then
    echo "gh isn't signed in: run  env -u GITHUB_TOKEN gh auth login -h github.com -p https -w  and try again." >&2
    exit 1
  fi
}

# The PR's state, its head's repository, branch and commit, and whether the fork lets the owner push to it.
read_pr() {
  local found
  found="$(gh api "repos/$slug/pulls/$1" --jq '"\(.state) \(.head.repo.full_name // "-") \(.head.ref) \(.head.sha) \(.maintainer_can_modify)"')" ||
    { echo "There is no PR #$1 in $slug." >&2; exit 1; }
  read -r pr_state pr_repo pr_ref pr_sha pr_editable <<< "$found"
  [ "$pr_state" = open ] || { echo "PR #$1 is $pr_state." >&2; exit 1; }
  if [ "$pr_repo" = "$slug" ]; then
    echo "PR #$1's branch is in $slug, not a fork: push to $pr_ref and use push-gifs.sh or the workflow's \`pr\`." >&2
    exit 1
  fi
  [ "$pr_repo" != - ] || { echo "PR #$1's fork was deleted." >&2; exit 1; }
}

push() {
  [ $# -eq 2 ] && [[ $1 =~ ^[0-9]+$ ]] || usage
  local pr="$1" branch="$2"
  gh_ready
  read_pr "$pr"
  [ "$pr_editable" = true ] ||
    { echo "PR #$pr doesn't allow edits by maintainers: ask its author to tick \"Allow edits by maintainers\"." >&2; exit 1; }
  git fetch -q --no-tags origin "refs/heads/$branch" || { echo "$branch isn't on $slug." >&2; exit 1; }
  local tip
  tip="$(git rev-parse FETCH_HEAD)"
  git fetch -q --no-tags "https://github.com/$pr_repo.git" "$pr_sha" ||
    { echo "Couldn't fetch PR #$pr's head ($pr_sha) from $pr_repo." >&2; exit 1; }
  if [ "$tip" = "$pr_sha" ]; then
    echo "PR #$pr is at $branch already (${pr_sha:0:7}): nothing to push."
    return
  fi
  git merge-base --is-ancestor "$pr_sha" "$tip" ||
    { echo "$branch doesn't start at PR #$pr's head (${pr_sha:0:7}): branch it from there, then push again." >&2; exit 1; }
  echo "Pushing to $pr_repo's $pr_ref (PR #$pr):"
  git log --oneline "$pr_sha..$tip"
  # gh's login as the owner, whatever credential helper the clone has (a Codespace's carries its GITHUB_TOKEN).
  git -c credential.helper= -c 'credential.helper=!gh auth git-credential' \
    push "https://github.com/$pr_repo.git" "$tip:refs/heads/$pr_ref"
  echo "PR #$pr is at ${tip:0:7}."
}

post() {
  [ $# -ge 2 ] && [[ $1 =~ ^[0-9]+$ ]] && [[ $2 =~ ^[0-9]+$ ]] || usage
  local pr="$1" run="$2" message="" dry_run=()
  shift 2
  while [ $# -gt 0 ]; do
    case "$1" in
      --message) [ $# -ge 2 ] || usage; message="$2"; shift 2 ;;
      --dry-run) dry_run=(--dry-run); shift ;;
      *) usage ;;
    esac
  done
  gh_ready
  command -v ffmpeg > /dev/null 2>&1 || { echo "No ffmpeg: install it (the dev container has it)." >&2; exit 1; }
  command -v dotnet > /dev/null 2>&1 || { echo "No .NET: install it (the dev container has it)." >&2; exit 1; }
  read_pr "$pr"

  local found run_path run_state run_result run_sha
  found="$(gh api "repos/$slug/actions/runs/$run" --jq '"\(.path) \(.status) \(.conclusion // "-") \(.head_sha)"')" ||
    { echo "There is no run $run in $slug." >&2; exit 1; }
  read -r run_path run_state run_result run_sha <<< "$found"
  [ "$run_path" = .github/workflows/e2e-phone.yml ] ||
    { echo "Run $run is $run_path's, not \"E2E on the phone\"'s." >&2; exit 1; }
  [ "$run_state" = completed ] || { echo "Run $run is $run_state: wait until it ends." >&2; exit 1; }
  case "$run_result" in
    success | failure) ;;
    *) echo "Run $run ended $run_result: it has no recording to post." >&2; exit 1 ;;
  esac
  local relation
  relation="$(gh api "repos/$slug/compare/$run_sha...$pr_sha" --jq .status)"
  [ "$relation" = identical ] || [ "$relation" = ahead ] ||
    { echo "Run $run played ${run_sha:0:7}, which isn't in PR #$pr's history: push it to the PR first (fork-pr.sh push)." >&2; exit 1; }

  # The run's commit, in a worktree of its own: its scenarios are the ones the recording shows, and this checkout stays
  # as it is.
  git fetch -q --no-tags origin "$run_sha" 2> /dev/null ||
    git fetch -q --no-tags "https://github.com/$pr_repo.git" "$run_sha" ||
    { echo "Couldn't fetch ${run_sha:0:7}." >&2; exit 1; }
  # Global: the trap runs once this function has returned.
  work="$(mktemp -d)"
  trap 'git -C "$repo_dir" worktree remove --force "$work" > /dev/null 2>&1 || rm -rf "$work"' EXIT
  git worktree add -q --detach "$work" "$run_sha"

  echo "Downloading run $run's recording"
  gh run download "$run" -R "$slug" -n e2e-results -D "$work"
  [ -d "$work/out/.raw" ] ||
    { echo "Run $run has no recording: start it with \`video\`." >&2; exit 1; }
  if [ -n "$message" ]; then printf '%s\n' "$message" > "$work/out/what-changed.md"; fi

  echo "Making the GIFs and MP4s"
  # A failed scenario still gets its GIF; record.sh says so and exits non-zero, as in the workflow's post job.
  (cd "$work" && tools/e2e/record.sh --gifs-only) || true
  [ -f "$work/out/scenarios.json" ] || { echo "No GIFs were made: see above." >&2; exit 1; }

  (cd "$work" && dotnet run --project tools/e2e/BaconReader.E2ETools -c Release -v q -- \
    post --pr "$pr" --commit "$run_sha" --out out --repo "$slug" "${dry_run[@]}")
}

[ $# -ge 1 ] || usage
command="$1"
shift
case "$command" in
  push) push "$@" ;;
  post) post "$@" ;;
  *) usage ;;
esac
