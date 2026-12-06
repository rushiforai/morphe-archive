# Ghost mode

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

Guarded behind `RNFBConfigModule["android_mark_moment_as_viewed"]` via `HermesMutation.GhostMomentManualView`:

1. **Auto-view suppression (`androidMarkMomentAsViewed`):** Returns `false` when Ghost mode is enabled so `historyStateReducerV2` never automatically marks viewed History moments as seen, while allowing a one-shot manual bypass flag when the user taps the eye button.
2. **Viewed-state tracking (`HistoryProvider`):** Syncs `viewedMomentUids` and the `historyDispatchV2` dispatcher reference so the Locket view knows which friend moments have already been acknowledged.
3. **Inline manual Mark-as-viewed icon (`HistoryCell` metadata builder + `HistoryCellMetadata`):** Renders a native trailing `LocketVectorDrawable` eye button on the sender/timestamp byline row beneath friend 1-on-1 and Group moments (hidden on your own moments and local unuploaded items):
   - Unviewed: bright `WHITE` `ic_eye_slash` (tappable).
   - Tap: dispatches `addViewedMoment` through the shared Hermes action dispatcher to send the real server `markMomentAsViewed` receipt immediately and flips silently to a dimmed, disabled `ic_eye`.
   - Local viewed state is keyed to `momentUid` (`useState`) so FlatList cell recycling never bleeds viewed state across adjacent cards.

- Enabled by default in Morphe (`default: true`); **defaults OFF in Locket Patches Settings** (`Restart` required to apply).
