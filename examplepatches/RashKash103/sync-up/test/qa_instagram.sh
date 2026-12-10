#!/bin/sh
# Opens each Instagram post in a patched build and says what Sync drew.
#
# Usage: test/qa_instagram.sh <shortcode> [<shortcode> ...]
#
# A mirrored post has three shapes and they fail differently, which is why this exists: a
# picture, a video, and a carousel, and only reading one of each tells you nothing about the
# other two. Half of what Instagram actually serves is video. Harvest a varied set from the
# instance itself — ask it for an account and read the shortcodes out of the grid — rather
# than guessing which posts are which.
#
# "LINK STRIP" is the failure that matters: Sync took the post for a website that happens to
# carry a picture, and drew the whole proxied address underneath it.
PKG=${PKG:-com.laurencedawson.reddit_sync.testing}
for sc in "$@"; do
  adb shell am force-stop $PKG >/dev/null 2>&1
  sleep 1
  adb shell am start -a android.intent.action.VIEW -d "https://www.instagram.com/p/$sc/" \
      -n $PKG/com.laurencedawson.reddit_sync.ui.activities.IntentActivity >/dev/null 2>&1
  sleep 13
  # The previous dump is left behind when uiautomator refuses, so it goes first.
  adb shell rm -f /sdcard/ui.xml >/dev/null 2>&1
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  X=$(adb shell cat /sdcard/ui.xml 2>/dev/null)
  case "$X" in
    *"mediaproxy"*) VERDICT="LINK STRIP — taken for a website";;
    *"could not be shown"*) VERDICT="error post";;
    *"<hierarchy"*) VERDICT="drew without a strip";;
    *) VERDICT="no dump";;
  esac
  printf "%-14s %s\n" "$sc" "$VERDICT"
done
