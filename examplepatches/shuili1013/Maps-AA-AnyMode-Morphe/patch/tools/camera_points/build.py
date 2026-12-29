"""Puts every enforcement point of the bundled lists into one file of one format, and that into the page with the map.

    python -I -X utf8 patch/tools/camera_points/build.py <output directory>

Reads cameras.csv, directions.csv and points.csv under patch/patches/src/main/resources and changes nothing there,
and beside this file extras.json (see extras.py), announced.json (see announced.py),
corrections.json (see FORMAT.md) and community.json (see community.py).
Writes to the output directory:
    points.json     the points, in the format of FORMAT.md
    ids.json        which id belongs to which place: keep it, the next run gives the same places the same ids by it
    rows.csv        what became of every row read
    doubtful.csv    pairs that may be the same device but are not surely, and so were not merged
    index.html      the map, all in one file
"""
import collections
import copy
import csv
import datetime
import difflib
import hashlib
import io
import json
import math
import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))  # python -I leaves it out

import community  # noqa: E402
import counties  # noqa: E402
import page  # noqa: E402
import roads  # noqa: E402

RESOURCES = HERE.parents[1] / "patches/src/main/resources"
FORMAT, VERSION, MINOR = "tw-enforcement-points", 1, 3
NPA = "7320"
ITEMS = ["speed", "average", "red", "pedestrian", "wrongway", "lane", "turn", "ban", "box", "sidewalk", "belt", "junction"]
FREEWAY = re.compile(r"國道[一二三四五六七八九十\d]+號.*?[東西南北]向[\d.]+ ?公里")


# ---- reading ---------------------------------------------------------------------------

class Source:
    """One row of one list."""

    def __init__(self, file, line, cells):
        self.file, self.line, self.cells = file, line, cells
        self.npa = file != "points.csv"
        self.county = cells["CityName" if self.npa else "county"].strip()
        self.address = cells["Address"].strip()
        lat, lng = float(cells["Latitude"]), float(cells["Longitude"])
        self.swapped = not roads.in_taiwan(lat, lng) and roads.in_taiwan(lng, lat)
        self.at = (lng, lat) if self.swapped else (lat, lng)
        limit = cells["limit"].strip()
        self.limit = int(limit) if limit.isdecimal() and 10 <= int(limit) <= 130 else None
        slow = cells.get("limit_slow", "").strip()
        lanes = (self.limit, int(slow)) if slow else roads.lane_limits(limit, self.address)
        self.limit, self.slow = lanes or (self.limit, None)  # of the fast lane, and of the slow one if it has its own
        self.better = None  # the row of directions.csv
        self.datasets = [NPA] if self.npa else cells["datasets"].split()
        self.entries, self.note = [], ""
        if self.npa:
            self.direct = cells["direct"]
            self.average = "區間" in self.direct or "區間" in self.address
            self.items = {"average"} if self.average else {"speed"}
            if "闖紅燈" in self.direct:
                self.items.add("red")
        else:
            self.direct, self.items = "", set(cells["kinds"].split())
            self.average = "average" in self.items
        self.road = roads.road(self.direct, self.address)

    def record(self):
        """All the list says of it, in its own words."""
        r = {"list": getattr(self, "list", "npa" if self.npa else "local"), **self.cells}
        if self.better:
            r["better"] = {k: v for k, v in self.better.items() if k not in ("Longitude", "Latitude", "direct")}
        return r

    def sort_key(self):
        return self.file, tuple(self.cells.values())


def read_lists(folder):
    def table(name):
        with open(folder / name, encoding="utf-8-sig", newline="") as f:
            return list(csv.DictReader(f))

    better = {(r["Longitude"], r["Latitude"], r["direct"]): r for r in table("tw_speed_cameras/directions.csv")}
    rows = [Source("cameras.csv", i, r) for i, r in enumerate(table("tw_speed_cameras/cameras.csv"), 2) if r["Longitude"] != "經度"]
    for s in rows:
        s.better = better.get((s.cells["Longitude"].strip(), s.cells["Latitude"].strip(), s.direct.strip()))
    used = {id(s.better) for s in rows}
    if any(id(b) not in used for b in better.values()):
        sys.exit("directions.csv has rows for no camera")
    rows += [Source("points.csv", i, {k: v for k, v in r.items() if v or k != "limit_slow"}) for i, r in enumerate(table("tw_tech_enforcement/points.csv"), 2)]
    # The order of the rows must not matter anywhere below.
    return sorted(rows, key=Source.sort_key)


def read_extras(files=(HERE / "extras.json", HERE / "announced.json")):
    """What extras.py and announced.py found beyond those lists: rows, with their status and why, and their sources."""
    extras, more = (json.loads(f.read_text("utf-8")) for f in files)
    extras["corrections"] = json.loads((HERE / "corrections.json").read_text("utf-8"))
    extras["community"] = community.read(ITEMS)
    extras["rows"] += more["rows"]
    extras["sources"].update(more["sources"])
    for i, x in enumerate(extras["rows"]):
        x["own"] = []
        for cells in [x["cells"], *x.get("also", [])]:  # one junction the list has twice
            at = dict(zip(("Latitude", "Longitude"), map(str, x["at"] or (0, 0)))) if "at" in x else {}
            s = Source("extras.json", i, {**cells, **at})
            s.cells, s.list, s.datasets = cells, x["list"], x["datasets"]
            s.at = s.at if x.get("at", True) else None
            s.items = set(x["items"]) if "items" in x else s.items
            x["own"].append(s)
    return extras


def add_extras(extras, posts, others):
    """Never merged with [others]: extras.py leaves out what stands near a camera of the lists, and the systems of
    announced.py are devices of their own. Where one may yet be a camera we have, both are told."""
    entries, doubtful = [], []
    for x in extras["rows"]:
        own = x["own"]
        s = own[0]
        new = zone_entries([s], posts)[0] if s.average else [entry(own, dir, limit, s.at, x.get("position", "published")) for dir, limit in directions(s)]
        for e in new:
            e["status"] = x["status"]
            if x.get("note"):
                note(e, x.get("problem") or ("unconfirmed" if x["status"] == "pending" else "delisted"), x["note"])
            for code, text in x.get("notes", []):
                note(e, code, text)
            if "active" in x:
                e["active"] = x["active"]
            if x.get("at"):
                for o in others:
                    if o["kind"] != "zone" and o["lat"] is not None and set(o["items"]) & set(e["items"]) and alike(o["address"], e["address"]) >= 0.5:
                        away = roads.metres(s.at, (o["lat"], o["lng"]))
                        if away <= 60:
                            doubtful.append((e, o, away, "junction"))
        entries += new
    return entries, doubtful


def add_reports(reports, others):
    """What users reported, each with the id it was given. If a list has that camera as well, both are told."""
    return [(e, o, away, "reported") for e in reports for o in others
            if o["kind"] != "zone" and o["lat"] is not None and set(o["items"]) & set(e["items"])
            and not (o["dir"]["to"] and e["dir"]["to"] and all(roads.off(a, b) > 90 for a in o["dir"]["to"] for b in e["dir"]["to"]))
            and (away := roads.metres((e["lat"], e["lng"]), (o["lat"], o["lng"]))) <= 100 + e.get("accuracy", 0)]


def record_key(r):
    return r["list"], r["Longitude"].strip(), r["Latitude"].strip(), r["Address"].strip()


def correct(entries, corrections):
    """What a newer official document says of points we have: [corrections] names them by a row they came from. Their
    records stay as they are, and the newer row is added to them. Returns the corrections that fit no point any more."""
    by_row, stale = collections.defaultdict(list), []
    for e in entries:
        for key in dict.fromkeys(record_key(r) for r in e["records"]):
            by_row[key].append(e)
    for c in corrections["changes"]:
        mine = [e for e in by_row[tuple(c["of"])] if c.get("to", e["dir"]["to"]) == e["dir"]["to"]]
        mine = [e for e in mine if e["id"] == c["id"]] or mine  # one row may have given two points
        if not mine:
            stale.append(c)
        for e in mine:
            fields = []
            for name in ("limit", "dir", "status", "active", "lane"):
                if name in c and e.get(name) != c[name]:
                    e[name] = c[name]
                    fields += [name] if name in ("limit", "dir") else []
            if c.get("lane") == "slow":  # then the limit is that lane's, and there is no other
                e.pop("limit_slow", None)
            if "items" in c:
                items = set(e["items"]) - {"junction"} | set(c["items"])
                if items != set(e["items"]):
                    e["items"] = [i for i in ITEMS if i in items]
                    e["kind"] = e["kind"] if e["kind"] == "zone" else "speed" if items == {"speed"} else "enforcement"
                    fields.append("items")
            if "at" in c:
                e["lat"], e["lng"] = c["at"]
                e["position"] = c["position"]
                if "accuracy" in c:
                    e["accuracy"] = c["accuracy"]
                fields.append("position")
            if "zone" in c:
                e["zone"].update(c["zone"])
                e["problems"] = [p for p in e["problems"] if p.get("note") not in c.get("settles", [])]
                fields.append("zone")
            for code, text in c["notes"]:
                note(e, code, text)
            if "record" in c:
                e["records"].append({"list": "county", **c["record"]})
            e["sources"] = sorted({*e["sources"], *c.get("sources", [])}, key=lambda d: (not d.isdecimal(), d.zfill(9)))
            if fields:
                e["corrected"] = sorted({*e.get("corrected", []), *fields})
    return stale


def add_lanes(entries, lanes):
    """A county's list gives the limit of the slow lane as well at a camera that the national list has."""
    for x in lanes:
        for e in entries:
            if e["limit"] == int(x["cells"]["limit"]) and any(r["list"] == "npa" and [r["Longitude"], r["Latitude"], r["Address"].strip()] == x["of"] for r in e["records"]):
                e["limit_slow"] = int(x["cells"]["limit_slow"])
                e["records"].append({"list": "county", **x["cells"]})
                e["sources"] = sorted({*e["sources"], x["dataset"]}, key=lambda d: (not d.isdecimal(), d.zfill(9)))


def join(entries, doubtful, rows, corrections, registry, today, before):
    """Two points that somebody saw to be one: "joins" of a correction names the other. That one's records go to the
    point corrected, and its id is never given to anything else. [before]: since when the ids have been gone."""
    for c in corrections["changes"]:
        if "joins" not in c:
            continue
        found = [[e for e in entries if any(record_key(r) == tuple(of) for r in e["records"])] for of in (c["of"], c["joins"]["of"])]
        if any(len(f) != 1 for f in found) or found[0] == found[1] or found[0][0]["id"] != c["id"]:
            print("two points not joined:", c["id"], c["joins"]["id"])
            continue
        [e], [o] = found
        entries[:] = [x for x in entries if x is not o]
        e["records"] += o["records"]
        e["sources"] = sorted({*e["sources"], *o["sources"]}, key=lambda d: (not d.isdecimal(), d.zfill(9)))
        e["town"] = e["town"] or o["town"]
        for s in rows:
            s.entries = [e if x is o else x for x in s.entries]
        doubtful[:] = [x for x in ((e if a is o else a, e if b is o else b, *more) for a, b, *more in doubtful) if x[0] is not x[1]]
        registry["ids"][o["id"]].update(gone=before.get(o["id"]) or today, into=e["id"])


def moved_together(entries):
    """A point put right may now stand where another list has the same camera. Each keeps its id; both are told."""
    out = []
    for e in entries:
        if "position" in e.get("corrected", []):
            for o in entries:
                if o is not e and o["lat"] is not None and "zone" not in o and alike(o["address"], e["address"]) >= 0.7 \
                        and not ("position" in o.get("corrected", []) and id(o) < id(e)):
                    away = roads.metres((e["lat"], e["lng"]), (o["lat"], o["lng"]))
                    if away <= 60:
                        out.append((e, o, away, "corrected"))
    return out


def read_sources(folder):
    npa, local = ((folder / d / "SOURCE.txt").read_text("utf-8") for d in ("tw_speed_cameras", "tw_tech_enforcement"))

    def entry(agency, title, updated, fetched, url):
        return {"agency": agency, "title": title, "updated": updated, "fetched": fetched, "url": url, "licence": "OGDL-Taiwan-1.0"}

    def line(name):
        return re.search(name + "：(.+)", npa)[1].strip()

    out = {NPA: entry(line("提供機關"), line("資料名稱"), None, re.search(r"[\d-]{10}", line("下載日期"))[0], line("來源網址"))}
    fetched = re.search(r"設置地點，([\d-]{10})", local)[1]
    for agency, title, date, url in re.findall(r"^(.+?) \| (.+) \| 更新 ([\d-]{10}) \| (\S+)$", local, re.M):
        out[url.rsplit("/", 1)[1]] = entry(agency, title, date, fetched, url)
    return out


# ---- what one row says -----------------------------------------------------------------

def axis(direct):
    """The two headings of "南北雙向", or none where the text names no axis."""
    m = re.search("南北|北南|東西|西東", re.sub("往.*", "", direct))
    return [] if not m else [0, 180] if m[0] in ("南北", "北南") else [90, 270]


def direction(way, to=(), width=None, how=None):
    return {"way": way, "to": list(to), "width": width if to else None, "how": how if way != "unknown" else None}


def directions(s):
    """Of a row: pairs of a direction and the limit for it. Two where the row is two cameras."""
    if not s.npa:
        head, width = int(s.cells["heading"]), int(s.cells["width"])
        if head >= 0:
            how = "km_posts" if width == 110 else "destination" if width == 105 else "text" if head % 45 == 0 else "ends"
            return [(direction("one", [head], width, how), s.limit)]
        # points.csv has one sign for both ways and for unknown.
        return [(direction("both", how="text") if "雙向" in s.address else direction("unknown"), s.limit)]
    plain, width = roads.without_notes(s.direct), 135 if roads.NUMBERED_ROAD.search(s.address) else 90
    each = roads.LIMIT_EACH_WAY.fullmatch(plain)
    if each:
        return [(direction("one", [roads.COMPASS[each[i]]], width, "text"), int(each[i + 1])) for i in (1, 3)]
    b = s.better
    if b and b["betterLatitude"] != "0":  # that is a wrong position; the direction in words still holds
        if int(b["heading"]) < 0:
            return [(direction("one"), s.limit)]
        w = int(b["width"])
        how = "destination" if w == 105 else "km_posts" if w == 110 else "text" if b["betterLatitude"] else "local_list"
        return [(direction("one", [int(b["heading"])], w, how), s.limit)]
    head = roads.read_heading(s.direct)
    if not s.direct.strip() and "雙向" not in s.address:
        return [(direction("unknown"), s.limit)]
    if "雙向" in s.address or head == roads.ANY:
        return [(direction("both", axis(s.direct), 90, "text"), s.limit)]
    return [(direction("one", [head], width, "text") if head >= 0 else direction("one"), s.limit)]


def level(address):
    """Only where the address says it: up on a viaduct, or beneath one."""
    if re.search(r"高架[道橋路]*下(?!橋)|平面", address):
        return "surface"
    if "高架" in address and not re.search("橋前|橋頭|[南北]端|入口|匝道|下橋", address):
        return "elevated"
    return "unknown"


def road_of(names):
    """Of several ways of writing one road the one with a number; none where they are of different roads."""
    names = sorted({n for n in names if n}, key=lambda n: (roads.road_key(n)[:1] in ("S", ""), n))
    if not names or any(roads.differ(names[0], n) for n in names):
        return None
    ref = roads.road_key(names[0])
    return {"name": names[0], "ref": ref if ref[:1] in ("N", "T", "C") else None}


def core(address):
    """An address for comparing: without county, district, notes and the many ways of writing a junction."""
    s = roads.AREA.sub("", roads.plain(address), count=1)
    for i, digit in enumerate("一二三四五六七八九", 1):
        s = re.sub(digit + "(?=[段路街號])", str(i), s)
    s = re.sub("交岔|交叉|路口|區間測速", "", re.sub(r"\([^)]*\)?", "", s))
    return re.sub(r"[\s、,/與及和口處近前.;:~\-]", "", s)


def alike(a, b):
    x, y = core(a), core(b)
    if not x or not y:
        return 0
    if x == y:
        return 1
    short, long = sorted((x, y), key=len)
    # One names the district too, or the road by its number; but not a house one has and the other has not.
    if len(short) >= 4 and short in long and not re.search(r"\d", long.replace(short, "", 1)):
        return 0.95
    return difflib.SequenceMatcher(None, x, y, False).ratio()


# ---- entries ---------------------------------------------------------------------------

def entry(rows, dir, limit, at, position_how="published"):
    items = set().union(*(s.items for s in rows))
    levels = {level(s.address) for s in rows} - {"unknown"}
    slow = next((s.slow for s in rows if s.slow and s.limit == limit), None)
    first = rows[0]
    e = {
        "id": None,
        "kind": "zone" if "average" in items else "speed" if items == {"speed"} else "enforcement",
        "items": [i for i in ITEMS if i in items],
        "lat": at and round(at[0], 6), "lng": at and round(at[1], 6), "position": position_how,
        "dir": dir, "limit": limit, **({"limit_slow": slow} if slow else {}),
        "road": road_of([s.road for s in rows]), "level": levels.pop() if len(levels) == 1 else "unknown",
        "county": "國道" if first.county.startswith("國道") or "國道公路警察局" in first.cells.get("DeptNm", "") else first.county,
        "town": first.cells.get("RegionName", "").strip() or None,
        "address": first.address,
        "sources": sorted({d for s in rows for d in s.datasets}, key=lambda d: (not d.isdecimal(), d.zfill(9))), "updated": None, "status": "official",
        "problems": [], "records": [s.record() for s in rows],
    }
    for s in rows:
        s.entries.append(e)
    return e


def note(e, code, text="", other=None):
    p = {"code": code, **({"note": text} if text else {})}
    if other is not None:
        p["with"] = other  # an entry, and its id once that is known
    if p not in e["problems"]:
        e["problems"].append(p)


def device_entries(rows):
    """One for each device of the national list, one for each row of the local ones, and those surely the same merged."""
    npa, local, doubtful = [], [], []
    for s in rows:
        for dir, limit in directions(s):
            at, how = s.at, "swapped" if s.swapped else "published"
            if s.better and s.better["betterLatitude"]:
                at, how = (float(s.better["betterLatitude"]), float(s.better["betterLongitude"])), "minutes_and_seconds"
                if not roads.in_taiwan(*at):
                    at, how = None, "unknown"
            (npa if s.npa else local).append({"row": s, "dir": dir, "limit": limit, "at": at, "how": how})
    grid = collections.defaultdict(list)
    for n in npa:
        if n["at"]:
            grid[int(n["at"][0] * 500), int(n["at"][1] * 500)].append(n)
    sure = collections.defaultdict(list)
    for l in local:
        y, x = int(l["at"][0] * 500), int(l["at"][1] * 500)
        for n in (n for dy in (-1, 0, 1) for dx in (-1, 0, 1) for n in grid[y + dy, x + dx]):
            away = roads.metres(l["at"], n["at"])
            if away > 50:
                continue
            why = compare(n, l, away)
            if why == "same":
                sure[id(n)].append(l)
                sure[id(l)].append(n)
            elif why:
                doubtful.append((n, l, away, why))
    entries, done = [], set()
    for n in npa:
        mates = [l for l in sure[id(n)]]
        mate = mates[0] if len(mates) == 1 and len(sure[id(mates[0])]) == 1 else None
        if not mate:
            doubtful += [(n, l, roads.metres(l["at"], n["at"]), "several") for l in mates]
            n["entry"] = entry([n["row"]], n["dir"], n["limit"], n["at"], n["how"])
        else:
            done.add(id(mate))
            dir = n["dir"] if n["dir"]["to"] or not mate["dir"]["to"] else mate["dir"]
            n["entry"] = mate["entry"] = entry([n["row"], mate["row"]], dir, n["limit"] or mate["limit"], n["at"], n["how"])
        entries.append(n["entry"])
    for l in local:
        if id(l) not in done:
            l["entry"] = entry([l["row"]], l["dir"], l["limit"], l["at"], l["how"])
            entries.append(l["entry"])
    # Within one list nothing is merged here; what stands at one spot and looks the same way is worth a look.
    for a in npa:
        for b in grid[int(a["at"][0] * 500), int(a["at"][1] * 500)] if a["at"] else ():
            if (a["row"].file, a["row"].line) < (b["row"].file, b["row"].line) and roads.metres(a["at"], b["at"]) <= 30 \
                    and same_way(a["dir"], b["dir"]) == "same" and a["limit"] == b["limit"]:
                doubtful.append((a, b, roads.metres(a["at"], b["at"]), "same_list"))
    # What has found its other half needs no second one.
    return entries, [(a["entry"], b["entry"], away, why) for a, b, away, why in doubtful
                     if why == "several" or not (a["row"].npa != b["row"].npa and max(len(a["entry"]["records"]), len(b["entry"]["records"])) > 1)]


def same_way(a, b):
    if a["way"] == b["way"] == "one" and a["to"] and b["to"]:
        d = roads.off(a["to"][0], b["to"][0])
        return "same" if d <= 45 else "opposite" if d >= 135 else "across"
    if bool(a["to"]) and a["way"] == "one" or bool(b["to"]) and b["way"] == "one":
        return "unclear"  # one says which way, the other both or nothing
    return "same"


def compare(n, l, away):
    """Whether a camera of the national list and one of a local list are one: "same", the reason for doubt, or None."""
    way, text = same_way(n["dir"], l["dir"]), alike(n["row"].address, l["row"].address)
    limits = l["limit"] is None or n["limit"] == l["limit"]
    speed = "speed" in l["row"].items
    if way == "same" and limits:
        if speed and (away <= 5 and text >= 0.5 or away <= 30 and text >= 0.7) or away <= 5 and text >= 0.9:
            return "same"
        return ("far" if away > 30 else "address") if speed else None
    if not speed or text < 0.5:
        return None
    if way == "same":
        return "limit" if away <= 30 else None
    if way == "unclear":
        return "one_or_both" if away <= 30 else None
    # The other side of the road has a camera of its own; at the very same spot one of the two is wrong.
    return "opposite" if away <= 1 and way == "opposite" else None


def zone_entries(rows, posts):
    """One for each stretch and direction of travel, and one for what remains a single point."""
    of = {}
    for s in rows:
        head = int(s.cells["heading"]) if not s.npa else roads.heading(s.direct)
        of[roads.Row(not s.npa, s.line, s.county, s.address, s.direct, s.at, s.limit or 0, head)] = s
    zones, entries, doubtful = roads.zones_of(list(of), posts), [], []
    for z in zones:
        mine = [of[r] for r in z.rows]
        # The row at the known position first.
        mine.sort(key=lambda s: (roads.metres(s.at, z.here) > 1, s.sort_key()))
        start = z.here if abs(z.at) < 1 else None
        end = z.far if z.how in ("both_ends", "both_ends_no_posts") else z.here if abs(z.at - z.length) < 1 else None
        e = entry(mine, direction("one", [z.heading], 90, "km_posts" if z.how == "one_end" else "ends"), z.limit or None, z.here)
        parts = z.stretch or []
        signs = {p.sign for p in parts if p.sign and p.heading >= 0 and roads.off(p.heading, z.heading) < 90}
        rises = z.id.endswith(":up") if z.id.endswith((":up", ":down")) else signs == {1} if len(signs) == 1 else None
        known = [[*z.here, z.at]] + ([[*z.far, z.far_at]] if z.far and not math.isnan(z.far_at) else [])
        length = None if math.isnan(z.length) else round(z.length, 1)
        e["zone"] = zone(start, end, length, "official" if any(p.row.metres for p in parts) else "km_posts",
                         (min(p.low for p in parts), max(p.high for p in parts)) if parts else None, rises, known, z.checked, None)
        if parts:
            e["zone"]["km"] = [round(parts[0].low, 4), round(parts[0].high, 4)]
        if start and end:
            line = roads.metres(start, end)
            if length and roads.against(length, line):
                note(e, "zone_length_odd", f"里程算出 {length:.0f} 公尺，兩端直線 {line:.0f} 公尺")
        else:
            note(e, "zone_open", "只知道" + ("起點" if start else "終點" if end else "中間一點") + "的位置")
        entries.append(e)
    # What is left: by stretch, or by the name of the place where no kilometres are given.
    groups = []
    for r, s in of.items():
        for part, why in r.outcome:
            if isinstance(part, roads.Zone):
                continue
            for g in groups:
                p, q, _ = g[0]
                if roads.metres(s.at, q.at) > (50 if part else 100) or bool(part) != bool(p):
                    continue
                if part and part.key == p.key and max(abs(part.low - p.low), abs(part.high - p.high)) <= roads.SAME_KM \
                        or not part and alike(s.address, q.address) >= 0.9:
                    g.append((part, s, why[0]))
                    break
            else:
                groups.append([(part, s, why[0])])
    reasons = {"no_kilometres": "資料沒有里程也沒有另一端的位置", "which_end_unknown": "有里程，但判斷不出座標在哪一端",
               "lists_disagree": "兩份資料寫的里程不同", "directions_contradict": "方向互相矛盾", "ends_do_not_fit": "兩端位置和里程不合",
               "rising_unknown": "判斷不出里程往哪邊增加", "length_implausible": "長度不合理"}
    for g in groups:
        mine = list(dict.fromkeys(s for _, s, _ in g))
        dirs = [part_direction(p, s) for p, s, _ in g]
        heads = {h for d in dirs for h in d["to"]}
        if any(d["way"] == "both" for d in dirs) or any(roads.off(a, b) > 90 for a in heads for b in heads):
            dir = next((d for d in dirs if d["way"] == "both" and d["to"]), direction("both", sorted(heads) if len(heads) == 2 else (), 90, "text"))
        else:
            dir = next((d for d in dirs if d["way"] == "one"), dirs[0])
        limits = [s.limit for s in mine if s.limit]
        e = entry(mine, dir, min(limits) if limits else None, mine[0].at)
        part, why = g[0][0], g[0][2]  # one stretch has one reason
        disagree = why == "lists_disagree"
        stated = part and part.high - part.low
        signs = {p.sign for p, _, _ in g if p}
        e["zone"] = zone(None, None, round(stated * 1000, 1) if part and not disagree else None, "km_posts",
                         (part.low, part.high) if part else None, signs == {1} if signs in ({1}, {-1}) else None, [], False, why)
        note(e, "zone_open", reasons[why])
        if disagree:
            note(e, "sources_disagree", "這份寫 " + str(part))
        entries.append(e)
    left = [e for e in entries if e["zone"]["why"]]
    for i, a in enumerate(left):
        for b in left[i + 1:]:
            away = roads.metres((a["lat"], a["lng"]), (b["lat"], b["lng"]))
            if away <= 3000 and a["records"][0]["list"] != b["records"][0]["list"] and alike(a["address"], b["address"]) >= 0.8:
                doubtful.append((a, b, away, "zone_far"))
            elif away <= 100 and a["zone"]["why"] == b["zone"]["why"] == "lists_disagree" and a["road"] == b["road"]:
                doubtful.append((a, b, away, "zone_km"))
    return entries, doubtful


def part_direction(part, s):
    if part is not None and part.heading >= 0:
        return direction("one", [part.heading], 90, "text")
    return directions(s)[0][0]


def zone(start, end, length, how, km, rises, known, checked, why):
    return {
        "start": start and [round(x, 6) for x in start], "end": end and [round(x, 6) for x in end],
        "length": length, "length_how": how if length else None,
        "km": km and [round(x, 4) for x in km], "km_rises": rises,
        "known": [[round(a, 6), round(b, 6), round(c, 1) + 0.0] for a, b, c in known], "ends_checked": checked,
        "line": None, "line_how": None, "why": why,
    }


# ---- problems --------------------------------------------------------------------------

REASONS = {
    "far": "相距 {:.0f} 公尺，其餘相同", "address": "位置相同但地址不同（相距 {:.0f} 公尺）", "limit": "同一位置，兩份資料速限不同（相距 {:.0f} 公尺）",
    "one_or_both": "一份寫單向，另一份是雙向或沒寫（相距 {:.0f} 公尺）", "opposite": "同一位置，兩份資料方向相反",
    "several": "附近有不只一個可能的對象（相距 {:.0f} 公尺）", "same_list": "同一份資料裡，同位置、同方向、同速限（相距 {:.0f} 公尺）",
    "zone_far": "同一區間，兩份資料的位置相距 {:.0f} 公尺", "zone_km": "同一地點，兩份資料的里程不同",
    "junction": "同一路口，取締項目也有相同的（相距 {:.0f} 公尺）", "corrected": "位置更正後和另一份資料的同一地點相距 {:.0f} 公尺",
    "reported": "網友回報的和官方名單的相距 {:.0f} 公尺，可能是同一支",
}


def find_problems(entries, doubtful, rows):
    borders = counties.Counties()
    for e in entries:
        if e["lat"] is None:
            note(e, "no_position", "公布的座標不在這條國道上，也推算不出正確位置" if e["records"][0]["list"] == "npa" else "來源沒有座標，也推算不出位置")
        elif e["county"] in borders.rings:
            away = borders.away(e["county"], e["lat"], e["lng"])
            if away > 100:
                there = borders.of(e["lat"], e["lng"])
                note(e, "county_mismatch", f"資料寫{e['county']}，座標在{there or '海上'}，離{e['county']} " + (f"{away / 1000:.1f} 公里" if away >= 1000 else f"{away:.0f} 公尺"))
        if e["position"] == "minutes_and_seconds":
            note(e, "position_corrected", "公布的座標是度分秒寫法，已換算；和里程相符")
        if e["dir"]["way"] == "unknown" or e["dir"]["way"] == "one" and not e["dir"]["to"]:
            contradict = any(r.get("better", {}).get("heading") == "-1" for r in e["records"]) and e["lat"] is not None
            note(e, "no_heading", "兩份資料方向相反，不採用任何一個" if contradict else
                 "單向，但看不出是哪個方向" if e["dir"]["way"] == "one" else "資料沒有方向，或整理時沒有分出雙向與不明")
            if contradict:
                note(e, "sources_disagree", "方向相反")
        if e["limit"] is None and {"speed", "average"} & set(e["items"]):
            note(e, "no_limit")
        limits = {r["limit"].strip() for r in e["records"]} - {""}
        if len(limits) > 1 and "limit" not in e.get("corrected", []) and not any(roads.LIMIT_EACH_WAY.fullmatch(roads.without_notes(r.get("direct", ""))) for r in e["records"]):
            note(e, "sources_disagree", "速限 " + "、".join(sorted(limits)))
    for a, b, away, why in doubtful:
        code = "sources_disagree" if why in ("limit", "opposite", "zone_far", "zone_km") else "maybe_same"
        note(a, code, REASONS[why].format(away), b)
        note(b, code, REASONS[why].format(away), a)
    # Different places printed with one position: at most one of them can be right.
    spots = collections.defaultdict(list)
    for s in rows:
        if s.npa and not s.average:
            spots[s.at].append(s)
    for same in spots.values():
        for s in same:
            for o in same:
                moved = any("position" in x.entries[0].get("corrected", []) for x in (s, o))
                if s is not o and not moved and alike(s.address, o.address) < 0.8:
                    note(s.entries[0], "shared_position", f"和「{o.address}」座標完全相同", o.entries[0])
    # No straight line is longer than the road: a post further from most of its neighbours than the kilometres allow.
    posts = collections.defaultdict(list)
    for s in rows:
        e = s.entries[0]
        p = None if s.average or e["lat"] is None else roads.fixed_post((e["lat"], e["lng"]), s.county, s.address)
        if p and not p.key.startswith("?"):
            posts[p.key].append((p, e))
    for key, all in posts.items():
        def wrong(p, others):
            near = sorted(((abs(o.post - p.post), roads.metres(p.at, o.at) / 1000) for o, e in others if o is not p), key=lambda x: x[0])[:7]
            return len(near) >= 3 and sum(far > along * 1.02 + 0.5 for along, far in near) > len(near) / 2
        bad = [(p, e) for p, e in all if wrong(p, all)]
        good = [x for x in all if x not in bad]
        for p, e in bad:
            if wrong(p, good):  # not only because its neighbours are wrong
                o = min((o for o, _ in good), key=lambda o: abs(o.post - p.post))
                note(e, "km_mismatch", f"和 {o.post:g}K 的測速點差 {abs(o.post - p.post):.1f} 公里里程，直線卻有 {roads.metres(o.at, p.at) / 1000:.1f} 公里")


# ---- ids -------------------------------------------------------------------------------

def token(e):
    """What an id is recognised by later."""
    z = e.get("zone")
    text = core(e["address"])
    if z and z["km"]:
        text = f"{e['road'] and e['road']['ref'] or text}:{z['km'][0]:.1f}-{z['km'][1]:.1f}"
    return {"family": "zone" if z else "device", "lat": e["lat"], "lng": e["lng"], "way": e["dir"]["way"], "to": e["dir"]["to"],
            "limit": e["limit"], "county": e["county"], "text": text}


def distance(a, b):
    """How unlike two tokens are, or None when they cannot be one place."""
    if a["family"] != b["family"]:
        return None
    if a["way"] == b["way"] == "one" and a["to"] and b["to"]:
        turned = roads.off(a["to"][0], b["to"][0])
        if turned > 60:
            return None
    else:
        turned = 0 if a["way"] == b["way"] and a["to"] == b["to"] else 60
    text = 1 if a["text"] == b["text"] else difflib.SequenceMatcher(None, a["text"], b["text"], False).ratio()
    if a["lat"] is None or b["lat"] is None:
        away = 0 if a["lat"] == b["lat"] else 1000
    else:
        away = roads.metres((a["lat"], a["lng"]), (b["lat"], b["lng"]))
    if away > 30 and text < 0.5 or away > 80 and text < 0.95 or away > 500 and a["county"] != b["county"]:
        return None
    return min(away, 1000) + (1 - text) * 60 + turned / 3 + (0 if a["limit"] == b["limit"] else 8)


def give_ids(entries, registry, today):
    """The ids of the places known already, by [registry], and new ones for the others. Ids are never used twice."""
    known, tokens = registry.setdefault("ids", {}), [token(e) for e in entries]
    near, texts = collections.defaultdict(set), collections.defaultdict(set)
    for id, old in known.items():
        texts[old["text"]].add(id)
        if old["lat"] is not None:
            near[int(old["lat"] * 500), int(old["lng"] * 500)].add(id)
    pairs = []
    for i, t in enumerate(tokens):
        some = set(texts[t["text"]])
        if t["lat"] is not None:
            y, x = int(t["lat"] * 500), int(t["lng"] * 500)
            some.update(*(near[y + dy, x + dx] for dy in (-1, 0, 1) for dx in (-1, 0, 1)))
        for id in some:
            d = distance(t, known[id])
            if d is not None:
                pairs.append((d + (0.5 if "gone" in known[id] else 0), id, i))
    taken = {}
    for _, id, i in sorted(pairs):
        if id not in taken and entries[i]["id"] is None:
            taken[id], entries[i]["id"] = i, id
    new = 0
    for i in sorted((i for i, e in enumerate(entries) if e["id"] is None), key=lambda i: json.dumps(tokens[i], sort_keys=True)):
        salt = 0
        while True:
            seed = json.dumps([tokens[i], salt], sort_keys=True, ensure_ascii=False)
            number, id = int.from_bytes(hashlib.sha256(seed.encode()).digest()[:5]), "tw-"
            for shift in range(35, -1, -5):
                id += "0123456789abcdefghjkmnpqrstvwxyz"[number >> shift & 31]
            if id not in known:
                break
            salt += 1
        entries[i]["id"], known[id], new = id, {"first": today}, new + 1
        taken[id] = i
    gone = 0
    for id, old in known.items():
        if id in taken:
            known[id] = {"first": old["first"], **tokens[taken[id]]}
        elif "gone" not in old:
            old["gone"], gone = today, gone + 1
            # Two that turned out to be one: whoever still knows the old id is led to the other.
            into = min(((d, i) for d, other, i in pairs if other == id), default=None)
            if into and into[0] <= 60:
                old["into"] = entries[into[1]]["id"]
    registry["ids"] = dict(sorted(known.items()))
    return {"kept": len(entries) - new, "new": new, "gone": gone}


# ---- putting it together ---------------------------------------------------------------

# When the lists of extras.json and corrections.json that have no day of their own were fetched. Not the day of the build: it is shown
# to people as the day we last looked. Change it after fetching them again.
FETCHED = "2026-12-27"


def build(rows, sources, registry, today, extras=None):
    posts = [p for p in (roads.fixed_post(s.at, s.county, s.address) for s in rows if not s.average) if p]
    devices, doubt = device_entries([s for s in rows if not s.average])
    zones, more = zone_entries([s for s in rows if s.average], posts)
    entries, doubtful = devices + zones, doubt + more
    if extras:
        added, more = add_extras(extras, posts, devices)
        entries, doubtful = entries + added, doubtful + more
        news = extras.get("corrections", {"sources": {}, "changes": []})
        sources = {**{k: {"fetched": FETCHED, "licence": "OGDL-Taiwan-1.0", **v} for k, v in {**news["sources"], **extras["sources"]}.items()}, **sources}
        gone = {(x["Longitude"], x["Latitude"], x["address"]) for x in extras["delisted"]}
        for e in entries:
            if any((r.get("Longitude"), r.get("Latitude"), r["Address"].strip()) in gone and r["list"] == "npa" for r in e["records"]):
                e["status"] = "maybe_removed"
                note(e, "delisted", extras["delisted_note"])
    # By what the lists say, before any correction: a point that is moved keeps its id, and one it moves to keeps its own.
    before = {id: x.get("gone") for id, x in registry.get("ids", {}).items()}
    changes = give_ids(entries, registry, today)
    if extras:
        add_lanes(entries, extras.get("lanes", []))
        join(entries, doubtful, rows, news, registry, today, before)
        for c in correct(entries, news):
            print("a correction fits no point:", c["id"], *c["of"])
        doubtful += moved_together(entries)
        reports, own = copy.deepcopy(extras.get("community", ([], {})))
        doubtful += add_reports(reports, entries)
        entries += reports
        sources.update({k: {"fetched": v["updated"], **v} for k, v in own.items()})
    find_problems(entries, doubtful, rows)
    for e in entries:
        e["updated"] = e["updated"] or max((sources[d]["updated"] for d in e["sources"] if sources[d]["updated"]), default=None)
        for p in e["problems"]:
            if "with" in p:
                p["with"] = p["with"]["id"]
        e["problems"].sort(key=lambda p: json.dumps(p, sort_keys=True, ensure_ascii=False))
    entries.sort(key=lambda e: e["id"])
    used = {d for e in entries for d in e["sources"]}
    data = {"format": FORMAT, "version": VERSION, "minor": MINOR, "generated": today,
            "sources": {k: v for k, v in sources.items() if k in used}, "points": entries}
    return data, doubtful, changes


def check(data, rows):
    """What must hold of every file written. Returns the faults."""
    faults, points = [], data["points"]
    ids = [e["id"] for e in points]
    if len(set(ids)) != len(ids):
        faults.append("an id is used twice")
    for e in points:
        z = e.get("zone")
        spots = [(e["lat"], e["lng"])] + ([z["start"], z["end"], *(k[:2] for k in z["known"])] if z else [])
        if any(p and p[0] is not None and not roads.in_taiwan(*p) for p in spots):
            faults.append(f"{e['id']}: outside Taiwan")
        if (e["lat"] is None) != any(p["code"] == "no_position" for p in e["problems"]):
            faults.append(f"{e['id']}: position missing without saying so")
        if not set(e["sources"]) <= set(data["sources"]) or not e["records"]:
            faults.append(f"{e['id']}: no source")
        if (e["kind"] == "zone") != (z is not None) or not all(0 <= h < 360 for h in e["dir"]["to"]):
            faults.append(f"{e['id']}: kind or heading")
        if any("with" in p and p["with"] not in ids for p in e["problems"]):
            faults.append(f"{e['id']}: names an unknown point")
    # Every cell of the lists must be found again.
    for name, kind in (("cameras.csv", "npa"), ("points.csv", "local")):
        given = {json.dumps(s.cells, sort_keys=True) for s in rows if s.file == name}
        kept = {json.dumps({k: v for k, v in r.items() if k not in ("list", "better")}, sort_keys=True)
                for e in points for r in e["records"] if r["list"] == kind}
        if given != kept:
            faults.append(f"{name}: {len(given - kept)} rows lost, {len(kept - given)} made up")
    given = {json.dumps({k: v for k, v in s.better.items()}, sort_keys=True) for s in rows if s.better}
    kept = {json.dumps({"Longitude": r["Longitude"].strip(), "Latitude": r["Latitude"].strip(), "direct": r["direct"].strip(), **r["better"]},
                       sort_keys=True) for e in points for r in e["records"] if "better" in r}
    if given != kept:
        faults.append("directions.csv: rows lost")
    faults += [f"{s.file}:{s.line} is in no point" for s in rows if not s.entries]
    return faults


def became(s):
    many = len(s.entries)
    e = s.entries[0]
    if s.average:
        solved = sum(e["zone"]["why"] is None for e in s.entries)
        text = f"區間：{solved} 筆有起點或終點" + (f"、{many - solved} 筆只有單點" if many > solved else "")
        return "zone", text + ("；和其他列合併" if any(len(e["records"]) > 1 for e in s.entries) else "")
    if many > 1:
        return "split", "一列寫兩個方向各自的速限，拆成兩筆"
    other = next((r for r in e["records"] if r["list"] != "county" and (r["list"] == "npa") != s.npa), None)
    if other:
        return "merged", "和" + ("警政署" if not s.npa else "縣市") + "資料的「" + other["Address"].strip() + "」是同一個"
    return ("kept", "") if e["lat"] is not None else ("no_position", "保留，但不知道正確位置，不畫在地圖上")


def table(lines):
    out = io.StringIO()
    csv.writer(out, lineterminator="\n").writerows(lines)
    return "\ufeff" + out.getvalue()  # Excel takes it for Big5 otherwise


def main(folder):
    folder.mkdir(parents=True, exist_ok=True)
    today, ids = datetime.date.today().isoformat(), folder / "ids.json"
    registry = json.loads(ids.read_text("utf-8")) if ids.exists() else {"format": FORMAT + "-ids", "version": 1}
    rows, sources = read_lists(RESOURCES), read_sources(RESOURCES)
    extras = read_extras()
    data, doubtful, changes = build(rows, sources, registry, today, extras)
    faults = check(data, rows)
    if faults:
        sys.exit("nothing written:\n" + "\n".join(faults[:20]))

    def write(name, text):
        part = folder / (name + ".part")
        part.write_text(text, "utf-8", newline="\n")
        part.replace(folder / name)

    write("points.json", json.dumps(data, ensure_ascii=False, separators=(",", ":")))
    write("ids.json", json.dumps(registry, ensure_ascii=False, indent=0))
    outcome = [(s, *became(s)) for s in sorted(rows, key=lambda s: (s.file, s.line))]
    write("rows.csv", table([["file", "line", "outcome", "ids", "why", "address"]] +
                            [[s.file, s.line, what, " ".join(e["id"] for e in s.entries), why, s.address] for s, what, why in outcome]))
    write("doubtful.csv", table([["id_a", "id_b", "metres", "why", "address_a", "address_b"]] + sorted(
        [a["id"], b["id"], round(away), REASONS[why].format(away), a["address"], b["address"]] for a, b, away, why in doubtful)))
    write("index.html", page.html(data, counties.FILE))
    count = collections.Counter
    print("rows", len(rows), dict(count((s.file, what) for s, what, _ in outcome)))
    print("points", len(data["points"]), dict(count(e["kind"] for e in data["points"])), "ids", changes)
    print("problems", dict(count(c for e in data["points"] for c in {p["code"] for p in e["problems"]}).most_common()))
    print("doubtful", len(doubtful), dict(count(why for *_, why in doubtful)))
    print("status", dict(count(e["status"] for e in data["points"])))
    print("levels", dict(count(e["level"] for e in data["points"])), "ways", dict(count(e["dir"]["way"] for e in data["points"])))


if __name__ == "__main__":
    main(pathlib.Path(sys.argv[1]))
