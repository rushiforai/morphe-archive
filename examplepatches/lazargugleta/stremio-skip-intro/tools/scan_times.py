"""Build a Stremio timing file from one local series or movie. Requires FFmpeg and FFprobe."""
import argparse
from collections import Counter, defaultdict
from itertools import combinations
import json
from pathlib import Path
import re
import struct
import subprocess
import sys
import unicodedata


STEP = 1365 / 11025  # seconds between Chromaprint features
TITLES = {
    "intro": (r"intro|op[0-9]*|opening(?: credits| theme| titles| sequence)?|title sequence|main titles|"
              r"vorspann|générique(?: de début)?|cabecera|créditos iniciales|sigla(?: iniziale)?|titoli di testa|abertura|créditos de abertura|"
              r"uvodna [šs]pica|уводна шпица|czołówka|заставка|начальные титры|"
              r"オープニング(?:テーマ)?|片[头頭]曲?|오프닝"),
    "outro": (r"outro|ed[0-9]*|ending(?: credits| theme)?|(?:end |closing )?credits|(?:end|closing) titles|"
              r"abspann|générique de fin|créditos finales|sigla finale|titoli di coda|créditos finais|encerramento|"
              r"odjavna [šs]pica|одјавна шпица|napisy końcowe|финальные титры|конечные титры|"
              r"エンディング(?:テーマ)?|片尾曲?|엔딩"),
    "recap": (r"recap|previously|(?:previously on|last time on|bisher bei|précédemment dans|anteriormente en|anteriormente em)(?: .+)?|"
              r"was bisher geschah|précédemment|en el episodio anterior|en capítulos anteriores|nelle puntate precedenti|no episódio anterior|"
              r"u prethodnoj epizodi|у претходној епизоди|prethodno|претходно|w poprzednim odcinku|в предыдущих сериях|"
              r"前回のあらすじ|前情提要|지난 이야기"),
    "preview": (r"preview|next (?:episode|time)(?: preview)?|next time on .+|"
              r"vorschau|in der nächsten folge|dans le prochain épisode|au prochain épisode|en el próximo episodio|nel prossimo episodio|no próximo episódio|"
              r"u sl(?:e|je)de[ćc]oj epizodi|у следећој епизоди|w następnym odcinku|в следующей серии|"
              r"次回予告|下集[预預]告|다음 이야기"),
    "commercial": r"(?:ads?|ad break|commercials?|sponsor(?:ed segment)?|self[- ]promo(?:tion)?)(?: \d+)?",
}


def run(*args):
    return subprocess.run(args, stdin=subprocess.DEVNULL, capture_output=True, timeout=300, check=True)


def probe(path):
    return json.loads(run("ffprobe", "-v", "error", "-protocol_whitelist", "file", "-show_entries",
                          "format=duration:stream=index,codec_type,codec_name,channels:stream_tags=language:"
                          "chapter=start_time,end_time:chapter_tags=title", "-of", "json", str(path)).stdout)


def chapter_pattern(value):
    kind, _, pattern = value.partition("=")
    if kind not in TITLES or not pattern:
        raise argparse.ArgumentTypeError("Use TYPE=PATTERN with intro, outro, recap, preview or commercial.")
    try:
        if re.fullmatch(pattern, "", re.I):
            raise argparse.ArgumentTypeError("The pattern must not match an empty title.")
    except re.error as e:
        raise argparse.ArgumentTypeError(str(e)) from e
    return kind, pattern


def chapters(metadata, duration, custom=()):
    for chapter in metadata.get("chapters", []):
        title = re.sub(r"^\[SponsorBlock\]\s*", "", chapter.get("tags", {}).get("title", "").strip(), flags=re.I)
        start, end = float(chapter["start_time"]), min(duration, float(chapter["end_time"]))
        name = " ".join(unicodedata.normalize("NFKC", title).rstrip("\0 .…!:").split())
        for kind, pattern in [*custom, *TITLES.items()]:
            text = title if (kind, pattern) in custom else name
            if re.fullmatch(pattern, text, re.I) and 0 <= start and 3 <= end - start <= (900 if kind == "outro" else 180):
                yield dict(type=kind, start=start, end=end)
                break


def audio_window(path, track, start, length):
    proc = run("ffmpeg", "-hide_banner", "-nostats", "-protocol_whitelist", "file", "-ss", str(start),
               "-i", str(path), "-t", str(length), "-map", f"0:{track}", "-ac", "1", "-ar", "11025",
               "-af", "silencedetect=n=-50dB:d=0.33", "-f", "chromaprint", "-fp_format", "raw", "-")
    values = [v for v, in struct.iter_unpack("<I", proc.stdout)]
    quiet = [start + float(n) for n in re.findall(rb"silence_(?:start|end): ([\d.]+)", proc.stderr)]
    return dict(start=start, values=values, quiet=quiet)


def repeated(a, b, minimum, maximum):
    """Find a sustained diagonal match, excluding low-information runs and isolated hits."""
    positions = defaultdict(list)
    for i, point in enumerate(a):
        positions[point].append(i)
    offsets = Counter(i - j for j, point in enumerate(b) if 0 < len(positions.get(point, ())) <= 4
                      for i in positions[point])
    for offset, votes in offsets.most_common(5):
        if votes < 5:
            break
        first = last = count = 0
        # Require agreement over a full second. Scattered similar points in unrelated
        # dialogue otherwise extend a good match several seconds into the next scene.
        begin = max(0, offset)
        errors = [(a[i] ^ b[i - offset]).bit_count() for i in range(begin, min(len(a), len(b) + offset))]
        stop = len(errors) - 7
        for i in range(stop + 1):
            if i < stop and sum(errors[i:i + 8]) <= 32:
                if not count:
                    first = i
                last = i
                count += 1
            if count and (i == stop or (i - last) * STEP > 1.5):
                size = last - first + 1
                length = (size + 7) * STEP
                if minimum - 2 <= length <= maximum and count >= size * .75 and len(set(a[begin + first:begin + last + 1])) >= 16:
                    # Each fingerprint describes about 2.6 seconds of sound. Use its midpoint.
                    t = (begin + first) * STEP + 1.3
                    yield count, t, t - offset * STEP, length
                count = 0


def snap(t, boundaries):
    near = min(boundaries, key=lambda edge: abs(edge - t), default=t)
    return near if abs(near - t) <= 2 else t


def credit_frame(pixels, allow_color):
    """Look for multiple rows of text over a mostly uniform background."""
    dark = sum(pixels.count(n) for n in range(29))
    if dark < len(pixels) * .85:
        if not allow_color:
            return False
        # A colored title card also has a strong background peak in its luma histogram.
        hist = Counter(pixels[::5])
        peak = max(hist, key=hist.get)
        if sum(hist[v] for v in range(peak - 7, peak + 8)) < len(pixels) * .13:
            return False
    lines = []
    for y in range(72):
        row = pixels[y * 128:(y + 1) * 128]
        if max(row) - min(row) >= 55 and sum(abs(x - z) >= 38 for x, z in zip(row, row[1:])) >= 8:
            lines.append(y)
    return len(lines) >= 5 and lines[-1] - lines[0] >= 12


def visual_credits(path, duration, edges, args):
    # Scan at two frames per second. Stop each region at the last positive frame,
    # even if a scene or a title card follows it before the end of the film.
    limit = args.movie_credits if args.movie else args.max_credits
    start = max(duration / 2, duration - limit)
    data = run("ffmpeg", "-v", "error", "-protocol_whitelist", "file", "-ss", str(start), "-i", str(path),
               "-an", "-vf", "fps=2,scale=128:72,format=gray", "-f", "rawvideo", "-").stdout
    size = 128 * 72
    samples = len(data) // size
    count = first = last = 0
    for i in range(samples + 1):
        if i < samples and credit_frame(data[i * size:(i + 1) * size], not args.black_only):
            if count == 0:
                first = i
            count += 1
            last = i
        if count and (i == samples or i - last > 3):
            length = last - first + 1
            if length >= args.minimum * 2 and count >= length * .75:
                a = snap(start + first / 2, edges)
                b = snap(min(duration, start + (last + 1) / 2), edges)
                if 0 <= a < b <= duration and args.minimum <= b - a <= limit:
                    yield dict(type="outro", start=a, end=b)
            count = 0


def subtitle_markers(text, duration):
    hints = {}
    for match in re.finditer(r"(?m)^(\d+):(\d+):(\d+)[.,](\d{3}) --> [^\n]+\n([^\n]+)", text):
        h, m, s, ms = map(int, match.groups()[:4])
        t = h * 3600 + m * 60 + s + ms / 1000
        line = re.sub(r"<[^>]*>|\{[^}]*\}", "", match[5]).strip().lstrip("[(♪- ").lower()
        if t <= 90 and re.match(r"previously on\b|last time on\b|bisher bei\b|précédemment dans\b|anteriormente en\b|前回のあらすじ", line):
            hints.setdefault("recap", t)
        if t < duration / 2 and re.match(r"opening theme|opening credits|theme song|オープニング", line):
            hints.setdefault("opening", t)
        if 5 <= duration - t <= 120 and re.match(r"next time on\b|next episode preview|次回予告|in der nächsten folge|dans le prochain épisode|en el próximo episodio", line):
            hints.setdefault("preview", t)
    return hints


def read_markers(path, meta, duration, args):
    tracks = [s for s in meta.get("streams", []) if s["codec_type"] == "subtitle"
              and s.get("codec_name") in {"subrip", "ass", "ssa", "webvtt", "mov_text"}]
    sidecar = path.with_suffix(".srt")
    if sidecar.is_file():
        text = sidecar.read_text(encoding="utf-8-sig", errors="replace")
    elif tracks:
        track = max(tracks, key=lambda s: s.get("tags", {}).get("language") == args.language)
        text = run("ffmpeg", "-v", "error", "-protocol_whitelist", "file", "-i", str(path),
                   "-map", f"0:{track['index']}", "-f", "srt", "-").stdout.decode(errors="replace")
    else:
        return {}
    hints = subtitle_markers(text, duration)
    if args.black_frames and "recap" in hints:
        start = hints["recap"]
        frames = run("ffmpeg", "-nostats", "-hide_banner", "-protocol_whitelist", "file", "-ss", str(start),
                     "-i", str(path), "-t", "122", "-an", "-vf", "blackdetect=d=0.25:pix_th=0.1",
                     "-f", "null", "-").stderr
        hints["cuts"] = [start + float(t) for t in re.findall(rb"black_end:([\d.]+)", frames)]
    return hints


def add_markers(item, args):
    rows = item["segments"]
    hints, duration = item["markers"], item["duration"]
    intro = next((s["start"] for s in rows if s["type"] == "intro"), hints.get("opening"))
    credits = max((s["end"] for s in rows if s["type"] == "outro"), default=None)
    if "recap" in hints and not any(s["type"] == "recap" for s in rows):
        start = hints["recap"]
        cuts = [t for t in hints.get("cuts", []) if args.minimum <= t - start <= 120 and (intro is None or t <= intro)]
        end = max(cuts) if cuts else intro
        if end is not None and args.minimum <= end - start <= 120 and end < duration / 2:
            rows.append(dict(type="recap", start=start, end=end))
    if not any(s["type"] == "preview" for s in rows):
        start = hints.get("preview")
        if start is None and args.anime_previews and credits is not None and 10 <= duration - credits <= 60:
            start = credits
        if start is not None and start >= duration / 2 and (credits is None or start >= credits):
            rows.append(dict(type="preview", start=start, end=duration))


def analyze(path, args):
    meta = probe(path)
    duration = float(meta["format"]["duration"])
    if not 0 < duration < 86400:
        raise ValueError("Expected a finite video under 24 hours.")
    rows = list(chapters(meta, duration, args.chapter))
    edges = [0, duration] + [float(c["start_time"]) for c in meta.get("chapters", [])]
    if args.keyframes:
        keys = run("ffprobe", "-v", "error", "-protocol_whitelist", "file", "-select_streams", "v:0",
                   "-skip_frame", "nokey", "-show_entries", "frame=best_effort_timestamp_time",
                   "-of", "json", str(path)).stdout
        edges.extend(float(f["best_effort_timestamp_time"]) for f in json.loads(keys)["frames"]
                     if "best_effort_timestamp_time" in f)
    if args.visual and not any(row["type"] == "outro" for row in rows):
        rows.extend(visual_credits(path, duration, edges, args))
    windows = {}
    tracks = [s for s in meta.get("streams", []) if s["codec_type"] == "audio"]
    if tracks and not args.movie and not args.no_audio:
        track = max(tracks, key=lambda s: (s.get("tags", {}).get("language") == args.language, s.get("channels", 0)))
        for kind, start, end in [
            ("intro", 0, min(duration / 2, duration * args.percent / 100 + args.max_intro, 600 + args.max_intro)),
            ("outro", max(duration / 2, duration - args.max_credits), duration),
        ]:
            windows[kind] = audio_window(path, track["index"], start, end - start)
    markers = read_markers(path, meta, duration, args) if args.captions else {}
    return dict(duration=duration, segments=rows, windows=windows, edges=edges, markers=markers)


def match_season(items, args):
    for kind, limit in [("intro", args.max_intro), ("outro", args.max_credits)]:
        candidates = defaultdict(list)
        for a, b in combinations(items, 2):
            if a["id"] == b["id"] or kind not in a["windows"] or kind not in b["windows"]:
                continue
            left, right = a["windows"][kind], b["windows"][kind]
            matches = repeated(left["values"], right["values"], args.minimum, limit)
            for score, x, y, length in sorted(matches, reverse=True):
                if kind == "intro" and any(pos > min(it["duration"] * args.percent / 100, 600)
                                           for it, pos in [(a, x), (b, y)]):
                    continue
                for item, window, pos in [(a, left, x), (b, right, y)]:
                    t = pos + window["start"]
                    edges = item["edges"] + window["quiet"]
                    start = max(0, snap(t, edges))
                    end = min(item["duration"], snap(t + length, edges))
                    if args.minimum <= end - start <= limit:
                        candidates[id(item)].append((score, start, end))
                break
        for item in items:
            if any(s["type"] == kind for s in item["segments"]):
                continue
            choices = candidates[id(item)]
            if choices:
                # Prefer matches independently confirmed by several episodes.
                def rank(candidate):
                    score, start, end = candidate
                    return sum(abs(s - start) < 2 and abs(e - end) < 2 for _, s, e in choices), score
                _, start, end = max(choices, key=rank)
                item["segments"].append(dict(type=kind, start=round(start, 3), end=round(end, 3)))


def scan(args):
    seasons = defaultdict(list)
    files = [args.path] if args.path.is_file() else sorted(args.path.rglob("*"))
    cache = {}
    if args.cache and args.cache.exists():
        cache = json.loads(args.cache.read_text(encoding="utf-8"))
        if not isinstance(cache, dict) or cache.get("format") != "skipintro-scan-1":
            raise ValueError("The selected file is not a scan cache.")
        if args.rescan:
            cache = {}
    updated = {"format": "skipintro-scan-1"}
    for path in files:
        if not path.is_file() or path.suffix.lower() not in {".mkv", ".mp4", ".m4v", ".webm", ".avi", ".mov"}:
            continue
        video = args.id
        season = 0
        if not args.movie:
            match = re.search(r"s(\d{1,3})[ ._-]*e(\d{1,4})(?!\d)", path.stem, re.I)
            if not match:
                continue
            season, number = map(int, match.groups())
            if season == 0 and not args.specials:
                continue
            video += f":{season}:{number}"
        stat = path.stat()
        sidecar = path.with_suffix(".srt")
        sub_time = sidecar.stat().st_mtime_ns if args.captions and sidecar.is_file() else None
        key = json.dumps([2, str(path.resolve()), stat.st_size, stat.st_mtime_ns, args.language,
                          args.movie, args.no_audio, args.percent, args.max_intro, args.max_credits, args.minimum,
                          args.visual, args.movie_credits, args.black_only, args.keyframes,
                          args.captions, args.black_frames, sub_time, args.chapter])
        data = cache.get(key)
        if data is None:
            print("Analyzing", video, file=sys.stderr)
            data = analyze(path, args)
        updated[key] = data
        seasons[season].append(dict(data, id=video, segments=list(data["segments"])))
    if args.cache and seasons:
        write_json(args.cache, updated)
    for items in seasons.values():
        match_season(items, args)
        for item in items:
            add_markers(item, args)
            if item["segments"]:
                yield {k: item[k] for k in ("id", "duration", "segments")}


def write_json(path, data):
    if path.suffix.lower() != ".json":
        raise ValueError("Use a .json output file.")
    temp = path.with_name(path.name + ".tmp")
    with temp.open("x", encoding="utf-8") as f:
        json.dump(data, f, separators=(",", ":"), allow_nan=False)
    temp.replace(path)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("id", help="Series or movie ID, such as tt1234567 or tmdb:123")
    parser.add_argument("path", type=Path, help="Series folder with S01E01 filenames, or one movie")
    parser.add_argument("--movie", action="store_true")
    parser.add_argument("--specials", action="store_true", help="Include season zero")
    parser.add_argument("--no-audio", action="store_true", help="Skip Chromaprint")
    parser.add_argument("--language", default="eng", help="Preferred audio track language")
    parser.add_argument("--chapter", type=chapter_pattern, action="append", default=[], metavar="TYPE=PATTERN",
                        help="Match a chapter title with a case-insensitive regular expression. Repeat for more rules.")
    parser.add_argument("--percent", type=int, default=25)
    parser.add_argument("--minimum", type=int, default=15)
    parser.add_argument("--max-intro", type=int, default=120)
    parser.add_argument("--max-credits", type=int, default=450)
    parser.add_argument("--visual", action="store_true", help="Look for text on black or colored credit screens")
    parser.add_argument("--black-only", action="store_true", help="Only accept credits on a dark background")
    parser.add_argument("--movie-credits", type=int, default=900, help="Movie credits window in seconds")
    parser.add_argument("--keyframes", action="store_true", help="Snap to nearby video keyframes (slower)")
    parser.add_argument("--captions", action="store_true", help="Read a matching .srt or embedded text subtitles")
    parser.add_argument("--black-frames", action="store_true", help="End a captioned recap at a fade to black")
    parser.add_argument("--anime-previews", action="store_true", help="Treat a short post-credits tail as a preview")
    parser.add_argument("--cache", type=Path, help="Private .json analysis cache to reuse on future scans")
    parser.add_argument("--rescan", action="store_true", help="Ignore cached analysis")
    parser.add_argument("-o", "--output", type=Path, default=Path("skip-times.json"))
    args = parser.parse_args()
    if not re.fullmatch(r"tt\d+|tmdb:\d+", args.id) or not args.path.exists() or (args.movie and not args.path.is_file()):
        parser.error("Specify a provider ID and an existing series folder or movie file.")
    if not 1 <= args.percent <= 50 or not 3 <= args.minimum <= args.max_intro <= 300 or not args.minimum <= args.max_credits <= 1800:
        parser.error("Check the scan percentage and duration limits.")
    if not args.minimum <= args.movie_credits <= 1800 or (args.black_only and not args.visual):
        parser.error("Use --black-only with --visual and a movie credits limit of at most 1800 seconds.")
    if args.black_frames and not args.captions:
        parser.error("Use --black-frames with --captions. A fade alone is not a reliable recap.")
    if args.output.exists() or (args.cache and args.cache.resolve() == args.output.resolve()):
        parser.error("Choose a new output file separate from the cache.")
    try:
        results = list(scan(args))
        if not results:
            parser.error("No matching segments. Check filenames, chapters and episode count.")
        write_json(args.output, results)
        print(f"Saved {len(results)} videos in {args.output}. Review the times before automatic skipping.")
    except subprocess.CalledProcessError as e:
        parser.error(e.stderr.decode(errors="replace")[-400:])
    except (OSError, ValueError, KeyError, subprocess.TimeoutExpired) as e:
        parser.error(str(e))


if __name__ == "__main__":
    main()
