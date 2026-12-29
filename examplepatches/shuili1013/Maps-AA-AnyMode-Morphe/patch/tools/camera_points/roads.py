"""Roads, directions and average speed stretches read out of the addresses, as the app does.

This follows SpeedCameraData.java, RoadNames.java and SpeedZones.java (patch/extensions/maps/src/main/java/tw/maps)
rule by rule, so that the unified file says what the app says. test_camera_points.py compares the two where a JDK is
at hand; a change there needs the same change here until the app reads the unified file itself.
"""
import math
import re
import unicodedata

UNKNOWN, ANY = -2, -1
MISSING = float("nan")


def search(pattern, text):
    return re.search(pattern, text, re.A)


def compile(pattern):  # \d and \s are those of Java
    return re.compile(pattern, re.A)


# ---- distances -------------------------------------------------------------------------

def metres(a, b):
    return math.hypot((b[0] - a[0]) * 110_750, (b[1] - a[1]) * 111_320 * math.cos(math.radians(a[0])))


def bearing(a, b):
    return (math.degrees(math.atan2((b[1] - a[1]) * math.cos(math.radians(a[0])), b[0] - a[0])) + 360) % 360


def off(a, b):
    """Degrees between two headings."""
    return abs((a - b + 540) % 360 - 180)


def nearest(x):
    return math.floor(x + 0.5)


def in_taiwan(lat, lng):
    return 21.5 < lat < 26.6 and 118.0 < lng < 122.6


# ---- the direction, free text (SpeedCameraData) ------------------------------------------

POINT = "([東西南北]{1,2})"
LIMIT_EACH_WAY = compile(POINT + r"向(\d{2,3})" + POINT + r"向(\d{2,3})")
FROM_TO = compile(POINT + "[向往]" + POINT + "向?")
TOWARDS = compile("(?:.*往)?" + POINT + "(?:下|上)?(?:向|方向|車道)?")
NUMBERED_ROAD = compile(r"國道|[省縣市鄉]道|\d ?[甲乙丙丁戊己庚辛壬癸]?線|快速")
BOTH = compile("雙向|多向|相向")
COMPASS = {"北": 0, "東": 90, "南": 180, "西": 270, "東北": 45, "北東": 45, "東南": 135, "南東": 135, "西南": 225,
           "南西": 225, "西北": 315, "北西": 315, "南北": ANY, "北南": ANY, "東西": ANY, "西東": ANY}


LANES = compile(r"快車道\D{0,3}(\d{2,3})\D*?慢車道\D{0,3}(\d{2,3})")
PAIR = compile(r"(\d{2,3})(?:[/／](\d{2,3})|[(（](\d{2,3})[)）])")
SLOW_LANE = compile("[慢側][)）]?車道")
SLOW_IN_PLACE = compile(r"慢車道[速限]{2}(\d{2,3})")


def lane_limits(limit, place, by_lane=False):
    """The limits of the fast and of the slow lane where a row gives both, or None. Two numbers alone may as well be
    those of cars and of lorries, so the place has to name the slow lane, or the list be one that means the lanes."""
    limit = re.sub(r"\s", "", limit)
    both, pair, aside = LANES.search(limit), PAIR.fullmatch(limit), SLOW_IN_PLACE.search(place)
    if both:
        fast, slow = both[1], both[2]
    elif pair and (by_lane or SLOW_LANE.search(place)):
        fast, slow = pair[1], pair[2] or pair[3]
    elif aside and limit.isdecimal():
        fast, slow = limit, aside[1]
    else:
        return None
    return (int(fast), int(slow)) if 10 <= int(slow) < int(fast) <= 130 else None


def without_notes(direct):
    return re.sub(r"[(（].*?[)）]", " ", direct).strip()


def one_heading(s):
    m = FROM_TO.fullmatch(s)
    if m:
        a, b = COMPASS.get(m[1], UNKNOWN), COMPASS.get(m[2], UNKNOWN)
        return b if a >= 0 and b >= 0 and (a + 180) % 360 == b else UNKNOWN
    m = TOWARDS.fullmatch(s)
    return COMPASS.get(m[1], UNKNOWN) if m else UNKNOWN


def read_heading(direct):
    """Degrees, ANY for both directions, or UNKNOWN."""
    plain = without_notes(direct)
    if BOTH.search(direct) or LIMIT_EACH_WAY.fullmatch(plain):
        return ANY
    found = UNKNOWN
    for part in re.split(r"[ \t\n\r\f\v]+", plain):
        one = one_heading(part)
        if one == UNKNOWN:
            return UNKNOWN
        found = one if found in (UNKNOWN, one) else ANY
    return found


def heading(direct):
    return max(ANY, read_heading(direct))


# ---- the road (SpeedCameraData, RoadNames) -----------------------------------------------

NUM = "一二三四五六七八九"
ROAD = compile(rf"國道[{NUM}十\d]+號?(?:甲線?)?|[台臺縣市]道?[{NUM}十\d]+ ?[甲乙丙丁戊己庚辛壬癸]?線"
               r"|\d+ ?[甲乙丙丁戊己庚辛壬癸]?(?:線|縣道|市道)|[\u4e00-\u9fff]{1,6}?(?:大道|公路|路|街)(?:[" + NUM + r"十\d]+段)?")
EXPRESSWAY = compile("([台臺]\\d+[甲乙丙丁戊己庚辛壬癸]?線)(?:西濱|萬瑞)?快速(?:公路|道路)")  # one road
# A county, a district or both: "西屯區" of "西屯區市政路", but nothing of "環市路", "園區三路" and "工業區一路".
HAN = r"[\u4e00-\u9fff]"
DISTRICT = f"(?:[東西南北中]區|{HAN}{{2,3}}?(?<![路街道段業])[區鄉鎮市]|前鎮)"
AREA = compile(f"^(?:..[縣市])?{DISTRICT}?(?![路街])(?={HAN}{{2}})")
# The same where a name begins further on, a park, and two districts of Kaohsiung written without 區.
AREAS = compile(HAN + r"{0,3}科學(?:工業)?園區|(?<![\u4e00-\u9fff\d])(?:(?:..[縣市]" + DISTRICT + "?|" + DISTRICT + ")(?![路街])(?=" + HAN + "{2})"
                "|(?:三民|楠梓)(?=" + HAN + "{2}[" + NUM + "十]?(?:公路|路|街)))")
BETWEEN = compile(r"(與)|(?<=\d)公[里尺]")
# A road as well, but not written so that its name is sure: "台61乙", "市道188號", "南崗一(二)路".
ANOTHER = compile(r"[台臺]\d+(?![\d線STEMS])|[台臺]\d+[STEMS](?!線)|[縣市]道\d+號|中山高|便道|(?<![\u4e00-\u9fff])[路街](?![口段邊旁])"
                  .replace("STEMS", "甲乙丙丁戊己庚辛壬癸"))
# Not the name of a street: "高架道和平東路", "鄉道路", "字路", "一路".
NO_NAME = compile("高架(?!道路$)|[岔字]路|下坡路|快道路|^(?:號|[鄉縣市]道路|[" + NUM + "十]+[路街])")
STREET_END = compile(r"(?:大道|公路|路|街)(?:[" + NUM + r"十\d]+段)?$")


def roads_in(text):
    """The roads named in a text, and "" for one whose name is in doubt: better none than a wrong one."""
    s = AREAS.sub(" ", BETWEEN.sub(r" \1 ", EXPRESSWAY.sub(r"\1", text)))
    found, end = [], 0
    for m in ROAD.finditer(s):
        name = m[0]
        # Longer than a name is: only the end of it was found.
        cut = m.start() > end and re.match(HAN + HAN, s[m.start() - 1:]) and STREET_END.search(name)
        lane = name in found and s[:m.start()].rstrip().endswith("與")  # "中華路與中華路1483巷口" is as much in the lane
        found.append("" if cut or lane or NO_NAME.search(name) else name)
        end = m.end()
    if ANOTHER.search(s):
        found.append("")
    return list(dict.fromkeys(found))


def road(direct, address):
    """The road named with the direction, or else the only one in the address, or ""."""
    found = roads_in(re.sub("往.*", "", without_notes(direct))) \
        or roads_in(without_notes(AREA.sub("", address.strip(), count=1)))
    return found[0] if len(found) == 1 else ""


def road_key(name):
    """N1 for a freeway, T17甲 for a provincial and C191 for a county road, S and the name for a street."""
    if not name or not re.search(r"[\u4e00-\u9fff]", name):
        return ""
    s = re.sub(r"\s", "", name.replace("臺", "台"))
    for d, digit in enumerate(NUM, 1):
        s = s.replace("國道" + digit, f"國道{d}").replace("台" + digit + "線", f"台{d}線")
    m = search(r"國道(\d+)|(中山高)|(福爾摩沙高|北二高|二高)|(蔣渭水高|北宜高)", s)
    if m:
        return "N" + m[1] if m[1] else "N1" if m[2] else "N3" if m[3] else "N5"
    m = search(r"(?:台|省道)(\d+)([甲乙丙丁戊己庚辛壬癸]?)", s)
    if m:
        return "T" + m[1] + m[2]
    m = search(r"(?:[縣市]道?)?(\d{3})([甲乙丙丁戊己庚辛壬癸]?)(?:線|縣道|市道|號)?", s)
    if m:
        return "C" + m[1] + m[2]
    s = re.sub(rf"[\d{NUM}十]+段.*$", "", s)
    return "S" + s if s else ""


def differ(a, b):
    """Whether two names are surely of different roads; a branch and its main road are not."""
    x, y = (re.sub("(?<=^[NTC])(.*)[甲乙丙丁戊己庚辛壬癸]$", r"\1", road_key(n)) for n in (a, b))
    if not x or not y or x == y:
        return False
    return x[0] == "N" or y[0] == "N" or x[0] == y[0]


# ---- average speed stretches (SpeedZones) ------------------------------------------------

SAME_KM, NEAR_KM = 0.15, 0.5
SAME_PLACE_M, ENDS_M = 50, 300
MIN_M, MAX_M = 200, 20_000
NEIGHBOUR_M, STRAIGHT = 10_000, 0.9

IN_WORDS = compile(f"台([{NUM}])(?=[甲乙丙丁戊己庚辛壬癸]?線)")
NUMBERED = r"台\d+[甲乙丙丁戊己庚辛壬癸]?線?|國道\d+號|[縣市]道\d{3}[甲乙丙丁戊己庚辛壬癸]?[號線]?|(?<!\d)\d{3}[甲乙丙丁戊己庚辛壬癸]?(?:線|[縣市]道)|[\u4e00-\u9fff]\d{2,3}線"
ROAD_NUMBER = compile(NUMBERED)
KM = r"(\d+(?:\.\d+)?) ?(K|公里)?(?: ?\+ ?(\d{1,3}(?:\.\d+)?) ?(?:M|公尺)?)?"
STRETCH = compile(r"(?<![\d.])" + KM + r"(?:主線|處)?(?:至|到|~|-|–|—|〜)(?:[\u4e00-\u9fff]*(?:" + NUMBERED + "))?" + KM)
POST = compile("(" + NUMBERED + r")[^\d]{0,8}?(\d+(?:\.\d+)?) ?(?:K|公里)(?: ?\+ ?(\d{1,3}))?")
P = "[東西南北]{1,2}"
WAY = compile(f"{P}[向往]{P}|往{P}(?![\\u4e00-\\u9fff])|{P}向")
OFFICIAL = compile("(" + P + "[往向]" + P + r")[^、;,。]*?偵測距離(\d+(?:\.\d+)?)公尺")


def plain(s):
    t = unicodedata.normalize("NFKC", s).replace("臺", "台").upper().strip()
    return IN_WORDS.sub(lambda m: f"台{NUM.index(m[1]) + 1}", t)


def km(whole, rest):
    return float(whole) + (float(rest) / 1000 if rest else 0)


def county_key(name, county):
    """County roads count their kilometres anew in the next county."""
    key = road_key(name)
    return "?" + county + name if not key or key[0] == "S" else key + county if key[0] == "C" else key


def way(text):
    found = -1
    for m in WAY.finditer(text):
        found = heading(m[0])
    return found


def posted(address):
    return any(c in "KkＫｋ㎞" for c in address) or "公里" in address


class Row:
    """A row of either list that is about average speed."""

    def __init__(self, tech, line, county, address, direct, at, limit, head):
        self.tech, self.line, self.county, self.text = tech, line, plain(county), plain(address)
        self.at, self.limit = at, limit
        self.heading = head
        self.bearing = tech and head >= 0 and head % 45 != 0  # from the source's two ends, not from words
        self.parts, self.metres, self.place, self.outcome = [], {}, None, []
        self._parts()

    def _parts(self):
        for m in OFFICIAL.finditer(self.text):
            if way(m[1]) >= 0:
                self.metres[way(m[1])] = float(m[2])
        name, end = "", 0
        for m in STRETCH.finditer(self.text):
            if m[2] is None and m[5] is None:
                continue  # "12-5號"
            before, after = re.sub(r"^\([^)]*\)", "", self.text[end:m.start()]), self.text[m.end():]
            for r in ROAD_NUMBER.finditer(before):
                name = r[0]
            head, close = way(before), after.find(")")
            if head < 0 and after.startswith("(") and close > 0:
                head = way(after[:close])
            if head < 0:
                head = self.heading
            a, b = km(m[1], m[3]), km(m[4], m[6])
            if a != b:
                self.parts.append(Part(self, name, county_key(name, self.county), a, b, head))
            end = m.end()
        if len({p.b > p.a for p in self.parts}) == 2:  # one stretch written up and one down: one for each way
            for p in self.parts:
                p.sign = 1 if p.b > p.a else -1


class Part:
    """One stretch as one row has it, [a] to [b] as written."""

    def __init__(self, row, name, key, a, b, head):
        self.row, self.road, self.key, self.a, self.b, self.heading = row, name, key, a, b, head
        self.sign = 0 if head < 0 else 1 if b > a else -1
        self.low, self.high = min(a, b), max(a, b)

    def __str__(self):
        return f"{self.road} {self.low if self.a < self.b else self.high:g}K–{self.high if self.a < self.b else self.low:g}K"


class Place:
    """A position and the posts it may be at, in the order they are named."""

    def __init__(self, at, key="", posts=(), post=MISSING):
        self.at, self.key, self.posts, self.post, self.parts = at, key, list(posts), post, []


def fixed_post(at, county, address):
    """The place of a fixed camera with a kilometre post in its address, or None."""
    m = POST.search(plain(address)) if posted(address) else None
    if not m:
        return None
    post = km(m[2], m[3])
    return Place(at, county_key(m[1], plain(county)), [post], post)


def tolerance(length):
    return 100 + 0.02 * length


def against(length, line):
    """How strongly it speaks against two posts [length] metres apart that their positions are [line] metres apart."""
    over = line - length - tolerance(length)
    if over > 0:
        return 2 if over > 500 else 1
    return 2 if length > 8 * line + 200 else 1 if length > 3 * line + 100 else 0


def against_all(p, post, others):
    total = 0
    for o in others:
        if o is p:
            continue
        line = metres(p.at, o.at)
        total += min([2] + [against(abs(x - post) * 1000, line) for x in o.posts]) if math.isnan(o.post) \
            else against(abs(o.post - post) * 1000, line)
    return total


def locate(p, others):
    """Which of its posts a position is at, or NaN when the others on the road do not tell."""
    near = min([NEAR_KM] + [abs(a - b) / 3 + SAME_KM for a in p.posts for b in p.posts if abs(a - b) > SAME_KM * 2])
    best, least = MISSING, math.inf
    for post in p.posts:
        total = against_all(p, post, others)
        if total < least:
            best, least = post, total
    second = min([against_all(p, post, others) for post in p.posts if abs(post - best) > near], default=math.inf)
    return best if second < math.inf and second >= 2 and second >= 3 * least else MISSING


def neighbours(length, line):
    return (length <= NEIGHBOUR_M or line > STRAIGHT * length) and against(length, line) == 0


def rising(p, post, others):
    """The bearing in which kilometres rise at [p] if it is at [post], or -1."""
    low = high = None
    for o in others:
        away = o.post - post
        if o is p or math.isnan(away) or abs(away) < 0.25 or not neighbours(abs(away) * 1000, metres(p.at, o.at)):
            continue
        if away < 0 and (low is None or o.post > low.post):
            low = o
        if away > 0 and (high is None or o.post < high.post):
            high = o
    if low is None and high is None:
        return -1
    if low is None:
        return bearing(p.at, high.at)
    if high is None:
        return bearing(low.at, p.at)
    a, b = math.radians(bearing(low.at, p.at)), math.radians(bearing(p.at, high.at))
    return (math.degrees(math.atan2(math.sin(a) + math.sin(b), math.cos(a) + math.cos(b))) + 360) % 360


class Zone:
    """A stretch for one direction of travel. [at]: metres of [here] from its start; [far_at] those of [far]."""

    def __init__(self, stretch, rows, id, road, length, head, here, at, far, far_at, checked, how):
        self.stretch, self.id, self.road, self.length = stretch, id, road, length
        self.heading, self.here, self.at = nearest(head) % 360, here, at
        self.far, self.far_at, self.checked, self.how = far, far_at, checked, how
        self.rows = list(dict.fromkeys(rows))
        limits = [r.limit for r in rows if r.limit]
        self.limit = min(limits) if limits else 0
        for r in self.rows:
            r.outcome.append((self, how))


def make(stretch, way_name, length, head, here, at, far, far_at, checked, how):
    first = stretch[0]
    id = f"{first.key}:{nearest(first.low * 1000)}-{nearest(first.high * 1000)}:{way_name or nearest(head / 45) % 8}"
    return Zone(stretch, [p.row for p in stretch], id, first.road, length, head, here, at, far, far_at, checked, how)


def official(p, head):
    return next((v for k, v in p.row.metres.items() if off(k, head) < 90), 0)


def between_rows(stretch, start, end, line, zones):
    head = bearing(start.at, end.at)
    here = back = None
    for p in stretch:
        if (p.heading < 0 or off(p.heading, head) < 90) and (here is None or here.heading < 0 or official(p, head) > 0):
            here = p
        if (p.heading < 0 or off(p.heading, head + 180) < 90) and (back is None or back.heading < 0):
            back = p
    if here is None:
        return False
    length = apart = abs(here.a - here.b) * 1000
    if back is not None and (here.b > here.a) != (back.b > back.a):
        apart = abs(here.a - back.a) * 1000
    for p in stretch:
        length = official(p, head) or length
    zones.append(make(stretch, None, length, head, start.at, 0, end.at, apart, against(length, line) == 0, "both_ends"))
    return True


def from_place(stretch, place, others, zones):
    up = rising(place, place.post, others)
    if up < 0:
        for p in place.parts:
            if p.heading < 0 or p.sign == 0:
                continue
            says = (p.heading + (0 if p.sign > 0 else 180)) % 360
            if up >= 0 and off(up, says) > 90:
                return "directions_contradict"
            up = says
    if up < 0:
        return "rising_unknown"
    for sign in (1, -1):
        head = up if sign > 0 else (up + 180) % 360
        here = None
        for p in stretch:
            goes = p.sign in (0, sign) if p.heading < 0 else off(p.heading, head) < 90
            if goes and (here is None or here.sign == 0):
                here = p
        if here is None:
            continue
        start, length = here.low if sign > 0 else here.high, (here.high - here.low) * 1000
        at = sign * (place.post - start) * 1000
        other, far = length if at < length / 2 else 0, None
        for o in others:
            far_at = sign * (o.post - start) * 1000
            between, line = abs(far_at - at), metres(place.at, o.at)
            if not between >= ENDS_M or (far_at > at) != (other > at) or against(between, line) > 0 \
                    or abs(far_at - other) > NEIGHBOUR_M and line <= STRAIGHT * between:
                continue
            if far is None or abs(far_at - other) < abs(sign * (far.post - start) * 1000 - other):
                far = o
        zones.append(make(stretch, "up" if sign > 0 else "down", length, head, place.at, at, far.at if far else None,
                          sign * (far.post - start) * 1000 if far else 0, False, "one_end"))
    return None


def of_stretch(s, others, zones):
    length = (s[0].high - s[0].low) * 1000
    if not MIN_M <= length <= MAX_M:
        return "length_implausible"
    for p in s:
        for q in s:
            if p.row.tech != q.row.tech or p.row.place is q.row.place:
                continue
            line = metres(p.row.at, q.row.at)
            if line < ENDS_M:
                continue
            if against(length, line) > 1:
                return "ends_do_not_fit"
            any_one = between_rows(s, p.row, q.row, line, zones)
            return None if between_rows(s, q.row, p.row, line, zones) or any_one else "directions_contradict"
    one_way = all(p.sign != 0 and p.sign == s[0].sign for p in s)
    for p in s:
        place = p.row.place
        if one_way and p.row.bearing and math.isnan(place.post):
            up, down = rising(place, p.low, others), rising(place, p.high, others)
            is_up, is_down = up >= 0 and off(up, p.heading) < 90, down >= 0 and off(down, p.heading) > 90
            if is_up != is_down:
                place.post = p.low if is_up else p.high
            else:
                zones.append(make(s, None, length, p.heading, p.row.at, 0, None, 0, False, "start_given"))
                return None
    for p in s:
        place = p.row.place
        if p.low - NEAR_KM <= place.post <= p.high + NEAR_KM:
            return from_place(s, place, others, zones)
    return "which_end_unknown"


def zones_of(rows, places):
    """The zones of [rows]; [places] are the fixed cameras with a post. Rows left are given the reason."""
    posts, own, zones, stretches = {}, [], [], []
    for p in places:
        posts.setdefault(p.key, []).append(p)
    for row in rows:
        if not row.parts:
            continue
        key = row.parts[0].key
        named = [x for p in row.parts if p.key == key for x in (p.a, p.b)]
        for p in own:
            if p.key == key and metres(p.at, row.at) <= SAME_PLACE_M:
                row.place = p
        if row.place is None:
            row.place = Place(row.at, key, named)
            own.append(row.place)
            posts.setdefault(key, []).append(row.place)
        else:
            both = []
            for a in row.place.posts:
                for b in named:
                    if abs(a - b) <= SAME_KM and a not in both:
                        both.append(a)
            if len(both) >= 2:
                row.place.posts = both
        row.place.parts += row.parts
    for _ in range(2):
        for p in own:
            p.post = locate(p, posts[p.key])
    for row in rows:
        for p in row.parts:
            same = None
            for s in stretches:
                if s[0].key == p.key and abs(s[0].low - p.low) <= SAME_KM and abs(s[0].high - p.high) <= SAME_KM:
                    same = s
            if same is None:
                stretches.append([p])
            else:
                same.append(p)
    for s in stretches:
        other = next((o for t in stretches if t is not s and t[0].key == s[0].key for p in s for o in t
                      if min(p.high, o.high) - max(p.low, o.low) > SAME_KM and p.row is not o.row and p.sign * o.sign >= 0), None)
        why = ("lists_disagree", other) if other else of_stretch(s, posts[s[0].key], zones)
        if why:
            for p in s:
                p.row.outcome.append((p, why if isinstance(why, tuple) else (why, None)))
    without_posts(rows, zones)
    return zones


def without_posts(rows, zones):
    """Rows without kilometres: zones only where one list has an end for each way."""
    left = [r for r in rows if not r.parts]

    def name(r):
        return re.sub(r"\([^)]*\)?", "", r.text)

    for a in left:
        for b in left:
            line, head = metres(a.at, b.at), bearing(a.at, b.at)
            if a is b or a.tech != b.tech or a.heading < 0 or b.heading < 0 or not ENDS_M <= line <= MAX_M \
                    or off(a.heading, head) >= 90 or off(b.heading, head) <= 90 or name(a) != name(b):
                continue
            same = [r for r in left if min(metres(r.at, a.at), metres(r.at, b.at)) <= 2 * SAME_PLACE_M]
            id = f"{nearest(a.at[0] * 1e4)},{nearest(a.at[1] * 1e4)}:{nearest(head / 45) % 8}"
            zones.append(Zone(None, same, id, road("", a.text), MISSING, head, a.at, 0, b.at, MISSING, False, "both_ends_no_posts"))
    for r in left:
        if not r.outcome:
            r.outcome.append((None, ("no_kilometres", None)))
