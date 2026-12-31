"""Asks the real Blitzer.de and Radarbot servers what Waze asks them, and checks that the answers can still be read.

Prints one line per problem and exits with 1 if there is any. The tests of each release use a pretend server, so
only this notices that a real one has moved, closed, or answers in another form.
"""
import datetime, json, re, sys, time, urllib.request

import blitzer

PLACES = {"Ruhr": (51.5, 7.1), "Berlin": (52.5, 13.4), "Munich": (48.1, 11.6), "Milan": (45.5, 9.2), "Vienna": (48.2, 16.4)}
RADARBOT = "https://d2vll7dn69h3vz.cloudfront.net/radars_v3/radars_%s.db"
KINDS = {"F", "S", "FT", "SC", "ME", "R", "TT", "C", "AR", "U", "IU", "TC", "PN", "CC", "SB", "CM", "ZC", "CP", "AS", "IP", "B", "RB", "RV", "FU"}


def get(url, headers=None):
    for wait in (30, 90, 0):
        try:
            with urllib.request.urlopen(urllib.request.Request(url, headers=headers or {}), timeout=30) as r:
                return r.read()
        except Exception as e:
            error = e
            time.sleep(wait)
    raise error


def read_blitzer(body):
    """(cameras, groups) of an answer, as BlitzerLive.parse() reads it. ValueError when it could not."""
    answer = json.loads(body)
    if "pois" not in answer:
        raise ValueError("no list of cameras in the answer")
    cameras, groups = [], []
    for p in answer["pois"] or []:
        kind, where = str(p.get("type", "")), (float(p["lat"]), float(p["lng"]))
        if kind == "1000":
            groups.append(where)
        elif re.fullmatch("ts|[0-7]", kind):
            cameras.append((*where, p["vmax"]))
    if answer["pois"] and not cameras and not groups:
        raise ValueError("cameras of an unknown kind")
    return cameras, groups


def ask_blitzer(lat, lon, half, zoom):
    request, wide = blitzer.read(), half * 1.6
    time.sleep(1)
    return read_blitzer(get(f"{request['api']}?type=ts,0,1,2,3,4,5,6,7&z={zoom}&box={lat - half:.4f},{lon - wide:.4f},{lat + half:.4f},{lon + wide:.4f}",
                            {"User-Agent": request["agent"], "Referer": request["referer"], "Accept": "application/json"}))


def check_blitzer():
    cameras, groups = [], []
    for lat, lon in PLACES.values():
        c, g = ask_blitzer(lat, lon, 0.15, 14)
        cameras, groups = cameras + c, groups + g
    if not cameras and not groups:
        raise ValueError("not one live camera around " + ", ".join(PLACES))
    for lat, lon in groups[:3]:
        cameras += ask_blitzer(lat, lon, 0.05, 15)[0]
    if not cameras:
        raise ValueError("groups of cameras do not open any more")
    return f"{len(cameras)} live cameras read, {len(groups)} groups"


def read_radarbot(country, body, today):
    lines = bytes((b - 16) & 255 for b in body).decode("utf-8", "replace").splitlines()
    head = lines[0].split(";")
    if len(head) < 4 or head[0].upper() != country.upper():
        raise ValueError(f"{country}: not a camera list any more")
    good = sum(len(f) > 8 and f[3] in KINDS and re.fullmatch(r"-?\d+\.\d+", f[1]) is not None for f in (l.split(";") for l in lines[1:]))
    if good < 100 or good < 0.8 * (len(lines) - 1):
        raise ValueError(f"{country}: only {good} of {len(lines) - 1} cameras can be read")
    age = (today - datetime.datetime.strptime(head[2], "%d/%m/%Y").date()).days
    if age > 30:
        raise ValueError(f"{country}: no update for {age} days")
    return f"{country} {good} cameras, {age} days old"


def check_radarbot():
    return ", ".join(read_radarbot(c, get(RADARBOT % c), datetime.date.today()) for c in ("ch", "fr", "it", "de"))


if __name__ == "__main__":
    bad = 0
    for name, check in (("Blitzer.de", check_blitzer), ("Radarbot", check_radarbot)):
        try:
            print(f"ok      {name}: {check()}")
        except Exception as e:
            bad = 1
            print(f"FAILED  {name}: {type(e).__name__}: {e}")
    sys.exit(bad)
