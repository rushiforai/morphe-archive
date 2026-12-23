#!/usr/bin/env bash
# openvid.sh — opens the hippo video post, confirms it is in front, then opens the viewer.
A=~/Android/Sdk/platform-tools/adb; P=com.laurencedawson.reddit_sync.testing
for try in 1 2 3; do
  $A shell am force-stop $P; sleep 2
  $A shell am start -a android.intent.action.VIEW -d "https://www.reddit.com/r/interesting/comments/1yjskok/" -n $P/com.laurencedawson.reddit_sync.ui.activities.IntentActivity >/dev/null 2>&1
  sleep 14
  $A shell dumpsys activity activities | grep topResumedActivity | grep -q CommentsActivity && break
done
$A shell input tap 624 350; sleep 8
$A shell dumpsys activity activities | grep topResumedActivity | sed 's/.*\///; s/ .*//'
