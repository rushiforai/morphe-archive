import copy
import contextlib
import io
import json
import tempfile
from pathlib import Path
import unittest

from unittest.mock import patch

from audit_opera import ROOT, audit, main, select


class CatalogAudit(unittest.TestCase):
    def setUp(self):
        self.catalog = json.loads((ROOT / "patches-list.json").read_text())

    def test_distinct_inputs(self):
        for package, version in (("com.opera.browser", "105.1.5290.92006"), ("com.opera.gx", "3.3.19")):
            result = select(self.catalog, package, version)
            self.assertEqual(result["pinned"].count("Remove sponsored Speed Dial"), 1)

    def test_unknown_version_is_never_pinned(self):
        result = select(self.catalog, "com.opera.browser", "999.1")
        self.assertFalse(result["pinned"])
        self.assertIn("Remove ad & tracking permissions", result["wildcard_only"])
        self.assertIn("Disable bundled Opera Site Fixes", result["excluded"])

    def test_reject_other_formats(self):
        with self.assertRaises(ValueError):
            select(self.catalog, "com.opera.browser.beta", "105.1.5290.91889")

    def test_split_marker_order(self):
        for fields in ("split='config.en' versionName='3.3.19'",
                       "versionName='3.3.19' split='config.en'"):
            line = "package: name='com.opera.gx' versionCode='1' " + fields
            with patch("audit_opera.subprocess.check_output", return_value=line):
                with self.assertRaisesRegex(ValueError, "standalone"):
                    audit(ROOT / "split.apk", "aapt")

    def test_different_digest_requires_review(self):
        line = "package: name='com.opera.gx' versionCode='1' versionName='3.3.19'"
        row = json.loads((ROOT / "evidence/stock-1.5/gx.json").read_text())[0]
        row["sha256"] = "0" * 64
        with patch("audit_opera.subprocess.check_output", return_value=line), \
                patch("audit_opera.inspect", return_value=row):
            report = audit(ROOT / "gx.apk", "aapt")
        self.assertTrue(report["needs_review"])
        self.assertEqual(report["runtime"], "untested")
        self.assertFalse(report["lost"])

    def test_snapshot_boundaries(self):
        boot = "Ignore browser boot failures"
        for version, group in (("103.3.5234.91185", "pinned"), ("105.1.5290.92006", "excluded"),
                               ("999.1", "excluded")):
            self.assertIn(boot, select(self.catalog, "com.opera.browser", version)[group])
        mini = select(self.catalog, "com.opera.mini.native", "99.9.2254.3456")
        self.assertEqual(set(mini["pinned"]), {"Limit Mini measurement endpoints",
                                               "Remove ad & tracking permissions"})
        self.assertIn("Mini private defaults", mini["excluded"])


    def test_invalid_catalog_version_or_structure(self):
        for bad in ({}, {"patches": []}, {"version": 16}, {"version": "1.6.0", "patches": None}):
            with self.assertRaises(ValueError):
                select(bad, "com.opera.gx", "3.3.19")
        bad = copy.deepcopy(self.catalog)
        del bad["patches"][0]["compatiblePackages"]
        with self.assertRaises(ValueError):
            select(bad, "com.opera.gx", "3.3.19")

    def test_cli_reports_invalid_catalog_without_traceback(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            (root / "patches-list.json").write_text('{"patches":[]}')
            line = "package: name='com.opera.gx' versionCode='1' versionName='3.3.19'"
            errors = io.StringIO()
            with patch("audit_opera.ROOT", root), patch("audit_opera.subprocess.check_output", return_value=line), contextlib.redirect_stderr(errors):
                with self.assertRaises(SystemExit) as result:
                    main([str(root / "gx.apk")])
            self.assertEqual(result.exception.code, 2)
            self.assertIn("Invalid patch catalog version", errors.getvalue())
            self.assertNotIn("Traceback", errors.getvalue())

    def test_incomplete_comparison_is_rejected(self):
        line = "package: name='com.opera.gx' versionCode='1' versionName='3.3.19'"
        with patch("audit_opera.subprocess.check_output", return_value=line), patch("audit_opera.inspect", return_value={}), patch("audit_opera.compare", return_value={}):
            with self.assertRaisesRegex(ValueError, "Invalid stock comparison"):
                audit(ROOT / "gx.apk", "aapt")

    def test_boot_patch_targets_are_pinned_by_distribution(self):
        row = next(row for row in self.catalog["patches"] if row["name"] == "Ignore browser boot failures")
        actual = {(pkg["packageName"], pkg["apkFileType"]): [t["version"] for t in pkg["targets"]]
                  for pkg in row["compatiblePackages"]}
        self.assertEqual(actual, {
            ("com.opera.browser", "APK"): ["103.3.5234.91185"],
            ("com.opera.browser", "APKM"): ["103.3.5234.91185"],
            ("com.opera.browser.beta", "APKM"): ["104.0.5262.91143"],
        })
