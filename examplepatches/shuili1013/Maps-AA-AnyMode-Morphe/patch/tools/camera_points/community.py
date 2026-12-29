"""Points that users reported and somebody checked, as community.json has them. No official list has them.

To add one, write another report into community.json and run build.py, then phone.py. Print an id for it with

    python -I -X utf8 patch/tools/camera_points/community.py

A report has
  id          "c-" and eight characters, never changed and never used again, so that the point stays the same one
  status      "confirmed", or "pending" while nobody has checked it: then it is neither drawn nor announced
  county, town, road, place
  items       what is enforced, in the words of FORMAT.md; "limit" in km/h, or null
  to          the headings of the traffic it watches: one, two for both ways, or none if unknown
  lat, lng    "position" is "approximate" while that is not the pole itself, and "accuracy" how many metres it may be off
  reported    the day, "2026-12-27". "seen": what was seen. "sure": how sure the position is
  gone        optional: the day it was found to be no longer there. The report stays, and makes no point
Never who reported it.
"""
import json
import pathlib
import re
import secrets
import sys

HERE = pathlib.Path(__file__).resolve().parent
FILE, SOURCE, LAYER = HERE / "community.json", "community", "community"
LETTERS = "0123456789abcdefghjkmnpqrstvwxyz"
DAY = re.compile(r"20\d\d-[01]\d-[0-3]\d")
FIELDS = {"id", "status", "county", "town", "road", "place", "items", "limit", "to", "lat", "lng", "position", "accuracy", "reported", "seen", "sure"}


def faults(reports, items):
    """What is wrong with them, [items] being the words known."""
    out = [f"{id} is used twice" for id in {r.get("id") for r in reports} if sum(r.get("id") == id for r in reports) > 1]
    for r in reports:
        wrong = [f"fields {sorted(FIELDS ^ (set(r) - {'gone'}))}"] if set(r) - {"gone"} != FIELDS else [name for name, right in {
            "id": re.fullmatch(f"c-[{LETTERS}]{{8}}", r["id"]),
            "status": r["status"] in ("confirmed", "pending"),
            "place": all(isinstance(r[k], str) and r[k].strip() for k in ("county", "town", "place", "seen", "sure")),
            "items": r["items"] and set(r["items"]) <= set(items) - {"average"},  # a zone needs more than this
            "limit": r["limit"] is None or r["limit"] in range(10, 121, 5),
            "to": len(r["to"]) <= 2 and all(0 <= h < 360 for h in r["to"]),
            "position": r["position"] == "approximate" and r["accuracy"] in range(1, 201) or r["position"] == "published" and r["accuracy"] is None,
            "reported": DAY.fullmatch(r["reported"]) and DAY.fullmatch(r.get("gone", r["reported"])),
        }.items() if not right]
        out += [f"{r.get('id')}: {w}" for w in wrong]
    return out


def read(items, file=FILE):
    """The reports in use as points like those of build.py, and where they are from."""
    data = json.loads(file.read_text("utf-8"))
    wrong = faults(data["reports"], items)
    if wrong:
        sys.exit("community.json:\n" + "\n".join(wrong))
    entries = []
    for r in data["reports"]:
        if "gone" in r:
            continue
        entries.append({
            "id": r["id"], "layer": LAYER, "kind": "speed" if r["items"] == ["speed"] else "enforcement", "items": [i for i in items if i in r["items"]],
            "lat": r["lat"], "lng": r["lng"], "position": r["position"], **({"accuracy": r["accuracy"]} if r["accuracy"] else {}),
            "dir": {"way": ("unknown", "one", "both")[len(r["to"])], "to": r["to"], "width": 90 if r["to"] else None, "how": "text" if r["to"] else None},
            "limit": r["limit"], "road": {"name": r["road"], "ref": None} if r["road"] else None, "level": "unknown",
            "county": r["county"], "town": r["town"], "address": r["place"], "sources": [SOURCE], "updated": r["reported"], "status": r["status"],
            "problems": [], "records": [{
                "list": SOURCE, "CityName": r["county"], "RegionName": r["town"], "Address": r["place"], "Longitude": str(r["lng"]), "Latitude": str(r["lat"]),
                "direct": "、".join(f"往{'北 東北 東 東南 南 西南 西 西北'.split()[round(h / 45) % 8]}" for h in r["to"]),
                "limit": "" if r["limit"] is None else str(r["limit"]), "items": r["seen"], "remark": r["sure"], "reported": r["reported"]}],
        })
    source = {**data["source"], "updated": max((e["updated"] for e in entries), default=None)}
    return entries, {SOURCE: source}


if __name__ == "__main__":
    print("c-" + "".join(secrets.choice(LETTERS) for _ in range(8)))
