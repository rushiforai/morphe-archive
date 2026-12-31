"""Makes a test drive to replay on a phone that stands still: circuit.py [latitude,longitude,country] [folder]

On real roads, it passes a Radarbot camera within the limit, a Lufop zone too fast then slower, and a live Blitzer.de
camera too fast. Writes circuit.gpx (a position a second), circuit-lufop.zip (the zone, to import in Waze) and
circuit.md (what must be heard, and when). Blitzer.de's cameras come and go: make a new one for each test.
"""
import datetime, math, json, os, re, sys, time, zipfile

import health

PLACES = [(45.46, 9.19, "it"), (45.07, 7.68, "it"), (45.44, 10.99, "it"), (44.49, 11.34, "it"), (48.20, 16.37, "at"),
          (50.85, 4.35, "be"), (52.09, 5.12, "nl"), (52.23, 21.01, "pl")]
ROADS = "https://router.project-osrm.org/route/v1/driving/"
RADARBOT, LUFOP, BLITZER = 1, 2, 3
NAMES = {RADARBOT: "Radarbot", LUFOP: "Lufop", BLITZER: "Blitzer.de"}
WAIT = 30  # seconds standing at the start, for Waze to load the country


def metres(a, b):
    return math.hypot((b[0] - a[0]) * 111320, (b[1] - a[1]) * 111320 * math.cos(math.radians(a[0])))


def heading(a, b):
    return math.degrees(math.atan2((b[1] - a[1]) * math.cos(math.radians(a[0])), b[0] - a[0])) % 360


def beyond(a, angle, far):
    return (a[0] + far * math.cos(math.radians(angle)) / 111320, a[1] + far * math.sin(math.radians(angle)) / 111320 / math.cos(math.radians(a[0])))


def fixed(country):
    """Radarbot's cameras as (lat, lon, limit, kind, source, heading), read like Radars.parseRb() does."""
    out = []
    for line in bytes((b - 16) & 255 for b in health.get(health.RADARBOT % country)).decode("utf-8", "replace").splitlines()[1:]:
        f = line.split(";")
        if len(f) > 8 and f[3] in health.KINDS:
            way = -1 if f[7] == "0" or not f[8] else (90 - round(float(f[8]))) % 360 + (360 if f[7] == "2" else 0)
            out.append((float(f[1]), float(f[2]), int(f[4]) if f[4].isdigit() else 0, f[3], RADARBOT, way))
    return out


def live(lat, lon):
    cameras, groups = health.ask_blitzer(lat, lon, 0.15, 14)
    for g in groups[:8]:
        cameras += health.ask_blitzer(*g, 0.05, 15)[0]
    return [(a, b, int(v), "FT", BLITZER, -1) for a, b, v in set(cameras) if str(v).isdigit() and 30 <= int(v) <= 90]


def road(points, ways):
    time.sleep(1)  # a free public server
    answer = json.loads(health.get(ROADS + ";".join(f"{p[1]:.6f},{p[0]:.6f}" for p in points) + "?overview=full&geometries=geojson&continue_straight=true&bearings="
                                   + ";".join("" if w < 0 else f"{w % 360},40" for w in ways)))
    return [(a, b) for b, a in answer["routes"][0]["geometry"]["coordinates"]]


def every(line, step=5):
    """The same line with a point every few metres."""
    out, left = [line[0]], step
    for a, b in zip(line, line[1:]):
        d = metres(a, b)
        while d and left <= d:
            out.append((a[0] + (b[0] - a[0]) * left / d, a[1] + (b[1] - a[1]) * left / d))
            left += step
        left -= d
    return out


def passed(line, cameras):
    """{camera: its metre on the line}, for those next to it and looking at this side."""
    out = {}
    for c in cameras:
        near = min(range(len(line)), key=lambda i: metres(line[i], c))
        turn = abs((heading(line[max(0, near - 4)], line[min(len(line) - 1, near + 4)]) - c[5] + 180) % 360 - 180)
        if metres(line[near], c) < 25 and (c[5] < 0 or turn < 40 or c[5] >= 360 and turn > 140):
            out[c] = near * 5
    return out


def turns_back(line):
    """True when it comes by the same place twice: that would be one more alert."""
    return any(metres(line[i], line[j]) < 80 for i in range(0, len(line), 10) for j in range(i + 80, len(line), 10))


def circuit(lat, lon, country):
    """(line, {camera: metre}) or None when nothing suits."""
    lives, tries = live(lat, lon), 0
    around = [c for c in fixed(country) if abs(c[0] - lat) < 0.4 and abs(c[1] - lon) < 0.6]
    print(f"{lat},{lon}: {len(lives)} live cameras, {len(around)} fixed ones", file=sys.stderr)
    for b in lives:
        for r in sorted((c for c in around if c[3] == "F" and 50 <= c[2] <= 90 and 0 <= c[5] < 360), key=lambda c: metres(b, c))[:6]:
            if tries >= 25 or not 3000 < metres(b, r) < 15000: continue
            tries += 1
            try:
                line = every(road([beyond(r, r[5] + 180, 2500), r, b, beyond(b, heading(r, b), 1500)], [-1, r[5], -1, -1]))
            except Exception as e:
                print(f"no road: {e}", file=sys.stderr)
                continue
            on = passed(line, around + [b])
            if r not in on or b not in on or not 1500 < on[r] < on[b] - 5000 or on[b] - on[r] > 20000: continue
            start, end = on[r] - 1500, on[b] + 700
            line = line[start // 5:end // 5]
            on = {c: m - start for c, m in on.items() if start < m < end}
            stops = sorted(on.values())
            if any(0 < on[x] - m < 1300 for x in (r, b) for m in stops): continue
            gap, before = max((n - m, m) for m, n in zip(stops, stops[1:]))
            if gap < 3500 or turns_back(line): continue
            on[(*line[(before + gap // 2) // 5], 50, "F", LUFOP, -1)] = before + gap // 2
            return line, on
    return None


def drive(line, on):
    """One (lat, lon, m/s, heading, metre) a second."""
    order = sorted((m, c) for c, m in on.items())

    def wanted(metre):
        for at, c in order:
            if at + 60 > metre:
                if at - metre > 1400: return 60
                if c[4] == RADARBOT or c[4] == LUFOP and at - metre < 300: return max(25, (c[2] or 50) - 6)
                return c[2] + 20
        return 50

    out, metre, speed = [(*line[0], 0, heading(line[0], line[4]), 0)] * WAIT, 0, 0
    while metre < (len(line) - 6) * 5:
        speed = min(speed + 2, max(speed - 3, wanted(metre + 2 * speed) / 3.6))
        metre += speed
        i = min(int(metre // 5), len(line) - 6)
        p = beyond(line[i], heading(line[i], line[i + 1]), metre - i * 5)
        out.append((*p, speed, heading(line[max(0, i - 1)], line[i + 2]), metre))
    return out


def write(folder, line, on):
    seconds, now = drive(line, on), datetime.datetime(2026, 1, 1)
    order = sorted((m, c) for c, m in on.items())
    with open(f"{folder}/circuit.gpx", "w") as f:
        f.write('<?xml version="1.0" encoding="UTF-8"?>\n<gpx version="1.1" creator="waze-patches-lufop" xmlns="http://www.topografix.com/GPX/1/1">\n'
                "<!-- Roads: OpenStreetMap contributors (ODbL), by OSRM. The cameras, for Checks.java: lat lon limit kind source heading metre -->\n")
        for m, c in order: f.write("<!-- camera %.6f %.6f %d %s %d %d %d -->\n" % (*c, m))
        f.write("<trk><trkseg>\n")
        for i, (a, b, v, w, _) in enumerate(seconds):
            f.write(f'<trkpt lat="{a:.6f}" lon="{b:.6f}"><time>{now + datetime.timedelta(seconds=i):%Y-%m-%dT%H:%M:%SZ}</time><course>{w:.0f}</course><speed>{v:.2f}</speed></trkpt>\n')
        f.write("</trkseg></trk>\n</gpx>\n")
    zone = next(c for c in on if c[4] == LUFOP)
    with zipfile.ZipFile(f"{folder}/circuit-lufop.zip", "w") as z:
        z.writestr(zipfile.ZipInfo("ITFixe50.asc"), '%.6f, %.6f, "circuit"\n' % (zone[1], zone[0]))
    rows = []
    for m, c in order:
        at = next(i for i, s in enumerate(seconds) if s[4] >= m)
        what = {LUFOP: "Trop vite puis plus lent : des bips, qui s'arrêtent / *Too fast then slower: beeps, which stop*",
                BLITZER: "Trop vite : des bips de plus en plus rapprochés jusqu'au radar / *Too fast: faster and faster beeps until the camera*"
                }.get(c[4], "Sous la limite : un seul bip / *Within the limit: one beep*")
        rows.append(f"| {at // 60}:{at % 60:02} | **{NAMES[c[4]]}** | {c[2] or '?'} | {what} |")
    start = seconds[0]
    with open(f"{folder}/circuit.md", "w") as f:
        f.write(f"Départ / *start*: {start[0]:.5f}, {start[1]:.5f} · {len(line) * 5 / 1000:.1f} km · {len(seconds) // 60} min\n\n"
                "| Radar passé à / *passed at* | Source | Limite | Attendu / *expected* |\n|---|---|---|---|\n" + "\n".join(rows) + "\n")


if __name__ == "__main__":
    where = [a for a in sys.argv[1:] if re.fullmatch(r"-?[\d.]+, *-?[\d.]+, *[A-Za-z]{2}", a)]
    folder = next((a for a in sys.argv[1:] if a not in where), ".")
    os.makedirs(folder, exist_ok=True)
    for lat, lon, country in [(float(a), float(b), c.strip().lower()) for a, b, c in (w.split(",") for w in where)] or PLACES:
        found = circuit(lat, lon, country)
        if found:
            write(folder, *found)
            print(open(f"{folder}/circuit.md").read())
            break
    else:
        sys.exit("No live camera on a suitable road right now. Try again later, or elsewhere.")
