import json
import pathlib
import sys
import tempfile
import unittest
from unittest import mock

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import emulator  # noqa: E402


class Refresh(unittest.TestCase):
    def setUp(self):
        self.folder = tempfile.TemporaryDirectory()
        self.states = mock.patch.object(emulator, "STATES", pathlib.Path(self.folder.name))
        self.states.start()
        self.stop = mock.patch.object(emulator, "stop").start()
        self.start = mock.patch.object(emulator, "start").start()
        self.listed = mock.patch.object(emulator, "listed", return_value=set()).start()
        self.running = mock.patch.object(emulator, "running", return_value=False).start()

    def tearDown(self):
        mock.patch.stopall()
        self.folder.cleanup()

    def started_by_the_gates(self, port, pid, avd):
        emulator.state_of(port).write_text(json.dumps({"serial": f"emulator-{port}", "pid": pid, "avd": avd}),
                                           encoding="utf-8")

    def test_a_swollen_emulator_the_gates_started_is_restarted_as_it_was(self):
        self.started_by_the_gates(5580, 18396, "TwitchLab37B")
        with mock.patch.object(emulator, "engine_bytes", return_value=emulator.SWOLLEN + 1) as size:
            self.assertTrue(emulator.refresh("emulator-5580"))
        size.assert_called_once_with(18396)
        self.stop.assert_called_once_with(5580)
        self.start.assert_called_once_with("TwitchLab37B", 5580)

    def test_the_old_emulator_is_gone_before_the_new_one_starts(self):
        self.started_by_the_gates(5580, 18396, "TwitchLab37B")
        self.listed.side_effect = [{"emulator-5580"}, {"emulator-5580"}, set()]
        order = []
        self.start.side_effect = lambda avd, port: order.append(("start", len(self.listed.call_args_list)))
        with mock.patch.object(emulator, "engine_bytes", return_value=emulator.SWOLLEN + 1),                 mock.patch.object(emulator.time, "sleep") as slept:
            self.assertTrue(emulator.refresh("emulator-5580"))
        self.assertEqual(slept.call_count, 2)
        self.assertEqual(order, [("start", 3)])  # started only once adb no longer listed the old one

    def test_the_new_one_waits_for_the_old_engine_and_is_tried_twice(self):
        self.started_by_the_gates(5580, 18396, "TwitchLab37B")
        self.running.side_effect = [True, False]
        self.start.side_effect = [SystemExit("the emulator exited with code 1"), None]
        with mock.patch.object(emulator, "engine_bytes", return_value=emulator.SWOLLEN + 1), \
                mock.patch.object(emulator.time, "sleep"):
            self.assertTrue(emulator.refresh("emulator-5580"))
        self.running.assert_called_with("TwitchLab37B")
        self.assertEqual(self.start.call_count, 2)
        # Twice failed, the run stops there instead of going on with no emulator.
        self.start.reset_mock()
        self.running.side_effect = None
        self.start.side_effect = SystemExit("the emulator exited with code 1")
        with mock.patch.object(emulator, "engine_bytes", return_value=emulator.SWOLLEN + 1), \
                mock.patch.object(emulator.time, "sleep"), self.assertRaises(SystemExit):
            emulator.refresh("emulator-5580")

    def test_an_emulator_within_bounds_is_left_running(self):
        self.started_by_the_gates(5578, 47340, "TwitchLab37")
        with mock.patch.object(emulator, "engine_bytes", return_value=emulator.SWOLLEN):
            self.assertFalse(emulator.refresh("emulator-5578"))
        self.stop.assert_not_called()
        self.start.assert_not_called()

    def test_an_emulator_the_gates_did_not_start_and_a_phone_are_never_touched(self):
        with mock.patch.object(emulator, "engine_bytes", return_value=emulator.SWOLLEN * 4) as size:
            self.assertFalse(emulator.refresh("emulator-5584"))
            self.assertFalse(emulator.refresh("R5CW4095R9F"))
        size.assert_not_called()
        self.stop.assert_not_called()

    def test_the_engine_size_is_zero_when_it_cannot_be_read(self):
        with mock.patch.object(emulator.os, "name", "nt"), \
                mock.patch.object(emulator.subprocess, "run", side_effect=OSError("no powershell")):
            self.assertEqual(emulator.engine_bytes(1), 0)
        answer = mock.Mock(stdout="\r\n")
        with mock.patch.object(emulator.os, "name", "nt"), mock.patch.object(emulator.subprocess, "run", return_value=answer):
            self.assertEqual(emulator.engine_bytes(1), 0)
        answer.stdout = "15613177856\r\n"
        with mock.patch.object(emulator.os, "name", "nt"), mock.patch.object(emulator.subprocess, "run", return_value=answer):
            self.assertEqual(emulator.engine_bytes(1), 15613177856)


class Start(unittest.TestCase):
    def test_start_falls_back_without_breakaway_on_windows_winerror_5(self):
        # Inside Windows Job objects that forbid CREATE_BREAKAWAY_FROM_JOB, Popen raises PermissionError (WinError 5).
        calls = []

        class FakeProc:
            pid = 4242

            @staticmethod
            def poll():
                return None

        def popen(*args, **kwargs):
            calls.append(kwargs.get("creationflags"))
            if kwargs.get("creationflags", 0) & 0x01000000:
                raise PermissionError(13, "Access is denied", None, 5)
            return FakeProc()

        with tempfile.TemporaryDirectory() as folder, \
                mock.patch.object(emulator, "STATES", pathlib.Path(folder)), \
                mock.patch.object(emulator.os, "name", "nt"), \
                mock.patch.object(emulator, "booted", side_effect=[False, True]), \
                mock.patch.object(emulator.subprocess, "Popen", side_effect=popen):
            self.assertEqual(0, emulator.start("TwitchLab37", 5578))
        self.assertEqual(2, len(calls))
        self.assertTrue(calls[0] & 0x01000000)
        self.assertFalse(calls[1] & 0x01000000)


if __name__ == "__main__":
    unittest.main()
