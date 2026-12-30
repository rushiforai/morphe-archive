# Fonts

The **Fonts** patch lets a reader choose the font Sync draws everything in (the *app font*), and a
font and a weight for each part of each view. This guide is what was learnt building it, and how
to add a font.

- [How a font reaches Sync](#how-a-font-reaches-sync)
- [The numbers a font is kept as](#the-numbers-a-font-is-kept-as)
- [Making every font take the same room](#making-every-font-take-the-same-room)
- [Letters that reach past their width](#letters-that-reach-past-their-width)
- [The pickers](#the-pickers)
- [Licensing](#licensing)
- [Adding a font, step by step](#adding-a-font-step-by-step)
- [Testing a font](#testing-a-font)

## How a font reaches Sync

**Sync asks one method for every font it draws in.** `t7.r0.d(int)` (`TypefaceManager`) hands out
a typeface for a number from 1 to 15 and throws `Typeface not supported` for any other. Nearly all
of Sync's text asks it: settings rows, the toolbar, chips, comments, the drawer, and the base text
views. `Fonts.typeface` is called at index 0 and answers first; where it answers nothing, Sync's
own code runs, and **for a number Sync does not know that is a crash**.

Sync's numbers each name a file and a weight:

| Number | Sync's file | Weight |
| --- | --- | --- |
| 1 | Roboto Light | light |
| 9 | Roboto Regular | regular |
| 2 | Roboto Medium | medium |
| 3 | Roboto Bold | bold |
| 8 | Roboto Italic | italic |
| 11 | Google Sans (ProductSans) Regular | regular |
| 12, 13, 14 | Google Sans Medium, Bold, Italic | medium, bold, italic |
| 4, 5 | Roboto Slab, Slab Light | slab |
| 6, 7 | Roboto Condensed Regular, Bold | condensed |
| 15 | Roboto Mono | mono |

Every view starts on one of the Roboto or Google Sans numbers, so those are drawn in the app font
**at the weight the number says**, which is how a title stays medium and a description regular
whatever the font. Slab, Condensed, and Mono are deliberate looks and are left to Sync. **Most of
Sync's text is Roboto Regular (9)**, which is why fonts are sized against it.

**Text Sync does not draw in its own fonts** (menus, sheets, dialogs, and the settings' own words)
is left to the system font. *Everywhere* (`Everywhere.java`) walks each window on every layout and
gives any text view in the system's sans the app font at the same weight. It is registered on every
activity, each of Sync's sheets (`s9.f.o2`), `EditFragment`, and every dialog this bundle shows.

**A character a font lacks is drawn in the system's font**, so no script shows boxes. Each family's
picker entry says which languages it covers fully, read from its `cmap`.

**Nothing is read before Sync knows whose settings are in use.** `Fonts.appFont()` answers Sync's
own font until `SyncUpSettings.ready()`, without caching that answer; reading earlier logged
nothing useful and kept the wrong font for the whole process.

**A change of font rebuilds every open screen**, 450ms after the setting is written. Rebuilding at
once brought the picker's sheet back, since a screen rebuilt while a sheet is closing restores it.

## The numbers a font is kept as

What a view's font list keeps is a number, written into the account's settings, so it travels in a
backup and **must keep meaning the same font for ever**:

| Number | Meaning |
| --- | --- |
| 1 to 15 | Sync's own fonts, as above |
| 100 to 109 | What *Modern fonts*, the patch Fonts replaced, kept; still drawn |
| 200 to 299 | What a test build kept before there was room for more families; turned into today's numbers by `Fonts.current` |
| 299 | The list's own *App font* entry, never kept |
| 300 + family | The list's own entry for a family, never kept |
| 1000 + family × 10 + weight | A family at a weight, as kept |

The weights are 0 light, 1 regular, 2 medium, 3 semibold, 4 bold, and 5 italic.

Two crashes came out of these ranges, and both are worth knowing before touching them:

- **Families were first kept from 200, so with eleven of them Roboto Mono was kept as 300 to 305**,
  which are the list's own entries, and was drawn as Roboto. They are kept from 1000 now.
- **`Fonts.current`, which turns a 200-era number into today's, also caught 299**, the *App font*
  entry, and answered nothing for it, so Sync threw `Typeface not supported: 299` the moment any
  view's font list opened. It now converts only what that build could have kept.

**A family's number is its place in a list, so that list only ever grows at the end.** It is
written twice: `Fonts.FAMILIES` in the extension, which draws a kept number, and `IDS` in
`FontsPatch.kt`, which writes the number a view's list keeps. Inserting a family in the middle
moves every family after it, and what a reader chose turns into another font; once a build is
released that is permanent. If the two lists ever differ, a choice is drawn as another font with
nothing failing, so `uv run test/check_fonts.py` reads both and fails where they disagree.

**Where a family appears is a separate list, and can be anything.** Each view's font list is
built from `ORDER` in `FontsPatch.kt`, each entry's value worked out from its place in `IDS`, and
the app font's picker from `FontPicker.FAMILIES`. Reorder either freely: nothing a reader chose
moves with it.

## Making every font take the same room

**Two fonts at the same point size are not the same size.** Inter's lowercase letters are 7%
taller than Google Sans's, Pixelify Sans runs 30% wider, and Caveat's declared lines are 33% taller.
Switching font changed how much fit on the screen, which a reader sees as the font getting bigger.

`.github/scripts/normalize_fonts.py` matches every bundled font to Roboto Regular, in three ways,
none of which changes a glyph's shape:

- **Size.** The units per em are set so the x-height and the width of a pangram, taken together as
  a geometric mean, come out as Roboto's. A wide font comes out a little shorter rather than
  wrapping every line sooner. Matching the x-height alone was tried first and is not enough.
- **Line height.** The ascender, descender, and line gap (in `hhea`, OS/2 typo, and OS/2 win
  alike) are set to Roboto's, so lines are as far apart as in Sync's own font.
- **Padding.** Android pads the top and bottom of every text view by the font's tallest and lowest
  glyph, read from the `head` table's box. A font covering many scripts reaches far below the
  baseline (Playpen Sans to 0.67 em, against Roboto's 0.27), which spaced every paragraph out, so
  the box is trimmed to Roboto's. Glyphs still draw in full.

It measures each font **at the weight and axes the app draws it with** (`MORE_AXES` must match
`Fonts.moreAxes`), and running it twice changes nothing. **A font whose license reserves its name
is left exactly as published** (see [Licensing](#licensing)).

**Base font size applies to every family.** `fontsize_preference` is kept in the account's settings
file as well as the app's, and the account's is the one read; writing the app-wide one in a test
changes nothing, which reads as the setting ignoring the font. It does not.

## Letters that reach past their width

**A text view sized to its text cuts off whatever its last letter draws past its own width.**
Caveat slants, its letters reach a quarter of the font's size past their advance, and a final
"d" lost its ascender, so "upvoted" read "upvotea". Every other bundled font stays under 0.07 em,
which is normal for an "f" or a "q".

Widening the letters in the font would open a gap after every "f" and "T" in the middle of a word,
so the view is answered instead. `Fonts.note` marks a font that overhangs, and `Everywhere.room`
has every text view drawn in it measure itself by where its letters reach
(`setUseBoundsForWidth`, Android 15 and later) or pads its end below that. The walk only runs once
such a font has been handed out, so nobody else pays for it.

Measure `xMax - advance` over the letters of any font before adding it, and mark it in
`Fonts.note` if it reaches past about 0.07 em.

## The pickers

- **The app font's row opens `FontPicker`**, which writes *The quick brown fox jumps over the lazy
  dog* in each family with the languages it covers, since the families look alike written as their
  own names. It keeps the family's key as text under `sync_up_font`, as a list would.
- **Each view's font list is Sync's `ea/b`**, rewritten with *App font* and every family. It throws
  `Could not find selected value` for a kept number that is not one of its entries, so
  `Fonts.shown` turns a kept number back into the entry it came from, and `Fonts.saved` turns a
  chosen entry into a number carrying the weight that part already had. It also draws each entry
  by asking `t7.r0.d` for the entry's own value, which has to be answered.
- **The size list `ea/a` is headed *Select typeface* too**, a slip in Sync, so a fingerprint on the
  words alone finds it first and would rewrite sizes as fonts. The font list is the one that calls
  `t7.r0.d`.
- **The *Weight* entry is added to Sync's `ea/c` (*Select property*)**, the sheet that offers a
  part's *Typeface* and *Relative size*, with light, regular, medium, semibold, bold, and italic.
- **The Font category is a sibling of Sync's own categories on General**, never a child, since
  tablet mode hides whole categories there. *Base font size*, Sync's own row, was moved into it
  with its key unchanged.

**A style can hold the app font** (`StyleLocks`; Expressive holds it at Google Sans Flex while *Use the
style's choices* is on). While it does, every number is drawn in the style's family: Sync's own
numbers already follow the app font, and a family picked for one part (`card_font_title` and the
rest, 1000 and up), the earlier build's 100 to 109, and Sync's Slab, Condensed, and Mono are all
drawn in the style's family at that part's weight. A part's size, chosen in the same place, still
applies, so those rows are not locked. Measured: Lora picked for card titles drew in Lora in Stock
and in Google Sans in Expressive. **The app font's row answers its own taps**: `FontPicker` sets a
click listener on the row, which Android still calls on a row that is turned off, so the picker
asks the lock itself before it opens. Turning the row off was not enough, measured: it drew faded,
said the style set it, and opened the picker when tapped.

**Loading a variable font at a weight can answer nothing rather than throw.** `Typeface.Builder`
returns null where it cannot apply the variation, and a null typeface is Sync's font, so the patch
would silently do nothing. `Fonts.asset` loads the font plainly then, made bold where the weight
asks for it. A static font (Patrick Hand, Roboto Slab) is one file, made bold or italic by the
system.

## Licensing

Every bundled font is under the **SIL Open Font License 1.1**, and its license is bundled beside it
as `<key>-OFL.txt`, copied into the app with the font.

**Scaling a font makes a modified version**, and the OFL forbids a modified version from using a
*Reserved Font Name* anywhere in its name ("Lora Scaled" would not be allowed either). Lora reserves
"Lora", so it ships unmodified, and `normalize_fonts.py` reads each font's license and skips any
font whose family name is reserved. Lexend's reserved name is "RevReading Lexend", not "Lexend",
so Lexend is scaled. Check the copyright line of every license for `with Reserved Font Name`.

**A font's name can be restricted by a trademark instead.** Google Sans Flex reserves no name in
its license, but its `TRADEMARKS.md` lets "Google Sans Flex" name only the font as published, so it
ships unmodified too: `normalize_fonts.py` lists it in `AS_PUBLISHED`. Read a font's
`TRADEMARKS.md` as well as its license. It measured 0.993 of Roboto's size, so leaving it as
published costs nothing there; its lines are about 6% taller.

Each family is credited in the *Licenses* part of the README.

## Adding a font, step by step

1. **Choose a font that looks different from what is there.** The families already offered cover
   neutral, geometric, rounded, serif, legible, quirky, comic, handwritten, and pixel looks. A font
   that reads like one of them is not worth the size it adds.
2. **Check its license.** It must be the OFL (or as permissive), and note any Reserved Font Name.
3. **Prefer a variable font with a `wght` axis**, so every weight is the real one. A static font
   works, but takes a case in `Fonts.family` and is drawn bold and italic by the system.
4. **Download it from [google/fonts](https://github.com/google/fonts)** (`ofl/<name>/`), as
   `<key>.ttf` beside `<key>-OFL.txt` in `patches/src/main/resources/sync_up_fonts/`. The key is the
   family's name in lower case with no spaces.
5. **Measure it:** the overhang (above), and which of Greek, Cyrillic, and Vietnamese its `cmap`
   covers.
6. **Run `uv run .github/scripts/normalize_fonts.py`** and read what it says about the new font. If
   it draws with axes besides `wght`, add them to `MORE_AXES` and `Fonts.moreAxes` alike.
7. **Add it in five places**, keeping its key the same in each:
   - `Fonts.FAMILIES` in the extension and `IDS` in `FontsPatch.kt`, both **at the end**, after
     `roboto_mono`. These set its number.
   - `ORDER` in `FontsPatch.kt`, wherever it reads best in a view's font list.
   - `FontPicker.FAMILIES`, wherever it reads best in the app font's picker, with a few words on its
     look and the languages it covers.
   - `FILES` in `FontsPatch.kt`, which bundles its file.

   Then run `uv run test/check_fonts.py`.
8. **Add it to the README**: the Fonts entry, and the *Licenses* part.

## Testing a font

On a device, in both [styles](styles.md), light and dark:

- **The app font's picker**: the family draws its sentence in itself.
- **A thread and a feed against Sync's own font**, side by side: the same lines, the same
  spacing, and no last letter cut off.
- **A view's *Typeface* list**: it opens, the family is drawn in itself, choosing it keeps the
  weight the part had, and reopening the list shows it chosen.
- **The *Weight* entry**, at each weight.
- **A post in a script the font does not cover**: it falls back, with no boxes.
- **Backup and restore** with the family chosen as the app font and for a view.

## Never ask for the system's sans by name on something redrawn every pass

*Fonts everywhere* (`Everywhere`) gives any text in the system's sans the app font on every
layout pass. Code that sets `Typeface.create("sans-serif-medium", ...)` whenever a view is not
in exactly that font therefore takes turns with it forever, and each turn lays the screen out
again. Expressive's vote and comment chips did this: the post's header was laid out about 30
times a second, the screen never went idle, and a slow swipe right could not close a post while
its header was on the screen, because each layout pass put the dragged screen back. Ask Sync for
the weight instead, as `t7.r0.d(2)` for medium, which this patch answers with the app font.
`uiautomator dump` failing with *could not get idle state* on a still screen is the tell, and
`dumpsys gfxinfo <pkg>` counting frames over a few seconds at rest says it outright.

