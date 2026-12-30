# Mango Launcher

`app.pinya.mango`, `COMPATIBILITY_MANGO`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-27 against app.pinya.mango 1.64 (versionCode 64, APKPure XAPK merged with
APKEditor; signer CN=Android, OU=Android, O=Google Inc., cert SHA-256 7959db39...e98d - the Play
app-signing key). Mango Launcher; R8-renamed, Play Billing for the subscription
"mango_pro_yearly" plus the lifetime in-app "mango_pro_lifetime", no ads. The billing client
keeps a Play-Billing-backed state (REAL/FREE/EXPIRED/YEARLY/YEARLY_CANCELED/LIFETIME, cached in
"billing_cached_is_pro") and seeds a StateFlow with "YEARLY, YEARLY_CANCELED or LIFETIME" in its
constructor; every Pro gate reads that flow. Enable Premium loads 1 into that seed. PairIP is
the licence-check wrapper only, so Disable license check returns from checkLicense(Context).

2026-11-09 (issue #145, reported with the 2.2.0 build): Enable Premium unlocked Pro only until
Play Billing answered. The purchase query writes Boolean.valueOf(hasPurchase) into the same
Pro flow, which is false for a user who never bought Pro, so Pro locked again seconds after
start. The patch now also forces that write to Boolean.TRUE (the other writers - the purchase
listener and the cached-Pro loader - only ever store true). Smoke test and a CLI run without -f
checked the forced write in the patched query method; not run on a device.

## Until 25 December 2026, from inside the entry

2026-11-11: updated to 1.67 (versionCode 67): all fingerprints unique on the real matcher; smoke test passed.

2026-11-13: updated to 1.68 (versionCode 68, same signer). Re-anchored Enable Premium
step 1: 1.68 inserts an unrelated iput-boolean between the Set.contains result and the Pro
StateFlow store in the billing client constructor, so the flow field is now found from the
Boolean.valueOf(Z) call that consumes the contains result (not a fixed distance). Smoke
test green, CLI without -f applied both patches (2 changed classes), disassembly shows
the const/4 1 after the contains result, 5 Boolean.TRUE flow writes and checkLicense
starting with return-void. Runtime not run on 1.68.

2026-11-22: updated to 1.70 (versionCode 70, same signer). Re-anchored Enable Premium step 2: the
purchase-query writer now computes Boolean.valueOf before it reads the Pro flow field (1.68 read
the field first), so the writer search looks on both sides of the field read and requires the
valueOf result to still be in the register handed to the flow's (Object, Object)Z setter.
The site must follow the read, its setter receiver must be the register the read loaded, and neither register may be rewritten before the setter.
MangoSmokeTest passes. APK from Play via gplay (1.64 was APKPure); smoke test, CLI 2.1.1 without -f and a 3-method whole-APK diff done; not run on a device.

2026-11-25: updated to 1.71 (versionCode 71, same signer, Play via gplay arm64). No patch code changed (the Enable Premium constructor and writer shapes were not diffed between versions; the smoke test covers them): the billing client is still found by "billing_cached_is_pro" + "billing_had_pro" (unique in 1.70 and 1.71), LicenseClient.checkLicense unchanged. MangoSmokeTest passes, CLI 2.1.1 without -f applied both patches (2 changed classes); disassembly of the patched APK shows const/4 1 after the Set.contains result, a Boolean.TRUE store after the Boolean.valueOf write into the Pro flow, and checkLicense starting with return-void. Not run on a device.

2026-11-28: updated to 1.72 (72), Play, same signer; string anchors unchanged (FingerprintProbe OK-unique), smoke-tested and CLI without -f; runtime NOT_RUN. R8 renamed the billing class; the patch finds it by the "billing_cached_is_pro" + "billing_had_pro" strings, so no code change.

2026-12-03: updated to version 1.74 (versionCode 74, Play arm64 merged, same signer). R8 renamed the billing class
(ve0 -> dj0); the string anchors are unchanged and the billing-client fingerprint is OK-unique on the real matcher; the
shape-found premium steps and LicenseClient.checkLicense are unchanged. Smoke test (fresh, 2026-12-03) + CLI without -f + whole-APK method diff verified; runtime not run.

2026-12-03: added Disable telemetry (forceFirebaseManifestSwitches: Analytics deactivated flag TRUE + ad id FALSE, Crashlytics
arbiter getter false, Sessions local override FALSE; Performance is not bundled and the helper fails if it appears). Anchors are the
Firebase library keys ("firebase_analytics_collection_deactivated" etc. and the "Crashlytics automatic data collection " log).
No AppsFlyer/Adjust/Sentry; Remote Config, Installations and Play Billing are untouched, so the Pro flow does not depend on it.
MangoSmokeTest asserts the forced reads register-matched (fresh run passed); CLI without -f + whole-APK method diff verified; runtime not run.

2026-12-13: updated to 1.75 (75). Autopilot: smoke test PASS, matcher (CLI --validate) PASS, CLI without -f PASS, stock-vs-patched comparison PASS, semantic review PASS (decompile-verifier); runtime NOT_RUN.

## Newer notes

2026-12-25: updated to 1.79 (79). Smoke test, CLI apply without -f and the stock-vs-patched comparison PASS on 2026-12-26.

2026-12-26 (1.79, emulator): starts and reaches the last setup page, no crash; the patched features were not checked.
