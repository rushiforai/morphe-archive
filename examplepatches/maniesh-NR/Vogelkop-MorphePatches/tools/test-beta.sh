#!/usr/bin/env bash
# Run from the repository root. Test the original base only, never install it.
set -euo pipefail
apk=$(realpath "${1:?Supply the unmodified Beta 105.1.5290.91889 base.apk}")
expected=719f5670a4715e5ea66a6e720c1d9f62620e292eabf2545d4d21f43d2a5af640
[[ $(sha256sum < "$apk" | cut -d' ' -f1) == "$expected" ]] || { echo "Unexpected Beta base" >&2; exit 2; }
tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT
a='Disable live scores by default'
b='Enable ad blocking on first use'
c='Hide VPN Pro banners'
d='Local appearance without daily check-ins'
core='Disable Acceptable Ads whitelist|Disable ad modules|Disable analytics & tracking|Remove ad & tracking permissions|Remove sponsored Speed Dial'
defaults="$core|Hide broken installation dialog|Spoof app signature|Startup diagnostics"
others="$defaults|Disable Rewards by default|Disable bundled Opera Site Fixes|Disable news feed by default|Private usage and suggestion defaults|Quiet promotional defaults|Quiet suggestions and notification defaults"
i=0
failed=0
for names in "$a|$b|$c|$d" "$a" "$b" "$c" "$d" "$defaults" "$others" "$others|$a|$b|$c|$d"; do
    i=$((i+1))
    echo "Case $i — $names"
    if bash gradlew --offline patchTestApk "-PtestApk=$apk" -PtestPackage=com.opera.browser.beta \
        "-PtestPatchNames=$names" "-PtestOut=$tmp/$i.apk" && test -s "$tmp/$i.apk" && unzip -tq "$tmp/$i.apk"; then
        echo "Case $i passed"
    else
        echo "Case $i failed" >&2
        failed=1
    fi
done
exit "$failed"
