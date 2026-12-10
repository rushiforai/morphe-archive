# Unmirror front camera

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

Four-stage pipeline guarded behind `RNFBConfigModule["is_mirrored"]`:

1. **Tagging (`captureButtonOnPress`):** When active and `cameraPosition === "front"`, sets `capturedImage.isMirrored = true`.
2. **Zero-lag preview (`PostcaptureMediaPreview`):** When `capturedMedia.isMirrored` is truthy, wraps `<Image style={style} />` into `[style, { transform: [{ scaleX: -1 }] }]` so the post-capture preview flips immediately with zero disk I/O.
3. **Option forwarding (`generateCaptureThumbnail`):** Clones the thumbnail options object and forwards `isMirrored: true` into `generateThumbnail`.
4. **Single-pass native flip (`generateThumbnail`):** Chains `ImageManipulator.flip("horizontal")` right after `.crop(cropRect)` inside the existing native crop/resize pass with no extra re-compression.

- Enabled by default in Morphe (`default: true`); **defaults OFF in Akira Patches Settings** (`Restart` required).
