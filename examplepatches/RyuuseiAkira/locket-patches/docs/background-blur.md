# Frosted background blur

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

- Wraps `androidBackgroundBlurEnabled` (`android_background_blur_enabled`) via `GuardWithRNFBConfig(..., OP_LOAD_CONST_TRUE)` so Locket renders its frosted glass blur surfaces across `HomeTabs`, `MomentReplyBar`, `FloatingNavBar`, `HistoryShareSheet`, `Conversation`, `MessageBubble`, and `JournalingContent`.
- Enabled by default (`default: true`), toggleable in **Akira Patches** (`Restart` required to apply).
