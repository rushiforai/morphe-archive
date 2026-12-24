# Reddit — Chat Speed

- **Status:** `in-progress`
- **Updated:** `2026-12-23`
- **Verified:** `2026.50.0`
- **App:** `com.reddit.frontpage`
- **Summary:** Shorten the wait after joining or creating a chat and include cached pins in the first Chats page.
- **Patch(es):** `Faster chats` (`patches/src/main/kotlin/app/tweakbox/patches/reddit/speed/`)
- **Extension:** `extensions/reddit/src/main/java/app/tweakbox/extension/reddit/`
- **Compatibility:** `COMPATIBILITY_REDDIT`

# Part A — Product

## Summary

Reddit waits for the Matrix session database to see a new room before proceeding. Shorten that wait inside the SDK. Reuse the loader’s cached account data to avoid a second visible reorder.

## Behaviour

Selected by default when patching. Extra features › Chats › Chat speed works with or without Chat Search. Separate switches for join, creation, first-page pins and 50-row pages. Join and creation start on. Pins and 50-row pages start off on a new install. An install that ran an earlier version keeps them on unless the user turned them off. The Matrix long poll defaults to 10 seconds. Only dev bundles offer the opt-in Patch diagnostics patch, which adds one session-only Diagnostics page under Extra features. Stable releases omit it. Keep Reddit's sync loop, session, send path, ordering and membership checks. Never fabricate membership, retry a write or start another poller. The web extension's IndexedDB and background grace period do not apply.

## Interaction contract

| ID | Action | Expected result | Resets | Keeps | Budget | Check |
|---|---|---|---|---|---|---|
| I01 | User accepts a pending chat | Successful join interrupts a waiting foreground long-poll once (including a long-poll starting between `begin()` and network entry, or a wake landing between loop iterations) without cancelling `timeout=0`/initial syncs, response writes, or being blocked by background `SyncWorker` or Cronet’s 500 ms cancel teardown. Failure and disabled switch leave it alone | Wake after use | SDK session and draft | Next poll 0 ms | Wake tests + phone |
| I02 | User creates a chat, invites users, and sends first message | Successful room creation (`POST /createRoom`) and room invites (`POST /rooms/{roomId}/invite`) wake independently under **Start chats faster**. No duplicate send | As I01 | Native send state | As I01 | Wake tests + phone |
| I03 | Open Chats or page down | 50 summaries per local page when enabled, stock otherwise | Loader on reopen | Cursor and ordering | No new network read | Timing log |
| I04 | Open with older pinned rooms | First update includes available pinned summaries once. Off restores normal queued updates | Initial preload | Later pin updates | One local missing-set lookup at most | Fixture + phone |
| I05 | Choose Reddit default or 10, 15, 20, 25, 30 seconds and reopen | Selection persists. Next normal poll uses that value. Cancel preserves choice | Poll duration | Paused zero | Next poll | Unit + device |
| I06 | Enable diagnostics on a dev build | Only event kinds, numeric sizes, status classes and durations while enabled | Logging | All other choices | Immediate | Filtered log |
| I07 | Open settings alone or with search, press Back | One Chats category, installed controls only, independently labelled rows and saved values | Page | Host navigation and theme | Native settings | Both patch sets |
| I08 | Type "pinned" in the Extra features search field | Only "Show pinned chats right away" appears, under Chats › Chat speed, and switches in place. Clearing the field shows the areas again | Results | Saved values | Immediate | Unit + device |
| I09 | Open Extra features or search for Diagnostics | Only dev builds with Patch diagnostics selected offer the page. Old feature logging preferences never enable it. | Process restart or Off clears the report | Other settings | Immediate | Stable and dev builds |
| I10 | Enable, hold then tap room search, return and copy | Private in-memory trace distinguishes touches over the button from button delivery, cancellation, tooltip handling and editor launch. Copy includes device/build and selected patch names when available, never patch values, identifiers, content or raw input. | Oldest events evicted | Normal gestures | No disk or network | Check report and disabled control |
| I11 | Show or reattach a Tweakbox control during recording | Capture measured, laid-out and visible dimensions, visibility, enabled state and click readiness. Include zero-size first layouts even when no layout callback fires. Distinguish delegated controls from direct clicks. | Bounded per-role samples | Normal gestures and private data | Coalesce checks after layout | Check room, launcher, settings, search results, filters, calendar and dialogs |
| I12 | Disable recording or omit the patch | Clear samples, unregister observers and cancel pending checks. No view scans, timers or report formatting while off. | Entire trace | App state | Immediate | Re-enable and verify a fresh report, inspect stable output |
| I13 | Read the two chat speed switches | Distinguish opening accepted chats sooner from speeding up new chats and outgoing invites. No promise of faster delivery to other users. | — | existing switches and defaults | first paint | check Chats settings |
| I14 | Type in the Extra features search field | Each letter only shows or hides rows made when the field was tapped, so letters appear without a pause | Results | Saved values | No frame over 100 ms while typing | Frame times, seven letters |
| I15 | Tap a result that opens a list of choices, a dialog or a page while the keyboard is up, or scroll the results | The keyboard closes first and the whole list of choices is visible | Keyboard | Search text and results | Same tap | Device: a list of choices, a dialog, a page, a scroll |

### Collecting a dev report

Select **Patch diagnostics** in the dev bundle before installing. Open Settings → Extra features → Diagnostics. Enable Record diagnostics, repeat the issue, return and choose Review report. Share or copy only after review. Turning recording off clears the in-memory buffer. Android retains copies the user already shared. The last 180 events carry elapsed times. The installer can supply names from the current patch run, including third-party bundles. Names describe selection, not successful execution. Missing metadata must leave patching functional.

For the room magnifier, compare a tap, a hold and the adjacent menu. A header hit without a button down points to hit testing. A button cancel points to gesture interception. A click with no editor points to binding or launch. A missing header event alone is inconclusive. Check for button attachment and the adjacent control first.

## Native integration

The existing settings page owns Back and theme. Use Reddit switch rows and the same single-choice dialog pattern as history. No new chat screen, animation, gestures, list state or chat store. The browser reference is `../redditchat/src/chat/chat-cache-read.ts`.

## Data, protocol & privacy

Observe only Matrix join, create, invite, sync and send routes. Emit no body, URL, identifier or exception payload. A positive poll timeout is a server wait bound, not a send deadline. The SDK continues to apply account and membership changes.

# Part B — Implementation

## Target

Stable Reddit APKMs, 2026.50.0 (2650001) and 2026.49.0 (2649050 and 2649001).

## Fingerprints & hooks

`ChatWake` keeps the live SDK `SyncThread` registered across loop iterations (pruning only `TERMINATED` threads on session switch) and tracks active foreground incremental long-polls (`since` present, `timeout > 0`, `set_presence != offline`) by call identity so background `SyncWorker`, `timeout=0`/initial syncs, and Cronet’s 500 ms cancel-poller teardown never interfere. A successful join (`POST /join/{id}` or `/rooms/{id}/join`), creation (`POST /createRoom`), or invite (`POST /rooms/{id}/invite`) interrupts a waiting foreground long-poll once — or cancels a long-poll starting between `begin()` and network entry — while leaving response processing and ambiguous concurrent sessions alone. `ChatPins` asks the loader DAO only for missing ids and applies the two existing synchronous reducers to the unpublished list after the cursor and page size are calculated.

<!-- code-ref:start (generated by `npm run docs:index`; do not edit) -->
### Fingerprints (from Kotlin)

| Fingerprint | Source | Anchors |
|---|---|---|
| `cancel` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/speed/ChatSpeedPatch.kt:58` | returns `V` |
| `SyncLoopFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/speed/Fingerprints.kt:18` | `name(run)`, `string("Execute sync request with timeout ")`, `string("...Continue")`, `call($JOB$sync$1;-><init>)`, `call($JOB$6;-><init>)`, `field(J)`; returns `V` |
| `ChatsPageFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/speed/Fingerprints.kt:34` | `class(Lcom/reddit/matrix/domain/usecases/GetPagedChatsUseCase$invoke$$inlined$flatMapLatest$1;)`, `name(invokeSuspend)`, `field($membership$inlined:Ljava/util/List;)`, `field(I)` |
| `InitialPinsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/speed/Fingerprints.kt:44` | `class($PAGING$loadMore$2$1$1;)`, `name(invokeSuspend)`, `string("com.reddit.pinned_rooms")`, `call($PAGING$onPinnedRoomsUpdated$1;-><init>)`, `field($$this$updateRooms:Ljava/util/List;)`, `field(Lorg/matrix/android/sdk/api/session/accountdata/UserAccountDataPinnedRoomsContent;:Ljava/util/List;)`, `field(this$0)` |
| `InitialPinsLegacyFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/speed/Fingerprints.kt:56` | `class($PAGING$loadMore$2$1$1;)`, `name(invokeSuspend)`, `string("com.reddit.pinned_rooms")`, `call(Lorg/matrix/android/sdk/api/session/accountdata/UserAccountDataPinnedRoomsContent;)`, `field($$this$updateRooms:Ljava/util/List;)`, `field(this$0)` |
| `PinLookupFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/speed/Fingerprints.kt:68` | `class($PAGING$onPinnedRoomsUpdated$1;)`, `name(invokeSuspend)`, `call($PAGING$onPinnedRoomsUpdated$1$1;-><init>)`, `call(Lorg/matrix/android/sdk/internal/database/RoomSessionDatabase;)`, `field(Ljava/lang/String;)`, `field(Lorg/matrix/android/sdk/internal/database/RoomSessionDatabase;)` |
| `constructor` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/speed/InitialPins.kt:61` | `name(<init>)` |
| `invoke` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/speed/InitialPins.kt:64` | `name(invoke)` |

### Hooks & extension bridges (from Kotlin)

| Fingerprint | Source | Extension calls |
|---|---|---|
| `ChatsPageFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/speed/ChatSpeedPatch.kt:45` | `ChatSpeed.pageSize(I)I` |
| `SyncLoopFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/speed/ChatSpeedPatch.kt:73` | `ChatSpeed.finished()V` |
| `SyncLoopFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/speed/ChatSpeedPatch.kt:74` | `ChatSpeed.started(Ljava/lang/Object;)V` |
| `SyncLoopFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/speed/ChatSpeedPatch.kt:76` | `ChatSpeed.timeout(J)J` |
| `InitialPinsLegacyFingerprint / InitialPinsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/speed/InitialPins.kt:30` | `ChatPins.prime(Ljava/lang/Object;$LIST${LIST}Ljava/lang/Object;)V` |
<!-- code-ref:end -->

## Expectations

| ID | Must be true | Level | Evidence | Result |
|---|---|---|---|---|
| X1 | Single wake, timeout choices and missing-set deduplication | L1 | ChatSpeedTest | pass |
| X2 | Chats and its controls open | L3 | API 35 emulator | pass |
| X3 | Faster first send and earlier pins under user load | L3 | T-022 | Pending |

## Verification record

- 2026-12-21, API 35, 2026.50.0 `20261221-003121-gG4iPj`. Confirmed both new speed labels under Chats. No account actions or timing tests.

- 2026-12-20, API 35 x86_64, Reddit 2026.50.0 (`20261220-230101-8tQbR5`; `2026.49.0` fingerprints `20261220-230110-heqbcz`, live `2026.49.0` runtime unverified). Audited `DefaultJoinRoomTask`, `DefaultCreateRoomTask`, `DefaultInviteTask`, `SyncThread`, `SyncTaskLogic`, and Cronet (`ooe`/`noe`) in `2026.50.0`; fixed missing `POST /rooms/{roomId}/invite` wake, between-iteration wake drops, pre-launch/pre-HTTP long-poll races, `SyncWorker` & `timeout=0`/initial sync filtering, Cronet 500 ms cancel-poller teardown isolation, and terminated `SyncThread` pruning. `ChatSpeedTest` covers all wake/filter/teardown/session-switch cases; emulator verified **Extra features → Chats → Chat speed** rows and copy with zero logcat errors. Live phone timing for accept/create/invite remains user-verified under `T-022`.
- 2026-12-19, API 35 x86_64, Reddit 2026.50.0. Diagnostics opened off and Review report appeared after enabling. The combined prototype report matched 95/95 patch names. The opt-in build `20261219-141442-xb2sep` embedded 96/96 selected names including official 2.6.0. Omitting selection skipped the patch. Stable MPP inspection found no diagnostic patch, resources or trace class. Remaining checks include Manager metadata availability, real phone input, clipboard and share targets.
- [2026.50.0 port](../journal/2026-12-18-reddit-2026-50-port.md) · 2026-12-18. The SDK reads pins from a field and constructs the queued update inline. Prime the original mutable page before that constructor. Chats and global search opened on API 35. Pin order at cold start and sync wake timing still need a phone.
- 2026-12-18. Applied with Chat Search and Signed-Out View on both 2026.49.0 APKMs. Search has its own initial pin ordering check in T-023. Joining, creating and sending remain user-only checks in T-022.

- Combined validation passed on 2649050 (`20261218-010529-XwIro3`, installed on the emulator) and 2649001 (`20261218-010540-wQ9uZT`). The older build also validated standalone (`20261218-005957-eSGx6e`).

- 2026-12-18. The combined build opened Chats and Extra features › Chats. All six rows appeared. The timeout dialog showed Reddit default plus 10 through 30 seconds, initially 10. Cancel closed it. I01–I04 timing, I05 persistence, I06 log output and standalone I07 remain for the user.


## Dead ends

- @v2026.49.0 A larger page alone misses older pins. Use account data already read by the loader. Cancelling while sync writes its response risks losing work. Limit cancellation to an outstanding poll.
