"""The release gate must include development dependencies and fail closed."""
from contextlib import redirect_stdout, redirect_stderr
import io
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch

import npm_security_gate as gate


class AuditTest(unittest.TestCase):
    def run_gate(self, data, code):
        with tempfile.TemporaryDirectory() as folder:
            path = Path(folder) / "report.json"
            result = subprocess.CompletedProcess([], code, json.dumps(data), "")
            with patch.object(sys, "argv", ["gate", "--out", str(path)]), \
                    patch.object(gate.subprocess, "run", return_value=result) as run:
                with redirect_stdout(io.StringIO()), redirect_stderr(io.StringIO()):
                    status = gate.main()
                self.assertIn("--include=dev", run.call_args.args[0])
                if status != 2:
                    self.assertEqual(json.loads(path.read_text())["counts"], data["metadata"]["vulnerabilities"])
                return status

    def test_audit(self):
        counts = dict.fromkeys(["critical", "high", "moderate", "low", "info", "total"], 0)
        data = {"metadata": {"vulnerabilities": counts}, "vulnerabilities": {}}
        self.assertEqual(self.run_gate(data, 0), 0)
        self.assertEqual(self.run_gate(data, 1), 2)
        for level in ("critical", "high", "moderate", "low"):
            with self.subTest(level=level):
                counts[level] = counts["total"] = 1
                self.assertEqual(self.run_gate(data, 1), 1)
                counts[level] = counts["total"] = 0

    def test_incomplete_or_failed_audit(self):
        self.assertEqual(self.run_gate({"error": {"code": "OFFLINE"}}, 1), 2)
        self.assertEqual(self.run_gate({"metadata": {"vulnerabilities": {}}}, 0), 2)


if __name__ == "__main__":
    unittest.main()
