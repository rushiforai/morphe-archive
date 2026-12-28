from device_ui import Ui

DISABLES_ANALYTICS = True


def run(ui: Ui) -> None:
    ui.skip("a recording, which would add a session to the user's results")
    ui.tap("Settings")
    ui.tap("Profile")
    ui.tap("Your Subscription")
    ui.screenshot("subscription")
    premium = [node for node in ui.screen() if "with SnoreLab Premium" in node.text]
    ui.check("SnoreLab Premium", premium, "Your Subscription doesn't report Premium")
