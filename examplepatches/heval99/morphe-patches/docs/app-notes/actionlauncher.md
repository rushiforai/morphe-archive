# Action Launcher

`com.actionlauncher.playstore`, `COMPATIBILITY_ACTIONLAUNCHER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Checked 2026-11-13 against com.actionlauncher.playstore 53.0 (versionCode 53000001, Google
Play splits merged; signer cert SHA-256 5f8dbfbe...41a2; Play download). Plus is bought with
Play Billing and decided on-device: the purchase mapping (al3_plus, al_plus_ex,
al3_plus_and_donate_1, the supporter packs) stores one integer purchase code, and a single
() -> boolean answers whether it equals the Plus code 0x10382 (31 feature call sites:
Quickbar, Shutters, covers, extra grids, onboarding and settings). "Enable Premium" forces
that method true. Billing and the purchase flow are untouched.
  - Disable ads: the native ad loads through AdMobAdHandle.d(), the only concrete AdHandle
    and the only caller of MobileAds in the app; it returns at once, so nothing requests an
    ad and no other MobileAds static can throw (rule 9).
  - Disable telemetry: Crashlytics is the only telemetry SDK (the app's logger calls log() and
    recordException(), both no-oped) and the manifest switches stop automatic crash/session
    collection. The aapt2 string diff against stock is empty (33585 string lines, 0 changed).
Smoke-tested and bytecode-verified; NOT run on a device.

## Newer notes

2026-12-26 (53.0): two new patches, both off by default. Unit and smoke tests, CLI apply without -f (defaults and all
opt-ins) and the stock comparison pass. On the emulator the drawer keeps its position (also when Home is pressed inside
it; Home from another app starts at the top, as in stock) and the desktop is locked again after the screen was off.
- Keep app drawer position: every close of the drawer calls AllAppsContainerView.u(true), which empties the search field;
  the field's listener (the only method with "all_apps_search_query") then always scrolls the list to the top. Without
  search results it now jumps over that scroll. A close after a search still ends at the top of the full list. Pressing
  home from another app is not touched. Stock has no setting for it (a leftover note text sits in an unused layout), but
  it already keeps the position when the drawer's search bar is switched off.
- The Quickdrawer needs nothing: only the letter bar scrolls its list, closing does not.
- Lock desktop when screen turns off: the launcher's own SCREEN_OFF receiver calls a new method behind its "back to the home
  screen" step. It runs the app's lock switch only when preference_lock_desktop is saved and false. The app writes that
  key only when the lock is used, so a desktop that was never locked stays open. No new receiver, no extension. Not
  locked: while the launcher is not running, and while a widget or shortcut pick is open (until the next screen off).
  Someone who tried the lock once and gave it up counts as using it.
- Not patched: the "leave a review" pop-up. Its check always answers no (Lcv3;->f), so stock never shows it.
