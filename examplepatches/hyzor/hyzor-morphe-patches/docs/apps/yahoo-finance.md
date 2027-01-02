# Yahoo Finance

*Yahoo Finance — Stocks & News. Package `com.yahoo.mobile.client.android.finance`, target **26.25.1**
(versionCode 1360107857, minSdk 29, Android 10+), the APKMirror APKM (`arm64-v8a`,
480–640 dpi, 10 splits). Sources under `patches/.../yahoofinance/`, extension under
`extensions/yahoofinance/`. Ported from
[semicoloncolonel/mobile-enhancement-patches](https://github.com/semicoloncolonel/mobile-enhancement-patches)
(GPL-3.0, upstream target 26.25.1), re-resolved and changed for this bundle.*

Yahoo Finance is free with an optional Yahoo Finance Plus subscription. None of the patches
unlock Plus: paid features stay locked and still show the paywall when tapped. The app is a
Compose + React Native hybrid over the finance.yahoo.com WebView for articles; R8 renames the
app's own classes and method letters move between releases, so most hooks use package, method
signature or code-shape anchors instead of names.

## How the app decides ads, tracking and sign-in

### Feature flags

The app routes its feature flags through one reader, `com.yahoo.mobile.client.android.finance.config.c`.
`c.a()Z` is the value with any override applied and `c.c()Z` the server value; the flag key is
the string in field `a`. The extension's `FinanceFlags` holds one list per patch, and each patch
prepends the same gate to both getters:

```smali
iget-object v0, p0, L.../config/c;->a:Ljava/lang/String;
invoke-static { v0 }, Ldev/hyzor/extension/yahoofinance/FinanceFlags;-><check>(Ljava/lang/String;)Z
move-result v0
if-eqz v0, :msp_orig
const/4 v0, 0x0
return v0
```

A flag on the patch's list reads as off; every other flag runs the original code.

### Ads

- **Sponsored Moments SDK** — every native ad slot (Home pencil, Markets and quote page
  slots, Key Stats, More News, Inception and React Native slots, Taboola stream ads) asks the
  `com.oath.mobile.ads.sponsoredmoments.fetcher` classes for an ad. R8 renames the fetcher
  classes and their one-letter method names shift between releases, so the hooks find methods
  by package, signature and a check on their code:
  - `a(listener, String, callback)` gets ad error `100` immediately (the SDK's own failed
    Taboola-fetch code), so the slot shows its empty state;
  - the GAM request (waits for `GAM_AD_REQUEST`), the Taboola request (calls the Taboola
    adapter builder), `is-ad-ready` and the ad cache return without doing anything.
- **Ad slot composables** — with the fetch failing, the row/card composables in
  `home/news/compose` (stream ad row and card, GAM slot and its "Sponsored Moments Ad
  placeholder"), `inception/ads/compose`, and `home/ad/compose` (Home pencil) return at entry
  so the empty row and its pulsing placeholder are not drawn. In `home/news/compose` the
  45dp spacer above "Your most actives" is tightened to 12dp when present (best-effort).
- **Quote page ad modules** — `quote/model` modules are found by the `QuoteTabElement` value
  their constructors read: `TOP_CENTER_AD` for the top center slot and `SUMMARY_PENCIL_AD`'s
  superclass for the pencil ad slots. Their row builders (`c(Context, state)`) return null,
  so the modules are never added. In 26.25.1 both extend a shared ad module, patched once.
- **Quote News tab stream** — the stream ad loader (`ads/` class with `(I)` returning
  `ads/model` class) returns the app's own empty result, which Yahoo Finance Plus without ads
  already uses; the Sponsored Moments row calls its `s(FrameLayout, ad view)` with a null ad
  view instead of drawing the placeholder `v(Context, FrameLayout, Pair)`.
- **Video** — `VideoKitAdsConfig.<init>` gets its ads flag cleared; the Verizon video
  player's `SapiMediaItemProviderConfig.isAdsOptOut()` returns true, and
  `getThunderballAdbreaksEndpoint()` / `getThunderballAdsEndpoint()` point at an
  unresolvable `https://video-api.invalid/` host.
- **Article WebView ads** — `ArticleCleanup.hideAds(view, url)` is called at the top of every
  `WebViewClient.onPageFinished(WebView, String)` (found through the WebViewClient subclass
  graph) and injects CSS hiding `[data-testid="ad-container"]`, `.sdaContainer`, `.native-ad`,
  `[id^="sda-"]`, `[id^="ntv-"]`, `[id^="taboola-"]`, `[data-ad-placement]`, `[data-ad-unit]`
  and `[data-ad-region]`, on `yahoo.com` pages only.

### Tracking

`Block Yahoo Finance analytics & tracking` writes the manifest flags Firebase Analytics /
Google Analytics / Facebook / Contentsquare honor, turns the app's own SDK switches off
(`FinanceFlags.ANALYTICS`: `appsFlyerSdk`, `comscoreSdk`, `chartBeatSDK`, `embraceTelemetry`,
`embraceCohortPersona`, `googleAnalytics`, `sgtmLowLatencyForwarding`, `oathAnalytics`), and
stops network sends where the app opens them:

- AppsFlyer's concrete singleton (subclass of `com.appsflyer.AppsFlyerLib`) has every
  `start`/`logEvent` overload no-op'd;
- Adjust and Kochava, if bundled, get their start/event methods no-op'd (same shared layer as
  the other analytics patches);
- every `URL.openConnection()` call site is rewritten to `TrackerBlocker.openConnection(URL)`;
- every `InetAddress.getAllByName(String)` call is rewritten to `TrackerBlocker.lookup(String)`
  (OkHttp is renamed in this build, so the DNS layer catches OkHttp's default DNS);
- `OkHttpClient.<init>(Builder)` gets the OkHttp interceptor only when the app keeps OkHttp's
  public API (the probes skip renamed builds);
- the extension's `TrackerBlocker` rejects the listed analytics/attribution hosts with an
  offline-style error (`IOException` / `UnknownHostException`) so the SDKs drop the event.

Not touched: Yahoo sign-in (Phoenix OAuth), Plaid/Yodlee brokerage linking, Google Play
billing, push delivery, market data and quotes.

### Prompts, pop-ups and Plus upsells

- **Prompts and pop-ups** — rating/feedback requests, announcements, tours and coach marks
  register with the onboarding arbiter `onboarding/arbiter/c`. Its register method (matched by
  its `onboarding/arbiter/b` parameter and the `Map.put` call, because the name changes) now
  drops every step except `FORCE_UPGRADE`, `PRIVACY_TRAPS` and `ATT` (privacy/consent and
  tracking permission). The `FinanceFlags.POPUPS` flags (`ratingDialog`, launch feedback,
  widget prompt, `betaProgramDialog`, `inAppUpdate`, `toolTips`) also read off. The option
  `popUps` gates the whole hook.
- **Plus upsells** — `FinanceFlags.UPSELLS` turns off the AlphaSpace/Plus banners and sheets,
  Stock Picks, account/sidebar/Smart Asset/Portfolio Analytics upsells, the Insights Edge
  card, Coinbase "Trade Now" (`coinbaseTradeNow`), and `premiumPerksHub`. The unflagged
  "Upgrade to Yahoo Finance Premium" account card is a composable in `account/v2/compose`
  matched by signature `(I, I, Androidx/compose/..., Androidx/compose/ui/...,
  Function0)V`; it returns at entry. In articles `ArticleCleanup.hideReferrals` hides links
  to `coinbase.com` and their trading disclosure.

### Default watchlist

On a fresh install the app seeds a default watchlist containing `TSLA`, `AAPL`, `GOOG`, `NVDA`,
`AMZN`, `MSFT` and `META`. The name depends on account state: `default_watchlist_name`
("My List") is used while signed out and `default_watchlist_separation_name` ("My Watchlist")
after sign-in (or once watchlist separation is enabled). The seed is created from three places,
all with `PREF_HOME_DEFAULT_WATCHLIST_CREATED` tracking whether it has run:

- `home/onboarding/v2/m0` — the v2 onboarding coroutine creates it from the static seed list
  `OnboardingV2ViewModel.g1`.
- `inception/onboarding/j.d` — legacy onboarding creates it on completion, and adds the seed
  symbols to an existing empty watchlist.
- `home/p8` — Home's refresh retries the creation while `PREF_HOME_DEFAULT_WATCHLIST_CREATED`
  is false, fetching the seed symbols through `search/usecase/d` with `$numSymbol = 7`.

`Disable default watchlist` returns `Unit` at the entry of the two onboarding coroutines and
returns an empty list from `search/usecase/d` only when `$numSymbol == 7` (the advanced-chart
caller uses `5`). Home's empty-list guard then skips the creation. User-created watchlists and
adding symbols from a quote page or the add-symbol screen are untouched.

### AI features

`FinanceFlags.AI` reads off the flags behind Yahoo Scout (chat, tab, top nav, search entry,
floating composer, onboarding, transcript, backlog), Ask AI on selected text, Article Dig
Deeper chat, the AI Analyst on quote pages, AI insight cards, and `homeYourBrief` (the
AI-written "Your daily brief" on Home). The top-stories "Your daily brief" sheet that opens
over Home is a separate news surface and still appears.

### Google sign-in and push through Morphe MicroG

Morphe re-signs the APK, so Google Play services rejects it. `GmsCore support` is off by
default (Yahoo also offers its own sign-in). When selected it routes Google Play services to
Morphe MicroG 8.0 or newer (`app.morphe.android.gms`), using the shared `shared/gms/`
pipeline:

- rewrite manifest attributes holding `com.google.android.c2dm` (to
  `app.morphe.android.c2dm`) and the GMS permission names;
- add `<meta-data>` `app.morphe.android.gms.SPOOFED_PACKAGE_NAME`
  (`com.yahoo.mobile.client.android.finance`), `...SPOOFED_PACKAGE_SIGNATURE` (Yahoo's stock
  SHA-1 `bef32362c09f50807e025fad8e1f78a8c34a3805`, read from the stock APK) and
  `app.revanced.MICROG_PACKAGE_NAME` (`app.morphe.android.gms`);
- append `app.morphe.android.gms` to `<queries>`;
- replace Play services strings in dex with their `app.morphe` equivalents (100 const-strings
  on 26.25.1);
- make the Play services availability check (`com.google.android.gms.common.d.b(Context,int)`,
  matched structurally by the unique invalid-signature log string) return `0`;
- force `androidx.credentials` onto its Play services provider:
  `androidx.credentials.k.a` chooses the system Credential Manager when
  `androidx.credentials.p.isAvailableOnDevice()` is true, so that method returns false and
  the library loads `CredentialProviderPlayServicesImpl` from the manifest, which reports
  available because the GMS check returns 0. This bundle's `shared/gms` gained
  `FrameworkCredentialProviderAvailableFingerprint` for this merged-provider library version,
  and the factory/version-check hooks used by the newer Credential Manager libraries are now
  optional;
- force Yahoo's login to run in its own `AuthWebViewActivity` instead of a Chrome Custom Tab:
  `res/values/bools.xml` gets `force_use_web_view=true` and `force_use_custom_tab=false`. Only
  the app WebView intercepts `/phoenix/getgoogleaccount` and runs Credential Manager; a Custom
  Tab hands "Sign in with Google" to the browser's own Google account and never reaches
  MicroG.

Like every patch here, it depends on `spoofCertificateHeaderPatch` because the app ships
Firebase Messaging.

## What the patches change

| Patch | Default | Hook | Effect |
|---|---|---|---|
| Skip ads | on | Sponsored Moments `fetcher/a` error listener; GAM, Taboola, ready and cache fetcher methods; `VideoKitAdsConfig.<init>`; `SapiMediaItemProviderConfig.isAdsOptOut` / `getThunderballAdbreaksEndpoint` / `getThunderballAdsEndpoint`; `VideoKit` ad config; Home/Markets/quote ad composables; quote ad module `c`; stream ad loader; stream row `s`/`v`; `MostActivesHeaderFingerprint` (best effort); `offFlags("adsOff")`; `onArticlePageFinished("hideAds")` | Every ad request fails with error 100, slots return before drawing, quote ad modules return null, video ads opt out and point at an unresolvable host, article WebView ad CSS is injected. |
| Block Yahoo Finance analytics & tracking | on | Manifest meta-data flags; `offFlags("analyticsOff")`; AppsFlyer/Adjust/Kochava; `URL.openConnection()` and `InetAddress.getAllByName()` rewrites; optional OkHttp interceptor (skipped in 26.25.1); `TrackerBlocker` host list | Turns off the SDK switches, no-ops their start methods, and blocks their hosts at the URL and DNS layers (the OkHttp interceptor is skipped when OkHttp's API is renamed). Leaves sign-in, billing, push and quotes alone. |
| Disable AI | on | `offFlags("aiOff")` | Turns off Yahoo Scout, Ask AI, Article Dig Deeper, AI Analyst/insight cards and the AI daily brief card. |
| Hide Plus upsells | on | `offFlags("upsellOff")`; `account/v2/compose` premium card composable; `onArticlePageFinished("hideReferrals")` | Hides Plus banners/sheets/cards and Coinbase referral button/links. Locked features still paywall when tapped. |
| Hide prompts and pop-ups | on, option `popUps` on | `onboarding/arbiter/c` register method; `offFlags("popupOff")` | Drops non-consent prompt steps and turns off rating/feedback/widget/tooltip flags. |
| Disable default watchlist | on | `home/onboarding/v2/m0.invokeSuspend`; `inception/onboarding/j.d`; `search/usecase/d.invokeSuspend` (`$numSymbol == 7`) | Stops the app from creating and seeding the default "My List"/"My Watchlist" on a fresh or empty account. |
| GmsCore support | off | `routePlayServicesToMicroG`; `useCredentialProviderFromPlayServices`; `res/values/bools.xml` `force_use_web_view`/`force_use_custom_tab` | Routes Play services, Google sign-in and FCM push to Morphe MicroG 8 (`app.morphe.android.gms`), and keeps Yahoo's login in the in-app WebView so its Google button reaches Credential Manager/MicroG. |
| Route traffic through a proxy | off, option `proxy` default `socks5://127.0.0.1:9050` | `ProxyRouter.proxySpec`; Application `<init>`/`onCreate` (or first content provider) | Installs a default `ProxySelector` that sends the app's traffic through the chosen SOCKS5/HTTP proxy, including a SOCKS5 username/password if given. WebViews do not use it. Blocked hosts from the tracking patch go to a dead end instead of the proxy. |

## First-run onboarding

Applies to 26.25.1, recorded 2027-01-01 on a clean install on the `Pixel_9_20GB` emulator
(Android 16, API 36, `sdk_gphone64_x86_64`):

1. The app opens on the welcome carousel, **1/3 — "All you need to invest more confidently"**.
   Tap **Get started**.
2. **2/3 — "Access your watchlist anytime, anywhere"** shows **Sign in** and
   **Continue as guest**. Tap **Continue as guest**.
3. **3/3 — "Stay up to date with customized alerts"** shows **Get notifications** and
   **I'll do it later**. Tap **I'll do it later**.
4. The Yahoo cookie consent sheet appears ("Your privacy is important to us"). Tap
   **Reject all**.
5. Home loads with the index strip, Watchlists, search and the Home / News / Markets /
   Community bottom bar. A **Your daily brief** sheet (drag handle at the top) opens over
   Home on a clean start; swipe it down to reach the rest of Home. No sign-in is required.

The tap path and the cookie sheet were walked by `tools/device_flows/yahoofinance.py`; the
flow then checks Home, Markets and Account and the automatic analytics checks.

## Port notes

- Upstream supports 26.22.2 through 26.25.1; this bundle targets only **26.25.1**
  (APKMirror APKM, `arm64-v8a`, 480–640 dpi, 10 splits, minSdk 29). `verify_fingerprints.py`
  pins the exact anchors (`config/c.a/c`, `VideoKitAdsConfig.<init>`, the Sapi config
  getters); the shape-based hooks are covered by `morphe patch --validate`.
- The extension package moved from `semicoloncolonel.mobilestream.extension.*` to
  `dev.hyzor.extension.yahoofinance`: `FinanceFlags`, `ArticleCleanup`, `TrackerBlocker` and
  `ProxyRouter`. `TrackerBlocker` still carries ajstrick81's GPL-3.0 blocklist header and adds
  the Yahoo Finance hosts from upstream.
- Upstream's `GmsCore support` builder offers Clone app, MicroG 7/8 and ReVanced GmsCore
  choices; this bundle uses the shared `routePlayServicesToMicroG` path, which targets Morphe
  MicroG 8 (`app.morphe.android.gms`) only. Upstream's extra `GmsCoreCheck` toast and
  Clone-app option were not ported.
- The ad hooks resolve on 26.25.1 with the upstream shape predicates. The default set makes
  93 of 65,459 classes mutable; adding GmsCore support makes 162, and all eight patches
  164, under the 250-class/2% memory gate. GmsCore support alone moves 100 Play services
  strings.
- `Skip ads` uses `composablesByShape` allowing 2..3 composables for the Home stream ad row
  because 26.25.1 adds the modifier-bearing helper; `methodByShape` checks GAM/Taboola/cache
  by code because their one-letter names share signatures in 26.25.1.
- All eight public patches depend on `spoofCertificateHeaderPatch` (Firebase Messaging is
  present in the manifest).

## Known issues and limits

- **Morphe re-signs the app, and Yahoo can detect it.** Like all finance apps, Yahoo Finance
  runs server-side checks that can notice a re-signed client; use a throwaway account if
  signing in through the patched build is needed. None of the patches touch Yahoo's servers.
- **Yahoo Finance Plus stays locked.** Hide Plus upsells only hides client-side banners, cards
  and referral buttons; it does not unlock paid data or features.
- **The "Your daily brief" top-stories sheet still opens on Home.** It is Yahoo's separate
  news digest sheet, not the AI-written daily brief card; hide it by swiping down.
- **Article WebView cleanup runs only on `yahoo.com` pages.** Other sites opened inside the
  app are not modified.
- **Route traffic through a proxy** only covers the app's Java networking (`ProxySelector`);
  WebViews and natively handled traffic do not use it, and with the default Orbot SOCKS
  address the app has no network until Orbot or another proxy is listening.
- **Disable default watchlist only stops new seeding.** A default watchlist already created on
  the account or in the app's local cache stays; delete it in the app or clear the app's data
  to remove it. The stock app can merge a guest default watchlist into the signed-in account
  when you sign in.
- **GmsCore support is off by default** and only works with Morphe MicroG 8
  (`app.morphe.android.gms`) installed and a Google account added to it. Without MicroG, the
  patched app says no error; Google sign-in simply fails, while Yahoo sign-in still works.
- **Google sign-in uses MicroG's accounts, not Chrome's.** With GmsCore support on, Yahoo's
  login runs in the app WebView and **Sign in with Google** opens Morphe MicroG's account
  picker (the account list in MicroG), not Chrome or the device's Google account. A complete
  Google-token sign-in back into Yahoo Finance was not exercised.
- **Block analytics leaves the manifest ad permissions in place**, as the stock app declares
  them; the flow marks `KEEPS_AD_PERMISSIONS`. The SDK switches and host blocks stop the
  trackers, but the permissions are not removed.
- **OkHttp's public API is renamed in 26.25.1**, so the optional OkHttp interceptor install is
  skipped by the API probes; the blocklist runs at `URL.openConnection()` and
  `InetAddress.getAllByName()` instead.

## Verification

Build: `./gradlew :extensions:yahoofinance:check :patches:buildAndroid` (2027-01-01,
Morphe 2.3.1 plugin / morphe-patcher 2.9.0). Apply: `morphe patch --validate` with the project
key, default set and with `--exclusive` for the off-by-default patches:

- **Default set:** 6 patches applied, 93/65,459 classes mutable, no `ERROR` lines; patched APK
  `.tmp/yahoofinance/26.25.1/out/check-default/patched.apk`.
- **All patches:** 8 patches applied including GmsCore support and proxy, 164/65,459 classes
  mutable, 100 Play services strings moved. `yahoofinance-26.25.1-microg.apk` has 7 patches,
  162/65,459 classes mutable. Its GmsCore hooks verified in smali:
  `androidx.credentials.p.isAvailableOnDevice()` returns false at offset 0 and
  `com.google.android.gms.common.d.b(Context,I)I` returns 0; manifest has the MicroG
  meta-data, `<queries>` package, `app.morphe.android.c2dm` permission/action and the stock
  SHA-1. With **Morphe MicroG 8.0.0 already installed** on the emulator, a cold start logged
  MicroG's GCM register and measurement binds with no crash.
- **Google sign-in on device (2027-01-01, `Pixel_9_20GB`, MicroG 8.0.0):** Account → Sign in
  opened the in-app `AuthWebViewActivity` (not Chrome); tapping **Sign in with Google** reached
  `androidx.credentials.playservices.HiddenActivity` and then Morphe MicroG's
  `AuthSignInActivity` account picker ("Choose an account to continue to Finance", showing the
  account added to MicroG). A completed token exchange back into Yahoo Finance was not run.
- **Default watchlist on a clean guest install (2027-01-01, `Pixel_9_20GB`):** on a fresh
  Android user with `yahoofinance-26.25.1-microg.apk`, the first-run flow (Get started →
  Continue as guest → I'll do it later → Reject all) left Home on **Create your first
  watchlist** and no seeded `MY WATCHLIST`/`My List` watchlist; screenshot
  `.tmp/yahoofinance/26.25.1/screenshots/patched-user10-home-no-default-watchlist.png`.
  Installing the same build over the existing owner user kept its watchlists unchanged.
- **Device:** the flow's Home, Markets and Account visual checks passed on the
  `Pixel_9_20GB` emulator (Android 16, API 36): version, foreground, no crash, Analytics
  manifest flag, no ad rows on Home/Markets, no Premium upsell card on Account. The flow now
  checks the clean guest Home has no seeded default watchlist. The
  `FA: App measurement deactivated via the manifest` logcat line passed on the earlier clean
  install; on the latest `--no-install` run the log line was absent while the manifest flag
  passed.
- **Stock build (manual check, 2027-01-01):** installed the stock splits on the emulator. The
  stock manifest lacks the Analytics deactivation flag, so the automatic Analytics checks fail
  on it. The logged-out Home, Markets and Account screens rendered no ad rows and no
  "Upgrade to Yahoo Finance Premium" card on stock either, so the flow's visual checks also
  pass on stock and are regression checks only; see `docs/BUGS.md`.
- **Not exercised:** a completed Google sign-in (the MicroG account picker was reached, but not
  a token exchange into Yahoo Finance), a paid Plus account, article WebView rendering, video ad
  playback, proxy routing, and a device run of the off-by-default proxy option.
