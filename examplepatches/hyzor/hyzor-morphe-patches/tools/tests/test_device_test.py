import sys
import unittest
import urllib.request
from pathlib import Path
from unittest import mock

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import device_test as dt  # noqa: E402

PACKAGE_DUMP = """\
  Package [com.example.app] (abc):
    versionName=1.2.3b
    usesOptionalLibraries:
      android.ext.adservices
    requested permissions:
      android.permission.INTERNET
      com.google.android.gms.permission.AD_ID
      android.permission.ACCESS_ADSERVICES_ATTRIBUTION
    install permissions:
      android.permission.INTERNET: granted=true
"""
DEVICES = "List of devices attached\nemulator-5554\tdevice\nPHONE\tdevice\nOLD\toffline\n"


class ParsingTest(unittest.TestCase):
    def test_reads_package_and_version(self):
        badging = "package: name='com.example.app' versionCode='7' versionName='1.2.3b' x='y'\n"
        self.assertEqual(dt.parse_badging(badging), ("com.example.app", "1.2.3b"))
        self.assertEqual(dt.installed_version(PACKAGE_DUMP), "1.2.3b")
        self.assertEqual(dt.installed_version("    versionName=16.0.0 TV\n"), "16.0.0 TV")

    def test_only_requested_permissions_count_as_ad_permissions(self):
        self.assertEqual(
            dt.ad_permissions(PACKAGE_DUMP),
            [
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            ],
        )

    def test_analytics_flag_needs_its_own_true_value(self):
        def tree(value):
            return (
                f'A: android:name(0x01)="{dt.ANALYTICS_OFF_FLAG}" (Raw: "{dt.ANALYTICS_OFF_FLAG}")\n'
                f"A: http://schemas.android.com/apk/res/android:value(0x01010024)={value}\n"
            )

        self.assertTrue(dt.analytics_disabled(tree("true")))
        self.assertFalse(dt.analytics_disabled(tree("false") + tree("true")))
        self.assertFalse(dt.analytics_disabled("android:value(0x01010024)=true"))

    def test_only_the_apps_own_crashes_count(self):
        log = "\n".join(
            [
                "E AndroidRuntime: Process: com.example.app, PID: 1",
                "E AndroidRuntime: Process: com.example.app:push, PID: 2",
                "F DEBUG: pid: 3, name: main  >>> com.example.app <<<",
                "E AndroidRuntime: Process: com.example.application, PID: 4",
                "E AndroidRuntime: Process: com.other, PID: 5",
                "E ActivityManager: ANR in com.example.app.beta",
                "E ActivityManager: ANR in com.example.app (com.example.app/.Main)",
            ]
        )
        self.assertEqual(len(dt.crashes(log, "com.example.app")), 4)


class ScreenReaderTest(unittest.TestCase):
    def device(self):
        with mock.patch.object(dt, "android_tool", return_value="adb"):
            return dt.Device("PHONE")

    def test_connects_once_and_stops_the_helper(self):
        device, library = self.device(), mock.Mock()
        with mock.patch.dict(sys.modules, uiautomator2=library):
            device.screen_xml()
            device.screen_xml()
        device.close()
        library.connect_usb.assert_called_once_with("PHONE")
        library.connect_usb.return_value.stop_uiautomator.assert_called_once_with()

    def test_a_missing_library_says_how_to_run_the_script(self):
        with mock.patch.dict(sys.modules, uiautomator2=None):
            with self.assertRaisesRegex(dt.TestError, "uv run"):
                self.device().screen_xml()

    def test_a_reader_error_means_the_test_could_not_run(self):
        library = mock.Mock()
        library.connect_usb.side_effect = RuntimeError("offline")
        with mock.patch.dict(sys.modules, uiautomator2=library):
            with self.assertRaisesRegex(dt.TestError, "offline"):
                self.device().screen_xml()


class ScreenColorsTest(unittest.TestCase):
    def test_skips_the_header_and_lists_each_color_once(self):
        with mock.patch.object(dt, "android_tool", return_value="adb"):
            device = dt.Device("serial")
        header = (2).to_bytes(4, "little") + (1).to_bytes(4, "little") + bytes(8)
        green = bytes.fromhex("008837ff")
        with mock.patch.object(dt, "run_binary", return_value=header + green + green):
            self.assertEqual(device.screen_colors(), {"#008837"})


class ServeTest(unittest.TestCase):
    def test_serves_a_file_and_removes_the_port_afterwards(self):
        with mock.patch.object(dt, "android_tool", return_value="adb"), mock.patch.object(dt, "run") as run:
            with self.assertRaises(ValueError), dt.Device("TV").serve("a.m3u", "#EXTM3U") as address:
                with urllib.request.urlopen(address) as response:
                    self.assertEqual(response.read(), b"#EXTM3U")
                raise ValueError("a flow that fails")
        self.assertIn("--remove", run.call_args.args)


class DeviceChoiceTest(unittest.TestCase):
    def test_uses_the_only_emulator(self):
        self.assertEqual(dt.choose_device(DEVICES, None, False), "emulator-5554")

    def test_a_phone_needs_the_physical_flag(self):
        with self.assertRaises(dt.TestError):
            dt.choose_device(DEVICES, "PHONE", False)
        self.assertEqual(dt.choose_device(DEVICES, "PHONE", True), "PHONE")

    def test_refuses_to_guess_between_devices(self):
        with self.assertRaises(dt.TestError):
            dt.choose_device(DEVICES, None, True)


if __name__ == "__main__":
    unittest.main()
