#!/usr/bin/env python3
"""Writes the value resources of the Cast libraries into one values file for the resource patch.

Morphe merges extension code but not library resources, so castResourcesPatch adds these to the
patched app. Only simple values are kept (string, dimen, color, integer, bool, fraction), default
locale only, and only when the value is a literal or a reference to another kept value.

Usage: extract_library_values.py OUTPUT.xml LIBRARY.aar...
"""
import re
import sys
import zipfile
import xml.etree.ElementTree as ET

KEPT = {"string", "dimen", "color", "integer", "bool", "fraction"}
REF = re.compile(r"^@(?:\+)?(\w+)/([\w.]+)$")


def main(output, aars):
    items = {}  # (type, name) -> element
    for aar in aars:
        with zipfile.ZipFile(aar) as z:
            if "res/values/values.xml" not in z.namelist():
                continue
            root = ET.fromstring(z.read("res/values/values.xml"))
        for element in root:
            tag = element.tag
            if tag == "item":
                tag = element.get("type")
            if tag not in KEPT or element.get("name") is None:
                continue
            items.setdefault((tag, element.get("name")), element)

    # Drop values that reference something not kept (attributes, drawables, ...), repeatedly.
    changed = True
    while changed:
        changed = False
        for key, element in list(items.items()):
            text = (element.text or "").strip()
            if text.startswith("?"):
                del items[key]
                changed = True
                continue
            match = REF.match(text)
            if match and (match.group(1), match.group(2)) not in items:
                del items[key]
                changed = True

    out = ET.Element("resources")
    for (tag, name), element in sorted(items.items()):
        copy = ET.SubElement(out, element.tag if element.tag != "item" else "item", dict(element.attrib))
        # Inline markup such as <xliff:g> only annotates translations; aapt keeps just its text.
        copy.text = "".join(element.itertext())
    ET.indent(out)
    ET.ElementTree(out).write(output, encoding="utf-8", xml_declaration=True)
    print(f"{len(items)} values written to {output}")


if __name__ == "__main__":
    if len(sys.argv) < 3:
        sys.exit(__doc__)
    main(sys.argv[1], sys.argv[2:])
