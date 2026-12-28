from device_ui import Ui

# Settings shows one of these at the top until the app is licensed.
TRIAL_NOTICES = ("Infinite trial", "Your free trial will expire on")


def run(ui: Ui) -> None:
    if ui.find("Welcome to Symfonium", timeout=3):
        first_run(ui)
    ui.require("#navigation_home")
    ui.screenshot("home")

    ui.select("#navigation_settings")
    ui.require("#settings_search_entry")
    ui.screenshot("settings")
    notices = [node.text for node in ui.screen() if node.text.startswith(TRIAL_NOTICES)]
    ui.check("no trial notice", not notices, ", ".join(notices))
    ui.skip("playback, which needs music on the device")


def first_run(ui: Ui) -> None:
    # The next page only enables Finish if the access was granted before it opened.
    ui.device.shell("pm", "grant", ui.package, "android.permission.READ_MEDIA_AUDIO")
    ui.select("On this device")
    ui.select("Finish")
