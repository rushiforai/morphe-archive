import pathlib
import sys
import unittest
from unittest import mock

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import run  # noqa: E402


class Step(unittest.TestCase):
    def step(self, code, expect_failure):
        with mock.patch.object(run.subprocess, "run", return_value=mock.Mock(returncode=code)):
            return run.step("G2 broken code", ["python", "-I", "gates/art_verify.py"], expect_failure=expect_failure)["passed"]

    def test_a_gate_that_must_reject_passes_only_on_its_rejection(self):
        self.assertTrue(self.step(1, expect_failure=True))
        # 2 is "nothing was verified" (no device, a missing input) and a crash is not a rejection either: the broken
        # code's test once passed when the dex it verified did not exist (2026-11-28).
        self.assertFalse(self.step(2, expect_failure=True))
        self.assertFalse(self.step(0, expect_failure=True))

    def test_a_swollen_emulator_is_restarted_before_a_gate_only_while_this_run_holds_it(self):
        # 2026-12-02: a release run's emulator swelled to 128 GB in eight hours; it was looked at only once, at the start.
        mine, theirs = {"pid": run.os.getpid()}, {"pid": run.os.getpid() + 1}
        for holder, restarts in ((mine, 1), (theirs, 0), (None, 0)):
            with mock.patch.dict(run.os.environ, {"VIOLATV_SERIAL": "emulator-5578", "VIOLATV_SERIALS": ""}), \
                    mock.patch.object(run.slot, "holder", return_value=holder), \
                    mock.patch.object(run.emulator, "refresh") as refresh:
                self.step(0, expect_failure=False)
            self.assertEqual(restarts, refresh.call_count, holder)

    def test_a_gate_passes_on_zero(self):
        self.assertTrue(self.step(0, expect_failure=False))
        self.assertFalse(self.step(1, expect_failure=False))


class Release(unittest.TestCase):
    def test_every_version_and_the_update_run_only_before_a_release(self):
        with mock.patch.dict(run.os.environ, {}, clear=False):
            run.os.environ.pop("VIOLATV_RELEASE", None)
            gates = run.release_gates("emulator-5578")
        self.assertEqual([None], [g["passed"] for g in gates])

    def test_before_a_release_both_run(self):
        with mock.patch.dict(run.os.environ, {"VIOLATV_RELEASE": "1"}), \
                mock.patch.object(run, "build_env", return_value={}), \
                mock.patch.object(run.subprocess, "run", return_value=mock.Mock(returncode=0)) as ran:
            gates = run.release_gates("emulator-5578")
        self.assertEqual([True, True], [g["passed"] for g in gates])
        self.assertTrue(ran.call_args_list[0].args[0][2].endswith("every_version.py"))
        self.assertTrue(ran.call_args_list[1].args[0][2].endswith("upgrade.py"))


class AppGates(unittest.TestCase):
    """Which gates run on the app, with what: every step is recorded instead of run."""

    def gates(self, release=False, mode=None, pages=None, serials="emulator-5578"):
        import os
        import tempfile
        import zipfile
        steps = []

        def record(name, command, env=None, expect_failure=False):
            steps.append((name, command, expect_failure))
            return {"gate": name, "passed": True}

        with tempfile.TemporaryDirectory() as folder:
            apkm = pathlib.Path(folder) / "twitch.apkm"
            with zipfile.ZipFile(apkm, "w") as z:
                z.writestr("base.apk", b"base")
            environment = {"VIOLATV_SERIAL": serials, "VIOLATV_SERIALS": ""}
            if release:
                environment["VIOLATV_RELEASE"] = "1"
            with mock.patch.dict(os.environ, environment), mock.patch.object(run, "step", side_effect=record), \
                    mock.patch.object(run, "TWITCH_APKM", str(apkm)), mock.patch.object(run, "phone_gates", return_value=[]):
                os.environ.pop("VIOLATV_QUICK", None)
                os.environ.pop("VIOLATV_MODE", None)
                os.environ.pop("VIOLATV_PAGES", None)
                if not release:
                    os.environ.pop("VIOLATV_RELEASE", None)
                (pathlib.Path(folder) / "out").mkdir()
                run.app_gates(pathlib.Path(folder) / "out", {"BUILD_TEMP": folder}, "gradlew", mode=mode, pages=pages)
        return {name: (command, expect) for name, command, expect in steps}

    def test_every_day_g8_starts_each_setting_and_g6_compares_the_screens_the_original_opens(self):
        steps = self.gates(release=False)
        self.assertTrue(any(n.startswith("OFFGUARD") for n in steps))
        g8 = next(c for n, (c, _) in steps.items() if n.startswith("G8"))
        self.assertNotIn("--tour", g8)
        tour = next(c for n, (c, _) in steps.items() if "past the start screen" in n)
        self.assertEqual(["--part", "open"], tour[-2:])
        self.assertFalse(any(n.startswith(("P1", "G10")) or "one more host" in n for n in steps))

    def test_before_a_release_the_extended_gates_run(self):
        steps = self.gates(release=True)
        self.assertTrue(any(n.startswith("OFFGUARD") for n in steps))
        g8 = next(c for n, (c, _) in steps.items() if n.startswith("G8"))
        self.assertIn("--tour", g8)
        tour = next(c for n, (c, _) in steps.items() if "past the start screen" in n)
        self.assertEqual(["--part", "both"], tour[-2:])
        canary = next((c, e) for n, (c, e) in steps.items() if "one more host" in n)
        self.assertTrue(canary[1], "G6's own check must be a rejection")
        self.assertTrue(any("patchsets.py" in str(part) for n, (c, _) in steps.items() if n.startswith("P1") for part in c))
        self.assertTrue(any(n.startswith("G10") for n in steps))

    def test_bump_mode_runs_mechanical_gates_offguard_s2_and_short_tour_only(self):
        steps = self.gates(mode="bump")
        self.assertTrue(any(n.startswith("OFFGUARD") for n in steps))
        self.assertTrue(any(n.startswith("S2") for n in steps))
        g13 = next(c for n, (c, _) in steps.items() if n.startswith("G13"))
        self.assertIn("--short", g13)
        self.assertNotIn("--long", g13)
        self.assertFalse(any(n.startswith(("G3", "R5", "G8", "G6", "P1", "G10", "G12")) for n in steps))

    def test_feature_mode_runs_short_tour_g8_without_tour_and_scoped_g6(self):
        steps = self.gates(mode="feature", pages="danmaku", serials="emulator-5578,emulator-5580")
        self.assertTrue(any(n.startswith("OFFGUARD") for n in steps))
        g13 = next(c for n, (c, _) in steps.items() if n.startswith("G13"))
        self.assertIn("--short", g13)
        g8 = next(c for n, (c, _) in steps.items() if n.startswith("G8"))
        self.assertNotIn("--tour", g8)
        offtour = next(c for n, (c, _) in steps.items() if "past the start screen" in n)
        self.assertEqual(["--part", "watch", "--pages", "danmaku"], offtour[-4:])
        self.assertFalse(any(n.startswith(("G3", "R5", "P1", "G10", "G12")) for n in steps))

    def test_feature_mode_without_pages_runs_offtour_open(self):
        steps = self.gates(mode="feature")
        offtour = next(c for n, (c, _) in steps.items() if "past the start screen" in n)
        self.assertEqual(["--part", "open"], offtour[-2:])

    def test_run_mode_precedence(self):
        with mock.patch.dict(run.os.environ, {"VIOLATV_RELEASE": "1", "VIOLATV_MODE": ""}, clear=False):
            self.assertEqual("release", run.run_mode())
            self.assertEqual("bump", run.run_mode("bump"))
        with mock.patch.dict(run.os.environ, {"VIOLATV_MODE": "feature"}, clear=False):
            self.assertEqual("feature", run.run_mode())


if __name__ == "__main__":
    unittest.main()
