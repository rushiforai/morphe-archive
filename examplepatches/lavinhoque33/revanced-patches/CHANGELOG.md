## Unreleased

### Features

* **YouTube – Ambient mode:** On 21.39 and later, choose a plain theme background on the You tab and on
  channel pages independently.
* **YouTube and YouTube Music – Network and installer:** Choose whether the app treats your connection as
  Wi-Fi or sees Google Play as its installer. Both switches start off. Wi-Fi spoofing can use mobile data
  without warning.
* **YouTube – Accessibility:** On 20.05.46, optionally hide the prompt to turn on player accessibility controls.

### Bug fixes

* **YouTube – Custom DPI:** Fixed narrow thumbnails and an empty strip beside the Videos grid on channel pages
  when using a lower DPI in tablet layout.
* **YouTube – Ghost mode:** Fixed a patching error when Ambient mode control was deselected.

## [1.78.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.77.0...v1.78.0) (2027-01-01)

### Features

* **YouTube and YouTube Music – Ignore audio focus:** Play alongside other apps that play or record sound.
  This is off by default. Turning it on can also keep playback going during calls and alarms.
* **YouTube – Media controls:** On Android 16 and earlier, optionally show the media notification only
  when YouTube is in the background. Android 17 and later keep the normal playback handoff.
* **YouTube – Shorts:** Show the duration on Shorts thumbnails in feeds.
* **YouTube – Glass:** On YouTube 21.49 and later, show the Home feed behind a frosted or Liquid Glass top bar.
  Choose glass for the refresh indicator and the tab of a miniplayer hidden at the edge of the screen.
  Frosted glass requires Android 12 or later. The full Liquid Glass effect requires Android 13 or later.
* **YouTube and YouTube Music – Default patches:** Include Settings assistant and Network proxy on supported
  versions. YouTube Music also includes Custom font. No model, proxy or font file is selected for you.
* **YouTube – Player buttons:** Drag enabled overlay buttons between rows and set separate top-row limits
  for portrait and landscape. Find the YouTube Music and Previous & Next switches with the other hide controls.
* **YouTube – Custom video shape:** Preview the picture in portrait and landscape as you select a shape or
  adjust the width and height.
* **YouTube – Transcript tools:** Save the available transcripts from a playlist as a ZIP of numbered TXT,
  SRT or WebVTT files. Start from the player menu or the transcript’s Save dialog.
* **YouTube – Player buttons:** Optionally add backgrounds to the top buttons. Adjust their opacity with
  **Other overlay background opacity**.
* **YouTube – Playback speed:** Show the current speed in bold without the trailing “x” on the overlay button.
* **YouTube – Video effects:** Preload effects to switch them on without reloading the video. Choose whether
  changes in the player become the default or apply only to the current video.
* **YouTube – Settings:** Optionally replace the language shortcut on the settings home screen with a
  checkmark to mark all settings as seen.
* **YouTube – Fullscreen:** Adjust the background opacity of Quick actions and More videos together.
* **YouTube Music – Navigation:** Add space below the navigation bar and between the bar and the miniplayer.
  Merged glass keeps the two attached.

### Bug Fixes

* **YouTube – Feed:** Keep like counts and percentages on recommendations below the player when the
  view count below each video is hidden.
* **YouTube – Quality menu:** Scroll long quality lists in landscape fullscreen. Hiding the footer no longer
  leaves an empty row at the bottom.
* **YouTube – Feed:** Keep view counts on thumbnails under the player when counts below videos are hidden.
* **YouTube – Shorts:** Prevent a crash when a connection fails while loading the view count.
* **YouTube – Player:** Hide the Reload button with the other controls, including when dismissing them quickly.
* **YouTube – Glass menus:** Extend glass to the channel notification choices and reduce the work needed
  to draw Liquid Glass over playing videos and Shorts.
* **YouTube Music – Glass miniplayer:** Keep album art aligned with the card while dragging it up and back down.

### Known playback issue

Some videos still stop around one minute. This release does not fix that stall.
If it happens, please [report it here](https://github.com/lavinhoque33/revanced-patches/issues/248)
with the app version, GmsCore provider, stream replacement setting and time playback stopped.

## [1.77.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.76.0...v1.77.0) (2026-12-28)

### Try RVX GmsCore

For the first time, you can choose **RVX GmsCore** by name when patching YouTube and YouTube Music.
If you use either app without root, we'd love you to try it and tell us how sign-in and notifications work.

1. [Download RVX GmsCore](https://github.com/lavinhoque33/rvx-gmscore/releases/latest), install it and open it once.
   We recommend **Lite for ARM** for most phones and tablets.
2. Refresh RVX Patches in your Manager. Repatch each app with
   **GmsCore support → GmsCore vendor group ID → RVX GmsCore** (`app.rvx`).
3. Install the repatched app and sign in again. Accounts don't transfer between providers.
   Keep your previous GmsCore if other apps use it.

ReVanced MicroG remains the default. Switching is optional and isn't a proven fix for buffering.
[Setup and verification guide](https://github.com/lavinhoque33/rvx-gmscore#connect-a-client)

### Features

* **YouTube – Overlay buttons:** Optionally show the current speed, such as 1.25x, instead of the speed icon.
* **YouTube – Search:** Animate the cursor in YouTube and RVX settings search on Android 10 and newer.
* **YouTube – Shorts:** Adjust the seekbar height and side margins with a draggable preview.
* **YouTube – Liquid Glass:** Choose where to use Liquid Glass and adjust its tint. Options include the
  navigation bar, minimal miniplayer, menus and popups, thumbnail badges, player controls and snack bars.
  The full effect requires Android 13 or newer. Frosted glass stays the default.
* **YouTube – Player:** Add a glass background to player buttons and the heatmap shown while seeking.
* **YouTube and YouTube Music – Translate comments:** Optionally translate comments as you read them.

### Bug Fixes

* **YouTube – Home:** Show live and collaboration avatars in the Classic layout and use the available channel
  names instead of handles when "Show channel names on Home" is enabled.
* **YouTube – Feed:** Show view counts on thumbnails independently of hiding them below videos.
  Align the setting description with the other rows.
* **YouTube – Video quality:** Scroll through the entire quality list in landscape fullscreen.
* **YouTube – Player icon style:** Apply the selected style to Play and Pause in the main player on 21.49.
* **YouTube – Playback speed:** Align the Normal button with the other speed presets.
* **YouTube – Settings:** Keep the row highlight and switch animation visible when changing a setting.
* **YouTube – Ghost mode:** Keep anonymous searches and playback requests from asking YouTube to sign in.
  Open the playlist picker instead of the account switcher when saving a video while signed in.
* **YouTube Music – Crossfade:** Keep the outgoing song playing through the fade on native and SABR streams.
  If the next song takes more than ten seconds to load, switch tracks without a fade.
* **YouTube – Playback:** On 20.05.46, show a playback error instead of buffering indefinitely when
  YouTube refuses the next part of a video.
* **YouTube Music – Playback:** On Music 9.15 and later in the 9.x series, retry stalled songs and videos
  when stream replacement is off and the server stops sending media. In our tests, playback resumed
  automatically after about 10–13 seconds.

### Known playback issue

Some videos still stop around one minute. We're investigating why playback data stops arriving.
If this happens, please [report it here](https://github.com/lavinhoque33/revanced-patches/issues/248)
with the app and version, selected GmsCore, stream replacement setting and the time playback stopped.

### Translations

* **YouTube and YouTube Music – Turkish:** Translate transcript and playlist search, overlay button order,
  offline mixes, saved lyrics, start times, GmsCore dialogs, Liquid Glass, comment translation and
  Shorts seekbar controls. Update the crossfade explanation. Thanks to BlackDamage-Plugin (#249).

## [1.76.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.75.0...v1.76.0) (2026-12-25)

### Bug Fixes

* **YouTube and YouTube Music – GmsCore support:** Explain which MicroG to install, and offer its download page,
  instead of closing when the MicroG the app was patched for is not installed.
* **YouTube – Theme:** Use the selected background color on every Home video card, not only the first one.
* **YouTube – Home:** Keep the Add to queue button, the glass badges and "Tap & hold to open video menu" working
  on the video cards that lost them while the feed was scrolled.
* **YouTube – Home:** In the Classic feed card layout, show the Watch later button and the glass badges, and open
  the video menu with tap and hold, also when the Add to queue button on thumbnails is turned off.
* **YouTube – Feed:** "Tap & hold to open video menu" also opens the menu of a video whose title is below the
  screen edge, such as in Subscriptions and Search, instead of playing the video.
* **YouTube – Player menu:** Scroll the whole menu in fullscreen, so every item can be reached when RVX items
  are in it.
* **YouTube – Video quality:** In fullscreen, show the old quality menu as a panel instead of covering the player,
  and keep the RVX quality dialog inside the screen.
* **YouTube and YouTube Music – Settings:** Fade the row highlight after a tap on devices where it stayed lit.

## [1.75.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.74.0...v1.75.0) (2026-12-24)

### Features

* **YouTube – Feed:** Optionally hide hashtags in playlist Shorts without leaving a title blank.
* **YouTube and YouTube Music – GmsCore support:** Choose Morphe MicroG 8 or newer when patching.
  ReVanced MicroG stays the default.

### Bug Fixes

* **YouTube – Home:** Show thumbnail actions on live cards with localized badges and attached details.
* **YouTube – Theme:** Use the selected background color on Home video cards, including AMOLED black.
* **YouTube – Feed:** Show Mark as watched in the menu of the video you selected on Home.
* **YouTube – Home:** Open the video menu instead of playing the video on a long press.
* **YouTube – Home:** Restore Watch later, playlist and queue controls, ratings and glass badges on 21.49.
* **Settings:** Remove stray comment tags and line breaks from descriptions in both apps.
* **YouTube – Overlay buttons:** Match the background to the new row when moving or resetting a button.
* **YouTube – Queue:** Keep rows translucent while dragging and allow dropping a video at the end.
* **YouTube and YouTube Music – Settings:** Clear the pressed row highlight after switching a setting.

## [1.74.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.73.0...v1.74.0) (2026-12-24)

### Features

* **YouTube – Captions:** Hide captions while dragging the fullscreen player without changing the selected track.
* **YouTube – Toolbar:** Move You to the toolbar, with optional long press to switch accounts.
* **YouTube – Navigation:** Add Downloads and History to the navigation bar and place them in any order.
* **YouTube – Playlists:** Keep the current scroll position when the next video is already visible in the panel.
* **YouTube – Feed:** Show long video titles on additional lines without expanding subtitles and comments.
* **YouTube – Appearance:** Use the previous YouTube font instead of Marquee on supported versions.
* **YouTube Music – Player:** Type `123` for `1:23` in **Set start time**, even on keyboards without a colon.
* **YouTube – Player:** Hide the double-tap seek pill independently of directional seeking on supported
  versions (#229).
* **YouTube – Feed:** Watch later shows a check mark for saved videos. Tap to add or remove a video, or
  touch and hold to choose another playlist (#229).
* **YouTube – Overlay buttons:** Tap a button in **Button order** to switch rows, or drag it into position.
  This includes Reload and Watch later. Existing orders and individual visibility settings are preserved (#228).
* **YouTube Music – Downloads:** **Prefer official song audio** uses the saved song in both Song and Video
  when their timing matches, so switching stays instant. For different cuts, **Save SponsorBlock skips for
  downloads** can skip marked non-music sections, intros and credits even offline. It sends new and existing
  stream download IDs to your SponsorBlock server. Both options are off by default (Music 7.25 and newer).
* **YouTube Music – Offline mixes:** Open **Library → Downloads → Offline mixes** to play radio and mixes made
  from your stream downloads, online or offline. Start an offline radio from any downloaded song, or pick
  **Fresh rotation**, **Rediscover an artist**, **Album shuffle** or a **Road trip** mix that fits your journey.
  Save your own smart mixes by artist, playlist, song length, plays and download date. Nothing is downloaded
  automatically. **Never played** and **Forgotten favorites** use an optional listening history that stays on
  the device, skips incognito and can be cleared at any time. Hide the row with **RVX → Downloads → Offline mixes**.
* **YouTube Music – Lyrics:** Turn on **RVX → Lyrics → Save lyrics for downloads** to keep the lyrics of songs you
  download with Stream download, so they show without a connection. They are saved when a download finishes, and
  for an earlier download the next time it plays online. They stay when you clear stored lyrics and go when the
  download is removed. **Save translations for downloads** also keeps a translation from Google or DeepL.
  **Clear downloaded lyrics** deletes them without touching your downloads. Off by default (Music 9.00 and newer).
* **YouTube Music – Player:** **Set start time** in the player menu saves a position for the playing song, such
  as `1:23` to skip a long intro. The song starts there every time it plays again, and **Clear** removes it.
  Turn the menu item off with **RVX → Player → Save start time** (Music 9.40.51 and newer).
* **YouTube Music – Share:** The system share sheet of a song has an **External player** button that copies the
  song's Spotify, Apple Music, Deezer or TIDAL link, or a search link when the song is not found there. The title
  and artist are sent to Apple Music or Deezer to find their link, and to ListenBrainz to find the Spotify link.
  Exclude the **Share links of other music services** patch to leave the button out.
* **YouTube Music – Player:** **RVX → Player → Show view count** shows how many times the playing song or video
  was played, before the like button of the player. It is off by default (Music 8.12.54 and newer).
* **YouTube – Playlists:** **RVX → Feed → Search within playlist** adds a second search button to playlist pages
  that searches only that playlist, including Watch later and private playlists. **Search in Save to playlist menu**
  adds a search field to the Save to playlist menu to find a playlist by its name. Both are off by default.
* **YouTube – Transcript:** **RVX → Captions → Transcript** finds spoken words in the transcript of a video. Matches
  show as pins on the seekbar, and a small bar on the player jumps between them. The transcript panel also gets
  buttons to copy the transcript or save it as TXT, SRT or WebVTT, in any language the video has, or translated
  to the language of the app. Both are off by default.
* **YouTube – Home:** **RVX → Feed → Restore Home feed** shows an undo button in the toolbar after Home is
  refreshed. It brings back the feed the refresh replaced, as far as it was scrolled, and then becomes a redo
  button. It is off by default.
* **YouTube – Shorts:** **RVX → Captions → Auto captions visibility in Shorts** sets when captions are shown in
  Shorts, apart from the setting of the regular videos. By default it is the same as for regular videos.

### Bug Fixes

* **YouTube Music – Animated artwork:** When full-screen controls are hidden, tapping the lyrics preview
  brings the controls back without opening the Lyrics panel.
* **YouTube Music – Downloads:** Reopening Music keeps a downloaded song in Song mode when **Start downloaded
  songs in audio mode** is on, even if the queue saved the music video ID.
* **YouTube Music – Light theme:** Keep the player’s rating, Lyrics and other buttons readable over dark artwork.
* **YouTube Music – Downloads:** Select a saved song directly on its album page without an internet connection.
* **YouTube and YouTube Music – Downloads:** Use the video or song title instead of its ID when a title is
  available from another source.
* **YouTube and YouTube Music – Appearance:** Avoid loading menu settings too early during startup.
* **YouTube and YouTube Music – Playback:** Try another YouTube host when the player script is unavailable.
* **YouTube – Shorts:** Hide selected buttons, labels and panels on the native player overlay in 21.49.
* **YouTube – Player:** In Classic Two-Rows, the like and dislike pill lines up with the channel and comments
  again, with both the original and Morphe dislike buttons (#205).
* **YouTube Music – Last.fm:** If Last.fm refuses likes, show one notice and keep scrobbling normally.
* **YouTube Music – Lyrics:** Keep searching NetEase when sign-in fails without repeatedly trying to sign in.
* **YouTube Music – Lyrics:** Read synced PetitLyrics timings even when the binary data contains no zero bytes.
* **YouTube Music – Android Auto:** Avoid the Premium-required session error when connecting by Bluetooth.
* **YouTube Music – Light theme:** Playback speed choices are readable again, including the option to skip
  silence in podcasts.
* **YouTube – Voice-over translation:** Switching videos now stops the previous translation immediately.
  Automatic translation waits for the new video’s details. Thanks to TorinoSM (#225).
* **YouTube Music – Player:** When Music opens the playback speed menu without any speeds, it now shows
  the default speeds or your custom list. This can happen after reopening Music or playing a downloaded song.
* **YouTube Music – Downloads:** After reopening Music offline, downloaded songs respect **Start downloaded
  songs in audio mode**. If the video is saved, you can switch between Song and Video without restarting playback.
* **YouTube Music – Player:** Fixed a blank album cover after switching back to Song offline and a previous
  song's title lingering on the full-screen player.
* **YouTube Music – Library:** The **Playlists** filter now shows downloaded playlists and **No Playlist**
  without a connection, even after scrolling through Downloads.
* **YouTube Music – Library:** Clearing a filter offline brings back saved albums and playlists, even after
  opening a playlist and returning to the Library.
* **YouTube Music – Downloads:** When a playlist includes unavailable tracks, Downloads shows how many were
  saved out of the full playlist and how many were unavailable. The checkmark means every playable track is saved.
* **YouTube Music – Downloads:** Checking downloaded playlists in the background no longer scrolls the list
  back to the top when nothing has changed.
* **YouTube – Startup:** Fixed a crash on startup after YouTube switched to a new layout on 21.49.128.
* **YouTube – Subscriptions:** Hiding community posts also removes the shelf heading and **Create a post**
  card on YouTube 21.49.128.
* **YouTube Music – Mini-player:** After reopening Music, resuming the last song uses the saved playback
  position instead of starting at 0:00 when the server has no progress (Music 9.40.51 and newer).
  Music 9.50.51 and newer also keep saving your position when the app would otherwise save only the queue.
* **YouTube – Description:** Hiding shopping links no longer leaves the top of the description with square corners.
* **YouTube – Channel search:** Sorting a search with thousands of results no longer freezes the app. The first
  50 videos show, and **Show more** adds more of them.
* **YouTube and YouTube Music – Settings:** Opening settings with debug alerts enabled no longer reports an
  error for the custom font picker.
* **YouTube Music – Library:** Online, the songs of **No Playlist** join Up next together and in the order shown,
  in front of the started song's radio (Music 9.15.51 and newer).
* **YouTube Music – Settings:** The monochrome RVX icon now follows the text color in the light theme.
* **YouTube Music – Stream downloads:** Fixed Music closing when you press play on a downloaded song that Music
  restored paused after reopening.
* **YouTube – Shopping:** Hiding tagged products in Shorts or the banner in the player no longer removes items
  from regular videos' product cards. **View products** opens the list even when popup ads are hidden.
  Use **Hide shopping links** for the description.
* **YouTube Music – Stream downloads:** Reopening Music offline keeps the whole restored queue. Before, only the
  song it stopped on was left and Next was disabled.
* **YouTube – Comments:** Enhanced ambient mode now lights the comments list even if you go fullscreen before
  opening comments.
* **YouTube Music – Stream downloads:** Offline, the header above **Up next** names the album or playlist that
  plays instead of keeping the name of the queue before it.
* **YouTube Music – Animated artwork:** Removed the oval behind the lyrics and seekbar when the fullscreen
  player controls fade out.

### Translations

* **YouTube and YouTube Music – Turkish:** Translated the new player, download and settings controls.
  Thanks to BlackDamage-Plugin (#218).

## [1.73.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.72.1...v1.73.0) (2026-12-21)

### Features

* **YouTube Music – Player:** Turn on **Apple Music player** to show song artwork edge to edge in portrait,
  fading into the player background. Music videos keep their usual layout (#217).
* **YouTube Music – Stream downloads:** Tap the progress ring to pause or resume. Hold it to manage the download.
  Song downloads can resume from verified ranges. See progress, speed and estimated time for the current file.
  In **RVX → Downloads → Stream downloads**, set a shared speed limit, choose how many downloads
  run together, restrict transfers to unmetered Wi-Fi, sort downloads and check storage use.
* **YouTube Music – Library:** Tap a downloaded playlist or album check to update, retry missing copies,
  apply the selected download quality or remove the download. In **No Playlist**, search or sort songs, play all,
  shuffle, or hold a song to select several and queue them together.
* **YouTube Music – Library:** Filter by **Songs** offline to play saved tracks from albums and playlists.
  Shared tracks appear once. Separate downloads stay grouped under **No Playlist**.

### Bug Fixes

* **YouTube Music – Library:** Clearing the Downloads chip offline now keeps saved playlists and albums visible
  on 9.40.51 without restarting Music.
* **YouTube Music – Home:** Fixed an error loading Home when Music goes offline.
* **YouTube – Built-in downloader:** The quality picker opens again after returning from a separate
  Search activity (#216).

## [1.72.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.72.0...v1.72.1) (2026-12-20)

**Android users:** Refresh the RVX patch source in your manager. If you imported the bundle manually, replace
`patches-1.72.0.mpp` with `patches-1.72.1.mpp`. The loading error does not affect apps already patched successfully.

### Features

* **YouTube – Built-in downloader:** The notification and Downloads list show downloaded size and speed, plus
  percentage and estimated time remaining when the size is known. Change **Download speed limit (KB/s)** in
  the download options during a transfer without restarting it. Enter 0 to remove the limit (#84).

### Bug Fixes

* **Android patch managers:** Fixed a v1.72.0 error that made Morphe Manager and UP Manager report a corrupt
  bundle or show zero patches for both YouTube and YouTube Music (#214, #215). Thanks to MahmoudAl-Zohry.
* **YouTube – Feed:** Fixed a crash when YouTube uses CSS to style an item and selects RenderNext in its
  configuration (Morphe `8d12c51a6`).

## [1.72.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.71.0...v1.72.0) (2026-12-20)

### Features

* **YouTube – Add to queue:** With **Premium-style queue** on, the new **Automatically play the next queued video**
  setting (on by default, same as before) decides whether the queue starts its next video when a video ends. Turn it
  off to stop at the end of a video the queue started: the rest of the queue is kept, and YouTube's own autoplay does
  not replace it with a recommendation while videos are left in it. **Next**, **Play next in queue**, reordering and
  picking a queued video keep working. YouTube's autoplay of recommendations and playlists is unchanged after videos
  the queue did not start and once the queue is empty (#212).
* **YouTube Music – Animated artwork:** In **RVX → Player → Animated artwork**, choose Spotify Canvas, Apple Music
  or Yandex Music and set your preferred source. Canvas requires the same Spotify token as Spotify lyrics.
  Tap **Spotify token → Log in** to sign in to Spotify inside the app and save the `sp_dc` cookie automatically,
  or paste it manually. Full-screen mode hides the player controls after five seconds and shows a compact track,
  progress and live lyrics preview when available. Tap anywhere to bring the controls back. You can also hide the
  status bar while the controls are hidden (#177).
* **YouTube – Video codec menu:** The player menu has a **Video codec** entry that lists the codecs of the video
  (AV1, VP9, AVC and the HDR variants) with the highest resolution of each, and marks the one that plays. Choosing
  another codec reloads the video at the same position and plays it only with that codec until the next video, so
  the quality list is the one of that codec. Only codecs YouTube can use on the device are listed (AV1 needs a
  hardware decoder), and a codec that does not start within 12 seconds is dropped with a message. **Automatic** goes
  back to the codec YouTube picks. Turn the entry off with **Show Video codec menu** in **Player → Flyout menu**
  (#175).
* **YouTube Music – Enable debug logging:** With **Enable debug logging** on, **Feature flags manager** in
  **RVX → Miscellaneous** lists the feature flags the app reads. You can block or force flags, export and import
  them, and run a **Binary search** that blocks half of the flags after each restart until it finds the flag behind
  a behavior, like on YouTube (#208).

### Bug Fixes

* **YouTube – Show view count:** The play icon above the Like button of Shorts is as large as the Like and Comment
  icons, with the same line weight, instead of about two thirds of their size (#201).
* **YouTube – Thumbnail buttons:** With **Show Watch later button on thumbnails** and **Show Add to queue on
  thumbnails** both on, the two buttons no longer sit on top of each other in right-to-left languages such as
  Arabic. Add to queue takes the opposite corner from Watch later, as it does in left-to-right languages, on every
  feed layout, including while a video plays inline in the feed (#213).
* **YouTube – Default video quality:** A default quality above what a video offers, such as 1440p on a video that
  has 1080p at most, is lowered to the best quality of the video before the video starts. The video no longer starts
  in 720p and switches to the default quality a few seconds later (#211).
* **YouTube – Built-in downloader:** The check boxes and radio buttons of the **SponsorBlock**, **Audio language**,
  **Auto-translated**, **Subtitle languages** and **Subtitle format** panels start where the panel title starts,
  instead of touching the left edge of the panel (#209).
* **YouTube – Classic channel header:** The subscriber and video counts below the handle use YouTube's short
  counts and a bullet, like `86.7K subscribers • 1.8K videos`, instead of `86.7 thousand subscribers, 1.8K videos`.
  The labels follow the app language (#184).
* **YouTube Music – Mini-player after relaunch:** After restarting the app, the mini-player keeps the restored
  track, its cover and a working Play button instead of going empty a second later. Restoring a queue of several
  songs no longer fails because of the stream shuffle bookkeeping (#207).

### Translations

* **YouTube and YouTube Music – Translations:** Added 139 YouTube and 115 YouTube Music Turkish strings
  covering the settings assistant, on-device AI search, RVX Runtime, casting, glass navigation bars, the
  voice-over connection test and settings search tips, and refreshed five strings whose English source or
  quoting style changed. Translation by BlackDamage-Plugin.

## [1.71.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.70.1...v1.71.0) (2026-12-19)

### Features

* **YouTube and YouTube Music – Settings:** **Mark all settings as seen**, next to **Highlight new settings**,
  removes every new-setting dot at once. Settings added in later updates are still highlighted (#202).
* **YouTube – Shorts:** On YouTube 21.39 and newer, **Show view count** in **RVX → Shorts → Shorts player →
  Action buttons** shows the Short's view count above the Like button. On by default (#201).
* **YouTube – Force system font:** **Font** offers YouTube font, Device font, or a TTF/OTF font file you pick
  from storage, with **Reset font**. An earlier **Force system font** choice becomes Device font (#203).
* **YouTube Music – Custom font:** New patch, off by default, to show the app with a TTF/OTF font file you pick
  from storage (#203).
* **YouTube – Ghost mode:** The Ghost mode icon wobbles when turned on and shakes when turned off in the
  toolbar, player button, channel page button and player menu, like Morphe (#188).
* **YouTube – GmsCore support:** **Sign in to Google apps** lets the Android VR client use the account signed in
  to GmsCore, so you no longer sign in to Android VR again after reinstalling. On by default; needs a recent
  GmsCore (#200).
* **YouTube – Feed card layout:** **Disable avatar zoom transition** opens a channel from a feed video's avatar
  without zooming the avatar into the channel page, and closes it without the reverse zoom. Off by default;
  YouTube 21.39 and newer (#195).

### Bug Fixes

* **YouTube – Feed card layout:** With the Classic layout, inline playback on Home no longer stops working after
  you open a video and scroll its related videos. The related videos' version of the layout, which cannot play
  previews, no longer replaces the Home one until the app restarts (#191).
* **YouTube – Feed card layout:** With the Classic layout, Home videos that scroll into view start their inline
  preview like the Subscriptions ones, instead of only the first card playing (#191).
* **YouTube – Glass thumbnail badges:** While a Subscriptions feed video plays in the feed, the Watch later
  button stays in the top right corner. It only moves left where the inline player shows its mute and captions
  buttons, such as on Home (#191).
* **YouTube and YouTube Music – GmsCore support:** The startup check works again. If GmsCore is missing, the app
  says so and opens its download page; if battery optimization is on for GmsCore, it asks you to turn it off
  (**Don't show again** hides this).
* **YouTube – Spoof video streams:** The app no longer freezes while the Android VR sign-in waits on a slow
  network.
* **YouTube and YouTube Music – Spoof video streams:** Visitor data is fetched again when no visitor ID is
  cached.
* **YouTube – GmsCore support:** Playback no longer overheats the device or drains the battery when GmsCore has
  no Cast framework module (e.g. MicroG RE). YouTube retried the failed Cast setup in a tight loop; it now waits
  longer between retries (#206).
* **YouTube – Feed:** With **Community posts → Hide in Subscriptions feed** on, community post shelves without a
  link, such as "Communities you may like", are hidden too, including their header (#186).
* **YouTube – Captions:** Bilingual captions and auto-translation work with Gemini-generated captions in the
  video's original language. Captions of dubbed audio tracks are still not treated as original.
* **YouTube – Media notification controls:** Previous and Next use your chosen rewind and fast-forward lengths.
* **YouTube – Miniplayer:** The Minimal miniplayer announces Pause while playing and Play while paused.
* **YouTube Music – Android Auto:** Search finds downloaded songs while offline, and falls back to them when
  online search fails.
* **YouTube Music – Android Auto:** Fully downloaded playlists no longer show as partially downloaded because of
  private or deleted tracks.
* **YouTube Music – Downloads:** Playlist stream downloads save the official music video for songs even when the
  playlist lists only the song version. Song and Video switch in place from that copy, online and offline,
  and the tapped song keeps playing instead of jumping to another track.
* **YouTube Music – Downloads:** Stream downloads no longer stall when the media server redirects to another
  host, and an interrupted download reports its real error.

## [1.70.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.70.0...v1.70.1) (2026-12-18)

### Bug Fixes

* **YouTube and YouTube Music – Patches update notice:** New releases for your selected channel are shown
  when you open the app. A failed check or tapping **Check now** no longer delays automatic notices (#193).
* **YouTube and YouTube Music – Settings search:** The search field opens without waiting for Gemma Embeddings.
  Press Enter to save a query to recent searches in any mode when history is enabled (#194).
* **YouTube – Playback in feeds:** Videos can play inline on Home with the Classic feed layout (#191).
* **YouTube – Ask about this video:** Keep the text box visible above the keyboard when typing a question (#196).
* **YouTube – Feed flyout menu:** The filter hides Save to Watch later, and excluding the Save to Watch later
  patch no longer adds a replacement item (#199).
* **YouTube – Video action bar:** In Classic Two-Rows, align the first action with the channel and
  comments, with either Like/Dislike pill style (#205).
* **YouTube Music – Custom branding:** The Home header uses the selected icon's artwork and keeps the
  Music wordmark visible in both themes on 9.50.51. Closing a fullscreen ad no longer shows a startup
  toast (#192).
* **YouTube Music – Stream downloads:** Pick a song in a downloaded playlist, then turn on Shuffle.
  On your phone and in Android Auto, ordinary Shuffle keeps the other songs in the playlist, including
  those before your starting song, instead of switching to recommendations.

## [1.70.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.69.2...v1.70.0) (2026-12-16)

### Features

* **YouTube and YouTube Music – Settings assistant:** Optionally find settings by describing what you want
  to do. Search runs on your device. Download a model only if you choose to. Regular search works without
  a model (#190).
* **YouTube – Casting:** Keep your TV connected when changing videos and, on YouTube 21.28 and later,
  when closing the player. On 21.23 and later, choose an ad-free route in the Cast menu and set its
  video quality and codecs (#140).
* **YouTube Music – Casting:** Stream phone audio to Cast, Sonos and other UPnP speakers on the same Wi-Fi
  network. The speaker picker also lets you open the usual Google Cast dialog (#140).
* **YouTube and YouTube Music – Settings search:** Search from any RVX settings page. Matches on the current
  page come first. Select a result to scroll to and highlight it, opening another page only when needed.
* **YouTube – Glass wide search bar:** Opt in to a translucent search bar that lets the header color show
  through in light and dark themes (#178).
* **YouTube – Glass thumbnail badges:** On Android 12 and later, opt in to frosted glass for the duration,
  view count, like count, Watch later and queue badges on feed thumbnails, including during inline playback
  on devices that support window blur (#140).
* **YouTube – Classic channel header:** On YouTube 21.49 and later, opt in to a smaller, bold channel name
  and labelled subscriber and video counts on a separate line below the handle (#184).
* **YouTube Music – Disable music video in album:** Available in standard builds on compatible versions.
  It is off for new installs and keeps existing choices. Look in RVX settings under **Player**
  (**Miscellaneous** in the classic layout). Restart Music after changing it (#189).
  YouTube's **Hide accessibility controls dialog** stays build-time opt-in on 20.45 and earlier:
  it removes the prompt when patching and can't restore it in the app.

### Bug Fixes

* **YouTube and YouTube Music – Casting:** Verify Cast receivers before sharing media links and avoid duplicate
  receivers when Google Play services and GmsCore are both installed. The standard Google Cast route in
  GmsCore builds needs a provider with Cast controller support.
* **YouTube – Wide search bar:** The You tab keeps your account name, View channel, account switcher and
  Settings button when you turn on wide search, with or without glass.
* **YouTube – Feed video actions:** The Watch later button no longer appears on posts with multiple images.
* **YouTube – Ghost mode and player icons:** Ghost mode uses a native-style outlined ghost when off and a
  filled ghost when on. Video delay, queue, and reload match the top player controls in Automatic icon style,
  and the Video delay icon no longer looks oversized (#188).
* **YouTube – Force system font:** Playlist titles opened from You, You tab headings, channel and community
  names, and emphasized text in Shorts descriptions stay bold without making the surrounding text bold (#181).

## [1.69.2](https://github.com/lavinhoque33/revanced-patches/compare/v1.69.1...v1.69.2) (2026-12-15)

### Bug Fixes

* **YouTube – Smooth seekbar:** After you drag the Shorts seekbar, it now stays where you released it until
  the Short plays from there. It no longer creeps ahead and jumps back (#172).
* **YouTube – Action buttons:** **Hide Hype** and **Hide Thanks** now also remove those options from the
  action bar's ⋮ menu. If you hide every option in that menu, the ⋮ button is hidden too, instead of
  opening an empty menu (#176).
* **YouTube – Force system font:** Titles, channel and playlist names, and headers such as Comments stay
  bold when the system font replaces YouTube's Marquee font, on YouTube 21.45 and later (#181).
* **YouTube – Subscriptions:** **Hide community posts in Subscriptions feed** now also hides the
  Communities shelf, including its header and the "Create a post" card (#186).
* **YouTube – Voice Over Translation:** When you pause and resume a video, the voice-over now continues the
  sentence where it stopped instead of repeating it from the start, so it no longer falls behind. Sentences
  whose time has passed are skipped, and seeking restarts speech at the new position. Edge voices work again;
  they failed to connect before (#152).
* **YouTube – Captions:** Stable and bilingual captions generated or translated by RVX no longer start a
  caption or line with a period. One- or two-word fragments join the next or previous caption when both fit
  on two lines, and a caption stays on screen until the next one when the gap is up to 2 seconds. Words are
  no longer split across lines. Uploaded captions you watch untranslated keep their original text and
  timing (#163).

## [1.69.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.69.0...v1.69.1) (2026-12-14)

### Bug Fixes

* **Morphe Manager and UP Manager:** Fix the v1.69.0 bundle import failure (#185). Refresh the repository
  source or replace your local file with `patches-1.69.1.mpp`. Apps already patched with the desktop CLI
  do not need to be reinstalled for the import fix.

* **Music – Android 13 and earlier:** Fix a background crash while syncing downloaded playlists.
  The same fix covers offline queues and Android Auto playlists. Thanks to BlackDamage-Plugin (#183).
* **Music – Older Android versions:** Fix crashes when showing playlist errors, displaying romanized
  lyrics or checking whether crossfade can advance to the next song.
* **YouTube – Downloads:** Fix crashes on older Android versions when opening the offline library,
  checking VP9 support, merging tracks, saving voice-over tags or handling subtitle and file errors.

### Translations

* **YouTube and Music:** Updated Russian and Ukrainian translations by bashinsky and MANCrimSon (#173).
* **YouTube:** Updated Japanese translations from Crowdin via riolove1 (#174).

## [1.69.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.68.0...v1.69.0) (2026-12-13)

### Features

* **Root – RVX Runtime 1.1.0:** One optional companion serves both YouTube and Music. If you mount apps
  with a Manager, [download the signed ZIP][runtime-110], flash it once in Magisk or KernelSU and reboot.
  Skip this if your root module already includes Runtime. Non-root installs do not need it.
  Check **RVX → Miscellaneous → RVX Runtime**. [Setup and verification][runtime-guide-110].
* **YouTube – Ghost mode:** Share a link to Ghost mode from other apps on root with RVX Runtime 1.1.
  You can also ask how to open external video links before playback.
* **Music – Discord Rich Presence:** RVX Runtime 1.1 can connect to the installed Discord app when
  mounted Music cannot find its presence service.
* **Root:** RVX Runtime 1.1 supports the selected Music button target and the optional local PoToken
  provider. Update notices and WebView setup can open the intended apps even when Android hides them.
* **Music – Jam:** Pair the official Jam Layer app through RVX Runtime on root. The approval dialog names
  the runtime. Non-root installations still pair directly with Jam Layer.
* **YouTube – Video delay:** Allow a trusted automation app to adjust video delay on root, even when YouTube
  is closed. Access is off by default and can be revoked in RVX Runtime settings.

### Bug Fixes

* **Music – Stream downloads:** If a playlist download fails on a song, downloading that song separately
  now gives the playlist its checkmark once every available song is ready offline. No need to tap **Resume**.
* **YouTube – Player:** Changing a video effect keeps the current Short in the Shorts player. The
  **YouTube (legacy)** playback speed menu shows a selectable list instead of an empty sheet on
  newer versions. ([#176](https://github.com/lavinhoque33/revanced-patches/issues/176))
* **YouTube – Feed:** **Hide movies shelves** also checks where the shelf heading links, so it can
  recognize movie recommendations without hiding the Movies & TV page.
  ([#179](https://github.com/lavinhoque33/revanced-patches/issues/179))
* **YouTube – Force system font:** Use the device font from the first title frame and for YouTube
  Marquee headings, including channels, playlists and comments.
  ([#181](https://github.com/lavinhoque33/revanced-patches/issues/181))
* **YouTube – Shorts:** Wait for playback before advancing the smooth seekbar.
  ([#172](https://github.com/lavinhoque33/revanced-patches/issues/172))
* **YouTube – Shorts:** Keep Download and playback speed actions out of the three-dot menu on comments.
  ([#182](https://github.com/lavinhoque33/revanced-patches/issues/182))
* **YouTube Music – Navigation:** **About replace button** is now informational. Use **Change start page**
  to choose where Music opens. ([#180](https://github.com/lavinhoque33/revanced-patches/issues/180))

[runtime-110]: https://raw.githubusercontent.com/lavinhoque33/revanced-patches/runtime/rvx-runtime-1.1.0.zip
[runtime-guide-110]: https://github.com/lavinhoque33/revanced-patches/tree/runtime#install

## [1.68.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.67.0...v1.68.0) (2026-12-13)

### Features

* **Recommended app versions:** YouTube 21.49.128 (Android 10+) and YouTube Music 9.50.51
  (ARM64, Android 9+). Previous targets remain supported. Use Music 9.40.51 on 32-bit ARM devices.
  On Music 9.50.51, you can still change the seekbar position, but the thick seekbar is unavailable.
* **YouTube – Custom branding:** On 21.49.128, choose Fur, Watercolor, Classic or Retro TV under
  **App icon** when patching. ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))

### Bug Fixes

* **YouTube Music – Android Auto:** Give the first online request more time when Music is still signing in.
  Downloaded playlists remain available without waiting for a server response.
* **YouTube Music – Lyrics:** Fix lookups on devices that use non-Latin digits. Pause lyrics updates while
  the app is in the background. Tapping the lyrics strip now opens lyrics even when the Lyrics button
  has scrolled out of view. Keep **Translate only** and **Romanize only** selected across songs with
  nothing to translate or romanize.
* **YouTube – Voice-over translation:** Recover after a failed audio request and ignore outdated seek
  callbacks so they cannot move the translation back to an earlier position.
* **YouTube and YouTube Music – Network:** Fall back to IPv4 when a network advertises IPv6 but drops
  connections.
* **YouTube – Background playback:** Prevent Android 17 from muting playback when leaving the app.
* **YouTube Music – Up next:** After reconnecting, tapping a downloaded track in the queue plays it
  instead of asking you to download it again.
* **YouTube Music – Component filters:** Fix a possible crash when filtering items on 9.40 and 9.45.
* **YouTube Music – Downloads:** Allow switching between Song and Video for a downloaded video even when
  the app would normally block the switch.
* **YouTube – Seekbar:** **Smooth seekbar** now also moves the Shorts progress bar between its once-a-second
  updates. It stops with the Short when you pause, follows a drag, a seek and the loop. On YouTube 20.05 the
  pause of the player cannot be found, so the Shorts progress bar stays as the app draws it (stepping once a
  second) and a warning is printed while patching. Regular videos are smoothed on every supported version.
  ([#172](https://github.com/lavinhoque33/revanced-patches/issues/172))

## [1.67.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.66.0...v1.67.0) (2026-12-12)

### Features

* **YouTube – Glass navigation bar:** Raise the bar by up to 48 dp with **Glass navigation bar bottom
  margin**. Turn off **Glass navigation bar edge** to hide the rim and inner line without losing the shadow.
  Turn off **Round glass navigation bar** for squarer corners. The size preview reflects your choices.
  The defaults keep the original appearance.
  ([#167](https://github.com/lavinhoque33/revanced-patches/issues/167),
  [#168](https://github.com/lavinhoque33/revanced-patches/issues/168))

### Bug Fixes

* **YouTube – Voice Over Translation:** When a video has automatically dubbed audio, the translator no
  longer mistakes captions generated for the dub for the original language and skips translation.
  ([#152](https://github.com/lavinhoque33/revanced-patches/issues/152))
* **YouTube – Captions:** Stable blocks keep the line breaks in uploaded captions. On YouTube 20.21 and newer,
  **Caption timing offset** leaves uploaded captions at their original times by default. Turn on **Apply timing
  offset to all captions** to shift them too. Earlier versions still shift all captions.
  Seeking while paused now shows the same caption as playback at that position.
  ([#170](https://github.com/lavinhoque33/revanced-patches/issues/170))
* **YouTube – Captions:** Stable caption blocks prefer to end at a sentence boundary when there is time to read
  both sentences. Line wrapping also recognizes common Korean sentence endings without punctuation.
  ([#163](https://github.com/lavinhoque33/revanced-patches/issues/163))
* **YouTube – Hide watched videos:** On a channel's Videos tab, **Unwatched** now filters multi-column grids as
  well as lists. Videos below your chosen watched percentage stay visible. The remaining cards fill the gaps.
  ([#171](https://github.com/lavinhoque33/revanced-patches/issues/171))
* **YouTube 20.05 – Feed filters:** Fixed filtering by duration, keywords and Premium badges on older video
  cards. **Hide Members only videos** now closes gaps in the channel grid. Keywords also filter comment text.
  Shorts inside shelves, Premium badges in search results and comment author names are not covered on this version.

## [1.66.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.65.0...v1.66.0) (2026-12-12)

### Features

* **YouTube – Captions:** When a stable or bilingual caption needs two lines, it now prefers to start the
  second line at a new sentence. If the sentences do not fit, it looks for a natural pause instead.
  ([#163](https://github.com/lavinhoque33/revanced-patches/issues/163))
* **YouTube Music – Navigation bar:** **Full width glass navigation bar** keeps the bar at your chosen width
  even with three or fewer buttons. Turn it off for a compact bar. The corners now match the glass miniplayer
  by default. Turn on **Round glass navigation bar** for fully rounded ends. Both glass rims now default to
  30% brightness. Your saved brightness settings stay the same.
  ([#160](https://github.com/lavinhoque33/revanced-patches/issues/160))
* **YouTube – Voice Over Translation:** **Test connection** under **RVX → Voice Over Translation → Google**
  sends one short request to your custom provider. It shows the model, host, HTTP status, time taken and reply
  or error. If voice-over uses a different provider, the result tells you which one. The test may use API credits.
  ([#152](https://github.com/lavinhoque33/revanced-patches/issues/152))
* **YouTube – Captions:** **Caption timing offset** now lets you show captions up to 5 seconds earlier instead
  of 2. The full range is −5000 to +2000 ms in steps of 100 ms. Your saved offset stays the same.
  ([#152](https://github.com/lavinhoque33/revanced-patches/issues/152))
* **YouTube – Translations:** Added six Japanese strings for notification controls, search and the local
  queue. Translation by riolove1. ([#161](https://github.com/lavinhoque33/revanced-patches/pull/161))
* **YouTube – Translations:** Added 93 Turkish strings for Shorts buttons, the hold gesture, watched video
  filtering, captions, voice-over translation and resuming playback. Translation by BlackDamage-Plugin.
  ([#166](https://github.com/lavinhoque33/revanced-patches/pull/166))

### Bug Fixes

* **YouTube Music – Navigation bar:** The glass bar highlights the selected tab on startup and when you go
  back. Touch ripples stay inside the button highlight. In landscape, the bar no longer stretches beyond
  the floating miniplayer. ([#160](https://github.com/lavinhoque33/revanced-patches/issues/160))
* **YouTube – Return YouTube Dislike:** Like and dislike counts no longer appear a second time below the
  buttons when the counts are already shown together inside the button.
  ([#164](https://github.com/lavinhoque33/revanced-patches/issues/164))
* **YouTube – Settings:** Switching between **Regular**, **Bold**, **Bold (stock size)** and **YouTube**
  no longer shifts the icons and labels sideways in RVX settings.
  ([#165](https://github.com/lavinhoque33/revanced-patches/issues/165))

## [1.65.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.64.0...v1.65.0) (2026-12-11)

### Features

* **YouTube – Seekbar:** **Hide Chapters button** and **Hide 'In this video' button** now also work on
  YouTube 20.05.46 and 21.13.164, where the chapter title and "In this video" next to the timestamp are two
  separate texts. Each switch hides only its own text, and the other one stays.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Hide feed components:** Turn on **Hide watched videos** in **RVX → Feed → Hide feed
  components → Video filter → Watched videos filter** to hide the videos whose watch progress bar
  reaches the **Watched percentage** you choose (90% by default). It works on Home, Subscriptions, search
  results and channel pages, in every feed card layout, and you can turn off any of these screens.
  Videos without a progress bar, Shorts, playlists, mixes and live streams are never hidden.
  **Show toolbar toggle** adds a toggle to the toolbar of these screens that switches between all and
  unwatched videos and reloads the page, and an **Unwatched** chip next to the sort chips of the Videos tab
  of a channel. Requires YouTube 20.22 or newer. ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Miniplayer:** Turn on **Continue watching on startup** in **RVX → Player → Miniplayer** to reopen
  the last regular video you watched, paused at the position you left it, in the miniplayer when YouTube starts.
  It shows a play button and YouTube's "Continue watching" label until you play it; nothing starts playing by
  itself.
  The video, position and playlist are kept only on your device, for the account that watched them. Shorts, live
  streams, downloaded files, Ghost Play and Incognito are never saved, opening a link or a notification takes
  priority, and closing the miniplayer forgets the session. Requires YouTube 21.39 or newer.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Gestures:** Turn on **Hold gesture** in **RVX → Gestures → Hold gesture** to take over YouTube's
  tap and hold (2x). While you keep holding, drag left or right to change the playback speed, and drag down to
  lock it, with a lock badge you tap to unlock. Letting go without locking brings back the speed you had before.
  The speed steps, drag sensitivity, slowest and fastest speed, haptic feedback, and unlocking when the video
  changes are adjustable. It works only on the regular player, not on Shorts, the miniplayer, ads, or while a menu
  or panel is open, and it is not available while **Disable speed overlay** or **Press to swipe** is on.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Gestures:** **Hold gesture** now also opens a launcher when you drag up while holding. Actions
  fan out around your finger. Lift the finger on one to run it, or lift it anywhere else to cancel; dragging
  sideways or down still changes or locks the speed. Choose 3 to 5 actions in **RVX → Gestures → Hold gesture**:
  **Lock screen** (all touches are blocked until you tap the unlock button), **Always repeat** (the same state
  as the always repeat button of the player controls), **Save frame** (saves the picture of the video without
  the controls to Pictures/YouTube, or to the app's Pictures folder before Android 10), **Save to Watch later**
  and **Copy link at current time**. **Always repeat** is offered only when the Overlay buttons patch is used.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Captions:** Turn on **Translate captions with the custom provider** in **RVX → Voice Over
  Translation → Google**, below the custom provider fields, to translate stable and bilingual captions with the
  **Custom (OpenAI-compatible)** base URL, API key and model entered there, instead of Google Translate. The
  captions are translated in small batches and cached. If the custom provider is not set up, you get a message
  and Google Translate is used. ([#152](https://github.com/lavinhoque33/revanced-patches/issues/152))
* **YouTube – Captions:** **Caption timing offset** in **RVX → Player → Captions** shows all captions earlier or
  later, from −2000 to +2000 ms in steps of 100 ms (0 by default). A negative value shows captions earlier, a
  positive value later. It moves every caption cue, including **Stable caption blocks** and bilingual captions,
  and keeps working when you seek, pause or change the playback speed. Restart the app after changing it.
  ([#152](https://github.com/lavinhoque33/revanced-patches/issues/152))

### Bug Fixes

* **YouTube – Voice over translation:** The **Custom (OpenAI-compatible)** and **OpenRouter** providers now tell
  you why nothing was translated. Before, only an HTTP error showed a message, so a base URL typed without
  `https://`, a missing model name, a wrong host, a TLS problem, a timeout, a redirect or an answer without a
  translation looked as if the provider was never called. The message names the HTTP status and the error text
  of the server (including the `detail` errors of API gateways such as BAZE), and never your API key. The
  request also sends `Accept` and `User-Agent` headers, which gateways behind a firewall require, and no longer
  follows a redirect to another address. ([#152](https://github.com/lavinhoque33/revanced-patches/issues/152))
* **YouTube – Voice over translation:** After you tap the translate button on a video, you now get a message when
  the video has no captions to translate or when its captions already are in your language, instead of nothing.
  Changing an API key now reloads the translation of the current video, so a corrected key works without
  opening the video again. ([#152](https://github.com/lavinhoque33/revanced-patches/issues/152))

### Bug Fixes

* **YouTube – Hide feed components:** **Hide Members only videos** no longer leaves blank places in the
  grid of a channel's Videos tab on wide windows (tablets, unfolded foldables, landscape). The videos that stay
  move up and fill the grid row by row, and a row that would be empty disappears. Each loaded page is regrouped
  on its own, so the last row of a page can have a single video. Needs YouTube 20.22 or newer.
  ([#159](https://github.com/lavinhoque33/revanced-patches/issues/159))

## [1.64.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.63.0...v1.64.0) (2026-12-10)

### Features

* **YouTube – Shorts:** On YouTube 21.39 and newer, turn on **Download button**, **Description button**
  or **Quality button** in **RVX → Shorts → Shorts player → Action buttons** to add them above the Like
  button of Shorts, each with its own switch. Download uses the downloader you chose, Description opens the
  description of the Short, and Quality opens the quality menu. The buttons follow the Shorts icon style,
  and a long label is made smaller so it keeps clear of the edge of the screen.
  ([#141](https://github.com/lavinhoque33/revanced-patches/issues/141))
* **YouTube – Ambient mode:** Turn on **Interface ambient colors** to add a soft glow from the content
  to the top of Home, Subscriptions and channel pages. Requires YouTube 21.30 or newer.
  ([#147](https://github.com/lavinhoque33/revanced-patches/issues/147))
* **YouTube – Voice over translation:** Added a **Custom (OpenAI-compatible)** translation provider with
  its own base URL, API key and model name.
  ([#152](https://github.com/lavinhoque33/revanced-patches/issues/152))
* **YouTube – Overlay buttons:** Use **Button order** to rearrange the overlay buttons at the bottom of
  the player. ([#146](https://github.com/lavinhoque33/revanced-patches/issues/146))
* **YouTube and YouTube Music – Translations:** Added about 1,100 Turkish strings for the RVX settings in YouTube
  and about 560 in YouTube Music, and corrected a few mistranslated messages, including the SponsorBlock
  segment confirmation. Translation by BlackDamage-Plugin.
  ([#136](https://github.com/lavinhoque33/revanced-patches/pull/136))
* **YouTube – Translations:** Updated the Japanese translation of the RVX settings with about 530 new
  strings and about 340 reworded ones. Translation by riolove1.
  ([#138](https://github.com/lavinhoque33/revanced-patches/pull/138))

### Bug Fixes

* **YouTube Music – Player:** **Disable player gesture** now blocks swiping between tracks in the full
  player on newer YouTube Music versions, including 9.40.
  ([#154](https://github.com/lavinhoque33/revanced-patches/issues/154))
* **YouTube – Miniplayer:** With **Hide overlay buttons** on, a short downward drag no longer closes a
  miniplayer that can be dragged around. Drag it down off the screen to close it.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Minimal miniplayer:** Keep the title, **Play/Pause** and **Close** shown after switching
  videos, including when the next video starts on its own while the bar is minimized and its title stayed
  empty. The title and channel stay those of the video that plays after a Short is closed, also when
  YouTube loads another video in advance, and the title of the next video is shown with **Restore original
  titles** on.
  ([#158](https://github.com/lavinhoque33/revanced-patches/issues/158))
* **YouTube – Fullscreen:** **Open videos in fullscreen mode** now has its own option names and a
  description. It opens every video in the chosen fullscreen orientation, however the device is held.
  ([#155](https://github.com/lavinhoque33/revanced-patches/issues/155))
* **YouTube – Shorts swipe gestures:** **Horizontal overlay (minimal - top)** now appears below the status
  bar and camera cutout in Shorts.
  ([#156](https://github.com/lavinhoque33/revanced-patches/issues/156))
* **YouTube – Feed:** **Hide 'Members only' videos** now also hides them where a channel's videos show
  as a grid, such as on foldables and tablets. The videos beside them stay.
  ([#150](https://github.com/lavinhoque33/revanced-patches/issues/150))
* **YouTube – Feed card layout:** On music videos and Mix cards with a two-line title, the darker band
  behind the channel row no longer overlaps the last line of the title. The band now takes the color of
  the card with a dark theme such as **Amoled Black**, a custom theme color, or **Dynamic card colors**.
  ([#157](https://github.com/lavinhoque33/revanced-patches/issues/157))

## [1.63.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.62.0...v1.63.0) (2026-12-08)

### Features

* **YouTube – Shorts ambient mode:** When enabled, the glow now reaches the visible status and navigation bars,
  including behind the system gesture handle and around the **Glass** navigation capsule. The video and bar icons
  stay unobscured.
  ([#142](https://github.com/lavinhoque33/revanced-patches/issues/142))
* **YouTube – Shorts swipe gestures:** Preview the top and bottom swipe areas and their assigned actions in
  settings. ([#117](https://github.com/lavinhoque33/revanced-patches/issues/117))
* **YouTube – Video playback:** Turn on **Keep playback speed on live streams** to use the default speed
  and keep manual speed changes when the same stream reloads, where playback speed is supported.
  ([#149](https://github.com/lavinhoque33/revanced-patches/issues/149))

### Bug Fixes

* **YouTube Music – Discord Rich Presence:** Fixed an Android error that prevented activity updates from being
  created after a successful Discord login.
  ([#144](https://github.com/lavinhoque33/revanced-patches/issues/144))
* **YouTube Music – Glass miniplayer:** Keep the cover above the progress bar when collapsing the player
  back into the merged Glass dock. ([#133](https://github.com/lavinhoque33/revanced-patches/issues/133))
* **YouTube – Built-in downloader:** Use a text-style **OK** button in **Audio language**, matching
  **Subtitle languages**. The button stays visible while the list scrolls.
  ([#135](https://github.com/lavinhoque33/revanced-patches/issues/135))
* **YouTube – Shorts swipe gestures:** A longer speed swipe can change playback speed by more than one step.
  ([#117](https://github.com/lavinhoque33/revanced-patches/issues/117))
* **YouTube – Built-in downloader:** **Subtitle languages** and **Auto-translated** now follow the downloader's
  theme, including Glass menus when enabled. ([#135](https://github.com/lavinhoque33/revanced-patches/issues/135))
* **YouTube – Feed thumbnails:** Show view counts on newer Home cards that render counts separately below
  the title. Those cards keep their existing metadata. The thumbnail like count uses the newer thumbs-up icon
  where available. ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube Music – Settings:** Reduce the gap between icons and labels in YouTube Music and RVX settings.
  ([#145](https://github.com/lavinhoque33/revanced-patches/issues/145))
* **YouTube – Miniplayer:** The **Miniplayer type** setting explains why Automotive is not offered on
  YouTube 21.29 and newer. ([#153](https://github.com/lavinhoque33/revanced-patches/issues/153))
* **YouTube – Subscriptions:** On large screens in YouTube 21.39.525 and 21.45.90, hiding channel names
  in the subscribed channels bar also narrows the vertical rail, leaving more room for the feed.
  ([#151](https://github.com/lavinhoque33/revanced-patches/issues/151))

## [1.62.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.61.0...v1.62.0) (2026-12-07)

### Features

* **YouTube Music – Glass miniplayer:** Turn on **Merge glass miniplayer and navigation bar** to join the collapsed
  miniplayer and navigation bar in one glass dock. On Music 9.39 and newer, the option is off by default and
  requires both surfaces to use glass and the navigation bar to be visible.
  ([#133](https://github.com/lavinhoque33/revanced-patches/issues/133))
* **YouTube – Fullscreen video scale:** **Custom** adjusts how much of the available width and height a video fills
  independently, without cropping it. Your adjustments are saved. **16:10** and **3:2** presets are also available.
  ([#139](https://github.com/lavinhoque33/revanced-patches/issues/139))
* **YouTube – Video delay:** Set a Bluetooth video delay between −5,000 and +5,000 ms. A negative value
  advances the video relative to the audio. ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Playlists:** **Restore old playlist button** brings back the previous next-video bar
  on supported newer versions. Leaving it off keeps YouTube's choice.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Comments:** **Hide 'Visit the Community'** controls that entry separately from community posts.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Ghost mode:** During an active Ghost session, searches are sent without your account, even
  with **Anonymize playback requests** off. This does not change searches outside the session.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Ghost mode:** Choose whether to open video links from other apps normally, ask each time,
  or open them in Ghost mode. The choice applies only to the linked video.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Shorts:** Turn on **Enable scrolling in incognito** to swipe to more Shorts without
  signing in or changing other Incognito requests. The option is off by default. Shorts ads may still
  appear in that Incognito feed even if **Hide video ads** is on.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Feed:** **Hide Premium-exclusive videos** leaves Members-only videos and Premium promotions
  to their own settings. ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Feed:** **Duration filter** hides videos shorter or longer than you choose. Enable it separately
  for Home, Search and Subscriptions. Videos without a duration stay visible.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Return YouTube Dislike:** The description's **Video details** shows a **Dislikes** row when a
  count is available for that video. ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Return YouTube Dislike:** Choose where the feed thumbnail like count appears: above the duration,
  next to the view count, middle right, or top left.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Seekbar:** **Smooth seekbar** moves the played portion and thumb between progress updates.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Seekbar:** Hide the **Chapters** and **In this video** timestamp buttons independently on
  YouTube 21.39.525 and 21.45.90. The chapter labels and description controls are unchanged.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Force animations:** Floating menus fade and zoom with **Always on**, including when Glass menus
  is enabled. ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Fullscreen video scale:** In **Fit** and **Custom**, align the picture to the top, center or
  bottom. An optional player button cycles between them.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Floating miniplayer:** **Snap to nearest side** keeps the dropped height instead of snapping to a
  corner. **Stop auto-move on scroll** keeps the miniplayer in place when the navigation bar hides or reappears.
  The two options are independent and off by default. ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Minimal miniplayer:** The title and controls fade with the drag in Type 1 and Type 2, including
  glass styles, instead of waiting for the bar to settle.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Feed:** Enable **Mark as watched** to add a video to your signed-in watch history from its feed menu
  without playing it. The action respects Ghost mode and **Block watch history**.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))
* **YouTube – Downloads:** **Mark downloads as watched** adds successfully saved in-app downloads to your
  signed-in watch history. It is off by default and respects the same privacy settings.
  ([#140](https://github.com/lavinhoque33/revanced-patches/issues/140))

### Bug Fixes

* **YouTube – Swipe controls:** The vertical volume and brightness overlays now appear on the opposite side from
  where you started swiping, so your finger does not cover the overlay.
  ([#82](https://github.com/lavinhoque33/revanced-patches/issues/82))

## [1.61.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.60.0...v1.61.0) (2026-12-06)

### Features

* **YouTube – Video effects:** The new **Video effects** patch, on by default, changes the colors of videos or adds
  visual effects. Pick an effect in the new **Video effect** row of the player's gear menu or in **RVX → Video →
  Video effects**: **Enhance** in three strengths, more contrast, sharpen, black and white, color blind assist,
  and fun effects such as VHS tape, thermal camera and tiny planet. The effect is drawn on the video by the app's
  own OpenGL video renderer, and choosing **Off** restores the original picture. **Edit video effects** changes
  or deletes the effects and adds your own effects written in GLSL, and a broken effect shows the compiler errors
  instead of changing the video. HDR videos keep their brightness, and videos with DRM are not changed. The gear
  menu row can be hidden with **Show Video effect menu** in the player's flyout menu settings. This patch works
  with YouTube 20.51 and newer and is skipped on older versions.
  ([#132](https://github.com/lavinhoque33/revanced-patches/issues/132))
* **YouTube Music – Video effects:** The **Video effects** patch now also works in YouTube Music, on by default.
  While a video plays, the player's menu has a new **Video effect** row after **Quality**, and **RVX → Video** has
  **Video effect** and **Edit video effects** with the same effects, custom GLSL effects and error messages as in
  YouTube. **Off** restores the original picture, and playing only the audio is not changed. When a video was
  started without an effect, the effect shows from the next video. The menu row can be hidden with **Show Video
  effect menu** in **RVX → Video**. This patch works with YouTube Music 9.15 and newer and is skipped on older
  versions.
  ([#132](https://github.com/lavinhoque33/revanced-patches/issues/132))
* **YouTube – Shorts:** On YouTube 21.39 and newer, turn on **Clear screen button** in **RVX → Shorts →
  Shorts player → Action buttons** to enter YouTube's Clear screen mode from the Shorts action rail.
  Use YouTube's **Restore screen** button to bring the controls back.
  ([#117](https://github.com/lavinhoque33/revanced-patches/issues/117))
* **YouTube – Swipe controls:** Assign **Volume**, **Brightness**, **Speed**, or **Seek** to the top and bottom
  horizontal swipe areas independently under **Shorts swipe gestures**. Adjust the area size and use your
  existing swipe overlay style. Both areas are off by default; vertical swipes still move between Shorts.
  ([#117](https://github.com/lavinhoque33/revanced-patches/issues/117))

### Bug Fixes

* **YouTube – Add to queue:** With **Premium-style queue** on and the app in the background, **Next** in the media
  notification or the media controls, and the end of a video, now play the next queued video. Before, the queued
  video was taken from the queue but never played, and a video that ended in the background left nothing playing.
  A queued video the player does not load within 10 seconds goes back to the queue, and then YouTube's own Next and
  autoplay play the next video in the background until the app restarts. Without the part of YouTube that plays a
  video in the background, the patch warns, YouTube's own Next and autoplay play there, and the queue keeps its
  videos for the next time the app is on screen.
* **YouTube – Built-in downloader:** **Audio language** and **Subtitle format** now open as compact sheets in the
  colors of the downloader's own sheet, in dark and light mode, instead of a gray list.
  **Audio language** has a handle and a title with the hint **Choose one audio track**, and keeps a fixed **OK**
  button: pick a language and tap **OK** to apply it, and Back or dragging the sheet down keeps the language you had.
  A long list of languages scrolls inside the free height of the screen, so the last language, such as Vietnamese,
  can be scrolled fully into view and selected, in landscape and with large fonts too. **Subtitle format** keeps
  choosing SRT or VTT with one tap. With **Glass menus** on, the sheets are glass like the downloader's other
  sheets, and they stay solid in the theme color otherwise. The other lists of the built-in player and the playlist
  picker are not changed.
  ([#135](https://github.com/lavinhoque33/revanced-patches/issues/135))
* **YouTube – Glass menus:** The highlight of the selected row of a menu that opens as a small
  popup, such as **Sort comments** over a Short, no longer shows as a square, lighter rectangle past the rounded
  corners of the glass. The corners outside the rounded panel are clear now, with the live blur of the system, with
  the blurred copy of the screen when window blurs are off, and with the plain tint of Battery saver.
  ([#105](https://github.com/lavinhoque33/revanced-patches/issues/105))
* **YouTube – Settings sections:** In YouTube 21.45, the RVX row in YouTube's own settings now sits under its own
  heading with the RVX name, as in the other versions. The heading was missing there, because that version builds
  the headings of its settings from a class of its own.
  ([#127](https://github.com/lavinhoque33/revanced-patches/issues/127))
* **YouTube / YouTube Music – Settings sections:** The rows on the RVX main screen, such as **Comments** and
  **Captions**, no longer show a summary below their title, like the other rows. The screens inside them keep
  their summaries.
  ([#127](https://github.com/lavinhoque33/revanced-patches/issues/127))
* **YouTube / YouTube Music – Settings sections:** The search field that opens when you tap the search bar at the
  top of the RVX settings now has the height and rounded corners of the bar, so the bar no longer gets shorter when
  you tap it.
  ([#127](https://github.com/lavinhoque33/revanced-patches/issues/127))
* **YouTube Music – Discord Rich Presence:** Tapping **Discord account** to log in no longer closes the app when
  YouTube Music runs from a root module. The login needed a screen that only an installed patched APK has, and
  the module keeps the screens of the original app. The Discord login page opens in a full screen window over the
  RVX settings now, in every kind of install, instead of in the browser, and the login completes there. If the
  page can not open, for example without Android System WebView, a message is shown. The Discord session of the
  page is removed when the window opens and when it closes.
  ([#137](https://github.com/lavinhoque33/revanced-patches/issues/137))
* **YouTube / YouTube Music – Settings sections:** **Experimental flags** is no longer a title with no setting under
  it, such as at the bottom of **Advanced**, where **Change share sheet** moved to another screen and left the
  title alone. **Change share sheet** now stays in **Advanced**, under its title, and any title with no setting
  under it is hidden. A setting that moves to another screen, such as **Force system font**, keeps an
  **Experimental flags** title there. The settings that join a screen that has experimental flags, such as
  **Change start page** in **Navigation**, no longer show under the **Experimental flags** title.
  ([#134](https://github.com/lavinhoque33/revanced-patches/issues/134))

## [1.60.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.59.0...v1.60.0) (2026-12-05)

### Features

* **YouTube / YouTube Music – Settings sections:** The new **Settings sections** patch, on by default, groups the
  RVX settings into sections like YouTube's own settings: **Content**, **Playback**, **Integrations**, **App** and
  **Miscellaneous**. Related settings get their own screens, such as **Comments**, **Captions**, **Gestures**,
  **Appearance**, **Navigation**, **Privacy & links**, **Settings & backup** and **Advanced**, so **RVX → Player →
  Comments** becomes **RVX → Comments**. Chapter titles inside the screens are larger and bold, and the top bar
  has a search bar with the RVX name, plus Language and About buttons in YouTube and App info in YouTube Music. In
  YouTube's settings the RVX row sits under its own heading with the RVX name. Every setting keeps its key, so
  exported settings import as before, and search finds every setting in its new place. Exclude **Settings
  sections** in Manager to keep the classic layout.
  ([#127](https://github.com/lavinhoque33/revanced-patches/issues/127))
* **YouTube – Feed components:** New **Hide 'Members only' videos** setting in **RVX → Feed**, off by default,
  hides videos with the 'Members only' badge of channel memberships in the feeds, channel pages and related videos,
  the 'Members-only videos' shelf of a channel's Home tab, and the 'Members only' chip of the channel filter bar.
  ([#131](https://github.com/lavinhoque33/revanced-patches/issues/131))
* **YouTube – Video action bar:** New **Show full video title** setting in **RVX → Player → Action buttons**, off
  by default, shows a long video title below the player on two lines instead of one line that ends with an
  ellipsis. It works with every **Video action bar layout**, applies to the next video you open without a restart,
  and needs YouTube 20.30 or later.
  ([#129](https://github.com/lavinhoque33/revanced-patches/issues/129),
  [#130](https://github.com/lavinhoque33/revanced-patches/issues/130))
* **YouTube Music – Feed:** New switches in **RVX → Feed** hide the **Keep listening**, **Live performances**,
  **Recaps**, **Shows for you**, **Albums for you** and **'Ask for music'** shelves on Home. They are off by default,
  need a restart and YouTube Music 7.25 or newer. The 'Ask for music' shelf is found in every language; the other
  shelves are found by their English title.
  ([#126](https://github.com/lavinhoque33/revanced-patches/issues/126))
* **YouTube – Glass menus:** The dropdown of the Shorts header, the **Sort comments** menu of the comments of Shorts
  and videos, and the other menus that open anchored to a button are glass now instead of a solid panel. The dark
  translucent rows that YouTube draws inside a menu over a video no longer show as a dark panel on the glass. In a
  YouTube version that opens these menus differently, patching lists a warning and they stay as they were.
  ([#105](https://github.com/lavinhoque33/revanced-patches/issues/105))
* **YouTube / YouTube Music – Glass menus:** Menus in their own window, such as the sheets and dialogs over the
  Shorts player, now use the live blur of the system, which blurs the playing video behind them frame by frame
  without copying the screen, like the glass of the system. The blur follows **Allow window-level blurs** in the
  developer options. When the system blur is off, the app blurs a copy of the screen instead of showing the solid
  stock panel, and **Battery saver** gives a plain, readable tint with no blur and no copy of the screen. With the
  system blur, the **Video color tint** is set once, as the menu opens, and the **Video glass update rate** applies
  only when the app blurs a copy.
  ([#105](https://github.com/lavinhoque33/revanced-patches/issues/105))
* **YouTube – Translations:** Updated the Japanese translation of the RVX settings: texts that were still in English
  are now translated and error messages are reworded. Translation by riolove1.
  ([#128](https://github.com/lavinhoque33/revanced-patches/pull/128))

### Bug Fixes

* **YouTube – Add to queue:** With **Premium-style queue** on, the player's **Next** button now plays the next
  video of the queue and removes it from the queue, as when a video ends, instead of a recommended video. With an
  empty queue, Next works as before. The Next button of the media notification does the same.
* **YouTube – Live chat:** **Hide gift button** now also hides the Super Chat button (**$**) next to the live chat
  message box, not only the gift button. It is in **RVX → Comments** (**RVX → Player → Comments** without
  **Settings sections**), off by default, and takes effect after a restart.
  ([#122](https://github.com/lavinhoque33/revanced-patches/issues/122))
* **YouTube – Shorts:** **Hide Lens button** now hides the Lens button of a paused Short on newer YouTube versions,
  both in the row of buttons at the top and the Lens button above the pause button, and leaves the other buttons
  of the row. **Hide Trends button** works again there as well. Both are in **RVX → Shorts → Shorts player**.
  ([#117](https://github.com/lavinhoque33/revanced-patches/issues/117))
* **YouTube Music – Visual preferences icons:** The **Hide Explore shelf** row in **RVX → Feed** showed an empty
  circle as its icon. It now shows the Explore compass, like **Hide Explore button**.

## [1.59.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.58.0...v1.59.0) (2026-12-03)

### Features

* **YouTube – Comments:** New **Hide GIF button** setting in **RVX → Player → Comments** hides the GIF button of the
  comment box. New **Hide GIFs and images in comments** setting hides the GIFs and images attached to comments and
  replies. Both are off by default.
  ([#120](https://github.com/lavinhoque33/revanced-patches/issues/120))
* **YouTube – Live chat:** New **Hide gift animations and cards** setting in **RVX → Player → Comments**, off by
  default, hides the gift animations and the gift cards in the live chat. New **Hide gift button** setting, off by
  default, hides the gift button of the chat box and takes effect after a restart.
  ([#122](https://github.com/lavinhoque33/revanced-patches/issues/122))
* **YouTube – Search comments:** The search button of the comments panel has a new icon, a comment bubble inside the
  magnifying glass that fills while a search is active, in the Regular and Bold icon styles. The icon follows the light
  or dark theme, so it stays visible in both.
  ([#121](https://github.com/lavinhoque33/revanced-patches/issues/121))
* **YouTube – Visual preferences icons:** The **RVX settings menu icon** and **Settings icon style** lists now show a
  preview beside every choice, like the **App icon** list, so you can compare them without restarting. Each choice of
  **RVX settings menu icon** shows the icon it puts on the RVX entry of the settings, in the selected **Settings icon
  style**, and each choice of **Settings icon style** shows a settings icon in that style (Regular, Bold, Bold stock
  size, YouTube). The icons follow the current light or dark theme.
  ([#118](https://github.com/lavinhoque33/revanced-patches/issues/118))
* **YouTube – Shorts:** **Play & Pause button background opacity** is a new slider in **RVX → Shorts → Shorts player
  → Animation / Feedback**. It sets how dark the circle behind the icon that shows when you tap a Short
  is, from 0% to 100%. The default of 60% is how YouTube looks. The slider is turned off while **Hide Play & Pause
  button background** is on. **Hide Play & Pause button background** now also works on the newer YouTube versions,
  where it did nothing before, and hides only the circle: the play or pause icon still shows. Restart the app after
  you change either of them.
  ([#117](https://github.com/lavinhoque33/revanced-patches/issues/117))
* **YouTube – Shorts:** **Hide Lens button** hides only the Lens button that shows while a Short is paused, so you
  do not need to hide all paused overlay buttons for it. It is off by default.
  ([#117](https://github.com/lavinhoque33/revanced-patches/issues/117))
* **YouTube – Shorts:** A new **Menu items** section in **RVX → Shorts → Shorts player** hides **Report**,
  **Send feedback** and **Stats for nerds** in the three-dot menu of a Short one by one. They are off by default and
  do not change the menu of the regular video player.
  ([#117](https://github.com/lavinhoque33/revanced-patches/issues/117))

### Bug Fixes

* **YouTube Music – Fades:** **Crossfade on seek** could leave the song muted. After you paused and resumed a song,
  the next seek made it play without sound, and it stayed silent through further seeks and the next songs. The audio
  after a seek now always fades in. **Fade on pause and resume** also skipped the fade when you resumed, and often
  when you paused, while **Crossfade** was on; both fade again.
  ([#119](https://github.com/lavinhoque33/revanced-patches/issues/119))

## [1.58.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.57.0...v1.58.0) (2026-12-03)

### Features

* **YouTube – SponsorBlock:** **New segment alignment** is now a **Left** or **Right** list in
  **RVX → SponsorBlock → Creating new segments**, so you can move the new segment controls to the other side of the
  player without patching again. It is no longer an option of the SponsorBlock patch, so a value saved for it in
  Manager is ignored: pick **Left** in the list if you used it. The default is **Right**, as the patch option had,
  and changing the list also puts the controls back at the chosen side after you dragged them.
  ([#102](https://github.com/lavinhoque33/revanced-patches/issues/102))
* **YouTube Music – Android Auto:** Android Auto now has a **Settings** tab with the same settings as the stock
  Settings screen of the app. The stock **Settings** button is hidden, because it crashed the app when Android Auto
  refused to open it. Open a setting that is a switch to see the new value, then open the value to apply it.
* **YouTube Music – Android Auto:** The **For You** card is no longer empty while the phone is connected to Android
  Auto. The card is filled even when Assistant does not say that the phone is in a car.
* **YouTube Music – Audio/video switch:** The switch now finds the song of a music video, or the music video of a
  song, by the same artist and the same recording, and no longer takes a live recording, a remix or another song
  that only has a similar name. When several versions match, such as an official video and an official audio, or it
  is not sure which one is right, you are asked, and your choice is remembered. When there is no match, a message
  says so.
* **YouTube Music – Discord Rich Presence:** New **Discord Rich Presence** screen in the RVX settings shows the
  playing track on your Discord profile, with the artwork, the elapsed and remaining time and an optional button
  that opens the track. Log in with your Discord account from the screen, or leave the login out and the Discord app
  on the same device shows the track instead. Choose the activity name, edit the two text lines, and decide whether
  the album, the timestamps and the button show, whether the presence hides while paused and whether titles are
  cleaned of tags like "Official Video". The presence is removed when playback stops or the device goes offline, and
  comes back when the connection does. It is off by default, and nothing runs while it is off. Logging out also
  removes the authorization from your Discord account.
* **YouTube Music – Navigation bar:** New **Show Settings button** setting in **RVX → Navigation bar** adds a Settings
  button at the end of the navigation bar. Tap it to open the YouTube Music settings, or touch and hold it to open the
  RVX settings, the same as the settings shortcut next to the profile picture. Swiping between tabs skips the button.
* **YouTube Music – Navigation bar:** New **Hide toolbar Samples button** setting in **RVX → Navigation bar** hides the
  Samples button in the toolbar of artist and album pages. **Hide Samples button** still hides only the Samples button
  of the navigation bar.
* **YouTube Music – Ads:** New **Hide Premium offer in menus** setting in **RVX → Ads**, on by default, hides the
  Premium badge and the trial offer ("Try 1 month for $0") under the Download item of the menus.
* **YouTube Music – Third-party lyrics:** The **Lyrics** button and the **Lyrics** tab of the player now open for
  tracks that YouTube Music has no official lyrics for, and show the lyrics of your providers. On a version where the
  button cannot be switched on, patching shows a warning and the tab still works.
* **YouTube Music – Lyrics:** New **Show live lyrics below track title** setting, off by default, shows the line being
  sung under the song title and artist in the player. It follows the translation and romanization modes of the lyrics
  panel, opens the lyrics when tapped (through the **Lyrics** tab, or the **Lyrics** button under the player when
  there is no tab), and stays hidden while lyrics load, for tracks without synced lyrics and while the lyrics panel
  is open. It needs YouTube Music 9.00 or later.
* **YouTube Music – Crossfade:** The **Crossfade** screen has two new settings, off by default and independent of the
  track crossfade. **Fade on pause and resume** fades the volume out over the chosen time when you pause and back in
  when you resume, from 150 ms to 1 s; the player shows the pause at once and a resume during the fade climbs back
  from the current level. **Crossfade on seek** fades the old position out and the new position in when you jump to
  another point of the song, over 150 ms to 1 s; its fade-out is limited to the audio already buffered, about 0.25 s.
  Needs YouTube Music 9.00 or newer; casting, unplugged headphones and the switch between song and video are never
  faded.
  ([#119](https://github.com/lavinhoque33/revanced-patches/issues/119))

### Bug Fixes

* **YouTube Music – Lyrics:** **Show Miniplayer Lyrics** did nothing: the miniplayer kept showing the title and
  artist. It now shows the line being sung in place of the title, with the artist and song in place of the artist,
  while the track has synced lyrics.
* **YouTube – Feed, comments and player:** YouTube is testing shorter internal names for the elements of its screens
  (`lockup.e` instead of `lockup.eml`). On accounts of that test the features that find those elements stopped
  working: **Feed card layout**, hiding Shorts shelves, **Search comments**, the comments keyword filter,
  **Home channel names**, **Add to queue** on thumbnails, **Restore original titles**, the video action bar layout and
  buttons, the notification inbox grouping, post image download and live chat translation. They now find the
  elements with either name, and still ignore elements whose name only looks similar.
* **YouTube Music – Action bar, downloads and Light theme:** The same shorter element names (`list_item.e` instead of
  `list_item.eml`) no longer stop the hiding of player action buttons, the replaced Download row of the song and
  playlist menus, and the Light theme of the album, playlist and Liked music header.
* **YouTube – Ambient mode:** **Enhanced Ambient mode** no longer leaves the comment box black on a wide screen,
  such as a tablet or an unfolded phone, and no longer flashes black when a panel closes. The box at the bottom of
  the comments now shows the light like the rest of the page, and so does a panel that slides over another one.
* **YouTube – Ambient mode:** **Enhanced Ambient mode** now shows the light around the player with a theme color
  of **Dark theme** or **Light theme**, such as **Dark Blue**, **Material You** or a **Custom** color. The light
  also fades into the color of the theme, which is pure black with **Amoled Black**, and no longer into the dark
  gray of the stock theme.
* **YouTube – Video quality:** **Show advanced video quality menu** now opens the quality menu of the player that is
  open. The quality menu of a Short opened before the app, such as from a link while the app was closed, opens instead
  of doing nothing, and the menu of another player is no longer opened. The player menu closes when the list of the
  qualities opens, and the list shows the current quality and the drag handle of the other sheets.
* **YouTube – Theme:** A theme color patch option that is a reference to a color of the app, such as
  `@color/yt_black3`, no longer makes the **Precompile legacy themes (Android 8–10)** variants refer to themselves,
  which crashed the app at launch. The option now uses the color the reference stands for.
* **YouTube & YouTube Music – Spoof video streams:** The RVX settings screen is released from memory when you close
  it. It stayed in memory after it was closed because of the **PoToken provider** switch.
* **YouTube & YouTube Music – Force original audio:** The video quality is no longer limited to 480p after the app
  returns from the background while **Force original audio** is on. The limit comes from a YouTube setting that
  caps the video frame rate, and the setting is now off while this option is on. YouTube keeps it for faster
  playback, so a 60 fps video does not drop frames above 1x speed. It applies to YouTube up to 21.44 and YouTube
  Music up to 9.45, the versions that have the setting.
* **YouTube Music – Miniplayer:** On Music 8.51 and newer, **Add miniplayer next button** and **Add miniplayer
  previous button** now skip songs in Music only. They sent a media key to Android, which delivers it to the app that
  last played audio, so with another media app active the buttons skipped a song in that app instead. Music 8.50
  and older already skipped through Music itself.
* **YouTube Music – Track crossfade:** On Music 9.00 and newer, **Enable crossfade** now moves to the next song at the
  end of a track through Music itself. It sent a media key to Android, which delivers it to the app that last played
  audio, so with another media app active that app could skip a song instead of Music crossfading.
* **YouTube Music – Audio/video switch:** On Music 9.00 and newer, **Enable audio/video switch** and **Always play
  the song version** now move to the other version through Music itself. They sent a media key to Android, so with
  another media app active that app could skip a song instead of the switch happening in Music.
* **YouTube Music – Jam:** After you tap **Set up Jam Layer** and approve the pairing in Jam Layer, the Jam panel is
  still open and now shows **Start a Jam** and **Join with a code**. The panel used to close when you tapped it, so
  nothing happened after connecting.
* **YouTube – Overlay buttons:** With **Change top buttons** on and the **Rounded** or **Bold** icon type, the
  captions button above the player was drawn empty, and with **Thin** the button that minimizes the player was.
  On YouTube 20.x the app also closed when a video started playing in the feed. These buttons now keep the icon of
  the app when the icon type has none for them.
  ([#116](https://github.com/lavinhoque33/revanced-patches/issues/116))
* **YouTube – Startup:** On some phones, such as Samsung, the app could close right when it started, because the
  overlay button and Shorts icons read their settings before the app had finished starting. They now keep the icons
  of the app until the settings are available and load their style on the next use.
  ([#116](https://github.com/lavinhoque33/revanced-patches/issues/116))
* **YouTube – Description:** On YouTube 21.39 and newer, **Disable Rolling number animations** closed the app as soon
  as a screen showed a rolling number, such as a like count. It now shows the plain number instead.
  ([#116](https://github.com/lavinhoque33/revanced-patches/issues/116))
* **YouTube – Glass menus:** With **Glass menus** on, the whole **Premium-style queue** sheet is now frosted. Only its
  handle, header and bottom edge were: every row of the queue covered the glass with a solid fill. The rows now let the
  glass through, the row that is playing keeps its light highlight, and the gray text is a little brighter on the
  glass. A row you drag to reorder or swipe to remove stays solid while it moves.
  ([#89](https://github.com/lavinhoque33/revanced-patches/issues/89))
* **YouTube Music – Navigation bar:** **Restore Samples tab** is now **Restore Samples button**, and its summary says
  button too, like the other Samples options in **RVX → Navigation bar**. The setting and its saved value are
  unchanged.
  ([#102](https://github.com/lavinhoque33/revanced-patches/issues/102))
* **YouTube Music – Android Auto:** **Home** no longer shows **No items** when Android Auto connects right after the
  app starts. The second request for the tabs, which Android Auto sends at the same time, now waits for the first one
  instead of getting an empty list.
* **YouTube Music – Android Auto:** The **Settings** tab no longer turns into **No items** after you play a song from
  Android Auto. Android Auto also loads the tabs for its own suggestions, and that second load no longer replaces the
  connection that opens **Settings**.
* **YouTube Music – Android Auto:** In **Settings**, the row that changes a switch now says **Turn on** or
  **Turn off** instead of a bare **ON** or **OFF**, which looked like the current value.
* **YouTube Music – Android Auto:** **Home** and **Library** are found by their type instead of their position, so
  they are no longer missing or in the wrong layout when the tabs have another order, such as **Last played** before
  **Library**, or an upgrade or promotion tab. Requesting the same tabs again no longer resets the open folders.
* **YouTube Music – Android Auto:** Playlists you created open their songs again instead of **Songs unavailable**.
  Music read the **Suggestions** and **Related playlists** that follow the songs as more songs of the playlist, and the
  failed read dropped all of them. The songs now come only from the playlist itself, so its suggestions are no longer
  listed as its songs.
* **YouTube Music – Spoof video streams:** Playback started from Android Auto while the app is closed no longer
  shows "Could not load your selection". The generator of the PoToken stays in memory until it is ready.
* **YouTube Music – Third-party lyrics:** Words in scripts that join letters, such as Hindi and Tamil, no longer break
  in the middle of a letter group when a line wraps, the reading above a word no longer overlaps a tall character,
  the glow around a sung word is smoother, and changing the lyrics text size redraws the lines at once.
* **YouTube Music – Third-party lyrics:** The last lines can now be scrolled fully into view above the credits, and
  the lyrics no longer scroll past the end of the list.
* **YouTube Music – Third-party lyrics:** The **Test connection** button of an AI provider now shows why a test
  failed, uses the model and the headers you typed, and the Gemini preset uses a model that exists.
* **YouTube Music – Third-party lyrics:** When the translation of a line is the same language as the lyrics, the line
  is left as it is instead of failing the whole translation.
* **YouTube Music – Third-party lyrics:** Lyrics sections are no longer looked up with AI while **Show sections** is
  off.
* **YouTube Music – Third-party lyrics:** Highlighted words no longer jump back and forth after a seek, a pause or a
  slow update of the playback position, and a changed playback speed is applied right away.
* **YouTube Music – Third-party lyrics:** Japanese romaji from QQ Music that comes split into single syllables
  (`ma do ro mu`) is now joined into words (`madoromu`), and the romaji of a line no longer mixes kanji with letters.

## [1.57.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.56.0...v1.57.0) (2026-12-01)

### Features

* **YouTube – Glass menus:** New **Glass snack bars** switch in **RVX → General → Glass menus** (on by default, needs
  **Glass menus** and Android 12 or newer) frosts the snack bars, such as **Saved to Watch later**, **Saved to** a
  playlist with its **Change** and **Undo** actions, and **Saved to recent playlist**, like the glass menus. Their
  text and icons follow the theme of the app and the glass gets only as clear as the text allows, also over a bright
  video. A snack bar that opens before the screen behind it is ready shows a plain tint, never a black panel. The
  snack bars replace the fill colors from **Snack bar** settings. A restart is needed after changing it.
  ([#89](https://github.com/lavinhoque33/revanced-patches/issues/89))
* **YouTube & YouTube Music – Custom branding:** The **Splash screen icon** list now shows a preview beside every
  choice, like the **App icon** list: the splash artwork on the app's background in the current light or dark
  theme. **Same as app icon** shows the splash of the selected app icon and **Stock** shows the app's own splash
  icon. An animated splash is shown as the logo it ends with, and **Squid Game**, which ends on an empty screen,
  as its fully drawn wordmark.
  ([#100](https://github.com/lavinhoque33/revanced-patches/issues/100))
* **YouTube – Shorts:** New **Shorts ambient mode** switch in **RVX → Shorts** (off by default) fills the black bars
  above and below, or beside, a Short that does not fill the screen with a soft glow in the colors of the video, like
  the ambient mode of the regular player. It covers both a video that is smaller than the screen and a wide clip
  posted as a Short, whose black bars are part of its picture. The glow follows the video while it plays, fades in and
  out when you swipe between Shorts, stays under the buttons and panels, never covers the picture, and is not shown
  for a Short without bars. It uses more battery while a Short plays. It applies to Shorts opened after you change
  it.
  ([#112](https://github.com/lavinhoque33/revanced-patches/issues/112))
* **YouTube – Patch information:** Press and hold a row in **RVX → About → Patch information** to copy it, such as
  `RVX Patches: 1.56.0`, `YouTube: 21.45.90` or `Patched on: …`, for bug reports. Press and hold the **App info**
  or **Recorded patch inclusion** title to copy the whole section, one row per line. Android 12 and older show a
  **Copied** message, newer Android versions show their own. Tapping a row works as before.
  ([#114](https://github.com/lavinhoque33/revanced-patches/issues/114))

### Bug Fixes

* **YouTube – Seekbar:** **Hide old seekbar thumbnail border** now also hides the white border of the thumbnail
  that shows while you scrub the seekbar of a Short. It only worked in the regular player, and the border stays as
  before when the option is off or **Enable seekbar thumbnails** is off.
  ([#113](https://github.com/lavinhoque33/revanced-patches/issues/113))
* **YouTube Music – Light theme:** The Activity page, opened from the bell on Home, is now light. Its rows were drawn
  black with dark text that could not be read, and the "New" and "This week" bands were black. The rows, bands and
  text now use the Light colors. Dark and the other themes are unchanged.
  ([#109](https://github.com/lavinhoque33/revanced-patches/issues/109))
* **YouTube Music – Light theme:** The grey shadow above and below the top bar of the Library (title, icons and
  chip row) is removed in Light, as is the same shadow under other top bars. The bar still stays in place when you
  scroll, and Dark keeps its look.
  ([#109](https://github.com/lavinhoque33/revanced-patches/issues/109))

## [1.56.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.55.0...v1.56.0) (2026-12-01)

### Features

* **YouTube – Glass menus:** New **Video glass update rate** list in **RVX → General → Glass menus** sets how closely
  a menu over a playing video, such as a Short, follows it: **Real time** refreshes the frosted picture and the
  color tint as often as the phone can copy the video, which uses more battery and GPU, **Smooth** is the way it worked
  before and stays the default, **Battery saver** refreshes every few seconds, and **Static** frosts the video once,
  when the menu opens. Menus that are not over a video are not affected.
  ([#105](https://github.com/lavinhoque33/revanced-patches/issues/105))
* **YouTube & YouTube Music – Theme:** The theme pickers (**Dark theme** and **Light theme** in YouTube, **App theme**
  in YouTube Music) now show a color swatch beside every choice, so you can see the background a theme gives the
  app before you pick it. The picker's row also shows the color of the selected theme at its end. The swatches of
  the Material You themes follow your system colors, and the swatch of **Custom** follows your custom color.
  ([#108](https://github.com/lavinhoque33/revanced-patches/issues/108))
* **YouTube Music – Feed:** New **RVX → Feed** screen collects the feed hiding switches: Download button, Explore
  shelf, filter bar, grid shelves, horizontal shelves, list shelves, New button, 'New from' shelf, playlist shelves,
  Samples shelf, 'Speed dial' shelf, 'You may also like' section and 'Your downloads' shelf. Horizontal shelves,
  list shelves and the 'New from' shelf are new switches, off by default. The other switches moved from General
  and keep their saved values. 'Speed dial' needs Music 8.12 or newer and 'You may also like' needs 9.00 or newer.
  ([#110](https://github.com/lavinhoque33/revanced-patches/issues/110))
* **YouTube & YouTube Music – Navigation bar:** Swipe left or right to move between visible tabs without tapping
  the navigation bar. Horizontal shelves keep their own scrolling gestures (upstream anddea/revanced-patches).
  ([#86](https://github.com/lavinhoque33/revanced-patches/issues/86))
* **YouTube – Notifications:** **Ungroup notifications** shows grouped channel uploads as separate rows in the
  in-app inbox, keeping each video's playback and unread indicator (upstream anddea/revanced-patches).
* **YouTube – Player:** **Video action bar layout** keeps the fork's existing choices. **Enhanced Ambient mode**
  now has light strength, smoothing and blur controls. The seekbar still supports a custom image or GIF thumb
  (upstream anddea/revanced-patches).
* **YouTube – Settings:** **Hide status bar** keeps its saved value and gains a layout correction toggle.
  Comments carousel filters still support partial or exact title matching, and Gemini keeps its model fallback
  list and optional Google Search grounding (upstream anddea/revanced-patches).
* **YouTube – DeArrow:** Clean up unformatted titles and optionally vote on community titles and thumbnails
  (upstream anddea/revanced-patches).
* **YouTube Music – Lyrics:** Search for lyrics from device files and adjust synchronized lyrics timing. See
  available lyric credits and dictionary licenses (upstream anddea/revanced-patches).
* **YouTube – Startup:** Avoid a blank screen or freeze when patch settings are initialized concurrently at
  launch (upstream anddea/revanced-patches).
* **YouTube & YouTube Music – Translations:** Updated matching settings translations without replacing
  wording for fork-only features (upstream anddea/revanced-patches).
* **YouTube Music – Downloads:** The progress notification of a Stream playlist or album download now has a **Pause**
  button. Pausing stops the transfer and keeps the songs already saved. The notification then shows **Resume**, which
  works while Music is running; the **Resume** row of the playlist works at any time and also clears the pause. A
  paused download is not resumed automatically, not even after you restart Music, until you resume it. Removing
  the download or deleting all downloads forgets the pause. Both notifications stay separate cards, so Android does
  not fold them into a "YT Music" group where the buttons are hidden.
  ([#111](https://github.com/lavinhoque33/revanced-patches/pull/111))

### Bug Fixes

* **YouTube Music – Downloads:** The green check of a Stream-downloaded playlist now also shows on it in the regular
  **Library**, in its list and its grid view, and with the **Playlists** chip, not only with the **Downloads** chip.
  It sits at the end of the row, or on the corner of the cover in the grid. A playlist you saved as device files, a
  playlist that is only partly downloaded, an album and **No Playlist** get no check there, as in **Downloads**.
  Other pages, such as Home and Search, do not show it.
* **YouTube – Seekbar:** **Thumb image** opens the image and GIF picker directly. Use **Reset seekbar thumb** to
  restore the default thumb.
  ([#86](https://github.com/lavinhoque33/revanced-patches/issues/86))
* **YouTube Music – Downloads:** Downloading the generated **Replay Mix** no longer stops with "A playlist track has
  no video id" or "Music did not return a complete playlist shelf". A row without a song keeps its place, so the
  songs after it are still downloaded and keep their numbers, and a Replay Mix keeps the songs it found when its
  last page comes back empty. An album still stops on a row without a song. The downloaded Replay Mix also keeps
  its page when you open it offline.
  ([#111](https://github.com/lavinhoque33/revanced-patches/pull/111))
* **YouTube & YouTube Music – Custom branding:** The **Reseam** launcher icon is smaller, like the original Reseam
  icon: its mark was drawn across the whole icon and was cut off at the edges by the launcher's icon shape. It now
  sits inside the shape, in the colored and the themed (monochrome) icon alike.
  ([#77](https://github.com/lavinhoque33/revanced-patches/issues/77))
* **YouTube Music – Light theme:** The Explore pages **New releases**, **Charts** and **Moods & genres** now have a
  light header with a dark title, instead of a black header with a title you could not read.
  ([#109](https://github.com/lavinhoque33/revanced-patches/issues/109))
* **YouTube Music – Light theme:** The chip row of **Liked music**, **Mixed for you** and other playlists (Party,
  Pump-up and so on) now sits on the light page color with readable chips, instead of on a black band. The row stays
  light when it is pinned under the toolbar after you scroll.
  ([#109](https://github.com/lavinhoque33/revanced-patches/issues/109))
* **YouTube Music – Light theme:** On the dark **New from** cards of the Home feed, the title and the play button are
  now white instead of dark gray on dark gray.
  ([#109](https://github.com/lavinhoque33/revanced-patches/issues/109))
* **YouTube Music – Light theme:** The country selector on **Charts** and the sort button in the Library are now dark
  on a light pill, instead of white on white. When the pill shows a round button behind its arrow, that button is
  light too, instead of a dark disc with an invisible arrow.
  ([#109](https://github.com/lavinhoque33/revanced-patches/issues/109))
* **YouTube Music – Light theme:** On the **Your daily discover** cards of the Home feed, the song title and the
  artist line are now light over the dark artwork instead of dark gray.
  ([#109](https://github.com/lavinhoque33/revanced-patches/issues/109))
* **YouTube Music – Light theme:** The dark header of Liked music, playlists and albums now fades into the light
  page, including the strip under the buttons, instead of ending in a hard black edge.
  ([#109](https://github.com/lavinhoque33/revanced-patches/issues/109))
* **YouTube Music – Light theme:** The track list of an album or EP now sits on the light page color instead of on
  black, and the track numbers are dark instead of white on white.
  ([#109](https://github.com/lavinhoque33/revanced-patches/issues/109))
* **YouTube Music – Light theme:** The sheet that opens from the country selector on **Charts** is now light with
  dark text, a dark close button and visible dividers, instead of an unreadable dark sheet.
  ([#109](https://github.com/lavinhoque33/revanced-patches/issues/109))
* **YouTube – Glass menus:** With **Glass menus** on, the menu text now stays readable when only part of the video
  behind the menu is bright, such as a sky above a dark landscape: the glass darkens for the brightest part of the
  picture, not only for its average. The title of the RVX quality list (**Quality for current video • 1440p60**) also
  uses a lighter gray on the glass, so the quality is no longer dark gray on glass.
  ([#89](https://github.com/lavinhoque33/revanced-patches/issues/89))
* **YouTube – Glass menus:** With **Glass menus** on, the rows of the full screen playback speed list no longer show
  as black rounded shapes on the glass, and the footer of the quality list ("This selection only applies to the
  current video…") is no longer black, neither as it scrolls into view nor once you have scrolled to it.
  ([#89](https://github.com/lavinhoque33/revanced-patches/issues/89))
* **YouTube – Glass menus:** With **Glass menus** on, the fullscreen gear menu and other menus that grow a little
  as they open no longer flash a black strip along their bottom edge.
  ([#89](https://github.com/lavinhoque33/revanced-patches/issues/89))

## [1.55.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.54.0...v1.55.0) (2026-11-30)

### Features

* **YouTube – Offline player:** The swipe controls for brightness and volume (and the other assigned swipe zones)
  now also work in portrait, not only in landscape, so downloaded vertical videos and Shorts can use them too.
  A long press on the speed button resets the playback speed, like the speed button of the player: to the
  remembered speed when **Remember playback speed changes** is on and another speed is playing, otherwise to
  normal speed. A long press on the aspect ratio button switches back to **Fit**. A tap on the time to the left of
  the seekbar shows the time left with a minus sign, such as -1:23; a second tap shows the elapsed time again.
  ([#103](https://github.com/lavinhoque33/revanced-patches/issues/103))
* **YouTube – Glass menus:** With **Glass menus** on, the menus that open over a Short or any other video now frost
  the video itself and tint the glass with the video's colors, instead of showing a mostly black panel. The
  frosted picture and the tint follow the video while the menu is open and change smoothly, the tint stays dark
  and the menu's text stays readable over bright scenes. The new **Video color tint** switch in
  **RVX → General → Glass menus** (on by default) turns the colors off and keeps the plain dark glass over the
  frosted video. Turned off, or where blur is unavailable, the menus stay stock.
  ([#105](https://github.com/lavinhoque33/revanced-patches/issues/105))
* **YouTube – Downloads:** The built-in downloader's picker now has an **Audio language** row for videos with
  several audio languages: the chosen language is saved with the video, or as the audio-only file. The picker names
  the container and audio of every quality (for example **H.264 · MP4 with AAC audio**). **Include voice-over
  translation** also saves the Yandex translation as an MP3 next to the audio files, while **Voice-over translation**
  is on. Turning off the new **Include video ID in file names** setting in **Download options** leaves
  **[videoId]** out of video, audio, thumbnail and subtitle names; a number is added when a name is already taken.
  **Include subtitles** uses YouTube's closed captions icon.
  ([#103](https://github.com/lavinhoque33/revanced-patches/issues/103))
* **YouTube – Shorts icon style:** **Shorts icon style** in the app settings now also offers the styles of the
  removed **Custom Shorts action buttons** patch: Original, Cairo, Outline, Outline circle, Round and YouTube outline.
  The patch needs no option for them any more, and changing the style needs an app restart.
  ([#106](https://github.com/lavinhoque33/revanced-patches/issues/106))
* **YouTube – Overlay buttons:** The overlay button **icon type** (Bold, Rounded, Thin), the **bottom margin**, the
  **wider between-buttons space** and **change top buttons** are now settings of the app in the **Overlay buttons**
  section, and no longer options of the patch. The defaults are unchanged. **Change top buttons** and **Bottom
  margin** only show with the old player button style: the new player draws its own top icons and has no space
  to change, so they did nothing there.
  ([#106](https://github.com/lavinhoque33/revanced-patches/issues/106))
* **YouTube – Visual preferences icons:** The **RVX settings menu icon**, **Apply to all settings** and the
  **Settings icon style** (Regular, Bold, Bold stock size, YouTube) are now settings of the app, in the theme
  settings next to the app name, and no longer options of the patch. The defaults are unchanged.
  ([#106](https://github.com/lavinhoque33/revanced-patches/issues/106))
* **YouTube – Settings:** The name of the RVX entry in the settings of the app is changed only in the app settings,
  in the theme settings. The patch option for the name was removed.
  ([#106](https://github.com/lavinhoque33/revanced-patches/issues/106))
* **YouTube & YouTube Music – Downloads:** **YTindir**, a YTDLnis fork, is now in the list of external downloaders
  next to YTDLnis. In YouTube it can be picked for videos, for long presses on the download button and for
  playlists; if it is not installed, the prompt opens its download page.
  ([#103](https://github.com/lavinhoque33/revanced-patches/issues/103))
* **YouTube Music – Navigation bar:** **Restore Samples tab** in **RVX → Navigation bar** now also works on
  YouTube Music 8.12, 8.28 and 8.30. As on 9.15 and newer, it adds the Samples tab back between Home and Explore
  and opens the global Samples feed. YouTube Music 6.20 has no Samples feed and still skips it.
  ([#102](https://github.com/lavinhoque33/revanced-patches/issues/102))

### Bug Fixes

* **YouTube Music – Settings shortcut:** The gear of **Show settings shortcut** now has the same weight as the
  bell and Search icons next to it. On YouTube Music 9.15 it was drawn thinner than the other toolbar icons. It
  follows the icon style the app uses, so it stays in step when YouTube changes that style. The **Bold** icon
  style of the patch still draws the thick gear.
  ([#102](https://github.com/lavinhoque33/revanced-patches/issues/102))
* **YouTube – Glass menus:** With **Glass menus** on, the **Listen while on-the-go with Premium** card that the
  player's gear menu opens in fullscreen now stays frosted over the video, like the player's other menus. It used to
  frost while loading and then turn into an opaque black card when its content arrived. Turned off, or where blur is
  unavailable, the card stays stock.
  ([#89](https://github.com/lavinhoque33/revanced-patches/issues/89))
* **YouTube – Glass menus:** With **Glass menus** on, the menu of a video in the Home feed (and the other menus
  that pop up next to a button) no longer flickers when it opens. It used to show a clear, unblurred panel for a few
  frames before the blur came in, and when the menu gained a row while it opened, such as **Play in Ghost mode**,
  the blur dropped out and came in a second time. The menu now appears together with its blur, and the blur stays
  while the menu changes size. Turned off, or where blur is unavailable, the menus stay stock.
  ([#89](https://github.com/lavinhoque33/revanced-patches/issues/89))
* **YouTube Music – Navigation bar:** **Replace Samples button** and **Replace Upgrade button** change only the
  tab of the navigation bar to Search and Settings. Artist pages no longer show two Search icons: the Samples
  button there keeps its own Samples icon, and every other place that shows a Samples or Upgrade icon is stock.
  ([#102](https://github.com/lavinhoque33/revanced-patches/issues/102))

## [1.54.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.53.0...v1.54.0) (2026-11-29)

### Features

* **YouTube – Toolbar:** New **Toolbar button order** in **RVX → General → Toolbar** arranges the top toolbar buttons
  by dragging, RVX's own included: **Ghost mode**, the **Settings** button, **Downloads** and a restored
  **Notifications** bell, next to YouTube's Cast, Messages, Create, Notifications and Search. One saved order
  is applied after every button is added or hidden, so it also holds after switching tabs, rotating or opening
  and closing search. **Reset** restores the default order, which is also what you get until you save a change.
  Hidden buttons are listed dimmed and stay hidden, and a button that is not on the current page leaves no gap.
  A saved order replaces **Toolbar Settings button index**. The Companion button keeps its place.
  Available on 20.05.46, 21.13.164, 21.39.525 and 21.45.90.
  ([#107](https://github.com/lavinhoque33/revanced-patches/issues/107))
* **YouTube & YouTube Music – Custom branding:** New **Splash screen icon**, next to **App icon**, chooses the
  splash independently of the launcher icon. **Same as app icon** (the default) keeps today's behavior.
  **Stock** shows the app's own splash and animation, so a custom launcher icon no longer replaces it. Every icon
  pack kept by the patch that has its own splash art can be chosen as well. Changing it asks for a restart.
  On Android 12 and later the system splash is fixed by the launcher entry and a theme saved for the next
  start, so it changes after that restart. With the stock launcher icon and a custom splash, Android 11 and
  lower briefly show the stock starting window first. ReVanced and Reseam keep the official splash and are
  not listed separately.
  ([#100](https://github.com/lavinhoque33/revanced-patches/issues/100))
* **YouTube Music – Navigation bar:** New **Restore Samples tab** setting in **RVX → Navigation bar** adds the
  Samples tab back between Home and Explore after YouTube Music removed it from the bar. Tapping it opens the
  global Samples feed, not the preview of a song, album or playlist. It is not added twice when the app still shows
  the tab, and it stays off while **Hide Samples button** is on or the device is offline. Available on
  YouTube Music 9.15 and newer; older versions skip it.
  ([#102](https://github.com/lavinhoque33/revanced-patches/issues/102))

### Bug Fixes

* **YouTube – Video quality:** With a fixed default video quality, a preset picked in YouTube's own quality
  menu (**Auto**, **Higher picture quality** or **Data saver**) is no longer replaced by the default quality.
  YouTube chooses the resolution for the preset, as it does without RVX, so **Data saver** may keep a high
  resolution on a fast connection. The pick counts for the current video only; the next video starts at the
  default quality again. With **Remember video quality changes** on, **Auto** becomes the saved default like it
  does in the quality list; **Higher picture quality** and **Data saver** have no resolution to save and keep your
  saved default. Resolutions picked in **Advanced** and in the timestamp quality menu are unchanged.
  ([#101](https://github.com/lavinhoque33/revanced-patches/issues/101))
* **YouTube – Glass menus:** With **Glass menus** on, the player's submenus now frost the video behind them in
  fullscreen: the **Quality**, **Playback speed** and **Captions** lists opened from the playback gear, the video
  quality menu opened from a timestamp or the quality button, and the custom playback speed menus, including the
  one without a theme. They were left as opaque black panels, unlike the gear menu. While the backdrop is still
  being captured, a menu now shows its translucent glass tint instead of an opaque black panel. When a menu's
  window regains focus, it keeps the previous frosted frame until the new one is ready. Turned off, or where blur
  is unavailable, the menus stay stock.
  ([#89](https://github.com/lavinhoque33/revanced-patches/issues/89))
* **YouTube & YouTube Music – Glass menus:** With **Glass menus** on, the song menu in lists, the Now Playing menu and
  the album menu in YouTube Music no longer open as an opaque black panel for a moment before the frost appears,
  including the first time each of them opens after the app starts. The glass fits the menu's panel from the very
  first frame, and the stock panel fill is hidden before it is ever drawn.
  ([#89](https://github.com/lavinhoque33/revanced-patches/issues/89))

## [1.53.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.52.0...v1.53.0) (2026-11-29)

### Features

* **YouTube – Account switcher:** Enable **Account switcher shortcut** in **RVX → General → Navigation bar**.
  On YouTube 21.39.525 and 21.45.90, holding **You** opens YouTube's account picker. Tapping **You** opens the tab.
* **YouTube – Ghost mode:** Watch without sending YouTube's playback history updates while staying signed in.
  Enable it in **RVX → General → Ghost mode**. Use the toolbar or player controls for a session, the video
  menu or playback gear for one video, or the channel toolbar to set a rule for that channel.
  On-device history and account-header removal are opt-in. Ghost mode does not erase existing history
  or hide all activity from YouTube.
  Available on 21.13.164, 21.39.525, and 21.45.90. The patch is unavailable on 20.05.46.
* **YouTube Music – Light theme:** Choose **Light** in **RVX → General → App theme**, then restart.
  Available on supported Music versions from 8.12 onward. Now Playing uses a pale gradient based on
  the current cover without tinting artwork or video. The default and existing dark presets are unchanged.
* **YouTube & YouTube Music – Custom branding:** **Reseam** adds a themed launcher icon, a mark beside the
  native header, and a media notification icon. Turn on **Use icon in RVX settings** for the matching
  Settings glyph. Stock remains the startup default, and Reseam keeps the official splash.
* **YouTube Music – Downloads:** New **Video download quality** in **RVX → Miscellaneous → Downloads**, next to
  **Audio download quality** (the old **Download quality**). It sets the picture quality of the videos saved with
  playlist and album downloads in **Stream download** mode: Low (144p), Medium (360p), Medium high (480p),
  High (720p) or Full HD (1080p). The default stays Medium (360p), so the picture stays 360p until you pick more.
  The quality is an upper limit: each video is saved at the highest picture it offers at or below it, in a format
  your device can play smoothly, and in the smallest file when several fit. A video can also be saved in a
  smaller VP9 or AV1 file on devices that decode it in hardware. Higher qualities use much more storage, and the
  video is skipped for a song when it does not fit in the free space. Saved downloads are never changed, even
  when you change the quality: remove the download and download it again to save the video at the new quality.
* **YouTube & YouTube Music – Dialog buttons:** The buttons in RVX's own settings prompts and dialogs, such as
  **Restart**, **OK**, **Cancel**, **Reset**, the Settings import and export prompts and the
  Music **Export device files** prompts, now shrink slightly while you hold them and spring back when you
  let go, as in Morphe. It is always on and has no setting. The effect is skipped while Android's animations
  are off (animator duration scale 0 or Battery Saver), and the tap itself is never delayed.
  YouTube's and YouTube Music's own dialogs are unchanged. Refs #98.

### Bug Fixes

* **YouTube – Glass menus:** The RVX quality shortcut now frosts in portrait and landscape, as does the main
  Gear menu in landscape fullscreen. Opening frosted menus no longer moves the playing picture.
  The menu uses a snapshot for its backdrop instead of redrawing the live video surface.
* **YouTube – Feed video actions:** The Watch later clock now stays inside the thumbnail and lines up
  with the like-count and duration badges in both Cards layouts, including after scrolling.
* **YouTube – Home toolbar:** Restored access to the native Notifications inbox when Home omits the bell
  and Notifications is not shown in the bottom bar. Available on supported 21.x versions; **Hide Notifications
  button** still applies. Select **Create** or **Notifications** in **Navigation bar items** to swap the bottom slot.
* **YouTube – Video quality:** With a fixed default video quality and **Remember video quality changes** off,
  the first quality picked in the timestamp quality menu now plays at once, instead of only after using the
  Gear menu. The same applies to the Shorts quality menu when it uses the RVX style. The pick counts for the
  current video only; the next video starts at the default quality again. Refs #101.
* **YouTube Music – Light theme:** Fixed contrast in the RVX Settings icon, Home and Now Playing menus,
  native Share actions, Comments footer and editor, and Speed Dial titles. Solid menus use a white
  background. The enhanced Lyrics title bar now matches the white sheet when it first opens.
* **YouTube Music – Light theme:** Fixed contrast on expanded and collapsed playlist and album headers,
  the offline Library chips, message and category icons, offline Now Playing rating buttons, and **Up Next**
  track titles. The Up Next sheet retains its dark background and current-track highlight.
* **YouTube Music – Light theme (#90):** Swiping up the player or opening **Lyrics** raises the dark artwork
  backdrop behind the song title, artist, seekbar and times, and the Previous, Next, Shuffle and Repeat buttons.
  They now turn white there and go back to dark on the pale page. Needs Music 9.15 or newer; 8.x keeps the
  earlier colors. Home collection cards such as **Fresh finds, old favorites** and **Mixed for you** now show
  readable song titles and a light **Play** button. The **Listen together** Jam row uses dark text on the pale
  page and light text on the dark one.
* **YouTube Music – Downloads:** With Stream downloads, the regular **Library** shows downloaded albums and
  playlists offline alongside any cached recent activity, without selecting **Downloads**. After a restart,
  including when Android closed the app in the background, **Library** opens unfiltered instead of on
  **Downloads**. Known limitation: clearing the **Downloads** chip offline hides the downloaded albums and
  playlists, or leaves Library empty on 9.40, until you reopen the app.
* **YouTube Music – Downloads:** Opening a stream-downloaded playlist from **Library → Downloads** shows
  the current playlist when you are connected. Offline, the saved playlist opens at once in Music's native
  detail view, without starting playback. Tracks keep their saved order and show available local artwork.
  Offline **Shuffle → Play** shuffles Up Next and keeps Shuffle on when you skip to the next track.
* **YouTube Music – Downloads:** A stream-downloaded album opened from **Library → Downloads** now shows the
  album's own page, with its header, **Play** and download state, instead of a bare list of songs. This works on
  every supported Music version. If the page cannot be found within a few seconds, the saved album opens instead.
  Offline, the saved album page opens at once and **Play** plays the local copies.
* **YouTube Music – Downloads:** When a song plays from saved audio and its online response has no compatible
  video stream, the **Video** pill stays dim. Tapping it does not interrupt playback or change the playback position.
* **YouTube Music – Downloads:** A stream-downloaded playlist now shows the green check on its own row
  in **Library → Downloads**, not only on its songs. Offline, **Add to queue** and **Play next** work
  from a downloaded song's menu, and the Now Playing menu also lists **Play next**, **Add to queue**,
  **Share** and **Remove download** for a downloaded song. Selecting a song in Up Next keeps the queue
  you built, including a song added more than once. **Start mix**, **Go to artist**,
  **Save to playlist**, liking and **Pin to Speed dial** still need a connection.
* **YouTube Music – Downloads:** Downloaded playlists and albums open faster. Their saved details, track
  order and download checks stay up to date with the online playlist. Removing an unfinished playlist download
  cancels it and stops it from resuming; a download interrupted when the app closes still resumes by itself the
  next time you open the app. **Delete all** also cancels pending downloads, and the **Downloads** chip
  follows the download mode without removing any downloads.
  Removing a device-file download leaves a separately saved audio stream of the same song playable.
* **YouTube Music – Downloads:** A downloaded playlist starts from the playlist you tapped, even after
  another online queue played. Up Next edits and Shuffle are kept when playback switches to the downloaded
  copies. Even when Android reports a connection, **Play** and album **Shuffle** can start from saved
  copies if YouTube Music stops responding. Unsaved tracks still show the normal network error, and
  playback already using a saved copy keeps playing when the connection returns. Lyrics for the playing song
  then load once, also if you open the player later. Downloaded albums and playlists also show in **Library**
  while YouTube Music cannot be reached. Offline, **Added to queue** and **Play next** messages appear only
  after the queue has changed.
* **YouTube Music – Downloads:** A downloaded music video stays linked to its song when the same video is
  saved in another playlist, and the downloaded audio plays if the video copy is damaged. Switching between
  Song and Video and seeking stay on the local copy when a late network response arrives. **Video** now shows
  the saved music video instead of a black screen, also when playback started from an album's **Play** button
  or with the player minimized. Saved artwork shows offline without replacing online covers.
* **YouTube Music – Downloads:** On a downloaded album, the song that is playing keeps its green check at the
  right end of its row, and the check follows playback from song to song, instead of disappearing while Music
  shows its playing indicator in place of the track number. A music video you added to a playlist yourself is
  now saved with its picture when a 360p video stream is available, so **Video** plays it offline. Songs
  whose "video" is only cover art stay audio-only, and the downloaded audio plays when a video cannot be saved.
* **YouTube Music – Downloads:** On a playlist or album page, the Download button of a stream download that is
  running, was interrupted or lost a song now shows a remove icon instead of the plain download arrow, because
  tapping it removes the download. **Resume** stays under the header, and the green check is shown only for a
  fully downloaded playlist or album.
* **YouTube Music – Downloads:** **Delete all** under **RVX → Miscellaneous → Downloads → Stream downloads**
  now also works while a stream download is running or waiting to resume before its first song is saved. It asks
  **Cancel pending stream downloads?** instead of saying that nothing is saved.
* **YouTube Music – Downloads:** **Delete all** and removing a playlist now stop a running stream download at
  once: it makes no further request for streams, video pairing or backfill and saves nothing more after the
  deletion, so nothing is left to resume.
* **YouTube Music – Downloads:** Download messages say "1 video", "1 track", "1 song", "1 stream download" and
  "1 downloaded playlist or album" instead of "1 videos", "1 tracks" and so on. This covers the **Delete all**
  question, summary and confirmation, the "Stream downloads saved" and "Playlist ready" messages after a
  download, the videos-not-saved note, the removal messages and the **Open stream downloads** summary.
* **YouTube Music – Android Auto:** Fully downloaded playlists open their song lists without waiting for the
  network, and playlists saved as device files have **Play all**.
* **YouTube Music – Smart Shuffle:** With Smart Shuffle on, a suggested song no longer shows up a second time,
  without its sparkle, near the end of Up Next after you add a song or more of Up Next loads.
  A network handover no longer cancels pending suggestions just because the previous network disconnects.
  Reconnecting also preserves suggestions whose offline removal has not run yet.
  Available on Music 9.15.51, 9.40.51 and 9.45.51.
* **YouTube Music – Add to queue:** A song you add to the queue while a playlist is playing now appears in
  Up Next at once, instead of after the rest of the playlist has loaded, or not at all when the playlist
  does not contain it. While connected, it moves once behind the next batch of songs that loads and then
  keeps its place as more loads and when you turn Shuffle on or off, until you move, remove or play it.
  Available on Music 8.12.54, 8.28.54, 8.30.54, 9.15.51, 9.40.51 and 9.45.51.
* **YouTube – Get Premium button:** **Hide 'Get Premium' button** moved from **RVX → Player → Channel bar** to
  **RVX → Feed → Channel page**, beside the other page header buttons, and now says what it does. Turn it on to
  remove **Get Premium** from the header of the **You** tab, so **View channel** takes the full width. It is the
  same setting as before, so a saved choice carries over, and nothing else in the header changes.
  The filter now also recognizes the newer **You** header of YouTube 21.45 (the Accounts chip with the
  **View channel** and **Get Premium** buttons side by side), which it did not find before
  ([#99](https://github.com/lavinhoque33/revanced-patches/issues/99)).
* **YouTube – Hide Shorts shelf:** In the feeds where Shorts are hidden, a feed card that stands alone is now
  also hidden when its own thumbnail is one that only Shorts use, not only when the card is labeled a Short.
  Ordinary videos, playlists, the cards inside other shelves and the feeds that keep their Shorts are unchanged
  ([#95](https://github.com/lavinhoque33/revanced-patches/issues/95)).
* **YouTube Music – Miniplayer:** When the app opens after Android closed it and cannot get the last queue from
  the server (no connection yet at launch, a failed request, or an empty answer), the miniplayer no longer shows
  an empty player with no title, artwork or controls, a Replay button, and Play that does nothing for the rest
  of the session. The app now restores the last queue saved on the device, paused on the track that played last.
  With nothing saved, it opens without a miniplayer
  ([#104](https://github.com/lavinhoque33/revanced-patches/issues/104)).
  Available on Music 8.28.54, 8.30.54, 9.15.51, 9.40.51 and 9.45.51; older versions have no such restore.

## [1.52.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.51.0...v1.52.0) (2026-11-25)

### Bug Fixes

* **YouTube – Seekbar:** In Dark theme, the custom gradient ends at its accent color when portrait player
  controls fade. The thumb still appears when the controls are shown. On 20.05.46, the Minimal and Tablet
  miniplayers also show how much of the video has buffered.
* **YouTube – Home feed:** **Show channel names on Home** keeps showing available channel names after
  searching, returning to Home, and refreshing the feed. Search results keep their original bylines.
* **YouTube – Home feed:** The Shorts and community post filters now also hide standalone Shorts and
  multi-image posts that YouTube shows as full-width cards. Regular videos and unrelated carousels
  stay visible.
* **YouTube – Downloads:** Fixed long seeks in YouTube’s watch player for saved videos larger than 2 GiB.
  The built-in player and YouTube’s watch player support custom speeds such as 0.05× and 2.75× without
  changing audio pitch. In the built-in player, changing speed while paused keeps playback paused.
* **YouTube & YouTube Music – Glass menus:** Prepare the frosted panel and its dimming before the first draw
  where supported, and refresh the blur when returning from Recents. Unsupported surfaces keep their stock style.
* **YouTube – Settings:** Restoring the old YouTube settings screen no longer hides the player’s timestamp
  or appended video quality when **Hide Fullscreen button** is on. The separate timestamp settings still apply.
* **YouTube & YouTube Music – RVX settings:** Fixed stray indentation and line breaks in 11 preference
  summaries, so their text wraps under the titles without changing the icons.

### Features

* **YouTube – Downloads:** Swipe up in the built-in player to enter fullscreen or down to leave it.
  Assigned volume and brightness zones keep their existing gestures.
* **YouTube – Downloads:** Pause and resume active RVX downloads from the Downloads screen or its
  notification. If the connection drops, the download keeps its partial data and resumes when it
  reconnects without restarting the file. Downloads you paused stay paused until you resume them.
  Resume works while YouTube is running; it does not survive a force-stop.
* **Patch Managers:** The RVX repository URL supports switching between stable and prerelease bundles
  in Morphe Manager, and the same URL works in UP Manager. The separate JSON links still work.
  The feeds now update automatically when new patch bundles are published.

## [1.51.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.50.0...v1.51.0) (2026-11-24)

### Features

* **YouTube – Swipe controls:** **Swipe overlay foreground color** sets the color of the text and icon
  independently of the background and progress bar. The default is white.
* **YouTube – Ungroup notifications:** **RVX → Feed → Ungroup notifications** shows grouped channel uploads
  as individual rows in the Notifications tab. Each video keeps its own actions and unread dot. Off by default.
  Pages with no standalone notification to use as a row template stay grouped.

### Bug Fixes

* **YouTube – Swipe controls:** The overlay no longer shifts or changes size as the percentage gains a digit.
* **YouTube – Feed card layout:** **Cards** now hides the like, comment and save buttons on native Home video
  cards; **Cards with like, comment and save buttons** keeps them. The thumbnail and details share the same
  rounded card and side insets, and consecutive cards no longer have an extra gap.
* **YouTube Music – Third-party lyrics:** Translated lines now brighten when their own line is sung.
  Upcoming translations no longer outshine the active line during a repeated chorus.
* **YouTube – Add to queue:** The thumbnail button now uses the RVX queue icon in the upper-left corner,
  including on Classic feed cards. Tapping it starts the selected video if the player is closed; otherwise
  it adds the video to the queue without interrupting playback.

## [1.50.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.49.0...v1.50.0) (2026-11-24)

### Features

* **YouTube & YouTube Music – Glass menus:** On Android 12 or newer, **General → Glass menus** lets you frost
  supported menus and adjust the blur, panel opacity and background dimming. Menus keep their original
  background when system blur is unavailable or Battery Saver is on. Glass menus are off by default and
  independent of the glass navigation bar and miniplayer.
* **YouTube – Seekbar:** **Hide old seekbar thumbnail border** removes the white frame around the old-style
  seek preview. The image keeps its size, position and rounded corners. The option is off by default.
* **YouTube & YouTube Music – Custom branding:** Patch options choose which icon packs are bundled. Only the
  selected packs appear in the launcher aliases and the in-app **App icon** picker. The startup icon is always
  kept. All packs stay included by default.
* **YouTube & YouTube Music – Custom branding:** Add the legacy **ReVanced** and **Reseam** icon packs. They change
  the launcher icon only; the app header and splash screen stay stock.
* **YouTube – Downloads:** The built-in offline player now follows the RVX player settings, so downloaded
  videos keep them without an internet connection. These cover custom playback speeds, default speed,
  remembering the last speed, the speed menu style with its 0.05× slider, separate forward and backward
  double-tap seek lengths, swipe controls, opening in fullscreen, player overlay opacity and seekbar colors.
  **Always repeat** applies too, and with **Show always repeat button** on, the built-in player has the same
  repeat button (long-press pauses after each repeat).

### Bug Fixes

* **YouTube – Home feed:** **Show channel names on Home** now also works when **Feed card layout** is **Classic**.
  Cards whose data names the channel show that name instead of the handle.
* **YouTube – Downloads:** If YouTube can't be reached, for example on Wi-Fi without working internet or when
  the app's network access is blocked, downloads open in the built-in player instead of a page that can't load.
* **YouTube Music – Third-party lyrics:** Repeated lines now highlight one at a time as each line's timestamp
  arrives, rather than all at once. This works with and without word sync and separate background vocals.

## [1.49.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.48.0...v1.49.0) (2026-11-23)

This stable release also includes A–B repeat, the original audio stream preference and the Player settings
alignment fixes from [1.49.0-dev.1](#1490-dev1-2026-11-23).

### Features

* **YouTube – Home feed:** **Show channel names on Home** replaces a handle with the channel’s display name
  when the card itself identifies the channel. Unresolved names keep their handles; no lookup request is sent.
* **YouTube – Add to queue:** On supported 21.x versions, **Show Add to queue on thumbnails** adds a shortcut
  to eligible video thumbnails when a queue is available. Tapping it adds that video without starting playback.
* **YouTube – Video quality button:** The button shows the resolution currently playing, as a label such as **FHD**
  or an exact value such as **1080**. When the button is available, the timestamp no longer duplicates its quality
  label or picker. Turning the button off restores the timestamp behavior you selected.
* **YouTube – Swipe controls:** Choose separate overlay styles for the side and top/bottom edges, including
  a full horizontal overlay in the center. Set the background color separately from opacity. Portrait swipes
  are optional and limited to the watch player. Supported swipe icons follow the selected player icon style.
* **YouTube – Toolbar:** Turn off **Hide Cast button** to restore the toolbar entry on supported 21.x versions.
  On 21.39.525 and 21.45.90, **Hide Companion button** controls the separate Companion action.
* **YouTube – Miniplayer:** **Hide overlay buttons** now applies to the **Default** miniplayer as well.
  Swipe down on the miniplayer to dismiss it. Default keeps its native buttons when touch exploration is active.

### Bug Fixes

* **YouTube – Swipe controls:** A touch starting on the seekbar stays with YouTube’s native scrubber
  rather than activating a swipe shortcut during precise seeking.
* **YouTube – Return YouTube Dislike:** Keep the Morphe-style dislike count drawn while the same video’s
  action row updates, including when tapping Play/Pause or Like.
* **YouTube – Seekbar:** Preserve the custom primary-to-accent gradient on the played segment in dark
  portrait mode after the controls fade. The gray buffered segment is separate.

## [1.49.0-dev.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.48.0...v1.49.0-dev.1) (2026-11-23)

### Features

* **YouTube Music – A–B repeat:** Enable **RVX → Player → A–B repeat** to repeat a section of the current
  track. In Now Playing, tap **Set A**, then **Set B** at a later position. Tap **Clear** to resume normal
  playback. Pausing and using the seekbar still work; changing tracks clears the markers.
* **YouTube Music – Audio:** **Prefer original audio stream** selects a non-DRC version when one is available
  for the same audio track. **Disable loudness normalization** controls playback gain separately and retains
  the previous setting. Neither setting replaces an existing stream download.

### Bug Fixes

* **YouTube Music – Settings:** **Add to queue in tap order** and **Playback source inspector** now use the same
  icon column and text alignment as the other Player settings. Parent-only icon mode still hides leaf icons.

## [1.48.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.47.1...v1.48.0) (2026-11-23)

### Features

* **YouTube Music – Queue:** On 9.15.51, 9.40.51 and 9.45.51, enable **RVX → Player → Add to queue in tap order**
  to hear songs you add from their menus before the original Up next list resumes. Add the same song twice to hear
  it twice. **Play next** still jumps the line. Shuffled, Cast and Jam queues keep their normal behavior.
* **YouTube Music – Player:** **RVX → Player → Playback source inspector** shows the audio and video formats
  Music selected (itags). It reports the source separately: a confirmed RVX file read distinguishes a saved
  song from the audio or video track of a saved video. Otherwise the source is **Unconfirmed**, even if the song
  is downloaded. **Refresh** updates the snapshot without restarting playback.
  In expanded Now Playing, touch and hold the three-dot Menu to inspect video without leaving the player.

### Bug Fixes

* **YouTube Music – Downloads:** Client spoofing no longer replaces a locally selected stream copy with an online
  stream. Tracks without a usable copy still use normal online playback.
* **YouTube Music – Player:** Playback source inspector follows video format changes from the native player,
  including when switching from Song to Video.

## [1.47.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.47.0...v1.47.1) (2026-11-23)

### Bug Fixes

* **YouTube – Shorts:** On supported 21.x versions, tapping Download uses the Short currently on screen.
  The first Short no longer needs a swipe away and back, and a prefetched video cannot supply its download choices.
* **YouTube – Player buttons:** Enlarged Play/Pause/Replay icons render at their final size instead of
  stretching a smaller bitmap. The playback buttons’ background opacity and touch targets are unchanged.

## [1.47.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.46.0...v1.47.0) (2026-11-22)

### Features

* **YouTube – Player buttons:** Adjust the background opacity of Play/Pause/Replay and Previous/Next separately
  from the timestamp and other player buttons. Both sliders inherit your previous opacity.
* **YouTube – Seekbar:** In portrait, the dark theme keeps the buffered portion of an on-demand video
  visible after the controls fade. Played progress, scrubbing and live streams keep their existing behavior.

### Bug Fixes

* **YouTube – Snack bar:** With the Chip border preset, the playlist bottom bar now follows **Invert snack bar
  theme** for its border color without changing the playlist background.
* **YouTube / YouTube Music – Settings:** Long RVX preference titles now wrap instead of being cut off beside
  switches and other controls, including when the app language is English.

## [1.46.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.45.0...v1.46.0) (2026-11-20)

### Features

* **YouTube – Seekbar:** Optionally disable the pull-up gesture for precise seeking without disabling
  normal horizontal scrubbing. The gesture stays enabled by default.
* **YouTube – Feed:** Hide the view count and upload age in video subtitles independently. The thumbnail
  view-count badge can still show the original count when the subtitle count is hidden.
* **YouTube – Quick Actions widget:** The `Hide shortcuts` patch can remove the Shorts button from the
  two-row home screen widget without removing the Shorts shortcut from the app icon’s long-press menu.
* **YouTube Music – Settings menu filter:** Hidden stock settings stay hidden when the app language changes.
  Existing title selections migrate when they identify one stock row; ambiguous and custom titles still match
  literally.
* **YouTube Music – Navigation:** Hide the native Search tab without hiding toolbar Search or changing
  what the Samples tab opens.
* **YouTube Music – Flyout menu:** On supported 9.x versions, hide **Don’t recommend artist** without
  hiding **Go to artist** or **Not interested**.
* **YouTube – Player buttons:** Open Quality from a dedicated button beside Playback speed. Choose a
  resolution or return to Auto without changing the timestamp action. A separate size setting changes
  the native Play/Pause/Replay button and its touch target together; 100% leaves them unchanged.
* **YouTube – Return YouTube Dislike:** Keep the original count visible while votes load. Watch-page counts
  and enabled feed badges update in place when the request finishes without waiting for a scroll.
* **YouTube – Shorts:** Hide the 2× speed tutorial without hiding the speed indicator or disabling the gesture
  on versions that have the tutorial.
* **YouTube – Toolbar:** Hide the Messages button without hiding Notifications.
* **YouTube – Navigation:** Make the system navigation bar opaque in light or dark theme independently,
  without changing the in-app glass navigation bar.

### Performance

* **YouTube – Seekbar:** Read the seekbar bounds when a thumbnail preview needs them instead of copying
  them every time the idle seekbar is drawn.
* **YouTube – Downloads:** When saving audio and a thumbnail to Pictures, fetch the original artwork once.
  An unavailable cover does not prevent the audio file from being saved.
* **YouTube – Watch page:** Separate Like and Dislike counts follow their buttons without remeasuring
  unchanged labels or requesting a redraw on every frame.
* **YouTube – SponsorBlock:** Revisiting a video within five minutes can reuse its downloaded segments.
  Skip-once and undo state still start fresh; a failed lookup is retried rather than cached as empty.
* **YouTube and YouTube Music – Branding:** Leave already-correct launcher icons and names alone at startup.
  Recheck the selected launcher and splash resources when the APK is replaced, even at the same app version.
* **YouTube – Component filters:** On supported 21.x versions, filters that only need the component name
  or path no longer encode its contents. Filters that inspect those contents still share one encoded copy.

## [1.45.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.44.0...v1.45.0) (2026-11-20)

### Features

* **YouTube – Player:** Choose separate backward and forward double-tap seek lengths. Either side can still
  follow YouTube’s setting. A separate playback option pauses on the first duckable audio interruption.
* **YouTube – Search:** Hide Ask in the search field and its hint without changing Ask on the watch page.
* **YouTube – Cast:** Optionally show Play/Queue when selecting another video during a Cast session.
* **YouTube – Shorts:** Adjust reel control opacity or hide the status bar only while watching a Short.
  These settings leave the video and the Clear screen Restore button visible.
* **YouTube Music – Home:** Hide the Speed dial shelf without hiding Pin or Unpin in song menus.
* **YouTube Music – Device files:** Open a newly saved file from its completion notification. New M4A and
  Ogg files include the original album track number when it can be verified.
* **YouTube and YouTube Music – Downloads:** Export a published device file or a saved playlist to a folder
  you choose. Playlist exports include an ordered M3U8. Exporting does not change the download method or copy
  private stream caches.
  Music includes loose device files in one playlist even before its native playlist database is opened.

### Bug fixes

* **YouTube – Navigation:** Rapid Back gestures no longer let a timed-out tab lookup release the next lookup.
* **YouTube – Minimal miniplayer:** Expanding and minimizing again no longer starts a second refresh timer.
  The title and channel now follow player metadata updates instead of polling.
* **YouTube Music – Player:** Hide overlay filter skips dialogs whose `onStart` cannot be overridden.
  Creating that override made Music 6.20.51 crash at launch when forced.

This stable release also includes the fullscreen, SponsorBlock icon, and Shorts restore icon fixes
listed in `1.44.1-dev.1` and `1.44.1-dev.2` below.

## [1.44.1-dev.2](https://github.com/lavinhoque33/revanced-patches/compare/v1.44.1-dev.1...v1.44.1-dev.2) (2026-11-20)

### Bug fixes

* **YouTube – SponsorBlock:** Show icons for Skip button duration, Skip toast duration, and Adjust new segment
  step in all four visual preference icon styles when **Apply to all settings menu** is on. Refs #70.
* **YouTube – Player icon style:** Keep the stock Restore screen icon in Shorts clear mode without changing
  the selected fullscreen icon in the regular player. Refs #70.

## [1.44.1-dev.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.44.0...v1.44.1-dev.1) (2026-11-20)

### Bug fixes

* **YouTube – Fullscreen:** Leave YouTube's video transform alone at Default scale and preserve native
  animation when leaving Stretch or Zoom. Align overlay buttons without searching the player on every draw.
  In dark theme, let YouTube choose its elevated player layout; keep the light-theme readability fix. Refs #66.

## [1.44.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.43.0...v1.44.0) (2026-11-20)

### Features

* **YouTube – Snack bar:** Apply the configured border width and color to the native playlist bottom bar with
  a separate switch. The switch is off by default and is independent of corner radius. Refs #65.

### Bug fixes

* **YouTube / Music – Theme:** Use AMOLED black for a fresh dark theme instead of gray. Saved theme selections
  still take precedence. Refs #68.
* **YouTube / Music – Translations:** Apply the list of languages to keep to the packaged resources, including
  regional translations, and to the app language selectors. Default English is always kept. Refs #68.
* **YouTube – Player icon style:** Keep the native Shorts Clear Screen icon stock on YouTube 21.39+ without
  changing the chosen fullscreen player button style. Refs #69.

## [1.43.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.42.0...v1.43.0) (2026-11-19)

### Features

* **Music - Stream download:** Playlist and album headers show how many tracks are ready. Resume an interrupted
  download without downloading saved tracks again; an individual failure no longer stops the rest of the list.
* **Music - Stream download:** Downloads continue after leaving Music. Interrupted playlists and albums resume on
  unmetered Wi-Fi while Music is open, and short connection drops no longer end a download.

## [1.42.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.41.0...v1.42.0) (2026-11-19)

### Features

* **YouTube / Music - Spoof video streams:** Add Android VR Experimental, visionOS Experimental, and signed-out
  Mobile Web playback on devices with a compatible WebView. Music also gains the standard Android VR choice. Refs #67.
* **YouTube - Shorts:** Toggle top and bottom dimming in RVX settings. Dimming remains enabled by default. Refs #65.

### Bug Fixes

* **Music - Player:** Hide overlay filter also removes dimming behind Playback speed, Quality, and Sleep timer.
  Refs #65.
* **YouTube - Snack bar:** Restore the theme-aware Chip border preset without replacing saved custom colors. Refs #65.
* **YouTube - About:** Clean up the recorded patch inclusion description and show unrecorded statuses in orange
  without treating them as exclusions. Refs #65.

## [1.41.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.40.0...v1.41.0) (2026-11-18)

### Features

* **YouTube - Miniplayer:** Add optional glass styling for Minimal and Minimal 2 when Glass navigation bar
  is enabled. The miniplayer follows the navigation bar's opacity. Refs #63.
* **YouTube - Snack bar components:** Customize the radius, light and dark backgrounds, and border in RVX settings.
  The same radius can optionally round the playlist bottom bar. Refs #65.
* **Music - Player:** Toggle flyout dimming and the player controls overlay separately in RVX settings.
  Both keep the original appearance by default. Refs #65.

### Bug Fixes

* **YouTube - Change start page:** Label Library as You, and remove the retired Explore and Trending start
  pages and the non-working Hype and Podcasts choices. Refs #54.
* **YouTube - Miniplayer:** Smooth the final part of the minimize animation for Minimal bar and Minimal bar 2.
  Refs #64.

## [1.40.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.39.0...v1.40.0) (2026-11-18)

### Features

* **Music - Stream download:** Keep saved playlists up to date on unmetered Wi-Fi while Music is open.
  The last playable offline list stays available if a refresh cannot finish.

## [1.39.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.38.0...v1.39.0) (2026-11-18)

### Features

* **Music - Settings:** Use the modern capsule restart dialog for settings changes and the first-run prompt.
  Refs #61.
* **Music - Hide 'Get Music Premium' label:** Add a restart-required option for the account-menu footer.
  Enabled by default, with stock visibility restored when disabled, including Music 9.45.51. Refs #62.

### Bug Fixes

* **YouTube - Shorts:** Rename "Show external downloader menu" to "Show download menu", covering both
  the built-in and external downloaders. Clarify the backend setting and the matching player download button.
* **YouTube / Music - Settings:** Prevent duplicate restart prompts while a dialog or delayed restart is pending.
  Refs #61.

## [1.38.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.37.3...v1.38.0) (2026-11-18)

### Features

* **YouTube - Hide comments components:** Choose exact-title or substring matching for carousel filters.
  Substring matching stays the default; existing saved lists and case-sensitive matching are unchanged.
* **Music - Hide layout components:** Optionally hide the Your downloads shelf without hiding the
  Library Downloads chip. Off by default.
* **YouTube - Seekbar components:** Choose an image or animated GIF as the seekbar thumb, with fitted or
  original sizing and a reset action. Animated images require Android 9 or newer.
* **YouTube - Gemini:** Edit the model fallback order and optionally ground summaries and chat with
  Google Search, including source links and Search attribution. Search is off by default and does not
  affect transcription or JSON requests. Existing Gemini settings and the default model order are preserved.
  Model and Search controls use the existing Gemini settings icon.
* **YouTube - Ambient mode control:** Add opt-in Enhanced Ambient mode on Android 10 and newer, with
  readable-text dimming, dimming while scrolling, and an adjustable dim duration. Keep the existing
  Ambient mode toggle, battery-saver controls, themes and glass navigation.
* **YouTube Music - Hide layout components:** Optionally hide the "You may also like" search shelves
  before typing on Music 9.00 and newer, without changing typed-query suggestions.
* **YouTube - Playlist improvements:** Widen drag handles and hide removal confirmations on all playlists.
  Add optional long-press reordering on YouTube 21.05 and later, keeping existing Watch later preferences.

### Bug Fixes

* **YouTube - System share sheet:** Keep sharing in the current activity task to avoid accidental PiP,
  and leave playlist-only Mix links to the in-app share sheet instead of creating invalid links.
* **YouTube / Music - Translation:** Recognize Hebrew and Yiddish aliases for DeepL and Kurdish `kmr`
  for Google Translate.
* **YouTube - Disable layout updates:** Explain the blocked hot/cold configuration headers and clarify
  that the server-delivered navigation bar does not restore the old Library tab.
* **Notices:** Correct Reseam's project name and source URL while retaining the other notices.
* **Music - Player components:** Preserve older clients' public resource names while assigning their IDs
  to the added previous and next controls, including forced Music 6.20.
* **YouTube - Navigation bar:** Repair missing notification icons in newer pair-built icon maps without
  replacing the existing navigation state or modifying immutable app maps.
* **YouTube - GmsCore support:** Match both account network-error text hooks without relying on obsolete
  controller parameters or artwork. Keep the existing experimental 21.45 fixes.
* **YouTube - SponsorBlock:** Supply the skip-next icon instead of relying on a stock drawable.
* **YouTube - Seekbar components:** Correct storyboard frame cropping and match fullscreen seek previews
  to the zoomed video size.
* **YouTube - Hide status bar:** Remove empty top-bar space without covering camera cutouts, keep settings
  activities and submenus consistent, and preserve glass focus restoration and picture-in-picture behavior.
* **YouTube Music - GmsCore support:** Restore Device files song, album and artist search using
  Android's media library, including on Music 6.20. Private stream-cache downloads remain separate.
* **YouTube - Video playback:** Use the configured hold speed and matching indicator for Shorts on 21.11+.
  Reset non-remembered playback speeds for the next player, including an explicit return to normal speed.
* **YouTube - Player components:** Respect the chapter-skip preference even when account configuration disables
  the gesture on 21.11+. Keep fullscreen More videos working when the related-videos panel is not peeking.
* **YouTube - Seekbar components:** Complete tap-to-seek gestures when the time bar is disabled on 21.04+.
* **YouTube - Swipe controls:** Keep two-finger taps from starting pinch-to-zoom prematurely, and count consumed
  swipe and volume-key events as user activity so autoplay does not mistake the user for being idle.

* **YouTube - Shorts components:** Keep navigation when preview comments are hidden, collapse their empty
  bottom bar on 20.51+, and keep Shorts player state open until the last attached player closes.
* **YouTube - Hide layout components:** Collapse empty fullscreen metadata boxes after their content is hidden.
* **YouTube - Hide feed flyout menu:** Remove filtered popup and toolbar overflow entries without blank rows.
* **YouTube - Theme:** Restore the selected runtime palette after rotation without changing Stock colors.
* **YouTube - Change form factor:** Keep the selected phone layout in newer responsive feed containers on 21.30+.
* **YouTube - Return YouTube Dislike:** Load counts for Shorts opened in the regular player without prefetching
  Shorts shelves or enabling counts in the Shorts feed.
* **YouTube - Queue manager:** Use a fresh request for each playlist create, edit or save operation,
  so repeated actions do not reuse stale results. Keep the fork's queue behavior and precedence.

## [1.37.3](https://github.com/lavinhoque33/revanced-patches/compare/v1.37.2...v1.37.3) (2026-11-17)

### Bug Fixes

* **YouTube - Video action bar layout:** Match the modern action-bar icon weight for the outlined and filled
  dislike button in both Classic layouts, including when YouTube supplies an older icon name.

## [1.37.2](https://github.com/lavinhoque33/revanced-patches/compare/v1.37.1...v1.37.2) (2026-11-17)

### Bug Fixes

* **YouTube - Search comments:** Hide the search button when a comments header is reused for Description
  or any other non-comment panel, including panels without a subheader. Keep search available in comments.
* **YouTube - Video action bar layout:** Restore the dislike icon in Classic One-Row and Classic Two-Rows
  when YouTube sends modern image icons, with or without Return YouTube Dislike.
* **YouTube - Shorts custom actions:** Show Download and other enabled custom actions in the anchored
  three-dot popup on newer layouts, including experimental 21.45.90. Keep the bottom-sheet menu unchanged.

## [1.37.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.37.0...v1.37.1) (2026-11-17)

### Bug Fixes

* **YouTube - Theme:** Apply selected colors to the feed and native settings on experimental 21.45.90,
  including its Mainstage palette. Preserve Stock colors, player whites and foreground-disabled shades.
* **YouTube - Navigation bar:** Honor edited orders, including Create in the middle, on newer layouts.
  Show the native button order before editing; Reset or accepting that unchanged order returns to following
  YouTube's order without storing an override. Recognize Create in both labeled and icon-only layouts.
  Show “You” in the order editor while preserving existing saved `LIBRARY` values; this does not restore
  the old Library tab.
* **Music - Glass player and navigation bar:** Keep Library New above the glass player when native code
  rewrites its margin. Verify clearance before drawing, preserve native Play-button animations and snackbar
  spacing, and keep tracking controls when they are detached or hidden and shown again.

## [1.37.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.36.0...v1.37.0) (2026-11-16)

### Features

* **Music - Smart Shuffle:** Mix playlist recommendations among your songs without delaying playback.
  Touch and hold the playlist header's Shuffle button to turn Smart Shuffle on or off; a sparkle shows
  when it is on. With native Shuffle enabled, start the playlist using Play or a song.
  Suggested queue songs have a sparkle on the right, beside download checks. Keep adds a song to a playlist;
  Dismiss removes only that queue entry. Android Auto labels these songs "Suggested".
  Going offline removes unplayed suggestions but keeps the current song playing. No suggestions are fetched
  or inserted offline, and downloaded-playlist playback is unchanged. Off by default; available on Music
  9.15.51 and 9.40.51, with 9.45.51 experimental. Music 8.x and forced 6.20 skip the feature with a warning.

### Bug Fixes

* **Music - Settings shortcut:** Open the native settings list instead of a blank screen. Match the
  shortcut gear to the selected Bold or Bold (stock size) icon style, using Music's native bold gear.
* **YouTube / Music - GmsCore support:** Fix non-root patching on experimental YouTube 21.45.90 and
  Music 9.45.51 by handling the updated Primes initialization check. Keep existing versions unchanged.
* **YouTube - Seekbar components:** Prevent media-key and timestamp crashes when the player extension loads
  before the activity context is attached. Preserve timestamp menus and double-tap remaining-time toggling.
  Early resource and string lookups now use the application context until the activity is attached.
  Resolve the wide-search icon and Watch Later drag-handle description only when their views are available.
* **YouTube - Hide player flyout menu:** Recognize numeric icons in newer player settings menus,
  including Sleep timer, Quality, Playback speed, Help, Stats for nerds and Listen with YouTube Music.
  Keep older icon variants working, hide active captions and loop rows too, and make the Listening controls
  toggle hide its own row without changing which controls the account can use.
* **YouTube - Hide player flyout menu:** Add a Hide Additional settings / More switch. Hide More automatically
  when all its child hide options are on, including Sleep timer, so it cannot open an empty sheet.
  Keep More available when any child hide option is off.
* **Music - Older versions:** Keep the accepted 8.04.51 browse client below Music 7.17 without changing
  playback's own version. Propagate resolved themes into nested Elements on Music 6.20, restore its
  native-supported multirow carousels, and supply playlist statistics' missing secondary text role.
  Keep custom toolbar headers and skip incompatible navigation-icon remapping with a warning.
  Music 8.x and 9.x behavior is unchanged.

## [1.36.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.35.0...v1.36.0) (2026-11-15)

### Features

* **Music - Settings shortcut:** Add an optional themed settings button beside the toolbar profile icon.
  Tap to open YouTube Music settings, or touch and hold to open RVX settings. Enable it under General;
  it is off by default.

* **YouTube / Music - Supported versions:** Add YouTube 21.45.90 and Music 9.45.51 as optional experimental
  targets. Keep YouTube 21.39.525 and Music 9.40.51 recommended by default, with all existing targets retained.
  Port native playback, downloads, Android Auto, crossfade PCM, captions, settings, navigation, Shorts and
  player gesture hooks to the newer layouts while preserving existing-version behavior.

* **Music - Android Auto:** Show stream-downloaded playlists and albums in Playlists, with Downloaded songs
  for loose copies. Keep the last complete playlist library available offline and mark unavailable or partially
  downloaded playlists. Open playlists and albums to see their songs, with Play all at the top, and start the
  whole playlist from any available song. Choose online or local playback when selected, including cards cached
  by the car. Downloaded playlists now contains device-file playlists only.

* **Music - Glass player and navigation bar:** Add Morphe's independent glass miniplayer and navigation bar,
  off by default, under Player and Navigation bar. Configure blur, tint, opacity, size and rim brightness
  with live previews, plus optional spinning artwork. Keep rounded artwork on comments and lyrics sheets
  and align controls in RTL layouts. Available on Music 8.51 and newer; older versions skip with a warning.

### Bug Fixes

* **Music - Glass player and navigation bar:** Align glass preference summaries with standard RVX rows,
  including live-preview controls. Keep playlist and Liked Music Play buttons above the real miniplayer
  and navigation bar heights, with either glass style enabled independently or together.

* **YouTube - Hide player flyout menu:** Fix hiding the On-the-go entry in the player settings menu.

* **Music - Track crossfade:** Stop retained playback when the miniplayer is swiped away, including a
  dismissal that resets playback without loading another song. Keep normal background playback unchanged.

* **YouTube - Shorts components:** Repeat the current Short while comments or another engagement panel is open
  instead of advancing and misplacing the player controls. Resume normal autoplay after closing the panel.

* **Music - Downloads:** Restore cached playlists, albums and the No Playlist group in the Library Downloads
  chip on Music 9.45.51, including its sub-filters and offline browsing.
* **Music - Downloads / Android Auto:** Extend native queue fallback and in-flight connectivity recovery to
  Music 9.45.51, retaining browsable downloaded playlists and native online queue updates.
* **Music - Android Auto:** Load playlist songs when the response includes different continuation tokens for
  the song list and its surrounding page, instead of showing Songs unavailable.
* **Music - Downloads:** After an uncached in-flight request exhausts offline recovery, Play restarts the previous
  saved queue occurrence locally from 0. Keep ordinary Play, preflight exhaustion and online playback unchanged.
* **Music - Downloads:** Resolve uncached in-flight requests immediately on connectivity loss: Next/auto-advance
  skips to the next saved song within the native queue's remaining budget, while explicit selections report
  unavailable and exhausted queues stop cleanly. Reconnection before the decision keeps the online request.
* **Music - Downloads:** Answer pending cached playback immediately when the default network is lost or no
  longer validated, without waiting for socket timeouts. Preserve native request ownership, cancellation,
  online streaming queue updates and late-response arbitration on the phone and Android Auto.
* **Music - Downloads:** Recover in-flight Onesie playback from saved streams on the first disconnected
  transport failure, before native retry/backoff or an additional online fallback request. Guard independent
  Onesie preparation and prefetch paths while preserving native cancellation and online playback.
* **Music - Downloads:** Keep online-started queues playing saved stream copies when connectivity drops,
  on the phone and Android Auto. Answer disconnected player and queue requests before network work and recover
  requests already in flight. Keep native queue order, skip unavailable songs on Next/automatic advancement,
  and report explicit unavailable selections without replacing usable playback. Online lyrics and radio
  are unchanged.
* **YouTube - Overlay buttons:** Pause through the native controller after yellow repeat rewinds a finished video.
  Keep playback intent in sync so Play resumes the same video. Blue repeat and repeat-off autoplay stay unchanged.
* **YouTube / Music - Hide handle:** Show the profile handle by default. Keep hiding available as an opt-in.
  Restore the account-menu switch on newer Music versions so it can be turned off without importing settings.
* **Music - Hide action bar components:** Preserve native download arguments to prevent a download-button
  bytecode type error on Music 8.30.54.
* **Music - Older versions:** Restore Scrobbling and playlist track tap actions on 6.20. Skip unsupported
  playback speed slider/pitch and external podcast restriction hooks below 7.25 with warnings, while keeping
  exclusive audio playback and the other Video playback features working.
* **YouTube / Music - Spoof video streams:** Warn when JavaScript clients need a missing or outdated WebView,
  with repair links and a persistent dismissal. Retry visionOS attestation-test streams with a fresh visitor ID.
  Avoid OAuth connection-error notices before the startup network is ready; keep invalid-login warnings.
* **YouTube - Override YouTube Music buttons:** Check the configured app on Android 10 and older, and deliver
  encoded song links to third-party clients through their link-handling activity.
* **Music - Third-party lyrics:** Recognize local line-timed LRC as synchronized. Remove incompatible account
  headers from YouTube Music lyrics requests and retry transient failures instead of retaining cached misses.
* **Music - Dark theme:** Apply the selected palette to the offline dialog, including legacy precompiled themes.
* **YouTube - Playback in feeds:** Preserve the imported mode when the native controller initializes.
* **YouTube - Layout:** Preserve Home filters with toolbar Subscriptions tabs and respect Hide category bar.
  Hide newer horizontal shelves and portrait Ask buttons. Make watch-title channel subtitles open the description.
* **YouTube - Video quality:** Keep live-stream buffers when a quality is selected to avoid catch-up stutter.
* **YouTube - Compatibility:** Allow engagement-panel fingerprint validation after feed-layout hooks.
  Prevent end-of-video scrolling on 21.33+ and publish background notifications without artwork on 20.51+.
* **Bug report template:** Rename URV Manager to UP Manager in the tool dropdown.

## [1.35.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.34.1...v1.35.0) (2026-11-13)

### Features

* **Music - Enable audio/video switch:** Port Morphe's Always play the song version setting, off by default.
  With Don't play music videos enabled in the app, replace matching official music videos in the queue.
  Keep tracks without an exact match and downloaded stream copies unchanged. This takes priority over
  Play albums songs; Disable music video in album keeps its manual toggle actions.
* **Music - Disable audio ducking:** Port Morphe's optional notification-ducking control under Player.
  It is off by default and preserves the app's spoken-content pause behavior.
* **Music - Track crossfade:** Add debug-only CF45 transition, volume, normalization, session and source
  tracing for the Poco/HyperOS burst investigation.
* **Music - Track crossfade:** Apply fade gain to decoded PCM after speed and silence processing, keeping
  AudioTrack volume for normalization and focus. Add bounded processor/first-frame tracing on supported
  Music versions; skip crossfade with a warning when the PCM integration cannot be discovered safely.
* **Music - Track crossfade:** Own player transitions and drain outgoing PCM before release. Pause, seek,
  speed and output changes preserve frame-based envelopes. Song/video switches remain instant, including
  during an overlap; video mode is no longer blocked when crossfade is enabled.
* **Music - Track crossfade:** Discover native player and listener boundaries from the PCM factory graph on
  Music 9.15 and 9.40. Skip safely when a required integration is missing; retain native playback integrations.
* **YouTube / Music - Patches update notice:** Check the public patches feed daily and show a notice with release
  notes when newer patches are available. Choose Off, Stable or Development in Miscellaneous, check manually,
  postpone or skip a version, and open Morphe Manager (or the patches release page) to re-patch.
  Development checks both release channels. No APK downloads or installation are performed.

### Bug Fixes

* **Music - Disable music video in album:** Resolve each album song by the requested video's metadata,
  not the queue's reused playlist index. Ambiguous recordings remain unchanged.
* **Music - Enable audio/video switch:** Keep playlist video-stream copies as well as audio-stream copies
  out of automatic song replacement, including counterparts cached before a download completed.
  Log claimed interceptor taps, cached/search selection and queue outcomes when debug logging is enabled.
* **Music - Enable audio/video switch:** Reject low-score counterparts instead of opening a Mix or another
  song's video. Keep both versions paired so switching back returns to the same track, and preserve Jam's
  queue capture when both patches are enabled.
* **Music - Downloads:** Keep forward and backward seek targets when StreamSwap plays a local copy online,
  in both Song and Video mode and through the notification controls. Online streams keep stock seeking.
* **Music - Track crossfade:** Keep the Enable audio video switch pill's counterpart replacement out of
  crossfade, including when a previous overlap is still active. Normal skips and automatic transitions still fade.
* **Music - Debug logging:** Give Export debug logs a settings icon, including the bold icon variants.
* **YouTube / Music - Settings:** Prevent a crash when a list preference supplies string-array entries and
  newly added options receive the new-setting indicator, including the patches update notice channel chooser.
* **Music - Debug logging:** Add Export debug logs beside the Miscellaneous debug controls to save the current
  RVX log buffer to a file through Android's document picker. Cancelling a settings export no longer leaves
  log export in settings-export mode, and document-provider errors show the existing failure message.
* **Music - Track crossfade:** Keep the native player for the first song when it has not loaded a track yet,
  instead of creating a second player and starting a crossfade without an outgoing song.
* **Music - Track crossfade:** Read the outgoing player's playback intent when a song was started by tapping it,
  so a stale pause event cannot mute it and bring it back abruptly. Keep genuinely paused outgoing songs silent
  when the next track loads or the transition is cancelled.
* **YouTube - Playlist downloads:** Give Select all, Select none and Edit clearer button surfaces in dark and
  light themes. Make Edit half as wide while keeping its touch target and allowing longer labels to wrap.
  Show complete option descriptions when space permits; otherwise scroll options independently while keeping
  selection actions, Download and the playlist accessible.
* **YouTube - Settings:** Consolidate app details and the complete recorded patch inventory under About >
  Patch information. Distinguish recorded inclusion from patcher execution results, which the app does not store.
* **YouTube - Credits:** Correct the project name in the Reseam licence notice.

## [1.34.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.34.0...v1.34.1) (2026-11-11)

### Bug Fixes

* **Music - Downloads:** Keep the three Download method choices short and move their explanations to an Info
  dialog. Show only the selected method name in settings.
* **Music - Downloads:** Make Download in a Library playlist's three-dot menu follow the selected download method
  instead of opening the Premium offer. YouTube Music / external app mode keeps Music's own behavior.

## [1.34.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.33.0...v1.34.0) (2026-11-11)

### Bug Fixes

* **Music - Track crossfade:** Keep the incoming track quiet until its fade starts and preserve its volume
  normalization. Keep equalizers attached to the outgoing track until it finishes playing.
* **YouTube - Unlock queue:** Make Play next in queue in the feed menu use YouTube's own queue when Unlock queue is on.
  Add to RVX queue still opens the RVX queue dialog. Turn Unlock queue off to override the feed queue button.
  Premium-style queue takes priority when you turn it on, and keeps working for users who already use it.
* **YouTube - Navigation bar:** Fix the navigation buttons sitting too high, with a black strip below them, with the
  Translucent or Transparent navigation bar style and gesture navigation, also when Glass navigation bar is off.
  Fix the extra space below the glass bar with system navigation buttons or a visible gesture indicator.
* **YouTube - Navigation bar:** The blurred background of the Translucent navigation bar and of Glass navigation bar
  is now drawn only on Android 14 and newer. On Android 12 and 13 the bar keeps a plain translucent color, because the
  blur could crash the app while the player moves.
* **YouTube - Feed card layout:** Fix the cards with some accounts, where the thumbnails had black gutters on both
  sides, the corners were not rounded, the cards looked small, and an inline preview broke the layout of the cards
  around it. The margins and the corners now follow the screen density, also after it changes, and the cards of
  grids, such as the channel pages, are clipped in their own columns. The dynamic colors tint the whole card below the
  thumbnail also on these accounts.
* **YouTube - Feed card layout:** Add the fixes of Morphe for the cards: playlists, mixes and podcasts of the feed
  and of the channel home use the Classic layout or the card background like the videos, the Classic layout keeps the
  Save to Watch later and Save to playlist items in the menu, mixes and the movie shelf keep their own layout when
  they are hidden, and the cards keep their layout while the app updates its templates.
* **YouTube - Toolbar:** Fix the Create button of the toolbar so it opens the upload menu again.
* **Music - Stream download:** Fix loading the regular song menu of earlier copies while online, and keep just one
  Download or Remove download action when Music supplies its newer menu rows. Other stock actions stay intact.
  No Playlist opens the tapped song's full native menu, also from its saved renderer offline. Looking up or opening
  another song's menu does not change the current queue or what Next plays.
* **Music - Downloads:** With Device files selected, the Downloads chip uses Music's device-files library, not the
  stream-copy list. Existing stream copies are kept.
* **Music - Android Auto:** Fix a crash when starting a track from Downloaded Playlists, including No Playlist.
  Newer selections take priority, and online playback keeps radio and lyrics while using the local stream.
  No Playlist uses one native Play next request and its complete response after the selected song is committed,
  inserting the following songs as one ordered batch before radio. Menu lookups cannot overwrite that queue context.
  Changing the selection or reconnecting cancels old work before it can change that queue.
  Queue work follows Music's current-item updates without blocking its playback thread.

### Features

* **Music - Downloads:** Add one Download quality setting for new song, album and playlist downloads: Highest,
  High, Normal and Low. Highest uses the best source the available clients offer to your account, including 256 kbps
  when available, without unlocking Premium. High prefers standard high Opus, Normal 128 kbps AAC, and Low 48 kbps
  AAC or about 50 kbps Opus. Missing tiers fall back to available sources. Existing downloads remain unchanged.
  Stream download and Device files share this setting; YouTube Music and external apps use their own settings.
  Playlist video remains 360p, with the selected audio quality. Local playback uses each copy's own codec and ranges.
* **Music - Stream download:** Stream download is now the main way to download in YouTube Music. A fresh install saves
  a private copy of a song, playlist or album inside the app that plays with or without internet and keeps radio and
  lyrics online. One Download method setting applies to every song, playlist and album: Stream download (default),
  Device files (older method), or YouTube Music / external app. External overrides in the last mode handle single
  songs only; albums and playlists stay with Music. Earlier mixed choices prefer Stream, then Device files.
  Changing the method never deletes anything you already downloaded.
* **Music - Stream download:** A song downloaded from the Video display, or from an album row that shows the music
  video, is saved as the song's audio, so it plays and shows its green check everywhere. A failed song download now
  says why.
* **Music - Stream download:** Remove download. For a downloaded song the Download item of the menu and the player
  Download button become Remove download with a confirmation, and so does the Download button of a downloaded
  playlist or album. Songs that another downloaded list or your own download still needs are kept.
* **Music - Stream download:** Songs you downloaded one by one and that are in no downloaded playlist or album are no
  longer listed as songs in Library, Downloads. They are in one playlist called No Playlist, which opens as its own
  page with a green check on every song. It plays in the shown order from the song you tap, online and offline.
  Online the songs are queued after the one you tap, so radio and lyrics stay, and the audio comes from your copies.
  It also appears in Android Auto in the downloaded playlists.
* **Music - Stream download:** The Downloads chip refreshes itself the way a pull to refresh does after you download
  or remove a song, an album or a playlist, also when you come back to it with Back from a list or a player, so the
  rows and the No Playlist count are current without pulling. Nothing is opened by itself and the Library still
  opens first after a restart.
* **Music - Stream download:** The three dot menu of a No Playlist song opens the app's regular song menu for that
  song, with the usual available actions and Remove download. Removing a copy updates the row and count; the green
  check stays at the right end.
  The complete stock menu is saved for offline use. Earlier copies need this page opened online once to load it.
* **Music - Stream download:** A playlist or album download that was cut off, for example by closing the app, no longer
  leaves its songs in No Playlist and no longer counts as saved. Its Download button finishes the job and the green
  check and Remove download appear once every song is in.
* **Music - Stream download:** Accounts whose song menu has no Download item now get one, so a single song can be
  downloaded from any song menu. It reads Remove download once the song is saved.
* **Music - Settings:** The download options are now together in a Downloads group of Miscellaneous.
* **Music - Library:** After the app is restarted, the Library tab opens the Library again and not the Downloads view
  that was selected last. The Downloads chip itself works as before.
* **Music - Stream download:** Album song lists show the green check for songs you downloaded one by one, even when the
  album was never downloaded.
* **Sync with anddea/revanced-patches dev:** Merge the changes up to v4.4.0-dev.6 (anddea dev, b2f29faa6) into this
  fork.
* **YouTube - Settings:** Keep About at the end of RVX settings, with icon rows for app information, links, credits
  and copying debug information.
* **YouTube - Downloads:** Add Show download option icons, off by default. Turn it on to show icons beside Include
  subtitles and Include SponsorBlock in the built-in downloader.
* **YouTube - Downloads:** Use rounded, sentence-case buttons in the playlist selection menu, with wrapping labels
  and a full-width Download button. Keep selection controls and videos visible in landscape while options scroll.
* **YouTube - Enable debug logging:** Add a Feature flags manager in Miscellaneous > Debugging, with Binary search to
  find which YouTube feature flag causes a problem. Reset the overrides if the app repeatedly fails to start.
* **YouTube - Glass navigation bar:** Add a bottom spacing slider to the Glass navigation bar size dialog, to set how
  far the capsule floats above the bottom of the screen, and show the snackbars right above the navigation bar.
* **YouTube - Watch later improvements:** Add a patch with options to widen the drag handles of the Watch later videos
  and to hide the snackbar shown after removing a video.
* **YouTube - Post buttons:** Add a Post buttons screen to hide the like, share and comment buttons of posts, and an
  option to give every post the same grouped layout of buttons.
* **YouTube - Captions:** Show captions in stable blocks and as two languages at once, on YouTube 21.15 and newer.
* **YouTube - Spoof video streams:** Fetch the streams of a video sooner, so videos start faster, and keep inline
  previews in the feed muted.
* **YouTube Music - Lyrics:** Add a dynamic background to the lyrics, and show the reading of each Japanese word
  above the text (furigana).
* **YouTube Music - Downloads:** Private stream copies keep radio, lyrics and the queue online while there is a
  connection, and play without internet. A download uses only the global method: it never writes a device file and
  a stream copy together. Stream downloads shows their size and can remove them without touching device files.
  Downloaded songs start in audio mode (a sub-setting, on by default); the Song/Video switch still reaches the
  online video and continues at the same position.
* **YouTube Music - Downloads:** Play the stream copies with no network. Each copy keeps the details of its song,
  and the Downloads chip of the Library lists downloaded albums, playlists and the No Playlist aggregate. A tap
  starts playback from the local copy, and Next and the end of a song continue through the list offline too.
  An album or playlist opens its normal page online. Lyrics, comments and related stay blank offline.
  Songs downloaded before this version fill in by
  themselves in the background while you are online, and Open downloaded songs shows how many are Offline ready and
  opens the Downloads chip. Albums and playlists downloaded earlier appear in the list too, in their recorded order,
  and fetch their title while online. Android Auto lists the copies in a Stream copies folder inside Downloaded
  playlists, with their covers, independently of the device-file method. A song tapped
  while offline starts at once. The No connection sheet no longer covers the player controls while a downloaded song
  plays offline. After a restart the Library tab opens the Library, not the Downloads chip. A row decides whether
  to open an online page or start local playback when tapped, so network changes take effect immediately. Opening a
  downloaded playlist or album online records the app's own page of it (about 90 KB for a playlist, 22 KB for an
  album), and with no network the page opens as it does online, with its header, cover and track rows, also when the
  album is opened from the Albums chip; tapping a track plays it from its copy and goes on through the list. A
  downloaded list that was not opened online since this version plays from its first song, as before.
* **YouTube Music - Downloads:** Add green downloaded checkmarks, on by default for stream copies.
  Songs and playlists saved for local playback show a check at the end of the song row, next to its menu or drag
  handle, on playlist pages, on the track rows of an album page, in the Search songs filter and in the player queue,
  and a playlist or album page whose every track has a stream copy shows one on its Download button. Songs saved only
  as device files are not marked, and neither are the search All cards.
* **YouTube Music - Downloads:** Download the rest of a playlist or album that has unavailable tracks (deleted,
  private or blocked songs, shown greyed out) instead of failing the whole download. The finished message says how
  many were skipped, the Download button's check turns on when every available track has a copy, and a failed
  download now names the reason in a one-line message.
* **YouTube Music - Downloads:** Songs that have a music video also save that video's stream: its 360p picture and
  its own audio, about 10 to 12 MB for the pair, next to the song's audio copy of about 3.4 MB. The videos are found
  and saved when an album is downloaded, one at a time after the songs: each song is matched to the video with the
  same title, or with about the same length, and a song with no certain match saves none. A song downloaded on its
  own saves no video, and a playlist whose songs the server does not link to a music video saves none either. A
  video that cannot be saved never fails the song or the list. The finished message and the Stream downloads action
  count the videos and their size (for example "49 songs and 10 videos saved for local playback, 236.4 MB"),
  tapping Download on a saved list fetches the videos it is missing, and deleting the stream downloads deletes the
  videos too.
* **YouTube Music - Downloads:** A song with a saved video plays that saved stream in both display modes, online or
  offline, and the Song/Video switch is the app's own switch: it flips in place at once, with no reload, no gap in
  the sound and no change of position, and the Song display plays the sound of the video itself. A tap on any song
  in an album, a playlist or the Downloads view starts that song that way, and Next and the end of a song go on in
  the display you chose. Offline, the Song display shows the song's album cover. Songs without a saved video keep
  their audio copy, and Android Auto keeps playing the audio copies. For the saved videos to play offline, play one
  saved video online once after installing this version; the app then keeps the player settings the videos need.

## [1.33.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.32.2...v1.33.0) (2026-11-06)

### Features

* **YouTube - Navigation bar:** Add Morphe's optional floating glass capsule with an animated selected-tab
  highlight, adjustable opacity and a live size preview for height, maximum width and button spacing.
  Buttons that do not fit are hidden from the end, while the selected tab stays visible.
  Existing navigation-bar appearance stays unchanged until glass is enabled.
  The size preview shows existing tabs immediately after first enabling glass, before restarting.
  Reset restores exact defaults even for imported values between slider steps.
  With glass enabled, Hide status bar keeps the status bar hidden when returning to the app
  from another app or the miniplayer.

## [1.32.2](https://github.com/lavinhoque33/revanced-patches/compare/v1.32.1...v1.32.2) (2026-11-06)

### Bug Fixes

* **YouTube - Video quality:** Make the Shorts quality toast switch control Shorts only, and the video
  quality toast switch control regular videos only. If you previously turned off video quality toasts,
  turn off the Shorts quality toast switch too to keep Shorts toasts off; existing choices are not copied.

## [1.32.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.32.0...v1.32.1) (2026-11-06)

### Bug Fixes

* **YouTube - Settings:** Clarify quality, speed, toast, settings-button and queue-manager titles by location,
  distinguish Feed and Player flyout menus, and add Shorts quality, Shorts speed and Playback headings.
  Keep all settings and their behavior unchanged.

## [1.32.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.31.0...v1.32.0) (2026-11-06)

### Features

* **YouTube - Settings:** Add an About card above the settings sections, with the chosen settings name,
  patch and app versions, GitHub links, credits and licences, and a privacy-safe Copy debug info action.

### Bug Fixes

* **YouTube - Settings:** Keep the About card first with either icon style, and log failed About actions
  without closing settings.

## [1.31.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.30.0...v1.31.0) (2026-11-06)

### Features

* **YouTube - Video action bar layout:** Choose Default, Classic One-Row, Classic Two-Rows or Minimal layouts independently
  of the layout sent by YouTube (ported from Morphe). Existing restore selections migrate to Classic One-Row;
  the removed tablet layout toggle migrates to Classic Two-Rows and takes precedence. New installations
  use Default. Classic layouts retain the old-style More videos overlay.
  Keep Clip, Connect and other overflow actions when converting to Classic layouts.
* **YouTube - Hide action buttons:** Remove hidden buttons from every action bar layout, including
  Minimal overflow and the separate Two-Rows channel bar (ported from Morphe). Remove the obsolete
  Hide action button by index and Remix button index settings.
  Hiding the channel and Subscribe button also removes server-provided standalone channel bars.

## [1.30.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.29.1...v1.30.0) (2026-11-06)

Merged anddea/revanced-patches@dev (89104d55b, v4.4.0-dev.5).

### Features

* **YouTube - Built-in downloader:** Choose native subtitle languages and SRT or VTT for playlist downloads.
  Subtitle failures do not stop videos; the batch summary reports saved, skipped and rate-limited tracks.
  Private subtitle cues no longer enlarge the download index or its resume-position writes.
* **YouTube - Built-in downloader:** Save SponsorBlock segments with single or playlist downloads and choose
  categories below the subtitle row. The built-in player follows your category behavior, including background
  audio auto-skips and a manual skip button, without cutting the media file.
* **YouTube - Built-in downloader:** Select playlist items before queuing them, with thumbnails, durations and
  an individual video height cap or audio-only choice. Already-downloaded items start unchecked; the batch
  keeps its global quality, subtitle and SponsorBlock choices. Unavailable playlists report a failure.
* **YouTube - Captions:** Add the Captions patch (secondary caption language, caption scale, stable caption
  blocks) from upstream. Settings are under Captions.
* **YouTube - Translate live chat:** Add live chat translation with provider, language, exclusion, style and
  colour settings from upstream.
* **YouTube - Download post images:** Add a download action for community post images from upstream.
* **YouTube - Unlock queue:** Add the video queue unlock option from upstream (YouTube 20.21 or later).
  The fork's Add to queue patch is unchanged.
* **YouTube - Navigation bar:** Add the navigation bar style option, the Watch later navigation item and the
  reorderable navigation bar from upstream. The hide switches of single navigation buttons are replaced by the
  navigation bar order setting.
* **YouTube - Copy text:** Add the select text option to the fork's Copy text patch.
* **YouTube - Search comments:** Use the upstream implementation. The fork's setting key, default (off) and
  place under Player are kept.
* **YouTube - Settings:** Add the new settings indicator and the page padding fix from upstream.
* **YouTube Music - Lyrics:** Take the upstream lyrics rework (line scale, centering, providers, miniplayer
  lyrics options).
* **Translations:** Union of the fork's and upstream's strings in all languages.

### Bug Fixes

* **YouTube - Built-in downloader:** Keep the complete footer visible in landscape and at larger font sizes,
  including the playlist picker. Give the subtitle row a CC icon and the SponsorBlock settings toggle its shield icon.
  Dismissed pickers ignore late loading results, including after font-size changes.
* **YouTube Music - Track crossfade:** Match the loop-state adapter with a prefix, because the string of the
  app has a suffix. Repeat-one detection works again.
* **Both - Visual preferences icons:** Add icons for all new settings.

### Not taken from upstream

* The upstream Offline UI snapshot; the fork's newer version stays.
* The upstream LithoSpannableStringPatch and the `morphe_copy_*` keys; the fork's Copy text stays.
* The upstream Search comments default (on) and place (General).
* The Music lyrics AI strings and the upstream version, bundle and patch list files.

## [1.29.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.29.0...v1.29.1) (2026-11-04)

### Bug Fixes

* **YouTube - Feed card layout:** Keep the inline preview of a card visible. The surface that the patch draws
  behind the metadata of a card also covered the thumbnail area, so a playing video showed only the colour
  of the card. The surface now leaves the thumbnail area clear, and the card keeps its dynamic colour.
* **YouTube - Feed card layout:** Fix the empty dark box in place of an autoplaying Short in the Shorts shelf.
  A recycled row of Shorts could keep the mark of a card and get the card surface over its inline video.
  Rows of Shorts are never cards now.
* **YouTube - Feed card layout:** Keep the colour of the like, comment and save icons of the cards with buttons.
  The tint of the metadata row was set on the image view, which the app reuses for other images, so a dark
  tint of another card could stay on an icon. It is now set on the drawable and removed when the view is
  reused.

## [1.29.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.28.0...v1.29.0) (2026-11-03)

### Features

* **YouTube - Built-in player subtitles:** Add live background-opacity and custom vertical-position sliders,
  custom RGB text colours with the existing colour picker and recent colours, and seven built-in fonts.
  Appearance is remembered across restarts; existing subtitle styles migrate automatically.

### Bug Fixes

* **YouTube - Built-in player subtitles:** Fit the rounded background to the caption text instead of showing
  a full-width bar. Long cues wrap within 90% of the video width, with size-scaled padding.
  The default background is now 60% opacity instead of none; set it to 0% to remove it.

## [1.28.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.27.0...v1.28.0) (2026-11-01)

### Features

* **YouTube Music - Android Auto:** Show offline covers in the Downloaded playlists rows and their tracks.
  Playlist covers use the first ordered track's embedded artwork. Small cached images stay available
  without data; tracks without embedded artwork keep their text-only row. The Downloaded playlists and
  cold-offline Library rows use Music's white outline download glyph, aligned with the sibling Library rows.

## [1.27.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.26.0...v1.27.0) (2026-11-01)

### Features

* **YouTube Music - Android Auto:** Add a separate `Downloaded playlists` folder next to Library's Playlists.
  Play the built-in downloader's native playlists and `Not in a playlist` without a network connection, also
  after a cold start without data. Empty playlists are hidden. The default-on Miscellaneous setting requires
  `Download in app`.

## [1.26.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.25.0...v1.26.0) (2026-11-01)

### Features

* **YouTube - Built-in downloader:** Download up to five caption tracks with a video, including
  auto-translated ones, as SRT or VTT files in `Movies/RVX/Subtitles`. The built-in player shows them with
  a CC menu for track, size, color, background and position. A subtitle failure never fails the video, and
  a rate limit from YouTube names the language that was skipped. Auto-translations prepare a visitor
  session first and can take about a minute.

### Bug Fixes

* **YouTube - Built-in downloader:** The expanded Downloads search pill fills the toolbar up to the
  overflow menu, and the back arrow and overflow icon keep the same foreground color as the title.
* **YouTube - Shorts custom actions:** Show `Download` instead of `External downloader` when the built-in
  downloader is enabled, including the queue manager and player download button accessibility label.
  Keep the download arrow icon and resolve the label when opening the menu.

## [1.25.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.24.0...v1.25.0) (2026-10-31)

### Features

* **YouTube - Visual preferences icons:** The `YouTube` style shows icons only on rows that open a
  settings screen. Leaf settings align with screen-entry rows when present; screens without icons
  use the stock no-icon spacing. The RVX entry uses YouTube's magic wand where available.
* **YouTube - Built-in downloader:** The Downloads search field is a rounded, filled pill without an inner
  magnifier, and the toolbar search icon matches the bold settings glyph. The item menu, sort, playlist
  input and confirmation dialogs follow the app's background and text colors, including custom themes.
* **YouTube - Toolbar components:** Add `Show channel search dialog` to choose whether the toolbar
  search button asks to search the channel or opens normal YouTube search. The separate `Search channel`
  button is unchanged. WebView channel search is available only while the dialog is enabled.

## [1.24.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.23.0...v1.24.0) (2026-10-30)

### Features

* **YouTube - Visual preferences icons:** The new `YouTube` icon style uses the app's own rounded
  settings icons where a counterpart exists. Other rows keep rounded RVX icons with stock-sized
  geometry and spacing. Apps without the rounded YouTube family use rounded RVX icons throughout.
  The existing icon styles and YouTube Music are unchanged.

## [1.23.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.22.1...v1.23.0) (2026-10-29)

### Features

* **YouTube and YouTube Music - Settings:** The color picker keeps the eight most recent applied colors,
  including the color being replaced, shared across color preferences within each app. Tap a swatch to
  select it before pressing OK, scroll the swatches to see more, or use `Clear history` to remove them.
  Reopening the picker also keeps its hue and saturation/value controls in sync with swatch and hex input.

## [1.22.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.22.0...v1.22.1) (2026-10-29)

### Bug Fixes

* **YouTube - Feed video actions:** The Watch later button returns when scrolling back up the feed,
  including cards whose thumbnail or menu mounts after their layout.

## [1.22.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.21.1...v1.22.0) (2026-10-29)

### Bug Fixes

* **YouTube and YouTube Music - Visual preferences icons:** `Bold (stock size)` uses the weight calibrated against native Settings on the Moto. Wide and tall artwork has a safe inset inside its 24 dp slot instead of touching the edges. The RVX entry in YouTube Settings lines up with the stock rows, including the icon and label; Music branding icons keep the native slot instead of shifting left. The `Regular` and larger `Bold` preference glyphs keep their existing weight and geometry.
* **YouTube and YouTube Music - Visual preferences icons:** The patch options now explain that icons inside RVX sub-settings require `Apply to all settings menu` to be true, even when a bold style is selected. A patch manager can remember a previous false value.

### Features

* **YouTube and YouTube Music - Visual preferences icons:** `Bold` and `Bold (stock size)` now also thicken the back arrow and search icon in the RVX settings toolbar, including sub-settings and search. `Regular` and the app's native toolbar icons stay unchanged.
* **YouTube - Feed card layout:** `Dynamic card colors` also tints the recommendation cards under the player, including the title backgrounds drawn inside Litho and the channel row. They keep the same card corners and spacing; the player, comments and engagement panels are unchanged.

## [1.21.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.21.0...v1.21.1) (2026-10-28)

### Bug Fixes

* **YouTube and YouTube Music - Visual preferences icons:** `Bold (stock size)` rows use the spacing of the app's own settings: the icon and the text sit where they do in the stock Settings screen, including the SponsorBlock settings. `Regular` and `Bold` keep their current spacing.

## [1.21.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.20.0...v1.21.0) (2026-10-28)

### Features

* **YouTube - Return YouTube Dislike:** Added `Morphe-style dislike pill`. It puts the dislike count beside the dislike icon, with one divider and no dot. Off by default, so the current wide pill stays unchanged.

Merged anddea/revanced-patches `dev` (4.4.0-dev.3). The fork's built-in downloader, offline library and YouTube Music downloads keep their current behaviour; anddea's copies of them (#1883, #1884) were made from an older state of this fork.

* **YouTube:** New `Feed video actions` patch: a Watch later button on the thumbnails of feed videos, and tapping and holding anywhere on a feed video opens its menu. It reuses the fork's feed card tracking of `Feed view count`.
* **YouTube - SponsorBlock:** Segments are skipped in Shorts too.
* **YouTube Music - Downloads:** The Download button of an album downloads the album, like a playlist.
* **YouTube:** Changes from anddea: `Ambient mode control` can force Ambient mode on; the video quality chosen in the quality menu is kept while a SABR stream plays; translucent navigation bar fixes (the Shorts player with `Hide Shorts navigation bar`, the keyboard, and a crash on Android 12 and 13 while the player is dragged to the miniplayer); the saved value of a setting that has no option in the patched app (version-gated, or its patch excluded) is reset to its default; `Miniplayer` type `Phone` is renamed `Minimal` (saved values are migrated); Voice-over translation updates for the Edge TTS voices.
* **YouTube Music - Lyrics:** anddea's rework: more romanized scripts (Cyrillic, Greek, Armenian, Georgian, Cantonese and others) and a setting to clear the lyrics cache.

## [1.20.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.19.1...v1.20.0) (2026-10-28)

### Features

* **YouTube - Visual preferences icons:** Every RVX setting has an icon now. The settings that had none or a blank space, such as `Card corner radius` and `Dynamic card colors`, show a matching icon in `Regular` and `Bold`.
* **YouTube Music - Visual preferences icons:** The RVX sub-settings (Lyrics, Scrobbling, Player, SponsorBlock, Ads, Return YouTube Dislike, Account, Crossfade and the others) have icons now.
* **YouTube and YouTube Music - Visual preferences icons:** Added the icon style `Bold (stock size)`. It draws the bold icons at the size of YouTube's own settings icons (24 dp) instead of 48 dp.
* **YouTube and YouTube Music - Visual preferences icons:** The patch prints a warning when an RVX setting has no icon, so a new setting is not forgotten.

## [1.19.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.19.0...v1.19.1) (2026-10-27)

### Bug Fixes

* **YouTube - Feed card layout:** The `Dynamic card colors` tint now covers the whole card below the thumbnail, the channel row included, instead of only the title area. It also stays on the channel row when a card is scrolled under the top bar.
* **YouTube - Feed card layout:** Mixes are cards now, with the card background, the rounded corners and the same 12 dp gaps as the other cards, instead of blending into the page with a longer gap below.
* **YouTube - Feed card layout:** Hidden items, such as brand video ads and the placeholders of a loading feed, no longer add a gap of their own.
* **YouTube - Built-in downloader:** The speed button of the offline player uses the Sharp speed icon, so it is the same size as the aspect button and the other player buttons.
* **YouTube - Built-in downloader:** The codec, the bitrate and the format ID of the offline library cards use the normal secondary text color instead of green.

## [1.19.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.18.1...v1.19.0) (2026-10-26)

### Features

* **YouTube - Feed card layout:** Added `Dynamic card colors` (Feed, on by default). Each video card gets a background tinted with a color taken from its thumbnail, like the stock app, in light and dark themes. Turn it off to keep the plain card color.
* **YouTube - Feed card layout:** Added `Card corner radius` (Feed, 0 to 28 dp, default 12). It sets the corners of the cards, the Shorts and the video that plays inside a card. A restart applies it.

### Bug Fixes

* **YouTube - Feed card layout:** The Shorts in the feed are rounded and clipped cleanly in the card, without dark wedges at the corners or between the rows.
* **YouTube - Feed card layout:** The gaps between the items of the feed are 12 dp everywhere: between video cards, before a Shorts shelf and after it, and across hidden items such as banners and the chips shelf. The space between the rows inside a Shorts shelf is unchanged, and a few hidden items that the patch does not know can still add extra space. Not applied on YouTube 20.05.46, which keeps its own spacing.

## [1.18.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.18.0...v1.18.1) (2026-10-26)

### Bug Fixes

* **YouTube - Player icon style:** The always repeat overlay button now follows `Player icon style` (Fluent, Phosphor, Phosphor Light, Phosphor Fill, Phosphor Duotone, Ionicons, Sharp and Custom). The selected state keeps its highlight color. Automatic, Thin and Bold keep the original icon.
* **YouTube - Player icon style:** The `Minimal bar` and `Minimal bar 2` miniplayer types now use the chosen style for the play, pause and close buttons, and the miniplayer play, pause, replay and close icons are replaced wherever the app sets them, not only in one place.
* **YouTube - Player icon style:** The Picture-in-picture button now has its own Ionicons icon instead of the default bold one.
* **YouTube - Player icon style:** Custom icon packs made for Morphe now work for the Reload video, video scale (fit, stretch, zoom), speed, mute, and download buttons: their Morphe file names (for example `morphe_reload_video_button`) are accepted. A file with the fork's own name wins when both are in the pack.
* **YouTube - Visual preferences icons:** `Notification media controls`, `Download options` and both Voice over translation provider screens now have an icon.
* **YouTube - Feed flyout:** The `Add to RVX queue`, Picture-in-picture and similar flyout rows added by RVX use the bold icon of the app's own flyout rows on YouTube 21.12 and later, so they match the other icons even when `Disable bold icons` is on.

## [1.18.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.17.0...v1.18.0) (2026-10-25)

### Features

* **YouTube - Built-in downloader:** The offline player has an aspect ratio button that cycles through Fit (letterboxed, the default), Stretch, Zoom (cropped) and Original (100%, the native pixel size). The chosen mode is shown in a toast, applies again after turning the device and to the next video, and is remembered across app restarts. The button is hidden for audio-only downloads.
* **YouTube - Built-in downloader:** The download cards in the offline library show the technical details of the file in the accent color: the codec and the format ID of a video (`1080p60 · 74 MB · VP9 · id: 303`) and the bitrate and the format ID of an audio download (`Opus · 5,8 MB · 132kbps · id: 251`). Audio downloads are named `Opus` or `M4A`, and the resume position moves to a line of its own. Downloads from before this version keep their old text.

### Bug Fixes

* **YouTube - Built-in downloader:** The offline player and YouTube no longer play over each other. Starting a video pauses the offline player, and starting an offline track pauses the video; silent feed previews leave the offline track alone, while Shorts pause it like any other video. The offline player also gives up the audio focus when it is paused, so other apps can play, and a pause during a short focus loss (such as a call) no longer resumes it later.
* **YouTube - Built-in downloader:** The back, speed and aspect buttons of the offline player can be tapped in landscape again; they sat on the screen edge where the system swallowed the taps.

## [1.17.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.16.1...v1.17.0) (2026-10-25)

### Features

* **YouTube - Visual preferences icons:** Added icons to about 290 more settings and an empty icon to about 60 of their sub options, so the rows line up. This covers the new settings of the Feed, Player (including fullscreen, seekbar, haptic feedback and swipe controls), Comments, Video description, Ads, General, Navigation bar, Toolbar, Return YouTube Dislike, SponsorBlock, Gemini, Voice Over Translation, Spoof video streams and Proxy screens, plus the built-in downloader options. The icons follow the `Icon style` option (Regular or Bold) of the patch.

### Bug Fixes

* **YouTube - Miniplayer:** On 21.30 and newer, the feed no longer goes black when the player is minimized with animations on (`Force animations`), because the home keeps the layout of the minimized player. Ported from Morphe.
* **YouTube - Miniplayer:** On 21.30 and newer, the maximize animation of the miniplayer is kept on while horizontal drag is enabled, which stops the glitch when the miniplayer is maximized. Ported from Morphe.

## [1.16.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.16.0...v1.16.1) (2026-10-25)

### Features

* **YouTube - Player icon style:** The speed, mute and download buttons of the `Overlay buttons` patch now follow the `Player icon style` too (Fluent, Phosphor, Phosphor Light, Phosphor Fill, Phosphor Duotone, Ionicons, Sharp and Custom). The Automatic, Thin and Bold styles keep the icons of the patch's `Icon type` option.
* **YouTube - Player icon style:** The miniplayer's play, pause, replay and close buttons now follow the `Player icon style` (Fluent, Phosphor, Phosphor Light, Phosphor Fill, Phosphor Duotone, Ionicons, Sharp and Custom). The Automatic, Thin and Bold styles keep the original miniplayer icons.

### Bug Fixes

* **YouTube - Player buttons:** `Hide player control buttons background` now also removes the circle behind the fullscreen button.
* **YouTube - Shorts icon style:** The `Shorts icon style` now also works on devices that install YouTube from split APKs, where the Shorts action buttons kept their original icons.

## [1.16.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.15.0...v1.16.0) (2026-10-25)

### Features

* **YouTube - Player icon style:** Added a `Player icon style` setting (Player buttons) that changes the look of the player icons: Automatic (default, unchanged), Thin, Bold, Fluent, Phosphor, Phosphor Light, Phosphor Fill, Phosphor Duotone, Ionicons or Sharp, plus a `Custom` style when the patch option `Custom icons` points to a zip file or folder with your own icons. It restyles the previous, play, pause, next and replay buttons, the settings, captions, cast, close and fullscreen buttons, and the Picture-in-picture, Reload video, Save to Watch later and video scale buttons. A new style applies after restarting the app. Ported from Morphe.

### Bug Fixes

* **YouTube - Player buttons:** The Picture-in-picture, Reload video, Save to Watch later and Video delay icons (and the SponsorBlock buttons) are no longer drawn thin next to the bold cast, captions and settings icons when `Disable bold icons` or `Restore old YouTube settings screen` is on. They now follow the player's own thin or bold buttons (`Restore old player button style`) instead of the settings screen style.

## [1.15.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.14.0...v1.15.0) (2026-10-24)

### Features

* **YouTube - Built-in downloader:** VP9 qualities are now offered at every resolution, from 144p to 8K.
* **YouTube - Built-in downloader:** Added `Download options` with switches for the H.264, VP9 and AV1 video codecs and the Opus and AAC audio formats (all on by default). They apply to the quality picker and to playlist downloads; when every video codec is off, all codecs are used and the picker says so.
* **YouTube - Built-in downloader:** Added a `Lowest quality` and `Highest quality` setting (144p to 4320p by default) that limit the qualities in the picker and the limits offered for playlist downloads.
* **YouTube - Built-in downloader:** The picker offers the `1080p Premium` stream (enhanced-bitrate VP9) when YouTube serves it, saved as WebM with Opus audio.
* **YouTube - Built-in downloader:** Added audio-only downloads as Opus (Ogg) or M4A, with title, channel and thumbnail tags. They are listed in the offline library and play in the built-in player.
* **YouTube - Built-in downloader:** Added a `Show format IDs` setting (off by default) that shows `id: <itag>` for each format in the picker.
* **YouTube - Built-in downloader:** Videos and audio are saved to separate folders, `Movies/RVX/Video` and `Music/RVX/Audio` by default, which can be changed in `Download options`. Downloads in the old `Movies/RVX` folder stay in the library.
* **YouTube - Built-in downloader:** Added a thumbnail-only download to `Pictures/RVX/Thumbnails` and a `Save thumbnail with downloads` setting (off by default) that also applies to playlist downloads.
* **YouTube Music - Fade in and fade out:** Added a `Fade in and out` screen next to Crossfade in the Player settings, with a `Fade in` and a `Fade out` switch (both off by default) and a duration for each (1-30 seconds, 3 by default, counted in track time). The fade-in raises the volume from silence over the first seconds of every track, also after a repeat-one loop or a seek to the start; the fade-out lowers it over the last seconds of a track with a known length (not live streams). Pausing, seeking and skipping never leave the volume low, a track shorter than both fades shortens them in proportion, and the effects are not used while Crossfade is on, as Crossfade already blends the tracks.

### Bug Fixes

* **YouTube, YouTube Music:** Fix patching failing on Android 14 and older with `NoSuchMethodError: List.removeFirst()`. The patch code called a method that Android only has from version 15, so the patcher crashed in Morphe Manager when it ran on the phone.

## [1.14.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.13.0...v1.14.0) (2026-10-24)

### Features

* **YouTube - Hide comments components:** Added `Hide 'No comments yet' message`. Ported from Morphe.
* **YouTube - Hide comments components:** Added a `Hide live chat scroll to bottom button` setting (off by default) that hides the button that jumps to the newest message in live chat. Ported from Morphe.
* **YouTube - Navigation bar:** Added a `Disable toolbar navigation tabs` setting (on by default) that keeps Subscriptions in the navigation bar when YouTube moves it to a tab at the top of Home. Needs YouTube 21.35 or newer; on older versions it is skipped with a warning. Ported from Morphe.
* **YouTube - Return YouTube Dislike:** Added two settings (off by default) that show the like count and the like percentage on the right side of feed video thumbnails, using the Return YouTube Dislike API. Ported from Morphe.
* **YouTube Music - Playback speed:** Added a `Playback speed` slider (25-300%, in Video settings) that sets the speed used for all tracks, and applies a changed value within about a second while a track is playing. At 100% the app's own speed, such as the podcast speed, is kept. `Change pitch with speed` now follows the slider too and also takes effect right away. Ported from Morphe.
* **YouTube - Add to queue:** Added Feed settings that make the feed flyout `Play next in queue` open the RVX queue (on by default), add an `Add to RVX queue` flyout item (on by default), or use a `Premium-style queue` (off by default) that lives on the device, plays the queued videos one after another on its own, and has a queue sheet with drag reordering (also opened from the Save to Watch later player button). When the patch is applied and one of its queue options is on, it takes over the flyout queue entry, and the older `Override Play next in queue` setting of Hook download actions only applies when they are off. It needs YouTube 21.05 or newer; on older versions it is skipped with a warning. Ported from Morphe.

## [1.13.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.12.0...v1.13.0) (2026-10-24)

### Features

* **YouTube Music - Android Auto:** Added a patch (on by default, ported from Morphe) that restores the Home recommendations, all Library collections (Last played, Playlists, Albums, Songs, Artists, Subscriptions, Podcasts and uploads), search with playable results, and a Podcasts tab in Android Auto, and bypasses the certificate checks. It replaces `Restore Android Auto playlists`, which is removed: the Library playlists, their artwork and the reload after changes on the phone are part of the new patch. It needs YouTube Music 9.15 or newer; on older versions it is skipped with a warning, so the Library playlists page is empty there again, and `Certificate spoof` still lets Android Auto connect.

## [1.12.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.11.0...v1.12.0) (2026-10-24)

### Features

* **YouTube - Video delay:** Added a player button and dialog (and a setting, 0-5000 ms) that delay the video to keep it in sync with laggy Bluetooth audio. Ported from Morphe.
* **YouTube - Skip live Shorts:** Added an option to automatically skip live streams in the Shorts feed. Ported from Morphe.
* **YouTube - Force animations:** Added an option to always turn on or off the app animations that YouTube can turn off. Ported from Morphe.
* **YouTube - Search comments:** Added an option (off by default) that adds a search button to the comments panel to filter the loaded comments. Ported from Morphe.
* **YouTube - Channel search:** Added an option (off by default) that adds a button to channel pages to search for videos inside that channel. Ported from Morphe.
* **YouTube - Feed card layout:** Added a Feed setting to keep the feed as YouTube sends it (default), or to show feed videos in the classic layout, as cards, or as cards with like, comment and save buttons. Ported from Morphe.
* **YouTube - Feed view count:** Added a Feed setting (off by default) to show the view count at the bottom left of feed video thumbnails instead of below the title. Ported from Morphe.
* **YouTube - Shorts icon style:** Added a Shorts setting to change the style of the Shorts action button icons (Fluent, Phosphor, Phosphor Light, Phosphor Duotone, Ionicons, Sharp). Ported from Morphe.
* **YouTube - Media notification controls:** Added options to disable the seekbar, hide the Previous & Next buttons, or make them seek by a set number of seconds in the media notification, lock screen and headphone controls. Ported from Morphe.
* **YouTube - Hook download actions:** Added a `Quick download menu` setting (off by default). With YTDLnis or YTindir as the video downloader, the download buttons show a Video / Audio / All options menu. Video and audio are queued in the background with the downloader's default settings. Idea from Morphe.
* **YouTube / YouTube Music - Network proxy:** Added a patch (off by default) to route the app's network requests through an HTTP or HTTPS proxy, with optional authentication and direct fallback. Needs YouTube 20.47+ or YouTube Music 9.15+. Ported from Morphe.
* **YouTube Music - Play albums songs:** Added an option to play the song version of album tracks instead of their music videos (needs `Spoof video streams`). Ported from Morphe.
* **YouTube Music - Enable exclusive audio playback:** Added a patch that allows audio-only playback for content that is marked as audio-only unavailable. Ported from Morphe.
* **YouTube Music - Jam queue sharing:** Added a patch (the setting is off by default) that shares the host queue and playback controls through the Jam Layer companion app. Needs YouTube Music 9.00+. Ported from Morphe.

## [1.11.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.10.4...v1.11.0) (2026-10-24)

### Features

* **YouTube - Built-in downloader:** A playlist can be downloaded with the built-in downloader. The offline library has a new `Download playlist` button: paste a playlist link or id (a copied playlist link is filled in), then pick a maximum quality (Best available, 1080p, 720p, 480p, 360p). YouTube's own playlist download button and `Download playlist` menu entry also start it where YouTube shows them (YouTube shows them only to some accounts). Each video gets the best quality up to the limit, resolved when its turn comes so long playlists do not outlive their stream links. Videos you already downloaded are skipped, and a playlist shows one summary notification at its end instead of one per video. The download notification shows the place in the playlist and has a `Cancel all` action, and the offline library has a `Cancel all` button. Run the download again after a failure: the finished videos are skipped and the failed ones retried. The queue is kept in memory, so closing the app ends it.

## [1.10.4](https://github.com/lavinhoque33/revanced-patches/compare/v1.10.3...v1.10.4) (2026-10-23)

### Features

* **YouTube Music - Visual preferences icons:** New `Icon style` patch option, `Regular` (default) or `Bold`. `Bold` draws the settings menu icons, the RVX sub-settings icons and the RVX entry with a heavier line weight, like the YouTube patch (#13).

### Bug Fixes

* **YouTube Music - Crossfade:** With `Crossfade on auto-advance` on, `Repeat one` no longer skips to the next track on YouTube Music 9.40+. The repeat state was reset by playback and shuffle events that share the same callback on these versions. Ported from Morphe (MorpheApp/morphe-patches#3916) (#14).

## [1.10.3](https://github.com/lavinhoque33/revanced-patches/compare/v1.10.2...v1.10.3) (2026-10-20)

### Features

* **YouTube - Built-in downloader:** A tap on a download in the offline library (or on the download finished notification) now opens the video in YouTube's own player, so comments, related videos, SponsorBlock, Return YouTube Dislike and the other player buttons work for it. The downloaded file is played, not the stream. YouTube's video page needs the internet: without a connection, for a file this device cannot decode, or with `Play downloads in YouTube's player` off, the built-in player opens as before. The long-press menu of a download has a `Play in built-in player` entry. The resume position is saved while YouTube's player plays the file.

## [1.10.2](https://github.com/lavinhoque33/revanced-patches/compare/v1.10.1...v1.10.2) (2026-10-20)

### Bug Fixes

* **YouTube - Player buttons:** Long video titles no longer run under the Save to watch later, Reload video, Picture-in-picture and SponsorBlock overlay buttons. YouTube rewrote the title's end constraint at runtime, which dropped the added buttons from it (#9).

## [1.10.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.10.0...v1.10.1) (2026-10-20)

### Bug Fixes

* **YouTube - Built-in downloader:** The offline library and player now use YouTube-style icons (search, sort, play, pause, next, previous, speed, rotate, back) and a red seekbar that follows `Custom seekbar color`. The sort and playback speed menus show a check mark on the selected row instead of radio buttons, and the "Downloads" title is centered with the back arrow (#8).
* **YouTube - Visual preferences icons:** `Icon style: Bold` now also applies to the RVX entry in the YouTube settings (#8).

## [1.10.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.9.0...v1.10.0) (2026-10-20)

### Features

Merged anddea/revanced-patches `dev` (4.4.0-dev.2). Where both repositories carried the same feature ported from Morphe, anddea's implementation replaces this fork's copy, so the settings of these features reset to their defaults:

* **YouTube:** `Disable auto feed refresh`, `Picture-in-picture button` (replaces the PiP overlay button), `Preferred caption language` (replaces `Caption language`) and `DeArrow` (replaces `Alternative thumbnails` and its DeArrow titles).
* **YouTube - Swipe controls:** `Volume boost`.
* **YouTube - Hide feed components:** `Hide live streams`.
* **YouTube & YT Music:** `Skip silence`.
* **YouTube:** `Restore original titles` now uses anddea's reworked implementation.

The fork's `Copy text` is kept (anddea's version does not apply on YouTube 20.05.46), so its settings are unchanged.

## [1.9.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.8.0...v1.9.0) (2026-10-17)

### Features

Ported from Morphe (MorpheApp/morphe-patches):

* **YouTube - Alternative thumbnails:** Add "DeArrow titles": replaces clickbait titles with DeArrow's community titles, set per screen (Home, Player playlists & recommendations, Search results, Subscriptions, You), with an optional DeArrow icon and a "Casual mode" that keeps the original title when enough DeArrow users prefer it. When "Restore original titles" is also on, a DeArrow title is used if the video has one, otherwise the original title.
* **YouTube:** Add `Disable continue watching prompt` patch: autoplay keeps going instead of pausing with a "Continue watching?" prompt after a period of inactivity (RVX → Player).
* **YouTube - Overlay buttons:** Add a picture-in-picture button to the video player (RVX → Player → Player buttons).
* **YouTube:** Add `Caption language` patch: a preferred caption language (creator subtitles first, then a track in that language, then an auto-translated track) and additional auto-translate languages (RVX → General). Choosing a track in the captions menu still wins for that video.

## [1.8.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.7.0...v1.8.0) (2026-10-17)

### Features

Ported from Morphe (MorpheApp/morphe-patches):

* **YouTube Music:** Add `Scrobbling` patch: sends played tracks to ListenBrainz (user token) and Last.fm (username/password login), with optional "Now Playing" status, "love" on like for Last.fm, minimum duration and scrobble delay sliders, and metadata cleanup. Settings are in the new RVX → Scrobbling screen.
* **YouTube Music:** Add `Playlist track tap action` patch: tapping a track in a playlist or album can play only that track or add it to the queue, instead of replacing the queue with the whole playlist (RVX → Player).
* **YouTube Music:** Add `Enable audio/video switch` patch: the Song side of the Song/Video switch in the player swaps the current track between its song and official music video versions (RVX → Player; YouTube Music 9.00 and newer). Switching turns shuffle off.
* **YouTube Music - Video playback:** Add "Change pitch with speed" setting: pitch rises and falls with the playback speed. It applies on the next speed change or track.

## [1.7.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.6.0...v1.7.0) (2026-10-17)

### Features

* **YouTube Music - Downloads:** With in-app downloads on, a playlist's or album's Download button downloads every track (all continuation pages, in order, duplicates kept) and saves it as a native local playlist. Library/account Downloads opens YouTube Music's own Device files library, and its own local-file player plays the tracks offline, signed out, without Premium. Songs are saved to `Music/RVX` as `Title - Artist` with the title, artist, album and cover YouTube Music shows for the track embedded in the file, so the Device files library lists them under their real artist and album: Opus streams are repackaged without re-encoding as `.ogg`, AAC streams as tagged `.m4a`. Tracks without an album on YouTube Music (e.g. music videos) get no album tag, and Android lists them under the folder name. A playlist is only saved once every track has finished; if a track is unavailable the download fails, completed songs are kept and any earlier copy of the playlist stays. Songs already downloaded are reused, and existing in-app downloads are migrated, with their saved titles, artists and covers, without downloading them again. Turning the option off restores stock behavior.
* **YouTube Music - Downloads:** Music's native Device files library and player replace the patch's own Downloads screen and offline player.
* **YouTube Music - Downloads:** Signed-in accounts without Premium: the playlist Download button now starts the native download instead of the "Get Music Premium" sheet, Account → Downloads opens Device files, and playlists you own no longer fail on their "Add a song" row.
* **YouTube Music - Downloads:** A "Not in a playlist" native playlist lists every downloaded song that is in no other playlist (including playlists you make in Device files), newest first. It updates after each download and when Music opens, and is removed when empty.
* **YouTube Music - Downloads:** A playlist download no longer leaves a stuck "Downloading track N of M" notification when its songs were already downloaded.

## [1.6.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.5.1...v1.6.0) (2026-10-16)

### Features

Ported from Morphe (MorpheApp/morphe-patches):

* **YouTube - Hide comments components:** Add "Hide Menu button", "Hide Translate button", "Hide Dislike button" and "Minimal comments button" settings.
* **YouTube - Hide feed components:** Add "Hide History shelf", "Hide live streams" and "Hide channel names in subscribed channels bar" settings.
* **YouTube:** Add `Disable auto feed refresh` patch, which stops the feed from reloading on its own when returning to the app.
* **YouTube - Hide action buttons:** Add "Hide channel and Subscribe button" and "Hide Subscribe button" settings for the video action bar.
* **YouTube - Description components:** Add "Hide 'Ask Gemini' button" setting for the Ask panel.
* **YouTube - Hide layout components:** Add "Hide Help & feedback in menus" setting for the app bar's three-dot menus.
* **YouTube - Navigation bar components:** Add "Hide new content dot" setting.
* **YouTube:** Add `Hide status bar` patch; swipe down from the top edge to show the status bar temporarily.
* **YouTube - SponsorBlock:** Show each category's skip behavior in its summary in the settings.
* **YouTube Music - Hide layout components:** Add "Hide podcast episode Download button" setting; "Hide floating button" also hides the Library tab's "New" button in newer layouts.
* **YouTube Music:** Add `Force portrait orientation` and `Media notification controls` (hide previous/next buttons, disable the seekbar) patches.
* **YouTube:** Add `Copy text` patch; tap and hold the video title or a comment to copy it (MorpheApp/morphe-patches#3592).
* **YouTube - Swipe controls:** Add a "Volume boost" setting; swiping the volume up past its maximum boosts it with a `LoudnessEnhancer`, which can distort loud audio (MorpheApp/morphe-patches#3412).
* **YouTube/YouTube Music:** Add `Skip silence` patch with a selectable minimum pause length, which automatically skips silent pauses in audio playback (MorpheApp/morphe-patches#3467).

## [1.5.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.5.0...v1.5.1) (2026-10-15)


### Bug Fixes

* **YouTube - Hook download actions:** Fix "Replace Downloads page" still opening YouTube's empty native Downloads page from the "Downloads" row in the You tab's library list (lavinhoque33/revanced-patches#7); that row uses a dedicated Downloads page command instead of a browse endpoint, so the command resolver now replaces every entry to the Downloads page with the offline library ([411834a](https://github.com/lavinhoque33/revanced-patches/commit/411834ae1597256370ea386a19fc47ba1f45aa30))


### Features

* **YouTube - Force system font:** Add a patch, ported from Morphe (MorpheApp/morphe-patches#3579), with a setting in RVX → General that shows the app with the device font instead of YouTube Sans; requires an app restart (lavinhoque33/revanced-patches#4) ([365ce0c](https://github.com/lavinhoque33/revanced-patches/commit/365ce0ccca356e30c1302312e98ac9c625bb430d))
* **YouTube - Visual preferences icons:** Add an "Icon style" patch option with a Bold style that draws the settings menu icons with a heavier line weight (lavinhoque33/revanced-patches#4) ([365ce0c](https://github.com/lavinhoque33/revanced-patches/commit/365ce0ccca356e30c1302312e98ac9c625bb430d))

## [1.5.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.4.2...v1.5.0) (2026-10-15)


### Bug Fixes

* **YouTube - Theme:** Apply custom palettes to newer baseline menu, text and chip colors while preserving stock foreground shades when foreground theming is disabled ([6f7808f](https://github.com/lavinhoque33/revanced-patches/commit/6f7808f704b2d978cd58d6e6d3c10986bde5a7a0))
* **YouTube - Hook download actions:** Speed up built-in offline downloads with a shared six-connection video/audio pool, reusable connections and bounded ranges with coalesced cache writes; resume failed ranges without decreasing progress and promptly stop cancelled transfers ([db0e088](https://github.com/lavinhoque33/revanced-patches/commit/db0e0889b43e37413e465e2c892eed7976ad460c))
* **YouTube Music - Downloads:** Speed up in-app audio downloads with bounded 8 MiB ranges shared by up to six reusable connections instead of four uncapped ranges (long tracks over ~40 MiB were throttled by the server), coalesced cache writes and immediate abort of all connections when a range fails; resumed ranges keep progress from decreasing ([db0e088](https://github.com/lavinhoque33/revanced-patches/commit/db0e0889b43e37413e465e2c892eed7976ad460c))
* **YouTube Music - Downloads:** Fix in-app downloads failing with "Download failed" when googlevideo refuses every range past the first ~1 MB of the default `VISIONOS` client's stream with HTTP 403; the download now falls back to the next client's stream ([db0e088](https://github.com/lavinhoque33/revanced-patches/commit/db0e0889b43e37413e465e2c892eed7976ad460c))
* **YouTube Music - Downloads:** Fix downloaded songs not playing on root (mounted) installs ("Unable to start service ... OfflinePlaybackService ... not found"); the offline player now runs in YouTube Music's own `BackgroundPlayerService` (mediaPlayback) instead of a service the patch added to the manifest, so the manifest is no longer modified ([811d8dc](https://github.com/lavinhoque33/revanced-patches/commit/811d8dc39d19f20ecb41be19fbad4939ebe2604b))
* **YouTube Music - Downloads:** Fix the three-dot menu Download row doing nothing with in-app downloads on; the row is now routed to the in-app downloader without also needing the separate "external downloader in flyout menu" setting ([811d8dc](https://github.com/lavinhoque33/revanced-patches/commit/811d8dc39d19f20ecb41be19fbad4939ebe2604b))
* **YouTube - Hook download actions:** Make the merge step of the built-in offline downloader much faster (a 783 MB 960p60 video took ~27 s on a Galaxy S23, now a few seconds): the fragmented DASH video and audio are rebuilt into a progressive MP4 by copying the sample data in large blocks instead of feeding every sample through `MediaMuxer`, and the result is written straight into the `Movies/RVX` item instead of the cache and copied again. Files the new path does not handle still use `MediaMuxer` ([007c8d3](https://github.com/lavinhoque33/revanced-patches/commit/007c8d3437b96e80624bd4a0d6a6971cb9ee041f))
* **YouTube - Hook download actions:** Fix AV1 downloads playing a grey picture with audio only in the offline player on devices without a hardware AV1 decoder (e.g. some tablets); the quality picker now marks AV1 streams the device cannot decode with an orange "[can't play on this device]" note (they stay downloadable for other devices), and the offline player shows a message when such a file is opened ([007c8d3](https://github.com/lavinhoque33/revanced-patches/commit/007c8d3437b96e80624bd4a0d6a6971cb9ee041f))
* **YouTube - Hook download actions:** Fix quality labels in the built-in download picker, the saved library and the offline player for videos that are not 16:9 (e.g. 1920x960 showed "960p60" and 2560x1280 showed "1280p" where YouTube says 1080p60 and 1440p; vertical Shorts showed "1920p"); the label, HD/2K/4K badge and sort order now follow YouTube's own quality label, while decoder checks still use the real picture size ([007c8d3](https://github.com/lavinhoque33/revanced-patches/commit/007c8d3437b96e80624bd4a0d6a6971cb9ee041f))


### Features

* **YouTube - Hook download actions:** Offer VP9/WebM (Opus audio) downloads, saved as `.webm`, for qualities that have no H.264 and no AV1 the device can play (e.g. 1440p and 4K on devices without hardware AV1); only shown when the device has a hardware VP9 decoder for the stream. The WebM merge is a pure-Java remux (cues for seeking, Opus pre-skip kept) that takes seconds instead of over a minute for a 2 GB file; the platform muxer remains as a fallback ([007c8d3](https://github.com/lavinhoque33/revanced-patches/commit/007c8d3437b96e80624bd4a0d6a6971cb9ee041f))

## [1.4.2](https://github.com/lavinhoque33/revanced-patches/compare/v1.4.1...v1.4.2) (2026-10-12)


### Bug Fixes

* **YouTube - Return YouTube Dislike:** Show the separator and dislikes on the old video action bar on YouTube 21.39 ([d9957cf](https://github.com/lavinhoque33/revanced-patches/commit/d9957cf3b1a2f9a50b5c06de7b7364e7a121d52b))
* **YouTube - Voice over translation:** Unblock finished livestreams and resume video when translation is unavailable ([9b2b192](https://github.com/anddea/revanced-patches/commit/9b2b19296a963c1eea346c8cb63519c7833bbace))


### Features

* **YouTube:** Add `Playback buffer` patch ([c13a079](https://github.com/anddea/revanced-patches/commit/c13a0793b88e04d66e609a5f393d80cb7d39c7f8))
* **YouTube:** Add `Restore original titles` patch ([4578bf9](https://github.com/anddea/revanced-patches/commit/4578bf974b3ab1dedf4ca9d5373f74c9a927c93c))
* **YouTube:** Enable `Spoof video streams` and disable `PoToken provider` by default ([e132606](https://github.com/anddea/revanced-patches/commit/e132606016c2ef3b46c32cf297fcbff5063979d4))
* **YouTube - Seekbar components:** Add double tap gesture to show remaining time with timestamp info enabled ([18810e4](https://github.com/anddea/revanced-patches/commit/18810e45372236f97311bbfccd0597fc5b315528))
* **YouTube Music - Third-party lyrics:** Search and prompt ([55aa921](https://github.com/anddea/revanced-patches/commit/55aa9210f76392aab29b1765915410fb5641fdcc))

## [1.4.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.4.0...v1.4.1) (2026-10-11)


### Bug Fixes

* **YouTube - Overlay buttons:** Keep the player controls above the seekbar on YouTube 21.39 ([47f6b46](https://github.com/lavinhoque33/revanced-patches/commit/47f6b467e37dd49dee6d81fb85c93042f5947674))
* **YouTube - Playback speed:** Apply the Shorts default playback speed on YouTube 21.39 ([ce9212e](https://github.com/lavinhoque33/revanced-patches/commit/ce9212e4e557e06cd44fdb30e713f16e4efd0836))
* **YouTube - Spoof video streams:** Fix playback with the visionOS and Android VR clients and add the Wii U TV fallback ([a5f8e92](https://github.com/lavinhoque33/revanced-patches/commit/a5f8e92ddeca8d2bdd2792d6ddcc3c9f7edbadd0))
* **YouTube Music - Dark theme:** Apply the theme to the stock and RVX settings screens on YouTube Music 9.40.51 ([8e4ee97](https://github.com/lavinhoque33/revanced-patches/commit/8e4ee9790d4dced453e9e7078c50bb42deaeae5a))
* **YouTube:** Fix the miniplayer autoplay end screen on YouTube 21.36+ ([91af0a0](https://github.com/lavinhoque33/revanced-patches/commit/91af0a000b3b557739921d72abdf57b70435407d))
* **YouTube:** Keep custom flyout menu items when the anchored 3-dots menu is enabled ([292dbd8](https://github.com/lavinhoque33/revanced-patches/commit/292dbd8fbc050c0de9e1063fe0dcdeb45300f73a))

# [1.4.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.3.2...v1.4.0) (2026-10-10)


### Features

* **YouTube - Hook download actions:** Add built-in video downloader, offline library and player, and a Downloads button in the You tab ([13d1d26](https://github.com/lavinhoque33/revanced-patches/commit/13d1d260d999a5e2c6ce1d356663d02511dc5e3a))

## [1.3.2](https://github.com/lavinhoque33/revanced-patches/compare/v1.3.1...v1.3.2) (2026-10-08)


### Bug Fixes

* **YouTube:** Overlay buttons were always visible and did nothing on YouTube 21.39. Hide cast button, Disable ambient mode, Hide PiP mode menu and two internal fixes were only partly applied on 21.39 ([901afe4](https://github.com/lavinhoque33/revanced-patches/commit/901afe43dd032f5674e178ae1f7f767b88091d16))
* Use user-facing wording for patch warnings, and hide settings that cannot work in the patched version ([b63395a](https://github.com/lavinhoque33/revanced-patches/commit/b63395a6123c08fec3f0982ff983ee3c09d8d895))

## [1.3.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.3.0...v1.3.1) (2026-10-07)


### Bug Fixes

* **Litho filter:** Use the looser legacy buffer fingerprint only as a fallback. Fixes 8 failing patches on YouTube Music 8.30 and older ([175f6a7](https://github.com/lavinhoque33/revanced-patches/commit/175f6a70d64c2f866ca1c2d542d18b110d65508c))

# [1.3.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.2.0...v1.3.0) (2026-10-07)


### Features

* Restore features skipped on YouTube 21.39.525 and YouTube Music 9.40.51: Disable DRC audio, fullscreen large seekbar, miniplayer width, rounded corners, drag and drop and horizontal drag, Hide song / video toggle, crossfade media session fix ([7b9f171](https://github.com/lavinhoque33/revanced-patches/commit/7b9f171a934453d883db0e9909042c5a7313eb83))

# [1.2.0](https://github.com/lavinhoque33/revanced-patches/compare/v1.1.1...v1.2.0) (2026-10-07)


### Features

* **YouTube Music - Restore Android Auto playlists:** Add artwork and update pages after changes on the phone ([634d713](https://github.com/lavinhoque33/revanced-patches/commit/634d7135bd559de56cca29ee0cb927bff5b49e97))

## [1.1.1](https://github.com/lavinhoque33/revanced-patches/compare/v1.1.0...v1.1.1) (2026-10-07)


### Bug Fixes

* Declare support for YouTube 21.39.525 and YouTube Music 9.40.51 ([f257c2b](https://github.com/lavinhoque33/revanced-patches/commit/f257c2be906ab0c6576fbd083eeb2fe81672cfe2))

# [1.1.0](https://github.com/lavinhoque33/revanced-patches/compare/v4.3.1-dev.1-lavin.1...v1.1.0) (2026-10-07)


### Features

* **YouTube Music - Restore Android Auto playlists:** Add patch ([cc751a5](https://github.com/lavinhoque33/revanced-patches/commit/cc751a5e07babf3751a1e42597f0e84b7c4c3c30))

# [1.0.0](https://github.com/lavinhoque33/revanced-patches/releases/tag/v4.3.1-dev.1-lavin.1) (2026-10-06)

First release of the lavinhoque33 fork, based on anddea 4.3.1-dev.1 (published as `v4.3.1-dev.1-lavin.1`).


### Bug Fixes

* **YouTube:** Support YouTube 21.39.525 ([d95145b](https://github.com/lavinhoque33/revanced-patches/commit/d95145b))
* **YouTube Music:** Support YouTube Music 9.40.51 ([0bdbd84](https://github.com/lavinhoque33/revanced-patches/commit/0bdbd84))

# [4.4.0-dev.5](https://github.com/anddea/revanced-patches/compare/v4.4.0-dev.4...v4.4.0-dev.5) (2026-11-03)


### Features

* **YouTube - Copy text:** Add option to select text of descriptions and posts ([9ecb6b9](https://github.com/anddea/revanced-patches/commit/9ecb6b970b71d14b2f9e4737d7a7d8ce091fc602))
* **YouTube - Navigation bar components:** Add `Watch later` option for `Navigation bar items` setting ([b1151a0](https://github.com/anddea/revanced-patches/commit/b1151a0616f669d294df5cc2bbfc3daf73653a09))
* **YouTube:** Add `Translate live chat` patch ([fd06c13](https://github.com/anddea/revanced-patches/commit/fd06c13ee62d58d95d552b569e85dd7bce5da232))
* **YouTube:** Add `Unlock queue` patch ([6fb6e5c](https://github.com/anddea/revanced-patches/commit/6fb6e5ceaea2f0287d48e6819151c2b7dc33d8cb))

# [4.4.0-dev.4](https://github.com/anddea/revanced-patches/compare/v4.4.0-dev.3...v4.4.0-dev.4) (2026-10-30)


### Bug Fixes

* **YouTube - Hide player buttons:** Hiding fullscreen overlay button in the video player left an empty gap ([36732b2](https://github.com/anddea/revanced-patches/commit/36732b27a2eb7c63c311bb85dcd64c36f252b3b5))
* **YouTube - Hook download actions:** Use YouTube-style icons and check marks in the offline library and player ([#1889](https://github.com/anddea/revanced-patches/issues/1889)) ([a29768f](https://github.com/anddea/revanced-patches/commit/a29768f1cc8b268e4d7977f5829befc77fddc056))
* **YouTube Music - Third-party lyrics:** Normalize LRCLIB title and artist metadata ([#1888](https://github.com/anddea/revanced-patches/issues/1888)) ([6862b24](https://github.com/anddea/revanced-patches/commit/6862b24554ff3fc2196aa893c2d7c4c751741304))
* **YouTube Music:** Last played music state lost after app termination ([8595c10](https://github.com/anddea/revanced-patches/commit/8595c105ad851157ec6325ad44fdbb47b1d26e7b))


### Features

* **YouTube - Navigation bar components:** Add "Navigation bar style" setting ([221112a](https://github.com/anddea/revanced-patches/commit/221112a2cb5c4754ac5f3930118eb91bcabd009c))
* **YouTube:** Add `Download post images` patch ([5d75658](https://github.com/anddea/revanced-patches/commit/5d756583cabd88d2c8a6a49c58130f6a801b77d7))
* **YouTube:** Add `Search comments` patch ([30cc24f](https://github.com/anddea/revanced-patches/commit/30cc24f6d48b9d4320bb7cd3900062b759d3a1bf))

# [4.4.0-dev.3](https://github.com/anddea/revanced-patches/compare/v4.4.0-dev.2...v4.4.0-dev.3) (2026-10-22)


### Bug Fixes

* **YouTube - Copy text:** Failed on older versions ([237b02e](https://github.com/anddea/revanced-patches/commit/237b02e94d2e8c1e80e79b81d3f4a04c951f1ad9))


### Features

* **YouTube - SponsorBlock:** Add support for Shorts ([fcd5a77](https://github.com/anddea/revanced-patches/commit/fcd5a775d65b287ddae4a63468ca6af2f6f309fa))
* **YouTube Music - Downloads:** Download songs and playlists to Music's own device files library ([#1884](https://github.com/anddea/revanced-patches/issues/1884)) ([9b4d973](https://github.com/anddea/revanced-patches/commit/9b4d973eb5cd6dab2050c4461b47c686b6acd16a))
* **YouTube:** Add `Feed video actions` patch ([aa0cb82](https://github.com/anddea/revanced-patches/commit/aa0cb8222a68d20a09181345f0dc838f1926e8bb))
* **YouTube:** Add built-in video downloader ([#1883](https://github.com/anddea/revanced-patches/issues/1883)) ([15305a3](https://github.com/anddea/revanced-patches/commit/15305a359d711e4fc661c846bf44508f77397832))

# [4.4.0-dev.2](https://github.com/anddea/revanced-patches/compare/v4.4.0-dev.1...v4.4.0-dev.2) (2026-10-16)


### Bug Fixes

* **YouTube - Voice-over translation:** Keep completed audio stopped ([#1868](https://github.com/anddea/revanced-patches/issues/1868)) ([ed2641a](https://github.com/anddea/revanced-patches/commit/ed2641a6ab83444a207ee1d3da1a21aae6896268))


### Features

* **YouTube:** Add `Copy text` patch ([361561c](https://github.com/anddea/revanced-patches/commit/361561cdc0e2df3e16491a185eef92349a692740))
* **YouTube:** Add `Picture-in-picture button` patch ([c2a5a59](https://github.com/anddea/revanced-patches/commit/c2a5a59e3226e3e36f5d351ab926271ed00e6bd0))
* **YouTube:** Add `Preferred caption language` patch ([6fd3736](https://github.com/anddea/revanced-patches/commit/6fd3736e76826617b71ecdeabb47cbbbe6b0d1b9))

# [4.4.0-dev.1](https://github.com/anddea/revanced-patches/compare/v4.3.1-dev.1...v4.4.0-dev.1) (2026-10-14)


### Bug Fixes

* **YouTube - Voice over translation:** Unblock finished livestreams and resume video when translation is unavailable ([#1860](https://github.com/anddea/revanced-patches/issues/1860)) ([9b2b192](https://github.com/anddea/revanced-patches/commit/9b2b19296a963c1eea346c8cb63519c7833bbace)), closes [#1806](https://github.com/anddea/revanced-patches/issues/1806)
* **YouTube & YT Music - GmsCore support:** Fix notification registration for patched app ([87b1fec](https://github.com/anddea/revanced-patches/commit/87b1fecfaecf67bd1578f91fd9dc4bb503357085))
* **YouTube:** Fix overlay buttons and partially applied settings on YouTube v21.39 ([#1854](https://github.com/anddea/revanced-patches/issues/1854)) ([e669864](https://github.com/anddea/revanced-patches/commit/e66986468fdaf5684d7b983e4b873dd1ed8017ae))


### Features

* Add experimental support for `YouTube v21.39.525` and `YouTube Music v9.40.51` ([#1849](https://github.com/anddea/revanced-patches/issues/1849)) ([774dc60](https://github.com/anddea/revanced-patches/commit/774dc60f4ef2459bcdd2046d88115da9078b9fb0))
* **YouTube - Gemini:** Add spoken word highlighting to video subtitles ([#1857](https://github.com/anddea/revanced-patches/issues/1857)) ([21cb5f8](https://github.com/anddea/revanced-patches/commit/21cb5f830cc3ff2484d072040ba7f663190df497))
* **YouTube - Hide feed components:** Add `Hide live streams` setting ([ebb1941](https://github.com/anddea/revanced-patches/commit/ebb1941d8907482f4e105674155f125edde611ea))
* **YouTube - Seekbar components:** Add double tap gesture to show remaining time with timestamp info enabled ([18810e4](https://github.com/anddea/revanced-patches/commit/18810e45372236f97311bbfccd0597fc5b315528))
* **YouTube - Swipe controls:** Add `Volume boost` setting ([6778382](https://github.com/anddea/revanced-patches/commit/6778382a0796996b035b0c77fb457450ff6872e2))
* **YouTube - Voice over translation:** Allow canceling pending translation on second VOT button tap ([#1863](https://github.com/anddea/revanced-patches/issues/1863)) ([c00e98c](https://github.com/anddea/revanced-patches/commit/c00e98cf3799efca12ba883b9082cc21ba413842))
* **YouTube & YT Music:** Add `Skip silence` patch ([0bc45d5](https://github.com/anddea/revanced-patches/commit/0bc45d52c1f58f68aa89f2d55b57aab3767093d3))
* **YouTube Music - Third-party lyrics:** Search and prompt ([55aa921](https://github.com/anddea/revanced-patches/commit/55aa9210f76392aab29b1765915410fb5641fdcc))
* **YouTube:** Add `Disable auto feed refresh` patch ([f470503](https://github.com/anddea/revanced-patches/commit/f470503eb15c80e3f9eccb7e9e0dbb80a0836ed1))
* **YouTube:** Add `Playback buffer` patch ([c13a079](https://github.com/anddea/revanced-patches/commit/c13a0793b88e04d66e609a5f393d80cb7d39c7f8))
* **YouTube:** Add `Restore original titles` patch ([4578bf9](https://github.com/anddea/revanced-patches/commit/4578bf974b3ab1dedf4ca9d5373f74c9a927c93c))
* **YouTube:** Enable `Spoof video streams` and disable `PoToken provider` by default ([e132606](https://github.com/anddea/revanced-patches/commit/e132606016c2ef3b46c32cf297fcbff5063979d4))

## [4.3.1-dev.1](https://github.com/anddea/revanced-patches/compare/v4.3.0...v4.3.1-dev.1) (2026-09-28)


### Bug Fixes

* **YouTube - Voice over translation:** Prevent translated audio from starting while video is paused ([#1832](https://github.com/anddea/revanced-patches/issues/1832)) ([7522fe2](https://github.com/anddea/revanced-patches/commit/7522fe2dbb20474b210048a97940ebf123a04e4a))

# [4.3.0](https://github.com/anddea/revanced-patches/compare/v4.2.0...v4.3.0) (2026-09-28)


### Bug Fixes

* **YouTube - Custom branding:** Avoid quadratic Android DOM scans ([#1793](https://github.com/anddea/revanced-patches/issues/1793)) ([7ee0d35](https://github.com/anddea/revanced-patches/commit/7ee0d35726dd0bfc1eebd7bf535b9e4eaa07d465))
* **YouTube - Disable sign in to TV popup:** Support newer versions ([9cd8c3a](https://github.com/anddea/revanced-patches/commit/9cd8c3a8c5f7e326a1ab358cf2fc6b300464f9b4))
* **YouTube - Override YouTube Music buttons:** App can crash on devices with an OEM media route provider ([81f043d](https://github.com/anddea/revanced-patches/commit/81f043df512abdd5224ea3baad5739e83d2963e8))
* **YouTube - Remove background playback restrictions:** `Disable Shorts background play` did not work for some versions ([dc72673](https://github.com/anddea/revanced-patches/commit/dc726730f67c3c6f397c4b318b42bef3de2ddf45))
* **YouTube - Sanitize sharing links:** Update sanitation logic ([5c36c12](https://github.com/anddea/revanced-patches/commit/5c36c1214e1cc37ff4583986c50c348a1e14f813))
* **YouTube - Shorts components:** Fix custom actions issues for server-side rendered flyout menu ([aa99f45](https://github.com/anddea/revanced-patches/commit/aa99f45fdd2de58cbf137e6debb7ab3a959f1974))
* **YouTube - Shorts components:** Shorts autoplay setting was ignored ([399f3ce](https://github.com/anddea/revanced-patches/commit/399f3ce0bf0f3809ae1df41c0b58573243e64097))
* **YouTube - Theme:** Keep player scrims and ambient colors stock ([cdfa8bc](https://github.com/anddea/revanced-patches/commit/cdfa8bcec99bed483e235513dcfd3c4889fd440c))
* **YouTube - Toolbar components:** `Hide search term thumbnails` did not work for newer app versions ([6e2568a](https://github.com/anddea/revanced-patches/commit/6e2568ac53b2aa31eaa02e8cce855c89e0fb917c))
* **YouTube - Video playback:** Shorts custom speed did not work for `v21+` ([0ffa062](https://github.com/anddea/revanced-patches/commit/0ffa062697d22499b173a5a5b1e058babb93d3e4))
* **YouTube - Visual preferences icons:** Move Gemini icon to RVX section ([4da593e](https://github.com/anddea/revanced-patches/commit/4da593ed1c610fa0218d43f2dbb684c3f08fb88a))
* **YouTube - Voice over translation:** Fix translation pausing and background playback ([#1817](https://github.com/anddea/revanced-patches/issues/1817)) ([b750077](https://github.com/anddea/revanced-patches/commit/b750077be6207002a8141ea29cb9e268af6440aa))
* **YouTube - Voice Over Translation:** Some improvements + add other providers ([6941b05](https://github.com/anddea/revanced-patches/commit/6941b053a946501b9e4f84a8f2f2f846ef8c06d5))
* **YouTube & YouTube Music - Custom branding:** App disappeared from recent apps screen when custom icon was selected ([56da447](https://github.com/anddea/revanced-patches/commit/56da44734a7b1b8b98fd2ba4c9a49b7e09ecf00e))
* **YouTube & YouTube Music - Theme:** Theme was not always applied to the splash screen ([53966bd](https://github.com/anddea/revanced-patches/commit/53966bd11e1f99a4c576088b2719112156a1edbc))
* **YouTube Music:** `Enable landscape mode` did not work in `v9.15` ([7bbef16](https://github.com/anddea/revanced-patches/commit/7bbef1676682a49b8cc9db0701262f33b86c1710))
* **YouTube Music:** Multiline settings did not act like multiline ([e3f27fb](https://github.com/anddea/revanced-patches/commit/e3f27fb020b4039252100aeac4f78d2aa39da597))
* **YouTube:** `Show advanced video quality menu` did not work in newer versions ([f534867](https://github.com/anddea/revanced-patches/commit/f5348678cdacd475a1c006b5125a770015c9b106))
* **YouTube:** Restore external downloader PiP guard on 21.04+ ([#1786](https://github.com/anddea/revanced-patches/issues/1786)) ([f8992a5](https://github.com/anddea/revanced-patches/commit/f8992a55904a6142eb681d83ccb1a6d16c2899b7))
* **YouTube:** Videos playing in feed intermittently disappeared during playback ([f83797a](https://github.com/anddea/revanced-patches/commit/f83797aa03f922bc2bfeb6d9158a0c2ebd9ad9bd))


### Features

* **YouTube - Comments components:** Add `Hide category bar in comments` setting ([29f08a4](https://github.com/anddea/revanced-patches/commit/29f08a4e2e7741f3da07f7e1da1fce108b318805))
* **YouTube - Hide feed components:** Add `AI channel filter` settings ([2627f01](https://github.com/anddea/revanced-patches/commit/2627f01296f3b149eda7275af64a75c32bb7cd79))
* **YouTube - Hide feed components:** Add `Report AI channel` video menu entry ([16fe126](https://github.com/anddea/revanced-patches/commit/16fe126d5ca703d4adae4490c3eb9f6695848ac3))
* **YouTube - Hide player buttons:** Add option to change the player control buttons background opacity ([55f0c14](https://github.com/anddea/revanced-patches/commit/55f0c1462419b65bf067c2c4e18cd6b9a029b889))
* **YouTube - Navigation bar components:** Add `Navigation bar order` and `Show Search` settings ([61452b4](https://github.com/anddea/revanced-patches/commit/61452b4323382e9e5ccd4bc2e3542b191fe8b442))
* **YouTube - Navigation bar components:** Use a different method to `Disable translucent status bar` ([e5566e0](https://github.com/anddea/revanced-patches/commit/e5566e0e1abfc409184b16229d7cb35255a197f2))
* **YouTube - Overlay buttons:** Add `Channel ad whitelist` ([b217f6b](https://github.com/anddea/revanced-patches/commit/b217f6bcc00396982f0366039b92834296966bc0))
* **YouTube - Overlay buttons:** Add `Seekbar loop segment` setting ([1f69326](https://github.com/anddea/revanced-patches/commit/1f6932658379c54ef0ff04147bad35b351010e31))
* **YouTube - Overlay buttons:** Add support for new player style, and add `Restore old player button style` setting ([f17c455](https://github.com/anddea/revanced-patches/commit/f17c4555e9ff301adadb58b39ef51a1bbdd99683))
* **YouTube - Remove background playback restrictions:** Add `Auto pause when device is locked` setting ([5a0c6c5](https://github.com/anddea/revanced-patches/commit/5a0c6c5704405811566a6639216086b7a5f9b1b9))
* **YouTube - Remove background playback restrictions:** Prevent paused videos from auto-resuming after returning to app ([e5a5858](https://github.com/anddea/revanced-patches/commit/e5a5858f4c7c61a66f468601029d45d25f5df95f))
* **YouTube - Seekbar components:** Add `Enable fullscreen large seekbar` setting ([5776acc](https://github.com/anddea/revanced-patches/commit/5776accf8df3ac01c9b19815137207aab1977159))
* **YouTube - Shorts components:** Add `Hide Save button` setting ([78470f2](https://github.com/anddea/revanced-patches/commit/78470f24aa5fdfaf6dc38722a1d6edc120aeb0c4))
* **YouTube - Swipe controls:** Add `Disable pinch-to-zoom gesture` setting ([ddeb07e](https://github.com/anddea/revanced-patches/commit/ddeb07e1ac80db234a16daac56303f1723670fab))
* **YouTube - Swipe controls:** Add `Left|Right|Top|Bottom swipe gesture` settings ([f2d85f2](https://github.com/anddea/revanced-patches/commit/f2d85f25d821fbedb2b0163b54ef4034ebe43d55))
* **YouTube - Swipe controls:** Add separate `Horizontal swipe area` and `Vertical swipe area` settings ([b7215c7](https://github.com/anddea/revanced-patches/commit/b7215c7a9215b31e0259e4900ee8ea7b7f81d009))
* **YouTube - Theme:** Add `Change foreground color` setting (`v20+`) ([664a85a](https://github.com/anddea/revanced-patches/commit/664a85a084a91f05ff835fd5632afec02b8c89df))
* **YouTube - Theme:** Add `Disable system splash` setting ([7394b74](https://github.com/anddea/revanced-patches/commit/7394b74b2bb5977de4c55b138f3d62c2daa7bfdd))
* **YouTube - Theme:** Add `Notification dot color` setting ([3e70db4](https://github.com/anddea/revanced-patches/commit/3e70db49dad41bb0db30299a9ea724e1f2882302))
* **YouTube - Theme:** Replace `Disable splash animation` with `Splash screen style` ([40b184d](https://github.com/anddea/revanced-patches/commit/40b184de0a3326ac8cff252a80374944a6b82fba))
* **YouTube - Toolbar components:** Add `Add to queue and open queue` button in WebView channel search results ([12a2ab4](https://github.com/anddea/revanced-patches/commit/12a2ab476cbde6c9fbaebad1e2fb5c4f710e1662))
* **YouTube - Toolbar components:** Add `Apply settings button action to You tab` setting ([83e6aaf](https://github.com/anddea/revanced-patches/commit/83e6aaf162f0a3c1111325946445c2241e1077de))
* **YouTube - Toolbar components:** Hide search button everywhere when `Hide search button` is enabled ([e6900bd](https://github.com/anddea/revanced-patches/commit/e6900bd35d3649b2377424ae3031e829ff88f331))
* **YouTube - Toolbar components:** Hide the search bar back button in search results screen ([138e89a](https://github.com/anddea/revanced-patches/commit/138e89a42da33738d9d6b21fef6a20dc9488474b))
* **YouTube - Video playback:** Add `Default playback audio pitch` setting ([8db1c08](https://github.com/anddea/revanced-patches/commit/8db1c081fcd680157ea81ca8e1e75558a159db44))
* **YouTube - Video playback:** Add `Edit custom audio pitch presets` setting ([6755742](https://github.com/anddea/revanced-patches/commit/675574296a63cb6967dc2f86db5d69a80f13659c))
* **YouTube - Video playback:** Add `Force HDR video` setting ([5abbc44](https://github.com/anddea/revanced-patches/commit/5abbc44363cd605adabd4431ad3e0311bd90eb3d))
* **YouTube - Voice Over Translation:** Add `Fetch latest proxy server` setting, and never update proxy worker host automatically ([c3bd938](https://github.com/anddea/revanced-patches/commit/c3bd938f28981c65580070ebda5ee4f508481b7e))
* **YouTube - Voice Over Translation:** Add `Pause video while preparing translation` setting ([03af205](https://github.com/anddea/revanced-patches/commit/03af2055e726fa5181ea38b6c9227df842b4d996))
* **YouTube - Voice over translation:** Automatic translation with startup pause ([#1806](https://github.com/anddea/revanced-patches/issues/1806)) ([925b160](https://github.com/anddea/revanced-patches/commit/925b1608051d174c1d694776ba30ce140782834e))
* **YouTube & YouTube Music - Custom branding:** Add `Use as system splash` setting, add `Theme` patch options ([8e04b31](https://github.com/anddea/revanced-patches/commit/8e04b31968f9829b2e8da37f40b98784be6255ea))
* **YouTube & YouTube Music - Custom branding:** Bring back `appIcon` patch option ([90b05f3](https://github.com/anddea/revanced-patches/commit/90b05f3af1452b45b8aee07521a333bcd8d4115a))
* **YouTube & YouTube Music - Custom branding:** Make existing `Splash screen style` for YouTube and `Disable Cairo splash animation` for YT Music work for custom selected app icons ([4b9e566](https://github.com/anddea/revanced-patches/commit/4b9e566f28592db21ca72ca35874ad8967ab1ca8))
* **YouTube & YouTube Music - Custom branding:** Support dynamic optional files in user-provided custom icon folders ([8f11517](https://github.com/anddea/revanced-patches/commit/8f115174d89d59f5cd45284a1b390c6e5cdfa470))
* **YouTube & YouTube Music - Settings:** Add `RVX settings name` setting ([c080920](https://github.com/anddea/revanced-patches/commit/c0809205552540163aa9c23cb3e76e34bba74dfa))
* **YouTube & YouTube Music - Spoof video streams:** Make `TV Simply` available in signed-out or incognito mode by generating a PoToken ([d1a2959](https://github.com/anddea/revanced-patches/commit/d1a295995057daf0c703f92a3e50f51531346c8c))
* **YouTube & YouTube Music - Theme:** Add `precompileLegacyThemes` patch option ([739a4de](https://github.com/anddea/revanced-patches/commit/739a4de66ea5ab9293aeb4ac05fc6efe83b94483))
* **YouTube & YouTube Music - Theme:** Add `Splash animation size` setting ([a75e79f](https://github.com/anddea/revanced-patches/commit/a75e79f7604f4fb9181575cc4a0bc0c78fdd761e))
* **YouTube & YouTube Music - Theme:** Add in-app settings for `Theme` patch ([20817e7](https://github.com/anddea/revanced-patches/commit/20817e7544e08dc0db1b2d3812bde7e9e11cb9cf))
* **YouTube & YouTube Music:** Add `App refresh rate` patch ([1ee9116](https://github.com/anddea/revanced-patches/commit/1ee91163159390ade48989a790e0e6f3829f9d9f))
* **YouTube & YouTube Music:** Add `PoToken provider` patch ([2b8d4fa](https://github.com/anddea/revanced-patches/commit/2b8d4fa51602bac4f1972224b00e7c483d618602))
* **YouTube & YouTube Music:** Add sliders to settings, add `Show summaries for slider settings` setting ([58e6508](https://github.com/anddea/revanced-patches/commit/58e65084a0f5b100d9c5a116670d9a0423ebdbad))
* **YouTube & YouTube Music:** Remove `Material You` patch, merge it with `Theme` patch ([a8eb12c](https://github.com/anddea/revanced-patches/commit/a8eb12cf27b073aed3a5d688a386aefd1c34bbd0))
* **YouTube & YouTube Music:** Replace old `Custom branding name`, `Custom branding icon`, and `Custom header` patches with `Custom branding` with in-app settings ([289be0b](https://github.com/anddea/revanced-patches/commit/289be0b8bead600d4182c1e7132cf05f6daf7e9e))
* **YouTube Music - Flyout menu components:** Add `Override Download menu` setting ([deb3fdc](https://github.com/anddea/revanced-patches/commit/deb3fdc761dbbd2404c3205a224108759b92faa7))
* **YouTube Music - Player components:** Add `Change navigation bar color` setting ([fdac1be](https://github.com/anddea/revanced-patches/commit/fdac1be57105b525cacea2f2cdc263101e9b367f))
* **YouTube Music - Spoof app version:** Prolong the life of the `v6.20+` app versions for just a little while longer ([4459eb1](https://github.com/anddea/revanced-patches/commit/4459eb193e95e13d420b7be05670098d7d0f97b6))
* **YouTube Music - Third-party lyrics:** Add syllable lyrics, new providers, romanized lyrics, mediasession lyrics, miniplayer lyrics ([926b0f2](https://github.com/anddea/revanced-patches/commit/926b0f269b4cb1b5401e1b07baee6480410f9665))
* **YouTube Music:** Add offline audio downloads ([b262096](https://github.com/anddea/revanced-patches/commit/b262096b243584374c7bcfd2fd8451a7418c4ee6))
* **YouTube:** Add "Enable tablet layout in player" setting ([395dea3](https://github.com/anddea/revanced-patches/commit/395dea319d4bb82e29bd455dd671cac91bd129f6))
* **YouTube:** Add `Back press in feed` setting ([f77c687](https://github.com/anddea/revanced-patches/commit/f77c6872ba9174f12e91b16f5d2a0dbc72bec1a6))
* **YouTube:** Add `Disable playlist autoplay` patch ([ccd053b](https://github.com/anddea/revanced-patches/commit/ccd053b93347dcf01af947a578287633f7a38587))
* **YouTube:** Add `Disable scrolling speed limit` patch ([727a65f](https://github.com/anddea/revanced-patches/commit/727a65f1926a7134c61138cef814344c37e71f8f))
* **YouTube:** Add `Fullscreen video scale` patch ([9e91f8e](https://github.com/anddea/revanced-patches/commit/9e91f8e422ff146ff2d9aba1152000f1a7b78d4e))
* **YouTube:** Add `Gemini` patch and `Search settings with Gemini` setting ([6fcbc7b](https://github.com/anddea/revanced-patches/commit/6fcbc7bcd3768804416b439d23520c226c3d5e8a))
* **YouTube:** Add `Open channel of live avatar` patch ([1b6a062](https://github.com/anddea/revanced-patches/commit/1b6a062cb2dbbb42521d145f5a4fc635517bba7e))
* **YouTube:** Add `Remember livestream playback position` patch ([b544bb2](https://github.com/anddea/revanced-patches/commit/b544bb27a2555329b356598a310e5b8d7ea73219))
* **YouTube:** Add `Save to Watch later` settings ([71b0b06](https://github.com/anddea/revanced-patches/commit/71b0b06cf9b45436d87cafa27dee8330c741eb29))
* **YouTube:** Enable `Theme` patch by default ([3115dfd](https://github.com/anddea/revanced-patches/commit/3115dfdd029866399ba93f6c93fdd07cddb1150e))
* **YouTube:** Replace `Disable translucent status bar` with `Status bar translucency` setting ([8fe6ef2](https://github.com/anddea/revanced-patches/commit/8fe6ef2e4b4d4741f18d1818ab5d5378408ca23c))
* **YouTube:** Replace `Enter fullscreen mode when video starts` with `Open videos in fullscreen mode` setting ([57320eb](https://github.com/anddea/revanced-patches/commit/57320ebfe5698eba9219b70c6c0ffd84936539a3))
* **YouTube:** Replace `Hook YouTube Music actions` with `Override YouTube Music buttons` patch ([2dd90e2](https://github.com/anddea/revanced-patches/commit/2dd90e2dfeb14f50ea5ebb2b158fca29e225c1fa))

# [4.3.0-dev.8](https://github.com/anddea/revanced-patches/compare/v4.3.0-dev.7...v4.3.0-dev.8) (2026-09-25)


### Bug Fixes

* **YouTube - Override YouTube Music buttons:** App can crash on devices with an OEM media route provider ([81f043d](https://github.com/anddea/revanced-patches/commit/81f043df512abdd5224ea3baad5739e83d2963e8))
* **YouTube - Voice over translation:** Fix translation pausing and background playback ([#1817](https://github.com/anddea/revanced-patches/issues/1817)) ([b750077](https://github.com/anddea/revanced-patches/commit/b750077be6207002a8141ea29cb9e268af6440aa))


### Features

* **YouTube - Overlay buttons:** Add `Channel ad whitelist` ([b217f6b](https://github.com/anddea/revanced-patches/commit/b217f6bcc00396982f0366039b92834296966bc0))
* **YouTube - Overlay buttons:** Add support for new player style, and add `Restore old player button style` setting ([f17c455](https://github.com/anddea/revanced-patches/commit/f17c4555e9ff301adadb58b39ef51a1bbdd99683))
* **YouTube - Toolbar components:** Hide search button everywhere when `Hide search button` is enabled ([e6900bd](https://github.com/anddea/revanced-patches/commit/e6900bd35d3649b2377424ae3031e829ff88f331))
* **YouTube Music - Third-party lyrics:** Add syllable lyrics, new providers, romanized lyrics, mediasession lyrics, miniplayer lyrics ([926b0f2](https://github.com/anddea/revanced-patches/commit/926b0f269b4cb1b5401e1b07baee6480410f9665))
* **YouTube Music:** Add offline audio downloads ([b262096](https://github.com/anddea/revanced-patches/commit/b262096b243584374c7bcfd2fd8451a7418c4ee6))

# [4.3.0-dev.7](https://github.com/anddea/revanced-patches/compare/v4.3.0-dev.6...v4.3.0-dev.7) (2026-09-18)


### Bug Fixes

* **YouTube Music:** `Enable landscape mode` did not work in `v9.15` ([7bbef16](https://github.com/anddea/revanced-patches/commit/7bbef1676682a49b8cc9db0701262f33b86c1710))
* **YouTube:** Videos playing in feed intermittently disappeared during playback ([f83797a](https://github.com/anddea/revanced-patches/commit/f83797aa03f922bc2bfeb6d9158a0c2ebd9ad9bd))


### Features

* **YouTube - Comments components:** Add `Hide category bar in comments` setting ([29f08a4](https://github.com/anddea/revanced-patches/commit/29f08a4e2e7741f3da07f7e1da1fce108b318805))
* **YouTube - Hide feed components:** Add `Report AI channel` video menu entry ([16fe126](https://github.com/anddea/revanced-patches/commit/16fe126d5ca703d4adae4490c3eb9f6695848ac3))
* **YouTube - Swipe controls:** Add `Left|Right|Top|Bottom swipe gesture` settings ([f2d85f2](https://github.com/anddea/revanced-patches/commit/f2d85f25d821fbedb2b0163b54ef4034ebe43d55))
* **YouTube - Theme:** Add `Disable system splash` setting ([7394b74](https://github.com/anddea/revanced-patches/commit/7394b74b2bb5977de4c55b138f3d62c2daa7bfdd))
* **YouTube - Toolbar components:** Add `Apply settings button action to You tab` setting ([83e6aaf](https://github.com/anddea/revanced-patches/commit/83e6aaf162f0a3c1111325946445c2241e1077de))
* **YouTube - Video playback:** Add `Edit custom audio pitch presets` setting ([6755742](https://github.com/anddea/revanced-patches/commit/675574296a63cb6967dc2f86db5d69a80f13659c))
* **YouTube - Voice over translation:** Automatic translation with startup pause ([#1806](https://github.com/anddea/revanced-patches/issues/1806)) ([925b160](https://github.com/anddea/revanced-patches/commit/925b1608051d174c1d694776ba30ce140782834e))
* **YouTube & YouTube Music - Custom branding:** Bring back `appIcon` patch option ([90b05f3](https://github.com/anddea/revanced-patches/commit/90b05f3af1452b45b8aee07521a333bcd8d4115a))
* **YouTube & YouTube Music - Theme:** Add `precompileLegacyThemes` patch option ([739a4de](https://github.com/anddea/revanced-patches/commit/739a4de66ea5ab9293aeb4ac05fc6efe83b94483))
* **YouTube:** Add `Remember livestream playback position` patch ([b544bb2](https://github.com/anddea/revanced-patches/commit/b544bb27a2555329b356598a310e5b8d7ea73219))
* **YouTube:** Replace `Disable translucent status bar` with `Status bar translucency` setting ([8fe6ef2](https://github.com/anddea/revanced-patches/commit/8fe6ef2e4b4d4741f18d1818ab5d5378408ca23c))
* **YouTube:** Replace `Enter fullscreen mode when video starts` with `Open videos in fullscreen mode` setting ([57320eb](https://github.com/anddea/revanced-patches/commit/57320ebfe5698eba9219b70c6c0ffd84936539a3))

# [4.3.0-dev.6](https://github.com/anddea/revanced-patches/compare/v4.3.0-dev.5...v4.3.0-dev.6) (2026-09-11)


### Bug Fixes

* **YouTube - Custom branding:** Avoid quadratic Android DOM scans ([#1793](https://github.com/anddea/revanced-patches/issues/1793)) ([7ee0d35](https://github.com/anddea/revanced-patches/commit/7ee0d35726dd0bfc1eebd7bf535b9e4eaa07d465))
* **YouTube - Remove background playback restrictions:** `Disable Shorts background play` did not work for some versions ([dc72673](https://github.com/anddea/revanced-patches/commit/dc726730f67c3c6f397c4b318b42bef3de2ddf45))
* **YouTube - Sanitize sharing links:** Update sanitation logic ([5c36c12](https://github.com/anddea/revanced-patches/commit/5c36c1214e1cc37ff4583986c50c348a1e14f813))
* **YouTube - Video playback:** Shorts custom speed did not work for `v21+` ([0ffa062](https://github.com/anddea/revanced-patches/commit/0ffa062697d22499b173a5a5b1e058babb93d3e4))
* **YouTube - Voice Over Translation:** Some improvements + add other providers ([6941b05](https://github.com/anddea/revanced-patches/commit/6941b053a946501b9e4f84a8f2f2f846ef8c06d5))
* **YouTube:** `Show advanced video quality menu` did not work in newer versions ([f534867](https://github.com/anddea/revanced-patches/commit/f5348678cdacd475a1c006b5125a770015c9b106))
* **YouTube:** Restore external downloader PiP guard on 21.04+ ([#1786](https://github.com/anddea/revanced-patches/issues/1786)) ([f8992a5](https://github.com/anddea/revanced-patches/commit/f8992a55904a6142eb681d83ccb1a6d16c2899b7))


### Features

* **YouTube - Hide player buttons:** Add option to change the player control buttons background opacity ([55f0c14](https://github.com/anddea/revanced-patches/commit/55f0c1462419b65bf067c2c4e18cd6b9a029b889))
* **YouTube - Remove background playback restrictions:** Add `Auto pause when device is locked` setting ([5a0c6c5](https://github.com/anddea/revanced-patches/commit/5a0c6c5704405811566a6639216086b7a5f9b1b9))
* **YouTube - Toolbar components:** Hide the search bar back button in search results screen ([138e89a](https://github.com/anddea/revanced-patches/commit/138e89a42da33738d9d6b21fef6a20dc9488474b))
* **YouTube & YouTube Music:** Add `App refresh rate` patch ([1ee9116](https://github.com/anddea/revanced-patches/commit/1ee91163159390ade48989a790e0e6f3829f9d9f))
* **YouTube:** Add `Disable scrolling speed limit` patch ([727a65f](https://github.com/anddea/revanced-patches/commit/727a65f1926a7134c61138cef814344c37e71f8f))

# [4.3.0-dev.5](https://github.com/anddea/revanced-patches/compare/v4.3.0-dev.4...v4.3.0-dev.5) (2026-09-04)


### Bug Fixes

* **YouTube - Shorts components:** Shorts autoplay setting was ignored ([399f3ce](https://github.com/anddea/revanced-patches/commit/399f3ce0bf0f3809ae1df41c0b58573243e64097))


### Features

* **YouTube - Hide feed components:** Add `AI channel filter` settings ([2627f01](https://github.com/anddea/revanced-patches/commit/2627f01296f3b149eda7275af64a75c32bb7cd79))
* **YouTube - Swipe controls:** Add `Disable pinch-to-zoom gesture` setting ([ddeb07e](https://github.com/anddea/revanced-patches/commit/ddeb07e1ac80db234a16daac56303f1723670fab))
* **YouTube - Theme:** Add `Notification dot color` setting ([3e70db4](https://github.com/anddea/revanced-patches/commit/3e70db49dad41bb0db30299a9ea724e1f2882302))
* **YouTube - Video playback:** Add `Force HDR video` setting ([5abbc44](https://github.com/anddea/revanced-patches/commit/5abbc44363cd605adabd4431ad3e0311bd90eb3d))
* **YouTube - Voice Over Translation:** Add `Fetch latest proxy server` setting, and never update proxy worker host automatically ([c3bd938](https://github.com/anddea/revanced-patches/commit/c3bd938f28981c65580070ebda5ee4f508481b7e))
* **YouTube - Voice Over Translation:** Add `Pause video while preparing translation` setting ([03af205](https://github.com/anddea/revanced-patches/commit/03af2055e726fa5181ea38b6c9227df842b4d996))
* **YouTube & YouTube Music - Custom branding:** Add `Use as system splash` setting, add `Theme` patch options ([8e04b31](https://github.com/anddea/revanced-patches/commit/8e04b31968f9829b2e8da37f40b98784be6255ea))
* **YouTube & YouTube Music - Settings:** Add `RVX settings name` setting ([c080920](https://github.com/anddea/revanced-patches/commit/c0809205552540163aa9c23cb3e76e34bba74dfa))
* **YouTube & YouTube Music:** Add `PoToken provider` patch ([2b8d4fa](https://github.com/anddea/revanced-patches/commit/2b8d4fa51602bac4f1972224b00e7c483d618602))
* **YouTube:** Add `Disable playlist autoplay` patch ([ccd053b](https://github.com/anddea/revanced-patches/commit/ccd053b93347dcf01af947a578287633f7a38587))
* **YouTube:** Add `Open channel of live avatar` patch ([1b6a062](https://github.com/anddea/revanced-patches/commit/1b6a062cb2dbbb42521d145f5a4fc635517bba7e))
* **YouTube:** Add `Save to Watch later` settings ([71b0b06](https://github.com/anddea/revanced-patches/commit/71b0b06cf9b45436d87cafa27dee8330c741eb29))

# [4.3.0-dev.4](https://github.com/anddea/revanced-patches/compare/v4.3.0-dev.3...v4.3.0-dev.4) (2026-08-28)


### Bug Fixes

* **YouTube - Visual preferences icons:** Move Gemini icon to RVX section ([4da593e](https://github.com/anddea/revanced-patches/commit/4da593ed1c610fa0218d43f2dbb684c3f08fb88a))

# [4.3.0-dev.3](https://github.com/anddea/revanced-patches/compare/v4.3.0-dev.2...v4.3.0-dev.3) (2026-08-28)


### Bug Fixes

* **YouTube - Disable sign in to TV popup:** Support newer versions ([9cd8c3a](https://github.com/anddea/revanced-patches/commit/9cd8c3a8c5f7e326a1ab358cf2fc6b300464f9b4))
* **YouTube - Theme:** Keep player scrims and ambient colors stock ([cdfa8bc](https://github.com/anddea/revanced-patches/commit/cdfa8bcec99bed483e235513dcfd3c4889fd440c))
* **YouTube - Toolbar components:** `Hide search term thumbnails` did not work for newer app versions ([6e2568a](https://github.com/anddea/revanced-patches/commit/6e2568ac53b2aa31eaa02e8cce855c89e0fb917c))
* **YouTube & YouTube Music - Custom branding:** App disappeared from recent apps screen when custom icon was selected ([56da447](https://github.com/anddea/revanced-patches/commit/56da44734a7b1b8b98fd2ba4c9a49b7e09ecf00e))
* **YouTube & YouTube Music - Theme:** Theme was not always applied to the splash screen ([53966bd](https://github.com/anddea/revanced-patches/commit/53966bd11e1f99a4c576088b2719112156a1edbc))


### Features

* **YouTube - Overlay buttons:** Add `Seekbar loop segment` setting ([1f69326](https://github.com/anddea/revanced-patches/commit/1f6932658379c54ef0ff04147bad35b351010e31))
* **YouTube - Seekbar components:** Add `Enable fullscreen large seekbar` setting ([5776acc](https://github.com/anddea/revanced-patches/commit/5776accf8df3ac01c9b19815137207aab1977159))
* **YouTube - Theme:** Add `Change foreground color` setting (`v20+`) ([664a85a](https://github.com/anddea/revanced-patches/commit/664a85a084a91f05ff835fd5632afec02b8c89df))
* **YouTube & YouTube Music - Custom branding:** Make existing `Splash screen style` for YouTube and `Disable Cairo splash animation` for YT Music work for custom selected app icons ([4b9e566](https://github.com/anddea/revanced-patches/commit/4b9e566f28592db21ca72ca35874ad8967ab1ca8))
* **YouTube & YouTube Music - Custom branding:** Support dynamic optional files in user-provided custom icon folders ([8f11517](https://github.com/anddea/revanced-patches/commit/8f115174d89d59f5cd45284a1b390c6e5cdfa470))
* **YouTube & YouTube Music - Spoof video streams:** Make `TV Simply` available in signed-out or incognito mode by generating a PoToken ([d1a2959](https://github.com/anddea/revanced-patches/commit/d1a295995057daf0c703f92a3e50f51531346c8c))
* **YouTube & YouTube Music - Theme:** Add `Splash animation size` setting ([a75e79f](https://github.com/anddea/revanced-patches/commit/a75e79f7604f4fb9181575cc4a0bc0c78fdd761e))
* **YouTube & YouTube Music:** Remove `Material You` patch, merge it with `Theme` patch ([a8eb12c](https://github.com/anddea/revanced-patches/commit/a8eb12cf27b073aed3a5d688a386aefd1c34bbd0))
* **YouTube Music - Flyout menu components:** Add `Override Download menu` setting ([deb3fdc](https://github.com/anddea/revanced-patches/commit/deb3fdc761dbbd2404c3205a224108759b92faa7))
* **YouTube Music - Player components:** Add `Change navigation bar color` setting ([fdac1be](https://github.com/anddea/revanced-patches/commit/fdac1be57105b525cacea2f2cdc263101e9b367f))
* **YouTube:** Add `Fullscreen video scale` patch ([9e91f8e](https://github.com/anddea/revanced-patches/commit/9e91f8e422ff146ff2d9aba1152000f1a7b78d4e))
* **YouTube:** Add `Gemini` patch and `Search settings with Gemini` setting ([6fcbc7b](https://github.com/anddea/revanced-patches/commit/6fcbc7bcd3768804416b439d23520c226c3d5e8a))

# [4.3.0-dev.2](https://github.com/anddea/revanced-patches/compare/v4.3.0-dev.1...v4.3.0-dev.2) (2026-08-21)


### Bug Fixes

* **YouTube Music:** Multiline settings did not act like multiline ([e3f27fb](https://github.com/anddea/revanced-patches/commit/e3f27fb020b4039252100aeac4f78d2aa39da597))


### Features

* **YouTube - Navigation bar components:** Use a different method to `Disable translucent status bar` ([e5566e0](https://github.com/anddea/revanced-patches/commit/e5566e0e1abfc409184b16229d7cb35255a197f2))
* **YouTube - Remove background playback restrictions:** Prevent paused videos from auto-resuming after returning to app ([e5a5858](https://github.com/anddea/revanced-patches/commit/e5a5858f4c7c61a66f468601029d45d25f5df95f))
* **YouTube - Video playback:** Add `Default playback audio pitch` setting ([8db1c08](https://github.com/anddea/revanced-patches/commit/8db1c081fcd680157ea81ca8e1e75558a159db44))
* **YouTube & YouTube Music - Theme:** Add in-app settings for `Theme` patch ([20817e7](https://github.com/anddea/revanced-patches/commit/20817e7544e08dc0db1b2d3812bde7e9e11cb9cf))
* **YouTube & YouTube Music:** Replace old `Custom branding name`, `Custom branding icon`, and `Custom header` patches with `Custom branding` with in-app settings ([289be0b](https://github.com/anddea/revanced-patches/commit/289be0b8bead600d4182c1e7132cf05f6daf7e9e))
* **YouTube Music - Spoof app version:** Prolong the life of the `v6.20+` app versions for just a little while longer ([4459eb1](https://github.com/anddea/revanced-patches/commit/4459eb193e95e13d420b7be05670098d7d0f97b6))
* **YouTube:** Add "Enable tablet layout in player" setting ([395dea3](https://github.com/anddea/revanced-patches/commit/395dea319d4bb82e29bd455dd671cac91bd129f6))
* **YouTube:** Add `Back press in feed` setting ([f77c687](https://github.com/anddea/revanced-patches/commit/f77c6872ba9174f12e91b16f5d2a0dbc72bec1a6))
* **YouTube:** Enable `Theme` patch by default ([3115dfd](https://github.com/anddea/revanced-patches/commit/3115dfdd029866399ba93f6c93fdd07cddb1150e))

# [4.3.0-dev.1](https://github.com/anddea/revanced-patches/compare/v4.2.0...v4.3.0-dev.1) (2026-08-13)


### Bug Fixes

* **YouTube - Shorts components:** Fix custom actions issues for server-side rendered flyout menu ([aa99f45](https://github.com/anddea/revanced-patches/commit/aa99f45fdd2de58cbf137e6debb7ab3a959f1974))


### Features

* **YouTube - Navigation bar components:** Add `Navigation bar order` and `Show Search` settings ([61452b4](https://github.com/anddea/revanced-patches/commit/61452b4323382e9e5ccd4bc2e3542b191fe8b442))
* **YouTube - Shorts components:** Add `Hide Save button` setting ([78470f2](https://github.com/anddea/revanced-patches/commit/78470f24aa5fdfaf6dc38722a1d6edc120aeb0c4))
* **YouTube - Swipe controls:** Add separate `Horizontal swipe area` and `Vertical swipe area` settings ([b7215c7](https://github.com/anddea/revanced-patches/commit/b7215c7a9215b31e0259e4900ee8ea7b7f81d009))
* **YouTube - Theme:** Replace `Disable splash animation` with `Splash screen style` ([40b184d](https://github.com/anddea/revanced-patches/commit/40b184de0a3326ac8cff252a80374944a6b82fba))
* **YouTube - Toolbar components:** Add `Add to queue and open queue` button in WebView channel search results ([12a2ab4](https://github.com/anddea/revanced-patches/commit/12a2ab476cbde6c9fbaebad1e2fb5c4f710e1662))
* **YouTube & YouTube Music:** Add sliders to settings, add `Show summaries for slider settings` setting ([58e6508](https://github.com/anddea/revanced-patches/commit/58e65084a0f5b100d9c5a116670d9a0423ebdbad))
* **YouTube:** Replace `Hook YouTube Music actions` with `Override YouTube Music buttons` patch ([2dd90e2](https://github.com/anddea/revanced-patches/commit/2dd90e2dfeb14f50ea5ebb2b158fca29e225c1fa))

# [4.2.0](https://github.com/anddea/revanced-patches/compare/v4.1.0...v4.2.0) (2026-08-07)


### Bug Fixes

* **YouTube - Hide ads:** Add missing filters ([d69d820](https://github.com/anddea/revanced-patches/commit/d69d8207f573146693038ab5d3ef023df658df41))
* **YouTube - Hook download actions:** Prevent crash on hooking playlist download button ([9da5fa4](https://github.com/anddea/revanced-patches/commit/9da5fa4b37bd25237a25f0a60884be1444acebeb))
* **YouTube - Seekbar components:** Fix a few issues with seekbar thumbnails ([0a9b2b5](https://github.com/anddea/revanced-patches/commit/0a9b2b5f3b48a30aa0cc1d5da2753c8896221341))
* **YouTube - Settings:** The app language briefly changed when RVX language was updated ([c69adfd](https://github.com/anddea/revanced-patches/commit/c69adfdf11168babdb46897ea9c3e99142dbf030))
* **YouTube - SponsorBlock:** Segments skipped only once when `Skip automatically` was selected ([1267fb8](https://github.com/anddea/revanced-patches/commit/1267fb88aae2b57de4696a3b640104967ba23268))
* **YouTube - Wide search bar:** Fix missing wide search bar in `You` tab for `v20.51` ([2fbde74](https://github.com/anddea/revanced-patches/commit/2fbde74e24304bb954d9aba6c0d7b7cba2b0243b))
* **YouTube & YouTube Music - Return YouTube Username:** Did not work for some versions ([b60e5c8](https://github.com/anddea/revanced-patches/commit/b60e5c86ae3a9972b685d72aac85ce1d3ca629bb))
* **YouTube & YT Music:** Remove required fields for some patch option types ([a54b9b6](https://github.com/anddea/revanced-patches/commit/a54b9b67f5c66148162896e7e0c8cdc2cc74b4ff))
* **YouTube Music - Disable music video in album:** Did not apply to `v9.15` ([75462be](https://github.com/anddea/revanced-patches/commit/75462be72eb55c1e58b4772c08de6b23766ca824))
* **YouTube Music - Flyout menu:** Like button was visible in flyout menu for `v9.15` after hiding ([98e5500](https://github.com/anddea/revanced-patches/commit/98e5500b5d1f6137ea50788f299a97c17bf45a5c))
* **YouTube Music - Hide action bar components:** Action bar buttons disappeared with specific settings ([885aa9a](https://github.com/anddea/revanced-patches/commit/885aa9adb75ab97eef9ef8ffe3908662d3e7df02))
* **YouTube Music - Navigation bar components:** `Replace Samples button` and `Replace Upgrade button` did not apply to `v9.15` ([f1920c8](https://github.com/anddea/revanced-patches/commit/f1920c8581de94f5845898eb830464f9d8c00462))
* **YouTube Music - Player components:** `Change player background color` did not apply to `v9.15` ([bc526f4](https://github.com/anddea/revanced-patches/commit/bc526f4d774fadf5347ee44da02a0efb5abd93ed))
* **YouTube Music - Player components:** `Enable thick seekbar` did not work for `v9.15` ([36c85ad](https://github.com/anddea/revanced-patches/commit/36c85ad139b0e12f9a5ca817ae096ad9cf210df3))
* **YouTube Music - Player components:** Swipe to dismiss miniplayer not working ([2dfb34e](https://github.com/anddea/revanced-patches/commit/2dfb34e4d48e9bc4bf27d7e8423f9ae7adc62b1d))
* **YouTube Music - SponsorBlock:** Action dialog attached to parent activity ([ff7fa97](https://github.com/anddea/revanced-patches/commit/ff7fa978ea136c16400409488738e74caef10ede))


### Features

* **YouTube - Gemini:** Break long transcription sentences into smaller chunks for better subtitle experience ([dc87d8b](https://github.com/anddea/revanced-patches/commit/dc87d8b8612be02b1c2a5f6e48ef2c3707f2c572))
* **YouTube - Hide action buttons:** Hide new action buttons ([9fe72eb](https://github.com/anddea/revanced-patches/commit/9fe72eb235c2aa1a685c9b7f93fe5612542a6967))
* **YouTube - Hide actions buttons:** Add `Restore old video action bar` setting (`v20.21+`) ([aff0856](https://github.com/anddea/revanced-patches/commit/aff085608c3f50686351d1fc2db1dbbd2da864e8))
* **YouTube - Hide feed components:** Add "Hide 'Invite others to message' card" setting ([0cd9f3d](https://github.com/anddea/revanced-patches/commit/0cd9f3dc088ccf33e53773dd1aa5dc19edb1a190))
* **YouTube - Hide layout components:** Add `Explore menu` filter settings ([09b1ad9](https://github.com/anddea/revanced-patches/commit/09b1ad90cd95fb5073eaab5d9d8af15508eeebcc))
* **YouTube - Hook download actions:** Add `Override Play next in queue` setting (`v20.21+`) ([8f4674c](https://github.com/anddea/revanced-patches/commit/8f4674c705a773965d8ef06b6e0eaf03a2472e87))
* **YouTube - Hook download actions:** Add `Override Play next in queue` setting (for all supported versions), and remove right-side badge ([187c4b3](https://github.com/anddea/revanced-patches/commit/187c4b396d73683a4a30c4e8c4564a874d27b566))
* **YouTube - Miniplayer:** Add `Disable playback with horizontal drag` and `Disable automatic reposition` settings ([7471cf9](https://github.com/anddea/revanced-patches/commit/7471cf9e77d76f2311265ed12a92d848157c6fe3))
* **YouTube - Navigation bar components:** Add `Enable navigation bar animations`, and `Show Settings` settings (`v20.21+`) ([90cae4a](https://github.com/anddea/revanced-patches/commit/90cae4afdf7a006ce2ea1d549590cf0eb9f3bd51))
* **YouTube - Overlay buttons:** Add loop segment button ([bef4820](https://github.com/anddea/revanced-patches/commit/bef4820e98ee6d275e29daa769c12a73e555051f))
* **YouTube - Overlay buttons:** Make overlay buttons scrollable, add `Max buttons in landscape` and `Max buttons in portrait` settings ([5d46119](https://github.com/anddea/revanced-patches/commit/5d46119e2865e59c33e8f5f0937571bd7e694f3e))
* **YouTube - Return YouTube Dislike:** Add like and dislike count to new layout action buttons ([e69522c](https://github.com/anddea/revanced-patches/commit/e69522c48fadfda51d870e01b3f91144de1fc809))
* **YouTube - Seekbar components:** Add "Enable seekbar thumbnails" setting ([75d8969](https://github.com/anddea/revanced-patches/commit/75d8969cec5338521bc7a05dee9a8078282d6ce7))
* **YouTube - Toolbar components:** Add `Show Settings in toolbar` setting ([fcf93bf](https://github.com/anddea/revanced-patches/commit/fcf93bf025ebfaa582206a1c5b9a3c6c1ca37854))
* **YouTube - Wide search bar:** Add support for newer versions ([426f2f4](https://github.com/anddea/revanced-patches/commit/426f2f499a1723a8d7cca12dc1e8445c99b7b098))
* **YouTube & YouTube Music - Spoof video streams:** Default client maintenance ([7aa53cb](https://github.com/anddea/revanced-patches/commit/7aa53cbbdd5139a63647d2e50979b00cfb8bf4e9))
* **YouTube & YouTube Music:** Add `Settings menu filter` patch, replace old settings ([7075602](https://github.com/anddea/revanced-patches/commit/70756028d32467a36cbea0bc82a73aff8755e8df))
* **YouTube & YouTube Music:** Rename `Disable forced auto audio tracks` to `Force original audio` ([299bbaf](https://github.com/anddea/revanced-patches/commit/299bbaf90e4721241208f502164426242446f883))
* **YouTube Music - Flyout menu components:** Add bold `Playback speed` & `Watch on YouTube` icons ([#1648](https://github.com/anddea/revanced-patches/issues/1648)) ([519f86a](https://github.com/anddea/revanced-patches/commit/519f86ac741f0a77ffc99bca16f4941c7d4daff3))
* **YouTube Music - Hide action bar components:** Add `Hide Details button` and `Hide Live chat replay button` settings ([6a5873e](https://github.com/anddea/revanced-patches/commit/6a5873efcbf0db5cb69a5aaccca28cf5731ef03f))
* **YouTube Music:** Add `Third-party lyrics` patch (`v9.15`) ([972ff06](https://github.com/anddea/revanced-patches/commit/972ff0606ede43fd47fa62427b81a6ed293d5998))
* **YouTube Music:** Add `Track crossfade` patch (`v9.15`) ([3474ed5](https://github.com/anddea/revanced-patches/commit/3474ed554a9fa103d4dd030aacbb139efa501f84))
* **YouTube:** Add `Custom DPI` patch ([ba3bdc8](https://github.com/anddea/revanced-patches/commit/ba3bdc84864d1182dc9dc5a09b6848996109e397))
* **YouTube:** Add `Playback in feeds` patch ([e7c191d](https://github.com/anddea/revanced-patches/commit/e7c191d03cad994993759743e6641da811a87a33))

# [4.2.0-dev.14](https://github.com/anddea/revanced-patches/compare/v4.2.0-dev.13...v4.2.0-dev.14) (2026-08-07)


### Bug Fixes

* **YouTube - Seekbar components:** Fix a few issues with seekbar thumbnails ([0a9b2b5](https://github.com/anddea/revanced-patches/commit/0a9b2b5f3b48a30aa0cc1d5da2753c8896221341))

# [4.2.0-dev.13](https://github.com/anddea/revanced-patches/compare/v4.2.0-dev.12...v4.2.0-dev.13) (2026-08-07)


### Bug Fixes

* **YouTube Music - Flyout menu:** Like button was visible in flyout menu for `v9.15` after hiding ([98e5500](https://github.com/anddea/revanced-patches/commit/98e5500b5d1f6137ea50788f299a97c17bf45a5c))


### Features

* **YouTube & YouTube Music:** Rename `Disable forced auto audio tracks` to `Force original audio` ([299bbaf](https://github.com/anddea/revanced-patches/commit/299bbaf90e4721241208f502164426242446f883))

# [4.2.0-dev.12](https://github.com/anddea/revanced-patches/compare/v4.2.0-dev.11...v4.2.0-dev.12) (2026-08-06)


### Bug Fixes

* **YouTube - Settings:** The app language briefly changed when RVX language was updated ([c69adfd](https://github.com/anddea/revanced-patches/commit/c69adfdf11168babdb46897ea9c3e99142dbf030))
* **YouTube - SponsorBlock:** Segments skipped only once when `Skip automatically` was selected ([1267fb8](https://github.com/anddea/revanced-patches/commit/1267fb88aae2b57de4696a3b640104967ba23268))
* **YouTube - Wide search bar:** Fix missing wide search bar in `You` tab for `v20.51` ([2fbde74](https://github.com/anddea/revanced-patches/commit/2fbde74e24304bb954d9aba6c0d7b7cba2b0243b))
* **YouTube Music - Player components:** `Enable thick seekbar` did not work for `v9.15` ([36c85ad](https://github.com/anddea/revanced-patches/commit/36c85ad139b0e12f9a5ca817ae096ad9cf210df3))


### Features

* **YouTube - Gemini:** Break long transcription sentences into smaller chunks for better subtitle experience ([dc87d8b](https://github.com/anddea/revanced-patches/commit/dc87d8b8612be02b1c2a5f6e48ef2c3707f2c572))
* **YouTube - Hide feed components:** Add "Hide 'Invite others to message' card" setting ([0cd9f3d](https://github.com/anddea/revanced-patches/commit/0cd9f3dc088ccf33e53773dd1aa5dc19edb1a190))
* **YouTube - Hide layout components:** Add `Explore menu` filter settings ([09b1ad9](https://github.com/anddea/revanced-patches/commit/09b1ad90cd95fb5073eaab5d9d8af15508eeebcc))
* **YouTube Music:** Add `Third-party lyrics` patch (`v9.15`) ([972ff06](https://github.com/anddea/revanced-patches/commit/972ff0606ede43fd47fa62427b81a6ed293d5998))
* **YouTube:** Add `Custom DPI` patch ([ba3bdc8](https://github.com/anddea/revanced-patches/commit/ba3bdc84864d1182dc9dc5a09b6848996109e397))
* **YouTube:** Add `Playback in feeds` patch ([e7c191d](https://github.com/anddea/revanced-patches/commit/e7c191d03cad994993759743e6641da811a87a33))

# [4.2.0-dev.11](https://github.com/anddea/revanced-patches/compare/v4.2.0-dev.10...v4.2.0-dev.11) (2026-08-03)


### Bug Fixes

* **YouTube - Hide ads:** Add missing filters ([d69d820](https://github.com/anddea/revanced-patches/commit/d69d8207f573146693038ab5d3ef023df658df41))

# [4.2.0-dev.10](https://github.com/anddea/revanced-patches/compare/v4.2.0-dev.9...v4.2.0-dev.10) (2026-08-03)


### Bug Fixes

* **YouTube & YT Music:** Remove required fields for some patch option types ([a54b9b6](https://github.com/anddea/revanced-patches/commit/a54b9b67f5c66148162896e7e0c8cdc2cc74b4ff))

# [4.2.0-dev.9](https://github.com/anddea/revanced-patches/compare/v4.2.0-dev.8...v4.2.0-dev.9) (2026-07-31)


### Features

* **YouTube - Seekbar components:** Add "Enable seekbar thumbnails" setting ([75d8969](https://github.com/anddea/revanced-patches/commit/75d8969cec5338521bc7a05dee9a8078282d6ce7))
* **YouTube - Wide search bar:** Add support for newer versions ([426f2f4](https://github.com/anddea/revanced-patches/commit/426f2f499a1723a8d7cca12dc1e8445c99b7b098))
* **YouTube Music - Flyout menu components:** Add bold `Playback speed` & `Watch on YouTube` icons ([#1648](https://github.com/anddea/revanced-patches/issues/1648)) ([519f86a](https://github.com/anddea/revanced-patches/commit/519f86ac741f0a77ffc99bca16f4941c7d4daff3))

# [4.2.0-dev.8](https://github.com/anddea/revanced-patches/compare/v4.2.0-dev.7...v4.2.0-dev.8) (2026-07-24)


### Bug Fixes

* **YouTube & YouTube Music - Return YouTube Username:** Did not work for some versions ([b60e5c8](https://github.com/anddea/revanced-patches/commit/b60e5c86ae3a9972b685d72aac85ce1d3ca629bb))


### Features

* **YouTube & YouTube Music - Spoof video streams:** Default client maintenance ([7aa53cb](https://github.com/anddea/revanced-patches/commit/7aa53cbbdd5139a63647d2e50979b00cfb8bf4e9))
* **YouTube & YouTube Music:** Add `Settings menu filter` patch, replace old settings ([7075602](https://github.com/anddea/revanced-patches/commit/70756028d32467a36cbea0bc82a73aff8755e8df))

# [4.2.0-dev.7](https://github.com/anddea/revanced-patches/compare/v4.2.0-dev.6...v4.2.0-dev.7) (2026-07-16)


### Bug Fixes

* **YouTube Music - Navigation bar components:** `Replace Samples button` and `Replace Upgrade button` did not apply to `v9.15` ([f1920c8](https://github.com/anddea/revanced-patches/commit/f1920c8581de94f5845898eb830464f9d8c00462))

# [4.2.0-dev.6](https://github.com/anddea/revanced-patches/compare/v4.2.0-dev.5...v4.2.0-dev.6) (2026-07-15)


### Bug Fixes

* **YouTube Music - Disable music video in album:** Did not apply to `v9.15` ([75462be](https://github.com/anddea/revanced-patches/commit/75462be72eb55c1e58b4772c08de6b23766ca824))
* **YouTube Music - Player components:** `Change player background color` did not apply to `v9.15` ([bc526f4](https://github.com/anddea/revanced-patches/commit/bc526f4d774fadf5347ee44da02a0efb5abd93ed))

# [4.2.0-dev.5](https://github.com/anddea/revanced-patches/compare/v4.2.0-dev.4...v4.2.0-dev.5) (2026-07-14)


### Bug Fixes

* **YouTube Music - SponsorBlock:** Action dialog attached to parent activity ([ff7fa97](https://github.com/anddea/revanced-patches/commit/ff7fa978ea136c16400409488738e74caef10ede))


### Features

* **YouTube Music - Hide action bar components:** Add `Hide Details button` and `Hide Live chat replay button` settings ([6a5873e](https://github.com/anddea/revanced-patches/commit/6a5873efcbf0db5cb69a5aaccca28cf5731ef03f))

# [4.2.0-dev.4](https://github.com/anddea/revanced-patches/compare/v4.2.0-dev.3...v4.2.0-dev.4) (2026-07-10)


### Bug Fixes

* **YouTube - Hook download actions:** Prevent crash on hooking playlist download button ([9da5fa4](https://github.com/anddea/revanced-patches/commit/9da5fa4b37bd25237a25f0a60884be1444acebeb))

# [4.2.0-dev.3](https://github.com/anddea/revanced-patches/compare/v4.2.0-dev.2...v4.2.0-dev.3) (2026-07-10)


### Bug Fixes

* **YouTube Music - Player components:** Swipe to dismiss miniplayer not working ([2dfb34e](https://github.com/anddea/revanced-patches/commit/2dfb34e4d48e9bc4bf27d7e8423f9ae7adc62b1d))


### Features

* **YouTube - Hook download actions:** Add `Override Play next in queue` setting (for all supported versions), and remove right-side badge ([187c4b3](https://github.com/anddea/revanced-patches/commit/187c4b396d73683a4a30c4e8c4564a874d27b566))
* **YouTube - Miniplayer:** Add `Disable playback with horizontal drag` and `Disable automatic reposition` settings ([7471cf9](https://github.com/anddea/revanced-patches/commit/7471cf9e77d76f2311265ed12a92d848157c6fe3))

# [4.2.0-dev.2](https://github.com/anddea/revanced-patches/compare/v4.2.0-dev.1...v4.2.0-dev.2) (2026-07-03)


### Bug Fixes

* **YouTube Music - Hide action bar components:** Action bar buttons disappeared with specific settings ([885aa9a](https://github.com/anddea/revanced-patches/commit/885aa9adb75ab97eef9ef8ffe3908662d3e7df02))


### Features

* **YouTube - Hook download actions:** Add `Override Play next in queue` setting (`v20.21+`) ([8f4674c](https://github.com/anddea/revanced-patches/commit/8f4674c705a773965d8ef06b6e0eaf03a2472e87))
* **YouTube - Toolbar components:** Add `Show Settings in toolbar` setting ([fcf93bf](https://github.com/anddea/revanced-patches/commit/fcf93bf025ebfaa582206a1c5b9a3c6c1ca37854))
* **YouTube Music:** Add `Track crossfade` patch (`v9.15`) ([3474ed5](https://github.com/anddea/revanced-patches/commit/3474ed554a9fa103d4dd030aacbb139efa501f84))

# [4.2.0-dev.1](https://github.com/anddea/revanced-patches/compare/v4.1.0...v4.2.0-dev.1) (2026-06-26)


### Features

* **YouTube - Hide action buttons:** Hide new action buttons ([9fe72eb](https://github.com/anddea/revanced-patches/commit/9fe72eb235c2aa1a685c9b7f93fe5612542a6967))
* **YouTube - Hide actions buttons:** Add `Restore old video action bar` setting (`v20.21+`) ([aff0856](https://github.com/anddea/revanced-patches/commit/aff085608c3f50686351d1fc2db1dbbd2da864e8))
* **YouTube - Navigation bar components:** Add `Enable navigation bar animations`, and `Show Settings` settings (`v20.21+`) ([90cae4a](https://github.com/anddea/revanced-patches/commit/90cae4afdf7a006ce2ea1d549590cf0eb9f3bd51))
* **YouTube - Overlay buttons:** Add loop segment button ([bef4820](https://github.com/anddea/revanced-patches/commit/bef4820e98ee6d275e29daa769c12a73e555051f))
* **YouTube - Overlay buttons:** Make overlay buttons scrollable, add `Max buttons in landscape` and `Max buttons in portrait` settings ([5d46119](https://github.com/anddea/revanced-patches/commit/5d46119e2865e59c33e8f5f0937571bd7e694f3e))
* **YouTube - Return YouTube Dislike:** Add like and dislike count to new layout action buttons ([e69522c](https://github.com/anddea/revanced-patches/commit/e69522c48fadfda51d870e01b3f91144de1fc809))

# [4.1.0](https://github.com/anddea/revanced-patches/compare/v4.0.0...v4.1.0) (2026-06-16)


### Bug Fixes

* **YouTube - Change share sheet:** System share sheet did not work previously ([cfd5406](https://github.com/anddea/revanced-patches/commit/cfd5406bb33bc765bf8027b3cca4f99050230491))
* **YouTube - Disable resuming Shorts on startup:** Failed on `v20.05.46` ([dcf233e](https://github.com/anddea/revanced-patches/commit/dcf233e2961c6b43e21f721948a7d5b5512c1419))
* **YouTube - Flyout menu components:** Quality menu was always hidden ([f92e67e](https://github.com/anddea/revanced-patches/commit/f92e67e5325a86d872d539155229c8ae64a0ec7e))
* **YouTube - Settings:** Crashed upon launch in some cases ([42f97f3](https://github.com/anddea/revanced-patches/commit/42f97f336aba8e3888d34faf8640ab950f8d5f94))
* **YouTube - Shorts components:** Action buttons were missing in older versions ([4d0d982](https://github.com/anddea/revanced-patches/commit/4d0d9824945d9ff8798427bbff1df32910896dda))
* **YouTube - Shorts components:** Quality menu had a background blackbox visual bug ([d07e875](https://github.com/anddea/revanced-patches/commit/d07e875f8f42481d621f547ebd4dd3b6b4bc358c))
* **YouTube - Toolbar components:** Channel search rendered a blank screen for specific locales ([62d624d](https://github.com/anddea/revanced-patches/commit/62d624d5caf34b2d3b389aceb117159d6d7ac333))
* **YouTube - Toolbar components:** Channel search rendered blank screen under specific network conditions ([34f74b0](https://github.com/anddea/revanced-patches/commit/34f74b09b72f6b604c1dc3224e1e5f483c048080))
* **YouTube - Video playback:** Speed was capped at 2x for `v20.34+` ([3cb6a25](https://github.com/anddea/revanced-patches/commit/3cb6a25b2b43eed5c4aae8f054f32e5a0cdaa814))
* **YouTube - Visual preferences icons:** Custom branding icons scaling issues fixed ([376fd4e](https://github.com/anddea/revanced-patches/commit/376fd4e929441a4ce0133dc8ecbe431db8f48639))
* **YouTube - Voice Over Translation:** Requesting audio translation did not work ([7fe8ff3](https://github.com/anddea/revanced-patches/commit/7fe8ff3585f3e0d3dc91e63b192cdbe4a520d10e))
* **YouTube Music - Settings:** Import/Export settings did not work ([46e0b15](https://github.com/anddea/revanced-patches/commit/46e0b1592ec09e489bb2ee9d6560e60f04a10f92))
* **YouTube Music:** `v6.2x.xx` failed to patch ([541263e](https://github.com/anddea/revanced-patches/commit/541263e74d6b8be88e6dd1007feb80c6077dbd77))


### Features

* **Reddit:** Drop support, migrated to and updated in [Morphe](https://github.com/MorpheApp/morphe-patches/) ([be90cb1](https://github.com/anddea/revanced-patches/commit/be90cb16cbd17e452a944283c24e26afb9b17efd))
* **YouTube - Hide comments components:** Add `Enable comments carousel filter` setting ([5f857aa](https://github.com/anddea/revanced-patches/commit/5f857aa9bb393f75517a9c5fb073eafb982b9c22))
* **YouTube - Hide layout components:** Add `Hide 'Sync to video' button` setting ([9ed1bf6](https://github.com/anddea/revanced-patches/commit/9ed1bf62425731016485b34e566338ddc2dc00e0))
* **YouTube - Navigation bar components:** Add `Disable auto-hiding navigation bar` setting ([812ca4b](https://github.com/anddea/revanced-patches/commit/812ca4b2c1781618aa77d9317b2a733ee6373b27))
* **YouTube - Settings:** Add `Disable bold icons` setting ([52e022c](https://github.com/anddea/revanced-patches/commit/52e022c36b75f9d0ea0e8bea23fab844f6c66d75))
* **YouTube - Shorts components:** Add Yandex VOT to custom flyout actions, fix custom actions flyout menu ([84e91ed](https://github.com/anddea/revanced-patches/commit/84e91edb3d6afb3cbb058cb9dd56e375ac2bd62c))
* **YouTube - SponsorBlock:** Add submit `Highlight` segments and fix saved time calculation ([a48c18e](https://github.com/anddea/revanced-patches/commit/a48c18eafca6b5bf41b1f009108d85eff005adc9))
* **YouTube - Toolbar components:** Add `Hide search bar back button` setting ([fb378b1](https://github.com/anddea/revanced-patches/commit/fb378b15f07761a5390c4f5dd379f67ae841d84d))
* **YouTube - Toolbar components:** Add channel search ([970fb5b](https://github.com/anddea/revanced-patches/commit/970fb5b22b8f025477c33e2b53a20efc1fb0a377))
* **YouTube - Voice Over Translation:** Add authorization support for requesting live voice translation ([#1555](https://github.com/anddea/revanced-patches/issues/1555)) ([1999294](https://github.com/anddea/revanced-patches/commit/19992946b872a3a9c8bb61506f576c8653c89cdd))
* **YouTube - Voice Over Translation:** Automatically retrieve latest VOT host ([71c8919](https://github.com/anddea/revanced-patches/commit/71c8919b74e86efaff3b7676399ceeb2a009e8b9))
* **YouTube Music - Settings:** Add search to preferences ([b0fa388](https://github.com/anddea/revanced-patches/commit/b0fa388b0c67f298c7c603a21ad211bf20e3c6b6))
* **YouTube:** Add support for `v20.51.39` ([cb37d72](https://github.com/anddea/revanced-patches/commit/cb37d72a434d96daabccb7d3ebdac324b50d2777))

# [4.1.0-dev.9](https://github.com/anddea/revanced-patches/compare/v4.1.0-dev.8...v4.1.0-dev.9) (2026-06-15)


### Bug Fixes

* **YouTube - Toolbar components:** Channel search rendered a blank screen for specific locales ([62d624d](https://github.com/anddea/revanced-patches/commit/62d624d5caf34b2d3b389aceb117159d6d7ac333))

# [4.1.0-dev.8](https://github.com/anddea/revanced-patches/compare/v4.1.0-dev.7...v4.1.0-dev.8) (2026-06-12)


### Bug Fixes

* **YouTube - Toolbar components:** Channel search rendered blank screen under specific network conditions ([34f74b0](https://github.com/anddea/revanced-patches/commit/34f74b09b72f6b604c1dc3224e1e5f483c048080))


### Features

* **YouTube - Toolbar components:** Add `Hide search bar back button` setting ([fb378b1](https://github.com/anddea/revanced-patches/commit/fb378b15f07761a5390c4f5dd379f67ae841d84d))

# [4.1.0-dev.7](https://github.com/anddea/revanced-patches/compare/v4.1.0-dev.6...v4.1.0-dev.7) (2026-06-11)


### Bug Fixes

* **YouTube - Shorts components:** Action buttons were missing in older versions ([4d0d982](https://github.com/anddea/revanced-patches/commit/4d0d9824945d9ff8798427bbff1df32910896dda))


### Features

* **YouTube - Hide layout components:** Add `Hide 'Sync to video' button` setting ([9ed1bf6](https://github.com/anddea/revanced-patches/commit/9ed1bf62425731016485b34e566338ddc2dc00e0))
* **YouTube - Toolbar components:** Add channel search ([970fb5b](https://github.com/anddea/revanced-patches/commit/970fb5b22b8f025477c33e2b53a20efc1fb0a377))

# [4.1.0-dev.6](https://github.com/anddea/revanced-patches/compare/v4.1.0-dev.5...v4.1.0-dev.6) (2026-06-10)


### Features

* **YouTube - Voice Over Translation:** Add authorization support for requesting live voice translation ([#1555](https://github.com/anddea/revanced-patches/issues/1555)) ([1999294](https://github.com/anddea/revanced-patches/commit/19992946b872a3a9c8bb61506f576c8653c89cdd))

# [4.1.0-dev.5](https://github.com/anddea/revanced-patches/compare/v4.1.0-dev.4...v4.1.0-dev.5) (2026-06-06)


### Bug Fixes

* **YouTube - Shorts components:** Quality menu had a background blackbox visual bug ([d07e875](https://github.com/anddea/revanced-patches/commit/d07e875f8f42481d621f547ebd4dd3b6b4bc358c))
* **YouTube - Visual preferences icons:** Custom branding icons scaling issues fixed ([376fd4e](https://github.com/anddea/revanced-patches/commit/376fd4e929441a4ce0133dc8ecbe431db8f48639))


### Features

* **YouTube - Settings:** Add `Disable bold icons` setting ([52e022c](https://github.com/anddea/revanced-patches/commit/52e022c36b75f9d0ea0e8bea23fab844f6c66d75))

# [4.1.0-dev.4](https://github.com/anddea/revanced-patches/compare/v4.1.0-dev.3...v4.1.0-dev.4) (2026-06-04)


### Bug Fixes

* **YouTube - Flyout menu components:** Quality menu was always hidden ([f92e67e](https://github.com/anddea/revanced-patches/commit/f92e67e5325a86d872d539155229c8ae64a0ec7e))
* **YouTube - Settings:** Crashed upon launch in some cases ([42f97f3](https://github.com/anddea/revanced-patches/commit/42f97f336aba8e3888d34faf8640ab950f8d5f94))


### Features

* **YouTube - Shorts components:** Add Yandex VOT to custom flyout actions, fix custom actions flyout menu ([84e91ed](https://github.com/anddea/revanced-patches/commit/84e91edb3d6afb3cbb058cb9dd56e375ac2bd62c))

# [4.1.0-dev.3](https://github.com/anddea/revanced-patches/compare/v4.1.0-dev.2...v4.1.0-dev.3) (2026-06-01)


### Bug Fixes

* **YouTube - Disable resuming Shorts on startup:** Failed on `v20.05.46` ([dcf233e](https://github.com/anddea/revanced-patches/commit/dcf233e2961c6b43e21f721948a7d5b5512c1419))
* **YouTube - Video playback:** Speed was capped at 2x for `v20.34+` ([3cb6a25](https://github.com/anddea/revanced-patches/commit/3cb6a25b2b43eed5c4aae8f054f32e5a0cdaa814))
* **YouTube Music - Settings:** Import/Export settings did not work ([46e0b15](https://github.com/anddea/revanced-patches/commit/46e0b1592ec09e489bb2ee9d6560e60f04a10f92))


### Features

* **YouTube - Navigation bar components:** Add `Disable auto-hiding navigation bar` setting ([812ca4b](https://github.com/anddea/revanced-patches/commit/812ca4b2c1781618aa77d9317b2a733ee6373b27))
* **YouTube - Voice Over Translation:** Automatically retrieve latest VOT host ([71c8919](https://github.com/anddea/revanced-patches/commit/71c8919b74e86efaff3b7676399ceeb2a009e8b9))

# [4.1.0-dev.2](https://github.com/anddea/revanced-patches/compare/v4.1.0-dev.1...v4.1.0-dev.2) (2026-05-29)


### Features

* **YouTube Music - Settings:** Add search to preferences ([b0fa388](https://github.com/anddea/revanced-patches/commit/b0fa388b0c67f298c7c603a21ad211bf20e3c6b6))
* **YouTube:** Add support for `v20.51.39` ([cb37d72](https://github.com/anddea/revanced-patches/commit/cb37d72a434d96daabccb7d3ebdac324b50d2777))

# [4.1.0-dev.1](https://github.com/anddea/revanced-patches/compare/v4.0.1-dev.1...v4.1.0-dev.1) (2026-05-22)


### Bug Fixes

* **YouTube - Change share sheet:** System share sheet did not work previously ([cfd5406](https://github.com/anddea/revanced-patches/commit/cfd5406bb33bc765bf8027b3cca4f99050230491))
* **YouTube - Voice Over Translation:** Requesting audio translation did not work ([7fe8ff3](https://github.com/anddea/revanced-patches/commit/7fe8ff3585f3e0d3dc91e63b192cdbe4a520d10e))


### Features

* **Reddit:** Drop support, migrated to and updated in [Morphe](https://github.com/MorpheApp/morphe-patches/) ([be90cb1](https://github.com/anddea/revanced-patches/commit/be90cb16cbd17e452a944283c24e26afb9b17efd))
* **YouTube - Hide comments components:** Add `Enable comments carousel filter` setting ([5f857aa](https://github.com/anddea/revanced-patches/commit/5f857aa9bb393f75517a9c5fb073eafb982b9c22))
* **YouTube - SponsorBlock:** Add submit `Highlight` segments and fix saved time calculation ([a48c18e](https://github.com/anddea/revanced-patches/commit/a48c18eafca6b5bf41b1f009108d85eff005adc9))

## [4.0.1-dev.1](https://github.com/anddea/revanced-patches/compare/v4.0.0...v4.0.1-dev.1) (2026-05-15)


### Bug Fixes

* **YouTube Music:** `v6.2x.xx` failed to patch ([541263e](https://github.com/anddea/revanced-patches/commit/541263e74d6b8be88e6dd1007feb80c6077dbd77))

# [4.0.0](https://github.com/anddea/revanced-patches/compare/v3.16.0...v4.0.0) (2026-03-27)


### Bug Fixes

* ARSCLib compatibility ([#1404](https://github.com/anddea/revanced-patches/issues/1404)) ([bc75d5a](https://github.com/anddea/revanced-patches/commit/bc75d5a4b05be0915beeafdda6307b014bffcce4))
* **Spoof Wi-Fi connection:** Failed previously ([7187215](https://github.com/anddea/revanced-patches/commit/718721561056a4d2ab225caad6b755c77e07328a))
* **YouTube - Custom branding name:** Custom name did not apply properly ([02b5519](https://github.com/anddea/revanced-patches/commit/02b55191134f012087684f4ef99693413d5e65b2))
* **YouTube - GmsCore:** Crashes because of the wrong intent ([829ec70](https://github.com/anddea/revanced-patches/commit/829ec708013b8a4aa66b8de59c74d0d307491e1b))
* **YouTube - Hide action buttons:** Fix empty spaces when hiding buttons ([bda1ddb](https://github.com/anddea/revanced-patches/commit/bda1ddba6959fd7d25dcb8952d986440ea7d9670))
* **YouTube - Overlay buttons:** Gemini summary could use the wrong markdown for titles ([aac78fd](https://github.com/anddea/revanced-patches/commit/aac78fdb7ce2980647f723c0f3b92f7e4e38c795))
* **YouTube - Voice Over Translation:** Do not show the VOT button if the patch is disabled ([48abec6](https://github.com/anddea/revanced-patches/commit/48abec6b41a1b878a2d24cfb2cf31fb2984c6a72))
* **YouTube & YT Music:** Fix the app crash caused by incorrect resource attribution ([5247736](https://github.com/anddea/revanced-patches/commit/5247736538743e4cec1075dce5d2ba1998816009))
* **YouTube:** Resolved patching error caused by an unexpected array value ([ca3772e](https://github.com/anddea/revanced-patches/commit/ca3772e18029b2b843f7af3b7137390cefeec6a6))


### Code Refactoring

* Migrate to Morphe patcher ([44d12f2](https://github.com/anddea/revanced-patches/commit/44d12f217ca72783c0000c09a3f77f6b0854d490))


### Features

* **YouTube - Gemini:** Redesign, support multiple API keys, add `Ask about this video` ([374b0e5](https://github.com/anddea/revanced-patches/commit/374b0e55b94c00a2a9da4d20bf58108ca71a433e))
* **YouTube - Hide ads:** Add `Hide player popup ads` setting ([06275f4](https://github.com/anddea/revanced-patches/commit/06275f4cf47c039833bf9e5e8ad8442378245a24))
* **YouTube - Overlay buttons:** Add `Gemini 3.1 Flash Lite Preview` and update prompt ([36bca64](https://github.com/anddea/revanced-patches/commit/36bca64ec6112e96d10c55f083492d30f8032e25))
* **YouTube - Overlay buttons:** Use cascade of Gemini models ([56db9b3](https://github.com/anddea/revanced-patches/commit/56db9b3195033ce39af66e8d49b09b436d4419e0))
* **YouTube - Set transcript cookies:** Add "Fix transcript" setting ([7c42e04](https://github.com/anddea/revanced-patches/commit/7c42e042387d0708991450649f8d03ae0176a278))
* **YouTube - Shorts components:** Add Open Shorts with `Regular player fullscreen` ([a5985e9](https://github.com/anddea/revanced-patches/commit/a5985e9bf5078ec7f5296a89e4c78667750e8903))
* **YouTube - Voice Over Translation:** Add Yandex voice-over translation ([#1370](https://github.com/anddea/revanced-patches/issues/1370)) ([889118e](https://github.com/anddea/revanced-patches/commit/889118eb63e2e33560347ad5c0b065d9784150f2))
* **YouTube - Voice Over Translation:** Volume patch fixes, audio proxy, immediate pause on video stop ([#1382](https://github.com/anddea/revanced-patches/issues/1382)) ([6ac278c](https://github.com/anddea/revanced-patches/commit/6ac278cc65b8e55d9f434c8b479665a00c17bedc))
* **YouTube & YT Music - Spoof video streams:** Match Morphe ([43cab65](https://github.com/anddea/revanced-patches/commit/43cab65290c3ca17c3d56a952479f1d20b83cf36))
* **YouTube, YT Music & Reddit:** Add credits ([b20f2f1](https://github.com/anddea/revanced-patches/commit/b20f2f1cb8e35ddc9cf9d7e1f8d6f84e81d462a1))
* **YouTube:** Add `Reload video` patch & reduce patches bundle size ([33fdf51](https://github.com/anddea/revanced-patches/commit/33fdf51520946ae35ba2181eaf17d6ad7c2cc44e))
* **YouTube:** Remove `Change live ring click action` patch ([bc40616](https://github.com/anddea/revanced-patches/commit/bc406169a060e9da486b67a0a3436a46154dd035))


### BREAKING CHANGES

* Patches are now migrated to Morphe patcher

Signed-off-by: Aaron Veil <70171475+anddea@users.noreply.github.com>

# [4.0.0-dev.13](https://github.com/anddea/revanced-patches/compare/v4.0.0-dev.12...v4.0.0-dev.13) (2026-03-26)


### Features

* **YouTube - Gemini:** Redesign, support multiple API keys, add `Ask about this video` ([374b0e5](https://github.com/anddea/revanced-patches/commit/374b0e55b94c00a2a9da4d20bf58108ca71a433e))

# [4.0.0-dev.12](https://github.com/anddea/revanced-patches/compare/v4.0.0-dev.11...v4.0.0-dev.12) (2026-03-25)


### Bug Fixes

* **YouTube:** Resolved patching error caused by an unexpected array value ([ca3772e](https://github.com/anddea/revanced-patches/commit/ca3772e18029b2b843f7af3b7137390cefeec6a6))

# [4.0.0-dev.11](https://github.com/anddea/revanced-patches/compare/v4.0.0-dev.10...v4.0.0-dev.11) (2026-03-25)


### Bug Fixes

* **YouTube - Custom branding name:** Custom name did not apply properly ([02b5519](https://github.com/anddea/revanced-patches/commit/02b55191134f012087684f4ef99693413d5e65b2))
* **YouTube & YT Music:** Fix the app crash caused by incorrect resource attribution ([5247736](https://github.com/anddea/revanced-patches/commit/5247736538743e4cec1075dce5d2ba1998816009))


### Features

* **YouTube - Hide ads:** Add `Hide player popup ads` setting ([06275f4](https://github.com/anddea/revanced-patches/commit/06275f4cf47c039833bf9e5e8ad8442378245a24))
* **YouTube - Set transcript cookies:** Add "Fix transcript" setting ([7c42e04](https://github.com/anddea/revanced-patches/commit/7c42e042387d0708991450649f8d03ae0176a278))
* **YouTube - Shorts components:** Add Open Shorts with `Regular player fullscreen` ([a5985e9](https://github.com/anddea/revanced-patches/commit/a5985e9bf5078ec7f5296a89e4c78667750e8903))
* **YouTube:** Remove `Change live ring click action` patch ([bc40616](https://github.com/anddea/revanced-patches/commit/bc406169a060e9da486b67a0a3436a46154dd035))

# [4.0.0-dev.10](https://github.com/anddea/revanced-patches/compare/v4.0.0-dev.9...v4.0.0-dev.10) (2026-03-24)


### Features

* **YouTube:** Add `Reload video` patch & reduce patches bundle size ([33fdf51](https://github.com/anddea/revanced-patches/commit/33fdf51520946ae35ba2181eaf17d6ad7c2cc44e))

# [4.0.0-dev.9](https://github.com/anddea/revanced-patches/compare/v4.0.0-dev.8...v4.0.0-dev.9) (2026-03-23)


### Bug Fixes

* **YouTube - Hide action buttons:** Fix empty spaces when hiding buttons ([bda1ddb](https://github.com/anddea/revanced-patches/commit/bda1ddba6959fd7d25dcb8952d986440ea7d9670))

# [4.0.0-dev.8](https://github.com/anddea/revanced-patches/compare/v4.0.0-dev.7...v4.0.0-dev.8) (2026-03-16)


### Bug Fixes

* **YouTube - Overlay buttons:** Gemini summary could use the wrong markdown for titles ([aac78fd](https://github.com/anddea/revanced-patches/commit/aac78fdb7ce2980647f723c0f3b92f7e4e38c795))


### Features

* **YouTube, YT Music & Reddit:** Add credits ([b20f2f1](https://github.com/anddea/revanced-patches/commit/b20f2f1cb8e35ddc9cf9d7e1f8d6f84e81d462a1))

# [4.0.0-dev.7](https://github.com/anddea/revanced-patches/compare/v4.0.0-dev.6...v4.0.0-dev.7) (2026-03-12)


### Features

* **YouTube - Overlay buttons:** Add `Gemini 3.1 Flash Lite Preview` and update prompt ([36bca64](https://github.com/anddea/revanced-patches/commit/36bca64ec6112e96d10c55f083492d30f8032e25))
* **YouTube & YT Music - Spoof video streams:** Match Morphe ([43cab65](https://github.com/anddea/revanced-patches/commit/43cab65290c3ca17c3d56a952479f1d20b83cf36))

# [4.0.0-dev.6](https://github.com/anddea/revanced-patches/compare/v4.0.0-dev.5...v4.0.0-dev.6) (2026-03-05)


### Bug Fixes

* ARSCLib compatibility ([#1404](https://github.com/anddea/revanced-patches/issues/1404)) ([bc75d5a](https://github.com/anddea/revanced-patches/commit/bc75d5a4b05be0915beeafdda6307b014bffcce4))


### Features

* **YouTube - Overlay buttons:** Use cascade of Gemini models ([56db9b3](https://github.com/anddea/revanced-patches/commit/56db9b3195033ce39af66e8d49b09b436d4419e0))

# [4.0.0-dev.5](https://github.com/anddea/revanced-patches/compare/v4.0.0-dev.4...v4.0.0-dev.5) (2026-02-20)


### Bug Fixes

* **YouTube - GmsCore:** Crashes because of the wrong intent ([829ec70](https://github.com/anddea/revanced-patches/commit/829ec708013b8a4aa66b8de59c74d0d307491e1b))

# [4.0.0-dev.4](https://github.com/anddea/revanced-patches/compare/v4.0.0-dev.3...v4.0.0-dev.4) (2026-02-19)


### Features

* **YouTube - Voice Over Translation:** Volume patch fixes, audio proxy, immediate pause on video stop ([#1382](https://github.com/anddea/revanced-patches/issues/1382)) ([6ac278c](https://github.com/anddea/revanced-patches/commit/6ac278cc65b8e55d9f434c8b479665a00c17bedc))

# [4.0.0-dev.3](https://github.com/anddea/revanced-patches/compare/v4.0.0-dev.2...v4.0.0-dev.3) (2026-02-15)


### Bug Fixes

* **YouTube - Voice Over Translation:** Do not show the VOT button if the patch is disabled ([48abec6](https://github.com/anddea/revanced-patches/commit/48abec6b41a1b878a2d24cfb2cf31fb2984c6a72)), closes [/github.com/anddea/revanced-patches/pull/1370#issuecomment-3901622830](https://github.com//github.com/anddea/revanced-patches/pull/1370/issues/issuecomment-3901622830)

# [4.0.0-dev.2](https://github.com/anddea/revanced-patches/compare/v4.0.0-dev.1...v4.0.0-dev.2) (2026-02-14)


### Bug Fixes

* **Spoof Wi-Fi connection:** Failed previously ([7187215](https://github.com/anddea/revanced-patches/commit/718721561056a4d2ab225caad6b755c77e07328a))

# [4.0.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.17.0-dev.1...v4.0.0-dev.1) (2026-02-13)


### Code Refactoring

* Migrate to Morphe patcher ([44d12f2](https://github.com/anddea/revanced-patches/commit/44d12f217ca72783c0000c09a3f77f6b0854d490))


### BREAKING CHANGES

* Patches are now migrated to Morphe patcher

Signed-off-by: Aaron Veil <70171475+anddea@users.noreply.github.com>

# [3.17.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.16.0...v3.17.0-dev.1) (2026-02-13)


### Features

* **YouTube - Voice Over Translation:** Add Yandex voice-over translation ([#1370](https://github.com/anddea/revanced-patches/issues/1370)) ([889118e](https://github.com/anddea/revanced-patches/commit/889118eb63e2e33560347ad5c0b065d9784150f2))

# [3.16.0](https://github.com/anddea/revanced-patches/compare/v3.15.0...v3.16.0) (2026-01-30)


### Bug Fixes

* **YouTube - Overlay buttons:** Fix issues with Gemini transcription failures and the UI layout of subtitles ([77c52ee](https://github.com/anddea/revanced-patches/commit/77c52ee38ceb9c6151f44de125b6b93b837763d1))
* **YouTube & YT Music:** Remove no longer working `Android No SDK` client from clients order ([ce23663](https://github.com/anddea/revanced-patches/commit/ce23663bf977c42accba4797576b415b6327ee96))
* **YouTube, YT Music & Reddit - Translations:** Do not add the Translations preference when the `Translations` patch is disabled ([2abf4ae](https://github.com/anddea/revanced-patches/commit/2abf4aecca9b45ce8f4486ff0b6cb0bffa850db9))


### Features

* **YouTube - Overlay buttons:** Add `Seal Plus` downloader ([98fb5d6](https://github.com/anddea/revanced-patches/commit/98fb5d63738997cd3a115c98d4bfc01971e76445))
* **YouTube - Overlay buttons:** Allow simultaneous summary and transcription operations, cache summaries and transcriptions for all videos until the app is restarted ([7325d2a](https://github.com/anddea/revanced-patches/commit/7325d2aae355fd968bea6439d9acc796f0c15e20))
* **YouTube - Overlay buttons:** Improve the translation workflow of subtitles after Yandex transcription ([88e54e6](https://github.com/anddea/revanced-patches/commit/88e54e64db3778c14a2d5cdecc6516632eae1875))
* **YouTube - Overlay buttons:** Update Gemini to `Gemini 3 Flash Preview` and fallback to `Gemini 2.5 Flash` ([16c53da](https://github.com/anddea/revanced-patches/commit/16c53dad17fdf6b1f8ae2d71d7f4825744f8ae5f))

# [3.16.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.16.0-dev.1...v3.16.0-dev.2) (2026-01-30)


### Bug Fixes

* **YouTube & YT Music:** Remove no longer working `Android No SDK` client from clients order ([ce23663](https://github.com/anddea/revanced-patches/commit/ce23663bf977c42accba4797576b415b6327ee96))

# [3.16.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.15.0...v3.16.0-dev.1) (2026-01-29)


### Bug Fixes

* **YouTube - Overlay buttons:** Fix issues with Gemini transcription failures and the UI layout of subtitles ([77c52ee](https://github.com/anddea/revanced-patches/commit/77c52ee38ceb9c6151f44de125b6b93b837763d1))
* **YouTube, YT Music & Reddit - Translations:** Do not add the Translations preference when the `Translations` patch is disabled ([2abf4ae](https://github.com/anddea/revanced-patches/commit/2abf4aecca9b45ce8f4486ff0b6cb0bffa850db9))


### Features

* **YouTube - Overlay buttons:** Add `Seal Plus` downloader ([98fb5d6](https://github.com/anddea/revanced-patches/commit/98fb5d63738997cd3a115c98d4bfc01971e76445))
* **YouTube - Overlay buttons:** Allow simultaneous summary and transcription operations, cache summaries and transcriptions for all videos until the app is restarted ([7325d2a](https://github.com/anddea/revanced-patches/commit/7325d2aae355fd968bea6439d9acc796f0c15e20))
* **YouTube - Overlay buttons:** Improve the translation workflow of subtitles after Yandex transcription ([88e54e6](https://github.com/anddea/revanced-patches/commit/88e54e64db3778c14a2d5cdecc6516632eae1875))
* **YouTube - Overlay buttons:** Update Gemini to `Gemini 3 Flash Preview` and fallback to `Gemini 2.5 Flash` ([16c53da](https://github.com/anddea/revanced-patches/commit/16c53dad17fdf6b1f8ae2d71d7f4825744f8ae5f))

# [3.15.0](https://github.com/anddea/revanced-patches/compare/v3.14.0...v3.15.0) (2026-01-01)


### Bug Fixes

* **YouTube - Swipe controls:** Validate swipe zones before intercepting for delay ([46480ca](https://github.com/anddea/revanced-patches/commit/46480cac2b119aa07108806c3ccf3bf4da7329db))
* **YouTube Music:** Fix crashes on Android 5-6 ([#1321](https://github.com/anddea/revanced-patches/issues/1321)) ([d13adb5](https://github.com/anddea/revanced-patches/commit/d13adb5401536d7d10a9d223b4d2232f37cd79d7))
* **YouTube:** External downloader was not selectable ([6752d2a](https://github.com/anddea/revanced-patches/commit/6752d2a8138a0499f5f236bccf3088314347547e))


### Features

* Align with RVX [[v5.13.1-dev.2](https://github.com/inotia00/revanced-patches/releases/tag/v5.13.1-dev.2)] ([b73819f](https://github.com/anddea/revanced-patches/commit/b73819f5d28b65c0c5f5b334decd0dd327cedf61))
* Align with RVX [[v5.13.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.13.1)] ([899a8c0](https://github.com/anddea/revanced-patches/commit/899a8c0b809925ea596870f6090e277dd2ffc02f))
* Align with RVX [[v5.14.1-dev.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.14.1-dev.1)] ([ab3f98c](https://github.com/anddea/revanced-patches/commit/ab3f98cb315b9b797b44ac36d7e93c0eb742aca5))
* Align with RVX [[v5.14.1-dev.2](https://github.com/inotia00/revanced-patches/releases/tag/v5.14.1-dev.2)] ([2790767](https://github.com/anddea/revanced-patches/commit/2790767543711a8e2f16c76ab5b28a874fdd1d14))
* Align with RVX [[v5.14.1-dev.3](https://github.com/inotia00/revanced-patches/releases/tag/v5.14.1-dev.3)] ([d1f40ad](https://github.com/anddea/revanced-patches/commit/d1f40ad31aedc895cb6cc316a40fdd90f66f4700))
* Align with RVX [[v5.14.1-dev.5](https://github.com/inotia00/revanced-patches/releases/tag/v5.14.1-dev.5)] ([1f4fee9](https://github.com/anddea/revanced-patches/commit/1f4fee9c4fd04e15bf3f2ee3fba13cbae6b537a2))
* Align with RVX [[v5.14.1-dev.8](https://github.com/inotia00/revanced-patches/releases/tag/v5.14.1-dev.8)] ([e97a77d](https://github.com/anddea/revanced-patches/commit/e97a77dc3bb324d08dc83d4235b44228552378cd))
* Align with RVX [[v5.14.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.14.1)] ([8c04286](https://github.com/anddea/revanced-patches/commit/8c04286ec28e591399db18932c22aa6ee8b0828f))
* **Reddit:** Add `Translations` patch ([d0ab25e](https://github.com/anddea/revanced-patches/commit/d0ab25e06d917464807fc3739cdc264a2c9e67d7))
* **YouTube - Custom branding icon:** Add `Xisr Aurora`, `Xisr Evergreen` & `Xisr White` icons ([#1320](https://github.com/anddea/revanced-patches/issues/1320)) ([f945cb7](https://github.com/anddea/revanced-patches/commit/f945cb7669ab466c7194c877d5a0fe20701dfe15))
* **YouTube - Custom branding icon:** Add `Xisr Winter` icon ([#1300](https://github.com/anddea/revanced-patches/issues/1300)) ([2fb13f0](https://github.com/anddea/revanced-patches/commit/2fb13f06e8a2227025edcc5e58da9165722ecd20))
* **YouTube - Swipe controls:** Add `Speed and seek gestures delay` setting to defer horizontal swipe gestures to prevent conflict with pinch-to-zoom ([8dfd715](https://github.com/anddea/revanced-patches/commit/8dfd715a3ff596afc6242b633480167662f3ce28))
* **YouTube - Swipe controls:** Add `Swipe gestures delay` instead of `Speed and seek gestures delay` ([90dcc64](https://github.com/anddea/revanced-patches/commit/90dcc64ac5b4d5cceef6caa475e4d5c4aca0578e))

# [3.15.0-dev.9](https://github.com/anddea/revanced-patches/compare/v3.15.0-dev.8...v3.15.0-dev.9) (2025-12-31)


### Features

* Align with RVX [[v5.14.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.14.1)] ([8c04286](https://github.com/anddea/revanced-patches/commit/8c04286ec28e591399db18932c22aa6ee8b0828f))

# [3.15.0-dev.8](https://github.com/anddea/revanced-patches/compare/v3.15.0-dev.7...v3.15.0-dev.8) (2025-12-28)


### Bug Fixes

* **YouTube Music:** Fix crashes on Android 5-6 ([#1321](https://github.com/anddea/revanced-patches/issues/1321)) ([d13adb5](https://github.com/anddea/revanced-patches/commit/d13adb5401536d7d10a9d223b4d2232f37cd79d7))


### Features

* Align with RVX [[v5.14.1-dev.8](https://github.com/inotia00/revanced-patches/releases/tag/v5.14.1-dev.8)] ([e97a77d](https://github.com/anddea/revanced-patches/commit/e97a77dc3bb324d08dc83d4235b44228552378cd))
* **YouTube - Custom branding icon:** Add `Xisr Aurora`, `Xisr Evergreen` & `Xisr White` icons ([#1320](https://github.com/anddea/revanced-patches/issues/1320)) ([f945cb7](https://github.com/anddea/revanced-patches/commit/f945cb7669ab466c7194c877d5a0fe20701dfe15))

# [3.15.0-dev.7](https://github.com/anddea/revanced-patches/compare/v3.15.0-dev.6...v3.15.0-dev.7) (2025-12-14)


### Features

* Align with RVX [[v5.14.1-dev.5](https://github.com/inotia00/revanced-patches/releases/tag/v5.14.1-dev.5)] ([1f4fee9](https://github.com/anddea/revanced-patches/commit/1f4fee9c4fd04e15bf3f2ee3fba13cbae6b537a2))

# [3.15.0-dev.6](https://github.com/anddea/revanced-patches/compare/v3.15.0-dev.5...v3.15.0-dev.6) (2025-12-11)


### Bug Fixes

* **YouTube - Swipe controls:** Validate swipe zones before intercepting for delay ([46480ca](https://github.com/anddea/revanced-patches/commit/46480cac2b119aa07108806c3ccf3bf4da7329db))
* **YouTube:** External downloader was not selectable ([6752d2a](https://github.com/anddea/revanced-patches/commit/6752d2a8138a0499f5f236bccf3088314347547e))


### Features

* Align with RVX [[v5.14.1-dev.3](https://github.com/inotia00/revanced-patches/releases/tag/v5.14.1-dev.3)] ([d1f40ad](https://github.com/anddea/revanced-patches/commit/d1f40ad31aedc895cb6cc316a40fdd90f66f4700))
* **Reddit:** Add `Translations` patch ([d0ab25e](https://github.com/anddea/revanced-patches/commit/d0ab25e06d917464807fc3739cdc264a2c9e67d7))

# [3.15.0-dev.5](https://github.com/anddea/revanced-patches/compare/v3.15.0-dev.4...v3.15.0-dev.5) (2025-12-09)


### Features

* **YouTube - Swipe controls:** Add `Swipe gestures delay` instead of `Speed and seek gestures delay` ([90dcc64](https://github.com/anddea/revanced-patches/commit/90dcc64ac5b4d5cceef6caa475e4d5c4aca0578e))

# [3.15.0-dev.4](https://github.com/anddea/revanced-patches/compare/v3.15.0-dev.3...v3.15.0-dev.4) (2025-12-09)


### Features

* Align with RVX [[v5.14.1-dev.2](https://github.com/inotia00/revanced-patches/releases/tag/v5.14.1-dev.2)] ([2790767](https://github.com/anddea/revanced-patches/commit/2790767543711a8e2f16c76ab5b28a874fdd1d14))
* **YouTube - Custom branding icon:** Add `Xisr Winter` icon ([#1300](https://github.com/anddea/revanced-patches/issues/1300)) ([2fb13f0](https://github.com/anddea/revanced-patches/commit/2fb13f06e8a2227025edcc5e58da9165722ecd20))

# [3.15.0-dev.3](https://github.com/anddea/revanced-patches/compare/v3.15.0-dev.2...v3.15.0-dev.3) (2025-11-20)


### Features

* Align with RVX [[v5.14.1-dev.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.14.1-dev.1)] ([ab3f98c](https://github.com/anddea/revanced-patches/commit/ab3f98cb315b9b797b44ac36d7e93c0eb742aca5))

# [3.15.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.15.0-dev.1...v3.15.0-dev.2) (2025-11-16)


### Features

* Align with RVX [[v5.13.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.13.1)] ([899a8c0](https://github.com/anddea/revanced-patches/commit/899a8c0b809925ea596870f6090e277dd2ffc02f))

# [3.15.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.14.0...v3.15.0-dev.1) (2025-11-02)


### Features

* Align with RVX [[v5.13.1-dev.2](https://github.com/inotia00/revanced-patches/releases/tag/v5.13.1-dev.2)] ([b73819f](https://github.com/anddea/revanced-patches/commit/b73819f5d28b65c0c5f5b334decd0dd327cedf61))
* **YouTube - Swipe controls:** Add `Speed and seek gestures delay` setting to defer horizontal swipe gestures to prevent conflict with pinch-to-zoom ([8dfd715](https://github.com/anddea/revanced-patches/commit/8dfd715a3ff596afc6242b633480167662f3ce28))

# [3.14.0](https://github.com/anddea/revanced-patches/compare/v3.13.0...v3.14.0) (2025-10-05)


### Bug Fixes

* **NetWall - Unlock Premium:** Add signature check bypass to avoid app crashes ([decae27](https://github.com/anddea/revanced-patches/commit/decae2732d9eeaa5dd44049ad644d8d7db60ab0d))
* **Spotify - Sanitize sharing links:** Bring back original logic ([40a14f4](https://github.com/anddea/revanced-patches/commit/40a14f46aab645e51a2c64df5b466691725f9b27))
* **YouTube - Player components:** Hide new end screen cards ([4e7aeb9](https://github.com/anddea/revanced-patches/commit/4e7aeb92ba87bc47915b614fbc61a644c154cc6b))
* **YouTube - Settings:** Leaving RVX settings crashed the app ([52f912d](https://github.com/anddea/revanced-patches/commit/52f912dfe96aea04d422bb046eb21132ce8114f1))
* **YouTube:** Remove a dependency patch from the patch list ([04a99a3](https://github.com/anddea/revanced-patches/commit/04a99a39f39f97f1349deeb4f392dc1c0d37470f))


### Features

* Align with RVX [[v5.12.1-dev.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.12.1-dev.1)] ([cb6e81c](https://github.com/anddea/revanced-patches/commit/cb6e81ce4dcdbb89b04b3be00c30c980073996a6))
* Align with RVX [[v5.12.1-dev.2](https://github.com/inotia00/revanced-patches/releases/tag/v5.12.1-dev.2)] ([beaea80](https://github.com/anddea/revanced-patches/commit/beaea80992dd1bdba1d8c90ff83a922d1f945bcf))
* Align with RVX [[v5.12.1-dev.4](https://github.com/inotia00/revanced-patches/releases/tag/v5.12.1-dev.4)] ([cffeb04](https://github.com/anddea/revanced-patches/commit/cffeb04471201418cb7d533533d1e42e2aaa87c9))
* Align with RVX [[v5.12.1-dev.5](https://github.com/inotia00/revanced-patches/releases/tag/v5.12.1-dev.5)] ([4c86848](https://github.com/anddea/revanced-patches/commit/4c868480db85028b3c9506e7495148cfa731eb5f))
* Align with RVX [[v5.12.1-dev.6](https://github.com/inotia00/revanced-patches/releases/tag/v5.12.1-dev.6)] ([fd42fc5](https://github.com/anddea/revanced-patches/commit/fd42fc54b19940c5e7e06fcd731a9df3e2536430))
* Align with RVX [[v5.12.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.12.1)] ([d439b18](https://github.com/anddea/revanced-patches/commit/d439b18ec2e02edad41b91059e746b44ccc1051a))
* **NetWall:** Add `Unlock Premium` patch ([9f63cdc](https://github.com/anddea/revanced-patches/commit/9f63cdcd5c2c8169864a25d77606e05ee3834a0b))

# [3.14.0-dev.9](https://github.com/anddea/revanced-patches/compare/v3.14.0-dev.8...v3.14.0-dev.9) (2025-10-04)


### Features

* Align with RVX [[v5.12.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.12.1)] ([d439b18](https://github.com/anddea/revanced-patches/commit/d439b18ec2e02edad41b91059e746b44ccc1051a))

# [3.14.0-dev.8](https://github.com/anddea/revanced-patches/compare/v3.14.0-dev.7...v3.14.0-dev.8) (2025-10-03)


### Bug Fixes

* **NetWall - Unlock Premium:** Add signature check bypass to avoid app crashes ([decae27](https://github.com/anddea/revanced-patches/commit/decae2732d9eeaa5dd44049ad644d8d7db60ab0d))

# [3.14.0-dev.7](https://github.com/anddea/revanced-patches/compare/v3.14.0-dev.6...v3.14.0-dev.7) (2025-10-01)


### Bug Fixes

* **Spotify - Sanitize sharing links:** Bring back original logic ([40a14f4](https://github.com/anddea/revanced-patches/commit/40a14f46aab645e51a2c64df5b466691725f9b27))


### Features

* Align with RVX [[v5.12.1-dev.6](https://github.com/inotia00/revanced-patches/releases/tag/v5.12.1-dev.6)] ([fd42fc5](https://github.com/anddea/revanced-patches/commit/fd42fc54b19940c5e7e06fcd731a9df3e2536430))
* **NetWall:** Add `Unlock Premium` patch ([9f63cdc](https://github.com/anddea/revanced-patches/commit/9f63cdcd5c2c8169864a25d77606e05ee3834a0b))

# [3.14.0-dev.6](https://github.com/anddea/revanced-patches/compare/v3.14.0-dev.5...v3.14.0-dev.6) (2025-09-28)


### Bug Fixes

* **YouTube - Player components:** Hide new end screen cards ([4e7aeb9](https://github.com/anddea/revanced-patches/commit/4e7aeb92ba87bc47915b614fbc61a644c154cc6b))


### Features

* Align with RVX [[v5.12.1-dev.5](https://github.com/inotia00/revanced-patches/releases/tag/v5.12.1-dev.5)] ([4c86848](https://github.com/anddea/revanced-patches/commit/4c868480db85028b3c9506e7495148cfa731eb5f))

# [3.14.0-dev.5](https://github.com/anddea/revanced-patches/compare/v3.14.0-dev.4...v3.14.0-dev.5) (2025-09-27)


### Bug Fixes

* **YouTube - Settings:** Leaving RVX settings crashed the app ([52f912d](https://github.com/anddea/revanced-patches/commit/52f912dfe96aea04d422bb046eb21132ce8114f1))

# [3.14.0-dev.4](https://github.com/anddea/revanced-patches/compare/v3.14.0-dev.3...v3.14.0-dev.4) (2025-09-27)


### Features

* Align with RVX [[v5.12.1-dev.4](https://github.com/inotia00/revanced-patches/releases/tag/v5.12.1-dev.4)] ([cffeb04](https://github.com/anddea/revanced-patches/commit/cffeb04471201418cb7d533533d1e42e2aaa87c9))

# [3.14.0-dev.3](https://github.com/anddea/revanced-patches/compare/v3.14.0-dev.2...v3.14.0-dev.3) (2025-09-26)


### Bug Fixes

* **YouTube:** Remove a dependency patch from the patch list ([04a99a3](https://github.com/anddea/revanced-patches/commit/04a99a39f39f97f1349deeb4f392dc1c0d37470f))

# [3.14.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.14.0-dev.1...v3.14.0-dev.2) (2025-09-26)


### Features

* Align with RVX [[v5.12.1-dev.2](https://github.com/inotia00/revanced-patches/releases/tag/v5.12.1-dev.2)] ([beaea80](https://github.com/anddea/revanced-patches/commit/beaea80992dd1bdba1d8c90ff83a922d1f945bcf))

# [3.14.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.13.0...v3.14.0-dev.1) (2025-09-24)


### Features

* Align with RVX [[v5.12.1-dev.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.12.1-dev.1)] ([cb6e81c](https://github.com/anddea/revanced-patches/commit/cb6e81ce4dcdbb89b04b3be00c30c980073996a6))

# [3.13.0](https://github.com/anddea/revanced-patches/compare/v3.12.0...v3.13.0) (2025-09-17)


### Bug Fixes

* **Spotify - Lyrics search:** Debounce track metadata updates to prevent app unresponsiveness ([ef8c397](https://github.com/anddea/revanced-patches/commit/ef8c397a1ce2a2005d145e0fd045d23fd7d979c9))
* **Spotify:** Remove broken `Spoof client` patch ([6a532df](https://github.com/anddea/revanced-patches/commit/6a532df82a09a60ce385ad72fffe5c6f2a7a09ca))
* **YouTube:** Address small inconsistencies that caused the app to crash ([6a3043f](https://github.com/anddea/revanced-patches/commit/6a3043f8980783104cbc466205d38d6c0f6ba33d))


### Features

* Align with RVX [[v5.11.1-dev.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.11.1-dev.1)] ([afda4b4](https://github.com/anddea/revanced-patches/commit/afda4b4fa6c3a6dd68d39f81703734806752a02b))
* Align with RVX [[v5.11.1-dev.2](https://github.com/inotia00/revanced-patches/releases/tag/v5.11.1-dev.2)] ([c2040ff](https://github.com/anddea/revanced-patches/commit/c2040ff4b964797e5a953b7c61fa0cbc31ed8d0d))
* Align with RVX [[v5.11.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.11.1)] ([3787b58](https://github.com/anddea/revanced-patches/commit/3787b58dd0af32a2d419d1673df42b290bcc4d3c))
* **YouTube - Description components:** Add `Hide Hype points` setting ([12cec3f](https://github.com/anddea/revanced-patches/commit/12cec3f91afd587f1ccd263707e146e4159419bd))
* **YouTube - Feed components:** Add `Hide subscriptions section header` setting ([ea8673a](https://github.com/anddea/revanced-patches/commit/ea8673aa3e8117c52c6d03153eaaf4d5ef97b951))

# [3.13.0-dev.4](https://github.com/anddea/revanced-patches/compare/v3.13.0-dev.3...v3.13.0-dev.4) (2025-09-16)


### Bug Fixes

* **Spotify:** Remove broken `Spoof client` patch ([6a532df](https://github.com/anddea/revanced-patches/commit/6a532df82a09a60ce385ad72fffe5c6f2a7a09ca))


### Features

* Align with RVX [[v5.11.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.11.1)] ([3787b58](https://github.com/anddea/revanced-patches/commit/3787b58dd0af32a2d419d1673df42b290bcc4d3c))
* **YouTube - Feed components:** Add `Hide subscriptions section header` setting ([ea8673a](https://github.com/anddea/revanced-patches/commit/ea8673aa3e8117c52c6d03153eaaf4d5ef97b951))

# [3.13.0-dev.3](https://github.com/anddea/revanced-patches/compare/v3.13.0-dev.2...v3.13.0-dev.3) (2025-09-15)


### Features

* Align with RVX [[v5.11.1-dev.2](https://github.com/inotia00/revanced-patches/releases/tag/v5.11.1-dev.2)] ([c2040ff](https://github.com/anddea/revanced-patches/commit/c2040ff4b964797e5a953b7c61fa0cbc31ed8d0d))
* **YouTube - Description components:** Add `Hide Hype points` setting ([12cec3f](https://github.com/anddea/revanced-patches/commit/12cec3f91afd587f1ccd263707e146e4159419bd))

# [3.13.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.13.0-dev.1...v3.13.0-dev.2) (2025-09-07)


### Bug Fixes

* **YouTube:** Address small inconsistencies that caused the app to crash ([6a3043f](https://github.com/anddea/revanced-patches/commit/6a3043f8980783104cbc466205d38d6c0f6ba33d))

# [3.13.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.12.0...v3.13.0-dev.1) (2025-09-07)


### Features

* Align with RVX [[v5.11.1-dev.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.11.1-dev.1)] ([afda4b4](https://github.com/anddea/revanced-patches/commit/afda4b4fa6c3a6dd68d39f81703734806752a02b))

# [3.12.0](https://github.com/anddea/revanced-patches/compare/v3.11.0...v3.12.0) (2025-09-02)


### Bug Fixes

* **YouTube - Disable forced auto audio tracks:** Disable the A/B feature flag that forces localized audio ([9f8726f](https://github.com/anddea/revanced-patches/commit/9f8726f8e45df1aa6db444c035ff2620457f767e))
* **YouTube - Overlay buttons:** Correctly display Gemini and Yandex transcriptions by adding the missing layout ([70569ea](https://github.com/anddea/revanced-patches/commit/70569ea4a69abb04553d16e00e230218b14202f5))


### Features

* Align with RVX [[v5.10.1-dev.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.10.1-dev.1)] ([eecc666](https://github.com/anddea/revanced-patches/commit/eecc666ba02114d53fa79989bd544de20d1e95f7))
* Align with RVX [[v5.10.1-dev.2](https://github.com/inotia00/revanced-patches/releases/tag/v5.10.1-dev.2)] ([8e0d8ed](https://github.com/anddea/revanced-patches/commit/8e0d8edeb160b02dd91d8be298462752c1c9d801))
* Align with RVX [[v5.10.1-dev.3](https://github.com/inotia00/revanced-patches/releases/tag/v5.10.1-dev.3)] ([7c3db43](https://github.com/anddea/revanced-patches/commit/7c3db43eb5b541ee6eb1eb4f2407504e260f2328))
* Align with RVX [[v5.10.1-dev.4](https://github.com/inotia00/revanced-patches/releases/tag/v5.10.1-dev.4)] ([f8995cf](https://github.com/anddea/revanced-patches/commit/f8995cf3ce974251a78f54f05d921a9558ffbe84))
* Align with RVX [[v5.10.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.10.1)] ([1862ce6](https://github.com/anddea/revanced-patches/commit/1862ce6be9d7f009fce6a30e7baa55e8aca25820))
* Align with RVX [[v5.9.1-dev.3](https://github.com/inotia00/revanced-patches/releases/tag/v5.9.1-dev.3)] ([9a679c7](https://github.com/anddea/revanced-patches/commit/9a679c7aa5aa8ab20399a2f48d9f0fbbfc94aede))
* Align with RVX [[v5.9.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.9.1)] ([d26c7b2](https://github.com/anddea/revanced-patches/commit/d26c7b2544887bd5498939e2da2a699286b318b0))
* **Spotify - Custom theme:** Add `Minimal icon` patch option ([bf053b1](https://github.com/anddea/revanced-patches/commit/bf053b1b184c6ef3872fcc54dc04da3ff9d8ab30))
* **Spotify:** Add support for `v9.0.66+` ([23e9559](https://github.com/anddea/revanced-patches/commit/23e95596ed9e0df315edfef2454baa982165a2b5))
* **YouTube - Hide action buttons:** Add `Hide Hype button` setting ([3b6ba4e](https://github.com/anddea/revanced-patches/commit/3b6ba4ed61f008dcab5210a845e4032f4f228fdf))
* **YouTube - Hide action buttons:** Add `Hide Promote button` setting ([95f0ae6](https://github.com/anddea/revanced-patches/commit/95f0ae65f4df779ebb5e5590c7c68015ed19cf21))
* **YouTube - Overlay buttons:** Make Gemini/Yandex transcription subtitle overlay draggable on long press ([735578a](https://github.com/anddea/revanced-patches/commit/735578a342dc322e008f46f23baaf18bc520c1d1))
* **YouTube - Queue manager:** Add `Summarize` menu item ([0e4743a](https://github.com/anddea/revanced-patches/commit/0e4743aa43f33faf3f9ae680f2a9be08f5d181b7))
* **YouTube - Shorts components:** Add `Hide comments panel` setting ([0e943e5](https://github.com/anddea/revanced-patches/commit/0e943e50bc79e8b0fd4a0ed51efe89876e791380))
* **YouTube - Swipe controls:** Add swipe distance settings for sensitivity adjustments ([db7f569](https://github.com/anddea/revanced-patches/commit/db7f5690e70ffc30c6131ac262208a36f7a70a11))

# [3.12.0-dev.12](https://github.com/anddea/revanced-patches/compare/v3.12.0-dev.11...v3.12.0-dev.12) (2025-09-01)


### Features

* Align with RVX [[v5.10.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.10.1)] ([1862ce6](https://github.com/anddea/revanced-patches/commit/1862ce6be9d7f009fce6a30e7baa55e8aca25820))

# [3.12.0-dev.11](https://github.com/anddea/revanced-patches/compare/v3.12.0-dev.10...v3.12.0-dev.11) (2025-08-31)


### Features

* **YouTube - Queue manager:** Add `Summarize` menu item ([0e4743a](https://github.com/anddea/revanced-patches/commit/0e4743aa43f33faf3f9ae680f2a9be08f5d181b7))

# [3.12.0-dev.10](https://github.com/anddea/revanced-patches/compare/v3.12.0-dev.9...v3.12.0-dev.10) (2025-08-31)


### Features

* Align with RVX [[v5.10.1-dev.4](https://github.com/inotia00/revanced-patches/releases/tag/v5.10.1-dev.4)] ([f8995cf](https://github.com/anddea/revanced-patches/commit/f8995cf3ce974251a78f54f05d921a9558ffbe84))

# [3.12.0-dev.9](https://github.com/anddea/revanced-patches/compare/v3.12.0-dev.8...v3.12.0-dev.9) (2025-08-30)


### Features

* Align with RVX [[v5.10.1-dev.3](https://github.com/inotia00/revanced-patches/releases/tag/v5.10.1-dev.3)] ([7c3db43](https://github.com/anddea/revanced-patches/commit/7c3db43eb5b541ee6eb1eb4f2407504e260f2328))

# [3.12.0-dev.8](https://github.com/anddea/revanced-patches/compare/v3.12.0-dev.7...v3.12.0-dev.8) (2025-08-27)


### Features

* Align with RVX [[v5.10.1-dev.2](https://github.com/inotia00/revanced-patches/releases/tag/v5.10.1-dev.2)] ([8e0d8ed](https://github.com/anddea/revanced-patches/commit/8e0d8edeb160b02dd91d8be298462752c1c9d801))

# [3.12.0-dev.7](https://github.com/anddea/revanced-patches/compare/v3.12.0-dev.6...v3.12.0-dev.7) (2025-08-26)


### Features

* Align with RVX [[v5.10.1-dev.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.10.1-dev.1)] ([eecc666](https://github.com/anddea/revanced-patches/commit/eecc666ba02114d53fa79989bd544de20d1e95f7))
* **Spotify - Custom theme:** Add `Minimal icon` patch option ([bf053b1](https://github.com/anddea/revanced-patches/commit/bf053b1b184c6ef3872fcc54dc04da3ff9d8ab30))

# [3.12.0-dev.6](https://github.com/anddea/revanced-patches/compare/v3.12.0-dev.5...v3.12.0-dev.6) (2025-08-22)


### Features

* Align with RVX [[v5.9.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.9.1)] ([d26c7b2](https://github.com/anddea/revanced-patches/commit/d26c7b2544887bd5498939e2da2a699286b318b0))

# [3.12.0-dev.5](https://github.com/anddea/revanced-patches/compare/v3.12.0-dev.4...v3.12.0-dev.5) (2025-08-19)


### Features

* Align with RVX [[v5.9.1-dev.3](https://github.com/inotia00/revanced-patches/releases/tag/v5.9.1-dev.3)] ([9a679c7](https://github.com/anddea/revanced-patches/commit/9a679c7aa5aa8ab20399a2f48d9f0fbbfc94aede))
* **YouTube - Hide action buttons:** Add `Hide Promote button` setting ([95f0ae6](https://github.com/anddea/revanced-patches/commit/95f0ae65f4df779ebb5e5590c7c68015ed19cf21))

# [3.12.0-dev.4](https://github.com/anddea/revanced-patches/compare/v3.12.0-dev.3...v3.12.0-dev.4) (2025-08-15)


### Features

* **YouTube - Hide action buttons:** Add `Hide Hype button` setting ([3b6ba4e](https://github.com/anddea/revanced-patches/commit/3b6ba4ed61f008dcab5210a845e4032f4f228fdf))

# [3.12.0-dev.3](https://github.com/anddea/revanced-patches/compare/v3.12.0-dev.2...v3.12.0-dev.3) (2025-08-15)


### Features

* **Spotify:** Add support for `v9.0.66+` ([23e9559](https://github.com/anddea/revanced-patches/commit/23e95596ed9e0df315edfef2454baa982165a2b5))

# [3.12.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.12.0-dev.1...v3.12.0-dev.2) (2025-08-14)


### Features

* **YouTube - Overlay buttons:** Make Gemini/Yandex transcription subtitle overlay draggable on long press ([735578a](https://github.com/anddea/revanced-patches/commit/735578a342dc322e008f46f23baaf18bc520c1d1))

# [3.12.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.11.1-dev.1...v3.12.0-dev.1) (2025-08-13)


### Bug Fixes

* **YouTube - Disable forced auto audio tracks:** Disable the A/B feature flag that forces localized audio ([9f8726f](https://github.com/anddea/revanced-patches/commit/9f8726f8e45df1aa6db444c035ff2620457f767e))


### Features

* **YouTube - Shorts components:** Add `Hide comments panel` setting ([0e943e5](https://github.com/anddea/revanced-patches/commit/0e943e50bc79e8b0fd4a0ed51efe89876e791380))
* **YouTube - Swipe controls:** Add swipe distance settings for sensitivity adjustments ([db7f569](https://github.com/anddea/revanced-patches/commit/db7f5690e70ffc30c6131ac262208a36f7a70a11))

## [3.11.1-dev.1](https://github.com/anddea/revanced-patches/compare/v3.11.0...v3.11.1-dev.1) (2025-08-02)


### Bug Fixes

* **YouTube - Overlay buttons:** Correctly display Gemini and Yandex transcriptions by adding the missing layout ([70569ea](https://github.com/anddea/revanced-patches/commit/70569ea4a69abb04553d16e00e230218b14202f5))

# [3.11.0](https://github.com/anddea/revanced-patches/compare/v3.10.0...v3.11.0) (2025-08-01)


### Bug Fixes

* **YouTube Music - Navigation bar components:** Samples tab opens on back press when 'Replace Samples button' is enabled (v8.18+) ([b49b704](https://github.com/anddea/revanced-patches/commit/b49b70404130206654d90b839f0a1be7e2c246e3))
* **YouTube:** Allow API key export for `Return YouTube Username` (⚠️ Do not share API keys with anyone) ([7ae6867](https://github.com/anddea/revanced-patches/commit/7ae68672758ca6a76bada7c7fb96807dda3569dc))


### Features

* Align with RVX [[v5.8.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.8.1)] ([6fbd725](https://github.com/anddea/revanced-patches/commit/6fbd72559373786ca6058491ae8de645b999541b))
* **Spotify - Custom theme:** Add `Icon color` and `Enable secondary background color` patch options ([56b851b](https://github.com/anddea/revanced-patches/commit/56b851bccb755f4a502ebdfdf8e81f196ba9674b))
* **YouTube - Gemini:** Update model to Gemini 2.5 Flash ([#1148](https://github.com/anddea/revanced-patches/issues/1148)) ([0f7a54b](https://github.com/anddea/revanced-patches/commit/0f7a54b6888013d3c50f4dc6c1f30c108c094436))
* **YouTube - Hide feed components:** Add `Hide "Most relevant" shelf` setting ([9785104](https://github.com/anddea/revanced-patches/commit/9785104949265692e5d65b1296d5db53b0d3b386))
* **YouTube - Overlay buttons:** Use modern dialog for the second downloader on long press ([449078d](https://github.com/anddea/revanced-patches/commit/449078d2e57e8cc153671d91caaa5ba1574b1283))

# [3.11.0-dev.3](https://github.com/anddea/revanced-patches/compare/v3.11.0-dev.2...v3.11.0-dev.3) (2025-08-01)


### Features

* **Spotify - Custom theme:** Add `Icon color` and `Enable secondary background color` patch options ([56b851b](https://github.com/anddea/revanced-patches/commit/56b851bccb755f4a502ebdfdf8e81f196ba9674b))

# [3.11.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.11.0-dev.1...v3.11.0-dev.2) (2025-07-31)


### Features

* Align with RVX [[v5.8.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.8.1)] ([6fbd725](https://github.com/anddea/revanced-patches/commit/6fbd72559373786ca6058491ae8de645b999541b))
* **YouTube - Hide feed components:** Add `Hide "Most relevant" shelf` setting ([9785104](https://github.com/anddea/revanced-patches/commit/9785104949265692e5d65b1296d5db53b0d3b386))

# [3.11.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.10.0...v3.11.0-dev.1) (2025-07-23)


### Bug Fixes

* **YouTube Music - Navigation bar components:** Samples tab opens on back press when 'Replace Samples button' is enabled (v8.18+) ([b49b704](https://github.com/anddea/revanced-patches/commit/b49b70404130206654d90b839f0a1be7e2c246e3))
* **YouTube:** Allow API key export for `Return YouTube Username` (⚠️ Do not share API keys with anyone) ([7ae6867](https://github.com/anddea/revanced-patches/commit/7ae68672758ca6a76bada7c7fb96807dda3569dc))


### Features

* **YouTube - Gemini:** Update model to Gemini 2.5 Flash ([#1148](https://github.com/anddea/revanced-patches/issues/1148)) ([0f7a54b](https://github.com/anddea/revanced-patches/commit/0f7a54b6888013d3c50f4dc6c1f30c108c094436))
* **YouTube - Overlay buttons:** Use modern dialog for the second downloader on long press ([449078d](https://github.com/anddea/revanced-patches/commit/449078d2e57e8cc153671d91caaa5ba1574b1283))

# [3.10.0](https://github.com/anddea/revanced-patches/compare/v3.9.0...v3.10.0) (2025-07-17)


### Bug Fixes

* **Spotify - Lyrics search:** Add persistence for floating lyrics search button position across sessions ([02658ff](https://github.com/anddea/revanced-patches/commit/02658ff15e1bf477673493691211fad41c36af96))
* **YouTube - Hide feed components:** Fix the issue of related videos overlapping the seekbar in fullscreen mode ([11096d2](https://github.com/anddea/revanced-patches/commit/11096d280eee01b095b8c0683670ef8b75ebb616))
* **YouTube - Toolbar components:** The `Replace Create button` setting did not update the icon in some versions ([3600699](https://github.com/anddea/revanced-patches/commit/3600699dddb73c6003cde12a419cabf1f71f7c75))
* **YouTube Music:** 8.16+ crashed on like/dislike ([4ac726e](https://github.com/anddea/revanced-patches/commit/4ac726e367f828d92b2bb8309b65179657e77029))
* **YouTube:** Fix hiding some elements in newer versions ([908d4a3](https://github.com/anddea/revanced-patches/commit/908d4a35a158c1b8e936be25a44b34552962c6fc))
* **YouTube:** Support A/B Shorts layout for RYD and component hiding ([1bc7eac](https://github.com/anddea/revanced-patches/commit/1bc7eac9a19ab7ce82935bf0bf232fc234be2630))


### Features

* Align with RVX ([v5.7.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.7.1)) ([2d9f71c](https://github.com/anddea/revanced-patches/commit/2d9f71cf0f446438929a0eb747c0cf88058e154a))
* **Spotify:** Add `Change lyrics provider` patch ([d3a7a69](https://github.com/anddea/revanced-patches/commit/d3a7a69f41a415f65a6ac9b3b996a545d6789b7e))
* **Spotify:** Add `Fix Facebook login` patch ([ef1aff8](https://github.com/anddea/revanced-patches/commit/ef1aff87effe7a32a8305a6d4828f9f54f8bbd48))
* **Spotify:** Add `Spoof client` patch ([bb74b5c](https://github.com/anddea/revanced-patches/commit/bb74b5c886fb9a8f0bcf735ebdb69a1da8ffe04e))
* **YouTube - Hide player buttons:** Add `Hide player control buttons background` setting ([9e869e8](https://github.com/anddea/revanced-patches/commit/9e869e83787757041a32f4e15b3f34fcb25b6cc6))
* **YouTube - Hide Shorts components:** Add "Hide preview comment" option ([cb94178](https://github.com/anddea/revanced-patches/commit/cb94178be4ff5a11ac3a7692fe83d655ad589675))
* **YouTube - Playback Speed:** Use modern custom speed dialog ([556a6f0](https://github.com/anddea/revanced-patches/commit/556a6f012b7cd0097fd492e867c6701022c36777))
* **YouTube - Shorts Components:** Add `Hide hashtag button` setting ([b68d4f3](https://github.com/anddea/revanced-patches/commit/b68d4f350bc65ca5479a4320bfe93df649586204))
* **YouTube - Shorts components:** Add `Hide new posts button` setting ([6e4a191](https://github.com/anddea/revanced-patches/commit/6e4a191ae4d3f3eca7df0715cd396a1d92d8806c))
* **YouTube - Swipe controls:** Add more customizations ([f1519ad](https://github.com/anddea/revanced-patches/commit/f1519ad099fa74565f68923c1efb4b9a443c7af1))
* **YouTube Music:** Add support for a wider range of versions (up to 8.18) ([a6ae82f](https://github.com/anddea/revanced-patches/commit/a6ae82f7381f9e61e6b98b1d3123da9984999e5c))
* **YouTube Music:** Add support for a wider range of versions (up to 8.24) ([ffbb73a](https://github.com/anddea/revanced-patches/commit/ffbb73ab2241bd8c0c0b48053a98391263cda8a7))
* **YouTube:** Add support for a wider range of versions (up to 20.16) ([568261e](https://github.com/anddea/revanced-patches/commit/568261e315a3a639129c790430f8dabacf2322ba))
* **YouTube:** Add support for a wider range of versions (up to 20.21) ([3a726b3](https://github.com/anddea/revanced-patches/commit/3a726b3556dca35ed186c6f10c115079345a8eef))

# [3.10.0-dev.7](https://github.com/anddea/revanced-patches/compare/v3.10.0-dev.6...v3.10.0-dev.7) (2025-07-16)


### Bug Fixes

* **YouTube:** Fix hiding some elements in newer versions ([908d4a3](https://github.com/anddea/revanced-patches/commit/908d4a35a158c1b8e936be25a44b34552962c6fc))

# [3.10.0-dev.6](https://github.com/anddea/revanced-patches/compare/v3.10.0-dev.5...v3.10.0-dev.6) (2025-07-16)


### Bug Fixes

* **Spotify - Lyrics search:** Add persistence for floating lyrics search button position across sessions ([02658ff](https://github.com/anddea/revanced-patches/commit/02658ff15e1bf477673493691211fad41c36af96))


### Features

* Align with RVX ([v5.7.1](https://github.com/inotia00/revanced-patches/releases/tag/v5.7.1)) ([2d9f71c](https://github.com/anddea/revanced-patches/commit/2d9f71cf0f446438929a0eb747c0cf88058e154a))
* **Spotify:** Add `Spoof client` patch ([bb74b5c](https://github.com/anddea/revanced-patches/commit/bb74b5c886fb9a8f0bcf735ebdb69a1da8ffe04e))

# [3.10.0-dev.5](https://github.com/anddea/revanced-patches/compare/v3.10.0-dev.4...v3.10.0-dev.5) (2025-06-22)


### Bug Fixes

* **YouTube - Hide feed components:** Fix the issue of related videos overlapping the seekbar in fullscreen mode ([11096d2](https://github.com/anddea/revanced-patches/commit/11096d280eee01b095b8c0683670ef8b75ebb616))


### Features

* **YouTube Music:** Add support for a wider range of versions (up to 8.24) ([ffbb73a](https://github.com/anddea/revanced-patches/commit/ffbb73ab2241bd8c0c0b48053a98391263cda8a7))

# [3.10.0-dev.4](https://github.com/anddea/revanced-patches/compare/v3.10.0-dev.3...v3.10.0-dev.4) (2025-06-13)


### Bug Fixes

* **YouTube - Toolbar components:** The `Replace Create button` setting did not update the icon in some versions ([3600699](https://github.com/anddea/revanced-patches/commit/3600699dddb73c6003cde12a419cabf1f71f7c75))


### Features

* **Spotify:** Add `Change lyrics provider` patch ([d3a7a69](https://github.com/anddea/revanced-patches/commit/d3a7a69f41a415f65a6ac9b3b996a545d6789b7e))
* **YouTube - Hide player buttons:** Add `Hide player control buttons background` setting ([9e869e8](https://github.com/anddea/revanced-patches/commit/9e869e83787757041a32f4e15b3f34fcb25b6cc6))
* **YouTube - Shorts Components:** Add `Hide hashtag button` setting ([b68d4f3](https://github.com/anddea/revanced-patches/commit/b68d4f350bc65ca5479a4320bfe93df649586204))

# [3.10.0-dev.3](https://github.com/anddea/revanced-patches/compare/v3.10.0-dev.2...v3.10.0-dev.3) (2025-06-07)


### Bug Fixes

* **YouTube Music:** 8.16+ crashed on like/dislike ([4ac726e](https://github.com/anddea/revanced-patches/commit/4ac726e367f828d92b2bb8309b65179657e77029))


### Features

* **YouTube - Shorts components:** Add `Hide new posts button` setting ([6e4a191](https://github.com/anddea/revanced-patches/commit/6e4a191ae4d3f3eca7df0715cd396a1d92d8806c))

# [3.10.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.10.0-dev.1...v3.10.0-dev.2) (2025-06-06)


### Bug Fixes

* **YouTube:** Support A/B Shorts layout for RYD and component hiding ([1bc7eac](https://github.com/anddea/revanced-patches/commit/1bc7eac9a19ab7ce82935bf0bf232fc234be2630))


### Features

* **YouTube - Hide Shorts components:** Add "Hide preview comment" option ([cb94178](https://github.com/anddea/revanced-patches/commit/cb94178be4ff5a11ac3a7692fe83d655ad589675))
* **YouTube - Playback Speed:** Use modern custom speed dialog ([556a6f0](https://github.com/anddea/revanced-patches/commit/556a6f012b7cd0097fd492e867c6701022c36777))
* **YouTube Music:** Add support for a wider range of versions (up to 8.18) ([a6ae82f](https://github.com/anddea/revanced-patches/commit/a6ae82f7381f9e61e6b98b1d3123da9984999e5c))
* **YouTube:** Add support for a wider range of versions (up to 20.21) ([3a726b3](https://github.com/anddea/revanced-patches/commit/3a726b3556dca35ed186c6f10c115079345a8eef))

# [3.10.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.9.0...v3.10.0-dev.1) (2025-05-31)


### Features

* **Spotify:** Add `Fix Facebook login` patch ([ef1aff8](https://github.com/anddea/revanced-patches/commit/ef1aff87effe7a32a8305a6d4828f9f54f8bbd48))
* **YouTube - Swipe controls:** Add more customizations ([f1519ad](https://github.com/anddea/revanced-patches/commit/f1519ad099fa74565f68923c1efb4b9a443c7af1))
* **YouTube:** Add support for a wider range of versions (up to 20.16) ([568261e](https://github.com/anddea/revanced-patches/commit/568261e315a3a639129c790430f8dabacf2322ba))

# [3.9.0](https://github.com/anddea/revanced-patches/compare/v3.8.0...v3.9.0) (2025-05-22)


### Bug Fixes

* **Spotify - Remove Create tab:** Remove old instruction that no longer relevant to fix issues with notification player ([ae1e806](https://github.com/anddea/revanced-patches/commit/ae1e8068e7cd9be356a1d12453f741dc429d8478))
* **YouTube - Custom branding icon:** Resolve patch failure for some icons ([2c4e604](https://github.com/anddea/revanced-patches/commit/2c4e6044ff96bdfb545d04551f873ed080c39eaa))
* **YouTube - Overlay buttons:** Fix Whitelist not working for playback speed ([bc95be1](https://github.com/anddea/revanced-patches/commit/bc95be1c6895e9f47425223b13c0a16ee8c6eeed))
* **YouTube - Overlay buttons:** Whitelisted channels could not be imported or exported ([966a84b](https://github.com/anddea/revanced-patches/commit/966a84bf5b3d34800d83706e62cf73d0c095e43f))
* **YouTube - Settings:** Potential crash related to color preferences ([89dd672](https://github.com/anddea/revanced-patches/commit/89dd672f024d0edb743ae183fe1468be10b57c6f))


### Features

* **Spotify:** Add `Fix third party launchers widgets` patch ([#4893](https://github.com/anddea/revanced-patches/issues/4893)) ([eb72ee6](https://github.com/anddea/revanced-patches/commit/eb72ee67de2128cd52b3817898015c1e5e8f1a50))
* **YouTube - Hide description components:** Add `Hide Ask section` setting ([b187e6f](https://github.com/anddea/revanced-patches/commit/b187e6f8712c8c3039d20fd279c8fe9a9485f125))
* **YouTube - Settings:** Add search history and result highlighting to the settings search ([d82f279](https://github.com/anddea/revanced-patches/commit/d82f279a75415405d3e0480fc71c9a42a87bd862))

# [3.9.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.9.0-dev.1...v3.9.0-dev.2) (2025-05-21)


### Bug Fixes

* **YouTube - Custom branding icon:** Resolve patch failure for some icons ([2c4e604](https://github.com/anddea/revanced-patches/commit/2c4e6044ff96bdfb545d04551f873ed080c39eaa))
* **YouTube - Settings:** Potential crash related to color preferences ([89dd672](https://github.com/anddea/revanced-patches/commit/89dd672f024d0edb743ae183fe1468be10b57c6f))

# [3.9.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.8.1-dev.1...v3.9.0-dev.1) (2025-05-17)


### Bug Fixes

* **YouTube - Overlay buttons:** Whitelisted channels could not be imported or exported ([966a84b](https://github.com/anddea/revanced-patches/commit/966a84bf5b3d34800d83706e62cf73d0c095e43f))


### Features

* **Spotify:** Add `Fix third party launchers widgets` patch ([#4893](https://github.com/anddea/revanced-patches/issues/4893)) ([eb72ee6](https://github.com/anddea/revanced-patches/commit/eb72ee67de2128cd52b3817898015c1e5e8f1a50))
* **YouTube - Hide description components:** Add `Hide Ask section` setting ([b187e6f](https://github.com/anddea/revanced-patches/commit/b187e6f8712c8c3039d20fd279c8fe9a9485f125))
* **YouTube - Settings:** Add search history and result highlighting to the settings search ([d82f279](https://github.com/anddea/revanced-patches/commit/d82f279a75415405d3e0480fc71c9a42a87bd862))

## [3.8.1-dev.1](https://github.com/anddea/revanced-patches/compare/v3.8.0...v3.8.1-dev.1) (2025-05-10)


### Bug Fixes

* **Spotify - Remove Create tab:** Remove old instruction that no longer relevant to fix issues with notification player ([ae1e806](https://github.com/anddea/revanced-patches/commit/ae1e8068e7cd9be356a1d12453f741dc429d8478))
* **YouTube - Overlay buttons:** Fix Whitelist not working for playback speed ([bc95be1](https://github.com/anddea/revanced-patches/commit/bc95be1c6895e9f47425223b13c0a16ee8c6eeed))

# [3.8.0](https://github.com/anddea/revanced-patches/compare/v3.7.0...v3.8.0) (2025-05-09)


### Bug Fixes

* **Spotify - Unlock Spotify Premium:** Remove pop up premium ads ([f4088ae](https://github.com/anddea/revanced-patches/commit/f4088aef5a3dda2fd91b322872dfabf87e8ce3fb))
* **YouTube - Overlay buttons:** Use Gemini 2.0 Flash model for summaries to prevent 'Deadline expired' errors ([237673b](https://github.com/anddea/revanced-patches/commit/237673be32c108aa755be4ed8a287364a9ac4634))


### Features

* **YouTube - Overlay buttons:** Disable safety settings for Gemini ([9439b1f](https://github.com/anddea/revanced-patches/commit/9439b1fb6be59a4e8b9635844db05569fef29e97))
* **YouTube - Settings:** Make categories clickable in search results ([569731c](https://github.com/anddea/revanced-patches/commit/569731c2dc91bdac81e0a0599bba8fb2d29e432b))

# [3.8.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.8.0-dev.1...v3.8.0-dev.2) (2025-05-08)


### Features

* **YouTube - Overlay buttons:** Disable safety settings for Gemini ([9439b1f](https://github.com/anddea/revanced-patches/commit/9439b1fb6be59a4e8b9635844db05569fef29e97))

# [3.8.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.7.0...v3.8.0-dev.1) (2025-05-07)


### Bug Fixes

* **Spotify - Unlock Spotify Premium:** Remove pop up premium ads ([f4088ae](https://github.com/anddea/revanced-patches/commit/f4088aef5a3dda2fd91b322872dfabf87e8ce3fb))
* **YouTube - Overlay buttons:** Use Gemini 2.0 Flash model for summaries to prevent 'Deadline expired' errors ([237673b](https://github.com/anddea/revanced-patches/commit/237673be32c108aa755be4ed8a287364a9ac4634))


### Features

* **YouTube - Settings:** Make categories clickable in search results ([569731c](https://github.com/anddea/revanced-patches/commit/569731c2dc91bdac81e0a0599bba8fb2d29e432b))

# [3.7.0](https://github.com/anddea/revanced-patches/compare/v3.6.0...v3.7.0) (2025-04-24)


### Bug Fixes

* **Spotify - Lyrics search:** Minimize the `Search Lyrics` panel into a draggable floating button when the close button is clicked ([23f689f](https://github.com/anddea/revanced-patches/commit/23f689f5dfbd2f220c3b55bf83e615b1c67840ef))
* **Spotify - Remove Create tab:** New method to remove the Create tab ([a06bf40](https://github.com/anddea/revanced-patches/commit/a06bf408bddf46a17382e3b0d12236a1401cff4a))
* **Spotify - Unlock Spotify Premium:** Remove premium restriction for 'Spotify Connect' ([83bd376](https://github.com/anddea/revanced-patches/commit/83bd376fc32fed8be7007ff81431704b070f14db))
* **Spotify - Unlock Spotify Premium:** Remove restrictions for Google voice assistant ([13d4a42](https://github.com/anddea/revanced-patches/commit/13d4a42b9274816a5dbd50e5e3aa30a17d254169))
* **Spotify:** Fix login by replacing `Spoof signature` patch with new `Spoof package info` patch ([06b96db](https://github.com/anddea/revanced-patches/commit/06b96dbd96460088a49c6b18c1e4f7f5f41622b5))
* **YouTube - Overlay buttons:** Fix small Gemini issues ([d44664c](https://github.com/anddea/revanced-patches/commit/d44664c12e0e13144240137ebd7f40a899531df9))
* **YouTube - Overlay buttons:** Open the link to get a Gemini API key by clicking the About preference ([56974dc](https://github.com/anddea/revanced-patches/commit/56974dce34ff47e860699bdebd643ade0b6e5c55))


### Features

* **Spotify - Custom theme:** Add option to use unmodified player background gradient ([913d371](https://github.com/anddea/revanced-patches/commit/913d37134d5926005f4024b4666362239ac709e8))
* **Spotify - Lyrics search:** Add a button to search for song meanings on Songtell, and make the `Lyrics Search` panel less intrusive ([9e8b87f](https://github.com/anddea/revanced-patches/commit/9e8b87fb3af5779697cf1880552ab98feac5de61))
* **Spotify:** Add `Lyrics search` patch ([b45f417](https://github.com/anddea/revanced-patches/commit/b45f4175b73833a838526e66b111192f501e0d4b))
* **YouTube - Overlay buttons:** Add Gemini Transcription on long press & add Gemini Summary to Shorts custom actions ([917d02d](https://github.com/anddea/revanced-patches/commit/917d02d4711034165d3f2f3a0809f9c2b6f33731))
* **YouTube - Overlay buttons:** Add Gemini translation for languages not supported by Yandex transcription ([ac016e5](https://github.com/anddea/revanced-patches/commit/ac016e5bdd80f462873d1ff713c915755430eaa7))
* **YouTube - Overlay buttons:** Update Gemini to 2.5 Flash (CoT disabled) & add `Yandex transcription` setting for Gemini button ([9b84670](https://github.com/anddea/revanced-patches/commit/9b846701de4ce0c4ec47665704728834a03f6359))

# [3.7.0-dev.9](https://github.com/anddea/revanced-patches/compare/v3.7.0-dev.8...v3.7.0-dev.9) (2025-04-22)


### Features

* **YouTube - Overlay buttons:** Add Gemini translation for languages not supported by Yandex transcription ([ac016e5](https://github.com/anddea/revanced-patches/commit/ac016e5bdd80f462873d1ff713c915755430eaa7))

# [3.7.0-dev.8](https://github.com/anddea/revanced-patches/compare/v3.7.0-dev.7...v3.7.0-dev.8) (2025-04-20)


### Features

* **YouTube - Overlay buttons:** Update Gemini to 2.5 Flash (CoT disabled) & add `Yandex transcription` setting for Gemini button ([9b84670](https://github.com/anddea/revanced-patches/commit/9b846701de4ce0c4ec47665704728834a03f6359))

# [3.7.0-dev.7](https://github.com/anddea/revanced-patches/compare/v3.7.0-dev.6...v3.7.0-dev.7) (2025-04-17)


### Features

* **Spotify - Lyrics search:** Add a button to search for song meanings on Songtell, and make the `Lyrics Search` panel less intrusive ([9e8b87f](https://github.com/anddea/revanced-patches/commit/9e8b87fb3af5779697cf1880552ab98feac5de61))

# [3.7.0-dev.6](https://github.com/anddea/revanced-patches/compare/v3.7.0-dev.5...v3.7.0-dev.6) (2025-04-16)


### Bug Fixes

* **Spotify - Lyrics search:** Minimize the `Search Lyrics` panel into a draggable floating button when the close button is clicked ([23f689f](https://github.com/anddea/revanced-patches/commit/23f689f5dfbd2f220c3b55bf83e615b1c67840ef))
* **Spotify:** Fix login by replacing `Spoof signature` patch with new `Spoof package info` patch ([06b96db](https://github.com/anddea/revanced-patches/commit/06b96dbd96460088a49c6b18c1e4f7f5f41622b5))

# [3.7.0-dev.5](https://github.com/anddea/revanced-patches/compare/v3.7.0-dev.4...v3.7.0-dev.5) (2025-04-14)


### Bug Fixes

* **Spotify - Remove Create tab:** New method to remove the Create tab ([a06bf40](https://github.com/anddea/revanced-patches/commit/a06bf408bddf46a17382e3b0d12236a1401cff4a))
* **Spotify - Unlock Spotify Premium:** Remove premium restriction for 'Spotify Connect' ([83bd376](https://github.com/anddea/revanced-patches/commit/83bd376fc32fed8be7007ff81431704b070f14db))
* **Spotify - Unlock Spotify Premium:** Remove restrictions for Google voice assistant ([13d4a42](https://github.com/anddea/revanced-patches/commit/13d4a42b9274816a5dbd50e5e3aa30a17d254169))


### Features

* **Spotify - Custom theme:** Add option to use unmodified player background gradient ([913d371](https://github.com/anddea/revanced-patches/commit/913d37134d5926005f4024b4666362239ac709e8))

# [3.7.0-dev.4](https://github.com/anddea/revanced-patches/compare/v3.7.0-dev.3...v3.7.0-dev.4) (2025-04-12)


### Features

* **Spotify:** Add `Lyrics search` patch ([b45f417](https://github.com/anddea/revanced-patches/commit/b45f4175b73833a838526e66b111192f501e0d4b))

# [3.7.0-dev.3](https://github.com/anddea/revanced-patches/compare/v3.7.0-dev.2...v3.7.0-dev.3) (2025-04-11)


### Bug Fixes

* **YouTube - Overlay buttons:** Open the link to get a Gemini API key by clicking the About preference ([56974dc](https://github.com/anddea/revanced-patches/commit/56974dce34ff47e860699bdebd643ade0b6e5c55))

# [3.7.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.7.0-dev.1...v3.7.0-dev.2) (2025-04-11)


### Bug Fixes

* **YouTube - Overlay buttons:** Fix small Gemini issues ([d44664c](https://github.com/anddea/revanced-patches/commit/d44664c12e0e13144240137ebd7f40a899531df9))

# [3.7.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.6.0...v3.7.0-dev.1) (2025-04-10)


### Features

* **YouTube - Overlay buttons:** Add Gemini Transcription on long press & add Gemini Summary to Shorts custom actions ([917d02d](https://github.com/anddea/revanced-patches/commit/917d02d4711034165d3f2f3a0809f9c2b6f33731))

# [3.6.0](https://github.com/anddea/revanced-patches/compare/v3.5.0...v3.6.0) (2025-04-08)


### Bug Fixes

* **Spotify - Custom theme:** Override more color resources ([0af8762](https://github.com/anddea/revanced-patches/commit/0af8762d14c3ee75b508c56ebd3f00782f9a7901))
* **Spotify - Remove Create tab:** Fix patch not working ([c56bc72](https://github.com/anddea/revanced-patches/commit/c56bc723f284ad8b66d94dc4d961bc31204b5b32))
* **YouTube - Overlay buttons:** Fix long press external downloader ([da0fa86](https://github.com/anddea/revanced-patches/commit/da0fa860b88bf467598269b550a82833c5ca0f49))
* **YouTube - Visual preferences icons:** Fix wrong key causing app crash ([62b0f5c](https://github.com/anddea/revanced-patches/commit/62b0f5c2b1aca9f5e17526f4381fe073bb83feaf))


### Features

* **GmsCore support:** Add `Patch all manifest components` patch option ([203a22f](https://github.com/anddea/revanced-patches/commit/203a22f06b33262fb73f0be6576cd420157da64f))
* **Reddit:** Add support version `2025.12.0` ([6460360](https://github.com/anddea/revanced-patches/commit/6460360781589fa4733b3278801bd4d111a475fb))
* **Spotify:** Add `Sanitize sharing links` patch ([dfd7461](https://github.com/anddea/revanced-patches/commit/dfd7461ad6e0b93ffa5b3cfb8181c12c5a35e8a2))
* **Spotify:** Add Spotify patches ([0e58253](https://github.com/anddea/revanced-patches/commit/0e582531e9a1f0bc4c5cd1530ec92b955191be3b))
* **Spotify:** Remove ads sections from home ([aa45158](https://github.com/anddea/revanced-patches/commit/aa451582ed797b9a33ef02a9823be40d36b5352e))
* **Universal:** Add `Disable edge-to-edge display` patch ([cdae664](https://github.com/anddea/revanced-patches/commit/cdae664d91b5a8be6e7435b007084f697e93e732))
* **YouTube - Hook download actions, Overlay buttons:** Add `Add to queue and reload video` and `Remove from queue and reload video` settings, fixed a bug where the queue was unavailable under certain conditions ([d6b6ded](https://github.com/anddea/revanced-patches/commit/d6b6deda56f7b32e8f6eef01ff993ac93bbdccfb))
* **YouTube - Hook download actions, Overlay buttons:** Add `Queue manager` setting (Experimental) ([d081d7b](https://github.com/anddea/revanced-patches/commit/d081d7b845aa8e925231370b2ae50e2d2f38555b))
* **YouTube - Navigation bar components:** Add Cairo icon (Library tab) ([8d16ee5](https://github.com/anddea/revanced-patches/commit/8d16ee52b322443ff8576ed32ff23d42654b1396))
* **YouTube - Overlay buttons:** Add `Gemini` to summarize video ([ef2987b](https://github.com/anddea/revanced-patches/commit/ef2987bdb0796dedcc92ec943033861c467ede57))
* **YouTube - Settings:** Add `App name`, `App version` and `Patched date` to patch information ([025d9ff](https://github.com/anddea/revanced-patches/commit/025d9ff7f54d091748ad03f4ef4037423c99f63c))
* **YouTube - Spoof streaming data:** Add `Use iOS client` patch option ([60d9072](https://github.com/anddea/revanced-patches/commit/60d9072996e54fea30d9c12282852335d4d525fe))
* **YouTube - Swipe controls:** Add `Switch speed and seek gestures` setting ([71c8b5b](https://github.com/anddea/revanced-patches/commit/71c8b5b444b2cedb66c38be36da30ea2a1dd197a))
* **YouTube Music - Hide layout components:** Add `Hide search button` setting ([3b419aa](https://github.com/anddea/revanced-patches/commit/3b419aa910ba10efbab3066b6261688d0a34c351))
* **YouTube Music:** Add support version `8.12.53` ([414dac9](https://github.com/anddea/revanced-patches/commit/414dac974061e2c0a237972ce6b9920d1810cf16))
* **YouTube:** Add `Disable layout updates` patch ([090acb7](https://github.com/anddea/revanced-patches/commit/090acb774845d8c4c0ba18e317edeb5849dae5e4))
* **YouTube:** Add support for a wider range of versions (up to 20.12) ([242cdc9](https://github.com/anddea/revanced-patches/commit/242cdc976a999b20e031b6c68a9c47d4dcef2afb))
* **YouTube:** Add support version `20.03.43` ([8d56e2e](https://github.com/anddea/revanced-patches/commit/8d56e2ea123cdfd81bd78460e164f4ad87ae6434))
* **YouTube:** Remove support version `20.03.43` ([c83ed0b](https://github.com/anddea/revanced-patches/commit/c83ed0be9019059b573e72adebcc7d6baf607edd))

# [3.6.0-dev.9](https://github.com/anddea/revanced-patches/compare/v3.6.0-dev.8...v3.6.0-dev.9) (2025-04-07)


### Features

* **Spotify:** Add `Sanitize sharing links` patch ([dfd7461](https://github.com/anddea/revanced-patches/commit/dfd7461ad6e0b93ffa5b3cfb8181c12c5a35e8a2))

# [3.6.0-dev.8](https://github.com/anddea/revanced-patches/compare/v3.6.0-dev.7...v3.6.0-dev.8) (2025-04-05)


### Features

* **Spotify:** Remove ads sections from home ([aa45158](https://github.com/anddea/revanced-patches/commit/aa451582ed797b9a33ef02a9823be40d36b5352e))
* **YouTube - Overlay buttons:** Add `Gemini` to summarize video ([ef2987b](https://github.com/anddea/revanced-patches/commit/ef2987bdb0796dedcc92ec943033861c467ede57))

# [3.6.0-dev.7](https://github.com/anddea/revanced-patches/compare/v3.6.0-dev.6...v3.6.0-dev.7) (2025-04-04)


### Bug Fixes

* **Spotify - Custom theme:** Override more color resources ([0af8762](https://github.com/anddea/revanced-patches/commit/0af8762d14c3ee75b508c56ebd3f00782f9a7901))


### Features

* **GmsCore support:** Add `Patch all manifest components` patch option ([203a22f](https://github.com/anddea/revanced-patches/commit/203a22f06b33262fb73f0be6576cd420157da64f))
* **YouTube - Swipe controls:** Add `Switch speed and seek gestures` setting ([71c8b5b](https://github.com/anddea/revanced-patches/commit/71c8b5b444b2cedb66c38be36da30ea2a1dd197a))

# [3.6.0-dev.6](https://github.com/anddea/revanced-patches/compare/v3.6.0-dev.5...v3.6.0-dev.6) (2025-03-31)


### Features

* **YouTube - Hook download actions, Overlay buttons:** Add `Add to queue and reload video` and `Remove from queue and reload video` settings, fixed a bug where the queue was unavailable under certain conditions ([d6b6ded](https://github.com/anddea/revanced-patches/commit/d6b6deda56f7b32e8f6eef01ff993ac93bbdccfb))
* **YouTube - Settings:** Add `App name`, `App version` and `Patched date` to patch information ([025d9ff](https://github.com/anddea/revanced-patches/commit/025d9ff7f54d091748ad03f4ef4037423c99f63c))

# [3.6.0-dev.5](https://github.com/anddea/revanced-patches/compare/v3.6.0-dev.4...v3.6.0-dev.5) (2025-03-31)


### Features

* **YouTube:** Remove support version `20.03.43` ([c83ed0b](https://github.com/anddea/revanced-patches/commit/c83ed0be9019059b573e72adebcc7d6baf607edd))

# [3.6.0-dev.4](https://github.com/anddea/revanced-patches/compare/v3.6.0-dev.3...v3.6.0-dev.4) (2025-03-29)


### Bug Fixes

* **YouTube - Overlay buttons:** Fix long press external downloader ([da0fa86](https://github.com/anddea/revanced-patches/commit/da0fa860b88bf467598269b550a82833c5ca0f49))

# [3.6.0-dev.3](https://github.com/anddea/revanced-patches/compare/v3.6.0-dev.2...v3.6.0-dev.3) (2025-03-29)


### Bug Fixes

* **Spotify - Remove Create tab:** Fix patch not working ([c56bc72](https://github.com/anddea/revanced-patches/commit/c56bc723f284ad8b66d94dc4d961bc31204b5b32))

# [3.6.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.6.0-dev.1...v3.6.0-dev.2) (2025-03-29)


### Bug Fixes

* **YouTube - Visual preferences icons:** Fix wrong key causing app crash ([62b0f5c](https://github.com/anddea/revanced-patches/commit/62b0f5c2b1aca9f5e17526f4381fe073bb83feaf))

# [3.6.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.5.0...v3.6.0-dev.1) (2025-03-29)


### Features

* **Reddit:** Add support version `2025.12.0` ([6460360](https://github.com/anddea/revanced-patches/commit/6460360781589fa4733b3278801bd4d111a475fb))
* **Spotify:** Add Spotify patches ([0e58253](https://github.com/anddea/revanced-patches/commit/0e582531e9a1f0bc4c5cd1530ec92b955191be3b))
* **Universal:** Add `Disable edge-to-edge display` patch ([cdae664](https://github.com/anddea/revanced-patches/commit/cdae664d91b5a8be6e7435b007084f697e93e732))
* **YouTube - Hook download actions, Overlay buttons:** Add `Queue manager` setting (Experimental) ([d081d7b](https://github.com/anddea/revanced-patches/commit/d081d7b845aa8e925231370b2ae50e2d2f38555b))
* **YouTube - Navigation bar components:** Add Cairo icon (Library tab) ([8d16ee5](https://github.com/anddea/revanced-patches/commit/8d16ee52b322443ff8576ed32ff23d42654b1396))
* **YouTube - Spoof streaming data:** Add `Use iOS client` patch option ([60d9072](https://github.com/anddea/revanced-patches/commit/60d9072996e54fea30d9c12282852335d4d525fe))
* **YouTube Music - Hide layout components:** Add `Hide search button` setting ([3b419aa](https://github.com/anddea/revanced-patches/commit/3b419aa910ba10efbab3066b6261688d0a34c351))
* **YouTube Music:** Add support version `8.12.53` ([414dac9](https://github.com/anddea/revanced-patches/commit/414dac974061e2c0a237972ce6b9920d1810cf16))
* **YouTube:** Add `Disable layout updates` patch ([090acb7](https://github.com/anddea/revanced-patches/commit/090acb774845d8c4c0ba18e317edeb5849dae5e4))
* **YouTube:** Add support for a wider range of versions (up to 20.12) ([242cdc9](https://github.com/anddea/revanced-patches/commit/242cdc976a999b20e031b6c68a9c47d4dcef2afb))
* **YouTube:** Add support version `20.03.43` ([8d56e2e](https://github.com/anddea/revanced-patches/commit/8d56e2ea123cdfd81bd78460e164f4ad87ae6434))

# [3.5.0](https://github.com/anddea/revanced-patches/compare/v3.4.0...v3.5.0) (2025-03-23)


### Bug Fixes

* **YouTube - Swipe controls:** Horizontal swipe zones no longer disable internal player swipes ([0087614](https://github.com/anddea/revanced-patches/commit/00876147f7cbbde8f0bbdd36c586911b868fe721))


### Features

* **Reddit:** Add support for a wider range of versions (up to 2025.10) ([af42d9b](https://github.com/anddea/revanced-patches/commit/af42d9b6df83b70468597776b495e33a4759210c))
* **YouTube - Swipe controls:** Add horizontal swipe for playback speed control ([bbbffc1](https://github.com/anddea/revanced-patches/commit/bbbffc10fa5caaaeb294929ef5bfada208e7ad00))
* **YouTube - Swipe controls:** Add seek video gesture ([4e27bdb](https://github.com/anddea/revanced-patches/commit/4e27bdbe4ac7ea7d087667c0d1a2eecbd738a5af))
* **YouTube - Swipe controls:** Swipe controls UI improvements ([81a656b](https://github.com/anddea/revanced-patches/commit/81a656bcdd31c2449bd2582f4237ab1e94619691))
* **YouTube Music - Navigation bar components:** Add `Replace Samples button` and `Replace Upgrade button` settings ([702c897](https://github.com/anddea/revanced-patches/commit/702c89724aaf9b15c1f2be24b114c1cbed2e2234))
* **YouTube Music:** Add `Spoof player parameter` patch ([d61fd07](https://github.com/anddea/revanced-patches/commit/d61fd079f44b0b6eb38db49819909ab6207d54aa))
* **YouTube Music:** Add support version `8.10.51` ([5ff2a6c](https://github.com/anddea/revanced-patches/commit/5ff2a6c4f166d0f2f55ad5a5807114a8356c5853))
* **YouTube:** Add `Change form factor`, remove `Change layout` patch ([f2fb3fe](https://github.com/anddea/revanced-patches/commit/f2fb3fe49e3c1281f5e9d0874e86926910340e0d))
* **YouTube:** Add support for a wider range of versions (up to 20.10) ([18509cd](https://github.com/anddea/revanced-patches/commit/18509cd85ddf9190d9c240baf8b758131462f71d))

# [3.5.0-dev.5](https://github.com/anddea/revanced-patches/compare/v3.5.0-dev.4...v3.5.0-dev.5) (2025-03-21)


### Bug Fixes

* **YouTube - Swipe controls:** Horizontal swipe zones no longer disable internal player swipes ([0087614](https://github.com/anddea/revanced-patches/commit/00876147f7cbbde8f0bbdd36c586911b868fe721))

# [3.5.0-dev.4](https://github.com/anddea/revanced-patches/compare/v3.5.0-dev.3...v3.5.0-dev.4) (2025-03-17)


### Features

* **YouTube - Swipe controls:** Swipe controls UI improvements ([81a656b](https://github.com/anddea/revanced-patches/commit/81a656bcdd31c2449bd2582f4237ab1e94619691))

# [3.5.0-dev.3](https://github.com/anddea/revanced-patches/compare/v3.5.0-dev.2...v3.5.0-dev.3) (2025-03-17)


### Features

* **Reddit:** Add support for a wider range of versions (up to 2025.10) ([af42d9b](https://github.com/anddea/revanced-patches/commit/af42d9b6df83b70468597776b495e33a4759210c))
* **YouTube Music - Navigation bar components:** Add `Replace Samples button` and `Replace Upgrade button` settings ([702c897](https://github.com/anddea/revanced-patches/commit/702c89724aaf9b15c1f2be24b114c1cbed2e2234))
* **YouTube Music:** Add `Spoof player parameter` patch ([d61fd07](https://github.com/anddea/revanced-patches/commit/d61fd079f44b0b6eb38db49819909ab6207d54aa))
* **YouTube Music:** Add support version `8.10.51` ([5ff2a6c](https://github.com/anddea/revanced-patches/commit/5ff2a6c4f166d0f2f55ad5a5807114a8356c5853))
* **YouTube:** Add `Change form factor`, remove `Change layout` patch ([f2fb3fe](https://github.com/anddea/revanced-patches/commit/f2fb3fe49e3c1281f5e9d0874e86926910340e0d))
* **YouTube:** Add support for a wider range of versions (up to 20.10) ([18509cd](https://github.com/anddea/revanced-patches/commit/18509cd85ddf9190d9c240baf8b758131462f71d))

# [3.5.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.5.0-dev.1...v3.5.0-dev.2) (2025-03-09)


### Features

* **YouTube - Swipe controls:** Add seek video gesture ([4e27bdb](https://github.com/anddea/revanced-patches/commit/4e27bdbe4ac7ea7d087667c0d1a2eecbd738a5af))

# [3.5.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.4.0...v3.5.0-dev.1) (2025-03-07)


### Features

* **YouTube - Swipe controls:** Add horizontal swipe for playback speed control ([bbbffc1](https://github.com/anddea/revanced-patches/commit/bbbffc10fa5caaaeb294929ef5bfada208e7ad00))

# [3.4.0](https://github.com/anddea/revanced-patches/compare/v3.3.0...v3.4.0) (2025-02-14)


### Bug Fixes

* **Reddit - Hide ads:** `View all comments` button hidden if comment ads are hidden ([f73d19f](https://github.com/anddea/revanced-patches/commit/f73d19fd84320d641f4b6e83cc3763336a07fa0a))
* **Reddit - Remove subreddit dialog:** Patch fails for Reddit 2025.05.0+ ([b2a5ef2](https://github.com/anddea/revanced-patches/commit/b2a5ef29e2d32f4518b2115427463f42a77f0b49))
* **YouTube - Change live ring click action:** Cannot play the playlist ([374a63f](https://github.com/anddea/revanced-patches/commit/374a63f3b24a86ade5e0696b8dc705a808208b8e))
* **YouTube - Change live ring click action:** Channel does not open when the live ring of Shorts live stream is clicked ([dd6baa4](https://github.com/anddea/revanced-patches/commit/dd6baa4a63a90cbd5bf3c2c43f241ad86763846d))
* **YouTube - Change live ring click action:** Sometimes the channel opens even if the live ring is not clicked. ([48b1c35](https://github.com/anddea/revanced-patches/commit/48b1c353c1215c03b6f83e59dc34a5d72c5bd5fe))
* **YouTube - Custom Shorts action buttons:** Exception is thrown when patching with Revancify ([fedf389](https://github.com/anddea/revanced-patches/commit/fedf389f642611193a6ecfe9e76071eca23a46d5))
* **YouTube - Hide ads:** New types of ads are shown ([a70684c](https://github.com/anddea/revanced-patches/commit/a70684caade3f66c92f4a758a074ead930769238))
* **YouTube - Hide ads:** New types of ads are shown ([da63932](https://github.com/anddea/revanced-patches/commit/da639323b6e3853d455634264c1494cf3ad20a42))
* **YouTube - Hide feed components:** `Hide category bar in feed` does not work on the Subscriptions tab ([86d8420](https://github.com/anddea/revanced-patches/commit/86d8420423859a5a2f8f6654fc089705bfe4e971))
* **YouTube - Hide feed components:** `Hide community posts in subscriptions` not working ([f986d4b](https://github.com/anddea/revanced-patches/commit/f986d4b83c6af2e3cf5bb7a25d745f708f408f3d))
* **YouTube - Hide feed components:** `Hide community posts` not working ([597c7d7](https://github.com/anddea/revanced-patches/commit/597c7d759baadc089cc0b4999ef17ef4cacf6aa4))
* **YouTube - Hide feed components:** `Hide Playables` not working ([664949a](https://github.com/anddea/revanced-patches/commit/664949a3397866adf6211a10b47fe7b2acfa1a62))
* **YouTube - Hide feed components:** Podcasts subpage is empty when  is on ([5265191](https://github.com/anddea/revanced-patches/commit/52651916fa098adc10c88f609bc9f91f3442d57d))
* **YouTube - Player components:** The `Show anyway` button in the search warning popup is hidden when `Hide info panels` is enabled ([4b3ad62](https://github.com/anddea/revanced-patches/commit/4b3ad6239ad9c47fafd4dcfb203052465019ffb7))
* **YouTube - Remove background playback restriction:** Play/Pause button not working in PiP mode ([2f35f59](https://github.com/anddea/revanced-patches/commit/2f35f594e2df00ebb749706998dacd8910ea437b))
* **YouTube - Remove background playback restriction:** Play/Pause button not working in PiP mode (Unpatched YouTube bug) ([2c3bf75](https://github.com/anddea/revanced-patches/commit/2c3bf759bd5bbb66eb0852a28b6ace13e8efcb6d))
* **YouTube - Seekbar components:** Prevent color preference crash on some devices ([fb3bff1](https://github.com/anddea/revanced-patches/commit/fb3bff12aef2e01590a3dda772d96c30b7ae9407))
* **YouTube - Settings:** All patches fail in some environments ([a25858a](https://github.com/anddea/revanced-patches/commit/a25858a83fbc68adc4974a45bba7f932984feab9))
* **YouTube - Shorts components:** When `Shorts repeat state` is `Autoplay`, HUD is hidden (YouTube 19.34+) ([c773a42](https://github.com/anddea/revanced-patches/commit/c773a42e24a608f9486a53ef1ccb6fd287f5e1a4))
* **YouTube - Snack bar components:** `Invert snack bar theme` setting does not work in YouTube 18.29.38 ([d3eb8eb](https://github.com/anddea/revanced-patches/commit/d3eb8eb1c3d90bace17a3cccf9344a7fe19ef230))
* **YouTube - Translations:** A patch exception is thrown when the `String resources to keep` option is empty ([9032a3f](https://github.com/anddea/revanced-patches/commit/9032a3ffe2822244c319a9d263bf17ba503ca37c))
* **YouTube Music - Dark theme:** Gradient is applied to the button of the action bar ([4f0cf0f](https://github.com/anddea/revanced-patches/commit/4f0cf0fc6b84ce1477bbaa1b14624086b58fe011))
* **YouTube Music - Dark theme:** Gradient layer overlaps ([2f90e68](https://github.com/anddea/revanced-patches/commit/2f90e68ee6d783187a4433612dc3f756cb7a5ab1))
* **YouTube Music - Flyout menu components:** `Hide Download menu` setting does not work ([d5b1ebe](https://github.com/anddea/revanced-patches/commit/d5b1ebef8046cd11e021184da7c28ad5ead0b906))
* **YouTube Music - Flyout menu components:** Flyout menu does not close when `Watch on YouTube` is clicked ([8cc0627](https://github.com/anddea/revanced-patches/commit/8cc06272382e23fb8cbe8b34c7f44a1fa3b82329))
* **YouTube Music - Hide ads:** New type of `Premium promotion popups` are shown ([9f3b068](https://github.com/anddea/revanced-patches/commit/9f3b068e6593a6df17740b717beb774166c60919))
* **YouTube Music - Hide ads:** Renewal banner or update banner disappears too late ([73f656f](https://github.com/anddea/revanced-patches/commit/73f656fae6230fbbdcc07c92b7a6a235fb3bb41b))
* **YouTube Music - Hide ads:** The `Hide fullscreen ads` setting does not fully hide fullscreen ads ([821e89e](https://github.com/anddea/revanced-patches/commit/821e89e41f58a44bb2e587e9d67ba125aee1c41f))
* **YouTube Music - Hide ads:** When the fullscreen ad is shown more than twice, the dialog does not close ([3356691](https://github.com/anddea/revanced-patches/commit/335669187fe62d70a8bb8270fc6119a8371daa43))
* **YouTube Music - Return YouTube Dislike:** Length of the separator is different in the new action bar ([e252fbf](https://github.com/anddea/revanced-patches/commit/e252fbfd404545c1496ee4aaabf93118711103c7))
* **YouTube Music - Settings:** ListPreference dialog always selects default value ([1d3cbd5](https://github.com/anddea/revanced-patches/commit/1d3cbd5dee79f44d4ed029b62389392da81c8a14))
* **YouTube Music - Spoof client:** Some users have a playback issue even if `Spoof client` is turned on (A/B testing) ([25273cb](https://github.com/anddea/revanced-patches/commit/25273cb98f33544a4109d96c3e4f04f265cf839a))
* **YouTube Music - Spoof client:** When the default client is `Android Music`, playback speed menu does not open ([bd4a2ec](https://github.com/anddea/revanced-patches/commit/bd4a2ec0fc8f072bda98735254bcf0be3e62e508))
* **YouTube:** Playback speed sometimes changes to 1.0x in PiP mode (unpatched YouTube bug) ([291c529](https://github.com/anddea/revanced-patches/commit/291c52920f4df7cec7c9fd6de8776ed096df2dd3))


### Features

* **Reddit:** Restrict support version to `2025.05.1` ([f0fe391](https://github.com/anddea/revanced-patches/commit/f0fe39198b13246c57ee467c9d990535510569cf))
* **Universal:** Add `Spoof Wi-Fi connection` patch ([62a3fd7](https://github.com/anddea/revanced-patches/commit/62a3fd7ef9fc45a45d09c6bcc6f54482cc8fc9e0))
* **YouTube - Change start page:** Add more start pages ([b138dc3](https://github.com/anddea/revanced-patches/commit/b138dc336b0d6e6b390568a57f4d6410c673e070))
* **YouTube - Custom branding icon:** Replace `Xisr Holiday` icon with `Xisr Special` icon ([#952](https://github.com/anddea/revanced-patches/issues/952)) ([077bc52](https://github.com/anddea/revanced-patches/commit/077bc525d7c1f556c2ad41d5494c750df3e7a1cd))
* **YouTube - Hide action buttons:** Add `Hide action button by index` setting ([f6b350f](https://github.com/anddea/revanced-patches/commit/f6b350f91f0b79aa5d892f72ee1ed2e45f36ad2e))
* **YouTube - Hide ads:** Add `Hide end screen store banner` setting ([177abbc](https://github.com/anddea/revanced-patches/commit/177abbc6908558adbf9c9c205dfd91da35a54578))
* **YouTube - Hide feed flyout menu:** Add `Feed flyout menu filter type` setting ([5862325](https://github.com/anddea/revanced-patches/commit/58623251af7f6152f1ffde3b00af261c67e19f98))
* **YouTube - Hide layout components:** Add `Account menu filter type` setting ([e99529a](https://github.com/anddea/revanced-patches/commit/e99529a8a1063800ce957b03797971b0084e5d61))
* **YouTube - Seekbar components:** Add a color indicator and a color picker to improve color settings ([bd0aa09](https://github.com/anddea/revanced-patches/commit/bd0aa09ce0f0bace411122544c5565ff86e27f58))
* **YouTube - Seekbar components:** Add option to use custom seekbar accent color ([bf2a9bd](https://github.com/anddea/revanced-patches/commit/bf2a9bd802cadf264d9b8e8fc97cc8adb6c468b7))
* **YouTube - Seekbar components:** Enhance color picker responsiveness and usability ([992fd92](https://github.com/anddea/revanced-patches/commit/992fd926acc77198e07651d9ab317d1b450fab53))
* **YouTube - Snack bar components:** Add patch option `Apply corner radius to playlist bottom bar` ([906ebea](https://github.com/anddea/revanced-patches/commit/906ebea43e1244a739cbef0ab5856b91e6bba2e8))
* **YouTube - SponsorBlock:** Add a color picker to customize segment colors ([5c2ced9](https://github.com/anddea/revanced-patches/commit/5c2ced964168185da8303c529135aed5d2a5c3d0))
* **YouTube - SponsorBlock:** Display skip segment button when player controls are shown ([bccbdda](https://github.com/anddea/revanced-patches/commit/bccbddaba32b49b7fdd4dd372d6d0e24077dc333))
* **YouTube Music - Change start page:** Add more start pages ([193293a](https://github.com/anddea/revanced-patches/commit/193293a25661821e4ad8724fd3e2b595364152a8))
* **YouTube Music - Flyout menu components:** Add `Hide Not interested menu` setting ([17793e5](https://github.com/anddea/revanced-patches/commit/17793e51d8f82ddf884ef165fd9c487af446db28))
* **YouTube Music - Hide action bar components:** Add `Hide Song / Video button` setting (YouTube Music 7.33.51+) ([34d5631](https://github.com/anddea/revanced-patches/commit/34d56314c03a29e9de2e2c988bf5163ab0a19abf))
* **YouTube Music - Hide action bar components:** Add support for `Override Download action button` setting & add `Change action bar position` setting (YouTube Music 7.25.53+) ([6c36d97](https://github.com/anddea/revanced-patches/commit/6c36d97ac7e060d3746188685977c92574c1bf04))
* **YouTube Music - Player components:** Add `Change seekbar position` and `Enable thick seekbar` settings (YouTube Music 7.29.51+) ([f8a3a95](https://github.com/anddea/revanced-patches/commit/f8a3a95a10bb549202453a386d9c46a2c073aa2d))
* **YouTube Music - Player components:** Add `Player background primary color` and `Player background secondary color` settings ([37131e0](https://github.com/anddea/revanced-patches/commit/37131e091ecabec6acbb1a2098566dfd8faa65f0))
* **YouTube Music - Spoof app version:** Remove the version that is no longer valid ([da3bbb1](https://github.com/anddea/revanced-patches/commit/da3bbb1638dc2afd06403a37d30b0f9da7a6d645))
* **YouTube Music - Spoof client:** Add support for latest versions, Remove 'Spoof streaming data' patch ([295d940](https://github.com/anddea/revanced-patches/commit/295d940eb96a4de59bf655723ecad7d047db4dfa))
* **YouTube Music:** Add `Watch history` patch ([30ab671](https://github.com/anddea/revanced-patches/commit/30ab67162b92b8ff2fe3cc50fc43c99e1ce669e4))
* **YouTube Music:** Add support version `8.05.50` ([db053e4](https://github.com/anddea/revanced-patches/commit/db053e45a4302148b83ae73cea6e123ca5461db6))
* **YouTube Music:** Change the latest supported version from `8.05.50` to `8.05.51` ([fad4b3b](https://github.com/anddea/revanced-patches/commit/fad4b3b01cac3b928d533d637b3d7c065073803a))
* **YouTube:** Add `Disable resuming Miniplayer on startup` patch ([69b67a0](https://github.com/anddea/revanced-patches/commit/69b67a0b2b71cd819a9f5d86e2b39f1546189a9c))
* **YouTube:** Add `Hide accessibility controls dialog` patch ([0bbc0bf](https://github.com/anddea/revanced-patches/commit/0bbc0bf5f443bf83d2c100f8883385bc3a225483))
* **YouTube:** Add support for a wider range of versions (up to 20.06) ([2d30ae1](https://github.com/anddea/revanced-patches/commit/2d30ae1b20f7cec9c601e4c0a795b8b10654e9bd))

# [3.4.0-dev.9](https://github.com/anddea/revanced-patches/compare/v3.4.0-dev.8...v3.4.0-dev.9) (2025-02-13)


### Bug Fixes

* **YouTube - Player components:** The `Show anyway` button in the search warning popup is hidden when `Hide info panels` is enabled ([4b3ad62](https://github.com/anddea/revanced-patches/commit/4b3ad6239ad9c47fafd4dcfb203052465019ffb7))
* **YouTube - Translations:** A patch exception is thrown when the `String resources to keep` option is empty ([9032a3f](https://github.com/anddea/revanced-patches/commit/9032a3ffe2822244c319a9d263bf17ba503ca37c))
* **YouTube Music - Return YouTube Dislike:** Length of the separator is different in the new action bar ([e252fbf](https://github.com/anddea/revanced-patches/commit/e252fbfd404545c1496ee4aaabf93118711103c7))


### Features

* **YouTube Music:** Change the latest supported version from `8.05.50` to `8.05.51` ([fad4b3b](https://github.com/anddea/revanced-patches/commit/fad4b3b01cac3b928d533d637b3d7c065073803a))

# [3.4.0-dev.8](https://github.com/anddea/revanced-patches/compare/v3.4.0-dev.7...v3.4.0-dev.8) (2025-02-11)


### Bug Fixes

* **YouTube - Custom Shorts action buttons:** Exception is thrown when patching with Revancify ([fedf389](https://github.com/anddea/revanced-patches/commit/fedf389f642611193a6ecfe9e76071eca23a46d5))
* **YouTube - Hide ads:** New types of ads are shown ([a70684c](https://github.com/anddea/revanced-patches/commit/a70684caade3f66c92f4a758a074ead930769238))
* **YouTube - Remove background playback restriction:** Play/Pause button not working in PiP mode (Unpatched YouTube bug) ([2c3bf75](https://github.com/anddea/revanced-patches/commit/2c3bf759bd5bbb66eb0852a28b6ace13e8efcb6d))
* **YouTube - Shorts components:** When `Shorts repeat state` is `Autoplay`, HUD is hidden (YouTube 19.34+) ([c773a42](https://github.com/anddea/revanced-patches/commit/c773a42e24a608f9486a53ef1ccb6fd287f5e1a4))
* **YouTube Music - Flyout menu components:** `Hide Download menu` setting does not work ([d5b1ebe](https://github.com/anddea/revanced-patches/commit/d5b1ebef8046cd11e021184da7c28ad5ead0b906))
* **YouTube Music - Flyout menu components:** Flyout menu does not close when `Watch on YouTube` is clicked ([8cc0627](https://github.com/anddea/revanced-patches/commit/8cc06272382e23fb8cbe8b34c7f44a1fa3b82329))
* **YouTube Music - Hide ads:** New type of `Premium promotion popups` are shown ([9f3b068](https://github.com/anddea/revanced-patches/commit/9f3b068e6593a6df17740b717beb774166c60919))
* **YouTube Music - Hide ads:** The `Hide fullscreen ads` setting does not fully hide fullscreen ads ([821e89e](https://github.com/anddea/revanced-patches/commit/821e89e41f58a44bb2e587e9d67ba125aee1c41f))
* **YouTube Music - Hide ads:** When the fullscreen ad is shown more than twice, the dialog does not close ([3356691](https://github.com/anddea/revanced-patches/commit/335669187fe62d70a8bb8270fc6119a8371daa43))
* **YouTube Music - Spoof client:** Some users have a playback issue even if `Spoof client` is turned on (A/B testing) ([25273cb](https://github.com/anddea/revanced-patches/commit/25273cb98f33544a4109d96c3e4f04f265cf839a))
* **YouTube Music - Spoof client:** When the default client is `Android Music`, playback speed menu does not open ([bd4a2ec](https://github.com/anddea/revanced-patches/commit/bd4a2ec0fc8f072bda98735254bcf0be3e62e508))


### Features

* **Reddit:** Restrict support version to `2025.05.1` ([f0fe391](https://github.com/anddea/revanced-patches/commit/f0fe39198b13246c57ee467c9d990535510569cf))
* **YouTube Music - Flyout menu components:** Add `Hide Not interested menu` setting ([17793e5](https://github.com/anddea/revanced-patches/commit/17793e51d8f82ddf884ef165fd9c487af446db28))
* **YouTube Music - Hide action bar components:** Add `Hide Song / Video button` setting (YouTube Music 7.33.51+) ([34d5631](https://github.com/anddea/revanced-patches/commit/34d56314c03a29e9de2e2c988bf5163ab0a19abf))
* **YouTube Music - Hide action bar components:** Add support for `Override Download action button` setting & add `Change action bar position` setting (YouTube Music 7.25.53+) ([6c36d97](https://github.com/anddea/revanced-patches/commit/6c36d97ac7e060d3746188685977c92574c1bf04))
* **YouTube Music - Player components:** Add `Change seekbar position` and `Enable thick seekbar` settings (YouTube Music 7.29.51+) ([f8a3a95](https://github.com/anddea/revanced-patches/commit/f8a3a95a10bb549202453a386d9c46a2c073aa2d))
* **YouTube Music - Player components:** Add `Player background primary color` and `Player background secondary color` settings ([37131e0](https://github.com/anddea/revanced-patches/commit/37131e091ecabec6acbb1a2098566dfd8faa65f0))
* **YouTube:** Add `Disable resuming Miniplayer on startup` patch ([69b67a0](https://github.com/anddea/revanced-patches/commit/69b67a0b2b71cd819a9f5d86e2b39f1546189a9c))

# [3.4.0-dev.7](https://github.com/anddea/revanced-patches/compare/v3.4.0-dev.6...v3.4.0-dev.7) (2025-02-09)


### Features

* **YouTube - SponsorBlock:** Display skip segment button when player controls are shown ([bccbdda](https://github.com/anddea/revanced-patches/commit/bccbddaba32b49b7fdd4dd372d6d0e24077dc333))

# [3.4.0-dev.6](https://github.com/anddea/revanced-patches/compare/v3.4.0-dev.5...v3.4.0-dev.6) (2025-02-09)


### Features

* **YouTube - SponsorBlock:** Add a color picker to customize segment colors ([5c2ced9](https://github.com/anddea/revanced-patches/commit/5c2ced964168185da8303c529135aed5d2a5c3d0))

# [3.4.0-dev.5](https://github.com/anddea/revanced-patches/compare/v3.4.0-dev.4...v3.4.0-dev.5) (2025-02-08)


### Bug Fixes

* **Reddit - Hide ads:** `View all comments` button hidden if comment ads are hidden ([f73d19f](https://github.com/anddea/revanced-patches/commit/f73d19fd84320d641f4b6e83cc3763336a07fa0a))
* **Reddit - Remove subreddit dialog:** Patch fails for Reddit 2025.05.0+ ([b2a5ef2](https://github.com/anddea/revanced-patches/commit/b2a5ef29e2d32f4518b2115427463f42a77f0b49))
* **YouTube - Hide feed components:** `Hide community posts` not working ([597c7d7](https://github.com/anddea/revanced-patches/commit/597c7d759baadc089cc0b4999ef17ef4cacf6aa4))
* **YouTube - Remove background playback restriction:** Play/Pause button not working in PiP mode ([2f35f59](https://github.com/anddea/revanced-patches/commit/2f35f594e2df00ebb749706998dacd8910ea437b))
* **YouTube - Snack bar components:** `Invert snack bar theme` setting does not work in YouTube 18.29.38 ([d3eb8eb](https://github.com/anddea/revanced-patches/commit/d3eb8eb1c3d90bace17a3cccf9344a7fe19ef230))
* **YouTube Music - Dark theme:** Gradient is applied to the button of the action bar ([4f0cf0f](https://github.com/anddea/revanced-patches/commit/4f0cf0fc6b84ce1477bbaa1b14624086b58fe011))
* **YouTube:** Playback speed sometimes changes to 1.0x in PiP mode (unpatched YouTube bug) ([291c529](https://github.com/anddea/revanced-patches/commit/291c52920f4df7cec7c9fd6de8776ed096df2dd3))


### Features

* **YouTube - Hide action buttons:** Add `Hide action button by index` setting ([f6b350f](https://github.com/anddea/revanced-patches/commit/f6b350f91f0b79aa5d892f72ee1ed2e45f36ad2e))
* **YouTube Music:** Add support version `8.05.50` ([db053e4](https://github.com/anddea/revanced-patches/commit/db053e45a4302148b83ae73cea6e123ca5461db6))
* **YouTube:** Add support for a wider range of versions (up to 20.06) ([2d30ae1](https://github.com/anddea/revanced-patches/commit/2d30ae1b20f7cec9c601e4c0a795b8b10654e9bd))

# [3.4.0-dev.4](https://github.com/anddea/revanced-patches/compare/v3.4.0-dev.3...v3.4.0-dev.4) (2025-02-03)


### Bug Fixes

* **YouTube - Change live ring click action:** Cannot play the playlist ([374a63f](https://github.com/anddea/revanced-patches/commit/374a63f3b24a86ade5e0696b8dc705a808208b8e))
* **YouTube - Hide feed components:** `Hide category bar in feed` does not work on the Subscriptions tab ([86d8420](https://github.com/anddea/revanced-patches/commit/86d8420423859a5a2f8f6654fc089705bfe4e971))
* **YouTube Music - Hide ads:** Renewal banner or update banner disappears too late ([73f656f](https://github.com/anddea/revanced-patches/commit/73f656fae6230fbbdcc07c92b7a6a235fb3bb41b))


### Features

* **Universal:** Add `Spoof Wi-Fi connection` patch ([62a3fd7](https://github.com/anddea/revanced-patches/commit/62a3fd7ef9fc45a45d09c6bcc6f54482cc8fc9e0))
* **YouTube - Seekbar components:** Enhance color picker responsiveness and usability ([992fd92](https://github.com/anddea/revanced-patches/commit/992fd926acc77198e07651d9ab317d1b450fab53))
* **YouTube - Snack bar components:** Add patch option `Apply corner radius to playlist bottom bar` ([906ebea](https://github.com/anddea/revanced-patches/commit/906ebea43e1244a739cbef0ab5856b91e6bba2e8))
* **YouTube Music:** Add `Watch history` patch ([30ab671](https://github.com/anddea/revanced-patches/commit/30ab67162b92b8ff2fe3cc50fc43c99e1ce669e4))
* **YouTube:** Add `Hide accessibility controls dialog` patch ([0bbc0bf](https://github.com/anddea/revanced-patches/commit/0bbc0bf5f443bf83d2c100f8883385bc3a225483))

# [3.4.0-dev.3](https://github.com/anddea/revanced-patches/compare/v3.4.0-dev.2...v3.4.0-dev.3) (2025-01-31)


### Bug Fixes

* **YouTube - Seekbar components:** Prevent color preference crash on some devices ([fb3bff1](https://github.com/anddea/revanced-patches/commit/fb3bff12aef2e01590a3dda772d96c30b7ae9407))

# [3.4.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.4.0-dev.1...v3.4.0-dev.2) (2025-01-31)


### Features

* **YouTube - Seekbar components:** Add a color indicator and a color picker to improve color settings ([bd0aa09](https://github.com/anddea/revanced-patches/commit/bd0aa09ce0f0bace411122544c5565ff86e27f58))

# [3.4.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.3.0...v3.4.0-dev.1) (2025-01-30)


### Bug Fixes

* **YouTube - Change live ring click action:** Channel does not open when the live ring of Shorts live stream is clicked ([dd6baa4](https://github.com/anddea/revanced-patches/commit/dd6baa4a63a90cbd5bf3c2c43f241ad86763846d))
* **YouTube - Change live ring click action:** Sometimes the channel opens even if the live ring is not clicked. ([48b1c35](https://github.com/anddea/revanced-patches/commit/48b1c353c1215c03b6f83e59dc34a5d72c5bd5fe))
* **YouTube - Hide ads:** New types of ads are shown ([da63932](https://github.com/anddea/revanced-patches/commit/da639323b6e3853d455634264c1494cf3ad20a42))
* **YouTube - Hide feed components:** `Hide community posts in subscriptions` not working ([f986d4b](https://github.com/anddea/revanced-patches/commit/f986d4b83c6af2e3cf5bb7a25d745f708f408f3d))
* **YouTube - Hide feed components:** `Hide Playables` not working ([664949a](https://github.com/anddea/revanced-patches/commit/664949a3397866adf6211a10b47fe7b2acfa1a62))
* **YouTube - Hide feed components:** Podcasts subpage is empty when  is on ([5265191](https://github.com/anddea/revanced-patches/commit/52651916fa098adc10c88f609bc9f91f3442d57d))
* **YouTube - Settings:** All patches fail in some environments ([a25858a](https://github.com/anddea/revanced-patches/commit/a25858a83fbc68adc4974a45bba7f932984feab9))
* **YouTube Music - Dark theme:** Gradient layer overlaps ([2f90e68](https://github.com/anddea/revanced-patches/commit/2f90e68ee6d783187a4433612dc3f756cb7a5ab1))
* **YouTube Music - Settings:** ListPreference dialog always selects default value ([1d3cbd5](https://github.com/anddea/revanced-patches/commit/1d3cbd5dee79f44d4ed029b62389392da81c8a14))


### Features

* **YouTube - Change start page:** Add more start pages ([b138dc3](https://github.com/anddea/revanced-patches/commit/b138dc336b0d6e6b390568a57f4d6410c673e070))
* **YouTube - Custom branding icon:** Replace `Xisr Holiday` icon with `Xisr Special` icon ([#952](https://github.com/anddea/revanced-patches/issues/952)) ([077bc52](https://github.com/anddea/revanced-patches/commit/077bc525d7c1f556c2ad41d5494c750df3e7a1cd))
* **YouTube - Hide ads:** Add `Hide end screen store banner` setting ([177abbc](https://github.com/anddea/revanced-patches/commit/177abbc6908558adbf9c9c205dfd91da35a54578))
* **YouTube - Hide feed flyout menu:** Add `Feed flyout menu filter type` setting ([5862325](https://github.com/anddea/revanced-patches/commit/58623251af7f6152f1ffde3b00af261c67e19f98))
* **YouTube - Hide layout components:** Add `Account menu filter type` setting ([e99529a](https://github.com/anddea/revanced-patches/commit/e99529a8a1063800ce957b03797971b0084e5d61))
* **YouTube - Seekbar components:** Add option to use custom seekbar accent color ([bf2a9bd](https://github.com/anddea/revanced-patches/commit/bf2a9bd802cadf264d9b8e8fc97cc8adb6c468b7))
* **YouTube Music - Change start page:** Add more start pages ([193293a](https://github.com/anddea/revanced-patches/commit/193293a25661821e4ad8724fd3e2b595364152a8))
* **YouTube Music - Spoof app version:** Remove the version that is no longer valid ([da3bbb1](https://github.com/anddea/revanced-patches/commit/da3bbb1638dc2afd06403a37d30b0f9da7a6d645))
* **YouTube Music - Spoof client:** Add support for latest versions, Remove 'Spoof streaming data' patch ([295d940](https://github.com/anddea/revanced-patches/commit/295d940eb96a4de59bf655723ecad7d047db4dfa))

# [3.3.0](https://github.com/anddea/revanced-patches/compare/v3.2.0...v3.3.0) (2025-01-24)


### Bug Fixes

* **Reddit - Remove subreddit dialog:** Navigation bar is not visible when `Remove notification suggestion dialog` setting is turned on (Reddit 2025.02+) ([c5921f7](https://github.com/anddea/revanced-patches/commit/c5921f7f1ccce43b605bd8ccdaaca496e74b8288))
* **YouTube - Change live ring click action:** Clicking on the timestamp in the comments opens the channel ([0556938](https://github.com/anddea/revanced-patches/commit/0556938caa3bfd5dd335da46f7801232b84184ad))
* **YouTube - Fullscreen components:** Fullscreen layout refreshes multiple times when `Quick actions top margin` is set ([37ab4e3](https://github.com/anddea/revanced-patches/commit/37ab4e3767309bf4d04279891d3cf28f57b5517b))
* **YouTube - Hide feed components:** `Hide carousel shelf` hides the contents of `Courses` ([92261c3](https://github.com/anddea/revanced-patches/commit/92261c39bf70a0938d3d2417596c318d32d36527))
* **YouTube - Overlay Buttons:** When the patch option `Bottom margin` is 0, all player bottom buttons are hidden ([d3bbcd1](https://github.com/anddea/revanced-patches/commit/d3bbcd1d86cdaf6900237835dffdd5c48aaf614a))
* **YouTube - Theme:** Splash screen color attribute not specified in YouTube 19.44.39 ([c24877f](https://github.com/anddea/revanced-patches/commit/c24877ffc3abe1606f2710d6c5886906bcfcb89a))
* **YouTube - Visual preferences icons:** Icon is not shown properly when patch option is set to `Custom branding icon` ([838f9e7](https://github.com/anddea/revanced-patches/commit/838f9e7f9f8982087225425aa391f9586caf7c10))
* **YouTube Music - Change start page:** Start page not changing in YT Music 8.02.53+ ([020b1b5](https://github.com/anddea/revanced-patches/commit/020b1b578db385c415eff2cd29a585f13c7640a3))
* **YouTube Music - Dark theme:** Gradient not applied to playlist header background ([e5f4a98](https://github.com/anddea/revanced-patches/commit/e5f4a98d6e1d885fa621151ec81f7cc71a01ea76))
* **YouTube Music - Disable music video in album:** App crashes on Android 5 / 6 devices ([353c0bf](https://github.com/anddea/revanced-patches/commit/353c0bf1ec0c9f556d55a24ed8dc9f45199fb9ba))
* **YouTube:** Unable to access `Autoplay next video` setting ([e775df3](https://github.com/anddea/revanced-patches/commit/e775df322e9428a51ac01940c37fccb4988237b0))


### Features

* **Reddit:** Add support for latest versions ([44952e0](https://github.com/anddea/revanced-patches/commit/44952e0d710c13688923ea04770c2542a23ff0bc))
* **YouTube - Overlay buttons:** Allow setting patch options `Bottom margin` and `Wider between-buttons space` for YouTube 19.17+ ([ca30692](https://github.com/anddea/revanced-patches/commit/ca3069227733ab778bdab86649f9f40f1c7d9a54))
* **YouTube - Settings:** Add `RVX language` setting ([c61d294](https://github.com/anddea/revanced-patches/commit/c61d294ba2b1fd5616e8ca12cc63ccb5bf5b5e85))
* **YouTube - Settings:** Group related elements in search results ([0a7e761](https://github.com/anddea/revanced-patches/commit/0a7e761d9791e9d55d9180b0ef8dd813ea909006))
* **YouTube - Shorts components:** Add `Open Shorts in regular player` setting ([38a9323](https://github.com/anddea/revanced-patches/commit/38a932336429594839aad4305b909cc5b24577fe))
* **YouTube - Spoof streaming data:** Add `VR default audio stream language` setting ([3d860ff](https://github.com/anddea/revanced-patches/commit/3d860ff5b224d862f9d4ca8235447fc2352b6cf2))
* **YouTube Music - Navigation bar components:** Add `Enable custom navigation bar color` setting, remove `Set navigation bar to black` setting ([a447858](https://github.com/anddea/revanced-patches/commit/a447858d74c4bc1770885787b83664ebcfe52057))
* **YouTube Music:** Add support version `8.02.53` ([668f799](https://github.com/anddea/revanced-patches/commit/668f799721652dedc5077548856eefc6751e3edf))
* **YouTube:** Add `Snack bar components` patch ([7635cc3](https://github.com/anddea/revanced-patches/commit/7635cc3f63ca1b97baa165098b760a3f3714476f))


### Performance Improvements

* **YouTube:** Use KMP to search Shorts video id ([4447e51](https://github.com/anddea/revanced-patches/commit/4447e51e146254a8fef04c0c1b84c2f3785eb747))

# [3.3.0-dev.3](https://github.com/anddea/revanced-patches/compare/v3.3.0-dev.2...v3.3.0-dev.3) (2025-01-23)


### Features

* **YouTube - Settings:** Group related elements in search results ([0a7e761](https://github.com/anddea/revanced-patches/commit/0a7e761d9791e9d55d9180b0ef8dd813ea909006))

# [3.3.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.3.0-dev.1...v3.3.0-dev.2) (2025-01-22)


### Bug Fixes

* **Reddit - Remove subreddit dialog:** Navigation bar is not visible when `Remove notification suggestion dialog` setting is turned on (Reddit 2025.02+) ([c5921f7](https://github.com/anddea/revanced-patches/commit/c5921f7f1ccce43b605bd8ccdaaca496e74b8288))
* **YouTube - Change live ring click action:** Clicking on the timestamp in the comments opens the channel ([0556938](https://github.com/anddea/revanced-patches/commit/0556938caa3bfd5dd335da46f7801232b84184ad))
* **YouTube - Overlay Buttons:** When the patch option `Bottom margin` is 0, all player bottom buttons are hidden ([d3bbcd1](https://github.com/anddea/revanced-patches/commit/d3bbcd1d86cdaf6900237835dffdd5c48aaf614a))
* **YouTube - Theme:** Splash screen color attribute not specified in YouTube 19.44.39 ([c24877f](https://github.com/anddea/revanced-patches/commit/c24877ffc3abe1606f2710d6c5886906bcfcb89a))
* **YouTube - Visual preferences icons:** Icon is not shown properly when patch option is set to `Custom branding icon` ([838f9e7](https://github.com/anddea/revanced-patches/commit/838f9e7f9f8982087225425aa391f9586caf7c10))
* **YouTube Music - Change start page:** Start page not changing in YT Music 8.02.53+ ([020b1b5](https://github.com/anddea/revanced-patches/commit/020b1b578db385c415eff2cd29a585f13c7640a3))


### Features

* **YouTube - Overlay buttons:** Allow setting patch options `Bottom margin` and `Wider between-buttons space` for YouTube 19.17+ ([ca30692](https://github.com/anddea/revanced-patches/commit/ca3069227733ab778bdab86649f9f40f1c7d9a54))
* **YouTube - Settings:** Add `RVX language` setting ([c61d294](https://github.com/anddea/revanced-patches/commit/c61d294ba2b1fd5616e8ca12cc63ccb5bf5b5e85))
* **YouTube - Shorts components:** Add `Open Shorts in regular player` setting ([38a9323](https://github.com/anddea/revanced-patches/commit/38a932336429594839aad4305b909cc5b24577fe))
* **YouTube - Spoof streaming data:** Add `VR default audio stream language` setting ([3d860ff](https://github.com/anddea/revanced-patches/commit/3d860ff5b224d862f9d4ca8235447fc2352b6cf2))
* **YouTube Music - Navigation bar components:** Add `Enable custom navigation bar color` setting, remove `Set navigation bar to black` setting ([a447858](https://github.com/anddea/revanced-patches/commit/a447858d74c4bc1770885787b83664ebcfe52057))
* **YouTube Music:** Add support version `8.02.53` ([668f799](https://github.com/anddea/revanced-patches/commit/668f799721652dedc5077548856eefc6751e3edf))
* **YouTube:** Add `Snack bar components` patch ([7635cc3](https://github.com/anddea/revanced-patches/commit/7635cc3f63ca1b97baa165098b760a3f3714476f))


### Performance Improvements

* **YouTube:** Use KMP to search Shorts video id ([4447e51](https://github.com/anddea/revanced-patches/commit/4447e51e146254a8fef04c0c1b84c2f3785eb747))

# [3.3.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.2.0...v3.3.0-dev.1) (2025-01-16)


### Bug Fixes

* **YouTube - Fullscreen components:** Fullscreen layout refreshes multiple times when `Quick actions top margin` is set ([37ab4e3](https://github.com/anddea/revanced-patches/commit/37ab4e3767309bf4d04279891d3cf28f57b5517b))
* **YouTube - Hide feed components:** `Hide carousel shelf` hides the contents of `Courses` ([92261c3](https://github.com/anddea/revanced-patches/commit/92261c39bf70a0938d3d2417596c318d32d36527))
* **YouTube Music - Dark theme:** Gradient not applied to playlist header background ([e5f4a98](https://github.com/anddea/revanced-patches/commit/e5f4a98d6e1d885fa621151ec81f7cc71a01ea76))
* **YouTube Music - Disable music video in album:** App crashes on Android 5 / 6 devices ([353c0bf](https://github.com/anddea/revanced-patches/commit/353c0bf1ec0c9f556d55a24ed8dc9f45199fb9ba))
* **YouTube:** Unable to access `Autoplay next video` setting ([e775df3](https://github.com/anddea/revanced-patches/commit/e775df322e9428a51ac01940c37fccb4988237b0))


### Features

* **Reddit:** Add support for latest versions ([44952e0](https://github.com/anddea/revanced-patches/commit/44952e0d710c13688923ea04770c2542a23ff0bc))

# [3.2.0](https://github.com/anddea/revanced-patches/compare/v3.1.0...v3.2.0) (2025-01-14)


### Bug Fixes

* **YouTube - Custom branding icon:**  Restrict `Change splash icons` patch option to YouTube 19.16.39 and below ([65f8dae](https://github.com/anddea/revanced-patches/commit/65f8daeb2b69b916dbd358fd70315385f95550a6))
* **YouTube - Disable haptic feedback:** `Disable seek haptic feedback` doesn't work ([9039b45](https://github.com/anddea/revanced-patches/commit/9039b45f1f557128b9eb17a8030819e9c507255b))
* **YouTube - Overlay buttons:** Restrict `Bottom margin` and `Wider between-buttons space` patch options to YouTube 19.16.39 and below ([93250cc](https://github.com/anddea/revanced-patches/commit/93250cc3cecdfab84468a8a4860d3fb13e94b75f))
* **YouTube - Spoof streaming data:** Enhanced bitrate not available on `Android VR`, `Android TV` ([07614ad](https://github.com/anddea/revanced-patches/commit/07614ad93f18f5631ff86bb1893003ec5282e4f5))
* **YouTube Music - Custom header:** Not working on YouTube Music 7.25.53 ([a7c7d36](https://github.com/anddea/revanced-patches/commit/a7c7d364628bf917cfe5a3f4ce8fe98f987b48be))
* **YouTube Music - Player components:** `Restore old comments popup panels` not working on YouTube Music 7.25.53 ([2ce0bc4](https://github.com/anddea/revanced-patches/commit/2ce0bc42e88699f4f1043d87b723d5956bf83fc2))


### Features

* **YouTube - Change start page:** Add more start page options ([34070ef](https://github.com/anddea/revanced-patches/commit/34070efae41ec13bb0a435ad22011238998d1261))
* **YouTube - Custom branding icon:** Add `Squid Game` icon ([e943124](https://github.com/anddea/revanced-patches/commit/e9431241c762bee6127cc26abcbbe24f82088304))
* **YouTube - Fullscreen components:** Remove `Force fullscreen` setting, add `Enter fullscreen mode` and `Exit fullscreen mode` settings ([155f223](https://github.com/anddea/revanced-patches/commit/155f2233222cc92a9d1315c9a3e036ecc613c12c))
* **YouTube - Seekbar components:** Add `Gradient seekbar colors` and `Gradient seekbar bounds` settings (for YouTube 19.25+) ([2a7b022](https://github.com/anddea/revanced-patches/commit/2a7b02267234b64d8983dd1b5525143a009aa566))
* **YouTube - Shorts components:** Add `Playback speed` option to custom actions ([4c50517](https://github.com/anddea/revanced-patches/commit/4c50517693735078ff8aefe58b918e5240f2edb4))
* **YouTube - Spoof streaming data:** Remove `Use Android clients only` setting, restore `Force iOS AVC` setting ([23b886c](https://github.com/anddea/revanced-patches/commit/23b886c3345fe87527b02fbdca5d774ee5d476f0))
* **YouTube - Swipe controls:** Add `Disable swipe to enter fullscreen mode` & `Disable swipe to exit fullscreen mode` settings ([5b164e1](https://github.com/anddea/revanced-patches/commit/5b164e113d405f547f6767d5df84c192a1c55838))
* **YouTube & YouTube Music - Settings:** Allow to export API key for `Return YouTube Username` (Caution: Do not share with others) ([e86ae68](https://github.com/anddea/revanced-patches/commit/e86ae68198b0ff10f940b6a084839aabdad29271))
* **YouTube Music - Disable music video in album:** Remove `Dismiss queue` options ([5d8ce8e](https://github.com/anddea/revanced-patches/commit/5d8ce8eb08fc4fa62fd3f7175b345d5a105de993))
* **YouTube Music:** Add `Dark theme` patch, remove `Amoled` patch ([097845b](https://github.com/anddea/revanced-patches/commit/097845b3e6acabcaaf886adf6a34c6dce6798681))
* **YouTube Music:** Add `Disable music video in album` patch ([4cfe879](https://github.com/anddea/revanced-patches/commit/4cfe87913338620873a01010a6c03f9e0af2c86c))

# [3.2.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.2.0-dev.1...v3.2.0-dev.2) (2025-01-10)


### Bug Fixes

* **YouTube - Spoof streaming data:** Enhanced bitrate not available on `Android VR`, `Android TV` ([07614ad](https://github.com/anddea/revanced-patches/commit/07614ad93f18f5631ff86bb1893003ec5282e4f5))
* **YouTube Music - Player components:** `Restore old comments popup panels` not working on YouTube Music 7.25.53 ([2ce0bc4](https://github.com/anddea/revanced-patches/commit/2ce0bc42e88699f4f1043d87b723d5956bf83fc2))


### Features

* **YouTube - Seekbar components:** Add `Gradient seekbar colors` and `Gradient seekbar bounds` settings (for YouTube 19.25+) ([2a7b022](https://github.com/anddea/revanced-patches/commit/2a7b02267234b64d8983dd1b5525143a009aa566))
* **YouTube - Shorts components:** Add `Playback speed` option to custom actions ([4c50517](https://github.com/anddea/revanced-patches/commit/4c50517693735078ff8aefe58b918e5240f2edb4))
* **YouTube & YouTube Music - Settings:** Allow to export API key for `Return YouTube Username` (Caution: Do not share with others) ([e86ae68](https://github.com/anddea/revanced-patches/commit/e86ae68198b0ff10f940b6a084839aabdad29271))
* **YouTube Music - Disable music video in album:** Remove `Dismiss queue` options ([5d8ce8e](https://github.com/anddea/revanced-patches/commit/5d8ce8eb08fc4fa62fd3f7175b345d5a105de993))
* **YouTube Music:** Add `Dark theme` patch, remove `Amoled` patch ([097845b](https://github.com/anddea/revanced-patches/commit/097845b3e6acabcaaf886adf6a34c6dce6798681))

# [3.2.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.1.0...v3.2.0-dev.1) (2025-01-05)


### Bug Fixes

* **YouTube - Custom branding icon:**  Restrict `Change splash icons` patch option to YouTube 19.16.39 and below ([65f8dae](https://github.com/anddea/revanced-patches/commit/65f8daeb2b69b916dbd358fd70315385f95550a6))
* **YouTube - Disable haptic feedback:** `Disable seek haptic feedback` doesn't work ([9039b45](https://github.com/anddea/revanced-patches/commit/9039b45f1f557128b9eb17a8030819e9c507255b))
* **YouTube - Overlay buttons:** Restrict `Bottom margin` and `Wider between-buttons space` patch options to YouTube 19.16.39 and below ([93250cc](https://github.com/anddea/revanced-patches/commit/93250cc3cecdfab84468a8a4860d3fb13e94b75f))
* **YouTube Music - Custom header:** Not working on YouTube Music 7.25.53 ([a7c7d36](https://github.com/anddea/revanced-patches/commit/a7c7d364628bf917cfe5a3f4ce8fe98f987b48be))


### Features

* **YouTube - Change start page:** Add more start page options ([34070ef](https://github.com/anddea/revanced-patches/commit/34070efae41ec13bb0a435ad22011238998d1261))
* **YouTube - Custom branding icon:** Add `Squid Game` icon ([e943124](https://github.com/anddea/revanced-patches/commit/e9431241c762bee6127cc26abcbbe24f82088304))
* **YouTube - Fullscreen components:** Remove `Force fullscreen` setting, add `Enter fullscreen mode` and `Exit fullscreen mode` settings ([155f223](https://github.com/anddea/revanced-patches/commit/155f2233222cc92a9d1315c9a3e036ecc613c12c))
* **YouTube - Spoof streaming data:** Remove `Use Android clients only` setting, restore `Force iOS AVC` setting ([23b886c](https://github.com/anddea/revanced-patches/commit/23b886c3345fe87527b02fbdca5d774ee5d476f0))
* **YouTube - Swipe controls:** Add `Disable swipe to enter fullscreen mode` & `Disable swipe to exit fullscreen mode` settings ([5b164e1](https://github.com/anddea/revanced-patches/commit/5b164e113d405f547f6767d5df84c192a1c55838))
* **YouTube Music:** Add `Disable music video in album` patch ([4cfe879](https://github.com/anddea/revanced-patches/commit/4cfe87913338620873a01010a6c03f9e0af2c86c))

# [3.1.0](https://github.com/anddea/revanced-patches/compare/v3.0.0...v3.1.0) (2024-12-28)


### Bug Fixes

* **YouTube - Custom branding icon:** Missing string for `Xisr Holiday` ([f18649f](https://github.com/anddea/revanced-patches/commit/f18649f8e594e1ecb5744ffc101749065fc3f29c))


### Features

* **YouTube - Custom branding icon:** Add `Xisr Holiday` icon ([7ca94a6](https://github.com/anddea/revanced-patches/commit/7ca94a664457980346aba83e41a41375a9557bf0))

# [3.1.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.1.0-dev.1...v3.1.0-dev.2) (2024-12-27)


### Bug Fixes

* **YouTube - Custom branding icon:** Missing string for `Xisr Holiday` ([f18649f](https://github.com/anddea/revanced-patches/commit/f18649f8e594e1ecb5744ffc101749065fc3f29c))

# [3.1.0-dev.1](https://github.com/anddea/revanced-patches/compare/v3.0.0...v3.1.0-dev.1) (2024-12-27)


### Features

* **YouTube - Custom branding icon:** Add `Xisr Holiday` icon ([7ca94a6](https://github.com/anddea/revanced-patches/commit/7ca94a664457980346aba83e41a41375a9557bf0))

# [3.0.0](https://github.com/anddea/revanced-patches/compare/v2.231.0...v3.0.0) (2024-12-25)


### Bug Fixes

* **Reddit - Hide ads:** `Hide ads` patch fails on `2024.17.0` ([8426f74](https://github.com/anddea/revanced-patches/commit/8426f7471e1a54963cb56131f3e1362068375d1b))
* **YouTube - Custom branding icon:** Patch option `restoreOldSplashAnimation` not working in YouTube 19.32.39+ ([b81d32e](https://github.com/anddea/revanced-patches/commit/b81d32eea4ca5ba26c6294d9467f6823d2088ca0))
* **YouTube - Enable gradient loading screen:** `Enable gradient loading screen` not working on YouTube 19.34.42+ ([d6b6a42](https://github.com/anddea/revanced-patches/commit/d6b6a427e31e3324163679735b7dceac0234460a))
* **YouTube - Hide ads:** Hide new type of featured promotions ([c1dadc0](https://github.com/anddea/revanced-patches/commit/c1dadc0e2b45149974d8a50c2d7de0e05e1537a2))
* **YouTube - Hide feed components:** `Hide carousel shelf` hiding in library in certain situations ([10e4667](https://github.com/anddea/revanced-patches/commit/10e466737ac09f4ab328d520c211a9b1a8e413ab))
* **YouTube - Hide feed components:** `Hide carousel shelf` hiding in library in certain situations ([6323421](https://github.com/anddea/revanced-patches/commit/6323421d7c3a99c278258f19ca36a489b6345875))
* **YouTube - Hide feed components:** `Hide carousel shelf` not hiding in home feed in certain situations ([0c690b1](https://github.com/anddea/revanced-patches/commit/0c690b1ee732764588ef600f37097b662b11e902))
* **YouTube - Hide feed components:** New kind of community posts are not hidden ([a58ed6b](https://github.com/anddea/revanced-patches/commit/a58ed6b19727940f28b8e1d1247dcd742942495c))
* **YouTube - Hide player flyout menu:** `Sleep timer menu` always hidden in YouTube 19.34.42 ([fa42f5f](https://github.com/anddea/revanced-patches/commit/fa42f5f820772fddba720f9895a21b7f21c2182f))
* **YouTube - MaterialYou:** Theme not applied to notification dots in YouTube 19.34.42+ ([fd31d87](https://github.com/anddea/revanced-patches/commit/fd31d87ba5925305882d761f3455c05007988ddf))
* **YouTube - Miniplayer:** Use estimated maximum on screen size for devices with low density screens ([efeb5fb](https://github.com/anddea/revanced-patches/commit/efeb5fba02d660bfd3f19b59fc1ef21ba11ea062))
* **YouTube - Overlay buttons:** Play all button did not work for all videos when using all content by time ascending ([e4e51f5](https://github.com/anddea/revanced-patches/commit/e4e51f583ebbf2986a1077860503e3e94c3a3f05))
* **YouTube - Player components:** `Hide seek message` not working on YouTube 19.34.42 ([8cb3b4b](https://github.com/anddea/revanced-patches/commit/8cb3b4b91ae9531824a124ae897b1d9729f8f340))
* **YouTube - Return YouTube Dislike:** Show Shorts dislikes with new A/B button icons ([ad0d15e](https://github.com/anddea/revanced-patches/commit/ad0d15e832c0a51997c35780d880f1bcb2a8b495))
* **YouTube - Seekbar components:** `Custom seekbar color` not applied to gradient seekbar in YouTube 19.34.42 ([b3ac64c](https://github.com/anddea/revanced-patches/commit/b3ac64c05a44d8b7d035de94f2d9cec26d7514f3))
* **YouTube - Seekbr components:** Reverse start and end colors for Cairo seekbar ([e9bd106](https://github.com/anddea/revanced-patches/commit/e9bd106114c1669426d10830b544d7936a0728a1))
* **YouTube - Shorts components:** `Hide Shorts shelves` not hiding in home feed in certain situations ([3481e01](https://github.com/anddea/revanced-patches/commit/3481e01a7c224d262ec7b23e1f132787dc3f838e))
* **YouTube - Shorts components:** Do not hide Shorts action buttons on app first launch ([f5cd017](https://github.com/anddea/revanced-patches/commit/f5cd0173a845352da7d4d5d13f5d545eaf8217b1))
* **YouTube - Shorts components:** Patch failing during building with certain patch selection ([a442ff3](https://github.com/anddea/revanced-patches/commit/a442ff38ca1a4ee9372fb4bf1bbdc8f8c67a1c20))
* **YouTube - SponsorBlock:** Fix create new segment crash on tablet custom roms ([58b5fbf](https://github.com/anddea/revanced-patches/commit/58b5fbfcc77d46831f61a3099fbf37c01ae2b2ba))
* **YouTube - Spoof streaming data:** Fix memory leak in `ByteArrayOutputStream` ([42d7bbe](https://github.com/anddea/revanced-patches/commit/42d7bbe8da244c73802e37cab646ccad590d7bdb))
* **YouTube - Spoof streaming data:** On `iOS` clients, livestreams always start from the beginning ([4e60bf5](https://github.com/anddea/revanced-patches/commit/4e60bf514bd5480e35bb102d2f4758f766b311a8))
* **YouTube - Spoof streaming data:** Videos end 1 second early on iOS client ([b2cc033](https://github.com/anddea/revanced-patches/commit/b2cc03320e934532425d852ac5832dffdfefb98c))
* **YouTube - Theme:** Splash background color not applied in latest YouTube client ([a8c4462](https://github.com/anddea/revanced-patches/commit/a8c446222b9a75e0c74af78dfe029334d8f3dfa0))
* **YouTube - Toolbar components:** `Hide voice search button` setting does not work ([cb6868a](https://github.com/anddea/revanced-patches/commit/cb6868a8eb46b75f4741ea58adb684aa9c37b4d3))
* **YouTube - Video playback:** Applying default video quality to Shorts causes the beginning of the shorts to get stuck in a loop ([9c4c56e](https://github.com/anddea/revanced-patches/commit/9c4c56eefa65b1c3f61e23cf78375272b33e679f))
* **YouTube - Video playback:** Correctly set default quality when changing from a low quality video ([8cbe976](https://github.com/anddea/revanced-patches/commit/8cbe9766a4f26aeee909a799b834c4c85efd7e9d))
* **YouTube - VideoInformation:** Channel name not fetched in YouTube 19.34.42 ([2e19453](https://github.com/anddea/revanced-patches/commit/2e194533eb9c7169fdbd6ec321422dca19d54a34))
* **YouTube - Visual preferences icons:** Add missing icons in the Manager ([a9b443a](https://github.com/anddea/revanced-patches/commit/a9b443a738ca6f94a98ee32d9cd7ad0837ce66a8))
* **YouTube & YouTube Music - Custom branding icon:** Patching fails in some environments when the path entered in the patch options contains uppercase letters ([786bc36](https://github.com/anddea/revanced-patches/commit/786bc36e2a99ae9b2c15c7659c3ac1f4c9ee26f6))
* **YouTube Music - Hide action bar components:** `Hide Download button` setting not working in YouTube Music 7.25.52 ([85dfb09](https://github.com/anddea/revanced-patches/commit/85dfb09521cff167e9029b25d48c9d84a33ed57b))
* **YouTube Music - SponsorBlock:** `Change segment behavior` and `About` sections are hidden in the settings ([176adb8](https://github.com/anddea/revanced-patches/commit/176adb89102f96c22e8a437d019c688df933e2dd))
* **YouTube Music - Spoof client:** Action bar not loading as of YouTube Music 7.17.51 ([943c288](https://github.com/anddea/revanced-patches/commit/943c28866ab7af53fb986b648c87f8baf0d67ff9))
* **YouTube Music - Visual preferences icons:** Custom branding icons did not work ([45fa7fd](https://github.com/anddea/revanced-patches/commit/45fa7fd9169218bd0cee46b8413aee7611212b0b))
* **YouTube Music:** App crashes when including `Hide action bar components` patch ([e7646e2](https://github.com/anddea/revanced-patches/commit/e7646e2410e6e622207ddf8b89011d3507f1ea30))
* **YouTube:** Splash screen background color does not change in dark mode if `Theme` patch is excluded ([28df1b4](https://github.com/anddea/revanced-patches/commit/28df1b4172262719fcc86b038e4a617bce0dc6e9))
* **YouTube:** When clicking on timestamps in comments, playback speed sometimes changes to 1.0x (unpatched YouTube bug) ([93c4bf8](https://github.com/anddea/revanced-patches/commit/93c4bf8fb63fe7f06f3908bc6e755c568f86667f))


### Code Refactoring

* Bump ReVanced Patcher & merge integrations ([7dde697](https://github.com/anddea/revanced-patches/commit/7dde697995b3fa02749eff52cf50d1f903fc54ef))


### Features

* **YouTube - Custom branding icon:** Add `YouTube Black` icon ([e706c5f](https://github.com/anddea/revanced-patches/commit/e706c5fc67c2318505ea1e5588437bba0040c85a))
* **YouTube - Custom branding icon:** Restrict the version that can use the patch option `Restore old splash animation` to 19.16.39 (deprecated) ([8589c5a](https://github.com/anddea/revanced-patches/commit/8589c5afc4b84ef680f56dee7b93ad3e93df9985))
* **YouTube - Navigation bar components:** Add `Disable translucent status bar` setting ([fe09dbc](https://github.com/anddea/revanced-patches/commit/fe09dbcece9324f224950cd784caabf2db64bf6c))
* **YouTube - Navigation bar components:** Add `Enable translucent status bar` setting (for YouTube 19.25+) ([2cf269b](https://github.com/anddea/revanced-patches/commit/2cf269bcda307b6546d7ab82d5fcd33bc8c0b329))
* **YouTube - Navigation bar components:** Add missing resource for Cairo notification icon (YouTube 19.34.42+) ([2982725](https://github.com/anddea/revanced-patches/commit/2982725d8a9fdd81280d9ba79425d0bd05b3431d))
* **YouTube - Navigation bar components:** Bring back`Enable translucent navigation bar` setting ([158f8da](https://github.com/anddea/revanced-patches/commit/158f8da6c7432c9df07a3b91d7c25f87ec14aaef))
* **YouTube - Navigation bar components:** Separate `Enable translucent navigation bar` setting into `Disable light translucent bar` and `Disable dark translucent bar` settings ([602de6e](https://github.com/anddea/revanced-patches/commit/602de6e9692c1af4ab892726305ce2e6d4a04f08))
* **YouTube - Overlay buttons:** Replace `Time-ordered playlist` button with `Play all` button ([5a15809](https://github.com/anddea/revanced-patches/commit/5a15809c96c4d6e988b196be8d0a85a828fe1d1b))
* **YouTube - Player components:** Add `Hide Chat summary in live chat` setting ([963dbe8](https://github.com/anddea/revanced-patches/commit/963dbe89970b64ff99d277bfada6c3dfb403f4bb))
* **YouTube - Remove background playback restrictions:** Add PiP mode support in Shorts ([4fc44b2](https://github.com/anddea/revanced-patches/commit/4fc44b2ba56c78aaa87b28396a0ef72e0e9fe3f9))
* **YouTube - Seekbar components:** Bring back `Enable Cairo seekbar` setting (for YouTube 19.23.40-19.32.36) ([fed8915](https://github.com/anddea/revanced-patches/commit/fed89158dd9dd63552362c580d4eebfd57715d68))
* **YouTube - Seekbar components:** Change default seekbar color to match new branding ([26d8ba6](https://github.com/anddea/revanced-patches/commit/26d8ba6c2bc2a81725bbf61a7bf3a4090175e156))
* **YouTube - Seekbar components:** Remove `Enable Cairo seekbar` setting, which is no longer needed (Enabled by default in YouTube 19.34.42) ([c12f4ae](https://github.com/anddea/revanced-patches/commit/c12f4aeddff61a1c2ac00c26c59777bd76e91f69))
* **YouTube - Shorts components:** Add `Change Shorts background repeat state` setting (YouTube 19.34.42+) ([84d6ccc](https://github.com/anddea/revanced-patches/commit/84d6ccc7cf738650bbfbf15b42fc5b1be02f3d98))
* **YouTube - Shorts components:** Add `Custom actions in toolbar` setting (YouTube 18.38.44+) ([6732b2b](https://github.com/anddea/revanced-patches/commit/6732b2b373b6e4208c2966f4ea262ebe49886f92))
* **YouTube - Shorts components:** Add `Custom actions` setting (YouTube 19.05.36+) ([ff5b527](https://github.com/anddea/revanced-patches/commit/ff5b5279d4c21eabeedaf2d6a1e8ae25871ae042))
* **YouTube - Shorts components:** Add `Restore old player layout` setting (YouTube 18.29.38 ~ 19.16.39) ([bf8afdd](https://github.com/anddea/revanced-patches/commit/bf8afddae275b9ef7568fb68398749d2b3f47941))
* **YouTube - Shorts components:** Add styles to custom actions dialog ([e95b064](https://github.com/anddea/revanced-patches/commit/e95b0643131bfe20ded2747734c34c603838812c))
* **YouTube - Spoof app version:** Add target version `19.26.42 - Disable Cairo icon in navigation and toolbar` and `19.33.37 - Restore old playback speed flyout panel` ([671e809](https://github.com/anddea/revanced-patches/commit/671e8098c516b05af82eb1609e6740e49d79838c))
* **YouTube - Spoof app version:** Remove obsolete `19.13.37` spoof target ([743999e](https://github.com/anddea/revanced-patches/commit/743999e864892f33ee4153950339edc8ffae2578))
* **YouTube - Spoof streaming data:** Add `iOS Compatibility mode` setting ([48b26eb](https://github.com/anddea/revanced-patches/commit/48b26eb9d2b5076248af96c2342fdcd7f29b8a51))
* **YouTube - Spoof streaming data:** Remove `Skip iOS livestream playback` setting (no longer needed) ([b5e507c](https://github.com/anddea/revanced-patches/commit/b5e507c7a3718843469f7e366f96a53d279c28a0))
* **YouTube - Spoof streaming data:** Rename the `iOS Compatibility mode` setting to `Skip iOS livestream playback` ([efbc77d](https://github.com/anddea/revanced-patches/commit/efbc77d6a0090cc15bec935aa993155cbf8bdd0c))
* **YouTube - Swipe controls:** Change the setting name `Enable watch panel gestures` to `Disable watch panel gestures`, and change the setting name `Enable swipe to change video` to `Disable swipe to change video` ([375cf3a](https://github.com/anddea/revanced-patches/commit/375cf3ad331c3823ee17cbea450f8e87510e58b0))
* **YouTube - Theme:** Add `Pale Blue`, `Pale Green`, `Pale Orange` light colors ([1bed931](https://github.com/anddea/revanced-patches/commit/1bed9310b7343f1d860c4738b512fce91ffc3895))
* **YouTube & YouTube Music - Settings:** Add `RVX settings summaries` to patch options ([6211b44](https://github.com/anddea/revanced-patches/commit/6211b448c9979218fe566c8c00e69c09ebe37790))
* **YouTube Music - Custom branding icon:** Delete old `Revancify Yellow` icon ([#893](https://github.com/anddea/revanced-patches/issues/893)) ([0c09f4d](https://github.com/anddea/revanced-patches/commit/0c09f4df563c57f9645506f04fb8ca8f1a399334))
* **YouTube Music - Hide action bar components:** Limit the available versions of the `Override Download action button` setting to 7.16.53 ([16ead35](https://github.com/anddea/revanced-patches/commit/16ead35768678e7ac4a3327635a2f6f3ecf6bce2))
* **YouTube Music - Hide ads:** Changed the default value of `Hide fullscreen ads` setting to off and added a warning to the setting ([d337d21](https://github.com/anddea/revanced-patches/commit/d337d2115ef78fd1b2c8d2fd2e528d913b7978e9))
* **YouTube Music - Hide player flyout menu:** Add `Hide Speed dial menu` setting ([42b6bd5](https://github.com/anddea/revanced-patches/commit/42b6bd5e994c3fc22457bf79bfbc55cd15de5734))
* **YouTube Music - Spoof client:** Add `Use old client` and `Default client` settings ([bb3bd2a](https://github.com/anddea/revanced-patches/commit/bb3bd2a9d799c0177ad39c8d59b0884c510b5864))
* **YouTube Music - Spoof client:** Limit support version to 7.16.53 and change default client preset ([20beb64](https://github.com/anddea/revanced-patches/commit/20beb648ae675e313ff099da4dbdf6d6b91e9285))
* **YouTube Music:** Add `Disable DRC audio` patch ([a3b458d](https://github.com/anddea/revanced-patches/commit/a3b458d50f769cd35d7e7b5ff9144aec0f8dc199))
* **YouTube Music:** Add `Spoof client` patch ([09c7967](https://github.com/anddea/revanced-patches/commit/09c796784cbd70fde471773d2ecb5f2123855b73))
* **YouTube Music:** Add `Spoof streaming data` patch ([ef14e5a](https://github.com/anddea/revanced-patches/commit/ef14e5acc93e9a9ad5d9eef861023f1d5623e4ff))
* **YouTube Music:** Support version `7.25.52` ([d8fac8b](https://github.com/anddea/revanced-patches/commit/d8fac8b82c5983efd8096f533e175befe4ba396a))
* **YouTube:** Support version `19.34.42` ([2018306](https://github.com/anddea/revanced-patches/commit/2018306d5f578ac9915f0a6001391999896fdacc))
* **YouTube:** Support version `19.38.41` ([756e02f](https://github.com/anddea/revanced-patches/commit/756e02f91a642936f5ab502dcfc33d05eff6eabd))
* **YouTube:** Support version `19.44.39` ([22419fd](https://github.com/anddea/revanced-patches/commit/22419fd9d53bd2234283423a8e9fec30b1fff3fc))


### BREAKING CHANGES

* Patches and Integrations are now merged

# [3.0.0-dev.8](https://github.com/anddea/revanced-patches/compare/v3.0.0-dev.7...v3.0.0-dev.8) (2024-12-23)


### Features

* **YouTube - Navigation bar components:** Add `Enable translucent status bar` setting (for YouTube 19.25+) ([2cf269b](https://github.com/anddea/revanced-patches/commit/2cf269bcda307b6546d7ab82d5fcd33bc8c0b329))

# [3.0.0-dev.7](https://github.com/anddea/revanced-patches/compare/v3.0.0-dev.6...v3.0.0-dev.7) (2024-12-23)


### Bug Fixes

* **Reddit - Hide ads:** `Hide ads` patch fails on `2024.17.0` ([8426f74](https://github.com/anddea/revanced-patches/commit/8426f7471e1a54963cb56131f3e1362068375d1b))
* **YouTube - Shorts components:** Patch failing during building with certain patch selection ([a442ff3](https://github.com/anddea/revanced-patches/commit/a442ff38ca1a4ee9372fb4bf1bbdc8f8c67a1c20))
* **YouTube - Toolbar components:** `Hide voice search button` setting does not work ([cb6868a](https://github.com/anddea/revanced-patches/commit/cb6868a8eb46b75f4741ea58adb684aa9c37b4d3))
* **YouTube Music:** App crashes when including `Hide action bar components` patch ([e7646e2](https://github.com/anddea/revanced-patches/commit/e7646e2410e6e622207ddf8b89011d3507f1ea30))


### Features

* **YouTube - Navigation bar components:** Bring back`Enable translucent navigation bar` setting ([158f8da](https://github.com/anddea/revanced-patches/commit/158f8da6c7432c9df07a3b91d7c25f87ec14aaef))
* **YouTube - Seekbar components:** Bring back `Enable Cairo seekbar` setting (for YouTube 19.23.40-19.32.36) ([fed8915](https://github.com/anddea/revanced-patches/commit/fed89158dd9dd63552362c580d4eebfd57715d68))
* **YouTube Music - Spoof client:** Limit support version to 7.16.53 and change default client preset ([20beb64](https://github.com/anddea/revanced-patches/commit/20beb648ae675e313ff099da4dbdf6d6b91e9285))

# [3.0.0-dev.6](https://github.com/anddea/revanced-patches/compare/v3.0.0-dev.5...v3.0.0-dev.6) (2024-12-21)


### Bug Fixes

* **YouTube - Custom branding icon:** Patch option `restoreOldSplashAnimation` not working in YouTube 19.32.39+ ([b81d32e](https://github.com/anddea/revanced-patches/commit/b81d32eea4ca5ba26c6294d9467f6823d2088ca0))
* **YouTube - Hide feed components:** `Hide carousel shelf` hiding in library in certain situations ([10e4667](https://github.com/anddea/revanced-patches/commit/10e466737ac09f4ab328d520c211a9b1a8e413ab))
* **YouTube - Miniplayer:** Use estimated maximum on screen size for devices with low density screens ([efeb5fb](https://github.com/anddea/revanced-patches/commit/efeb5fba02d660bfd3f19b59fc1ef21ba11ea062))
* **YouTube - Theme:** Splash background color not applied in latest YouTube client ([a8c4462](https://github.com/anddea/revanced-patches/commit/a8c446222b9a75e0c74af78dfe029334d8f3dfa0))
* **YouTube - Video playback:** Applying default video quality to Shorts causes the beginning of the shorts to get stuck in a loop ([9c4c56e](https://github.com/anddea/revanced-patches/commit/9c4c56eefa65b1c3f61e23cf78375272b33e679f))
* **YouTube Music - Hide action bar components:** `Hide Download button` setting not working in YouTube Music 7.25.52 ([85dfb09](https://github.com/anddea/revanced-patches/commit/85dfb09521cff167e9029b25d48c9d84a33ed57b))
* **YouTube Music - SponsorBlock:** `Change segment behavior` and `About` sections are hidden in the settings ([176adb8](https://github.com/anddea/revanced-patches/commit/176adb89102f96c22e8a437d019c688df933e2dd))
* **YouTube:** Splash screen background color does not change in dark mode if `Theme` patch is excluded ([28df1b4](https://github.com/anddea/revanced-patches/commit/28df1b4172262719fcc86b038e4a617bce0dc6e9))
* **YouTube:** When clicking on timestamps in comments, playback speed sometimes changes to 1.0x (unpatched YouTube bug) ([93c4bf8](https://github.com/anddea/revanced-patches/commit/93c4bf8fb63fe7f06f3908bc6e755c568f86667f))


### Features

* **YouTube - Navigation bar components:** Add `Disable translucent status bar` setting ([fe09dbc](https://github.com/anddea/revanced-patches/commit/fe09dbcece9324f224950cd784caabf2db64bf6c))
* **YouTube - Navigation bar components:** Separate `Enable translucent navigation bar` setting into `Disable light translucent bar` and `Disable dark translucent bar` settings ([602de6e](https://github.com/anddea/revanced-patches/commit/602de6e9692c1af4ab892726305ce2e6d4a04f08))
* **YouTube - Shorts components:** Add `Restore old player layout` setting (YouTube 18.29.38 ~ 19.16.39) ([bf8afdd](https://github.com/anddea/revanced-patches/commit/bf8afddae275b9ef7568fb68398749d2b3f47941))
* **YouTube - Shorts components:** Add styles to custom actions dialog ([e95b064](https://github.com/anddea/revanced-patches/commit/e95b0643131bfe20ded2747734c34c603838812c))
* **YouTube - Swipe controls:** Change the setting name `Enable watch panel gestures` to `Disable watch panel gestures`, and change the setting name `Enable swipe to change video` to `Disable swipe to change video` ([375cf3a](https://github.com/anddea/revanced-patches/commit/375cf3ad331c3823ee17cbea450f8e87510e58b0))
* **YouTube Music - Hide action bar components:** Limit the available versions of the `Override Download action button` setting to 7.16.53 ([16ead35](https://github.com/anddea/revanced-patches/commit/16ead35768678e7ac4a3327635a2f6f3ecf6bce2))
* **YouTube Music - Spoof client:** Add `Use old client` and `Default client` settings ([bb3bd2a](https://github.com/anddea/revanced-patches/commit/bb3bd2a9d799c0177ad39c8d59b0884c510b5864))
* **YouTube:** Support version `19.44.39` ([22419fd](https://github.com/anddea/revanced-patches/commit/22419fd9d53bd2234283423a8e9fec30b1fff3fc))

# [3.0.0-dev.5](https://github.com/anddea/revanced-patches/compare/v3.0.0-dev.4...v3.0.0-dev.5) (2024-12-17)


### Bug Fixes

* **YouTube - Enable gradient loading screen:** `Enable gradient loading screen` not working on YouTube 19.34.42+ ([d6b6a42](https://github.com/anddea/revanced-patches/commit/d6b6a427e31e3324163679735b7dceac0234460a))
* **YouTube - Hide ads:** Hide new type of featured promotions ([c1dadc0](https://github.com/anddea/revanced-patches/commit/c1dadc0e2b45149974d8a50c2d7de0e05e1537a2))
* **YouTube - Hide feed components:** `Hide carousel shelf` hiding in library in certain situations ([6323421](https://github.com/anddea/revanced-patches/commit/6323421d7c3a99c278258f19ca36a489b6345875))
* **YouTube - Hide feed components:** `Hide carousel shelf` not hiding in home feed in certain situations ([0c690b1](https://github.com/anddea/revanced-patches/commit/0c690b1ee732764588ef600f37097b662b11e902))
* **YouTube - Hide feed components:** New kind of community posts are not hidden ([a58ed6b](https://github.com/anddea/revanced-patches/commit/a58ed6b19727940f28b8e1d1247dcd742942495c))
* **YouTube - Hide player flyout menu:** `Sleep timer menu` always hidden in YouTube 19.34.42 ([fa42f5f](https://github.com/anddea/revanced-patches/commit/fa42f5f820772fddba720f9895a21b7f21c2182f))
* **YouTube - MaterialYou:** Theme not applied to notification dots in YouTube 19.34.42+ ([fd31d87](https://github.com/anddea/revanced-patches/commit/fd31d87ba5925305882d761f3455c05007988ddf))
* **YouTube - Player components:** `Hide seek message` not working on YouTube 19.34.42 ([8cb3b4b](https://github.com/anddea/revanced-patches/commit/8cb3b4b91ae9531824a124ae897b1d9729f8f340))
* **YouTube - Seekbar components:** `Custom seekbar color` not applied to gradient seekbar in YouTube 19.34.42 ([b3ac64c](https://github.com/anddea/revanced-patches/commit/b3ac64c05a44d8b7d035de94f2d9cec26d7514f3))
* **YouTube - Shorts components:** `Hide Shorts shelves` not hiding in home feed in certain situations ([3481e01](https://github.com/anddea/revanced-patches/commit/3481e01a7c224d262ec7b23e1f132787dc3f838e))
* **YouTube - Spoof streaming data:** On `iOS` clients, livestreams always start from the beginning ([4e60bf5](https://github.com/anddea/revanced-patches/commit/4e60bf514bd5480e35bb102d2f4758f766b311a8))
* **YouTube - Spoof streaming data:** Videos end 1 second early on iOS client ([b2cc033](https://github.com/anddea/revanced-patches/commit/b2cc03320e934532425d852ac5832dffdfefb98c))
* **YouTube - VideoInformation:** Channel name not fetched in YouTube 19.34.42 ([2e19453](https://github.com/anddea/revanced-patches/commit/2e194533eb9c7169fdbd6ec321422dca19d54a34))
* **YouTube & YouTube Music - Custom branding icon:** Patching fails in some environments when the path entered in the patch options contains uppercase letters ([786bc36](https://github.com/anddea/revanced-patches/commit/786bc36e2a99ae9b2c15c7659c3ac1f4c9ee26f6))
* **YouTube Music - Spoof client:** Action bar not loading as of YouTube Music 7.17.51 ([943c288](https://github.com/anddea/revanced-patches/commit/943c28866ab7af53fb986b648c87f8baf0d67ff9))


### Features

* **YouTube - Custom branding icon:** Add `YouTube Black` icon ([e706c5f](https://github.com/anddea/revanced-patches/commit/e706c5fc67c2318505ea1e5588437bba0040c85a))
* **YouTube - Custom branding icon:** Restrict the version that can use the patch option `Restore old splash animation` to 19.16.39 (deprecated) ([8589c5a](https://github.com/anddea/revanced-patches/commit/8589c5afc4b84ef680f56dee7b93ad3e93df9985))
* **YouTube - Navigation bar components:** Add missing resource for Cairo notification icon (YouTube 19.34.42+) ([2982725](https://github.com/anddea/revanced-patches/commit/2982725d8a9fdd81280d9ba79425d0bd05b3431d))
* **YouTube - Player components:** Add `Hide Chat summary in live chat` setting ([963dbe8](https://github.com/anddea/revanced-patches/commit/963dbe89970b64ff99d277bfada6c3dfb403f4bb))
* **YouTube - Remove background playback restrictions:** Add PiP mode support in Shorts ([4fc44b2](https://github.com/anddea/revanced-patches/commit/4fc44b2ba56c78aaa87b28396a0ef72e0e9fe3f9))
* **YouTube - Seekbar components:** Change default seekbar color to match new branding ([26d8ba6](https://github.com/anddea/revanced-patches/commit/26d8ba6c2bc2a81725bbf61a7bf3a4090175e156))
* **YouTube - Seekbar components:** Remove `Enable Cairo seekbar` setting, which is no longer needed (Enabled by default in YouTube 19.34.42) ([c12f4ae](https://github.com/anddea/revanced-patches/commit/c12f4aeddff61a1c2ac00c26c59777bd76e91f69))
* **YouTube - Shorts components:** Add `Change Shorts background repeat state` setting (YouTube 19.34.42+) ([84d6ccc](https://github.com/anddea/revanced-patches/commit/84d6ccc7cf738650bbfbf15b42fc5b1be02f3d98))
* **YouTube - Shorts components:** Add `Custom actions in toolbar` setting (YouTube 18.38.44+) ([6732b2b](https://github.com/anddea/revanced-patches/commit/6732b2b373b6e4208c2966f4ea262ebe49886f92))
* **YouTube - Shorts components:** Add `Custom actions` setting (YouTube 19.05.36+) ([ff5b527](https://github.com/anddea/revanced-patches/commit/ff5b5279d4c21eabeedaf2d6a1e8ae25871ae042))
* **YouTube - Spoof app version:** Add target version `19.26.42 - Disable Cairo icon in navigation and toolbar` and `19.33.37 - Restore old playback speed flyout panel` ([671e809](https://github.com/anddea/revanced-patches/commit/671e8098c516b05af82eb1609e6740e49d79838c))
* **YouTube - Spoof streaming data:** Remove `Skip iOS livestream playback` setting (no longer needed) ([b5e507c](https://github.com/anddea/revanced-patches/commit/b5e507c7a3718843469f7e366f96a53d279c28a0))
* **YouTube & YouTube Music - Settings:** Add `RVX settings summaries` to patch options ([6211b44](https://github.com/anddea/revanced-patches/commit/6211b448c9979218fe566c8c00e69c09ebe37790))
* **YouTube Music - Custom branding icon:** Delete old `Revancify Yellow` icon ([#893](https://github.com/anddea/revanced-patches/issues/893)) ([0c09f4d](https://github.com/anddea/revanced-patches/commit/0c09f4df563c57f9645506f04fb8ca8f1a399334))
* **YouTube Music - Hide player flyout menu:** Add `Hide Speed dial menu` setting ([42b6bd5](https://github.com/anddea/revanced-patches/commit/42b6bd5e994c3fc22457bf79bfbc55cd15de5734))
* **YouTube Music:** Add `Disable DRC audio` patch ([a3b458d](https://github.com/anddea/revanced-patches/commit/a3b458d50f769cd35d7e7b5ff9144aec0f8dc199))
* **YouTube Music:** Add `Spoof streaming data` patch ([ef14e5a](https://github.com/anddea/revanced-patches/commit/ef14e5acc93e9a9ad5d9eef861023f1d5623e4ff))
* **YouTube Music:** Support version `7.25.52` ([d8fac8b](https://github.com/anddea/revanced-patches/commit/d8fac8b82c5983efd8096f533e175befe4ba396a))
* **YouTube:** Support version `19.38.41` ([756e02f](https://github.com/anddea/revanced-patches/commit/756e02f91a642936f5ab502dcfc33d05eff6eabd))

# [3.0.0-dev.4](https://github.com/anddea/revanced-patches/compare/v3.0.0-dev.3...v3.0.0-dev.4) (2024-12-12)


### Bug Fixes

* **YouTube Music - Visual preferences icons:** Custom branding icons did not work ([45fa7fd](https://github.com/anddea/revanced-patches/commit/45fa7fd9169218bd0cee46b8413aee7611212b0b))

# [3.0.0-dev.3](https://github.com/anddea/revanced-patches/compare/v3.0.0-dev.2...v3.0.0-dev.3) (2024-12-12)


### Bug Fixes

* **YouTube - Overlay buttons:** Play all button did not work for all videos when using all content by time ascending ([e4e51f5](https://github.com/anddea/revanced-patches/commit/e4e51f583ebbf2986a1077860503e3e94c3a3f05))
* **YouTube - Seekbr components:** Reverse start and end colors for Cairo seekbar ([e9bd106](https://github.com/anddea/revanced-patches/commit/e9bd106114c1669426d10830b544d7936a0728a1))

# [3.0.0-dev.2](https://github.com/anddea/revanced-patches/compare/v3.0.0-dev.1...v3.0.0-dev.2) (2024-12-12)


### Bug Fixes

* **YouTube - Visual preferences icons:** Add missing icons in the Manager ([a9b443a](https://github.com/anddea/revanced-patches/commit/a9b443a738ca6f94a98ee32d9cd7ad0837ce66a8))

# [3.0.0-dev.1](https://github.com/anddea/revanced-patches/compare/v2.232.0-dev.1...v3.0.0-dev.1) (2024-12-11)


### Bug Fixes

* **YouTube - Return YouTube Dislike:** Show Shorts dislikes with new A/B button icons ([ad0d15e](https://github.com/anddea/revanced-patches/commit/ad0d15e832c0a51997c35780d880f1bcb2a8b495))
* **YouTube - Shorts components:** Do not hide Shorts action buttons on app first launch ([f5cd017](https://github.com/anddea/revanced-patches/commit/f5cd0173a845352da7d4d5d13f5d545eaf8217b1))
* **YouTube - SponsorBlock:** Fix create new segment crash on tablet custom roms ([58b5fbf](https://github.com/anddea/revanced-patches/commit/58b5fbfcc77d46831f61a3099fbf37c01ae2b2ba))
* **YouTube - Spoof streaming data:** Fix memory leak in `ByteArrayOutputStream` ([42d7bbe](https://github.com/anddea/revanced-patches/commit/42d7bbe8da244c73802e37cab646ccad590d7bdb))
* **YouTube - Video playback:** Correctly set default quality when changing from a low quality video ([8cbe976](https://github.com/anddea/revanced-patches/commit/8cbe9766a4f26aeee909a799b834c4c85efd7e9d))


### Code Refactoring

* Bump ReVanced Patcher & merge integrations ([7dde697](https://github.com/anddea/revanced-patches/commit/7dde697995b3fa02749eff52cf50d1f903fc54ef))


### Features

* **YouTube - Overlay buttons:** Replace `Time-ordered playlist` button with `Play all` button ([5a15809](https://github.com/anddea/revanced-patches/commit/5a15809c96c4d6e988b196be8d0a85a828fe1d1b))
* **YouTube - Spoof streaming data:** Rename the `iOS Compatibility mode` setting to `Skip iOS livestream playback` ([efbc77d](https://github.com/anddea/revanced-patches/commit/efbc77d6a0090cc15bec935aa993155cbf8bdd0c))
* **YouTube - Theme:** Add `Pale Blue`, `Pale Green`, `Pale Orange` light colors ([1bed931](https://github.com/anddea/revanced-patches/commit/1bed9310b7343f1d860c4738b512fce91ffc3895))
* **YouTube Music - Hide ads:** Changed the default value of `Hide fullscreen ads` setting to off and added a warning to the setting ([d337d21](https://github.com/anddea/revanced-patches/commit/d337d2115ef78fd1b2c8d2fd2e528d913b7978e9))
* **YouTube Music:** Add `Spoof client` patch ([09c7967](https://github.com/anddea/revanced-patches/commit/09c796784cbd70fde471773d2ecb5f2123855b73))
* **YouTube:** Support version `19.34.42` ([2018306](https://github.com/anddea/revanced-patches/commit/2018306d5f578ac9915f0a6001391999896fdacc))


### BREAKING CHANGES

* Patches and Integrations are now merged

# [2.232.0-dev.1](https://github.com/anddea/revanced-patches/compare/v2.231.0...v2.232.0-dev.1) (2024-11-10)


### Features

* **YouTube - Spoof app version:** Remove obsolete `19.13.37` spoof target ([743999e](https://github.com/anddea/revanced-patches/commit/743999e864892f33ee4153950339edc8ffae2578))
* **YouTube - Spoof streaming data:** Add `iOS Compatibility mode` setting ([48b26eb](https://github.com/anddea/revanced-patches/commit/48b26eb9d2b5076248af96c2342fdcd7f29b8a51))

# [2.231.0](https://github.com/anddea/revanced-patches/compare/v2.230.0...v2.231.0) (2024-11-07)


### Bug Fixes

* **YouTube - Overlay buttons:** Support A/B player layout ([a58c3df](https://github.com/anddea/revanced-patches/commit/a58c3dfbc6573adc56d7ea600bf66f5cb885ac73))
* **YouTube - Spoof app version:** Remove obsolete `17.33.42` spoof target ([1220449](https://github.com/anddea/revanced-patches/commit/1220449f2ac46f2dd5319441f82cc7de56e1efb6))


### Features

* **YouTube - Description components:** Add `Hide AI-generated video summary section` setting ([fef16e8](https://github.com/anddea/revanced-patches/commit/fef16e84d05be391b301e09d7958d685d4d9df38))
* **YouTube - Hide ads:** Add `Hide player shopping shelf` setting ([320aa48](https://github.com/anddea/revanced-patches/commit/320aa485f917ef612e12b5bca27a307c2961a57c))
* **YouTube - Hide feed components:** Add `Hide floating button` setting ([da4dd43](https://github.com/anddea/revanced-patches/commit/da4dd43bb1b3a493fb1f4480fca2f9471e431437))
* **YouTube - Seekbar components:** Add `Enable high quality thumbnails` setting ([a0476b5](https://github.com/anddea/revanced-patches/commit/a0476b59b5c724cc1da232df0757ee9797edf505))

# [2.231.0-dev.2](https://github.com/anddea/revanced-patches/compare/v2.231.0-dev.1...v2.231.0-dev.2) (2024-11-06)


### Bug Fixes

* **YouTube - Overlay buttons:** Support A/B player layout ([a58c3df](https://github.com/anddea/revanced-patches/commit/a58c3dfbc6573adc56d7ea600bf66f5cb885ac73))
* **YouTube - Spoof app version:** Remove obsolete `17.33.42` spoof target ([1220449](https://github.com/anddea/revanced-patches/commit/1220449f2ac46f2dd5319441f82cc7de56e1efb6))


### Features

* **YouTube - Description components:** Add `Hide AI-generated video summary section` setting ([fef16e8](https://github.com/anddea/revanced-patches/commit/fef16e84d05be391b301e09d7958d685d4d9df38))

# [2.231.0-dev.1](https://github.com/anddea/revanced-patches/compare/v2.230.0...v2.231.0-dev.1) (2024-10-29)


### Features

* **YouTube - Hide ads:** Add `Hide player shopping shelf` setting ([320aa48](https://github.com/anddea/revanced-patches/commit/320aa485f917ef612e12b5bca27a307c2961a57c))
* **YouTube - Hide feed components:** Add `Hide floating button` setting ([da4dd43](https://github.com/anddea/revanced-patches/commit/da4dd43bb1b3a493fb1f4480fca2f9471e431437))
* **YouTube - Seekbar components:** Add `Enable high quality thumbnails` setting ([a0476b5](https://github.com/anddea/revanced-patches/commit/a0476b59b5c724cc1da232df0757ee9797edf505))

# [2.230.0](https://github.com/anddea/revanced-patches/compare/v2.229.0...v2.230.0) (2024-10-29)


### Bug Fixes

* **YouTube - Custom branding icon:** Patch failed due to animation files when AFN is selected ([231a468](https://github.com/anddea/revanced-patches/commit/231a4686be7fe5b87690d9cf8c88fae5245971ef))
* **YouTube - Custom Shorts action buttons:** Low icon quality for `Cairo` option on YouTube 18.29.38 ([819189e](https://github.com/anddea/revanced-patches/commit/819189ed9e66e039c540a78c81c84f9b6bf96682))
* **YouTube - Hide feed components:** `Hide carousel shelf` setting sometimes hides the library shelf ([8c3a5d2](https://github.com/anddea/revanced-patches/commit/8c3a5d2fd08cdca5cf66324cc2a44b722e7062cc))
* **YouTube - Hide feed components:** `Hide Latest videos button` setting does not support tablets ([85397f8](https://github.com/anddea/revanced-patches/commit/85397f85d14e86c598f5df95d79cf8de22dfa891))
* **YouTube - Hook YouTube Music actions:** App crashes when first installed ([aee5a18](https://github.com/anddea/revanced-patches/commit/aee5a18b837c2f0d139a4a6f312d9df7f1b6de04))
* **YouTube - Player components:** The `Disable player popup panels` setting disables the engagement panel in Mix playlists on certain YouTube versions ([63c463c](https://github.com/anddea/revanced-patches/commit/63c463ca2bebd43c85e79609275f72bf4176f242))
* **YouTube - Settings:** `Search bar in settings` can't find `RYD` and `SponsorBlock` settings ([ab222a6](https://github.com/anddea/revanced-patches/commit/ab222a672317ec7d00d566b1ca655b7b5c9a78cd))
* **YouTube - Shorts components:** `Hide paused header` setting does not work ([6df82cf](https://github.com/anddea/revanced-patches/commit/6df82cfd72951867babd4e985f51098ff773f310))
* **YouTube - SponsorBlock:** The new segment window never showed up with Bold icons selected due to the missing drag handle ([c736841](https://github.com/anddea/revanced-patches/commit/c736841774e3b527871d6afe4b6d311a2bc2e573))
* **YouTube - Spoof streaming data:** Wrong register used ([ef1908f](https://github.com/anddea/revanced-patches/commit/ef1908ffd3554d787eb4dcc50995e2888a5f3fad))
* **YouTube & YouTube Music - GmsCore support:** Unimplemented service in GmsCore causes memory leak ([cca866b](https://github.com/anddea/revanced-patches/commit/cca866b218749dd55c52b0616c1d015135a44511))
* **YouTube Music - Custom branding icon:** Patch fails on certain versions ([1b8654a](https://github.com/anddea/revanced-patches/commit/1b8654a9779e0c1029da4b25430d6f0ef946f5e4))
* **YouTube Music - Disable Cairo splash animation:** Some versions are recognized as unpatchable even though they can be patched ([1e74ff9](https://github.com/anddea/revanced-patches/commit/1e74ff94811097370e4c0f0d05dc429601e8f05c))
* **YouTube Music - Player components:** `Hide Audio / Video toggle` setting not working in landscape mode ([e171e45](https://github.com/anddea/revanced-patches/commit/e171e452b1bc936079373afcaedeeb7f30394dec))
* **YouTube Music - Player components:** `Remember shuffle state` setting does not remember the correct state ([18482b2](https://github.com/anddea/revanced-patches/commit/18482b2e6b57d2eea95527a05e9d86674446c052))
* **YouTube Music - Player components:** Patches do not apply properly in certain versions ([db80b1d](https://github.com/anddea/revanced-patches/commit/db80b1d0dd30d0f19323541c9018ff5ab62dae2c))
* **YouTube Music - SponsorBlock:**   SponsorBlock does not skip segments at the beginning of a video when in the background ([e895e6f](https://github.com/anddea/revanced-patches/commit/e895e6f5c638df5e2233cc50dc82de9ccfe89df0))
* **YouTube Music - Spoof app version:** ListPreference sometimes selects wrong values ([ca3dba2](https://github.com/anddea/revanced-patches/commit/ca3dba27402448c8a89c3fc3fabb080f8315c303))


### Features

* **Custom branding icon:** Add `MMT Orange`, `MMT Pink`, `MMT Turquoise` ([e203ad1](https://github.com/anddea/revanced-patches/commit/e203ad159e8717a2042a978e1c6cee04fa8ce745))
* **YouTube - Change start page:** Add `Change start page type` setting ([251d5d7](https://github.com/anddea/revanced-patches/commit/251d5d726061aff08ebe190513e10862db7c4856))
* **YouTube - Custom Shorts action buttons:**  Add `Cairo` ([f3b6717](https://github.com/anddea/revanced-patches/commit/f3b67174da909ab07d4b04bef14d5d7ae672cc3b))
* **YouTube - Hide comments components:** Add `Hide highlighted search links` setting ([39ae3b0](https://github.com/anddea/revanced-patches/commit/39ae3b0072b1e2a8716777d146ba0b45ec555c3e))
* **YouTube - Hide feed components:** Add `Hide related videos` setting ([a82c9ba](https://github.com/anddea/revanced-patches/commit/a82c9bac56e875417e8d0632d5e4cb14a3e4c4aa))
* **YouTube - Hide feed components:** Add `Hide UPCOMING video` setting ([ec9d641](https://github.com/anddea/revanced-patches/commit/ec9d6419df2ed3bd13c4171a92216314202802a1))
* **YouTube - Hide feed components:** Remove `Hide UPCOMING video` setting ([55a6953](https://github.com/anddea/revanced-patches/commit/55a695395bff0903d34ca45593d3ff97609fe264))
* **YouTube - Hide player flyout menu:** Add `Hide 1080p Premium menu` setting ([3231f36](https://github.com/anddea/revanced-patches/commit/3231f3614da9a49ae3bdead139849992d6e85c95))
* **YouTube - Navigation bar components:** Add `Hide navigation bar` setting ([5936015](https://github.com/anddea/revanced-patches/commit/593601526bd10a6976d108d1d8689c44cf6331e9))
* **YouTube - Player components:** Add `Sanitize video subtitle` setting ([fc4e293](https://github.com/anddea/revanced-patches/commit/fc4e293afdfef4139ca8a1667c274efd7164ced1))
* **YouTube - Seekbar components:** Add `Disable seekbar chapters` setting ([a297e58](https://github.com/anddea/revanced-patches/commit/a297e58896c6d1bd968d5a33e993c3395321a908))
* **YouTube - Shorts Component:** Add `Disable Like button animation` setting ([f9709d3](https://github.com/anddea/revanced-patches/commit/f9709d3b5661abfe73b0ebc1273e8b521aa695be))
* **YouTube - Shorts components:** Add `Height percentage of empty space` setting ([b214aa5](https://github.com/anddea/revanced-patches/commit/b214aa5a8eed5a5929806f1ddbbd71bfc30effe6))
* **YouTube - Shorts components:** Add `Hide in channel` setting (Hide the Shorts shelf on the channel home tab) ([428616e](https://github.com/anddea/revanced-patches/commit/428616e2f1426e8128afab8f2b684e35cea3f1cb))
* **YouTube - Shorts components:** Add `Hide stickers` setting ([49cf0fd](https://github.com/anddea/revanced-patches/commit/49cf0fd5c1bf1289944b0e5e78444ae9c23ced60))
* **YouTube - Spoof app version:** Add target version `19.13.37 - Restores old style Rolling number animations` ([9d568e0](https://github.com/anddea/revanced-patches/commit/9d568e040bfe7c052e315179793c2f413bed08a7))
* **YouTube - Spoof app version:** Show the dialog when the app is first installed ([9fe964a](https://github.com/anddea/revanced-patches/commit/9fe964a5484b5e9b69b82a9d1128d6f43ed0052f))
* **YouTube - Swipe controls:** Add `Swipe sensitivity` settings ([ef594d0](https://github.com/anddea/revanced-patches/commit/ef594d09621e26a0b4824b7236d8915e0fedf5cf))
* **YouTube - Toolbar components:** Add `Hide YouTube Doodles` setting ([00c6730](https://github.com/anddea/revanced-patches/commit/00c6730ed977274a70bf8cdd75b3d12af6b9f485))
* **YouTube - Visual preferences icons:** Add `RVX Letters` and `RVX Letters Bold` icons for RVX setting ([de30230](https://github.com/anddea/revanced-patches/commit/de30230265b90de1c6ff93c3ec80155381c26ad0))
* **YouTube - Visual preferences icons:** Add `YT Alt` icon for RVX setting ([8bd264e](https://github.com/anddea/revanced-patches/commit/8bd264e783a982fcc6e6270e579b98f033e58c77))
* **YouTube & YouTube Music - GmsCore support:** Add patch option `Disable GmsService Broker` ([b24a63c](https://github.com/anddea/revanced-patches/commit/b24a63c54d946150db3b8181102034d48ed36187))
* **YouTube & YouTube Music - Hide settings menu:** Add switch preferences for each setting entry ([3c9e660](https://github.com/anddea/revanced-patches/commit/3c9e66083aebe89560ded83b36191cf0d73ffc09))
* **YouTube & YouTube Music - Return YouTube Dislike:** Add `Show estimated likes` setting ([00793d8](https://github.com/anddea/revanced-patches/commit/00793d87e1082d0adbf40f38d5cbd7057c68d6c7))
* **YouTube & YouTube Music - Return YouTube Username:** Add `Display format` setting ([aa617ea](https://github.com/anddea/revanced-patches/commit/aa617eaf1beddbabc9239e067027fa76e58378b3))
* **YouTube & YouTube Music:** Add `Return YouTube Username` patch ([3dbe9c4](https://github.com/anddea/revanced-patches/commit/3dbe9c49c984371bf89e8fc13a5acafa0ef83ce2))
* **YouTube Music - Navigation bar components:** Do not use hardcoded color, `Enable black navigation bar` setting is turned off ([2ba1bd5](https://github.com/anddea/revanced-patches/commit/2ba1bd5ee917f8145e207b9194daaa8acfaa839c))
* **YouTube Music - Settings:** Add `Open default app settings` setting ([71b11cf](https://github.com/anddea/revanced-patches/commit/71b11cf0c43439b130cb22331252c5940d9229cb))
* **YouTube Music - Spoof app version:** Add target version `7.16.53` ([f8bf95c](https://github.com/anddea/revanced-patches/commit/f8bf95cc61d79da1241ef76443d5580f347a60f4))
* **YouTube Music - Spoof app version:** App crashes when first installed ([1f36b4e](https://github.com/anddea/revanced-patches/commit/1f36b4e843510e74e52c404beeae193cd314db50))
* **YouTube:** Add `Hide shortcuts` patch ([2435c4f](https://github.com/anddea/revanced-patches/commit/2435c4f781596d0b370e8ca244a30dbdc793c696))
* **YouTube:** Add `Hook YouTube Music actions` patch ([72b61d1](https://github.com/anddea/revanced-patches/commit/72b61d1bc2bac38e38e9ae70a1e7b8a6d0fc03ee))


### Performance Improvements

* **YouTube - GmsCore support:** Improve performance by using hashsets ([1094160](https://github.com/anddea/revanced-patches/commit/10941604fe812b9fa9c965a183426745ed8519f1))

# [2.230.0-dev.6](https://github.com/anddea/revanced-patches/compare/v2.230.0-dev.5...v2.230.0-dev.6) (2024-10-24)


### Bug Fixes

* **YouTube - Hook YouTube Music actions:** App crashes when first installed ([aee5a18](https://github.com/anddea/revanced-patches/commit/aee5a18b837c2f0d139a4a6f312d9df7f1b6de04))
* **YouTube - SponsorBlock:** The new segment window never showed up with Bold icons selected due to the missing drag handle ([c736841](https://github.com/anddea/revanced-patches/commit/c736841774e3b527871d6afe4b6d311a2bc2e573))
* **YouTube - Spoof streaming data:** Wrong register used ([ef1908f](https://github.com/anddea/revanced-patches/commit/ef1908ffd3554d787eb4dcc50995e2888a5f3fad))
* **YouTube & YouTube Music - GmsCore support:** Unimplemented service in GmsCore causes memory leak ([cca866b](https://github.com/anddea/revanced-patches/commit/cca866b218749dd55c52b0616c1d015135a44511))
* **YouTube Music - Custom branding icon:** Patch fails on certain versions ([1b8654a](https://github.com/anddea/revanced-patches/commit/1b8654a9779e0c1029da4b25430d6f0ef946f5e4))


### Features

* **YouTube - Hide comments components:** Add `Hide highlighted search links` setting ([39ae3b0](https://github.com/anddea/revanced-patches/commit/39ae3b0072b1e2a8716777d146ba0b45ec555c3e))
* **YouTube - Hide feed components:** Remove `Hide UPCOMING video` setting ([55a6953](https://github.com/anddea/revanced-patches/commit/55a695395bff0903d34ca45593d3ff97609fe264))
* **YouTube - Player components:** Add `Sanitize video subtitle` setting ([fc4e293](https://github.com/anddea/revanced-patches/commit/fc4e293afdfef4139ca8a1667c274efd7164ced1))
* **YouTube - Shorts components:** Add `Hide in channel` setting (Hide the Shorts shelf on the channel home tab) ([428616e](https://github.com/anddea/revanced-patches/commit/428616e2f1426e8128afab8f2b684e35cea3f1cb))
* **YouTube - Spoof app version:** Show the dialog when the app is first installed ([9fe964a](https://github.com/anddea/revanced-patches/commit/9fe964a5484b5e9b69b82a9d1128d6f43ed0052f))
* **YouTube - Swipe controls:** Add `Swipe sensitivity` settings ([ef594d0](https://github.com/anddea/revanced-patches/commit/ef594d09621e26a0b4824b7236d8915e0fedf5cf))
* **YouTube & YouTube Music - GmsCore support:** Add patch option `Disable GmsService Broker` ([b24a63c](https://github.com/anddea/revanced-patches/commit/b24a63c54d946150db3b8181102034d48ed36187))
* **YouTube & YouTube Music - Return YouTube Username:** Add `Display format` setting ([aa617ea](https://github.com/anddea/revanced-patches/commit/aa617eaf1beddbabc9239e067027fa76e58378b3))
* **YouTube Music - Navigation bar components:** Do not use hardcoded color, `Enable black navigation bar` setting is turned off ([2ba1bd5](https://github.com/anddea/revanced-patches/commit/2ba1bd5ee917f8145e207b9194daaa8acfaa839c))
* **YouTube Music - Spoof app version:** App crashes when first installed ([1f36b4e](https://github.com/anddea/revanced-patches/commit/1f36b4e843510e74e52c404beeae193cd314db50))


### Performance Improvements

* **YouTube - GmsCore support:** Improve performance by using hashsets ([1094160](https://github.com/anddea/revanced-patches/commit/10941604fe812b9fa9c965a183426745ed8519f1))

# [2.230.0-dev.5](https://github.com/anddea/revanced-patches/compare/v2.230.0-dev.4...v2.230.0-dev.5) (2024-10-16)


### Bug Fixes

* **YouTube - Custom Shorts action buttons:** Low icon quality for `Cairo` option on YouTube 18.29.38 ([819189e](https://github.com/anddea/revanced-patches/commit/819189ed9e66e039c540a78c81c84f9b6bf96682))
* **YouTube Music - Player components:** `Hide Audio / Video toggle` setting not working in landscape mode ([e171e45](https://github.com/anddea/revanced-patches/commit/e171e452b1bc936079373afcaedeeb7f30394dec))
* **YouTube Music - Player components:** Patches do not apply properly in certain versions ([db80b1d](https://github.com/anddea/revanced-patches/commit/db80b1d0dd30d0f19323541c9018ff5ab62dae2c))
* **YouTube Music - Spoof app version:** ListPreference sometimes selects wrong values ([ca3dba2](https://github.com/anddea/revanced-patches/commit/ca3dba27402448c8a89c3fc3fabb080f8315c303))


### Features

* **YouTube - Hide player flyout menu:** Add `Hide 1080p Premium menu` setting ([3231f36](https://github.com/anddea/revanced-patches/commit/3231f3614da9a49ae3bdead139849992d6e85c95))
* **YouTube - Seekbar components:** Add `Disable seekbar chapters` setting ([a297e58](https://github.com/anddea/revanced-patches/commit/a297e58896c6d1bd968d5a33e993c3395321a908))
* **YouTube - Spoof app version:** Add target version `19.13.37 - Restores old style Rolling number animations` ([9d568e0](https://github.com/anddea/revanced-patches/commit/9d568e040bfe7c052e315179793c2f413bed08a7))
* **YouTube - Toolbar components:** Add `Hide YouTube Doodles` setting ([00c6730](https://github.com/anddea/revanced-patches/commit/00c6730ed977274a70bf8cdd75b3d12af6b9f485))
* **YouTube & YouTube Music - Hide settings menu:** Add switch preferences for each setting entry ([3c9e660](https://github.com/anddea/revanced-patches/commit/3c9e66083aebe89560ded83b36191cf0d73ffc09))
* **YouTube & YouTube Music - Return YouTube Dislike:** Add `Show estimated likes` setting ([00793d8](https://github.com/anddea/revanced-patches/commit/00793d87e1082d0adbf40f38d5cbd7057c68d6c7))
* **YouTube & YouTube Music:** Add `Return YouTube Username` patch ([3dbe9c4](https://github.com/anddea/revanced-patches/commit/3dbe9c49c984371bf89e8fc13a5acafa0ef83ce2))

# [2.230.0-dev.4](https://github.com/anddea/revanced-patches/compare/v2.230.0-dev.3...v2.230.0-dev.4) (2024-10-04)


### Bug Fixes

* **YouTube - Hide feed components:** `Hide Latest videos button` setting does not support tablets ([85397f8](https://github.com/anddea/revanced-patches/commit/85397f85d14e86c598f5df95d79cf8de22dfa891))
* **YouTube - Shorts components:** `Hide paused header` setting does not work ([6df82cf](https://github.com/anddea/revanced-patches/commit/6df82cfd72951867babd4e985f51098ff773f310))


### Features

* **YouTube - Visual preferences icons:** Add `RVX Letters` and `RVX Letters Bold` icons for RVX setting ([de30230](https://github.com/anddea/revanced-patches/commit/de30230265b90de1c6ff93c3ec80155381c26ad0))
* **YouTube Music - Spoof app version:** Add target version `7.16.53` ([f8bf95c](https://github.com/anddea/revanced-patches/commit/f8bf95cc61d79da1241ef76443d5580f347a60f4))

# [2.230.0-dev.3](https://github.com/anddea/revanced-patches/compare/v2.230.0-dev.2...v2.230.0-dev.3) (2024-10-02)


### Features

* **YouTube - Visual preferences icons:** Add `YT Alt` icon for RVX setting ([8bd264e](https://github.com/anddea/revanced-patches/commit/8bd264e783a982fcc6e6270e579b98f033e58c77))

# [2.230.0-dev.2](https://github.com/anddea/revanced-patches/compare/v2.230.0-dev.1...v2.230.0-dev.2) (2024-10-01)


### Bug Fixes

* **YouTube - Custom branding icon:** Patch failed due to animation files when AFN is selected ([231a468](https://github.com/anddea/revanced-patches/commit/231a4686be7fe5b87690d9cf8c88fae5245971ef))

# [2.230.0-dev.1](https://github.com/anddea/revanced-patches/compare/v2.229.0...v2.230.0-dev.1) (2024-09-30)


### Bug Fixes

* **YouTube - Hide feed components:** `Hide carousel shelf` setting sometimes hides the library shelf ([8c3a5d2](https://github.com/anddea/revanced-patches/commit/8c3a5d2fd08cdca5cf66324cc2a44b722e7062cc))
* **YouTube - Player components:** The `Disable player popup panels` setting disables the engagement panel in Mix playlists on certain YouTube versions ([63c463c](https://github.com/anddea/revanced-patches/commit/63c463ca2bebd43c85e79609275f72bf4176f242))
* **YouTube - Settings:** `Search bar in settings` can't find `RYD` and `SponsorBlock` settings ([ab222a6](https://github.com/anddea/revanced-patches/commit/ab222a672317ec7d00d566b1ca655b7b5c9a78cd))
* **YouTube Music - Disable Cairo splash animation:** Some versions are recognized as unpatchable even though they can be patched ([1e74ff9](https://github.com/anddea/revanced-patches/commit/1e74ff94811097370e4c0f0d05dc429601e8f05c))
* **YouTube Music - Player components:** `Remember shuffle state` setting does not remember the correct state ([18482b2](https://github.com/anddea/revanced-patches/commit/18482b2e6b57d2eea95527a05e9d86674446c052))
* **YouTube Music - SponsorBlock:**   SponsorBlock does not skip segments at the beginning of a video when in the background ([e895e6f](https://github.com/anddea/revanced-patches/commit/e895e6f5c638df5e2233cc50dc82de9ccfe89df0))


### Features

* **Custom branding icon:** Add `MMT Orange`, `MMT Pink`, `MMT Turquoise` ([e203ad1](https://github.com/anddea/revanced-patches/commit/e203ad159e8717a2042a978e1c6cee04fa8ce745))
* **YouTube - Change start page:** Add `Change start page type` setting ([251d5d7](https://github.com/anddea/revanced-patches/commit/251d5d726061aff08ebe190513e10862db7c4856))
* **YouTube - Custom Shorts action buttons:**  Add `Cairo` ([f3b6717](https://github.com/anddea/revanced-patches/commit/f3b67174da909ab07d4b04bef14d5d7ae672cc3b))
* **YouTube - Hide feed components:** Add `Hide related videos` setting ([a82c9ba](https://github.com/anddea/revanced-patches/commit/a82c9bac56e875417e8d0632d5e4cb14a3e4c4aa))
* **YouTube - Hide feed components:** Add `Hide UPCOMING video` setting ([ec9d641](https://github.com/anddea/revanced-patches/commit/ec9d6419df2ed3bd13c4171a92216314202802a1))
* **YouTube - Navigation bar components:** Add `Hide navigation bar` setting ([5936015](https://github.com/anddea/revanced-patches/commit/593601526bd10a6976d108d1d8689c44cf6331e9))
* **YouTube - Shorts Component:** Add `Disable Like button animation` setting ([f9709d3](https://github.com/anddea/revanced-patches/commit/f9709d3b5661abfe73b0ebc1273e8b521aa695be))
* **YouTube - Shorts components:** Add `Height percentage of empty space` setting ([b214aa5](https://github.com/anddea/revanced-patches/commit/b214aa5a8eed5a5929806f1ddbbd71bfc30effe6))
* **YouTube - Shorts components:** Add `Hide stickers` setting ([49cf0fd](https://github.com/anddea/revanced-patches/commit/49cf0fd5c1bf1289944b0e5e78444ae9c23ced60))
* **YouTube Music - Settings:** Add `Open default app settings` setting ([71b11cf](https://github.com/anddea/revanced-patches/commit/71b11cf0c43439b130cb22331252c5940d9229cb))
* **YouTube:** Add `Hide shortcuts` patch ([2435c4f](https://github.com/anddea/revanced-patches/commit/2435c4f781596d0b370e8ca244a30dbdc793c696))
* **YouTube:** Add `Hook YouTube Music actions` patch ([72b61d1](https://github.com/anddea/revanced-patches/commit/72b61d1bc2bac38e38e9ae70a1e7b8a6d0fc03ee))

# [2.229.0](https://github.com/anddea/revanced-patches/compare/v2.228.0...v2.229.0) (2024-09-30)


### Bug Fixes

* Revert bump dependencies ([d8f988b](https://github.com/anddea/revanced-patches/commit/d8f988bd955f31bd6c4874454585a32d666f942e))
* **YouTube - Disable force auto captions:** Patch doesn't work with Shorts ([a01edc8](https://github.com/anddea/revanced-patches/commit/a01edc84ef41134f5b63b9c84e36ecf20b37bd36))
* **YouTube Music - Disable auto captions:** Captions cannot be changed when `Disable forced auto captions` is turned on ([ec8d633](https://github.com/anddea/revanced-patches/commit/ec8d63331c5701979f89be90cf5cdfb746e02905))
* **YouTube Music - GmsCore support:** Can't share Stories to Facebook, Instagram and Snapchat ([01ec72a](https://github.com/anddea/revanced-patches/commit/01ec72a993391d31be06783d2a11a787412dc245))
* **YouTube Music - SponsorBlock:** SponsorBlock segments at the end of a song cause the player to get stuck ([d986a01](https://github.com/anddea/revanced-patches/commit/d986a0166eb925ec334afdf68dee706e8a3337f6))
* **YouTube Music:** Patch failed because of some missing strings ([29a3874](https://github.com/anddea/revanced-patches/commit/29a38742cd8a72357c2a4f2de42e97effbd11e23))


### Features

* **Hide ads:** Remove `Close fullscreen ads` setting ([5dc3f7a](https://github.com/anddea/revanced-patches/commit/5dc3f7a4a8d80140fcef4d2a89b8ae101e3441b7))
* **YouTube - Custom branding icon:** New themed icon for `Xisr Yellow` ([#831](https://github.com/anddea/revanced-patches/issues/831)) ([ac08786](https://github.com/anddea/revanced-patches/commit/ac08786e3248f8d8a994b3941237e515396fd578))
* **YouTube - Hide ads:** Add `Hide promotion alert banner` setting ([2350d94](https://github.com/anddea/revanced-patches/commit/2350d94136b22403b7aecc6aa91d6db687bb7d4b))
* **YouTube - Hide feed components:** Add `Hide expandable shelves` setting ([482d48d](https://github.com/anddea/revanced-patches/commit/482d48d6a495302c14be0926e753548901bd0358))
* **YouTube - Hide feed components:** Selectively hide video by views for Home / Subscription / Search ([c842248](https://github.com/anddea/revanced-patches/commit/c842248e074399350ea73c1067bf1d5bc1f6da42))
* **YouTube - Hide player flyout menu:** Restore `Hide Ambient mode menu` setting ([d99bdef](https://github.com/anddea/revanced-patches/commit/d99bdefeb4ef477c5277b00d2c64497858604b68))
* **YouTube - Overlay buttons:** Add an option to select a different downloader on long press ([6f47b80](https://github.com/anddea/revanced-patches/commit/6f47b80d89abf9ce4b786a9eb7fa3f8db7257edc))
* **YouTube - Player components:** Add `Disable switch mix playlists` setting ([5d8650f](https://github.com/anddea/revanced-patches/commit/5d8650f14d8935ecaf670689e4c8f24042022dc1))
* **YouTube - Seekbar components:** Add patch options to set Cairo seekbar colors ([b956855](https://github.com/anddea/revanced-patches/commit/b956855183f3f6c85a41e0d3812da6ff71ec8157))
* **YouTube - SponsorBlock:** Add patch option to select new segment window alignment ([28fc1d5](https://github.com/anddea/revanced-patches/commit/28fc1d5527181a123129439a3384335a28c98346))
* **YouTube - SponsorBlock:** Make new segment window draggable ([fd5b5e6](https://github.com/anddea/revanced-patches/commit/fd5b5e68a3dde895baa212e805293f0e3f57a1b6))
* **YouTube - Video playback:** Add `Disable playback speed for music` setting ([b77e952](https://github.com/anddea/revanced-patches/commit/b77e9524ef4d8ab6d573e77c516a596ad5ac4652))
* **YouTube - Video playback:** Add `Disable VP9 codec` setting ([559236b](https://github.com/anddea/revanced-patches/commit/559236b9681b24c22901c4a7b1d8df7c2e48de7e))
* **YouTube Music - Custom branding icon:** Add patch option `RestoreOldSplashIcon` ([e272302](https://github.com/anddea/revanced-patches/commit/e27230246fdf82a35fe035f57a3cc02c16b75664))
* **YouTube Music - Custom branding icon:** Update monochrome icon for `afn_red` & `afn_blue` ([88c4da1](https://github.com/anddea/revanced-patches/commit/88c4da1306a99d919ad3b092de937a8800d8c317))
* **YouTube Music - Hide ads:** Add `Hide promotion alert banner` setting ([ca6263c](https://github.com/anddea/revanced-patches/commit/ca6263c18f823507c55d77e15a1aeb268ab90352))
* **YouTube Music:** Add support version `6.20.51` ([6d89cb0](https://github.com/anddea/revanced-patches/commit/6d89cb09228a5dd30bdc00caa040361c84a48032))
* **YouTube Music:** Add support versions `7.16.53` ~ `7.17.51` ([390cabe](https://github.com/anddea/revanced-patches/commit/390cabeff02871b89cd3440de148a82008235f08))
* **YouTube Music:** Drop support version `7.17.51` ([f49cd50](https://github.com/anddea/revanced-patches/commit/f49cd5068b6bf6827353d5c11c9b1e05eaf5f776))
* **YouTube Music:** Rename `Enable Cairo splash animation` to `Disable Cairo splash animation` ([37373c9](https://github.com/anddea/revanced-patches/commit/37373c95f571545e220f125ea8645ade3459e045))

# [2.229.0-dev.7](https://github.com/anddea/revanced-patches/compare/v2.229.0-dev.6...v2.229.0-dev.7) (2024-09-19)


### Features

* **YouTube - SponsorBlock:** Add patch option to select new segment window alignment ([28fc1d5](https://github.com/anddea/revanced-patches/commit/28fc1d5527181a123129439a3384335a28c98346))

# [2.229.0-dev.6](https://github.com/anddea/revanced-patches/compare/v2.229.0-dev.5...v2.229.0-dev.6) (2024-09-17)


### Features

* **YouTube - Custom branding icon:** New themed icon for `Xisr Yellow` ([#831](https://github.com/anddea/revanced-patches/issues/831)) ([ac08786](https://github.com/anddea/revanced-patches/commit/ac08786e3248f8d8a994b3941237e515396fd578))
* **YouTube - Seekbar components:** Add patch options to set Cairo seekbar colors ([b956855](https://github.com/anddea/revanced-patches/commit/b956855183f3f6c85a41e0d3812da6ff71ec8157))
* **YouTube - SponsorBlock:** Make new segment window draggable ([fd5b5e6](https://github.com/anddea/revanced-patches/commit/fd5b5e68a3dde895baa212e805293f0e3f57a1b6))

# [2.229.0-dev.5](https://github.com/anddea/revanced-patches/compare/v2.229.0-dev.4...v2.229.0-dev.5) (2024-09-16)


### Bug Fixes

* **YouTube Music - Disable auto captions:** Captions cannot be changed when `Disable forced auto captions` is turned on ([ec8d633](https://github.com/anddea/revanced-patches/commit/ec8d63331c5701979f89be90cf5cdfb746e02905))
* **YouTube Music - GmsCore support:** Can't share Stories to Facebook, Instagram and Snapchat ([01ec72a](https://github.com/anddea/revanced-patches/commit/01ec72a993391d31be06783d2a11a787412dc245))


### Features

* **Hide ads:** Remove `Close fullscreen ads` setting ([5dc3f7a](https://github.com/anddea/revanced-patches/commit/5dc3f7a4a8d80140fcef4d2a89b8ae101e3441b7))
* **YouTube - Hide feed components:** Add `Hide expandable shelves` setting ([482d48d](https://github.com/anddea/revanced-patches/commit/482d48d6a495302c14be0926e753548901bd0358))
* **YouTube - Hide feed components:** Selectively hide video by views for Home / Subscription / Search ([c842248](https://github.com/anddea/revanced-patches/commit/c842248e074399350ea73c1067bf1d5bc1f6da42))
* **YouTube - Video playback:** Add `Disable VP9 codec` setting ([559236b](https://github.com/anddea/revanced-patches/commit/559236b9681b24c22901c4a7b1d8df7c2e48de7e))
* **YouTube Music - Custom branding icon:** Update monochrome icon for `afn_red` & `afn_blue` ([88c4da1](https://github.com/anddea/revanced-patches/commit/88c4da1306a99d919ad3b092de937a8800d8c317))
* **YouTube Music:** Add support version `6.20.51` ([6d89cb0](https://github.com/anddea/revanced-patches/commit/6d89cb09228a5dd30bdc00caa040361c84a48032))
* **YouTube Music:** Drop support version `7.17.51` ([f49cd50](https://github.com/anddea/revanced-patches/commit/f49cd5068b6bf6827353d5c11c9b1e05eaf5f776))

# [2.229.0-dev.4](https://github.com/anddea/revanced-patches/compare/v2.229.0-dev.3...v2.229.0-dev.4) (2024-09-09)


### Features

* **YouTube - Overlay buttons:** Add an option to select a different downloader on long press ([6f47b80](https://github.com/anddea/revanced-patches/commit/6f47b80d89abf9ce4b786a9eb7fa3f8db7257edc))
* **YouTube Music - Custom branding icon:** Add patch option `RestoreOldSplashIcon` ([e272302](https://github.com/anddea/revanced-patches/commit/e27230246fdf82a35fe035f57a3cc02c16b75664))
* **YouTube Music:** Rename `Enable Cairo splash animation` to `Disable Cairo splash animation` ([37373c9](https://github.com/anddea/revanced-patches/commit/37373c95f571545e220f125ea8645ade3459e045))

# [2.229.0-dev.3](https://github.com/anddea/revanced-patches/compare/v2.229.0-dev.2...v2.229.0-dev.3) (2024-09-06)


### Bug Fixes

* **YouTube Music:** Patch failed because of some missing strings ([29a3874](https://github.com/anddea/revanced-patches/commit/29a38742cd8a72357c2a4f2de42e97effbd11e23))

# [2.229.0-dev.2](https://github.com/anddea/revanced-patches/compare/v2.229.0-dev.1...v2.229.0-dev.2) (2024-09-06)


### Bug Fixes

* Revert bump dependencies ([d8f988b](https://github.com/anddea/revanced-patches/commit/d8f988bd955f31bd6c4874454585a32d666f942e))

# [2.229.0-dev.1](https://github.com/anddea/revanced-patches/compare/v2.228.0...v2.229.0-dev.1) (2024-09-06)


### Bug Fixes

* **YouTube - Disable force auto captions:** Patch doesn't work with Shorts ([a01edc8](https://github.com/anddea/revanced-patches/commit/a01edc84ef41134f5b63b9c84e36ecf20b37bd36))
* **YouTube Music - SponsorBlock:** SponsorBlock segments at the end of a song cause the player to get stuck ([d986a01](https://github.com/anddea/revanced-patches/commit/d986a0166eb925ec334afdf68dee706e8a3337f6))


### Features

* **YouTube - Hide ads:** Add `Hide promotion alert banner` setting ([2350d94](https://github.com/anddea/revanced-patches/commit/2350d94136b22403b7aecc6aa91d6db687bb7d4b))
* **YouTube - Hide player flyout menu:** Restore `Hide Ambient mode menu` setting ([d99bdef](https://github.com/anddea/revanced-patches/commit/d99bdefeb4ef477c5277b00d2c64497858604b68))
* **YouTube - Player components:** Add `Disable switch mix playlists` setting ([5d8650f](https://github.com/anddea/revanced-patches/commit/5d8650f14d8935ecaf670689e4c8f24042022dc1))
* **YouTube - Video playback:** Add `Disable playback speed for music` setting ([b77e952](https://github.com/anddea/revanced-patches/commit/b77e9524ef4d8ab6d573e77c516a596ad5ac4652))
* **YouTube Music - Hide ads:** Add `Hide promotion alert banner` setting ([ca6263c](https://github.com/anddea/revanced-patches/commit/ca6263c18f823507c55d77e15a1aeb268ab90352))
* **YouTube Music:** Add support versions `7.16.53` ~ `7.17.51` ([390cabe](https://github.com/anddea/revanced-patches/commit/390cabeff02871b89cd3440de148a82008235f08))

# [2.228.0](https://github.com/anddea/revanced-patches/compare/v2.227.0...v2.228.0) (2024-09-05)


### Bug Fixes

* **YouTube - Client spoof:** Some side effects of iOS client ([823711e](https://github.com/anddea/revanced-patches/commit/823711e84bc95b88faa620690ee0fb0960b93808))
* **YouTube - Custom branding icon:** Patch failed for some icons ([97bc461](https://github.com/anddea/revanced-patches/commit/97bc461be57e5ed4f37dd56b3df19cfb933b4d39))
* **YouTube - Custom branding:** Fix patch error regarding `Xisr Yellow` ([dae0a79](https://github.com/anddea/revanced-patches/commit/dae0a793acd2c50e8bda2c8809d3e377101d8c41))
* **YouTube - Custom Branding:** Fixed broken splash animation for `Xisr Yellow` ([#758](https://github.com/anddea/revanced-patches/issues/758)) ([b5ea4b1](https://github.com/anddea/revanced-patches/commit/b5ea4b1f41a43d8ab473bea0212d7f42564dd5b5))
* **YouTube - Disable auto captions:** Turning on `Disable forced auto captions` will disable subtitles ([f4dc6d3](https://github.com/anddea/revanced-patches/commit/f4dc6d39b75a61ae954cc7657551535499826f5f))
* **YouTube - Hide feed components:** Sometimes `Hide carousel shelf` setting doesn't work ([f53ce46](https://github.com/anddea/revanced-patches/commit/f53ce46c1461ac8699af767f03f92a20e7c1ed65))
* **YouTube - Hook download actions:** `Override playlist download button` setting does not work in `Download playlist` menu of flyout panel ([2c4d8c3](https://github.com/anddea/revanced-patches/commit/2c4d8c315cae4339331398f708362c4c4e8343fa))
* **YouTube - Hook download actions:** Video download button was not responding ([fa53ea5](https://github.com/anddea/revanced-patches/commit/fa53ea58b6011eb0627d48f6f8bc85d9092b26f3))
* **YouTube - Overlay buttons:** `Always repeat` button doesn't work when the video is minimized ([e03741f](https://github.com/anddea/revanced-patches/commit/e03741f0ac8073186f993a76495ccc86bde1a092))
* **YouTube - Overlay buttons:** Removed unused `Experimental flags` section ([d96ee79](https://github.com/anddea/revanced-patches/commit/d96ee7945b5f97b3e3d4fe94ff5a32f0ec75c8c7))
* **YouTube - Settings:** Update default values for "Hide low views video", "Spoof streaming data" and BottomMargin of "Overlay buttons" ([9bb8ceb](https://github.com/anddea/revanced-patches/commit/9bb8ceb65d4b43e707e7aec8d37b92190df3cbbf))
* **YouTube - SponsorBlock:** Improve create segment manual seek accuracy ([f0cefa8](https://github.com/anddea/revanced-patches/commit/f0cefa85a4288bda0e3f7324629f1c2a0bcc7839))
* **YouTube - Spoof client:** Change default values ([b60c09a](https://github.com/anddea/revanced-patches/commit/b60c09afb2f7d6faa899cc0dee8e063989d25a90))
* **YouTube - Spoof client:** Fix background playback issue with livestream on iOS clients ([0ef9a65](https://github.com/anddea/revanced-patches/commit/0ef9a655ce4a5f4ba5cd72ff3138b7e7d03b2613))
* **YouTube - Spoof client:** Partial fix for watch history issue of brand accounts on iOS clients ([2294ffb](https://github.com/anddea/revanced-patches/commit/2294ffb1640661e4421887eef8b3bd6ddff49fc1))
* **YouTube - Spoof streaming data:** App crashes when loading ads in Shorts ([e3e6a31](https://github.com/anddea/revanced-patches/commit/e3e6a311299d9496e95818a69e7b4867f7da07d9))
* **YouTube - Spoof streaming data:** Display spoofing side effects option ([7fcced7](https://github.com/anddea/revanced-patches/commit/7fcced78cbe85caa898b94b27b5ad151c5ff6e26))
* **YouTube - Toolbar components:** Turning on the `Hide voice search button` setting makes the margin of the searchbar 0 ([ca02dba](https://github.com/anddea/revanced-patches/commit/ca02dba30710decc4ddea07318e72a9966124665))
* **YouTube - Translations:** Fix `Italian` translations ([#796](https://github.com/anddea/revanced-patches/issues/796)) ([66f0d1b](https://github.com/anddea/revanced-patches/commit/66f0d1bfd839c0f597e577856bc9e2537ae2e9a3))
* **YouTube - Translations:** Update Italian translation ([936c740](https://github.com/anddea/revanced-patches/commit/936c74067d896cc779fc15eec61116eb20862f09))
* **YouTube - Video information:** App crash when casting ([ea08ad8](https://github.com/anddea/revanced-patches/commit/ea08ad8845a6b32b1a47995ed607e952c30630a5))
* **YouTube - Video playback:** Update the option to disable toasts when changing the default values ([4d69bbb](https://github.com/anddea/revanced-patches/commit/4d69bbb6cced058650f7917bb1c74db3be90f2fa))
* **YouTube Music - GmsCore support:** `Open GmsCore` setting is not added if user only includes `GmsCore support` patch ([697ef75](https://github.com/anddea/revanced-patches/commit/697ef758c940c7d6e6fc2c3fe0ced98234807e77))
* **YouTube Music - GmsCore support:** YT Music crashes when using the `Open GmsCore` setting ([ea869f4](https://github.com/anddea/revanced-patches/commit/ea869f477841aa74bcab62d73674ecea7ae11519))
* **YouTube Music - Sanitize sharing links:** Tracking parameters are not removed from the system share panel ([5774c2d](https://github.com/anddea/revanced-patches/commit/5774c2d3d98781a6ba871f39383ee56f82eb3fbe))
* **YouTube:** `Overlay buttons` patch fails ([09c8cc5](https://github.com/anddea/revanced-patches/commit/09c8cc5e3d2f315ce1d5182341ea7ff34633495d))


### Features

* **Custom Branding Icons:** Change default icon to `Revancify Yellow` ([#752](https://github.com/anddea/revanced-patches/issues/752)) ([60163db](https://github.com/anddea/revanced-patches/commit/60163dbde9d90035763ed66827515485393e6b4d))
* Merge RVX v4.12.1-dev.1 ([#791](https://github.com/anddea/revanced-patches/issues/791)) ([de1ddcf](https://github.com/anddea/revanced-patches/commit/de1ddcfe050660c044f68e2610590d94eff45b10))
* Merge v4.13.1-dev.3 ([59f0424](https://github.com/anddea/revanced-patches/commit/59f0424e8b43833e4728b570b88c2f1aef1d8926))
* **YouTube - Default Quality & Speed:** Add an option to disable toasts when changing the default values ([cc95f31](https://github.com/anddea/revanced-patches/commit/cc95f316485fe1759621b37471980c0ffe14d7cd))
* **YouTube - Description components:** Add `Hide Contents section` setting ([e8358ff](https://github.com/anddea/revanced-patches/commit/e8358ffc680693e2923e3c03933b9fcfb0874eb7))
* **YouTube - Download Playlist Button:** Add playlist download button ([#761](https://github.com/anddea/revanced-patches/issues/761)) ([449d45a](https://github.com/anddea/revanced-patches/commit/449d45aaff4be67937a89c177f3e6ee8b8e5d489))
* **YouTube - Hide feed components:** Add syntax to match whole keywords and not substrings ([8ac266d](https://github.com/anddea/revanced-patches/commit/8ac266dd7679bd69af8f95faf816c6bdcc8b2e71))
* **YouTube - Hide player flyout menu:** Remove `Hide Ambient mode menu` setting ([62f94f5](https://github.com/anddea/revanced-patches/commit/62f94f50b03dd1dc3b99116f31089c91b65c23e9))
* **YouTube - Hook download actions:** Add package field in `Hook download actions` patch ([d32838a](https://github.com/anddea/revanced-patches/commit/d32838acf3f36bd01e5745516c993d9c69014b87))
* **YouTube - Overlay buttons:** Add `Collapse` button and update thin-type overlay button icons ([ac90242](https://github.com/anddea/revanced-patches/commit/ac902425787b1d5786f4b6034ca1185e4074d0ba))
* **YouTube - Overlay buttons:** Add patch option `Change top buttons` ([504a1fe](https://github.com/anddea/revanced-patches/commit/504a1fe46ae97b7b328c4245941c69be698bb4f3))
* **YouTube - Player components:** Add `Hide zoom overlay` setting ([00640e6](https://github.com/anddea/revanced-patches/commit/00640e661753802439dfba65827307e7e703fb14))
* **YouTube - Settings:** Show categories while searching settings ([177b016](https://github.com/anddea/revanced-patches/commit/177b016c5918ebe3778135c6eab235e7841ebb65))
* **YouTube - Shorts components:** Add `Hide Use this sound button` setting ([aec5326](https://github.com/anddea/revanced-patches/commit/aec5326712262a8a16545a0ef1621a7c77eaa243))
* **YouTube - Shorts components:** Add settings - `Hide floating button`, `Hide Trends button`, `Hide Use template button` ([b9f0bd8](https://github.com/anddea/revanced-patches/commit/b9f0bd8ee2b714f9b3219edcff2b7abc50efb7af))
* **YouTube - Shorts components:** Clarify the description of some settings ([53b690c](https://github.com/anddea/revanced-patches/commit/53b690ca1ea02106e273ccd616dd163f8a2189e6))
* **YouTube - Shorts components:** Move `Change Shorts repeat state` setting to `Experimental Flags` ([112060a](https://github.com/anddea/revanced-patches/commit/112060a75316b293671f1cec07730d7a05ad3a33))
* **YouTube - Spoof client:** Allow forcing AVC codec with iOS ([beb94d1](https://github.com/anddea/revanced-patches/commit/beb94d1d5cecf039c2ede7cdf2c8199a5739b0b9))
* **YouTube & Music - Custom branding icon:** Rename `Revancify Yellow` To `Xisr Yellow` ([#756](https://github.com/anddea/revanced-patches/issues/756)) ([26d7deb](https://github.com/anddea/revanced-patches/commit/26d7debb8d40013b65b66ac1d56f13c01755ea23))
* **YouTube & Music - Custom branding icon:** Update `Xisr Yellow` icon ([#755](https://github.com/anddea/revanced-patches/issues/755)) ([c1dfd1f](https://github.com/anddea/revanced-patches/commit/c1dfd1f20b777828f57c69bebb9d1f85190f8c7c))
* **YouTube Music - Hide layout components:** Add `Hide settings menu` setting ([78b61dc](https://github.com/anddea/revanced-patches/commit/78b61dc799c4a3106a6800b176f464b8465b27d7))
* **YouTube Music - Player components:** Add settings `Disable miniplayer gesture`, `Disable player gesture` ([0bf84f9](https://github.com/anddea/revanced-patches/commit/0bf84f9d4cf3cad63b4cb6adbac1334be966e5ed))
* **YouTube Music - Video playback:** Add an option to disable toasts when changing the default values ([a663655](https://github.com/anddea/revanced-patches/commit/a66365558a0fb489842bdd73324df798c090549b))
* **YouTube Music:** Add `Change share sheet` patch ([f4ebfff](https://github.com/anddea/revanced-patches/commit/f4ebfffa3dbd7fe5947b4d7e77ee80bbaf70a627))
* **YouTube Music:** Add support version `7.10.52` ([a842d17](https://github.com/anddea/revanced-patches/commit/a842d1743d13dac33db8ba0179f18289b4a8a742))
* **YouTube Music:** Add support version `7.11.51` ~ `7.12.51` ([b8a62ae](https://github.com/anddea/revanced-patches/commit/b8a62aeb0528f5ef513330ae5ef1790ffe4cd920))
* **YouTube Music:** Add support version `7.12.52` ~ `7.13.52` ([4670f1d](https://github.com/anddea/revanced-patches/commit/4670f1d040dcf71376b5870b4330052800fadbd7))
* **YouTube Music:** Add support versions `7.15.52` ~ `7.16.52` ([26ff170](https://github.com/anddea/revanced-patches/commit/26ff170d3acb87a2348f2b3e646bc8afc9936185))
* **YouTube:** Add `Change share sheet` patch ([af81ee7](https://github.com/anddea/revanced-patches/commit/af81ee72b1c4e5d2d86753d833e038ce99ae55de))
* **YouTube:** Add `Spoof streaming data` patch ([a792753](https://github.com/anddea/revanced-patches/commit/a792753b2bec84790ee4023c8572f712415097e2))
* **YouTube:** Add `Watch history` patch ([f1fd6e6](https://github.com/anddea/revanced-patches/commit/f1fd6e68f19d9c6ba45efc081e7ac50d42ef8529))
* **YouTube:** Remove `Spoof client` patch ([4c7538e](https://github.com/anddea/revanced-patches/commit/4c7538e921d1c6afef7e4eeb19c2ac1bae9b86d5))

# [2.228.0-dev.15](https://github.com/anddea/revanced-patches/compare/v2.228.0-dev.14...v2.228.0-dev.15) (2024-09-03)


### Features

* **YouTube - Settings:** Show categories while searching settings ([177b016](https://github.com/anddea/revanced-patches/commit/177b016c5918ebe3778135c6eab235e7841ebb65))

# [2.228.0-dev.14](https://github.com/anddea/revanced-patches/compare/v2.228.0-dev.13...v2.228.0-dev.14) (2024-09-02)


### Bug Fixes

* **YouTube - Settings:** Update default values for "Hide low views video", "Spoof streaming data" and BottomMargin of "Overlay buttons" ([9bb8ceb](https://github.com/anddea/revanced-patches/commit/9bb8ceb65d4b43e707e7aec8d37b92190df3cbbf))
* **YouTube - Spoof streaming data:** Display spoofing side effects option ([7fcced7](https://github.com/anddea/revanced-patches/commit/7fcced78cbe85caa898b94b27b5ad151c5ff6e26))

# [2.228.0-dev.13](https://github.com/anddea/revanced-patches/compare/v2.228.0-dev.12...v2.228.0-dev.13) (2024-09-01)


### Bug Fixes

* **YouTube - Spoof streaming data:** App crashes when loading ads in Shorts ([e3e6a31](https://github.com/anddea/revanced-patches/commit/e3e6a311299d9496e95818a69e7b4867f7da07d9))
* **YouTube - Video playback:** Update the option to disable toasts when changing the default values ([4d69bbb](https://github.com/anddea/revanced-patches/commit/4d69bbb6cced058650f7917bb1c74db3be90f2fa))
* **YouTube Music - GmsCore support:** `Open GmsCore` setting is not added if user only includes `GmsCore support` patch ([697ef75](https://github.com/anddea/revanced-patches/commit/697ef758c940c7d6e6fc2c3fe0ced98234807e77))
* **YouTube Music - GmsCore support:** YT Music crashes when using the `Open GmsCore` setting ([ea869f4](https://github.com/anddea/revanced-patches/commit/ea869f477841aa74bcab62d73674ecea7ae11519))


### Features

* Merge v4.13.1-dev.3 ([59f0424](https://github.com/anddea/revanced-patches/commit/59f0424e8b43833e4728b570b88c2f1aef1d8926))
* **YouTube - Hide feed components:** Add syntax to match whole keywords and not substrings ([8ac266d](https://github.com/anddea/revanced-patches/commit/8ac266dd7679bd69af8f95faf816c6bdcc8b2e71))
* **YouTube - Hide player flyout menu:** Remove `Hide Ambient mode menu` setting ([62f94f5](https://github.com/anddea/revanced-patches/commit/62f94f50b03dd1dc3b99116f31089c91b65c23e9))
* **YouTube - Overlay buttons:** Add `Collapse` button and update thin-type overlay button icons ([ac90242](https://github.com/anddea/revanced-patches/commit/ac902425787b1d5786f4b6034ca1185e4074d0ba))
* **YouTube - Shorts components:** Add `Hide Use this sound button` setting ([aec5326](https://github.com/anddea/revanced-patches/commit/aec5326712262a8a16545a0ef1621a7c77eaa243))
* **YouTube - Shorts components:** Add settings - `Hide floating button`, `Hide Trends button`, `Hide Use template button` ([b9f0bd8](https://github.com/anddea/revanced-patches/commit/b9f0bd8ee2b714f9b3219edcff2b7abc50efb7af))
* **YouTube - Shorts components:** Clarify the description of some settings ([53b690c](https://github.com/anddea/revanced-patches/commit/53b690ca1ea02106e273ccd616dd163f8a2189e6))
* **YouTube - Spoof client:** Allow forcing AVC codec with iOS ([beb94d1](https://github.com/anddea/revanced-patches/commit/beb94d1d5cecf039c2ede7cdf2c8199a5739b0b9))
* **YouTube Music - Video playback:** Add an option to disable toasts when changing the default values ([a663655](https://github.com/anddea/revanced-patches/commit/a66365558a0fb489842bdd73324df798c090549b))
* **YouTube Music:** Add support versions `7.15.52` ~ `7.16.52` ([26ff170](https://github.com/anddea/revanced-patches/commit/26ff170d3acb87a2348f2b3e646bc8afc9936185))
* **YouTube:** Add `Spoof streaming data` patch ([a792753](https://github.com/anddea/revanced-patches/commit/a792753b2bec84790ee4023c8572f712415097e2))
* **YouTube:** Remove `Spoof client` patch ([4c7538e](https://github.com/anddea/revanced-patches/commit/4c7538e921d1c6afef7e4eeb19c2ac1bae9b86d5))

# [2.228.0-dev.12](https://github.com/anddea/revanced-patches/compare/v2.228.0-dev.11...v2.228.0-dev.12) (2024-08-16)


### Bug Fixes

* **YouTube - Video information:** App crash when casting ([ea08ad8](https://github.com/anddea/revanced-patches/commit/ea08ad8845a6b32b1a47995ed607e952c30630a5))
* **YouTube Music - Sanitize sharing links:** Tracking parameters are not removed from the system share panel ([5774c2d](https://github.com/anddea/revanced-patches/commit/5774c2d3d98781a6ba871f39383ee56f82eb3fbe))


### Features

* **YouTube:** Add `Change share sheet` patch ([af81ee7](https://github.com/anddea/revanced-patches/commit/af81ee72b1c4e5d2d86753d833e038ce99ae55de))

# [2.228.0-dev.11](https://github.com/anddea/revanced-patches/compare/v2.228.0-dev.10...v2.228.0-dev.11) (2024-08-08)


### Bug Fixes

* **YouTube - Translations:** Update Italian translation ([936c740](https://github.com/anddea/revanced-patches/commit/936c74067d896cc779fc15eec61116eb20862f09))

# [2.228.0-dev.10](https://github.com/anddea/revanced-patches/compare/v2.228.0-dev.9...v2.228.0-dev.10) (2024-08-08)


### Bug Fixes

* **YouTube - Translations:** Fix `Italian` translations ([#796](https://github.com/anddea/revanced-patches/issues/796)) ([66f0d1b](https://github.com/anddea/revanced-patches/commit/66f0d1bfd839c0f597e577856bc9e2537ae2e9a3))

# [2.228.0-dev.9](https://github.com/anddea/revanced-patches/compare/v2.228.0-dev.8...v2.228.0-dev.9) (2024-08-07)


### Bug Fixes

* **YouTube - Overlay buttons:** Removed unused `Experimental flags` section ([d96ee79](https://github.com/anddea/revanced-patches/commit/d96ee7945b5f97b3e3d4fe94ff5a32f0ec75c8c7))

# [2.228.0-dev.8](https://github.com/anddea/revanced-patches/compare/v2.228.0-dev.7...v2.228.0-dev.8) (2024-08-07)


### Bug Fixes

* **YouTube - Hook download actions:** `Override playlist download button` setting does not work in `Download playlist` menu of flyout panel ([2c4d8c3](https://github.com/anddea/revanced-patches/commit/2c4d8c315cae4339331398f708362c4c4e8343fa))
* **YouTube - Hook download actions:** Video download button was not responding ([fa53ea5](https://github.com/anddea/revanced-patches/commit/fa53ea58b6011eb0627d48f6f8bc85d9092b26f3))
* **YouTube - Overlay buttons:** `Always repeat` button doesn't work when the video is minimized ([e03741f](https://github.com/anddea/revanced-patches/commit/e03741f0ac8073186f993a76495ccc86bde1a092))
* **YouTube:** `Overlay buttons` patch fails ([09c8cc5](https://github.com/anddea/revanced-patches/commit/09c8cc5e3d2f315ce1d5182341ea7ff34633495d))

# [2.228.0-dev.7](https://github.com/anddea/revanced-patches/compare/v2.228.0-dev.6...v2.228.0-dev.7) (2024-08-07)


### Bug Fixes

* **YouTube - SponsorBlock:** Improve create segment manual seek accuracy ([f0cefa8](https://github.com/anddea/revanced-patches/commit/f0cefa85a4288bda0e3f7324629f1c2a0bcc7839))
* **YouTube - Spoof client:** Change default values ([b60c09a](https://github.com/anddea/revanced-patches/commit/b60c09afb2f7d6faa899cc0dee8e063989d25a90))
* **YouTube - Spoof client:** Fix background playback issue with livestream on iOS clients ([0ef9a65](https://github.com/anddea/revanced-patches/commit/0ef9a655ce4a5f4ba5cd72ff3138b7e7d03b2613))
* **YouTube - Spoof client:** Partial fix for watch history issue of brand accounts on iOS clients ([2294ffb](https://github.com/anddea/revanced-patches/commit/2294ffb1640661e4421887eef8b3bd6ddff49fc1))


### Features

* Merge RVX v4.12.1-dev.1 ([#791](https://github.com/anddea/revanced-patches/issues/791)) ([de1ddcf](https://github.com/anddea/revanced-patches/commit/de1ddcfe050660c044f68e2610590d94eff45b10))
* **YouTube - Hook download actions:** Add package field in `Hook download actions` patch ([d32838a](https://github.com/anddea/revanced-patches/commit/d32838acf3f36bd01e5745516c993d9c69014b87))
* **YouTube - Shorts components:** Move `Change Shorts repeat state` setting to `Experimental Flags` ([112060a](https://github.com/anddea/revanced-patches/commit/112060a75316b293671f1cec07730d7a05ad3a33))
* **YouTube Music:** Add `Change share sheet` patch ([f4ebfff](https://github.com/anddea/revanced-patches/commit/f4ebfffa3dbd7fe5947b4d7e77ee80bbaf70a627))
* **YouTube Music:** Add support version `7.12.52` ~ `7.13.52` ([4670f1d](https://github.com/anddea/revanced-patches/commit/4670f1d040dcf71376b5870b4330052800fadbd7))

# [2.228.0-dev.6](https://github.com/anddea/revanced-patches/compare/v2.228.0-dev.5...v2.228.0-dev.6) (2024-08-04)


### Features

* **YouTube - Default Quality & Speed:** Add an option to disable toasts when changing the default values ([cc95f31](https://github.com/anddea/revanced-patches/commit/cc95f316485fe1759621b37471980c0ffe14d7cd))

# [2.228.0-dev.5](https://github.com/anddea/revanced-patches/compare/v2.228.0-dev.4...v2.228.0-dev.5) (2024-08-04)


### Bug Fixes

* **YouTube - Custom branding:** Fix patch error regarding `Xisr Yellow` ([dae0a79](https://github.com/anddea/revanced-patches/commit/dae0a793acd2c50e8bda2c8809d3e377101d8c41))

# [2.228.0-dev.4](https://github.com/anddea/revanced-patches/compare/v2.228.0-dev.3...v2.228.0-dev.4) (2024-08-04)


### Bug Fixes

* **YouTube - Custom Branding:** Fixed broken splash animation for `Xisr Yellow` ([#758](https://github.com/anddea/revanced-patches/issues/758)) ([b5ea4b1](https://github.com/anddea/revanced-patches/commit/b5ea4b1f41a43d8ab473bea0212d7f42564dd5b5))


### Features

* **YouTube - Download Playlist Button:** Add playlist download button ([#761](https://github.com/anddea/revanced-patches/issues/761)) ([449d45a](https://github.com/anddea/revanced-patches/commit/449d45aaff4be67937a89c177f3e6ee8b8e5d489))

# [2.228.0-dev.3](https://github.com/anddea/revanced-patches/compare/v2.228.0-dev.2...v2.228.0-dev.3) (2024-07-31)


### Bug Fixes

* **YouTube - Hide feed components:** Sometimes `Hide carousel shelf` setting doesn't work ([f53ce46](https://github.com/anddea/revanced-patches/commit/f53ce46c1461ac8699af767f03f92a20e7c1ed65))


### Features

* **YouTube Music - Player components:** Add settings `Disable miniplayer gesture`, `Disable player gesture` ([0bf84f9](https://github.com/anddea/revanced-patches/commit/0bf84f9d4cf3cad63b4cb6adbac1334be966e5ed))
* **YouTube Music:** Add support version `7.11.51` ~ `7.12.51` ([b8a62ae](https://github.com/anddea/revanced-patches/commit/b8a62aeb0528f5ef513330ae5ef1790ffe4cd920))

# [2.228.0-dev.2](https://github.com/anddea/revanced-patches/compare/v2.228.0-dev.1...v2.228.0-dev.2) (2024-07-29)


### Bug Fixes

* **YouTube - Client spoof:** Some side effects of iOS client ([823711e](https://github.com/anddea/revanced-patches/commit/823711e84bc95b88faa620690ee0fb0960b93808))
* **YouTube - Disable auto captions:** Turning on `Disable forced auto captions` will disable subtitles ([f4dc6d3](https://github.com/anddea/revanced-patches/commit/f4dc6d39b75a61ae954cc7657551535499826f5f))
* **YouTube - Toolbar components:** Turning on the `Hide voice search button` setting makes the margin of the searchbar 0 ([ca02dba](https://github.com/anddea/revanced-patches/commit/ca02dba30710decc4ddea07318e72a9966124665))


### Features

* **YouTube - Description components:** Add `Hide Contents section` setting ([e8358ff](https://github.com/anddea/revanced-patches/commit/e8358ffc680693e2923e3c03933b9fcfb0874eb7))
* **YouTube - Overlay buttons:** Add patch option `Change top buttons` ([504a1fe](https://github.com/anddea/revanced-patches/commit/504a1fe46ae97b7b328c4245941c69be698bb4f3))
* **YouTube - Player components:** Add `Hide zoom overlay` setting ([00640e6](https://github.com/anddea/revanced-patches/commit/00640e661753802439dfba65827307e7e703fb14))
* **YouTube & Music - Custom branding icon:** Rename `Revancify Yellow` To `Xisr Yellow` ([#756](https://github.com/anddea/revanced-patches/issues/756)) ([26d7deb](https://github.com/anddea/revanced-patches/commit/26d7debb8d40013b65b66ac1d56f13c01755ea23))
* **YouTube & Music - Custom branding icon:** Update `Xisr Yellow` icon ([#755](https://github.com/anddea/revanced-patches/issues/755)) ([c1dfd1f](https://github.com/anddea/revanced-patches/commit/c1dfd1f20b777828f57c69bebb9d1f85190f8c7c))
* **YouTube Music - Hide layout components:** Add `Hide settings menu` setting ([78b61dc](https://github.com/anddea/revanced-patches/commit/78b61dc799c4a3106a6800b176f464b8465b27d7))
* **YouTube Music:** Add support version `7.10.52` ([a842d17](https://github.com/anddea/revanced-patches/commit/a842d1743d13dac33db8ba0179f18289b4a8a742))
* **YouTube:** Add `Watch history` patch ([f1fd6e6](https://github.com/anddea/revanced-patches/commit/f1fd6e68f19d9c6ba45efc081e7ac50d42ef8529))

# [2.228.0-dev.1](https://github.com/anddea/revanced-patches/compare/v2.227.1-dev.1...v2.228.0-dev.1) (2024-07-26)


### Features

* **Custom Branding Icons:** Change default icon to `Revancify Yellow` ([#752](https://github.com/anddea/revanced-patches/issues/752)) ([60163db](https://github.com/anddea/revanced-patches/commit/60163dbde9d90035763ed66827515485393e6b4d))

## [2.227.1-dev.1](https://github.com/anddea/revanced-patches/compare/v2.227.0...v2.227.1-dev.1) (2024-07-26)


### Bug Fixes

* **YouTube - Custom branding icon:** Patch failed for some icons ([97bc461](https://github.com/anddea/revanced-patches/commit/97bc461be57e5ed4f37dd56b3df19cfb933b4d39))

# [2.227.0](https://github.com/anddea/revanced-patches/compare/v2.226.0...v2.227.0) (2024-07-25)


### Bug Fixes

* **Change version code:** Change to a universal patch ([11a00ca](https://github.com/anddea/revanced-patches/commit/11a00ca5c046806124b6441904ce66df3ce002a6))
* Patch error due to invalid strings ([5069303](https://github.com/anddea/revanced-patches/commit/5069303f9dcc08a56a3d8582832db8f869e7245b))
* **Reddit - Change version code:** `Version code` option is not available in RVX Manager ([9a4788d](https://github.com/anddea/revanced-patches/commit/9a4788d1c0dc089088990e8d561cd8c976b4ed55))
* **Shorts components:** `Hide sound button` doesn't work (A/B tests) ([234feb7](https://github.com/anddea/revanced-patches/commit/234feb786b9b391815a2555c0a49aff66b66e5cf))
* Update broken Translations ([f2c2b21](https://github.com/anddea/revanced-patches/commit/f2c2b21821a497c8a88de9085f47b9c20c93a2e9))
* **YouTube - Custom branding icon:** MMT splash icon were missing ([6f29eec](https://github.com/anddea/revanced-patches/commit/6f29eecd0a98016e65492df8a47942ab1f0e2cb9))
* **YouTube - Custom Branding:** Patch fails when selecting some custom icons ([3660723](https://github.com/anddea/revanced-patches/commit/36607234cb8755d9e703d342674284dc2dbd4c8c))
* **YouTube - Custom header for YouTube:** Custom headers do not change (A/B tests) ([7b3e52d](https://github.com/anddea/revanced-patches/commit/7b3e52d4fefa5f67add79b47cbca84b62108070c))
* **YouTube - Disable forced auto captions:** Subtitles don't work after playing Shorts ([b1d091f](https://github.com/anddea/revanced-patches/commit/b1d091f96107936cd48b56cf20cb257c2e9de61e))
* **YouTube - Overlay buttons:** `Mute Volume` button was black when light theme is enabled ([ad99667](https://github.com/anddea/revanced-patches/commit/ad99667ab1b5dc6fa8256978c024f05bbbcc552c))
* **YouTube - Overlay buttons:** Image of the `Mute video` button is reversed ([9b5ebab](https://github.com/anddea/revanced-patches/commit/9b5ebab8e857fb163e26019353a3001f7eb3457f))
* **YouTube - Settings:** Some settings were duplicated ([4e7d994](https://github.com/anddea/revanced-patches/commit/4e7d994ff8805aa602326357135669a2a9e37375))
* **YouTube - Settings:** Toolbar added twice to RVX settings ([6346a5e](https://github.com/anddea/revanced-patches/commit/6346a5e7687cf37f7ce175a30c32c2c9df584f3a))
* **YouTube - SponsorBlock:** Skip segments when casting ([a40bbcb](https://github.com/anddea/revanced-patches/commit/a40bbcb85447673c52eef94874148ebcf3bb6c16))
* **YouTube - Theme:** Reverts background color of `More comments` icon in live chats ([3c7f976](https://github.com/anddea/revanced-patches/commit/3c7f9764c18eed33b6577e20f86c45df94a82091))
* **YouTube - Translations:** Language `de-rDE` was giving warnings during compilation ([20617d5](https://github.com/anddea/revanced-patches/commit/20617d51937c6117de0bd4735bf65e6cd4fa5ef4))
* **YouTube - Video playback:** Default video quality does not apply ([04fa20d](https://github.com/anddea/revanced-patches/commit/04fa20da4dfff3772904be3e8be634a1f3c492e0))
* **YouTube - Visual preferences icons:** Add missing `Custom branding icons` ([27efd27](https://github.com/anddea/revanced-patches/commit/27efd27bc0296ba43445a0ece90dbf81bf69706d))
* **YouTube - VIsual preferences icons:** Revert ([c002788](https://github.com/anddea/revanced-patches/commit/c00278891f01b2a197674c79a9bf27341edfd47b))
* **YouTube Music - Visual preferences icons:** Add missing `Custom branding icons` ([52d581c](https://github.com/anddea/revanced-patches/commit/52d581cc48567b46fa496375b7e079774bd7942c))
* **YouTube:** Bring back missing strings ([d47016a](https://github.com/anddea/revanced-patches/commit/d47016aa954d9dc9c308f7207818dbf29a8a5d80))


### Features

* Merge RVX v4.10.1 ([#691](https://github.com/anddea/revanced-patches/issues/691)) ([a305ca9](https://github.com/anddea/revanced-patches/commit/a305ca95c32ba69a513c9ce9bf681d3a414f16f9))
* Merge RVX v4.10.2-dev.1 ([eb5f944](https://github.com/anddea/revanced-patches/commit/eb5f9449daf1dcbe8ce1c51b39e3371e7f2146b2))
* Merge the `Custom package name` patch into the `GmsCore support` patch and add patch options `GmsCoreVendorGroupId`, `CheckGmsCore`, `PackageNameYouTube`, `PackageNameYouTubeMusic` ([2b4931a](https://github.com/anddea/revanced-patches/commit/2b4931a2151984c57b0f9d3f660ccadd502609ca))
* **YouTube - Alternative thumbnails:** Add alternative domain ([5a86268](https://github.com/anddea/revanced-patches/commit/5a86268e7d5ae785f8cf6b81d4a1c120dfd0c542))
* **YouTube - Bypass image region restrictions:** Bring back setting to change alternative domain ([a037281](https://github.com/anddea/revanced-patches/commit/a037281dd1da76fd55ee5e3f537e99c8ffe1199f))
* **YouTube - Custom branding icon:** Add old splash animation for `Revancify Red` and `Revancify Blue` ([ed2da7e](https://github.com/anddea/revanced-patches/commit/ed2da7e36a64a4b2aa653281ed7e762f7a0dd7b7))
* **YouTube - Custom branding icon:** Custom header support for `Revancify Yellow` ([#656](https://github.com/anddea/revanced-patches/issues/656)) ([72dfa7e](https://github.com/anddea/revanced-patches/commit/72dfa7e2d00e65d027eb0ff423764f79d04f1018))
* **YouTube - Custom branding icon:** Update old splash animation for `Revancify Red` and `Revancify Blue` ([ff70195](https://github.com/anddea/revanced-patches/commit/ff7019555f536e530d5406469d22ac21dced11dd))
* **YouTube - Custom Shorts action buttons:** Add `YouTube` (unchanged) to selectable patch options ([0b77187](https://github.com/anddea/revanced-patches/commit/0b77187699f5c045f8f316dc5cad0c09ccf1917a))
* **YouTube - Force player buttons background:** Add an option to change the color and opacity of the player buttons' background ([eab9795](https://github.com/anddea/revanced-patches/commit/eab979534b5b98fb532a3c6ad79d338e8f23ab4c))
* **YouTube - Hide feed components:** Add `Match full word` option for keyword filtering ([cd12a83](https://github.com/anddea/revanced-patches/commit/cd12a838b1e1f87c18af0f06fd0b1cd09974a8fb))
* **YouTube - Miniplayer:** Add `Enable double-tap action` setting ([157f25a](https://github.com/anddea/revanced-patches/commit/157f25a94a7d5aa0be46d9c39efd8b088a713806))
* **YouTube - Overlay buttons:** Add `Mute Video` button ([#684](https://github.com/anddea/revanced-patches/issues/684)) ([fb26c7a](https://github.com/anddea/revanced-patches/commit/fb26c7a1d9044780158db771cc05dc50115bb3a8))
* **YouTube - Player components:** `Hide player popup panels` setting now hides the products panel ([e96317b](https://github.com/anddea/revanced-patches/commit/e96317b703bc645b657ae697ed2790645bd54d7c))
* **YouTube - Searchbar:** Change cursor color dynamically ([#675](https://github.com/anddea/revanced-patches/issues/675)) ([e5babda](https://github.com/anddea/revanced-patches/commit/e5babda4e8f1fd054ad08bee948f22c8a735cb84))
* **YouTube - Settings:** Change cursor color dynamically in searchbar ([5133265](https://github.com/anddea/revanced-patches/commit/51332654c1e8419ccaa802f90e5bdb9e40fe9f96))
* **YouTube - Settings:** Improved sorting of settings ([fc8bb8c](https://github.com/anddea/revanced-patches/commit/fc8bb8c350955ffed7d1850b8b94719577a24891))
* **YouTube - Settings:** Make `InsertPosition` case-insensitive and interchangeable between Setting name and Setting key ([#713](https://github.com/anddea/revanced-patches/issues/713)) ([269dc50](https://github.com/anddea/revanced-patches/commit/269dc50f707e6e15ff95a956dad34b4151860649))
* **YouTube - Settings:** Show AlertDialog when changing some settings value (matches ReVanced) ([3f301e0](https://github.com/anddea/revanced-patches/commit/3f301e0c4226d77098424b74b44dcb5ebf0ba189))
* **YouTube - Shorts components:** Add `Double-tap animation` settings ([a1868ec](https://github.com/anddea/revanced-patches/commit/a1868ecae8f74ca9d14a616707a5c94058d79591))
* **YouTube - Shorts components:** Add `Enable timestamps`, `Timestamp long press action`, `Meta panel bottom margin` settings ([ad087ff](https://github.com/anddea/revanced-patches/commit/ad087ff2bc184b2cf9eb76e02c4dad719f2c6896))
* **YouTube - Shorts components:** Add `Hide paused header` setting ([b044b61](https://github.com/anddea/revanced-patches/commit/b044b61242c7e4200373debc57975482b81c070b))
* **YouTube - Shorts:** Add Original Outline Icons ([#663](https://github.com/anddea/revanced-patches/issues/663)) ([35a65f5](https://github.com/anddea/revanced-patches/commit/35a65f5e873bebc8ddf151cb194fe0d43f53022b))
* **YouTube - Shorts:** Rename ShortsOverlayButtonsPatch to ShortsActionButtonsPatch ([c3cf914](https://github.com/anddea/revanced-patches/commit/c3cf914c1b6c55d0e005d82077e639d59fb627d1))
* **YouTube - Sponsorblock:** Add content descriptions to `New Segment` buttons ([1deec38](https://github.com/anddea/revanced-patches/commit/1deec386beded1e2d685c3306a61ec8601691cb1))
* **YouTube - Swipe controls:** Add `Enable save and restore brightness` setting (Match to ReVanced) ([4fb9334](https://github.com/anddea/revanced-patches/commit/4fb9334c1597fea75aecd7873ee57d4a5360473a))
* **YouTube - Toolbar components:** Add `Hide image search button` settings ([457df98](https://github.com/anddea/revanced-patches/commit/457df9848340eec17c15f0fa6b156afe63c0975e))
* **YouTube - Translations:** Update `Chinese Traditional` ([#666](https://github.com/anddea/revanced-patches/issues/666)) ([4f383eb](https://github.com/anddea/revanced-patches/commit/4f383eb45aa0610b1b27f039a718288ee193564a))
* **YouTube - Visual preferences icons:** RVX settings icon now changes even when the `Custom branding icon for YouTube` patch option is set to `YouTube` (unchanged) ([770b39b](https://github.com/anddea/revanced-patches/commit/770b39b6c08896041d7b227f6cb9cb8ddb2be1a5))
* **YouTube & YouTube Music - Custom branding icon:** Updated `Revancify Yellow` icon  ([#689](https://github.com/anddea/revanced-patches/issues/689)) ([b86e084](https://github.com/anddea/revanced-patches/commit/b86e084b47da31aea5349d424902f5be11d4da99))
* **YouTube Music - Custom branding icon:** Add `Revancify Yellow` header ([#670](https://github.com/anddea/revanced-patches/issues/670)) ([3dfcadb](https://github.com/anddea/revanced-patches/commit/3dfcadb2f1cdb7dafefe9f1337fc31f4d829a184))
* **YouTube Music - Custom branding icon:** Updated `AFN` icons ([#724](https://github.com/anddea/revanced-patches/issues/724)) ([700af02](https://github.com/anddea/revanced-patches/commit/700af022f47a70d9f611dc0e9555cfc2840992f6))
* **YouTube Music - Thumbnails:** Add `Alternative domain` patch ([e51c9a4](https://github.com/anddea/revanced-patches/commit/e51c9a4d766cd8928449743dd8c6b09e30d0b945))
* **YouTube Music:** Add support version `7.08.53` ([259682b](https://github.com/anddea/revanced-patches/commit/259682b7c0f59ecac0468ee0c7a067c85d5f6bdc))
* **YouTube Music:** Add support versions `7.06.54` ~ `7.07.51` ([dc1e29a](https://github.com/anddea/revanced-patches/commit/dc1e29a77d06b72e6e48a3732b7f9ee305c53244))
* **YouTube Music:** Add support versions `7.07.52` ~ `7.08.52` ([11a668b](https://github.com/anddea/revanced-patches/commit/11a668b52a3469dc64bc1a253711ca213272e4cf))
* **YouTube Music:** Add support versions `7.08.54` ~ `7.10.51` ([0098528](https://github.com/anddea/revanced-patches/commit/009852881590e4a83038af29ce0f34b230d848a2))
* **YouTube Music:** Integrate `Hide double tap overlay filter` patch into the `Player components` patch ([9bd92bb](https://github.com/anddea/revanced-patches/commit/9bd92bb25e610c347f6b3c6712ade0fb2b553271))
* **YouTube:** Add content descriptions to improve accessibility ([468978c](https://github.com/anddea/revanced-patches/commit/468978c77d0b25ab1b70e70f80b3cb2ec678b546))
* **YouTube:** Add support version `19.25.39`, drop support version `19.23.40` ([7a5d939](https://github.com/anddea/revanced-patches/commit/7a5d9394cd7ddf3a05363bdb43611504c5872e97))
* **YouTube:** DeArrow alternative domain ([#672](https://github.com/anddea/revanced-patches/issues/672)) ([ac46f0a](https://github.com/anddea/revanced-patches/commit/ac46f0af2f317629bb4e08bbcba16bb53516a975))
* **YouTube:** Drop support versions `19.17.41` ~ `19.25.39` ([e6b589b](https://github.com/anddea/revanced-patches/commit/e6b589b68ae7774b5104743670c4eb8be1d140cc))
* **YouTube:** Integrate `Change Shorts repeat state` patch into the `Shorts components` patch ([ccc69ec](https://github.com/anddea/revanced-patches/commit/ccc69ec8b501f3877db9f658f637dd272dccafb2))
* **YouTube:** Integrate `Hide double tap overlay filter` patch into the `Player components` patch ([d7ccd0d](https://github.com/anddea/revanced-patches/commit/d7ccd0dd352339d44f3e6330d6396876150b53c2))
* **YouTube:** Separate the `Bypass image region restrictions` patch from the `Alternative thumbnails` patch (Reflecting changes in ReVanced) ([5d41bff](https://github.com/anddea/revanced-patches/commit/5d41bffbeb93e22cc348ebd9f928b67ea506c92c))

# [2.227.0-dev.24](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.23...v2.227.0-dev.24) (2024-07-22)


### Features

* **YouTube - Bypass image region restrictions:** Bring back setting to change alternative domain ([a037281](https://github.com/anddea/revanced-patches/commit/a037281dd1da76fd55ee5e3f537e99c8ffe1199f))
* **YouTube - Force player buttons background:** Add an option to change the color and opacity of the player buttons' background ([eab9795](https://github.com/anddea/revanced-patches/commit/eab979534b5b98fb532a3c6ad79d338e8f23ab4c))

# [2.227.0-dev.23](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.22...v2.227.0-dev.23) (2024-07-18)


### Bug Fixes

* **Change version code:** Change to a universal patch ([11a00ca](https://github.com/anddea/revanced-patches/commit/11a00ca5c046806124b6441904ce66df3ce002a6))


### Features

* Merge the `Custom package name` patch into the `GmsCore support` patch and add patch options `GmsCoreVendorGroupId`, `CheckGmsCore`, `PackageNameYouTube`, `PackageNameYouTubeMusic` ([2b4931a](https://github.com/anddea/revanced-patches/commit/2b4931a2151984c57b0f9d3f660ccadd502609ca))
* **YouTube - Player components:** `Hide player popup panels` setting now hides the products panel ([e96317b](https://github.com/anddea/revanced-patches/commit/e96317b703bc645b657ae697ed2790645bd54d7c))
* **YouTube - Swipe controls:** Add `Enable save and restore brightness` setting (Match to ReVanced) ([4fb9334](https://github.com/anddea/revanced-patches/commit/4fb9334c1597fea75aecd7873ee57d4a5360473a))
* **YouTube Music:** Add support versions `7.08.54` ~ `7.10.51` ([0098528](https://github.com/anddea/revanced-patches/commit/009852881590e4a83038af29ce0f34b230d848a2))
* **YouTube:** Separate the `Bypass image region restrictions` patch from the `Alternative thumbnails` patch (Reflecting changes in ReVanced) ([5d41bff](https://github.com/anddea/revanced-patches/commit/5d41bffbeb93e22cc348ebd9f928b67ea506c92c))

# [2.227.0-dev.22](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.21...v2.227.0-dev.22) (2024-07-15)


### Bug Fixes

* **YouTube - VIsual preferences icons:** Revert ([c002788](https://github.com/anddea/revanced-patches/commit/c00278891f01b2a197674c79a9bf27341edfd47b))

# [2.227.0-dev.21](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.20...v2.227.0-dev.21) (2024-07-15)


### Features

* **YouTube - Sponsorblock:** Add content descriptions to `New Segment` buttons ([1deec38](https://github.com/anddea/revanced-patches/commit/1deec386beded1e2d685c3306a61ec8601691cb1))
* **YouTube & YouTube Music - Custom branding icon:** Updated `Revancify Yellow` icon  ([#689](https://github.com/anddea/revanced-patches/issues/689)) ([b86e084](https://github.com/anddea/revanced-patches/commit/b86e084b47da31aea5349d424902f5be11d4da99))
* **YouTube Music - Custom branding icon:** Updated `AFN` icons ([#724](https://github.com/anddea/revanced-patches/issues/724)) ([700af02](https://github.com/anddea/revanced-patches/commit/700af022f47a70d9f611dc0e9555cfc2840992f6))

# [2.227.0-dev.20](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.19...v2.227.0-dev.20) (2024-07-14)


### Bug Fixes

* **YouTube - Disable forced auto captions:** Subtitles don't work after playing Shorts ([b1d091f](https://github.com/anddea/revanced-patches/commit/b1d091f96107936cd48b56cf20cb257c2e9de61e))
* **YouTube - Overlay buttons:** Image of the `Mute video` button is reversed ([9b5ebab](https://github.com/anddea/revanced-patches/commit/9b5ebab8e857fb163e26019353a3001f7eb3457f))
* **YouTube - SponsorBlock:** Skip segments when casting ([a40bbcb](https://github.com/anddea/revanced-patches/commit/a40bbcb85447673c52eef94874148ebcf3bb6c16))
* **YouTube - Video playback:** Default video quality does not apply ([04fa20d](https://github.com/anddea/revanced-patches/commit/04fa20da4dfff3772904be3e8be634a1f3c492e0))


### Features

* Merge RVX v4.10.2-dev.1 ([eb5f944](https://github.com/anddea/revanced-patches/commit/eb5f9449daf1dcbe8ce1c51b39e3371e7f2146b2))
* **YouTube - Custom branding icon:** Update old splash animation for `Revancify Red` and `Revancify Blue` ([ff70195](https://github.com/anddea/revanced-patches/commit/ff7019555f536e530d5406469d22ac21dced11dd))
* **YouTube - Shorts components:** Add `Hide paused header` setting ([b044b61](https://github.com/anddea/revanced-patches/commit/b044b61242c7e4200373debc57975482b81c070b))
* **YouTube Music - Thumbnails:** Add `Alternative domain` patch ([e51c9a4](https://github.com/anddea/revanced-patches/commit/e51c9a4d766cd8928449743dd8c6b09e30d0b945))
* **YouTube Music:** Add support version `7.08.53` ([259682b](https://github.com/anddea/revanced-patches/commit/259682b7c0f59ecac0468ee0c7a067c85d5f6bdc))
* **YouTube:** Drop support versions `19.17.41` ~ `19.25.39` ([e6b589b](https://github.com/anddea/revanced-patches/commit/e6b589b68ae7774b5104743670c4eb8be1d140cc))

# [2.227.0-dev.19](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.18...v2.227.0-dev.19) (2024-07-11)


### Bug Fixes

* **YouTube:** Bring back missing strings ([d47016a](https://github.com/anddea/revanced-patches/commit/d47016aa954d9dc9c308f7207818dbf29a8a5d80))

# [2.227.0-dev.19](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.18...v2.227.0-dev.19) (2024-07-11)


### Bug Fixes

* **YouTube:** Bring back missing strings ([d47016a](https://github.com/anddea/revanced-patches/commit/d47016aa954d9dc9c308f7207818dbf29a8a5d80))

# [2.227.0-dev.18](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.17...v2.227.0-dev.18) (2024-07-10)


### Bug Fixes

* **YouTube - Custom Branding:** Patch fails when selecting some custom icons ([3660723](https://github.com/anddea/revanced-patches/commit/36607234cb8755d9e703d342674284dc2dbd4c8c))

# [2.227.0-dev.17](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.16...v2.227.0-dev.17) (2024-07-09)


### Features

* **YouTube - Settings:** Make `InsertPosition` case-insensitive and interchangeable between Setting name and Setting key ([#713](https://github.com/anddea/revanced-patches/issues/713)) ([269dc50](https://github.com/anddea/revanced-patches/commit/269dc50f707e6e15ff95a956dad34b4151860649))

# [2.227.0-dev.16](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.15...v2.227.0-dev.16) (2024-07-07)


### Bug Fixes

* **YouTube - Translations:** Language `de-rDE` was giving warnings during compilation ([20617d5](https://github.com/anddea/revanced-patches/commit/20617d51937c6117de0bd4735bf65e6cd4fa5ef4))

# [2.227.0-dev.15](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.14...v2.227.0-dev.15) (2024-07-07)


### Bug Fixes

* Update broken Translations ([f2c2b21](https://github.com/anddea/revanced-patches/commit/f2c2b21821a497c8a88de9085f47b9c20c93a2e9))

# [2.227.0-dev.14](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.13...v2.227.0-dev.14) (2024-07-06)


### Bug Fixes

* Patch error due to invalid strings ([5069303](https://github.com/anddea/revanced-patches/commit/5069303f9dcc08a56a3d8582832db8f869e7245b))

# [2.227.0-dev.13](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.12...v2.227.0-dev.13) (2024-07-06)


### Bug Fixes

* **YouTube - Custom branding icon:** MMT splash icon were missing ([6f29eec](https://github.com/anddea/revanced-patches/commit/6f29eecd0a98016e65492df8a47942ab1f0e2cb9))

# [2.227.0-dev.12](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.11...v2.227.0-dev.12) (2024-07-06)


### Bug Fixes

* **YouTube - Settings:** Some settings were duplicated ([4e7d994](https://github.com/anddea/revanced-patches/commit/4e7d994ff8805aa602326357135669a2a9e37375))


### Features

* **YouTube - Settings:** Improved sorting of settings ([fc8bb8c](https://github.com/anddea/revanced-patches/commit/fc8bb8c350955ffed7d1850b8b94719577a24891))

# [2.227.0-dev.11](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.10...v2.227.0-dev.11) (2024-07-06)


### Features

* Merge RVX v4.10.1 ([#691](https://github.com/anddea/revanced-patches/issues/691)) ([a305ca9](https://github.com/anddea/revanced-patches/commit/a305ca95c32ba69a513c9ce9bf681d3a414f16f9))
* **YouTube - Alternative thumbnails:** Add alternative domain ([5a86268](https://github.com/anddea/revanced-patches/commit/5a86268e7d5ae785f8cf6b81d4a1c120dfd0c542))
* **YouTube - Custom branding icon:** Add old splash animation for `Revancify Red` and `Revancify Blue` ([ed2da7e](https://github.com/anddea/revanced-patches/commit/ed2da7e36a64a4b2aa653281ed7e762f7a0dd7b7))
* **YouTube - Miniplayer:** Add `Enable double-tap action` setting ([157f25a](https://github.com/anddea/revanced-patches/commit/157f25a94a7d5aa0be46d9c39efd8b088a713806))
* **YouTube - Settings:** Change cursor color dynamically in searchbar ([5133265](https://github.com/anddea/revanced-patches/commit/51332654c1e8419ccaa802f90e5bdb9e40fe9f96))
* **YouTube - Shorts components:** Add `Enable timestamps`, `Timestamp long press action`, `Meta panel bottom margin` settings ([ad087ff](https://github.com/anddea/revanced-patches/commit/ad087ff2bc184b2cf9eb76e02c4dad719f2c6896))
* **YouTube Music:** Add support versions `7.07.52` ~ `7.08.52` ([11a668b](https://github.com/anddea/revanced-patches/commit/11a668b52a3469dc64bc1a253711ca213272e4cf))
* **YouTube:** Add support version `19.25.39`, drop support version `19.23.40` ([7a5d939](https://github.com/anddea/revanced-patches/commit/7a5d9394cd7ddf3a05363bdb43611504c5872e97))
* **YouTube:** Integrate `Change Shorts repeat state` patch into the `Shorts components` patch ([ccc69ec](https://github.com/anddea/revanced-patches/commit/ccc69ec8b501f3877db9f658f637dd272dccafb2))

# [2.227.0-dev.10](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.9...v2.227.0-dev.10) (2024-07-05)


### Bug Fixes

* **YouTube - Overlay buttons:** `Mute Volume` button was black when light theme is enabled ([ad99667](https://github.com/anddea/revanced-patches/commit/ad99667ab1b5dc6fa8256978c024f05bbbcc552c))

# [2.227.0-dev.9](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.8...v2.227.0-dev.9) (2024-07-05)


### Features

* **YouTube - Overlay buttons:** Add `Mute Video` button ([#684](https://github.com/anddea/revanced-patches/issues/684)) ([fb26c7a](https://github.com/anddea/revanced-patches/commit/fb26c7a1d9044780158db771cc05dc50115bb3a8))

# [2.227.0-dev.8](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.7...v2.227.0-dev.8) (2024-07-04)


### Bug Fixes

* **YouTube Music - Visual preferences icons:** Add missing `Custom branding icons` ([52d581c](https://github.com/anddea/revanced-patches/commit/52d581cc48567b46fa496375b7e079774bd7942c))


### Features

* **YouTube:** Add content descriptions to improve accessibility ([468978c](https://github.com/anddea/revanced-patches/commit/468978c77d0b25ab1b70e70f80b3cb2ec678b546))

# [2.227.0-dev.7](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.6...v2.227.0-dev.7) (2024-07-03)


### Bug Fixes

* **YouTube - Visual preferences icons:** Add missing `Custom branding icons` ([27efd27](https://github.com/anddea/revanced-patches/commit/27efd27bc0296ba43445a0ece90dbf81bf69706d))


### Features

* **YouTube - Hide feed components:** Add `Match full word` option for keyword filtering ([cd12a83](https://github.com/anddea/revanced-patches/commit/cd12a838b1e1f87c18af0f06fd0b1cd09974a8fb))

# [2.227.0-dev.6](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.5...v2.227.0-dev.6) (2024-07-01)


### Reverts

* Revert "fix(YouTube - Shorts): Restore `TikTok` icons (#676)" ([ad814d4](https://github.com/anddea/revanced-patches/commit/ad814d4b4a8329c43642648e4dfb4827fa45e07f)), closes [#676](https://github.com/anddea/revanced-patches/issues/676)

# [2.227.0-dev.5](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.4...v2.227.0-dev.5) (2024-07-01)


### Bug Fixes

* **YouTube - Shorts:** Restore `TikTok` icons ([#676](https://github.com/anddea/revanced-patches/issues/676)) ([8f6c985](https://github.com/anddea/revanced-patches/commit/8f6c9850c632247ae5feec2815358912e53f9c2f))

# [2.227.0-dev.4](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.3...v2.227.0-dev.4) (2024-07-01)


### Features

* **YouTube - Searchbar:** Change cursor color dynamically ([#675](https://github.com/anddea/revanced-patches/issues/675)) ([e5babda](https://github.com/anddea/revanced-patches/commit/e5babda4e8f1fd054ad08bee948f22c8a735cb84))

# [2.227.0-dev.3](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.2...v2.227.0-dev.3) (2024-07-01)


### Bug Fixes

* **Reddit - Change version code:** `Version code` option is not available in RVX Manager ([9a4788d](https://github.com/anddea/revanced-patches/commit/9a4788d1c0dc089088990e8d561cd8c976b4ed55))
* **Shorts components:** `Hide sound button` doesn't work (A/B tests) ([234feb7](https://github.com/anddea/revanced-patches/commit/234feb786b9b391815a2555c0a49aff66b66e5cf))
* **YouTube - Custom header for YouTube:** Custom headers do not change (A/B tests) ([7b3e52d](https://github.com/anddea/revanced-patches/commit/7b3e52d4fefa5f67add79b47cbca84b62108070c))
* **YouTube - Settings:** Toolbar added twice to RVX settings ([6346a5e](https://github.com/anddea/revanced-patches/commit/6346a5e7687cf37f7ce175a30c32c2c9df584f3a))
* **YouTube - Theme:** Reverts background color of `More comments` icon in live chats ([3c7f976](https://github.com/anddea/revanced-patches/commit/3c7f9764c18eed33b6577e20f86c45df94a82091))


### Features

* **YouTube - Custom Shorts action buttons:** Add `YouTube` (unchanged) to selectable patch options ([0b77187](https://github.com/anddea/revanced-patches/commit/0b77187699f5c045f8f316dc5cad0c09ccf1917a))
* **YouTube - Settings:** Show AlertDialog when changing some settings value (matches ReVanced) ([3f301e0](https://github.com/anddea/revanced-patches/commit/3f301e0c4226d77098424b74b44dcb5ebf0ba189))
* **YouTube - Shorts components:** Add `Double-tap animation` settings ([a1868ec](https://github.com/anddea/revanced-patches/commit/a1868ecae8f74ca9d14a616707a5c94058d79591))
* **YouTube - Shorts:** Rename ShortsOverlayButtonsPatch to ShortsActionButtonsPatch ([c3cf914](https://github.com/anddea/revanced-patches/commit/c3cf914c1b6c55d0e005d82077e639d59fb627d1))
* **YouTube - Toolbar components:** Add `Hide image search button` settings ([457df98](https://github.com/anddea/revanced-patches/commit/457df9848340eec17c15f0fa6b156afe63c0975e))
* **YouTube - Visual preferences icons:** RVX settings icon now changes even when the `Custom branding icon for YouTube` patch option is set to `YouTube` (unchanged) ([770b39b](https://github.com/anddea/revanced-patches/commit/770b39b6c08896041d7b227f6cb9cb8ddb2be1a5))
* **YouTube Music - Custom branding icon:** Add `Revancify Yellow` header ([#670](https://github.com/anddea/revanced-patches/issues/670)) ([3dfcadb](https://github.com/anddea/revanced-patches/commit/3dfcadb2f1cdb7dafefe9f1337fc31f4d829a184))
* **YouTube Music:** Add support versions `7.06.54` ~ `7.07.51` ([dc1e29a](https://github.com/anddea/revanced-patches/commit/dc1e29a77d06b72e6e48a3732b7f9ee305c53244))
* **YouTube Music:** Integrate `Hide double tap overlay filter` patch into the `Player components` patch ([9bd92bb](https://github.com/anddea/revanced-patches/commit/9bd92bb25e610c347f6b3c6712ade0fb2b553271))
* **YouTube:** DeArrow alternative domain ([#672](https://github.com/anddea/revanced-patches/issues/672)) ([ac46f0a](https://github.com/anddea/revanced-patches/commit/ac46f0af2f317629bb4e08bbcba16bb53516a975))
* **YouTube:** Integrate `Hide double tap overlay filter` patch into the `Player components` patch ([d7ccd0d](https://github.com/anddea/revanced-patches/commit/d7ccd0dd352339d44f3e6330d6396876150b53c2))

# [2.227.0-dev.2](https://github.com/anddea/revanced-patches/compare/v2.227.0-dev.1...v2.227.0-dev.2) (2024-06-29)


### Features

* **YouTube - Shorts:** Add Original Outline Icons ([#663](https://github.com/anddea/revanced-patches/issues/663)) ([35a65f5](https://github.com/anddea/revanced-patches/commit/35a65f5e873bebc8ddf151cb194fe0d43f53022b))
* **YouTube - Translations:** Update `Chinese Traditional` ([#666](https://github.com/anddea/revanced-patches/issues/666)) ([4f383eb](https://github.com/anddea/revanced-patches/commit/4f383eb45aa0610b1b27f039a718288ee193564a))

# [2.227.0-dev.1](https://github.com/anddea/revanced-patches/compare/v2.226.0...v2.227.0-dev.1) (2024-06-26)


### Features

* **YouTube - Custom branding icon:** Custom header support for `Revancify Yellow` ([#656](https://github.com/anddea/revanced-patches/issues/656)) ([72dfa7e](https://github.com/anddea/revanced-patches/commit/72dfa7e2d00e65d027eb0ff423764f79d04f1018))

# [2.226.0](https://github.com/anddea/revanced-patches/compare/v2.225.0...v2.226.0) (2024-06-26)


### Bug Fixes

* **Custom branding icon:** Failed because of missing resources ([5e0723e](https://github.com/anddea/revanced-patches/commit/5e0723e52856a93f06f798b1fc18e18bbfa56490))
* **GmsCore support:** Spoof package name ([9c4e70c](https://github.com/anddea/revanced-patches/commit/9c4e70cf896e1ca9efc6c9b3766eca7c6869a413))
* **Hide ads:** app crashes in the old client ([2a61d08](https://github.com/anddea/revanced-patches/commit/2a61d08cb59d76115d0f0ddd7deecc8e02a245dc))
* **Reddit - Settings:** Patch option `RVX settings menu name` does not apply to header in ReVanced Extended settings ([4827a0f](https://github.com/anddea/revanced-patches/commit/4827a0fa0b1ee8f576fa1020f9a0378b79cdf9cc))
* **Settings:** Failed with custom RVXSettingsMenuName ([c0d3ed0](https://github.com/anddea/revanced-patches/commit/c0d3ed0b377f018913d217962088e935084c167c))
* **YouTube - Custom branding icon:** Add `Revancify Yellow` to patch options ([aea7060](https://github.com/anddea/revanced-patches/commit/aea70604ae326ec86ddec5b37d03a06673292545))
* **YouTube - Miniplayer:** `Hide expand and close buttons` setting is not disabled in `Modern 1` on YouTube 19.20.35+ ([b7c330a](https://github.com/anddea/revanced-patches/commit/b7c330ace90f9761cd06322eb0840b593d1e26d1))
* **YouTube - Settings:** `CairoSettings` is applied due to A/B testing ([bad0f92](https://github.com/anddea/revanced-patches/commit/bad0f929853890eaac7a21a4faaad5cf43077f74))
* **YouTube - Spoof client:** Player gestures not working when spoofing with `Android VR` client ([0cdc4f3](https://github.com/anddea/revanced-patches/commit/0cdc4f33c98cc16f5a302f2ca46a93434165bfd3))
* **YouTube - Spoof client:** Restore playback speed menu when spoofing to an iOS, Android TV, Android Testsuite client ([06ffb15](https://github.com/anddea/revanced-patches/commit/06ffb15d8bf5b91fa98910d975d3ad887e609789))
* **YouTube - Spoof client:** Seekbar thumbnail not shown in `Android Testsuite` client ([74d50b1](https://github.com/anddea/revanced-patches/commit/74d50b1b5ad5860a4f341039e953a7c38b457afb))
* **YouTube - Translations:** Removed some languages from UI ([93279da](https://github.com/anddea/revanced-patches/commit/93279da02684887dbb1f25668f64f49f2ca55391))
* **YouTube - Visual preferences icons:** Typo in QUIC ([409e283](https://github.com/anddea/revanced-patches/commit/409e2831b3c1ab9db1023e5f6257d4d4d327a592))
* **YouTube Music - Visual preferences icons:** Add missing custom branding icons ([1071471](https://github.com/anddea/revanced-patches/commit/10714717b69710f7c5eb364cb7d0a604c00dae55))
* **YouTube/Overlay buttons:** in devices that do not use `xxhdpi`, some buttons are not replaced correctly ([030b2f6](https://github.com/anddea/revanced-patches/commit/030b2f6fa43ce280266ce45a2f2272aa4d1c1eda))
* **YouTube:** `Hide animated button background` patch doesn't work ([37fac01](https://github.com/anddea/revanced-patches/commit/37fac01c5b173fbbdfa9c44043b086836cbb36cd))


### Features

* **Custom branding icon:** Add `Revancify Yellow` icon ([#533](https://github.com/anddea/revanced-patches/issues/533)) ([d3bdd97](https://github.com/anddea/revanced-patches/commit/d3bdd97c8afc205fca85627740d3da498afb2121))
* **GmsCore support:** Add `Don't show again` option for battery optimization dialog ([3069354](https://github.com/anddea/revanced-patches/commit/3069354e5e736dbbebc1a85cdde2762a436f1338))
* **Hide ads:** Add `Close fullscreen ads` settings ([a9fc181](https://github.com/anddea/revanced-patches/commit/a9fc181507e8e56f9d29e1ab97061fec1455100a))
* **Reddit/Settings for Reddit:** add patch option `RVX settings menu name` ([5d51d81](https://github.com/anddea/revanced-patches/commit/5d51d815a7d4948f17ee4133d818492cb406f61d))
* **Reddit:** Add `Change version code` patch ([ec7da6d](https://github.com/anddea/revanced-patches/commit/ec7da6d5c7f46cfc51a6b7121e712d1db3670b13))
* **Reddit:** Add `Hide recommended communities shelf` patch ([3a07f0a](https://github.com/anddea/revanced-patches/commit/3a07f0a379e500b03dcdb265136d79360fc313b6))
* **YouTube - Custom branding icon:** Add `MMT Blue`, `MMT Green`, `MMT Yellow` ([941216e](https://github.com/anddea/revanced-patches/commit/941216eff18351580ac665fe49300432729aba26))
* **YouTube - Custom branding icon:** Add new splash animations for all `Revancify` icons ([#629](https://github.com/anddea/revanced-patches/issues/629)) ([2d2e504](https://github.com/anddea/revanced-patches/commit/2d2e5045c94f409559e46f6871eabb64407d9443))
* **YouTube - Custom branding icon:** Add splash animation for `Revancify Blue`, `Revancify Red` and `Revancify Yellow` ([95fed8c](https://github.com/anddea/revanced-patches/commit/95fed8c986966f187e016d56d1c969db0ce9141b))
* **YouTube - Custom branding icon:** Add splash animations for AFN Blue and AFN Red ([f5c0178](https://github.com/anddea/revanced-patches/commit/f5c0178befc0d38998bd7f9d660d1147786bf549))
* **YouTube - Hide player flyout menu:** Add `Hide quality menu header` ([99af80b](https://github.com/anddea/revanced-patches/commit/99af80be0c5d84433cae983fa694e6ad48906e4a))
* **YouTube - Miniplayer:** Add `Enable drag and drop` setting (YouTube 19.23.40+) ([fa0ac0f](https://github.com/anddea/revanced-patches/commit/fa0ac0fc5dd710ed50f232c67820527e23cd9838))
* **YouTube - Navigation bar components:** Add `Enable translucent navigation bar` setting ([e9ff3c9](https://github.com/anddea/revanced-patches/commit/e9ff3c9aa61ea0d4090e02e1fe9722d96cee9841))
* **YouTube - Overlay buttons:** Add content descriptions to overlay buttons for improved accessibility ([4d61417](https://github.com/anddea/revanced-patches/commit/4d6141776c6255bf4fc31173dbedd4fe9cec188f))
* **YouTube - Searchbar:** Complete restyle ([#652](https://github.com/anddea/revanced-patches/issues/652)) ([8458e1a](https://github.com/anddea/revanced-patches/commit/8458e1ae561622d2a49a4dc3e71bb9157f2e153e))
* **YouTube - Seekbar components:** Add `Enable Cairo seekbar` setting (YouTube 19.23.40+) ([95ed714](https://github.com/anddea/revanced-patches/commit/95ed714c4ef0bf3c88ab534ebb00e7b6e83b41d4))
* **YouTube - Shorts components:** Add `Hide Super Thanks button` setting ([b0482c7](https://github.com/anddea/revanced-patches/commit/b0482c73271a8cae1c7da83153c935c061ab1431))
* **YouTube - Shorts overlay buttons:** Update `Outline` and `OutlineCircle` icons ([527681c](https://github.com/anddea/revanced-patches/commit/527681c2572231dd15660e765c7408efd5cef4f1))
* **YouTube - Spoof client:** Add `Show in Stats for nerds` setting ([b287a61](https://github.com/anddea/revanced-patches/commit/b287a61e480027689ea2ef792a84dcf1c9b002ab))
* **YouTube - Spoof client:** Selectively spoof client for general video / livestreams / Shorts / fallback (unplayable video) ([d92de62](https://github.com/anddea/revanced-patches/commit/d92de62fc05ba4df1343ddf270e78bd3f4e53e58))
* **YouTube - Start page:** Add `Playables` and `Courses / Learning` ([6c2c5b0](https://github.com/anddea/revanced-patches/commit/6c2c5b0060261dfaee47bf6c359b8db2ce9ce7ac))
* **YouTube - Translations:** Remove unselected languages from UI ([b8d3946](https://github.com/anddea/revanced-patches/commit/b8d3946094caca123a6661ac17b01c28792683f1))
* **YouTube - Translations:** Update `Ukrainian` ([#611](https://github.com/anddea/revanced-patches/issues/611)) ([dab2892](https://github.com/anddea/revanced-patches/commit/dab2892ca34dad17b5e21ce8a0516c9ac75897b9))
* **YouTube Music - Custom branding icon:** Add `MMT Blue`, `MMT Green` and `MMT Yellow` ([27b8aa7](https://github.com/anddea/revanced-patches/commit/27b8aa779642ef979ebd9448943cb8931dde647d))
* **YouTube Music/Settings for YouTube Music:** add patch option `RVX settings menu name` ([e62e2d3](https://github.com/anddea/revanced-patches/commit/e62e2d375175bf40aac8135b40b554aa69466c65))
* **YouTube Music:** Add `Enable Cairo splash animation` patch (YouTube Music 7.06.53+) ([a09dd4c](https://github.com/anddea/revanced-patches/commit/a09dd4c47e6bebb50dfa35b7da0b1b76d073d8bc))
* **YouTube Music:** Add `Visual preferences icons` ([8672b10](https://github.com/anddea/revanced-patches/commit/8672b1001a3ccd34102261738cdeb031f97cf572))
* **YouTube Music:** Add support version `7.04.51` ([62b19b8](https://github.com/anddea/revanced-patches/commit/62b19b8ca17aab73852ef261458a31b27fbf6748))
* **YouTube Music:** add support version `7.05.52` ([91f9dd8](https://github.com/anddea/revanced-patches/commit/91f9dd8db139c16ff573702d54cb7c40315b3c5f))
* **YouTube Music:** add support version `7.05.53` ([9c1c0c9](https://github.com/anddea/revanced-patches/commit/9c1c0c9a65de4738fe505ece707386dbf83885ef))
* **YouTube Music:** Add support versions `7.02.52` ~ `7.03.51` ([40df716](https://github.com/anddea/revanced-patches/commit/40df7164f7e465d03744b3a7e24fd8f9f1ac3584))
* **YouTube Music:** Add support versions `7.05.54` ~ `7.06.53` ([cc2bd1f](https://github.com/anddea/revanced-patches/commit/cc2bd1f060ee5c0282baaeedf64ba3473d50c4c2))
* **YouTube Music:** Remove `Replace Cast button` patch ([b65a118](https://github.com/anddea/revanced-patches/commit/b65a118ffab3af71822295b746b332602f2c5373))
* **YouTube/Hide action buttons:** add `Disable Like and Dislike button glow` setting ([34d8bb1](https://github.com/anddea/revanced-patches/commit/34d8bb1abe32d3e56cd220ba0cf52555a85fabfe))
* **YouTube:** Add `Enable OPUS codec` patch ([f4684df](https://github.com/anddea/revanced-patches/commit/f4684dfd3d46eb19844761ff7818fa691cdbc543))
* **YouTube:** add `Miniplayer` patch (Replaces `Enable tablet mini player` patch) ([0e873ba](https://github.com/anddea/revanced-patches/commit/0e873bac39b5aba5072001744c8e9920b45a4d23))
* **YouTube:** Add support version `19.20.35` ([45b5c5d](https://github.com/anddea/revanced-patches/commit/45b5c5dcb5cf7c6880ee4872a994373640e5b637))
* **YouTube:** add support version `19.21.40` ([5dfb419](https://github.com/anddea/revanced-patches/commit/5dfb4194030df04b163f017071489f6d22f31f46))
* **YouTube:** Add support version `19.23.40` ([19a14cd](https://github.com/anddea/revanced-patches/commit/19a14cd5d24c8867e1ee4c131f1e7a51763a1f11))
* **YouTube:** Remove `Spoof format stream data` patch ([35aeec3](https://github.com/anddea/revanced-patches/commit/35aeec3e12c8adb64dcfe1396980b9722cf4ccaa))

# [2.226.0-dev.20](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.19...v2.226.0-dev.20) (2024-06-26)


### Features

* **YouTube - Shorts overlay buttons:** Update `Outline` and `OutlineCircle` icons ([527681c](https://github.com/anddea/revanced-patches/commit/527681c2572231dd15660e765c7408efd5cef4f1))

# [2.226.0-dev.19](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.18...v2.226.0-dev.19) (2024-06-26)


### Features

* **YouTube - Searchbar:** Complete restyle ([#652](https://github.com/anddea/revanced-patches/issues/652)) ([8458e1a](https://github.com/anddea/revanced-patches/commit/8458e1ae561622d2a49a4dc3e71bb9157f2e153e))

# [2.226.0-dev.18](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.17...v2.226.0-dev.18) (2024-06-24)


### Bug Fixes

* **Settings:** Failed with custom RVXSettingsMenuName ([c0d3ed0](https://github.com/anddea/revanced-patches/commit/c0d3ed0b377f018913d217962088e935084c167c))
* **YouTube Music - Visual preferences icons:** Add missing custom branding icons ([1071471](https://github.com/anddea/revanced-patches/commit/10714717b69710f7c5eb364cb7d0a604c00dae55))

# [2.226.0-dev.17](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.16...v2.226.0-dev.17) (2024-06-23)


### Bug Fixes

* **GmsCore support:** Spoof package name ([9c4e70c](https://github.com/anddea/revanced-patches/commit/9c4e70cf896e1ca9efc6c9b3766eca7c6869a413))
* **Reddit - Settings:** Patch option `RVX settings menu name` does not apply to header in ReVanced Extended settings ([4827a0f](https://github.com/anddea/revanced-patches/commit/4827a0fa0b1ee8f576fa1020f9a0378b79cdf9cc))
* **YouTube - Miniplayer:** `Hide expand and close buttons` setting is not disabled in `Modern 1` on YouTube 19.20.35+ ([b7c330a](https://github.com/anddea/revanced-patches/commit/b7c330ace90f9761cd06322eb0840b593d1e26d1))
* **YouTube - Spoof client:** Seekbar thumbnail not shown in `Android Testsuite` client ([74d50b1](https://github.com/anddea/revanced-patches/commit/74d50b1b5ad5860a4f341039e953a7c38b457afb))
* **YouTube:** `Hide animated button background` patch doesn't work ([37fac01](https://github.com/anddea/revanced-patches/commit/37fac01c5b173fbbdfa9c44043b086836cbb36cd))


### Features

* **Reddit:** Add `Change version code` patch ([ec7da6d](https://github.com/anddea/revanced-patches/commit/ec7da6d5c7f46cfc51a6b7121e712d1db3670b13))
* **Reddit:** Add `Hide recommended communities shelf` patch ([3a07f0a](https://github.com/anddea/revanced-patches/commit/3a07f0a379e500b03dcdb265136d79360fc313b6))
* **YouTube - Miniplayer:** Add `Enable drag and drop` setting (YouTube 19.23.40+) ([fa0ac0f](https://github.com/anddea/revanced-patches/commit/fa0ac0fc5dd710ed50f232c67820527e23cd9838))
* **YouTube - Navigation bar components:** Add `Enable translucent navigation bar` setting ([e9ff3c9](https://github.com/anddea/revanced-patches/commit/e9ff3c9aa61ea0d4090e02e1fe9722d96cee9841))
* **YouTube - Seekbar components:** Add `Enable Cairo seekbar` setting (YouTube 19.23.40+) ([95ed714](https://github.com/anddea/revanced-patches/commit/95ed714c4ef0bf3c88ab534ebb00e7b6e83b41d4))
* **YouTube Music:** Add `Enable Cairo splash animation` patch (YouTube Music 7.06.53+) ([a09dd4c](https://github.com/anddea/revanced-patches/commit/a09dd4c47e6bebb50dfa35b7da0b1b76d073d8bc))
* **YouTube Music:** Add support versions `7.05.54` ~ `7.06.53` ([cc2bd1f](https://github.com/anddea/revanced-patches/commit/cc2bd1f060ee5c0282baaeedf64ba3473d50c4c2))
* **YouTube:** Add support version `19.23.40` ([19a14cd](https://github.com/anddea/revanced-patches/commit/19a14cd5d24c8867e1ee4c131f1e7a51763a1f11))

# [2.226.0-dev.16](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.15...v2.226.0-dev.16) (2024-06-21)


### Features

* **YouTube - Custom branding icon:** Add new splash animations for all `Revancify` icons ([#629](https://github.com/anddea/revanced-patches/issues/629)) ([2d2e504](https://github.com/anddea/revanced-patches/commit/2d2e5045c94f409559e46f6871eabb64407d9443))

# [2.226.0-dev.15](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.14...v2.226.0-dev.15) (2024-06-19)


### Features

* **YouTube Music - Custom branding icon:** Add `MMT Blue`, `MMT Green` and `MMT Yellow` ([27b8aa7](https://github.com/anddea/revanced-patches/commit/27b8aa779642ef979ebd9448943cb8931dde647d))

# [2.226.0-dev.14](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.13...v2.226.0-dev.14) (2024-06-18)


### Features

* **YouTube - Custom branding icon:** Add splash animation for `Revancify Blue`, `Revancify Red` and `Revancify Yellow` ([95fed8c](https://github.com/anddea/revanced-patches/commit/95fed8c986966f187e016d56d1c969db0ce9141b))

# [2.226.0-dev.13](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.12...v2.226.0-dev.13) (2024-06-17)


### Features

* **YouTube - Translations:** Update `Ukrainian` ([#611](https://github.com/anddea/revanced-patches/issues/611)) ([dab2892](https://github.com/anddea/revanced-patches/commit/dab2892ca34dad17b5e21ce8a0516c9ac75897b9))

# [2.226.0-dev.12](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.11...v2.226.0-dev.12) (2024-06-17)


### Features

* **YouTube - Custom branding icon:** Add `MMT Blue`, `MMT Green`, `MMT Yellow` ([941216e](https://github.com/anddea/revanced-patches/commit/941216eff18351580ac665fe49300432729aba26))
* **YouTube - Start page:** Add `Playables` and `Courses / Learning` ([6c2c5b0](https://github.com/anddea/revanced-patches/commit/6c2c5b0060261dfaee47bf6c359b8db2ce9ce7ac))

# [2.226.0-dev.11](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.10...v2.226.0-dev.11) (2024-06-14)


### Bug Fixes

* **YouTube - Translations:** Removed some languages from UI ([93279da](https://github.com/anddea/revanced-patches/commit/93279da02684887dbb1f25668f64f49f2ca55391))

# [2.226.0-dev.10](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.9...v2.226.0-dev.10) (2024-06-14)


### Features

* **YouTube - Custom branding icon:** Add splash animations for AFN Blue and AFN Red ([f5c0178](https://github.com/anddea/revanced-patches/commit/f5c0178befc0d38998bd7f9d660d1147786bf549))

# [2.226.0-dev.9](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.8...v2.226.0-dev.9) (2024-06-14)


### Bug Fixes

* **Hide ads:** app crashes in the old client ([2a61d08](https://github.com/anddea/revanced-patches/commit/2a61d08cb59d76115d0f0ddd7deecc8e02a245dc))
* **YouTube/Overlay buttons:** in devices that do not use `xxhdpi`, some buttons are not replaced correctly ([030b2f6](https://github.com/anddea/revanced-patches/commit/030b2f6fa43ce280266ce45a2f2272aa4d1c1eda))


### Features

* **Reddit/Settings for Reddit:** add patch option `RVX settings menu name` ([5d51d81](https://github.com/anddea/revanced-patches/commit/5d51d815a7d4948f17ee4133d818492cb406f61d))
* **YouTube Music/Settings for YouTube Music:** add patch option `RVX settings menu name` ([e62e2d3](https://github.com/anddea/revanced-patches/commit/e62e2d375175bf40aac8135b40b554aa69466c65))
* **YouTube Music:** add support version `7.05.52` ([91f9dd8](https://github.com/anddea/revanced-patches/commit/91f9dd8db139c16ff573702d54cb7c40315b3c5f))
* **YouTube Music:** add support version `7.05.53` ([9c1c0c9](https://github.com/anddea/revanced-patches/commit/9c1c0c9a65de4738fe505ece707386dbf83885ef))
* **YouTube/Hide action buttons:** add `Disable Like and Dislike button glow` setting ([34d8bb1](https://github.com/anddea/revanced-patches/commit/34d8bb1abe32d3e56cd220ba0cf52555a85fabfe))
* **YouTube:** add `Miniplayer` patch (Replaces `Enable tablet mini player` patch) ([0e873ba](https://github.com/anddea/revanced-patches/commit/0e873bac39b5aba5072001744c8e9920b45a4d23))
* **YouTube:** add support version `19.21.40` ([5dfb419](https://github.com/anddea/revanced-patches/commit/5dfb4194030df04b163f017071489f6d22f31f46))

# [2.226.0-dev.8](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.7...v2.226.0-dev.8) (2024-06-12)


### Features

* **YouTube - Translations:** Remove unselected languages from UI ([b8d3946](https://github.com/anddea/revanced-patches/commit/b8d3946094caca123a6661ac17b01c28792683f1))

# [2.226.0-dev.7](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.6...v2.226.0-dev.7) (2024-06-11)


### Bug Fixes

* **Custom branding icon:** Failed because of missing resources ([5e0723e](https://github.com/anddea/revanced-patches/commit/5e0723e52856a93f06f798b1fc18e18bbfa56490))

# [2.226.0-dev.6](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.5...v2.226.0-dev.6) (2024-06-11)


### Bug Fixes

* **YouTube - Spoof client:** Restore playback speed menu when spoofing to an iOS, Android TV, Android Testsuite client ([06ffb15](https://github.com/anddea/revanced-patches/commit/06ffb15d8bf5b91fa98910d975d3ad887e609789))


### Features

* **Hide ads:** Add `Close fullscreen ads` settings ([a9fc181](https://github.com/anddea/revanced-patches/commit/a9fc181507e8e56f9d29e1ab97061fec1455100a))
* **YouTube - Hide player flyout menu:** Add `Hide quality menu header` ([99af80b](https://github.com/anddea/revanced-patches/commit/99af80be0c5d84433cae983fa694e6ad48906e4a))
* **YouTube - Shorts components:** Add `Hide Super Thanks button` setting ([b0482c7](https://github.com/anddea/revanced-patches/commit/b0482c73271a8cae1c7da83153c935c061ab1431))
* **YouTube Music:** Add support version `7.04.51` ([62b19b8](https://github.com/anddea/revanced-patches/commit/62b19b8ca17aab73852ef261458a31b27fbf6748))
* **YouTube Music:** Remove `Replace Cast button` patch ([b65a118](https://github.com/anddea/revanced-patches/commit/b65a118ffab3af71822295b746b332602f2c5373))
* **YouTube:** Add `Enable OPUS codec` patch ([f4684df](https://github.com/anddea/revanced-patches/commit/f4684dfd3d46eb19844761ff7818fa691cdbc543))
* **YouTube:** Add support version `19.20.35` ([45b5c5d](https://github.com/anddea/revanced-patches/commit/45b5c5dcb5cf7c6880ee4872a994373640e5b637))

# [2.226.0-dev.5](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.4...v2.226.0-dev.5) (2024-06-05)


### Features

* **GmsCore support:** Add `Don't show again` option for battery optimization dialog ([3069354](https://github.com/anddea/revanced-patches/commit/3069354e5e736dbbebc1a85cdde2762a436f1338))

# [2.226.0-dev.4](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.3...v2.226.0-dev.4) (2024-06-01)


### Bug Fixes

* **YouTube - Custom branding icon:** Add `Revancify Yellow` to patch options ([aea7060](https://github.com/anddea/revanced-patches/commit/aea70604ae326ec86ddec5b37d03a06673292545))

# [2.226.0-dev.3](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.2...v2.226.0-dev.3) (2024-06-01)


### Features

* **Custom branding icon:** Add `Revancify Yellow` icon ([#533](https://github.com/anddea/revanced-patches/issues/533)) ([d3bdd97](https://github.com/anddea/revanced-patches/commit/d3bdd97c8afc205fca85627740d3da498afb2121))
* **YouTube - Overlay buttons:** Add content descriptions to overlay buttons for improved accessibility ([4d61417](https://github.com/anddea/revanced-patches/commit/4d6141776c6255bf4fc31173dbedd4fe9cec188f))
* **YouTube Music:** Add `Visual preferences icons` ([8672b10](https://github.com/anddea/revanced-patches/commit/8672b1001a3ccd34102261738cdeb031f97cf572))

# [2.226.0-dev.2](https://github.com/anddea/revanced-patches/compare/v2.226.0-dev.1...v2.226.0-dev.2) (2024-05-31)


### Bug Fixes

* **YouTube - Visual preferences icons:** Typo in QUIC ([409e283](https://github.com/anddea/revanced-patches/commit/409e2831b3c1ab9db1023e5f6257d4d4d327a592))

# [2.226.0-dev.1](https://github.com/anddea/revanced-patches/compare/v2.225.0...v2.226.0-dev.1) (2024-05-31)


### Bug Fixes

* **YouTube - Settings:** `CairoSettings` is applied due to A/B testing ([bad0f92](https://github.com/anddea/revanced-patches/commit/bad0f929853890eaac7a21a4faaad5cf43077f74))
* **YouTube - Spoof client:** Player gestures not working when spoofing with `Android VR` client ([0cdc4f3](https://github.com/anddea/revanced-patches/commit/0cdc4f33c98cc16f5a302f2ca46a93434165bfd3))


### Features

* **YouTube - Spoof client:** Add `Show in Stats for nerds` setting ([b287a61](https://github.com/anddea/revanced-patches/commit/b287a61e480027689ea2ef792a84dcf1c9b002ab))
* **YouTube - Spoof client:** Selectively spoof client for general video / livestreams / Shorts / fallback (unplayable video) ([d92de62](https://github.com/anddea/revanced-patches/commit/d92de62fc05ba4df1343ddf270e78bd3f4e53e58))
* **YouTube Music:** Add support versions `7.02.52` ~ `7.03.51` ([40df716](https://github.com/anddea/revanced-patches/commit/40df7164f7e465d03744b3a7e24fd8f9f1ac3584))
* **YouTube:** Remove `Spoof format stream data` patch ([35aeec3](https://github.com/anddea/revanced-patches/commit/35aeec3e12c8adb64dcfe1396980b9722cf4ccaa))

# [2.225.0](https://github.com/anddea/revanced-patches/compare/v2.224.0...v2.225.0) (2024-05-29)


### Bug Fixes

* Patching failed because of RVX CLI incompatibility ([922d364](https://github.com/anddea/revanced-patches/commit/922d36408b74dc7f9b085e656564df9f01a406ab))
* **Reddit - Hide toolbar button:** Latest version support information ([#378](https://github.com/anddea/revanced-patches/issues/378)) ([0c0752d](https://github.com/anddea/revanced-patches/commit/0c0752d6df50549578dcd0b3ea5c0288e8a6d8d0))
* **YouTube - Custom Branding Icon:** Add missing strings to prevent patch failure ([84e2cb5](https://github.com/anddea/revanced-patches/commit/84e2cb52c250fb6c2fb69bc3a0462ca880a8c9a5))
* **YouTube - Default video quality:** Fix `Skip preloaded buffer` ([fb54626](https://github.com/anddea/revanced-patches/commit/fb54626ee6c0d7b7033b796b5317f0abdd299893))
* **YouTube - Disable splash animation:** Did not work on YouTube v19.17.41+ ([d2182be](https://github.com/anddea/revanced-patches/commit/d2182be8e8feeb2640fe9aea1e90b7a265aa0d3b))
* **YouTube - Hide ads:** `Hide ads` patch does not work on YouTube 18.29.38 ([c150ab2](https://github.com/anddea/revanced-patches/commit/c150ab2be85aa56de28cbff9f32eed2a69fa8688))
* **YouTube - Hide Shorts components:** Exclude `Hide sound metadata label` and `Hide video link label` from `Hide info panel` ([4f5bdcc](https://github.com/anddea/revanced-patches/commit/4f5bdccacee834782525fdcc9367ed39106fa4a8))
* **YouTube - Return YouTube Dislike:** Dislike count sometimes not shown in Shorts ([d821384](https://github.com/anddea/revanced-patches/commit/d82138474e4a544deb5fc37ddd77b87e35b14bbe))
* **YouTube - Return YouTube Dislike:** Fix some RYD issues ([32d6c25](https://github.com/anddea/revanced-patches/commit/32d6c254ffffbc8b09bbf45890cd39488f396123))
* **YouTube - Settings Custom Name:** Fix resource files not found ([#416](https://github.com/anddea/revanced-patches/issues/416)) ([cc4566a](https://github.com/anddea/revanced-patches/commit/cc4566a5499ce7fbe95c82d4c5d27e12fc671c1b))
* **YouTube - SponsorBlock:** `Submit a new segment` button didn't work ([c7e39b3](https://github.com/anddea/revanced-patches/commit/c7e39b3312b4863085eddf6534736c40afd3691a))
* **YouTube - Spoof format stream data:** Check audio tags first ([5589897](https://github.com/anddea/revanced-patches/commit/5589897793d6a6f7e34980ed9b32d051267af48d))
* **YouTube - Spoof format stream data:** Incorrect url is used ([928b459](https://github.com/anddea/revanced-patches/commit/928b459fbd98ed5cc3b63260caef268c882f50a9))
* **YouTube - Spoof format stream data:** Some Uris are not hooked ([e682654](https://github.com/anddea/revanced-patches/commit/e6826546533a2c1adb767b29875663291362fab0))
* **YouTube - Spoof test client:** Spoofing does not work correctly when the `Spoof app version` setting is turned on ([33292a0](https://github.com/anddea/revanced-patches/commit/33292a07279602ab7f8e35fd9a23c5172a4b9b9a))
* **Youtube - Tablet Miniplayer:** Broken controls ([#386](https://github.com/anddea/revanced-patches/issues/386)) ([1b60113](https://github.com/anddea/revanced-patches/commit/1b601130b5bcb3dfa03f590fbc512dbf6a4b841d))
* **YouTube - Translations:** Remove duplicates caused error ([5e904c0](https://github.com/anddea/revanced-patches/commit/5e904c005cb881e8113eb7d41a87c7e738620eb6))
* **YouTube - Video playback:** Default video quality does not apply to Shorts ([eb53500](https://github.com/anddea/revanced-patches/commit/eb53500fb6dc5f07bb36bb6abf531ee61545419f))
* **YouTube Music - Hide ads:** `Hide fullscreen ads` setting also closes non-ad dialogs ([8d03e3f](https://github.com/anddea/revanced-patches/commit/8d03e3f99d40410def975db79761bfb00c56fa01))
* **YouTube:** `Ambient mode control` patch does not work correctly on certain versions ([0f9f79e](https://github.com/anddea/revanced-patches/commit/0f9f79e5c4e7645ae9d788f92a966b59043b5c52))
* **YouTube:** Fix app crashing for some people by reverting fix Shorts looping for some people ([a6f5dd5](https://github.com/anddea/revanced-patches/commit/a6f5dd5d997bd25c8bac130ed5135e57fc74bd9f))
* **YouTube:** Separate `Hide info panels` and `Hide Shorts info panels` ([808d3fb](https://github.com/anddea/revanced-patches/commit/808d3fb89cb27a2d317be2d1f54933aef95b32dc))
* **YouTube:** Speed toast showed fixed value on reset ([2aae719](https://github.com/anddea/revanced-patches/commit/2aae7197aa517f36f0d614b7b419382191d9f1e8))
* **YT Music - Translations:** Use correct resource directory ([78667fa](https://github.com/anddea/revanced-patches/commit/78667fa54654fc68d26042c45cdbb9f5f0ccc187))


### Features

* Refactor and match ReVanced and inotia ([5b4dca0](https://github.com/anddea/revanced-patches/commit/5b4dca03970f887f6caaf3da072ff77276754a61))
* **YouTube - Collapse Button:** Hide collapse button margin ([#415](https://github.com/anddea/revanced-patches/issues/415)) ([6419978](https://github.com/anddea/revanced-patches/commit/6419978ce76fa48cbf157bf4a752af7c291a63c8))
* **YouTube - Force snackbar theme:** Add options for corner radius, background and stroke colors ([eafb7b2](https://github.com/anddea/revanced-patches/commit/eafb7b222c2a39ff2a301a3975838e3e675529a8))
* **YouTube - Fullscreen components:** `Hide related videos in quick actions` setting has been merged into the `Hide related video overlay` setting ([bdcee27](https://github.com/anddea/revanced-patches/commit/bdcee27c001b3e738c7c7c7dde3c7c5888be14d7))
* **YouTube - Hide layout components:** Add `Hide videos based on duration` ([ebd6955](https://github.com/anddea/revanced-patches/commit/ebd69550544d5446bdd98a4257912bd18ec478ef))
* **YouTube - Hide layout components:** Add an option to hide videos with views greater than specified value ([98c2f99](https://github.com/anddea/revanced-patches/commit/98c2f9942dd03f48aee00013307533430306152f))
* **YouTube - Hide shorts components:** Add separate option to hide in player ([7b60297](https://github.com/anddea/revanced-patches/commit/7b60297b0ed5096a9f7533837691d96df4809630))
* **YouTube - Hide shorts components:** Hide comments button if disabled or with label "0" ([299e20b](https://github.com/anddea/revanced-patches/commit/299e20b774408d6f8ec9dc3c6e4274cf43db0bc5))
* **YouTube - Overlay buttons:** Add `Rounded` (old curvy) buttons ([73ab950](https://github.com/anddea/revanced-patches/commit/73ab950ce251e673860826cf32239c451de64122))
* **YouTube - Overlay buttons:** Add `Whitelist` overlay button ([358af9e](https://github.com/anddea/revanced-patches/commit/358af9ee3914bb6912c8f56934cc0d8418a52ce8))
* **YouTube - Player components:** Add setting toggle for `Hide suggested video end screen` ([f4a9c22](https://github.com/anddea/revanced-patches/commit/f4a9c221e128e399e9667b3474d542b84ba9252e))
* **YouTube - Settings:** Add custom name for Extended preference ([#389](https://github.com/anddea/revanced-patches/issues/389)) ([8804b92](https://github.com/anddea/revanced-patches/commit/8804b924ac5db841e458e62cfe69be8424e3b968))
* **YouTube - Settings:** Add search bar for settings ([85cf0c0](https://github.com/anddea/revanced-patches/commit/85cf0c016a20b4fb67c0a7aa1176fdce87d3ad48))
* **YouTube - Spoof format stream data:** improve hook method, fetch to `ANDROID_TESTSUITE` client ([5a066dd](https://github.com/anddea/revanced-patches/commit/5a066ddafcfa459e5b2870bf4f307292e490a070))
* **YouTube - Toolbar components:** Remove `Hide trending searches` setting ([5d2e732](https://github.com/anddea/revanced-patches/commit/5d2e732b20f19fb95b9f91fe9d3409395543586c))
* **YouTube - Translations:** Add compile time option to select app languages ([6356ddc](https://github.com/anddea/revanced-patches/commit/6356ddc5d082c17f39b4f5cf92c2a31a5295aeed))
* **YouTube - Translations:** Add compile time option to select custom language file ([a65679e](https://github.com/anddea/revanced-patches/commit/a65679e2c345065b7fa96fa62f0901085cd3472d))
* **YouTube - Translations:** Add compile time option to select languages ([046a05e](https://github.com/anddea/revanced-patches/commit/046a05e5697b8a7f531e709803e9cb5709e5bbc3))
* **YouTube - Translations:** Update `Chinese Simplified` ([#471](https://github.com/anddea/revanced-patches/issues/471)) ([eb2fe8e](https://github.com/anddea/revanced-patches/commit/eb2fe8ec894ec6d0397ad06bbe7ad71f554dafcd))
* **YouTube - Translations:** Update `Chinese Simplified` ([#492](https://github.com/anddea/revanced-patches/issues/492)) ([e1113d9](https://github.com/anddea/revanced-patches/commit/e1113d91cc8af769988fc3a8c2df3062b06a7f3b))
* **YouTube - Translations:** Update `Chinese Simplified` ([#503](https://github.com/anddea/revanced-patches/issues/503)) ([ee4324b](https://github.com/anddea/revanced-patches/commit/ee4324bf39dfd2eca62044461cb3d7e845ab17d7))
* **YouTube - Translations:** Update `Chinese Traditional` ([#501](https://github.com/anddea/revanced-patches/issues/501)) ([0167c5d](https://github.com/anddea/revanced-patches/commit/0167c5d01d5974af16fc4d2a3fe3a5d0f3a5018d))
* **YouTube - Translations:** Update `Greek` ([#374](https://github.com/anddea/revanced-patches/issues/374)) ([5af0858](https://github.com/anddea/revanced-patches/commit/5af085861592182d23cfe5a451a41a5b70e9f908))
* **YouTube - Translations:** Update `Japanese` ([#457](https://github.com/anddea/revanced-patches/issues/457)) ([b993a5d](https://github.com/anddea/revanced-patches/commit/b993a5dc39380bb54e1b1dcac76cb94a2fa58394))
* **YouTube - Translations:** Update `Japanese` ([#467](https://github.com/anddea/revanced-patches/issues/467)) ([860073b](https://github.com/anddea/revanced-patches/commit/860073b48384dfcbedaf8de7e4f36261fa3e436f))
* **YouTube - Translations:** Update `Japanese` ([#504](https://github.com/anddea/revanced-patches/issues/504)) ([39a1863](https://github.com/anddea/revanced-patches/commit/39a1863cedbdc700fb70b38dd1e04475c539fdee))
* **YouTube - Translations:** Update `Korean` ([#464](https://github.com/anddea/revanced-patches/issues/464)) ([0770f09](https://github.com/anddea/revanced-patches/commit/0770f0944be9cc6bf26cd1218e056dade2990b83))
* **YouTube - Translations:** Update `Spanish` ([#436](https://github.com/anddea/revanced-patches/issues/436)) ([6e384d3](https://github.com/anddea/revanced-patches/commit/6e384d39ea8472b8f103045bb93f7e7bba80c668))
* **YouTube - Translations:** Update `Ukrainian` ([#400](https://github.com/anddea/revanced-patches/issues/400)) ([67c2895](https://github.com/anddea/revanced-patches/commit/67c289576459971d004e1cbb2d2b773918895d73))
* **YouTube - Translations:** Update `Ukrainian` ([#474](https://github.com/anddea/revanced-patches/issues/474)) ([70d9386](https://github.com/anddea/revanced-patches/commit/70d9386b3eb1a4774f9f3f2f394d3d02d29bea90))
* **YouTube - Translations:** Update `Ukrainian` ([#499](https://github.com/anddea/revanced-patches/issues/499)) ([2ec3c02](https://github.com/anddea/revanced-patches/commit/2ec3c02a4fd9a5280f621bfd065be53fe79a0a17))
* **YouTube - VIsual preferences icons:** Add icons to `Player buttons` ([a07b8ec](https://github.com/anddea/revanced-patches/commit/a07b8ecd1184cc54d5c8bb0ae316496e62b27a42))
* **YouTube - Visual preferences icons:** Added more icons ([9dd62ce](https://github.com/anddea/revanced-patches/commit/9dd62ceacaeca8ab1b0b7c7c221e2cebc19a563f))
* **YouTube Music - Player components:** Add `Enable black player background` settings ([c91be5a](https://github.com/anddea/revanced-patches/commit/c91be5a30b99bd46638f8a179c835c89e5c67a1f))
* **YouTube Music - Player components:** Add `Hide audio video switch toggle` setting ([9611f38](https://github.com/anddea/revanced-patches/commit/9611f38db290099f041eefe33896c423e1a1fecc))
* **YouTube Music:** Add support versions `7.01.53` - `7.02.51` ([71019ab](https://github.com/anddea/revanced-patches/commit/71019abba8c66f323b4cc948364bfa2a8d4c7fc8))
* **YouTube:** Add `Force disable Shorts dim` ([8a529ff](https://github.com/anddea/revanced-patches/commit/8a529ffe2efea270348d27d8c1970b02c12adea5))
* **YouTube:** Add `Force snackbar theme` ([2606187](https://github.com/anddea/revanced-patches/commit/2606187a0dca6fa3390a4d66931d70c927e893c9))
* **YouTube:** Add `Spoof client` patch ([5161192](https://github.com/anddea/revanced-patches/commit/5161192ba2fbd3b25e081e573bf4428ec0d1b6c1))
* **YouTube:** Add support versions `19.19.39` - `19.20.34` ([ee43c3e](https://github.com/anddea/revanced-patches/commit/ee43c3e25e1926e9963b9866bdb0c9e8bfe00a42))
* **YouTube:** Hide live chat replay button/label in fullscreen ([0cd9b96](https://github.com/anddea/revanced-patches/commit/0cd9b96c70a1eb5e17d9b3ee6ca81ce313a89eee))
* **YouTube:** Missing patches in the new RVX code ([#488](https://github.com/anddea/revanced-patches/issues/488)) ([3106111](https://github.com/anddea/revanced-patches/commit/310611110a198b7126b5f8037ccddbface263dc3))
* **YouTube:** Remove `Spoof test client` patch ([379e2ed](https://github.com/anddea/revanced-patches/commit/379e2ed903c537b674257251d71a132606ebf6b5))
* **YT Music - Translations:** Add compile time options to select custom language, RVX and app languages ([074d3e2](https://github.com/anddea/revanced-patches/commit/074d3e22c3a16e5c71ea6c7d514bfc11b4576406))


### Reverts

* default landscape mode timeout ([0d91401](https://github.com/anddea/revanced-patches/commit/0d914015accf4ef8a8d98fc607aead33620460ff))

# [2.225.0-dev.25](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.24...v2.225.0-dev.25) (2024-05-28)


### Bug Fixes

* **YouTube - Translations:** Remove duplicates caused error ([5e904c0](https://github.com/anddea/revanced-patches/commit/5e904c005cb881e8113eb7d41a87c7e738620eb6))

# [2.225.0-dev.24](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.23...v2.225.0-dev.24) (2024-05-28)


### Bug Fixes

* **YouTube - Disable splash animation:** Did not work on YouTube v19.17.41+ ([d2182be](https://github.com/anddea/revanced-patches/commit/d2182be8e8feeb2640fe9aea1e90b7a265aa0d3b))
* **YouTube - SponsorBlock:** `Submit a new segment` button didn't work ([c7e39b3](https://github.com/anddea/revanced-patches/commit/c7e39b3312b4863085eddf6534736c40afd3691a))


### Features

* **YouTube - Player components:** Add setting toggle for `Hide suggested video end screen` ([f4a9c22](https://github.com/anddea/revanced-patches/commit/f4a9c221e128e399e9667b3474d542b84ba9252e))
* **YouTube Music - Player components:** Add `Enable black player background` settings ([c91be5a](https://github.com/anddea/revanced-patches/commit/c91be5a30b99bd46638f8a179c835c89e5c67a1f))

# [2.225.0-dev.23](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.22...v2.225.0-dev.23) (2024-05-27)


### Bug Fixes

* **YT Music - Translations:** Use correct resource directory ([78667fa](https://github.com/anddea/revanced-patches/commit/78667fa54654fc68d26042c45cdbb9f5f0ccc187))

# [2.225.0-dev.22](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.21...v2.225.0-dev.22) (2024-05-27)


### Features

* **YouTube - Fullscreen components:** `Hide related videos in quick actions` setting has been merged into the `Hide related video overlay` setting ([bdcee27](https://github.com/anddea/revanced-patches/commit/bdcee27c001b3e738c7c7c7dde3c7c5888be14d7))
* **YouTube - Overlay buttons:** Add `Whitelist` overlay button ([358af9e](https://github.com/anddea/revanced-patches/commit/358af9ee3914bb6912c8f56934cc0d8418a52ce8))
* **YouTube - Toolbar components:** Remove `Hide trending searches` setting ([5d2e732](https://github.com/anddea/revanced-patches/commit/5d2e732b20f19fb95b9f91fe9d3409395543586c))
* **YouTube Music:** Add support versions `7.01.53` - `7.02.51` ([71019ab](https://github.com/anddea/revanced-patches/commit/71019abba8c66f323b4cc948364bfa2a8d4c7fc8))
* **YouTube:** Add `Spoof client` patch ([5161192](https://github.com/anddea/revanced-patches/commit/5161192ba2fbd3b25e081e573bf4428ec0d1b6c1))
* **YouTube:** Add support versions `19.19.39` - `19.20.34` ([ee43c3e](https://github.com/anddea/revanced-patches/commit/ee43c3e25e1926e9963b9866bdb0c9e8bfe00a42))
* **YouTube:** Remove `Spoof test client` patch ([379e2ed](https://github.com/anddea/revanced-patches/commit/379e2ed903c537b674257251d71a132606ebf6b5))

# [2.225.0-dev.21](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.20...v2.225.0-dev.21) (2024-05-21)


### Features

* **YouTube - Translations:** Update `Chinese Simplified` ([#503](https://github.com/anddea/revanced-patches/issues/503)) ([ee4324b](https://github.com/anddea/revanced-patches/commit/ee4324bf39dfd2eca62044461cb3d7e845ab17d7))
* **YouTube - Translations:** Update `Chinese Traditional` ([#501](https://github.com/anddea/revanced-patches/issues/501)) ([0167c5d](https://github.com/anddea/revanced-patches/commit/0167c5d01d5974af16fc4d2a3fe3a5d0f3a5018d))
* **YouTube - Translations:** Update `Japanese` ([#504](https://github.com/anddea/revanced-patches/issues/504)) ([39a1863](https://github.com/anddea/revanced-patches/commit/39a1863cedbdc700fb70b38dd1e04475c539fdee))

# [2.225.0-dev.20](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.19...v2.225.0-dev.20) (2024-05-20)


### Features

* **YouTube:** Missing patches in the new RVX code ([#488](https://github.com/anddea/revanced-patches/issues/488)) ([3106111](https://github.com/anddea/revanced-patches/commit/310611110a198b7126b5f8037ccddbface263dc3))

# [2.225.0-dev.19](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.18...v2.225.0-dev.19) (2024-05-20)


### Features

* **YouTube - Translations:** Update `Ukrainian` ([#499](https://github.com/anddea/revanced-patches/issues/499)) ([2ec3c02](https://github.com/anddea/revanced-patches/commit/2ec3c02a4fd9a5280f621bfd065be53fe79a0a17))

# [2.225.0-dev.18](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.17...v2.225.0-dev.18) (2024-05-20)


### Features

* **YouTube - Settings:** Add search bar for settings ([85cf0c0](https://github.com/anddea/revanced-patches/commit/85cf0c016a20b4fb67c0a7aa1176fdce87d3ad48))


### Reverts

* default landscape mode timeout ([0d91401](https://github.com/anddea/revanced-patches/commit/0d914015accf4ef8a8d98fc607aead33620460ff))

# [2.225.0-dev.17](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.16...v2.225.0-dev.17) (2024-05-19)


### Features

* **YouTube - Translations:** Update `Chinese Simplified` ([#492](https://github.com/anddea/revanced-patches/issues/492)) ([e1113d9](https://github.com/anddea/revanced-patches/commit/e1113d91cc8af769988fc3a8c2df3062b06a7f3b))

# [2.225.0-dev.16](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.15...v2.225.0-dev.16) (2024-05-18)


### Bug Fixes

* **YouTube - Custom Branding Icon:** Add missing strings to prevent patch failure ([84e2cb5](https://github.com/anddea/revanced-patches/commit/84e2cb52c250fb6c2fb69bc3a0462ca880a8c9a5))

# [2.225.0-dev.15](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.14...v2.225.0-dev.15) (2024-05-17)


### Features

* **YouTube - Translations:** Add compile time option to select app languages ([6356ddc](https://github.com/anddea/revanced-patches/commit/6356ddc5d082c17f39b4f5cf92c2a31a5295aeed))
* **YT Music - Translations:** Add compile time options to select custom language, RVX and app languages ([074d3e2](https://github.com/anddea/revanced-patches/commit/074d3e22c3a16e5c71ea6c7d514bfc11b4576406))

# [2.225.0-dev.14](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.13...v2.225.0-dev.14) (2024-05-16)


### Features

* **YouTube - Translations:** Update `Ukrainian` ([#474](https://github.com/anddea/revanced-patches/issues/474)) ([70d9386](https://github.com/anddea/revanced-patches/commit/70d9386b3eb1a4774f9f3f2f394d3d02d29bea90))

# [2.225.0-dev.13](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.12...v2.225.0-dev.13) (2024-05-16)


### Bug Fixes

* **YouTube:** Speed toast showed fixed value on reset ([2aae719](https://github.com/anddea/revanced-patches/commit/2aae7197aa517f36f0d614b7b419382191d9f1e8))

# [2.225.0-dev.12](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.11...v2.225.0-dev.12) (2024-05-16)


### Bug Fixes

* **YouTube - Hide ads:** `Hide ads` patch does not work on YouTube 18.29.38 ([c150ab2](https://github.com/anddea/revanced-patches/commit/c150ab2be85aa56de28cbff9f32eed2a69fa8688))
* **YouTube - Return YouTube Dislike:** Dislike count sometimes not shown in Shorts ([d821384](https://github.com/anddea/revanced-patches/commit/d82138474e4a544deb5fc37ddd77b87e35b14bbe))
* **YouTube - Spoof format stream data:** Check audio tags first ([5589897](https://github.com/anddea/revanced-patches/commit/5589897793d6a6f7e34980ed9b32d051267af48d))
* **YouTube - Spoof format stream data:** Incorrect url is used ([928b459](https://github.com/anddea/revanced-patches/commit/928b459fbd98ed5cc3b63260caef268c882f50a9))
* **YouTube - Spoof format stream data:** Some Uris are not hooked ([e682654](https://github.com/anddea/revanced-patches/commit/e6826546533a2c1adb767b29875663291362fab0))
* **YouTube - Spoof test client:** Spoofing does not work correctly when the `Spoof app version` setting is turned on ([33292a0](https://github.com/anddea/revanced-patches/commit/33292a07279602ab7f8e35fd9a23c5172a4b9b9a))
* **YouTube - Video playback:** Default video quality does not apply to Shorts ([eb53500](https://github.com/anddea/revanced-patches/commit/eb53500fb6dc5f07bb36bb6abf531ee61545419f))
* **YouTube Music - Hide ads:** `Hide fullscreen ads` setting also closes non-ad dialogs ([8d03e3f](https://github.com/anddea/revanced-patches/commit/8d03e3f99d40410def975db79761bfb00c56fa01))
* **YouTube:** `Ambient mode control` patch does not work correctly on certain versions ([0f9f79e](https://github.com/anddea/revanced-patches/commit/0f9f79e5c4e7645ae9d788f92a966b59043b5c52))


### Features

* **YouTube - Spoof format stream data:** improve hook method, fetch to `ANDROID_TESTSUITE` client ([5a066dd](https://github.com/anddea/revanced-patches/commit/5a066ddafcfa459e5b2870bf4f307292e490a070))
* **YouTube - Translations:** Update `Chinese Simplified` ([#471](https://github.com/anddea/revanced-patches/issues/471)) ([eb2fe8e](https://github.com/anddea/revanced-patches/commit/eb2fe8ec894ec6d0397ad06bbe7ad71f554dafcd))
* **YouTube - Translations:** Update `Japanese` ([#467](https://github.com/anddea/revanced-patches/issues/467)) ([860073b](https://github.com/anddea/revanced-patches/commit/860073b48384dfcbedaf8de7e4f36261fa3e436f))
* **YouTube - Translations:** Update `Korean` ([#464](https://github.com/anddea/revanced-patches/issues/464)) ([0770f09](https://github.com/anddea/revanced-patches/commit/0770f0944be9cc6bf26cd1218e056dade2990b83))
* **YouTube Music - Player components:** Add `Hide audio video switch toggle` setting ([9611f38](https://github.com/anddea/revanced-patches/commit/9611f38db290099f041eefe33896c423e1a1fecc))

# [2.225.0-dev.11](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.10...v2.225.0-dev.11) (2024-05-14)


### Features

* **YouTube - Translations:** Add compile time option to select custom language file ([a65679e](https://github.com/anddea/revanced-patches/commit/a65679e2c345065b7fa96fa62f0901085cd3472d))
* **YouTube - Translations:** Add compile time option to select languages ([046a05e](https://github.com/anddea/revanced-patches/commit/046a05e5697b8a7f531e709803e9cb5709e5bbc3))
* **YouTube - Translations:** Update `Greek` ([#374](https://github.com/anddea/revanced-patches/issues/374)) ([5af0858](https://github.com/anddea/revanced-patches/commit/5af085861592182d23cfe5a451a41a5b70e9f908))
* **YouTube - Translations:** Update `Japanese` ([#457](https://github.com/anddea/revanced-patches/issues/457)) ([b993a5d](https://github.com/anddea/revanced-patches/commit/b993a5dc39380bb54e1b1dcac76cb94a2fa58394))
* **YouTube - Translations:** Update `Spanish` ([#436](https://github.com/anddea/revanced-patches/issues/436)) ([6e384d3](https://github.com/anddea/revanced-patches/commit/6e384d39ea8472b8f103045bb93f7e7bba80c668))
* **YouTube - Translations:** Update `Ukrainian` ([#400](https://github.com/anddea/revanced-patches/issues/400)) ([67c2895](https://github.com/anddea/revanced-patches/commit/67c289576459971d004e1cbb2d2b773918895d73))
* **YouTube - VIsual preferences icons:** Add icons to `Player buttons` ([a07b8ec](https://github.com/anddea/revanced-patches/commit/a07b8ecd1184cc54d5c8bb0ae316496e62b27a42))

# [2.225.0-dev.10](https://github.com/anddea/revanced-patches/compare/v2.225.0-dev.9...v2.225.0-dev.10) (2024-05-12)


### Features

* Refactor and match ReVanced and inotia ([5b4dca0](https://github.com/anddea/revanced-patches/commit/5b4dca03970f887f6caaf3da072ff77276754a61))
* **YouTube - Visual preferences icons:** Added more icons ([9dd62ce](https://github.com/anddea/revanced-patches/commit/9dd62ceacaeca8ab1b0b7c7c221e2cebc19a563f))
