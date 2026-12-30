---
patch: Glass look
settings:
  - screen: Glass
    where: Settings > Style > Glass
  - screen: Glass colors
    where: Settings > Style > Glass > Glass colors
capture:
  glass-feed-on:
    settings: {sync_up_style: glass, sync_up_look_feed: true}
    open: https://www.reddit.com/r/SampleTrails/
    crop: [0, 0.08, 1, 0.62]
  glass-feed-off:
    settings: {sync_up_style: glass, sync_up_look_feed: false}
    open: https://www.reddit.com/r/SampleTrails/
    crop: [0, 0.08, 1, 0.62]
compare:
  sync_up_look_corners:
    settings: {sync_up_style: glass}
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0, 0.08, 1, 0.62]
  sync_up_look_spacing:
    settings: {sync_up_style: glass}
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0, 0.08, 1, 0.62]
  sync_up_look_edge:
    settings: {sync_up_style: glass}
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0, 0.08, 1, 0.62]
  sync_up_look_header:
    settings: {sync_up_style: glass}
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0, 0, 1, 0.3]
  sync_up_look_comments:
    settings: {sync_up_style: glass}
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/"
    crop: [0, 0.5, 1, 0.95]
  sync_up_look_comment_panes:
    settings: {sync_up_style: glass}
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/"
    crop: [0, 0.5, 1, 0.95]
  sync_up_look_waves:
    settings: {sync_up_style: glass}
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0, 0.1, 1, 0.62]
    record: {steps: ["input tap 900 826"], seconds: 2}
  sync_up_look_settings:
    settings: {sync_up_style: glass}
    open: sync-settings://5-x
    crop: [0, 0, 1, 0.6]
    wait: 5
  sync_up_look_media:
    settings: {sync_up_style: glass}
    open: https://www.reddit.com/r/SampleTrails/comments/smp001/_/
    then: [input tap 624 650, sleep 3]
    crop: [0, 0, 1, 1]
  sync_up_look_media_panes:
    settings: {sync_up_style: glass, sync_up_look_media: true}
    open: https://www.reddit.com/r/SampleTrails/comments/smp001/_/
    then: [input tap 624 650, sleep 3]
    crop: [0, 0, 1, 1]
  sync_up_look_sheets:
    settings: {sync_up_style: glass}
    open: https://www.reddit.com/r/SampleTrails/
    then: [sleep 3, input swipe 624 820 624 820 800, sleep 2]
    crop: [0, 0.12, 1, 1]
  sync_up_look_sheet_position:
    settings: {sync_up_style: glass, sync_up_look_sheets: true}
    open: https://www.reddit.com/r/SampleTrails/
    then: [sleep 3, input swipe 624 820 624 820 800, sleep 2]
    crop: [0, 0, 1, 1]
  sync_up_look_dialogs:
    settings: {sync_up_style: glass}
    open: sync-settings://5-swipe_sens
    then: ['tap: Swipe to return sensitivity', sleep 2]
    crop: [0, 0.2, 1, 0.8]
shots:
  sync_up_look_feed: {On: glass-feed-on.webp, Off: glass-feed-off.webp}
notes:
  sync_up_look_comment_panes: >-
    *One per thread* puts a top-level comment, its replies, and its *View more* rows on one pane,
    with an etched line between comments and a gap only between threads.
  sync_up_look_media_panes: >-
    *Buttons only* is nearest to Sync's own viewer: no pane, the buttons moved in just enough to
    clear the edge of the screen. The details sheet turns to glass as it is pulled open, whichever
    is chosen, so what is in it can be read over the picture.
  sync_up_look_sheet_position: >-
    *Along the bottom* runs a sheet edge to edge and down under the gesture handle, rounded only
    at the top, as Sync's own sheets are.
  sync_up_look_tilt: >-
    The phone's sensor is only listened to while the app is on the screen.
  sync_up_look_frosted: Earlier versions show the glass without the blur.
  sync_up_look_opacity: >-
    A color chosen for *Posts and comments* tints the glass and keeps this opacity.
  sync_up_look_dark_opacity: >-
    Dark mode has one step more, *Clear*, which is its default.
  sync_up_look_wash_amount: >-
    From 0 to 100%, with presets from *Off* to *Vivid*.
  sync_up_theme_glass_wash: >-
    On *Auto*, the theme's accent. The row is Sync's own color row, with the eyedropper, a color
    from the picture, and the presets.
defaults:
  sync_up_look_wash_amount: 30%
---
Draws Sync in glass: posts, comments, menus, and controls become panes of glass over a soft
wash of the theme's color. Chosen as a style under *Settings > Style*, beside Stock and
Expressive.

## What it changes

Every part below has its own switch, so any of them can be left as Sync draws it.

### Feed, inbox, and post

- Each post and message is a **pane of glass** of its own, with a fine bright edge, over the
  wash. All six of Sync's view types take it.
- Pictures and icons inside a post are **cut to rounded corners** to match.
- The **header** loses its band of color. Its buttons sit in round glass bubbles, and its chips,
  and the vote and comment chips under a post, are glass pills.
- A post's **flair** is a glass pill in its own color.
- The strip under the status bar **turns to glass** as the header scrolls away.
- Pull to refresh shows its spinner on a **disc of glass**.

### Comments

- **One pane per thread**, with a fine etched line between comments starting at each reply's
  indent, or one pane per comment.
- The lines down a reply's indent are **etched into the glass**. With Sync's *Show colorful
  comment indents* on, each is a groove in its depth's color with a soft glow beside it.

### Menus, sheets, and dialogs

- Sheets and menus **float as rounded panes** a little in from the edges, the chosen row a
  rounded pill, each bubbling out of the point that was tapped.
- **Dialogs** and pop-ups, Sync's own and every one these patches add, are panes of glass over
  the dimmed screen. One that fills the screen, like the PIN asked for as the app opens, is drawn
  on the wash instead, so nothing behind it shows through.

### Settings and writing

- **Settings** gather each category into a rounded glass card.
- **Writing** a comment, a reply, an edit, or a message happens on a pane of glass, with the
  formatting buttons floating beneath it as a pill.

### Viewer and album

- The row of actions **floats as a pill**, and the details sheet is a rounded pane floating above
  the bottom of the screen.
- The buttons over a video and the album's buttons are **round bubbles**, and the album's grid is
  rounded tiles.
- The **scrub bar** is etched into the glass: a faint groove for what is yet to play, a brighter
  band for what has loaded, a bright fill for what has played, and a knob that is a bead of glass.
- What a video gesture says (seeking, volume, and pausing) appears on a **small frosted pane**
  rather than a black box.
- The controls **follow light and dark mode**, while the album and what is drawn over the picture
  stay dark.

### Motion

- Posts **rise and grow into place** as they arrive, a few at a time as a feed opens.
- Cards, chips, and buttons **sink a little** as they are pressed and spring back.
- Voting or saving sends a **ripple** across the post in the button's new color, which comes back
  faintly off the card's edges. A vote is shown the moment it is tapped.
- Opening a post sends a heavier wave across its card from the tap.
- Icons that change **morph** rather than being swapped: the details chevron turns into an X,
  play and pause fold into each other, and a slash is drawn across the speaker for mute.

### Colors

- Glass has **colors of its own**, set separately for light and dark mode on the *Glass colors*
  page, beneath a preview drawn as glass.
- On *Auto*, each color comes from the **wallpaper** (Android 12 and later), and the glass is
  tinted with the wallpaper's accent: its palest shade in light mode, a mid shade in dark mode.
- The floating button takes the bottom bar's color, and its icons take the bar's icon color.
- **Stock's colors are not touched**, and every Glass color is one of Sync's own color rows, so
  they travel in a backup.

<!-- settings -->

## Limits

- *Frosted posts* needs Android 17 QPR2 or later.
- Automatic colors from the wallpaper need Android 12 or later. Below that, *Auto* is Sync's own
  color.
- Glass and Expressive can each be applied without the other. The Style page lists whichever
  styles are in the build.
