# Facebook X0R — Third-Party Licenses & Upstream Attributions

All upstream Facebook patch repositories consulted for Facebook X0R (`com.facebook.katana`, `589.0.0.103.55`) are licensed under the **GNU General Public License v3.0 (GPL-3.0)**, fully compatible with `kazexor-patches` (GPL-3.0).

## GPL-3.0 Upstream Projects Credited

1. **Hushfacebook** (`https://github.com/SysAdminDoc/Hushfacebook`) — License: **GPL-3.0**
   - Architectural reference for `589.0.0.103.55` shared `GraphQLFeedUnitEdge` feed funnel (`addNewEdgeToCollection` + outlined delegate), 4-source Stories ad pass-through, 7 kept WorkManager ad-prefetch schedulers, 6 kept ad-telemetry jobs + `AttributionIdProvider$Impl`, `BrowserLiteDIActivity`/`BrowserLiteActivity` external redirect, `ScreenshotContentObserver` + Android 14/15 callbacks, `AllowScreenshots`, `SharedPermissions` Meta coexistence, `RestoreTrust` (`PackageSignersFingerprint`), `TranslatedStart` (`CSE skip_app_inits: %s`), and `Clone` manifest + DEX own-authority remapping.
2. **Prophet1218/facebook-patches** (`https://github.com/Prophet1218/facebook-patches`) — License: **GPL-3.0**
   - Architectural reference for `FbMainTabActivity` Liquid Glass floating tab bar styling.
3. **AndrewLiang25/morphe-patches** (`https://github.com/andrewliang25/morphe-patches`) — License: **GPL-3.0**
   - Original GPL-3.0 foundation for `GraphQLFeedUnitEdge` filtering, `BlockAdPrefetch`, `BlockAdTelemetry`, `ForceExternalBrowser`, and `RestoreTrust`.

## Original Zaxor Components

- **Aurora X0R v2 Hub (`:extensions:shared-ui` + `:extensions:facebook`):** Original bilingual VI/EN Meta Blue UI framework, Bento Ring Gauge, 14 WCAG themes, Quick Profiles + Undo, positive typed JSON backup.
- **Wave G Security Suite (`FacebookAppLock`, `FacebookLogger`, `FacebookWindowController`, `FacebookRuntime`):** Original PBKDF2-100k + `BIOMETRIC_STRONG` App Lock, cross-reboot lockout, Meta token/cookie redaction, and NIO symlink-safe cache cleaner.
