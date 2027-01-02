#!/usr/bin/env bash
# Puts the fork's mobile JavaScript on top of the exact T3 Code source an official Android
# release was built from. The result is what build-js-bundle.sh turns into the patch's bundle.
#
# The fork's own changes are the difference between the fork and the newest upstream commit it
# has merged. Only JavaScript that ends up in the mobile bundle is taken: apps/mobile and the
# shared packages. Native code, build config and tests are left as upstream has them, because a
# patch cannot change the store app's native side.
#
#   scripts/prepare-source.sh <checkout> <upstream commit of the store release> [fork ref]
# <checkout> is a clone (or worktree) of T3 Code that this script may reset freely.
# Prints the fork commit it used on its last line.
#
# When it stops on conflicts: fix the files in <checkout>, run `git rerere` there to record
# the fix into rerere/, and commit rerere/ to this repo.
set -euo pipefail

src="$(cd "${1:?usage: prepare-source.sh <checkout> <upstream commit> [fork ref]}" && pwd)"
store_commit="${2:?usage: prepare-source.sh <checkout> <upstream commit> [fork ref]}"
fork_ref="${3:-${MPU_FORK_REF:-main}}"
fork_url="${MPU_FORK_URL:-https://gitlab.com/DomCogan/T3-t3code.git}"
upstream_url="https://github.com/pingdotgg/t3code.git"
node_dir="${MPU_NODE_DIR:-$HOME/.local/node/node-v26.12.1-linux-x64/bin}"
[ -d "$node_dir" ] && export PATH="$node_dir:$PATH"

cd "$src"
# MPU_FORK_COMMIT is a full sha already in $fork_url (a local checkout or the remote).
# The nightly job passes the commit Mac and Linux just built, which may be a merge
# that is not the remote branch tip yet.
if [ -n "${MPU_FORK_COMMIT:-}" ]; then
  git fetch -q "$fork_url" "+${MPU_FORK_COMMIT}:refs/mpu/fork"
else
  git fetch -q "$fork_url" "+refs/heads/${fork_ref}:refs/mpu/fork"
fi
git fetch -q "$upstream_url" "+refs/heads/main:refs/mpu/upstream"
fork="$(git rev-parse refs/mpu/fork)"
base="$(git merge-base refs/mpu/fork refs/mpu/upstream)"
git cat-file -e "$store_commit^{commit}" \
  || { echo "Upstream commit $store_commit is not in T3 Code's history." >&2; exit 1; }

git checkout -q --force --detach "$store_commit"
git clean -qfd -e node_modules -e .env

# The fork's JavaScript changes, applied with a three-way merge so that small upstream
# differences between the store commit and the fork's base do not matter.
here="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# Conflicts someone already resolved by hand are kept in the patch repo's rerere/ folder
# (git rerere), so the same conflict on the next build is resolved the same way.
rr_cache="$(git rev-parse --git-common-dir)/rr-cache"
mkdir -p "$here/../rerere"
if [ ! -L "$rr_cache" ]; then
  rm -rf "$rr_cache"
  ln -s "$here/../rerere" "$rr_cache"
fi
# Only for the replay below: git apply runs rerere itself when it is on (it is, by default,
# once rr-cache exists) and then fails on its own index lock.
git config rerere.enabled false
if ! git diff --binary "$base" "$fork" -- \
    apps/mobile/src apps/mobile/index.ts packages \
    ':(exclude)*.test.ts' ':(exclude)*.test.tsx' \
  | git apply --3way --whitespace=nowarn; then
  if [ -z "$(git diff --name-only --diff-filter=U)" ]; then
    echo "The fork's mobile changes could not be applied to $store_commit." >&2
    exit 1
  fi
  git -c rerere.enabled=true -c rerere.autoUpdate=true rerere
  # The store app is older than the fork. A conflict is usually a call to something upstream
  # added after this release. Keep the store's call when that function is not in the app.
  [ -z "$(git diff --name-only --diff-filter=U)" ] || "$here/resolve-store-conflicts.py" || {
    echo "The fork's mobile changes do not apply to $store_commit. Conflicts:" >&2
    git diff --name-only --diff-filter=U >&2
    exit 1
  }
fi

# The patched source must still typecheck against this release's code.
[ -f .env ] || cp .env.example .env
pnpm install --frozen-lockfile >/dev/null
# Tests are not in the bundle, and the fork's test changes are not replayed, so their errors don't count.
errors="$(cd apps/mobile && pnpm run typecheck 2>&1 | grep "error TS" | grep -v '\.test\.tsx\?(' || true)"
if [ -n "$errors" ]; then
  echo "The fork's mobile code does not typecheck on $store_commit:" >&2
  echo "$errors" >&2
  exit 1
fi

echo "$fork"
