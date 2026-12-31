# Glass design: how it is drawn and where the ideas come from

The editor's Glass design (pick it under UI design) draws its surfaces as clear glass over soft glows. Two
effects make it read as glass. The surfaces and the presses are drawn with the optics of Morphe's own liquid glass
(`editor/web/js/morpheglass.js`), and how they are used and how they move follows ideas from other open projects.

## The glass surfaces: a lens at the edges

The top bar, the tabs, dialogs, the menu and the snackbar bend what is behind them near their rounded edges,
with no frost in the middle. For every size a displacement map is drawn once on a canvas and used through
`backdrop-filter: url(#…)` with an SVG `feDisplacementMap`, then a small colour lift.

- How far it bends: Morphe's shader, light through a curved bevel of crown glass by Snell's law (`glassBend`).
- Idea: [ntvien/liquid-glass](https://github.com/ntvien/liquid-glass), itself a port of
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

What a press costs is kept low by three rules in `lqDraw`: everything is read from the page before the first write; the
words' picture is painted only when the words change (fading words are in it in both colours, and the shader mixes them);
a glass that holds still is not drawn at all.

The wheel and the doors bend live page content, which WebGL can't read, so they keep the editor's own SVG map (`lensMap`
in `layout.js`). Its bend falls to zero at the rim, unlike Morphe's, so bent and unbent content meet without a seam.

The small numbered sub-settings pill beside a title (a lock while the setting is off) presses like the top bar's
buttons.

- Idea and numbers: the "Liquid glass when held" bottom bar of
  [SysAdminDoc/HushFeed](https://github.com/SysAdminDoc/HushFeed), a TikTok patch:
  - `SeeThroughBottomBar.java`: the swell, the press and release timing, and the release spring
    `from · e^(-4t) · cos(2.5πt)`.
  - `GlassEdgeLight.java`: the 2 dp lit rim.
  
  The editor keeps its swell (1.3×), the items growing (1.21× since Dec 28, 1.15× before), the fill clearing 40% and the spring, with a 150 ms
  press, a slide of about 240 ms across a tab row and a 480 ms release. The colour split is 10% weaker than in the
  first version. A dropdown pill spans the row, so it swells evenly by 7.5 px in width and height.
- How the glass is drawn: Morphe's liquid glass shader, from [Morphe Patches pull request 6768](https://github.com/MorpheApp/morphe-patches/pull/6768)
  (`LiquidGlassEngine.java`, GPLv3), translated from Android's AGSL to WebGL 2:
  - The words and icons of the control are painted as a picture on the screen's own pixels, again only when something
    in it changes. The shader bends that picture on a canvas (`.lqgl`) over the control: bent toward the rim,
    red and blue bent apart (five looks through the glass), the soft light from above, the lit rim.
  - A web page can't read back what is behind it, so where there are no words the glass is see-through and the
    control's own fill (`.lqbub`) shows. Morphe's tint, shadow and touch glow are left out: the page draws those.
  - The words' bend is the editor's own again since Dec 28, as in the glass before Morphe's: words are pulled out toward
    the rim, more and more over the last 30 px (`WARP_BAND`), counted from where they end, by up to 12 px times the swell
    (`WARP_PX`; 6 before Morphe's glass). `WARP_MOST` keeps it below the point where words would be read backwards, so
    every letter stays whole. Morphe's refraction, made twice as strong, looked up a word's last letters so far inside
    that they melted into spots of colour: on a quick tap, as the glass flew over both words, the text flashed.
  - The word the glass goes to grows about its own middle as the glass reaches it; the word it leaves stays put.
  - Blue bends 20% further than green and red 20% less (`WARP_SPLIT`), and the rim splits too.
  - The wheel's and the doors' maps (`lensMap`) still follow Morphe's curve (`glassBend`) and never read backwards either.
  - The control's own words are hidden only where the glass draws them.
  - The canvas and its program are made while the screen is idle, and used again for every press.
- Code: `editor/web/js/liquid.js` (how it moves, the words' picture) and `morpheglass.js` (the shader), with styles in
  `editor/web/css/glass.css` (`.lqbub`, `.lqgl`). `glideRun` in `list-glide.js` hands these controls to it whenever the
  Glass design is on.

What was learned along the way, from [kube.io](https://kube.io) and from Aave's "Building Glass for the Web":

- Skia samples a displacement map nearest-neighbour, so the surfaces' maps are drawn at screen pixels.
- Words bent over their unbent selves look doubled, so the original words hide under the bent ones.

### The slider

`slider-glass.js` gives a slider's pill (Customize captions) the same press. While it is used, the browser's own thumb and
bar are hidden and `.sg` stands in: the bar with a hole under the pill, the pill, and on Full and Light a canvas that draws
the bar bent through Morphe's shader (`lens` in `morpheglass.js` bends along the round edge). The pill swells, follows the
finger between the slider's steps, stretches with speed, and the bar glows beside it (`.sgbar > u`, a window 110 px wide whose
mask fades), in and out with `--p`. Let go, it glides to the value and the browser's own slider is back. That one can only be
painted, so its pill is a picture of the same glass (`knobPicture`, `--g-knob-pic`), drawn once per glass level, theme and
density when Customize captions opens. Flat glass has the moves and glow with the painted pill; reduced motion has the picture
and no moves.
A touch waits first (`knobWait`): 100 ms, a sideways move or letting go mean it. Until then the pill stands still and the new
value is not passed on, as the browser moves it at the first touch; a scroll of the pop-up (`pointercancel`) puts it back, in every design (`knobDown`). Check: `checks/59.js`.

## Device levels

How much glass a phone draws depends on what it can keep up with. Detection picks a starting level. A frame watch
then times scrolls, popups and presses, and moves a phone that keeps falling behind down one level for good, until
its System WebView changes. Each level drops one more costly part:

| Level | Glass surfaces | Pressing a control |
| --- | --- | --- |
| Full | lens on bars, tabs, dialogs, menu, snackbar, picked thumbs | Morphe's glass with its colour split, split rim, lit rim |
| Light | lens on bars, tabs, dialogs, menu, snackbar | Morphe's glass, one look through it (no colour split in the words), split rim, lit rim |
| Flat | no `backdrop-filter` | no canvas: the glass swells, slides, wobbles and lights its rim |

A phone without WebGL 2 presses as Flat whatever its level, and so does a press whose canvas the graphics chip takes
away. With reduced motion
asked for, nothing moves.
