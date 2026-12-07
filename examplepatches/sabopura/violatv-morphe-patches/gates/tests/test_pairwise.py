import itertools
import pathlib
import sys
import tempfile
import unittest
from unittest import mock

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import pairwise  # noqa: E402


class Pairs(unittest.TestCase):
    def test_every_pair_is_seen_in_all_four_combinations(self):
        for count in range(2, 9):
            rows = pairwise.pairwise(count)
            for i, j in itertools.combinations(range(count), 2):
                seen = {(row[i], row[j]) for row in rows}
                self.assertEqual(4, len(seen), f"{count} switches, pair {i},{j}")
            self.assertLess(len(rows), 2 ** count if count > 2 else 5)

    def test_many_switches_are_covered_in_few_settings_the_same_each_time(self):
        for count in (13, 16, 24):
            rows = pairwise.pairwise(count)
            for i, j in itertools.combinations(range(count), 2):
                self.assertEqual(4, len({(row[i], row[j]) for row in rows}), f"{count} switches, pair {i},{j}")
            self.assertLessEqual(len(rows), 16)
            self.assertEqual(rows, pairwise.pairwise(count))

    def test_four_switches_need_few_settings(self):
        self.assertLessEqual(len(pairwise.pairwise(4)), 6)


class Overlaps(unittest.TestCase):
    def test_a_method_two_features_change_is_reported(self):
        ledger = {"applied": {
            "a.one": ["SkipIf LApp;->onCreate()V", "Bridge LExt;->x calls LApp;->y()V"],
            "b.two": ["ReplaceReturn LApp;->onCreate()V"],
            "c.three": ["ReplaceCalls LOther;->run()V", "Manifest +activity: x"],
        }}
        self.assertEqual({"LApp;->onCreate()V": ["a.one", "b.two"]}, pairwise.overlaps(ledger))

    def test_different_calls_replaced_in_one_method_are_fine(self):
        ledger = {"applied": {
            "a.one": ["ReplaceCalls LNet;->send()V of Lb;->url(Ljava/lang/String;)V"],
            "b.two": ["ReplaceCalls LNet;->send()V of Lc;->body(Ljava/lang/String;)Ljava/lang/String;"],
        }}
        self.assertEqual({}, pairwise.overlaps(ledger))

    def test_the_same_call_or_another_hook_in_one_method_overlaps(self):
        same = {"applied": {"a.one": ["ReplaceCalls LNet;->send()V of Lb;->url()V"],
                            "b.two": ["ReplaceCalls LNet;->send()V of Lb;->url()V"]}}
        self.assertEqual({"LNet;->send()V": ["a.one", "b.two"]}, pairwise.overlaps(same))
        mixed = {"applied": {"a.one": ["ReplaceCalls LNet;->send()V of Lb;->url()V"], "b.two": ["SkipIf LNet;->send()V"]}}
        self.assertEqual({"LNet;->send()V": ["a.one", "b.two"]}, pairwise.overlaps(mixed))

    def test_separate_methods_are_fine(self):
        ledger = {"applied": {"a.one": ["SkipIf LApp;->a()V"], "b.two": ["SkipIf LApp;->b()V"]}}
        self.assertEqual({}, pairwise.overlaps(ledger))


class Retry(unittest.TestCase):
    def attempts(self, *answers):
        tries, said = [], []
        problems = pairwise.tried(lambda attempt: tries.append(attempt) or answers[len(tries) - 1], said.append)
        return problems, tries, said

    def test_a_start_stuck_on_the_start_screen_is_tried_once_more(self):
        stuck = ["not past the start screen: mCurrentFocus=Window{a u0 tv.twitch.android.app/x.LandingActivity}"]
        problems, tries, said = self.attempts(stuck, [])
        self.assertEqual([], problems)
        self.assertEqual(["", "-again"], tries)
        self.assertEqual(1, len(said))
        self.assertIn("trying the same setting once more", said[0])

    def test_stuck_twice_fails(self):
        stuck = ["not past the start screen: x"]
        problems, tries, _ = self.attempts(stuck, stuck)
        self.assertEqual(stuck, problems)
        self.assertEqual(["", "-again"], tries)

    def test_other_problems_are_not_tried_again(self):
        for problems in (["crashed"], ["crashed", "not past the start screen: x"], ["ViolaTV did not start"]):
            got, tries, said = self.attempts(problems)
            self.assertEqual(problems, got)
            self.assertEqual([""], tries)
            self.assertEqual([], said)

    def test_a_good_start_runs_once(self):
        self.assertEqual(([], [""], []), self.attempts([]))


class Start(unittest.TestCase):
    PACKAGE = pairwise.PACKAGE

    def test_twitch_woken_after_the_install_is_stopped_before_the_log_is_cleared(self):
        # A job or broadcast woke Twitch after the install: its start line came before the log was cleared, and the
        # setting failed with "ViolaTV did not start" (2026-11-29).
        state = {"running": True, "log": []}

        def adb(serial, *args):
            args = tuple(map(str, args))
            if args == ("shell", "am", "force-stop", self.PACKAGE):
                state["running"] = False
            elif args == ("logcat", "-c"):
                state["log"] = []
            elif args[:3] == ("shell", "am", "start"):
                if not state["running"]:
                    state["log"].append(f"11-29 I ViolaTV : started in {self.PACKAGE}; patches: {{}}")
                state["running"] = True
            elif args == ("logcat", "-d"):
                return "\n".join(state["log"])
            elif args == ("shell", "dumpsys", "window"):
                return f"  mCurrentFocus=Window{{d09 u0 {self.PACKAGE}/tv.twitch.android.feature.viewer.landing.ViewerLandingActivity}}"
            return ""

        with tempfile.TemporaryDirectory() as out, mock.patch.object(pairwise, "adb", side_effect=adb), \
                mock.patch.object(pairwise.time, "sleep"):
            self.assertEqual([], pairwise.run("emulator-5578", "setting-1", pathlib.Path(out)))


if __name__ == "__main__":
    unittest.main()
