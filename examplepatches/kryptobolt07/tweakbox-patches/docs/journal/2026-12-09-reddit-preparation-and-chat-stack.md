# Reddit 2026.49.0 preparation and chat stack survey

- **Date:** `2026-12-09`
- **Scope:** `reddit/chat-search`
- **Summary:** Verified the user's two Reddit 2026.49.0 APKMs, decompiled them, mapped the chat stack (Matrix SDK, Room database, custom room-events API) and validated a disabled-by-default chat search scaffold on an x86_64 emulator.
- **App version:** `2026.49.0` (`2649050`)
- **Related:** [Reddit dossier](../apps/reddit/README.md), [ADR 0004](../decisions/0004-reddit-version-policy.md), [ADR 0005](../decisions/0005-reddit-chat-search-history-source.md), branch `poc/reddit-chat-search`

## Goal

Prepare Reddit for patching (pick the target, verify the inputs, decompile) and find out how chat history is stored, paged and rendered, as groundwork for chat search.

## Findings

**Inputs** (static checks with `aapt2`, `apksigner` and `sha256sum`):

- The user supplied two APKMirror bundles of `2026.49.0`: universal (arm64-v8a, armeabi-v7a, x86_64) and arm64-v8a only. Both base APKs have version code `2649050`, `minSdk` 29 and `targetSdk` 36. APKMirror lists API 32 as the bundle minimum, and Morphe pins `minSdk = 32`.
- The 11 DEX files are byte-identical across the two bundles (about 96 MB in total). The signing certificate SHA-256 matches Morphe's Reddit pin (`970b9114…736f`).
- The decompile produced about 68,500 jadx files with about 770 classes that jadx could not decompile. apktool smali is the fallback for those.

**Chat architecture** (static read of the decompile):

- Chat is Element's Matrix Android SDK, minified by R8, plus Reddit's own chat feature and data layers. Kotlin coroutine metadata keeps original class names (for example `RoomRepositoryImpl`, `DefaultPaginationTask`, `DefaultSearchTask`), which makes roles easy to map.
- Storage is Room (SQLite), not Realm: `RoomSessionDatabase` per session, with `event`, `timeline_event` (carrying a sequence id) and `chunks` (prev and next tokens) tables. Rooms are summarised in `room_summary`. Separate databases hold auth and Reddit's chat users.
- History paging uses two paths: standard token pagination and Reddit's custom v3 room-events API (sequence cursor, direction, window size, scope and thread parameters). Both feed the session database. Route strings exist only in the DEX string pool, not as readable Retrofit annotations in jadx.
- The room service is session-scoped. Its HTTP client adds the session's existing Authorization header, so a future backfill can reuse it without handling credentials.
- `DefaultSearchTask` and its request classes remain in the APK, but no caller or Retrofit route for server message search was found. This matches Reddit Tweaks' finding that the homeserver has no `/search`. The `user_directory` search is for people only.
- The conversation screen takes `room_id`, `thread_id` and `event_id` route arguments and dispatches backward and forward timeline actions. The timeline listener maps SDK events into Reddit's presentation model. The strings `onTimelineUpdated: size : ` and `Timeline updated. Messages size: ` each occur once in the smali, so they are candidate anchors (method-level uniqueness still needs `--validate`).
- UI references: the New Chat username search (`matrix_new_chat_search_empty_title`, `matrix_new_chat_search_empty_info`, `matrix_new_chat_search_help`) shows the app's search field and empty-state style. Its copy is about usernames and must not be reused for message search.

**Proof-of-concept scaffold** (now on branch `poc/reddit-chat-search`):

- An opt-in `Search chat messages` patch with no hooks yet, plus an empty `extensions/reddit` module. `npm run check` and `./gradlew buildAndroid` passed.
- At L2, Morphe Desktop 2.6.3 applied the patch when it was enabled and skipped it by default. Unpatched outputs kept all 11 original DEX hashes.
- At L3, the signed x86_64 build installed on the `tweakbox-api35` emulator (Android 15) and reached the signed-out flow with no Reddit fatal exception. Signed-in chat checks and the arm64 phone run were not done.

## Dead ends

- Grepping jadx for Retrofit `@GET`/`@POST` annotations on Matrix routes finds nothing, so search the DEX strings or apktool smali instead.
- Grepping for Room `CREATE TABLE` finds only the main app's schemas. Find the Matrix tables through their `INSERT OR REPLACE INTO` and `DELETE FROM` SQL strings.
- Running jadx and apktool in parallel exhausted the RAM (about 4 GB free). Run them one after another with jadx capped at `-Xmx5g`.

## Decisions

- Target version policy: [ADR 0004](../decisions/0004-reddit-version-policy.md) (accepted).
- History source for chat search: [ADR 0005](../decisions/0005-reddit-chat-search-history-source.md) (proposed).
- Move the proof of concept off `dev` to its own branch, because it was exploratory.

## Next

- Rewrite the chat search spec in the new two-part template with the `reddit-feature-spec` skill, then decide ADR 0005 (`T-007`).
- Confirm the conversation header's Compose insertion point and the result-jump behaviour of the `event_id` route on the device.
