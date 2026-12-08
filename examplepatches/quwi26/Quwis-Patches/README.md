<h1 align="center">Quwi's Chess Patches</h1>

<p align="center">
  A fork of <a href="https://github.com/ImNoammm/Noams-Morphe-Patches">Noam's Morphe Patches</a> for chess.com only,<br>
  with Game Review on your own computer, Great/Brilliant marks, and Discord Rich Presence.
</p>

<p align="center">
  <a href="https://github.com/quwi26/Quwis-Patches/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/quwi26/Quwis-Patches?label=release"></a>
  <a href="https://github.com/quwi26/Quwis-Patches/releases"><img alt="Downloads" src="https://img.shields.io/github/downloads/quwi26/Quwis-Patches/total"></a>
  <a href="https://github.com/quwi26/Quwis-Patches/commits/main"><img alt="Last commit" src="https://img.shields.io/github/last-commit/quwi26/Quwis-Patches"></a>
</p>

<p align="center">
  <img alt="Morphe patches" src="https://img.shields.io/badge/Morphe-patches-3DDC84?logo=android&logoColor=white">
  <a href="LICENSE"><img alt="GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-lightgrey"></a>
</p>

<p align="center"><sub>If you found this project helpful, please consider giving it a ⭐ on GitHub!</sub></p>

## Install

1. Add this source to [Morphe](https://morphe.software) Manager once -
   [Add to Morphe](https://morphe.software/add-source?github=quwi26/Quwis-Patches) - or paste the URL into
   **Sources**:

   ```
   https://raw.githubusercontent.com/quwi26/Quwis-Patches/main/patches-bundle.json
   ```

2. Patch chess.com **4.10.33**, **4.10.31**, **4.10.29**, **4.10.28** or **4.10.27**. **Unlimited Game Review** and its
   two add-ons are selected by default; uncheck the add-ons for a plain Unlimited Game Review.

3. Sign in with an email and a password, not with Google - see
   [Signing in after patching](#signing-in-after-patching).

A **root mount** works too: Android keeps the stock app's manifest, so the settings screen opens in a dialog there
instead of a screen of its own, and the Lichess login page does the same. The app log screen, the crash screen,
the Discord login and Lichess's review in the app's own browser are separate screens and need a normally
installed patched app.

## What this fork adds

Six patches, all for chess.com:

- **Great and Brilliant moves analysis** - marks chess.com's “!” and “!!” in a review by Local Stockfish or by
  Stockfish on your computer. Great is the engine's own best move when it was also the only one that kept the
  game good (PrathxmOp's `greatFind` rule, on the second-best line's expected points); Brilliant is a best or
  nearly best move that offers material for good (the sacrifice is read by static exchange on the position
  after the move - in the engine's line an ordinary trade is briefly down a piece too, which used to mark
  quiet moves). Great needs two lines from the engine, so it has a switch in the settings; Lichess's own
  reviews stay as Lichess sends them. The settings list the brilliant moves the saved reviews found -
  chess.com counts its own Insights on its servers, and only for Diamond.

- **Unlimited Game Review** - the base. Game Review asks who reviews the game: chess.com, Lichess's servers
  (with your Lichess account) or, with Stockfish analysis, Stockfish on your phone, offline and without the
  daily limit. The phone and Lichess judge moves the Lichess way (?! ? ??, accuracy and centipawn loss) in
  chess.com's own review screen, and the phone marks the rest Best, Excellent or Good, as chess.com does.
  Reviews are saved, so a game opens straight away the next time. On chess.com 4.10.33 the coach also
  explains the moves in local reviews, with chess.com's own explanation engine reading the phone's
  Stockfish evaluations; the marks stay the phone's.

- **Game Review on your computer** - adds the fourth reviewer, “Stockfish on your computer”: instead of
  searching on the phone, the review is searched by [`sf-bridge`](#stockfish-on-your-computer) on your
  computer over the local network, with the same Stockfish 19 and the same Lichess-style marks. A review that
  took a minute on the phone takes seconds. It has its own depth (Fast 100k, Standard 300k, Deep 1M, Maximum
  5M nodes a move) and thread count, and a benchmark in the settings.

- **Arrows in reviews** - Arrows and Clear in Game Review's own bottom bar and on the Analysis boards, so arrows
  and marked squares can be drawn while analysing a game. Noam's **Arrows in games** stays separate.

- **Global Crash Handler** - if the app crashes, a screen of its own shows what went wrong, with the details
  ready to copy into a report. Turn it off for chess.com's usual crash dialog.

- **Discord Rich Presence** - shows what you are doing on chess.com in Discord: a game, a review, a puzzle
  or just browsing, plus how long you have been on. The account is connected once on Discord's own page
  in the browser, so no password is typed into chess.com and no computer is involved. Discord shows the
  activity under this bundle's own Discord application name, not chess.com, and while the phone is
  connected the status picked in the settings stays on every device. Switch it off under Quwi's Patches.

> **The two add-ons** work only with **Unlimited Game Review from this bundle**: select it too. Two Unlimited
> Game Review patches, one from this bundle and one from Noam's or hyzor's, cannot be applied to the same app -
> they hook the same methods and share the same extension, so the second one fails.

The patches for other apps (Block Blast, Gboard, Geocaching) are **not** in this bundle.

The rest of the patches are Noam's work, kept here and brought up to chess.com 4.10.33, 4.10.31, 4.10.29,
4.10.28 and 4.10.27 by this fork:

- arrows in games
- board and accent colours, AMOLED black
- the website's Arcade animations
- custom Home and bottom bar
- time controls under a minute
- offline Stockfish analysis on the phone
- Lichess reviews and offline Lichess puzzles
- every bot unlocked
- no daily Play Coach limit, Premium content, no ads or rating prompts

All of it is switched on and off under **More → Quwi's Patches**.

## Fair play

This bundle is for analysing games that are already over: Game Review, the analysis boards, the game explorer and
finished games. It adds no engine help during a live game. The Stockfish features are gated to those screens, and a
fair-play gate stops the analysis flow while a game against a person is on screen. The engine itself stays on your
phone or on your computer - no position is sent to a third-party analysis service.

The GPL-3.0 licence lets anyone fork this code. That does not mean I support what a fork does with it. I do not
support, endorse or help with forks and derivatives that add in-game engine hints, best-move arrows during live
games, or any other form of engine assistance, whether on chess.com or anywhere else. A fork like that is its
author's work, not this project, and I will not merge such changes here.

A reminder for anyone tempted: chess.com's fair-play detection is well trained against cheaters. It does not look
for a patched APK - it looks at the moves, the timing and the history of an account, and it has years of data on
engine-assisted play. Accounts get closed, ratings and titles get removed, and a patched app does not hide that.
Engine help in a rated or live game is cheating, and it is against chess.com's rules.

## Signing in after patching

**Sign in with Google** does not work in a patched app, and neither do Log In With Facebook or Sign in with
Apple. A patched app is signed with a different certificate, and Google uses the package name and the SHA-1 of
that certificate to check that the sign-in comes from chess.com's own app. The check runs on Google's side,
against chess.com's project, so nothing on the phone can fix it: a different Google account, Google Play services
and MicroG all end at the same refusal (a normally installed MicroG cannot serve Sign in with Google at all -
only a system install gets that far - and even then the certificate would not match). **Clone Chess.com** adds
one more mismatch, because it changes the package name as well.

To get in, add a password to the account once and then use it in the app:

1. open [chess.com](https://www.chess.com) in a browser and sign in the way you always do
   (Google, Facebook or Apple);
2. go to **Settings → All Settings → Account** and add an email and a password for future sign-ins;
3. in the patched app, log in with that email (or username) and password.

If the account already has a password, the usual **Forgot password?** email works as well.

## Discord Rich Presence

**More → Quwi's Patches → Discord Rich Presence → Connect Discord** opens Discord's own page in the browser.
After **Authorize**, the app comes back connected and friends see what you are doing on your profile:

- the screen you are on - a game, a review, a puzzle, a lesson or just browsing - and how long you have been on;
- the card reads **Playing Chess.com**, under this bundle's own Discord application;
- while the phone is connected, the status picked in the settings (Online, Idle or Do Not Disturb) stays on every
  device you use. **Invisible** is not offered, because it would hide the activity too.

No password is typed into chess.com and no computer is involved: the page is Discord's own, and the app keeps the
token Discord gives it. Only the line above is sent - not the moves, the opponent or the result, and no chess.com
account is linked. The connection can be removed at any time with **Disconnect** in the same settings page, or in
Discord under **Settings → Authorized Apps**.

The phone needs a working route to Discord, the same as the Discord app itself. The activity disappears when
chess.com is closed, because the session lives only while the app does.

## Stockfish on your computer

The computer runs `sf-bridge`, which starts a Stockfish per connection and passes UCI through a plain TCP socket:

```
server: sf-bridge 1 cores 12
client: auth <token>
server: auth ok
... plain UCI from there
```

Patch your app with **Unlimited Game Review** and **Game Review on your computer** from this bundle, then in the app:
**More → Quwi's Patches → Game Review on your computer**, and fill in

- **Computer address** - `192.168.1.10:7892` (the computer's address on the same Wi-Fi), or press **Find on the network** and let the app fill it in;
- **Token** - the one sf-bridge prints when it starts (`token.txt` next to it);
- **Find on the network** - from the patch of the same name: sweeps this Wi-Fi on the bridge's port and fills the address in, so it never has to be read off ipconfig; addresses that worked are kept and tried first next time;
- **Computer Stockfish depth** - its own budget, apart from the phone's;
- **Computer Stockfish threads** - Auto uses every core the computer reports, with 32 MB of hash each.

Press **Test the connection**; it should answer “The computer answered: its Stockfish is ready.”
**Benchmark your computer** then runs 100k, 300k, 1M and 5M nodes on one position each, over one engine,
with the start-up time kept separate — on an i5-12450H that is 0.55 s to start and 0.08 / 0.12 / 0.28 /
1.16 s for the four budgets. The review chooser offers **Stockfish on your computer** next to chess.com,
Local Stockfish and Lichess.

### The bridge itself

It is in [`bridge/`](bridge/README.md) of this repository: one `server.js` with no dependencies, plus
`test-tcp.mjs` and `bench-tcp.mjs` to check it from a terminal. In short:

1. Install [Node.js](https://nodejs.org) and download [Stockfish](https://stockfishchess.org/download/);
2. put `server.js` and `stockfish.exe` in one folder and run `node server.js`;
3. allow TCP 7892 through the firewall (the exact command is in [bridge/README.md](bridge/README.md));
4. type the address and the token it prints into the app, and press **Test the connection**.

Nothing is sent anywhere else: the bridge only waits for your phone on your own network, and the
phone talks to your computer on that network only.

## Credits

Most patches are [Noam's](https://github.com/ImNoammm/Noams-Morphe-Patches) (GPL-3.0), which itself builds on
PrathxmOp's work. Without Noam's Morphe Patches this project would not exist: the patch tree and extension
started as his work, and this fork adds the features listed above, including the computer reviewer, Arrows
in reviews, Discord Rich Presence and the chess.com 4.10.33, 4.10.31, 4.10.29, 4.10.28 and 4.10.27
updates. The chess.com 4.10.27 support follows
[hyzor's port](https://github.com/hyzor/hyzor-morphe-patches) (GPL-3.0) of the same patches. The crash screen
is [PrathxmOp's crash handler](https://github.com/PrathxmOp/Prathxm-Patches) (GPL-3.0), renamed so Morphe sees
it as the same patch when both bundles are added. Discord Rich Presence follows the OAuth2 and gateway recipe of
[ArchiveTune](https://github.com/rukamori/ArchiveTune) (GPL-3.0), rewritten for this extension. If you want the
patches for other apps too, use Noam's own source.

## Building

```
./gradlew :patches:generatePatchesList   # patch list, then...
./gradlew :patches:buildAndroid          # ...the bundle with classes.dex (assemble alone has no dex)
```

The bundle lands in `patches/build/libs/patches-<version>.mpp`. Building needs JDK 21+, the Android SDK
(`ANDROID_HOME`), and GitHub Packages credentials for the Morphe plugin (`gpr.user` / `gpr.key` in
`~/.gradle/gradle.properties`).
