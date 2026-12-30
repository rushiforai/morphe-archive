# mail.com

`com.mail.mobile.android.mail`, `COMPATIBILITY_MAILCOM`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Written 2026-10-17 against com.mail.mobile.android.mail 9.18.3 (versionCode
405213, APKMirror bundle merged). Signer CN=Raimund Rix, OU=Mobile & Media Services, O=1&1
Mail & Media GmbH, SHA-256 07ada088...dfbe, the same as on APKMirror. The app classes are not
R8-renamed, but the remote-config models are still found by their toString() output and
the methods by name plus shape (concrete only).
  - Disable ads: AdvertisingIdentityConfig ("AdvertisingIdentityConfig(isId5Enabled=")
    answers false from isAdEnabled, isGoogleInboxAdEnabled, isGoogleBannerEnabled,
    isHtmlBannerEnabled, isEndlessIbaEnabled, isMetaNativeIBAsEnabled,
    isMetaNativeBannerEnabled, isAdsInCustomFoldersEnabled and isId5Enabled (the patch fails
    if one is missing); isUnifiedInboxAdsEnabled is inverted and left alone.
    InterstitialAdConfig.isEnabled ("InterstitialAdConfig(isEnabled=") answers false, and
    AdTracker.send (the (String)V with the "AdTracker: url is null or invalid" and
    "AdTracker failed" logs), which only sends ad pixels, returns at once. The paid ad-free
    state (PayMailManager / BillingAdFreeStateProvider), the News userlevel field and the
    MobileAds statics are not touched. The server's inbox promo cards go away too.
  - Disable telemetry: Tracking2Config.isTracking2Enabled ("Tracking2Config(batchSize=")
    and AppMonConfig.isAppMonEnabled ("AppMonConfig(isAppMonEnabled=") answer false;
    TrackingPermissions(ZZZZZ) ("TrackingPermissions(isBrainTrackingAllowed=") sets Brain,
    Reach (INFOnline) and Trop false at entry, the registers taken from their iput-boolean
    stores (p1..p3 here); SentryAPI.start (the instance (1 arg)V calling SentryAndroid.init;
    the manifest has io.sentry.auto-init=false) returns at once. FCM push is untouched.
  - Disable rating prompts: InAppRatingManager.canRequestInAppReviewFlow()Z (reads the
    clock) answers false; it gates the only Play review request, after a mail is sent.
  - Hide upsells: Swipe2UpsellFeature.isEnabledByConfig (the ()Z returning
    isSwipe2UpsellEnabled) answers false, so swiping ads away no longer opens the upgrade
    sheet. IapUpsellingFeature is not touched: it also gates the Settings "Upgrade" row and
    the drawer's Premium item.

Decompile-checked 2026-10-17 (CLI, no -f: every hook, nothing dropped, ad-free entitlement
and IapUpselling untouched, resources byte-identical). Emulator 2026-10-17, logged out
(stock control): 2 cold starts each, no crash; the start screen and login load. The inbox
ads, promo cards, rating prompt and upsell sheet sit behind a login, so those effects are
verified in bytecode only.

2026-10-25: updated to version 9.19.0 (versionCode 405215; APKPure XAPK merged, same signer);
every patch anchor is unchanged. MailcomSmokeTest needed one fix: 9.19.0 replaced the
IapUpsellingFeature toggle with the per-account suspend check
UpsellFeatureImpl.isIapUpsellEnabled(Account, Continuation), so the test's "left untouched"
check now looks at that method; it passes on patcher 2.0.0.

2026-11-04: updated to version 9.20.2 (versionCode 405218; Play arm64 split bundle merged,
same signer). All four patches apply unchanged: MailcomSmokeTest green and CLI without -f
applied them.

## Until 25 December 2026, from inside the entry

2026-11-18: updated to version 9.21.2 (versionCode 405222, same signer).
Re-anchored: Disable ads (the ad pixel sender is now the suspend CommonTracker.trackCustomUrl, returns Unit),
Disable telemetry (R8 inlined SentryApi.start into MailApplication.onCreate, so CrashTrackingConfig's constructor
forces isCrashTrackingAllowedByUser false), Disable rating prompts (inlined into MailListModuleAdapterImpl.shouldStartInAppFlow)
and Hide upsells (Swipe2UpsellFeature.isEnabledByConfig, found by its "feature.swipe2upsell.enabled" key).
Side effect: every CrashTrackingConfig now reads off, so the About screen's crash-report switch
always shows off and snaps back if turned on. Smoke test (real matcher) green; CLI without -f, all
5 patches Applied; changed sites checked with apkanalyzer; not run on a device.

2026-12-03: updated to version 9.22.1 (versionCode 405224, Play arm64 merged, same signer). All 9 fingerprints OK-unique on the
real matcher; smoke test (fresh) and CLI without -f verified; whole-APK method diff: 17 changed methods (ads 11, rating 1,
upsell 1, telemetry 4), all intended; runtime not run. The ad-free entitlement (Play Billing, not investigated whether it is
also checked server-side) is left alone on purpose.

2026-12-18: updated to 9.23.4 (versionCode 405229, Play arm64 merged, same signer). R8 now renames many app classes,
methods and fields, so four steps were re-anchored without names: Disable rating prompts (the 30 s review gate by its
body: iget-wide, 30000 literal, currentTimeMillis, iput-wide), Hide upsells (the swipe-to-upsell toggle by its preference
key and ()Z shape), Disable telemetry (TrackingPermissions and CrashTrackingConfig fields taken by declaration
position from their toString) and the Disable ads pixel sender (returns the Unit singleton its stock body returns,
because kotlin.Unit itself is renamed in 9.23.4). All 9 fingerprints OK-unique on the real matcher; smoke test (fresh) passed; CLI without
-f applied all 4 patches; whole-APK method diff: 17 changed methods (ads 11, rating 1, upsell 1, telemetry 4), as in
9.22.1; runtime not run.

## Newer notes

2026-12-26 (9.23.4): Hide upsells also keeps the upgrade card out of the mail list: a server card tagged mailUpsell is
not stored, and the campaign service's UpsellPcl gets no message. Sync and storage notices, quota cards and every other
or unknown card stay. A card that is already stored stays until it expires. New opt-in Hide Files (issue #317): the
bottom bar holds E-Mail and Photos/Files only, and HostActivity's "at least two modules" check now answers false, so
the bar goes; the module stays for shared files and links. Unit and smoke tests, CLI apply without -f (defaults and all
opt-ins) and the stock comparison pass. On the emulator it starts without a crash; the rest needs an account and was not
tried.

2026-12-26 (9.23.4), Hide Files and Back, read from the code: the app starts in E-Mail; the open tab lives only in the
saved instance state (HostActivity.CURRENTLY_SELECTED_POSITION), not in a preference. Files can still open from an
intent its module takes (actions info.layer.direct.module.link, SWITCH_TO_ONLINE_STORAGE_TAB and ACTION_DEEPLINK), from
that restored state, and after its consent dialog. There Back walks up
the folders, then to the first section, and then closed the app, so E-Mail was only reachable by starting the app
again. The patch now selects E-Mail at that point, with the same view model call as a tap on the tab. In E-Mail Back
closes the app as before. To check on a device: the tab
switch runs inside the bar's own Compose content, which the app also sets up when it hides the bar for one module.

**2026-12-26.** The promo cards that go away with Disable ads are only those from the ad server; the app's own storage notice stays.
