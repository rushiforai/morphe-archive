# /// script
# requires-python = ">=3.11"
# dependencies = ["fonttools>=4.50"]
# ///
"""Makes each bundled font take the room Sync's own Roboto does.

Usage: uv run .github/scripts/normalize_fonts.py

Most of Sync's text is drawn in Roboto Regular, so that is what each font is matched to, in three
ways, none of which touches a glyph's shape:

- Size. A font reads as large by how tall its lowercase letters are and how wide its words run, so
  the units per em are set to bring the two together, as a geometric mean, to Roboto's. A wide
  font comes out a little shorter rather than wrapping every line sooner.
- Line height. The ascender, descender, and line gap (hhea, OS/2 typo, and OS/2 win alike) are
  set to Roboto's, so lines are as far apart as in Sync's own font. A font declaring taller lines
  spaced every paragraph out.
- Padding. Android pads the top and bottom of every text view by the font's tallest and lowest
  glyph, read from the head table's box. A font covering many scripts reaches far below the
  baseline (Playpen Sans to 0.67 em, against Roboto's 0.27), so its box is trimmed to Roboto's.
  Glyphs still draw in full; the box only decides the padding.

Each is read from the font as it is, so running it again changes nothing.

The fonts are under the SIL Open Font License, which lets a modified font keep its name only
where that name is not a Reserved Font Name. A font whose license reserves its name (Lora) is left
exactly as it was published.
"""
import re
from pathlib import Path

from fontTools.ttLib import TTFont
from fontTools.varLib import instancer

FONTS = Path(__file__).parents[2] / "patches/src/main/resources/sync_up_fonts"
PANGRAM = "the quick brown fox jumps over the lazy dog"

# Roboto Regular, as Sync bundles it, per em.
X_HEIGHT = 0.5283
WIDTH = 19.490
ASCENT = 0.9277
DESCENT = -0.2441
TOP = 1.0562
BOTTOM = -0.2710
WIN_ASCENT = 0.9502
WIN_DESCENT = 0.25

# Axes besides the weight that the app draws a family with. Matches Fonts.moreAxes.
MORE_AXES = {"shantellsans": {"INFM": 100, "BNCE": 100}}


def regular(path):
    """The font as the app draws it at its regular weight."""
    font = TTFont(path)
    if "fvar" not in font:
        return font
    axes = {axis.axisTag: axis for axis in font["fvar"].axes}
    location = {tag: axis.defaultValue for tag, axis in axes.items()}
    if "wght" in axes:
        location["wght"] = min(max(400, axes["wght"].minValue), axes["wght"].maxValue)
    location.update(MORE_AXES.get(path.stem, {}))
    return instancer.instantiateVariableFont(font, location)


# Fonts whose name may only be used for the font as published, though their license reserves
# none: Google Sans Flex's TRADEMARKS.md ties the name to the original font software.
AS_PUBLISHED = {"googlesansflex"}


def reserved(path, font):
    if path.stem in AS_PUBLISHED:
        return True
    family = (font["name"].getDebugName(1) or "").strip().lower()
    license = path.with_name(path.stem + "-OFL.txt").read_text(encoding="utf-8")
    names = re.findall(r'Reserved Font Names?\s*["“]([^"”]+)', license)
    return any(name.strip().lower() == family for name in names)


def main():
    for path in sorted(FONTS.glob("*.ttf")):
        font = TTFont(path, recalcBBoxes=False)
        if reserved(path, font):
            print(f"{path.name}: its name is reserved, so it is left as published")
            continue
        upm = font["head"].unitsPerEm
        drawn = regular(path)
        cmap = drawn.getBestCmap()
        x_height = drawn["OS/2"].sxHeight / upm
        width = sum(drawn["hmtx"][cmap[ord(c)]][0] for c in PANGRAM) / upm
        ratio = ((x_height / X_HEIGHT) * (width / WIDTH)) ** 0.5
        units = round(upm * ratio) if abs(ratio - 1) > 0.003 else upm

        head, hhea, os2 = font["head"], font["hhea"], font["OS/2"]
        head.unitsPerEm = units
        hhea.ascent = os2.sTypoAscender = round(ASCENT * units)
        hhea.descent = os2.sTypoDescender = round(DESCENT * units)
        hhea.lineGap = os2.sTypoLineGap = 0
        os2.usWinAscent = round(WIN_ASCENT * units)
        os2.usWinDescent = round(WIN_DESCENT * units)
        head.yMax = min(head.yMax, round(TOP * units))
        head.yMin = max(head.yMin, round(BOTTOM * units))
        font.save(path)
        print(f"{path.name}: units per em {upm} -> {units}; x-height "
              f"{x_height / ratio / X_HEIGHT:.3f} and width {width / ratio / WIDTH:.3f} of Roboto's")


main()
