---
patch: More actions on the floating button
settings:
  - key: sync_up_fab_buttons
    where: Settings > General
  - key: sync_up_fab_orientation
    where: Settings > General
  - key: sync_up_fab_separators
    where: Settings > General
notes:
  sync_up_fab_buttons: >-
    Replaces Sync's *Show FAB* and *Main action*. The first action on the list is what the button
    does when tapped; the rest stand beside it, nearest first. Turn everything off and there is
    no floating button.
compare:
  sync_up_fab_orientation:
    open: "https://www.reddit.com/r/SampleTrails/"
    settings: {main_fab_hide: false, main_fab_display: true, main_fab_action: "2", sync_up_fab_slot_1: "18", sync_up_fab_slot_2: "3", sync_up_fab_slot_3: "5"}
    crop: [0.3, 0.55, 1, 0.88]
    wait: 12
  sync_up_fab_separators:
    open: "https://www.reddit.com/r/SampleTrails/"
    settings: {main_fab_hide: false, main_fab_display: true, main_fab_action: "2", sync_up_fab_slot_1: "18", sync_up_fab_slot_2: "3", sync_up_fab_slot_3: "5"}
    crop: [0.3, 0.55, 1, 0.88]
    wait: 12
capture:
  fab-editor:
    open: "sync-settings://5-sync_up_fab_buttons"
    wait: 5
    then: ["tap: Floating button actions"]
    crop: [0, 0.17, 1, 0.985]
screens:
  sync_up_fab_buttons:
    - {shot: fab-editor.webp, caption: Choosing the actions}
---
Puts up to five more of Sync's own actions beside the feed's floating button, so the things you
use most are one tap away rather than behind the *More actions* sheet.

## What it changes

- **Six actions in all.** The button's own action plus up to five more, chosen from the two
  dozen Sync's *More actions* sheet already offers, or *Sort posts*.
- **One list for all of it.** Turn each action on or off with its switch and drag them into
  order by their handles. The list says where each end lands, on the phone and on the side bar
  where the button is in it.
- **Sync's own *More actions* and *Hide read* are offered like any other**, beside the button or
  as it, and on the bottom bar too.
- **Nothing new is added to the app.** Each action is one of Sync's own, carried out the way
  Sync carries it out.
- **It moves with Sync's button.** The actions are laid over the button rather than replacing
  it, so they slide and fade away with the feed as the button does.
- **Never drawn across the bottom bar.** Sync briefly moves its button down into the bar on a
  refresh, a jump to the top, or a pull to refresh. The actions stay put until the bar has
  really gone.
- **Not stranded by the keyboard.** A soft keyboard moves Sync's button most of the way up the
  screen; the actions stay where they are.
- **A button set never to hide is shown.** With *Autohide FAB* off, Sync never shows its button
  at all; it is shown now.
- **Backups go both ways.** Sync's own two settings are still written, and an older version
  reads the first three extras. A backup from an older version restores its three and empties
  the other two.

<!-- settings -->

## Limits

- **Five extras at most**, beside the button's own action.
