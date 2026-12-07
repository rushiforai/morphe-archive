# Upload videos from camera roll

Allows selecting and uploading videos from Android's system photo picker / gallery alongside photos using Locket's camera-roll button.

## How it works

Locket normally restricts `expo-image-picker` (`launchImageLibraryAsync`) to `MediaTypeOptions.Images` inside `useCameraRoll` and forwards every selected asset as `MediaTypes.cameraRollImage` (`HomeImageCrop`).

This patch applies three coordinated changes inside the Hermes bytecode bundle (`assets/index.android.bundle`):

1. **Allow videos in picker**: Rewrites `MediaTypeOptions.Images` to `MediaTypeOptions.All` in `useCameraRoll`'s module initializer.
2. **Preserve picked media type & configurable pre-transcode limit**: Tags the picker callback payload with `fileType: asset.type` in-place inside `openCameraRoll`, and replaces the hardcoded `100 MiB` pre-transcode file-size check with the configured `maxVideoSizeMiB` limit (`16–2047 MiB`, default `512 MiB`, also customizable in **Locket Patches** Settings under **Restart**).
3. **Route videos through native Media3 transcoding**: Relocates `Home`'s `useCameraRoll` `onSuccess` callback to route `fileType === 'video'` (with the `file://` URI scheme stripped cleanly to satisfy `VideoThumbnails.getThumbnailAsync`) into `Home`'s existing `onRecordingFinished` handler, running Locket's native Media3 `VideoTransformer.cropVideo` (720x720 center-cropped MP4), `HomeCapturedVideo` preview, overlays/captions, thumbnail generation, and Firebase Storage moment upload.

In addition, this patch installs the shared idempotent Dalvik Media3 hooks (`VideoTransformer.cropVideo`, `VideoTransformer` completion listener, and Media3 `DefaultEncoderFactory` via `installVideoTransformerAndEncoderHooks()`) so gallery uploads preserve audio, receive audio-aware adaptive bitrate capping, and emit post-transcode size telemetry even when **High-quality media** and **Lossless square video passthrough** are disabled:

- **Audio preservation:** Stock Locket's Media3 `VideoTransformer.cropVideo` never removes audio tracks. Uploaded gallery videos keep their full audio track intact (paired with **Video autoplay & data saver** to play video moments unmuted by default).
- **`9.2 MB` audio-aware adaptive video budget:** Probes duration (`MediaMetadataRetriever`) plus audio/video track bitrates and frame rate (`MediaExtractor`), subtracting `80 KB` MP4 container overhead and `1.05×` the probed AAC audio size from the `9.2 MB` (`9_200_000 B`) total upload budget (`300 kbps–8 Mbps` video clamp). Small or short clips whose expected uncapped Media3 rate already fits within the budget (and whose source is `<= 10.0 MB`) stay uncapped to prevent bitrate bloat, while longer, high-bitrate, or `60 fps` clips are capped to stay strictly under Firebase Storage's `10 MiB` (`10_485_760 B`) upload limit.
- **Post-transcode size telemetry:** Hooks `VideoTransformer`'s completion listener (`onCompleted`) to call `LocketVideoHelper.onTranscodeCompleted(File)`, logging actual finished `.mp4` output sizes in **Locket Patches → Export logs** and warning if an output exceeds `10.0 MB`.

## Options

| Option | Key | Default | Description |
|---|---|---|---|
| **Max video file size (MiB)** | `maxVideoSizeMiB` | `512` | Pre-transcode file-size limit for gallery videos (`16–2047 MiB`; also adjustable in **Locket Patches → CAMERA & MEDIA**, applies on `Restart`) |

Picked images continue through the original `HomeImageCrop` path unchanged.

- Depends on **Settings menu**, **Unlock Gold**, and signature spoofing so the `camera_roll` feature gate and runtime option defaults are available.
- Enabled by default (`default = true`).
