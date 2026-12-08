# Discord X0R — Third-Party Licenses & Upstream Attributions

All upstream Discord patch ecosystems consulted for Discord X0R (`com.discord`, `356.11 - Stable`) are licensed under the **GNU General Public License v3.0 (GPL-3.0)**, fully compatible with `kazexor-patches` (GPL-3.0).

## GPL-3.0 Upstream Projects Credited

1. **Bettercord-Patches** (`https://github.com/Kevz-ozz/Bettercord-Patches`) — License: **GPL-3.0**
   - Architectural inspiration for HBC98 bundle prelude injection, `FileModule.moveFile` native<->JS promise bridge, `FastImageViewManager` GIF picker pausing, and `AudioPlayerModule` background playback.
2. **Venus-Patches** (`https://github.com/VenusIsJaded/Venus-Patches`) — License: **GPL-3.0**
   - Architectural inspiration for the Passkey re-sign UX hint (`RP ID cannot be validated`), OTA Hermes bundle pinning, and background media controls.
3. **Fifix** (`https://github.com/fyfixCOM/fifix`) — License: **GPL-3.0**
   - Feature parity reference for chat QOL (message splitting, quiet replies, snowflake dates, voice call timer, clean UI controls).
4. **JaPatch** (`https://github.com/JAPofc/japatch`) — License: **GPL-3.0**
   - Feature parity reference for native Discord telemetry, Sentry, JankStats, and AppsFlyer blocking.
5. **Cordly** (`https://github.com/lildanlid1/Cordly`) — License: **GPL-3.0**
   - Feature parity reference for AMOLED dark surface overrides and tracking link sanitization.

## Original Zaxor Components

- **Aurora X0R v2 UI (`:extensions:shared-ui` + `:extensions:discord`):** Original Java/Android UI framework (Blurple palette, Bento Ring Gauge, 14 WCAG themes, Quick Profiles + Undo, Bilingual VI/EN).
- **Zero-Hardcoded-Metro-ID ES5 Runtime (`bootstrap.js`):** Clean-room ES5 dynamic export-matching engine compatible with Hermes HBC98 without hardcoded numeric module IDs.
- **Wave G Security Suite (`DiscordAppLock`, `DiscordLogger`, `DiscordWindowController`):** Original PBKDF2-100k + `BIOMETRIC_STRONG` App Lock, cross-reboot lockout, strict secret redaction, and symlink-safe NIO cache cleaner.
