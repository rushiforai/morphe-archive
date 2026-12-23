import copy
import json
from pathlib import Path
import unittest
import subprocess

from check_snapshot_catalog import check, expected


class CatalogTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        root = Path(__file__).resolve().parents[1]
        cls.base = json.loads((root / "patches-list.json").read_bytes())
        if cls.base["version"] != "1.4.0" or not any(
                t["version"] is None for r in cls.base["patches"]
                if r["name"] == "Disable Rewards by default"
                for p in r["compatiblePackages"] for t in p["targets"]):
            cls.base = json.loads(subprocess.check_output(
                ["git", "show", "238fffcc4e792d9f2bcae4d36f111c0d72c19d18:patches-list.json"], cwd=root))
        cls.valid = {"patches": list(expected(cls.base).values())}

    def test_disjoint_speed_dial_entries_are_distinct(self):
        check(self.base, self.valid)
        rows = [r for r in self.valid["patches"] if r["name"] == "Remove sponsored Speed Dial"]
        self.assertEqual(len(rows), 2)

    def test_detects_old_scope(self):
        with self.assertRaises(ValueError):
            check(self.base, self.base)

    def test_rejects_duplicate(self):
        bad = copy.deepcopy(self.valid)
        bad["patches"].append(bad["patches"][0])
        with self.assertRaises(ValueError):
            check(self.base, bad)

    def test_rejects_missing_patch(self):
        with self.assertRaises(ValueError):
            check(self.base, {"patches": self.valid["patches"][:-1]})

    def test_rejects_download_default_change(self):
        bad = copy.deepcopy(self.valid)
        next(r for r in bad["patches"] if r["name"] == "External download manager")["default"] = True
        with self.assertRaises(ValueError):
            check(self.base, bad)


if __name__ == "__main__":
    unittest.main()
