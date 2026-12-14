# Patch candidates - save for later

Shortlist of apps worth patching next, re-checked 2026-10-06 against the 926-package /
215-bundle community aggregate (`community_coverage.json`, rebuilt from
morphe-patches.software's `data/bundles.json`). None of the open candidates below are
on `docs/patch-blocklist.md`. Community coverage is informational only (owner decision
2026-10-07): an app covered by another bundle is still fair game.

Before starting one, follow the normal workflow in `AGENTS.md`: download the latest APK,
triage for PairIP/shields/server-side gates, find a stable anchor, then patch + smoke
test + decompile-verify.

## Tier 1 - ads only, easiest wins (GMA/AppLovin init+load kills)

| App | Package | Latest seen | Notes |
|---|---|---|---|
| Shazam | `com.shazam.android` | 16.62.1 | **Shipped 2026-10-05** - "Disable telemetry" (FirebaseAnalytics.logEvent + public Crashlytics surface). **2026-10-11** - "Open in Morphe YouTube apps" (issue #48: remaps the YouTube / YT Music "Open in" rows to the Morphe packages, falling back to stock; first extension module `extensions/shazam`). No ad SDK, billing or shields in the dex; no premium gate (free app). **2026-11-29** - "Open in Morphe YouTube apps" package options accept a package repeated on several lines (#48) |
| Simple Radio | `com.streema.simpleradio` | 6.2.0 | **Shipped 2026-09-29** - "Enable Premium" (local `iab_premium` pref gate + `isPremium()`) and "Disable ads" (GMA init + MAX interstitial load/show) |
| WiFi Analyzer | `com.farproc.wifi.analyzer` | 3.11.2 | **Dropped by the owner 2026-11-12 (quality focus)** (shipped 2026-09-29) - "Disable ads" (single `Settings` show-ad gate on the `next_show_ad_time_millisec` pref) |
| SoundHound | `com.melodis.midomiMusicIdentifier.freemium` | 10.5.8 | **Shipped 2026-10-07** - "Disable ads" (GMA init + startPreload, every load/loadAd/loadAds on banner/native/interstitial/rewarded/app-open/Ad Manager classes, Meta AN init). NOTE the package: the earlier `com.melodis.soundhound.android` guess does not exist. Premium (Play Billing, obfuscated) parked |
| Dictionary.com | `com.dictionary` | 12.1.3 | **Parked 2026-10-07, needs deep dive.** Package/version verified against the APK (677). No IAP surface in app code (the billingclient bytes come from AppsFlyer's SDK). Ads are the problem: R8 stripped/inlined the GMA lite wrappers - only `MobileAds` + `nativead.NativeAd` remain public; banner/native/interstitial load through an R8-renamed Amazon-APS pipeline (Q4.d slots, P5.i/M5 flows, Q5.b placement enum with `/1027916/ANDROID_*` GAM units) and the readable `com.dictionary.foundation.ads.AdInitializer` bootstrap only covers the startup path, not the on-demand composable path (Q6.v). Candidate anchors for a future attempt: AdInitializer.b(Context) preamble, P5.i.b(Q5.a), GMA ClientApi located by its creator strings |
| Moon+ Reader | `com.flyersoft.moonreader` | 10.7 | **Shipped 2026-10-06** - "Disable ads" (MrAd.disableAds() forced true; the only app class touching the ad SDK) |
| 433 | `com.football433` | 2.3.548 | **Shipped 2026-10-17 (local, pending push)** - "Disable ads" (every google_mobile_ads plugin load reports a no-fill failure, so the ad slots collapse; the rewarded wallpaper download goes ahead without an ad, the app's own fallback when the ad fails to load; decompile- and emulator-verified against stock) and "Disable telemetry" (experimental: Sentry manifest switch, UXCam start blocked, Airship analytics off, Branch attribution NONE; Segment and the app's own collector are not covered). Flutter app, versionCode 868. APKMirror has no listing; the APK is from APKPure (XAPK) and carries the Play source stamp <br>**Updated 2026-12-13 to 2.3.674** (new design, not yet run on the emulator): R8 inlined the plugin's ad loads, the UXCam start handler and both Branch attribution readers into their onMethodCall handlers, so Disable ads now fails every public GMA SDK load entry point with NO_FILL through its own callback (shared `failGmaSdkLoads`; AdLoader returns silently, unused here), UXCam answers its verification listener with the SDK's own failure reply, and Branch's attribution argument is forced to NONE at both reads. Smoke, probe, CLI without -f and full comparison verified; runtime NOT_RUN. |

## Tier 2 - ads + local Pro/Premium

| App | Package | Latest seen | Notes |
|---|---|---|---|
| Pi Music Player | `com.Project100Pi.themusicplayer` | 3.2.0.0 | **Shipped 2026-09-29** - "Enable Premium" (static flag + 5-list in R8 holder; a()/b() forced, temp-ad-free resetter neutered, flag seeded in clinit) and "Disable ads" (GMA init/loads + MAX interstitial load/show) |
| TuneIn Radio | `tunein.player` | 42.5 | **Blocked 2026-10-05** - full PairIP shield; see blocklist |
| Podcast Republic | `com.podcast.podcasts` | 9.17.0 | **Shipped 2026-10-05** - "Disable ads" (GMA init/loads, MAX load/show, Meta AN + InMobi init). No premium gate: ad-free is Firebase invite state only |
| Castbox | `fm.castbox.audiobook.radio.podcast` | 11.26.1 | **Shipped 2026-10-05** - "Disable ads" (GMA init/loads, MAX load/show, Meta AN + InMobi init). No premium gate: vip lists are server-synced, purchases RSA-verified |
| Smart AudioBook Player | `ak.alizandro.smartaudiobookplayer` | 11.8.2 | Full-version unlock is a single local `Billings$LicenseType` getter (two other bundles force it). Known caveat: re-signing breaks Google sign-in. Package corrected 2026-10-07 (was `a.a.smartplayer.app`). **Next to attempt** |
| Cube ACR | `com.catalinagroup.callrecorder` | 2.4.281 | Local Play Billing purchase state + rewarded-video premium timers; ~7 methods on obfuscated classes. Package corrected 2026-10-07 (was `com.cubil.msgs.callrecorder`) |
| Today Weather | `mobi.lockdown.weather` | 2.5.0 | Ads + premium upgrade; local purchase flags. Re-signing breaks the Google Maps key (needs a resource step). Package corrected 2026-10-07 (was `com.todayweather.dev`) |
| Alarm Clock Xtreme | `com.alarmclock.xtreme.free`? | ? | Ads + PRO via Play Billing; not covered by any bundle. Package from secondary sources only - verify before starting |
| Radio Garden | `com.jonathanpuckey.radiogarden`? | ? | Fits the Simple Radio / Podcast Republic cluster; IAP removes marketing messages. Package from secondary sources only (`radio.garden` looks wrong) - verify before starting |
| UEFA Champions League app | `com.uefa.ucl` | ? | Football-adjacent (Sofascore/FotMob/Livescore cluster); needs a triage for ad SDK vs sponsor content. Uncovered 2026-10-06 |
| The Guardian | `com.guardian` | 6.238.23405 | **Shipped 2026-10-16** (pending push) - "Disable ads" (GMA load short-circuit, ShouldLoadAds false), "Disable article limit" (no meter request, offline wall becomes None; the free sign-in gate is kept), "Disable telemetry" (SDK manager gate off, Ophan uploader, Firebase Analytics/Crashlytics, push received-beacon, FA manifest flag). Stable 6.238.23405 (versionCode 23405). Decompile-verified; emulator-verified for stability, consent and telemetry log lines. Ads and the article limit are bytecode-only, because the emulator gets no ads and no meter wall |
| TV Smarters Player Expert | `app.expert.player` | 11.6.3 | **Delisted 2026-12-01** - reported delisted from Google Play by the owner; the update scout's Play lookup also returned "App not found". Verified target stays 11.6.3 (versionCode 318, Play app signing key; the last Play arm64 build we fetched, 2026-11-20). No new versions from Play. APKPure only offers an armeabi-v7a bundle (not acceptable: arm64 is the primary ABI), so future updates need another arm64 source or a user-supplied APK. Existing patches and `base.apk` are kept as they are |

## Tier 3 - simple Pro unlocks

| App | Package | Latest seen | Notes |
|---|---|---|---|
| Device Info HW | `ru.andr7e.deviceinfohw` | 5.27.1 | **Blocked 2026-09-29** - no Pro boolean exists in this build; see blocklist |
| Xplore File Manager | `com.lonelycatgames.Xplore` | 4.49.10 | **Blocked 2026-10-10** - PairIP VM + native tamper check; see blocklist |
| DartCounter | `com.dartcounter.mobile` | 9.7.5 | **Blocked 2026-10-11** - PairIP VM + native tamper check; Ultimate entitlement is server-side; see blocklist |
| spacedesk | `ph.spacedesk.beta` | 2.1.38 | **Blocked 2026-10-11** - free licence has the same features as paid; paid tier is a commercial business licence, and forcing it would spoof one to the PC driver (owner decision); see blocklist |

## Also covered by other bundles (informational, not a blocker)

MacroDroid (3 bundles), Pocket Casts, Hevy, CapCut, InShot, VN Video Editor, PicsArt,
Photomath, MX Player (`.ad`), AccuWeather, Alarmy, Strong, Lifesum, ReadEra, Automate,
Poweramp, Twitch (6 bundles), Stremio.

Checked 2026-10-07 against the 926-package rebuild:
- Flud (`com.delphicoder.flud`, not the earlier `com.delphic.flud` guess) - Morning
  Entree ("Flud Ad-Free & Bypasses"), rushiranpise and shaun-the-sheep ("Remove Ads")
- CX File Explorer (`com.cxinventor.file.explorer`) - hxreborn/morphe-patches
  ("Unlock premium" + themes)

Moved from the blocklist on 2026-10-07 (checked against the 777-package aggregate,
September 2026): SD Maid SE (`eu.darken.sdmse`), Poweramp, Solid Explorer, Podcast
Addict, Windy, Hermit, Calimoto, Nova Launcher, Sleep as Android, MiXplorer.

## Not suggested (checked, rejected or deferred)

- myTuner Radio (`com.mytuner.mobile`), Forza Football (`se.footballaddicts.livescore`), The Free
  Dictionary (`com.tfd.mobile.TfdSearch`) - not on APKMirror; try APKPure/Aptoide first.
- Squid (`com.steadfastinnovation.android.projectpapyrus`) - premium validated server-side.
- Root Explorer (`com.speedsoftware.rootexplorer`), Titanium Backup
  (`com.keramidas.TitaniumBackup`), Torque (`org.prowl.torquefree`), Symfonium
  (`com.symfonion.symfonium`) - paid/trial apps; works like Tasker but it is straight
  piracy. Only on explicit request.
- Online games on the target device (Jawaker Tarneeb, Racify, UEFA Eurofantasy, Sorare)
  - online-server games: training/economy state is server-authoritative (the same wall
  the UFM 27 mod hit; see `apks/games/UFM 27/MODDING-NOTES.md`). Skip the whole category.
  Sorare was checked on its own merits 2026-11-23: it is a Trusted Web Activity shell, see the blocklist.
- ElevenLabs Reader (`io.elevenlabs.readerapp`) - **Ignored 2026-12-04**: no ad SDK, premium and TTS credits are server-side, telemetry-only apart from a post-session paywall nag; see blocklist.
- Readest (`com.bilingify.readest`) - **Ignored 2026-12-04**: premium is server-side, telemetry-only (posthog-js); no APK downloaded; see blocklist.

## Queued by owner (2026-10-11)

Triaged 2026-10-12; status per row.

| App | Package | Notes |
|---|---|---|
| AZ Screen Recorder | `com.hecorat.screenrecorder.free` | **Blocked 2026-10-12** - full PairIP still ships on 6.9.9 (VMRunner, libpairipcore.so); see blocklist |
| Spark Mail | `com.readdle.spark` | **Blocked 2026-10-12** - Premium/Plus/Pro are server-side (Readdle backend returns BillingInfo); see blocklist |
| BlueMail | `me.bluemail.mail` | **Shipped 2026-10-12** - "Disable ads" (2.2.408; ads via react-native-google-mobile-ads). Premium/ad-free entitlement is server-side and not patched. Not runtime-tested (ARM-only libs, extractNativeLibs=false; stock also fails on the x86_64 emulator) |
| PDF Reader | `pdf.pdfreader.viewer.editor.free` | **Pending 2026-10-12** - only APK found is an unverified Aptoide 2.1.6 (Play shows 2.1.5), signed by a self-signed "Jx Clarynx" cert that does not match the Play developer ("QR Code Scanner."). APKMirror and APKPure do not carry it. **2026-10-14: confirmed adware repack** (same signer and injected launcher-activity payload as the fake Futbin "27.5"); quarantined, never use it. Waiting for the genuine Play build from the owner's phone |
| SmartWOD Timer | `net.smartwod.timer` | **Shipped 2026-10-12** - "Enable Premium" (RNIapModule.getAvailableItemsByType @ReactMethod hooked via `extensions/smartwod` to report lifetime (Premium+) and ad-free as owned; premium is decided in JS from react-native-iap results checking only productId) and "Disable ads" (1.46.9). Runtime-verified on a Play-certified emulator (Premium+ / Lifetime, no ads). **2026-11-27: 1.48.1 deferred, stays on 1.47.1; see blocklist.** **2026-11-29: Play listing now 1.48.2; still deferred, stays on 1.47.1.** **Superseded 2026-12-03: 1.48.3 ships "Disable ads" (RN module surface) + "Disable telemetry" only; "Enable Premium" and the `extensions/smartwod` extension were removed (RevenueCat replaced react-native-iap; that investigation was stopped by the safety filter and not completed); see blocklist.** |

## Queued by owner (2026-11-26)

| App | Package | Notes |
|---|---|---|
| Microsoft Teams | `com.microsoft.teams` | **Sign-in PASS 2026-11-26.** Re-signed stock 1416/1.0.0.2026203802 (versionCode 2026203825, test key `CN=Teams Test`) on `morphe-test` (API 35, ARM translation) with the four prior-art edits (`CodeValidationTask.isApplicable` false, `RxJavaPlugins.shouldUseOneAuth`/`shouldUseOneAuthSDM` false, `PublicClientApplicationConfiguration.verifyRedirectUriWithAppSignature` return-void) logged in with the owner's university account, no crash. Without the edits the re-signed build died at OneAuth startup (`ErrorCode=2200`). No ad SDK and no client-side premium (Teams Premium is server-side); telemetry is native 1DS/Aria in `libSkyLib`/`libOneAuth`, with App Center/Firebase bundled but not started. Next: port the required bypass plus the prior-art privacy switches (read receipts, quiet-hours presence) and decide on a telemetry patch. |
| AdGuard | `com.adguard.android` | **Shipped 2026-11-28** - "Enable Premium" on 4.16.1 (versionCode 42421001, official CDN APK; signer `bdcc3c69...2db7`; not on Google Play). PlusManager is the only license source: `getPaidLicense()` returns a lifetime Family PaidLicense and the cached/set/fetch/promo paths are forced to it; `activateLicenseKey` is skipped when present. No ad SDK and no third-party telemetry SDK classes found. Smoke-tested, CLI without -f, decompiled; runtime NOT_RUN. **Added 2026-12-06 (issue #221)**: the Android TV build of the same version (versionCode `42421002`, same package and signer) is a second target. It is a separate R8 run (PlusManager `LE0/b`, PaidLicense `LH0/g$n`) - every AdGuard fingerprint reports OK-unique on it, but it has no `activateLicenseKey`, and the patch's optional step used `methodOrNull`, which throws on patcher 2.3.0 when nothing matches (the reporter's `PatchException`). That step is now resolved by shape and skipped when absent. `AdGuardTvSmokeTest` and a CLI run without -f on the TV APK; both builds decompiled. Runtime NOT_RUN (no TV device or AVD). **Lead 2026-12-13 (issue #221)**: the TV "update filters" dialog reports `filtersUpdateInfo=Error` on the patched build. Static analysis of 4.16.1 TV shows that the ad-filter request (native FLM `Configuration`: package name, versionName, locale, fixed filters.adtidy.org URLs) carries no licence data, and the per-filter errors (`UpdateResult.filters_errors`) are dropped without logging, so the patch is not shown to be the cause. Candidate: "Disable update check", i.e. the `"application"` update module (`checkupdate.html`, registered next to `"filters-with-locales"`). Anchors are not settled or probed in either build. **Built 2026-12-13 (4.16.2, unreleased)**: "Disable update check". The update-check task (phone `i/d$k.invoke`) is the only reader of the cached checkupdate answer and the only builder of UpdateInfo.Available; a `goto` at its entry lands on its own UpToDate tail, so no request is made and the Update button and update notification never appear (the APK download starts only from the Update button, which needs an Available result). Anchored on the UpdateInfo toString literals (TV has a second unrelated "UpToDate" toString, filtered by superclass). Smoke (phone + TV), FingerprintProbe, CLI 2.7.0 without -f, full comparison and semantic review pass on both builds (TV = the agrd.io CDN rebuild); runtime NOT_RUN. |
| CamScanner | `com.intsig.camscanner` | **Shipped 2026-11-28** - five patches on 7.29.6.2611250000 (versionCode 72961, merged Play split set; signer CN=IntSig, cert `7fb4c4f7...ea23f`): Disable ads (the four interceptor bridges), Enable Premium (AccountPreference vip/status/expiry plus VipUtil; account_state and KEY_SYNC are no longer forced because forcing them made a signed-out app show "The login information has expired" ~7 s after launch on the emulator, stock re-signed did not; cloud credits and server conversions stay remote), Remove PDF watermark, Hide piracy warning (the internal pirate state is left alone so editing keeps its fallback), Disable telemetry (LogAgent.Init), and GmsCore support (off by default, signInOnly option "Push via Google Play services", no clone; on the emulator "Sign in with Google" opens MicroG RE's account picker). Not verified: completed Google sign-in, MicroG install prompt, FCM through MicroG; email login shows "service temporarily unavailable" on stock too (not a patch issue). Smoke-tested, CLI without -f, decompiled; runtime checked on the local emulator 2026-11-28 (no login-expired prompt, Prestige shown, MicroG picker opens). **Limitation recorded 2026-12-06 (issue #220)**: the camera "Single" screen's document-type row (General / Driver License / ID Card / Passport / Bank Card plus "Make it now") is ABSENT on every re-signed copy, with or without patches - an emulator A/B against a zero-patch re-signed control reproduced it exactly, so no patch removes it. The app computes its authenticity from `AppUtil.o?O()` (`AppUtil.O8`, set from the return of the native `ScannerEngine.initScannerEngine(context, metaData["com.intsig.camscanner.scanner"])`), shows "This CamScanner copy is not genuine" on a re-signed build, and withholds its market/promo surface, of which that row is part. `Hide piracy warning` only silences the dialog. A PackageManager signature spoof would not change the native result. Not attempted: forcing `AppUtil.o?O()` true (the premium patch's comment records that the forced-genuine path then fails the signature check in editing). A Root Mount install keeps the original signature and should keep the row, untested. |
| Wink | `com.meitu.wink` | **Shipped 2026-11-28** - "Disable ads" on 3.21.5 (versionCode 32105, merged Play split set; signer CN=meitu, cert `5fff7312...4652`): every MobileAds static, every GMA/MAX load/show hook and MaxAdView GONE. Premium (AccountSdkLoginSsoCheckBean/AccountVipBean) is server-populated; no third-party telemetry SDK classes found (the Meitu Analytics/TechReporter classes are local diagnostics). Smoke-tested, CLI without -f, decompiled; runtime NOT_RUN. |

## Queued by owner (2026-11-27)

| App | Package | Notes |
|---|---|---|
| Car head-unit Bluetooth music | `com.nwd.bt.music` | **Pending owner decision 2026-11-27** - requested OLED theme. System app signed with the public AOSP test key; theming only; untestable without the head unit |

## Triaged 2026-11-29

Status per row. Shipped rows are committed locally and not yet released.

| App | Package | Latest seen | Notes |
|---|---|---|---|
| Automatic Tag Editor | `com.fillobotto.mp3tagger` | 2.4.7 (809) | **Shipped 2026-11-29** - "Enable Premium", "Disable ads", "Disable telemetry", "Disable nags". Limitation: AcoustID fingerprint matching is server-gated on a real Play purchase token (the developer's Cloudflare worker), so Enable Premium does not unlock it; real fingerprint/pro/adsfree buyers keep it |
| Flat Equalizer - Bass Booster | `com.jazibkhan.equalizer` | 6.3.5.8 (355) | **Shipped 2026-11-29** - "Enable Premium", "Disable ads", "Disable telemetry". No separate "Disable nags": the upgrade prompts only go with Premium |
| Sofascore | `com.sofascore.results` | 26.11.16 (261116002) | **Shipped 2026-11-29** - "Glass navigation bar" (dark mode only, 90%). **Shipped 2026-11-29** - idea batch: "Block promo alerts", more "Hide promo sections" keys, "Hide TV channels", "Hide predictions and challenges", "Skip tips", "Spoiler-free module filter". **Added 2026-12-05 (issue #205)**: "Material You backgrounds" gained a "Dark style" option - "Tinted page" (default: page and toolbar `neutral1_900`, cards and page-selector pills `neutral2_800`, sheets `neutral2_700`) and "Black page" (the first version's mapping). Cards use tone 20, not the requested tone 30, because live red keeps about 3.2:1 contrast instead of 2.2:1. Light mode unchanged. `MaterialYouBackgroundsTest` and `SofascoreSmokeTest` pass; runtime NOT_RUN. **Built 2026-12-13 (26.11.30, unreleased):** "Default match tab" (Heval Controls choice, stock "Normal"; Lineups, Statistics, Commentary or play-by-play, Standings, Matches, Media; skipped for deep links, notifications and restored state, stock fallback when the match lacks the tab) and "Colour-blind palette" (build-time; ratings and good/bad marks moved to a blue/orange scale, minimum deutan/protan/tritan colour distance 22-24 instead of 1.7-12.6, white badge text at WCAG AA 4.5:1 instead of down to 2.1:1). Smoke, probe, CLI apply and emulator check pass (missing-tab fallback: Standings on a Challenger tennis match opens Details; the Compose lineup shows the new palette). Not run: the full stock-vs-patched bytecode comparison; runtime was checked on the local emulator only. Competition prioritisation is native (Pinned Leagues, "Edit and reorder your list"), so not built. **Rejected 2026-12-13:** new box score switch (stock already serves `EventBoxScoreFragmentNew` with ratings via the server flag, so a switch would be a no-op); team calendar view (the app has its own List/Calendar toggle, the flag only sets the default). **Leads, not built:** basketball ratings already show in stock (SR column); baseball win probability needs server data, untested in the MLB off-season; the public API refused direct checks (HTTP 403) |
| Flashscore | `eu.livesport.FlashScore_com` | 26.12.1 (530) | **Built 2026-12-13 (unreleased)** - "Colour-blind palette" (build-time, ported from Sofascore): View ratings `rating_best`/`rating_A`-`E` and `functional_positive`/`negative` move to the same blue/orange scale, and the Compose badges (lineup pitch, player stats) get it through the rating scale constructor, which every server per-sport scale and the built-in fallback pass through (extension `RatingScale` swaps only the stock palette colours). Stock smallest protanopia distance 1.2 (green A vs red E), new 22.4; badge text 4.5:1 or more. "Default match tab" (Heval Controls choice, stock "Normal"; Statistics, Lineups, Commentary, Head-to-head, Standings, Match history): the match navigator's own "no tab requested" SUMMARY fallback is replaced by the choice, so deep links and notifications that name a tab are untouched, and a tab the match lacks falls back to Summary through the app's own mapping. Smoke, probe, CLI apply and emulator pass (H2H opens on H2H, Statistics on a preview without it opens Summary). Not run: the full stock-vs-patched bytecode comparison; runtime was checked on the local emulator only. **Maybe, not built:** quiet hours for match notifications (handlers found, needs a time-window setting and runtime check); compact list rows (only the legacy list reads the row-height dimen). **Rejected:** tab hide/reorder (tab list built in an R8-merged class, fragile); statistics reordering (server-ordered groups, low value). Native already: start tab, My Leagues ordering, notification types, display prefs |
| FotMob | `com.mobilefootie.wc2010` | 245.18750.20261204 (18750) | **Built 2026-12-13 (unreleased)** - "Colour-blind palette" (build-time): ratings are coloured in code and by theme attributes, not plain colour resources; the Compose `FotMobRatingColors` constructor gets the shared scale as packed colour literals (text white, good MIDDLE_HIGH, bad WORST, ok MIDDLE_LOW, POTM BEST) and the View theme attributes `ratingBad/Ok/GoodColor`, `playerOfMatchColor`, `textColorRating` (day and night) point to new colours. Smoke, probe, CLI apply and emulator pass. Not run: the full stock-vs-patched bytecode comparison; runtime was checked on the local emulator only. Leads, not built: match screen initial-tab extra (possible "Default match tab" port), league ordering comparator, notification channels. **Shipped 2026-11-29** - idea batch: "Disable update prompts", "Hide promo cards", "Hide social and advertising rows", "Disable live match notification", "Open articles in browser"; additional patches "Hide betting content", "Disable telemetry", "Disable ads", "Hide cookie banners". Not built: Team of the Week hiding (the remote-config key only selects a tab version), Pass map (client constant is false; needs a live payload check), Predictor weekly reminder (user opt-in), app-start prompts (not found), match insights (a server config can still show them) |
| Oto Music | `com.piyush.music` | 5.1.8 (280050108) | **Parked 2026-11-29** - APK kept. No ads or analytics SDK and no protection; the only surface is Play Billing premium (`otoMusicPremium`). Next: check whether the entitlement is client-side (where `otoMusicPremium` is read, and whether a server check feeds it); a client-side gate qualifies under the premium rule |
| Glassify | `com.mahmoudzadah.glassifywidgets` | 1.6.1 (316) | **Parked 2026-11-29** - APK kept. Google Mobile Ads and Firebase; the names `isPro`, `isPremium`, `pro_is_subscriber` and `ad_free_pass`. PairIP licence wrapper classes are present, but no `libpairipcore.so` or `VMRunner`. Next: check whether the wrapper gates the app, starting from the readers of those four names |
| Brave speed dial with bookmark folders (GitHub issue #201) | `com.brave.browser` | 1.100.59 | **Parked 2026-11-29**, waiting for the owner's go-ahead. Static evidence says feasible: hook `BraveNewTabPageLayout.onFinishInflate` and wrap the site-section view, which is re-parented into the NTP RecyclerView. Bookmark and favicon bridges need shape-resolved trampolines. The standard folder getters are not shape-unique, so the user picks the start folder. Framework views only. MVP estimated at 2-3 agent days |
| Brave fullscreen browsing (GitHub issue #237) | `com.brave.browser` | 1.101.63 | **Built 2026-12-13 (unreleased)**: opt-in "Keep toolbar visible". TabBrowserControlsConstraintsHelper.getConstraints (`k5j.a()I`, found from its update method: kept `cc.input.OffsetTag` / `BrowserControlsOffsetTagModifications` plus the `J.N.VIIOOZ` JNI call) maps BOTH (hide on scroll) to SHOWN before its return; HIDDEN (HTML5 video fullscreen) passes through. The raw constraints supplier still reaches Chromium's ConstraintsChecker (`rn4`), which only schedules toolbar snapshots, so stock capture behaviour is unchanged. Smoke, FingerprintProbe, CLI without -f, full comparison and semantic review pass; runtime NOT_RUN. **Owner approved 2026-12-13, not built**: full fullscreen mode (BOTH to HIDDEN at the same sink while Chromium's own SHOWN reasons win, immersive system bars, two-finger swipe-down reveal, Brave menu toggle; needs an extension and an emulator check). |

## Recommended first batch

Shazam + Simple Radio + Device Info HW + Pi Music Player: two trivial ad kills and two
local pro gates, all verified available on APKMirror.

## Status (2026-09-19)

Tier 1 progress, all checked against the latest APKMirror builds:

| App | Status |
|---|---|
| Textra SMS | **Dropped by the owner 2026-11-12 (quality focus)** (shipped; last verified 4.87) - "Enable Pro" (license pref class located structurally; l() -> true, k() -> false); see blocklist |
| jetAudio | **Shipped** - "Enable Pro" (purchase info class located by its inline literal; leaf getters -> true) |
| Unified Remote | **Dropped by the owner 2026-11-12 (quality focus)** (shipped; last verified 3.25.1) - "Enable Pro" (forced the local `License.Status` check; RevenueCat only feeds the paywall UI) |
| AZ Screen Recorder | **Blocked** - full PairIP (`SignatureCheck`, `VMRunner`, `VmDecryptor`); see patch-blocklist |
| ACR Phone | Parked - readable billing prefs bridge but the premium computation is obfuscated and a periodic purchase-refresh worker can overwrite cached state |
| Car Scanner ELM OBD2 | Parked - fully obfuscated app code, no RevenueCat; billing path not located yet |
| JuiceSSH | Parked - purchases stored in an ORMLite `purchase` table, premium gate in obfuscated code |
| Business Calendar 2 | **Patched 2026-10-11** - "Disable ads" (readable app code; `AdsUtil.showAdsForUser(Context)` gates the mediation SDK start and interstitials). Pro untouched |

## Requested by users (v1.14.0-dev.5 release, 2026-10-14)

From user comments on the v1.14.0-dev.5 release.
In queue order. Verdicts are first impressions; nothing has been triaged yet.

**Bug report (fix first)**

| App | Package | Notes |
|---|---|---|
| AiScore | `com.onesports.score` | **Bug, 3 reports:** goal alerts never arrive on the patched app, even with every notification permission granted (FotMob works for the same users). Likely Firebase push rejecting the re-signed app, as with 365Scores/Sofascore (fixed there with Spoof signature / GmsCore support) |

**App requests**

| # | App | Package | Requested | Notes |
|---|---|---|---|---|
| 1 | Brevent | `me.piebridge.brevent` | Unlock all features / premium | Most upvoted request (7); owner replied "i will try" |
| 2 | WeMuslim (Athan & Qibla) | `com.fyxtech.muslim` | Ads + analytics, premium, hide Premium tab and upgrade banners | **Triaged 2026-10-14 (3.5.0, vc 141, APKMirror, developer signer CN=athan O=yalla):** premium is server-side (membership comes from the server over protobuf; purchases confirmed server-side). Ads-only is possible but large: Pangle, AppLovin MAX, Unity, GMA, Meta AN, Amazon behind obfuscated gating. No Premium bottom tab in 3.5.0 (nav: Home, Prayer, Discover, Messages, Me); upgrade banners are anchorable by layout id. **Blocked 2026-10-14** on 3.5.4 (vc 149): ads/telemetry/banner patches built and green (smoke + CLI) but the native `libagora-ey.so` JNI_OnLoad rejects re-signed builds (runtime-tested, differential control); see blocklist. Parked on `wip/wemuslim`. |
| 3 | Interval Timer | `cc.dreamspark.intervaltimer` | Remove ads ("ads mess with the UI") | **Shipped 2026-10-14 (2.3.30)** - Disable ads + Disable telemetry; emulator: no ads or gaps, workouts run |
| 4 | Camera (Ocean Galaxy, "Timemark") | `com.oceangalaxy.camera.new` | Not specified | **Blocked 2026-10-14** (v10.0.270) - SecNeo packer plus libInnoSecure native protection |
| 5 | Tennis app ("TNNS Live") | `com.tennisrn` | Not specified | **Not now (2026-10-14, 8.4.1)** - React Native; ad-free decided in JS from RevenueCat (server); blocking ads would mean ~12 ad networks |
| 6 | VesselFinder | `com.astrapaging.vff` | Not specified | **In progress 2026-10-14 (6.7.8)** - ads-only (Capacitor AdvertPlugin + GMA); premium is server-side (account roles); PairIP licence check only |
| 7 | Textpand | unknown | Not specified | Find the package first |
| 8 | Moneycontrol | `com.divum.MoneyControl` | Not specified | **In progress 2026-10-14 (14.6.2)** - ads-only; Pro content and entitlements are server-side; bundles Akamai bot protection (runtime check needed) |
| 9 | A Better Routeplanner | `com.iternio.abrpapp` | Not specified | **Server-side (2026-10-14, 7.1.8)** - no ads; purchases verified server-side; premium data is server-backed |
| 10 | The Wall Street Journal (+ NYT, Washington Post, Financial Times, Guardian) | `wsj.reader_sp`, ... | Paywall / ads | Subscriptions are server-side; ad removal at most |
| 11 | Ultimate Guitar, WiFi Map Pro, The Pioneer | various | Not specified | **2026-10-14:** Ultimate Guitar blocked (full PairIP VM); WiFi Map blocked (DexProtector) and premium via Adapty server-side; The Pioneer (`de.gstmb.podcasts`) server-side (RevenueCat membership, no ads) |
| 12 | Backdrops | `com.backdrops.wallpapers` | Newer patch | Already in another Morphe bundle, and wallpapers update regardless; low priority |
| 13 | X-VPN | unknown | Premium | **Skipped 2026-10-14** (owner decision) |
| 14 | Twitch | `tv.twitch.android.app` | Remove ads | **Skipped 2026-10-14** (owner decision; ads are mostly server-inserted, Xtra covers it) |
| 15 | Cronometer | `com.cronometer.android` | Not specified | Already on the blocklist (APKMirror 403, likely server-side) |
| 16 | UniTV | not on Google Play | Full version | Off-Play IPTV service from a download site; skip |

| 17 | LuckyClick (auto clicker) | `com.peter890331.luckyclick.app` | Remove ads ("really long and unskippable") | **Triaged 2026-10-14 (3.28, vc 68):** **Dropped by the owner 2026-11-12 (quality focus)** (shipped 2026-10-14; last verified 3.28, vc 68) - Disable ads (app's own AD_FREE_PERMANENT flag + GMA backstop) and Disable license check (PairIP licence check only). Emulator: no ads, Start goes straight to capture |
| 18 | Car Scanner ELM OBD2 | `com.ovz.carscanner` | Unlock premium | Already parked (fully obfuscated, billing path not located; see "Also covered" list). Genuine APK in apks/carscanner |
| 19 | Cherrygram (Telegram fork) | github.com/arslan4k1390/Cherrygram | Premium | Open source; "premium" is Telegram Premium, which is server-side. Likely skip |
| 20 | Lovora | unknown | Not specified | Find the package first |
| 21 | VidMate | not on Google Play | Not specified | Off-Play downloader from download sites (repack risk); skip |

**Community note (resolved 2026-10-19):** a Korean user worried about patching KakaoTalk, which handles payments and certificates in Korea (a re-signed build may break Kakao Pay and certificate features). KakaoTalk support was removed on 2026-10-19 (see the blocklist), so no warning is needed.

## Open GitHub issues (2026-10-14)

From [the issue tracker](https://github.com/heval99/Heval-Morphe-Patches/issues). Truecaller (shipped 2026-10-13) has four of the five, so it goes first.

| Issue | App | Type | Notes |
|---|---|---|---|
| [#54](https://github.com/heval99/Heval-Morphe-Patches/issues/54) | Truecaller | Bug | Repeated "your premium expired" notifications, random freezes and crashes; after a clean install, spam calls are still not blocked |
| [#52](https://github.com/heval99/Heval-Morphe-Patches/issues/52) | Truecaller | Bug | Spam Protection falls back from Max to Basic; "Servers can't be reached" toasts; Premium tab stuck loading; Frequently called contacts enabled with its setting hidden (`isFrequentlyCalledVisible` false, per a commenter); **T9 dialer search finds no saved contacts**; unasked contact-UI, fraud-protection and SMS-tab changes. Likely the server treating the patched app as non-premium or modified (shared cause with #54) plus separate client bugs (T9, frequently called) |
| [#53](https://github.com/heval99/Heval-Morphe-Patches/issues/53) | Truecaller | Request | Hide the Blocking, Family invite and Premium tabs; block the tracking that flags the app as modified ("install from Play Store"). Owner replied "Looking into it" |
| [#50](https://github.com/heval99/Heval-Morphe-Patches/issues/50) | Truecaller | Request | **Declined 2026-10-14** - Truecaller hard-codes `content://com.truecaller` and the `com.truecaller.account` type, registration is attested by package, and dialer/call-screening roles have one holder. Replied; our broken GmsCore "Clone" value is being removed for Truecaller |
| [#55](https://github.com/heval99/Heval-Morphe-Patches/issues/55) | BoxBox | Bug | "Neither Disable ads nor Enable Premium works" after a clean install. Matches the 5.4.17 breakage fixed in 71bb868 (dev pre-release v1.14.0-dev.5 and later; emulator-verified); stable v1.13.0 still ships the old patches. Confirm the reporter's bundle and BoxBox versions |
| [#51](https://github.com/heval99/Heval-Morphe-Patches/issues/51) | Duplila - Mirror Screen | Request | **Dropped by the owner 2026-11-12 (quality focus)** (shipped 2026-10-14 (5.1)) - Enable Premium, Disable ads, Disable license check. Not runtime-tested (armeabi-v7a only) |
| [#58](https://github.com/heval99/Heval-Morphe-Patches/issues/58) | Digi Sport (`ro.rcsrds.digisport`, RCS & RDS) | Request | **Patched 2026-10-16** (1.1.15, vc 75; committed locally, not pushed) - "Disable ads", "Disable live stream ads" (no longer experimental since 2026-11-12: the owner reports DIGI-network users confirm live TV plays; we could not check it, live TV is geo-blocked to DIGI), "Hide betting odds", "Disable telemetry", "Disable update prompts", "Skip ad consent form", "Hide sponsored articles", "Hide promotions". Smoke, CLI decompile and emulator pass (no crash; ads, UMP form and Settings block gone; video plays). Not runtime-verified: live playback, odds (stock showed none), pre-roll (no ad fill), sponsored cards. App code is unobfuscated. The reporter's DAI swap (setMediaSourceForDai → setMediaSourceForPreRoll) would break ssai:// live items, so it was not used |
| [#153](https://github.com/heval99/Heval-Morphe-Patches/issues/153) | Truecaller | Bug | **2026-11-29** - "Identify WhatsApp Calls" call-log card hidden by Disable nags: WhatsApp card hidden; fix in next pre-release. Backup section missing reported: Backup visibility is a Truecaller server flag plus Play services availability; no patch link found; waiting for reporter checks |
| #171 | Truecaller | Patch | **2026-11-29** - "Hide subscription offers" (new patch): Patch settings switch hiding the plan purchase buttons and the Upgrade button on Settings > Premium; subscription management stays. Premium tab plan cards not touched (Truecaller's featureHidePlanCardsInPaywall toggle scope unconfirmed). Smoke + CLI without -f + decompile; runtime NOT_RUN (needs phone-verified account) |
| Discussion #200 | Eyecon Caller ID (`com.eyecon.global`) | Candidate | **Shipped 2026-11-29** on 4.2026.11.25.2040 (vc 809): Disable ads, Disable telemetry, Enable Premium (gates checked on the device only), Disable nags. Smoke + CLI without -f + decompile (76 methods, all mapped); runtime NOT_RUN. Server-side and not faked: AI chat (Instabridge AI SDK) and caller-ID/reverse-lookup data. The in-app update prompt is patched by "Disable update prompts" (2026-12-01). The app reports its signing-cert hash to its server when remote config enables it (effect unknown). TikTok Business SDK bundled but never initialised. |
| [#202](https://github.com/heval99/Heval-Morphe-Patches/issues/202) | Yara Kids (`com.yarakids.game_learning_kids`, 44, vc 44) | Request | **Shipped 2026-12-04 (local, pending push)** - "Enable Premium" (forces the one static premium getter true and the two direct reads that bypass it; premium is a local `key_is_subscribed` SharedPreferences flag written only by the Play Billing listener; the locked content is on the device), "Disable ads" (AdMob only: interstitial loader returns at once, banner kept gone; the user-started "watch an ad to unlock" rewarded flow and MobileAds.initialize are left alone because neutering initialize leaves that screen hanging; works without premium), "Disable telemetry" (Firebase Analytics, Crashlytics and Sessions switches forced; messaging left alone; no first-party tracker). Merged Play split set, no native code; category Games (no kids category). Signer: Play App Signing cert `ee24c6d9...e0ed2d` (CN=Android, O=Google Inc.), first-use pinned by owner 2026-12-04, not corroborated against a published developer cert. Verified: real Morphe matcher (`tools.FingerprintProbe`) 4 anchors OK-unique and the subscribed-readers anchor matched exactly the 3 intended; smoke test PASS (fresh); CLI patch without -f; whole-APK stock-vs-patched diff showed exactly the 11 expected methods (2 for Disable ads alone), manifest and resources byte-identical; runtime NOT_RUN (no emulator approved). |

## Policy notes (owner decisions, 2026-11-24)

- **Telemetry-only apps already shipped are grandfathered.** Ekstra Bladet, TV 2 Play, Blockbuster, Nordisk Film+,
  Allente, YouSee Play and Via ship only "Disable telemetry". The 2026-11-13 rule (a telemetry-only app is not
  worth shipping) applies to new apps; these predate it and stay. Do not add new telemetry-only apps.
- **Opt-in patches on stable targets are deliberate.** Some patches are default off although their target is not
  marked experimental (Expert Player "Enable Premium", Firefox "Keep background tabs loaded", Brave's
  experimental-entry patches including "Userscripts", Samsung Keyboard "Stop remote updates" and "Always use
  GIPHY"). They change behaviour or lack runtime evidence, so users opt in. The experimental-on-default rule is
  about experimental targets, not about these.
- **WeMuslim "Fix native encryption"** keeps the values dumped from the app's own native library: the patch cannot
  work without them. They are readable in the stock APK; the test checks the Google API key by shape only.
- **Brave "Userscripts"** has smoke-test and bytecode evidence only; run it on the x86_64 emulator (menu row, click,
  injection, install link) before a stable release.
