# Chat conversation export

**Patch name:** `Chat conversation export` · **Default:** `ON` · **In-App Settings:** `Live` (under **FEED & PRIVACY**)

Exports 1-on-1 direct message threads and Group Chat conversations to human-readable `.txt` transcripts or structured `.json` archives — including retracted messages preserved by **Anti-unsend** — and shares them via Android's native share sheet.

## How it works & Thread Scope

1. **Group Chats — Full local SQLite history (`files/SQLite/groups.db`):**
   - Opens Locket's local `expo-sqlite` database (`new File(context.getFilesDir(), "SQLite/groups.db")`) directly in Java with `SQLiteDatabase.OPEN_READONLY` (closing cursors and the database handle on every exit path).
   - Exports the complete locally stored `groups`, `group_members`, and `messages` history in chronological order (`ORDER BY sent_at ASC`), resolving member display names via `LocketFriendMuteStore` and tagging rows with `deleted_at IS NOT NULL` (kept by **Anti-unsend**) as `[unsent]`.
2. **1-on-1 Direct Messages — Loaded threads + Anti-unsend vault (`ConversationsProvider` `fn#44936` + `LocketUnsentStore`):**
   - Streams `ConversationsProvider`'s in-memory `conversations` (`messages` + `latestMessage`) in chunks over `"locket:chat:"` via `CommandChannel` (`"conversations"`) and merges/deduplicates them chronologically with `LocketUnsentStore`'s persistent disk vault (`files/locket_patches_unsent_dm.json`), tagging retracted messages as `[unsent]`.
   - **Scope note:** Unlike Group Chats (which Locket persists in `groups.db`), stock Locket keeps 1-on-1 DM message arrays empty in memory until a conversation is opened (aside from `latestMessage` and rolling messages cached in **Anti-unsend**'s `Full vault`). Open an older 1-on-1 DM thread and scroll to load earlier server pages in-app first if you want its older history included in the export.
3. **Share export (`LocketChatExporter` + `LocketChatExportDialog`):**
   - Writes `locket-chat-export-<timestamp>.txt` or `.json` into `cache/logs/` and launches `Intent.ACTION_SEND` via `FileProvider`.

## Options & Controls

| Option / Action | Type | Default | Apply | Description |
| :--- | :--- | :--- | :--- | :--- |
| `defaultFormat` / **Default export format** | `Choice` | `Formatted text (.txt)` | Live | `Formatted text (.txt)` or `Structured JSON (.json)` |
| **Export chat conversations** | Action row | — | Live | Select any combination of Group Chats and 1-on-1 DM threads, pick `.txt` or `.json`, and share/save |
