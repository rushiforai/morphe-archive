# Bookly

`com.twodoor.bookly`, `COMPATIBILITY_BOOKLY`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Current verified target: see `targets` below (2.4.5). History: first verified 2026-10-27 against com.twodoor.bookly 2.4.2 (versionCode 505, APKPure XAPK merged with
APKEditor; signer CN=Iancu Tudor, OU=TwoDoor, O=TwoDoor, cert SHA-256 abe821f2...2255). Kotlin
app with readable app packages, RevenueCat for the lifetime entitlement (active product id
"chest_of_diamonds_3000") and Superwall for the paywall UI. The billing client's RevenueCat
listener sets SubscriptionManager's StateFlow to Active when that product is active and Free
otherwise; every Pro gate reads that flow. Enable Premium returns true from the entitlement
check and seeds the manager with Active, so both the pre-callback frames and the listener are
Pro. Disable ads and Disable telemetry were added 2026-12-15 (see the dated line below).

2026-12-22: updated to version 2.4.7 (versionCode 511, Play arm64, same signer). The subscription classes moved
to domain/pro/subscription and the lifetime product ids to a (String)Z helper beside the check. New resolver
SubscriptionManager.d(Long) answers Free after a RevenueCat error when no entitlement is stored, so Enable
Premium now makes it answer Active too. BooklySmokeTest PASS, CLI 2.7.0 --validate without -f, full comparison:
20 changed methods. Runtime: stock and patched launch; patched Settings says "Bookly Pro is purchased and
active" online and after a cold start in airplane mode.

## Until 25 December 2026, from inside the entry

2026-11-16: updated to version 2.4.3 (versionCode 507, same signer); smoke test + CLI verified.

2026-11-18: updated to version 2.4.4 (versionCode 508). Source changed from APKPure (v7a-only
build) to Google Play (arm64); same signer.

2026-11-20: updated to version 2.4.5 (versionCode 509, same signer). R8 removed the constructor of SubscriptionState$Active, so Enable Premium now seeds it with Object.<init> like SubscriptionManager.b (do not restore Active.<init>). Smoke test + CLI without -f + whole-APK method diff verified; runtime: cold start matched stock on the emulator but both stalled at the splash screen, so the entitlement effect was not observed.

2026-12-15: added Disable ads and Disable telemetry on 2.4.5 (509, same signer). Ads: the app's own interstitial and rewarded helpers call GMA directly (AppLovin/Meta are only GMA mediation adapters), so every GMA load entry point returns at once (shared GMA_LOAD_HOOKS, SDK names); MobileAds.initialize and the UMP consent flow are left alone. Telemetry: Firebase Analytics/Crashlytics/Sessions switches forced in the bytecode (Crashlytics getter by kept class DataCollectionArbiter + synchronized ()Z shape, the log line is stripped; no Performance SDK) and Superwall's EventsQueue.addIfAllowed answers false (no event upload; triggers unaffected). BooklySmokeTest, FingerprintProbe (3 OK-unique), CLI without -f and the full comparison (17 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.

2026-12-23: opt-in "Hide main tabs" (items made invisible in the three bottom bar menus). Read in 2.4.7; matcher not needed; smoke test
and CLI apply pass; runtime NOT_RUN.

## Newer notes

2026-12-25 (2.4.7): new patch "Skip ad consent form", on by default, separate from Disable ads as in Digi Sport. UMP keeps its
public names. Two forms could open at start, from GoogleAdsConsentManager's check (splash screen and MainActivity):
- UserMessagingPlatform.loadAndShowConsentFormIfRequired now makes the call it makes itself when no form is required
  (onConsentFormDismissed(null)) and returns. Its only caller is that check.
- Users who turned personalised ads off in an older Bookly (LegacyAdPrivacyMigration) could get the privacy options form
  instead. The check now takes its own way out for when that form is not available: ads off, callback. Answering "closed
  without an error" there would have marked that move as done.
The consent check itself still runs: "Privacy options" in the settings is shown only when UMP says it is required, and that
form is loaded by UMP after the check. MobileAds.initialize runs only while canRequestAds() is true, so not without an answer.
Google Analytics and Superwall also read the IABTCF values; those stay as they are before the form is answered.
Read in the dex only; not built, matched or run when this was written.

2026-12-26 (2.4.7, seen on the emulator): the stock app shows the consent form after about 10 seconds, the patched one none in
40, and the start pages go on. The privacy options row was not opened.

**2026-12-26.** Description texts corrected (patch interaction audit), no code change.
