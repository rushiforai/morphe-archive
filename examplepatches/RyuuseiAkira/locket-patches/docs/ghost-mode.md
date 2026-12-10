# Ghost mode

**Patch name:** `Ghost mode` · **Default:** `ON` (defaults **OFF** in Settings) · **In-App Settings:** `Restart` (under **FEED & PRIVACY**)

Unified Ghost Mode for Locket moments and Chat, with independent sub-toggles for **Locket moments**, **Chat messages**, and **React without marking as viewed**.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Options

| Option | Key | Default | Apply | Description |
|---|---|---|---|---|
| **Locket moments** | `ghostMoments` | `true` | **Restart** | Hide viewed receipts on History & Catch-Up moments and show a manual mark-as-viewed eye icon (`android_mark_moment_as_viewed`) |
| **Chat messages** | `ghostChat` | `true` | **Restart** | Suppress read receipts in 1-on-1 DMs & Group Chats (while clearing local unread badges) and show a manual mark-as-read eye icon (`read_receipts`) |
| **React without marking as viewed** | `ghostReactUnseen` | `true` | **Restart** | Keep moments unviewed even when you react to them (off = reacting marks the moment viewed; reacting still sends a reaction notification) (`reactToMoment`) |

## Mechanism

1. **Locket moments (`HermesMutation.GhostMomentManualView`, key `android_mark_moment_as_viewed`):**
   - **Auto-view suppression (`androidMarkMomentAsViewed`):** Returns `false` when active so `historyStateReducerV2` never automatically marks viewed History or Catch-Up moments as seen, while allowing a one-shot manual bypass flag when you tap the eye icon.
   - **Viewed-state tracking (`HistoryProvider`):** Syncs `viewedMomentUids` and `historyDispatchV2` so the view knows which friend moments have already been acknowledged.
   - **Inline manual Mark-as-viewed icon (`HistoryCell` metadata builder + `HistoryCellMetadata`):** Renders a native trailing `LocketVectorDrawable` eye button on friend 1-on-1 and Group moments (`ic_eye_slash` when unviewed -> taps send `addViewedMoment` / `markMomentAsViewed` via the shared universal dispatcher and flip to dimmed `ic_eye`). Keyed to `momentUid` so FlatList recycling never bleeds state.
2. **Chat messages (`HermesMutation.GuardChatReadReceipts`, key `read_receipts`):**
   - Suppresses automatic outbound 1-on-1 DM (`ConversationScreen` `markAsRead` effect) and Group Chat (`markAsRead` generator) read receipts while still clearing local unread badges.
   - Renders a manual Mark-as-read eye icon (`ic_eye_slash` -> `ic_eye`) in `ConversationHeader`, `ConversationBaseHeader`, and `ExistingGroupHeader`.
3. **React without marking as viewed (`HermesMutation.GhostReactWithoutViewing`, keys `android_mark_moment_as_viewed` + `reactToMoment`):**
   - Stock Locket reaction senders never call `addViewedMoment` / `markMomentAsViewed` client-side.
   - When **Locket moments** is ON and **React without marking as viewed** is **ON (default)**: reacting sends `reactToMoment` without triggering any client-side `markMomentAsViewed` / `addViewedMoment` receipt — the moment stays unseen (`ic_eye_slash`) until you manually tap the eye icon. (Reacting still sends a reaction notification to your friend.)
   - When **Locket moments** is ON and **React without marking as viewed** is **OFF**: reacting to a friend's moment in History (`ReactionSelectorWithEmojiPicker`) or Catch-Up (`useCatchUpReactionSend`) invokes the shared Ghost Mode dispatcher to mark that `moment_uid` as viewed (`ic_eye`), so passive scrolling stays unseen while moments you actively react to are marked viewed.
   - Leaves Poll votes and your own-moment `markReactionAsViewed` unread-dot clearing untouched.

## Notes

- Enabled by default in Morphe (`default: true`); **defaults OFF in Akira Patches Settings** (sub-options are pre-configurable while OFF; `Restart` required to apply).
