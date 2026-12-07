# Anti-unsend & keep deleted Lockets

**Patch name:** `Anti-unsend & keep deleted Lockets` · **Default:** `ON` · **In-App Settings:** `Restart` (under **FEED & PRIVACY**)

Keeps retracted 1-on-1 DM & Group Chat messages AND deleted History Locket moments visible (with independent chat & moment toggles, disk persistence across restarts, configurable auto-delete interval, optional `[unsent]` chat badge, and an optional persistent top-left **Deleted** pill badge on preserved moments), while leaving your own manual chat & moment deletes completely unaffected.

## How it works

1. **1-on-1 DMs (`ConversationsProvider` + `conversationsStateReducer` + `LocketUnsentStore`):**
   - Controlled independently by **Keep retracted chat messages** (`RNFBConfigModule["deletedMessageUids"]`).
   - Your own local deletes (`deleteMessage/start`) remain unaffected and purge any matching entry from local storage.
   - Live unsends (`deletedMessageUids`) keep the message in place, persist its clean unbadged body to app-private storage (`files/locket_patches_unsent_dm.json`) when persistence is enabled, and dynamically prepend `[unsent] ` at display time.
   - In **`Full vault`** mode (default), incoming friend messages (from both `syncMessages` and `modifyConversations.latestMessage`) are cached in a bounded rolling window (`60` messages/chat, `500` total) so messages retracted while Locket was closed or before opening the thread are detected against the authoritative Firestore snapshot, promoted to unsent, merged back in chronological order, and synced to the inbox preview row across restarts.
   - On startup, `LocketPatchesRuntime` prunes expired entries against your configured auto-delete interval and delivers the surviving snapshot synchronously via `RNFBConfigModule["deletedMoment"]` before the first Firestore snapshot arrives.
2. **Group Chats (SQLite `pageMessages` + row mapper):**
   - Uses `or(isNull(messages.deletedAt), gte(messages.deletedAt, Date.now() - ttlMs))` when an auto-delete interval is configured (or omits `isNull(messages.deletedAt)` when set to `Never`), and prepends `[unsent] ` to `type === "text"` rows carrying a non-null `deletedAt`.
3. **Deleted Locket Moments (`setDeletedMoments` / `addDeletedMoments`, `deleteMoment`, `HistoryCell`, `LocketDeletedMomentsStore`):**
   - Controlled independently by **Keep deleted Lockets** (`RNFBConfigModule["deletedMoments"]`).
   - Hooks `deleteMoment` (`fn#38400`) to mark `globalThis["deleteMoment"][canonical_uid] = 1` so your own manual deletes pass through to stock removal without ever being preserved or badged.
   - When a friend deletes a cached moment, the `deletedMoments` reducer mutators preserve the moment in the Immer draft, flag `draft.moments[uid].deleted_moment = true` for immediate live re-render, and emit `"locket:Deleted:" + uid` over `VolumeKeyModule` so `LocketDeletedMomentsStore` persists up to `1,000` deleted UIDs across restarts (hydrated on startup via `RNFBConfigModule["deletedMomentUids"]`).
   - When **Show Deleted badge on kept Lockets** (`RNFBConfigModule["deleted_moment"]`) is enabled, `HistoryCell` (`fn#51707`) renders a non-interactive (`pointerEvents="none"`) top-left crimson **`Deleted`** pill badge (`top: 14, left: 14`) on preserved Regular and Group moments. *(Note: media not previously cached on-device may no longer load once deleted from Firebase Storage.)*

## Options & Controls

| Option / Action | Type | Default | Apply | Description |
| :--- | :--- | :--- | :--- | :--- |
| `keepUnsentMessages` / **Keep retracted chat messages** | `Boolean` | `true` | Restart | Preserves retracted 1-on-1 DM and Group Chat messages independently of deleted Lockets |
| `keepDeletedLockets` / **Keep deleted Lockets** | `Boolean` | `true` | Restart | Keeps cached History moments visible after friends delete them while your own deletes still work normally |
| `showDeletedLocketBadge` / **Show Deleted badge on kept Lockets** | `Boolean` | `true` | Restart | Displays a persistent top-left **`Deleted`** badge pill on preserved History moments |
| `dmPersistenceMode` / **1-on-1 DM persistence** | `Choice` | `Full vault` | Restart | `Full vault (offline + restart)`, `Live unsends (keep on restart)`, or `Session only (RAM)` |
| `autoDeleteHours` / **Auto-delete kept messages** | `Int` (`0–8760 h`) | `168` (`7d`) | Restart (prunes disk live) | Automatically expire saved 1-on-1 & Group unsent messages (`0` = Never, presets `1h / 24h / 3d / 7d / 30d`, or custom hours) |
| `showUnsentBadge` / **Mark kept messages as [unsent]** | `Boolean` | `true` | Restart | Dynamically prepends `[unsent] ` to kept text messages (applies retroactively to already-saved messages) |
| **Clear saved unsent messages** | Action row (**Tools → Friends & Chats**) | — | Live + Restart | Shows live count & disk footprint of saved 1-on-1 messages and erases saved unsent & deleted-moment markers on confirmation |

## Attribution

Keep deleted Lockets History reducer concept derived from and inspired by [toidicakhia/morphe-app-patches](https://github.com/toidicakhia/morphe-app-patches) (GPL-3.0).
