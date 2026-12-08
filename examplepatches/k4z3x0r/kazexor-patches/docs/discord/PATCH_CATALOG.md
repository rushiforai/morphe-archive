# Discord X0R (`com.discord`) — Patch Catalog

**Target Official Stable APK:** `356.11 - Stable` (`versionCode: 356011`, `minSdk: 26`, `arm64-v8a`, 5 DEX + `46.6 MB` HBC98 Hermes bundle)  
**Extension Module:** `:extensions:discord` (`extensions/discord.mpe`, Aurora X0R v2.1 UI, Blurple `#5865F2` accent)  
**Total Patches:** `74` (`1` base Settings Hub + `73` configurable features; `42` default-ON, `32` opt-in; **Wave M `+26` policy-clean superset expansion** with $O(n)$ ReDoS-safe & strict-mode frozen-safe pure 7-bit ASCII `bootstrap.js`)  
**Policy & Non-Root Guarantee:** 100% non-root, zero paid-Nitro/entitlement bypasses, zero Account-Risk ToS abuse (enforced by `DiscordExtensionSyncTest`).

## 1. Settings (1 Patch — Base Dependency)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Settings menu** | ON | — | Installs the Aurora X0R v2 `Discord X0R` Settings Hub (`DiscordSettingsActivity`, `exported="false"`), deep link (`zaxor-discord://settings`), launcher Dynamic Shortcut, `android:extractNativeLibs="true"` for ARM64 + x86_64 libhoudini compatibility, zero-hardcoded-Metro-ID HBC98 runtime injection, `FileModule.moveFile` bridge, bilingual VI/EN UI, 14 themes, 5 adaptive perf modes, Bento Ring Gauge, Smart Filters, Favorites/Recents, Quick Profiles + Undo, JSON Backup, and Diagnostics. |

## 2. Privacy & Telemetry (8 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Block Discord analytics & tracking** | ON | `block_analytics` | Dynamically intercepts native Discord analytics/telemetry sinks (`AppAnalytics`, `TrackingManager`, `AnalyticsTracker`) + JS `track` calls without breaking core messaging. |
| **Block crash reporting & Sentry** | ON | `block_crash_reporting` | Blocks Sentry & Bugsnag crash telemetry uploads (`attachBaseContext` initializes metadata before `SentryInitProvider.onCreate()`). |
| **Block JankStats & TTI telemetry** | ON | `block_jank_tti` | Disables frame-drop (`JankStats`) and cold-start TTI reporting pipelines to reduce background overhead. |
| **Disable Advertising ID & AppsFlyer** | ON | `block_ads_attribution` | Neuters InstallReferrer, Google Advertising ID collection, and dynamic `AppsFlyerLib` subclass trackers. |
| **Clean tracking links** | ON | `clean_tracking_links` | Strips `utm_*`, `fbclid`, `gclid`, `si`, `igsh`, and referral query params on outgoing/incoming links inside JS & native handlers. |
| **Reveal masked & suspicious links** | ON | `reveal_masked_links` | Flags mismatched `[text](url)` markdown links, IP-host phishing URLs, `@` credential tricks, punycode (`xn--`), and mismatched domains inline. |
| **Always open links externally** | ON | `open_links_externally` | Routes external `http(s)` links through Android's default browser instead of Discord's in-app Chrome Custom Tabs/WebView. |
| **Anonymous upload file names** | OFF | `anonymous_file_names` | Randomizes uploaded attachment filenames before send to avoid leaking local timestamps or device naming schemes (opt-in). |

## 3. Clean UI & Anti-Upsell (9 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Hide Nitro upsells & Shop clutter** | ON | `hide_nitro_upsells` | Suppresses Nitro promo banners, Shop upsell cards, and nagging trial modals without touching any server-side entitlements. |
| **Hide Gift Nitro button** | ON | `hide_gift_button` | Hides the Gift Nitro button in the chat composer to free up typing space. |
| **Hide Quest promo banner** | ON | `hide_quest_banner` | Hides sponsored Quest promotional banners and quest notification badges. |
| **Hide decorative cosmetics & clan flair** | OFF | `hide_cosmetics_flair` | Hides animated avatar decorations, profile effects, and clan tags for cleaner chat readability (opt-in). |
| **Hide blocked & ignored messages** | ON | `hide_blocked_messages` | Collapses "Blocked Message" and "Ignored Message" placeholder rows completely in channels. |
| **Hide system join & boost notices** | OFF | `hide_system_messages` | Hides noisy member-join and server-boost system notices in busy servers (opt-in). |
| **Clean channel names** | OFF | `clean_channel_names` | Normalizes excessive decorative symbols/separators in channel names for cleaner navigation (opt-in). |
| **Always expand profile bios** | ON | `always_expand_bios` | Displays full user and server profile bios without requiring an extra "View more" tap. |
| **Auto-collapse server folders on launch** | OFF | `collapse_folders_on_launch` | Automatically collapses expanded guild folders on startup to keep the sidebar compact (opt-in). |

## 4. Chat & Productivity (10 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Fix social media embeds (3rd-party vx/fx/dd)** | OFF | `fix_social_embeds` | Opt-in privacy-disclosed rewriter converting Twitter/X, Instagram, TikTok, and Reddit links outside code blocks to embed-friendly mirrors (`fxtwitter`, `ddinstagram`, `vxtiktok`, `rxddit`). |
| **Split long messages automatically** | ON | `split_long_messages` | Splits >2,000-char messages cleanly along newlines/spaces (capped at 5 chunks with 750ms pacing to respect Discord rate limits). |
| **Send safety & secret guard** | ON | `send_safety_guard` | Scans outgoing text (send & edit) for Discord tokens (`mfa.*`, JWTs), webhook URLs, AWS/GitHub/Bearer secrets, and Luhn-valid payment cards before transmitting. |
| **Confirm reactions & voice calls** | ON | `confirm_calls_reactions` | Adds accidental-tap confirmation safeguards before starting voice/video calls or reacting. |
| **Quick delete without confirmation** | OFF | `quick_delete_messages` | Skips the repetitive delete confirmation prompt on your own messages (opt-in). |
| **Quiet replies (default ping OFF)** | ON | `quiet_replies_default` | Defaults reply `@mention` pings to OFF (`WeakSet`-tracked so manual toggles still work). |
| **Account & server creation dates** | ON | `snowflake_creation_dates` | Decodes Discord Snowflake IDs using pure ES5 arithmetic (Hermes-safe, zero BigInt syntax) to display exact creation dates. |
| **Persistent unsent drafts** | ON | `persistent_drafts` | Preserves unsent channel drafts across channel switches and clears them cleanly on logout. |
| **Local message bookmarks & word filter** | ON | `local_bookmarks_filter` | Local keyword muting configured live in Aurora Hub (synced via `FileModule.moveFile` bridge) and quick local bookmarking. |
| **Discord timestamp & spoiler shortcuts** | ON | `timestamp_shortcuts` | Expands quick inline helpers (e.g. `@now`, `@in 30m`) into native Discord `<t:epoch:R>` timestamps. |

## 5. Voice, Media & Performance (9 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Pause GIFs in the GIF picker** | ON | `pause_gif_picker` | Hooks unobfuscated `FastImageViewManager.setSource` & `onAfterUpdateTransaction` to pause animated GIF/WebP previews from Tenor/Giphy/Klipy in picker grids until tapped. |
| **Keep media & voice playing in background** | ON | `keep_media_playing` | Prevents `AudioPlayerModule.pauseCurrentPlayer(Z)V` from killing voice messages/audio clips when switching apps. |
| **Full-resolution image loading** | ON | `full_res_images` | Requests crisp original CDN quality parameters (`format`/`quality`) when opening images in the viewer. |
| **Auto-mute / deafen on voice join** | OFF | `auto_mute_voice_join` | Automatically mutes your microphone upon joining a voice channel to prevent hot-mic accidents (opt-in). |
| **Voice call timer & alone alert** | ON | `voice_call_timer_alert` | Tracks live voice session duration and alerts you when left alone in a voice channel. |
| **Prevent AFK voice disconnect** | OFF | `prevent_afk_disconnect` | Keeps active listening sessions alive without triggering automatic idle disconnects (opt-in). |
| **Native animation speed & smoothness** | ON | `animation_speed_boost` | Scales native Android `FragmentAnim`, `NativeProxy.getIsReducedMotion`, and `DurationScale.effectiveScale` (clamped >=1ms to prevent view leaks). |
| **120Hz high refresh rate** | ON | `high_refresh_rate` | Selects the highest refresh-rate display mode matching the active physical resolution (API 26–35 safe). |
| **Keep screen awake in calls & viewer** | ON | `keep_screen_awake` | Extension-owned `FLAG_KEEP_SCREEN_ON` during voice/video screens without clobbering host window flags. |

## 6. Display, Security & System (11 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **AMOLED pure black dark theme** | ON | `amoled_dark_theme` | Remaps Discord's dark-mode surface tokens (`res/values*/colors.xml`) and live window backgrounds to `#000000` OLED black. |
| **OLED night comfort dimmer** | ON | `oled_night_dimmer` | In-window warm/dim comfort overlay with configurable intensity, warm tint, and auto-night schedule (zero `SYSTEM_ALERT_WINDOW`). |
| **Biometric & PIN app lock** | OFF | `biometric_app_lock` | `BIOMETRIC_STRONG` + PBKDF2-HMAC-SHA256 (100k iterations, off-UI-thread verify, confirm-PIN setup, monotonic cross-reboot lockout persistence via `.commit()`, dialog hide on `onStop()`). |
| **Privacy recents shield** | OFF | `privacy_recents_shield` | Extension-owned `FLAG_SECURE` recents & screenshot shield with optional AppLock linkage. |
| **Double-back exit guard** | ON | `double_back_exit` | Hooks `MainActivity.onBackPressed()` so accidental single Back presses don't exit Discord. |
| **Floating X0R quick-access pill** | ON | `floating_settings_pill` | Draggable in-window frosted `X0R` pill (automatically hidden when App Lock is active, zero overlay permission). |
| **Pin built-in Hermes bundle (disable OTA)** | ON | `pin_builtin_bundle` | Structural guard preventing Discord OTA bundle updates from overwriting the patched HBC98 `index.android.bundle`. |
| **Passkey re-sign compatibility hint** | ON | `passkey_resign_hint` | Replaces cryptic `RP ID cannot be validated` Credential Manager errors on re-signed builds with an actionable passkey/password guidance message. |
| **Install beside stock Discord (Clone)** | OFF | `change_package_name` | Renames package (default `com.discord.x0r`), declared permissions, provider authorities, task affinities, and launcher metadata for side-by-side coexistence with stock Discord. |
| **Custom app name & notification accent** | OFF | `custom_branding` | Customizes launcher label across `<application>`, `<activity>`, and `<activity-alias>` entries (default `Discord X0R`). |
| **CrashGuard & storage cache cleaner** | ON | `crash_guard_cleaner` | Uncaught-exception CrashGuard with Safe Mode recovery, strict token/Bearer/Cookie/Webhook/JSON redaction, and `SecureDirectoryStream` / NIO symlink-safe cache cleaner. |
