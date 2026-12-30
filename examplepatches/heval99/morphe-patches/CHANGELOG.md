## 4.0.0 (2026-12-29)

In this release: 176 new patches and changes to 77 of the 118 supported apps (1 new app, 67 with patch changes, 32 with a new supported version). Removed: 14 patches and 1 app.

### Important
- Needs Morphe Manager 2.11.0 or newer. Update Morphe Manager before you update these patches
- Apps with GmsCore support (CamScanner, Fishing Points, FotMob, GPS Map Camera, 365Scores, Shazam, Sofascore, Truecaller) now need MicroG 8. Install it next to MicroG 7, let it copy your accounts, patch these apps again, and remove MicroG 7 last
- WeMuslim is no longer patched for now: the app closes at start unless it is signed by its developer. It can come back when a patched install is shown to work

### Highlights
- Most optional patches of Sofascore, FotMob, Flashscore, 365Scores, Samsung Keyboard and Truecaller are now selected in Manager, so you can find them in Patch settings. Their switches start off: the apps stay the same until you turn one on
- In Sofascore, FotMob, Flashscore and 365Scores, "Show hidden matches for now" in Patch settings turns your match filters off until the app closes
- **New apps:** Felicity
- **In several apps:** Patch settings has a new look, is much shorter and keeps your earlier choices, so you can go back after an import, profile or reset
- **New in 12 apps:** Hide main tabs
- **New in 8 apps:** Disable nags
- **New in 6 apps:** Disable rating prompts
- **Most new patches:** Sofascore (23), Flashscore (13) and FotMob (12)

### New apps
- **Felicity:** `0.0.38_alpha-play` · 1 patch
- **Felicity - New patch:** Enable Premium — Unlocks the full version

### Shared changes
- Improved: Patch settings has a new look, is much shorter and keeps your earlier choices, so you can go back after an import, profile or reset. The info pop-ups of many options show a small Off and On drawing, a reset, profile, import or Calm mode can be undone, and turning on a switch also turns on what it needs. Switches of one kind, such as tabs, cards or sports, are now one row with a list to tick, with the app's own icons where it has them. Saved choices stay as they were. It also has a list of recently changed options and a reset for a single page
- Improved: GmsCore support now works with MicroG 8, which has a new package name
- Improved: Hide countries and Only show picked countries keep their own picks now, so switching between them no longer turns hidden countries into the only ones shown. Restoring an older backup keeps its meaning
- Fixed: Patch settings shows the restart button on every page, asks before it replaces or deletes a profile, says which settings need another patch, and no longer leaves two options of one choice on
- Fixed: Spoof signature now also covers a copy of the signature that Android may have saved before the app started. This should make the CamScanner filters work on phones where they still did nothing
- Fixed: Tick boxes in long lists of Patch settings react to a tap again; before, only a tap on the name did

### #Notepad · 5.4.4.19080

- **#Notepad - New patch:** Themed icon — Lets the app icon follow Android's themed icons

### 365Scores · 15.0.4

- **365Scores - New patch:** Copy match details — Adds a button to match pages that copies the match as text
- **365Scores - New patch:** Default match tab — Adds a setting to open match pages on the tab you choose
- **365Scores - New patch:** Disable telemetry — Disables analytics, tracking and crash reports
- **365Scores - New patch:** Hide competition cards — Adds switches to hide cards on competition pages
- **365Scores - New patch:** Hide competition types — Adds switches that hide women's, youth, reserve, friendly and lower league competitions
- **365Scores - New patch:** Hide competitions by name — Hides competitions whose name has one of your words
- **365Scores - New patch:** Hide finished matches — Hides today's finished matches on All Scores
- **365Scores - New patch:** Hide match tabs — Adds switches to hide tabs on the match page
- **365Scores - New patch:** Keep screen on during matches — Keeps the screen on while a match page is open
- **365Scores - Improved:** The competitions and countries you can hide are sorted by type and continent, big football countries first, and you can show only the countries you pick or hide lower leagues
- **365Scores - Improved:** Spoiler-free mode covers the match page and other screens, and shows the result after full time
- **365Scores - Improved:** The filters for the match lists are together in one section, Match filters, in the same order as in the other sports apps
- **365Scores - Improved:** Patch settings can show hidden matches until the app closes, and lists what will change before a profile or backup replaces your settings
- **365Scores - Fixed:** Hidden competitions and Hidden countries work again and their lists fill up. New popups are covered by Disable nags, and Spoiler-free mode has clearer texts
- **365Scores - Fixed:** The app's own alert banner no longer gives away the score of a match you marked as spoiler-free
- **365Scores - Changed:** Hide competitions, Hide countries and Hide main tabs are now on by default

### Action Launcher · 53.0

- **Action Launcher - New patch:** Keep app drawer position — The app drawer opens where you left it instead of at the top
- **Action Launcher - New patch:** Lock desktop when screen turns off — Locks an unlocked desktop again when the screen turns off, if you have used the desktop lock before

### AdGuard · 4.16.3

- **AdGuard - New patch:** Retry failed filter downloads — Retries filter downloads that break off partway

### AdGuard (Android TV) · 4.16.3

- **AdGuard (Android TV) - New patch:** Retry failed filter downloads — Retries filter downloads that break off partway

### AiScore · 4.3.5

**Supported version:** `4.3.3` → `4.3.5`

- **AiScore - New patch:** Disable nags — Removes the rating prompt and optional update prompts
- **AiScore - New patch:** Hide main tabs — Hides the tabs you choose from the bottom bar

### Aqua Mail · 2.8.4

**Supported version:** `2.8.3` → `2.8.4`

- **Aqua Mail - New patch:** Warn about forgotten attachments — Asks before sending when your message mentions an attachment but has none
- **Aqua Mail - Improved:** Clean tracking links also cleans links you copy or share from an email

### Århus Stiftstidende · 15.32

- **Århus Stiftstidende - New patch:** Article line spacing — Sets the space between the lines in articles

### B.T. · 4.5.8

- **B.T. - New patch:** Follow system text size — Shows articles in the text size set on your phone

### Berlingske · 4.5.8

- **Berlingske - New patch:** Follow system text size — Shows articles in the text size set on your phone

### BeSoccer · 6.8.0

- **BeSoccer - New patch:** Disable nags — Hides the new features, subscription, rating and survey popups
- **BeSoccer - New patch:** Hide main tabs — Hides the tabs you choose from the bottom bar
- **BeSoccer - New patch:** Hide news tabs — Hides the tabs you choose on the news page

### Bleacher Report · 11.16.0.40

- **Bleacher Report - New patch:** Disable update prompts — Disables the optional update prompt
- **Bleacher Report - New patch:** Hide main tabs — Hides the tabs you choose from the bottom bar

### BlueMail · 2.2.456

- **BlueMail - New patch:** Clean tracking links — Removes tracking parameters from links you open in emails

### Bookly · 2.4.7

**Supported version:** `2.4.5` → `2.4.7`

- **Bookly - New patch:** Hide main tabs — Hides the tabs you choose from the bottom bar
- **Bookly - New patch:** Skip ad consent form — Skips the ad consent form
- **Bookly - Improved:** Enable Premium also stays active when offline

### Brave Browser · 1.101.68

**Supported version:** `1.101.67` → `1.101.68`

- **Brave Browser - New patch:** Choose long-press menu entries — Adds a page menu entry where you choose what the menu for links, pictures and videos shows
- **Brave Browser - New patch:** External download manager — Lets you send downloads to another app, such as a download manager
- **Brave Browser - New patch:** Scroll with volume keys — Scrolls the page with the volume keys while no sound is playing
- **Brave Browser - Fixed:** The Userscripts screens should now open on Root Mount installs and no longer sit under the system bars. The install review shows the libraries a script loads
- **Brave Browser - Fixed:** Fullscreen mode keeps the toolbars away while you type, and the two-finger swipe works in the middle of a page
- **Brave Browser - Fixed:** The Brave Origin page shows analytics, statistics reporting and Web Discovery as off when they are off
- **Brave Browser - Changed:** Disable ads, Disable telemetry, Hide promotional prompts and Stop promo notifications are now on by default

### Business Calendar 2 · 2.56.0

- **Business Calendar 2 - New patch:** Hide What's new — Stops the What's new screen from opening after an update

### CamScanner · 7.31.5.2612090000

**Supported version:** `7.31.0.2612020000` → `7.31.5.2612090000`

- **CamScanner - New patch:** Disable nags — Hides start-up surveys, offers and tips, and the rating prompt
- **CamScanner - Fixed:** Scan filters work again when Spoof signature was not ticked
- **CamScanner - Fixed:** GmsCore support now brings the signature patches along, which the filters need
- **CamScanner - Changed:** The signature patches already keep the not-genuine message away, so Hide piracy warning is no longer needed
- **CamScanner - Removed:** Hide piracy warning

### Castbox · 11.27.0-261014339

- **Castbox - New patch:** Hide Community tab — Hides the Community tab from the bottom bar
- **Castbox - New patch:** Let the screen turn off in the player — Stops the audio player from keeping the screen on

### CCleaner · 26.16.1

- **CCleaner - Improved:** Disable ads also hides the upgrade button at the top and the other apps in the Tools tab

### CREX · 26.12.06

**Supported version:** `26.12.04` → `26.12.06`

- **CREX - Fixed:** Fixed a crash on launch caused by one of the app's ad networks

### Digi Sport · 1.1.17

**Supported version:** `1.1.16` → `1.1.17`

- **Digi Sport - New patch:** Hide main tabs — Hides the tabs you choose from the bottom bar

### Easy Homescreen · 1.10.37

- **Easy Homescreen - New patch:** Larger font sizes — Adds two larger choices to the font size setting
- **Easy Homescreen - Fixed:** Hide sponsored content no longer crashes the launcher, and also removes the Shopping folder

### EasyNotes · 1.3.69.1223

**Supported version:** `1.3.68.1207` → `1.3.69.1223`

- **EasyNotes - New patch:** Disable nags — Removes the rating, promotion, medal, feature tip and What's new popups

### Ekstra Bladet · 2026.09.20

- **Ekstra Bladet - New patch:** Follow system text size — Shows articles in the text size set on your phone
- **Ekstra Bladet - New patch:** Mute video autoplay — Videos that start on their own play without sound until you tap them

### Eurosport · 8.36.0

- **Eurosport - New patch:** Disable update prompts — Disables the optional update prompt
- **Eurosport - New patch:** Hide main tabs — Hides the tabs you choose from the bottom bar
- **Eurosport - Changed:** Hide partner promotions is now on by default

### Firefox · 162.0.2

**Supported version:** `162.0.1` → `162.0.2`

- **Firefox - New patch:** Bypass paywalls — Bypasses paywalls on supported news websites (Bypass Paywalls Clean by magnolia1234)
- **Firefox - New patch:** Close duplicate tabs — Adds an option to the tab list menu that closes tabs with the same address
- **Firefox - New patch:** Close tabs from tab search — Adds a close button to each result of the tab search
- **Firefox - New patch:** Enable OLED theme — Adds the app's own pure black theme, Darkest, to Settings > Customize
- **Firefox - New patch:** Hide built-in VPN — Hides the built-in VPN and its promo while the VPN is off
- **Firefox - New patch:** Scroll with volume keys — Scrolls the page with the volume keys while no sound is playing
- **Firefox - New patch:** Strip tracking parameters — Removes tracking parameters from links you copy or share

### Firefox Focus · 162.0.2

**Supported version:** `162.0.1` → `162.0.2`

- **Firefox Focus - New patch:** Bypass paywalls — Bypasses paywalls on supported news websites (Bypass Paywalls Clean by magnolia1234)
- **Firefox Focus - New patch:** External download manager — Lets you send downloads to another app, such as a download manager
- **Firefox Focus - New patch:** Strip tracking parameters — Removes tracking parameters from links you copy or share
- **Firefox Focus - Changed:** Move address bar to the bottom is now off by default

### Fishing Points · 4.8.3

- **Fishing Points - New patch:** Disable rating prompts — Disables the prompts to rate the app
- **Fishing Points - New patch:** Hide menu entries — Hides the entries you choose from the side menu

### Flashscore · 26.12.2

**Supported version:** `26.12.1` → `26.12.2`

- **Flashscore - New patch:** 12-hour time — Shows match times with AM and PM
- **Flashscore - New patch:** Add to calendar — Lets you add an upcoming match to your calendar. Uses the app's older match lists
- **Flashscore - New patch:** Copy match details — Lets you copy a match's teams, score, start and link. Uses the app's older match lists
- **Flashscore - New patch:** Date order — Adds a setting to show dates in the order you choose
- **Flashscore - New patch:** Hide competition types — Adds switches to hide women's, youth, reserve, friendly and lower league competitions
- **Flashscore - New patch:** Hide competitions by name — Hides competitions whose name has one of your words
- **Flashscore - New patch:** Hide countries — Hides the countries you pick in Patch settings from the match lists
- **Flashscore - New patch:** Hide finished matches — Adds a switch to hide today's finished matches
- **Flashscore - New patch:** Hide line-up ratings — Adds a switch to hide player ratings in line-ups
- **Flashscore - New patch:** Hide news with chosen words — Hides articles whose headline has one of your words
- **Flashscore - New patch:** Only show matches between two times — Adds a setting that only shows matches between two times in the match lists
- **Flashscore - New patch:** Quiet hours — Adds quiet hours for match and news alerts
- **Flashscore - New patch:** Separate alert types — Lets you set a sound for each kind of match alert
- **Flashscore - Improved:** The competitions and countries you can hide are sorted by type and continent, big football countries first, and you can show only the countries you pick or hide lower leagues
- **Flashscore - Improved:** The filters for the match lists are together in one section, Match filters, in the same order as in the other sports apps
- **Flashscore - Improved:** Patch settings can show hidden matches until the app closes, and lists what will change before a profile or backup replaces your settings
- **Flashscore - Fixed:** Force edge-to-edge no longer leaves the stock bar colour on some screens
- **Flashscore - Fixed:** Disable ads also hides the "Upgrade to Flashscore+" offer in the settings
- **Flashscore - Fixed:** Hide competitions also hides them in the competition list on the main screen
- **Flashscore - Fixed:** Faster and disabled animations also reach Compose and progress indicators
- **Flashscore - Fixed:** Country names stay readable on a phone set to Turkish
- **Flashscore - Fixed:** The long-press menu says when a competition is hidden with its whole group, and only promises hidden scores and alerts when both are hidden
- **Flashscore - Changed:** Animation speed, Clean shared links, Default match tab, Hide competitions and Keep screen on are now on by default

### Forza Football · 7.0.1

- **Forza Football - New patch:** Default team and tournament tabs — Opens team and tournament pages on the tab you choose
- **Forza Football - New patch:** Hide match and tournament tabs — Hides the tabs you choose on match and tournament pages. Odds are in Hide betting content

### FotMob · 246.18986.20261214

**Supported version:** `245.18750.20261204` → `246.18986.20261214`

- **FotMob - New patch:** Add TV channels to calendar entries — Adds a switch that puts your TV channels in calendar entries
- **FotMob - New patch:** Copy match details — Adds an entry that copies the teams, score, date and link to the match menus
- **FotMob - New patch:** Copy match statistics — Adds an entry to the match page's menu that copies the opened stats as a text table
- **FotMob - New patch:** Default league, team and player tabs — Adds settings to open league, team and player pages on the tab you choose
- **FotMob - New patch:** Default match tab — Adds a setting to open match pages on the tab you choose
- **FotMob - New patch:** Hide competition types — Adds switches that hide women's, youth, reserve, friendly and lower league competitions
- **FotMob - New patch:** Hide competitions by name — Hides competitions whose name has one of the words you type in Patch settings
- **FotMob - New patch:** Hide finished matches — Hides today's finished matches from the match list, except favourites
- **FotMob - New patch:** Hide in line-ups — Adds switches that hide ratings and event icons in match line-ups
- **FotMob - New patch:** Hide league, team and player tabs — Adds switches to hide tabs on league, team and player pages
- **FotMob - New patch:** Quiet hours — Between two times you pick, alerts are dropped and the live match notification pauses
- **FotMob - New patch:** Skip ad consent form — Skips the ad consent form and turns off ads
- **FotMob - Improved:** The floating glass bar keeps tab and badge colours while its highlight slides ([#260](https://github.com/heval99/Heval-Morphe-Patches/issues/260))
- **FotMob - Improved:** With Hide on scroll the glass bar slides away smoothly and the search button stays
- **FotMob - Improved:** The competitions and countries you can hide are sorted by type and continent, big football countries first, and you can show only the countries you pick or hide lower leagues
- **FotMob - Improved:** The filters for the match lists are together in one section, Match filters, in the same order as in the other sports apps
- **FotMob - Improved:** Patch settings can show hidden matches until the app closes, and lists what will change before a profile or backup replaces your settings
- **FotMob - Fixed:** Hide on scroll of the floating navigation bar also works on the Transfer Center and TV Schedule pages
- **FotMob - Fixed:** Hide countries and Hide competitions keep every league and team you follow
- **FotMob - Fixed:** Spoiler-free mode also hides marked results on competition and team pages
- **FotMob - Fixed:** Hide onboarding sheets also hides the pass network introduction
- **FotMob - Fixed:** Spoiler-free mode also hides marked results in the last five matches, knockout brackets, red cards, search and the large team widget
- **FotMob - Fixed:** Turn off animations now always wins when Faster animations is on too
- **FotMob - Changed:** 10 patches are now on by default: 24-hour time, Disable live match notification, Floating navigation bar, Hide competitions, Hide countries, Hide main tabs, Hide match tabs, Hide notification permission prompt, Keep screen on in matches, Open articles in browser

### Futbin · 27.20

- **Futbin - New patch:** Disable rating prompts — Disables the rating prompt
- **Futbin - New patch:** Themed icon — Lets the app icon follow Android's themed icons

### Fyens Stiftstidende · 15.32

- **Fyens Stiftstidende - New patch:** Article line spacing — Sets the space between the lines in articles

### Hevy · 3.6.2

**Supported version:** `3.6.0` → `3.6.2`

- **Hevy - New patch:** Disable rating prompts — Disables the prompts to rate the app after a workout and in the feed
- **Hevy - New patch:** Hide feed cards — Hides the promotion and report cards above the feed. A card about a failed payment stays
- **Hevy - New patch:** Start on the Workout tab — Opens the Workout tab instead of Home when you start the app

### Hyperion Launcher · 2.2.22

- **Hyperion Launcher - Improved:** Extend grid and icon size ranges also allows labels up to 160%

### Interval Timer · 2.3.31

- **Interval Timer - New patch:** Bigger skip buttons — Makes the previous and next buttons of a running timer bigger

### JydskeVestkysten · 15.32

- **JydskeVestkysten - New patch:** Article line spacing — Sets the space between the lines in articles

### Lemur Browser · 2.7.6.049

- **Lemur Browser - New patch:** External download manager — Lets you send downloads to another app, such as a download manager
- **Lemur Browser - New patch:** Scroll with volume keys — Scrolls the page with the volume keys while no sound is playing
- **Lemur Browser - New patch:** Strip tracking parameters — Removes tracking parameters from links you copy or share

### Livescore · 10.7

**Supported version:** `10.6` → `10.7`

- **Livescore - New patch:** Default team and competition tabs — Opens team and competition pages on the tab you choose
- **Livescore - New patch:** Hide match tabs — Hides the tabs you choose on football match pages; the row goes too when fewer than two are left. Odds are in Hide betting content
- **Livescore - New patch:** Open on Favourites — Opens the app on Favourites instead of Scores

### mail.com · 9.23.4

- **mail.com - New patch:** Hide Files — Hides the bottom bar with the Photos/Files tab
- **mail.com - Improved:** Hide upsells also hides more upgrade cards

### Minimalist Launcher · 2.0.2v243

**Supported version:** `2.0.1v242` → `2.0.2v243`

- **Minimalist Launcher - New patch:** Disable rating prompts — Disables the review, recommend and survey prompts

### Monefy · 1.23.9

**Supported version:** `1.23.7` → `1.23.9`

- **Monefy - New patch:** Hide amounts until tapped — Hides amounts until you tap the middle of the chart

### Moon+ Reader · 11.0

**Supported version:** `10.8` → `11.0`

- **Moon+ Reader - Improved:** Disable ads also hides the Remove Ads row in the menu

### MyFitnessPal · 26.50.0

- **MyFitnessPal - New patch:** Compact food diary — Makes the rows of the food diary lower, so more fits on the screen
- **MyFitnessPal - New patch:** Disable streak popups — Removes the streak celebration popups
- **MyFitnessPal - New patch:** Hide main tabs — Hides the tabs you choose from the bottom bar

### Niagara Launcher · 1.16.42

**Supported version:** `1.16.41` → `1.16.42`

- **Niagara Launcher - New patch:** Hide promotions — Hides the Pro offer, changelog, price change and survey tiles on the home screen
- **Niagara Launcher - New patch:** Larger font sizes — Adds 160% and 180% to the font size setting

### Nordjyske · 8.0.21

- **Nordjyske - New patch:** Article line spacing — Sets the space between the lines in articles

### OneFootball · 15.156.1

**Supported version:** `15.155.0` → `15.156.1`

- **OneFootball - New patch:** Default team and competition tabs — Opens team and competition pages on the tab you choose
- **OneFootball - New patch:** Hide team and competition tabs — Hides the tabs you choose on team and competition pages
- **OneFootball - New patch:** Start tab — Opens the app on the tab you choose
- **OneFootball - Improved:** Hide main tabs also works on the newer bottom bar

### Pi Music Player · 3.2.4.0_release_1

**Supported version:** `3.2.3.0_release_1` → `3.2.4.0_release_1`

- **Pi Music Player - New patch:** Disable update prompts — Disables the optional update prompt

### Podcast Republic · 9.17.0-260909124

- **Podcast Republic - New patch:** Let the screen turn off in the player — Stops the audio player from keeping the screen on

### Pro Launcher · v2.4.6

- **Pro Launcher - New patch:** Disable search auto-launch — Search no longer opens the last app left by itself. Tap it or press Enter to open it

### RTÉ News · 10.0.5

- **RTÉ News - New patch:** Disable update prompts — Disables the optional update prompt

### Samsung Keyboard · 5.9.50.48

- **Samsung Keyboard - New patch:** Clipboard filters — Adds filters for phone numbers, websites, emails and images to the clipboard. Turn it on in Patch settings
- **Samsung Keyboard - New patch:** Delete unpinned clips — Lets you pick an age in Patch settings after which unpinned clipboard items are deleted
- **Samsung Keyboard - New patch:** Hide clipboard previews — Hides copied text and pictures in the clipboard and on the suggestion strip. Turn it on in Patch settings
- **Samsung Keyboard - New patch:** More pinned clips — Lets you pin more than 20 clipboard items; phones that keep only 40 also need Bigger clipboard history
- **Samsung Keyboard - New patch:** Own swipe gestures — Lets you pick what a swipe with two or three fingers over the keys does. Turn it on in Patch settings
- **Samsung Keyboard - New patch:** Paste as plain text — Pastes an item you tap in the clipboard without its formatting. Turn it on in Patch settings
- **Samsung Keyboard - New patch:** Paste several clips — Adds a paste button for the items you tick in the clipboard. Turn it on in Patch settings
- **Samsung Keyboard - New patch:** Text editing buttons — Adds a toolbar item with cursor, select, copy and paste buttons
- **Samsung Keyboard - New patch:** Volume keys move the cursor — Moves the cursor with the volume keys while the keyboard is open. With Select on in the text editing row they select text
- **Samsung Keyboard - Fixed:** Key sound and vibration switches stay as you set them, and closing a toolbar panel should no longer crash the keyboard on some Galaxy phones
- **Samsung Keyboard - Fixed:** Removed Always use GIPHY, which had no effect in this version: the keyboard only uses GIPHY now
- **Samsung Keyboard - Fixed:** The text editing row keeps the keyboard theme's colour when Frosted glass is on
- **Samsung Keyboard - Changed:** Key vibration length is now on by default
- **Samsung Keyboard - Removed:** Always use GIPHY

### Shazam · 17.3.0-261203

- **Shazam - New patch:** Disable nags — Hides the rating prompt, the survey card and the cards that suggest Shazam's shortcuts
- **Shazam - New patch:** Export song history — Adds a row to the settings that saves the songs on this phone as a CSV file
- **Shazam - New patch:** Hide song page sections — Hides the sections you choose from the song page

### Simple Radio · 6.3.2

- **Simple Radio - New patch:** Disable rating prompts — Disables the prompts to rate the app
- **Simple Radio - New patch:** Play last station at launch — Plays the last station when the app starts from its icon

### Smart Launcher · 6.6 build 031

- **Smart Launcher - New patch:** App menu while locked — Opens an app's menu with a long press while home screen editing is locked. Turn it on in Patch settings
- **Smart Launcher - New patch:** Lock home screen editing again — Adds settings that lock home screen editing again when the screen turns off or after a while
- **Smart Launcher - New patch:** Patch settings — Adds a screen to turn supported features on or off

### Sofascore · 26.12.14

**Supported version:** `26.12.07` → `26.12.14`

- **Sofascore - New patch:** Add the stadium to calendar entries — Fills in the stadium when you add a match to your calendar
- **Sofascore - New patch:** Add TV channels to calendar entries — Adds a switch that puts the match page's TV channels in calendar entries
- **Sofascore - New patch:** Copy match details — Adds a menu item to the match page that copies the match as text
- **Sofascore - New patch:** Copy match statistics — Adds a menu item to the match page that copies the statistics you opened as a text table
- **Sofascore - New patch:** Default Favorites tab — Adds a setting to open Favorites on the tab you choose
- **Sofascore - New patch:** Default player tab — Adds a setting to open player pages on the tab you choose
- **Sofascore - New patch:** Delay alerts — Adds a setting that shows match alerts later, so a goal alert does not beat your TV stream
- **Sofascore - New patch:** Full standings details — Adds a switch for team logos and the goal difference in the full standings on a phone
- **Sofascore - New patch:** Hide competition cards — Adds switches to hide cards on the competition page
- **Sofascore - New patch:** Hide competition types — Adds a list to hide women's, youth and friendly matches
- **Sofascore - New patch:** Hide competition, team and player tabs — Adds switches to hide tabs on competition, team and player pages
- **Sofascore - New patch:** Hide finished matches — Adds a switch that hides today's finished matches in the Matches tab
- **Sofascore - New patch:** Hide in line-ups — Adds switches to hide ratings or goals, cards and subs in football line-ups
- **Sofascore - New patch:** Hide inbox tips — Stops the app from adding its own tips to your inbox
- **Sofascore - New patch:** Hide news with chosen words — Hides news whose headline or text has one of your words
- **Sofascore - New patch:** Hide player sheet sections — Adds switches to hide the heatmap, rating breakdown and shot map of a player
- **Sofascore - New patch:** Hide shorts and influencer videos — Hides shorts and influencer videos in the Never Miss tab
- **Sofascore - New patch:** Hide trending matches — Hides the Trending matches block on the main screen
- **Sofascore - New patch:** Low memory mode — Experimental: adds a switch for Sofascore's own mode for weak phones. Leaves out some videos and live extras
- **Sofascore - New patch:** Only show matches between two times — Adds a setting that only shows matches between two times in the Matches tab
- **Sofascore - New patch:** Quiet hours — Adds a setting that keeps alerts silent between two times you pick
- **Sofascore - New patch:** Separate red card and penalty alerts — Adds a switch that gives red card and penalty alerts their own Android channels
- **Sofascore - New patch:** Simpler match rows — Adds switches to hide team logos, the bell and small icons in the main match lists
- **Sofascore - Improved:** Spoiler-free mode also hides esports game scores on the Details tab
- **Sofascore - Improved:** The info pop-ups of the hide options in Patch settings show real Off and On pictures
- **Sofascore - Improved:** The competitions and countries you can hide are sorted by type and continent, big football countries first, and you can show only the countries you pick or hide lower leagues
- **Sofascore - Improved:** The filters for the match lists are together in one section, Match filters, in the same order as in the other sports apps
- **Sofascore - Improved:** Patch settings can show hidden matches until the app closes, and lists what will change before a profile or backup replaces your settings
- **Sofascore - Fixed:** Hide promo pop-ups closes the promo sheet in the current version again
- **Sofascore - Fixed:** Start sport also marks the chosen sport at the top; before, the row could mark another sport and ignore a tap on it
- **Sofascore - Fixed:** Glass navigation bar also works with the tinted page backgrounds of Material You
- **Sofascore - Fixed:** Spoiler-free mode also hides the score on the match card of team and competition pages and in the text of a shared picture, and stops alerts for matches of a marked competition
- **Sofascore - Changed:** 21 patches are now on by default: 24-hour time, Animation speed, Date order, Default competition tab, Default match tab, Default team tab, Hide competitions, Hide countries, Hide gambling warning pop-up, Hide main tabs, Hide match cards, Hide match tabs, Hide predictions and challenges, Hide sports, Hide Ticket Tracker, Hide TV channels, Keep screen on, Open links in browser, Slower widget refresh, Start sport, Turn off video autoplay

### SoundHound · 10.5.8

- **SoundHound - New patch:** Hide main tabs — Hides the tabs you choose from the bottom bar
- **SoundHound - New patch:** Skip ad consent form — Skips the ad consent form. Also turns on "Disable ads"

### Taskito · 26.12.3

- **Taskito - New patch:** Disable nags — Removes the rating prompts, timeline tips and the What's new sheet

### The Guardian · 6.244.23717

- **The Guardian - New patch:** Hide headlines with chosen words — Hides articles in sections and topic lists when the headline or summary has a word you choose
- **The Guardian - New patch:** Hide main tabs — Hides the tabs you choose from the bottom bar

### Transfermarkt · 4.4.2

**Supported version:** `4.4.1` → `4.4.2`

- **Transfermarkt - New patch:** AMOLED black — Makes the dark theme pure black on OLED screens
- **Transfermarkt - New patch:** Default start tab — Opens the app on the tab you choose
- **Transfermarkt - New patch:** Disable update prompts — Disables the optional update prompt
- **Transfermarkt - New patch:** Hide main tabs — Hides the tabs you choose from the bottom bar
- **Transfermarkt - New patch:** Open Home on My club — Opens Home on My club instead of News; choose your club in the app first

### Truecaller · 26.49.9

- **Truecaller - New patch:** Block number patterns — Blocks calls from numbers that match your patterns of 3 or more digits, like +1800555#### or 0140*, but never contacts
- **Truecaller - New patch:** Group calls — Lets you choose how the new call log groups calls
- **Truecaller - New patch:** Hide in recent apps — Hides what Truecaller shows in the recent apps screen. Needs Android 13 or newer
- **Truecaller - New patch:** Show the time on older calls — Shows the time next to the day on older calls in the new call log
- **Truecaller - Improved:** The floating glass bar keeps tab and badge colours while its highlight slides ([#260](https://github.com/heval99/Heval-Morphe-Patches/issues/260))
- **Truecaller - Improved:** The glass navigation bar works on Android 12 too and slides away smoothly with Hide on scroll. Showing the number has its own switch for contacts, and Google Drive backup problems are written to the log
- **Truecaller - Improved:** Show the floating navigation bar on Android 11 and older, without blur
- **Truecaller - Fixed:** With the floating navigation bar on, the app no longer closes once when you reopen it after Android cleared it from memory
- **Truecaller - Fixed:** Hide on scroll of the floating navigation bar also works in Messages and the newer Calls list
- **Truecaller - Fixed:** Hide promotions no longer turns off profile view alerts you switched on yourself; Privacy defaults decides about them

### TV 2 Play · 2026.12-1

- **TV 2 Play - New patch:** Disable update prompts — Disables the optional update prompt
- **TV 2 Play - New patch:** Hide main tabs — Hides the tabs you choose from the bottom bar

### Via · 7.7.0

**Supported version:** `7.6.1` → `7.7.0`

- **Via - New patch:** Strip tracking parameters — Removes tracking parameters from links you copy or share

### Viaplay · 26.50.0

- **Viaplay - New patch:** Disable rating prompts — Disables the prompt to rate the app

### Weather Underground · 6.20.1

- **Weather Underground - New patch:** Hide home cards — Hides the cards you choose on the home page
- **Weather Underground - New patch:** Hide news card — Hides the news card on the home page

### WeNote · 6.95

- **WeNote - New patch:** Disable nags — Removes the rating prompt and the cloud sync reminder

### Yahoo Sports · 12.31.0

- **Yahoo Sports - New patch:** Disable nags — Hides the rating prompt and the survey popup
- **Yahoo Sports - New patch:** Disable telemetry — Disables analytics, tracking and crash reporting
- **Yahoo Sports - New patch:** Hide main tabs — Hides the tabs you choose from the bottom bar. Links to a hidden tab open Home

### YouSee Play · 13.13.0 (build 22073)

- **YouSee Play - New patch:** Turn off next episode autoplay — The next episode starts when you tap it, not when the countdown ends

### Compatibility updates
- **Eyecon:** `4.2026.12.14.1611` → `4.2026.12.24.1446`
- **FairEmail:** `1.2344` → `1.2345`
- **L'Équipe:** `10.73.0` → `10.74.0`
- **Mango Launcher:** `1.75` → `1.79`
- **My Talking Tom 2:** `26.6.1.30742` → `26.6.10.31141`
- **NotiAlarm:** `1.3.52` → `1.3.56`
- **SmartWOD Timer:** `1.48.3` → `1.48.6`
- **Structured:** `4.1.2` → `4.1.3`
- **TV Smarters Player Expert:** `11.9.0` → `12.0.2`

### Removed apps
- WeMuslim

### Other changes
- Improved: Skip the ad consent form in FotMob, Bookly and SoundHound; B.T. follows the system text size
- Fixed: Change version code is no longer offered for root mount installs, where it had no effect
- Changed: Ported patches now name the project they come from

### Credits
- Frosted glass, size, hide and voice input parts of the Samsung Keyboard patches from https://github.com/bearinmindcat/morphe-patches (GPL-3.0)
- Brave Origin, Four-column new tab tiles and Custom new tab wallpaper from https://github.com/dh6k/morphe-patches (GPL-3.0)
- Six Brave page, link, display and menu patches and Allow incognito screenshots from https://github.com/beepboopmachine/brave-patches (GPL-3.0)
- Brave's Auto-hide toolbar with accessibility services from https://github.com/zimza1abim/kanye-morphe-patches (GPL-3.0)
- Niagara's numbers tile fix and weather patches from https://github.com/d0nj/morphe-patches (GPL-3.0)
- Listonic prompt, offer and permission patches from https://github.com/JoFSlash/morphe-patches (GPL-3.0)
- WSJ nags, prediction markets and Incognito reading patches from https://github.com/semicoloncolonel/mobile-morphe-patches (GPL-3.0)

### Download and verify

[patches-4.0.0.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0/patches-4.0.0.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0/SHA256SUMS.txt) · [All changes since v3.6.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.6.0...v4.0.0)

Build provenance: `gh attestation verify patches-4.0.0.mpp -R heval99/Heval-Morphe-Patches`

## 4.0.0-dev.12 (2026-12-28)

> Pre-release on the dev channel. Changes since v4.0.0-dev.11. Stable users get these changes with the next stable release.

In this release: 2 new patches and changes to 2 of the 118 supported apps.

Needs Morphe Manager 2.11.0 or newer.

### Firefox · 162.0.2

- **Firefox - New patch:** Bypass paywalls — Bypasses paywalls on supported news websites (Bypass Paywalls Clean by magnolia1234)

### Firefox Focus · 162.0.2

- **Firefox Focus - New patch:** Bypass paywalls — Bypasses paywalls on supported news websites (Bypass Paywalls Clean by magnolia1234)

### Download and verify

[patches-4.0.0-dev.12.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.12/patches-4.0.0-dev.12.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.12/SHA256SUMS.txt) · [All changes since v4.0.0-dev.11](https://github.com/heval99/Heval-Morphe-Patches/compare/v4.0.0-dev.11...v4.0.0-dev.12)

Build provenance: `gh attestation verify patches-4.0.0-dev.12.mpp -R heval99/Heval-Morphe-Patches`

## 4.0.0-dev.11 (2026-12-27)

> Pre-release on the dev channel. Changes since v4.0.0-dev.10. Stable users get these changes with the next stable release.

In this release: 9 new patches and changes to 10 of the 118 supported apps (7 with patch changes, 3 with a new supported version).

Needs Morphe Manager 2.11.0 or newer.

### Highlights
- In Sofascore, FotMob, Flashscore and 365Scores, "Show hidden matches for now" in Patch settings turns your match filters off until the app closes
- **Most new patches:** Sofascore (3)

### 365Scores · 15.0.4

- **365Scores - Improved:** Patch settings can show hidden matches until the app closes, and lists what will change before a profile or backup replaces your settings

### Brave Browser · 1.101.68

- **Brave Browser - New patch:** Choose long-press menu entries — Adds a page menu entry where you choose what the menu for links, pictures and videos shows

### Firefox · 162.0.2

- **Firefox - New patch:** Close tabs from tab search — Adds a close button to each result of the tab search

### Flashscore · 26.12.2

- **Flashscore - New patch:** Hide news with chosen words — Hides articles whose headline has one of your words
- **Flashscore - Improved:** Patch settings can show hidden matches until the app closes, and lists what will change before a profile or backup replaces your settings

### FotMob · 246.18986.20261214

- **FotMob - New patch:** Add TV channels to calendar entries — Adds a switch that puts your TV channels in calendar entries
- **FotMob - Improved:** Patch settings can show hidden matches until the app closes, and lists what will change before a profile or backup replaces your settings

### Samsung Keyboard · 5.9.50.48

- **Samsung Keyboard - New patch:** Clipboard filters — Adds filters for phone numbers, websites, emails and images to the clipboard. Turn it on in Patch settings
- **Samsung Keyboard - New patch:** Paste several clips — Adds a paste button for the items you tick in the clipboard. Turn it on in Patch settings
- **Samsung Keyboard - Improved:** Text editing buttons has a new button that changes the case of the selected text, and a small clipboard history no longer drops new copies when many clips are pinned

### Sofascore · 26.12.14

- **Sofascore - New patch:** Add TV channels to calendar entries — Adds a switch that puts the match page's TV channels in calendar entries
- **Sofascore - New patch:** Hide news with chosen words — Hides news whose headline or text has one of your words
- **Sofascore - New patch:** Low memory mode — Experimental: adds a switch for Sofascore's own mode for weak phones. Leaves out some videos and live extras
- **Sofascore - Improved:** Patch settings can show hidden matches until the app closes, and lists what will change before a profile or backup replaces your settings

### Compatibility updates
- **Eyecon:** `4.2026.12.21.1423` → `4.2026.12.24.1446`
- **Monefy:** `1.23.7` → `1.23.9`
- **TV Smarters Player Expert:** `11.9.0` → `12.0.2`

### Download and verify

[patches-4.0.0-dev.11.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.11/patches-4.0.0-dev.11.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.11/SHA256SUMS.txt) · [All changes since v4.0.0-dev.10](https://github.com/heval99/Heval-Morphe-Patches/compare/v4.0.0-dev.10...v4.0.0-dev.11)

Build provenance: `gh attestation verify patches-4.0.0-dev.11.mpp -R heval99/Heval-Morphe-Patches`

## 4.0.0-dev.10 (2026-12-27)

> Pre-release on the dev channel. Changes since v4.0.0-dev.9. Stable users get these changes with the next stable release.

In this release: changes to 12 of the 118 supported apps. Removed: 1 patch.

Needs Morphe Manager 2.11.0 or newer.

### Highlights
- Most optional patches of Sofascore, FotMob, Flashscore, 365Scores, Samsung Keyboard and Truecaller are now selected in Manager, so you can find them in Patch settings. Their switches start off: the apps stay the same until you turn one on
- **In several apps:** Hide countries and Only show picked countries keep their own picks now, so switching between them no longer turns hidden countries into the only ones shown

### Shared changes
- Improved: Hide countries and Only show picked countries keep their own picks now, so switching between them no longer turns hidden countries into the only ones shown. Restoring an older backup keeps its meaning
- Fixed: Tick boxes in long lists of Patch settings react to a tap again; before, only a tap on the name did

### 365Scores · 15.0.4

- **365Scores - Improved:** The filters for the match lists are together in one section, Match filters, in the same order as in the other sports apps
- **365Scores - Fixed:** The app's own alert banner no longer gives away the score of a match you marked as spoiler-free
- **365Scores - Changed:** 10 patches are now on by default: Copy match details, Default match tab, Hide competition cards, Hide competition types, Hide competitions, Hide competitions by name, Hide countries, Hide finished matches, Hide main tabs, Hide match tabs

### Brave Browser · 1.101.68

- **Brave Browser - Fixed:** The Brave Origin page shows analytics, statistics reporting and Web Discovery as off when they are off
- **Brave Browser - Changed:** Disable ads, Disable telemetry, Hide promotional prompts and Stop promo notifications are now on by default

### Business Calendar 2 · 2.56.0

- **Business Calendar 2 - Changed:** Hide What's new is now on by default

### CamScanner · 7.31.5.2612090000

- **CamScanner - Fixed:** GmsCore support now brings the signature patches along, which the filters need
- **CamScanner - Changed:** Disable nags is now on by default
- **CamScanner - Changed:** The signature patches already keep the not-genuine message away, so Hide piracy warning is no longer needed
- **CamScanner - Removed:** Hide piracy warning

### Eurosport · 8.36.0

- **Eurosport - Changed:** Hide partner promotions is now on by default

### Firefox Focus · 162.0.2

- **Firefox Focus - Changed:** Move address bar to the bottom is now off by default

### Flashscore · 26.12.2

- **Flashscore - Improved:** The filters for the match lists are together in one section, Match filters, in the same order as in the other sports apps
- **Flashscore - Fixed:** The long-press menu says when a competition is hidden with its whole group, and only promises hidden scores and alerts when both are hidden
- **Flashscore - Changed:** 17 patches are now on by default: 12-hour time, Add to calendar, Animation speed, Clean shared links, Copy match details, Date order, Default match tab, Hide competition types, Hide competitions, Hide competitions by name, Hide countries, Hide finished matches, Hide line-up ratings, Keep screen on, Only show matches between two times, Quiet hours, Separate alert types

### FotMob · 246.18986.20261214

- **FotMob - Improved:** The filters for the match lists are together in one section, Match filters, in the same order as in the other sports apps
- **FotMob - Fixed:** Turn off animations now always wins when Faster animations is on too
- **FotMob - Changed:** 20 patches are now on by default: 24-hour time, Copy match details, Copy match statistics, Default league, team and player tabs, Default match tab, Disable live match notification, Floating navigation bar, Hide competition types, Hide competitions, Hide competitions by name, Hide countries, Hide finished matches, Hide in line-ups, Hide league, team and player tabs, Hide main tabs, Hide match tabs, Hide notification permission prompt, Keep screen on in matches, Open articles in browser, Quiet hours

### Niagara Launcher · 1.16.42

- **Niagara Launcher - Changed:** Hide promotions is now on by default

### Samsung Keyboard · 5.9.50.48

- **Samsung Keyboard - Fixed:** The text editing row keeps the keyboard theme's colour when Frosted glass is on
- **Samsung Keyboard - Changed:** Delete unpinned clips, Hide clipboard previews, Key vibration length, Own swipe gestures and Paste as plain text are now on by default

### Sofascore · 26.12.14

- **Sofascore - Improved:** The filters for the match lists are together in one section, Match filters, in the same order as in the other sports apps
- **Sofascore - Fixed:** Start sport also marks the chosen sport at the top; before, the row could mark another sport and ignore a tap on it
- **Sofascore - Fixed:** Glass navigation bar also works with the tinted page backgrounds of Material You
- **Sofascore - Fixed:** Spoiler-free mode also hides the score on the match card of team and competition pages and in the text of a shared picture, and stops alerts for matches of a marked competition
- **Sofascore - Changed:** 36 patches are now on by default: 24-hour time, Animation speed, Copy match details, Copy match statistics, Date order, Default competition tab, Default Favorites tab, Default match tab, Default player tab, Default team tab, Delay alerts, Full standings details, Hide competition cards, Hide competition types, Hide competition, team and player tabs, Hide competitions, Hide countries, Hide finished matches, Hide gambling warning pop-up, Hide in line-ups, Hide main tabs, Hide match cards, Hide match tabs, Hide player sheet sections, Hide predictions and challenges, Hide sports, Hide Ticket Tracker, Hide TV channels, Keep screen on, Only show matches between two times, Open links in browser, Quiet hours, Separate red card and penalty alerts, Slower widget refresh, Start sport, Turn off video autoplay

### Truecaller · 26.49.9

- **Truecaller - Fixed:** Hide promotions no longer turns off profile view alerts you switched on yourself; Privacy defaults decides about them
- **Truecaller - Changed:** Group calls and Hide in recent apps are now on by default

### Other changes
- Fixed: Change version code is no longer offered for root mount installs, where it had no effect

### Download and verify

[patches-4.0.0-dev.10.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.10/patches-4.0.0-dev.10.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.10/SHA256SUMS.txt) · [All changes since v4.0.0-dev.9](https://github.com/heval99/Heval-Morphe-Patches/compare/v4.0.0-dev.9...v4.0.0-dev.10)

Build provenance: `gh attestation verify patches-4.0.0-dev.10.mpp -R heval99/Heval-Morphe-Patches`

## 4.0.0-dev.9 (2026-12-26)

> Pre-release on the dev channel. Changes since v4.0.0-dev.8. Stable users get these changes with the next stable release.

In this release: 37 new patches and changes to 31 of the 118 supported apps.

Needs Morphe Manager 2.11.0 or newer.

### Highlights
- **New in 4 apps:** Article line spacing (Århus Stiftstidende, Fyens Stiftstidende, JydskeVestkysten and Nordjyske)
- **New in 4 apps:** Disable rating prompts (Fishing Points, Futbin, Hevy and Minimalist Launcher)
- **Most new patches:** Samsung Keyboard (4)

### Action Launcher · 53.0

- **Action Launcher - New patch:** Keep app drawer position — The app drawer opens where you left it instead of at the top
- **Action Launcher - New patch:** Lock desktop when screen turns off — Locks an unlocked desktop again when the screen turns off, if you have used the desktop lock before

### Aqua Mail · 2.8.4

- **Aqua Mail - New patch:** Warn about forgotten attachments — Asks before sending when your message mentions an attachment but has none

### Århus Stiftstidende · 15.32

- **Århus Stiftstidende - New patch:** Article line spacing — Sets the space between the lines in articles

### BeSoccer · 6.8.0

- **BeSoccer - New patch:** Hide news tabs — Hides the tabs you choose on the news page

### Business Calendar 2 · 2.56.0

- **Business Calendar 2 - New patch:** Hide What's new — Stops the What's new screen from opening after an update

### CamScanner · 7.31.5.2612090000

- **CamScanner - New patch:** Disable nags — Hides start-up surveys, offers and tips, and the rating prompt

### CCleaner · 26.16.1

- **CCleaner - Improved:** Disable ads also hides the upgrade button at the top and the other apps in the Tools tab

### Ekstra Bladet · 2026.09.20

- **Ekstra Bladet - New patch:** Follow system text size — Shows articles in the text size set on your phone
- **Ekstra Bladet - New patch:** Mute video autoplay — Videos that start on their own play without sound until you tap them

### Firefox · 162.0.2

- **Firefox - New patch:** Close duplicate tabs — Adds an option to the tab list menu that closes tabs with the same address

### Fishing Points · 4.8.3

- **Fishing Points - New patch:** Disable rating prompts — Disables the prompts to rate the app

### Flashscore · 26.12.2

- **Flashscore - New patch:** Only show matches between two times — Adds a setting that only shows matches between two times in the match lists

### FotMob · 246.18986.20261214

- **FotMob - New patch:** Copy match statistics — Adds an entry to the match page's menu that copies the opened stats as a text table

### Futbin · 27.20

- **Futbin - New patch:** Disable rating prompts — Disables the rating prompt

### Fyens Stiftstidende · 15.32

- **Fyens Stiftstidende - New patch:** Article line spacing — Sets the space between the lines in articles

### Hevy · 3.6.2

- **Hevy - New patch:** Disable rating prompts — Disables the prompts to rate the app after a workout and in the feed
- **Hevy - New patch:** Hide feed cards — Hides the promotion and report cards above the feed. A card about a failed payment stays

### JydskeVestkysten · 15.32

- **JydskeVestkysten - New patch:** Article line spacing — Sets the space between the lines in articles

### Livescore · 10.7

- **Livescore - New patch:** Hide match tabs — Hides the tabs you choose on football match pages; the row goes too when fewer than two are left

### mail.com · 9.23.4

- **mail.com - New patch:** Hide Files — Hides the bottom bar with the Photos/Files tab
- **mail.com - Improved:** Hide upsells also hides more upgrade cards

### Minimalist Launcher · 2.0.2v243

- **Minimalist Launcher - New patch:** Disable rating prompts — Disables the review, recommend and survey prompts

### Moon+ Reader · 11.0

- **Moon+ Reader - Improved:** Disable ads also hides the Remove Ads row in the menu

### Niagara Launcher · 1.16.42

- **Niagara Launcher - New patch:** Hide promotions — Hides the Pro offer, changelog, price change and survey tiles on the home screen

### Nordjyske · 8.0.21

- **Nordjyske - New patch:** Article line spacing — Sets the space between the lines in articles

### Pro Launcher · v2.4.6

- **Pro Launcher - New patch:** Disable search auto-launch — Search no longer opens the last app left by itself. Tap it or press Enter to open it

### RTÉ News · 10.0.5

- **RTÉ News - New patch:** Disable update prompts — Disables the optional update prompt

### Samsung Keyboard · 5.9.50.48

- **Samsung Keyboard - New patch:** Delete unpinned clips — Lets you pick an age in Patch settings after which unpinned clipboard items are deleted
- **Samsung Keyboard - New patch:** Hide clipboard previews — Hides copied text and pictures in the clipboard and on the suggestion strip
- **Samsung Keyboard - New patch:** Own swipe gestures — Lets you pick what a swipe with two or three fingers over the keys does
- **Samsung Keyboard - New patch:** Paste as plain text — Pastes text from the clipboard without its formatting. Images are pasted as before
- **Samsung Keyboard - Improved:** Text editing buttons can also show Undo and Redo

### Shazam · 17.3.0-261203

- **Shazam - New patch:** Export song history — Adds a row to the settings that saves the songs on this phone as a CSV file

### Simple Radio · 6.3.2

- **Simple Radio - New patch:** Play last station at launch — Plays the last station when the app starts from its icon

### Sofascore · 26.12.14

- **Sofascore - New patch:** Copy match statistics — Adds a menu item to the match page that copies the statistics you opened as a text table
- **Sofascore - New patch:** Only show matches between two times — Adds a setting that only shows matches between two times in the Matches tab

### The Guardian · 6.244.23717

- **The Guardian - New patch:** Hide headlines with chosen words — Hides articles in sections and topic lists when the headline or summary has a word you choose

### Truecaller · 26.49.9

- **Truecaller - New patch:** Group calls — Lets you choose how the new call log groups calls
- **Truecaller - New patch:** Hide in recent apps — Hides what Truecaller shows in the recent apps screen. Needs Android 13 or newer

### YouSee Play · 13.13.0 (build 22073)

- **YouSee Play - New patch:** Turn off next episode autoplay — The next episode starts when you tap it, not when the countdown ends

### Other changes
- Changed: Ported patches now name the project they come from

### Credits
- Frosted glass, size, hide and voice input parts of the Samsung Keyboard patches from https://github.com/bearinmindcat/morphe-patches (GPL-3.0)
- Brave Origin, Four-column new tab tiles and Custom new tab wallpaper from https://github.com/dh6k/morphe-patches (GPL-3.0)
- Six Brave page, link, display and menu patches and Allow incognito screenshots from https://github.com/beepboopmachine/brave-patches (GPL-3.0)
- Brave's Auto-hide toolbar with accessibility services from https://github.com/zimza1abim/kanye-morphe-patches (GPL-3.0)
- Niagara's numbers tile fix and weather patches from https://github.com/d0nj/morphe-patches (GPL-3.0)
- Listonic prompt, offer and permission patches from https://github.com/JoFSlash/morphe-patches (GPL-3.0)
- WSJ nags, prediction markets and Incognito reading patches from https://github.com/semicoloncolonel/mobile-morphe-patches (GPL-3.0)

### Download and verify

[patches-4.0.0-dev.9.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.9/patches-4.0.0-dev.9.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.9/SHA256SUMS.txt) · [All changes since v4.0.0-dev.8](https://github.com/heval99/Heval-Morphe-Patches/compare/v4.0.0-dev.8...v4.0.0-dev.9)

Build provenance: `gh attestation verify patches-4.0.0-dev.9.mpp -R heval99/Heval-Morphe-Patches`

## 4.0.0-dev.8 (2026-12-26)

> Pre-release on the dev channel. Changes since v4.0.0-dev.7. Stable users get these changes with the next stable release.

In this release: 11 new patches and changes to 16 of the 118 supported apps (13 with patch changes, 4 with a new supported version). Removed: 13 patches and 1 app.

Needs Morphe Manager 2.11.0 or newer.

### Important
- WeMuslim is no longer patched for now: the app closes at start unless it is signed by its developer. It can come back when a patched install is shown to work

### Highlights
- **New in 3 apps:** Skip ad consent form (Bookly, FotMob and SoundHound)
- **Most new patches:** Smart Launcher (3)

### 365Scores · 15.0.4

- **365Scores - Improved:** Spoiler-free mode covers the match page and other screens, and shows the result after full time

### B.T. · 4.5.8

- **B.T. - New patch:** Follow system text size — Shows articles in the text size set on your phone

### Bookly · 2.4.7

- **Bookly - New patch:** Skip ad consent form — Skips the ad consent form

### Brave Browser · 1.101.68

**Supported version:** `1.101.67` → `1.101.68`

- **Brave Browser - Fixed:** Fullscreen mode keeps the toolbars away while you type, and the two-finger swipe works in the middle of a page

### Easy Homescreen · 1.10.37

- **Easy Homescreen - Fixed:** Hide sponsored content no longer crashes the launcher, and also removes the Shopping folder

### Firefox · 162.0.2

- **Firefox - New patch:** Enable OLED theme — Adds the app's own pure black theme, Darkest, to Settings > Customize
- **Firefox - New patch:** Hide built-in VPN — Hides the built-in VPN and its promo while the VPN is off

### Flashscore · 26.12.2

- **Flashscore - Fixed:** Faster and disabled animations also reach Compose and progress indicators
- **Flashscore - Fixed:** Country names stay readable on a phone set to Turkish

### FotMob · 246.18986.20261214

- **FotMob - New patch:** Skip ad consent form — Skips the ad consent form

### Samsung Keyboard · 5.9.50.48

- **Samsung Keyboard - Improved:** Text editing buttons: thinner icons, optional names, and your own order
- **Samsung Keyboard - Fixed:** Removed Always use GIPHY, which had no effect in this version: the keyboard only uses GIPHY now
- **Samsung Keyboard - Removed:** Always use GIPHY

### Smart Launcher · 6.6 build 031

- **Smart Launcher - New patch:** App menu while locked — Opens an app's menu with a long press while home screen editing is locked
- **Smart Launcher - New patch:** Lock home screen editing again — Adds settings that lock home screen editing again when the screen turns off or after a while
- **Smart Launcher - New patch:** Patch settings — Adds a screen to turn supported features on or off

### Sofascore · 26.12.14

- **Sofascore - New patch:** Delay alerts — Adds a setting that shows match alerts later, so a goal alert does not beat your TV stream
- **Sofascore - New patch:** Full standings details — Adds a switch for team logos and the goal difference in the full standings on a phone
- **Sofascore - Fixed:** Hide promo pop-ups closes the promo sheet in the current version again

### SoundHound · 10.5.8

- **SoundHound - New patch:** Skip ad consent form — Skips the ad consent form

### Truecaller · 26.49.9

- **Truecaller - Improved:** Show the floating navigation bar on Android 11 and older, without blur

### Compatibility updates
- **AiScore:** `4.3.3` → `4.3.5`
- **Mango Launcher:** `1.75` → `1.79`
- **Structured:** `4.1.2` → `4.1.3`

### Removed apps
- WeMuslim

### Other changes
- Improved: Skip the ad consent form in FotMob, Bookly and SoundHound; B.T. follows the system text size

### Download and verify

[patches-4.0.0-dev.8.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.8/patches-4.0.0-dev.8.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.8/SHA256SUMS.txt) · [All changes since v4.0.0-dev.7](https://github.com/heval99/Heval-Morphe-Patches/compare/v4.0.0-dev.7...v4.0.0-dev.8)

Build provenance: `gh attestation verify patches-4.0.0-dev.8.mpp -R heval99/Heval-Morphe-Patches`

## 4.0.0-dev.7 (2026-12-25)

> Pre-release on the dev channel. Changes since v4.0.0-dev.6. Stable users get these changes with the next stable release.

In this release: 1 new patch and changes to 19 of the 119 supported apps (5 with patch changes, 17 with a new supported version).

Needs Morphe Manager 2.11.0 or newer.

### Important
- Apps with GmsCore support (CamScanner, Fishing Points, FotMob, GPS Map Camera, 365Scores, Shazam, Sofascore, Truecaller) now need MicroG 8. Install it next to MicroG 7, let it copy your accounts, patch these apps again, and remove MicroG 7 last

### Highlights
- **In several apps:** GmsCore support now works with MicroG 8, which has a new package name

### Shared changes
- Improved: GmsCore support now works with MicroG 8, which has a new package name

### 365Scores · 15.0.4

- **365Scores - Improved:** The competitions and countries you can hide are sorted by type and continent, big football countries first, and you can show only the countries you pick or hide lower leagues

### CREX · 26.12.06

**Supported version:** `26.12.04` → `26.12.06`

- **CREX - Fixed:** Fixed a crash on launch caused by one of the app's ad networks

### Flashscore · 26.12.2

- **Flashscore - New patch:** Hide countries — Hides the countries you pick in Patch settings from the match lists
- **Flashscore - Improved:** The competitions and countries you can hide are sorted by type and continent, big football countries first, and you can show only the countries you pick or hide lower leagues

### FotMob · 246.18986.20261214

**Supported version:** `245.18750.20261204` → `246.18986.20261214`

- **FotMob - Improved:** The competitions and countries you can hide are sorted by type and continent, big football countries first, and you can show only the countries you pick or hide lower leagues
- **FotMob - Fixed:** Hide countries and Hide competitions keep every league and team you follow
- **FotMob - Fixed:** Spoiler-free mode also hides marked results on competition and team pages
- **FotMob - Fixed:** Hide onboarding sheets also hides the pass network introduction
- **FotMob - Fixed:** Spoiler-free mode also hides marked results in the last five matches, knockout brackets, red cards, search and the large team widget

### Sofascore · 26.12.14

**Supported version:** `26.12.07` → `26.12.14`

- **Sofascore - Improved:** The competitions and countries you can hide are sorted by type and continent, big football countries first, and you can show only the countries you pick or hide lower leagues

### Compatibility updates
- **Aqua Mail:** `2.8.3` → `2.8.4`
- **CamScanner:** `7.31.0.2612020000` → `7.31.5.2612090000`
- **Digi Sport:** `1.1.16` → `1.1.17`
- **EasyNotes:** `1.3.69.1218` → `1.3.69.1223`
- **Eyecon:** `4.2026.12.18.1733` → `4.2026.12.21.1423`
- **Firefox Focus:** `162.0.1` → `162.0.2`
- **Hevy:** `3.6.1` → `3.6.2`
- **Livescore:** `10.6` → `10.7`
- **Minimalist Launcher:** `2.0.1v242` → `2.0.2v243`
- **Niagara Launcher:** `1.16.41` → `1.16.42`
- **NotiAlarm:** `1.3.54` → `1.3.56`
- **OneFootball:** `15.155.0` → `15.156.1`
- **Pi Music Player:** `3.2.3.0_release_1` → `3.2.4.0_release_1`
- **Via:** `7.6.1` → `7.7.0`

### Download and verify

[patches-4.0.0-dev.7.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.7/patches-4.0.0-dev.7.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.7/SHA256SUMS.txt) · [All changes since v4.0.0-dev.6](https://github.com/heval99/Heval-Morphe-Patches/compare/v4.0.0-dev.6...v4.0.0-dev.7)

Build provenance: `gh attestation verify patches-4.0.0-dev.7.mpp -R heval99/Heval-Morphe-Patches`

## 4.0.0-dev.6 (2026-12-24)

> Pre-release on the dev channel. Changes since v4.0.0-dev.5. Stable users get these changes with the next stable release.

In this release: 56 new patches for existing apps, 29 apps with patch changes.

### #Notepad · 5.4.4.19080

- **#Notepad - Added:** Themed icon — Lets the app icon follow Android's themed icons

### 365Scores · 15.0.4

- **365Scores - Added:** Copy match details — Adds a button to match pages that copies the match as text
- **365Scores - Added:** Hide competition types — Adds switches that hide women's, youth, reserve and friendly competitions
- **365Scores - Added:** Hide competitions by name — Hides competitions whose name has one of your words
- **365Scores - Added:** Hide finished matches — Hides today's finished matches on All Scores

### Aqua Mail · 2.8.3

- **Aqua Mail - Improved:** Clean tracking links also cleans links you copy or share from an email

### Berlingske · 4.5.8

- **Berlingske - Added:** Follow system text size — Shows articles in the text size set on your phone

### Brave Browser · 1.101.67

- **Brave Browser - Added:** Scroll with volume keys — Scrolls the page with the volume keys while no sound is playing

### Castbox · 11.27.0-261014339

- **Castbox - Added:** Let the screen turn off in the player — Stops the audio player from keeping the screen on

### Easy Homescreen · 1.10.37

- **Easy Homescreen - Added:** Larger font sizes — Adds two larger choices to the font size setting

### Firefox · 162.0.2

- **Firefox - Added:** Scroll with volume keys — Scrolls the page with the volume keys while no sound is playing
- **Firefox - Added:** Strip tracking parameters — Removes tracking parameters from links you copy or share

### Firefox Focus · 162.0.1

- **Firefox Focus - Added:** Strip tracking parameters — Removes tracking parameters from links you copy or share

### Flashscore · 26.12.2

- **Flashscore - Added:** 12-hour time — Shows match times with AM and PM
- **Flashscore - Added:** Add to calendar — Lets you add an upcoming match to your calendar
- **Flashscore - Added:** Copy match details — Lets you copy a match's teams, score, start and link
- **Flashscore - Added:** Date order — Adds a setting to show dates in the order you choose
- **Flashscore - Added:** Hide competition types — Adds switches to hide women's, youth, reserve and friendly competitions
- **Flashscore - Added:** Hide competitions by name — Hides competitions whose name has one of your words
- **Flashscore - Added:** Hide finished matches — Adds a switch to hide today's finished matches
- **Flashscore - Added:** Hide line-up ratings — Adds a switch to hide player ratings in line-ups
- **Flashscore - Added:** Quiet hours — Adds quiet hours for match and news alerts
- **Flashscore - Added:** Separate alert types — Lets you set a sound for each kind of match alert
- **Flashscore - Fixed:** Hide competitions also hides them in the competition list on the main screen

### Forza Football · 7.0.1

- **Forza Football - Added:** Default team and tournament tabs — Opens team and tournament pages on the tab you choose

### FotMob · 245.18750.20261204

- **FotMob - Added:** Copy match details — Adds an entry that copies the teams, score, date and link to the match menus
- **FotMob - Added:** Hide competition types — Adds switches that hide women's, youth, reserve and friendly competitions
- **FotMob - Added:** Hide competitions by name — Hides competitions whose name has one of the words you type in Patch settings
- **FotMob - Added:** Hide finished matches — Hides today's finished matches from the match list, except favourites
- **FotMob - Added:** Hide in line-ups — Adds switches that hide ratings and event icons in match line-ups
- **FotMob - Added:** Quiet hours — Drops alerts between two times you pick. They don't arrive later
- **FotMob - Fixed:** Hide on scroll of the floating navigation bar also works on the Transfer Center and TV Schedule pages

### Futbin · 27.20

- **Futbin - Added:** Themed icon — Lets the app icon follow Android's themed icons

### Hyperion Launcher · 2.2.22

- **Hyperion Launcher - Improved:** Extend grid and icon size ranges also allows labels up to 160%

### Interval Timer · 2.3.31

- **Interval Timer - Added:** Bigger skip buttons — Makes the previous and next buttons of a running timer bigger

### Lemur Browser · 2.7.6.049

- **Lemur Browser - Added:** Scroll with volume keys — Scrolls the page with the volume keys while no sound is playing
- **Lemur Browser - Added:** Strip tracking parameters — Removes tracking parameters from links you copy or share

### Livescore · 10.6

- **Livescore - Added:** Open on Favourites — Opens the app on Favourites instead of Scores

### Monefy · 1.23.7

- **Monefy - Added:** Hide amounts until tapped — Hides amounts until you tap the middle of the chart

### MyFitnessPal · 26.50.0

- **MyFitnessPal - Added:** Compact food diary — Makes the rows of the food diary lower, so more fits on the screen

### Niagara Launcher · 1.16.41

- **Niagara Launcher - Added:** Larger font sizes — Adds 160% and 180% to the font size setting

### OneFootball · 15.155.0

- **OneFootball - Added:** Start tab — Opens the app on the tab you choose
- **OneFootball - Improved:** Hide main tabs also works on the newer bottom bar

### Podcast Republic · 9.17.0-260909124

- **Podcast Republic - Added:** Let the screen turn off in the player — Stops the audio player from keeping the screen on

### Samsung Keyboard · 5.9.50.48

- **Samsung Keyboard - Added:** More pinned clips — Lets you pin more than 20 clipboard items; phones that keep only 40 also need Bigger clipboard history
- **Samsung Keyboard - Added:** Text editing buttons — Adds a toolbar item with cursor, select, copy and paste buttons
- **Samsung Keyboard - Added:** Volume keys move the cursor — Moves the cursor with the volume keys while the keyboard is open

### Shazam · 17.3.0-261203

- **Shazam - Added:** Hide song page sections — Hides the sections you choose from the song page

### Sofascore · 26.12.07

- **Sofascore - Added:** Add the stadium to calendar entries — Fills in the stadium when you add a match to your calendar
- **Sofascore - Added:** Copy match details — Adds a menu item to the match page that copies the match as text
- **Sofascore - Added:** Hide competition types — Adds a list to hide women's, youth and friendly matches
- **Sofascore - Added:** Hide finished matches — Adds a switch that hides today's finished matches in the Matches tab
- **Sofascore - Added:** Hide in line-ups — Adds switches to hide ratings or goals, cards and subs in football line-ups
- **Sofascore - Added:** Hide player sheet sections — Adds switches to hide the heatmap, rating breakdown and shot map of a player
- **Sofascore - Added:** Quiet hours — Adds a setting that keeps alerts silent between two times you pick
- **Sofascore - Added:** Separate red card and penalty alerts — Adds a switch that gives red card and penalty alerts their own Android channels

### Transfermarkt · 4.4.2

- **Transfermarkt - Added:** Open Home on My club — Opens Home on My club instead of News; choose your club in the app first

### Truecaller · 26.49.9

- **Truecaller - Added:** Block number patterns — Blocks calls from numbers that match your patterns of 3 or more digits, like +1800555#### or 0140*, but never contacts
- **Truecaller - Added:** Show the time on older calls — Shows the time next to the day on older calls in the new call log
- **Truecaller - Fixed:** Hide on scroll of the floating navigation bar also works in Messages and the newer Calls list

### Via · 7.6.1

- **Via - Added:** Strip tracking parameters — Removes tracking parameters from links you copy or share

### Weather Underground · 6.20.1

- **Weather Underground - Added:** Hide home cards — Hides the cards you choose on the home page

### Shared patches
- **Improved:** Patch settings keeps your earlier choices, so you can go back after an import, profile or reset. It also has a list of recently changed options and a reset for a single page

### Download and verify

[patches-4.0.0-dev.6.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.6/patches-4.0.0-dev.6.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.6/SHA256SUMS.txt) · [All changes since v4.0.0-dev.5](https://github.com/heval99/Heval-Morphe-Patches/compare/v4.0.0-dev.5...v4.0.0-dev.6)

Build provenance: `gh attestation verify patches-4.0.0-dev.6.mpp -R heval99/Heval-Morphe-Patches`

## 4.0.0-dev.5 (2026-12-23)

> Pre-release on the dev channel. Changes since v4.0.0-dev.4. Stable users get these changes with the next stable release.

### Sofascore · 26.12.07

- **Sofascore - Improved:** The info pop-ups of the hide options in Patch settings show real Off and On pictures

### Shared patches
- **Improved:** Patch settings is much shorter. Switches of one kind, such as tabs, cards or sports, are now one row with a list to tick, with the app's own icons where it has them. Saved choices stay as they were

### Download and verify

[patches-4.0.0-dev.5.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.5/patches-4.0.0-dev.5.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.5/SHA256SUMS.txt) · [All changes since v4.0.0-dev.4](https://github.com/heval99/Heval-Morphe-Patches/compare/v4.0.0-dev.4...v4.0.0-dev.5)

Build provenance: `gh attestation verify patches-4.0.0-dev.5.mpp -R heval99/Heval-Morphe-Patches`

## 4.0.0-dev.4 (2026-12-23)

> Pre-release on the dev channel. Changes since v4.0.0-dev.3. Stable users get these changes with the next stable release.

### Flashscore · 26.12.2

- **Flashscore - Fixed:** Disable ads also hides the "Upgrade to Flashscore+" offer in the settings

### Sofascore · 26.12.07

- **Sofascore - Added:** Hide competition, team and player tabs — Adds switches to hide tabs on competition, team and player pages
- **Sofascore - Added:** Hide trending matches — Hides the Trending matches block on the main screen
- **Sofascore - Added:** Simpler match rows — Adds switches to hide team logos, the bell and small icons in match lists

### Shared patches
- **Fixed:** Spoof signature now also covers a copy of the signature that Android may have saved before the app started. This should make the CamScanner filters work on phones where they still did nothing
- **Improved:** Patch settings has a new look. The info pop-ups of many options show a small Off and On drawing, a reset, profile, import or Calm mode can be undone, and turning on a switch also turns on what it needs

### Download and verify

[patches-4.0.0-dev.4.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.4/patches-4.0.0-dev.4.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.4/SHA256SUMS.txt) · [All changes since v4.0.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v4.0.0-dev.3...v4.0.0-dev.4)

Build provenance: `gh attestation verify patches-4.0.0-dev.4.mpp -R heval99/Heval-Morphe-Patches`

## 4.0.0-dev.3 (2026-12-23)

> Pre-release on the dev channel. Changes since v4.0.0-dev.2. Stable users get these changes with the next stable release.

### Truecaller · 26.49.9

- **Truecaller - Fixed:** With the floating navigation bar on, the app no longer closes once when you reopen it after Android cleared it from memory

### Download and verify

[patches-4.0.0-dev.3.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.3/patches-4.0.0-dev.3.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.3/SHA256SUMS.txt) · [All changes since v4.0.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v4.0.0-dev.2...v4.0.0-dev.3)

Build provenance: `gh attestation verify patches-4.0.0-dev.3.mpp -R heval99/Heval-Morphe-Patches`

## 4.0.0-dev.2 (2026-12-23)

> Pre-release on the dev channel. Changes since v4.0.0-dev.1. Stable users get these changes with the next stable release.

In this release: 48 new patches for existing apps, 34 apps with patch changes.

### 365Scores · 15.0.4

- **365Scores - Added:** Default match tab — Adds a setting to open match pages on the tab you choose
- **365Scores - Added:** Hide competition cards — Adds switches to hide cards on competition pages
- **365Scores - Added:** Hide match tabs — Adds switches to hide tabs on the match page
- **365Scores - Fixed:** Hidden competitions and Hidden countries work again and their lists fill up. New popups are covered by Disable nags, and Spoiler-free mode has clearer texts

### AiScore · 4.3.3

- **AiScore - Added:** Disable nags — Removes the rating prompt and optional update prompts
- **AiScore - Added:** Hide main tabs — Hides the tabs you choose from the bottom bar

### BeSoccer · 6.8.0

- **BeSoccer - Added:** Disable nags — Hides the new features, subscription, rating and survey popups
- **BeSoccer - Added:** Hide main tabs — Hides the tabs you choose from the bottom bar

### Bleacher Report · 11.16.0.40

- **Bleacher Report - Added:** Disable update prompts — Disables the optional update prompt
- **Bleacher Report - Added:** Hide main tabs — Hides the tabs you choose from the bottom bar

### Bookly · 2.4.7

- **Bookly - Added:** Hide main tabs — Hides the tabs you choose from the bottom bar

### Brave Browser · 1.101.67

- **Brave Browser - Fixed:** The Userscripts screens should now open on Root Mount installs and no longer sit under the system bars. The install review shows the libraries a script loads

### CamScanner · 7.31.0.2612020000

- **CamScanner - Fixed:** Scan filters work again when Spoof signature was not ticked

### Castbox · 11.27.0-261014339

- **Castbox - Added:** Hide Community tab — Hides the Community tab from the bottom bar

### Digi Sport · 1.1.16

- **Digi Sport - Added:** Hide main tabs — Hides the tabs you choose from the bottom bar

### EasyNotes · 1.3.69.1218

- **EasyNotes - Added:** Disable nags — Removes the rating, promotion, medal, feature tip and What's new popups

### Eurosport · 8.36.0

- **Eurosport - Added:** Disable update prompts — Disables the optional update prompt
- **Eurosport - Added:** Hide main tabs — Hides the tabs you choose from the bottom bar

### Fishing Points · 4.8.3

- **Fishing Points - Added:** Hide menu entries — Hides the entries you choose from the side menu

### Flashscore · 26.12.2

- **Flashscore - Fixed:** Force edge-to-edge no longer leaves the stock bar colour on some screens

### Forza Football · 7.0.1

- **Forza Football - Added:** Hide match and tournament tabs — Hides the tabs you choose on match and tournament pages

### FotMob · 245.18750.20261204

- **FotMob - Added:** Default league, team and player tabs — Adds settings to open league, team and player pages on the tab you choose
- **FotMob - Added:** Hide league, team and player tabs — Adds switches to hide tabs on league, team and player pages
- **FotMob - Improved:** With Hide on scroll the glass bar slides away smoothly and the search button stays

### Hevy · 3.6.1

- **Hevy - Added:** Start on the Workout tab — Opens the Workout tab instead of Home when you start the app

### Livescore · 10.6

- **Livescore - Added:** Default team and competition tabs — Opens team and competition pages on the tab you choose

### MyFitnessPal · 26.50.0

- **MyFitnessPal - Added:** Disable streak popups — Removes the streak celebration popups
- **MyFitnessPal - Added:** Hide main tabs — Hides the tabs you choose from the bottom bar

### OneFootball · 15.155.0

- **OneFootball - Added:** Default team and competition tabs — Opens team and competition pages on the tab you choose
- **OneFootball - Added:** Hide team and competition tabs — Hides the tabs you choose on team and competition pages

### Pi Music Player · 3.2.3.0_release_1

- **Pi Music Player - Added:** Disable update prompts — Disables the optional update prompt

### Samsung Keyboard · 5.9.50.48

- **Samsung Keyboard - Fixed:** Key sound and vibration switches stay as you set them, and closing a toolbar panel should no longer crash the keyboard on some Galaxy phones

### Shazam · 17.3.0-261203

- **Shazam - Added:** Disable nags — Hides the rating prompt, the survey card and the cards that suggest Shazam's shortcuts

### Simple Radio · 6.3.2

- **Simple Radio - Added:** Disable rating prompts — Disables the prompts to rate the app

### Sofascore · 26.12.07

- **Sofascore - Added:** Default Favorites tab — Adds a setting to open Favorites on the tab you choose
- **Sofascore - Added:** Default player tab — Adds a setting to open player pages on the tab you choose
- **Sofascore - Added:** Hide competition cards — Adds switches to hide cards on the competition page
- **Sofascore - Added:** Hide inbox tips — Stops the app from adding its own tips to your inbox
- **Sofascore - Added:** Hide shorts and influencer videos — Hides shorts and influencer videos in the Never Miss tab

### SoundHound · 10.5.8

- **SoundHound - Added:** Hide main tabs — Hides the tabs you choose from the bottom bar

### Taskito · 26.12.3

- **Taskito - Added:** Disable nags — Removes the rating prompts, timeline tips and the What's new sheet

### The Guardian · 6.244.23717

- **The Guardian - Added:** Hide main tabs — Hides the tabs you choose from the bottom bar

### Transfermarkt · 4.4.2

- **Transfermarkt - Added:** AMOLED black — Makes the dark theme pure black on OLED screens
- **Transfermarkt - Added:** Default start tab — Opens the app on the tab you choose
- **Transfermarkt - Added:** Disable update prompts — Disables the optional update prompt
- **Transfermarkt - Added:** Hide main tabs — Hides the tabs you choose from the bottom bar

### Truecaller · 26.49.9

- **Truecaller - Improved:** The glass navigation bar works on Android 12 too and slides away smoothly with Hide on scroll. Showing the number has its own switch for contacts, and Google Drive backup problems are written to the log

### TV 2 Play · 2026.12-1

- **TV 2 Play - Added:** Disable update prompts — Disables the optional update prompt
- **TV 2 Play - Added:** Hide main tabs — Hides the tabs you choose from the bottom bar

### Viaplay · 26.50.0

- **Viaplay - Added:** Disable rating prompts — Disables the prompt to rate the app

### Weather Underground · 6.20.1

- **Weather Underground - Added:** Hide news card — Hides the news card on the home page

### WeNote · 6.95

- **WeNote - Added:** Disable nags — Removes the rating prompt and the cloud sync reminder

### Yahoo Sports · 12.31.0

- **Yahoo Sports - Added:** Disable nags — Hides the rating prompt and the survey popup
- **Yahoo Sports - Added:** Disable telemetry — Disables analytics, tracking and crash reporting
- **Yahoo Sports - Added:** Hide main tabs — Hides the tabs you choose from the bottom bar. Links to a hidden tab open Home

### Shared patches
- **Fixed:** Patch settings shows the restart button on every page, asks before it replaces or deletes a profile, says which settings need another patch, and no longer leaves two options of one choice on

### Download and verify

[patches-4.0.0-dev.2.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.2/patches-4.0.0-dev.2.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.2/SHA256SUMS.txt) · [All changes since v4.0.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v4.0.0-dev.1...v4.0.0-dev.2)

Build provenance: `gh attestation verify patches-4.0.0-dev.2.mpp -R heval99/Heval-Morphe-Patches`

## 4.0.0-dev.1 (2026-12-22)

> Pre-release on the dev channel. Changes since v3.7.0-dev.4. Stable users get these changes with the next stable release.

### Important
- **Breaking:** Needs Morphe Manager 2.11.0 or newer

No user-facing changes.

### Download and verify

[patches-4.0.0-dev.1.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.1/patches-4.0.0-dev.1.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v4.0.0-dev.1/SHA256SUMS.txt) · [All changes since v3.7.0-dev.4](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.7.0-dev.4...v4.0.0-dev.1)

Build provenance: `gh attestation verify patches-4.0.0-dev.1.mpp -R heval99/Heval-Morphe-Patches`

## 3.7.0-dev.4 (2026-12-22)

> Pre-release on the dev channel. Changes since v3.7.0-dev.3. Stable users get these changes with the next stable release.

In this release: 15 compatibility updates.

### Compatibility updates
- **Bookly:** `2.4.5` → `2.4.7`
- **EasyNotes:** `1.3.68.1207` → `1.3.69.1218`
- **Eyecon:** `4.2026.12.14.1611` → `4.2026.12.18.1733`
- **FairEmail:** `1.2344` → `1.2345`
- **Felicity:** `0.0.37_alpha-play` → `0.0.38_alpha-play`
- **Firefox:** `162.0.1` → `162.0.2`
- **Flashscore:** `26.12.1` → `26.12.2`
- **Hevy:** `3.6.0` → `3.6.1`
- **L'Équipe:** `10.73.0` → `10.74.0`
- **Moon+ Reader:** `10.8` → `11.0`
- **My Talking Tom 2:** `26.6.1.30742` → `26.6.10.31141`
- **NotiAlarm:** `1.3.52` → `1.3.54`
- **SmartWOD Timer:** `1.48.3` → `1.48.6`
- **Transfermarkt:** `4.4.1` → `4.4.2`
- **WeMuslim:** `3.5.5` → `3.6.0`

### Other changes
- **Improved:** Update 15 apps to their latest verified versions

### Download and verify

[patches-3.7.0-dev.4.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.7.0-dev.4/patches-3.7.0-dev.4.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.7.0-dev.4/SHA256SUMS.txt) · [All changes since v3.7.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.7.0-dev.3...v3.7.0-dev.4)

Build provenance: `gh attestation verify patches-3.7.0-dev.4.mpp -R heval99/Heval-Morphe-Patches`

## 3.7.0-dev.3 (2026-12-21)

> Pre-release on the dev channel. Changes since v3.7.0-dev.2. Stable users get these changes with the next stable release.

### 365Scores · 15.0.4

- **365Scores - Added:** Disable telemetry — Disables analytics, tracking and crash reports
- **365Scores - Added:** Keep screen on during matches — Keeps the screen on while a match page is open

### AdGuard (Android TV) · 4.16.3

- **AdGuard (Android TV) - Added:** Retry failed filter downloads — Retries filter downloads that break off partway

### FotMob · 245.18750.20261204

- **FotMob - Added:** Default match tab — Adds a setting to open match pages on the tab you choose

### Other changes
- **Improved:** Add 365Scores telemetry and screen-on, FotMob default match tab and AdGuard filter download retry

### Download and verify

[patches-3.7.0-dev.3.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.7.0-dev.3/patches-3.7.0-dev.3.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.7.0-dev.3/SHA256SUMS.txt) · [All changes since v3.7.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.7.0-dev.2...v3.7.0-dev.3)

Build provenance: `gh attestation verify patches-3.7.0-dev.3.mpp -R heval99/Heval-Morphe-Patches`

## 3.7.0-dev.2 (2026-12-20)

> Pre-release on the dev channel. Changes since v3.7.0-dev.1. Stable users get these changes with the next stable release.

### New apps
- **Felicity:** `0.0.37_alpha-play` · Enable Premium

### BlueMail · 2.2.456

- **BlueMail - Added:** Clean tracking links — Removes tracking parameters from links you open in emails

### Download and verify

[patches-3.7.0-dev.2.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.7.0-dev.2/patches-3.7.0-dev.2.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.7.0-dev.2/SHA256SUMS.txt) · [All changes since v3.7.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.7.0-dev.1...v3.7.0-dev.2)

Build provenance: `gh attestation verify patches-3.7.0-dev.2.mpp -R heval99/Heval-Morphe-Patches`

## 3.7.0-dev.1 (2026-12-20)

> Pre-release on the dev channel. Changes since v3.6.0. Stable users get these changes with the next stable release.

### Brave Browser · 1.101.67

- **Brave Browser - Added:** External download manager — Lets you send downloads to another app, such as a download manager

### Firefox Focus · 162.0.1

- **Firefox Focus - Added:** External download manager — Lets you send downloads to another app, such as a download manager

### Lemur Browser · 2.7.6.049

- **Lemur Browser - Added:** External download manager — Lets you send downloads to another app, such as a download manager

### Other changes
- **Improved:** Add External download manager for Brave, Lemur Browser and Firefox Focus

### Download and verify

[patches-3.7.0-dev.1.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.7.0-dev.1/patches-3.7.0-dev.1.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.7.0-dev.1/SHA256SUMS.txt) · [All changes since v3.6.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.6.0...v3.7.0-dev.1)

Build provenance: `gh attestation verify patches-3.7.0-dev.1.mpp -R heval99/Heval-Morphe-Patches`

## 3.6.0 (2026-12-20)

In this release: 1 new app, 71 new patches for existing apps, 25 apps with patch changes, 6 compatibility updates.

### New apps
- **Lemur Browser:** `2.7.6.049` · Disable ads, Disable telemetry

### 365Scores · 15.0.4

- **365Scores - Added:** Disable nags — Stops the rating, tournament promotion and onboarding pop-ups
- **365Scores - Added:** Hide main tabs — Adds switches to hide tabs from the bottom bar
- **365Scores - Added:** Themed icon — Lets the app icon follow Android's themed icons

### Aqua Mail · 2.8.3

- **Aqua Mail - Added:** Clean tracking links — Removes tracking parameters from links you open in emails

### BBC News · 2026.12.0

- **BBC News - Added:** Disable rating prompts — Disables the rating prompt

### Bold · 6.5.2

- **Bold - Added:** Hide betting content — Hides odds and betting content
- **Bold - Added:** Keep screen on — Keeps the screen on while a match page is open

### Brave Browser · 1.101.67

**Compatibility:** `1.101.66` → `1.101.67`

- **Brave Browser - Added:** Allow incognito screenshots — Allows screenshots, screen recording and recent-apps previews of incognito tabs
- **Brave Browser - Added:** Auto-hide toolbar with accessibility services — Lets the toolbars hide while you scroll when an accessibility app other than a screen reader is on
- **Brave Browser - Added:** Custom new tab wallpaper — Shows an image you choose as the new tab page background
- **Brave Browser - Added:** Four-column new tab tiles — Shows the new tab page tiles as a four-column grid instead of one scrolling row
- **Brave Browser - Improved:** Add incognito screenshots, four-column tiles, custom wallpaper and accessibility auto-hide patches

### Business Calendar 2 · 2.56.0

- **Business Calendar 2 - Added:** Disable rating prompts — Disables the rating prompt

### Castbox · 11.27.0-261014339

- **Castbox - Added:** Disable rating prompts — Disables the rating prompt

### DRTV · 4.40.6

- **DRTV - Added:** Keep autoplaying episodes — Keeps playing the next episode when you have not touched the player for a while
- **DRTV - Added:** Next episode countdown — Sets how many seconds the countdown to the next episode lasts

### Forza Football · 7.0.1

- **Forza Football - Added:** Themed icon — Lets the app icon follow Android's themed icons

### Hyperion Launcher · 2.2.22

- **Hyperion Launcher - Added:** Extend grid and icon size ranges — Allows smaller and larger grids, docks and icon sizes

### Listonic · 9.27.1

- **Listonic - Added:** Disable in-app messages — Hides the marketing pop-ups shown inside the app
- **Listonic - Added:** Disable rating prompts — Disables the rating prompt and the rating card on the profile screen
- **Listonic - Added:** Disable update prompts — Stops Listonic from asking you to update the app
- **Listonic - Added:** Hide Assistant suggestions — Hides the Assistant suggestions below your lists
- **Listonic - Added:** Hide Broccoli coins — Hides the Broccoli coins button and the coins card
- **Listonic - Added:** Hide partner offers — Hides the shop leaflets and partner offers on the lists screen and inside lists
- **Listonic - Added:** Hide Premium buttons — Hides the Premium buttons, cards and sections
- **Listonic - Added:** Hide Premium offers — Hides the Premium sale campaigns on the lists screen
- **Listonic - Added:** Remove location access — Removes the location permissions; nearby shops and offers stop using your location
- **Listonic - Added:** Remove unneeded permissions — Removes the advertising, ad attribution and phone state permissions

### Livescore · 10.6

- **Livescore - Added:** Disable nags — Stops the rating, sign-in, what's new and education pop-ups
- **Livescore - Added:** Disable update prompts — Disables the optional update prompts

### Niagara Launcher · 1.16.41

- **Niagara Launcher - Added:** Custom weather provider — Gets the weather tile's forecast from Open-Meteo.com, so it works without a Niagara account
- **Niagara Launcher - Added:** Open Breezy Weather — Long-pressing the hourly weather opens Breezy Weather instead of OpenWeather

### OneCricket · 26.10.01

- **OneCricket - Added:** Themed icon — Lets the app icon follow Android's themed icons

### OneFootball · 15.155.0

- **OneFootball - Added:** Clean shared links — Removes tracking from shared links
- **OneFootball - Added:** Default match tab — Opens match pages on the tab you choose
- **OneFootball - Added:** Disable rating prompts — Disables the rating prompt
- **OneFootball - Added:** Hide main tabs — Hides the tabs you choose from the bottom bar

### Podcast Republic · 9.17.0-260909124

- **Podcast Republic - Added:** Disable rating prompts — Disables the rating and share prompts
- **Podcast Republic - Added:** Skip launch splash screen — Opens the app without the launch splash screen

### Samsung Keyboard · 5.9.50.48

- **Samsung Keyboard - Added:** Bigger emoji history — Keeps more emojis in the Recent tab
- **Samsung Keyboard - Added:** Bigger size range — Lets the keyboard be resized smaller and taller
- **Samsung Keyboard - Added:** Faster backspace — Backspace deletes twice as fast at every speed
- **Samsung Keyboard - Added:** Faster suggestion animations — Halves the suggestion bar's animation time
- **Samsung Keyboard - Added:** Frosted glass — Makes the keyboard background see-through and blurred
- **Samsung Keyboard - Added:** Hide Bitmoji — Removes the Bitmoji sticker service
- **Samsung Keyboard - Added:** Hide Galaxy AI — Removes Galaxy AI from the toolbar, stickers and settings
- **Samsung Keyboard - Added:** Hide new badges — Removes the "new" dots from the toolbar and emoji tabs
- **Samsung Keyboard - Added:** Hide predictive text download prompt — Stops asking to download predictive text on phones other than Galaxy
- **Samsung Keyboard - Added:** Hide Samsung Pass — Removes the Samsung Pass button from the toolbar
- **Samsung Keyboard - Added:** Hide space bar label — Removes the language name from the space bar
- **Samsung Keyboard - Added:** Hide store links — Removes the Galaxy Store sticker button and Contact us
- **Samsung Keyboard - Added:** Hide tips — Stops the keyboard's pop-up tips
- **Samsung Keyboard - Added:** Hide Translate — Removes the Translate button from the toolbar
- **Samsung Keyboard - Added:** Key vibration length — Adds a key vibration length slider to Key-tap feedback
- **Samsung Keyboard - Added:** Keyboard Lab — Unlocks Samsung's hidden Keyboard Lab: tap the app name in About Samsung Keyboard six times
- **Samsung Keyboard - Added:** No contacts access — Removes the contacts permission (names in suggestions)
- **Samsung Keyboard - Added:** Pure black theme — Makes the Dark and Solid dark themes pure black
- **Samsung Keyboard - Added:** Voice input without navigation bar button — Starts voice input without asking for the keyboard button on the navigation bar
- **Samsung Keyboard - Improved:** Add hide, look and feel and Keyboard Lab patches

### Smart Launcher · 6.6 build 031

**Compatibility:** `6.6 build 030` → `6.6 build 031`

- **Smart Launcher - Added:** Longer calendar look-ahead — Lets the calendar widget show events up to 13 weeks ahead
- **Smart Launcher - Added:** Shorter random wallpaper interval — Lets the random wallpaper change as often as every 15 minutes

### The Guardian · 6.244.23717

- **The Guardian - Added:** Disable nags — Hides onboarding screens, tooltips, nudge cards, promo offers and the review request

### The Wall Street Journal · 15.15.0.46456

- **The Wall Street Journal - Added:** Disable nags — Hides marketing pop-ups, the campaign bar and the welcome tour
- **The Wall Street Journal - Added:** Disable rating prompts — Disables the rating prompt
- **The Wall Street Journal - Added:** Hide prediction markets — Removes prediction market odds from story cards
- **The Wall Street Journal - Added:** Incognito reading — Experimental: leaves your reader ID out of the related-articles request

### TimeTune · 5.6.3

- **TimeTune - Added:** Disable nags — Hides the support-the-developer heart and prompt

### Truecaller · 26.49.9

- **Truecaller - Added:** Hide typing status — Stops chats showing others that you are typing
- **Truecaller - Added:** Plain caller announcement — Announce caller ID says "Call from <name>" without mentioning Truecaller
- **Truecaller - Added:** Private read receipts — Stops sending read receipts but still shows when others read yours

### TV 2 Nyheder · 2026.12.1-10191:RELEASE

- **TV 2 Nyheder - Added:** Turn off video autoplay — Videos wait for a tap instead of playing on their own

### Viaplay · 26.50.0

**Compatibility:** `26.49.0` → `26.50.0`

- **Viaplay - Added:** Allow free rotation — Lets the video player turn to portrait as well as landscape

### Weather Underground · 6.20.1

- **Weather Underground - Added:** Disable rating prompts — Disables the rating prompt

### Compatibility updates
- **Hevy:** `3.5.0` → `3.6.0`
- **NotiAlarm:** `1.3.51` → `1.3.52`
- **Pro Launcher:** `v2.4.5` → `v2.4.6`
- **Taskito:** `26.12.2` → `26.12.3`
- **Wink:** `3.22.5` → `3.24.5`
- **Yahoo Sports:** `12.30.0` → `12.31.0`

### Shared patches
- **Fixed:** File Truecaller, FotMob and Samsung Keyboard rows under the right categories
- **Added:** Change version code — Raises the app's version code so the Play Store stops offering updates

### Other changes
- **Improved:** Redesign Patch settings and add themed icons for 365Scores, Forza Football and OneCricket
- **Improved:** Show selection switch for the floating navigation bar in FotMob and Truecaller
- **Improved:** Narrower bar widths and an icon-sized pill in FotMob and Truecaller ([#279](https://github.com/heval99/Heval-Morphe-Patches/issues/279))
- **Improved:** Update 9 apps to their latest verified versions; fix Truecaller Drive backup and AdGuard filter-update logging
- **Improved:** Add a universal Change version code patch ([#280](https://github.com/heval99/Heval-Morphe-Patches/issues/280))
- **Improved:** Add 23 patches across 15 apps
- **Improved:** Add patches for Listonic, Moon+ Reader, BBC News, WSJ, Truecaller and Niagara Launcher
- **Improved:** Add Smart Launcher calendar look-ahead and wallpaper interval patches, Samsung Keyboard emoji history and space bar label

### Download and verify

[patches-3.6.0.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0/patches-3.6.0.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0/SHA256SUMS.txt) · [All changes since v3.5.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.5.0...v3.6.0)

Build provenance: `gh attestation verify patches-3.6.0.mpp -R heval99/Heval-Morphe-Patches`

## 3.6.0-dev.9 (2026-12-20)

> Pre-release on the dev channel. Changes since v3.6.0-dev.8. Stable users get these changes with the next stable release.

### New apps
- **Lemur Browser:** `2.7.6.049` · Disable ads, Disable telemetry

### Truecaller · 26.49.9

- **Truecaller - Added:** Hide typing status — Stops chats showing others that you are typing
- **Truecaller - Added:** Private read receipts — Stops sending read receipts but still shows when others read yours

### Download and verify

[patches-3.6.0-dev.9.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.9/patches-3.6.0-dev.9.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.9/SHA256SUMS.txt) · [All changes since v3.6.0-dev.8](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.6.0-dev.8...v3.6.0-dev.9)

Build provenance: `gh attestation verify patches-3.6.0-dev.9.mpp -R heval99/Heval-Morphe-Patches`

## 3.6.0-dev.8 (2026-12-20)

> Pre-release on the dev channel. Changes since v3.6.0-dev.7. Stable users get these changes with the next stable release.

### Samsung Keyboard · 5.9.50.48

- **Samsung Keyboard - Added:** Bigger emoji history — Keeps more emojis in the Recent tab
- **Samsung Keyboard - Added:** Hide space bar label — Removes the language name from the space bar

### Smart Launcher · 6.6 build 031

- **Smart Launcher - Added:** Longer calendar look-ahead — Lets the calendar widget show events up to 13 weeks ahead
- **Smart Launcher - Added:** Shorter random wallpaper interval — Lets the random wallpaper change as often as every 15 minutes

### Other changes
- **Improved:** Add Smart Launcher calendar look-ahead and wallpaper interval patches, Samsung Keyboard emoji history and space bar label

### Download and verify

[patches-3.6.0-dev.8.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.8/patches-3.6.0-dev.8.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.8/SHA256SUMS.txt) · [All changes since v3.6.0-dev.7](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.6.0-dev.7...v3.6.0-dev.8)

Build provenance: `gh attestation verify patches-3.6.0-dev.8.mpp -R heval99/Heval-Morphe-Patches`

## 3.6.0-dev.7 (2026-12-20)

> Pre-release on the dev channel. Changes since v3.6.0-dev.6. Stable users get these changes with the next stable release.

### BBC News · 2026.12.0

- **BBC News - Added:** Disable rating prompts — Disables the rating prompt

### Brave Browser · 1.101.67

- **Brave Browser - Added:** Allow incognito screenshots — Allows screenshots, screen recording and recent-apps previews of incognito tabs
- **Brave Browser - Added:** Auto-hide toolbar with accessibility services — Lets the toolbars hide while you scroll when an accessibility app other than a screen reader is on
- **Brave Browser - Added:** Custom new tab wallpaper — Shows an image you choose as the new tab page background
- **Brave Browser - Added:** Four-column new tab tiles — Shows the new tab page tiles as a four-column grid instead of one scrolling row
- **Brave Browser - Improved:** Add incognito screenshots, four-column tiles, custom wallpaper and accessibility auto-hide patches

### Listonic · 9.27.1

- **Listonic - Added:** Disable in-app messages — Hides the marketing pop-ups shown inside the app
- **Listonic - Added:** Disable rating prompts — Disables the rating prompt and the rating card on the profile screen
- **Listonic - Added:** Disable update prompts — Stops Listonic from asking you to update the app
- **Listonic - Added:** Hide Assistant suggestions — Hides the Assistant suggestions below your lists
- **Listonic - Added:** Hide Broccoli coins — Hides the Broccoli coins button and the coins card
- **Listonic - Added:** Hide partner offers — Hides the shop leaflets and partner offers on the lists screen and inside lists
- **Listonic - Added:** Hide Premium buttons — Hides the Premium buttons, cards and sections
- **Listonic - Added:** Hide Premium offers — Hides the Premium sale campaigns on the lists screen
- **Listonic - Added:** Remove location access — Removes the location permissions; nearby shops and offers stop using your location
- **Listonic - Added:** Remove unneeded permissions — Removes the advertising, ad attribution and phone state permissions

### Niagara Launcher · 1.16.41

- **Niagara Launcher - Added:** Custom weather provider — Gets the weather tile's forecast from Open-Meteo.com, so it works without a Niagara account
- **Niagara Launcher - Added:** Open Breezy Weather — Long-pressing the hourly weather opens Breezy Weather instead of OpenWeather

### Samsung Keyboard · 5.9.50.48

- **Samsung Keyboard - Added:** Bigger size range — Lets the keyboard be resized smaller and taller
- **Samsung Keyboard - Added:** Faster backspace — Backspace deletes twice as fast at every speed
- **Samsung Keyboard - Added:** Faster suggestion animations — Halves the suggestion bar's animation time
- **Samsung Keyboard - Added:** Frosted glass — Makes the keyboard background see-through and blurred
- **Samsung Keyboard - Added:** Hide Bitmoji — Removes the Bitmoji sticker service
- **Samsung Keyboard - Added:** Hide Galaxy AI — Removes Galaxy AI from the toolbar, stickers and settings
- **Samsung Keyboard - Added:** Hide new badges — Removes the "new" dots from the toolbar and emoji tabs
- **Samsung Keyboard - Added:** Hide predictive text download prompt — Stops asking to download predictive text on phones other than Galaxy
- **Samsung Keyboard - Added:** Hide Samsung Pass — Removes the Samsung Pass button from the toolbar
- **Samsung Keyboard - Added:** Hide store links — Removes the Galaxy Store sticker button and Contact us
- **Samsung Keyboard - Added:** Hide tips — Stops the keyboard's pop-up tips
- **Samsung Keyboard - Added:** Hide Translate — Removes the Translate button from the toolbar
- **Samsung Keyboard - Added:** Key vibration length — Adds a key vibration length slider to Key-tap feedback
- **Samsung Keyboard - Added:** Keyboard Lab — Unlocks Samsung's hidden Keyboard Lab: tap the app name in About Samsung Keyboard six times
- **Samsung Keyboard - Added:** No contacts access — Removes the contacts permission (names in suggestions)
- **Samsung Keyboard - Added:** Pure black theme — Makes the Dark and Solid dark themes pure black
- **Samsung Keyboard - Added:** Voice input without navigation bar button — Starts voice input without asking for the keyboard button on the navigation bar
- **Samsung Keyboard - Improved:** Add hide, look and feel and Keyboard Lab patches

### The Wall Street Journal · 15.15.0.46456

- **The Wall Street Journal - Added:** Disable nags — Hides marketing pop-ups, the campaign bar and the welcome tour
- **The Wall Street Journal - Added:** Disable rating prompts — Disables the rating prompt
- **The Wall Street Journal - Added:** Hide prediction markets — Removes prediction market odds from story cards
- **The Wall Street Journal - Added:** Incognito reading — Experimental: leaves your reader ID out of the related-articles request

### Truecaller · 26.49.9

- **Truecaller - Added:** Plain caller announcement — Announce caller ID says "Call from <name>" without mentioning Truecaller

### Other changes
- **Improved:** Add patches for Listonic, Moon+ Reader, BBC News, WSJ, Truecaller and Niagara Launcher

### Download and verify

[patches-3.6.0-dev.7.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.7/patches-3.6.0-dev.7.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.7/SHA256SUMS.txt) · [All changes since v3.6.0-dev.6](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.6.0-dev.6...v3.6.0-dev.7)

Build provenance: `gh attestation verify patches-3.6.0-dev.7.mpp -R heval99/Heval-Morphe-Patches`

## 3.6.0-dev.6 (2026-12-20)

> Pre-release on the dev channel. Changes since v3.6.0-dev.5. Stable users get these changes with the next stable release.

In this release: 23 new patches for existing apps, 15 apps with patch changes.

### 365Scores · 15.0.4

- **365Scores - Added:** Disable nags — Stops the rating, tournament promotion and onboarding pop-ups
- **365Scores - Added:** Hide main tabs — Adds switches to hide tabs from the bottom bar

### Aqua Mail · 2.8.3

- **Aqua Mail - Added:** Clean tracking links — Removes tracking parameters from links you open in emails

### Bold · 6.5.2

- **Bold - Added:** Hide betting content — Hides odds and betting content
- **Bold - Added:** Keep screen on — Keeps the screen on while a match page is open

### Business Calendar 2 · 2.56.0

- **Business Calendar 2 - Added:** Disable rating prompts — Disables the rating prompt

### Castbox · 11.27.0-261014339

- **Castbox - Added:** Disable rating prompts — Disables the rating prompt

### DRTV · 4.40.6

- **DRTV - Added:** Keep autoplaying episodes — Keeps playing the next episode when you have not touched the player for a while
- **DRTV - Added:** Next episode countdown — Sets how many seconds the countdown to the next episode lasts

### Hyperion Launcher · 2.2.22

- **Hyperion Launcher - Added:** Extend grid and icon size ranges — Allows smaller and larger grids, docks and icon sizes

### Livescore · 10.6

- **Livescore - Added:** Disable nags — Stops the rating, sign-in, what's new and education pop-ups
- **Livescore - Added:** Disable update prompts — Disables the optional update prompts

### OneFootball · 15.155.0

- **OneFootball - Added:** Clean shared links — Removes tracking from shared links
- **OneFootball - Added:** Default match tab — Opens match pages on the tab you choose
- **OneFootball - Added:** Disable rating prompts — Disables the rating prompt
- **OneFootball - Added:** Hide main tabs — Hides the tabs you choose from the bottom bar

### Podcast Republic · 9.17.0-260909124

- **Podcast Republic - Added:** Disable rating prompts — Disables the rating and share prompts
- **Podcast Republic - Added:** Skip launch splash screen — Opens the app without the launch splash screen

### The Guardian · 6.244.23717

- **The Guardian - Added:** Disable nags — Hides onboarding screens, tooltips, nudge cards, promo offers and the review request

### TimeTune · 5.6.3

- **TimeTune - Added:** Disable nags — Hides the support-the-developer heart and prompt

### TV 2 Nyheder · 2026.12.1-10191:RELEASE

- **TV 2 Nyheder - Added:** Turn off video autoplay — Videos wait for a tap instead of playing on their own

### Viaplay · 26.50.0

- **Viaplay - Added:** Allow free rotation — Lets the video player turn to portrait as well as landscape

### Weather Underground · 6.20.1

- **Weather Underground - Added:** Disable rating prompts — Disables the rating prompt

### Other changes
- **Improved:** Add 23 patches across 15 apps

### Download and verify

[patches-3.6.0-dev.6.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.6/patches-3.6.0-dev.6.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.6/SHA256SUMS.txt) · [All changes since v3.6.0-dev.5](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.6.0-dev.5...v3.6.0-dev.6)

Build provenance: `gh attestation verify patches-3.6.0-dev.6.mpp -R heval99/Heval-Morphe-Patches`

## 3.6.0-dev.5 (2026-12-19)

> Pre-release on the dev channel. Changes since v3.6.0-dev.4. Stable users get these changes with the next stable release.

### Shared patches
- **Added:** Change version code — Raises the app's version code so the Play Store stops offering updates

### Other changes
- **Improved:** Add a universal Change version code patch ([#280](https://github.com/heval99/Heval-Morphe-Patches/issues/280))

### Download and verify

[patches-3.6.0-dev.5.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.5/patches-3.6.0-dev.5.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.5/SHA256SUMS.txt) · [All changes since v3.6.0-dev.4](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.6.0-dev.4...v3.6.0-dev.5)

Build provenance: `gh attestation verify patches-3.6.0-dev.5.mpp -R heval99/Heval-Morphe-Patches`

## 3.6.0-dev.4 (2026-12-19)

> Pre-release on the dev channel. Changes since v3.6.0-dev.3. Stable users get these changes with the next stable release.

In this release: 9 compatibility updates.

### Compatibility updates
- **Brave Browser:** `1.101.66` → `1.101.67`
- **Hevy:** `3.5.0` → `3.6.0`
- **NotiAlarm:** `1.3.51` → `1.3.52`
- **Pro Launcher:** `v2.4.5` → `v2.4.6`
- **Smart Launcher:** `6.6 build 030` → `6.6 build 031`
- **Taskito:** `26.12.2` → `26.12.3`
- **Viaplay:** `26.49.0` → `26.50.0`
- **Wink:** `3.22.5` → `3.24.5`
- **Yahoo Sports:** `12.30.0` → `12.31.0`

### Other changes
- **Improved:** Narrower bar widths and an icon-sized pill in FotMob and Truecaller ([#279](https://github.com/heval99/Heval-Morphe-Patches/issues/279))
- **Improved:** Update 9 apps to their latest verified versions; fix Truecaller Drive backup and AdGuard filter-update logging

### Download and verify

[patches-3.6.0-dev.4.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.4/patches-3.6.0-dev.4.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.4/SHA256SUMS.txt) · [All changes since v3.6.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.6.0-dev.3...v3.6.0-dev.4)

Build provenance: `gh attestation verify patches-3.6.0-dev.4.mpp -R heval99/Heval-Morphe-Patches`

## 3.6.0-dev.3 (2026-12-19)

> Pre-release on the dev channel. Changes since v3.6.0-dev.2. Stable users get these changes with the next stable release.

### Shared patches
- **Fixed:** File Truecaller, FotMob and Samsung Keyboard rows under the right categories

### Download and verify

[patches-3.6.0-dev.3.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.3/patches-3.6.0-dev.3.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.3/SHA256SUMS.txt) · [All changes since v3.6.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.6.0-dev.2...v3.6.0-dev.3)

Build provenance: `gh attestation verify patches-3.6.0-dev.3.mpp -R heval99/Heval-Morphe-Patches`

## 3.6.0-dev.2 (2026-12-19)

> Pre-release on the dev channel. Changes since v3.6.0-dev.1. Stable users get these changes with the next stable release.

### Other changes
- **Improved:** Show selection switch for the floating navigation bar in FotMob and Truecaller

### Download and verify

[patches-3.6.0-dev.2.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.2/patches-3.6.0-dev.2.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.2/SHA256SUMS.txt) · [All changes since v3.6.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.6.0-dev.1...v3.6.0-dev.2)

Build provenance: `gh attestation verify patches-3.6.0-dev.2.mpp -R heval99/Heval-Morphe-Patches`

## 3.6.0-dev.1 (2026-12-19)

> Pre-release on the dev channel. Changes since v3.5.0. Stable users get these changes with the next stable release.

### 365Scores · 15.0.4

- **365Scores - Added:** Themed icon — Lets the app icon follow Android's themed icons

### Forza Football · 7.0.1

- **Forza Football - Added:** Themed icon — Lets the app icon follow Android's themed icons

### OneCricket · 26.10.01

- **OneCricket - Added:** Themed icon — Lets the app icon follow Android's themed icons

### Other changes
- **Improved:** Redesign Patch settings and add themed icons for 365Scores, Forza Football and OneCricket

### Download and verify

[patches-3.6.0-dev.1.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.1/patches-3.6.0-dev.1.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.6.0-dev.1/SHA256SUMS.txt) · [All changes since v3.5.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.5.0...v3.6.0-dev.1)

Build provenance: `gh attestation verify patches-3.6.0-dev.1.mpp -R heval99/Heval-Morphe-Patches`

## 3.5.0 (2026-12-18)

In this release: 2 new apps, 55 new patches for existing apps, 49 apps with patch changes, 19 compatibility updates.

### New apps
- **LWP+:** `3.83` · Disable ads, Disable telemetry, Enable Premium
- **WeNote:** `6.95` · Disable ads, Disable telemetry, Enable Premium

### #Notepad · 5.4.4.19080

- **#Notepad - Added:** Disable telemetry — Disables analytics, attribution and crash reporting

### AdGuard (Android TV) · 4.16.3

**Compatibility:** `4.16.2` → `4.16.3`

- **AdGuard (Android TV) - Added:** Log filter update errors — Writes AdGuard's filter update errors to the system log

### Allente · 6.3.0.0

- **Allente - Improved:** Add Disable telemetry

### Aqua Mail · 2.8.3

**Compatibility:** `2.8.2` → `2.8.3`

- **Aqua Mail - Added:** Disable ads — Removes ads
- **Aqua Mail - Added:** Disable telemetry — Turns off analytics, crash reporting and tracking

### Automatic Tag Editor · 2.4.8

- **Automatic Tag Editor - Fixed:** Disable signature check also covers the tag-write gate

### BBC News · 2026.12.0

**Compatibility:** `2026.11.0` → `2026.12.0`

- **BBC News - Added:** Disable telemetry — Turns off analytics, tracking and crash reporting

### BeSoccer · 6.8.0

- **BeSoccer - Added:** Disable telemetry — Disables analytics, tracking and crash reporting

### Bold · 6.5.2

- **Bold - Added:** Disable telemetry — Disables analytics, crash reporting and performance monitoring

### Bookly · 2.4.5

- **Bookly - Added:** Disable ads — Removes all ads
- **Bookly - Added:** Disable telemetry — Turns off analytics and crash reporting

### Brave Browser · 1.101.66

**Compatibility:** `1.101.63` → `1.101.66`

- **Brave Browser - Added:** Fullscreen mode — Adds a menu switch that hides the toolbars and system bars while you browse
- **Brave Browser - Fixed:** Let Userscripts add its menu row when the Exit row was changed ([#250](https://github.com/heval99/Heval-Morphe-Patches/issues/250))
- **Brave Browser - Fixed:** Userscripts menu entry on the Play build
- **Brave Browser - Fixed:** Keep Brave Origin switches off when the page reopens ([#263](https://github.com/heval99/Heval-Morphe-Patches/issues/263))

### CamScanner · 7.31.0.2612020000

**Compatibility:** `7.30.5.2611260000` → `7.31.0.2612020000`

- **CamScanner - Added:** Spoof install source — Makes CamScanner think it was installed from the Play Store, so its cloud scanner accepts the re-signed build
- **CamScanner - Added:** Spoof signature — Fixes CamScanner's signature checks and its cloud scanner after re-signing
- **CamScanner - Fixed:** Apply Magic Pro filter and auto crop to imported scans
- **CamScanner - Fixed:** Never crash on launch if the CREATOR wrap fails

### Castbox · 11.27.0-261014339

- **Castbox - Added:** Disable telemetry — Turns off analytics, crash reporting and tracking

### EasyNotes · 1.3.68.1207

**Compatibility:** `1.3.67.1118` → `1.3.68.1207`

- **EasyNotes - Added:** Disable telemetry — Disables analytics and crash reporting

### Eyecon · 4.2026.12.14.1611

**Compatibility:** `4.2026.12.10.1545` → `4.2026.12.14.1611`

- **Eyecon - Added:** Hide caller ID notifications — Hides the 'Caller ID is active' and 'Starting caller ID' notifications

### Fishing Points · 4.8.3

- **Fishing Points - Added:** Disable ads — Removes all ads
- **Fishing Points - Added:** Disable telemetry — Disables analytics and crash reporting

### Flashscore · 26.12.1

- **Flashscore - Added:** Clean shared links — Removes tracking from shared article links
- **Flashscore - Added:** Hide team logos — Hides team logos and player photos
- **Flashscore - Added:** Keep screen on — Keeps the screen on while the app is open

### FotMob · 245.18750.20261204

- **FotMob - Added:** 24-hour time — Shows match times on a 24-hour clock whatever your phone is set to
- **FotMob - Added:** Use custom font — Replaces FotMob's font with TTF or OTF files you choose
- **FotMob - Improved:** Add a Navigation bar settings page for the floating bar ([#260](https://github.com/heval99/Heval-Morphe-Patches/issues/260))
- **FotMob - Improved:** Add presets and look options to the Navigation bar page
- **FotMob - Improved:** Add Hide on scroll to the floating navigation bar ([#279](https://github.com/heval99/Heval-Morphe-Patches/issues/279))
- **FotMob - Improved:** Add search button and readable Light/Dark tints to the floating navigation bar
- **FotMob - Improved:** Add 24-hour time and Use custom font, keep the opening score hidden in Spoiler-free mode
- **FotMob - Fixed:** Smaller floating navigation bar without labels, no inner indicator box or icon jump ([#260](https://github.com/heval99/Heval-Morphe-Patches/issues/260))

### Futbin · 27.20

**Compatibility:** `27.19` → `27.20`

- **Futbin - Added:** Disable telemetry — Turns off analytics and crash reporting

### Hevy · 3.5.0

**Compatibility:** `3.3.0` → `3.5.0`

- **Hevy - Fixed:** Stop Sentry providers in bytecode instead of editing the manifest

### Hyperion Launcher · 2.2.22

**Compatibility:** `2.2.20` → `2.2.22`

- **Hyperion Launcher - Added:** Disable telemetry — Turns off analytics and crash reporting

### IrCode Finder · 14.17.0 build 206 InAPP

- **IrCode Finder - Added:** Disable telemetry — Disables analytics and crash reporting

### Jyllands Posten · 2026.11.20

**Compatibility:** `2026.10.15` → `2026.11.20`

- **Jyllands Posten - Improved:** Block video prerolls, Gemius, Adobe and Snowplow auto-events

### L'Équipe · 10.73.0

- **L'Équipe - Added:** Disable telemetry — Turns off analytics, crash reporting and tracking

### Livescore · 10.6

- **Livescore - Added:** Exact times — Shows real dates and times instead of times like "5m ago"

### Minimalist Launcher · 2.0.1v242

- **Minimalist Launcher - Added:** Disable telemetry — Turns off analytics, tracking and crash reporting

### Moon+ Reader · 10.8

- **Moon+ Reader - Added:** Enable Premium — Unlocks the Pro features
- **Moon+ Reader - Improved:** Add Enable Premium to Moon+ Reader and Disable telemetry to WSJ

### OneFootball · 15.155.0

**Compatibility:** `15.153.1` → `15.155.0`

- **OneFootball - Added:** Exact times — Shows real dates and times instead of times like "5m ago"

### Pi Music Player · 3.2.3.0_release_1

- **Pi Music Player - Added:** Disable telemetry — Turns off analytics and crash reporting

### Podcast Republic · 9.17.0-260909124

- **Podcast Republic - Added:** Disable telemetry — Turns off analytics, crash reporting and tracking

### Pro Launcher · v2.4.5

- **Pro Launcher - Added:** Disable telemetry — Turns off crash reporting

### RTÉ News · 10.0.5

- **RTÉ News - Added:** Disable telemetry — Turns off crash reporting

### Simple Radio · 6.3.2

- **Simple Radio - Added:** Disable telemetry — Disables analytics and crash reporting

### Smart Launcher · 6.6 build 030

- **Smart Launcher - Added:** Hide hidden apps entry — Moves Hidden apps from the drawer menu to a long press on the drawer title
- **Smart Launcher - Fixed:** Open Hidden apps after a 1 s hold ([#196](https://github.com/heval99/Heval-Morphe-Patches/issues/196))

### Sofascore · 26.12.07

**Compatibility:** `26.11.30` → `26.12.07`

- **Sofascore - Added:** Default competition tab — Adds a setting to open competition pages on the tab you choose
- **Sofascore - Added:** Default team tab — Adds a setting to open team pages on the tab you choose
- **Sofascore - Added:** Hide match cards — Adds switches to hide cards on the match page
- **Sofascore - Improved:** Add opt-in Frosted glass option to Glass navigation bar
- **Sofascore - Fixed:** Apply font weights in Use custom font ([#213](https://github.com/heval99/Heval-Morphe-Patches/issues/213))

### SoundHound · 10.5.8

- **SoundHound - Added:** Disable telemetry — Turns off analytics, crash reporting and tracking

### Taskito · 26.12.2

- **Taskito - Added:** Disable telemetry — Turns off analytics and crash reporting

### The Wall Street Journal · 15.15.0.46456

**Compatibility:** `15.14.0.44975` → `15.15.0.46456`

- **The Wall Street Journal - Added:** Disable telemetry — Turns off analytics and crash reporting
- **The Wall Street Journal - Improved:** Add Enable Premium to Moon+ Reader and Disable telemetry to WSJ

### TimeTune · 5.6.3

- **TimeTune - Added:** Disable telemetry — Turns off analytics

### Transfermarkt · 4.4.1

- **Transfermarkt - Added:** Disable rating prompts — Disables the rating prompt

### Truecaller · 26.49.9

**Compatibility:** `26.48.7` → `26.49.9`

- **Truecaller - Added:** Hide ad controls in Privacy Center — Hides the "Control how ads appear to you" row in Privacy Center
- **Truecaller - Added:** Hide Search in Truecaller — Removes "Search in Truecaller" from the text selection menu
- **Truecaller - Added:** Hide Verify on LinkedIn — Hides the Verify on LinkedIn promo on your profile
- **Truecaller - Added:** Hide You tab — Hides the You tab and puts the profile button back in the search bar
- **Truecaller - Added:** Return to call log after calls — Stops the contact page from opening after calls you make in Truecaller
- **Truecaller - Improved:** Add Hide You tab and a Fraud insurance profile menu switch ([#252](https://github.com/heval99/Heval-Morphe-Patches/issues/252))
- **Truecaller - Improved:** Turn Heval Controls patches on by default and add Return to call log after calls ([#254](https://github.com/heval99/Heval-Morphe-Patches/issues/254), [#232](https://github.com/heval99/Heval-Morphe-Patches/issues/232))
- **Truecaller - Improved:** Add requested Patch settings features ([#257](https://github.com/heval99/Heval-Morphe-Patches/issues/257), [#264](https://github.com/heval99/Heval-Morphe-Patches/issues/264), [#262](https://github.com/heval99/Heval-Morphe-Patches/issues/262), [#252](https://github.com/heval99/Heval-Morphe-Patches/issues/252), [#256](https://github.com/heval99/Heval-Morphe-Patches/issues/256), [#260](https://github.com/heval99/Heval-Morphe-Patches/issues/260))
- **Truecaller - Improved:** Add a Navigation bar settings page for the floating bar ([#260](https://github.com/heval99/Heval-Morphe-Patches/issues/260))
- **Truecaller - Improved:** Add presets and look options to the Navigation bar page
- **Truecaller - Improved:** Add Hide on scroll to the floating navigation bar ([#279](https://github.com/heval99/Heval-Morphe-Patches/issues/279))
- **Truecaller - Improved:** Add search button and readable Light/Dark tints to the floating navigation bar
- **Truecaller - Fixed:** Keep the dial pad button above the floating bar after a tab switch ([#253](https://github.com/heval99/Heval-Morphe-Patches/issues/253))
- **Truecaller - Fixed:** Start the SMS verification switch on ([#273](https://github.com/heval99/Heval-Morphe-Patches/issues/273))
- **Truecaller - Fixed:** Smaller floating navigation bar without labels, no inner indicator box or icon jump ([#260](https://github.com/heval99/Heval-Morphe-Patches/issues/260))
- **Truecaller - Fixed:** Keep the glass bar's Android version checks so it no longer crashes on Android 11 ([#278](https://github.com/heval99/Heval-Morphe-Patches/issues/278))
- **Truecaller - Changed:** Disable call button haptics, Disable Who viewed me, Fix T9 contact search, Floating navigation bar, Hide after-call screen for contacts, Hide Assistant tab, Hide Blocking tab, Hide business media, Hide call log filters, Hide family button, Hide frequently called contacts, Hide important senders, Hide inbox cards, Hide inbox categories, Hide Messages tab, Hide poor network warning, Hide Premium tab, Hide profile menu items, Hide Scam feed, Hide subscription offers, Restore classic call log, Show caller number in call log, Swap call answer and decline buttons, Tap call history to call, Turn off Ad Campaign Analytics and Use SMS for verification codes are now on by default

### TV 2 Nyheder · 2026.12.1-10191:RELEASE

- **TV 2 Nyheder - Improved:** Block video prerolls, Gemius, Adobe and Snowplow auto-events

### TV 2 Play · 2026.12-1

**Compatibility:** `2026.12` → `2026.12-1`

- **TV 2 Play - Added:** Disable ads — Removes the ads played before videos
- **TV 2 Play - Added:** Disable rating prompts — Disables the rating prompt
- **TV 2 Play - Improved:** Add Disable ads and Disable rating prompts, extend Disable telemetry

### TV Smarters Player Expert · 11.9.0

- **TV Smarters Player Expert - Fixed:** Unlock premium without a RevenueCat entitlement entry

### UpNote · 9.22.8

- **UpNote - Added:** Disable telemetry — Turns off crash reporting

### VesselFinder · 6.8.0

- **VesselFinder - Added:** Disable telemetry — Turns off analytics

### Via · 7.6.1

- **Via - Improved:** Add Disable telemetry

### Weather Underground · 6.20.1

- **Weather Underground - Added:** Disable telemetry — Turns off analytics, crash reporting and tracking

### Wink · 3.22.5

- **Wink - Added:** Disable telemetry — Disables analytics and event tracking

### YouSee Play · 13.13.0 (build 22073)

- **YouSee Play - Improved:** Add Disable telemetry

### Compatibility updates
- **433:** `2.3.674` → `2.3.688`
- **Add Music:** `9.8` → `9.9`
- **Bleacher Report:** `11.14.0.35` → `11.16.0.40`
- **Blockbuster:** `7.1.27` → `7.1.29`
- **Easy Homescreen:** `1.10.36` → `1.10.37`
- **Firefox:** `162.0` → `162.0.1`
- **Firefox Focus:** `162.0` → `162.0.1`
- **Forza Football:** `6.15.10` → `7.0.1`
- **Librera:** `10.2.39` → `10.2.51`
- **Listonic:** `9.27.0` → `9.27.1`
- **mail.com:** `9.22.1` → `9.23.4`
- **Moneycontrol:** `14.6.3.RC0` → `14.6.4`
- **My Talking Tom:** `26.5.4.9664` → `26.6.2.9859`
- **MyFitnessPal:** `26.49.0` → `26.50.0`
- **Niagara Launcher:** `1.16.40` → `1.16.41`
- **Nordjyske:** `8.0.17` → `8.0.21`
- **Politiken:** `4.1.5` → `4.1.6`
- **Structured:** `4.1.1` → `4.1.2`
- **The Guardian:** `6.244.23684` → `6.244.23717`

### Shared patches
- **Improved:** Show full feature descriptions in an info dialog ([#274](https://github.com/heval99/Heval-Morphe-Patches/issues/274))

### Other changes
- **Fixed:** Compare opcodes by value in branch and invoke guards
- **Improved:** Open Patch settings with a long press on the profile picture ([#264](https://github.com/heval99/Heval-Morphe-Patches/issues/264))

### Download and verify

[patches-3.5.0.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0/patches-3.5.0.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0/SHA256SUMS.txt) · [All changes since v3.4.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.4.0...v3.5.0)

Build provenance: `gh attestation verify patches-3.5.0.mpp -R heval99/Heval-Morphe-Patches`

## 3.5.0-dev.10 (2026-12-18)

> Pre-release on the dev channel. Changes since v3.5.0-dev.9. Stable users get these changes with the next stable release.

### Flashscore · 26.12.1

- **Flashscore - Added:** Clean shared links — Removes tracking from shared article links
- **Flashscore - Added:** Hide team logos — Hides team logos and player photos
- **Flashscore - Added:** Keep screen on — Keeps the screen on while the app is open

### FotMob · 245.18750.20261204

- **FotMob - Added:** 24-hour time — Shows match times on a 24-hour clock whatever your phone is set to
- **FotMob - Added:** Use custom font — Replaces FotMob's font with TTF or OTF files you choose
- **FotMob - Improved:** Add presets and look options to the Navigation bar page
- **FotMob - Improved:** Add Hide on scroll to the floating navigation bar ([#279](https://github.com/heval99/Heval-Morphe-Patches/issues/279))
- **FotMob - Improved:** Add search button and readable Light/Dark tints to the floating navigation bar
- **FotMob - Improved:** Add 24-hour time and Use custom font, keep the opening score hidden in Spoiler-free mode

### Smart Launcher · 6.6 build 030

- **Smart Launcher - Fixed:** Open Hidden apps after a 1 s hold ([#196](https://github.com/heval99/Heval-Morphe-Patches/issues/196))

### Sofascore · 26.12.07

- **Sofascore - Added:** Default competition tab — Adds a setting to open competition pages on the tab you choose
- **Sofascore - Added:** Default team tab — Adds a setting to open team pages on the tab you choose
- **Sofascore - Added:** Hide match cards — Adds switches to hide cards on the match page
- **Sofascore - Improved:** Add opt-in Frosted glass option to Glass navigation bar

### Truecaller · 26.49.9

- **Truecaller - Improved:** Add presets and look options to the Navigation bar page
- **Truecaller - Improved:** Add Hide on scroll to the floating navigation bar ([#279](https://github.com/heval99/Heval-Morphe-Patches/issues/279))
- **Truecaller - Improved:** Add search button and readable Light/Dark tints to the floating navigation bar
- **Truecaller - Fixed:** Keep the glass bar's Android version checks so it no longer crashes on Android 11 ([#278](https://github.com/heval99/Heval-Morphe-Patches/issues/278))

### Compatibility updates
- **AdGuard (Android TV):** `4.16.2` → `4.16.3`

### Download and verify

[patches-3.5.0-dev.10.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.10/patches-3.5.0-dev.10.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.10/SHA256SUMS.txt) · [All changes since v3.5.0-dev.9](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.5.0-dev.9...v3.5.0-dev.10)

Build provenance: `gh attestation verify patches-3.5.0-dev.10.mpp -R heval99/Heval-Morphe-Patches`

## 3.5.0-dev.9 (2026-12-18)

> Pre-release on the dev channel. Changes since v3.5.0-dev.8. Stable users get these changes with the next stable release.

### FotMob · 245.18750.20261204

- **FotMob - Fixed:** Smaller floating navigation bar without labels, no inner indicator box or icon jump ([#260](https://github.com/heval99/Heval-Morphe-Patches/issues/260))

### Truecaller · 26.49.9

- **Truecaller - Fixed:** Smaller floating navigation bar without labels, no inner indicator box or icon jump ([#260](https://github.com/heval99/Heval-Morphe-Patches/issues/260))

### Compatibility updates
- **Brave Browser:** `1.101.63` → `1.101.66`
- **mail.com:** `9.22.1` → `9.23.4`
- **Structured:** `4.1.1` → `4.1.2`

### Download and verify

[patches-3.5.0-dev.9.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.9/patches-3.5.0-dev.9.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.9/SHA256SUMS.txt) · [All changes since v3.5.0-dev.8](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.5.0-dev.8...v3.5.0-dev.9)

Build provenance: `gh attestation verify patches-3.5.0-dev.9.mpp -R heval99/Heval-Morphe-Patches`

## 3.5.0-dev.8 (2026-12-18)

> Pre-release on the dev channel. Changes since v3.5.0-dev.7. Stable users get these changes with the next stable release.

### Truecaller · 26.49.9

**Compatibility:** `26.48.7` → `26.49.9`

- **Truecaller - Added:** Hide Verify on LinkedIn — Hides the Verify on LinkedIn promo on your profile

### Compatibility updates
- **Forza Football:** `6.15.10` → `7.0.1`
- **Moneycontrol:** `14.6.3.RC0` → `14.6.4`
- **My Talking Tom:** `26.5.4.9664` → `26.6.2.9859`
- **Sofascore:** `26.11.30` → `26.12.07`
- **The Wall Street Journal:** `15.14.0.44975` → `15.15.0.46456`

### Shared patches
- **Improved:** Show full feature descriptions in an info dialog ([#274](https://github.com/heval99/Heval-Morphe-Patches/issues/274))

### Download and verify

[patches-3.5.0-dev.8.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.8/patches-3.5.0-dev.8.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.8/SHA256SUMS.txt) · [All changes since v3.5.0-dev.7](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.5.0-dev.7...v3.5.0-dev.8)

Build provenance: `gh attestation verify patches-3.5.0-dev.8.mpp -R heval99/Heval-Morphe-Patches`

## 3.5.0-dev.7 (2026-12-18)

> Pre-release on the dev channel. Changes since v3.5.0-dev.6. Stable users get these changes with the next stable release.

In this release: 3 apps with patch changes, 16 compatibility updates.

### Brave Browser · 1.101.63

- **Brave Browser - Fixed:** Keep Brave Origin switches off when the page reopens ([#263](https://github.com/heval99/Heval-Morphe-Patches/issues/263))

### FotMob · 245.18750.20261204

- **FotMob - Improved:** Add a Navigation bar settings page for the floating bar ([#260](https://github.com/heval99/Heval-Morphe-Patches/issues/260))

### Truecaller · 26.48.7

- **Truecaller - Improved:** Add a Navigation bar settings page for the floating bar ([#260](https://github.com/heval99/Heval-Morphe-Patches/issues/260))

### Compatibility updates
- **433:** `2.3.674` → `2.3.688`
- **Aqua Mail:** `2.8.2` → `2.8.3`
- **BBC News:** `2026.11.0` → `2026.12.0`
- **CamScanner:** `7.30.5.2611260000` → `7.31.0.2612020000`
- **EasyNotes:** `1.3.67.1118` → `1.3.68.1207`
- **Eyecon:** `4.2026.12.10.1545` → `4.2026.12.14.1611`
- **Firefox:** `162.0` → `162.0.1`
- **Firefox Focus:** `162.0` → `162.0.1`
- **Futbin:** `27.19` → `27.20`
- **Hyperion Launcher:** `2.2.20` → `2.2.22`
- **Jyllands Posten:** `2026.10.15` → `2026.11.20`
- **Librera:** `10.2.39` → `10.2.51`
- **MyFitnessPal:** `26.49.0` → `26.50.0`
- **Nordjyske:** `8.0.17` → `8.0.21`
- **Politiken:** `4.1.5` → `4.1.6`
- **TV 2 Play:** `2026.12` → `2026.12-1`

### Other changes
- **Improved:** Open Patch settings with a long press on the profile picture ([#264](https://github.com/heval99/Heval-Morphe-Patches/issues/264))

### Download and verify

[patches-3.5.0-dev.7.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.7/patches-3.5.0-dev.7.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.7/SHA256SUMS.txt) · [All changes since v3.5.0-dev.6](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.5.0-dev.6...v3.5.0-dev.7)

Build provenance: `gh attestation verify patches-3.5.0-dev.7.mpp -R heval99/Heval-Morphe-Patches`

## 3.5.0-dev.6 (2026-12-17)

> Pre-release on the dev channel. Changes since v3.5.0-dev.5. Stable users get these changes with the next stable release.

### Truecaller · 26.48.7

- **Truecaller - Fixed:** Start the SMS verification switch on ([#273](https://github.com/heval99/Heval-Morphe-Patches/issues/273))

### Download and verify

[patches-3.5.0-dev.6.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.6/patches-3.5.0-dev.6.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.6/SHA256SUMS.txt) · [All changes since v3.5.0-dev.5](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.5.0-dev.5...v3.5.0-dev.6)

Build provenance: `gh attestation verify patches-3.5.0-dev.6.mpp -R heval99/Heval-Morphe-Patches`

## 3.5.0-dev.5 (2026-12-17)

> Pre-release on the dev channel. Changes since v3.5.0-dev.4. Stable users get these changes with the next stable release.

In this release: 4 new patches for existing apps, 4 apps with patch changes, 7 compatibility updates.

### AdGuard (Android TV) · 4.16.2

- **AdGuard (Android TV) - Added:** Log filter update errors — Writes AdGuard's filter update errors to the system log

### Brave Browser · 1.101.63

- **Brave Browser - Added:** Fullscreen mode — Adds a menu switch that hides the toolbars and system bars while you browse

### Sofascore · 26.11.30

- **Sofascore - Fixed:** Apply font weights in Use custom font ([#213](https://github.com/heval99/Heval-Morphe-Patches/issues/213))

### Truecaller · 26.48.7

- **Truecaller - Added:** Hide ad controls in Privacy Center — Hides the "Control how ads appear to you" row in Privacy Center
- **Truecaller - Added:** Hide Search in Truecaller — Removes "Search in Truecaller" from the text selection menu
- **Truecaller - Improved:** Add requested Patch settings features ([#257](https://github.com/heval99/Heval-Morphe-Patches/issues/257), [#264](https://github.com/heval99/Heval-Morphe-Patches/issues/264), [#262](https://github.com/heval99/Heval-Morphe-Patches/issues/262), [#252](https://github.com/heval99/Heval-Morphe-Patches/issues/252), [#256](https://github.com/heval99/Heval-Morphe-Patches/issues/256), [#260](https://github.com/heval99/Heval-Morphe-Patches/issues/260))
- **Truecaller - Changed:** Turn off Ad Campaign Analytics and Use SMS for verification codes are now on by default

### Compatibility updates
- **Add Music:** `9.8` → `9.9`
- **Bleacher Report:** `11.14.0.35` → `11.16.0.40`
- **Blockbuster:** `7.1.27` → `7.1.29`
- **Listonic:** `9.27.0` → `9.27.1`
- **Niagara Launcher:** `1.16.40` → `1.16.41`
- **OneFootball:** `15.153.1` → `15.155.0`
- **The Guardian:** `6.244.23684` → `6.244.23717`

### Other changes
- **Fixed:** Compare opcodes by value in branch and invoke guards

### Download and verify

[patches-3.5.0-dev.5.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.5/patches-3.5.0-dev.5.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.5/SHA256SUMS.txt) · [All changes since v3.5.0-dev.4](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.5.0-dev.4...v3.5.0-dev.5)

Build provenance: `gh attestation verify patches-3.5.0-dev.5.mpp -R heval99/Heval-Morphe-Patches`

## 3.5.0-dev.4 (2026-12-16)

> Pre-release on the dev channel. Changes since v3.5.0-dev.3. Stable users get these changes with the next stable release.

### Automatic Tag Editor · 2.4.8

- **Automatic Tag Editor - Fixed:** Disable signature check also covers the tag-write gate

### Brave Browser · 1.101.63

- **Brave Browser - Fixed:** Userscripts menu entry on the Play build

### CamScanner · 7.30.5.2611260000

- **CamScanner - Fixed:** Apply Magic Pro filter and auto crop to imported scans
- **CamScanner - Fixed:** Never crash on launch if the CREATOR wrap fails

### Download and verify

[patches-3.5.0-dev.4.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.4/patches-3.5.0-dev.4.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.4/SHA256SUMS.txt) · [All changes since v3.5.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.5.0-dev.3...v3.5.0-dev.4)

Build provenance: `gh attestation verify patches-3.5.0-dev.4.mpp -R heval99/Heval-Morphe-Patches`

## 3.5.0-dev.3 (2026-12-16)

> Pre-release on the dev channel. Changes since v3.5.0-dev.2. Stable users get these changes with the next stable release.

### CamScanner · 7.30.5.2611260000

- **CamScanner - Added:** Spoof install source — Makes CamScanner think it was installed from the Play Store, so its cloud scanner accepts the re-signed build
- **CamScanner - Added:** Spoof signature — Fixes CamScanner's signature checks and its cloud scanner after re-signing

### TV Smarters Player Expert · 11.9.0

- **TV Smarters Player Expert - Fixed:** Unlock premium without a RevenueCat entitlement entry

### Download and verify

[patches-3.5.0-dev.3.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.3/patches-3.5.0-dev.3.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.3/SHA256SUMS.txt) · [All changes since v3.5.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.5.0-dev.2...v3.5.0-dev.3)

Build provenance: `gh attestation verify patches-3.5.0-dev.3.mpp -R heval99/Heval-Morphe-Patches`

## 3.5.0-dev.2 (2026-12-16)

> Pre-release on the dev channel. Changes since v3.5.0-dev.1. Stable users get these changes with the next stable release.

In this release: 2 new apps, 25 new patches for existing apps, 27 apps with patch changes.

### New apps
- **LWP+:** `3.83` · Disable ads, Disable telemetry, Enable Premium
- **WeNote:** `6.95` · Disable ads, Disable telemetry, Enable Premium

### #Notepad · 5.4.4.19080

- **#Notepad - Added:** Disable telemetry — Disables analytics, attribution and crash reporting

### Allente · 6.3.0.0

- **Allente - Improved:** Add Disable telemetry

### Aqua Mail · 2.8.2

- **Aqua Mail - Added:** Disable ads — Removes ads
- **Aqua Mail - Added:** Disable telemetry — Turns off analytics, crash reporting and tracking

### BeSoccer · 6.8.0

- **BeSoccer - Added:** Disable telemetry — Disables analytics, tracking and crash reporting

### Bookly · 2.4.5

- **Bookly - Added:** Disable ads — Removes all ads
- **Bookly - Added:** Disable telemetry — Turns off analytics and crash reporting

### EasyNotes · 1.3.67.1118

- **EasyNotes - Added:** Disable telemetry — Disables analytics and crash reporting

### Fishing Points · 4.8.3

- **Fishing Points - Added:** Disable ads — Removes all ads
- **Fishing Points - Added:** Disable telemetry — Disables analytics and crash reporting

### Futbin · 27.19

- **Futbin - Added:** Disable telemetry — Turns off analytics and crash reporting

### Hevy · 3.5.0

- **Hevy - Fixed:** Stop Sentry providers in bytecode instead of editing the manifest

### Hyperion Launcher · 2.2.20

- **Hyperion Launcher - Added:** Disable telemetry — Turns off analytics and crash reporting

### IrCode Finder · 14.17.0 build 206 InAPP

- **IrCode Finder - Added:** Disable telemetry — Disables analytics and crash reporting

### Jyllands Posten · 2026.10.15

- **Jyllands Posten - Improved:** Block video prerolls, Gemius, Adobe and Snowplow auto-events

### Minimalist Launcher · 2.0.1v242

- **Minimalist Launcher - Added:** Disable telemetry — Turns off analytics, tracking and crash reporting

### Pi Music Player · 3.2.3.0_release_1

- **Pi Music Player - Added:** Disable telemetry — Turns off analytics and crash reporting

### Pro Launcher · v2.4.5

- **Pro Launcher - Added:** Disable telemetry — Turns off crash reporting

### RTÉ News · 10.0.5

- **RTÉ News - Added:** Disable telemetry — Turns off crash reporting

### Simple Radio · 6.3.2

- **Simple Radio - Added:** Disable telemetry — Disables analytics and crash reporting

### Taskito · 26.12.2

- **Taskito - Added:** Disable telemetry — Turns off analytics and crash reporting

### TimeTune · 5.6.3

- **TimeTune - Added:** Disable telemetry — Turns off analytics

### Truecaller · 26.48.7

- **Truecaller - Added:** Return to call log after calls — Stops the contact page from opening after calls you make in Truecaller
- **Truecaller - Improved:** Turn Heval Controls patches on by default and add Return to call log after calls ([#254](https://github.com/heval99/Heval-Morphe-Patches/issues/254), [#232](https://github.com/heval99/Heval-Morphe-Patches/issues/232))
- **Truecaller - Changed:** Disable call button haptics, Disable Who viewed me, Fix T9 contact search, Floating navigation bar, Hide after-call screen for contacts, Hide Assistant tab, Hide Blocking tab, Hide business media, Hide call log filters, Hide family button, Hide frequently called contacts, Hide important senders, Hide inbox cards, Hide inbox categories, Hide Messages tab, Hide poor network warning, Hide Premium tab, Hide profile menu items, Hide Scam feed, Hide subscription offers, Hide You tab, Restore classic call log, Show caller number in call log, Swap call answer and decline buttons and Tap call history to call are now on by default

### TV 2 Nyheder · 2026.12.1-10191:RELEASE

- **TV 2 Nyheder - Improved:** Block video prerolls, Gemius, Adobe and Snowplow auto-events

### TV 2 Play · 2026.12

- **TV 2 Play - Added:** Disable ads — Removes the ads played before videos
- **TV 2 Play - Added:** Disable rating prompts — Disables the rating prompt
- **TV 2 Play - Improved:** Add Disable ads and Disable rating prompts, extend Disable telemetry

### UpNote · 9.22.8

- **UpNote - Added:** Disable telemetry — Turns off crash reporting

### VesselFinder · 6.8.0

- **VesselFinder - Added:** Disable telemetry — Turns off analytics

### Via · 7.6.1

- **Via - Improved:** Add Disable telemetry

### Wink · 3.22.5

- **Wink - Added:** Disable telemetry — Disables analytics and event tracking

### YouSee Play · 13.13.0 (build 22073)

- **YouSee Play - Improved:** Add Disable telemetry

### Download and verify

[patches-3.5.0-dev.2.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.2/patches-3.5.0-dev.2.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.2/SHA256SUMS.txt) · [All changes since v3.5.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.5.0-dev.1...v3.5.0-dev.2)

Build provenance: `gh attestation verify patches-3.5.0-dev.2.mpp -R heval99/Heval-Morphe-Patches`

## 3.5.0-dev.1 (2026-12-15)

> Pre-release on the dev channel. Changes since v3.4.0. Stable users get these changes with the next stable release.

In this release: 15 new patches for existing apps, 16 apps with patch changes, 2 compatibility updates.

### BBC News · 2026.11.0

- **BBC News - Added:** Disable telemetry — Turns off analytics, tracking and crash reporting

### Bold · 6.5.2

- **Bold - Added:** Disable telemetry — Disables analytics, crash reporting and performance monitoring

### Brave Browser · 1.101.63

- **Brave Browser - Fixed:** Let Userscripts add its menu row when the Exit row was changed ([#250](https://github.com/heval99/Heval-Morphe-Patches/issues/250))

### Castbox · 11.27.0-261014339

- **Castbox - Added:** Disable telemetry — Turns off analytics, crash reporting and tracking

### Eyecon · 4.2026.12.10.1545

- **Eyecon - Added:** Hide caller ID notifications — Hides the 'Caller ID is active' and 'Starting caller ID' notifications

### L'Équipe · 10.73.0

- **L'Équipe - Added:** Disable telemetry — Turns off analytics, crash reporting and tracking

### Livescore · 10.6

- **Livescore - Added:** Exact times — Shows real dates and times instead of times like "5m ago"

### Moon+ Reader · 10.8

- **Moon+ Reader - Added:** Enable Premium — Unlocks the Pro features
- **Moon+ Reader - Improved:** Add Enable Premium to Moon+ Reader and Disable telemetry to WSJ

### OneFootball · 15.153.1

- **OneFootball - Added:** Exact times — Shows real dates and times instead of times like "5m ago"

### Podcast Republic · 9.17.0-260909124

- **Podcast Republic - Added:** Disable telemetry — Turns off analytics, crash reporting and tracking

### Smart Launcher · 6.6 build 030

- **Smart Launcher - Added:** Hide hidden apps entry — Moves Hidden apps from the drawer menu to a long press on the drawer title

### SoundHound · 10.5.8

- **SoundHound - Added:** Disable telemetry — Turns off analytics, crash reporting and tracking

### The Wall Street Journal · 15.14.0.44975

- **The Wall Street Journal - Added:** Disable telemetry — Turns off analytics and crash reporting
- **The Wall Street Journal - Improved:** Add Enable Premium to Moon+ Reader and Disable telemetry to WSJ

### Transfermarkt · 4.4.1

- **Transfermarkt - Added:** Disable rating prompts — Disables the rating prompt

### Truecaller · 26.48.7

- **Truecaller - Added:** Hide You tab — Hides the You tab and puts the profile button back in the search bar
- **Truecaller - Improved:** Add Hide You tab and a Fraud insurance profile menu switch ([#252](https://github.com/heval99/Heval-Morphe-Patches/issues/252))
- **Truecaller - Fixed:** Keep the dial pad button above the floating bar after a tab switch ([#253](https://github.com/heval99/Heval-Morphe-Patches/issues/253))

### Weather Underground · 6.20.1

- **Weather Underground - Added:** Disable telemetry — Turns off analytics, crash reporting and tracking

### Compatibility updates
- **Easy Homescreen:** `1.10.36` → `1.10.37`
- **Hevy:** `3.3.0` → `3.5.0`

### Download and verify

[patches-3.5.0-dev.1.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.1/patches-3.5.0-dev.1.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.5.0-dev.1/SHA256SUMS.txt) · [All changes since v3.4.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.4.0...v3.5.0-dev.1)

Build provenance: `gh attestation verify patches-3.5.0-dev.1.mpp -R heval99/Heval-Morphe-Patches`

## 3.4.0 (2026-12-15)

In this release: 20 new patches for existing apps, 12 apps with patch changes, 44 compatibility updates, 1 removed patch.

### AdGuard (Android TV) · 4.16.2

**Compatibility:** `4.16.1` → `4.16.2`

- **AdGuard (Android TV) - Added:** Disable update check — Stops the app from updating itself to the unpatched version
- **AdGuard (Android TV) - Improved:** Support the Android TV build of 4.16.1
- **AdGuard (Android TV) - Improved:** Update to 4.16.2 for phone and TV

### Automatic Tag Editor · 2.4.8

**Compatibility:** `2.4.7` → `2.4.8`

- **Automatic Tag Editor - Added:** Disable signature check — Stops the "not an original version" launch block

### Brave Browser · 1.101.63

**Compatibility:** `1.100.59` → `1.101.63`

- **Brave Browser - Added:** Keep toolbar visible — Stops the toolbars from hiding while you scroll

### Eyecon · 4.2026.12.10.1545

**Compatibility:** `4.2026.11.30.1453` → `4.2026.12.10.1545`

- **Eyecon - Added:** Hide Rewards tab — Hides the Rewards tab in the bottom bar
- **Eyecon - Added:** Skip contacts consent prompt — Skips the 'How Eyecon works' consent dialog during setup
- **Eyecon - Fixed:** Keep the Spam tab hidden and add "Hide Rewards tab"

### Firefox Focus · 162.0

**Compatibility:** `161.0` → `162.0`

- **Firefox Focus - Improved:** Add Cookie-Editor to add-on support
- **Firefox Focus - Fixed:** Restore Add-on support on 162.0 ([#241](https://github.com/heval99/Heval-Morphe-Patches/issues/241))

### Flashscore · 26.12.1

- **Flashscore - Added:** Colour-blind palette — Recolours ratings and good or bad marks so they are easier to tell apart with colour blindness
- **Flashscore - Added:** Default match tab — Adds a setting to open matches on the tab you choose
- **Flashscore - Added:** Hide TV listings — Hides TV listings on match pages
- **Flashscore - Improved:** Hide match reports, previews and breaking news, add Hide TV listings
- **Flashscore - Improved:** Extend spoiler-free mode to the match page, standings and the full-time rule
- **Flashscore - Fixed:** Keep the header stub's holder register intact

### FotMob · 245.18750.20261204

**Compatibility:** `243.18582.20261126` → `245.18750.20261204`

- **FotMob - Added:** Colour-blind palette — Recolours ratings so they are easier to tell apart with colour blindness
- **FotMob - Added:** Floating navigation bar — Turns the bottom bar into a floating glass bar
- **FotMob - Added:** Hide match facts cards — Adds switches to hide cards on the match Facts tab
- **FotMob - Added:** Hide Predictor promos — Hides the Predictor game link on match polls
- **FotMob - Added:** Start tab — Adds a setting to choose the tab FotMob opens on
- **FotMob - Improved:** Extend spoiler-free mode to the winner name, bracket score, shared goal text and league tables
- **FotMob - Removed:** Start on Following

### Samsung Keyboard · 5.9.50.48

**Compatibility:** `5.9.40.75` → `5.9.50.48`

- **Samsung Keyboard - Improved:** Update to 5.9.50.48

### Shazam · 17.3.0-261203

**Compatibility:** `17.2.0-261126` → `17.3.0-261203`

- **Shazam - Added:** Hide promotions — Hides the Apple Music and Apple Music Classical offers
- **Shazam - Fixed:** Mention sign-in in the Spoof signature description

### Sofascore · 26.11.30

**Compatibility:** `26.11.23` → `26.11.30`

- **Sofascore - Added:** Colour-blind palette — Recolours ratings and good or bad marks so they are easier to tell apart with colour blindness
- **Sofascore - Added:** Default match tab — Adds a setting to open match pages on the tab you choose
- **Sofascore - Added:** Hide Ticket Tracker — Hides the Ticket Tracker page from Favorites
- **Sofascore - Added:** Use custom font — Replaces Sofascore's font resources with a TTF or OTF file you choose
- **Sofascore - Improved:** Add a tinted Material You dark style
- **Sofascore - Improved:** Theme the favourites widget with Material You
- **Sofascore - Improved:** Add opt-in custom font
- **Sofascore - Improved:** Hide sponsor branding, stop Games reminders, skip the Feed prompt and block Facebook app events
- **Sofascore - Improved:** Extend spoiler-free mode to standings, the period table, the highlights banner and the standings tabs
- **Sofascore - Improved:** Hide knockout trees while a marked match is live
- **Sofascore - Fixed:** Remove the "Hide Sevilla and Marseille promotion" switch
- **Sofascore - Fixed:** Remove promo switches for ended events and covered banners

### Truecaller · 26.48.7

**Compatibility:** `26.46.7` → `26.48.7`

- **Truecaller - Added:** Floating navigation bar — Turns the bottom bar into a floating glass bar
- **Truecaller - Added:** Hide inbox categories — Hides the Categories section on the Messages tab
- **Truecaller - Improved:** Update to 26.48.7
- **Truecaller - Improved:** Block first-party analytics and hide more promos and nudges
- **Truecaller - Fixed:** Gate every after-call launch, hide tabs tooltip, drop saved-contact name switch
- **Truecaller - Fixed:** Stop false "Age verification failed" at sign-up

### TV Smarters Player Expert · 11.9.0

**Compatibility:** `11.6.3` → `11.9.0`

- **TV Smarters Player Expert - Improved:** Update to 11.9.0

### Compatibility updates
- **365Scores:** `15.0.3` → `15.0.4`
- **433:** `2.3.646` → `2.3.674`
- **BeSoccer:** `6.7.1` → `6.8.0`
- **BLE Scanner:** `4.8` → `4.9`
- **BlueMail:** `2.2.448` → `2.2.456`
- **Bluetooth Scanner:** `1.9.4` → `1.9.5`
- **BoxBox:** `5.4.19` → `5.4.21`
- **Brevent:** `4.2.31.1` → `4.2.32.1`
- **CamScanner:** `7.29.6.2611250000` → `7.30.5.2611260000`
- **CREX:** `26.11.08` → `26.12.04`
- **DRTV:** `4.40.5` → `4.40.6`
- **Easy Homescreen:** `1.10.35` → `1.10.36`
- **EasyNotes:** `1.3.66.1117` → `1.3.67.1118`
- **Eurosport:** `8.35.0` → `8.36.0`
- **FairEmail:** `1.2343` → `1.2344`
- **Firefox:** `161.0.1` → `162.0`
- **Fishing Points:** `4.8.2` → `4.8.3`
- **Futbin:** `27.17` → `27.19`
- **GPS Map Camera Editor:** `1.0.34` → `1.0.35`
- **Hyperion Launcher:** `2.2.19` → `2.2.20`
- **L'Équipe:** `10.72.0` → `10.73.0`
- **Librera:** `10.2.23` → `10.2.39`
- **Listonic:** `9.25.2` → `9.27.0`
- **Livescore:** `10.5.1` → `10.6`
- **Mango Launcher:** `1.74` → `1.75`
- **Monefy:** `1.23.4` → `1.23.7`
- **My Talking Tom 2:** `26.6.0.30070` → `26.6.1.30742`
- **MyFitnessPal:** `26.47.0` → `26.49.0`
- **NotiAlarm:** `1.3.44` → `1.3.51`
- **OneFootball:** `15.152.0` → `15.153.1`
- **RTÉ News:** `10.0.2` → `10.0.5`
- **Simple Radio:** `6.3.1` → `6.3.2`
- **Smart Launcher:** `6.6 build 029` → `6.6 build 030`
- **Structured:** `4.1.0` → `4.1.1`
- **Taskito:** `26.11.2` → `26.12.2`
- **The Guardian:** `6.243.23599` → `6.244.23684`
- **Transfermarkt:** `4.4.0` → `4.4.1`
- **TV 2 Nyheder:** `2026.11-10189:RELEASE` → `2026.12.1-10191:RELEASE`
- **Via:** `7.5.0` → `7.6.1`
- **Viaplay:** `26.47.0` → `26.49.0`
- **Wink:** `3.21.5` → `3.22.5`
- **Yahoo Sports:** `12.29.0` → `12.30.0`
- **Yara Kids:** `44` → `47`
- **YouSee Play:** `13.12.0 (build 22025)` → `13.13.0 (build 22073)`

### Shared patches
- **Fixed:** Open Patch settings on Root Mount installs

### Other changes
- **Improved:** Update 20 apps to their latest verified versions
- **Improved:** Update Brave, Truecaller and Taskito to latest verified versions
- **Improved:** Update Firefox Focus, Via and Firefox to latest verified versions
- **Improved:** Update FotMob, 365Scores, Sofascore, Livescore, Futbin, Yahoo Sports and CREX
- **Improved:** Update Monefy, Easy Homescreen, BLE Scanner, NotiAlarm, Listonic, GPS Map Camera Editor, Eyecon, Brevent, BlueMail, MyFitnessPal, Shazam, Viaplay and YouSee

### Download and verify

[patches-3.4.0.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0/patches-3.4.0.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0/SHA256SUMS.txt) · [All changes since v3.3.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.3.0...v3.4.0)

Build provenance: `gh attestation verify patches-3.4.0.mpp -R heval99/Heval-Morphe-Patches`

## 3.4.0-dev.12 (2026-12-15)

> Pre-release on the dev channel. Changes since v3.4.0-dev.11. Stable users get these changes with the next stable release.

In this release: 9 new patches for existing apps, 5 apps with patch changes, 5 compatibility updates, 1 removed patch.

### Eyecon · 4.2026.12.10.1545

- **Eyecon - Added:** Hide Rewards tab — Hides the Rewards tab in the bottom bar
- **Eyecon - Added:** Skip contacts consent prompt — Skips the 'How Eyecon works' consent dialog during setup
- **Eyecon - Fixed:** Keep the Spam tab hidden and add "Hide Rewards tab"

### Flashscore · 26.12.1

- **Flashscore - Added:** Hide TV listings — Hides TV listings on match pages
- **Flashscore - Improved:** Hide match reports, previews and breaking news, add Hide TV listings
- **Flashscore - Improved:** Extend spoiler-free mode to the match page, standings and the full-time rule
- **Flashscore - Fixed:** Keep the header stub's holder register intact

### FotMob · 245.18750.20261204

- **FotMob - Added:** Floating navigation bar — Turns the bottom bar into a floating glass bar
- **FotMob - Added:** Hide match facts cards — Adds switches to hide cards on the match Facts tab
- **FotMob - Added:** Hide Predictor promos — Hides the Predictor game link on match polls
- **FotMob - Added:** Start tab — Adds a setting to choose the tab FotMob opens on
- **FotMob - Improved:** Extend spoiler-free mode to the winner name, bracket score, shared goal text and league tables
- **FotMob - Removed:** Start on Following

### Sofascore · 26.11.30

- **Sofascore - Improved:** Hide sponsor branding, stop Games reminders, skip the Feed prompt and block Facebook app events
- **Sofascore - Improved:** Extend spoiler-free mode to standings, the period table, the highlights banner and the standings tabs
- **Sofascore - Improved:** Hide knockout trees while a marked match is live
- **Sofascore - Fixed:** Remove the "Hide Sevilla and Marseille promotion" switch
- **Sofascore - Fixed:** Remove promo switches for ended events and covered banners

### Truecaller · 26.48.7

- **Truecaller - Added:** Floating navigation bar — Turns the bottom bar into a floating glass bar
- **Truecaller - Added:** Hide inbox categories — Hides the Categories section on the Messages tab
- **Truecaller - Improved:** Block first-party analytics and hide more promos and nudges
- **Truecaller - Fixed:** Stop false "Age verification failed" at sign-up

### Compatibility updates
- **BeSoccer:** `6.7.1` → `6.8.0`
- **BlueMail:** `2.2.454` → `2.2.456`
- **DRTV:** `4.40.5` → `4.40.6`
- **Listonic:** `9.26.1` → `9.27.0`
- **RTÉ News:** `10.0.2` → `10.0.5`

### Download and verify

[patches-3.4.0-dev.12.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.12/patches-3.4.0-dev.12.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.12/SHA256SUMS.txt) · [All changes since v3.4.0-dev.11](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.4.0-dev.11...v3.4.0-dev.12)

Build provenance: `gh attestation verify patches-3.4.0-dev.12.mpp -R heval99/Heval-Morphe-Patches`

## 3.4.0-dev.11 (2026-12-14)

> Pre-release on the dev channel. Changes since v3.4.0-dev.10. Stable users get these changes with the next stable release.

In this release: 2 new patches for existing apps, 2 apps with patch changes, 10 compatibility updates.

### AdGuard (Android TV) · 4.16.2

- **AdGuard (Android TV) - Added:** Disable update check — Stops the app from updating itself to the unpatched version

### Brave Browser · 1.101.63

- **Brave Browser - Added:** Keep toolbar visible — Stops the toolbars from hiding while you scroll

### Compatibility updates
- **433:** `2.3.646` → `2.3.674`
- **Bluetooth Scanner:** `1.9.4` → `1.9.5`
- **CREX:** `26.12.02` → `26.12.04`
- **Eyecon:** `4.2026.12.10.0946` → `4.2026.12.10.1545`
- **FairEmail:** `1.2343` → `1.2344`
- **Mango Launcher:** `1.74` → `1.75`
- **NotiAlarm:** `1.3.46` → `1.3.51`
- **Structured:** `4.1.0` → `4.1.1`
- **The Guardian:** `6.243.23599` → `6.244.23684`
- **TV 2 Nyheder:** `2026.12-10190:RELEASE` → `2026.12.1-10191:RELEASE`

### Download and verify

[patches-3.4.0-dev.11.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.11/patches-3.4.0-dev.11.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.11/SHA256SUMS.txt) · [All changes since v3.4.0-dev.10](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.4.0-dev.10...v3.4.0-dev.11)

Build provenance: `gh attestation verify patches-3.4.0-dev.11.mpp -R heval99/Heval-Morphe-Patches`

## 3.4.0-dev.10 (2026-12-13)

> Pre-release on the dev channel. Changes since v3.4.0-dev.9. Stable users get these changes with the next stable release.

### Compatibility updates
- **Eurosport:** `8.35.0` → `8.36.0`
- **Fishing Points:** `4.8.2` → `4.8.3`
- **Librera:** `10.2.23` → `10.2.39`

### Download and verify

[patches-3.4.0-dev.10.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.10/patches-3.4.0-dev.10.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.10/SHA256SUMS.txt) · [All changes since v3.4.0-dev.9](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.4.0-dev.9...v3.4.0-dev.10)

Build provenance: `gh attestation verify patches-3.4.0-dev.10.mpp -R heval99/Heval-Morphe-Patches`

## 3.4.0-dev.9 (2026-12-13)

> Pre-release on the dev channel. Changes since v3.4.0-dev.8. Stable users get these changes with the next stable release.

### Shazam · 17.3.0-261203

- **Shazam - Fixed:** Mention sign-in in the Spoof signature description

### Compatibility updates
- **Brave Browser:** `1.100.62` → `1.101.63`

### Download and verify

[patches-3.4.0-dev.9.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.9/patches-3.4.0-dev.9.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.9/SHA256SUMS.txt) · [All changes since v3.4.0-dev.8](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.4.0-dev.8...v3.4.0-dev.9)

Build provenance: `gh attestation verify patches-3.4.0-dev.9.mpp -R heval99/Heval-Morphe-Patches`

## 3.4.0-dev.8 (2026-12-13)

> Pre-release on the dev channel. Changes since v3.4.0-dev.7. Stable users get these changes with the next stable release.

### Flashscore · 26.12.1

- **Flashscore - Added:** Colour-blind palette — Recolours ratings and good or bad marks so they are easier to tell apart with colour blindness
- **Flashscore - Added:** Default match tab — Adds a setting to open matches on the tab you choose

### FotMob · 245.18750.20261204

- **FotMob - Added:** Colour-blind palette — Recolours ratings so they are easier to tell apart with colour blindness

### Sofascore · 26.11.30

- **Sofascore - Added:** Colour-blind palette — Recolours ratings and good or bad marks so they are easier to tell apart with colour blindness
- **Sofascore - Added:** Default match tab — Adds a setting to open match pages on the tab you choose

### Download and verify

[patches-3.4.0-dev.8.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.8/patches-3.4.0-dev.8.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.8/SHA256SUMS.txt) · [All changes since v3.4.0-dev.7](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.4.0-dev.7...v3.4.0-dev.8)

Build provenance: `gh attestation verify patches-3.4.0-dev.8.mpp -R heval99/Heval-Morphe-Patches`

## 3.4.0-dev.7 (2026-12-12)

> Pre-release on the dev channel. Changes since v3.4.0-dev.6. Stable users get these changes with the next stable release.

### Firefox Focus · 162.0

- **Firefox Focus - Fixed:** Restore Add-on support on 162.0 ([#241](https://github.com/heval99/Heval-Morphe-Patches/issues/241))

### Truecaller · 26.48.7

- **Truecaller - Fixed:** Gate every after-call launch, hide tabs tooltip, drop saved-contact name switch
- **Truecaller - Removed:** Show Truecaller name for saved contacts

### Download and verify

[patches-3.4.0-dev.7.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.7/patches-3.4.0-dev.7.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.7/SHA256SUMS.txt) · [All changes since v3.4.0-dev.6](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.4.0-dev.6...v3.4.0-dev.7)

Build provenance: `gh attestation verify patches-3.4.0-dev.7.mpp -R heval99/Heval-Morphe-Patches`

## 3.4.0-dev.6 (2026-12-11)

> Pre-release on the dev channel. Changes since v3.4.0-dev.5. Stable users get these changes with the next stable release.

In this release: 4 apps with patch changes, 23 compatibility updates.

### AdGuard (Android TV) · 4.16.2

**Compatibility:** `4.16.1` → `4.16.2`

- **AdGuard (Android TV) - Improved:** Update to 4.16.2 for phone and TV

### Samsung Keyboard · 5.9.50.48

**Compatibility:** `5.9.40.75` → `5.9.50.48`

- **Samsung Keyboard - Improved:** Update to 5.9.50.48

### Truecaller · 26.48.7

**Compatibility:** `26.47.6` → `26.48.7`

- **Truecaller - Improved:** Update to 26.48.7

### TV Smarters Player Expert · 11.9.0

**Compatibility:** `11.6.3` → `11.9.0`

- **TV Smarters Player Expert - Improved:** Update to 11.9.0

### Compatibility updates
- **365Scores:** `15.0.3` → `15.0.4`
- **BLE Scanner:** `4.8` → `4.9`
- **BlueMail:** `2.2.450` → `2.2.454`
- **Brevent:** `4.2.31.1` → `4.2.32.1`
- **CREX:** `26.12.01` → `26.12.02`
- **Easy Homescreen:** `1.10.35` → `1.10.36`
- **Eyecon:** `4.2026.11.30.1453` → `4.2026.12.10.0946`
- **Firefox:** `161.0.1` → `162.0`
- **Firefox Focus:** `161.0` → `162.0`
- **FotMob:** `243.18582.20261126` → `245.18750.20261204`
- **Futbin:** `27.18` → `27.19`
- **GPS Map Camera Editor:** `1.0.34` → `1.0.35`
- **Listonic:** `9.26.0` → `9.26.1`
- **Livescore:** `10.5.1` → `10.6`
- **Monefy:** `1.23.6` → `1.23.7`
- **MyFitnessPal:** `26.47.0` → `26.49.0`
- **NotiAlarm:** `1.3.44` → `1.3.46`
- **Shazam:** `17.2.0-261126` → `17.3.0-261203`
- **Sofascore:** `26.11.23` → `26.11.30`
- **Via:** `7.5.0` → `7.6.1`
- **Viaplay:** `26.47.0` → `26.49.0`
- **Yahoo Sports:** `12.29.0` → `12.30.0`
- **YouSee Play:** `13.12.0 (build 22025)` → `13.13.0 (build 22073)`

### Other changes
- **Improved:** Update Firefox Focus, Via and Firefox to latest verified versions
- **Improved:** Update FotMob, 365Scores, Sofascore, Livescore, Futbin, Yahoo Sports and CREX
- **Improved:** Update Monefy, Easy Homescreen, BLE Scanner, NotiAlarm, Listonic, GPS Map Camera Editor, Eyecon, Brevent, BlueMail, MyFitnessPal, Shazam, Viaplay and YouSee

### Download and verify

[patches-3.4.0-dev.6.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.6/patches-3.4.0-dev.6.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.6/SHA256SUMS.txt) · [All changes since v3.4.0-dev.5](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.4.0-dev.5...v3.4.0-dev.6)

Build provenance: `gh attestation verify patches-3.4.0-dev.6.mpp -R heval99/Heval-Morphe-Patches`

## 3.4.0-dev.5 (2026-12-08)

> Pre-release on the dev channel. Changes since v3.4.0-dev.4. Stable users get these changes with the next stable release.

### Sofascore · 26.11.23

- **Sofascore - Added:** Hide Ticket Tracker — Hides the Ticket Tracker page from Favorites
- **Sofascore - Added:** Use custom font — Replaces Sofascore's font resources with a TTF or OTF file you choose
- **Sofascore - Improved:** Theme the favourites widget with Material You
- **Sofascore - Improved:** Add opt-in custom font

### Truecaller · 26.47.6

- **Truecaller - Added:** Show Truecaller name for saved contacts — Shows the Truecaller name alongside your saved contact's name on the call screen

### Download and verify

[patches-3.4.0-dev.5.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.5/patches-3.4.0-dev.5.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.5/SHA256SUMS.txt) · [All changes since v3.4.0-dev.4](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.4.0-dev.4...v3.4.0-dev.5)

Build provenance: `gh attestation verify patches-3.4.0-dev.5.mpp -R heval99/Heval-Morphe-Patches`

## 3.4.0-dev.4 (2026-12-07)

> Pre-release on the dev channel. Changes since v3.4.0-dev.3. Stable users get these changes with the next stable release.

In this release: 1 new patch for an existing app, 1 app with patch changes, 22 compatibility updates.

### Automatic Tag Editor · 2.4.8

**Compatibility:** `2.4.7` → `2.4.8`

- **Automatic Tag Editor - Added:** Disable signature check — Stops the "not an original version" launch block

### Compatibility updates
- **BlueMail:** `2.2.448` → `2.2.450`
- **BoxBox:** `5.4.19` → `5.4.21`
- **Brave Browser:** `1.100.59` → `1.100.62`
- **CamScanner:** `7.29.6.2611250000` → `7.30.5.2611260000`
- **CREX:** `26.11.08` → `26.12.01`
- **EasyNotes:** `1.3.66.1117` → `1.3.67.1118`
- **Futbin:** `27.17` → `27.18`
- **Hyperion Launcher:** `2.2.19` → `2.2.20`
- **L'Équipe:** `10.72.0` → `10.73.0`
- **Listonic:** `9.25.2` → `9.26.0`
- **Monefy:** `1.23.4` → `1.23.6`
- **My Talking Tom 2:** `26.6.0.30070` → `26.6.1.30742`
- **OneFootball:** `15.152.0` → `15.153.1`
- **Simple Radio:** `6.3.1` → `6.3.2`
- **Smart Launcher:** `6.6 build 029` → `6.6 build 030`
- **Structured:** `4.1.0 (build 41040)` → `4.1.0 (build 41041)`
- **Taskito:** `26.11.2` → `26.12.2`
- **Transfermarkt:** `4.4.0` → `4.4.1`
- **Truecaller:** `26.46.7` → `26.47.6`
- **TV 2 Nyheder:** `2026.11-10189:RELEASE` → `2026.12-10190:RELEASE`
- **Wink:** `3.21.5` → `3.22.5`
- **Yara Kids:** `44` → `47`

### Other changes
- **Improved:** Update 20 apps to their latest verified versions
- **Improved:** Update Brave, Truecaller and Taskito to latest verified versions

### Download and verify

[patches-3.4.0-dev.4.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.4/patches-3.4.0-dev.4.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.4/SHA256SUMS.txt) · [All changes since v3.4.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.4.0-dev.3...v3.4.0-dev.4)

Build provenance: `gh attestation verify patches-3.4.0-dev.4.mpp -R heval99/Heval-Morphe-Patches`

## 3.4.0-dev.3 (2026-12-07)

> Pre-release on the dev channel. Changes since v3.4.0-dev.2. Stable users get these changes with the next stable release.

### Firefox Focus · 161.0

- **Firefox Focus - Improved:** Add Cookie-Editor to add-on support

### Download and verify

[patches-3.4.0-dev.3.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.3/patches-3.4.0-dev.3.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.3/SHA256SUMS.txt) · [All changes since v3.4.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.4.0-dev.2...v3.4.0-dev.3)

Build provenance: `gh attestation verify patches-3.4.0-dev.3.mpp -R heval99/Heval-Morphe-Patches`

## 3.4.0-dev.2 (2026-12-07)

> Pre-release on the dev channel. Changes since v3.4.0-dev.1. Stable users get these changes with the next stable release.

### Shazam · 17.2.0-261126

- **Shazam - Added:** Hide promotions — Hides the Apple Music and Apple Music Classical offers

### Download and verify

[patches-3.4.0-dev.2.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.2/patches-3.4.0-dev.2.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.2/SHA256SUMS.txt) · [All changes since v3.4.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.4.0-dev.1...v3.4.0-dev.2)

Build provenance: `gh attestation verify patches-3.4.0-dev.2.mpp -R heval99/Heval-Morphe-Patches`

## 3.4.0-dev.1 (2026-12-06)

> Pre-release on the dev channel. Changes since v3.3.0. Stable users get these changes with the next stable release.

### AdGuard (Android TV) · 4.16.1

**Compatibility:** `4.16.1 (build 42421001)` → `4.16.1 (build 42421002)`

- **AdGuard (Android TV) - Improved:** Support the Android TV build of 4.16.1

### Sofascore · 26.11.23

- **Sofascore - Improved:** Add a tinted Material You dark style

### Shared patches
- **Fixed:** Open Patch settings on Root Mount installs

### Download and verify

[patches-3.4.0-dev.1.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.1/patches-3.4.0-dev.1.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.4.0-dev.1/SHA256SUMS.txt) · [All changes since v3.3.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.3.0...v3.4.0-dev.1)

Build provenance: `gh attestation verify patches-3.4.0-dev.1.mpp -R heval99/Heval-Morphe-Patches`

## 3.3.0 (2026-12-04)

In this release: 10 new apps, 59 new patches for existing apps, 24 apps with patch changes, 27 compatibility updates, 1 removed app, 2 removed patches.

### Highlights
- Beeper patches are removed for now because they no longer work; we will look for a fix and bring them back if we can

### New apps
- **AdGuard:** `4.16.1` · Enable Premium
- **Automatic Tag Editor:** `2.4.7` · Disable ads, Disable nags, Disable telemetry, Enable Premium
- **CamScanner:** `7.29.6.2611250000` · Disable ads, Disable telemetry, Enable Premium, Fix cloud sync, GmsCore support, Hide piracy warning, Remove PDF watermark
- **Eyecon:** `4.2026.11.30.1453` · AMOLED black, Disable ads, Disable contact upload, Disable nags, Disable telemetry, Disable update prompts, Enable Premium, Hide AI chat button, Hide ID+ tab, Hide Premium tab, Hide SMS tab, Hide Spam tab
- **Flat Equalizer:** `6.3.5.8` · Disable ads, Disable telemetry, Enable Premium
- **Listonic:** `9.25.2` · Disable ads, Disable telemetry
- **My Talking Tom:** `26.5.4.9664` · Disable ads, Free purchases, Freeze pet meters
- **My Talking Tom 2:** `26.6.0.30070` · Disable ads
- **Wink:** `3.21.5` · Disable ads
- **Yara Kids:** `44` · Disable ads, Disable telemetry, Enable Premium

### Add Music · 9.8

**Compatibility:** `9.6` → `9.8`

- **Add Music - Added:** Disable ads — Removes ads
- **Add Music - Added:** Disable telemetry — Turns off analytics and crash reporting

### BlueMail · 2.2.448

**Compatibility:** `2.2.436` → `2.2.448`

- **BlueMail - Added:** Disable telemetry — Turns off analytics and crash reporting

### Brave Browser · 1.100.59

**Compatibility:** `1.100.58` → `1.100.59`

- **Brave Browser - Added:** AMOLED black theme — Turns the dark theme's grey backgrounds pure black
- **Brave Browser - Added:** Block motion sensors — Stops websites from reading the motion and orientation sensors
- **Brave Browser - Added:** Bookmark speed dial — Shows your mobile bookmarks as a grid of tiles on the new tab page
- **Brave Browser - Added:** Force copy and paste — Lets you select, copy and paste text on pages that block it
- **Brave Browser - Added:** Force max refresh rate — Runs Brave at your screen's highest refresh rate
- **Brave Browser - Added:** Force picture-in-picture — Allows picture-in-picture on videos that disable it
- **Brave Browser - Added:** Preserve last active tab — Keeps your last open tab on start instead of opening a new tab page after a break
- **Brave Browser - Added:** Stop background sync wakeups — Stops websites from waking Brave to sync in the background, so offline sync waits until you open them
- **Brave Browser - Added:** Stop promo notifications — Stops Brave's reminder notifications and the notification opt-in prompt
- **Brave Browser - Added:** Strip menu and settings bloat — Hides Wallet, Leo, News and VPN from the menu and settings, and Rewards from the menu
- **Brave Browser - Added:** Strip tracking parameters — Removes tracking parameters from links you copy or share
- **Brave Browser - Added:** Turn off Brave News — Removes the Brave News feed from the new tab page
- **Brave Browser - Added:** Userscripts — Adds a userscript manager to the Brave menu that runs scripts on the pages you visit
- **Brave Browser - Improved:** Add five opt-in privacy and tab patches
- **Brave Browser - Improved:** Add six opt-in link, page, display and menu patches

### DRTV · 4.40.5

**Compatibility:** `4.40.4` → `4.40.5`

- **DRTV - Added:** Disable ads — Removes the promo banners on the front and sports pages

### Firefox Focus · 161.0

**Compatibility:** `160.0.1` → `161.0`

- **Firefox Focus - Fixed:** Collect classes before mutating in Disable telemetry

### FishBuddy · 11.0.158

**Compatibility:** `11.0.137` → `11.0.158`

- **FishBuddy - Added:** Disable telemetry — Disables analytics, session recording and crash reporting

### Fishing Points · 4.8.2

- **Fishing Points - Added:** GmsCore support — Makes Google sign-in and Google services work. Requires MicroG RE. Needed to show the map
- **Fishing Points - Added:** Spoof signature — Fixes place search and other Google services in the patched app

### Flashscore · 26.12.1

**Compatibility:** `26.11.6` → `26.12.1`

- **Flashscore - Added:** Enable Premium — Makes the app treat you as a Flashscore Plus subscriber
- **Flashscore - Fixed:** Make Spoiler-free mode and Hide competitions work on All Games and LIVE
- **Flashscore - Changed:** Block marketing notifications is now on by default
- **Flashscore - Changed:** Hide match polls is now off by default

### FotMob · 243.18582.20261126

**Compatibility:** `242.18410.20261117` → `243.18582.20261126`

- **FotMob - Added:** Accent colours — Recolours the app's accent with your club's colours or a colour you choose
- **FotMob - Added:** Disable live match notification — Turns off the ongoing live match notification
- **FotMob - Added:** Disable update prompts — Stops FotMob from asking you to update the app
- **FotMob - Added:** Hide cookie banners — Hides cookie banners on news articles opened in the app
- **FotMob - Added:** Hide main tabs — Adds switches to hide tabs from the bottom bar
- **FotMob - Added:** Hide match tabs — Adds switches to hide tabs on the match page
- **FotMob - Added:** Hide notification permission prompt — Stops the app asking for notification permission
- **FotMob - Added:** Hide onboarding sheets — Hides the welcome, onboarding and offer pop-ups
- **FotMob - Added:** Hide promo cards — Hides the promotional cards FotMob shows in its lists
- **FotMob - Added:** Hide social and advertising rows — Hides the social media and advertising rows on FotMob's Settings screen
- **FotMob - Added:** Keep screen on in matches — Keeps the screen on while a match page is open
- **FotMob - Added:** Open articles in browser — Opens news articles from other sites in your browser instead of inside the app
- **FotMob - Added:** Start on Following — Opens FotMob on the Following tab
- **FotMob - Improved:** Add a Push via Google Play services option to GmsCore support
- **FotMob - Improved:** Add update prompt, promo card, settings row, live notification and article browser patches
- **FotMob - Improved:** Hide scores in the Facts tab, team widget and league bracket

### Mango Launcher · 1.74

**Compatibility:** `1.70` → `1.74`

- **Mango Launcher - Added:** Disable telemetry — Turns off analytics and crash reporting

### Monefy · 1.23.4

**Compatibility:** `1.23.0` → `1.23.4`

- **Monefy - Added:** Disable telemetry — Turns off analytics and crash reporting

### MyFitnessPal · 26.47.0

**Compatibility:** `26.46.0` → `26.47.0`

- **MyFitnessPal - Added:** Disable ads — Removes ads
- **MyFitnessPal - Added:** Disable telemetry — Turns off analytics, crash reporting and attribution
- **MyFitnessPal - Removed:** Disable Datadog telemetry

### NotiAlarm · 1.3.44

**Compatibility:** `1.3.31` → `1.3.44`

- **NotiAlarm - Added:** Disable ads — Removes ads
- **NotiAlarm - Added:** Disable telemetry — Turns off analytics and crash reporting

### Pocket Color Wheel · 3.27

**Compatibility:** `3.26` → `3.27`

- **Pocket Color Wheel - Added:** Disable telemetry — Turns off analytics

### Politiken · 4.1.5

- **Politiken - Fixed:** Use interface dispatch for WebResourceRequest.getUrl in the WebView ad blocker

### RTÉ News · 10.0.2

- **RTÉ News - Fixed:** Use interface dispatch for WebResourceRequest.getUrl in the WebView ad blocker

### Samsung Keyboard · 5.9.40.75

- **Samsung Keyboard - Fixed:** Keep clipboard and dialogs working with only Change package name on
- **Samsung Keyboard - Fixed:** Fill the renamed keyboard's clipboard history on One UI ([#199](https://github.com/heval99/Heval-Morphe-Patches/issues/199))
- **Samsung Keyboard - Changed:** Always use GIPHY and Stop remote updates are now off by default

### Shazam · 17.2.0-261126

**Compatibility:** `16.68.0-261112` → `17.2.0-261126`

- **Shazam - Improved:** Add a Spotify package option to Open in Morphe YouTube apps
- **Shazam - Fixed:** Match the Spotify login redirect exactly instead of by string prefix
- **Shazam - Fixed:** Accept a package repeated on several lines in the package options

### SmartWOD Timer · 1.48.3

**Compatibility:** `1.47.1` → `1.48.3`

- **SmartWOD Timer - Added:** Disable telemetry — Turns off analytics and crash reporting
- **SmartWOD Timer - Removed:** Enable Premium

### Sofascore · 26.11.23

**Compatibility:** `26.11.09` → `26.11.23`

- **Sofascore - Added:** 24-hour time — Shows match times on a 24-hour clock whatever your phone is set to
- **Sofascore - Added:** Accent colours — Recolours the app's accent with your club's colours, Material You or a colour you choose
- **Sofascore - Added:** Date order — Adds a setting to show dates in the order you choose
- **Sofascore - Added:** Glass navigation bar — Makes the bottom bar slightly see-through in dark mode
- **Sofascore - Added:** Hide gambling warning pop-up — Skips the responsible-gambling pop-up (Spain) when you open a match with odds
- **Sofascore - Added:** Hide predictions and challenges — Hides fan predictions, Pick'em and the weekly challenge reminders
- **Sofascore - Added:** Hide TV channels — Hides where to watch a match and the TV schedule link
- **Sofascore - Added:** Material You backgrounds — Tints the backgrounds with your wallpaper colours on Android 12+
- **Sofascore - Added:** Open links in browser — Opens links in your default browser instead of the in-app browser
- **Sofascore - Added:** Skip tips — Skips the one-time tips that point out features
- **Sofascore - Added:** Start sport — Adds a setting to start the app on the sport you choose
- **Sofascore - Improved:** Spoiler-free mode hides the tabs, incidents and search score of a marked match
- **Sofascore - Improved:** Hide a competition or country from its own page
- **Sofascore - Improved:** Add promo alert blocking, TV and prediction hiding, tip skipping and more promo switches
- **Sofascore - Improved:** Add Open links in browser and 24-hour time, hide more modules in Spoiler-free mode
- **Sofascore - Fixed:** Stop QuickHide and SpoilerFree from leaking league activities
- **Sofascore - Changed:** Spoof signature is now on by default

### Structured · 4.1.0

**Compatibility:** `3.9.6` → `4.1.0`

- **Structured - Added:** Disable telemetry — Turns off analytics and crash reporting

### Truecaller · 26.46.7

**Compatibility:** `26.45.5` → `26.46.7`

- **Truecaller - Added:** Hide subscription offers — Hides the plan purchase buttons in Premium settings
- **Truecaller - Improved:** Hide the default caller ID banner and the Verified Business announcement
- **Truecaller - Improved:** Hide after-call for missed calls from contacts and the call log promo cards
- **Truecaller - Fixed:** Hide the full-screen after-call for saved contacts too
- **Truecaller - Fixed:** Hide after-call screen for contacts saved in Android contacts too
- **Truecaller - Fixed:** Keep the Google account type in the contact editor under GmsCore support

### WeMuslim · 3.5.5

- **WeMuslim - Added:** Hide Ad-Free button — Hides the Ad-Free button at the top of the Home and Prayer screens
- **WeMuslim - Added:** Hide Me tab extras — Hides the friends, badge and shortcut cards on the Me tab
- **WeMuslim - Added:** Hide Me tab rows — Hides the Me tab's rows, profile header and login prompt, leaving only Settings
- **WeMuslim - Added:** Hide Messages tab — Hides the Messages tab from the bottom bar

### YouCut · 1.730.1226

**Compatibility:** `1.722.1225` → `1.730.1226`

- **YouCut - Fixed:** Accept APKs that also carry 32-bit libraries

### Compatibility updates
- **365Scores:** `15.0.2` → `15.0.3`
- **433:** `2.3.608` → `2.3.646`
- **Allente:** `6.2.1.0` → `6.3.0.0`
- **Aqua Mail:** `2.8.1` → `2.8.2`
- **BBC News:** `2026.10.0` → `2026.11.0`
- **CREX:** `26.11.07` → `26.11.08`
- **Easy Homescreen:** `1.10.33` → `1.10.35`
- **FairEmail:** `1.2341` → `1.2343`
- **Firefox:** `160.0.1` → `161.0.1`
- **Futbin:** `27.15` → `27.17`
- **GPS Map Camera Editor:** `1.0.32` → `1.0.34`
- **Hevy:** `3.2.8` → `3.3.0`
- **Librera:** `10.0.35` → `10.2.23`
- **mail.com:** `9.21.2` → `9.22.1`
- **Minimalist Launcher:** `1.22.10v238` → `2.0.1v242`
- **Niagara Launcher:** `1.16.37` → `1.16.40`
- **OneFootball:** `15.151.0` → `15.152.0`
- **Pro Launcher:** `v2.4.4` → `v2.4.5`
- **Smart Launcher:** `6.6 build 026` → `6.6 build 029`
- **Taskito:** `1.3.4` → `26.11.2`
- **The Guardian:** `6.241.23504` → `6.243.23599`
- **The Wall Street Journal:** `15.13.0.44249` → `15.14.0.44975`
- **Transfermarkt:** `4.3.3` → `4.4.0`
- **TV 2 Play:** `2026.11` → `2026.12`
- **VesselFinder:** `6.7.8` → `6.8.0`
- **Via:** `7.4.1` → `7.5.0`
- **Viaplay:** `26.45.0` → `26.47.0`

### Shared patches
- **Fixed:** Rename permission groups and trees when a clone changes the package
- **Fixed:** Rename a bare-package provider authority and fail on resource authorities in clones
- **Fixed:** Keep the Calm restore point safe and keep cached icons offline
- **Fixed:** Rename every provider authority in the clone package ([#179](https://github.com/heval99/Heval-Morphe-Patches/issues/179))

### Removed apps
- Beeper

### Other changes
- **Fixed:** Say when Spoof signature gets an already patched APK
- **Fixed:** Review Patch settings defaults for Flashscore and Truecaller
- **Fixed:** First audit batch (issue template links, notes, unlock wording, test key)
- **Fixed:** Log spoiler-check failures and fail closed for already-marked matches
- **Fixed:** Updated Monefy to version 1.23.2 and NotiAlarm to version 1.3.40
- **Fixed:** Updated Smart Launcher to version 6.6 build 029

### Internal improvements
- **Fixed:** Verify the exact stable asset, guard manual workflows, keep version-only notes

### Credits
- MonkeyScript userscript manager from Alastor-Kaneki/Morphe-Patches (GPL-3.0-or-later; parts adapted from violentmonkey/violentmonkey, MIT)

### Download and verify

[patches-3.3.0.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0/patches-3.3.0.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0/SHA256SUMS.txt) · [All changes since v3.2.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.2.0...v3.3.0)

Build provenance: `gh attestation verify patches-3.3.0.mpp -R heval99/Heval-Morphe-Patches`

## 3.3.0-dev.11 (2026-12-04)

> Pre-release on the dev channel. Changes since v3.3.0-dev.10. Stable users get these changes with the next stable release.

### New apps
- **Yara Kids:** `44` · Disable ads, Disable telemetry, Enable Premium

### CamScanner · 7.29.6.2611250000

- **CamScanner - Fixed:** Stop the launch crash from Disable telemetry

### Download and verify

[patches-3.3.0-dev.11.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.11/patches-3.3.0-dev.11.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.11/SHA256SUMS.txt) · [All changes since v3.3.0-dev.10](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.3.0-dev.10...v3.3.0-dev.11)

Build provenance: `gh attestation verify patches-3.3.0-dev.11.mpp -R heval99/Heval-Morphe-Patches`

## 3.3.0-dev.10 (2026-12-04)

> Pre-release on the dev channel. Changes since v3.3.0-dev.9. Stable users get these changes with the next stable release.

### Add Music · 9.8

- **Add Music - Added:** Disable ads — Removes ads

### MyFitnessPal · 26.47.0

- **MyFitnessPal - Added:** Disable ads — Removes ads

### Download and verify

[patches-3.3.0-dev.10.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.10/patches-3.3.0-dev.10.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.10/SHA256SUMS.txt) · [All changes since v3.3.0-dev.9](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.3.0-dev.9...v3.3.0-dev.10)

Build provenance: `gh attestation verify patches-3.3.0-dev.10.mpp -R heval99/Heval-Morphe-Patches`

## 3.3.0-dev.9 (2026-12-03)

> Pre-release on the dev channel. Changes since v3.3.0-dev.8. Stable users get these changes with the next stable release.

In this release: 18 new patches for existing apps, 16 apps with patch changes, 8 compatibility updates, 2 removed patches.

### Add Music · 9.8

**Compatibility:** `9.7` → `9.8`

- **Add Music - Added:** Disable telemetry — Turns off analytics and crash reporting

### BlueMail · 2.2.448

**Compatibility:** `2.2.440` → `2.2.448`

- **BlueMail - Added:** Disable telemetry — Turns off analytics and crash reporting

### CamScanner · 7.29.6.2611250000

- **CamScanner - Added:** Fix cloud sync — Lets the file list sync in a re-signed app

### DRTV · 4.40.5

**Compatibility:** `4.40.4` → `4.40.5`

- **DRTV - Added:** Disable ads — Removes the promo banners on the front and sports pages

### Eyecon · 4.2026.11.30.1453

**Compatibility:** `4.2026.11.25.2040` → `4.2026.11.30.1453`

- **Eyecon - Added:** Hide Premium tab — Hides the Premium tab in the bottom bar

### FishBuddy · 11.0.158

**Compatibility:** `11.0.156` → `11.0.158`

- **FishBuddy - Added:** Disable telemetry — Disables analytics, session recording and crash reporting

### Fishing Points · 4.8.2

- **Fishing Points - Added:** GmsCore support — Makes Google sign-in and Google services work. Requires MicroG RE. Needed to show the map
- **Fishing Points - Added:** Spoof signature — Fixes place search and other Google services in the patched app

### Flashscore · 26.12.1

**Compatibility:** `26.11.6` → `26.12.1`

- **Flashscore - Added:** Enable Premium — Makes the app treat you as a Flashscore Plus subscriber
- **Flashscore - Fixed:** Make Spoiler-free mode and Hide competitions work on All Games and LIVE

### Mango Launcher · 1.74

**Compatibility:** `1.72` → `1.74`

- **Mango Launcher - Added:** Disable telemetry — Turns off analytics and crash reporting

### Monefy · 1.23.4

**Compatibility:** `1.23.2` → `1.23.4`

- **Monefy - Added:** Disable telemetry — Turns off analytics and crash reporting

### MyFitnessPal · 26.47.0

**Compatibility:** `26.46.0` → `26.47.0`

- **MyFitnessPal - Added:** Disable telemetry — Turns off analytics, crash reporting and attribution
- **MyFitnessPal - Removed:** Disable Datadog telemetry

### NotiAlarm · 1.3.44

**Compatibility:** `1.3.40` → `1.3.44`

- **NotiAlarm - Added:** Disable ads — Removes ads
- **NotiAlarm - Added:** Disable telemetry — Turns off analytics and crash reporting

### Pocket Color Wheel · 3.27

**Compatibility:** `3.26` → `3.27`

- **Pocket Color Wheel - Added:** Disable telemetry — Turns off analytics

### SmartWOD Timer · 1.48.3

**Compatibility:** `1.47.1` → `1.48.3`

- **SmartWOD Timer - Added:** Disable telemetry — Turns off analytics and crash reporting
- **SmartWOD Timer - Removed:** Enable Premium

### Sofascore · 26.11.23

- **Sofascore - Added:** Material You backgrounds — Tints the backgrounds with your wallpaper colours on Android 12+

### Structured · 4.1.0

**Compatibility:** `3.9.6` → `4.1.0`

- **Structured - Added:** Disable telemetry — Turns off analytics and crash reporting

### Compatibility updates
- **FairEmail:** `1.2342` → `1.2343`
- **Firefox:** `161.0` → `161.0.1`
- **Librera:** `10.1.18` → `10.2.23`
- **mail.com:** `9.21.2` → `9.22.1`
- **Niagara Launcher:** `1.16.39` → `1.16.40`
- **Shazam:** `17.0.3-261124` → `17.2.0-261126`
- **The Guardian:** `6.242.23548` → `6.243.23599`
- **The Wall Street Journal:** `15.13.0.44249` → `15.14.0.44975`

### Download and verify

[patches-3.3.0-dev.9.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.9/patches-3.3.0-dev.9.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.9/SHA256SUMS.txt) · [All changes since v3.3.0-dev.8](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.3.0-dev.8...v3.3.0-dev.9)

Build provenance: `gh attestation verify patches-3.3.0-dev.9.mpp -R heval99/Heval-Morphe-Patches`

## 3.3.0-dev.8 (2026-12-02)

> Pre-release on the dev channel. Changes since v3.3.0-dev.7. Stable users get these changes with the next stable release.

### Eyecon · 4.2026.11.25.2040

- **Eyecon - Added:** AMOLED black — Makes the dark theme pure black on OLED screens
- **Eyecon - Added:** Disable contact upload — Stops the app from uploading your contact list to Eyecon's servers
- **Eyecon - Added:** Disable update prompts — Stops Eyecon from asking you to update the app
- **Eyecon - Added:** Hide AI chat button — Hides the AI chat button on the main screen
- **Eyecon - Added:** Hide ID+ tab — Hides the ID+ tab in the bottom bar
- **Eyecon - Added:** Hide SMS tab — Hides the SMS tab in the bottom bar
- **Eyecon - Added:** Hide Spam tab — Hides the Spam tab in the bottom bar

### FotMob · 243.18582.20261126

**Compatibility:** `242.18410.20261117` → `243.18582.20261126`

- **FotMob - Added:** Accent colours — Recolours the app's accent with your club's colours or a colour you choose
- **FotMob - Added:** Hide main tabs — Adds switches to hide tabs from the bottom bar
- **FotMob - Added:** Hide match tabs — Adds switches to hide tabs on the match page
- **FotMob - Added:** Hide notification permission prompt — Stops the app asking for notification permission
- **FotMob - Added:** Hide onboarding sheets — Hides the welcome, onboarding and offer pop-ups
- **FotMob - Added:** Keep screen on in matches — Keeps the screen on while a match page is open
- **FotMob - Added:** Start on Following — Opens FotMob on the Following tab
- **FotMob - Improved:** Hide scores in the Facts tab, team widget and league bracket

### My Talking Tom · 26.5.4.9664

- **My Talking Tom - Fixed:** Updated My Talking Tom 2 to version 26.6.0.30070

### My Talking Tom 2 · 26.6.0.30070

**Compatibility:** `26.5.2.29411` → `26.6.0.30070`

- **My Talking Tom 2 - Fixed:** Updated My Talking Tom 2 to version 26.6.0.30070

### Sofascore · 26.11.23

**Compatibility:** `26.11.16` → `26.11.23`

- **Sofascore - Added:** 24-hour time — Shows match times on a 24-hour clock whatever your phone is set to
- **Sofascore - Added:** Accent colours — Recolours the app's accent with your club's colours, Material You or a colour you choose
- **Sofascore - Added:** Date order — Adds a setting to show dates in the order you choose
- **Sofascore - Added:** Open links in browser — Opens links in your default browser instead of the in-app browser
- **Sofascore - Added:** Start sport — Adds a setting to start the app on the sport you choose
- **Sofascore - Improved:** Add Open links in browser and 24-hour time, hide more modules in Spoiler-free mode

### Compatibility updates
- **Niagara Launcher:** `1.16.37` → `1.16.39`

### Download and verify

[patches-3.3.0-dev.8.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.8/patches-3.3.0-dev.8.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.8/SHA256SUMS.txt) · [All changes since v3.3.0-dev.7](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.3.0-dev.7...v3.3.0-dev.8)

Build provenance: `gh attestation verify patches-3.3.0-dev.8.mpp -R heval99/Heval-Morphe-Patches`

## 3.3.0-dev.7 (2026-12-01)

> Pre-release on the dev channel. Changes since v3.3.0-dev.6. Stable users get these changes with the next stable release.

### Brave Browser · 1.100.59

- **Brave Browser - Fixed:** Keep the Most Visited card off the Bookmark speed dial grid ([#201](https://github.com/heval99/Heval-Morphe-Patches/issues/201))
- **Brave Browser - Fixed:** Keep the Bookmark speed dial when Show top sites is off ([#201](https://github.com/heval99/Heval-Morphe-Patches/issues/201))

### Samsung Keyboard · 5.9.40.75

- **Samsung Keyboard - Fixed:** Fill the renamed keyboard's clipboard history on One UI ([#199](https://github.com/heval99/Heval-Morphe-Patches/issues/199))

### Download and verify

[patches-3.3.0-dev.7.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.7/patches-3.3.0-dev.7.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.7/SHA256SUMS.txt) · [All changes since v3.3.0-dev.6](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.3.0-dev.6...v3.3.0-dev.7)

Build provenance: `gh attestation verify patches-3.3.0-dev.7.mpp -R heval99/Heval-Morphe-Patches`

## 3.3.0-dev.6 (2026-11-30)

> Pre-release on the dev channel. Changes since v3.3.0-dev.5. Stable users get these changes with the next stable release.

In this release: 3 new apps, 13 new patches for existing apps, 6 apps with patch changes, 8 compatibility updates.

### New apps
- **Automatic Tag Editor:** `2.4.7` · Disable ads, Disable nags, Disable telemetry, Enable Premium
- **Eyecon:** `4.2026.11.25.2040` · Disable ads, Disable nags, Disable telemetry, Enable Premium
- **Flat Equalizer:** `6.3.5.8` · Disable ads, Disable telemetry, Enable Premium

### Brave Browser · 1.100.59

- **Brave Browser - Added:** Bookmark speed dial — Shows your mobile bookmarks as a grid of tiles on the new tab page

### CamScanner · 7.29.6.2611250000

- **CamScanner - Added:** GmsCore support — Makes Google sign-in and Google services work. Requires MicroG RE
- **CamScanner - Improved:** Add GmsCore support and stop the login-expired prompt

### FotMob · 242.18410.20261117

- **FotMob - Added:** Disable live match notification — Turns off the ongoing live match notification
- **FotMob - Added:** Disable update prompts — Stops FotMob from asking you to update the app
- **FotMob - Added:** Hide cookie banners — Hides cookie banners on news articles opened in the app
- **FotMob - Added:** Hide promo cards — Hides the promotional cards FotMob shows in its lists
- **FotMob - Added:** Hide social and advertising rows — Hides the social media and advertising rows on FotMob's Settings screen
- **FotMob - Added:** Open articles in browser — Opens news articles from other sites in your browser instead of inside the app
- **FotMob - Improved:** Add update prompt, promo card, settings row, live notification and article browser patches

### Shazam · 17.0.3-261124

- **Shazam - Fixed:** Accept a package repeated on several lines in the package options

### Sofascore · 26.11.16

- **Sofascore - Added:** Glass navigation bar — Makes the bottom bar slightly see-through in dark mode
- **Sofascore - Added:** Hide predictions and challenges — Hides fan predictions, Pick'em and the weekly challenge reminders
- **Sofascore - Added:** Hide TV channels — Hides where to watch a match and the TV schedule link
- **Sofascore - Added:** Skip tips — Skips the one-time tips that point out features
- **Sofascore - Improved:** Add promo alert blocking, TV and prediction hiding, tip skipping and more promo switches

### Truecaller · 26.46.7

**Compatibility:** `26.45.5` → `26.46.7`

- **Truecaller - Added:** Hide subscription offers — Hides the plan purchase buttons in Premium settings

### Compatibility updates
- **Allente:** `6.2.1.0` → `6.3.0.0`
- **FishBuddy:** `11.0.153` → `11.0.156`
- **Mango Launcher:** `1.71` → `1.72`
- **Monefy:** `1.23.0` → `1.23.2`
- **NotiAlarm:** `1.3.37` → `1.3.40`
- **Smart Launcher:** `6.6 build 026` → `6.6 build 029`
- **Taskito:** `1.3.4` → `26.11.2`
- **TV 2 Play:** `2026.11` → `2026.12`

### Other changes
- **Fixed:** Updated Monefy to version 1.23.2 and NotiAlarm to version 1.3.40
- **Fixed:** Updated Smart Launcher to version 6.6 build 029

### Download and verify

[patches-3.3.0-dev.6.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.6/patches-3.3.0-dev.6.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.6/SHA256SUMS.txt) · [All changes since v3.3.0-dev.5](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.3.0-dev.5...v3.3.0-dev.6)

Build provenance: `gh attestation verify patches-3.3.0-dev.6.mpp -R heval99/Heval-Morphe-Patches`

## 3.3.0-dev.5 (2026-11-28)

> Pre-release on the dev channel. Changes since v3.3.0-dev.4. Stable users get these changes with the next stable release.

### New apps
- **AdGuard:** `4.16.1` · Enable Premium
- **CamScanner:** `7.29.6.2611250000` · Disable ads, Disable telemetry, Enable Premium, Hide piracy warning, Remove PDF watermark
- **Wink:** `3.21.5` · Disable ads

### Download and verify

[patches-3.3.0-dev.5.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.5/patches-3.3.0-dev.5.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.5/SHA256SUMS.txt) · [All changes since v3.3.0-dev.4](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.3.0-dev.4...v3.3.0-dev.5)

Build provenance: `gh attestation verify patches-3.3.0-dev.5.mpp -R heval99/Heval-Morphe-Patches`

## 3.3.0-dev.4 (2026-11-27)

> Pre-release on the dev channel. Changes since v3.3.0-dev.3. Stable users get these changes with the next stable release.

In this release: 12 new patches for existing apps, 5 apps with patch changes, 13 compatibility updates, 1 removed app.

### Highlights
- Beeper patches are removed for now because they no longer work; we will look for a fix and bring them back if we can

### Brave Browser · 1.100.59

**Compatibility:** `1.100.58` → `1.100.59`

- **Brave Browser - Added:** AMOLED black theme — Turns the dark theme's grey backgrounds pure black
- **Brave Browser - Added:** Block motion sensors — Stops websites from reading the motion and orientation sensors
- **Brave Browser - Added:** Force copy and paste — Lets you select, copy and paste text on pages that block it
- **Brave Browser - Added:** Force max refresh rate — Runs Brave at your screen's highest refresh rate
- **Brave Browser - Added:** Force picture-in-picture — Allows picture-in-picture on videos that disable it
- **Brave Browser - Added:** Preserve last active tab — Keeps your last open tab on start instead of opening a new tab page after a break
- **Brave Browser - Added:** Stop background sync wakeups — Stops websites from waking Brave to sync in the background, so offline sync waits until you open them
- **Brave Browser - Added:** Stop promo notifications — Stops Brave's reminder notifications and the notification opt-in prompt
- **Brave Browser - Added:** Strip menu and settings bloat — Hides Wallet, Leo, News and VPN from the menu and settings, and Rewards from the menu
- **Brave Browser - Added:** Strip tracking parameters — Removes tracking parameters from links you copy or share
- **Brave Browser - Added:** Turn off Brave News — Removes the Brave News feed from the new tab page
- **Brave Browser - Improved:** Add five opt-in privacy and tab patches
- **Brave Browser - Improved:** Add six opt-in link, page, display and menu patches

### FotMob · 242.18410.20261117

- **FotMob - Improved:** Add a Push via Google Play services option to GmsCore support

### Shazam · 17.0.3-261124

**Compatibility:** `16.68.0-261112` → `17.0.3-261124`

- **Shazam - Improved:** Add a Spotify package option to Open in Morphe YouTube apps

### Truecaller · 26.45.5

- **Truecaller - Improved:** Hide after-call for missed calls from contacts and the call log promo cards

### WeMuslim · 3.5.5

- **WeMuslim - Added:** Hide Me tab rows — Hides the Me tab's rows, profile header and login prompt, leaving only Settings

### Compatibility updates
- **365Scores:** `15.0.2` → `15.0.3`
- **Add Music:** `9.6` → `9.7`
- **BBC News:** `2026.10.0` → `2026.11.0`
- **BlueMail:** `2.2.436` → `2.2.440`
- **Easy Homescreen:** `1.10.33` → `1.10.35`
- **FairEmail:** `1.2341` → `1.2342`
- **Firefox Focus:** `160.0.1` → `161.0`
- **Hevy:** `3.2.8` → `3.3.0`
- **Minimalist Launcher:** `1.22.10v238` → `2.0.1v242`
- **NotiAlarm:** `1.3.35` → `1.3.37`
- **Transfermarkt:** `4.3.3` → `4.4.0`
- **Via:** `7.4.1` → `7.5.0`
- **Viaplay:** `26.46.0` → `26.47.0`

### Shared patches
- **Fixed:** Rename every provider authority in the clone package ([#179](https://github.com/heval99/Heval-Morphe-Patches/issues/179))

### Removed apps
- Beeper

### Download and verify

[patches-3.3.0-dev.4.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.4/patches-3.3.0-dev.4.mpp) · [SHA256SUMS.txt](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.4/SHA256SUMS.txt) · [All changes since v3.3.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v3.3.0-dev.3...v3.3.0-dev.4)

Build provenance: `gh attestation verify patches-3.3.0-dev.4.mpp -R heval99/Heval-Morphe-Patches`

## 3.3.0-dev.3 (2026-11-26)

### 🆕 New apps
- **My Talking Tom** `26.5.4.9664` - Disable ads, Free purchases, Freeze pet meters
- **My Talking Tom 2** `26.5.2.29411` - Disable ads

### 📱 Samsung Keyboard `5.9.40.75`
- Fixed: Keep clipboard and dialogs working with only Change package name on

### 📱 Sofascore `26.11.16`
- New: Hide gambling warning pop-up

### 📱 Truecaller `26.45.5`
- Fixed: Hide after-call screen for contacts saved in Android contacts too
- New: Hide the default caller ID banner and the Verified Business announcement
- Fixed: Keep the Google account type in the contact editor under GmsCore support

### 📱 WeMuslim `3.5.5`
- New: Hide Ad-Free button, Hide Me tab extras, Hide Messages tab

### 📱 YouCut `1.730.1226`
- Fixed: Accept APKs that also carry 32-bit libraries

**Download:** [patches-3.3.0-dev.3.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.3/patches-3.3.0-dev.3.mpp)

## 3.3.0-dev.2 (2026-11-25)

### 🆕 New apps
- **Listonic** `9.25.2` - Disable ads, Disable telemetry

### 📱 Brave Browser `1.100.58`
- New: Userscripts
- New: Userscript manager extension
- Fixed: Use the full page address in Userscripts and harden the install prompt
- Fixed: Make the userscript store crash-safe and its backups round-trip

### 📱 Firefox Focus `160.0.1`
- Fixed: Collect classes before mutating in Disable telemetry, refresh stale notes

### 📱 Politiken `4.1.5`
- Fixed: Use interface dispatch for WebResourceRequest.getUrl in the WebView ad blocker

### 📱 RTÉ News `10.0.2`
- Fixed: Use interface dispatch for WebResourceRequest.getUrl in the WebView ad blocker

### 📱 Samsung Keyboard `5.9.40.75`
- Fixed: Make Stop remote updates and Always use GIPHY opt-in; record policy notes

### 📱 Shazam `16.68.0-261112`
- Fixed: Match the Spotify login redirect exactly instead of by string prefix

### 📱 Sofascore `26.11.16`
- Fixed: Turn Spoof signature on by default and warn about GmsCore and clones
- Fixed: Stop QuickHide and SpoilerFree from leaking league activities

### 📱 Truecaller `26.45.5`
- Fixed: Hide the full-screen after-call for saved contacts too

### ⬆️ Updated apps
| App | From | To |
|---|---|---|
| 433 | `2.3.608` | `2.3.646` |
| Aqua Mail | `2.8.1` | `2.8.2` |
| Beeper | `4.66.2` | `4.67.0` |
| CREX | `26.11.07` | `26.11.08` |
| Firefox | `160.0.1` | `161.0` |
| FishBuddy | `11.0.137` | `11.0.153` |
| Futbin | `27.15` | `27.17` |
| GPS Map Camera Editor | `1.0.32` | `1.0.34` |
| Librera | `10.0.35` | `10.1.18` |
| Mango Launcher | `1.70` | `1.71` |
| NotiAlarm | `1.3.31` | `1.3.35` |
| OneFootball | `15.151.0` | `15.152.0` |
| Pro Launcher | `v2.4.4` | `v2.4.5` |
| Sofascore | `26.11.09` | `26.11.16` |
| The Guardian | `6.241.23504` | `6.242.23548` |
| VesselFinder | `6.7.8` | `6.8.0` |
| Viaplay | `26.45.0` | `26.46.0` |
| YouCut | `1.722.1225` | `1.730.1226` |

### 🔧 Other
- Fixed: Rename permission groups and trees when a clone changes the package
- Fixed: First audit batch (issue template links, notes, unlock wording, test key)
- Fixed: Log spoiler-check failures and fail closed for already-marked matches
- Fixed: Rename a bare-package provider authority and fail on resource authorities in clones
- Fixed: Keep the Calm restore point safe and keep cached icons offline
- Fixed: Verify the exact stable asset, guard manual workflows, keep version-only notes

### 🙏 Credits
- MonkeyScript userscript manager from Alastor-Kaneki/Morphe-Patches (GPL-3.0-or-later; parts adapted from violentmonkey/violentmonkey, MIT)

**Download:** [patches-3.3.0-dev.2.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.2/patches-3.3.0-dev.2.mpp)

## 3.3.0-dev.1 (2026-11-23)

### 📱 Sofascore `26.11.09`
- New: Spoiler-free mode hides the tabs, incidents and search score of a marked match
- New: Hide a competition or country from its own page

### 🔧 Other
- Fixed: Review Patch settings defaults for Flashscore and Truecaller

**Download:** [patches-3.3.0-dev.1.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.3.0-dev.1/patches-3.3.0-dev.1.mpp)

## 3.2.1-dev.1 (2026-11-22)

### 🔧 Other
- Fixed: Say when Spoof signature gets an already patched APK

**Download:** [patches-3.2.1-dev.1.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.2.1-dev.1/patches-3.2.1-dev.1.mpp)

## 3.2.0 (2026-11-22)

### 📱 FotMob `242.18410.20261117`
- New: Spoiler-free mode hides a marked match only while it is live

### 📱 Sofascore `26.11.09`
- New: Spoiler-free mode hides a marked match only while it is live
- Fixed: Filter the main list's popular events and close two Hide sports and update gaps
- Fixed: Say when the full-time push is blocked

**Download:** [patches-3.2.0.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.2.0/patches-3.2.0.mpp)

## 3.2.0-dev.1 (2026-11-22)

### 📱 FotMob `242.18410.20261117`
- New: Spoiler-free mode hides a marked match only while it is live

### 📱 Sofascore `26.11.09`
- New: Spoiler-free mode hides a marked match only while it is live
- Fixed: Filter the main list's popular events and close two Hide sports and update gaps
- Fixed: Say when the full-time push is blocked

**Download:** [patches-3.2.0-dev.1.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.2.0-dev.1/patches-3.2.0-dev.1.mpp)

## 3.1.0 (2026-11-22)

### 🆕 New apps
- **Smart Launcher** `6.6 build 026` - Disable telemetry, Enable Premium, Fix Galaxy Buds3 Pro widget, Hide promotions, Spoof signature

### 📱 Niagara Launcher `1.16.37`
- New: Raise widget stack limit

### 📱 Sofascore `26.11.09`
- Fixed: Hide scores in the main match lists with Spoiler-free mode

### 📱 Truecaller `26.45.5`
- New: Hide surveys

### ⬆️ Updated apps
| App | From | To |
|---|---|---|
| 365Scores | `15.0.1` | `15.0.2` |
| Beeper | `4.64.0` | `4.66.2` |
| BlueMail | `2.2.432` | `2.2.436` |
| Bookly | `2.4.3` | `2.4.5` |
| Brave Browser | `1.99.57` | `1.100.58` |
| CREX | `26.11.01` | `26.11.07` |
| Digi Sport | `1.1.15` | `1.1.16` |
| EasyNotes | `1.3.65.1019` | `1.3.66.1117` |
| Firefox | `160.0` | `160.0.1` |
| Firefox Focus | `160.0` | `160.0.1` |
| FotMob | `241.18134.20261030` | `242.18410.20261117` |
| Futbin | `27.13` | `27.15` |
| Hevy | `3.2.7.1` | `3.2.8` |
| Hyperion Launcher | `2.2.16` | `2.2.19` |
| L'Équipe | `10.71.1` | `10.72.0` |
| Livescore | `10.4.1` | `10.5.1` |
| mail.com | `9.20.2` | `9.21.2` |
| Mango Launcher | `1.68` | `1.70` |
| Minimalist Launcher | `1.22.8v236` | `1.22.10v238` |
| MyFitnessPal | `26.45.0` | `26.46.0` |
| Niagara Launcher | `1.16.36` | `1.16.37` |
| OneFootball | `15.150.0` | `15.151.0` |
| Shazam | `16.67.0-261105` | `16.68.0-261112` |
| Sofascore | `26.11.03` | `26.11.09` |
| Truecaller | `26.44.6` | `26.45.5` |
| TV 2 Play | `2026.10-1` | `2026.11` |
| TV Smarters Player Expert | `11.6.1` | `11.6.3` |
| Yahoo Sports | `12.28.1` | `12.29.0` |

### 🙏 Credits
- Enable Pro patch from hoo-dles/morphe-patches via MrCool-888/mrcool-patches (GPL-3.0)

**Download:** [patches-3.1.0.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.1.0/patches-3.1.0.mpp)

## 3.1.0-dev.2 (2026-11-22)

### 🆕 New apps
- **Smart Launcher** `6.6 build 026` - Disable telemetry, Enable Premium, Fix Galaxy Buds3 Pro widget, Hide promotions, Spoof signature

### 📱 Niagara Launcher `1.16.37`
- New: Raise widget stack limit

### 📱 Sofascore `26.11.09`
- Fixed: Hide scores in the main match lists with Spoiler-free mode

### ⬆️ Updated apps
| App | From | To |
|---|---|---|
| 365Scores | `15.0.1` | `15.0.2` |
| Beeper | `4.65.0` | `4.66.2` |
| BlueMail | `2.2.432` | `2.2.436` |
| Bookly | `2.4.4` | `2.4.5` |
| Brave Browser | `1.99.57` | `1.100.58` |
| CREX | `26.11.01` | `26.11.07` |
| Digi Sport | `1.1.15` | `1.1.16` |
| EasyNotes | `1.3.65.1019` | `1.3.66.1117` |
| Futbin | `27.14` | `27.15` |
| Hevy | `3.2.7.1` | `3.2.8` |
| Hyperion Launcher | `2.2.17` | `2.2.19` |
| L'Équipe | `10.71.1` | `10.72.0` |
| Livescore | `10.4.1` | `10.5.1` |
| Mango Launcher | `1.68` | `1.70` |
| Minimalist Launcher | `1.22.8v236` | `1.22.10v238` |
| MyFitnessPal | `26.45.0` | `26.46.0` |
| Niagara Launcher | `1.16.36` | `1.16.37` |
| TV 2 Play | `2026.10-1` | `2026.11` |
| TV Smarters Player Expert | `11.6.1` | `11.6.3` |
| Yahoo Sports | `12.28.1` | `12.29.0` |

### 🙏 Credits
- Enable Pro patch from hoo-dles/morphe-patches via MrCool-888/mrcool-patches (GPL-3.0)

**Download:** [patches-3.1.0-dev.2.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.1.0-dev.2/patches-3.1.0-dev.2.mpp)

## 3.1.0-dev.1 (2026-11-18)

### 📱 Truecaller `26.45.5`
- New: Hide surveys

### ⬆️ Updated apps
| App | From | To |
|---|---|---|
| Beeper | `4.64.0` | `4.65.0` |
| Bookly | `2.4.3` | `2.4.4` |
| Firefox | `160.0` | `160.0.1` |
| Firefox Focus | `160.0` | `160.0.1` |
| FotMob | `241.18134.20261030` | `242.18410.20261117` |
| Futbin | `27.13` | `27.14` |
| Hyperion Launcher | `2.2.16` | `2.2.17` |
| mail.com | `9.20.2` | `9.21.2` |
| OneFootball | `15.150.0` | `15.151.0` |
| Shazam | `16.67.0-261105` | `16.68.0-261112` |
| Sofascore | `26.11.03` | `26.11.09` |
| Truecaller | `26.44.6` | `26.45.5` |

**Download:** [patches-3.1.0-dev.1.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.1.0-dev.1/patches-3.1.0-dev.1.mpp)

## 3.0.0 (2026-11-16)

### ⚠️ Breaking change
- The patch bundle is built for Morphe patcher 2.3.0 and needs Morphe Manager 2.5.0 or newer. Older Managers (2.0 to 2.4) cannot load it

### 🆕 New apps
- **Action Launcher** `53.0` - Disable ads, Disable telemetry, Enable Premium
- **Beeper** `4.64.0` - Disable telemetry, Enable Premium, GmsCore support
- **CCleaner** `26.16.1` - Disable ads, Disable telemetry, Enable Premium
- **FX File Explorer** `9.1.0.8` - Enable Premium
- **Samsung Keyboard** `5.9.40.75` - Always incognito, Always use GIPHY, Autofill in any field, Bigger clipboard history, Change app name, Change package name, Clipboard columns, Disable telemetry, Enable non-One UI ROM support, No GIF tracking, One-handed keyboard, Patch settings, Remove internet permission, Restore key vibration, Show GIFs in every region, Stop remote updates, Swipe cursor control, Swipe down to dismiss, Toolbar item count
- **YouCut** `1.722.1225` - Disable ads, Disable native signature check, Disable telemetry, Enable Premium

### 📱 AiScore `4.3.3`
- New: Disable ads, Disable telemetry

### 📱 BBC News `2026.10.0`
- New: Spoof signature
- Fixed: Add Spoof signature to restore push notifications

### 📱 Flashscore `26.11.6`
- New: AMOLED black, Hide competitions, Hide match polls, Hide news, Spoiler-free mode
- Fixed: Keep Bold text steady with Use system font ([#128](https://github.com/heval99/Heval-Morphe-Patches/issues/128))

### 📱 Livescore `10.4.1`
- New: Disable telemetry, Hide betting content

### 📱 OneFootball `15.150.0`
- New: Disable telemetry, Hide betting content

### 📱 Sofascore `26.11.03`
- New: Clean shared links, Compact match lists, Disable screenshot prompt, Keep screen on
- New: Add compact match lists, keep screen on, clean shared links and a screenshot prompt switch

### 📱 The Guardian `6.241.23504`
- New: Spoof signature
- Fixed: Add Spoof signature to restore push notifications

### 📱 Truecaller `26.44.6`
- New: Hide inbox cards, Tap call history to call
- New: Add a switch to hide the cards above the Messages inbox
- New: Add a switch to call a number by tapping it in the call history ([#158](https://github.com/heval99/Heval-Morphe-Patches/issues/158))
- New: Hide the share and invite cards above search history

### ⬆️ Updated apps
| App | From | To |
|---|---|---|
| AiScore | `4.3.2` | `4.3.3` |
| Bleacher Report | `11.13.0.39` | `11.14.0.35` |
| BlueMail | `2.2.426` | `2.2.432` |
| Bluetooth Scanner | `1.9.3` | `1.9.4` |
| Bookly | `2.4.2` | `2.4.3` |
| BoxBox | `5.4.18` | `5.4.19` |
| Brave Browser | `1.99.56` | `1.99.57` |
| DroidCam | `8.2` | `10.0` |
| Easy Homescreen | `1.10.31` | `1.10.33` |
| FairEmail | `1.2339` | `1.2341` |
| Firefox | `159.0.1` | `160.0` |
| Firefox Focus | `159.0.1` | `160.0` |
| Fishing Points | `4.8.1` | `4.8.2` |
| Hevy | `3.2.6` | `3.2.7.1` |
| Librera | `10.0.31` | `10.0.35` |
| Mango Launcher | `1.67` | `1.68` |
| Monefy | `1.22.11` | `1.23.0` |
| Native Camera | `1.4.5` | `1.4.8` |
| Pro Launcher | `v2.4.3` | `v2.4.4` |
| TV 2 Nyheder | `2026.10-10188:RELEASE` | `2026.11-10189:RELEASE` |
| Via | `7.3.3` | `7.4.1` |
| Viaplay | `26.44.0` | `26.45.0` |

### 🗑️ Removed apps
- Tasker

### 🔧 Other
- Fixed: Drop the Tasker patches
- Fixed: Wait for the first unlock instead of failing in direct boot
- New: Upgrade to Morphe patcher 2.3.0

### 🙏 Credits
- Samsung Keyboard non-One UI base, privacy and GIF patches from https://github.com/bearinmindcat/morphe-patches (GPL-3.0)

**Download:** [patches-3.0.0.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.0.0/patches-3.0.0.mpp)

## 3.0.0-dev.2 (2026-11-16)

### 📱 BBC News `2026.10.0`
- New: Spoof signature
- Fixed: Add Spoof signature to restore push notifications

### 📱 The Guardian `6.241.23504`
- New: Spoof signature
- Fixed: Add Spoof signature to restore push notifications

### 📱 Truecaller `26.44.6`
- New: Hide the share and invite cards above search history

### ⬆️ Updated apps
| App | From | To |
|---|---|---|
| AiScore | `4.3.2` | `4.3.3` |
| BlueMail | `2.2.426` | `2.2.432` |
| Bookly | `2.4.2` | `2.4.3` |
| BoxBox | `5.4.18` | `5.4.19` |
| Brave Browser | `1.99.56` | `1.99.57` |
| Fishing Points | `4.8.1` | `4.8.2` |
| Monefy | `1.22.11` | `1.23.0` |
| Native Camera | `1.4.5` | `1.4.8` |
| Pro Launcher | `v2.4.3` | `v2.4.4` |

**Download:** [patches-3.0.0-dev.2.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.0.0-dev.2/patches-3.0.0-dev.2.mpp)

## 3.0.0-dev.1 (2026-11-14)

### 📱 AiScore `4.3.2`
- New: Disable ads, Disable telemetry

### 📱 Flashscore `26.11.6`
- New: AMOLED black, Hide competitions, Hide match polls, Hide news, Spoiler-free mode
- New: Add switches to hide betting, match polls and news, and stop Microsoft Clarity
- New: Add an opt-in AMOLED black theme
- New: Add a spoiler-free mode that hides scores and alerts for marked matches
- New: Add a switch to hide competitions from match lists

### 📱 Livescore `10.4.1`
- New: Disable telemetry, Hide betting content
- New: Add Hide betting content and Disable telemetry, extend Disable ads

### 📱 OneFootball `15.150.0`
- New: Disable telemetry, Hide betting content

### 🔧 Other
- New: Upgrade to Morphe patcher 2.3.0

**Download:** [patches-3.0.0-dev.1.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v3.0.0-dev.1/patches-3.0.0-dev.1.mpp)

## 2.4.0-dev.3 (2026-11-14)

### 🆕 New apps
- **Action Launcher** `53.0` - Disable ads, Disable telemetry, Enable Premium
- **Beeper** `4.64.0` - Disable telemetry, Enable Premium, GmsCore support
- **CCleaner** `26.16.1` - Disable ads, Disable telemetry, Enable Premium
- **FX File Explorer** `9.1.0.8` - Enable Premium
- **YouCut** `1.722.1225` - Disable ads, Disable native signature check, Disable telemetry, Enable Premium

### 📱 Flashscore `26.11.6`
- Fixed: Keep Bold text steady with Use system font ([#128](https://github.com/heval99/Heval-Morphe-Patches/issues/128))

### 📱 Samsung Keyboard `5.9.40.75`
- New: Patch settings, Swipe down to dismiss
- New: Add Patch settings with swipe down to dismiss and switches for every patch

### 📱 Truecaller `26.44.6`
- New: Tap call history to call
- New: Add a switch to call a number by tapping it in the call history ([#158](https://github.com/heval99/Heval-Morphe-Patches/issues/158))

### 🔧 Other
- Fixed: Wait for the first unlock instead of failing in direct boot

**Download:** [patches-2.4.0-dev.3.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.4.0-dev.3/patches-2.4.0-dev.3.mpp)

## 2.4.0-dev.2 (2026-11-14)

### 🆕 New apps
- **Samsung Keyboard** `5.9.40.75` - Always incognito, Always use GIPHY, Autofill in any field, Bigger clipboard history, Change app name, Change package name, Clipboard columns, Disable telemetry, Enable non-One UI ROM support, No GIF tracking, One-handed keyboard, Remove internet permission, Restore key vibration, Show GIFs in every region, Stop remote updates, Swipe cursor control, Toolbar item count

### ⬆️ Updated apps
| App | From | To |
|---|---|---|
| Bleacher Report | `11.13.0.39` | `11.14.0.35` |
| Bluetooth Scanner | `1.9.3` | `1.9.4` |
| DroidCam | `8.2` | `10.0` |
| Easy Homescreen | `1.10.31` | `1.10.33` |
| FairEmail | `1.2339` | `1.2341` |
| Firefox | `159.0.1` | `160.0` |
| Firefox Focus | `159.0.1` | `160.0` |
| Hevy | `3.2.6` | `3.2.7.1` |
| Librera | `10.0.31` | `10.0.35` |
| Mango Launcher | `1.67` | `1.68` |
| TV 2 Nyheder | `2026.10-10188:RELEASE` | `2026.11-10189:RELEASE` |
| Via | `7.3.3` | `7.4.1` |
| Viaplay | `26.44.0` | `26.45.0` |

### 🗑️ Removed apps
- Tasker

### 🔧 Other
- Fixed: Drop the Tasker patches

### 🙏 Credits
- Samsung Keyboard non-One UI base, privacy and GIF patches from https://github.com/bearinmindcat/morphe-patches (GPL-3.0)

**Download:** [patches-2.4.0-dev.2.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.4.0-dev.2/patches-2.4.0-dev.2.mpp)

## 2.4.0-dev.1 (2026-11-12)

### 📱 Sofascore `26.11.03`
- New: Clean shared links, Compact match lists, Disable screenshot prompt, Keep screen on
- New: Add compact match lists, keep screen on, clean shared links and a screenshot prompt switch

### 📱 Truecaller `26.44.6`
- New: Hide inbox cards
- New: Add a switch to hide the cards above the Messages inbox

**Download:** [patches-2.4.0-dev.1.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.4.0-dev.1/patches-2.4.0-dev.1.mpp)

## 2.3.0 (2026-11-12)

### 🆕 New apps
- **Add Music** `9.6` - Enable Premium
- **Allente** `6.2.1.0` - Disable telemetry
- **B.T.** `4.5.8` - Disable ads, Disable telemetry
- **Berlingske** `4.5.8` - Disable ads, Disable telemetry
- **Blockbuster** `7.1.27` - Disable telemetry
- **Ekstra Bladet** `2026.09.20` - Disable telemetry
- **EX File Manager** `1.6.2` - Disable ads, Disable telemetry, Enable Premium
- **Fyens Stiftstidende** `15.32` - Disable ads, Disable telemetry, Unlock articles
- **JydskeVestkysten** `15.32` - Disable ads, Disable telemetry, Unlock articles
- **Jyllands Posten** `2026.10.15` - Disable ads, Disable telemetry
- **Nordisk Film+** `1.5.4` - Disable telemetry
- **Nordjyske** `8.0.17` - Disable ads, Disable telemetry, Unlock articles
- **NotiAlarm** `1.3.31` - Disable license check, Enable Premium
- **Politiken** `4.1.5` - Disable ads, Disable telemetry
- **TV 2 Nyheder** `2026.10-10188:RELEASE` - Disable ads, Disable telemetry
- **TV 2 Play** `2026.10-1` - Disable telemetry
- **YouSee Play** `13.12.0 (build 22025)` - Disable telemetry
- **Århus Stiftstidende** `15.32` - Disable ads, Disable telemetry, Unlock articles

### 📱 365Scores `15.0.1`
- New: AMOLED black, Hide competitions, Hide countries, Patch settings, Spoiler-free mode
- New: Add Patch settings with Spoiler-free switches

### 📱 Digi Sport `1.1.15`
- Fixed: Disable live stream ads is no longer experimental

### 📱 Firefox Focus `159.0.1`
- New: Move address bar to the bottom
- Fixed: Keep the page clear of the bottom address bar

### 📱 Flashscore `26.11.6`
- New: Animation speed, Block marketing notifications, Force edge-to-edge, Patch settings, Spoof signature, Use system font
- Fixed: Finish Use system font and tidy the new patches
- Fixed: Keep bold text bold and blend the navigation bar area

### 📱 FotMob `241.18134.20261030`
- New: AMOLED black, Show FotMob+ logo, Spoiler-free mode
- New: Choose what Spoiler-free mode hides in Patch settings
- New: Make AMOLED black a Patch settings switch
- Fixed: AMOLED black no longer empties the league table rows
- New: AMOLED black also darkens buttons, switches, popups, segmented tabs and predictor sheets

### 📱 Mango Launcher `1.67`
- Fixed: Keep Pro unlocked after the Play Billing purchase query

### 📱 Niagara Launcher `1.16.36`
- New: Fix home screen numbers tile

### 📱 Sofascore `26.11.03`
- New: AMOLED black, Disable update prompts, Hide main tabs, Hide match chat, Spoiler-free mode, Turn off video autoplay, Unlock developer options
- Fixed: Describe the spoiler-free master switch accurately
- New: Add a Turn off video autoplay switch

### 📱 Truecaller `26.44.6`
- New: Disable Who viewed me, Hide poor network warning, Privacy defaults, Turn off Ad Campaign Analytics
- New: Add poor network and ad campaign analytics controls
- Fixed: Keep Privacy defaults to its own settings
- Fixed: Turn Hide poor network warning on once selected
- New: Show the caller number for contacts too
- New: Hide all referral offers, add Disable Who viewed me and more privacy switches
- New: Hide promotions also turns off the Gold gift promo

### 📱 WeMuslim `3.5.5`
- New: Hide activity banners, Hide shortcut promotions, Hide Ummah tab
- New: Hide activity banners also hides the home pop-up and floating event icon

### ⬆️ Updated apps
| App | From | To |
|---|---|---|
| 365Scores | `15.0.0` | `15.0.1` |
| 433 | `2.3.585` | `2.3.608` |
| BBC News | `2026.9.1` | `2026.10.0` |
| BlueMail | `2.2.418` | `2.2.426` |
| Brave Browser | `1.98.63` | `1.99.56` |
| Business Calendar 2 | `2.55.8` | `2.56.0` |
| CREX | `26.10.09` | `26.11.01` |
| DRTV | `4.39.0` | `4.40.4` |
| Easy Homescreen | `1.10.29` | `1.10.31` |
| Eurosport | `8.34.1` | `8.35.0` |
| Firefox | `159.0` | `159.0.1` |
| Fishing Points | `4.8.0` | `4.8.1` |
| Flashscore | `26.11.4` | `26.11.6` |
| Futbin | `27.10` | `27.13` |
| GPS Map Camera Editor | `1.0.31` | `1.0.32` |
| Hevy | `3.2.4` | `3.2.6` |
| Hyperion Launcher | `2.2.14` | `2.2.16` |
| Interval Timer | `2.3.30` | `2.3.31` |
| L'Équipe | `10.70.0` | `10.71.1` |
| Librera | `10.0.22` | `10.0.31` |
| Livescore | `10.4` | `10.4.1` |
| Mango Launcher | `1.64` | `1.67` |
| MyFitnessPal | `26.44.0` | `26.45.0` |
| Niagara Launcher | `1.16.35` | `1.16.36` |
| OneFootball | `15.148.0` | `15.150.0` |
| Pi Music Player | `3.2.1.0_release_1` | `3.2.3.0_release_1` |
| Shazam | `16.66.0-261029` | `16.67.0-261105` |
| Simple Radio | `6.3.0` | `6.3.1` |
| Sofascore | `26.10.26` | `26.11.03` |
| Taskito | `1.3.3` | `1.3.4` |
| The Wall Street Journal | `15.12.0.42675` | `15.13.0.44249` |
| Truecaller | `26.43.5` | `26.44.6` |
| Viaplay | `26.42.1` | `26.44.0` |
| Yahoo Sports | `12.27.0` | `12.28.1` |

### 🗑️ Removed apps
- Bluecoins
- Duplila
- LuckyClick
- RareCam
- Textra
- Unified Remote
- WiFi Analyzer

### 🔧 Other
- New: Add Jyllands-Posten and Politiken telemetry
- New: Block WebView ads in Jyllands-Posten and Politiken
- New: Add Disable telemetry
- New: Add Disable telemetry
- New: Add the PugPig papers Fyens, Stiften and JydskeVestkysten
- New: Add Disable telemetry
- New: Add Disable telemetry
- Fixed: Shorten patch descriptions
- Fixed: Apply Firebase telemetry switches in bytecode
- New: Add row and category icons, collapsible sections and search
- New: Show animation speed as one Normal/Faster/Off choice
- New: Give spoiler-free its own section and plain names
- New: Add a custom DNS-over-HTTPS resolver option
- New: Add profiles, export and import
- New: Add a one-tap Calm mode preset
- New: Show AMOLED black as a read-only row in Sofascore and 365Scores
- Fixed: Drop the WiFi Analyzer, Unified Remote and LuckyClick patches
- Fixed: Drop RareCam, Duplila and four small Danish telemetry-only apps
- Fixed: Drop the Textra and Bluecoins patches
- Fixed: Keep the app's own WebViewClient when blocking ads
- New: Make Patch settings easier to read and regroup the Sofascore sections
- Fixed: Stop pinning Taskito's renamed class and make three optional anchors mandatory
- Fixed: Use the checked smali helpers in Brave, Sofascore, Truecaller and WeMuslim
- Fixed: Tighten the Truecaller tab-list guard and the WSJ section-ads match
- Fixed: Correct the garbled app names L'Équipe and RTÉ News

**Download:** [patches-2.3.0.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.3.0/patches-2.3.0.mpp)

## 2.3.0-dev.8 (2026-11-12)

### 🔧 Other
- Fixed: Correct the garbled app names L'Équipe and RTÉ News

**Download:** [patches-2.3.0-dev.8.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.3.0-dev.8/patches-2.3.0-dev.8.mpp)

## 2.3.0-dev.7 (2026-11-12)

### 📱 Digi Sport `1.1.15`
- Fixed: Disable live stream ads is no longer experimental

### 📱 FotMob `241.18134.20261030`
- Fixed: AMOLED black no longer empties the league table rows
- New: AMOLED black also darkens buttons, switches, popups, segmented tabs and predictor sheets

### 📱 Sofascore `26.11.03`
- New: Turn off video autoplay
- New: Add a Turn off video autoplay switch

### 📱 WeMuslim `3.5.5`
- New: Hide shortcut promotions, Hide Ummah tab
- New: Hide activity banners also hides the home pop-up and floating event icon

### ⬆️ Updated apps
| App | From | To |
|---|---|---|
| 365Scores | `15.0.0` | `15.0.1` |
| Add Music | `9.5` | `9.6` |
| BBC News | `2026.9.1` | `2026.10.0` |
| BlueMail | `2.2.424` | `2.2.426` |
| Brave Browser | `1.99.55` | `1.99.56` |
| Business Calendar 2 | `2.55.8` | `2.56.0` |
| Eurosport | `8.34.1` | `8.35.0` |
| Fishing Points | `4.8.0` | `4.8.1` |
| Flashscore | `26.11.4` | `26.11.6` |
| Futbin | `27.11` | `27.13` |
| GPS Map Camera Editor | `1.0.31` | `1.0.32` |
| Hevy | `3.2.5` | `3.2.6` |
| Interval Timer | `2.3.30` | `2.3.31` |
| Jyllands Posten | `2026.09.24` | `2026.10.15` |
| L'Ã‰quipe | `10.70.0` | `10.71.1` |
| Librera | `10.0.22` | `10.0.31` |
| Mango Launcher | `1.64` | `1.67` |
| MyFitnessPal | `26.44.0` | `26.45.0` |
| Niagara Launcher | `1.16.35` | `1.16.36` |
| NotiAlarm | `1.3.29` | `1.3.31` |
| OneFootball | `15.148.0` | `15.150.0` |
| Pi Music Player | `3.2.1.0_release_1` | `3.2.3.0_release_1` |
| Politiken | `4.1.4` | `4.1.5` |
| Shazam | `16.66.0-261029` | `16.67.0-261105` |
| Simple Radio | `6.3.0` | `6.3.1` |
| Sofascore | `26.10.26` | `26.11.03` |
| The Wall Street Journal | `15.12.0.42675` | `15.13.0.44249` |
| Truecaller | `26.43.5` | `26.44.6` |
| Viaplay | `26.42.1` | `26.44.0` |
| Yahoo Sports | `12.27.0` | `12.28.1` |
| YouSee Play | `13.11.0 (build 21977)` | `13.12.0 (build 22025)` |

### 🗑️ Removed apps
- Bluecoins
- Duplila
- Herning Folkeblad
- Information
- LuckyClick
- RareCam
- Textra
- Tipsbladet
- Unified Remote
- Weekendavisen
- WiFi Analyzer

### 🔧 Other
- Fixed: Drop the WiFi Analyzer, Unified Remote and LuckyClick patches
- Fixed: Drop RareCam, Duplila and four small Danish telemetry-only apps
- Fixed: Drop the Textra and Bluecoins patches
- Fixed: Keep the app's own WebViewClient when blocking ads
- New: Make Patch settings easier to read and regroup the Sofascore sections
- Fixed: Stop pinning Taskito's renamed class and make three optional anchors mandatory
- Fixed: Use the checked smali helpers in Brave, Sofascore, Truecaller and WeMuslim
- Fixed: Tighten the Truecaller tab-list guard and the WSJ section-ads match

**Download:** [patches-2.3.0-dev.7.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.3.0-dev.7/patches-2.3.0-dev.7.mpp)

## 2.3.0-dev.6 (2026-11-09)

### 📱 FotMob `241.18134.20261030`
- New: Make AMOLED black a Patch settings switch

### 📱 Mango Launcher `1.64`
- Fixed: Keep Pro unlocked after the Play Billing purchase query

### 📱 Truecaller `26.43.5`
- New: Hide promotions also turns off the Gold gift promo

### ⬆️ Updated apps
| App | From | To |
|---|---|---|
| DRTV | `4.39.0` | `4.40.4` |

### 🔧 Other
- New: Add profiles, export and import
- New: Add a one-tap Calm mode preset
- New: Show AMOLED black as a read-only row in Sofascore and 365Scores

**Download:** [patches-2.3.0-dev.6.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.3.0-dev.6/patches-2.3.0-dev.6.mpp)

## 2.3.0-dev.5 (2026-11-09)

### 📱 365Scores `15.0.0`
- New: AMOLED black, Hide competitions, Hide countries, Patch settings
- New: Add Patch settings with Spoiler-free switches

### 📱 FotMob `241.18134.20261030`
- New: AMOLED black

### 📱 Sofascore `26.10.26`
- New: AMOLED black

### 🔧 Other
- New: Add row and category icons, collapsible sections and search
- New: Show animation speed as one Normal/Faster/Off choice
- New: Give spoiler-free its own section and plain names
- New: Add a custom DNS-over-HTTPS resolver option

**Download:** [patches-2.3.0-dev.5.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.3.0-dev.5/patches-2.3.0-dev.5.mpp)

## 2.3.0-dev.4 (2026-11-09)

### 📱 365Scores `15.0.0`
- New: Spoiler-free mode

### 📱 FotMob `241.18134.20261030`
- New: Spoiler-free mode
- New: Choose what Spoiler-free mode hides in Patch settings

### 📱 Sofascore `26.10.26`
- New: Spoiler-free mode
- Fixed: Describe the spoiler-free master switch accurately

### 📱 Truecaller `26.43.5`
- New: Disable Who viewed me
- New: Hide all referral offers, add Disable Who viewed me and more privacy switches

### 🔧 Other
- Fixed: Apply Firebase telemetry switches in bytecode

**Download:** [patches-2.3.0-dev.4.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.3.0-dev.4/patches-2.3.0-dev.4.mpp)

## 2.3.0-dev.3 (2026-11-08)

### 🆕 New apps
- **Allente** `6.2.1.0` - Disable telemetry
- **B.T.** `4.5.8` - Disable ads, Disable telemetry
- **Berlingske** `4.5.8` - Disable ads, Disable telemetry
- **Blockbuster** `7.1.27` - Disable telemetry
- **Ekstra Bladet** `2026.09.20` - Disable telemetry
- **Fyens Stiftstidende** `15.32` - Disable ads, Disable telemetry, Unlock articles
- **Herning Folkeblad** `15.0.0` - Disable telemetry
- **Information** `4.37.0` - Disable telemetry
- **JydskeVestkysten** `15.32` - Disable ads, Disable telemetry, Unlock articles
- **Jyllands Posten** `2026.09.24` - Disable ads, Disable telemetry
- **Nordisk Film+** `1.5.4` - Disable telemetry
- **Nordjyske** `8.0.17` - Disable ads, Disable telemetry, Unlock articles
- **Politiken** `4.1.4` - Disable ads, Disable telemetry
- **Tipsbladet** `6.0` - Disable telemetry
- **TV 2 Nyheder** `2026.10-10188:RELEASE` - Disable ads, Disable telemetry
- **TV 2 Play** `2026.10-1` - Disable telemetry
- **Weekendavisen** `8.4.0` - Disable telemetry
- **YouSee Play** `13.11.0 (build 21977)` - Disable telemetry
- **Århus Stiftstidende** `15.32` - Disable ads, Disable telemetry, Unlock articles

### 📱 Sofascore `26.10.26`
- New: Unlock developer options

### 🔧 Other
- New: Add Jyllands-Posten and Politiken telemetry
- New: Block WebView ads in Jyllands-Posten and Politiken
- New: Add the PugPig papers Fyens, Stiften and JydskeVestkysten
- Fixed: Shorten patch descriptions

**Download:** [patches-2.3.0-dev.3.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.3.0-dev.3/patches-2.3.0-dev.3.mpp)

## 2.3.0-dev.2 (2026-11-07)

### 🆕 New apps
- **EX File Manager** `1.6.2` - Disable ads, Disable telemetry, Enable Premium

### 📱 Add Music `9.5`
- Fixed: Guard the premium result override

### 📱 Firefox Focus `159.0.1`
- Fixed: Keep the page clear of the bottom address bar

### 📱 Flashscore `26.11.4`
- Fixed: Finish Use system font and tidy the new patches
- Fixed: Keep bold text bold and blend the navigation bar area
- Removed: Use system font (styles)

### 📱 Sofascore `26.10.26`
- New: Disable update prompts, Hide main tabs, Hide match chat

### 📱 Truecaller `26.43.5`
- Fixed: Keep Privacy defaults to its own settings
- Fixed: Turn Hide poor network warning on once selected
- New: Show the caller number for contacts too

### 📱 WeMuslim `3.5.5`
- New: Hide activity banners

### ⬆️ Updated apps
| App | From | To |
|---|---|---|
| 433 | `2.3.585` | `2.3.608` |
| BlueMail | `2.2.418` | `2.2.424` |
| Brave Browser | `1.98.63` | `1.99.55` |
| CREX | `26.10.09` | `26.11.01` |
| Easy Homescreen | `1.10.29` | `1.10.31` |
| Firefox | `159.0` | `159.0.1` |
| Futbin | `27.10` | `27.11` |
| Hevy | `3.2.4` | `3.2.5` |
| Hyperion Launcher | `2.2.14` | `2.2.16` |
| Livescore | `10.4` | `10.4.1` |
| Taskito | `1.3.3` | `1.3.4` |

**Download:** [patches-2.3.0-dev.2.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.3.0-dev.2/patches-2.3.0-dev.2.mpp)

## 2.3.0-dev.1 (2026-11-06)

### 🆕 New apps
- **Add Music** `9.5` - Enable Premium
- **NotiAlarm** `1.3.29` - Disable license check, Enable Premium

### 📱 Firefox Focus `159.0.1`
- New: Move address bar to the bottom

### 📱 Flashscore `26.11.4`
- New: Animation speed, Block marketing notifications, Force edge-to-edge, Patch settings, Spoof signature, Use system font, Use system font (styles)

### 📱 FotMob `241.18134.20261030`
- New: Show FotMob+ logo

### 📱 Niagara Launcher `1.16.35`
- New: Fix home screen numbers tile

### 📱 Truecaller `26.43.5`
- New: Hide poor network warning, Privacy defaults, Turn off Ad Campaign Analytics
- New: Add poor network and ad campaign analytics controls

**Download:** [patches-2.3.0-dev.1.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.3.0-dev.1/patches-2.3.0-dev.1.mpp)

## 2.2.0 (2026-11-04)

### 🆕 New apps
- **GPS Map Camera Editor** `1.0.31` - Disable ads, Disable license check, Enable Premium, GmsCore support, Spoof signature

### 📱 Brave Browser `1.98.63`
- New: DNS filter

### 📱 Firefox `159.0`
- New: DNS filter

### 📱 Firefox Focus `159.0.1`
- New: DNS filter
- Fixed: Publish the add-on menu bridge safely across threads

### 📱 FotMob `241.18134.20261030`
- New: Faster animations, Hide competitions, Hide countries, Patch settings, Slower live refresh, Turn off animations
- Fixed: Use the device font in Use system font
- Fixed: Resolve the device font once and record the font hooks
- New: Add Patch settings, animation and refresh switches, and lighter startup
- Fixed: Mark bundled leagues loaded only after parsing

### 📱 Sofascore `26.10.26`
- New: Animation speed, Hide AI insights, Hide competitions, Hide countries, Hide match tabs, Hide promo pop-ups, Hide promo sections, Hide sports, Patch settings, Slower widget refresh
- New: Add Heval Controls with sport, match tab and promo switches
- New: Add animation and widget refresh switches, and lighter startup
- Fixed: Hide teams and players of hidden countries in search
- Fixed: Hide players of hidden countries and keep country names in the picker

### 📱 Tasker `6.7.8`
- New: GmsCore support
- New: Add GmsCore support for Google sign-in

### 📱 Truecaller `26.43.5`
- New: Hide profile menu items, Patch settings
- New: Swap the buttons in the incoming call notification too
- New: Add Heval Controls
- Fixed: Keep Heval Controls patches on Root Mount installs
- New: Add tab, call log and call screen switches to Heval Controls
- Fixed: Stop the swapped call notification cutting off its buttons
- New: Add Hide profile menu items ([#120](https://github.com/heval99/Heval-Morphe-Patches/issues/120))
- Fixed: Make the profile Premium banner helper callable from its renderers

### ⬆️ Updated apps
| App | From | To |
|---|---|---|
| 365Scores | `14.9.8` | `15.0.0` |
| BeSoccer | `6.7.0` | `6.7.1` |
| Brave Browser | `1.98.62` | `1.98.63` |
| Duplila | `5.3` | `5.4` |
| Firefox | `158.0.2` | `159.0` |
| Firefox Focus | `158.0.2` | `159.0.1` |
| Flashscore | `26.10.2` | `26.11.4` |
| FotMob | `240.17974.20261023` | `241.18134.20261030` |
| Futbin | `27.08` | `27.10` |
| jetAudio | `13.1.2` | `13.2.0` |
| Librera | `9.4.20` | `10.0.22` |
| LuckyClick | `4.8` | `2026/10/22` |
| mail.com | `9.19.0` | `9.20.2` |
| MyFitnessPal | `26.43.0` | `26.44.0` |
| Niagara Launcher | `1.16.33` | `1.16.35` |
| OneFootball | `15.147.0` | `15.148.0` |
| RareCam | `1.0.92` | `1.0.95` |
| Shazam | `16.65.0-261022` | `16.66.0-261029` |
| SmartWOD Timer | `1.46.9` | `1.47.1` |
| Sofascore | `26.10.19` | `26.10.26` |
| Tasker | `6.6.20` | `6.7.8` |
| The Guardian | `6.239.23439` | `6.241.23504` |
| Truecaller | `26.42.5` | `26.43.5` |
| TV Smarters Player Expert | `11.4.0` | `11.6.1` |
| WeMuslim | `3.5.4` | `3.5.5` |
| Yahoo Sports | `12.26.1` | `12.27.0` |

### 🗑️ Removed apps
- LibrePods

### 🔧 Other
- New: Rename Heval Controls to Patch settings
- New: Add list pickers to Patch settings
- New: Show country flags in the Hidden countries pickers
- New: Load real flag images in the country pickers
- New: Add DNS filter for Brave, Firefox and Firefox Focus ([#121](https://github.com/heval99/Heval-Morphe-Patches/issues/121))

**Download:** [patches-2.2.0.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.2.0/patches-2.2.0.mpp)

## 2.2.0-dev.5 (2026-11-04)

### 📱 Firefox Focus `159.0.1`
- Fixed: Publish the add-on menu bridge safely across threads

### ⬆️ Updated apps
| App | From | To |
|---|---|---|
| Duplila | `5.3` | `5.4` |
| Firefox Focus | `158.0.2` | `159.0.1` |
| Flashscore | `26.10.2` | `26.11.4` |
| FotMob | `240.17974.20261023` | `241.18134.20261030` |
| Futbin | `27.08` | `27.10` |
| Librera | `9.4.20` | `10.0.22` |
| mail.com | `9.19.0` | `9.20.2` |
| MyFitnessPal | `26.43.0` | `26.44.0` |
| Niagara Launcher | `1.16.34` | `1.16.35` |
| Shazam | `16.65.0-261022` | `16.66.0-261029` |
| Sofascore | `26.10.19` | `26.10.26` |
| Tasker | `6.6.20` | `6.7.8` |
| The Guardian | `6.239.23439` | `6.241.23504` |
| Truecaller | `26.42.5` | `26.43.5` |
| WeMuslim | `3.5.4` | `3.5.5` |

**Download:** [patches-2.2.0-dev.5.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.2.0-dev.5/patches-2.2.0-dev.5.mpp)

## 2.2.0-dev.4 (2026-11-04)

### 📱 Brave Browser `1.98.63`
- New: DNS filter

### 📱 Firefox `159.0`
- New: DNS filter

### 📱 Firefox Focus `158.0.2`
- New: DNS filter

### 📱 FotMob `240.17974.20261023`
- New: Hide competitions
- Fixed: Mark bundled leagues loaded only after parsing

### 📱 Sofascore `26.10.19`
- New: Hide competitions

### 🔧 Other
- New: Show country flags in the Hidden countries pickers
- New: Load real flag images in the country pickers
- New: Add DNS filter for Brave, Firefox and Firefox Focus ([#121](https://github.com/heval99/Heval-Morphe-Patches/issues/121))

**Download:** [patches-2.2.0-dev.4.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.2.0-dev.4/patches-2.2.0-dev.4.mpp)

## 2.2.0-dev.3 (2026-11-03)

### 🆕 New apps
- **GPS Map Camera Editor** `1.0.31` - Disable ads, Disable license check, Enable Premium, GmsCore support, Spoof signature

### 📱 FotMob `240.17974.20261023`
- New: Faster animations, Hide countries, Patch settings, Slower live refresh, Turn off animations
- New: Add Patch settings, animation and refresh switches, and lighter startup

### 📱 Sofascore `26.10.19`
- New: Animation speed, Hide AI insights, Hide countries, Hide match tabs, Hide promo pop-ups, Hide promo sections, Hide sports, Patch settings, Slower widget refresh
- New: Add Heval Controls with sport, match tab and promo switches
- New: Add animation and widget refresh switches, and lighter startup
- Fixed: Hide teams and players of hidden countries in search
- Fixed: Hide players of hidden countries and keep country names in the picker

### 📱 Tasker `6.6.20`
- New: GmsCore support
- New: Add GmsCore support for Google sign-in

### 📱 Truecaller `26.42.5`
- New: Hide profile menu items, Patch settings
- New: Add tab, call log and call screen switches to Heval Controls
- Fixed: Stop the swapped call notification cutting off its buttons
- New: Add Hide profile menu items ([#120](https://github.com/heval99/Heval-Morphe-Patches/issues/120))
- Fixed: Make the profile Premium banner helper callable from its renderers
- Removed: Heval Controls

### ⬆️ Updated apps
| App | From | To |
|---|---|---|
| 365Scores | `14.9.8` | `15.0.0` |
| BeSoccer | `6.7.0` | `6.7.1` |
| Brave Browser | `1.98.62` | `1.98.63` |
| Firefox | `158.0.2` | `159.0` |
| jetAudio | `13.1.2` | `13.2.0` |
| LuckyClick | `4.8` | `2026/10/22` |
| Niagara Launcher | `1.16.33` | `1.16.34` |
| OneFootball | `15.147.0` | `15.148.0` |
| RareCam | `1.0.92` | `1.0.95` |
| SmartWOD Timer | `1.46.9` | `1.47.1` |
| TV Smarters Player Expert | `11.4.0` | `11.6.1` |
| Yahoo Sports | `12.26.1` | `12.27.0` |

### 🗑️ Removed apps
- LibrePods

### 🔧 Other
- New: Rename Heval Controls to Patch settings
- New: Add list pickers to Patch settings

**Download:** [patches-2.2.0-dev.3.mpp](https://github.com/heval99/Heval-Morphe-Patches/releases/download/v2.2.0-dev.3/patches-2.2.0-dev.3.mpp)

## [2.2.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v2.2.0-dev.1...v2.2.0-dev.2) (2026-11-02)

### 🐛 Bug Fixes

* **truecaller:** keep Heval Controls patches on Root Mount installs ([7756584](https://github.com/heval99/Heval-Morphe-Patches/commit/7756584a76fa24047461500b19cb72e1387f8a01))

### ✨ New Features

* **truecaller:** add Heval Controls ([5e127ee](https://github.com/heval99/Heval-Morphe-Patches/commit/5e127ee3da6ae080a9d236a9ccafbbcdec4a21fb))

## [2.2.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v2.1.0...v2.2.0-dev.1) (2026-11-02)

### 🐛 Bug Fixes

* **fotmob:** resolve the device font once and record the font hooks ([746aca2](https://github.com/heval99/Heval-Morphe-Patches/commit/746aca2d6f288a22c8807e4bef67441176053cae))
* **fotmob:** use the device font in Use system font ([fc76111](https://github.com/heval99/Heval-Morphe-Patches/commit/fc761113daafd0c8453f657e626124efdf67325c))

### ✨ New Features

* **truecaller:** swap the buttons in the incoming call notification too ([48dced7](https://github.com/heval99/Heval-Morphe-Patches/commit/48dced7b9d38d4d9296b52985eac4163d19a8d26))

## [2.1.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v2.0.0...v2.1.0) (2026-11-02)

### 🐛 Bug Fixes

* **365scores:** updated to version 14.9.8 ([27cb747](https://github.com/heval99/Heval-Morphe-Patches/commit/27cb747ff5fbb4627742ed6641249e0ef5fd4393))
* **aquamail:** updated to version 2.8.1 ([0c4f1bf](https://github.com/heval99/Heval-Morphe-Patches/commit/0c4f1bf3607b6b84c9419d720474737d713ae6b8))
* **besoccer:** updated to version 6.7.0 ([b7f97c0](https://github.com/heval99/Heval-Morphe-Patches/commit/b7f97c052d368f094cb0364e794aa5953abe736f))
* **bleacherreport:** updated to version 11.13.0.39 ([4ee772c](https://github.com/heval99/Heval-Morphe-Patches/commit/4ee772c59f889a2573512af76067eb443149ae14))
* **bluemail:** updated to version 2.2.418 ([c0466e8](https://github.com/heval99/Heval-Morphe-Patches/commit/c0466e816d23ffc43c5c6d2a9827938a7aa88566))
* **brave:** updated to version 1.98.62 ([caddfd6](https://github.com/heval99/Heval-Morphe-Patches/commit/caddfd64c5ad89e2e90d058b8839d3be98976f38))
* **crex:** updated to version 26.10.09 ([71fdb1d](https://github.com/heval99/Heval-Morphe-Patches/commit/71fdb1d385635f7282734d42bee43bf8dfa3d88a))
* **easylauncher:** updated to version 1.10.29 ([4a9e440](https://github.com/heval99/Heval-Morphe-Patches/commit/4a9e44023553c152ee1e7ecb4f29739e3fec533a))
* **easynotes:** updated to version 1.3.65.1019 ([08e253f](https://github.com/heval99/Heval-Morphe-Patches/commit/08e253f5779654654b45edef33dc2d06f3a7f3eb))
* **expertplayer:** updated to version 11.4.0 ([e1f9090](https://github.com/heval99/Heval-Morphe-Patches/commit/e1f909071a69386c533c98ba695f6d5dd1274d50))
* **fotmob:** correct the 240.17974 versionCode ([0bc1de4](https://github.com/heval99/Heval-Morphe-Patches/commit/0bc1de42066de10e55537e6337f0d558305b7322))
* **fotmob:** updated to version 240.17974.20261023 ([2c525a3](https://github.com/heval99/Heval-Morphe-Patches/commit/2c525a3b0ea64e39047f84eeeb6671980d7cef94))
* **hevy:** updated to version 3.2.4 ([b6bbfcb](https://github.com/heval99/Heval-Morphe-Patches/commit/b6bbfcbdc777474637dc3878d2008d8a10b3f46e))
* **hyperion:** updated to version 2.2.14 ([a6ee2e5](https://github.com/heval99/Heval-Morphe-Patches/commit/a6ee2e5222424026a077cb1001627de665435b8a))
* **livescore:** updated to version 10.4 ([8815de9](https://github.com/heval99/Heval-Morphe-Patches/commit/8815de9f63ae83d32ec095cc3b596c42d66c7960))
* **moneycontrol:** updated to version 14.6.3.RC0 ([378cfb4](https://github.com/heval99/Heval-Morphe-Patches/commit/378cfb417b73fda5ef070287d63e3000520792e6))
* **myfitnesspal:** updated to version 26.43.0 ([10739c5](https://github.com/heval99/Heval-Morphe-Patches/commit/10739c570e973cac7f4cb09a8fd20cf877a75e53))
* **onecricket:** updated to version 26.10.01 ([06a6eb2](https://github.com/heval99/Heval-Morphe-Patches/commit/06a6eb22f6a6474385d2ba659825225131811d2e))
* **rarecam:** updated to version 1.0.92 ([07ec9ae](https://github.com/heval99/Heval-Morphe-Patches/commit/07ec9ae76c3cd2d42c6c19955702e27305be0cc2))
* **shazam:** updated to version 16.65.0-261022 ([76df8a5](https://github.com/heval99/Heval-Morphe-Patches/commit/76df8a5a76c3b738771c7bda738205dbb48348b0))
* **sofascore:** updated to version 26.10.19 ([30d7fbc](https://github.com/heval99/Heval-Morphe-Patches/commit/30d7fbc6bf83e94cfb8d89b9f0ce2dfa6208a243))
* **transfermarkt:** updated to version 4.3.3 ([e301b9f](https://github.com/heval99/Heval-Morphe-Patches/commit/e301b9fee5cdadd38d531dfd3309154be9abbcb7))
* **truecaller:** guard the toggle override and button swap inserts ([2986696](https://github.com/heval99/Heval-Morphe-Patches/commit/2986696e636bdca368bc01f8881904e7ce86f580))
* **wsj:** updated to version 15.12.0.42675 ([d79455d](https://github.com/heval99/Heval-Morphe-Patches/commit/d79455d1e1ac5b897e479b845a4c785dfa600220))
* **ztnnotepad:** updated to version 5.4.4.19080 ([374daa5](https://github.com/heval99/Heval-Morphe-Patches/commit/374daa5487b07bb0019fde7aba915483cb7d1d58))

### ✨ New Features

* **bbcnews:** add Disable ads ([141a7e3](https://github.com/heval99/Heval-Morphe-Patches/commit/141a7e352be54799bfce62fc44d0b1a431428a7e))
* **bold:** add Disable ads ([f67b7e8](https://github.com/heval99/Heval-Morphe-Patches/commit/f67b7e8a2ab128753ffe728014de75de43de1588))
* **bookly:** add Enable Premium ([003bd73](https://github.com/heval99/Heval-Morphe-Patches/commit/003bd73a37807cbb4a8c663844e140095ae9c4ce))
* **droidcam:** add Disable ads ([cac5896](https://github.com/heval99/Heval-Morphe-Patches/commit/cac5896b13d1d3e7181bb4a519e8321b057c3f42))
* **drtv:** add DRTV with Disable telemetry, Auto skip intro and Allow free rotation ([90ebdc3](https://github.com/heval99/Heval-Morphe-Patches/commit/90ebdc32905328811ac37ed0675b27153f777d0f))
* **firefoxfocus:** add Dark Reader to the Extensions manager ([9ff4e33](https://github.com/heval99/Heval-Morphe-Patches/commit/9ff4e334cb0a7f3907da41e4e2cce329aa78799a)), closes [#86](https://github.com/heval99/Heval-Morphe-Patches/issues/86)
* **forzafootball:** add Enable Premium and Spoof signature ([ede1069](https://github.com/heval99/Heval-Morphe-Patches/commit/ede10698e2ae75449f9a36e8c54f9b122dcec766))
* **forzafootball:** add Forza Football with Disable ads, Disable telemetry and Hide betting content ([dc4364c](https://github.com/heval99/Heval-Morphe-Patches/commit/dc4364c26e97506f90595eed49a385fea97898e4))
* **fotmob:** add Use system font ([386ad92](https://github.com/heval99/Heval-Morphe-Patches/commit/386ad92a422ec244a711de6448dd6ec04a20a772))
* **mango:** add Enable Premium and Disable license check ([4284a0e](https://github.com/heval99/Heval-Morphe-Patches/commit/4284a0e051d6ebcedc75e6ad2eaf2476e9ef5caf))
* **minimalist:** add Enable Premium ([18a3502](https://github.com/heval99/Heval-Morphe-Patches/commit/18a35020267ad6d4b2d903f4faa4b73753932fd5))
* **niagara:** add Disable telemetry ([1a73271](https://github.com/heval99/Heval-Morphe-Patches/commit/1a732717b073c9e6a28480213fd33a99e447b21a))
* **niagara:** add Enable Premium ([e2232e2](https://github.com/heval99/Heval-Morphe-Patches/commit/e2232e298864aaf99b338a8b0cd575729d3106da))
* **rarecam:** add Enable Premium and Disable license check ([da768d3](https://github.com/heval99/Heval-Morphe-Patches/commit/da768d32dd039049d358752f62073ebf230e5d3e))
* **rtenews:** add Disable ads ([e61fbb1](https://github.com/heval99/Heval-Morphe-Patches/commit/e61fbb1f013e3d0e571426e07516b694b55c4da5))
* **structured:** add Enable Premium and Disable license check ([43061f4](https://github.com/heval99/Heval-Morphe-Patches/commit/43061f4748a2f14e2520dcb633a2fc5e5fd3cb41))
* **taskito:** add Enable Premium ([219ae80](https://github.com/heval99/Heval-Morphe-Patches/commit/219ae803e57398f9a7908fbbd049f111cdabca52))
* **taskito:** add Hide Premium tab ([6ec0fdc](https://github.com/heval99/Heval-Morphe-Patches/commit/6ec0fdc182a1f3112c06636ca7b27b41e49373ac))
* **timetune:** add Enable Premium ([b927dde](https://github.com/heval99/Heval-Morphe-Patches/commit/b927dde1262472c5da2f6cda777ee0c9a591db1d))
* **truecaller:** add Disable call button haptics ([8843842](https://github.com/heval99/Heval-Morphe-Patches/commit/88438423400adff7f1da257776d091815dd9aad4))
* **truecaller:** add Hide frequently called contacts and Hide important senders ([d75b3e2](https://github.com/heval99/Heval-Morphe-Patches/commit/d75b3e248fcfa4c54ba795570ccf7bbae441ed6e))
* **truecaller:** add Swap call answer and decline buttons, updated to version 26.42.5 ([e5866d2](https://github.com/heval99/Heval-Morphe-Patches/commit/e5866d280b601b512205cb2a52ffb4bb23fd8681))
* **upnote:** add Enable Premium ([96b44ec](https://github.com/heval99/Heval-Morphe-Patches/commit/96b44ec454894dbac74e419386cd2e89b7ebeeb2))
* **viaplay:** add Viaplay with Disable telemetry and Skip ads ([f8b8b5c](https://github.com/heval99/Heval-Morphe-Patches/commit/f8b8b5cc1abc096e0556342996443cd129df37b8))
* **wemuslim:** add Hide feed clutter ([7faa5f1](https://github.com/heval99/Heval-Morphe-Patches/commit/7faa5f1bbc729f478cb680e7f0d276b05404f095)), closes [#93](https://github.com/heval99/Heval-Morphe-Patches/issues/93)

## [2.1.0-dev.6](https://github.com/heval99/Heval-Morphe-Patches/compare/v2.1.0-dev.5...v2.1.0-dev.6) (2026-11-02)

### 🐛 Bug Fixes

* **fotmob:** correct the 240.17974 versionCode ([0bc1de4](https://github.com/heval99/Heval-Morphe-Patches/commit/0bc1de42066de10e55537e6337f0d558305b7322))
* **truecaller:** guard the toggle override and button swap inserts ([2986696](https://github.com/heval99/Heval-Morphe-Patches/commit/2986696e636bdca368bc01f8881904e7ce86f580))

### ✨ New Features

* **fotmob:** add Use system font ([386ad92](https://github.com/heval99/Heval-Morphe-Patches/commit/386ad92a422ec244a711de6448dd6ec04a20a772))
* **taskito:** add Hide Premium tab ([6ec0fdc](https://github.com/heval99/Heval-Morphe-Patches/commit/6ec0fdc182a1f3112c06636ca7b27b41e49373ac))
* **truecaller:** add Disable call button haptics ([8843842](https://github.com/heval99/Heval-Morphe-Patches/commit/88438423400adff7f1da257776d091815dd9aad4))
* **truecaller:** add Swap call answer and decline buttons, updated to version 26.42.5 ([e5866d2](https://github.com/heval99/Heval-Morphe-Patches/commit/e5866d280b601b512205cb2a52ffb4bb23fd8681))

## [2.1.0-dev.5](https://github.com/heval99/Heval-Morphe-Patches/compare/v2.1.0-dev.4...v2.1.0-dev.5) (2026-10-30)

### 🐛 Bug Fixes

* **aquamail:** updated to version 2.8.1 ([0c4f1bf](https://github.com/heval99/Heval-Morphe-Patches/commit/0c4f1bf3607b6b84c9419d720474737d713ae6b8))
* **bluemail:** updated to version 2.2.418 ([c0466e8](https://github.com/heval99/Heval-Morphe-Patches/commit/c0466e816d23ffc43c5c6d2a9827938a7aa88566))
* **easynotes:** updated to version 1.3.65.1019 ([08e253f](https://github.com/heval99/Heval-Morphe-Patches/commit/08e253f5779654654b45edef33dc2d06f3a7f3eb))
* **hyperion:** updated to version 2.2.14 ([a6ee2e5](https://github.com/heval99/Heval-Morphe-Patches/commit/a6ee2e5222424026a077cb1001627de665435b8a))
* **livescore:** updated to version 10.4 ([8815de9](https://github.com/heval99/Heval-Morphe-Patches/commit/8815de9f63ae83d32ec095cc3b596c42d66c7960))
* **moneycontrol:** updated to version 14.6.3.RC0 ([378cfb4](https://github.com/heval99/Heval-Morphe-Patches/commit/378cfb417b73fda5ef070287d63e3000520792e6))
* **onecricket:** updated to version 26.10.01 ([06a6eb2](https://github.com/heval99/Heval-Morphe-Patches/commit/06a6eb22f6a6474385d2ba659825225131811d2e))
* **rarecam:** updated to version 1.0.92 ([07ec9ae](https://github.com/heval99/Heval-Morphe-Patches/commit/07ec9ae76c3cd2d42c6c19955702e27305be0cc2))
* **ztnnotepad:** updated to version 5.4.4.19080 ([374daa5](https://github.com/heval99/Heval-Morphe-Patches/commit/374daa5487b07bb0019fde7aba915483cb7d1d58))

## [2.1.0-dev.4](https://github.com/heval99/Heval-Morphe-Patches/compare/v2.1.0-dev.3...v2.1.0-dev.4) (2026-10-29)

### 🐛 Bug Fixes

* **besoccer:** updated to version 6.7.0 ([b7f97c0](https://github.com/heval99/Heval-Morphe-Patches/commit/b7f97c052d368f094cb0364e794aa5953abe736f))
* **bleacherreport:** updated to version 11.13.0.39 ([4ee772c](https://github.com/heval99/Heval-Morphe-Patches/commit/4ee772c59f889a2573512af76067eb443149ae14))
* **hevy:** updated to version 3.2.4 ([b6bbfcb](https://github.com/heval99/Heval-Morphe-Patches/commit/b6bbfcbdc777474637dc3878d2008d8a10b3f46e))

### ✨ New Features

* **bold:** add Disable ads ([f67b7e8](https://github.com/heval99/Heval-Morphe-Patches/commit/f67b7e8a2ab128753ffe728014de75de43de1588))

## [2.1.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v2.1.0-dev.2...v2.1.0-dev.3) (2026-10-29)

### 🐛 Bug Fixes

* **365scores:** updated to version 14.9.8 ([27cb747](https://github.com/heval99/Heval-Morphe-Patches/commit/27cb747ff5fbb4627742ed6641249e0ef5fd4393))
* **brave:** updated to version 1.98.62 ([caddfd6](https://github.com/heval99/Heval-Morphe-Patches/commit/caddfd64c5ad89e2e90d058b8839d3be98976f38))
* **crex:** updated to version 26.10.09 ([71fdb1d](https://github.com/heval99/Heval-Morphe-Patches/commit/71fdb1d385635f7282734d42bee43bf8dfa3d88a))
* **easylauncher:** updated to version 1.10.29 ([4a9e440](https://github.com/heval99/Heval-Morphe-Patches/commit/4a9e44023553c152ee1e7ecb4f29739e3fec533a))
* **expertplayer:** updated to version 11.4.0 ([e1f9090](https://github.com/heval99/Heval-Morphe-Patches/commit/e1f909071a69386c533c98ba695f6d5dd1274d50))
* **fotmob:** updated to version 240.17974.20261023 ([2c525a3](https://github.com/heval99/Heval-Morphe-Patches/commit/2c525a3b0ea64e39047f84eeeb6671980d7cef94))
* **myfitnesspal:** updated to version 26.43.0 ([10739c5](https://github.com/heval99/Heval-Morphe-Patches/commit/10739c570e973cac7f4cb09a8fd20cf877a75e53))
* **shazam:** updated to version 16.65.0-261022 ([76df8a5](https://github.com/heval99/Heval-Morphe-Patches/commit/76df8a5a76c3b738771c7bda738205dbb48348b0))
* **sofascore:** updated to version 26.10.19 ([30d7fbc](https://github.com/heval99/Heval-Morphe-Patches/commit/30d7fbc6bf83e94cfb8d89b9f0ce2dfa6208a243))
* **transfermarkt:** updated to version 4.3.3 ([e301b9f](https://github.com/heval99/Heval-Morphe-Patches/commit/e301b9fee5cdadd38d531dfd3309154be9abbcb7))
* **wsj:** updated to version 15.12.0.42675 ([d79455d](https://github.com/heval99/Heval-Morphe-Patches/commit/d79455d1e1ac5b897e479b845a4c785dfa600220))

### ✨ New Features

* **bbcnews:** add Disable ads ([141a7e3](https://github.com/heval99/Heval-Morphe-Patches/commit/141a7e352be54799bfce62fc44d0b1a431428a7e))
* **drtv:** add DRTV with Disable telemetry, Auto skip intro and Allow free rotation ([90ebdc3](https://github.com/heval99/Heval-Morphe-Patches/commit/90ebdc32905328811ac37ed0675b27153f777d0f))
* **taskito:** add Enable Premium ([219ae80](https://github.com/heval99/Heval-Morphe-Patches/commit/219ae803e57398f9a7908fbbd049f111cdabca52))
* **timetune:** add Enable Premium ([b927dde](https://github.com/heval99/Heval-Morphe-Patches/commit/b927dde1262472c5da2f6cda777ee0c9a591db1d))
* **viaplay:** add Viaplay with Disable telemetry and Skip ads ([f8b8b5c](https://github.com/heval99/Heval-Morphe-Patches/commit/f8b8b5cc1abc096e0556342996443cd129df37b8))

## [2.1.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v2.1.0-dev.1...v2.1.0-dev.2) (2026-10-28)

### ✨ New Features

* **bookly:** add Enable Premium ([003bd73](https://github.com/heval99/Heval-Morphe-Patches/commit/003bd73a37807cbb4a8c663844e140095ae9c4ce))
* **droidcam:** add Disable ads ([cac5896](https://github.com/heval99/Heval-Morphe-Patches/commit/cac5896b13d1d3e7181bb4a519e8321b057c3f42))
* **forzafootball:** add Enable Premium and Spoof signature ([ede1069](https://github.com/heval99/Heval-Morphe-Patches/commit/ede10698e2ae75449f9a36e8c54f9b122dcec766))
* **forzafootball:** add Forza Football with Disable ads, Disable telemetry and Hide betting content ([dc4364c](https://github.com/heval99/Heval-Morphe-Patches/commit/dc4364c26e97506f90595eed49a385fea97898e4))
* **mango:** add Enable Premium and Disable license check ([4284a0e](https://github.com/heval99/Heval-Morphe-Patches/commit/4284a0e051d6ebcedc75e6ad2eaf2476e9ef5caf))
* **minimalist:** add Enable Premium ([18a3502](https://github.com/heval99/Heval-Morphe-Patches/commit/18a35020267ad6d4b2d903f4faa4b73753932fd5))
* **niagara:** add Disable telemetry ([1a73271](https://github.com/heval99/Heval-Morphe-Patches/commit/1a732717b073c9e6a28480213fd33a99e447b21a))
* **niagara:** add Enable Premium ([e2232e2](https://github.com/heval99/Heval-Morphe-Patches/commit/e2232e298864aaf99b338a8b0cd575729d3106da))
* **rarecam:** add Enable Premium and Disable license check ([da768d3](https://github.com/heval99/Heval-Morphe-Patches/commit/da768d32dd039049d358752f62073ebf230e5d3e))
* **rtenews:** add Disable ads ([e61fbb1](https://github.com/heval99/Heval-Morphe-Patches/commit/e61fbb1f013e3d0e571426e07516b694b55c4da5))
* **structured:** add Enable Premium and Disable license check ([43061f4](https://github.com/heval99/Heval-Morphe-Patches/commit/43061f4748a2f14e2520dcb633a2fc5e5fd3cb41))
* **upnote:** add Enable Premium ([96b44ec](https://github.com/heval99/Heval-Morphe-Patches/commit/96b44ec454894dbac74e419386cd2e89b7ebeeb2))
* **wemuslim:** add Hide feed clutter ([7faa5f1](https://github.com/heval99/Heval-Morphe-Patches/commit/7faa5f1bbc729f478cb680e7f0d276b05404f095)), closes [#93](https://github.com/heval99/Heval-Morphe-Patches/issues/93)

## [2.1.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v2.0.0...v2.1.0-dev.1) (2026-10-26)

### ✨ New Features

* **firefoxfocus:** add Dark Reader to the Extensions manager ([9ff4e33](https://github.com/heval99/Heval-Morphe-Patches/commit/9ff4e334cb0a7f3907da41e4e2cce329aa78799a)), closes [#86](https://github.com/heval99/Heval-Morphe-Patches/issues/86)
* **truecaller:** add Hide frequently called contacts and Hide important senders ([d75b3e2](https://github.com/heval99/Heval-Morphe-Patches/commit/d75b3e248fcfa4c54ba795570ccf7bbae441ed6e))

## [2.0.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.19.0...v2.0.0) (2026-10-26)

### ⚠ BREAKING CHANGES

* the patch bundle is built for Morphe patcher 2.0.0 and needs Morphe Manager 2.0 or newer. Manager 1.x shows "Update Morphe" and offers no patches from it.

Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>

### 🐛 Bug Fixes

* **bizcal:** updated to version 2.55.8 ([521d432](https://github.com/heval99/Heval-Morphe-Patches/commit/521d4326f6a490b3758ada23370ca9b010859a0a))
* **boxbox:** updated to version 5.4.18 ([c877fa9](https://github.com/heval99/Heval-Morphe-Patches/commit/c877fa93fb996057df29e7019819c753530fb9f4))
* **castbox:** updated to version 11.27.0 ([3fc3a20](https://github.com/heval99/Heval-Morphe-Patches/commit/3fc3a20d55237ddc553a74d03f48b6d48a2c52ca))
* **duplila:** updated to version 5.3 ([39b8a66](https://github.com/heval99/Heval-Morphe-Patches/commit/39b8a661f9a95733b7a9b2dfcbd9b72e1bfbd581))
* **easynotes:** updated to version 1.3.64.0929 ([986d0bb](https://github.com/heval99/Heval-Morphe-Patches/commit/986d0bb2e462590da72882981513546c3802d34a))
* **expertplayer:** updated to version 11.3.0 ([68e648c](https://github.com/heval99/Heval-Morphe-Patches/commit/68e648cbe7c786419afed0963f8c6e4cc0a2b5be))
* **fairemail:** updated to version 1.2339 ([747ae1c](https://github.com/heval99/Heval-Morphe-Patches/commit/747ae1c747d32e8ab9217649ba7f825a31d5e93b))
* **firefoxfocus:** updated to version 158.0.2 ([0863135](https://github.com/heval99/Heval-Morphe-Patches/commit/0863135f38bb1246bcf56efc309d160df9aa762e))
* **firefox:** updated to version 158.0.2 ([3ec1bb4](https://github.com/heval99/Heval-Morphe-Patches/commit/3ec1bb41d8496ca2c060fc336ad5bbf6d9b4c146))
* **fishbuddy:** updated to version 11.0.137 ([110bd94](https://github.com/heval99/Heval-Morphe-Patches/commit/110bd94f356d6a7b292be309c1f5dc665b090782))
* **fishingpoints:** updated to version 4.8.0 ([a6d15e6](https://github.com/heval99/Heval-Morphe-Patches/commit/a6d15e6ca0d024188579389faa891b14afe9fefa))
* **guardian:** updated to version 6.239.23439 ([1bcba2d](https://github.com/heval99/Heval-Morphe-Patches/commit/1bcba2de3afbec21134bbcf6558cb6d51f11291b))
* **hevy:** updated to version 3.2.2 ([cc164d3](https://github.com/heval99/Heval-Morphe-Patches/commit/cc164d32298f5b2376e4fea058a95296ac3007ca))
* **hyperion:** updated to version 2.2.13 ([abbad99](https://github.com/heval99/Heval-Morphe-Patches/commit/abbad99b2ecd98f9f37f0ca3d4faf5c9c0c741f8))
* **librepods:** updated to version 1.0.4-play ([7ba76bc](https://github.com/heval99/Heval-Morphe-Patches/commit/7ba76bcc328fdae94acf722e8a0071503306b54e))
* **luckyclick:** updated to version 4.8 ([c09c4a2](https://github.com/heval99/Heval-Morphe-Patches/commit/c09c4a283fdf58fa23a71bef782204cfdee3019a))
* **mailcom:** updated to version 9.19.0 ([b5e40aa](https://github.com/heval99/Heval-Morphe-Patches/commit/b5e40aa3994d9a6b1418c36733283747e1f77fa8))
* **moonreader:** updated to version 10.8 ([27676c3](https://github.com/heval99/Heval-Morphe-Patches/commit/27676c3b9c29a00244c9dd45474f8c08db04b83c))
* **myfitnesspal:** updated to version 26.42.0 ([08c8657](https://github.com/heval99/Heval-Morphe-Patches/commit/08c8657863cc7e35508b0193682570340e78aed6))
* **pimusicplayer:** updated to version 3.2.1.0_release_1 ([8127bb6](https://github.com/heval99/Heval-Morphe-Patches/commit/8127bb676d999d9059728b90959181e3d71cf999))
* **prolauncher:** updated to version v2.4.3 ([4aca22c](https://github.com/heval99/Heval-Morphe-Patches/commit/4aca22cbf1bf8b512f3e898b5a8603463e70daa2))
* **wsj:** updated to version 15.11.0.42207 ([15b449c](https://github.com/heval99/Heval-Morphe-Patches/commit/15b449c7d8b446c9de3ed777cfa84aab38ebdb57))

### ✨ New Features

* declare the original signing certificate for each supported app ([05440e3](https://github.com/heval99/Heval-Morphe-Patches/commit/05440e3ad5d64d3b27071fa4d1e6c6e094579add))
* **truecaller:** add Hide call log filters ([c04df74](https://github.com/heval99/Heval-Morphe-Patches/commit/c04df74b57938d05dfb5fd6c1dd51b1f65748b9c)), closes [#76](https://github.com/heval99/Heval-Morphe-Patches/issues/76)
* upgrade to Morphe patcher 2.0.0 ([6c0d665](https://github.com/heval99/Heval-Morphe-Patches/commit/6c0d66554de55e0acb64243632d14fcfcf20d8c7))

## [2.0.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v2.0.0-dev.2...v2.0.0-dev.3) (2026-10-25)

### 🐛 Bug Fixes

* **fairemail:** updated to version 1.2339 ([747ae1c](https://github.com/heval99/Heval-Morphe-Patches/commit/747ae1c747d32e8ab9217649ba7f825a31d5e93b))
* **firefoxfocus:** updated to version 158.0.2 ([0863135](https://github.com/heval99/Heval-Morphe-Patches/commit/0863135f38bb1246bcf56efc309d160df9aa762e))
* **firefox:** updated to version 158.0.2 ([3ec1bb4](https://github.com/heval99/Heval-Morphe-Patches/commit/3ec1bb41d8496ca2c060fc336ad5bbf6d9b4c146))
* **guardian:** updated to version 6.239.23439 ([1bcba2d](https://github.com/heval99/Heval-Morphe-Patches/commit/1bcba2de3afbec21134bbcf6558cb6d51f11291b))
* **hevy:** updated to version 3.2.2 ([cc164d3](https://github.com/heval99/Heval-Morphe-Patches/commit/cc164d32298f5b2376e4fea058a95296ac3007ca))
* **luckyclick:** updated to version 4.8 ([c09c4a2](https://github.com/heval99/Heval-Morphe-Patches/commit/c09c4a283fdf58fa23a71bef782204cfdee3019a))
* **myfitnesspal:** updated to version 26.42.0 ([08c8657](https://github.com/heval99/Heval-Morphe-Patches/commit/08c8657863cc7e35508b0193682570340e78aed6))
* **wsj:** updated to version 15.11.0.42207 ([15b449c](https://github.com/heval99/Heval-Morphe-Patches/commit/15b449c7d8b446c9de3ed777cfa84aab38ebdb57))

### ✨ New Features

* declare the original signing certificate for each supported app ([05440e3](https://github.com/heval99/Heval-Morphe-Patches/commit/05440e3ad5d64d3b27071fa4d1e6c6e094579add))

## [2.0.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v2.0.0-dev.1...v2.0.0-dev.2) (2026-10-25)

### 🐛 Bug Fixes

* **bizcal:** updated to version 2.55.8 ([521d432](https://github.com/heval99/Heval-Morphe-Patches/commit/521d4326f6a490b3758ada23370ca9b010859a0a))
* **boxbox:** updated to version 5.4.18 ([c877fa9](https://github.com/heval99/Heval-Morphe-Patches/commit/c877fa93fb996057df29e7019819c753530fb9f4))
* **castbox:** updated to version 11.27.0 ([3fc3a20](https://github.com/heval99/Heval-Morphe-Patches/commit/3fc3a20d55237ddc553a74d03f48b6d48a2c52ca))
* **duplila:** updated to version 5.3 ([39b8a66](https://github.com/heval99/Heval-Morphe-Patches/commit/39b8a661f9a95733b7a9b2dfcbd9b72e1bfbd581))
* **easynotes:** updated to version 1.3.64.0929 ([986d0bb](https://github.com/heval99/Heval-Morphe-Patches/commit/986d0bb2e462590da72882981513546c3802d34a))
* **expertplayer:** updated to version 11.3.0 ([68e648c](https://github.com/heval99/Heval-Morphe-Patches/commit/68e648cbe7c786419afed0963f8c6e4cc0a2b5be))
* **fishbuddy:** updated to version 11.0.137 ([110bd94](https://github.com/heval99/Heval-Morphe-Patches/commit/110bd94f356d6a7b292be309c1f5dc665b090782))
* **fishingpoints:** updated to version 4.8.0 ([a6d15e6](https://github.com/heval99/Heval-Morphe-Patches/commit/a6d15e6ca0d024188579389faa891b14afe9fefa))
* **hyperion:** updated to version 2.2.13 ([abbad99](https://github.com/heval99/Heval-Morphe-Patches/commit/abbad99b2ecd98f9f37f0ca3d4faf5c9c0c741f8))
* **mailcom:** updated to version 9.19.0 ([b5e40aa](https://github.com/heval99/Heval-Morphe-Patches/commit/b5e40aa3994d9a6b1418c36733283747e1f77fa8))
* **moonreader:** updated to version 10.8 ([27676c3](https://github.com/heval99/Heval-Morphe-Patches/commit/27676c3b9c29a00244c9dd45474f8c08db04b83c))
* **pimusicplayer:** updated to version 3.2.1.0_release_1 ([8127bb6](https://github.com/heval99/Heval-Morphe-Patches/commit/8127bb676d999d9059728b90959181e3d71cf999))
* **prolauncher:** updated to version v2.4.3 ([4aca22c](https://github.com/heval99/Heval-Morphe-Patches/commit/4aca22cbf1bf8b512f3e898b5a8603463e70daa2))

### ✨ New Features

* **truecaller:** add Hide call log filters ([c04df74](https://github.com/heval99/Heval-Morphe-Patches/commit/c04df74b57938d05dfb5fd6c1dd51b1f65748b9c)), closes [#76](https://github.com/heval99/Heval-Morphe-Patches/issues/76)

## [2.0.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.19.0...v2.0.0-dev.1) (2026-10-24)

### ⚠ BREAKING CHANGES

* the patch bundle is built for Morphe patcher 2.0.0 and needs Morphe Manager 2.0 or newer. Manager 1.x shows "Update Morphe" and offers no patches from it.

Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>

### 🐛 Bug Fixes

* **librepods:** updated to version 1.0.4-play ([7ba76bc](https://github.com/heval99/Heval-Morphe-Patches/commit/7ba76bcc328fdae94acf722e8a0071503306b54e))

### ✨ New Features

* upgrade to Morphe patcher 2.0.0 ([6c0d665](https://github.com/heval99/Heval-Morphe-Patches/commit/6c0d66554de55e0acb64243632d14fcfcf20d8c7))

## [1.19.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.18.0...v1.19.0) (2026-10-24)

### 🐛 Bug Fixes

* **433:** updated to version 2.3.585 ([a4d7912](https://github.com/heval99/Heval-Morphe-Patches/commit/a4d791255a12f0375237543a2275fa237605018e))
* **eurosport:** updated to version 8.34.1 ([3c829a8](https://github.com/heval99/Heval-Morphe-Patches/commit/3c829a8122eb4bc8f5ef0c6e78d730850778c29c))
* **iptv:** remove IPTV support ([8265916](https://github.com/heval99/Heval-Morphe-Patches/commit/826591660af4c1834a252cf43a71d76d92c522e8))
* **lequipe:** updated to version 10.70.0 ([33592da](https://github.com/heval99/Heval-Morphe-Patches/commit/33592da7f158443aad4ad5222c824d5a889eeddf))
* match partial fingerprint strings by prefix or substring ([015c619](https://github.com/heval99/Heval-Morphe-Patches/commit/015c6191e1b2ba12c37b6f47e60d361f2655fb99))
* **nativecamera:** updated to version 1.4.5 ([4e0b922](https://github.com/heval99/Heval-Morphe-Patches/commit/4e0b922824abe8218bc1f3aeff9ea1882cce7c06))
* **onefootball:** remove more in-feed ads ([00f7109](https://github.com/heval99/Heval-Morphe-Patches/commit/00f71094e06913c5ea049d3f8072a41b6f1717d7))
* **onefootball:** updated to version 15.147.0 ([0d82f24](https://github.com/heval99/Heval-Morphe-Patches/commit/0d82f24c26e3a9f5650fe1bea7f3cbda432cce5a))
* **osmand:** updated to version 5.4.11 ([df6a7d7](https://github.com/heval99/Heval-Morphe-Patches/commit/df6a7d7734ffb0ee83fc9964adc5fcc3049ad472)), closes [#79](https://github.com/heval99/Heval-Morphe-Patches/issues/79)
* **shazam:** updated to version 16.64.0-261015 ([17d58c1](https://github.com/heval99/Heval-Morphe-Patches/commit/17d58c1825fe5781eee1a0812c641166f9d20aaf))
* shorten patch descriptions ([9915181](https://github.com/heval99/Heval-Morphe-Patches/commit/99151812a30ac5cc0485fb43081a8c800c6ede01))
* **truecaller:** stop Enable Premium from crashing the Premium tab ([#77](https://github.com/heval99/Heval-Morphe-Patches/issues/77)) ([e7204ab](https://github.com/heval99/Heval-Morphe-Patches/commit/e7204ab536dfbddb2872b3971c8868db89eba70b))
* **yahoosports:** updated to version 12.26.1 ([e152d3f](https://github.com/heval99/Heval-Morphe-Patches/commit/e152d3fb2d60c08bcc7a7ffc11c899b60668cca8))

### ✨ New Features

* **brave:** updated to version 1.98.60 ([17b1d43](https://github.com/heval99/Heval-Morphe-Patches/commit/17b1d431ec64315e834bf697a9630d5593e1a825))
* **fotmob:** updated to version 239.17834.20261016, add Disable ads, Disable telemetry, Hide betting content, Disable rating prompts and Disable FotMob+ promo popup ([4ba1b8f](https://github.com/heval99/Heval-Morphe-Patches/commit/4ba1b8f920a1d29ab5234d5045fd0c002f3e8aeb))
* **sofascore:** updated to version 26.10.12, skip ad SDK start-up and disable more telemetry ([f25778e](https://github.com/heval99/Heval-Morphe-Patches/commit/f25778eaa0d1364cb35143820c74b2fb28f172a7))
* **truecaller:** add Show caller number in call log ([2c4b44a](https://github.com/heval99/Heval-Morphe-Patches/commit/2c4b44aef5ff712f8a709c564b2465ea24a4adc3)), closes [#71](https://github.com/heval99/Heval-Morphe-Patches/issues/71)
* **truecaller:** updated to version 26.41.5, add Disable auto-launch, Disable nags, Hide promotions and Hide after-call screen for contacts ([ba478ac](https://github.com/heval99/Heval-Morphe-Patches/commit/ba478ac6fc743d0c341158baae040db34697e900))

## [1.19.0-dev.6](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.19.0-dev.5...v1.19.0-dev.6) (2026-10-24)

### 🐛 Bug Fixes

* **onefootball:** remove more in-feed ads ([00f7109](https://github.com/heval99/Heval-Morphe-Patches/commit/00f71094e06913c5ea049d3f8072a41b6f1717d7))
* **osmand:** updated to version 5.4.11 ([df6a7d7](https://github.com/heval99/Heval-Morphe-Patches/commit/df6a7d7734ffb0ee83fc9964adc5fcc3049ad472)), closes [#79](https://github.com/heval99/Heval-Morphe-Patches/issues/79)

## [1.19.0-dev.5](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.19.0-dev.4...v1.19.0-dev.5) (2026-10-23)

### 🐛 Bug Fixes

* **433:** updated to version 2.3.585 ([a4d7912](https://github.com/heval99/Heval-Morphe-Patches/commit/a4d791255a12f0375237543a2275fa237605018e))
* **eurosport:** updated to version 8.34.1 ([3c829a8](https://github.com/heval99/Heval-Morphe-Patches/commit/3c829a8122eb4bc8f5ef0c6e78d730850778c29c))
* **lequipe:** updated to version 10.70.0 ([33592da](https://github.com/heval99/Heval-Morphe-Patches/commit/33592da7f158443aad4ad5222c824d5a889eeddf))
* **nativecamera:** updated to version 1.4.5 ([4e0b922](https://github.com/heval99/Heval-Morphe-Patches/commit/4e0b922824abe8218bc1f3aeff9ea1882cce7c06))
* **onefootball:** updated to version 15.147.0 ([0d82f24](https://github.com/heval99/Heval-Morphe-Patches/commit/0d82f24c26e3a9f5650fe1bea7f3cbda432cce5a))
* **shazam:** updated to version 16.64.0-261015 ([17d58c1](https://github.com/heval99/Heval-Morphe-Patches/commit/17d58c1825fe5781eee1a0812c641166f9d20aaf))
* **truecaller:** stop Enable Premium from crashing the Premium tab ([#77](https://github.com/heval99/Heval-Morphe-Patches/issues/77)) ([e7204ab](https://github.com/heval99/Heval-Morphe-Patches/commit/e7204ab536dfbddb2872b3971c8868db89eba70b))

## [1.19.0-dev.4](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.19.0-dev.3...v1.19.0-dev.4) (2026-10-23)

### 🐛 Bug Fixes

* **yahoosports:** updated to version 12.26.1 ([e152d3f](https://github.com/heval99/Heval-Morphe-Patches/commit/e152d3fb2d60c08bcc7a7ffc11c899b60668cca8))

## [1.19.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.19.0-dev.2...v1.19.0-dev.3) (2026-10-23)

### 🐛 Bug Fixes

* **iptv:** remove IPTV support ([8265916](https://github.com/heval99/Heval-Morphe-Patches/commit/826591660af4c1834a252cf43a71d76d92c522e8))

### ✨ New Features

* **brave:** updated to version 1.98.60 ([17b1d43](https://github.com/heval99/Heval-Morphe-Patches/commit/17b1d431ec64315e834bf697a9630d5593e1a825))

## [1.19.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.19.0-dev.1...v1.19.0-dev.2) (2026-10-23)

### 🐛 Bug Fixes

* match partial fingerprint strings by prefix or substring ([015c619](https://github.com/heval99/Heval-Morphe-Patches/commit/015c6191e1b2ba12c37b6f47e60d361f2655fb99))

### ✨ New Features

* **truecaller:** add Show caller number in call log ([2c4b44a](https://github.com/heval99/Heval-Morphe-Patches/commit/2c4b44aef5ff712f8a709c564b2465ea24a4adc3)), closes [#71](https://github.com/heval99/Heval-Morphe-Patches/issues/71)

## [1.19.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.18.0...v1.19.0-dev.1) (2026-10-23)

### 🐛 Bug Fixes

* shorten patch descriptions ([9915181](https://github.com/heval99/Heval-Morphe-Patches/commit/99151812a30ac5cc0485fb43081a8c800c6ede01))

### ✨ New Features

* **fotmob:** updated to version 239.17834.20261016, add Disable ads, Disable telemetry, Hide betting content, Disable rating prompts and Disable FotMob+ promo popup ([4ba1b8f](https://github.com/heval99/Heval-Morphe-Patches/commit/4ba1b8f920a1d29ab5234d5045fd0c002f3e8aeb))
* **sofascore:** updated to version 26.10.12, skip ad SDK start-up and disable more telemetry ([f25778e](https://github.com/heval99/Heval-Morphe-Patches/commit/f25778eaa0d1364cb35143820c74b2fb28f172a7))
* **truecaller:** updated to version 26.41.5, add Disable auto-launch, Disable nags, Hide promotions and Hide after-call screen for contacts ([ba478ac](https://github.com/heval99/Heval-Morphe-Patches/commit/ba478ac6fc743d0c341158baae040db34697e900))

## [1.18.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.17.0...v1.18.0) (2026-10-22)

### 🐛 Bug Fixes

* **ads:** make Disable ads block what it promises in Castbox, Podcast Republic, Pi Music Player, BeSoccer, Expert Player and Moneycontrol ([40ac9d3](https://github.com/heval99/Heval-Morphe-Patches/commit/40ac9d3c3d730801d6ae3b39c01b3f3a219e7242))
* fail loudly on drift and harden GmsCore support ([7dd00a6](https://github.com/heval99/Heval-Morphe-Patches/commit/7dd00a6284a765eb924d40017e33cf3baf28ef32))
* **kakaotalk,line:** remove KakaoTalk and LINE support ([dd9dd18](https://github.com/heval99/Heval-Morphe-Patches/commit/dd9dd188ef4adbfb5597f779b4adff9d2100c2ab))
* keep only the latest verified version per app and correct the patch notes ([d0f5354](https://github.com/heval99/Heval-Morphe-Patches/commit/d0f5354314601b483cdf0007ded73092668f1ad6))
* **shazam:** open the Spotify login in a browser tab ([7075b7f](https://github.com/heval99/Heval-Morphe-Patches/commit/7075b7fe3815148b016ba8ac435f6020b90ba7a2)), closes [#62](https://github.com/heval99/Heval-Morphe-Patches/issues/62)
* **sofascore,shazam,brave,truecaller:** complete the telemetry, Web Discovery and server-backed premium gates ([8708913](https://github.com/heval99/Heval-Morphe-Patches/commit/8708913a197aba881423f7352f16847619762762))

### ✨ New Features

* **truecaller:** add Disable contact upload ([94b5eca](https://github.com/heval99/Heval-Morphe-Patches/commit/94b5ecaec85fcf23ac97302f4ea6ebf4b03231cb))
* **wemuslim:** add WeMuslim 3.5.4 support ([ef5b416](https://github.com/heval99/Heval-Morphe-Patches/commit/ef5b416ccd58b78a643e9d8fae74388a48013822))

## [1.18.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.17.1-dev.1...v1.18.0-dev.1) (2026-10-20)

### 🐛 Bug Fixes

* **shazam:** open the Spotify login in a browser tab ([7075b7f](https://github.com/heval99/Heval-Morphe-Patches/commit/7075b7fe3815148b016ba8ac435f6020b90ba7a2)), closes [#62](https://github.com/heval99/Heval-Morphe-Patches/issues/62)

### ✨ New Features

* **truecaller:** add Disable contact upload ([94b5eca](https://github.com/heval99/Heval-Morphe-Patches/commit/94b5ecaec85fcf23ac97302f4ea6ebf4b03231cb))
* **wemuslim:** add WeMuslim 3.5.4 support ([ef5b416](https://github.com/heval99/Heval-Morphe-Patches/commit/ef5b416ccd58b78a643e9d8fae74388a48013822))

## [1.17.1-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.17.0...v1.17.1-dev.1) (2026-10-19)

### 🐛 Bug Fixes

* **ads:** make Disable ads block what it promises in Castbox, Podcast Republic, Pi Music Player, BeSoccer, Expert Player and Moneycontrol ([40ac9d3](https://github.com/heval99/Heval-Morphe-Patches/commit/40ac9d3c3d730801d6ae3b39c01b3f3a219e7242))
* fail loudly on drift and harden GmsCore support ([7dd00a6](https://github.com/heval99/Heval-Morphe-Patches/commit/7dd00a6284a765eb924d40017e33cf3baf28ef32))
* **kakaotalk,line:** remove KakaoTalk and LINE support ([dd9dd18](https://github.com/heval99/Heval-Morphe-Patches/commit/dd9dd188ef4adbfb5597f779b4adff9d2100c2ab))
* keep only the latest verified version per app and correct the patch notes ([d0f5354](https://github.com/heval99/Heval-Morphe-Patches/commit/d0f5354314601b483cdf0007ded73092668f1ad6))
* **sofascore,shazam,brave,truecaller:** complete the telemetry, Web Discovery and server-backed premium gates ([8708913](https://github.com/heval99/Heval-Morphe-Patches/commit/8708913a197aba881423f7352f16847619762762))

## [1.17.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.16.0...v1.17.0) (2026-10-19)

### 🐛 Bug Fixes

* **crex:** updated to version 26.10.07 ([03ce448](https://github.com/heval99/Heval-Morphe-Patches/commit/03ce4481f36d885af07c99dc587c98728506259a))
* **futbin:** updated to version 27.08 ([18891a8](https://github.com/heval99/Heval-Morphe-Patches/commit/18891a89d5196e009ac737d6eb3d19a1db44ff86))
* **gmscore:** open the MicroG RE download page only once ([63c827a](https://github.com/heval99/Heval-Morphe-Patches/commit/63c827a882f240deaace92dab6226080d26cacb7))
* **livescore:** updated to version 10.3.2 ([d33304a](https://github.com/heval99/Heval-Morphe-Patches/commit/d33304a967d821433cbf43f1a69992efa5a90aa2))
* **onefootball:** updated to version 15.146.0 ([81026ec](https://github.com/heval99/Heval-Morphe-Patches/commit/81026ec1ba3440bc46e923c6ddd0a806af052b23))
* refuse injected smali that the patcher silently drops ([0469352](https://github.com/heval99/Heval-Morphe-Patches/commit/046935268ae452fd2e810c82b11221cc33ceec76))
* **scores365:** updated to version 14.9.7 ([8fbd146](https://github.com/heval99/Heval-Morphe-Patches/commit/8fbd1467b89722569e6c4cfd543927a7f70d2e14))
* **truecaller:** keep the classic call log swipe actions in Restore classic call log ([135f2c2](https://github.com/heval99/Heval-Morphe-Patches/commit/135f2c27545b1057a419f6431c89d4ba00d0f2e7))

### ✨ New Features

* **433:** add 433 2.3.548 patches ([1268c8e](https://github.com/heval99/Heval-Morphe-Patches/commit/1268c8e8c4c31b680a9a2fff3fac8a7b8c81fd4b))
* **bleacherreport:** add Bleacher Report 11.12.0.33 Disable ads, Disable telemetry and Hide betting content ([18422ac](https://github.com/heval99/Heval-Morphe-Patches/commit/18422acb154addb5b21117cfb04c398c68361ed2))
* **eurosport:** add Eurosport 8.33.0 patches ([62ef667](https://github.com/heval99/Heval-Morphe-Patches/commit/62ef6672b8655aa57b6154d372c9527cf8118ce0))
* **firefox:** add Firefox 158.0 Disable telemetry, Hide sponsored content, Enable about:config, Unlock secret settings, Hide promotional prompts and Keep background tabs loaded ([dcbca41](https://github.com/heval99/Heval-Morphe-Patches/commit/dcbca417b58101ffd97057530ed97fe2346a35c6))
* **firefoxfocus:** add Firefox Focus 158.0 Add-on support, Enable about:config, Disable telemetry, Disable rating prompts and Hide promotional prompts ([1063f7c](https://github.com/heval99/Heval-Morphe-Patches/commit/1063f7c30cdceb3d55316bd4fec29822dc91cdf6))
* **fotmob:** add GmsCore support and Spoof signature for Sign in with Google ([359439e](https://github.com/heval99/Heval-Morphe-Patches/commit/359439edfc54c34373e6ba4b5d229a7a866abb71)), closes [#64](https://github.com/heval99/Heval-Morphe-Patches/issues/64)
* **lequipe:** add L'Équipe 10.69.1 Disable ads (experimental) ([ee97422](https://github.com/heval99/Heval-Morphe-Patches/commit/ee97422cc98cab6441a92ac7948c989211bbe7dd))
* **mailcom:** add mail.com 9.18.3 patches ([4c3bff6](https://github.com/heval99/Heval-Morphe-Patches/commit/4c3bff67dc6d7936d9a0fc3e42a1e7f3f4c210ee))
* **shazam:** add Spoof signature with a Spotify connection fix, and GmsCore support ([e516725](https://github.com/heval99/Heval-Morphe-Patches/commit/e51672553bd2f72154d49b05165aad3c643f2a3c)), closes [#62](https://github.com/heval99/Heval-Morphe-Patches/issues/62)
* **sofascore:** updated to version 26.10.05, add Hide betting content and Disable rating prompts ([cc02918](https://github.com/heval99/Heval-Morphe-Patches/commit/cc029181a92039ee94b16200aea7075c4f6e93bb))
* **transfermarkt:** add Transfermarkt 4.3.2 Disable ads and Disable telemetry ([679e41c](https://github.com/heval99/Heval-Morphe-Patches/commit/679e41c1881ec33f153c7ccb8fb7799a9c4980c4))
* **truecaller:** add Hide business media, block the Offer Hub and more trackers, enable GmsCore support by default ([98bda12](https://github.com/heval99/Heval-Morphe-Patches/commit/98bda123c5bff2564bac0099d7ec9a6488233992))

## [1.17.0-dev.4](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.17.0-dev.3...v1.17.0-dev.4) (2026-10-18)

### 🐛 Bug Fixes

* **gmscore:** open the MicroG RE download page only once ([63c827a](https://github.com/heval99/Heval-Morphe-Patches/commit/63c827a882f240deaace92dab6226080d26cacb7))
* **truecaller:** keep the classic call log swipe actions in Restore classic call log ([135f2c2](https://github.com/heval99/Heval-Morphe-Patches/commit/135f2c27545b1057a419f6431c89d4ba00d0f2e7))

### ✨ New Features

* **fotmob:** add GmsCore support and Spoof signature for Sign in with Google ([359439e](https://github.com/heval99/Heval-Morphe-Patches/commit/359439edfc54c34373e6ba4b5d229a7a866abb71)), closes [#64](https://github.com/heval99/Heval-Morphe-Patches/issues/64)
* **shazam:** add Spoof signature with a Spotify connection fix, and GmsCore support ([e516725](https://github.com/heval99/Heval-Morphe-Patches/commit/e51672553bd2f72154d49b05165aad3c643f2a3c)), closes [#62](https://github.com/heval99/Heval-Morphe-Patches/issues/62)
* **truecaller:** add Hide business media, block the Offer Hub and more trackers, enable GmsCore support by default ([98bda12](https://github.com/heval99/Heval-Morphe-Patches/commit/98bda123c5bff2564bac0099d7ec9a6488233992))

## [1.17.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.17.0-dev.2...v1.17.0-dev.3) (2026-10-18)

### ✨ New Features

* **firefox:** add Firefox 158.0 Disable telemetry, Hide sponsored content, Enable about:config, Unlock secret settings, Hide promotional prompts and Keep background tabs loaded ([dcbca41](https://github.com/heval99/Heval-Morphe-Patches/commit/dcbca417b58101ffd97057530ed97fe2346a35c6))
* **firefoxfocus:** add Firefox Focus 158.0 Add-on support, Enable about:config, Disable telemetry, Disable rating prompts and Hide promotional prompts ([1063f7c](https://github.com/heval99/Heval-Morphe-Patches/commit/1063f7c30cdceb3d55316bd4fec29822dc91cdf6))

## [1.17.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.17.0-dev.1...v1.17.0-dev.2) (2026-10-17)

### ✨ New Features

* **bleacherreport:** add Bleacher Report 11.12.0.33 Disable ads, Disable telemetry and Hide betting content ([18422ac](https://github.com/heval99/Heval-Morphe-Patches/commit/18422acb154addb5b21117cfb04c398c68361ed2))
* **transfermarkt:** add Transfermarkt 4.3.2 Disable ads and Disable telemetry ([679e41c](https://github.com/heval99/Heval-Morphe-Patches/commit/679e41c1881ec33f153c7ccb8fb7799a9c4980c4))

## [1.17.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.16.0...v1.17.0-dev.1) (2026-10-17)

### 🐛 Bug Fixes

* **crex:** updated to version 26.10.07 ([03ce448](https://github.com/heval99/Heval-Morphe-Patches/commit/03ce4481f36d885af07c99dc587c98728506259a))
* **futbin:** updated to version 27.08 ([18891a8](https://github.com/heval99/Heval-Morphe-Patches/commit/18891a89d5196e009ac737d6eb3d19a1db44ff86))
* **livescore:** updated to version 10.3.2 ([d33304a](https://github.com/heval99/Heval-Morphe-Patches/commit/d33304a967d821433cbf43f1a69992efa5a90aa2))
* **onefootball:** updated to version 15.146.0 ([81026ec](https://github.com/heval99/Heval-Morphe-Patches/commit/81026ec1ba3440bc46e923c6ddd0a806af052b23))
* refuse injected smali that the patcher silently drops ([0469352](https://github.com/heval99/Heval-Morphe-Patches/commit/046935268ae452fd2e810c82b11221cc33ceec76))
* **scores365:** updated to version 14.9.7 ([8fbd146](https://github.com/heval99/Heval-Morphe-Patches/commit/8fbd1467b89722569e6c4cfd543927a7f70d2e14))

### ✨ New Features

* **433:** add 433 2.3.548 patches ([1268c8e](https://github.com/heval99/Heval-Morphe-Patches/commit/1268c8e8c4c31b680a9a2fff3fac8a7b8c81fd4b))
* **eurosport:** add Eurosport 8.33.0 patches ([62ef667](https://github.com/heval99/Heval-Morphe-Patches/commit/62ef6672b8655aa57b6154d372c9527cf8118ce0))
* **lequipe:** add L'Équipe 10.69.1 Disable ads (experimental) ([ee97422](https://github.com/heval99/Heval-Morphe-Patches/commit/ee97422cc98cab6441a92ac7948c989211bbe7dd))
* **mailcom:** add mail.com 9.18.3 patches ([4c3bff6](https://github.com/heval99/Heval-Morphe-Patches/commit/4c3bff67dc6d7936d9a0fc3e42a1e7f3f4c210ee))
* **sofascore:** updated to version 26.10.05, add Hide betting content and Disable rating prompts ([cc02918](https://github.com/heval99/Heval-Morphe-Patches/commit/cc029181a92039ee94b16200aea7075c4f6e93bb))

## [1.16.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.15.0...v1.16.0) (2026-10-17)

### 🐛 Bug Fixes

* **truecaller:** keep the navigation bar space when only Calls is left ([27b9ddd](https://github.com/heval99/Heval-Morphe-Patches/commit/27b9ddd75989caea7a292d9525d7e0e9bb588133)), closes [#61](https://github.com/heval99/Heval-Morphe-Patches/issues/61)

### ✨ New Features

* **digisport:** add Digi Sport 1.1.15 patches ([944cb56](https://github.com/heval99/Heval-Morphe-Patches/commit/944cb56fab3bbf01c24fe29e7ec3dac225f6badf)), closes [#58](https://github.com/heval99/Heval-Morphe-Patches/issues/58)
* **guardian:** add The Guardian 6.238.23405 patches ([1c66733](https://github.com/heval99/Heval-Morphe-Patches/commit/1c667335d98f0db0404faa419b0171f2d78ae747))
* **via:** add Via 7.3.3 Disable telemetry ([cbdac5e](https://github.com/heval99/Heval-Morphe-Patches/commit/cbdac5ea7be803a2ae5e71cb71e3642ac3f3c5d8))

## [1.16.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.16.0-dev.2...v1.16.0-dev.3) (2026-10-16)

### 🐛 Bug Fixes

* **truecaller:** keep the navigation bar space when only Calls is left ([27b9ddd](https://github.com/heval99/Heval-Morphe-Patches/commit/27b9ddd75989caea7a292d9525d7e0e9bb588133)), closes [#61](https://github.com/heval99/Heval-Morphe-Patches/issues/61)

## [1.16.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.16.0-dev.1...v1.16.0-dev.2) (2026-10-16)

### ✨ New Features

* **digisport:** add Digi Sport 1.1.15 patches ([944cb56](https://github.com/heval99/Heval-Morphe-Patches/commit/944cb56fab3bbf01c24fe29e7ec3dac225f6badf)), closes [#58](https://github.com/heval99/Heval-Morphe-Patches/issues/58)
* **guardian:** add The Guardian 6.238.23405 patches ([1c66733](https://github.com/heval99/Heval-Morphe-Patches/commit/1c667335d98f0db0404faa419b0171f2d78ae747))

## [1.16.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.15.0...v1.16.0-dev.1) (2026-10-16)

### ✨ New Features

* **via:** add Via 7.3.3 Disable telemetry ([cbdac5e](https://github.com/heval99/Heval-Morphe-Patches/commit/cbdac5ea7be803a2ae5e71cb71e3642ac3f3c5d8))

## [1.15.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.14.0...v1.15.0) (2026-10-16)

### 🐛 Bug Fixes

* harden Disable ads against ad SDK crashes in 11 apps ([d6e17bb](https://github.com/heval99/Heval-Morphe-Patches/commit/d6e17bb9f6146211069cd69566bbb1375f67fddb))
* **hevy:** updated to version 3.2.0 ([092c6ef](https://github.com/heval99/Heval-Morphe-Patches/commit/092c6ef0275e38d92b3e645a15dd6d39b8f0cd35))
* **linkedin:** remove LinkedIn support ([f0044d8](https://github.com/heval99/Heval-Morphe-Patches/commit/f0044d84eb4961435ddf5a85f457d1baa929e181))
* **livescore:** updated to version 10.3.1 ([6439887](https://github.com/heval99/Heval-Morphe-Patches/commit/643988786f4982237a989236fd27bb7e8cf6d28a))
* **simpleradio:** updated to version 6.3.0 ([c245318](https://github.com/heval99/Heval-Morphe-Patches/commit/c245318ad26864aa0ba3fadc962c419c1f742c2e))
* **truecaller:** updated to version 26.40.5; remove the Clone package option ([49cb619](https://github.com/heval99/Heval-Morphe-Patches/commit/49cb6193f7474f5237495b55b82fd99be401c145)), closes [#50](https://github.com/heval99/Heval-Morphe-Patches/issues/50)

### ✨ New Features

* add Brevent Enable Premium patch ([f5a0ea0](https://github.com/heval99/Heval-Morphe-Patches/commit/f5a0ea07bbe069bfd375edc4c08e604d8c1f79c1))
* add the Heval Controls in-app settings framework ([7975a99](https://github.com/heval99/Heval-Morphe-Patches/commit/7975a9955acef130cc3a3a01928a9a07ea875ada))
* **bizcal:** add Unlock Pro and Disable telemetry; updated to version 2.55.7 ([72fb2e3](https://github.com/heval99/Heval-Morphe-Patches/commit/72fb2e3a9dca14a94e43f0d80dfac2dbd6fef03d))
* **blescanner:** add BLE Scanner 4.8 Disable ads ([de9f93a](https://github.com/heval99/Heval-Morphe-Patches/commit/de9f93a4bc675b471494f093619ec0c48975979f))
* **bluetoothfinder:** add Bluetooth Scanner 1.9.3 Disable ads ([88a7ec0](https://github.com/heval99/Heval-Morphe-Patches/commit/88a7ec0b0b9639f5853f5d6ef85de52d74b7402b))
* **duplila:** add Duplila - Mirror Screen 5.1 patches ([219078a](https://github.com/heval99/Heval-Morphe-Patches/commit/219078a6ec1a7a8326a0fce1609da515dbf59a79))
* **hyperion:** add Hyperion Launcher 2.2.7 Enable Premium ([bacd35b](https://github.com/heval99/Heval-Morphe-Patches/commit/bacd35b71ef833cd5b687f062e339dcd66eb2151))
* **intervaltimer:** add Interval Timer 2.3.30 patches ([a55847e](https://github.com/heval99/Heval-Morphe-Patches/commit/a55847e57943c41b562416eaf1b72875bb9f13bf))
* **ircodefinder:** add IrCode Finder 14.17.0 (build 206) Disable ads ([5d0928e](https://github.com/heval99/Heval-Morphe-Patches/commit/5d0928e1972ed8c807a5fcb2f7a7049064fdb974))
* **linkedin:** add Heval Controls with a nav panel entry and Hide Puzzle Games ([7f69a25](https://github.com/heval99/Heval-Morphe-Patches/commit/7f69a25ada6ab858ecad774e782fd45f3f113a69))
* **luckyclick:** add LuckyClick 3.28 patches ([1cc29e3](https://github.com/heval99/Heval-Morphe-Patches/commit/1cc29e357f5810795b1428368c3332aa19bf856e))
* **moneycontrol:** add Moneycontrol 14.6.2 ad removal (experimental) ([38f1e84](https://github.com/heval99/Heval-Morphe-Patches/commit/38f1e846ea970d00d08f81e22d547cb532885414))
* **myfitnesspal:** block Datadog telemetry; updated to version 26.41.0 ([2e2d3b7](https://github.com/heval99/Heval-Morphe-Patches/commit/2e2d3b7331de5894ebb73e20f7a8082d9082c526))
* **prolauncher:** add Pro Launcher 2.4.2 Enable Premium ([9b031eb](https://github.com/heval99/Heval-Morphe-Patches/commit/9b031eb55cc658a843c9f8ceb9b352f641507b46))
* **truecaller:** add Fix T9 contact search and Hide Wear OS settings, hide the Settings Premium row ([374c23f](https://github.com/heval99/Heval-Morphe-Patches/commit/374c23fd9730b4ca78e49bf3488f27fb429a3cd3)), closes [#52](https://github.com/heval99/Heval-Morphe-Patches/issues/52) [#53](https://github.com/heval99/Heval-Morphe-Patches/issues/53)
* **truecaller:** Disable ads also hides the contacts Premium row and stops ad syncs ([d5af7ff](https://github.com/heval99/Heval-Morphe-Patches/commit/d5af7ff5952594ac0a48ca03bd8f22b038309457)), closes [#53](https://github.com/heval99/Heval-Morphe-Patches/issues/53)
* **truecaller:** remove the call-list Premium promo row; add Hide Messages tab ([06aaddb](https://github.com/heval99/Heval-Morphe-Patches/commit/06aaddbd6b1395cd75bdccbb2a32bba415f2bfb7)), closes [#53](https://github.com/heval99/Heval-Morphe-Patches/issues/53) [#53](https://github.com/heval99/Heval-Morphe-Patches/issues/53)
* **vesselfinder:** add VesselFinder 6.7.8 ad removal ([e4ed131](https://github.com/heval99/Heval-Morphe-Patches/commit/e4ed13137256b75c12311357dbe1cb2a003f3954))
* **wsj:** add The Wall Street Journal ad removal ([7e83ebb](https://github.com/heval99/Heval-Morphe-Patches/commit/7e83ebb2335d6136e913a59af93b6e2116677bae))
* **yahoosports:** add Yahoo Sports 12.10.3 Disable ads and Hide betting promotions ([ee0b59d](https://github.com/heval99/Heval-Morphe-Patches/commit/ee0b59d7d98601e0e77691c60ce909b75f06db73))

## [1.15.0-dev.12](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.15.0-dev.11...v1.15.0-dev.12) (2026-10-15)

### ✨ New Features

* **blescanner:** add BLE Scanner 4.8 Disable ads ([de9f93a](https://github.com/heval99/Heval-Morphe-Patches/commit/de9f93a4bc675b471494f093619ec0c48975979f))
* **bluetoothfinder:** add Bluetooth Scanner 1.9.3 Disable ads ([88a7ec0](https://github.com/heval99/Heval-Morphe-Patches/commit/88a7ec0b0b9639f5853f5d6ef85de52d74b7402b))
* **hyperion:** add Hyperion Launcher 2.2.7 Enable Premium ([bacd35b](https://github.com/heval99/Heval-Morphe-Patches/commit/bacd35b71ef833cd5b687f062e339dcd66eb2151))
* **ircodefinder:** add IrCode Finder 14.17.0 (build 206) Disable ads ([5d0928e](https://github.com/heval99/Heval-Morphe-Patches/commit/5d0928e1972ed8c807a5fcb2f7a7049064fdb974))
* **prolauncher:** add Pro Launcher 2.4.2 Enable Premium ([9b031eb](https://github.com/heval99/Heval-Morphe-Patches/commit/9b031eb55cc658a843c9f8ceb9b352f641507b46))
* **yahoosports:** add Yahoo Sports 12.10.3 Disable ads and Hide betting promotions ([ee0b59d](https://github.com/heval99/Heval-Morphe-Patches/commit/ee0b59d7d98601e0e77691c60ce909b75f06db73))

## [1.15.0-dev.11](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.15.0-dev.10...v1.15.0-dev.11) (2026-10-15)

### 🐛 Bug Fixes

* **linkedin:** remove LinkedIn support ([f0044d8](https://github.com/heval99/Heval-Morphe-Patches/commit/f0044d84eb4961435ddf5a85f457d1baa929e181))

### ✨ New Features

* **moneycontrol:** add Moneycontrol 14.6.2 ad removal (experimental) ([38f1e84](https://github.com/heval99/Heval-Morphe-Patches/commit/38f1e846ea970d00d08f81e22d547cb532885414))
* **truecaller:** add Fix T9 contact search and Hide Wear OS settings, hide the Settings Premium row ([374c23f](https://github.com/heval99/Heval-Morphe-Patches/commit/374c23fd9730b4ca78e49bf3488f27fb429a3cd3)), closes [#52](https://github.com/heval99/Heval-Morphe-Patches/issues/52) [#53](https://github.com/heval99/Heval-Morphe-Patches/issues/53)
* **truecaller:** Disable ads also hides the contacts Premium row and stops ad syncs ([d5af7ff](https://github.com/heval99/Heval-Morphe-Patches/commit/d5af7ff5952594ac0a48ca03bd8f22b038309457)), closes [#53](https://github.com/heval99/Heval-Morphe-Patches/issues/53)

## [1.15.0-dev.10](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.15.0-dev.9...v1.15.0-dev.10) (2026-10-14)

### ✨ New Features

* **linkedin:** add Heval Controls with a nav panel entry and Hide Puzzle Games ([7f69a25](https://github.com/heval99/Heval-Morphe-Patches/commit/7f69a25ada6ab858ecad774e782fd45f3f113a69))

## [1.15.0-dev.9](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.15.0-dev.8...v1.15.0-dev.9) (2026-10-14)

### ✨ New Features

* add Brevent Enable Premium patch ([f5a0ea0](https://github.com/heval99/Heval-Morphe-Patches/commit/f5a0ea07bbe069bfd375edc4c08e604d8c1f79c1))

## [1.15.0-dev.8](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.15.0-dev.7...v1.15.0-dev.8) (2026-10-14)

### ✨ New Features

* add the Heval Controls in-app settings framework ([7975a99](https://github.com/heval99/Heval-Morphe-Patches/commit/7975a9955acef130cc3a3a01928a9a07ea875ada))

## [1.15.0-dev.7](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.15.0-dev.6...v1.15.0-dev.7) (2026-10-14)

### ✨ New Features

* **truecaller:** remove the call-list Premium promo row; add Hide Messages tab ([06aaddb](https://github.com/heval99/Heval-Morphe-Patches/commit/06aaddbd6b1395cd75bdccbb2a32bba415f2bfb7)), closes [#53](https://github.com/heval99/Heval-Morphe-Patches/issues/53) [#53](https://github.com/heval99/Heval-Morphe-Patches/issues/53)
* **wsj:** add The Wall Street Journal ad removal ([7e83ebb](https://github.com/heval99/Heval-Morphe-Patches/commit/7e83ebb2335d6136e913a59af93b6e2116677bae))

## [1.15.0-dev.6](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.15.0-dev.5...v1.15.0-dev.6) (2026-10-14)

### ✨ New Features

* **bizcal:** add Unlock Pro and Disable telemetry; updated to version 2.55.7 ([72fb2e3](https://github.com/heval99/Heval-Morphe-Patches/commit/72fb2e3a9dca14a94e43f0d80dfac2dbd6fef03d))
* **vesselfinder:** add VesselFinder 6.7.8 ad removal ([e4ed131](https://github.com/heval99/Heval-Morphe-Patches/commit/e4ed13137256b75c12311357dbe1cb2a003f3954))

## [1.15.0-dev.5](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.15.0-dev.4...v1.15.0-dev.5) (2026-10-14)

### 🐛 Bug Fixes

* **truecaller:** updated to version 26.40.5; remove the Clone package option ([49cb619](https://github.com/heval99/Heval-Morphe-Patches/commit/49cb6193f7474f5237495b55b82fd99be401c145)), closes [#50](https://github.com/heval99/Heval-Morphe-Patches/issues/50)

## [1.15.0-dev.4](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.15.0-dev.3...v1.15.0-dev.4) (2026-10-14)

### 🐛 Bug Fixes

* **hevy:** updated to version 3.2.0 ([092c6ef](https://github.com/heval99/Heval-Morphe-Patches/commit/092c6ef0275e38d92b3e645a15dd6d39b8f0cd35))
* **livescore:** updated to version 10.3.1 ([6439887](https://github.com/heval99/Heval-Morphe-Patches/commit/643988786f4982237a989236fd27bb7e8cf6d28a))
* **simpleradio:** updated to version 6.3.0 ([c245318](https://github.com/heval99/Heval-Morphe-Patches/commit/c245318ad26864aa0ba3fadc962c419c1f742c2e))

### ✨ New Features

* **myfitnesspal:** block Datadog telemetry; updated to version 26.41.0 ([2e2d3b7](https://github.com/heval99/Heval-Morphe-Patches/commit/2e2d3b7331de5894ebb73e20f7a8082d9082c526))

## [1.15.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.15.0-dev.2...v1.15.0-dev.3) (2026-10-14)

### ✨ New Features

* **luckyclick:** add LuckyClick 3.28 patches ([1cc29e3](https://github.com/heval99/Heval-Morphe-Patches/commit/1cc29e357f5810795b1428368c3332aa19bf856e))

## [1.15.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.15.0-dev.1...v1.15.0-dev.2) (2026-10-14)

### 🐛 Bug Fixes

* harden Disable ads against ad SDK crashes in 11 apps ([d6e17bb](https://github.com/heval99/Heval-Morphe-Patches/commit/d6e17bb9f6146211069cd69566bbb1375f67fddb))

## [1.15.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.14.0...v1.15.0-dev.1) (2026-10-14)

### ✨ New Features

* **duplila:** add Duplila - Mirror Screen 5.1 patches ([219078a](https://github.com/heval99/Heval-Morphe-Patches/commit/219078a6ec1a7a8326a0fce1609da515dbf59a79))
* **intervaltimer:** add Interval Timer 2.3.30 patches ([a55847e](https://github.com/heval99/Heval-Morphe-Patches/commit/a55847e57943c41b562416eaf1b72875bb9f13bf))

## [1.14.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.13.0...v1.14.0) (2026-10-14)

### 🐛 Bug Fixes

* **aiscore:** restore goal alerts on patched builds ([a0151aa](https://github.com/heval99/Heval-Morphe-Patches/commit/a0151aa6f6c4161bdd5e623bcaa9429fa6204296))
* **aiscore:** updated to version 4.3.2 ([9afe622](https://github.com/heval99/Heval-Morphe-Patches/commit/9afe622e149875a68425ad29a67e66f12804a7d8))
* **boxbox:** make Disable ads and Enable Premium work; updated to version 5.4.17 ([b86d275](https://github.com/heval99/Heval-Morphe-Patches/commit/b86d275e25ca52b01d3c93c6418c683e1ae171be))
* correct APK file types and version strings for Morphe's APK finder ([69542d3](https://github.com/heval99/Heval-Morphe-Patches/commit/69542d3cd1060c8c2b0ac0722dd993dc125226b4))
* **flashscore:** support 26.10.2 and point downloads to apkcube ([c123a35](https://github.com/heval99/Heval-Morphe-Patches/commit/c123a3592a37309a2f15dfc52b1caf15799eeb58))
* **futbin:** block Nimbus and Anzu ads and remove empty ad slots; updated to version 27.06 ([9f8a9fd](https://github.com/heval99/Heval-Morphe-Patches/commit/9f8a9fd08a52377d30f3be61969b7df12822465c))
* **futbin:** remove the 27.5 target, which was a malicious repack ([f287ab7](https://github.com/heval99/Heval-Morphe-Patches/commit/f287ab70051e99a63adba7c1ba48f4cb279a0e09))
* **kakaotalk:** warn that Kakao Pay and certificates may not work ([36dfacb](https://github.com/heval99/Heval-Morphe-Patches/commit/36dfacba8c3562c056c853d432181eb991379cd8))
* **librepods:** updated to version 1.0.1-rc1-play ([16404ed](https://github.com/heval99/Heval-Morphe-Patches/commit/16404eddb40e374cf340b29d3c6da7b11256b22a))
* **shared:** anchor GmsCore availability check on its signature warning and route Google ID requests to BeginSignIn ([b2bfc41](https://github.com/heval99/Heval-Morphe-Patches/commit/b2bfc41cd8682a0df11ab75d84ecf956ad15f253))
* **shared:** clear stale GmsCore library fingerprint matches between patcher runs ([9e9cfa0](https://github.com/heval99/Heval-Morphe-Patches/commit/9e9cfa0e7350331612d90b62e26fca6451dfc8ee))
* **simpleradio:** stop the crash on first launch; updated to version 6.2.4 ([d884624](https://github.com/heval99/Heval-Morphe-Patches/commit/d88462447164fa92bcc8b12414247f4c22c5a66a))
* support new versions of MyFitnessPal, Livescore, OsmAnd, Simple Radio, Shazam and Native Camera ([4884eb6](https://github.com/heval99/Heval-Morphe-Patches/commit/4884eb691e55349ee5efcd40cc7aec6f7152029d))
* **tasker:** updated to version 6.6.20 ([3884316](https://github.com/heval99/Heval-Morphe-Patches/commit/38843164f7c8435aa63647d3730535b657d78955))
* **truecaller:** stop "premium expired" notices and Max resets; add tab hiding ([3dfc968](https://github.com/heval99/Heval-Morphe-Patches/commit/3dfc968c7cb55e1795a9740a3ff57009df24762e)), closes [#54](https://github.com/heval99/Heval-Morphe-Patches/issues/54) [#52](https://github.com/heval99/Heval-Morphe-Patches/issues/52) [#53](https://github.com/heval99/Heval-Morphe-Patches/issues/53)
* **wifianalyzer:** updated to version 3.11.2 ([08f8987](https://github.com/heval99/Heval-Morphe-Patches/commit/08f8987e78be26e61af2127703586b9d75ede1f4))

### ✨ New Features

* **365scores:** add Enable Premium, Disable update prompts, GmsCore support and Spoof signature ([5406caa](https://github.com/heval99/Heval-Morphe-Patches/commit/5406caa551a11114226054e3eef8bb4d67069902))
* add universal Remove screenshot restriction patch ([199fe45](https://github.com/heval99/Heval-Morphe-Patches/commit/199fe45dd7a3a64b3ad8725efe0d84cae55083ec))
* **bluemail:** add Disable ads patch for BlueMail ([01e67dc](https://github.com/heval99/Heval-Morphe-Patches/commit/01e67dc402e3d932e0e9e12e356787c16c176678))
* **crex:** add CREX 26.10.06 patches ([c0dbe87](https://github.com/heval99/Heval-Morphe-Patches/commit/c0dbe87b65f51392418e88ccb2c08b41cd48b3d6))
* **easylauncher:** add Easy Homescreen 1.10.28 patches ([043bd03](https://github.com/heval99/Heval-Morphe-Patches/commit/043bd03315cfb1feaac96c94b2f4961f181c54f8))
* **expertplayer:** add Disable ads patch for TV Smarters Player Expert ([63d53b8](https://github.com/heval99/Heval-Morphe-Patches/commit/63d53b881eee78dc4c95d817ef3f22740108a2a6))
* **expertplayer:** add experimental Enable Premium patch ([da6b609](https://github.com/heval99/Heval-Morphe-Patches/commit/da6b609329b0a02ef520598d602ba494fed07412))
* **flashscore:** add Hide betting content patch ([ecd8985](https://github.com/heval99/Heval-Morphe-Patches/commit/ecd89850f29ddbb7f44d5254897c5e2fc67c94a2))
* **flashscore:** add telemetry, rating, marketing-popup and update-prompt patches; extend Disable ads ([ac5c592](https://github.com/heval99/Heval-Morphe-Patches/commit/ac5c592861647d94d3f9c62dafad5de258c2eff9))
* **fotmob:** unlock the exclusive app icons; updated to version 238.17794 ([4648c22](https://github.com/heval99/Heval-Morphe-Patches/commit/4648c22bfe0811e6a1856e20cb0ca822167b39b6))
* **hevy:** add Hevy 3.1.16 patches ([3e64123](https://github.com/heval99/Heval-Morphe-Patches/commit/3e641232f06157951ae8e9fd3b56fa169272d225))
* **kakaotalk:** add KakaoTalk 26.8.3 patches ([81c9793](https://github.com/heval99/Heval-Morphe-Patches/commit/81c9793d273c194af8a2edeb18ee8fb3a7b5dfd3))
* **line:** add LINE 26.15.1 patches ([74d40fc](https://github.com/heval99/Heval-Morphe-Patches/commit/74d40fc0e3ccb16007fbbc10814f2d72cee8cdcd))
* **shared:** add GmsCore support and Spoof signature builders ([1fd1110](https://github.com/heval99/Heval-Morphe-Patches/commit/1fd1110a3e3b6a2a61a190157cf5a62f0278ff06))
* **shazam:** add Open in Morphe YouTube apps patch ([#48](https://github.com/heval99/Heval-Morphe-Patches/issues/48)) ([1d84449](https://github.com/heval99/Heval-Morphe-Patches/commit/1d84449ecf6db84742ac6544354f3f870a1df2f3))
* **smartwod:** add Disable ads and Enable Premium patches for SmartWOD Timer ([489f002](https://github.com/heval99/Heval-Morphe-Patches/commit/489f0024771daad298b62309371a922dbd063644))
* **sofascore:** add GmsCore support and Spoof signature, block Firebase In-App Messaging ([d6932aa](https://github.com/heval99/Heval-Morphe-Patches/commit/d6932aa48de4f22a88499a22eb8268bb434086eb)), closes [#24](https://github.com/heval99/Heval-Morphe-Patches/issues/24) [#25](https://github.com/heval99/Heval-Morphe-Patches/issues/25)
* **truecaller:** add Truecaller 26.39.6 patches ([2273598](https://github.com/heval99/Heval-Morphe-Patches/commit/2273598360b979ee07c3f167a9acb49505a59756))

## [1.14.0-dev.11](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.14.0-dev.10...v1.14.0-dev.11) (2026-10-14)

### 🐛 Bug Fixes

* **truecaller:** stop "premium expired" notices and Max resets; add tab hiding ([3dfc968](https://github.com/heval99/Heval-Morphe-Patches/commit/3dfc968c7cb55e1795a9740a3ff57009df24762e)), closes [#54](https://github.com/heval99/Heval-Morphe-Patches/issues/54) [#52](https://github.com/heval99/Heval-Morphe-Patches/issues/52) [#53](https://github.com/heval99/Heval-Morphe-Patches/issues/53)

## [1.14.0-dev.10](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.14.0-dev.9...v1.14.0-dev.10) (2026-10-14)

### 🐛 Bug Fixes

* **futbin:** block Nimbus and Anzu ads and remove empty ad slots; updated to version 27.06 ([9f8a9fd](https://github.com/heval99/Heval-Morphe-Patches/commit/9f8a9fd08a52377d30f3be61969b7df12822465c))

### ✨ New Features

* add universal Remove screenshot restriction patch ([199fe45](https://github.com/heval99/Heval-Morphe-Patches/commit/199fe45dd7a3a64b3ad8725efe0d84cae55083ec))

## [1.14.0-dev.9](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.14.0-dev.8...v1.14.0-dev.9) (2026-10-14)

### 🐛 Bug Fixes

* **aiscore:** restore goal alerts on patched builds ([a0151aa](https://github.com/heval99/Heval-Morphe-Patches/commit/a0151aa6f6c4161bdd5e623bcaa9429fa6204296))
* **kakaotalk:** warn that Kakao Pay and certificates may not work ([36dfacb](https://github.com/heval99/Heval-Morphe-Patches/commit/36dfacba8c3562c056c853d432181eb991379cd8))

## [1.14.0-dev.8](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.14.0-dev.7...v1.14.0-dev.8) (2026-10-14)

### 🐛 Bug Fixes

* **simpleradio:** stop the crash on first launch; updated to version 6.2.4 ([d884624](https://github.com/heval99/Heval-Morphe-Patches/commit/d88462447164fa92bcc8b12414247f4c22c5a66a))
* **tasker:** updated to version 6.6.20 ([3884316](https://github.com/heval99/Heval-Morphe-Patches/commit/38843164f7c8435aa63647d3730535b657d78955))

## [1.14.0-dev.7](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.14.0-dev.6...v1.14.0-dev.7) (2026-10-13)

### ✨ New Features

* **flashscore:** add Hide betting content patch ([ecd8985](https://github.com/heval99/Heval-Morphe-Patches/commit/ecd89850f29ddbb7f44d5254897c5e2fc67c94a2))

## [1.14.0-dev.6](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.14.0-dev.5...v1.14.0-dev.6) (2026-10-13)

### ✨ New Features

* **line:** add LINE 26.15.1 patches ([74d40fc](https://github.com/heval99/Heval-Morphe-Patches/commit/74d40fc0e3ccb16007fbbc10814f2d72cee8cdcd))

## [1.14.0-dev.5](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.14.0-dev.4...v1.14.0-dev.5) (2026-10-13)

### 🐛 Bug Fixes

* **aiscore:** updated to version 4.3.2 ([9afe622](https://github.com/heval99/Heval-Morphe-Patches/commit/9afe622e149875a68425ad29a67e66f12804a7d8))
* **boxbox:** make Disable ads and Enable Premium work; updated to version 5.4.17 ([b86d275](https://github.com/heval99/Heval-Morphe-Patches/commit/b86d275e25ca52b01d3c93c6418c683e1ae171be))
* **flashscore:** support 26.10.2 and point downloads to apkcube ([c123a35](https://github.com/heval99/Heval-Morphe-Patches/commit/c123a3592a37309a2f15dfc52b1caf15799eeb58))
* **futbin:** remove the 27.5 target, which was a malicious repack ([f287ab7](https://github.com/heval99/Heval-Morphe-Patches/commit/f287ab70051e99a63adba7c1ba48f4cb279a0e09))
* **librepods:** updated to version 1.0.1-rc1-play ([16404ed](https://github.com/heval99/Heval-Morphe-Patches/commit/16404eddb40e374cf340b29d3c6da7b11256b22a))
* **shared:** anchor GmsCore availability check on its signature warning and route Google ID requests to BeginSignIn ([b2bfc41](https://github.com/heval99/Heval-Morphe-Patches/commit/b2bfc41cd8682a0df11ab75d84ecf956ad15f253))
* **shared:** clear stale GmsCore library fingerprint matches between patcher runs ([9e9cfa0](https://github.com/heval99/Heval-Morphe-Patches/commit/9e9cfa0e7350331612d90b62e26fca6451dfc8ee))
* support new versions of MyFitnessPal, Livescore, OsmAnd, Simple Radio, Shazam and Native Camera ([4884eb6](https://github.com/heval99/Heval-Morphe-Patches/commit/4884eb691e55349ee5efcd40cc7aec6f7152029d))
* **wifianalyzer:** updated to version 3.11.2 ([08f8987](https://github.com/heval99/Heval-Morphe-Patches/commit/08f8987e78be26e61af2127703586b9d75ede1f4))

### ✨ New Features

* **365scores:** add Enable Premium, Disable update prompts, GmsCore support and Spoof signature ([5406caa](https://github.com/heval99/Heval-Morphe-Patches/commit/5406caa551a11114226054e3eef8bb4d67069902))
* **crex:** add CREX 26.10.06 patches ([c0dbe87](https://github.com/heval99/Heval-Morphe-Patches/commit/c0dbe87b65f51392418e88ccb2c08b41cd48b3d6))
* **easylauncher:** add Easy Homescreen 1.10.28 patches ([043bd03](https://github.com/heval99/Heval-Morphe-Patches/commit/043bd03315cfb1feaac96c94b2f4961f181c54f8))
* **flashscore:** add telemetry, rating, marketing-popup and update-prompt patches; extend Disable ads ([ac5c592](https://github.com/heval99/Heval-Morphe-Patches/commit/ac5c592861647d94d3f9c62dafad5de258c2eff9))
* **fotmob:** unlock the exclusive app icons; updated to version 238.17794 ([4648c22](https://github.com/heval99/Heval-Morphe-Patches/commit/4648c22bfe0811e6a1856e20cb0ca822167b39b6))
* **hevy:** add Hevy 3.1.16 patches ([3e64123](https://github.com/heval99/Heval-Morphe-Patches/commit/3e641232f06157951ae8e9fd3b56fa169272d225))
* **kakaotalk:** add KakaoTalk 26.8.3 patches ([81c9793](https://github.com/heval99/Heval-Morphe-Patches/commit/81c9793d273c194af8a2edeb18ee8fb3a7b5dfd3))
* **shared:** add GmsCore support and Spoof signature builders ([1fd1110](https://github.com/heval99/Heval-Morphe-Patches/commit/1fd1110a3e3b6a2a61a190157cf5a62f0278ff06))
* **sofascore:** add GmsCore support and Spoof signature, block Firebase In-App Messaging ([d6932aa](https://github.com/heval99/Heval-Morphe-Patches/commit/d6932aa48de4f22a88499a22eb8268bb434086eb)), closes [#24](https://github.com/heval99/Heval-Morphe-Patches/issues/24) [#25](https://github.com/heval99/Heval-Morphe-Patches/issues/25)
* **truecaller:** add Truecaller 26.39.6 patches ([2273598](https://github.com/heval99/Heval-Morphe-Patches/commit/2273598360b979ee07c3f167a9acb49505a59756))

## [1.14.0-dev.4](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.14.0-dev.3...v1.14.0-dev.4) (2026-10-12)

### 🐛 Bug Fixes

* correct APK file types and version strings for Morphe's APK finder ([69542d3](https://github.com/heval99/Heval-Morphe-Patches/commit/69542d3cd1060c8c2b0ac0722dd993dc125226b4))

### ✨ New Features

* **bluemail:** add Disable ads patch for BlueMail ([01e67dc](https://github.com/heval99/Heval-Morphe-Patches/commit/01e67dc402e3d932e0e9e12e356787c16c176678))
* **smartwod:** add Disable ads and Enable Premium patches for SmartWOD Timer ([489f002](https://github.com/heval99/Heval-Morphe-Patches/commit/489f0024771daad298b62309371a922dbd063644))

## [1.14.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.14.0-dev.2...v1.14.0-dev.3) (2026-10-11)

### ✨ New Features

* **shazam:** add Open in Morphe YouTube apps patch ([#48](https://github.com/heval99/Heval-Morphe-Patches/issues/48)) ([1d84449](https://github.com/heval99/Heval-Morphe-Patches/commit/1d84449ecf6db84742ac6544354f3f870a1df2f3))

## [1.14.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.14.0-dev.1...v1.14.0-dev.2) (2026-10-11)

### ✨ New Features

* **expertplayer:** add experimental Enable Premium patch ([da6b609](https://github.com/heval99/Heval-Morphe-Patches/commit/da6b609329b0a02ef520598d602ba494fed07412))

## [1.14.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.13.0...v1.14.0-dev.1) (2026-10-11)

### ✨ New Features

* **expertplayer:** add Disable ads patch for TV Smarters Player Expert ([63d53b8](https://github.com/heval99/Heval-Morphe-Patches/commit/63d53b881eee78dc4c95d817ef3f22740108a2a6))

## [1.13.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.12.0...v1.13.0) (2026-10-11)

### 🐛 Bug Fixes

* **iptv:** stop Disable ads crashing on launch (issue [#35](https://github.com/heval99/Heval-Morphe-Patches/issues/35)) ([404d909](https://github.com/heval99/Heval-Morphe-Patches/commit/404d909f4c8fb7d976c8182bb8592f62f537021c))
* **wunderground:** stop ads returning after a few launches (issue [#45](https://github.com/heval99/Heval-Morphe-Patches/issues/45)) ([32c6094](https://github.com/heval99/Heval-Morphe-Patches/commit/32c60944c5083c23e31da3c153019b963a090a50))
* **youcut:** drop patch — native integrity kill-gate is unpatchable (issue [#44](https://github.com/heval99/Heval-Morphe-Patches/issues/44)) ([f4dd4c9](https://github.com/heval99/Heval-Morphe-Patches/commit/f4dd4c9926253be605dcbab2fad2408e6e145a46))

### ✨ New Features

* **alarmclock:** add Disable ads patch for Alarm Clock Xtreme ([4bc592d](https://github.com/heval99/Heval-Morphe-Patches/commit/4bc592dbaf2807464ecbe671841b44cbb8c2462d))
* **bizcal:** add Disable ads patch for Business Calendar 2 ([0609468](https://github.com/heval99/Heval-Morphe-Patches/commit/060946866387952240802930d89d80ea241d1063))
* **librera:** add Disable ads patch ([f1c4655](https://github.com/heval99/Heval-Morphe-Patches/commit/f1c4655a6e130084fe46fb1eaaaae2e84d697eee))

## [1.13.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.13.0-dev.2...v1.13.0-dev.3) (2026-10-10)

### ✨ New Features

* **bizcal:** add Disable ads patch for Business Calendar 2 ([0609468](https://github.com/heval99/Heval-Morphe-Patches/commit/060946866387952240802930d89d80ea241d1063))

## [1.13.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.13.0-dev.1...v1.13.0-dev.2) (2026-10-10)

### ✨ New Features

* **alarmclock:** add Disable ads patch for Alarm Clock Xtreme ([4bc592d](https://github.com/heval99/Heval-Morphe-Patches/commit/4bc592dbaf2807464ecbe671841b44cbb8c2462d))

## [1.13.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.12.1-dev.2...v1.13.0-dev.1) (2026-10-10)

### ✨ New Features

* **librera:** add Disable ads patch ([f1c4655](https://github.com/heval99/Heval-Morphe-Patches/commit/f1c4655a6e130084fe46fb1eaaaae2e84d697eee))

## [1.12.1-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.12.1-dev.1...v1.12.1-dev.2) (2026-10-10)

### 🐛 Bug Fixes

* **wunderground:** stop ads returning after a few launches (issue [#45](https://github.com/heval99/Heval-Morphe-Patches/issues/45)) ([32c6094](https://github.com/heval99/Heval-Morphe-Patches/commit/32c60944c5083c23e31da3c153019b963a090a50))

## [1.12.1-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.12.0...v1.12.1-dev.1) (2026-10-10)

### 🐛 Bug Fixes

* **iptv:** stop Disable ads crashing on launch (issue [#35](https://github.com/heval99/Heval-Morphe-Patches/issues/35)) ([404d909](https://github.com/heval99/Heval-Morphe-Patches/commit/404d909f4c8fb7d976c8182bb8592f62f537021c))
* **youcut:** drop patch — native integrity kill-gate is unpatchable (issue [#44](https://github.com/heval99/Heval-Morphe-Patches/issues/44)) ([f4dd4c9](https://github.com/heval99/Heval-Morphe-Patches/commit/f4dd4c9926253be605dcbab2fad2408e6e145a46))

## [1.12.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.11.0...v1.12.0) (2026-10-08)

### 🐛 Bug Fixes

* **brave:** support Brave 1.96.61 ([5403b28](https://github.com/heval99/Heval-Morphe-Patches/commit/5403b28b0903429e93268622a545b635c5b346c9))
* support latest app versions, re-anchor YouCut, Bluecoins and BoxBox, remove Saphe Link ([1bc82ef](https://github.com/heval99/Heval-Morphe-Patches/commit/1bc82ef890513b742b0f5238535f2fcca256dd52))

### ✨ New Features

* **brave:** add experimental Disable telemetry, Disable ads and Hide promotional prompts patches ([e12fc36](https://github.com/heval99/Heval-Morphe-Patches/commit/e12fc369543df1a009ecdcc40b4147a7f05df15e))

## [1.12.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.12.0-dev.1...v1.12.0-dev.2) (2026-10-08)

### 🐛 Bug Fixes

* support latest app versions, re-anchor YouCut, Bluecoins and BoxBox, remove Saphe Link ([1bc82ef](https://github.com/heval99/Heval-Morphe-Patches/commit/1bc82ef890513b742b0f5238535f2fcca256dd52))

## [1.12.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.11.1-dev.1...v1.12.0-dev.1) (2026-10-07)

### ✨ New Features

* **brave:** add experimental Disable telemetry, Disable ads and Hide promotional prompts patches ([e12fc36](https://github.com/heval99/Heval-Morphe-Patches/commit/e12fc369543df1a009ecdcc40b4147a7f05df15e))

## [1.11.1-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.11.0...v1.11.1-dev.1) (2026-10-07)

### 🐛 Bug Fixes

* **brave:** support Brave 1.96.61 ([5403b28](https://github.com/heval99/Heval-Morphe-Patches/commit/5403b28b0903429e93268622a545b635c5b346c9))

## [1.11.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.10.0...v1.11.0) (2026-10-07)

### ✨ New Features

* add #Notepad Enable Premium and Disable ads patches ([accb309](https://github.com/heval99/Heval-Morphe-Patches/commit/accb309a271cc4b0e0305287c6030f57cfb01bfa)), closes [#Notepad](https://github.com/heval99/Heval-Morphe-Patches/issues/Notepad) [#Notepad](https://github.com/heval99/Heval-Morphe-Patches/issues/Notepad)

## [1.11.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.10.0...v1.11.0-dev.1) (2026-10-07)

### ✨ New Features

* add #Notepad Enable Premium and Disable ads patches ([accb309](https://github.com/heval99/Heval-Morphe-Patches/commit/accb309a271cc4b0e0305287c6030f57cfb01bfa)), closes [#Notepad](https://github.com/heval99/Heval-Morphe-Patches/issues/Notepad) [#Notepad](https://github.com/heval99/Heval-Morphe-Patches/issues/Notepad)

## [1.10.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.9.0...v1.10.0) (2026-10-07)

### 🐛 Bug Fixes

* **iptv:** enforce the playlist-settings lock ([0c1c591](https://github.com/heval99/Heval-Morphe-Patches/commit/0c1c5914cabee6ae2f924f78f7ba8199796bab70))
* **iptv:** switch ads to the built-in no-ads provider and unlock access control (issue [#35](https://github.com/heval99/Heval-Morphe-Patches/issues/35)) ([d44fd2c](https://github.com/heval99/Heval-Morphe-Patches/commit/d44fd2ce70c22820df576561484bdf5eb34fdb1b))
* **sofascore:** support 26.09.28 and hide promotion banners ([e26784f](https://github.com/heval99/Heval-Morphe-Patches/commit/e26784fd96e57dc7835a719f0b29260232732906)), closes [#32](https://github.com/heval99/Heval-Morphe-Patches/issues/32)

### ✨ New Features

* add Native Camera Enable Premium and license check patches ([c616948](https://github.com/heval99/Heval-Morphe-Patches/commit/c6169480ae33d8f39e472abfbce2d0160d2980f7))
* add OneCricket, Fishing Points, AiScore and BeSoccer patches ([9587518](https://github.com/heval99/Heval-Morphe-Patches/commit/9587518e20ea108e7a33dad23cf794abe140cad6))

## [1.10.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.10.0-dev.1...v1.10.0-dev.2) (2026-10-07)

### 🐛 Bug Fixes

* **sofascore:** support 26.09.28 and hide promotion banners ([e26784f](https://github.com/heval99/Heval-Morphe-Patches/commit/e26784fd96e57dc7835a719f0b29260232732906)), closes [#32](https://github.com/heval99/Heval-Morphe-Patches/issues/32)

## [1.10.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.9.0...v1.10.0-dev.1) (2026-10-07)

### 🐛 Bug Fixes

* **iptv:** enforce the playlist-settings lock ([0c1c591](https://github.com/heval99/Heval-Morphe-Patches/commit/0c1c5914cabee6ae2f924f78f7ba8199796bab70))
* **iptv:** switch ads to the built-in no-ads provider and unlock access control (issue [#35](https://github.com/heval99/Heval-Morphe-Patches/issues/35)) ([d44fd2c](https://github.com/heval99/Heval-Morphe-Patches/commit/d44fd2ce70c22820df576561484bdf5eb34fdb1b))

### ✨ New Features

* add Native Camera Enable Premium and license check patches ([c616948](https://github.com/heval99/Heval-Morphe-Patches/commit/c6169480ae33d8f39e472abfbce2d0160d2980f7))
* add OneCricket, Fishing Points, AiScore and BeSoccer patches ([9587518](https://github.com/heval99/Heval-Morphe-Patches/commit/9587518e20ea108e7a33dad23cf794abe140cad6))

## [1.9.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.8.0...v1.9.0) (2026-10-07)

### 🐛 Bug Fixes

* **aquamail:** return a licensed snapshot from getLicenseData (issue [#16](https://github.com/heval99/Heval-Morphe-Patches/issues/16)) ([be33ed5](https://github.com/heval99/Heval-Morphe-Patches/commit/be33ed5c55f2537b9dcceb2fad1330a6abec812f))
* fail loudly when required patch anchors stop matching ([df36e95](https://github.com/heval99/Heval-Morphe-Patches/commit/df36e950237eabee2c4ecc4b6906234dc36832a9))

### ✨ New Features

* add Castbox Disable ads patch ([ceab050](https://github.com/heval99/Heval-Morphe-Patches/commit/ceab0508ed0dfb687eb95be1dd97615545982838))
* add Moon+ Reader Disable ads patch ([96080a7](https://github.com/heval99/Heval-Morphe-Patches/commit/96080a70ee1ac4b520f17c864dbcd8da81db6d00))
* add Podcast Republic Disable ads patch ([773abd2](https://github.com/heval99/Heval-Morphe-Patches/commit/773abd20f8e43d9be3c13dfcea8faaac8c7a7e8d))
* add Shazam Disable telemetry patch ([65420aa](https://github.com/heval99/Heval-Morphe-Patches/commit/65420aaf544317237b5c4024f9fae352d46978ae))
* add SoundHound Disable ads patch ([acc4fc2](https://github.com/heval99/Heval-Morphe-Patches/commit/acc4fc2bd5f968c71b47c410d1767ff92f4a103c))

## [1.9.0-dev.5](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.9.0-dev.4...v1.9.0-dev.5) (2026-10-07)

### 🐛 Bug Fixes

* fail loudly when required patch anchors stop matching ([df36e95](https://github.com/heval99/Heval-Morphe-Patches/commit/df36e950237eabee2c4ecc4b6906234dc36832a9))

## [1.9.0-dev.4](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.9.0-dev.3...v1.9.0-dev.4) (2026-10-07)

### ✨ New Features

* add SoundHound Disable ads patch ([acc4fc2](https://github.com/heval99/Heval-Morphe-Patches/commit/acc4fc2bd5f968c71b47c410d1767ff92f4a103c))

## [1.9.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.9.0-dev.2...v1.9.0-dev.3) (2026-10-06)

### 🐛 Bug Fixes

* **aquamail:** return a licensed snapshot from getLicenseData (issue [#16](https://github.com/heval99/Heval-Morphe-Patches/issues/16)) ([be33ed5](https://github.com/heval99/Heval-Morphe-Patches/commit/be33ed5c55f2537b9dcceb2fad1330a6abec812f))

## [1.9.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.9.0-dev.1...v1.9.0-dev.2) (2026-10-06)

### ✨ New Features

* add Moon+ Reader Disable ads patch ([96080a7](https://github.com/heval99/Heval-Morphe-Patches/commit/96080a70ee1ac4b520f17c864dbcd8da81db6d00))

## [1.9.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.8.0...v1.9.0-dev.1) (2026-10-06)

### ✨ New Features

* add Castbox Disable ads patch ([ceab050](https://github.com/heval99/Heval-Morphe-Patches/commit/ceab0508ed0dfb687eb95be1dd97615545982838))
* add Podcast Republic Disable ads patch ([773abd2](https://github.com/heval99/Heval-Morphe-Patches/commit/773abd20f8e43d9be3c13dfcea8faaac8c7a7e8d))
* add Shazam Disable telemetry patch ([65420aa](https://github.com/heval99/Heval-Morphe-Patches/commit/65420aaf544317237b5c4024f9fae352d46978ae))

## [1.9.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.8.0...v1.9.0-dev.1) (2026-10-05)

### ✨ New Features

* add Castbox Disable ads patch ([ceab050](https://github.com/heval99/Heval-Morphe-Patches/commit/ceab0508ed0dfb687eb95be1dd97615545982838))
* add Podcast Republic Disable ads patch ([773abd2](https://github.com/heval99/Heval-Morphe-Patches/commit/773abd20f8e43d9be3c13dfcea8faaac8c7a7e8d))
* add Shazam Disable telemetry patch ([65420aa](https://github.com/heval99/Heval-Morphe-Patches/commit/65420aaf544317237b5c4024f9fae352d46978ae))

## [1.9.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.8.0...v1.9.0-dev.1) (2026-10-05)

### ✨ New Features

* add Podcast Republic Disable ads patch ([773abd2](https://github.com/heval99/Heval-Morphe-Patches/commit/773abd20f8e43d9be3c13dfcea8faaac8c7a7e8d))
* add Shazam Disable telemetry patch ([65420aa](https://github.com/heval99/Heval-Morphe-Patches/commit/65420aaf544317237b5c4024f9fae352d46978ae))

## [1.9.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.8.0...v1.9.0-dev.1) (2026-10-05)

### ✨ New Features

* add Shazam Disable telemetry patch ([65420aa](https://github.com/heval99/Heval-Morphe-Patches/commit/65420aaf544317237b5c4024f9fae352d46978ae))

## [1.8.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.7.0...v1.8.0) (2026-10-05)

### ⚠ BREAKING CHANGES

* **zedge:** remove Disable ads patch, PairIP shield (issue #29)

### 🐛 Bug Fixes

* **sofascore:** remove Block marketing notifications patch (issue [#25](https://github.com/heval99/Heval-Morphe-Patches/issues/25)) ([fffeab7](https://github.com/heval99/Heval-Morphe-Patches/commit/fffeab758abb8cf27ee8fbfb9f657502d8974dc9))
* **zedge:** remove Disable ads patch, PairIP shield (issue [#29](https://github.com/heval99/Heval-Morphe-Patches/issues/29)) ([d71f075](https://github.com/heval99/Heval-Morphe-Patches/commit/d71f07538d3f63ce61f26ebdf710acf3f7bb2106))

### ✨ New Features

* **sofascore:** restore Block marketing notifications with push-delivery note (issue [#25](https://github.com/heval99/Heval-Morphe-Patches/issues/25)) ([2f7643b](https://github.com/heval99/Heval-Morphe-Patches/commit/2f7643b0a6ceacf40596e4d3c532d166d09deb5e))

## [1.8.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.7.1-dev.1...v1.8.0-dev.1) (2026-10-05)

### ⚠ BREAKING CHANGES

* **zedge:** remove Disable ads patch, PairIP shield (issue #29)

### 🐛 Bug Fixes

* **zedge:** remove Disable ads patch, PairIP shield (issue [#29](https://github.com/heval99/Heval-Morphe-Patches/issues/29)) ([d71f075](https://github.com/heval99/Heval-Morphe-Patches/commit/d71f07538d3f63ce61f26ebdf710acf3f7bb2106))

### ✨ New Features

* **sofascore:** restore Block marketing notifications with push-delivery note (issue [#25](https://github.com/heval99/Heval-Morphe-Patches/issues/25)) ([2f7643b](https://github.com/heval99/Heval-Morphe-Patches/commit/2f7643b0a6ceacf40596e4d3c532d166d09deb5e))

## [1.7.1-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.7.0...v1.7.1-dev.1) (2026-10-03)

### 🐛 Bug Fixes

* **sofascore:** remove Block marketing notifications patch (issue [#25](https://github.com/heval99/Heval-Morphe-Patches/issues/25)) ([fffeab7](https://github.com/heval99/Heval-Morphe-Patches/commit/fffeab758abb8cf27ee8fbfb9f657502d8974dc9))

## [1.7.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.6.0...v1.7.0) (2026-10-03)

### ⚠ BREAKING CHANGES

* **anydesk:** remove Enable Premium patch (issue #23)

### 🐛 Bug Fixes

* **anydesk:** remove Enable Premium patch (issue [#23](https://github.com/heval99/Heval-Morphe-Patches/issues/23)) ([9643e03](https://github.com/heval99/Heval-Morphe-Patches/commit/9643e030623a54dd242df199e2fabc58dcfbfe09))

### ✨ New Features

* add Zedge Disable ads patch ([92ee853](https://github.com/heval99/Heval-Morphe-Patches/commit/92ee8533fd71e784228a713ae77406a232b5bc78))

## [1.6.0-dev.5](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.6.0-dev.4...v1.6.0-dev.5) (2026-10-03)

### ✨ New Features

* add Zedge Disable ads patch ([92ee853](https://github.com/heval99/Heval-Morphe-Patches/commit/92ee8533fd71e784228a713ae77406a232b5bc78))

## [1.6.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.5.0...v1.6.0) (2026-10-03)

### 🐛 Bug Fixes

* **anydesk:** also force the license name and banner type (issue [#21](https://github.com/heval99/Heval-Morphe-Patches/issues/21)) ([f809b50](https://github.com/heval99/Heval-Morphe-Patches/commit/f809b50398100f9bdba74d4ddbe83c043b86716c))
* **sofascore:** keep Facebook SDK initialized so login works (issue [#24](https://github.com/heval99/Heval-Morphe-Patches/issues/24)) ([f2d5544](https://github.com/heval99/Heval-Morphe-Patches/commit/f2d5544168a33a0255febfbff37c409658952582))
* verify Sofascore, MyFitnessPal and 365Scores patches on their latest builds ([92837ff](https://github.com/heval99/Heval-Morphe-Patches/commit/92837ff977c12ed8f6b6e70a8adbb3505bf5663d))

### ✨ New Features

* add Pi Music Player patches ([653855c](https://github.com/heval99/Heval-Morphe-Patches/commit/653855ca2e5a8474febc5fbdf1660aa5849e24e4))
* add Simple Radio and WiFi Analyzer patches ([831f00b](https://github.com/heval99/Heval-Morphe-Patches/commit/831f00b6d0c8b344f4ed38cea30b63d62d5192cf))
* add YouCut Enable Pro patch ([889ca6a](https://github.com/heval99/Heval-Morphe-Patches/commit/889ca6a80c010162a9c614dfd7842e51f05c455a))

## [1.6.0-dev.4](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.6.0-dev.3...v1.6.0-dev.4) (2026-09-30)

### 🐛 Bug Fixes

* **sofascore:** keep Facebook SDK initialized so login works (issue [#24](https://github.com/heval99/Heval-Morphe-Patches/issues/24)) ([f2d5544](https://github.com/heval99/Heval-Morphe-Patches/commit/f2d5544168a33a0255febfbff37c409658952582))

## [1.6.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.6.0-dev.2...v1.6.0-dev.3) (2026-09-30)

### ✨ New Features

* add Pi Music Player patches ([653855c](https://github.com/heval99/Heval-Morphe-Patches/commit/653855ca2e5a8474febc5fbdf1660aa5849e24e4))

## [1.6.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.6.0-dev.1...v1.6.0-dev.2) (2026-09-29)

### ✨ New Features

* add Simple Radio and WiFi Analyzer patches ([831f00b](https://github.com/heval99/Heval-Morphe-Patches/commit/831f00b6d0c8b344f4ed38cea30b63d62d5192cf))

## [1.6.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.5.1-dev.2...v1.6.0-dev.1) (2026-09-29)

### ✨ New Features

* add YouCut Enable Pro patch ([889ca6a](https://github.com/heval99/Heval-Morphe-Patches/commit/889ca6a80c010162a9c614dfd7842e51f05c455a))

## [1.5.1-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.5.1-dev.1...v1.5.1-dev.2) (2026-09-29)

### 🐛 Bug Fixes

* **anydesk:** also force the license name and banner type (issue [#21](https://github.com/heval99/Heval-Morphe-Patches/issues/21)) ([f809b50](https://github.com/heval99/Heval-Morphe-Patches/commit/f809b50398100f9bdba74d4ddbe83c043b86716c))

## [1.5.1-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.5.0...v1.5.1-dev.1) (2026-09-28)

### 🐛 Bug Fixes

* verify Sofascore, MyFitnessPal and 365Scores patches on their latest builds ([92837ff](https://github.com/heval99/Heval-Morphe-Patches/commit/92837ff977c12ed8f6b6e70a8adbb3505bf5663d))

## [1.5.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.4.0...v1.5.0) (2026-09-28)

### 🐛 Bug Fixes

* **unifiedremote:** force the local License.Status gate instead of RevenueCat ([1e5126d](https://github.com/heval99/Heval-Morphe-Patches/commit/1e5126de6048080929ab06ddcef83e2c1dbbf487)), closes [#21](https://github.com/heval99/Heval-Morphe-Patches/issues/21)

### ✨ New Features

* add Futbin Disable ads patch ([169259c](https://github.com/heval99/Heval-Morphe-Patches/commit/169259cd2ab22084fee9adbbe2842069cce03201))
* add Pocket Color Wheel Disable ads patch ([1d004f8](https://github.com/heval99/Heval-Morphe-Patches/commit/1d004f8d0d0597c2621b2c662f83c2beb35cdc1c))
* add Textra, jetAudio and Unified Remote patches ([2226983](https://github.com/heval99/Heval-Morphe-Patches/commit/22269830ef70d7886c1c337d3501dfa59c8704c2))

## [1.5.0-dev.4](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.5.0-dev.3...v1.5.0-dev.4) (2026-09-27)

### ✨ New Features

* add Pocket Color Wheel Disable ads patch ([1d004f8](https://github.com/heval99/Heval-Morphe-Patches/commit/1d004f8d0d0597c2621b2c662f83c2beb35cdc1c))

## [1.5.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.5.0-dev.2...v1.5.0-dev.3) (2026-09-27)

### ✨ New Features

* add Futbin Disable ads patch ([169259c](https://github.com/heval99/Heval-Morphe-Patches/commit/169259cd2ab22084fee9adbbe2842069cce03201))

## [1.5.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.5.0-dev.1...v1.5.0-dev.2) (2026-09-27)

### 🐛 Bug Fixes

* **unifiedremote:** force the local License.Status gate instead of RevenueCat ([1e5126d](https://github.com/heval99/Heval-Morphe-Patches/commit/1e5126de6048080929ab06ddcef83e2c1dbbf487)), closes [#21](https://github.com/heval99/Heval-Morphe-Patches/issues/21)

## [1.5.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.4.0...v1.5.0-dev.1) (2026-09-19)

### ✨ New Features

* add Textra, jetAudio and Unified Remote patches ([2226983](https://github.com/heval99/Heval-Morphe-Patches/commit/22269830ef70d7886c1c337d3501dfa59c8704c2))

## [1.4.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.3.1...v1.4.0) (2026-09-18)

### 🐛 Bug Fixes

* **fotmob:** support 237.17536.20260911 by anchoring the getter on shape ([373b294](https://github.com/heval99/Heval-Morphe-Patches/commit/373b2948096dc3330ea15fa5d5ceb3d1404921c5))
* make Aqua Mail premium apply and drop the unusable Swift Backup patch ([e3aa817](https://github.com/heval99/Heval-Morphe-Patches/commit/e3aa817688dec1f89e0fc51e5180c5f231df1529)), closes [#16](https://github.com/heval99/Heval-Morphe-Patches/issues/16) [#18](https://github.com/heval99/Heval-Morphe-Patches/issues/18) [swiftapps.org/issues#piracy](https://github.com/swiftapps.org/issues/issues/piracy) [#17](https://github.com/heval99/Heval-Morphe-Patches/issues/17)
* re-verify every app against the latest builds and re-anchor four broken patches ([6921988](https://github.com/heval99/Heval-Morphe-Patches/commit/692198890d8a07d816d57e54d71131231f919b48))

### ✨ New Features

* add Bluecoins, Flashscore, OneFootball and OsmAnd patches ([9a9e26f](https://github.com/heval99/Heval-Morphe-Patches/commit/9a9e26f453efe5db31d0636695c13f4a98cf9f2b))

## [1.4.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.4.0-dev.2...v1.4.0-dev.3) (2026-09-18)

### 🐛 Bug Fixes

* re-verify every app against the latest builds and re-anchor four broken patches ([6921988](https://github.com/heval99/Heval-Morphe-Patches/commit/692198890d8a07d816d57e54d71131231f919b48))

## [1.4.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.4.0-dev.1...v1.4.0-dev.2) (2026-09-18)

### 🐛 Bug Fixes

* **fotmob:** support 237.17536.20260911 by anchoring the getter on shape ([373b294](https://github.com/heval99/Heval-Morphe-Patches/commit/373b2948096dc3330ea15fa5d5ceb3d1404921c5))

## [1.4.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.3.2-dev.1...v1.4.0-dev.1) (2026-09-18)

### ✨ New Features

* add Bluecoins, Flashscore, OneFootball and OsmAnd patches ([9a9e26f](https://github.com/heval99/Heval-Morphe-Patches/commit/9a9e26f453efe5db31d0636695c13f4a98cf9f2b))

## [1.3.2-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.3.1...v1.3.2-dev.1) (2026-09-18)

### 🐛 Bug Fixes

* make Aqua Mail premium apply and drop the unusable Swift Backup patch ([e3aa817](https://github.com/heval99/Heval-Morphe-Patches/commit/e3aa817688dec1f89e0fc51e5180c5f231df1529)), closes [#16](https://github.com/heval99/Heval-Morphe-Patches/issues/16) [#18](https://github.com/heval99/Heval-Morphe-Patches/issues/18) [swiftapps.org/issues#piracy](https://github.com/swiftapps.org/issues/issues/piracy) [#17](https://github.com/heval99/Heval-Morphe-Patches/issues/17)

## [1.3.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.3.0...v1.3.1) (2026-09-17)

### 🐛 Bug Fixes

* resolve the Sofascore telemetry crash and FotMob+ fingerprint drift ([4a0c918](https://github.com/heval99/Heval-Morphe-Patches/commit/4a0c91824fd97dd1296887ef3f94865e5db659f4)), closes [#7](https://github.com/heval99/Heval-Morphe-Patches/issues/7) [#8](https://github.com/heval99/Heval-Morphe-Patches/issues/8)

## [1.3.1-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.3.0...v1.3.1-dev.1) (2026-09-17)

### 🐛 Bug Fixes

* resolve the Sofascore telemetry crash and FotMob+ fingerprint drift ([4a0c918](https://github.com/heval99/Heval-Morphe-Patches/commit/4a0c91824fd97dd1296887ef3f94865e5db659f4)), closes [#7](https://github.com/heval99/Heval-Morphe-Patches/issues/7) [#8](https://github.com/heval99/Heval-Morphe-Patches/issues/8)

## [1.3.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.2.0...v1.3.0) (2026-09-17)

### ✨ New Features

* **monefy:** add Enable Premium patch and bump supported versions ([332cdb9](https://github.com/heval99/Heval-Morphe-Patches/commit/332cdb9c3b1bdf0b0c9fdf6e6bc2402cfdf3e23f))

## [1.3.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.2.0...v1.3.0-dev.1) (2026-09-17)

### ✨ New Features

* **monefy:** add Enable Premium patch and bump supported versions ([332cdb9](https://github.com/heval99/Heval-Morphe-Patches/commit/332cdb9c3b1bdf0b0c9fdf6e6bc2402cfdf3e23f))

## [1.2.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.1.0...v1.2.0) (2026-09-17)

### ✨ New Features

* add FairEmail, Tasker, Swift Backup, Aqua Mail and Weather Underground patches ([3d636df](https://github.com/heval99/Heval-Morphe-Patches/commit/3d636df0e2b432fa7f0e7dde13b47f9c040d7022))

## [1.2.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.1.0...v1.2.0-dev.1) (2026-09-17)

### ✨ New Features

* add FairEmail, Tasker, Swift Backup, Aqua Mail and Weather Underground patches ([3d636df](https://github.com/heval99/Heval-Morphe-Patches/commit/3d636df0e2b432fa7f0e7dde13b47f9c040d7022))

## [1.1.0](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.0.0...v1.1.0) (2026-09-17)

### ✨ New Features

* add 365Scores, Livescore, IPTV, and FishBuddy patches ([d62d2d3](https://github.com/heval99/Heval-Morphe-Patches/commit/d62d2d3623991b53323399708321a7e8ee24982f))
* add Brave Origin patch and curate patch set to 7 apps ([278a630](https://github.com/heval99/Heval-Morphe-Patches/commit/278a630bd4425829bc608c07a385b9629853ab3e))
* add EasyNotes and LibrePods patches with smoke tests ([57dc572](https://github.com/heval99/Heval-Morphe-Patches/commit/57dc572fab187f4991a3acb5aac3f8de551f801b))
* **sofascore:** re-anchor patches for 26.09.07 ([6924593](https://github.com/heval99/Heval-Morphe-Patches/commit/6924593c81769564193fb051494b97ea73269e96))

## [1.1.0-dev.3](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.1.0-dev.2...v1.1.0-dev.3) (2026-09-17)

### ✨ New Features

* add EasyNotes and LibrePods patches with smoke tests ([57dc572](https://github.com/heval99/Heval-Morphe-Patches/commit/57dc572fab187f4991a3acb5aac3f8de551f801b))
* **sofascore:** re-anchor patches for 26.09.07 ([6924593](https://github.com/heval99/Heval-Morphe-Patches/commit/6924593c81769564193fb051494b97ea73269e96))

## [1.1.0-dev.2](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.1.0-dev.1...v1.1.0-dev.2) (2026-08-19)

### ✨ New Features

* add 365Scores, Livescore, IPTV, and FishBuddy patches ([d62d2d3](https://github.com/heval99/Heval-Morphe-Patches/commit/d62d2d3623991b53323399708321a7e8ee24982f))

## [1.1.0-dev.1](https://github.com/heval99/Heval-Morphe-Patches/compare/v1.0.0...v1.1.0-dev.1) (2026-08-19)

### ✨ New Features

* add Brave Origin patch and curate patch set to 7 apps ([278a630](https://github.com/heval99/Heval-Morphe-Patches/commit/278a630bd4425829bc608c07a385b9629853ab3e))

## [1.1.0-dev.1](https://github.com/heval99/morphe-patches/compare/v1.0.0...v1.1.0-dev.1) (2026-08-19)

### ✨ New Features

* add Brave Origin patch and curate patch set to 7 apps ([41d220b](https://github.com/heval99/morphe-patches/commit/41d220b034313a10b0dda9e302cf524e2057e8b6))

## 1.0.0 (2026-08-10)

### ✨ New Features

* Add Sofascore disable ads patch ([2e57b6f](https://github.com/heval99/morphe-patches/commit/2e57b6f7c60a9ea655651e28bfc533468fa14c9c))

## 1.0.0-dev.1 (2026-08-10)

### ✨ New Features

* Add Sofascore disable ads patch ([2e57b6f](https://github.com/heval99/morphe-patches/commit/2e57b6f7c60a9ea655651e28bfc533468fa14c9c))
