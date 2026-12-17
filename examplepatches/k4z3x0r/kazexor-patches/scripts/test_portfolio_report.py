"""Do not copy source code into a diagnostic report, even for overlapping findings."""
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest


class ReportPrivacy(unittest.TestCase):
    def test_overlapping_findings_never_echo_source(self):
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            source = root / "extensions" / "Example.java"
            source.parent.mkdir()
            sample = "ghp_" + "X" * 36
            source.write_text(
                f'registerReceiver(foo, "{sample}");\n'
                f'new ProcessBuilder("{sample}", "sh");\n', encoding="utf-8")
            report = root / "report.json"
            result = subprocess.run(
                [sys.executable, str(Path(__file__).with_name("portfolio_quality_gate.py")),
                 "--root", folder, "--json-out", str(report)],
                text=True, capture_output=True, timeout=20)
            self.assertEqual(result.returncode, 1)
            raw = report.read_text(encoding="utf-8")
            findings = json.loads(raw)
            self.assertEqual({x["check"] for x in findings["blockers"]},
                             {"ROOT_PROCESS_BUILDER", "SECRET_GH_TOKEN"})
            self.assertEqual(findings["warnings"][0]["line"], 1)
            self.assertTrue(all(sample not in output for output in (raw, result.stdout, result.stderr)))


if __name__ == "__main__":
    unittest.main()
