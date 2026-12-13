#!/usr/bin/env python3
"""Converts Hugeicons (Stroke Rounded, free, MIT) to Android VectorDrawables for Nezumi's Settings.

Usage:
    python3 -I scripts/hugeicons/generate_icons.py <hugeicons.json> [output-dir]

<hugeicons.json> is the Iconify set, get it from
https://raw.githubusercontent.com/iconify/icon-sets/master/json/hugeicons.json
Output defaults to patches/src/main/resources/zalo/icons. icon-map.json (next to this script) maps the
semantic names used by the extension (ZaloUi.icon) to Hugeicons names; each becomes nezumi_ic_<name>.xml (listed in index.txt).
Colours are written as #FF000000; the extension tints them at runtime. No network access is needed.
"""
import json
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

STROKE_WIDTH = "1.5"  # the one place the stroke width is set; Zalo's own line icons use 1.5 as well
SIZE_DP = 24
VIEWPORT = 24
BLACK = "#FF000000"

INHERITED = {"fill", "stroke", "stroke-width", "stroke-linecap", "stroke-linejoin", "fill-rule"}
KNOWN_OTHER = {"d", "cx", "cy", "r", "clip-rule"}  # clip-rule is meaningless for stroke-only paths


def number(value):
    text = f"{float(value):.4f}".rstrip("0").rstrip(".")
    return text or "0"


def circle_path(cx, cy, r):
    cx, cy, r = float(cx), float(cy), float(r)
    d = number(2 * r)
    return (f"M{number(cx - r)},{number(cy)}a{number(r)},{number(r)} 0 1,0 {d},0"
            f"a{number(r)},{number(r)} 0 1,0 -{d},0Z")


def walk(element, inherited, out):
    attrs = dict(inherited)
    for key, value in element.attrib.items():
        if key in INHERITED:
            attrs[key] = value
        elif key not in KNOWN_OTHER:
            raise SystemExit(f"unsupported attribute {key!r} on <{element.tag}>")
    if element.tag == "g":
        for child in element:
            walk(child, attrs, out)
        return
    if element.tag == "path":
        data = element.attrib["d"]
    elif element.tag == "circle":
        data = circle_path(element.attrib["cx"], element.attrib["cy"], element.attrib["r"])
    else:
        raise SystemExit(f"unsupported element <{element.tag}>")
    out.append((data, attrs))


def paint(attrs, name):
    value = attrs.get(name, "none" if name == "stroke" else "currentColor")  # SVG default fill is black
    if value == "none":
        return None
    if value != "currentColor":
        raise SystemExit(f"unsupported {name} {value!r}")
    return BLACK


def convert(body):
    root = ET.fromstring(f"<svg>{body}</svg>")
    paths = []
    for child in root:
        walk(child, {}, paths)
    lines = [
        '<?xml version="1.0" encoding="utf-8"?>',
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
        f'    android:width="{SIZE_DP}dp"',
        f'    android:height="{SIZE_DP}dp"',
        f'    android:viewportWidth="{VIEWPORT}"',
        f'    android:viewportHeight="{VIEWPORT}">',
    ]
    for data, attrs in paths:
        fill, stroke = paint(attrs, "fill"), paint(attrs, "stroke")
        row = ["    <path", f'        android:pathData="{data}"']
        if fill:
            row.append(f'        android:fillColor="{fill}"')
            if attrs.get("fill-rule") == "evenodd":
                row.append('        android:fillType="evenOdd"')
        if stroke:
            row.append(f'        android:strokeColor="{stroke}"')
            row.append(f'        android:strokeWidth="{STROKE_WIDTH}"')
            row.append(f'        android:strokeLineCap="{attrs.get("stroke-linecap", "butt")}"')
            row.append(f'        android:strokeLineJoin="{attrs.get("stroke-linejoin", "miter")}"')
        if not fill and not stroke:
            raise SystemExit("path with neither fill nor stroke")
        row[-1] += " />"
        lines.extend(row)
    lines.append("</vector>")
    return "\n".join(lines) + "\n"


def main():
    if len(sys.argv) < 2:
        raise SystemExit(__doc__)
    here = Path(__file__).resolve().parent
    source = json.loads(Path(sys.argv[1]).read_text(encoding="utf-8"))
    out_dir = Path(sys.argv[2]) if len(sys.argv) > 2 else here.parents[1] / "patches/src/main/resources/zalo/icons"
    out_dir.mkdir(parents=True, exist_ok=True)
    mapping = json.loads((here / "icon-map.json").read_text(encoding="utf-8"))
    width, height = source.get("width", 24), source.get("height", 24)
    for semantic, hugeicon in mapping.items():
        if not re.fullmatch(r"[a-z0-9_]+", semantic):
            raise SystemExit(f"bad semantic name {semantic!r}")
        icon = source["icons"].get(hugeicon)
        if icon is None:
            raise SystemExit(f"{hugeicon} not in the Iconify set")
        if (icon.get("width", width), icon.get("height", height)) != (24, 24):
            raise SystemExit(f"{hugeicon} is not 24x24")
        (out_dir / f"nezumi_ic_{semantic}.xml").write_text(convert(icon["body"]), encoding="utf-8")
    # The resource patch reads this list: a jar resource folder cannot be listed.
    (out_dir / "index.txt").write_text("".join(f"nezumi_ic_{name}.xml\n" for name in mapping), encoding="utf-8")
    print(f"wrote {len(mapping)} icons to {out_dir}")


if __name__ == "__main__":
    main()
