import pathlib
import sys
import tempfile
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import smoke  # noqa: E402
import versions  # noqa: E402

NEWEST = {"twitch": "32.2.0", "applied": {"a": []}, "skipped": {}}


def declared(*entries):
    return [{"version": v, "leftOut": list(left)} for v, left in entries]


class Declaration(unittest.TestCase):
    found = {(32, 2, 0): "b", (32, 1, 0): "a", (32, 0, 0): "z"}

    def test_the_newest_and_the_one_before_pass(self):
        self.assertEqual([], versions.problems_of(declared(("32.2.0", []), ("32.1.0", ["x"])), NEWEST, self.found))

    def test_the_one_before_must_be_declared(self):
        problems = versions.problems_of(declared(("32.2.0", []), ("32.0.0", [])), NEWEST, self.found)
        self.assertEqual(["Twitch 32.1.0, the one before 32.2.0, is not declared"], problems)

    def test_the_newest_leaves_nothing_out(self):
        problems = versions.problems_of(declared(("32.2.0", ["x"]), ("32.1.0", [])), NEWEST, self.found)
        self.assertIn("the newest Twitch 32.2.0 is declared to leave out ['x']", problems)

    def test_the_newest_is_the_version_the_gates_patch(self):
        problems = versions.problems_of(declared(("32.3.0", []), ("32.2.0", [])), NEWEST, self.found)
        self.assertIn("the gates patch Twitch 32.2.0, but the newest declared is 32.3.0", problems)

    def test_a_declared_version_needs_its_apkm(self):
        problems = versions.problems_of(declared(("32.2.0", []), ("32.1.0", []), ("31.0.0", [])), NEWEST, self.found)
        self.assertEqual(["no APKM of the declared Twitch 31.0.0 to patch"], problems)

    def test_no_older_apkm_is_no_pass(self):
        problems = versions.problems_of(declared(("32.2.0", [])), NEWEST, {(32, 2, 0): "b"})
        self.assertEqual(["no APKM of a Twitch before 32.2.0 to check the one before it"], problems)

    def test_a_declared_version_that_is_no_version_fails(self):
        problems = versions.problems_of(declared(("32.2.0", []), ("next", [])), NEWEST, self.found)
        self.assertEqual(1, len(problems))
        self.assertIn("is not a version", problems[0])

    def test_nothing_declared_fails(self):
        self.assertEqual(["no Twitch version is declared"], versions.problems_of([], NEWEST, self.found))

    def test_apkms_are_found_by_their_version(self):
        with tempfile.TemporaryDirectory() as d:
            for name in ("twitch-32.2.0-3202006.apkm", "twitch-31.9.0.apkm", "notes.txt", "twitch-latest.apkm"):
                (pathlib.Path(d) / name).write_bytes(b"")
            self.assertEqual({(32, 2, 0), (31, 9, 0)}, set(versions.apkms(d)))


class LeftOut(unittest.TestCase):
    def test_the_declared_features_left_out_pass(self):
        ledger = {"twitch": "32.1.0", "skipped": {"x": "matched 0 methods"}}
        self.assertEqual([], versions.differences("32.1.0", ["x"], ledger))

    def test_a_newly_broken_feature_fails(self):
        ledger = {"twitch": "32.1.0", "skipped": {"x": "matched 0", "y": "matched 2 methods"}}
        self.assertEqual(["32.1.0: y is left out but not declared: matched 2 methods"], versions.differences("32.1.0", ["x"], ledger))

    def test_a_feature_that_works_again_fails_until_the_declaration_says_so(self):
        problems = versions.differences("32.1.0", ["x"], {"twitch": "32.1.0", "skipped": {}})
        self.assertEqual(["32.1.0: x is declared left out but now works: take it out of supportedTwitch"], problems)

    def test_a_patch_morphe_left_out_whole_fails(self):
        # A patch declaring fewer versions than the bundle: its features are neither applied nor left out.
        ledger = {"twitch": "32.1.0", "applied": {"a": []}, "skipped": {"x": "matched 0"}}
        problems = versions.differences("32.1.0", ["x"], ledger, {"a", "b", "x"})
        self.assertEqual(["32.1.0: not in the ledger at all, so their patch never ran: ['b']"], problems)
        self.assertEqual([], versions.differences("32.1.0", ["x"], ledger, {"a", "x"}))

    def test_a_version_morphe_did_not_take_fails(self):
        # Morphe skips every patch of a version it doesn't take as declared, the ledger's own included.
        problems = versions.differences("32.1.0", [], {})
        self.assertEqual(1, len(problems))
        self.assertIn("holds no ledger of 32.1.0", problems[0])

    def test_the_launch_check_allows_what_the_version_declares(self):
        ledger = {"twitch": "32.1.0", "skipped": {"x": "matched 0", "y": "matched 0"}}
        self.assertEqual([], smoke.left_out(ledger, ["x", "y"]))
        self.assertEqual(1, len(smoke.left_out(ledger, ["x"])))
        self.assertIn('"y"', smoke.left_out(ledger, ["x"])[0])
        self.assertNotIn('"x"', smoke.left_out(ledger, ["x"])[0])


if __name__ == "__main__":
    unittest.main()
