# KazeXor Omega — Dormant & Hidden Local Customization Research

- **Generated:** `2026-12-15T20:49:30Z`
- **Section 6.3 Authorization Policy:** Strictly exposes only legitimate local presentation, diagnostic, icon, layout, and accessibility capabilities already compiled into the stock APK without falsifying server entitlements, subscriptions, or DRM.

| Application | Dormant / Underutilized Stock Capability | Classification | Engineering Disposition |
|---|---|---|---|
| **1.1.1.1 WARP** (`6.38.12`) | `DiagnosticsActivity`, `ConnectionInfoActivity`, `DnsLogActivity`, `SplitTunnelRoutesActivity`, `TrustedNetworksActivity`, `FamiliesSettingsActivity` | `LOCAL_DIAGNOSTIC_UI` | **Exposed** in WARP Command Deck & Edge Trace Studio (`default = true`). |
| **1.1.1.1 WARP** (`6.38.12`) | `WarpPlusState.UNLIMITED` (`AccountData`) & `CertificatePinner` bypass | `SERVER_ENTITLEMENT / SECURITY` | **EXCLUDED & REMOVED** per Section 6.3 & Section 22. |
| **Facebook** (`590.1.0.55.111`) | Built-in `<activity-alias>` launcher icon variants & notification badging channels | `LOCAL_PRESENTATION` | **Exposed** via Launcher Icon Studio & Vivo/OEM Zero-Badge Sync (#248). |
| **SoundCloud** (`2026.12.04-release`) | Built-in `Sunset` & `Lavender` `<activity-alias>` launcher icons + ExoPlayer `PlaybackParameters` speed/pitch | `LOCAL_PRESENTATION / AUDIO` | **Exposed** in `SoundCloudAudioStudio` (`0.5x–2.5x` speed/pitch + icon switcher). |
| **CapCut** (`20.6.0`) | Timeline default-ending (`MultiTrackLayout.setNeedEpilogue(false)`) vs `com.vega.subscriptionapi` Pro assets | `LOCAL_PREF vs SERVER_PRO` | **Free-tier Epilogue toggle exposed**; paid `GeneratorRemoveWatermarkConfig` **EXCLUDED & REMOVED**. |
| **Duolingo** (`6.108.3`) | `RiveAnimationView` / `LottieAnimationView` reduced-motion controls & `SessionActivity` script scaling | `LOCAL_ACCESSIBILITY` | **Exposed** in Motion Comfort & Target-Script Magnifier (`100%–145%`); Super/Max/Energy **EXCLUDED**. |
| **Locket Widget** (`2.5.0`) | Coil 3 `coil3_disk_cache` capacity (`10–768 MiB`), History v4 pagination window, 7-day friend profile cache | `LOCAL_CACHE_TUNING` | **Upgraded** for pure Native Kotlin `2.5.0` with `20%` free-space safety clamp. |
| **Waze** (`5.30.0.0`) | `waze.com/ul?ll=` coordinate extraction & night OLED HUD projection | `LOCAL_NAVIGATION_UX` | **Exposed** via Universal `geo:` Converter & Mirrored Windshield HUD. |
| **Tinder** (`17.47.0`) | `DecoratedRec.getDistance_mi()` local unit conversion & `GamepadView` tap confirmation | `LOCAL_UX_SAFETY` | **Exposed** (`mi <-> km` inline converter + Super-Like/Boost confirmation); Gold/Deblur **EXCLUDED**. |
