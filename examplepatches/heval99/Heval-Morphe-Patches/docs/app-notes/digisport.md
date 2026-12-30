# Digi Sport

`ro.rcsrds.digisport`, `COMPATIBILITY_DIGISPORT`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Added 2026-10-16 against ro.rcsrds.digisport 1.1.15 (versionCode 75, single universal APK;
signer CN=DigiSport, O=RCS&RDS, L=Bucharest, C=RO, SHA-256 014322fe...80c2853). Launcher label
"DigiSport". App code (ro.rcsrds.digisport.*) and its player library (ro.rcsrds.lib.player.*)
are not obfuscated, so every anchor is a readable class + method name with its full signature.
Disable ads: AdMobManager.loadAd hides the container and returns, requestAd / putAd return at
once (the app's only AdRequest / AdView.loadAd); VHSectionAd.bind sets the ad row GONE with
a 0 layout height; UiLivePreroll.getEnable answers false (no live "Reclama" pre-roll);
ArticleApiPayloads.getMVideoPreroll answers "" (no article/VOD pre-roll in GetArticleVod);
ExtensionServiceKt.initImaAds answers null, so media3 plays any item that still carries an
ad tag without ads (PlayerService.onCreate ignores the result; every mImaPreRoll reader
null-checks). MobileAds (never called by the app) and SatiManager (analytics) are untouched.
Disable ads also returns a new empty ArrayList from the four server
"ads" list getters (ApiArticleData/ApiEpgData.getAds, listingArticles.Data.getAdsList,
APIResultsResponseData.getAds), answers false from GetArticleDetailsLiveTab1.adConstraints
(<ad-api> elements), null from GetArticleDetailsWidgets.addAdWidget and returns early from
SyncEpgRepositoryBase.addBanner. Hide betting odds: UIResultsMatch.getBet answers null (the
odds block @id/nas goes GONE). Disable telemetry: manifest Firebase switches (Analytics and
Performance deactivated, Crashlytics off), FirebaseCrashlytics/FirebasePerformance collection
setters forced off, Crashlytics recordException/log/sendUnsentReports, CxenseSdk.pushEvents
and FirebaseAnalytics.logEvent return early; FCM is untouched. Disable update prompts:
MainActivityBase.checkUpdate returns early. Skip ad consent form: GoogleConsentUmp
.loadConsentInfo posts SUCCESS and returns before any UMP call, and
IncludeSettingsUserDataAdsBindingImpl.executeBindings first sets its root (mboundView0) GONE,
hiding the then buttonless "Publicitate" block in Settings / GDPR details. Hide sponsored articles:
listing and widget cards with a non-blank ApiArticle.getSponsored are skipped / become
spacing. Hide promotions: "widgetCross" cards become spacing and get no heading, and
HomeViewModel.getExclusiveVideo returns early. Verified 2026-10-16: DigiSportSmokeTest
(all eight patches); CLI (no -f) applies all eight and changes exactly the 23 hooked
classes plus the three manifest meta-data (the manifest edit re-encodes resources.arsc; no
visible effect); emulator, two cold starts, no crash: the UMP form, the Temu test-ad rows in
the home feed, articles and ProgramTV (no gaps left) and the Settings "Publicitate" block
are gone, an article video plays, and logcat shows "App measurement deactivated via the
manifest" and Performance off. Not seen on the emulator: betting odds (none shown by stock
either), a "Reclama" pre-roll (no ad fill), sponsored / cross-promo cards, the Home
"Exclusive online" bar and a Play update prompt.

Disable live stream ads (2026-10-16, same target): UiLiveDai.getEnable answers false, so
live channels are built from the plain stream (UiLiveStream.getMUrl) instead of the IMA DAI
ssai:// item, and ExtensionServiceKt.updateAdViewForDai returns at once. The plain stream is
only fetched when the channel config carries a livestream URL, so a DAI-only channel would
not play (the patch description says to turn it off then). Smoke- and decompile-verified; the
emulator run passed (no crash) but live playback could not be checked there: LiveTv is
geo-blocked to the DIGI network ("LIVE stream-ul este disponibil doar din reteaua DIGI") for
the stock app too. 2026-11-12: no longer experimental on the owner's word that DIGI-network
users report it works; not confirmed by us, so there is no live-playback run on record.

2026-11-22: updated to 1.1.16 (versionCode 76, Google Play; signer unchanged, 014322fe...).
1.1.16 is R8-obfuscated: app, player and SDK classes (AdMob, Crashlytics, Performance,
Cxense, Play Core, UMP, jsoup, media3, Kotlin) are renamed, merged and partly inlined into
multi-case lambdas, so every 1.1.15 anchor above is gone. The behaviour of all eight patches
is unchanged; the anchors are now kept names, strings and shapes only:
- data-class getters (UiLivePreroll / UiLiveDai enable, the four ad lists, UIResultsMatch
  bet, ApiArticle sponsored, ApiArticleLayout type) by class + return type + the kept field;
- requestAd / putAd as the app's only two (ViewGroup, UIAd)V methods (instance with the
  300/250/320/100/468/60 sizes, static with removeAllViews/addView); VHSectionAd.bind as the
  (UIAd)V with View.post. AdMobManager.loadAd no longer exists (inlined into bind), so its
  old hook and test assertion are replaced by the bind hook;
- getMVideoPreroll is inlined: the field is the one after ", mVideoPreroll=" in
  ArticleApiPayloads' toString, and every outside read becomes "";
- initImaAds / updateAdViewForDai as static PlayerService methods (ImaAdsLoader's 10000 ms
  preload timeout; "media_item_type" + "dai"); addBanner as static (List, UIEpgCacheDay,
  String)V with "ad"; adConstraints inlined: hasAttr("data-slot") is forced false;
  addAdWidget inlined into a lambda that reads the article ad list step 6 already empties,
  so its old step and assertion are replaced by the ad-list ones;
- parseListingArticles / addArticleWidget / widgetTitle cases of merged lambdas found by the
  app strings "1" + "bg", "widgetCross" and "row.widget.title"; each hook first checks the
  lambda's byte case selector (case key read from the switch payload); getSpacing by its
  SectionType.SPACING; getExclusiveVideo inlined into HomeFragment: both UIExclusive count
  reads read 0;
- checkUpdate: MainActivity ()V with Play Core's "requestUpdateInfo(%s)"; loadConsentInfo:
  (Z)V reading STATUS.STARTED + "mConsentInformation", posting SUCCESS through its own
  LiveData field/post method; the include_settings_user_data_ads binding (from
  DataBinderMapperImpl's layout tag) hides its ViewDataBinding root in its constructor
  (mboundView0 is gone);
- telemetry: Crashlytics by "FirebaseCrashlytics component is not present." (the (Z) switch
  with "firebase_crashlytics_collection_enabled", recordException(RuntimeException), the
  Boolean.TRUE sendUnsentReports, the core's timed log(String)); Performance's (Z) switch by
  "Firebase Performance is permanently disabled"; Cxense: pushEvents and putEventsInDatabase
  are inlined, so the store case of a merged Runnable (the only Event[] cast) returns,
  guarded on its case selector; every concrete measurement AIDL logEvent
  (FirebaseAnalytics.logEvent is inlined).
All 28 Fingerprints declared under patches/digisport were run through tools.FingerprintProbe
(the real matcher) on the 1.1.16 APK on 2026-11-22: each matches exactly 1 method
(OK-unique). Not Fingerprints but scans inside the patches, which fail loudly when their
shape is not found: the Crashlytics class members and core log (found from the
getInstance fingerprint's class), the pre-roll field readers, the AppMeasurement logEvent
overloads, the ViewHolder itemView field, the lambda case selector/keys/captures
(LambdaCases.kt) and the consent binding's superclass root view. DigiSportSmokeTest finds
each target in the stock APK the same way, pins the case keys by hand and asserts the
patched bytecode. The stock 1.1.16 manifest has none of the three Firebase meta-data
switches. The Morphe CLI without -f applied all 8 patches on 1.1.16 (31 methods changed,
all mapped to patch steps, the smali of every changed method checked by hand, resources and
manifest clean; no ART verifier was available). Only the emulator run is missing: "Skip ad
consent form" follows the 1.1.15 design (GdprActivity.onResume -> loadConsentInfo(false) ->
observe the status; the 1.1.15 patch also posted SUCCESS at once and passed an emulator
run), but 1.1.16 has not run on a device.

## Until 25 December 2026, from inside the entry

2026-12-23: opt-in "Hide main tabs" (items made invisible in the bottom bar menu). Read in 1.1.16; matcher not needed; smoke test
and CLI apply pass; runtime NOT_RUN.

2026-12-24: updated to version 1.1.17 (versionCode 77, same signer). Smoke test and real matcher pass; CLI
without -f applied the default patches and, in a second run, the opt-in ones too. Stock comparison of the
defaults: 31 methods in 26 classes, plus the Firebase switches in the manifest. Opened on the emulator
without a crash; the patched features were not tried there.

## Newer notes
