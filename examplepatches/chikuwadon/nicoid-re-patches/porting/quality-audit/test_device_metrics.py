import tempfile
import unittest
from pathlib import Path

from device_metrics import frame_durations, patch_metrics, summarize


class MetricsTests(unittest.TestCase):
    def test_manager_log(self):
        template = '''[INFO] Source: name="nicoid Re Patches" version="2.4.2-dev.6"
[INFO] legacy dependency audit: certified DEX, skipped 1, scanned 2, 735 ms
[INFO] removed 4066 obsolete advertising classes, audit 2689 ms
[INFO] removed 82 residual dependency classes, full reference audit 1048 ms
[INFO] Patched apk saved (patch=8.088s compile=4.744s write=2ms)
[INFO] Heap after patching: average=315MB max=718MB
[INFO] Patching succeeded: elapsed=13154ms'''
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            logs = [root / name for name in ("first.log", "second.log")]
            for path in logs:
                path.write_text(template)
            report = patch_metrics(logs)
            self.assertEqual(report["metrics"]["patch_ms"]["median"], 8088)
            self.assertEqual(report["metrics"]["ads_audit_ms"]["median"], 2689)
            self.assertEqual(report["metrics"]["heap_max_mb"]["samples"], 2)
            logs[1].write_text(template.replace("dev.6", "dev.5"))
            with self.assertRaises(ValueError):
                patch_metrics(logs)

    def test_frame_parsing_skips_incomplete_and_unmeasured_frames(self):
        log = """---PROFILEDATA---
Flags,IntendedVsync,FrameCompleted
0,1000000,21000000
1,1000000,80000000
0,1000000,9223372036854775807
0,1000000,11000000
---PROFILEDATA---
"""
        self.assertEqual(summarize(list(frame_durations(log))), {
            "samples": 2, "median": 15, "p95": 20, "max": 20,
        })


if __name__ == "__main__":
    unittest.main()
