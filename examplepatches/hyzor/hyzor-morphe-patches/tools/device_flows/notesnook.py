from device_ui import Ui

STOCK_ACCENT = "#008837"


def run(ui: Ui) -> None:
    ui.skip("Unlock Pro, which only shows after signing in")
    if ui.find("Get started", timeout=3):
        ui.tap("Get started")
        ui.tap("Use offline")
        ui.tap("I understand")
        ui.require("#search-header")
        # The system colors show up after a restart.
        ui.restart()
    ui.require("#search-header")
    ui.screenshot("notes")
    stock = STOCK_ACCENT in ui.device.screen_colors()
    ui.check("system accent color", not stock, f"the stock green {STOCK_ACCENT} is still there")
