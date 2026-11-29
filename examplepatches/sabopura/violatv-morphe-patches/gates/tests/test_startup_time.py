import pathlib
import sys
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import startup_time  # noqa: E402


class Verdict(unittest.TestCase):
    def test_the_interval_decides(self):
        self.assertEqual(startup_time.verdict(0.99, 1.02), "PASS")
        self.assertEqual(startup_time.verdict(1.04, 1.09), "FAIL")
        self.assertEqual(startup_time.verdict(0.99, 1.04), "INCONCLUSIVE")

    def test_a_clear_slowdown_has_an_interval_above_the_limit(self):
        original = [700 + (i % 7) * 5 for i in range(40)]
        patched = [t * 1.10 for t in original]
        low, high = startup_time.interval(original, patched)
        self.assertGreater(low, 1.03)

    def test_the_same_times_give_an_interval_around_one(self):
        times = [700 + (i % 7) * 5 for i in range(40)]
        low, high = startup_time.interval(times, list(times))
        self.assertLessEqual(low, 1.0)
        self.assertGreaterEqual(high, 1.0)


if __name__ == "__main__":
    unittest.main()
