# Reddit — New-Comment Tracking

- **Status:** `brief`
- **Updated:** `2026-12-09`
- **App:** `com.reddit.frontpage`
- **Summary:** Highlight comments posted since your last visit to a thread and show `+N new` badges on visited feed cards, stored locally per account.
- **Reference:** Reddit Tweaks K1 New-comment tracking
- **Patch(es):** not started
- **Compatibility:** not pinned yet

## Brief

- **First slice:** Record a visit when a thread opens (per account/post), highlight comments newer than the previous visit, and show `+N new` on feed cards (current count minus last-visit count; hidden if unopened or 0).
- **Then:** Previous/next new-comment buttons, cutoff picker (last 15 visits / default 5 / time window / Mark all read), `+N new` on collapsed replies, optional visited-post feed styling.
- **Later:** New-only filter expanding "more comments" in batches of up to 5 until the first new comment.
- **Reference facts:** Zero network requests; own replies count as seen without moving visit time; keep up to 2,000 posts/account with configurable retention (uses shared S2 store).
- **App & Morphe:** Reddit has a Premium-only "Highlight new comments" (`premium_bundle_highlight_new_comments_*`). Build our own local version; never unlock the Premium perk. Morphe has nothing.
- **Open:** Confirm comment-row and feed-card hooks, and confirm Premium gating on device (`T-010`).
