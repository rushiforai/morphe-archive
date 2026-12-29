"""Finds cameras the bundled national list lacks, and writes extras.json for build.py.

    python -I -X utf8 patch/tools/camera_points/extras.py <download directory>

The police agency publishes "測速執法設置點" (7320) twice: the file offered on data.gov.tw, which is bundled, and the
one its own search page exports, which differs. Beside them stand the current lists of the departments. So:

  official   in a department's current list for measuring speed, with nothing of ours near and no such address
  pending    only in the search page's file: neither in the bundled one nor in a department's current list
  elsewhere  the same address in the national and a department's list, but at positions far apart
  delisted   New Taipei cameras the national list still has, but the city's newest announcement no longer

New Taipei announces its fixed cameras only as a PDF (https://www.traffic.police.ntpc.gov.tw/lp-3313-27.html), which
is newer than its open data. Put it in the download directory as ntpc_fixed.txt, made with "pdftotext -layout".

Files already in the download directory are used again. All are under the Open Government Data License, version 1.0.
"""
import csv
import io
import json
import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path[:0] = [str(HERE), str(HERE.parent)]
import build
import roads
import tech_enforcement as lists

EXPORT = ("https://opdadm.moi.gov.tw/api/v1/no-auth/resource/api/dataset/EA5E6FCD-B82D-43B7-A5CF-E9893253187E"
          "/resource/8DCE7476-6E48-4186-B07E-262295558731/download")
PENDING = "只在警政署查詢網頁的匯出檔裡，開放資料的最新檔和縣市警察局的名單都沒有。可能已移除、改名或更正過位置"
DELISTED = "警政署名單還有，但新北市警察局 2026-12-04 修訂的公告已經沒有這一支"
NEAR = 60  # metres within which it is taken for a camera we have
SPEED = re.compile("超速|測速")




def local_rows(folder):
    """The rows of the departments' lists of fixed poles that measure speed: dataset, its meta, county, row, position."""
    for dataset, county, which, role in lists.SOURCES:
        if role != "poles":
            continue
        meta, cells = lists.table(dataset, which, folder)
        items = ""
        for row in lists.rows(cells):
            items = row["items"] or (items if county == "高雄市" else "")  # merged cells there
            text = " ".join((items, row["type"], row["direct"], row["place"]))
            for at, _ in lists.positions(dataset, row):
                at = at if lists.within(county, at) else at[::-1]
                if SPEED.search(text) and "平均" not in text and "區間" not in text:
                    yield dataset, meta, county, row, at


def same_place(a, b):
    """Whether two addresses are one, however written. Another number is another place."""
    numbers = lambda s: sorted(re.findall(r"\d+(?:\.\d+)?", build.core(s).replace("2段", "")))
    return build.alike(a, b) >= 0.8 and numbers(a) == numbers(b)


def announced(folder):
    """The addresses in New Taipei's newest announcement. The PDF's own first column is out of step with the others."""
    out = []
    for line in (folder / "ntpc_fixed.txt").read_text("utf-8").splitlines():
        m = re.search(r"(\S{2,3}區\S*?(?:\s\S+?)*?)\s{2,}(?:闖紅燈|超速)", re.sub(r"^\s*\d+\.\s*\S{2}區(?=\s)", "", line))
        if m:
            out.append(re.sub(r"\s", "", m[1]))
    if len(out) < 80:
        sys.exit("ntpc_fixed.txt: not read as expected")
    return out


def national_rows(text):
    return [r for r in csv.DictReader(io.StringIO(text.replace("\ufeff", ""))) if r["Longitude"] != "經度"]


def nearest(at, points):
    return min(roads.metres(at, (p["lat"], p["lng"])) for p in points if p["lat"] is not None)


def main(folder):
    folder.mkdir(parents=True, exist_ok=True)
    rows = build.read_lists(build.RESOURCES)
    points = build.build(rows, build.read_sources(build.RESOURCES), {"format": build.FORMAT + "-ids", "version": 1}, "1970-01-01")[0]["points"]
    npa = [s for s in rows if s.npa]
    seen = json.loads((HERE / "seen.json").read_text("utf-8"))
    out, elsewhere, sources, parking, lanes = [], [], {}, [], []
    city = announced(folder)
    listed = lambda town, address: any(same_place(a, address if town in address else town + address) for a in city)
    delisted = [{"address": s.address, "Longitude": s.cells["Longitude"], "Latitude": s.cells["Latitude"]} for s in npa
                if s.county == "新北市" and not s.average and not listed(s.cells["RegionName"].strip(), s.address)]
    for dataset, meta, county, row, at in local_rows(folder):
        limit, slow = lists.limits(dataset, row)
        if slow and not lists.kinds(row["items"]) - {"speed"}:  # the others are in points.csv
            s = min((s for s in npa if s.county == county and s.limit == limit), key=lambda s: roads.metres(at, s.at), default=None)
            if s and roads.metres(at, s.at) <= NEAR and build.alike(s.address, row["place"]) >= 0.7:
                lanes.append({"of": [s.cells["Longitude"], s.cells["Latitude"], s.address], "dataset": str(dataset), "cells": {
                    "CityName": county, "RegionName": row["area"].replace(county, "").strip(), "Address": row["place"],
                    "Longitude": str(at[1]), "Latitude": str(at[0]), "direct": row["direct"], "limit": str(limit), "limit_slow": str(slow)}})
        same = [s for s in npa if s.county == county and (build.alike(s.address, row["place"]) == 1 or build.core(s.address) == build.core(row["area"] + row["place"]))]
        away = min((roads.metres(at, s.at) for s in same), default=None)
        if away is not None:
            if away > NEAR:
                s = min(same, key=lambda s: roads.metres(at, s.at))
                elsewhere.append({"address": s.address, "Longitude": s.cells["Longitude"], "Latitude": s.cells["Latitude"],
                                  "at": at, "metres": round(away), "dataset": str(dataset)})
        elif re.search(r"[Kk].*至.*[Kk]", row["place"]) or any(s.county == county and build.alike(s.address, row["place"]) >= 0.8 and roads.metres(at, s.at) < 5000 for s in npa):
            continue  # the end of a stretch, or written a little differently
        elif county == "新北市" and not listed("", row["place"]):
            print("no longer announced", row["place"])
        elif nearest(at, points) > NEAR:
            out.append({"list": "county", "status": "official", "datasets": [str(dataset)], "cells": {
                "CityName": county, "RegionName": row["area"].replace(county, "").strip(), "Address": row["place"], "DeptNm": "", "BranchNm": "",
                "Longitude": str(at[1]), "Latitude": str(at[0]), "direct": row["direct"], "limit": str(limit or ""), **({"limit_slow": str(slow)} if slow else {})}})
            sources[str(dataset)] = {"agency": lists.AGENCIES.get(county, county + "政府警察局"), "title": meta["title"],
                                     "updated": meta.get("modifiedDate", "")[:10] or None, "url": f"https://data.gov.tw/dataset/{dataset}"}
    have = {(s.county, build.core(s.address)) for s in npa}
    added = [(float(x["cells"]["Latitude"]), float(x["cells"]["Longitude"])) for x in out]
    # What a department lists there for parking alone was never a speed camera, whatever the older file says.
    for dataset, county, which, role in lists.SOURCES:
        if role == "tech":
            for row in lists.rows(lists.table(dataset, which, folder)[1]):
                if lists.kinds(row["items"]) == {"parking"}:
                    parking += [at for at, _ in lists.positions(dataset, row)]
    for r in national_rows(lists.fetch(EXPORT, folder / "7320_export.csv").decode("utf-8")):
        at = float(r["Latitude"]), float(r["Longitude"])
        if (r["CityName"].strip(), build.core(r["Address"])) in have or nearest(at, points) <= NEAR:
            continue
        if any(roads.metres(at, p) <= NEAR for p in parking) or any(roads.metres(at, p) <= 200 for p in added):
            continue
        if r["CityName"].strip() == "新北市" and not listed(r["RegionName"].strip(), r["Address"]):
            continue  # gone from both newer lists
        out.append({"list": "earlier", "status": "pending", "note": PENDING, "datasets": [build.NPA], "cells": {k: v or "" for k, v in r.items()}})
    out += seen["rows"]
    sources.update(seen["sources"])
    (HERE / "extras.json").write_text(json.dumps({"sources": sources, "rows": out, "elsewhere": elsewhere, "lanes": lanes, "delisted": delisted, "delisted_note": DELISTED}, ensure_ascii=False, indent=1) + "\n", "utf-8", newline="\n")
    for x in out:
        print(x["list"], *(x["cells"][k] for k in ("CityName", "Address", "direct", "limit")), sep=" | ")
    print("delisted", len(delisted), "of", sum(s.county == "新北市" and not s.average for s in npa), *(x["address"] for x in delisted), sep=" | ")
    for x in elsewhere[:0]:
        print("elsewhere", x["metres"], x["address"], x["dataset"])


if __name__ == "__main__":
    main(pathlib.Path(sys.argv[1]))
