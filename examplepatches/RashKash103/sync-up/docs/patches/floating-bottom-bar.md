---
patch: Floating bottom bar
settings:
  - key: sync_up_bar_floating
    where: Settings > General
  - key: sync_up_bar_shape
    where: Settings > General
  - key: sync_up_bar_beside
    where: Settings > General
  - key: sync_up_bar_button
    where: Settings > General
  - key: sync_up_bar_button_rail
    where: Settings > General
  - key: sync_up_bar_button_rail_order
    where: Settings > General
  - key: sync_up_bar_glass
    where: Settings > General
  - key: sync_up_bar_size
    where: Settings > General
  - key: sync_up_bar_button_size
    where: Settings > General
compare:
  sync_up_bar_floating: {open: feed, crop: [0, 0.80, 1, 1]}
  sync_up_bar_shape:
    settings: {sync_up_bar_floating: true}
    open: feed
    crop: [0, 0.80, 1, 1]
  sync_up_bar_glass:
    settings: {sync_up_bar_floating: true}
    open: feed
    crop: [0, 0.80, 1, 1]
  sync_up_bar_size:
    # A bar with labels keeps its full height at every size, so the labels are taken off.
    settings: {sync_up_bar_floating: true, navigation_bottom_labels_new: false}
    open: feed
    crop: [0, 0.80, 1, 1]
  sync_up_bar_button:
    settings: {sync_up_bar_floating: true}
    open: feed
    crop: [0, 0.74, 1, 1]
  sync_up_bar_button_size:
    settings: {sync_up_bar_floating: true}
    open: feed
    crop: [0, 0.74, 1, 1]
  sync_up_bar_button_rail_order:
    # The floating button's actions, in the side bar on the unfolded screen.
    tablet: true
    settings: {sync_up_bar_floating: true, sync_up_bar_button_rail: true, main_fab_hide: false, main_fab_display: true, main_fab_action: "2", sync_up_fab_slot_1: "18", sync_up_fab_slot_2: "3", sync_up_fab_slot_3: "5"}
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0, 0, 0.16, 0.62]
    wait: 12
notes:
  sync_up_bar_button: >-
    *Beside the bar* is a round button 8dp from its end. *Joined to the bar* is one pill holding
    both, with the button a slightly raised disc at its end. *Above the bar* is a row of its own
    8dp above the bar's end, in the bar's height and shape.
  sync_up_bar_button_rail: >-
    On a foldable that is the unfolded screen. Turned off, the button stays in the feed.
  sync_up_bar_button_rail_order: >-
    *Same as the floating button* reads down the side bar as the button's stack reads on a phone,
    with the button's own action at the foot. *Reversed* turns the column over.
  sync_up_bar_glass: >-
    For the bar and the floating button, with or without the floating bar. Frosted is see-through
    on anything older than Android 17 QPR2. In the Glass style, how see-through they are follows
    Glass's opacity.
  sync_up_bar_size: >-
    The icons keep their size. A bar showing labels under its icons keeps its own height.
  sync_up_bar_button_size: >-
    Joined to the bar, the button never outgrows the bar holding it.
---

Draws the bottom bar as a rounded bar floating a little above the bottom of the screen, with the
feed running on behind it, and can put see-through or frosted glass behind the bar and the
floating button. Off until turned on, under a *Bar style* category in *Settings > General*.

## What it changes

### The floating bar

- **Floats over the feed.** A rounded bar in the bar's own color, with a soft shadow. Posts show
  around it and behind the gesture handle, and a tap beside it reaches the post underneath.
- **Hides as Sync's does.** It goes as the feed scrolls down and comes back as it scrolls up.
- **Pill or rounded.** Fully round ends, or softer corners.
- **Sized for wide screens.** It stops growing and sits in the middle.
- **The side bar floats too.** In tablet mode the rail is a pill rounded at both ends, in from
  the edges and only as tall as what it holds, with the panes moved over to make room. Sync's
  *Navigation rail item position* (*Settings > Tablet*) moves it to the top, middle, or foot.

### The floating button

- **Part of the bar.** Sync's floating button is made as tall as the bar and drawn in its color,
  icon color, glass, and shadow, so the two read as one set, in every style and on every screen,
  the inbox included. It goes away and comes back with the bar.
- **Beside, joined, or above.** Beside the bar, the bar gives the button room while it shows and
  grows into it while Sync hides it, and any extra actions rise from it in the same glass. Joined,
  the extra actions sit in a row inside the same pill. Above, they lie beside the button.
- **At the top of the side bar** in tablet mode, under the avatar, with any extra actions in the
  same rounded column below it, filled in the color of the chosen button's pill.

### Glass behind the bar

- **Solid, see-through, or frosted**, for the bar and the button, whether or not the bar floats.
- **Every row takes effect as it is chosen**, without restarting the app.

<!-- settings -->

## Limits

- **Frosted needs Android 17 QPR2.** On anything older it is see-through without the blur.
- **The Expressive style holds the bar's shape.** While Expressive is chosen the bar is a pill and
  that row is locked, unless its locks are turned off on its page.
