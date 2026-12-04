#!/usr/bin/env bash
set -euo pipefail
w=$(realpath "$1")
repo=$(pwd)
r="$repo/porting/revisions/v2.3.0-release"
rev="$repo/porting/revisions/v2.3.2-dev.7"
audit="$w/dev7-audit"
mkdir -p "$audit"
base="$w/nicoid-re-v2.3.2-dev.6.mpp"
echo "e0f7101164ff4c8fa26ec8c67a8b633c5364abc55b488880cbb195cee0b92188  $base" | sha256sum -c -
python3 "$rev/test_optimize_locals.py"
python3 "$rev/optimize_locals.py" "$base" "$w/smali" "$w/cast-locals.zip" "$audit/optimization.json"
if ! python3 -c 'import json,sys; sys.exit(0 if json.load(open(sys.argv[1]))["improved"] else 1)' "$audit/optimization.json"; then
  echo "No proven Cast SDK saving; keep exact device-reviewed dev.6. No new MPP."
  exit 0
fi
# Stage with the original audited R8 input, then replace just the independently
# verified SDK archive. The unchanged dev.6 host compilation is reused.
python3 "$r/tools/stage.py" "$w/smali" "$w/dev7-resources" 2.3.2-dev.7 "$w/cast-r8.zip" "$w/r8-integration-audit/integration.json"
echo "8bd21cfbcea1a38d2117e0306d818e9e92071d64ce805352c1e7c5240c2d35f5  $w/dev7-resources/nicoid/cast-sdk.zip" | sha256sum -c -
cp "$w/cast-locals.zip" "$w/dev7-resources/nicoid/cast-sdk.zip"
candidate="$w/nicoid-re-v2.3.2-dev.7.mpp"
python3 "$r/pack.py" "$w/dev7-resources" "$w/compiled-dev6" "$candidate" 2.3.2-dev.7
python3 "$repo/.github/scripts/verify_android_mpp.py" "$candidate" 2.3.2-dev.7
python3 "$rev/verify_candidate.py" "$base" "$candidate" "$w/smali" "$audit/optimization.json" "$audit/verification.json"
if ! python3 -c 'import json,sys; sys.exit(0 if json.load(open(sys.argv[1]))["deliverable"] else 1)' "$audit/verification.json"; then
  echo "No proven MPP saving; keep dev.6. No new MPP."
  exit 0
fi
mkdir "$w/dev7-delivery"
cp "$candidate" "$w/dev7-delivery/"
(cd "$w/dev7-delivery" && sha256sum *.mpp) > "$audit/SHA256SUMS"
(cd "$w/dev7-delivery" && sha256sum -c "$audit/SHA256SUMS")
test "$(find "$w/dev7-delivery" -maxdepth 1 -type f | wc -l)" -eq 1
echo "candidate=true" >> "$GITHUB_OUTPUT"
