#!/usr/bin/env bash
# Validate README structure and required project details.
# Full manifest parity is checked by update-readme-features.py --check in the sync workflow.
set -euo pipefail

README="${1:-README.md}"
fail() {
    echo "error: $*" >&2
    exit 1
}

[ -f "${README}" ] || fail "README not found: ${README}"
[ -s "${README}" ] || fail "README is empty: ${README}"

cr_count=$(tr -cd '\r' < "${README}" | wc -c | tr -d ' ')
[ "${cr_count}" -eq 0 ] || fail "README contains CRLF line endings."
[ "$(tail -c 1 "${README}" | od -An -c | tr -d ' \n')" = '\n' ] || fail "README does not end with a newline."

for required in \
    'assets/glyphchemy-banner.svg' \
    'capsule-render.vercel.app.*section=header' \
    'capsule-render.vercel.app.*section=footer' \
    'PATCH-FEATURES:START' \
    'PATCH-FEATURES:END' \
    'PATCH-STATS:START' \
    'PATCH-STATS:END' \
    'PATCH-COMPAT:START' \
    'PATCH-COMPAT:END' \
    '18.8.1.1022711984-beta-arm64-v8a' \
    'ON by default does not mean already installed or active'; do
    grep -Eq "${required}" "${README}" || fail "README is missing required content: ${required}"
done

echo "ok: README structure is valid (${README})"
