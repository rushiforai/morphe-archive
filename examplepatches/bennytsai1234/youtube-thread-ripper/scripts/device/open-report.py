"""Summary of open-ab.sh results. Usage: python open-report.py OUTDIR

Per round: ms from the link to onPlaying for both videos, spoofed-client errors, WatchNext failures and
the share of grey placeholder pixels per screenshot. Writes OUTDIR/sheet.png (one row per round); judge
the lists from the sheet, the grey share is only a hint.
"""
import glob
import os
import re
import sys
from datetime import datetime

from PIL import Image

SHOTS = ["home4", "home8", "a4", "a9", "b4", "b10"]
out = sys.argv[1]


def when(line):
    return datetime.strptime(line[:18], "%m-%d %H:%M:%S.%f")


rows = []
for d in sorted(glob.glob(os.path.join(out, "*-*/")), key=lambda p: int(os.path.basename(p[:-1]).split("-")[0])):
    log = os.path.join(d, "log.txt")
    if not os.path.exists(log):
        continue
    marks, playing, errors, warp = {}, {}, {}, []
    seen = False  # the ROM sometimes drops every line of the app
    current, asked = None, False
    for line in open(log, encoding="utf-8", errors="replace"):
        seen = seen or "YT.mlplayer" in line
        m = re.search(r"TRTEST\s*: (\w+)", line)
        if m:
            current, asked = m[1], False
            marks[current] = when(line)
        elif current is None:
            continue
        elif ".loadOnesieVideo(" in line or ".loadVideo(" in line:
            asked = True
        elif ".onPlaying()" in line and asked and current not in playing:
            playing[current] = round((when(line) - marks[current]).total_seconds() * 1000)
        elif re.search(r"StreamingDataRequest: (Playback error|Network error|Connection timeout)|Problem fetching", line):
            m = re.search(r"\) (\w+): (\d+)|Problem fetching (\w+)|(Network error|Connection timeout)", line)
            key = current + ":" + " ".join(g for g in m.groups() if g)
            errors[key] = errors.get(key, 0) + 1
        elif re.search(r"WARP: (connected|VPN up|YouTube)", line):
            warp.append(f"{current}+{(when(line) - marks[current]).total_seconds():.1f}s {line.split('WARP: ')[1].split(' to ')[0].strip()}")
    images, grey = [], []
    for s in SHOTS:
        path = os.path.join(d, s + ".png")
        im = Image.open(path).convert("RGB").resize((225, 500)) if os.path.exists(path) and os.path.getsize(path) else Image.new("RGB", (225, 500))
        images.append(im)
        px = list(im.crop((0, 155, 225, 500)).get_flattened_data())
        grey.append(sum(p in ((49, 49, 49), (50, 50, 50), (51, 51, 51)) for p in px) * 100 // len(px))
    name = os.path.basename(d[:-1])
    print(f"{name:7} playing ms a={playing.get('a')} b={playing.get('b')}  grey% {dict(zip(SHOTS, grey))}  {errors or ('no errors' if seen else 'APP LOG MISSING')}  {warp}")
    rows.append(images)
if rows:
    sheet = Image.new("RGB", (len(SHOTS) * 230, len(rows) * 505), "red")
    for y, images in enumerate(rows):
        for x, im in enumerate(images):
            sheet.paste(im, (x * 230, y * 505))
    sheet.save(os.path.join(out, "sheet.png"))
