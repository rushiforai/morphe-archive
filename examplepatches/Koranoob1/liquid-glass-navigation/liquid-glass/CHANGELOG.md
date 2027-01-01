# Liquid Glass Navigation changelog

Changes made by this unofficial bundle on top of the official Morphe Patches, newest first.
Add a section here with every user-visible change. The build workflow (`release_notes.py`)
copies the sections not yet listed into the branch root `CHANGELOG.md`, which Morphe Manager
shows, together with the official changelog of the upstream version.

Format rules (Morphe Manager parses them): `## [V…] (YYYY-MM-DD)` headings,
`### ✨ New Features` / `### 🐛 Bug Fixes` subheadings, and bullets scoped as
`* **YouTube - <patch>:** text` so they also show on the YouTube app page.

## [V12.68] (2026-12-31)

### ✨ New Features

* **YouTube - Liquid Glass UI:** This bundle is for YouTube only now. The patches of YouTube Music and Reddit are taken out, which makes it about a third smaller. For those apps use the official Morphe patches. The patches of YouTube are as before

## [V12.67] (2026-12-31)

### 🐛 Bug Fixes

* **YouTube / YouTube Music - Spoof video streams:** "Morphe MicroG API spoofing" is taken out, as this private service is only for the official Morphe patches and not for a fork like this one. YouTube Music now uses "Spoof video streams", which is turned on again by itself. YouTube uses "Morphe MicroG local spoofing" as before

## [V12.59.1] (2026-12-28)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** Works with the official 2.9.0-dev.4. A place whose glass is turned off under the official "Glass player controls background" now has no glass

## [V12.59] (2026-12-28)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** Holding a Shorts button did nothing anymore after scrolling through some Shorts

## [V12.58] (2026-12-27)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The circle of a held Shorts button now stretches into a wide pill, so its icon stays in the middle of the glass

## [V12.57] (2026-12-27)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The swollen circle of a held Shorts button no longer covers the count or name below it. It grows less, and mostly upwards

## [V12.56] (2026-12-27)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The circles of search and more at the top of the Shorts, and those of image posts, also swell while they are held

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The circle of a held Shorts button sometimes did not swell or went back too early: when the finger moved a little, when the app drew its buttons again, or when two pages were over each other

## [V12.55] (2026-12-27)

### ✨ New Features

* **YouTube - Liquid Glass UI:** Holding a button of a Short (like, dislike, comments, share, remix) makes its circle swell into a large, clear drop of glass that swings back when you let go. A tap shows it for a moment, a swipe does not

## [V12.54] (2026-12-27)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The glass of the menus is now drawn by our own code instead of inside the official menu glass, so new official versions break it less often. It looks as before

## [V12.53] (2026-12-27)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The glass of the Shorts buttons now finds its buttons itself instead of inside the official patch that adds buttons to the Shorts player, so new official versions break it less often. It looks and works as before

## [V12.52] (2026-12-27)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The glass of the navigation bar is now drawn by our own code instead of inside the official capsule, so new official versions break it less often. It looks and moves as before

## [V12.51] (2026-12-27)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The drop of glass on the player seekbar (V12.49) is taken out, as it looked like a solid pill and covered the line and the "most replayed" graph. The dot of the app is back

## [V12.50] (2026-12-27)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The glass of the player buttons no longer uses the official glass code, so new official versions break it less often. It looks and moves as before. If the official Liquid glass of the player buttons is turned on or off, restart the app

## [V12.49] (2026-12-27)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The dot of the player seekbar grows into a clear drop of glass while you drag it, which bends the video and the line behind it, and is the dot again when you let go. It is part of the setting "Player button glass"; a custom seekbar thumb is kept

## [V12.48] (2026-12-26)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The render quality "Eco" now also lowers the battery use of the player button glass: it follows the video about 15 times a second instead of up to 30, so it is a bit less smooth. Balanced and High are as before

## [V12.47] (2026-12-26)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** Shorts buttons below a video that is not as tall as the screen all had the color of the bottom edge of the video. The glass of each button now shows what is really behind it, and a color of the last Short no longer stays if no button is over the video

## [V12.46] (2026-12-26)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The glass of the Shorts buttons uses less battery: only the column of the buttons is drawn again instead of the whole screen, and a video that hardly changes behind the buttons is copied half as often and not drawn again

## [V12.45] (2026-12-26)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The glass of the player buttons uses less battery: the picture of the video is smaller where that is not seen, a video that does not change is looked at less often, and nothing is copied for buttons that are hidden or left alone at the top

## [V12.44] (2026-12-26)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The settings show the real glass while you change them: styles and sliders take effect in the preview at once, and the page behind it can be dragged. The bar itself still changes after a restart

## [V12.43] (2026-12-25)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The buttons at the top of the player are glass too: minimize, cast, captions, settings and the buttons added there. The autoplay switch is as before

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The glass of the previous, play and next buttons was too large when the player is above the page. It is large only in full screen now

## [V12.42] (2026-12-25)

### ✨ New Features

* **YouTube - Liquid Glass UI:** New glass for the player buttons, measured from Apple's film of its player and from a picture of an iPhone: the colors of the video stay alive in it, and its edge is one soft light from above left instead of a dark and a white line
* **YouTube - Liquid Glass UI:** The glass of the previous, play and next buttons is as large as on an iPhone. The icons and the areas that can be touched are as before
* **YouTube - Liquid Glass UI:** The glass of these three buttons comes a bit too large and settles like a drop of water, and swells as it goes

## [V12.41] (2026-12-25)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The player buttons are glass from the moment they appear. The glass used to follow a quarter of a second after the icons

## [V12.40] (2026-12-25)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** In portrait the player buttons were darker than a bright video around them

## [V12.39] (2026-12-25)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The glass of the player buttons looks as on iOS over the same video: what is behind a button is clear in its middle and bent like petals toward its rim, and the glass is lighter than the video around it. Before, a button was bent so much that nothing could be seen through it
* **YouTube - Liquid Glass UI:** The whole video gets a bit darker while the player buttons are shown, as on iOS. It follows the "Player overlay opacity" setting
* **YouTube - Liquid Glass UI:** A touch lights up the whole player button, most of all under the finger

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The player buttons were darker than the video around them for a moment as they went away

## [V12.38] (2026-12-25)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The bottom bar jumped out of the screen and slid in again when the miniplayer was closed. The official Prerelease 2.8.0-dev.6 has the same fix

## [V12.37] (2026-12-25)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The glass of the player buttons changes together with the video. It has the picture of every frame of the video, at the moment that frame is seen, instead of about 13 pictures a second
* **YouTube - Liquid Glass UI:** The player buttons do not just fade in: the glass bulges out of the video as it appears. Where it is touched it swells, lights up from the finger on, and swings back

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The video was seen twice in the player buttons while they faded in and out

## [V12.36] (2026-12-25)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The video behind the glass of the player buttons is as clear as on iOS: text and edges are seen through it, bent at the rim. The colors are those of the video

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The play, previous and next buttons were darker than the video around them, and the pills at the bottom of the fullscreen player were milky

## [V12.35] (2026-12-25)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The video player buttons are clear glass, a little lighter than the video around them as on iOS, instead of gray discs. The dark background of the app no longer covers the glass, the rim is a fine bright line, and the pills of the fullscreen quick actions have it too

## [V12.34] (2026-12-25)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The glass of the video player buttons is matched to a photo of the real iOS glass: a stronger bend that reaches the middle of the button, natural colors, and a thin rim lit from above and below

## [V12.33.1] (2026-12-25)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The glass of the video player buttons no longer keeps the picture of an earlier scene while the video is paused, and stays in place when the video is zoomed

## [V12.33] (2026-12-25)

### ✨ New Features

* **YouTube - Liquid Glass UI:** The buttons of the video player (play, next, time, fullscreen, quick actions) are clear Liquid Glass that bends the video at the edge. It copies the video only while the buttons are shown, and can be turned off with "Player button glass" in the Liquid Glass settings. Needs Android 13+

## [V12.32] (2026-12-25)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The Shorts top bar buttons (sound, AI, search, more) have their glass circles again when the hidden top bar of Home is still open below the Shorts

## [V12.31] (2026-12-25)

### ✨ New Features

* **YouTube - Liquid Glass UI:** Shorts circles have an even translucent fill with one thin rim, and "Shorts video glass" blurs the video behind them more

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The Shorts top bar buttons have their glass circles again with the new Shorts header of YouTube

## [V12.30] (2026-12-25)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** Shorts buttons have their glass circles again when YouTube draws all side buttons, or the whole top bar, in a single view (RenderNext)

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
