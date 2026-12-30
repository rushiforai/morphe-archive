"""docs/patch-blocklist.md: its tables list only apps the bundle does not patch, once each, in whole rows."""
import re
import unittest
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
BLOCKLIST = ROOT / "docs" / "patch-blocklist.md"
CONSTANTS = ROOT / "patches/src/main/kotlin/app/template/patches/shared/Constants.kt"
PACKAGE = re.compile(r"`([A-Za-z]\w*(?:\.\w+)+)`")


def problems(blocklist: str, shipped: set[str]) -> list[str]:
    found, seen, width = [], Counter(), 0
    for number, line in enumerate(blocklist.splitlines(), 1):
        if not line.startswith("|"):
            width = 0
            continue
        cells = [cell.strip() for cell in line.strip().strip("|").split("|")]
        if not width:  # the header row
            width = len(cells)
            continue
        if set(line) <= set("|- :"):
            continue
        if len(cells) != width:
            found.append(f"line {number}: {cells[0]} has {len(cells)} cells, the table has {width}")
            continue
        packages = PACKAGE.findall(cells[1])
        # The second column of the shell table is "package version (versionCode)".
        packages = packages or re.findall(r"`([A-Za-z]\w*(?:\.\w+)+)", cells[1])
        if not packages:
            found.append(f"line {number}: {cells[0]} names no package")
        for package in packages:
            seen[package] += 1
            if package in shipped:
                found.append(f"line {number}: {cells[0]} ({package}) is a supported app; "
                             "put it under 'Patch limitations worth remembering'")
    return found + [f"{package} is listed {count} times" for package, count in seen.items() if count > 1]


class PatchBlocklistTest(unittest.TestCase):
    def test_the_blocklist_is_tidy(self):
        shipped = set(re.findall(r'packageName\s*=\s*"([^"]+)"', CONSTANTS.read_text(encoding="utf-8")))
        self.assertGreater(len(shipped), 50)
        self.assertEqual([], problems(BLOCKLIST.read_text(encoding="utf-8"), shipped))

    def test_it_reports_each_kind_of_mistake(self):
        table = ("| App | Package | Why |\n|---|---|---|\n| A | `com.a.app` | x |\n| B | `com.b.app` | x |\n"
                 "| B again | `com.b.app` | x |\n| C | `com.c.app` x |\n| D | none | x |\n")
        text = "\n".join(problems(table, {"com.a.app"}))
        for expected in ("A (com.a.app) is a supported app", "com.b.app is listed 2 times", "C has 2 cells", "D names no package"):
            self.assertIn(expected, text)


if __name__ == "__main__":
    unittest.main()
