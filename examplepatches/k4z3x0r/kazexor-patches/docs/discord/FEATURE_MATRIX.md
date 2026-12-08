# Discord X0R (`com.discord`) — Cross-Repository Feature Parity Matrix

Every candidate feature discovered across `Bettercord` (170), `Fifix` (191), `Venus-Patches` (79), `JaPatch` (99), and `Cordly` (79) was evaluated against Discord `356.11 - Stable`, non-root safety, and strict ethical policy boundaries.

| Feature / Capability | Upstream Source(s) | Technical Approach in Discord X0R | Disposition |
| :--- | :--- | :--- | :--- |
| Aurora X0R v2 Settings Hub & Deep Link | Original (Zaxor) | `DiscordSettingsActivity` (`exported="false"`), `zaxor-discord://settings`, `FileModule.moveFile` live config bridge | **NEW FEATURE** |
| Dynamic Zero-Metro-ID HBC98 Runtime | Bettercord / Venus / Original | Dynamic HBC98 parser/injector (`DiscordHbcEngine`) + pure-ASCII ES5 `global.__d` export matcher (`bootstrap.js`) | **IMPROVE** |
| Block Discord analytics & tracking | Bettercord / JaPatch | Native DEX structural blockers + JS `track` interception | **ADOPT & IMPROVE** |
| Block crash reporting & Sentry | Bettercord / JaPatch | `attachBaseContext` early init + native Sentry/Bugsnag neutering | **ADOPT & IMPROVE** |
| Block JankStats & TTI telemetry | Bettercord / JaPatch | Native JankStats & startup TTI method neutering | **ADOPT** |
| Disable Advertising ID & AppsFlyer | Bettercord / JaPatch | InstallReferrer + dynamic `AppsFlyerLib` subclass scan | **IMPROVE** |
| Clean tracking links & Reveal masked links | Bettercord / Cordly / Fifix | `Object.create(null)` tracking param strip + phishing/punycode/`@`/IP detector | **MERGE & IMPROVE** |
| Always open links externally | Bettercord / Venus | Native + JS `Linking.openURL` redirector | **ADOPT** |
| Anonymous upload file names | Bettercord / Fifix | Randomized pre-upload filename sanitizer (opt-in) | **ADOPT** |
| Hide Nitro upsells / Gift button / Quests / Cosmetics | Bettercord / Venus / Cordly | Pure client-side UI clutter removal (zero entitlement spoofing) | **MERGE** |
| Hide blocked/ignored & system notices | Bettercord / Fifix | Flux message stream filter + UI row suppression | **ADOPT** |
| Clean channel names / Expand bios / Collapse folders | Bettercord / Fifix | Client-side UI normalization & folder state hygiene | **ADOPT** |
| Fix social media embeds (`vx/fx/dd`) | Bettercord / Fifix / Cordly | Opt-in (`default=false`), code-block-aware URL rewriter | **IMPROVE** |
| Split long messages automatically | Bettercord / Fifix | Capped at 5 chunks + 750ms rate-limit pacing | **IMPROVE** |
| Send safety & secret guard | Original / Bettercord | Token (`mfa.*`/JWT), webhook, cloud secret & Luhn card detector on send & edit | **NEW FEATURE** |
| Confirm reactions/calls & Quick delete | Bettercord / Fifix | Accidental-tap guards + opt-in fast self-delete | **ADOPT** |
| Quiet replies (default ping OFF) | Bettercord / Cordly | `WeakSet`-tracked default `allowed_mentions.replied_user = false` | **IMPROVE** |
| Snowflake creation dates & Timestamps | Bettercord / Fifix | Pure ES5 53-bit-safe arithmetic (zero Hermes BigInt risk) | **IMPROVE** |
| Persistent drafts & Local bookmarks/filter | Bettercord / Original | Channel draft memory (cleared on `LOGOUT`) + live Aurora keyword sync | **IMPROVE** |
| Pause GIFs in GIF picker | Bettercord / Venus | Unobfuscated `FastImageViewManager.setSource` + pre-return `onAfterUpdateTransaction` + GIF/WebP/Tenor/Giphy/Klipy candidate filter | **IMPROVE** |
| Keep media & voice playing in background | Bettercord / Venus | `AudioPlayerModule.pauseCurrentPlayer(Z)V` gate | **ADOPT** |
| Full-res images / Auto-mute / Voice timer / Anti-AFK | Bettercord / Fifix | Voice state listener + CDN quality helper + call timer | **MERGE** |
| Native animation speed & 120Hz & Keep awake | Bettercord / Original | `NativeProxy.getIsReducedMotion` + `DurationScale.effectiveScale` + `FragmentAnim` + resolution-matched 120Hz + owned wake flag | **IMPROVE** |
| AMOLED pure black + OLED night dimmer | Cordly / Original | Dark-mode `colors.xml` `#000000` + in-window warm/auto-night scrim (zero overlay) | **MERGE & IMPROVE** |
| Biometric/PIN App Lock & Recents Shield | Original (Wave G Security) | `BIOMETRIC_STRONG` + PBKDF2-100k off-UI-thread + cross-reboot lockout + `FLAG_SECURE` | **NEW FEATURE** |
| Double-back exit & Floating X0R pill | Original (Zaxor) | `MainActivity.onBackPressed()` hook + in-window draggable pill (hidden when locked) | **NEW FEATURE** |
| Pin built-in Hermes bundle (disable OTA) | Bettercord / Venus | Structural OTA download/apply guard | **ADOPT** |
| Passkey re-sign compatibility hint | Venus-Patches | Actionable `RP ID cannot be validated` error message helper | **ADOPT** |
| Clone install (`com.discord.x0r`) & Branding | Original / Bettercord | Full manifest package/permission/authority/affinity/`<activity-alias>` rewrite | **IMPROVE** |
| CrashGuard & symlink-safe cache cleaner | Original (Zaxor) | Safe Mode recovery + `SecureDirectoryStream`/NIO cleaner + strict log redaction | **NEW FEATURE** |
| Paid Nitro / Free Stream / Soundboard / Spotify Free | Bettercord / Fifix / JaPatch | Server/client paid entitlement bypass | **EXCLUDED (Policy)** |
| Platform Spoof / Silent Edit & Delete / Fake Deafen / No Typing / Bypass Slowmode / Fast Delete Channels | Bettercord / Fifix / JaPatch | Account-risk Discord ToS / anti-abuse circumvention | **EXCLUDED (Policy)** |
| Aliucord / Bunny / Vendetta Xposed/Root plugins | Community | External unsigned JS loaders or root hooks | **EXCLUDED (Non-Root/Security)** |
