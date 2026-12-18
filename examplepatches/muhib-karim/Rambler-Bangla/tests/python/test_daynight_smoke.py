#!/usr/bin/env python3
"""Unit tests for scripts/daynight_smoke.py PNG luma decoder and smoke workflow wiring."""
import importlib.util
import os
import struct
import tempfile
import unittest
import zlib

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
SCRIPT_PATH = os.path.join(ROOT, "scripts", "daynight_smoke.py")

_SPEC = importlib.util.spec_from_file_location("daynight_smoke", SCRIPT_PATH)
daynight_smoke = importlib.util.module_from_spec(_SPEC)
_SPEC.loader.exec_module(daynight_smoke)


def _png_chunk(ctype: bytes, data: bytes) -> bytes:
    crc = zlib.crc32(ctype + data) & 0xFFFFFFFF
    return struct.pack(">I", len(data)) + ctype + data + struct.pack(">I", crc)


def _write_synthetic_png(
    path: str, width: int, height: int, color_type: int, filter_type: int, top_px, bottom_px
) -> None:
    bpp = 3 if color_type == 2 else 4
    rows = []
    half = height // 2
    for y in range(height):
        px = top_px if y < half else bottom_px
        rows.append(bytes(px[:bpp]) * width)

    encoded = bytearray()
    prev = bytes(width * bpp)
    for row in rows:
        encoded.append(filter_type)
        for i in range(width * bpp):
            a = row[i - bpp] if i >= bpp else 0
            b = prev[i]
            c = prev[i - bpp] if i >= bpp else 0
            if filter_type == 0:
                filt_val = row[i]
            elif filter_type == 1:
                filt_val = (row[i] - a) & 0xFF
            elif filter_type == 2:
                filt_val = (row[i] - b) & 0xFF
            elif filter_type == 3:
                filt_val = (row[i] - ((a + b) >> 1)) & 0xFF
            elif filter_type == 4:
                filt_val = (row[i] - daynight_smoke._paeth_predictor(a, b, c)) & 0xFF
            else:
                raise ValueError(f"Unsupported filter_type={filter_type}")
            encoded.append(filt_val)
        prev = row

    ihdr = struct.pack(">IIBBBBB", width, height, 8, color_type, 0, 0, 0)
    idat = zlib.compress(bytes(encoded))
    with open(path, "wb") as fh:
        fh.write(daynight_smoke.PNG_SIGNATURE)
        fh.write(_png_chunk(b"IHDR", ihdr))
        fh.write(_png_chunk(b"IDAT", idat))
        fh.write(_png_chunk(b"IEND", b""))


class DayNightSmokeTests(unittest.TestCase):
    def test_measure_region_luma_supports_rgb_and_rgba_across_all_filters(self):
        with tempfile.TemporaryDirectory() as tmp:
            for color_type in (2, 6):
                for filt in range(5):
                    light_path = os.path.join(tmp, f"light_{color_type}_{filt}.png")
                    dark_path = os.path.join(tmp, f"dark_{color_type}_{filt}.png")
                    # Gradient-free varied RGB channels exercise all filter predictors non-trivially
                    _write_synthetic_png(
                        light_path, 12, 20, color_type, filt, (20, 30, 40, 255), (240, 235, 225, 255)
                    )
                    _write_synthetic_png(
                        dark_path, 12, 20, color_type, filt, (240, 235, 225, 255), (25, 28, 34, 255)
                    )
                    light_luma = daynight_smoke.measure_region_luma(light_path)
                    dark_luma = daynight_smoke.measure_region_luma(dark_path)
                    self.assertAlmostEqual(
                        light_luma, 0.299 * 240 + 0.587 * 235 + 0.114 * 225, places=3
                    )
                    self.assertAlmostEqual(
                        dark_luma, 0.299 * 25 + 0.587 * 28 + 0.114 * 34, places=3
                    )
                    daynight_smoke.verify_luma_contrast(
                        {"luma": light_luma},
                        {"luma": dark_luma},
                        {"luma": light_luma - 5.0},
                    )
                    with self.assertRaises(AssertionError):
                        daynight_smoke.verify_luma_contrast(
                            {"luma": dark_luma + 10.0},
                            {"luma": dark_luma},
                            {"luma": light_luma},
                        )

    def test_build_daynight_prefs_xml_contains_all_six_settings(self):
        xml = daynight_smoke.build_daynight_prefs_xml()
        for token in (
            'name="pref_custom_theme_enabled" value="true"',
            'name="pref_custom_theme_day_night_enabled" value="true"',
            'name="pref_custom_theme_day_spec">__stock_system_light__<',
            'name="pref_custom_theme_night_spec">__stock_system_dark__<',
            'name="pref_custom_theme_day_key_border">on<',
            'name="pref_custom_theme_night_key_border">off<',
        ):
            self.assertIn(token, xml)

    def test_android_smoke_workflow_uses_daynight_smoke_and_preserves_contracts(self):
        wf_path = os.path.join(ROOT, ".github", "workflows", "android-smoke.yml")
        with open(wf_path, encoding="utf-8") as fh:
            wf = fh.read()
        self.assertIn("actions/checkout@", wf)
        self.assertIn("python3 scripts/daynight_smoke.py", wf)
        self.assertIn("release_tag:", wf)
        self.assertIn("SHA256SUMS.txt", wf)
        self.assertNotIn("pid-day.txt", wf)
        with open(SCRIPT_PATH, encoding="utf-8") as fh:
            driver = fh.read()
        self.assertNotIn("am force-stop", driver)
        self.assertIn("mCurMethodId=", driver)


if __name__ == "__main__":
    unittest.main()
