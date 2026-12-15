#!/usr/bin/env bash
# Checks APKMirror for newer versions of the apps the patches target.
#
# Reads the supported version of each app from Constants.kt (the non-null
# `AppTarget(version = "...")` of each `Compatibility`), fetches the app's
# APKMirror RSS feed and compares the newest stable release with it.
#
# Output: one status line per app on stdout.
# If UPDATES_FILE is set, each newer version is appended to it as
#   <app name>\t<newest version>\t<supported version>
#
# Every app in Constants.kt must have an entry in FEEDS below, either its feed
# URL or "none: <reason>" when it is not on APKMirror. An app without an entry
# is an error, so a newly added app cannot be skipped silently.
#
# Usage: check-app-updates.sh [--config-only | --list-targets]
#   --config-only   only check that every app has a FEEDS entry (no network)
#   --list-targets  print "<app name>\t<package>\t<supported version>" per app
#
# Exit status: 0 when every app is configured and every feed was read (whether
# or not updates exist), 1 when an app has no FEEDS entry or a feed could not
# be read (blocked, HTTP error, non-XML response).
set -euo pipefail

config_only=0
list_targets=0
case "${1:-}" in
    "") ;;
    --config-only) config_only=1 ;;
    --list-targets) list_targets=1 ;;
    *) echo "Usage: $0 [--config-only | --list-targets]" >&2; exit 2 ;;
esac

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CONSTANTS="$ROOT/patches/src/main/kotlin/app/template/patches/shared/Constants.kt"
USER_AGENT='Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36'

# Package name -> APKMirror RSS feed (the app's APKMirror page + "feed/"),
# or "none: <reason>" for an app APKMirror does not have.
# Every Compatibility in Constants.kt needs an entry here; see the header.
declare -A FEEDS=(
    [cz.alza.eshop]='https://www.apkmirror.com/apk/alza-cz-a-s/alza/feed/'
    [com.krischase.peptiq]='none: not on APKMirror (as of 2026-12), APK taken from Google Play'
)

# Prints "<name>\t<package>\t<version>" for each Compatibility in Constants.kt.
read_targets() {
    awk '
        /Compatibility\(/ { name = ""; pkg = ""; version = "" }
        /^[[:space:]]*name = "/ { split($0, a, "\""); name = a[2] }
        /^[[:space:]]*packageName = "/ { split($0, a, "\""); pkg = a[2] }
        /^[[:space:]]*version = "/ { split($0, a, "\""); if (version == "") version = a[2] }
        /^[[:space:]]*\)[[:space:]]*$/ && name != "" && pkg != "" && version != "" {
            print name "\t" pkg "\t" version; name = ""
        }
    ' "$CONSTANTS"
}

# Prints the newest stable version in an APKMirror feed (read from stdin).
# Item titles look like "Alza 2026.25.0 by Alza.cz a.s."; beta/alpha/RC builds are skipped.
newest_version() {
    tr -d '\n' \
        | grep -oE '<item>[[:space:]]*<title>[^<]*</title>' \
        | sed -E 's/.*<title>([^<]*)<\/title>/\1/; s/ by .*$//' \
        | grep -viE '\b(alpha|beta|rc)\b' \
        | grep -oE '[0-9]+(\.[0-9]+)+' \
        | head -n 1
}

failed=0
updates=0
tmp="$(mktemp)"
trap 'rm -f "$tmp"' EXIT

targets="$(read_targets)"
if [[ -z "$targets" ]]; then
    echo "ERROR: no supported versions found in $CONSTANTS" >&2
    exit 1
fi
if (( list_targets )); then
    printf '%s\n' "$targets"
    exit 0
fi

while IFS=$'\t' read -r name pkg supported; do
    feed="${FEEDS[$pkg]:-}"
    if [[ -z "$feed" ]]; then
        echo "ERROR: $name ($pkg) has no entry in FEEDS in $0: add its APKMirror feed URL, or 'none: <reason>' if APKMirror does not have it" >&2
        failed=1
        continue
    fi
    if [[ "$feed" == none:* ]]; then
        echo "SKIP: $name ($pkg): ${feed#none: } (supported $supported)"
        continue
    fi
    if [[ "$feed" != https://www.apkmirror.com/*/feed/ ]]; then
        echo "ERROR: $name ($pkg): FEEDS entry is neither an APKMirror feed URL nor 'none: <reason>': $feed" >&2
        failed=1
        continue
    fi
    if (( config_only )); then
        echo "OK: $name ($pkg) -> $feed"
        continue
    fi

    status="$(curl -sS -L --max-time 30 -A "$USER_AGENT" \
        -H 'Accept: application/rss+xml, application/xml;q=0.9, */*;q=0.8' \
        -o "$tmp" -w '%{http_code} %{content_type}' "$feed" || echo "000 curl-failed")"
    code="${status%% *}"
    type="${status#* }"
    if [[ "$code" != 200 || "$type" != *xml* ]] || ! grep -q '<rss' "$tmp"; then
        echo "ERROR: $name ($pkg): APKMirror feed not readable (HTTP $code, $type) - likely blocked by Cloudflare: $feed" >&2
        failed=1
        continue
    fi

    latest="$(newest_version < "$tmp" || true)"
    if [[ -z "$latest" ]]; then
        echo "ERROR: $name ($pkg): no version found in feed $feed" >&2
        failed=1
        continue
    fi

    if [[ "$latest" == "$supported" ]]; then
        echo "OK: $name $supported is the newest version on APKMirror"
    elif [[ "$(printf '%s\n%s\n' "$supported" "$latest" | sort -V | tail -n 1)" == "$latest" ]]; then
        echo "UPDATE: $name $latest is available (patches target $supported)"
        updates=$((updates + 1))
        if [[ -n "${UPDATES_FILE:-}" ]]; then
            printf '%s\t%s\t%s\n' "$name" "$latest" "$supported" >> "$UPDATES_FILE"
        fi
    else
        echo "OK: $name patches target $supported, newer than APKMirror's $latest"
    fi
done <<< "$targets"

if (( config_only )); then
    echo "Done: configuration checked."
else
    echo "Done: $updates update(s) found."
fi
exit "$failed"
