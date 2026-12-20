"""Tests for .github/scripts/generate_patches_readme.py."""
import importlib.util
import json
from pathlib import Path
import re
import tempfile
import unittest


ROOT = Path(__file__).resolve().parents[1]
SPEC = importlib.util.spec_from_file_location(
    "generate_patches_readme",
    ROOT / ".github/scripts/generate_patches_readme.py",
)
MOD = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(MOD)


class GeneratePatchesReadmeTests(unittest.TestCase):
    def test_pkg_label_avoids_duplicate_form_factor(self):
        self.assertEqual(MOD.pkg_label("Browser (Android TV)", "TV"), "Browser (Android TV)")
        self.assertEqual(MOD.pkg_label("Browser", "TV"), "Browser (Android TV)")
        self.assertEqual(MOD.pkg_label("LinkedIn", "MOBILE"), "LinkedIn")

    def test_version_summary_formats_ranges_and_any(self):
        self.assertEqual(MOD.version_summary([{"version": None}]), "`Any`")
        self.assertEqual(MOD.version_summary([{"version": "5.1.3"}]), "`5.1.3`")
        self.assertEqual(
            MOD.version_summary([{"version": "1.4.5"}, {"version": "1.4.4"}]),
            "`1.4.4`, `1.4.5`",
        )
        self.assertEqual(
            MOD.version_summary([{"version": "2.227"}, {"version": "2.229"}, {"version": "2.228"}]),
            "`2.227–2.229`",
        )

    def test_generate_links_play_store_and_patches_anchors(self):
        catalog = json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8"))
        expected_pkgs = {
            c["packageName"]
            for p in catalog["patches"]
            for c in (p.get("compatiblePackages") or [])
        }
        with tempfile.TemporaryDirectory() as tmp:
            tmp_dir = Path(tmp)
            readme = tmp_dir / "README.md"
            patches_md = tmp_dir / "PATCHES.md"
            readme.write_text("# Test\n\n<!-- PATCHES_START -->\n<!-- PATCHES_END -->\n", encoding="utf-8")

            MOD.generate("XBadFellaX/Test", "main", ROOT / "patches-list.json", readme, patches_md)

            readme_text = readme.read_text(encoding="utf-8")
            patches_text = patches_md.read_text(encoding="utf-8")

            for text in (readme_text, patches_text):
                self.assertIn("stable release linked above", text)
                self.assertIn("including development previews", text)
                self.assertIn("[Releases](https://github.com/XBadFellaX/Test/releases)", text)
                self.assertIn("that tag's `patches-list.json`", text)
                self.assertIn("version code for your ABI", text)

            play_pkgs = set(re.findall(r"https://play\.google\.com/store/apps/details\?id=([^\s)]+)", readme_text))
            self.assertEqual(play_pkgs, expected_pkgs)

            heading_anchors = {
                MOD.github_slug(line[3:])
                for line in patches_text.splitlines()
                if line.startswith("## ")
            }
            linked_anchors = set(re.findall(r"PATCHES\.md#([a-z0-9_-]+)", readme_text))
            self.assertEqual(linked_anchors, heading_anchors)

    def test_generate_rejects_missing_markers(self):
        with tempfile.TemporaryDirectory() as tmp:
            readme = Path(tmp) / "README.md"
            readme.write_text("# No markers\n", encoding="utf-8")
            with self.assertRaises(ValueError):
                MOD.generate("XBadFellaX/Test", "main", ROOT / "patches-list.json", readme)
