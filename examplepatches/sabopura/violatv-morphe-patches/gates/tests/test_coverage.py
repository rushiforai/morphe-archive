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


class Appearance(unittest.TestCase):
    def test_only_a_complete_instrumentation_run_provides_data(self):
        result = "INSTRUMENTATION_RESULT: coverage=YWJjZA==\n"
        self.assertEqual(b"abcd", coverage.appearance_data(result + "INSTRUMENTATION_CODE: -1\n"))
        for invalid in (result, result + "INSTRUMENTATION_CODE: 0\n", "INSTRUMENTATION_CODE: -1\n"):
            with self.assertRaises(SystemExit):
                coverage.appearance_data(invalid)

    def test_a_failed_check_removes_the_test_host_but_a_preexisting_install_is_untouched(self):
        commands = []
        existing = False

        def adb(program, flag, serial, *args, **kwargs):
            self.assertEqual((coverage.ADB, "-s", "emulator-5578"), (program, flag, serial))
            commands.append(args)
            if args[:3] == ("shell", "pm", "list"):
                return f"package:{coverage.APPEARANCE}\n" if existing else ""
            if args[0] == "install":
                return "Success"
            return "INSTRUMENTATION_RESULT: error=overlay survived detach\nINSTRUMENTATION_CODE: 0\n"

        with tempfile.TemporaryDirectory() as folder, mock.patch.object(coverage, "run", side_effect=adb), \
                mock.patch.object(coverage, "appearance_apk", return_value="appearance.apk"):
            with self.assertRaisesRegex(SystemExit, "overlay survived detach"):
                coverage.appearance_exec("emulator-5578", "classes.dex", pathlib.Path(folder))
            self.assertEqual(("uninstall", coverage.APPEARANCE), commands[-1])
            self.assertFalse((pathlib.Path(folder) / "appearance.exec").exists())
            commands.clear()
            existing = True
            with self.assertRaisesRegex(SystemExit, "already installed"):
                coverage.appearance_exec("emulator-5578", "classes.dex", pathlib.Path(folder))
            self.assertEqual(1, len(commands))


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

    def test_self_repair_starts_undo_before_the_note_expires_and_checks_both_writes(self):
        screen = dump(("Self-repair", "[0,0][100,100]"), ("Undo changes", "[0,100][100,200]"),
                      ("Undo", "[0,200][100,300]"))
        values = iter(["", "false", "false", "true"])

        def answer(args):
            if args[:2] == ("shell", "cat"):
                if args[2].endswith("/violatv_settings.xml"):
                    value = next(values)
                    return f'<map><boolean name="core.self_repair" value="{value}"/></map>' if value else "<map"
                return screen

        coverage.undo_self_repair("emulator-5578", self.device(answer))
        self.assertEqual([("50", "50"), ("50", "250")],
                         [call[-2:] for call in self.calls if call[:3] == ("shell", "input", "tap")])
        self.assertEqual([], list(values))
        self.assertLess(sum(call.args[0] for call in coverage.time.sleep.call_args_list), 1)

    def test_a_missed_switch_or_expired_undo_fails_even_if_the_button_was_visible(self):
        screen = dump(("Self-repair", "[0,0][100,100]"), ("Undo", "[0,200][100,300]"))
        for stuck, expected in (("true", "false"), ("false", "true")):
            prefs = f'<map><boolean name="core.self_repair" value="{stuck}"/></map>'
            adb = self.device(lambda args: prefs if args[-1].endswith("/violatv_settings.xml") else screen)
            with self.assertRaisesRegex(SystemExit, f"core.self_repair={expected}"):
                coverage.undo_self_repair("emulator-5578", adb)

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
