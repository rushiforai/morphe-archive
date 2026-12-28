#!/usr/bin/env bash
# Run from the repository root, with caller-supplied inputs only.
set -eu
manager=${1:?Provide Manager 2.12.0 APK}; apkm=${2:?Provide stock Beta 105 APKM}; bundle=${3:?Provide patch bundle}
D=$(mktemp -d)
trap 'rm -rf "$D"' EXIT
cmd=(python3 tools/test_beta_manager.py --manager "$manager" --apkm "$apkm" --bundle "$bundle")
a=('Disable live scores by default' 'Enable ad blocking on first use' 'Hide VPN Pro banners' 'Local appearance without daily check-ins')
core=('Disable Acceptable Ads whitelist' 'Disable ad modules' 'Disable analytics & tracking' 'Remove ad & tracking permissions' 'Remove sponsored Speed Dial' 'Spoof app signature' 'Startup diagnostics')
others=('Disable Rewards by default' 'Disable bundled Opera Site Fixes' 'Disable news feed by default' 'Private usage and suggestion defaults' 'Quiet promotional defaults' 'Quiet suggestions and notification defaults')
fail=0
cases=(0 1 2 3 four common-seven thirteen all eleven forced-seven forced-eleven)
if [[ -n ${4:-} ]]; then cases+=(release-defaults release-plus-four); fi
for i in "${cases[@]}"; do
  case $i in
    [0-3]) names=("${a[$i]}");;
    thirteen) names=("${core[@]}" "${others[@]}");;
    four) names=("${a[@]}");;
    common-seven) names=("${core[@]}");;
    eleven) names=("${core[@]}" "${a[@]}");;
    forced-seven) names=(--force-startup "${core[@]}");;
    forced-eleven) names=(--force-startup "${core[@]}" "${a[@]}");;
    all) names=("${core[@]}" "${others[@]}" "${a[@]}");;
    release-defaults) names=(--catalog "$4");;
    release-plus-four) names=(--catalog "$4" "${a[@]}");;
  esac
  if "${cmd[@]}" "${names[@]}" > "$D/host-$i.log" 2>&1; then
    if grep -E '^WARN(ING)? ' "$D/host-$i.log"; then
      echo "$i FAIL (unexpected warnings)"
      fail=1
    else
      echo "$i PASS (no warnings)"
    fi
  else
    echo "$i FAIL"
    tail -8 "$D/host-$i.log"
    fail=1
  fi
done
for baseline in common-seven eleven; do
  forced=forced-${baseline#common-}
  if grep '^DEX ' "$D/host-$baseline.log" > "$D/base" &&
     grep '^DEX ' "$D/host-$forced.log" > "$D/forced" &&
     cmp -s "$D/base" "$D/forced"; then
    echo "$forced PASS (all DEX digests match $baseline)"
  else
    echo "$forced FAIL (missing or changed DEX digests)"
    fail=1
  fi
done
if "${cmd[@]}" --strip "${a[@]}" > "$D/host-strip.log" 2>&1; then echo 'strip negative control UNEXPECTED PASS'; fail=1; elif grep -q 'lost the required ARMv7' "$D/host-strip.log"; then echo 'strip negative control PASS (rejected unsafe APK)'; else echo 'strip negative control FAIL'; tail -8 "$D/host-strip.log"; fail=1; fi
exit "$fail"
