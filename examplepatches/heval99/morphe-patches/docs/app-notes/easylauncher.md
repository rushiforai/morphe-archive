# Easy Homescreen

`easy.launcher`, `COMPATIBILITY_EASYLAUNCHER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-13 against easy.launcher 1.10.28 (versionCode 11028, the owner's APKMirror
bundle merged, 4 ABIs, minSdk 32). Play title "Easy Launcher"; the launcher label
(string/app_name) is "Easy Homescreen". App code is R8-renamed, but the com.eet.* packages,
kept model/worker/service classes, log lines and preference keys anchor every patch:
  - Disable ads: the static (Context)Z gate reading "ads.enabled" + "INSIDE_WALDO" -> false;
    in com.eet.core.ads.consent the "initializeMobileAdsSdk: " (GMA next-gen + CloudX start)
    and "requestConsentInfoUpdate: activity=" (UMP form) methods return at once; in
    com.eet.core.ads.activity the app-open loadAd ("loadAd: new ad wrapper created for key, ")
    returns and showAd ("showAd: failed to show ad, ") only runs its Function0 callback; the
    native cache's "replenishAds: size=" step returns; AdFreeViewModel.isAdsEnabled -> false.
  - Disable telemetry: every concrete logEvent/logException/setUserId/setUserProperties/
    setUserProperty/setCustomKey/dropBreadcrumb/sendScreenshot on all 8 AnalyticsService
    subclasses; AmplitudeAnalyticsService.initializeAmplitude; the Rudderstack constructor's
    write-key length reads 0 (its own "key empty" guard skips init); Singular.init (both
    overloads) -> false; BrazePushService.initialize returns Unit; Firebase
    setCrashCollectionEnabled always passes false; manifest switches for Crashlytics,
    Analytics, ad ID, deferred deep links and Facebook auto-init / advertiser ID. Remote
    Config, FCM, Firebase Installations and com.eet.core.push are untouched.
  - Disable rating prompts: the review observer's onResume ("app_launch_count_for_review" +
    "getDaysSinceInstall: error") returns; the "isUserPrimedForReview -> true" and
    "shouldRequestAppReview -> true" checks -> false.
  - Disable promotions: getEnabled/getActionCardEnabled/getSuggestEnabled of the GetJar and
    SportsPass Banner/Icon/Tile/Search remote configs -> false; CpaOffersActionCardProvider
    .isEnabled -> false; ImePromoHandler.pitchIme returns.
  - Disable default launcher reminder (off by default): in HomeRoleReminderWorker's work
    method the role-held check (the helper method that calls RoleManager.isRoleHeld) reads
    true, so the worker takes its "already held" path.
  - Hide sponsored content (off by default): SponsoredLinksResponse.getData,
    SponsoredSites.getSponsoredSites, SponsoredPostsResponse.getArticles and
    SponsoredLinkSuggestionProvider.getSuggestions return emptyList().
No premium patch: the paywall is dead code in this build. PremiumActivity is abstract with
no subclass and is not in the manifest; the declared PremiumBottomSheetDialog is never
started; BillingViewModel is only registered with Koin and never injected, and
BillingWorker / PurchasesBillingWorker are never enqueued. App Check / Play Integrity and
RootBeer are deliberately not touched. EasyLauncherSmokeTest asserts every hook, and a CLI
decompile (no -f) shows exactly 30 changed classes, none in the push stack. On the emulator
the patched launcher starts with no crash, the ad consent form and the news-feed native ad
are gone, the feed still shows articles with "Hide sponsored content" on, and the app-open
path still opens its destination. Known limit: the Braze SDK still initialises and registers
for push through another path; its event logging is blocked by the AnalyticsService no-ops.

2026-11-07: updated to 1.10.31 (Play arm64 build via gplaydl, versionCode 11031, same signer).
R8 now renames the Kotlin runtime too (Continuation is Leasy/launcher/xo2;, kotlin.Unit is renamed), so
the HomeRoleReminderWorker.doWork, SponsoredLinkSuggestionProvider.getSuggestions and
BrazePushService.initialize fingerprints pin only the Continuation slot's kind ("L"), and Braze's
Unit is found by its "kotlin.Unit" toString (as in Niagara). SportsPass merged its banner, icon,
tile and new folder configs into SportsPassRemoteConfig.SportsPassEntryConfig, which Disable
promotions now forces off. FingerprintProbe: all 20 fingerprints unique; smoke + CLI without -f.
Runtime not run yet; smoke test and CLI run only.

## Until 25 December 2026, from inside the entry

2026-10-29: updated to 1.10.29 (versionCode 11029, arm64-v8a, same Play signer). Amplitude
was removed from the app (no com.amplitude classes, no AmplitudeAnalyticsService), so the
telemetry patch no longer hooks it; the other five patches apply unchanged. Smoke test
green and CLI without -f applied all six.

2026-11-13: updated to 1.10.33 (versionCode 11033, same Play signer). No re-anchor needed:
EasyLauncherSmokeTest green on the new APK and the CLI without -f applied all six patches
(28 changed classes). Spot-disassembled: ads gate returns false, rating prompt gates
return false, promo configs and sponsored getters forced. Runtime not run.

2026-11-27: updated to 1.10.35 (versionCode 11035, same Play signer); smoke test and CLI without -f verified.

2026-12-11: updated to 1.10.36 (versionCode 11036, same Play signer). EasyLauncherSmokeTest 1/0;
CLI 2.1.1 without -f applied all six (output A0E8BECD386D4A57631D41E9C2A682ECC7D260404840657F28EDF313C616DA9C);
independent verification PASS (byte-identical output). Runtime NOT_RUN.

2026-12-15: updated to 1.10.37 (versionCode 11037, same Play signer, goopdl arm64-v8a, sha256 533f9018...0982).
FingerprintProbe 21/21 OK-unique; EasyLauncherSmokeTest 1/0; CLI 2.7.0 without -f applied 6/6; full comparison
78 changed methods = the 78 targets, manifest edits as intended; runtime NOT_RUN.

2026-12-24 (1.10.37): new Larger font sizes, resources only (array/font_scale_override_entries and its values get 1.5 and
1.75; the value is parsed without a limit). Seen on the emulator; long app names wrap inside a word there.

## Newer notes

2026-12-25 (1.10.37): "Hide sponsored content" (opt-in) crashed where sponsored links or news are read. It called
`kotlin.collections.CollectionsKt.emptyList()`, a class R8 renamed in this version, and EasyLauncherSmokeTest expected the
same wrong name, so it passed. Now `java.util.Collections.emptyList()`. Found by the names check in applyPatches; OUTSTANDING: runtime
NOT_RUN (needs a screen that shows sponsored links or news).

2026-12-26 (1.10.37): the emulator showed that "Hide sponsored content" no longer crashes on home, news and search, but the
home screen still had the "Shopping" folder (a SPONSORED page with 13 store links) and search still offered "Shopping". They do
not use the sponsored search models but a module of their own, `com.eet.promos.shopping`: the stores come from
`TilesRepository` (R8-renamed, the only caller of `TilesApi`), the search suggestion from the list of activities with the
`APP_FEATURE` action (`feature_id` "shopping"), and the search card from `ShoppingActionCardProvider`. The patch now also
returns an empty list from both TilesRepository loaders, turns the card off and skips the feature "shopping" in that list.
- The folder is a fixed view in `layout/launcher_workspace`, not a saved item, and stock hides it by itself when there are no
  store logos (also the first moment and offline). So no home layout, database or preference is touched. The app
  drawer's Shopping icon uses the same condition and goes too; the drawer's app list, the news feed and the other
  search suggestions have other sources.
- `ShoppingEntryConfig.enabled` (Remote Config) only decides about the search card, so forcing it off would not hide the folder.
- Left alone: the Shopping activities stay in the manifest, so a deep link with that feature id still opens the page, now
  "Nothing to show here yet". The Deals page (`DealsApi`) has no entry of its own left; it opens only if Remote Config makes it the
  Shopping page.
- With "Hide sponsored content" but without "Disable promotions" the SportsPass folder stays, on the right half as in stock.
- On the emulator (same day): the folder is gone after an update and with fresh data, home search no longer offers Shopping
  (stock does for "sho" and "amazon"), search for apps, the bar, labels and colours are unchanged, the news page opens. An empty
  gap stays beside the SportsPass folder.
