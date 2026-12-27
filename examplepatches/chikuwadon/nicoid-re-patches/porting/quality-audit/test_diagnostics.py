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


class BoundedDiagnosticsTests(unittest.TestCase):
    def test_sources_examples_and_levels(self):
        import io
        from compact_log import summarize_stream
        raw=(b'1 2 I Tag: a w b\r\n1 2 w Tag: first\r\n2 2 E Tag: second\n'
             b'1 2 E Tag: at first.trace\n2 2 E Tag: caused by: second.trace\n'
             b'2 2 I Tag: reset\n2 2 E Tag: suppressed: orphan\n'
             b'at unmatched\n1 3 E Tag: at differentTid\n1 2 E Other: at differentTag\n'
             b'1 2 f Tag: last\nplain W marker\ninfo: actual ERROR\n')
        variants=[summarize_stream(io.BytesIO(raw),n) for n in (0,1,20)]
        for row in variants:
            self.assertEqual((row['matched_lines'],row['distinct_matches'],row['trace_lines'],row['orphan_trace_lines']),(4,4,6,4))
            self.assertEqual(row['sha256'],hashlib.sha256(raw).hexdigest())
        self.assertEqual([e['trace'][0]['line'] for e in variants[-1]['examples'][:2]],[4,5])
        raw=b'plain error\n1 2 E Tag: header\nat no source\n'
        self.assertEqual(summarize_stream(io.BytesIO(raw))['orphan_trace_lines'],1)

    def test_native_bounds_and_partial_results(self):
        import io
        from compact_log import summarize_stream, MAX_LINE, MAX_SOURCES
        def report(raw): return summarize_stream(io.BytesIO(raw))
        self.assertEqual(report(b'')['lines'],0)
        self.assertEqual(report(b'wArNiNg\xff')['invalid_utf8_lines'],1)
        raw=b'wArNiNg '+b'a'*(MAX_LINE-8)
        self.assertEqual(report(raw+b'\n')['unclassified_oversize_lines'],0)
        huge=raw+b'a'*9000000+b'\r\n'
        row=report(huge+b'warning end')
        self.assertEqual((row['bytes'],row['lines'],row['unclassified_oversize_lines'],row['matched_lines']),
                         (len(huge)+11,2,1,1))
        self.assertIsNone(row['distinct_matches'])
        self.assertEqual(row['sha256'],hashlib.sha256(huge+b'warning end').hexdigest())
        self.assertFalse(row['classification_complete'])
        long=b'warning '+b'a'*1600
        row=report(long+b'A\n'+long+b'B\n'+long+b'A')
        self.assertEqual((row['hashed_key_lines'],row['distinct_matches'],[e['count'] for e in row['examples']]),(3,2,[2,1]))
        row=report(b''.join(f'{n} 1 W T: hello\n'.encode() for n in range(MAX_SOURCES+1))+b'0 1 E T: at orphan')
        self.assertEqual((row['evicted_source_contexts'],row['orphan_trace_lines']),(1,1))
        with self.assertRaises(ValueError):
            summarize_stream(io.BytesIO(),0,10**9)

    def test_cache_limits_identity_and_races(self):
        import os
        from unittest import mock
        import compact_log
        with tempfile.TemporaryDirectory() as d:
            p=Path(d)/'log'
            p.write_bytes(b'warning A\n')
            cache=DiagnosticCache()
            sha='a'*40
            report,hit=cache.report(p,sha)
            report['examples'].clear()
            self.assertFalse(hit)
            self.assertEqual(len(cache.report(p,sha)[0]['examples']),1)
            self.assertFalse(cache.report(p,sha,max_distinct=21)[1])
            with mock.patch('sys.version','different-python'):
                self.assertFalse(cache.report(p,sha)[1])
            cache.tool_identity=('changed tool',)
            self.assertFalse(cache.report(p,sha)[1])
            st=p.stat()
            p.write_bytes(b'warning B\n')
            os.utime(p,ns=(st.st_atime_ns,st.st_mtime_ns))
            self.assertFalse(cache.report(p,sha)[1])
            small=DiagnosticCache(max_bytes=1)
            self.assertFalse(small.report(p,sha)[1])
            self.assertFalse(small.report(p,sha)[1])
            self.assertEqual((len(small.entries),small.retained_bytes),(0,0))
            budget=len(next(iter(cache.entries.values())))+30
            small=DiagnosticCache(max_bytes=budget)
            small.report(p,sha);small.report(p,'b'*40)
            self.assertLessEqual(small.retained_bytes,budget)
            self.assertLessEqual(len(small.entries),1)
            original=compact_log.summarize_stream
            for replace in (True,False):
                def mutate(stream,*a):
                    value=original(stream,*a)
                    if replace:
                        alt=p.with_name('other');alt.write_bytes(b'warning C\n');alt.replace(p)
                    else:
                        p.write_bytes(b'warning F\n')
                    return value
                with mock.patch('compact_log.summarize_stream',mutate):
                    with self.assertRaisesRegex(ValueError,'input changed'):
                        cache.report(p,'c'*40)
            with self.assertRaises(FileNotFoundError):
                cache.report(p.with_name('missing'),sha)



if __name__ == "__main__":
    unittest.main()
