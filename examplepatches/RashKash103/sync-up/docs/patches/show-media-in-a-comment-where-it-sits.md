---
patch: Show media in a comment where it sits
settings:
  - key: sync_up_inline_comment_media
    where: Settings > Comment options
  - key: sync_up_inline_media_size
    where: Settings > Comment options
  - key: sync_up_inline_media_max_width
    where: Settings > Comment options
  - key: sync_up_inline_media_width
    where: Settings > Comment options
  - key: sync_up_inline_media_height
    where: Settings > Comment options
compare:
  sync_up_inline_comment_media:
    open: "https://www.reddit.com/r/HomeBakingLab/comments/smp002/_/c007/"
    crop: [0, 0.04, 1, 0.7]
    wait: 12
  sync_up_inline_media_size:
    settings: {sync_up_inline_comment_media: true}
    open: "https://www.reddit.com/r/HomeBakingLab/comments/smp002/_/c007/"
    crop: [0, 0.04, 1, 0.7]
    wait: 12
  sync_up_inline_media_max_width:
    settings: {sync_up_inline_comment_media: true, sync_up_inline_media_size: "0"}
    open: "https://www.reddit.com/r/HomeBakingLab/comments/smp002/_/c007/"
    crop: [0, 0.04, 1, 0.7]
    wait: 12
  sync_up_inline_media_width:
    settings: {sync_up_inline_comment_media: true, sync_up_inline_media_size: "1"}
    open: "https://www.reddit.com/r/HomeBakingLab/comments/smp002/_/c007/"
    crop: [0, 0.04, 1, 0.7]
    wait: 12
  sync_up_inline_media_height:
    settings: {sync_up_inline_comment_media: true, sync_up_inline_media_size: "2"}
    open: "https://www.reddit.com/r/HomeBakingLab/comments/smp002/_/c007/"
    crop: [0, 0.04, 1, 0.7]
    wait: 12
notes:
  sync_up_inline_media_size: >-
    *Its own size* draws a picture at the pixels it really has, so a small picture stays small.
    The two size rows that do not apply to the choice are faded.
---

Draws every picture and video linked in a comment inside the comment, as the picture itself,
where Sync drew only a few kinds and turned the rest into a chip naming where the link goes.
Off until it is turned on.

## What it changes

- **Everything Sync can draw is drawn**, not only addresses with one of five endings or from a
  handful of services.
- **The picture itself, in proportion the first time.** Sizes come from what Reddit sends with
  the comments, so a picture does not start as a card and jump once it has been measured.
- **A video is drawn as its first frame with a play mark.** Tapping it opens it, and it plays.
- **A caption is written under its picture**, in smaller type. A caption is the link's words,
  such as `[3D map](…)`. That includes the pictures Sync already draws in a post's text, whose
  captions it used to throw away.
- **Never wider than the comment.** On a tablet too, where Sync works a comment's width out from
  the whole screen even when the comments have only one pane of it.

<!-- settings -->

## Limits

- **What cannot be drawn is left as Sync drew it**, which is a card: a picture whose size is not
  known yet, or a video with no frame to take.
