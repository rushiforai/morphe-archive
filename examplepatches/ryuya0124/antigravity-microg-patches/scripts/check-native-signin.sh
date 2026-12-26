#!/usr/bin/env bash
# Stock Android app, signed-out emulator only. Do not retain the UI or system logs.
set -euo pipefail
serial="${1:-}"
[[ "$serial" =~ ^emulator-[0-9]+$ ]] || { echo 'Usage: scripts/check-native-signin.sh emulator-PORT' >&2; exit 2; }
device() { adb -s "$serial" "$@" </dev/null; }
[[ $(device shell getprop ro.kernel.qemu) == 1 && $(device shell getprop sys.boot_completed) == 1 ]] || exit 2
counts=$(device shell dumpsys account | awk '/^ *Accounts: [0-9]+/{print $2}')
[[ "$counts" == 0 ]] || { echo 'Use a freshly booted single-user test emulator without accounts.' >&2; exit 2; }
app=com.google.android.apps.antigravity
version() {
    device shell dumpsys package "$1" | awk -F= '/^ +versionName=/ && !v {v=$2} END {print v?v:"absent"}'
}
visible() {
    local matches
    matches=$(device shell cmd package query-services --brief -a "$1.auth.aang.events.services.START" -p "$1")
    case "$matches" in
        *'No services found'*) echo no ;;
        *'Service #'*) echo yes ;;
        *) echo unknown ;;
    esac
}
stock=$(version "$app")
[[ "$stock" != absent ]] || { echo 'Install the stock app first.' >&2; exit 2; }
gms=$(version com.google.android.gms)
companion=$(version com.android.vending)
re=$(version app.revanced.android.gms)
gs=$(visible com.google.android.gms)
rs=$(visible app.revanced.android.gms)
device shell am force-stop "$app"
start=$(device shell 'date "+%m-%d %H:%M:%S.000"')
device shell am start -W -n "$app/.mobile.MobileMainActivity" >/dev/null
state=unknown
for attempt in 1 2 3 4; do
    tree=$(device exec-out uiautomator dump /dev/tty 2>/dev/null || true)
    case "$tree" in
        *'Update Google Play services'*) state=update_play_services ;;
        *'load Google Accounts'*) state=account_load_error ;;
        *'Sign In'*'Antigravity'*|*'Antigravity'*'Sign In'*) state=welcome ;;
        *) continue ;;
    esac
    break
done
unset tree
pid=$(device shell pidof "$app" | tr -d '\r')
[[ "$pid" =~ ^[0-9]+$ ]] || { echo 'App exited or main process not found.' >&2; exit 1; }
status=$(device logcat -d -v brief --pid="$pid" -s SignInViewModel:W |
  sed -nE 's/.*GoogleAuth[.]API.*statusCode=([A-Z_]+).*/\1/p' | tail -1)
# A static query can be negative while a dynamic service is bound. A missing
# broker message is inconclusive, particularly when the service is already up.
binding=$(device logcat -d -T "$start" -v brief -s BoundBrokerSvc:D | awk '
  /onBind:.*auth[.]aang[.]events[.]services[.]START/{seen=1}
  END{print seen?"observed":"not_observed"}')
jq -n --arg android "$(device shell getprop ro.build.version.sdk)" --arg stock "$stock" \
    --arg gms "$gms" --arg companion "$companion" --arg re "$re" --arg gs "$gs" --arg rs "$rs" \
    --arg binding "$binding" --arg state "$state" --arg auth "${status:-not_observed}" \
    '{api:$android,app:$stock,gms:$gms,store:$companion,microgRE:$re,
      staticQuery:{gms:$gs,microgRE:$rs},brokerBind:$binding,ui:$state,googleAuth:$auth}'
