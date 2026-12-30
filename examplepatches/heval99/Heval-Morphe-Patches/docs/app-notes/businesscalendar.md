# Business Calendar 2

`com.appgenix.bizcal`, `COMPATIBILITY_BUSINESSCALENDAR`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-14 against com.appgenix.bizcal 2.55.7 (versionCode 255702): owner-supplied
apkcube bundle, base and every split signed by the developer (CN=Michael Kopplin, O=Mikado
Software, SHA-256 53d3dc3f...) with a Google Play source stamp, merged with APKEditor. Only
distributed as a split bundle, so APKM. No PairIP, LVL or Play Integrity; app code readable.
Disable ads: AdsUtil.showAdsForUser(Context) and showAdsAccordingToFirebase(Context) (the
"ads or Pro" dialog flag) forced false, plus the FairBid backstop in StoreUtil
(initializeMobileAds / preloadInterstitialAd / showInterstitialAd, pinned by their FairBid and
Interstitial calls) and the Facebook AudienceNetworkContentProvider.onCreate.
Disable telemetry: Fyber's crash-handler provider, the two PushNotificationsUtil promo-push
methods, FirebaseAnalytics.logEvent/setUserId/setUserProperty, AppMeasurementSdk.logEvent, the
Crashlytics reporting API plus its collection arbiter (found by its pref key), and the
firebase_analytics_collection_deactivated manifest switch; Firebase init and Remote Config
are left running. Unlock Pro (owner-supplied reference
o0b/morphe-patches): SettingsHelper$ProStatus.getCompleteProStatus / getForceProStatus
forced true, which every ProUtil feature gate reads first; billing is untouched.

Emulator 2026-10-14 (2.55.7, all three patches): no crash, no ads or ads-or-Pro dialog, no Go
Pro drawer item, location autocomplete unlocked, events persist across views/rotation/restart;
Firebase logs "App measurement deactivated via the manifest".
Rule 12, 2026-10-19 (CLI, no -f, default set = Disable ads + Disable telemetry + Unlock Pro,
all Applied; aapt2 dump resources stock vs patched, PUBLIC flags ignored): no entry lost, no
control character or string_0x name. Changes: the literal surrounding quotes go from the
German (de) gopro_simple_review_1..4_quote testimonials and from the hu/sv string_in_quotes
"%1$s" (cosmetic; the Go Pro screen is behind Unlock Pro anyway); 10 date-picker
multipliers (string/circle_radius_multiplier, *_radius_multiplier_*, text_size_multiplier_*,
...) come back as the same text typed as strings instead of floats (getString returns the
same text); dimen go_pro_activity_premium_batch_50_width sw720dp 274.921875dp ->
274.914062dp (float precision); the case-twin ids detail_Lunar_event_times /
detail_lunar_event_times become id_0x7f0a02eb / id_0x7f0a0324 (same IDs; the names appear
in the dex only in the string pool with the other R.id names; not checked further).

2026-10-25: updated to version 2.55.8 (versionCode 255800; APKPure XAPK merged, same signer);
BusinessCalendarSmokeTest passes on patcher 2.0.0; anchors unchanged. The emulator and rule 12
checks above were run on 2.55.7 only.

2026-11-12: updated to version 2.56.0 (versionCode 256001; same signer). All 13 fingerprints
are OK-unique on the real matcher and BusinessCalendarSmokeTest passes; bytecode only.

## Until 25 December 2026, from inside the entry

2026-12-20 (2.56.0, no target change): new Disable rating prompts: StoreUtil.showRateUsDialog()Z (constant
true in the Play build; only caller RateUsDialogFragment.showDialog from MainActivity.onCreate) returns
false. Unlock Pro does not cover it. Smoke test, real matcher (new fingerprints OK-unique) and CLI apply
without -f (bundle a9be8723) and a stock-vs-patched comparison pass.
Emulator: launches without a crash; the prompt is date-gated.

## Newer notes

2026-12-26 (2.56.0): new opt-in Hide What's new: ChangelogUtil.shouldShowChangelog(Context) answers false. Its only
outside caller is MainActivity.onCreate; Settings and Help still open the screen. Unit and smoke tests, CLI apply without
-f (defaults and all opt-ins) and the stock comparison pass. On the emulator an older seen version opens What's new in
stock and the calendar in the patched app; Help & Feedback, Changelog still opens the page.

2026-12-27 (owner): "Hide What's new" is selected in Manager. Only the start-up check answers no; Settings and Help still open the list.
