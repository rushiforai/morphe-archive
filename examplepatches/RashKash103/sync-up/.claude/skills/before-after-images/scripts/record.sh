#!/usr/bin/env bash
# record.sh <out.webm> <slowdown> <action> — records one action smoothly, for a before-and-after video.
#
# The emulator draws only a few frames of a short animation, and `adb shell screenrecord` keeps
# 10-15 a second, so neither gives a smooth clip. Instead every animation is slowed <slowdown>
# times (10 is right for anything under half a second), the emulator's own recorder takes 60fps
# from the host side, and compose_video.py speeds the clip back up to real time. Anything not
# driven by an animation (loading, a network wait) plays <slowdown> times faster in the result.
#
# <action> is a shell command run once the recorder is going, e.g. an `am start` that opens a
# thread, or an `input tap`. Set the screen up before calling this; the recording starts one
# second before the action, so every clip made with it lines up at the same moment.
#
# A sleeping device records solid black, which reads as a broken recorder, so it is woken first.
set -u
OUT=$1; K=$2; ACTION=$3
A=~/Android/Sdk/platform-tools/adb
HOLD=${HOLD:-$((K + 3))}   # seconds to keep recording after the action: K covers a second of real time
$A shell input keyevent WAKEUP; $A shell svc power stayon true
for s in animator_duration_scale transition_animation_scale window_animation_scale; do
  $A shell settings put global $s $K
done
rm -f "$OUT"
$A emu screenrecord start --fps 60 --size ${SIZE:-720x1138} --bit-rate 16M "$OUT" >/dev/null
sleep 1
bash -c "$ACTION"
sleep $HOLD
$A emu screenrecord stop >/dev/null
sleep 2
for s in animator_duration_scale transition_animation_scale window_animation_scale; do
  $A shell settings put global $s 1
done
ls -la "$OUT"
