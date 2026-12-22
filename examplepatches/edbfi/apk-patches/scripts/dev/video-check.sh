#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# Play a clip that alternates between red and blue. Passes once the screen has shown both and SurfaceFlinger survived.
# Checks the guest unless ANDROID_SERIAL names another device.
set -euo pipefail

serial=${ANDROID_SERIAL:-127.0.0.1:5601}
player=com.android.gallery3d
clip=/sdcard/Movies/edbfi-video-check-$$.mp4
root=$(mktemp -d)
pushed=0 played=0 changed=0 confirmations=

on() { adb -s "$serial" shell "$@" | tr -d '\r'; }

cleanup() {
    if (( played )); then on am force-stop "$player" || true; fi
    if (( changed )); then
        # Android's settings are gone for a while after SurfaceFlinger crashes.
        for _ in $(seq 15); do
            on settings get secure immersive_mode_confirmations >/dev/null 2>&1 && break
            sleep 2
        done
        if [[ $confirmations == null ]]; then on settings delete secure immersive_mode_confirmations >/dev/null
        else on "settings put secure immersive_mode_confirmations '$confirmations'"; fi ||
            echo "Could not restore immersive_mode_confirmations to '$confirmations'." >&2
    fi
    if (( pushed )); then on rm -f "$clip" || true; fi
    rm -rf "$root"
}
trap cleanup EXIT

# The color at the right of the screen, where a half-fixed driver garbles it: red, blue or other.
color() {
    adb -s "$serial" exec-out screencap -p > "$root/screen.png" || return 0
    ffmpeg -loglevel error -y -i "$root/screen.png" -vf crop=iw/5:ih/10:iw*4/5,scale=1:1 -f rawvideo -pix_fmt rgb24 \
        "$root/color" 2>/dev/null || return 0
    read -r red green blue < <(od -An -tu1 "$root/color") || return 0
    if (( green > 80 )); then echo other
    elif (( red > 180 && blue < 80 )); then echo red
    elif (( blue > 180 && red < 80 )); then echo blue
    else echo other; fi
}

# 720 pixels wide: not a multiple of 512, so an unfixed AMD driver rejects it.
ffmpeg -loglevel error -y -f lavfi \
    -i "color=red:size=720x1280:rate=30:duration=30,drawbox=color=blue:thickness=fill:enable='lt(mod(t,2),1)'" \
    -c:v libx264 -preset ultrafast -pix_fmt yuv420p "$root/clip.mp4"
pushed=1
adb -s "$serial" push "$root/clip.mp4" "$clip" > "$root/push" 2>&1 || { cat "$root/push" >&2; exit 1; }
confirmations=$(on settings get secure immersive_mode_confirmations)
changed=1
on settings put secure immersive_mode_confirmations confirmed
before=$(on pidof surfaceflinger)
played=1
on am start -W -a android.intent.action.VIEW -t video/mp4 -d "file://$clip" -n "$player/.app.MovieActivity" \
    > "$root/start" 2>&1 || true
grep -q 'Status: ok' "$root/start" || { echo "The player didn't open." >&2; cat "$root/start" >&2; exit 1; }

seen=
for _ in $(seq 20); do
    seen+=" $(color)"
    if [[ $(on pidof surfaceflinger || true) != "$before" ]]; then
        echo "SurfaceFlinger restarted during playback." >&2
        exit 1
    fi
    if [[ $seen == *red* && $seen == *blue* ]]; then
        echo "Video plays on $serial."
        exit 0
    fi
    sleep 0.4
done
echo "The video's red and blue never both showed. Saw:$seen" >&2
exit 1
