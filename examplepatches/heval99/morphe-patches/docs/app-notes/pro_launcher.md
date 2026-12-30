# Pro Launcher

`app.prolauncher`, `COMPATIBILITY_PRO_LAUNCHER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-15 against app.prolauncher "v2.4.2" (versionCode 269, APKPure XAPK
merged with APKEditor, arm64-v8a only). Signer: the Play app-signing key (CN=Android,
O=Google Inc., SHA-256 07fd559f...6da7) with a Play source stamp, so there is no developer
certificate to compare. No licence protection: no PairIP, LVL, Play Integrity or signature
self-check. Enable Premium: isPro is computed from the RevenueCat entitlements
"entitlement_id_pro" / "entitlement_id_pro_lifetime" (or the local 3-day trial) and kept in
two places, each read by its own set of gates: (1) the IS_PRO SharedPreferences boolean,
read through an obfuscated getter `getBoolean("IS_PRO", false) || trial` (~70 call sites:
Interrupt switch, swipe gestures, app categories, the Pro/Pro Membership entries), and (2) the
kept data class app.prolauncher.data.SubscriberInfo (isPro() / component1(), ~13 Compose
readers). The first version forced only (2) and unlocked nothing at runtime. Both now return
true: (1) found by the "IS_PRO" key plus shape (no-arg Z, SharedPreferences.getBoolean),
(2) by the kept class name plus shape. RevenueCat and the stored pref are untouched.

ProLauncherSmokeTest asserts all three methods. 2026-10-15: CLI build (no -f) decompile-
checked (x9.u0.q, isPro, component1 = const/4 1; return); emulator-5554 re-signed stock vs
patched: stock shows the Pro sheet for Interrupt, Swipe left and app categories; patched
toggles Interrupt (3 apps), opens the swipe-gesture choices, adds a category, and the Pro
item / Pro Membership row show the subscriber "Pro Member" sheet. Same after a cold start; no
crashes.

2026-10-25: updated to version v2.4.3 (versionCode 271; APKPure XAPK merged, same signer);
ProLauncherSmokeTest passes on patcher 2.0.0 after one fix. v2.4.3 added a second no-arg Z
reader of "IS_PRO", the "trial just ended" check (trial started, trial over, not Pro, within a
day of the trial end; it drives the once-a-day trial sheet in ComposeMainActivity.onResume),
so the IS_PRO fingerprint matched twice. It now also requires the no-arg Z trial-check call
right after the getBoolean read, which only the Pro getter has; the trial-ended check is left
alone. SubscriberInfo anchors unchanged.

## Until 25 December 2026, from inside the entry

2026-11-25: updated to version v2.4.5 (versionCode 276, Play via gplaydl, same signer); smoke test + CLI verified. The IS_PRO prefs getter class rotated (4 readers, plus a fifth read in MyApp.onCreate that the patch does not touch); the fingerprint still matches once and the three changed methods were disassembled.

2026-12-15: added Disable telemetry (forceFirebaseManifestSwitches: Crashlytics arbiter getter false,
Sessions local override FALSE; no Analytics or Performance in the dex, the helper fails if they appear).
R8 stripped the arbiter log line and inlined its key read into the registrar, so the getter is found
by its own shape (synchronized instance ()Z with the "FirebaseCrashlytics" tag and Log.isLoggable;
its class is R8-merged, so it is never the anchor). ProLauncherSmokeTest asserts both hooks;
FingerprintProbe (3 OK-unique), CLI without -f and the full stock-vs-patched comparison (2 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.

2026-12-19: updated to version v2.4.6 (versionCode 279, Play, same signer), no patch code changed.
Smoke test, the matcher (CLI --validate), CLI without -f and the stock-vs-patched comparison pass. Runtime NOT_RUN.

## Newer notes

2026-12-26 (v2.4.6): new patch "Disable search auto-launch", off by default. Stock has no switch: its help text only offers
pressing space first, each time. One static method handles the results (parameters: view model, int, two booleans, List;
"LAUNCH"): first the part for no result, then the part that opens the only one. The second part now returns at once. Enter
and a tap open apps through another method. Unit and smoke tests, CLI apply without -f (defaults and all opt-ins) and the
stock comparison pass. On the emulator a single result no longer opens by itself, Enter and a tap still open it. As home
screen it sometimes crashes on a cold start, stock too, with the same exception.
