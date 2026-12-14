# Engineering Checkpoint — Instagram `458.0.0.58.163` Wave 3 Apex Expansion (72 Modular Patches, 100% Clean-Room, Device Verified)

- **Date:** `2026-12-14`
- **Branch:** `dev`
- **Target Baseline:** `com.instagram.android` **`458.0.0.58.163`** (`apks/instagram-458.0.0.58.163/base.apk`, `minSdk=28`)
- **Signed Patched All-72 Clone APK SHA-256:** `6C9549D3E21C6D906CCBFE4E76E7BBC5AA414D4568CEAFD5F43AFAF6B5EB6736`
- **Signing Cert:** `CN=KazeXor Local Test Signing, OU=QA, O=KazeXor Patches, C=VN` (`SHA-256: 8bb99386fa22c88b796f90b9e0d035c2af015ea62df4e1e596ba208fb01e17d0`, `zipalign -p 4`, `apksigner verify` PASS)

## Summary of Clean-Room Changes (`42 -> 72` Instagram Patches, `630 -> 660` Portfolio Total)

1. **Zero `X0R` Prefix & Clean English Morphe Naming:**
   - Renamed `"Instagram X0R Aurora Settings Hub"` -> **`"Instagram Aurora Control Hub"`** in `InstagramSettingsHubPatch.kt`.
   - Added regression guard in `InstagramPatchLogicTest.kt` asserting all 72 Instagram patch names have zero `X0R` prefix/token, zero duplicates, and 1:1 sync between Kotlin `InstagramFeatureId.ALL` and Java `InstagramPatchFeature`.
2. **30 New Clean-Room Modular Patches (`modified_by=0`, `default = true`, in-app `false`, strictly `isApplied`-gated):**
   - `InstagramWave3PrivacyAndDmPatches.kt` (10 patches) + `InstagramPrivacyAndDmEngine.java`: Anonymous Live & Instants Shield, Stealth Active Status & Online Ledger, Watch & Feed History Blocker, Manual & Post-Reply Read Receipts, Ghost Mode Accidental Action Lock, Screenshot & Flag-Secure Unlocker, Inbox-Only Lock & Hidden Threads Vault, DM Voice Note Speed & Media Saver, DM Quick-Reply Macros & Message Bookmarks, DM Anti-Phishing & Call Blocker Shield (plus in-chat ephemeral view-once consumption blocking).
   - `InstagramWave3MediaAndPlaybackPatches.kt` (10 patches) + `InstagramMediaAndPlaybackEngine.java`: Force SDR & Anti-HDR Brightness Guard, Pinch-to-Zoom & Full-Res Photo Viewer, Smart Media Naming & Batch Carousel Saver, Reels Double-Tap Seek & Feed 2x Hold, Reels Scroll Lock & Session Quota Guard (with 5s Conscious Gate), Background Audio & Clean Live PiP, Start Media With Sound & Auto-Scroll, Reels Audio Track & Caption Extractor, Story Loop / Mentions & Viewer Ledger, Upload EXIF Stripper (pure JPEG APP1 scrubber) & HDR Preservation.
   - `InstagramWave3FeedAndUiApexPatches.kt` (10 patches) + `InstagramFeedAndUiApexEngine.java`: Following-First & Custom Startup Tab, Smart Keyword & Bot Comment Filter, Exact Timestamps & Hidden Likes Revealer, Passive Friendship & Unfollower Snapshot (0 API calls), Gesture Guards & Double-Tap Like Blocker, External Browser & Custom Share Domain (`vxinstagram`), Navigation Bar & Notes Tray Customizer, Liquid Glass & Material 3 Surface Theme (`#121212` anti-smear), Close-Friends Post Guard & Smart Quiet Alerts, Auto Eco Mode / Cache Cleaner & Pro Media HUD.
3. **Morphe Admin Acknowledgements:**
   - Updated `README.md` (VI & EN tables + Morphe Admin Compliance banner) and `docs/UPSTREAM.md` with respectful acknowledgements for **Morphe Admins & Maintainers** and inspiring Instagram open-source authors.

## Verification Evidence

| Check | Status | Evidence |
| :--- | :--- | :--- |
| `:extensions:instagram:test` | **PASS** | All JUnit tests pass including new `InstagramWave3ApexTest` (7 test suites covering Tigon filters, manual/post-reply seen, Ghost lock, DM macros/bookmarks/anti-phishing, smart naming, Reels quota, JPEG EXIF stripper, keyword/bot filter, passive unfollower diff, custom share domain) |
| `:patches:test` (`InstagramPatchLogicTest`, `PatchNameOriginalityTest`) | **PASS** | `72/72` Instagram Kotlin/Java 1:1 sync, `0` `X0R` prefixes, `660/660` total portfolio patches, `0` external collisions, `0` raw uncached reflection |
| `:patches:checkAndroidApi` (`AnimalSniffer` API 26) | **PASS** | `0` API 26 violations |
| `provenance_attribution_gate.py --strict` | **PASS** | `sources=1270`, `modified_by=0`, `patches=660`, `errors=0`, `warnings=0` |
| `bytecode_safety_gate.py` & `verify_return_hooks_audit.py` | **PASS** | `0` Instagram issues |
| `portfolio_quality_gate.py` | **PASS** | `prod_files=1278`, `so_16kb=1/1`, `blockers=0`, `warnings=0` |
| Morphe CLI `--validate` (ALL `72/72` + Clone) | **PASS** | `72/72` applied in `6.9s`, `0` failed, `0` SEVERE, `509` extension classes copied, `43` classes mutated |
| Physical Device Live Smoke (`49d8c506`, Xiaomi 12T Pro `22081212G`, Android 15 / SDK 35, `arm64-v8a`, rooted) | **PASS** | `adb install -r -d` `Success` -> `cmd package compile -m verify -f com.instagram.android.x0r` `Success` -> cold-start `PID=1970` -> `zaxor-instagram://settings` Aurora Hub launch `PID=1970` -> `FATAL_COUNT=0` (`0` FATAL / `0` VerifyError / `0` NoClassDefFoundError) |
| Interactive logged-in UI/network flows & non-root device validation | **MANUAL_TEST_REQUIRED** | Rooted test device verified cold-start, ART verify, and Hub launch; interactive logged-in account flows and stock non-root device validation remain manual. |
