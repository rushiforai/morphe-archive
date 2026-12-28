<h1 align="center">Showshin's Patches</h1>

<p align="center">
  <strong>Best Chess Patch right now</strong> — Morphe patches for Chess.com Android (<strong>4.10.40+</strong>)<br>
  with Local &amp; PC Stockfish 19 + Cloud Eval, Tactical &amp; Evil Levy Coach commentary, Chessigma in-app review, Great/Brilliant/Tricky marks, Prefer IPv4, Discord Rich Presence, and 10-language UI.
</p>

<p align="center">
  <a href="https://github.com/Showshin/Showshin-Patches/releases/latest"><img alt="Latest release" src="https://badgen.net/github/tag/Showshin/Showshin-Patches?label=release"></a>
  <a href="https://github.com/Showshin/Showshin-Patches/releases"><img alt="Downloads" src="https://badgen.net/github/assets-dl/Showshin/Showshin-Patches/total?label=downloads"></a>
  <a href="https://github.com/Showshin/Showshin-Patches/commits/main"><img alt="Last commit" src="https://badgen.net/github/last-commit/Showshin/Showshin-Patches"></a>
</p>

<p align="center">
  <img alt="Morphe patches" src="https://badgen.net/badge/Morphe/patches/3DDC84">
  <a href="LICENSE"><img alt="GPL-3.0" src="https://badgen.net/github/license/Showshin/Showshin-Patches"></a>
</p>

## Install

1. Add this source to [Morphe](https://morphe.software) Manager once —
   [Add to Morphe](https://morphe.software/add-source?github=Showshin/Showshin-Patches) — or paste the URL into **Sources**:

   ```
   https://raw.githubusercontent.com/Showshin/Showshin-Patches/main/patches-bundle.json
   ```

2. Patch **Chess.com 4.10.40** (or newer supported builds) using a full/universal APK or `.apkm` bundle containing `lib/arm64-v8a` (or `lib/armeabi-v7a` on 32-bit devices). Do not patch a standalone split `base.apk` without native libraries.

3. Sign in with an email/username and password — see [Signing in after patching](#signing-in-after-patching).

## Highlights

33 patches for Chess.com (`com.chess`), all configurable under **More → Showshin's Patches**:

- **Multi-language Patch UI (10 languages + Auto)** — **Auto** plus **English, Tiếng Việt, Русский, Español, 中文, Português, Français, Deutsch, हिन्दी, and Bahasa Indonesia**, switchable live under **More → Showshin's Patches → General → Language** without restarting the app.
- **Account switcher** — Hold your profile picture on the Home screen (or open **Showshin's Patches → Account switcher**) to switch between locally saved Chess.com accounts. Sessions stay 100% local in `no_backup` encrypted with **Android Keystore (AES-256-GCM)**, passwords (`pref_password`) are never saved, and an automatic 24-hour check notifies you if an inactive session expires. *(**ToS notice:** Chess.com's Terms of Service allow **one account per person** unless approved; keeping or switching between many accounts is strongly discouraged.)*
- **Unlimited Game Review** — Choose between **Chess.com**, **Local Stockfish 19** (offline on your phone, accelerated with sequential Lichess Cloud Eval prefetch), **Stockfish on your computer** (over Wi-Fi via `sf-bridge`), **Lichess** (servers or in-app board), or **Chessigma** (in-app WebView via Chessigma's public API, no login required). Reviews are saved locally.
- **Offline Tactical Coach commentary (built into Unlimited Game Review)** — 100% offline tactical explanations across 10 languages, board highlights, and all 13 native animated coach expressions in Stockfish and Lichess Game Reviews.
- **Lichess Puzzles + Sync Elo** — play millions of Lichess puzzles offline in Chess.com's puzzle screen with local Glicko-2 rating, with **Lichess login** and one-tap **Sync Elo** from **Lichess** or your signed-in **Chess.com** account (`Puzzle` / `Rapid` / `Blitz`).
- **Google sign-in (MicroG-RE)** — restores Google account sign-in on non-root patched installs via MicroG-RE (while automatically leaving native Google Play Services untouched on root mounts).
- **Prefer IPv4** — Sorts IPv4 ahead of IPv6 (keeping IPv6 as fallback) in OkHttp's system DNS lookup and Lichess requests to eliminate 10–50s loading stalls on networks with broken IPv6 routes.
- **Great (`!`), Brilliant (`!!`) and Tricky (`!?` Beta) moves analysis** — Marks Great, Brilliant, and tactical trap Tricky moves in Local Stockfish and Computer Stockfish reviews using MultiPV 2 and static exchange evaluation.
- **Game Review on your computer & Network Scan** — Offload Stockfish 19 analysis to your PC or remote Node.js host (`sf-bridge`, included in [bridge/](bridge/README.md) with pre-warmed Stockfish & `batch 1` WAN chunking) with automatic subnet discovery, depth/thread presets, parallel search on ≥8-thread PCs, and built-in benchmark.
- **Arrows in reviews & games + All-square coordinates** — Draw arrows and highlight squares in live, bot/coach, and Game Review / Analysis boards, plus optional subtle `a1–h8` coordinates on every square.
- **Discord Rich Presence** — OAuth2 + PKCE straight from the phone (no password typed into Chess.com, no PC required).
- **Board, Theme & Layout** — Custom accent colors, board colors, **Unlock all themes** (all boards, piece sets and sounds, including event/award locks), Arcade animations, custom Home screen & bottom bar, Disable `FLAG_SECURE` (screenshots & screen recording), Clone Chess.com (`com.chess.showshin`).
- **Unlock, Privacy & Less Clutter** — Unlock all bots, Unlimited Play Coach, Unlock Premium content, time controls under a minute (down to 10s), **Disable telemetry** (blocks AppsFlyer, Facebook AppEvents, Firebase Analytics/Performance/Crashlytics & navigation tracking to save battery while keeping push notifications), Hide Premium-only content, Limits as toasts, No ads, No rating prompts, Global Crash Handler, App logs, and in-app **Report a bug / Request a feature** form to GitHub Issues.

> **Root mount note:** Android keeps the stock app's manifest on a root mount, so **Showshin's Patches** and Lichess login open in a dialog there. Separate screens (App logs, Crash screen, Discord login, and Lichess/Chessigma in-app WebViews) require a normal non-root install.

## Fair play

This bundle is strictly for post-game analysis (Game Review, analysis boards, finished games) and offline training. It adds no engine assistance during live games against human opponents; a fair-play gate blocks analysis while a live game is on screen.

## Signing in after patching

Non-root patched and cloned installs use a new APK signature, so Google/Facebook/Apple native sign-in won't authenticate directly unless you root-mount over the stock APK. Add a password to your Chess.com account once at [chess.com](https://www.chess.com) (**Settings → Account**), then log in with email/username and password.

## Building

Requires **JDK 21+**, **Android SDK** (`ANDROID_HOME`), and GitHub Packages credentials with `read:packages` (`gpr.user`/`gpr.key` in `~/.gradle/gradle.properties` or `GITHUB_ACTOR`/`GITHUB_TOKEN` environment variables):

```bash
./gradlew :patches:buildAndroid :patches:generatePatchesList
```

The built bundle is written to `patches/build/libs/patches-<version>.mpp` and updates `patches-list.json`.

## Credits

Licensed under **GNU General Public License v3.0** ([LICENSE](LICENSE)).

- Built upon [Quwi's Patches](https://github.com/quwi26/Quwis-Patches) (GPL-3.0) and [Noam's Morphe Patches](https://github.com/ImNoammm/Noams-Morphe-Patches) (GPL-3.0).
- Includes contributions originally ported from [Prathxm-Patches](https://github.com/PrathxmOp/Prathxm-Patches) (GPL-3.0), [hyzor-morphe-patches](https://github.com/hyzor/hyzor-morphe-patches) (GPL-3.0), and [ArchiveTune](https://github.com/rukamori/ArchiveTune) (GPL-3.0).
- Uses official [Stockfish 19](https://stockfishchess.org/) binaries verified by SHA-256 and [Chessigma](https://www.chessigma.com/) public API for in-app Chessigma reviews.
