"""Makes the file phones read out of points.json: the same points and names of fields, without what only people need.

    python -I -X utf8 patch/tools/camera_points/phone.py <folder with points.json>

Run it again whenever points.json has changed. It writes
    patch/patches/src/main/resources/tw_points/official.points   what is patched into Maps, and packed into Pamogug
    <folder>/phone/official.points and latest.json               the two files to publish, once there is an address
and changes neither when the points are the same. See the end of FORMAT.md for what is in it.
"""
import datetime
import gzip
import hashlib
import json
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))  # python -I leaves it out

import build  # noqa: E402
import roads  # noqa: E402

BUNDLED = HERE.parents[1] / "patches/src/main/resources/tw_points/official.points"
FORMAT, VERSION, NPA = "tw-enforcement-points", 1, "7320"


def short(*cells):
    return hashlib.sha256("|".join(cells).encode()).hexdigest()[:10]


def row_keys(r):
    """What Maps knows a row of the national list by: all it reads of it, and where and which way alone."""
    where = [r[k].strip() for k in ("Longitude", "Latitude", "direct")]
    return [short(*where, r["limit"].strip(), r["Address"].strip()), short(*where)]


def source(r):
    """A record as the row it was, or None for one of neither list."""
    if r["list"] not in ("npa", "local"):
        return None
    s = build.Source("cameras.csv" if r["list"] == "npa" else "points.csv", 0, {k: v for k, v in r.items() if k not in ("list", "better")})
    s.better = r.get("better")
    return s


def says(s):
    """What one row says: for each camera of it what is enforced, which way and the limit. The national list is of speed alone."""
    items = (["average"] if s.average else ["speed"]) if s.npa else s.cells["kinds"].split()
    for dir, limit in build.directions(s):
        one = dir["way"] == "one" and dir["to"]
        yield {"items": items, "to": dir["to"] if one else [], "width": dir["width"] if one else None, "limit": limit}


def lists(p):
    """What each list says is enforced there, and which way where that differs from the point: Maps shows the national
    list and the local ones by a switch of their own."""
    out, own = {}, p["dir"]["to"] if p["dir"]["way"] == "one" else []
    for r in p["records"]:
        s = source(r)
        if s and r["list"] not in out:
            all = list(says(s))
            # A row that is two cameras is two points, each with a direction of its own.
            said = next((x for x in all if x["to"] == own), all[0])
            out[r["list"]] = {"items": said["items"]}
            if (said["to"], said["width"]) != (own, p["dir"]["width"] if own else None):
                out[r["list"]].update(to=said["to"], width=said["width"])
    if out and "items" in p.get("corrected", ()):
        # A newer announcement of the county overrules the rows. The national list is of speed alone, so the rest goes
        # with the local ones.
        speed = "average" if p["kind"] == "zone" else "speed"
        if speed not in p["items"]:
            out.pop("npa", None)
        if "local" in out or set(p["items"]) != {speed}:
            out.setdefault("local", {})["items"] = p["items"]
    return out


def poles(p):
    """Every device of a stretch, as its row has it: one stands at each end, and a row may be of both directions."""
    out = []
    for r in p["records"]:
        s = source(r)
        for said in says(s) if s else ():
            at = (p["lat"], p["lng"]) if "position" in p.get("corrected", ()) else s.at
            if "limit" in p.get("corrected", ()):
                said["limit"] = p["limit"]
            out.append({"list": r["list"], "lat": at[0], "lng": at[1], **said, "road": s.road, "address": s.address})
    return [{k: v for k, v in x.items() if v not in (None, "")} for i, x in enumerate(out) if x not in out[:i]]


def zone_road(p):
    """The road as the row with the kilometres writes it, which says more surely than an address which road that is."""
    km = p["zone"]["km"]
    for r in p["records"] if km else ():
        npa = r["list"] == "npa"
        if not npa and r["list"] != "local":
            continue
        direct = r.get("direct", "")
        head = roads.heading(direct) if npa else int(r["heading"])
        row = roads.Row(not npa, 0, r["CityName" if npa else "county"], r["Address"], direct, (0, 0), 0, head)
        for part in row.parts:
            if abs(part.low - km[0]) <= roads.SAME_KM and abs(part.high - km[1]) <= roads.SAME_KM:
                return part.road
    return p["road"]["name"] if p["road"] else ""


def for_phone(p):
    out = {k: p[k] for k in ("id", "kind", "items", "lat", "lng", "limit", "address", "status")}
    out["dir"] = {k: p["dir"][k] for k in ("way", "to", "width")}
    out["road"] = p["road"] and {"name": p["road"]["name"]}
    out.update({k: p[k] for k in ("corrected", "active") if k in p})
    out["lists"] = lists(p)
    if any(r["list"] == "county" for r in p["records"]):
        out["county"] = True
    rows = [row_keys(r) for r in p["records"] if r["list"] == "npa"]
    if rows:
        out["rows"] = rows
    if p["kind"] == "zone":
        z = p["zone"]
        out["zone"] = {k: z[k] for k in ("start", "end", "length", "known", "ends_checked", "why")}
        out["zone"]["road"] = zone_road(p)
        out["zone"]["poles"] = poles(p)
    return {k: v for k, v in out.items() if v is not None}


def export(data):
    """Without the time it was made. A point without a position is of no use on the road; but its rows are named, or
    Maps would take them for new ones when it reads a national list, and put them where they are not."""
    unplaced = [row_keys(r) for p in data["points"] if p["lat"] is None for r in p["records"] if r["list"] == "npa"]
    points = [for_phone(p) for p in data["points"] if p["lat"] is not None]
    return {"format": FORMAT, "version": VERSION, "minor": data["minor"], "layer": "official", "made": None, "generated": data["generated"],
            "sources": data["sources"], "unplaced": unplaced, "points": points}


def pack(file):
    return gzip.compress(json.dumps(file, ensure_ascii=False, separators=(",", ":")).encode(), 9, mtime=0)


def check(file, data):
    faults, ids = [], [p["id"] for p in file["points"]]
    if data["format"] != FORMAT or data["version"] != VERSION:
        faults.append("points.json is of another format")
    if len(ids) < 1000 or len(set(ids)) != len(ids):
        faults.append(f"{len(ids)} points, {len(set(ids))} ids")
    if set(ids) != {p["id"] for p in data["points"] if p["lat"] is not None}:
        faults.append("points lost")
    if not data["sources"].get(NPA, {}).get("fetched"):
        faults.append("no date of the national list")
    for p in file["points"]:
        if not roads.in_taiwan(p["lat"], p["lng"]):
            faults.append(f"{p['id']}: outside Taiwan")
    return faults


def write(to, content):
    to.parent.mkdir(parents=True, exist_ok=True)
    part = to.with_name(to.name + ".part")
    part.write_bytes(content)
    part.replace(to)


def main(folder):
    data = json.loads((folder / "points.json").read_text("utf-8"))
    file = export(data)
    faults = check(file, data)
    if faults:
        sys.exit("nothing written:\n" + "\n".join(faults[:20]))
    # The newer of two files is told by this, also of two made on one day.
    file["made"] = datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
    if BUNDLED.exists():
        old = json.loads(gzip.decompress(BUNDLED.read_bytes()))
        if {**old, "made": None} == {**file, "made": None}:
            file["made"] = old["made"]
    packed = pack(file)
    write(BUNDLED, packed)
    write(folder / "phone/official.points", packed)
    latest = {"format": FORMAT, "version": VERSION, "made": file["made"], "bytes": len(packed),
              "sha256": hashlib.sha256(packed).hexdigest(), "file": "official.points"}
    write(folder / "phone/latest.json", json.dumps(latest, indent=1).encode())
    print(len(file["points"]), "points,", len(packed), "bytes, made", file["made"])


if __name__ == "__main__":
    main(pathlib.Path(sys.argv[1]))
