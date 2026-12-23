# /// script
# requires-python = ">=3.11"
# dependencies = ["shapely>=2", "svgpathtools>=1.6"]
# ///
"""Filled icons for the sets that draw only outlines, worked out from the outline itself.

Usage: uv run .github/scripts/synth_fills.py <folder of unpacked npm packages>

A selected item on the bottom bar draws filled. Lucide has no filled house or envelope and
Iconoir no filled house, so each is made from that set's own outline: the outline's shape grown
by half its stroke, so it is the size the outline draws at, and filled, with the door or the
envelope's flap cut out of it so it still reads as what it is. The results are written to
`icon_fills/` beside this script, and `build_icon_sets.py` reads them like any other icon.
"""
import sys
from pathlib import Path

from shapely.geometry import LineString, MultiPolygon, Polygon, box
from shapely.ops import unary_union
from svgpathtools import parse_path

OUT = Path(__file__).parent / "icon_fills"


def points(d, steps=48):
    path = parse_path(d)
    pts = []
    for segment in path:
        for i in range(steps + 1):
            p = segment.point(i / steps)
            pts.append((p.real, p.imag))
    return pts


def svg(shape):
    """An SVG of one filled shape, holes and all, with an even-odd fill."""
    polygons = shape.geoms if isinstance(shape, MultiPolygon) else [shape]
    parts = []
    for polygon in polygons:
        for ring in [polygon.exterior, *polygon.interiors]:
            xy = list(ring.coords)
            parts.append("M" + "L".join(f"{x:.3f},{y:.3f}" for x, y in xy) + "Z")
    return ('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24">'
            f'<path fill="#000" fill-rule="evenodd" d="{"".join(parts)}"/></svg>\n')


def lucide_house(icons):
    text = (icons / "house.svg").read_text()
    outer = "M3 10a2 2 0 0 1 .709-1.528l7-6a2 2 0 0 1 2.582 0l7 6A2 2 0 0 1 21 10v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"
    assert outer in text, "Lucide's house has changed"
    # Traced point by point, the outline can touch itself where one curve meets the next, and
    # growing a shape that does leaves a pinhole; it is made whole first.
    house = Polygon(points(outer)).buffer(0).buffer(1, join_style="round")
    house = Polygon(house.exterior)
    # The door, as the outline draws it, opened through the bottom.
    door = box(10, 13, 14, 23)
    return house.difference(door)


def lucide_mail(icons):
    text = (icons / "mail.svg").read_text()
    assert 'rx="2"' in text and "m22 7-8.991 5.727" in text, "Lucide's envelope has changed"
    body = Polygon(box(2, 4, 22, 20).buffer(2, join_style="round").buffer(-1).exterior)
    flap = LineString(points("m22 7-8.991 5.727a2 2 0 0 1-2.009 0L2 7")).buffer(1, cap_style="flat")
    # Kept inside the frame, so the flap is a cut in the envelope and not a break in its edge.
    flap = flap.intersection(box(2, 4, 22, 20).buffer(-1))
    return body.difference(flap)


def iconoir_house(icons):
    text = (icons / "home-simple-door.svg").read_text()
    outer = ("M9 21H7C4.79086 21 3 19.2091 3 17V10.7076C3 9.30887 3.73061 8.01175 4.92679 7.28679"
             "L9.92679 4.25649C11.2011 3.48421 12.7989 3.48421 14.0732 4.25649L19.0732 7.28679"
             "C20.2694 8.01175 21 9.30887 21 10.7076V17C21 19.2091 19.2091 21 17 21H15")
    door = "M9 21V17C9 15.3431 10.3431 14 12 14V14C13.6569 14 15 15.3431 15 17V21"
    assert outer in text and door in text, "Iconoir's home has changed"
    half = 0.75
    house = Polygon(points(outer + "Z")).buffer(0).buffer(half, join_style="round")
    house = Polygon(house.exterior)
    # The arched door, as the outline draws it, opened through the bottom.
    opening = Polygon(points(door + "Z")).buffer(0).buffer(-half)
    opening = unary_union([opening, box(9 + half, 18, 15 - half, 23)])
    return house.difference(opening)


def main():
    packages = Path(sys.argv[1])
    OUT.mkdir(exist_ok=True)
    lucide = packages / "lucide-static/package/icons"
    iconoir = packages / "iconoir/package/icons/regular"  # home-simple-door is the set's house
    for name, shape in {"lucide-house": lucide_house(lucide), "lucide-mail": lucide_mail(lucide),
                        "iconoir-house": iconoir_house(iconoir)}.items():
        (OUT / f"{name}.svg").write_text(svg(shape))
        print(name, round(shape.area, 1))


main()
