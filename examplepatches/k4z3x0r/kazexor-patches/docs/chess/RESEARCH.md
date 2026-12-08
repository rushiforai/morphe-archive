# Chess X0R — Reverse Engineering & Ecosystem Research (`com.chess` 4.10.33-googleplay)

## 1. Latest Official Stable APK Verification

| Property | Verified Value |
| :--- | :--- |
| Application | Chess.com (`Chess - Play and Learn`) |
| Package Name | `com.chess` |
| Latest Official Stable Version | `4.10.33-googleplay` |
| Version Code | `280151` |
| Min / Target SDK | `minSdk 28` / `targetSdk 36` |
| Bundle Distribution | Official 3-split `.xapk` (`com.chess.apk` base + `config.arm64_v8a.apk` + `config.xxhdpi.apk`) |
| Verified Baseline XAPK Size | `200,236,203` bytes (`190.96 MiB`) |
| Baseline XAPK SHA-256 | `9429fb19be003c2a6bef07aba3e49a7e5e792929330577ea1bc843e027cb103b` |
| Official Signer #1 DN | `CN=Anton Shapovalov, OU=developer, O=Jetmind, L=Kharkov` |
| Official Signer #1 SHA-256 | `aa8c9ff93efbdc4226a113e49fc9645b2c02092a314305da2d76be6cdf8abfc3` |
| Google Play SourceStamp | Verified (`CN=Android, O=Google Inc.`, SHA-256 `3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d`) |
| DEX Structure | 8 DEX files (`91,163` stock classes; `48,396` classes decompiled via JADX 1.5.7) |
| Native Libraries (`arm64-v8a`) | 32 stock `.so` libraries + injected GPL-3.0 Stockfish 19 (`lib/arm64-v8a/libstockfish.so`) |

### Version Distinction
- **Latest Official Stable APK**: `4.10.33-googleplay` (`versionCode 280151`)
- **Latest External Provider Support**: `4.10.33-googleplay` (`hyzor/hyzor-morphe-patches` PR #123 on `dev`), `4.10.31-googleplay` (`quwi26`), `4.10.29-googleplay` (`ImNoammm`, `PrathxmOp`), `4.10.27-googleplay` (`salmanbappi`), `4.10.17-googleplay` (`VenusIsJaded`)
- **Latest Verified Supported APK in KazeXor Patches**: **`4.10.33-googleplay`** (`47/47` default patches + `4/4` opt-in patches = `51/51` validated with Morphe `--validate`)

---

## 2. Exhaustive Upstream Ecosystem Audit (All 6 Morphe Catalog Providers)

All 6 Chess.com patch providers listed in `morphe-patches.software/data/catalog.json` were cloned, diffed across default and development branches/PRs, and audited for license compliance (GPL-3.0) and fair-play/ethical boundaries:

| # | Provider / Repository | License | Latest Upstream Ref Inspected | Key Technical Contributions Adopted | Upstream Issues / Exclusions Addressed |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | `ImNoammm/Noams-Morphe-Patches` | GPL-3.0 | `main` (`5803bc4`, v1.6.1, 4.10.29) | Core Morphe architecture, AMOLED, Accent, Board colors, Customize Home/Bottom bar, Arrows, Blindfold, Lichess Puzzles, Local Game Review, Stockfish 19, Time controls `<1m`, Arcade animations, Limits as toasts, No ads/rating prompts, Hide Premium-only content, Clone package. | Excluded `Unlock Premium content`, `Unlock all bots`, `Unlimited Play Coach` (strict zero paywall bypass policy). |
| 2 | `hyzor/hyzor-morphe-patches` | GPL-3.0 | `dev` (`c37ec6f`, PR #123 `fa812f6` **4.10.33**, PR #119, PR #121, branch `7be9316`) | **4.10.33-googleplay** fingerprint ports (`GameAnalysisRepositoryImpl` `a->b` 9-param signature, `PathProgressRepositoryImpl` lambda receiver resolution, fixed `ShortTimeControlsPatch` smali register overflow), per-ABI Stockfish 19 (`arm64-v8a` + `x86_64`), empty-keystore TLS fix, "Use app's board theme" option. | Upgraded extension packaging from `hyzor` namespace to `app.zaxor.extension.chess` with bilingual VI/EN Studio UI and 21 original patches. |
| 3 | `PrathxmOp/Prathxm-Patches` | GPL-3.0 | `main` (`d4b122b`, v1.22.0) + `dev` | All-square coordinates, Keep screen on, Global crash handler, Move speech TTS, Stockfish Elo control, Top-bar long-press Quick Menu, strict `ONLINE_GAME_ACTIVITIES` fair-play guard. | Upgraded Move Speech to support bilingual Vietnamese & English TTS (`Speech.java`), wired real UCI `UCI_LimitStrength` / `UCI_Elo` commands in `Engine.java`, and excluded paywall bypasses. |
| 4 | `quwi26/Quwis-Patches` | GPL-3.0 | `main` (`7e25e6e`, v1.16.9, 4.10.31) + `dev` | Arrows in Game Review (`ArrowsBar`/`ArrowsChip`), Great & Brilliant moves analysis, Game Review on PC via LAN `sf-bridge` (`NetEngine`, `BridgeSettings`, `BridgeBenchmark`), LAN subnet auto-discovery (`BridgeDiscovery`), In-app logs viewer (`AppLog`, `LogsActivity`), Opt-in Discord Rich Presence (`DiscordPresence`/`DiscordAuth` PKCE), EMUI adaptive launcher icon fix, variable-arity `GameAnalysisPermissions` reflection for 4.10.31/4.10.33. | Fixed duplicate smali label `:morphe_has_state` in `addArrowsState`, added automatic secret/token redaction to `AppLog`/`Utils.redact()`, defaulted Discord RPC to `default = false`, and excluded paywall bypasses. |
| 5 | `salmanbappi/Quwis-Patches` | GPL-3.0 | `main` (`8fb1c04`, v1.9.33) | Lichess Cloud Eval + Syzygy Tablebase (<=7 pieces) + Chess-API / Stockfish Online failover engine (`ApiEngine.java` with EWMA latency tracking). | Fixed visibility of `Engine.empty()` (`protected`), restricted cloud/tablebase evaluation strictly to post-game analysis contexts. |
| 6 | `VenusIsJaded/Prathxm-Patches` | GPL-3.0 | `main` (`bf1d309`, v1.19.0, 4.10.17) | Cross-verification baseline for Prathxm fork compatibility and legacy signature evolution. | Older 4.10.17 baseline superseded by 4.10.33 structural matching. |

---

## 3. Direct 4.10.33-googleplay Bytecode Verification (Original Chess X0R Hooks)

Decompilation of the verified `4.10.33-googleplay` base APK (`com.chess.apk`) confirmed exact, low-churn bytecode hook points for our original `Chess X0R` patches:

1. **Haptic Control (`Disable move haptics`)**:
   - Class: `Lcom/chess/soundandhaptics/impl/haptics/HapticsPlayer;`
   - Method: `d(Lcom/chess/soundandhaptics/api/haptics/s0;)V` (matched structurally by parameter package prefix `Lcom/chess/soundandhaptics/api/haptics/`).
   - Hook: Early-return guard consulting `AudioHapticsControl.isHapticsDisabled()`.
2. **Independent Audio Volume (`Audio volume & quiet study mode`)**:
   - Structurally scans every class under `Lcom/chess/soundandhaptics/` for `Landroid/media/SoundPool;->play(IFFIIF)I` (`invoke-virtual/range` with 7 argument registers).
   - Hook: Clean 1-for-1 `replaceInstruction` to `invoke-static/range` delegating to `AudioHapticsControl.play(SoundPool, int, float, float, int, int, float)` (zero register clobbering, 100% label & try-catch safe).
3. **Zen / Focus Mode (`Zen / Focus mode`)**:
   - Class: `Lcom/chess/features/playerstatus/views/PlayerStatusView;`
   - Hooks: `setRatingRangeString(Ljava/lang/String;)V` filtered by `ZenMode.filterRatingRange`, plus `onFinishInflate`, `UserInfo` setter, `ChatMsg` setter, and `LeagueInfo` setter invoking `ZenMode.applyToPlayerStatus(Landroid/view/View;)V` before return.
4. **Telemetry & Tracker Hardening (`Block telemetry & trackers`)**:
   - Manifest resource patch: Strips all 6 ad/tracking permissions (`com.google.android.gms.permission.AD_ID`, `android.permission.ACCESS_ADSERVICES_AD_ID`, `android.permission.ACCESS_ADSERVICES_ATTRIBUTION`, `android.permission.ACCESS_ADSERVICES_TOPICS`, `com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE`, and `android.permission.DETECT_SCREEN_CAPTURE`).
   - Bytecode hooks: Short-circuits `Lcom/chess/analytics/o;` (`A0`, `D`, `p0`, `b0`, `o`, `z0`) and `Lcom/chess/features/appsflyer/impl/AppsFlyerManager;` (`initialize`, `b(String)`) when `TelemetryBlocker.shouldBlock()` is enabled, without interfering with live gameplay sync, rating updates, or game history.
5. **Link Sanitizer (`Sanitize shared links`)**:
   - Class: `Lcom/chess/utils/android/misc/l;`
   - Hooks: Static `a(String extraText, String subject) -> Intent` (`p0`) and static `d(Context, String textToShare, String subject, int title)` (`p1`) routed through `LinkSanitizer.sanitizeShareText(String)` to strip `utm_*`, `ref`, `fbclid`, `gclid`, `mc_eid`, and `igshid`.
6. **Double-Back Exit Guard (`Double-back exit guard`)**:
   - Structurally resolves the unified `NavigationEventInput` dispatch method invoked by `Landroidx/activity/ComponentActivity;->onBackPressed()V` (which handles BOTH legacy `onBackPressed()` AND Android 13–16 `OnBackInvokedCallback`) to guard live/daily matches via `DoubleBackExit.shouldInterceptImmediate(Utils.resumedActivity())`, AND hooks `ComponentActivity`'s static `super.onBackPressed()` fallback lambda for root `HomeActivity` exit protection (`shouldInterceptFallback`), preserving in-app backstack navigation (`More → Home`).
7. **Local Cosmetic Title Flair (`Local cosmetic title flair`)**:
   - Hooks title getter methods on all 5 4.10.33 user models (`UserData`, `LiveUserInfo`, `DailyUserInfo`, `RcnPlayerData`, and `PlatformUser`) strictly for the local signed-in user's username (`LocalCustomTitle.overrideTitle(...)`) across every `RETURN_OBJECT` site using label-preserving instruction replacement. Purely client-side visual customization.
8. **Blindfold Mode (`Blindfold mode`)**:
   - Structural match on `com.chess.chessboard` V2 `PiecesView` (`onDraw(Landroid/graphics/Canvas;)V`) eliminating brittle class name pins across 4.10.29 → 4.10.33, guarded by `implementation != null` and fail-fast `PatchException`.
9. **Compose + XML UI Font Scaling (`Custom UI font scale & high-contrast coordinates`)**:
   - Class: `Landroidx/appcompat/app/AppCompatActivity;`
   - Hook: `attachBaseContext(Landroid/content/Context;)V` invokes `TypographyAccessibility.wrapBaseContext(Context)` using a delta-only `Configuration` (preserving locales & dynamic orientation/screenSize/`uiMode` while applying `fontScale` `0.85x–1.35x` before `AppCompatDelegate` and Jetpack Compose `LocalDensity` initialize).
10. **Shared Lightweight Board Position Hook (`boardPositionHookPatch`, internal `default = false`)**:
    - Extracted from `stockfishPatch` so `Speak coordinates & move notation (TTS)`, `Post-game FEN & Lichess export`, `Offline ECO opening identifier & Masters Explorer`, and `Lichess Cloud Eval & Syzygy Tablebase` all receive live classic + V2 `ChessBoardView.setPosition(...)` updates standalone without requiring the 80 MB `Stockfish analysis` binary download.
11. **Custom Synthesized Board Sound Packs (`Custom board sound packs`)**:
    - Structurally scans `Lcom/chess/soundandhaptics/impl/sound/` and performs 1-for-1 `replaceInstruction` on `AssetManager.openFd(String)` (`1` site), `SoundPool.load(AssetFileDescriptor, int)` (`1` site), and `SoundPool.load(String, int)` (`2` sites) to classify each Chess.com `soundId` (`move`, `capture`, `check`, `castle`, `promote`, `game-end`, `illegal`) and play 6 live-switchable pure-Java 44.1 kHz 16-bit PCM WAV acoustic packs (`Stock`, `Wooden OTB`, `Lichess Crisp`, `Marble Clack`, `Soft Felt`, `Retro 8-bit`) via `AudioHapticsControl.play(...)` with zero restart and zero external media bloat.

---

## 4. Security, Ethical & Fair-Play Guarantees (Enforced by Automated Tests)

1. **Zero Paywall / Subscription / DRM Bypass**:
   - Explicitly excluded `Unlock Premium content`, `Unlock all bots`, and `Unlimited Play Coach`.
   - Enforced in CI by `ChessExtensionSyncTest` (`zero paywall or subscription bypass patches exist in chess suite`) scanning both `patches/.../chess/` and `extensions/chess/`.
2. **Strict Post-Game Fair-Play Engine Lock**:
   - `Analysis.isFairPlayAllowedScreen(...)`, `PgnExport.isAllowedPostGameScreen(...)`, and fail-closed `GameReview.isLiveMatch(...)` strictly allowlist ONLY:
     - `GameExplorerActivity`, `ArchivedLiveGameActivity`, `ArchivedBotGameActivityV2`, `StandaloneAnalysisActivity`, `StandaloneAnalysisActivityV2`, `GameReviewActivity`.
   - Explicitly DENY live games (`RealGameActivity`, `LiveGameV6Activity`), daily games (`DailyGameActivity`), puzzles (`PuzzlesActivity`, `PuzzlesBattleGameActivity`), active bot games (`BotGameActivityV2`), coach games, `AnalysisSelfEnginelessActivity`, and `null` activity contexts.
   - Verified by `ChessX0RExtensionTest.fairPlayAllowlistBlocksAllLiveAndPuzzleScreens()`.
3. **Zero Secret Leakage & Hardened App Lock**:
   - `Utils.redact()` strips `Bearer ...`, full `Cookie`/`Set-Cookie` headers, `lila2=...`, `auth <token>`, and JSON/key-value `token`/`secret`/`password`/`authorization`/`verifier` fields from all logs and `CrashHandler` stack traces.
   - `BackupManager` exports strictly filtered non-sensitive settings (`_schema: zaxor-chess-x0r-v1`), explicitly excluding Discord OAuth tokens, Lichess session cookies, `sf-bridge` host/port/saved/auth tokens, PIN hashes/salts, `biometric_lock`, `x0r_recents_shield`, and `x0r_master_pause`.
   - `BiometricAppLock` uses `PBKDF2WithHmacSHA256` (100,000 iterations) + 5-attempt 30s lockout + `SystemClock.elapsedRealtime()` monotonic grace timing + rotation-safe lifecycle cleanup.
4. **100% Non-Root Production Runtime**:
   - `ChessExtensionSyncTest` (`extension contains no root or Xposed runtime dependencies`) verifies zero `su`, Magisk, Xposed, or LSPosed dependencies in `extensions/chess`.
