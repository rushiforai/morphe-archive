# Save & share any moment

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

Guarded behind `RNFBConfigModule["android_history_share_config"]`:

1. **Restricted/celebrity sharing (`useCurrentHistoryMoment`):** Forces `canShare = true` before `PutNewOwnById ..., "canShare"`, exposing the Share option in History overflow and share sheets on celebrity/restricted accounts.
2. **Watermark-free Rewind exports (Rewind config mapper):** Forces `tikTokWatermark = false` before `PutNewOwnById ..., "tikTokWatermark"` so exported Rewind videos have no TikTok watermark.
3. **Raw `.mp4` video Memory sharing (`useShareMoment`):** When `moment.video_url` is present, downloads `moment.video_url` with `.mp4` extension instead of `thumbnail_url` (`.jpg`) and jumps past the `markImage` photo-watermarking block directly to `Share.open({ url })` (remapping all exception-handler tables and generator resume offsets).

- Enabled by default (`default: true`), toggleable in **Locket Patches** (`Restart` required).
