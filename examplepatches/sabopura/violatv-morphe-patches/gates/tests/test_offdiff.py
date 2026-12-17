import pathlib
import sys
import tempfile
import unittest
from unittest import mock

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import offdiff  # noqa: E402


def run(tls=(), dns=()):
    tls, dns = set(tls), set(dns)
    return {"screen": set(), "exceptions": set(), "tls": tls, "dns": dns, "hosts": tls | dns}


class Compare(unittest.TestCase):
    def test_a_host_only_one_app_reaches_is_a_difference(self):
        # B3's case: without the fix, the re-signed app never registers for push.
        original = [run(tls={"fcmregistrations.googleapis.com"})] * 3
        patched = [run()] * 3
        self.assertEqual(["fcmregistrations.googleapis.com"], offdiff.compare(original, patched)["tls"]["onlyOriginal"])

    def test_a_host_the_other_app_looked_up_is_not(self):
        # The sign-in page's cloudflare.com: looked up by both, connected within the window by one (2026-11-25).
        original = [run(dns={"cloudflare.com"}), run(dns={"cloudflare.com"}), run()]
        patched = [run(tls={"cloudflare.com"})] * 3
        self.assertEqual([], offdiff.compare(original, patched)["tls"]["onlyPatched"])

    def test_a_host_missing_from_one_run_is_not(self):
        original = [run(tls={"a.example"}), run(tls={"a.example"}), run()]
        patched = [run()] * 3
        self.assertEqual([], offdiff.compare(original, patched)["tls"]["onlyOriginal"])


class Agreed(unittest.TestCase):
    def test_only_what_both_rounds_find_counts(self):
        first = {"tls": {"onlyOriginal": ["trowel.twitch.tv"], "onlyPatched": ["example.com"]}, "screen": {"onlyOriginal": [], "onlyPatched": []}}
        second = {"tls": {"onlyOriginal": [], "onlyPatched": ["example.com"]}, "screen": {"onlyOriginal": [], "onlyPatched": []}}
        self.assertEqual({"tls": {"onlyOriginal": [], "onlyPatched": ["example.com"]}, "screen": {"onlyOriginal": [], "onlyPatched": []}},
                         offdiff.agreed(first, second))


# What a capture of Twitch's start screen holds in every run (2026-12-01).
START = {"gql.twitch.tv", "passport.twitch.tv", "assets.twitch.tv", "static-cdn.jtvnw.net"}


def alive(tls=(), dns=()):
    found = run(tls=set(tls) | START, dns=dns)
    found["alive"] = True
    found["captured"] = True
    return found


class Main(unittest.TestCase):
    """G6 from its command line, each round's runs given (measure is the part on the device)."""

    def g6(self, *rounds, extra=()):
        measured = []

        def measure(a, out, prepares, round_label=""):
            measured.append(prepares)
            return rounds[len(measured) - 1]

        with tempfile.TemporaryDirectory() as out, mock.patch.object(offdiff, "adb", return_value=""), \
                mock.patch.object(offdiff, "measure", side_effect=measure), \
                mock.patch.object(offdiff.pairwise, "switches", return_value=["ads.one", "chat.two"]), \
                mock.patch.object(offdiff.pairwise, "write_settings", return_value=True) as written:
            code = offdiff.main(["offdiff.py", "emulator-5578", "twitch.apkm", "patched.apk", out, *extra])
            for prepares in measured:
                if prepares["patched"] is not None:
                    prepares["patched"]()
        return code, measured, written

    def test_the_patched_app_runs_with_every_switch_off(self):
        # It ran at its defaults, so a feature on by default that changes the hosts made G6 fail (C1, 2026-11-26).
        same = {"original": [alive()] * 3, "patched": [alive()] * 3}
        code, measured, written = self.g6(same)
        self.assertEqual(0, code)
        self.assertIsNone(measured[0]["original"])
        self.assertIsNotNone(measured[0]["patched"], "the patched runs are prepared")
        self.assertEqual(["ads.one", "chat.two"], written.call_args.args[1])
        self.assertEqual([False, False], written.call_args.args[2])

    def test_a_difference_only_one_round_shows_does_not_count(self):
        # trowel.twitch.tv's analytics in all three runs of one app, once (2026-11-29): a second round settles it.
        flaky = {"original": [alive(tls={"trowel.twitch.tv"})] * 3, "patched": [alive()] * 3}
        same = {"original": [alive()] * 3, "patched": [alive()] * 3}
        code, measured, _ = self.g6(flaky, same)
        self.assertEqual(2, len(measured))
        self.assertEqual(0, code)

    def test_a_difference_both_rounds_show_fails(self):
        real = {"original": [alive(tls={"fcmregistrations.googleapis.com"})] * 3, "patched": [alive()] * 3}
        code, _, _ = self.g6(real, real)
        self.assertEqual(1, code)

    def test_captures_that_saw_nothing_fail(self):
        # Every capture was looked for where the second emulator does not write it: 0 hosts against 0 hosts passed
        # (GATES-1, 2026-12-01).
        nothing = dict(alive(), tls=set(), hosts=set(), captured=False)
        code, measured, _ = self.g6({"original": [nothing] * 3, "patched": [nothing] * 3})
        self.assertEqual(2, code, "nothing was verified")
        self.assertEqual(1, len(measured), "nothing is compared, so no second round")

    def test_empty_captures_fail(self):
        empty = dict(alive(), tls=set(), hosts=set())
        code, _, _ = self.g6({"original": [empty] * 3, "patched": [empty] * 3})
        self.assertEqual(2, code)

    def test_a_capture_without_twitchs_own_connections_fails(self):
        partial = dict(alive(), tls={"a.example", "b.example", "c.example"})
        code, _, _ = self.g6({"original": [alive()] * 3, "patched": [partial, alive(), alive()]})
        self.assertEqual(2, code)

    def test_a_switch_turned_on_for_the_check_is_written_on(self):
        same = {"original": [alive()] * 3, "patched": [alive()] * 3}
        _, _, written = self.g6(same, extra=["--on", "chat.two"])
        self.assertEqual([False, True], written.call_args.args[2])

    def test_a_host_only_the_patched_app_reaches_fails(self):
        added = {"original": [alive()] * 3, "patched": [alive(tls={"raw.githubusercontent.com"})] * 3}
        code, _, _ = self.g6(added, added)
        self.assertEqual(1, code)

    def test_a_blind_second_round_fails_instead_of_erasing_first_round_differences(self):
        # If round 2 loses its packet capture, agreed() must NOT wipe out round 1's differences and pass.
        real = {"original": [alive(tls={"raw.githubusercontent.com"})] * 3, "patched": [alive()] * 3}
        nothing = dict(alive(), tls=set(), hosts=set(), captured=False)
        blind_round = {"original": [nothing] * 3, "patched": [nothing] * 3}
        code, measured, _ = self.g6(real, blind_round)
        self.assertEqual(2, code)
        self.assertEqual(2, len(measured))

    def test_a_dead_app_in_the_second_round_fails(self):
        flaky = {"original": [alive(tls={"trowel.twitch.tv"})] * 3, "patched": [alive()] * 3}
        dead = {"original": [alive()] * 3, "patched": [dict(alive(), alive=False)] * 3}
        code, _, _ = self.g6(flaky, dead)
        self.assertEqual(1, code)


class CaptureFolder(unittest.TestCase):
    def test_the_emulator_says_where_its_avd_is(self):
        answers = {"path": "C:\\AndroidAvd\\TwitchLab37B.avd\nOK\n", "name": "TwitchLab37B\nOK\n"}
        with mock.patch.object(offdiff, "adb", side_effect=lambda serial, *args: answers[args[-1]]):
            self.assertEqual(pathlib.Path("C:\\AndroidAvd\\TwitchLab37B.avd") / "console_out", offdiff.capture_folder("emulator-5580"))

    def test_an_emulator_that_cannot_say_falls_back_to_the_avd_home(self):
        answers = {"path": "KO: unknown command\n", "name": "TwitchLab37\nOK\n"}
        with mock.patch.object(offdiff, "adb", side_effect=lambda serial, *args: answers[args[-1]]):
            self.assertEqual(offdiff.AVD_HOME / "TwitchLab37.avd" / "console_out", offdiff.capture_folder("emulator-5578"))


class ShardedMeasure(unittest.TestCase):
    def test_rounds_shard_across_serials_while_alternating_on_each_emulator_and_preserving_order(self):
        import argparse
        events = []

        def fake_stage(serial, orig, pat, worker_out):
            return ({"original": lambda: True, "patched": lambda: True}, lambda: None)

        def fake_warmup(serial, label, prepare=None):
            events.append(("warmup", serial, label, prepare() if prepare else None))

        def fake_run_once(serial, out, label, index, prepare=None):
            events.append(("run", serial, label, index, prepare() if prepare else None))
            return alive(tls={f"r{index}-{label}.example"})

        args = argparse.Namespace(serial="emulator-5578,emulator-5580", original="o.apk", patched="p.apk", runs=3)
        prepares = {"original": None, "patched": lambda serial="emulator-5578", target_out=None: f"prep-{serial}"}
        with tempfile.TemporaryDirectory() as out, \
                mock.patch.object(offdiff, "adb", return_value=""), \
                mock.patch.object(offdiff, "_stage_installers", side_effect=fake_stage), \
                mock.patch.object(offdiff, "warmup_once", side_effect=fake_warmup), \
                mock.patch.object(offdiff, "run_once", side_effect=fake_run_once):
            runs = offdiff.measure(args, pathlib.Path(out), prepares)
        self.assertEqual([{"r0-original.example"} | START, {"r1-original.example"} | START, {"r2-original.example"} | START],
                         [r["tls"] for r in runs["original"]])
        self.assertEqual([{"r0-patched.example"} | START, {"r1-patched.example"} | START, {"r2-patched.example"} | START],
                         [r["tls"] for r in runs["patched"]])
        # Every round i must run original and patched on the SAME emulator, with that emulator's bound prepare().
        by_round = {i: [] for i in range(3)}
        for ev in events:
            if ev[0] == "run":
                _, serial, label, index, prep = ev
                by_round[index].append((serial, label, prep))
        self.assertEqual([("emulator-5578", "original", None), ("emulator-5578", "patched", "prep-emulator-5578")], by_round[0])
        self.assertEqual([("emulator-5580", "original", None), ("emulator-5580", "patched", "prep-emulator-5580")], by_round[1])
        self.assertEqual([("emulator-5578", "original", None), ("emulator-5578", "patched", "prep-emulator-5578")], by_round[2])


if __name__ == "__main__":
    unittest.main()
