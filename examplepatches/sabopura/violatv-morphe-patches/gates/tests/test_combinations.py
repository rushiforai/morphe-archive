"""Gate G8's groups (gates/pairwise.py covering(), gates/interactions.py), gate P1's sets (gates/patchsets.py) and the
check of G6 itself (gates/hostcanary.py)."""
import itertools
import pathlib
import sys
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import hostcanary  # noqa: E402
import interactions  # noqa: E402
import pairwise  # noqa: E402
import patchsets  # noqa: E402


class Covering(unittest.TestCase):
    def test_every_pair_still_in_all_four_combinations(self):
        rows, _ = pairwise.covering(20, [[0, 1, 2, 3], [5, 6, 7, 8, 9, 10, 11, 12]])
        for i, j in itertools.combinations(range(20), 2):
            self.assertEqual(4, len({(r[i], r[j]) for r in rows}), (i, j))

    def test_a_small_group_goes_through_every_combination(self):
        group = [3, 7, 11, 15, 19]
        rows, _ = pairwise.covering(24, [group])
        self.assertEqual(32, len({tuple(r[i] for i in group) for r in rows}))

    def test_a_big_group_goes_through_every_combination_of_each_three(self):
        group = list(range(2, 12))  # ten switches: more than FULL
        rows, _ = pairwise.covering(16, [group])
        for triple in itertools.combinations(group, 3):
            self.assertEqual(8, len({tuple(r[i] for i in triple) for r in rows}), triple)

    def test_the_pairs_settings_come_first_and_the_rows_are_the_same_each_time(self):
        groups = [[0, 1, 2], [4, 5, 6, 7, 8, 9, 10]]
        rows, pairs = pairwise.covering(30, groups)
        self.assertEqual(pairwise.pairwise(30), rows[:pairs])
        self.assertEqual((rows, pairs), pairwise.covering(30, groups))

    def test_groups_of_two_add_nothing(self):
        rows, pairs = pairwise.covering(10, [[1, 2]])
        self.assertEqual(pairs, len(rows))


class Groups(unittest.TestCase):
    def test_three_switches_sharing_a_thing_make_a_group(self):
        things = [{"kind": "method", "name": "LA;->b()V", "features": ["a.x", "b.y", "c.z"]},
                  {"kind": "code", "name": "Shared", "features": ["a.x", "b.y"]}]
        self.assertEqual([{"features": ["a.x", "b.y", "c.z"], "shared": ["method LA;->b()V"]}], interactions.groups(things))

    def test_a_group_inside_a_bigger_one_is_tried_with_it(self):
        things = [{"kind": "class", "name": "LA;", "features": ["a.x", "b.y", "c.z", "d.w"]},
                  {"kind": "code", "name": "Shared", "features": ["a.x", "b.y", "c.z"]}]
        found = interactions.groups(things)
        self.assertEqual(1, len(found))
        self.assertEqual(["class LA;", "code Shared"], found[0]["shared"])

    def test_a_small_group_needing_full_combinations_is_not_downgraded_into_a_large_3wise_group(self):
        # A 4-switch group needs all 2^4=16 combinations; absorbing it into an 8-switch group (> FULL=6)
        # would drop it to 3-wise only!
        big = [f"f.{i}" for i in range(8)]
        small = big[:4]
        things = [{"kind": "resource", "name": "big_box", "features": big},
                  {"kind": "method", "name": "LA;->m()V", "features": small}]
        found = interactions.groups(things)
        self.assertEqual(2, len(found))
        self.assertIn(small, [g["features"] for g in found])

    def test_dispatchers_and_previews_make_no_group(self):
        things = [{"kind": "dispatch", "name": "core.player_hooks", "features": ["a.x", "b.y", "c.z"]},
                  {"kind": "preview", "name": "ChatSample", "features": ["a.x", "b.y", "c.z"]}]
        self.assertEqual([], interactions.groups(things))

    def test_a_feature_without_a_switch_is_left_out(self):
        things = [("hooks", "core.rn_answers", {"core.rn_answers": "uses", "a.x": "uses", "b.y": "uses"})]
        merged = interactions.merged(things, {"a.x", "b.y"})
        self.assertEqual([["a.x", "b.y"]], [t["features"] for t in merged])

    def test_a_player_property_counts_only_when_a_feature_writes_it(self):
        read = [("player", "volume", {"a.x": "reads"}), ("player", "volume", {"b.y": "reads"})]
        written = read + [("player", "volume", {"c.z": "writes"})]
        self.assertEqual([], [t for t in interactions.merged(read, {"a.x", "b.y", "c.z"}) if t["kind"] == "player"])
        self.assertEqual(["a.x", "b.y", "c.z"], [t for t in interactions.merged(written, {"a.x", "b.y", "c.z"})
                                                  if t["kind"] == "player"][0]["features"])

    def test_check_and_choice_constants_belong_to_their_feature(self):
        features = {"CHAT_HIDE_ALERTS": "chat.hide_alerts", "CHAT_HIDE": "chat.hide"}
        self.assertEqual("chat.hide_alerts", interactions.owner("CHECK_CHAT_HIDE_ALERTS_WATCH_STREAKS", features))
        self.assertEqual("chat.hide", interactions.owner("CHAT_HIDE", features))
        self.assertIsNone(interactions.owner("COUNT", features))

    def test_the_ledger_shows_shared_methods_classes_and_hooks(self):
        ledger = {"applied": {
            "a.x": ["SkipIf LA;->b()V", "UsesSharedHooks core.rn_answers"],
            "b.y": ["ReplaceCalls LA;->b()V of LC;->d()V", "UsesSharedHooks core.rn_answers"],
            "c.z": ["ReplaceReturn LA;->e()I", "UsesSharedHooks core.player_hooks"]}}
        kinds = {(kind, name): set(roles) for kind, name, roles in interactions.ledger_things(ledger)}
        self.assertEqual({"a.x", "b.y"}, kinds[("method", "LA;->b()V")])
        self.assertEqual({"a.x", "b.y", "c.z"}, kinds[("class", "LA;")])
        self.assertEqual({"a.x", "b.y", "core.rn_answers"}, kinds[("hooks", "core.rn_answers")])
        self.assertNotIn(("hooks", "core.player_hooks"), kinds, "the player's shared hooks only hand events on")


class PatchSets(unittest.TestCase):
    NAMES = ["ViolaTV", "Block ads", "Appearance", "Chat", "Danmaku chat", "Third-party emotes", "App name and icon",
             "Separate app", "Interface", "Playback", "Privacy", "Channel points and Drops"]

    def test_every_pair_of_patches_is_in_and_out_together(self):
        found = patchsets.sets(self.NAMES)
        for a, b in itertools.combinations(self.NAMES, 2):
            self.assertEqual(4, len({(a in chosen, b in chosen) for _, chosen in found}), (a, b))

    def test_few_sets(self):
        self.assertLessEqual(len(patchsets.sets(self.NAMES)), 12)


class NoDevice(unittest.TestCase):
    """With no device, the gates that drive one say nothing was tried (exit 2), at once, not a pass or a late crash."""

    def test_g8_p1_and_the_screens_comparison_stop_at_once(self):
        import tempfile
        from unittest import mock
        import offtour
        with tempfile.TemporaryDirectory() as out, mock.patch.object(pairwise, "online", return_value=False):
            self.assertEqual(2, pairwise.main(["pairwise.py", "emulator-5999", "patched.apk", out]))
            self.assertEqual(2, patchsets.main(["patchsets.py", "emulator-5999", "twitch.apkm", out]))
            self.assertEqual(2, offtour.main(["offtour.py", "emulator-5999", "twitch.apkm", "patched.apk", out]))


class HostCanary(unittest.TestCase):
    def test_only_a_failure_on_the_added_host_proves_the_gate(self):
        report = {"differences": {"tls": {"onlyPatched": ["raw.githubusercontent.com"], "onlyOriginal": []}}}
        self.assertEqual(1, hostcanary.verdict(1, report)[0])

    def test_a_pass_does_not(self):
        self.assertEqual(2, hostcanary.verdict(0, {"differences": {"tls": {"onlyPatched": []}}})[0])

    def test_a_failure_for_another_reason_does_not(self):
        report = {"differences": {"screen": {"onlyPatched": ["X#y"]}, "tls": {"onlyPatched": []}}}
        self.assertEqual(2, hostcanary.verdict(1, report)[0])

    def test_a_capture_that_saw_nothing_does_not(self):
        self.assertEqual(2, hostcanary.verdict(2, {"blind": ["original run 0: the emulator left no capture"]})[0])


if __name__ == "__main__":
    unittest.main()
