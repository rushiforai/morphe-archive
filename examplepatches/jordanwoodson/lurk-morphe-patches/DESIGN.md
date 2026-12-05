# Design: Lurk settings

Status: draft, not yet confirmed

Written from the code as it is, not from a decision. It describes the one screen Lurk draws itself, the settings
screen inside each patched app, and the small notices Lurk lays over a player.

## Product

People who patched Twitch, Kick or Rumble open Lurk settings from inside the app to turn patches on or off. It is
a tool, used now and then, on a phone or a foldable, in whichever theme the system is set to. Most visits are to
find one switch, so search is the first thing on the screen.

## Signature

Lurk's mint on navy. Mint marks what is on and what can be acted on; everything else stays quiet.

## Tokens

Defined in code at: `extensions/shared/src/main/java/io/github/jordanwoodson/extension/shared/settings/Palette.java`
(colors) and `SettingsScreen.java` (sizes).

```yaml
colors:            # dark | light
  background:      "#080D1B | #F2F5FA"   # the window
  surface:         "#111A2E | #FFFFFF"   # cards: the header and each group of settings
  raised:          "#1A2540 | #E7ECF4"   # the search field, pressed rows
  divider:         "#223050 | #DDE3EE"
  text:            "#EEF2FA | #0B1220"
  secondary:       "#9DA9C2 | #4C5A72"   # summaries, quiet icons
  accent:          "#39F8AE | #087A52"   # section titles, values, icons, checked switches
  fill:            "#39F8AE"             # the restart bar and buttons, with onFill "#04140D"
  warning:         "#FFC266 | #8A5300"   # on warningSurface "#2B2210 | #FFF1D6"
  switchThumbOff:  "#C9D1E0 | #5E6A82"   # an unchecked switch; 3:1 or more against its track and the card
  switchThumbDisabled: "#4A5672 | #C3CAD6"
typography:        # the system sans-serif; "medium" is sans-serif-medium
  appName:      { fontSize: 24sp, fontWeight: medium }
  rowTitle:     { fontSize: 16sp, fontWeight: medium }
  noticeTitle:  { fontSize: 15sp, fontWeight: medium }
  sectionTitle: { fontSize: 14sp, fontWeight: medium }   # accent
  value:        { fontSize: 14sp, fontWeight: medium }   # accent
  summary:      { fontSize: 13.5sp, fontWeight: regular } # secondary
spacing:
  screenEdge: 16dp
  rowPadding: 14dp 16dp     # a child row is indented to 36dp
  rowMinHeight: 64dp
  touchTarget: 48dp         # the smallest tappable control
rounded:
  search: 24dp
  header: 22dp
  group: 20dp
  notice: 18dp
  restartBar: 16dp
```

## Composition

One scrolling list: search, the header card, the Pause row, then sections. A section is a mint title with a small
icon over one card that holds its rows, divided by hairlines inset 16dp. Cards have no shadow and no border; the
surface color against the background is the only separation. A row is title, optional value, summary, and a
switch at the end. Dialogs are a surface card inset 16dp from the window. A text dialog that can't save what was
typed stays open with the reason under the field, in the warning color, until the text is changed.

Right-to-left: paddings and margins are start/end, never left/right, and icons that point along the reading
direction (Back) mirror. Lurk's own texts stay left-to-right until there is a right-to-left translation.

Controls Lurk adds inside an app's own screen keep clear of what the app draws there. Kick's Chat search button
sits in the chat's bottom right corner (Kick draws its leaderboard over the top), and its field opens above the
button, clear of the chat's own jump-to-newest button. Lurk's bars over a player (Rumble's Video info while
paused) step aside while one of the app's menus is open.

## Voice

Plain sentences that say what changes, from the viewer's side: "Hold a finger on a video or clip to play it at 2x
until you let go." A choice names the app's own behavior first: "Twitch's default (shown)". Notices say what
stays as it is: "Stays on: Block update prompts, Debug logging."

## Never

- No color that isn't in the palette: the screen is drawn in code for three apps and both themes.
- No control smaller than 48dp, and no state shown only by a color under 3:1 against what is around it.
- No text that says "every" or "nothing" when the screen lists exceptions next to it (the pause notice did).
