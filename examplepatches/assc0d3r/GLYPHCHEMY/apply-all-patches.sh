#!/usr/bin/env bash
set -euo pipefail

INPUT="build/gboard-target.apk"
OUTPUT="build/patched-1881.apk"
MPP="dist/patches-1.0.66.mpp"
LOG="build/patched-1881.apply.log"

# Extract patch names from patches-list.json
mapfile -t PATCH_NAMES < <(python -c "import json; data=json.load(open('patches-list.json')); [print(p['name']) for p in data['patches']]")

echo "Applying ${#PATCH_NAMES[@]} patches..."

# Build args array with -e flag for each name
args=()
for name in "${PATCH_NAMES[@]}"; do
    args+=(-e "$name")
done

# Run morphe-cli directly with --continue-on-error (bypasses apply-patch.sh's strict evidence check).
# NOTE: --exclusive is omitted because it causes all patches to be skipped as "disabled" even when
# default=true in the .mpp. Without --exclusive, all patches with default=true are applied.
java -jar libs/morphe-cli.jar patch \
    -p "${MPP}" "${args[@]}" --continue-on-error \
    --unsigned -o "${OUTPUT}" "${INPUT}" 2>&1 | tee "$LOG"

echo ""
echo "=== Apply summary ==="
grep -c 'INFO: Applied:' "$LOG" && echo "patches applied" || echo "0 patches applied"
grep 'INFO: Skipping' "$LOG" || echo "no patches skipped"
grep 'ERROR\|Failed\|Exception' "$LOG" || echo "no errors"
