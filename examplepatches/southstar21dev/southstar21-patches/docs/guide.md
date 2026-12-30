# Guide

Every patch with its settings and how it works. For what the patches are and how to install them, see the [README](../README.md).

## Signing in, versions and other patches

**YouTube and YouTube Music** sign in to Google only through **MicroG support** from Morphe Patches (called GmsCore support before 2.8), which Morphe Manager ships with, and [MicroG-RE](https://github.com/MorpheApp/MicroG-RE). Turn on **Expert mode** in Morphe Manager (Settings, Patching), patch with both sources ticked, and install MicroG-RE when the app asks. Without MicroG support, patching stops with a message saying so.

**Which YouTube Music version:** 9.40.51 is the one to pick, the newest that Morphe Patches call stable. It needs Morphe Patches 2.9 or newer; with 2.8, pick 9.35.54. Pick 9.51.51 only if you want the newer app and can live with a few rough edges: it's experimental in Morphe Patches and here, needs Morphe Patches 2.7 and Morphe Manager 2.11, or newer, and Morphe Manager only offers it once experimental versions are on. Android doesn't install an older version over a newer one, so going back from 9.51.51 to one of the others means uninstalling the patched app first, which also clears its settings and downloads.

**Instagram with HushGram or Piko:** both can be patched in together, but a few of their settings overlap with these patches (HushGram's Glass tab bar and our navigation bar, for one). **Compatibility** in the patches menu lists the ones you have on, and for each one you pick whose to keep, yours or these. Turning one on in HushGram's settings shows a warning, and you can keep it or turn it straight back off. Where HushGram or Piko takes over something these patches would change, like the tab bar, the share menu, the font or the accent color, ours stands down and the page says so. HushGram 0.0.27 is tested on Instagram 460. Piko 3.13.0 supports Instagram 458 and these patches 460, so no version works with both right now: on 460 only two of Piko's patches apply.

**Reddit, X and YouTube with other patches:** [their sections](#the-bar-in-reddit-x-youtube-and-pinterest) say how the bar gets along with Morphe Patches and Piko.

## Patches

### Liquid Glass navigation bar (Instagram)

Instagram's iOS 26 Liquid Glass design on Android, matched against screen recordings of the iOS app.

- **Three styles.** The *Style* page in the settings menu sets how all of Instagram looks, and a fresh install asks once at the first start. *Solid* is a plain pill floating over the page and the lightest on the phone (nothing behind it is recorded, blurred or bent), and what you have until you pick another. *Liquid Glass* is the iOS 26 look. *Material 3 Expressive* has bold, springy shapes in your wallpaper's colors. The header, the share menu and the comments follow the style, or can be picked on their own. The solid and the glass bar share the tint, rim, shadow, shape and selection settings: changing the height for one changes it for the other.
- **Material 3 Expressive.** Five bars: *Shape toolbar*, *Button group*, *Named tab*, *Docked* and *Glow*. While you scroll they fold to the open tab, except the docked one, which stays. Tonal shapes sit behind the header's and Reels' buttons, story rings turn wavy, and the share menu, the comments and the southstar21 Patches menu get flat, tonal surfaces. Nothing is blurred, so it works on every supported Android version. Wallpaper colors need Android 12 or newer; before that it's Material's purple.
- **Floating glass tab bar.** A frosted pill with live background blur, a subtle refracting rim and a grey capsule behind the selected tab.
- **Shrinks or hides while scrolling.** Scrolling down scales the whole bar down (every tab stays visible and tappable), or, with *When scrolling* set to *Hide*, slides it off the screen (and, if you like, the status bar with it). Scrolling up or switching tab brings it back. Only a real scroll counts, not a drag on a page that doesn't move.
- **Gliding selection.** Drag along the bar to slide the grey selection capsule between tabs, as on iOS, with a haptic tick per tab; let go to open the tab underneath. Switch on *Glass while dragging* to turn the capsule into clear glass while it moves.
- **Switch after the glide.** A tapped tab opens once the selection has glided to it, so the moment Instagram spends building the page doesn't stutter the glide (on by default). Instagram then gets the tap just after the glide.
- **Adaptive tint.** The glass frosts more when what's behind it would make the icons hard to read, and turns dark on Reels and in dark mode.
- **Frosted header.** On Home and Explore the feed runs up under the header and the status bar, blurred and faded towards the top edge of the screen, like the blur behind the bar at the bottom. When the header slides away the status bar stays frosted. As on iOS, the header's buttons (new post, notifications, saved, more) blend into it at rest and get glass circles while the feed scrolls fast. These and the glass sheets live on their own *Glass settings* page, under *Style* in the settings menu. *Header glass*, *Glass buttons* and *White title* (the Home title turns white once posts scroll under it) are on by default, and so are *Reels glass* and *Glass share menu*. *Glass comments*, which turns the comments on Reels and posts into the same frosted glass sheet as the share menu, with a glass field to type in, is off until you switch it on.
- **Reels.** With *Reels glass* each reel runs on behind the bar, and the strip under its caption is a frosted copy of the video that scrolls with it. *Full screen* zooms each reel to fill the screen, up behind the status bar like on iOS 26, *Clear glass* makes the bar clearer glass over Reels so the video shows through, and *Glass seek bar* turns the seek bar into a strip of glass whose thumb becomes a magnifying lens while you drag it. *Play and mute buttons* gives the round buttons in the middle of a reel the same glass (Android 13 or newer, on by default on new installs); Material 3 Expressive has a switch of its own that turns them into colored shapes. The first four are on by default and need the Liquid Glass bar, *Blur videos behind the bar* and Android 12 or newer. With the Solid bar, *Reels behind solid bar* does the same plainly. *Seek bar on every reel* (on by default) gives short reels a seek bar too, where Instagram shows none or only while you hold the reel.
- **Chats and screen edges.** *Glass chats* (off by default) makes a chat's top bar and message bar glass, with the messages scrolling on under them. On Instagram's newer chat screen the header and the message field float as pills of the navigation bar's glass over a soft blur at the top and bottom edges; *Blur messages* (on once Glass chats is) frosts those messages, and off it the bars are lighter, nearly solid glass. *Frosted screen edges* (off by default) blurs and fades Home and Explore as they scroll under the top of the screen and the bar, like iOS 26's scroll edge effect.
- **Glass settings page.** It lists every place the glass can be, each with its switch: the tab bar (which opens the Glass garage), the header, Reels, the share menu, comments, chats and the screen edges. *Frost*, *Milk* and *Rim light* set how every place looks, and a place can have its own with *Own feel* on its page. The header has its *Reach* and *Edge only*, Reels its *Strip height*, the share menu and comments their *Roundness*, and the share menu's *Glass buttons* and the comments' *Glass text field* can be switched off. Reset to defaults asks first.
- **Videos blur too.** Instagram normally plays videos in a separate layer apps can't see, which would leave the glass solid over them. *Blur videos behind the bar* (on by default) switches the player to Instagram's other way of drawing video, so the glass and the blur at the bottom of the screen blur videos like the rest of the feed.
- **southstar21 style.** A switch in the settings menu (on by default for new installs, off if you had the patches before) gives the bar thicker glass that bends what's behind it towards the edges. A press swells the selection into a drop of clear glass that bends what's under its rim outward, with rainbow fringes at the edge; it wobbles, stretches as you drag it and ticks over each tab. The bar shrinks back behind the drop, leans and glows under your finger.
- **Customize pages.** The solid bar's page has a live preview of the bar pinned at the top, drawn with the tabs your bar really has: tap and drag along it, scroll the sample feed under it, and it changes as you move each slider.
  - **Under the preview:** light or dark, three backdrops (photos, text, colors), pause, and hold to compare with the default look.
  - **A "?" on every setting** opens a short demo of what it changes: the bar sweeping that setting while it acts out a drag, taps or scrolling, or a small mock screen for the header blur, header buttons, share menu, comments and videos. The demos are drawn live, so they add no files.
  - **Solid:** color, rim, shadow, shape and selection.
  - **The garages:** the glass and the Expressive bars each have one, a full screen editor with your real bar on a stage at the top and a row of icons under it for what to change. Start from a ready-made look, save your own, share them as a short code, and compare the new bar with yours. Nothing changes until you tap Apply.
  - **Liquid Glass:** blur, refraction, opacity, vibrancy, clear edge, rim, end glare, shadow, tint, tilt light, shape, selection (shade, width, inset, 3D pill, glass while dragging, edge colors, drop size) and the southstar21 style. *Blur videos behind the bar* is on the Navigation bar page itself, with the other behavior switches.
  - **Shape:** height, side margin, bottom gap, roundness and tab inset.
- Taps on the tabs still reach Instagram, and so do long presses and taps on the selected tab.

Android 13+ gets the full effect, Android 12 gets blur without refraction, and older versions get a translucent tinted pill.

| Option | Default | |
|---|---|---|
| Blur radius | 4 dp | How frosted the glass is (0 to 40). iOS Instagram barely blurs. |
| Refraction | 60 | How strongly the edge bends what's behind it (0 to 100). |
| Content behind bar | on | Lets feeds scroll under the bar so there's something to see through the glass. Turn it off if the last row of a list ends up under the bar. |

The options only set where the in-app settings start. Once you have changed one in the app, patching again with another value leaves it as you set it.

<details>
<summary>How it works</summary>

A hook in `InstagramMainActivity.onWindowFocusChanged` (an unobfuscated method, so it should survive app updates) starts the extension, which finds the tab bar by its resource name and gives it a background drawable that re-records the views behind it into a `RenderNode` whenever something behind it changed, then runs that through a blur and an AGSL refraction shader.

</details>

### Look

Included by default, and off until you pick a look. One accent color across Instagram, with the backgrounds, shapes, type and layout to match. It needs Android 11 or newer, and a change applies after Instagram restarts.

- **Whole looks in one tap.** *Instagram* (as it ships), *Glass*, *Paper*, *Soft*, *Minimal*, *Neon*, *Calm* and *Bold*. Glass, Soft, Neon and Calm turn the Liquid Glass bar on too.
- **Color.** Seven colors (Grape, Rose, Ember, Forest, Ocean, Sand and Mono), your wallpaper's or your own take the place of Instagram's blue on buttons, links, story rings, badges, the like heart, icons and your chat bubbles. Each place has its own switch. *Like heart and red dots* and *Icons* still apply in the Instagram style, in its blue.
- **Backgrounds.** Dark mode as Instagram's gray, pure black or tinted; light mode white, paper or tinted.
- **Shapes and type.** Rounder or squarer corners and buttons, rounded profile pictures, post corners and posts as cards, one font for the whole app (Inter, DM Sans, Nunito, Space Grotesk, Newsreader, your phone's, or a font file you pick) and a text size from 85% to 130%.
- **Layout.** Compact or roomy spacing, larger stories, a thicker story bar, and a greeting or your own text at the top of Home.
- **Glow.** A soft light behind each post in the colors of its own picture, or following the video, also on Reels and in chats. It pauses on Battery Saver.
- **Next to HushGram and Piko.** Where one of them already changes the same thing, like the accent color, the font or Material You, Look stands down for that part and the studio says so.

<details>
<summary>How it works</summary>

The colors and sizes are written into a small resource table once, and Instagram reads that table from then on, which is why a change takes a restart. The font and text size are applied once as the app starts. Rounded posts, cards and the glow are applied once per post as it appears.

</details>

### Conscious gate

A daily time budget for the parts of Instagram made for endless scrolling, so you can still check in every day but stop where you chose to. It's included by default and stays off until you switch it on from its page in the [settings menu](#settings-menu).

- **One shared budget.** The home feed, Reels, Explore, stories and post feeds share one daily budget, counted only while one of them is on screen. Messages, searching for people and profiles keep working the whole time.
- **Frost, then the gate.** In the last 15 seconds the gated screens frost over and can only be scrolled, with a badge counting down. Then a gate closes them until the new day starts and pauses their videos. The tab bar stays usable, and swiping to Create or Messages still works.
- **Extra time, on purpose.** The gate can give you a few more minutes, but its button counts down first, so taking more time is a choice rather than a reflex.
- **Schedules.** Quiet hours keep the screens closed overnight, and a morning start keeps them closed until a set time.

| Setting | Default | |
|---|---|---|
| Gated screens | all on | Home feed, Reels, Explore, Stories and Post feeds, each with its own switch. Your own posts and saved posts stay open. |
| Weekday / weekend time | 20 / 30 min | The budget for Monday to Friday and for the weekend. |
| New day starts at | 4:00 | Scrolling after midnight still counts towards the night before. |
| Quiet hours | off | Closed from 23:00 until 07:00, both adjustable. |
| Morning start | off | Closed each morning until 09:00, adjustable. |
| Extra minutes | 5 min, once a day | How much the gate's button adds and how often; 0 times turns it off. |
| Wait before extending | 10 s | How long the button counts down before it can be used. |
| Gate message | | Your own words on the gate, instead of "That's the feed for today". |

The page also has a *Testing* group (*Start the frost now*, *Freeze now*, *Reset today*) for trying the gate without waiting for the budget.

<details>
<summary>How it works</summary>

The extension runs from the same main activity hook as the rest of the patches and counts time on a timer while the app is in focus. Each gated screen's largest list (or the whole screen for stories) is found by walking the view tree of its fragment; it is frosted with a `RenderEffect` blur on Android 12+ plus a tint, and a gate view placed over it lets drags through to the list while frosting, swallows taps once closed, and hands sideways swipes to Instagram's swipe navigation.

</details>

### Disable Reels

Takes Reels out of Instagram. Each part has its own switch on the patch's page in the [settings menu](#settings-menu), and the Reels tab itself is hidden with [Hide navigation buttons](#hide-navigation-buttons).

| Setting | Default | |
|---|---|---|
| Home feed | off | Drops reel posts and "Suggested reels" style units as the feed loads. |
| Explore | off | Drops Explore grid sections that contain a reel. Whole sections go, since removing single tiles would break Instagram's grid layouts. |
| Stop scrolling | off | A reel opened outside the Reels tab (from a message, a profile, the home feed or Explore) plays alone, with swiping to the next one locked. The Reels tab itself still scrolls. |
| Block Reels player | off | Reels don't open at all, including ones sent in messages, but the Reels tab still plays. |
| Quiet shared reels | off | Reels and posts sent to you in chats notify without a sound, a vibration or a popup. They stay in the notification list and the chat stays unread. Written messages notify as before. |

<details>
<summary>How it works</summary>

Instagram parses every home feed item, and every Explore section, through one method each; the patch returns nothing for reels there, which Instagram already skips. The Reels player's pager is found by its view id (`clips_viewer_view_pager`), and the player itself is closed from `ClipsViewerFragment.onViewCreated` when blocked. A push for a chat message names what was sent (`direct_v2_clips_share`, `direct_v2_media_share`), and Instagram has a silent kind of notification of its own; the patch marks those pushes as that.

</details>

### Hide ads

Takes ads out of Instagram. Each part has its own switch on the patch's page in the [settings menu](#settings-menu).

| Setting | Default | |
|---|---|---|
| Sponsored posts | on | Ads in the home feed, Stories, Reels and feeds opened from Explore. |
| Ad units in the feed | on | Ad carousels and "Why am I seeing ads" prompts that come with the home feed. |
| Group chat button | off | Hides "Send to new group chat" in the share sheet when you pick more than one person. |

Changes apply to newly loaded posts, so ads Instagram had already loaded may still show once.

<details>
<summary>How it works</summary>

Feed, Stories, Reels and the other feeds share one sponsored content controller, which receives every batch of ads Instagram fetches and slots them between posts. The patch empties each batch on arrival, which Instagram handles as a delivery with no ads. Ad units that come inside the home feed response (`AD`, ad pivots, ads feedback prompts) are dropped where each feed item is parsed, the same method Disable Reels uses.

</details>

### View profile picture

A small round button, the size of the story "+", sits on the bottom left of the profile picture on every profile page, however it's opened: search, DMs, notifications or your own profile, where the story "+" stays on the bottom right.

- **Full resolution.** The picture opens fullscreen in its original size, growing out of the avatar and shrinking back into it when closed. The small picture shows straight away and the full size one replaces it once it's downloaded, with the resolution shown at the bottom.
- **Zoom and close.** Pinch or double tap to zoom, drag down or up, or press Back, to close, tap to hide the controls.
- **Save it.** The download button saves the picture to **Pictures/Instagram**, exactly as Instagram serves it, without re-compressing.

<details>
<summary>How it works</summary>

Profile pages (`UserDetailFragment`) are tracked from `onViewCreated`, and each page's own view tree is watched so the button is added whenever its header is laid out, in any activity. It floats in the parent shared by the avatar (`row_profile_header_imageview_frame_layout`) and its story ring (`reel_ring`), which is drawn on top of the avatar, and follows the ring's position. On tap, the user is read live from the page's `UserDetailTabController`, which carries the full size picture (`hd_profile_pic_url_info`) once the profile has loaded.

</details>

### Hide navigation buttons

Included by default, with every tab still shown. Adds a **Navigation buttons** page to the settings menu with a switch for each tab: Reels, Messages, Search, Create, Activity (the heart, also the one at the top of the home page) and the rotating tab some accounts get, all off at first. Home and Profile always stay, because the menu button lives on Profile. Changes apply after Instagram restarts.

Hidden tabs are removed from the list Instagram builds the bar from, so you can't swipe into them either. If the tab Instagram would open at launch is hidden, Home opens instead.

### Bypass signature check

Instagram checks its own signature, which a patched app no longer matches. This stops it from rejecting itself.

### Remove build expired popup

Removes the popup Instagram shows once the installed version has aged, asking you to update.

<a name="community-instagram"></a><a name="community-youtube-music"></a><a name="community-reddit"></a><a name="community-x"></a><a name="community-youtube"></a><a name="community-pinterest"></a>

### Community

Beta. Adds **Community**, a gallery of Liquid Glass bar themes that other people made in the glass garage, and **Report a bug**, both on the settings menu's Home. It's included by default, and needs the Liquid Glass navigation bar patch, which it brings in. Nothing is sent anywhere until you open one of them and agree to the [privacy policy](https://github.com/southstar21dev/southstar21-patches-community/blob/main/PRIVACY.md). Your Instagram account is never used.

YouTube Music, Reddit, X, YouTube and Pinterest have it too, each with a gallery of its own and the same account if you sign in. An app shows the themes made in it first, then the ones from the other apps that its bar can show, marked with where they were made. YouTube Music's player bar has settings of its own, so it shows only its own. A theme's link opens it in the app it was made for.

- **Browse.** Theme of the month, Trending this week, Most added and Just shared, a search, and leaderboards of themes and creators, this month or all time.
- **Try on my bar.** A theme's page draws its bar live; *Try on my bar* opens it in the glass garage, where you can keep it or go back.
- **Share and rate.** Share your own build from the garage's share sheet with *Share to Community*. New themes are checked before they show in the gallery, and your Profile shows each one as *In review*, *Live* or *Not accepted*. Sharing and rating need an account (Google or GitHub); browsing and trying don't.
- **Profile.** Your handle, your avatar from a built-in set, your themes, and a *Danger zone* that deletes your account with everything you shared, your ratings and your bug reports. *Stop using Community* is there too, and in *Report a bug*: it takes your agreement back and nothing more is sent.

#### Report a bug, suggest a feature

Report a bug or suggest a feature from the app, without a GitHub account: in Instagram, YouTube Music, Reddit, X, YouTube and Pinterest alike. Both are rows on the menu's Home, and in Instagram every patch page ends with *Report a bug with* that patch and its known issues.

- **The form** asks which patch it's about (or that you can't tell), what happened and the steps. Switches add the phone and app details, the patch's settings (choices and switches only, never typed text) and the list of your other southstar21 patches that are on, and you can add up to 4 screenshots. Whether Piko, HushGram or Morphe Patches is installed always goes with it, so the issue says so, and their settings go only if you say yes. Before sending, it shows the issue as it will read on GitHub.
- **A suggestion** is what it should do, why if you like, the patch if it belongs to one, and screenshots. Of your phone it says only the app's version and the patches'.
- **Checked first.** Reports wait on the server until they are approved, then become issues on this repo, posted by the project's bot account. Signed in with GitHub, *Mention me* adds your GitHub name so you're notified.
- **Your reports** shows each one's state (being checked, open, fixed, closed) and the replies on GitHub, and *Open issues* lists the bugs and suggestions already there, so you can look there first. Deleting a report removes it from the server and replaces its issue's text on GitHub; screenshots already there may stay at their links.

<details>
<summary>How it works</summary>

Community talks to the southstar21 Patches server ([southstar21-patches-community](https://github.com/southstar21dev/southstar21-patches-community), PocketBase), never to Instagram or the other apps. Themes are glass bar build codes, so no pictures are stored: every preview is drawn from the code. Bug reports wait on the server until they're approved, then become GitHub issues, and GitHub's webhook brings replies and closes back to them.

</details>

### Mascot

Beta. It's included by default, and stays out of sight until you switch it on in the settings menu. A little drawn friend that lives on the tab bar.

- **Five characters** (Mochi, Bitsy, Bean, Boo and Loaf) in seven colors, with a few things to wear. The first time it's switched on, a hello sheet lets you pick one and name it.
- **Three homes:** on the tab bar (it hops to the tab you open and rides the bar as it shrinks), a floating bubble tucked into the screen edge, or along the edges.
- **Alive.** Its eyes follow your finger, it drifts towards taps, runs while you scroll, naps when you stop and catches the hearts of your likes. Pet it, throw it, tuck it into the bar, or long-press it for a menu (nap, hide for an hour, change mascot, settings). In Reels it dims and sits down into the bar, and after a long Reels run it yawns.
- **Never in the way.** A tap meant for one of Instagram's buttons under it goes to the button.
- **Mascot studio.** Its page has a live preview and a full-screen studio (Look, Home, Moves, Quiet) with Apply and Reset to defaults.

<details>
<summary>How it works</summary>

The mascot is drawn with paths in an overlay only as big as itself, started from the same main activity hook as the other patches. It draws nothing while it sleeps or is hidden, and checks what's under it only on a touch, when scrolling stops and when the page settles, never on every frame.

</details>

### Liquid Glass navigation bar (YouTube Music)

YouTube Music's bottom tab bar and the mini player as Liquid Glass in the southstar21 style, with the mini player docked beside the tabs.

- **Floating glass tab bar.** A clear glass capsule, 8 dp from the screen edges, with live blur and a strongly refracting rim. Pressing a tab no longer shows Android's ripple: the glass is the feedback.
- **Docked mini player.** While something plays, the tab bar narrows and the mini player shrinks to its round album art beside it, ringed by the song's progress. Above them a full width glass bar shows the title and artist with previous, play/pause and next buttons; tap the title or the art to open the player. The Library's *New* button moves up to sit above it. Opening the full player fades the glass out and grows the art from its spot by the tabs, bringing YouTube Music's own background and artwork corners back.
- **Content behind the glass.** Pages scroll on behind the bar and the mini player instead of stopping above them.
- **Gliding selection.** Press the selected tab and it swells into a drop of clear glass you can drag between tabs; let go to open the tab underneath.

The blur radius, refraction strength (60 by default; *Off* turns refraction off everywhere, on the bar, the drop and the player's buttons) and southstar21 style come from the patch options in Morphe Manager. How the glass is drawn is switched inside the app: a sliders button in YouTube Music's top bar, next to the notifications bell, opens the **southstar21 Patches** menu, laid out like the Instagram one. Its *Liquid Glass* page has two style cards, which apply right away:

- **Lightweight** (the default) draws the glass the way Morphe Patches' own glass navigation bar does, and is much smoother on most phones. What's behind the glass goes through one blur with a little extra color, under a translucent fill, a sheen and a painted shadow. There's no refraction, no blurred band along the bottom of the screen, the player's buttons are painted glass circles that still swell under your finger, and the full player keeps YouTube Music's own background instead of the blurred album cover. Android 14+ gets the blur; older versions get a solid pill, since a blur redrawn while the player moves can crash the app on Android 12 and 13.
- **Full Liquid Glass**: refraction on the bar, the selection drop and the player's liquid buttons, plus the blurred band along the bottom. Where YouTube Music shows the album art across the whole top of the player, the art melts into the blurred cover below it, darkened just enough for the text. Android 13+ gets the full effect, Android 12 gets blur without refraction, and older versions get a translucent tinted pill.

<details>
<summary>How it works</summary>

A hook in `MusicActivity.onWindowFocusChanged` (unobfuscated) starts the extension. The tab bar is a Material `TabLayout` (`pivot_bar`); its tab strip's padding shapes the capsule, so the bar's own padding, which YouTube Music keeps resetting, is never touched. `WatchWhileLayout` measures the bar and rests the player (a bottom sheet) just above it; two hooks in its `onMeasure` give the content the full height so it runs on behind the glass, and lower the player's resting height so the mini player sits in the bar's row. The bar then narrows with a right margin and the mini player with margins of its own, so each keeps its own touches. The album art is placed and sized from the docked slot, blended with YouTube Music's own animation as the player opens. The progress ring, the title and the playback buttons use YouTube Music's media session. The mini player is the top of the player page, whose background is wrapped so it shows the glass while the player is collapsed.

</details>

### Hide Ask Music button

Removes Ask Music, YouTube Music's AI assistant (the sparkle button), from the top bar next to the notifications bell, the full player, the mini player, the video's fullscreen controls and the search bar, along with its banner. The rest of each bar closes the gap. It's off by default in Morphe Manager; once included, it's on, and the southstar21 Patches menu (*Hide Ask Music*) can switch it off again, which brings the buttons back right away.

<details>
<summary>How it works</summary>

No hooks in YouTube Music's code: the extension hides the buttons after each layout pass, since YouTube Music shows them again whenever it builds a screen. The player's, mini player's, fullscreen and search bar buttons have ids of their own. The top bar's buttons are generic ones YouTube Music fills from its server's data, so Ask Music is told apart by its label, YouTube Music's own translated "Ask Music" string. Lists are skipped while looking, as none of the buttons is in one and a list lays itself out on every frame it scrolls.

</details>

### Disable dynamic player color

YouTube Music colors the full player's background from each song's album art, so it changes with every song. This patch keeps it one neutral color. It's off by default, both in Morphe Manager and once included: switch it on in the southstar21 Patches menu (*Neutral player color*), where the color can be chosen too: *YouTube Music* (the color it shows between songs, from the app's theme), *Black*, *Dark grey* or *Custom*, a color of your own picked with a hue and a shade slider (kept muted and dark so the player's white text stays readable). With the full Liquid Glass style the neutral color also takes the place of the blurred album cover behind the player. Changes apply to the player right away.

The Up next sheet (the queue you pull up over the player) takes on the song's colors as well. Its own switch, *Up next sheet*, keeps it the same neutral color, with or without the player's background. The lyrics have their own switch too, *Lyrics*: no song color and no blurred album art behind them, just the neutral color.

<details>
<summary>How it works</summary>

YouTube Music colors the player in one method of its player page controller, which takes the two colors (top and bottom) and puts them on the page's gradient, on the color that fades in while swiping between songs, and on the scrims. The patch passes both colors through the extension at the start of that method. To apply a changed setting at once, the extension runs the method again with the last song's colors. The Up next sheet gets its color from the one call to `PlayerBottomSheet.setBackgroundColor`, whose color goes through the extension too. The lyrics panel (`watch_engagement_panel`) has no hook: before each frame while it shows, the extension recolors its header and content backgrounds, hides the blurred album art behind the lyrics and tints the fades above and below them.

</details>

### Player tweaks

Options for the full player and the mini player in the southstar21 Patches menu (*Player tweaks*):

- **Icon-only buttons.** The buttons under the song (like, lyrics, comments, save, share, download, mix) show only their icons, without labels or counts, and move closer together. They change the next time they're built, for example on the next song.
- **Hide dislike.** The dislike button is left out of the like and dislike button under the song, with no gap, so like is a button of its own. It changes the next time the buttons are built.
- **Button order.** The buttons under the song in your own order: drag them into place by their handles under *Button order*, or put YouTube Music's own order back with *Reset*. Each song's buttons follow that order: a button a song doesn't have is skipped (Comments counts also when a song has its comments turned off), and one the list doesn't name goes after the others. It changes the next time the buttons are built.
- **Hide album art**, separately for the player and the mini player. In the player the art goes while a song plays (videos still show). In the mini player the gap closes: with Liquid Glass the docked art and its ring go and the tab bar keeps the whole row, under the glass playback bar.
- **Album art size.** The player's art at *90%*, *80%* or *70%*, songs only (album art across the whole top of the screen keeps its size), and the mini player's art *Small*, *Default* or *Large* (without Liquid Glass).
- **Square album art.** YouTube Music shows some accounts the album art across the whole top of the screen, behind the status bar and the buttons. With this on the full player keeps the square, framed cover. It applies after a restart, and changes nothing where the player already has the square cover.
- **Double tap for the video.** A double tap on the middle of the album art switches to the song's video and back, by pressing YouTube Music's own Song and Video switch. YouTube Music likes a song on a double tap there: with this on it never does, also for songs without a video. A double tap near the sides still seeks.
- **Button size.** Play, previous, next, shuffle and repeat *Small*, *Default* or *Large*, with their glass if Liquid Glass is on.
- **Covers in Up next.** The covers in the queue at their default size, *Large*, *Larger* or *Largest*.
- **Album from the title** (off by default). A tap on the song's title in the full player opens the album, single or EP it's from, with the same command as Go to album in the song's menu. Songs without one (videos, your uploads) keep YouTube Music's own tap.
- **Spinning album art** (off by default). The mini player's art becomes a round record that turns while a song plays and slows to a stop when you pause, with the song's progress as a ring around it. It works on YouTube Music's own mini player and on the docked Liquid Glass one. Videos stay as they are, and with battery saver on or the phone's animations off only the ring shows.
- **Save instead of cast.** A Save button in the cast button's place in the mini player (without Liquid Glass). It opens YouTube Music's own Save to playlist list for the song that's on.
- **Long press to seek** (10 s by default). Long-pressing the mini player's previous or next button skips back or ahead 5, 10 or 15 seconds instead of changing the song. It works on the previous and next buttons of Morphe Patches' *Miniplayer previous and next buttons* and on the Liquid Glass playback bar. *Keep seeking while held* goes on skipping until you let go, *In the full player too* adds it to the full player's buttons, and *Hide the seek notice* leaves out the "+10 s".
- **Drag to seek** (on by default). Dragging sideways along the mini player's progress line at its bottom edge seeks through the song, with the time shown while you drag. With Liquid Glass, hold the song's title for a moment, then drag: a quick swipe still changes the song.
- **Seek bar and times.** The seek bar in its default thickness, *Thick* or *Thicker* (it still grows a little while you drag it, and the round handle keeps its size), and the elapsed and total time under it in their default size, *Large* or *Extra large*, and in *Bold* like the song's title. *Seek bar color* gives the part that has played another color, in the player, on the mini player's line and on Liquid Glass's ring.
- **Playback speed button.** A button at the top of the player, from 0.5× to 2×. The speed is kept for every song, or noted for each song on its own. While Morphe Patches' own playback speed is on, theirs is used.
- **Play the last song** when Bluetooth connects, when a headset is plugged in, or when YouTube Music opens, each with its own switch. It never starts during a call, over other sound, or on the speaker because headphones went away. The Bluetooth one asks for Android's *Nearby devices* permission. The headset one works while YouTube Music is open or in the background.
- **Fade.** The volume rises over the first seconds of each song (*Fade in*: 1, 2, 3 or 5 s) and falls over its last ones (*Fade out*: 2, 3, 5 or 8 s), each set on its own. *Intensity* is how low they go: *Light* to half the volume, *Medium* to a quarter, *Full* (the default) to silence. *Fade on* keeps them to Bluetooth, to a wired headset, or to both.
- **Keep the player open on Mix** (on by default). On some versions, starting a mix from its button under the song drops the player to the mini player. With this on the player stays open; swiping down or the collapse button still close it.

<details>
<summary>How it works</summary>

The buttons under the song are Litho components built from YouTube Music's server data, so the labels are drawn, not views. The patch passes every text a Litho text component builds through the extension, along with the component's conversion context; texts whose component path starts with `video_action_bar.eml` come back empty. The layout styles YouTube Music's server gives those components go through the extension the same way: the labels get none (so their margin goes), the buttons lose their minimum width, and the like button's animation gets a box the size of the other icons, so each button is little more than its icon. The extension then centers each icon in its button, as YouTube Music leaves a little more padding where the label was. The times' paints are scaled, and made bold if chosen, where `MusicPlaybackControlsTimeBar` sets them up. Its seek bar takes its heights when it's set up: in the newer style the bar grows between a resting and a dragging height handed to an animator, and both go through the extension; in the plain style it's laid out 2 dp high in `onMeasure`, which the extension scales too. When the thickness changes, the time bar is set up again the way YouTube Music's player controls do when its style changes. Mix is handled in `WatchWhileLayout`: its touches note a tap on the button bar, and its method that moves the player to a new state refuses MINIMIZED for two seconds after one. The album art (`watch_fragment_container` and the pager over it) is faded out and scaled before each frame, blending the player's and the mini player's settings by how far the player is open, while `player_thumbnail` shows, which it does for songs only. In the mini player the art's slot (`mini_player_watch_fragment_spacer` and the swipeable pages' thumbnails) gets the chosen size; the frame after such a change is skipped, so a new song never flashes in the old size. Seeking goes through YouTube Music's media session. The drag along the mini player is read in `WatchWhileLayout`'s touches: once it moves sideways the extension keeps the touches and YouTube Music's views get a cancel. To hide dislike, the patch shares Hide Home shelves' hook on the converter that builds Litho components: the like and dislike halves of the pill (`video_action_button_pill.eml`) have the same path, so the dislike half is told apart by its data, which names its icon (`thumb_down`) and has no like animation. It's swapped for an empty component, and so is the line between the halves. For the button order, the patch hooks the step that converts an element's children one index at a time: for the bar's collection, each index goes through the extension, which hands back the index of the button that belongs in that slot, told apart by its data (its icon or the panel it opens, the same in every language). Each button's data also has the space before and after it (the first and last carry the bar's leading and trailing space), so once a moved button's own layout style is applied, the extension sets its start and end margins to the space of the button that was in its slot. The fades scale the volume Media3's audio sink gives its track (the one method that calls `AudioTrack.setVolume`); a ticker on a thread of its own sets it by where the song is, read from YouTube Music's own media session, which its playback notification carries.

</details>

### Notification tweaks

The playback notification, which is also the media player on the lock screen and in quick settings, in the southstar21 Patches menu (*Notification tweaks*):

- **Repeat instead of like** (on by default, Android 13 and up: older versions build the notification's buttons another way and keep YouTube Music's own). YouTube Music's own repeat button takes the like button's place, so it cycles off, repeat all and repeat one as in the app.
- **Hide album art.** The album art is left out of the notification and the lock screen's player. In its place, *Instead of the album art*: *Album color* (a plain background in the song's own color, the default), *Black*, *Dark grey*, or *System* (your phone's own pick, a bright green on some phones). The notification and the lock screen get the art from the same place, so they can't be set apart.

The notification picks up a change the next time it updates, for example on the next song.

<details>
<summary>How it works</summary>

YouTube Music gives its media session a list of custom buttons and the system shows the first ones that are switched on. The patch passes that list through the extension as it's read, which moves repeat (`loop_mode_action`) into like's (`thumbs_up_action`) place. The album art reaches the system twice: in the session's metadata, set in the support library's `setMetadata`, and as the notification's large icon. Both pass through the extension, which swaps the art for a small bitmap of the chosen color when asked.

</details>

### Lock screen art

Part of *Notification tweaks*, with its own page in the southstar21 Patches menu (*Lock screen art*). The patch adds a live wallpaper to YouTube Music, *YouTube Music album art*, that shows the playing song's album art on your lock screen:

- **Your lock screen follows your music.** Once a song plays, the lock screen shows its album art and changes with each song. While it's paused the art turns grey. A song YouTube Music only loads as it opens (the last one from before) doesn't count: the art waits until something plays.
- **Your picture the rest of the time.** When nothing plays (the music stopped, or YouTube Music was swiped away), it shows a picture you pick, or black. Apps can't read your wallpaper, so pick the one your lock screen has now and it looks as it did. YouTube Music keeps its own copy of it.
- **Set up in two steps** on the page: pick your picture, then tap *Set* and choose *Lock screen* in your phone's wallpaper preview. If your phone only offers both screens, pick that: the art then shows only while the phone is locked, and the home screen keeps your picture.
- **Album art**: *Blurred backdrop* (the art in the middle, sharp, over a blurred and darkened copy of it, the default) or *Fill the screen*.
- **Size and position.** With *Blurred backdrop*, how wide the album art is and how far down the screen it sits, so notifications and the media player don't cover it. The preview follows as you drag.
- **Show audio quality** (off by default). The song's codec, average bitrate and sample rate, small on the album art, as YouTube Music's player reports them. Nothing shows when it doesn't.
- **Effect**: *Rain*, *Snow* or *Fireflies* over the album art (never over your picture), moving only while it's in sight.

The page opens with a live preview of your lock screen. Your own wallpaper is never changed, so to stop, set another one in your phone's settings. While it's your wallpaper, YouTube Music keeps running in the background to draw it.

<details>
<summary>How it works</summary>

The art comes from the metadata YouTube Music gives its media session, read before *Hide album art* swaps it, and the session's controller tells when the music plays, pauses or stops. The wallpaper is a `WallpaperService` the patch adds to YouTube Music's manifest, with a small activity for the photo picker. Each picture is drawn once for the screen's size on a background thread and kept on the GPU; on screen the wallpaper only crossfades between pictures and greys the art, and draws the effect at up to 30 frames a second while it's visible. Set on both screens, it tells the lock screen apart by whether the phone is locked (screen off, screen on and unlock broadcasts). When YouTube Music is closed, the system starts it again to draw the wallpaper, which then draws your picture before its first frame. The audio quality comes from the event YouTube Music's player sends its own Stats for nerds whenever it picks an audio or video format, matched to the playing song by its video id. Changing the wallpaper and putting it back instead doesn't work on every phone: on Samsung's, clearing a lock screen wallpaper leaves it black.

</details>

### Hide Home background

YouTube Music puts a colored picture, picked from your recommendations, behind the top bar and the chips on Home. This patch hides it, so Home is plain black like the rest of the app. It's off by default in Morphe Manager; once included, it's on, and the southstar21 Patches menu (*Hide Home background*) can switch it off again.

<details>
<summary>How it works</summary>

No hooks in YouTube Music's code: the picture is one view, `background_image_container`, which YouTube Music shows on Home only. The extension makes it invisible before each frame that follows a layout pass, as YouTube Music shows it again when Home is built again.

</details>

### Hide Home shelves

Home is a stack of shelves YouTube Music picks for you. In the southstar21 Patches menu (*Hide Home shelves*) every shelf Home has shown is listed by its title, like *Forgotten favorites*, *Podcasts for you*, *Music videos for you* or *Your downloads*: switch one on and it's hidden on Home. Other pages, like Search, keep their shelves. Titles are in your app's language, so this works in any language, but changing the app's language lists them again and the ones you hid have to be picked again. *Hide speed dial* hides the grid of tiles at the top of Home; YouTube Music lays it out as a fixed grid, so it goes as a whole. Home keeps the shelves it has built, so these changes apply after YouTube Music restarts (the menu offers to restart it) or the next time Home loads (pull it down to refresh). *Hide Your downloads* hides the shelf with your downloaded playlists by what it holds, so it stays hidden in any language. *Hide smart downloads prompts* (on by default) hides Premium's prompts to turn on smart downloads: the banner in the *Your downloads* shelf on Home (when that's all the shelf has, it goes too) and the card in your downloads. Smart downloads can still be turned on in YouTube Music's settings.

<details>
<summary>How it works</summary>

Home is built from Litho components, each from YouTube Music's server data. The patch hooks the converter that builds a component from its element (the method that throws "Element missing type"), right before it returns. The extension sees the component's path from the conversion context and, only when it may need it, the element's data (its protobuf, encoded by the native code). A shelf is a top component, with an empty path: when its data has a hidden title as a whole protobuf string near its start or its end (where its header sits, before or after its items), the component returned is swapped for Litho's empty one. The titles listed come from the shelves' headers (`music_shelf_header.eml`), whose data has the title right after their name. YouTube Music's own code still runs in full, and the method keeps its one return, which is where Morphe Patches' Litho filter hooks it too. The speed dial (`music_speed_dial_shelf.eml`) keeps its shelf, so its spacing stays, and only its content (its parts, the grid and its controls) goes: an empty first item left the next shelf right under the chips, and as the list then guesses it's scrolled, Home showed the line under the top bar. *Your downloads* (`music_downloads_shelf.eml`) is built by YouTube Music itself and has its header and its smart downloads banner (`music_compact_banner.eml` with `smart_downloads_promo`) one level deeper; the banner goes like a shelf. The card in your downloads is a view of its own (`music_auto_offline_education_shelf`), not Litho, which YouTube Music puts in the page's list: before each frame that follows a layout pass, the extension collapses it in the list (gone, with no height or margins).

</details>

### Library tweaks

Library and search options in the southstar21 Patches menu (*Library tweaks*), the first two on by default:

- **Search in downloads.** YouTube Music can search your downloads itself, from a list of them it keeps on the phone, but its servers leave that off for most accounts. With this on, search gets a **Downloads** tab with the downloaded songs, albums and playlists that match. Offline, search opens on it. Online, the tab shows when YouTube Music's servers send it. It applies the next time YouTube Music starts.
- **Remember the filter.** The Library opens with the filter you last picked at its top (Playlists, Songs, Albums...), also after YouTube Music restarts. Clearing the filter opens it on everything again, and so does resetting Library tweaks or all settings.
- **Hide past searches.** Search opens empty, without your past searches and YouTube Music's suggestions under them. What it suggests while you type still shows, and your search history isn't changed.
- **Hide Liked songs.** Liked songs isn't among the Library's playlists. The playlist and your likes stay as they are.

<details>
<summary>How it works</summary>

LocalSearchUtils (found by its name, which R8 keeps as a string) asks a getter of the server's client settings whether to search downloads. The patch passes that getter's answer through the extension, which turns it on. YouTube Music checks the same getter to keep its AppSearch index of the downloads, so the index and the tab come on together.

The Library's chips are Litho views in a horizontal strip under the page's header. Each chip's accessibility delegate is wrapped, as a click always reports to it, so the extension notes the chip tapped by its label and where along the strip it sits (or that the filter was cleared, also on the downloads page YouTube Music opens the Library on while it thinks it's offline). Each page is a fragment tagged with its browse id, and androidx notes the fragment on its view, so a tap only counts on the Library's own page, however it came back (its tab, or Back from a playlist), and never on Home's or another page's chips. The patch hooks the navigation the bottom bar's tabs go through, and once the Library opened from its tab has its chips, the extension taps the chip with that label (scrolling along to find it). Without that chip it waits: after a restart the Library may first show a short strip of its own (downloads and device files) before its real chips come. Only a pick noted without a label goes by its spot. The first chips a page shows may not take a tap yet, so it taps again if the filter doesn't show. YouTube Music keeps the Library's page while it runs, so this matters after a restart.

</details>

### Custom logo

Changes the YouTube Music logo in the top left of Home, in the southstar21 Patches menu (*Custom logo*). *Show* picks the logo and its name, only one of them, or nothing. The round mark takes one of six colors or your own, the name can be anything up to 16 letters, in YouTube Music's font, in white or in the mark's color, and both come in four sizes. A long press on the spot opens the menu either way, also with nothing there. While Morphe Patches' *Custom header logo* is chosen, theirs shows.

### List cover size

Songs in a playlist have a small cover on their left. This patch makes it bigger: pick *Default*, *Large*, *Larger* or *Largest* in the southstar21 Patches menu (*List cover size*), a sixth, a third or half again YouTube Music's own size. Each row grows to fit, and the play button and the playing bars follow the cover. Other lists built from the same rows, like the library's, get the same size; rows in carousels and anywhere in search (its suggestions, its results and their Downloads tab) keep theirs. It's off by default in Morphe Manager; once included, the covers are *Large*. A new size shows as the rows are filled in again (scroll, or open the list again).

<details>
<summary>How it works</summary>

The rows are YouTube Music's own views (`music_two_column_item`), not Litho. Rows in a list keep their layout's cover size (`two_column_item_image_size`, 48 dp), so the patch hooks the binders that fill the rows in, found by the method they use to size covers in carousels: once a row is filled in, the extension gives its cover frame (`thumbnail_parent`) and its overlay (`thumbnail_overlay_parent` and the play button in it) the chosen size. It only changes views that have one of the sizes it hands out, and leaves rows with a fixed width (carousels) alone. Search's lists fill in the same rows: those keep the default size, told apart by whether search is on screen (its `suggestions_container`, or its results page's `search_result_toolbar`), as a row is filled in before it's added to its list.

</details>

### The bar in Reddit, X, YouTube and Pinterest

These four apps have the same patch, *Liquid Glass navigation bar*, and the same bar. It takes the place of the app's own, with the app's own tabs, icons and badges, and the page scrolls on behind it.

- **Three styles.** *Liquid Glass*, which you start with, in the southstar21 style: a press swells the selection into a drop of clear glass you can drag between the tabs. *Solid* is a plain pill and the lightest on the phone. *Material 3 Expressive* has five bars with bold, springy shapes in your wallpaper's colors.
- **A garage for each style.** A full screen editor with your bar on a stage at the top. For Liquid Glass and Expressive there are ready-made looks to start from, and you can save your own and share them as a short code. A code only loads in the app it was made in.
- **Shrinks while scrolling.** Scrolling down makes the whole bar smaller, or slides it away if you pick *Hide*, and scrolling up brings it back. The Expressive bars fold to the open tab instead, and the docked one stays.
- **Frosted screen edge.** The page blurs and fades towards the bottom of the screen, behind the bar. *Edge only* makes that a thin lip, and it can be switched off.
- **In the app.** Everything is set in a **southstar21 Patches** menu inside the app, at the top of its settings. Style and look change right away; switching the bar itself on or off takes a restart of the app.

Glass bends what's behind it on Android 13 and newer. Android 12 gets the blur without the bending, and older versions a tinted pill.

### Liquid Glass navigation bar (Reddit)

[The floating bar](#the-bar-in-reddit-x-youtube-and-pinterest) for Reddit 2026.40.0, on Android 12L or newer. It needs no other patches.

- **Where to set it up:** the southstar21 Patches card at the top of Reddit's settings, the row of that name at the top of its sidebar, or hold Home.
- **With Morphe Patches 2.8.0:** both work together. The bar shows the buttons as you hid, added or ordered them there, from two to six of them. While Morphe's *Custom bar style* is on, their bar shows and this one stays away. *Compatibility* in the menu lists what overlaps and can turn that one off.
- **If Reddit closes unexpectedly** with the bar on, the next start has Reddit's own bar, and the menu lets you try again.

### Liquid Glass navigation bar (X)

[The floating bar](#the-bar-in-reddit-x-youtube-and-pinterest) for X 12.53.0-prod.01, on Android 9 or newer. It needs no other patches.

- **Where to set it up:** the southstar21 Patches card at the top of X's settings, or the row in its sidebar, right above *Settings and privacy* (above Piko's own row, if you patched Piko in and it has one there).
- **Post button:** X's + button stands beside the bar and looks like it: the same glass, the same solid color, or the open tab's color with an Expressive bar. *Post button in the bar* in the menu puts X's own back above it, in the bar's colors. With the docked bar and on a very narrow screen it stays there by itself, so the tabs don't get too small.
- **With Piko 3.13.0:** both work together. The bar shows the tabs in the order you set in Piko, with its shortcuts and hidden badges, as long as there are two or more. *Compatibility* in the menu lists what overlaps.
- **Signing in:** X checks the app and the phone when you sign in. It worked for me in a patched 12.53.0, but X can change that on its side at any time.
- **If X closes unexpectedly** with the bar on, the next start has X's own bar, and the menu lets you try again.

### Liquid Glass navigation bar (YouTube)

[The floating bar](#the-bar-in-reddit-x-youtube-and-pinterest) for YouTube 21.40.166, on Android 10 or newer, and for 21.35.448 if you're still on Morphe Patches 2.8. The mini player stands above it.

- **What it needs:** *MicroG support* from Morphe Patches and [MicroG-RE](https://github.com/MorpheApp/MicroG-RE), like YouTube Music. Turn on **Expert mode** in Morphe Manager and patch with both sources ticked. Without it, patching stops with a message saying so.
- **Where to set it up:** the southstar21 Patches row at the top of YouTube's settings, or hold Home.
- **With Morphe Patches 2.8.0:** the bar shows the buttons as you hid, added or ordered them there, from two to six of them. Morphe has two glass bars of its own: while one of them is on, theirs shows and this one stays away. *Shrink while scrolling* here goes before their auto-hide. *Compatibility* in the menu lists what overlaps and can turn off what clashes.

### Liquid Glass navigation bar (Pinterest)

[The floating bar](#the-bar-in-reddit-x-youtube-and-pinterest) for Pinterest 14.47.0, on Android 10 or newer. It needs no other patches, and I haven't tried it together with anyone else's.

- **Where to set it up:** the southstar21 Patches card in Pinterest's settings, or hold Home.
- **Which tabs:** the ones Pinterest gives your account, which aren't the same for everyone.

## Settings menu

Every patched Instagram gets a **southstar21 Patches** button in the top bar of your own profile, next to Threads and ☰, and a row of the same name in Instagram's own *Settings and activity* (under HushGram's, if you have it). It opens a menu listing every patch you included, each with its own page where it can be switched on and off and configured. A search at the top finds a setting by name or by what it does.

Patches you didn't select in Morphe Manager aren't listed. **Community** and **Report a bug** are always on Home; without the Community patch their rows say so. **Compatibility** has a page each for HushGram and Piko, listing the settings of theirs that overlap with these patches and letting you pick whose to keep. **Changelog** shows what's new in each release, **Restart Instagram** applies settings that only take effect at launch, and **Reset all settings** puts everything back to its defaults.

YouTube Music gets the same menu, in its dark colors, behind a sliders button next to the notifications bell in Home's top bar. It lists the included patches with settings (Liquid Glass's lightweight or full glass, Hide Ask Music, Neutral player color, Player tweaks, Notification tweaks, Lock screen art, Hide Home background, Hide Home shelves, Library tweaks, List cover size and Custom logo), a **Compatibility** page for the settings of Morphe Patches' own YouTube Music patches that break these ones (it turns them off for you), and **Restart YouTube Music** and **Reset all settings**. Most changes show right away or on the next song. Those that only show once YouTube Music starts again (Home's shelves and speed dial, searching your downloads) are collected in a bar at the bottom of the menu, whose **Restart** button shows a short southstar21.dev screen, opens YouTube Music again and confirms the changes are applied. A long press on the YouTube Music logo in the top left opens the menu too, so the sliders button can be switched off (*Button in the top bar*) to save room. The first time YouTube Music opens with the patches, a welcome card points at that button, thanks you for installing, and explains how to switch to the full Liquid Glass.

Reddit, X, YouTube and Pinterest have a menu of the same kind, opened from a **southstar21 Patches** card in the app's own settings. It has the bar's style and garages, a **Compatibility** page, a search, its own language, **Restart** and **Reset all settings**.
