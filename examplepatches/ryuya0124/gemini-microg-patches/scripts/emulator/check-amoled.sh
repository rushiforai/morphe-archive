#!/usr/bin/env bash
# Compare dark-mode OFF / ON / OFF captures from the AVDs in docs/testing/amoled.md.
set -euo pipefail
[[ $# == 4 ]] || { echo "Usage: $0 google|gemini before.png enabled.png restored.png" >&2; exit 2; }
case "$1" in
  google)
    size=900x1800
    samples=4
    # Home background, tab strip, system navigation area and search box.
    points='%[hex:p{16,211}] %[hex:p{8,1620}] %[hex:p{8,1760}] %[hex:p{144,418}]'
    ;;
  gemini)
    size=720x1440
    samples=2
    # New chat background and input field.
    points='%[hex:p{8,470}] %[hex:p{310,1280}]'
    ;;
  *) exit 2 ;;
esac
sample() {
  magick "$1" -alpha off -depth 8 -format "%wx%h $points" info:
}
before_pixels=$(sample "$2")
enabled_pixels=$(sample "$3")
restored_pixels=$(sample "$4")
echo "$1: $before_pixels -> $enabled_pixels -> $restored_pixels"
read -r -a before <<< "$before_pixels"
read -r -a enabled <<< "$enabled_pixels"
[[ ${before[0]} == "$size" && ${enabled[0]} == "$size" && $restored_pixels == "$before_pixels" ]] || exit 1
(( ${#before[@]} == samples + 1 && ${#enabled[@]} == samples + 1 )) || exit 1
for ((i=1; i<samples; i++)); do
  [[ ${before[i]} != 000000 && ${enabled[i]} == 000000 ]] || exit 1
done
[[ ${before[samples]} != 000000 && ${enabled[samples]} == "${before[samples]}" ]] || exit 1
