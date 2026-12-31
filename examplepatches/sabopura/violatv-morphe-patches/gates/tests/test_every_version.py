import json
import pathlib
import sys
import tempfile
import unittest
from unittest import mock

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import every_version  # noqa: E402

PACKAGE = "tv.twitch.android.app.violatv"
STARTED = f'12-01 05:00:00.000  1  1 I ViolaTV : started in {PACKAGE}; patches: {{"twitch":"31.0.0","applied":{{}}}}'


class Ledger(unittest.TestCase):
    def test_a_version_that_names_every_feature_passes(self):
        ledger = {"twitch": "31.0.0", "applied": {"a": []}, "skipped": {"b": "missed"}}
        self.assertEqual([], every_version.ledger_problems("31.0.0", ledger, {"a", "b"}))

    def test_a_feature_in_neither_list_was_dropped_by_morphe(self):
        ledger = {"twitch": "31.0.0", "applied": {"a": []}, "skipped": {}}
        self.assertIn("['b']", every_version.ledger_problems("31.0.0", ledger, {"a", "b"})[0])

    def test_another_versions_ledger_fails(self):
        self.assertTrue(every_version.ledger_problems("31.0.0", {"twitch": "32.2.0"}, set()))


class Log(unittest.TestCase):
    def test_a_clean_start_passes(self):
        self.assertEqual([], every_version.log_problems(STARTED, PACKAGE, "31.0.0"))

    def test_a_feature_self_repair_turned_off_fails(self):
        log = STARTED + "\n12-01 05:00:01.000  1  1 E ViolaTV : chat.look failed and is off until the app restarts"
        self.assertEqual(["features hit an error and self-repair turned them off: ['chat.look']"],
                         every_version.log_problems(log, PACKAGE, "31.0.0"))

    def test_a_crash_or_a_missing_start_fails(self):
        self.assertTrue(every_version.log_problems(STARTED + "\nE AndroidRuntime: FATAL EXCEPTION: main", PACKAGE, "31.0.0"))
        self.assertTrue(every_version.log_problems("", PACKAGE, "31.0.0"))

    def test_the_start_must_log_this_versions_ledger(self):
        self.assertTrue(every_version.log_problems(STARTED, PACKAGE, "30.3.0"))

    def test_a_crash_and_a_start_again_or_an_anr_fails(self):
        self.assertEqual(["ViolaTV's start hook ran 2 times"], every_version.log_problems(STARTED + "\n" + STARTED, PACKAGE, "31.0.0"))
        self.assertTrue(every_version.log_problems(STARTED + f"\nE ActivityManager: ANR in {PACKAGE}", PACKAGE, "31.0.0"))


# What `dumpsys media_session` printed for the app with a live stream on screen (2026-12-01, emulator, Android 17).
SESSIONS = """  Sessions Stack - have 2 sessions:
    androidx.media3.session.id.Twitch {p}/androidx.media3.session.id.Twitch/20 (userId=0)
      ownerPid=7398, ownerUid=10362, userId=0
      package={p}
      active=true
      state=PlaybackState {{state=PLAYING(3), position={at}, buffered position={at}, speed=1.0, updated=4945567, actions=643}}
    Twitch {p}/Twitch/21 (userId=0)
      package={p}
      active=false
      state=null
    other.app/x (userId=0)
      package=other.app
      state=PlaybackState {{state=PLAYING(3), position=99999, buffered position=0, speed=1.0, updated=1, actions=0}}
"""


class Stream(unittest.TestCase):
    FOCUS = f"  mCurrentFocus=Window{{e44f3ca u0 {PACKAGE}/tv.twitch.android.feature.viewer.landing.ViewerLandingActivity}}"
    TOP = f"FrameLayout{{c0a1 V.E...... ........ 0,0-1080,608 #7f0b0ba1 {PACKAGE}:id/video_presenter_container}}"

    def test_the_apps_sessions_are_read_and_another_apps_left_out(self):
        self.assertEqual([("PLAYING", 18192)], every_version.sessions(SESSIONS.format(p=PACKAGE, at=18192), PACKAGE))

    def test_a_stream_that_plays_on_screen_passes(self):
        before = every_version.sessions(SESSIONS.format(p=PACKAGE, at=18192), PACKAGE)
        after = every_version.sessions(SESSIONS.format(p=PACKAGE, at=23192), PACKAGE)
        self.assertEqual([], every_version.stream_problems(self.FOCUS, self.TOP, before, after, PACKAGE))

    def test_a_stream_that_did_not_open_or_does_not_play_fails(self):
        # A login or landing screen in front, a player that stalled or paused, no session at all.
        playing = every_version.sessions(SESSIONS.format(p=PACKAGE, at=18192), PACKAGE)
        later = every_version.sessions(SESSIONS.format(p=PACKAGE, at=23192), PACKAGE)
        self.assertEqual(1, len(every_version.stream_problems(self.FOCUS, "LinearLayout{ app:id/login_button}", playing, later, PACKAGE)))
        self.assertEqual(1, len(every_version.stream_problems(self.FOCUS, self.TOP, playing, playing, PACKAGE)))
        paused = every_version.sessions(SESSIONS.format(p=PACKAGE, at=23192).replace("PLAYING(3)", "PAUSED(2)"), PACKAGE)
        self.assertEqual(1, len(every_version.stream_problems(self.FOCUS, self.TOP, playing, paused, PACKAGE)))
        self.assertEqual(1, len(every_version.stream_problems(self.FOCUS, self.TOP, [], [], PACKAGE)))
        self.assertEqual(1, len(every_version.stream_problems("  mCurrentFocus=Window{1 u0 com.android.launcher3/Launcher}",
                                                              self.TOP, playing, later, PACKAGE)))


class SignIn(unittest.TestCase):
    """30.3.0 and 30.4.0, not signed in, open Twitch's sign-in screen at the start and for a link (2026-12-01)."""
    LOGIN = f"  mCurrentFocus=Window{{1 u0 {PACKAGE}/tv.twitch.android.login.LoginActivity}}"

    def on_device(self, original):
        """on_device with the emulator faked: the patched app shows the sign-in screen, the original [original]."""
        with tempfile.TemporaryDirectory() as folder:
            build = pathlib.Path(folder)
            apkm = build / "twitch.apkm"
            import zipfile
            with zipfile.ZipFile(apkm, "w") as z:
                z.writestr("base.apk", b"")
            (build / "patched.apk").write_bytes(b"")
            replies = {"pidof": "123", "cmd": f"{PACKAGE}/tv.twitch.android.app.core.LandingActivity"}
            with mock.patch.object(every_version.subprocess, "run", return_value=mock.Mock(returncode=0)), \
                    mock.patch.object(every_version.smoke, "package_of", return_value=PACKAGE), \
                    mock.patch.object(every_version.smoke, "adb", side_effect=lambda serial, *args, **kw:
                                      "Success" if args[0] == "install" else replies.get(args[1] if len(args) > 1 else "", "")
                                      if args[0] == "shell" else STARTED if args[:2] == ("logcat", "-d") else ""), \
                    mock.patch.object(every_version, "open_stream", return_value=(self.LOGIN, "", [], [])), \
                    mock.patch.object(every_version, "original_focus", return_value=original), \
                    mock.patch.object(every_version.time, "sleep"):
                return every_version.on_device("emulator-5578", apkm, build, "31.0.0", "somechannel")

    def test_a_stalled_original_is_not_reported_as_playing(self):
        # The stock app can stay on LandingActivity or reach a player whose clock never starts.
        pkg = every_version.smoke.OFFICIAL
        focus = f"  mCurrentFocus=Window{{1 u0 {pkg}/.LandingActivity}}"
        playing = [("PLAYING", 1)]
        with tempfile.TemporaryDirectory() as folder, \
                mock.patch.object(every_version.smoke, "adb", return_value="launcher"), \
                mock.patch.object(every_version.smoke, "install_official", return_value=True), \
                mock.patch.object(every_version.time, "sleep"), \
                mock.patch.object(every_version, "open_stream") as opened:
            for top, states in [("", []), (every_version.PLAYER_VIEW, playing)]:
                opened.return_value = focus, top, states, states
                original = every_version.original_focus("emulator-5578", "test.apkm", pathlib.Path(folder), "live")
                problems, stream = self.on_device(original)
                self.assertEqual("", stream)
                self.assertIn("could not verify playback in the original Twitch of this version", problems)
            opened.return_value = focus, every_version.PLAYER_VIEW, playing, [("PLAYING", 2)]
            self.assertEqual(focus, every_version.original_focus("emulator-5578", "test.apkm", pathlib.Path(folder), "live"))
            login = self.LOGIN.replace(PACKAGE, pkg)
            opened.return_value = login, "", [], []
            self.assertEqual(login, every_version.original_focus("emulator-5578", "test.apkm", pathlib.Path(folder), "live"))

    def test_the_sign_in_screen_the_original_shows_too_leaves_the_stream_not_checked(self):
        problems, stream = self.on_device(self.LOGIN.replace(PACKAGE, "tv.twitch.android.app"))
        self.assertEqual([], problems)
        self.assertTrue(stream.startswith("not checked"))

    def test_the_sign_in_screen_where_the_original_opens_the_stream_fails(self):
        problems, stream = self.on_device("  mCurrentFocus=Window{1 u0 tv.twitch.android.app/ViewerLandingActivity}")
        self.assertIn("the original Twitch of this version opened the stream where the patched app showed the sign-in screen", problems)
        self.assertEqual("", stream)


class Install(unittest.TestCase):
    def test_an_install_that_fails_is_one_problem_and_no_stream(self):
        # It returned a bare list: unpacked as (problems, stream) it crashed the run, or split a problem into letters (Q6-W3).
        with tempfile.TemporaryDirectory() as folder:
            build = pathlib.Path(folder)
            apkm = build / "twitch.apkm"
            import zipfile
            with zipfile.ZipFile(apkm, "w") as z:
                z.writestr("base.apk", b"")
            for verified in (0, 1):
                with mock.patch.object(every_version.subprocess, "run", return_value=mock.Mock(returncode=verified)), \
                        mock.patch.object(every_version.smoke, "package_of", return_value=PACKAGE), \
                        mock.patch.object(every_version.smoke, "adb", return_value="Failure [INSTALL_FAILED]"):
                    problems, stream = every_version.on_device("emulator-5578", apkm, build, "31.0.0", "somechannel")
                self.assertEqual("the patched app did not install", problems[-1])
                self.assertEqual(1 + verified, len(problems))
                self.assertEqual("", stream)


class Verdict(unittest.TestCase):
    def result(self, version, declared, stream, problems=()):
        return {"version": version, "declared": declared, "device": "pass", "stream": stream, "problems": list(problems)}

    def test_a_declared_version_must_be_seen_playing(self):
        unchecked = "not checked: Twitch 32.2.0 sends a viewer not signed in to its sign-in screen, the original too"
        self.assertEqual(1, len(every_version.stream_problems_of(self.result("32.2.0", True, unchecked))))
        self.assertEqual([], every_version.stream_problems_of(self.result("32.2.0", True, "plays")))
        self.assertEqual([], every_version.stream_problems_of(self.result("30.3.0", False, unchecked)))
        self.assertEqual([], every_version.stream_problems_of({"version": "32.2.0", "declared": True, "problems": []}))

    def test_a_run_where_no_stream_was_seen_playing_fails(self):
        unchecked = "not checked: the sign-in screen"
        failed, missed, plays = every_version.verdict([self.result("30.3.0", False, unchecked), self.result("30.4.0", False, unchecked)])
        self.assertEqual(["no version was seen playing a stream"], failed)
        self.assertEqual(["30.3.0", "30.4.0"], missed)
        failed, missed, plays = every_version.verdict([self.result("30.3.0", False, unchecked), self.result("32.2.0", True, "plays")])
        self.assertEqual([], failed)
        self.assertEqual(["32.2.0"], plays)
        # Patching alone (--patch-only) runs no stream.
        self.assertEqual([], every_version.verdict([{"version": "32.2.0", "declared": True, "problems": []}])[0])
        self.assertEqual(["31.0.0"], every_version.verdict([{"version": "31.0.0", "declared": False, "problems": ["x"]}])[0])


class Run(unittest.TestCase):
    def test_a_run_that_would_check_nothing_fails(self):
        found = {(31, 0, 0): pathlib.Path("twitch-31.0.0.apkm")}
        self.assertEqual([], every_version.run_problems(found, set(), "emulator-5578", False, "apks"))
        self.assertEqual([], every_version.run_problems(found, {"31.0.0"}, None, True, "apks"))
        self.assertEqual(["no Twitch APKM (twitch-*.apkm) in apks"], every_version.run_problems({}, set(), "emulator-5578", False, "apks"))
        self.assertEqual(["no emulator: give --serial, or --patch-only to only patch"], every_version.run_problems(found, set(), None, False, "apks"))
        self.assertEqual(["not in apks: ['31.1.0']"], every_version.run_problems(found, {"31.0.0", "31.1.0"}, "emulator-5578", False, "apks"))

    def test_main_fails_without_running_anything_then(self):
        with tempfile.TemporaryDirectory() as folder:
            declared = pathlib.Path(folder) / "versions.json"
            declared.write_text("[]", encoding="utf-8")
            self.assertEqual(1, every_version.main(["every_version.py", str(declared), folder, str(pathlib.Path(folder) / "out"), "--serial", "x"]))

    def test_the_newest_version_failing_to_patch_fails_every_other(self):
        # Its ledger names the features every older one must name: without it none is checked (Q6-V1).
        with tempfile.TemporaryDirectory() as folder:
            root = pathlib.Path(folder)
            declared = root / "versions.json"
            declared.write_text("[]", encoding="utf-8")
            for version in ("31.0.0", "32.2.0"):
                (root / f"twitch-{version}.apkm").write_bytes(b"")
            patched = {"31.0.0": 0, "32.2.0": 1}
            with mock.patch.object(every_version, "patch", lambda apkm, build, declared: patched[build.name]), \
                    mock.patch.object(every_version.smoke, "ledger", lambda apk: {"twitch": "31.0.0", "applied": {}, "skipped": {}}):
                self.assertEqual(1, every_version.main(["every_version.py", str(declared), folder, str(root / "out"), "--patch-only"]))
            rows = {r["version"]: r for r in json.loads((root / "out" / "every-version.json").read_text(encoding="utf-8"))}
            self.assertIn("did not patch", rows["31.0.0"]["problems"][0])


if __name__ == "__main__":
    unittest.main()
