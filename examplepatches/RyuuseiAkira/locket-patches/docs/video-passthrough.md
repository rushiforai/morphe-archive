# Lossless square video passthrough

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`VideoTransformer.cropVideo`, completion listener, Media3 `DefaultEncoderFactory`) + `LocketVideoHelper`

## Mechanism

- Hooks `VideoTransformer.cropVideo(String, double, double, Promise)` right after `File.createTempFile` and target dimension conversion.
- Inspects the local source video via `MediaMetadataRetriever` (accounting for `90`/`270`-degree rotation metadata) and file size.
- When `displayedW == targetW`, `displayedH == targetH`, and `source.length() <= 10.0 MB` (`10_000_000 B`, safely below Locket's `10 MiB` Firebase Storage upload limit) — whether the video is silent or contains an audio track — stream-copies the source directly into `outputFile` (`64 KiB` buffer) and resolves React Native's `Promise` with `{ path, durationMs }`, skipping Media3 re-encoding completely and preserving original video & audio quality.
- On any dimension/size mismatch, passthrough toggle OFF, or I/O error, cleans up partial output and falls back seamlessly to Media3 `Transformer` (where the shared hooks preserve audio, apply audio-aware adaptive bitrate capping against a `9.2 MB` total budget when **High-quality media** is active or **Upload videos from camera roll** is applied, and log the final `.mp4` output size via `LocketVideoHelper.onTranscodeCompleted(File)`).
- Enabled by default (`default: true`), toggleable live in **Akira Patches** (`Live`).
