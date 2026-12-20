#!/usr/bin/env bash
set -euo pipefail

# Fetches the pinned Mornye Rust backend crates needed by FilmCraft's Spotify
# downloader bridge into spotify/native/vendor-mornye (gitignored).
# Third-party license: LGPL-3.0-only (see Mornye's LICENSE, COPYING, NOTICE).

MORNYE_REPO="https://github.com/mornyeapp/Mornye.git"
MORNYE_COMMIT="bef7d83b53680dcc881dce2baebb9a789477a63a"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SPOTIFY_DIR="$(dirname "$SCRIPT_DIR")"
DEST="$SPOTIFY_DIR/native/vendor-mornye"
LOCAL_SRC="${1:-${MORNYE_SRC_DIR:-}}"

cleanup_tmp=""
if [[ -z "$LOCAL_SRC" ]]; then
  cleanup_tmp="$(mktemp -d)"
  trap 'rm -rf "$cleanup_tmp"' EXIT
  echo "Cloning Mornye at $MORNYE_COMMIT..."
  git init "$cleanup_tmp/Mornye" >/dev/null
  git -C "$cleanup_tmp/Mornye" remote add origin "$MORNYE_REPO"
  git -C "$cleanup_tmp/Mornye" fetch --depth 1 origin "$MORNYE_COMMIT"
  git -C "$cleanup_tmp/Mornye" checkout --detach FETCH_HEAD >/dev/null
  LOCAL_SRC="$cleanup_tmp/Mornye"
fi

if [[ ! -d "$LOCAL_SRC/rust_backend/crates/extensions" ]]; then
  echo "Error: $LOCAL_SRC does not look like a Mornye checkout." >&2
  exit 1
fi

ACTUAL_COMMIT="$(git -C "$LOCAL_SRC" rev-parse HEAD 2>/dev/null || echo "unknown")"
if [[ "$ACTUAL_COMMIT" != "$MORNYE_COMMIT" ]]; then
  echo "Warning: using Mornye commit $ACTUAL_COMMIT (expected pinned $MORNYE_COMMIT)" >&2
fi

rm -rf "$DEST"
mkdir -p "$DEST/crates" "$DEST/vendor"

for crate in core network providers extensions; do
  cp -R "$LOCAL_SRC/rust_backend/crates/$crate" "$DEST/crates/$crate"
done
for vend in rustix-1.1.6 cap-primitives-4.0.3; do
  cp -R "$LOCAL_SRC/rust_backend/vendor/$vend" "$DEST/vendor/$vend"
done
cp "$LOCAL_SRC/rust_backend/vendor/README.md" "$DEST/vendor/README.md"
cp "$LOCAL_SRC/LICENSE" "$DEST/LICENSE"
cp "$LOCAL_SRC/COPYING" "$DEST/COPYING"
cp "$LOCAL_SRC/NOTICE" "$DEST/NOTICE"
cp "$LOCAL_SRC/rust_backend/NOTICE" "$DEST/RUST_BACKEND_NOTICE"
echo "$ACTUAL_COMMIT" > "$DEST/PINNED_COMMIT"

echo "Staged minimal Mornye crates ($ACTUAL_COMMIT) in $DEST"
