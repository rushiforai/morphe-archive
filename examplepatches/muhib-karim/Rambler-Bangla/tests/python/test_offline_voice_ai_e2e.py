#!/usr/bin/env python3
"""Unit tests for scripts/offline_voice_ai_e2e.py, android_ux_personas, and offline-voice-ai-e2e.yml."""
import importlib.util
import os
import re
import struct
import tempfile
import unittest
import zlib

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))


def _load_mod(name: str, rel_path: str):
    path = os.path.join(ROOT, rel_path)
    spec = importlib.util.spec_from_file_location(name, path)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


def _write_solid_rgb_png(path: str, width: int, height: int, rgb: tuple[int, int, int]) -> None:
    row = b"\x00" + bytes(rgb) * width
    raw = row * height

    def chunk(tag: bytes, data: bytes) -> bytes:
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

    ihdr = struct.pack(">IIBBBBB", width, height, 8, 2, 0, 0, 0)
    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", zlib.compress(raw)) + chunk(b"IEND", b"")
    with open(path, "wb") as fh:
        fh.write(png)


class OfflineVoiceAiE2eTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.e2e = _load_mod("offline_voice_ai_e2e", "scripts/offline_voice_ai_e2e.py")
        cls.ux = _load_mod("android_ux_personas", "scripts/android_ux_personas.py")
        cls.orb = _load_mod("orb_e2e", "scripts/orb_e2e.py")

    def test_release_tag_version_gating_for_ux_matrix(self):
        self.assertFalse(self.ux.is_offline_unlocked_release("v41.1.1"))
        self.assertFalse(self.ux.is_offline_unlocked_release("v41.0.0"))
        self.assertTrue(self.ux.is_offline_unlocked_release("v42.0.0"))
        self.assertTrue(self.ux.is_offline_unlocked_release("v42.1.0"))
        self.assertTrue(self.ux.is_offline_unlocked_release("latest"))
        self.assertTrue(self.ux.is_offline_unlocked_release(""))

    def test_meminfo_total_pss_parser(self):
        sample1 = "        TOTAL   184520    142000   12000  ...\n"
        self.assertEqual(self.e2e.parse_meminfo_total_pss_kb(sample1), 184520)
        sample2 = "        TOTAL PSS:   245100            TOTAL RSS:   310000\n"
        self.assertEqual(self.e2e.parse_meminfo_total_pss_kb(sample2), 245100)
        self.assertIsNone(self.e2e.parse_meminfo_total_pss_kb("No totals here"))

    def test_navbar_overlap_detector(self):
        good_xml = """<hierarchy rotation="0">
          <node package="com.aidev2024.ramblerbangla" text="Listening offline..." content-desc="Open Hex voice menu" class="android.widget.TextView" bounds="[120,1450][780,1540]" />
          <node package="com.android.systemui" text="" content-desc="Home" resource-id="com.android.systemui:id/home" class="android.view.View" bounds="[480,2260][600,2380]" />
        </hierarchy>"""
        nav_top, overlaps = self.e2e.assert_no_navbar_overlap(self.orb.parse_nodes(good_xml), screen_h=2400)
        self.assertEqual(nav_top, 2260)
        self.assertEqual(overlaps, [])

        bad_xml = """<hierarchy rotation="0">
          <node package="com.aidev2024.ramblerbangla" text="Listening offline..." content-desc="" class="android.widget.TextView" bounds="[40,2240][400,2370]" />
          <node package="com.android.systemui" text="" content-desc="Home" resource-id="com.android.systemui:id/home" class="android.view.View" bounds="[480,2260][600,2380]" />
        </hierarchy>"""
        _, bad_overlaps = self.e2e.assert_no_navbar_overlap(self.orb.parse_nodes(bad_xml), screen_h=2400)
        self.assertEqual(len(bad_overlaps), 1)

    def test_crop_pixel_diff_detects_icon_change(self):
        with tempfile.TemporaryDirectory() as td:
            p1 = os.path.join(td, "a.png")
            p2 = os.path.join(td, "b.png")
            _write_solid_rgb_png(p1, 20, 20, (255, 255, 255))
            _write_solid_rgb_png(p2, 20, 20, (40, 120, 220))
            same = self.e2e.compute_crop_diff(p1, p1, (2, 2, 18, 18))
            self.assertEqual(same["changed_pixels"], 0)
            self.assertEqual(same["mean_abs_delta"], 0.0)
            diff = self.e2e.compute_crop_diff(p1, p2, (2, 2, 18, 18))
            self.assertEqual(diff["pixels"], 256)
            self.assertEqual(diff["changed_pixels"], 256)
            self.assertGreater(diff["mean_abs_delta"], 100.0)

    def test_offline_voice_ai_workflow_contract(self):
        wf_path = os.path.join(ROOT, ".github", "workflows", "offline-voice-ai-e2e.yml")
        with open(wf_path, encoding="utf-8") as fh:
            wf = fh.read()
        self.assertRegex(wf, r"(?m)^permissions:\s*\n\s+contents:\s+write")
        self.assertIn("release_tag:", wf)
        self.assertIn("SHA256SUMS.txt", wf)
        self.assertIn("sha256sum --check --strict", wf)
        self.assertIn("cmd package compile -m verify -f", wf)
        self.assertIn("scripts/offline_voice_ai_e2e.py", wf)
        for target in re.findall(r"uses:\s*([^\s#]+)", wf):
            self.assertRegex(target, r"@[0-9a-f]{40}$")


if __name__ == "__main__":
    unittest.main()
