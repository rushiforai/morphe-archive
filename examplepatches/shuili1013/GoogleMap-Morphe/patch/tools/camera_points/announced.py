"""Places the enforcement points of announcements that are no open data, and writes announced.json.

    python -I -X utf8 patch/tools/camera_points/announced.py <download directory>

Reads every announced/<name>.json: the rows of one announcement as its document has them, read by hand, with

  county, sources   whose it is; the sources by their id, as in points.json (licence, where not the OGDL)
  source            the id of the announcement itself
  open              optional: an open data set of the same points with positions. "id" is its source, "download" its
                    address, "columns" its names for town, place, lat, lng and direct
  rows              section, no, town, place, items (in the words of the list). Optional: "agency", whose the device is, if not the
                    announcer's; "open_place", how the open
                    data writes it, if otherwise; "junction", what to look up instead of the place; "unresolved", why
                    its position is not to be used; "part_unresolved", a second place of the row that is not found;
                    "lat", "lng", where the announcement itself has them ("lat_printed", "lng_printed", if that was a misprint);
                    "direct", "limit"; "source", if not the spec's; "kinds", what is enforced, where the words of the list
                    are not understood by themselves; "status", if not official; "active", see FORMAT.md; "notes",
                    each a code and a text of the "problems" there

Where the position comes from, in this order:
  km_posts    the kilometre of a freeway (kilometres.py), where the announcement has no position
  junction    the crossing of the named roads (junctions.py), when OpenStreetMap agrees that they cross there, and the
              published position is missing and they cross nowhere else nearby, or more than ON_THE_SPOT and at most FAR from it
  published   the open data's own; so too when that is further away, but the roads cross there as well
  none        otherwise: the row goes to "unresolved" and into no point. Never a guess. Only a pending one becomes a
              point without a position, which is neither drawn nor announced
"""
import collections
import csv
import io
import json
import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path[:0] = [str(HERE), str(HERE.parent)]
import build
import junctions
import kilometres
import roads
import tech_enforcement as lists

ON_THE_SPOT = 20  # metres: what the app lets a camera stand beside the route
FAR = 200  # beyond it the announcement and its position are of two places
TOWARDS = re.compile(r"[(（][^()（）]*?(往[^()（）、]+)[)）]")


def bare(text):
    return re.sub(r"\s", "", roads.plain(text))


def open_rows(spec, folder):
    """The open data by district and place."""
    text = lists.fetch(spec["download"], folder / (spec["id"] + ".csv")).decode("utf-8-sig")
    names = spec["columns"]
    out = {}
    for r in csv.DictReader(io.StringIO(text)):
        r = {k: r[v].strip() for k, v in names.items()}
        out[bare(r["town"]), bare(r["place"]).replace(bare(r["town"]), "", 1)] = r
    return out


def key(row):
    """Two rows with one key are one junction: the district and the roads, in any order."""
    if "lat" in row:
        return row["lat"], row["lng"], row.get("direct")
    names = junctions.road_names(row.get("junction", row["place"]), row["town"])
    return (row["town"], *sorted(n[0] for n in names)) if names and len(names) > 1 else (row["town"], row["section"], row["no"])


def place(file, map, folder):
    """The points of one announcement, and what could not be placed."""
    spec = json.loads(file.read_text("utf-8"))
    county, given = spec["county"], open_rows(spec["open"], folder) if "open" in spec else {}
    unused, found, posts = set(given), [], None
    for r in spec["rows"]:
        at_open = (bare(r["town"]), bare(r.get("open_place", r["place"])))
        unused.discard(at_open)
        r["given"] = {"lat": r["lat"], "lng": r["lng"], "direct": ""} if "lat" in r else given.get(at_open)
        text = r.get("junction", r["place"])
        r["names"], r["km"] = junctions.road_names(text, r["town"]), None
        if county in junctions.COUNTIES:
            r["crossing"], _, r["why"] = junctions.locate(map, county, r["town"], text)
        else:
            posts = posts or kilometres.Posts(folder)
            r["crossing"], r["why"] = None, "不在國道的里程上"
            r["km"] = None if r["given"] else posts.find(r["place"])
    for town, name in sorted(unused):
        print(file.stem, "in the open data alone:", town, name)
    agreed = junctions.confirmed(folder / (file.stem + "_osm.json"), [(i, r["crossing"], r["names"]) for i, r in enumerate(spec["rows"])])
    # Two roads may cross twice, as at an interchange: a published position is right when they cross there too.
    there = junctions.confirmed(folder / (file.stem + "_osm_published.json"), [
        (i, (float(r["given"]["lat"]), float(r["given"]["lng"])), r["names"]) for i, r in enumerate(spec["rows"]) if r["given"]])
    # Without one nothing tells which of two crossings is meant.
    twice = junctions.again(folder / (file.stem + "_osm_wide.json"), [(i, r["crossing"], r["names"]) for i, r in enumerate(spec["rows"]) if not r["given"]])
    groups, unresolved = collections.OrderedDict(), []
    for i, r in enumerate(spec["rows"]):
        g = r["given"]
        published = r["km"] or g and (float(g["lat"]), float(g["lng"]))
        crossing = r["crossing"] if i in agreed and i not in twice else None
        away = roads.metres(published, crossing) if published and crossing else None
        if away and away > FAR and i in there:
            crossing = away = None
        fail = r.get("unresolved") or (not published and not crossing and (r["why"] or ("這兩條路在附近相交不只一次" if i in twice else "兩份地圖的路口位置不一致，沒有第二個來源可確認"))) \
            or (away and away > FAR and f"公布的座標離公布的路口 {away:.0f} 公尺")
        name = {"county": county, "town": r["town"], "place": r["place"], "section": r["section"], "no": r["no"], "items": r["items"]}
        items = set(r["kinds"]) if "kinds" in r else lists.kinds(r["items"]) - {"parking"}
        if not items:  # parking alone
            continue
        if fail:
            unresolved.append({**name, "why": fail})
            if r.get("status") != "pending":
                continue
        if "part_unresolved" in r:
            unresolved.append({**name, **r["part_unresolved"]})
        derived = crossing is not None and (away is None or away > ON_THE_SPOT)
        towards = TOWARDS.search(r["place"]) if "雙向" not in r["place"] else None
        source = r.get("source", spec["source"])
        cells = {"CityName": county, "RegionName": r["town"], "Address": r["place"], "DeptNm": r.get("agency") or spec["sources"][source]["agency"], "BranchNm": "",
                 "items": r["items"], "Longitude": r.get("lng_printed", g["lng"]) if g else "", "Latitude": r.get("lat_printed", g["lat"]) if g else "",
                 "direct": r.get("direct") or g and g["direct"] or (towards[1] if towards else ""), "limit": r.get("limit", ""), "section": r["section"], "no": str(r["no"])}
        sources = [source] + ([spec["open"]["id"]] if g and "lat" not in r else []) + ([junctions.DATASET] if derived else []) + ([kilometres.DATASET] if r["km"] else [])
        x = {"list": "county", "status": r.get("status", "official"), "items": sorted(items, key=build.ITEMS.index), "datasets": sources, "cells": cells,
             "at": None if fail else crossing if derived else published, "position": "unknown" if fail else "junction" if derived else "km_posts" if r["km"] else "published"}
        x["notes"] = []
        if derived and away:
            x["notes"].append(["position_corrected", f"公布的座標離這個路口 {away:.0f} 公尺，兩份地圖的路口位置一致，改用路口的位置"])
        x["notes"] += r.get("notes", [])
        if not x["notes"]:
            del x["notes"]
        if "active" in r:
            x["active"] = r["active"]
        first = groups.setdefault(key(r), x)
        if first is not x:
            first.setdefault("also", []).append(cells)
            first["items"] = sorted({*first["items"], *items}, key=build.ITEMS.index)
            first["datasets"] += [d for d in sources if d not in first["datasets"] and d != junctions.DATASET]
        found.append((away, r["place"]))
    errors = sorted(a for a, _ in found if a is not None)
    print(file.stem, len(spec["rows"]), "rows", len(groups), "points", dict(collections.Counter(x["position"] for x in groups.values())),
          "unresolved", len(unresolved), "| published to crossing: median", round(errors[len(errors) // 2]) if errors else None, "of", len(errors))
    sources = {**spec["sources"], junctions.DATASET: junctions.SOURCE, kilometres.DATASET: kilometres.SOURCE}
    used = {d for x in groups.values() for d in x["datasets"]}
    return {k: v for k, v in sources.items() if k in used}, list(groups.values()), unresolved


def main(folder):
    folder.mkdir(parents=True, exist_ok=True)
    out = {"sources": {}, "rows": [], "unresolved": []}
    for file in sorted((HERE / "announced").glob("*.json")):
        sources, rows, unresolved = place(file, junctions.Map(folder / "nlsc"), folder)
        out["sources"].update(sources)
        out["rows"] += rows
        out["unresolved"] += unresolved
    (HERE / "announced.json").write_text(json.dumps(out, ensure_ascii=False, indent=1) + "\n", "utf-8", newline="\n")
    for x in out["unresolved"]:
        print("unresolved", x["town"], x["place"], x["why"], sep=" | ")


if __name__ == "__main__":
    main(pathlib.Path(sys.argv[1]))
