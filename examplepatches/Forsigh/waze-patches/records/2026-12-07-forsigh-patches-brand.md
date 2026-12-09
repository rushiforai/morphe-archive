# Forsigh Patches: the name, the avatar, and the host's own colours

Date: 2026-12-07
Branch: `feat/in-app-audio-apps` (0.30.75 dev)

## What changed

The entry is called **Forsigh Patches** now, carries the GitHub avatar, and every screen behind it
paints itself with the palette of the row it was opened from instead of its own idea of white and
grey.

## The name

`Brand.NAME` is the single source: the settings row, the panel title and the picker's link back all
read it, so a future rename is one line. The patch's own name in Morphe Manager ("Forsigh Waze
Settings") is untouched on purpose - that string identifies the patch in a saved selection, and
renaming it would drop the patch out of everyone's existing build.

## The icon

GitHub avatar, fetched once and embedded as a 132px palette PNG (9.4 KB, base64, in `Brand.java`)
because an extension carries no resources to put a drawable in. `Brand.avatar()` decodes it once;
the settings slot draws it at exactly the size Waze draws its own icons, and the panel header shows a
26dp copy next to the title.

## The colours

The panel used to decide "light or dark" from the system `uiMode`. Waze does not: its settings screen
follows Waze's own day/night setting, so with the system in day mode the panel came out white inside
a black settings list.

Now the row reads the host and hands the result over as intent extras:

- background: the row's own background, unwrapped out of whatever drawable Waze used (ripples, layer
  lists, gradients, insets - not just plain `ColorDrawable`);
- title colour: the anchor row's title;
- bar: the same background nudged 5-8% toward the text colour;
- accent: the host theme's `colorAccent`, then a few known Waze colour names, then our blue;
- muted text and hairlines: the text colour blended into the background at 58% and 12%.

The panel and the theme picker both build their palette from that, and pass it further on, so no
screen in the chain can disagree with the others.

## Verified on Waze 5.29.0.0 (emulator, 1080x2340)

- Row label reads `Forsigh Patches`, bounds `[182,1574][964,1633]`, directly under `Privacy`.
- Icon slot: 19% green pixels in the avatar area, so the artwork is drawn, not a blank box.
- Day (clock 12:30, Waze in its light theme): host row `#FFFFFF`, panel `#FFFFFF`.
- Night (clock 01:30): host row `#202124`, panel `#202124`.
- Panel title glyph pixels present on both, avatar drawn in the header, theme picker background equal
  to the panel's.
- No crash in any of the runs.

Not verified: an actual switch's accent colour, because the build used for the colour runs carried
only the settings and audio rows - no config switch was on that screen. The accent path is
`colorAccent` from the host theme, which Waze defines (it maps to `?attr/colorSecondary`).
