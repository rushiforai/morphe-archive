# Per-friend notification mute

**Patch name:** `Friend muting (feed & notifications)` *(sub-feature: Per-friend notification mute)* · **Default:** `ON` · **In-App Settings:** `Live` (under **FEED & PRIVACY**)

Silences incoming FCM push notifications from chosen friends live on-device — covering moments, reactions, Group Chat activity, and Rollcalls — while optionally still delivering their 1-on-1 direct message notifications.

## How it works

1. **R8-safe FCM entry hook (`NotificationHandler.onMessageReceived`):**
   - Hooks `Lcom/locket/Locket/NotificationHandler;->onMessageReceived(RemoteMessage)V` (`classes2.dex`, priority-0 `MESSAGING_EVENT` service) at index `0`, dynamically resolving `RemoteMessage.getData()`, `getNotification()`, and `Notification.getTitle()` without hardcoded R8 member names.
   - Uses disjoint `:cond_fcm_friend_*` labels and scratch registers `v0, v1` so it coexists cleanly in any order with **Streak & nudge silencer**.
2. **Multi-surface sender matching (`LocketFriendMuteStore.shouldSuppressRemoteMessage`):**
   - **Moments:** Matches `data["user"]` (and fallback sender keys `sender`, `senderUid`, `author_uid`, `from_uid`).
   - **Group Chats:** Matches `data["user"]`, `data["userId"]`, and the `"isSender": true` entry inside `data["groupUsers"]` JSON arrays (`uid` / `userId` and synced display name).
   - **Rollcalls:** Matches `data["user_uid"]` across `rollcall-post`, `rollcall-comment`, `rollcall-reaction`, and `rollcall-comment-like`.
   - **1-on-1 DMs & reactions:** Matches `<uidA>_<uidB>` tokens in `data["conversationId"]` and falls back to exact/prefix display-name matching on `RemoteMessage.getNotification().getTitle()` or `data["notification_title"]` when FCM payloads omit a sender UID.

## Options & Controls

| Option / Action | Type | Default | Apply | Description |
| :--- | :--- | :--- | :--- | :--- |
| `allowDirectMessages` / **Allow 1-on-1 direct messages** | `Boolean` | `false` | Live | Still delivers 1-on-1 DM notifications (`chat-message`, `chat-reaction`, or non-group `conversationId`) from muted friends while silencing their moments, Group Chats, and Rollcalls |
| **Manage muted friends** | Action row | — | Live | Shared searchable friend list (`LocketFriendMuteDialog`) with per-friend **Feed** and **Notifs** switches, included in JSON settings backups under `"friendMutes"` |
