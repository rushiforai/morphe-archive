# High-quality media

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + Dalvik Media3 hook (`classes*.dex`) + `LocketPatchesRuntime` / `LocketVideoHelper`

## Mechanism

- **Upload quality & resolution (`androidUploadThumbnailImageQuality`, `androidUploadThumbnailImageSize`):** Guards Locket's Moment photo upload helpers behind `RNFBConfigModule["android_use_thumbnails_in_timeline"]`, replacing stock `0.83` quality / `1020 px` size with configurable patch options (`imageUploadSizePx = 1440`, range `1020–2160 px`; `imageUploadQualityPercent = 92`, range `80–100%`).
- **Lossless snapshot intermediate (`takeSnapshot`):** Raises the intermediate `saveToTemporaryFileAsync("jpg", 85)` quality to `100` in place to prevent double lossy re-compression before cropping.
- **Full-res History timeline (`androidUseThumbnailsInTimeline`):** Returns `false` when active so History loads full-resolution Moment images instead of downscaled thumbnails.
- **Camera video recording (`getAndroidCameraVideoRecordingConfig`):** Returns `{ default: { maximumDuration, size, fileType: "mp4" }, gold: { ... } }` using `videoResolutionPx` (default `1080`, `720–2160 px`) and `maxRecordingSeconds` (default `15`, `3–60 s`).
- **Adaptive Media3 video bitrate (`VideoTransformer.cropVideo` + completion listener + Media3 `DefaultEncoderFactory`):** Preserves audio tracks during transcoding and probes video dimensions, duration (`MediaMetadataRetriever`), and audio/video track bitrates and frame rate (`MediaExtractor`), targeting a `9.2 MB` (`9_200_000 B`) audio-aware total upload budget that subtracts `80 KB` MP4 container overhead and `1.05×` the probed AAC audio size (video bitrate clamped to `300 kbps–8 Mbps`). To avoid bloating short or low-bitrate clips, Media3's uncapped encoding rate (`source video KEY_BIT_RATE` or `targetW * targetH * fps * 0.14`) is estimated and the adaptive cap is only staged when the uncapped rate exceeds the budget or the source exceeds `10.0 MB` (`10_000_000 B`), keeping transcoded outputs (including preserved audio and hardware VBR overshoot) safely below Locket's `10 MiB` (`10_485_760 B`) Firebase Storage upload limit. A hook on `VideoTransformer`'s completion listener (`onCompleted`) logs the actual transcoded `.mp4` byte count via `LocketVideoHelper.onTranscodeCompleted(File)` and emits a warning if an output exceeds `10.0 MB`.

## Notes

- Stock Android Locket uploads `.webp` thumbnails (`android_upload_use_webp_thumbnail = true`). Setting `imageUploadQualityPercent = 100` at `2160 px` produces multi-MB WebP files that can exceed Locket's Firebase Storage thumbnail size limit; `90–92%` keeps `2160 px` uploads working reliably.
- Enabled by default (`default: true`), toggleable in **Locket Patches** (`Restart` required).
