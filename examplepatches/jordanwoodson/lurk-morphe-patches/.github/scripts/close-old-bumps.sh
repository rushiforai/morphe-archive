#!/usr/bin/env bash
# Close the open "bump: <app> <version> can be downloaded in Manager" issues (version-watch.yml opens them)
# that need no work any more: the app's target is that version or a later one, or a later version has its own.
# Usage: .github/scripts/close-old-bumps.sh   (gh signed in, or GH_TOKEN)
source "$(dirname "$0")/../../bin/lib/common.sh"

at_least() { [[ "$(printf '%s\n' "$1" "$2" | sort -V | tail -1)" == "$1" ]]; }

issues="$(gh issue list --state open --limit 200 --search 'in:title "can be downloaded in Manager"' \
    --json number,title --jq '.[] | "\(.number) \(.title)"' |
    sed -nE 's/^([0-9]+) bump: ([a-z]+) ([0-9][0-9.]*) can be downloaded in Manager$/\1 \2 \3/p')"
while read -r number app version; do
    [[ -n "$number" && -f "$PATCHES_SRC/$app/shared/Constants.kt" ]] || continue
    target="$(sed -n 's/.*AppTarget(version = "\([^"]*\)".*/\1/p' "$(app_constants "$app")" | head -1)"
    newest="$(awk -v app="$app" '$2 == app { print $3 }' <<<"$issues" | sort -V | tail -1)"
    if at_least "$target" "$version"; then
        reason="Lurk supports $app $target now."
    elif [[ "$newest" != "$version" ]]; then
        reason="$app $newest can be downloaded too and has its own issue."
    else
        continue
    fi
    note "closing #$number ($app $version): $reason"
    gh issue close "$number" --comment "$reason"
done <<<"$issues"
