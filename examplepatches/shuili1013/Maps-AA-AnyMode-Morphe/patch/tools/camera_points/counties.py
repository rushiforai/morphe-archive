"""County borders: which county a position is in, and the outline the page shows without a base map.

counties.json is made once from the Ministry of the Interior's borders (data.gov.tw dataset 7442, Open Government Data
License 1.0), simplified to about 30 metres:

    python -I -X utf8 patch/tools/camera_points/counties.py <the SHP zip of dataset 7442>
"""
import json
import math
import pathlib
import struct
import sys
import zipfile

FILE = pathlib.Path(__file__).with_name("counties.json")
TOLERANCE = 0.0003  # degrees


def simplify(ring):
    """Douglas-Peucker, without recursion."""
    keep, todo = {0, len(ring) - 1}, [(0, len(ring) - 1)]
    if len(ring) > 3:  # a ring begins where it ends: split it at the point furthest away
        far = max(range(len(ring)), key=lambda i: math.dist(ring[i], ring[0]))
        keep.add(far)
        todo = [(0, far), (far, len(ring) - 1)]
    while todo:
        a, b = todo.pop()
        (ax, ay), (bx, by) = ring[a], ring[b]
        length = math.hypot(bx - ax, by - ay) or 1e-12
        worst, at = 0, None
        for i in range(a + 1, b):
            away = abs((bx - ax) * (ay - ring[i][1]) - (ax - ring[i][0]) * (by - ay)) / length
            if away > worst:
                worst, at = away, i
        if worst > TOLERANCE:
            keep.add(at)
            todo += [(a, at), (at, b)]
    return [ring[i] for i in sorted(keep)]


def convert(path):
    with zipfile.ZipFile(path) as z:
        name = next(n for n in z.namelist() if n.endswith(".shp"))
        shp, dbf = z.read(name), z.read(name[:-4] + ".dbf")
    count, head, size = struct.unpack("<IHH", dbf[4:12])
    fields, at = {}, 1
    for i in range(32, head - 1, 32):
        fields[dbf[i:i + 11].split(b"\0")[0].decode()] = (at, dbf[i + 16])
        at += dbf[i + 16]
    start, length = fields["COUNTYNAME"]
    names = [dbf[head + i * size + start:][:length].decode("utf-8").strip() for i in range(count)]
    out, pos = {}, 100
    for name in names:
        words = struct.unpack(">2I", shp[pos:pos + 8])[1]
        body = shp[pos + 8:pos + 8 + words * 2]
        pos += 8 + words * 2
        parts, points = struct.unpack("<2I", body[36:44])
        begins = [*struct.unpack(f"<{parts}I", body[44:44 + 4 * parts]), points]
        flat = struct.unpack(f"<{2 * points}d", body[44 + 4 * parts:])
        rings = [simplify(list(zip(flat[2 * a:2 * b:2], flat[2 * a + 1:2 * b:2]))) for a, b in zip(begins, begins[1:])]
        out[name] = [[[round(y, 4), round(x, 4)] for x, y in r] for r in rings if len(r) > 3]
    FILE.write_text(json.dumps(out, ensure_ascii=False, separators=(",", ":")), "utf-8", newline="\n")
    print(len(out), "counties,", sum(len(r) for c in out.values() for r in c), "points,", FILE.stat().st_size, "bytes")


class Counties:
    def __init__(self, path=FILE):
        self.rings = json.loads(path.read_text("utf-8"))

    def inside(self, county, lat, lng):
        odd = False
        for ring in self.rings[county]:
            for (y1, x1), (y2, x2) in zip(ring, ring[1:]):
                if (y1 > lat) != (y2 > lat) and lng < (x2 - x1) * (lat - y1) / (y2 - y1) + x1:
                    odd = not odd
        return odd

    def of(self, lat, lng):
        return next((c for c in self.rings if self.inside(c, lat, lng)), None)

    def away(self, county, lat, lng):
        """Metres from the county, 0 within it."""
        if self.inside(county, lat, lng):
            return 0
        kx, ky, best = 111_320 * math.cos(math.radians(lat)), 110_750, math.inf
        for ring in self.rings[county]:
            for (y1, x1), (y2, x2) in zip(ring, ring[1:]):
                ax, ay, bx, by = (x1 - lng) * kx, (y1 - lat) * ky, (x2 - lng) * kx, (y2 - lat) * ky
                d = (bx - ax) ** 2 + (by - ay) ** 2
                t = 0 if d == 0 else max(0, min(1, -(ax * (bx - ax) + ay * (by - ay)) / d))
                best = min(best, math.hypot(ax + t * (bx - ax), ay + t * (by - ay)))
        return best


if __name__ == "__main__":
    convert(sys.argv[1])
