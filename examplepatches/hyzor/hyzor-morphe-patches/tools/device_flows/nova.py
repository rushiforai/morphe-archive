import re

from device_ui import Ui

# What "Remove AI and promotions" takes out of the first settings page. The unpatched app shows them until dismissed.
BLOAT = re.compile(r"Nova Agents|Quick Actions|Give Nova a new look|Manage Subscription|Nova AI|Nova Rewards")


def run(ui: Ui) -> None:
    ui.skip("the home screen, which needs Nova as the default launcher")
    ui.skip("telemetry and the removed permissions")
    ui.device.shell("am", "start", "-W", "-n", f"{ui.package}/.preferences.SettingsActivity")
    # The promo cards are at the top, the subscription row is next to the version row at the bottom.
    bloat = []
    for row in ("Home screen", "Gestures & inputs", "Backup & restore", "Select default launcher"):
        ui.scroll_to(row)
        bloat += [node.text for node in ui.screen() if BLOAT.search(node.text)]
    # The version row is right above this one. The unpatched app calls itself Nova Launcher there.
    ui.screenshot("version")
    ui.check("no AI, promo or subscription rows in settings", not bloat, f"found {bloat}")
    prime = [node for node in ui.screen() if re.match(r"Nova Prime \d", node.text)]
    ui.check("version row says Nova Prime", prime, "it doesn't")
