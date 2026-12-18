#!/usr/bin/env bash
set -euo pipefail

# Stage the GitHub Pages showcase identically to .github/workflows/pages.yml
OUT_DIR="${1:-_site}"

rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR/assets"

cp -R docs/site/. "$OUT_DIR/"
cp -R docs/assets/. "$OUT_DIR/assets/"
cp patches-bundle.json "$OUT_DIR/patches-bundle.json"
touch "$OUT_DIR/.nojekyll"

for required in \
  "$OUT_DIR/index.html" \
  "$OUT_DIR/patches-bundle.json" \
  "$OUT_DIR/.nojekyll" \
  "$OUT_DIR/assets/brand/logo.svg" \
  "$OUT_DIR/assets/brand/poster.png" \
  "$OUT_DIR/assets/screenshots/emu-02-settings-top.png" \
  "$OUT_DIR/assets/screenshots/emu-03-schedule-dialog.png" \
  "$OUT_DIR/assets/screenshots/emu-04-settings-active.png" \
  "$OUT_DIR/assets/screenshots/emu-05-pipeline-ledger.png" \
  "$OUT_DIR/assets/screenshots/emu-06-comfort.png" \
  "$OUT_DIR/assets/screenshots/emu-07-flag-snapshots.png"
do
  test -f "$required" || { echo "Missing staged asset: $required" >&2; exit 1; }
done

echo "Staged site ready in $OUT_DIR"
