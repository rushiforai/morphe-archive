# Reddit - Show hidden profile activity (Experimental)

Targets `com.reddit.frontpage` **2026.52.0**. Include the official Reddit patches: the on/off switch
lives in their Morphe settings, and patching stops without changes if those are missing.

The switch is **Morphe > Feed > Show hidden profile activity** (Layout before Morphe Patches 2.6.0).
It is on by default and applies the next time a profile is opened.

Below it, **Say when a profile is hidden** (on by default) keeps Reddit's own "posts hidden" notice at
the top of the recovered list, so a hidden profile can still be told apart from a public one.

A profile owner can hide posts and comments from their profile page, but Reddit still returns them
from search (`author:"name"`). This is the method the Revealddit browser extension uses. When a
profile's Posts or Comments tab answers with the "keeps their posts hidden" banner, the patch runs
that search with the signed-in account and fills the same tab with native post cards and comment
rows, loading more as you scroll. No profile button and no third-party service are involved.

## Limits

- Reddit search stops after about 250 results per list. Test account: all 23 posts were returned,
  but about 224 of 592 comments.
- Removed content and some mature content may be missing.
- Hidden tabs are always newest first; the tab's sort options do not change them.
- Comment rows have no media preview and do not show your vote on the comment.
- A profile that hides only some communities shows Reddit's own partial list, with no search.

## Hooks

| Where | What |
| --- | --- |
| `profile.submittedpostsfeed.data.b.j(x1k, r7d)` | Starts with `RedditHiddenActivity.intercept` |
| `profile.submittedcommentsfeed.data.a.j(x1k, r7d)` | Starts with `RedditHiddenActivity.intercept` |
| `x26` (creates both loaders) | Hands over the component's lazy link mapper `l36.Ps` and search data source `l36.al` |
| Morphe `FeedPreferenceCategory` (or `LayoutPreferenceCategory`) | Shows the category and adds the switch |

The extension calls the native loader itself with its own continuation. A page holding the
`hg80` banner of a `*_VISITOR_*` type is replaced
(with the notice switch on, the banner element stays above the first page of results):

- Posts: `search.remote.a.o`, then `feeds.impl.data.mapper.link.b.a(links, CARD)`.
- Comments: `search.remote.a.m`, then one `laa`/`m280` element per comment.

Later pages use keys `santodan:<name>:<cursor>` and skip the native request. Any failure leaves
Reddit's banner (first page) or ends the list (later pages). Logcat tag: `SantoDanActivity`.

## Checks

`verifyRedditHiddenActivity` applies the hooks to the DEX in
`Skills/inspection-evidence/reddit-2026.52.0`, writes the result and rejects a second application.
The settings hook is checked against a stand-in category.

Tested on 2026-12-27 on a phone: hidden posts and comments appear. Also on an x86_64 emulator, signed in: a profile with hidden posts and comments
(post cards, comment rows, scrolling to the last page, opening a comment) and a public profile
(unchanged). Not tested on a device: the hidden-profile notice, the settings switches, signed out, rotation, pull to refresh.
