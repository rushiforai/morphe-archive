import pathlib
import sys
import tempfile
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import regressions  # noqa: E402


class GatesCopy(unittest.TestCase):
    """Apart from test_regressions, whose other tests read the whole repository, so this one runs in a copy too."""

    def test_a_copy_of_the_gates_has_what_their_tests_read_beside_them(self):
        # Q12-new-2: test_tour reads the registry beside gates/, and failed in every copy, so no guard could live there.
        with tempfile.TemporaryDirectory() as work:
            copy = regressions.copy_gates(pathlib.Path(work))
            self.assertTrue((copy / "tour.py").exists())
            for beside in regressions.BESIDE_GATES:
                self.assertTrue((pathlib.Path(work) / beside).exists(), beside)


if __name__ == "__main__":
    unittest.main()
