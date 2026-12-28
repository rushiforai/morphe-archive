from device_ui import Ui

DISABLES_ANALYTICS = True


def run(ui: Ui) -> None:
    # Never tap Sync all, because it copies the user's files.
    ui.require("Sync overview")
    ui.tap("Settings")
    ui.require("Permissions")
    ui.screenshot("about")
    premium = ui.find("FolderSync (Premium)", timeout=2)
    ui.check("Premium version", premium, "the About sheet doesn't say Premium")
