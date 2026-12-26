#!/usr/bin/env bash
# case.sh <name> <complete|cancel> : runs one gesture on whatever menu is open now, keeps its log, judges it
S=/tmp/claude-1000/-home-rony-Repos-sync-up/29cf55ad-5205-40f4-a428-e196307bb860/scratchpad; A=~/Android/Sdk/platform-tools/adb; P=com.laurencedawson.reddit_sync.testing
N=$1; M=$2; mkdir -p $S/pbk/audit
w0=$($A shell dumpsys window windows | grep -c "Window #.*testing")
$A logcat -c
if [ "$M" = complete ]; then bash $S/pbk/gest.sh; else
  $A shell input motionevent DOWN 2 1100; for x in 40 90 150 220 300 380; do $A shell input motionevent MOVE $x 1100; done; sleep 0.4
  for x in 300 200 100 30 2; do $A shell input motionevent MOVE $x 1100; done; $A shell input motionevent UP 2 1100; fi
sleep 3
w1=$($A shell dumpsys window windows | grep -c "Window #.*testing")
$A logcat -d > $S/pbk/audit/$N.$M.log
r=$(uv run -q python $S/pbk/analyze.py $S/pbk/audit/$N.$M.log $M)
alive=$($A shell pidof $P >/dev/null && echo up || echo DEAD)
echo "$N | $M | windows $w0->$w1 | $alive | $r"
