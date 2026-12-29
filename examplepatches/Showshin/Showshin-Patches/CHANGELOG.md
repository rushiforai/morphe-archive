# [1.23.2](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.23.2) (2026-12-29)

### Bug Fixes

* **Account switcher theme loss (#8):** keep `current_theme_settings.preferences_pb` intact when switching accounts so each Chess.com account keeps its own board, piece set, background, and sound settings; patch settings stay shared per device.
* **Board colors default:** switched **Board colors** to OFF by default so choosing a board/piece/background theme in Chess.com's Theme screen updates immediately instead of being overridden by the default green board colors.

# [1.23.1](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.23.1) (2026-12-28)

### Bug Fixes

* **Account switcher avatar long-press crash:** fixed `NoSuchFieldError` on R8-obfuscated `kotlin.Unit.INSTANCE` when holding the Home toolbar avatar by returning `null` from `Function0<Object>` (matching `ArrowsBar` and `LichessPuzzles`).
* **README badges:** switched broken `shields.io` dynamic badges (HTTP 525) to `badgen.net` and removed a duplicate Lichess Puzzles highlight entry.

# [1.23.0](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.23.0) (2026-12-28)

### Highlights

* **Account switcher (#5):** hold your profile picture on the Home screen (or open **More → Showshin's Patches → Account switcher**) to quickly switch between locally saved Chess.com accounts without manual logout/login.
  * **100% local & encrypted:** sessions are stored in Android's `no_backup` directory encrypted with **Android Keystore (AES-256-GCM)**; passwords (`pref_password`) and third-party login tokens (`pref_google_token`, `pref_facebook_token`) are strictly stripped and never stored.
  * **Automatic 24-hour session check:** inactive saved accounts are checked at most once every 24 hours (with silent OAuth token refresh when possible, respecting **Prefer IPv4**) and clearly flagged if a session expires.
  * **Clean isolation:** switching clears Chess.com's local cache/DB/cookies while keeping your **Lichess** login and Showshin's Patches settings intact; fully localized across all **10 languages** (`419/419` keys synced).
  * **Chess.com ToS notice:** Chess.com's Terms of Service allow **one account per person** unless approved — using multiple accounts is discouraged, and a reminder is shown before adding an account.

# [1.22.0](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.22.0) (2026-12-27)

### Highlights

* **Offline Tactical Coach commentary (built into Unlimited Game Review):** replaces generic stock review phrases in Phone Stockfish, PC Stockfish, and Lichess Game Reviews with offline tactical explanations across 20+ motifs (missed mates, hung queens/pieces, forks, Danger Levels, sacrifices, tricky traps, en passant, underpromotions, opening book), board arrows/squares, and all **13 native animated coach expressions** in **10 languages** (< 1 ms per 80-ply game).
* **Sync Elo & Lichess Login for Lichess Puzzles:** added a **Sync Elo** card inside **Lichess Puzzles** settings to log in to **Lichess** or automatically use your signed-in **Chess.com** account, syncing **Puzzle**, **Rapid**, or **Blitz** Elo directly into your offline Glicko-2 puzzle rating.
* **Google sign-in (MicroG-RE):** added the `Google sign-in` patch (`default = true`) so signing in with Google works on non-root patched/cloned installs through MicroG-RE (while preserving native Google Play Services sign-in automatically on root mounts), with localized MicroG-RE setup prompt in all **10 languages**.

# [1.21.1](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.21.1) (2026-12-27)

### Improvements

* **All-square coordinates (#2):** added a new **All-square coordinates** patch (toggleable under **Board & Look**, off by default, instant live toggle) showing subtle `a1–h8` notation in the bottom-left corner of all 64 squares underneath the pieces without colliding with Chess.com's edge coordinates or move badges, with 100% 10-language localization parity (`318/318` keys).

### Bug Fixes

* **Arrows in Bot & Play Coach games (#3):** restored native **Arrows** and **Clear** buttons directly inside the Compose `BottomActionsBar` of `BotGameActivityV2` (covering both **Play Bots** and **Play Coach**, in both active play and game-over states) using dynamic `BottomButton` resolution for Chess.com `4.10.40+`.
* **Board flip redraw on v1 `ChessBoardView`:** hooked `ChessBoardView.setFlipBoard(boolean)` so flipping the board immediately updates all-square coordinates and hand-drawn arrows/squares.

# [1.21.0](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.21.0) (2026-12-26)

### Highlights

* **Tricky (`!?`) moves (Beta):** added Chess.com-style **Tricky (`!?`)** tactical trap & bait detection to Phone and PC Stockfish Game Reviews (toggleable under **Great and Brilliant moves**). Uses Elo-adjusted thresholds across 4 concrete tactical motifs (Poisoned Bait, Direct Fork + forced reply, Mate Threat M1/M2, Hidden Non-Kick Trap / 1-Move Fork Threat) on a warm post-pass worker with ultra-low false positives, wiring directly into Chess.com's native purple `!?` badge, 12-slot `MovesTally`, eval chart dot, and sound effect.
* **Smart WCAG accent contrast:** switched `UiKit.contrast()` from raw YIQ to WCAG 2.1 relative luminance (`L > 0.46`) so Chess.com green (`#81B64C`), Sunset, Ocean, Royal purple, Ruby, Rose, Teal, and Slate use crisp bold white text/icons, while genuinely bright accents (`Gold`, `Ice`, pastel/yellow/white) automatically keep dark `#191815` ink and matching ripples.
* **100% 10-language localization parity (315/315 keys):** fixed 7 missing keys across 8 locales, removed 1 duplicate in Vietnamese, and localized remaining hardcoded strings (`games` counter, `AppLog` size summary, Lichess Puzzles Elo slider live drag, Discord, Network Scan, Bottom bar, Benchmark header, and Crash screen).

### Bug Fixes

* **Chessigma submit `429` & WebView copy fix:** added a 24-game URL LRU cache, `Prefer IPv4` support (`Network.openConnection`), `Retry-After` backoff on HTTP `429`, automatic zero-API fallback to Chessigma's `/tools/analysis?pgn=...` deep link instead of dumping to the homepage, fixed `preparePgn()` blank-line header corruption, and bridged `navigator.clipboard.writeText()` to Android `ClipboardManager` so in-page **Copy FEN / PGN** buttons work inside WebView.

# [1.20.0](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.20.0) (2026-12-26)

### Highlights

* **Chess Studio · Bento Command UI redesign:** unified every patch screen (`Settings`, `Welcome`, `ReviewChooser`, `ColorPicker`, `Chessigma`, `Lichess`, `Logs`, `Crash`) with tactile 3D-lipped CTAs, custom pill switches, Bento hub + collapsible feature groups, inline benchmark & network scan results (no extra popups), compact `ReviewChooser` with last-used indicator, and a non-intrusive **Give a star** card in Welcome (auto-resets once per new patch release version).
* **Full 10-language localization parity:** fixed chess terminology across locales (`Great` vs `Excellent`, Discord `Idle`, consistent PC/Accent wording), translated all subpages and dynamic Lichess Puzzles strings across all 9 non-English languages (0 missing keys), and simplified the Auto locale label.
* **Cleaner boards & Chessigma:** removed unsolicited Stockfish eval bar / arrows from raw archived game replays until Analysis or Game Review is opened; auto-dismissed Chessigma's *"Deep review of your game"* / sign-in upsell modal; bug reports now auto-attach recent app logs.

### Bug Fixes

* **Lichess Server Review retry & cold-restart fix (#1):** persisted imported Lichess game IDs per game and added automatic concurrent-slot retry so backing out mid-analysis (or force-stopping the app) and re-entering no longer fails with *"already requested an analysis"*.
* **IPv4 TLS/SNI handshake fix:** wrapped IPv4 `SSLSocket`s in `FixedHostSSLSocket` so Android Conscrypt cannot overwrite the hostname SNI with the IPv4 literal (fixes `SSLV3_ALERT_HANDSHAKE_FAILURE` on `lichess.org` exports and Cloud Eval).

# [1.19.0](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.19.0) (2026-12-25)

### Highlights

* **Refreshed Welcome screen & dynamic patch version:** Welcome screen now features the **Best Chess Patch right now** badge, updated feature highlights (Cloud Eval, Prefer IPv4), and automatically reads its version from the build (`morphe_patches_version`) so it always matches the release version.
* **5 new patch UI languages (10 total + Auto):** added **Português**, **Français**, **Deutsch**, **हिन्दी**, and **Bahasa Indonesia** (with Android `in`/`id` locale normalization) alongside English, Tiếng Việt, Русский, Español, and 中文.

# [1.18.9](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.18.9) (2026-12-25)

### Bug Fixes

* **Prefer IPv4 extension self-hook:** excluded static methods and extension classes from `PreferIpv4Patch` so it never hooks its own `Network.lookup(String)` helper.

# [1.18.8](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.18.8) (2026-12-25)

### Bug Fixes

* **Prefer IPv4 startup crash:** fixed `VerifyError` in `OkHttp Dns.SYSTEM.lookup` caused by inserting an invoke inside R8's `try` block after the `hostname` register was reused for the `List` return value. Now delegates cleanly to `Network.lookup(String)` at method entry and verified with `--verify-with-sdk`.

# [1.18.7](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.18.7) (2026-12-25)

### Performance

* **Prefer IPv4 patch:** added a default `Prefer IPv4` patch that sorts `Inet4Address` ahead of `Inet6Address` (keeping IPv6 as fallback) in OkHttp's `Dns.SYSTEM` lookup and applies IPv4-first SNI connections to Lichess Cloud Eval / Lichess review requests, eliminating 10–50s loading stalls on networks with broken IPv6 routes.

# [1.18.6](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.18.6) (2026-12-25)

### Performance

* **Lichess Cloud Eval full prefetch:** removed the 20-ply ceiling so phone Stockfish reviews keep fetching cached positions from ply 0 forward until the first 404, 429 (65s cooldown), network error, or overlap with Stockfish workers.

# [1.18.5](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.18.5) (2026-12-25)

### Performance

* **Lichess Cloud Eval opening accelerator:** Local Stockfish phone reviews now sequentially prefetch opening plies (up to 20 plies) from Lichess Cloud Eval in parallel while Stockfish searches backwards from the end of the game. Stops immediately on the first 404, network error, or 429 (with a 65s global cooldown), normalizing Chess960 castling UCI and adding zero offline latency.

# [1.18.4](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.18.4) (2026-12-25)

### Changes

* **Removed AMOLED black patch:** dropped `AMOLED black` to keep Chess.com's native dark theme clean and avoid theme-switch overhead (29 patches total).
* **Bundle name:** renamed display name cleanly to **Showshin's Patches**.

# [1.18.3](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.18.3) (2026-12-25)

### Performance

* **AMOLED black live toggle:** switching AMOLED on/off now updates immediately via `Activity.recreate()` instead of killing the process (`Runtime.exit(0)`), keeping RAM caches, OkHttp pools, and ART JIT warm so Home reloads in under a second.
* **Recolor UI-thread optimization:** coalesced `OnGlobalLayoutListener` passes and skipped descending into Compose trees (already themed via token hooks) to reduce main-thread churn while screens load.
* **Chessigma WebView:** enabled disk/DOM caching, blocked third-party ad/analytics scripts inside the WebView, and added a transient network retry when submitting PGNs.

# [1.18.2](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.18.2) (2026-12-25)

### Improvements

* **Showshin Welcome screen:** redesigned the first-run onboarding with a centered Showshin's Patches hero, version badge, localized feature highlights card, and an inline live Language picker right on Step 1.
* **Disable telemetry:** added `firebase_analytics_collection_enabled=false` alongside `firebase_analytics_collection_deactivated=true` in the manifest to suppress GMS `AppMeasurementDynamiteService` startup hooks.

# [1.18.1](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.18.1) (2026-12-25)

### Performance

* **Lichess Puzzles:** sped up puzzle pack download & SQLite import by 5–10× using a compiled `SQLiteStatement`, WAL mode with `25,000`-row batches, temporary index rebuild, 64 KB I/O/GZIP buffers, zero-regex CSV parsing, and background thread priority so UI loading is never starved.

# [1.18.0](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.18.0) (2026-12-25)

### Features

* **Unlock all themes:** unlocks every board theme, piece set, and sound set in **More → Theme**, including award and event locks.
* **Disable telemetry:** blocks AppsFlyer, Facebook AppEvents, Firebase Analytics/Performance/Crashlytics, and background navigation tracking to save battery while keeping push notifications working.
* **Disable FLAG_SECURE:** toggleable screenshot and screen-recording bypass across the app.
* **Report a bug & Request a feature:** added in-app forms under **Showshin's Patches → Help** that open pre-filled GitHub Issues with optional device/patch diagnostics.
* **Game Review chooser UI:** redesigned into a clean 3+2 icon layout with transparent Chess.com, Lichess, and Chessigma brand logos.

### Bug Fixes

* **Stockfish download on Morphe Manager 2.10+:** falls back to Android system CA certificates (`AndroidCAStore`) when the patcher runtime has an empty trust store, plus TAR header size bounds checks.
* **Fair Play (Daily games):** disabled Stockfish overlay on Chess.com's engine-free Daily analysis screen (`AnalysisSelfEnginelessActivity`).
* **Game Review compatibility:** guarded `AppTypes.primaryCtor` against Kotlinx Serialization's `seen` bitmask constructor, focused target metadata on `4.10.40-googleplay+`, and updated all repository URLs to `Showshin/Showshin-Patches`.

# [1.17.0](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.17.0) (2026-12-25)

### Features

* **Chess.com 4.10.40:** full support for `4.10.40-googleplay` across all 27 patches (Game Review repository & API model, Lichess Puzzles hub/rated models & navigation, AMOLED dark tokens, Home content sections, Bottom bar state, Short time controls).
* **Chessigma:** added *Analyze with Chessigma* to Game Review, opening Chessigma's review page inside an in-app WebView via Chessigma's public PGN API (no login required).
* **Multi-language patch UI:** added **General → Language** inside *Showshin's Patches* with **Auto (System)** plus **English, Tiếng Việt, Русский, Español, and 中文**, switching live without restarting.
* **Showshin's Patches:** rebranded user-facing UI, bundle metadata, clone suffix (`com.chess.showshin`), and issue links to `Showshin/Showshin-Patches`.

---

*Built upon upstream GPL-3.0 work (see [README.md](README.md#credits) and [LICENSE](LICENSE)).*
