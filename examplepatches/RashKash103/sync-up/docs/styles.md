# Making a style

A **style** is a whole look for Sync, chosen under *Settings → Style*. There are three: **Stock**,
which is Sync as it ships; **Glass**, which redraws nearly everything Sync shows as panes of
glass over a soft wash; and **Expressive**, which is Stock given Material 3 Expressive's shapes,
sizes, colors, and motion. This guide is everything learnt building Glass and Expressive,
written so that another style can be made to cover the same ground without finding it all out
again. [The Expressive style](#the-expressive-style) says where it differs.

**Keep this guide current.** Anything that changes what Glass styles, how it reaches a part of
Sync, or what went wrong doing it, belongs here as well as in the code. A new surface goes in
[What a style has to cover](#what-a-style-has-to-cover); a new trap goes in
[Traps](#traps). The [new patch checklist](new-patch-checklist.md) says so too.

- [Every change, in every style](#every-change-in-every-style)
- [How a style works](#how-a-style-works)
- [Adding a style, step by step](#adding-a-style-step-by-step)
- [What a style has to cover](#what-a-style-has-to-cover)
- [Colors](#colors)
- [What a style does not own](#what-a-style-does-not-own)
- [Traps](#traps)
- [The Expressive style](#the-expressive-style)
- [Testing a style](#testing-a-style)

## Every change, in every style

**A new feature works in every style, and a change is tested in every released style.** A reader
can be in any of them, so a feature that only works, or only looks right, in the one it was built
in is a broken feature for everybody else. Today that means Stock, Glass, and Expressive.

- **A feature belongs to every style unless it is a feature of the style itself.** A new row in a
  post's menu, a new sheet, a new screen, or a new thing drawn in a feed has to be dressed by each
  style that dresses its neighbors: in Glass, that is a new entry under
  [What a style has to cover](#what-a-style-has-to-cover). What only makes sense in one style
  (glass's frosting, its wash, its etched lines) belongs to that style alone, gated on it.
- **Take colors from the palette, not from a constant.** Anything drawn in color asks
  `gb.i` (or `ThemeColours` for parts of ours), so each style's own colors reach it.
- **Test it in each style, light and dark**, with screenshots of each. A view that looks right in
  Stock can be unreadable on glass, or opaque where everything around it is clear, and neither
  crashes, so only looking finds it.
- **Switch style with the screen open**, both ways, and check nothing is left behind in Stock.

The same holds for the [fonts](fonts.md) and [icon sets](icon-sets.md), which are available in
every style: a change to either is tested in each.

## How a style works

### The choice and the gate

The style is one setting, `sync_up_style`, in the account's settings (so it travels in a backup),
with the values `stock`, `glass`, and `expressive`. It is a `SyncListPreference` on the
**Style page** (`cat_sync_up_style`, screen id 8601, `ui/style/StyleScreen`), which takes the
place of Theme management on the root of the settings. The page belongs to no style: the hidden
`stylePagePatch` (`ui/style/StylePatch.kt`) repoints Sync's *Theme management* row there, keeps
its icon, and writes the page with Stock's row. Each style's own patch says it is here with
`Styles.add` (a value, a name, a summary, its page, and where it is listed), and once every patch
has run the page's choices, its *Customize* rows, and the root row's summary are written from
what was said. So each style can be applied without any other, and the page only ever offers the
styles in the build: *Stock* opens Sync's own Theme management, *Glass* the glass page
(`cat_sync_up_glass`, 8600, `GlassScreen`), and *Expressive* its own (`cat_sync_up_expressive`,
8603, `ExpressiveScreen`).

**The hooks every style dresses Sync through are shared too.** The hidden `styleHooksPatch`
injects the four that more than one style needs (each of Sync's sheets at `s9.f.o2`, each dialog
as Material's or appcompat's builder makes it, the floating button as `MonetFab` colors it, and a
vote arrow as `f(Z)` colors it), all into `ui/style/Styles`, which asks Expressive and then Glass.
A style asked there must answer only where it is in the build and chosen: Glass is asked through
`GlassConfig.styled()`, since parts of it read only the stored choice, which a build without Glass
can still hold. Hooks only one style needs stay in that style's patch.

`GlassConfig.read()` turns the setting into `GlassConfig.on`, and `GlassConfig.styled()` is the
question everything else asks: *is the glass look in this build, and is it the style chosen?*
A style has to answer that same question for itself, and **every single thing it does has to be
behind it**, because Stock must be exactly Sync. Where no style has been chosen yet, the old
`sync_up_look_glass` switch is carried over once.

A new style needs its own value in the list, its own row in *Customize*, its own `styled()`, and
its own page. Choosing it must turn every other style off, which a single list setting gives for
free.

### Three ways a style reaches Sync

Everything Glass does is one of three kinds. Choose the right one for each part:

1. **Dressing a window every frame.** `GlassLook.watch` registers activity callbacks and puts a
   pre-draw listener on every screen; `GlassLook.dress(activity)` runs on each frame and walks the
   window for views by **resource id** (the ids are Sync's, and survive the minifier). This is how
   the wash, the feed's cards, the threads, the header, the settings cards, the viewer, and the
   spinners are done. It suits anything Sync builds from a layout and does not repaint itself.
2. **Answering Sync's own coloring.** Where Sync paints a view in code (a chip, the floating
   button, a flair, a comment's fill), a call is injected at the end of that method, or the
   method's color call is swapped for one of ours of the same shape. This suits anything Sync
   repaints, since what is set from outside is undone the next time it does.
3. **Answering the palette.** Sync asks `gb.i` for every theme color; `themeColoursPatch` answers
   those methods at index 0 from `ThemeColours.colour(role, dark)`, which reads the chosen style's
   own color set. A style's colors are this. See [Colors](#colors).

### Giving everything back

Stock must look like Sync, and switching style must not need a restart. So nothing is set without
a way to put it back:

- `GlassLook.wear(view, making)` sets a background, remembering what the view had in `backgrounds`
  and what it was given in `given`; `GlassLook.giveBack(view)` restores it. Use these for every
  background, never `setBackground` directly.
- Anything else changed (margins, padding, elevation, outline, scale type, a scrub bar's track) is
  kept in a `WeakHashMap` keyed by the view and put back when the style is off. Rows are recycled,
  so a value put on a view for one post must come off for the next.
- `GlassConfig.generation` goes up whenever a setting changes; `dress` then marks everything worn
  as `stale`, so the next frame makes it again in what the settings now say.
- A change of style or of colors changes Sync's theme hash (`gb.i.s()`, folded in by
  `ThemeColours.hash`), so Sync rebuilds its screens itself.

## Adding a style, step by step

1. **The value.** Call `Styles.add` from the style's resource patch, which depends on
   `stylePagePatch`; the choice and its row under *Customize* are written from it. Where the style
   dresses sheets, dialogs, the floating button, or votes, depend on `styleHooksPatch` and answer
   from `ui/style/Styles` rather than hooking those methods again.
2. **The config.** A `XxxConfig` like `GlassConfig`: reads its keys under a prefix of its own
   (`sync_up_look_` is Glass's; pick one no other patch begins with, since
   [settings are claimed by prefix](#traps)), listens for changes, bumps a generation, and offers
   `styled()`.
3. **The page.** A `pa.d` subclass, its XML written by the patch, its integer id answered by
   `answerTheScreenLookupWith`. Keep the style's choices on it, and its colors on a page beneath it
   with a preview, as *Glass colors* does.
4. **The watcher.** Either reuse `GlassLook`'s machinery with the style as a parameter, or copy its
   shape: watch activities, dress on pre-draw, give back when off. Sheets and dialogs are windows
   of their own and need the hooks listed below.
5. **Each surface** in [What a style has to cover](#what-a-style-has-to-cover), gated on the
   style.
6. **Its colors**, a set of keys of its own read by `ThemeColours`, with defaults.
7. **Its tests**: add its keys to `test/device/settings_combos.py`'s `DOMAIN`, and run it.
8. **This guide**, for whatever was found doing it.

## What a style has to cover

Everything Glass styles, where it is reached, and what to know about it. File names are under
`extensions/syncforreddit/src/main/java/app/morphe/extension/syncforreddit/ui/`, and the hooks
are in `glass/GlassLookPatch.kt` unless said otherwise.

### Behind everything

| Part | How Glass reaches it | Notes |
| --- | --- | --- |
| The wash | `GlassLook.dress`: `BACKDROPS` (`coordinator`, `fragment_comments_coordinator`) and `android.R.id.content` wear an `Aurora` | The screen's background with soft pools of the accent. Glass needs something behind it to read as glass. Where Sync's swipe back moves a child of its own (`ac.a`), the wash goes on that child, or it stays put and hides the screen being uncovered. Strength is `sync_up_look_wash_amount`, 0 to 100, read as an `int`. Each coordinator wears an `Aurora` of its own: one drawing shared between the feed and a post beside it took the shorter pane's bounds, and the feed's wash stopped above the post's tabs, a band across the foot in tablet mode. Every solid layer between the wash and a coordinator is cleared too, since a subreddit's own window in tablet mode paints its pane layout solid |
| Clearing Sync's own backgrounds | `CLEAR` ids worn as `null` | The app bar, toolbars, refresh layouts, and lists. A list that wears something of its own (the thread's panes) must be taken off this list, which runs first each frame and would otherwise win |
| The status bar band | `statusBandIsColored/IsFaded` fingerprints on `CustomCoordinatorLayout` | Drawn by the coordinator with two `Paint` fields, colored in `n0()` and faded in `l0(float)`; the window's own status bar color is already clear |

### Feeds

| Part | How | Notes |
| --- | --- | --- |
| Each post | `FEED` (`recyclerView`) rows, `GlassLook.card` | All six view types (`ui_mode_new` 0 to 5). In some, the row **is** the card (`holder_card_generic_wrapper`); in Slides the card is a child called `root`. Spacer rows are thin and hold no words: clear them, don't card them |
| Pictures and thumbnails | `ROUNDED`, `ROUNDED_BOXES`, `BEHIND_PICTURES` | Sync rounds pictures by painting their corners in the card's color, which shows as white squares on glass; clip to an outline instead. A playing gif sits in a view of its own over the picture and needs rounding too |
| Small panes | `SMALL_PANES` (`voting`, `comments`) | The vote and comment chips under a post |
| Arrival and pressing | `GlassMotion` | Posts drift up as they arrive (only rows nothing else is moving); things sink as they are pressed, with a `StateListAnimator`, so no touch is taken from Sync |
| Votes | `GlassVotes`, hooks on `AnimationHelper.performAnimatedPostAction`, `CompactHolder.onExpandedButtonPressed`, `UpvoteButton/DownvoteButton.f(Z)` | Shown on the tap rather than after Sync's flash. Sync's flash is `holder_card_generic_buttons_expand`, a circular reveal cut to the button strip; it is hidden and replaced by a `Wave` |
| Flairs | `PostFlairTextView.M(String)` and `.I()` | A pill in the flair's own color. Its color reaches the view two ways: noted at `M`'s top, or read back off the box Sync painted (`GradientDrawable.getColor`, API 24) |
| The inbox | `INBOX` (`fragment_messages_recycler`) | Rows are cards as a feed's are |

### Threads

| Part | How | Notes |
| --- | --- | --- |
| The post at the head | `THREAD` rows holding `holder_card_generic_wrapper` | Its card and spacers cleared; carded like a feed post |
| Comments | `ThreadPanes`, worn by the comment list | One pane per thread, drawn as the list's background from where each row is on this frame; a thread starts at the least-indented comment. Rows wear only a press ripple. The list's background is only redrawn when the list redraws, so `ThreadPanes.follow` hashes row positions each frame and invalidates. *Comment panes* offers one pane per comment instead |
| Etched lines | `ThreadPanes.draw` | A dark hairline over a light one between comments, starting at each reply's indent |
| A comment's own fill | `commentIsDrawnFingerprint`: the indentation helper's `(Canvas)V` | `CommentRow` paints the whole row opaque in `gb.i.f()`, which covered every glass pane. `gb.i.f` is asked all over the app, so only **this call site** is swapped for `GlassLook.commentFill` |
| Indent bands and lines | Same method: `a(I)I` before the `colorfulComments` read (bands, cleared) and the `drawRect` after it (lines) | The depth color helper is asked twice; clearing both hid the colorful lines. The lines are swapped for `GlassLook.indentLine`, an etched groove with a glow in the line's color |
| Collapsing | Nothing of the style's | The panes follow the fold because they are drawn from where rows are on each frame |

### The header and the bars

| Part | How | Notes |
| --- | --- | --- |
| Header buttons | `BUBBLES` (`menu_search`, `menu_sort`, `menu_more`, `menu_comments_more`) wear a `Bubble` | A `Bubble` is a circle the size of the narrower side; a plain oval stretches to the view's shape |
| Chips | `ContentChip.l0(Z)` and `.n0(Z)` | **A Material `Chip` ignores a background from outside.** Color it through its own setters (`N` background, `S` stroke color, `T` stroke width) straight after Sync does. Every chip dressed is remembered and dressed again when the palette changes, since a change of dark mode does not always have Sync bind its chips again. A see-through fill also needs the chip's own surface and words in the new mode: Material reads both from the theme as the chip is inflated, and Sync's screens are not built again on a switch, so `GlassLook.inTheMode` swaps Material's light and dark values where it finds them |
| The bottom bar and rail | `nav/FloatingBar` (*Floating bottom bar and rail*) | A separate patch with its own glass setting (`sync_up_bar_glass`, *Bar background*, which the Glass page carries a copy of in a *Bottom bar* category, hidden by `GlassScreen` where the bar's own word list is not in the build, since neither patch depends on the other). In Glass, *See-through* keeps 25% to 90% of the bar's color by the Glass opacity: kept between 60% and 92%, every step read alike over a feed. Its color is read off what Sync just painted, so it follows any style's palette. In Glass, how much of that color a see-through or frosted bar keeps follows Glass's opacity for the mode (`FloatingBar.glassStyleKeeps`), since a reader set to the most solid step found the bar still too clear; a new style that has an opacity should be asked there too. The floating rail is only as tall as its buttons (`FloatingBar.fitRail`, worked out each frame from the buttons showing: the rail is measured before ours are settled, and left to wrap it kept the height of three and cut Settings off). In every style, the floating button and its actions take the bar's fill and its icon color (`gb.i.D()`), including the actions' surface, which is a copy of the button's Material shape and so carries Sync's tint unless it is tinted itself. *Above the bar* stands the button and its actions in a row of their own over the bar's end, in the bar's shape (`FloatingBar.cornerOf`: the bar's corners where it is *Rounded*), with the bar left its full length. Where the button sits in the side bar (*Floating button in the side bar*, with the rail floating), `RailButton` draws it at the rail's top in the rail's icon color over a 12% wash of it, so it follows any style's palette as the rail does |
| Bar buttons | `BAR_BUTTONS` | Pressable |
| The floating button | `MonetFab`'s `setBackgroundTintList` method | Repainted with `gb.i.F()` (the bar's color), and its icon with `gb.i.D()`, the color Sync gives the bottom bar's icons. Set the icon as the image's **tint**, not a color filter: the surface of extra actions over the button reads the tint for its own icons, and a filter left them in Sync's accent, a purple nowhere else in a reader's theme. `gb.i.c` looks like the button's color and is not |
| The navigation pill | `NavigationPill.color` and `draw` | A view of ours, so the style is asked rather than the pill dressed from outside: in Glass its background is `GlassLook.paneFill` with `paneEdge` as a fine stroke, its icons the text color, and its shadow 2dp (a full one shows through the pane as a dark shape). A pill color chosen in Theme management still wins. The settings preview of the pill asks the same `color`, so it follows. *Colors* (`sync_up_pill_colors`, issue #82) chooses whose: *Follow the style* (the default) is the floating button's in Expressive (`Bars.fabFill`/`fabInk`, unless a pill color was picked, read with `ThemeColours.pillPicked`, since in Expressive `ThemeColours.pill` already answers a tonal color on *Auto*), the pane in Glass, and Sync's callout in Stock; *The floating button's* is the button's as drawn in every style, which is the bar's colors (`gb.i.F()`/`gb.i.D()`) wherever Glass or the floating bar repaints the button, else Sync's own (`gb.i.b()`/`gb.i.v()`); *Sync's theme* skips the style's own |
| Sync's comment navigation bar | `ui/navigation/CommentBar`, from the end of `CommentsNavigationView.e()` (*Customize the comment navigation bar*, issue #82) | `e()` is where Sync colors the bar (`gb.i.b()`/`v()` for the middle, `M()`/`B()` for Collapse and Reply), as it is built and when its theme changes, so the bar's own colors are always Sync's first and ours are laid on after. *Colors* on *Follow the style* gives the floating button's colors in Expressive (`Bars.fabFill`/`fabInk`) and Glass's pane with the text color in Glass, made solid as it reads laid over the page's background (`gb.i.Q`): as clear as the panes behind it, the comments' words read straight through the icons, and the pane's own color made nearly opaque came out a bright lavender in dark mode. A change of a setting has `e()` run again from the bar's pre-draw, so nothing has to be put back by hand. **The pieces are held by a row of the layout's own inside the bar** (a `<merge>` holding a `LinearLayout`), so going vertical turns that row and the middle, not the bar. **The pill is that row's ground, never the bar's**: the bar is `fitsSystemWindows`, so it carries the status bar's height as top padding and the navigation bar's as bottom padding, and a pill drawn on it had a gap the status bar's height above the buttons and ran off the foot of the screen. Vertical, every button is turned on end (Sync's 56 by 40dp, padding 16 and 8, becomes 40 by 56, padding 8 and 16), so a column is as thick as a row. A pill, and a column of pieces, are lined up on the middle of Sync's reply button (64dp, 24dp in from the side and the foot): the side is `SettingsSingleton.Settings.commentNavigationPosition` (0 left, 1 center, 2 right). *The floating button's* colors take the button's alpha from `FloatingBar.buttonAlpha`, so with the floating bar's glass on the bar is as see-through as the button **Its foot is as far from the screen's foot as its side is from the screen's side** (`CommentBar.foot`, each frame): the bar fits the system's windows and holds the navigation bar's height as bottom padding, and a page stopping above the navigation bar leaves a band below as well, so the margin is the side gap less whatever lies below, never under 4dp |
| The chosen pill on a button carrying an action | `BottomNavigationItems.markedWrongly`, a pre-draw per bar in every style, and asked by `Bars.item` and `PaneSplit` | A button given an action of ours stands where Material checks a destination: the Posts button given the inbox action is checked while the feed is up, and was drawn as a chosen Inbox (issue #78). Such a button is never drawn chosen, except the inbox action while `fragment_messages_str` is showing. Material's pill is hidden through `setTransitionAlpha`, which nothing else here sets, since the styles use the pill's alpha and visibility themselves; nothing writes `setChecked` |
| The button in the side bar | `RailButton.dock` and `FloatingBar.fitRail` | Its column is filled as the chosen pill is: the button's own colors in Expressive (`Bars.fabFill`/`fabInk`), and elsewhere the color read off Material's indicator drawable (`RailButton.pillColor`, twice a second at most, holding the rail weakly). The avatar is as far from the pill's top as from the sides of a narrow side bar (its header's top margin, never into the rail's top padding, which clips; measured against Material's 80dp, never the side bar's own width, or widening it to show names made it taller too and refitted it on every step of the drag), each of the column's parts is as tall as one of Material's buttons (64dp, read off the menu), the column starts half a part below the avatar's center, and the menu starts where the column ends, so every icon down the pill, the avatar's picture included, is one button's height from the next. The pill's foot is as far below the last button's center as its top is above the avatar's (`fitRail`). The floating rail stops clipping to its padding (`setClipToPadding(false)`, given back with the rest of its place): it keeps the navigation bar's height as bottom padding, which cut the last button's icon in half once the pill was fitted to its buttons |
| The actions beside the button on a refresh | `FloatingBar.lineUpNow`, from `ExtraFabActions.over`, and `ExtraFabActions.placeNow` | On a refresh Sync lays its button out at the bar-away place on every other frame. The bar's every-frame line-up did not run on those frames, so the surface of actions followed the button down by a whole button (issue #78). The surface's own listener now lines the button up first, and the bar's line-up places the surface again by its own rule rather than shifting it by the change in translation, which undoes Sync's layout rather than moving the button |
| Opening a post | `PostsPresenterImpl.v(post)`, past its bounce check → `GlassLook.opening` | A heavy `Wave` from the tap across the row under it, in the highlight. **`CommentsPresenterImpl.v` logs the same "Opening comments: " in a method of the same shape**, so the fingerprint also asks for the tag "PostsPresenterImpl"; matched on the words alone it hooked the comments' presenter and never ran. The card's own press ripple is made clear while ripples are on (`quietTheRipple`): Material's card wraps it in an inset, so unwrap `DrawableWrapper` to find it. The post slides in over the feed within about a third of a second, so only the wave's start is seen |
| The preview's floating button | `GlassPreview.button`, after Sync's `SingleThemePreferencePreview.b()` | Sync fills its plain `fab` view with `gb.i.c`, the accent; Glass draws it as a circle of the bar's own glass. With the floating bar on it stands beside the bar at the pill's height, or inside the pill's end when joined, read from the bar's settings each time and laid out from layouts kept on first sight. **The bar is raised by its `Z`, not its elevation**, so matching `getElevation()` put the joined disc under the bar and left the beside one without a shadow. Two panes hide the bar and move the button themselves, so only its look is set there |
| The wash's tilt | `GlassTilt`, from gravity, read by `Aurora.draw` | Off unless chosen. The pools drift against the tilt and turn up to about 40° about the middle; drift alone moved such broad pools too little to see. **Side to side is measured from level, and only forward and back from a baseline**, which follows over about twenty seconds: the first version's baseline followed in two seconds on both axes and took back any tilt that was held, so on a phone the wash seemed not to move at all. The sensor is only on while a screen is in front with Glass and Tilt both chosen. On the emulator, `adb emu sensor set acceleration x:y:z` drives it (the gravity sensor follows), and a switch written as a string rather than a boolean reads as off |
| The pull-to-refresh spinner | `REFRESHING` layouts: their one `ImageView` child | androidx's circle. Sync's `MonetSwipeRefreshLayout.K()` recolors it with `setBackgroundColor`, which only reaches androidx's own oval, so a style's drawable stays. The arc is drawn at 8.75dp, 2.5dp wide. Take its elevation away on glass and give it back |

### Settings

| Part | How | Notes |
| --- | --- | --- |
| Category cards | `SETTINGS` (`recycler_view`) rows | Rows are told apart by what they hold: a heading has `title_textview`, a row `title`; the spacer between categories holds a hidden title, so a row must also be taller than 32dp. The page title is `title_wrapper` |
| Room in a row | `GlassLook.padRow` | Sync's rows have no padding, only a minimum height with the words centered, so a large font or a two-line summary ran one row's words into the next, which a card made plain. Each row in a card is padded above and below by a share of its title's size (0.35, 0.55, and 0.8 for Tight, Normal, and Roomy), so it holds at any font size and typeface; where the words are short the minimum height still decides. Checked at the largest Base font size and at the normal one with Tight |
| Two panes | Same | Tablet mode shows two settings panes; both are walked |

### Sheets, dialogs, and writing

| Part | How | Notes |
| --- | --- | --- |
| Sync's sheets | `s9.f.o2(View, Bundle)` → `GlassSheets.sheet` | Every sheet is an `s9.f`, a window of its own, dressed a frame later through `design_bottom_sheet`. A sheet opened from below 82% of the screen keeps its slide |
| A sheet along the bottom | `GlassSheets.dress`, under *Sheet position* | *Along the bottom* (issue #84) leaves a full-width sheet from the foot unpadded and unclipped at the sides and foot, its pane rounded at the top alone and its outline running a corner's depth past its foot, so it reaches the edges and down under the gesture handle as Expressive's does. A sheet from the top, or one narrower than the screen, still floats. |
| A sheet taller than the screen | `GlassSheets.dress` outline | The pane's foot is off the bottom of the screen, so its list ran square into the bottom until scrolled to the end. The sheet is clipped to an outline rounded at whichever is higher, its own foot or the visible screen's bottom less the gap, and the outline is worked out again on every frame as the sheet moves. **Measure the visible bottom with `getWindowVisibleDisplayFrame`**: the display's height less the navigation bar took the bar off twice on a phone whose display height already leaves it out, and cut every sheet's last row away as it settled, which the emulator never showed |
| A sheet's foot | `GlassSheets.clearTheFoot` | The glass pane is inset from the bottom so it floats, and the sheet's window paints the strip behind the navigation bar in the background color, which read as a solid band under a gap. The window's navigation bar is made clear, so the dimmed screen runs to the edge |
| A sheet's list | `GlassSheets.rowsOf` | Each row is inset and rounded, so a highlighted row is a pill. **A cell of a grid is not inset**: More actions' buttons are a grid, and 16dp off a quarter of the screen broke "Submit" in the middle |
| More actions' names | `ui/sheet/ActionNames.oneLine`, from `GlassSheets.watchRows` and `ExpressiveSheets.liftWhileDragged`'s pre-draw | Sync writes *Dark\nmode*, *Swipe\nmode*, and *Change\nView* with a break, which left those rows taller than the rest (issue #78). The break is a space, so a name wraps only where it is too long. **A grid measures every cell in a row to the tallest**, so every cell is `forceLayout`ed when a name changes; asking only the changed ones left their neighbors holding the row at two lines. Stock keeps Sync's breaks |
| Labels in a sheet | `GlassSheets.fitWords` | A label whose longest word is wider than its line is shrunk to fit, down to three quarters, since Android breaks such a word mid-way. A grid's cells all take the smallest size any of them needs, so the grid reads as one size |
| Sync's messages | `AppBars.messagesAtTheFoot`, each frame | A message (`snackbar`) whose bottom margin would lift it past the middle of its screen is given back the last margin that did not. Before a message shows, Material works its margin out from the window's insets, and in Expressive it was handed a bottom inset of about 1,440px on some starts: the margin went from 72 to 1514 and the message sat over the header, the floating button pushed up above it by the coordinator. Measured as two starts in three on the test subreddit and on an empty profile; Stock never did. The jump happens while the message is still hidden, so the correction is made before it is seen |
| The picture preview | `ExpressiveSheets.peekDialog`, from `Styles.peek` after `ImagePeekDialogFragment.C3` builds its dialog, under *Dialogs* | The preview a picture opens when held in a feed: `peek_options`, a 96dp band of four bare icons over the foot of the feed, is a floating toolbar 64dp tall, a pill on the dark container 16dp in from the edges, and the picture is rounded 24dp where it is drawn (an outline from the drawable's bounds through the image matrix, renewed each frame since the picture arrives after the preview opens). **The hook is after the builder's `a()` hands the dialog over**: a call in front of the return was jumped over by the `goto` the ordinary path ends in, and only the exception path reached it. The shared dialog hook never sees this dialog |
| Swipe mode | `Cards.swipeBar`, under the Slides switch | `SwipeActivity`'s `button_wrapper`, six icons in a flat row across each post, is a floating toolbar: a pill on the high container, 16dp in from the sides, as a comment's actions are |
| The account switcher | `AccountPickerFragment.T1` returns → `Styles.accounts` → `GlassSheets.dialog`, in the shared hooks | A dialog of its own, not one of Sync's sheets |
| Sync's dialogs | `MaterialAlertDialogBuilder.a()` and `androidx.appcompat.app.b$a.a()` returns → `GlassDialogs.dress` | After Material gives it its own background |
| Our dialogs | `OnScreen.show` / `OnScreen.shown` | Every dialog this bundle builds goes through these, so one call covers them all |
| Writing a comment | `EditFragment.o2` → `Styles.composer` → `GlassSheets.composer`, in the shared hooks | The writing screen and its formatting buttons |

### The viewer and albums

| Part | How | Notes |
| --- | --- | --- |
| Panes | `GlassMedia.dress`: the actions row, the details sheet | *Viewer panes* chooses solid, glass, nearly clear, or buttons only. The details sheet goes back to glass as it is pulled open, so its words read over the picture. The controls follow the app's mode (`GlassMedia.light`, from `t7.s.e()`): light glass with dark ink on the icons, the words, and the scrub bar, while the album and anything drawn over the picture stay dark. The details pane is a `GlassMedia.Floating`, whose foot is kept above the navigation bar while the sheet only peeks: its real foot is below the screen, which drew it squared off at the screen's edge. It is laid round its end buttons with one gap, 10dp, from each end button to the pane's side and, while peeking, to its foot; each side's padding is worked out on its own, since Sync lays the two ends out at different distances, and the corners are the buttons' radius plus the gap, so both end buttons are concentric with their corners (`GlassMedia.concentric`). **With one button showing it is both ends**, which is a picture's sheet while it peeks (only its chevron): each frame adds the error on both sides to what was set before, and the far side's never shrinks, so it grew without end until the row was ten million pixels wide and the details opened empty. Only the side the button sits on is corrected then, and neither side is ever padded past half the sheet. With *Buttons only* (`mediaFill` 0) nothing is concentric: the sheet is padded half a side, and the words and the glass the sheet grows as it opens stay dark-mode colors over the video, and the scrub bar's played part is white in every mode; the buttons alone show the mode. Only on a light pane is the unplayed track dark ink and the knob given a dark rim (`GlassScrub.dress` with `light && onPane`), since white on near-white could hardly be seen. The knob reached into the top of the buttons' outlined circles, so it is kept `SEEK_LIFT_DP` clear of them: over the video the seek strip is lifted, and on a pane the sheet's top padding is raised instead (`GlassMedia.drop`), since a lifted bar sat on the pane's top edge, and the pane's foot follows the buttons down. *Buttons only* is the default, being nearest to Sync's own viewer |
| Round buttons | `BUBBLES` in `GlassMedia` | Each icon is sized to about half its bubble (`sizeIcon`, `FIT_CENTER`). The details button (`image_options_button`) is 144px tall against the others' 78, so its bubble is drawn the size of a neighbor's, measured on screen |
| Morphing icons | `GlassMorph`, `MorphIcon` | Pause and play, sound and mute, the chevron to close. No reflections |
| The scrub bar | `GlassScrub` on `image_gif_seek` | A `LayerDrawable` with Android's three ids: an etched groove, a brighter buffered band, a bright played fill, and a glass bead for the knob. Clear Sync's tints first; `setSplitTrack(false)`. Its track is padded clear of the pane's rounded corners |
| The gesture overlay | `GlassMedia.gesturePane`, called by `gestures/VideoGestureOverlay` | Seeking, volume, and pausing. Gated on the style |
| Spinners | `SPINNERS` (`ipb_indeterminate`, `fragment_multi_image_progress`) | Material's `BaseProgressIndicator`: `s(int[])` colors the arc and `u(int)` the track (both checked at patch time). The viewer's holder can fill the screen, so its disc is drawn at a size of its own around whichever ring is showing |
| Album tiles | `TILE_WRAPPER`, `image_grid` | Rounded tiles; the album's toolbar buttons are bubbles of their own |
| The viewer's background | Not the style's | *Colorful viewer backgrounds everywhere* is its own patch |

### Colors and preview

See [Colors](#colors). The style's color page carries **Sync's own preview row**
(`ThemePreviewPreference`), drawn in the style's colors and then glazed by a `Glazer`.

## Colors

`ThemeColours` (in `ui/theme/`) is the one place colors are answered. `ROLES` lists the parts of
the palette and which `gb.i` method each answers: background `Q`, cards `g`, chips `i`, chip icons
`y`, bars `G`, selected `N`, links, rail, divider, pill, pill icons, and three that only Glass
answers, text `E`, secondary text `L`, and highlight `r`, since Stock leaves those to Sync's own
overrides. A read post's title is a fourth: Sync draws it in `gb.i.K()`, the secondary text,
from `StyleSingleton` (`Lj9/g;->b(Context, read, dark)`), and on a wallpaper's palette that sat
too close to the unread title. `readTitle` answers that one call with the style's *Read posts*
color, a step dimmer than the secondary text, and a style needs its own answer for it or read
and unread posts look alike.

- **Each style has a set of its own.** Stock's are `sync_up_theme_<dark|light>_<part>`; Glass's are
  `sync_up_theme_glass_<dark|light>_<part>`. `colour()` reads the set of the style in use, and
  `previewing` lets a preview ask for a set other than the one in use. A new style adds its own
  prefix there and its own `partOf` handling. Keep every key under `sync_up_theme_`, so Sync's own
  color row (`MonetDarkColorOverridePreference`) can show, pick, reset, and save it; see
  `read`/`wrote`/`automatic`.
- **Auto is a real color, not nothing.** Glass's defaults come from the wallpaper
  (`android.R.color.system_accent1_*`, `system_neutral*`, API 31 and up) through `fromWallpaper`,
  and below 31 Sync works them out. `automatic()` must return what Auto actually draws, or the row
  shows a color that is not on the screen.
- **The theme hash.** Fold every color the style draws in into `ThemeColours.hash`, or a change
  redraws nothing. Glass's wash color was missed once and changed only the page it was picked on.
- **Tints are their own shades.** Glass's panes take their hue from `glassTint`, not from the cards
  color, because in Glass the cards color also answers `gb.i.g`, which Sync draws in places that
  are not panes. A mid accent there lit up the *Hot* and *Change view* buttons.
- **Opacity belongs beside the preview.** Glass's *Glass opacity* rows, one per mode and worded on one
  scale from *Very clear* to *Nearly solid* (a reader could not tell how the old light and dark
  names related), sit first in each mode's category on the colors page, and `GlassConfig.read`
  redraws the preview on any change, so the choice can be judged as it is made. On the glass page
  they were three hard-to-tell steps away from anything showing them, and a reader on a pale beige
  palette reported them as doing nothing; the steps were widened too, to 25%, 62%, and 92% in
  light mode and 2%, 8%, 18%, and 32% in dark.
- **The preview.** The style's color page reuses Sync's `ThemePreviewPreference`. Its key is its
  own class name (`y("ThemePreviewPreference")`); `PanePreview.forGlass` marks a row as showing a
  style; `PanePreview.begin` (index 0 of `SingleThemePreferencePreview.b()`) says which style's
  colors to draw it in; the style then glazes the mock screen. Hide Sync's own *Automatic* and
  *Manual selection* buttons under it, which choose Sync's own theme, and keep the *One pane* and
  *Two panes* pair, which only changes the preview: a style's preview has to draw two panes as
  well. `PanePreview` splits a marked screen in the style's colors (`previewing` held through the
  split, which can run a frame later), and the style glazes it afterwards, along with the rail, the
  post, and the comment the split adds (`PanePreview.threadGlazer`). The first version kept a Glass
  preview as one pane and hid the pair with Sync's buttons, so the choice was missing there.

## What a style does not own

These look like part of a style and are deliberately separate patches, available with any style:

- **Icon sets** (`ui/icons/IconSets`, see [icon-sets.md](icon-sets.md)), **fonts** (`ui/fonts/`,
  see [fonts.md](fonts.md)), **colorful viewer backgrounds**, **views per feed**, and the
  **floating bar** (which has its own glass setting).
- **Sync's own Theme management** is Stock's settings and is left exactly as it is, so a backup
  restores into it as before.

A style may pick defaults for these, but it must not take them over.

## Traps

- **`invalidateOutline()` redraws the view, so it is never asked every frame.** Glass asked it
  of every rounded picture each frame, since the picture arrives after the row is laid out, and a
  thread, whose post draws its picture in a view called `image`, was redrawn about 110 times a
  second for as long as it was open, measured with `dumpsys gfxinfo`. The feed's cards name their
  pictures otherwise, which is why only threads did it. Ask only when what the outline is worked
  out from has changed. Count idle frames on every screen a change touches, not only the feed.
- **So does any other write, off as well as on.** `setClipToOutline(false)` redraws the view even
  where it is already false, and an icon handed the color it already has redraws too. The viewer
  ran at the display's full rate this way for as long as a picture was open, in Stock as much as in
  Glass, because the branch giving things back ran every frame. Ask before writing, on both
  branches, and return early where the style has worn nothing (`GlassLook.everWorn`,
  `Parts.nothingWorn`).
- **`all(root, name)` answers from one walk of the window a frame** (`ViewIndex`), so ask for as
  many ids as a part needs, and do not walk the window by hand. A view added part of the way
  through a frame is found on the next.

Each of these cost a round, most of them several.

**Drawing**

- **No reflections.** Highlight ovals and top-lit sheens look tacky. Glassiness is translucency,
  a fine edge, a soft shadow, and etched lines.
- **A view inflated in one mode keeps that mode's theme values.** Sync handles a change of dark
  mode itself rather than rebuilding the screen, so anything Material read from the theme as the
  view was built (a chip's surface and words, for one) stays in the old mode. Measured: after a
  switch to dark, the *Hot*, *Change view*, and *Random* chips held `#FFFBFE` under the glass
  fill, where a cold start in dark holds `#1C1B1F`. Anything of ours that is see-through shows
  this, so swap the value rather than trusting the theme.
- **A shader is drawn at the paint's own alpha.** A translucent shape drawn just before with the
  same `Paint` leaves the next one translucent too. Set the color opaque before a shader.
- **A background cannot draw outside its view.** A disc behind a small spinner has to be on the
  parent, drawn at a size of its own, or it takes the parent's shape (which was a screen-sized
  ellipse once).
- **A list's background is only redrawn when the list is.** Moving children by translation (a
  fold, an animation) does not redraw it; track what it is drawn from and invalidate.
- **A seek bar works out its track only when its size changes**, so padding given to one already
  laid out does nothing until it is laid out at another size.
- **A Material `Chip` ignores a background set from outside**, and Material's spinners and chips
  rename their setters; reach them through compile-only stubs and check them at patch time.
- **Sync paints some things opaque as it draws them** (a comment's fill). Find who paints, and
  swap that one call, never the palette method, which is asked everywhere.
- **One drawable on two views is drawn at whichever's bounds were set last.** Build a drawing per
  view. A shared wash on two coordinators of different heights stopped short on the taller one.
- **A change of dark mode repaints only what Sync repaints.** Anything of ours on a view Sync
  leaves alone keeps the old mode's colors until it is dressed again, so a change of palette
  marks everything stale (`GlassLook.dressAgain`), and the chips and the viewer are dressed afresh
  too.

**Reaching things**

- **Resource ids are the reliable handle**; class and method names are the minifier's.
- **One id can be on the screen more than once** (a subreddit's window has a second
  `recyclerView`), and a row can be the card. `GlassLook.all` walks for every match.
- **The order of the per-frame lists matters.** `CLEAR` runs first, and `wear` keeps whichever came
  first in a frame; a view worn by two lists flickers between them or loses.
- **Sheets and dialogs are windows of their own**; the activity watcher never sees them.
- **A setting read before Sync knows the account** comes from the wrong file. Ask
  `SyncUpSettings.ready()` first; `whenChanged` does nothing until there are settings to listen to.
- **Settings are claimed by prefix** on the Sync Up screen; a style's prefix must not begin like
  another patch's.
- **`GradientDrawable.getColor` is API 24**, and the app runs from 23. Remember what you gave
  instead of asking it back.

**Changing things**

- **Rows are recycled.** Anything set on a row for one post must be undone for the next; keep it in
  a `WeakHashMap` and check it each frame.
- **What Sync repaints undoes what was set from outside.** Hook the repaint, not the view.
- **A screen rebuilt while one of Sync's sheets is closing brings the sheet back.** Rebuild a moment
  after a choice made in a sheet.
- **A live switch of dark mode lags in Sync itself** (`t7.s.e()`), so one frame can mix modes; a
  restart settles it, and it is not the style's.
- **Two things dressing one view must not share the record of what they have done.** The
  floating bar starts a per-frame listener on its button the first time it sees it, deciding
  "first" from the map its glazing writes to. Code dressing buttons on screens with no bar glazed
  the same button first, as Sync painted it before the bar was on the screen, so the bar took it
  as already watched and never started the listener; the surface of actions, rebuilt a moment
  later, kept Sync's square corners. Each keeps its own record now, and the code for screens
  with no bar decides nothing until the button is attached and laid out.
- **A reader's screen is not the emulator's.** A grid that fits at 1248 pixels breaks words at
  1080 with a large font. `wm size 1080x2342` and `wm density 440` stand in for a typical phone,
  and `wm size reset` puts it back.

## The Expressive style

Expressive is built the way Glass is, in `ui/expressive/` (extension) and
`ui/expressive/ExpressiveLookPatch.kt`: `ExpressiveConfig.styled()` is its gate, its keys begin
`sync_up_expressive_`, its page is `cat_sync_up_expressive` (screen 8603, `ExpressiveScreen`),
and `ExpressiveLook` watches every screen and dresses it on each frame through `Parts`. It needs
nothing of Glass's: its value and its *Customize* row come from `Styles.add`, and Sync's sheets,
dialogs, and floating button reach it through the shared hooks, where `ExpressiveSheets.sheet`,
`ExpressiveSheets.dialog`, and `Fab.colored` are asked first and say whether they took the
window, so Glass stands back where they did. The floating bar asks
`Bars.rowHeight`, `Bars.toolbarFill`, `Bars.fabFill`, and `Bars.fabInk`; the actions over the
floating button ask `FabMenu`; the pane handle asks `Bars.paneHandle`. Each answers nothing where
Expressive is not chosen, so those patches behave as before.

| Part | How | Notes |
| --- | --- | --- |
| Colors | `ThemeColours.colour` asks `Tones.role` where Stock's own color is on *Auto*, under *Material colors* (`sync_up_expressive_colors`, `ExpressiveConfig.colorsOn`) | Material's roles worked out from the wallpaper's tonal palettes (`system_neutral1_*` and the rest, tones interpolated between Android's steps, since the surface roles sit between them). Below Android 12 it is Sync's own. Folded into `ThemeColours.hash`, so choosing the style redraws |
| The bottom bar | `Bars` per frame; the row's height through `FloatingBar.sized` | 64dp, floating or not. **Material holds the bar at least 80dp tall**, which left a band above a shorter row, so the bar's minimum height is taken away. Each item's icon container and labels are moved by translation so the pill, 4dp, and the label are centered down the item; Material lays them out at fixed paddings, so shortening the row alone put labels over icons |
| Sheets | `ExpressiveSheets.sheet` | 28dp top corners on the low container, Material's handle drawn in `section_header_view_drag_button` and raised 6dp, since Sync centers it 23dp down where the pill came within 1dp of the heading's top, rows as a segmented group. **Dressed in its first pre-draw**, the first two frames held until it is: a posted dressing ran after the sheet began sliding in, and its first frames were Sync's own see-through sheet. **A sheet from the foot runs under the gesture handle on a tablet too** (`ExpressiveSheets.underTheHandle`, from API 30): there Sync gives the sheet's window an opaque navigation bar, so the sheet stopped flat above a band of another color across the whole screen. The window's bar is made clear and the window laid out under it, and Material pads the sheet's foot itself; where the bar is already clear, as on a phone, nothing changes. **The handle is raised over a banner** with a translation in z and no outline, since the About sheet lays the subreddit's banner over it. **A selection sheet's row sits inside a holder**, so a list's items are looked into for the row. **Sync marks the chosen sort by color alone**: every row carries a `GradientDrawable`, and the chosen one is the row whose color differs from the rest (`oddOneOut`, Android 7 and later, since `GradientDrawable.getColor` is API 24). A menu, where every row is alike, has none chosen. **A sheet opened from the toolbar drops from the top** and is rounded at its foot instead, asked of Sync's sheet base through `d4()` by reflection. **A list to choose one thing from** (Change view, a list setting) holds radio rows, `abstract_radio_selection_dialog_bottom_sheet_item_text_view` beside a radio, which are grouped too, the checked one the pill. The sheet's `action_button_negative` and `action_button_positive` are pills, the high container and the primary. **A sheet that runs under the gesture handle still stops below the status bar**: `underTheHandle` lets the window lay itself out over the whole screen, which let a sheet tall enough to open all the way run up under the clock, so the sheet's `container` is given a top margin of the status bar's height (the window's own fitting does not move its frame once it is laid out in the screen) |
| Settings | `Parts.settings` | Segments 2dp apart, 20dp at a group's ends and 4dp inside. **Sync's highlight of a searched row is a square `ColorDrawable` foreground**, so `RoundedHighlight` gives it the segment's corners and inset (Glass's pieces too). **Each row has at least 12dp above and below its words** (`group`'s `roomy`, settings only): Sync's rows hold no padding of their own and rely on a minimum height, so at *Base font size* 5 the title ran against the segment's top and the summary against its foot; at smaller sizes the minimum height still decides. **Only what is missing is added, measured from where the words are** (`Parts.roomAround`): the first go padded every row to 12dp at each end whatever room it already had, which stacked on the minimum height and on the preference library's own padding in this bundle's rows, and made a page like *Floating button* half as tall again. The highest line's top and the lowest line's foot are read each frame from the row's text views (not its switch or a field), and padding is added or given back until each gap is 12dp. Sync's two push rows on Messaging have layouts of their own with no title view, so they are named (`preference_push_check`, `preference_push_access_upper_wrapper`) |
| A settings page scrolled under its toolbar | `AppBars`, and `ExpressiveLook.statusBand` from the shared hook on the coordinator's `n0` and `l0`; the band under *Status bar and navigation bar* (`sync_up_expressive_app_bars`), the settings toolbar and its scrim under *Settings as groups* | The surface container, Material's scrolled top app bar, where Sync paints a flat gray. **Sync paints that gray in three places**: `MaterialYouToolbar`'s own `Paint`, the collapsing toolbar's scrim (a `Drawable` field), and the coordinator's band under the status bar. Each is found by type. A paint left in the page's own color is the bar at rest and is left alone. The band is set again from an animation between the hooked calls, so it is answered before every frame too |
| The sort chip as a split button | `SplitSort` | The cut sits midway between the end of the words, read off the chip's layout, and the arrow, 23dp from the chip's end. A fixed distance from the end cut through the *t* of *Hot* |
| Shaped icons | `Avatars` | Material's 9-sided cookie: broad, round lobes and narrower notches, `1 - 0.12 * notch^1.7`. A plain cosine made pointed lobes that read as a badge |
| Pressed shapes and votes | `Morph`, a `Drawable` with Material's springs | Fast spatial (0.6, 800) for shape and fast effects (1, 3800) for the state layer, stepped in `draw` from the frame time. Votes read `GlassVotes.isVoted`, which Sync's `f(Z)` hook records in every style. A cast vote's arrow takes `onSecondaryContainer`, the color made for its half's fill (`Votes.inkOnTheFill`), where Sync's orange sat beside a score in the theme's color. **Sync's vote flash is hidden while the halves are worn** (`holder_card_generic_buttons_expand`, at alpha 0): an orange disc revealed from the arrow and cut flat at the strip, the old square shape showing through at every vote. **The half fills on the tap**: `GlassVotes.tapped`, from Glass's hook on `performAnimatedPostAction`, colors the vote at once for Expressive's halves as well (`ExpressiveConfig.votesOn`), without Glass's ripple and haptic; Sync otherwise says it only after its own arrow animation, a moment the half sat unfilled |
| Loading | `Loading`, `Spinners` | Material's seven shapes as distances from the middle at each angle, since Sync carries no `RoundedPolygon`; every one is star-shaped about its middle, so morphing is moving between two such outlines. In pull to refresh's circle it is the circle's image; over Material's spinners it is laid in the view's overlay, with their colors made clear through `s` and `u`, which cannot be read back, so a spinner already on the screen keeps clear colors until it is made again |
| The floating button's menu | `FabMenu`, called from `ExtraFabActions.build` | The actions' column has no background, and the floating bar's rounding and clipping of it are skipped, which cut the pills. **The column leaves 10dp past the button's end and foot**, and is moved by as much: the screen clips the column to its bounds, so a column ending where the button ends cut its shadow off square |
| The floating button across a change of light and dark | `ExtraFabActions.restyle`, from `ExpressiveLook.dress` whenever it redresses afresh | The button's parts are built in the mode's colors and rebuilt only when their key (which holds `Bars.fabFill`) changes, which nothing asked about as the mode changed while the app ran: Sync repaints its bar at once, and the button kept the other mode's fill, with an icon Sync had already recolored, so a light button with a light icon or a dark one with a dark icon, for several seconds. The style now asks every button on the screen to check its key as it redresses |
| The floating button's menu, opened on tap | `FabMenu.closes`, from `ExtraFabActions.build` | Where *Menu opens on tap* is on and there is more than the button's own action, the items are `GONE` until the button is tapped, the button shows `outline_add_24` whatever its own action is (an action's own icon, Saved say, turned into the close icon and read as Saved opening a menu), and the button's own action is the item nearest it (`ExtraFabActions.ownItem`, named from Sync's `array/fab_labels` where none of ours is chosen). Open, a clear view over the window's content takes any other touch and closes the menu, letting a touch on the column through. **It is not added beside the button**: Sync's coordinator moves its floating button for a new child, and the menu followed it off the screen. **The column's height changing keeps its foot where it was** (`Its.height`): Sync lays its button out about 220px lower for the one frame a neighbor changes size, and following the button at once in that frame dropped the menu off the screen for a few frames as it opened and as it closed; a jump of the button's own is still waited out for four frames. **The icon turns, not the button**: the showing icon turns an eighth in a `RotateDrawable` (a plus turned an eighth is a cross, and back) and the other icon takes over as it lands. **A plus is left turned, as its own cross** (`FabMenu.isPlus`, read off the drawing, since every icon set draws its own): `outline_close_24`'s arms are 41% longer than a plus's, so the cross taking over snapped larger as the turn ended. Any other icon still hands over to the close icon. Turning the view turned its rounded square with it, as a spinning diamond. **The floating bar makes room only for actions laid along it**: an open menu is as wide as its longest name, and the bar shrank to it |
| Toolbar menus as dropdowns | `ToolbarMenu`, from `ExpressiveSheets.sheet` where `d4()` says the sheet drops from the top, **or the sheet is a sort** (`ExpressiveSheets.isSort`: a heading ending ` sort`, or a span sheet, whose arguments carry `current_sort`) | **A sort opened from anywhere drops down from the button pressed** (issue #84): Sync notes every touch in an activity (`BaseActivity.U`/`T`) and each sheet copies the last into `N0`/`O0` as it is made, so `ToolbarMenu.pressedAt` takes the deepest clickable view under it anywhere in the window — the feed's chip, a bottom bar or rail button, the floating button's action, the comment bar's *Sort* — where the toolbar's own path looked only in toolbars. Choosing Top opens the span sheet with the same touch, so it drops from the same button. The new buttons press Sync's own `menu_sort` (`Sorts`), so in Stock and Glass they open Sync's sheet and nothing about the sort is ours. Sync's sheet is still made and kept, at alpha 0 with no shade, and a menu is drawn in its window under the button that was tapped: the sheet keeps the touch that opened it in `N0` and `O0`, read by reflection, and the toolbar's clickable view under that point is the anchor. **Each choice hands Sync a real touch** at the row's middle, dispatched into the sheet: Top's arrow is not clickable, and calling a click did nothing. **The sheet is clear, never hidden**: Top's arrow closes the sheet and opens another with the spans, and Sync opens the next only once this one has finished closing, which a hidden sheet never does. A clear view over the sheet takes any touch outside the menu and cancels the dialog. The menu is sized again on its first frames, since the Fonts patch gives its words the app's font once they are attached, after it was measured. **The sheet's window animation is answered with none** (`ExpressiveSheets.windowAnimation`, injected before `s9.f.J1` writes `TopsheetCustomAnimation` into the window's attributes, for a sheet the menu has taken): the window sliding down from above carried the menu over the toolbar's buttons as it opened, and showed the hidden sheet through as it left. It is also set to none once the menu is shown, and the sheet is made invisible before the dialog is cancelled. **The room above and below leaves out the status and navigation bars**, so a menu opening upward from a card's chevron no longer grows under the status bar. **A choice can leave the sheet open**: More actions' *Sort* opened the sort sheet over it on a Fold, and *Choose actions* opens the editor over it, and the clear sheet's window, its menu already gone and every handler waiting on Sync to close it, then took every tap until the app was closed. `ToolbarMenu.choose` looks again for 1.5s after a choice: a sheet still open is closed where another window has taken focus, and given its menu back otherwise. A tap outside or Back closes the sheet at once while the menu is already leaving. **Sync's way back from a sort's spans is a row reading `...`**, drawn as a cascading menu's way back: a turned chevron, *Back*, and a divider under it. **Where any row has an icon, every row keeps the icon's room**, *Choose actions* too, so the words start in one column; the spans, which have none, stood left of *Back*, and *Choose actions* left of the rows above it. **The menu's window draws nothing behind the navigation bar** (`setNavigationBarColor(TRANSPARENT)`, and no contrast scrim from API 29): an opaque bar left a band across the foot of a page that runs under the gesture handle **The sheet behind a menu is dismissed, never cancelled** (`ToolbarMenu.gone`): Sync's sheets ask Material to dismiss with an animation (`BottomSheetDialog.u(true)` in `s9.f.J1`), so a cancel slid the invisible sheet off the screen and then played the window's exit, and the window took every touch meanwhile: measured at 520ms on a Fold from a tap outside to the window's removal, with the chevron left turned and the page not scrolling. Dismissed with no window animation, the window goes a frame or two after the menu's own exit. **The navigation bar is cleared again once the sheet shows**: Sync colors the sheet window's bar as it starts, after the menu has taken the sheet, which drew an opaque band across the foot of the screen in dark mode on a Samsung; the emulator's bar never showed it. **A setting of its own since issue #84, not Expressive's** (`sync_up_menus_dropdowns`, on the Style page, off by default): `ExpressiveSheets.sheet` asks it before it asks the style, so Stock and Glass drop menus down too, and a sheet it does not take goes on to the style chosen. Expressive holds it on through `StyleLocks` like the font, and a locked switch shows the value held (`SettingsRows.showTheValueHeld`, with the library's own listener taken off first, since it would save the style's value as the reader's). The menu's colors are the style's (`ToolbarMenu.Ink`): Expressive's palette, the glass sheets' pane, frost, and accent (`GlassSheets.menuPane`, `menuChosen`), or Sync's own card color, text, and highlight in Stock (`gb.i.g`, `E`, `L`, `r`). A card's chevron drops down in Expressive alone, since `Cards.lastChevron` comes from Expressive's split button. **Every menu, not only the sorts** (`ExpressiveSheets.isMenu`): any of Sync's `AbstractSelectionDialogBottomSheet`s (about 35: options, Copy, Share, Filters, the flair list), its `AbstractRadioSelectionDialogBottomSheet`s (Change view, a settings list), `PostMoreBottomSheetFragment`, and the actions grids, opened by a tap. Confirmations, inputs, progress, searchable lists, the Explore panel, rules, wiki, and tables stay sheets. **A sheet's own button is a row at the menu's foot** (`footRow`, `action_button_positive`: Change view's *Customize view*), since a button is never read as a row. **A radio sheet's chosen row is its checked radio** (`checkedIn`). **A menu chosen from a menu drops from the row chosen** (`chosenAt`, kept 1.5s): the menu it came from had gone, so the page under the finger was what it dropped from. **A list that loads waits for its rows** up to five seconds, then gives the sheet back. |
| Views | `Rows` (List, Compact, Smaller cards), `Cards` (Cards, Small cards), `Cards.slides` (Slides), in `Parts` | One switch per view, `sync_up_expressive_view_*`, each restyling that view where it stands, so a reader can change none, some, or all of them. A row's view is told by the holder found through its params (`PillTarget.holderOf`) and its layout. **List and Compact are the same holder**, `CompactHolder`, drawn from two layouts, so they are told apart by `holder_list_more_wrapper`'s orientation, side by side in List and stacked in Compact; going by the holder put every List row under the Compact switch. A `holder_list_root` card is Smaller cards, `SmallCard*` against `Card*` for the cards, and only in a `PostsRecyclerView`. List and Compact rows wear a container fill of ours, 16dp, inset 12dp, and List's thumbnail, which runs to the row's edge, is stretched to the row's full height and cropped (Sync's is a 72dp square at the top of a frame that grows with the title, so a long title left an empty block under it), and the layout round each, which Sync paints its card color as wide as the list, is cleared, or it shows as a band behind every row; a card is cut to its corners by its outline and **its background is never replaced**, since Sync colors it as it binds. Under a card the buttons are rebuilt from Sync's own: the arrows as a connected group with the score between them, the count as a pill that opens the thread, the title and the line under it starting where the card's other words do: 10dp in Cards, where the flair and a post's text start, and Sync's own inset in Small cards, with nothing above so the title's top meets the thumbnail's (16dp put the title out of line with both), the button row set in 4dp at both ends, since the menu's half ran to the card's edge while the vote group stood 8dp in, and save and the menu as a split button whose dots are `outline_expand_more_24` in a `RotateDrawable`, turned while the menu is up. **The chevron is kept, never made again**: the row is dressed again whenever Sync touches a button, as the menu opens, and a new chevron at the end of its turn replaced the one being turned, so no turn was seen. Everything is noted per row and put back |
| The post in a thread, drawn with a card's buttons | `Cards.threadHeader`, under *The post in a thread* | Outside Slides the thread's post uses `holder_card_generic_buttons`, the cards' strip, and only its votes were dressed. Save and the menu are the cards' split button there too, the menu a chevron, so its menu drops down from the chevron as a card's does, where the full *Post options* sheet came up |
| The post in a thread | `Cards.slides`, from `buttons_wrapper_right` | Slides and a thread's own post share one strip, `buttons_wrapper_left` (Sync's voting and comment chips) and `buttons_wrapper_right` (save and the menu). The chips become pills; save and the menu are joined at the cards' width, 44dp, with no margin between, as the same split button. **Every control is 40dp tall**, the cards' height: Sync's are 32dp, and `buttons_wrapper_right` is a fixed 32dp that cut the foot off taller buttons, so it is made 40dp as well. Each height is given back off the style. **Each chip is cut to its pill** (an outline and `setClipToOutline`). **The score chip is the cards' vote group** (`ChipVotes`): Sync's `VotingChip` is one text view, its arrows the left and right compound drawables (`getCompoundDrawables`, since `getCompoundDrawablesRelative` answers nothing for drawables set as left and right), so three segments are drawn behind it, each arrow centered in its own, and the gap Sync leaves between an arrow and the score is widened to the chip's padding and 12dp more (`setCompoundDrawablePadding`), so the score has room inside a segment that grows with it, and the post's `Z()` (upvoted) and `W()` (downvoted), read from the chip's one field of the post type, fill an arrow's segment. Sync's press is its foreground ripple turned to the vote's color in the whole chip, a square-cornered shape at every vote; **Sync reads which half was tapped only where the foreground is a ripple**, so taking it off stopped every vote, and it is a ripple masked by a clear `ColorDrawable` instead, which Sync colors and which never shows. The half to be voted shows a state layer on its arrow's segment, from a touch listener that returns false; Sync's own split is the chip's middle. Which of the two it is comes from the list it is in: a `PostsRecyclerView` follows *Slides*, anything else *The post in a thread* |
| Stepped replies | `Threads.startOf`, `Threads.stepped`, under *Stepped replies* (needs *Comments*) | A reply's segment starts as much further in than a top-level comment's as its words do (`indentOf` less the list's least indent), so the nesting is read from where each row starts. Sync's indent lines are then not drawn at all: `GlassLook.indentLine`, the one `drawRect` they go through, returns before drawing. Off, the segments run the full width and the lines are clipped to them as before |
| Joined replies | `Threads.joined`, `Threads.shape`, under *Join replies* (needs *Comments*; off by default) | A thread's segments meet with no 2dp gap and square inner corners, and `Segments` draws the thread as one `Path` (a union, so no seam shows while rows move) with a faint `outlineVariant` hairline between comments. Without steps the line starts at the reply's indent line, `indentOf` less 4dp, as Glass's `ThreadPanes` does. Starting it exactly where Sync draws the indent line, so the two met in a corner, was tried and taken back out: it looked worse. The line is `outlineVariant`, opaque and a dp thick; at 60% (50% in dark mode) and half a dp it was too faint to see. Stepped, a row's corner that stands out past its neighbour's start is rounded (12dp, or half the step) and the inside corner is filled with a fillet, so the staircase reads as one shape, and each line starts 16dp into the narrower of the two rows, where the words begin | **While a thread folds**, the rows being folded away (`CollapseAnimation.isLeaving`) are left out of every other row's choice of corners, and the comment over the fold rounds its foot in step with them fading (and squares it in step with replies fading in as a thread opens), so its corners no longer snap at one end of the fold or flip between round and square from frame to frame, and each segment is drawn at its row's own opacity, so a folding comment's segment fades with its words rather than standing as a box over the comments rising to meet it. **The replies no longer drop before folding**: the fold keeps the gap above the next thread rather than pinning the replies against it (`CollapseAnimation.settle`), so the parent and its first reply no longer move apart on the first frame. **Indent lines stop short of a thread's rounded ends** (`Threads.clipLine` clips to the straight part of the segment as well as its shape), where the last reply's line ran down into the rounded foot.
| A website preview's panel | `Threads.previewPanel`, asked by `WebsitePreviews.saying` | The smaller preview shapes (*Row*, *Wide row*) draw a rounded panel behind the picture and the address in the color Sync dressed its card in, which is `gb.i.g`: in this style that is the comment's own segment, so the panel vanished and the row read as an address floating in the comment. It is the high container in light mode and the highest in dark, a step above the segment, the way the actions row is. Sync's own *Copy code block* row is drawn by Sync and still disappears into the segment in dark mode |
| The buttons under a row | `Votes.strips`, under *Votes* | `holder_list_expanded_wrapper`, the buttons List, Compact, and Smaller cards open under a post, is the comment actions' connected group (`ButtonGroup`). In List and Compact it is lined up with the row above it, a rounded card of its own (`holder_list_wrapper`'s margins); in Smaller cards it sits 8dp inside the card |
| Comments | `Threads`, and `Styles.commentFill`, `commentBand`, and `commentHighlight` in the shared hooks | Each comment a segment of its thread's group, drawn as the comment list's background from where each row is drawn, 2dp apart, the thread's ends 20dp. **Threads are at least 8dp apart, as a top margin on the row that begins one** (`Threads.apart`, worked out each frame since a recycled row can begin a thread in one place and be a reply in the next; the row under the post keeps its own). The first and last segments of a thread are drawn flush with their rows, so with Sync's *Top level comment padding* (`comments_top_level_padding`) off, one thread ran straight into the next, and with every thread collapsed the page read as one block. **Only what is missing is added**, measured from the room Sync already leaves between the rows: a fixed 12dp added on top of Sync's own padding, where that was on, set the threads far apart. **Never while the list animates**: a margin changed mid-fold sends the list into another layout, which restarted the collapse from elsewhere (it played twice, the comments below jumping back) and nudged the comments below before a thread opened (#78). `Threads.apart` returns while any row is moved, faded, or clipped, or a layout is pending. It only shows where comments arrive during the fold: collapse a thread that runs off the bottom of the screen, and the next thread was not drawn at all until the fold ended, then popped in, with *Top level comment padding* on or off. Folds of a short thread, whose neighbors were already on the screen, looked the same on both builds, which is why it took a round to reproduce. Logged on the old code, six folds with the padding off made 288 margin changes mid-animation. A margin that does have to change at rest (a row arriving with the margin of what it was last used for) slides the rows it moves home over 150ms rather than snapping them. **The top row on the screen is never changed**, since nothing above it is laid out to measure from: taking its margin away as the row above scrolled off moved the list by 8dp, which brought that row back, and a slow drag over collapsed threads with the padding off went back and forth on the spot (#95). Measured from a 60fps recording of a slow drag, as the list's movement frame to frame: a step back of about 8dp every few frames before, none after. A smaller segment instead of a margin would have cut into the room above the author's name. The comment's own fill and indent band are made clear by the shared hooks, which Glass's panes use too, so neither style needs the other in the build. **Sync's highlight of a tapped comment is `CommentRow.draw`'s own rectangle**, drawn after the row over its whole width: no view's background changes on a tap, measured by logging every background in the row. The two `drawRect`s there are answered with the segment's shape; the row is the register straight after the five a `drawRect` takes, so the call is widened by one to hand it over. **Sync's indent lines run the comment's whole height**, which took the first of them out past a thread's rounded foot, so each line is clipped to the segment, saved and given back around the line alone (`GlassLook.indentLine`, the one `drawRect` the lines go through, asking `Threads.clipLine`); `Styles.commentDrawing` and `commentDrawn` only note which row is drawing, read from the helper's one `View` field. **The clip is worked out from where the list lays the row out, never from what an animation is doing to it**: the collapse animation clips and moves rows as they fold, and a row's drawing is recorded once and replayed, so a clip read off one of those frames stayed with it, and clipping the whole of the helper's drawing left rows blank after a thread was folded and opened again. A row whose corners change (it becomes or stops being a thread's first or last) is drawn again from `Threads.follow`. **Where the thread is a column**, a thread opened on its own in tablet mode with its rows clear of the list's edges, the post at its head (`holder_card_generic_wrapper`) is cut to the groups' edges and rounded 24dp (`headerInTheColumn`), its buttons brought in 8dp more so the cut does not take the chevron's edge; on a phone it runs edge to edge as the page's header and is left so. The actions row (`comment_actions`) is a connected button group (`ButtonGroup`, one drawable on the row read from where its buttons are laid out, so a button Sync hides takes its segment with it): each button its own segment on the high container, the highest in dark mode, 2dp apart and 40dp tall, round at the group's ends and 8dp between, and a cast vote filled in the secondary container and rounded all round, its arrow inked as the post's halves are. Where *Controls alike in every view* matches colors, every other icon in the row takes the arrows' color at rest too, or the arrows read as a different gray from their neighbors; a saved bookmark is Sync's gold through the same color filter, told by its filter differing from the row's other buttons, and is left as Sync drew it. It is drawn again when a vote changes, which Sync does without laying anything out. It starts where its comment's words do (`followTheIndent`, read each frame since a row is bound again at another depth): at a fixed 16dp it ran across a reply's indent and cut its line. **Sync pads a comment's row by its *Padding style* alone** (`comment_padding`; the helper's `(IIZZ)V` method, `depth × indent + side` on the left and `side` on the right): 16dp for the Material choices, 8dp for minimum, 10dp for *Sync classic*. Against a segment inset 8dp that left the words 8dp from its edge at best and flush with it at worst, so `Styles.commentPadded`, called after that method's `setPadding`, makes each side up to the inset and 16dp more (`Threads.padded`), never less than Sync's; Sync pads the row again on every bind, so it never adds up |
| The inbox | `Rows`, kind `MESSAGE` | Each `holder_message_card` in `fragment_messages_recycler` as a rounded card on the container, as a List row is |
| A profile's comments | `Cards.profileComments` | Sync draws one from a layout per view, each with the id `root`, in the feed's own list, and it is dressed as that view's posts are, under the same switch. In Cards, Small cards, and Smaller cards it is a `CardView`, cut to that view's corners by its outline (24dp in Cards, 20dp in the other two; Cards and Small cards share the layout, so Sync's default view says which, and Smaller cards' has no margin round its words), its background Sync's. In List and Compact it is a flat `ContentBackgroundLinearLayout` run edge to edge between rules, and it wears the rows' rounded container, inset 12dp and 3dp apart. Slides' is flat, as its posts are, and is left alone |
| Writing | `Composer`, from the frame's dressing and from `Styles.composer` | The post composer is found by `formatting_wrapper`, whose form is its ancestor `wrapper`: its rows go through `Parts.group`, Sync's 1px dividers become invisible 16dp gaps, the title and the text lose their underlines (the padding put back by hand, since taking a background takes its padding), the switches lose their vertical margins and gain 16dp of padding, and the formatting row is a pill with 8dp of margin. **A reply is written in a window of its own**: `EditFragment` is a dialog fragment, so the screen's own pre-draw never reaches it, and its view is dressed on a pre-draw of its own, from `EditFragment.o2`, a hook now in the shared style hooks that Glass's composer goes through as well. **Keep the dividers in a map of their own**: the test that finds a divider again (once it is 16dp tall) asked whether it was noted, and the switches were noted in the same map, so they were made into gaps |
| Search results | `ExpressiveSheets.searchResults`, from the sheet's dressing | `bottom_sheet_subreddits_recyclerview` is grouped on its own pre-draw for as long as the sheet is open, since it is filled again on every key: a row holding `subreddit_textview` is a segment, anything else stands between groups, through `Parts.group`, which the settings pages use. Sync's thin dividers are its own view class, so they are found by shape (childless, as wide as the list, 2dp or less) and hidden while the style is on **The list runs on under the gesture handle** (`ExpressiveSheets.underTheHandle`): the sheet reaches the foot of the screen, but a layout inside it held the list above the navigation bar as bottom padding (54px on the emulator), so rows were cut off along a line over the handle as they scrolled, with the sheet's plain ground below, which read as a band. That padding is moved onto the list, worked out afresh each frame since insets arrive more than once, and the list stops clipping to it, so the last row still rests above the handle |
| The pane handle | `PaneSplit.Handle.onDraw`, `PaneSplit.gutterDp` | A 24dp gap only in Expressive; Stock and Glass keep 12dp |
| Editing actions | `ActionsEditor.feed` and `.thread`, standing in for `m.e.e()` (the pop-up's show) in `ActionsBottomSheetFragment.showMore` and `CommentActionsBottomSheetFragment.showMore` | Sync's menu is built as before, and every switch hands Sync's own `MenuItem` to Sync's own listener, found on the pop-up by its type (`m.e$d`), which writes the setting, adds the action to the order or takes it out, and redraws the grid. **Each sheet has a register of its own**, `t7.b` (the feed's, `actions_new`) and `t7.h` (a thread's, `new_comment_actions`), alike in shape: `h(n)` the name, `d(n)` the icon, `e().c()` the shown actions in order, `e().k()` writing it. A new order is written into that list and saved, and the grid redrawn through the sheet's `recyclerView`, which is not public, so it is read as a declared field. **The menu and the register disagree about two names**, *View* for *Change View* and *Recently viewed* for *Recents*, so an item is matched by name with those two as aliases and shown with the fuller one. A row is dragged by moving its neighbor to its other side, so the row under the finger never leaves the window. Shown through `OnScreen.shown`, which also hands it to the style's dialogs, so the window is cleared again afterwards. Off, or in another style, Sync's pop-up is shown |
| Dragging an action on More actions | `ExpressiveSheets.liftWhileDragged` | Sync's grid, `recycler`, moves the held cell with the finger and raises its elevation, and draws nothing under it. A cell away from its place and raised stands on a rounded `containerHighest` until it lands. Scaling it up as well clipped it against the grid's top |
| The navigation bar | `AppBars.footer`, under *Status bar and navigation bar* | The page's surface wherever no bottom bar is above it. Sync paints it the bar's color on every screen and a flat gray in the settings, so the inbox, a thread, and every settings page ended in a band that read as the page cut off. Where `SyncBottomNavigationView` is shown and not slid more than half away, it takes the bar's own color: Sync paints its bar the moment the system turns dark or light and colors the navigation bar from its own reading of the mode, which lags a live switch, so a light strip stood under a dark bar until a restart; a clear navigation bar is the floating bar's and is left alone, and so is the viewer's |
| The foot of both panes in tablet mode | `FloatingBar.railUnderTheHandle`, from the rail's pre-draw | While the rail floats, in every style, and in Expressive whether it floats or not (with *Bottom bar and side bar* on, `ExpressiveConfig.barOn`), the window is laid out under the gesture handle (`underTheHandle`, as the floating bottom bar does on a phone), so the feed and the thread run on to the bottom rather than stopping flat at a band. The rail's bottom margin and the bottom padding of the second pane's `chips` (the open posts' tabs) grow by the stable bottom inset, and both are given back as the rail stops floating |
| The post beside the feed | `AppBars.secondPane`, under *Pane handle* | `second_pane`'s child clipped to an outline wider than it by a corner, so the two corners facing the feed round at 24dp, as Material's side sheet does, where it was a square block |
| A new message | `Composer.dress`, under *Writing a post* | `fragment_edit_messaging_wrapper` (who it goes to, and the subject) as a group of two segments, 8dp under the toolbar, in place of two bare underlined fields; the message's own words (`editor_input`) are padded to start where the fields' words do |
| The account switcher | `ExpressiveSheets.accounts`, from `Styles.accounts` on `AccountPickerFragment.T1`'s returns | The card 28dp on the high container, its 2px hairlines 8dp gaps, and its rows two groups of segments on `surfaceBright`: the rows inside `fragment_account_picker_accounts_wrapper` with *Add account*, then *Profile* and *Settings*. Accounts are added after the view is built, so it is dressed again on any frame the account rows change. The hook moved from the Glass patch to `styleHooksPatch` |
| A thread's search | `ExpressiveSheets.commentResults`, each frame of the sheet | `bottom_sheet_comment_search_recycler`'s results as the thread's comments are: the `search_divider` rules gone and each `comment_row_base` a segment rounded 20dp, 8dp in and 2dp apart, its padding brought in by as much so the words stand where a comment's do. Its handle is a `DragButton` with no id, found by class and drawn as the other sheets' |
| An album | `Viewer`, under *Viewer controls* | The navigation bar is the viewer's ground (`activity_image_root`'s color, read each frame since it follows the picture), where Sync left an album's black, a band across the foot of the picture's color. The overview's tiles (`image_view_wrapper`, a flat `#FF444442` square) are rounded 12dp on the dark high container, the picture in the middle of its tile |
| The viewer's details | `Viewer`, under *Viewer controls* | The row of buttons (`image_bottomsheet_peek_area`) is brought in 12dp from each side, or the HD button stood against the panel's edge once it was pulled up. No panel while the sheet only peeks: the controls float over the picture, as a player's do. `image_bottomsheet_content` wears `Viewer.Pane`, which draws nothing until the sheet is pulled up past its row of controls (`Viewer.pulledUp`, from the sheet's top in the coordinator) and then fades the opaque dark low container in, rounded 28dp all round and inset 8dp from the sides and the foot. The content is padded 16dp more at its foot, or the row of actions sat 8dp from the panel's edge. A sheet squared off at its foot read as cut off, since Sync stops it above the navigation bar and leaves a band of the backdrop under it. The five `image_action_*` buttons are pressable like the viewer's others |
| Slides as cards | `Cards.roundSlide`, under *Rounded slides* | Each slide's row (`root` under the posts list) wears a card of the container, 24dp, **drawn set in 6dp from the row's edges rather than by narrowing the row**: Sync sizes a slide's picture frame from the full width as it binds the row, and narrowing it fitted the picture inside a frame too tall for it, leaving a band above it. The card is a drawable of ours with no padding, since an `InsetDrawable` reports its insets as padding and took the place of the row's own. **The picture's corners are Sync's painted ones, recolored**: `ImageFrameLayout` rounds its picture by painting the corners in the feed's color from a painter it holds (`jb.c`, called after it draws), and a video under it is a surface no clip reaches, so clipping took the corners away and painting over them was painted over in turn. That painter is swapped, by reflection on the field of its type, for one in the card's color (a `Proxy` of `jb.c`), and Sync's given back with the row (issue #88) |
| The subreddit banner | `SubredditBannerPatch.shape`, under *Rounded banner* | The strip is set in 12dp from each side and cut to 16dp corners, only changed when that does (issue #88) |
| Spinners in windows of their own | `Spinners`, dressed from `ExpressiveSheets` | A sheet and the peek are windows of their own, so the activity's per-frame dressing never reached their spinners: the peek's (`dialog_fragment_image_preview_progress`) and a list sheet's (`abstract_radio_selection_dialog_bottom_sheet_progress_bar`) stayed Sync's. Both are dressed from the hooks that already dress those windows. **A framework `ProgressBar` draws its own spinner under anything laid over it**, so its tints are made clear while the loading indicator is worn and given back after; Material's indicators are cleared through their colors as before. A web page's loading bar (`webview_progressbar`, 3dp) is made 8dp while the wave is worn, since a wave needs height, and given its height back |
| The video's slider | `Viewer`, under *Viewer controls* | `image_gif_seek_wrapper` is anchored by Sync to the sheet's top edge and centered on it, so the bar sat inside the row of buttons. Most of its padding is taken away (6dp above, none below), which lifts the bar to about 12dp over the buttons' icons. **The strip is centered on the edge, so padding moves the bar half as far**: 28dp below left a gap of about 22dp, which read as the slider and the buttons being unrelated. Its sides are brought in 6dp more, so the track's ends line up with the row of buttons. **As the details are pulled up, the strip rises clear of the panel** (`translationY`, by `Viewer.pulledUp`), its handle's foot 8dp above the panel's edge, since the panel's edge comes in exactly where the track is and it ran along the panel's border. Sync's padding and the translation are given back off the style. **Under *Wavy video position*** the part played is a wave 4dp thick, 3dp high, and 24dp long, easing in from the start and moving as it plays, and the rest a flat line of the same thickness: Sync sets the slider every 30ms while a video plays, so the wave moves on its own and stands still when it is paused (issue #88) |
| Callouts at the top of the settings | `Parts.callouts` | Sync's *big update* card and our alerts sit in two `FrameLayout`s that wrap the card, so the card stopped about 150px short of the groups' right edge. Each layer from the list's row down to `tooltip_card` is made `MATCH_PARENT` and given back off. Its corner radius is left: `CardView`'s setters are renamed in the app |
| A subreddit's About sheet | `Avatars`, from the sheet's dressing | `section_header_view_subview` in the cookie shape, as the header's `subview` is |

**A style can hold settings that belong to other patches** (`settings/StyleLocks`). Expressive
declares `sync_up_font` as `google_sans`, `sync_up_icon_set` as `material` (Material Symbols
Rounded, which Material 3 Expressive draws in), and `sync_up_bar_shape` as `pill` as it starts
watching. **Every view wears the same vote and comment icons in Expressive**: Sync draws a slide's
chips with chevrons and a round bubble (`ic_navigate_previous`/`next_white_24dp`, which its comment
navigation bar's Next and Previous buttons also draw, so they cannot be replaced by name) beside
cards whose buttons are arrows and a square bubble, so `ChipVotes.icons` gives the chips the cards'
drawables, `outline_arrow_upward_24`, `outline_arrow_downward_24`, and `outline_comments`, which the
icon sets stand in for, and the cards' comment pill wears `outline_comments` too. With *Controls alike in every view*
(`sync_up_expressive_matching`) on *Icons, colors, and type*, the chips also take the cards' 14sp
medium type and colors (`ChipVotes.look`), and an arrow not voted is inked in `onSurfaceVariant` in
every view (`Votes.inkOnTheFill`, which keeps Sync's own filter to give back); *Icons only* keeps
the icons and leaves Sync's colors and type (`ownLook`), and *Off* gives the chips Sync's own
icons as well (`ownIcons`) and the cards' pill its former `outline_mode_comment_24`.
While the style is chosen and its *Use the style's choices* switch (`sync_up_<style>_locks`) is
on, every read through `SyncUpSettings` answers the style's value, and `SettingsRows.drawEnabled`
draws the key's own row faded, saying the style sets it, and answering no tap. **Turning the
row off is not what stops the tap**: the font's row and then the icon set's both still opened their
pickers while locked, because a row with a tap handler of its own (`Preference.A0`) still had it
run. `SettingsRows.showTheLock` therefore also takes the tap off the drawn row, posted, since it
runs at the start of the row's binding and androidx sets the tap after; Sync's binding gives it
back on the next draw, which is how lifting the lock restores it. A row with its own handler also
asks `StyleLocks.locked(key)` at the top of that handler. **Check both on a device for every
setting a style locks: tap the locked row, then lift the lock and tap again.** Nothing is
written, so the reader's own value comes back with another style. Anything caching a locked
value has to listen for the style changing as well as the key: `Everywhere` does for the font.

**Traps found building it**

- **Measure where a color comes from before answering it.** The settings toolbar's gray was put
  down to Material's lifting app bar, then to the collapsing toolbar's scrim, and answered there
  twice with nothing changing. Logging every view under one point of the toolbar, with each
  background drawn into a 1x1 bitmap and every `Drawable` and `Paint` field read by type, named
  `MaterialYouToolbar`'s own paint in one run.
- **`findViewById` searches every descendant**, so a test for a row by a view inside it counts
  every wrapper around the rows as a row too, and the list is never reached. A row is also
  clickable, which its wrappers are not.

- **A background's padding becomes its view's.** An `InsetDrawable` used to draw the 2dp gap
  between segments reported its insets as padding, which took each row's own padding away and
  shortened it, and a sheet measured for the taller rows then floated above the bottom of the
  screen. `Gap` is an inset drawing that says it has none.
- **`java.util.function.Supplier` is API 24**; `ExpressiveLook.Making` stands in for it.
- **Two things dressing one view each frame redraw it for ever.** The feed redrew continuously,
  232 frames in four idle seconds against Stock's none, and `uiautomator dump` failed because the
  window never went idle. `Press` dressed save and the menu as pressable buttons, then `Cards`
  dressed them as a split button, and each saw the other's work as a change. A view one part
  owns is skipped by the other (`Cards.owns`). Count idle frames after any change to a row:
  `dumpsys gfxinfo <pkg> reset`, four seconds, and `Total frames rendered` should be nought.
- **A menu standing in for a sheet has to close as Material's does**, a quick fade and shrink,
  and Back has to close it: Back reaches the sheet's window, not the menu, so a key listener
  and, from API 33, the window's `OnBackInvokedDispatcher` both answer it.
- **A parameter named `app` hides the `app.morphe` package** inside that method, so a fully
  qualified name there fails to compile; import the class instead.

## Testing a style

Everything in the [new patch checklist](new-patch-checklist.md), and these, which a style needs
more than most:

- **Every value on its own, then combinations.** `test/device/settings_combos.py` writes settings
  straight into the account's file and opens the feed, a thread, the viewer, and Settings for
  each, checking the log for crashes and freezes and keeping a screenshot of each screen. Add the
  style's keys to its `DOMAIN`, then run `one` and a few `random` batches, and **look at the
  screenshots**: a style's faults are mostly ones that do not crash. Keep runs short if memory is
  tight; a long background run can be stopped by the host.
- **All six view types**, **light and dark**, and **tablet mode**, which is a different app, not
  a wider one.
- **The thread**: collapse and open a comment, scroll, and turn colorful indents on.
- **The viewer**: a video (the scrub bar and the gesture overlay), a picture, an album, and the
  spinners. A spinner only shows while something loads; a throttling proxy set with
  `settings put global http_proxy` holds a download open, and pictures with a cached preview open
  too fast to see one.
- **Switching style while the app runs**, both ways, with nothing left behind in Stock.
- **Backup and restore**, with every key of the style changed between the two, and an older backup
  restored over the new build.
- **On the latest Android emulator** as well as the phone to hand.
