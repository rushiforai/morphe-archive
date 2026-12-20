# 🔭 bin0culars patches

Patches for apps patched with [Morphe](https://morphe.software), made by bin0culars.

## ❓ About

bin0culars patches adds quality-of-life and layout changes to Android apps. It currently targets Reddit and Gboard. For Reddit: tablet layouts, a customizable glass navigation bar, a theme editor with Material You wallpaper colors, feed and comment tweaks, media and sharing improvements, and tracker removal. Everything is built to work alongside Morphe's own Reddit patches. For Gboard: Rambler (Gemini voice typing) settings and privacy tweaks.

### How to use these patches

In Morphe Manager, add this repository as a patch source: https://github.com/bin0culars/bin0culars-patches

<a href="https://morphe.software/add-source?github=bin0culars/bin0culars-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.26.0](https://github.com/bin0culars/bin0culars-patches/releases/tag/v1.26.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;79 patches total
<details open>
<summary>📦 Reddit&nbsp;&nbsp;•&nbsp;&nbsp;47 patches</summary>
<br>

**Package name:** `com.reddit.frontpage`

**🎯 Supported versions:**

| 2026.51.0 | 2026.50.0 | 2026.49.0 | 2026.48.0 | 2026.47.0 | 2026.46.0 | 2026.45.0 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Account switcher private mode](#account-switcher-private-mode) | Lets you choose whether the account switcher offers Anonymous Browsing or Incognito, even with one account. Choose in Settings → bin0culars mods. |  |
| [Always show Hide](#always-show-hide) | Keeps the Hide option in the post menu on Home, even when Reddit swaps it for recommendation options. Turn it on in Settings → bin0culars mods. |  |
| [AutoModerator comments](#automoderator-comments) | Collapses or hides comments from u/AutoModerator, other bot accounts and comments moderators pin at the top. Choose in Settings → bin0culars mods. |  |
| [Change share domain](#change-share-domain) | Replaces reddit.com in shared links with vxreddit.com, redditez.com or a custom domain. Configure in Settings → bin0culars mods. |  |
| [Chat bubbles](#chat-bubbles) | Adds Open as bubble to the long-press menu of a chat, so the chat opens in a floating window over other apps. Needs bubbles allowed for Reddit in Android settings. |  |
| [Collapse all comments](#collapse-all-comments) | Adds a button next to the comment count on a post that collapses or expands all comments. Choose what it collapses in Settings → bin0culars mods. |  |
| [Collapsed page headers](#collapsed-page-headers) | Opens communities, custom feeds and profiles with the banner header folded into the top bar. Turn it on in Settings → bin0culars mods. |  |
| [Colorize comment indent lines](#colorize-comment-indent-lines) | Gives each reply level in a comment thread its own line colour. Turn it on in Settings → bin0culars mods. |  |
| [Comment emoji reply](#comment-emoji-reply) | Press and hold a comment to reply with an emoji. Turn it on or off in Settings → bin0culars mods. |  |
| [Content-type filter](#content-type-filter) | Show only videos, images, text or link posts on Home and Popular. |  |
| [Create button in communities](#create-button-in-communities) | Adds a Create post button to the top bar of each community. Turn it on in Settings → bin0culars mods. |  |
| [Custom Feeds sidebar row](#custom-feeds-sidebar-row) | Adds an option to show Custom Feeds as its own collapsible section above Favorites in the sidebar, listing each of your custom feeds. Turn it on in Settings → bin0culars mods. |  |
| [Custom settings name](#custom-settings-name) | Adds an option to rename the bin0culars mods entry in the sidebar, Reddit Settings and its pages. Settings → bin0culars mods → Appearance. |  |
| [Customize navigation bar](#customize-navigation-bar) | Restyles the bottom navigation bar (the side rail on tablets): floating glass, solid or ready-made templates, plus a search button and Home tabs in the top bar. Turn it on in Settings → bin0culars mods → Navigation bar. |  |
| [Disable bottom bar auto-hide](#disable-bottom-bar-auto-hide) | Keeps the bottom navigation bar visible while scrolling. Turn it on in Settings → bin0culars mods. |  |
| [Disable home feed auto-refresh](#disable-home-feed-auto-refresh) | Stops the home feed from reloading and jumping to the top when you come back to the app. Turn it on in Settings → bin0culars mods. |  |
| [Disable refresh on back to exit](#disable-refresh-on-back-to-exit) | Pressing back on the home feed exits without scrolling to the top and reloading. Turn it on in Settings → bin0culars mods. |  |
| [Disable trackers](#disable-trackers) | Stops the AppsFlyer attribution SDK and turns off Firebase Crashlytics, Analytics and Sessions data collection. |  |
| [Double-tap to upvote](#double-tap-to-upvote) | Double-tap a post in the feed to upvote it and show an upvote animation. |  |
| [Download all from gallery](#download-all-from-gallery) | Tapping Download on a gallery post asks whether to save just the current item or every item in the gallery. |  |
| [Feed auto-scroll](#feed-auto-scroll) | Adds a play/pause button to the navigation bar that slowly scrolls the feed on screen. |  |
| [Finer text size](#finer-text-size) | Gives Reddit's Increase text size slider finer steps: 85% to 150% in 5% steps, then 180% and 200%. Adds a Text size row to Settings → bin0culars mods → Appearance. |  |
| [Full-screen reply](#full-screen-reply) | Opens replies in the older full-screen editor that shows the comment you're replying to, with a button to quote it. Turn it on in Settings → bin0culars mods. |  |
| [Hide exit hint](#hide-exit-hint) | Adds an option to hide the "If you're trying to exit the app, swipe again" hint when pressing back on Home. Turn it on in Settings → bin0culars mods. |  |
| [Hide suspension banner](#hide-suspension-banner) | Adds an option to hide the banner Reddit shows while your account is suspended or permanently banned. Turn it on in Settings → bin0culars mods. |  |
| [Hide viewed posts](#hide-viewed-posts) | Hides posts you've already viewed on Home, Following and Popular. Turn it on in Settings → bin0culars mods. |  |
| [High-contrast navigation buttons](#high-contrast-navigation-buttons) | Shows the unselected buttons of the navigation bar and the top tabs in black or white instead of grey. Turn it on in Settings → bin0culars mods. |  |
| [Home feed tabs](#home-feed-tabs) | Adds swipeable For You, Following and Popular tabs to the home feed. Turn it on in Settings → bin0culars mods. |  |
| [Mods AI search](#mods-ai-search) | AI search in the bin0culars mods search bar: describe what you want and on-device Gemini Nano, or a downloaded AI model on other phones, finds the settings, including Reddit's own. Can open a pre-filled GitHub feature request. |  |
| [Navigation bar editor](#navigation-bar-editor) | Adds an editor to reorder, remove and add back navigation bar buttons or add shortcuts, and an option to move You to the Home top bar. Turn it on in Settings → bin0culars mods. |  |
| [Navigation label size](#navigation-label-size) | Makes the button names in the bottom navigation bar bigger or smaller. Change it in Settings → bin0culars mods → Navigation bar. |  |
| [Post quick buttons](#post-quick-buttons) | Adds options to choose the two buttons on the right of the bar under posts (Repost, Share, Download, Copy link, Copy text, Award, Save, Follow post, Hide) or hide them. Set them in Settings → bin0culars mods. |  |
| [Post side panel](#post-side-panel) | Opens posts in a panel on the right on tablets in landscape, or in a bottom sheet on phones. Each can be turned on or off in Settings → bin0culars mods. |  |
| [Rounded post cards](#rounded-post-cards) | Adds an option to show feed posts as rounded cards with space between them. |  |
| [Same-subreddit full-screen media](#same-subreddit-full-screen-media) | Lets full-screen videos and images show only posts from the subreddit you opened. Turn it on in Settings → bin0culars mods. |  |
| [See-through status bar](#see-through-status-bar) | Lets the home feed scroll up under the status bar, with an optional fade. Turn it on in Settings → bin0culars mods. |  |
| [Share post content](#share-post-content) | App shortcuts and "Share via…" in the share sheet send the post's image, video or text instead of its link. |  |
| [Skip mature post dialog](#skip-mature-post-dialog) | Adds an option to open 18+ posts without the "Mature post" confirmation when Mature content is on in your Reddit settings. Turn it on in Settings → bin0culars mods. |  |
| [Snap feed scrolling](#snap-feed-scrolling) | Each flick on the feed glides to the next or previous post. Turn it on in Settings → bin0culars mods. |  |
| [Swipe on bottom bar to hide or pin](#swipe-on-bottom-bar-to-hide-or-pin) | Swipe down on the bottom bar to hide it, swipe up to keep it visible. Turn it on in Settings → bin0culars mods. |  |
| [Swipe posts](#swipe-posts) | Swipe a post in the feed left or right to hide it, save it or run another action. Turn it on in Settings → bin0culars mods. |  |
| [Swipe up for comments](#swipe-up-for-comments) | In the full-screen video player, swiping up opens the comments and the next video is a sideways swipe away. Turn it on in Settings → bin0culars mods. |  |
| [Tablet grid feed](#tablet-grid-feed) | Shows the feed as a grid with 2 or 3 columns on tablets and other wide screens. Phones are unchanged. |  |
| [Theme editor](#theme-editor) | Changes the background, canvas, box and accent colors of the light and dark themes, can follow your wallpaper colors, and colors the Reddit logo. Replaces Wallpaper colors. If you also use Morphe's own patches, turn off their Theme patch: Theme editor steps aside while it is applied. Set it up in Settings → bin0culars mods → Appearance. |  |
| [Video picture-in-picture](#video-picture-in-picture) | Lets a playing full-screen video continue in a small window or in the background when you leave the app. Settings → bin0culars mods. |  |
| [Video playback speed](#video-playback-speed) | Adds Reddit's playback speed controls to the full-screen video player. Turn it on in Settings → bin0culars mods. |  |
| [Volume key navigation](#volume-key-navigation) | Volume down jumps to the next post on feeds and the next top-level comment on a post's page; volume up goes back. Normal volume while media plays. Turn it on in Settings → bin0culars mods. |  |

</details>

<details open>
<summary>📦 Gboard&nbsp;&nbsp;•&nbsp;&nbsp;32 patches</summary>
<br>

**Package name:** `com.google.android.inputmethod.latin`

**🎯 Supported versions:**

| 18.8.3.1022711984-release-arm64-v8a |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Beep when voice typing stops](#beep-when-voice-typing-stops) | Plays a short sound when Gboard stops listening. |  |
| [Calmer Rambler animations](#calmer-rambler-animations) | Turns off Rambler's moving dots, colour glow and toolbar animations. |  |
| [Change package name](#change-package-name) | Gives Gboard its own package name so the patched keyboard installs next to the stock Gboard. Always applied. Don't also use "Clone app". | • Package name |
| [Compact Rambler toolbar](#compact-rambler-toolbar) | Uses Rambler's smaller toolbar with an overflow menu. |  |
| [Custom keyboard height](#custom-keyboard-height) | Sets the keyboard height in portrait and landscape beyond Gboard's own steps. |  |
| [Don't keep Rambler voice clips](#don-t-keep-rambler-voice-clips) | Stops Gboard keeping Rambler voice recordings on the device for model training. |  |
| [Enter key on the voice toolbar](#enter-key-on-the-voice-toolbar) | Adds the Enter/action key to the voice typing toolbar. |  |
| [Free cursor](#free-cursor) | Turns on Gboard's free cursor: hold the space bar and move the cursor in any direction. |  |
| [Full keyboard option](#full-keyboard-option) | Shows Gboard's own option for a full keyboard with Esc, Tab, Ctrl and arrow keys. |  |
| [Grammar check](#grammar-check) | Turns on Gboard's grammar checker. |  |
| [Hide Gboard tips and promos](#hide-gboard-tips-and-promos) | Hides Gboard's tips, promo banners and feature tooltips. |  |
| [Hide Rambler promos](#hide-rambler-promos) | Hides Rambler voice typing promo banners, surveys and tooltips. |  |
| [Keep Rambler clean-up on undo](#keep-rambler-clean-up-on-undo) | Undoing Rambler's clean-up keeps it available so you can switch back. |  |
| [Keep manual capitals](#keep-manual-capitals) | Autocorrect keeps capital letters you typed yourself. |  |
| [Keyboard width in landscape](#keyboard-width-in-landscape) | Makes the keyboard narrower when the screen is sideways, with space on both sides. |  |
| [Longer clipboard history](#longer-clipboard-history) | Lets Gboard keep clipboard history for up to a week. |  |
| [No Emoji Kitchen suggestions while typing](#no-emoji-kitchen-suggestions-while-typing) | Stops Gboard suggesting Emoji Kitchen stickers as you type. |  |
| [Paste as plain text chip](#paste-as-plain-text-chip) | Adds a paste as plain text suggestion for formatted text you copied. |  |
| [Physical keyboard auto-capitalization](#physical-keyboard-auto-capitalization) | Shows Gboard's auto-capitalization setting for physical keyboards. |  |
| [Rambler correction settings](#rambler-correction-settings) | Shows Gboard's hidden Rambler settings for learning and clearing your corrections. |  |
| [Rambler custom instructions](#rambler-custom-instructions) | Give Rambler standing instructions, such as British spelling or no emoji. |  |
| [Rambler toolbar at the cursor](#rambler-toolbar-at-the-cursor) | Shows Rambler's toolbar next to where you're typing instead of at the top of the keyboard. |  |
| [Rambler voice correction list](#rambler-voice-correction-list) | Shows Rambler's hidden voice correction list setting, with import and export. |  |
| [Rounded keyboard corners](#rounded-keyboard-corners) | Rounds the top corners of the keyboard. |  |
| [Seamless voice typing](#seamless-voice-typing) | Shows Gboard's hidden option to start voice typing when the keyboard opens. |  |
| [Split keyboard width](#split-keyboard-width) | Sets how wide the split keyboard is on tablets and foldables. |  |
| [Swipe down on space to hide](#swipe-down-on-space-to-hide) | Swipe down on the space bar to hide the keyboard. |  |
| [Toolbar icon count](#toolbar-icon-count) | Sets how many icons fit on Gboard's top toolbar. |  |
| [Touch and hold for numbers option](#touch-and-hold-for-numbers-option) | Shows Gboard's hidden switch for touch & hold keys for numbers. |  |
| [Trackpad key in split keyboard](#trackpad-key-in-split-keyboard) | Adds a trackpad key in the gap of the split keyboard. |  |
| [Turn on Rambler](#turn-on-rambler) | Turns on Rambler, Gboard's Gemini-powered voice typing, on phones that don't get it yet. Google's server may still refuse it. |  |
| [Voice typing auto-punctuation](#voice-typing-auto-punctuation) | Turns on automatic punctuation from Google's voice typing server. |  |

</details>

<!-- PATCHES_END -->

## 📱 Reddit

### Highlights

- **Tablets**
  - A 2–3 column grid feed on wide screens. Community headers collapse and re-expand with the grid as they do with the list.
  - In landscape, posts open in a side panel while the feed stays visible.
- **Feed**
  - Swipeable For You / Following / Popular tabs and a content-type filter. Turn off Swipe between feeds to switch tabs by tapping only.
  - Hide viewed posts: Home (including the Following tab) and Popular leave out posts you've already opened, or opened and scrolled past, the next time the feed loads (Feed → Hide viewed posts, off by default). Only posts you view while it's on count; nothing is saved while you're in Incognito, the list stays on your device, and choosing Off clears it. Feed → Viewed posts lists them with search and Opened / Scrolled past filters, and posts can be reopened or removed one by one.
  - Swipe posts: swipe a post left or right like a card to save it, hide it, mark it as viewed, follow it, see fewer like it, report it or open its ⋮ menu. Mark as viewed removes the post from the feed and adds it to Viewed posts without hiding it on your Reddit account (needs Hide viewed posts on). Pick an action for each side (right saves and left hides at first). Off by default (Posts → Swipe posts), and it needs Feed → Home feed tabs → Swipe between feeds turned off. Swiped posts count as viewed for Hide viewed posts.
  - Hands-free auto-scroll: on phones a Scroll play/pause button sits in the navigation bar (far right by default). Move it in Edit navigation bar; it can't be removed while Feed auto-scroll is on. Tap pause or touch the feed to stop. Tablets keep the floating button.
  - Snap scrolling: each flick glides to the top of the next or previous post and settles there, lined up under the top bar whether it's shown or hidden. Slow drags scroll as usual. Not in the tablet grid feed. Off by default (Feed → Snap scrolling: one post per flick).
  - Double-tap a post (title, text, image, gallery or video) to upvote it with a small arrow animation. A single tap opens the post a moment later; not on the post page yet.
  - Hide always available in the post menu.
  - Hide the banner Reddit shows while your account is suspended or permanently banned (cosmetic only: the suspension still applies).
  - No surprise reloads: Home keeps its place when you come back to the app or press back to exit.
  - Hide the "If you're trying to exit the app, swipe again" hint on back (Appearance → Hide exit hint, off by default). A second back still exits.
- **Navigation bar** (Customize navigation bar)
  - **Live preview:** the Navigation bar page shows your bar at the top and updates as you change any setting, before restarting. Tap its buttons to try the highlight and labels. Edit navigation bar shows it too while you reorder buttons.
  - **Templates:** iOS Liquid Glass, Material 3, One UI, ColorOS, HarmonyOS or Reddit default set a ready-made look in one tap, matched to the latest system bars, then switch to Custom as you fine-tune. iOS Liquid Glass, One UI, ColorOS and HarmonyOS use Frosted glass with Shine, Readability, Refraction and Sliding selection (iOS also adds Grain); Material 3 is a solid floating bar with the round Search button. **Save as My template** in the Template dialog keeps your own look in one slot: pick My template to bring it back, or Remove My template to clear it.
  - **Custom style:** the bottom bar (side rail on tablets) floats over the feed, which scrolls underneath.
  - **Look:** Colour (Auto, Light or Dark), Effect (Tinted, or Frosted: a real blur with a light edge on Android 14 and newer), Blur, Shine (a bright rim at the ends of the glass with a soft glow along the top), Readability (Frosted only: evens out very bright or very dark content behind the glass so icons and labels stay clear), Grain (fine frosted-acrylic grain), Refraction (Frosted only, Android 14 and newer: the glass bends what's behind its edges like a lens, on the bar, the Search button, the top tabs and the menu and avatar circles), Sliding selection (the selected-tab highlight slides and stretches to the new tab; phone bar only), Contrast (Clear, Balanced or Solid), Opacity, Round ends, Labels (Always, Selected only, "Selected, beside icon", which widens the open tab into a pill with its name next to the icon, or Never).
  - **Size and position:** Height, Width, Distance from bottom (the bar keeps the same height on every screen, including Inbox and profiles).
  - **Search and tabs:** search moves into a round button next to the bar (under the side rail on tablets; on phones choose Right or Left in Search button side), the menu and avatar float as small circles over the feed, and the For You / Following / Popular tabs move up into a capsule in the same row (Tabs height and Tabs width sliders). To put search inside the bar instead of the round button, add **Search** in Edit navigation bar and drag it where you want it. Both open search even when Reddit starts from a link. The round button stays in place after opening and closing posts, communities and settings. On tablets the tabs capsule is centred over the feed and at most 420dp wide. Turning off **Glass tabs** shows the Home tabs in the top bar as plain tabs with an underline instead of a glass capsule. The selected tab and bar item get a soft pill highlight, on the tablet side rail too. On phones the top bar is white or black at the top of Home and see-through once you scroll, with a soft fade that keeps posts clear of the clock.
  - **Buttons:** high-contrast icons, labels and top tabs (black or white instead of grey), and a + button in each community's top bar to start a post there.
  - **Label size** (Navigation label size patch): button names in the bar from 80% to 150% of Reddit's size, on the stock bar and the glass bar. Names that don't fit end in "…" instead of Reddit hiding every label.
  - **Behaviour:** keep the bar visible while scrolling. Swipe down on the bar to hide it and let it auto-hide again (handy when it covers a sheet such as the text size slider), or swipe up on it to keep it visible. On by default (Navigation bar → Behaviour → Swipe on bar to hide or pin it).
- **Navigation bar editor**
  - Drag the bar's buttons into any order, remove them, add them back, or reset to Reddit's order. The tablet side rail follows the same order. Home can't be removed.
  - Tabs Reddit has but hides (Answers, Communities, Games: it normally shows only one) are listed under "Removed", so you can add them side by side.
  - **Shortcuts:** add buttons that open a screen the bar doesn't have: a favourite subreddit (you type its name when you add it; the button is labelled with that name, and removing the button forgets it), Chat, Reddit settings, bin0culars mods, r/popular, Saved posts (opens your profile on top of the current tab with the Saved tab already selected; needs you to be signed in), Drafts, Mod queue, Explore, or one of your custom feeds (pick it from a list of the feeds Reddit has shown you, or paste a feed link; the list fills in after you open Custom Feeds from Reddit's side menu once, and the button is labelled with the feed's name). They use Reddit's own icons. The favourite subreddit, Saved and custom feed buttons are highlighted while their page is open (tap them again and nothing reopens); the others keep the current tab selected.
  - The bar holds up to 6 buttons, or 5 while Search is the round button beside the glass bar.
  - **Profile button in top bar:** moves You out of the bar into your avatar, on a coloured circle, in the Home top bar. Tapping it opens your profile on top of Home, with a back arrow, like tapping your avatar elsewhere in Reddit. If the post side panel or post bottom sheet is on, your profile opens there instead, and pages opened from it (Settings, Drafts…) open full screen on top; Back returns to the profile. Removing You in the editor turns it on, and the other way round.
  - Works on its own or with Customize navigation bar; changes apply after a restart.
- **Custom Feeds sidebar section:** moves Custom Feeds out of your communities into its own collapsible section above Favorites in the side menu, so you don't scroll past hundreds of subs to reach it. The section lists each of your custom feeds (tap one to open it) followed by Reddit's Custom Feeds row; tap the header to collapse or expand it (remembered), or the small + next to the arrow to create a new custom feed. The list fills in after you open Custom Feeds once. Off by default; turn it on in bin0culars mods → Navigation bar.
- **Posts and comments** (Posts and Comments pages)
  - Post bottom sheet (phones): posts open in a sheet with rounded corners over the dimmed feed. Swipe down at the top of a post, drag the bar at the top at any time, tap the feed above it, or press Back to return to the feed. Swiping left/right between posts still works. Tapping a username or subreddit in a post (or in the side panel) closes it and opens that page normally. Off by default; turn it on in bin0culars mods → Posts and comments.
  - Quick buttons: pick the two buttons on the right of the bar under posts (Repost, Share, Download, Copy link, Copy text, Award, Save, Follow post or Hide), or set one to None to hide it. Save and Follow post toggle on a second tap. Defaults are Repost and Share.
  - A collapse/expand-all button next to the comment count: fold all comments, only replies, or only deep replies.
  - The full-screen reply editor with the parent comment visible and a Quote button (quote the whole comment, or select part of it). With the post bottom sheet or side panel on, it opens on top of the post.
  - Emoji replies: press and hold a comment for an emoji bar with your six most-used emojis (+ opens more); the one you pick is posted right away as a reply.
  - AutoModerator, other bot (App) and pinned moderator comments shown, collapsed or hidden.
  - Coloured comment lines, one colour per reply level (Rainbow, Pastel or Muted).
  - Volume keys jump between posts and comments: on feeds, volume down goes to the next post and volume up to the previous one; on a post's page they jump between top-level comments (the same jump as Reddit's Next comment button). On a post's page the keys change the volume as usual while audio or video plays. Off by default (bin0culars mods → Posts and comments).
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
  - Theme editor (Appearance → Theme): pick the main background, the area behind the feed, and boxes and buttons for the dark and light themes separately: Pure black, Catppuccin, tinted colours, Material You (Android 12 and newer) or any hex colour. Also choose the accent colour (links, Join, upvotes, the selected tab and navigation button) and colour the Reddit logo. Older screens such as community sidebars and option sheets follow too. Restart Reddit after a change.
  - One-tap themes (Reddit, AMOLED, Wallpaper, Catppuccin, Rose, Ocean, Forest), colour chips and a picker with wallpaper swatches, preset colours, a custom colour wheel and a readability check; every colour on its own sits on the **Advanced colors** page.
  - A live preview at the top of Appearance shows a Reddit feed in your theme colours before you restart: switch it between Light and Dark, hold **Hold to compare** to see Reddit's own colours, and tap any part (background, area behind the feed, boxes, accent, logo or comment lines) to change that colour.
  - **Use wallpaper colors** sets everything to your wallpaper's Material You colours in one tap; Material You color strength chooses Light, Medium or Vivid. This replaces the old Wallpaper colors patch, and your old Wallpaper colors setting carries over.
  - Theme editor is ported from Morphe's own Theme patch. If you also use Morphe's patches, turn off their Theme patch in Morphe Manager: while both are applied, Theme editor leaves the colours alone.
  - A see-through status bar lets the home feed scroll up under the clock and fade into it (phone layout). Turn off **Status bar fade** for a fully clear status bar.
  - Rounded post cards: feed posts become separate rounded cards with a little space around them, images clipped to the corners, a soft shadow and no divider lines (Feed → Rounded post cards, with Corner roundness and Card spacing sliders). Turn on Stacked cards under it for a card deck: the next posts pile up above the bottom bar as shadowed strips (Cards in the stack, 1–5, default 3), each new post rises into the deck from below at scroll speed, the post in view scrolls normally and the one leaving the top shrinks and fades. Tap a strip to scroll that post up into view. Stack dimming (0–80 %, default 40) fades the deck so the post in view stands out, and Stack blur (0–8 dp, default off, Android 12+) blurs each card in the deck. The deck is on the home feeds (Home, Popular, Latest, News, Following); subreddit pages keep plain rounded cards.
  - Communities, custom feeds and profiles can open with the banner header already folded into the top bar; scroll up to see it (Navigation bar → Open pages with the header collapsed).
  - Finer text sizes: Reddit's Increase text size slider (Settings → Accessibility) goes from 85% to 150% in 5% steps, then 180% and 200%, instead of only 130–200%. Appearance → Text size shows the current size and opens that screen.
- **Chat**
  - Open a chat as a floating bubble: long-press a chat in Inbox → Chats and tap **Open as bubble**. The chat floats over other apps; tap the bubble to fold it away or open it again. The first time, Android asks you to choose "All conversations can bubble" for Reddit. Needs Reddit notifications on. On by default (Other → Open chats as bubbles).
- **Privacy**
  - Choose whether the account switcher offers Anonymous Browsing or Incognito (Reddit 2026.47.0 and older; 2026.48.0 removed Anonymous Browsing, so it always uses Incognito).
  - Tracker removal: AppsFlyer is never started and Firebase Crashlytics, Analytics and Sessions stop collecting data. No setting: it's on whenever the Disable trackers patch is included.

- **Mods AI search**
  - The bin0culars mods search bar understands what you mean: type what you want in your own words ("make the bottom bar see-through", "stop videos autoplaying") and AI results appear above the normal results, ready to change in place. The search icon has a purple sparkle so it's easy to spot. Tap the page line above a result to jump to it; Back returns to your results.
  - Results appear by themselves a moment after you stop typing (no need to press search). On phones that support Gemini Nano, on-device Gemini picks the settings and says what to do with each. Nothing leaves the phone. Other 64-bit phones search by meaning with a small on-device model (EmbeddingGemma, a one-time 186 MB download: automatic on Wi-Fi, a Download button on mobile data; shared with Morphe's own Settings assistant if that's patched in too). Until it's ready, and on older phones, a smart keyword search is used.
  - Also points to Reddit's own settings (23 common ones such as Dark mode, Autoplay video previews, Default comment sort, Notifications and Chat permissions), with their path in Reddit's settings. When you name one ("dark mode") it's listed first. Tap one to open Reddit's Settings (or Account settings / Notifications) there.
  - If nothing fits, a button opens a pre-filled feature request on GitHub. Requests that have nothing to do with Reddit get a playful reply instead.
  - On by default; turn it off under About → AI search (no restart needed), which also offers to remove the download. Adds about 1.2 MB to the patch bundle (Google's on-device AI libraries).

### Settings

All Reddit patches are controlled from Reddit Settings → **bin0culars mods** (this row replaces the "Reddit rules" link). Settings are grouped into pages, each with headings: Feed (Home tabs, Refresh and scrolling, Layout with Tablet grid feed and Rounded post cards, Filters), Posts (Buttons, Gestures and controls with Swipe posts, Reading), Comments (Display, Collapsing, Replying), Media (Media viewer, Video, Downloads), Navigation bar (Look, Size and position, Search and tabs, Buttons (incl. Edit navigation bar and Label size), Behaviour, Top bar (Collapsed page headers, Profile button in top bar) and Sidebar, plus a live preview at the top), Appearance (theme editor with cards, live preview and colour picker at the top, Advanced colors, Theme, Screen, and Popups and banners such as Hide exit hint), Links and sharing, Privacy, Inbox and chat, and About (AI search switch, Settings name and a link to this repository). Tap the search icon to find any setting by name or by describing what you want (AI search); change them straight from the results, or tap the page line above a result to jump to it. Some changes need a restart; Reddit offers one when you leave the screen. To give the entry another name (sidebar, Reddit Settings and page titles), use About → Settings name.

In Morphe Manager the patch list is grouped into the same sections (Feed, Posts, Comments, Media, Navigation bar, Appearance, Links and sharing, Privacy), so you can fold away the ones you don't need. Download all from gallery is under Media.

Tested on Reddit 2026.45.0, 2026.46.0, 2026.47.0, 2026.48.0, 2026.49.0, 2026.50.0 and 2026.51.0.

### Use with Morphe's Reddit patches

Morphe Manager's simple mode patches each app from one source. To combine these patches with Morphe's own Reddit patches (for example Start as guest or Hide ads), turn on **Expert mode** in Morphe Manager's settings.

1. Settings → Expert mode.
2. Tap Reddit and choose the app version.
3. On the patch selection screen, each source has its own tab: pick the patches you want in the bin0culars-patches tab and in the Morphe Patches tab (tap "source hidden" if that tab is not shown).
4. Tap Patch and confirm **Proceed anyway** on the "Multiple patch sources selected" notice.

Reddit settings then show both a **bin0culars mods** and a **Morphe** entry.

## ⌨️ Gboard

### Highlights

- **Rambler (Gemini voice typing)**
  - Turn on Rambler: turns on Rambler on devices that don't have it yet. Then pick it in Gboard's Voice typing settings → Dictation type. Google's server decides whether it answers. Off by default.
  - Voice correction list: shows Rambler's hidden list of words it keeps getting wrong, with import and export (Voice typing → Rambler → Voice corrections).
  - Keep clean-up on undo: after you undo Rambler's tidied-up text, you can switch back to it.
  - Calmer animations: no moving dots, colour glow or toolbar animations while Rambler listens.
  - Hide Rambler promos: no promo banners, surveys or tooltips for Rambler.
  - Custom instructions: standing instructions Rambler follows every time you dictate, such as "Use British spelling". Tap the line under the setting to write them.
  - Toolbar at the cursor: Rambler's toolbar sits next to where you're typing.
  - Compact toolbar: a smaller Rambler toolbar with the extra buttons in a menu.
  - Rambler correction settings: shows "Use dictionary words" and "Clear all corrected words" in Gboard's Rambler voice settings.
- **Voice typing**
  - Enter key while dictating: send or start a new line without leaving voice typing.
  - Beep when listening stops. It plays at your system (ring) volume.
  - Automatic punctuation from Google's voice typing server.
  - Seamless voice typing: shows Gboard's own "Seamless voice typing" switch in Voice typing settings, so voice typing starts when the keyboard opens.
- **Typing**
  - Free cursor: hold the space bar, then slide to move the cursor up, down and sideways like a trackpad.
  - Keep my capitals: autocorrect won't change capital letters you typed on purpose.
  - No Emoji Kitchen suggestions: Gboard won't pop up Emoji Kitchen stickers while you type. Emoji Kitchen itself still works.
  - Full keyboard option: shows Gboard's hidden "Show accessibility layout" switch (Preferences → Layout), which adds Esc, F1–F12, Tab, Ctrl, Alt and arrow keys. A patch with no settings row.
  - Physical keyboard auto-capitalization: shows Gboard's own Auto-capitalization switch in Settings → Physical keyboard, for keyboard covers and Bluetooth keyboards.
  - Touch and hold for numbers option: shows Gboard's own "Touch & hold keys for numbers" switch in Preferences.
  - Grammar check: turns on Gboard's grammar checker (blue underlines). Works when this Gboard is the system spell checker.
  - Swipe down on space to hide: swipe down from the space bar to hide the keyboard. A patch with no settings row: turn it on in Morphe Manager (off by default).
- **Layout** (sliders: turn the switch on, then pick the size)
  - Narrower keyboard in landscape: space on both sides of the keyboard when the screen is sideways, 0–400 dp per side. Made for tablets.
  - Keyboard height in landscape and in portrait: 50–150%, on top of Gboard's own height setting.
  - Split keyboard width: total width of the split keyboard on tablets and foldables, 400–1000 dp.
  - Trackpad key in split keyboard: a trackpad key in the gap between the two halves of the split keyboard. Needs Free cursor on.
- **Clipboard**
  - Longer clipboard history: adds 2 days, 3 days and a week to Gboard's own "Keep clipboard history for" setting.
  - Paste as plain text: when you copy formatted text, a second suggestion pastes it without formatting.
- **Appearance**
  - Toolbar icons: how many icons fit on Gboard's top toolbar, 3–8.
  - Rounded keyboard corners: rounds the top corners of the keyboard, 4–40 dp.
- **Other**
  - Hide tips and promos: no layout, handwriting, language, font size or autofill tips and banners.
  - Change package name: the patched Gboard installs next to the stock one. Always applied, no Clone app needed.
- **Privacy**
  - Don't keep Rambler voice clips: Gboard stops saving your Rambler recordings on the device for training.

### Settings

All Gboard patches are controlled from Gboard settings → **bin0culars mods**: a search bar on top (finds settings by name or by related words) and one page per category: Voice typing, Typing, Layout, Clipboard, Privacy, Appearance and Other. Changes apply after a restart: tap **Restart** in the banner that appears.

Gboard comes preinstalled on most phones, so a patched copy can't replace it. The **Change package name** patch is always applied: it installs the patched Gboard next to the original (package `com.google.android.inputmethod.latin.bin0culars`, changeable in the patch options). Then choose it in Android Settings → Keyboard. Don't also add Morphe's **Clone app** patch.

Tested on Gboard 18.8.3 (arm64).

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
