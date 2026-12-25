# Chess.com

Package `com.chess`, supported target `4.10.38-googleplay` (versionCode 280180). The patches
are written for that build only: no older version's shapes are kept as fallbacks.
Sources: [`patches/.../chesscom/`](../../patches/src/main/kotlin/dev/hyzor/patches/chesscom/) and
[`extensions/chesscom/`](../../extensions/chesscom/).

This is the largest set in the bundle: 21 patches, most of them backed by the Java
extension in `extensions/chesscom` (about 50 classes). The Kotlin patches find and hook the
right places, and do the resource and manifest work; the feature logic lives in the
extension, which is merged into the patched app as a DEX.

The set is a port of [Noam's Morphe Patches](https://github.com/ImNoammm/Noams-Morphe-Patches)
(GPLv3), ported to the supported build. The clone patch is derived from
[PrathxmOp/Prathxm-Patches](https://github.com/PrathxmOp/Prathxm-Patches) (GPL-3.0); the
file header keeps that attribution.

## hyzor's Patches settings

Applying **hyzor's Patches settings** adds a row at the top of the More tab (titled
*hyzor's Patches*). That screen is
part of the extension (`MorpheSettingsActivity`, registered in the manifest by a resource
patch) and groups the options into *Board*, *Look*, *Games* and *Less clutter*. Settings are
stored in the `morphe_chesscom` SharedPreferences file.

Every feature has a marker method in `Features`; the patch flips its marker to `true` when
it is applied, and the settings screen only lists the features whose marker answers `true`.
A patch you did not select therefore does not appear, and cannot be switched on. The
extension learns about the app lifecycle through a hook that
`ExtensionHookPatch` inserts into `MainApplication.onCreate()`: that gives it the
`Application` context and lets it follow which activity is on screen.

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

One switch decides it: **Board colors** in *hyzor's Patches*. On, every hook replaces the board
of the app itself; off, every hook passes the theme through unchanged, so the board picked in
*More → Theme → Board* applies — including the app's patterned themes, which this patch does
not reproduce. There used to be a second "Use the app's board theme" switch inside the feature
page; it is gone, because a feature page that can undo its own feature leaves two places that
answer the same yes/no, and the settings list already has the honest one. The app's own board
choice is never touched by either state, so turning the feature off restores the board that was
already selected there.

The stock theme screen has no way of showing that its boards are replaced: while the feature is
on, its previews draw our colours too, so a tile can be tapped without the board changing. The
Board tab is therefore made inert while the feature is on:

- `BoardColors.noticeStockThemes` is hooked into `ThemeSettingsActivity.onCreate` and says it
  when the screen opens, once per app run so repeat visits stay quiet.
- Each board tile goes through one callback — `ThemeSettingsScreenKt$ThemeSettingsScreen$6$1.q`
  (`(Lcom/chess/themes/m0$b;)V` wrapping the board, identified by the `onBoardSelected` work in
  its body because the Pieces tile's callback has the same erased signature), which stores the
  choice in the screen's state and then saves it. `BoardColors.blockStockBoardSelection`
  is hooked in front of it: while the feature is on it returns true, so the choice is neither
  stored nor saved and the tile does nothing; every such tap toasts *"These boards are disabled.
  Turn Board colors off in hyzor's Patches."*, except within five seconds of the screen's own
  notice, which the user just read.

Compose cannot grey the tiles out from a patch, so an inert tile plus the toast is what "disabled"
looks like here. The other tabs (*Pieces*, *Background*, *Sounds*) and the *Theme* presets keep
working — only the board is replaced, so only its tiles are blocked.

## Caveats

- **One target, no fallbacks.** The patches name the supported build's classes and methods
  directly; there is no older version's shape behind a lookup. A class or method that moves
  in a new build fails the patch instead of matching a stale shape.
- **Stockfish analysis needs internet while patching**, and an engine for the ABI the app
  installs with — see [Stockfish analysis](#stockfish-analysis) for where each ABI's engine
  comes from, the two options, and what a failed download means.
- **Patching Chess.com needs a lot of memory.** The APKM is 248–259 MB and its 12 modules (four
  ABIs, seven densities) are merged before patching: the merged APK is 539 MB uncompressed
  (8 DEX, ~82 MB; `resources.arsc`, 25 MB). The patcher loads the 8 DEX files and builds
  instruction indexes for 91,869 classes, parses the resource table into ARSCLib's object
  graph, then compresses and signs the output APK (270 MB with no Stockfish engine; each engine
  adds ~80 MB compressed). Measured on 4.10.38, patcher 2.9.0, Morphe CLI 2.8.0 (2026-12-23):
  an unbounded desktop heap peaks at ~2.3 GB RSS; `-Xmx768m` at ~1.2 GB; 256–416 MB heaps fail
  during the merge or table load, and 448–512 MB is borderline. On a phone, Morphe Manager
  reports ~1.1 GB because this same work runs in its process with ART and zip overhead on top.
  Scanning the app through `mutableClassDefBy` once made all 91,400 classes mutable and peaked
  at 4.7 GB, failing at a 1.5 GB heap (see
  [issue #7](https://github.com/hyzor/hyzor-morphe-patches/issues/7)); only the hooked classes
  are mutable now (77 of 91,869 on 4.10.38).
  The bundle's own add-on to that floor is gone too. Several patches used to walk every method
  of all 91,869 classes and decode every instruction; JFR attributed ~1.4 GB of sampled
  allocations (30 % of the run's 4.16 GB) to those scans. They now use the patcher's indexes:
  `classDefByStrings` for `is_guest_mode_started`, indexed `Fingerprint` filters (`fieldAccess`,
  `newInstance`, `methodCall`) for the bottom-bar, settings-builder and time-setter searches,
  and declared `definingClass`/`superclass`/`parameters`/`returnType` on the Game Review, More
  click and theme-tile fingerprints. In a 4.10.38 A/B the sampled allocations fell to 3.07 GB,
  the affected patches each finish in under 100 ms, and the patched DEX, `resources.arsc` and
  manifest are byte-identical to the old bundle. What remains is the patcher/ARSCLib floor:
  the table catalog alone is ~460 MB of sampled allocations, DEX indexing ~250 MB and output
  compression/signing ~150–200 MB.
  Still worth doing on a small device: an arm64-only bundle is about half that input (the
  other three ABI splits are ~120 MB). Stockfish's *Engine build* defaults to
  `Automatic (this device)`, which on the phone (Morphe Manager) writes only the device's ABI;
  off-device, where the target device is unknown, it still writes every ABI the app carries, so
  a desktop patch for a phone should pick the phone's ABI (or use an arm64-only input/`--striplibs`
  to leave one). A 4-ABI APKM with all three engines is ~230 MB more output and the
  compression/signing work that goes with it. Morphe's *Strip libs* option (`--striplibs`) does
  not reduce the peak: it runs after the bundle is merged, so patching peaks the same, and only
  the output gets smaller.
- **Clone Chess.com changes the package name** to `com.chess.hyzor` and renames the app's
  own permissions and provider authorities so both installs can coexist. It is off by
  default; leaving it off keeps the normal `com.chess` package that updates in place.
- **Lichess puzzles are local.** Puzzles are scored with Lichess's Glicko rating on the
  phone and nothing is sent to chess.com. Online Lichess features (server-side Game Review)
  need a Lichess login.
- **Nothing premium is unlocked on the server.** *Unlock Premium content* forces the app's
  tier check to the top tier, so every client-side gate opens; the chess.com backend still
  decides what the account may play or download.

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

Both are upstream's own binaries, used as published:

| | `arm64-v8a` | `armeabi-v7a` |
|---|---|---|
| archive | `stockfish-android-arm64-universal.tar.gz`, 80,233,187 bytes, `ebb24051…` | `stockfish-android-armv7-neon.tar.gz`, 80,008,700 bytes, `47c34963…` |
| engine in it | `stockfish/stockfish-android-arm64-universal`, `ffd8fc20…` | `stockfish/stockfish-android-armv7-neon`, `993a3e8b…` |
| ELF | 64-bit AArch64, static | 32-bit ARM, EABI5, static, `0x5000200` |

The 32-bit engine is `ELF 32-bit LSB executable, ARM, EABI5 version 1 (SYSV), statically
linked, for Android 29, built by NDK r27c (12479018), stripped`, 99,697,096 bytes — the same
NDK and build program as the arm64 one, at
`ARCH=armv7-neon` with the NNUE net embedded. Two consequences, both worth knowing before
reading a bug report:

- **NEON is assumed.** `armv7-neon` is the only 32-bit ARM build upstream publishes; there is no
  baseline-armv7 asset to fall back to. A 32-bit ARM device without NEON would die on the first
  NEON instruction, and nothing in the patch can detect or prevent that. NEON is optional in
  ARMv7-A, but every SoC that ships an Android 9 (API 28, the app's `minSdkVersion`) build has
  it, and the patch has no device to test the exception on.
- **The binary's `.note.android.ident` says API 29, while the app's `minSdkVersion` is 28.**
  Upstream's arm64 engine carries the same note — both were built for Android 29 by NDK r27c —
  and no run-time check reads it: nothing links or gates a statically linked executable on that
  note. An API 28 armeabi-v7a device is still untested here, which is a gap in the arm64 build
  too; see [Verified for armeabi-v7a](#verified-for-armeabi-v7a).

### Why x86_64 has an engine of its own

Upstream publishes Android builds for `arm64-v8a` and `armeabi-v7a` only, and the ARM one does
not run on an x86_64 device. Both dead ends were measured on the API 36
`sdk_gphone64_x86_64` emulator instead of assumed:

- With a four-ABI build, Android sets `primaryCpuAbi=x86_64` and extracts only `lib/x86_64`, so
  an arm64-only engine is not there at all:
  `MorpheChessCom: Stockfish is not in /data/app/…/lib/x86_64: no engine was patched for this
  device's ABI`. The feature then does nothing after its "could not start" toast.
- Installing an arm64-only build so Android picks `arm64-v8a` and the ARM translator makes the
  engine's process die at once: `ndk_translation_program_runner_binfmt_misc_arm64` is the
  command line, the signal is `SIGSEGV` with `fault addr 0x0`. Translated ARM is not a way to
  run Stockfish on x86_64.

So the engine has to be a real x86_64 Android binary.

"x86" in a report usually names the family, not the 32-bit ABI. Windows Subsystem for Android —
including the [WSABuilds](https://github.com/MustardChef/WSABuilds) repacks — is an x86_64 guest
on Intel/AMD PCs (its arm64 image is the Windows-on-ARM one), and the four-ABI APKM carries
`split_config.x86_64.apk`, so a WSA install is `primaryCpuAbi=x86_64` and takes the engine below.
The two ABIs do not substitute for each other: an `x86` app process is 32-bit, Android extracts
its libraries from `lib/x86/`, and an ELF64 binary cannot be run there. A genuine 32-bit `x86`
install (`lib/x86/` only) gets no engine and fails the patch with the ABI list; nothing here
builds for it.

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

- `ARCH=x86-64-sse41-popcnt` is the Android x86_64 ABI's own floor (SSE4.1 + POPCNT), so the
  binary runs on every x86_64 Android device, emulator and Windows Subsystem for Android
  included. The result is `ELF 64-bit … interpreter /system/bin/linker64, for Android 29,
  built by NDK r27c`, needing only `libm.so`, `libdl.so` and `libc.so`, with the NNUE net
  embedded like upstream's.
- `ARCH=x86-64-universal`, which upstream uses for its Linux builds, does not cross-build with
  the NDK: `universal/entry_x86.cpp` asks for `__builtin_cpu_supports("vaes")` and
  `("avxvnni")`, which NDK r27c's clang rejects. A universal (multi-slice) build would pick an
  AVX2 slice on hardware that has one; the ABI floor build is the faster thing to ship.
- The asset lives under this repository's non-semver `chess-engines` release tag, outside the
  release stream the semantic-release job publishes, so a rebuild replaces it there. Bump the
  archive and engine SHA-256 in `Engines.kt` with any rebuild, and publish the new asset before
  the bundle that points at it.
- A release tag created that way becomes GitHub's *Latest* release and takes `releases/latest`
  away from the newest bundle release. Move the flag back afterwards:
  `gh api -X PATCH repos/<owner>/<repo>/releases/<newest bundle release id> -F make_latest=true`.

### Options

- **Engine build**: `Automatic (this device)` is the default. On Android (Morphe Manager on the
  phone), it reads `Build.SUPPORTED_ABIS` and writes only the ABI Android extracts for the app
  (the first device ABI the app carries), so a four-ABI APKM gets one engine. If that extracted
  ABI has no Stockfish build (`x86`), Automatic fails with the ABI and its supported list rather
  than writing an engine Android would never extract. Off-device (Morphe Desktop/CLI) there is no
  target device to read, so Automatic writes every supported ABI the app carries — or the single
  one left by an arm64-only APK or `--striplibs`. `Every native ABI in the app` explicitly does
  the same for a cross-device build; `arm64-v8a`, `armeabi-v7a` or `x86_64` writes only that one.
  Each engine is an ~80 MB download.
- **Downloaded Stockfish archive**: an archive fetched by hand, used instead of the download. It
  is matched by SHA-256, so it serves the ABI whose build it holds; anything else still
  downloads. This is the way in when the patcher itself cannot make HTTPS work.

32-bit `x86` still gets no engine — nothing here builds for it, and the APKM's `split_config.x86.apk`
is the only install type that lands there. A build that carries only `lib/x86` fails the patch with
the supported ABI list in the message, rather than installing a feature that cannot start.

A download failure whose cause chain holds
`InvalidAlgorithmParameterException: the trustAnchors parameter must be non-empty` is the
patcher's own certificate store being empty, not a blocked network — see
[A patcher with an empty certificate store](#a-patcher-with-an-empty-certificate-store). Anything
else keeps the older advice about VPNs, DNS and ad blockers.

### A patcher with an empty certificate store

Morphe Manager on some ROMs patches with a JVM whose trust store holds no anchors, so no HTTPS
connection can be authenticated at all and every download fails with
`InvalidAlgorithmParameterException: the trustAnchors parameter must be non-empty`. It is not the
network — reports come from a Samsung SM-A305F on Android 11, a Pixel 10 Pro XL on Android 17 and
a WSA install — so turning DNS or a VPN off cannot fix it.
[Noam's issue #47](https://github.com/ImNoammm/Noams-Morphe-Patches/issues/47) and
[our #115](https://github.com/hyzor/hyzor-morphe-patches/issues/115) are this, and before 1.16.2
the engine could never be fetched on such a device.

`Engines.kt` handles that in three steps:

1. The download as usual, checked against the patcher's own certificates (`Trust.JAVA`: the JVM's
   default TLS, so a normal desktop patcher never leaves this step).
2. When the failure is that one exception, a retry checked against **Android's own certificates**:
   `/apex/com.android.conscrypt/cacerts` (the updatable Conscrypt module, Android 14 and later) and
   `/system/etc/security/cacerts` (the system store, earlier). They are read as files into a
   `KeyStore`, so the ordinary check still runs; a missing folder or a file that isn't a
   certificate is skipped. On a desktop both paths are missing, so the second step can't change
   anything there.
3. Only when neither store can be used — or the server can't be authenticated with Android's
   either, which is what a TLS-terminating proxy looks like — is the check dropped, with a warning
   saying which of the two cases it was. Any other failure of that retry is a network one and goes
   to the ordinary retry in `download()`, which re-runs the checked path with pauses.

Step 3 is sound because the payload is pinned: the archive and the engine inside it are compared
with the SHA-256 in the table, and anything else aborts the patch, so an unauthenticated connection
can only ever deliver the published bytes. The guard was checked by building with a deliberately
wrong engine hash: `Stockfish 19 for x86_64 from the archive does not match its SHA-256
(6c57c1e5… instead of 0000…)`, patch failed.

Both new steps were exercised end to end from the Morphe CLI on this machine (2026-12-09), with the
JVM pointed at an empty key store and a temporary third folder in `ANDROID_CERTIFICATES` standing in
for the Android paths:

- Step 2 with `/etc/ssl/certs` (the distro's roots, 341 certificates — the same shape as Android's
  folder) and no cached engine: `This patcher's Java has no certificates of its own, so Android's
  are used (341 from /etc/ssl/certs)`, then `Stockfish 19 (x86_64) written to
  lib/x86_64/libstockfish.so` — the download was authenticated with that store and both digests
  matched.
- Step 3 with a folder holding one unrelated self-signed certificate: `github.com can't be checked
  with Android's certificates either (SSLHandshakeException: … PKIX path building failed …), so the
  download is retried without a certificate check`, the no-check warning, and the engine was
  written and verified as above.
- With the normal store (no `JAVA_TOOL_OPTIONS`) nothing changed: the first step succeeds and
  neither log line appears.

Noam's 1.6.2 (`ImNoammm/Noams-Morphe-Patches`) added the same second step independently after the
same reports; our first cut shipped only step 3 in `v1.16.2-dev.2`, and this port adds step 2 in
front of it.

Reproduce the environment on a desktop by pointing the JVM at an empty key store:

```bash
keytool -genkeypair -alias dummy -keystore empty-trust.jks -storepass changeit -keypass changeit \
  -dname CN=dummy -keyalg RSA -validity 1
keytool -delete -alias dummy -keystore empty-trust.jks -storepass changeit   # 0 entries
export JAVA_TOOL_OPTIONS="-Djavax.net.ssl.trustStore=$PWD/empty-trust.jks \
  -Djavax.net.ssl.trustStorePassword=changeit -Djavax.net.ssl.trustStoreType=JKS"
```

The exception only fires when that file exists and holds no certificates; a path that does not
exist makes the JVM fall back to `cacerts` silently, which looks like a broken reproduction rather
than a working one.

### What the SHA-256 pin covers

Relaxing the certificate check is only sound because of the pin, and the pin is worth stating
precisely:

- **A MITM cannot substitute the engine.** The archive and the engine inside it are compared with
  the table's digests, so any other bytes abort the patch. A mangled archive is also refused before
  it is unpacked: the reader parses before the digest is known, so it rejects a member over 128 MiB
  or a file name over 4 KiB as malformed — the two places it allocates or writes. Both bounds were
  exercised with hand-built tars (`… declares stockfish/stockfish-android-x86_64 as 524288000
  bytes`, `… declares a 102400-byte file name`), not left as claims.
- What a MITM can still do is block or slow the download, or see it: the archive is public, and a
  failed fetch is a failed patch either way.
- **It does not defend a compromised bundle.** The digests live in the bundle, which is the code
  doing the patching: whoever can rewrite that table can also rewrite the patch and inject into the
  app directly, so the pin adds nothing against a hostile release. The trust root is the bundle
  artifact itself — a GitHub release, with `actions/attest-build-provenance` attesting the `.mpp` in
  CI — and the pin is what ties the separately uploaded `chess-engines` asset to that attested
  bundle: replacing the asset alone fails the comparison.
- A cached engine is re-hashed on every run, so a poisoned copy under the system temp directory is
  re-downloaded rather than used. The same matching applies to an archive handed over with the
  *Downloaded Stockfish archive* option.

Measured 2026-12-06 on the four-ABI APKM: the shipped `1.16.2-dev.1` bundle failed three times
with the reported exception and `Failed: Stockfish analysis`; the same command against this change
logged the warning once per engine and applied the patch, leaving cached engines that hash to the
pinned `ffd8fc20…` (arm64-v8a) and `6c57c1e5…` (x86_64). Without the empty store nothing changes
and no warning is logged.

### Verified on x86_64

2026-12-06, API 36 `sdk_gphone64_x86_64` emulator, Morphe Desktop 2.6.3, bundle
`1.16.1-dev.1`: the four-ABI APKM patched with the default set plus *Stockfish analysis*
(`--striplibs x86_64`) installed as `primaryCpuAbi=x86_64`; **More → Explorer** drew the
patch's eval bar (`+0.3`) and its two engine arrows for e4 and d4, and `ps -A` listed
`libstockfish.so` as the app's child process (298 MB RSS). That run took the engine from the
published asset, with an empty temp cache: the patch fetched
`…/releases/download/chess-engines/stockfish-19-android-x86_64.tar.gz`, and the same URL
fetched by `curl` hashes to the pinned `629d0152…`. The same build with only the Stockfish
patch applied started the engine as well, but drew nothing: the arrows and the bar live behind
**Arrows in games**' board hooks.

Re-checked on 4.10.33, 2026-12-06, API 36 `sdk_gphone64_x86_64`, Morphe Desktop 2.6.3, the
default patch set: the aborted bot game's **Analysis** screen drew the eval bar (`+0.32`) and
two engine lines (`+0.32`, `+0.29`) with their move lists, and `ps -A` listed
`libstockfish.so` as the app's child process (298 MB RSS). The engine came from the pinned
`…/chess-engines/stockfish-19-android-x86_64.tar.gz` asset, written into `lib/x86_64` at
patch time.

Not exercised on x86_64: arrows drawn by hand in a game, the Lichess/Game Review path with the
engine, a signed-in account, and the `Engine build` option's `arm64-v8a` value (the x86_64
value was used for the install above). The 32-bit-only error path was run against a copy of
the merged APK with its 64-bit `lib/` folders removed: both messages (no engine for the app's
ABIs, and the forced `x86_64` mismatch) came out as written.

### Verified for armeabi-v7a

Static verification, 2026-12-06, Morphe CLI 2.6.3, bundle `patches-1.18.0.mpp` built from this
change, four-ABI APKM `4.10.33-googleplay` (versionCode 280151). No 32-bit ARM device was
attached — the two AVDs on this machine (`Pixel_9`, `Television_4K`) are x86_64 — so nothing below
says the engine *runs* on an ARMv7 phone.

- The release asset is the pinned one: `gh api …/releases/tags/sf_19` reports
  `stockfish-android-armv7-neon.tar.gz` at 80,008,700 bytes with digest `47c34963…`, and the
  downloaded file hashes to the same value. Its member `stockfish/stockfish-android-armv7-neon`
  hashes to `993a3e8b…`, the digest in `Engines.kt`, and is the ELF32 ARM binary described above.
  The same round re-checked the arm64 pins, which still hold: archive 80,233,187 bytes and
  `ebb24051…`, engine `ffd8fc20…`, and the same API-29/NDK-r27c note in its `.note.android.ident`.
- The `every` value (`Engine build`'s default at the time, now replaced by `Automatic`) with no
  `--striplibs` wrote all three engines in one run —
  `Stockfish 19 (arm64-v8a|armeabi-v7a|x86_64) written to lib/<abi>/libstockfish.so` — and the three
  `libstockfish.so` entries in the patched APK hash to `ffd8fc20…`, `993a3e8b…` and `6c57c1e5…`.
  Before this change the same command wrote two.
- `--striplibs armeabi-v7a` (the merge drops the other ABI splits, so the patch sees one ABI)
  produced a 233,491,413-byte APK whose `lib/armeabi-v7a/libstockfish.so` hashes to `993a3e8b…`.
- `-O stockfishEngine=armeabi-v7a` on the unstripped four-ABI APKM wrote only `lib/armeabi-v7a`;
  the two other engines were not downloaded or written.

Not exercised: engine start and the UCI handshake on ARMv7, arrows/eval bar from the 32-bit
engine, the NEON-less case (no such build exists upstream, and no device here to try), an
Android 9 (API 28) armeabi-v7a device against the binary's API-29 note, and the "no build for
the app's ABIs" message after the ABI list grew — `--striplibs x86` cannot fake an x86-only
merge, because the merge keeps the `x86_64` split alongside it and the patch then writes the
x86_64 engine.

## Lichess puzzles in the puzzle screen

*Puzzles from Lichess* opens chess.com's `RatedPuzzlesGameActivity` in guest mode. The
extension does **not** rewrite the mode in the navigation extras: since 4.10.33 that value is
mapped straight to `ProblemSource` (ordinal 2 = `RATED_GUEST`, the queue the extension seeds),
so forcing `REGULAR` leaves the screen with no puzzle to show. The mode is only overridden in
the *settings* state (`rated/r$m0`), which is what the rating stats and the in-game filter read.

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

Port-tested on 4.10.33 (guest account, `com.chess` in place): *Puzzles from Lichess* downloads
the offline set, seeds chess.com's guest queue ("cleared chess.com guest puzzles (source=4)",
"storing 5 near 1500"), and opens chess.com's Classic puzzle screen with the Lichess rating
box, its graph axis and a wrong move scored locally (1500 → 1187, −313, coach "That loses a
rook instantly."). The Puzzles tab's big button reads *Puzzles from Lichess* once the hub has
been composed with the extension's state, and the extension's settings page shows
"20,000 puzzles on this phone".

Two oddities from earlier rounds are worth knowing when a session looks broken:

- A puzzle screen opened immediately after a cold start can show chess.com's guest shell (no
  coach, *Unrated*, a *Move* button) for the first second or two before the Classic layout
  and the rating box replace it. Waiting, or leaving and reopening the tab, settles it.
- The big button's label is read when the hub menu is built. If the app was cold-started and
  the tab opened in the same instant, it can still read *Solve Puzzles*; the click is
  intercepted either way, which is how the difference between "the label is stale" and "the
  feature is off" is told apart on a device.

The 4.10.27 record kept for comparison: same flow, a wrong move stayed on the puzzle and
updated the Lichess rating (1183/−317 on 4.10.23, 1217/−283 on 4.10.27), *Next* opened the
following puzzle with the rating box intact, and Back to the hub kept *Puzzles from Lichess*
in place.

## Port notes

4.10.27 → 4.10.33 (versionCode 280120 → 280151) moved a lot of obfuscated names. What changed
and how each anchor was re-resolved:

| Anchor | 4.10.27 | 4.10.33 |
|---|---|---|
| `SessionStore` premium-tier getter | `K()` | `F()` (matched by return type, not the letter) |
| Game Review repository entry | `a(config, side, coach, skills, depth, engine, Z)` | `b(..., Z, Z, Z)`: two more booleans, matched by the parameter types |
| Time-control compose file | `gamesetup/compose/i` | `gamesetup/compose/f` (`i` is now a different composable) |
| Home toolbar state | `shouldShowDiamond` | `shouldShowPaywallIcon` (the diamond became the paywall icon); the flag is found as the boolean before the `gopremium/icon/` parameter |
| Home sale banner parameter | `com/chess/internal/paywall/a$b` | `com/chess/gopremium/banner/a$a` |
| More's "Try Premium" banner | a composable (`com/chess/home/premium/c`) | a More list item printing `TryPremium`, filtered by `Premium.moreItems` with the Membership row |
| Router navigation | `navigate(FragmentActivity, NavigationDirections)` | `f(FragmentActivity, navigationinterface/d)`: both kinds of directions go through one call |
| Board theme / background | `viewlayers/ChessBoardTheme`, `DarkAndLightSquares` | `chessboard/v2/s` and `chessboard/v2/h$a` (both matched by their `toString`, so no code change) |
| Puzzles path background | class in `features/path/ui` with `0xFF2B4E2B` | `features/path/ui/n2` (same scan) |
| Puzzle events | `rated/t$l0` (settings), `t$q0` (stats) | `rated/s$m0`, `rated/s$r0` |
| Stats event | `<init>` 3 params, stats at index 1 | `<init>` 4 params, stats at index 1 |
| Classic puzzle state / graph / point | `l0$a`, `p`, `q` | `n0$a`, `q`, `r` (the models shifted one letter) |
| Puzzles hub state | `home/ui/i0` (13 params, path 4, user 5) | `home/ui/f0` (17 params, path 6, user 7), path `j0`, user `i0` |
| Score containers | `(PuzzlePathResult, Rating, ApiException)` built in the scoring method | `base/e` built with the path result *wrapped* for the path API (`net/v1/path/a$a`), and the result `base/n` is generic, so its second parameter is erased to `Object` |
| Puzzles menu button model | `(icon type, int, Function0)` | `(icon type, int, Function0, Z)`: the extension copies every parameter except the text and the click from a button the app built, instead of constructing a `g` from a fixed shape |
| Game Review permissions (`GameAnalysisPermissions`) | `(Z, Z, Z, Z, QuotaType)` | `(Z, Z, Z, Z, QuotaType, Z, Z)`: `unlimitedGameReview` and `advancedStats` were added after the quota type |

Five lessons that cost time and are worth keeping:

- **A moved class is not a broken feature.** `ChessBoardTheme`, `DarkAndLightSquares`, the
  palette and the path theme are all found by `toString` strings or wide literals, so they
  survived the rename untouched; only the anchors that name a class or a method by letter
  needed re-resolving.
- **`PathPuzzlesGameExtras` decides the data source, not just the layout.** 4.10.33 reads
  `PathPuzzlesMode` from the navigation extras and maps it to `ProblemSource` (ordinal 2 =
  `RATED_GUEST`, i.e. the queue the extension seeds). Forcing `REGULAR` there — which looks
  like the obvious way to get the Classic layout — switches the screen to the path/offline
  source and leaves an empty board. The mode has to stay `GUEST`; the extension keeps the
  score, the rating box and the graph, and the layout follows chess.com's own decision.
- **The scoring body stayed in the scoring method.** A wrong first guess (that 4.10.33 had
  moved it into a suspend lambda) produced a patch that failed with "The puzzle scoring body
  was not found" while `dexdump` showed the `new-instance base/n` two instructions from the
  `"Scoring puzzle "` literal. Read the disassembly before restructuring a lookup.
- **A reflection-built UI model fails silently.** The extension builds the *Solve Puzzles*
  entry by reflection, and the 4.10.33 menu button has one parameter more than 4.10.27's. The
  old three-parameter match found nothing, `buttons()` returned the list unchanged, and the
  entry simply did not appear — no exception, no log line. When a hook builds an app model,
  match on the *roles* (the int that is the text, the `Function0` that is the click), copy the
  rest from an instance the app made, and check the surface on a device.
- **An obfuscated implementation is reached through its own lambda.** `PathProgressRepositoryImpl`'s
  class name has been renamed since 4.10.27 and only its lambdas keep it, so the constant that
  named the class never resolved; the shape scan behind it matched the first `features/path/data/`
  class with three fields, which was a lambda, and the "don't refresh the hub's path" hook
  patched that lambda instead (a different one in each build). Take the `this$0` field of a
  lambda whose name still carries the original class name, and assert the class has the
  methods the hook expects.

### A smali insert can lose its own guard

`if-ne`/`if-eq` are format 22t: four-bit register fields, `v0`–`v15`. A `p` register above
`v15` in the frame cannot be encoded, and the smali assembler's response is a warning plus
*nothing emitted*:

```text
[8,20] The maximum allowed register in this context is list of registers is v15
```

The statements around the dropped guard then run unconditionally. The time-control patch
carried exactly that: `const/16 v11, 120` and `if-ne p2, v11, :min` before
`TimeControls.sliderMin()`, where `p2` resolves to `v49`. Compare the output against the stock
method before trusting a line like this — the patched `gamesetup/compose/f->i` held the dead
`const/16` and the unconditional call, and the guard was gone. Never treat `[8,20]` as noise,
and never write a guard whose skip path would leave the replaced value undefined.

### 4.10.33 → 4.10.36

4.10.33 → 4.10.36 (versionCode 280151 → 280171) rotated the usual obfuscated names again, and
changed three shapes structurally:

| Anchor | 4.10.33 | 4.10.36 |
|---|---|---|
| AMOLED `bgSurface` getter | `a0()J` reading the field | gone: the field is still assigned `bgPrimary`'s token in the constructor but nothing reads it, so it left `ROLES` (the `bgPrimary` getter it aliased is still hooked) |
| Board tile callback | `$5$1.q(c)V` | `$6$1.q(m0$b)V` wrapping the board; the Pieces callback `$5$1.q(m0$b)` has the same erased signature, so the fingerprint also requires the `onBoardSelected` work in the body |
| Home online-now | `List` parameter on `Content` | `home/play/u3` interface parameter: `u3$a` (Loaded) wraps the list, `u3$b` (NotLoaded) is the empty singleton the extension returns when the row is hidden |
| NavigationBarState | `home/ui/g`, `<init>(I,I,List,Z)` | `home/ui/r`, `<init>(I,I,Z,List,Z)`: a boolean field inserted before the tabs list, hook moves to `p4` |
| Puzzles directions | `NavigationDirections$g2(mode)` | `$h2(mode, I)`: `PuzzlesGame(mode, skipTrainFreeview)` with the synthetic mask constructor; the patch accepts the mode as first parameter and the extension builds `(mode, 2)` |
| Puzzle events | `rated/s$m0`, `rated/s$r0` | `rated/r$m0`, `rated/r$r0` (same constructor shapes, stats still at index 1) |
| Path stats | `path/ui/t2` | `path/ui/b3` (same 12-parameter constructor) |
| Classic puzzle state / graph / point | `n0$a`, `q`, `r` | `r0$a`, `u`, `v` |
| Puzzles hub state | `home/ui/f0` (path `j0` at 6, user `i0` at 7) | `home/ui/d0` (path `h0` at 6, user `g0` at 7); slots unchanged |
| Game Review move item | `gamereview/api/d` (`(l, l)`) | `api/c` (`(k, k)`); the fingerprint matches by parameter shape plus an `api/` return and the dummy-move hook derives the item type from the matched method, so the next letter rotation needs no edit |
| Time-control compose file | `gamesetup/compose/f` | `gamesetup/compose/j` (same `i`/`b` shapes) |
| Old board state | `movesinput/y` | `movesinput/z` (field `a` still the position) |
| Solution problem id | read as a `J` field in the scoring method | read through the solution's `()J` getter; the patch resolves the getter to the field it reads |
| GameAnalysisPermissions | 7 parameters | 8 parameters (`proLaunched` added); the extension's shape-based builder needed no change |

Three lessons from this round:

- **An erased signature can be shared by two callbacks.** The board and pieces tiles both take
  `m0$b` in 36, so the old "the only method that takes a board" anchor matched nothing, and a
  parameter-only fix would have matched both. The body is the anchor: only the board callback
  runs `onBoardSelected`.
- **A missing getter can mean a removed property, not a missed hook.** `bgSurface`'s field and
  constructor assignment are still there, but no getter reads the field anywhere in the DEX —
  the property was removed and its readers moved to `bgPrimary`. Forcing the old hook would
  have failed the whole patch.
- **Sealed wrappers replace raw collections.** The online-now list became a `u3` interface and
  the puzzle directions gained a defaulted second field with a mask constructor. In both cases
  the patch anchors on the role (first parameter / parameter type) and the extension builds by
  shape, so the next rotation of the wrapper's letter names does not matter.

### 4.10.36 → 4.10.38

4.10.36 → 4.10.38 (versionCode 280171 → 280180) rotated the obfuscated names again and changed
the Home redesign and the puzzle models:

| Anchor | 4.10.36 | 4.10.38 |
|---|---|---|
| Board tile callback | `ThemeSettingsScreenKt$ThemeSettingsScreen$6$1.q(m0$b)` | `...$6$1.q(n0$b)`; the fingerprint matches the one-parameter `FunctionReferenceImpl` by its `onBoardSelected` body, and the patch takes the `V` one-parameter method |
| Online-now wrapper | `home/play/u3` (`u3$a`/`u3$b`) | `home/play/p2` (`p2$a`/`p2$b`), same sealed shape |
| Home Content sections | 7 sections in `Content` | 8: new `home/play/r2` prints `QuickPlay(...)` and is passed through untouched (not a settings toggle) |
| Puzzles hub state | `home/ui/d0` (17 params, path `h0` at 6, user `g0` at 7) | `home/ui/e0` (19 params, path `h0` at 7, user `i0` at 6) |
| Puzzle settings / stats events | `rated/r$m0`, `rated/r$r0` | `rated/u$m0`, `rated/u$r0` (same constructor shapes) |
| Path stats | `path/ui/b3` (12 params, `I` at index 1) | `path/ui/q3` (12 params, `I` at index 1) |
| Classic puzzle state / graph / point | `rated/ui/r0$a`, `ui/u`, `ui/v` | `rated/ui/m0$a`, `ui/o`, `ui/p`; `ui/u` and `ui/v` still exist but are unrelated lambdas |
| Time-control compose file | `gamesetup/compose/j` | `gamesetup/compose/h` (same `i` 7-param and `b` 4-param shapes) |
| Old board state | `movesinput/z` | `movesinput/y` |
| Game Review history item | `chessboard/history/i`, getter `e()` | `chessboard/history/f`, position in field `a` typed `variants/e` |
| Move converter | `MoveConverterKt.d(variants.d, String, Z)` | `MoveConverterKt.b(variants.e, String, Z)`; the extension finds it by shape |
| Guest user state | `home/ui/a2$b` (stale) | `home/ui/i0$b` (`GuestUser`) |

Three lessons from this round:

- **A class name that still exists can be the wrong class.** `path/ui/b3`, `rated/ui/u` and
  `rated/ui/v` are all still in the DEX in 4.10.38, but as unrelated lambdas; checking only
  `classDefByOrNull` passed the patch and would have hooked the wrong code. Match the
  constructor or method shape first, then take the class the match names.
- **Hardcoded reflection names inside the extension rot with the app's R8 map.** Game Review's
  extension named `history.i` and `MoveConverterKt.d` directly; both vanished in 4.10.38. It
  now reads the position from the history item's field (typed `variants.e`) and finds the
  converter by `(position, String, boolean) -> l`, so the next letter rotation does not break
  local reviews.
- **Re-check the extension's own constants on a version bump, not only the patches.**
  `EMPTY_USER` still named an old `a2$b`; the current guest state is `home/ui/i0$b`.

## Feature groups

The settings screen groups the features as follows (names as shown in *hyzor's Patches*):

- **Board:** Arcade animations, Board colors, Arrows in games.
- **Look:** AMOLED black, Accent color, Home screen, Bottom bar, Unlock all themes.
- **Games:** Time controls under a minute, Stockfish analysis, Lichess Puzzles, Unlock all
  bots, Unlimited Play Coach, Unlock Premium content, Unlimited Game Review.
- **Less clutter:** Limits as toasts, Hide Premium-only content, No ads, No rating prompts.

Two further patches are not feature toggles: **hyzor's Patches settings** adds the screen
itself, and **Clone Chess.com** changes the package name.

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

The shared `spoofCertificateHeaderPatch` sends the stock certificate's SHA-1 in
`X-Android-Cert`, so re-signing alone should not make Firebase refuse the push registration
([why](../architecture.md#signing-and-what-it-breaks)). Here, `extensionHookPatch`, the base of
the settings-backed patches, and *Clone* depend on it; a clone also changes the package name,
which this does not spoof, so a key restricted by package still refuses it. Checked statically
on 4.10.38-googleplay (2026-12-24): the default patch set applies with `--validate` and the
stock SHA-1 is in the patched DEX. Whether this app's API key is restricted, and push delivery
itself, were not tested.

## Verification

2026-12-06, `4.10.33-googleplay` (versionCode 280151), API 36 `sdk_gphone64_x86_64` emulator,
Morphe Desktop 2.6.3, locally built bundle (`1.16.2-dev.2` tree, patcher 2.6.0), the project
signing key (`07c15a63…`).

Build and apply:

- `./gradlew :patches:buildAndroid` — clean, `checkAndroidApi` included.
- `morphe patch --validate --continue-on-error` on the four-ABI APKM: **19 of 19 patches
  applied, 0 failed**. Every fingerprint resolved exactly once, which is what `--validate`
  adds over a normal run.
- `tools/verify_fingerprints.py` on the stock APKM: the 12 named anchors in `TARGETS` resolve
  (the app was added to `MARKERS`/`TARGETS` with this port; the `custom`-predicate
  fingerprints are still only covered by a `--validate` apply).
- Output signer: `CN=Morphe`, SHA-256 `07c15a6321fd80eafe963933d590453d83ef28f64a7cb9cde65c421831ecc21a`.

On the device, as a guest (`com.chess`, clean install at the end of the round):

- Cold start without a fatal exception; **Play as Guest** reaches Home with the bottom bar
  Home · Puzzles · Learn · Watch · More.
- **More** shows the **hyzor's Patches** row at the top, and no Membership row and no
  *Try Premium* banner (the two things *Hide Premium-only content* filters out of the More
  list). The settings screen lists every applied feature.
- **AMOLED black** is on out of the box: the More screen and the dialogs are pure black.
- **Puzzles → Puzzles from Lichess**: the settings page reports 20,000 puzzles on the phone;
  the big button opens chess.com's Classic puzzle screen with the Lichess rating box (1500),
  its graph axis (1540/1500/1460), the coach and Hint/Back/Forward; a wrong move is scored
  locally (1500 → 1187, −313) with chess.com's own "Incorrect" commentary; the log carries
  `MorpheChessCom: Lichess puzzles: cleared chess.com guest puzzles (source=4)` and
  `storing 5 near 1500`, and no extension error.
- **Arrows in games**: a bot game (`BotGameActivityV2`) shows the **Arrows / Clear** chip over
  the board.
- **Stockfish analysis**: the aborted bot game's **Analysis** screen drew `+0.32` on the bar
  and two engine lines, with `libstockfish.so` running as the app's child process.
- The rest of the default set applied and the screens it touches opened without a crash:
  Board colors, Accent color, Arcade animations, Customize Home screen, Customize bottom bar,
  Limits as toasts, No ads, No rating prompts, Time controls under a minute, Unlimited Game
  Review, Unlimited Play Coach, Unlock Premium content, Unlock all bots.

Signed in (the operator's account on the same emulator), which is where the Puzzles hub looks
different from the guest one:

- The hub shows both entries: **Solve Puzzles** (the menu button the extension adds, with
  chess.com's own puzzle icon) above **Puzzles from Lichess** (the big button). Tapping
  *Solve Puzzles* opens chess.com's rated puzzle screen — coach commentary, the account's
  puzzle rating and the puzzle's rating (2,224 / 1,318), no Lichess seeding in the log.
  Tapping *Puzzles from Lichess* still starts a Lichess session (`cleared chess.com guest
  puzzles (source=4)`, `storing 5 near 1306`, rating box at the Lichess rating).
- The first round of this port shipped with the *Solve Puzzles* entry **missing**, for guests
  and signed-in accounts alike: the menu's button model changed from `(icon, int, Function0)`
  to `(icon, int, Function0, Z)` in 4.10.33, the extension built the entry from a
  three-parameter constructor, and it silently returned no button. `button()` now copies every
  parameter except the text and the click from a button the app itself built, so a shape
  change in that model no longer drops the entry.

Static-only in this round:

- **Time controls under a minute**: the guest game-setup flow does not expose the custom
  slider, so the hooks were verified in the patched DEX instead (`minutesForPosition` at the
  `Math.max` it replaces, `sliderMin` in place of the slider's minimum constant,
  `sliderLabel` + `sliderPosition` in the minutes row, `compactLabel`). The floor is the
  extension's minimum, applied to every build of the stepper: the method is the minutes
  control, and an earlier revision's `if-ne p2, v11` guard never assembled at all — see
  [A smali insert can lose its own guard](#a-smali-insert-can-lose-its-own-guard).
- **Unlimited Game Review**: the chooser and the permission hooks are in the DEX; no finished
  game is available on a guest account to open a review with.
- **Unlock Premium content / Unlock all bots / No ads**: client-side gates are patched, and
  the corresponding rows/bots render, but the effects that need a signed-in account or an ad
  slot (sale banner, Upgrade row, member-only bot list, interstitial) were not exercised.
- **Arcade animations** needs a move in a live game; the board hooks are in the DEX
  (`ChessBoardView`, `PieceView`, the two painters) and the bot game at least renders.

Not exercised at all: the clone build (`com.chess.hyzor`) on 4.10.33, Lichess Game Review with a
Lichess account, and the signed-in sides of *Hide Premium-only content* and *No ads* — the
signed-in account that was tested is the operator's, and its tier (so whether a sale banner,
an Upgrade row or an ad slot would have shown unpatched) was not established.

### Review round

Rebuilt and re-applied after a review of the port; same emulator, same signed-in account, the
project signing key.

- `./gradlew :patches:buildAndroid` clean, `checkAndroidApi` included. `morphe patch
  --validate` on the same APKM: **19 of 19 applied, 0 failed**, `Changed 75 of 91400 classes
  to mutable`, and the `[8,20]` line is gone — the guard that produced it is gone with it.
- **The path refresh is now actually suppressed.** `PATH_REPOSITORY` named a class that is not
  in the DEX on either target, so the shape scan behind it hooked a suspend lambda instead (a
  different one per build, see the port-note lesson). The repository is now reached through
  its own lambda's `this$0`, and the output DEX shows `onPuzzleScreen` at offset 0 of `d()`
  and `g()` in `com/chess/features/path/data/f` — the two no-argument suspend refreshes.
- On the device: cold start, hub with **Solve Puzzles** and **Puzzles from Lichess**, a
  Lichess session that seeds (`storing 5 near 1306`), a wrong move scored locally (1306 →
  1177, coach **Incorrect**, `storing 1 near 1177`), Back to the hub with the level map and
  the 2,224 rating unchanged. No fatal exception.
- `tools/verify_fingerprints.py` compares the return type now as well as the parameters; it
  passes on the stock APK of every app the bundle supports, and fails on the Chess.com
  `SessionStore.F` anchor when the expected return type is wrong.

Not re-exercised this round: everything the first round lists as static-only, and the
signed-in *Solve Puzzles* and Stockfish paths.

### Branding round: hyzor's Patches

2026-12-06, same emulator (API 36 `sdk_gphone64_x86_64`), Morphe Desktop 2.6.3, project
signing key (`07c15a63…`), bundle built from this tree (`patches-1.16.2-dev.3.mpp`).

The in-app name went from *Noam's Patches* to **hyzor's Patches**; nothing else about the set
changed. Renamed with it: the patch name **hyzor's Patches settings**, the `MoreMenuItemKey`
enum constant (`HYZOR_PATCHES`), that key's label string (`hyzor_patches`), the clone package
suffix (`com.chess.hyzor`) and the Local-Stockfish review worker's thread name
(`hyzor-stockfish-review`). Kept on purpose: the `morphe_chesscom` SharedPreferences file, so
existing toggles survive the update; the puzzle-download URL, which is the upstream project's
release asset; and the upstream attribution in the file headers, `NOTICE` and README credits.

- `./gradlew :patches:buildAndroid` clean, `checkAndroidApi` included. `morphe patch
  --validate` on the four-ABI APKM with the default set: **19 of 19 applied, 0 failed**,
  `Changed 75 of 91400 classes to mutable`. A second run adding `-e "Clone Chess.com"`:
  **20 of 20**.
- `adb install -r` over the previous build (same key, app data kept). **More** shows the
  **hyzor's Patches** row at the top (`screenshots/33-branding-more.png`), and it opens the
  settings screen titled **hyzor's Patches** (`screenshots/34-branding-settings.png`) with the
  same four groups and every applied feature listed.
- Emitted DEX (`classes10.dex` of the patched APK): the row title, the welcome copy
  ("hyzor's Patches is ready. Everything it adds is in More → hyzor's Patches, …") and both
  "More → hyzor's Patches" captions carry the new name. The only `Noam` literals left in the
  APK are the upstream Lichess-puzzle release URL and chess.com's own
  `bots_avatars/Noam-….png` bot asset.
- Clone: the built manifest is `package="com.chess.hyzor"`, with the app's permissions
  (`com.chess.hyzor.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`), providers
  (`com.chess.hyzor.fileprovider`, `…firebaseinitprovider`, `…IntercomFileProvider`) and
  authorities renamed the same way.

Not exercised this round: the welcome screens on the device — this install had already been
through them, and resetting `welcome_shown` needs a fresh install or `pm clear` — so that copy
is verified in the emitted DEX only; and the clone at runtime, because `adb install` of it
returned `INSTALL_FAILED_INSUFFICIENT_STORAGE` with 1.4 GB free on `/data`, and making room
means uninstalling the installed build or wiping its data. Static only.

`patches-list.json` and `PATCHES.md` still carry the old name in the tree: they are generated
from the bundle by the release CI, which regenerates both on the next release.

### Board colors: one switch

2026-12-06, same emulator (API 36 `sdk_gphone64_x86_64`), Morphe CLI 2.6.3, project signing
key (`07c15a63…`), bundle built from this tree, applied with `--exclusive -e "Board colors"
--validate` on the same four-ABI APKM (the settings patch comes along as a dependency).

The feature page lost its **Use the app's board theme** switch. `BoardColors.appTheme()` and
`setAppTheme()` are gone with it, the page's preview and presets are always drawn, and the
hooks read `enabled()` alone — so the patch-level toggle is the one place that decides between
these colours and chess.com's own board.

- Build clean, `checkAndroidApi` included; `--validate` resolved every fingerprint once,
  `Changed 9 of 91398 classes to mutable` (the theme activity and the tile callback on top of
  the seven the patch already touched).
- Emitted DEX: instruction 0 of `ThemeSettingsActivity.onCreate` is
  `invoke-static … BoardColors.noticeStockThemes()`, ahead of the app's own `setContent`; in
  `ThemeSettingsScreenKt$ThemeSettingsScreen$5$1.q` the guard is
  `blockStockBoardSelection(p1)`, `move-result v0`, `if-eqz v0` to the untouched body,
  `return-void`.
- On the device, feature **on**: the page shows the preview, the 20 presets and the custom
  rows, no switch, and the caption ends "…turning Board colors off on the main page brings
  them back". `More → Theme → Board` draws the patch's colours in its big preview while the
  list still shows *Walnut* selected; the screen toasts "These boards are disabled. Turn Board
  colors off in hyzor's Patches." when it opens and again on a board tap, and **the tap changes
  nothing** — *Walnut* stays selected, checked in the UI dump (`text=Walnut` above the grid)
  and on the screen.
- Feature **off** (switch on the settings list): the same tap now selects — the label above the
  grid went *Walnut → Green* and the big preview went to the green board; the feature page says
  it is off and keeps the colours for when it is switched back on.
- `screenshots/02-board-colors-page.png`, `03-…-caption.png`, `17-theme-disabled-toast.png`,
  `18-tile-tap-blocked.png`, `19-tile-works-when-off.png`, `08-theme-off.png`,
  `11-page-on-caption.png`, `12-page-off-caption.png`.

Not exercised: a game board with the feature switched off after being on (the theme screen's
own preview was the check, and it is the same two hooks that draw the board), and the *Theme*
tab, whose presets still set a board underneath our colours — only the Board tab's tiles are
blocked.

### Game Review: the local review completes (issue #115)

2026-12-07, same emulator (API 36 `sdk_gphone64_x86_64`), Morphe CLI 2.6.3, project signing
key (`07c15a63…`), bundle built from this tree (patcher 2.6.0), applied with `--validate`
(19 of 19, 0 failed) and `--striplibs=x86_64`, because the four-ABI APK with four Stockfish
engines (439 MB) no longer fitted the emulator's free space.

The follow-up on issue #115 reproduces on this emulator: a finished game, Game Review →
**Local Stockfish**, the progress bar runs to the end and the coach bubble says *Sorry. I was
not able to review your game. Try again.* The engine is not the problem — `LocalAnalysisFlow`
logs `Review ready in 31 s`. Two reflective constructors in the extension still carried older
builds' shapes, so building the review model threw and the flow emitted its Failure state,
which is the bubble:

- `AnalyzedGameData$ReportCard$Report` is `(Integer effectiveElo, Integer gameRatingV2,
  Glyphs, List categories)`: `gameRatingV2` sits between the rating and the glyphs (the
  `toString` names them). The port asked for `(Integer, Glyphs, List)` and logged
  `NoSuchMethodException … Report.<init> [Integer, Glyphs, List]`. That lookup was already
  stale on 4.10.27 — that APK's class is four-parameter too, with `gameRatingV2` present; the
  three-parameter shape is 4.10.23's. Only the permissions lookup is new-stale in 4.10.33.
- `GameAnalysisPermissions` is `(Z, Z, Z, Z, QuotaType, Z, Z)` — `canCreate`,
  `canViewCoachCommentary`, `canMoveFeedback`, `canMoveStrength`, `quotaType`,
  `unlimitedGameReview`, `advancedStats` — where the port used the five-parameter 4.10.27
  shape. It was already failing earlier in the flow: `GameReviewExtension:
  getFullGameAnalysisPermissions failed`, so the permission hook returned null and the review
  request fell back to the server's object (`canCreate=true`, the rest false).

The local review had only ever been checked statically before this round (the 2026-12-06
record says a finished game was not available on the guest account), which is why two stale
constructors survived — one from the 4.10.27 update, one from 4.10.33.

Both now resolve by shape. `Report` is found by its `(Glyphs, List)` tail and any rating
`Integer`s before it are filled (0 for `effectiveElo`, which hides chess.com's Game Rating
row; null for `gameRatingV2`, the app's own default). The permissions are found as "booleans
plus one `QuotaType`" in `GameReviewExtension.fullPermissions()`, which the review flow and
the hook now share. The tally lookup takes the shortest all-int constructor, so 4.10.33's
13-int default-arguments copy cannot be picked instead of the real 12-int one.

On the device, signed in, saved reviews deleted first so the analysis runs fresh:

- Game Review → **Local Stockfish**, Standard: `Review ready in 36 s`, then the summary —
  "Philidor Defense", the two accuracies (86.0 / 78.0), centipawn loss, the tally table and
  the eval graph (`screenshots/issue115-04.png`).
- **Start Review** walks the game: `e4 is a book move` (+0.23), `c5 is an inaccuracy` with
  the ?! glyph and the eval bar, and **Best** shows the suggested move (blue arrow) with the
  best-move star (`05`–`07`). No exception in `logcat`, and no
  `getFullGameAnalysisPermissions failed`.

Not exercised this round: **Review on chess.com** and the Lichess reviewers (the chooser
remembers the pick and the settings page has no switch back), Deep/Maximum depth, and the
clone build.

### Game Review: a game with no endgame phase (issue #144)

2026-12-12, same emulator (API 36 `sdk_gphone64_x86_64`), Morphe Desktop 2.6.3, project
signing key (`07c15a63…`), bundle built from this tree. Reproduced first on the build
installed that day: Game Review → **Local Stockfish** runs the analysis (`Review ready in
21 s`), then the coach bubble says *Sorry. I was not able to review your game. Try again.*
(`screenshots/issue144-01-failure.png`). The engine is fine — the throw is after it, building
the report card:

```text
LocalAnalysisFlow: Local stockfish analysis failed
java.lang.NullPointerException: Attempt to invoke virtual method 'float java.lang.Float.floatValue()'
    at …LocalAnalysisFlow.runCollect(LocalAnalysisFlow.java:493)
```

`ReviewData.whitePhases`/`blackPhases` are `Float[]` with null where Lichess has no accuracy
for a phase (`LichessMath.phaseAccuracies`: no middlegame division → every phase null; no
endgame → the endgame phase null). `phaseGlyph(Float)` already maps null to a null glyph,
and the `Glyphs` fields are nullable, but `reportEntry` took primitive `float` parameters —
the Dec 7 round's refactor put the null check one unboxing too late. A game that reaches the
endgame has all three phases and never sees it, which is why the Dec 7 Philidor game (and
long arm64 games) passed while shorter ones fail. The parameters are `Float` again. The
saved review is written before the report card is built, so an affected game kept failing
identically on every retry, saved numbers and all.

Verified with the fix (fresh bundle, `--validate` + `--striplibs x86_64` on the four-ABI
APKM, 19 of 19 applied, `Stockfish 19 (x86_64) written to lib/x86_64/libstockfish.so`,
installed over the failing build with data kept):

- A pasted six-ply game (`1. e4 e5 2. Nf3 Nc6 3. Bb5 a6 1-0`, no middlegame division, every
  phase null): **Local Stockfish** finishes (`Review ready in 5 s`) and the summary shows
  "Ruy Lopez: Morphy Defense", 100.0 / 100.0, the tally table and **Start Review**
  (`screenshots/issue144-02-short-game-summary.png`). No failure line in `logcat`.
- The Dec 7 Philidor game reopens from its saved review unchanged (86.0 / 78.0,
  `screenshots/issue144-03-long-game-summary.png`).

Not exercised: the Lichess reviewers (untouched by this change), a fresh analysis on a
physical arm64 device (the code path is ABI-independent; the fixed build was only installed
on the emulator), and **Start Review** on the six-ply game beyond reaching its summary
screen — the walkthrough taps overshot into the New Game menu, and the walkthrough reads
per-move judgements rather than the phase glyphs this fix touches.

### 4.10.36 round

2026-12-12, `4.10.36-googleplay` (versionCode 280171), API 36 `sdk_gphone64_x86_64` emulator,
Morphe Desktop 2.6.3, locally built bundle (JDK 21, `checkAndroidApi` included), the project
signing key (`07c15a63…`).

Build and apply:

- `./gradlew :patches:buildAndroid` — clean.
- `morphe patch --validate` on the four-ABI APKM (default set, Stockfish `x86_64` engine
  option, `--striplibs x86_64`): **19 of 19 applied, 0 failed**, `Changed 78 of 92785 classes
  to mutable`, no `[8,20]` register line. Output signer verified with `apksigner`.
- `tools/verify_fingerprints.py` on the stock APKM: all 13 named anchors resolve.
- Stockfish `every` (no engine option, no strip): all three engines written, hashing to the
  pinned `ffd8fc20…` (arm64-v8a), `993a3e8b…` (armeabi-v7a) and `6c57c1e5…` (x86_64).
- Clone (`-e "Clone Chess.com"` alone): manifest is `package="com.chess.hyzor"` with its
  permissions and provider authorities renamed (static check; not installed this round).

On the device, first as an in-place update over the signed-in 4.10.33 build (data kept), then
on a clean guest install:

- Cold start without a fatal exception; **More** shows the **hyzor's Patches** row and no
  Membership row or *Try Premium* banner; the settings screen lists every applied feature.
  AMOLED black applies (pure black screens) and the saved purple accent recolours the app.
- **Puzzles → Puzzles from Lichess** (signed-in and guest hubs both show *Solve Puzzles* above
  it): seeds the guest queue (`cleared chess.com guest puzzles (source=4)`, `storing 5 near
  1177`), opens the Classic screen with the Lichess rating box and graph, and a wrong move is
  scored locally (1177 → 1090, coach **Incorrect**). Tapping *Solve Puzzles* instead opens
  chess.com's own rated screen with no Lichess seeding.
- **Arrows in games**: a bot game shows the **Arrows / Clear** chip, and dragging draws an
  arrow on the v2 board.
- **Stockfish analysis**: the resigned bot game's **Analysis** screen drew the engine lines
  (`+0.30`, `+0.22`) with `libstockfish.so` running as the app's child process.
- **Unlimited Game Review**: the chooser offers Local Stockfish; a two-ply bot game
  (`1. e4 c5`) reviews in 3 s ("Sicilian Defense", 100.0 / 98.0) and **Start Review** walks
  both moves (`e4 is a book move` +0.29, `c5 is a book move` +0.37) with no failure line.
- **Board colors**: with the feature on, the theme screen's big preview draws the custom
  squares, a stock tile tap toasts *"These boards are disabled…"* and changes nothing; with
  it off, the same tap selects (Bases → Green).
- **Customize Home screen**: hiding *Friends* and *Online now* and restarting removes both
  sections with no crash (the `u3` empty state returns instead of a list).
- Fresh-install onboarding re-recorded for this target (see
  [First-run onboarding](#first-run-onboarding)): the notifications dialog now arrives on the
  first Home after the welcome cards, not at the guest tap.

Static-only in this round: **Time controls under a minute** (hooks applied under `--validate`;
the guest game-setup flow does not expose the custom slider), **Arcade animations** (classic
board hooks applied; the bot game uses the v2 board, which Arcade does not cover), and the
clone build at runtime.

Not exercised: the Lichess reviewers (need a Lichess login), a signed-in *Solve Puzzles*
session beyond its hub entry, and engine start on a physical ARM device.

### 4.10.38 round

2026-12-23, `4.10.38-googleplay` (versionCode 280180), physical Pixel 9 `tokay` (Android 17,
API 37, arm64-v8a), Morphe Desktop 2.8.0 CLI, locally built bundle `1.23.1-dev.1` (JDK 21,
patcher 2.9.0, `checkAndroidApi` included), project signing key (`07c15a63…`).

Build and apply:

- `./gradlew :patches:buildAndroid` — clean.
- `morphe patch --validate` on the four-ABI APKM (default 19-patch set): **19 of 19 applied,
  0 failed**; `Changed 77 of 91867 classes to mutable`; `tools/verify_fingerprints.py`: all
  named anchors resolve; `apksigner` signer `CN=Morphe`, SHA-256
  `07c15a6321fd80eafe963933d590453d83ef28f64a7cb9cde65c421831ecc21a`.
- The phone had `4.10.27-googleplay` installed with the same package signature (`9b8fd0ff` in
  `dumpsys`); it was uninstalled (operator approved, data lost) and the patched 4.10.38 build
  installed fresh.

On the phone as a guest:

- Cold start without a fatal exception; walked the fresh-install onboarding re-recorded above
  and landed on Home with Home · Puzzles · Learn · Watch · More.
- **More** shows the **hyzor's Patches** row at the top and no Membership row or *Try Premium*
  banner; **hyzor's Patches** lists the applied features; AMOLED black applies.
- **Puzzles → Puzzles from Lichess**: hub shows **Solve Puzzles** above **Puzzles from
  Lichess**; tapping it logs `Lichess puzzles: cleared chess.com guest puzzles (source=4)` and
  `storing 5 near 1500`, and opens the classic puzzle screen with the 1500 rating box, graph
  axis 1540/1500/1460 and a Black-to-move puzzle.
- **Stockfish analysis**: **More → Analysis → New Analysis** drew the eval bar (`+0.32`) and
  two engine lines (`+0.32`, `+0.29`) with `libstockfish.so` running as the app's child process
  (pid 7163, ~568 MB RSS). This is the first round to exercise the arm64-v8a engine on a
  physical ARM phone; earlier rounds only ran x86_64 on the emulator.
- **Arrows in games**: bot game vs Grook shows the **Arrows / Clear** chip; tapping **Arrows**
  and dragging e2 → e4 drew an arrow (7,106 pixels changed in the board region, bounding box
  x 572–642, y 1374–1595), no fatal exception.
- **Customize Home screen / bottom bar**: Home renders through the hooked 4.10.38 `Content`
  constructor (new QuickPlay section passed through) and the existing bar; the settings screen
  opens without error.

Static-only this round: **Time controls under a minute** (guest game-setup flow exposes no
custom slider), **Board colors** (hook applied; tile behavior not tapped), **Unlimited Game
Review**, **Arcade animations**, **Unlock Premium content**, **Unlock all bots**, **No ads**,
**Hide Premium-only content** beyond the More row check, and **Clone Chess.com** (not built or
installed as a clone this round). The Game Review extension reflection changes were built and
patched but no finished game was opened on the phone.

Not exercised: a signed-in account, Lichess account/online review, local or saved Game Review
on a completed game, the custom time slider, and the clone install at runtime.

### Theme unlock round

2026-12-23, `4.10.38-googleplay` (versionCode 280180), physical Pixel 9 `tokay` (Android 17,
API 37, arm64-v8a), Morphe Desktop 2.8.0 CLI, locally built bundle `1.23.1-dev.1` (JDK 21,
patcher 2.9.0, `checkAndroidApi` included), project signing key (`07c15a63…`).

- `./gradlew clean :patches:buildAndroid` — clean.
- `morphe patch --validate` on the four-ABI APKM with the default set: **20 of 20 applied,
  0 failed**; `Changed 78 of 91869 classes to mutable`.
- Installed over the signed-in 4.10.38 build with data kept. **hyzor's Patches → Look** lists
  **Unlock all themes** (with the restart hint and switch). On the phone, signed in:
  - **More → Theme → Pieces**: the REWARDS pieces that showed **Locked** (Omega, Solve 100
    Daily Puzzles) are unlocked; tapping **Omega** selects it and the footer no longer shows
    the lock state.
  - **Theme → Board** (with Board colors off): tapping **Omega** (Solve 50 Daily Puzzles)
    selects it; footer/unlocked state and local selection work without a fatal exception.
  - **Theme → Sounds**: **Stone Capture** is unlocked and selectable; its sound preview row is
    available.
  - After force-stopping and relaunching, the selected Omega pieces are still the selection
    (local prefs persisted); `logcat` shows the expected backend rejection
    `TwirpApiException: code=invalid_argument, msg=ThemePieceSet/ThemeBoardStyle/ThemeSoundSet
    is not available` logged as `THEMES: Failed to sync theme to backend`, with no UI error
    or crash. The server profile still rejects the locked element.
- Not exercised: the feature switch turned off after a restart (code passes the original flag
  through), locked backgrounds (filtered out by the query and not part of this patch), and
  runtime-syncing a locked theme to another device (server-side limit).

### Patching-memory round

2026-12-23, `4.10.38-googleplay` (versionCode 280180), four-ABI APKM, JDK 21, patcher 2.9.0,
Morphe CLI 2.8.0, `checkAndroidApi` included.

- `./gradlew :patches:buildAndroid` — clean.
- `morphe patch --validate` on the default set minus Stockfish: **19 of 19 applied, 0 failed**;
  `Changed 77 of 91869 classes to mutable`; the patched DEX, `resources.arsc` and manifest
  are byte-identical to the bundle built before the scan changes.
- `morphe patch --validate --exclusive -e "Stockfish analysis"` with
  `stockfishEngine=armeabi-v7a` and the local archive: applied, engine written, 8 classes
  mutable.
- Automatic `Engine build` with a stub `android.os.Build.SUPPORTED_ABIS = [armeabi-v7a,
  arm64-v8a]` on the boot class path and the same archive: logged
  `automatic -> armeabi-v7a (device ABIs: armeabi-v7a, arm64-v8a)` and wrote only
  `lib/armeabi-v7a/libstockfish.so`. With `SUPPORTED_ABIS = [arm64-v8a, armeabi-v7a]` and an
  APKM stripped to the 32-bit ABI it still picked `armeabi-v7a`; with `SUPPORTED_ABIS = [x86,
  armeabi-v7a]` it failed naming `x86` as the ABI Android extracts and the engines built.
  Not exercised on a physical phone with Morphe Manager this round (no device attached).
- `tools/verify_fingerprints.py` on the stock APKM: all named anchors resolve.
- JFR (768 MB heap): sampled allocations 4.16 GB → 3.07 GB; bundle-attributed allocations
  ~1.4 GB → ~65 MB; patch wall time at 512 MB heap 14.2 s → 11.1 s (GC churn, not a benchmark).
  The 256 MB claim from the older note is disproved on this patcher/CLI: 256–416 MB fail in the
  merge or table load, 448–512 MB is borderline, 768 MB is reliable.
