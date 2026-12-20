#!/usr/bin/env python3
"""Unit tests for scripts/daynight_smoke.py PNG luma decoder and smoke workflow wiring."""
import os
import struct
import tempfile
import unittest
import zlib

import _test_support as ts

daynight_smoke = ts.load_module("daynight_smoke", "scripts/daynight_smoke.py")


def _png_chunk(ctype: bytes, data: bytes) -> bytes:
    return struct.pack(">I", len(data)) + ctype + data + struct.pack(">I", zlib.crc32(ctype + data) & 0xFFFFFFFF)


def _write_synthetic_png(path: str, width: int, height: int, color_type: int, filter_type: int, top_px, bottom_px) -> None:
    bpp, half = (3 if color_type == 2 else 4), height // 2
    encoded, prev = bytearray(), bytes(width * (3 if color_type == 2 else 4))
    for y in range(height):
        row = bytes((top_px if y < half else bottom_px)[:bpp]) * width
        encoded.append(filter_type)
        for i in range(width * bpp):
            a, b, c = (row[i - bpp] if i >= bpp else 0), prev[i], (prev[i - bpp] if i >= bpp else 0)
            sub = (0, a, b, (a + b) >> 1, daynight_smoke._paeth_predictor(a, b, c))[filter_type]
            encoded.append((row[i] - sub) & 0xFF)
        prev = row
    ihdr = struct.pack(">IIBBBBB", width, height, 8, color_type, 0, 0, 0)
    with open(path, "wb") as fh:
        fh.write(daynight_smoke.PNG_SIGNATURE + _png_chunk(b"IHDR", ihdr) + _png_chunk(b"IDAT", zlib.compress(bytes(encoded))) + _png_chunk(b"IEND", b""))


class DayNightSmokeTests(unittest.TestCase):
    def test_measure_region_luma_supports_rgb_and_rgba_across_all_filters(self):
        with tempfile.TemporaryDirectory() as tmp:
            for color_type in (2, 6):
                for filt in range(5):
                    lp, dp = os.path.join(tmp, f"l_{color_type}_{filt}.png"), os.path.join(tmp, f"d_{color_type}_{filt}.png")
                    _write_synthetic_png(lp, 12, 20, color_type, filt, (20, 30, 40, 255), (240, 235, 225, 255))
                    _write_synthetic_png(dp, 12, 20, color_type, filt, (240, 235, 225, 255), (25, 28, 34, 255))
                    ll, dl = daynight_smoke.measure_region_luma(lp), daynight_smoke.measure_region_luma(dp)
                    self.assertAlmostEqual(ll, 0.299 * 240 + 0.587 * 235 + 0.114 * 225, places=3)
                    self.assertAlmostEqual(dl, 0.299 * 25 + 0.587 * 28 + 0.114 * 34, places=3)
                    daynight_smoke.verify_luma_contrast({"luma": ll}, {"luma": dl}, {"luma": ll - 5.0})
                    with self.assertRaises(AssertionError):
                        daynight_smoke.verify_luma_contrast({"luma": dl + 10.0}, {"luma": dl}, {"luma": ll})

    def test_build_daynight_prefs_xml_contains_all_six_settings(self):
        xml = daynight_smoke.build_daynight_prefs_xml()
        for tok in ('name="pref_custom_theme_enabled" value="true"', 'name="pref_custom_theme_day_night_enabled" value="true"',
                    'name="pref_custom_theme_day_spec">__stock_system_light__<', 'name="pref_custom_theme_night_spec">__stock_system_dark__<',
                    'name="pref_custom_theme_day_key_border">on<', 'name="pref_custom_theme_night_key_border">off<'):
            self.assertIn(tok, xml)

    def test_android_smoke_workflow_uses_daynight_smoke_and_preserves_contracts(self):
        wf = ts.read_text(".github/workflows/android-smoke.yml")
        for tok in ("actions/checkout@", "python3 scripts/daynight_smoke.py", "release_tag:", "SHA256SUMS.txt"):
            self.assertIn(tok, wf)
        self.assertNotIn("pid-day.txt", wf)
        driver = ts.read_text("scripts/daynight_smoke.py")
        self.assertNotIn("am force-stop", driver); self.assertIn("mCurMethodId=", driver)


if __name__ == "__main__":
    unittest.main()
