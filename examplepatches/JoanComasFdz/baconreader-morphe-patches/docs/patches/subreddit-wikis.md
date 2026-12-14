<!-- SPDX-FileCopyrightText: 2026 JoanComasFdz -->
<!-- SPDX-License-Identifier: GPL-3.0-only -->
<!-- scenarios: SubredditWikisTests -->

# Subreddit wikis

A subreddit's wiki opens from its sidebar and from the post list's menu, and "Find in page" finds a text in it.

- A subreddit's sidebar gets "WIKI", under "MODERATORS".
- The post list's "More options" menu gets "View Wiki", after "View Sidebar". It's greyed out on Front Page, All,
  Popular, Friends and multireddits, which have no wiki.
- Both open the subreddit's wiki on Reddit's website, in BaconReader's browser, as links to a wiki already did. Reddit
  shows it without a login: "PAGE SECTIONS" lists its headings.
- Reddit's "View in Reddit App" bar, which Reddit's website shows at the bottom of a wiki when you're logged in to it,
  is closed.
- In the wiki, links to other wiki pages stay in the browser. Other links open as they do in a comment: a Reddit link
  in BaconReader (a subreddit's post list, a post or a user), and another site in a browser screen of its own, whose
  "Open in Browser" opens it in your browser or its app, such as YouTube.
- On a wiki page, the browser's "More options" menu gets "Find in page". It opens a bar under the toolbar: type a
  text, and the page highlights its matches and the bar shows which match is on screen, such as "1/3". "Previous
  match" and "Next match" jump between them; "Close search", or Back, closes the bar.

No settings.

**Limits**:
- The wiki is Reddit's website, with its own header and "Open App" button. The first time, Reddit asks about cookies.
- Reddit's apps API serves wikis only to a login that BaconReader's doesn't have, and Reddit's website has no list of
  a wiki's pages: open them from the wiki's links.
- A subreddit without a wiki shows Reddit's page that its "index" does not exist.
