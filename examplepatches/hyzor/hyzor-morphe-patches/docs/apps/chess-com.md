# Chess.com

Package `com.chess`, supported target `4.10.38-googleplay` (versionCode 280180). The patches
are written for that build only: no older version's shapes are kept as fallbacks.
Sources: [`patches/.../chesscom/`](../../patches/src/main/kotlin/dev/hyzor/patches/chesscom/) and
[`extensions/chesscom/`](../../extensions/chesscom/).

This is the largest set in the bundle, and most patches are backed by the Java extension in
`extensions/chesscom`. The Kotlin patches find and hook the right places and do the resource and
manifest work; the feature logic lives in the extension.

The set is a port of [Noam's Morphe Patches](https://github.com/ImNoammm/Noams-Morphe-Patches)
(GPLv3). The clone patch is derived from
[PrathxmOp/Prathxm-Patches](https://github.com/PrathxmOp/Prathxm-Patches) (GPL-3.0).

## hyzor's Patches settings

Applying **hyzor's Patches settings** adds a *hyzor's Patches* row at the top of the More tab. It opens
`MorpheSettingsActivity`, which is part of the extension. Settings are stored in the `morphe_chesscom`
SharedPreferences file; keep that name, or existing toggles are lost on update.

- **Board:** Arcade animations, Board colors, Arrows in games.
- **Look:** AMOLED black, Accent color, Home screen, Bottom bar, Unlock all themes.
- **Games:** Time controls under a minute, Stockfish analysis, Lichess Puzzles, Unlock all bots,
  Unlimited Play Coach, Unlock Premium content, Unlimited Game Review.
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

## Caveats

- **One target, no fallbacks.** The patches name the supported build's classes and methods directly. A
  class or method that moves in a new build fails the patch instead of matching a stale shape.
- **Stockfish analysis needs internet while patching**; see [Stockfish analysis](#stockfish-analysis).
- **Patching needs a lot of memory.** The 12 modules of the ~250 MB APKM are merged into a 539 MB
  (uncompressed) APK before patching. On 4.10.38 with patcher 2.9.0 and CLI 2.8.0 (2026-12-23), a
  768 MB heap is reliable (~1.2 GB RSS), 448–512 MB is borderline, and 256–416 MB fails during the merge
  or table load. An unbounded desktop heap peaks at ~2.3 GB RSS; Morphe Manager on a phone reports
  ~1.1 GB. What remains is mostly the patcher's own floor (resource table, DEX indexing, output
  compression); keep the patches off it by following
  [Memory use while patching](../architecture.md#memory-use-while-patching). 77 of 91,869 classes are
  mutable. On a small device, an arm64-only bundle halves the input. `--striplibs` does not lower the
  peak, because it runs after the merge.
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
  `CredentialProviderFactory.getBestAvailableProvider` (`h91.a` on 4.10.38), and the patch makes it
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
in the *settings* state (`rated/u$m0`), which is what the rating stats and the in-game filter read.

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

Obfuscated names rotate on every bump. The ones the patches and the extension name directly on 4.10.38
(280180), and so must be re-resolved on the next one:

| Anchor | 4.10.38 |
|---|---|
| Premium-tier getter | `SessionStore.F()` (matched by return type) |
| Home online-now wrapper | `home/play/p2` (`p2$a` Loaded, `p2$b` the empty singleton returned when the row is hidden) |
| Home `Content` sections | 8; `home/play/r2` prints `QuickPlay(...)` and is passed through |
| Puzzles hub state | `puzzles/home/ui/e0` (19 params: user `i0` at 6, path `h0` at 7); guest user `i0$b` |
| Puzzle settings / stats events | `rated/u$m0`, `rated/u$r0` (stats at index 1) |
| Path stats | `path/ui/q3` (12 params, `I` at index 1) |
| Classic puzzle state / graph / point | `rated/ui/m0$a`, `ui/o`, `ui/p` |
| Time-control compose file | `gamesetup/compose/h` (`i` with 7 params, `b` with 4) |
| Old board state | `vm/movesinput/y` (field `a` is the position) |
| Puzzles directions | `PuzzlesGame(mode, skipTrainFreeview)` with a synthetic mask constructor; the extension builds `(mode, 2)` |
| Game Review position | the history item's field typed `chessboard/variants/e`; the converter is found by `(position, String, boolean) -> l` |

`ChessBoardTheme`, `DarkAndLightSquares`, the palette and the path theme are found by `toString` strings or
wide literals and have survived every rename so far.

Lessons that cost time:

- **A class name that still exists can be the wrong class.** In 4.10.38 the old `path/ui/b3`,
  `rated/ui/u` and `rated/ui/v` are unrelated lambdas. Match the constructor or method shape first, then
  take the class the match names.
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

Recorded 2026-12-23 on a clean `4.10.38-googleplay` install (Pixel 9 `tokay`, Android 17,
arm64-v8a, the default patch set, Stockfish included):

1. **"Allow Chess to send you notifications?"** — on 4.10.38 this dialog arrives immediately on
   first launch, over the sign-in screen. Tap **Don't allow**.
2. **Sign-in screen** — "Play. Learn. Have Fun!", Phone Number / Continue with Email / Continue
   with Google, and **Play as Guest** in a pill at the bottom. Tap **Play as Guest**; there is
   no other way past this screen.
3. **Welcome card**, one page per applied feature group (the extension's own). Page 1 "Thanks for
   patching!" → **Next**; page 2 "Game reviews" ("Local Stockfish depth" Fast / Standard / Deep /
   Maximum, "Analyze with Lichess": Lichess's servers or Analysis board) → **Next**; page 3
   "Lichess puzzles" (Download 20k / 50k / 100k / 500k / All puzzles, Delete puzzles, or
   nothing) → **Download 20k puzzles** shows "20,000 puzzles on this phone, 0 solved" →
   **Done**. With a smaller patch set only page 1 is shown and its button reads **Done**.
4. The flow ends on **Home** with the bottom bar Home · Puzzles · Learn · Watch · More.

No permission grant and no sign-in are needed for the patched surfaces: **More → Analysis**
(New Analysis / Set Up Position / Paste PGN or FEN / Previous Analysis), **More → Explorer**, and
the **hyzor's Patches** row at the top of More, which opens the extension's settings. The
cloned `com.chess.hyzor` build installs as a second app and walks the same screens on its own
first run.

## Push registration on a re-signed build

`extensionHookPatch`, the base of the settings-backed patches, and *Clone* depend on
`spoofCertificateHeaderPatch` ([why](../architecture.md#signing-and-what-it-breaks)). A clone also changes
the package name, which this does not spoof, so a key restricted by package still refuses it. Checked
statically on 2026-12-24: the stock SHA-1 is in the patched DEX. Whether the API key is restricted, and
push delivery, were not tested.

## Verification

**4.10.38, physical Pixel 9** (Android 17, arm64-v8a), 2026-12-23, bundle `1.23.1-dev.1`, Morphe Desktop
2.8.0. The default set applied with `--validate` (20 of 20, 78 of 91,869 classes mutable). As a guest:

- Cold start without a fatal exception; the onboarding above; Home renders with the hooked sections.
- **More** shows the **hyzor's Patches** row and no Membership row or *Try Premium* banner; the settings
  list every applied feature; AMOLED black applies.
- **Puzzles from Lichess** sits below **Solve Puzzles**, seeds the queue and opens the classic screen with
  the rating box and graph.
- **Stockfish analysis**: **More → Analysis → New Analysis** draws the eval bar and two engine lines.
- **Arrows in games**: the chip shows in a bot game and dragging draws an arrow.

Signed in, **Unlock all themes**: locked pieces, boards and sounds can be selected, and the choice survives
a restart. The backend rejects them as described [above](#unlock-all-themes).

**Only checked on 4.10.36** (emulator, 2026-12-12), and applied but not opened on 4.10.38: a full *Local
Stockfish* Game Review with **Start Review**, a wrong Lichess move scored locally, Board colors on and off
with the inert tiles, and hiding Home sections.

**Static only:** *Time controls under a minute* (the guest setup flow has no custom slider), *Arcade
animations*, and *Clone Chess.com* (manifest checked on 4.10.36, never run on a device).

**Not exercised:** Lichess-account reviews, *Review on chess.com*, Deep/Maximum depth, the effects of *No
ads*, *Unlock Premium content* and *Unlock all bots* beyond their client gates, and *Hide Premium-only
content* beyond the More tab.
