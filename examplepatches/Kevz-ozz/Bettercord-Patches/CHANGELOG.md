## [0.0.13](https://github.com/Kevz-ozz/Bettercord-Patches/compare/v0.0.12...v0.0.13) (2026-12-15)

### ✨ New Features

* **Discord - Force mobile notifications (`forceMobileNotifications`):** Added per-device & this-device notification switches with active online-session suppression, batch device toggles, `1500ms` per-channel flood cooldown, consistent `quietHours` gating, monochrome `ic_notification_24dp` notification icon, local Android `NotificationManager` alerts, explicit strictly-local privacy notice, and automatic export/log redaction (`#35`, thanks `@masterwukong`)
* **Discord - On-device Gemini Nano, Local AI & AI Companion Studio (`aiReply`, Beta):** Marked the entire AI Companion clearly as **Beta** (`Draft-Only Safe Mode` + `BETA` badge), removed hardcoded model presets in favor of live model auto-detection across AICore Gemini Nano, local Ollama / `llama.cpp` / PocketPal / LM Studio servers, and Cloud BYOK APIs (`/v1beta/models` & `/models`), added Identity & unfinished-draft context awareness (`You → Chat`, offline Context Packet Preview), opt-in 100% local **Learn My Typing Style**, 1-tap Tone Bar (`Natural | Casual | Concise | Funny`) in `Ask AI Anything`, 3 Quick Reply Ideas, Proofread, Cancel AI, per-channel AI bar mute, and **"Ask AI"** Features search (`#41`, thanks `@FexFIZZ`)
* **Discord - Visual Theme Studio & Local SAF Folder Sync (`customThemes`):** Added Android Storage Access Framework (SAF) folder sync for local `.json` themes and `.ttf`/`.otf` fonts plus a live Visual Theme Studio editor with instant mock Discord UI preview, 4 starter presets, WCAG `< 4.5:1` contrast warning, Edit in Theme Studio long-press action, RGB mixer, undo, and JSON export (`#38`, thanks `@RABIDYOTE`)
* **Discord - Disable Play Store updates (`disablePlayStoreUpdates`):** Added Morphe manifest patch (enabled by default for non-mount installs) setting `android:versionCode="2147483647"` and clearing `versionCodeMajor` so Google Play stops prompting or overwriting stock-package `com.discord` installs without affecting `ClientInfoModule`

### 🐛 Bug Fixes

* **Discord - Collectibles Shop / Orbs resilience & Get Nitro restoration (`hideUpsells`):** Fixed `#16662` (`useAndroidUnsyncedFilter`) array-transform compatibility inside `#16660` (`useFilteredAndSortedProducts`) so Shop product cards (`HeroBlock`, `FeedBlock`, `ShelfBlock`, `ShopCategory`) render without `undefined is not a function`, preserved `Set` returns on `#9327` (`useLoadedGoogleSkuIds`) for Orbs checkout, cleared stuck `isFetchingGoogleSkus` spinners on Play Billing connection errors, added 3-arg `#11305` -> `#6381` mobile price fallback, added `ShopErrorBoundary` + `Nitro Store Unavailable` fallback, and kept **Get Nitro** visible by default with 1-tap restore (`#40`, thanks `@Everettwuzhere`)
* **Discord - Startup `AppContainer` hook slot isolation:** Fixed `TypeError: Cannot create property 'current' on number '1'` in `useRequestGatewaySocket` by isolating `#16066` `AppContainer` from hook slot `#0` drift and assigning unique component hook tags
* **Discord - Routes, timezones, segmented bar & settings sync:** Fixed 7 broken Hub/Search navigation routes via `FEATURE_PAGE_ROUTES`, fixed `userTimezones` profile clock rendering when `betterProfile` is bundled with badges off (`#37`, thanks `@FexFIZZ`), added wrapping layout for `>4`-item `bettercordSegmented` controls, and synced draft `useState` hooks across all settings pages
* **Discord - Strict Morphe patch selection parity:** Fixed leftover hooks and UI entries when Morphe patches are disabled by enforcing exclusive CLI selection filtering across Better UI overrides, Extensions Studio, and Presets
* **Discord - No-branding Morphe manifest decoding:** Fixed `diagnosticsRestartManifest` and `aiReplyManifest` using `resourcePatch` instead of `rawResourcePatch` so patching without **Custom branding** or **Background media** never hits `SAXParseException`
* **Discord - Web Quest Runner (`quests`):** Fixed `st.api.post is not a function` with full-export REST discovery + `fetch` fallback, added `PLAY_ON_DESKTOP` & `STREAM_ON_DESKTOP` store hooks with cleanup, `stream_progress_seconds`, `Chrome/146` UA, and login `originWhitelist` (`#44`, thanks `@6ixOnTop`)
* **Discord - Quest Auto-Logout Safe Mode (`quests`):** Fixed auto-logouts by enabling `questsSafeMode` across upgrades to block `desktop: true` requests on mobile tokens, clamping `video-progress` `leeway = 0`, adding post-enroll reaction pacing, and preloading `#8804` (`#45`, thanks `@pohir88-lang`)
* **Discord - Notifications, Media Viewer, Custom Mods & Kotlin polish:** Fixed `forceMobileNotifications` muted-server/blocked-user/Quiet Hours filtering (`#6948`/`#5248`/`#11018`) & `DMs & @mentions` scope, preserved Discord CDN auth params in `betterMediaViewer` `Copy clean link`, added `metro.findByStoreName` to `customAddons`, and silenced Kotlin deprecation warnings in `Diagnostics.kt` & `ImageEditorDialog.kt`
* **Discord - Picture-in-Picture & video background mode (`backgroundMedia`):** Fixed PiP black-screen rendering by switching video view instantiation to `TextureView` and adding a **Picture-in-Picture / Audio only** background video switcher (`#32`, thanks `@HUE-Stern`)
* **Discord - Nitro Themes switch & saved gradients (`nitroThemes`):** Fixed the **Unlock Nitro themes** switch turning itself off after a restart once a gradient was saved, by storing saved theme data under its own key instead of over the switch, and recovering gradients saved in the old format
* **Discord - Nitro Themes & 355.10 Perk Gates (`nitroThemes`, `unlockSoundboard`, `freeNitro`, `appIcons`, `unlockStreamQuality`):** Fixed `#10082` perk eligibility routing for Discord `355.10` (`#1395` `PerkConfigType`/object tokens & `#10081` `PremiumPerkGates` functions), hooked `#5534` `isNitroGatedMobileTheme`, forced `#17891` `themeSelector: null` when `"nitro"` or unset, captured synced & unsynced local gradient selections, and added `#11260` + `#19230` soundboard unlock hooks (`#47`, thanks `@XXXTofig`)
* **Discord - Action Sheet Pipelines, Sheet Dismiss Keys & Props (`betterChannelMenu`, `fastDeleteChannels`, `viewRaw`, `hiddenChannels`):** Fixed stacked wrappers on `#10895`, `#12633`, `#15675`, and `#19068` using `sheetInnerPipeline` & `composeAfterHooks` with throw isolation, fixed `ChannelLongPress-<channelId>` dismiss keys (`#48`), cleared leaked `trailing`/`subLabel`/`badge`/`hint` props in `sheetAddRow`, updated delete/profile row variants to `"danger"`, and fixed `#18951` `ChannelInfo` forwarding (`#48`, thanks `@FexFIZZ`)

### 🔧 Improvements

* **Discord - Platform & Device Spoofer Presets, REST Headers & Live Re-IDENTIFY (`platformSpoof`):** Added **Galaxy S24** (`SM-S921B`), **Pixel 9 Pro**, **iPhone / iOS 18.3**, and sanitized **Custom JSON** presets (`__proto__`/`constructor` stripped), synced spoofed headers to both Gateway `IDENTIFY` (`#16119`) and REST `X-Super-Properties` (`#1350` + `#20824`), and added **Apply live (drop session)** re-IDENTIFY + updated UI & Morphe account-risk notice (`#46`, thanks `@ilickft`)
* **Discord - Hide Upsells `357.17` Coachmarks & CI Hook Audit (`hideUpsells`):** Added `#9636.Coachmark` suppression (`hideUpsellsCoachmarks` toggle), 10 `355.10` upsell modules, plus 10 new `357.17` upsell/coachmark modules (`#16103`, `#14051`, `#14065`, `#14067`, `#14093`, `#16631`, `#17590`, `#17591`, `#18224`, `#18225`), replaced removed `ShopNitroUpsellBanner` with `ExpressiveNitroUpsell` (`#11359`), and added Gates #8–#9 in `port_check.py` auditing `70_activate_init` hook exports, `ChannelLongPress` dismiss keys, and extension R8 reflection classes
* **Discord - `357.17 - Stable` (`357017`) Upgrade, Privacy Blockers & Hook Pipelines:** Upgraded all HBC98, DEX/R8, Media3 (`Lkg/q;` / `Les/x1;` / `Lju/x;`), OkHttp (`Lo90/h;` / `Lk90/*`), Pastel reply, Font/Emoji, Highlight drawer, Handsfree, and Metro bindings from `355.10` to **Discord `357.17 - Stable` (`357017`)**, added 5 new `HbcPrivacy` telemetry blockers (`105` total HBC targets), added 3 `performanceBoost` tracker hooks (`#19515`, `#16749`, `#19840`), consolidated stacked wrappers on `ChatInput`, `UserProfileMutuals`, `ChatViewWrapper`, `GuildTag`, and `MessageActionCreators` into throw-isolated pipelines (`composeAfterHooks` / `composeMethodPipeline`), added **Copy effective JSON** to `PlatformSpoofSettings`, and fixed `hbc.py` stale `.index.pkl` cache detection in `upgrade_port.py`

* **Discord - Streamlined Hub, Tabbed Studios & Quick Tweaks UI:** Redesigned **Bettercord Hub** with a 2-column Studio Cards Grid + collapsible drawers, converted `FeatureFilterBar` to a compact 2-row toolbar (`Beta` filter chip + always-visible Quick Jump / Edit / Active count), refactored **Quest Studio**, **AI Companion Studio**, **Custom Wallpapers**, and **Rich Presence Studio** into clean segmented tabs, added real custom text-input editing + DM/friend pickers to **Local Nicknames**, snippet editing to **Quick Replies**, and in-settings DM/channel picking to **Favorite Channels** (`#18`, `#41`, `#42`)
* **Discord - Native Image Editor studio overhaul (`imageEditor`):** Redesigned `ImageEditorDialog.kt` top header chrome (wrapping `centerCapsule` cleanly inside `centerWrapper` to prevent button overlap on narrow screens), `dp()`-scaled responsive sizing, dynamic Undo/Redo dimming, double-tap canvas zoom toggle (`1x` / `2.2x`), proper JPEG vs PNG alpha preservation, working vertical/horizontal aspect-locked crop drags, zero-copy overlay undo history with safe bitmap recycling, UI-thread render capture, post-edit upload compression order, and stale temp file cleanup (`#19`, thanks `@2kshoka`)
* **Discord - Cross-patch stability & correctness fixes:** Fixed `ScrollPerf` Safe Mode flag path, fixed `BackgroundMedia` `"audio"`-mode `pipPlayer` timer leak, fixed `MediaCompressor` early audio output format initialization, wired SAF fonts directly to `SystemFont`, scoped `customWallpaper` transparency to active wallpapered channels only, preserved disabled state across `customAddons` SAF sync, and added Kotlin 4-bit `requireLowRegisters` + `requireUnpatched` guards
* **Discord - Brazilian Portuguese translation overhaul (`pt-BR`):** Integrated `@ViictorNunes`'s native Brazilian Portuguese translation improvements (`1,110` updated localization strings and `2,128` override polishings, `#39`, Co-authored with `@ViictorNunes`)
* **Discord - User Timezones relative diffs, Region Tabs & Profile badge (`userTimezones`):** Upgraded `TimezonePickerSheet` with region tabs (`Popular` | `UTC` | `Americas` | `Europe` | `Asia/Pacific` | `All`) and close header, added relative offset calculation (`+2h ahead` / `-5h behind` / `Same as you`) across profiles and optional chat badges, resolved `@username` labels, `Pick DM or friend...`, `Clear all`, and standalone `#15872` profile badge support (`#34`, `#37`, thanks `@masterwukong`, `@FexFIZZ`)
* **Discord - Contributors & Discord upgrade tooling:** Added `@NaenWhite` (`#36`) to README bug-report credits and added cross-platform `scripts/hbc/upgrade_port.py` for future Discord Android target upgrades
* **Discord - Custom AMOLED accent & Rich Presence controls (`amoledPreset`, `customRPC`):** Added full custom hex/RGB accent tuning for AMOLED themes (`#33`, thanks `@masterwukong`) and elapsed time offset, timer reset, conditional rule badge, time-window/status auto-apply rules, and auto media detection for Custom Rich Presence (`#42`, thanks `@FexFIZZ`)
* **Discord - Custom Mods sandbox upgrades (`customAddons`):** Added SAF `mods/` folder sync, `// @name/@description/@author/@version` header parsing, in-app `Edit code` sheet action, `patcher.before`, persistent per-mod `storage`, starter templates, minimal `vendetta` wrapper (`metro`/`patcher`/`storage`), and explicit Vencord desktop DOM notice (`#43`, thanks `@FexFIZZ`)
* **Discord - Contributors & thanks:** Huge thanks to `@masterwukong` (`#33`, `#34`, `#35`), `@NaenWhite` (`#36`), `@FexFIZZ` (`#37`, `#41`, `#42`, `#43`, `#48`), `@RABIDYOTE` (`#38`), `@ViictorNunes` (`#39`), `@Everettwuzhere` (`#40`), `@6ixOnTop` (`#44`), `@pohir88-lang` (`#45`), `@ilickft` (`#46`), `@XXXTofig` (`#47`), `@HUE-Stern` (`#32`), and `@2kshoka` (`#19`) for bug reports, translations, and feature ideas shaping `v0.0.13`

## [0.0.12](https://github.com/Kevz-ozz/Bettercord-Patches/compare/v0.0.11...v0.0.12) (2026-12-10)

### ✨ New Features

* **Discord - 8 Better UI override patches:** Added **Better message menu** (`betterMessageMenu`), **Better media viewer** (`betterMediaViewer`), **Better chat composer** (`betterComposer`), **Better user profile card** (`betterProfile`), **Better voice control bar** (`betterVoicePanel`), **Better channel menu** (`betterChannelMenu`), **Better server menu** (`betterServerMenu`), and **Better settings quick jump** (`betterSettingsNav`) (`185` total patches, `172` Safe)
* **Discord - Built-in image editor (`imageEditor`):** Added Telegram-grade native Android image editor (`#19`, thanks `@2kshoka` for the feature request) from the media viewer, composer, and pre-upload attachment flow with EXIF auto-orientation, pinch-to-zoom & pan, aspect-locked crop (`Free` / `1:1` / `4:3` / `16:9`), rotate, flip, pen/highlighter/shapes (`Arrow`, `Box`, `Circle`), real mosaic/soft privacy blur, sticker stamps, styled draggable text overlays, brightness/contrast/saturation/warmth/vignette adjustments, quick filter presets, undo/redo, reset, and 1-tap attach-to-chat (`#11153` / `#8873`)
* **Discord - Link shortener, Quest badge & composer safety:** Added **Built-in link shortener** (`linkShortener` `/shorten: <url>` + hold-menu shortener via TinyURL / is.gd / v.gd, `#30`, thanks `@FexFIZZ`), **Quest rewards claim badge** (`questRewardsBadge` Hub/Quests claimable counter, `#29`, thanks `@FexFIZZ`), **Confirm before sending stickers** (`stickerConfirm`), **Confirm before joining servers** (`inviteConfirm`), **Disable swipe-to-reply** (`noSwipeToReply`), and **Disable auto-emoji conversion** (`noAutoEmoji`)
* **Discord - Human-like Quest timing (`quests`):** Added customizable human-like pause cadence (`questsHumanMode`), min/max delay range, break frequency, and randomized heartbeat jitter
* **Discord - Bettercord Hub navigation & Quick Jump:** Added command-palette **Quick Jump**, tabbed Hub browsing, pinned favorites, health cards, and live `useLanguage()` reactivity across 63 Settings pages

### 🐛 Bug Fixes

* **Discord - Keep media playing (`backgroundMedia`):** Fixed `355.10` R8 class, field, and Media3/ExoPlayer reflection names in `BackgroundMedia.kt` (`#32`, thanks `@HUE-Stern` for the bug report; awaits Android 17 verification)
* **Discord - AMOLED theme contrast (`amoledPreset`):** Fixed selected channel background contrast against unread channel labels on pitch-black OLED displays (`#25`, thanks `@farizmohd70` for the bug report)
* **Discord - Voice volume boost (`voiceVolumeBoost`):** Fixed boosting one speaker above `200%` muting other users by clamping `PreloadedUserSettings` sync volumes at `200` and capping WebRTC gain cleanly (`#26`, thanks `@Zolnyx` for the bug report)
* **Discord - Chat GIF scroll performance (`ScrollPerf.kt`):** Fixed animated GIF and sticker scroll stutters by pausing Fresco drawables during active drags/flings and resuming on idle (`#27`, thanks `@Del235` for the bug report)
* **Discord - Animation speed & smoothness (`smoothAnimations`):** Fixed Reanimated `TransitionSpecs` timing/spring ghosting artifacts (`#13`, thanks `@NMBlanco` for the bug report; awaits device confirmation)
* **Discord - Extension & settings reliability:** Fixed edge nullability/crash guards in `Diagnostics.kt`, `MediaCompressor.kt`, `PcmFileInput.kt`, and `PcmTools.kt`, plus missing `useLanguage()` hooks on 63 settings pages

### 🔧 Improvements

* **Discord - Custom Rich Presence Studio & GoLive streaming (`customRPC`, `unlockStreamQuality`):** Upgraded Custom Rich Presence Studio UX and asset URL/CDN normalization (`#18`, thanks `@CreeperboytriGM`, `@ilickft`, and `@keydolt`) and expanded `1080p` / `1440p` / `Source` `60 FPS` and WebRTC stream bitrate hooks (`#31`, thanks `@ha5680162-source`)
* **Discord - Contributors & bug report credits:** Full credits added in README and changelog for all bug reporters and feature contributors (`#1`–`#32`)

### ⚡ Performance Improvements

* **Discord - Scroll-time Fresco GIF throttling:** Eliminated chat fling frame drops by halting idle/off-rest animated drawable updates while scrolling

## [0.0.11](https://github.com/Kevz-ozz/Bettercord-Patches/compare/v0.0.10...v0.0.11) (2026-12-07)

### ✨ New Features

* **Discord - Unified Settings Header & Hub Favorites:** Added a sticky control header across all configurable patch pages with a live ON/OFF toggle, Safe / Client-Only / Account Risk tags, 1-tap Pin to Hub, 1-tap Reset to Defaults, scope notes, and live language updates, plus Pinned Favorites, Recently Used chips, and colored Health status on Bettercord Hub
* **Discord - Chat & channel exporter (`chatExport`):** Added full chat history export (up to 5,000 messages with rate-limit pacing) and custom date-range filters (`YYYY-MM-DD` plus 24h / 7d / 30d presets) (`#20`, thanks `@masterwukong` for the feature request)
* **Discord - Gallery image pickers & default patches:** Added device photo picking for both **Custom Rich Presence** (`#18`) and **Custom Wallpapers** (`.png`/`.jpg`/`.webp`/`.gif` + clipboard URL paste), included `customWallpaper` and `customAddons` in Morphe Manager defaults (kept **OFF by default** inside Bettercord, `#16`, thanks `@gaiseric56`), and added honest per-patch scope notes

### 🐛 Bug Fixes

* **Discord - Animation speed & smoothness (`smoothAnimations`):** Fixed animation speed scaling on Discord `355.10` (`#13`, thanks `@NMBlanco` for the bug report) across side panels, Home Drawer swipe, Action Sheets, bottom tabs, Voice Panel/PIP, native overlay modals, CSS transitions, RN Animated, and screen transitions (`0x` Instant through `1.5x` Relaxed; known issue: ghosting artifacts can still occur on non-`1x` presets)
* **Discord - Auto Quest Completer (`quests`):** Fixed automatic logouts on older/primary accounts (`#22`, thanks `@ipratikbhoir` for the bug report & logs, and `@Wolfkid200444` & `@dxckie-cell` for the `Questify+` WebView runner reference) by removing desktop spoofing from mobile video quests, adding an isolated Web Quest Runner for desktop/activity quests, and adding 1-tap Accept All / Claim All / Restore Skipped actions
* **Discord - Custom Rich Presence images (`customRPC`):** Fixed Custom RPC images showing `?` on Android (`#18`, thanks `@CreeperboytriGM` for the bug report and `@ilickft` for the asset-key advice) by resolving Discord CDN attachments and external asset URLs properly, and fixed gallery image upload failures using native Android multipart uploads with `pomf2.lain.la` and `catbox.moe` fallback
* **Discord - Hide blocked messages (`hideBlocked`):** Fixed blocked and ignored users' messages still showing up when many features are enabled at once (`#21`, thanks `@pohir88-lang` for the bug report)
* **Discord - User local timezones & nicknames (`userTimezones`, `localNicknames`):** Fixed saved timezones and local nicknames not showing up next to usernames in chat on `355.10` (`#23`, thanks `@Nebroc351` for the bug report) by rendering them directly inside `RowGenerator` (`#9159`) for both messages and reply headers
* **Discord - Features list & Hub routes:** Fixed a crash when opening **Features & Patches**, fixed the **About & Troubleshooting** Hub shortcut, and fixed 5 broken icons
* **Discord - Broken patch & Kotlin crash fixes:** Fixed **Prevent AFK voice disconnect**, fixed multi-sentence truncation and fallback in **Translate outgoing messages**, fixed double confirmation dialogs in **Confirm leaving group DMs**, fixed video/stream detection in **Keep screen awake**, fixed voice/delete/double-count tracking in **Discord Achievements**, fixed **Detailed message reactors** loading & Burst Super Reactions, fixed **Show all typing users**, **Clean username display** & nameplate flair stripping, **Voice volume boost** in-call sliders, **Confirm before calling** Skip mode, and live keystroke updates in **Composer character counter** on `355.10`, and removed unsafe null-assertion crash risks across native Android media, audio, font, emoji, and Monet extensions

### 🔧 Improvements

* **Discord - Patch QoL & UI upgrades:** Upgraded **Bypass slowmode** with sequential FIFO queueing, upgraded **Invite link inspector** with authenticated invite lookups and a full info sheet, added channel/DM search & favorites to **Quote & forward anywhere**, removed the 25-emoji limit in **Browse & save server emojis** with search & Copy URL, resolved real channel names in **Persistent unsent drafts** and **Unread & mentions inbox**, added member search & bulk ID copy in **Role info**, added Snooze & zero-idle timers to **Message reminders**, made all 123 **Badge Completer** games searchable, blocked 12 more Nitro/Shop/Orbs/Sticker upsells in **Hide Nitro upsells**, expanded **Clean tracking links** (Threads, Instagram, Spotify, Amazon, TikTok), and expanded cache & `/telemetry` blocking in **Performance & Speed**
* **Discord - Contributors & thanks:** Thanks to `@ipratikbhoir` (`#22` bug report & logs), `@Wolfkid200444` & `@dxckie-cell` (`Questify+` reference), `@CreeperboytriGM` & `@ilickft` (`#18` bug report & advice), `@pohir88-lang` (`#21` bug report), `@Nebroc351` (`#23` bug report), `@NMBlanco` (`#13` bug report), `@masterwukong` (`#20` feature request), `@gaiseric56` (`#16` feature request), and `@edentenza` (`#17` One UI 6.1 bug report & workaround)

### ⚡ Performance Improvements

* **Discord - Smooth scrolling, startup & battery:** Cached chat timezone formatters, batched telemetry updates, tightened chat scroll memory overhead, added `0.25x` & `1.5x` animation speed presets, and stopped background reminder polling timers whenever no reminders are pending

## [0.0.10](https://github.com/Kevz-ozz/Bettercord-Patches/compare/v0.0.9...v0.0.10) (2026-12-03)

### ✨ New Features

* **Discord - Custom wallpapers (`customWallpaper`):** Added Custom Wallpapers (`#14`, thanks `@kamadotanjirodemonlayerhashira-web`) with device image upload, URL input, live interactive preview, 1-tap Quick Look presets, scaling (`Cover`/`Contain`/`Stretch`/`Center`), position, blur (`0–24px`), brightness dimming (`20%–100%`), tint overlay, global (`Chat & DMs only` or `All Discord UI`) scope, and per-chat, DM & server pickers
* **Discord - Custom & local add-ons (`customAddons`):** Added an opt-in, Safe-Mode-guarded experimental local JS add-on loader (`#16`, thanks `@gaiseric56`) with `.js` file import, paste-to-add, starter example template, reload/pause-all controls, and explicit untested/experimental warning banner
* **Discord - Bettercord Hub, Logs & Battery/Network boosts:** Pointed the Bettercord bar shortcut to **Bettercord Hub**, added Wallpapers/Themes/Search/Health quick chips, 1-tap **Copy Diagnostic Report**, **Export Debug Log (.txt)**, and **Report Bug on GitHub** actions, and added `perfNetworkSaver` + `perfBatterySaver` to **Performance & Speed**

### 🐛 Bug Fixes

* **Discord - Quest autocomplete crash:** Fixed Issue `#15` (thanks `@MalignantApoptosis`) (`TypeError: undefined is not a function` in `handlePress`) by adding `header.onClose` and safe `onPress` guards in `openSimpleSheet()` and `Promise.resolve(questsFetch(true))` safety in `QuestSettings`
* **Discord - Animation speed & smoothness:** Fixed Issue `#13` (thanks `@NMBlanco`) (`smoothAnimations` having no visible effect on `355.10`) by replacing frozen `#5541`/`#5930` timing/spring config objects and duration constants via `replaceValue()`, hooking `#1655` `useReducedMotion` for `0x` Instant, and syncing `enableLayoutAnimations`
* **Discord - Startup, `355.10` module IDs & UI fixes:** Fixed early-boot `listImport`/`realImport`/`splitRealImport`/`decorateDefine` crash vectors (`#17`, thanks `@edentenza`), `Diagnostics.kt` `restartApp()` Safe Mode trips (`nitroThemes`, etc.), wallpaper screen bleed-through and cache leaks, `30` stale `351.10` module IDs (`serverInfo`, `serverEdit`, `pauseInvites`, `viewRaw`, `listImport`, `splitRealImport`), `Badge Completer -> Pinned game` sheet selection, and stale `BugIcon` (`13324`)

### 🔧 Improvements

* **Discord - Contributors & thanks:** Huge thanks to `@kamadotanjirodemonlayerhashira-web` (`#14`), `@gaiseric56` (`#16`), `@MalignantApoptosis` (`#15`), `@NMBlanco` (`#13`), and `@edentenza` (`#17`) for feature ideas, bug reports, and device details that helped shape `v0.0.10`

## [0.0.9](https://github.com/Kevz-ozz/Bettercord-Patches/compare/v0.0.8...v0.0.9) (2026-12-02)

### ✨ New Features

* **Discord - 8 Safe-tier QoL patches:** Added **Chat & channel exporter** (`chatExport`), **Clean username display** (`cleanUsernames`), **Local friend nicknames** (`localNicknames`), **User local timezones** (`userTimezones`), **Confirm leaving group DMs** (`guardLeaveGroup`), **Prevent AFK voice disconnect** (`noBandwidthKick`), **Message reminders** (`messageReminders`), and **Discord timestamp builder** (`timestampBuilder`)
* **Discord - Built-in Theme Gallery & Badge Completer upgrades:** Upgraded `amoledPreset` into a 6-palette offline **Theme Gallery** (Pitch-Black AMOLED, Catppuccin Mocha, Dracula, Nord Frost, Midnight Navy, Rosé Pine) with a live chat preview card, added `Hide NSFW games` + `Pinned game` picker to **Badge Completer**, and added a Hub Quick Actions strip (`Presets`, `Trim RAM`, `Backup`, `Restart`)

### 🐛 Bug Fixes

* **Discord - Remove anything (`hideAnything`):** Fixed Issue `#12` by remapping all 45 `HIDE_HOOKED` and `hideAnythingHooks` module IDs to `355.10`
* **Discord - Toggle persistence & Highlight bar:** Fixed reload-required toggles turning back off after `Restart Discord now` (added `ensureFiles()` and 150ms flush settle before exit), and fixed `Highlight message bar` `0 dp` setting not hiding the gutter bar
* **Discord - `355.10` module bindings:** Fixed stale `352.17` module IDs in `realImport` (`5177`/`5238`/`5236`) and `decorateDefine` (`hiddenChannels`, `serverEdit`, `splitMessages`), added `ReloadBanner` to `InAppBrandingSettings`, and added 6 missing features to `PATCH_CONTRACTS`

## [0.0.8](https://github.com/Kevz-ozz/Bettercord-Patches/compare/v0.0.7...v0.0.8) (2026-12-02)

### ✨ New Features

* **Discord - Achievements v2:** Upgraded to 43 tiered milestones (Bronze–Platinum) across 6 collapsible categories with secret trophies, daily streaks, per-account progress, a **Share my trophies** card, and offline **Compare with Friends** (`bc1:` codes)
* **Discord - Presets v2:** Added **Presets & Quick Setup** with 9 built-in setups (including Privacy & Stealth, Voice & Gaming, Battery Saver, Minimal Chat, and Reader Comfort), preview-before-apply, Safe Mode exclusion of Account-Risk patches, one-tap Undo, and **My Custom Presets**

### 🐛 Bug Fixes

* **Discord - Startup & Emoji picker crashes:** Fixed `smoothAnimations` `Animated.spring` config scaling crashes (handling `mass`-only configs, removing unsafe Reanimated 4 worklet mutation, and adding untouched-config fallbacks), preserved Reanimated 4 `SharedValue` identity in `hideUpsellsShowCallback` (`#11`), and wired fatal JS startup errors into `Diagnostics.kt` Safe Mode
* **Discord - Animation speed, Word Filter & Quick Replies:** Fixed `setSetting()` coercing `smoothAnimationsScale`, `wordFilterWords`, `wordFilterMode`, and `quickRepliesList` to booleans, wired `smoothAnimSync()`, and added a Live Preview test bar
* **Discord - Complete Quests:** Fixed `Refresh Quests list` not updating the UI, `WATCH_VIDEO` / `WATCH_VIDEO_ON_MOBILE` stalling on clock skew or mobile headers, `Claim reward` / `Copy reward code` export lookups (`#10133`), and missing `QuestSettings` status/row icons
* **Discord - Keyless exports & UI icons:** Fixed `inspectedExport(id)` returning `undefined` when `key` was omitted (repairing media downloads, Custom RPC visibility, Status presets, Privacy panel, and locale lookups) and fixed 10 stale `352.17` ternary icon IDs

### ⚡ Performance Improvements

* **Discord - Storage & logging:** Debounced `save()` writes (`150 ms`), turned `debugLog` off once for existing upgraded users (re-enableable under About → Troubleshooting), and stopped `migrateSettings()` from force-enabling `debugLog`

## [0.0.7](https://github.com/Kevz-ozz/Bettercord-Patches/compare/v0.0.6...v0.0.7) (2026-12-02)

### ✨ New Features

* **Discord - Spoiler & spam word filter:** Added a local word/phrase filter (`wordFilter`) to spoiler-blur or hide matching incoming messages in chat
* **Discord - Unread & mentions inbox:** Added an Unread & Mentions Inbox (`unreadJump`) to browse all unread `@mentions` and channels and jump in one tap
* **Discord - Quick reply snippets:** Added reusable reply templates (`quickReplies`) in message hold menus to send or insert into your draft in one tap
* **Discord - Invite link inspector:** Added Inspect invite (`invitePreview`) on message hold menus to preview server name, member count, and description before joining
* **Discord - Animation speed & smoothness:** Added `smoothAnimations` to scale Discord UI transition durations to Instant (`0x`), Snappy (`0.5x`), Balanced (`0.75x`), or Silky (`1.25x`)

### 🐛 Bug Fixes

* **Discord - Settings loading & restart persistence:** Fixed infinite `Loading your settings` in Patch Health and all features resetting after restart on `355.10` (`#10`) by updating `NativeFileModule` (`1149`) and `INSTRUMENTED_MODULES` (`1285`, `8846`, `8873`), adding `bettercord-settings.bak.json` recovery, and auto-clearing stale Safe Mode flags on version updates
* **Discord - Restart prompts & banners:** Fixed reload-required sub-options (`platformSpoofDevice`, `materialYouColor`, `iconPacksTheme`, etc.) not triggering restart prompts and added `ReloadBanner` to all reload-required settings pages
* **Discord - Achievements & Word Filter:** Fixed synchronous disk writes on every message in `achievements` and added master ON/OFF switches directly inside `AchievementsSettings`, `WordFilterSettings`, `UnreadJumpSettings`, and `QuickRepliesSettings`

### 🔧 Improvements

* **Discord - Features & Patches browser:** Replaced the 150-item scroll with collapsible category accordions, direct 1-tap category pills, `Recent` & `New` filter chips, `Expand all / Collapse all`, and typo/key-aware search
* **Discord - Bettercord Hub & Achievements:** Added a top-level **Discord Achievements** row (expanded to 20 milestones), **Unread & Mentions Inbox** shortcut, and **Browse by Category** quick-jump chips on the Hub, and included Achievements, AMOLED, Auto-mute new servers, Message highlights, and the 4 new QoL patches in Morphe Manager's recommended defaults

## [0.0.6](https://github.com/Kevz-ozz/Bettercord-Patches/compare/v0.0.5...v0.0.6) (2026-12-02)

### 🚀 Updated App Support

* **Discord:** Updated target from `352.17 - Stable` (`352017`) to `355.10 - Stable` (`355010`), remapping all 605 Metro modules, 101 HBC privacy hooks, 120 native privacy hooks, and all DEX/resource fingerprints

### ✨ New Features

* **Discord - Discord Achievements:** Added client-side Discord Achievements with milestone tracking, filterable progress view, unlock toasts, and haptic feedback (inspired by `ilickft`'s Revenge Achievements plugin)
* **Discord - Auto-mute new servers:** Added a toggle to mute new scheduled events (`mute_scheduled_events`) and a live session muted-server counter card
* **Discord - Message highlights:** Added a `None` (`0 dp`) left bar width option for users who only want background tinting without a left bar

### 🐛 Bug Fixes

* **Discord - Hide Nitro upsells:** Fixed `Rendered fewer hooks than expected` / `areHookInputsEqual` crash in `PremiumExpressionPickerFeatureUpsell` and `RootThemeContextProvider` by preserving Reanimated `SharedValue` objects on `useShowNitroUpsellCallback` and preventing `hookComponent` from double-invoking components
* **Discord - Restart persistence:** Fixed settings and state resetting on restart by serializing `flushSave()` across all restart/reload paths, preventing `appIcons` from resetting custom icons during cold boot, preserving `amoledPreset` in `SystemColors`, and restoring all runtime feature states on launch
* **Discord - Hide anything & Custom RPC:** Fixed `PhoneHangUpIcon` / `VideoDenyIcon` icon IDs and `customRPC` `UserProfileStore` export lookup on `355.10`

### 🔧 Improvements

* **Discord - Profile bar & presets:** Added a pending-reload badge to the Bettercord profile bar button and included `youBarSettings` in the Essentials preset
* **Discord - Pitch-black AMOLED & Performance:** Added a live `#000000` + accent swatch preview card to AMOLED settings, an off-state banner to Performance & Speed, expanded `featureActiveNote` summaries across 25+ features, and expanded `Clean tracking links` parameters
* **Discord - Thank You:** Sorry for taking so long on these bug fixes — thank you to everyone who reported issues, suggested patches, and helped (`ilickft` for the Revenge Achievements inspiration, and everyone on GitHub Issues)

## [0.0.5](https://github.com/Kevz-ozz/Bettercord-Patches/compare/v0.0.4...v0.0.5) (2026-11-29)

### 🐛 Bug Fixes

* **Discord - Pitch-black AMOLED theme:** Fixed Pitch-black AMOLED turning off after restarting Discord and accent color changes not applying immediately
* **Discord - Custom themes:** Fixed built-in offline themes (`Catppuccin Mocha`, `Nord Frost`, `Tokyo Night`, `Rose Pine`, `Gruvbox Dark`, `Solarized Dark`) turning off after restarting Discord

### 🔧 Improvements

* **Discord:** Organized all 154 patches into clear Morphe Manager sections (`Core & Branding`, `Chat & Messages`, `Voice & Media`, `Appearance & Themes`, `Servers & Profiles`, `Privacy`, and `Account Risk`) with curated Recommended defaults and all Account Risk patches off by default
* **Discord - Custom branding:** Added a simple Side-by-side vs Replace stock Discord install mode selector and optional App name hint while keeping Custom branding off by default

## [0.0.4](https://github.com/Kevz-ozz/Bettercord-Patches/compare/v0.0.3...v0.0.4) (2026-11-29)

### ✨ New Features

* **Discord - Bettercord Hub & Features UI:** Cleaned up the Hub layout with native grouped rows, a single-row filter bar with a Category picker sheet, inline active-option summaries, and per-feature reset buttons
* **Discord - Quest Studio v2:** Added a live Quest queue in settings showing active Quests, progress, rewards, queue priority (`Expiring soonest`, `Shortest first`, `Orbs first`), per-Quest prioritize/enroll/skip actions, and reward claim / code copy
* **Discord - Custom Themes Gallery:** Added 6 built-in offline themes (`Catppuccin Mocha`, `Nord Frost`, `Tokyo Night`, `Rose Pine`, `Gruvbox Dark`, `Solarized Dark`) inside Custom Themes
* **Discord - Voice call sleep timer:** Added a 15–120 minute voice disconnect timer with a 1-minute warning toast and quick cancel
* **Discord - Copy code blocks:** Added a Copy code block option to message hold menus for copying fenced code blocks cleanly
* **Discord - Preview Discord message links:** Hold messages containing `discord.com/channels/...` links to inspect the linked message or jump straight to it
* **Discord - Pinned favorite channels:** Star any text or voice channel from its hold menu into a Favorite Channels list
* **Discord - Browse & save server emojis:** Added a Browse emojis & stickers sheet to server hold menus for quick downloading
* **Discord - Rich Presence, Log, Dates & Gestures:** Added `{time}`, `{date}`, `{guilds}`, and `{friends}` variables plus auto-yield in Custom RPC, a `This Chat` filter + export in Message Log, `Friends Since` duration on profiles, and configurable double-tap actions
* **Discord - Support links:** Added Ko-fi sponsorship metadata and a Support link in About

### 🐛 Bug Fixes

* **Discord - Startup UI mount:** Fixed a boot hang on the Discord logo caused by `autoVoiceMute`, `charCounter`, `recentChannels`, and `autoMuteNewGuilds` eagerly requiring stores synchronously during `FluxDispatcher` (`#584`) initialization

## [0.0.3](https://github.com/Kevz-ozz/Bettercord-Patches/compare/v0.0.2...v0.0.3) (2026-11-28)

### ✨ New Features

* **Discord - Official Morphe Signing (`MorpheSig1`):** Releases are now Ed25519-signed in the `.mpp` ZIP comment with the public key published in `morphe-signing.pub` and `patches-bundle.json`, plus a custom `patches-bundle.png` source icon and auto-generated `PATCHES.md`
* **Discord - Three-tier Risk Warnings:** Added clear Safe / Client-Only / Account Risk labels in Morphe patch descriptions, in-app warning cards, and a confirmation dialog before enabling any Account Risk patch (`badges`, `quests`, `platformSpoof`, `silentDelete`, `silentEdit`, `fastDeleteChannels`); all features still start off by default
* **Discord - Live character counter:** Shows a live `count / limit` badge (`2000` or `4000` for Nitro) in the chat composer with configurable show thresholds
* **Discord - Persistent message drafts:** Saves unsent channel drafts locally in `bettercord-drafts.json` and restores them automatically after restarting Discord
* **Discord - Quick privacy toggles:** One-tap controls in Bettercord Hub & settings for Online/Idle/DND/Invisible status, Activity Sharing, Hide Typing, and a one-tap Stealth preset
* **Discord - Pitch-black AMOLED theme:** Built-in pure `#000000` OLED dark theme across React Native and native Android chat surfaces with selectable accent colors and zero external theme URL needed
* **Discord - Scheduled quiet hours:** Silences in-app message banners and/or chimes during a configurable daily 24-hour window without changing your online status
* **Discord - Share message as quote:** Adds a Share as quote action to message hold menus that opens Android's native share sheet with formatted quote text and attribution
* **Discord - Voice volume boost (up to 400%):** Raises per-user and stream voice volume sliders above Discord's 200% cap up to 300%, 400%, or 500%

### 🐛 Bug Fixes

* **Discord - Rich Presence Studio:** Fixed external image URL resolution by calling `ApplicationAssetUtils.getAssetIds` (`#8652`) instead of `fetchAssetIds`, which returned a map rather than an array
* **Discord - Custom status presets:** Fixed `clearAfter` expiry values by resolving Discord's `ClearAfterValues` enum (`#11095`) instead of passing raw strings
* **Discord - Call connect & join vibration:** Fixed connection state matching by resolving `RTCConnectionStates` from Discord constants (`#1087`) instead of relying solely on hardcoded strings
* **Discord - Patch Health & Self-Test:** Fixed 3 contract checks (`removedAlerts` `#7446`/`#9037` and `hiddenChannels` `#17696`) that checked nested methods instead of `default`, and split telemetry into Contracts Loaded vs Hooks Fired plus Risk Tier
* **Discord - Language settings:** Fixed missing translation-source disclosure by adding a note that non-English packs are machine-translated

## [0.0.2](https://github.com/Kevz-ozz/Bettercord-Patches/compare/v0.0.1...v0.0.2) (2026-11-28)

### ✨ New Features

* **Discord - Rich Presence Studio:** Upgraded Custom Rich Presence with external large/small image URLs (via Discord's external-assets proxy), up to 2 clickable profile buttons, party size counters, countdown timers, custom Twitch/YouTube stream URLs, custom Application IDs, saved profiles, and a live check if Discord's Activity Sharing is turned off
* **Discord - Custom branding:** Expanded the APK icon palette to 16 presets (including true `#000000` AMOLED Black and Bettercord Indigo), added a full-bleed vs centered safe-zone icon fit toggle, and added a custom Android push notification accent color option
* **Discord - Custom in-app branding:** Added live customization for Bettercord's Settings title, Hub wordmark, and optional chat input placeholder without needing to re-patch
* **Discord - Custom status presets:** Added one-tap saved custom statuses with emoji, text, and Online/Idle/DND/Invisible presence switching
* **Discord - Keep screen awake in calls:** Holds Android's native wake lock during active voice/video calls and streams and releases it as soon as you leave or background the app
* **Discord - Auto-mute new servers:** Automatically mutes and suppresses `@everyone`/`@here`/role pings and mobile push on newly joined servers without touching existing ones
* **Discord - Translate outgoing messages:** Translates messages before sending with `/tr <lang>` (or auto-translate mode) while keeping mentions, custom emojis, URLs, and code blocks intact
* **Discord - Save emojis & stickers:** Added gallery download and full-resolution CDN link copy buttons directly to custom emoji and sticker detail sheets
* **Discord - Copy Spotify track & cover art:** Added a profile menu option to copy the song/artist, open or copy the track link, or save the 640px album cover
* **Discord - Always expand profile bios:** Removes line clamping on user profile bios so full About Me text shows right away
* **Discord - Auto-spoiler media uploads:** Automatically marks outgoing photos, videos, or all attachments as spoilers across all chats, servers, or NSFW channels
* **Discord - Personal note badges:** Shows an inline badge/snippet on messages from people you've saved a Discord note on, plus a quick view row in the message menu
* **Discord - Recent channels & DMs switcher:** Keeps a searchable list of your last 20 visited chats with a quick Jump to previous chat option in channel menus
* **Discord - Call connect & join vibration:** Vibrates briefly when voice connects, disconnects, or someone joins your empty voice channel

### 🐛 Bug Fixes

* **Discord - Save avatars and server icons:** Fixed gallery downloads silently falling back to copying the URL by routing through Discord's permission-aware `MediaSourceUtil.downloadMediaAsset` first
* **Discord - Quick text macros:** Fixed macros and `/ts` timestamps expanding inside fenced code blocks, inline code spans, and URLs
* **Discord - Patch Health & Self-Test:** Fixed 10 existing runtime features missing from `PATCH_CONTRACTS` so self-test now covers 100% of bundled features
* **Discord - GitHub Releases CI:** Fixed re-tagged releases staying stuck in Draft by passing `--draft=false --latest` on `gh release edit`

## 0.0.1 (2026-11-28)

### 🚀 Updated App Support

* **Discord:** Initial release for Discord `352.17 - Stable` (`352017`) with 130 Morphe patches, 10 native Android DEX extensions, and 29 language packs

### ✨ New Features

* **Discord:** Added Bettercord Hub, Extensions & Styling Studio, Performance & Speed Booster, Patch Health & Self-Test, Crash-Loop Safe Mode, and per-hook error circuit breakers
* **Discord:** Added chat, sending, profile, server, voice, appearance, and privacy patch suites including deleted message retention, bulk delete, local bookmarks, message translation, Tenor GIFs, link embed fixes, custom themes, Material You, account switcher, custom Rich Presence, text macros, auto-mute on voice join, voice logger, and Krisp fullband

### 🐛 Bug Fixes

* **Discord - Mobile Screenshare:** Fixed Android 14–17 screensharing failing with missing permission errors and fixed the 6s ForegroundService tear-down race during the capture prompt
* **Discord - Blank Survey Modal:** Fixed empty "Okay / No thanks" Discord survey modals by guarding `SurveyStore.getCurrentSurvey()` against malformed payloads
* **Discord - Native Android 17 Extensions:** Fixed `BackgroundMedia` ForegroundService crash on pause, `SystemColors` RecyclerView color rebinding, `Diagnostics` edge-to-edge bar contrast, OpenType color-emoji font validation, Bluetooth LE Audio support, and float PCM decoding in `MediaCompressor`
