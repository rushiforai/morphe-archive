---
patch: Read Instagram posts in Sync
capture:
  instagram-thread:
    settings: {sync_up_instagram: true}
    files: {sync_up_servers: {sync_up_instagram_instance: "https://kitty.example"}}
    open: https://www.instagram.com/p/SAMPLEPOST1/
    crop: [0, 0, 1, 0.75]
    wait: 8
pictures:
  - {shot: instagram-thread.webp, caption: "An Instagram post read as a thread, its comments under it"}
settings:
  - key: sync_up_instagram
    where: Settings > Link handling
  - screen: Instagram mirror
    where: Settings > Link handling > Instagram mirror (Experimental)
---

Opens an Instagram post as a thread, with its caption, its pictures, and its comments, read from
a [Kittygram](https://codeberg.org/irelephant/kittygram) instance you host yourself. Experimental.

## What it changes

- **A post reads like a Reddit thread.** The author's handle stands in for the subreddit, and
  tapping it shows their other posts.
- **Several pictures open as a gallery.**
- **An account named in a caption opens in Sync**, as that account's mirrored feed, rather than
  in a browser.
- **Nothing is asked of Instagram or Meta directly.** Pictures and video come through your own
  instance, and nothing is fetched until an address is set.
- **Sharing or copying hands out Instagram's own address**, never one naming your server.
- **Read only.** A mirrored post cannot be voted on or replied to, and is shown as archived.

### Setting it up

- **Turn on *Instagram posts*** under Settings > Link handling, among Sync's own switches for
  which links it opens itself.
- **Give the instance's address** on *Instagram mirror*, with a username and password or a client
  certificate where it asks for one. Setting a first address turns the switch on.
- **Your instance needs `ALLOW_JSON=true`.** It is off by default, and without it the instance
  serves its website but answers nothing this can read. Run *Try it* first: it asks the instance
  whether it is there and says what came back.

<!-- settings -->

## Limits

- **You have to run your own instance.** Public ones exist and are deliberately not offered: a
  public instance sees every post you open.
- **The address, password, and certificate are kept out of backups.** A restored copy says at
  the top of the settings which of them has to be given again.
- **Stories are not read.** A story link opens in a browser.
- **Fewer comments than the count may show.** Instagram's count includes replies, and the
  instance lists top-level comments only.
- **A feed row is thin.** Instagram gives a grid item no counts, so none are drawn, and its age
  is worked out from the post's id, which is close but not exact.
