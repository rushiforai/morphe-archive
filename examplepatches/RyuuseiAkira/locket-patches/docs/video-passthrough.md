# Lossless square video passthrough

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.1`
- **Runtime:** Dalvik (`VideoTransformer.cropVideo`) + `LocketVideoHelper`

## Mechanism

- Hooks `VideoTransformer.cropVideo(String, double, double, Promise)` right after `File.createTempFile` and target dimension conversion.
- Inspects the local source video via `MediaMetadataRetriever` (accounting for `90`/`270`-degree rotation metadata) and file size.
- When `displayedW == targetW`, `displayedH == targetH`, and `source.length() <= 5.8 MB`, stream-copies the source directly into `outputFile` (`64 KiB` buffer) and resolves React Native's `Promise` with `{ path, durationMs }`, skipping Media3 re-encoding completely.
- On any dimension/size mismatch or I/O error, cleans up partial output and falls back seamlessly to stock Media3 `Transformer`.
- Enabled by default (`default: true`), toggleable live in **Locket Patches** (`Live`).
