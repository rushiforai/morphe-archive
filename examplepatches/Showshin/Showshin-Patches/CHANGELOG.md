# [1.27.0](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.27.0) (2027-01-01)

### Highlights

* **`sf-bridge` TLS encryption & security hardening (#20):**
  * **TLS 1.2+ transport & certificate pinning (`bridge/server.js`, `BridgeSocket`, `BridgeSettings`):** `sf-bridge` now serves UCI over TLS 1.2+ using an auto-generated self-signed ECDSA P-256 certificate (`bridge-cert.pem` / `bridge-key.pem`, or custom `SF_TLS_CERT` / `SF_TLS_KEY`). The app verifies the server's SHA-256 certificate fingerprint (configured manually under **Game Review on your computer → TLS fingerprint**, or auto-pinned via TOFU on the first authenticated manual connection).
  * **HMAC-SHA256 challenge-response auth:** the bridge sends a per-connection `nonce` and authenticates via `auth hmac <HMAC-SHA256>` with constant-time comparison — the raw token is never sent over the wire.
  * **Safe LAN discovery & `autoScan` (`BridgeDiscovery`, `NetEngine`):** network scans only read the TLS greeting and fingerprint without sending credentials; automatic LAN failover now requires a pinned fingerprint and only connects to hosts matching it.
  * **Encrypted Android token storage (`BridgeSettings`):** automatically migrates the saved bridge token from plaintext `SharedPreferences` into **Android Keystore (AES-256-GCM)** and refuses plaintext fallback if Keystore is unavailable.
  * **Server input & abuse hardening (`bridge/server.js`):** tightens `token.txt` and `bridge-key.pem` to `0o600`, removes partial token logging on startup, enforces receive buffer caps (`2 KB` pre-auth / `64 KB` post-auth), connection cap (`SF_MAX_CONNS`, default `16`), per-IP auth rate limiting (`5` failures / `60s`), and strict UCI / `setoption` whitelisting (only bounded `Threads`, `Hash` via `SF_MAX_HASH_MB`, `MultiPV`, validated `position`, and bounded `go` commands; blocks `go infinite`, `EvalFile`, `SyzygyPath`, and arbitrary commands).
  * **Upgrade note:** if you use **PC / remote Stockfish**, update `bridge/server.js` on your host — `v1.27.0` requires TLS and will reject legacy plain-TCP bridges.
* **ChessBird Game Review fixes (#17):**
  * **Auto-flip for Black:** detects when the signed-in Chess.com user matches the PGN `[Black "..."]` header and automatically flips the ChessBird board to Black's perspective.
  * **Fixed board reset after tapping Best/Find:** intercepts ChessBird's `script.js` (and bypasses its cached `sw.js` service worker) to fix its `resetAllActionChipsState()` bug, so playing out a line after using the Best/Find hint no longer snaps the board back to the previous position.

### UI & Translations

* Added **TLS fingerprint** setting and secure-storage error messages across all 10 languages.

# [1.26.3](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.26.3) (2027-01-01)

### Highlights

* **Crash fixes for Local Stockfish Game Review on some devices:**
  * **Memory/LMK safety:** live-analysis Stockfish is released before review starts and on `onTrimMemory`; worker count now respects free RAM/low-memory state (with headroom for both Lite and Full), Full warm pool is capped at 1, and prewarm drains stale engines before starting a new pool.
  * **Safer Game Review bridge:** hardened app move-converter discovery so castling/unrecognized moves can't trigger the app's coroutine `NullPointerException`, and moved reflection setup inside the error handler so version mismatches show the review error state instead of crashing.
  * **Concurrency fixes:** split `confirmBrilliants` and `probeTricky` into two serialized passes (removes data race), and fixed worker early-exit so post-pass latches always release (prevents deadlock/hang).
  * **Null-safe defaults:** `defaultEngines(null)` and trim callback registration no longer crash on missing context.
* **Local Stockfish review optimizations merged:**
  * Work-stealing recovery when a worker dies mid-chunk, deferred 0 ms forced-move resolution at chunk boundaries, decided-position node scaling, irreversible-history truncation, Full Deep/Maximum 32/64 MB Hash tiers, CloudEval 4-field cache keys, and larger Lite pool up to 7 workers on high-RAM 8-core phones.
* **Conditional Moves promo tooltip:** hidden on the daily game page while keeping the Conditional Moves feature itself intact.
* **Found a crash anyway?** Please open an issue with the exact steps to reproduce and your device model/Android version (and device ID if available).

# [1.26.2](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.26.2) (2026-12-31)

### Highlights

* **Faster & More Accurate Local Stockfish Game Review (Full & Lite):**
  * **Two-stage `MultiPV=1` + hot-TT `searchmoves` probing (`FishnetSearch`, `LocalAnalysisFlow`, `San`):** searches Pass 1 at `MultiPV=1` (`4/7` node budget) for `+0.75–1.0 ply` deeper analysis, then immediately probes the exact 2nd-best move on the hot transposition table (`searchmoves` excluding the best move, `B/8` nodes) only for genuine `Great`/`Brilliant`/`Tricky` candidates — delivering **`1.34×–1.46×` faster offline CPU reviews** on both Stockfish 19 Full and Lite while improving evaluation accuracy against a 1.5M-node Oracle (`EP_RMSE -15.5%` on Lite, `-5.6%` on Full).
  * **Monotone Bound Tightening (`Engine`):** when a node-capped search stops mid-fail-high or fail-low at a deeper ply (`lowerbound`/`upperbound`), clamps the evaluation monotonically toward the proven deeper bound at zero runtime cost.
  * **Smarter `Brilliant (!!)` confirmation (`LocalAnalysisFlow`):** filters non-unique sacrifices cheaply (`B/8`) on the hot TT before Pass 2, confirms surviving candidates at `350k MultiPV=1` + `50k` hot-TT 2nd-line probe, and exits early after `rBefore` when disqualified.
  * **Zero-risk infrastructure & startup wins:**
    * **Persistent `CloudEval` disk cache + 3-way HTTP pipelining:** caches up to 512 Lichess Cloud Eval entries on disk (`morphe_cloudeval_v1.json`) for instant `0 ms` opening hits across app restarts.
    * **`ReviewChooser` pre-warming:** pre-warms up to 2 `Stockfish Lite` workers and the offline `OpeningBook` in the background while choosing a reviewer (cancels automatically if review starts immediately).
    * **Forced mate-ladder skips, `LOCAL_MAX_CHUNK = 8`, `32 MB` Hash on Lite Deep/Maximum, `UciOutput` reader-thread noise filtering, smooth progress cap, and `sharedSnapshot[0]` post-pass fix.**

# [1.26.1](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.26.1) (2026-12-30)

### Highlights

* **Customizable Move Highlights (#12):** added **Move highlights** inside **Board colors** (works independently on both v1 and v2 boards, yields to Arcade animations when enabled) with a live 4-square board preview:
  * **Last move:** custom color (`8` presets + custom picker) and **Opacity** (`10%–100%`).
  * **Selected square:** switch between **Fill**, **Border**, and **Glow** styles with custom color and **Opacity** (`10%–100%`), plus **Border width** (`1–6 dp`) or **Glow radius** (`25%–150%`).
  * **King in check:** optional custom check-square color and **Opacity** (`10%–100%`).
* **ChessBird Game Review source & full-screen Web Reviews:**
  * Added **ChessBird** (`chessbird.online`, local Stockfish 18 WASM, no login required) as the 6th Game Review source with a symmetrical 3×2 chooser grid, transparent logo, automatic PGN import & review start, ad/popup blocking, and native back-arrow integration.
  * Removed the redundant top bar from both **ChessBird** and **Chessigma** for a clean full-screen review experience, and upgraded Chessigma's integration to hide promo/navbar clutter, auto-dismiss post-review sign-in nags and promo popups, click `Use normal analysis` cleanly without stalling Stockfish, and always format PGN headers with the required blank-line separator.
* **Sharper `Brilliant (!!)` / `Great (!)` / `Miss (✖)` classification:**
  * **`Brilliant (!!)`:** extended PV trade filtering to 4 plies (`downThroughout`, permitting mid-exchange recaptures when still down ≥ 2 pawns) and added a `600k`-node Pass 2 confirmation on warm workers exclusively for sacrifice candidates (0 ms overhead on normal games, reducing horizon-noise false positives on Lite 300k).
  * **`Great (!)`:** excludes obvious Mate-in-1 deliveries, recognizes unique blunder refutations, and catches narrow non-capture check escapes (2–4 legal moves).
  * **`Miss (✖)`:** detects missed opponent-blunder punishments and missed unique winning tactics (excluding routine equal trades).
* **Local Stockfish Round 2 efficiency:**
  * Switched parallel review scheduling to guided backward chunking (`5 → 1` plies per batch, preserving transposition-table continuity and forced-move reuse), scaled `Stockfish Lite` up to **6 workers** on 8-core ≥ 4 GB devices, added an in-memory `CloudEval` LRU cache with 2-way HTTP pipelining, and removed redundant UCI setup on fresh local workers.

### UI & Translations

* Full 10-language parity across all 9 translation tables (`459/459` keys, 0 missing).

# [1.26.0](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.26.0) (2026-12-30)

### Highlights

* **Native Arrows in Puzzles (#10):** merged puzzle arrow support into **Arrows in games**, adding native `Arrows` and `Clear` buttons directly to **Rated Puzzles**, **Lichess Puzzles**, **Daily Puzzle**, **Learning / Custom / Review Puzzles**, and **Puzzle Battle** (Puzzle Rush stays untouched).
* **Customizable Stockfish arrow colors & bot turn filter (#11):**
  * Arrows against bots (**Show against bots**) now only show on your turn and clear immediately while the bot is moving.
  * Added per-line Stockfish arrow **color** (`ColorPicker`) and **opacity** (`10%–100%` SeekBars) with a live 3-arrow preview and one-tap **Reset** in **Stockfish analysis** — defaults to Chess.com green (`#9FCF3F`) at `80% / 50% / 30%`.
* **Customizable Legal move dots (#11):** added **Legal move dots** inside **Board colors** (off by default; works on both v1 and v2 boards even when Board colors is off, yielding to Arcade animations when enabled) with a live 4-square preview, 8 color presets + custom picker, and **Opacity** (`10%–100%`), **Size** (`50%–150%`), and **Glow** (`0%–100%`) SeekBars.
* **HD Levy Blunder Stare & flush Coach framing:**
  * Coach Levy smoothly crossfades (`280ms` ease-in-out) to the HD staring blunder reaction on blunders in Game Review and Play Coach, and smoothly fades back to live animation on any other expression without reloading Rive.
  * Seated the Coach avatar flush against the top edge of the chessboard on board screens (Game Review, Puzzles, Play Coach, and Play Bots).

### UI & Translations

* Renamed the first Accent preset from `"Chess.com green"` to **`"Default"`**.
* Aligned SeekBars, hex codes, and percentage columns across **Stockfish analysis** and **Board colors**, with full 10-language parity (`449/449` keys).

# [1.25.0](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.25.0) (2026-12-30)

### Highlights

* **Faster Local Stockfish Game Review (zero quality loss):**
  * Removed ~17% redundant chunk-overlap searches and per-chunk transposition-table clears so each worker keeps its hash warm across contiguous plies.
  * **Lite auto-scaling:** `Stockfish Lite` (~20 MB/process) now scales up to **4 parallel engines** automatically on ≥ 2 GB RAM devices instead of being capped by Full's 160 MB memory budget.
  * **Forced-move & offline book shortcuts:** single-legal-move plies reuse the exact minimax evaluation of the next ply (`0 ms`), and offline/Cloud-Eval-missed opening book plies use a lightweight `40k`-node / 1-line pass.
  * **Parallel `Tricky (!?)` pass & 60s warm engine pool:** all warm workers now share `Tricky (!?)` trap probing in parallel, and idle local engines stay warm for 60 seconds for `0 ms` startup on back-to-back reviews (automatically shutting down after 60s idle or when switching `Lite ↔ Full`).
* **CAPS2-aligned all-Elo Accuracy & native Game Rating:**
  * Replaced Lichess harmonic-mean accuracy in Phone & PC Stockfish reviews with an Elo-scaled Expected Points + square-root power-mean (`p = 0.5`) model calibrated across 62 real Chess.com-reviewed games (368–3401 Elo, skipping forced single-legal-move plies).
  * Populated Chess.com's own native **Game Rating** row (`effectiveElo` + `gameRatingV2`) using time-control-aware rating estimation rounded to the nearest 50 (including on previously saved reviews).
* **Refined `Brilliant (!!)` / `Great (!)` / `Tricky (!?)` classification:**
  * **`Brilliant (!!)`:** excludes already-trapped pieces, promotions, and immediate 2-ply PV capture trades (e.g. discovered captures winning material right back) while preserving true attacking, declined, and mating sacrifices.
  * **`Great (!)`:** explicitly excludes forced moves and non-saving free-piece captures while keeping game-saving `outcomeFlip` finds (`losing → equal+`).
  * **`Tricky (!?)`:** locked strictly to `Good / Inaccuracy` moves (`0.02–0.10` EP loss, matching Chess.com's Dec 15, 2026 release) with narrow-defense checks on mate threats and quiet-defense findability weighting.

### UI & Bug Fixes

* **AMOLED Black across Showshin's Patches UI:** renamed `AMOLED black` → `AMOLED Black` across all 10 languages and applied dynamic `#000000` AMOLED styling across all patch screens (Settings Hub, `Review sources` cards, Review Chooser, Account Switcher, Lichess/Chessigma WebViews, Logs, Crash, and Color Picker) with live toggling inside Settings.
* **Saved reviews cleanup:** replaced the `"Clear"` text pill with a clean borderless Chess.com native trash icon.

# [1.24.0](https://github.com/Showshin/Showshin-Patches/releases/tag/v1.24.0) (2026-12-30)

### Highlights

* **AMOLED black theme (#9):** new `AMOLED black` patch (34th patch, toggleable under **Board & Look**, off by default, restart to apply) replacing Chess.com's dark gray surfaces, top background haze, bottom bar, and legacy views with pure `#000000` black. Ported from [Prathxm-Patches](https://github.com/PrathxmOp/Prathxm-Patches) (GPL-3.0) and adapted for `4.10.40`.
* **Built-in Stockfish 19 Lite (SmallNet, ~2 MB):** automatically bundled alongside Stockfish 19 Full on 64-bit ARM devices — lighter and faster with matching Game Review accuracy. Switch between **Lite** and **Full** in **Showshin's Patches → Game Review** (starts at Standard 300k in Lite mode).
* **Review sources selector & redesigned Settings components:** pick which Game Review sources appear (**Chess.com**, **Phone Stockfish**, **PC Stockfish**, **Lichess**, **Chessigma**); selecting only one opens it directly without the chooser dialog. Upgraded Game Review and Stockfish settings with draggable depth tracks, compact `− / Auto / +` steppers, and cleaner grouped cards.
* **Stockfish best-move arrows against bots (#9):** added an optional **Show against bots** toggle in **Showshin's Patches → Stockfish analysis** (off by default). Live games and puzzles remain strictly blocked by the fair-play gate.

### Bug Fixes & Improvements

* **Full web-matched Arcade animations (#9):** restored R8-inlined legal-move hints (`move-hint` glowing white dots and `capture-hint` glowing rings), drag-cancel cleanup (`onDragEnd`), and `DYNAMIC` suppression on `4.10.40`, added Arcade hint rendering for the `v2` board used in **Rated Puzzles**, and fixed per-square outline colors so a selected piece uses its own side's accent color instead of inheriting the opponent's last-move color.
* **Discord Rich Presence icon & branding (#9):** switched to Showshin's dedicated Discord application (`Chess.com`) with a clean transparent official Chess.com pawn icon (replacing the thick green-outlined icon) and capitalized `Chess.com` / `Browsing Chess.com` presence text.
* **Move classification accuracy:** refined Chess.com expected-points bands, pin-aware SEE, and `Brilliant` / `Great` / `Tricky (!?)` / `Miss` vs `Blunder` detection across Local and PC Stockfish reviews.
* **Chess.com `4.10.40-googleplay` (`280191`) compatibility:** dynamically resolves `Lichess Puzzles` hub state and `PathUserStats` by `toString()` markers so both `280190` and `280191` (and future R8 shifts) patch cleanly (`34/34`, 0 new DEX errors).
* **README:** added **Build & Testing** (featuring [Soalth](https://github.com/Showshin/Soalth)) and explicit **GPL-3.0 License** attribution terms.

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
