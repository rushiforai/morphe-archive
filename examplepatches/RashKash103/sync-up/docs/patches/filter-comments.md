---
patch: Filter comments
settings:
  - key: sync_up_filter_comment_help
    where: Settings > Filters
  - key: sync_up_filter_comment_words_row
    where: Settings > Filters
  - key: sync_up_filter_comment_users_row
    where: Settings > Filters
  - key: sync_up_filter_comment_lowest
    where: Settings > Filters
  - key: sync_up_filter_comment_highest
    where: Settings > Filters
  - key: sync_up_filter_comment_mode
    where: Settings > Filters
notes:
  sync_up_filter_comment_users_row: >-
    Unlike blocking, nobody is told and nothing changes on Reddit, and their posts still show.
  sync_up_filter_comment_lowest: >-
    *Another number…* at the end of the list takes a limit of your own. A comment whose score
    Reddit is still hiding is never filtered by score.
  sync_up_filter_comment_highest: >-
    *Another number…* at the end of the list takes a limit of your own.
compare:
  sync_up_filter_comment_mode:
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/"
    settings: {sync_up_filter_comment_words: [wallpaper]}
    crop: [0, 0.53, 1, 0.9]
---
Adds comment filters to Sync's Filters screen: by words, by who wrote them, and by score, with
a filtered comment shown as *[filtered]* or left out of the thread.

## What it changes

- **Comment filters, beside Sync's post filters.** Sync could filter posts and block a user,
  but had nothing for comments short of blocking somebody. *Comment filters* adds keyword and
  user lists of the same kind as Sync's own, and a low and a high score limit, both off until
  set.
- **Two ways to show a filtered comment.** Either as Sync draws a comment its own user filter
  caught, with the author, *[filtered]* under it, and the replies in place, or left out of the
  thread along with its replies.
- **`regex:` and `r/name:` in keywords.** A keyword, for comments and for Sync's own post
  keyword filter alike, may start with `regex:` to be read as a regular expression, or with
  `r/name:` to apply in that subreddit alone. Both ignore case, as Sync's keywords do.
- **Your own comments are never filtered.**
- **Rules belong to the account.** Each signed-in account has its own, and they travel in a
  backup.
- **A help page with examples.** *How comment filters work*, at the top of the category, opens
  [the filtering guide](docs/help/filtering.md).

<!-- settings -->
