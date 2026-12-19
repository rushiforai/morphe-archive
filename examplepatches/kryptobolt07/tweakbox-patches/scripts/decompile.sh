#!/usr/bin/env bash
# Decompile an APK into analysis/<package>/<version>/ with jadx and apktool (in parallel).
#
# Usage: scripts/decompile.sh [--no-jadx] [--no-apktool] <app.apk|.apkm|.xapk>
#
# Split bundles (.apkm/.xapk/.apks): base.apk is extracted and decompiled.
# If $TWEAKBOX_ANALYSIS is set (e.g. a roomier disk), the data is stored there and
# analysis/<package> becomes a symlink to it; the repo layout stays the same.
set -euo pipefail

root="$(cd "$(dirname "$0")/.." && pwd)"
jadx=1 apktool=1 input=""
while (($#)); do
  case "$1" in
    --no-jadx) jadx=0 ;;
    --no-apktool) apktool=0 ;;
    -h|--help) sed -n '2,8p' "$0" | sed 's/^# \{0,1\}//'; exit 0 ;;
    -*) echo "unknown option: $1" >&2; exit 2 ;;
    *) input="$1" ;;
  esac
  shift
done
[[ -n "$input" && -f "$input" ]] || { echo "usage: scripts/decompile.sh <app.apk> (see --help)" >&2; exit 2; }

tmp="$(mktemp -d)"; trap 'rm -rf "$tmp"' EXIT
apk="$input"
case "${input,,}" in
  *.apkm|*.xapk|*.apks)
    unzip -q -o "$input" base.apk -d "$tmp" 2>/dev/null || { echo "no base.apk inside $input" >&2; exit 1; }
    apk="$tmp/base.apk" ;;
esac

# Write to a file first: piping aapt2 into head would SIGPIPE it and trip `set -o pipefail`.
aapt2 dump badging "$apk" >"$tmp/badging" 2>/dev/null || true
badging="$(grep -m1 "^package:" "$tmp/badging" || true)"
pkg="$(sed -n "s/^package: name='\([^']*\)'.*/\1/p" <<<"$badging")"
ver="$(sed -n "s/.*versionName='\([^']*\)'.*/\1/p" <<<"$badging")"
[[ -n "$pkg" && -n "$ver" ]] || { echo "could not read package/version with aapt2" >&2; exit 1; }

store="${TWEAKBOX_ANALYSIS:-$root/analysis}"
mkdir -p "$store/$pkg" "$root/analysis"
if [[ "$store" != "$root/analysis" && ! -e "$root/analysis/$pkg" ]]; then
  ln -s "$store/$pkg" "$root/analysis/$pkg"
fi
out="$store/$pkg/$ver"
mkdir -p "$out/notes"
cp -f "$input" "$out/original.${input##*.}"
[[ "$apk" != "$input" ]] && cp -f "$apk" "$out/base.apk"
echo "$pkg $ver -> analysis/$pkg/$ver"

pids=()
if ((jadx)); then
  (jadx --show-bad-code -d "$out/jadx" "$apk" >"$out/jadx.log" 2>&1 || echo "jadx finished with errors, see jadx.log") & pids+=($!)
fi
if ((apktool)); then
  (apktool d -f -o "$out/apktool" "$apk" >"$out/apktool.log" 2>&1 || echo "apktool failed, see apktool.log") & pids+=($!)
fi
for p in "${pids[@]}"; do wait "$p"; done
du -sh "$out" | cut -f1 | xargs echo "size:"
