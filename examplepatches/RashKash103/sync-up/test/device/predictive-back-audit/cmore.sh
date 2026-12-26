#!/usr/bin/env bash
# cmore.sh: opens the comment menu of the comment at y 1680 in the thread, reopening its action bar if needed
S=/tmp/claude-1000/-home-rony-Repos-sync-up/29cf55ad-5205-40f4-a428-e196307bb860/scratchpad; A=~/Android/Sdk/platform-tools/adb
find(){ for i in 1 2 3; do at=$(bash $S/pbk/ls.sh 2>/dev/null | grep '^comment_actions_more ' | head -1 | awk -F'|' '{print $4}'); [ -n "$at" ] && { echo $at; return; }; sleep 1; done; }
at=$(find)
if [ -z "$at" ]; then $A shell input tap 300 ${1:-1500}; sleep 1.5; at=$(find); fi
if [ -z "$at" ]; then echo "comment menu button not found" >&2; exit 1; fi
$A shell input tap $at; sleep 2
