"""Tests of build.py and roads.py, with the bundled lists as they are.

    python -X utf8 patch/tools/camera_points/test_camera_points.py
"""
import collections
import copy
import json
import pathlib
import random
import shutil
import subprocess
import sys
import tempfile
import unittest
import unittest.mock

HERE = pathlib.Path(__file__).resolve().parent
sys.path[:0] = [str(HERE), str(HERE.parent)]
import build  # noqa: E402
import community  # noqa: E402
import junctions  # noqa: E402
import kilometres  # noqa: E402
import page  # noqa: E402
import phone  # noqa: E402
import roads  # noqa: E402
import tech_enforcement  # noqa: E402

JOINED = {c["joins"]["id"]: c["id"] for c in json.loads((HERE / "corrections.json").read_text("utf-8"))["changes"] if "joins" in c}
DAY, LATER = "2026-01-01", "2026-02-01"
APP = HERE.parents[1] / "extensions/maps/src/main/java/tw/maps"
SOURCES = build.read_sources(build.RESOURCES)


def lists():
    return build.read_lists(build.RESOURCES)


def again(rows, change=None):
    """The rows as if read anew, each cell after [change]."""
    out = []
    for s in rows:
        cells = dict(s.cells)
        if change:
            change(s, cells)
        n = build.Source(s.file, s.line, cells)
        # directions.csv goes by the position as printed, so it is brought along here.
        n.better = s.better and {**s.better, **{k: cells[k].strip() for k in ("Longitude", "Latitude", "direct")}}
        out.append(n)
    return out


def run(rows, registry, day=DAY):
    data, doubtful, changes = build.build(sorted(rows, key=build.Source.sort_key), SOURCES, registry, day)
    return data, doubtful, changes


def owners(data):
    """The ids by the address and direction the lists have, which the tests do not change."""
    out = collections.defaultdict(set)
    for e in data["points"]:
        for r in e["records"]:
            out[r["Address"], r.get("direct", r.get("heading")), r["limit"], r.get("kinds")].add(e["id"])
    return out


class Whole(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.rows, cls.registry = lists(), {}
        cls.data, cls.doubtful, cls.changes = run(cls.rows, cls.registry)
        cls.points = cls.data["points"]

    def test_everything_is_there(self):
        self.assertEqual([], build.check(self.data, self.rows))

    def test_a_lost_row_is_noticed(self):
        less = copy.deepcopy(self.data)
        less["points"].pop()
        self.assertTrue(build.check(less, self.rows))
        double = copy.deepcopy(self.data)
        double["points"].append(double["points"][0])
        self.assertTrue(build.check(double, self.rows))

    def test_merged_are_of_two_lists(self):
        for e in self.points:
            if e["kind"] != "zone":
                self.assertLessEqual(collections.Counter(r["list"] for r in e["records"]).most_common(1)[0][1], 1)

    def test_unknown_is_said(self):
        for e in self.points:
            codes = {p["code"] for p in e["problems"]}
            self.assertEqual("no_heading" in codes, e["dir"]["way"] == "unknown" or e["dir"]["way"] == "one" and not e["dir"]["to"])
            if e["kind"] == "zone" and not (e["zone"]["start"] and e["zone"]["end"]):
                self.assertIn("zone_open", codes)
            self.assertNotEqual(0, e["limit"])

    def test_the_page_holds_the_data_and_nothing_can_leave_it(self):
        data = copy.deepcopy(self.data)
        data["points"][0]["address"] = "</script><script>alert(1)</script>"
        html = page.html(data, build.counties.FILE)
        self.assertNotIn("alert(1)</script>", html)
        self.assertNotIn("{{", html.split("<script type=")[0])
        inside = html.split('id="points">')[1].split("</script>")[0]
        self.assertEqual(data, json.loads(inside))

    # ---- ids ----

    def same_ids(self, rows, moved=0):
        registry = copy.deepcopy(self.registry)
        data, _, changes = run(rows, registry, LATER)
        self.assertLessEqual(changes["new"] + changes["gone"], moved, changes)
        old, new = owners(self.data), owners(data)
        # Only halves of what was merged before have a new id, and only what is merged now has lost its own.
        merged = {e["id"] for e in self.points if len(e["records"]) > 1}
        for key in set(old) & set(new):
            ids = {registry["ids"][i].get("into", i) for i in old[key]}
            self.assertTrue(ids == new[key] or ids & merged, (key, ids, new[key]))
        self.assertTrue(all("into" in o for o in registry["ids"].values() if "gone" in o))

    def test_ids_the_same_from_the_same(self):
        first, second = {}, {}
        rows = again(self.rows)
        random.Random(1).shuffle(rows)
        run(rows, first)
        run(again(self.rows), second)
        self.assertEqual(first, second)
        self.assertEqual(self.registry, first)

    def test_ids_stay_when_nothing_changes(self):
        self.same_ids(again(self.rows))

    def test_ids_stay_when_positions_move_a_little(self):
        chance = random.Random(2)
        spots = {}  # what is at one position moves together

        def move(s, cells):
            by = spots.setdefault((cells["Longitude"], cells["Latitude"]), (chance.uniform(-6e-5, 6e-5), chance.uniform(-6e-5, 6e-5)))
            if not s.better or s.better["betterLatitude"] == "":
                cells["Longitude"], cells["Latitude"] = f"{float(cells['Longitude']) + by[0]:.6f}", f"{float(cells['Latitude']) + by[1]:.6f}"
        # Up to 10 m. Some pairs that were near enough to be one are two then, or the other way round.
        self.same_ids(again(self.rows, move), moved=25)

    def test_ids_stay_when_addresses_are_written_otherwise(self):
        def write(s, cells):
            cells["Address"] = cells["Address"].replace("臺", "台").replace("(", "（").replace("路口", "路口處").replace("二段", "2段")
        registry = copy.deepcopy(self.registry)
        _, _, changes = run(again(self.rows, write), registry, LATER)
        self.assertLessEqual(changes["new"], 3, changes)

    def test_ids_are_never_used_again(self):
        gone = {r["Address"] for r in random.Random(3).sample([e["records"][0] for e in self.points if e["kind"] == "speed"], 100)}
        registry = copy.deepcopy(self.registry)
        rows = [s for s in again(self.rows) if s.address not in {g.strip() for g in gone}]
        _, _, changes = run(rows, registry, LATER)
        self.assertGreaterEqual(changes["gone"], 95)
        self.assertEqual(0, changes["new"])
        self.assertEqual(set(self.registry["ids"]), set(registry["ids"]))
        _, _, changes = run(again(self.rows), registry, "2026-03-01")  # and when they come back, they are the same
        self.assertEqual({"kept": len(self.points), "new": 0, "gone": 0}, changes)
        self.assertEqual(self.registry, registry)

    # ---- against the app ----

    def test_as_the_app_reads_it(self):
        javac = shutil.which("javac")
        if not javac or not APP.exists():
            self.skipTest("no JDK")
        with tempfile.TemporaryDirectory() as t:
            t = pathlib.Path(t)
            shutil.copytree(APP, t / "src/tw/maps")
            made = subprocess.run([javac, "-encoding", "UTF-8", "-nowarn", "-d", t / "out", "-sourcepath", t / "src", HERE / "AppReads.java"], capture_output=True)
            if made.returncode:
                self.skipTest("the app's sources do not compile: " + made.stderr.decode(errors="replace")[:300])
            r = build.RESOURCES
            subprocess.run([shutil.which("java"), "-cp", t / "out", "tw.maps.AppReads", r / "tw_speed_cameras/cameras.csv", r / "tw_speed_cameras/directions.csv",
                            r / "tw_tech_enforcement/points.csv", t / "app.tsv"], check=True)
            lines = [x.split("\t") for x in (t / "app.tsv").read_text("utf-8").splitlines()]
        zones, cameras = [x[1:] for x in lines if x[0] == "zone"], [x[1:] for x in lines if x[0] == "camera"]
        self.assertGreater(len(cameras), 3000)

        # Each zone of the app is one of ours: length, limit, heading, position and the ends.
        ours = collections.Counter()
        for e in self.points:
            z = e.get("zone")
            if z and z["why"] is None:
                ours[f"{e['lat']:.6f}", f"{e['lng']:.6f}", e["dir"]["to"][0], e["limit"] or 0, None if z["length"] is None else round(z["length"])] += 1
        theirs = collections.Counter((z[5], z[6], int(z[4]), int(z[3]), None if z[2] == "NaN" else round(float(z[2]))) for z in zones)
        self.assertEqual(theirs, ours)

        # Each camera of the app is in a point that says the same or more.
        near = collections.defaultdict(list)
        for e in self.points:
            for r in e["records"]:
                near[round(float(r["Latitude"]), 3)].append((e, r))
            if e["lat"] is not None:
                near[round(e["lat"], 3)] += [(e, r) for r in e["records"]]
        for id, type, lat, lng, heading, width, limit, road, kinds in cameras:
            tech, found = id.startswith("tech:"), False
            for e, r in near[round(float(lat), 3)]:
                if (r["list"] == "local") != tech:
                    continue
                at = (float(r["Latitude"]), float(r["Longitude"])) if not r.get("better", {}).get("betterLatitude") else (e["lat"], e["lng"])
                if abs(at[0] - float(lat)) > 2e-6 or abs(at[1] - float(lng)) > 2e-6:
                    continue
                items = set(kinds.split()) <= set(e["items"])
                own = len(e["records"]) == 1 and e["kind"] != "zone"
                d = e["dir"]
                way = int(heading) == (d["to"][0] if d["way"] == "one" and d["to"] else -1) and (heading == "-1" or int(width) == d["width"])
                if items and (not own or way and int(limit) == (e["limit"] or 0) and (not road or e["road"] and road in e["road"]["name"])):
                    found = True
                    break
            self.assertTrue(found, (id, kinds, heading, limit, road))


class Rules(unittest.TestCase):
    def row(self, file="cameras.csv", **cells):
        base = {"CityName": "臺中市", "RegionName": "", "Address": "北屯區崇德路三段938號前", "DeptNm": "", "BranchNm": "", "Longitude": "120.68", "Latitude": "24.18",
                "direct": "北向南", "limit": "50"} if file == "cameras.csv" else {"Longitude": "120.68", "Latitude": "24.18", "heading": "180", "width": "90", "limit": "50",
                "kinds": "red speed", "county": "臺中市", "datasets": "83881", "Address": "北屯區崇德路三段938號前"}
        return build.Source(file, 2, {**base, **cells})

    def made(self, *rows):
        return build.build(sorted(rows, key=build.Source.sort_key), SOURCES, {}, DAY)

    def test_merging(self):
        both = lambda **cells: len(self.made(self.row(), self.row("points.csv", **cells))[0]["points"])
        self.assertEqual(1, both())
        self.assertEqual(1, both(limit=""))
        self.assertEqual(2, both(limit="60"))
        self.assertEqual(2, both(heading="0"))
        self.assertEqual(2, both(heading="-1", width="0"))
        self.assertEqual(2, both(Latitude="24.1804"))  # 44 m
        self.assertEqual(2, both(Address="北屯區文心路四段100號"))
        self.assertEqual(2, both(kinds="red", Address="北屯區崇德路三段"))

    def test_doubt_is_told_to_both(self):
        data, doubtful, _ = self.made(self.row(), self.row("points.csv", limit="60"))
        self.assertEqual(1, len(doubtful))
        a, b = data["points"]
        self.assertEqual({a["id"], b["id"]}, {p["with"] for e in (a, b) for p in e["problems"]})

    def test_directions(self):
        way = lambda direct, address="中山路": [(d["way"], d["to"]) for d, _ in build.directions(self.row(direct=direct, Address=address))]
        self.assertEqual([("both", [0, 180])], way("南北雙向"))
        self.assertEqual([("both", [])], way("雙向"))
        self.assertEqual([("one", [])], way("單向"))
        self.assertEqual([("one", [])], way("往大鶯路方向"))
        self.assertEqual([("one", [0]), ("one", [180])], sorted(way("南向60北向70")))
        self.assertEqual([("both", [])], way("北向", "中山路（雙向）"))

    def test_level(self):
        for address, level in {"市民高架道下光復南路": "surface", "台61線29.5K(高架)": "elevated", "台61線南下平面50.8K處": "surface", "建國高架道長春路入口": "unknown",
                               "國道一號五楊高架北向64.3公里": "elevated", "左營高架橋(中華陸橋)往南下橋處": "unknown", "中山路": "unknown"}.items():
            self.assertEqual(level, build.level(address), address)

    def test_a_branch_is_not_its_main_road(self):
        e = self.made(self.row(Address="台2己線北向1.1公里"))[0]["points"][0]
        self.assertEqual({"name": "台2己線", "ref": "T2己"}, e["road"])

    def test_a_reader_of_old_data_meets_what_is_new(self):
        """What the rule for adding asks of a reader, as the page does it."""
        html = (HERE / "template.html").read_text("utf-8")
        self.assertIn("skipped++", html)
        self.assertIn("data.version === 1", html)


class Announced(unittest.TestCase):
    """The lists without coordinates: announced.json and junctions.py. Nothing here asks the network."""

    @classmethod
    def setUpClass(cls):
        cls.file = json.loads((HERE / "announced.json").read_text("utf-8"))
        cls.rows, registry = lists(), {}
        run(cls.rows, registry)
        cls.before = copy.deepcopy(registry)
        cls.data, _, cls.changes = build.build(sorted(lists(), key=build.Source.sort_key), SOURCES, registry, LATER, build.read_extras())
        cls.mine = [e for e in cls.data["points"] if any("section" in r for r in e["records"])]

    def test_every_row_is_a_point_or_unresolved(self):
        for file in (HERE / "announced").glob("*.json"):
            spec = json.loads(file.read_text("utf-8"))
            placed = {(r["section"], r["no"]) for e in self.mine for r in e["records"] if r["CityName"] == spec["county"]}
            open_ = {(u["section"], str(u["no"])) for u in self.file["unresolved"] if u["county"] == spec["county"]}
            parking = {(r["section"], str(r["no"])) for r in spec["rows"] if "kinds" not in r and tech_enforcement.kinds(r["items"]) <= {"parking"}}
            self.assertEqual({(r["section"], str(r["no"])) for r in spec["rows"]}, placed | open_ | parking, file.name)
            self.assertFalse((placed | open_) & parking, file.name)

    def test_what_stood_before_stays(self):
        self.assertEqual(0, self.changes["gone"])
        self.assertLessEqual(set(self.before["ids"]) - set(JOINED), {e["id"] for e in self.data["points"]})
        self.assertEqual(len(self.file["rows"]), len(self.mine))

    def test_a_derived_position_is_said_to_be_one(self):
        for e in self.mine:
            self.assertEqual(e["position"] == "junction", junctions.DATASET in e["sources"], e["address"])
            self.assertEqual(e["position"] == "km_posts", kilometres.DATASET in e["sources"], e["address"])
            r = e["records"][0]
            if e["position"] == "junction" and r["Latitude"]:
                self.assertIn("position_corrected", {p["code"] for p in e["problems"]})
            elif e["position"] == "unknown":
                self.assertEqual((None, "pending"), (e["lat"], e["status"]), e["address"])
            elif e["position"] == "published" and not any(p["code"] == "position_corrected" for p in e["problems"]):
                self.assertEqual((round(float(r["Latitude"]), 6), round(float(r["Longitude"]), 6)), (e["lat"], e["lng"]))
            self.assertNotIn("parking", e["items"])

    def test_a_direction_only_where_it_is_written(self):
        for e in self.mine:
            r = e["records"][0]
            if not r["direct"] and "雙向" not in e["address"]:
                self.assertEqual({"way": "unknown", "to": [], "width": None, "how": None}, e["dir"], e["address"])
        self.assertEqual([90], next(e for e in self.mine if "往東方向" in e["address"])["dir"]["to"])

    def test_roads_of_a_place(self):
        names = junctions.road_names
        self.assertEqual([["中山路一段"], ["館前東路"]], names("板橋區中山路1段與館前東路口", "板橋區"))
        self.assertEqual([["學府路一段", "學府路二段"], ["明德路二段"]], names("學府路1段(學府路2段)與明德路2段口", "土城區"))
        self.assertEqual([["和城路一段"], ["中正路589巷"]], names("和城路1段與中正路589巷口", "中和區"))
        self.assertEqual([["文化一路一段"], ["文化一路一段91巷"]], names("文化一路1段91巷口(往桃園)", "林口區"))
        self.assertEqual([["復興北路"], ["民生東路"]], names("復興北路民生東路口"))
        for no_junction in ("福和路92號", "龍米路1段與關渡橋口", "台65線南向12K+260", "國道1號南下林口41B匝道出口"):
            self.assertLess(len(names(no_junction) or []), 2, no_junction)

    def test_roads_that_fit(self):
        self.assertTrue(junctions.fits("文化路", "文化路二段"))
        self.assertFalse(junctions.fits("文化路一段", "文化路二段"))
        self.assertFalse(junctions.fits("中正路", "中正路51巷"))
        self.assertFalse(junctions.fits("中正路二段51巷", "中正路51巷"))

    def test_no_guess(self):
        class Few(junctions.Map):
            def __init__(self, crossings):
                self.all = crossings

            def towns(self, county):
                return {"甲區": "X1"}

            def names(self, county, town):
                return ["東路", "西路", "南路"]

            def crossings(self, county, town, road):
                return self.all.get(road, [])

        at = lambda crossings, place="東路與西路口", town="甲區": junctions.locate(Few(crossings), "新北市", town, place)[0]
        one = ("西路", (25.0, 121.5))
        self.assertEqual((25.0, 121.5), at({"東路": [one]}))
        self.assertIsNone(at({"東路": [one, ("西路", (25.01, 121.5))]}))
        self.assertIsNone(at({}))
        self.assertIsNone(at({"東路": [one]}, "東路與北路口"))
        self.assertIsNone(at({"東路": [one]}, town="乙區"))

    def test_the_check_with_a_second_map(self):
        node = lambda id, lat: {"type": "node", "id": id, "lat": lat, "lon": 121.5}
        way = lambda name, *nodes: {"type": "way", "id": 1, "nodes": nodes, "tags": {"name": name}}
        found = {"elements": [node(1, 25.0), node(2, 25.01), node(3, 25.1), way("東路", 1, 2, 3), way("西路", 1, 2), way("南路", 1), way("北路", 3)]}
        with tempfile.TemporaryDirectory() as folder:
            file = pathlib.Path(folder) / "osm.json"
            answer = unittest.mock.MagicMock()
            answer.__enter__.return_value.read.return_value = json.dumps(found).encode()
            ask = [(i, (25.0, 121.5), [["東路"], [other]]) for i, other in enumerate(("西路", "南路", "北路"))]
            with unittest.mock.patch("urllib.request.urlopen", return_value=answer), unittest.mock.patch("time.sleep"):
                self.assertEqual({0, 1}, junctions.confirmed(file, ask))
                self.assertEqual({0}, junctions.again(file, ask))


class Corrected(unittest.TestCase):
    """corrections.json: what newer announcements say of points we have."""

    @classmethod
    def setUpClass(cls):
        cls.news = json.loads((HERE / "corrections.json").read_text("utf-8"))
        extras, cls.registry = build.read_extras(), {}
        plain = {**extras, "corrections": {"sources": {}, "changes": []}}
        rows = lambda: sorted(lists(), key=build.Source.sort_key)
        cls.before = {e["id"]: e for e in build.build(rows(), SOURCES, cls.registry, DAY, plain)[0]["points"]}
        data, _, cls.changes = build.build(rows(), SOURCES, cls.registry, LATER, extras)
        cls.after = {e["id"]: e for e in data["points"]}

    def test_no_id_is_lost_or_goes_to_another(self):
        self.assertEqual((0, 0), (self.changes["new"], self.changes["gone"]))
        for id, e in self.before.items():
            if id in JOINED:
                self.assertNotIn(id, self.after)
                self.assertTrue(all(r in self.after[JOINED[id]]["records"] for r in e["records"]))
                self.assertEqual((LATER, JOINED[id]), (self.registry["ids"][id]["gone"], self.registry["ids"][id]["into"]))
            else:
                self.assertEqual(e["records"], self.after[id]["records"][:len(e["records"])], id)

    def test_what_was_joined_stays_so(self):
        registry = copy.deepcopy(self.registry)
        data, _, changes = build.build(sorted(lists(), key=build.Source.sort_key), SOURCES, registry, "2026-03-01", build.read_extras())
        self.assertEqual(self.registry, registry)
        self.assertEqual((0, 0), (changes["new"], changes["gone"]))
        self.assertEqual(set(self.after), {e["id"] for e in data["points"]})

    def test_only_what_is_named_has_changed(self):
        for id, e in self.before.items():
            if id in JOINED:
                continue
            new = self.after[id]
            changed = {"position" if k in ("lat", "lng") else k for k in ("lat", "lng", "limit", "items", "zone", "dir") if e.get(k) != new.get(k)}
            self.assertEqual(changed, set(new.get("corrected", [])), id)
            self.assertEqual((e["address"], e["road"]), (new["address"], new["road"]), id)

    def test_every_correction_finds_its_point(self):
        entries = [copy.deepcopy(e) for e in self.before.values()]
        for e in entries:
            e.pop("corrected", None)
        entries = [e for e in entries if e["id"] not in JOINED]
        self.assertEqual([], build.correct(entries, self.news))

    def test_pending_is_never_made_to_warn(self):
        for id, e in self.before.items():
            if e["status"] == "pending":
                self.assertEqual("pending", self.after[id]["status"], id)

    def test_what_users_say_of_a_point_names_them_as_a_source(self):
        said = [e for e in self.after.values() if any(r["list"] == "community" for r in e["records"])]
        self.assertEqual({e["id"] for e in said}, {e["id"] for e in self.after.values() if community.SOURCE in e["sources"]})
        for e in said:
            if "layer" not in e:
                self.assertTrue({r["list"] for r in e["records"]} - {"community"}, e["id"])
                self.assertTrue(phone.for_phone(e)["reported"])
        one = phone.for_phone(self.after["tw-0dgvrbax"])
        self.assertEqual(([270], {"npa": {"items": ["speed"]}}), (one["dir"]["to"], one["lists"]))

    def test_what_is_not_active_says_so(self):
        for e in self.after.values():
            self.assertEqual("active" in e, any(p["code"] == "not_active" for p in e["problems"]), e["address"])
            if "active" in e:
                self.assertRegex(json.dumps(e["active"]), r'^{("from": "20\d\d-\d\d-\d\d"|"suspended": true)}$')

    def test_every_change_has_a_note(self):
        for c in self.news["changes"]:
            self.assertTrue(c["notes"] or "items" in c, c["id"])
            self.assertLessEqual(set(c.get("sources", [])), {*self.news["sources"], *SOURCES, community.SOURCE})


class Lanes(unittest.TestCase):
    """The limit of the slow lane where it has its own."""

    def test_read(self):
        read = roads.lane_limits
        self.assertEqual((60, 40), read("60/40", "甲路", True))
        self.assertEqual((60, 40), read("快車道60機慢車道40", "甲路"))
        self.assertEqual((80, 40), read("80（40）", "台61線91公里快（側）車道與博愛街口處"))
        self.assertEqual((60, 40), read("60/40", "中科路1109之3號前(快、慢車道)"))
        self.assertEqual((70, 40), read("70", "彰化市台74甲線2.2公里(慢車道速限40公里/小時)"))
        # Of cars and lorries, or of the two directions.
        for limit in ("90/80", "大車80/小車90", "大車40、小車50", "砂石車50其他車種60", "50(往北)60(往南)", "南下50、北上60",
                      "40(20噸以上大貨車)50(其他車種)", "80公里（20噸以上大貨車限速70公里）", "60", ""):
            self.assertIsNone(read(limit, "台61線29.3K"), limit)
        self.assertIsNone(read("90", "線西鄉台61線170.11公里(快速道路)(20公噸以上大貨車速限80公里/小時)"))
        self.assertIsNone(read("40/60", "甲路", True))

    def test_in_the_data(self):
        data = build.build(sorted(lists(), key=build.Source.sort_key), SOURCES, {}, DAY, build.read_extras())[0]
        slow = [e for e in data["points"] if "limit_slow" in e]
        self.assertEqual(22, len(slow))
        self.assertEqual({40}, {e["limit_slow"] for e in slow})
        self.assertEqual({(50, 9), (60, 9), (70, 3), (80, 1)}, set(collections.Counter(e["limit"] for e in slow).items()))
        self.assertTrue(all(phone.for_phone(e)["limit_slow"] == 40 for e in slow))
        only = next(e for e in data["points"] if e["id"] == "tw-65jm7gp5")
        self.assertEqual((40, "slow", None), (only["limit"], only["lane"], only.get("limit_slow")))


class Community(unittest.TestCase):
    """community.json: what users reported and no list has."""

    @classmethod
    def setUpClass(cls):
        cls.extras = build.read_extras()
        cls.reports = json.loads(community.FILE.read_text("utf-8"))["reports"]
        cls.rows = sorted(lists(), key=build.Source.sort_key)
        make = lambda extras: build.build(cls.rows if extras is cls.extras else lists(), SOURCES, {}, DAY, extras)[0]
        cls.data, cls.without = make(cls.extras), make({**cls.extras, "community": ([], cls.extras["community"][1])})
        cls.mine = [e for e in cls.data["points"] if e.get("layer") == "community"]

    def test_the_rules(self):
        self.assertEqual([], community.faults(self.reports, build.ITEMS))
        good = self.reports[0]
        for bad in ({"id": "tw-5ay2jesv"}, {"id": "c-5ay2jesl"}, {"items": []}, {"items": ["average"]}, {"limit": 41}, {"to": [360]},
                    {"position": "published"}, {"accuracy": None}, {"reported": "today"}, {"name": "x"}, {"place": " "}, {"gone": "x"}):
            self.assertTrue(community.faults([{**good, **bad}], build.ITEMS), bad)
        self.assertTrue(community.faults([good, good], build.ITEMS))

    def test_they_are_points_with_the_ids_written_and_change_no_other(self):
        self.assertEqual({r["id"] for r in self.reports if "gone" not in r}, {e["id"] for e in self.mine})
        self.assertEqual([], build.check(self.data, self.rows))
        others = [e for e in self.data["points"] if e not in self.mine]
        self.assertEqual(self.without["points"], others)
        for e in self.mine:
            self.assertEqual(["community"], e["sources"])
            self.assertTrue(e["records"][0]["remark"])

    def test_the_phone_gets_two_files(self):
        official, mine = (phone.export(self.data, name) for name in phone.LAYERS)
        self.assertEqual({e["id"] for e in self.mine}, {p["id"] for p in mine["points"]})
        self.assertFalse({e["id"] for e in self.mine} & {p["id"] for p in official["points"]})
        self.assertEqual({"community"}, set(mine["sources"]))
        for file in (official, mine):
            self.assertEqual([], phone.check({**file, "made": ""}, self.data))


if __name__ == "__main__":
    unittest.main()
