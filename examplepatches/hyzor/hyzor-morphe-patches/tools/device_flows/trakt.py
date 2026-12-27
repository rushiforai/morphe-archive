from device_ui import Ui

DISABLES_ANALYTICS = True


def run(ui: Ui) -> None:
    if ui.find("Get started", timeout=3):
        ui.skip("the profile and filter checks need a signed-in account")
        return

    # The icons have no labels: first the filter on Home, then the profile tab.
    ui.require("Continue Watching")
    ui.tap_at(0.946, 0.099)
    ui.require("Filters")
    ui.screenshot("filters")
    ui.check("Unlock VIP: advanced filters", ui.find("Certification", 2), "only the simple panel")
    ui.back()

    ui.tap_at(0.711, 0.917)
    ui.require("Favorites")
    ui.screenshot("profile")
    ui.check("Unlock VIP: profile badge", ui.find("VIP", 2), "no VIP badge on the profile")
