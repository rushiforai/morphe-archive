---
patch: Choose swipe actions in one sheet
settings:
  - key: sync_up_post_swipe_rows
    where: Settings > Post options
  - key: sync_up_comment_swipe_rows
    where: Settings > Comment options
capture:
  swipe-posts-editor:
    open: "sync-settings://8-sync_up_post_swipe_rows"
    wait: 5
    then: ["tap: Swipe actions for posts"]
    crop: [0, 0.17, 1, 0.985]
  swipe-comments-editor:
    open: "sync-settings://3-sync_up_comment_swipe_rows"
    wait: 5
    then: ["tap: Swipe actions for comments"]
    crop: [0, 0.17, 1, 0.985]
screens:
  sync_up_post_swipe_rows:
    - {shot: swipe-posts-editor.webp, caption: Swipe actions for posts}
  sync_up_comment_swipe_rows:
    - {shot: swipe-comments-editor.webp, caption: Swipe actions for comments}
---

Lets you choose, in one sheet and in order, the three actions a long swipe on a post or a
comment steps through, in place of Sync's three separate lists.

## What it changes

- **One row in place of three.** *Settings > Post options* and *Settings > Comment options* each have a single
  row, *Swipe actions for posts* or *for comments*, where Sync had three lists.
- **The same sheet as the bars.** It opens the sheet used to choose the bottom bar's buttons: the
  three actions in order, each chosen once, dragged into place by their handles.
- **Backups read as before.** It writes Sync's own three settings, so a backup is exactly what it
  was.

<!-- settings -->
