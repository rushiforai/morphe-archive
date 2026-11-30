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
