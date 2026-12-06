# Chat ghost mode

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

Guarded behind `RNFBConfigModule["read_receipts"]` via `HermesMutation.GuardChatReadReceipts`:

1. **1-on-1 DMs (`ConversationScreen` `markAsRead` effect):** Returns `undefined` early before invoking `markAsRead({ conversation_uid })` when active, while recording the live `markAsRead` function and honoring a one-shot manual bypass flag.
2. **Group Chats (`createGroupsClient` `markAsRead` generator + `GroupConversation` read effect):** Intercepts right after the opening `ResumeGenerator` prologue to skip the remote `groupChatOp({ type: "markAsRead", group_id, timestamp })` RPC and jump directly to local SQLite `storage.setLastRead(group_id, timestamp)` so your local unread dot still clears while other members never receive a read receipt. Tracks ghost-skipped timestamps per group so the header button knows whether the server receipt is still pending.
3. **Top-right header Mark-as-read icon (`ConversationHeader`, `ConversationBaseHeader`, `ExistingGroupHeader`, and shared `headerRight` renderer):** When Chat ghost mode is active, displays a native `LocketVectorDrawable` eye button on the top-right header of 1-on-1 DM threads and joined Group Chats (hidden on Draft/Empty conversations and when Chat ghost mode is off):
   - Unread / receipt pending: bright `WHITE` `ic_eye_slash` (tappable).
   - Tap: invokes the shared Hermes action dispatcher to send the real server read receipt immediately (`markAsRead({ conversation_uid })` for DMs; `groupChatOp({ type: "markAsRead", group_id, timestamp })` for groups) and flips silently to a dimmed, disabled `ic_eye`.

- Enabled by default in Morphe (`default: true`); **defaults OFF in Locket Patches Settings** (`Restart` required), matching History `Ghost mode`.
