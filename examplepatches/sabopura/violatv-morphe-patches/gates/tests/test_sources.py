import ast
import pathlib
import unittest

GATES = pathlib.Path(__file__).resolve().parents[1]


class Sources(unittest.TestCase):
    def test_every_gate_script_parses(self):
        # A gate that does not even parse fails only when it runs, maybe hours later (ads_probe.py, 2026-11-25).
        for script in sorted(GATES.glob("*.py")):
            with self.subTest(script=script.name):
                ast.parse(script.read_text(encoding="utf-8"), filename=str(script))


if __name__ == "__main__":
    unittest.main()
