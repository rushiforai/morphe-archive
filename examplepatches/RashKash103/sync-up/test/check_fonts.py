# /// script
# requires-python = ">=3.11"
# ///
"""Checks that the Fonts patch and its extension agree about every family.

Usage: uv run test/check_fonts.py

A family is kept as a number worked out from its place in a list, and that list is written twice:
`Fonts.FAMILIES` in the extension, which draws a kept number, and `IDS` in the patch, which writes
the number a view's font list keeps. If the two ever differ, a reader's choice is drawn as another
font with nothing failing anywhere, so this reads both and fails where they disagree. It also
checks that every family the app loads from its own files is bundled with its license, and that
the two pickers name only families that exist.
"""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FONTS = ROOT / "extensions/syncforreddit/src/main/java/app/morphe/extension/syncforreddit/ui/fonts"
PATCH = ROOT / ("patches/src/main/kotlin/app/morphe/patches/reddit/customclients/sync/"
                "syncforreddit/ui/fonts/FontsPatch.kt")
BUNDLED = ROOT / "patches/src/main/resources/sync_up_fonts"

# Families drawn from Sync's own files or the system's, so never bundled.
NOT_BUNDLED = {"system", "roboto", "google_sans", "roboto_slab", "roboto_condensed", "roboto_mono"}


def strings_in(text, start, end="}"):
    block = text[text.index(start):]
    block = block[:block.index(end)]
    return re.findall(r'"([a-z_]+)"', block)


def main():
    problems = []
    extension = strings_in((FONTS / "Fonts.java").read_text(), "static final String[] FAMILIES")
    patch = PATCH.read_text()
    ids = strings_in(patch, "private val IDS", ")\n")
    order = re.findall(r'^\s*"([a-z_]+)" to "', patch[patch.index("private val ORDER"):], re.M)
    picker = re.findall(r'\{"([a-z_]+)", "',
                        (FONTS / "FontPicker.java").read_text().split("FAMILIES = {", 1)[1])

    if ids != extension:
        problems.append(f"the patch's IDS and the extension's FAMILIES differ:\n  {ids}\n  {extension}")
    if sorted(order) != sorted(ids):
        problems.append("the patch's ORDER does not name every family exactly once")
    unknown = [key for key in picker if key != "sync" and key not in ids]
    if unknown:
        problems.append(f"FontPicker names families that do not exist: {unknown}")
    for key in ids:
        if key in NOT_BUNDLED:
            continue
        for name in (f"{key}.ttf", f"{key}-OFL.txt"):
            if not (BUNDLED / name).exists():
                problems.append(f"{name} is not bundled")

    if problems:
        print("\n".join(problems))
        sys.exit(1)
    print(f"ok: {len(ids)} families, the same in the patch and the extension")


main()
