# 🔭 bin0culars patches

Patches for apps patched with [Morphe](https://morphe.software), made by bin0culars.

## ❓ About

bin0culars patches adds quality-of-life and layout changes to Android apps. It currently targets Reddit: tablet layouts, a customizable glass navigation bar, Material You wallpaper colors, feed and comment tweaks, media and sharing improvements, and tracker removal. Everything is built to work alongside Morphe's own Reddit patches.

### How to use these patches

In Morphe Manager, add this repository as a patch source: https://github.com/bin0culars/bin0culars-patches

<a href="https://morphe.software/add-source?github=bin0culars/bin0culars-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.21.0](https://github.com/bin0culars/bin0culars-patches/releases/tag/v1.21.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;36 patches total
<details open>
<summary>📦 Reddit&nbsp;&nbsp;•&nbsp;&nbsp;36 patches</summary>
<br>

**Package name:** `com.reddit.frontpage`

**🎯 Supported versions:**

| 2026.48.0 | 2026.47.0 | 2026.46.0 | 2026.45.0 |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Account switcher private mode](#account-switcher-private-mode) | Lets you choose whether the account switcher offers Anonymous Browsing or Incognito, even with one account. Choose in Settings → bin0culars mods. |  |
| [Always show Hide](#always-show-hide) | Keeps the Hide option in the post menu on Home, even when Reddit swaps it for recommendation options. Turn it on in Settings → bin0culars mods. |  |
| [AutoModerator comments](#automoderator-comments) | Collapses or hides comments from u/AutoModerator, other bot accounts and comments moderators pin at the top. Choose in Settings → bin0culars mods. |  |
| [Change share domain](#change-share-domain) | Replaces reddit.com in shared links with vxreddit.com, redditez.com or a custom domain. Configure in Settings → bin0culars mods. |  |
| [Collapse all comments](#collapse-all-comments) | Adds a button next to the comment count on a post that collapses or expands all comments. Choose what it collapses in Settings → bin0culars mods. |  |
| [Colorize comment indent lines](#colorize-comment-indent-lines) | Gives each reply level in a comment thread its own line colour. Turn it on in Settings → bin0culars mods. |  |
| [Comment emoji reply](#comment-emoji-reply) | Press and hold a comment to reply with an emoji. Turn it on or off in Settings → bin0culars mods. |  |
| [Content-type filter](#content-type-filter) | Show only videos, images, text or link posts on Home and Popular. |  |
| [Create button in communities](#create-button-in-communities) | Adds a Create post button to the top bar of each community. Turn it on in Settings → bin0culars mods. |  |
| [Custom Feeds sidebar row](#custom-feeds-sidebar-row) | Adds an option to show Custom Feeds as its own row above Favorites in the sidebar instead of at the end of Communities. Turn it on in Settings → bin0culars mods. |  |
| [Customize navigation bar](#customize-navigation-bar) | Restyles the bottom navigation bar (the side rail on tablets): floating glass, solid or ready-made templates, plus a search button and Home tabs in the top bar. Turn it on in Settings → bin0culars mods → Navigation bar. |  |
| [Disable bottom bar auto-hide](#disable-bottom-bar-auto-hide) | Keeps the bottom navigation bar visible while scrolling. Turn it on in Settings → bin0culars mods. |  |
| [Disable home feed auto-refresh](#disable-home-feed-auto-refresh) | Stops the home feed from reloading and jumping to the top when you come back to the app. Turn it on in Settings → bin0culars mods. |  |
| [Disable refresh on back to exit](#disable-refresh-on-back-to-exit) | Pressing back on the home feed exits without scrolling to the top and reloading. Turn it on in Settings → bin0culars mods. |  |
| [Disable trackers](#disable-trackers) | Stops the AppsFlyer attribution SDK and turns off Firebase Crashlytics, Analytics and Sessions data collection. |  |
| [Double-tap to upvote](#double-tap-to-upvote) | Double-tap a post in the feed to upvote it and show an upvote animation. |  |
| [Download all from gallery](#download-all-from-gallery) | Tapping Download on a gallery post asks whether to save just the current item or every item in the gallery. |  |
| [Feed auto-scroll](#feed-auto-scroll) | Adds a play button to the navigation bar that slowly scrolls the feed on screen. Speed is set in bin0culars mods. |  |
| [Finer text size](#finer-text-size) | Gives Reddit's Increase text size slider finer steps: 85% to 150% in 5% steps, then 180% and 200%. Adds a Text size row to Settings → bin0culars mods → Appearance. |  |
| [Full-screen reply](#full-screen-reply) | Opens replies in the older full-screen editor that shows the comment you're replying to, with a button to quote it. Turn it on in Settings → bin0culars mods. |  |
| [Hide suspension banner](#hide-suspension-banner) | Adds an option to hide the banner Reddit shows while your account is suspended or permanently banned. Turn it on in Settings → bin0culars mods. |  |
| [High-contrast navigation buttons](#high-contrast-navigation-buttons) | Shows the unselected buttons of the navigation bar and the top tabs in black or white instead of grey. Turn it on in Settings → bin0culars mods. |  |
| [Home feed tabs](#home-feed-tabs) | Adds swipeable For You, Following and Popular tabs to the home feed. Turn it on in Settings → bin0culars mods. |  |
| [Navigation bar editor](#navigation-bar-editor) | Adds an editor to reorder, remove and add back navigation bar buttons or add shortcuts, and an option to move You to the Home top bar. Turn it on in Settings → bin0culars mods. |  |
| [Post quick buttons](#post-quick-buttons) | Adds options to choose the two buttons on the right of the bar under posts (Repost, Share, Download, Copy link, Copy text, Award, Save, Follow post, Hide) or hide them. Set them in Settings → bin0culars mods. |  |
| [Post side panel](#post-side-panel) | On tablets in landscape, opens posts in a panel on the right while the feed stays visible. Can be turned off in Settings → bin0culars mods. |  |
| [Same-subreddit full-screen media](#same-subreddit-full-screen-media) | Lets full-screen videos and images show only posts from the subreddit you opened. Turn it on in Settings → bin0culars mods. |  |
| [See-through status bar](#see-through-status-bar) | Lets the home feed scroll up under the status bar, fading into it. Turn it on in Settings → bin0culars mods. |  |
| [Share post content](#share-post-content) | App shortcuts and "Share via…" in the share sheet send the post's image, video or text instead of its link. |  |
| [Skip mature post dialog](#skip-mature-post-dialog) | Adds an option to open 18+ posts without the "Mature post" confirmation when Mature content is on in your Reddit settings. Turn it on in Settings → bin0culars mods. |  |
| [Swipe on bottom bar to hide or pin](#swipe-on-bottom-bar-to-hide-or-pin) | Swipe down on the bottom bar to hide it, swipe up to keep it visible. Turn it on in Settings → bin0culars mods. |  |
| [Swipe up for comments](#swipe-up-for-comments) | In the full-screen video player, swiping up opens the comments and the next video is a sideways swipe away. Turn it on in Settings → bin0culars mods. |  |
| [Tablet grid feed](#tablet-grid-feed) | Shows the feed as a grid with 2 or 3 columns on tablets and other wide screens. Phones are unchanged. |  |
| [Video picture-in-picture](#video-picture-in-picture) | Lets a playing full-screen video continue in a small window or in the background when you leave the app. Settings → bin0culars mods. |  |
| [Video playback speed](#video-playback-speed) | Adds Reddit's playback speed controls to the full-screen video player. Turn it on in Settings → bin0culars mods. |  |
| [Wallpaper colors](#wallpaper-colors) | Recolors Reddit's blue accents and grey surfaces to match your wallpaper (Android 12+). Turn it on in Settings → bin0culars mods. |  |

</details>

<!-- PATCHES_END -->

## 📱 Reddit

### Highlights

- **Tablets**
  - A 2–3 column grid feed on wide screens.
  - In landscape, posts open in a side panel while the feed stays visible.
- **Feed**
  - Swipeable For You / Following / Popular tabs and a content-type filter.
  - Hands-free auto-scroll.
  - Double-tap a post (title, text, image, gallery or video) to upvote it with a small arrow animation. A single tap opens the post a moment later; not on the post page yet.
  - Hide always available in the post menu.
  - Hide the banner Reddit shows while your account is suspended or permanently banned (cosmetic only: the suspension still applies).
  - No surprise reloads: Home keeps its place when you come back to the app or press back to exit.
- **Navigation bar** (Customize navigation bar)
  - **Templates:** iOS Liquid Glass, Material 3, One UI, ColorOS or Reddit default set a ready-made look in one tap, then switch to Custom as you fine-tune.
  - **Custom style:** the bottom bar (side rail on tablets) floats over the feed, which scrolls underneath.
  - **Look:** Colour (Auto, Light or Dark), Effect (Tinted, or Frosted: a real blur with a light edge on Android 14 and newer), Blur, Contrast (Clear, Balanced or Solid), Opacity, Round ends, Labels (Always, Selected only, "Selected, beside icon", which widens the open tab into a pill with its name next to the icon, or Never).
  - **Size and position:** Height, Width, Distance from bottom (the bar keeps the same height on every screen, including Inbox and profiles).
  - **Search and tabs:** search moves into a round button next to the bar (under the side rail on tablets), the menu and avatar float as small circles over the feed, and the For You / Following / Popular tabs move up into a capsule in the same row (Tabs height and Tabs width sliders). To put search inside the bar instead of the round button, add **Search** in Edit navigation bar and drag it where you want it. Both open search even when Reddit starts from a link. On tablets the tabs capsule is centred over the feed and at most 420dp wide. Turning off **Glass tabs** shows the Home tabs in the top bar as plain tabs with an underline instead of a glass capsule. The selected tab and bar item get a soft pill highlight, on the tablet side rail too. On phones the top bar is white or black at the top of Home and see-through once you scroll, with a soft fade that keeps posts clear of the clock.
  - **Buttons:** high-contrast icons, labels and top tabs (black or white instead of grey), and a + button in each community's top bar to start a post there.
  - **Behaviour:** keep the bar visible while scrolling. Swipe down on the bar to hide it and let it auto-hide again (handy when it covers a sheet such as the text size slider), or swipe up on it to keep it visible. On by default (Navigation bar → Behaviour → Swipe on bar to hide or pin it).
- **Navigation bar editor**
  - Drag the bar's buttons into any order, remove them, add them back, or reset to Reddit's order. The tablet side rail follows the same order. Home can't be removed.
  - Tabs Reddit has but hides (Answers, Communities, Games: it normally shows only one) are listed under "Removed", so you can add them side by side.
  - **Shortcuts:** add buttons that open a screen the bar doesn't have: a favourite subreddit (you type its name when you add it; the button is labelled with that name, and removing the button forgets it), Chat, Reddit settings, bin0culars mods, r/popular, Drafts, Mod queue, Explore, or one of your custom feeds (pick it from a list of the feeds Reddit has shown you, or paste a feed link; the list fills in after you open Custom Feeds from Reddit's side menu once, and the button is labelled with the feed's name). They use Reddit's own icons. The favourite subreddit and custom feed buttons are highlighted while their page is open (tap them again and nothing reopens); the others keep the current tab selected.
  - The bar holds up to 6 buttons, or 5 while Search is the round button beside the glass bar.
  - **Profile button in top bar:** moves You out of the bar into a round button with your avatar in the Home top bar. Removing You in the editor turns it on, and the other way round.
  - Works on its own or with Customize navigation bar; changes apply after a restart.
- **Custom Feeds sidebar row:** shows Custom Feeds as its own row above Favorites in the side menu instead of at the end of your communities, so you don't scroll past hundreds of subs to reach it. Off by default; turn it on in bin0culars mods → Navigation bar.
- **Posts and comments**
  - Quick buttons: pick the two buttons on the right of the bar under posts (Repost, Share, Download, Copy link, Copy text, Award, Save, Follow post or Hide), or set one to None to hide it. Save and Follow post toggle on a second tap. Defaults are Repost and Share.
  - A collapse/expand-all button next to the comment count: fold all comments, only replies, or only deep replies.
  - The full-screen reply editor with the parent comment visible and a Quote button (quote the whole comment, or select part of it).
  - Emoji replies: press and hold a comment for an emoji bar with your six most-used emojis (+ opens more); the one you pick is posted right away as a reply.
  - AutoModerator, other bot (App) and pinned moderator comments shown, collapsed or hidden.
  - Coloured comment lines, one colour per reply level (Rainbow, Pastel or Muted).
  - Skip the "Mature post" dialog when opening 18+ posts. Only works when Mature content is on in Reddit's own settings; age verification still applies.
- **Media**
  - Playback speed for videos: 0.5× to 2× from the player's ⋮ menu, plus hold to speed up.
  - Swipe up for comments in the video player.
  - Picture-in-picture: leave the app while a full-screen video is playing and it keeps playing in a small window. On by default (bin0culars mods → Media viewer).
  - Background playback: when no small window opens, a playing full-screen video keeps its sound going after you leave the app, with a notification to pause it. Off by default. "Skip NSFW videos" turns off both the small window and background playback for NSFW videos.
  - Full-screen media that stays in the subreddit you opened. The list ends when the subreddit runs out of media; videos hosted elsewhere, such as RedGIFs, aren't included.
- **Sharing**
  - Share the post's image, video or text instead of its link.
  - Download every item of a gallery at once.
  - Share links on vxreddit.com, redditez.com or your own domain so they show a preview in Discord and other chat apps (Links and sharing → Share link domain). While a domain is on, Reddit's short /s/ links are replaced by the full link; no restart needed.
- **Look**
  - Material You wallpaper colors (Android 12 and newer): backgrounds, greys, blue accents, notification badges, the navigation bar and the Reddit logo (can be turned off separately) follow your wallpaper in light and dark mode. On Android 14 and newer, so do older screens such as Reddit's own Settings and community sidebars.
  - Choose Subtle (Android's neutral tones) or Vivid (stronger tinted backgrounds behind lighter cards, plus accent-colored buttons such as Join). Upvote and downvote colors stay. Restart Reddit after changing your wallpaper.
  - A see-through status bar lets the home feed scroll up under the clock and fade into it (phone layout).
  - Finer text sizes: Reddit's Increase text size slider (Settings → Accessibility) goes from 85% to 150% in 5% steps, then 180% and 200%, instead of only 130–200%. Appearance → Text size shows the current size and opens that screen.
- **Privacy**
  - Choose whether the account switcher offers Anonymous Browsing or Incognito (Reddit 2026.47.0 and older; 2026.48.0 removed Anonymous Browsing, so it always uses Incognito).
  - Tracker removal: AppsFlyer is never started and Firebase Crashlytics, Analytics and Sessions stop collecting data. No setting: it's on whenever the Disable trackers patch is included.

### Settings

All Reddit patches are controlled from Reddit Settings → **bin0culars mods** (this row replaces the "Reddit rules" link). Settings are grouped into pages: Feed, Posts and comments, Media viewer, Navigation bar (with Look, Size and position, Search and tabs, Buttons (incl. Edit navigation bar and Profile button in top bar) and Behaviour headings), Appearance (Wallpaper colors, See-through status bar, Text size), Links and sharing, Privacy, and Other. Tap the search icon to find any setting by name and change it straight from the results; press and hold a result to jump to it on its page. Some changes need a restart; Reddit offers one when you leave the screen.

Tested on Reddit 2026.45.0, 2026.46.0, 2026.47.0 and 2026.48.0.

### Use with Morphe's Reddit patches

Morphe Manager's simple mode patches each app from one source. To combine these patches with Morphe's own Reddit patches (for example Start as guest or Hide ads), turn on **Expert mode** in Morphe Manager's settings.

1. Settings → Expert mode.
2. Tap Reddit and choose the app version.
3. On the patch selection screen, each source has its own tab: pick the patches you want in the bin0culars-patches tab and in the Morphe Patches tab (tap "source hidden" if that tab is not shown).
4. Tap Patch and confirm **Proceed anyway** on the "Multiple patch sources selected" notice.

Reddit settings then show both a **bin0culars mods** and a **Morphe** entry.

## 🐛 Issues and requests

For bug reports and feature requests, visit https://github.com/bin0culars/bin0culars-patches/issues.

## 🛠️ Building

Build the patches bundle with:

```bash
./gradlew buildAndroid
```

Building requires a GitHub personal access token with `read:packages` permissions, configured via `gpr.user`/`gpr.key` in `~/.gradle/gradle.properties` or via the `GITHUB_ACTOR`/`GITHUB_TOKEN` environment variables.

The built bundle is output to `patches/build/libs/patches-*.mpp`.

## 📜 License

bin0culars patches are licensed under the [GNU General Public License v3.0](LICENSE), with additional conditions under section 7 — see [NOTICE](NOTICE). Parts are adapted from [Morphe patches](https://github.com/MorpheApp/morphe-patches).
