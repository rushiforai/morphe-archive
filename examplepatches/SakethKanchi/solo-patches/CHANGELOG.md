# Changelog

## 1.3.2

### Fixed

- WebNovel Google sign-in now defaults to Morphe MicroG (`app.morphe.android.gms`). If you use ReVanced MicroG, select `app.revanced.android.gms` when patching. Google sign-in with Morphe MicroG was confirmed on-device with the local test build.

## 1.3.1

### Fixed

- The patching report no longer lists four `[STDIO]` warnings from **GmsCore support** and **Spoof app signature**. They were success messages, not problems. Real failures still show. The remaining baseline profile warning comes from Morphe itself and is harmless.

## 1.3.0

### Added

- **Custom app icon** adds redesigns of the WebNovel icon: Midnight, Winter, Spring, Summer, Autumn, Halloween, Christmas and Lunar New Year. Switch between them, or back to the original, in **Patch controls > App icon** without repatching. The **App icon** patch option picks the starting icon, or adds your own from a folder in Morphe's custom icon layout. Themed icons keep the WebNovel W.
- **Remove startup splash** opens WebNovel without the launch screen. It hides the logo, skips the server's launch promotion and the one-second logo pause, and stops waiting up to 5 seconds for the Featured Works landing page. The first-run guide and notification links still work.
- **Bottom bar style** adds **Patch controls > Bottom tabs > Style**. Show labels always, only on the selected tab, or never, and set the bar height from 40 to 88 dp. The automatic height is shorter without labels. **Floating bar** makes a tighter pill with round tab highlights. Content scrolls underneath it, and the last item stops above it. **Shrink while scrolling** makes the pill smaller and hides labels as you scroll down in native lists. Scroll back up or tap the pill to restore it. The side rail and WebNovel's downloaded bar skins keep the stock bar.
- **Liquid glass bar** adds an optional translucent finish to the floating bottom bar, with live blur on Android 12 and later. Turn it on in **Patch controls > Bottom tabs**.

### Changed

- **Patch controls** opens on a short list of groups: Blocking, Appearance, App icon, Bottom tabs, Reader, Comments, Library and Blocked accounts. Each shows its current settings, and tapping it opens that group. Controls for patches you did not select are hidden. A **Restart** prompt appears only after a change needs it.

### Fixed

- **WebNovel GmsCore compatibility** now declares MicroG RE as a package WebNovel can see. Before, Android 11 and newer could hide an installed MicroG RE from WebNovel, and Google sign-in said it was missing.
- **Hide blocked authors' books** no longer freezes the screen while it refreshes the block list in the background. Searches skip the filter when nobody is blocked.

## 1.2.0

### Added

- **Community themes** adds Parchment, Midnight, Moss and Catppuccin with light and dark colors and original reader backgrounds. Go to **Patch controls > Appearance > Theme Gallery** to preview a theme. Choose an **Icon pack** separately to mix styles across the bottom bar and supported Reader and Profile controls. Some Flutter and web screens keep their stock icons.
- **Library backup** saves books and their last saved reading positions to a `.wnlibrary` file. **Restore Library backup** adds missing books, skips duplicates and keeps existing reading progress. WebNovel may sync restored books to the signed-in account. The file does not include chapter text, downloads or purchases.

Both patches are optional in Morphe. The supported input remains WebNovel **8.26.0 APKM**.

## 1.1.0

### Changed

- Patches now target WebNovel **8.26.0**. Patch 8.24.2 with 1.0.9 or earlier.
- **WebNovel GmsCore compatibility** skips the Credential Manager sign-in that WebNovel 8.26.0 tries first, which only Google Play services can answer. Google sign-in uses the classic flow through GmsCore, as in 8.24.2.
- **Material You colors** recolors the selected tab's icon and indicator in WebNovel's new bottom bar and side navigation rail.
- **Main navigation controls** reorders and hides bottom-bar tabs only. The side navigation rail that WebNovel 8.26.0 shows on wide windows keeps its stock order.

## 1.0.9

### Changed

- **Copy and translate** now adds a **Translate** button to book reviews, review replies and chapter and paragraph comments. It sits beside Like by default. **Patch controls > Comments > Translate button** moves it into the ⋯ menu or the paragraph-comment long-press menu instead. The separate Copy item is gone; copy the translation from the translation window.

### Fixed

- Long-pressing a book's details page opens the synopsis when the book was opened from search or another Flutter page. Before, nothing happened there.
- Long-pressing a review preview on a book's details page no longer also opens that review after the synopsis appears.

## 1.0.8

### Added

- **Patch controls > Accounts > Blocked accounts** opens WebNovel's own list of users you blocked. Tap one to open their profile and unblock them.

### Fixed

- **Hide blocked authors' books** no longer stops tag and genre results from loading. When every book on a page was by blocked authors, the list showed "No results" and stopped. It now skips to the next page.

## 1.0.7

### Added

- **GIF search providers** lets you switch the comment GIF picker between KLIPY, WebNovel's own provider, and GIPHY under **Patch controls > GIFs**. GIPHY needs your own free API key, which stays on your device. Tenor is not offered because Google shut its API down on June 30, 2026.

## 1.0.6

### Added

- **Hide blocked authors' books** removes books by users you blocked from tag and genre results, in both the native and Flutter screens. Searching for a book by name still finds it. It reads your block list and each blocked user's book list through WebNovel's own requests, so it needs you to be signed in. Blocks made in the app apply to the next results; blocks made on the website can take up to a minute.

## 1.0.5

### Added

- **AMOLED dark theme** turns the main dark mode background, bottom bar, reader pages and reader header pure black while WebNovel's dark mode is on. Switch it under **Patch controls > Appearance**; it starts on and works with or without **Material You colors**. Cards, dialogs, reader menus and Flutter/WebView screens keep their stock colors, and downloaded reader-theme artwork is replaced by black while it is active.

## 1.0.4

### Added

- **Copy and translate** shows a book's synopsis in a selectable dialog when you long-press its details page. Select any part, such as a Discord or Patreon link, or use **Copy** or **Translate**. Wait until the details page has loaded before long-pressing.

### Known issues

- The full author's note sheet at the end of a chapter opens, but its text still cannot be selected.

## 1.0.3

### Added

- **Copy and translate** adds **Copy** and **Translate** to the long-press menu of chapter and paragraph comments and their replies, and hides **Dislike** there. Translate uses WebNovel's own machine translation and shows the result in a dialog you can copy from. Choose the target language under **Patch controls > Comments** or with **Language** in the translation dialog; the default follows the app language. The full author's note sheet becomes selectable, so Discord or Patreon links can be copied. Book reviews and book descriptions are Flutter screens and are not covered. Where WebNovel shows no long-press menu (for example, for book moderators), neither item appears.

## 1.0.2

### Added

- **Hide popups** adds a separate **Hide Featured Works page** switch, on by default. It stops the full-screen Featured Works page at launch and its shortcut above the bottom tabs. Reopen the app after changing it.

### Fixed

- **Main navigation controls** opens Library at launch when Featured is hidden, instead of the hidden Featured page.
- **WebNovel GmsCore compatibility** no longer fails Google sign-in silently. Without an installed, enabled `app.revanced.android.gms` (MicroG RE) it explains what to install. Any other failed sign-in shows Google's error code; cancelling shows nothing.

## 1.0.1

### Added

- **Hide ads** also removes the server-driven campaign button that replaces the middle bottom tab. The app's own Writing tab returns in its place; hide it with Main navigation controls if unwanted. Restart the app after changing the switch.

## 1.0.0

### Added

- Patch controls in **Profile > Settings**, with saved choices and WebNovel-style light/dark cards.
- Ad blocking for launch promotions, reader placements, Library promoted books and daily recommendations. Library books and manual check-in remain available.
- Popup blocking for automatic campaigns, check-in prompts, ratings, notification nags and reader-exit promotions. Manual actions remain available.
- Optional Material You colors for native app surfaces, navigation and reader pages. Reader colors have an independent switch and preserve saved native presets. Android 12 or later is required.
- Main bottom-tab reordering and optional Featured, Writing and Explore hiding. Library and Profile stay reachable. Native Writing restrictions remain intact.
- Optional complete reader reward-timer disable. **Enabling it stops timer-based reading rewards.** Independent reading statistics, purchases and rewarded ads remain native. Battery savings have not been measured.
- Optional **Disable Firebase Analytics** patch using the SDK's build-time deactivation setting. Other telemetry and anti-tamper reporting remain unchanged. Repatch without it to restore the original collection policy.
- Separate UI/reader font imports and resets, retained as experimental. Further font work remains paused.
- Include rushiranpise v1.23.1 startup-signature, original-certificate and GmsCore patches in the same bundle. WebNovel GmsCore compatibility selects its dependencies automatically and defaults to the required `/BaseSignInActivity;`.
- Add explicit upstream Credits, pinned source provenance and the runtime dependency's license.

### Fixed

- WebNovel-specific Google sign-in hub routing with the required GmsCore transformation. Real Google authentication and WebNovel's authorization-code exchange remain intact. The earlier external-bundle build reached owner-confirmed login; fresh integrated-build login remains unverified.
- Reader-exit branch targets and shared insertion labels that previously caused runtime verification failures.
- Duplicate Kotlin runtime packaging that broke the external startup signature hook.
- Patch metadata generation for ambiguous bundles, missing versions and literal README descriptions.

### Release preparation

- Adopt Solo Patches branding and GitLab-native source, issue and merge-request structure.
- Prepare bounded, serial builds and signed bundle publication, with embedded signatures, a public verification key and SHA-256 checksums.
- Exclude private signing material, credentials, device research and proprietary APKs from publication inputs.

### Requirements and limits

- Target WebNovel **8.24.2** (`com.qidian.Int.reader`, publisher-signed APKM).
- Startup and Google sign-in require the included **Spoof app signature**, **GmsCore support (MicroG)** and **WebNovel GmsCore compatibility** patches. Selecting WebNovel compatibility includes its dependencies. The GmsCore default is `mainActivityName=/BaseSignInActivity;`; an installed, trusted `app.revanced.android.gms` provider remains required.
- Existing installations require the same APK signing key for data-preserving updates. Bundle signing is a separate release-authenticity mechanism.
- These patches provide no ban protection, paywall bypass, fabricated rewards or future login guarantee. Some decorative gradients, artwork and WebView/Flutter surfaces keep native colors. Comments-only notification filtering is not implemented.
