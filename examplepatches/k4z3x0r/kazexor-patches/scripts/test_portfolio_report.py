"""Do not copy source code into a diagnostic report, even for overlapping findings."""
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

from omega_deep_patch_audit import has_local_bytecode_mutation


class OmegaMutationEvidence(unittest.TestCase):
    def test_called_bytecode_helper_counts_as_mutation(self):
        source = """
internal fun installBehavior(body: MutableMethodImplementation) {
    body.replaceInstruction(index, newInstruction)
}
"""
        self.assertTrue(has_local_bytecode_mutation(source, "execute { installBehavior(body) }"))
        self.assertFalse(has_local_bytecode_mutation(source, "execute { /* installBehavior(body) */ }"))
        self.assertFalse(has_local_bytecode_mutation(source, 'execute { println("installBehavior(body)") }'))
        self.assertFalse(has_local_bytecode_mutation(source, "execute { settings.installBehavior(body) }"))

    def test_read_or_text_only_helper_does_not_count(self):
        source = """
private fun inspectBehavior(body: MutableMethodImplementation) {
    // body.replaceInstruction(index, newInstruction)
    log("body.removeInstruction(index)")
    other.replaceInstruction(index, newInstruction)
    val original = body.instructions[index]
}
"""
        self.assertFalse(has_local_bytecode_mutation(source, "execute { inspectBehavior(body) }"))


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
