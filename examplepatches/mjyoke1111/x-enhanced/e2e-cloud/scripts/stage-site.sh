#!/usr/bin/env bash
set -euo pipefail

# Stage the GitHub Pages showcase identically to .github/workflows/pages.yml
OUT_DIR="${1:-_site}"

rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR/assets/brand"

cp -R docs/site/. "$OUT_DIR/"
cp -R docs/brand/. "$OUT_DIR/assets/brand/"
cp patches-list.json "$OUT_DIR/patches-list.json"
cp patches-bundle.json "$OUT_DIR/patches-bundle.json"
touch "$OUT_DIR/.nojekyll"

for required in \
  "$OUT_DIR/index.html" \
  "$OUT_DIR/patches-list.json" \
  "$OUT_DIR/patches-bundle.json" \
  "$OUT_DIR/.nojekyll" \
  "$OUT_DIR/assets/brand/banner.png" \
  "$OUT_DIR/assets/brand/logo.svg" \
  "$OUT_DIR/assets/brand/poster.png"
do
  test -f "$required" || { echo "Missing staged asset: $required" >&2; exit 1; }
done

echo "Staged site ready in $OUT_DIR"
