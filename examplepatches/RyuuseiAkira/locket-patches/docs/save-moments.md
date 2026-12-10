# Save & share any moment

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

Guarded behind `RNFBConfigModule["android_history_share_config"]`:

1. **Restricted/celebrity sharing (`useCurrentHistoryMoment`):** Forces `canShare = true` before `PutNewOwnById ..., "canShare"`, unlocking Save & Share on friends' or celebrity moments even when sharing is restricted.
2. **Clean `.mp4` video Moment exports (`useShareMoment`):** When `moment.video_url` is present, downloads `moment.video_url` as a clean `.mp4` file instead of saving/sharing a watermarked thumbnail photo, skipping the `markImage` photo-watermarking block directly to `Share.open({ url })` (remapping all exception-handler tables and generator resume offsets).
3. **Watermark-free Monthly Rewind exports (Rewind config mapper):** Forces `tikTokWatermark = false` before `PutNewOwnById ..., "tikTokWatermark"` so Monthly Rewind video exports have no TikTok watermark.

- Enabled by default (`default: true`), toggleable in **Akira Patches** (`Restart` required).
