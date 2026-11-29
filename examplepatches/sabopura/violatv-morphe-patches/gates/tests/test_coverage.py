import pathlib
import sys
import tempfile
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import coverage  # noqa: E402

REPORT = """<?xml version="1.0" encoding="UTF-8"?>
<report name="x">
  <package name="io/github/sabopura/violatv/core">
    <sourcefile name="Startup.java">
      <line nr="14" mi="0" ci="3" mb="0" cb="0"/>
      <line nr="15" mi="2" ci="0" mb="0" cb="0"/>
      <line nr="16" mi="1" ci="4" mb="0" cb="0"/>
    </sourcefile>
  </package>
</report>
"""


class MissedLines(unittest.TestCase):
    def test_a_line_counts_when_any_of_it_ran(self):
        with tempfile.TemporaryDirectory() as d:
            path = pathlib.Path(d) / "coverage.xml"
            path.write_text(REPORT, encoding="utf-8")
            self.assertEqual(coverage.missed_lines(path), ["io/github/sabopura/violatv/core/Startup.java:15"])


if __name__ == "__main__":
    unittest.main()
