from device_ui import FlowChanged, Ui

IMPORT_THEME = ".ui.launcherActivities.ImportThemeActivity"


def run(ui: Ui) -> None:
    ui.skip("the launcher itself, which would replace the device's home screen")
    ui.skip("tracking, because the app's log doesn't show what the patch changes")
    # Importing a theme is a Premium feature that works without the first-run setup. The file doesn't
    # exist, so the patched app returns to the previous screen without changing anything.
    started = ui.device.shell(
        "am", "start", "-W", "-n", f"{ui.package}/{IMPORT_THEME}",
        "-a", "android.intent.action.VIEW",
        "-d", "file:///sdcard/Download/device-test.pltheme",
        "-t", "application/octet-stream",
    )  # fmt: skip
    # Without this, an import screen that never opened would look unlocked.
    if "Status: ok" not in started:
        raise FlowChanged(f"{IMPORT_THEME} did not open: {started.strip()}")
    ui.settle()
    ui.screenshot("import-theme")
    ui.check("theme import unlocked", not ui.find("Premium only!", timeout=3), "it asks for Premium")
