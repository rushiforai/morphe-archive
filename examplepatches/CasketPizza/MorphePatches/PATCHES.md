# Patches

> Generated from `patches-list.json` — **v1.4.0** (`main`) · **173 patches** across **12 apps** · back to [README](README.md)

---

## AliExpress (com.alibaba.aliexpresshd)

**Supported versions:** `8.180.0` `8.180.1`

| Patch | Details |
|---|---|
| **Disable analytics** | Stops usage statistics and affiliate link reports. |
| **Disable update prompts** | Removes automatic update dialogs. The Version row in Settings still checks manually. |
| **Enable image saving** | Shows the save button in the full-screen image viewer. |
| **Fix dark mode** | Fixes the screens and web pages the built-in Dark mode leaves white. Requires Android 10 or later. |
| **GmsCore support** | Signs in through GmsCore instead of Google Play Services. Requires GmsCore to be installed. |
| **Remove promotional popups** | Stops coupon offers opening over Home and search results. |
| **Remove promotions and games** | Removes campaign and coupon offers, channel-only deals, registration gift prompts, games, coin offers and entries, and the Fast &amp; Free tab. |
| **Remove sponsored items** | Removes paid placements from search results and product feeds. |
| **Skip splash promotions** | Skips the full-screen promotion shown at launch. |
| **Spoof signature** | Restores product loading on patched installs. |

---

## Deezer (deezer.android.app)

**Supported versions:** `9.0.27.3`

| Patch | Details |
|---|---|
| **Allow any Android Auto host** | Lets Deezer's native and templated car surfaces accept any compatible Android Auto host, including DriveDeck, Gearslip and hosts outside Deezer's package/signature allow-list. Home, Library, Recently played and Explore stay browsable and Deezer's own Up next queue is used. Account, catalogue and playback services are unchanged. |
| **Android Auto API 9 media surface** | Adds Deezer's templated car browser and player for compatible Android Auto hosts. Uses the negotiated car API level, enabling API 9 styling only on API 9 hosts. All compatible custom hosts are allowed; Deezer's real session and queue stay authoritative. |
| **Disable tracking** | Disables the inventoried Deezer analytics and attribution collectors: Adjust initialization and events, Segment event delivery and its Braze destination, the Firebase Analytics/Crashlytics/Performance/Sessions collectors, Facebook automatic app events and advertising IDs. Sign-in, catalogue, playback and functional notifications are retained. |
| **Enable full streaming** | Keeps full-track playback enabled for the signed-in account: removes the preview and device-limit blocks, keeps offline/radio rights, disables the streaming time limit and leaves unlicensed catalogue entries playable through Deezer's own media service. Account, catalogue and playback transport are unchanged. |
| **Enable lyrics** | Opens Deezer's native lyrics view from the legacy and modern players instead of the Premium offer. Keeps native lyrics first and uses matching LRCLIB lyrics when native data is missing. Availability follows usable native or fallback data; LRCLIB metadata lookups use no account credentials. |
| **Enable offline downloads** | Enables Deezer's native album, playlist and Favorite tracks downloads using the offline rights enabled by full streaming. Removes the contextual download upgrade offer. Downloaded media, library registration and offline playback remain native. |
| **Enable queue item selection** | Publishes provider-owned occurrence handles for ordinary media-session Up next selection. Retires changed queues and preserves Deezer's native account checks, queue order and selection dispatch. Grants no playback rights. |
| **Google sign-in through microG-RE** | Google account chooser and sign-in routing through installed microG-RE. Uses Deezer's original OAuth identity through microG compatibility metadata. Google SDK availability checks still apply. Resolves interactive consent from foreground sign-in using Deezer's standard package name. Does not change email, Facebook or Apple sign-in. |
| **Player queue shortcuts** | Adds Add to queue and Play next candidates to the full player menu. Deezer's native resolver decides visibility using the account, track and queue state, and retains its normal confirmation and insertion paths. Grants no additional rights. |
| **Remove advertising** | Removes display, audio, preroll and video advertising using Deezer's existing no-ad paths and playback continuation. |
| **Remove premium upsell UI** | Removes the Premium navigation item, profile promotion, Settings conversion banner and Plan management row, the Downloaded music subscription banner and Listen without ads menu entries, and displays the free plan as Deezer Premium. Account and playback transport are unchanged. |
| **Remove subscription paywalls** | Stops the startup plans page from blocking the app by treating the account as not waiting for payment and skipping the no-freemium startup redirect, stops the Premium tab and the startup Premium surface from blocking the app, redirecting the startup Premium activity to Home, and closes the artist paywall, trial-start and offer-dialog activities after their normal lifecycle starts. Account, sign-in and catalogue services are unchanged. |
| **Search and sort playlists** | Shows native playlist header search and the Sort menu action for playlist management. Keeps Deezer's search, display-order preferences, ownership checks and chart exclusion. Account, content access and playback permissions are unchanged. |

---

## EasyPark (net.easypark.android)

**Supported versions:** `26.40.1`

| Patch | Details |
|---|---|
| **Allow custom Android Auto hosts** | Enables EasyPark on third-party Android Auto systems such as DriveDeck. Only install this patch if you use a third-party system. Optionally restrict access to listed host packages. EasyPark NL sign-in requires MicroG-RE; phone and email sign-in do not work.<br><sub>Options: Allowed host packages</sub> |

---

## EasyPark NL (com.parkmobile)

**Supported versions:** `26.42.4`

| Patch | Details |
|---|---|
| **Allow custom Android Auto hosts** | Enables EasyPark on third-party Android Auto systems such as DriveDeck. Only install this patch if you use a third-party system. Optionally restrict access to listed host packages. EasyPark NL sign-in requires MicroG-RE; phone and email sign-in do not work.<br><sub>Options: Allowed host packages</sub> |

---

## Gboard (com.google.android.inputmethod.latin)

**Supported versions:** `18.8.0.1022711984-beta-arm64-v8a` `18.8.0.1022711984-beta-armeabi-v7a`

| Patch | Details |
|---|---|
| **AI Writing Tools** | Enables Gboard's Writing tools: rewrite and tone changes on selected text, with an optional shared Gemma provider for Proofread, local writing, completion and grammar. |
| **AMOLED dark keyboard** | Turns Gboard's dark keyboard background pure black instead of Google's grey, including the dynamic theme that follows the wallpaper. There is no separate AMOLED tile: choose Dynamic Color in Gboard → Theme, tap Apply, then use Android's dark theme. Light mode and the light theme stay unchanged. |
| **Add Gboard Signature Bypass** | Bypass Gboard's own APK signature whitelist so a patched, re-signed Gboard can use features that verify the signer, such as themes. |
| **Advanced voice typing (NGA)** | Enables Gboard's NGA dictation capabilities, consolidated speech-stack features and long-form dictation. Availability depends on Gboard's recognizer eligibility. |
| **Beta features (18.8)** | Unlocks five new Gboard 18.8 features that are off by default: plain-text quick-paste chip, floating clipboard chip, invisible floating-keyboard resizing, the Emoji2 provider and the swipe-to-remove confirmation. |
| **Block Gboard telemetry** | Stops the identified Clearcut, Play services client metrics and Tenor share-report submissions and disables stock Translate. Local AI Translate, GIF search, downloads and user-initiated feedback remain available. |
| **Change package name** | Installs Gboard under its own package name, alongside the stock Gboard that most phones have built in. On by default, because a patched copy cannot replace the built-in Gboard.<br><sub>Options: Package name</sub> |
| **Clipboard Enhancements** | Enhance clipboard retention time, item count limit, preview lines, countdown/creation time labels, order index, and column count. |
| **Cursor trackpad mode** | Long-press the space bar to use cursor trackpad and lock modes. |
| **Custom Symbols** | Adds a themed toolbar palette with 11 symbol categories for English keyboard layouts. |
| **Custom Theme** | Import custom ZIP themes from Gboard's own theme screen and browse ready-made theme packs, downloaded on demand and verified by checksum. Adds the INTERNET permission. |
| **Custom branding** | Changes Gboard's app name and launcher icon. Choose the Parakeet icon (default), Gboard's original icon or one of five other designs. The name also appears in Android's keyboard list.<br><sub>Options: App name, App icon</sub> |
| **Enable Inline Autofill Suggestions** | Enable Gboard's inline autofill receiver for password managers such as Bitwarden. Requires Android 11+ and an enabled autofill service. |
| **Enable OCR / Scan Text** | Enables Gboard's Scan Text camera entry point and runs it with an OCR engine bundled in the patch, so it works without Play Services. Latin text only. |
| **Frosted Glass** | Add live background blur and custom theme transparency to the keyboard, with separate background and key opacity and an option to extend into the navigation bar. Blur needs Android 12 or newer. |
| **G Logo on Spacebar** | Show a built-in icon or your own PNG, WebP, or JPEG on the spacebar. Keep its original colors or choose a single color, adjust its size, and hide the language label. |
| **Grammar Checker** | Enables Gboard's native grammar-check setting and spelling suggestions on Android 12 or later. |
| **Hidden flags (18.8)** | Adds a Hidden flags screen that forces individual Gboard 18.8 flags through Gboard's own override store: app-specific word biasing, the app-specific suggestion bar and the square search radius. |
| **Incognito Mode Toggle** | Add an Incognito toggle to the Access Point toolbar and configure clipboard and voice typing availability while Incognito mode is active. |
| **Key Shape Selection** | Enables Gboard's Key shape option in theme details, so a theme's keys can follow the theme's own shape instead of being forced square. |
| **Long-Press Editing Shortcuts** | Adds Select all, Undo, Copy, Cut, Paste and Redo to letter menus, with per-key placement. |
| **Parakeet personal dictionary** | Lets Parakeet voice typing spell the names and words in the Voice dictionary's voice correction list, including contact names added there. Parakeet favours them while listening and corrects a sound-alike spelling only when a second listen agrees. Switch it on or off under Parakeet voice typing; it needs a 2 MB spelling download. Requires Parakeet voice typing and Rambler personal dictionary. |
| **Parakeet voice typing** | Uses the speech model selected in Local Model Host through Binder while preserving Gboard's native microphone and dictation UI. Choose Parakeet, Nemotron Streaming or Whisper Tiny and download/enable the model in the host. Gboard can use separately authorized contact names for local dictation with Parakeet Ultra. |
| **Rambler app context** | Rambler also receives the name of the app you dictate in and the text field's hint, so it can match the tone of a chat, an e-mail or a search, and custom instructions can depend on the app. This tells Google which app you are typing in. Requires Rambler voice typing. |
| **Rambler automatic retry (18.8)** | Lets Rambler retry eligible recognition errors automatically using the audio from the current dictation. Rambler may send that audio to Google again. |
| **Rambler contact names** | Adds your contacts' names to Rambler's voice correction list, so Rambler spells them right. Names you delete from the list are not added again; new contacts are added the next time Rambler starts. Needs Gboard's contacts access, which Gboard asks for when you switch on Contact names. Requires Rambler personal dictionary. |
| **Rambler cursor-aware editing** | Rambler also sees the text after the cursor, so spoken edits reach the whole text and dictating in the middle of a text fits in. With text selected, only the selection is sent, so a spoken edit such as "make this more formal" applies to it, and the result is selected again for the next edit. Requires Rambler voice typing. |
| **Rambler custom instructions** | Adds Custom instructions to Gboard settings → Voice typing → Rambler. Your text is added to Rambler's own instructions, not a replacement for them: Rambler receives it with every dictation and follows it for style only, such as spelling, punctuation, vocabulary and tone. For example: "Write every number in digits." Requires Rambler voice typing. |
| **Rambler personal dictionary** | Adds Voice dictionary to Gboard settings → Voice typing, with Gboard's voice correction list: names and words you add, import or export, which Rambler receives with every dictation so it spells them right. Requires Rambler voice typing. |
| **Rambler stop after silence** | Rambler stops by itself after 3 seconds without speech and keeps the text, as when you tap ✓. Change the time (3, 5, 8 or 10 seconds) or switch it off under Gboard settings → Voice typing → Rambler → Stop after silence. Requires Rambler voice typing. |
| **Rambler toolbar &amp; revert extras (18.8)** | Adds the overflow button to the floating Rambler toolbar, keeps rewritten text when you revert a transcript, and passes edit history on the Jetson Lite path. |
| **Rambler voice typing** | Adds Google's Rambler to Gboard settings → Voice typing, as a choice next to Standard voice typing, which Parakeet voice typing renames to Parakeet. Rambler sends your speech to Google's servers, which turn it into finished text and carry out spoken edits. Standard (Parakeet) stays the default. |
| **Rounded Keyboard Panel** | Customize which corners of the keyboard panel are rounded, and set the top and bottom radii separately. Applies to whichever theme is active. |
| **Shift + Backspace Forward Delete** | Hold Shift and press Backspace to delete the next character. |
| **Simple Calculator** | Type an expression and show a scrollable equation plus its answer in Gboard's suggestion row. |
| **Smart Compose** | Expose Text correction &gt; Smart Compose and enable its client-side suggestions. Language, model and app eligibility still apply. |
| **Toolbar Editing Buttons** | Add Select All, Copy, Cut and Paste to the menu. |
| **Top Toolbar Item Count** | Adds a setting for three to eight items in Gboard's top toolbar. |
| **Use Bluetooth microphone** | Shows Gboard's Voice typing → Use Bluetooth microphone setting so dictation can capture from a paired headset. Routing stays Gboard's own decision. |
| **Web Clipboard** | Add the phone-hosted Web Clipboard with browser sync, pairing, and a Quick Settings Tile. |

---

## Google Maps (com.google.android.apps.maps)

**Supported versions:** `26.44.06.1006895251` `26.47.00.1022347503`

| Patch | Details |
|---|---|
| **120 refresh rate** | Lifts the 60 Hz limit Maps puts on itself, on the app and on the map, so it can run at your screen's full refresh rate (such as 120 Hz). Uses more battery, most of all while navigating. Off by default: switch it on on the Customization screen. |
| **Account sheet cleanup** | Removes the "More from this app" label from the account sheet, and keeps the sheet open when you come back from Settings or Customization or tap "Your profile", instead of dropping back to the map. |
| **Add microG-RE support** | Signs in to your Google account through microG-RE (MicroG-RE or ReVanced GmsCore), keeping the name from Change app name. Not for root installs; for original microG, use Add original microG support. |
| **Add original microG support** | Signs in through original microG on ROMs with signature spoofing. Keeps Maps' own package name; allow signature spoofing for it. |
| **Android Auto options** | Adds an Android Auto page to the Customization screen: satellite view in the car, restoring satellite view on startup, and keeping your navatar on car screens. All three are read live, so changing one takes effect without repatching, and Maps' own settings stay the fallback. Nothing here changes Maps' entitlements or downloads extra content. |
| **Any media app** | Navigation's Default media app (Settings &gt; Navigation) offers every music and podcast app that works with Android Auto, such as Poweramp, also where Google switches media controls off. YouTube Music and Spotify only connect to Google's own Maps. |
| **Avoid Flock cameras** | Steers driving directions around Flock cameras: when Google's route passes one, a camera-free way is worked out with BRouter, an OpenStreetMap router, and Maps asks Google again for a route through it, so Google still times and navigates the trip, and keeps it through reroutes. A detour longer than half again the distance is dropped. Off until turned on in Waze &amp; external data source, with Flock cameras; your route's start and end go to brouter.de. Trips with stops are left as they are. |
| **Better offline maps** | Reworks the offline area picker: zooming out really selects more instead of being shrunk to Google's size cap, the box can be resized by dragging its edges and corners, a large area is split into several downloads whose true total size is shown, and areas already downloaded are drawn on the map. Can be turned off on the Customization screen. |
| **Black theme** | AMOLED-black theme. Pins Maps' own dark mode and its separate navigation colour scheme, and remaps colour resources, drawable fills and draw-time paints so no surface is left grey. |
| **Blue pin** | Chromium-coloured flat map pin on every in-app product logo and the search bar's leading icon. |
| **Bypass Play Services checks** | Makes Maps' bundled Play services signature and availability checks always pass, so it runs re-signed and with Play services disabled or absent, and lets it load tiles, search and routing by sending Google's own package and certificate in the identity headers the Maps backend checks. Where Play services rejects the re-signed app, Maps degrades instead of crashing. Also skips Google's "isn't Play Protect certified" page, and with no Play services at all uses Android's own Cronet so the map still loads. |
| **Change app name** | Sets the launcher and app-switcher name, with a choice of launcher icon styles on light or dark backgrounds.<br><sub>Options: App name, App icon</sub> |
| **Change package name** | Installs alongside stock Google Maps under its own package name. On by default, because stock Maps comes built into most phones and cannot be replaced by a patched copy.<br><sub>Options: Package name</sub> |
| **Customization screen** | Adds a Customization row under Settings on the account sheet, with switches for the patches here that can be turned back off inside the app. |
| **Flock cameras** | Puts Flock and other license plate reader cameras on the map, from OpenStreetMap -- the cameras DeFlock's volunteers map -- and chimes and shows a note when one is coming up ahead. Off until turned on in Waze &amp; external data source, a row on the account sheet, because it downloads the ones near you from an OpenStreetMap server, over the same area as the speed cameras. |
| **Follow playing media** | Navigation's media controls show what an app is playing, also apps that refuse Maps such as Pocket Casts and TIDAL. Needs notification access (Customization), not on root mount installs. |
| **Hide ads and clutter** | Hides promoted map pins (on the map, in search results and along a route) and "Sponsored" search results, Gemini's AI summaries ("Know before you go" and the review summary), the row of businesses under an address on its place sheet, the home tab's Explore feed and the Explore / Contribute / You tabs. Each can be switched back on on the Customization screen. |
| **Legacy icon** | Uses the flat multicolour pin Maps had before the 2025 gradient icon as the launcher icon and on the screen Maps opens with. With Add microG-RE support, microG's C sits in the pin's circle. |
| **Location provider toggle** | Adds a Location source choice to the Customization screen: Android's own location providers, microG-RE's or Google Play services' fused provider. With Android, neither is ever asked for a location. A source that is missing or disabled is never used, so location keeps working without it. Also keeps the network (Wi-Fi/cell) provider registered when no fused provider answers, instead of GPS only, so a fix does not go stale indoors.<br><sub>Options: Default to Play services location</sub> |
| **Native navigation for any Android Auto host** | Shows Maps' own car interface, as in Google's Android Auto, on any Android Auto compatible host: Google's Android Auto and community hosts such as DriveDeck, Gearslip, MyCar, Flywheel, BetterAuto, AndroidAuto and AARE. Maps draws its map, turn and ETA cards, buttons, search, settings and route panels itself; the host shows the screen, passes touches through and supplies its keyboard for typing. |
| **Offline saved places** | Save places without a Google account, kept only on the phone: Save opens Maps' own "Place saved" sheet (Want to go, Travel plans, Starred places, Favorites, your own lists, a note), and a "Local saved" row on the account sheet rebuilds Maps' You tab -- your recent places, your lists and labels (Home, Work, your own) -- with export and import (backup file, KML, Google Takeout's saved lists and Saved Places.json, several files or the whole Takeout .zip at once). It also has a Timeline: where the phone has been, grouped into days and visits, kept only on the phone, with GPX export. Recording is off until switched on there; it shows a notification while it runs. With Add microG-RE support, Maps' own Save keeps syncing to your account and Local saved instead copies the account's saved lists to the phone (Pull from Google account). |
| **Power saving mode** | Brings the Pixel-only power saving mode to every phone: while driving with navigation, press the power button and Maps shows only key information such as the next turn on a black screen. Turn it on or off in Settings &gt; Navigation &gt; Power saving mode. Pixels that have it built in keep Google's own version unless Power saving mode is turned on in Power Saving Options, a row on the account sheet under Customization, which also has: a navigation button that opens the power saving screen without locking the phone, switching to it by itself when idle, a speedometer on it, a lower frame rate, and its black map in navigation or all over Maps. |
| **Proxy** | Adds a Proxy screen to Customization that sends Maps' own traffic, map data included, through an HTTP proxy -- for example Orbot's (127.0.0.1:8118) to use Tor. Map data never falls back to a direct connection: if the proxy stops, Maps stops loading. Needs a recent Play services network engine (Cronet); Maps warns when it cannot take the proxy. |
| **Receive alerts from a third-party application** | Receives road alerts, current speed, speed limits and average-speed zones from a third-party application through an extendable provider interface, and shows them as map pins, car pills, chimes and voice. Today it supports the patched Waze (De-Waze) and Flitsmeister from Dutch App Patches (gitlab.com/johninnld/nl-morphe-patches), plus bearinmind's Waze Share alerts with Maps feed; further providers can be added. Choose a provider in Waze &amp; external data source; external data is off by default. Updated patched providers start silently and are monitored while Maps is in use. Complete provider setup and location permissions once. |
| **Rectangle shapes** | Squares off rounded corners across the UI, including the two round navigation buttons. |
| **Remove permissions** | Removes permissions that only serve Google-account features or Google's data collection: background location, physical activity, contacts, microphone (voice search stops working), camera (Lens and Live View stop working), car speed, advertising ID, push messages and Google services settings. Left out with Add microG-RE support, whose account features need them. |
| **Remove sign-in prompts** | Removes Google's sign-in prompts: the first-launch "Make it your map" page, the search screen's "Tired of typing?" card and the account sheet's "Sign in" pill. Tapping "Your profile" (or the pill, where it still shows) answers with a "Can't sign in" toast instead of nothing. With Add microG-RE support, which signs in, only the first-launch page and the card go. |
| **Remove telemetry** | Points the Firebase Installations and Play services compliance check-ins at an unresolvable host, stops every ad impression and click ping from being sent, and deregisters Google's logging, performance-monitoring, survey and Location History libraries and the on-device federated-learning services. With Add microG-RE support, Firebase Installations and Location History are left alone, so Timeline, account sync and push messages keep working. |
| **Speed cameras** | Chimes and shows a note when a speed or red light camera is coming up ahead, and puts the cameras on the map, from OpenStreetMap. Off until turned on in Waze &amp; external data source, a row on the account sheet, because it downloads the cameras near you from an OpenStreetMap server -- an area you choose there, about 25 to 175 km across. |
| **Speeding chime** | Plays a chime when your speed passes the speed limit during navigation, as Waze does. Maps itself only turns its speedometer red. When it chimes is chosen in Waze &amp; external data source, a row on the account sheet. |
| **Trim account menu** | Removes Your Timeline, Location sharing, Your data in Maps and Help &amp; feedback from the account sheet. Left out with Add microG-RE support, whose account features need them. |
| **Use the system voice for navigation** | Uses the phone's selected text-to-speech engine for Maps navigation instead of requiring Google TTS. Select DriveDeck in Android's text-to-speech settings to hear Maps with the local DriveDeck voice. If no system engine is ready, Maps keeps its original voice. |
| **Zoom controls in navigation** | Adds +, − and reset tiles during turn-by-turn that change the navigation zoom while the camera keeps following the car. |

---

## Home Assistant (io.homeassistant.companion.android)

**Supported versions:** `2026.10.1-full`

| Patch | Details |
|---|---|
| **Allow any Android Auto host** | Lets any Android Auto compatible host connect to Home Assistant's car screens, including DriveDeck, Gearslip, MyCar, Flywheel, BetterAuto, AndroidAuto and AARE, whatever its package name or signing key. Google's Android Auto keeps working. |
| **Android Auto** | Ports the Automotive build to Android Auto and compatible templated hosts. Keeps Home Assistant's native car screens, phone sign-in and real host-provided car data, and retains Automotive behavior on devices that provide it. |

---

## Reolink (com.mcu.reolink)

**Supported versions:** `4.64.3.20261023`

| Patch | Details |
|---|---|
| **Change package name** | Installs Reolink under its own package name, alongside the Reolink from the Play Store. On by default, because a patched copy cannot update the Play Store Reolink.<br><sub>Options: Package name</sub> |
| **Custom branding** | Changes Reolink's app name and launcher icon. Defaults to "Reolink AA" with the Reolink AA icon; Reolink's original icon is also available.<br><sub>Options: App name, App icon</sub> |
| **Custom layout for Android Auto** | On a car screen, shows Reolink's phone layout across the whole width: the overview and the camera page with its controls, Playback and Quick reply. Full screen still shows the video alone, and Back returns from it and then to the overview, without rotating. Applies on every screen other than the phone's own, whichever car host shows it. Nothing changes on the phone. |
| **Doorbell calls through Android Auto** | Experimental. Presents doorbell rings as native Telecom audio calls for Android Auto's Answer, Reject, Hang up and mute controls. Keeps the visitor connection inside Reolink without opening a video screen. Needs microphone permission; real car audio acceptance is pending. |
| **Fix push notification registration** | Uses Reolink's original Firebase installation identity so the re-signed app can register for push notifications, also with a changed package name. Keeps Android's installed identity and native FCM delivery. |
| **Parked app for Android Auto** | Declares Reolink a parked video app, so Android Auto and car hosts like DriveDeck list it on the car screen by themselves. Android Auto still needs Unknown sources in its developer settings for a patched app. |

---

## SoundCloud (com.soundcloud.android)

**Supported versions:** `2026.11.02-release`

| Patch | Details |
|---|---|
| **Disable analytics** | Stops SoundCloud's TrackingHandler from storing and dispatching analytics events. Other tracking SDKs and online services remain active. |
| **Disable consent popup** | Uses SoundCloud's no-op consent controller to skip the OneTrust popup. Does not grant consent or disable tracking; select Disable analytics separately. |
| **Enable SoundCloud Go** | Enables local Go+ plan controls and the offline_sync, no_audio_ads and hq_audio feature switches from the /configuration response, hides Go upsells and consumer-plan transition screens, and disables client ad requests and display placements. SoundCloud's servers still decide which streams, downloads and audio quality the account may fetch: high-bitrate audio and encrypted offline copies stay tied to a real Go+ subscription. |
| **Home in Android Auto** | Fills the car Home tab with regular cover tiles from the phone's Home, using the app's existing account. Tracks, mixes and artists play; playlists and albums open. Publishes the real playback queue for Up next, with queue item selection. Falls back to SoundCloud's original car Home if the phone Home cannot load. |
| **Ignore device limit** | SoundCloud signs in on up to ten devices: the /configuration response marks the device authorized or not, and only the app itself enforces that -- a new sign-in that is marked unauthorized never finishes, the server can also refuse the registration request outright, and a configuration refresh signs an existing device out and revokes its token. This patch skips the registration call at sign-in and ignores the unauthorized state, so signing in and staying signed in no longer depend on it. The install then stays unregistered in SoundCloud's device list, and if the servers ever enforce the count beyond these handshakes, the patch cannot help. |

---

## Spotify (com.spotify.music)

**Supported versions:** `9.1.94.1929`

| Patch | Details |
|---|---|
| **Android Auto Up next** | Publishes the player's real upcoming tracks to the media session on accounts whose peek-next restriction would otherwise hide the car's Up next list. |
| **Android Auto support** | Allows compatible Android Auto hosts to connect to Spotify's native car screen and browse Home, Recently played and Library. |
| **Block popup ads** | Blocks fullscreen promotions ("Pendragon" messages) shown when opening the app. |
| **Disable ad breaks** | Disables the ad slots that play ads between songs. Experimental. |
| **Enable debuggable** | Marks the app debuggable so diagnostic tools (for example shell-mode Frida on a non-rooted device) can attach to the process. Does not change any app behaviour. |
| **Force play order** | Sends shuffle=false in the app's SetShuffleState request so albums and playlists play in order. The native player may still apply a server restriction; shuffle-on is sacrificed while this patch is enabled. |
| **Hide Premium tab** | Removes the "Premium" tab from the bottom navigation bar. |
| **Hide ad sections** | Removes brand ad sections from the home and search page. |
| **Hide download buttons** | Hides the download button on tracks, albums, playlists and podcasts. Downloads, offline cache and account entitlements are unchanged; only the control is removed. |
| **Hide playlist ads** | Removes ads embedded into playlists. |
| **Hide premium context-menu rows** | Removes Download and Start a Jam (and the related premium-only Jam rows) from song, album and playlist context menus. Playback, library and sharing actions stay. |
| **Hide premium settings sections** | Removes Advertising, Download quality, Downloads and streaming, Offline, Storage and DJ sections from Settings. Playback, account, social and car settings stay. |
| **Hide shuffle controls** | Removes the shuffle and Smart Shuffle buttons. Spotify Free still enforces its shuffled queue, so the controls cannot hold an off state; playback, queue and library actions remain. |
| **Hide video ads** | Disables the video ad plugin of the now playing view. |
| **Hide video shelves (safe)** | Drops video/watch sections from Spotify's resolved Home feed, so video podcast and music-video shelves are not shown. |
| **Remove shuffle restriction** | Stops the Free 'Want to control how you listen?' upsell and lets the app use normal play order/shuffle controls. The account tier and server-side playback rules are unchanged. |
| **Sanitize sharing links** | Removes the tracking parameters (si, utm_source) from shared and copied links. |
| **Show Premium in the account row** | Displays Premium instead of Free account/Free plan on the account and plan rows. This is a label change only; the account tier and every entitlement stay unchanged. |
| **Skip audio ads** | Asks Spotify's own player to skip an audio ad through its media-session next command, and mutes the stream only when the player refuses. Enabling "Device broadcast status" in the Spotify settings improves the ad detection. |

---

## Tuya Smart Life (com.tuya.smart)

**Supported versions:** `7.12.6`

| Patch | Details |
|---|---|
| **Allow any Android Auto host** | Lets any Android Auto compatible host connect to Tuya Smart Life's car screens, including DriveDeck, Gearslip, MyCar, Flywheel, BetterAuto, AndroidAuto and AARE, whatever its package name or signing key. Google's Android Auto keeps working. |

---

## Waze (com.waze)

**Supported versions:** `5.26.90.901` `5.27.0.1`

| Patch | Details |
|---|---|
| **Alert distances** | How early each alert is announced.<br><sub>Options: Police, Hazards, Crashes, +6 more</sub> |
| **All moods** | Unlocks all moods, including beta moods, and remembers your selection across launches. You can turn off Remember my mood in Customization. |
| **Allow any Android Auto host** | Lets any Android Auto compatible host connect to Waze's car screens, including DriveDeck, Gearslip, MyCar, Flywheel, BetterAuto, AndroidAuto and AARE, whatever its package name or signing key. Google's Android Auto keeps working. |
| **Allow high refresh rate** | Lets Waze select supported phone display modes up to an adjustable ceiling. Does not guarantee rendering FPS.<br><sub>Options: Refresh rate ceiling (Hz)</sub> |
| **Auto zoom** | Keeps your auto-zoom choice after settings sync. Choose off, on or by speed.<br><sub>Options: Auto-zoom mode</sub> |
| **Average speed zone bar** | Bar with progress and your average speed in an average speed zone. Off until switched on. |
| **Bigger alert pins** | Bigger alert pins on the map.<br><sub>Options: Pin size (%)</sub> |
| **Bigger speedometer** | Bigger speedometer and speed limit digits.<br><sub>Options: Speed digits (dp), Unit label (dp), Speed limit sign digits (sp), +1 more</sub> |
| **Broadcast navigation data** | Broadcasts current speed, road limits, road alerts and approaching/active average-speed zones locally, including in the background. Includes a silent startup and health API for patched Maps/Vela; no overlay required.<br><sub>Options: Receiver package</sub> |
| **Car alerts as notifications** | Uses car notifications for supported Waze alerts. Availability depends on the car host. |
| **Car reconnect grace period** | Defers Android Auto projection shutdown for brief disconnections. Leaves the phone background timeout unchanged.<br><sub>Options: Reconnect grace period (minutes)</sub> |
| **Car traffic meter** | Enables the traffic meter on supported car navigation screens. |
| **Change app name and icon** | Set the launcher and app-switcher name. Use a bundled icon or select your own square PNG.<br><sub>Options: App name, Launcher icon, Custom launcher PNG</sub> |
| **Extra map info** | Separate switches for an always-visible compass and available toll prices.<br><sub>Options: Always show compass, Toll prices</sub> |
| **Flock cameras** | Chime when a Flock camera is ahead, from OpenStreetMap. No map pins or routing. Off until switched on. |
| **Full black** | True black dark mode for AMOLED screens.<br><sub>Options: Black night map</sub> |
| **Hide ads** | Removes sponsored pins, stop ads and ad tracking. |
| **Hide recent destinations** | Hides the native recent-destination list. Waze still stores the history; favorites and future events stay available. |
| **Lane guidance** | Enables lane guidance and optional straight-ahead hints. Keeps your Waze lane-guidance preference.<br><sub>Options: Straight-ahead hints</sub> |
| **Map skin** | Bigger map labels, a wider arrow and a warm day background.<br><sub>Options: Map labels: huge, Map labels: big, Map labels: medium, +3 more</sub> |
| **Native camera and hazard controls** | Keeps selected Waze camera and crosswalk alerts enabled, including map and notification gates. Needs Waze data.<br><sub>Options: Phone-use cameras, Bus-lane cameras, Carpool-lane cameras, +4 more</sub> |
| **Navigation distances** | Android Auto heads-up distances and the traffic bar threshold.<br><sub>Options: Android Auto heads-up, normal roads (m), Android Auto heads-up, freeways (m), Traffic bar: time in traffic (s)</sub> |
| **No AI reporting** | Turns off Gemini voice reporting. |
| **No Google Assistant** | Removes Google Assistant from Waze. |
| **Open without device location** | Opens Waze with location off and uses it once it is on. Still needs the location permission. |
| **Override car icon** | Import an OBJ and a replaceable PNG texture in Map display. Adjust the size or restore the selected car. |
| **Remove permissions** | Removes contacts, calendar, phone, camera and advertising ID access. |
| **Remove sign-in prompts** | Stops Waze's own reminder to register your account. |
| **Remove telemetry** | No crash reports, usage stats or performance data. Traffic reporting stays. |
| **Report speed limit** | Lets you correct speed limits from the speedometer (unverified). |
| **Share Waze Alerts with external applications** | Shares Waze's road alerts with patched apps on this phone, such as Ungoogled Maps and Vela Maps. Waze must be signed in and open. |
| **Skip consent screens** | Answers privacy and terms consent silently and declines ad personalization without showing a screen. |
| **SoundCloud in Waze** | Adds SoundCloud to Waze's built-in audio player. Show list displays the signed-in Feed and playable mixes, not the personal Library. SoundCloud Home recommendations are not included. |
| **Speed bump controls** | Independent controls to show speed bumps on the map and silence their on-route warnings.<br><sub>Options: Map markers, Silence warnings</sub> |
| **Speed camera alerts** | Chime when a speed camera is ahead, from OpenStreetMap, in any country. No map pins or routing. Off until switched on. |
| **Speed camera sound at any speed** | Plays the camera sound even when you are not speeding. |
| **Speed cameras everywhere** | Camera and police alerts in every country. Camera warnings are illegal in some. |
| **Speed limit controls** | Keeps the speed limit visible and enables limit-drop warnings with an editable distance.<br><sub>Options: Always show speed limit, Limit-drop warnings, Limit-drop warning distance (m)</sub> |
| **Speed limit sign** | One speed limit sign style in every country.<br><sub>Options: Sign style</sub> |
| **Stay awake in the background** | Keeps Waze running without a route so its alerts keep reaching Maps. Uses more battery.<br><sub>Options: Minutes in the background</sub> |
| **Use the system voice for navigation** | Adds System text-to-speech and Voice &amp; Announcements to Voice &amp; sound. Preview and randomize custom phrases or MP3/WAV files. Waze's own audio is the fallback. |
| **YT Music Morphe in Waze** | Adds YT Music Morphe to Waze's built-in audio player. Show list displays supported Home recommendations and mixes, not your personal Library. Available shelves depend on the installed client.<br><sub>Options: Package names, Home shelf titles</sub> |

---
