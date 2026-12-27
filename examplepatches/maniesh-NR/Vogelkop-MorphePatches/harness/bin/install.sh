#!/usr/bin/env bash
# Bootstrap only. A recycled sandbox must be restored before the first backup.
set -euo pipefail
SANDBOX="${VOGELKOP_SANDBOX:-/home/z/my-project}"
mkdir -p "$SANDBOX/.harness"
source "$(dirname -- "$0")/git-auth.sh"
CLONE="$VOGELKOP_SANDBOX/.harness/vogelkop"
URL="${VOGELKOP_REPO:-https://github.com/maniesh-NR/Vogelkop-MorphePatches.git}"
if [[ ! -e $CLONE/.git ]]; then
  hgit clone -- "$URL" "$CLONE"
fi
git -C "$CLONE" rev-parse --verify HEAD >/dev/null
echo "Checkout ready. Review the sandbox, restore missing files with harness/bin/restore.sh, then run harness/bin/backup.sh."
