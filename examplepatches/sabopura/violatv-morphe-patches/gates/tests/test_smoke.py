import json
import pathlib
import sys
import tempfile
import unittest
import zipfile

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



if __name__ == "__main__":
    unittest.main()
