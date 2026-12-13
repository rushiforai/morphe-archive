"""Guards proving every gate fails (exit 1 or 2) on empty inputs, blind runs, or planted faults and never silently passes."""
import pathlib
import sys
import tempfile
import unittest
import zipfile
from unittest import mock

GATES = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(GATES))
import art_verify  # noqa: E402
import coverage  # noqa: E402
import crashloop  # noqa: E402
import manifest  # noqa: E402
import namespace  # noqa: E402
import offtour  # noqa: E402
import patchsets  # noqa: E402
import predraw  # noqa: E402
import retry  # noqa: E402
import run as gates_run  # noqa: E402
import shapes  # noqa: E402
import sites  # noqa: E402
import smoke  # noqa: E402
import startup_time  # noqa: E402
import tour  # noqa: E402
import unused  # noqa: E402


class EmptyInputGuards(unittest.TestCase):
    def test_art_verify_rejects_empty_oatdump_status(self):
        with self.assertRaises(SystemExit) as stopped:
            art_verify.compare("I dex2oat64: dex2oat took 1ms\n", "I dex2oat64: dex2oat took 1ms\n", "", "")
        self.assertEqual(art_verify.SETUP, stopped.exception.code)

    def test_coverage_rejects_empty_xml_report(self):
        with tempfile.TemporaryDirectory() as d:
            xml = pathlib.Path(d) / "coverage.xml"
            xml.write_text('<?xml version="1.0" encoding="UTF-8"?><report name="empty"/>', encoding="utf-8")
            self.assertEqual(0, coverage.total_lines(xml))

    def test_predraw_and_retry_exit_2_on_empty_dir(self):
        with tempfile.TemporaryDirectory() as d:
            self.assertEqual(2, predraw.main(["predraw.py", d]))
            self.assertEqual(2, retry.main(["retry.py", d]))

    def test_namespace_exits_2_on_dex_with_zero_classes(self):
        # A valid dex header with class_defs_size=0 must not silently PASS.
        with tempfile.TemporaryDirectory() as d:
            dex = pathlib.Path(d) / "empty.dex"
            buf = bytearray(0x70)
            buf[:4] = b"dex\n"
            dex.write_bytes(bytes(buf))
            self.assertEqual(2, namespace.main([str(dex)]))

    def test_manifest_exits_2_on_empty_parsed_manifest(self):
        with tempfile.TemporaryDirectory() as d, \
                mock.patch.object(manifest, "manifest_tree", return_value=""), \
                mock.patch.object(manifest, "resource_names", return_value={}), \
                mock.patch.object(manifest, "ledger", return_value={"applied": {}}):
            self.assertEqual(2, manifest.main(["manifest.py", "a.apk", "b.apk", d]))

    def test_unused_exits_2_on_empty_entries_or_classes(self):
        with tempfile.TemporaryDirectory() as d:
            entries = pathlib.Path(d) / "entries.txt"
            entries.write_text("", encoding="utf-8")
            classes = pathlib.Path(d) / "classes"
            classes.mkdir()
            self.assertEqual(2, unused.main(["unused.py", str(entries), str(classes), str(pathlib.Path(d) / "out")]))

    def test_crashloop_exits_2_when_device_offline_or_no_ledger(self):
        with tempfile.TemporaryDirectory() as d, \
                mock.patch.object(crashloop, "online", return_value=False):
            self.assertEqual(2, crashloop.main(["crashloop.py", "emulator-5999", "twitch.apkm", d]))

    def test_startup_time_exits_2_when_no_measurements(self):
        with tempfile.TemporaryDirectory() as d, \
                mock.patch.object(startup_time, "online", return_value=True), \
                mock.patch.object(startup_time, "adb", return_value=""), \
                mock.patch.object(startup_time, "measure", return_value=[]):
            self.assertEqual(2, startup_time.main(["startup_time.py", "emulator-5578", "o.apk", "p.apk", d, "--max", "1"]))

    def test_smoke_fails_when_a_violatv_feature_failed_in_logcat(self):
        with tempfile.TemporaryDirectory() as d:
            apk = pathlib.Path(d) / "app.apk"
            with zipfile.ZipFile(apk, "w") as z:
                z.writestr("classes.dex", b'dex\n035\x00{"twitch":"32.3.0","applied":{"a.b":[]},"skipped":{}}\x00')
            log = (
                "12-11 00:00:00.000 1 1 I ViolaTV : started in tv.twitch.android.app; patches: {}\n"
                "12-11 00:00:01.000 1 1 E ViolaTV : chat.filter failed and is off until the app restarts\n"
            )

            def fake_adb(serial, *args, timeout=300):
                args = tuple(map(str, args))
                if args[:1] == ("install",):
                    return "Success"
                if args[:4] == ("shell", "cmd", "package", "resolve-activity"):
                    return "tv.twitch.android.app/.core.LandingActivity"
                if args == ("logcat", "-d"):
                    return log
                if args[:2] == ("shell", "pidof"):
                    return "1234"
                if args == ("shell", "dumpsys", "window"):
                    return "mCurrentFocus=Window{1 u0 tv.twitch.android.app/tv.twitch.android.feature.viewer.landing.ViewerLandingActivity}"
                return ""

            with mock.patch.object(smoke, "adb", side_effect=fake_adb), \
                    mock.patch.object(smoke, "package_of", return_value="tv.twitch.android.app"), \
                    mock.patch.object(smoke.time, "sleep"):
                code = smoke.main(["smoke.py", "emulator-5578", str(apk), str(pathlib.Path(d) / "out")])
            self.assertEqual(1, code)

    def test_patchsets_flags_missing_ledger_when_core_was_chosen(self):
        self.assertTrue(patchsets.missing_core_ledger(["ViolaTV"], {}))
        self.assertFalse(patchsets.missing_core_ledger(["Block ads"], {}))
        self.assertFalse(patchsets.missing_core_ledger(["ViolaTV"], {"applied": {"core.settings": []}, "skipped": {}}))

    def test_sites_check_detects_missing_timeout_and_static_view_leak(self):
        with tempfile.TemporaryDirectory() as d:
            root = pathlib.Path(d)
            (root / "Bad.java").write_text(
                "class Bad {\n"
                "    private static View leaked;\n"
                "    void fetch(String u) throws Exception {\n"
                "        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();\n"
                "        c.getInputStream();\n"
                "    }\n"
                "}\n",
                encoding="utf-8",
            )
            problems = sites.check_problems(root)
            self.assertEqual(2, len(problems), problems)

    def test_shapes_check_detects_name_missing_in_declared_version(self):
        every = {
            "32.3.0": {"resources": {"id/foo_bar"}, "dex": set(), "bundle": set(), "index": {"foo_bar": {"id"}}},
            "32.2.0": {"resources": set(), "dex": set(), "bundle": set(), "index": {}},
        }
        found = {"foo_bar": ["A.java:1"]}
        missing = shapes.declared_missing(found, every, ["32.3.0", "32.2.0"])
        self.assertEqual(1, len(missing))
        self.assertIn("foo_bar", missing[0])

    def test_art_verify_original_cache_reuses_original_without_re_verifying(self):
        with tempfile.TemporaryDirectory() as d:
            root = pathlib.Path(d)
            orig = root / "orig.dex"
            patched = root / "patched.dex"
            orig.write_bytes(b"dex-orig")
            patched.write_bytes(b"dex-patched")
            cache = root / "cache"
            calls = []

            def fake_verify(serial, path, label, out_dir):
                calls.append(label)
                return ("I dex2oat64: dex2oat took 1ms\n", "1: LA; (offset=0x0) (type_idx=0) (Verified)\n")

            with mock.patch.object(art_verify, "verify_on_device", side_effect=fake_verify), \
                    mock.patch.object(art_verify, "adb", return_value="x86_64"):
                c1 = art_verify.main(["art_verify.py", "emulator-5578", str(orig), str(patched), str(root / "o1"),
                                      "--original-cache", str(cache)])
                c2 = art_verify.main(["art_verify.py", "emulator-5580", str(orig), str(patched), str(root / "o2"),
                                      "--original-cache", str(cache)])
            self.assertEqual(0, c1)
            self.assertEqual(0, c2)
            # First run verifies both original and patched; second run hits cache for original.
            self.assertEqual(["original", "patched", "patched"], calls)

    def test_offtour_read_screen_uses_view_server_when_requested(self):
        fake_nodes = [{"class": "android.widget.TextView", "id": "chat_recycler_view", "text": "", "desc": "", "bounds": (0, 0, 100, 100)}]
        d = mock.Mock()
        with mock.patch.object(offtour, "_view_server_nodes", return_value=fake_nodes):
            nodes, read = offtour.read_screen(d, ("chat_recycler_view",), wait=0, use_views=True)
        self.assertTrue(read)
        self.assertEqual(fake_nodes, nodes)
        d.nodes.assert_not_called()

    def test_run_parallel_steps_refreshes_emulators_once_before_fanout(self):
        with mock.patch.object(gates_run, "fresh_emulator") as refresh, \
                mock.patch.object(gates_run.subprocess, "run", return_value=mock.Mock(returncode=0)):
            results = gates_run.parallel_steps([
                ("A", ["echo", "a"], None, False),
                ("B", ["echo", "b"], None, False),
                ("C", ["echo", "c"], None, False),
            ])
        self.assertEqual(3, len(results))
        self.assertTrue(all(r["passed"] for r in results))
        self.assertEqual(1, refresh.call_count)

    def test_tour_main_fails_when_view_server_missing_on_emulator_or_step_skipped(self):
        with tempfile.TemporaryDirectory() as d:
            root = pathlib.Path(d)
            known = root / "known.txt"
            known.write_text("", encoding="utf-8")
            fake_t = mock.Mock(
                results=[{"screen": "home", "shot": "home.png", "problems": []}],
                ran=["home"],
                skipped=[{"step": "A live stream", "language": "en", "why": "not found"}],
                problems=[],
                views_available=False,
                on=set(),
                checked=set(),
            )
            with mock.patch.object(tour, "_run_on_serial", return_value=(fake_t, True)), \
                    mock.patch.object(tour, "contact_sheet"):
                code = tour.main(["tour.py", "emulator-5578", "app.apk", str(root / "out"), "--known", str(known)])
            self.assertEqual(1, code)
            report = (root / "out" / "tour.json").read_text(encoding="utf-8")
            self.assertIn("view_server", report)
            self.assertIn("A live stream", report)


if __name__ == "__main__":
    unittest.main()
