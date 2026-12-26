"""Regression checks for Brams Keyboard Pro, points, and Brams Pass One patches."""
import json
from pathlib import Path
import unittest


ROOT = Path(__file__).resolve().parents[1]


class BramsPatchTests(unittest.TestCase):
    def test_brams_patch_unlocks_brams_pass_one_fail_closed(self):
        src = (ROOT / "patches/src/main/kotlin/app/badfella/patches/brams/BramsPatch.kt").read_text(
            encoding="utf-8"
        )
        self.assertIn("unlockBramsPassOne()", src)
        self.assertIn('classDefByStrings("life_granted")', src)
        self.assertIn('"life_granted" in strings && "life_server" in strings', src)
        self.assertIn('listOf("Landroid/content/Context;")', src)
        self.assertIn("Brams Pass One entitlement checker not found", src)

    def test_brams_dex_check_and_verifier_cover_1544_and_1549(self):
        dex_check = (ROOT / "tests/BramsDexCheck.java").read_text(encoding="utf-8")
        verifier = (ROOT / "tests/verify_brams_output.py").read_text(encoding="utf-8")
        self.assertIn('"1.5.44"', dex_check)
        self.assertIn('"1.5.49"', dex_check)
        self.assertIn("LQ1/i3;->e(Landroid/content/Context;)Z", dex_check)
        self.assertIn("LQ1/j3;->e(Landroid/content/Context;)Z", dex_check)
        self.assertIn('"1.5.49"', verifier)

    def test_catalog_mentions_brams_pass_one(self):
        catalog = json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8"))
        brams = [
            p
            for p in catalog["patches"]
            if p["name"] == "Brams Keyboard Pro and points"
        ]
        self.assertEqual(len(brams), 1)
        self.assertTrue(brams[0]["default"])
        self.assertIn("Brams Pass One", brams[0]["description"])


if __name__ == "__main__":
    unittest.main()
