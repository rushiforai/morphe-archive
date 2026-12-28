#!/usr/bin/env bash
# Fails the build when settings-previews/index.txt names an asset that is not in the tree.
#
# GboardPatchesPreviewAssetsPatch reads index.txt and copies each listed file into the target
# APK as assets/settings-previews/<line>. A line without a file is only noticed at apply time,
# after the bundle is packaged, where the patch stops with
# "Preview asset resource \"settings-previews/...\" not found". Catch the mismatch here instead,
# and name every missing file at once.
#
# Blank lines and lines starting with '#' are skipped, the same way the Kotlin loader skips them.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PREVIEW_ROOT_REL="src/main/resources/settings-previews"
PREVIEW_ROOT="${ROOT}/${PREVIEW_ROOT_REL}"
INDEX_FILE="${PREVIEW_ROOT}/index.txt"

if [ ! -f "${INDEX_FILE}" ]; then
    echo "error: preview asset index not found: ${PREVIEW_ROOT_REL}/index.txt" >&2
    exit 1
fi

missing=()
count=0
while IFS= read -r line || [ -n "${line}" ]; do
    # Strip a CR (the index is checked in with CRLF) and surrounding whitespace.
    entry="${line%$'\r'}"
    entry="${entry#"${entry%%[![:space:]]*}"}"
    entry="${entry%"${entry##*[![:space:]]}"}"
    case "${entry}" in
        '' | '#'*) continue ;;
    esac
    count=$((count + 1))
    if [ ! -f "${PREVIEW_ROOT}/${entry}" ]; then
        missing+=("${entry}")
    fi
done < "${INDEX_FILE}"

if [ "${count}" -eq 0 ]; then
    echo "error: ${PREVIEW_ROOT_REL}/index.txt lists no preview assets" >&2
    exit 1
fi

if [ "${#missing[@]}" -gt 0 ]; then
    echo "error: ${PREVIEW_ROOT_REL}/index.txt lists preview assets that are not in the tree:" >&2
    for entry in "${missing[@]}"; do
        echo "  missing: ${PREVIEW_ROOT_REL}/${entry}" >&2
    done
    echo "error: add each file, or remove its line from ${PREVIEW_ROOT_REL}/index.txt." >&2
    echo "error: GboardPatchesPreviewAssetsPatch fails at apply time while copying them otherwise." >&2
    exit 1
fi

echo "  ${count} preview assets match ${PREVIEW_ROOT_REL}/index.txt"
