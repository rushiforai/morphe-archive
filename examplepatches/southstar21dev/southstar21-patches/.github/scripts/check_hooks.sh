#!/usr/bin/env bash
# Compares the optional hooks a patch run reported (the `HOOK <patch>/<hook>: ok|missing` lines in
# the Morphe CLI's output, see patches/.../app/southstar21/util/OptionalHooks.kt) with the outcomes
# expected for that build, and fails when a hook expected to be found went missing, or wasn't
# reported at all. A hook found where it was expected missing, or not in the list, only warns.
# Writes a table to $GITHUB_STEP_SUMMARY when it's set, to stdout otherwise.
#
# Expected list: .github/hooks/<app folder>-<version>-<version code>.txt, one `<patch>/<hook>: ok`
# or `<patch>/<hook>: missing` per line, # for comments. To make one for a new build, patch it
# and copy the HOOK lines from the CLI's output without the `HOOK ` in front.
#
# Usage: check_hooks.sh <expected list> <CLI output> <title>
set -euo pipefail

usage="usage: check_hooks.sh <expected list> <CLI output> <title>"
expected_file=${1:?$usage}
log=${2:?$usage}
title=${3:?$usage}
summary=${GITHUB_STEP_SUMMARY:-/dev/stdout}

# "<patch>/<hook>: ok|missing[ (<why>)]" lines as "<patch>/<hook><TAB><outcome><TAB><why>".
# A hook reported more than once counts as missing if any report says so.
parse() {
  awk '
    {
      sub(/^HOOK /, "")
      sub(/[ \t]+$/, "")
      i = index($0, ": ")
      if (i == 0) next
      hook = substr($0, 1, i - 1)
      rest = substr($0, i + 2)
      if (rest == "ok") { outcome = "ok"; why = "" }
      else if (rest ~ /^missing( |$)/) {
        outcome = "missing"; why = substr(rest, 9)
        sub(/^\(/, "", why); sub(/\)$/, "", why)
        gsub(/\t/, " ", why)
      } else next
      if (!(hook in seen) || outcome == "missing") { seen[hook] = outcome; reason[hook] = why }
    }
    END { for (h in seen) print h "\t" seen[h] "\t" reason[h] }
  ' | sort
}

reported=$(grep -E '^HOOK [^:]+: (ok|missing)' "$log" | parse || true)

{
  echo
  echo "#### Optional hooks, $title"
  echo
} >> "$summary"

if [ ! -f "$expected_file" ]; then
  echo "::error title=No expected hooks for $title::Add $expected_file with the HOOK lines of this run (without the HOOK in front)"
  {
    echo "No expected list at \`$expected_file\`. This run reported:"
    echo
    echo '```'
    printf '%s\n' "$reported" | awk -F'\t' 'NF { print $1 ": " $2 }'
    echo '```'
  } >> "$summary"
  exit 1
fi

expected=$(sed -E 's/#.*//' "$expected_file" | grep -E '^[^:]+: (ok|missing)[[:space:]]*$' | parse || true)

# The outcome and reason of a hook in a parsed list.
field() { printf '%s\n' "$1" | awk -F'\t' -v h="$2" -v f="$3" '$1 == h { print $f; exit }'; }

failed=0
rows=()
while IFS=$'\t' read -r hook want _; do
  [ -z "$hook" ] && continue
  got=$(field "$reported" "$hook" 2)
  why=$(field "$reported" "$hook" 3)
  cell=${why//|/\\|}
  case "$want:$got" in
    ok:ok) rows+=("| $hook | ok | ✅ Found |") ;;
    missing:missing) rows+=("| $hook | missing | ➖ Missing, as expected${cell:+: $cell} |") ;;
    ok:missing)
      rows+=("| $hook | ok | ❌ Missing${cell:+: $cell} |")
      echo "::error title=Hook missing on $title::$hook went missing${why:+: $why}"
      failed=1
      ;;
    ok:)
      rows+=("| $hook | ok | ❌ Not reported |")
      echo "::error title=Hook not reported on $title::$hook was not reported. If the hook was removed, take it out of $expected_file"
      failed=1
      ;;
    missing:ok)
      rows+=("| $hook | missing | ⚠️ Found, update the list |")
      echo "::warning title=Hook found on $title::$hook is found now: mark it ok in $expected_file"
      ;;
    missing:) rows+=("| $hook | missing | ➖ Not reported |") ;;
  esac
done <<< "$expected"

# Hooks the list doesn't name: a missing one fails, a found one asks to be listed.
while IFS=$'\t' read -r hook got why; do
  [ -z "$hook" ] && continue
  [ -n "$(field "$expected" "$hook" 2)" ] && continue
  cell=${why//|/\\|}
  if [ "$got" = ok ]; then
    rows+=("| $hook | | ⚠️ Found, not in the list |")
    echo "::warning title=Unlisted hook on $title::Add \"$hook: ok\" to $expected_file"
  else
    rows+=("| $hook | | ❌ Missing, not in the list${cell:+: $cell} |")
    echo "::error title=Hook missing on $title::$hook went missing${why:+: $why} (and isn't in $expected_file)"
    failed=1
  fi
done <<< "$reported"

{
  echo "| Hook | Expected | Result |"
  echo "|---|---|---|"
  if [ ${#rows[@]} -gt 0 ]; then printf '%s\n' "${rows[@]}"; fi
} >> "$summary"

found=$(printf '%s\n' "$reported" | awk -F'\t' '$2 == "ok"' | wc -l | tr -d ' ')
missing=$(printf '%s\n' "$reported" | awk -F'\t' '$2 == "missing"' | wc -l | tr -d ' ')
echo "Optional hooks on $title: $found found, $missing missing"
exit $failed
