import pathlib
import sys
import tempfile
import unittest
from unittest import mock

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


class NothingVerified(unittest.TestCase):
    """A run that verified nothing must not read as a pass (a cached test run once left the dex files out)."""

    def device(self, log):
        def adb(serial, *args, **kwargs):
            command = " ".join(args)
            if "getprop" in command:
                return "x86_64"
            if "dex2oat64 " in command:
                return "dex2oat-exit 0"
            if args[:2] == ("logcat", "-d"):
                return log
            return ""
        return mock.patch.object(art_verify, "adb", side_effect=adb)

    def test_a_missing_input_stops_before_the_device(self):
        with tempfile.TemporaryDirectory() as out, self.device("") as adb:
            with self.assertRaises(SystemExit) as stopped:
                art_verify.verify_on_device("emulator-5580", pathlib.Path(out) / "missing.dex", "patched", pathlib.Path(out))
            self.assertEqual(stopped.exception.code, art_verify.SETUP)
            adb.assert_not_called()

    def test_a_file_the_device_never_read_stops_the_gate(self):
        log = "I dex2oat64: dex2oat took 10ms\nW dex2oat64: Skipping non-existent dex file 'patched.dex'\n"
        with tempfile.TemporaryDirectory() as out, self.device(log):
            dex = pathlib.Path(out) / "patched.dex"
            dex.write_bytes(b"dex\n")
            (pathlib.Path(out) / "patched.status.txt").write_text("", encoding="utf-8")
            with self.assertRaises(SystemExit) as stopped:
                art_verify.verify_on_device("emulator-5580", dex, "patched", pathlib.Path(out))
            self.assertEqual(stopped.exception.code, art_verify.SETUP)

    def test_no_device_is_not_a_verdict(self):
        gone = mock.patch.object(art_verify, "adb", return_value="adb.exe: device 'emulator-5580' not found")
        with tempfile.TemporaryDirectory() as out, gone:
            dex = pathlib.Path(out) / "patched.dex"
            dex.write_bytes(b"dex")
            with self.assertRaises(SystemExit) as stopped:
                art_verify.verify_on_device("emulator-5580", dex, "patched", pathlib.Path(out))
            self.assertEqual(stopped.exception.code, art_verify.SETUP)


NEW = BASE + (
    "11-24 20:00:01.000  1 1 I dex2oat64: Soft verification failures in void A.hooked()\n"
    "11-24 20:00:01.000  1 1 I dex2oat64: void A.hooked(): [0x4] can't resolve LMissing;\n"
    "11-24 20:00:01.000  1 1 I dex2oat64: VerifyClass took 1ms\n")


class LostLines(unittest.TestCase):
    """logd drops some of dex2oat's verifier lines, more while the emulator is busy: a soft failure missing from the
    original's log may be a lost line, so G2 verifies both again before it counts one."""

    def runs(self, logs):
        return mock.patch.object(art_verify, "verify_on_device", side_effect=lambda serial, path, label, out: (logs[label], STATUS))

    def test_a_soft_failure_the_original_shows_once_verified_again_passes(self):
        logs = {"original": BASE, "patched": NEW, "original-2": NEW, "patched-2": NEW, "original-3": NEW, "patched-3": NEW}
        with tempfile.TemporaryDirectory() as out, self.runs(logs):
            self.assertEqual(0, art_verify.main(["art_verify.py", "emulator-5578", "original.apk", "patched.apk", out]))

    def test_a_line_lost_twice_gets_a_third_run(self):
        logs = {"original-2": BASE, "patched-2": NEW, "original-3": NEW, "patched-3": NEW}
        verdict = art_verify.compare(BASE, NEW, STATUS, STATUS)
        with tempfile.TemporaryDirectory() as out, self.runs(logs):
            confirmed = art_verify.confirm_soft("emulator-5578", "o.apk", "p.apk", pathlib.Path(out), BASE, NEW, verdict)
        self.assertTrue(confirmed["passed"])

    def test_a_soft_failure_in_every_patched_run_and_no_original_fails(self):
        logs = {"original": BASE, "patched": NEW, "original-2": BASE, "patched-2": NEW, "original-3": BASE, "patched-3": NEW}
        with tempfile.TemporaryDirectory() as out, self.runs(logs):
            self.assertEqual(1, art_verify.main(["art_verify.py", "emulator-5578", "original.apk", "patched.apk", out]))


if __name__ == "__main__":
    unittest.main()
