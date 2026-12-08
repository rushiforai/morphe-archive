# Glass design: how it is drawn and where the ideas come from

The editor's Glass design (pick it under UI design) draws its surfaces as clear glass over soft glows. Two
effects make it read as glass, and each one is a web version of an idea from another open project.

## The glass surfaces: a lens at the edges

The top bar, the tabs, dialogs, the menu and the snackbar bend what is behind them near their rounded edges,
with no frost in the middle. For every size a displacement map is drawn once on a canvas and used through
`backdrop-filter: url(#…)` with an SVG `feDisplacementMap`, then a small colour lift.

- Idea and formula: [ntvien/liquid-glass](https://github.com/ntvien/liquid-glass), itself a port of
  [Kyant0's](https://github.com/Kyant0) AGSL lens for Android. It is clear in the middle and has a band at the
  edge where every point moves inward along the edge's normal.
- Code: `editor/web/js/layout.js`, in `lensFilter`, `LENS_ROLES` and `liquidSync`.

## Pressing a control: liquid glass

The two-way toggles, tabs and option pills answer a press with a glass pill, and so do Original / Morphe, the
menu's Settings design selector, the top bar buttons and the dropdown pills. It works the same for a tap and for a
hold:

1. The glass swells over the picked part and moves to the finger from where it was, on a spring that starts at
   rest, speeds up and settles. A long frame (the editor drawing the pick) counts as one short step, so the glass
   never jumps ahead.
2. The words under it grow toward its middle, and bend toward its rim with red and blue drawn apart.
3. Its rim lights up from the top left, its fill clears a little, and the rim's colours split as strongly as the
   press. The tabs' white pill clears much further (to about a fifth) and its rim shows less, so it reads as clear
   glass while it moves.
4. When you let go, the part under your finger is picked at once: the preview, a story or the setting answers
   while the glass is still on its way.
5. The glass travels there, shrinks back on a wobbling spring into that part's own place and look, then hands over
   in a single frame. At rest it is drawn exactly like the part, so the swap can't be seen.
6. If the control is hidden, switched off or covered meanwhile (the search bar opening over the search button), the
   glass is gone in that frame. A popup the control opens (Reset, a dropdown) doesn't count: the glass plays on
   under it.

While you hold it, you can slide the glass along the control. On the tab row, a hold (the finger still for 200 ms)
drives the glass instead of scrolling the row or picking the tab up to move it, and holding near either end scrolls
the row that way, faster the closer you are to the end. A quick swipe still scrolls the row.

The unlock doors (a setting's lock opening) bend the control behind them while they part. On Full glass they split
red and blue too, in the bend and on their rim, for up to 12 doors on screen at once (more bend in one pass), and a
door that is not bending has no filter at all.

The value wheel's numbers bend while they turn. On Full glass they split red and blue too, with the wheel's band
splitting at its edge, and both fade with the bend, so a resting number is crisp.

The small numbered sub-settings pill beside a title (a lock while the setting is off) presses like the top bar's
buttons.

- Idea and numbers: the "Liquid glass when held" bottom bar of
  [SysAdminDoc/HushFeed](https://github.com/SysAdminDoc/HushFeed), a TikTok patch:
  - `GlassLens.java`: the tab shader, how far and how unevenly the words bend.
  - `SeeThroughBottomBar.java`: the swell, the press and release timing, and the release spring
    `from · e^(-4t) · cos(2.5πt)`.
  - `GlassEdgeLight.java`: the 2 dp lit rim.
  
  The editor keeps its swell (1.3×), the items growing (1.15×), the fill clearing 40% and the spring, with a 150 ms
  press, a slide of about 240 ms across a tab row and a 480 ms release. The colour split is 10% weaker than in the
  first version. A dropdown pill spans the row, so it swells evenly by 7.5 px in width and height.
- How it is drawn on the web:
  - A text-only copy of the control lies exactly over it.
  - The copy is bent by one displacement map through three `feDisplacementMap` passes, one each for red,
    green and blue, recombined with `screen` blends.
  - The control's own words are hidden only where the glass is.
  - A displacement map moves whole pixels, which makes word edges step. Where a CSS pixel has fewer than three
    screen pixels (a computer screen), the copy is laid out up to twice as large with `zoom` and scaled back, so the
    bend works on finer pixels. A phone already has them.
  - The bend is measured in pixels from where the words end, so short and long labels bend alike. Tabs and pills
    draw the two ends of the map at their real size over a neutral middle.
  - The lit rim is drawn with CSS: a gradient border masked to 2 px.
- Code: `editor/web/js/liquid.js`, with its styles in `editor/web/css/glass.css` (`.lqbub`). `glideRun` in
  `list-glide.js` hands these controls to it whenever the Glass design is on.

What was learned along the way, from [kube.io](https://kube.io) and from Aave's "Building Glass for the Web":

- Skia samples a displacement map nearest-neighbour, so maps are drawn at screen pixels.
- Words bent over their unbent selves look doubled, so the original words hide under the copy.
- A map is only drawn once the browser has decoded it, so the words switch to the copy only after that.

## Device levels

How much glass a phone draws depends on what it can keep up with. Detection picks a starting level. A frame watch
then times scrolls, popups and presses, and moves a phone that keeps falling behind down one level for good, until
its System WebView changes. Each level drops one more costly part:

| Level | Glass surfaces | Pressing a control |
| --- | --- | --- |
| Full | lens on bars, tabs, dialogs, menu, snackbar, picked thumbs | words bent in three passes (colour split), split rim, lit rim |
| Light | lens on bars, tabs, dialogs, menu, snackbar | words bent in one pass (no colour split), split rim, lit rim |
| Flat | no `backdrop-filter` | no copy and no filter: the glass swells, slides, wobbles and lights its rim |

The bend maps are pictures, made by size while the screen is idle and decoded ahead, so a press only moves them.
To measure without that, set `localStorage["morphe-visual-editor-v1-liquidwarm"] = "0"`. With reduced motion
asked for, nothing moves.
