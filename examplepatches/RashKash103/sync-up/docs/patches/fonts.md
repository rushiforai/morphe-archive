---
patch: Fonts
settings:
  - key: sync_up_font
    where: Settings > General
  - key: sync_up_font_everywhere
    where: Settings > General
notes:
  sync_up_font: >-
    Starts on Sync's own. Each family is shown writing a pangram in itself, with the languages it
    covers fully. Sync's *Base font size* sits beside it and applies to every family.
capture:
  font-sync:
    settings: {sync_up_font: sync}
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/"
    crop: [0, 0.56, 1, 0.84]
  font-inter:
    settings: {sync_up_font: inter}
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/"
    crop: [0, 0.56, 1, 0.84]
  font-lora:
    settings: {sync_up_font: lora}
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/"
    crop: [0, 0.56, 1, 0.84]
  font-caveat:
    settings: {sync_up_font: caveat}
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/"
    crop: [0, 0.56, 1, 0.84]
  font-pixelifysans:
    settings: {sync_up_font: pixelifysans}
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/"
    crop: [0, 0.56, 1, 0.84]
pictures:
  - {shot: font-sync.webp, caption: "Sync's own"}
  - {shot: font-inter.webp, caption: "Inter"}
  - {shot: font-lora.webp, caption: "Lora"}
  - {shot: font-caveat.webp, caption: "Caveat"}
  - {shot: font-pixelifysans.webp, caption: "Pixelify Sans"}
---

Adds an app font, chosen under *Settings > General > Font*, and more families and weights for
each view's titles, descriptions, and text. Each part keeps the weight it already had, so a title
stays medium and a description regular.

## What it changes

### The app font

- **Many to choose from.** Sync's own, the phone's System font, Roboto, Google Sans, Google
  Sans Flex, Inter, Geist, Figtree, Manrope, Plus Jakarta Sans, Nunito, Lora, Atkinson
  Hyperlegible Next, Space Grotesk, and Lexend, plus six sillier ones: Shantell Sans, Fredoka,
  Caveat, Pixelify Sans, Playpen Sans, and Patrick Hand.
- **Same size, different letters.** The families are scaled to draw at the size Sync's own fonts
  do, so changing font changes the letters and not the size.
- **Everything Sync draws** in its own fonts follows it. *Use the font everywhere* does the same for the text
  Sync leaves to the system: menus, sheets, dialogs, and the settings' own words.
- **Also on the Sync Up screen**, on its *Fonts* page.

### Each view's fonts

- **More families.** Under *Change view > Customize view*, each part's font now offers *App
  font* and the same families, plus Roboto Slab, Roboto Condensed, and Roboto Mono.
- **A weight for each part.** The sheet offering a part's *Typeface* and *Relative size* also
  offers *Weight*: light, regular, medium, semibold, bold, or italic, in whatever font that part
  is in.
- **Each entry is shown in its own font**, and a font chosen before is shown as the family it
  falls under.

<!-- settings -->

## Limits

- **Monospace and serif text is left alone.**
- **Exact weights need Android 8.** Inter, Geist, Figtree, Manrope, and Plus Jakarta Sans are
  drawn at the exact weight; below Android 8 they are drawn regular and bold.
- **Missing characters fall back.** A character a font does not have is drawn in the system's
  font, so no language shows boxes, but a font covering a language only partly can switch font
  partway through a sentence.
- **The Expressive style holds the font.** While Expressive is chosen it keeps its own font and
  the app font row is locked, unless its locks are turned off on its page.
