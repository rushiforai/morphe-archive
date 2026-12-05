#!/usr/bin/env bash
# Fails when the icon pack injected by GboardToolbarHotkeysFeatureMarkerPatch drifts from the
# extension's icon tables. Hotkeys.DEFAULT_ICON_NAMES supplies the per-slot defaults (the first
# eight entries) and the picker's grid order, so the patch list must be DEFAULT followed by EXTRA,
# in that exact order. A missing vector is reported too: the picker would silently lose that icon.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"

PATCH_FILE="${REPO_DIR}/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/toolbar/GboardToolbarHotkeysFeatureMarkerPatch.kt"
HOTKEYS_FILE="${REPO_DIR}/extension/extensions/extension/src/main/java/dev/jason/gboardpatches/extension/toolbar/Hotkeys.java"
DRAWABLE_DIR="${REPO_DIR}/src/main/resources/drawable"

for file in "${PATCH_FILE}" "${HOTKEYS_FILE}"; do
    if [ ! -f "${file}" ]; then
        echo "Error: missing ${file}" >&2
        exit 1
    fi
done

extract_patch_names() {
    awk '
        index($0, "private val HOTKEY_ICON_NAMES = listOf(") { inside = 1; next }
        inside && $0 ~ /^[[:space:]]*\)/ { exit }
        inside { print }
    ' "${PATCH_FILE}" | grep -o '"[^"]*"' | tr -d '"' || true
}

extract_java_names() {
    local name="$1"
    awk -v name="${name}" '
        index($0, "String[] " name " = new String[] {") { inside = 1; next }
        inside && /\};/ { exit }
        inside { print }
    ' "${HOTKEYS_FILE}" | grep -o '"[^"]*"' | tr -d '"' || true
}

mapfile -t patch_names < <(extract_patch_names)
mapfile -t default_names < <(extract_java_names DEFAULT_ICON_NAMES)
mapfile -t extra_names < <(extract_java_names EXTRA_ICON_NAMES)

if [ "${#patch_names[@]}" -eq 0 ]; then
    echo "Error: no HOTKEY_ICON_NAMES list found in ${PATCH_FILE}" >&2
    exit 1
fi
if [ "${#default_names[@]}" -eq 0 ]; then
    echo "Error: no DEFAULT_ICON_NAMES array found in ${HOTKEYS_FILE}" >&2
    exit 1
fi
if [ "${#extra_names[@]}" -eq 0 ]; then
    echo "Error: no EXTRA_ICON_NAMES array found in ${HOTKEYS_FILE}" >&2
    exit 1
fi

expected_names=("${default_names[@]}" "${extra_names[@]}")

if [ "${patch_names[*]}" != "${expected_names[*]}" ]; then
    echo "Error: hotkey icon pack drifted from Hotkeys.DEFAULT_ICON_NAMES + EXTRA_ICON_NAMES." >&2
    echo "  patch : ${PATCH_FILE}" >&2
    echo "  source: ${HOTKEYS_FILE}" >&2
    diff -u \
        <(printf '%s\n' "${expected_names[@]}") \
        <(printf '%s\n' "${patch_names[@]}") >&2 || true
    exit 1
fi

duplicates="$(printf '%s\n' "${expected_names[@]}" | sort | uniq -d)"
if [ -n "${duplicates}" ]; then
    echo "Error: duplicate hotkey icon names in Hotkeys: ${duplicates}" >&2
    exit 1
fi

for name in "${expected_names[@]}"; do
    if [ ! -f "${DRAWABLE_DIR}/${name}.xml" ]; then
        echo "Error: missing hotkey icon vector ${DRAWABLE_DIR}/${name}.xml" >&2
        exit 1
    fi
done

echo "ok: hotkey icon pack matches Hotkeys (${#expected_names[@]} icons)"
