---
patch: Choose the post menu's rows
settings:
  - key: sync_up_post_menu_rows
    where: Settings > Post options
capture:
  post-menu:
    open: "https://www.reddit.com/r/SampleTrails/"
    then: ["input swipe 624 820 624 820 800"]
    crop: [0, 0.11, 1, 0.985]
  post-menu-editor:
    open: "sync-settings://8-sync_up_post_menu_rows"
    wait: 5
    then: ["tap: Choose what the post menu shows"]
    crop: [0, 0.17, 1, 0.985]
screens:
  sync_up_post_menu_rows:
    - {shot: post-menu-editor.webp, caption: Choosing the rows}
    - {shot: post-menu.webp, caption: The menu they make}
---

Lets you put the rows of a post's `⋮` menu in any order and leave any of them out.

## What it changes

- **Every row in one list.** *Settings > Posts > Post menu* opens the same sheet the bars use,
  listing every row of a post's menu. Drag a row by its handle, and turn it on or off with its
  switch.
- **This bundle's rows too.** The archive rows and *Report a Sync problem* are listed beside
  Sync's own.
- **A switch turned off by mistake is easy to undo.** A row switched off stays where it is,
  dimmed, until the sheet is saved and opened again, so it can be turned back on in its place.
  This holds in every list of buttons.
- **Dividers can go anywhere.** They are thin entries in the same list, starting where Sync draws
  its two. Add as many as you like with *Add a divider*, and take one out with its ×. Two let go
  side by side merge into one, and a divider with nothing shown after it is not drawn.

<!-- settings -->

## Limits

- **Sync still decides what applies.** A row Sync leaves out because it does not apply, such as
  *Edit* on someone else's post, stays out whatever is chosen.
