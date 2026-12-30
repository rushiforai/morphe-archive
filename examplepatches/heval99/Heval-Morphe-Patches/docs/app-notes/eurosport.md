# Eurosport

`com.eurosport`, `COMPATIBILITY_EUROSPORT`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Updated 2026-10-23 to com.eurosport 8.34.1 (versionCode 113929; replaces 8.33.0 /
113758). Signer: v3.1 key rotation; the developer cert CN=Unknown, OU=Eurosport,
O=Eurosport, L=Issy, C=fr (SHA-256 03428013...9a17) signs for SDK 24-32 and the rotated
Google key (CN=Android, SHA-256 cabdcdfd...09a1) for SDK 33+; apksigner verifies the
lineage. 8.34.1 dropped PlayerModel (and its showAds flag), so Disable ads step 3 now nulls
PlayerMediaInfo's adsMetadata instead; every other anchor is unchanged. EurosportSmokeTest
passes on 8.34.1 (2026-10-23). Decompile-checked on 8.34.1 (CLI, no -f): exactly the 37
hooked methods change, the null store sits right before the only adsMetadata write, and
the string values are unchanged. Emulator on 8.34.1 (stock control): no crash; the home
GAM banner and native ad card are gone and an on-demand video plays with no FreeWheel or
doubleclick requests. Not seen: in-app live playback (live cards open HBO Max on the web)
and the partner-promo banner.

Written 2026-10-17 against 8.33.0 (APKMirror bundle merged).
The app is R8-renamed almost everywhere, so its models are found by their toString()
output and the methods by shape; the Storyteller, Teads, Comscore, New Relic, AppsFlyer and
Apptentive SDKs keep their class names. EurosportSmokeTest asserts every hook. On 8.33.0 a
CLI build (no -f) applied all three patches and changed the 13 hooked classes; a dexdump of
the SdkConfig, PlayerModel, Settings, StorytellerEventTrackingOptions and setModules hooks
matched, and the string values were unchanged after the manifest edit (aapt2 diff of every
string, plurals and array entry, rule 12).
Limitation: ads inserted into live and premium streams (AdSparx SSAI) and video
entitlement / DRM are server-side and not touched.
  - Disable ads: the SdkConfig model ("SdkConfig(sdk=") constructor stores enabled = false
    for GOOGLE_AD and TEADS (matched by the Sdk enum's name()), so the ad view factory makes
    a 0x0 view; the only static (1 arg) AdPlaceholderModel factory ("AdPlaceholderModel(
    content=", in the class with "Unsupported provider: ") answers null; PlayerMediaInfo
    ("PlayerMediaInfo(id=") stores null as adsMetadata (its only final field of the
    "AdsMetadata(id=" type, cross-checked against what toString prints after
    "adsMetadata="), so the player sets up no IMA ads (8.33.0 instead forced PlayerModel's
    showAds false); Storyteller Settings (both constructors) store AdSource.NoAds (the enum
    with NoAds / IntegratingApp / Storyteller); StorytellerClipsAdConfiguration
    getBottomBannerEnabled / getPreRollEnabled answer false; Storyteller.setModules gets an
    empty list (the patch fails if a non-ads StorytellerModule exists; the app registers
    only StorytellerGamModule); the app's TeadsAdPlacementMedia creator (load()V) returns
    at once. MobileAds and MobileAdsInitProvider are not touched.
  - Disable telemetry: SdkConfig stores enabled = false for ADOBE, APPSFLYER, CHARTBEAT,
    PERMUTIVE, MUX and MEDIAMELON (STORYTELLER keeps the server value; both blocks can be
    applied together); com.comscore.Analytics.start(Context) and its static notify*
    methods, NewRelic.start(Context), the AppsFlyerLib subclass's start / logEvent /
    logSession / logAdRevenue and Apptentive register / engage return at once;
    StorytellerEventTrackingOptions(ZZZZZZList) stores false for enableStorytellerTracking,
    enableUserActivityTracking, enableAdTracking and enableFullVideoAnalytics (registers
    taken from the field stores); the manifest gains firebase_analytics_collection_
    deactivated=true, google_analytics_adid_collection_enabled=false and
    firebase_crashlytics_collection_enabled=false. Firebase Messaging, Remote Config and
    Batch are untouched. AppsFlyer deep links may stop.
  - Hide partner promotions (selected since 2026-12-27): the only static (1 arg) WatchBannerUi
    factory ("WatchBannerUi(label=") answers null, which also hides the HBO Max /
    discovery+ links to the event.
Decompile-checked on 8.33.0, 2026-10-17 (CLI, no -f; jadx confirms the SdkConfig blocks
clear the ad/telemetry vendors and never STORYTELLER; the string table is unchanged).
Emulator on 8.33.0, 2026-10-17 (stock control): 2 cold starts, no crash with Comscore/New Relic/Apptentive
stubbed; the home-feed "ADVERTISEMENT" card is gone and the feed closes up; a free clip
plays without pre-roll (stock showed none at that moment either); no
Comscore/NewRelic/Teads/Permutive/Chartbeat/Mux log lines. Not seen on either build:
Storyteller stories (the carousel didn't render) and the discovery+/HBO Max watch banner.

2026-11-12: updated to version 8.35.0 (versionCode 114066; same signer). The five
fingerprints are each unique on the real matcher. The SdkConfig enum lost MUX (the Mux SDK is
gone), so the enum-name guard now tolerates a missing MUX; the block still compares it. New
Relic is also gone (its start step now only runs when the class exists), and
StorytellerEventTrackingOptions gained a seventh flag after the list (the constructor is now
found as ZZZZZZList plus any tail, minus the DefaultConstructorMarker one). The decompile
and emulator checks above were run on 8.33.0 only.

## Until 25 December 2026, from inside the entry

2026-12-13: updated to 8.36.0 (114235, Play split merge, same signer). SdkConfig(sdk, enabled, notAllowedCountries)
became SdkConfigModel(sdk, enabled) (uak, two-argument constructor), still the only source of the per-SDK
Map<Sdk, Boolean>; the kill-switch blocks now use only the two argument registers and end with a nop.
EurosportSmokeTest (all three patches), FingerprintProbe, CLI without -f and a full stock-vs-patched comparison
(36 methods changed, all intended; manifest adds only the three telemetry meta-data) verified; runtime NOT_RUN.

2026-12-23: "Disable update prompts" (the optional store dialog only; the blocking one stays) and the opt-in "Hide main tabs"
(the bar's loop skips Watch, Results or Sports by enum name). Anchors read in the 8.36.0 dex; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

## Newer notes
