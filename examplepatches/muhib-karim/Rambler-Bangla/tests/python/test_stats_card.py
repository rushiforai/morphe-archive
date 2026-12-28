#!/usr/bin/env python3
"""Unit tests for scripts/generate_stats_card.py and docs/stats-card.svg."""
import json
import os
import tempfile
import unittest
import xml.etree.ElementTree as ET

import _test_support as ts

generate_stats_card = ts.load_module("generate_stats_card", "scripts/generate_stats_card.py")
SAMPLE_RAW = {
    "repo": "muhib-karim/Rambler-Bangla",
    "repo_info": {"full_name": "muhib-karim/Rambler-Bangla", "stargazers_count": 42, "forks_count": 5, "license": {"spdx_id": "GPL-3.0"}},
    "releases": [
        {"tag_name": "v99.0.0-draft", "draft": True, "published_at": "2026-12-09T00:00:00Z", "assets": [{"name": "patches-99.0.0.mpp", "download_count": 9999}]},
        {"tag_name": "v40.4.0", "draft": False, "published_at": "2026-12-08T23:00:00Z",
         "assets": [{"name": "patches-40.4.0.mpp", "download_count": 120}, {"name": "RamblerBangla-v40.4.0.apk", "download_count": 30}, {"name": "SHA256SUMS.txt", "download_count": 10}]},
        {"tag_name": "v40.3.0<&>", "draft": False, "published_at": "2026-12-08T21:48:07Z",
         "assets": [{"name": "patches-40.3.0.mpp", "download_count": 500}, {"name": "RamblerBangla-v40.3.0.apk", "download_count": 50}]},
    ],
    "issues": [{"number": 1, "state": "closed"}, {"number": 2, "state": "closed"}, {"number": 3, "state": "open"},
               {"number": 4, "state": "closed", "pull_request": {"url": "https://example.invalid/pr/4"}}],
}


class StatsCardTests(unittest.TestCase):
    def test_aggregate_excludes_drafts_and_pull_requests(self):
        m = generate_stats_card.aggregate_metrics(SAMPLE_RAW, patch_count=70, generated_at="2026-12-08T23:30:00Z")
        self.assertEqual((m["published_releases"], m["total_downloads"], m["mpp_downloads"], m["apk_downloads"], m["other_downloads"]), (2, 710, 620, 80, 10))
        self.assertEqual((m["latest_tag"], m["latest_downloads"], m["stars"], m["forks"]), ("v40.4.0", 160, 42, 5))
        self.assertEqual((m["issues_closed"], m["issues_open"], m["issues_total"], m["issue_resolution_pct"]), (2, 1, 3, 67))
        self.assertEqual([r["tag"] for r in m["recent_releases"]], ["v40.3.0<&>", "v40.4.0"])

    def test_render_svg_is_valid_xml_and_escapes_special_chars(self):
        svg = generate_stats_card.render_stats_svg(generate_stats_card.aggregate_metrics(SAMPLE_RAW, patch_count=70, generated_at="2026-12-08T23:30:00Z"))
        self.assertTrue(ET.fromstring(svg).tag.endswith("svg"))
        for needle in ("710", "620 Morphe .mpp", "80 Signed APKs", "70 Morphe 2.6 Patches"):
            self.assertIn(needle, svg)

    def test_render_badges_are_valid_self_hosted_xml(self):
        badges = generate_stats_card.render_badges(generate_stats_card.aggregate_metrics(SAMPLE_RAW, patch_count=70, generated_at="2026-12-08T23:30:00Z"))
        self.assertEqual(sorted(badges), ["badge-ci.svg", "badge-downloads.svg", "badge-forks.svg", "badge-license.svg",
                                          "badge-release.svg", "badge-stars.svg", "badge-tests.svg"])
        for name, svg in badges.items():
            self.assertTrue(ET.fromstring(svg).tag.endswith("svg"), name)
            self.assertNotIn("shields.io", svg, name)
        self.assertIn("710", badges["badge-downloads.svg"])
        self.assertIn("v40.4.0", badges["badge-release.svg"])
        self.assertIn("42", badges["badge-stars.svg"])
        self.assertIn("5", badges["badge-forks.svg"])
        self.assertIn("unknown", badges["badge-ci.svg"])
        self.assertIn("GPL-3.0", badges["badge-license.svg"])

    def test_workflow_state_reads_the_newest_run(self):
        raw = dict(SAMPLE_RAW, workflows={"ci": {"status": "completed", "conclusion": "success"},
                                          "tests": {"status": "in_progress", "conclusion": None}})
        m = generate_stats_card.aggregate_metrics(raw, patch_count=70, generated_at="2026-12-08T23:30:00Z")
        self.assertEqual((m["ci_status"], m["tests_status"]), ("passing", "running"))
        raw["workflows"]["tests"] = {"status": "completed", "conclusion": "failure"}
        self.assertEqual(generate_stats_card.aggregate_metrics(raw, patch_count=70)["tests_status"], "failing")

    def test_preserve_timestamp_if_unchanged_is_byte_idempotent(self):
        with tempfile.TemporaryDirectory() as tmp:
            from pathlib import Path
            raw_p, svg_p, json_p = Path(tmp) / "raw.json", Path(tmp) / "stats.svg", Path(tmp) / "stats.json"
            raw_p.write_text(json.dumps(SAMPLE_RAW), encoding="utf-8")
            rc1, out1, _ = ts.run_inproc(generate_stats_card.main, ["--input-json", str(raw_p), "--out-svg", str(svg_p), "--out-json", str(json_p)])
            self.assertEqual(rc1, 0); self.assertIn("Stats card written:", out1)
            parsed = json.loads(json_p.read_text(encoding="utf-8"))
            parsed["generated_at"] = "2026-01-01T00:00:00Z"
            json_p.write_text(json.dumps(parsed), encoding="utf-8")
            argv = ["--input-json", str(raw_p), "--out-svg", str(svg_p), "--out-json", str(json_p), "--preserve-timestamp-if-unchanged"]
            self.assertEqual(ts.run_inproc(generate_stats_card.main, argv)[0], 0)
            svg1, json1 = svg_p.read_bytes(), json_p.read_bytes()
            self.assertEqual(json.loads(json1.decode("utf-8"))["generated_at"], "2026-01-01T00:00:00Z")
            self.assertTrue(ET.fromstring(svg1.decode("utf-8")).tag.endswith("svg")); self.assertNotEqual(svg1, b"")
            self.assertEqual(ts.run_inproc(generate_stats_card.main, argv)[0], 0)
            self.assertEqual((svg_p.read_bytes(), json_p.read_bytes()), (svg1, json1))

    def test_checked_in_stats_card_and_json_are_valid(self):
        self.assertTrue(ET.fromstring(ts.read_text("docs/stats-card.svg")).tag.endswith("svg"))
        data = ts.load_json("docs/stats.json")
        self.assertGreater(data["total_downloads"], 0); self.assertGreater(data["published_releases"], 0)


if __name__ == "__main__":
    unittest.main()
