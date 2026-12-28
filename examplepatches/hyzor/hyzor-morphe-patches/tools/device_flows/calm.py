from device_ui import Ui

UPSELLS = ("Special Offer", "Unlock everything with Calm Premium")


def run(ui: Ui) -> None:
    ui.skip("signing in and playing a session")
    ui.require("#menu_home")
    ui.screenshot("home")
    check_upsells(ui, "Home")
    ui.tap("#menu_sleep")
    if ui.find("Maybe later", timeout=3):  # An offer of playlists on the first visit.
        ui.tap("Maybe later")
    ui.require("Sleep Stories")
    ui.screenshot("sleep")
    check_upsells(ui, "Sleep")
    # Calm only shows this card to subscribers.
    reminder = ui.find("Set a Bedtime Reminder", timeout=3)
    ui.check("Premium is active", reminder, "Sleep has no bedtime reminder card")


def check_upsells(ui: Ui, tab: str) -> None:
    shown = [upsell for upsell in UPSELLS if ui.find(upsell, timeout=0)]
    ui.check(f"no upsell on {tab}", not shown, ", ".join(shown))
