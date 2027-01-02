from device_ui import Ui

DISABLES_ANALYTICS = True


def run(ui: Ui) -> None:
    ui.skip("games, puzzles, Game Review and themes, which need a game or change the account")
    if ui.find("No, thank you", timeout=4):  # A lesson offer that only shows on some starts.
        ui.tap("No, thank you")
    ui.tap("More")
    ui.require("Settings")
    ui.screenshot("more")
    ui.check("patch settings", ui.find("hyzor's Patches", timeout=3), "the row is missing in More")
    ui.check("no Membership row", not ui.find("Membership", timeout=0), "More shows it")
    ui.tap("hyzor's Patches")
    ui.check("arrows settings", ui.find("Arrows in games", timeout=3), "Arrows in games is missing")
    ui.check("review arrows settings", ui.find("Arrows in reviews", timeout=3), "Arrows in reviews is missing")
    ui.check("coordinates settings", ui.find("All-square coordinates", timeout=3), "All-square coordinates is missing")
    ui.scroll_to("Disable FLAG_SECURE")
    ui.check("flag secure settings", ui.find("Disable FLAG_SECURE", timeout=0), "Disable FLAG_SECURE is missing")
    ui.scroll_to("Prefer IPv4")
    ui.check("prefer IPv4 settings", ui.find("Prefer IPv4", timeout=0), "Prefer IPv4 is missing")
    ui.back()
    ui.tap("Analysis")
    ui.tap("New Analysis")
    ui.require("Starting Position")
    ui.screenshot("analysis")
    # The app may show an evaluation of its own, so look for the engine that the patch adds.
    engine = "libstockfish.so" in ui.device.shell("ps", "-A", "-o", "ARGS")
    ui.check("Stockfish is running", engine, "no libstockfish.so process")
    ui.back()
