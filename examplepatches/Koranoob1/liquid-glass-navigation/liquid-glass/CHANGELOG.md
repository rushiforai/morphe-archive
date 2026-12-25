# Liquid Glass Navigation changelog

Changes made by this unofficial bundle on top of the official Morphe Patches, newest first.
Add a section here with every user-visible change. The build workflow (`release_notes.py`)
copies the sections not yet listed into the branch root `CHANGELOG.md`, which Morphe Manager
shows, together with the official changelog of the upstream version.

Format rules (Morphe Manager parses them): `## [V…] (YYYY-MM-DD)` headings,
`### ✨ New Features` / `### 🐛 Bug Fixes` subheadings, and bullets scoped as
`* **YouTube - <patch>:** text` so they also show on the YouTube app page.

## [V12.29] (2026-12-25)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The glass circles at the top of Shorts no longer disappear or appear late when a Short is paused or resumed
* **YouTube - Liquid Glass UI:** The like, comment, share and remix buttons of Shorts have their glass circles again with the new YouTube button layout. The circles are slightly smaller there (34dp) so they do not touch the labels

## [V12.28] (2026-12-25)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The bar styles now look clearly different. Clear lets the page show through, Tinted blurs the text behind for the most readable icons, and Balanced has more vivid colors and a slightly brighter edge
* **YouTube - Liquid Glass UI:** The custom blur and tint sliders work over their whole range in the dark theme, and the render quality no longer changes the blur

## [V12.27] (2026-12-24)

### ✨ New Features

* **YouTube - Liquid Glass UI:** One patch now replaces `Liquid Glass navigation`, `Liquid Glass menus` and `Liquid Glass buttons`. If Manager keeps an older patch selection, select `Liquid Glass UI` once

## [V12.26] (2026-12-24)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Works with official Morphe Patches 2.8.0-dev.3. If the new official `Liquid glass` patch is also selected, this bundle draws the navigation bar and menus, and the official patch draws the miniplayer and thumbnail badges

## [V12.25.4] (2026-12-23)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** The glass circle of the Shorts like button no longer disappears, and the icon and press ripple no longer jump down, while the like animation plays

## [V12.25.3] (2026-12-22)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** The bar no longer loses its glass after a video is minimized or the miniplayer is closed
* **YouTube - Liquid Glass navigation:** A slight scroll no longer hides and shows the bar repeatedly, and the bar no longer turns dark while it comes back over the miniplayer

## [V12.25.2] (2026-12-22)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** The video behind the Shorts buttons is no longer copied while the Short is paused
* **YouTube - Liquid Glass navigation:** The buttons of the bar are measured when the layout changes instead of on every frame

## [V12.25.1] (2026-12-22)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Hiding and showing the bar on scroll does less work: the page is not laid out again, the bar is not redrawn on every frame of the animation, and nothing is updated while the bar is hidden

## [V12.25] (2026-12-22)

### ✨ New Features

* **YouTube - Liquid Glass navigation:** When scrolling hides the bottom bar, it now shrinks and fades away, and grows back when it returns, instead of staying on screen at a smaller size. Turn off "Shrink away on scroll" in the Liquid Glass settings to slide it out as before

## [V12.24] (2026-12-22)

### ✨ New Features

* **YouTube - Liquid Glass navigation:** The bottom bar shrinks when scrolling down and grows back when scrolling up, touching the bar, or opening another tab or a video, instead of being hidden on scroll. Turn it off with "Shrink on scroll" in the Liquid Glass settings to hide the bar as before

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Pressing another tab moves the highlight to it, instead of showing a highlight on both tabs

## [V12.23.1] (2026-12-22)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Holding the selected tab no longer shows a second, smaller highlight inside the enlarged one, and the press glow is softer in the dark theme so the icon stays readable

## [V12.23] (2026-12-22)

### ✨ New Features

* **YouTube - Liquid Glass navigation:** Dark theme bar matched to the iOS reference photos: evenly darkened clear glass that keeps the detail and colors of the content below, a flat light highlight on the selected tab instead of a separate lens, a softer edge without the thick black outline

## [V12.22.7] (2026-12-22)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Removed the temporary diagnostic log (no visual change)

## [V12.22.6] (2026-12-22)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** The selected tab no longer shows sharp, distorted pieces of the content below while it is held; it keeps a light blur like the rest of the bar

## [V12.22.5] (2026-12-22)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Temporary diagnostic log for the video-behind-the-bar blur (no visual change)

## [V12.22.4] (2026-12-22)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** A feed video playing behind the navigation bar no longer shows its still thumbnail inside the glass and the selected tab; the glass blurs more while a video is behind it

## [V12.22.3] (2026-12-22)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Removed the temporary diagnostic log (no navigation bar fallback problem was found)

## [V12.22.2] (2026-12-22)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Temporary diagnostic log to find why the navigation bar sometimes switches to showing only the app background

## [V12.22.1] (2026-12-21)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** The selected tab lens no longer shows sharp, oversaturated content that looked like a sticker over the bar; it is now blurred like the bar and only slightly lighter

## [V12.22] (2026-12-21)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Navigation bar now matches the iOS reference look: darkened clear glass that keeps the colours and shapes behind it (no grey haze), lighter blur, a brighter clear selected-tab lens and a stronger dark outline

## [V12.21.2] (2026-12-21)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Navigation bar grey is lighter again so content shows through, with a soft light sheen in the upper part so it reads as glass

## [V12.21.1] (2026-12-21)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Navigation bar glass is a darker, more neutral grey that no longer takes on the colour of the content behind it

## [V12.21] (2026-12-21)

### ✨ New Features

* **YouTube - Liquid Glass navigation:** Navigation bar looks closer to iOS Liquid Glass: an even grey frosted body, a brighter separate selected-tab lens with a stronger rim, and a thin dark outline around the bar

## [V12.20] (2026-12-21)

### ✨ New Features

* **YouTube - Liquid Glass navigation:** Stronger refraction at the edges of the navigation bar glass, like a thick glass rim

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** Removed the glass circles behind the app top bar buttons (notifications, search, settings). Shorts button circles are unchanged

## [V12.19.2] (2026-12-21)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** Works with the Shorts view count added in official Morphe Patches 2.7.0-dev.10 (the view count cell gets no glass circle)
* **YouTube - Liquid Glass navigation:** Works with the new navigation bar touch hook of official Morphe Patches 2.7.0-dev.10

## [V12.19.1] (2026-12-13)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** Shorts top bar circles are 38dp, the same size as the Shorts action button circles

## [V12.19] (2026-12-13)

### ✨ New Features

* **YouTube - Liquid Glass buttons:** Glass circles behind the search and more buttons at the top of Shorts

## [V12.18] (2026-12-12)

### ✨ New Features

* **YouTube - Liquid Glass menus:** Crisper glass edge: a thin light rim lit from above, brightest along the top edge, with a soft glow just inside

## [V12.17] (2026-12-12)

### ✨ New Features

* **YouTube - Liquid Glass menus:** Livelier glass: colors behind the menu are slightly more vivid and the curved edge splits light into a faint rainbow fringe

## [V12.16] (2026-12-12)

### ✨ New Features

* Show the Liquid Glass and official Morphe Patches changes in the Morphe Manager changelog

## [V12.15] (2026-12-12)

### ✨ New Features

* **YouTube - Liquid Glass navigation:** Soft highlight at the touch point while a tab is pressed, which follows the dragged selection and fades out on release

## [V12.14.1] (2026-12-11)

### ✨ New Features

* **YouTube - Liquid Glass buttons:** Add "Shorts video glass" setting in the Liquid Glass settings performance panel (on by default, applies after restart)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** Copy the Shorts video for the button glass 10 times a second instead of 15 to reduce load

## [V12.14] (2026-12-11)

### ✨ New Features

* **YouTube - Liquid Glass buttons:** Shorts action buttons refract the playing video (Android 13+, small downscaled copy on a background thread, pauses with battery saver, heat or repeated failures)

## [V12.13] (2026-12-11)

### ✨ New Features

* **YouTube - Liquid Glass navigation:** Selected tab is frosted at rest and becomes clear and larger while pressed

## [V12.12.8] (2026-12-11)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** Shorts press effect stays inside the glass circle and is no longer cut off at the top

## [V12.11] (2026-12-10)

### ✨ New Features

* **YouTube - Liquid Glass buttons:** Glass circles on Shorts image posts

## [V12.10] (2026-12-10)

### ✨ New Features

* **YouTube - Liquid Glass navigation:** Static glass navigation bar on the Shorts player

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Navigation bar no longer turns dark or grey while the mini player is shown
