"""Which enforcement points stand where one road runs above another the same way, and on which of the two they are.

    python build.py <points.json> <taiwan.pkl> <out.json>

Without a route nobody knows on which level one drives, so there the alert says it, and only there: elsewhere it would be
odd. That one road is above the other comes from OpenStreetMap (taiwan.pkl, as for ../large_motorcycles); on which of them
the point is, from its address. The result is a database under the ODbL, apart from the points: (c) OpenStreetMap
contributors.

{"format": "tw-road-levels", "version": 1, "attribution": ..., "up": [ids], "down": [ids]}
"""
import json, math, pathlib, pickle, re, sys
from collections import defaultdict

sys.path.insert(0, str(pathlib.Path(__file__).parents[1] / "camera_points"))
from build import level  # noqa: E402

CELL, NEAR, ALONG, SAME = 0.002, 45, 35, 25
FAST = 70
SMALL = {"service", "residential", "living_street", "road"}
EXPRESSWAY = re.compile(r"國道|高速公路|[台臺]6[1-8]|[台臺]7[2-8]|[台臺]8[2-8]|快速(道|公)路")
STREET = re.compile(r"[路街]|大道|\d段")
apart = lambda a, b: abs((a - b + 90) % 180 - 90)


def beside(lat, lng, a, b):
    """The metres from a place to a piece of road, and the direction of that."""
    k = math.cos(math.radians(lat)) * 111320
    ax, ay, bx, by = (a[1] - lng) * k, (a[0] - lat) * 110540, (b[1] - lng) * k, (b[0] - lat) * 110540
    dx, dy = bx - ax, by - ay
    n = dx * dx + dy * dy
    u = max(0, min(1, -(ax * dx + ay * dy) / n)) if n else 0
    return math.hypot(ax + u * dx, ay + u * dy), math.degrees(math.atan2(dx, dy)) % 360


def roads(points, ways):
    """For each point the roads beside it that run the way it watches, each with its direction and tags."""
    cells = defaultdict(list)
    for i, p in enumerate(points):
        for x in (-1, 0, 1):
            for y in (-1, 0, 1):
                cells[int(p["lat"] / CELL) + x, int(p["lng"] / CELL) + y].append(i)
    found = [{} for _ in points]
    for id, tags, line, _ in ways:
        if tags["highway"] in SMALL or tags["highway"].endswith("_link"):
            continue
        for a, b in zip(line, line[1:]):
            here = {(int((a[0] * t + b[0] * (2 - t)) / 2 / CELL), int((a[1] * t + b[1] * (2 - t)) / 2 / CELL)) for t in (0, 1, 2)}
            for i in {i for c in here for i in cells.get(c, ())}:
                p = points[i]
                metres, heading = beside(p["lat"], p["lng"], a, b)
                to = (p.get("dir") or {}).get("to") or []
                if metres <= NEAR and (not to or any(apart(heading, t) <= ALONG for t in to)):
                    found[i].setdefault(id, (heading, tags))
    return [list(f.values()) for f in found]


def bridge(tags): return tags.get("bridge", "no") != "no" and not re.match(r"-|0", tags.get("layer", "1"))


def viaduct(tags):
    """A road on stilts, not the bridge over a river that the same road goes across."""
    name = tags.get("name", "")
    return bridge(tags) and (tags["highway"] in ("motorway", "trunk") or re.search("高架|快速|高速", name)) and not name.endswith("橋")


def where(point, near):
    """"up", "down", or None where it is not one above the other or not known on which it is."""
    above = [r for r in near if viaduct(r[1])]
    below = [r for r in near if not bridge(r[1]) and r[1].get("tunnel", "no") == "no"]
    if not any(apart(a[0], b[0]) <= SAME for a in above for b in below):
        return None
    address = point["address"]
    # No street has such a limit. "市民高架道下光復南路" is up there, where one leaves for Guangfu South Road.
    limit = point.get("limit") or 0
    if limit >= FAST and not any(b[1]["highway"] in ("motorway", "trunk") for b in below):
        # Nearly none: a wide one near a harbour may.
        return "up" if limit > FAST or re.search("高架|快速", address) else None
    if re.search(r"(?<!道路)上方", address):
        return "up"
    said = level(address)
    if said != "unknown":
        return "up" if said == "elevated" else "down"
    if re.search("高架|匝道|交流道|隧道|橋", address):
        return None
    if EXPRESSWAY.search(address):
        if STREET.search(EXPRESSWAY.sub("", address)):
            return None
        # A freeway with a viaduct for it above itself: that one is always called so.
        return "down" if any(b[1]["highway"] == "motorway" for b in below) else "up"
    return "down" if STREET.search(address) else None


if __name__ == "__main__":
    points = [p for p in json.load(open(sys.argv[1], encoding="utf8"))["points"] if p.get("lat") and p.get("address")]
    near = roads(points, pickle.load(open(sys.argv[2], "rb"))[2])
    out = {"up": [], "down": []}
    for p, n in zip(points, near):
        w = where(p, n)
        if w:
            out[w].append(p["id"])
    text = json.dumps({"format": "tw-road-levels", "version": 1, "attribution": "© OpenStreetMap contributors, ODbL 1.0", **{k: sorted(v) for k, v in out.items()}},
                      ensure_ascii=False, separators=(",", ":"))
    open(sys.argv[3], "w", encoding="utf8", newline="").write(text)
    print({k: len(v) for k, v in out.items()}, len(text), "bytes")
