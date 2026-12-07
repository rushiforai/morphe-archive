# Chess X0R — Cross-Repository Feature Parity & Innovation Matrix (`com.chess` 4.10.33)

Every feature across all 6 Morphe Chess.com repositories (`ImNoammm`, `hyzor`, `PrathxmOp`, `quwi26`, `salmanbappi`, `VenusIsJaded`) plus 21 original `Chess X0R` patches is accounted for below.

## 1. Upstream Ecosystem Coverage (36 Discovered Candidates → 33 Integrated / Upgraded, 3 Ethically Excluded)

| # | Upstream Feature | Upstream Providers | Status in `Chess X0R` | Notes / Upgrades |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Settings hub in More tab | All 6 | **Upgraded** (`Chess X0R settings`) | Native bilingual VI/EN Studio UI, Hero card, Master Pause, diacritic-insensitive search, `zaxor-chess://settings` deep link, 12 new sub-pages. |
| 2 | AMOLED black | All 6 | **Upgraded** (`AMOLED black`) | Integrates with 6 curated dark palettes (`CuratedPalettes`) with true `#000000` default. |
| 3 | Accent color | All 6 | **Integrated** (`Accent color`) | Live hex/preset tinting across Chess.com & Chess X0R Studio. |
| 4 | Board colors | All 6 (`hyzor` `7be9316`) | **Upgraded** (`Board colors`) | Includes `hyzor`'s "Use app's board theme" option + custom square color picker. |
| 5 | Customize Home screen | All 6 | **Integrated** (`Customize Home screen`) | Hide Home cards/sections dynamically. |
| 6 | Customize bottom bar | All 6 | **Integrated** (`Customize bottom bar`) | Hide/reorder bottom navigation tabs. |
| 7 | Arrows in games | All 6 | **Integrated** (`Arrows in games`) | Manual finger-drawn arrows & square marks in Live/Daily/Pass&Play/Bot games. |
| 8 | Arrows in reviews | `quwi26` (`dev`) | **Fixed & Integrated** (`Arrows in reviews`) | Fixed duplicate `:morphe_has_state` smali label on 4.10.33 Compose review bar. |
| 9 | Blindfold mode | All 6 | **Upgraded** (`Blindfold mode`) | Structural 4.10.33 V2 `PiecesView` hook without brittle class pins. |
| 10 | All-square coordinates | `PrathxmOp`, `quwi26` | **Upgraded** (`All-square coordinates`) | Added high-contrast coordinate rendering toggle (`TypographyAccessibility`). |
| 11 | Arcade animations | All 6 | **Integrated** (`Arcade animations`) | Custom piece/capture animation packs & live preview. |
| 12 | Unlimited Game Review | All 6 (`hyzor` PR #123, `quwi26`) | **Upgraded** (`Unlimited Game Review`) | Local offline Stockfish 19 + Lichess Server + PC `sf-bridge` review engine; 4.10.33 `GameAnalysisRepositoryImpl.b` 9-param signature + reflective `GameAnalysisPermissions`. |
| 13 | Great and Brilliant moves analysis | `quwi26` (`dev`) | **Upgraded** (`Great and Brilliant moves analysis`) | Local MultiPV-2 classification (`MoveClassifier` / `LocalAnalysisFlow`) + Studio toggle (`GameReview.rawGreatMoves()`) & saved Brilliant (`!!`) gallery validated by `LichessSecurity.isSafeExternalBrowserUrl`. |
| 14 | Game Review on your computer (`sf-bridge`) | `quwi26` (`dev`) | **Upgraded** (`Game Review on your computer`) | Offloads post-game review to PC Stockfish over RFC1918 LAN (`NetEngine`, `BridgeSettings`, `BridgeBenchmark`) with full Studio tuning UI (PC Depth, CPU Threads, Hash MB, Auto-Scan toggle, saved LAN hosts). |
| 15 | Find the computer on the network | `quwi26` (`dev`) | **Integrated** (`Find the computer on the network`) | Non-blocking Selector LAN subnet sweep (`BridgeDiscovery`) in Studio UI. |
| 16 | Stockfish analysis (Post-game) | All 6 (`hyzor` PR #119, `PrathxmOp`) | **Upgraded** (`Stockfish analysis`) | Per-ABI Stockfish 19 (`arm64-v8a` / `x86_64`), real UCI `UCI_LimitStrength` / `UCI_Elo` control, depth/MultiPV/eval bar, threat arrow, mate banner, strict post-game-only fair-play lock, decoupled `boardPositionHookPatch`. |
| 17 | Lichess Cloud Eval & Syzygy Tablebase | `salmanbappi` | **Upgraded** (`Lichess Cloud Eval & Syzygy Tablebase`) | `ApiEngine` supporting Syzygy `<=7` piece endgame tablebases + Lichess Cloud Eval + EWMA failover + standalone `boardPositionHookPatch` (no Stockfish binary required) + live Ping Race speed test in Studio, strictly post-game only. |
| 18 | Lichess Puzzles | All 6 (`hyzor` PR #123) | **Upgraded** (`Lichess Puzzles`) | Unlimited CC0 Lichess puzzle feed with 4.10.33 `PathProgressRepositoryImpl` lambda fix. |
| 19 | Time controls under a minute | All 6 (`hyzor` PR #123) | **Upgraded** (`Time controls under a minute`) | `hyzor` PR #123 clean smali fix (0 register warnings) unlocking 15s / 30s Hyperbullet. |
| 20 | Keep screen on | `PrathxmOp`, `quwi26` | **Integrated** (`Keep screen on`) | Prevents display sleep during games, puzzles, and analysis. |
| 21 | No ads | All 6 | **Integrated** (`No ads`) | Removes Chess.com ad banners and ad loaders. |
| 22 | No rating prompts | All 6 | **Integrated** (`No rating prompts`) | Suppresses Google Play review popups. |
| 23 | Hide Premium-only content | All 6 | **Integrated** (`Hide Premium-only content`) | Hides Diamond upsell cards, banners, and nag modals cleanly. |
| 24 | Limits as toasts | All 6 | **Integrated** (`Limits as toasts`) | Replaces disruptive quota modals with subtle toasts. |
| 25 | Global Crash Handler | `PrathxmOp`, `quwi26` | **Upgraded** (`Global Crash Handler`) | Catches uncaught exceptions into copyable/shareable `CrashActivity` with KazeXor Chess X0R diagnostics. |
| 26 | App logs | `quwi26` (`dev`) | **Upgraded** (`App logs`) | In-app `LogsActivity` viewer with automatic `Utils.redact()` credential sanitization. |
| 27 | Speak coordinates & move notation (TTS) | `PrathxmOp` (`dev`) | **Upgraded** (`Speak coordinates & move notation (TTS)`) | Added Vietnamese + English spoken chess notation (`Speech.java`). |
| 28 | Top-bar long-press Quick Menu | `PrathxmOp` (`dev`) | **Upgraded** (`Top-bar long-press Quick Menu`) | Bilingual VI/EN quick-toggle sheet from top bar long-press. |
| 29 | Fix EMUI adaptive launcher icon | `quwi26` (`dev`) | **Integrated** (`Fix EMUI adaptive launcher icon`) | Resolves Huawei/Honor EMUI cropped adaptive launcher icon. |
| 30 | Discord Rich Presence | `quwi26` (`dev`) | **Integrated (Opt-in)** (`Discord Rich Presence`, `default = false`) | PKCE OAuth2 + Discord Gateway Rich Presence, opt-in for privacy. |
| 31 | Clone Chess.com | All 6 | **Upgraded (Opt-in)** (`Clone Chess.com`, `default = false`) | Default side-by-side package `com.chess.x0r` (configurable). |
| 32 | Disable Play Store auto-updates | KazeXor / Morphe universal pattern | **Integrated (Opt-in)** (`Disable Play Store auto-updates`, `default = false`) | Sets manifest `versionCode = 2147483647`. |
| 33 | Custom app name | KazeXor / Morphe universal pattern | **Integrated (Opt-in)** (`Custom app name`, `default = false`) | Configurable launcher display name (default `Chess X0R`). |
| — | ~~Unlock Premium content~~ | All 6 | **EXPLICITLY EXCLUDED** | Violates zero paywall/subscription bypass policy. Guarded by automated `ChessExtensionSyncTest`. |
| — | ~~Unlock all bots~~ | All 6 | **EXPLICITLY EXCLUDED** | Violates zero paywall/subscription bypass policy. Guarded by automated `ChessExtensionSyncTest`. |
| — | ~~Unlimited Play Coach~~ | All 6 | **EXPLICITLY EXCLUDED** | Violates zero paywall/subscription bypass policy. Guarded by automated `ChessExtensionSyncTest`. |

---

## 2. Original KazeXor `Chess X0R` Innovations (16 New Dedicated Modules + Studio Ecosystem)

| # | Original `Chess X0R` Patch | Default | Engineering Summary |
| :--- | :--- | :---: | :--- |
| 1 | **Zen / Focus mode** | ON | Hooks `PlayerStatusView` (`setRatingRangeString`, `onFinishInflate`, `UserInfo`/`ChatMsg`/`LeagueInfo` updates) to hide opponent ratings, trophies/leagues, and chat distractions. |
| 2 | **120Hz high refresh rate** | ON | Selects highest native display refresh rate (`90/120/144Hz`) via `WindowManager.LayoutParams.preferredDisplayModeId` for silky piece dragging. |
| 3 | **Curated dark theme palettes** | ON | 6 curated dark palettes (`AMOLED Pitch Black`, `Catppuccin Mocha`, `Nord Polar Night`, `Dracula Midnight`, `Tokyo Night`, `Grandmaster Forest`) applied live in `Amoled.java`, `ChessX0RSettingsActivity` & `QuickMenuDialog`. |
| 4 | **Night dimmer & blue-light filter** | ON | Hardware-accelerated pass-through window dimmer (`10–75%`) + warm amber blue-light filter + configurable dusk/dawn start & end schedule hours (`21:00–06:00` default). |
| 5 | **Double-back exit guard** | ON | Unified `NavigationEventInput` structural back dispatch hook (`LiveGameV6Activity`, `RealGameActivity`, `DailyGameActivity`, `BotGameActivityV2`, `ConnectedBoardGameActivity` across Android 9–16) + `ComponentActivity` fallback lambda (root `HomeActivity`) requiring two Back presses within 2s. |
| 6 | **Audio volume & quiet study mode** | ON | Structurally scans `com/chess/soundandhaptics/` and hooks every `SoundPool.play(...)` call site via 1-for-1 `AudioHapticsControl.play(...)` static delegate to apply independent `0–100%` software volume scaling without lowering Spotify/music volume. |
| 7 | **Disable move haptics** | ON | Short-circuits `HapticsPlayer.d(s0)` independently of system haptics. |
| 8 | **Block telemetry & trackers** | ON | Strips `AD_ID`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_TOPICS`, `BIND_GET_INSTALL_REFERRER_SERVICE`, and `DETECT_SCREEN_CAPTURE` from `AndroidManifest.xml`, and short-circuits `com.chess.analytics.o` + `AppsFlyerManager`. |
| 9 | **Sanitize shared links** | ON | Hooks `com.chess.utils.android.misc.l.a` & `d` to strip `utm_*`, `ref`, `fbclid`, `gclid`, `mc_eid`, `igshid` from shared Chess.com URLs. |
| 10 | **Biometric / PIN app lock & Recents shield** | ON | Process-wide Biometric / PIN lock (`BiometricPrompt` + `PBKDF2WithHmacSHA256` 100k-iteration PIN fallback + 30s lockout + opaque veil + `confirmSensitiveChange`), monotonic `elapsedRealtime()` grace period, and `FLAG_SECURE` Recents/screenshot privacy shield. |
| 11 | **Orientation lock & immersive fullscreen** | ON | 4 orientation modes (`Auto`, `Portrait`, `Landscape`, `Sensor Landscape`) + Edge-to-edge Immersive fullscreen toggle with saved API 26–29 system UI flag restoration. |
| 12 | **Custom UI font scale & high-contrast coordinates** | ON | Hooks `AppCompatActivity.attachBaseContext(Context)` with delta-only `Configuration.fontScale` (`85%–135%`) scaling both Jetpack Compose `LocalDensity` and XML views without pinning orientation/`uiMode`, plus high-contrast board coordinates. |
| 13 | **Local session stats & Tilt Guard** | ON | 100% offline monotonic-clock (`SystemClock.elapsedRealtime()`) tracker across live/bot/board/puzzle/review activities, live `Handler` Tilt-Guard break alarm during uninterrupted sessions, and automatic 5-min background break stretch reset. |
| 14 | **Post-game FEN & Lichess export** | ON | Standalone `boardPositionHookPatch` (no Stockfish required) with per-Activity `ACTIVITY_FENS` resume persistence and strict Fair-Play post-game-only allowlist. |
| 15 | **Local cosmetic title flair** | ON | Purely local client-side title badge across all 5 4.10.33 player models with 1-tap Studio preset chips (`GM`, `IM`, `FM`, `NM`, `CM`, `WGM`, `X0R`, or custom) displayed only for the local player's own username. |
| 16 | **Storage & cache manager** | ON | Inspect and safely clear Chess.com caches, diagnostic logs, saved local reviews, and offline `morphe_lichess_puzzles.db` (with SQLite `VACUUM` disk reclamation) without clearing user login data. |

Plus built directly into `Chess X0R Studio`:
- **Bilingual VI/EN live switcher** (`Auto VI/EN`, `VI`, `EN`) with zero restart required
- **Diacritic-insensitive live search** (e.g., searching `"thien"` matches `"Chế độ Thiền (Zen Mode)"`)
- **Global Master Pause** (suspend all runtime patches cleanly without losing saved configuration)
- **Portable JSON Settings Backup & Restore** (strict positive-allowlist clipboard export/import supporting typed `Float` `lichess_puzzle_*`, `Set<String>` Home layouts, and `IS_SENSITIVE` clipboard flag — never exports OAuth tokens, cookies, bridge hosts/tokens, or PIN hashes)
