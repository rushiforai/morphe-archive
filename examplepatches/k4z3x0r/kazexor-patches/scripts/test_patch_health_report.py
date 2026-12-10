#!/usr/bin/env python3
"""Tests that patch-health ownership and review status are explicit and honest."""
import pathlib
import sys
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
from patch_health_report import build


class PatchHealthReportTest(unittest.TestCase):
    def test_every_app_has_explicit_unassigned_owner_and_review_state(self):
        report = build(pathlib.Path(__file__).resolve().parents[1])
        self.assertGreater(report["summary"]["apps"], 0)
        for app in report["apps"]:
            self.assertTrue(app["owner"] is None or isinstance(app["owner"], str))
            self.assertEqual(app["ownership_status"], "assigned" if app["owner"] else "unassigned")
            self.assertEqual(app["runtime_review"], "required")
            self.assertGreater(app["patch_count"], 0)


if __name__ == "__main__":
    unittest.main()
