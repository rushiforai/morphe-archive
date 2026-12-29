# Reddit: comments from users who blocked you

Patch **Reddit - Show comments from users who blocked you** targets `com.reddit.frontpage` **2026.52.0**.
It requires the official Morphe Reddit patches, because its switches live in their settings.

When someone blocks you, Reddit shows their comments as deleted. You stay signed in: the patch looks each
such comment up without your login and, if it is still there, fills in the author and text with a
**Blocked you** label next to the name. You still cannot reply to or otherwise interact with that user.

## Settings

Both are under **Morphe > Feed** (Layout before Morphe Patches 2.6.0) and are on by default.

| Switch | Effect |
|---|---|
| Show comments from users who blocked you | Turns the lookup on or off |
| Load hidden comments only when tapped | Shows a button instead of loading while the thread opens. Tapping it loads that one comment into a dialog, and a thread refresh shows it in place |

## How a comment is found

The server sends a blocked user's comment in one of two ways.

- **With its id** (`t1_`): it is read from the public embed page,
  `embed.reddit.com/r/x/comments/{post}/comment/{id}/`, which needs no login. `RedditEmbed` parses it.
- **Without an id**, which is the usual case: only the parent, the creation time and moderation data are
  sent, and Reddit's mapper makes up a random id. `RedditBrowser` loads the parent's page
  (`/comments/{post}/comment/{parent}/`, or the post page for a top-level comment) in a `WebView` that is
  never shown, follows the parent's `more-comments` link, and matches the reply by parent and creation
  second. A real browser is needed to get past the check in front of those pages.

A comment that is not visible when signed out either was really deleted or removed, and stays as it is.

The anonymous app token does not work for this: `oauth.reddit.com/api/info` answered 403 and
`gql-fed.reddit.com` 401.

## Hooks

| Target | Change |
|---|---|
| `GqlCommentToCommentDomainModelMapper.mapToDomainModels`, `mapToDomainModelsWithPostInfo` | `reveal(List)` before each return |
| `...Mapper.mapDeletedFragment` | `placeholder(Object)` before the return, to remember made-up ids |
| Comment link handler `comments/events/handler/y.a` | `open(event, context)` takes a tap on the button before it is opened as a link |

The button is a link to `https://morphe.invalid/blocked/{post}/{parent}/{created}`; `.invalid` is a reserved
domain. The extension sets the domain `Comment` fields by reflection.

Reddit's header can keep saying "Deleted" even with the author filled in, so the label chip also repeats
the name: `u/name · Blocked you`. The chip is hidden where the subreddit has author flair turned off.

## Limits

- Posts by a user who blocked you stay missing from feeds and search, and so does their profile. Use a
  signed-out window for those.
- A hidden comment whose parent is hidden too has no page to look on.
- A top-level comment is only found if it is in the post page's first load.
- When not waiting for a tap, at most 4 parents are loaded per list, and the thread waits for them (up to 20 s).
- The `WebView` shares the app's cookie jar. It gives up if the page reports a signed-in visitor, and stops
  if Reddit asks for a captcha.

Device log tag: `MorpheBlocked`.

## Verification

`.\build-local.ps1 :patches:verifyRedditBlockedComments` applies the hooks to the 2026.52.0 DEX, checks that a
second application is rejected, writes the result as DEX and checks the classes and fields that the extension
reaches by name.

Confirmed on a phone on 2026-12-28: hidden replies are matched, the tap button shows the right name and text,
and the comment is filled in after a refresh with the "Blocked you" label. Not tested on a device: signed out,
the captcha path and rotation.
