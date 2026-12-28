from device_ui import Ui

DISABLES_ANALYTICS = True


def run(ui: Ui) -> None:
    ui.skip("the optional patches, signing in and lessons")
    for button in ("NO THANKS", "NOT NOW"):  # Offers that only show on some starts.
        if ui.find(button, timeout=3):
            ui.tap(button)
    ui.require("#tabLearn")
    ui.screenshot("home")
    dashboard = ui.find("Super Dashboard", timeout=3)
    ui.check("Super is active", dashboard, "the home screen has no Super Dashboard")
    if dashboard:
        ui.tap("Super Dashboard")
        ui.screenshot("super")
        ui.check("unlimited energy", ui.find("Unlimited energy"), "the dashboard doesn't list it")
