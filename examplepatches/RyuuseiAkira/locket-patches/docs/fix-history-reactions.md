# Fix reactions in History

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`)

## Mechanism

1. **Server registration fix (`ReactionSelectorWithEmojiPicker`):**
   - Locket's History reaction bar builds the `reactToMoment` payload `{ moment_uid, owner_uid, reaction, intensity }` without `from_memory: true`, causing the backend to ignore reactions on past moments despite returning HTTP 200.
   - `FixHistoryReactionPayload` structurally locates the unique `reactToMoment` send generator containing `LoadParam rX, 3` feeding `PutNewOwnById(..., "intensity")` right after `owner_uid` and `reaction`.
   - It repurposes a non-overlapping 11-byte identifier slot to `"from_memory"` (updating the HBC v96 identifier hash table), replaces `LoadParam rX, 3` with `LoadConstTrue rX; AsyncBreakCheck`, and points `PutNewOwnById` at `"from_memory"`.
   - Live catch-up, poll, and chat reactions remain untouched.
