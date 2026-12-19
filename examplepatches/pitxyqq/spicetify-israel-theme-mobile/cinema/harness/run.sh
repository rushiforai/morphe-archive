#!/usr/bin/env bash
# Runs the patched stand-in on the connected emulator, films it, and checks that the bass was heard.
set -uo pipefail
cd "$(dirname "$0")/../build"
mkdir -p shots
app=com.spotify.music
home="$app/.SpotifyMainActivity"
log=shots/logcat.txt
# No single step may hang the run.
adb() { timeout 60 "$(type -P adb)" "$@"; }

# Software rendering can't keep up with a phone's full resolution, and then the sound stutters too.
adb shell wm size 480x1066
adb shell wm density 186
adb shell svc wifi disable
# The emulator's own slow system apps would cover the screenshots; the log still tells what froze.
adb shell settings put global hide_error_dialogs 1
sleep 60 # let the freshly booted system settle

adb install -r -g harness-patched.apk || exit 1
adb shell setprop log.tag.IsraelCinema DEBUG
adb logcat -c
"$(type -P adb)" logcat > "$log" &
logger=$!

read -r width height < <(adb shell wm size | grep -oE '[0-9]+x[0-9]+' | tail -1 | tr x ' ')
shot() { adb exec-out screencap -p > "shots/$1.png"; }

volume() { adb shell cmd media_session volume --stream 3 --set "$1" > /dev/null; }
heard() { grep -c 'IsraelCinema: hit level' "$log"; }

# The film holds the opening titles, the beat, its break at 22 s and the drop at 27 s.
adb shell "screenrecord --time-limit 40 --bit-rate 8000000 /sdcard/run.mp4" &
film=$!
sleep 1
adb shell am start -n "$home"
sleep 8; shot 1-home
wait $film
adb pull /sdcard/run.mp4 shots/run.mp4
ffmpeg -v error -i shots/run.mp4 -vf "fps=5,scale=180:-1,tile=20x10" -frames:v 1 shots/film.png
adb shell input tap $((width - 12)) $((height * 425 / 1000))
sleep 4; shot 3-hub
adb shell input swipe $((width / 2)) $((height * 80 / 100)) $((width / 2)) $((height * 35 / 100)) 1200
sleep 3; shot 4-hub-controls
adb shell input keyevent KEYCODE_BACK
middle=$(heard)
echo "$middle hits at the default volume"
# Pick gold in the Hub, as a person would: it restarts the app. A slow emulator can lose a tap, so try twice.
picked=0
for try in 1 2; do
    sleep 4 # the Hub closes
    adb shell input tap $((width - 12)) $((height * 425 / 1000))
    sleep 6
    adb shell input tap $((width / 2)) $((height * 82 / 100))
    sleep 12
    picked=$(grep -c 'IsraelCinema: Colors: gold' "$log")
    [ "$picked" -gt 0 ] && break
    echo "Picking gold took another try"
    adb shell input keyevent KEYCODE_BACK
done
shot 6-picked
for palette in gold ivory front; do
    adb shell am force-stop "$app"
    if [ "$palette" = front ]; then choice="--es prepare blue --ez behind false"; else choice="--es prepare $palette"; fi
    adb shell am start -n "$home" $choice
    sleep 3
    if [ "$palette" = gold ]; then volume 15; else volume 2; fi
    adb shell am start -n "$home"
    sleep 8; shot "5-$palette"
    sleep 12
    echo "$(heard) hits in all after $palette"
done

alive=yes
adb get-state || alive=
kill $logger 2> /dev/null
grep -E 'Harness|IsraelCinema|AndroidRuntime' "$log" | tail -60
hits=$(grep -c 'IsraelCinema: hit level' "$log")
drops=$(grep -c 'IsraelCinema: hit level.*drop' "$log")
echo "$hits hits heard, $drops drops"
if [ -z "$alive" ]; then echo "The emulator is gone"; exit 1; fi
if grep -A3 'FATAL EXCEPTION' "$log" | grep -q "$app"; then echo "The app crashed"; exit 1; fi
if grep -q "ANR in $app" "$log"; then echo "The app stopped responding"; exit 1; fi
if grep -qE 'W IsraelCinema' "$log"; then echo "Israel Cinema logged a problem"; exit 1; fi
# Every colour hook must have worked: see-through pages, a solid icon, no scrim, then solid pages with the star in front.
colours() { grep -q "Harness.*$1" "$log" || { echo "Wrong colours: no $1"; exit 1; }; }
colours 'page=01040a18 default=01040a18 gray=01040a18 view=01040a18 card=400e1d3d accent=ff3d7bff surface=400e1d3d icon=ff040a18 scrim=0.0'
colours 'page=01110c03 .* accent=ffe8b923'
colours 'page=01100f0d .* accent=ffe6dcc4'
colours 'page=ff040a18 .* card=ff0e1d3d .* icon=ff040a18 scrim=0.6'
if [ "$picked" -ne 1 ]; then echo "Picking gold in the Hub did nothing"; exit 1; fi
if [ "$hits" -lt 20 ]; then echo "Too few hits"; exit 1; fi
