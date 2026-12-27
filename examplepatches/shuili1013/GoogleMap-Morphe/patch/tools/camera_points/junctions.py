"""Finds where the roads named in an address cross, for lists that give no coordinates. For any county.

    python -I -X utf8 patch/tools/camera_points/junctions.py <download directory> <county> <district or -> <place> ...
    python -I -X utf8 patch/tools/camera_points/junctions.py <download directory> --test <csv with county,town,place,lat,lng>

Asks the National Land Surveying and Mapping Center which roads there are in a district and where they cross
(data.gov.tw 162973 and 167920, Open Government Data License, version 1.0). Answers are kept in the download
directory and used again. --test measures how far that is from positions already known, of what the check with
OpenStreetMap (confirmed) lets pass.

A position is given only where the named roads cross in one place of the named district. When a road is not in the
district's list, the roads do not cross, or they cross in places further apart than SPREAD, there is none, but the reason.
The service knows one crossing of two roads that have two, so a position must also pass confirmed() and, where nothing
else tells which crossing is meant, again(). On the command line "locate" alone answers: check those by eye.
"""
import csv
import hashlib
import json
import pathlib
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
import xml.etree.ElementTree

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))  # python -I leaves it out

import roads  # noqa: E402

API = "https://api.nlsc.gov.tw/"
SOURCE = {"agency": "內政部國土測繪中心", "title": "交叉路口-縣市鄉鎮市區路名查詢交叉路口", "updated": None, "url": "https://data.gov.tw/dataset/167920"}
DATASET = "167920"
CHECK = "https://overpass-api.de/api/interpreter"
AGREE = 50  # metres
ELSEWHERE = 3000  # metres around a crossing in which the same roads may not cross again
SPREAD = 80  # metres between the crossings of one junction: the two carriageways of two wide roads
# The land administration's letters.
COUNTIES = {"臺北市": "A", "臺中市": "B", "基隆市": "C", "臺南市": "D", "高雄市": "E", "新北市": "F", "宜蘭縣": "G", "桃園市": "H", "嘉義市": "I",
            "新竹縣": "J", "苗栗縣": "K", "南投縣": "M", "彰化縣": "N", "新竹市": "O", "雲林縣": "P", "嘉義縣": "Q", "屏東縣": "T", "花蓮縣": "U",
            "臺東縣": "V", "金門縣": "W", "澎湖縣": "X", "連江縣": "Z"}
NUM = "一二三四五六七八九"
NAME = re.compile(rf"([\u4e00-\u9fff]{{1,7}}?(?:大道|公路|路|街))(?!口?交流道)([{NUM}十\d]+段)?(\d+巷)?(\d+弄)?")


class Map:
    """The service, with what it answered before."""

    def __init__(self, folder, wait=0.4):
        self.folder, self.wait, self.known = pathlib.Path(folder), wait, {}
        self.folder.mkdir(parents=True, exist_ok=True)

    def ask(self, *path):
        if path not in self.known:
            file = self.folder / ("_".join(p.replace("/", "-") for p in path) + ".xml")
            if not file.exists():
                request = urllib.request.Request(API + "/".join(urllib.parse.quote(p, safe="/") for p in path), headers={"User-Agent": "Mozilla/5.0"})
                for pause in (10, 60, None):
                    try:
                        with urllib.request.urlopen(request, timeout=60) as answer:
                            body = answer.read(20_000_000)
                        break
                    except OSError:  # it is slow at times
                        if pause is None:
                            raise
                        time.sleep(pause)
                xml.etree.ElementTree.fromstring(body)  # keep nothing that is broken
                file.write_bytes(body)
                time.sleep(self.wait)
            self.known[path] = xml.etree.ElementTree.fromstring(file.read_bytes())
        return self.known[path]

    def towns(self, county):
        return {t.findtext("townname").strip(): t.findtext("towncode01").strip() for t in self.ask("other/ListTown1", COUNTIES[county])}

    def names(self, county, town):
        return [r.findtext("name").strip() for r in self.ask("idc/ListRoadM", COUNTIES[county], town)]

    def crossings(self, county, town, road):
        return [(c.findtext("name").strip(), (float(c.findtext("y")), float(c.findtext("x")))) for c in self.ask("idc/ListRoadCross", COUNTIES[county], town, road)]


def written(name):
    """A road as the map writes it: 台 for 臺, sections in words."""
    s = roads.plain(name).replace(" ", "")
    return re.sub(r"([1-9])(?=段)", lambda m: NUM[int(m[1]) - 1], s)


def road_names(place, town=""):
    """The roads of an address: what each part between "與", "及" and "、" names. In brackets stands the same road's
    other section, or a remark. "埤頭一街、二街" leaves a "二街" no map has. None where a part names no road, as "番子坑橋": such a place is no junction of roads."""
    s = roads.plain(place).replace(" ", "")
    s = re.sub(r"^[^()]{2,3}[縣市](?=.{2,3}[鄉鎮市區])", "", s).replace(written(town), "", 1) if town else re.sub(r"^.{2}區(?:、.{2}區)*", "", s)
    s = re.sub(r"\((?!" + NAME.pattern + r"\))[^)]*\)?", "", s)  # remarks
    parts = [p for p in re.split(r"[與及、/]|(?<=[路街道段巷])和", s) if p]
    out = []
    for part in parts:
        found, end = [], 0
        for m in NAME.finditer(part):
            if part[end:m.start()].strip("()口與近"):
                return None
            found.append(m)
            end = m.end()
        if not found or re.search(r"\d|橋|匝道|交流道|國道|線", part[end:]):
            return None  # a house, a bridge, a ramp: not where two roads cross
        previous = None
        for i, m in enumerate(found):
            inside = part[:m.start()].endswith("(")
            name = "".join(written(g) for g in m.groups() if g)
            if inside and previous is not None:
                out[previous].append(name)
            else:
                out.append([name])
                previous = len(out) - 1
    if len(out) == 1 and re.search(r"\d[巷弄]口", s):
        own = NAME.fullmatch(out[0][0])  # "文化一路1段91巷口": the road and its own lane
        out.insert(0, [(own[1] + (own[2] or "") + (own[3] or "")) if own[4] else own[1] + (own[2] or "")])
    return out


def fits(asked, name):
    """Whether a road of the map is the one asked for. Without a section any section of it is; a lane only as a lane."""
    a, n = NAME.fullmatch(asked), NAME.fullmatch(written(name))
    return bool(a and n) and a[1] == n[1] and a[3] == n[3] and a[4] == n[4] and (not a[2] or a[2] == n[2])


def crossing(map, county, town, a, b):
    """Every point where road [a] crosses [b], each a list of names of one road, and why there is none."""
    towns, points, missing = map.towns(county), [], set()
    plain = {written(k): v for k, v in towns.items()}
    if town and written(town) not in plain:
        return [], f"{county}沒有{town}"
    for code in [plain[written(town)]] if town else towns.values():
        listed = map.names(county, code)
        for one, other in ((a, b), (b, a)):
            mine = [n for n in listed if any(fits(x, n) for x in one)]
            if not mine:
                missing.add(one[0])
            for n in mine:
                points += [at for name, at in map.crossings(county, code, n) if any(fits(x, name) for x in other)]
    if points:
        return points, None
    return [], ("圖資沒有這條路：" + "、".join(sorted(missing)) if town and missing else "這兩條路在圖資裡沒有相交")


def locate(map, county, town, place):
    """The position of a junction, how far apart its crossings are, and None; or None, None and why not."""
    names = road_names(place, town)
    if not names or len(names) < 2:
        return None, None, "不是兩條路的路口"
    points, why = [], None
    for other in names[1:]:
        some, why = crossing(map, county, town, names[0], other)
        if not some:
            return None, None, why
        points += some
    points = sorted(set(points))
    apart = max(roads.metres(p, q) for p in points for q in points)
    if apart > SPREAD:
        return None, apart, f"不只一個可能的位置，最遠相距 {apart:.0f} 公尺"
    return tuple(round(sum(p[i] for p in points) / len(points), 6) for i in (0, 1)), apart, None


def asked(file, parts):
    """The named ways of OpenStreetMap, as name and nodes, and where the nodes are. Kept in [file], by what was asked."""
    if not parts:
        return [], {}
    query = "[out:json][timeout:170];(" + "".join(parts) + ");out body;>;out skel qt;"
    file = file.with_stem(f"{file.stem}_{hashlib.sha256(query.encode()).hexdigest()[:8]}")
    if not file.exists():
        request = urllib.request.Request(CHECK, urllib.parse.urlencode({"data": query}).encode(), {"User-Agent": "junction-check/1.0", "Accept": "*/*"})
        for pause in (30, 90, 180, None):
            try:
                with urllib.request.urlopen(request, timeout=180) as answer:
                    body = answer.read(100_000_000)
                break
            except urllib.error.HTTPError as e:
                if pause is None or e.code not in (429, 504):  # busy, or asked too much of it: wait as it wishes
                    raise
                time.sleep(max(pause, min(600, int(e.headers.get("Retry-After") or 0))))
        if "remark" in json.loads(body):
            sys.exit(f"{file.name}: OpenStreetMap gave up on the question")
        file.write_bytes(body)
        time.sleep(5)
    found = json.loads(file.read_bytes())["elements"]
    return ([(e["tags"]["name"], e["nodes"]) for e in found if e["type"] == "way" and "name" in e.get("tags", {})],
            {e["id"]: (e["lat"], e["lon"]) for e in found if e["type"] == "node"})


def confirmed(file, wanted):
    """Whether OpenStreetMap has the same roads crossing within AGREE metres of each position: [(id, at, names)] to a
    set of ids. Only ever yes or no: its data is under the ODbL, and no position is taken from it."""
    wanted = [w for w in wanted if w[1] and w[2] and len(w[2]) > 1]
    ways, node = asked(pathlib.Path(file), [f"way(around:{AGREE + 50},{at[0]},{at[1]})[highway][name];" for _, at, _ in wanted])
    out = set()
    for id, at, names in wanted:
        on = [{n for name, nodes in ways if any(fits(x, name) for x in road) for n in nodes if roads.metres(at, node[n]) <= AGREE} for road in names]
        # Carriageways drawn apart share no node with the road between them, so a gap of 30 m is let pass.
        if all(any(roads.metres(node[p], node[q]) <= 30 for p in on[0] for q in other) for other in on[1:]):
            out.add(id)
    return out


def again(file, wanted):
    """Those of which the first road crosses another of them once more, further than SPREAD and within ELSEWHERE. The
    service gives one crossing for two names, also where a road has two, as an old road beside its bypass."""
    wanted = [w for w in wanted if w[1] and w[2] and len(w[2]) > 1]
    parts = []
    for _, at, names in wanted:
        stems = "|".join(sorted({NAME.fullmatch(n)[1].replace("台", "[台臺]") for road in names for n in road}))
        parts.append(f'way(around:{ELSEWHERE},{at[0]},{at[1]})[highway][name~"^({stems})"];')
    ways, node = asked(pathlib.Path(file), parts)
    out = set()
    for id, at, names in wanted:
        on = [{n for name, nodes in ways if any(fits(x, name) for x in road) for n in nodes if roads.metres(at, node[n]) <= ELSEWHERE} for road in names]
        if any(roads.metres(at, node[n]) > SPREAD + AGREE for other in on[1:] for n in on[0] & other):
            out.add(id)
    return out


def main(args):
    map = Map(args[0])
    if args[1] != "--test":
        for place in args[3:]:
            print(place, *locate(map, args[1], "" if args[2] == "-" else args[2], place), sep=" | ")
        return
    with open(args[2], encoding="utf-8-sig", newline="") as f:
        rows = list(csv.DictReader(f))
    places = [locate(map, r["county"], r["town"], r["place"]) for r in rows]
    wanted, name = [(i, p[0], road_names(r["place"], r["town"])) for i, (r, p) in enumerate(zip(rows, places))], pathlib.Path(args[2]).stem
    agreed = confirmed(map.folder / (name + "_osm.json"), wanted)
    twice = again(map.folder / (name + "_osm_wide.json"), wanted) & agreed
    agreed -= twice
    errors, none = [], []
    for i, (r, (at, _, why)) in enumerate(zip(rows, places)):
        if at and i not in agreed:
            why = f"{'they cross again nearby' if i in twice else 'OpenStreetMap does not agree'} ({roads.metres(at, (float(r['lat']), float(r['lng']))):.0f} m off)"
        (none.append((why, r["place"])) if i not in agreed else errors.append((roads.metres(at, (float(r["lat"]), float(r["lng"]))), r["place"])))
    errors.sort()
    share = lambda p: errors[min(len(errors) - 1, int(len(errors) * p))][0]
    print(f"found {len(errors)}, median {share(.5):.0f} m, nine of ten within {share(.9):.0f} m, worst {errors[-1][0]:.0f} m; not found {len(none)}")
    print("over 40 m:", *(f"{e:.0f} {p}" for e, p in errors if e > 40), sep="\n  ")
    print("not found:", *(f"{p}: {w}" for w, p in none), sep="\n  ")


if __name__ == "__main__":
    main(sys.argv[1:])
