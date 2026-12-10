# High-quality media

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + Dalvik Media3 hook (`classes*.dex`) + `LocketPatchesRuntime` / `LocketVideoHelper`

## Mechanism

- **Upload quality & resolution (`androidUploadThumbnailImageQuality`, `androidUploadThumbnailImageSize`):** Guards Locket's Moment photo upload helpers behind `RNFBConfigModule["android_use_thumbnails_in_timeline"]`, replacing stock `0.83` quality / `1020 px` size with configurable patch options (`imageUploadSizePx = 1440`, range `1020–2160 px`; `imageUploadQualityPercent = 92`, range `80–100%`).
- **Lossless snapshot intermediate (`takeSnapshot`):** Raises the intermediate `saveToTemporaryFileAsync("jpg", 85)` quality to `100` in place to prevent double lossy re-compression before cropping.
- **Full-res History timeline (`androidUseThumbnailsInTimeline`):** Returns `false` when active so History loads full-resolution Moment images instead of downscaled thumbnails.
- **Camera video recording (`getAndroidCameraVideoRecordingConfig`):** Returns `{ default: { maximumDuration, size, fileType: "mp4" }, gold: { ... } }` using `videoResolutionPx` (default `1080`, `720–2160 px`) and `maxRecordingSeconds` (default `15`, `3–120 s` with `10 s`, `15 s`, `30 s`, `60 s`, `90 s`, and `120 s` presets).
- **Adaptive Media3 video bitrate, macroblock-16 resolution scaling & 1-shot overshoot rescue (`VideoTransformer.cropVideo` + completion listener + Media3 `DefaultEncoderFactory`):** Preserves audio tracks during transcoding and probes video dimensions, duration (`MediaMetadataRetriever`), and audio/video track bitrates and frame rate (`MediaExtractor`), targeting a `9.2 MB` (`9_200_000 B`) total upload budget that scales duration for **Video export speed** (`rawDurationMs / exportSpeed`), reclaims audio budget when **Mute export** is ON, and subtracts `80 KB` MP4 container overhead plus `1.05×` effective audio size (video bitrate clamped to `300 kbps–8 Mbps`). To prevent compact HEVC/H.265 sources from inflating when re-encoded to H.264 while avoiding bloat on short clips, Media3's uncapped encoding rate is conservatively estimated as `max(extractorVideoBps, targetW * targetH * clampFps(fps) * 0.14)`, staging the cap whenever that estimate exceeds the budget or the source exceeds `10.0 MB` (`10_000_000 B`). Before `Presentation(III)`, `resolveTranscodeWidth`/`resolveTranscodeHeight` apply macroblock-16 adaptive resolution tiers (`720 / 576 / 480 / 368 px`, never upscaling) so hardware encoders can honor low bitrates on `60–120 s` recordings. On completion, `VideoTransformer`'s listener invokes `LocketVideoHelper.onTranscodeCompletedOrRetry(File, Object, Object)Z` (and `onTranscodeFailed(File)V` on error): if Pass 1 still exceeds `10.38 MB` (`10_380_000 B`), a single automatic VBR overshoot rescue pass targets `8.6 MB` (`8_600_000 B`, down to `200 kbps`) while stepping down at least one macroblock-16 tier (floor `256 px`); if an extreme clip still exceeds `10.38 MB` after retry, a main-thread Toast warns the user and logs the exact size in **Akira Patches → Export logs**.

## Notes

- Stock Android Locket uploads `.webp` thumbnails (`android_upload_use_webp_thumbnail = true`). Setting `imageUploadQualityPercent = 100` at `2160 px` produces multi-MB WebP files that can exceed Locket's Firebase Storage thumbnail size limit; `90–92%` keeps `2160 px` uploads working reliably.
- Enabled by default (`default: true`), toggleable in **Akira Patches** (`Restart` required).
