#!/usr/bin/env python3
"""Makes new-emojis.ttf, the pictures of emojis newer than the phone, from Google's Noto Color Emoji (SIL Open Font License 1.1,
see LICENSE.txt), in the edition for Android's emoji library:
https://github.com/googlefonts/noto-emoji/blob/v2026-09-24-unicode18_0/2D/fonts/NotoColorEmoji-emojicompat.ttf

    python3 make.py NotoColorEmoji-emojicompat.ttf ../../patches/src/main/resources/nogoogle-emoji/new-emojis.ttf

Needs fontTools. It keeps the emojis Android 12L, the oldest Android Gboard runs on, doesn't have: versions 9 (Emoji 15.0) to
13 (Emoji 18.0) of the library's list, or from the version given as a third argument. The phone's own font has the others.
The list is in the font's "meta" table, a FlatBuffer with one entry for each emoji: id (its glyph's code in this font), style,
the Android and the list version it came with, size, and the code points of the emoji itself."""
import struct
import sys

from fontTools import subset
from fontTools.ttLib import TTFont

FIELDS = (("id", 4, "i"), ("style", 6, "b"), ("sdk", 8, "h"), ("added", 10, "h"), ("width", 12, "h"), ("height", 14, "h"))


def read(data):
    num = lambda fmt, at: struct.unpack_from("<" + fmt, data, at)[0]

    def field(table, slot):
        vtable = table - num("i", table)
        return table + num("H", vtable + slot) if slot < num("H", vtable) and num("H", vtable + slot) else None

    root = num("I", 0)
    items = field(root, 6)
    items += num("I", items)
    sha = field(root, 8)
    sha += num("I", sha)
    out = []
    for i in range(num("I", items)):
        at = items + 4 + 4 * i
        table = at + num("I", at)
        item = {n: num(f, field(table, s)) if field(table, s) else 0 for n, s, f in FIELDS}
        points = field(table, 16)
        points += num("I", points)
        item["points"] = [num("I", points + 4 + 4 * j) for j in range(num("I", points))]
        out.append(item)
    return num("i", field(root, 4)), out, data[sha + 4:sha + 4 + num("I", sha)]


def write(version, items, sha):
    """root offset, the two vtables, the root table, the vector of items, the items with their code points, the sha"""
    out = bytearray(b"\0" * 4)
    root_vtable = len(out)
    out += struct.pack("<5H", 10, 16, 4, 8, 12) + b"\0\0"
    root = len(out)
    out += struct.pack("<iiII", root - root_vtable, version, 0, 0)
    struct.pack_into("<I", out, 0, root)
    vtable = len(out)
    # an item: vtable, id, sdk, added, width, height, points, style, padding = 24 bytes
    out += struct.pack("<9H", 18, 24, 4, 20, 8, 10, 12, 14, 16) + b"\0\0"
    vector = len(out)
    struct.pack_into("<I", out, root + 8, vector - (root + 8))
    out += struct.pack("<I", len(items)) + b"\0\0\0\0" * len(items)
    for i, item in enumerate(items):
        at = len(out)
        slot = vector + 4 + 4 * i
        struct.pack_into("<I", out, slot, at - slot)
        out += struct.pack("<iihhhhIb3x", at - vtable, item["id"], item["sdk"], item["added"], item["width"], item["height"], 8, item["style"])
        out += struct.pack("<I%dI" % len(item["points"]), len(item["points"]), *item["points"])
    at = len(out)
    struct.pack_into("<I", out, root + 12, at - (root + 12))
    out += struct.pack("<I", len(sha)) + sha + b"\0"
    return bytes(out)


def main():
    source, target = sys.argv[1:3]
    first = int(sys.argv[3]) if len(sys.argv) > 3 else 9
    font = TTFont(source, recalcTimestamp=False)
    version, items, sha = read(font["meta"].data["Emji"])
    items = [i for i in items if i["added"] >= first]
    font["meta"].data["Emji"] = write(version, items, sha)
    assert read(font["meta"].data["Emji"]) == (version, items, sha)
    options = subset.Options()
    options.drop_tables += ["GSUB"]
    options.passthrough_tables = True
    options.name_IDs = ["*"]
    tool = subset.Subsetter(options)
    tool.populate(unicodes=[i["id"] for i in items])
    tool.subset(font)
    font.save(target)
    print(len(items), "emojis, list version", version)


main()
