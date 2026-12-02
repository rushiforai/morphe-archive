<p align="center"><img src="patches-bundle.png" alt="Window Shopper" width="128"></p>

# Window Shopper

Morphe patches that declutter shopping apps: browse the products, skip the ads and the upsells.

Supported today: **Meesho** 30.1, 30.0 and 29.9, plus initial **Amazon India** 32.20.2.300 patches.

## Initial Amazon India patches

For `in.amazon.mShop.android.shopping` only (not the international Amazon package):

- Hide identified ads and sponsored products on Amazon shopping web pages, including the app's embedded
  home feed: display/video ad placements, sponsored tiles in mixed recommendation grids, search ads and
  sponsored-brand trays, plus product-page ad banners, sponsored bundles and recommendation widgets.
  Complete ad containers are hidden, including feedback footers and spacing; neighboring organic tiles
  and ordinary brand/video carousels are kept. Lazy-loaded content and late sponsorship metadata are checked.
  Filtering is registered when shopping WebViews are created, before navigation. Search results stay
  concealed only until the initial HTML is classified; dynamic sponsored markers are filtered before
  the next paint, separately from debounced sorting. This requires Android System WebView document-start
  script support. Older providers show an update warning and fall back to post-load filtering.
- **Rating count: High to low** appears in Amazon's search filter pills and Sort options when those
  controls are available, or above the results if the native pill row is absent. Tap it to order loaded products by their product
  rating count, highest first and return to the top of the page. Every tap sorts again; it never
  switches back to Amazon order. Reload the search to restore Amazon order.
  New loaded cards are re-sorted while active after scrolling and page updates pause, without jumping
  back to the top. Ad checks stay immediate and scan changed subtrees instead of the full search on every mutation.
  Counts already read are retained per product while the page is open if Amazon unloads off-screen rating labels.
  Unknown counts stay last, ties retain Amazon order, and unloaded pages are not fetched. Counts come from
  the displayed product rating labels, not seller ratings or average stars; abbreviated counts are approximate.
  English rating/review labels and Indian/Western numeric formats are currently recognized.
- On Amazon Now search, the same switches hide identified sponsored cards and add **Sort** and
  **Quantity** controls alongside Amazon's filter row when present, copying its native chip design.
  The row scrolls horizontally when needed. If Amazon does not show its filters, matching controls
  appear above results instead.
  Sort orders loaded products by displayed current price, low to high or high to low;
  products without a known price stay last. Quantity matches the displayed
  product size, ignoring differences in case and spacing; products without a matching displayed size
  are excluded while filtering. Both selections reset for a new search and survive loading more results.
  Unloaded pages and other product variants are not fetched. Native filters and cart controls are unchanged.
- Quiet Rufus proactive cues, keeping manual assistant use.
- Stop automatic product screenshot sharing, keeping screenshots and manual sharing.
- Require a video playback gesture on India search/product web pages. The original WebView policy is restored
  when leaving these pages; muted autoplay and native video players are not covered.
- Choose optional Tab bar shortcuts in Morphe's patch options. Rufus is hidden by default; Amazon Pay is
  kept by default. Home, account, cart, menu and unknown tabs are never filtered by this patch.
  Selection highlighting identifies Rufus by its stack tag, so hiding it does not leave Menu's indicator on another tab.

**Menu > Morphe**, beside Orders, Buy Again, Account and Lists, opens settings for features included
in the patched APK. The shortcut moves to its own bottom row if space is too narrow, without shrinking
Amazon's touch targets. Changes are saved
on this device; **Apply & reopen Amazon** appears after a change, refreshes the scoped shopping WebViews
and rebuilds navigation without clearing app data. Unselected patches are unavailable in settings.
The optional Tab choices in Morphe's patch options provide their initial defaults.
Disabling a hide switch restores Amazon's normal Tab eligibility; it does not force unavailable tabs to appear.

The **Hide search subcategory tray** patch removes the picture shortcut row below search filters
(such as Premium, Boat, Noise and Realme), including dynamically inserted rows. It is enabled by
default and has its own settings toggle. Search filters, organic products and unrelated carousels stay.
The tray is identified by Amazon's `MAIN-SEARCH_TILES-` widget marker, not its localized labels.

The **Hide Amazon Now search tray** patch separately hides the identified Now recommendation tray in
regular search. **Hide cart recommendation trays** hides identified personalized and sponsored recommendation
cards, including their empty shells, only on the India cart page; cart items and checkout are not modified. Both have independent settings switches
and depend on Amazon's current widget markup. Cart filtering requires a WebView with CSS `:has()` support.

These patches do not block analytics or modify integrity, authentication, payment or fraud checks. Native/video ads and unrecognized
server layouts are not covered; this is not universal ad blocking. Rating filters and replay controls are
not part of this set. Re-signing and local UI changes remain detectable; account safety is not guaranteed.
Amazon patches require a release newer than v0.3.0; v0.3.0 contains Meesho patches only.

## How to use

Add this repo to Morphe Manager, or use the button:

<a href="https://morphe.software/add-source?github=semi-column/window-shopper">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Then patch your own copy of the app. This repo never ships patched APKs.

After patching Meesho, open **Profile → Morphe**, just below Settings, to switch each feature on or off.
The menu uses Meesho's native controls and typography; an account divider separates it from Settings.
Tap **Apply & reopen Meesho** to rebuild the tabs and profile; you stay signed in.
Backup exports your settings as JSON (clipboard or share sheet) and imports them back. About shows the version and links to this repo.

On new installs, ad and finance-promotion hiding, product-only ratings and telemetry blocking are
on. Sorting, the rating filter and layout changes are off; the tab bar keeps Meesho's order.
Saved choices are preserved. Rating filter limits are included in JSON backups; older backups leave them unchanged.

## What the Meesho patches do

- **Ads:** removes sponsored products, the order ad widgets, the loan banners in My Orders
  (repayment banners are kept), the Pay Later banner after ordering, the Wishlist Pay Later banner
  and floating sale promotions like Locked Deals.
- **Refer and Earn:** hides the referral shortcut on the home header and account screen.
- **Product ratings only:** hides shop (supplier) ratings, so only the product's own rating shows.
- **Sort by rating count:** sorts each search page by rating count, and adds a floating
  **Sort loaded** button on search and category pages that re-sorts everything loaded so far.
- **Feed reels:** removes reel cards from feeds; the video tab stays.
- **Tap-to-play product videos:** starts product gallery and product picture-in-picture video models paused.
  Manual play/pause and the video tab are unchanged.
- **Screenshot-sharing prompts:** optionally hides product screenshot share nudges, including the rich nudge.
  Screenshots and manual sharing remain available.
- **Promotional countdowns:** optionally hides product sale and flash-offer timers, without changing prices,
  stock, discounts or the actual offer expiry.
- **Voice-assistant nudges:** optionally stops unsolicited voice nudges, including zero-click and sort/filter
  nudges. The assistant entry point, microphone and intentional conversations are unchanged.
- **Product rating filter:** opt-in minimum stars and number of product ratings for loaded search/category
  pages, with an explicit choice to keep unrated products. Starts at 4.0 stars / 50 ratings, keeping unrated
  products; edit **Rating filter limits** before enabling it. Supplier ratings are never used.
- **Pay Later:** hides the secondary price in listings, the "Pay next month" product banner and the
  loan and Pay Later entries in Profile. Payment and checkout are unchanged.
- **Recommendation trays:** optionally hides the Gold, "You may also like" and related category rows in search, the recently viewed category shelf on home, and Similar Products rows in search, category pages and the home feed.
- **Tab bar:** pick and reorder up to 5 tabs (Account included; untick Loans to drop it), and optionally hide Account in
  the home header (off by default). Customized tabs switch without the native tab-shuffling animation.
- **Block analytics and telemetry:** disables session recording and replay uploads through Meesho's native
  replay-enabled gate in 30.1 (the recorder is absent in 29.9/30.0), stops Meesho's event uploads (which also carry the SMS inbox
  and device-data uploads), OTPless and Juspay logs, and opts out of AppsFlyer, Facebook and
  Firebase analytics. Login, payments and fraud checks (Shield, Juspay, NPCI, Truecaller) and
  Crashlytics are left alone.

Known limits: sorting and rating filters only cover returned pages; unloaded pages are not fetched in
advance. Filtering can leave a page empty; pagination cursors and server totals are preserved. Timers,
nudges and replay depend on Meesho's configuration, so their code may be present without being active.
Force-stop and reopen Meesho after changing replay blocking, so an already-running recorder is stopped.

## Privacy

The patches add no network calls, analytics or tracking, and never log response bodies or account data.
Meesho patches edit its own API responses on the device and store switches, tab choices and rating thresholds
in app-private preferences. Amazon patches change selected native UI paths and scoped WebView playback
settings; installed features can be toggled in app-private preferences.

These patches do not bypass app-integrity or anti-fraud checks, alter login/payment requests, or send
fabricated playback, sharing or recording events. Repackaging or missing telemetry may still be observable;
there is no guarantee that a modified app is undetectable or that an account cannot be restricted.

## Patches list

<!-- PATCHES_START EXPANDED -->
> **[v0.4.0](https://github.com/semi-column/window-shopper/releases/tag/v0.4.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;25 patches total
<details open>
<summary>📦 Meesho&nbsp;&nbsp;•&nbsp;&nbsp;16 patches</summary>
<br>

**Package name:** `com.meesho.supply`

**🎯 Supported versions:**

| 30.1 | 30.0 | 29.9 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Block analytics and telemetry](#block-analytics-and-telemetry) | Stops session recording and replay uploads using the native replay gate, answers event and SDK logs locally, skips SMS inbox upload, and opts out of analytics SDKs. |  |
| [Customize tab bar](#customize-tab-bar) | Adds settings to pick and reorder up to 5 tab bar tabs, including Account, and to hide Account in the home header. |  |
| [Filter listings by product ratings](#filter-listings-by-product-ratings) | Adds opt-in minimum product rating and rating-count limits for loaded search and category results, with a choice to keep unrated products. |  |
| [Hide Pay Later secondary price](#hide-pay-later-secondary-price) | Hides the Pay Later secondary price on listings and the Pay next month banner on product pages without changing the primary price or checkout. |  |
| [Hide Refer and Earn](#hide-refer-and-earn) | Removes Refer and Earn from the home header and account screen. |  |
| [Hide loan and Pay Later profile entries](#hide-loan-and-pay-later-profile-entries) | Removes the three finance entries from the account list without changing repayment or checkout. |  |
| [Hide promotional countdowns](#hide-promotional-countdowns) | Hides product sale and flash-offer countdown UI without changing prices, stock or offer expiry. |  |
| [Hide recommendation trays](#hide-recommendation-trays) | Removes the Gold Premium Quality, You may also like and related category rows from search, the recently viewed category shelf from home, and stops Similar Products rows in search, category pages and the home feed. |  |
| [Hide reel cards in feeds](#hide-reel-cards-in-feeds) | Removes reel-format catalog cards from discovery feeds while leaving the video tab untouched. |  |
| [Hide screenshot-sharing prompts](#hide-screenshot-sharing-prompts) | Suppresses product screenshot-sharing nudges, including the rich nudge, without blocking screenshots or manual sharing. |  |
| [Hide sponsored listings and order ads](#hide-sponsored-listings-and-order-ads) | Removes active sponsored product records, two identified My Orders finance banners and the Wishlist Pay Later banner, and disables configured order ads. |  |
| [Product ratings only](#product-ratings-only) | Removes supplier review summaries and supplier-typed catalog ratings. Missing product ratings stay missing. |  |
| [Quiet voice-assistant nudges](#quiet-voice-assistant-nudges) | Disables unsolicited voice-assistant nudges while preserving the assistant entry point and intentional use. |  |
| [Sort loaded search results by rating count](#sort-loaded-search-results-by-rating-count) | Adds a button to sort currently loaded search and category products by product rating count. |  |
| [Sort search pages by rating count](#sort-search-pages-by-rating-count) | Sorts each returned search page by product rating count, highest first. Does not globally reorder unloaded pages. |  |
| [Tap-to-play product videos](#tap-to-play-product-videos) | Starts product gallery videos paused while keeping manual playback and the video tab. |  |

</details>

<details open>
<summary>📦 Amazon India&nbsp;&nbsp;•&nbsp;&nbsp;9 patches</summary>
<br>

**Package name:** `in.amazon.mShop.android.shopping`

**🎯 Supported versions:**

| 32.20.2.300 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Choose optional Tab bar shortcuts](#choose-optional-tab-bar-shortcuts) | Optionally hides Rufus and Amazon Pay Tab bar shortcuts using native optional-tab handling. Other entry points and essential tabs stay unchanged. | • Hide Rufus tab<br>• Hide Amazon Pay tab |
| [Hide Amazon Now search tray](#hide-amazon-now-search-tray) | Hides the Amazon Now recommendation tray in regular search results. |  |
| [Hide ads and sponsored products](#hide-ads-and-sponsored-products) | Hides identified Amazon shopping web ads and sponsored product cards locally without changing requests. |  |
| [Hide automatic screenshot sharing](#hide-automatic-screenshot-sharing) | Stops product screenshots from automatically opening Amazon's share sheet. Screenshots and manual sharing remain available. |  |
| [Hide cart recommendation trays](#hide-cart-recommendation-trays) | Hides identified cart recommendation and sponsored trays and their empty card shells without modifying cart items or checkout. |  |
| [Hide search subcategory tray](#hide-search-subcategory-tray) | Hides the pictured subcategory shortcuts below search filters. Filters and organic results stay unchanged. |  |
| [Quiet Rufus proactive cues](#quiet-rufus-proactive-cues) | Stops unsolicited Rufus cue animations without disabling manual Rufus entry, eligibility or request handling. |  |
| [Sort loaded Amazon results by rating count](#sort-loaded-amazon-results-by-rating-count) | Sorts loaded Amazon search products by rating count, and Amazon Now results by price or displayed quantity. Does not fetch unloaded results. |  |
| [Tap-to-play shopping web videos](#tap-to-play-shopping-web-videos) | Requires a playback gesture on India search/product web pages and restores the original policy elsewhere. Muted autoplay and native players are not covered. |  |

</details>

<!-- PATCHES_END -->

## Development

- Requires JDK 17+, the Android SDK and a GitHub token with `read:packages`
  (`gpr.user`/`gpr.key` in `~/.gradle/gradle.properties`) to fetch the Morphe Gradle plugin.
- `./gradlew test` runs the extension tests; `./gradlew buildAndroid` writes `patches/build/libs/patches-*.mpp`.
- With an emulator connected, `./gradlew :extensions:amazon:connectedDebugAndroidTest` checks the actual
  content script in Android WebView against offline fixtures: ad markers, count parsing, ordering/ties,
  lazy loading, preserved handlers/pagination, checkout isolation and independent feature selections.
  Floating-control checks cover native clipping, scrolling, resizing, reattachment, collapse and active state.
  Settings checks cover persisted defaults, unavailable patches, Menu-only placement, video-policy
  restoration, and switching document-start ad/tray filtering off and back on in the same WebView.
  Amazon strips the public WebKit script-removal method; the extension uses its retained Chromium
  boundary to unregister old scripts when settings change.
  Its visible-WebView timing check reproduces sponsored frames without early filtering, then requires
  zero sponsored frames with document-start filtering during streamed HTML and dynamic ad insertion.
- `scripts/check-meesho-apk.py <dexdump> <patched.apk> 29.9|30.0|30.1` checks the injected bytecode in a patched APK.
- `scripts/check-amazon-apk.py <dexdump> <original-base.apk> <patched.apk>` checks the nine default Amazon
  patches and verifies that every other original method's instructions are preserved.
- Use semantic commits (`feat:`, `fix:`, `chore:`). Releases are manual: run `release.yml` from the Actions tab
  (or `gh workflow run release.yml --ref main`); `dev` produces pre-releases.

## Disclaimer

Not affiliated with Meesho, Amazon or the Morphe project. Use at your own risk.

## License

Window Shopper is licensed under the [GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE).
