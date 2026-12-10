# Unlimited captions

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

- Dynamically resolves the three exported getter closures from Locket's caption-constants module (`MULTILINE_MAX_LINES`, `MULTILINE_MAX_CHARS`, `MAX_CHARS`) and guards each behind `RNFBConfigModule["MULTILINE_MAX_CHARS"]`.
- Uncaps the hardcoded 4-line (`...`) truncation in `BasicCaptionOverlayWrapperForSentOverlayItem` on received and sent History moments when `uncapHistoryLines` is enabled (while preserving `numberOfLines === 1` on decorative static pills).
- **Configurable patch options:**
  - `maxLines`: default `12` (`4–30`, stock `4`)
  - `maxMultilineChars`: default `1000` (`200–5000`, stock `200`)
  - `maxSingleLineChars`: default `240` (`36–1000`, stock `36`)
  - `uncapHistoryLines`: default `true` (uncaps received/sent History caption truncation)
- Falls back cleanly to stock limits when toggled OFF in **Akira Patches** (`Restart` required).
- Enabled by default (`default: true`).
