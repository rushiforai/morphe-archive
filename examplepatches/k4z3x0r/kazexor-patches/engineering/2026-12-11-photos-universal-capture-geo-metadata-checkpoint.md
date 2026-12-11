# Engineering Checkpoint — Photos X0R Universal Capture Location Engine & Real-Time Auto-Geo Upload Interceptor (`2026-12-11`)

- **Branch:** `dev`
- **Target APK:** `com.google.android.apps.photos` `8.3.0.1035852144` (`versionCode 52801725`, `minSdk 26`)
- **Signed Test Clone:** `com.google.android.apps.photos.x0r` (`Photos X0R`, `Prism` icon, `deviceProfile=hybrid_4k_ai`, `71.67 MB`, SHA-256 `0DB0A69D66F27248FE640AC30B54A02944C131C7D045347A15FEC2AE09CBA1AA`)
- **Device:** Xiaomi 12T Pro (`49d8c506`, `22081212G`, Android 15 / SDK 35, `arm64-v8a`), non-root, side-by-side beside untouched stock `com.google.android.apps.photos`.

## 1. Architecture Delivered (100% Clean-Room Pure Java / Kotlin, Zero New Permissions)

1. **`PhotosUniversalMetadataEngine.java`** (zero external deps, 100% lossless binary container writers/parsers):
   - **JPEG (`.jpg`/`.jpeg`):** Non-destructive TIFF `IFD0` relocation to TIFF EOF preserving 100% of original camera EXIF, MakerNotes, Xiaomi `0x9a00`/`0x9999`, Orientation, optics, and Android 14/15 Ultra HDR `hdrgm:` / `GainMap` / `GContainer` / `MotionPhoto` XMP while injecting Big/Little-Endian `GPSInfoIFD` (`0x8825`, Version `2.3.0.0`, DMS Lat/Lon, Alt, UTC Timestamp, DateStamp) + standard `APP1 XMP` (`WGS-84`).
   - **MP4 / MOV / M4V / 3GP:** Lossless ISO BMFF box rewriter + 128 KB-buffered streaming file API (`injectMp4MetadataFileLossless`) for multi-GB 4K/60fps HDR videos; injects `moov/udta/©xyz` (ISO 6709), `©mak`, `©mod`, `©day`, QuickTime `moov/meta/hdlr(mdta)+keys+ilst` (`com.apple.quicktime.location.ISO6709`, `make`, `model`, `creationdate`, `location.name`), and `mvhd` creation/mod time, automatically shifting `stco` (32-bit) and `co64` (64-bit) chunk offsets when `moov` precedes `mdat`.
   - **PNG (`.png`):** Official `eXIf` chunk (raw TIFF + IEEE CRC-32) + `iTXt` XMP chunk (`XML:com.adobe.xmp` + CRC-32).
   - **Static & Animated WebP (`.webp`):** RIFF container rewriter upgrading simple `VP8 `/`VP8L` to `VP8X` (exact parsed canvas dimensions + `EXIF`/`XMP` flags) and preserving `ANIM`/`ANMF` chunks for animated WebP while appending padded `EXIF` + `XMP ` chunks.
   - **GIF89a (`.gif`):** Official Adobe XMP Part 3 Application Extension (`0x21 0xFF 0x0B "XMP DataXMP"` + RDF/XML + exact 258-byte Magic Trailer) + compact comment without re-encoding LZW frames.
2. **Real-Time Auto-Geo Upload Interceptor (`PhotosPatchKernel.bindUploadGeoUriInterceptor` + `PhotosHooks.prepareGeoStampedUploadUri` + `PhotosGeoCaptureGuardian.prepareGeoStampedUploadUri`):**
   - Structurally locates Google Photos's cloud Uploader constructor (`"Stream is null"`, `"Unable to calculate media fingerprint, uri=%s"`, `"The requested fingerprint doesn't match the contents of the file"` — `0` hardcoded obfuscation) and hooks `uploadUri` immediately before storing it on the Uploader instance.
   - Original-file dedup fingerprint (`this.b`) and original filename (`this.i`) remain tied to `originalUri` (`this.a()`), while Google Photos computes upload payload SHA-1 (`this.o`), `X-Upload-Content-Length` (`this.m`), and `CRC32C` (`this.r`) from our stamped cached file (`this.n`) — zero checksum mismatch, zero duplicate uploads, zero Android 15 Scoped Storage write prompts.
   - **Strict Anti-Wrong-Address Guard:** Never alters media that already contain genuine GPS; for missing-GPS media, uses fresh live Android `LocationManager` (`"fused"`, `NETWORK_PROVIDER`, `GPS_PROVIDER` sorted by `elapsedRealtimeNanos` + accuracy) only for recently captured media (`<= 2h`), temporal camera-EXIF neighbors (`±30 min`) for older sibling files, or an explicit user Place Pin; never stamps current city onto old unrelated files.
3. **`PhotosGeoCaptureGuardian.java` + Studio & Exporter Integrations:**
   - **Capture Location Studio** in `PhotosSettingsDialog` (`Vị Trí Chụp & GPS`) & `PhotosTakeoutAndGpsEngine` (live Fused GPS + `Geocoder` address lock, real unspoofed `Build.MANUFACTURER`/`Build.MODEL`, API 30+ `MediaStore.createWriteRequest` in-place batch stamping, multi-format Copy-From-Any-Media, multi-format binary Cloud-Ready inspector, and multi-format Takeout JSON restorer).
   - **Pure-Java 24-bit Animated WebP Muxer** (`PhotosGifAndZipEngine.encodeAnimatedWebpFromSingleFrames`) wrapping Android native `VP8 ` frames in `VP8X`+`ANIM`+`ANMF`+`EXIF`+`XMP ` so video-to-animation exports preserve full Google Photos Cloud map pin & address.
   - **Auto-Preserve Capture Location** on Video Trim/Mute (`PhotosMediaConverterEngine`), 4K Frame Grabber, Storyboard Contact Sheet, and Live EXIF HUD Quick Actions (`PhotosExifHudController`).
   - **Privacy Hygiene:** `KEY_GEO_LAST_LIVE_JSON` strictly excluded from `PhotosSettings.exportJson()` (`NON_EXPORTABLE_KEYS`).

## 2. Verification Summary (All Executed & Observed Live)

| Check | Status | Evidence |
| :--- | :---: | :--- |
| Gradle `:extensions:photos:test` + `:patches:test` + `:patches:checkAndroidApi` + `:patches:buildAndroid` | **PASS** | `71/71` Photos extension tests PASS (`PhotosUniversalMetadataEngineTest` covers all 5 formats + Animated WebP muxer + Guardian JSON/dates), `0` AnimalSniffer API 26 violations, exact `19` patches / `43` features sync. |
| Strict CI Gates (`provenance`, `feature_gap`, `aurora_performance`) | **PASS** | `3/3` PASS (`sources=845, modified_by=0, errors=0, warnings=0`; `blockers=0`). |
| Morphe `--validate`, `zipalign -p 4`, `apksigner` v3, `dexdump -c`, Hybrid Isolation Audit | **PASS** | `18/18` patches applied (`13.7s`), `apksigner` v3 PASS, `dexdump -c` `11/11` PASS, `HYBRID_AUDIT_BACKUP_LEAK=0`. |
| Live Google Photos Cloud Multi-Format Address Test (`49d8c506` Xiaomi 12T Pro) | **PASS** | **JPEG:** ✅ Address + Maps + `Xiaomi 22081212G` + `0 MB`; **MP4:** ✅ Address + Maps + `Xiaomi 22081212G` + playable + `0 MB`; **PNG:** ✅ Address + Maps + `Xiaomi 22081212G` + `0 MB`; **Static WebP:** ✅ Address + Maps + `Xiaomi 22081212G` + `0 MB`; **Animated WebP (10f):** ✅ Address + Maps + `Xiaomi 22081212G` + `0 MB`; **GIF89a:** ⚠️ Google Photos Cloud server ignores GPS in `.gif` even with head-placed Adobe XMP (`Thêm vị trí`, still `0 MB`) — documented honestly & solved via 24-bit Animated WebP exporter. |
| Live Zero-Tap Real-Time Auto-Geo Upload Interceptor (`49d8c506`) | **PASS** | Tested on genuinely zero-GPS real Xiaomi `3000×4000` JPEG (`GPS={}`), hardware MP4, and raw 8-frame Animated WebP → logcat confirmed `Auto-Geo Upload Interceptor stamped JPEG/MP4/WEBP (src=live_gps)` → Google Photos Cloud automatically recognized real location (`Hồ Chí Minh` + `Mở trong Maps` + `Xiaomi 22081212G` + `Chất lượng gốc • 0 MB`), `FATAL_COUNT=0`. |
| Live Capture Location Studio UI QA (`49d8c506`) | **PASS** | Locked live Fused GPS `10.863942, 106.810088` (`23.9 m`), exact street address `Đường số 138, Thành phố Hồ Chí Minh, Hồ Chí Minh, Việt Nam`, real device `Xiaomi 22081212G`, `FATAL_COUNT=0`. Temporary test files cleaned from `/sdcard/DCIM/Camera/`. |
