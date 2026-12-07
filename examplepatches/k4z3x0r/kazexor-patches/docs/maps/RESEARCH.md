# Google Maps (`com.google.android.apps.maps`) — Reverse Engineering & Multi-Repository Research

> **Target Application:** `com.google.android.apps.maps`  
> **Verified Supported Versions:**
> - `26.47.00.1022347503` (`versionCode: 1068892333`, `minSdk: 29`, `arm64-v8a`)
> - `26.44.06.1006895251` (`versionCode: 1068856906`, `minSdk: 29`, `arm64-v8a`)
> **Official APK Signing Certificates (Verified via `apksigner verify --print-certs`):**  
> - Signer #1 SHA-256: `7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053` (Google LLC)  
> - Signer #2 SHA-256: `f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83` (Google LLC)

---

## 1. Upstream Repository Survey (All 14 Community Morphe Repositories)

All 14 public Morphe Google Maps patch repositories listed on Morphe's community directory were cloned, audited for GPL-3.0 license compatibility, analyzed for structural DEX stability on `26.47.00.1022347503`, and screened for root-free safety and policy compliance:

| # | Repository | License | Latest Upstream Target | Integrated Capabilities & Engineering Disposition |
|---|---|---|---|---|
| 1 | `johninnld/nl-morphe-patches` | GPL-3.0 | `26.47.00.1022347503` | Core 26.47-updated base (33 patches + `maps-car.mpe` native Android Auto host projection + external Waze/Flitsmeister alert receiver + System Voice + microG-RE/original microG + Power Saving + Offline Saved + Speed/Flock cameras). |
| 2 | `bearinmindcat/morphe-patches` | GPL-3.0 | `26.44.06.1006895251` | v2.10.4 refinements ported to `26.47.00.1022347503`: `ScrollRow.java`, `MediaPanel.java`, `ReviewCounts.java`, `AppLanguage.java`, `ScreenCapture.java`, `Res.java`, `SearchAds.java` (enhanced with case 10 sponsored row filtering), `HideScreenshotSharePatch`, `BetterOfflineMapsPatch` (register fix), `NavigationReviewCountsPatch` (26.47 `INVOKE_INTERFACE` fix), `BlackThemePatch` (`appLanguagePatch` dependency), `LightMapPatch`, `MapRegionPatch`, `RectangleShapesPatch`, `BluePinPatch`, `LegacyIconPatch`, `AnyMediaAppPatch`, `MediaPanelClosablePatch`. |
| 3 | `v1rtu0s/morphe-googlemaps-blitzer` | GPL-3.0 | `26.36.04.973607363` | Live Blitzer.de/Atudo mobile speed trap & radar alerts (`BlitzerMobileCamerasPatch` + `BlitzerCameraFeed.java`) wired directly into Maps' speed-camera overlay and chime pipeline. |
| 4 | `fangkampanat/google-maps-automotive-patches` | GPL-3.0 | `26.44.06` | Ported every mobile-applicable capability to `26.47.00.1022347503`: `BydBatteryRangePatch` (opt-in EV battery/range card), `BydMotionSensorsPatch` (opt-in BYD DiLink 3 `smi230` dead-reckoning IMU bridge with automatic quarter-turn calibration), `EvBatteryIconPatch` (opt-in color-coded EV arrival battery pill via `BatteryOnArrivalInfo`), and `ShortLinkExpanderPatch` (direct HTTPS `maps.app.goo.gl` expansion without Play Services). Verified via DEX probe that AAOS-only classes (`LimitedMapsActivity`, `EmbeddedClusterActivity`, `EmbeddedCentralDisplayReachabilityProvider`) do not exist in mobile `26.47.00`, and mobile GPS already requests `997 ms`. |
| 5 | `ShindouAris/morphe-patches` | GPL-3.0 | `26.44.06.1006895251` | `ElevateRightNavButtonsPatch` (fixed for 26.47 `IF_EQZ`/`IF_NEZ` & `Laogx;->a`), `AllowMorpheYouTubeMusicPatch` (rewritten with clean scoped `<queries>`, zero `QUERY_ALL_PACKAGES`), `PictureInPictureTogglePatch`, `NoLiveUpdateNotificationPatch`. |
| 6 | `Dan1elTheMan1el/Morphe-Patches` | GPL-3.0 | `26.47.00.1022347503` | `ShowAllMapIconsWhileNavigatingPatch`, `NavigationVehicleInAllTravelModesPatch`, `FindHubPeopleOnAndroidAutoPatch`, `DittoNavatarPatch`, `PokemonGoAutoCatcherStatsPatch`. |
| 7 | `kennyric/byd-maps-patches` | GPL-3.0 | `26.44.06` | Cross-checked BYD EV instrumentation & Android Auto card structure; consolidated cleanly into `BydBatteryRangePatch` without duplicate hooks. |
| 8 | `Johnnycyan/waze-morphe-patches` | GPL-3.0 | `26.44.06` | Cross-checked Waze-to-Maps alert bridge protocol; supported via unified external alerts provider interface. |
| 9 | `fangkampanat/gmaps-patches` | GPL-3.0 | `26.44.06` | 100% integrated on `26.47.00.1022347503`: `DeviceCertificationPatch`, `NavigationAudioRoutingPatch`, `NavigationTtsEnhancementPatch`, `ActivityResultRegistry` `IntentSender` crash guard inside `MicrogLocationDialogPatch`, plus `PictureInPictureTogglePatch`. |
| 10 | `selim-durmus/ungoogled-maps-local-enhancements` | GPL-3.0 | `26.44.06` | `HomeWorkShortcutsPatch` + `LabelSearchSuggestionsPatch` unified into `maps.mpe` with zero cross-bundle hacks. |
| 11 | `shuili1013/Maps-AA-AnyMode-Morphe` | GPL-3.0 | `26.44.06` | `AndroidAutoTravelModesPatch` (structural rewrite for 26.47 + `CarConnectionHandler` crash guard) and `AndroidAutoTemplateOnlyPatch`. |
| 12–14 | `richomeless/x-swipe-patch`, `bartlomiejfornalczyk/morphe-patches`, `rhubarbshoelaces/morphe-patches` | GPL-3.0 | `26.44.06` / Misc | Audited; overlaps cleanly with core Ungoogled/Bearinmind privacy, navigation, and UI suites. |

---

## 2. Wave 3 Ecosystem & Sibling-App Research (`64 → 80` Non-Root Patches)

In Wave 3, we surveyed proven non-root patterns across the broader Morphe / ReVanced ecosystem and KazeXor sibling apps (`Locket`, `Zalo`, `Messenger`, `SoundCloud`, `Netflix`), screened out stock-redundant items (verified `AndroidManifest.xml` in Maps `26.47.00` already declares `enableOnBackInvokedCallback=true`, `allowBackup=true`, and `resizeableActivity=true` — so zero placebo patches were added), and engineered **16 genuine, bytecode-verified Wave 3 patches**:

| Wave 3 Group | Verified `26.47.00` DEX / Resource Anchors | Shipped Patches |
|---|---|---|
| **Integrity & Update Defense** | Play Core `Lbvpg;` (`"com.google.android.play.core.install.BIND_UPDATE_SERVICE"`), `Lbvpg;->b()`, `Lbxyt;->c()`, `Lahwh;->c/d(Lbvoy;)Z`; `PackageManager.getInstallerPackageName` in `Lbdtd;->a` & `Lcanm;->a`; `AndroidManifest.xml` `versionCode`; `res/xml/network_security_config.xml` (`res/8GD.xml`, `0x7f170033`) | `BypassUpdatePromptsPatch`, `SpoofInstallerSourcePatch`, `ChangeVersionCodePatch` (opt-in), `TrustUserCertificatesPatch` (opt-in) |
| **Map UX & Native Feature Unlocks** | `ScalebarView.onAttachedToWindow()` (`"always"`) + `ScalebarView.d()` animator; `LiveViewEntryViewModelImpl` (`Lpat;->h()Z`); `Lbace;->eW` (`"speed_limits_ever_shown"`) in `Lawzk;->g`; `Lbace;->ga` (`"three_dimensional_buildings"`) + `Lcrbl;->p:Z` in `Lkrt;->r` & `Lawzk;->g`; `Shapes.wrap()` font scale; `Lod;->z(Lod;)V` ComponentActivity root back fallback | `AlwaysShowScaleBarPatch`, `HideLiveViewButtonPatch`, `UnlockSpeedLimitsSettingPatch`, `Unlock3dNavigationBuildingsPatch`, `CustomFontScalePatch`, `DoubleBackExitPatch` |
| **Display Comfort & Ergonomics** | `MapsActivity` `onResume` / `onWindowFocusChanged` via `findMapsActivityMethod()` (`WindowManager.LayoutParams.screenBrightness`, `DecorView` night dimmer scrim below lock shield, `Activity.setRequestedOrientation`, API 30+ `WindowInsetsController`) | `ScreenComfortPatch`, `OrientationAndImmersivePatch` |
| **Security, Location Privacy & Offline GPX** | `Application.ActivityLifecycleCallbacks` (`MapsWindowSecurity`) + per-`Window` `FLAG_SECURE` bitmask + API 33+ `setRecentsScreenshotEnabled(false)` + `KeyguardManager`; location ingestion (`Lajvg;->onLocationChanged`, `Lajpc;->onLocationChanged`, 3 `getLastKnownLocation` callers `Lmof;->N` / `Lalgf;->L` / `Lbgrw;->F`, GMS `LocationResult` callers `Lakqn;->a` / `Lbghx;->a`); standalone `MapsGpxRecorder` + pure-Java OLC Plus Code / DMS / External Nav (`MapsCoordToolkit`) + SAF `.json`/`.gpx` export | `AppLockPatch`, `PrivacyShieldPatch`, `VirtualLocationPatch`, `GpxTripRecorderPatch` |

---

## 3. Wave 4 Expansion (`80 → 92` Non-Root Patches) & Multi-Version Matrix Research

### 3.1 Wave 4 Feature Expansion (12 Brand-New Non-Root Patches)
Every Wave 4 candidate was screened against existing Wave 1–3 patches to guarantee **zero duplication** (e.g., `satellite_on_at_startup` was already live inside `AndroidAutoOptionsPatch` + `Shapes.java`, and `Always show map scale bar` was already shipped in Wave 3 — both duplicate slots were replaced with verified bytecode unlocks) and structurally anchored across **both** `26.47.00.1022347503` and `26.44.06.1006895251`:

| Wave 4 Group | Verified Dual-Version (`26.47` / `26.44`) Anchors | Shipped Patches |
|---|---|---|
| **Map Canvas & Place-Sheet UX** | `WatermarkLogoState.<init>(ZZ)V` (`Lovl;` / `Lotl;`) + `WatermarkOverlay` (`Lrgp;` / `Lred;`); `video_autoplay_preference` & `allow_video_autoplay_opt_in` (`Lbamh;->A()` / `Laxop;->m()`, verified `Boolean.FALSE` + `IF_EQZ`); `gen_ai_search_opt_in` (`Lalyk;->f()` / `Lalnj;->f()`); sparse `Configuration.densityDpi` in `Shapes.wrap()`; `MapsScreenComfort` live dusk/dawn `Handler` timer | `HideMapWatermarkPatch`, `DisableVideoAutoplayPatch`, `HideAskMapsPromosPatch`, `CustomDisplayDensityPatch`, `AutoNightDimmerPatch` |
| **Privacy, Offline & Navigation Unlocks** | HaTS gate `force_disable_hats_surveys_for_testing` (`Laggw;->f()` / `Lafws;->f()`, verified `IF_NEZ`) + `"ShakenDialog"` `shake_to_send_feedback_default_off` (`Lagbj;->a` / `Lafrl;->a`); `offline_download_wifi_only` readers (`Lblhc;->V()`/`Lagiq;->tg()` & `Lbhxw;->H()`/`Lafyk;->vs()`); `navigation_alert_options_setting` (`Lawzk;->g` / `Lawnm;->g`) + `navigation_play_speed_camera_full_audio_setting` server gate (`Lbmfr;->q` / `Lblyr;->q`, verified `IF_EQZ`) | `DisableSurveysAndShakeFeedbackPatch`, `AllowOfflineMobileDataPatch`, `UnlockSpeedCamAudioAndAlertsPatch` |
| **Offline Navigation Toolkits & Regional Companion** | Path-scoped `MapsActivity` `<intent-filter>`s + offline `MapsExternalLinks` (`java.net.URI` + anchored coords + `MapsAppLock` gate); offline `MapsParkingSpot` (`parking_*` PII excluded from backups); standalone + HUD `MapsTripComputer` (Haversine + glitch rejection + fuel/EV cost); scoped 5-package `<queries>` `VietMapAlertsPatch` (zero `QUERY_ALL_PACKAGES`) | `ExternalMapLinksPatch`, `ParkingSpotSaverPatch`, `TripComputerPatch`, `VietMapAlertsPatch` |

### 3.2 Multi-Version Support & Honest `26.48` / `26.49` Probe Findings
- **Unlocked & 100% Verified (`COMPATIBILITY_MAPS`):**
  1. **`26.47.00.1022347503`** (`vc=1068892333`) — latest flagship build (80/80 Default + 91/91 Full Opt-In `--validate --verify-with-sdk` + real-device E2E).
  2. **`26.44.06.1006895251`** (`vc=1068856906`) — widest Morphe community baseline used by 8/14 upstream repos (restored dual-version `NativeNavigationPatch` + `NativeContentBindings`, structural `<clinit>` + hoisted-zero `AndroidAutoOptionsPatch`, `()Z`/`()Ljava/lang/Boolean;` `HideLiveViewButtonPatch`, and trimmed 6-method `MapsWarningVoice` contracts to eliminate `DisableHapticsPatch` collision; 80/80 Default + 91/91 Full Opt-In `--validate --verify-with-sdk` + live install & Hub verification on `49d8c506`).
- **Probed Next-Gen Roadmap (NOT claimed in `COMPATIBILITY_MAPS`):**
  - **`26.48.01.1027729593`** & **`26.49.00.1032234246`** (SHA-256 `E36B7A731FD804A60E282AE5946BAE6517A5C1F468784205A4C9D2F454008133`) were probed directly via Morphe CLI in Wave 6: **`62 / 89` default patches already match structurally out of the box** (`RC=0` with `--continue-on-error`), while 7 top-level + dependency-level patches (principally `NativeNavigationPatch` + `maps-car` ~40 obfuscated projection classes and `MapsWarningVoice` + `MapsGuidanceCoordinator` ~30 obfuscated voice classes + 6 SHA-256 contract hashes) require full upstream re-mapping. Following our strict zero-placebo policy, only fully SDK-verified and device-verified versions (`26.47.00` and `26.44.06`) are advertised in `COMPATIBILITY_MAPS`.

---

## 3.3 Wave 5 Driver Safety, Thermal Shield & Emergency Offline Suite (`92 → 97` Patches)

Wave 5 adds **5 original 100% offline, zero-permission non-root patches** engineered for long-distance drivers, motorbike riders, and hot windshield mounts — all structurally verified across both `26.47.00.1022347503` and `26.44.06.1006895251`, dual-audited (`security-auditor`: **PASS**, `code-reviewer`: **APPROVE**), and integrated into the bilingual Hub & Live HUD:

| Wave 5 Patch | Core Extension & Engineering Architecture |
|---|---|
| `PersonalSpeedLimitAlertPatch` (`default = true`) | `MapsSpeedLimitAlert.java` — offline `30–160 km/h` ceiling, `4 km/h` hysteresis, `15 s` chime cooldown (`ToneGenerator` + shared `MAIN` Handler), `>85 m/s` GPS glitch rejection, imperial/metric HUD badge + red border flash, standalone GPS fallback, `MapsAppLock` containment. |
| `DrivingBreakGuardPatch` (`default = true`) | `MapsDrivingGuard.java` — continuous driving tracker (`>=10 km/h`), `minDistance = 0f` + `>=10 min` stationary/pause-gap reset, non-blocking `DecorView` rest banner strictly below `MapsAppLock.TAG_SHIELD` with live minutes update, `+15m` Snooze, and `Rested` reset. |
| `ThermalBatteryShieldPatch` (`default = true`) | `MapsThermalShield.java` + `MapsScreenComfort.reconcileBrightness()` — foreground `ApplicationContext` `ACTION_BATTERY_CHANGED` monitor (`RECEIVER_NOT_EXPORTED` on API 33+, `-40..120 °C`), `2.0 °C` cool-down hysteresis, live HUD badge refresh, unified 65% brightness cap reconciler (zero flicker/boost clobber). |
| `EmergencySosCardPatch` (`default = true`) | `MapsSosCard.java` — offline high-contrast Emergency SOS Card (Lat/Lng, DMS, Google Plus Code, Altitude, Accuracy, live sticky Battery %, explicit Virtual GPS warning, 1-tap `EXTRA_IS_SENSITIVE` Copy & safe SMS Share) with `FLAG_SECURE` dialog hardening & auto-dismiss on lock/background. |
| `QuickPlaceNotesPatch` (`default = true`) | `MapsQuickNotes.java` — offline 100-entry private waypoint vault in dedicated `MODE_PRIVATE` prefs (`zaxor_maps_quick_notes`, triple-isolated from JSON backups), 5-tag selector, `128 KB` JSON cap, full `isISOControl`/`FORMAT`/Bidi/surrogate sanitizer, monotonic IDs, 1-tap pinned `geo:` navigation, Clear All, and `MapsAppLock` + `FLAG_SECURE` dialog enforcement. |

---

## 3.4 Wave 6 Cockpit Vision, Stationary Radar, GPX Importer & P0 Hardening (`97 → 101` Patches)

Wave 6 eliminates 6 architectural/UX pain points (native API 29+ `BiometricPrompt` in `MapsAppLock` replacing secondary-Activity `onActivityResult` loops; `WeakHashMap` idempotency guard in `MapsVirtualLocation.transform()` preventing double jitter; API 30+ `PackageManager.getInstallSourceInfo()` in `MapsInstallerSpoof`; dynamic cached `Res.resolve()` in `CacheHolder` keeping `Res` `<clinit>`-free + `Res.applySystemBarAppearance()` fixing Light Mode white-on-white status/nav bars; non-destructive deferred `restartBar` + paused `live()` timer + live `mapRegion` picker fix in `CustomizationActivity`) and ships **4 new 100% offline non-root patches**:
1. **`CompassRadarPatch`** (`MapsCompassRadar.java`) — `Sensor.TYPE_ROTATION_VECTOR` stationary digital compass + straight-line Parked-Car Radar pointing to saved `MapsParkingSpot`, secured via `MapsWindowSecurity.secureDialog()`.
2. **`CockpitNightVisionPatch`** (`MapsScreenComfort.java`) — Warm Amber (`#3A1D00`) / Cockpit Red (`#3D0402`) night-vision tint modes + `Sensor.TYPE_LIGHT` tunnel auto-dimmer (`< 15 lux` / `>= 45 lux` hysteresis).
3. **`GpxWaypointImporterPatch`** (`MapsGpxImporter.java`) — XXE-free bounded regex `<wpt>`/`<trkpt>` parser + `geo:` launcher with full name sanitization & `MapsWindowSecurity.secureDialog()`.
4. **`DrivingProfilesPatch`** (`CustomizationActivity.java`) — 1-tap `Daily Commute / Night Driver / Privacy Shield / Pure Stock` profile selector in the Hub header.

---

## 4. Original Zaxor Engineering Architecture Highlights

1. **Conflict-Free `VoiceSynthesisRouterPatch`**: Deterministic dispatch (`Master Pause → ElevenLabs AI → System TTS → Stock Maps`) avoiding hook collisions while skipping `ownExtensionClass()` during TTS scanning.
2. **Process-Wide `MapsWindowSecurity` Lifecycle, `FLAG_SECURE` & Dialog Arbitrator**: Registered once in `Shapes.processStart()` via `Application.ActivityLifecycleCallbacks`, eliminating `FLAG_SECURE` ownership races between `MapsPrivacyShield` and `MapsAppLock` via a per-`Window` bitmask (`OWNER_PRIVACY_SHIELD | OWNER_APP_LOCK`), enforcing `FLAG_SECURE` & automatic lock/background dismissal on sensitive `AlertDialog` windows (`MapsSosCard`, `MapsQuickNotes`, `MapsLiveHud`), and protecting all secondary sensitive Activities, external-link rewrites, and `NativeCarService` handshakes.
3. **Unified Bilingual Customization Hub (`VI / EN / Auto`)**: Live diacritic-insensitive search across all 97 patches, Global Master Pause, Clipboard & SAF `.json` backup/restore (with strict typed allowlist + `isSensitiveKey()` denylist excluding secrets, security boundaries, `parking_*`, and `quick_notes_*` location PII), auth-gated Safe Reset, and Live Diagnostics with real-time hook counters.
4. **Structural Dual-Version (`26.47` + `26.44`) Bytecode Engineering**: Resolved `BetterOfflineMapsPatch` `v20` register overflow, `NavigationReviewCountsPatch` `INVOKE_INTERFACE` shift, `AndroidAutoTravelModesPatch` zero-extra-register `Ltrw;->h` return guard, `AndroidAutoOptionsPatch` structural `<clinit>` + hoisted-zero handling, `HideMapWatermarkPatch` `addInstructionsAtLabel` + `move-object/from16`, `MapsWarningVoice` trimmed 6-method contracts, polarity-verified `IF_EQZ`/`IF_NEZ` guards on Wave 4 bytecode patches, and strict scoped `<queries>` (zero `QUERY_ALL_PACKAGES`).
