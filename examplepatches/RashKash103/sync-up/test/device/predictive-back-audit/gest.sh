#!/usr/bin/env bash
# gest.sh: a back gesture from the left edge, moved partway, held, then let go (completed)
A=~/Android/Sdk/platform-tools/adb
$A shell input motionevent DOWN 2 1100; for x in 40 90 150 220 300 380 460; do $A shell input motionevent MOVE $x 1100; done; sleep 0.6; $A shell input motionevent UP 460 1100
