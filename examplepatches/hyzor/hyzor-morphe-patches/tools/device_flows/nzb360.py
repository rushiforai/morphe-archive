from device_ui import Ui

DISABLES_ANALYTICS = True


def run(ui: Ui) -> None:
    ui.skip("the modules, which need a server")
    if ui.find("Skip — I'll set up later", timeout=3):
        ui.tap("Skip — I'll set up later")
        ui.tap("Start exploring nzb360")
    ui.tap("menuIcon")
    ui.tap("Settings")
    ui.require("Upgrade Center")
    ui.screenshot("settings")
    # The unpatched app shows no badge next to Upgrade Center.
    ui.check("All Access", ui.find("ALL ACCESS", timeout=2), "Upgrade Center has no ALL ACCESS badge")
