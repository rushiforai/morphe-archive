import pathlib
import sys
import tempfile
import unittest
from unittest import mock

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import crashloop  # noqa: E402

PACKAGE = crashloop.PACKAGE
START_SCREEN = f"  mCurrentFocus=Window{{d09 u0 {PACKAGE}/{PACKAGE}.core.LandingActivity}}"
MAIN_SCREEN = f"  mCurrentFocus=Window{{d09 u0 {PACKAGE}/tv.twitch.android.feature.viewer.landing.ViewerLandingActivity}}"
CRASH = "E AndroidRuntime: FATAL EXCEPTION: main\n"


class Starts(unittest.TestCase):
    """R5 on an emulator whose starts are given: each is (the log of that start, the screen in front after it)."""

    def r5(self, starts):
        seen = {"start": 0}

        def adb(serial, *args):
            args = tuple(map(str, args))
            if args == ("get-state",):
                return "device"
            if args[:1] == ("install",):
                return "Success"
            if args[:3] == ("shell", "am", "start"):
                seen["start"] += 1
            chunk, focus = starts[min(seen["start"], len(starts)) - 1] if seen["start"] else ("", "")
            if args[:2] == ("logcat", "-d"):
                return chunk
            if args == ("shell", "dumpsys", "window"):
                return focus
            if args[:2] == ("shell", "pidof"):
                return "1234"  # after a crash Android starts the process again
            return ""

        with tempfile.TemporaryDirectory() as out, mock.patch.object(crashloop, "adb", side_effect=adb), \
                mock.patch.object(crashloop, "crash_mpp", return_value="crash.mpp"), \
                mock.patch.object(crashloop.patch, "main", return_value=0), \
                mock.patch.object(crashloop.smoke, "ledger", return_value={"applied": {"core.self_repair": [], "a.one": [], "b.two": []}}), \
                mock.patch.object(crashloop.time, "sleep"):
            return crashloop.main(["crashloop.py", "emulator-5578", "twitch.apkm", out])

    def test_a_start_that_crashed_is_closed_though_android_started_the_process_again(self):
        # The search names B1, but the app still crashes at every start: a running process proved nothing (2026-11-25).
        named = f"I ViolaTV: {crashloop.CULPRIT}\n"
        starts = [(CRASH, START_SCREEN), (CRASH, START_SCREEN), (named + CRASH, START_SCREEN)]
        self.assertEqual(1, self.r5(starts))

    def test_a_start_past_the_start_screen_after_b1_is_named_passes(self):
        named = f"I ViolaTV: {crashloop.CULPRIT}\n"
        starts = [(CRASH, START_SCREEN), (CRASH, START_SCREEN), (CRASH, START_SCREEN), (named, MAIN_SCREEN)]
        self.assertEqual(0, self.r5(starts))


if __name__ == "__main__":
    unittest.main()
