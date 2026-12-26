#!/usr/bin/env bash
# audit.sh <config label> : every menu, completed then cancelled, in the settings already written
S=/tmp/claude-1000/-home-rony-Repos-sync-up/29cf55ad-5205-40f4-a428-e196307bb860/scratchpad; A=~/Android/Sdk/platform-tools/adb; P=com.laurencedawson.reddit_sync.testing
C=$1
tap(){ $A shell input tap $1 $2; sleep ${3:-2}; }
feed(){ $A shell am force-stop $P; $A shell monkey -p $P -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1; sleep 12; }
thread(){ $A shell am start -a android.intent.action.VIEW -d "https://www.reddit.com/r/AskHistorians/comments/1ymaa35/" -n $P/com.laurencedawson.reddit_sync.ui.activities.IntentActivity >/dev/null; sleep 9; for i in 1 2 3; do $A shell input swipe 624 500 624 1700 150; done; sleep 1; }
both(){ # both <name> <open command...>: opens, completes; opens again, cancels
  local n=$1; shift
  "$@"; bash $S/pbk/case.sh "$C.$n" complete
  "$@"; bash $S/pbk/case.sh "$C.$n" cancel
  # whatever is left open goes, so the next case starts clean
  for i in 1 2; do w=$($A shell dumpsys window windows | grep -c "Window #.*testing"); [ "$w" -le "${BASE:-1}" ] && break; $A shell input keyevent BACK; sleep 1.2; done
}
more(){ # taps the open comment's own menu button, found by its id
  local at=$(bash $S/pbk/ls.sh | grep '^comment_actions_more ' | head -1 | awk -F'|' '{print $4}')
  [ -n "$at" ] && tap $at || echo "comment menu button not found" >&2; }
comment(){ tap 300 1680 1.5; $A shell input swipe 624 1500 624 1100 300; sleep 1; more; }
feed; BASE=1
both feed_hot tap 135 489
both feed_flairs tap 975 489 4
both feed_sort tap 1086 126
both feed_overflow tap 1191 126
both feed_post tap 1161 1014
both actions tap 729 1815
both account tap 66 126
both explore tap 978 126
thread; BASE=2
both thread_overflow tap 1191 126
both thread_sort tap 1086 126
both thread_post tap 1158 1470
# the comment's own menu: its action bar stays open after the first run, so it is opened once
comment; bash $S/pbk/case.sh "$C.comment" complete
more; bash $S/pbk/case.sh "$C.comment" cancel
