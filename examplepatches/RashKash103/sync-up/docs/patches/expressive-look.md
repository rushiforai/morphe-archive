---
patch: Expressive look
settings:
  - screen: Expressive
    where: Settings > Style > Expressive
compare:
  sync_up_expressive_view_list:
    settings: {sync_up_style: expressive, ui_mode_new: 0}
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0, 0.12, 1, 0.66]
  sync_up_expressive_view_compact:
    settings: {sync_up_style: expressive, ui_mode_new: 1}
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0, 0.12, 1, 0.66]
  sync_up_expressive_view_small_cards:
    settings: {sync_up_style: expressive, ui_mode_new: 3}
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0, 0.12, 1, 0.66]
  sync_up_expressive_view_cards:
    settings: {sync_up_style: expressive, ui_mode_new: 4}
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0, 0.3, 1, 0.9]
  sync_up_expressive_view_slides:
    settings: {sync_up_style: expressive, ui_mode_new: 5}
    open: "https://www.reddit.com/r/SampleTrails/"
    then: ["input swipe 600 1500 600 900 600"]
    crop: [0, 0.3, 1, 0.86]
  sync_up_expressive_fab_color:
    # Sync keeps its button hidden until the feed scrolls while Autohide FAB is on.
    settings: {sync_up_style: expressive, main_fab_hide: false}
    open: feed
    crop: [0.55, 0.72, 1, 0.92]
  sync_up_expressive_fab_size:
    # Sync keeps its button hidden until the feed scrolls while Autohide FAB is on.
    settings: {sync_up_style: expressive, main_fab_hide: false}
    open: feed
    crop: [0.55, 0.72, 1, 0.92]
  sync_up_expressive_bar:
    settings: {sync_up_style: expressive}
    open: feed
    crop: [0, 0.8, 1, 1]
  sync_up_expressive_fab:
    settings: {sync_up_style: expressive, main_fab_hide: false}
    open: feed
    crop: [0.55, 0.72, 1, 0.92]
  sync_up_expressive_sheets:
    # Expressive turns menus into dropdowns, so Explore's panel is the sheet to show.
    settings: {sync_up_style: expressive}
    open: feed
    then: [sleep 2, "tap: Explore", sleep 2]
    crop: [0, 0.35, 1, 1]
  sync_up_expressive_actions_editor:
    # More actions from the floating button, then its Choose actions.
    settings: {sync_up_style: expressive, main_fab_hide: false}
    open: feed
    then: [sleep 2, input tap 1126 1650, sleep 2, "tap: Choose actions", sleep 3]
    crop: [0, 0.15, 1, 1]
  sync_up_expressive_dialogs:
    # The account switcher is one of Sync's dialogs.
    settings: {sync_up_style: expressive}
    open: feed
    then: [sleep 2, input tap 70 125, sleep 2]
    crop: [0, 0, 1, 0.5]
  sync_up_expressive_joined_replies:
    settings: {sync_up_style: expressive}
    open: https://www.reddit.com/r/SampleTrails/comments/smp001/_/
    then: [input swipe 624 1500 624 900 400]
    crop: [0, 0.2, 1, 0.8]
  sync_up_expressive_settings:
    settings: {sync_up_style: expressive}
    open: sync-settings://5-x
    crop: [0, 0, 1, 0.7]
    wait: 5
  sync_up_expressive_panes:
    settings: {sync_up_style: expressive}
    tablet: true
    open: https://www.reddit.com/r/SampleTrails/
    then: [input tap 598 861, sleep 4]
    crop: [0.3, 0.3, 0.7, 0.7]
    wait: 12
  sync_up_expressive_round_slides:
    settings: {sync_up_style: expressive, ui_mode_new: 5}
    open: https://www.reddit.com/r/SampleTrails/
    then: [input swipe 600 1500 600 900 600]
    crop: [0, 0.3, 1, 0.86]
  sync_up_expressive_thread_post:
    settings: {sync_up_style: expressive}
    open: https://www.reddit.com/r/SampleTrails/comments/smp001/_/
    crop: [0, 0, 1, 0.6]
  sync_up_expressive_toolbar:
    settings: {sync_up_style: expressive, sync_up_bar_floating: true}
    open: feed
    crop: [0, 0.8, 1, 1]
notes:
  sync_up_expressive_locks: >-
    While it holds, the rows it sets are faded and say the style sets them. Nothing is written
    over them, so turning it off, or choosing another style, brings back what they were set to.
  sync_up_expressive_colors: >-
    Any color picked in Theme management still wins. The tonal colors need Android 12 or later.
  sync_up_expressive_fab_menu_on_tap: >-
    Turned off, the actions' pills are always shown, as the actions always were, and the button
    keeps its own action's icon.
  sync_up_expressive_matching: >-
    Sync draws a slide's votes and comment count with other icons, colors, and type than a
    card's. This makes them alike in every view, or leaves each as Sync draws it.
  sync_up_expressive_joined_replies: >-
    Stepped, the block steps in with each reply and each line starts where the comment's words
    do. Otherwise each line starts at the reply's indent line.
  sync_up_expressive_shapes: >-
    Material's 9-sided cookie, in the header and on a subreddit's *About* sheet.
---
Gives Sync Material 3 Expressive's shapes, sizes, colors, and motion. Nothing is see-through and
nothing of Sync's is replaced. Chosen as a style under *Settings > Style*, beside Stock and Glass.

## What it changes

Every part below has its own switch on the style's page, so any of them can be left as Sync
draws it.

### Colors and type

- **Material's tonal surfaces** on *Auto*: the screen, the posts and comments, the chips, the
  bars, and the selected item each take their Material role from the wallpaper.
- **Emphasized type**: settings and sheet headings, and a feed's large title, a weight heavier.
- **Use the style's choices** draws Sync in Google Sans Flex with Material Symbols (rounded)
  icons, whatever the Fonts and Icons pages say.

### Bars and the floating button

- The **bottom bar** is 64dp rather than 80dp, each item's pill and label centered. On a wide
  screen, labels can sit beside their icons.
- The **floating bar** is a floating toolbar, round at both ends, in the surface's color or the
  accent's.
- The **floating button** takes a container color and Material's sizes (56dp, or 80dp for
  *Medium*).
- **More actions** on the button become Material's **floating button menu**: a plus that opens
  the actions as labeled pills rising above it, and turns into a close icon.

### Buttons and votes

- **Buttons change shape when pressed**, squeezing from round toward a rounded square under the
  finger and springing back.
- **Votes are a connected button group** in every view: the two arrows joined 2dp apart, their
  inner corners tightening as one is pressed and rounding fully once its vote is cast.

### Menus and sheets

- **Sheets** are rounded 28dp at the top with Material's handle, their rows one segmented group,
  the chosen row a pill. **Dialogs** are rounded 28dp.
- **Menus as dropdowns**: every list to choose from drops down from the button pressed, grows
  open from it, and fades as it closes. Every sort does this, wherever it is opened.
- **Editing actions**: the three dots on *More actions* open a sheet of every action with a
  switch and a handle to drag it into order.

### Views

Each of Sync's six views has its own switch:

- **List** and **Compact**: each post a rounded row on the container color.
- **Smaller cards**: rounded and flat, the thumbnail rounded inside.
- **Cards** and **Small cards**: rounded 24dp and 20dp, the picture inset, and under each post
  the votes as a group with the score between, the comment count as a pill, and save and the
  menu as a split button.
- **Slides**: the same controls, swipe mode's buttons as a floating toolbar, and each slide a
  rounded card set in from the edges.
- **The post in a thread** can take the same controls.

### Comments, the inbox, and writing

- **Comments**: each thread a group of rows 2dp apart, its ends rounded, and a comment's actions
  a connected button group. **Stepped replies** start each reply further in, in place of Sync's
  lines down the side. **Join replies** draws a thread as one block with a fine line between
  comments.
- **Inbox**: each message a rounded card.
- **Writing a post**: the title and text, the subreddit, and the switches as three groups, with
  the formatting buttons as a floating toolbar.

### Settings, bars, and loading

- **Settings** draw each category as a group of rows, as in Android 16.
- The **status bar** strip takes Material's scrolled color, and the **navigation bar** takes the
  page's color, so screens no longer end in a band of another color.
- **Loading** shows Material's loading indicator, a shape that morphs through seven shapes as it
  turns. **Wavy progress** draws downloads and a page's loading bar as a wave.
- The **pane handle** in tablet mode is a bar that grows as it is held.

### More

- **Sort as a split button** parts the sort chip's arrow from its words.
- **Viewer controls**: the video's position as Material's slider, and the buttons as icon buttons
  floating over the picture. **Wavy video position** draws the played part as a moving wave.
- **Rounded banner** sets a subreddit's banner in from the edges.
- **Shaped icons** draws subreddit icons as Material's cookie shape.

<!-- settings -->

## Limits

- Material's tonal colors need Android 12 or later, and shaped icons Android 13 or later.
- The style's choices travel in a backup.
- Glass and Expressive can each be applied without the other. The Style page lists whichever
  styles are in the build.
