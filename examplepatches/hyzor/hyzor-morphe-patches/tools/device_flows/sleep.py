from device_ui import Ui

DISABLES_ANALYTICS = True
TRIAL_CARDS = ("SALE", "Premium trial")


def run(ui: Ui) -> None:
    ui.skip("a sleep recording and Sleep Cloud")
    if ui.find("Skip", timeout=3):
        first_run(ui)
    # The button below the cards. Never tap it, because it starts a recording.
    ui.require("Start sleep tracking")
    ui.screenshot("home")
    cards = [node.text for node in ui.screen() if node.text.startswith(TRIAL_CARDS)]
    ui.check("no sale or trial card", not cards, ", ".join(cards))


def first_run(ui: Ui) -> None:
    # Granting these here skips the system dialogs that would cover the app.
    for permission in ("POST_NOTIFICATIONS", "ACTIVITY_RECOGNITION", "RECORD_AUDIO"):
        ui.device.shell("pm", "grant", ui.package, f"android.permission.{permission}")
    ui.tap("Skip")
    ui.tap("I know the app")
    ui.tap("Agree")
    ui.tap("Don't allow")
    if ui.find("Are you sure?", timeout=3):
        ui.tap("Don't allow")
    if ui.find("Wait, I already paid!", timeout=5):
        ui.tap("Wait, I already paid!")
