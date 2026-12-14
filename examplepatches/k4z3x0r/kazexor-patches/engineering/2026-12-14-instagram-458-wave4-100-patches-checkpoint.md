# Engineering Checkpoint — Instagram `458.0.0.58.163` Wave 4 Complete Parity Apex (100 Modular Patches, 100% Clean-Room)

- **Date:** `2026-12-14`
- **Branch:** `dev`
- **Target Baseline:** `com.instagram.android` **`458.0.0.58.163`** (`versionCode=386421837`, `minSdk=28`, `targetSdk=37`, `apks/instagram-458.0.0.58.163/base.apk`)
- **Signed Patched All-100 Live Clone APK SHA-256:** `204B280B2677E26510E04E64A508065DECA696379E1606A1C91D793354277102`
- **Live Runtime Engine Upgrade (`InstagramLiveGestureEngine.java`):** Real `Window.Callback` Pinch-to-Zoom (`ScaleGestureDetector`), Double-Tap Like & Swipe-to-Camera blocker, Reels Vertical Scroll Lock / Session Quota, Real External Browser redirect (`BrowserLiteInMainProcessIGActivity` / `InstantExperiencesBrowserActivity`), Real Shake-to-Open Aurora Hub (`SensorManager`), Pro Media HUD overlay, Built-in 458.0.0.58.163 Launcher Icon Alias Switcher (`kpop`/`floral`/`flame`/`slime`/`neon`/`metal`/`haruko`/`felipe`), and zero-hardcoded-hex resource-entry-name View-Tree Declutter (`feed_tab`, `clips_tab`, `direct_ai_agents_entry_point`, `highlights_reel_tray`, `profile_header_followers/following`, `reel_viewer_message_composer`, `row_feed_button_*`, `action_bar_title`).
- **Signing Cert:** `CN=KazeXor Local Test Signing, OU=QA, O=KazeXor Patches, C=VN` (`SHA-256: 8bb99386fa22c88b796f90b9e0d035c2af015ea62df4e1e596ba208fb01e17d0`, `zipalign -p 4`, `apksigner verify` PASS)

## Summary of Wave 4 Additions (`72 -> 100` Instagram Patches, `660 -> 688` Portfolio Total)

All 28 new Wave 4 patches are 100% clean-room original KazeXor implementations (`modified_by=0`, `0` hardcoded R8, `0` `X0R` Morphe prefixes, `0` external patch name collisions, `0` raw uncached reflection, `0` Android API 26 AnimalSniffer violations):

1. **System, Manifest, GPS, Font/Emoji & Slimmer (`7` patches — `InstagramWave4SystemAndApkPatches.kt` + `InstagramSystemAndChatEngine.java`):**
   - `Instagram Strip Unused Manifest Permissions` (`default = false`; verified via `aapt2 dump permissions` -> `REMAINING_AD_PERMS=0` on `AD_ID` / `ACCESS_ADSERVICES_*`)
   - `Instagram Custom Version Code Override` (`default = false`; manifest `android:versionCode` override)
   - `Instagram Notification Channel Customizer`
   - `Instagram Virtual GPS Location Spoofer` (studio presets & custom lat/lng)
   - `Instagram Custom Typeface & Apple Emoji Pack`
   - `Instagram MicroG & Signature Trust Bridge`
   - `Instagram AR Effects & Asset Slimmer`
2. **Chat-Only, Preview, Call Recorder, GIFs & DM UI (`6` patches — `InstagramWave4ChatAndCallPatches.kt` + `InstagramSystemAndChatEngine.java`):**
   - `Instagram Chat-Only Minimalist Mode`
   - `Instagram Long-Press Chat Previewer`
   - `Instagram Local Voice Call Recorder`
   - `Instagram Keyboard GIFs & Primary-General Inbox`
   - `Instagram DM Scroll Anchor & Media Swipe Gallery`
   - `Instagram Chat Bubbles & Composer Customizer`
3. **Profile, Carousel, Comments, Search & Instants (`6` patches — `InstagramWave4FeedAndProfilePatches.kt` + `InstagramProfileAndMediaApexEngine.java`):**
   - `Instagram Profile Reels Sorter & Date Jumper`
   - `Instagram Carousel Navigation Arrows & Quick Save`
   - `Instagram Comment Search, Auto-Expand & Quiet Keyboard`
   - `Instagram Search Map, Full Recents & Activity Select-All`
   - `Instagram Profile Three-Dot & Swipe Navigation Suite`
   - `Instagram Instants Gallery Saver & Uploader`
4. **Codec, Reels Resume, Story Layout & Ambient Glow (`5` patches — `InstagramWave4PlaybackAndStoryPatches.kt` + `InstagramProfileAndMediaApexEngine.java`):**
   - `Instagram VP9 Codec & Playback Quality Lock`
   - `Instagram Reels Mini-Player, Resume & Smart Sleep`
   - `Instagram Story Progress Bar, Ring Size & Layout Studio`
   - `Instagram Story Priority Queue & Zoom-Safe Playback`
   - `Instagram Reels Ambient Glow & Blur Borders`
5. **Tablet Layout, Custom Branding & Granular Surface/Button Hiders (`4` patches — `InstagramWave4DeclutterAndLayoutPatches.kt` + `InstagramDeclutterAndLayoutEngine.java`):**
   - `Instagram Tablet Phone-Layout & Persistent Bars`
   - `Instagram Custom Branding, Like FX & iOS Share Style`
   - `Instagram Granular Feed, Story & Profile Surface Hider`
   - `Instagram Granular Action Button & Settings Row Hider`

## Verification Evidence

| Check | Status | Evidence |
| :--- | :---: | :--- |
| `:extensions:instagram:test` | **PASS** | All JUnit tests pass including `InstagramWave3ApexTest` + `InstagramWave4ApexTest` |
| `:patches:test` (`InstagramPatchLogicTest`, `PatchNameOriginalityTest`) | **PASS** | `100/100` Instagram Kotlin/Java 1:1 sync, `0` `X0R` prefixes, `688/688` total portfolio patches, `0` external collisions, `0` raw uncached reflection |
| `:patches:checkAndroidApi` (`AnimalSniffer` API 26) | **PASS** | `0` API 26 violations |
| `provenance_attribution_gate.py --strict` | **PASS** | `sources=1278`, `modified_by=0`, `patches=688`, `errors=0`, `warnings=0` |
| `bytecode_safety_gate.py`, `portfolio_quality_gate.py`, `verify_return_hooks_audit.py` | **PASS** | `0` Instagram issues; `prod_files=1286`, `so_16kb=1/1`, `blockers=0`, `warnings=0` |
| Morphe CLI `--validate` (ALL `100/100` + Clone) | **PASS** | `100/100` applied in `7.5s`, `0` failed, `0` SEVERE, `525` extension classes copied, `43` classes mutated |
| `aapt2 dump permissions` & `apksigner verify` | **PASS** | `REMAINING_AD_PERMS=0`, `apksigner verify` RC=0, `SHA-256: 7814A919CC722379BB9B8CDF0C853A1F9508D96AD9DFC82FE6EDC52B17F1F689` |
| `dexdump -c` (all DEX inside signed 100-patch APK) | **PASS** | **`33/33` DEX files `0` errors** |
| Physical Device Live Install & Smoke (`49d8c506`, Xiaomi 12T Pro `22081212G`, Android 15 / SDK 35, `arm64-v8a`, rooted) | **PASS** | `pm install -r -d` `Success` -> `cmd package compile -m verify -f com.instagram.android.x0r` `Success` -> Cold-start `PID=8090` -> `zaxor-instagram://settings` Aurora Hub launch `PID=8090` -> **`FATAL_COUNT=0`** (`0` FATAL / `0` VerifyError / `0` NoClassDefFoundError). Interactive logged-in UI/network flows & stock non-root validation remain `MANUAL_TEST_REQUIRED`. |
