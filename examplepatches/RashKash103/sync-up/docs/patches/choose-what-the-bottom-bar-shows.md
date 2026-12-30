---
patch: Choose what the bottom bar shows
settings:
  - key: sync_up_nav_buttons
    where: Settings > General
  - key: sync_up_nav_rail
    where: Settings > General
notes:
  sync_up_nav_buttons: >-
    Up to five, drawn left to right in the order of the list. *Reset* puts Sync's own bar back.
  sync_up_nav_rail: >-
    The side bar holds seven. It starts as the bottom bar's buttons with Settings after them, as
    Sync draws it.
capture:
  nav-bar-with-saved:
    open: "sync-settings://5-sync_up_nav_buttons"
    wait: 5
    then: ["tap: Bottom bar buttons", "tap: Saved", "tap: Done", "am start -f 0x10008000 -a android.intent.action.VIEW -d https://www.reddit.com/r/SampleTrails/ -n com.laurencedawson.reddit_sync.docs/com.laurencedawson.reddit_sync.ui.activities.IntentActivity", "sleep 8"]
    crop: [0, 0.85, 1, 1]
  nav-editor:
    open: "sync-settings://5-sync_up_nav_buttons"
    wait: 5
    then: ["tap: Bottom bar buttons"]
    crop: [0, 0.17, 1, 0.985]
screens:
  sync_up_nav_buttons:
    - {shot: nav-editor.webp, caption: "Choosing the bar's buttons"}
    - {shot: nav-bar-with-saved.webp, caption: "The bar with Saved beside Sync's own tabs"}
---

Lets the bottom bar, and the side bar in tablet mode, show any of Sync's own tabs and actions, in
any order. It replaces Sync's single *Show actions* switch, which was kept in Experimental.

## What it changes

### The bottom bar

- **Anything a button can be.** Sync's own tabs (Posts, Actions, Explore, and Inbox), then every
  action from Sync's actions sheet, such as Saved, Search, Submit, Profile, and Settings, each
  under the name and icon Sync gives it there.
- **Four actions of this bundle's own.** *Report a Sync problem*; *Sort posts*, which opens the
  sort of the feed in front as its toolbar's sort button does; and *More actions* and *Hide
  read*, which Sync only ever offered on its floating button.
- **Chosen and ordered in one sheet.** Turn up to five on with their switches and drag them into
  order by their handles.

### The side bar

- **Three ways to fill it**: the same as the bottom bar, the bottom bar's and more after them, or
  a list of its own.
- **Settings belongs here.** Sync's own Settings button is only ever the side bar's, so it is
  chosen here. The *Settings* action can go on either bar like any other.

### Everything else

- **Sync's *Show actions* follows the list.** The switch is hidden where it stood and is on
  exactly when the bottom bar shows Actions.
- **The unread count follows the inbox.** Wherever the inbox is, as its own tab or as the Inbox
  action on another button, that is where the badge is drawn.
- **Upgrading keeps what you had.** The lists are first made from the older per-button rows, so
  the bar looks the same after updating.
- **Backups go both ways.** The older settings are still written, worked out from the lists, so a
  backup restored into an older version shows the same buttons, and an older backup restored into
  this one is read as it was meant.
- **No restart needed.** A change takes effect as it is made.

<!-- settings -->

## Limits

- **The app keeps the last word on its own tabs.** Sync's tabs can never be put on a bar the app
  left them off, so Inbox stays away while nobody is signed in. An action is drawn either way.
- **A bar is never empty.** A list with nothing that can be drawn leaves the first of the app's
  own buttons. *Use bottom navigation* is what takes the bar away.
- **The selected pill can start on the wrong button.** Replacing the first button can leave the
  selected marker on the replacement at startup, until another destination is tapped.
