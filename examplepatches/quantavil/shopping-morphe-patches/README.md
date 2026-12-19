<div align="center">

# Shopping Morphe Patches

**Rank search results by number of ratings, in the shopping apps that don't let you.**

<a href="#supported-apps"><img src="assets/amazon.png" width="72" alt="Amazon India"></a>&nbsp;&nbsp;
<a href="#supported-apps"><img src="assets/flipkart.png" width="72" alt="Flipkart"></a>&nbsp;&nbsp;
<a href="#supported-apps"><img src="assets/myntra.jpg" width="72" alt="Myntra"></a>&nbsp;&nbsp;
<a href="#supported-apps"><img src="assets/meesho.jpg" width="72" alt="Meesho"></a>&nbsp;&nbsp;
<a href="#supported-apps"><img src="assets/pricehistory.png" width="72" alt="Price History"></a>

[![Add to Morphe](add-to-morphe.svg)](https://morphe.software/add-source?github=quantavil/shopping-morphe-patches)

[![Release](https://img.shields.io/github/v/release/quantavil/shopping-morphe-patches?style=flat-square)](https://github.com/quantavil/shopping-morphe-patches/releases/latest)
[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-blue?style=flat-square)](LICENSE)

</div>

---

## Supported apps

| | App | Package | Version |
|---|---|---|---|
| <img src="assets/amazon.png" width="32" alt=""> | **Amazon India** | `in.amazon.mShop.android.shopping` | 32.20.2.300 |
| <img src="assets/flipkart.png" width="32" alt=""> | **Flipkart** | `com.flipkart.android` | 9.16 |
| <img src="assets/myntra.jpg" width="32" alt=""> | **Myntra** | `com.myntra.android` | 4.2611.16 |
| <img src="assets/meesho.jpg" width="32" alt=""> | **Meesho** | `com.meesho.supply` | 30.3 |
| <img src="assets/pricehistory.png" width="32" alt=""> | **Price History** | `in.pricehistory.app` | 20.4.0 |

Amazon Shopping (global) is not supported. Price History only gets **Block analytics and tracking** and **Bypass Play license check** (without it the patched copy shows "Something went wrong"). Every app ships as split APKs: patch from an `.xapk`, or let Morphe Manager merge them.

## Patches

| Patch | Amazon India | Flipkart | Myntra | Meesho | Price History | What it does |
|---|---|---|---|---|---|---|
| **Sort by number of ratings** | ✅ | ✅ | ✅ | ✅ | — | *Most rated*, *Top rated*, and *Best rated* (Bayesian average; unrated last), **4★+ filter**, **Hide ads**, **remembered search filters** (all four shopping apps), cross-page **Ranked / Saved** lists (JSON export & **Load more**), **BYOK AI chat** (Gemini / OpenRouter), and **Price History** / **Product Tools** buttons. |
| **Block analytics and tracking** | ✅ | ✅ | ✅ | ✅ | ✅ | Removes ad-ID, AdServices, and install-referrer permissions, disables AdMob start-up and measurement components, and disables Firebase Analytics, Crashlytics, Performance, AppsFlyer, Facebook App Events, and Amazon APS/Nexus metrics. |
| **Bypass Play license check** | — | — | — | — | ✅ | Bypasses the Google Play `pairip` license check that blocks side-loaded copies with "Something went wrong". |
| **Install alongside original** | ✅ | ✅ | ✅ | ✅ | ✅ | Sideloads as a separate copy (`<package>.morphe`) with an optional `Add "Morphe" to app name` toggle so your original app stays untouched. |

## Using it

On listing screens a draggable round button sits at the bottom-right (position is remembered, with a dot when search filters are active). Tap it for the menu:

| Row | What it does |
|---|---|
| **4★+ only** | Hides products rated below 4.0. |
| **Hide ads** | Drops sponsored cards and ad carousels. |
| **Filters · N** | Inspect, remove individual values or groups, clear, and reload remembered search filters in place. |
| **Ranked list · N** | Opens the cross-page Ranked sheet. |
| **Saved list · M** | Opens your Saved shortlist. |
| **Settings** | API key, model, and response style. |

On a product page the button becomes a trend line: tap for price history, hold for Product Tools.

Pages are sorted as they arrive. Sheets close with Back, dragging down, or tapping outside; they stay above the keyboard at any height.

- **Flipkart, Myntra, Meesho:** keeps up to 3,000 products across pages and resets after 20 minutes without a new listing. While a sort is on, Meesho requests 100 items per page and Myntra 60.
- **Amazon India:** collects products per search query, shows the top 300, and can **Load 5 pages** using the page's own session. Filters applied in Amazon's own sheet (its `rh` URL state) are remembered per search query and re-applied on the next search for that query.

Price History opens in the Price History Android app (`in.pricehistory.app`); without it, the link is copied and the matching `pricehistoryapp.com` page opens.

The patch also adds **Most rated** / **Top rated** (and **Best rated** on Amazon) to each app's own Sort menu: Amazon *Filters → Sort by*, Flipkart *Sort & Filter → Sort*, Myntra and Meesho *Sort* sheet. Picking another sort turns ours off. If Flipkart's cached Filters page hides the new entries after an update, clear the app's data.

## Install

1. Open **Morphe Manager** → **Settings → Patch sources** and add `https://github.com/quantavil/shopping-morphe-patches` (or tap the badge above).
2. Select the app, enable **Sort by number of ratings** (and optionally **Block analytics and tracking**), and patch from its `.xapk`.

### Optional patches

- **Block analytics and tracking** (all 5 apps): removes advertising-ID, AdServices, and install-referrer permissions, disables the AdMob start-up provider and measurement components, sets third-party SDK manifest flags off, and turns reporting methods of Firebase Analytics, Crashlytics, AppsFlyer, Facebook App Events, and Amazon APS/Nexus metrics into no-ops. Shopping, sign-in, payments, and push notifications are untouched.
- **Install alongside original** (off by default): renames the package (`<package>.morphe`), launcher label (`<App> Morphe`), authorities, permissions, and font provider references. Don't combine with Morphe's built-in "Clone app" patch; push notifications and signature-locked sign-ins (like Google Sign-In) may not work in the renamed copy.

## How it works

| App | Mechanism |
|---|---|
| **Amazon India** | `onPageFinished` / `onFragmentPostShown` injects `AmazonSortScript` into the WebView to sort/filter DOM cards and render the UI; `AmazonFilters` (via the `MorpheTools` bridge) remembers/applies the page's `rh` filter state and opens the shared `FilterPanel`. |
| **Flipkart** | Hooks the mapi Gson converter, `NetworkCaller` callbacks, MAPI/React-MultiWidget `fetchPageData`, and `MultiWidgetContentProvider.query`; `SortByRatingsHelper` rewrites ATLAS `slots` and `FlipkartSortMenu` remembers/applies `p[]=facets.*` filters. |
| **Myntra** | Hooks `LayoutEngineModule`, `APIRequest`, `MYNJSNavigator`, and `BlobModule`; `MyntraListing` rewrites `PRODUCT_TILE` / `PRODUCT_TILE_V2` payloads and `MyntraSortMenu` remembers/applies `f=` filters. |
| **Meesho** | Hooks Retrofit's `MoshiResponseBodyConverter`, `OkHttpClient.newCall`, and `CatalogsRequestBody`; `MeeshoListing` rewrites search/catalog responses and `MeeshoFilters` remembers/applies `selected_filters`. |

Flipkart, Myntra, and Meesho share one programmatic Android view layer (`SortOverlay`, `FilterPanel`, `FilterMemory`, `RankedPanel`, `SettingsSheet`, `PdpToolsSheet`, `OverlayTheme`, `ImageLoader`, `PriceHistory`, `ProductPage`, `Ranker`, `SavedStore`, `AiSettings`, `AiClient`) with zero bundled resources. Amazon's WebView UI reuses the same `FilterPanel` / `FilterMemory` layer through the `MorpheTools` bridge.

## Build

```bash
# JDK 17+, Android SDK, and a GitHub token with read:packages
export ANDROID_HOME=~/Android/Sdk GITHUB_ACTOR=<user> GITHUB_TOKEN=$(gh auth token)
./gradlew :extensions:extension:testDebugUnitTest
./gradlew patches:build
```

See **[DEVELOPMENT.md](DEVELOPMENT.md)** for patching, device verification, debugging, and release steps.

## License

[GNU General Public License v3.0](LICENSE). App names and logos belong to their respective owners and are used only to identify supported targets.
