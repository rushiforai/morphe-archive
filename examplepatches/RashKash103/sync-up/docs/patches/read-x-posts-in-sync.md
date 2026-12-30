---
patch: Read X posts in Sync
capture:
  x-thread:
    settings: {sync_up_x: true}
    files: {sync_up_servers: {sync_up_x_instance: "https://mirror.example"}}
    open: https://x.com/sample_skywatch/status/1800000000000000001
    crop: [0, 0, 1, 0.79]
    wait: 8
pictures:
  - {shot: x-thread.webp, caption: "A post on X read as a thread, its replies under it"}
settings:
  - key: sync_up_x
    where: Settings > Link handling
  - screen: X mirror
    where: Settings > Link handling > X mirror (Experimental)
---

Opens an X post as a thread, with its words, its pictures or video, and the replies under it,
read from a [Shitter](https://codeberg.org/shitter/shitter) instance you host yourself.
Experimental.

## What it changes

- **A post reads like a Reddit thread.** The author's handle stands in for the subreddit, and
  tapping it opens their mirrored feed.
- **The first paragraph is the title** and the rest is the body. A post on X has no title, and
  this way nothing is said twice.
- **Links stay tappable.** Mentions, hashtags, and addresses point at X, never at your server,
  and an account named in a post opens its mirrored feed in Sync.
- **Threads and conversations keep their shape.** Where the author carried a post on, their
  continuations read as answers to it, the replies keep the conversations X gave them, and a quoted post is shown.
- **Media is drawn as on Reddit.** Several pictures open as a gallery, and a gif or a picture in
  a reply is drawn where it stands.
- **Polls are drawn** with their options and shares, the way a Reddit poll is, where
  [Show polls](#show-polls) is applied and on.
- **Likes have a heart**, not Reddit's arrows, and a post pinned to the top of an account's page
  is badged the way a pinned Reddit post is.
- **Refusals are named.** Where X refuses a post, for a suspended or deleted account, the page
  says which.
- **Nothing is asked of X directly.** Pictures and video come through your own instance, and
  nothing is fetched until an address is set.
- **Sharing or copying hands out the post's address on X**, never one naming your server.
- **Read only.** A mirrored post cannot be voted on or replied to.

### Setting it up

- **Turn on *X posts*** under Settings > Link handling, among Sync's own switches for which links
  it opens itself.
- **Give the instance's address** on *X mirror*, with a username and password or a client
  certificate where it asks for one, then run *Try it*, which asks the instance whether it is
  there and says what came back.

<!-- settings -->

## Limits

- **The instance needs a real X account.** Shitter is a Nitter fork, and X removed guest access
  in 2024. X has been known to ban accounts used this way, so do not use one you care about.
- **You have to run your own instance.**
- **The address, password, and certificate are kept out of backups.** A restored copy says at
  the top of the settings which of them has to be given again.
