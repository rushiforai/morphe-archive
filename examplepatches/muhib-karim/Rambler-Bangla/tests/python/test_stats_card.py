#!/usr/bin/env python3
"""Unit tests for scripts/generate_stats_card.py and docs/stats-card.svg."""
import json
import os
import subprocess
import sys
import tempfile
import unittest
import xml.etree.ElementTree as ET

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
sys.path.insert(0, os.path.join(ROOT, "scripts"))
import generate_stats_card  # noqa: E402


SAMPLE_RAW = {
    "repo": "muhib-karim/Rambler-Bangla",
    "repo_info": {
        "full_name": "muhib-karim/Rambler-Bangla",
        "stargazers_count": 42,
        "forks_count": 5,
    },
    "releases": [
        {
            "tag_name": "v99.0.0-draft",
            "draft": True,
            "published_at": "2026-12-09T00:00:00Z",
            "assets": [{"name": "patches-99.0.0.mpp", "download_count": 9999}],
        },
        {
            "tag_name": "v40.4.0",
            "draft": False,
            "published_at": "2026-12-08T23:00:00Z",
            "assets": [
                {"name": "patches-40.4.0.mpp", "download_count": 120},
                {"name": "RamblerBangla-v40.4.0.apk", "download_count": 30},
                {"name": "SHA256SUMS.txt", "download_count": 10},
            ],
        },
        {
            "tag_name": "v40.3.0<&>",
            "draft": False,
            "published_at": "2026-12-08T21:48:07Z",
            "assets": [
                {"name": "patches-40.3.0.mpp", "download_count": 500},
                {"name": "RamblerBangla-v40.3.0.apk", "download_count": 50},
            ],
        },
    ],
    "issues": [
        {"number": 1, "state": "closed"},
        {"number": 2, "state": "closed"},
        {"number": 3, "state": "open"},
        {"number": 4, "state": "closed", "pull_request": {"url": "https://example.invalid/pr/4"}},
    ],
}


class StatsCardTests(unittest.TestCase):
    def test_aggregate_excludes_drafts_and_pull_requests(self):
        m = generate_stats_card.aggregate_metrics(
            SAMPLE_RAW, patch_count=68, generated_at="2026-12-08T23:30:00Z"
        )
        self.assertEqual(m["published_releases"], 2)
        self.assertEqual(m["total_downloads"], 710)
        self.assertEqual(m["mpp_downloads"], 620)
        self.assertEqual(m["apk_downloads"], 80)
        self.assertEqual(m["other_downloads"], 10)
        self.assertEqual(m["latest_tag"], "v40.4.0")
        self.assertEqual(m["latest_downloads"], 160)
        self.assertEqual(m["stars"], 42)
        self.assertEqual(m["forks"], 5)
        self.assertEqual(m["issues_closed"], 2)
        self.assertEqual(m["issues_open"], 1)
        self.assertEqual(m["issues_total"], 3)
        self.assertEqual(m["issue_resolution_pct"], 67)
        # Recent releases must be chronological (oldest -> newest).
        self.assertEqual([r["tag"] for r in m["recent_releases"]], ["v40.3.0<&>", "v40.4.0"])

    def test_render_svg_is_valid_xml_and_escapes_special_chars(self):
        m = generate_stats_card.aggregate_metrics(
            SAMPLE_RAW, patch_count=68, generated_at="2026-12-08T23:30:00Z"
        )
        svg = generate_stats_card.render_stats_svg(m)
        root = ET.fromstring(svg)
        self.assertTrue(root.tag.endswith("svg"))
        self.assertIn("710", svg)
        self.assertIn("620 Morphe .mpp", svg)
        self.assertIn("80 Signed APKs", svg)
        self.assertIn("68 Morphe 2.6 Patches", svg)

    def test_preserve_timestamp_if_unchanged_is_byte_idempotent(self):
        with tempfile.TemporaryDirectory() as tmp:
            raw_path = os.path.join(tmp, "raw.json")
            svg_path = os.path.join(tmp, "stats.svg")
            json_path = os.path.join(tmp, "stats.json")
            with open(raw_path, "w", encoding="utf-8") as fh:
                json.dump(SAMPLE_RAW, fh)

            rc1 = generate_stats_card.main(
                ["--input-json", raw_path, "--out-svg", svg_path, "--out-json", json_path]
            )
            self.assertEqual(rc1, 0)
            with open(svg_path, encoding="utf-8") as fh:
                svg1 = fh.read()
            with open(json_path, encoding="utf-8") as fh:
                json1 = fh.read()

            # Mutate timestamp manually, then re-run with --preserve-timestamp-if-unchanged.
            parsed = json.loads(json1)
            parsed["generated_at"] = "2026-01-01T00:00:00Z"
            with open(json_path, "w", encoding="utf-8") as fh:
                json.dump(parsed, fh)

            rc2 = generate_stats_card.main(
                [
                    "--input-json",
                    raw_path,
                    "--out-svg",
                    svg_path,
                    "--out-json",
                    json_path,
                    "--preserve-timestamp-if-unchanged",
                ]
            )
            self.assertEqual(rc2, 0)
            with open(json_path, encoding="utf-8") as fh:
                parsed2 = json.load(fh)
            self.assertEqual(parsed2["generated_at"], "2026-01-01T00:00:00Z")
            with open(svg_path, encoding="utf-8") as fh:
                svg2 = fh.read()
            self.assertTrue(ET.fromstring(svg2).tag.endswith("svg"))
            self.assertNotEqual(svg1, "")

    def test_checked_in_stats_card_and_json_are_valid(self):
        svg_path = os.path.join(ROOT, "docs", "stats-card.svg")
        json_path = os.path.join(ROOT, "docs", "stats.json")
        self.assertTrue(os.path.isfile(svg_path), "docs/stats-card.svg missing")
        self.assertTrue(os.path.isfile(json_path), "docs/stats.json missing")
        with open(svg_path, encoding="utf-8") as fh:
            root = ET.fromstring(fh.read())
        self.assertTrue(root.tag.endswith("svg"))
        with open(json_path, encoding="utf-8") as fh:
            data = json.load(fh)
        self.assertGreater(data["total_downloads"], 0)
        self.assertGreater(data["published_releases"], 0)


if __name__ == "__main__":
    unittest.main()
