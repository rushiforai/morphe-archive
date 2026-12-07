import pathlib
import sys
import tempfile
import unittest
from unittest import mock

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import coverage  # noqa: E402

REPORT = """<?xml version="1.0" encoding="UTF-8"?>
<report name="x">
  <package name="io/github/sabopura/violatv/core">
    <sourcefile name="Startup.java">
      <line nr="14" mi="0" ci="3" mb="0" cb="0"/>
      <line nr="15" mi="2" ci="0" mb="0" cb="0"/>
      <line nr="16" mi="1" ci="4" mb="0" cb="0"/>
    </sourcefile>
  </package>
</report>
"""

UPDATE = """<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <long name="checked_at" value="1" />
    <string name="latest">1.0.0</string>
</map>
"""


class MissedLines(unittest.TestCase):
    def test_a_line_counts_when_any_of_it_ran(self):
        with tempfile.TemporaryDirectory() as d:
            path = pathlib.Path(d) / "coverage.xml"
            path.write_text(REPORT, encoding="utf-8")
            self.assertEqual(coverage.missed_lines(path), ["io/github/sabopura/violatv/core/Startup.java:15"])


class KeptLatest(unittest.TestCase):
    def test_the_kept_version_is_read(self):
        self.assertEqual("1.0.0", coverage.kept_latest(UPDATE))

    def test_no_file_or_no_version_is_none(self):
        self.assertIsNone(coverage.kept_latest("cat: /data/data/x/shared_prefs/violatv_update.xml: No such file or directory"))
        self.assertIsNone(coverage.kept_latest(UPDATE.replace('    <string name="latest">1.0.0</string>\n', "")))


def dump(*nodes):
    """uiautomator's dump of the screen: each node is (text, bounds)."""
    rows = "".join(f'<node index="{i}" text="{text}" content-desc="" bounds="{bounds}" />' for i, (text, bounds) in enumerate(nodes))
    return f"UI hierchary dumped to: /sdcard/violatv-ui.xml\n<?xml version='1.0' encoding='UTF-8' standalone='yes' ?><hierarchy rotation=\"0\">{rows}</hierarchy>"


class Screen(unittest.TestCase):
    def setUp(self):
        self.calls = []
        mock.patch.object(coverage.time, "sleep").start()
        self.addCleanup(mock.patch.stopall)

    def device(self, answer):
        def adb(*args, timeout=600):
            args = tuple(map(str, args))
            self.calls.append(args)
            return answer(args) or ""
        return adb

    def test_a_view_whose_text_holds_a_greater_than_sign_is_tapped(self):
        # A text holding ">" cut a regular expression's node short, and G3 found nothing to tap (2026-11-26).
        screen = dump(("Next > Player", "[0,100][200,300]"), ("Back", "[0,0][50,50]"))
        adb = self.device(lambda args: screen if args[:2] == ("shell", "cat") else "")
        coverage.tap("emulator-5578", adb, "Next > Player")
        self.assertIn(("shell", "input", "tap", "100", "200"), self.calls)

    def test_the_search_is_typed_again_when_the_field_missed_the_keys(self):
        # Keys sent while the field still takes focus are lost: the field shows only its hint (2026-11-29).
        def answer(args):
            typed = sum(1 for call in self.calls if call[:3] == ("shell", "input", "text"))
            if args[:2] == ("shell", "cat"):
                return dump(("Self-repair", "[0,0][100,100]")) if typed >= 2 else dump(("Search settings", "[0,0][100,100]"))
        coverage.search_for(self.device(answer), "self", "Self-repair")
        self.assertEqual(2, sum(1 for call in self.calls if call[:3] == ("shell", "input", "text")))
        self.assertTrue(any("KEYCODE_DEL" in call for call in self.calls))


class DeviceRun(unittest.TestCase):
    """The settings run on a freshly started emulator: adb is not root yet, and an earlier test left a player floating."""

    def test_a_fresh_emulator_keeps_the_newer_version_and_its_floating_player_is_stopped_first(self):
        state = {"root": False, "kept": False}
        calls, order = [], []

        def run(command, **kwargs):
            args = tuple(map(str, command[3:]))  # after adb -s <serial>
            calls.append(args)
            out = ""
            if args == ("root",):
                state["root"] = True
            elif args[:1] == ("install",):
                out = "Success"
            elif args == ("shell", "dumpsys", "activity", "activities"):
                out = ("  * Task{1a2b #12 type=standard A=10101:tv.twitch.android.app U=0 visible=true mode=fullscreen sz=1}\n"
                       "  * Task{3c4d #13 type=standard A=10150:org.example.player U=0 visible=true mode=pinned sz=1}\n")
            elif args[:2] == ("shell", "stat"):
                out = "10123"
            elif args[:1] == ("shell",) and "cp /data/local/tmp/violatv_update.xml" in args[1]:
                state["kept"] = state["root"]  # the app's private files take root to write
            elif args == ("shell", "cat", coverage.UPDATE_FILE):
                out = f'<map><string name="latest">{coverage.NEWER}</string></map>' if state["kept"] else ""
            return mock.Mock(stdout=out)

        with tempfile.TemporaryDirectory() as d, \
                mock.patch.object(coverage.subprocess, "run", side_effect=run), \
                mock.patch.object(coverage.time, "sleep"), \
                mock.patch.object(coverage, "jacoco"), \
                mock.patch.object(coverage, "drive_settings", side_effect=lambda *a: order.append(len(calls))):
            result = coverage.device_exec("emulator-5578", "patched.apk", pathlib.Path(d))
        self.assertEqual(pathlib.Path(d) / "device.exec", result)
        stopped = calls.index(("shell", "am", "force-stop", "org.example.player"))
        self.assertLess(stopped, order[0], "the floating player is stopped before the settings are driven")


if __name__ == "__main__":
    unittest.main()
