from device_ui import Ui


def run(ui: Ui) -> None:
    ui.skip("ads, because the unpatched app doesn't show them on every network")
    for button in ("Decline", "CONTINUE", "Not now", "NOT NOW", "Skip rating"):
        if ui.find(button, timeout=3):
            ui.tap(button)
    # The unpatched app asks this on some starts, so not seeing it doesn't prove anything.
    if ui.find("Like the IMDb app?", timeout=3):
        ui.check("no rating prompt", False, "it asks for a rating")
        ui.tap("Dismiss")
    else:
        ui.skip("the rating prompt, which the unpatched app doesn't show on every start either")
    ui.require("#navigation_user_profile")
    ui.screenshot("home")
    ui.check_removed_permissions(
        "com.google.android.gms.permission.AD_ID",
        "android.permission.READ_PHONE_STATE",
        "amazon.permission.COLLECT_METRICS",
    )
