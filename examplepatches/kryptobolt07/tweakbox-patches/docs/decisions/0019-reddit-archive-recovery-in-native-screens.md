# 0019. Recover hidden and deleted Reddit content by filling Reddit's own replies

- **Status:** `accepted`
- **Date:** `2026-12-15`
- **Scope:** `reddit`
- **Summary:** Use Reddit’s own screens for recovered content. Try signed-out Reddit reads first. Allow Arctic Shift lookups only with explicit consent.
- **Related:** [ADR 0003](0003-reddit-tweaks-is-a-behaviour-reference.md), [ADR 0013](0013-reddit-signed-out-api-path.md), [ADR 0018](0018-reddit-settings-home.md), [Restore Deleted Content](../specs/reddit-restore-deleted/README.md), [Signed-Out View](../specs/reddit-signed-out-view.md)

## Context

Reddit Tweaks shows deleted comments in threads, profile activity that Reddit hides, deleted and suspended accounts, and banned or private communities. It uses Reddit's signed-out view for content hidden from the reader's account (for example by an author who blocked them) and the public Arctic Shift archive for everything Reddit no longer serves. The user asked for all of these in the Android app, "routed like native app components, just like mature posts signed out", treating the extension as a rough reference only.

The Signed-Out View already proved the approach on Android: an OkHttp interceptor between Reddit's auth and its transport swaps a withheld reply for the public one, and Reddit's own Post Detail draws it. A drawn-from-scratch overlay was tried there first and abandoned as non-native.

## Options

### A. Our own screens or overlays for recovered content

Full control over layout, but every post card, comment row, markdown body, media view and action would have to be rebuilt, and none of it would look or behave like Reddit. Already rejected once (Signed-Out View, dead end "Hand-rolled Java ListView overlay").

### B. Fill Reddit's own replies

Read Reddit's reply for a thread, profile or community. Where it holds a placeholder (deleted text, a missing author, a hidden tab, an unavailable account or community), look the items up and write the recovered fields into the same reply before Reddit parses it. Reddit's own screens, rows, markdown, media, navigation and Back then apply unchanged.

### C. Open a web view of an archive site

Cheapest, but it leaves the app, has no Reddit theme and no Reddit actions.

## Decision

Option B, in this order of sources:

1. **Reddit signed out** ([ADR 0013](0013-reddit-signed-out-api-path.md)). Content hidden only from this account (blocked authors, age-gated items, hidden profile activity that search still serves) comes from Reddit itself with an anonymous token. Nothing leaves Reddit.
2. **Arctic Shift** (`https://arctic-shift.photon-reddit.com/api/`), only when *Use the archive* is on, for content Reddit no longer serves: deleted or removed text, deleted authors, deleted and suspended accounts, banned and private communities.

### Rules for the archive

- **Off by default.** No archive request is made until the user turns on *Use the archive* in Extra features. Each recovery surface (threads, profiles, communities) has its own switch under it.
- **What is sent:** item ids, a username or a community name, and paging cursors. Never Reddit credentials, the reader's account name, device ids or cookies. Requests carry a generic client name.
- **Limits:** at most 100 ids per lookup, one request in flight per screen, a 12 s timeout, and Arctic Shift's rate-limit headers and HTTP 429 honoured with a cooldown (60 s when it names none). A failed or slow lookup leaves Reddit's own placeholder.
- **Marked as recovered:** every recovered body or author is labelled as coming from the archive, so it is never mistaken for live content.
- **Not recovered:** content Reddit removed for legal reasons or on the author's request to erase it, where Reddit's reply says so (to confirm per reply type). Votes, replies, awards and joins stay with Reddit: a recovered item that Reddit no longer has is read-only.
- **Storage:** recovered records live in memory for the session only, per account, and are dropped on account switch.

## Profile search update · 2026-12-16

Leave the profile magnifier and navigator untouched. Reddit handles the query, ranking, tabs and Back. For live hidden, curated, or viewer-blocked profiles (`Posts`, `Media`, and `Comments`), replay a cloned `DynamicSearch` request unscoped (`author_names` removed, `author:"<name>"` prepended to `query`, signed-in auth for curated profiles or anonymous signed-out auth when viewer-blocked), splice the exact-author results and pane-prefixed `tbx_ds:` cursor into the original scoped shell, and merge opted-in archive records as described in the search merge update below. Unavailable/deleted accounts and archived communities use archive records directly. Never send search terms to Arctic Shift or leak `tbx_ds:` cursors to scoped Reddit search. Keep ordinary global searches and unsupported layouts intact.

## Search merge update

Added 2026-12-17. Replaces "supplement the final page" above. A scoped profile or archived-community search pages Reddit's results and the archive together, with no overall cap:

- **Two sources, one cursor.** Each page continues Reddit's search and the archive scan from where they stopped. The page goes out under a local `tbx_sm:` cursor naming a stored snapshot of both positions. It never reaches Reddit. A retry of the same cursor replays the same snapshot, so a failed page neither skips nor repeats rows. Search ends only when both sources are exhausted.
- **One row per fullname.** Reddit's copy wins over the archive's.
- **Order follows the chosen sort.**
  - *New:* an exact merge by creation time. A row is held until the slower source has read past it.
  - *Top* and *Most comments:* ranked among the rows read so far, using Reddit's live numbers where Reddit has the item. A later archive page can hold a higher-ranked item than one already shown. That is the accepted limit: ranking the whole archive first would read it all before the first page.
  - *Relevance*, *Hot* and *Best:* Reddit's rows in Reddit's order, then archive matches newest first, paged without a cap.
- **Time range** applies to both sources.
- **Terms stay on the device.** The archive is read by author or community and time only, and the term is matched locally, so a rare term in a large community can take many reads. A page reads for about 6.5 s, or up to 15 s while it has nothing to show. A page that finds nothing in that time fails with Reddit's own retry. Its progress is kept under the same cursor, so the retry continues the scan instead of starting over, and an empty page never ends the results early.

## Consequences

- Each surface needs the reply's operation name and field paths, found in the app and pinned per Reddit version. A Reddit schema change disables only that surface: the interceptor leaves a reply it cannot read untouched.
- Synthesizing whole feed items (profiles and communities Reddit no longer serves) needs every non-null field Reddit's parser requires. Those surfaces ship after the thread surface, which only changes fields of items Reddit already sent.
- The signed-out token client from the Signed-Out View is shared by every surface.
- Arctic Shift is a third-party service run by volunteers. If it goes away, the archive switch says so and the signed-out source keeps working.
