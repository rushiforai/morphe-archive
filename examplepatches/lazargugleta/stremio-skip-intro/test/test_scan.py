from argparse import ArgumentTypeError, Namespace
from pathlib import Path
import random
import unittest

from tools.scan_times import add_markers, chapter_pattern, chapters, credit_frame, match_season, repeated, snap, subtitle_markers


class ScanTests(unittest.TestCase):
    def test_recap_ends_at_fade_before_cold_open(self):
        hints = subtitle_markers("00:00:02,000 --> 00:00:05,000\nPreviously on Example\n\n"
                                 "00:04:30,000 --> 00:04:32,000\nNext time on Example", 300)
        hints["cuts"] = [11, 48, 87]
        item = dict(segments=[dict(type="intro", start=75, end=114)], duration=300, markers=hints)
        add_markers(item, Namespace(minimum=15, anime_previews=False))
        self.assertEqual(item["segments"][1:], [dict(type="recap", start=2, end=48), dict(type="preview", start=270, end=300)])

    def test_unmarked_fade_does_not_skip_dialogue(self):
        item = dict(segments=[], duration=300, markers={"cuts": [45]})
        add_markers(item, Namespace(minimum=15, anime_previews=True))
        self.assertEqual(item["segments"], [])

    def test_shifted_opening_and_quiet_boundaries(self):
        rng = random.Random(9)
        shared = [rng.getrandbits(32) for _ in range(200)]
        items = []
        for n in (31, 81):
            values = [rng.getrandbits(32) for _ in range(n)] + shared + [rng.getrandbits(32) for _ in range(50)]
            items.append(dict(id=str(n), duration=300, edges=[0], segments=[],
                              windows={"intro": dict(start=0, values=values, quiet=[5, 11, 30, 36])}))
        match_season(items, Namespace(max_intro=120, max_credits=300, minimum=15, percent=25))
        self.assertEqual([(s["segments"][0]["start"], s["segments"][0]["end"]) for s in items], [(5, 30), (11, 36)])
        self.assertEqual(snap(91, [5, 30]), 91)

    def test_rejects_silence_short_clips_and_unrelated_audio(self):
        rng = random.Random(12)
        a = [rng.getrandbits(32) for _ in range(800)]
        b = [rng.getrandbits(32) for _ in range(800)]
        for left, right in [([42] * 500, [42] * 500), (a, a[:80]), (a, b)]:
            self.assertFalse(list(repeated(left, right, 15, 120)))

    def test_explicit_chapters(self):
        rows = [dict(start_time="10", end_time="28", tags={"title": "[SponsorBlock] Sponsor"}),
                dict(start_time="28", end_time="350", tags={"title": "OP"})]
        self.assertEqual(list(chapters({"chapters": rows}, 350)), [dict(type="commercial", start=10, end=28)])

    def test_translated_chapter_names(self):
        names = Path(__file__).with_name("chapter-names.tsv").read_text(encoding="utf-8")
        for row in names.splitlines():
            locale, *titles = row.split("\t")
            rows = [{"tags": {"title": title}, "start_time": 0, "end_time": 30} for title in titles]
            types = [s["type"] for s in chapters({"chapters": rows}, 90)]
            self.assertEqual(types, ["intro", "recap", "outro", "preview"], locale)
        partial = {"tags": {"title": "Opening the door"}, "start_time": 0, "end_time": 12}
        self.assertFalse(list(chapters({"chapters": [partial]}, 90)))

    def test_custom_chapter_patterns_match_once_and_preserve_bounds(self):
        rules = [chapter_pattern(r"intro=Vorspann(?: \d+)?"), chapter_pattern("recap=Intro")]
        rows = [dict(start_time="5", end_time=str(end), tags={"title": title})
                for title, end in [("VORSPANN 2", 30), ("Intro", 27), ("No Vorspann", 20), ("Vorspann", 300)]]
        self.assertEqual(list(chapters({"chapters": rows}, 350, rules)),
                         [dict(type="intro", start=5, end=30), dict(type="recap", start=5, end=27)])
        for value in ("intro=", "intro=[", "invalid=Credits", "intro=.*"):
            with self.assertRaises(ArgumentTypeError):
                chapter_pattern(value)

    def test_multiple_lines_on_black_or_color_but_not_solid_frames_or_a_single_subtitle(self):
        def frame(bg, lines):
            data = bytearray([bg]) * (128 * 72)
            for y in lines:
                for x in range(40, 85, 3):
                    data[y * 128 + x] = 240
            return data
        rows = range(12, 50, 3)
        self.assertTrue(credit_frame(frame(0, rows), False))
        self.assertTrue(credit_frame(frame(110, rows), True))
        self.assertFalse(credit_frame(frame(110, rows), False))
        self.assertFalse(credit_frame(frame(0, []), True))
        self.assertFalse(credit_frame(frame(0, range(60, 68)), True))
