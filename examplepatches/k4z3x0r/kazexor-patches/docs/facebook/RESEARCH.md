# Facebook X0R (`com.facebook.katana`) — Upstream Research & Technical Architecture

## 1. Target Official Stable APK Verified Baseline

- **Package:** `com.facebook.katana`
- **Official Stable Version:** `589.0.0.103.55` (`versionCode: 707827228`, `minSdk: 26`, `arm64-v8a`)
- **APK Structure:** Split XAPK (`com.facebook.katana.apk` + `config.mdpi.apk`), **34 uncompressed Android 11+ DEX files**, `31` declared `<provider>` authorities (all under `com.facebook.katana.*`), `7` declared permissions (`2` Meta-shared: `com.facebook.permission.prod.FB_APP_COMMUNICATION`, `com.facebook.receiver.permission.ACCESS` + `5` katana-owned).
- **Verified Official Meta Signing Certificates (`apksigner verify --print-certs`):**
  - V3 (`minSdk 33+`): `911d604446084ca7f4760b775bfc160fa8702441240a7258645d7a72c4312d27`
  - Legacy V2/V3 (`minSdk 24-32`, SHA-1 `8a3c4b26...fa2b9`): `e3f9e1e0cf99d0e56a055ba65e241b3399f7cea524326b0cdd6ec1327ed0fdc1`

## 2. Upstream Ecosystems Investigated (All Verified GPL-3.0)

| Upstream Repository | License | Target Version | Key Insights Adopted / Improved |
| :--- | :--- | :--- | :--- |
| **SysAdminDoc/Hushfacebook** (`132` patches) | GPL-3.0 | `589.0.0.103.55` | Shared `GraphQLFeedUnitEdge` single-funnel architecture (`addNewEdgeToCollection` + Redex-outlined static/private-instance body detection), 4-source Stories ad pass-through, 7 kept WorkManager ad-prefetch schedulers, 6 kept ad-telemetry jobs + `AttributionIdProvider$Impl` null MatrixCursor row, `BrowserLiteDIActivity` + `BrowserLiteActivity` external redirect, `ScreenshotContentObserver` + Android 14/15 callbacks, `AllowScreenshots` window/LayoutParams flag rewriting, `SharedPermissions` Meta coexistence, `RestoreTrust` (`PackageSignersFingerprint`), `TranslatedStart` (`CSE skip_app_inits: %s`), and `Clone` manifest + DEX own-authority rewriting. |
| **Prophet1218/facebook-patches** (`1` patch) | GPL-3.0 | `589.0.0.103.55` | `FbMainTabActivity` Liquid Glass frosted floating navigation bar architecture. |
| **AndrewLiang25 / Just-a-lurker** (`20` / `13` patches) | GPL-3.0 | `577–589` | Foundational `GraphQLFeedUnitEdge` funnel, `BlockAdPrefetch`, `BlockAdTelemetry`, and `RestoreTrust` certificate lineage patterns. |

## 3. Core Architectural Innovations in Facebook X0R

1. **Zero Hardcoded Redex Names (`LX/*` Prohibited by CI):** Every single bytecode anchor uses kept Meta model/component names (`FacebookApplication`, `FbMainTabActivity`, `GraphQLFeedUnitEdge`, `GraphQLFeedStoryCategory`, `BrowserLiteDIActivity`, `BrowserLiteActivity`, `AttributionIdProvider$Impl`, `ScreenshotContentObserver`) or behavioral/string fingerprints verified on `589.0.0.103.55`.
2. **Single-Funnel News Feed Guard (`zaxorHidesEdge`):** All feed filters share one static helper on `GraphQLFeedUnitEdge` and one entry guard on the resolved `addNewEdgeToCollection` funnel body, eliminating multi-patch branch-target collisions.
3. **Zero-Conflict Meta Ecosystem Coexistence & Preinstalled-Stock Clone:** `facebookChangePackageNamePatch` depends directly on `facebookCoexistMetaRestoreTrustPatch`, guaranteeing shared Meta permissions move to `app.zaxor.facebook.*` and all 31 `com.facebook.katana.*` authorities move to `com.facebook.katana.x0r.*` (both in manifest AND DEX string literals via `FacebookHooks.remapOwnAuthority`) so `com.facebook.katana.x0r` runs cleanly right next to preinstalled stock Facebook (`589.0.0.100.55`) without hitting stock providers or signature conflicts.
4. **Aurora X0R v2 Hub + Wave G Security:** Bilingual VI/EN Meta Blue (`#0866FF`) Hub with Bento Ring Gauge, 14 WCAG themes, Quick Profiles + Undo, positive typed JSON backup, PBKDF2-100k + `BIOMETRIC_STRONG` App Lock, and strict Meta token/cookie redaction (`EAAA*`, `c_user`, `xs`, `datr`, `fr`, `sb`).
