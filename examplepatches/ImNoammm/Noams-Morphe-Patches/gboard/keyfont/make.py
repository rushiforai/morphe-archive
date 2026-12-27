#!/usr/bin/env python3
"""Makes letters.ttf, the font of the original's keys and pages, from Google Sans (SIL Open Font License 1.1, see LICENSE.txt),
version 14.000: https://github.com/google/fonts/blob/main/ofl/googlesans/GoogleSans%5BGRAD%2Copsz%2Cwght%5D.ttf

    python3 make.py "GoogleSans[GRAD,opsz,wght].ttf" letters.ttf

Needs fontTools. It keeps the scripts the original's font has (Latin, Greek, Cyrillic and Hebrew; the phone's own fonts have the
others), its cut for small text and every weight."""
import io
import sys

from fontTools import subset
from fontTools.ttLib import TTFont
from fontTools.varLib import instancer

SCRIPTS = ((0x20, 0x52F), (0x590, 0x5FF), (0x1E00, 0x27BF), (0xFB00, 0xFB06), (0xFB1D, 0xFB4F))


def main():
    source, target = sys.argv[1:3]
    font = TTFont(source, recalcTimestamp=False)
    options = subset.Options()
    options.hinting = False
    options.notdef_outline = True
    cut = subset.Subsetter(options)
    cut.populate(unicodes=[c for first, last in SCRIPTS for c in range(first, last + 1)])
    cut.subset(font)
    data = io.BytesIO()
    font.save(data)
    font = instancer.instantiateVariableFont(TTFont(data, recalcTimestamp=False), {"opsz": 17, "GRAD": 0})
    font.save(target)
    print(len(font.getBestCmap()), "characters")


main()
