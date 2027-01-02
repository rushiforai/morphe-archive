# [1.10.0](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.9.0...v1.10.0) (2027-01-01)

### Features

* **Gboard:** the mic key can open any voice keyboard on your phone, not only Google's and FUTO's. Turn its keyboard on in Android's settings, then pick it in No-Google settings, Voice typing, Engine
* **Gboard:** each language can have a voice engine or a Whisper model of its own, thanks to @yair-654 (#52)
* **Gboard:** a slim voice typing window, one line over the toolbar, and a switch that pauses your music while you talk, thanks to @yair-654 (#52)
* **Gboard:** with a Bluetooth headset connected, a button in the voice typing window changes the microphone, thanks to @yair-654 (#55)
* **Gboard:** if the keyboard closes while you talk, your words aren't lost. Open it again and tap "Insert voice text", thanks to @yair-654 (#58)
* **Gboard:** hold the currency key to get the currencies of your other keyboards too. Turn it on under Keyboard, thanks to @yair-654 (#52)
* **Gboard:** the spell checker works in every language Gboard has a dictionary for, not only in about 90, thanks to @yair-654 (#52)
* **Gboard:** Whisper models you imported can be deleted in the settings, thanks to @yair-654 (#52)

### Bug Fixes

* **Gboard:** the keyboard can be made higher when the phone is sideways. Gboard kept so much room for the app that Resize often did nothing there
* **Gboard:** Smart Compose, Grammar check and the emoji search download on GrapheneOS, thanks to @yair-654 (#52)
* **Gboard:** Hebrew and Indonesian have a spell checker again in newer apps on Android 15 and later, thanks to @yair-654 (#52)
* **Gboard:** the screen stays on while you use voice typing, thanks to @yair-654 (#56)
* **Bump:** Noam's Patches shows in the settings for everyone. Bump has two versions of its settings screen, and the row was only on one of them. You can also open it by holding Bump's icon on your home screen
* **Chess.com:** Google sign-in works with MicroG 8. That version has a new name, so chess.com kept saying that MicroG was missing. Older versions still work

# [1.9.0](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.8.2...v1.9.0) (2026-12-26)

### Features

* **Gboard:** search in the settings. Type a word and it finds every setting that has it, Gboard's own too. Switches work right in the results, and Gboard's own settings open on their page
* **Gboard:** Emoji Kitchen has its own page now, like in the original. Tap the arrow at the end of the row, pick two emojis or search, and save the ones you like. The mixes also show up in the emoji search. Update the network helper app first (in No-Google settings, GIFs & stickers), then restart Gboard there
* **Gboard:** emojis that fit the whole sentence, like the original has: "i love you so much" gets a heart and a kiss. There are two, always behind the two best words. For English, Spanish, Portuguese, French, German and Italian, with Dictionaries turned on in No-Google settings, Downloads. They need the new helper app too
* **Gboard:** the keys and the suggestions use Google Sans, the font of the original. Gboard gets it through Google Play services, so until now you saw your phone's font, unless your phone has Google Sans itself
* **Gboard:** use any font file of your own: No-Google settings, Keyboard, "Your own font". And if you liked your phone's font better, Gboard's own Font setting in Preferences goes back to it
* **Gboard:** an Undo button at the end of the suggestions when autocorrect changed a word, like in the original
* **Gboard:** tap a misspelled word and its corrections show above the keys, not in a window over your text. For that Gboard has to be the spell checker in Android's settings
* **Gboard:** emojis and symbols stay open when you turn the phone
* **Gboard:** a floating keyboard shows you where to drop it to get the normal one back
* **Gboard:** Arabic has the layout "abc" now: type "marhaba" and pick مرحبا. For that turn on Dictionaries in No-Google settings, Downloads
* **Gboard:** with a physical keyboard, sentences start with a capital letter, and a small sign tells you that Caps Lock is on

### Bug Fixes

* **Gboard:** installing or updating the network helper app always brings up Android's question now. Sometimes an old settings page came back instead

# [1.8.2](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.8.1...v1.8.2) (2026-12-26)

### Bug Fixes

* **Gboard:** on Android 12L, installing the network helper app from the settings works again. Since 1.8.0 the Install button did nothing there

# [1.8.1](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.8.0...v1.8.1) (2026-12-26)

### Features

* **Bump:** Map without root. Google only sends its map to an app signed by amo, so without root the map used to stay empty. Now you get a free one from OpenStreetMap there, in Bump's own colors: light, dark and satellite, with names in your language, and a globe when you zoom all the way out. With root (Root mount mode) Bump keeps Google's map
* **Bump:** a clone made with Clone Bump has a map now too, the same free one

# [1.8.0](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.7.0...v1.8.0) (2026-12-26)

### Features

* **Bump:** a new app in the source, for Bump 2.141.0. It needs root: pick Root mount mode in Morphe Manager. Installed without root the map stays empty, because Google only sends it to an app signed by amo
* **Bump:** Ghost mode, a button on the map under the bell. While it's on, Bump doesn't send that you have the app open, that you're in a chat, or what you're typing, and your location keeps sharing. Hold the button to turn it off
* **Bump:** Hide that I looked, so friends don't see you in their profile or map viewers when you open their profile or check their spot
* **Bump:** Fake my location: hold a spot on the map and friends see you there. It isn't a mock-location app, so Bump doesn't mark the spot as faked
* **Bump:** No location while closed, so Bump follows you only while it's open and doesn't ask for the "Allow all the time" permission
* **Bump:** Hide my calls and Hide my battery: friends don't see that you're on a call, and see a battery percent you pick
* **Bump:** Sticker bursts: hold a sticker through a countdown, let go, and send as many at once as you type
* **Bump:** Friends' stickers on the side, a small list in the corner instead of Bump's full-screen takeover
* **Bump:** See friends' music without connecting Spotify, Hebrew and Arabic the right way round in chat, and a switch for features Bump keeps off
* **Bump:** Client side premium unlock shows Bump Club's look on your phone only, Hide Bump Club banner removes its ad, and Disable analytics and trackers quiets Amplitude, AppsFlyer, Firebase Analytics and Sentry
* **Bump:** No forced update keeps the app from locking you out. Clone Bump installs it next to the real app, but the map stays empty in the clone
* **Chess.com:** the patches are for chess.com 4.10.40 now, in place of 4.10.38
* **Block Blast:** the patches are for Block Blast 11.2.5 now, in place of 11.2.2
* **Gboard:** No-Google settings look like Gboard's own pages now and open with a short list: privacy, downloads, GIFs & stickers, keyboard, clipboard, voice typing, translation and backup. No more scrolling through everything
* **Gboard:** when the keyboard tells you something is missing, like a dictionary or an API key, a Settings button next to it opens the right page
* **Gboard:** a change that needs a restart shows the restart button by itself
* **Gboard:** "Share usage statistics" and "Improve for everyone" start turned off, and Gboard doesn't collect anything for them anymore. You find both in Gboard's own privacy settings
* **Gboard:** clear the clipboard in one tap. Pinned items stay, and Undo brings the rest back. Turn it on under Clipboard
* **Gboard:** pinned items can come first in the clipboard, above the recent ones. Turn it on under Clipboard, thanks to @yair-654 (#48)
* **Gboard:** a black background in dark mode, for OLED screens. Turn it on under Keyboard
* **Gboard:** select text and type a quote, a bracket or * _ ~ and it goes around the text instead of replacing it. Turn it on under Keyboard
* **Gboard:** the volume keys can move the cursor while you type. In an empty field they still change the volume. Turn it on under Keyboard
* **Gboard:** more buttons for the toolbar: copy, cut, paste, select all, incognito, and one that turns autocorrect off only in the app you're in. Turn them on under Keyboard
* **Gboard:** swipe down on the toolbar to close the keyboard. Turn it on under Keyboard
* **Gboard:** less empty space under the keyboard with gesture navigation, on Android 14 and up. Turn it on under Keyboard
* **Gboard:** gmail.com and others show above the keys once you type the @ in an email field. Turn it on under Keyboard
* **Gboard:** rounded top corners for the keyboard, under Keyboard too
* **Gboard:** emojis that are newer than your phone, like the shaking face, the pink heart or the orca, show up in the apps that can display them, WhatsApp for example. The original Gboard gets them through Google Play services, here they come with the keyboard. A switch under Keyboard shows them in every app
* **Gboard:** a row of your favorite emojis above the keyboard in every app. Gboard has it only in a few, not in Telegram or Instagram for example. Turn it on under Keyboard
* **Gboard:** only letters on the keys, without the small numbers and symbols. Touch & hold still types them. Turn it on under Keyboard
* **Gboard:** the translate panel can detect the language you type in and tells you which one it found. That happens on your phone too
* **Gboard:** translating with the Firefox models is faster now, and English to Japanese, Korean and Chinese works too. If you already have one of those languages, pick it again in the list to get the missing part
* **Gboard:** the window of offline voice typing looks like the rest of Gboard

### Bug Fixes

* **Chess.com:** Hide Premium-only content also hides the New Year sale banner on Home
* **Chess.com:** Limits as toasts also stops the sale window that opens by itself on Home
* **Gboard:** a Firefox language you just downloaded could be missing from the translate panel, or work in one direction only, until Gboard restarted
* **Gboard:** with the Firefox models a short text could come out twice, like "Merci ! Merci !"
* **Gboard:** the translate panel asked you to agree that your text goes to Google. That was wrong, it's translated on your phone, so it doesn't ask anymore
* **Gboard:** downloading a voice or translation model without the network helper app only failed. Now it offers to install the helper first, and without internet it tells you which site it can't reach
* **Gboard:** with "Always use incognito mode" on, the microphone was crossed out everywhere. Offline voice typing works in incognito now, since nothing leaves your phone
* **Gboard:** copied passwords stayed in the clipboard as long as everything else if you keep its history longer. They go after 1 hour again, unless you pin them
* **Gboard:** on a phone without Google Play services, a notification asked you to install them every time Gboard started
* **Gboard:** on Android 12 offline voice typing didn't know your keyboard's language and guessed it from what it heard. Now it uses the language you're typing in
* **Gboard:** when importing models from a folder broke off halfway, because the phone was full for example, half a model stayed and the keyboard crashed every time you translated with it
* **Gboard:** if you refused the microphone for good, the button that asks for it did nothing. It opens Android's page for it now
* **Gboard:** "Rate us" and "Help & feedback" in Gboard's settings only led to Google and did nothing here, so they're gone
* **Gboard:** our settings pages stayed light when the phone went dark while they were open
* **Gboard:** patching it showed "1 warning" in Morphe Manager, though nothing was wrong
* **Gboard:** the list of blocked calls was full of the same line. Now each one shows once, with how often it happened


# [1.7.0](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.6.3...v1.7.0) (2026-12-25)

### Features

* **Any app:** Disable Play Store updates, off unless you pick it, keeps the Play Store from updating the patched app. It doesn't work for root mounts, and going back to the normal app means uninstalling first
* **Chess.com:** the patches are for chess.com 4.10.38 now, in place of 4.10.29
* **Chess.com:** Google sign-in goes through MicroG-RE, since Google refuses patched apps. It's still in beta
* **Chess.com:** Lichess puzzles by theme, and the ones you missed. Download your puzzles again once to get the themes
* **Chess.com:** Lichess puzzle streaks: every puzzle is harder than the last, until you miss one or take a hint. Pick Streak as the theme
* **Chess.com:** see how often you solve each theme's Lichess puzzles, weakest first. Tap one to practice it, or pick Weak spots for a mix of your three weakest
* **Chess.com:** the next puzzle can come by itself after you solve one, off at first
* **Chess.com:** the accent color can follow your wallpaper
* **Chess.com:** No ads also stops the ad tracker (AppsFlyer)
* **Chess.com:** arrows on the new live game screen
* **Chess.com:** Home can hide the quick start button and the Year in Chess banner
* **Block Blast:** the patches are for Block Blast 11.2.2 now, in place of 11.0.8
* **Geocaching:** the patches are for Geocaching 10.26.0 now, in place of 10.21.0
* **Geocaching:** export your lists to GPX files, for GPS units and c:geo
* **Geocaching:** a switch shows experimental features Groundspeak hasn't opened to everyone, like More Stats and the Events calendar
* **Geocaching:** cache attributes show, also offline and in GPX files, the map filters by event date and photos download in their original size
* **Gboard:** your own stickers and GIFs. Add pictures under GIFs & stickers in No-Google settings and they show in the GIF tab under Mine, with no internet and no helper app. They go out as stickers in WhatsApp and Telegram, moving WebP ones too
* **Gboard:** Emoji Kitchen, off until you turn it on under GIFs & stickers. The mixes show above the emojis and the pictures come from Google through the network helper app
* **Gboard:** it types like the original now. Google's servers tell the original Gboard how to read your swipes and taps, and this one never asks them, so it ran on rough built-in values. Now it has the original's: fewer wrong words when you swipe, and a wrong word gets fixed once the next one shows it, like "what time us it" to "what time is it"
* **Gboard:** more emojis while you type: two for a word, and they stay after the space
* **Gboard:** Smart Compose: gray text that finishes your sentence while you type English. Tap it or swipe on the space bar to take it. Turn it on in Gboard patches, together with Download dictionaries from Google. It runs on your phone, so what you type stays there
* **Gboard:** Grammar check: blue lines under grammar mistakes in English, Spanish, French and Portuguese, on your phone too. Turn on Download dictionaries from Google and pick Gboard (no Google) as the spell checker under Corrections & suggestions
* **Gboard:** Chinese, Japanese and Korean can be typed. They need dictionaries Gboard gets from Google, so Download dictionaries from Google fetches those too now, and the words for emoji search in other languages
* **Gboard:** Download dictionaries from Google also gets the big English (US) dictionary the original has, and what it needs to tell two languages apart when you type in both
* **Gboard:** with a physical keyboard, autocorrect works in German, Spanish, French, Italian, Polish and Portuguese too, not only in English
* **Gboard:** more buttons in the toolbar's menu, as in the original: undo, resize, language, emoji and, when the phone is sideways, a split keyboard
* **Gboard:** in the list of languages, a menu next to each one moves it up or down
* **Gboard:** on tablets Gboard's settings open in two panes, the list on the left and the page on the right
* **Gboard:** a calculator: type = after a sum, like 25*4=, and tap the answer above the keys. Turn it on under Keyboard
* **Gboard:** Gboard's landscape and gradient themes are back in the theme list once you turn on Download themes from Google
* **Gboard:** a new switch, Language key works right after typing. Gboard ignores the language key for a moment after every letter, so a quick switch got lost. With the switch off it waits 0.3 seconds like the original, not 0.5
* **Gboard:** a swipe on the space bar can change the language instead of moving the cursor. Turn it on under Keyboard
* **Gboard:** Remember the language in each app: an app opens with the language you last switched to in it
* **Gboard:** back up the keyboard to one file and restore it: settings, languages, learned words, clipboard and your stickers
* **Gboard:** the keyboard can float by itself when you turn the phone sideways
* **Gboard:** Space after a suggestion can be turned off, so a word you pick above the keyboard comes without one
* **Gboard:** the emoticon tab can be hidden too
* **Gboard:** Gboard 18.8.4 can be patched too, as an experimental version, and 18.2.4 is gone. 18.5.4 is still the one to use

### Bug Fixes

* **Chess.com:** playing a Lichess puzzle again no longer changes your puzzle rating a second time
* **Chess.com:** no more gray box on the welcome screen with AMOLED black
* **Geocaching:** caches opened by a link or code show their real type and favorites
* **Geocaching:** finds and hides sorted by distance start from where you are
* **Geocaching:** a cache page no longer hangs on a dead connection, and found caches still show as found offline after a restart
* **Gboard:** translating with the Firefox models gave nonsense in most languages, like Spanish, French, German, Russian and Arabic. They translate properly now
* **Gboard:** no more "Could not load suggestions" or random GIFs above the emojis. That was Emoji Kitchen, which had no way to load here
* **Gboard:** on Android 15 and up the keyboard fills the whole width when you turn the phone sideways. A strip of the app used to show next to the camera
* **Gboard:** when voice typing or a GIF source fails, the keyboard shows why. Android hid those messages while the keyboard's notifications were off
* **Gboard:** the first dictionary download no longer gives up when the network helper app takes a moment to start
* **Gboard:** Android's spell checker list had two entries with the same name when Google's Gboard was still installed. Ours is Gboard (no Google) spell checker now

# [1.6.3](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.6.2...v1.6.3) (2026-12-09)

### Bug Fixes

* **Gboard:** Write in text fields works with a stylus. Turn on Download handwriting models from Google in No-Google settings and restart Gboard, and the network helper app downloads the handwriting models it needs
* **Gboard:** a download through the network helper app no longer fails right after the helper sat idle

# [1.6.2](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.6.1...v1.6.2) (2026-12-09)

### Bug Fixes

* **Chess.com:** Stockfish analysis downloads again in Morphe Manager 2.10. Its patcher has no certificates of its own, so the download now checks github.com with your phone's certificates

# [1.6.1](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.6.0...v1.6.1) (2026-12-03)

### Features

* **Block Blast:** the patches are for Block Blast 11.0.8 now, in place of 10.8.1, thanks to @amfakh (#42)

### Bug Fixes

* **Chess.com:** Game Review by Local Stockfish or Lichess works again on 4.10.29. chess.com changed how a review is put together, so every review stopped at 99% and failed
* **Chess.com:** Stockfish no longer shows on the analysis board of a daily game you're still playing, where chess.com itself has no engine

# [1.6.0](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.5.2...v1.6.0) (2026-11-27)

### Features

* **Chess.com:** the patches are for chess.com 4.10.29 now, in place of 4.10.18
* **Chess.com:** AMOLED black also makes the bottom bar black
* **Gboard:** the patches are for Gboard 18.5.4 now, the version GboardWu moved to. 18.2.4 still works in this release
* **Gboard:** the mic can open Google voice typing (Speech Services by Google), which works offline, in place of Whisper, once its keyboard is on in Android's settings
* **Gboard:** the FUTO Voice Input app can be the voice typing engine too, thanks to @yair-654 (#40)
* **Gboard:** the clipboard can keep items longer than 1 hour, up to forever, and show more than its 5 latest
* **Gboard:** the space bar's row can be made shorter, so the keyboard takes less of the screen

### Bug Fixes

* **Geocaching:** a new account no longer gets stuck on a blank map after signing in. The screen that suggests a first cache is a Google map, which stays blank without Google's key, so it's skipped, as the app itself does once an account has a few finds

# [1.5.2](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.5.1...v1.5.2) (2026-11-26)

### Bug Fixes

* **Chess.com:** Stockfish analysis patches again in Morphe Manager 2.7. Manager 2.7 runs patches in a new Java runtime that can't look up github.com on some phones, so the Stockfish download failed. When that happens, the patch now looks the address up over DNS over HTTPS, thanks to @quwi26 for finding the cause

# [1.5.1](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.5.0...v1.5.1) (2026-11-07)

### Bug Fixes

* **Block Blast:** the mods no longer disappear after you close and reopen the game. Its newer updater downloaded a game update in the background and swapped it in at the next start, and it's blocked now
* **Chess.com:** board coordinates show again with Board colors on. Its two coordinate colors were swapped, so each label took the color of its own square, thanks to @quwi26

# [1.5.0](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.4.3...v1.5.0) (2026-10-29)

### Features

* **Gboard:** a new Keep the clipboard switch under Always use incognito mode, on by default, so copying and pasting keeps working while everything else stays incognito. Private browser tabs stay protected like in normal Gboard

### Bug Fixes

* **Block Blast:** the mods stay on every launch. The game was quietly loading its own downloaded update when it restarted, which is why the mods came and went

# [1.4.3](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.4.2...v1.4.3) (2026-10-29)

### Bug Fixes

* **Chess.com:** Time controls under a minute patches again in Morphe Manager 2.2.0 when Morphe's own patches are patched along
* **Chess.com:** the Stockfish download tries 3 times, and if it still fails it tells you which server didn't answer and what to check

# [1.4.2](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.4.1...v1.4.2) (2026-10-27)

### Bug Fixes

* **Chess.com:** Lichess puzzles work when you're signed out of chess.com. Its own guest puzzles got in the way and every puzzle ended in "Something went wrong"

# [1.4.1](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.4.0...v1.4.1) (2026-10-26)

### Bug Fixes

* **Chess.com:** Analyze with Lichess works again. Lichess moved its game pages and started asking for a login to export games, so every game ended in "Lichess couldn't import this game"

# [1.4.0](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.3.0...v1.4.0) (2026-10-26)

### Features

* **Chess.com:** Local Stockfish also marks moves Excellent and Good
* **Geocaching:** sign in to geocaching.com again from the map's menu
* **Geocaching:** logging a Premium-only cache tells you geocaching.com won't take it from a Basic account

### Bug Fixes

* **Chess.com:** Lichess puzzles no longer run into chess.com's daily puzzle limit, and the Puzzles tab keeps its own rating and progress after them, thanks to @hyzor
* **Chess.com:** rotating the phone during a Lichess puzzle no longer ends in "Resource not found"
* **Chess.com:** downloading a big puzzle pack no longer freezes the app
* **Chess.com:** chess.com's own Game Review shows its real move comments again
* **Geocaching:** map search finds caches again
* **Geocaching:** your finds show as found, deleting lists works, Trails doesn't ask for Premium and the terrain map is fixed
* **Block Blast:** the mods stay after the game goes online, and phones that lost them get them back without clearing data

# [1.3.0](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.2.0...v1.3.0) (2026-10-18)

### Features

* **Gboard:** dictionaries for languages other than English, so Italian, Hebrew and the rest get word suggestions and autocorrect. Turn on Download dictionaries from Google in No-Google settings, and the helper app fetches them from Google's dictionary folder and nowhere else
* **Gboard:** with that switch off, a note on the keyboard tells you when a language has no dictionary
* **Gboard:** a new Always use incognito mode switch, so Gboard doesn't learn from what you type or keep history in any app

### Bug Fixes

* **Gboard:** GIF providers no longer needs an error message the 18.2.4 beta build doesn't have

# [1.2.0](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.1.0...v1.2.0) (2026-10-18)

### Features

* **Chess.com:** Game Review asks who reviews each game: chess.com, Lichess with your Lichess account, or Stockfish 19 on your phone, offline and with no daily limit. The local and Lichess reviews are still in beta
* **Chess.com:** Stockfish shows its best moves on finished games, the analysis boards and the game explorer, with an eval bar where chess.com has none. The patch downloads the official Stockfish 19 (80 MB) while Morphe Manager patches, so patching needs internet
* **Chess.com:** Lichess puzzles play offline in chess.com's own puzzle screen and get rated on your phone the way Lichess rates them
* **Chess.com:** a short setup screen the first time you open the patched app
* **Chess.com:** every bot can be played, Play Coach has no daily limit, and content the app itself keeps for Premium opens up
* **Chess.com:** Clone Chess.com (off by default) installs the patched app next to the real one
* **Chess.com:** Review on Lichess is gone, Game Review's Lichess option replaces it

# [1.1.0](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.0.1...v1.1.0) (2026-10-14)

### Features

* **Geocaching:** new app, Geocaching 10.21.0, with every feature as its own switch. Map filters, statistics from your finds, log templates, lists, experimental features and finds and hides sorting work without Premium, and the upgrade badges are gone
* **Geocaching:** caches the app locks behind Premium open too, with what geocaching.com shows your account. Map search comes from geocaching.com as well, and the caches you see on the map or open stay on the phone for offline use
* **Geocaching:** a map that needs no Google key, with free street, satellite, terrain and hybrid layers, that comes back faster when you switch tabs
* **Geocaching:** a native description viewer, photo downloads and one sign-in for the app and the website

### Bug Fixes

* **Gboard:** the app icon works again and walks you through setup: it opens the keyboard list to turn it on, then the picker to choose it, and Gboard's settings once it's all set

# [1.0.1](https://github.com/ImNoammm/Noams-Morphe-Patches/compare/v1.0.0...v1.0.1) (2026-10-06)

### Bug Fixes

* **Block Blast:** Block themes no longer fails when you patch in Morphe Manager. Android's regex engine rejected one of its patterns, thanks to @alan7383 for the fix (#4)

# 1.0.0 (2026-10-02)

### Features

* **Chess.com:** arrows and marked squares in every game, your own board and accent colors, AMOLED black, the website's Arcade animations, a Home screen and bottom bar you choose, time controls under a minute and Game Review on Lichess, with no ads, rating prompts or Premium upsells
* **Block Blast:** Classic trays dealt by the iOS game's own code, its color, block, menu and animation themes and its extra effects, no ads, no revive offer, no impossible trays, a quicker game over and an optional fake best score
* **Gboard:** no internet permission and no Google services, voice typing and translation that run on the phone, GIFs from sources you pick through a small helper app, and the keyboard no longer mirrors for right-to-left languages, plus a few features ported from jasonwu1994's Gboard patches
