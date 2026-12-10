# Exact timestamps

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

Guarded behind `RNFBConfigModule["createdAtString"]`:

1. **Compact Age Ladder (`shortDateString`, `createdAtString`, `getShortDateString`):** Replaces relative labels (`"just now"`, `"2h"`, `"3d"`) across History, Catch Up, and chat headers with localized exact strings built via Luxon `DateTime.toLocaleString(...)`:
   - **Today:** `14:32` (or `02:32 PM`)
   - **Last 7 days:** `Mon 14:32`
   - **Same year:** `Dec 4`
   - **Older:** `Dec 4, 2025`
   Invalid `DateTime` inputs fall through cleanly to stock behavior.
2. **Optional Always-Visible Chat Timestamps (`conversationsStateReducer`):** When enabled, forces `showsTimestamp = true` on every DM bubble instead of grouping consecutive messages sent close together.

## Options

- **`use24Hour`** (`Boolean`, default: `false`): Format clock times in 24-hour notation (`14:32`) instead of 12-hour AM/PM.
- **`alwaysShowInChat`** (`Boolean`, default: `false`): Display a timestamp on every direct-message bubble.

## Notes

- Enabled by default in Morphe (`default: true`); **defaults OFF in Akira Patches Settings** (`Restart` required to apply).
