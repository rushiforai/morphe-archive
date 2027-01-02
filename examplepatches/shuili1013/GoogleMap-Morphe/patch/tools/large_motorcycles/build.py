"""Where large motorcycles may not go, and places to pass through instead, out of OpenStreetMap.

    python build.py <taiwan.pkl> <signs.pkl> <out.json>

Which sections are barred comes from the Directorate General of Highways' and the freeway bureau's own lists (SECTIONS and
OPEN below, checked by hand on 2026-12-30); OSM only gives their lines. The result is a database under the ODbL, apart from
the points: (c) OpenStreetMap contributors.

{"format": "tw-large-motorcycle", "version": 1, "attribution": ..., "barred": [{"id", "road", "whole", "line", "past", "joins", "names"}],
 "along": [{"road", "way", "line"}]}: "whole" is true for a road barred all along (freeways), "line" is an encoded polyline
(1e-5 degrees), "past" are encoded places beside a section, any one of which leads round it; "joins" is the freeway it goes
over into, "names" what it is called if it has no number; "along" are places on an
expressway that is open, in the order they are driven, "way" being N or S.
"""
import heapq, json, math, pickle, re, sys
from collections import defaultdict

SECTIONS = [('65', '土城一', '土城', 1.34), ('74', '草湖', None, 5.235), ('76', '林厝', '中興系統', 6.1), ('78', '古坑', '古坑系統', 4.33), ('82', '嘉義', '水上系統', 2.76), ('88', '五甲系統', '鳳山', 2.4)]
# The viaduct over Dazhong Road in Kaohsiung has no number, so its ways are named: from Huaxia Road to Wenzi Road and from Wenzi
# Road to Wenchuan Road; the rest of it is open. The names are those Google Maps has for it; westbound that is the freeway's. At its east end there is only
# freeway 10. The places are on the street below; asked on 2026-12-31, Google then leaves it by the exit before.
DAZHONG = '高雄大中路高架', '國道10', ['高雄都會區快速道路', '都會快速公路', '大中路高架', '國道10'], [
    ('mr-dazhong-1', (313823901, 38367691), [(22.67910, 120.31426), (22.67966, 120.31252)]),
    ('mr-dazhong-2', (24159889,), [(22.67936, 120.31635), (22.68504, 120.30624)])]
OPEN = {'3甲'}  # The one without a number is the end of freeway 1 at the port of Kaohsiung.
# Asked of Google Maps on 2026-12-31: through these it goes back onto the expressway.
NO_HELP = {('65', '擺接堡路'), ('65', '員安路'), ('65', '大安路'), ('74', '中137'), ('74', '環中東路七段'), ('76', '員南路'), ('88', '中安路')}
LAST = {'出水巷', '中崙五路'}
# Places on the coastal expressway for which Google leaves it, 10 to 26 km the longer; asked on 2026-12-31 with each left out in turn.
OFF = {('N', 23.14036, 120.08920), ('N', 23.18511, 120.09628), ('N', 23.75719, 120.26839), ('N', 23.90203, 120.30298), ('N', 24.31817, 120.56501), ('N', 25.14555, 121.38650), ('N', 25.17954, 121.41941), ('S', 23.21738, 120.10093), ('S', 23.39328, 120.16745), ('S', 23.83692, 120.29113), ('S', 23.99632, 120.37842), ('S', 24.03826, 120.39653), ('S', 24.85943, 120.95001)}
# How far apart the places along an expressway are: with fewer, "avoid highways" leaves it in between.
STEP_KM = 5

D = lambda a, b: math.hypot((a[0] - b[0]) * 111194, (a[1] - b[1]) * 111194 * math.cos(math.radians(a[0])))
length = lambda c: sum(map(D, c, c[1:]))
head = lambda a, b: math.atan2((b[1] - a[1]) * math.cos(math.radians(a[0])), b[0] - a[0])
number = lambda t: {re.sub('台|線', '', r).strip() for r in t.get('ref', '').split(';')}


def off(p, a, b):
    k = math.cos(math.radians(p[0])); x, y = (b[1] - a[1]) * k, b[0] - a[0]; n = x * x + y * y
    t = max(0, min(1, ((p[1] - a[1]) * k * x + (p[0] - a[0]) * y) / n)) if n else 0
    return math.hypot((p[1] - a[1]) * k - t * x, p[0] - a[0] - t * y) * 111194


def thin(c, most=4):
    if len(c) < 3: return c
    d, i = max((off(c[i], c[0], c[-1]), i) for i in range(1, len(c) - 1))
    return thin(c[:i + 1], most)[:-1] + thin(c[i:], most) if d > most else [c[0], c[-1]]


def encoded(c):
    out, last = [], (0, 0)
    for p in c:
        q = tuple(round(v * 1e5) for v in p)
        for v in (q[0] - last[0], q[1] - last[1]):
            v = ~(v << 1) if v < 0 else v << 1
            while v >= 32: out.append(chr((32 | v & 31) + 63)); v >>= 5
            out.append(chr(v + 63))
        last = q
    return ''.join(out)


def joined(ways):
    """Ways of one road put end to end, as far as they go on alone."""
    start, ends = defaultdict(list), defaultdict(int)
    for w in ways: start[w[3][0]].append(w); ends[w[3][-1]] += 1
    left, out = {w[0]: w for w in ways}, []
    for first in sorted(ways, key=lambda w: ends[w[3][0]] == 1):
        if first[0] not in left: continue
        w, line = left.pop(first[0]), list(first[2])
        while True:
            on = [x for x in start[w[3][-1]] if x[0] in left]
            if len(on) != 1: break
            w = left.pop(on[0][0]); line += w[2][1:]
        out.append(line)
    return out


def sections(ways, signs):
    for road, a, b, want in SECTIONS:
        W = [w for w in ways if road in number(w[1]) and w[1]['highway'] in ('motorway', 'trunk')]
        after, pos = defaultdict(list), {}
        for _, _, c, n in W:
            for x, y in zip(n, n[1:]): after[x].append(y)
            pos.update(zip(n, c))
        J = lambda name: [m[0] for m in signs if m[1]['highway'] == 'motorway_junction' and m[0] in pos and m[1].get('name') == name + '交流道']

        def walk(s, ends, most=9000):
            q, seen, last = [(0, s, None)], {}, s
            while q:
                d, x, f = heapq.heappop(q)
                if x in seen: continue
                seen[x], last = (d, f), x
                if x in ends and x != s or not after[x] and not ends: break
                for y in after[x]:
                    if d < most: heapq.heappush(q, (d + D(pos[x], pos[y]), y, x))
            else:
                if ends: return None
            out, x = [], last
            while x is not None: out.append(x); x = seen[x][1]
            return seen[last][0], out[::-1]

        def across(line, at):
            h = head(pos[line[at - 1]], pos[line[at]]) if at else head(pos[line[0]], pos[line[1]])
            c = [(D(pos[line[at]], pos[x]), x) for x in list(after) if after[x] and D(pos[line[at]], pos[x]) < 120 and math.cos(head(pos[x], pos[after[x][0]]) - h) < -.7]
            return min(c)[1]

        A, B = J(a), J(b) if b else []
        found = [k for x in A for k in [walk(x, set(B))] if k] or [k for x in B for k in [walk(x, set(A))] if k]
        line = min(found, key=lambda k: abs(k[0] / 1000 - want))[1]
        back = walk(across(line, -1), {across(line, 0)})[1]
        for n, l in enumerate((line, back)):
            l = [pos[x] for x in l]
            if not .6 < length(l) / 1000 / want < 1.7: raise SystemExit('%s: %d m, official %s km' % (road, length(l), want))
            yield 'mr-%s-%d' % (road, n + 1), '台' + road, l


def past(road, line, ways, count=4):
    """Places on ordinary roads beside the middle of [line] that lead the same way."""
    whole, h = length(line), head(line[0], line[-1]); out = []
    grid = [w for w in ways if w[1]['highway'] in ('primary', 'secondary', 'tertiary') and not {'bridge', 'tunnel'} & set(w[1]) and w[1].get('motorcycle') != 'no' and D(w[2][0], line[len(line) // 2]) < whole]
    mid, s = [], 0
    for a, b in zip(line, line[1:]):
        s += D(a, b)
        if .3 < s / whole < .7: mid.append(b)
    mid = mid or [line[len(line) // 2]]
    for _, t, c, _ in grid:
        for a, b in zip(c, c[1:]):
            k = math.cos(head(a, b) - h)
            if k < -.85 and t.get('oneway') not in ('yes', '1'): k = -k
            if k < .85: continue
            p = ((a[0] + b[0]) / 2, (a[1] + b[1]) / 2); d = min(D(p, m) for m in mid)
            if 40 < d < 2500: out.append((d + {'primary': 0, 'secondary': 150, 'tertiary': 500}[t['highway']], t.get('name') or t.get('ref') or '?', p))
    best, names = [], set()
    for d, name, p in sorted(out):
        if name in names: continue
        names.add(name); best.append((name, p))
        if len(best) == count: break
    return sorted((x for x in best if (road, x[0]) not in NO_HELP), key=lambda x: x[0] in LAST)


def along(ways, road, way):
    """Places on an expressway, every STEP_KM from one end to the other: on its bridges, and where it has none on the
    carriageway itself, away from the street that goes with it."""
    W = [w for w in ways if road in number(w[1]) and w[1]['highway'] in ('motorway', 'trunk')]
    pieces = lambda some: [a for w in some for a, b in zip(w[2], w[2][1:]) if (b[0] > a[0]) == (way == 'N') and D(a, b) > 15 and abs(math.cos(head(a, b))) > .5]
    high = pieces(w for w in W if w[1].get('bridge')); cells = {(round(p[0] * 200), round(p[1] * 200)) for p in high}
    flat = [p for p in pieces(w for w in W if not w[1].get('bridge') and w[1].get('oneway') == 'yes') if (round(p[0] * 200), round(p[1] * 200)) not in cells]
    P = sorted([(p, 0) for p in high] + [(p, 1) for p in flat], reverse=way == 'S'); out = []
    for i, (p, low) in enumerate(P):
        if out and D(out[-1], p) < STEP_KM * 1000: continue
        # One on a bridge a little further on is better.
        near = [q for q, l in P[i:i + 400] if not l and D(p, q) < 2000] if low else []
        out.append(near[0] if near else p)
    return [p for p in out if (way, round(p[0], 5), round(p[1], 5)) not in OFF]


if __name__ == '__main__':
    ways, signs = pickle.load(open(sys.argv[1], 'rb'))[2], pickle.load(open(sys.argv[2], 'rb'))
    barred = []
    for id, road, line in sections(ways, signs):
        p = past(road[1:], line, ways); print(id, round(length(line)), 'm', p)
        barred.append(dict(id=id, road=road, whole=False, line=encoded(thin(line)), past=encoded([x[1] for x in p])))
    road, joins, names, both = DAZHONG; byid = {w[0]: w for w in ways if w[1].get('motorcycle') == 'no'}
    for id, ids, places in both:
        W = [byid[i] for i in ids]
        if any(a[3][-1] != b[3][0] for a, b in zip(W, W[1:])): raise SystemExit(id + ' is in pieces')
        line = W[0][2] + [p for w in W[1:] for p in w[2][1:]]; print(id, round(length(line)), 'm', places)
        barred.append(dict(id=id, road=road, whole=False, line=encoded(thin(line)), past=encoded(places), joins=joins, names=names))
    free = defaultdict(list)
    for w in ways:
        if w[1]['highway'] == 'motorway' and not number(w[1]) & OPEN: free[w[1].get('ref', '1').split(';')[0]].append(w)
    for ref, W in sorted(free.items()):
        for l in joined(W): barred.append(dict(id='', road='國道' + ref, whole=True, line=encoded(thin(l))))
    roads = [dict(road='台61', way=w, line=encoded(along(ways, '61', w))) for w in 'NS']
    out = dict(format='tw-large-motorcycle', version=1, attribution='© OpenStreetMap contributors, ODbL 1.0', barred=barred, along=roads)
    s = json.dumps(out, ensure_ascii=False, separators=(',', ':')); open(sys.argv[3], 'w', encoding='utf8', newline='').write(s)
    print(len(barred), 'lines', len(s) // 1024, 'KB; along', [len(along(ways, '61', w)) for w in 'NS'])
