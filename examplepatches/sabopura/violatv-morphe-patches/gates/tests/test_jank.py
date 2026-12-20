import io
import json
import pathlib
import sys
import tempfile
import unittest
from contextlib import redirect_stdout
from unittest import mock

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import jank  # noqa: E402

HEADER = (
    "Flags,IntendedVsync,Vsync,OldestInputEvent,NewestInputEvent,HandleInputStart,"
    "AnimationStart,PerformTraversalsStart,DrawStart,SyncQueued,SyncStart,"
    "IssueDrawCommandsStart,SwapBuffers,FrameCompleted,DequeueBufferDuration,QueueBufferDuration,"
)


def make_csv_row(flags, intended_ns, duration_ms):
    completed_ns = intended_ns + int(round(duration_ms * 1_000_000))
    cols = ["0"] * 16
    cols[0] = str(flags)
    cols[1] = str(intended_ns)
    cols[2] = str(intended_ns)
    cols[13] = str(completed_ns)
    return ",".join(cols) + ","


def sample_dump(total, janky, durations_ms, extra_rows=()):
    pct = (janky * 100.0 / total) if total else 0.0
    rows = [make_csv_row(0, 1_000_000_000 + i * 8_333_333, d) for i, d in enumerate(durations_ms)]
    rows.extend(extra_rows)
    return (
        "Applications Graphics Acceleration Info:\n"
        "** Graphics info for pid 12345 [tv.twitch.android.app] **\n"
        f"Stats since: 1000000ns\n"
        f"Total frames rendered: {total}\n"
        f"Janky frames: {janky} ({pct:.2f}%)\n"
        "50th percentile: 5ms\n"
        "95th percentile: 8ms\n"
        "99th percentile: 12ms\n"
        "---PROFILEDATA---\n"
        f"{HEADER}\n"
        + "\n".join(rows)
        + "\n---PROFILEDATA---\n"
    )


class JankGateTests(unittest.TestCase):
    def test_parses_summary_and_profiledata_csv_rows_filtering_non_zero_flags(self):
        # 20 smooth 120Hz frames (~4.0 - 5.9 ms) + 1 spike (7.8 ms), plus skipped non-zero Flag / malformed rows
        durations = [4.0 + i * 0.1 for i in range(20)] + [7.8]
        extra = [
            make_csv_row(1, 2_000_000_000, 95.0),  # Flags == 1 must be ignored
            "0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,",  # IntendedVsync == 0 ignored
            "0,5000,5000,0,0,0,0,0,0,0,0,0,0,4000,0,0,",  # completed < intended ignored
            "malformed,row",
            "0,not_int,0,0,0,0,0,0,0,0,0,0,0,9000,",
        ]
        # When total_frames == len(durations), sub-ms CSV percentiles are used directly.
        exact_stats = jank.parse_framestats(sample_dump(21, 1, durations, extra))
        self.assertEqual(21, exact_stats["total_frames"])
        self.assertAlmostEqual(5.0, exact_stats["p50_ms"], places=2)
        self.assertAlmostEqual(5.9, exact_stats["p95_ms"], places=2)

        # When total_frames > len(durations) (ring buffer wrapped), summary percentiles act as a floor so earlier spikes are not lost.
        dump = sample_dump(240, 2, durations, extra)
        stats = jank.parse_framestats(dump)
        self.assertEqual(240, stats["total_frames"])
        self.assertEqual(2, stats["janky_frames"])
        self.assertAlmostEqual(0.8333, stats["jank_percent"], places=3)
        self.assertEqual(21, stats["sampled_frames"])
        self.assertAlmostEqual(5.0, stats["p50_ms"], places=2)
        self.assertAlmostEqual(8.0, stats["p95_ms"], places=2)
        self.assertAlmostEqual(12.0, stats["p99_ms"], places=2)

    def test_multi_process_trailing_zero_section_and_missing_janky_summary_window(self):
        # Trailing :asr process section with 0 frames / 0ms percentiles must never overwrite main process percentiles.
        multi = (
            sample_dump(300, 3, [4.5, 5.0, 5.5])
            + "\n** Graphics info for pid 23456 [tv.twitch.android.app:asr] **\n"
            "Total frames rendered: 0\n"
            "Janky frames: 0 (0.00%)\n"
            "50th percentile: 0ms\n"
            "95th percentile: 0ms\n"
            "99th percentile: 0ms\n"
        )
        m_stats = jank.parse_framestats(multi)
        self.assertEqual(300, m_stats["total_frames"])
        self.assertEqual(8.0, m_stats["p95_ms"])
        self.assertEqual(12.0, m_stats["p99_ms"])

        # Total frames without Janky frames summary computes jank_percent over len(durations_ms), not summary_total.
        rows = [make_csv_row(0, 1_000_000_000 + i * 8_333_333, d) for i, d in enumerate([4.0, 5.0, 6.0, 12.0])]
        no_janky_line = (
            "Total frames rendered: 400\n"
            "---PROFILEDATA---\n" + HEADER + "\n" + "\n".join(rows) + "\n---PROFILEDATA---\n"
        )
        nj_stats = jank.parse_framestats(no_janky_line, frame_budget_ms=8.333)
        self.assertEqual(400, nj_stats["total_frames"])
        self.assertEqual(1, nj_stats["janky_frames"])
        self.assertAlmostEqual(25.0, nj_stats["jank_percent"], places=2)

    def test_csv_only_and_summary_only_fallbacks_work(self):
        # CSV-only without summary lines computes total and janky from frame_budget_ms (8.333ms at 120Hz)
        rows = [make_csv_row(0, 1_000_000_000 + i * 8_333_333, d) for i, d in enumerate([4.0, 5.0, 6.0, 12.0])]
        csv_only = "---PROFILEDATA---\n" + HEADER + "\n" + "\n".join(rows) + "\n---PROFILEDATA---\n"
        stats = jank.parse_framestats(csv_only, frame_budget_ms=8.333)
        self.assertEqual(4, stats["total_frames"])
        self.assertEqual(1, stats["janky_frames"])
        self.assertAlmostEqual(25.0, stats["jank_percent"], places=2)
        self.assertAlmostEqual(5.5, stats["p50_ms"], places=2)

        # Summary-only without PROFILEDATA falls back to summary percentiles
        summary_only = (
            "Total frames rendered: 100\n"
            "Janky frames: 1 (1.00%)\n"
            "50th percentile: 4ms\n"
            "95th percentile: 7ms\n"
            "99th percentile: 9ms\n"
        )
        s_stats = jank.parse_framestats(summary_only)
        self.assertEqual(100, s_stats["total_frames"])
        self.assertEqual(1, s_stats["janky_frames"])
        self.assertEqual(4.0, s_stats["p50_ms"])
        self.assertEqual(7.0, s_stats["p95_ms"])
        self.assertEqual(9.0, s_stats["p99_ms"])

    def test_cli_parse_mode_pass_fail_empty_and_json_output(self):
        with tempfile.TemporaryDirectory() as d:
            root = pathlib.Path(d)
            good = root / "good.txt"
            good.write_text(sample_dump(300, 3, [4.2, 4.8, 5.1, 5.5, 6.0, 6.4, 7.1]), encoding="utf-8")
            out_json = root / "out" / "jank.json"

            buf = io.StringIO()
            with redirect_stdout(buf):
                rc = jank.main(["jank.py", "--parse", str(good), "--max-jank-pct", "2.0", "--max-p95-ms", "8.33", "--out", str(out_json)])
            self.assertEqual(0, rc)
            self.assertIn("JANK: PASS", buf.getvalue())
            saved = json.loads(out_json.read_text(encoding="utf-8"))
            self.assertTrue(saved["passed"])
            self.assertEqual(300, saved["total_frames"])

            # Exceeding p95 or jank% returns exit code 1 with JANK: FAIL
            bad = root / "bad.txt"
            bad.write_text(sample_dump(100, 12, [6.0, 9.0, 14.0, 18.0, 22.0]), encoding="utf-8")
            buf = io.StringIO()
            with redirect_stdout(buf):
                rc = jank.main(["jank.py", "--parse", str(bad), "--max-jank-pct", "3.0", "--max-p95-ms", "8.5"])
            self.assertEqual(1, rc)
            self.assertIn("JANK: FAIL", buf.getvalue())

            # Empty dump (0 frames rendered) must FAIL, never silently PASS
            empty = root / "empty.txt"
            empty.write_text("Total frames rendered: 0\nJanky frames: 0 (0.00%)\n", encoding="utf-8")
            buf = io.StringIO()
            with redirect_stdout(buf):
                rc = jank.main(["jank.py", "--parse", str(empty)])
            self.assertEqual(1, rc)
            self.assertIn("JANK: FAIL", buf.getvalue())

            # Missing file returns exit code 1
            buf = io.StringIO()
            with redirect_stdout(buf):
                rc = jank.main(["jank.py", "--parse", str(root / "missing.txt")])
            self.assertEqual(1, rc)
            self.assertIn("JANK: FAIL", buf.getvalue())

    def test_cli_adb_reset_and_measure_modes_without_live_device(self):
        calls = []

        def fake_adb(serial, *args, timeout=60):
            calls.append((serial, args))
            if args[-1] == "reset":
                return "Resetting stats"
            return sample_dump(120, 1, [4.5, 5.0, 5.2, 5.8, 6.1])

        # --reset alone resets counters and exits 0
        buf = io.StringIO()
        with mock.patch.object(jank, "run_adb", side_effect=fake_adb), redirect_stdout(buf):
            rc = jank.main(["jank.py", "--serial", "emulator-5578", "--package", "tv.twitch.android.app", "--reset"])
        self.assertEqual(0, rc)
        self.assertIn("JANK: PASS reset", buf.getvalue())
        self.assertEqual([("emulator-5578", ("shell", "dumpsys", "gfxinfo", "tv.twitch.android.app", "reset"))], calls)

        # --reset + --measure-seconds + thresholds resets, sleeps, reads framestats, and evaluates
        calls.clear()
        buf = io.StringIO()
        with mock.patch.object(jank, "run_adb", side_effect=fake_adb), \
                mock.patch.object(jank.time, "sleep") as slept, \
                redirect_stdout(buf):
            rc = jank.main([
                "jank.py", "--serial", "emulator-5578", "--package", "tv.twitch.android.app",
                "--reset", "--measure-seconds", "3", "--max-jank-pct", "2.0", "--max-p95-ms", "8.33",
            ])
        self.assertEqual(0, rc)
        slept.assert_called_once_with(3.0)
        self.assertEqual(2, len(calls))
        self.assertIn("JANK: PASS", buf.getvalue())

        # Missing serial and ADB error both exit 1 cleanly
        buf = io.StringIO()
        with mock.patch.dict(jank.os.environ, {}, clear=False), redirect_stdout(buf):
            jank.os.environ.pop("VIOLATV_SERIAL", None)
            rc = jank.main(["jank.py", "--package", "tv.twitch.android.app"])
        self.assertEqual(1, rc)
        self.assertIn("JANK: FAIL", buf.getvalue())

        buf = io.StringIO()
        with mock.patch.object(jank, "run_adb", side_effect=RuntimeError("device offline")), redirect_stdout(buf):
            rc = jank.main(["jank.py", "--serial", "emulator-5999", "--measure-seconds", "1"])
        self.assertEqual(1, rc)
        self.assertIn("JANK: FAIL", buf.getvalue())

    def test_adb_binary_and_run_adb_handle_env_and_exit_codes(self):
        with tempfile.TemporaryDirectory() as d:
            root = pathlib.Path(d)
            sdk_home = root / "sdk_home"
            local_app = root / "local_app"
            exe = "adb.exe" if jank.os.name == "nt" else "adb"
            (sdk_home / "platform-tools").mkdir(parents=True)
            (local_app / "Android" / "Sdk" / "platform-tools").mkdir(parents=True)
            home_adb = sdk_home / "platform-tools" / exe
            local_adb = local_app / "Android" / "Sdk" / "platform-tools" / exe
            home_adb.write_text("", encoding="utf-8")
            local_adb.write_text("", encoding="utf-8")

            # ANDROID_HOME wins over LOCALAPPDATA when set
            with mock.patch.dict(jank.os.environ, {"ANDROID_HOME": str(sdk_home), "LOCALAPPDATA": str(local_app)}, clear=False):
                self.assertEqual(str(home_adb), jank.adb_binary())
            # Falls back to LOCALAPPDATA when ANDROID_HOME is absent
            with mock.patch.dict(jank.os.environ, {"LOCALAPPDATA": str(local_app)}, clear=False):
                jank.os.environ.pop("ANDROID_HOME", None)
                self.assertEqual(str(local_adb), jank.adb_binary())
            # Falls back to bare "adb" when neither exists
            with mock.patch.dict(jank.os.environ, {"ANDROID_HOME": str(root / "none")}, clear=False):
                self.assertEqual("adb", jank.adb_binary())

        ok_proc = mock.Mock(returncode=0, stdout="Total frames rendered: 10\n", stderr="")
        with mock.patch.object(jank.subprocess, "run", return_value=ok_proc) as ran:
            out = jank.run_adb("emulator-5578", "shell", "dumpsys", "gfxinfo")
            self.assertEqual("Total frames rendered: 10\n", out)
            ran.assert_called_once()

        bad_proc = mock.Mock(returncode=1, stdout="", stderr="device not found")
        with mock.patch.object(jank.subprocess, "run", return_value=bad_proc):
            with self.assertRaises(RuntimeError) as err:
                jank.run_adb("emulator-5578", "shell", "dumpsys")
            self.assertIn("device not found", str(err.exception))


if __name__ == "__main__":
    unittest.main()
