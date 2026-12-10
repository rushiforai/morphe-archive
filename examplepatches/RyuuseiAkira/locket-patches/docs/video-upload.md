# Upload videos from camera roll

Allows selecting and uploading videos from Android's system photo picker / gallery alongside photos using Locket's camera-roll button.

## How it works

Locket normally restricts `expo-image-picker` (`launchImageLibraryAsync`) to `MediaTypeOptions.Images` inside `useCameraRoll` and forwards every selected asset as `MediaTypes.cameraRollImage` (`HomeImageCrop`).

This patch applies three coordinated changes inside the Hermes bytecode bundle (`assets/index.android.bundle`):

1. **Allow videos in picker**: Rewrites `MediaTypeOptions.Images` to `MediaTypeOptions.All` in `useCameraRoll`'s module initializer.
2. **Preserve picked media type & configurable pre-transcode limit**: Tags the picker callback payload with `fileType: asset.type` in-place inside `openCameraRoll`, and replaces the hardcoded `100 MiB` pre-transcode file-size check with the configured `maxVideoSizeMiB` limit (`16–2047 MiB`, default `512 MiB`, also customizable in **Akira Patches** Settings under **Restart**).
3. **Route videos through native Media3 transcoding**: Relocates `Home`'s `useCameraRoll` `onSuccess` callback to route `fileType === 'video'` (with the `file://` URI scheme stripped cleanly to satisfy `VideoThumbnails.getThumbnailAsync`) into `Home`'s existing `onRecordingFinished` handler, running Locket's native Media3 `VideoTransformer.cropVideo` (720x720 center-cropped MP4), `HomeCapturedVideo` preview, overlays/captions, thumbnail generation, and Firebase Storage moment upload.

In addition, this patch installs the shared idempotent Dalvik Media3 hooks (`VideoTransformer.cropVideo`, `VideoTransformer` completion listener, and Media3 `DefaultEncoderFactory` via `installVideoTransformerAndEncoderHooks()`) so gallery uploads preserve audio, stay strictly within Firebase Storage's `10 MiB` (`10_485_760 B`) upload limit, and recover automatically from hardware VBR overshoot even when **High-quality media** and **Lossless square video passthrough** are disabled:

- **Audio preservation:** Stock Locket's Media3 `VideoTransformer.cropVideo` never removes audio tracks. Uploaded gallery videos keep their full audio track intact (paired with **Video autoplay & data saver** to play video moments unmuted by default).
- **`9.2 MB` audio-, speed-, and HEVC-aware adaptive video budget:** Probes duration (`MediaMetadataRetriever`) plus audio/video track bitrates and frame rate (`MediaExtractor`). When **Video export speed & mute** is active, effective output duration is scaled by `1 / exportSpeed` (so `0.5x` slow-mo halves the video bitrate budget instead of doubling file size, while `2.0x` time-lapse reclaims headroom) and **Mute export** zeros out `effectiveAudioBps` to reclaim the full audio budget. After subtracting `80 KB` MP4 container overhead and `1.05×` effective audio size from the `9.2 MB` (`9_200_000 B`) target budget (`300 kbps–8 Mbps` video clamp), Media3's uncapped H.264 output rate is conservatively estimated as `max(extractorVideoBps, targetW * targetH * clampFps(fps) * 0.14)` so compact HEVC/H.265 clips cannot explode in size when re-encoded to H.264. Only short/small clips whose conservative uncapped rate already fits within the budget (and whose source is `<= 10.0 MB`) stay uncapped.
- **Macroblock-16 adaptive resolution scaling:** Before `Presentation.createForWidthAndHeight(w, h, layout)`, `VideoTransformer.cropVideo` resolves adaptive target dimensions via `LocketVideoHelper.resolveTranscodeWidth(I)I` and `resolveTranscodeHeight(I)I`. Because hardware H.264 encoders enforce resolution-dependent minimum bitrates, long or tight-budget clips step down cleanly across multiple-of-16 tiers (never upscaling above the requested size; non-square inputs scale proportionally and round down to multiples of `16`, `>= 256 px`): `> 1,600 kbps` keeps requested size (`<= 1080 px`), `850–1,600 kbps` caps at `720 px`, `520–850 kbps` caps at `576 px`, `360–520 kbps` caps at `480 px`, and `<= 360 kbps` caps at `368 px` (with a `256 px` retry-only floor).
- **Automatic 1-shot VBR overshoot rescue & oversize toast:** Hooks `VideoTransformer`'s completion listener (`onCompleted`) to call `LocketVideoHelper.onTranscodeCompletedOrRetry(File, Object, Object)Z` and `onError` to clean up session state via `LocketVideoHelper.onTranscodeFailed(File)V`. If Pass 1 still exceeds the `10.38 MB` (`10_380_000 B`) upload ceiling due to hardware VBR overshoot, the helper measures the actual overshoot ratio, computes a tighter Pass-2 bitrate targeting `8.6 MB` (`8_600_000 B`, down to `200 kbps`) while dropping at least one macroblock-16 resolution tier, deletes the oversized Pass-1 temp file, and re-invokes `VideoTransformer.cropVideo` once without resolving the React Native `Promise` early (failing open so JS never hangs if scheduling fails). If an extreme clip still exceeds `10.38 MB` after the retry pass, the helper logs the exact size in **Akira Patches → Export logs** and shows a clear Toast warning (`Video is X.X MB (Locket max ~10 MB) — trim shorter or enable Mute export`) before resolving cleanly.

## Options

| Option | Key | Default | Description |
|---|---|---|---|
| **Max video file size (MiB)** | `maxVideoSizeMiB` | `512` | Pre-transcode file-size limit for gallery videos (`16–2047 MiB`; also adjustable in **Akira Patches → CAMERA & MEDIA**, applies on `Restart`) |
| **Default video export speed** | `defaultVideoSpeed` | `"1.0"` | Playback speed baked into recorded and uploaded videos via Media3 (`0.5×`–`2.0×`) |
| **Strip audio on video export** | `muteExportAudio` | `false` | Removes the audio track cleanly during Media3 export when sending silent videos |

*(Covers part of **Video upload & export toolkit** alongside lossless square passthrough.)*

Picked images continue through the original `HomeImageCrop` path unchanged.

- Depends on **Settings menu**, **Unlock Gold**, and signature spoofing so the `camera_roll` feature gate and runtime option defaults are available.
- Enabled by default (`default = true`).
