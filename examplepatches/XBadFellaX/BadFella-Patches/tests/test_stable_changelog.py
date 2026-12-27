from pathlib import Path
import sys
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "tools"))
from stable_changelog import drop, headings, repeated, restore

CHANGELOG = """## 2.0.0 (2026-02-03)

* **App:** everything since 1.0.0

## 2.0.0-dev.2 (2026-02-02)

- **App:** second

## 2.0.0-dev.1 (2026-02-01)

- **App:** first

## 1.0.0 (2026-01-01)

* **App:** start
"""


class StableChangelogTests(unittest.TestCase):
    def test_drop_then_restore_returns_the_same_changelog(self):
        dev, held = drop(CHANGELOG, "2.0.0")
        self.assertEqual(headings(dev), ["2.0.0-dev.2", "2.0.0-dev.1", "1.0.0"])
        self.assertEqual(restore(dev, held), CHANGELOG)
        self.assertEqual(restore(CHANGELOG, held), CHANGELOG)

    def test_restore_goes_below_the_next_previews(self):
        dev, held = drop(CHANGELOG, "2.0.0")
        dev = "## 2.1.0-dev.1 (2026-02-04)\n\n- **App:** next\n\n" + dev
        self.assertEqual(headings(restore(dev, held))[:3], ["2.1.0-dev.1", "2.0.0", "2.0.0-dev.2"])

    def test_only_a_stable_with_its_last_previews_code_is_repeated(self):
        compared = []
        self.assertEqual(repeated(CHANGELOG, same=lambda *pair: compared.append(pair) or True), "2.0.0")
        self.assertEqual(compared, [("2.0.0-dev.2", "2.0.0")])
        self.assertIsNone(repeated(CHANGELOG, same=lambda *pair: False))

    def test_an_older_stable_is_left_alone_once_the_latest_is_out(self):
        older = CHANGELOG + "\n## 1.0.0-dev.1 (2025-12-31)\n\n- **App:** preview\n"
        dev, held = drop(older, "2.0.0")
        self.assertIsNone(repeated(dev, held, same=lambda *pair: True))
        released = "## 2.1.0 (2026-02-05)\n\n## 2.1.0-dev.1 (2026-02-04)\n\n" + restore(dev, held)
        self.assertEqual(repeated(released, held, same=lambda *pair: True), "2.1.0")


if __name__ == "__main__":
    unittest.main()
