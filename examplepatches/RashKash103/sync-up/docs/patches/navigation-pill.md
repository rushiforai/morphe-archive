---
patch: Navigation pill
settings:
  - key: sync_up_pill
    where: Settings > General
  - key: sync_up_pill_show_order
    where: Settings > General
  - key: sync_up_pill_style
    where: Settings > General
  - key: sync_up_pill_size
    where: Settings > General
  - key: sync_up_pill_direction
    where: Settings > General
  - key: sync_up_pill_opacity
    where: Settings > General
  - key: sync_up_pill_colors
    where: Settings > General
  - key: sync_up_pill_feeds
    where: Settings > General
  - key: sync_up_pill_posts
    where: Settings > General
  - key: sync_up_pill_albums
    where: Settings > General
  - key: sync_up_pill_fade
    where: Settings > General
  - key: sync_up_pill_close
    where: Settings > General
  - key: sync_up_pill_frost
    where: Settings > General
  - key: sync_up_pill_snap
    where: Settings > General
compare:
  sync_up_pill:
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0.3, 0.45, 1, 0.75]
  sync_up_pill_style:
    settings: {sync_up_pill: true}
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0.3, 0.45, 1, 0.75]
  sync_up_pill_size:
    settings: {sync_up_pill: true}
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0.3, 0.45, 1, 0.75]
  sync_up_pill_direction:
    settings: {sync_up_pill: true}
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0.3, 0.45, 1, 0.75]
  sync_up_pill_opacity:
    # Without its fade, which would draw every opacity at 60% of itself by the time it is shot,
    # and without frosting, which keeps it see-through whatever the opacity.
    settings: {sync_up_pill: true, sync_up_pill_fade: false, sync_up_pill_frost: false}
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0.3, 0.45, 1, 0.75]
  sync_up_pill_colors:
    settings: {sync_up_pill: true}
    open: "https://www.reddit.com/r/SampleTrails/"
    crop: [0.3, 0.45, 1, 0.75]
notes:
  sync_up_pill_show_order: >-
    Refresh, Top, Previous, the picture count, Open, Next, End, Comments, and Back. Refresh, Top,
    and End start off, since holding an arrow goes to the top or the end. A screen where every
    button that would appear is off has no pill.
  sync_up_pill_style: >-
    *One button that opens it* opens out of the spot where it sits, its two arrows sliding
    through each other into the close button's X.
  sync_up_pill_opacity: It fades to the same share of this when not in use.
  sync_up_pill_colors: >-
    *Follow the style* draws it as the floating button in Expressive, as a pane of glass in
    Glass, and in Sync's own colors in Stock. A pill color picked in Theme management wins over
    all but *The floating button's*.
  sync_up_pill_frost: From Android 17 QPR2; earlier versions draw it without the blur.
---
A floating pill that moves through posts, comments, and pictures, opens them, and goes back, so
Sync can be used without touching anything else. Off until you turn on *Show the navigation
pill*.

## What it changes

### What the buttons do

- **On a feed**, the arrows move a post at a time. Going down collapses the header and the
  bottom bar as scrolling does; going up moves only the posts and stops at the first one. A post
  taller than the screen is passed in one press. **Open** opens the post at the top: a picture,
  video, or album straight into the viewer, anything else into its comments.
- **In a post**, the arrows move a comment at a time with Sync's own comment navigation, so they
  follow the navigation mode you chose, as the volume keys do. **Open** shows the post's media.
- **In an album**, the arrows move a picture at a time, and the pill shows which one you are on.
  On the grid of every picture it reads *All*.
- **In the viewer**, **Comments** opens the post's comments, or goes back to them.
- **Back** closes a post, a subreddit, or the viewer. It is left off the main feed, where it
  would close the app.
- **Holding an arrow** goes to the top, or to the end of a post or an album.
- **Two panes side by side**: the arrows over the feed open each post they land on in the pane
  beside it.

### Where it sits

- **Drag it anywhere.** It settles against the nearer side and every screen puts it where you
  last left it, moving only where a screen has no room.
- **It keeps its end still.** A vertical pill keeps its bottom still and a horizontal one the end
  nearer its side, so a button does not move between screens with different buttons.
- **It fades** a few seconds after you last touched it, and stays faded from screen to screen
  until touched again.
- **Three sizes**, vertical or horizontal, shrinking its buttons where it would not fit.
- **A preview** at the top of its settings shows the pill on each kind of screen.

<!-- settings -->

## Limits

- **Each screen has its own pill.** A new screen arrives with its own, in the same place, and
  slides in with it. Keeping one pill still over both would need permission to draw over other
  apps.
