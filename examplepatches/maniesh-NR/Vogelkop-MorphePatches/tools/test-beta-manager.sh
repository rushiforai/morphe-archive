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
for i in four defaults all; do
  case $i in four) names=("${a[@]}");; defaults) names=("${core[@]}");; all) names=("${core[@]}" "${others[@]}" "${a[@]}");; esac
  if "${cmd[@]}" "${names[@]}" > "$D/host161-$i.log" 2>&1; then echo "$i PASS"; else echo "$i FAIL"; tail -8 "$D/host161-$i.log"; fail=1; fi
done
if "${cmd[@]}" --strip "${a[@]}" > "$D/host161-strip.log" 2>&1; then echo 'strip negative control UNEXPECTED PASS'; fail=1; elif grep -q 'lost the required ARMv7' "$D/host161-strip.log"; then echo 'strip negative control PASS (rejected unsafe APK)'; else echo 'strip negative control FAIL'; tail -8 "$D/host161-strip.log"; fail=1; fi
exit "$fail"
