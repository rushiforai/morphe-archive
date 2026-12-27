#!/usr/bin/env bash
# Filter the public sandbox and back up the dedicated project checkout.
# Default: existing Git auth. Connector-only agents: see harness/README.md.
set -euo pipefail
here=$(cd -- "$(dirname -- "$0")" && pwd -P)
default_root=/home/z/my-project
if [[ "$here" == */.harness/vogelkop/harness/bin ]]; then
  default_root="${here%/.harness/vogelkop/harness/bin}"
fi
SANDBOX="${VOGELKOP_SANDBOX:-$default_root}"
[[ -d "$SANDBOX" ]] || { echo "Sandbox missing. Set VOGELKOP_SANDBOX." >&2; exit 1; }
source "$(dirname -- "$0")/git-auth.sh"
export PYTHONDONTWRITEBYTECODE=1
SANDBOX="$VOGELKOP_SANDBOX"
CLONE="$SANDBOX/.harness/vogelkop"
MIRROR="$CLONE/harness/backup/sandbox"
RUNLOG="$SANDBOX/.harness/backup.log"
transport=${VOGELKOP_TRANSPORT:-git}
cd "$CLONE"
[[ -d .git && $(git rev-parse --show-toplevel) == "$CLONE" ]] || exit 1
exec 9>"$SANDBOX/.harness/backup.lock"
flock -n 9 || { echo "Backup already running" >&2; exit 1; }
log() { printf '[%s] %s\n' "$(date -u +%FT%TZ)" "$*" | tee -a "$RUNLOG"; }
branch=$(git symbolic-ref --short HEAD) || { log "Detached HEAD. Select the backup branch."; exit 1; }
base=$(git rev-parse HEAD)
if [[ ${1:-} == --verify-connector ]]; then
  # Read an independently fetched GitHub branch commit, not the create response.
  python3 "$harness_bin/connector.py" verify
  exit
fi
case "$transport" in
  git)
    upstream=$(git rev-parse --verify "refs/remotes/origin/$branch") || {
      log "Fetch origin/$branch before backing up."; exit 1;
    }
    ;;
  connector) upstream=$base ;;
  *) log "Unknown VOGELKOP_TRANSPORT"; exit 1 ;;
esac
guard() { python3 "$harness_bin/snapshot.py" guard "$SANDBOX" "$upstream"; }

[[ $# == 0 ]] || { log "Unknown argument"; exit 1; }
if [[ -d .git/rebase-merge || -d .git/rebase-apply || -e .git/MERGE_HEAD || -n $(git ls-files -u) ]]; then
  log "Resolve pending Git operations before backup."; exit 1
fi
if [[ "$transport" == connector ]] && git rev-parse --verify '@{u}' >/dev/null 2>&1 &&
   [[ "$(git rev-parse '@{u}')" != "$base" ]]; then
  log "Use a checkout matching the connector branch tip."; exit 1
fi
if [[ ${VOGELKOP_DRY_RUN:-0} == 1 ]]; then
  # Keep the user's staging area intact during the preview.
  export GIT_INDEX_FILE="$SANDBOX/.harness/preview.index"
  trap 'rm -f -- "$GIT_INDEX_FILE"' EXIT
  git read-tree HEAD
fi
python3 "$harness_bin/snapshot.py" mirror "$SANDBOX" "$MIRROR"
git add -A
guard
if ! git diff --cached --quiet; then
  stamp=$(date -u +%FT%TZ)
  changed=$(git diff --cached --name-status | sed -n '1,60p')
  count=$(git ls-files -z harness/backup/sandbox | tr -cd '\0' | wc -c)
  cat > harness/state/LATEST.md <<END
# Last backup manifest

- Backup (UTC) $stamp
- Base commit \`$base\`
- Public mirror at \`harness/backup/sandbox\` with $count tracked files
- Transport \`$transport\`

## Changed paths (first 60)

\`\`\`
$changed
\`\`\`
END
  git add -- harness/state/LATEST.md
elif [[ $(git rev-list --count "$upstream..HEAD") == 0 ]]; then
  log "Clean. Nothing to back up."
  exit 0
fi
if [[ ${VOGELKOP_DRY_RUN:-0} == 1 ]]; then
  git diff --cached --stat
  log "Preview only. No commit or push."
  exit 0
fi

if [[ $transport == connector ]]; then
  guard
  python3 "$harness_bin/connector.py" prepare
  exit 4  # Prepared only. Requires authenticated publication and readback.
fi

export GIT_COMMITTER_NAME="${VOGELKOP_GIT_NAME:-${GIT_COMMITTER_NAME:-$(git config user.name || echo maniesh-NR)}}"
export GIT_COMMITTER_EMAIL="${VOGELKOP_GIT_EMAIL:-${GIT_COMMITTER_EMAIL:-$(git config user.email || echo maniesh-NR@users.noreply.github.com)}}"
if ! git diff --cached --quiet; then
  export GIT_AUTHOR_NAME="${GIT_AUTHOR_NAME:-$GIT_COMMITTER_NAME}"
  export GIT_AUTHOR_EMAIL="${GIT_AUTHOR_EMAIL:-$GIT_COMMITTER_EMAIL}"
  git commit -qm "chore(backup): sandbox snapshot $stamp"
fi
ref="refs/heads/$branch"
push_once() { hgit push origin "HEAD:$ref" >/dev/null 2>&1; }
guard
if ! push_once; then
  # Retry only after a successful fetch and non-conflicting rebase. Never force.
  hgit fetch origin "$ref" >/dev/null 2>&1 || {
    log "Fetch failed. Check existing Git credentials or use the connector from a fresh checkout."; exit 1;
  }
  upstream=$(git rev-parse FETCH_HEAD)
  if git merge-base --is-ancestor "$upstream" HEAD; then
    log "Push failed. Check origin write access and branch rules. Local snapshot retained."; exit 1
  fi
  git rebase "$upstream" || { log "Resolve rebase before retrying."; exit 1; }
  guard
  push_once || { log "Push failed after rebase. Local snapshot retained."; exit 1; }
fi
remote=$(hgit ls-remote --exit-code origin "$ref" 2>/dev/null | cut -f1)
[[ "$remote" == "$(git rev-parse HEAD)" ]] || { log "Remote tip does not match."; exit 1; }
log "Verified origin/$branch at $remote"
