from device_ui import Ui

DISABLES_ANALYTICS = True
# Disable telemetry turns collection off but leaves the permissions in the manifest.
KEEPS_AD_PERMISSIONS = True
# Missing from the unpatched app, even with the one-time purchase. The other sets are free.
PAID_ICON_SETS = ("Paper", "Shadow Squares", "Shadow Circles")


def run(ui: Ui) -> None:
    if ui.find("Let's start!", timeout=3):
        first_run(ui)
    # Shown once when the Play account owns the app.
    if ui.find("Thank you for purchasing the application. Have fun!", timeout=3):
        ui.tap("OK")

    open_drawer(ui)
    ui.screenshot("drawer")
    ui.check("Pro badge", ui.find("#pro_badge"), "the drawer header has no Pro badge")

    ui.tap("Storage analyzer")
    ui.screenshot("storage-analyzer")
    ui.check("storage analyzer opens", ui.find("Internal Memory"), "no Internal Memory card")
    ui.back()

    open_drawer(ui)
    ui.tap("#action_settings")
    ui.tap("Icon set")
    check_icon_sets(ui)


def first_run(ui: Ui) -> None:
    ui.tap("Let's start!")
    ui.tap("SKIP")
    # Granting the access here skips the system settings screen that the button would open.
    ui.device.shell("appops", "set", ui.package, "MANAGE_EXTERNAL_STORAGE", "allow")
    ui.tap("Grant access")
    ui.require("Storage access granted")
    ui.tap("Continue")
    ui.require("You're all set.")
    ui.tap("Continue")


def open_drawer(ui: Ui) -> None:
    if not ui.find("#action_settings", timeout=2):
        ui.tap("#ab_icon")
        ui.require("#action_settings")


def check_icon_sets(ui: Ui) -> None:
    ui.require("Circles")
    missing = [name for name in PAID_ICON_SETS if not ui.find(name, timeout=1)]
    ui.check("paid icon sets listed", not missing, f"missing: {', '.join(missing)}")
    ui.screenshot("icon-sets")
    # Applying a paid set would change the user's setting, and the current one can't be read here.
