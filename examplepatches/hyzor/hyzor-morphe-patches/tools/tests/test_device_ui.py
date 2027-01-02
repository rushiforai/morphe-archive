import sys
import tempfile
import unittest
from pathlib import Path
from types import SimpleNamespace
from unittest import mock

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import device_test as dt  # noqa: E402
import device_ui as du  # noqa: E402
from check_updates import discover_apps  # noqa: E402

APP = "com.example.app"


def node(text="", id="", bounds="[0,0][100,100]", package=APP, focused="false", clickable="false"):
    return (
        f'<node text="{text}" content-desc="" resource-id="{package}:id/{id}" '
        f'package="{package}" bounds="{bounds}" focused="{focused}" clickable="{clickable}"/>'
    )


class FakeDevice:
    """Shows one screen, or the next one after every swipe, and remembers the taps."""

    def __init__(self, *screens):
        self.screens = list(screens)
        self.taps = []
        self.reads = 0
        self.moving = False

    def shell(self, *command):
        if command == ("wm", "size"):
            return "Physical size: 1080x2400"
        if command == ("wm", "density"):
            return "Physical density: 420"
        if command[1] == "swipe" and len(self.screens) > 1:
            self.screens.pop(0)
        if command[1] == "tap":
            self.taps.append(tuple(map(int, command[2:])))
        return ""

    def screen_xml(self):
        self.reads += 1
        moving = f'<node text="{self.reads}" bounds="[0,0][1,1]"/>' if self.moving else ""
        return f"<hierarchy>{self.screens[0]}{moving}</hierarchy>"

    def screenshot(self, path):
        pass


@mock.patch("time.sleep", lambda _: None)
class UiTest(unittest.TestCase):
    def ui(self, *screens):
        self.device = FakeDevice(*screens)
        return du.Ui(self.device, APP, Path())

    def test_taps_the_middle_of_a_text_or_id(self):
        ui = self.ui(node("Settings", "menu", "[0,100][200,300]"))
        ui.tap("settings")
        ui.tap("#menu")
        self.assertEqual(self.device.taps, [(100, 200), (100, 200)])

    def test_names_only_the_permissions_that_are_left(self):
        ui = self.ui(node())
        self.device.shell = lambda *_: "permission.AD_ID: granted\npermission.READ_PHONE_STATE_OTHER"
        ui.check_removed_permissions("permission.AD_ID", "permission.READ_PHONE_STATE")
        self.assertEqual(ui.results, [("permissions removed", False, "permission.AD_ID")])

    def test_a_missing_element_means_the_flow_changed(self):
        ui = self.ui(node("Something new"))
        with mock.patch.object(du.Ui.find, "__defaults__", (0,)):
            with self.assertRaisesRegex(du.FlowChanged, "Something new"):
                ui.tap("Settings")
        self.assertEqual(self.device.taps, [])

    def test_never_taps_another_app(self):
        ui = self.ui(node("Settings", package="com.other"))
        with self.assertRaisesRegex(du.FlowChanged, "com.other"):
            ui.tap("Settings")
        with self.assertRaises(du.FlowChanged):
            ui.tap_at(0.5, 0.5)
        self.assertEqual(self.device.taps, [])

    def test_scrolls_a_row_out_from_under_the_navigation_bar(self):
        ui = self.ui(
            node("FTP Server", bounds="[0,2340][100,2380]"),
            node("FTP Server", bounds="[0,1500][100,1600]"),
        )
        ui.tap("FTP Server")
        self.assertEqual(self.device.taps, [(50, 1550)])

    def test_a_button_just_above_the_navigation_bar_is_tapped_in_place(self):
        ui = self.ui(node("Start", bounds="[0,2139][100,2264]"), node("Scrolled"))
        ui.tap("Start")
        self.assertEqual(self.device.taps, [(50, 2201)])

    def test_a_label_under_the_navigation_bar_taps_its_clickable_row(self):
        ui = self.ui(
            node("More", bounds="[919,2311][991,2348]")
            + node(bounds="[0,1993][1080,2424]", clickable="true")
            + node(bounds="[862,2180][1048,2360]", clickable="true")
            # Smaller clickable node whose own centre is still under the bar; skipped.
            + node(bounds="[910,2305][1000,2350]", clickable="true")
        )
        ui.tap("More")
        self.assertEqual(self.device.taps, [(955,2270)])

    def test_a_label_in_a_screen_sized_clickable_container_scrolls(self):
        ui = self.ui(
            node("FTP Server", bounds="[0,2340][100,2380]")
            + node(bounds="[0,0][1080,2400]", clickable="true"),
            node("FTP Server", bounds="[0,1500][100,1600]")
            + node(bounds="[0,0][1080,1800]", clickable="true"),
        )
        ui.tap("FTP Server")
        self.assertEqual(self.device.taps, [(50, 1550)])

    def test_a_remote_moves_the_focus_to_the_row_around_a_label(self):
        def screen(focused_row):
            rows = "".join(
                node(bounds=f"[0,{top}][500,{top + 100}]", focused=str(top == focused_row).lower())
                for top in (0, 100)
            )
            return rows + node("About", bounds="[50,120][200,180]")

        ui = self.ui(screen(0))
        pressed = []

        def press(key):
            pressed.append(key)
            self.device.screens = [screen(100)]

        with mock.patch.object(ui, "press", press):
            ui.select("About")
            self.assertEqual(pressed, ["DPAD_DOWN", "DPAD_CENTER"])
            with self.assertRaisesRegex(du.FlowChanged, "Missing"):
                ui.select("Missing")

    def test_typed_text_is_quoted_for_the_device_shell(self):
        ui = self.ui(node("Address"))
        with mock.patch.object(self.device, "shell", wraps=self.device.shell) as shell:
            ui.type("http://host/?a=1&b=2")
        self.assertEqual(shell.call_args_list[0].args, ("input", "text", "'http://host/?a=1&b=2'"))

    def test_scrolls_until_the_target_or_the_end(self):
        ui = self.ui(node("One"), node("Two"), node("Three"))
        self.assertEqual(ui.scroll_to("Two").text, "Two")
        with self.assertRaisesRegex(du.FlowChanged, "Missing"):
            ui.scroll_to("Missing")

    def test_settles_once_two_reads_match(self):
        ui = self.ui(node("Menu"))
        ui.settle()
        self.assertEqual(self.device.reads, 2)

    def test_a_screen_that_keeps_moving_does_not_block_the_flow(self):
        ui = self.ui(node("Menu"))
        self.device.moving = True
        with mock.patch.object(du, "SETTLE_SECONDS", 0.01):
            ui.tap("Menu")
        self.assertEqual(self.device.taps, [(50, 50)])

    def test_a_failed_check_does_not_stop_the_flow(self):
        ui = self.ui(node("Free plan"))
        ui.check("Pro badge", ui.find("#pro_badge", timeout=0), "no badge")
        ui.check("plan shown", ui.find("Free plan"), "no plan")
        self.assertEqual([passed for _, passed, _ in ui.results], [False, True])


class ExitCodeTest(unittest.TestCase):
    """Runs the whole test with a fake device and flow."""

    def exit_code(self, flow, log="", **settings):
        device = mock.Mock(**{
            "package_dump.return_value": "versionName=1.0\n",
            "log_since.return_value": log,
            "in_foreground.return_value": True,
        })
        with (
            mock.patch.object(dt, "read_apk", return_value=dt.Apk(APP, "1.0", False)),
            mock.patch.object(dt, "load_flow", return_value=SimpleNamespace(run=flow, __file__="flow.py", **settings)),
            mock.patch.object(dt, "evidence_dir", return_value=self.directory),
            mock.patch("builtins.print"),
        ):
            return dt.test(self.directory / "app.apk", device, False, 0)

    def setUp(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        self.directory = Path(temporary.name)

    def test_tells_a_broken_patch_from_a_changed_flow(self):
        def changed(ui):
            raise du.FlowChanged("no 'Settings'")

        self.assertEqual(self.exit_code(lambda ui: None), 0)
        self.assertEqual(self.exit_code(lambda ui: ui.check("VIP", False, "gone")), 1)
        self.assertEqual(self.exit_code(changed), 3)

    def test_a_missing_analytics_flag_fails_when_the_flow_expects_it(self):
        self.assertEqual(self.exit_code(lambda ui: None, DISABLES_ANALYTICS=True), 1)

    def test_a_crash_fails_the_test(self):
        log = f"E AndroidRuntime: Process: {APP}, PID: 1"
        self.assertEqual(self.exit_code(lambda ui: None, log), 1)


class FlowModulesTest(unittest.TestCase):
    def test_every_flow_belongs_to_an_app(self):
        packages = {app.folder: app.package for app in discover_apps()}
        for path in (Path(dt.__file__).parent / "device_flows").glob("[!_]*.py"):
            self.assertIn(path.stem, packages)
            self.assertTrue(callable(dt.load_flow(packages[path.stem]).run))

    def test_every_app_has_a_flow(self):
        flows = {path.stem for path in (Path(dt.__file__).parent / "device_flows").glob("[!_]*.py")}
        missing = {app.folder for app in discover_apps()} - flows
        self.assertEqual(missing, set(), "every app needs tools/device_flows/<app>.py")


if __name__ == "__main__":
    unittest.main()
