#!/bin/sh
# Opening speed with and without WARP: cold start to the home feed, cold start straight into a
# video, then a second video opened from the watch page.
# Usage: open-ab.sh OUTDIR "off on ..." VIDEO_ID VIDEO_ID ...   (two videos and about 35 s per round;
# take videos not opened before)
# Modes: off / on = debug.tr.warp, on mobile data too; bg = on, home button 1 s after opening the second video, back 3 s later.
# OUTDIR/<n>-<mode>/: log.txt, ss.txt, home4 home8 a4 a9 b4 b10.png. Read them with open-report.py.
#
# The video never opens from the home feed by link: the feed's inline preview takes the player back
# within 0.5 s and the watch page stays grey, WARP or not.
export MSYS_NO_PATHCONV=1
W="$1"; MODES="$2"; shift 2
P=app.morphe.android.youtube
clean() { adb shell "setprop debug.tr.warp ''; setprop debug.tr.warp_mobile ''; setprop debug.tr.log ''"; } # Bilibili reads them too
trap clean EXIT; trap 'exit 1' INT TERM
shot() { adb exec-out screencap -p > "$D/$1.png"; }
at() { while [ "$(($(date +%s%3N) - T0))" -lt "$1" ]; do sleep 0.1; done; }
open() { # MARK VIDEO_ID
  adb shell "log -p i -t TRTEST $1; am start -a android.intent.action.VIEW -d https://www.youtube.com/watch?v=$2 $P" >/dev/null
  T0=$(date +%s%3N)
}
n=0
for mode in $MODES; do
  n=$((n + 1)); D="$W/$n-$mode"; mkdir -p "$D"
  [ "$mode" = off ] && warp=false || warp=true
  since=$(adb shell "date '+%m-%d %H:%M:%S.000'" | tr -d '\r')
  adb shell "am force-stop $P; setprop debug.tr.log true; setprop debug.tr.warp $warp; setprop debug.tr.warp_mobile $warp; log -p i -t TRTEST home; am start -n $P/.morphe_black_1" >/dev/null
  T0=$(date +%s%3N)
  at 4000; shot home4; at 8000; shot home8
  adb shell am force-stop $P
  open a "$1"
  at 4000; shot a4; at 9000; shot a9
  open b "$2"
  if [ "$mode" = bg ]; then
    at 1000; adb shell input keyevent 3
    at 4000; adb shell am start -n $P/.morphe_black_1 >/dev/null
  fi
  at 2000; adb shell ss -tin > "$D/ss.txt" 2>/dev/null
  at 4000; shot b4
  adb shell ip addr show tun0 > "$D/tun.txt" 2>&1
  at 10000; shot b10
  adb shell ss -tin >> "$D/ss.txt" 2>/dev/null
  adb logcat -d -v threadtime -T "$since" > "$D/log.txt"
  echo "round $n $mode $1 $2: 403=$(grep -c 'outdated?).*403' "$D/log.txt") watchnext=$(grep -c 'Problem fetching WatchNext' "$D/log.txt") tunnel=$(grep -c "inet 172" "$D/tun.txt") playing=$(grep -c 'onPlaying()' "$D/log.txt")"
  shift 2
done
