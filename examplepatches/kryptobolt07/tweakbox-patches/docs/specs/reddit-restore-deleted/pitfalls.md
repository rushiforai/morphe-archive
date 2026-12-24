# Reddit — Restore Deleted Content — Dead ends

- **Parent:** [README](README.md)
- **Updated:** `2026-12-23`
- **Summary:** Rejected approaches and version-specific constraints.

## Dead ends

- @v2026.49.0 A menu that renders can still fail when Reddit hashes the submenu's icon callbacks. Exercise equality and hashing as well as opening every choice. A native sort refresh also ignores an unchanged value. Verify the returned rows after consecutive changes.
- @v2026.49.0 Treating archive history as an empty-profile fallback missed comments when another source had rows. An HTTP 200 can contain an error component or a null feed connection. Inspect rows, scope and pagination before declaring success.

- @v2026.49.0 Matching a recovered header cell to Reddit's field for field did not fix the header tap error. Reddit's tap handler (`RedditGetCachedLink`) reads the post from its link cache before navigating and toasts "Sorry, please try again later" when it is missing. `PostsByIds` answers a deleted post with a bare `DeletedProfilePost`/`DeletedSubredditPost`, not null, so only filling nulls left those cards out of the cache.
- @v2026.49.0 Giving a recovered account's `profileInfo` the account's own id made every suspended or deleted profile fail with "Looks like Reddit is having some trouble". Apollo's cache stores objects by id, so the Profile merged into the Redditor record and the screen read back a `Profile`. Give built objects ids of their own.
- @v2026.49.0 Reddit's `communityStatus` row needs an emoji whose `name` and `url` are both non-null; a text-only status fails the whole community header ("Couldn't load"). Use the description slot instead.
- @v2026.49.0 Reddit search (`author:name`) returns nothing for a suspended account to other viewers, so the archive is the only source there. Reddit search still serves hidden and blocked profiles.
- @v2026.49.0 Calling `oauth.reddit.com/api/info` with headers cloned from a `gql-fed.reddit.com` request returns HTTP 403; use Reddit's native GraphQL `GetSubredditListByIds` on `gql-fed.reddit.com` instead.
- @v2026.49.0 Putting `Spacer(Modifier.weight(1f, true))` in `saved_comment_metadata_row` collides with the subreddit label's `weight(1f, false)`, dividing remaining width 50/50 and floating the icon at ~80% width; place the 14 dp icon 8 dp after the score instead.
- @v2026.49.0 Calling Arctic Shift `subreddits/ids` before `subreddits/search` stalled ~4 s on HTTP 422 timeouts and skipped `subreddits/search`; query `subreddits/search` first.
- @v2026.49.0 Profile-scoped `DynamicSearch` requests send `author_names` with Reddit's `u_` user-subreddit prefix (e.g. `u_<name>`) and send `pane = "unknown"` on initial search entry before a tab is tapped; normalize `u_`/`u/` prefixes and resolve `"unknown"` from `appliedState.pane` (carrying the resolved pane in `tbx_ds:<pane>:<cursor>` for continuations).
- @v2026.49.0 Reddit's `DynamicSearch` paging stops at a page with no rows, even when `hasNextPage` is true. A merged search page that has found nothing yet keeps reading, then fails into Reddit's retry with its progress kept under the same cursor.
- @v2026.49.0 Replacing an empty `SearchScopeSwitcher` page in `DynamicSearch` without clearing `pageInfo.hasNextPage` caused Reddit to keep requesting empty follow-up pages and duplicate injected cards; conversely, suppressing fresh page-1 (`hasPreviousPage: false`) replies by bare `queryID` stalled sort/range/tab switches that reuse the same `queryID`. Clear `hasNextPage`, scope `searchId` to `(pane, queryID, sort, range, query)`, and only suppress follow-up pages (`hasPreviousPage: true`).
- @v2026.49.0 Treating every cursor as a populated page left a spinner when the profile response contained just the scope switcher. Reddit followed it with an empty page. Distinguish navigation controls from actual list children.

- @v2026.49.0 Clearing the private archive on the first session callback lost the disk cache at every restart. An archive timeout then left all three post-detail responses empty. Keep the same account's data across startup.
- @v2026.49.0 Home leaves out posts intentionally. Filling its missing IDs delayed whole feed batches and could restore hidden posts. Keep `HomeFeedPostsByIds` out of the archive router.

- @v2026.49.0 Replacing every search with a signed-out read lost normal search identity and did unnecessary work. Limit public author reads to scoped activity and missing profile feeds. A banner can occupy the only row of a hidden Posts feed.
- @v2026.49.0 Reddit's `childCount` counts only the comments it returns, so it never reveals replies it left out. Finding them needs the archive's own list. Asking the archive per parent costs about 1.3 s each and rarely finds anything, and Arctic Shift times out (HTTP 422) on whole-thread pages of 12k-comment posts. So whole threads are read only for posts of up to 1,000 comments.
- @v2026.49.0 A deleted comment may lack an ID. Taking the first comment at a matching timestamp can name the wrong person. Require a unique parent and timestamp within the post or keep the placeholder.
- @v2026.49.0 Calling `okio.Buffer` or `ResponseBody.source()` directly from extension code throws `NoClassDefFoundError` / `NoSuchMethodError` because R8 obfuscates Okio in the target APK. Always use `TweakboxNetwork.requestBytes(RequestBody)` and `ResponseBody.byteStream()`.
- @v2026.49.0 `Instant.parse` rejects Reddit's `+0000` (no colon) ISO offsets, silently dropping all `SearchPosts`/`SearchComments` rows. Always parse via `ThreadRecovery.epochSeconds`.
- @v2026.49.0 Overriding the profile search click with a standalone `ProfileActivity` dialog feels non-native; project recovered/archived content directly into Reddit's native Search responses instead.
- @v2026.49.0 Hijacking `CreditBarModerationStatus.Blocked` without suppressing the text label renders the word `"Blocked"` beside the icon; use icon-only rendering (forcing the `showLabel` flag off or drawing the icon directly).
- @v2026.50.0 Letting a row with an unknown community through a community filter shows wrong communities: the card finds the name later from the comment's link. Find it before filtering (`CommentCommunities`).
- @v2026.50.0 A map with weak view keys still leaks when its value refers to the view. Keep such state on the view (`SettingsToggle`).
