"""Finds a kilometre of a freeway, for lists that give no coordinates or wrong ones.

    python -I -X utf8 patch/tools/camera_points/kilometres.py <download directory> <points.json>

Reads the posts that the Freeway Bureau publishes for every 100 metres (data.gov.tw 95016, Open Government Data License,
version 1.0) and goes along the straight line between the two nearest. Run by itself it measures how far that is from
the positions published for the cameras we have.

The posts of the provincial roads (data.gov.tw 7040) would serve in the same way, but the site they are on refuses programs.
"""
import json
import pathlib
import re
import sys
import urllib.parse
import urllib.request
import zipfile

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))  # python -I leaves it out

import roads  # noqa: E402

DATASET = "95016"
SOURCE = {"agency": "交通部高速公路局", "title": "國道百公尺里程樁", "updated": "2024-08-01", "url": "https://data.gov.tw/dataset/95016"}
FILE = "https://www.freeway.gov.tw/UserFiles/file/國道百公尺里程樁KML/整樁及百公尺里程樁KML(schema加入).zip"
POST = re.compile(r"<name>(\d+)K\+(\d+)</name>.*?<coordinates>\s*([\d.]+),([\d.]+)", re.S)
PLACE = re.compile(r"國道([一二三四五六七八九十\d]+)號(甲)?.*?([\d.]+) ?公里")
NUMBER = {n: str(i) for i, n in enumerate("一二三四五六七八九十", 1)}


class Posts:
    def __init__(self, folder):
        file = pathlib.Path(folder) / "freeway_posts.zip"
        if not file.exists():
            request = urllib.request.Request(urllib.parse.quote(FILE, safe=":/"), headers={"User-Agent": "Mozilla/5.0"})
            with urllib.request.urlopen(request, timeout=120) as answer:
                file.write_bytes(answer.read(20_000_000))
        self.posts = {}
        with zipfile.ZipFile(file) as z:
            for i in z.infolist():
                name = i.filename if i.flag_bits & 0x800 else i.filename.encode("cp437").decode("big5", "replace")
                road = re.search(r"國道?(\d+)號?(甲)?\.kml$", name)
                if road and i.file_size < 20_000_000:
                    self.posts[road[1] + (road[2] or "")] = sorted(
                        (int(k) + int(m) / 1000, (float(lat), float(lng))) for k, m, lng, lat in POST.findall(z.read(i).decode("utf-8")))

    def at(self, road, km):
        """The position, or None where the two posts around it are missing or too far apart to be right."""
        posts = self.posts.get(road, [])
        for (a, p), (b, q) in zip(posts, posts[1:]):
            if a <= km <= b and b - a <= 0.21 and roads.metres(p, q) <= (b - a) * 1000 + 20:
                return tuple(round(p[i] + (q[i] - p[i]) * (km - a) / (b - a), 6) for i in (0, 1))
        return None

    def find(self, address):
        m = PLACE.search(address)
        return m and self.at(NUMBER.get(m[1], m[1]) + (m[2] or ""), float(m[3]))


def main(folder, file):
    posts, errors = Posts(folder), []
    for p in json.loads(pathlib.Path(file).read_text("utf-8"))["points"]:
        at = p["county"] == "國道" and p["position"] == "published" and p["lat"] and p["status"] == "official" and posts.find(p["address"])
        if at:
            errors.append((roads.metres(at, (p["lat"], p["lng"])), p["id"], p["address"]))
    errors.sort()
    print(len(errors), "median", round(errors[len(errors) // 2][0]), "nine of ten within", round(errors[int(len(errors) * .9)][0]))
    print(*(f"{e:.0f} {i} {a}" for e, i, a in errors if e > 60), sep="\n")


if __name__ == "__main__":
    main(*sys.argv[1:])
