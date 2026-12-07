import json
import pathlib
import sys
import tempfile
import unittest
import zipfile
from unittest import mock

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import smoke  # noqa: E402


def apk_with(ledger_text, directory):
    """An APK whose second dex holds [ledger_text] as a dex string (its bytes end with a zero)."""
    apk = pathlib.Path(directory) / "app.apk"
    with zipfile.ZipFile(apk, "w") as z:
        z.writestr("classes.dex", b"dex\n035\x00 other strings")
        z.writestr("classes2.dex", b"dex\n035\x00\x05abc\x00" + ledger_text.encode("utf-8") + b"\x00more")
        z.writestr("res/x.xml", b"<x/>")
    return apk


class Ledger(unittest.TestCase):
    def test_a_long_ledger_is_read_whole(self):
        # Longer than logcat's line limit, which cut the logged copy (2026-11-25).
        applied = {f"feature.{i}": ["Manifest x@y: " + "a" * 60 + " -> " + "b" * 60] for i in range(40)}
        text = json.dumps({"twitch": "32.2.0", "applied": applied, "skipped": {}}, separators=(",", ":"))
        self.assertGreater(len(text), 4096)
        with tempfile.TemporaryDirectory() as d:
            ledger = smoke.ledger(apk_with(text, d))
        self.assertEqual({}, ledger["skipped"])
        self.assertEqual(40, len(ledger["applied"]))

    def test_a_skipped_feature_is_reported(self):
        text = '{"twitch":"32.2.0","applied":{},"skipped":{"fix.x":"matched 0 methods"}}'
        with tempfile.TemporaryDirectory() as d:
            self.assertEqual({"fix.x": "matched 0 methods"}, smoke.ledger(apk_with(text, d))["skipped"])

    def test_an_app_without_the_ledger_gives_nothing(self):
        with tempfile.TemporaryDirectory() as d:
            apk = pathlib.Path(d) / "plain.apk"
            with zipfile.ZipFile(apk, "w") as z:
                z.writestr("classes.dex", b"dex\n035\x00")
            self.assertEqual({}, smoke.ledger(apk))


class LeftOut(unittest.TestCase):
    def test_a_ledger_with_nothing_left_out_passes(self):
        self.assertEqual([], smoke.left_out({"twitch": "32.2.0", "applied": {"a": []}, "skipped": {}}))

    def test_a_feature_left_out_for_a_hook_another_holds_fails(self):
        # Two features' hooks on one method leave the later one out instead of stopping the patches, so on
        # the supported version the gate is what still catches it.
        ledger = {"twitch": "32.2.0", "applied": {"ads.a": ["SkipIf LApp;->run()V"]},
                  "skipped": {"chat.b": "chat.b hooks LApp;->run()V, which ads.a already hooks; share one hook"}}
        problems = smoke.left_out(ledger)
        self.assertEqual(1, len(problems))
        self.assertIn("ads.a already hooks", problems[0])

    def test_a_missing_ledger_fails(self):
        self.assertEqual(["the patched app holds no ledger (Applied.json)"], smoke.left_out({}))


class PastStartScreen(unittest.TestCase):
    PACKAGE = "tv.twitch.android.app"

    def test_the_main_screen_is_past_the_start_screen(self):
        # ViewerLandingActivity also ends in "LandingActivity"; signed out, G1 opens it (2026-11-26).
        main = "  mCurrentFocus=Window{d09 u0 tv.twitch.android.app/tv.twitch.android.feature.viewer.landing.ViewerLandingActivity}"
        self.assertTrue(smoke.past_start_screen(main, self.PACKAGE))
        self.assertTrue(smoke.past_start_screen("mCurrentFocus=Window{1 u0 tv.twitch.android.app/tv.twitch.android.login.LoginActivity}", self.PACKAGE))

    def test_the_start_screen_and_other_apps_are_not(self):
        start = "mCurrentFocus=Window{1 u0 tv.twitch.android.app/tv.twitch.android.app.core.LandingActivity}"
        self.assertFalse(smoke.past_start_screen(start, self.PACKAGE))
        self.assertFalse(smoke.past_start_screen("mCurrentFocus=Window{1 u0 com.android.launcher3/.Launcher}", self.PACKAGE))
        self.assertFalse(smoke.past_start_screen("", self.PACKAGE))


class Launch(unittest.TestCase):
    """The launch check on a phone that keeps its install (--keep-data), with a device that answers adb."""

    PACKAGE = "tv.twitch.android.app"
    MAIN = "  mCurrentFocus=Window{d09 u0 tv.twitch.android.app/tv.twitch.android.feature.viewer.landing.ViewerLandingActivity}"
    SETTINGS = "  mCurrentFocus=Window{d09 u0 tv.twitch.android.app/io.github.sabopura.violatv.ui.SettingsActivity}"

    def launch(self, ledger_text, logged):
        calls = []
        # The kept install keeps its task: started without clearing it, the screen left open there comes back.
        state = {"top": self.SETTINGS}

        def adb(serial, *args, timeout=300):
            args = tuple(map(str, args))
            calls.append(args)
            if args[:1] == ("install",):
                return "Success"
            if args[:4] == ("shell", "cmd", "package", "resolve-activity"):
                return f"priority=0 preferredOrder=0\n{self.PACKAGE}/.core.LandingActivity"
            if args[:3] == ("shell", "am", "start"):
                state["top"] = self.MAIN if "--activity-clear-task" in args else state["top"]
            if args == ("logcat", "-d"):
                return f"11-25 07:00:00.000  1 1 I ViolaTV : started in {self.PACKAGE}; patches: {logged}\n"
            if args[:2] == ("shell", "pidof"):
                return "1234"
            if args == ("shell", "dumpsys", "window"):
                return state["top"]
            return ""

        with tempfile.TemporaryDirectory() as d, mock.patch.object(smoke, "adb", side_effect=adb), \
                mock.patch.object(smoke, "package_of", return_value=self.PACKAGE), mock.patch.object(smoke.time, "sleep"):
            apk = apk_with(ledger_text, d)
            code = smoke.main(["smoke.py", "emulator-5578", str(apk), str(pathlib.Path(d) / "out"), "--keep-data",
                               "--expect", "ViewerLandingActivity"])
        return code, calls

    def test_a_ledger_longer_than_a_log_line_is_read_from_the_app(self):
        # logcat cuts a line at about 4 KB, and the phone's longer ledger failed the check (2026-11-25).
        applied = {f"feature.{i}": ["Manifest x@y: " + "a" * 60 + " -> " + "b" * 60] for i in range(40)}
        text = json.dumps({"twitch": "32.2.0", "applied": applied, "skipped": {}}, separators=(",", ":"))
        code, _ = self.launch(text, text[:4000])
        self.assertEqual(0, code)

    def test_the_app_starts_with_its_task_cleared(self):
        # A screen left open in the kept task stood in for the signed-in home (ViolaTV's settings, 2026-11-25).
        text = '{"twitch":"32.2.0","applied":{},"skipped":{}}'
        code, calls = self.launch(text, text)
        self.assertEqual(0, code)
        self.assertTrue(any(call[:3] == ("shell", "am", "start") and "--activity-clear-task" in call for call in calls))


if __name__ == "__main__":
    unittest.main()
