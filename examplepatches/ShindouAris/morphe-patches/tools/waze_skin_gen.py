#!/usr/bin/env python3
"""Lists the map colours the Waze Mod changes in Waze's lua skins, for the Morphe patch.

  python tools/waze_skin_gen.py <stock_decode> <modded_decode> <out_skin_colors.txt>

Both are APKEditor decodes. For the day, night, editor day and editor night skins (assets/res/skins/default/skin_values.<variant>.lua) every
`name = rgb(...)`/`rgba(...)` line of the Palette whose value the Mod changes is written as

  [night]
  map_background rgb(0x000000)

The patch rewrites those lines in Waze's own lua at patch time instead of shipping the Mod's copies of the files.
Compare each file separately. The 5.30 experiment skins have their own palettes.
"""
import os
import re
import sys

PAT = re.compile(r"^([ \t]*)([A-Za-z_][A-Za-z_0-9]*)([ \t]*=[ \t]*)(rgba?\([^)]*\))", re.M)
VARIANTS = ("day", "night", "editor.day", "editor.night")
DIRS = ("", "experiment/")


def skin(decode, directory, variant):
    path = os.path.join(decode, "root", "assets", "res", "skins", "default", directory, "skin_values.%s.lua" % variant)
    return open(path, encoding="utf-8").read()


def main():
    stock, mod, out = sys.argv[1:4]
    lines = []
    for directory in DIRS:
        for v in VARIANTS:
            original = skin(stock, directory, v)
            edited = skin(mod, directory, v)
            if PAT.sub("", original) != PAT.sub("", edited):
                raise ValueError(f"Unexpected non-colour change in {directory}{v}")
            changed = []
            for old, new in zip(PAT.finditer(original), PAT.finditer(edited), strict=True):
                if old[0] == new[0]:
                    continue
                key = old[2]
                if old[0][:-len(old[4])] != new[0][:-len(new[4])] or sum(m[2] == key for m in PAT.finditer(original)) != 1:
                    raise ValueError(f"Ambiguous colour {key}")
                changed.append((key, new[4]))
            lines.append(f"[{directory}{v}]")
            lines += ["%s %s" % kv for kv in changed]
            print(directory + v, len(changed), "colours")
    with open(out, "w", encoding="utf-8", newline="\n") as w:
        w.write("\n".join(lines) + "\n")


if __name__ == "__main__":
    main()
