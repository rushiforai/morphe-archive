# compose_video.py — lays before-and-after recordings out as a labeled comparison video, in the
# same layout as compose.py's sheets: title, note, a gray Before header, pale blue headers after.
#
# Each clip is a recording made by record.sh, with every animation slowed `slowdown` times. It is
# cropped to the area the change is in and played over its place in the sheet. One video comes
# out, <out>.mp4: the clips at real speed, as a reader would see them, then `slow` times slower so
# the motion itself can be followed, each run labeled in the corner, so a single upload shows
# both. separate=True writes the two runs as <out>_real.mp4 and <out>_slow.mp4 instead. 60fps
# H.264, which GitHub plays inline in an issue comment (keep it under 10 MB, the limit for a free
# account; this says so where it is over).
#
# Usage, from a script of the set's own (as with compose.py):
#   from compose_video import clip, video_sheet
#   video_sheet("Comment bar: coming in", "A thread opening ...",
#       [clip("b_open.webm", (0, 1010, 720, 1138), 1.0, "Before", ["v1.20.0-dev.10"], True),
#        clip("a_open.webm", (0, 1010, 720, 1138), 1.0, "After", ["No setting"], False)],
#       "out/comment_bar_in", slowdown=10)
# A grid takes rows=[[...], [...]] and row_labels as in compose.py. trim=(start, end) keeps only
# that stretch of real time, in seconds from the start of the recordings.
import json
import os
import subprocess
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import compose  # noqa: E402

S = os.environ.get("SHOTS", ".")
GITHUB_LIMIT = 10 * 1024 * 1024


def clip(name, box, scale, title, lines, before):
    """One recording, cropped to box (x1, y1, x2, y2 in the recording's pixels) and scaled."""
    path = name if os.path.isabs(name) else f"{S}/{name}"
    width = round((box[2] - box[0]) * scale) // 2 * 2
    height = round((box[3] - box[1]) * scale) // 2 * 2
    return {"path": path, "box": box, "size": (width, height), "title": title, "lines": lines,
            "before": before}


def duration(path):
    out = subprocess.run(["ffprobe", "-v", "error", "-show_entries", "format=duration",
                          "-of", "json", path], capture_output=True, text=True).stdout
    return float(json.loads(out)["format"]["duration"])


def badge(still, words, out):
    """The sheet with a small label in its top right corner saying which speed is playing."""
    from PIL import ImageDraw
    img = Image.open(still).convert("RGB")
    d = ImageDraw.Draw(img)
    f = compose.font(compose.BOLD, 26)
    w = d.textlength(words, font=f)
    x2, y1 = img.size[0] - compose.GAP, compose.GAP
    x1, y2 = x2 - w - 32, y1 + 44
    d.rounded_rectangle((x1, y1, x2, y2), 22, fill=(30, 30, 34))
    d.text((x1 + 16, y1 + 7), words, font=f, fill=(255, 255, 255))
    img.save(out)


def video_sheet(title, note, columns, out, slowdown=10, slow=4, rows=None, row_labels=None,
                trim=None, gif=False, separate=False):
    """Writes <out>.mp4: the clips at real speed, then `slow` times slower, one after the other,
    each labeled in the corner, so one upload shows both. separate=True writes <out>_real.mp4
    and <out>_slow.mp4 instead."""
    grid = rows or [columns]
    # The sheet itself, with a dark placeholder where each clip will play.
    placed = [[(Image.new("RGB", c["size"], (40, 40, 44)), c["title"], c["lines"], c["before"])
               for c in row] for row in grid]
    still = f"{out}_sheet.png"
    places = compose.sheet(title, note, placed[0], still,
                           rows=placed if rows else None, row_labels=row_labels)
    clips = [c for row in grid for c in row]
    sheet_w, sheet_h = Image.open(still).size
    longest = max(duration(c["path"]) for c in clips)
    hold = 0.6  # the last frame of each run, held so the eye catches the end before it changes

    segments = []
    for suffix, factor, words in (("_real", slowdown, "Real speed"),
                                  ("_slow", slowdown / slow, f"{slow:g}× slower")):
        # factor: how many times faster than recorded. Real speed is the slowdown undone.
        length = longest / factor
        start, end = (trim[0] * slowdown / factor, trim[1] * slowdown / factor) if trim else (0, length)
        labeled = f"{out}{suffix}_sheet.png"
        badge(still, words, labeled)
        parts = []
        for i, c in enumerate(clips):
            x1, y1, x2, y2 = c["box"]
            w, h = c["size"]
            parts.append(
                f"[{i + 1}:v]setpts=(PTS-STARTPTS)/{factor},"
                f"crop={x2 - x1}:{y2 - y1}:{x1}:{y1},scale={w}:{h},fps=60,"
                f"tpad=stop_mode=clone:stop_duration={length + hold + 1:.3f}[c{i}]")
        parts.append("[0:v]fps=60,pad=ceil(iw/2)*2:ceil(ih/2)*2[s0]")
        last = "s0"
        for i, (x, y, _w, _h) in enumerate(places):
            parts.append(f"[{last}][c{i}]overlay={x}:{y}:eof_action=repeat[s{i + 1}]")
            last = f"s{i + 1}"
        parts.append(f"[{last}]trim=start={start:.3f}:end={end + hold:.3f},setpts=PTS-STARTPTS[v]")
        command = ["ffmpeg", "-loglevel", "error", "-y", "-loop", "1", "-framerate", "60",
                   "-i", labeled]
        for c in clips:
            command += ["-i", c["path"]]
        target = f"{out}{suffix}.mp4"
        command += ["-filter_complex", ";".join(parts), "-map", "[v]", "-an",
                    "-c:v", "libx264", "-preset", "slow", "-crf", "20", "-pix_fmt", "yuv420p",
                    "-r", "60", "-movflags", "+faststart", "-t", f"{end + hold - start:.3f}", target]
        subprocess.run(command, check=True)
        os.remove(labeled)
        segments.append(target)

    outputs = segments
    if not separate:
        listing = f"{out}_parts.txt"
        with open(listing, "w") as f:
            for seg in segments:
                f.write(f"file '{os.path.abspath(seg)}'\n")
        combined = f"{out}.mp4"
        subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-f", "concat", "-safe", "0",
                        "-i", listing, "-c", "copy", "-movflags", "+faststart", combined],
                       check=True)
        os.remove(listing)
        for seg in segments:
            os.remove(seg)
        outputs = [combined]
    for target in outputs:
        size = os.path.getsize(target)
        over = "" if size <= GITHUB_LIMIT else "  (over GitHub's 10 MB: crop tighter or trim)"
        print(target, f"{sheet_w}x{sheet_h}", f"{duration(target):.1f}s",
              f"{size / 1e6:.1f} MB" + over)
        if gif:
            g = target[:-4] + ".gif"
            subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-i", target, "-vf",
                            "fps=30,split[a][b];[a]palettegen[p];[b][p]paletteuse", g], check=True)
            print(g, f"{os.path.getsize(g) / 1e6:.1f} MB")
    os.remove(still)
