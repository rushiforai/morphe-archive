"""Builds the list of technology enforcement points (科技執法) bundled with the patches.

    python -I -X utf8 patch/tools/tech_enforcement.py <download directory>

There is no national list, so this fetches the police departments' own lists through data.gov.tw, normalises
them and writes points.csv and SOURCE.txt to patch/patches/src/main/resources/tw_tech_enforcement. Files already
in the download directory are used again; give a new one to refresh. Every dataset used is published under the
Open Government Data License, version 1.0, which is checked for each.

It also writes tw_speed_cameras/directions.csv: which way the cameras of the national list look, where the
departments' lists, the kilometre posts or a destination say more than its own column.

Rows without coordinates are left out, never guessed. So are points for parking alone, and speed cameras without
another purpose in the lists of fixed poles, which the national list of speed cameras has.
"""
import collections
import csv
import datetime
import io
import json
import math
import pathlib
import re
import ssl
import sys
import time
import urllib.parse
import urllib.request

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent / "camera_points"))
from roads import lane_limits  # noqa: E402

RESOURCES = pathlib.Path(__file__).resolve().parents[1] / "patches/src/main/resources"
OUT, NATIONAL = RESOURCES / "tw_tech_enforcement", RESOURCES / "tw_speed_cameras"

# Rough bounds: south, north, west, east.
BOUNDS = {
    "臺北市": (24.95, 25.22, 121.45, 121.67), "新北市": (24.67, 25.31, 121.28, 122.02),
    "基隆市": (25.05, 25.20, 121.62, 121.82), "桃園市": (24.58, 25.13, 120.98, 121.48),
    "新竹市": (24.71, 24.86, 120.87, 121.04), "新竹縣": (24.42, 24.95, 120.89, 121.42),
    "苗栗縣": (24.28, 24.75, 120.61, 121.27), "臺中市": (23.99, 24.45, 120.46, 121.46),
    "彰化縣": (23.78, 24.21, 120.23, 120.69), "南投縣": (23.43, 24.28, 120.61, 121.36),
    "雲林縣": (23.50, 23.85, 120.01, 120.74), "嘉義縣": (23.21, 23.65, 120.10, 120.96),
    "嘉義市": (23.43, 23.52, 120.38, 120.51), "臺南市": (22.88, 23.42, 120.02, 120.66),
    "高雄市": (22.47, 23.48, 120.17, 121.05), "屏東縣": (21.89, 22.89, 120.32, 120.91),
    "宜蘭縣": (24.30, 25.02, 121.31, 121.97), "花蓮縣": (23.09, 24.38, 120.98, 121.78),
    "臺東縣": (21.93, 23.45, 120.73, 121.62), "澎湖縣": (23.18, 23.80, 119.30, 119.73),
    "金門縣": (24.36, 24.55, 118.20, 118.51), "國道": (22.40, 25.20, 120.10, 121.90),
}

# What a file lists: "tech" (technology enforcement), "poles" (fixed cameras: only those that do more than
# measure speed), "zone" (average speed). NEWEST takes the latest of several yearly or numbered versions.
NEWEST = -1
NEW_TAIPEI_DISTRICTS = [i for i in range(146343, 146371) if i != 146344]  # that one is gone
SOURCES = [
    (100855, "國道", 0, "tech"), (100856, "國道", 0, "tech"),
    (135957, "臺北市", 0, "tech"), (130111, "臺北市", 0, "poles"),
    (126156, "新北市", 0, "zone"), *((i, "新北市", 0, "poles") for i in NEW_TAIPEI_DISTRICTS),
    (178159, "基隆市", 0, "tech"), (178159, "基隆市", 1, "zone"), (178159, "基隆市", 2, "poles"),
    (178168, "桃園市", 0, "tech"), (25935, "桃園市", 0, "poles"),
    (178144, "新竹市", 0, "tech"), (109336, "新竹縣", 0, "tech"),
    (172178, "苗栗縣", 0, "tech"), (178412, "苗栗縣", 0, "zone"), (172174, "苗栗縣", 0, "poles"),
    (170673, "臺中市", 0, "tech"), (172725, "臺中市", 0, "zone"), (83881, "臺中市", 0, "poles"),
    (172905, "彰化縣", 0, "tech"), (178161, "彰化縣", 0, "zone"), (27969, "彰化縣", 0, "poles"),
    (171261, "南投縣", NEWEST, "zone"), (176021, "南投縣", 0, "tech"), (38357, "南投縣", 0, "poles"),
    (178357, "雲林縣", 0, "tech"), (178358, "雲林縣", 0, "poles"),
    (178140, "嘉義縣", 0, "tech"), (178143, "嘉義縣", 0, "poles"),
    (161852, "嘉義市", 0, "tech"), (52544, "嘉義市", 0, "poles"),
    (139129, "臺南市", 0, "tech"), (53645, "臺南市", 0, "poles"),
    (176561, "高雄市", NEWEST, "tech"), (176555, "高雄市", NEWEST, "tech"), (177827, "高雄市", NEWEST, "tech"),
    (176558, "高雄市", NEWEST, "tech"), (176560, "高雄市", NEWEST, "tech"), (176551, "高雄市", NEWEST, "tech"),
    (176559, "高雄市", NEWEST, "zone"), (176549, "高雄市", NEWEST, "poles"),
    (159972, "屏東縣", 0, "tech"), (128438, "宜蘭縣", 0, "poles"),
    (179389, "臺東縣", 1, "tech"), (179389, "臺東縣", 2, "zone"), (179389, "臺東縣", 0, "poles"),
    (172940, "澎湖縣", 0, "tech"), (156415, "澎湖縣", 0, "poles"),
    (178121, "金門縣", 0, "tech"), (178120, "金門縣", 0, "zone"), (178119, "金門縣", 0, "poles"),
]

# Where two limits, "60/40", are those of the fast and of the slow lane. Elsewhere they may be of cars and lorries.
LIMIT_BY_LANE = {176549}

# ---- fetching --------------------------------------------------------------------------

TLS = ssl.create_default_context()
TLS.set_ciphers("DEFAULT:!DHE:!DH")  # Chiayi County offers a Diffie-Hellman key too small to accept; others remain


def fetch(url, to):
    if not to.exists():
        request = urllib.request.Request(urllib.parse.quote(url, safe=":/?&=%#+"), headers={"User-Agent": "Mozilla/5.0"})
        with urllib.request.urlopen(request, timeout=60, context=TLS) as answer:
            body = answer.read(20_000_000)
        to.write_bytes(body)
        time.sleep(0.3)
    return to.read_bytes()


def version(description):
    """Sorts "115年...第4次公告" and "114年下半年"."""
    year, number = re.search(r"(\d{3})年", description), re.search(r"第(\d+)次", description)
    return int(year[1]) if year else 0, int(number[1]) if number else 2 if "下半年" in description else 1


AGENCIES = {"國道": "內政部警政署國道公路警察局", "臺北市": "臺北市政府警察局交通警察大隊", "基隆市": "基隆市警察局", "新竹市": "新竹市警察局",
            "嘉義市": "嘉義市政府", "宜蘭縣": "宜蘭縣政府", "南投縣": "南投縣政府", "澎湖縣": "澎湖縣政府", "臺東縣": "臺東縣政府",
            "苗栗縣": "苗栗縣警察局", "彰化縣": "彰化縣警察局", "雲林縣": "雲林縣警察局", "嘉義縣": "嘉義縣警察局",
            "金門縣": "金門縣警察局"}  # as named on data.gov.tw; the others are 某某政府警察局


def table(dataset, which, folder):
    meta = json.loads(fetch(f"https://data.gov.tw/api/v2/rest/dataset/{dataset}", folder / f"{dataset}.json"))["result"]
    if meta["license"] != "1":
        sys.exit(f"{dataset}: not under the Open Government Data License 1.0")
    files = [(d["resourceDescription"], url) for d in meta["distribution"] if d["resourceFormat"] == "CSV"
             for url in d["resourceDownloadUrl"].split()]
    at = max(range(len(files)), key=lambda i: version(files[i][0])) if which == NEWEST else which
    body = fetch(files[at][1], folder / f"{dataset}_{at}.csv")
    for encoding in ("utf-8", "cp950"):
        try:
            text = body.decode(encoding).replace("\ufeff", "")
            break
        except UnicodeDecodeError:
            pass
    else:
        sys.exit(f"{dataset}: unknown encoding")
    return meta, [r for r in csv.reader(io.StringIO(text)) if any(c.strip() for c in r)]


def limits(dataset, row):
    """The limit, that of the fast lane where there are two, and the limit of the slow lane; 0 for none."""
    first = re.match(r"\d{2,3}", row["limit"])
    return lane_limits(row["limit"], row["place"], dataset in LIMIT_BY_LANE) or (int(first[0]) if first else 0, 0)


# ---- reading ---------------------------------------------------------------------------

COLUMNS = {
    "both": r"經緯度", "lat": r"緯度?(\(N\)度)?$|^latitude$|^座標$", "lng": r"經度?(\(E\)度)?$|^longitude$",
    "items": r"取締項目|^功能$|^violationtypes$|設備型式|^測照型式$|^ban$", "type": r"種類$",
    "direct": r"拍攝方向|測照方向|測照行向|^direct$", "limit": r"^速限|^限速|^limit$",
    "area": r"^設置區域描述$|^設置路段$|^regionname$|^行政區$",
    "place": r"地點|設置位置|^address$|^location$",
    "startlat": r"^startlatitude$", "startlng": r"^startlongitude$", "endlat": r"^endlatitude$", "endlng": r"^endlongitude$",
}


def rows(cells):
    """The rows as dicts. The names of the columns are in the first line, or below a title."""
    for i, line in enumerate(cells[:4]):
        names = [re.sub(r"\s", "", c) for c in line]
        found = {k: next((n for n, c in enumerate(names) if re.search(p, c, re.I)), None) for k, p in COLUMNS.items()}
        if found["place"] is not None and sum(v is not None for v in found.values()) >= 2:
            break
    else:
        sys.exit(f"no header in {cells[:2]}")
    if found["lat"] is not None and found["lng"] is None:  # one title over two columns
        found["lng"] = found["lat"] + 1
    for line in cells[i + 1:]:
        row = {k: re.sub(r"\s+", " ", line[n]).strip() if n is not None and n < len(line) else "" for k, n in found.items()}
        if (row["place"] or row["lat"]) and row["place"] != "設置地點":
            yield row


KINDS = [
    ("red", r"闖紅燈|紅燈越線"), ("pedestrian", r"讓行人|車不讓人"), ("box", r"淨空"), ("wrongway", r"逆向"),
    ("turn", r"轉彎|左轉|右轉|迴轉|違左|兩段|二段|方向燈"),
    ("lane", r"標誌|標線|號誌|雙白|雙黃|槽化|車道|變換車道|停等區|各項違規|監測|路肩"),
    ("ban", r"禁行|禁駛|限制車種|違規行駛|大型車"), ("sidewalk", r"人行道|行穿道|行人穿越道線"), ("belt", r"安全帶"),
    ("average", r"區間"), ("speed", r"超速|測速"), ("parking", r"停車|違停|上、?下客|攬客"),
]


def kinds(text):
    """What is enforced. "未停讓行人" is no parking."""
    return {k for k, pattern in KINDS if re.search(pattern, text)}


COMPASS = {"北": 0, "東北": 45, "北東": 45, "東": 90, "東南": 135, "南東": 135, "南": 180,
           "西南": 225, "南西": 225, "西": 270, "西北": 315, "北西": 315}
POINT = "([東西南北]{1,2})"


def middle(a, b):
    return (a + ((b - a + 180) % 360 - 180) / 2) % 360


def heading(text):
    """Of the traffic watched, or None for both directions and for text that does not say."""
    text = re.sub(r"[（(].*?[)）]", " ", text)
    if re.search(r"雙向|多向|全向|路口", text):
        return None
    found = set()
    for part in re.split(r"[、/\s]+", text.strip()):
        turn, towards = re.fullmatch(POINT + "[向往]" + POINT + "向?", part), \
            re.fullmatch("往?" + POINT + "(下|上)?(向|方向|車道)?", part)
        if turn and turn[1] in COMPASS and turn[2] in COMPASS and turn[1] != turn[2]:
            # "南向北" comes from the south. "西往南" turns: between the way in and the way out.
            found.add(middle((COMPASS[turn[1]] + 180) % 360, COMPASS[turn[2]]))
        elif towards and towards[1] in COMPASS:
            found.add(COMPASS[towards[1]])
        else:
            return None
    return found.pop() if len(found) == 1 else None


def heading_in(place):
    """The direction a place is described with: "(南往北往八德南路方向)", "國道1號南向40.5公里", "(往西-", "東向"."""
    turn = re.search(POINT + "[向往]" + POINT + "(?=[往)）])", place)
    if turn:
        return heading(turn[0])
    one = set(re.findall(r"(?<![東西南北])([東西南北])向(?![東西南北])|[(（]往([東西南北])(?=[)）-])", place))
    return COMPASS["".join(one.pop())] if len(one) == 1 and "雙向" not in place else None


# Destinations that occur ("往大溪方向"): latitude, longitude and the dataset with that row. 53677 and 40454 are the
# Ministry of the Interior's place names, whose townships have no position, so a school or office in the centre
# stands in; 33425 railway stations; 41755 fishing harbours. Roads and what is not listed stay unknown.
PLACES = {
    "桃園": (24.98888, 121.31449, 33425), "中壢": (24.9631, 121.2194, 53677), "楊梅": (24.9128, 121.1454, 53677),
    "大園": (25.0646, 121.1985, 53677), "觀音": (25.0364, 121.0815, 53677), "新屋": (24.9748, 121.1042, 53677),
    "蘆竹": (25.0499, 121.2665, 53677), "南崁": (25.0415, 121.2973, 53677), "山腳": (25.0858, 121.2870, 53677),
    "員樹林": (24.8821, 121.2679, 53677), "埔心": (24.9193, 121.1835, 53677), "大埔": (25.0326, 121.3788, 53677),
    "長庚": (25.0593, 121.3862, 53677), "迴龍": (25.0199, 121.4102, 53677), "新莊": (25.0340, 121.4518, 53677),
    "石門水庫": (24.8116, 121.2441, 53677), "復興": (24.8180, 121.3514, 53677),
    "大溪": (24.8792, 121.2957, 40454), "龜山": (24.9978, 121.3386, 40454), "八德": (24.9288, 121.2837, 40454),
    "平鎮": (24.9450, 121.2182, 40454), "龍潭": (24.8636, 121.2136, 40454), "新豐": (24.9008, 120.9853, 40454),
    "中原大學": (24.9577, 121.2408, 40454), "士林": (25.0892, 121.5245, 40454), "臺北": (25.0478, 121.5172, 40454),
    "體育大學": (25.0326, 121.3788, 53677),  # as 大埔: the same village, 舊路里
    "永安漁港": (24.989539, 121.011370, 41755),
    "桃園交流道": (25.036861, 121.296971, 100856), "南桃園交流道": (25.000291, 121.283231, 100855),
    "高鐵": (25.0072, 121.2154, 53677),  # as 青埔, where the station is
    "市府": (24.991867, 121.300900, 7320),  # 縣府路與中山路口
}
# Only the opposite way is ruled out for these: 75 degrees either side of the bearing are the way there, and where
# the road runs across it, 75 to 105, which of its two ways is meant cannot be told, so both count.
DESTINATION_WIDTH = 105


def towards(text, at, address):
    """The bearing of the destination, or None when it is unknown or too near to tell."""
    text = re.sub(r"[（(].*?[)）]", "", text).strip()
    name = re.search(r"往([^往]+?)(?:方向)?$|^([^往]+)方向$", text)
    name = (name[1] or name[2]).replace("台北", "臺北") if name else ""
    if name == "下山" and "仰德大道" in address:
        name = "士林"
    if name == "市區":
        name = next((n for n in ("中壢", "龍潭", "臺北") if n + "區" in address or n + "市" in address), "")
    name = re.sub(r"(?<=..)(市區|市|車站)$", "", name)
    place = PLACES.get(name)
    return bearing(at, place) if place and metres(at, place) >= 1000 else None


FREEWAY = re.compile(r"國道([一二三四五六七八九十\d]+)號.*?([東西南北])向([\d.]+) ?公里")
DIGITS = dict(zip("一二三四五六七八九", "123456789"), 十="10")


class Posts:
    """The kilometre posts among the national cameras tell where a freeway really heads."""

    def __init__(self, cameras):
        self.at = collections.defaultdict(list)
        for camera in cameras:
            m = FREEWAY.search(camera["Address"])
            if m and camera["at"]:
                self.at[DIGITS.get(m[1], m[1])].append((float(m[3]), camera["at"]))

    def heading(self, address, at):
        m = FREEWAY.search(address)
        if not m:
            return None
        km, posts = float(m[3]), sorted(self.at[DIGITS.get(m[1], m[1])])
        before = [p for k, p in posts if km - 12 <= k <= km - 0.5]
        after = [p for k, p in posts if km + 0.5 <= k <= km + 12]
        if not before and not after:
            return None
        rising = bearing(before[-1] if before else at, after[0] if after else at)
        return rising if m[2] in "南東" else (rising + 180) % 360  # kilometres count from north and west


NUMBERED = re.compile(r"國道|[省縣市鄉]道|\d ?[甲乙丙丁戊]?線|快速")  # as in SpeedCameraData


def width(address):
    """How far off the direction given traffic may head. "North" on a numbered road is where all of it goes."""
    return 135 if NUMBERED.search(address) else 90


def bearing(a, b):
    return math.degrees(math.atan2((b[1] - a[1]) * math.cos(math.radians(a[0])), b[0] - a[0])) % 360


def metres(a, b):
    return math.hypot((b[0] - a[0]) * 110_750, (b[1] - a[1]) * 111_320 * math.cos(math.radians(a[0])))


def numbers(text):
    return [float(n) for n in re.findall(r"\d+\.\d+", text)]


# The freeway police wrote some positions as degrees, point, minutes and seconds: 121.35433 for 121°35'43.3".
# Read so, each is on the stated freeway at the stated kilometre; as printed they are 10 to 40 km away.
MINUTES_AND_SECONDS = {
    100855: r"大灣交流道|仁德交流道B|木柵交流道|南港系統交流道|福德隧道|萬芳交流道",
    100856: r"桃園交流道南下入口環道|舊正交流道",
}


def degrees(packed):
    whole, rest = f"{packed:.6f}".split(".")
    return int(whole) + int(rest[:2]) / 60 + int(rest[2:]) / 100 / 3600


def positions(dataset, row):
    """Pairs of a point and the end of its stretch, or None."""
    if row["startlat"]:
        return list(zip(zip(numbers(row["startlat"]), numbers(row["startlng"])),
                        zip(numbers(row["endlat"]), numbers(row["endlng"]))))
    if row["both"]:
        pairs = re.findall(r"(\d+\.\d+)\s*,\s*(\d+\.\d+)", row["both"])
        points = [(float(lat), float(lng)) for lng, lat in pairs]
        if len(points) == 2 and "區間" in row["items"]:
            return [(points[0], points[1]), (points[1], points[0])]
        return [(p, None) for p in points]
    lat, lng = numbers(row["lat"]), numbers(row["lng"])
    if not lat or not lng:
        return []
    if re.search(MINUTES_AND_SECONDS.get(dataset, r"(?!)"), row["area"] + row["place"]):
        return [((degrees(lat[0]), degrees(lng[0])), None)]
    return [((lat[0], lng[0]), None)]


def within(county, point):
    south, north, west, east = BOUNDS[county]
    return south <= point[0] <= north and west <= point[1] <= east


# ---- all of it -------------------------------------------------------------------------

def merge(points):
    """One for one place: the same spot in two lists, or twice in one, with directions that go together."""
    kept, grid = [], collections.defaultdict(list)
    for p in sorted(points, key=lambda p: p["heading"] is not None):  # both directions first
        y, x = int(p["at"][0] * 1000), int(p["at"][1] * 1000)
        same = next((k for dy in (-1, 0, 1) for dx in (-1, 0, 1) for k in grid[y + dy, x + dx]
                     if metres(k["at"], p["at"]) <= 30 and (k["heading"] is None or p["heading"] is not None and
                                                         abs((k["heading"] - p["heading"] + 180) % 360 - 180) <= 45)), None)
        if same:
            same["kinds"] |= p["kinds"]
            same["limit"] = same["limit"] or p["limit"]
            if same["limit"] == p["limit"]:
                same["limit_slow"] = same["limit_slow"] or p["limit_slow"]
            same["sources"] |= p["sources"]
        else:
            kept.append(p)
            grid[y, x].append(p)
    return kept


def national():
    with open(NATIONAL / "cameras.csv", encoding="utf-8-sig", newline="") as f:
        cameras = list(csv.DictReader(f))[1:]
    freeways = collections.defaultdict(list)
    for c in cameras:
        c["at"], c["moved"] = (float(c["Latitude"]), float(c["Longitude"])), False
        m = FREEWAY.search(c["Address"])
        if m:
            freeways[m[1]].append((float(m[3]), c))
    # Some freeway positions are degrees, minutes and seconds here too, and one is a junction in Taipei. No straight
    # line is longer than the road, so a position too far from the others for its kilometre is wrong.
    for freeway in freeways.values():
        def fits(km, at, me):
            others = sorted((abs(km - k), metres(at, c["at"]) / 1000) for k, c in freeway if c is not me and c["at"])[:7]
            return sum(far <= along + 0.5 for along, far in others) > len(others) / 2

        wrong = [(km, c) for km, c in freeway if not fits(km, c["at"], c)]
        for km, c in wrong:
            c["at"], c["moved"] = None, True
        for km, c in wrong:  # now against the right ones only
            better = degrees(float(c["Latitude"])), degrees(float(c["Longitude"]))
            c["at"] = better if fits(km, better, c) else None
            print(f"  {c['Address']}: {c['Latitude']},{c['Longitude']} is wrong,", c["at"] or "left out")
    return cameras


def roads(text):
    return set(re.findall(r"[\u4e00-\u9fff]{2}(?:路|街|大道)|\d+ ?[甲乙丙丁戊]?線", text))


def write_directions(cameras, posts, local):
    """What says more about a camera of the national list than its own column, or that nothing can be relied on."""
    grid = collections.defaultdict(list)
    for pole in local:
        grid[round(pole["at"][0] * 500), round(pole["at"][1] * 500)].append(pole)
    count, out = collections.Counter(), []
    for c in cameras:
        at, direct, address = c["at"], c["direct"], c["Address"]
        if not at:
            count["left out"] += 1
            out.append([c["Longitude"], c["Latitude"], direct.strip(), -1, 0, 0, 0])
            continue
        plain, own = re.sub(r"[（(].*?[)）]", " ", direct), heading(direct)
        if len(re.findall(r"\d{2}", plain)) == 2 or own is None and heading(plain.strip()) is not None:
            continue  # "南向60北向70"
        both = bool(re.search("雙向|多向|相向", direct))
        y, x = round(at[0] * 500), round(at[1] * 500)
        same = [p for dy in (-1, 0, 1) for dx in (-1, 0, 1) for p in grid[y + dy, x + dx]
                if metres(at, p["at"]) <= 5]  # the one across the road looks the other way
        if both:  # another device at the junction says nothing about this one
            same = [p for p in same if p["role"] == "poles"]
        theirs = {heading(p["direct"]) if not re.search("雙向", p["place"]) else None for p in same}
        found, why = None, None
        if FREEWAY.search(address):
            found, why = posts.heading(address, at), "kilometre posts"
            w = 110
            if found is None and c["moved"] and own is not None:
                found, w = own, 135
        elif "雙向" in address or "區間" in direct:
            continue  # both, and rows of several stretches
        elif own is not None:
            opposite = len(theirs) == 1 and None not in theirs and abs((own - min(theirs) + 180) % 360 - 180) > 90
            if opposite and any(roads(address) & roads(p["place"]) for p in same):
                found, why, w = -1, "the lists contradict each other", 0
        elif len(theirs) == 1 and None not in theirs:
            found, why, w = theirs.pop(), "local list", width(address)
        else:
            names = [direct] + ([p["direct"] for p in same] if both else [])
            found = next((t for t in (towards(n, at, address) for n in names) if t is not None), None)
            why, w = "destination", DESTINATION_WIDTH
        if found is None:
            count["both directions" if both else "says one way, unknown which" if own is None else "its own column"] += 1
            continue
        count[why] += 1
        out.append([c["Longitude"], c["Latitude"], direct.strip(), round(found) % 360 if found >= 0 else -1, w,
                    *([f"{at[1]:.6f}", f"{at[0]:.6f}"] if c["moved"] else ["", ""])])
    with open(NATIONAL / "directions.csv", "w", encoding="utf-8", newline="") as f:
        csv.writer(f, lineterminator="\n").writerows([["Longitude", "Latitude", "direct", "heading", "width",
                                                              "betterLongitude", "betterLatitude"], *out])
    print("national list:", dict(count))


def main(folder):
    folder.mkdir(parents=True, exist_ok=True)
    points, sources, local = [], {}, []
    cameras = national()
    posts = Posts(cameras)
    for dataset, county, which, role in SOURCES:
        meta, cells = table(dataset, which, folder)
        count, items, seen = collections.Counter(), "", set()
        for row in rows(cells):
            count["rows"] += 1
            items = row["items"] or (items if county == "高雄市" else "")  # merged cells there
            text = items + " " + row["type"] + " " + row["direct"]
            found = positions(dataset, row)
            if not found:
                count["no coordinates"] += 1
                continue
            if re.search(r"雙向|或往", row["place"]):
                row["direct"] = "雙向"  # New Taipei gives one of the two all the same
            if role != "zone" and county != "國道":
                local += [{"at": p if within(county, p) else p[::-1], "direct": row["direct"], "role": role,
                           "place": row["area"] + row["place"]} for p, _ in found]
            what = kinds(text) | ({"average"} if role == "zone" else set())
            if role == "tech" and not what:
                what = {"junction"}  # does not say, or repeats the place
            if not what - {"parking"}:
                count["parking"] += 1
                continue
            if role == "poles" and not what - {"speed", "parking", "average"}:
                count["speed only" if what else "does not say what"] += 1
                continue
            stretch = re.sub(r"[起迄]$", "", row["place"])
            if "average" in what and county == "臺中市" and stretch in seen:
                count["end of a stretch"] += 1
                continue
            seen.add(stretch)
            limit, slow = limits(dataset, row)
            used = 0
            for at, end in found:
                if not within(county, at) and within(county, at[::-1]):
                    at, end = at[::-1], end and end[::-1]
                    count["swapped"] += 1
                if not within(county, at):
                    count["outside the county"] += 1
                    print(f"  outside {county}: {dataset} {row['place']} {at}")
                    continue
                off = width(row["place"])
                if end:
                    way = bearing(at, end)
                elif county == "國道":
                    # The freeway police give the way the camera looks; the place has the carriageway.
                    way = posts.heading(row["place"], at)
                    off = 110 if way is not None else off
                    way = heading_in(row["place"]) if way is None else way
                else:
                    way = heading(row["direct"])
                    if way is None and not re.search("雙向|路口", row["direct"]):
                        way = heading_in(row["place"])
                        if way is None:
                            way = towards(row["direct"], at, county + row["area"] + row["place"])
                            off = DESTINATION_WIDTH if way is not None else off
                used += 1
                points.append({
                    "at": at, "heading": None if way is None else round(way) % 360, "width": off, "kinds": what - {"parking"},
                    "limit": limit, "limit_slow": slow, "county": county, "sources": {dataset},
                    "place": (row["area"] if row["area"] not in row["place"] else "") + row["place"],
                })
            count["used"] += used > 0
        info = sources.setdefault(dataset, {"meta": meta, "county": county, "used": 0})
        info["used"] += count["used"]
        print(county, dataset, role, dict(count))
    merged = merge(points)
    merged.sort(key=lambda p: (list(BOUNDS).index(p["county"]), p["at"]))

    OUT.mkdir(parents=True, exist_ok=True)
    with open(OUT / "points.csv", "w", encoding="utf-8", newline="") as f:
        out = csv.writer(f, lineterminator="\n")
        out.writerow(["Longitude", "Latitude", "heading", "width", "limit", "limit_slow", "kinds", "county", "datasets", "Address"])
        for p in merged:
            out.writerow([f"{p['at'][1]:.6f}", f"{p['at'][0]:.6f}", -1 if p["heading"] is None else p["heading"],
                          0 if p["heading"] is None else p["width"], p["limit"] or "", p["limit_slow"] or "",
                          " ".join(k for k, _ in KINDS + [("junction", "")] if k in p["kinds"]), p["county"],
                          " ".join(map(str, sorted(p["sources"]))), p["place"]])
    when = datetime.date.fromtimestamp(max(f.stat().st_mtime for f in folder.iterdir()))
    lines = [
        "points.csv", f"科技執法設置地點，{when} 取自下列政府開放資料，由 patch/tools/tech_enforcement.py 整理：",
        "統一欄位、換算方向、合併同一地點，略去無座標、只取締停車及固定桿中只測速的項目。",
        "授權：各資料依政府資料開放授權條款（Open Government Data License）第1版進行公眾釋出，",
        "使用者於遵守本條款各項規定之前提下，得利用之。https://data.gov.tw/license",
        "", "Technology enforcement points in Taiwan, a modified compilation of the datasets below as of the date above.",
        "Each is made available under the Open Government Data License, version 1.0 (https://data.gov.tw/en/license).",
        "The agencies do not endorse this app.", "",
    ]
    for dataset, s in sources.items():
        if s["used"]:
            lines.append(f"{AGENCIES.get(s['county'], s['county'] + '政府警察局')} | {s['meta']['title'].strip()} | "
                         f"更新 {s['meta']['modifiedDate'][:10]} | https://data.gov.tw/dataset/{dataset}")
    (OUT / "SOURCE.txt").write_text("\n".join(lines) + "\n", "utf-8", newline="\n")

    print(len(points), "points,", len(merged), "after merging")
    print(collections.Counter(p["county"] for p in merged))
    print("one way", sum(p["heading"] is not None for p in merged))
    write_directions(cameras, posts, local)


if __name__ == "__main__":
    main(pathlib.Path(sys.argv[1]))
