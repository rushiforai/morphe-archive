# Chat ghost mode

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

Guarded behind `RNFBConfigModule["read_receipts"]`:

1. **1-on-1 DMs (`ConversationScreen` `markAsRead` effect):** Returns `undefined` early before invoking `markAsRead({ conversation_uid })` when active.
2. **Group Chats (`createGroupsClient` `markAsRead` generator):** Intercepts right after the opening `ResumeGenerator` prologue, skipping the remote `groupChatOp({ type: "markAsRead", group_id, timestamp })` RPC and jumping directly to local SQLite `storage.setLastRead(group_id, timestamp)` so your local unread badge still clears while other members never receive your read receipt.

- Enabled by default in Morphe (`default: true`); **defaults OFF in Locket Patches Settings** (`Restart` required), matching History `Ghost mode`.
