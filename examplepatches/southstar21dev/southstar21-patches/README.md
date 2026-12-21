<p align="center">
  <img alt="southstar21.dev: patches for Instagram and YouTube Music, with real Liquid Glass refracted by AGSL shaders. Patched with Morphe, tuned from a menu inside the app." src=".github/readme/banner.webp" width="100%">
</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=southstar21dev/southstar21-patches"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/readme/button-add-to-morphe-dark.svg"><img alt="Add to Morphe" src=".github/readme/button-add-to-morphe-light.svg" height="70"></picture></a>
  <a href="CHANGELOG.md"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/readme/button-changelog-dark.svg"><img alt="Changelog" src=".github/readme/button-changelog-light.svg" height="70"></picture></a>
  <a href="https://ko-fi.com/southstar21dev"><img alt="Buy me a coffee on Ko-fi" src=".github/readme/button-kofi.svg" height="66"></a>
</p>

<p align="center">
  <a href="https://github.com/southstar21dev/southstar21-patches/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/southstar21dev/southstar21-patches?sort=semver&label=Release&style=flat&labelColor=30363d&color=0B0B0F"></a>
  <a href="https://github.com/southstar21dev/southstar21-patches/releases"><img alt="Downloads" src="https://img.shields.io/github/downloads/southstar21dev/southstar21-patches/total?label=Downloads&style=flat&labelColor=30363d&color=0B0B0F"></a>
  <a href="https://github.com/southstar21dev/southstar21-patches/actions/workflows/release.yml"><img alt="Build" src="https://img.shields.io/github/actions/workflow/status/southstar21dev/southstar21-patches/release.yml?branch=main&label=Build&style=flat&labelColor=30363d"></a>
  <a href="LICENSE"><img alt="License GPL-3.0" src="https://img.shields.io/badge/License-GPL--3.0-0B0B0F?style=flat&labelColor=30363d"></a>
  <br>
  <!-- APP_BADGES_START -->
  <img alt="Instagram 459.0.0.47.68" src="https://img.shields.io/badge/459.0.0.47.68-0B0B0F?style=flat&labelColor=30363d&logo=instagram&logoColor=white">
  <img alt="YouTube Music 9.46.51" src="https://img.shields.io/badge/9.46.51-0B0B0F?style=flat&labelColor=30363d&logo=youtubemusic&logoColor=white">
  <!-- APP_BADGES_END -->
</p>

## What you get

<table>
  <tr>
    <th width="50%">Instagram</th>
    <th width="50%">YouTube Music</th>
  </tr>
  <tr>
    <td valign="top">
      <ul>
        <li>Liquid Glass tab bar in two styles</li>
        <li>Community: glass bar themes shared by other people, and bug reports from the app</li>
        <li>Look: one accent color, font, shapes and glow across the app</li>
        <li>Conscious gate: a daily scroll budget</li>
        <li>Reels out of the feed and Explore</li>
        <li>No ads, full size profile pictures</li>
        <li>A little mascot on the tab bar</li>
      </ul>
    </td>
    <td valign="top">
      <ul>
        <li>Glass tab bar with the mini player docked beside it</li>
        <li>No Ask Music button</li>
        <li>One neutral player color</li>
        <li>Player, notification, Home and Library tweaks</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td align="center" valign="middle"><img alt="The Instagram Liquid Glass tab bar over scrolling text, bending and mirroring the lines at its rim and under the selected tab" src=".github/readme/instagram-bar.png" width="100%"></td>
    <td align="center" valign="middle"><img alt="The YouTube Music glass tab bar with the mini player docked above it and the song's cover beside the tabs" src=".github/readme/youtube-music-bar.png" width="100%"></td>
  </tr>
</table>

## Install

1. Install [Morphe Manager](https://morphe.software) 2.10.2 or newer, then tap **Add to Morphe** above, or add `https://github.com/southstar21dev/southstar21-patches` as a patch source by hand.
2. Download the app's **APKM** bundle from APKMirror, in the version listed under [Patches](#patches).
3. Patch it in Morphe Manager, choose your patches and install. Uninstall the Play Store version first: the patched app is signed with a different key.

> [!NOTE]
> **YouTube Music** signs in to Google only through **GmsCore support** from Morphe Patches, which Morphe Manager ships with, and [MicroG-RE](https://github.com/MorpheApp/MicroG-RE). Turn on **Expert mode** in Morphe Manager (Settings, Patching), patch with both sources ticked, and install MicroG-RE when the app asks. Without GmsCore support, patching stops with a message saying so.
>
> **Instagram with HushGram or Piko:** both can be patched in together, but a few of their settings overlap with these patches (HushGram's Glass tab bar, for one, makes the navigation bar disappear). **Compatibility** in the patches menu lists the ones you have on, and for each one you pick whose to keep, yours or these. Turning one on in HushGram's settings shows a warning, and you can keep it or turn it straight back off. Where HushGram or Piko takes over something Look would change, like the font or the accent color, Look stands down and the page says so. While Glass tab bar hides the bar, a badge at the bottom of the screen takes you there. HushGram is tested on Instagram 457. Piko supports Instagram 456 and these patches 457, so on 457 Piko's own settings can't be added.

> [!WARNING]
> The terms of Instagram and YouTube Music don't allow modified clients. Use these patches at your own risk.

## Patches

<!-- PATCHES_START -->
**[v1.8.0](https://github.com/southstar21dev/southstar21-patches/releases/tag/v1.8.0)**, 20 patches. Click a patch for its settings and how it works.

<details open>
<summary><b>Instagram</b>&nbsp;&nbsp;11 patches, 459.0.0.47.68</summary>
<br>

| Patch | What it does | Selected |
|-------|--------------|:--------:|
| [Bypass signature check](#bypass-signature-check) | Stops Instagram rejecting apps by their signature, which a patched app no longer matches. | Yes |
| [Community](#community) | Beta. Adds Community, Liquid Glass bar themes shared by other people, and Bug reports, to report a bug from the app without a GitHub account. It talks to the southstar21 Patches server, but only after you open one of them and agree. Your Instagram account is never used. It needs the Liquid Glass navigation bar patch and brings it in. Privacy policy: github.com/southstar21dev/southstar21-patches-community/blob/main/PRIVACY.md | Yes |
| [Conscious gate](#conscious-gate) | Gives the home feed, Reels, Explore, stories and post feeds a daily time budget. In the last 15 seconds they frost over and can only be scrolled, then a gate closes them until the next day. Messages, searching for people and profiles keep working. Off until you switch it on in the settings. | Yes |
| [Disable Reels](#disable-reels) | Removes reels from the home feed and Explore, stops scrolling from one reel to the next, and can keep reels from opening at all. Each part is off until you switch it on in the settings. | Yes |
| [Hide ads](#hide-ads) | Removes sponsored posts, stories and reels, and ad units in the home feed. Each part can be switched off in the settings. It can also hide the share sheet's group chat button. | Yes |
| [Hide navigation buttons](#hide-navigation-buttons) | Adds settings to hide Search, Reels, Create, Messages and other tabs from the bottom bar. Every tab stays until you hide it in the settings. | Yes |
| [Liquid Glass navigation bar](#liquid-glass-navigation-bar-instagram) | Turns the bottom tab bar into a floating bar: a plain Solid pill, the default on a fresh install, or an iOS 26 style Liquid Glass pill with live background blur and edge refraction, picked in the settings. Refraction needs Android 13+, blur needs Android 12+, older versions get a tinted pill. | Yes |
| [Look](#look) | Gives Instagram one accent color of your choice across its buttons, links and Compose screens, and your chat bubbles if you like. Pick a whole look in one tap, or set the font, button and picture shapes, spacing, Home header and a glow behind posts yourself. Needs Android 11 or newer, and a restart to apply. Each part is applied once as a screen or post appears. Off until you pick a look in the settings. | Yes |
| [Mascot](#mascot) | Beta. Adds a little drawn friend to the tab bar. It follows your finger, naps when you stop, catches your likes and can be petted, thrown and tucked away. Off until you switch it on in the settings. | Yes |
| [Remove build expired popup](#remove-build-expired-popup) | Removes the popup Instagram shows once the installed version has aged, asking you to update. | Yes |
| [View profile picture](#view-profile-picture) | Adds a button on the profile picture of profile pages that shows the profile picture in full resolution and saves it to the gallery. | Yes |

</details>

<details>
<summary><b>YouTube Music</b>&nbsp;&nbsp;9 patches, 9.46.51</summary>
<br>

| Patch | What it does | Selected |
|-------|--------------|:--------:|
| [Disable dynamic player color](#disable-dynamic-player-color) | Keeps the full player's background one neutral color instead of changing with each song's album art, and the Up next sheet and the lyrics too if you like. Switch it on and pick the color (YouTube Music's default, black, dark grey or your own) in the southstar21 Patches menu in the top bar. Requires Morphe Patches with GmsCore support, applied together in Expert mode. | No |
| [Hide Ask Music button](#hide-ask-music-button) | Removes the Ask Music AI assistant button (the sparkle) from the top bar, the full player, the mini player, the video's fullscreen controls and the search bar, with its banner. It can be switched off again in the southstar21 Patches menu in the top bar. Requires Morphe Patches with GmsCore support, applied together in Expert mode. | No |
| [Hide Home background](#hide-home-background) | Removes the colored picture behind the top of Home, so it's plain black like the rest of the app. It can be switched off again in the southstar21 Patches menu in the top bar. Requires Morphe Patches with GmsCore support, applied together in Expert mode. | No |
| [Hide Home shelves](#hide-home-shelves) | Hides the Home shelves you pick by their title, like Forgotten favorites or Music videos for you, the speed dial if you like, and Premium's smart downloads prompts. Only Home is touched, and the titles are in the app's language, so changing the language lists them again. Pick them in the southstar21 Patches menu in the top bar. Requires Morphe Patches with GmsCore support, applied together in Expert mode. | No |
| [Library tweaks](#library-tweaks) | Adds a Downloads tab to search, to find songs, albums and playlists among your downloads, offline too, and makes the Library open with the filter you last picked. Both can be switched off in the southstar21 Patches menu in the top bar. Requires Morphe Patches with GmsCore support, applied together in Expert mode. | No |
| [Liquid Glass navigation bar](#liquid-glass-navigation-bar-youtube-music) | Turns the bottom tab bar into floating iOS 26 style Liquid Glass with live background blur and edge refraction, with the mini player docked beside it as round album art with a progress ring, a glass playback bar above, and the content scrolling on behind them. Lightweight glass (the default, switchable to the full effect in the southstar21 Patches menu in the top bar) blurs on Android 14+ and gets a solid pill before that; the full effect adds refraction on Android 13+ and blur on Android 12+. Requires Morphe Patches with GmsCore support, applied together in Expert mode. | Yes |
| [List cover size](#list-cover-size) | Makes the covers on the left of songs in playlists bigger, and in the other lists built the same way, like the library's. Pick the size in the southstar21 Patches menu in the top bar. Requires Morphe Patches with GmsCore support, applied together in Expert mode. | No |
| [Notification tweaks](#notification-tweaks) | Puts the repeat button in the playback notification where the like button was (Android 13 and up), can leave the album art out of the notification and the lock screen, with a plain color in its place, and adds a live wallpaper that shows the album art on the lock screen. Pick them in the southstar21 Patches menu in the top bar. Requires Morphe Patches with GmsCore support, applied together in Expert mode. | No |
| [Player tweaks](#player-tweaks) | Adds player options to the southstar21 Patches menu in the top bar: the buttons under the song with only their icons, without dislike or in your own order, hiding or resizing the album art in the player and the mini player, a thicker seek bar with bigger or bold times under it, fading songs in and out, the player staying open when you start a mix from it, and seeking from the mini player. Requires Morphe Patches with GmsCore support, applied together in Expert mode. | No |

</details>

<!-- PATCHES_END -->

### Liquid Glass navigation bar (Instagram)

Instagram's iOS 26 Liquid Glass design on Android, matched against screen recordings of the iOS app.

- **Two styles.** The *Navigation bar* entry in the settings menu opens with two cards: *Solid*, a plain pill floating over the page and the lightest on the phone (nothing behind it is recorded, blurred or bent), and *Liquid Glass*. Solid is the default on a fresh install; a phone that already had the glass keeps it. Each style has its own customize page, the *Glass garage* for the glass, but they share the tint, rim, shadow, shape and selection settings: changing the height for one changes it for the other.
- **Floating glass tab bar.** A frosted pill with live background blur, a subtle refracting rim and a grey capsule behind the selected tab.
- **Shrinks or hides while scrolling.** Scrolling down scales the whole bar down (every tab stays visible and tappable), or, with *When scrolling* set to *Hide*, slides it off the screen (and, if you like, the status bar with it). Scrolling up or switching tab brings it back. Only a real scroll counts, not a drag on a page that doesn't move.
- **Gliding selection.** Drag along the bar to slide the grey selection capsule between tabs, as on iOS, with a haptic tick per tab; let go to open the tab underneath. Switch on *Glass while dragging* to turn the capsule into clear glass while it moves.
- **Switch after the glide.** A tapped tab opens once the selection has glided to it, so the moment Instagram spends building the page doesn't stutter the glide (on by default). Instagram then gets the tap just after the glide.
- **Adaptive tint.** The glass frosts more when what's behind it would make the icons hard to read, and turns dark on Reels and in dark mode.
- **Frosted header.** On Home and Explore the feed runs up under the header and the status bar, blurred and faded towards the top edge of the screen, like the blur behind the bar at the bottom. When the header slides away the status bar stays frosted. As on iOS, the header's buttons (new post, notifications, saved, more) blend into it at rest and get glass circles while the feed scrolls fast. These and the glass sheets live in their own *Liquid Glass* entry of the settings menu. *Header glass*, *Glass buttons* and *White title* (the Home title turns white once posts scroll under it) are on by default, and so are *Reels glass* and *Glass share menu*. *Glass comments*, which turns the comments on Reels and posts into the same frosted glass sheet as the share menu, with a glass field to type in, is off until you switch it on.
- **Reels.** With *Reels glass* each reel runs on behind the bar, and the strip under its caption is a frosted copy of the video that scrolls with it. *Full screen* zooms each reel to fill the screen, up behind the status bar like on iOS 26, *Clear glass* makes the bar clearer glass over Reels so the video shows through, and *Glass seek bar* turns the seek bar into a strip of glass whose thumb becomes a magnifying lens while you drag it. All four are on by default and need the Liquid Glass bar, *Blur videos behind the bar* and Android 12 or newer. With the Solid bar, *Reels behind solid bar* does the same plainly. *Seek bar on every reel* (on by default) gives short reels a seek bar too, where Instagram shows none or only while you hold the reel.
- **Chats and screen edges.** *Glass chats* (off by default) makes a chat's top bar and message bar glass, with the messages scrolling on under them. On Instagram's newer chat screen the header and the message field float as pills of the navigation bar's glass over a soft blur at the top and bottom edges; *Blur messages* (on once Glass chats is) frosts those messages, and off it the bars are lighter, nearly solid glass. *Frosted screen edges* (off by default) blurs and fades Home and Explore as they scroll under the top of the screen and the bar, like iOS 26's scroll edge effect.
- **Liquid Glass page.** It lists every place the glass can be, each with its switch: the tab bar (which opens the Glass garage), the header, Reels, the share menu, comments, chats and the screen edges. *Frost*, *Milk* and *Rim light* set how every place looks, and a place can have its own with *Own feel* on its page. The header has its *Reach* and *Edge only*, Reels its *Strip height*, the share menu and comments their *Roundness*, and the share menu's *Glass buttons* and the comments' *Glass text field* can be switched off. Reset to defaults asks first.
- **Videos blur too.** Instagram normally plays videos in a separate layer apps can't see, which would leave the glass solid over them. *Blur videos behind the bar* (on by default) switches the player to Instagram's other way of drawing video, so the glass and the blur at the bottom of the screen blur videos like the rest of the feed.
- **southstar21 style.** An optional switch in the settings menu (off by default) gives the bar thicker glass that bends what's behind it towards the edges. A press swells the selection into a drop of clear glass that bends what's under its rim outward, with rainbow fringes at the edge; it wobbles, stretches as you drag it and ticks over each tab. The bar shrinks back behind the drop, leans and glows under your finger.
- **Customize pages.** Each style's page has a live preview of the bar pinned at the top, drawn with the tabs your bar really has: tap and drag along it, scroll the sample feed under it, and it changes as you move each slider.
  - **Under the preview:** light or dark, three backdrops (photos, text, colors), pause, hold to compare with the default look, and on the glass page one-tap presets (iOS, Clear, Frosted, Bold, Minimal, Neon).
  - **A "?" on every setting** opens a short demo of what it changes: the bar sweeping that setting while it acts out a drag, taps or scrolling, or a small mock screen for the header blur, header buttons, share menu, comments and videos. The demos are drawn live, so they add no files.
  - **Solid:** color, rim, shadow, shape and selection.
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

<details>
<summary>How it works</summary>

Instagram parses every home feed item, and every Explore section, through one method each; the patch returns nothing for reels there, which Instagram already skips. The Reels player's pager is found by its view id (`clips_viewer_view_pager`), and the player itself is closed from `ClipsViewerFragment.onViewCreated` when blocked.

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

### Community

Beta. Adds **Community**, a gallery of Liquid Glass bar themes that other people made in the glass garage, and **Report a bug**, both on the settings menu's Home. It's included by default, and needs the Liquid Glass navigation bar patch, which it brings in. Nothing is sent anywhere until you open one of them and agree to the [privacy policy](https://github.com/southstar21dev/southstar21-patches-community/blob/main/PRIVACY.md). Your Instagram account is never used.

- **Browse.** Theme of the month, Trending this week, Most added and Just shared, a search, and leaderboards of themes and creators, this month or all time.
- **Try on my bar.** A theme's page draws its bar live; *Try on my bar* opens it in the glass garage, where you can keep it or go back.
- **Share and rate.** Share your own build from the garage's share sheet with *Share to Community*. New themes are checked before they show in the gallery, and your Profile shows each one as *In review*, *Live* or *Not accepted*. Sharing and rating need an account (Google or GitHub); browsing and trying don't.
- **Profile.** Your handle, your avatar from a built-in set, your themes, and a *Danger zone* that deletes your account with everything you shared, your ratings and your bug reports. *Stop using Community* is there too, and in *Report a bug*: it takes your agreement back and nothing more is sent.

#### Report a bug

Report a bug from the app, without a GitHub account. The *Report a bug* row is on the menu's Home, and every patch page ends with *Report a bug with* that patch and its known issues.

- **The form** asks which patch it's about (or that you can't tell), what happened and the steps. Switches add the phone and app details, the patch's settings (choices and switches only, never typed text) and the list of your other southstar21 patches that are on, and you can add up to 4 screenshots. Whether Piko or HushGram is installed always goes with it, so the issue says so, and their settings go only if you say yes. Before sending, it shows the issue as it will read on GitHub.
- **Checked first.** Reports wait on the server until they are approved, then become issues on this repo, posted by the project's bot account. Signed in with GitHub, *Mention me* adds your GitHub name so you're notified.
- **Your reports** shows each one's state (being checked, open, fixed, closed) and the replies on GitHub, and *Open issues* lists the bugs already reported, so you can look there first. Deleting a report removes it from the server and replaces its issue's text on GitHub; screenshots already there may stay at their links.

<details>
<summary>How it works</summary>

Community talks to the southstar21 Patches server ([southstar21-patches-community](https://github.com/southstar21dev/southstar21-patches-community), PocketBase), never to Instagram. Themes are glass bar build codes, so no pictures are stored: every preview is drawn from the code. Bug reports wait on the server until they're approved, then become GitHub issues, and GitHub's webhook brings replies and closes back to them.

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
- **Full Liquid Glass**: refraction on the bar, the selection drop and the player's liquid buttons, plus the blurred band along the bottom. Android 13+ gets the full effect, Android 12 gets blur without refraction, and older versions get a translucent tinted pill.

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
- **Album art size.** The player's art at *90%*, *80%* or *70%*, songs only, and the mini player's art *Small*, *Default* or *Large* (without Liquid Glass).
- **Long press to seek** (10 s by default). Long-pressing the mini player's previous or next button skips back or ahead 5, 10 or 15 seconds instead of changing the song. It works on the previous and next buttons of Morphe Patches' *Miniplayer previous and next buttons* and on the Liquid Glass playback bar.
- **Drag to seek** (on by default, without Liquid Glass). Dragging sideways along the mini player's progress line at its bottom edge seeks through the song, with the time shown while you drag.
- **Seek bar and times.** The seek bar in its default thickness, *Thick* or *Thicker* (it still grows a little while you drag it, and the round handle keeps its size), and the elapsed and total time under it in their default size, *Large* or *Extra large*, and in *Bold* like the song's title.
- **Fade.** The volume rises over the first seconds of each song (*Fade in*: 1, 2, 3 or 5 s) and falls over its last ones (*Fade out*: 2, 3, 5 or 8 s), each set on its own. *Intensity* is how low they go: *Light* to half the volume, *Medium* to a quarter, *Full* (the default) to silence.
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
- **Effect**: *Rain*, *Snow* or *Fireflies* over the album art (never over your picture), moving only while it's in sight.

The page opens with a live preview of your lock screen. Your own wallpaper is never changed, so to stop, set another one in your phone's settings. While it's your wallpaper, YouTube Music keeps running in the background to draw it.

<details>
<summary>How it works</summary>

The art comes from the metadata YouTube Music gives its media session, read before *Hide album art* swaps it, and the session's controller tells when the music plays, pauses or stops. The wallpaper is a `WallpaperService` the patch adds to YouTube Music's manifest, with a small activity for the photo picker. Each picture is drawn once for the screen's size on a background thread and kept on the GPU; on screen the wallpaper only crossfades between pictures and greys the art, and draws the effect at up to 30 frames a second while it's visible. Set on both screens, it tells the lock screen apart by whether the phone is locked (screen off, screen on and unlock broadcasts). When YouTube Music is closed, the system starts it again to draw the wallpaper, which then draws your picture before its first frame. Changing the wallpaper and putting it back instead doesn't work on every phone: on Samsung's, clearing a lock screen wallpaper leaves it black.

</details>

### Hide Home background

YouTube Music puts a colored picture, picked from your recommendations, behind the top bar and the chips on Home. This patch hides it, so Home is plain black like the rest of the app. It's off by default in Morphe Manager; once included, it's on, and the southstar21 Patches menu (*Hide Home background*) can switch it off again.

<details>
<summary>How it works</summary>

No hooks in YouTube Music's code: the picture is one view, `background_image_container`, which YouTube Music shows on Home only. The extension makes it invisible before each frame that follows a layout pass, as YouTube Music shows it again when Home is built again.

</details>

### Hide Home shelves

Home is a stack of shelves YouTube Music picks for you. In the southstar21 Patches menu (*Hide Home shelves*) every shelf Home has shown is listed by its title, like *Forgotten favorites*, *Podcasts for you*, *Music videos for you* or *Your downloads*: switch one on and it's hidden on Home. Other pages, like Search, keep their shelves. Titles are in your app's language, so this works in any language, but changing the app's language lists them again and the ones you hid have to be picked again. *Hide speed dial* hides the grid of tiles at the top of Home; YouTube Music lays it out as a fixed grid, so it goes as a whole. Home keeps the shelves it has built, so these changes apply after YouTube Music restarts (the menu offers to restart it) or the next time Home loads (pull it down to refresh). *Hide smart downloads prompts* (on by default) hides Premium's prompts to turn on smart downloads: the banner in the *Your downloads* shelf on Home (when that's all the shelf has, it goes too) and the card in your downloads. Smart downloads can still be turned on in YouTube Music's settings.

<details>
<summary>How it works</summary>

Home is built from Litho components, each from YouTube Music's server data. The patch hooks the converter that builds a component from its element (the method that throws "Element missing type"), right before it returns. The extension sees the component's path from the conversion context and, only when it may need it, the element's data (its protobuf, encoded by the native code). A shelf is a top component, with an empty path: when its data has a hidden title as a whole protobuf string near its start or its end (where its header sits, before or after its items), the component returned is swapped for Litho's empty one. The titles listed come from the shelves' headers (`music_shelf_header.eml`), whose data has the title right after their name. YouTube Music's own code still runs in full, and the method keeps its one return, which is where Morphe Patches' Litho filter hooks it too. The speed dial (`music_speed_dial_shelf.eml`) keeps its shelf, so its spacing stays, and only its content (its parts, the grid and its controls) goes: an empty first item left the next shelf right under the chips, and as the list then guesses it's scrolled, Home showed the line under the top bar. *Your downloads* (`music_downloads_shelf.eml`) is built by YouTube Music itself and has its header and its smart downloads banner (`music_compact_banner.eml` with `smart_downloads_promo`) one level deeper; the banner goes like a shelf. The card in your downloads is a view of its own (`music_auto_offline_education_shelf`), not Litho, which YouTube Music puts in the page's list: before each frame that follows a layout pass, the extension collapses it in the list (gone, with no height or margins).

</details>

### Library tweaks

Two Library options in the southstar21 Patches menu (*Library tweaks*), both on by default:

- **Search in downloads.** YouTube Music can search your downloads itself, from a list of them it keeps on the phone, but its servers leave that off for most accounts. With this on, search gets a **Downloads** tab with the downloaded songs, albums and playlists that match. Offline, search opens on it. Online, the tab shows when YouTube Music's servers send it. It applies the next time YouTube Music starts.
- **Remember the filter.** The Library opens with the filter you last picked at its top (Playlists, Songs, Albums...), also after YouTube Music restarts. Clearing the filter opens it on everything again, and so does resetting Library tweaks or all settings.

<details>
<summary>How it works</summary>

LocalSearchUtils (found by its name, which R8 keeps as a string) asks a getter of the server's client settings whether to search downloads. The patch passes that getter's answer through the extension, which turns it on. YouTube Music checks the same getter to keep its AppSearch index of the downloads, so the index and the tab come on together.

The Library's chips are Litho views in a horizontal strip under the page's header. Each chip's accessibility delegate is wrapped, as a click always reports to it, so the extension notes the chip tapped by its label and where along the strip it sits (or that the filter was cleared, also on the downloads page YouTube Music opens the Library on while it thinks it's offline). Each page is a fragment tagged with its browse id, and androidx notes the fragment on its view, so a tap only counts on the Library's own page, however it came back (its tab, or Back from a playlist), and never on Home's or another page's chips. The patch hooks the navigation the bottom bar's tabs go through, and once the Library opened from its tab has its chips, the extension taps the chip with that label (scrolling along to find it). Without that chip it waits: after a restart the Library may first show a short strip of its own (downloads and device files) before its real chips come. Only a pick noted without a label goes by its spot. The first chips a page shows may not take a tap yet, so it taps again if the filter doesn't show. YouTube Music keeps the Library's page while it runs, so this matters after a restart.

</details>

### List cover size

Songs in a playlist have a small cover on their left. This patch makes it bigger: pick *Default*, *Large*, *Larger* or *Largest* in the southstar21 Patches menu (*List cover size*), a sixth, a third or half again YouTube Music's own size. Each row grows to fit, and the play button and the playing bars follow the cover. Other lists built from the same rows, like the library's, get the same size; rows in carousels and anywhere in search (its suggestions, its results and their Downloads tab) keep theirs. It's off by default in Morphe Manager; once included, the covers are *Large*. A new size shows as the rows are filled in again (scroll, or open the list again).

<details>
<summary>How it works</summary>

The rows are YouTube Music's own views (`music_two_column_item`), not Litho. Rows in a list keep their layout's cover size (`two_column_item_image_size`, 48 dp), so the patch hooks the binders that fill the rows in, found by the method they use to size covers in carousels: once a row is filled in, the extension gives its cover frame (`thumbnail_parent`) and its overlay (`thumbnail_overlay_parent` and the play button in it) the chosen size. It only changes views that have one of the sizes it hands out, and leaves rows with a fixed width (carousels) alone. Search's lists fill in the same rows: those keep the default size, told apart by whether search is on screen (its `suggestions_container`, or its results page's `search_result_toolbar`), as a row is filled in before it's added to its list.

</details>


## Settings menu

Every patched Instagram gets a **southstar21 Patches** button in the top bar of your own profile, next to Threads and ☰, and a row of the same name in Instagram's own *Settings and activity* (under HushGram's, if you have it). It opens a menu listing every patch you included, each with its own page where it can be switched on and off and configured. A search at the top finds a setting by name or by what it does.

Patches you didn't select in Morphe Manager aren't listed. **Community** and **Report a bug** are always on Home; without the Community patch their rows say so. **Compatibility** has a page each for HushGram and Piko, listing the settings of theirs that overlap with these patches and letting you pick whose to keep. **Changelog** shows what's new in each release, **Restart Instagram** applies settings that only take effect at launch, and **Reset all settings** puts everything back to its defaults.

YouTube Music gets the same menu, in its dark colors, behind a sliders button next to the notifications bell in Home's top bar. It lists the included patches with settings (Liquid Glass's lightweight or full glass, Hide Ask Music, Neutral player color, Player tweaks, Notification tweaks, Lock screen art, Hide Home background, Hide Home shelves, Library tweaks and List cover size), a **Compatibility** page for the settings of Morphe Patches' own YouTube Music patches that break these ones (it turns them off for you), and **Restart YouTube Music** and **Reset all settings**. Most changes show right away or on the next song. Those that only show once YouTube Music starts again (Home's shelves and speed dial, searching your downloads) are collected in a bar at the bottom of the menu, whose **Restart** button shows a short southstar21.dev screen, opens YouTube Music again and confirms the changes are applied. A long press on the YouTube Music logo in the top left opens the menu too, so the sliders button can be switched off (*Button in the top bar*) to save room. The first time YouTube Music opens with the patches, a welcome card points at that button, thanks you for installing, and explains how to switch to the full Liquid Glass.

## Contributing

Bug reports, ideas and code are welcome. On Instagram, the quickest way to report a bug is **Report a bug** in the settings menu. See [CONTRIBUTING.md](CONTRIBUTING.md) for the other ways to report a bug, request a feature, build the patches and add your own.

## Star history

<p align="center">
  <a href="https://star-history.com/#southstar21dev/southstar21-patches&Date"><picture><source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=southstar21dev/southstar21-patches&type=Date&theme=dark"><img alt="Star history" src="https://api.star-history.com/svg?repos=southstar21dev/southstar21-patches&type=Date" width="600"></picture></a>
</p>

## Support

The patches are free. If they make your apps nicer to use and you'd like to say thanks, you can [buy me a coffee on Ko-fi](https://ko-fi.com/southstar21dev).

## Credits

The southstar21 style glass drop is adapted from [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) by Kyant, under the Apache License 2.0: its lens shader, the drop's movement and the pressed highlight. See [NOTICE](NOTICE).

## License

Free software under the [GNU General Public License v3.0](LICENSE), based on the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template). See [NOTICE](NOTICE) for the Morphe name restriction.
