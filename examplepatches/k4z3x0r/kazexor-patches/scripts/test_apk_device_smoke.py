#!/usr/bin/env python3
"""Offline safety checks for the manual attached-device APK smoke runner."""
import pathlib
import subprocess
import sys
import tempfile
import unittest
import importlib.util
from argparse import Namespace
from unittest import mock

ROOT = pathlib.Path(__file__).resolve().parents[1]
SPEC = importlib.util.spec_from_file_location("apk_device_smoke", ROOT / "scripts/apk_device_smoke.py")
SMOKE = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(SMOKE)


class ApkDeviceSmokeTest(unittest.TestCase):
    def test_launch_requires_the_target_to_still_be_resumed(self):
        target = "com.example.clone"
        line = "topResumedActivity=ActivityRecord{123 u0 com.example.clone/.Main t1}"
        SMOKE.check_launch(target, "Status: ok\n", line)
        for result, state in [("Status: timeout", line), ("Status: ok", ""),
                              ("Status: ok", line.replace("clone", "clone.other")),
                              ("Status: ok", line.replace("topResumedActivity", "lastPausedActivity"))]:
            with self.assertRaises(RuntimeError):
                SMOKE.check_launch(target, result, state)

    def test_help_is_available_without_adb_or_device(self):
        result = subprocess.run([sys.executable, str(ROOT / "scripts/apk_device_smoke.py"), "--help"],
                                capture_output=True, text=True)
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertIn("--serial", result.stdout)
        self.assertIn("--report", result.stdout)
        self.assertIn("--expected-api", result.stdout)
        self.assertIn("--owner", result.stdout)

    def test_rejects_missing_apk_before_calling_adb(self):
        with tempfile.TemporaryDirectory() as directory:
            report = pathlib.Path(directory) / "result.json"
            result = subprocess.run([sys.executable, str(ROOT / "scripts/apk_device_smoke.py"),
                                     "--serial", "offline", "--apk", str(pathlib.Path(directory) / "missing.apk"),
                                     "--package", "com.example.app", "--report", str(report)],
                                    capture_output=True, text=True)
            self.assertEqual(result.returncode, 2)
            self.assertIn("APK does not exist", result.stderr)

    def test_adb_commands_are_wrapped_by_the_shared_fifo_broker(self):
        command = SMOKE.coordinator_command(
            "adb", "emulator-5554", pathlib.Path("C:/shared/device"),
            "adb-exec", "--token", "lease-token", "--", "shell", "getprop", "ro.build.version.sdk",
        )
        self.assertEqual(command[1], str(ROOT / "scripts/device_coordinator.py"))
        self.assertIn("adb-exec", command)
        self.assertIn("--token", command)
        self.assertEqual(command[-3:], ["shell", "getprop", "ro.build.version.sdk"])

    def test_logcat_delta_ignores_existing_lines_without_clearing_buffer(self):
        before = "old crash\nold warning\nold crash"
        after = "old crash\nnew crash\nold warning\nnew crash"
        self.assertEqual(SMOKE.new_log_lines(before, after), "new crash\nnew crash")

    def test_lease_waiter_retries_its_same_job_until_fifo_head(self):
        args = Namespace(adb="adb", serial="emulator-5554", state_dir=None,
                         package="com.example.app", queue_timeout_seconds=10)
        responses = [
            (0, {"status": "ENQUEUED", "job": {"job_id": "apk-device-smoke-1"}}),
            (2, {"acquired": False, "reason": "not at FIFO head (position=2)"}),
            (0, {"acquired": True, "token": "lease-token"}),
        ]
        with mock.patch.object(SMOKE, "coordinator_json", side_effect=responses) as call:
            with mock.patch.object(SMOKE.time, "sleep"):
                result = SMOKE.acquire_lease(args, "test-owner", "a" * 64)

        self.assertEqual(result, ("apk-device-smoke-1", "lease-token"))
        acquire_calls = [item.args[3:] for item in call.call_args_list[1:]]
        self.assertEqual(len(acquire_calls), 2)
        for command in acquire_calls:
            self.assertIn("apk-device-smoke-1", command)

    def test_duplicate_job_does_not_take_another_owner_lease(self):
        args = Namespace(adb="adb", serial="emulator-5554", state_dir=None,
                         package="com.example.app", queue_timeout_seconds=10)
        existing = (0, {"status": "EXISTING_QUEUED", "job": {"job_id": "owned-by-other"}})
        with mock.patch.object(SMOKE, "coordinator_json", return_value=existing) as call:
            with self.assertRaisesRegex(RuntimeError, "preserving the existing owner's FIFO position"):
                SMOKE.acquire_lease(args, "test-owner", "a" * 64)
        call.assert_called_once()

    def test_smoke_workflow_never_clears_logcat_or_runs_device_commands_directly(self):
        smoke = (ROOT / "scripts/apk_device_smoke.py").read_text(encoding="utf-8")
        workflow = (ROOT / ".github/workflows/android-device-matrix.yml").read_text(encoding="utf-8")
        self.assertNotIn('"logcat", "-c"', smoke)
        self.assertNotRegex(workflow, r"\badb\s+(?:shell|install|logcat|pull|push)\b")
        self.assertIn("scripts/apk_device_smoke.py", workflow)


if __name__ == "__main__":
    unittest.main()
