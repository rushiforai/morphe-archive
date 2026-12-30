<div align="center">

<img src="docs/brand/banner.png" alt="X Enhanced — Stock-first Morphe patch bundle for X (Twitter) 12.48–12.51" width="100%" />

<br/>

<img src="docs/brand/logo.png" alt="X Enhanced Logo" width="88" height="88" />

# X Enhanced

**Stock X by default. 79 modular Morphe patches for X <code>12.48–12.51</code> — instant scroll-ahead translation, Post Filter v3, lossless &amp; animated media downloads, Mount/Clone, and in-app SHA-256 updater.**

<p>
  <a href="https://github.com/mjyoke1111/x-enhanced/releases/latest"><img src="docs/badge-release.svg" alt="Latest release" /></a>
  <a href="https://github.com/mjyoke1111/x-enhanced/releases"><img src="https://badge-service.mjyoke1111.workers.dev/mjyoke1111/x-enhanced.svg" alt="Total downloads" /></a>
  <a href="https://github.com/mjyoke1111/x-enhanced/releases/latest"><img src="docs/badge-latest-downloads.svg" alt="Latest release downloads" /></a>
  <a href="https://github.com/mjyoke1111/x-enhanced/actions/workflows/release.yml"><img src="docs/badge-ci.svg" alt="CI Status" /></a>
  <a href="https://github.com/mjyoke1111/x-enhanced/actions/workflows/build_pull_request.yml"><img src="docs/badge-ci.svg" alt="CI"></a>
  <a href="LICENSE"><img src="docs/badge-license.svg" alt="GPL-3.0" /></a>
  <a href="https://github.com/mjyoke1111/x-enhanced/stargazers"><img src="docs/badge-stars.svg" alt="Stars" /></a>
  <a href="https://github.com/mjyoke1111/x-enhanced/network/members"><img src="docs/badge-forks.svg" alt="GitHub Forks" /></a>
  <a href="#all-79-patches"><img src="docs/badge-x-target.svg" alt="X Target 12.48 - 12.51" /></a>
  <a href="#all-79-patches"><img src="docs/badge-patches.svg" alt="79 Modular Patches" /></a>
</p>

<p>
  <a href="https://morphe.software/add-source?github=mjyoke1111/x-enhanced&name=X%20Enhanced">
    <img src="docs/brand/add-to-morphe.png" alt="Add X Enhanced to Morphe Manager" height="56" />
  </a>
</p>

<p align="center">
  <img src="docs/brand/stores-banner.png" alt="x-enhanced release channels: Morphe Manager, GitHub Releases, Obtainium, Komi Store" width="100%" />
</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=mjyoke1111/x-enhanced"><img src="docs/badge-morphe-manager.svg" alt="Morphe Manager signed source" /></a>
  <a href="https://github.com/mjyoke1111/x-enhanced/releases"><img src="docs/badge-github-releases.svg" alt="GitHub Releases" /></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.twitter.android%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fmjyoke1111%2Fx-enhanced%22%2C%22author%22%3A%22mjyoke1111%22%2C%22name%22%3A%22X%20Enhanced%22%7D"><img src="docs/badge-obtainium.svg" alt="Add to Obtainium" /></a>
  <a href="https://komistore.app/"><img src="docs/badge-komi-store.svg" alt="Komi Store" /></a>
  <a href="https://awesome-morphe.pages.dev/"><img src="docs/badge-awesome-morphe.svg" alt="Awesome Morphe" /></a>
</p>

> **Published everywhere, automatically.** Every release runs the store fan-out ([`.github/workflows/publish-stores.yml`](.github/workflows/publish-stores.yml)): signed `.mpp` → **Morphe Manager**, **GitHub Releases**, **Awesome Morphe** and **morphe-patches.software**; release APK assets → **Obtainium** and **Komi Store**. Tag push → release → fan-out, no manual publishing step. See [docs/DISTRIBUTION.md](docs/DISTRIBUTION.md).


<p>
  <a href="https://mjyoke1111.github.io/x-enhanced/"><img src="docs/badge-homepage.svg" alt="X Enhanced Homepage" /></a>
  <a href="https://buymeacoffee.com/mjyoke1111"><img src="docs/badge-buy-me-a-coffee.svg" alt="Buy me a coffee" /></a>
  <a href="https://github.com/mjyoke1111/mjyoke-morphe-patches"><img src="docs/badge-all-in-one-source.svg" alt="MJYOKE Morphe Patches" /></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate"><img src="docs/badge-sister-bundle.svg" alt="GPhotos Ultimate" /></a>
  <a href="https://github.com/mjyoke1111/x-enhanced/issues"><img src="docs/badge-report-a-bug.svg" alt="Report a bug" /></a>
</p>

<p>
  <a href="https://mjyoke1111.github.io/x-enhanced/">🌐 Homepage</a> &nbsp;&middot;&nbsp;
  <a href="#install">⚡ Install</a> &nbsp;&middot;&nbsp;
  <a href="#why-x-enhanced">🏆 Why X Enhanced</a> &nbsp;&middot;&nbsp;
  <a href="#translation-engine">🌐 Translation Engine</a> &nbsp;&middot;&nbsp;
  <a href="#feature-highlights">✨ Feature Matrix</a> &nbsp;&middot;&nbsp;
  <a href="#verification">🛡️ Hardening &amp; Verification</a> &nbsp;&middot;&nbsp;
  <a href="#all-79-patches">🧩 All 79 Patches</a> &nbsp;&middot;&nbsp;
  <a href="#support">☕ Support</a>
</p>

</div>

> **Source &amp; Signed Bundle Only:** X Enhanced ships auditable GPL-3.0 source code and attested `.mpp` Morphe patch bundles — never pre-patched APKs. Built on [Piko](https://github.com/crimera/piko) by crimera and [Morphe Patcher](https://github.com/MorpheApp), and tuned specifically for stock X `12.48.1–12.51.0-prod.01` (`79` focused X Enhanced patches).

---

<a id="why-x-enhanced"></a>
## 🏆 Why X Enhanced

| Capability | Stock X (`12.51`) | Upstream Piko | **X Enhanced** |
|---|:---:|:---:|:---:|
| **Modular 79-patch bundle (`12.48.1–12.51.0-prod.01`)** | — | Partial | ✅ **Full `12.51` resolver &amp; Dalvik parity** |
| **Instant scroll-ahead translation (`+30 / -4`, `450 ms` hold, zero-flash detail)** | Premium / single | ❌ | ✅ **10 providers · 113+ languages · cached + pre-warmed** |
| **Fullscreen photo &amp; video captions, bios, nested sub-quotes, X Articles, Notes &amp; DMs** | ❌ | ❌ | ✅ **Master `Auto-translate everywhere` switch + synchronized re-spanning** |
| **Post Filter v3 (regex, whole word, 7 media modes, language, expiry)** | Basic mute | Basic keywords | ✅ **Granular timeline scopes &amp; verified-type filters** |
| **Media downloads (lossless PNG/WebP, animated GIF, HLS replay, `.m4a`)** | Paid / limited | Partial | ✅ **Inline button, custom folders &amp; gallery Save redirect** |
| **Side-by-side Clone (`com.twitter.android.xenhanced`) &amp; Root Mount** | ❌ | Legacy defaults | ✅ **Branded Clone, Alt Twitter, Standard &amp; Root Mount** |
| **In-app SHA-256 updater (`Advanced → App updates`)** | Play Store | ❌ | ✅ **Configurable HTTPS feed + split/single APK installer** |
| **Biometric/PIN App Lock, `ScribesWorker` block &amp; opt-in withheld relay** | ❌ | Partial | ✅ **Zero-telemetry defaults + serverless relay templates** |
| **4-mode real Morphe Patcher (`validate = true`) + GitHub attestation** | First-party | Build CI | ✅ **All 4 modes (`main`, `clone`, `alt`, `mount`) verified** |

### Three non-negotiable commitments

| Commitment | What it means in practice |
|---|---|
| **Stock-first** | Nothing changes until you enable it. Defaults preserve stock X behavior while unlocking modular enhancements. |
| **Live &amp; reversible** | Toggle preferences live inside **X Enhanced** settings, reset individual categories, or export/import JSON via **Advanced → Backup and restore** without re-patching. |
| **Verified end-to-end** | Every release runs unit tests, `lintRelease`, `animalsnifferMain`, `checkExtensionDescriptors`, `lintNewxResolvers`, and real 4-mode `validate = true` Morphe Patcher verification against stock X `12.51.0-prod.01`. |

---

<a id="install"></a>
## ⚡ Install in Three Steps

1. **Add source to Morphe Manager** — Tap **[Add to Morphe Manager](https://morphe.software/add-source?github=mjyoke1111/x-enhanced&name=X%20Enhanced)** on Android, or add `github.com/mjyoke1111/x-enhanced` under **Morphe Manager → Sources → Add remote**.
2. **Select the complete stock X APKM (`12.48.1–12.51.0-prod.01`)** — Include the base APK plus ABI/density splits (do **not** feed `base.apk` alone). Pick Standard, side-by-side **NewX: Clone** (`com.twitter.android.xenhanced`), or root **Mount** mode (enable only one branding patch).
3. **Patch, install &amp; verify** — Tap **Patch**, install the complete split output, and keep future releases current inside **X Enhanced → Advanced → App updates**. Every release ships GitHub build provenance attestation:

```bash
curl -fsSLO https://github.com/mjyoke1111/x-enhanced/releases/latest/download/patches-4.2.0.mpp
gh attestation verify patches-4.2.0.mpp --repo mjyoke1111/x-enhanced
```

Full step-by-step setup and ADB crash diagnostics live in [`docs/INSTALL.md`](docs/INSTALL.md).

---

<a id="translation-engine"></a>
<a id="feature-highlights"></a>
## ✨ Feature Highlights

| Domain | Included Capabilities (`79` Modular Patches) |
|---|---|
| **🌐 Instant Translation Engine** | Master **Auto-translate everywhere** switch (`newx.translation.auto_all`), scroll-ahead prefetch (`+30 / -4` across `512` tracked entries via tail-sliced extraction), unified mixed-language batching on **Google** (`clients5.google.com` anti-429 multi-host POST) &amp; **Bing** keyless Edge, **Pre-translate before showing** (`450 ms` non-blocking background feed hold), synchronous zero-flash Post Detail cache resolution, `Application.onCreate` disk-cache + TLS keep-alive warm-up, binary disk LRU cache (`4,096` memory / `2,048` disk / `2 MiB`), and **10 total providers** (Google, Bing, Lingva, FxTwitter, DeepL, DeepLX, Claude, Gemini, LibreTranslate, OpenAI-compatible) across timelines, replies, post details, quoted &amp; nested sub-quotes, fullscreen photo gallery &amp; video captions, Compose bio cards, DMs, X Articles (native reader, WebView reader &amp; in-app browser), Community Notes, and notifications — with `113+` searchable languages, bilingual mode, and clickable `@mention`/`#hashtag`/`$cashtag`/URL entity re-spanning. |
| **🧹 Timeline &amp; Post Filter v3** | Promoted ad &amp; Grok/AI post removal, Post Filter v3 (regex, whole word, hashtags, 7 media modes, language filters, per-timeline scopes, rule expiration), verified-account type filters, repost/quote/social-proof filters, For You topic filtering, pinned home tab restore, automatic refresh suppression, and cold-start timeline position persistence. |
| **🎬 Media &amp; Video Player** | Inline post download button, custom output folders &amp; author subfolders, gallery-viewer Save redirect, Live/HLS replay downloads, `.m4a` audio extraction, lossless PNG/WebP, animated `.gif`/`.webp` export, native player for video website cards, default quality &amp; playback speed, hold-to-speed-up, Force PiP, swipe/auto-advance locks, double-tap block, overlay auto-hide timer, and immersive fullscreen system bars. |
| **🎨 Themes, UI &amp; Navigation** | AMOLED high-contrast, Material You &amp; Dim themes, unlocked accent/app color selector, custom fonts, bottom NavBar / Drawer / Profile / Explore / Search tab editors, client-side bookmark folders without X Premium, exact counts (no `1.2K` abbreviation), hide metrics/dividers/compose/reply bar, native Android text selection menu, and optional **Restore Twitter branding**. |
| **🔒 Privacy, Links &amp; Safety** | Biometric / device-credential App Lock with `FLAG_SECURE`, `ScribesWorker` &amp; linger telemetry blocking, stripped share tracking params (`a=` / `s=`), canonical expanded URLs, permanent numeric share URLs, external browser &amp; deep-link handling, confirm-before-like/repost/follow, and opt-in withheld restriction bypass via fallback API, proxy, or self-hosted serverless relay (`scripts/withheld-relay/`). |
| **⚙️ Install Modes &amp; Operations** | Side-by-side **NewX: Clone** (`com.twitter.android.xenhanced` / `X Enhanced`), root **Mount** component proxy, in-app SHA-256 updater (`Advanced → App updates`), searchable typed feature-switch overrides, OAuth token JSON import/export, settings search, per-category reset, full JSON backup/restore, server error export, and sanitized crash logs. |

<details>
<summary><b>Deep dive: how the Instant Translation Engine eliminates scroll delay &amp; flashes</b></summary>

1. **App-start pre-warm (`Application.onCreate`)**: `TranslatorPatch` hooks `initOnAppCreate(Context)` so the binary disk LRU cache (`piko_translation_cache_v1.bin`) loads and `TranslationHttp.prewarmConnection()` opens warm keep-alive TLS sockets to Google (`clients5.google.com/generate_204`) and Bing (`edge.microsoft.com/`) before the first feed item renders.
2. **Tail-sliced timeline extraction &amp; priority window**: `NewXTimelineFilter.extractTimelineEntriesForPrefetch` walks arbitrarily deep feeds (including depth-2 modules and nested sub-quotes) while `PostTranslator` schedules a `+30 / -4` scroll-ahead window across up to `512` tracked posts via `BoundedPrefetchPriorityQueue(64)`.
3. **Pre-translate hold, master switch &amp; mixed-language batching**: Enabling **Auto-translate everywhere** (`newx.translation.auto_all`) arms all translation surfaces together (while preserving per-article Original overrides). When `Pre-translate before showing` (`newx.translation.pretranslate_hold`, default `ON`) is active, background feed parsing pauses briefly (up to `450 ms`, never blocking the main thread) so top posts arrive pre-translated. Google (`clients5` multi-host POST) and Bing batch mixed-language posts, quoted posts, nested quotes, photo/video captions, and bio cards together in single requests with shared `ACTIVE_PREFETCH_TEXT_KEYS` deduplication.
4. **Zero-flash Post Detail &amp; synchronized re-spanning**: Opening a post detail checks the synchronous cache (`resolveDetailInitialTranslation`) before the first composition pass so cached tweets render translated with zero original-text flash and working interactive entities (`PostEntitySpanner.readAllEntities`).

</details>

---

## 🏗 Architecture &amp; Feature Overview

<div align="center">
  <img src="docs/brand/poster.png" alt="X Enhanced — Production Architecture & Feature Poster" width="100%" />
</div>

---

<a id="verification"></a>
## 🛡️ Performance, Slimming &amp; End-to-End Verification

Shipping exclusively as a focused **79-patch** X Enhanced bundle (since `v4.0.0`) cuts the compiled `.mpp` artifact in half while passing every test, lint, and real-APK patcher gate:

- **Bundle size reduction (`v3.18.0 → v4.0.0`)**: `13,905,663 B` (`13.26 MiB`) → **`6,955,874 B` (`6.63 MiB`, `-50.0%` / `-6.63 MiB`)** across `3` clean `.mpe` modules (`newx.mpe`, `shared.mpe`, `change-version-code.mpe`) and **`79 / 79` NewX patches**.
- **Translation & runtime hardening**: Keep-alive TLS socket warm-up (`TranslationHttp.prewarmConnection`), multi-host Google `clients5` `Semaphore(4)` throttling & cooldown circuit breaker with Bing Edge failover, binary disk LRU cache (`4,096` memory / `2,048` disk / `2 MiB`), bounded priority prefetch queue (`64`), `ReflectionCache` (`7.9×` hit / `10.3×` miss), and `DiagnosticRedactor.sanitize` (`36.9×`).

| Gate | Scope / Command | Latest Result |
|---|---|---|
| **Extension & Patch Unit Tests** | `:extensions:newx:testDebugUnitTest` + `:patches:test` | **813 / 813 passed** (`661` NewX across `80` classes incl. `4/4` `AutoTranslateEverywhereTest` + `152` patches across `18` classes; `0` failures/skips) |
| **Static Analysis & Resource Checks** | `:extensions:newx:lintRelease`, `:patches:checkStringResources`, `:patches:animalsnifferMain`, `:patches:checkExtensionDescriptors`, `:patches:lintNewxResolvers` | **BUILD SUCCESSFUL** (`13,510` localized strings verified, `166` descriptor refs across `5,286` classes / `33,665` methods, `0` resolver lint findings) |
| **Real Morphe Patcher (`main`)** | `validate = true` against stock X `12.51.0-prod.01` | **73 / 73 applied**, `failed = 0`, `21` DEX files, `regErrors = 0`, `reachableUnpatched = 0`, **`1,096 / 1,096` ARSC strings**, `mediaCaptionCalls=1`, `videoTabCalls=4`, `bioCaptionCalls=4`, `wvBound=1` |
| **Real Morphe Patcher (`clone-xenhanced`)** | `X Enhanced branding` + `Clone` + `App updates` baked feed URL | **75 / 75 applied**, `failed = 0`, `21` DEX files, `regErrors = 0`, `reachableUnpatched = 0`, **`1,096 / 1,096` ARSC strings**, `mediaCaptionCalls=1`, `videoTabCalls=4`, `bioCaptionCalls=4`, `wvBound=1` |
| **Real Morphe Patcher (`alt`)** | `NewX: Restore Twitter branding` + `NewX: Clone` | **2 / 2 applied**, `failed = 0`, `5` DEX files, `regErrors = 0`, `reachableUnpatched = 0`, **`1,096 / 1,096` ARSC strings** |
| **Real Morphe Patcher (`mount`)** | Root Mount compatible patches (`Clone` excluded) | **72 / 72 applied**, `failed = 0`, `20` DEX files, `regErrors = 0`, `reachableUnpatched = 0`, **`1,096 / 1,096` ARSC strings**, `mediaCaptionCalls=1`, `videoTabCalls=4`, `bioCaptionCalls=4`, `wvBound=1` |

---

<a id="all-79-patches"></a>
## 🧩 Patch Catalog

Generated automatically from [`patches-list.json`](patches-list.json) on every release.

<!-- PATCHES_START -->
> **[v4.4.1](https://github.com/mjyoke1111/x-enhanced/releases/tag/v4.4.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;79 patches total
<details>
<summary>📦 X Enhanced&nbsp;&nbsp;•&nbsp;&nbsp;79 patches</summary>
<br>

**🎯 Supported versions:**

| 12.48.1-prod.01 | 12.49.0-prod.01 | 12.50.0-prod.01 | 12.51.0-prod.01 |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable Play Store updates](#disable-play-store-updates) | Prevents the patched app from being listed in Play Store updates by setting the version code to the maximum allowed. This also allows downgrading an existing app install to an older app version. |  |
| [NewX: App lock](#newx-app-lock) | Protects X with biometric or device credential authentication, configurable lock timeout, and an option to hide app content in Android recents. |  |
| [NewX: App updates](#newx-app-updates) | Adds an in-app updater under X Enhanced > Advanced > App updates with automatic update notifications, SHA-256 verification, and 1-tap updates from a configurable HTTPS feed. | • Update feed URL (optional) |
| [NewX: Browse tweet object](#newx-browse-tweet-object) | Adds a debug option to browse the tweet object in NewX post menus. |  |
| [NewX: Bypass withheld restrictions](#newx-bypass-withheld-restrictions) | Opt-in bypass for country-withheld posts, replies, profiles, searches, media, and Spaces via fallback API, optional self-hosted serverless API relay, or per-app proxy without a system VPN. Setup guide: https://github.com/mjyoke1111/mjyoke-morphe-patches/blob/main/docs/withheld_bypass_relay.md | • API relay URL (optional)<br>• Selective on-demand relay |
| [NewX: Clean UI feature flags](#newx-clean-ui-feature-flags) | Adds toggles to hide Community Notes, sports/election clutter, and branded hashmojis/like effects, or enable Articles audio and nested quote previews. |  |
| [NewX: Client-side bookmark folders](#newx-client-side-bookmark-folders) | Organize posts into local bookmark folders by long-pressing the bookmark icon, without X Premium. |  |
| [NewX: Clone](#newx-clone) | Changes the package name and the app name. This allows you to install the patched X alongside the original X or other patched X. | • Package name<br>• App name |
| [NewX: Confirm before like, repost, or follow](#newx-confirm-before-like-repost-or-follow) | Shows a confirmation dialog before liking, reposting, or following. |  |
| [NewX: Crash logs](#newx-crash-logs) | Saves crash logs and shows a notification with share and copy actions. |  |
| [NewX: Custom font](#newx-custom-font) | Customise font style |  |
| [NewX: Custom sharing domain](#newx-custom-sharing-domain) | Allows for using domains like fxtwitter when sharing tweets/posts. |  |
| [NewX: Customize Explore & Notification tabs](#newx-customize-explore-notification-tabs) | Lets you hide selected tabs in Explore, Notifications, and Search while always keeping at least one tab. |  |
| [NewX: Customize drawer items](#newx-customize-drawer-items) | Lets you hide selected items from the NewX navigation drawer, and optionally add Messages and Grok shortcuts. |  |
| [NewX: Customize inline actions](#newx-customize-inline-actions) | Lets you hide selected actions from NewX post action bars. |  |
| [NewX: Customize media menu items](#newx-customize-media-menu-items) | Lets you hide selected items from the NewX photo and video long-press menu. |  |
| [NewX: Customize navigation bar](#newx-customize-navigation-bar) | Reorder, hide, and replace NewX bottom navigation bar items. |  |
| [NewX: Customize post menu items](#newx-customize-post-menu-items) | Lets you hide selected items from the NewX post menu. |  |
| [NewX: Customize profile tabs](#newx-customize-profile-tabs) | Reorder and hide the tabs shown on profile screens. |  |
| [NewX: Customize timeline tabs](#newx-customize-timeline-tabs) | Lets you hide the For You or Following tab from the NewX home timeline. |  |
| [NewX: DM translator](#newx-dm-translator) | Automatically translates incoming Direct Messages using the configured NewX translator. |  |
| [NewX: Disable RTL layout](#newx-disable-rtl-layout) | Forces left-to-right (LTR) layout direction on MainActivity for RTL system locales. |  |
| [NewX: Disable automatic timeline refresh](#newx-disable-automatic-timeline-refresh) | Prevents automatic timeline jumps on startup and foregrounding. |  |
| [NewX: Disable blur effects](#newx-disable-blur-effects) | Disables Haze blur in NewX Compose UI while preserving configured fallback tint and scrim effects. |  |
| [NewX: Disable count abbreviations](#newx-disable-count-abbreviations) | Shows exact grouped numbers instead of abbreviated counts like 1.2K or 3.4M. |  |
| [NewX: Disable video player scrolling](#newx-disable-video-player-scrolling) | Disables vertical swipes and optional auto-advance in the NewX video player while keeping playback controls and other gestures available. |  |
| [NewX: Enable quality-of-life feature flags](#newx-enable-quality-of-life-feature-flags) | Enables surviving X 12.51 quality-of-life flags (status injection opt-out, timeline snooze mode, prevent sleep while reading) and disables persistent bottom nav. |  |
| [NewX: External browser & link hygiene](#newx-external-browser-link-hygiene) | Adds options to always open web links in your default external browser, disable the in-app link bottom sheet, and disable WebView preloading and link attribution. |  |
| [NewX: Feature switch overrides](#newx-feature-switch-overrides) | Adds searchable, typed NewX feature switch overrides. |  |
| [NewX: Filter For You by topic](#newx-filter-for-you-by-topic) | Restricts the NewX For You timeline to selected topics. |  |
| [NewX: Filter posts by keyword](#newx-filter-posts-by-keyword) | Filters NewX posts using user-defined words and phrases. |  |
| [NewX: Gallery profile Photos tab](#newx-gallery-profile-photos-tab) | Replaces the profile Photos timeline with a three-column media gallery. |  |
| [NewX: Handle custom Twitter links](#newx-handle-custom-twitter-links) | Adds support for opening custom Twitter proxy links such as fxtwitter, vxtwitter, fixupx, and xcancel directly inside X. Enable the domains under "Open by default" in Android app info. |  |
| [NewX: Hide AI-generated posts](#newx-hide-ai-generated-posts) | Hides selected AI-generated posts from NewX timelines. |  |
| [NewX: Hide Discover more](#newx-hide-discover-more) | Removes the Discover more module from post-detail timelines. |  |
| [NewX: Hide Grok & AI UI](#newx-hide-grok-ai-ui) | Adds a unified toggle to disable Grok analysis, image editing, composer, chat, and tab UI feature switches. |  |
| [NewX: Hide Spaces bar](#newx-hide-spaces-bar) | Hides the Spaces bar above NewX timelines. |  |
| [NewX: Hide Videos for you](#newx-hide-videos-for-you) | Removes the Videos for you carousel from NewX timelines. |  |
| [NewX: Hide compose button](#newx-hide-compose-button) | Hides the floating compose button on NewX timelines. |  |
| [NewX: Hide new posts pill](#newx-hide-new-posts-pill) | Hides the new posts pill in NewX timelines. |  |
| [NewX: Hide post author actions](#newx-hide-post-author-actions) | Hides the Follow and Message buttons for post authors on post details. |  |
| [NewX: Hide post dividers](#newx-hide-post-dividers) | Removes post and reply dividers shown in NewX timelines. |  |
| [NewX: Hide post metrics](#newx-hide-post-metrics) | Hides selected engagement counts while keeping action buttons clickable. |  |
| [NewX: Hide post reply bar](#newx-hide-post-reply-bar) | Hides the persistent post-detail reply bar while keeping the compose button available. |  |
| [NewX: Hide posts by verified account type](#newx-hide-posts-by-verified-account-type) | Hides posts and replies authored by selected timeline-reported verification types. |  |
| [NewX: Hide premium upsell](#newx-hide-premium-upsell) | Hides the premium upsell chip from the NewX home top bar. |  |
| [NewX: Hide profile Grok button](#newx-hide-profile-grok-button) | Hides the Grok button from NewX profile headers. |  |
| [NewX: Hide recommendation modules](#newx-hide-recommendation-modules) | Hides selected URT recommendation modules (Today's news, communities, subscribe prompts, bookmarked revisits, pinned posts, message promos, and top search people). |  |
| [NewX: Hide system bars in fullscreen video](#newx-hide-system-bars-in-fullscreen-video) | Hides the status and navigation bars with transient swipe reveal in fullscreen video and media. |  |
| [NewX: Hide timeline tabs bar](#newx-hide-timeline-tabs-bar) | Removes the For You and Following tabs bar from NewX home timelines, with an option to hide the add-tab (+) button. |  |
| [NewX: Hide who to follow](#newx-hide-who-to-follow) | Hides recommended-user sections ("Who to follow") from NewX timelines and profile pages. |  |
| [NewX: Import & export login token](#newx-import-export-login-token) | Adds an Advanced settings action to export or import your NewX OAuth login token as JSON. |  |
| [NewX: Inline download button](#newx-inline-download-button) | Adds a Download button below NewX posts and saves media to a folder you choose, with a customizable filename template. |  |
| [NewX: Native player for video website cards](#newx-native-player-for-video-website-cards) | Treats single-video unified cards (e.g. video_website) as standard media tweets so they do not launch their linked URL and instead use normal embedded and fullscreen video controls. |  |
| [NewX: Native text selection menu](#newx-native-text-selection-menu) | Restores Android's native floating text selection menu with Share and standard PROCESS_TEXT actions. |  |
| [NewX: Open canonical URLs](#newx-open-canonical-urls) | Opens the expanded (canonical) URL directly when clicking links instead of the shortened t.co link. |  |
| [NewX: Per-category settings reset](#newx-per-category-settings-reset) | Adds a Reset to defaults action to every X Enhanced settings category and a category reset picker in Backup and restore. |  |
| [NewX: Permanent share links](#newx-permanent-share-links) | Uses stable account and post IDs in shared links when enabled. |  |
| [NewX: Privacy & telemetry controls](#newx-privacy-telemetry-controls) | Adds toggles to disable client telemetry/linger logging and scribe uploads, suppress notification permission nags, and expose native DM read-receipt and precise-location privacy settings. |  |
| [NewX: Quick copy post actions](#newx-quick-copy-post-actions) | Adds Copy post text and Copy as Markdown options to the post menu. |  |
| [NewX: Redirect downloads to chosen folder](#newx-redirect-downloads-to-chosen-folder) | Saves media downloaded with NewX's own download buttons and the gallery-viewer Save button into the folders chosen for the download feature, using the configured filename template. |  |
| [NewX: Remove ads](#newx-remove-ads) | Filters promoted posts and modules from NewX timelines. |  |
| [NewX: Remove share tracking parameters](#newx-remove-share-tracking-parameters) | Adds a Links setting to remove the a= and s= attribution parameters from shared X URLs. |  |
| [NewX: Restore Twitter branding](#newx-restore-twitter-branding) | Bring back old Twitter icons and name |  |
| [NewX: Restore pinned home tab](#newx-restore-pinned-home-tab) | Reopens the pinned list, topic or community tab you last viewed when the app starts. |  |
| [NewX: Restore timeline position](#newx-restore-timeline-position) | Persists supported timeline positions, then restores them after the app process restarts. |  |
| [NewX: Server error logging](#newx-server-error-logging) | Captures parsed NewX server errors in memory and exports them on demand. |  |
| [NewX: Set default media tab](#newx-set-default-media-tab) | Lets you choose the default sub-tab (Photos or Videos) for the NewX profile media tab. |  |
| [NewX: Set default profile post sorting](#newx-set-default-profile-post-sorting) | Lets you choose whether profile posts open sorted by the most recent or popular posts. |  |
| [NewX: Set default reply sorting](#newx-set-default-reply-sorting) | Lets you choose the default reply sorting order for NewX post detail. |  |
| [NewX: Show poll results](#newx-show-poll-results) | Adds an option to show NewX poll results without voting. |  |
| [NewX: Show sensitive media](#newx-show-sensitive-media) | Shows sensitive and age-restricted media without confirmation in NewX. |  |
| [NewX: Theme](#newx-theme) | Chooses between the original NewX colors and the Material You, high-contrast, and Dim themes. |  |
| [NewX: Timeline post-type filters](#newx-timeline-post-type-filters) | Adds toggles to hide reposts, quote posts, and social-proof recommendations in timelines. |  |
| [NewX: Translator](#newx-translator) | Adds a Translate post-menu option and optional inline/auto translation across timelines, replies, quoted posts, nested quoted posts, video captions, X Articles, Community Notes, bios, and notifications with free or custom translators (Google, Bing, Lingva, FxTwitter, OpenAI-compatible, Anthropic, Gemini, DeepL, DeepLX, LibreTranslate). |  |
| [NewX: Unlock color customization](#newx-unlock-color-customization) | Unlocks the built-in app color selector for non-Premium users. |  |
| [NewX: Unlock downloads](#newx-unlock-downloads) | Unlocks media downloads and offline video saving in NewX. |  |
| [NewX: Video player enhancements](#newx-video-player-enhancements) | Adds default video quality and playback speed controls, hold-to-speed-up, resume position, HEVC preference, refresh-rate switch blocking, overlay auto-hide timer, double-tap-to-like blocking, Force PiP, and playback tuning flags. |  |
| [X Enhanced branding](#x-enhanced-branding) | Renames the app to X Enhanced and replaces the launcher icon with the X Enhanced logo. Do not enable this together with 'NewX: Restore Twitter branding'. |  |

</details>

<!-- PATCHES_END -->

---

## 🗂 MJYOKE Morphe Ecosystem &amp; Documentation

| Project | Scope | Latest | Link |
|---|---|---|---|
| **X Enhanced** *(this repo)* | Focused **79-patch** bundle for X (`12.48.1–12.51.0-prod.01`) | [`v4.2.0`](https://github.com/mjyoke1111/x-enhanced/releases/latest) | [`mjyoke1111/x-enhanced`](https://github.com/mjyoke1111/x-enhanced) · [Homepage](https://mjyoke1111.github.io/x-enhanced/) |
| **G Photos Ultimate** | Modular **22-patch** bundle for Google Photos (`8.0.0–8.4.0`) | [`v1.2.1`](https://github.com/mjyoke1111/gphotos-ultimate/releases/latest) | [`mjyoke1111/gphotos-ultimate`](https://github.com/mjyoke1111/gphotos-ultimate) · [Homepage](https://mjyoke1111.github.io/gphotos-ultimate/) |
| **MJYOKE Morphe Patches** | Unified **101-patch** 1-tap source bundling both X Enhanced &amp; G Photos Ultimate | [`v4.3.0`](https://github.com/mjyoke1111/mjyoke-morphe-patches/releases/latest) | [`mjyoke1111/mjyoke-morphe-patches`](https://github.com/mjyoke1111/mjyoke-morphe-patches) · [Homepage](https://mjyoke1111.github.io/mjyoke-morphe-patches/) |

[Homepage](https://mjyoke1111.github.io/x-enhanced/) · [Install Guide](docs/INSTALL.md) · [Patch Catalog](PATCHES.md) · [Verification Ledger](docs/VERIFICATION.md) · [Roadmap](docs/ROADMAP.md) · [Building from Source](docs/BUILDING.md) · [Changelog](CHANGELOG.md) · [Security Policy](SECURITY.md) · [Credits &amp; Attribution](CREDITS.md) · [Contributing](CONTRIBUTING.md) · [Issues](https://github.com/mjyoke1111/x-enhanced/issues)

<a id="support"></a>
## Support

<p align="center">
  If <strong>X Enhanced</strong> saves you time, consider supporting ongoing development:
</p>
<p align="center">
  <a href="https://buymeacoffee.com/mjyoke1111" target="_blank" rel="noopener noreferrer">
    <img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" height="48">
  </a>
</p>
