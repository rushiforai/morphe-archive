#!/usr/bin/env bash
# Patches an app with Morphe Desktop and --validate, and fails if the log reports a problem.
# Without patch names, the patches that are selected by default are applied.
# Usage: patch-app.sh <bundle.mpp> <original archive> <output.apk> [patch name]...
set -euo pipefail
if (( $# < 3 )); then
    sed -n '2,4p' "${BASH_SOURCE[0]}" >&2
    exit 2
fi
bundle=$(realpath -- "$1") archive=$(realpath -- "$2") output=$(realpath -m -- "$3")
shift 3
cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.."
./scripts/setup-tools.sh >&2

patches=()
if (( $# )); then patches+=(--exclusive); fi
for name in "$@"; do patches+=(-e "$name"); done
# Large apps need several gigabytes, which do not fit in a /tmp that is kept in memory.
work=$(mktemp -d .cache/morphe/patch.XXXXXXXX)
trap 'rm -rf -- "$work"' EXIT
# Desktop writes next to its input, so give it a copy.
cp --reflink=auto -- "$archive" "$work/input.${archive##*.}"
status=0
"${JAVA_HOME:+$JAVA_HOME/bin/}java" -jar .cache/morphe/morphe-desktop.jar patch -p "$bundle" "${patches[@]}" --validate \
    -t "$work/tmp" -r "$work/result.json" -o "$output" "$work/input.${archive##*.}" > "$work/log" 2>&1 || status=$?
applied=$(grep -c 'Applied: ' "$work/log" || true)
# Desktop can exit successfully although a patch failed, or although it applied none and wrote the app unpatched.
if (( status || applied == 0 || applied < $# )) || grep -qE '^(ERROR|SEVERE|WARNING)' "$work/log"; then
    cat "$work/log" >&2
    echo "Patching failed: $applied patches applied, see the log above." >&2
    rm -f -- "$output"
    exit 1
fi
grep 'Applied: ' "$work/log"
