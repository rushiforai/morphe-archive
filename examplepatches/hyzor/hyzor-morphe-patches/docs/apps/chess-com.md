# Chess.com

Package `com.chess`, supported target `4.10.42-googleplay` (versionCode 280205). The patches
are written for that build only: no older version's shapes are kept as fallbacks.
Sources: [`patches/.../chesscom/`](../../patches/src/main/kotlin/dev/hyzor/patches/chesscom/) and
[`extensions/chesscom/`](../../extensions/chesscom/).

This is the largest set in the bundle, and most patches are backed by the Java extension in
`extensions/chesscom`. The Kotlin patches find and hook the right places and do the resource and
manifest work; the feature logic lives in the extension.

Next additions are listed in [chess-com-next.md](chess-com-next.md).

The set is a port of [Noam's Morphe Patches](https://github.com/ImNoammm/Noams-Morphe-Patches)
(GPLv3). The clone patch is derived from
[PrathxmOp/Prathxm-Patches](https://github.com/PrathxmOp/Prathxm-Patches) (GPL-3.0). The
game, puzzle and review **Arrows** work is ported from
[Showshin-Patches](https://github.com/Showshin/Showshin-Patches) (GPL-3.0).

## hyzor's Patches settings

Applying **hyzor's Patches settings** adds a *hyzor's Patches* row at the top of the More tab. It opens
`MorpheSettingsActivity`, which is part of the extension. Settings are stored in the `morphe_chesscom`
SharedPreferences file; keep that name, or existing toggles are lost on update.

- **Board:** Arcade animations, Board colors, Arrows in games, Arrows in reviews,
  All-square coordinates.
- **Look:** AMOLED black, Accent color, Disable FLAG_SECURE, Home screen, Bottom bar,
  Unlock all themes.
- **Games:** Prefer IPv4, Time controls under a minute, Stockfish analysis, Lichess Puzzles,
  Unlock all bots, Unlimited Play Coach, Unlock Premium content, Unlimited Game Review.
- **Less clutter:** Limits as toasts, Hide Premium-only content, No ads, No rating prompts.

Every feature has a marker method in `Features`. Its patch flips the marker to `true`, and the screen
lists only features whose marker answers `true`, so a patch you did not select does not appear. The
extension gets the `Application` context and follows the activity on screen through a hook that
`ExtensionHookPatch` inserts into `MainApplication.onCreate()`.

## Home screen and bottom bar

Both *Look* features rewrite lists instead of editing a layout:

- **Bottom bar.** `NavigationBarState` keeps the middle tabs. The state has no `tabs()`
  getter, so the patch rewrites the four-argument constructor's list
  (`HomeTabs.middleTabs`) and rebuilds the finished list (`HomeTabs.finalTabs`, hooked after
  the bar's list is built): Home stays first, More last (the app appends it after the hook),
  and Puzzles follows the saved order like the other tabs instead of staying pinned after
  Home. The saved list may be empty: Home and More stay, and the bar renders with just those
  two tabs. Without a saved order the bar is left as the app built it.
- **Home screen.** The redesign passes each section to `Content` separately; tiles are
  filtered and reordered in `HomeLayout.recommendedActivities`. `RecommendedActivitiesSection`
  has two enum-typed fields (the
  carousel type and `LessonSection`), so the extension only picks the enum the constructor
  uses; it rebuilds the section through the app's own copy helper
  `a(RecommendedActivitiesSection, List)` when present, and otherwise through the full
  constructor, reading its other arguments from the matching fields. Hidden sections become
  empty instances (Friends, Game history, Challenges, Suggested opponents); Stats keeps its
  empty-state frame, because the app draws the Ratings block even with an empty stats list.
  The redesign has no separate recommendations section: its `ChallengesSection` doubles as
  the Recommended Match row, so `HomeLayout.section` tells the Challenges and Suggested
  opponents switches apart by the section title (the `recommended_match` string resource).

Changes from the settings screen need a restart: the Home content is cached in its view
model, and the bar reads the state once at startup. Both pages show the restart bar.

## Unlock all themes

The Theme screen's locks are stored server-side and synced into the phone's Room database:
`theming_selectable_elements(userUuid, elementType, elementId, isUnlocked)`. The repository
joins that table to `theming_boards`, `theming_piece_sets` and `theming_sound_sets` and wraps
each result in the generic `com.chess.themes.n0$b(asset, isUnlocked)` item. The screen's click
handlers check `item.isUnlocked`: false opens the award/locked footer instead of selecting the
asset, and the footer's lock icon is driven by the same flag. Locked backgrounds are filtered
out by the backgrounds query (`AND selection.isUnlocked = 1`), so only boards, pieces and sounds
appear locked.

`ThemeUnlockPatch` hooks `n0$b.<init>(Object, Z)` to pass the flag through the extension's
`ThemeUnlock.unlocked(Z)Z`: with the feature on, every item is constructed as unlocked, so the
tiles select normally, the lock icon disappears and sound previews play; with it off the
original flag passes through unchanged. The patch is listed under *Look* in **hyzor's Patches**
and takes effect after a restart. It is a client-side unlock only: selecting a locked element
still makes the app upload the theme to chess.com, where the backend rejects it with
`invalid_argument` ("ThemeBoardStyle/ThemePieceSet/ThemeSoundSet is not available") and logs
`THEMES: Failed to sync theme to backend`; the local selection is saved first and survives a
restart, while the server profile keeps the old theme.

## Accent color

The patch does not recolour components one by one. `AccentPatch` hooks the `(J)J` helper the
design system's palette calls from its `<clinit>`, and the extension swaps any colour that
matches chess.com's green palette for the matching shade of the chosen accent: shade 5
(green300, the brand green) is the accent itself, the others are mixed towards white or black
by fixed amounts. Buttons, highlights, icons, text and the section accents therefore all follow
one setting. The palette is built once per process, so a change needs a restart (the settings
page shows the restart bar).

One surface is deliberately exempt. The Puzzles tab's path background — the diagonal
checkerboard under the puzzle map — is painted from green700 plus a hardcoded 10 %-darker copy.
The copy is not a palette colour, so letting the palette half follow the accent left the two
grid colours mismatched. The patch replaces that one palette read with `Accent.PATH_GREEN`
(green700) and keeps the pair on chess.com's green. Only the green (WOOD) tier is affected:
the other tiers build their backgrounds from non-green palette colours and literals, which the
accent never touched.

## Arcade animations

A reimplementation of chess.com's website Arcade renderer on the app's classic board: a light
trail follows each move, the piece pulses while it is held with grab and drop bursts, captures
burst, the king flashes in check, the last move is outlined in the mover's colour and legal-move
hints are animated. The sprites are chess.com's own, downloaded once and cached.

The patch hooks the classic board (`com.chess.chessboard.view.ChessBoardView` and its
`viewlayers.PieceView`), which is still used by live games (`RealGameActivity`) and the Puzzle
Rush, Puzzle Battle, Learning and Review puzzle modes. The Compose board
(`com.chess.chessboard.v2.ChessBoardView`) used by bot games, the Daily Puzzle, Solve Puzzles and
Lichess puzzles is a different implementation and is not hooked, so those screens have no Arcade
effects. The in-app page says this as well.

## Board colors

The patch replaces the theme's board background with the app's own plain-colour
`DarkAndLightSquares` instance: `BoardColors.background` builds it through the constructor
whose class name the patch writes into `BoardColors.squaresClass()`, so pieces, highlights and
the rest of the board keep the app's drawing.

The coordinates are hooked in `ChessBoardTheme`'s constructor, which takes the background and
the two coordinate colours. Those parameters are named `darkSquareCoordinateColor` and
`lightSquareCoordinateColor`, but they name the two coordinate *shades*, not the squares they
are drawn on: the canvas layer paints the dark shade on the light squares and the light shade
on the dark squares. `BoardColors` therefore hands the dark shade the chosen dark colour and
the light shade the chosen light colour. Reversed, every coordinate takes the colour of the
square under it and disappears — the bug reported upstream as issue #28.

One switch decides it: **Board colors** in *hyzor's Patches*. On, every hook replaces the app's board;
off, every hook passes the theme through unchanged, so the board picked in *More → Theme → Board*
applies, including patterned themes this patch does not reproduce. The app's own board choice is never
touched. Don't add a second switch inside the feature page: there used to be one, and two places then
answered the same question.

While the feature is on, the stock theme screen's previews draw our colours too, so a tile tap would
seem to do nothing. The Board tab is therefore made inert:

- `BoardColors.noticeStockThemes` is hooked into `ThemeSettingsActivity.onCreate` and says so when the
  screen opens, once per app run.
- `BoardColors.blockStockBoardSelection` is hooked in front of the tile callback
  (`ThemeSettingsScreenKt$ThemeSettingsScreen$6$1.q`). The Pieces tile's callback has the same erased
  signature, so the fingerprint also requires the `onBoardSelected` work in the body. While the feature
  is on the choice is neither stored nor saved, and the tap toasts *"These boards are disabled. Turn
  Board colors off in hyzor's Patches."*, except within five seconds of the opening notice.

The *Pieces*, *Background* and *Sounds* tabs and the *Theme* presets keep working.

## All-square coordinates

*All-square coordinates* (setting `coordinates`, marker `coordinatesPatched`) is off by default,
as Showshin's switch is. The patch only marks it patched; `CoordinatesPatch` depends on
`settingsPatch` and the shared `arrowsCorePatch` so both boards get the `MarksLayer` views even
when neither Arrows patch is selected. `Arrows.layersWanted()` includes
`Features.coordinatesPatched()`, and the under-pieces `MarksLayer` draws the a1–h8 label in the
bottom-left corner of each square while `Coordinates.enabled()` answers true: font 0.17 of a
square, 40 % alpha, dark text on light squares and light text on dark squares. Both board views
use the same layers, so the labels follow `setFlipBoard` and `setBoardFlipped` through
`BoardViews.onFlipped`, and pieces stay on top because the layer sits at index 0 of the piece
view. Marks and the Stockfish eval bar are unaffected.

## Prefer IPv4

*Prefer IPv4* (setting `prefer_ipv4`, marker `preferIpv4Patched`, off by default because it changes
network behavior) fixes stalls on networks whose IPv6 routes blackhole traffic. The patch finds
the classes holding `"Broken system behaviour for dns lookup of "` through `classDefByStrings`,
matches instance `lookup(String)` methods returning `List` that contain that string and do **not**
reference `Inet6Address`, and rewrites them at index 0 to `Network.lookup`:
`com.google.android.s04` (OkHttp's `Dns.SYSTEM`) and
`com.criticalblue.approvsdk.NetworkServicesAndroid$c` (Approov's DNS). Chess.com's own PubSub DNS
wrapper (`com.chess.features.daily.challenge.g`) mentions `Inet6Address`, so it is skipped. The
rewrite goes at index 0 because D8/R8 reuses the hostname parameter register for the list result
right before `return-object`, and a throwing invoke after `move-result-object` would fail ART
verification.

`Network.lookup` returns the system addresses unchanged while the switch is off. While it is on,
it reorders `InetAddress.getAllByName(hostname)` so `Inet4Address` entries come first in their
original order, all other entries stay after them, and the original `NullPointerException` to
`UnknownHostException` message contract is preserved. The two Lichess HTTP calls in the extension
(`LichessActivity.importGame` and `LichessServerReview.export`) use `Network.request`: when the
switch is on and the host has an IPv4 address, it tries every resolved IPv4 address in order over
HTTPS with the original `Host` header, an SNI socket factory for the original hostname and the
default hostname verifier checked against the original host, then falls back to the ordinary
hostname URL (which also tries IPv6). It uses the ordinary URL only when the switch is off, the
URL is not HTTPS, the host is an IP literal or the network is IPv6-only. The puzzle-pack (GitHub)
and arcade-sprite (chess.com) downloads still use `URL.openConnection`. The patch expects the
two raw lookup methods from 4.10.42 and fails if the count differs, so a moved lookup cannot leave
the setting half-hooked.

## Disable FLAG_SECURE

`FLAG_SECURE` is a window flag, not a view one. In 4.10.42 the app sets it in two game activities
while a game is in progress: `LiveGameV6Activity` follows `LiveGameV6ViewModel.N` (phase present
and not `Finished`; staff accounts and `FeatureFlag.L2` are exempt), and `RealGameActivity` follows
`RealGameViewModel.y2/x2` (true until `GameEndData`). Both call `Window.addFlags(0x2000)` and
`clearFlags(0x2000)`; `SurfaceView.setSecure` has no calls in this APK. Compose's `DialogWrapper`
and React Native's modal only preserve the flag when the host window already has it.

*Disable FLAG_SECURE* (setting `disable_flag_secure`, marker `flagSecurePatched`, on by default)
rewrites every `Window.setFlags`, `Window.addFlags` and `SurfaceView.setSecure` call outside the
extension to `FlagSecure`'s pass-through helpers; while the switch is on they mask `0x2000` (and
skip a zero `addFlags`) or pass `!enabled() && isSecure` to `setSecure`, and while off they call
the original methods with the original arguments. Switching it takes effect after a restart (the
settings row shows the restart bar and says so), so new activities call the helper or the original
method according to the new setting, and an open secure window is never left half-switched. The
fingerprint `methodCall` filters use the patcher's reference index; only the matching classes are
made mutable, and a missing `Window.setFlags`/`Window.addFlags` call site fails the patch while
`SurfaceView.setSecure` stays optional because 4.10.42 never calls it. Dialogs and modals opened
on top inherit the cleared state.

## Arrows on game, puzzle and review boards

Two independent public patches share a private board core. *Arrows in games* puts Arrows and Clear on game
and puzzle screens (setting `arrows`, marker `arrowsPatched`); *Arrows in reviews* adds the same two
actions to Game Review's bottom bar (setting `arrows_reviews`, marker `arrowsReviewsPatched`). Either switch
turns the board layers on; an applied patch adds its row to **hyzor's Patches → Board**.

The shared core hooks both boards' `onTouchEvent` so a touch reaches the drawing layer before the board
while drawing is on, adds the two `MarksLayer` views in the classic `PieceView.init` and the v2 board's
constructor, and reports `setFlipBoard` / `setBoardFlipped` through `BoardViews.onFlipped` so marks and
Stockfish's arrows redraw after a flip. `Arrows` keeps each board's `Marks` in a `WeakHashMap<View, Marks>`
and `Arrows.attachShown` lazily attaches layers to a board that was built before the button was pressed.
Drags toggle arrows, taps toggle square marks, and the board's own touch handling is skipped while drawing.

The bar buttons are added in three ways:

- **XML bars.** `arrowsResourcePatch` writes two `ArrowsButton` views into `live_game_control_view`,
  `daily_game_control_view`, `view_puzzle_control`, `view_puzzle_battle_control` and
  `activity_puzzles_rush_game`, between named neighbour IDs. `ArrowsButton` wraps chess.com's own
  `com.chess.internal.views.BottomButton` by reflection and sets `draw` or `clear` from its XML tag.
- **Compose bars.** Bot and Play Coach games, rated and Lichess puzzles, and pass-and-play each use a
  `BottomActionsBar` lambda with the `$this$BottomActionsBar` string (`versusbots/ui/game`, `puzzles/rated/ui`
  and `passandplay`). The patch finds the single such method per package, reads the button composable's
  signature from `BottomButtonFingerprint` (`$this$BottomButton` on
  `com.chess.palette.components.t.d`), locates the `shouldExecute(int, boolean) boolean` branch and its skip target, then
  inserts two `t.d` calls inside a `startReplaceGroup`/`endReplaceGroup` pair at every exit jump. A Compose
  state made with the runtime's one-argument `mutableStateOf` factory (`androidx.compose.runtime.e.h`) is
  bound to `ArrowsBar`, so the buttons redraw their accent colour and Clear's enabled state as drawing
  changes. This needs at least 12 local registers in the bar lambda; a mismatch fails with the class name.
- **Review bar.** Game Review's bottom bar builds a list of action objects in
  `com.chess.gamereview.ui.reviewing.e` (the class holding `GameReviewBottomActions`) and wraps each in
  `a$c` before drawing. `ArrowsReviewsPatch` finds the bar calls by shape (8 parameters on 4.10.42),
  identifies the action class as the one with `(String, Integer, Function0, Function1, Z, Z, I)` in the
  same package, writes its binary name into `ArrowsChip.actionType()`, and inserts
  `ArrowsChip.addActions(list)` before each bar call. `addActions` replaces `l1.a` with an `ArrayList`
  when the bar built a singleton list, removes Clear when not drawing, and appends Arrows (and Clear while
  drawing) wrapped the way the bar expects. A Compose state is bound into each bar method so toggling
  drawing rebuilds the action list and folds Clear away.

Both switches act when a bar next draws or a screen reopens; no restart banner is shown. The Daily Puzzle
screen and the guided first Play Coach game use custom controls without a `BottomActionsBar`, so they have
no Arrows buttons. Pass-and-play's Compose bar is hooked by the same injection, not separately exercised on
the device.

## Caveats

- **One target, no fallbacks.** A class or method that moves in a new build fails the patch instead of
  matching a stale shape.
- **Stockfish analysis needs internet while patching**; see [Stockfish analysis](#stockfish-analysis).
- **Patching needs a lot of memory.** The 12 modules of the ~250 MB APKM are merged into a 539 MB
  (uncompressed) APK before patching. Measured on 4.10.38 with patcher 2.9.0 and CLI 2.8.0 (2026-12-23), a
  768 MB heap is reliable (~1.2 GB RSS), 448–512 MB is borderline, and 256–416 MB fails during the merge
  or table load. An unbounded desktop heap peaks at ~2.3 GB RSS; Morphe Manager on a phone reports
  ~1.1 GB. What remains is mostly the patcher's own floor (resource table, DEX indexing, output
  compression); keep the patches off it by following
  [Memory use while patching](../architecture.md#memory-use-while-patching). On 4.10.42, 90 of 93,947 classes are
  mutable. On a small device, an arm64-only bundle halves the input. `--striplibs` does not lower the
  peak, because it runs after the merge.
- **Some screens have no Arrows bar.** 4.10.42 moved pass-and-play to Compose (its XML
  `pass_and_play_control_view` is gone); it is covered by the Compose bar injection. Daily Puzzle and the
  guided first Play Coach game have their own controls with no `BottomActionsBar`, so Arrows is not added
  there.
- **Clone Chess.com** changes the package to `com.chess.hyzor` and renames the app's own permissions and
  provider authorities so both installs can coexist. It is off by default.
- **Lichess puzzles are local.** They are scored with Lichess's Glicko rating on the phone and nothing is
  sent to chess.com. Online Lichess features (server-side Game Review) need a Lichess login.
- **Nothing premium is unlocked on the server.** *Unlock Premium content* opens every client-side gate;
  the chess.com backend still decides what the account may play or download.

## Stockfish analysis

The extension runs Stockfish as a child process, so the engine has to be inside the APK:
Android extracts a native library from `lib/<abi>/` into the app's native library folder, and
that is the only folder an app may run a program from. The patch writes
`lib/<abi>/libstockfish.so` while it runs, one engine per ABI the app carries:

| ABI | Where its engine comes from |
|---|---|
| `arm64-v8a` | upstream's `stockfish-android-arm64-universal.tar.gz` from the Stockfish 19 release |
| `armeabi-v7a` | upstream's `stockfish-android-armv7-neon.tar.gz` from the same release |
| `x86_64` | this project's `chess-engines` release asset, `stockfish-19-android-x86_64.tar.gz` |

`Engines.kt` carries the SHA-256 of each archive and of the engine inside it, and both are
checked before the APK is written; a verified copy is reused from the system temp directory
between runs.

### The two ARM engines

Both are upstream's own binaries, static, built for Android 29 by NDK r27c with the NNUE net embedded:

| | `arm64-v8a` | `armeabi-v7a` |
|---|---|---|
| archive | 80,233,187 bytes, `ebb24051…` | 80,008,700 bytes, `47c34963…` |
| engine in it | `stockfish/stockfish-android-arm64-universal`, `ffd8fc20…` | `stockfish/stockfish-android-armv7-neon`, `993a3e8b…` |

- **NEON is assumed.** `armv7-neon` is the only 32-bit ARM build upstream publishes. A device without
  NEON would die on the first NEON instruction, and the patch cannot detect that. Every SoC that ships an
  Android 9 (the app's `minSdkVersion` 28) build should have it.
- **The binaries' `.note.android.ident` says API 29.** Nothing gates a statically linked executable on
  that note, but an API 28 device is untested.

### Why x86_64 has an engine of its own

Upstream publishes Android builds for the two ARM ABIs only. Neither way around that works, as measured
on an API 36 x86_64 emulator:

- With a four-ABI build Android extracts only `lib/x86_64`, so an arm64-only engine is not there:
  `MorpheChessCom: Stockfish is not in /data/app/…/lib/x86_64: no engine was patched for this device's
  ABI`.
- With an arm64-only build, the ARM translator kills the engine at once (`SIGSEGV`, `fault addr 0x0`).

"x86" in a report usually names the family, not the 32-bit ABI. Windows Subsystem for Android, including
the [WSABuilds](https://github.com/MustardChef/WSABuilds) repacks, is an x86_64 guest on Intel/AMD PCs and
takes the engine below. A genuine 32-bit `x86` install gets no engine and fails the patch with the list
of supported ABIs.

This is the whole recipe for the asset:

```bash
NDK=$PWD/.tmp/_shared/ndk/android-ndk-r27c   # Stockfish's Makefile wants r27c or later
cd stockfish/src                             # src/ from the sf_19 linux tarball
PATH="$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin:$PATH" \
  make -j16 build ARCH=x86-64-sse41-popcnt COMP=ndk
llvm-strip stockfish                          # 99,918,384 bytes
mkdir -p pkg/stockfish && cp stockfish pkg/stockfish/stockfish-android-x86_64
tar czf stockfish-19-android-x86_64.tar.gz -C pkg stockfish   # 79,526,878 bytes
```

- `ARCH=x86-64-sse41-popcnt` is the Android x86_64 ABI's own floor, so the binary runs on every x86_64
  Android device, emulator and WSA.
- `ARCH=x86-64-universal` does not cross-build: `universal/entry_x86.cpp` asks for
  `__builtin_cpu_supports("vaes")` and `("avxvnni")`, which NDK r27c's clang rejects.
- The asset lives under this repository's non-semver `chess-engines` release tag. For a rebuild, update
  the archive and engine SHA-256 in `Engines.kt` and publish the asset before the bundle that points at
  it.
- Creating such a release takes GitHub's *Latest* flag from the newest bundle release;
  [release-workflow.md](../release-workflow.md#what-the-release-job-does) has the command that moves it back.

### Options

- **Engine build**: `Automatic (this device)` is the default. On Android it reads
  `Build.SUPPORTED_ABIS` and writes only the ABI Android extracts for the app; if that ABI has no engine
  (`x86`), it fails with the supported list. Off-device it writes every supported ABI the app carries, so
  pick the phone's ABI when patching on a desktop. `Every native ABI in the app` does that explicitly, and
  a single ABI writes only that one. Each engine is an ~80 MB download.
- **Downloaded Stockfish archive**: an archive fetched by hand. It is matched by SHA-256, so it serves
  the ABI whose build it holds; anything else still downloads. Use it when the patcher cannot make HTTPS
  work.

### A patcher with an empty certificate store

On some ROMs Morphe Manager runs in a JVM whose trust store is empty, so every download fails with
`InvalidAlgorithmParameterException: the trustAnchors parameter must be non-empty`. That is not the
network: changing DNS or a VPN cannot fix it. It was reported in
[Noam's issue #47](https://github.com/ImNoammm/Noams-Morphe-Patches/issues/47) and
[our #115](https://github.com/hyzor/hyzor-morphe-patches/issues/115), from Samsung, Pixel and WSA installs.
Any other download failure is an ordinary network one.

`Engines.kt` handles it in three steps:

1. The download as usual, checked against the JVM's own certificates.
2. On that one exception, a retry checked against **Android's certificates**, read as files from
   `/apex/com.android.conscrypt/cacerts` (Android 14 and later) and `/system/etc/security/cacerts`. A
   desktop has neither, so this step changes nothing there.
3. Only when neither store can be used, or the server can't be authenticated with Android's either (a
   TLS-terminating proxy), the check is dropped with a warning that says which case it was.

Step 3 is sound because of [the SHA-256 pin](#what-the-sha-256-pin-covers). All three steps, and a
deliberately wrong hash, were exercised from the CLI on a desktop (2026-12-09), with a stand-in folder for
the Android paths. To reproduce the environment, point the JVM at an empty key store:

```bash
keytool -genkeypair -alias dummy -keystore empty-trust.jks -storepass changeit -keypass changeit \
  -dname CN=dummy -keyalg RSA -validity 1
keytool -delete -alias dummy -keystore empty-trust.jks -storepass changeit   # 0 entries
export JAVA_TOOL_OPTIONS="-Djavax.net.ssl.trustStore=$PWD/empty-trust.jks \
  -Djavax.net.ssl.trustStorePassword=changeit -Djavax.net.ssl.trustStoreType=JKS"
```

The file must exist: with a missing path the JVM silently falls back to `cacerts` and nothing fails.

### What the SHA-256 pin covers

- **A MITM cannot substitute the engine.** The archive and the engine inside it are compared with the
  digests in `Engines.kt`, and any other bytes abort the patch. The tar reader parses before the digest is
  known, so it rejects a member over 128 MiB or a file name over 4 KiB. A MITM can still block, slow or
  see the download.
- **It does not defend a compromised bundle.** Whoever can rewrite the digests can rewrite the patch. The
  trust root is the attested `.mpp`; the pin ties the separately uploaded `chess-engines` asset to it.
- A cached engine is re-hashed on every run, and a hand-fetched archive is matched the same way.

### What was run where

- **arm64-v8a:** on a physical Pixel 9 (Android 17), 4.10.38: eval bar, two engine lines and
  `libstockfish.so` as the app's child process (~568 MB RSS).
- **x86_64:** on the API 36 emulator, last on 4.10.36, with the same result. With only the Stockfish
  patch applied the engine starts but draws nothing: the arrows and the bar live behind **Arrows in
  games**' board hooks.
- **armeabi-v7a:** static only. The written engine matches its pinned hash, but it has never run on an
  ARMv7 device.

## Google sign-in through Morphe MicroG

*GmsCore support* (off by default) routes the app's Play services calls to
[Morphe MicroG](https://github.com/MorpheApp/MicroG-RE) 8.0 or newer (`app.morphe.android.gms`).
Without it, **Continue with Google** opens Google's account picker and then drops back to the
login screen. Google refuses the re-signed app: "This android application is not registered to use
OAuth2.0" (`UNREGISTERED_ON_API_CONSOLE`), which the app sees as "[16] Account reauth failed".

- **The rewrite is shared with IMDb** (`shared/gms/`): manifest, Play services strings, the
  availability check and the spoofing metadata; [IMDb's page](imdb.md) explains each part. The
  original certificate's SHA-1 (`c4ec83315f230ffd8627c998b156985b34f619cf`) is read from the stock
  APK while patching.
- **Chess.com needs one more hook.** It signs in with `androidx.credentials`, which on Android 14
  and newer asks the system's Credential Manager, and that asks the real Play services whatever
  the strings say. `CredentialProviderFactoryFingerprint` finds
  `CredentialProviderFactory.getBestAvailableProvider` (`m91.a` on 4.10.42), and the patch makes it
  return the library's Play services provider, which then binds MicroG's
  `identity.service.signin.START`.
- **The library's newer route is kept off** (`CredentialProviderVersionCheckFingerprint`). Newer
  `androidx.credentials` versions (seen in Duolingo, not in Chess.com 4.10.38) sign in through
  `identitycredentials.service.START` when Play services reports 25.24 or newer. MicroG 8.0.0
  reports 25.50, but its `IdentityCredentialChooserActivity` compares the request with
  `app.morphe.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL` instead of
  Google's `com.google…` name and has no case for the `…SIWG_CREDENTIAL` button type, so it answers
  "Unsupported type" and the app sees "No provider data returned". The patch answers that one
  version check with no. Reported upstream as
  [MicroG-RE #346](https://github.com/MorpheApp/MicroG-RE/issues/346), open on 2026-12-25; the hook
  can go once a MicroG release fixes it.
- **Off by default**, because the app then depends on MicroG for everything it uses Play services
  for. There is no message when MicroG is missing.
- **Verified 2026-12-25** on the `Pixel_9` emulator (Android 16, x86_64) with Morphe MicroG 8.0.0:
  4.10.38, applied with `--validate` (111 strings moved), showed MicroG's account picker, and Chess.com
  then asked the new user for a username. The version-check hook was added after that; with it, a clean
  install opened the account picker again.
- **Not exercised:** finishing the sign-up, an existing Google-linked account, push notifications,
  ads or purchases through MicroG, Android 13 and older, and *Clone Chess.com* with this patch.

## Lichess puzzles in the puzzle screen

*Puzzles from Lichess* opens chess.com's `RatedPuzzlesGameActivity` in guest mode. The
extension does **not** rewrite the mode in the navigation extras: that value is mapped straight to
`ProblemSource` (ordinal 2 = `RATED_GUEST`, the queue the extension seeds), so forcing `REGULAR`, which
looks like the obvious way to get the Classic layout, leaves an empty board. The mode is only overridden
in the *settings* state (`SettingsAndCoachLoaded`), which is what the rating stats and the in-game filter read.

- Before the first batch is seeded, the extension empties chess.com's `RATED_GUEST` queue.
  The delete is a suspend DAO method, so the same table is cleared with
  `DELETE FROM tactics_problem WHERE source = 4` through Room's writable database. Without it,
  chess.com's older guest puzzles are served first and the screen shows chess.com's rating
  and history instead of Lichess's.
- The rating box reads the live Glicko rating, and the graph is drawn from a local history of
  the last 20 ratings (`lichess_puzzle_history`), not chess.com's rating history. **Reset
  rating** clears that history too.
- The in-game settings dialog hides the rows that do nothing in a Lichess session: Collect
  Puzzle Points, Always Show Rating, Show Puzzle Goals, Difficulty and Show Chat Hints.
  Mistake Feedback, Voice and Show Timer are local and stay. The full Settings → Puzzles page
  is unchanged.
- The filter holds on the next puzzle too. Next opens the replacement screen before the old
  instance is destroyed, so the extension tracks which puzzle screen is in front: the replaced
  instance's teardown must not hide its replacement. Backing out to the hub ends the session even
  inside the short Next hand-off window: the decision waits for the window to close instead of
  being skipped.

A working session logs `Lichess puzzles: cleared chess.com guest puzzles (source=4)` and
`storing 5 near <rating>`. Two oddities are worth knowing when one looks broken:

- A puzzle screen opened right after a cold start can show chess.com's guest shell (no coach, *Unrated*,
  a *Move* button) for a second or two before the rating box replaces it.
- The big button's label is read when the hub menu is built, so after a cold start it can still read
  *Solve Puzzles*. The click is intercepted either way, which tells a stale label from a feature that is
  off.

## Port notes

Obfuscated names rotate on every bump. Classes that print themselves are found by `classHolding`
(`shared/ClassLookup.kt`), which looks up a string that exactly one app class holds, usually the start of
its `toString()`. Those need no work on a bump. The names below are for reading the decompile:

| Anchor | Found by | 4.10.42 |
|---|---|---|
| Home online-now wrapper | the interface of the class printing `Loaded(users=` | `home/play/e3` (`e3$a` Loaded, `e3$b` the empty singleton returned when the row is hidden) |
| Puzzles hub state | `, isUnifiedPathEnabled=` | `puzzles/home/ui/h0` (19 params: user at 6, path at 7) |
| Puzzles hub path / user | `PathUiModel(tierList=` / superclass of the class printing `GuestUser` | `puzzles/home/ui/l0` / `m0` (guest `m0$b`) |
| Puzzle settings / stats events | `SettingsAndCoachLoaded(settings=` / `StatsAndFriendsLoaded(pathStats=` | `rated/r$n0` / `rated/r$s0` (stats at index 1) |
| Path stats / rating stats | `PathUserStats(xp=` / `TacticsStatsSummaryDbModel(user_id=` | `path/ui/x3` (12 params, `I` at index 1) / `puzzles/db/model/n` |
| Classic puzzle state / graph / point | `Classic(timer=` / `PuzzleRatingHistoryState(startPoint=` / `PuzzleRatingPoint(ratingValue=` | `rated/ui/y0$a` / `t` / `u` |
| Time-control compose file | `moreToggleArrow` | `gamesetup/compose/n` (`i` with 7 params, `b` with 4) |
| Router's `navigate` marker | the parameter type that is not `Navigation…` | `navigationinterface/e` |

These are still tied to a name or shape, so check them on the next bump:

| Anchor | 4.10.42 |
|---|---|
| Premium-tier getter | `SessionStore.G()` (matched by return type; 4.10.42 moved the sync getter here when `F()` became the premium-status Flow) |
| Puzzle next button | `RatedPuzzlesGameViewModel.b5(JZ)V`, matched by its parameters and `onNextClicked$2` |
| Old board state | `vm/movesinput/z` (field `a` is the position; was `y` in 4.10.40) |
| Puzzle solution / service | `puzzles/db/model/l`, `puzzles/api/h` (method `b`) |
| Puzzles directions | `PuzzlesGame(mode, skipTrainFreeview)` with a synthetic mask constructor; the extension builds `(mode, 2)` |
| Game Review position | the history item's field whose type has `getSideToMove()`; the position interface is `variants/d` on 4.10.42 (it rotates: `d` in 4.10.36, `e` in 4.10.38, back to `d` in 4.10.42) |
| Game Review move converter | the static `(variants position, String, boolean) -> l` method, found by shape and passed to `GameReviewExtension.converterClass()` (`compengine/c` on 4.10.42; `MoveConverterKt` is gone) |
| Game Review PGN parser | `chessboard/pgn/o.a(String, boolean, boolean, FenType)` |
| v2 piece layer | the `chessboard/v2/` `ViewGroup` with `setPiecesGraphics()` (`v2/m0` on 4.10.42; was `PiecesView`) |
| Classic animated piece | the `viewlayers/` `View` whose method takes an `Animator` (`viewlayers/a` on 4.10.42; was `AnimatedPiece`) |
| Compose game/puzzle bars | the one method per package holding `$this$BottomActionsBar`: `versusbots/ui/game/l`, `puzzles/rated/ui/q`, `passandplay/x`; button `palette/components/t.d`, composer state `androidx.compose.runtime.e.h` |
| Game Review bottom bar | the class holding `GameReviewBottomActions` (`gamereview/ui/reviewing/e`); 8-param calls to `palette/components/t.c`, action `palette/components/a$a`, wrapper `a$c`, list `l1.a` |

`ChessBoardTheme`, `DarkAndLightSquares`, the palette and the path theme are found by `toString` strings or
wide literals and have survived every rename so far.

Lessons that cost time:

- **A class name that still exists can be the wrong class.** In 4.10.42 `variants.e` still exists as a
  two-int class while the position interface is `variants.d` again, and `home/play/r2` is unrelated; in
  4.10.40 the old `home/play/p2`, `rated/ui/o`, `rated/ui/p` and `gamesetup/compose/h` were all unrelated.
  Prefer `classHolding`; its search skips the extension, whose own copy of a string would otherwise count as a
  second match.
- **The next button has two callers.** 4.10.40 added a swipe to the next puzzle, behind the server flag
  `rated_puzzles_swipe_to_next`. It and the button both call `b5(long, boolean)`, and the boolean only picks
  the analytics event, so one hook covers both.
- **The minutes and bonus sliders share one composable.** `sliderMin` gets the slider's maximum (120 or 60)
  to tell them apart. Without that, the bonus time could be dragged to -4 seconds.
- **Re-check the extension's own names, not only the patches.** Reflection names in the extension rot
  with the R8 map too, and `--validate` does not cover them. Resolve them by shape.
- **A reflection-built app model fails silently.** When a hook builds one, match on the roles (the int
  that is the text, the `Function0` that is the click), copy the rest from an instance the app made, and
  check the surface on a device. A changed menu-button constructor once made *Solve Puzzles* vanish with
  no log line.
- **Game Review constructors gain parameters.** `Report` is found by its `(Glyphs, List)` tail and
  `GameAnalysisPermissions` as "booleans plus one `QuotaType`". When either lookup goes stale, the
  analysis finishes and the coach then says *Sorry. I was not able to review your game*
  ([issue #115](https://github.com/hyzor/hyzor-morphe-patches/issues/115)).
- **Phase accuracies can be null.** A game with no middlegame or endgame has null `Float`s in
  `ReviewData.whitePhases`/`blackPhases`; keep them boxed until `phaseGlyph(Float)`
  ([issue #144](https://github.com/hyzor/hyzor-morphe-patches/issues/144)).
- **An erased signature can be shared by two callbacks**, as with the board and pieces tiles. The body is
  the anchor.
- **A missing getter can mean a removed property, not a missed hook.** `bgSurface` is still assigned but
  nothing reads it, so it left the AMOLED `ROLES`.
- **Reach an obfuscated implementation through its own lambda.** `PathProgressRepositoryImpl` keeps its
  name only on its lambdas: take the `this$0` field of one, and assert the class has the methods the hook
  expects. A plain shape scan matched a lambda instead.
- **Read the disassembly before restructuring a lookup.** The puzzle scoring body is still in the scoring
  method, two instructions from the `"Scoring puzzle "` literal.
- **4.10.42 renamed extension reflection targets silently.** `--validate` passed while the extension's own
  names were wrong: `variants.e` still existed but was an unrelated two-int class (the position interface
  had moved back to `variants.d`), `MoveConverterKt` was gone, `PiecesView` was `v2/m0`, `AnimatedPiece`
  was `viewlayers/a`, and `SessionStore.F()` had become a Flow with the sync getter at `G()`. Both Game
  Review helpers and the board layer checks now resolve by shape; the converter class is passed in by the
  patch through `converterClass()`. Re-check the extension tables against the new DEX on every bump.
- **4.10.42 moved pass-and-play to Compose.** `PassAndPlayActivity` now renders only an `AndroidView`
  `ChessBoardView`; `pass_and_play_control_view.xml` and `pauseControlView` are gone, and the new
  `view_practice_play_control.xml` belongs to Practice Play. The Arrows resource patch edits the remaining
  XML bars (`live_game_control_view`, `daily_game_control_view`, `view_puzzle_control`,
  `view_puzzle_battle_control`, `activity_puzzles_rush_game`) and the Compose `BottomActionsBar` injection
  covers bots/coach, rated/Lichess puzzles and pass-and-play.
- **The Compose bar inserts at every exit jump, not after the last button.** A `BottomActionsBar` branch
  draws its own buttons then jumps to the shared end (`Kotlin/Unit` return). Inserting after the last
  `t.d` call left buttonless branches without Arrows; inserting a `startReplaceGroup`/`endReplaceGroup`
  pair in front of each jump to the end gives every branch the two buttons. The review bar is different:
  it builds an action list passed to `t.c`, so `ArrowsChip.addActions` receives that list object (`l1`)
  before the call and the state binding sits at the top of the composable method.
- **A new patch needs its marker in `Features` before it can be toggled.** `markFeaturePatched` writes
  `return true` into the extension's marker method; if the marker name does not match, the row disappears
  from hyzor's Patches without an error. Both arrows patches and *All-square coordinates* depend on
  `settingsPatch` and the shared `arrowsCorePatch`, so selecting any of them alone still builds the
  board layers. *Disable FLAG_SECURE* skips extension classes when rewriting calls, or its own
  helpers would call themselves; the `methodCall` fingerprints avoid decoding every method.
  *Prefer IPv4* also finds its OkHttp hooks by the exception string, so the obfuscated DNS classes
  are not pinned by name; a build where either of the two expected lookups moves fails the patch
  instead of silently leaving one unhooked.

### A smali insert can lose its own guard

`if-ne`/`if-eq` are format 22t, with four-bit register fields, `v0`–`v15`. A `p` register above `v15`
cannot be encoded, and the assembler's response is a warning plus *nothing emitted*:

```text
[8,20] The maximum allowed register in this context is list of registers is v15
```

The statements around the dropped guard then run unconditionally, which happened in the time-control
patch. Never treat `[8,20]` as noise, compare the output against the stock method, and never write a guard
whose skip path would leave the replaced value undefined.

## First-run onboarding

Recorded 2027-01-01 on a clean `4.10.42-googleplay` install (the `com.chess.hyzor` clone on an
Android 16 x86_64 emulator, the default patch set, Stockfish included):

1. **Sign-in screen** — "Play. Learn. Have Fun!", Phone Number / Continue with Email / Continue
   with Google, and **Play as Guest** in a pill at the bottom. There is no other way past this
   screen. Tap **Play as Guest**; the first tap brings up **"Allow Chess to send you
   notifications?"** (it can arrive over the sign-in screen). Tap **Don't allow**, then tap
   **Play as Guest** again.
2. **Welcome card**, one page per applied feature group (the extension's own). Page 1 "Thanks for
   patching!" → **Next**; page 2 "Game reviews" ("Local Stockfish depth" Fast / Standard / Deep /
   Maximum, "Analyze with Lichess": Lichess's servers or Analysis board) → **Next**; page 3
   "Lichess puzzles" (Download 20k / 50k / 100k / 500k / All puzzles, Delete puzzles, or
   nothing) → **Download 20k puzzles** shows "20,000 puzzles on this phone, 0 solved" →
   **Done**. With a smaller patch set only page 1 is shown and its button reads **Done**.
3. The flow ends on **Home** with the bottom bar Home · Puzzles · Learn · Watch · More.

No permission grant and no sign-in are needed for the patched surfaces: **More → Analysis**
(New Analysis / Set Up Position / Paste PGN or FEN / Previous Analysis), **More → Explorer**, and
the **hyzor's Patches** row at the top of More, which opens the extension's settings. The
cloned `com.chess.hyzor` build installs as a second app and walks the same screens on its own
first run.

## Tracking

*Disable tracking* has no switch in the settings screen: part of it is manifest flags. It hooks each tracker where
it starts:

| Tracker | Hook | Why there |
|---|---|---|
| Usage events, metrics, log events, experiment exposures | `useractivity/Tracker`: the event method answers null, the two metric methods and the sending loop return | `analytics/q` and the metric helpers all end here. Null is what callers already get when the event flag is off |
| Live-game connection and move metrics (`client-metrics-cf.chess.com`) | `ClientMetricsHelperImpl`: every void method of its interface except `clear()` | The game code only calls the interface |
| Crashlytics, personalised ad targeting | Both consent states answer `false` for every `TrackingCategory` | `CrashlyticsAndBugsnagMonitoring` and `AditudeAdsInitializer` follow that answer. The state for accounts without a banner otherwise allows everything |
| Crashlytics at startup | The SDK's collection check (the class with `firebase_crashlytics_collection_enabled` and one no-argument boolean method) answers `false` | It prefers the answer an earlier run saved over the manifest, and runs before consent is known |
| AppsFlyer | `AppsFlyerManager.initialize()` and the push-token report | The SDK never starts |
| UID2 advertising identity | `UID2Identity`'s void methods | It is made from the account's email address |
| Engine log uploads | The two methods in `compengine/` that queue `UciLogUploadWorker` and `BinaryCeeLogUploadWorker` | WorkManager keeps those names |
| Google Analytics, Performance, Sessions, In-App Messaging, Facebook | Manifest flags; the advertising-ID, ad-services and install-referrer permissions are removed | They start from the manifest |

- **`firebase_data_collection_default_enabled` must stay out.** Firebase Messaging uses it as the default for its
  own auto-init, so turning it off would stop push-token refreshes.
- **Lost with it:** Firebase In-App Messaging campaigns, and AppsFlyer links that open a certain screen after an
  install.
- **Left alone:** the OneTrust banner and its requests (the ad SDKs read the answer), Intercom support chat, Remote
  Config (feature flags), and the ad SDKs, which *No ads* keeps from loading.
- Uploads that Google's transport library queued before the patch are still sent. Nothing new was queued in the
  check below.

## Push registration on a re-signed build

`extensionHookPatch`, the base of the settings-backed patches, and *Clone* depend on
`spoofCertificateHeaderPatch` ([why](../architecture.md#signing-and-what-it-breaks)). A clone also changes
the package name, which this does not spoof, so a key restricted by package still refuses it. Checked
statically on 2026-12-24: the stock SHA-1 is in the patched DEX. On 2026-12-27 a clean first run of 4.10.40 with
*Disable tracking* got a push token: Firebase bound the app's `FcmListenerService`, and its Installations request
had the same size as without the patch. Push delivery was not tested. The app strips Firebase's log lines, so watch
`dumpsys activity services com.chess` for that service instead; a `FirebaseMessaging: Invoking onNewToken` line in
the log can come from another app, such as the Play Store.

## Verification

`tools/device_test.py` (2027-01-01, `Pixel_9_20GB` emulator, Android 16, x86_64, 4.10.42 default set, updated in
place over the signed-in 4.10.40 install): every check passes. It covers the patch settings row, the missing
Membership row, a running `libstockfish.so` process on the analysis board, Analytics and the ad permissions. The
unpatched app was not run, because replacing the installed app would erase its data.

**4.10.42, `Pixel_9_20GB` emulator** (Android 16, x86_64), 2027-01-02, Morphe Desktop 2.9.0. The default set
applied with `--validate` (25 of 25, 122 of 93,965 classes mutable) and installed in place. For
*Prefer IPv4*:

- `device_test.py` passed including the new settings-row check; the switch is in hyzor's Patches → Games
  and off by default. Toggling it on and back off left the app on Home with no crash.
- A patched-DEX scan found `Network.lookup` called at index 0 in exactly two methods:
  `com.google.android.s04.lookup(String)` and
  `com.criticalblue.approvsdk.NetworkServicesAndroid$c.lookup(String)`;
  `com.chess.features.daily.challenge.g.lookup` was left untouched. The extension unit tests
  (`NetworkTest`) cover IPv4-first ordering with distinct fixture addresses, single-family/empty
  lists and IP-literal detection.
- **Not exercised:** a real broken-IPv6 network, Lichess import/export on the device, and a
  TCP-level check that the Lichess helper falls back across several IPv4 addresses and then the
  original hostname with valid SNI; those are verified from the patched DEX and the unit tests
  only.

**4.10.42, `Pixel_9_20GB` emulator** (Android 16, x86_64), 2027-01-02, Morphe Desktop 2.9.0. The default set
applied with `--validate` (24 of 24, 120 of 93,953 classes mutable) and installed in place. For
*Disable FLAG_SECURE*:

- `device_test.py` passed including the settings-row check; the switch is on by default, toggling
  it off showed the restart bar ("Restart the app to apply your changes"), and toggling it back on
  and restarting the app returned to Home with the switch still on. A scan of the patched DEX found
  no remaining direct calls to `Window.setFlags`, `Window.addFlags` or `SurfaceView.setSecure`
  outside the extension's own `FlagSecure` methods.
- The operator confirmed screenshots work in the emulator (2027-01-02).
- **Not exercised by the automated flow:** starting a live game or launching Game Review; the
  patched DEX, settings checks and operator screenshot check cover what was run.

**4.10.42, `Pixel_9_20GB` emulator** (Android 16, x86_64), 2027-01-02, Morphe Desktop 2.9.0. The default set
applied with `--validate` (23 of 23, 94 of 93,951 classes mutable) and installed in place. For
*All-square coordinates*:

- The switch is in **hyzor's Patches → Board**, off on a first install. Switched on, the analysis
  board and **Play Bots → Coach David** showed the subtle `a1`–`h8` label in the bottom-left of
  every square under the pieces. **Flip Board** in the analysis menu and the bot game's flipped
  start kept every label on the right square. Toggling it back off was left at the default and
  `device_test.py` passed (including the new settings-row check).
- **Not exercised:** live/daily/puzzle screens (both boards use the shared marks layers), and
  stock builds of 4.10.42 other than this APKMirror APKM.

The previous same-day round applied the default set with `--validate` (22 of 22, 94 of 93,951 classes
mutable) and installed in place; the 2027-01-01 round applied 21 of 21 and 90 of 93,947 mutable. For the
Arrows change:

- **Arrows in games** on the emulator, signed out as a guest: **Play Bots → Coach David** showed **Arrows**
  and **Clear** in the bot bar (the Compose `BottomActionsBar` injection); tapping Arrows, dragging e2–e4
  and tapping Clear left the pawn on e2, so drawing did not move a piece. The bot game's post-game
  analysis bar also showed both buttons, and a rated guest puzzle showed **Arrows** and **Clear** in its
  Compose bar and took an Arrows drag without crashing. Moving pieces again with Arrows off was not
  re-checked on this build (last checked on 4.10.40, above).
- **Arrows in reviews**, after signing in on the emulator: **Game Review → Local Stockfish → Start Review**
  opened the review board; logcat said `Arrows review bar: actions 3, drawing false`, the bottom bar showed
  **Arrows** and no **Clear**, tapping Arrows made **Clear** join the bar, dragging e2–e4 left the pawn on
  e2, and turning Arrows off folded **Clear** away again. The actions use the app's own bottom-bar button
  style and icons.
- **Not exercised:** live/daily/puzzle-battle/Puzzle Rush XML buttons by tap, and pass-and-play's Compose
  bar (applied and validated, but no safe local screen was opened for it on this pass).

**4.10.42, `Pixel_9_20GB` emulator** (Android 16, x86_64), 2027-01-01, Morphe Desktop 2.9.0. The default set
applied with `--validate` (21 of 21, 90 of 93,947 classes mutable), and so did *Clone Chess.com* on top of it (the
same 21 plus Clone). Updated in place over 4.10.40 with a signed-in session:

- Cold start without a fatal exception, the session intact, and Home renders with the hooked sections; **More** shows
  the **hyzor's Patches** row and no Membership row.
- **Unlimited Game Review**: **Game Review** opens the reviewer chooser (*Review on chess.com*, *Local Stockfish*,
  *Analyze with Lichess*); **Local Stockfish** opened the summary and **Start Review** rendered the review board with
  `e4 is a book move` and a later move as good (`Bb4+ is good`). That exercised the rewritten position and converter
  lookups. The log said `Opening the saved review`, so a fresh local analysis was not run on this build; the analysis
  board itself is covered by Stockfish below.
- **Stockfish analysis**: **More → Analysis → New Analysis** starts `libstockfish.so` (device test). The visual eval
  bar and engine lines were not re-checked by screenshot on 4.10.42.
- **Clone Chess.com**: clean reinstall of the clone on the emulator; walks the onboarding recorded above to Home.

**Last checked on 4.10.40** (`Pixel_9` emulator, Android 16, x86_64, 2026-12-27, Morphe Desktop 2.8.0; and
`device_test.py` on a physical Pixel 9, Android 17, updated in place over 4.10.38 with a signed-in session):

- **Puzzles from Lichess**: seeds the queue, opens the classic screen with the rating box and graph, scores a
  wrong move locally, **Next** opens another Lichess puzzle, and the hub is unchanged afterwards.
- **Arrows in games**: dragging draws an arrow in a bot game, and moves work again with it off.
- **Time controls under a minute**: the custom slider reaches 10 sec and the bonus slider stops at 0. No game was
  started with such a time.
- **Disable tracking**: the same one-minute session (cold start, four tabs, background) was captured with and without
  it. `app-measurement.com`, AppsFlyer and `firebaseinappmessaging.googleapis.com` were contacted only without it, and
  uploads to `www.chess.com` fell from about 31 to 13 kB. Google Analytics logs "deactivated via the manifest". Home,
  Puzzles and More work.
- *GmsCore support* (with MicroG) and *Clone Chess.com* applied alongside the default set.

**Only checked on 4.10.38** (physical Pixel 9, Android 17, arm64-v8a, 2026-12-23): *Unlock all themes*, where locked
pieces, boards and sounds can be selected and the choice survives a restart. The backend rejects them as
described [above](#unlock-all-themes).

**Only checked on 4.10.36** (emulator, 2026-12-12): Board colors on and off with the inert tiles, and hiding Home
sections.

**Static only:** *Arcade animations*.

**Not exercised on 4.10.42:** a live game with *Disable tracking*, push delivery, the swipe to the next puzzle (its
server flag was off), *Limits as toasts* on a reached limit, Google sign-in, Lichess-account reviews, *Review on
chess.com*, Deep/Maximum depth, the effects of *No ads*, *Unlock Premium content* and *Unlock all bots* beyond their
client gates, *Hide Premium-only content* beyond the More tab, live/daily/puzzle XML Arrows buttons by tap,
pass-and-play Arrows, Lichess puzzles, theme and board-color screens, time controls, GmsCore, and the
internal-target checks listed as last checked on older versions.
