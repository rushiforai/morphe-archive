#!/usr/bin/env bash
# ccase.sh <style> <dropdowns> <label>: the comment menu, completed then cancelled
S=/tmp/claude-1000/-home-rony-Repos-sync-up/29cf55ad-5205-40f4-a428-e196307bb860/scratchpad; A=~/Android/Sdk/platform-tools/adb; P=com.laurencedawson.reddit_sync.testing; cd $S
bash cbset.sh sync_up_style=s:$1 sync_up_menus_dropdowns=b:$2 sync_up_look_sheet_position=-: >/dev/null 2>&1
$A shell am force-stop $P; $A shell monkey -p $P -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1; sleep 11
$A shell am start -a android.intent.action.VIEW -d "https://www.reddit.com/r/AskHistorians/comments/1ymaa35/" -n $P/com.laurencedawson.reddit_sync.ui.activities.IntentActivity >/dev/null; sleep 9
for i in 1 2 3; do $A shell input swipe 624 500 624 1700 150; done; sleep 1; $A shell input swipe 624 1500 624 1100 300; sleep 1
bash pbk/cmore.sh && bash pbk/case.sh "$3.comment" complete
bash pbk/cmore.sh && bash pbk/case.sh "$3.comment" cancel
