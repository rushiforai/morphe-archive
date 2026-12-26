#!/usr/bin/env bash
# Read only the component classification from microG's open-source routing
# provider on a disposable AVD. Never bind the returned intent or request tokens.
set -euo pipefail
serial="${1:-}"
pkg="${2:-}"
[[ "$serial" =~ ^emulator-[0-9]+$ ]] || { echo 'Expected emulator-PORT.' >&2; exit 2; }
case "$pkg" in
    app.revanced.android.gms|com.google.android.gms) ;;
    *) echo 'Specify the installed microG package.' >&2; exit 2 ;;
esac
device() { adb -s "$serial" "$@" </dev/null; }
[[ $(device shell getprop ro.kernel.qemu) == 1 && $(device shell getprop sys.boot_completed) == 1 ]] || exit 2
[[ $(device shell dumpsys account | awk '/^ *Accounts: [0-9]+/{print $2}') == 0 ]] || exit 2
# Do not use this microG-specific call on Google Play services.
device shell dumpsys package "$pkg" | grep -F 'org.microg.gms.chimera.ServiceProvider' >/dev/null ||
    { echo 'microG service provider not present.' >&2; exit 2; }
classify() {
    local action=$1 start
    start=$(device shell 'date "+%m-%d %H:%M:%S.000"')
    device shell content call --uri "content://$pkg.chimera" --method serviceIntentCall \
        --extra "serviceActionBundleKey:s:$action" >/dev/null
    device logcat -d -T "$start" -s ChimeraServiceProvider:D |
      awk -v needle="serviceIntentCall: $action ->" -v component="cmp=$pkg/" '
        index($0,needle) && index($0,component) {
          verdict=(index($0,component "org.microg.gms.DummyService ") ? "dummy" : "other_component")
        }
        END {print verdict?verdict:"not_observed"}'
}
control=$(classify com.google.android.gms.auth.service.START)
aang=$(classify com.google.android.gms.auth.aang.events.services.START)
aliasRoute=$aang
if [[ "$pkg" != com.google.android.gms ]]; then
    aliasRoute=$(classify "$pkg.auth.aang.events.services.START")
fi
jq -n --arg package "$pkg" --arg control "$control" --arg aang "$aang" --arg alias "$aliasRoute" \
    '{package:$package,authProxyControl:$control,aang:$aang,packagePrefixedAang:$alias}'
