import pathlib
import sys
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import art_verify  # noqa: E402

BASE = """\
11-24 20:00:00.000  1 1 I dex2oat64: Soft verification failures in void A.old()
11-24 20:00:00.000  1 1 I dex2oat64: void A.old(): [0x2] couldn't find method B.gone ()V
11-24 20:00:00.000  1 1 I dex2oat64: VerifyClass took 1ms
"""

STATUS = "1: LA; (offset=0x10) (type_idx=1) (Verified)\n2: LB; (offset=0x20) (type_idx=2) (Verified)\n"


class Compare(unittest.TestCase):
    def test_the_same_input_passes(self):
        self.assertTrue(art_verify.compare(BASE, BASE, STATUS, STATUS)["passed"])

    def test_a_new_soft_failure_fails(self):
        patched = BASE + (
            "11-24 20:00:01.000  1 1 I dex2oat64: Soft verification failures in java.lang.Thread Retry.cast(java.lang.Object)\n"
            "11-24 20:00:01.000  1 1 I dex2oat64: java.lang.Thread Retry.cast(java.lang.Object): [0x0] can't resolve LMissing;\n")
        verdict = art_verify.compare(BASE, patched)
        self.assertFalse(verdict["passed"])
        self.assertEqual(verdict["newSoft"], ["java.lang.Thread Retry.cast(java.lang.Object)"])

    def test_a_rejected_class_fails(self):
        patched = BASE + "11-24 20:00:01.000  1 1 W dex2oat64: Rejecting class LBroken; that attempts to sub-type erroneous class in patched.dex\n"
        verdict = art_verify.compare(BASE, patched)
        self.assertEqual(verdict["newHard"], ["Rejecting class LBroken; that attempts to sub-type erroneous class"])

    def test_a_class_that_got_worse_fails(self):
        worse = STATUS.replace("LB; (offset=0x20) (type_idx=2) (Verified)", "LB; (offset=0x20) (type_idx=2) (NotReady)")
        verdict = art_verify.compare(BASE, BASE, STATUS, worse)
        self.assertEqual(verdict["worseClasses"], [["LB;", "Verified", "NotReady"]])

    def test_a_new_class_that_verifies_passes(self):
        added = STATUS + "3: LC; (offset=0x30) (type_idx=3) (Verified)\n"
        self.assertTrue(art_verify.compare(BASE, BASE, STATUS, added)["passed"])


if __name__ == "__main__":
    unittest.main()
