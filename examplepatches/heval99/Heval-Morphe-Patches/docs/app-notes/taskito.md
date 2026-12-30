# Taskito

`com.fenchtose.reflog`, `COMPATIBILITY_TASKITO`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-28 against com.fenchtose.reflog 1.3.3 (versionCode 1331, APKPure single
APK, all four ABIs; signer CN=Jay Rambhia, cert SHA-256 5ab41983...6727, the developer's own
key). The package is still named reflog but the app label is Taskito (it was Reflog).
Kotlin app, R8-renamed, Play Billing, Firebase Analytics, no ad SDK (the triage's
"Google Mobile Ads" hits are only the advertising-ID client inside Firebase Measurement).
Premium is local: the server entitlement is cached in SharedPreferences "entitlement"
("premium" plus "sku_<id>") and verified Play orders in "orders"/"order_tokens", and one
Boolean getter answers "premium" for the app - features.purchase.d.d()Z in 1.3.3, the only
method behind purchase-keeper f.d(). Its only caller, features.purchases.g.q(), ORs it into
every feature gate (the t7.e implementation), so a single returnEarly(true) unlocks them all.
Enable Premium hooks that getter; the billing client and the entitlement sync stay intact,
and account-backed features still need a real account.

2026-11-02 (issue #100), 1.3.3: Hide Premium tab. The bottom bar appends a "premium" tab
when purchase-keeper o() ("no entitlement and no orders", which Enable Premium leaves alone)
and the remote "premium_tab" experiment are both true. Anchor: the builder returning the
kept custom View BottomNavigationBar with the "premium" and "base_activity" strings
(base.i.d1() in 1.3.3, "base_activity" is unique to it); the experiment result before the
if-eqz that skips the tab is forced to 0. Smoke test, CLI without -f and decompile checked;
emulator: with "premium_tab":"1" put in the cached Remote Config, stock shows Timeline/Board/
Unplanned/More/Premium and the patched build (same data) the first four, all tabs open.

2026-11-07: updated to 1.3.4 (Play build via gplaydl, versionCode 1340, same CN=Jay Rambhia
signer), all patches apply unchanged; smoke + CLI without -f.

2026-11-12: Enable Premium no longer pins the R8 class name purchase.d; the anchor is now the
no-argument Boolean method reading both the "premium" and "sku_" keys (OK-unique on 1.3.4).
Runtime not run yet; smoke test and CLI run only.

## Until 25 December 2026, from inside the entry

2026-11-18: updated to build 1341 of 1.3.4 (versionCode 1341, same signer).

2026-11-28: updated to 26.11.2 (versionCode 261102, Play build via gplaydl, single base APK,
same CN=Jay Rambhia signer; the Play listing now shows developer "Studio Zeli" and the
version scheme changed to date-style). Real matcher: both fingerprints OK-unique, nothing
re-anchored; smoke test and CLI without -f. Runtime not run.

2026-12-07: updated to 26.12.2 (261202, Play arm64, same signer). 26.12.2 moved the
Premium tab into the tab factory; Hide Premium tab now forces the feature guard false.
TaskitoSmokeTest and CLI without -f verified; runtime NOT_RUN.

2026-12-16: new Disable telemetry on 26.12.2 (same signer): the shared Firebase switches for
Analytics, Crashlytics (R8 arbiter found by its log line) and Sessions; Performance is not
bundled and there is no ad SDK. TaskitoSmokeTest asserts each switch and the stock bodies;
no Fingerprint declarations in this patch (matcher N/A; the 2 OK-unique belong to the other patches), CLI without -f and the full stock-vs-patched comparison (4 methods
changed, manifest and resources unchanged) verified; runtime NOT_RUN.

2026-12-19: updated to version 26.12.3 (versionCode 261203, Play, same signer), no patch code changed.
Smoke test, the matcher (CLI --validate), CLI without -f and the stock-vs-patched comparison pass. Runtime NOT_RUN.

2026-12-23: "Disable nags" (timeline tips, review card and sheet, What's new). Read in the 26.12.3 dex; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

## Newer notes
