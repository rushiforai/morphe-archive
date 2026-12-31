"""Tests of pick.py, changelog.py, health.py and circuit.py. Run: python3 -m unittest discover lufop/test"""
import datetime, pathlib, subprocess, sys, tempfile, unittest

sys.path.insert(0, str(pathlib.Path(__file__).parent.parent))
import changelog, circuit, health, pick

D = pick.DAY


class Pick(unittest.TestCase):
    H = {"0.30.79": ("a", 0, 60), "0.30.80-dev.1": ("b", 60, 2 * D), "0.30.80-dev.2": ("c", 2 * D, 2 * D + 3600),
         "0.30.80-dev.3": ("d", 2 * D + 3600, None)}

    def test_order(self):
        self.assertEqual(sorted(["0.30.80", "0.30.80-dev.10", "0.30.9", "0.30.80-dev.9", "1.0"], key=pick.key),
                         ["0.30.9", "0.30.80-dev.9", "0.30.80-dev.10", "0.30.80", "1.0"])

    def test_stable_waits(self):
        self.assertEqual(pick.choose(self.H, "0.30.79", 3 * D), ("0.30.79", "0.30.80-dev.3"))
        self.assertEqual(pick.choose(self.H, "0.30.79", 3 * D + 60), ("0.30.80-dev.1", "0.30.80-dev.3"))

    def test_quickly_replaced_is_skipped(self):
        self.assertEqual(pick.choose(self.H, "0.30.80-dev.1", 5 * D + 1800)[0], "0.30.80-dev.1")
        self.assertEqual(pick.choose(self.H, "0.30.80-dev.1", 5 * D + 3600)[0], "0.30.80-dev.3")

    def test_forsigh_stable_counts_even_if_replaced(self):
        self.assertEqual(pick.choose(self.H, "", 3 * D)[0], "0.30.79")

    def test_never_back(self):
        self.assertEqual(pick.choose(self.H, "0.30.80-dev.3", 3 * D + 60)[0], "0.30.80-dev.3")

    def test_now_and_hold(self):
        self.assertEqual(pick.choose(self.H, "0.30.79", 3 * D, "now")[0], "0.30.80-dev.3")
        self.assertEqual(pick.choose(self.H, "0.30.79", 99 * D, "hold"), ("0.30.79", "0.30.80-dev.3"))

    def test_numbers_started_again(self):
        found = [("a", 0, "1.6.0"), ("b", 1, "1.7.0"), ("c", 2, "0.1.0"), ("d", 3, "0.2.0-dev.1"), ("e", 4, "0.2.0")]
        self.assertEqual(pick.reset(found), 2)
        self.assertEqual(pick.reset(found[2:]), 0)

    def test_version_gone(self):
        self.assertEqual(pick.choose(self.H, "0.30.70", 3 * D + 60)[0], "0.30.80-dev.1")

    def test_version_released_by_a_merge(self):
        """Forsigh's 0.30.80: a merge into a main that still had 0.30.79. dev.6 is the merged side, late fix included."""
        with tempfile.TemporaryDirectory() as folder:
            def git(*args):
                return subprocess.run(["git", "-C", folder, "-c", "user.name=t", "-c", "user.email=t@t", *args],
                                      check=True, capture_output=True, text=True).stdout.strip()

            def commit(version, *args):
                pathlib.Path(folder, "gradle.properties").write_text(f"version = {version}\n")
                git("add", "-A")
                git("commit", "-q", "--allow-empty", "-m", version, *args)
                return git("rev-parse", "HEAD")

            git("init", "-q", "-b", "main")
            commit("0.30.79")
            git("checkout", "-q", "-b", "dev")
            commit("0.30.80-dev.6")
            fixed = commit("0.30.80-dev.6")
            git("checkout", "-q", "main")
            commit("0.30.79")
            git("merge", "-q", "--no-commit", "--no-ff", "-X", "theirs", "dev")
            released = commit("0.30.80")
            for branch in ("main", "dev"):
                git("update-ref", "refs/remotes/origin/" + branch, branch)
            history = pick.read(folder)
            self.assertEqual(history["0.30.80-dev.6"][0], fixed)
            self.assertEqual(history["0.30.80"][0], released)


class Changelog(unittest.TestCase):
    def test_entry(self):
        text = changelog.entry("1.0.3", "https://x/1", "2026-12-23", "0.30.81", "0.30.80",
                               "Beeps\n\nfeat: a\nfeat(map): b\nfix: c\nchore: d\n", "CH DE", "CH")
        self.assertTrue(text.startswith("# [1.0.3](https://x/1) (2026-12-23)\n\n### Features\n\n* a\n* b\n\n### Bug Fixes\n\n* c\n\n### Other"))
        self.assertIn("paused by default in: CH DE", text)
        self.assertIn("Forsigh 0.30.81 (was 0.30.80)", text)
        self.assertNotIn("* d", text)

    def test_nothing_new(self):
        self.assertIn("Rebuilt on Forsigh 1", changelog.entry("2", "u", "d", "1", "1", "", "x", "x"))

    def test_countries(self):
        self.assertEqual(changelog.countries("# CH is a note\nde, CH # x\n"), "CH DE")
        self.assertEqual(changelog.countries("# none\n"), "no country")


class Health(unittest.TestCase):
    def test_blitzer(self):
        self.assertEqual(health.read_blitzer('{"pois":null}'), ([], []))
        c, g = health.read_blitzer('{"pois":[{"lat":"1","lng":2,"type":"1","vmax":"50"},{"lat":1,"lng":2,"type":1000}]}')
        self.assertEqual((len(c), len(g)), (1, 1))
        for bad in ("<html>", "{}", '{"pois":[{"lat":1,"lng":2,"type":"new"}]}', '{"pois":[{"type":"1"}]}'):
            with self.assertRaises((ValueError, KeyError)):
                health.read_blitzer(bad)

    def test_radarbot(self):
        def body(day, line):
            return bytes((b + 16) & 255 for b in ("CH;1;" + day + ";200;SI\n" + (line + "\n") * 200).encode())
        good, today = "1;46.89;7.34;C;0;A12;2;1;204;5", datetime.date(2026, 12, 23)
        self.assertIn("200 cameras", health.read_radarbot("ch", body("22/12/2026", good), today))
        for b in (body("22/10/2026", good), body("22/12/2026", "1;x"), b"<Error>"):
            with self.assertRaises(ValueError):
                health.read_radarbot("ch", b, today)


class Circuit(unittest.TestCase):
    LINE = circuit.every([(45.0, 9.0), (45.05, 9.0)])  # 5.5 km north

    def test_cameras_on_the_road(self):
        on = circuit.passed(self.LINE, [(45.02, 9.0, 50, "F", 1, 0), (45.03, 9.0, 50, "F", 1, 180), (45.03, 9.0001, 50, "F", 1, 540),
                                        (45.04, 9.001, 50, "F", 1, -1)])
        self.assertEqual([round(m, -2) for m in on.values()], [2200, 3300])  # not the one facing the other way, not the one 80 m aside

    def test_speeds(self):
        cameras = {(45.02, 9.0, 50, "F", 1, 0): 2226, (45.045, 9.0, 50, "FT", 3, -1): 5009}
        seconds = circuit.drive(self.LINE, cameras)
        near = lambda metre: max(s[2] * 3.6 for s in seconds if metre - 1000 < s[4] < metre)
        self.assertLess(near(2226), 50)
        self.assertGreater(near(5009), 65)
        self.assertTrue(all(abs(circuit.metres(a, b) - b[2]) < 6 for a, b in zip(seconds, seconds[1:])))

    def test_there_and_back(self):
        self.assertFalse(circuit.turns_back(self.LINE))
        self.assertTrue(circuit.turns_back(self.LINE + self.LINE[::-1]))


if __name__ == "__main__":
    unittest.main()
