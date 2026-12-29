# 0.8.1 SwiftKey Reborn 9.13.21.4 (2026-12-29, `main` branch)

- **GigaAM Multilingual v2 (21 languages, offline)**:
  - Added built-in downloader, deleter, and **variant selector** for **GigaAM Multilingual v2** (automatic punctuation, capitalization, and `auto` language detection across 21 languages: RU, EN, UZ, KK, KY, BE, TT, BA, AZ, TG, TK, KA, HY, DE, FR, ES, IT, PL, PT, NL, RO): **Q4_K_M** (GGUF, ~445 MiB / 466 MB — optimal for phones, WER 4.64%), **Q8_0** (GGUF, ~795 MiB / 834 MB — max accuracy), and **ONNX INT8** (~757 MB, `sherpa-onnx`).
  - Stored cleanly in `Download/GigaAM/multilingual_v2` (shared folder mode) or private app folder with migration support, plus quick switching right from the dictation overlay (`GigaAM Multi v2` / `🌐 Multi v2`) and status badge in Mods settings.
- **Mod Backup — Clipboard export & restore**:
  - Added **Clipboard (history & pinned)** (sk_clipboard.json) section to Mod Backup (.zip) with automatic keyboard restart after restore so history and pinned clips transfer cleanly between builds without root.
- **Voice UI & TinyASR improvements**:
  - Added Uzbek (`uz`) and CIS language packs to TinyASR (`uz`, `kk-ky`, `be`, `ka-hy`, `tg`, `tk`, `tt-ba`, `bg-sr-hr-bs-sl-mk`, `ar`, `he`).
  - Fixed pause button clipping in the dictation overlay when the inline engine strip is expanded.

# 0.8.0 SwiftKey Reborn 9.13.21.4 (2026-12-28, `main` branch)

Brings all improvements from `v0.7.31-beta.1`–`beta.23` to stable Microsoft SwiftKey `9.13.21.4` (`com.touchtype.swiftkey` and clone):

- **Next-level voice input**:
  - Built-in dictation panel inside the keyboard with live waveform, timer, pause (buffered speech is never lost), select/copy/clear/newline, and delete last word.
  - Lightweight offline **Telegram TinyASR** engine (~32 MB multilingual packs, built-in downloader, real-time streaming).
  - 1-tap **✨ AI** button (Groq) right in the voice overlay for polishing dictated or selected text, plus an inline engine switcher (`GigaAM v4`, `GigaAM v4 Dev`, `TinyASR`, and active Cloud APIs: Deepgram / Groq / ElevenLabs with live Ping test).
  - Shared `Download/GigaAM` models folder (survives reinstalls, shared between standard and clone) with 1-tap migration and cleanup.
  - Adaptive noise-floor VAD, silence prompt ("Are you still there?"), and zombie-recording protection.
- **Liquid Glass v2 & Keys Cafe 60 FPS**:
  - Liquid Glass v2 works cleanly across light and dark themes including the suggestion strip.
  - Keys Cafe effects render strictly under keys inside the keyboard frame at smooth 60 FPS without overlapping letters or the top bar.
- **Studios, Gesture Zones & Material 3**:
  - Instant Theme Studio & Layout Studio with 1:1 live preview, visual Gesture Zones editor, RU/EN settings search, custom key actions, font scaling up to 180%, and unified Material 3 UI with vector icons.
- **Rock-solid top bars & stability**:
  - Eliminated height/inset jumps on language switch, decoupled suggestion strip height from suggestion font size, fixed crashes in chats with fewer than 3 suggestions (e.g. 4PDA), and synced `themes.zip` cleanly to `9.13.21.4`.
  - Leaner prebuilt APKs (~103 MB, without optional `iOS emoji`, `iOS key sounds`, and `GigaAM Ukrainian` which remain available in `.mpp`).
# 0.7.31-beta.23 SwiftKey Reborn Beta 9.13.22.5 (2026-12-28, `beta` branch)

- **Fixed crash in input fields with fewer suggestions (e.g. 4PDA chats)**:
  - Empty suggestion slots are now hidden cleanly instead of rendering at zero width, fixing keyboard crashes in chats and text fields with fewer than 3 suggestions.
- **Cleaner suggestion font scaling**:
  - Increasing suggestion font size now scales only the word text itself with accurate font bounds without distorting pill backgrounds or overflowing slot edges.

# 0.7.31-beta.22 SwiftKey Reborn Beta 9.13.22.5 (2026-12-28, `beta` branch)

- **Rock-solid top bars & zero jumps on language switch**:
  - Eliminated height and inset jumps when switching languages via key or spacebar swipe — neither the top toolbar nor the app's input/search bar above the keyboard twitches anymore.
  - Stabilized adaptive suggestion layout so candidate words stay centered and steady without shifting or flickering across layout switches.
- **No clipped multi-line buttons in voice settings**:
  - Action buttons in voice settings now wrap height to their content so multi-line labels are always fully readable.

# 0.7.31-beta.21 SwiftKey Reborn Beta 9.13.22.5 (2026-12-28, `beta` branch)

- **Fixed real height for the suggestion strip and toolbar**:
  - Adjusting suggestion strip height (`60%–160%`) now actually resizes the strip and shifts the toolbar above it without changing word font size.
  - Adjusting suggestion font size (`70%–150%`) now works independently from strip height.
  - Turning off "Show suggestion bar" now collapses the strip cleanly instead of leaving an empty gap.
  - Toolbar height scaling now resizes the toolbar container cleanly and stays intact without being reset by the keyboard.

# 0.7.31-beta.20 SwiftKey Reborn Beta 9.13.22.5 (2026-12-28, `beta` branch)

- **Telegram TinyASR offline streaming**:
  - Integrated lightweight Telegram TinyASR offline engine (~32 MB multilingual packs, built-in downloader, live streaming, and clearer prompts when a model is not downloaded yet).
- **1-tap Groq AI text refinement (`✨ AI`) & inline engine picker**:
  - Added a 1-tap `✨ AI` button right in the voice overlay to polish dictated or selected text via Groq (with automatic active model discovery), replaced blind engine cycling with an inline picker showing offline models (`GigaAM v4`, `GigaAM v4 Dev`, `TinyASR`) and active Cloud ASR APIs.
- **Smarter voice dictation (Pause flush, adaptive VAD, silence prompt & stability)**:
  - Pressing Pause now flushes and transcribes buffered speech; added adaptive noise-floor VAD, responsive waveform on quiet microphones, "Are you still there?" prompt after 10s of silence, and protection against zombie recordings when the keyboard hides.
- **Unified Material 3 look, instant studios & top-bar scaling fixes**:
  - Unified Material 3 cards, vector icons, and light/dark surfaces across settings screens; Theme Studio, Theme Catalog, and Layout Studio open instantly with smoother sliders and preserved catalog scroll position; fixed uniform candidate bar font scaling, centering, and live toolbar edits.
- **Broader patch compatibility (`9.13.21.4` & `9.13.22.5`) & leaner prebuilt APKs**:
  - Updated Flow threshold and iOS emoji patches to resolve targets structurally across both `9.13.21.4` and `9.13.22.5`; prebuilt APKs no longer bundle `GigaAM Ukrainian`, `iOS emoji`, or `iOS key sounds` by default (all three remain optional in `.mpp`).

# 0.7.31-beta.19 SwiftKey Reborn Beta 9.13.22.5 (2026-12-28, `beta` branch)

- **Instant key taps in Layout Studio**:
  - Cached theme preview assets and native conflict checks inside Layout Studio so selecting keys responds immediately without lag.
- **Removed false-positive conflict warnings**:
  - Removed false-positive warnings for the number row and all-accents settings inside Layout Studio.

# 0.7.31-beta.18 SwiftKey Reborn Beta 9.13.22.5 (2026-12-28, `beta` branch)

- **Shared `Download/GigaAM` model folder, 1-tap migration & model cleanup**:
  - Added a toggle to store downloaded voice models in the shared `Download/GigaAM` folder (survives reinstalls and can be shared between regular & clone builds), 1-tap migration & duplicate cleanup from private app storage, and buttons to delete models directly in settings.
- **Live Ping button for cloud ASR API keys**:
  - Added a live Ping check for Deepgram, Groq, and ElevenLabs API keys right inside voice settings.
- **Smoother 60 FPS visual effects (Keys Cafe, Liquid Glass, Ripple & Trail)**:
  - Major rendering optimizations across Keys Cafe (pre-rendered glow sprites, cached views/filters, no double-draw), Liquid Glass press effects, key press ripple, and rainbow swipe trail for smoother 60 FPS animation and lower battery/CPU usage.
- **Live keyboard preview in Top Bars sizing & fixed candidate bar scaling**:
  - Added an inline live keyboard preview inside Top Bars sizing settings and fixed live height/font scaling of the candidate/suggestion strip even when custom toolbar sizing is enabled.
- **Conflict warnings for native SwiftKey settings**:
  - Added helpful warnings inside Mod Settings when native SwiftKey options conflict with active mod features.
- **Optional Morphe setting to keep stock Microsoft voice model**:
  - Added a patch option in Morphe Manager (`removeStockWhisperModel`) if you want to keep Microsoft's built-in AI voice model when patching yourself.
- **Lighter prebuilt APKs (~101 MB)**:
  - Prebuilt APKs no longer bundle `iOS emoji` and `iOS key sounds` by default (both remain available as optional patches in `.mpp` via Morphe Manager).

# 0.7.31-beta.17 SwiftKey Reborn Beta 9.13.22.5 (2026-12-27, `beta` branch)

- **Fixed accidental voice input trigger from the toolbar chevron**:
  - Tapping the toolbar expand/collapse chevron no longer accidentally starts offline voice dictation.

# 0.7.31-beta.16 SwiftKey Reborn Beta 9.13.22.5 (2026-12-27, `beta` branch)

- **Apply row height to all rows with quick presets in Layout Studio**:
  - Added quick height presets and a one-tap option to apply the chosen row height across all rows at once in Layout Studio.

# 0.7.31-beta.15 SwiftKey Reborn Beta 9.13.22.5 (2026-12-27, `beta` branch)

- **Show only selected items in the More (`...`) menu**:
  - Added a toggle in Toolbar settings so the More (`...`) overflow menu shows only the tools you selected (instead of cluttering it with disabled items).

# 0.7.31-beta.14 SwiftKey Reborn Beta 9.13.22.5 (2026-12-27, `beta` branch)

- **Custom actions on any key in Layout Studio**:
  - Added ability to assign native SwiftKey actions and custom mod actions to any key right inside Layout Studio.
- **Crisp vector icons across Mod UI**:
  - Replaced emoji placeholders with clean vector icons across Mod Settings, Toolbar Settings, and Layout Studio.
- **Toolbar icon limit, overflow summary & divider**:
  - Added a control for the maximum number of visible toolbar icons with an overflow summary and visual divider, while keeping overflow items accessible in the More (`...`) menu.
- **Separate Spacebar & En/Ru icons + per-icon color tint**:
  - Decoupled custom icons for Spacebar and the En/Ru language switch key and added a per-icon color tint picker in Theme Studio.
- **Unified Toolbar settings**:
  - Moved top-bar sizing controls into Toolbar settings so all toolbar options live in one screen.
- **Kirhe Custom Tufi En/Ru key**:
  - Added a dedicated En/Ru language switch key to Kirhe Custom Tufi layouts.

# 0.7.31-beta.13 SwiftKey Reborn Beta 9.13.22.5 (2026-12-27, `beta` branch)

- **Consistent hint sizes across RU/EN switches**:
  - Normalized top-row and letter-row hint sizes so secondary symbols stay the same size when switching between Russian and English layouts.
- **Manual layout preserved across theme switches**:
  - Manually selected layouts are no longer overwritten when switching to themes that have a bound layout.
- **Theme Catalog fixes (OxygenOS & button clipping)**:
  - Fixed theme color resolution on OxygenOS/OnePlus and prevented button label clipping in Theme Catalog.

# 0.7.31-beta.12 SwiftKey Reborn Beta 9.13.22.5 (2026-12-27, `beta` branch)

- **Unrestricted X/Y positioning for main key labels**:
  - Removed hard X/Y offset clamping on main key labels in Theme Studio so enlarged digits and letters shift freely wherever you place them.

# 0.7.31-beta.11 SwiftKey Reborn Beta 9.13.22.5 (2026-12-27, `beta` branch)

- **Free vertical positioning for top-row digits & large symbols**:
  - Fixed offset clamping so top-row digits and scaled symbols can be shifted smoothly up and down inside keys based on their actual visible shape instead of getting locked in place.

# 0.7.31-beta.10 SwiftKey Reborn Beta 9.13.22.5 (2026-12-27, `beta` branch)

- **Liquid Glass v2 & Keys Cafe key effects**:
  - Updated **Liquid Glass** now looks great on both **light and dark themes**, and the suggestion bar also gets a frosted glass style.
  - **Keys Cafe** now glows softly right underneath keys (and works even when Liquid Glass is turned off). Added new **Watercolor Wave** and **Color Sweep** effects, color palette choices, and a brightness slider.
  - Removed stray white highlights and seam lines between keys, and cleaned up unused sliders.
- **Custom Gesture Zones & input controls**:
  - Added a **visual Gesture Zones editor**: place, drag, and resize custom zones right on the keyboard map and assign actions to long-press, swipe up, and swipe down, with crisp haptic feedback.
  - Added **spacebar swipe protection** to prevent accidental swipes, a toggle to **show or hide the suggestion bar**, and adjustable top bar height.
- **Redesigned compact Theme Studio & 1:1 preview**:
  - **Compact layout**: single-row header with neat equal action buttons, removed the extra bottom bar, and trimmed preview height while keeping all rows (including the spacebar) fully visible — giving twice as much room for sliders and settings.
  - **Exact 1:1 sync between preview and live keyboard**: main font, digits, secondary hints, and seamless key borders match immediately without visual glitches or drift.
  - Added **quick font-alignment buttons** (match main size, copy from a key, align all), raised max main font size to **180%**, and added a **visual HSV color picker** with accent colors extending to spacebar, punctuation, and function keys.
  - Preserved textures in seamless mode with live border color/width/opacity preview, improved per-key hint editing without clipping, made theme saving reliable, and added a 2-column layout in landscape.
- **Bilingual search across all Mod Settings**:
  - Search any feature or setting in **Russian or English** right from the top of Mod Settings, with light/dark theme support, target highlighting, and direct jumps to the matching tab in Theme Studio.
- **Layout Studio 1:1 active theme preview**:
  - Opens directly on your active layout and renders the real textures, icons, fonts, and key scale of your current theme with no label/hint overlap.
- **Fast Themes gallery & polish**:
  - Stock **Themes** no longer hangs on slow or blocked connections — if the online catalog does not respond within 3 seconds, it opens your installed themes right away.
  - Moved the period key before the arrows in the **Tufi** layout, fixed clipped button labels across mod screens, refined watermark font/tilt, added helpful inline hints in settings, made tab/layer transitions smoother with cached previews and preserved settings scroll position, and fixed scaling on rotation/DPI changes.

# 0.7.31-beta.9 SwiftKey Reborn Beta 9.13.22.5 (2026-12-26, `beta` branch)

- **Theme Studio live preview & key sizing fixes**:
  - Fixed live mirror preview freezing when dragging **Selected keys size / offset** sliders while the IME window is hidden in Preview mode (`KeyDrawHook.captureLiveKeyboard` and `ThemeStudioRuntime.invalidateLiveKeyboardView` now invalidate the live keyboard view tree so `123` and `АБВ` digits resize in real time on the fly).
  - Fixed `KeyDrawHook.resolveCustomKeyIconRule` latching `langChecked = true` when `mainLabel` was not yet readable on first pass.
  - Cleared `livePreviewOverride = null` in `ThemeStudioRuntime.saveConfig()` so key/icon edits apply cleanly on the first save without stale cache.
  - Added explicit `Studio Secondary` color binding in `top_text_style` and `"Secondary Characters"` / `"Secondary Characters Dark"` opacity scaling in `ThemeStudioEngine` for themes with hex palette keys (including `AI type classic`).
  - Normalized legacy `sym:0`..`sym:9` keys to `123:0`..`123:9` while keeping `АБВ` and `123` digit rows independent.

# 0.7.31-beta.8 SwiftKey Reborn Beta 9.13.22.5 (2026-12-26, `beta` branch)

- **Built-in IME voice dictation modal (`GigaAmVoiceOverlay`)**:
  - Mounts directly inside SwiftKey's `inputArea` without focus loss or double insertions, triggered from the toolbar mic button, long-press `,`, or **right-side spacebar long-press** (with Android 15–17 coordinate fix).
  - Live waveform, timer, **Pause / Resume (`❚❚` ↔ `▶`)** button, 1-line fixed-height live status preview, and instant on-the-fly **engine / Cloud ASR switcher** (`GigaAM v4`, `GGUF`, `GigaAM UK`, `Deepgram`, `Groq`, `ElevenLabs`) + **Streaming ↔ After-Stop** toggle in the header.
  - Quick tools bar with **Select** (long-press Select All), **Copy**, **Clear** (synchronous partial + session erase, deletes selection, long-press clears entire field), unified vector **`↵` (Newline)** (with chunk-epoch lock eliminating phrase duplication on newline) and **`⌫` (Backspace)** (deletes selection or last word).
- **Silence hallucination & manual VAD noise gate controls**:
  - Added a manual **VAD noise gate slider (`0–10`)** and toggleable **silence hallucination text filter** (`Mm-hmm`, `Ohhh`, `Uh-huh`, `Hmm`, etc.) in GigaAM settings.
  - Collapsed **GigaAM Ukrainian** settings into an expandable spoiler to keep GigaAM settings clean.
- **Theme & Layout Gallery**:
  - Added **2× / 3× grid / list** toggle on the **Layouts** tab alongside Themes.

# 0.7.31-beta.4 SwiftKey Reborn Beta 9.13.22.5 (2026-12-26, `beta` branch)

- **«About SwiftKey Reborn» screen & «Support the author» card (Boosty + 4PDA)**:
  - Added a dedicated **About SwiftKey Reborn** section at the bottom of **Mod settings** showing the mod version, SwiftKey base version, package name, credits, live GitHub update check (with proper beta/prerelease version comparison), **GitHub**, **Telegram (`@swiftkey_reborn`)**, and **Morphe patches source** (1-tap copy).
  - Added a **Support the author** card and modal dialog with **Boosty (Visa / Mastercard)** and **4PDA (+1 reputation)** links (`RU` / `EN` / `ES` localized).
- **Updated anonymized English screenshots in `README.md` (`docs/screenshots/`)**: added clean live screenshots of **Mod settings**, **Appearance & Effects**, **Theme Studio**, **Layout Studio**, **About SwiftKey Reborn**, **Support the author (Boosty & 4PDA)**, **Tufi 4PDA**, and **Offline GigaAM dictation**.

# 0.7.31-beta.3 SwiftKey Reborn Beta 9.13.22.5 (2026-12-26, `beta` branch)

- **Rebrand to SwiftKey Reborn & new app icon patch (`SwiftKey Reborn branding`, enabled by default)**:
  - Replaces the stock launcher icon (adaptive `mipmap-anydpi-v26/launcher_icon.xml` + `mdpi`–`xxxhdpi` legacy & foreground PNGs) with the new **SwiftKey Reborn** icon (classic SwiftKey keyboard + blue **REBORN** pill; automatically adds the orange **BETA** badge for `.beta` builds, with `iconVariant` and `appName` options).
  - Updates launcher and keyboard picker name to **SwiftKey Reborn Beta** (or **SwiftKey Reborn** for release; **SwiftKey Reborn (clone)** default for `Install alongside the original`).
  - Added project screenshots gallery (`docs/screenshots/`) and updated branding in `README.md` (GitHub repository URL unchanged so Morphe Manager feeds keep working).

# 0.7.31-beta.2 SwiftKey Beta 9.13.22.5 (2026-12-26, `beta` branch)

- **Quick Start «Tufi 4PDA» full layout fix**: bound the full **`Kirhe Custom Tufi`** (`kirhe_tufi_arr`) layout (top digit row `1..0 -` with secondary symbols, `< >` arrows to the right of spacebar, full Kirhe hints) alongside `Tufi Custom(4pda)` theme and compact `82%` font.

# 0.7.31-beta.1 SwiftKey Beta 9.13.22.5 (2026-12-26, `beta` branch)

- **Full `0.7.26`–`0.7.31` port to Microsoft SwiftKey Beta 9.13.22.5 (`com.touchtype.swiftkey.beta`)**: all **24 public Morphe patches** adapted and verified with `--validate --bytecode-mode FULL` (0 errors), including updated obfuscated hooks for Flow thresholds (`Lgd0/j;`), Theme Studio (`Lud0/l;`, `Lud0/k;`, `Lob0/e0;`), KeyDrawHook (`Lob0/c1;`, `Lxc0/u0;`), iOS Emoji (`Lif0/c;`, `Lif0/b;`) and safe `$s1/$s2` scratch registers in `CustomLayoutsPatch`.
- **Theme Studio (live `style.json` editor)**:
  - 1:1 live keyboard mirror preview (`KeyboardFrame` + live SwiftKey `Paint` typeface/metrics) with instant apply and collapsible compact header.
  - Independent main/hint font scale, X/Y offsets, per-key sizing, multi-select key editing (digit/all presets, inline sliders), live key gap & inner padding controls, separate digit sizing between main and `123` layouts.
  - Custom PNG key icons & backgrounds: upload in Files tab, assign per key or batch-assign in multi-select, `Fill key` (center-crop) and `Bg + text` with automatic label contrast, candidate text color and spacebar/candidate auto-contrast.
  - Portable `.zip` theme export/import (bundles `style.json`, PNG assets and assignment rules), automatic JSON auto-repair on import with human-readable log, Undo/Redo, per-theme bound layout selector, and exact per-surface theme limitations check.
- **Quick Start presets & redesigned Mod settings**:
  - 1-tap **Quick Start** cards: **Classic**, **Tufi 4PDA** (`Tufi Custom(4pda)` carbon/purple theme + standard `< >` arrows with default symbols via `win_arr` + compact `82%` font), and **Liquid Glass**.
  - Grouped settings with live status badges, human-readable layout descriptions, advanced spoilers, built-in keyboard test widget, and **Backup & reset (`.zip`)** for all mod settings, themes and custom layouts.
- **79 unique themes & Android 17 9-patch fix**:
  - `12` stock Beta themes + `67` bundled themes (including **`Tufi Custom(4pda)`** / `tufi_grey_fioled`), merged without duplicates.
  - Repaired `npTc` chunk order (moved before `IDAT`) and cleared `wasDeserialized` across 350+ `.9.png` assets (including all 30 Tufi `.9.png` files) for Android 17's Rust PNG decoder.
- **Liquid Glass & Keys Cafe effects**:
  - Tunable **Liquid Glass** (press lens/jelly, tilt highlights, frost blur) and separate **Keys Cafe effects** Morphe patch with 5 live styles and backlit `SCREEN` glow.
- **Layout Studio (separate Morphe patch)**:
  - Visual key/row editor with lossless binary codec, docked inline key editor, Undo/Redo, `123`/`#+=`/phone layers, 4PDA layout presets, Landscape Compact preset, and hardened **JBak2 XML/ZIP importer** (`CP1251`, picker, codes, `longCode`).
- **Optional patches & Text editing panel**:
  - Added optional **iOS emoji** (`AppleColorEmoji.ttf`) and **GigaAM Ukrainian** (ONNX CTC + auto-switch by layout) Morphe patches.
  - **Text editing panel (`TextEditOverlay`)**: adaptive height matching `keyboard_frame`, spacebar-only swipe-down hitbox, launch from SwiftKey toolbar, localized `ABC` key.
- **Packaging & fixes**:
  - `extractNativeLibs="true"` with compressed `lib/arm64-v8a/*.so`, `ZIP_STORED` `res/raw/fx_*` and `resources.arsc`, removed `assets/ggml-small-q4_1.bin`, `armeabi-v7a` and extra `res/raw-*/lp.zip` (kept `res/raw/lp.zip`, `ru`, `en`); splash icon dark-mode background fix for Android 12+/OriginOS.

## 0.7.28 (unreleased)

- Edit layouts in Layout Studio, import JBak2 XML or ZIP files and preview keys. Theme Studio edits keyboard styles.
- Use Mod settings to back up settings, test the keyboard and adjust Liquid Glass. If the glass effect does not appear immediately, close and reopen the keyboard.
- Select **Keys Cafe effects** for touch and swipe animations. **iOS key sounds** changes sounds only.
- Select **GigaAM Ukrainian** alongside offline voice input to enable the Ukrainian model, download controls and layout switching. Punctuation depends on the model.
- Extra keyboard themes keeps 9 stock themes and adds 66. Each ID appears once, including `Darkness_Transparent`.

# 0.7.25 SwiftKey 9.13.21.4 & Beta 9.13.22.5 (2026-12-23)

- **Dynamic Mod settings visibility:** every optional toggle, dependent slider and section header (**Visual effects**, **Typing**, **Custom layouts**) in *SwiftKey Settings → Mod settings* now appears only when its Morphe patch was actually applied (`isPatchEnabled()`), so builds without optional patches no longer show dead switches. The **Debugging** section stays always visible.

# 0.7.17 SwiftKey 9.13.21.4 & Beta 9.13.22.5 (2026-12-22)

- **Runtime custom layout import (`.json` / `.zip`) in Mod settings:** added a "Custom layouts" section in *SwiftKey Settings → Mod settings* allowing users to import modified SwiftKey layout files (`.json` or `.zip` archives with multiple layouts at once) directly on the phone without rebuilding the APK. Known filenames (such as `keyboard_layout_custom_ru_kirhe_arr.json`) auto-detect their slot with an option to pick another slot; overrides are stored in device-protected storage, survive app restarts, and can be reverted individually via **Reset**.
- **Device-language UI localization (RU / EN / ES, PR #2 by `50P15`, Closes #1):** mod screens, settings entries, toolbar editor, toasts and injected string resources now follow the device language — Russian, Ukrainian and Belarusian keep Russian, Spanish gets Spanish, and all other locales get English (`I18n.tr` + `LocalizedStrings.kt` via `listDecodableFiles`). Added Spanish/Portuguese voice button matching (`"voz"`).
- **"Not enough space" install fix:** `GigaAmVoiceInputPatch` no longer sets `android:extractNativeLibs="true"` — the stock `false` is kept, and the ready APK stores all `.so` files uncompressed (`ZIP_STORED`, 16 KB aligned). Android maps the libraries straight from the APK instead of unpacking ~110 MB into `/data`, so installing needs roughly the APK's own size (~171 MB) in free space instead of ~220–300 MB.
- **Full English repository & docs:** README, CHANGELOG, `docs/*`, patch names and descriptions in Kotlin, tests, `patches-bundle.json`, `patches/build.gradle.kts`, `scripts/configure-source.py`.
- **Single-language `Kirhe` layouts returned:** `Kirhe (RU)`, `Kirhe RU (arrows)`, `Kirhe (EN)` and `Kirhe EN (arrows)` are back in the list at 4PDA users' request. Total custom layouts: **29** (17 Russian + 12 English).
- **Author credit and source link visible in Morphe Manager:** added `Author: ElectroUndead · source: https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice` in the bundle description and top of key patch descriptions; removed stale "123 panel with BB-codes" mention from the `.mpp` manifest.
- **Beta `9.13.22.5` (`v0.7.17-beta.1`):** ported all `0.7.17` changes (layout import, RU/EN/ES localization, stored `.so` fix, 29 custom layouts) to the `beta` branch.
- Patch count unchanged: **25 public patches** (10 enabled by default).

# 0.7.16 SwiftKey 9.13.21.4 (2026-12-21, local build pending owner review — not published)

- **Kirhe paired layouts only:** removed the single-language `Kirhe (RU)`, `Kirhe RU (arrows)`, `Kirhe (EN)` and `Kirhe EN (arrows)`, which made the bottom row "jump" when switching `En`/`Ru`. Two pairs remain: the regular `Kirhe (RU+EN)` + `Kirhe (EN+RU)` and the arrow pair `Kirhe RU+EN (arrows)` + `Kirhe EN+RU (arrows)`. Total custom layouts: **25** (15 Russian + 10 English).

# 0.7.15 SwiftKey 9.13.21.4 (2026-12-21)

- **`En` / `Ru` button in `Kirhe` layouts:** fixed language switching in 4 layouts (`Kirhe (RU+EN)`, `Kirhe RU+EN (arrows)`, `Kirhe (EN+RU)`, `Kirhe EN+RU (arrows)`). Previously the button was bound to an empty `Loc0/b1;->w` handler (no-op); now it calls the native `LANGUAGE_NEXT` (`-3`) action.
- **Scaled-down digits `0–9`:** after the bulk size pass `Ls70/x;->t(...)`, digits `0–9` are scaled by `0.78` via `Lvc0/k;->g(...)` (works both with and without hint watermarks). The neighbouring `-` key in `Kirhe` stays in the common `Lsd0/h` group and keeps its normal size.
- **New patch "Fix dash and hyphen spacing"** (`PunctuationSpacingPatch`, enabled by default): updates `res/raw/punctuation_default.json` (and `extra-symbols.zip`) so the hyphen `-` sticks to words without spaces (removing the auto-space via `BACKSPACE`), while the em dash `—` and en dash `–` get single spaces on both sides with no double space.
- Total public patches in the bundle: **25** (10 enabled by default).
- All 24/24 (`standalone`) and 25/25 (`clone`) patches passed `--validate --bytecode-mode FULL` on `SwiftKey 9.13.21.4` (`80.3 MB` each, `arm64-v8a`, no Whisper, `fx_*` and `resources.arsc` `STORED`); behaviour verified live on the MuMu emulator (Android 15).

# 0.7.14 SwiftKey 9.13.21.4 & Beta 9.13.22.5 (2026-12-18)

- Removed the legacy mod **"123 symbol panel (typography, accent, BB-codes)"** (`ChykSymbolsPatch`, `ChykSymbolsRuntime`, `chyk-symbols.zip` and the toggle in "Mod settings"): 24 public patches remain in the bundle, and the stock `123` panel variants (Top / Left / Right) work cleanly again without conflicts with custom layouts.

# 0.7.11-beta.1 SwiftKey Beta 9.13.22.5 (2026-12-18, `beta` branch)

- Adapted all 25 patches to **Microsoft SwiftKey Beta 9.13.22.5** (`com.touchtype.swiftkey.beta`) in a separate `beta` branch and published pre-release `v0.7.11-beta.1` with its own Morphe remote source (`beta/patches-bundle.json`).
- On Redmi Note 7 verified the Russian UI, space-bar swipe, "Sound & vibration", all mod screens and live dictation on both engines (ONNX v4 and GGUF) in both modes (Streaming and On stop); `logcat` clean.
- Repository refactoring: service documents (`POST.md`, `RELEASE.md`, `VALIDATION.md`) moved into `docs/`, verification `.java` scripts into `scripts/verify/`, stale upstream docs removed (`ARABIC_LAYOUT.md`, `UPSTREAM_README.md`), explicit model authorship `GigaAM v4 (ONNX)` (`Dmitriy-yiu`) and `GigaAM-Dev (GGUF)` (`alesha-pro`) added to `README.md` and `THIRD_PARTY_NOTICES.md`.

# 0.7.11 SwiftKey 9.13.21.4 (2026-12-18)

- Fixed the **"English (US) by default"** patch (`DefaultLanguagesPatch`): removed the forced stock Russian `RUSSIAN_WIN` layout that made the space-bar swipe add an unwanted third layout whenever a custom or compact Russian layout (`Kirhe`, `Jazzuri`, `Kureichyk`, etc.) was selected.
- All 25 patches passed `--validate` in Morphe CLI; on Redmi Note 7 verified the space-bar swipe with custom layouts (the extra `RUSSIAN_WIN` is gone), the "Sound & vibration" section and a clean `logcat`.

# 0.7.10 SwiftKey 9.13.21.4 (2026-12-17)

- Updated `.mpp` manifest metadata for Morphe Manager:
  - **Name:** `SwiftKey GigaAM Offline Voice & Mods`
  - **Author:** `ElectroUndead (based on M1zir, gusruben, Tanh, kureichyk)`
  - **Description:** up-to-date description of all bundle features (GigaAM ONNX/GGUF/Ukrainian, 29 layouts, 67 themes, iOS sounds).
- Updated links, versions and the Morphe remote source guide (`raw` URL to `patches-bundle.json`) in `README.md`.
- All 25 patches passed `--validate` in Morphe CLI.

# 0.7.9 SwiftKey 9.13.21.4 (2026-12-17)

- Added a new tight black glossy theme **`Black Glossy Tight`** to the **"Extra keyboard themes"** patch (`ExtraThemesPatch`) (almost zero gap between keys, silver top highlight, thin light outline, black background) — **67 extra themes** in total (90 in `themelist.json`). The theme is placed at the very top of **Themes → Yours** right after `Fluent Adaptive`.
- All 25 patches passed `--validate` in Morphe CLI; on Redmi Note 7 verified live rendering of **`Black Glossy Tight`** and stability with no errors in `logcat`.

# 0.7.8 SwiftKey 9.13.21.4 (2026-12-17)

- The **"Offline GigaAM v4 voice input"** patch (`GigaAmVoiceInputPatch`) now automatically strips the stock 153 MB Microsoft Whisper model (`assets/ggml-small-q4_1.bin`), which GigaAM never uses — the patched APK size was halved (~278 MB to ~134 MB).
- The previous branch for SwiftKey 9.13.19.3 (`v0.6.0`, 21 patches) was moved to branch `legacy/swiftkey-9.13.19.3`.
- All 25 patches passed `--validate` in Morphe CLI; on Redmi Note 7 verified live keyboard operation, GigaAM dictation and the "Sound & vibration" section with no errors in `logcat`.

# 0.7.7 SwiftKey 9.13.21.4 (2026-12-17)

- Added the optional **"123 symbol panel (typography, accent, BB-codes)"** patch (`ChykSymbolsPatch`) with a live toggle in **"Mod settings"** (disabled by default — it does not change the stock `123` panel until the user enables it):
  - the `123` symbol panel (both for the "Numeric keypad" mode with centred digits and "Top (number row)"): a **non-breaking space** key (narrow ` ` on tap, regular ` ` on long-press), a **combining acute accent** (`́`) on long-press of `.`, a full set of dashes/minuses (`− _ – — ¯`), quotes (`„ “ ” ’`) and currencies (`₽ ₴ £ €`);
  - an additional `¿↔` panel: **BB-code templates** (`[b]`, `[s]`, `[quote]`, `[spoiler]`, `[offtop]`, `[color=red]` + closing/extra tags on long-press), primes `′` / `″`, arrows, `Tab`, `℃`/`℉`, `†`/`‡`.
- Total public patches in the bundle: **25**. All 25 passed `--validate` in Morphe CLI; on Redmi Note 7 verified the toggle in "Mod settings", live `123` and `¿↔` panels with BB-codes and a clean `logcat`.

# 0.7.6 SwiftKey 9.13.21.4 (2026-12-17)

- The **"Custom layouts (Tanh / Kirhe / space arrows)"** patch moved to native 9.x binary files from **`Tanh`**'s mod (4PDA) and expanded from 12 to **29 layouts** (17 Russian + 12 English):
  - Added **`Kirhe (RU)`**, **`Kirhe (EN)`**, plus **15 variants with `<` and `>` cursor arrows beside the space bar**: `Russian (arrows)`, `Russian compact (arrows)`, `Kirhe RU+EN (arrows)` (with a `1–0 -` row, English symbols on long-press and a separate `En` button), `Kirhe RU (arrows)`, `Jazzuri (arrows)`, `Kureichyk 9 keys (arrows)`, `Llerik 8 keys (arrows)`, `4-row RU (arrows)`, `Symbols row RU (arrows)`, `QWERTY (arrows)`, `Kirhe EN+RU (arrows)`, `Kirhe EN (arrows)`, `Kureichyk EN (arrows)`, `Llerik EN (arrows)`, `Symbols Row EN (arrows)`.
  - Fixed the `KeyType` of the `En`/`Ru` key in 12 `Kirhe` files (`0x1C` → `0x09` `LayoutSwitchingKey`), fixing the `Resources$NotFoundException: No LayoutId defined for this Key` crash on SwiftKey 9.13.21.4.
- Verified compatibility of the bulk/glossy theme pack from `Tanh`'s mod (`black_stone`, `al_carbon_fiber_2`, `leather`, `xperia_darkness`, `Darkness_Transparent`, etc.) — all 65 themes were already in the **"Extra keyboard themes"** patch (enabled by default).
- All 24 patches passed `--validate` in Morphe CLI; on Redmi Note 7 verified live `Kirhe RU+EN (arrows)` with the `En` button, `<` `>` arrows by the space bar and the "Sound & vibration" section with no errors in `logcat`.

# 0.7.5 SwiftKey 9.13.21.4 (2026-12-17)

- Added the optional **"Custom layouts (Jazzuri, Llerik, Kureichyk, Kirhe, etc.)"** patch — 12 layouts (7 Russian: `Jazzuri`, `Kureichyk (9 keys)`, `Llerik (8 keys, 4 rows)`, `4-row (RU)`, `Kirhe (RU+EN)`, `Symbols row (RU)`, `PC layout (RU)`; 5 English: `Kureichyk (EN)`, `Llerik (EN)`, `Kirhe (EN+RU)`, `Symbols Row (EN)`, `Full PC (EN)`), ported from the 4PDA `SwiftKey 7.1.6.30` mod to the `9.13.21.4` binary format. All layouts are added as **separate entries** in SwiftKey's layout menu, without replacing stock ones.
- Added the optional **"iOS key sounds"** patch (replaces the "Blip" profile in *Sound & vibration*, sounds from `mihz`'s `9.10.21.15` mod on 4PDA).
- Fixed installation of APKs built directly in the mobile **Morphe Manager**: `GigaAmVoiceInputPatch` then set `android:extractNativeLibs="true"` in `AndroidManifest.xml`, eliminating `INSTALL_FAILED_INVALID_APK: Failed to extract native libraries, res=-2`. (Reverted in 0.7.17 in favour of stored `.so` + `extractNativeLibs="false"`.)
- Total public patches in the bundle: **24**. All 24 passed `--validate` in Morphe CLI; on Redmi verified direct install from Morphe, the menu of all 7 Russian custom layouts, live `Llerik` rendering and "Sound & vibration".

# 0.7.4 SwiftKey 9.13.21.4 (2026-12-17)

- Fixed text insertion in "On stop" mode when dictation is started from the custom toolbar mic button (`onResults` now commits the final result).
- The `swiftkey-9.13.21.4` branch merged into `main`: `patches-bundle.json` and `patches-list.json` in `main` now point to `v0.7.4-gigaam-mods` for SwiftKey 9.13.21.4 (fixing the "Two-finger input" patch error in the mobile Morphe Manager caused by the old 0.6.0 bundle in `main`).
- Verified the build in the mobile Morphe Manager on device (including expert mode with "Two-finger input") and live operation on Redmi Note 7 and Vivo V2419A.

# 0.7.3 SwiftKey 9.13.21.4 (2026-12-17)

- Eliminated duplicate text in "Streaming" mode for all engines (ONNX v4, GGUF, Ukrainian): atomic replacement of the interim fragment in `InputConnection` without conflicting with SwiftKey's `partialResults`.
- Added **auto-switching to Ukrainian by keyboard layout** (enabled by default in GigaAM settings): swiping the space bar to "Українська" with the Ukrainian model downloaded automatically uses `GigaAM Ukrainian`; switching back to Russian/English returns to the main engine.

# 0.7.2 SwiftKey 9.13.21.4 (2026-12-17)

- Added a third offline engine — **GigaAM Ukrainian (ONNX CTC int8)** based on [asfberlin/fast-ukrainian-asr](https://huggingface.co/asfberlin/fast-ukrainian-asr) (MIT) / [salute-developers/GigaAM](https://github.com/salute-developers/GigaAM); the repacked ONNX int8 model is hosted on Hugging Face ([ElectroUndead/sherpa-onnx-gigaam-ukrainian-ctc-int8](https://huggingface.co/ElectroUndead/sherpa-onnx-gigaam-ukrainian-ctc-int8)) and downloaded right from GigaAM settings.
- Fixed interception of the custom toolbar mic button and repeated dictation starts in "On stop" mode.
- Ready APKs switched to the slim format (`arm64-v8a`, ~170 MB without the bundled GGUF model) with stored `lib/*.so`, `resources.arsc` and `res/raw/fx_*`.

# 0.7.1 SwiftKey 9.13.21.4 (2026-12-17)

- Bundle version bumped automatically: release v0.7.1-gigaam-mods replaces v0.7.0, stale assets and releases removed to avoid old builds.
- Fixed `-fixed` APK repacking: all entries stored uncompressed in stock are now packed the same way, including the key sounds `res/raw/fx_*`. Compressed sounds made the "Sound & vibration" section crash on open (`Resources$NotFoundException` on `fx_modern_standard.wav`).
- 22 public patches in the bundle: added "English (US) by default" (on a Russian-language phone, English (US) and the full Russian layout are enabled alongside, the current one stays Russian (Compact); can be removed in settings, does not come back).
- Slim APK builds have the same contents (arm64-v8a only, no bundled GGUF model), ~177 MB because stored entries are packed as in stock.

# 0.7.0 SwiftKey 9.13.21.4 (2026-12-17)

- The whole bundle (21 public patches) adapted to SwiftKey **9.13.21.4** in a separate `swiftkey-9.13.21.4` branch. Compatibility target is 9.13.21.4 only; bundle 0.6.0 for 9.13.19.3 stayed on the `release/swiftkey-mods-2026-12-16` branch.
- 21.4 brought stock refactorings and R8 renames: the keyboard view now gets its theme via the `getCurrentTheme()` getter, is drawn through the `Lxc0/i;` interface, key geometry is field `a` of `Loc0/w0;`; touch events are wrapped in the `La0/d;` holder; the toolbar renamed the render `g` → `e`, the toggle got a lazy 12-parameter constructor with six `Supplier`s; the clipboard model was extended (shortcut, clipImageData, type, origin, time, id, isSyncFailed, entities); telemetry dispatch moved to `Lii0/a;.onEvent` → `Lhi0/k;.b`.
- Patches moved to structural fingerprints (strings, signatures, instruction shapes) instead of hardcoded obfuscated names: toolbar entry via the `toolbarPanel` string + button click; voice service resolver by the `(PackageManager) → ComponentName` signature; MSAL by string and nearby `new-instance`/`instance-of`; clipboard history by the model `toString` and reference shapes in expiry/compareTo; Arabic 123 layout by `<clinit>` strings and chooser class lookup via an enum field access; telemetry by the `(GenericRecord) → void` call, backups by parameter count, the Unit singleton is derived from the method itself; Crashlytics by the manifest flag string with a nearby `()Z` search; pinned clipboard on top fully ported to the `Lw90/*`, `Lx90/*`, `Ls90/i;`, `Lea0/b;` cluster.
- Morphe with `--validate`: all 21 patches apply to the original 9.13.21.4. Live check on Redmi — see VALIDATION.md (bundle 0.7.0 section).

# Additions to 0.6.0 (2026-12-16)

- Full Russian UI at the time: all extension strings and patch names translated to Russian; bundle name 0.5.0 → 0.6.0, file became `swiftkey-clipboard-patches-0.6.0.mpp`. Verified on Redmi Note 7 and Vivo V2419A. (Translated back to English in 0.7.17.)
- Log export: "Export logs" button in the "Debug" section of the Mods settings screen; toolbar title translated to Russian in all locales.
- Microsoft sign-in without browser check (enabled by default): bypasses the MSAL local browser preflight in SwiftKey. Verified live on Redmi on the regular `com.touchtype.swiftkey` package (account picked up, OneDrive backup succeeded). On the clone sign-in does not work by design: Microsoft's server rejects the request before the password because `redirect_uri` is not registered for the clone package.
- 66 extra keyboard themes (enabled by default): the theme set is unpacked from `themes.zip` into assets. Verified live on Redmi and Vivo (the Blue and Hidden Gems themes applied).
- Extra symbols on layouts (see the evening section below). Public patch count at that point: 20 before adding symbols and 21 after.

# Update of 2026-12-16 (evening)

- Added "Extra symbols on layouts" (disabled by default): extra long-press symbols on Russian and English layouts without switching to the symbol panel. Layout files taken from M@D--->M@X's trial build on 4PDA (based on M1zir v0.5.0); on Redmi verified live on the Russian layout (С → «, П → —).
- Public patches now 21. Ready APKs rebuilt and include the extra symbols patch.
- SwiftKey 9.13.21.4 was not supported at this point; the port was done later in bundle 0.7.0 (see the top section).

# 0.6.0 SwiftKey mods (2026-12-16)

- Ported patches from gusruben/swiftkey-mods to Morphe and SwiftKey 9.13.19.3: Hide space bar branding (structural adaptation), Disable tracking (layer on top of Disable telemetry), Enable backups (GigaAM models excluded from backup), Install alongside original (clone), Mods settings screen.
- Earlier in this release: Capital I toggle, Rainbow swipe trail, Key press ripple, Watermark key hints, Two-finger swipe (Nintype).
- `patches-bundle.json` points to release v0.6.0-gigaam-mods; at this point the bundle had 18 public patches (Microsoft sign-in browser bypass, 66 themes and extra symbols were added later — 21 in total).
- Verified on Redmi Note 7 at every stage, including a clean install; JVM tests 18/18.

# Documentation and Morphe source (2026-12-16)

- Added a simple install guide and a separate model description.
- Technical build moved from README to docs/BUILDING.md.
- Fixed Morphe links to an existing release of this repository.
- Catalog generator supports release tags with a suffix, e.g. v0.5.0-gigaam.
- This change does not change dictation behaviour and does not ship a new APK.

# 0.5.0 Keep pinned clipboard items at top (2026-12-09)

- Add an optional patch that keeps pinned clips above new copies in SwiftKey.
- Group existing pins on load and move unpinned clips back to the regular list.
- Allow manual reordering within each group.

# 0.4.0 Mac clipboard sync (2026-11-24)

- Add the optional Mac clipboard sync patch for SyncClipboard on macOS.
- Text copied on the phone goes to the Mac in the background. Text copied on the Mac reaches the phone when the keyboard opens.
- HTTPS with a pinned certificate key and a password. Works over Wi-Fi or Tailscale.
- Clips Android marks as sensitive are not sent.
- Add Mac setup and pairing QR scripts in scripts/mac.
- Experimental: Android device validation pending.

# 0.3.1 — Correct Arabic legacy variant (2026-11-11)

- Fix the restored variant: SwiftKey has two layouts with the same Arabic 123 - Legacy label.
- Select the arrangement ending the middle row with ط, with و as the third bottom-row letter and no dedicated ؤ key.
- Keep ؤ available on long-press and preserve the native key maps.
- Add binary key-map assertions for standard, compact and PC modes to distinguish primary keys from alternatives.
- When updating from v0.3.0, reselect Arabic 123 - Legacy in Languages.

# 0.3.0 — Arabic 123 legacy layout (2026-11-11)

- Add the separately selectable Restore Arabic 123 legacy layout patch.
- Expose the built-in legacy choice when Arabic 123 is available; preserve defaults and modern layouts.
- Add emitted-DEX tests for Arabic packs, repeated reads, existing legacy selections and other languages.
- Retain clipboard history and all three upstream patches.
- Experimental: Android device validation pending.

# 0.2.0 — Custom clipboard fork (2026-11-10)

- Add Keep clipboard history forever for SwiftKey 9.13.19.3.
- Fix clipboard timestamp comparison overflow for long-lived history.
- Add emitted-DEX verification and own-source publishing configuration.
- Retain the three existing patches and upstream licensing.
- Experimental: Android device validation pending.

# Changelog

## 0.7.23 / 0.7.23-beta.1 (2026-12-22)

- **Text editing panel polish:**
  - Replaced mixed-size Unicode symbols on all 24 graphic buttons with a uniform `24×24` vector `KeyIconDrawable` (`25dp`, `1.8dp` stroke) so every arrow, D-pad chevron, selection, cut, backspace, clipboard, pencil and space icon matches visually.
  - Aligned the overlay top edge to `282dp` so the top keyboard row never peeks out while SwiftKey's prediction/candidate strip stays fully visible above the panel.
- Verified `--validate --bytecode-mode FULL` against stock SwiftKey 9.13.21.4 (`18/18` standalone, `19/19` clone) and Beta 9.13.22.5 (`18/18`).

## 0.7.22 / 0.7.22-beta.1 (2026-12-22)

- **Streamlined Morphe Manager patch list (19 public patches):**
  - Hid 4 technical patches (`Mod settings screen`, `Microsoft sign-in without browser check`, `Enable backups`, `English (US) by default`) and wired them as automatic internal dependencies of `Offline GigaAM v4 voice input`.
  - Merged `Disable telemetry`, `Disable tracking` and `Disable cloud sign-in prompt` into a single **Disable telemetry and tracking** patch.
- Verified `--validate --bytecode-mode FULL` against stock SwiftKey 9.13.21.4 (`18/18` standalone, `19/19` clone) and Beta 9.13.22.5 (`18/18`).

## 0.7.21 / 0.7.21-beta.1 (2026-12-22)

- **Cleaner Morphe patch list:** hid `Fix dash and hyphen spacing` from the public Morphe Manager list and wired it as an automatic internal dependency of `Custom layouts` (25 public patches, 10 enabled by default; `res/raw/punctuation_default.json` still receives the dash/hyphen spacing fix automatically).
- Verified `--validate --bytecode-mode FULL` against stock SwiftKey 9.13.21.4 (`24/24` standalone, `25/25` clone) and Beta 9.13.22.5 (`24/24`).

## 0.7.20 / 0.7.20-beta.1 (2026-12-22)

- **Text editing panel height fix:** lowered the 5x6 text editing overlay to `272dp` so it sits cleanly below SwiftKey's prediction/candidate strip without clipping suggestions.
- Built and verified on physical Vivo V2419A (Android 17, OriginOS 7): `standalone` (25/25), `clone` (26/26) and `beta` (25/25).

## 0.7.19 / 0.7.19-beta.1 (2026-12-22)

- **New patch: Text editing panel (`default = true`)** — swipe down on the spacebar to open a 5x6 text-editing overlay right on top of the keyboard (3x3 D-pad cursor navigation with auto-repeat, `<···>` selection mode toggle via direct `InputConnection.setSelection`, home/end of line & text, word jump, select word `✎`, select line `≡`, case toggle `Aa`, delete word left/right `a←`/`→b`, Undo/Redo, Cut/Copy/Paste/Select All with monochrome clipboard icon, Tab/Enter/Space, haptic feedback and press highlight).
- **Mod settings toggle:** added "Text editing panel" switch in Mod settings under Input to toggle the swipe-down gesture on the fly without reinstalling.
- Patch count: **26 public patches** (11 enabled by default).
- Built and verified on physical Vivo V2419A (Android 17, OriginOS 7): `standalone` (25/25), `clone` (26/26) for SwiftKey 9.13.21.4 and `beta` (25/25) for SwiftKey Beta 9.13.22.5; live editing & selection verified in Google Keep and WPS Office.

## 0.7.18 (2026-12-22)

- **Экспорт раскладок (.json) на лету:** в «Настройках мода -> Пользовательские раскладки» добавлена кнопка «Экспортировать раскладку (.json)» для выгрузки любой встроенной или изменённой раскладки в файл (совместимо со SwiftkeyLayoutEditor и обратным импортом без пересборки APK). Добавлен запасной путь сохранения через MediaStore.Downloads.

## [0.1.1](https://github.com/murilosimao/swiftkey-patch/releases/tag/v0.1.1) (2026-11-09)

- Route the keyboard's native Reorder items button to the variable-count editor.
- Clarify the shortcut count and removal instructions in the editor.
- Regression checks for reducing six shortcuts to two and for the emitted native entry hook.

## [0.1.0](https://github.com/murilosimao/swiftkey-patch/releases/tag/v0.1.0) (2026-11-09)

Initial experimental release for SwiftKey 9.13.19.3.

- Local toolbar editor with shortcut selection, ordering and native layout.
- Adapted Hooman's automatic cloud sign-in prompt and telemetry patches.
- JVM tests, emitted DEX checks and local APK packaging validation.

The keyboard has not yet been validated on a physical Android device.
