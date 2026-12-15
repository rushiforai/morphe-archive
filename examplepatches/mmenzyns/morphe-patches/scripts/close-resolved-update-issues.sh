#!/usr/bin/env bash
# Closes the "<app> <version> is available (patches target <old>)" issues that
# the check-app-updates workflow opened, once the patches support that version:
# the supported version in Constants.kt is the same or newer.
#
# Needs the gh CLI with GH_TOKEN (issues: write) and jq.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TITLE_RE='^(.+) ([0-9][^ ]*) is available \(patches target [^)]*\)$'

declare -A SUPPORTED=()
while IFS=$'\t' read -r name _ version; do
    SUPPORTED["$name"]="$version"
done < <("$ROOT/scripts/check-app-updates.sh" --list-targets)

issues="$(gh issue list --state open --author 'github-actions[bot]' --limit 200 --json number,title \
    | jq -r '.[] | "\(.number)\t\(.title)"')"

closed=0
while IFS=$'\t' read -r -u 3 number title; do
    [[ -n "$number" && "$title" =~ $TITLE_RE ]] || continue
    name="${BASH_REMATCH[1]}"
    available="${BASH_REMATCH[2]}"
    supported="${SUPPORTED[$name]:-}"
    if [[ -z "$supported" ]]; then
        echo "Open: #$number $title (no app named $name in Constants.kt)"
        continue
    fi

    # Supported >= available: the larger of the two by sort -V is the supported one.
    if [[ "$(printf '%s\n%s\n' "$available" "$supported" | sort -V | tail -n 1)" == "$supported" ]]; then
        gh issue close "$number" --reason completed \
            --comment "The patches now target $name $supported. Closed by the \`check-app-updates\` workflow."
        echo "Closed: #$number $title (patches target $supported)"
        closed=$((closed + 1))
    else
        echo "Open: #$number $title (patches still target $supported)"
    fi
done 3<<< "$issues"

echo "Done: $closed issue(s) closed."
