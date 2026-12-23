# /// script
# requires-python = ">=3.11"
# ///
"""Turns the icon sets offered by `Icon sets` into Android vector templates.

Usage: uv run .github/scripts/build_icon_sets.py <folder of unpacked npm packages>

Each set is read from its npm package, unpacked under the folder given in a directory named
after the package with `@` and `/` written as `_` (so `@tabler/icons` is `_tabler_icons`), as
`curl -sL "$(npm view <package> dist.tarball)" | tar xz` lays it out. The packages are
`@tabler/icons`, `lucide-static`, `@phosphor-icons/core`, `@material-symbols/svg-400`,
`@mdi/svg`, `heroicons`, `@fluentui/svg-icons`, `bootstrap-icons`, and `iconoir`. For every icon Sync uses, the outline and, where the set has
one, the filled version are written to `patches/src/main/resources/icon_sets/<set>/` as a
`<vector>` whose color is `@COLOR@`, which the patch replaces with the color of the icon it
stands in for. Each set's license is copied beside its icons.

Only what the chosen icons use is converted: paths, and Lucide's circles, rectangles, lines,
polylines, and polygons, with even-odd fills. A file using anything else fails the run rather
than being drawn wrongly.
"""

import json
import re
import shutil
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "patches/src/main/resources/icon_sets"

# Where each package keeps its license, or the text where it ships none.
LICENSES = {
    "tabler": "_tabler_icons/package/LICENSE",
    "lucide": "lucide-static/package/LICENSE",
    "phosphor": "_phosphor-icons_core/package/LICENSE",
    "material": "_material-symbols_svg-400/package/LICENSE",
    "mdi": "mdi/package/LICENSE",
    "heroicons": "heroicons/package/LICENSE",
    "bootstrap": "bootstrap-icons/package/LICENSE",
    "iconoir": "iconoir/package/LICENSE",
}
FLUENT_LICENSE = """MIT License

Copyright (c) 2020 Microsoft Corporation

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
"""

SVG = "{http://www.w3.org/2000/svg}"
PAINT = ("fill", "stroke", "stroke-width", "stroke-linecap", "stroke-linejoin", "fill-rule")


def num(value):
    return float(re.sub(r"[a-z%]+$", "", value or "0"))


def fmt(value):
    return ("%.3f" % value).rstrip("0").rstrip(".")


def style(element, inherited):
    """The paint this element is drawn with: its own, else its parent's, else SVG's defaults."""
    paint = dict(inherited)
    for key in PAINT:
        if element.get(key) is not None:
            paint[key] = element.get(key)
    for part in (element.get("style") or "").split(";"):
        if ":" in part:
            key, value = (p.strip() for p in part.split(":", 1))
            if key in PAINT:
                paint[key] = value
    return paint


def shape(element):
    """The element as path data."""
    tag = element.tag.replace(SVG, "")
    g = element.get
    if tag == "path":
        return g("d")
    if tag == "circle":
        cx, cy, r = num(g("cx")), num(g("cy")), num(g("r"))
        return (f"M{fmt(cx - r)},{fmt(cy)}a{fmt(r)},{fmt(r)} 0 1,0 {fmt(2 * r)},0"
                f"a{fmt(r)},{fmt(r)} 0 1,0 {fmt(-2 * r)},0Z")
    if tag == "ellipse":
        cx, cy, rx, ry = num(g("cx")), num(g("cy")), num(g("rx")), num(g("ry"))
        return (f"M{fmt(cx - rx)},{fmt(cy)}a{fmt(rx)},{fmt(ry)} 0 1,0 {fmt(2 * rx)},0"
                f"a{fmt(rx)},{fmt(ry)} 0 1,0 {fmt(-2 * rx)},0Z")
    if tag == "rect":
        x, y, w, h = num(g("x")), num(g("y")), num(g("width")), num(g("height"))
        rx = num(g("rx") or g("ry") or "0")
        ry = num(g("ry") or g("rx") or "0")
        if rx <= 0:
            return f"M{fmt(x)},{fmt(y)}h{fmt(w)}v{fmt(h)}h{fmt(-w)}Z"
        return (f"M{fmt(x + rx)},{fmt(y)}h{fmt(w - 2 * rx)}"
                f"a{fmt(rx)},{fmt(ry)} 0 0 1 {fmt(rx)},{fmt(ry)}v{fmt(h - 2 * ry)}"
                f"a{fmt(rx)},{fmt(ry)} 0 0 1 {fmt(-rx)},{fmt(ry)}h{fmt(-(w - 2 * rx))}"
                f"a{fmt(rx)},{fmt(ry)} 0 0 1 {fmt(-rx)},{fmt(-ry)}v{fmt(-(h - 2 * ry))}"
                f"a{fmt(rx)},{fmt(ry)} 0 0 1 {fmt(rx)},{fmt(-ry)}Z")
    if tag == "line":
        return f"M{g('x1')},{g('y1')}L{g('x2')},{g('y2')}"
    if tag in ("polyline", "polygon"):
        points = re.findall(r"-?[\d.]+(?:e-?\d+)?", g("points"))
        pairs = [f"{points[i]},{points[i + 1]}" for i in range(0, len(points), 2)]
        return "M" + "L".join(pairs) + ("Z" if tag == "polygon" else "")
    if tag in ("title", "desc"):
        return None
    raise SystemExit(f"cannot convert <{tag}>")


def vector(path, filled_in):
    """A vector template for the icon, or fails on anything it cannot draw faithfully."""
    text = path.read_text()
    for unsupported in ("transform=", "clip-path", "mask", "<defs", "<use", "opacity"):
        if unsupported in text:
            raise SystemExit(f"{path} uses {unsupported}")
    svg = ET.fromstring(text)
    box = [num(v) for v in re.split(r"[ ,]+", svg.get("viewBox").strip())]
    root = style(svg, {"fill": "#000", "stroke": "none", "stroke-width": "1",
                       "stroke-linecap": "butt", "stroke-linejoin": "miter"})
    paths = []

    def walk(node, paint):
        for child in node:
            tag = child.tag.replace(SVG, "")
            own = style(child, paint)
            if tag == "g":
                walk(child, own)
                continue
            data = shape(child)
            if not data:
                continue
            attrs = {"android:pathData": data}
            fill = own["fill"] != "none" or filled_in
            stroke = own["stroke"] != "none"
            attrs["android:fillColor"] = "@COLOR@" if fill else "#00000000"
            if own.get("fill-rule") == "evenodd":
                attrs["android:fillType"] = "evenOdd"
            if stroke:
                attrs["android:strokeColor"] = "@COLOR@"
                attrs["android:strokeWidth"] = fmt(num(own["stroke-width"]))
                attrs["android:strokeLineCap"] = own["stroke-linecap"]
                attrs["android:strokeLineJoin"] = own["stroke-linejoin"]
            paths.append(attrs)

    walk(svg, root)
    body = "".join(
        "    <path " + " ".join(f'{k}="{v}"' for k, v in p.items()) + " />\n" for p in paths)
    if box[0] or box[1]:
        body = (f'  <group android:translateX="{fmt(-box[0])}" '
                f'android:translateY="{fmt(-box[1])}">\n{body}  </group>\n')
    return (f'<vector xmlns:android="http://schemas.android.com/apk/res/android" '
            f'android:viewportWidth="{fmt(box[2])}" android:viewportHeight="{fmt(box[3])}">\n'
            f"{body}</vector>\n")


def main():
    packages = Path(sys.argv[1])
    sets = json.loads((Path(__file__).parent / "icon_sets.json").read_text())
    shutil.rmtree(OUT, ignore_errors=True)
    for name, spec in sets.items():
        base = packages / spec["dir"]
        folder = OUT / name
        folder.mkdir(parents=True)
        for icon, pair in spec.items():
            if icon in ("dir", "out", "fill"):
                continue
            outline, filled = pair
            if outline:
                (folder / f"{icon}.xml").write_text(
                    vector(base / spec["out"].format(n=outline), False))
            if filled and filled.startswith("@"):
                # Made from the set's own outline where the set has no filled one: see
                # synth_fills.py, which writes them.
                (folder / f"{icon}-fill.xml").write_text(
                    vector(Path(__file__).parent / "icon_fills" / f"{filled[1:]}.svg", False))
            elif filled:
                fill_in = spec["fill"].startswith("FILLED:")
                pattern = spec["fill"].removeprefix("FILLED:")
                (folder / f"{icon}-fill.xml").write_text(
                    vector(base / pattern.format(n=filled), fill_in))
        licence = LICENSES.get(name)
        target = folder / "LICENSE"
        if licence is None:
            target.write_text(FLUENT_LICENSE)
        else:
            source = licence if isinstance(licence, Path) else packages / licence
            shutil.copy(source, target)
        print(name, len(list(folder.glob("*.xml"))), "icons")


main()
