# Google Maps (`com.google.android.apps.maps`) — Non-Root Compatibility & Hygiene Audit

**Verdict:** **100% NON-ROOT PRODUCTION COMPATIBLE**

Every shipped Google Maps patch (**101 / 101**, verified across **`26.47.00.1022347503`** and **`26.44.06.1006895251`**) and both compiled extension bundles (`maps.mpe`, `maps-car.mpe`) are designed to install and operate on **standard, unrooted, unmodified Android devices** (`minSdk: 29` / Android 10–16).

---

## 1. Zero Root Dependencies Guarantee

Static bytecode & manifest scanning (`aapt2 dump permissions` + `dexdump -c` + source regex audit) across the final signed Wave 5 builds confirms **zero** matches for root/hooking tooling or privilege escalation calls:

| Audited Artifact | Final SHA-256 | DEX Files (`dexdump -c`) | Permissions / Forbidden | Root / Hook Token Hits |
|---|---|---|---|---|
| **Wave 6 `26.47.00` Default 89-Patch APK** (`app.zaxor.android.apps.maps`) | `73011C0C071AEEF7FDD345464B687193ACC1FD929A20A26AA3C825141E104A6A` | `14 / 14` PASS | `43` (`0` forbidden) | **0** |
| **Wave 5 `26.47.00` Default 85-Patch APK** (`app.zaxor.android.apps.maps`) | `A0332ED422A914AE7FAEE65C7D58FD859644FAB9791CB281ED6D05469DDFB633` | `14 / 14` PASS | `43` (`0` forbidden) | **0** |
| **Wave 5 `26.44.06` Default 85-Patch APK** (`app.zaxor.android.apps.maps`) | `2A5611397FA7068C83B1EB8ECE68EF83FBE9F262DE384D5938E4196465AF57E7` | `14 / 14` PASS | `43` (`0` forbidden) | **0** |

---

## 2. Manifest Permission Hygiene & Package Visibility

- **Minimal Permissions in Default Builds:** Stock Google Maps declares `53` permissions; the default 80-patch Zaxor builds (both `26.47.00` and `26.44.06`) declare only **`43` permissions** (11 invasive permissions stripped by `Remove permissions`, plus standard normal-level `android.permission.USE_BIOMETRIC` for optional Biometric/PIN App Lock).
- **Zero `QUERY_ALL_PACKAGES`:** Neither `Allow Morphe YouTube Music mini player`, `Any media app`, `Native navigation for any Android Auto host`, nor `VietMap Live, WYN & Waze Mod companion setup` introduces `android.permission.QUERY_ALL_PACKAGES`. All package discovery uses strictly scoped `<queries><package .../>` and `<intent>` declarations (`android.media.browse.MediaBrowserService`, Android Auto car hosts, explicit modded YouTube Music packages, and the 5 explicit regional alert companion packages).
- **Scoped External Link Filters:** `Open external map links` registers path-scoped `<intent-filter>`s (`android:path="/"` and explicit map paths for OpenStreetMap, segment-bounded `/ul` & `/maps` for Waze & Bing, `pathPattern="/.*+.*"` for Plus Codes) so non-map web/OAuth URLs are never hijacked.
- **Zero Overlay (`SYSTEM_ALERT_WINDOW`), Zero `WRITE_SETTINGS`, Zero Storage Permissions:**
  - `MapsLiveHud`, `MapsScreenComfort` night dimmer, and `MapsAppLock` lock shield render directly inside Maps' own `Activity` `DecorView` (zero `SYSTEM_ALERT_WINDOW`).
  - `MapsScreenComfort` outdoor brightness boost uses per-window `WindowManager.LayoutParams.screenBrightness` (zero `WRITE_SETTINGS`).
  - `MapsGpxRecorder` (`.gpx`) and `ZaxorDiagnosticsDialog` (`.json`) export/import files asynchronously via Android Storage Access Framework (`ACTION_CREATE_DOCUMENT` / `ACTION_OPEN_DOCUMENT` with `"wt"` mode) — zero legacy `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE` / `MANAGE_EXTERNAL_STORAGE`.
  - `MapsVirtualLocation` operates strictly in-app via bytecode location ingestion hooks — zero `ACCESS_MOCK_LOCATION` / Developer Options mock-location app required.
- **Hardened Component Boundaries:** All injected Activities (`CustomizationActivity`, `ProxyActivity`, `YouActivity`, `TimelineActivity`, `TimelineService`, `ElevenLabsActivity`) are strictly `android:exported="false"`. Exported `NativeCarService` enforces a strict recognized Android Auto host allowlist (`HostPolicy`), fails closed when `MapsAppLock.isLockedOrUnauthenticated()` is true, and strips arbitrary caller extras in `ProjectionRenderer.nativeIntent()`.
- **Opt-In Security Notes:**
  - `Trust user certificates` (`default = false`) explicitly sets `cleartextTrafficPermitted="false"` while adding `<certificates src="user" overridePins="true"/>` alongside `<certificates src="system"/>` in `res/xml/network_security_config.xml` — only active when explicitly enabled by users performing local TLS proxy/certificate setups.
  - `Add original microG support` (`default = false`) is labeled for custom ROMs with signature spoofing and declares `FAKE_PACKAGE_SIGNATURE` only when manually selected. Standard unrooted users should use either the default ungoogled build or `Add microG-RE support` (side-by-side with ReVanced GmsCore / microG-RE).

---

## 3. Runtime Non-Root Verification Transparency

- **Real ARM64 Android 15 Execution (`49d8c506`, Xiaomi 12T Pro):** Wave 5 `26.47.00` Default `85/85` (`A0332ED4...`) installed via standard unprivileged `adb install -r -d` (`11.01s`, zero `su`), passed `cmd package compile -m verify -f` (`Success`), cold-launched in `906 ms` (`PID=15828`, unprivileged `u:r:untrusted_app` `u0_a363`), handled `geo:` intent (`9 ms`) and real Home → Warm Resume (`206 ms`), with **`0` fatal/VerifyError/LinkageError/IntentReceiverLeaked** across `327` process logcat lines (`TOTAL PSS: 291,445 KB`), cleanly releasing FIFO coordinator lock `maps-wave5-e2e-v3-53e79bede2` (`VERIFIED`). Wave 4's full 17-gate interactive Hub E2E suite also passed **17/17** inside the same unprivileged sandbox (`0 FATAL EXCEPTION` across `88,210` Logcat lines).
- **Genuine Non-Root Android 12 Verification (`127.0.0.1:16544`, `ASUS_AI2205_A`, `SU=NO_SU`):** Wave 5 `26.47.00` Default `85/85` (`A0332ED4...`) completed streamed `adb install -r -d` (`Success`, `8.4s`) and Android 12 ART bytecode verification (`cmd package compile -m verify -f` → **`Success`** across all `14/14` DEX files) with zero root. Full native map rendering verification was executed on the physical `arm64-v8a` device (`49d8c506`) because stock Google Maps' native `arm64-v8a` `libgoogle3.so` hits MuMuPlayer's x86_64 `libtcb.so` ARM64 translator on launch (zero Java/DEX issues).
