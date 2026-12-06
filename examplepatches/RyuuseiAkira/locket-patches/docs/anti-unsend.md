# Anti-unsend (keep retracted messages)

**Patch name:** `Anti-unsend (keep retracted messages)` · **Default:** `ON` · **In-App Settings:** `Restart` (under **FEED & PRIVACY**)

Keeps 1-on-1 DM and Group Chat messages visible when the other person unsends them (with optional disk persistence across app restarts and a configurable auto-delete interval), while leaving your own local deletes completely unaffected.

## How it works

1. **1-on-1 DMs (`ConversationsProvider` + `conversationsStateReducer` + `LocketUnsentStore`):**
   - Your own local deletes (`deleteMessage/start`) remain unaffected and purge any matching entry from local storage.
   - Live unsends (`deletedMessageUids`) keep the message in place, persist its clean unbadged body to app-private storage (`files/locket_patches_unsent_dm.json`) when persistence is enabled, and dynamically prepend `[unsent] ` at display time.
   - In **`Full vault`** mode (default), incoming friend messages (from both `syncMessages` and `modifyConversations.latestMessage`) are cached in a bounded rolling window (`60` messages/chat, `500` total) so messages retracted while Locket was closed or before opening the thread are detected against the authoritative Firestore snapshot, promoted to unsent, merged back in chronological order, and synced to the inbox preview row across restarts.
   - On startup, `LocketPatchesRuntime` prunes expired entries against your configured auto-delete interval and delivers the surviving snapshot synchronously via `RNFBConfigModule["deletedMoment"]` before the first Firestore snapshot arrives.
2. **Group Chats (SQLite `pageMessages` + row mapper):**
   - Uses `or(isNull(messages.deletedAt), gte(messages.deletedAt, Date.now() - ttlMs))` when an auto-delete interval is configured (or omits `isNull(messages.deletedAt)` when set to `Never`), and prepends `[unsent] ` to `type === "text"` rows carrying a non-null `deletedAt`.

## Options & Controls

| Option / Action | Type | Default | Apply | Description |
| :--- | :--- | :--- | :--- | :--- |
| `dmPersistenceMode` / **1-on-1 DM persistence** | `Choice` | `Full vault` | Restart | `Full vault (offline + restart)`, `Live unsends (keep on restart)`, or `Session only (RAM)` |
| `autoDeleteHours` / **Auto-delete kept messages** | `Int` (`0–8760 h`) | `168` (`7d`) | Restart (prunes disk live) | Automatically expire saved 1-on-1 & Group unsent messages (`0` = Never, presets `1h / 24h / 3d / 7d / 30d`, or custom hours) |
| `showUnsentBadge` / **Mark kept messages as [unsent]** | `Boolean` | `true` | Restart | Dynamically prepends `[unsent] ` to kept text messages (applies retroactively to already-saved messages) |
| **Clear saved unsent messages** | Action row | — | Live + Restart | Shows live count & disk footprint of saved 1-on-1 messages and erases `locket_patches_unsent_dm.json` on confirmation |
