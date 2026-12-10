#!/usr/bin/env bash
# Drives one recording through every way of moving between screens, and keeps the evidence.
#
#   test/device/recording_across_screens.sh <package> <name planted as the username> <out dir>
#
# Needs a device or emulator with a patched build installed, signed out or in, with the given
# name planted as the stored username (`username` in the app-wide settings file) so that there
# is something to see hidden, `sync_up_record_screen` on, and notifications already allowed.
# It does not sign in, plant, or install anything itself.
#
# Every step writes, under <out dir>:
#   steps.tsv           the step, the device time it was taken, and the activity in front
#   <n>-<step>.png      a screenshot
#   <n>-<step>.txt      the text on the screen, from uiautomator
# and after each of the two recordings, its files, pulled from the app's own folder into
# recording-a/ and recording-b/.
#
# test/device/check_recording_evidence.py reads that folder and says what held.
set -u
PKG="$1"
NAME="$2"
OUT="$3"
mkdir -p "$OUT"
: > "$OUT/steps.tsv"
STEP=0
PART=before

say() { printf '%s\n' "$*" >&2; }

# The words on the screen, one node a line, or nothing where uiautomator would not dump.
screen_text() {
    adb shell rm -f /sdcard/ui.xml >/dev/null 2>&1
    timeout 30 adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
    adb shell cat /sdcard/ui.xml 2>/dev/null | grep -q '<hierarchy' || return 0
    adb shell cat /sdcard/ui.xml | grep -o '<node [^>]*>' |
        sed -nE 's/.*text="([^"]+)".*bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]".*/\1|\2 \3 \4 \5/p'
}

# Taps the first node whose text starts with these words.
tap_text() {
    local line
    line=$(screen_text | grep -m1 "^$1")
    if [ -z "$line" ]; then
        say "no '$1' on the screen"
        return 1
    fi
    local b
    b=$(printf '%s' "$line" | sed -E 's/.*\|//')
    set -- $b
    adb shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
}

hold_text() {
    local line b
    line=$(screen_text | grep -m1 "^$1")
    [ -n "$line" ] || { say "no '$1' to hold"; return 1; }
    b=$(printf '%s' "$line" | sed -E 's/.*\|//')
    set -- $b
    local x=$(( ($1 + $3) / 2 )) y=$(( ($2 + $4) / 2 ))
    adb shell input swipe $x $y $x $y 900
}

in_front() {
    adb shell dumpsys activity activities | grep -m1 topResumedActivity |
        sed -E 's/.* ([^ ]+\/[^ ]+) (t[0-9]+)\}.*/\1 \2/'
}

note() {
    STEP=$((STEP + 1))
    local name="$1"
    local at front
    at=$(adb shell "date '+%m-%d %H:%M:%S'" | tr -d '\r')
    front=$(in_front)
    adb shell screencap -p /sdcard/step.png
    adb pull /sdcard/step.png "$OUT/$(printf %02d $STEP)-$name.png" >/dev/null
    screen_text > "$OUT/$(printf %02d $STEP)-$name.txt"
    printf '%s\t%s\t%s\t%s\n' "$name" "$at" "$front" "$PART" >> "$OUT/steps.tsv"
    say "$STEP $name: $front"
}

launch() {
    adb shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1
}

# Opens Recents, keeps a picture of the cards, and presses Recents again, which is Android's own
# switch to the task used before. Tapping a card by position was tried first and is not
# reliable: which side the previous task sits on changed from one opening to the next.
recents_back() {
    adb shell input keyevent KEYCODE_APP_SWITCH; sleep 3
    note "$1-cards"
    adb shell input keyevent KEYCODE_APP_SWITCH; sleep 6
}

record_screen() {
    adb shell am start -f 0x18080000 \
        -n "$PKG/com.laurencedawson.reddit_sync.ui.activities.PreferencesActivity" \
        --ei mode 8300 >/dev/null
    sleep 6
}

adb shell input keyevent KEYCODE_WAKEUP
adb shell wm dismiss-keyguard
# A recording left unfinished by an earlier run would be offered as the app starts, and its
# sheet would sit over everything this does.
adb shell run-as "$PKG" rm -f files/sync_up_recording.properties
adb shell am force-stop "$PKG"
adb shell rm -rf "/sdcard/Android/data/$PKG/files/sync_up_report"
# Recents empty of every other task, so that "the task used before" is only ever one of these.
# Through Recents' own Clear all: `am stack remove` silently leaves some tasks behind, measured
# with a system Settings task that then sat between two of the app's and was switched to.
adb shell input keyevent KEYCODE_HOME; sleep 2
adb shell input keyevent KEYCODE_APP_SWITCH; sleep 3
for _ in 1 2 3 4 5 6 7 8; do adb shell input swipe 200 1200 1000 1200 200; sleep 0.5; done
sleep 1
tap_text "Clear all" || adb shell input keyevent KEYCODE_HOME
sleep 3

# 0. A profile opened before recording, then left: Recents keeps a picture of it, name and all.
adb shell am start -a android.intent.action.VIEW -d "https://www.reddit.com/user/$NAME" \
    -n "$PKG/com.laurencedawson.reddit_sync.ui.activities.IntentActivity" >/dev/null
sleep 10
note profile-before
adb shell input keyevent KEYCODE_HOME; sleep 3

# The feed, as the app opens.
launch; sleep 8
note feed-before

# Two recordings, because a video stops at 10 MB and the whole of this runs longer than one
# holds: measured, the video reached its cap two minutes in and the last three steps were in
# the log but not on the screen. The first covers moving about inside the app; the second
# leaving it.
start_recording() {
    record_screen
    tap_text "Start recording"; sleep 4
    tap_text "Share screen"; sleep 4
    note "$1"
}

stop_recording() {
    record_screen
    tap_text "Stop recording"; sleep 10
    note "$1"
    # Kept for the evidence, then thrown away, so the next recording is its own.
    adb pull "/sdcard/Android/data/$PKG/files/sync_up_report" "$OUT/recording-$PART" >/dev/null
    tap_text "Throw it away" || true
    sleep 3
    adb shell input keyevent KEYCODE_BACK; sleep 2
}

PART=a
start_recording recording-started
adb shell input keyevent KEYCODE_BACK; sleep 4
note back-to-feed

# 1. Search, which opens a screen of its own in the same task.
tap_text "Explore"; sleep 3
tap_text "Search..."; sleep 2
adb shell input text "$NAME"; sleep 4
note search-typed
adb shell input keyevent KEYCODE_ENTER; sleep 8
note search-results

# 2. Back, to the screen it was opened from.
adb shell input keyevent KEYCODE_BACK; sleep 4
note back-from-search

# 3. A subreddit held in the search panel, which opens in a task of its own.
tap_text "Explore"; sleep 3
hold_text "Art"; sleep 8
note held-subreddit

# 4. Recents, and the switch to the task used before.
recents_back recents-1
note recents-1-landed

# 5. And Recents again.
recents_back recents-2
note recents-2-landed

stop_recording stopped-a

PART=b
start_recording recording-started-b

# 6. Home, then another screen of the app: the profile, from a link.
adb shell input keyevent KEYCODE_HOME; sleep 3
note home
adb shell am start -a android.intent.action.VIEW -d "https://www.reddit.com/user/$NAME" \
    -n "$PKG/com.laurencedawson.reddit_sync.ui.activities.IntentActivity" >/dev/null
sleep 10
note profile-from-home

# 7. Home, then the same app again from its icon.
adb shell input keyevent KEYCODE_HOME; sleep 3
launch; sleep 6
note icon-from-home

# 8. Home, another app altogether, and back through Recents.
adb shell input keyevent KEYCODE_HOME; sleep 2
adb shell am start -a android.settings.SETTINGS >/dev/null; sleep 6
note other-app
recents_back recents-3
note recents-3-landed

stop_recording stopped-b
say "done: $OUT"
