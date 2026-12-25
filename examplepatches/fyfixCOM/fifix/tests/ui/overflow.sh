#!/bin/sh
# Fails when a text is cut off on a narrow phone, in any language Fifix ships (see CONTRIBUTING.md, "Seeing the UI").
# A translation can be half as long as the English again, so the pages are drawn at 360 px wide, one language at a
# time, and every text wider than its box is reported. Needs the UI preview: sh tests/ui/setup.sh first.
#   sh tests/ui/overflow.sh              # every page, every language (slow: about 130 pages each)
#   sh tests/ui/overflow.sh de ru        # just these languages
#   WIDTH=412 sh tests/ui/overflow.sh de # another width
set -e
cd "$(dirname "$0")/../.."
LANGS="$*"
[ -n "$LANGS" ] || LANGS=$(cat patches/src/main/resources/fifix/i18n/index.txt)
for lang in $LANGS; do
    printf '== %s\n' "$lang"
    WIDTH="${WIDTH:-360}" CLIP=1 STRICT=1 node tests/ui/shot.cjs --languages "$lang"
done
echo "OK: no cut text at ${WIDTH:-360} px in: $(echo $LANGS)"
