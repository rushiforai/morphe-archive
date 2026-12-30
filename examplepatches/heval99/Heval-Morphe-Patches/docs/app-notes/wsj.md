# The Wall Street Journal

`wsj.reader_sp`, `COMPATIBILITY_WSJ`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Current verified target: see `targets` below and its dated update notes. The notes up to
2026-10-25 are history.
History: added 2026-10-14 from a user request (ads only: subscribers see ads too, and the paywall
is decided server-side, so it is out of scope). Verified then against wsj.reader_sp 6.43.0.33886
(versionCode 643003886, universal APK, signer CN=Wall Street Journal Digital Network, no
packer or PairIP). Disable ads anchors on kept class names and method shape only, never on
the hashed Compose / value-class suffixes: every SectionAdPlacementStrategy implementation
returns no ad indices (section, markets, For You, Magazine feeds), ArticleAdPlacementStrategy's
(II)Z answers false (inline article ads), AdManagerAdViewStore only ever publishes Unit so
any other slot (stock quote page) composes nothing and never requests, AdPaddingDefaults'
vertical padding is 0, UACModule keeps its empty ad title lambda (its static setter is a
no-op, so no "ADVERTISEMENT" caption over the emptied quote-page slot; found by emulator
run 2026-10-14), the native-ads-in-sections/articles and Ozone flags are false,
DJMobileAds.initialize plus every MobileAds static void are no-ops (rule 9), GMA
BaseAdView / AdManagerAdView / AdLoader loads are no-ops, and video pre-rolls are gone
(VideoPlayerAdsHandler returns a null IMA ad tag and loader, MediaItem.Builder drops ad
configurations). Megaphone podcast ads are server-side and not covered. WsjSmokeTest
asserts every hook.

Emulator 2026-10-14 (corrected 2026-10-19; an earlier line here said "not yet run on an
emulator"): per commit 7e83ebb the patched app showed no ads, ad skeletons or gaps and did
not crash, and that run found the quote page's "ADVERTISEMENT" caption fixed above. The
screens it opened are not recorded, except the stock quote page; video pre-rolls are not
recorded as checked.

2026-10-25: updated to version 15.11.0.42207 (versionCode 700042207; APKPure universal APK,
same signer). Section ads were reworked: SectionAdPlacementStrategy is now a class behind
com.dowjones.advertisement.SectionAdPlacementStrategyContract, fed by a remote placement
registry, so step 1 now empties every contract implementation's getAdSlotConfigList(I, Z,
SectionAdPlacementModel) (SectionAdViewmodel is its only caller). Two new ad surfaces are
covered: live coverage (LiveCoveragePlacementStrategy's only (I)Z, shouldInsertAdBeforeCard,
answers false) and the Discover vertical video feed (every store to DiscoverScreenViewModel's
only int field, the DiscoverAds ad frequency read by onFeedData, stores 0, so no
DiscoverVideoInterstitialAd page is inserted; its AdLoader load is also a no-op). Steps 2-8
anchors are unchanged. WsjSmokeTest asserts every hook; CLI (no -f) changes exactly the 38
hooked methods and nothing else (injected instruction counts match the snippets).

Emulator 2026-10-25 (15.11, signed out, consent declined): stock shows "ADVERTISEMENT" slots
on Home, Markets and a quote page; patched shows none and no gaps; the Media vertical video
feed (10 videos) had no ad page or pre-roll in either build; no crash. Articles and live
coverage were not reached (paywall without an account), so steps 2 and 9 are bytecode-only.

2026-12-20 (15.15.0): added Hide prediction markets, Disable rating prompts (Airship rate-app action), Disable
nags (Braze pop-ups, campaign bar, welcome tour) and Incognito reading (opt-in, experimental: the related-articles
request drops the Cxense id; Piano requests are unchanged). WsjSmokeTest PASS; FingerprintProbe 23/23 OK-unique;
CLI without -f + full comparison (10 methods). Runtime stock vs patched: launch, rotation, background, no crash
(nags and prediction markets not reached without an account).

## Until 25 December 2026, from inside the entry

2026-10-29: updated to 15.12.0.42675 (versionCode 700042675, arm64-v8a, same signer).
Disable ads applies unchanged: smoke test green and CLI without -f applied it.

2026-11-12: updated to 15.13.0.44249 (versionCode 710044249, arm64, same signer). The
patch has no Fingerprint objects, so WsjSmokeTest and a CLI run (no -f) are the evidence;
bytecode only. Step 1 needed a fix: SectionAdPlacementStrategyContract.getAdSlotConfigList
gained a leading String sectionId, so it is now matched by its (I, Z, model) tail.

2026-12-03: updated to version 15.14.0.44975 (versionCode 710044975, Play, same signer). Disable ads has no
Fingerprint objects and every step is mandatory and loud; only Urban Airship (push) was upgraded, no new ad SDK.
Smoke test and CLI without -f verified (17 classes, 38 changed methods, all intended ad targets); runtime not run.

2026-12-15: added Disable telemetry on the same 15.14.0.44975 APK. Each SDK is started by a Hilt-provided
com.dowjones.consent.component.*Component through ConsentCompliance.initialize(granted); the patch makes the
13 analytics/crash reporters behind the Adobe, AppsFlyer, Comscore, Heartbeat, Parsely, Permutive (3),
Snowplow and Firebase Analytics/Crashlytics/Performance/Indexing components take granted = false (first
instruction of each reporter's only initialize(Z)V, anchored by kept class + name + (Z)V), so they follow
the app's own "declined" path. The components stay stock: Comscore and Permutive pass the same boolean on to
ConsentManager.updateConsentValue. AppsFlyer has no start outside its reporter (the session-ready listener
and the start coroutine check the same flag). Firebase's manifest switches are also forced off in the
bytecode (analytics, Crashlytics, Sessions, Performance). Not touched: Airship, OpenWeb, Puzzlr, Statsig,
Braze/Content Cards, the Piano component (it is bound to the paywall repository DjPianoRepository), the ad ID,
Amazon TAM, Megaphone, Ozone. WsjSmokeTest asserts every hook against the stock code; real matcher run;
CLI 2.7.0 without -f applied it; the full comparison shows exactly 18 changed methods (the 13 reporters and the
5 Firebase switches). Runtime NOT_RUN.

2026-12-18: updated to version 15.15.0.46456 (versionCode 710046456, Play, same signer). The Discover feed
moved its ad-page insertion from onFeedData into a new buildFeed method, so step 10 now checks that a view
model method reads the ad frequency and builds the DiscoverFeedItem.Ad pages; the frequency stores still
get 0. Smoke test green, real matcher finds every telemetry fingerprint unique, CLI without -f applied both
patches, and the full comparison changes exactly 56 methods (38 ads, 18 telemetry), all intended.
Runtime NOT_RUN.

## Newer notes
