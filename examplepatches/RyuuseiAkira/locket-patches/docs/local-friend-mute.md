# Local friend feed mute

**Patch name:** `Friend muting (feed & notifications)` *(sub-feature: Local friend feed mute)* · **Default:** `ON` · **In-App Settings:** `Restart` (under **FEED & PRIVACY**)

Hides chosen friends' moments from your in-app **History** feed and **Catch Up** card stack locally without unadding, blocking, or notifying them, while keeping them selectable in camera recipient pickers.

## How it works

1. **Friend directory sync (`FriendsProvider` + `LocketFriendMuteStore`):**
   - Seeds the friend list offline on launch from Locket's existing `SharedPreferences("DATA")` (`friends_objects` / `FRIENDS_OBJECTS`) and keeps it synced live whenever `FriendsProvider` (`fn#43104`) updates (`locket:friends:`).
   - Persists per-friend **Feed** and **Notifs** mute flags atomically in `files/locket_patches_friend_mutes.json` (included in **Akira Patches** JSON backups under `"friendMutes"`).
2. **History & Catch Up visibility gate (`isVisibleInHistory` `fn#43659` + `resolveCatchUpStack` -> `isEligible` `fn#38919`):**
   - On startup, `LocketPatchesRuntime` publishes your feed-muted friend UIDs on `RNFBConfigModule["friendsMinusHidden"]` (and updates `globalThis.hiddenFriendUids` over `CommandChannel` `"friends"` when edited in-app).
   - Intercepts `isVisibleInHistory` (`fn#43659`) before stock's early 1-on-1 `friendsUids.has(moment.user)` return so moments from muted friends are hidden across both **History** and **Catch Up** (`filteredAndSortedV2`), while never filtering your own `authUserId`.
   - Also guards `resolveCatchUpStack`'s `isEligible` helper (`fn#38919`) so cold-start `startupLatestMoment` entries cached from the home-screen widget cannot leak a muted friend's card into Catch Up.
   - Leaves `FriendsProvider.friendsMinusHidden` and raw `HistoryProvider` storage untouched so recipient pickers and bulk moment tools still work normally.

## Controls & Scope Notes

- **Manage muted friends** (in **Akira Patches → TOOLS**): Searchable friend picker with independent **Feed** and **Notifs** switches per friend, manual UID/name fallback, and **Unmute all**.
- **Home-screen widget scope:** This patch filters the in-app **History** feed and **Catch Up** deck inside React Native/Hermes. Background home-screen widget updates fetched directly by Locket's native widget workers (`MomentFetchWorker` / server widget feed) still show the latest moment delivered to your account unless configured via Locket's built-in widget friend selector or **Widget refresh control** (`Manual only`).
