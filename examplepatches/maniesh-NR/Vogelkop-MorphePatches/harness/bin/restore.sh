#!/usr/bin/env bash
# Overlay the checked-out public mirror. Keep existing local files by default.
set -euo pipefail
SANDBOX="${VOGELKOP_SANDBOX:-/home/z/my-project}"
source "$(dirname -- "$0")/git-auth.sh"
CLONE="$VOGELKOP_SANDBOX/.harness/vogelkop"
cd "$CLONE"
[[ -d .git ]] || exit 1
if [[ ${VOGELKOP_TRANSPORT:-git} != connector ]]; then
  hgit pull --ff-only origin "$(git symbolic-ref --short HEAD)" >/dev/null 2>&1 ||
    echo "Warning: pull failed, restoring the local checkout only." >&2
fi
mirror="$CLONE/harness/backup/sandbox"
if [[ ${VOGELKOP_RESTORE_DELETE:-0} == 1 ]]; then
  # Protect the checkout and vault even during an explicit delete restore.
  rsync -a --delete --exclude=/.harness --exclude=/.vault --exclude=/.git \
    --exclude=/upload --exclude=/private --exclude=/skills "$mirror/" "$VOGELKOP_SANDBOX/"
else
  python3 "$harness_bin/snapshot.py" restore "$mirror" "$VOGELKOP_SANDBOX"
fi
