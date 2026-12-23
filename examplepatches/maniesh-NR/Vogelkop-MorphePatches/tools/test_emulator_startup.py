import subprocess
import unittest
from unittest.mock import patch
from emulator_startup import run, PACKAGES, check_window


class SmokeChecks(unittest.TestCase):
    def test_incompatible_cpu_dialog(self):
        with self.assertRaisesRegex(RuntimeError, "Incompatible CPU"):
            check_window('<hierarchy><node text="The installed app version is supporting ARM but detected hardware is x86." /></hierarchy>', PACKAGES[0])
        with self.assertRaisesRegex(RuntimeError, "No UI"):
            check_window("", PACKAGES[0])

    def test_invalid_or_unrelated_window(self):
        for xml in ('<hierarchy>', '<hierarchy/>', '<other/>',
                    '<hierarchy><node package="com.android.systemui"/></hierarchy>',
                    '<hierarchy><node package="com.opera.browser.beta"/></hierarchy>',
                    '<hierarchy><node package="com.opera.browser" visible-to-user="false"/></hierarchy>',
                    '<hierarchy><node package="com.opera.browser" bounds="[0,0][0,0]"/></hierarchy>'):
            with self.subTest(xml=xml), self.assertRaises(RuntimeError):
                check_window(xml, PACKAGES[0])

    def test_crash_over_browser(self):
        for resource in ("aerr_close", "anr_wait"):
            xml = ('<hierarchy><node package="com.opera.browser"/>'
                   f'<node resource-id="android:id/{resource}"/></hierarchy>')
            with self.assertRaisesRegex(RuntimeError, "crash"):
                check_window(xml, PACKAGES[0])

    def test_real_device_refused(self):
        with self.assertRaises(ValueError):
            run("physical", PACKAGES[0], "1")

    @patch("emulator_startup.time.sleep")
    @patch("emulator_startup.subprocess.run")
    def test_launch_and_restart(self, command, sleep):
        def replies(seq):
            return [subprocess.CompletedProcess([], 0, stdout=s) for s in seq]
        for package in PACKAGES:
            initial = ["1", "versionName=1", "arm64-v8a"]
            attempt = ["", "Status: ok", "9", "9", "mResumedActivity: " + package + "/.Main", "ok", f'<hierarchy><node package="{package}" bounds="[0,0][720,1280]"/></hierarchy>', ""]
            command.side_effect = replies(initial + attempt * 2)
            run("emulator-5554", package, "1", 1)
            command.side_effect = replies(initial + attempt[:3] + ["10"])
            with self.assertRaisesRegex(RuntimeError, "restarted"):
                run("emulator-5554", package, "1", 1)


if __name__ == "__main__":
    unittest.main()
