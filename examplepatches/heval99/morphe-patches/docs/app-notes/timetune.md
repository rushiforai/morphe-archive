# TimeTune

`com.gmail.jmartindev.timetune`, `COMPATIBILITY_TIMETUNE`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-28 against com.gmail.jmartindev.timetune 5.6.3 (versionCode 584, APKPure
single APK, no native libs; signer CN=Joaquin Martin, C=ES, cert SHA-256 e7d2d2ab...4e87).
Kotlin app, readable app packages, Play Billing (the old com.android.billingclient library),
Firebase Analytics, no ad SDK. Premium is cached in the billing preferences:
"PREF_PREMIUM_SUBS" for the premium_subs subscription and "PREF_DIALOG" for the legacy
one-time purchase (SKU dialog_title). One static getter per flag feeds the public premium
check (5.6.3: Lug$a->a(Context) ORs b() and c()), and the whole app (schedule, backup,
calendar, widgets, settings) calls it. Enable Premium returns true from the subscription
getter (Lug$a->c(Context), anchored on the PREF_PREMIUM_SUBS string); the billing client and
the preference writes stay intact. Local only: Google Play account features are untouched.

## Until 25 December 2026, from inside the entry

2026-12-15: Disable telemetry added on 5.6.3: Firebase Analytics switches only (forceFirebaseManifestSwitches; no
Crashlytics, Sessions, Performance or other analytics SDK). TimeTuneSmokeTest, FingerprintProbe
(1 OK-unique), CLI without -f and the full comparison (2 methods changed, manifest and resources unchanged)
verified; runtime NOT_RUN.

2026-12-20 (5.6.3, no target change): new Disable nags: the PREF_SHOW_SUPPORT_ANNOUNCEMENT writer (anchored
on PREF_SUPPORT_ANNOUNCEMENT_SHOWN + PREF_RATE_APP + putBoolean) returns early, and the flag's reads in the
schedule menu (heart overflow icon, "Settings" with a heart) and the settings screen (support dialog) are
forced false, so an already-set flag is ignored too. Smoke test, real matcher (new fingerprints OK-unique)
and CLI apply without -f (bundle a9be8723) and a stock-vs-patched comparison pass.
Emulator, flag seeded true: stock shows the heart and "Settings" with a heart, patched shows neither.

## Newer notes

**2026-12-26.** Description texts corrected (patch interaction audit), no code change.
