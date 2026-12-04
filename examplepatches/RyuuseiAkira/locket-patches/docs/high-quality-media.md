# High-quality media

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

- **Upload quality & resolution (`androidUploadThumbnailImageQuality`, `androidUploadThumbnailImageSize`):** Guards Locket's Moment photo upload helpers behind `RNFBConfigModule["android_use_thumbnails_in_timeline"]`, replacing stock `0.83` quality / `1020 px` size with configurable patch options (`imageUploadSizePx = 1440`, range `1020–2160 px`; `imageUploadQualityPercent = 92`, range `80–100%`).
- **Lossless snapshot intermediate (`takeSnapshot`):** Raises the intermediate `saveToTemporaryFileAsync("jpg", 85)` quality to `100` in place to prevent double lossy re-compression before cropping.
- **Full-res History timeline (`androidUseThumbnailsInTimeline`):** Returns `false` when active so History loads full-resolution Moment images instead of downscaled thumbnails.
- **Camera video recording (`getAndroidCameraVideoRecordingConfig`):** Returns `{ default: { maximumDuration, size, fileType: "mp4" }, gold: { ... } }` using `videoResolutionPx` (default `1080`, `720–2160 px`) and `maxRecordingSeconds` (default `15`, `3–60 s`).

## Notes

- Stock Android Locket uploads `.webp` thumbnails (`android_upload_use_webp_thumbnail = true`). Setting `imageUploadQualityPercent = 100` at `2160 px` produces multi-MB WebP files that can exceed Locket's Firebase Storage thumbnail size limit; `90–92%` keeps `2160 px` uploads working reliably.
- Enabled by default (`default: true`), toggleable in **Locket Patches** (`Restart` required).
