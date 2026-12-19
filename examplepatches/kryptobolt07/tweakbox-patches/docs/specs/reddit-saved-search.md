# Reddit — Search Saved & Lists

- **Status:** `in-progress`
- **Updated:** `2026-12-18`
- **App:** `com.reddit.frontpage`
- **Summary:** Search indexed Saved posts, comments and recently opened post details on this device.
- **Reference:** Reddit Tweaks P5 Search your saved and lists
- **Patch(es):** `Recover hidden and deleted content` (`patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/`)
- **Compatibility:** `COMPATIBILITY_REDDIT`

## Scope

Open Extra features → Saved and History. Saved indexes the posts and comments Reddit returns while browsing those tabs. History matches a detail page to its post metadata in either arrival order. There is no background account export. This install observes confirmed unsaves and local history clears. Changes on another device can leave stale copies. Turning off either index removes only that account’s local copy of the list. Upvoted, Downvoted and Hidden remain future work.

## Interaction contract

| ID | Action | Expected result | Resets | Keeps | Budget | Check |
|---|---|---|---|---|---|---|
| I01 | Enable a local list, choose a limit, then disable it | Show the limit row and Search only while indexing. A native row displays the current count or No limit. Cancel keeps it. A smaller limit removes excess local rows for this account only. Never change Reddit’s own retention. | oldest local rows | limit after re-enable | immediate row, queued trim | choose, cancel, reopen, switch accounts |
| I07 | Switch accounts or enter private mode | Each account owns its switches and limits. Ignore stale picker callbacks. An unbound session cannot open or write either list. | stale page actions | other account’s records | on session bind | paired accounts and no active owner |
| I02 | Opt into NSFW history | Exclude by default. Respect Reddit settings, purge local mature entries on opt-out. | excluded rows | other history | next read | paired fixture |
| I03 | Search a list and apply filters | Match title, body, author or community. Date and subreddit combine, type only for posts. Clear restores list. | cursor | active list | local filtering | match and miss, device |
| I04 | Open Reddit Settings, then Extra features | Reddit keeps its native layout. Only Extra features offers patch search. No switch promises a search field on a different screen. | clear or exit restores categories | existing patch preferences | next frame | match a patch, miss a native-only setting, clear and go Back |
| I05 | Opt into archived opens | Add recovered detail opens only to enabled local lists. Manual Save in History, optional automatic Saved indexing. No writes to Reddit. | new captures stop on disable | prior entries and limits | local queue | verify opened versus prefetched and mature exclusions |
| I06 | Remove a saved item or clear history in Reddit | Remove only the corresponding local copies after Reddit confirms the change. Keep local-only archived saves and other accounts separate | affected rows | other lists | local queue | successful and rejected replies |

The browser reference uses 20, 100, 500, 1,000, 5,000 and unlimited for history. A local Saved limit cannot increase Reddit's server retention. Keep private lists off third-party services.

Dependent controls appear only when their local storage is enabled. Show NSFW history only with History and automatic archive saving only with local Saved and archive inclusion. Keep the previous installation’s shared values as defaults until the account makes its own choice.

## Implementation and checks

- 2026-12-18 · 2026.50.0 `20261219-011335-rmf25r`. The API 35 emulator showed both switches off and hid their limit, search and archive controls. No index was enabled during the test. Unit tests cover defaults, valid choices and stale owners. In-memory SQLite reduced one account’s 140 Saved rows to its newest 20. Clearing that list and removing mature History left the other account’s 280 rows intact. Phone checks remain in T-023.
- `PersonalListSettings` uses Reddit’s settings rows and a single-choice dialog. `PersonalListOptions` uses the account digest for both switches and limits. Old shared preferences supply fallback values. Reducing a cap queues an owner-scoped trim on the existing writer. Switching off retains the selected cap.

- 2026-12-18 · 2026.50.0 `20261219-010736-61MSr3`. I04 on API 35. The retired switch was absent. Chats matched, Notifications returned no matches and Clear restored the categories. After removing the alias-only test, 188 Reddit tests and 57 tooling tests passed.

- [2026.50.0 port](../journal/2026-12-18-reddit-2026-50-port.md) · 2026-12-18. History clear, Saved and settings entry hooks validated. Extra features opened from native Settings after upgrade. Save, unsave and clear remain user-only tests.

At @v2026.49.0 the native reads are SavedPostsFeedSdui and SavedComments. History correlates AdaptivePDP with PostsByIds, never recording a post from a batch lookup alone. Missing metadata or a wholly cached open can leave gaps. Both indices start off. Limits apply only to the account’s local SQLite rows in no-backup storage. Newest entries win, with 1,000 Saved and 100 History by default when enabled. Search runs off the UI thread with 25 hits per page, using captured previews and the fields Reddit actually supplied. Results deep-link to Reddit. Dates filter by creation time. The web extension’s separate NSFW tab and DOM automation are omitted.

Search stays within Extra features. The old host search preference is ignored, including after upgrade. No host row registry is retained.

I05 uses the archive detail marker and the session's cached record. Only an opened post can enter local History or opt-in automatic Saved, with no new archive call. Manual Save on device is also available from History. This does not sync back to Reddit.

I06 observes UpdatePostSaveState and UpdateCommentSaveState with NONE and a successful reply. A native Recent history clear drops only that session's local History, invalidates pending metadata joins and ignores older detail responses. Private browsing is excluded.

I01–I03 and I05–I06 pending live end-to-end checks. PersonalListsTest covers projection, route, rating, search predicates and confirmed versus rejected unsaves. The emulator showed the new list page and switches. No preferences were changed.

## Dead ends

- @v2026.50.0 A clickable label looked like static text and appeared even when the list was off. Bind the complete settings row to the enabled list and the account that opened the picker.

- @v2026.50.0 Searching Reddit preference keys from a different page did not create a search field in Reddit Settings. Matching aliases also could not cover localized labels. Retired the switch and contribution capture. A control promising a surface must be checked on that surface.

## Shared recovery patch anchors

<!-- code-ref:start (generated by `npm run docs:index`; do not edit) -->
### Fingerprints (from Kotlin)

| Fingerprint | Source | Anchors |
|---|---|---|
| `card` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ArchiveVoting.kt:12` | `string("PostActionScoreBarElement(linkId=")`, `string(", disableVotingForPcpV2=")` |
| `footer` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ArchiveVoting.kt:13` | `string("RplLinkFooterActionBarState(postId=")`, `string(", voteEnabled=")` |
| `ctor` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ArchiveVoting.kt:20` | `name(<init>)` |
| `CanDismissOnBackFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/FeedOptionsBack.kt:17` | `name(<init>)`, `string("canDismissOnBack")`, `string("canDismissOnBack()Z")` |
| `FeedOptionsNavigateBackFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/FeedOptionsBack.kt:23` | `class(Lcom/reddit/screens/feedoptions/SubredditFeedOptionsBottomSheetScreen$sheetHeaderLeading$1$1$1;)`, `name(invoke)`; returns `V` |
| `FeedOptionsViewModelGetterFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/FeedOptionsBack.kt:29` | `class(Lcom/reddit/screens/feedoptions/SubredditFeedOptionsBottomSheetScreen;)`; returns `Lcom/reddit/screens/feedoptions/SubredditFeedOptionsBottomSheetViewModel;` |
| `FeedOptionsBack#inline1` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/FeedOptionsBack.kt:94` | returns `Z` |
| `menuCtorMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/FeedOptionsPatch.kt:144` | `name(<init>)` |
| `groupCtorMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/FeedOptionsPatch.kt:157` | `name(<init>)` |
| `itemCtorMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/FeedOptionsPatch.kt:169` | `name(<init>)` |
| `HistoryClearFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:8` | `class(Lcom/reddit/feeds/impl/data/RedditRecentPostHistory$clear$2;)`, `name(invokeSuspend)`, `string("news_returned_post_ids_v1")`, `call(java.util.AbstractCollection.clear)`, `call(com.reddit.session.Session.isIncognito)` |
| `SearchPostsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:18` | `name(name)`, `string("SearchPosts")`; returns `Ljava/lang/String;` |
| `SearchCommentsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:25` | `name(name)`, `string("SearchComments")`; returns `Ljava/lang/String;` |
| `SavedCommentMetadataRowFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:43` | `string("saved_comment_metadata_row")`; returns `V` |
| `SavedCommentSectionFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:56` | `string("saved_comment_section_layout")` |
| `CreditBarFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:64` | `string("Credit Bar")`; returns `V` |
| `FeedCreditBarWrapperFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:83` | `field(Lcom/reddit/feeds/impl/ui/converters/FeedCreditBarSurface;:Profile)`, `field(Lcom/reddit/ui/compose/ds/CreditBarActionPlacement;:Trailing)`; returns `V` |
| `CreditBarModerationTintFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:93` | returns `J` |
| `FeedOptionsViewModelInitFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:100` | `class(Lcom/reddit/screens/feedoptions/SubredditFeedOptionsBottomSheetViewModel;)`, `name(<init>)`; returns `V` |
| `FeedTapFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:111` | `field(Lcom/reddit/screens/feedoptions/SubredditFeedOptionsBottomSheetViewModel;)`, `field(Lcom/reddit/listing/model/sort/SortType;:BEST)`, `field(Lcom/reddit/listing/model/sort/SortType;:HOT)`, `field(Lcom/reddit/listing/model/sort/SortType;:NEW)`, `field(Lcom/reddit/listing/common/ListingViewMode;:CARD)`; returns `Ljava/lang/Object;` |
| `MetadataCellMapperFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:130` | `field(Lcom/reddit/feeds/model/PostMetadataModActionIndicator;:PINNED)`, `field(Lcom/reddit/feeds/model/PostMetadataModActionIndicator;:LOCKED)`, `field(Lcom/reddit/feeds/model/PostMetadataModActionIndicator;:REMOVED)` |
| `HeaderStateToStringFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/JoinButtons.kt:23` | `name(toString)`, `string("SubredditHeaderState(displayName=")`, `string(", showJoinButton=")`; returns `Ljava/lang/String;` |
| `JoinButtonStateFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/JoinButtons.kt:31` | `class(Lcom/reddit/subscriptions/state/SubscriptionViewModel$viewState$1$1$1;)`, `name(invokeSuspend)`, `call(kotlin.jvm.internal.Intrinsics.areEqual)`, `field(Lcom/reddit/subscriptions/JoinButtonState;:GONE)` |
| `constructor` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/JoinButtons.kt:66` | `name(<init>)` |
| `CommunityRouteFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ProfileCommunityRoute.kt:13` | returns `V` |
| `getLinkId` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/RecoveryBadges.kt:218` | `name(getLinkId)`; returns `Ljava/lang/String;` |
| `constructors` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/RecoveryIndicators.kt:27` | `name(<init>)`, `field(Ljava/util/List;)` |

### Hooks & extension bridges (from Kotlin)

| Fingerprint | Source | Extension calls |
|---|---|---|
| `HistoryClearFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/RecoveryPatch.kt:35` | `SignedOutEntry.historyCleared(Ljava/lang/Object;)V` |
<!-- code-ref:end -->
