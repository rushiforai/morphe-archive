from device_ui import Ui

DISABLES_ANALYTICS = True


def run(ui: Ui) -> None:
    ui.skip("the puzzles, which are web pages, and the archive")
    if not ui.find("Me", timeout=5):
        # A seasonal sheet can cover the home screen.
        ui.back()
    ui.tap("Me")
    ui.tap("Settings")
    ui.require("Manage your Account")
    ui.screenshot("settings")
    # The unpatched app says NOT SUBSCRIBED for a free account.
    subscriber = ui.find("NYT GAMES SUBSCRIBER", timeout=2)
    ui.check("Games subscriber", subscriber, "Settings doesn't say NYT GAMES SUBSCRIBER")
