from device_ui import Ui

DISABLES_ANALYTICS = True
# Block Yahoo Finance analytics & tracking stops the SDKs but leaves the manifest permissions in
# place, as the stock app declares them.
KEEPS_AD_PERMISSIONS = True


def no_ad_label(ui: Ui) -> bool:
    return not any(ui.find(label, 2) for label in ("AD", "ADVERTISEMENT", "Sponsored"))


def run(ui: Ui) -> None:
    # First-run onboarding: three cards, then the cookie consent sheet.
    onboarded = bool(ui.find("Get started", timeout=3))
    if onboarded:
        ui.tap("Get started")
        ui.tap("Continue as guest")
        for label in ("I’ll do it later", "I'll do it later"):
            if ui.find(label, timeout=2):
                ui.tap(label)
                break
    if ui.find("Reject all", timeout=5):
        ui.tap("Reject all")
    ui.require("Home")

    # On a clean start the daily brief sheet opens over Home; swipe it down.
    if ui.find("Drag handle", timeout=3):
        width, height = ui.display_size()
        x = str(width // 2)
        ui.device.shell(
            "input", "swipe", x, str(int(height * 0.68)), x, str(int(height * 0.97)), "300"
        )
        ui.settle()
    if onboarded:
        ui.check(
            "Disable default watchlist: no seeded watchlist on a clean guest Home",
            ui.find("Create your first watchlist", 3) is not None
            and ui.find("MY WATCHLIST", 2) is None,
            "a default watchlist was seeded on Home",
        )
    ui.screenshot("home")
    ui.check("Skip ads: no ad rows on Home", no_ad_label(ui), "an ad row is shown on Home")

    ui.tap("Markets")
    ui.require("Overview")
    ui.screenshot("markets")
    ui.check("Skip ads: no ad rows on Markets", no_ad_label(ui), "an ad row is shown on Markets")

    ui.tap("Account")
    ui.require("App settings")
    ui.screenshot("account")
    ui.check(
        "Hide Plus upsells: no Premium card on Account",
        not ui.find("Upgrade to Yahoo Finance Premium", 2),
        "the Premium upsell is shown on Account",
    )
    ui.skip("Disable AI: Yahoo Scout and AI entry points, and the AI daily brief card")
    ui.skip("quote pages, article WebView ads and video ads")
    ui.skip("sign-in and GmsCore support")
