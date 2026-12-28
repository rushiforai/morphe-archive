from device_ui import Ui

DISABLES_ANALYTICS = True


def run(ui: Ui) -> None:
    ui.skip("the Pro tools, which need a connected TV")
    # The release notes open once after an install.
    if ui.find("Close", timeout=3):
        ui.tap("Close")
    # Never tap a TV in this list, because that connects to it.
    ui.require("Devices on this network")

    ui.tap("More")
    ui.tap("Premium")
    ui.screenshot("premium")
    # The unpatched app opens its purchase page here.
    home = ui.find("Devices on this network", timeout=3)
    ui.check("Premium needs no purchase", home, "it opens the purchase page")
