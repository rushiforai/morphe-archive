# Icon sets

The **Icon sets** patch replaces Sync's icons with one of nine open source sets, chosen under
*Settings → General → Icons*, and changes them while the app runs. This guide is what was learnt
building it, and how to add a set or replace another of Sync's icons.

- [How a set reaches Sync](#how-a-set-reaches-sync)
- [Filled icons](#filled-icons)
- [Building the icons](#building-the-icons)
- [Licensing](#licensing)
- [Adding a set, step by step](#adding-a-set-step-by-step)
- [Replacing another of Sync's icons](#replacing-another-of-syncs-icons)
- [Testing a set](#testing-a-set)

## How a set reaches Sync

**A set is a theme.** Each icon of Sync's that a set replaces is turned into a `layer-list` naming
a theme attribute, `?attr/syncUpIcon_<concept>`, and Sync's own drawing is kept beside it as
`sync_up_icon_stock_<name>`. Each set is one style naming its own drawing for every attribute.
Applying the set's style to a screen's theme changes every place that icon is drawn, at once, with
no code at any of them. That is the whole reason a set can change while the app runs: the screens
are rebuilt, and the theme answers differently.

Four things make that work, and each was found the hard way:

- **Stock Sync's style is merged into Sync's own themes** (`THEMES` in `IconSetsPatch.kt`: every
  activity's theme, the sheets', the pop-ups', and the dialogs'). A context nobody applied a set
  to otherwise has no answer for the attribute and draws nothing.
- **The set is applied in `onActivityCreated`**, which runs after Sync calls `setTheme` in
  `onCreate`. Applied before, Sync's theme puts the stock icons back over it.
- **Every replaced icon is a single `res/drawable/<name>.xml`**, with no picture in a density
  folder. A drawable that also exists as a PNG somewhere would be drawn from the PNG at that
  density, and the indirection would not reach it. Check before adding one.
- **The patcher's own resource format has to be written.** A `res/values` file of our own holding
  `<attr name="x" format="reference"/>` is refused as `XmlEncodeException`. The patcher decodes
  the resource table into its own form, which calls an attribute's kind `formats`; an attribute
  appended to its `attrs.xml` and a style appended to its `styles.xml` both come out in the table.
  A new file among the animators is refused too, while a new drawable is fine.

**The icons are tinted as Sync's were.** Each set's drawing is a `<vector>` written with the color
`@COLOR@`, which the patch replaces with the fill or tint of the icon it stands in for, so an icon
that followed the theme still does. The bottom bar and the rail tint their icons from the
`ColorStateList` they are handed, so even an icon with a flat fill follows the theme there.

**Most of the app's drawables are stubs**, left by R8's resource shrinker as `<x/>`. The icons
replaced here are ones Sync draws itself, so they are whole, but a new one has to be checked.

## Filled icons

Sync draws some things filled to show a state, and a set has to as well:

- **A vote recolors one arrow.** `UpvoteButton.f(Z)` and `DownvoteButton.f(Z)` color the same
  drawable, so the vote arrows are a selector between the outline and the filled arrow on
  `state_activated`, and the patch has `f` activate the button alongside.
- **A save swaps drawables.** Sync already draws `outline_bookmark_24` for a saved post and
  `outline_bookmark_border_24` otherwise, so each is given the set's filled and outline bookmark.
- **The bottom bar's icons are selectors** (`home_icon`, `messaging_icon`) on `state_checked`,
  between an outline and a filled drawable, so the selected section is filled as in stock Sync.
- **The pop as an item is chosen moves the item's icon view**, not the drawing, so it works for
  every set.

**Some sets have no filled version of an icon.** Lucide has no filled house or envelope and Iconoir
no filled house, which left the selected section unfilled. `.github/scripts/synth_fills.py` makes
one from the set's own outline: the outline's shape grown by half its stroke and filled, with the
door or the flap cut out so it still reads as what it is. The results are in
`.github/scripts/icon_fills/`, and `icon_sets.json` names them with a leading `@`.

## Building the icons

`.github/scripts/build_icon_sets.py` writes every set's icons from its npm package:

```sh
mkdir -p "$PKGS" && cd "$PKGS"
for p in @tabler/icons lucide-static @phosphor-icons/core @material-symbols/svg-400 @mdi/svg \
         heroicons @fluentui/svg-icons bootstrap-icons iconoir; do
  d=$(echo "$p" | tr '@/' '__'); mkdir -p "$d"
  curl -sL "$(npm view "$p" dist.tarball)" | tar xz -C "$d"
done
uv run .github/scripts/build_icon_sets.py "$PKGS"
```

`icon_sets.json` says, for each set, where its icons are and which of its icons stands for each
*concept* (`home`, `mail`, `up`, `bookmark`, and the rest), as `[outline, filled]`, with `null`
where the set has none of that kind. The script converts only the SVG it knows (paths, and
Lucide's circles, rectangles, lines, polylines, and polygons, with even-odd fills), and **fails the
run on anything else** rather than drawing it wrongly. Each set's license is copied beside its
icons in `patches/src/main/resources/icon_sets/<set>/`.

## Licensing

Each set's license is bundled with its icons and credited in the *Licenses* part of the README.
**Read the license file, not only `package.json`.** Remix Icon's v4 package carries a *Remix Icon
License* with restrictions of its own while older material calls it Apache 2.0, so it is not
offered; Material Design Icons is in its place.

## Adding a set, step by step

1. **Check its license** in the file the package ships. MIT, ISC, and Apache 2.0 are what is
   bundled now.
2. **Check it covers every concept** in `icon_sets.json`, outlined, and filled where Sync draws one
   filled (the bar's sections, the vote arrows, the bookmark, the comment bubble, and the player's
   buttons). Where it has no filled version, make one with `synth_fills.py`.
3. **Add it to `icon_sets.json`** and its license path to `LICENSES` in `build_icon_sets.py`, then
   run the script and read the vectors it writes.
4. **Add it to `SETS` in `IconSetsPatch.kt`** (the folder name) **and in `IconSets.java`** (the
   folder name and the name shown). The set's key is what a reader's choice is kept as, so it
   never changes once released.
5. **Add it to the README**: the Icon sets entry, and the *Licenses* part.

## Replacing another of Sync's icons

1. **Find every drawable Sync uses for it.** The same icon is often two or three drawables with
   different names (`ic_search_black_24`, `ic_search_black_24dp`, `ic_search_white_24dp`). Search
   the layouts and the code, and check each is a single XML file and not a stub.
2. **Add a concept for it** to every set in `icon_sets.json`, then run `build_icon_sets.py`.
3. **Map each drawable to the concept** in `ICONS` in `IconSetsPatch.kt`, marked `filled` where
   Sync draws it filled.
4. If it changes with a state, it needs a selector, as the vote arrows have.

## Testing a set

On a device, in both [styles](styles.md), light and dark, and in tablet mode:

- **The bottom bar and the rail**, with each section selected: the selected one filled.
- **A post's buttons**: an upvote, a downvote, and a save each fill and unfill.
- **The toolbar, sheets, menus, dialogs, and the viewer's player.**
- **Switching set while the app runs**, and back to Sync's own, with nothing left behind.
- **A screen opened after switching**, so the theme on a new screen is checked as well as the ones
  rebuilt.

## Icons Sync loads without a theme

Sync loads a few icons with `Resources.getDrawable(id)`, which takes no theme: the swipe
actions on posts and comments (`gb/m.D`, `gb/k.D`), and a handful of others. A replaced icon
is a layer naming a theme attribute, so with no theme it drew nothing, and the swipe actions
showed their color with no icon, in every style. The patch now replaces every such call in
Sync's own code with `IconSets.unthemed`, which draws with the theme of the screen opened or
resumed last.
