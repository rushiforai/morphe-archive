"""Regression tests for the release catalog, issue forms and offline Markdown checks."""
import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest
from xml.etree import ElementTree

from check_docs import problems

ROOT = Path(__file__).resolve().parents[1]
GENERATOR = ROOT / ".github/scripts/generate_patches_readme.py"
REPO = "k4z3x0r/kazexor-patches"


class CatalogTests(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name).resolve()
        for name in ("README.md", "PATCHES.md", "patches-list.json", "patches-bundle.json"):
            shutil.copyfile(ROOT / name, self.root / name)
        for name in (".github/assets", ".github/ISSUE_TEMPLATE"):
            shutil.copytree(ROOT / name, self.root / name)
        self.readme = self.root / "README.md"
        self.catalog = self.root / "patches-list.json"
        self.form = self.root / ".github/ISSUE_TEMPLATE/bug_report.yml"

    def generate(self, *args, success=True):
        run = subprocess.run(
            [sys.executable, "-X", "utf8", str(GENERATOR), *args], cwd=self.root,
            capture_output=True, encoding="utf-8", timeout=30,
        )
        self.assertEqual(run.returncode == 0, success, run.stderr or run.stdout)
        return run.stderr

    def test_four_app_catalog_and_baseline(self):
        data = json.loads(self.catalog.read_text(encoding="utf-8"))
        expected = {"com.google.android.apps.photos": 35, "com.locket.Locket": 50,
                    "com.netflix.mediaclient": 50, "com.zing.zalo": 65}
        names = set()
        counts = {}
        for patch in data["patches"]:
            self.assertTrue(patch["description"].strip())
            name = patch["name"].strip().casefold()
            self.assertTrue(name and not name.startswith("x0r"))
            self.assertNotIn(name, names)
            names.add(name)
            package, = patch["compatiblePackages"]
            key = package["packageName"]
            counts[key] = counts.get(key, 0) + 1
        self.assertEqual(counts, expected)
        baseline = json.loads((ROOT / "docs/compatibility/app-baseline.json").read_bytes())
        self.assertEqual({a["packageName"]: a["patchRegistry"]["patchCount"]
                          for a in baseline["apps"]}, expected)
        registry = json.loads((ROOT / "docs/provenance-registry.json").read_bytes())
        self.assertEqual({a["packageName"]: a["patchCount"] for a in registry["applications"]}, expected)

    def test_update_all_outputs(self):
        data = json.loads(self.catalog.read_text(encoding="utf-8"))
        patch = next(p for p in data["patches"] if len(p.get("compatiblePackages") or []) == 1)
        package = patch["compatiblePackages"][0]["packageName"]
        # Use existing icons only. One patch shared across two apps must count once.
        other = next(p["compatiblePackages"][0] for p in data["patches"]
                     if p.get("compatiblePackages") and p["compatiblePackages"][0]["packageName"] != package)
        patch["compatiblePackages"].append(other)
        data["patches"] = [patch]
        self.catalog.write_text(json.dumps(data), encoding="utf-8")
        self.generate(REPO, "dev" if "-dev." in data["version"] else "main")
        self.generate("--check")
        self.assertIn("1 patch · 2 apps", self.readme.read_text(encoding="utf-8"))
        self.assertIn("**1 patch** across **2 apps**", (self.root / "PATCHES.md").read_text(encoding="utf-8"))
        for svg in (self.root / ".github/assets").glob("kazexor-banner-*.svg"):
            text = ElementTree.parse(svg).find(".//*[@data-catalog='total']")
            self.assertEqual(text.text, "2 Apps · 1 Patch")
        for form in self.form.parent.glob("*.yml"):
            if form.name != "config.yml":
                options = form.read_text(encoding="utf-8").split("# catalog:start")[1].split("# catalog:end")[0]
                self.assertEqual(options.count("        - "), 2)
        self.assertIn("Khác / Other", self.form.read_text(encoding="utf-8"))

    def test_drift_is_reported_without_rewriting(self):
        modified = self.form.read_text(encoding="utf-8").replace("# catalog:start", '# catalog:start\n        - "Old"')
        self.form.write_text(modified, encoding="utf-8")
        self.assertIn("bug_report.yml", self.generate("--check", success=False))
        self.assertEqual(self.form.read_text(encoding="utf-8"), modified)

    def test_missing_marker_and_manifest_mismatch(self):
        self.readme.write_text("<!-- PATCHES_START -->", encoding="utf-8")
        self.assertIn("marker pair", self.generate("--check", success=False))
        bundle = self.root / "patches-bundle.json"
        bundle.write_text('{"version":"wrong"}', encoding="utf-8")
        self.assertIn("versions differ", self.generate("--check", success=False))

    def test_relative_links_and_anchors(self):
        self.readme.write_text(
            '# Example heading\n<a id="custom"></a>\n[ok](#custom) [ok](#example-heading)\n'
            '[missing](gone.md) [bad](#unknown)\n~~~\n[example](missing.md)\n~~~\n',
            encoding="utf-8",
        )
        errors = list(problems(self.readme, self.root))
        self.assertEqual(len(errors), 2)
        self.assertIn("gone.md", errors[0])
        self.assertIn("#unknown", errors[1])


if __name__ == "__main__":
    unittest.main()
