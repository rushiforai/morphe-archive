#!/usr/bin/env bash
set -euo pipefail

[[ "$(uname -s)" == Darwin ]] || { printf 'Run this on macOS.\n' >&2; exit 1; }
root="$(cd "$(dirname "$0")/.." && pwd -P)"
label=net.ryuya-dev.gemini-patch.apk-update-watch
domain="gui/$(id -u)"
plist="$HOME/Library/LaunchAgents/$label.plist"
runtime="$HOME/Library/Application Support/GeminiPatch/ApkUpdateWatch"
state="$runtime/local/apk-updates"
# A release from another checkout must not replace the registered watcher's data.
if [[ "$#" == 1 && "$1" == --refresh ]]; then
  [[ -f "$plist" && -f "$runtime/source-root" ]] || exit 0
  [[ "$(cat "$runtime/source-root")" == "$root" ]] || exit 0
elif [[ "$#" -ne 0 ]]; then
  printf 'Usage: %s [--refresh]\n' "$0" >&2
  exit 1
else
  /bin/launchctl print "$domain" >/dev/null
fi
mkdir -p "$(dirname "$plist")" "$state" "$runtime/scripts"
reader="$runtime/scripts/apkmirror-reader"
staging="$(mktemp "$runtime/scripts/apkmirror.XXXXXX")"
trap 'rm -f -- "$staging"' EXIT
/usr/bin/xcrun swiftc "$root/scripts/apkmirror-reader.swift" -o "$staging"
chmod 700 "$staging"
mv -f -- "$staging" "$reader"
install -m 600 "$root/scripts/watch-apk-updates.mjs" "$runtime/scripts/watch-apk-updates.mjs"
for package in com.google.android.googlequicksearchbox com.google.android.apps.bard; do
  profiles="$runtime/docs/versions/$package"
  mkdir -p "$profiles"
  install -m 600 "$root/docs/versions/$package/"*.json "$profiles/"
  # Remove retired profiles only from the watcher's private copy.
  for record in "$profiles/"*.json; do
    [[ -f "$root/docs/versions/$package/${record##*/}" ]] || rm -f -- "$record"
  done
done
if [[ "$#" == 1 ]]; then
  printf 'Updated the installed APK watcher and its version profiles.\n'
  exit 0
fi
if [[ ! -f "$state/watch.json" && -f "$root/local/apk-updates/watch.json" ]]; then
  install -m 600 "$root/local/apk-updates/watch.json" "$state/watch.json"
fi

node --input-type=module - "$runtime" "$state" "$label" "$plist" <<'JS'
import { writeFileSync, renameSync } from 'node:fs';
const [runtime, state, label, plist] = process.argv.slice(2);
const xml = value => '<string>' + value.replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;') + '</string>';
const staging = plist + '.' + process.pid;
writeFileSync(staging, `<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
  <key>Label</key>${xml(label)}
  <key>ProgramArguments</key>
  <array>
    ${xml(process.execPath)}
    ${xml(runtime + '/scripts/watch-apk-updates.mjs')}
    ${xml('--notify')}
  </array>
  <key>StartCalendarInterval</key>
  <dict><key>Hour</key><integer>9</integer><key>Minute</key><integer>20</integer></dict>
  <key>RunAtLoad</key><true/>
  <key>StandardOutPath</key>${xml(state + '/watch.log')}
  <key>StandardErrorPath</key>${xml(state + '/watch-error.log')}
</dict>
</plist>
`, { mode: 0o600 });
renameSync(staging, plist);
JS

/usr/bin/plutil -lint "$plist"
if /bin/launchctl print "$domain/$label" >/dev/null 2>&1; then
  /bin/launchctl bootout "$domain/$label"
  for attempt in {1..10}; do
    /bin/launchctl print "$domain/$label" >/dev/null 2>&1 || break
    sleep 1
  done
fi
/bin/launchctl bootstrap "$domain" "$plist"
printf '%s\n' "$root" > "$runtime/source-root"
printf 'Daily APK update check installed (09:20 local time). Logs: %s\n' "$state"
