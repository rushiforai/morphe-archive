import hashlib
import tempfile
import unittest
from pathlib import Path
from compact_log import summarize
from diagnostic_cache import DiagnosticCache
from ci_summary import summarize as ci_summary

class DiagnosticsTest(unittest.TestCase):
    def test_log_and_cache(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "log"
            raw = b"12-12 01:00:00.001 E/test: error\n12-12 01:00:00.002 E/test: error\n    at example.method(File.java:1)\n"
            path.write_bytes(raw)
            report = summarize(path)
            self.assertEqual(report["sha256"], hashlib.sha256(raw).hexdigest())
            self.assertEqual(report["lines"], 3)
            self.assertEqual(report["matched_lines"], 2)
            self.assertEqual(report["distinct_matches"], 1)
            self.assertEqual(report["examples"][0]["trace_lines"], 1)
            self.assertEqual(summarize(path, 0)["omitted_distinct_matches"], 1)
            with self.assertRaises(ValueError):
                summarize(path, -1)
            cache = DiagnosticCache()
            sha = "a" * 40
            self.assertFalse(cache.report(path, sha)[1])
            self.assertTrue(cache.report(path, sha)[1])
            self.assertFalse(cache.report(path, sha, 0)[1])
            self.assertFalse(cache.report(path, "b" * 40)[1])
            path.write_bytes(raw + b"warning\n")
            self.assertFalse(cache.report(path, sha)[1])

    def test_bounded_cache_and_threadtime(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "log"
            path.write_text("12-12 01:00:00.001 123 456 E Tag: error\n" +
                            "".join("12-12 01:00:00.002 123 456 E Tag:     at example.method(File.java:1)\n" for _ in range(10)) +
                            "12-12 01:00:00.003 789 101 E Tag: error\n")
            report = summarize(path)
            example = report["examples"][0]
            self.assertEqual(example["count"], 2)
            self.assertEqual(example["trace_lines"], 10)
            self.assertEqual(example["omitted_trace_lines"], 2)
            cache = DiagnosticCache(max_entries=1)
            self.assertFalse(cache.report(path, "a" * 40)[1])
            self.assertFalse(cache.report(path, "b" * 40)[1])
            self.assertFalse(cache.report(path, "a" * 40)[1])
            self.assertEqual(len(cache.entries), 1)

    def test_stream_equivalence(self):
        import io
        from compact_log import summarize_stream
        raw = b"error\r\nwarning\ninvalid \xff\nerror"
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "log"
            path.write_bytes(raw)
            self.assertEqual(summarize(path), summarize_stream(io.BytesIO(raw)))

    def test_distinct_overflow(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "log"
            path.write_text("error a\nerror b\nerror c\nerror c\nerror a\n")
            report = summarize(path, limit=1, max_distinct=2)
            self.assertEqual(report["matched_lines"], 5)
            self.assertIsNone(report["distinct_matches"])
            self.assertEqual(report["distinct_matches_lower_bound"], 3)
            self.assertEqual(report["untracked_matched_lines"], 2)
            self.assertEqual(report["examples"][0]["count"], 2)
            self.assertIsNone(report["omitted_distinct_matches"])

    def test_metrics_integration(self):
        import subprocess
        import sys
        import json
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "log"
            path.write_text('Source: version="2.4.5"\n(patch=1.2s compile=2.3s\nPatching succeeded: elapsed=3500ms\nHeap after patching: max=512MB\nwarning\n')
            cmd = [sys.executable, str(Path(__file__).with_name("device_metrics.py")), "patch"]
            plain = json.loads(subprocess.check_output(cmd + [str(path)], text=True))
            enriched = json.loads(subprocess.check_output(cmd + ["--diagnostics", str(path)], text=True))
            self.assertEqual(enriched.pop("diagnostics"), [summarize(path)])
            self.assertEqual(plain, enriched)
            path.write_text("warning\n")
            for flags in ([], ["--diagnostics"]):
                result = subprocess.run(cmd + flags + [str(path)], capture_output=True)
                self.assertNotEqual(result.returncode, 0)

    def test_ci_snapshot_cli(self):
        import json
        import subprocess
        import sys
        sha = "a" * 40
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "runs.json"
            cmd = [sys.executable, str(Path(__file__).with_name("ci_summary.py")), sha, "--input-json", str(path)]
            path.write_text(json.dumps([{"headSha": sha, "status": "completed", "conclusion": "success"}]))
            result = subprocess.run(cmd, capture_output=True, text=True)
            self.assertEqual(result.returncode, 1)
            report = json.loads(result.stdout)
            self.assertTrue(report["historical_snapshot"])
            self.assertTrue(report["all_returned_success"])
            self.assertFalse(report["required_checks_verified"])
            for invalid in ("{}", "[1]", "not json", '[{"headSha":"wrong"}]'):
                path.write_text(invalid)
                result = subprocess.run(cmd, capture_output=True, text=True)
                self.assertEqual(result.returncode, 2)
                self.assertIn("CI summary unavailable", result.stderr)

    def test_ci(self):
        sha = "a" * 40
        self.assertFalse(ci_summary([], sha)["all_returned_success"])
        run = {"headSha": sha, "status": "in_progress", "conclusion": ""}
        self.assertFalse(ci_summary([run], sha)["all_returned_success"])
        run.update(status="completed", conclusion="success")
        result = ci_summary([run], sha)
        self.assertTrue(result["all_returned_success"])
        self.assertFalse(result["required_checks_verified"])
        run["conclusion"] = "failure"
        self.assertFalse(ci_summary([run], sha)["all_returned_success"])
        with self.assertRaises(ValueError):
            ci_summary([run], "b" * 40)

if __name__ == "__main__":
    unittest.main()
