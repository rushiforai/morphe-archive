# Filtering comments and posts

Sync Up adds comment filters to Sync's own **Settings → Filters** screen, and teaches Sync's post
keyword filter two new tricks. Nothing is filtered until you add a rule or set a score limit.

## Comment keyword filters

Each entry in the list is one rule. A comment is filtered when any rule matches it.

- **A word or a phrase** matches anywhere in the comment, ignoring upper and lower case. `spoiler`
  filters "Spoilers ahead" and "no SPOILER please".
- **`regex:`** at the start makes the rest a regular expression, also ignoring case.
  `regex:^(first|this)\W*$` filters comments that say only "first" or "this", whatever punctuation follows.
- **`r/name:`** at the start applies the rule in that subreddit only.
  `r/movies:ending` filters comments mentioning the ending in r/movies, and nowhere else.

The two can be combined, with the subreddit first: `r/nba:regex:\bref(s|ing)?\b`.

> [!TIP]
> A rule that matches more than you meant is easy to spot while filtered comments are shown as
> **[filtered]**: each one keeps its place and its author, so you can see where rules are
> catching comments.

## Comment user filters

Each entry is one account, written with or without `u/`, such as `u/AutoModerator`. Their comments
are filtered everywhere. Unlike blocking, they are not told, nothing changes on Reddit, and you
still see their posts.

## Score limits

**Filter comments with a low score** and **Filter comments with a high score** are both **Off**
to begin with, which means a comment's score is never a reason to filter it.

- Setting the low limit to **Below -5** filters every comment scored -6 or less.
- Setting the high limit to **Above 1,000** filters every comment scored over 1,000.
- **Another number…** at the end of either list asks for a number of your own, such as `-3`,
  and the row then says it, as **Below -3**.

A comment whose score Reddit is still hiding is never filtered by score.

## What a filtered comment looks like

**How a filtered comment is shown** decides between two things:

- **As [filtered] under its author.** The comment keeps its place and its replies, the way Sync's
  own user filter shows one.
- **Left out, with its replies.** The comment and everything under it is taken out of the
  thread.

Your own comments are never filtered.

## Post keyword filters

Sync's own **Keyword filters**, a few rows above, hide posts by words in their title. They accept
the same `regex:` and `r/name:` starts as the comment rules:

- `regex:^\[meta\]` hides posts whose title starts with "[Meta]".
- `r/pics:cat` hides posts with "cat" in the title in r/pics only.

> [!NOTE]
> Rules and limits belong to the account that is signed in, so each account has its own. They are
> included when you back up your settings.
