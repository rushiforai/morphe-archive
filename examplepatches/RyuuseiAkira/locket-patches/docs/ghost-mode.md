# Ghost mode

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

- Wraps `androidMarkMomentAsViewed` (`android_mark_moment_as_viewed`) via `GuardWithRNFBConfig(..., OP_LOAD_CONST_FALSE)` so `historyStateReducerV2` skips marking viewed History moments as seen.
- Enabled by default in Morphe (`default: true`); **defaults OFF in Locket Patches Settings** (`Restart` required to apply).
