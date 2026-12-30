---
patch: Customize the comment navigation bar
settings:
  - key: sync_up_comment_bar_order
    where: Settings > Comment options
  - key: sync_up_comment_bar_shape
    where: Settings > Comment options
  - key: sync_up_comment_bar_direction
    where: Settings > Comment options
  - key: sync_up_comment_bar_size
    where: Settings > Comment options
  - key: sync_up_comment_bar_colors
    where: Settings > Comment options
  - key: sync_up_comment_bar_separators
    where: Settings > Comment options
  - key: sync_up_comment_bar_entrance
    where: Settings > Comment options
compare:
  sync_up_comment_bar_shape:
    settings: {md2_comment_nav_bar: true}
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/"
    crop: [0, 0.62, 1, 0.98]
  sync_up_comment_bar_direction:
    settings: {md2_comment_nav_bar: true}
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/"
    crop: [0, 0.62, 1, 0.98]
  sync_up_comment_bar_size:
    settings: {md2_comment_nav_bar: true}
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/"
    crop: [0, 0.62, 1, 0.98]
  sync_up_comment_bar_colors:
    settings: {md2_comment_nav_bar: true}
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/"
    crop: [0, 0.62, 1, 0.98]
  sync_up_comment_bar_separators:
    # Separators are drawn between the buttons of one pill.
    settings: {md2_comment_nav_bar: true, sync_up_comment_bar_shape: pill}
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/"
    crop: [0, 0.62, 1, 0.98]
notes:
  sync_up_comment_bar_order: >-
    Top, Sort, and Refresh start off. *Reset* puts Sync's own buttons back.
  sync_up_comment_bar_size: >-
    *Larger* is as thick as the floating button's 64dp.
  sync_up_comment_bar_colors: >-
    *Follow the style* is the floating button's in Expressive, a pane of glass in Glass, and
    Sync's own in Stock.
  sync_up_comment_bar_entrance: >-
    *Grow from the floating button* opens it as a circle where the button stands and widens it
    into the bar, upwards for a column.
---

Adds a *Comment navigation bar* category for Sync's navigation bar along the foot of a thread:
which buttons it shows and in what order, its shape, direction, size, and colors, and how it
comes in. Left as they are, the bar is Sync's own.

## What it changes

- **Three more buttons.** Besides Sync's own (Collapse, Previous, Navigation mode, Next, and
  Reply): *Top* goes to the top of the thread, *Sort* opens the comment sort as the toolbar's sort
  button does, and *Refresh* loads the thread again.
- **Any order.** Turn each button on or off and drag them into order. The list says which way it
  reads for the bar as set: left to right for a row, top to bottom for a column.
- **One pill or separate pieces.** In one pill every button follows the order. As Sync's separate
  pieces, Collapse and Reply keep their own round pieces at the two ends, and the rest follow the
  order in the middle.
- **A row or a column.** Horizontal, as Sync draws it, or vertical.
- **Placed by the floating button.** Which side it stands at is still Sync's own *Navigation bar
  position*. A pill, or a column of pieces, is centered where the floating button would be, as
  far in from that side as from the foot.
- **Lines between the buttons** in one pill, like the ones the floating button's extra actions
  can have.
- **The bar comes in whole.** Sync grows each piece in from nothing as a thread opens, which in
  one pill reads as Reply popping on its own. The bar now fades and rises in, or grows from the
  floating button.
- **Icons that follow the icon set.** Sort and Refresh use the icons the floating button's *Sort
  posts* and *Refresh* do. Top is a chevron under a line.

<!-- settings -->

## Limits

- **Only where Sync shows the bar.** These settings shape Sync's own bar, so *Display navigation
  bar* has to be on.
