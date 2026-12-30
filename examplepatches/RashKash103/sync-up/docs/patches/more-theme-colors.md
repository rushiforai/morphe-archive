---
patch: More theme colors
settings:
  - screen: Theme management
    where: Settings > Theme management
notes:
  sync_up_theme_dark_links: >-
    On *Auto*, links keep the highlight color, as they always have.
  sync_up_theme_light_links: >-
    On *Auto*, links keep the highlight color, as they always have.
  sync_up_theme_dark_background: >-
    The screen around the posts, the gaps between posts and comments, and the area behind the
    status bar.
  sync_up_theme_light_background: >-
    The screen around the posts, the gaps between posts and comments, and the area behind the
    status bar.
  sync_up_theme_dark_cards: >-
    Each post and comment, and the *Hot*, *Change view*, and *Random* buttons under a feed's
    title.
  sync_up_theme_light_cards: >-
    Each post and comment, and the *Hot*, *Change view*, and *Random* buttons under a feed's
    title.
  sync_up_theme_dark_chips: >-
    The vote and comment buttons under a post, the box a post's text sits in, code blocks, and
    the search box.
  sync_up_theme_light_chips: >-
    The vote and comment buttons under a post, the box a post's text sits in, code blocks, and
    the search box.
  sync_up_theme_dark_bars: >-
    The bottom bar, a thread's toolbar once it comes back over the comments, the tabs at the
    foot of a thread in tablet mode, and the status bar once a feed or thread has scrolled. Not
    the toolbar in Sync's settings.
  sync_up_theme_light_bars: >-
    The bottom bar, a thread's toolbar once it comes back over the comments, the tabs at the
    foot of a thread in tablet mode, and the status bar once a feed or thread has scrolled. Not
    the toolbar in Sync's settings.
  sync_up_theme_dark_rail: >-
    Tablet mode with two panes. On *Auto*, it takes the toolbar and bottom bar color.
  sync_up_theme_light_rail: >-
    Tablet mode with two panes. On *Auto*, it takes the toolbar and bottom bar color.
  sync_up_theme_dark_divider: >-
    The line between the feed and the thread in tablet mode. On *Auto*, Sync's own faint shadow.
  sync_up_theme_light_divider: >-
    The line between the feed and the thread in tablet mode. On *Auto*, Sync's own faint shadow.
  sync_up_theme_dark_pill: >-
    For the [navigation pill](#navigation-pill). On *Auto*, the colors of Sync's own callout
    cards. The pill's opacity and frosted glass still apply on top.
  sync_up_theme_light_pill: >-
    For the [navigation pill](#navigation-pill). On *Auto*, the colors of Sync's own callout
    cards. The pill's opacity and frosted glass still apply on top.
capture:
  theme-management-colors:
    open: "sync-settings://32-sync_up_theme_dark_links"
    wait: 5
pictures:
  - {shot: theme-management-colors.webp, caption: "The colors this adds, in Theme management"}
---
Adds eleven colors to Sync's *Theme management*, beside its own highlight, primary text, and
secondary text, each set separately for dark mode and light mode.

## What it changes

- **Eleven more parts of the app can be colored**: links, the background, cards, chips and text
  boxes, chip and button icons, the toolbar and bottom bar, the selected tab, the navigation
  rail, the pane divider, and the navigation pill and its icons.
- **In Sync's own place.** The rows sit in *Dark tweaks* and *Light tweaks*, after Sync's own
  three. *Settings > Sync Up* leads to the same screen.
- **Sync's own color picker.** *Auto* returns a part to Sync's own color, which is what every
  part is until you choose one. A chosen color wins even where *AMOLED black* or *Extra
  colorful* is on.
- **Redrawn at once.** The app redraws as soon as a color is saved.
- **The preview shows one pane or two.** *One pane* and *Two panes*, under the preview, switch it
  between a phone's layout and a tablet's, with a rail, the feed, the divider, and a thread. It
  starts on the layout the app is using, and shows the navigation pill where it is in the build.
- **Travels with your theme.** The colors are stored per account like Sync's own theme settings,
  so they come back with *Restore from backup*. *Share theme* includes them and *Load theme*
  applies them; a loaded theme puts any color it does not carry back to automatic.
- ***Reset*** at the top of *Theme management* returns them all to automatic, along with Sync's
  own.

<!-- settings -->

## Limits

- **The settings toolbar keeps its color.** The toolbar and bottom bar color does not reach the
  toolbar in Sync's settings.
- **At the top of a feed or thread**, the toolbar sits on the background or card color rather
  than the toolbar color.
