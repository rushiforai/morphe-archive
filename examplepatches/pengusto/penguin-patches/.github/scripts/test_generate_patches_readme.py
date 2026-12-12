"""Release-render regressions; no APK/build dependencies required."""

import json
from pathlib import Path
import re
import subprocess
import sys
import tempfile
import unittest


ROOT = Path(__file__).resolve().parents[2]
SCRIPT = ROOT / ".github/scripts/generate_patches_readme.py"


def app_count(data):
    return len({pkg['packageName'] for patch in data['patches']
                for pkg in patch.get('compatiblePackages', []) or []})


def illustrated_patches(data):
    gallery = (ROOT / "docs/PATCH_EXAMPLES.md").read_text()
    slugs = set(re.findall(r'<a id="([^"]+)"></a>', gallery))
    return [p for p in data['patches'] if
            re.sub(r"-+", "-", re.sub(r"[^a-z0-9]+", "-", p['name'].lower())).strip("-") in slugs]


def illustrated_app_count(data):
    return app_count({'patches': illustrated_patches(data)})


class ReleaseReadmeTests(unittest.TestCase):
    def render(self, data=None, expanded=False, readme=None):
        with tempfile.TemporaryDirectory() as tmp:
            metadata = Path(tmp) / "patches.json"
            target = Path(tmp) / "README.md"
            metadata.write_text(json.dumps(data or json.loads((ROOT / "patches-list.json").read_text())))
            original_json = metadata.read_bytes()
            text = readme or (ROOT / "README.md").read_text()
            if expanded:
                text = text.replace("<!-- PATCHES_START -->", "<!-- PATCHES_START EXPANDED -->")
            target.write_text(text)
            command = [sys.executable, str(SCRIPT), "pengusto/penguin-patches", "dev", str(metadata), str(target)]
            result = subprocess.run(command, capture_output=True, text=True)
            self.assertEqual(result.returncode, 0, result.stderr)
            first = target.read_text()
            subprocess.run(command, check=True, capture_output=True)
            self.assertEqual(target.read_text(), first, "regeneration must be idempotent")
            self.assertEqual(metadata.read_bytes(), original_json, "rendering must not modify metadata")
            return first

    def test_current_release_stays_compact_and_links_to_guides(self):
        result = self.render()
        self.assertNotIn("<details open>", result)
        metadata = json.loads((ROOT / "patches-list.json").read_text())
        self.assertIn(f"All {app_count(metadata)} apps and supported versions", result)
        self.assertIn(f"{len(metadata['patches'])} patches · {app_count(metadata)} apps", result)
        for guide in re.findall(r"\]\((docs/[^)#]+)", result):
            self.assertTrue((ROOT / guide).is_file(), guide)
        self.assertTrue("[Song artist order](docs/FINAMP_NATIVE.md)" in result or
                        "[Finamp complete: all eight fixes](docs/FINAMP_NATIVE.md)" in result or
                        "[Finamp complete: all seven fixes](docs/FINAMP_NATIVE.md)" in result or
                        "[Finamp Complete](docs/FINAMP_NATIVE.md)" in result)
        self.assertIn("[Separate all-day reminder defaults](docs/CALENDAR_REMINDERS.md)", result)
        self.assertIn('id="prefer-each-track-s-embedded-cover"', result)
        self.assertIn('id="prefer-each-tracks-embedded-cover"', result)

    def test_supported_apps_have_pinned_accessible_icons(self):
        data = json.loads((ROOT / "patches-list.json").read_text())
        result = self.render(data)
        catalogue = result.split("<!-- PATCHES_START -->")[1].split("<!-- PATCHES_END -->")[0]
        icons = re.findall(r'<summary><img src="(https://raw\.githubusercontent\.com/[^"]+)" alt="([^"]+ app icon)" width="24" height="24">', catalogue)
        self.assertEqual(len(icons), app_count(data))
        self.assertEqual(len({icon for icon, _ in icons}), len(icons))
        for icon, _ in icons:
            self.assertRegex(icon, r"/[^/]+/[^/]+/[0-9a-f]{40}/.+\.png$")

    def test_supported_apps_are_visible_near_the_top_and_follow_metadata(self):
        data = json.loads((ROOT / "patches-list.json").read_text())
        result = self.render(data)
        strip = result.split("<!-- PATCHES_APPS_START -->")[1].split("<!-- PATCHES_APPS_END -->")[0]
        self.assertLess(result.index("<!-- PATCHES_APPS_START -->"), result.index("## Infinity+"))
        self.assertNotIn("<details", strip)
        self.assertEqual(strip.count('width="32" height="32"'), app_count(data))
        self.assertIn('href="docs/FINAMP_NATIVE.md"', strip)
        self.assertIn('alt="Finamp app icon"', strip)
        data["patches"] = [p for p in data["patches"] if any(
            c.get("packageName") == "com.unicornsonlsd.finamp" for c in p.get("compatiblePackages", []))][:1]
        smaller = self.render(data).split("<!-- PATCHES_APPS_START -->")[1].split("<!-- PATCHES_APPS_END -->")[0]
        self.assertEqual(smaller.count('width="32" height="32"'), 1)
        self.assertIn("Finamp", smaller)
        self.assertNotIn("Fossify", smaller)

    def test_infinity_preview_is_featured_first(self):
        data = json.loads((ROOT / "patches-list.json").read_text())
        previews = self.render(data).split("<!-- PATCHES_PREVIEWS_START -->")[1].split("<!-- PATCHES_PREVIEWS_END -->")[0]
        self.assertLess(previews.index("Infinity+ ·"), previews.index("Finamp ·"))

    def test_fossify_apps_stay_grouped_in_strip_and_catalogue(self):
        data = json.loads((ROOT / "patches-list.json").read_text())
        result = self.render(data)
        strip = result.split("<!-- PATCHES_APPS_START -->")[1].split("<!-- PATCHES_APPS_END -->")[0]
        self.assertLess(strip.index("**Featured**"), strip.index("**Fossify**"))
        fossify = strip.split("**Fossify**")[1].split("**More apps**")[0]
        packages = {p["packageName"] for patch in data["patches"]
                    for p in patch.get("compatiblePackages", []) if p["packageName"].startswith("org.fossify.")}
        self.assertEqual(fossify.count('app icon"'), len(packages))
        self.assertNotIn("Finamp", fossify)
        cells = re.findall(r'<td align="center">(.*?)</td>', fossify)
        self.assertGreaterEqual(len(cells), len(packages))
        self.assertEqual(sum("<img " in cell and "<br>" in cell for cell in cells), len(packages))
        catalogue = result.split("<!-- PATCHES_START -->")[1].split("<!-- PATCHES_END -->")[0]
        names = re.findall(r'<summary><img [^>]+alt="([^"]+) app icon"', catalogue)
        positions = [i for i, name in enumerate(names) if name.startswith("Fossify ")]
        self.assertEqual(positions, list(range(min(positions), max(positions) + 1)))

    def test_preview_group_headings_show_app_icons(self):
        data = json.loads((ROOT / "patches-list.json").read_text())
        result = self.render(data)
        previews = result.split("<!-- PATCHES_PREVIEWS_START -->")[1].split("<!-- PATCHES_PREVIEWS_END -->")[0]
        headings = re.findall(r'^### <img [^\n]+ alt="([^"]+ app icon)"[^\n]+$', previews, re.MULTILINE)
        self.assertEqual(len(headings), illustrated_app_count(data))
        self.assertIn("Kvaesitso app icon", headings)
        self.assertIn("Fossify Music Player app icon", headings)

    def test_small_next_prerelease_updates_summary_without_expanding(self):
        data = json.loads((ROOT / "patches-list.json").read_text())
        data["version"] = "v1.2.0-dev.1"
        data["patches"] = [p for p in data["patches"] if any(
            c.get("packageName") == "com.unicornsonlsd.finamp" for c in p.get("compatiblePackages", []))][:1]
        result = self.render(data)
        self.assertNotIn("<details open>", result)
        self.assertIn("1 patch · 1 app", result)
        self.assertIn("/releases/tag/v1.2.0-dev.1", result)
        self.assertIn("`dev`", result)
        self.assertNotIn("/releases/tag/v1.1.0", result)

    def test_expansion_requires_explicit_opt_in(self):
        result = self.render(expanded=True)
        catalogue = result.split("<!-- PATCHES_START EXPANDED -->")[1].split("<!-- PATCHES_END -->")[0]
        metadata = json.loads((ROOT / "patches-list.json").read_text())
        self.assertEqual(catalogue.count("<details open>"), 1 + app_count(metadata))

    def check_gallery(self, data, rendered):
        gallery = (ROOT / "docs/PATCH_EXAMPLES.md").read_text()
        sections = dict(re.findall(
            r'<a id="([^"]+)"></a>(.*?)(?=\n<a id=|\Z)', gallery, re.DOTALL
        ))
        for patch in data["patches"]:
            slug = re.sub(r"-+", "-", re.sub(r"[^a-z0-9]+", "-", patch["name"].lower())).strip("-")
            with self.subTest(patch=patch["name"]):
                if slug not in sections:
                    self.assertNotIn(f"[Before / after](#preview-{slug})", rendered)
                    continue
                images = re.findall(r'<img src="([^"]+)"[^>]+alt="([^"]+)"', sections[slug])
                self.assertGreaterEqual(len(images), 2, "each patch needs a comparison")
                self.assertEqual(len(images) % 2, 0, "each comparison needs both sides")
                for before, after in zip(images[::2], images[1::2]):
                    self.assertTrue(before[1].startswith("Before:"))
                    self.assertTrue(after[1].startswith("After:"))
                for source, _ in images:
                    if not source.startswith("https://"):
                        self.assertTrue((ROOT / "docs" / source).resolve().is_file(), source)
                self.assertIn(f"[Before / after](#preview-{slug})", rendered)

    def test_available_examples_have_reachable_image_pairs(self):
        data = json.loads((ROOT / "patches-list.json").read_text())
        self.check_gallery(data, self.render())

    def test_two_additional_finamp_fixes_have_gallery_links(self):
        data = {"version": "1.3.0", "patches": [
            {"name": name, "description": "A focused Finamp fix", "compatiblePackages": [
                {"packageName": "com.unicornsonlsd.finamp", "name": "Finamp", "targets": [{"version": "1.0.1"}]}]}
            for name in ("Keep player output controls accessible", "Fix quick settings banner contrast")
        ]}
        result = self.render(data)
        self.assertIn("2 patches · 1 app", result)
        self.check_gallery(data, result)
        for slug in ("keep-player-output-controls-accessible", "fix-quick-settings-banner-contrast"):
            self.assertIn(f"[Before / after](#preview-{slug})", result)
        self.assertNotIn("<details open>", result)

    def test_finamp_information_patch_has_a_direct_before_after_preview(self):
        data = {"version": "1.6.4", "patches": [{
            "name": "Show album and track information", "description": "Read Jellyfin descriptions",
            "compatiblePackages": [{"packageName": "com.unicornsonlsd.finamp", "name": "Finamp",
                                    "targets": [{"version": "1.0.1"}]}]}]}
        result = self.render(data)
        self.check_gallery(data, result)
        self.assertIn("#preview-show-album-and-track-information", result)
        self.assertIn('src="tests/finamp/evidence/2026-11-05-notes/track-before.png"', result)
        self.assertIn('src="tests/finamp/evidence/2026-11-05-notes/track-after.png"', result)

    def test_seven_fix_compact_excludes_retired_banner_preview(self):
        data = {"version": "2.0.0", "patches": [{
            "name": "Finamp complete: all seven fixes", "description": "Seven Finamp fixes",
            "compatiblePackages": [{"packageName": "com.unicornsonlsd.finamp", "name": "Finamp",
                                    "targets": [{"version": "1.0.1"}]}]}]}
        result = self.render(data)
        self.check_gallery(data, result)
        self.assertIn("Finamp Complete combines the fixes", result)
        self.assertIn("#preview-finamp-complete-all-seven-fixes", result)
        self.assertNotIn("#preview-fix-quick-settings-banner-contrast", result)

    def test_compact_default_keeps_individual_previews_without_duplicate_anchor(self):
        data = {"version": "2.0.0", "patches": [{
            "name": "Finamp Complete", "description": "All Finamp fixes",
            "compatiblePackages": [{"packageName": "com.unicornsonlsd.finamp", "name": "Finamp",
                                    "targets": [{"version": "1.0.1"}]}]}]}
        result = self.render(data)
        self.assertIn("1 patch · 1 app", result)
        self.assertEqual(result.count('id="preview-finamp-complete"'), 1)
        self.assertIn('id="preview-show-album-and-track-information"', result)
        self.assertIn('id="preview-song-artist-order"', result)
        previews = result.split("<!-- PATCHES_PREVIEWS_START -->")[1].split("<!-- PATCHES_PREVIEWS_END -->")[0]
        self.assertEqual(previews.count("<summary>"), 8)

    def test_mihon_preview_embeds_real_pair_and_guide(self):
        data = {"version": "1.5.0", "patches": [{
            "name": "Preserve excluded Default-category downloads",
            "description": "Honor the existing Default deletion exclusion", "use": False,
            "compatiblePackages": [{"packageName": "app.mihon", "name": "Mihon",
                                    "targets": [{"version": "0.21.3"}]}]}]}
        result = self.render(data)
        self.check_gallery(data, result)
        self.assertIn("docs/MIHON.md", result)
        self.assertIn('src="tests/mihon/evidence/2026-10-30/before.png"', result)
        self.assertIn('src="tests/mihon/evidence/2026-10-30/after.png"', result)
        self.assertIn("Marc Went / Dunky13", result)

    def test_readme_embeds_available_pairs_with_root_relative_paths(self):
        data = json.loads((ROOT / "patches-list.json").read_text())
        result = self.render(data)
        previews = result.split("<!-- PATCHES_PREVIEWS_START -->")[1].split("<!-- PATCHES_PREVIEWS_END -->")[0]
        # The alternate Finamp source has its own previews without affecting
        # the released default bundle's metadata count.
        names = {p["name"] for p in data["patches"]}
        from finamp_catalogue import catalogue
        extra = len(catalogue()[1]) if "Finamp complete: all seven fixes" in names or "Finamp Complete" in names else 1
        illustrated = illustrated_patches(data)
        self.assertEqual(previews.count("<summary>"), len(illustrated) + extra)
        self.assertEqual(len(re.findall(r"^### ", previews, re.MULTILINE)), illustrated_app_count(data))
        self.assertGreaterEqual(len(re.findall(r'<img [^>]*alt="(?:Before|After):', previews)), 2 * len(illustrated))
        self.assertNotIn("## About these comparisons", previews)
        sections = dict(re.findall(r'<a id="preview-([^"]+)"></a>(.*?)(?=\n<a id=|\Z)', previews, re.DOTALL))
        compact_slug = ("finamp-complete-all-seven-fixes"
                        if "Finamp complete: all seven fixes" in names
                        else "finamp-complete")
        compact = sections[compact_slug]
        self.assertIn("captures do not depict the compact bundle", compact)
        self.assertEqual(len(re.findall(r'<img [^>]*alt="(?:Before|After):', compact)), 2)
        for patch in illustrated:
            slug = re.sub(r"-+", "-", re.sub(r"[^a-z0-9]+", "-", patch["name"].lower())).strip("-")
            with self.subTest(patch=patch["name"]):
                images = re.findall(r'<img src="([^"]+)"[^>]+alt="([^"]+)"', sections[slug])
                self.assertRegex(sections[slug], r'^\s*<details>\s*<summary>')
                self.assertGreaterEqual(len(images), 2)
                self.assertEqual(len(images) % 2, 0)
                for before, after in zip(images[::2], images[1::2]):
                    self.assertTrue(before[1].startswith("Before:"))
                    self.assertTrue(after[1].startswith("After:"))
                for source, _ in images:
                    if not source.startswith("https://"):
                        self.assertTrue((ROOT / source).is_file(), source)
        ids = re.findall(r'<a id="([^"]+)">', result)
        self.assertEqual(len(ids), len(set(ids)), "README anchors must remain distinct")
        self.assertIn("**Source-widget comparison, not Android APK screenshots.**", previews)
        self.assertIn("**Breal versus Penguin comparison.**", previews)
        self.assertIn("**Previous versus revised Morphe patch.**", previews)
        calendar = sections["readable-calendar-descriptions"]
        for surface in ("Editor", "Day list", "Widget", "Reminder"):
            self.assertIn(f"**{surface}**", calendar)
        self.assertEqual(len(re.findall(r'<img ', calendar)), 8)

    def test_finamp_hero_count_follows_metadata_instead_of_stale_copy(self):
        data = json.loads((ROOT / "patches-list.json").read_text())
        count = sum(any(package.get("packageName") == "com.unicornsonlsd.finamp"
                        for package in patch.get("compatiblePackages", [])) for patch in data["patches"])
        stale = re.sub(r"Explore the \d+ Finamp patches", "Explore the 3 Finamp patches", (ROOT / "README.md").read_text())
        noun = "patch" if count == 1 else "patches"
        self.assertIn(f"Explore the {count} Finamp {noun}", self.render(data, readme=stale))
        data["patches"] = [{"name": "Song artist order", "description": "Sort song credits",
                            "compatiblePackages": [{"packageName": "com.unicornsonlsd.finamp",
                                                    "name": "Finamp", "targets": [{"version": "1.0.1"}]}]}]
        result = self.render(data, readme=stale)
        self.assertIn("Explore the 1 Finamp patch →", result)
        self.assertNotIn("Explore the 3 Finamp patches", result)
        previews = result.split("<!-- PATCHES_PREVIEWS_START -->")[1].split("<!-- PATCHES_PREVIEWS_END -->")[0]
        self.assertEqual(len(re.findall(r'<img [^>]*alt="(?:Before|After):', previews)), 4)

    def test_patch_without_visual_example_is_listed_without_a_dead_preview_link(self):
        with tempfile.TemporaryDirectory() as tmp:
            metadata, target = Path(tmp) / "patches.json", Path(tmp) / "README.md"
            metadata.write_text(json.dumps({"version": "2.0.0", "patches": [{"name": "Missing evidence"}]}))
            original = (ROOT / "README.md").read_bytes()
            target.write_bytes(original)
            result = subprocess.run([sys.executable, str(SCRIPT), "pengusto/penguin-patches", "main", str(metadata), str(target)], capture_output=True, text=True)
            self.assertEqual(result.returncode, 0, result.stderr)
            rendered = target.read_text()
            self.assertIn("Missing evidence", rendered)
            self.assertNotIn("#preview-missing-evidence", rendered)

    def test_unknown_and_universal_patches_do_not_gain_dead_links(self):
        data = {"version": "2.0.0", "patches": [
            {"name": "New app fix", "description": "Keep \\1 literal", "compatiblePackages": [
                {"packageName": "example.new", "name": "New app", "targets": [{"version": "2.0"}]}]},
            {"name": "Universal fix", "description": "Works across apps"},
        ]}
        result = self.render(data, readme="Intro\n<!-- PATCHES_START -->\n<!-- PATCHES_END -->\nFooter")
        self.assertNotIn("<details open>", result)
        self.assertIn('id="new-app-fix"', result)
        self.assertIn("<summary>📦 New app", result)
        self.assertIn('id="universal-fix"', result)
        self.assertNotIn("](#", result)
        self.assertIn("Keep \\1 literal", result)
        self.assertTrue(result.endswith("Footer"))


if __name__ == "__main__":
    unittest.main()
