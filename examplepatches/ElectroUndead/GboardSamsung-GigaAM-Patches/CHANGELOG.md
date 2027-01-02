## [4.28.0](https://github.com/vortexnode/GboardSamsung/compare/v4.27.2...v4.28.0) (2026-12-30)

### ✨ New Features

* **Emojis, stickers & GIFs Panel (#113):** Merged Tab Order and Disable GIFs & Stickers into one unified patch and settings screen. Added individual visibility toggles for each tab (Emojis, GIFs, Stickers, Emoticons, Custom symbols) with a guard keeping at least one tab visible, plus a smart toggle to block background loading, toolbar buttons, and suggestions separately for hidden GIFs or stickers (with automatic migration of old settings and backups).
* **Selected-Text Search on Spacebar Hold (#103):** Holding the spacebar while text is selected now searches that text directly (normal cursor control continues to work when nothing is selected). Added a dynamic browser and Google app picker with the ability to hide or restore unwanted browsers.
* **Redesigned Restore Screen (#103):** Rebuilt backup restore into a unified One UI screen without extra confirmation dialogs. Includes three modes (Merge, Replace, and advanced Custom per-setting restore with a warning), live search, collapsible module cards, Select All / Expand All buttons, and pinned Restore and Restart Gboard buttons.
* **Clipboard Search (#92):** Added an optional search button in the clipboard header (off by default) with live filtering of saved and pinned items, one-tap paste, Liquid Glass support, and automatic hiding during selection mode.
* **Per-App Keyboard Language (Experimental):** Added optional memory of the last used keyboard language per app (off by default, with a clear warning, confirmation dialog, restart banner, and reset button). Works in regular text fields, skips passwords, PINs, numbers, emails, and URLs, and never saves in Incognito.
* **Standalone AMOLED Black Patch (#114):** Split AMOLED Black into an independent patch (enabled by default) so you can apply the true black theme without installing Frosted Glass or Liquid Glass, while keeping your existing on/off state after updating.
* **Scheduled Auto-Backup (#97):** Added automatic scheduled backups of patch settings (daily, weekly, or monthly) to a chosen folder with rotation of the last 3 copies and a manual backup button.
* **Settings Reset (#97):** Added a global reset of all patch settings to defaults (without deleting your clipboard, personal dictionary, text shortcuts, themes, or sound packs) plus local reset buttons in key settings sections.
* **Top Gradient in Key Press Effects:** Added a top-edge gradient option for key color effects that starts at the top border and fades smoothly downward without covering the bottom key shadow.

### 🐛 Bug Fixes

* **Floating Restart Bar:** Added a non-dismissible floating restart bar at the bottom of patch settings with a change counter and Restart button (stays pinned across sections and shifts the keyboard preview button); Frosted Glass and Liquid Glass now use this bar instead of forcing a restart on every toggle.
* **Settings Organization & Alphabetical Sorting:** Moved Second Toolbar and Split Keyboard into Typing & Utilities, promoted the Disable Enter in one-handed mode toggle higher inside Long-press quick actions, and all subsection items now sort alphabetically for the active UI language.
* **Text Shortcuts Overhaul:** Turned the quick-add window from the keyboard into a smooth native overlay without flicker or focus loss, with full typing support (Shift, layouts, spacebar swipe, cursor), an All Shortcuts button, refreshed button sizing and colors, and localized Cancel buttons across all 20 languages. Added a preview card with 3 compressed video demos per trigger mode, fixed Backspace undo after auto-replace, protected selected text, and hid the suggestion chip during selection.
* **Clipboard Instant Clear & Pinning (#97):** Clear unpinned now empties the list immediately with a smooth dissolve animation without closing and reopening the clipboard. Pinning and unpinning items now reflects in the list right away instead of snapping back until reopened.
* **Key Press Effects (#111):** Fixed key press effects not appearing when typing if the patch was installed without Manual Incognito Mode, and made effects behave more reliably during fast two-handed typing.
* **AMOLED Black:** Restored the colored Rambler microphone animation during voice recording without losing the pure black keyboard background, and fixed clipboard cards randomly turning solid black while scrolling.
* **Frosted Glass:** Added system navigation bar blur on Xiaomi HyperOS CN / MIUI, and fixed Second Toolbar background tinting when Key Press Effects are enabled.
* **Globe Key, Shift Case Cycling & Backup:** Fixed an empty key appearing to the left of the spacebar when globe hiding is off in both patch and stock Gboard settings. Fixed cursor jumps when changing word case with Shift while the cursor is inside a word. Added OCR settings to backup/restore so restored settings apply right away.
* **Morphe Manager Compatibility (#110):** Fixed patching compatibility with Morphe Manager 2.14.0-dev.1 and Patcher 2.10.0-dev.1.

### 🔧 Improvements

* **Closed Issues:** #92, #97, #103, #110, #111, #113, #114.
* **Highlights:** Major feature release: unified Emojis, stickers & GIFs Panel with per-tab hiding, selected-text search on spacebar hold, redesigned 3-mode Restore screen, clipboard search, experimental per-app keyboard language, standalone AMOLED Black patch, scheduled auto-backup, global reset, floating restart bar, and alphabetical settings sorting across all 20 languages.

## [4.27.2](https://github.com/vortexnode/GboardSamsung/compare/v4.27.0...v4.27.2) (2026-12-24)

### 🐛 Bug Fixes

* **Battery & Performance Optimization:** Polished Liquid Glass mode and fixed excessive battery drain, including when Liquid Glass is used together with the Second Toolbar, as well as background drain after closing the keyboard or minimizing the settings screen. Tilt reflections and visual effects now pause immediately when the keyboard is hidden.
* **AMOLED Black on Android 15:** Fixed a crash that could occur on some Android 15 devices (including TECNO) when using AMOLED Black mode.
* **Liquid Glass Bottom Bar:** Fixed the navigation bar strip turning semi-transparent on devices that don't support system blur (such as some Infinix models).

### 🔧 Improvements

* **Highlights:** Important maintenance update focused on battery life, smoother Liquid Glass performance, and stability fixes for Android 15 and devices without system blur.

## [4.27.1](https://github.com/vortexnode/GboardSamsung/compare/v4.27.0...v4.27.1) (2026-12-24)

### 🐛 Bug Fixes

* **Battery & Performance Optimization:** Polished Liquid Glass mode and fixed excessive battery drain, including when Liquid Glass is used together with the Second Toolbar, as well as background drain after closing the keyboard or minimizing the settings screen. Tilt reflections and visual effects now pause immediately when the keyboard is hidden.
* **AMOLED Black on Android 15:** Fixed a crash that could occur on some Android 15 devices (including TECNO) when using AMOLED Black mode.
* **Liquid Glass Bottom Bar:** Fixed the navigation bar strip turning semi-transparent on devices that don't support system blur (such as some Infinix models).

### 🔧 Improvements

* **Highlights:** Important maintenance update focused on battery life, smoother Liquid Glass performance, and stability fixes for Android 15 and devices without system blur.

## [4.27.0](https://github.com/vortexnode/GboardSamsung/compare/v4.26.0...v4.27.0) (2026-12-23)

### ✨ New Features

* **custom-sounds:** perceptual volume curve and in-place pack preview (4.27.0-test20) ([bf59ab6](https://github.com/vortexnode/GboardSamsung/commit/bf59ab632650791b1b8d44bec55454b07ba1cc23))
* **diagnostics:** add Logcat diagnostics screen in More settings (4.27.0-test4) ([203e03a](https://github.com/vortexnode/GboardSamsung/commit/203e03a8aec6d929bc6b39f7e4c156944b1889f5))
* **diagnostics:** expand log report and crash buffer capture (4.27.0-test19) ([91759cc](https://github.com/vortexnode/GboardSamsung/commit/91759cc4bdb0d9eb2ebe6984f1f5b908d9edb4e9))
* **haptics:** simplify Samsung One UI profile, add cursor swipe vibration, log stock sync (4.27.0-test11) ([d52821d](https://github.com/vortexnode/GboardSamsung/commit/d52821d46863064ecf595ed6badecd21fb8710b1))
* **liquid-glass:** gate custom popup opacity slider behind opt-in toggle (off by default) ([#88](https://github.com/vortexnode/GboardSamsung/issues/88)) (4.27.0-test15) ([a194d4b](https://github.com/vortexnode/GboardSamsung/commit/a194d4b040597da835468740a2625ab0c5a75b42))
* **release:** v4.27.0 ([e749553](https://github.com/vortexnode/GboardSamsung/commit/e749553f38db4973e472397894435a676eaf677c))
* **shift-case,number-hints:** add selection-only toggle ([#96](https://github.com/vortexnode/GboardSamsung/issues/96)) and hide Unicode/Arabic digits in top row (4.27.0-test18) ([57851f7](https://github.com/vortexnode/GboardSamsung/commit/57851f7e2d9738241fcb377432da996ded8b1c92))

### 🐛 Bug Fixes

* **custom-sounds:** lazily init previewHandler for JVM unit tests (4.27.0-test20) ([0331161](https://github.com/vortexnode/GboardSamsung/commit/0331161304117abd59fc21cb194fb85a8cc17903))
* **custom-theme:** reuse targetPreferences helper to preserve settings access baseline (4.27.0-test17) ([e9f2ac8](https://github.com/vortexnode/GboardSamsung/commit/e9f2ac8f2fa257f0cff06065e1c73f69b46f869a))
* **diagnostics:** catch IOException when saving crash report ([c14fa4b](https://github.com/vortexnode/GboardSamsung/commit/c14fa4b77c040fb57f097acb619fd4d11110b963))
* **diagnostics:** expose public version getters on GboardWhatsNewSheet ([7e0a14e](https://github.com/vortexnode/GboardSamsung/commit/7e0a14eca3e97695fded7a0988e0966b78e68576))
* **haptics:** softer Samsung One UI profile (50065/50025 + USAGE_IME) (4.27.0-test13) ([006b935](https://github.com/vortexnode/GboardSamsung/commit/006b935cf0478e8720f7682da27326b7f9c299d8))
* **haptics:** stop cursor tick at text boundary and map function keys to Samsung 50075 (4.27.0-test12) ([effb40c](https://github.com/vortexnode/GboardSamsung/commit/effb40c035c66cccf957f2647bac816d8813fca5))
* **haptics:** use exact honeyboard SemHaptic IDs (50025/50065/50075) & USAGE_TOUCH (4.27.0-test10) ([2a108dc](https://github.com/vortexnode/GboardSamsung/commit/2a108dcc608d96da244cda31c0fc858d88dc5f1e))
* **haptics:** use TYPE_TOUCH, soften Delete hold, redesign haptics UI & move Delete hold vibration toggle (4.27.0-test8) ([cc21b4c](https://github.com/vortexnode/GboardSamsung/commit/cc21b4c9419029f798cfc3a0b7ef0a366f0f3385))
* **liquidglass:** stop 30Hz tilt sensor thrashing via per-root tracking (4.27.0-test6) ([e9d422b](https://github.com/vortexnode/GboardSamsung/commit/e9d422b32c544e713fa655b679ed06152e21c99e))
* **search-index:** match Shift Case selection-only entry order to screen section (4.27.0-test18) ([c8d59e0](https://github.com/vortexnode/GboardSamsung/commit/c8d59e0968275d60dd9ddd12d94db843ffd0a9d5))
* **second-toolbar,custom-theme:** stabilize Liquid Glass scrim and restore stock theme on disable (4.27.0-test17) ([4823e8d](https://github.com/vortexnode/GboardSamsung/commit/4823e8d3c0b94be37142c7307f972f4a7aca7285))
* **settings,changelog:** fix main Patches teal dot, rename section to Typing & Utilities, trim Log note ([7dbfbc8](https://github.com/vortexnode/GboardSamsung/commit/7dbfbc8ebc8dc1f1385747712a123a4a7289882e))
* **shift-case,amoled:** default off + ACTION_DOWN intercept ([#89](https://github.com/vortexnode/GboardSamsung/issues/89)), guard AMOLED nav bar & listeners (4.27.0-test16) ([f2f1e64](https://github.com/vortexnode/GboardSamsung/commit/f2f1e64bfa236f6a7bbb95d22164d2e98230b7d9))
* **sounds,liquid-glass:** preload sound pack ([#95](https://github.com/vortexnode/GboardSamsung/issues/95)), keycode role detection ([#94](https://github.com/vortexnode/GboardSamsung/issues/94)), popup opacity slider ([#88](https://github.com/vortexnode/GboardSamsung/issues/88)) (4.27.0-test14) ([301d944](https://github.com/vortexnode/GboardSamsung/commit/301d9448246f219d3a86e18f37856fd33c056196))
* **whatsnew,highlights:** in-app 20-locale platinum card, move AMOLED video, add v4.27.0 NEW dots ([d7c152f](https://github.com/vortexnode/GboardSamsung/commit/d7c152f981d2785676d0b0d519a95e50b05dc7d7))

## [4.26.0](https://github.com/vortexnode/GboardSamsung/compare/v4.25.1...v4.26.0) (2026-12-21)

### ✨ New Features

* **about:** simplify info card and add Vortex Node credits footer (4.26.0-test5) ([abc14dd](https://github.com/vortexnode/GboardSamsung/commit/abc14dd747f3093bc5f22797e4581456a9d58374))
* **emoji-bar:** add One UI per-app picker for fast-access emoji bar [4.26.0-test12] ([1465eb3](https://github.com/vortexnode/GboardSamsung/commit/1465eb3b6507c907465dc2b8a9fa6a6a648ea2cc))
* **emoji-kitchen:** add Emoji Kitchen Browse ([#84](https://github.com/vortexnode/GboardSamsung/issues/84)) and harden key effects ([#80](https://github.com/vortexnode/GboardSamsung/issues/80), [#83](https://github.com/vortexnode/GboardSamsung/issues/83)) [4.26.0-test11] ([1a0db3c](https://github.com/vortexnode/GboardSamsung/commit/1a0db3c49e7cd201868090fb4f8fa7293fb2b751))
* **fast-access-bar,ui:** exact One UI 8 switch width, QUERY_ALL_PACKAGES, restart badge and toolbar title (4.26.0-test14) ([028f8cd](https://github.com/vortexnode/GboardSamsung/commit/028f8cdcf14d2fd1ae94c00e37ade4c8c94ac095))
* **fast-access-bar,ui:** One UI blue, cached lazy icons, visible cursor and stable keyboard layout (4.26.0-test17) ([49222e4](https://github.com/vortexnode/GboardSamsung/commit/49222e404a0f2ee9c3a0261a8eb248d75b06bd20))
* hook onUpdateCursorAnchorInfo for near-cursor loupe and disable conflicting center-lock (4.26.0-test19) ([09f3beb](https://github.com/vortexnode/GboardSamsung/commit/09f3bebacffab818721edbca7a4ddab0e862a832))
* **liquid-glass:** allow Keys Cafe key effects ([#78](https://github.com/vortexnode/GboardSamsung/issues/78)) [4.26.0-test7] ([2cf6596](https://github.com/vortexnode/GboardSamsung/commit/2cf65963ad9c64dfa2b5fb86cd379724c019415e))
* localize top emoji bar (20 locales) and add near-cursor circular magnifier option (4.26.0-test18) ([d75c692](https://github.com/vortexnode/GboardSamsung/commit/d75c69259219f57a885f0ba9693d36169534baaf))
* **settings:** port SBrowserX-style What's New, History, About and Support UI (4.26.0-dev) ([d685e8b](https://github.com/vortexnode/GboardSamsung/commit/d685e8b7036a596fd87313d28645e34bb1a2e3b9))
* **settings:** streamline bottom section and polish About dialog (4.26.0-test4) ([11e2fec](https://github.com/vortexnode/GboardSamsung/commit/11e2fec7146241981ac86434a4c23409c7d58688))
* **ui,fast-access-bar:** One UI 8 switches, unified list card, stock guard and search UX (4.26.0-test13) ([8c50df0](https://github.com/vortexnode/GboardSamsung/commit/8c50df0b1a6549c533cd50e0ba122e15f2ebc3ea))

### 🔧 Improvements

* **fast-access-bar),fix(ui:** 120fps bitmap icons + paging and exact One UI 8 switch inset (4.26.0-test16) ([5987f01](https://github.com/vortexnode/GboardSamsung/commit/5987f01b803d69f7a2c3a3337e3dee612b3ba74a))

### 🐛 Bug Fixes

* add fast access bar entry to settings search index snapshot (4.26.0-test18) ([e3a6f02](https://github.com/vortexnode/GboardSamsung/commit/e3a6f02afe1383933835efe2afc0aed7c556864d))
* **fast-access-bar:** use GboardPatchesSettings runtime contract (4.26.0-test12) ([c0e60cb](https://github.com/vortexnode/GboardSamsung/commit/c0e60cb29b1d7f1f693435cb555a13d92f996879))
* **flag-family:** move EMOJI_KITCHEN_BROWSE to ALL_FLAG_FAMILY_RUNTIME_CALLS [4.26.0-test11] ([437cfd9](https://github.com/vortexnode/GboardSamsung/commit/437cfd9136b21db33e08ff73e9a70c226525c5b3))
* **frosted-glass:** cap chip and key opacity by original alpha ([#71](https://github.com/vortexnode/GboardSamsung/issues/71)) (4.26.0-test6) ([c2ef1d7](https://github.com/vortexnode/GboardSamsung/commit/c2ef1d7272f19d5d1c8ccc207aa4dc6eef160132))
* **keyeffects:** ignore empty taps ([#80](https://github.com/vortexnode/GboardSamsung/issues/80)) and add delete-hold feedback ([#81](https://github.com/vortexnode/GboardSamsung/issues/81)) ([1b50aae](https://github.com/vortexnode/GboardSamsung/commit/1b50aae5bdbbdc0339d843e3a8097009f355a6b8))
* **liquidglass,keyeffects:** clip underlay to key gaps, keep color under glass shader, release goo on pickers ([#78](https://github.com/vortexnode/GboardSamsung/issues/78)) ([0c4ad56](https://github.com/vortexnode/GboardSamsung/commit/0c4ad568013b0922881614c5a4121d77e60714ae))
* **settings:** fix empty UI strings and adapt dialogs to native GboardSamsung palette ([6eb39af](https://github.com/vortexnode/GboardSamsung/commit/6eb39af2335b23a19eda0d77eca6152604d032b7))
* **settings:** restore unit test guards for SBrowserX UI overlay ([e6a720d](https://github.com/vortexnode/GboardSamsung/commit/e6a720dc50c47e3dbcd55e02cfb2eae112e8e961))
* **top-row:** vertically center letters when number hints are hidden ([#76](https://github.com/vortexnode/GboardSamsung/issues/76)) ([d9d0818](https://github.com/vortexnode/GboardSamsung/commit/d9d08180d72bf81c1e508935f68dc0ebb39208ae))
* **ui,fast-access-bar:** exact pixel-measured One UI 8 switch size and [#0](https://github.com/vortexnode/GboardSamsung/issues/0)B66FF accent (4.26.0-test15) ([93f8080](https://github.com/vortexnode/GboardSamsung/commit/93f80809f4228a322e7c61d50e55f422f6c2e9e8)), closes [#0B66FF](https://github.com/vortexnode/GboardSamsung/issues/0B66FF)
* unify magnifier pill style, tighten cursor gap, refine caret (4.26.0-test20) ([824b438](https://github.com/vortexnode/GboardSamsung/commit/824b438a9d70dba8cb791955a68202a8074721ea))
* update settings search index snapshot for near-cursor magnifier (4.26.0-test18) ([dab797b](https://github.com/vortexnode/GboardSamsung/commit/dab797be6034131ec70764ca1bfe8f162d84a789))
* use Morphe classDefForEach API in GboardCursorAnchorInfoBytecodePatch (4.26.0-test19) ([8aaa012](https://github.com/vortexnode/GboardSamsung/commit/8aaa012199b6994970f208b51369c7c9cbdccc78))

## [4.25.1](https://github.com/vortexnode/GboardSamsung/compare/v4.25.0...v4.25.1) (2026-12-17)

### Hotfix

* **Hide Top Row Number Hints (#72):** Fixed the issue where native Gboard 0-9 digit hints stayed visible when toggled. The patch and setting have been renamed to **Hide Top Row Number Hints** across all 20 locales and the toggle logic is now inverted for clarity: off by default (stock Gboard behavior with digit hints visible), and turning it on hides only the top-row 0-9 digit hints while keeping all other symbol hints on the second and third rows unchanged. The What's New dialog also shows once on update from 4.25.0.

## [4.25.0](https://github.com/vortexnode/GboardSamsung/compare/v4.24.0...v4.25.0) (2026-12-17)

### ✨ New Features

* **Liquid Glass:** Requested by M@D--->M@X, integrated a completely new translucent glass-style key design with crisp edge highlights, soft refraction, centered suggestion chips, glass second toolbar buttons, and translucent long-press popups (off by default)
* **Translate Glow:** Standalone animated glow patch for the active Translate mode, independent of Liquid Glass (off by default)
* **Shift Case Cycling:** Microsoft SwiftKey port to cycle word case (`word -> Word -> WORD -> word`) directly with the Shift key
* **Hide Long-Press Accents:** Removes diacritic popups on letters while keeping digits, punctuation, and Cyrillic ё/й (#70)
* **Hide Top Row Number Hints:** Hides native 0-9 digit hints on the top letter row while keeping all other symbol hints unchanged (#72)
* **Patches Settings Redesign:** Airy standalone cards, smooth entrance animation, clearer section names, standalone AMOLED Black toggle, duplicated stock vibration strength slider, and 3 distinct row styles showing which settings have sub-options inside
* **Highlight Dots:** Teal indicator dots now stay visible until their timer expires or you mark all items as viewed

### 🐛 Bug Fixes

* **Emoji Fast-Access Bar:** Lifted the app restriction for the emoji fast-access bar (#61)
* **Circle to Search:** Fixed the search action key behavior in Circle to Search (#64)
* **Clipboard:** Fixed clipboard card transparency on Frosted Glass (#71)
* **Toolbar Localization:** Toolbar icon labels now match the active keyboard layout language
* **Spacebar Gestures:** Smoother cursor movement and more accurate edge auto-repeat
* **Quick Paste:** Fixed quick-paste detection on matching buttons across all layouts

### Closed Issues

* #61, #64, #65, #70, #71, #72, #73

## [4.25.0](https://github.com/vortexnode/GboardSamsung/compare/v4.24.0...v4.25.0) (2026-12-17)

### Features

* **Liquid Glass:** Requested by M@D--->M@X, integrated a completely new translucent glass-style key design with crisp edge highlights, soft refraction, centered suggestion chips, glass second toolbar buttons, and translucent long-press popups (off by default)
* **Translate Glow:** Standalone animated glow patch for the active Translate mode, independent of Liquid Glass (off by default)
* **Shift Case Cycling:** Microsoft SwiftKey port to cycle word case (`word -> Word -> WORD -> word`) directly with the Shift key
* **Hide Long-Press Accents:** Removes diacritic popups on letters while keeping digits, punctuation, and Cyrillic ё/й (#70)
* **Top Row Number Hints:** Adds clean corner digit hints with long-press 0-9 without duplicating stock hints (#72)
* **Patches Settings Redesign:** Airy standalone cards, smooth entrance animation, clearer section names, standalone AMOLED Black toggle, duplicated stock vibration strength slider, and 3 distinct row styles showing which settings have sub-options inside
* **Highlight Dots:** Teal indicator dots now stay visible until their timer expires or you mark all items as viewed

### Bug Fixes

* **Emoji Fast-Access Bar:** Lifted the app restriction for the emoji fast-access bar (#61)
* **Circle to Search:** Fixed the search action key behavior in Circle to Search (#64)
* **Clipboard:** Fixed clipboard card transparency on Frosted Glass (#71)
* **Toolbar Localization:** Toolbar icon labels now match the active keyboard layout language
* **Spacebar Gestures:** Smoother cursor movement and more accurate edge auto-repeat
* **Quick Paste:** Fixed quick-paste detection on matching buttons across all layouts

### Closed Issues

* #61, #64, #65, #70, #71, #72, #73

## [4.24.0](https://github.com/vortexnode/GboardSamsung/compare/v4.23.0...v4.24.0) (2026-12-11)

### ✨ New Features

* **gboard:** add Disable GIFs & Stickers patch ([#67](https://github.com/vortexnode/GboardSamsung/issues/67)) ([f922795](https://github.com/vortexnode/GboardSamsung/commit/f9227958518652116ae13f09891f9bb0dd74b79e))
* **secondtoolbar:** port Second Toolbar Row without toprowswipe ([8e01458](https://github.com/vortexnode/GboardSamsung/commit/8e0145885a03791b9d5f2ddb4ee8b24dee17a373))
* **spacebarlogo:** port G Logo on Spacebar (Option 1 with chevrons) ([b01c272](https://github.com/vortexnode/GboardSamsung/commit/b01c27276dc6fd0981059d1ab63b12f71349db5e))
* **upstream:** port Enable OCR / Scan Text (step 2) ([d4e32a3](https://github.com/vortexnode/GboardSamsung/commit/d4e32a3ca8dd095859b340a566be14d9f70bcf50))
* **upstream:** step 1 fixes ([25f077f](https://github.com/vortexnode/GboardSamsung/commit/25f077fb8314a5554e6cef048c4bdaecf391c2d0))
* **v4.24.0:** track all restart changes, highlight new items, update WhatsNew ([fc32505](https://github.com/vortexnode/GboardSamsung/commit/fc3250504d979c24b239e551633b8f70972c612e))

### 🐛 Bug Fixes

* **bindings:** add ocr bindings to gboard-version-bindings.json ([a55b127](https://github.com/vortexnode/GboardSamsung/commit/a55b12745e83620b89bdffa8a17dc1978728b0de))
* **build:** import MessageDigest and Base64 in extension build.gradle.kts ([4dbb28e](https://github.com/vortexnode/GboardSamsung/commit/4dbb28ecf3126e748abbce1cb97876b39288b008))
* **gboard:** fix DisableGifsStickers test and return to app after quick shortcut dialog ([8d126eb](https://github.com/vortexnode/GboardSamsung/commit/8d126ebee18131ac90c652182832491ca7ee2c93))
* **gboard:** fix GboardFlagFamilyComposer entry for Disable GIFs & Stickers ([57f4e7c](https://github.com/vortexnode/GboardSamsung/commit/57f4e7c73839e3581b96df8cf1a699911a8f1bfc))
* **i18n:** add 20 locales for Rambler Auto Stop ([dcb19e6](https://github.com/vortexnode/GboardSamsung/commit/dcb19e6d44152041084ee75e1d7bad822dfdfed9))
* **i18n:** refine WhatsNew v4.24.0 wording across all 20 locales and update UPSTREAM_COMMIT ([df43e25](https://github.com/vortexnode/GboardSamsung/commit/df43e2529ce061b98ecfa435e8e2344de233e3ab))
* **registry:** remove duplicate Suppress annotation ([be3cbeb](https://github.com/vortexnode/GboardSamsung/commit/be3cbeb9b7aaf823f4897171c2e3ba9a1c7644a0))
* **secondtoolbar:** resolve compilation errors and add round chip backgrounds ([390771a](https://github.com/vortexnode/GboardSamsung/commit/390771ae9b9ee605dc2f93d44d8aec87ad99adff))
* **secondtoolbar:** sample live header color instead of cloning ConstantState ([27fd4fc](https://github.com/vortexnode/GboardSamsung/commit/27fd4fcaeceb5677ce0ee29d4c06d2268d643065))
* **step2:** split GboardSettingsTextCatalog per locale for lint ([7ad3b91](https://github.com/vortexnode/GboardSamsung/commit/7ad3b91a6bf1141876425ec466fbd21ed24fe3e8))
* **step2:** update catalog order, contract tests, and patches-list for OCR ([f6b756b](https://github.com/vortexnode/GboardSamsung/commit/f6b756b028ab77f2c9ae645681585db1b57cebf2))
* **tests:** add GboardOcrSettings to storage access baseline ([d16f510](https://github.com/vortexnode/GboardSamsung/commit/d16f51055f8a1216971d9217a8fde852009a81f9))
* **tests:** align unit tests and restore Frosted Glass popup nav guard ([6aae3f5](https://github.com/vortexnode/GboardSamsung/commit/6aae3f50824af0c36b3bd81d0107f6bd0263bae7))
* **tests:** update contract tests and catalog sha256 ([5e1ae61](https://github.com/vortexnode/GboardSamsung/commit/5e1ae613ebdc532570ab9834ee79efb14e1f2f8c))
* **toolbarroundchips:** match menu grid chip diameter to Rambler mic (41dp) ([8bab491](https://github.com/vortexnode/GboardSamsung/commit/8bab4915a7a3542fb81b2a269cec512f3c8c0b2b))
* **wiring:** register ai_writing_tools.entrance ([61a8142](https://github.com/vortexnode/GboardSamsung/commit/61a8142de4fc7dd6bc1494a33ec542ca2a86236f))
* **writingtools:** use prod_sd_config and composer_stylization_base for GBOARD_SERVER ([043faf4](https://github.com/vortexnode/GboardSamsung/commit/043faf4a575011e50da047c2c03878a8fffbae6b))

## [4.23.0](https://github.com/vortexnode/GboardSamsung/compare/v4.22.0...v4.23.0) (2026-12-10)

### ✨ New Features

* v4.23.0 — Gboard 18.8.3 Support (41 patches) / Поддержка Gboard 18.8.3 (41 патч) ([#66](https://github.com/vortexnode/GboardSamsung/issues/66)) ([219a21a](https://github.com/vortexnode/GboardSamsung/commit/219a21a2b9ff6bfd2b33fd1715d2eb526e54f731))

## [4.22.0](https://github.com/vortexnode/GboardSamsung/compare/v4.21.0...v4.22.0) (2026-12-08)

### ✨ New Features

* v4.22.0 — Autofill Toolbar Key, Translate Cursor Fix & Community Badges / Кнопка автозаполнения, курсор в переводчике и бейджи ([#62](https://github.com/vortexnode/GboardSamsung/issues/62)) ([1908a62](https://github.com/vortexnode/GboardSamsung/commit/1908a629f2a2452bf49ce255df6c8e0f1da49faf))

## [4.21.0](https://github.com/vortexnode/GboardSamsung/compare/v4.20.0...v4.21.0) (2026-12-05)

### ✨ New Features

* Typing Statistics & Typo Analyze, full Key Effects & Sounds backup with 20-locale UI, redesigned Support & What's New, and Frosted Glass/AMOLED/Keys Cafe/Clipboard/RTL fixes ([#49](https://github.com/vortexnode/GboardSamsung/issues/49), [#51](https://github.com/vortexnode/GboardSamsung/issues/51), [#52](https://github.com/vortexnode/GboardSamsung/issues/52), [#54](https://github.com/vortexnode/GboardSamsung/issues/54), [#56](https://github.com/vortexnode/GboardSamsung/issues/56), [#58](https://github.com/vortexnode/GboardSamsung/issues/58), [#60](https://github.com/vortexnode/GboardSamsung/issues/60)) ([89c9dee](https://github.com/vortexnode/GboardSamsung/commit/89c9deed689cc4cc37fe01c096c9fff3f424ff16))

## [4.20.0](https://github.com/vortexnode/GboardSamsung/compare/v4.19.0...v4.20.0) (2026-12-03)

### ✨ New Features

* Keys Cafe-style key press effects, custom key sounds, 6 suggestion animations, 2D cursor veil & full README gallery ([#47](https://github.com/vortexnode/GboardSamsung/issues/47)) ([31f7387](https://github.com/vortexnode/GboardSamsung/commit/31f7387aef214e954883a806400a55ad52763734))

## [4.19.0](https://github.com/vortexnode/GboardSamsung/compare/v4.18.1...v4.19.0) (2026-11-30)

### ✨ New Features

* текстовые ярлыки в стиле Samsung, Enter в WhatsApp, плавная анимация подсказок и расширенный бэкап (v4.19.0) ([#45](https://github.com/vortexnode/GboardSamsung/issues/45)) ([5ac08fb](https://github.com/vortexnode/GboardSamsung/commit/5ac08fb6fc2fb9a6aa2a676469e09284e6ae0eef)), closes [#41](https://github.com/vortexnode/GboardSamsung/issues/41) [#43](https://github.com/vortexnode/GboardSamsung/issues/43) [#44](https://github.com/vortexnode/GboardSamsung/issues/44)

## [4.18.1](https://github.com/vortexnode/GboardSamsung/compare/v4.18.0...v4.18.1) (2026-11-28)

### 🐛 Bug Fixes

* стабилизирована работа кнопки Backspace в буфере обмена ([#42](https://github.com/vortexnode/GboardSamsung/issues/42)) ([24e8731](https://github.com/vortexnode/GboardSamsung/commit/24e873178fd0d800e002be4a8c1b6ca1b52197ac))

## [4.18.0](https://github.com/vortexnode/GboardSamsung/compare/v4.17.1...v4.18.0) (2026-11-28)

### ✨ New Features

* локализация Патчей на 20 языков, кнопка Backspace в буфере обмена, индикатор новинок на главной вкладке Патчи, раздел поддержки и окно «Что нового?» ([#40](https://github.com/vortexnode/GboardSamsung/issues/40)) ([16739fb](https://github.com/vortexnode/GboardSamsung/commit/16739fb5830344cbf60328a050d1948c45337c0f))

## [4.17.1](https://github.com/vortexnode/GboardSamsung/compare/v4.17.0...v4.17.1) (2026-11-24)

### 🐛 Bug Fixes

* AMOLED-чёрная тема теперь применяется и к нижней панели навигации ([#36](https://github.com/vortexnode/GboardSamsung/issues/36)) ([11fa688](https://github.com/vortexnode/GboardSamsung/commit/11fa688aacd8ad2033b9af68ae524644b4548094))

## [4.17.0](https://github.com/vortexnode/GboardSamsung/compare/v4.16.1...v4.17.0) (2026-11-24)

### ✨ New Features

* AMOLED-чёрная тема, отключение звука микрофона, кнопка очистки буфера обмена и блокировка режима одной руки по удержанию Enter ([#35](https://github.com/vortexnode/GboardSamsung/issues/35)) ([2fd2365](https://github.com/vortexnode/GboardSamsung/commit/2fd236591957ac76930226af2ce903c286942309))

## [4.16.1](https://github.com/vortexnode/GboardSamsung/compare/v4.16.0...v4.16.1) (2026-11-24)

### 🐛 Bug Fixes

* Приоритет скачивания APKM Bundle вместо обычного APK в Morphe для корректной работы расширенного голосового ввода ([#34](https://github.com/vortexnode/GboardSamsung/issues/34)) ([c74dcb4](https://github.com/vortexnode/GboardSamsung/commit/c74dcb45a133e72e5e2d514a7aaa499505bf129c))

## [4.16.0](https://github.com/vortexnode/GboardSamsung/compare/v4.15.1...v4.16.0) (2026-11-24)

### ✨ New Features

* 2D-курсор пробелом (влево/вправо/вверх/вниз, логика Samsung и Gboard — точнее и без ложных срабатываний), подсветка новых настроек (0–10 дней) и патч Disable Play Store updates ([#33](https://github.com/vortexnode/GboardSamsung/issues/33)) ([ee8c65a](https://github.com/vortexnode/GboardSamsung/commit/ee8c65a10acbb1aef4d0d7965e4434023366d801))

## [4.15.1](https://github.com/vortexnode/GboardSamsung/compare/v4.15.0...v4.15.1) (2026-11-23)

### 🐛 Bug Fixes

* исправить показ Toast-уведомления в настройках языка и очистить репозиторий от временных файлов ([#32](https://github.com/vortexnode/GboardSamsung/issues/32)) ([d24255f](https://github.com/vortexnode/GboardSamsung/commit/d24255fc238d33f3e4835626c49661a93a1c3614))

## [4.15.0](https://github.com/vortexnode/GboardSamsung/compare/v4.14.0...v4.15.0) (2026-11-23)

### ✨ New Features

* добавить 3 режима свайпа по пробелу (Samsung One UI, Gboard, Свободное переключение) с превью и исправить порядок при 4+ языках ([#31](https://github.com/vortexnode/GboardSamsung/issues/31)) ([26c95ca](https://github.com/vortexnode/GboardSamsung/commit/26c95ca6568afac3b17cabdf3bd8c959d51b2cec))

## [4.14.0](https://github.com/vortexnode/GboardSamsung/compare/v4.13.0...v4.14.0) (2026-11-23)

### ✨ New Features

* перевести экран «Для разработчиков» на русский язык (RU/EN) ([#30](https://github.com/vortexnode/GboardSamsung/issues/30)) ([e09aaf8](https://github.com/vortexnode/GboardSamsung/commit/e09aaf8d6c5d7748bb7ae34123cee95c916987f6))

## [4.13.0](https://github.com/vortexnode/GboardSamsung/compare/v4.12.0...v4.13.0) (2026-11-23)

### ✨ New Features

* локализовать пункт «Патчи» в главном меню настроек Gboard (RU/EN) ([#29](https://github.com/vortexnode/GboardSamsung/issues/29)) ([78ae20a](https://github.com/vortexnode/GboardSamsung/commit/78ae20ad356a5d91724c1c6fa6b186187f4cb65a))

## [4.12.0](https://github.com/vortexnode/GboardSamsung/compare/v4.11.0...v4.12.0) (2026-11-23)

### ✨ New Features

* добавить «Буфер обмена Samsung», поправить иконки приложения и логотип в README ([#25](https://github.com/vortexnode/GboardSamsung/issues/25)) ([c758ace](https://github.com/vortexnode/GboardSamsung/commit/c758acef8ef076b9b168c530a4b7681835cfa624))

## [4.11.0](https://github.com/vortexnode/GboardSamsung/compare/v4.10.0...v4.11.0) (2026-11-23)

### ✨ New Features

* добавить патч Custom App Icon со светлой и тёмной адаптивной иконкой GboardSamsung ([#23](https://github.com/vortexnode/GboardSamsung/issues/23)) ([934eb46](https://github.com/vortexnode/GboardSamsung/commit/934eb467d975d3ca2302d19ed251d678e31144dc))

## [4.10.0](https://github.com/vortexnode/GboardSamsung/compare/v4.9.2...v4.10.0) (2026-11-22)

### ✨ New Features

* добавить отдельный переключатель фиксированной круглой подложки для кнопки меню ⊞ ([#19](https://github.com/vortexnode/GboardSamsung/issues/19)) ([7517a20](https://github.com/vortexnode/GboardSamsung/commit/7517a20f8ebd862181e7fc93a84815c09fd088ea))

## [4.9.2](https://github.com/vortexnode/GboardSamsung/compare/v4.9.1...v4.9.2) (2026-11-22)

### 🐛 Bug Fixes

* распознавать дефолтную динамическую тему Gboard на Android 12+ ([#18](https://github.com/vortexnode/GboardSamsung/issues/18)) ([55704ea](https://github.com/vortexnode/GboardSamsung/commit/55704eafadc81f0b3e1b54b2ec4735dc1a5012c9))

## [4.9.1](https://github.com/vortexnode/GboardSamsung/compare/v4.9.0...v4.9.1) (2026-11-22)

### 🐛 Bug Fixes

* распознавать префикс silk: для динамической темы подложек тулбара ([#17](https://github.com/vortexnode/GboardSamsung/issues/17)) ([9e90f85](https://github.com/vortexnode/GboardSamsung/commit/9e90f856f35a199928778a7f27903df4a21827e7))

## [4.9.0](https://github.com/vortexnode/GboardSamsung/compare/v4.8.1...v4.9.0) (2026-11-22)

### ✨ New Features

* адаптировать цвет подложек тулбара под динамическую и стандартные темы ([#16](https://github.com/vortexnode/GboardSamsung/issues/16)) ([5dade1f](https://github.com/vortexnode/GboardSamsung/commit/5dade1f5c19aadc945b1214d16786a724aeff6f8))

## [4.8.1](https://github.com/vortexnode/GboardSamsung/compare/v4.8.0...v4.8.1) (2026-11-22)

### 🐛 Bug Fixes

* исправить отображение круглых подложек тулбара при 3–5 элементах и увеличить диаметр ([#15](https://github.com/vortexnode/GboardSamsung/issues/15)) ([18a8abf](https://github.com/vortexnode/GboardSamsung/commit/18a8abf06fcd9f811600668faaa79f33e8d4d514))

## [4.8.0](https://github.com/vortexnode/GboardSamsung/compare/v4.7.0...v4.8.0) (2026-11-22)

### ✨ New Features

* add independent Toolbar Round Chips patch ([cf36fec](https://github.com/vortexnode/GboardSamsung/commit/cf36fecd457ce43183a15da2001b6441b32b6b76))

## [4.7.0](https://github.com/vortexnode/GboardSamsung/compare/v4.6.1...v4.7.0) (2026-11-22)

### ✨ New Features

* render spacebar language chevrons with ViewOverlay ([7bfe7ca](https://github.com/vortexnode/GboardSamsung/commit/7bfe7ca9a08f3a0e4e84f951bc2e901f5fe8f68f))

## [4.6.1](https://github.com/vortexnode/GboardSamsung/compare/v4.6.0...v4.6.1) (2026-11-22)

### 🐛 Bug Fixes

* respect fixed spacebar label padding ([aa36659](https://github.com/vortexnode/GboardSamsung/commit/aa3665967a1f2d840637af54625ada9f11422f24))
* support wrap-content spacebar labels for chevrons ([6821493](https://github.com/vortexnode/GboardSamsung/commit/6821493006f21a091d7f5c286d2fb40631c0505a))

## [4.6.0](https://github.com/vortexnode/GboardSamsung/compare/v4.5.1...v4.6.0) (2026-11-22)

### ✨ New Features

* add optional spacebar language chevrons ([e88e55b](https://github.com/vortexnode/GboardSamsung/commit/e88e55b345aae28eafb3520de2ed73523e1f5b98))

### 🐛 Bug Fixes

* register independent spacebar chevron runtime contract ([2345ce1](https://github.com/vortexnode/GboardSamsung/commit/2345ce1db9ecf5e471ee138e6188cd8fcd49852f))

## [4.5.1](https://github.com/vortexnode/GboardSamsung/compare/v4.5.0...v4.5.1) (2026-11-22)

### 🐛 Bug Fixes

* correct Gradle credentials ignore guidance ([455b522](https://github.com/vortexnode/GboardSamsung/commit/455b5220b388eb4a2d0ab313f52ec50cd8c99693))

## [4.5.0](https://github.com/vortexnode/GboardSamsung/compare/v4.4.5...v4.5.0) (2026-11-22)

### ✨ New Features

* add spacebar language chevrons toggle ([73deea6](https://github.com/vortexnode/GboardSamsung/commit/73deea69201b816933c93ddaa4417f79e91b9ca5))

## [4.4.5](https://github.com/vortexnode/GboardSamsung/compare/v4.4.4...v4.4.5) (2026-11-21)

## [4.4.4](https://github.com/vortexnode/GboardSamsung/compare/v4.4.3...v4.4.4) (2026-11-21)

## [4.4.3](https://github.com/vortexnode/GboardSamsung/compare/v4.4.2...v4.4.3) (2026-11-21)

## [4.4.2](https://github.com/vortexnode/GboardSamsung/compare/v4.4.1...v4.4.2) (2026-11-21)

### 🐛 Bug Fixes

* **release:** publish docs-classified source updates ([ff68fcf](https://github.com/vortexnode/GboardSamsung/commit/ff68fcf7a1ff04ab0a2c38f403e6a671f2102008))

## [4.4.1](https://github.com/vortexnode/GboardSamsung/compare/v4.4.0...v4.4.1) (2026-11-21)

### 🐛 Bug Fixes

* restore project integrity after package rename import ([8df756d](https://github.com/vortexnode/GboardSamsung/commit/8df756d6aea1960bfaa8cadda4ba6f75bd4a9e22))

## [4.4.0](https://github.com/vortexnode/GboardSamsung/compare/v4.3.0...v4.4.0) (2026-11-21)

### ✨ New Features

* add Russian language support and spacebar gestures ([3302b4b](https://github.com/vortexnode/GboardSamsung/commit/3302b4be3f4c1e46d3d95f8c78c519dc9a44cd6b))
* localize symbols and improve spacebar cursor ([153ff5f](https://github.com/vortexnode/GboardSamsung/commit/153ff5f9e1a58994b57181fa7fb346e5479066f6))

### 🐛 Bug Fixes

* **morphe-source:** make Gradle wrapper executable in release workflow ([8b026f3](https://github.com/vortexnode/GboardSamsung/commit/8b026f3272ee224811641e4cec50b6e5441ab89d))
* **release:** retarget repair workflow to corrected release commit ([84d117b](https://github.com/vortexnode/GboardSamsung/commit/84d117be61e420c5da71a9c5755b9d100f7304f9))

## [4.3.0](https://github.com/jasonwu1994/Gboard-patches/compare/v4.2.0...v4.3.0) (2026-11-12)

### ✨ New Features

* **Gboard:** add an FAQ section to the Frosted Glass page, with links for when the effect isn't working and for flickering on Pixel phones.
* **Gboard:** change the defaults of two settings: English Up-Flick Uppercase is now off and the Access Points menu style is now on. Settings you have already saved are kept.

### 🐛 Bug Fixes

* **Gboard:** fix the keyboard closing by itself with Frosted Glass enabled ("Software rendering doesn't support drawRenderNode"). If blur fails to draw, the keyboard now falls back to its theme.
* **Gboard:** make "Extend to navigation bar" work on Android 15 and below. The navigation bar follows the keyboard's transparency, without blur.
* **Gboard:** make "Extend to navigation bar" work with narrower docked keyboards, such as one-handed mode.

### ✨ 新功能

* **Gboard:** 在「磨砂玻璃」頁面新增 FAQ 區塊，提供「為什麼磨砂玻璃沒有效果？」和「為什麼 Pixel 手機輸入文字時會閃爍？」的說明連結。
* **Gboard:** 調整兩項設定的預設值：「英文鍵盤上滑大小寫」改為關閉，「Access Points 選單樣式」改為開啟。已儲存的設定不受影響。

### 🐛 修復

* **Gboard:** 修復啟用磨砂玻璃後鍵盤自行關閉的問題（`Software rendering doesn't support drawRenderNode`）。模糊效果繪製失敗時，鍵盤會改回使用主題背景。
* **Gboard:** 修復「延伸到導覽列」在 Android 15 以下沒有效果的問題。導覽列會跟隨鍵盤的透明度，但沒有模糊效果。
* **Gboard:** 修復「延伸到導覽列」在單手模式等較窄的固定式鍵盤上沒有效果的問題。

## [4.3.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v4.2.0...v4.3.0-dev.1) (2026-11-06)

### ✨ New Features

* **Gboard:** add an FAQ section to the Frosted Glass page, with links for when the effect isn't working and for flickering on Pixel phones.
* **Gboard:** change the defaults of two settings: English Up-Flick Uppercase is now off and the Access Points menu style is now on. Settings you have already saved are kept.

### 🐛 Bug Fixes

* **Gboard:** fix the keyboard closing by itself with Frosted Glass enabled ("Software rendering doesn't support drawRenderNode"). If blur fails to draw, the keyboard now falls back to its theme.
* **Gboard:** make "Extend to navigation bar" work on Android 15 and below. The navigation bar follows the keyboard's transparency, without blur.
* **Gboard:** make "Extend to navigation bar" work with narrower docked keyboards, such as one-handed mode.

### ✨ 新功能

* **Gboard:** 在「磨砂玻璃」頁面新增 FAQ 區塊，提供「為什麼磨砂玻璃沒有效果？」和「為什麼 Pixel 手機輸入文字時會閃爍？」的說明連結。
* **Gboard:** 調整兩項設定的預設值：「英文鍵盤上滑大小寫」改為關閉，「Access Points 選單樣式」改為開啟。已儲存的設定不受影響。

### 🐛 修復

* **Gboard:** 修復啟用磨砂玻璃後鍵盤自行關閉的問題（`Software rendering doesn't support drawRenderNode`）。模糊效果繪製失敗時，鍵盤會改回使用主題背景。
* **Gboard:** 修復「延伸到導覽列」在 Android 15 以下沒有效果的問題。導覽列會跟隨鍵盤的透明度，但沒有模糊效果。
* **Gboard:** 修復「延伸到導覽列」在單手模式等較窄的固定式鍵盤上沒有效果的問題。

## [4.2.0](https://github.com/jasonwu1994/Gboard-patches/compare/v4.1.1...v4.2.0) (2026-11-03)

### ✨ New Features

* **Gboard:** add an option to automatically select all text before copying or cutting when nothing is selected, available through the toolbar, long-press shortcuts, and globe-key drag gestures.
* **Gboard:** update morphe-patcher to **v2.1.0**.
* **Gboard:** add a search button to the Patches settings page to quickly find settings.
* **Gboard:** extend the G Logo on Spacebar patch with custom image support, a full-color Google G icon, and adjustable icon sizes.

### 🐛 Bug Fixes

* **Gboard:** fix paste shortcuts from the toolbar, long-press actions, and globe-key drag gestures in terminal input fields such as Termux.

### ✨ 新功能

* **Gboard:** 新增「未選取文字時自動全選」選項，支援透過工具列、長按及地球鍵拖曳快捷操作，全選並複製或剪下文字。
* **Gboard:** 將 morphe-patcher 更新至 **v2.1.0**。
* **Gboard:** 在 Patches 設定頁面新增搜尋按鈕，方便快速尋找設定項目。
* **Gboard:** 「G Logo on Spacebar」Patch 新增自訂圖片與「Google G（全彩）」圖示，並支援自訂圖示大小。

### 🐛 修復

* **Gboard:** 修復工具列、長按及地球鍵拖曳快捷貼上在 Termux 等終端機輸入介面中無法正常運作的問題。

## [4.2.0-dev.5](https://github.com/jasonwu1994/Gboard-patches/compare/v4.2.0-dev.4...v4.2.0-dev.5) (2026-11-03)

### ✨ New Features

* **Gboard:** extend the G Logo on Spacebar patch with custom image support, a full-color Google G icon, and adjustable icon sizes.

### ✨ 新功能

* **Gboard:** 「G Logo on Spacebar」Patch 新增自訂圖片與「Google G（全彩）」圖示，並支援自訂圖示大小。

## [4.2.0-dev.4](https://github.com/jasonwu1994/Gboard-patches/compare/v4.2.0-dev.2...v4.2.0-dev.4) (2026-11-02)

### ✨ New Features

* **Gboard:** update morphe-patcher to **v2.1.0**.
* **Gboard:** add a search button to the Patches settings page to quickly find settings.

### ✨ 新功能

* **Gboard:** 將 morphe-patcher 更新至 **v2.1.0**。
* **Gboard:** 在 Patches 設定頁面新增搜尋按鈕，方便快速尋找設定項目。

## [4.2.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v4.1.1...v4.2.0-dev.2) (2026-10-31)

### ✨ New Features

* **Gboard:** add an option to automatically select all text before copying or cutting when nothing is selected, available through the toolbar, long-press shortcuts, and globe-key drag gestures.

### 🐛 Bug Fixes

* **Gboard:** fix paste shortcuts from the toolbar, long-press actions, and globe-key drag gestures in terminal input fields such as Termux.

### ✨ 新功能

* **Gboard:** 新增「未選取文字時自動全選」選項，支援透過工具列、長按及地球鍵拖曳快捷操作，全選並複製或剪下文字。

### 🐛 修復

* **Gboard:** 修復工具列、長按及地球鍵拖曳快捷貼上在 Termux 等終端機輸入介面中無法正常運作的問題。

## [4.1.1](https://github.com/jasonwu1994/Gboard-patches/compare/v4.1.0...v4.1.1) (2026-10-31)

### 🐛 Bug Fixes

* **Gboard:** fix a crash when opening the keyboard on Android 13 and earlier.
* **Gboard:** fix Android stopping Web Clipboard after 6 hours and a crash when restarting the service.

### 🐛 修復

* **Gboard:** 修復在 Android 13 及更早版本上開啟鍵盤時閃退的問題。
* **Gboard:** 修復 Web Clipboard 執行 6 小時後被 Android 停止，以及重新啟動服務時閃退的問題。

## [4.1.1-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v4.1.0...v4.1.1-dev.1) (2026-10-31)

### 🐛 Bug Fixes

* **Gboard:** fix a crash when opening the keyboard on Android 13 and earlier.
* **Gboard:** fix Android stopping Web Clipboard after 6 hours and a crash when restarting the service.

### 🐛 修復

* **Gboard:** 修復在 Android 13 及更早版本上開啟鍵盤時閃退的問題。
* **Gboard:** 修復 Web Clipboard 執行 6 小時後被 Android 停止，以及重新啟動服務時閃退的問題。

## [4.1.0](https://github.com/jasonwu1994/Gboard-patches/compare/v4.0.0...v4.1.0) (2026-10-30)

### ✨ New Features

* **Gboard:** add the Dictionaries & Predictions patch to customize resource versions for dictionaries, text predictions, and input correction models, greatly improving the typing experience.
* **Gboard:** add Key Opacity to Frosted Glass, allowing keys to follow the theme or use a custom percentage independently of background opacity.
* **Gboard:** add Extend to Navigation Bar to Frosted Glass, extending the blur effect into the bottom navigation area for a seamless appearance and automatically adjusting navigation button colors.
* **Gboard:** add the Keypress Vibration Intensity Control patch to control keypress vibration strength instead of duration.

### 🐛 Bug Fixes

* **Gboard:** fix the lingering colored light bar and missing word suggestions after official Rambler voice input ends.
* **Gboard:** fix duplicate countdown updates and card recycling issues when clipboard items are hidden or kept permanently, and reduce unnecessary settings reads to lower resource usage.
* **Gboard:** fix the Split Keyboard patch so the split state is preserved after closing and reopening the keyboard.
* **Gboard:** fix an issue that prevented the Developer options page from opening.
* **Gboard:** reduce excessive power consumption in Frosted Glass by eliminating redundant calculations during drawing and layout updates.
* **Gboard:** fix background color blocks remaining after tapping suggestions when custom key opacity is enabled.

### ✨ 新功能

* **Gboard:** 新增Dictionaries & Predictions Patch，可自訂字典、文字預測與輸入修正的模型資源版本，將大幅提升輸入體驗。
* **Gboard:** 磨砂玻璃新增「按鍵透明度」設定，可跟隨主題或自訂百分比，並與背景透明度分開調整。
* **Gboard:** 磨砂玻璃新增「延伸到導覽列」設定，將模糊效果延伸至底部導覽區，讓鍵盤與導覽列融為一體，並自動調整導覽按鈕的顏色。
* **Gboard:** 新增 Keypress Vibration Intensity Control Patch，將按鍵震動從持續時間控制改為力度控制。

### 🐛 修復

* **Gboard:** 修復官方 Rambler 語音輸入結束後，彩色光帶殘留及候選字詞消失的問題。
* **Gboard:** 修復剪貼簿隱藏與永久保留時的重複倒數更新及卡片回收問題，並減少不必要的設定讀取，降低額外資源消耗。
* **Gboard:** 修復「分離式鍵盤」(split keyboard) Patch 在關閉並重新開啟鍵盤後，無法保留分離狀態的問題。
* **Gboard:** 修復無法開啟「開發人員選項」（Developer options）頁面的問題。
* **Gboard:** 修復磨砂玻璃耗電偏高的問題，移除繪製與重新排版時的重複運算，降低資源消耗。
* **Gboard:** 修復啟用自訂按鍵透明度時，點選候選詞後背景色塊仍然殘留的問題。

## [4.1.0-dev.4](https://github.com/jasonwu1994/Gboard-patches/compare/v4.1.0-dev.3...v4.1.0-dev.4) (2026-10-30)

### ✨ New Features

* **Gboard:** add the Keypress Vibration Intensity Control patch to control keypress vibration strength instead of duration.

### 🐛 Bug Fixes

* **Gboard:** fix background color blocks remaining after tapping suggestions when custom key opacity is enabled.

### ✨ 新功能

* **Gboard:** 新增 Keypress Vibration Intensity Control Patch，將按鍵震動從持續時間控制改為力度控制。

### 🐛 修復

* **Gboard:** 修復啟用自訂按鍵透明度時，點選候選詞後背景色塊仍然殘留的問題。

## [4.1.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v4.1.0-dev.2...v4.1.0-dev.3) (2026-10-30)

### ✨ New Features

* **Gboard:** add Key Opacity to Frosted Glass, allowing keys to follow the theme or use a custom percentage independently of background opacity.
* **Gboard:** add Extend to Navigation Bar to Frosted Glass, extending the blur effect into the bottom navigation area for a seamless appearance and automatically adjusting navigation button colors.

### 🐛 Bug Fixes

* **Gboard:** reduce excessive power consumption in Frosted Glass by eliminating redundant calculations during drawing and layout updates.

### ✨ 新功能

* **Gboard:** 磨砂玻璃新增「按鍵透明度」設定，可跟隨主題或自訂百分比，並與背景透明度分開調整。
* **Gboard:** 磨砂玻璃新增「延伸到導覽列」設定，將模糊效果延伸至底部導覽區，讓鍵盤與導覽列融為一體，並自動調整導覽按鈕的顏色。

### 🐛 修復

* **Gboard:** 修復磨砂玻璃耗電偏高的問題，移除繪製與重新排版時的重複運算，降低資源消耗。

## [4.1.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v4.1.0-dev.1...v4.1.0-dev.2) (2026-10-28)

### 🐛 Bug Fixes

* **Gboard:** fix an issue that prevented the Developer options page from opening.

### 🐛 修復

* **Gboard:** 修復無法開啟「開發人員選項」（Developer options）頁面的問題。

## [4.1.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v4.0.0...v4.1.0-dev.1) (2026-10-28)

### ✨ New Features

* **Gboard:** add the Dictionaries & Predictions patch to customize resource versions for dictionaries, text predictions, and input correction models, greatly improving the typing experience.

### 🐛 Bug Fixes

* **Gboard:** fix the lingering colored light bar and missing word suggestions after official Rambler voice input ends.
* **Gboard:** fix duplicate countdown updates and card recycling issues when clipboard items are hidden or kept permanently, and reduce unnecessary settings reads to lower resource usage.
* **Gboard:** fix the Split Keyboard patch so the split state is preserved after closing and reopening the keyboard.

### ✨ 新功能

* **Gboard:** 新增Dictionaries & Predictions Patch，可自訂字典、文字預測與輸入修正的模型資源版本，將大幅提升輸入體驗。

### 🐛 修復

* **Gboard:** 修復官方 Rambler 語音輸入結束後，彩色光帶殘留及候選字詞消失的問題。
* **Gboard:** 修復剪貼簿隱藏與永久保留時的重複倒數更新及卡片回收問題，並減少不必要的設定讀取，降低額外資源消耗。
* **Gboard:** 修復「分離式鍵盤」(split keyboard) Patch 在關閉並重新開啟鍵盤後，無法保留分離狀態的問題。

## [4.0.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.13.0...v4.0.0) (2026-10-26)

### 🐛 Bug Fixes

* **Gboard:** fix the occasionally blank shortcut toolbar when opening the keyboard with Rambler enabled.
* **Gboard:** remove the `Hyperspeed Typing Animation` patch because Gboard 18.5.3 no longer includes its core implementation.
* **Gboard:** fix runtime settings access before the first unlock after boot to prevent errors when swiping down to dismiss the keyboard.
* **Gboard:** fix the `Zhuyin Bottom Row Key Sizes` patch so bottom-row keys retain their configured sizes while typing on the Zhuyin keyboard.
* **Gboard:** eliminate brief white or dark background flashes when opening or switching keyboards with custom opacity enabled.
* **Gboard:** fix black borders around keyboard corners when adjusting custom opacity.

### 🚀 Updated App Support

* **Gboard:** update the supported Gboard version to `18.5.4.993608717-release-arm64-v8a`.

### 🐛 修復

* **Gboard:** 修復啟用 Rambler 時，開啟鍵盤後快捷工具列偶爾空白的問題。
* **Gboard:** 移除 `Hyperspeed Typing Animation` Patch，因 Gboard 18.5.3 已移除所需的核心實作。
* **Gboard:** 修復開機後首次解鎖前，向下滑動關閉鍵盤功能存取設定時可能發生的錯誤。
* **Gboard:** 修復「注音底排按鍵大小」Patch 在注音輸入時無法維持自訂按鍵大小的問題。
* **Gboard:** 修復啟用自訂透明度後，開啟或切換鍵盤時背景短暫閃白或閃黑的問題。
* **Gboard:** 修復調整自訂透明度時，鍵盤邊角出現黑邊的問題。

### 🚀 支援版本更新

* **Gboard:** 更新支援的 Gboard 版本至 `18.5.4.993608717-release-arm64-v8a`。

## [4.0.0-dev.5](https://github.com/jasonwu1994/Gboard-patches/compare/v4.0.0-dev.4...v4.0.0-dev.5) (2026-10-25)

### 🚀 Updated App Support

* **Gboard:** update the supported Gboard version to `18.5.4.993608717-release-arm64-v8a`.

### 🚀 支援版本更新

* **Gboard:** 更新支援的 Gboard 版本至 `18.5.4.993608717-release-arm64-v8a`。

## [4.0.0-dev.4](https://github.com/jasonwu1994/Gboard-patches/compare/v4.0.0-dev.3...v4.0.0-dev.4) (2026-10-24)

### 🐛 Bug Fixes

* **Gboard:** fix the occasionally blank shortcut toolbar when opening the keyboard with Rambler enabled.
* **Gboard:** remove the `Hyperspeed Typing Animation` patch because Gboard 18.5.3 no longer includes its core implementation.

### 🐛 修復

* **Gboard:** 修復啟用 Rambler 時，開啟鍵盤後快捷工具列偶爾空白的問題。
* **Gboard:** 移除 `Hyperspeed Typing Animation` Patch，因 Gboard 18.5.3 已移除所需的核心實作。

## [4.0.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v4.0.0-dev.2...v4.0.0-dev.3) (2026-10-23)

### 🐛 Bug Fixes

* **Gboard:** fix runtime settings access before the first unlock after boot to prevent errors when swiping down to dismiss the keyboard.

### 🐛 修復

* **Gboard:** 修復開機後首次解鎖前，向下滑動關閉鍵盤功能存取設定時可能發生的錯誤。

## [4.0.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v4.0.0-dev.1...v4.0.0-dev.2) (2026-10-23)

### 🐛 Bug Fixes

* **Gboard:** fix the `Zhuyin Bottom Row Key Sizes` patch so bottom-row keys retain their configured sizes while typing on the Zhuyin keyboard.

### 🐛 修復

* **Gboard:** 修復「注音底排按鍵大小」Patch 在注音輸入時無法維持自訂按鍵大小的問題。

## [4.0.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.13.0...v4.0.0-dev.1) (2026-10-22)

### 🐛 Bug Fixes

* **Gboard:** eliminate brief white or dark background flashes when opening or switching keyboards with custom opacity enabled.
* **Gboard:** fix black borders around keyboard corners when adjusting custom opacity.

### 🚀 Updated App Support

* **Gboard:** update the supported Gboard version to `18.5.3.993608717-release-arm64-v8a`.

### 🐛 修復

* **Gboard:** 修復啟用自訂透明度後，開啟或切換鍵盤時背景短暫閃白或閃黑的問題。
* **Gboard:** 修復調整自訂透明度時，鍵盤邊角出現黑邊的問題。

### 🚀 支援版本更新

* **Gboard:** 更新支援的 Gboard 版本至 `18.5.3.993608717-release-arm64-v8a`。

## [3.13.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.12.0...v3.13.0) (2026-10-15)

### ✨ New Features

* **Gboard:** add the `Swipe Down to Dismiss Keyboard` patch, allowing you to dismiss the keyboard by swiping down from the suggestion strip or toolbar.

### 🐛 Bug Fixes

* **Gboard:** fix an issue where the `Frosted Glass` patch could cause the keyboard to crash when entering the password upon device startup (Direct Boot).
* **Gboard:** fix the `Swipe Down to Dismiss Keyboard` patch to prevent accidental dismissal during toolbar icon sorting and candidate drag-to-delete.

### ✨ 新功能

* **Gboard:** 新增 `Swipe Down to Dismiss Keyboard` Patch，支援從建議列或工具列向下滑動以關閉鍵盤。

### 🐛 修復

* **Gboard:** 修復 `Frosted Glass` Patch 在裝置開機輸入密碼時（Direct Boot）可能導致鍵盤崩潰的問題。
* **Gboard:** 修復 `Swipe Down to Dismiss Keyboard` Patch，避免在排序工具列圖示及拖曳候選字刪除時誤觸關閉鍵盤。

## [3.13.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v3.13.0-dev.1...v3.13.0-dev.2) (2026-10-14)

### 🐛 Bug Fixes

* **Gboard:** fix the `Swipe Down to Dismiss Keyboard` patch to prevent accidental dismissal during toolbar icon sorting and candidate drag-to-delete.

### 🐛 修復

* **Gboard:** 修復 `Swipe Down to Dismiss Keyboard` Patch，避免在排序工具列圖示及拖曳候選字刪除時誤觸關閉鍵盤。

## [3.13.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.12.1-dev.1...v3.13.0-dev.1) (2026-10-14)

### ✨ New Features

* **Gboard:** add the `Swipe Down to Dismiss Keyboard` patch, allowing you to dismiss the keyboard by swiping down from the suggestion strip or toolbar.

### ✨ 新功能

* **Gboard:** 新增 `Swipe Down to Dismiss Keyboard` Patch，支援從建議列或工具列向下滑動以關閉鍵盤。

## [3.12.1-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.12.0...v3.12.1-dev.1) (2026-10-13)

### 🐛 Bug Fixes

* **Gboard:** fix an issue where the `Frosted Glass` patch could cause the keyboard to crash when entering the password upon device startup (Direct Boot).

### 🐛 修復

* **Gboard:** 修復 `Frosted Glass` Patch 在裝置開機輸入密碼時（Direct Boot）可能導致鍵盤崩潰的問題。

## [3.12.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.11.0...v3.12.0) (2026-10-04)

### ✨ New Features

* **Gboard:** add the `Frosted Glass` patch, bringing real-time background blur and customizable theme transparency to the keyboard. 👀

### ✨ 新功能

* **Gboard:** 新增 `Frosted Glass` Patch，為鍵盤加入即時背景模糊效果，並支援自訂主題透明度。👀

## [3.12.0-dev.5](https://github.com/jasonwu1994/Gboard-patches/compare/v3.11.0...v3.12.0-dev.5) (2026-09-26)

### ✨ New Features

* **Gboard:** add the `Frosted Glass` patch, bringing real-time background blur and customizable theme transparency to the keyboard. 👀

### ✨ 新功能

* **Gboard:** 新增 `Frosted Glass` Patch，為鍵盤加入即時背景模糊效果，並支援自訂主題透明度。👀

## [3.11.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.10.0...v3.11.0) (2026-09-22)

### ✨ New Features

* **Gboard:** add the `Toolbar Editing Buttons` patch, which adds Select all, Copy, Cut, and Paste actions to the toolbar menu.
* **Gboard:** add the `Custom Theme` patch, supporting custom ZIP theme imports and a selection of beautiful themes from Rboard's official repository.

### 🐛 Bug Fixes

* **Gboard:** fix an issue where `Custom Symbols` history entries were incorrectly saved to `Emoticon` history.

### ✨ 新功能

* **Gboard:** 新增 `Toolbar Editing Buttons` Patch，將「全選」、「複製」、「剪下」與「貼上」操作加入工具列選單。
* **Gboard:** 新增 `Custom Theme` Patch，支援匯入自訂 ZIP 主題，也能從 Rboard 官方儲存庫匯入精美主題。

### 🐛 修復

* **Gboard:** 修復 `Custom Symbols` 歷史記錄誤寫入 `Emoticon` 歷史記錄的問題。

## [3.11.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v3.11.0-dev.2...v3.11.0-dev.3) (2026-09-20)

### ✨ New Features

* **Gboard:** add the `Toolbar Editing Buttons` patch, which adds Select all, Copy, Cut, and Paste actions to the toolbar menu.

### ✨ 新功能

* **Gboard:** 新增 `Toolbar Editing Buttons` Patch，將「全選」、「複製」、「剪下」與「貼上」操作加入工具列選單。

## [3.11.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v3.10.0...v3.11.0-dev.2) (2026-09-18)

### ✨ New Features

* **Gboard:** add the `Custom Theme` patch, supporting custom ZIP theme imports and a selection of beautiful themes from Rboard's official repository.

### 🐛 Bug Fixes

* **Gboard:** fix an issue where `Custom Symbols` history entries were incorrectly saved to `Emoticon` history.

### ✨ 新功能

* **Gboard:** 新增 `Custom Theme` Patch，支援匯入自訂 ZIP 主題，也能從 Rboard 官方儲存庫匯入精美主題。

### 🐛 修復

* **Gboard:** 修復 `Custom Symbols` 歷史記錄誤寫入 `Emoticon` 歷史記錄的問題。

## [3.10.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.9.0...v3.10.0) (2026-09-02)

### ✨ New Features

* **Gboard:** add the `Backup & Restore` patch for exporting and restoring all patch settings, and for backing up, comparing, and restoring Gboard's PB/XML flag stores.

### ✨ 新功能

* **Gboard:** 新增 `Backup & Restore` Patch，可匯出與還原所有 Patch 設定，並支援備份、比較及還原 Gboard 的 PB/XML flag store。

## [3.10.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v3.9.0...v3.10.0-dev.3) (2026-09-01)

### ✨ New Features

* **Gboard:** add the `Backup & Restore` patch for exporting and restoring all patch settings, and for backing up, comparing, and restoring Gboard's PB/XML flag stores.

### ✨ 新功能

* **Gboard:** 新增 `Backup & Restore` Patch，可匯出與還原所有 Patch 設定，並支援備份、比較及還原 Gboard 的 PB/XML flag store。

## [3.9.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.8.0...v3.9.0) (2026-09-01)

### ✨ New Features

* **Gboard:** add the `Simple Calculator` patch. Enter an expression directly to display both the expression and its result in Gboard's suggestion strip.

### ✨ 新功能

* **Gboard:** 新增 `Simple Calculator` Patch；直接輸入算式，即可在 Gboard 推薦列顯示算式與計算結果。

## [3.9.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.8.0...v3.9.0-dev.1) (2026-09-01)

### ✨ New Features

* **Gboard:** add the `Simple Calculator` patch. Enter an expression directly to display both the expression and its result in Gboard's suggestion strip.

### ✨ 新功能

* **Gboard:** 新增 `Simple Calculator` Patch；直接輸入算式，即可在 Gboard 推薦列顯示算式與計算結果。

## [3.8.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.7.0...v3.8.0) (2026-08-31)

### ✨ New Features

* **Gboard:** add the `FTP Server` patch, providing a LAN FTP server for browsing and transferring files with resume support. Why would a keyboard app need an FTP server? You're right—it doesn't, but I do 😂

### 🐛 Bug Fixes

* **Gboard:** fix an issue in the `Long-Press Editing Shortcuts` patch that could occasionally enter unintended text when switching languages.

### ✨ 新功能

* **Gboard:** 新增 `FTP Server` Patch，提供區域網路 FTP 伺服器，支援檔案瀏覽、傳輸與續傳。為什麼鍵盤 App 會需要 FTP 伺服器？沒錯，鍵盤不需要，但我需要 😂

### 🐛 修復

* **Gboard:** 修復 `Long-Press Editing Shortcuts` Patch 在某些情況下切換語言時會意外輸入文字的問題。

## [3.8.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v3.7.0...v3.8.0-dev.3) (2026-08-31)

### ✨ New Features

* **Gboard:** add the `FTP Server` patch, providing a LAN FTP server for browsing and transferring files with resume support. Why would a keyboard app need an FTP server? You're right—it doesn't, but I do 😂

### 🐛 Bug Fixes

* **Gboard:** fix an issue in the `Long-Press Editing Shortcuts` patch that could occasionally enter unintended text when switching languages.

### ✨ 新功能

* **Gboard:** 新增 `FTP Server` Patch，提供區域網路 FTP 伺服器，支援檔案瀏覽、傳輸與續傳。為什麼鍵盤 App 會需要 FTP 伺服器？沒錯，鍵盤不需要，但我需要 😂

### 🐛 修復

* **Gboard:** 修復 `Long-Press Editing Shortcuts` Patch 在某些情況下切換語言時會意外輸入文字的問題。

## [3.7.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.6.0...v3.7.0) (2026-08-30)

### ✨ New Features

* **Gboard:** expand the `Long-Press Editing Shortcuts` patch to support additional keyboard layouts.

* **Gboard:** expand the `Long-Press Editing Shortcuts` patch with globe-key drag shortcuts. Press and hold the globe key, then drag to the corresponding letter to trigger an editing action—for example, drag to `C` to copy.

### 🐛 Bug Fixes

* **Gboard:** fix the `Long-Press Editing Shortcuts` patch so `Copy` and `Cut` do nothing when the target text is empty, preventing empty copy or cut operations.

### ✨ 新功能

* **Gboard:** 擴充 `Long-Press Editing Shortcuts` Patch，現在支援更多鍵盤配置。

* **Gboard:** 擴充 `Long-Press Editing Shortcuts` Patch，新增地球鍵拖曳快捷操作；按住地球鍵後拖曳至對應字母，即可執行編輯操作，例如拖曳至 `C` 即可複製。

### 🐛 修復

* **Gboard:** 修復 `Long-Press Editing Shortcuts` Patch：當要複製或剪下的文字為空字串時，不再執行 `Copy` 或 `Cut`，避免空內容的複製／剪下操作。

## [3.7.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v3.7.0-dev.1...v3.7.0-dev.2) (2026-08-30)

### ✨ New Features

* **Gboard:** expand the `Long-Press Editing Shortcuts` patch to support additional keyboard layouts.

### ✨ 新功能

* **Gboard:** 擴充 `Long-Press Editing Shortcuts` Patch，現在支援更多鍵盤配置。

## [3.7.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.6.0...v3.7.0-dev.1) (2026-08-28)

### ✨ New Features

* **Gboard:** expand the `Long-Press Editing Shortcuts` patch with globe-key drag shortcuts. Press and hold the globe key, then drag to the corresponding letter to trigger an editing action—for example, drag to `C` to copy.

### 🐛 Bug Fixes

* **Gboard:** fix the `Long-Press Editing Shortcuts` patch so `Copy` and `Cut` do nothing when the target text is empty, preventing empty copy or cut operations.

### ✨ 新功能

* **Gboard:** 擴充 `Long-Press Editing Shortcuts` Patch，新增地球鍵拖曳快捷操作；按住地球鍵後拖曳至對應字母，即可執行編輯操作，例如拖曳至 `C` 即可複製。

### 🐛 修復

* **Gboard:** 修復 `Long-Press Editing Shortcuts` Patch：當要複製或剪下的文字為空字串時，不再執行 `Copy` 或 `Cut`，避免空內容的複製／剪下操作。

## [3.6.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.5.0...v3.6.0) (2026-08-27)

### ✨ New Features

* **Gboard:** add the `Floating Web Search` patch, which opens a floating web page directly from Gboard so you can quickly search for the information you need.

### ✨ 新功能

* **Gboard:** 新增 `Floating Web Search` Patch，可直接從 Gboard 開啟懸浮網頁，快速搜尋需要的資訊。

## [3.6.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.5.0...v3.6.0-dev.1) (2026-08-26)

### ✨ New Features

* **Gboard:** add the `Floating Web Search` patch, which opens a floating web page directly from Gboard so you can quickly search for the information you need.

### ✨ 新功能

* **Gboard:** 新增 `Floating Web Search` Patch，可直接從 Gboard 開啟懸浮網頁，快速搜尋需要的資訊。

## [3.5.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.4.0...v3.5.0) (2026-08-26)

### ✨ New Features

* **Gboard:** add the `Top Toolbar Item Count` patch, which lets you customize how many items appear in the Gboard top toolbar.

### ✨ 新功能

* **Gboard:** 新增 `Top Toolbar Item Count` Patch，可自訂 Gboard 頂端工具列項目數量。

## [3.5.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.4.0...v3.5.0-dev.1) (2026-08-25)

### ✨ New Features

* **Gboard:** add the `Top Toolbar Item Count` patch, which lets you customize how many items appear in the Gboard top toolbar.

### ✨ 新功能

* **Gboard:** 新增 `Top Toolbar Item Count` Patch，可自訂 Gboard 頂端工具列項目數量。

## [3.4.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.3.0...v3.4.0) (2026-08-25)

### ✨ New Features

* **Gboard:** add the `Rounded Keyboard Panel` patch, which lets you choose which corners of the keyboard panel are rounded and configure the top and bottom corner radii independently.

### ✨ 新功能

* **Gboard:** 新增 `Rounded Keyboard Panel` Patch，可自訂鍵盤面板哪些角落呈現圓角，並可分別設定上方與下方半徑。

## [3.4.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.3.0...v3.4.0-dev.1) (2026-08-25)

### ✨ New Features

* **Gboard:** add the `Rounded Keyboard Panel` patch, which lets you choose which corners of the keyboard panel are rounded and configure the top and bottom corner radii independently.

### ✨ 新功能

* **Gboard:** 新增 `Rounded Keyboard Panel` Patch，可自訂鍵盤面板哪些角落呈現圓角，並可分別設定上方與下方半徑。

## [3.3.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.2.0...v3.3.0) (2026-08-25)

### ✨ New Features

* **Gboard:** add a restart button to the top-right corner of the `Patches` page.<br>
  🤡 Previously, applying changes required long-pressing the app icon → opening App info → tapping Force stop → returning to the Home screen → opening Gboard → selecting Gboard as the keyboard.<br>
  😎 Now, one tap quickly restarts Gboard, applies your changes, and automatically returns you to the `Patches` page—greatly improving the experience.

### ✨ 新功能

* **Gboard:** 在 `Patches` 頁面右上角新增重新啟動按鈕。<br>
  🤡 過去要讓修改生效，必須長按 App 圖示 → 進入系統 App 資訊 → 點選強制停止 → 回到桌面開啟 Gboard → 選擇 Gboard 為鍵盤，才能看到修改效果。<br>
  😎 現在只需點一下，就能快速重新啟動 Gboard、讓修改生效，並在重啟後自動回到 `Patches` 頁面，大幅提升使用體驗。

## [3.3.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.2.0...v3.3.0-dev.1) (2026-08-24)

### ✨ New Features

* **Gboard:** add a restart button to the top-right corner of the `Patches` page.<br>
  🤡 Previously, applying changes required long-pressing the app icon → opening App info → tapping Force stop → returning to the Home screen → opening Gboard → selecting Gboard as the keyboard.<br>
  😎 Now, one tap quickly restarts Gboard, applies your changes, and automatically returns you to the `Patches` page—greatly improving the experience.

### ✨ 新功能

* **Gboard:** 在 `Patches` 頁面右上角新增重新啟動按鈕。<br>
  🤡 過去要讓修改生效，必須長按 App 圖示 → 進入系統 App 資訊 → 點選強制停止 → 回到桌面開啟 Gboard → 選擇 Gboard 為鍵盤，才能看到修改效果。<br>
  😎 現在只需點一下，就能快速重新啟動 Gboard、讓修改生效，並在重啟後自動回到 `Patches` 頁面，大幅提升使用體驗。

## [3.2.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.1.0...v3.2.0) (2026-08-24)

### ✨ New Features

* **Gboard:** add the `Package Rename` patch, which lets you customize the app name. It defaults to `GboardWu` 😂 so you can distinguish it from the official `Gboard` when switching keyboards, and you can change it to any name you prefer.

### ✨ 新功能

* **Gboard:** 新增 `Package Rename` Patch，可自訂 App 名稱；預設為 `GboardWu` 😂，方便在切換鍵盤時與官方 `Gboard` 名稱區分，也可自行改成任何想要的名稱。

## [3.2.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.1.0...v3.2.0-dev.1) (2026-08-23)

### ✨ New Features

* **Gboard:** add the `Package Rename` patch, which lets you customize the app name. It defaults to `GboardWu` 😂 so you can distinguish it from the official `Gboard` when switching keyboards, and you can change it to any name you prefer.

### ✨ 新功能

* **Gboard:** 新增 `Package Rename` Patch，可自訂 App 名稱；預設為 `GboardWu` 😂，方便在切換鍵盤時與官方 `Gboard` 名稱區分，也可自行改成任何想要的名稱。

## [3.1.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.0.0...v3.1.0) (2026-08-23)

### ✨ New Features

* **Gboard:** add the `Quick Insert` patch, which enables the Quick Insert panel and toolbar access point.
* **Gboard:** add the `Hyperspeed Typing Animation` patch, which shows an animation during sustained fast typing on all keyboards.
* **Gboard:** add the `Close Proactive Suggestions` patch, which adds a dismiss button to the proactive suggestions bar.

### 🐛 Bug Fixes

* **Gboard:** harden QuickJS native library loading for Android 17.

### ✨ 新功能

* **Gboard:** 新增 `Quick Insert` Patch，啟用 Quick Insert 面板與工具列入口。
* **Gboard:** 新增 `Hyperspeed Typing Animation` Patch，在所有鍵盤持續快速輸入時顯示動畫。
* **Gboard:** 新增 `Close Proactive Suggestions` Patch，在主動建議列顯示關閉按鈕。

### 🐛 修復

* **Gboard:** 強化 Android 17 的 QuickJS 原生程式庫載入相容性。

## [3.1.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.0.0...v3.1.0-dev.1) (2026-08-23)

### ✨ New Features

* **Gboard:** add the `Quick Insert` patch, which enables the Quick Insert panel and toolbar access point.
* **Gboard:** add the `Hyperspeed Typing Animation` patch, which shows an animation during sustained fast typing on all keyboards.
* **Gboard:** add the `Close Proactive Suggestions` patch, which adds a dismiss button to the proactive suggestions bar.

### 🐛 Bug Fixes

* **Gboard:** harden QuickJS native library loading for Android 17.

### ✨ 新功能

* **Gboard:** 新增 `Quick Insert` Patch，啟用 Quick Insert 面板與工具列入口。
* **Gboard:** 新增 `Hyperspeed Typing Animation` Patch，在所有鍵盤持續快速輸入時顯示動畫。
* **Gboard:** 新增 `Close Proactive Suggestions` Patch，在主動建議列顯示關閉按鈕。

### 🐛 修復

* **Gboard:** 強化 Android 17 的 QuickJS 原生程式庫載入相容性。

## [3.0.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.11.0...v3.0.0) (2026-08-22)

### ✨ New Features

* **Gboard:** update the supported Gboard version to `18.0.3.954559732-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 更新支援的 Gboard 版本至 `18.0.3.954559732-release-arm64-v8a`。

## [3.0.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.11.0...v3.0.0-dev.1) (2026-08-22)

### ✨ New Features

* **Gboard:** update the supported Gboard version to `18.0.3.954559732-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 更新支援的 Gboard 版本至 `18.0.3.954559732-release-arm64-v8a`。

## [2.11.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.10.0...v2.11.0) (2026-08-15)

### ✨ New Features

* **Gboard:** nothing was added.

### ✨ 新功能

* **Gboard:** 什麼都沒有添加。

## [2.11.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.10.0...v2.11.0-dev.1) (2026-08-14)

### ✨ New Features

* **Gboard:** nothing was added.

### ✨ 新功能

* **Gboard:** 什麼都沒有添加。

## [2.10.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.9.0...v2.10.0) (2026-08-14)

### ✨ New Features

* **Gboard:** add the `G Logo on Spacebar` patch.

### ✨ 新功能

* **Gboard:** 新增 `G Logo on Spacebar` Patch。

## [2.10.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.9.0...v2.10.0-dev.1) (2026-08-14)

### ✨ New Features

* **Gboard:** add the `G Logo on Spacebar` patch.

### ✨ 新功能

* **Gboard:** 新增 `G Logo on Spacebar` Patch。

## [2.9.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.8.0...v2.9.0) (2026-08-13)

### ✨ New Features

* **Gboard:** add the `Change emoji size` patch, which enables Gboard's emoji size setting.
* **Gboard:** add the `Enable cursor trackpad mode` patch, which enables long-press-spacebar trackpad and cursor lock modes.
* **Gboard:** add the `Access Points menu style` patch, which lets you switch between the new and legacy Access Points menu styles.
* **Gboard:** add the `Enable split keyboard` patch, with Access Point controls and an optional Auto split setting.
* **Gboard:** add the `Enable accessibility layout` patch, which exposes Gboard's accessibility layout setting.

### ✨ 新功能

* **Gboard:** 新增 `Change emoji size` Patch，啟用 Gboard 的表情符號大小設定。
* **Gboard:** 新增 `Enable cursor trackpad mode` Patch，啟用長按空白鍵觸控板與游標鎖定模式。
* **Gboard:** 新增 `Access Points menu style` Patch，可切換新版與舊版 Access Points 選單樣式。
* **Gboard:** 新增 `Enable split keyboard` Patch，提供 Access Point 控制與可選的自動分離設定。
* **Gboard:** 新增 `Enable accessibility layout` Patch，顯示 Gboard 的無障礙鍵盤配置設定。

## [2.9.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v2.8.0...v2.9.0-dev.2) (2026-08-13)

### ✨ New Features

* **Gboard:** add the `Change emoji size` patch, which enables Gboard's emoji size setting.
* **Gboard:** add the `Enable cursor trackpad mode` patch, which enables long-press-spacebar trackpad and cursor lock modes.
* **Gboard:** add the `Access Points menu style` patch, which lets you switch between the new and legacy Access Points menu styles.
* **Gboard:** add the `Enable split keyboard` patch, with Access Point controls and an optional Auto split setting.
* **Gboard:** add the `Enable accessibility layout` patch, which exposes Gboard's accessibility layout setting.

### ✨ 新功能

* **Gboard:** 新增 `Change emoji size` Patch，啟用 Gboard 的表情符號大小設定。
* **Gboard:** 新增 `Enable cursor trackpad mode` Patch，啟用長按空白鍵觸控板與游標鎖定模式。
* **Gboard:** 新增 `Access Points menu style` Patch，可切換新版與舊版 Access Points 選單樣式。
* **Gboard:** 新增 `Enable split keyboard` Patch，提供 Access Point 控制與可選的自動分離設定。
* **Gboard:** 新增 `Enable accessibility layout` Patch，顯示 Gboard 的無障礙鍵盤配置設定。

## [2.8.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.7.0...v2.8.0) (2026-08-12)

### ✨ New Features

* **Gboard:** add the `Incognito Mode Toggle` patch, which adds an Incognito toggle to the Access Point toolbar and lets you configure clipboard and voice typing availability while Incognito mode is active.
* **Gboard:** refactor the `Patches` settings page with clearer feature categories and improved navigation and scroll-position handling.

### 🐛 Bug Fixes

* **Gboard:** disable the custom top row by default to reduce confusion after users repeatedly mistook the feature for a bug and reported it on Reddit.

### ✨ 新功能

* **Gboard:** 新增 `Incognito Mode Toggle` Patch，在 Access Point 工具列加入無痕模式切換按鈕，並可設定無痕模式啟用時是否允許使用剪貼簿與語音輸入。
* **Gboard:** 重構 `Patches` 設定頁，重新整理功能分類，並改善頁面導覽與捲動位置保留體驗。

### 🐛 修復

* **Gboard:** 因多位使用者誤將自訂頂部列視為 Bug 並在 Reddit 回報，現將此功能改為預設停用，以減少使用上的困惑。

## [2.8.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v2.7.0...v2.8.0-dev.2) (2026-08-11)

### ✨ New Features

* **Gboard:** add the `Incognito Mode Toggle` patch, which adds an Incognito toggle to the Access Point toolbar and lets you configure clipboard and voice typing availability while Incognito mode is active.
* **Gboard:** refactor the `Patches` settings page with clearer feature categories and improved navigation and scroll-position handling.

### 🐛 Bug Fixes

* **Gboard:** disable the custom top row by default to reduce confusion after users repeatedly mistook the feature for a bug and reported it on Reddit.

### ✨ 新功能

* **Gboard:** 新增 `Incognito Mode Toggle` Patch，在 Access Point 工具列加入無痕模式切換按鈕，並可設定無痕模式啟用時是否允許使用剪貼簿與語音輸入。
* **Gboard:** 重構 `Patches` 設定頁，重新整理功能分類，並改善頁面導覽與捲動位置保留體驗。

### 🐛 修復

* **Gboard:** 因多位使用者誤將自訂頂部列視為 Bug 並在 Reddit 回報，現將此功能改為預設停用，以減少使用上的困惑。

## [2.7.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.6.0...v2.7.0) (2026-08-08)

### ✨ New Features

* **Gboard:** add the `OCR / Scan Text` patch with support for Latin, Chinese, Japanese, Korean, and Devanagari recognition backends.
* **Gboard:** add OCR model downloads through Google Play services for the official recognition models.

### 🐛 Bug Fixes

* **Gboard:** harden Web Clipboard loopback authentication.

### ✨ 新功能

* **Gboard:** 新增 `OCR / Scan Text` Patch，支援拉丁文、中文、日文、韓文與天城文辨識後端。
* **Gboard:** OCR 功能新增模型下載，透過 Google Play services 下載官方辨識模型。

### 🐛 修復

* **Gboard:** 強化 Web Clipboard 的 loopback 驗證機制。

## [2.7.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v2.7.0-dev.2...v2.7.0-dev.3) (2026-08-08)

### 🐛 Bug Fixes

* **Gboard:** harden Web Clipboard loopback authentication.

### 🐛 修復

* **Gboard:** 強化 Web Clipboard 的 loopback 驗證機制。

## [2.7.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v2.7.0-dev.1...v2.7.0-dev.2) (2026-08-08)

### ✨ New Features

* **Gboard:** add OCR model downloads through Google Play services for the official recognition models.

### ✨ 新功能

* **Gboard:** OCR 功能新增模型下載，透過 Google Play services 下載官方辨識模型。

## [2.7.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.6.0...v2.7.0-dev.1) (2026-08-07)

### ✨ New Features

* **Gboard:** add the `OCR / Scan Text` patch with support for Latin, Chinese, Japanese, Korean, and Devanagari recognition backends.

### ✨ 新功能

* **Gboard:** 新增 `OCR / Scan Text` Patch，支援拉丁文、中文、日文、韓文與天城文辨識後端。

## [2.6.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.5.0...v2.6.0) (2026-08-06)

### ✨ New Features

* **Gboard:** add a `Show sensitive clipboard contents` option to reveal the original text of clipboard items marked as sensitive.

### ✨ 新功能

* **Gboard:** 新增「顯示敏感剪貼簿內容」選項，可顯示被標記為敏感的剪貼簿項目原文。

## [2.6.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.5.0...v2.6.0-dev.1) (2026-08-06)

### ✨ New Features

* **Gboard:** add a `Show sensitive clipboard contents` option to reveal the original text of clipboard items marked as sensitive.

### ✨ 新功能

* **Gboard:** 新增「顯示敏感剪貼簿內容」選項，可顯示被標記為敏感的剪貼簿項目原文。

## [2.5.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.4.0...v2.5.0) (2026-08-03)

### ✨ New Features

* **Gboard:** add the `Clipboard Custom Character Limit` patch, allowing you to customize the maximum character count for each text clipboard item.
* **Gboard:** add an option to render only the first `1,000` characters on each clipboard card.

### ✨ 新功能

* **Gboard:** 新增 `Clipboard Custom Character Limit` Patch，可自訂每個文字剪貼簿項目的最大字元數。
* **Gboard:** 新增選項，可讓每張剪貼簿卡片僅渲染前 `1,000` 個字元。

## [2.5.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.4.0...v2.5.0-dev.1) (2026-08-02)

### ✨ New Features

* **Gboard:** add the `Clipboard Custom Character Limit` patch, allowing you to customize the maximum character count for each text clipboard item.
* **Gboard:** add an option to render only the first `1,000` characters on each clipboard card.

### ✨ 新功能

* **Gboard:** 新增 `Clipboard Custom Character Limit` Patch，可自訂每個文字剪貼簿項目的最大字元數。
* **Gboard:** 新增選項，可讓每張剪貼簿卡片僅渲染前 `1,000` 個字元。

## [2.4.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.3.0...v2.4.0) (2026-07-31)

### ✨ New Features

* **Gboard:** add the `Advanced Voice Typing` patch. See `Patches > Keyboard > Advanced Voice Typing` for the requirements to enable it.

### ✨ 新功能

* **Gboard:** 新增 `Advanced Voice Typing` Patch；請前往 `Patches > Keyboard > Advanced Voice Typing` 查看啟用所需條件。

## [2.4.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v2.3.0...v2.4.0-dev.2) (2026-07-31)

### ✨ New Features

* **Gboard:** add the `Advanced Voice Typing` patch. See `Patches > Keyboard > Advanced Voice Typing` for the requirements to enable it.

### ✨ 新功能

* **Gboard:** 新增 `Advanced Voice Typing` Patch；請前往 `Patches > Keyboard > Advanced Voice Typing` 查看啟用所需條件。

## [2.3.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.2.0...v2.3.0) (2026-07-30)

### ✨ New Features

* **Gboard:** add the `Long-Press Editing Shortcuts` patch.

### ✨ 新功能

* **Gboard:** 新增 `Long-Press Editing Shortcuts` Patch。

## [2.3.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.2.0...v2.3.0-dev.1) (2026-07-30)

### ✨ New Features

* **Gboard:** add the `Long-Press Editing Shortcuts` patch.

### ✨ 新功能

* **Gboard:** 新增 `Long-Press Editing Shortcuts` Patch。

## [2.2.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.1.0...v2.2.0) (2026-07-29)

### ✨ New Features

* **Gboard:** add the `Use Bluetooth Microphone` patch.

### ✨ 新功能

* **Gboard:** 新增 `Use Bluetooth Microphone` Patch。

## [2.2.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.1.0...v2.2.0-dev.1) (2026-07-28)

### ✨ New Features

* **Gboard:** add the `Use Bluetooth Microphone` patch.

### ✨ 新功能

* **Gboard:** 新增 `Use Bluetooth Microphone` Patch。

## [2.1.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.0.0...v2.1.0) (2026-07-26)

### ✨ New Features

* **Gboard:** add `Developer options`, allowing you to modify flag values at any time.

### ✨ 新功能

* **Gboard:** 新增 `Developer options`，可隨時修改 Flag 值。

## [2.1.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.0.0...v2.1.0-dev.1) (2026-07-25)

### ✨ New Features

* **Gboard:** add `Developer options`, allowing you to modify flag values at any time.

### ✨ 新功能

* **Gboard:** 新增 `Developer options`，可隨時修改 Flag 值。

## [2.0.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.14.0...v2.0.0) (2026-07-24)

### ✨ New Features

* **Gboard:** update the supported Gboard version to `17.7.7.932364120-release-arm64-v8a`.
* **Gboard:** remove the `Chinese Online Voice Input`, `Clipboard Entity Extraction`, `Clipboard Item Edit`, and `Enable Undo/Redo` feature patches because these features are built into the new Gboard version.

### ✨ 新功能

* **Gboard:** 更新支援的 Gboard 版本至 `17.7.7.932364120-release-arm64-v8a`。
* **Gboard:** 移除 `Chinese Online Voice Input`、`Clipboard Entity Extraction`、`Clipboard Item Edit` 與 `Enable Undo/Redo` 功能 Patch，因為新版 Gboard 已內建這些功能。

## [2.0.0-dev.4](https://github.com/jasonwu1994/Gboard-patches/compare/v2.0.0-dev.3...v2.0.0-dev.4) (2026-07-24)

### ✨ New Features

* **Gboard:** update the supported Gboard version to `17.7.7.932364120-release-arm64-v8a`.
* **Gboard:** remove the `Chinese Online Voice Input`, `Clipboard Entity Extraction`, `Clipboard Item Edit`, and `Enable Undo/Redo` feature patches because these features are built into the new Gboard version.

### ✨ 新功能

* **Gboard:** 更新支援的 Gboard 版本至 `17.7.7.932364120-release-arm64-v8a`。
* **Gboard:** 移除 `Chinese Online Voice Input`、`Clipboard Entity Extraction`、`Clipboard Item Edit` 與 `Enable Undo/Redo` 功能 Patch，因為新版 Gboard 已內建這些功能。

## [1.14.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.13.0...v1.14.0) (2026-06-30)

### ✨ New Features

* **Gboard:** add `Zhuyin Bottom Row Key Sizes` so you can adjust the seven bottom-row slot sizes on the Zhuyin keyboard, including `?123`, `，`, the globe key, space, `ㄦ`, backspace, and the IME action key.

### ✨ 新功能

* **Gboard:** 新增 `Zhuyin Bottom Row Key Sizes`，可調整注音鍵盤底排 7 個欄位的按鍵大小，包含 `?123`、`，`、地球鍵、空白鍵、`ㄦ`、刪除鍵，以及搜尋 / 送出 / Enter 鍵。

## [1.14.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.13.0...v1.14.0-dev.1) (2026-06-30)

### ✨ New Features

* **Gboard:** add `Zhuyin Bottom Row Key Sizes` so you can adjust the seven bottom-row slot sizes on the Zhuyin keyboard, including `?123`, `，`, the globe key, space, `ㄦ`, backspace, and the IME action key.

### ✨ 新功能

* **Gboard:** 新增 `Zhuyin Bottom Row Key Sizes`，可調整注音鍵盤底排 7 個欄位的按鍵大小，包含 `?123`、`，`、地球鍵、空白鍵、`ㄦ`、刪除鍵，以及搜尋 / 送出 / Enter 鍵。

## [1.13.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.12.0...v1.13.0) (2026-06-26)

### ✨ New Features

* **Gboard:** add `Swipeable Custom Top Row` so you can swipe left or right to switch between the stock top row and custom input keys, and run JavaScript scripts.

### ✨ 新功能

* **Gboard:** 新增 `Swipeable Custom Top Row`，可透過左右滑動在原生頂排與自訂輸入按鍵之間切換，並執行 JavaScript 腳本。

## [1.13.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v1.12.0-dev.1...v1.13.0-dev.3) (2026-06-22)

### ✨ New Features

* **Gboard:** add `Swipeable Custom Top Row` so you can swipe left or right to switch between the stock top row and custom input keys, and run JavaScript scripts.

### ✨ 新功能

* **Gboard:** 新增 `Swipeable Custom Top Row`，可透過左右滑動在原生頂排與自訂輸入按鍵之間切換，並執行 JavaScript 腳本。

## [1.12.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.11.0...v1.12.0) (2026-06-22)

### ✨ New Features

* **Gboard:** add `Enable Inline Autofill Suggestions` to restore inline autofill suggestions from password managers and other supported autofill providers.

### ✨ 新功能

* **Gboard:** 新增 `Enable Inline Autofill Suggestions`，恢復密碼管理員與其他支援的自動填入提供者所提供的內嵌自動填入建議。

## [1.12.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.11.0...v1.12.0-dev.1) (2026-06-22)

### ✨ New Features

* **Gboard:** add `Enable Inline Autofill Suggestions` to restore inline autofill suggestions from password managers and other supported autofill providers.

### ✨ 新功能

* **Gboard:** 新增 `Enable Inline Autofill Suggestions`，恢復密碼管理員與其他支援的自動填入提供者所提供的內嵌自動填入建議。

## [1.11.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.10.0...v1.11.0) (2026-06-19)

### ✨ New Features

* **Gboard:** replace `English QWERTY Slide Symbols` with `English QWERTY Up-Flick Uppercase`, remove the patch's down-flick symbol input on the English keyboard, keep the up-flick uppercase/lowercase toggle, and add a matching settings entry under `Patches > Keyboard`.

### ✨ 新功能

* **Gboard:** 將原本的 `English QWERTY Slide Symbols` 調整為 `English QWERTY Up-Flick Uppercase`，取消英文鍵盤的下滑符號輸入，保留上滑切換大小寫，並在 `Patches > Keyboard` 新增對應設定入口。

## [1.11.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.10.0...v1.11.0-dev.1) (2026-06-19)

### ✨ New Features

* **Gboard:** replace `English QWERTY Slide Symbols` with `English QWERTY Up-Flick Uppercase`, remove the patch's down-flick symbol input on the English keyboard, keep the up-flick uppercase/lowercase toggle, and add a matching settings entry under `Patches > Keyboard`.

### ✨ 新功能

* **Gboard:** 將原本的 `English QWERTY Slide Symbols` 調整為 `English QWERTY Up-Flick Uppercase`，取消英文鍵盤的下滑符號輸入，保留上滑切換大小寫，並在 `Patches > Keyboard` 新增對應設定入口。

## [1.10.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.9.1...v1.10.0) (2026-06-19)

### ✨ New Features

* **Gboard:** add AI Writing Tools

### ✨ 新功能

* **Gboard:** 新增 AI 撰寫工具

## [1.10.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v1.9.1-dev.1...v1.10.0-dev.2) (2026-06-18)

### ✨ New Features

* **Gboard:** add AI Writing Tools

### ✨ 新功能

* **Gboard:** 新增 AI 撰寫工具

## [1.9.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.9.0...v1.9.1) (2026-06-16)

### ✨ New Features

* **Gboard:** add English category labels to `Custom Symbols`, so category headers now show Chinese for Chinese locales and English everywhere else.

### ✨ 新功能

* **Gboard:** 為 `Custom Symbols` 新增英文分類標籤，讓分類 header 現在在中文語系顯示中文，其餘語系顯示英文。

## [1.9.1-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.9.0...v1.9.1-dev.1) (2026-06-16)

### ✨ New Features

* **Gboard:** add English category labels to `Custom Symbols`, so category headers now show Chinese for Chinese locales and English everywhere else.

### ✨ 新功能

* **Gboard:** 為 `Custom Symbols` 新增英文分類標籤，讓分類 header 現在在中文語系顯示中文，其餘語系顯示英文。

## [1.9.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.8.0...v1.9.0) (2026-06-13)

### ✨ New Features

* **Gboard:** add the `English Globe Key Ignore Delay` setting so you can override the post-typing language-switch delay on the English keyboard, keep the stock default at `500ms`, and adjust it anywhere between `0-1000ms`, including `0ms` to remove the wait entirely.
* **Gboard:** refactor the `Patches` settings page to make feature grouping clearer and improve multilingual copy and page details for a more complete settings experience.

### ✨ 新功能

* **Gboard:** 新增 `English Globe Key Ignore Delay` 設定，讓你可以覆寫英文鍵盤在輸入字母後切換語言前的等待時間；保留 stock 預設值 `500ms`，並可在 `0-1000ms` 間調整，包含設成 `0ms` 來完全取消等待。
* **Gboard:** 重構 `Patches` 設定頁，讓功能分組更清楚，並改善多語系文案與頁面細節，提供更完整的設定體驗。

## [1.9.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.8.0...v1.9.0-dev.1) (2026-06-13)

### ✨ New Features

* **Gboard:** add the `English Globe Key Ignore Delay` setting so you can override the post-typing language-switch delay on the English keyboard, keep the stock default at `500ms`, and adjust it anywhere between `0-1000ms`, including `0ms` to remove the wait entirely.
* **Gboard:** refactor the `Patches` settings page to make feature grouping clearer and improve multilingual copy and page details for a more complete settings experience.

### ✨ 新功能

* **Gboard:** 新增 `English Globe Key Ignore Delay` 設定，讓你可以覆寫英文鍵盤在輸入字母後切換語言前的等待時間；保留 stock 預設值 `500ms`，並可在 `0-1000ms` 間調整，包含設成 `0ms` 來完全取消等待。
* **Gboard:** 重構 `Patches` 設定頁，讓功能分組更清楚，並改善多語系文案與頁面細節，提供更完整的設定體驗。

## [1.8.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.7.0...v1.8.0) (2026-06-09)

### ✨ New Features

* **Gboard:** add `Web Clipboard` to sync clipboard content between desktop browsers on the same local network and a patched Gboard instance, with support for browser-to-phone text sending, phone-to-browser clipboard sync, 4-digit pairing-code verification, a Quick Settings toggle, and a bundled Web UI.

### ✨ 新功能

* **Gboard:** 新增 `Web Clipboard` 功能，讓同一個區域網路中的桌面瀏覽器與已套用 patch 的 Gboard 之間同步剪貼簿內容，支援瀏覽器傳送文字到手機、手機剪貼簿同步到瀏覽器、4 碼配對碼驗證、快速設定開關，以及隨 patch 提供的內建 Web UI。

## [1.8.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.7.0...v1.8.0-dev.1) (2026-06-09)

### ✨ New Features

* **Gboard:** add `Web Clipboard` to sync clipboard content between desktop browsers on the same local network and a patched Gboard instance, with support for browser-to-phone text sending, phone-to-browser clipboard sync, 4-digit pairing-code verification, a Quick Settings toggle, and a bundled Web UI.

### ✨ 新功能

* **Gboard:** 新增 `Web Clipboard` 功能，讓同一個區域網路中的桌面瀏覽器與已套用 patch 的 Gboard 之間同步剪貼簿內容，支援瀏覽器傳送文字到手機、手機剪貼簿同步到瀏覽器、4 碼配對碼驗證、快速設定開關，以及隨 patch 提供的內建 Web UI。

## [1.7.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.6.2...v1.7.0) (2026-05-21)

### ✨ New Features

* **Gboard:** add the `Emojis, Stickers & GIFs Tab Order` patch to reorder the emoji, sticker, and GIF tabs.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 新增 `Emojis, Stickers & GIFs Tab Order` patch，可調整 emoji、sticker 與 GIF 分頁的排序。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.6.2](https://github.com/jasonwu1994/Gboard-patches/compare/v1.6.1...v1.6.2) (2026-05-20)

### 🐛 Bug Fixes

* **Gboard:** harden the `Settings Homepage Override` flow with retry, timeout, recovery, and UI fail-safe protections so crashes do not lock you out of settings.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### 🐛 修復

* **Gboard:** 強化 `Settings Homepage Override` 流程，加入重試、timeout、復原與 UI 保底保護，避免異常閃退導致你無法再進入設定頁。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.6.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.6.0...v1.6.1) (2026-05-20)

### 🐛 Bug Fixes

* **Gboard:** improve clipboard live refresh by restoring items that were temporarily hidden when the stock live-update path kept only the latest `5` timestamp groups, and reapply the full overridden list after stock live trim runs.
* **Gboard:** fix `Show order index` causing clipboard item content to mismatch or appear to reorder while scrolling because `RecyclerView` view holders were being reused during live updates.
* **Gboard:** fix `Show order index` labels not refreshing consistently for already visible clipboard items after new clipboard entries were added.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### 🐛 修復

* **Gboard:** 改善剪貼簿即時刷新，在官方 live update 只保留最近 `5` 個 timestamp group 時補回暫時被隱藏的項目，並在官方 live trim 執行後重新套回完整覆寫清單。
* **Gboard:** 修正 `Show order index` 在即時更新期間因 `RecyclerView` 的 `ViewHolder` 重用，導致剪貼簿內容錯位、看起來像重新排序，或滑動時顯示異常的問題。
* **Gboard:** 修正 `Show order index` 在新增剪貼內容後，已顯示中的剪貼簿項目編號不會穩定同步更新的問題。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.6.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.5.0...v1.6.0) (2026-05-20)

### ✨ New Features

* **Gboard:** add a `Clipboard columns` setting so the clipboard grid can switch between `1 / 2 (default) / 3` columns.
* **Gboard:** add `Show order index` to display labels such as `[1]`, `[2]`, and more above each clipboard item.
* **Gboard:** add `Order index direction` so the clipboard numbering can switch between ascending and descending order.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 新增 `Clipboard columns` 設定，讓剪貼簿格線可在 `1 / 2（預設）/ 3` 欄之間切換。
* **Gboard:** 新增 `Show order index`，可在每個剪貼簿項目上方顯示 `[1]`、`[2]` 等順序編號。
* **Gboard:** 新增 `Order index direction`，可切換剪貼簿編號要使用正序還是倒序。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.5.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.4.0...v1.5.0) (2026-05-19)

### ✨ New Features

* **Gboard:** add a `Patches` settings entry at the bottom of the Gboard settings page, and add preview images that can be opened by long-pressing supported settings items.
* **Gboard:** add the `Clipboard Retention` patch so you can adjust clipboard retention time, item-count limits, and preview-line counts, with support for showing creation time and expiry countdowns.
* **Gboard:** add the `Settings Homepage Override` patch so you can switch between the new and legacy Gboard settings styles.
* **Gboard:** add `Clipboard Entity Extraction` to enable `Clipboard > Show information extracted from recently copied text, such as addresses, phone numbers, and other items`.
* **Gboard:** add `Clipboard Item Edit` so long-pressing a clipboard item shows the `Edit` action.
* **Gboard:** add `Grammar Checker` and `Inline Suggestions` to enable `Text correction > Grammar check` and `Text correction > Smart Compose`.
* **Gboard:** add `Key Shape Selection` to enable rounded keys in `Theme details > Key shape`.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 新增位於 Gboard 設定頁底部的 `Patches` 設定入口，並加入設定預覽圖機制，支援長按特定設定項目直接查看實際預覽畫面。
* **Gboard:** 新增 `Clipboard Retention` patch，可調整剪貼簿保留時間、項目數量上限與預覽行數，並支援顯示建立時間與到期倒數。
* **Gboard:** 新增 `Settings Homepage Override` patch，可在新版與舊版 Gboard 設定頁樣式之間切換。
* **Gboard:** 新增 `Clipboard Entity Extraction`，可啟用 `剪貼簿 > 顯示從最近複製文字中攝取的資訊，例如地址、電話號碼和其他項目`。
* **Gboard:** 新增 `Clipboard Item Edit`，讓長按剪貼簿項目時會顯示 `Edit` 功能。
* **Gboard:** 新增 `Grammar Checker` 與 `Inline Suggestions`，可啟用 `修正和建議 > 文法檢查` 與 `修正和建議 > 智慧撰寫`。
* **Gboard:** 新增 `Key Shape Selection`，可在 `主題詳情 > 按鍵形狀` 啟用圓角按鍵。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.5.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v1.4.0...v1.5.0-dev.3) (2026-05-19)

### ✨ New Features

* **Gboard:** add a `Patches` settings entry at the bottom of the Gboard settings page, and add preview images that can be opened by long-pressing supported settings items.
* **Gboard:** add the `Clipboard Retention` patch so you can adjust clipboard retention time, item-count limits, and preview-line counts, with support for showing creation time and expiry countdowns.
* **Gboard:** add the `Settings Homepage Override` patch so you can switch between the new and legacy Gboard settings styles.
* **Gboard:** add `Clipboard Entity Extraction` to enable `Clipboard > Show information extracted from recently copied text, such as addresses, phone numbers, and other items`.
* **Gboard:** add `Clipboard Item Edit` so long-pressing a clipboard item shows the `Edit` action.
* **Gboard:** add `Grammar Checker` and `Inline Suggestions` to enable `Text correction > Grammar check` and `Text correction > Smart Compose`.
* **Gboard:** add `Key Shape Selection` to enable rounded keys in `Theme details > Key shape`.

### ✨ 新功能

* **Gboard:** 新增位於 Gboard 設定頁底部的 `Patches` 設定入口，並加入設定預覽圖機制，支援長按特定設定項目直接查看實際預覽畫面。
* **Gboard:** 新增 `Clipboard Retention` patch，可調整剪貼簿保留時間、項目數量上限與預覽行數，並支援顯示建立時間與到期倒數。
* **Gboard:** 新增 `Settings Homepage Override` patch，可在新版與舊版 Gboard 設定頁樣式之間切換。
* **Gboard:** 新增 `Clipboard Entity Extraction`，可啟用 `剪貼簿 > 顯示從最近複製文字中攝取的資訊，例如地址、電話號碼和其他項目`。
* **Gboard:** 新增 `Clipboard Item Edit`，讓長按剪貼簿項目時會顯示 `Edit` 功能。
* **Gboard:** 新增 `Grammar Checker` 與 `Inline Suggestions`，可啟用 `修正和建議 > 文法檢查` 與 `修正和建議 > 智慧撰寫`。
* **Gboard:** 新增 `Key Shape Selection`，可在 `主題詳情 > 按鍵形狀` 啟用圓角按鍵。

## [1.4.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.3.1...v1.4.0) (2026-04-13)

### ✨ New Features

* **Gboard:** add `Signature Bypass`.
* **Gboard:** add `Enable Undo/Redo`.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 新增 `Signature Bypass`。
* **Gboard:** 新增 `Enable Undo/Redo` 功能。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.3.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.3.0...v1.3.1) (2026-04-10)

### 🐛 Bug Fixes

* **Gboard:** fix the `Custom Symbols` tab font colors so they now follow the Gboard theme's black-and-white styling.
* **Gboard:** fix inconsistent previews for some special symbols and keep the original symbol content consistently.
* **Gboard:** improve the internal vertical scrolling experience inside `Custom Symbols` for smoother navigation.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### 🐛 修復

* **Gboard:** 修正 `Custom Symbols` 特殊符號分頁的字體顏色，現在會同步 Gboard 主題的黑白顯示。
* **Gboard:** 修正部分特殊符號預覽顯示不一致的問題，並統一保留原始符號內容。
* **Gboard:** 改善 `Custom Symbols` 內部上下滑動體驗，讓捲動更順暢。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.3.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.2.0...v1.3.0) (2026-04-10)

### ✨ New Features

* **Gboard:** add `Custom Symbols` with a dedicated special-symbol tab that contains `4000` symbols.
* **Gboard:** let you open the special-symbol tab quickly by long-pressing the comma key.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 新增 `Custom Symbols`，提供獨立的特殊符號分頁，內含 `4000` 個特殊符號。
* **Gboard:** 支援長按逗號鍵，快速進入特殊符號分頁。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.2.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.1.0...v1.2.0) (2026-04-08)

### ✨ New Features

* **Gboard:** add `Chinese Online Voice Input` to force-enable Chinese voice input.
* **Gboard:** update `Package Rename` to use the new coexistence package name `dev.jason.com.google.android.inputmethod.latin`; if you were using the old `com.google.android.inputmethod.latin.jason.dev` package, this release installs under the new package name instead of overwriting the old install.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 新增 `Chinese Online Voice Input`，可強制啟用中文語音輸入。
* **Gboard:** 更新 `Package Rename`，改用新的共存套件名稱 `dev.jason.com.google.android.inputmethod.latin`；若你先前使用的是舊套件名稱 `com.google.android.inputmethod.latin.jason.dev`，這次會以新套件名稱安裝，不會直接覆蓋舊安裝。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.1.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.0.0...v1.1.0) (2026-04-07)

### ✨ New Features

* **Gboard:** let the `Author` and `Patch Version` items on the About page open their linked destinations directly.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 讓 About 頁的 `Author` 與 `Patch Version` 項目可以直接點擊並開啟對應連結。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。
