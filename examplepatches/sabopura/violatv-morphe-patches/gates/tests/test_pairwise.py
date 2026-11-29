import itertools
import pathlib
import sys
import unittest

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


if __name__ == "__main__":
    unittest.main()
