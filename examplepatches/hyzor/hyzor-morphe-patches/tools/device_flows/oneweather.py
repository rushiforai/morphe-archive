from device_ui import Ui

DISABLES_ANALYTICS = True


def run(ui: Ui) -> None:
    if ui.find("Set Location Manually", timeout=3):
        first_run(ui)
    # The unpatched app asks for ad consent on its first home screen.
    consent = ui.find("Manage options", timeout=5)
    ui.screenshot("home")
    ui.check("no ad consent dialog", not consent, "it asks for consent")
    if consent:
        return
    if ui.find("Maybe Later", timeout=3):
        ui.tap("Maybe Later")
    # The menu icon has no label.
    ui.tap_at(0.95, 0.097)
    ui.tap("1Weather Premium")
    ui.screenshot("premium")
    ui.check("Premium is active", ui.find("Lifetime Plan"), "the Premium screen shows no plan")


def first_run(ui: Ui) -> None:
    # Granting this here skips the system dialog that would cover the app.
    ui.device.shell("pm", "grant", ui.package, "android.permission.POST_NOTIFICATIONS")
    # The checkbox for the terms has no label.
    ui.tap_at(0.249, 0.796)
    ui.tap("Set Location Manually")
    ui.require("Current Location")
    ui.device.shell("input", "text", "London")
    ui.tap("London, England, United Kingdom")
    # On its second start the app offers a widget, in a window of the launcher.
    ui.restart()
    if "AddItemActivity" in ui.activity():
        ui.back()
