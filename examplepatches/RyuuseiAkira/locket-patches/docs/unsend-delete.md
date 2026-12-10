# Unsend & delete

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

Guarded behind `RNFBConfigModule["android_unsend_message_enabled"]`:

1. **1-on-1 DMs (`androidUnsendMessageEnabled` & `ConversationScreen` long-press menu):** Forces `androidUnsendMessageEnabled()` to `true` and bypasses the hardcoded 24-hour (`86,400,000 ms`) client-side cutoff so **Unsend** appears on all sent DMs regardless of age.
2. **Group Chats (`GroupConversation` long-press menu, destructive handler `_t0`, and `createGroupsClient.deleteMessage`):** Wires Locket's shipped `useGroupsActions().deleteMessage(messageId, groupId)` (`groupChatOp({ type: "deleteMessage" })`) into the Group Chat long-press menu for your own messages with Locket's localized confirmation modal, and triggers `syncGroup(groupId)` after deletion so local SQLite updates immediately.
3. **Moments / History (`useCurrentHistoryMoment`):** Forces `canDelete = true` so even unmerged/stuck local moments expose **Delete** in `HistoryOverflowMenu` and share tiles (deleting your own Moment continues to send `delete_globally: true` via `deleteMomentV2`).
4. **Optional `skipConfirmation` patch option & runtime toggle (`default: false`):** Sets the initial default for **Skip confirmation prompts** (also toggleable at runtime in **Akira Patches** Settings, applies on `Restart`), skipping confirmation dialogs on DMs, Group Chats, and History moments for instant 1-tap unsend/delete.

## Notes

- Server-side ownership checks (`auth.uid`) still apply: you can globally unsend your own DMs, Group messages, and Moments for everyone, while deleting a friend's Moment removes it from your own History feed only. If Locket's backend enforces its own age cap on very old DMs, Locket's built-in error toast handles the rejection cleanly.
- Enabled by default (`default: true`), toggleable in **Akira Patches** (`Restart` required).
