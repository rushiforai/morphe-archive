# [1.17.0](https://github.com/quwi26/Quwis-Patches/compare/v1.16.9...v1.17.0) (2026-12-07)

### Features

* **Chess.com:** chess.com 4.10.33 is a normal supported version now, next to 4.10.31, 4.10.29, 4.10.28 and 4.10.27. The experimental app versions switch is no longer needed for it
* **Chess.com 4.10.33:** Unlimited Game Review and its add-ons, Lichess Puzzles and Time controls under a minute follow the classes it renamed
* **Unlimited Game Review:** the coach now speaks in local reviews on chess.com 4.10.33. The marks stay the phone's Stockfish marks; chess.com's explanation engine writes the sentences from those evaluations
* **Unlimited Game Review:** a winning move is no longer called missed when the best line was a mate that the move already avoided

# [1.16.9](https://github.com/quwi26/Quwis-Patches/compare/v1.16.8...v1.16.9) (2026-11-28)

### Bug Fixes

* **Stockfish analysis:** an APK with no `lib/` folder is no longer patched. It is the base APK of a split install, so chess.com's own libraries stay in the ABI split, and the app installed from it failed in bots, Play Coach and the rest with "cee-driver binary not found". Patching now stops with a message that says which APK to use, and one whose libraries are for another CPU (an emulator build) is refused the same way

# [1.16.8](https://github.com/quwi26/Quwis-Patches/compare/v1.16.7-dev...v1.16.8) (2026-11-28)

### Features

* **Chess.com:** chess.com 4.10.31 is a normal supported version now, next to 4.10.29, 4.10.28 and 4.10.27. The experimental app versions switch is no longer needed for it

# [1.16.7-dev](https://github.com/quwi26/Quwis-Patches/compare/v1.16.6-dev...v1.16.7-dev) (2026-11-28)

### Bug Fixes

* **Game Review on your computer:** the guest-review path built the same permissions object with the old fixed constructor, so it would have failed the same way on chess.com 4.10.31. Both places now share one shape-based constructor
* **Patching:** the review patch checks the permissions class before it is applied and refuses to run when the build has no all-capabilities constructor, instead of letting the review fail mid-run with the app's error message

# [1.16.6-dev](https://github.com/quwi26/Quwis-Patches/compare/v1.16.5-dev...v1.16.6-dev) (2026-11-28)

### Bug Fixes

* **Game Review on your computer:** the review failed with "couldn't review your game" right after the engine finished on chess.com 4.10.31. That build added two flags (advanced stats, unlimited reviews) to the game analysis permissions, so the local review's fixed five-argument constructor no longer existed. The permissions are now built from whichever all-capabilities constructor the installed build has

# [1.16.5-dev](https://github.com/quwi26/Quwis-Patches/compare/v1.16.4-dev...v1.16.5-dev) (2026-11-28)

### Bug Fixes

* **App logs:** the frame-rate and window chatter (`View`, `setRequestedFrameRate`, the BLAST buffer and insets lines) is no longer written to the log file. On a Compose screen it filled the whole tail in a few seconds and pushed the app's own lines and crash traces out of the Share text

# [1.16.4-dev](https://github.com/quwi26/Quwis-Patches/compare/v1.16.3-dev...v1.16.4-dev) (2026-11-27)

### Bug Fixes

* **Arrows in reviews:** chess.com 4.10.31 dropped the badge count from the review bar's button composable, so the patch did not find the bar and fell back to the floating chip over the board. Arrows and Clear sit in Game Review's own bottom bar again

# [1.16.3-dev](https://github.com/quwi26/Quwis-Patches/compare/v1.16.2-dev...v1.16.3-dev) (2026-11-26)

### Features

* **Chess.com:** chess.com 4.10.31 is supported as an experimental version, next to 4.10.29, 4.10.28 and 4.10.27. Turn on **Experimental app versions** for the source in Morphe to pick it
* **Chess.com 4.10.31:** Unlimited Game Review and its add-ons find the Game Review repository method that gained the report card flag. Lichess Puzzles follows the Rated puzzle screens, the path stats and the settings and stats states 4.10.31 renumbered again

# [1.16.2-dev](https://github.com/quwi26/Quwis-Patches/compare/v1.16.1...v1.16.2-dev) (2026-11-26)

### Features

* **Patching:** the bundle now runs on Morphe patcher 2.6.0 and needs Morphe Manager 2.8.0. The patcher carries the app's baseline profile over to the patched DEX files. The patches themselves are unchanged. This is an experimental build for the new patcher
* **Stockfish analysis:** when the phone's DNS can't find github.com, the engine download looks it up over DNS over HTTPS (Cloudflare and Google, reached by IP), so patching works where a browser could reach GitHub but the patcher's runtime couldn't. Mirrors and the "Stockfish 19 archive" option stay

# [1.16.1](https://github.com/quwi26/Quwis-Patches/compare/v1.16.0...v1.16.1) (2026-11-25)

### Performance Improvements

* **Patching:** the patches find the classes they change faster. Several fingerprints now name the class they look for directly, so the patcher no longer scans every class of the app for each of them. The installed app is unchanged, only the patching step is quicker

# [1.16.0](https://github.com/quwi26/Quwis-Patches/compare/v1.15.2...v1.16.0) (2026-11-25)

### Features

* **Chess.com:** chess.com 4.10.29 is a normal supported version now, next to 4.10.28. The experimental app versions switch is no longer needed for it

# [1.15.2](https://github.com/quwi26/Quwis-Patches/compare/v1.15.1...v1.15.2) (2026-11-25)

### Performance Improvements

* **Find the computer on the network:** the sweep now opens every address of the network at once instead of 48 at a time, so a /24 is looked at in about a third of a second instead of two, and a phone that also has a VPN interface no longer waits fifteen seconds for the second subnet. Every address is still tried and only a host that greets the way sf-bridge does is offered

# [1.15.1](https://github.com/quwi26/Quwis-Patches/compare/v1.15.0...v1.15.1) (2026-11-25)

### Bug Fixes

* **Chess.com 4.10.29:** Hide Premium-only content hides the More screen's Try Premium banner again. 4.10.29 moved the banner provider to a new package and renamed the Flow it returns, so the banner stayed visible

# [1.15.0](https://github.com/quwi26/Quwis-Patches/compare/v1.14.2...v1.15.0) (2026-11-25)

### New Features

* **Chess.com:** chess.com 4.10.29 is supported as an experimental version, next to 4.10.28 and 4.10.27. Turn on **Experimental app versions** for the source in Morphe to pick it

### Bug Fixes

* **Chess.com 4.10.29:** Hide Premium-only content, Lichess Puzzles and Time controls under a minute follow the classes 4.10.29 renamed. The Home toolbar state and its paywall icon, the Puzzles hub state and path stats, the puzzle score's path result wrapper and the time selector moved, and the patches still find the older builds' shapes

# [1.14.2](https://github.com/quwi26/Quwis-Patches/compare/v1.14.1...v1.14.2) (2026-11-24)

### Bug Fixes

* **Stockfish analysis:** the engine now goes into the ABI folder the APK itself uses, instead of one picked from the phone. A 64-bit engine added to a 32-bit APK switched the app to arm64, so chess.com's own libraries - `libcee_driver.so` among them - were never extracted and bots, Play Coach and the app's other native parts crashed with "cee-driver binary not found". A 32-bit APK gets the 32-bit engine now, an APK the phone cannot run is refused with a message naming the 64-bit one to use, an APK with both folders follows the phone, and a base APK without `lib/` warns that chess.com's libraries live in the ABI split. A 32-bit phone is also recognised again when Android reports no 64-bit ABIs

# [1.14.1](https://github.com/quwi26/Quwis-Patches/compare/v1.14.0...v1.14.1) (2026-11-23)

### Bug Fixes

* **Game Review:** a game with an en passant capture no longer crashes the review screen on chess.com 4.10.23. A move derived from the board could be named from the square of the captured pawn, which the app cannot replay and which ended in a bare `NullPointerException`; the moves are now replayed with the app's own converter before the review is shown, a best move the app cannot replay is left out, and the app log says which move could not be read

# [1.14.0](https://github.com/quwi26/Quwis-Patches/compare/v1.13.4...v1.14.0) (2026-11-22)

### New Features

* **Quwi's Patches settings:** Quwi's Patches and the Lichess login open on a root mount too. Android keeps the stock app's manifest there, so the activity this bundle adds is never declared and the settings row used to close chess.com. The screens are a plain view tree now: the activity hosts them on a normally installed patched app, and a dialog hosts them where the activity cannot start. Pages open their own windows again, and Back goes a page back instead of closing. The app log, crash, Discord login and Lichess's review in the app's own browser are separate screens and still need a normal install, which the patch descriptions now say

# [1.13.4](https://github.com/quwi26/Quwis-Patches/compare/v1.13.3...v1.13.4) (2026-11-22)

### Bug Fixes

* **Stockfish analysis:** when the engine can't be downloaded, the message now lists every source with the error it gave, instead of only the last one, so a phone whose DNS blocks the names can be told apart from a mirror that answered with an error. One more GitHub mirror is tried, and the message names the source that failed rather than the download server it redirected to

# [1.13.3](https://github.com/quwi26/Quwis-Patches/compare/v1.13.2...v1.13.3) (2026-11-22)

### Bug Fixes

* **Quwi's Patches settings:** tapping the row before Android has picked up the patched app (a mounted install that has not been restarted yet) now says to restart the phone instead of closing chess.com. The welcome screens, Lichess puzzles and the Lichess review screens handle that case the same way

# [1.13.2](https://github.com/quwi26/Quwis-Patches/compare/v1.13.1...v1.13.2) (2026-11-22)

### Bug Fixes

* **Stockfish analysis:** a phone whose Android is 32-bit now gets Stockfish's 32-bit ARM engine, so the local analysis boards and a Game Review on the phone start instead of saying "Stockfish could not start on this phone". The engine matches the phone's own ABI when patching on the phone; a new "32-bit engine" option covers patching on a computer for such a phone

# [1.13.1](https://github.com/quwi26/Quwis-Patches/compare/v1.13.0...v1.13.1) (2026-11-22)

### Bug Fixes

* **Lichess puzzles:** replaying a puzzle with Retry no longer changes the rating, its graph or the counters again. As on Lichess, only a puzzle's first attempt counts

# [1.13.0](https://github.com/quwi26/Quwis-Patches/compare/v1.12.3...v1.13.0) (2026-11-21)

### New Features

* **App logs:** the app's own recent logs are kept on the phone in a small rotating file and can be read, copied or shared from Quwi's Patches under Help. Android hands an app only its own entries, so nothing else on the phone is captured, and nothing leaves the phone unless you copy or share it. The switch needs a restart like the other startup features

### Bug Fixes

* **Stockfish analysis:** the message about the "Stockfish 19 archive" option now says where the option is in both modes: Settings > Patch options in Simple mode, the patch's own options in Expert mode

# [1.12.3](https://github.com/quwi26/Quwis-Patches/compare/v1.12.2...v1.12.3) (2026-11-21)

### Breaking Changes

* **Morphe:** the bundle is built for Morphe Patcher 2.5.0 and needs Morphe Manager 2.7.0 or newer. An older manager asks to update before patching

### Performance Improvements

* **Patching:** only the resources a patch needs are decoded, so patching takes less time and memory

# [1.12.2](https://github.com/quwi26/Quwis-Patches/compare/v1.12.1...v1.12.2) (2026-11-21)

### Bug Fixes

* **Stockfish analysis:** the 80 MB engine download no longer fails on a phone whose own DNS can't find github.com. GitHub mirrors are tried when github.com or its download server doesn't answer, a new "Stockfish 19 archive" option takes an archive downloaded in a browser instead (both are checked against Stockfish's published SHA-256), and the error says what to check: Private DNS, an ad blocker's DNS or a VPN. A source that stalls is dropped after 30 seconds and the download continues from another one

# [1.12.1](https://github.com/quwi26/Quwis-Patches/compare/v1.12.0...v1.12.1) (2026-11-21)

### Bug Fixes

* **Game Review on your computer:** the benchmark result no longer crashes the app when the settings screen is closed while the computer is still being timed. The same guard covers the network scan's dialog and the results that arrive after the screen has gone

# [1.12.0](https://github.com/quwi26/Quwis-Patches/compare/v1.11.0...v1.12.0) (2026-11-20)

### New Features

* **Discord Rich Presence:** what you are doing on chess.com shows on your Discord profile: a game, a review, a puzzle or just browsing, with a timer. The account is connected once on Discord's own page in the browser, so no password is typed into chess.com and no computer is involved. Discord shows the activity under the bundle's own Discord application name and keeps the status picked in the settings while the phone is connected. It is switched on and off like any other feature in Quwi's Patches

# [1.11.0](https://github.com/quwi26/Quwis-Patches/compare/v1.10.5...v1.11.0) (2026-11-20)

### Breaking Changes

* **Chess.com:** chess.com 4.10.23 and 4.10.18 are no longer supported. The bundle targets 4.10.28 and 4.10.27 only, and Morphe no longer offers the older two

# [1.10.5](https://github.com/quwi26/Quwis-Patches/compare/v1.10.4...v1.10.5) (2026-11-20)

### New Features

* **Chess.com:** chess.com 4.10.28 is a normal supported version now, next to 4.10.27, 4.10.23 and 4.10.18. The experimental app versions switch is no longer needed for it

# [1.10.4](https://github.com/quwi26/Quwis-Patches/compare/v1.10.3...v1.10.4) (2026-11-20)

### Bug Fixes

* **Game Review:** browsing a review no longer starts a Stockfish search on every move. A chess.com or phone review already carries its best moves and its eval bar, so the live search only competed with the screen's animations. Lichess reviews keep it for the moves Lichess did not mark

# [1.10.3](https://github.com/quwi26/Quwis-Patches/compare/v1.10.2...v1.10.3) (2026-11-20)

### Bug Fixes

* **Clone Chess.com:** Morphe recognizes the install it builds as a clone again. The patch declares its package option under the key the manager reads, so the copy gets the Clone tag on the home screen, joins the Clones filter and shows the clone chip in its install info

# [1.10.2](https://github.com/quwi26/Quwis-Patches/compare/v1.10.1...v1.10.2) (2026-11-20)

### Bug Fixes

* **Game Review:** the arrows and eval layers no longer look up the board's getters on every frame. They keep the method handles and the board's square size, so a review's board redraws with less work while its moves are browsed
* **Game Review:** a layer with nothing to draw is skipped before it measures the board

# [1.10.1](https://github.com/quwi26/Quwis-Patches/compare/v1.10.0...v1.10.1) (2026-11-20)

### Bug Fixes

* **Chess.com 4.10.28:** the More screen's Try Premium banner is hidden again, now that it comes from the Go Premium banner provider
* **Lichess Puzzles:** Solve Puzzles goes back above the Lichess button on chess.com 4.10.28, whose menu buttons take one more argument

# [1.10.0](https://github.com/quwi26/Quwis-Patches/compare/v1.9.31...v1.10.0) (2026-11-20)

### New Features

* **Chess.com:** chess.com 4.10.28 is supported as an experimental version, next to 4.10.27, 4.10.23 and 4.10.18. Turn on **Experimental app versions** for the source in Morphe to pick it
* **Chess.com:** Hide Premium-only content and Lichess Puzzles follow 4.10.28's Go Premium package and its rewritten Puzzles hub

# [1.9.31](https://github.com/quwi26/Quwis-Patches/compare/v1.9.30...v1.9.31) (2026-11-20)

### Bug Fixes

* **Quwi's Patches:** Great and Brilliant moves analysis is a separate patch again, selected by default and with its own settings page. The other 1.9.30 changes stay: chess.com's icon colour, separate computer and network pages, and one-line descriptions

# [1.9.30](https://github.com/quwi26/Quwis-Patches/compare/v1.9.29...v1.9.30) (2026-11-20)

### New Features

* **Quwi's Patches:** Great and Brilliant moves analysis is part of Unlimited Game Review now: one patch fewer, with its switch and the brilliant moves your saved reviews found in the Game Review page
* **Quwi's Patches:** Game Review on your computer and Find the computer on the network open their own settings pages, so each page shows only its own settings instead of all of them
* **Quwi's Patches:** the settings descriptions are one line, so the list is shorter and easier to scan

# [1.9.29](https://github.com/quwi26/Quwis-Patches/compare/v1.9.28...v1.9.29) (2026-11-20)

### Bug Fixes

* **Game Review:** a local review on chess.com 4.10.27 opens its results again. 4.10.27 added a second rating field to the review's report card, so the report was built with the older constructor and the screen ended on "Try again" after the analysis had finished. The report is now built from the fields the installed build has, so Stockfish on the phone and Stockfish on your computer work on 4.10.27, and 4.10.23 and 4.10.18 are unchanged

# [1.9.28](https://github.com/quwi26/Quwis-Patches/compare/v1.9.27...v1.9.28) (2026-11-17)

### New Features

* **Chess.com:** chess.com 4.10.27 is supported next to 4.10.23 and 4.10.18, with every patch in this bundle working on all three versions
* **Chess.com:** Customize bottom bar, Hide Premium-only content, Time controls under a minute and Lichess Puzzles follow the classes 4.10.27 renamed, and they still find the older builds' shapes. In Lichess Puzzles the rating summary and the graph's points are built from the model names of the installed build, so the Lichess rating box and graph work on 4.10.27 as well



### Bug Fixes

* **Lichess Puzzles:** Puzzles from Lichess opens the puzzle screen on chess.com 4.10.18 again. The button's listener keeps the activity and the navigation router in fields that are not public there, so the extension found neither and the tap ended with "Couldn't open Lichess puzzles"; they are read whatever their access now, and 4.10.23 is unchanged

# [1.9.26](https://github.com/quwi26/Quwis-Patches/compare/v1.9.25...v1.9.26) (2026-11-09)

### Bug Fixes

* **Game Review:** a signed-out account now reaches the reviewer chooser and can review with Stockfish on the phone or on the computer, instead of the app opening its "Sign up to use this feature." screen. Chess.com's own review and signed-in accounts are unchanged

# [1.9.25](https://github.com/quwi26/Quwis-Patches/compare/v1.9.24...v1.9.25) (2026-11-08)

### Bug Fixes

* **Lichess Puzzles:** the session now follows the puzzle screen through Next, and backing out to the hub right after Next ends it, so a later chess.com puzzle is never taken for a Lichess one. On 4.10.23 chess.com's own guest puzzles are cleared before the first Lichess batch, so the screen no longer starts with a chess.com puzzle and its rating
* **Lichess Puzzles:** the Classic layout's rating box and graph show the Lichess rating and a local rating history on 4.10.23, and Reset rating clears that history too. The in-game settings dialog hides the rows that do nothing in a session: Collect Puzzle Points, Always Show Rating, Show Puzzle Goals, Difficulty and Show Chat Hints
* **Accent color:** the Puzzles tab's path background keeps chess.com's green pair instead of following the accent with only half of its checkerboard

# [1.9.24](https://github.com/quwi26/Quwis-Patches/compare/v1.9.23...v1.9.24) (2026-11-08)

### Bug Fixes

* **Customize bottom bar:** the Train tab now opens Train instead of Watch. chess.com sends that route to Watch for accounts outside its own experiment, so a tap keeps the route the tab was given. Bots and Train can also be moved above the tabs that are already on before they are switched on: the settings page keeps the order of every tab, not only of the ones already shown

# [1.9.23](https://github.com/quwi26/Quwis-Patches/compare/v1.9.22...v1.9.23) (2026-11-08)

### Features

* **Clone Chess.com:** the clone installs as com.chess.quwi by default instead of com.chess.noam, so it no longer carries Noam's name. The last part of the package name is now a patch option, so the clone can be given a name of your own. The rest is unchanged: it still installs next to the real Chess.com app, and leaving the patch off keeps updating your current install

# [1.9.22](https://github.com/quwi26/Quwis-Patches/compare/v1.9.21...v1.9.22) (2026-11-04)

### Bug Fixes

* **Game Review:** moves are marked closer to chess.com. Its Blunder starts at 0.20 expected points, so a move that gives up less than that is now a Mistake, where Lichess's winning chances made it a Blunder. A move that lets go of a winning position the best move still had, or of a forced mate, is a Miss, as chess.com marks it, instead of a Blunder. The winning position and the expected points themselves are still an approximation: chess.com adjusts both to the player's rating and does not publish them. Reviews in Lichess mode keep Lichess's own rules, unchanged

# [1.9.21](https://github.com/quwi26/Quwis-Patches/compare/v1.9.20...v1.9.21) (2026-11-03)

### Features

* **Find the computer on the network:** a patch of its own, next to Game Review on your computer. It adds a "Find on the network" row to the bridge settings that sweeps the phone's own Wi-Fi on the bridge's port and fills in the address sf-bridge answers on, so the address is never read off ipconfig and does not go stale when the router hands out a different one. Only a host that greets the way sf-bridge does is offered; mobile data and VPN interfaces are skipped, and when several bridges answer they are listed with their core counts to choose from
* **Saved addresses:** an address a review connected through is kept, newest first, and a review tries the set address and then the saved ones, so the computer is found again after the router moves it. The settings list them, with a note that an address the network hands out by lease is not worth keeping
* **Find the computer automatically:** a switch, on by default, that lets a review sweep the Wi-Fi once when neither the set address nor a saved one answers, and search where it found the bridge

### Documentation

* **sf-bridge:** the firewall command now allows the port on public networks too (`profile=any remoteip=localsubnet`). Windows ignores a private-only rule on a café, office or co-working network, and the phone then cannot connect at all

# [1.9.20](https://github.com/quwi26/Quwis-Patches/compare/v1.9.19...v1.9.20) (2026-11-03)

### Bug Fixes

* **Customize Home screen:** on 4.10.18 the older Home prints its tiles as `QuickGameTile`, `PuzzleTile`, `DailyPuzzleTile`, `VsBotTile`, `VsCoachTile` and `NextLessonTile`, which the tile filter did not recognise, so hiding Play Online, Puzzles, Daily Puzzle, Play Bots, Play Coach or Lessons did nothing there. They now answer to the same switches as on 4.10.23. Hiding every middle bottom-bar tab and the Puzzles tile from 1.9.18 is unchanged

# [1.9.19](https://github.com/quwi26/Quwis-Patches/compare/v1.9.18...v1.9.19) (2026-11-03)

### Bug Fixes

* **Stockfish analysis:** the 80 MB Stockfish download was cached in the system's temp folder, which cleaners, updates and Android's own cache handling empty, so every re-patch downloaded it again. The cache now lives in the user's home folder on a computer and in the patcher's app data on a phone. A copy left in temp is moved there once, and an existing copy is checked against its SHA-256 before it is reused

# [1.9.18](https://github.com/quwi26/Quwis-Patches/compare/v1.9.17...v1.9.18) (2026-11-03)

### Bug Fixes

* **Customize bottom bar:** Puzzles no longer stays pinned right after Play: every tab between Home and More, Puzzles included, follows the saved order. Turning every middle tab off now leaves just Home and More instead of bringing the app's defaults back
* **Customize Home screen:** on 4.10.23 hiding and reordering the tiles was silently ignored, because the section was rebuilt through a constructor that version no longer has. It is now rebuilt through the app's own copy helper, so the tiles change again. The redesign's Recommended Match row reuses the Challenges section, so "Suggested opponents" and "Challenges" are now told apart by the section title and keep working independently
* **Quwi's Patches settings:** Home changes now show the restart bar, since the Home content is cached until the app restarts, instead of claiming they appear when you go back

# [1.9.17](https://github.com/quwi26/Quwis-Patches/compare/v1.9.16...v1.9.17) (2026-11-03)

### Bug Fixes

* **Game Review:** on 4.10.23 a castling move was handed to the app as king-takes-rook (`e1h1`), which the app's replayer no longer accepts, so the review crashed with a bare `NullPointerException`. Moves are now named by the app's own converter, and castling is normalised when that converter is absent. A game whose moves still cannot be read now stops with the review's error screen instead of crashing

# [1.9.16](https://github.com/quwi26/Quwis-Patches/compare/v1.9.15...v1.9.16) (2026-11-03)

### Bug Fixes

* **Notification prompt:** on some EMUI devices the system returns its own wrapper around the adaptive launcher icon. The app dropped it and asked Compose to read the `<adaptive-icon>` XML, which Compose cannot do, and the notification prompt crashed. The prompt now keeps the drawable the system returned and converts it to a bitmap as before

# [1.9.15](https://github.com/quwi26/Quwis-Patches/compare/v1.9.14...v1.9.15) (2026-11-03)

### Bug Fixes

* **Arrows in games:** bot games no longer show the floating Arrows and Clear panel; it covered the board and is being replaced with proper bar buttons later. Live, daily, archived, pass and play, and coach games keep their buttons

# [1.9.14](https://github.com/quwi26/Quwis-Patches/compare/v1.9.13...v1.9.14) (2026-11-03)

### Bug Fixes

* **Arrows in reviews:** the Analysis screen is left alone again. Its bottom bar is built from a branch per state, so the two buttons could not be placed in it; Game Review keeps its own Arrows and Clear
* **Arrows in games:** bot games get the floating Arrows and Clear chip back. The patch stopped adding the chip after trying the bot bar, and the bot bar's buttons were only drawn in one game state
* **Stockfish analysis:** the patch log now says when the 80 MB engine is already downloaded and when a download starts, so missing progress lines are no longer puzzling

# [1.9.13](https://github.com/quwi26/Quwis-Patches/compare/v1.9.12...v1.9.13) (2026-11-03)

### Bug Fixes

* **Arrows in reviews:** Game Review's bar is rebuilt from the app's own actions every time it is drawn, so Clear is usually not in the list yet. Removing it then stopped Arrows from being added, and the bar came up without either button. Arrows is added whether or not Clear was there, and Clear still folds away while drawing is off

# [1.9.12](https://github.com/quwi26/Quwis-Patches/compare/v1.9.8...v1.9.12) (2026-11-03)

### Bug Fixes

* **Patching:** the bundle is built with Morphe patcher 2.1.0, the version Morphe 2.3.0 ships, so patching no longer warns that it was built for the older patcher 1.14.1. The patches themselves are unchanged

# [1.9.11](https://github.com/quwi26/Quwis-Patches/compare/v1.9.10...v1.9.11) (2026-11-02)

### Bug Fixes

* **Bundle:** 1.9.10 was packaged without the compiled patch code, so Morphe showed no patches in it. The bundle ships it again; everything from 1.9.10 is unchanged

# [1.9.10](https://github.com/quwi26/Quwis-Patches/compare/v1.9.9...v1.9.10) (2026-11-02)

### Bug Fixes

* **Arrows in reviews:** the Analysis bar's buttons no longer disappear when the screen is built before the switch is read. The draw button follows the reviews switch each time the bar is shown, and a button that stays hidden is written to the log
* **Arrows in reviews:** Clear now appears next to Arrows only while drawing is on, and folds away when Arrows is pressed again. Game Review and the Analysis bars save the space; game bars keep both buttons as before

# [1.9.9](https://github.com/quwi26/Quwis-Patches/compare/v1.9.7...v1.9.9) (2026-11-02)

### Bug Fixes

* **Stockfish analysis:** the 80 MB engine download no longer starts over after a timeout. It is kept in a partial file and continued with a Range request, and the patch log shows the progress every 10%, so a slow connection can finish in several tries

# [1.9.8](https://github.com/quwi26/Quwis-Patches/compare/v1.9.5...v1.9.8) (2026-11-02)

### Bug Fixes

* **Stockfish analysis:** the 80 MB engine download no longer starts over after a timeout. It is kept in a partial file and continued with a Range request, and the patch log shows the progress every 10%, so a slow connection can finish in several tries

# [1.9.7](https://github.com/quwi26/Quwis-Patches/compare/v1.9.6...v1.9.7) (2026-11-02)

### Bug Fixes

* **Arrows in reviews:** pressing Arrows in Game Review answered "open a board first" because that screen's board was built without the marks layers. The button now finds the board already on screen and adds the layers before it starts drawing
* **Arrows:** 4.10.23 renamed the newer board's piece layer, so the arrows layers were not added to it; the patch now passes that version's own class name to the extension
* **Arrows in reviews:** the Analysis bar's buttons read their tag from the layout attributes when they are created, so they follow the reviews switch instead of being hidden when the tag is read late

# [1.9.6](https://github.com/quwi26/Quwis-Patches/compare/v1.9.5...v1.9.6) (2026-11-02)

### Bug Fixes

* **Arrows in reviews:** Game Review's bottom bar wraps each of its actions in a small holder class before drawing them, so the Arrows and Clear actions added as plain actions were skipped and the floating buttons were switched off at the same time, leaving none. They are now wrapped the same way, and the buttons appear next to Show, Best, Skills or Retry, and Share
* **Arrows in reviews:** a single-action review bar keeps a fixed-size list, which cannot take the two new actions; it is replaced with a growable one first

# [1.9.5](https://github.com/quwi26/Quwis-Patches/compare/v1.9.4...v1.9.5) (2026-11-02)

### Bug Fixes

* **Patching:** the patch set no longer runs out of memory on phones with little RAM. Two scans, Customize bottom bar and Lichess puzzles, made every class they visited mutable, and every mutable class is rewritten into a new DEX file; they now read the app's classes unchanged and make mutable only the few that get a hook. Checks that only test whether a class exists no longer make it mutable either

# [1.9.4](https://github.com/quwi26/Quwis-Patches/compare/v1.9.3...v1.9.4) (2026-11-01)

### Bug Fixes

* **Arrows in games:** on 4.10.23 the bot game's bottom bar is a Compose row of the app's own buttons, so Arrows and Clear join it there and the floating chip is gone
* **Arrows in reviews:** 4.10.23's new Analysis screen draws its own Compose bar too; Arrows and Clear are added to it, next to its buttons
* **Arrows in reviews:** Game Review's bar no longer crashes when it shows the condensed paywall. That state wraps each action in another class, so the Arrows and Clear actions are only added to the plain list

# [1.9.3](https://github.com/quwi26/Quwis-Patches/compare/v1.9.2...v1.9.3) (2026-11-01)

### Bug Fixes

* **Chess.com:** opening Settings on 4.10.23 no longer crashes. Hide Premium-only content filtered the settings rows into a plain List and stored it in an ArrayList field, which the verifier rejects; the copy is cast to the field's type now
* **Arrows in reviews:** the buttons in Game Review's bottom bar are found again. The action class was looked up by its smali name instead of its Java name, so the lookup failed and the bar stayed empty

# [1.9.2](https://github.com/quwi26/Quwis-Patches/compare/v1.9.1...v1.9.2) (2026-11-01)

### Bug Fixes

* **Chess.com:** Lichess puzzles no longer crash on opening. The empty path stats were returned as a plain object, which the app's verifier rejects; they are cast back to their own type now
* **Arrows in reviews:** Arrows and Clear now sit in Game Review's own bottom bar, as two more of its buttons, instead of a floating chip over the board

### Features

* **Chess.com:** a new optional patch, Crash details, shows a crash on a screen of its own with the stack trace and a Copy button, so a report can include what went wrong

# [1.9.1](https://github.com/quwi26/Quwis-Patches/compare/v1.9.0...v1.9.1) (2026-11-01)

### Bug Fixes

* **Chess.com:** Lichess puzzles show the rating on 4.10.23 again. The Classic layout's path stats are empty in guest mode, so the rating chip and the user rating read zero; they now carry the Lichess rating, and the review state's own rating stays in step during a session

# [1.9.0](https://github.com/quwi26/Quwis-Patches/compare/v1.8.0...v1.9.0) (2026-11-01)

### Features

* **Chess.com:** a separate Arrows in reviews patch adds Arrows and Clear to Game Review, where a small chip over the board switches drawing on, and to the Analysis boards, where they sit in the bottom bar
* **Chess.com:** Arrows in games is back to the game bars only; the Analysis board belongs to Arrows in reviews now, and the two features can be switched on and off independently

# [1.8.0](https://github.com/quwi26/Quwis-Patches/compare/v1.7.2...v1.8.0) (2026-11-01)

### Features

* **Chess.com:** Arrows in games now also adds Arrows and Clear to the Analysis board's bottom bar, so arrows and marked squares can be drawn while analysing a game, not only during play

# [1.7.2](https://github.com/quwi26/Quwis-Patches/compare/v1.7.1...v1.7.2) (2026-11-01)

### Bug Fixes

* **Chess.com:** Lichess puzzles are scored on 4.10.23 again; the score constructor's error type changed, so the local scoring fell back to chess.com's API and every wrong move or finish showed its dead-end error
* **Chess.com:** the solved Lichess puzzle screen has its XP, stats and bonuses (empty, as guest puzzles have none), instead of reading nulls
* **Chess.com:** Next opens the next Lichess puzzle during a session instead of asking chess.com for a rated one and hitting the free daily limit; chess.com's own puzzles keep their Next

# [1.7.1](https://github.com/quwi26/Quwis-Patches/compare/v1.7.0...v1.7.1) (2026-10-31)

### Bug Fixes

* **Chess.com:** the Lichess puzzles caption on the welcome screen uses the new Quwi's Patches name too

# [1.7.0](https://github.com/quwi26/Quwis-Patches/compare/v1.6.21...v1.7.0) (2026-10-31)

### New Features

* **Chess.com:** the in-app screen is now called Quwi's Patches, and the About line names Great and Brilliant moves

### Bug Fixes

* **Chess.com:** board coordinates are visible again: Board colors swapped the dark and light coordinate colours, so in a review the letters and numbers matched the squares under them (Noam's issue 28)

# [1.6.21](https://github.com/quwi26/Quwis-Patches/compare/v1.6.20...v1.6.21) (2026-10-31)

### Improvements

* **Chess.com:** the bundle is now Quwi's Chess Patches and lives at github.com/quwi26/Quwis-Patches; it is still a fork of Noam's Morphe Patches, GPL-3.0, with the same three Game Review patches
* **Chess.com:** the wrong Brilliant mark report link works again - Issues are enabled in the repository

# [1.6.20](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.19...v1.6.20) (2026-10-31)

### Improvements

* **Chess.com:** Game Review on your computer and Great and Brilliant moves analysis are selected by default again, as they were part of Unlimited Game Review before the split

# [1.6.19](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.18...v1.6.19) (2026-10-31)

### New Features

* **Chess.com:** the fork's Game Review additions are separate patches. Unlimited Game Review is the base; Game Review on your computer adds the fourth reviewer, and Great and Brilliant moves analysis adds the Great (!) and Brilliant (!!) marks. Both add-ons need Unlimited Game Review from this bundle, and a second Unlimited Game Review from another source still cannot be applied to the same app. After updating, select the two add-ons to keep the computer reviewer and the marks

### Improvements

* **Chess.com:** Stockfish on your computer no longer needs the Stockfish analysis patch: the search runs on the computer, so the phone's engine is not loaded for it

# [1.6.18](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.17...v1.6.18) (2026-10-31)

### Bug Fixes

* **Chess.com:** Time controls under a minute no longer moves the increment slider's minimum: the shared stepper is told apart by a range-safe check, which also clears the assembler warning on 4.10.23

# [1.6.17](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.16...v1.6.17) (2026-10-31)

### Bug Fixes

* **Chess.com:** Brilliant now asks whether you were already winning without the move, not whether the move itself wins outright: sacrifices that force mate or turn a level game into a big advantage are marked again

# [1.6.16](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.15...v1.6.16) (2026-10-31)

### Bug Fixes

* **Chess.com:** a sacrifice in an already won game is no longer marked Brilliant, where the old "winning outright" cutoff let a +9 position through and the mark depended on the review depth

# [1.6.15](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.14...v1.6.15) (2026-10-31)

### Bug Fixes

* **Chess.com:** Noam's Patches is back in the More tab on 4.10.23, where the row model keeps only its Kotlin constructor with default values

# [1.6.14](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.13...v1.6.14) (2026-10-31)

### Bug Fixes

* **Chess.com:** a sacrifice that leaves the game dead equal is no longer marked Brilliant: a bishop given for a pawn in a drawn endgame sat exactly on the 50% boundary of expected points

# [1.6.13](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.12...v1.6.13) (2026-10-31)

### New Features

* **Chess.com:** chess.com 4.10.23 is supported next to 4.10.18, with every patch in this bundle working on either version
* **Chess.com:** in 4.10.23 bot games, where the bar takes no buttons, a small chip over the board switches Arrows and clears the marks

### Improvements

* **Chess.com:** the engine review and the local Stockfish analysis read 4.10.23's renamed PGN parser, position accessors, move converter and review data classes
* **Chess.com:** the manager's changes button now shows this changelog instead of a single description

# [1.6.12](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.11...v1.6.12) (2026-10-31)

### New Features

* **Chess.com:** brilliant moves found by your reviews open the game at that move on chess.com when the review saved the game's address
* **Chess.com:** a "Report a wrong mark" row opens a GitHub issue with fields for the game, the move and what chess.com says

### Improvements

* **Chess.com:** a saved review keeps the game's address next to the moves, and reviews saved by an older version pick it up when the game is opened again

# [1.6.11](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.10...v1.6.11) (2026-10-31)

### Bug Fixes

* **Chess.com:** in the Brilliant check an ordinary trade no longer counts as a sacrifice, and a check only offers the checking piece

# [1.6.10](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.9...v1.6.10) (2026-10-31)

### Bug Fixes

* **Chess.com:** a pawn no longer counts as attacking every square on its file, which had marked some moves Brilliant that were not

# [1.6.9](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.8...v1.6.9) (2026-10-31)

### Improvements

* **Chess.com:** Brilliant is now checked as a real sacrifice by static exchange instead of material in the engine's line, so quiet moves are not marked for a brief loss in a trade
* **Chess.com:** a move within 2% of the best one can still be Brilliant, as chess.com puts it

# [1.6.8](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.7...v1.6.8) (2026-10-30)

### New Features

* **Chess.com:** Brilliant moves are marked in engine reviews
* **Chess.com:** Noam's Patches lists the brilliant moves your saved reviews found

# [1.6.7](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.6...v1.6.7) (2026-10-30)

### New Features

* **Chess.com:** Great moves are marked in engine reviews, with a switch in Noam's Patches
* **Chess.com:** the engine searches two lines per move, which is how a Great move is told from the only good one
* **Chess.com:** Game Review depth is chosen per reviewer

# [1.6.6](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.5...v1.6.6) (2026-10-30)

### Improvements

* **Chess.com:** the settings say "your computer" everywhere, never the author's machine
* **Chess.com:** the bridge that runs Stockfish on your computer ships in the repository, with a README and test scripts

# [1.6.5](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.4...v1.6.5) (2026-10-30)

### New Features

* **Chess.com:** the phone and the computer have their own review depth
* **Chess.com:** a benchmark button measures the bridge before a review

# [1.6.4](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.3...v1.6.4) (2026-10-30)

### Improvements

* **Chess.com:** the bundle carries chess.com patches only

# [1.6.3](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.2...v1.6.3) (2026-10-30)

### Bug Fixes

* **Chess.com:** Stockfish's threads and hash follow your computer, not the phone

# [1.6.2](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.1...v1.6.2) (2026-10-30)

### Improvements

* **Chess.com:** the bundle is called Noam's Morphe Patches Stockfish+

# [1.6.1](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.6.0...v1.6.1) (2026-10-30)

### Bug Fixes

* **Chess.com:** the bundle is built with its patch list and carries classes.dex, so Morphe loads it

# [1.6.0](https://github.com/quwi26/Noams-Morphe-Patches-StockfishPlus/compare/v1.5.0...v1.6.0) (2026-10-30)

### New Features

* **Chess.com:** Game Review can run on Stockfish over your local network, on your own computer
