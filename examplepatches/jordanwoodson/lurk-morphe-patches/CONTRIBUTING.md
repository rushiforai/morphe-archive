# Contributing to Lurk

Thanks for helping. Lurk is a small project, so the most useful contributions are clear bug
reports, tested patches for the supported app versions, and notes on how an app works
internally. This page says how to do each so it lands quickly.

## Reporting a bug

Not sure it's a bug? Ask in [Discussions](https://github.com/jordanwoodson/lurk-morphe-patches/discussions) first.
Open a [bug report](https://github.com/jordanwoodson/lurk-morphe-patches/issues/new?template=bug_report.yml).
It asks for what a fix needs:

- The app and its version, the Lurk version (the release tag) and the Morphe Manager or
  Morphe Desktop version.
- Which patches were selected, and whether the Lurk setting for the feature was on.
- Your Android version and device.
- Steps that reproduce it, and the output of `adb logcat -s lurk AndroidRuntime` if the app
  crashes or a patch seems inactive. Lurk logs under the `lurk` tag.

Before filing, check the app's notes in [docs/](docs/README.md): several things that look like
bugs are documented limits, such as ads that Twitch stitches into the stream on the server.
Problems with Manager itself (downloads, patching that fails before Lurk's patches run,
installs) belong to the [Morphe project](https://github.com/MorpheApp/morphe-manager/issues).

## Requesting a feature or an app

Open a [feature request](https://github.com/jordanwoodson/lurk-morphe-patches/issues/new?template=feature_request.yml).
Say what the feature should do, where in the app it lives, and why it matters. Patches run
on the phone only: anything that needs a server, an account on another service, or a change
Twitch, Kick or Rumble makes on their side is out of reach.

A new app needs an APKMirror, Google Play or Uptodown listing and someone willing to keep
its patches working across versions. Ask first; adding an app is a bigger job than it looks.

## Working on the code

[docs/development.md](docs/development.md) covers setup, the layout, the `bin/` commands,
the test probes and how releases work. Read it first, then:

1. **Say what you're doing.** Comment on an issue (or open one) before starting on a patch,
   so two people don't build the same thing.
2. **Branch from `dev` and target `dev`** in your pull request. `main` only receives merges
   from `dev`.
3. **Keep a pull request to one feature or fix.** A patch, its fingerprints, its setting, its
   test and its doc entry belong together; unrelated changes go in another PR.

### Rules

- **APKs come from APKMirror, Google Play or Uptodown only.** No other mirrors, not even to
  look. Never commit an APK, decompiled code or a patched build; `apks/` and `tools/` are
  ignored and everything regenerable lives outside the repo (`$MORPHE_WORK`, default
  `~/build/lurk-morphe-patches/`).
- **Original work.** Write patches from your own analysis of the app. Don't copy or port code
  or fingerprints from other Twitch, Kick or Rumble patch bundles. Morphe's own repos
  (`bin/refs`) are fine as API reference, and saying where an idea came from is fine, as
  `docs/rumble.md` does.
- **Fingerprint on what survives obfuscation:** strings, method signatures, access flags and
  instruction patterns. Never on obfuscated class or method names. A fingerprint must match
  exactly once; throw a `PatchException` with a clear message when it doesn't, so a new app
  version fails to patch instead of patching wrong. Give fingerprint strings whole, not a prefix:
  Morphe Patcher 2.0 compares them exactly (`tests/verify_fingerprint_strings.py` checks).
- **Every behavior patch gets a Lurk setting**, registered only when that patch is included.
  With the setting off, the app must behave exactly as unpatched. Say "applies after a
  restart" when the value is only read at startup. Changes that can only be made while
  patching (the icon, the app name, a clone, removed permissions) have no setting, and their
  description says so. The one exception is *Lurk icon*: it adds a second launcher entry with the
  app's own icon, and its App icon choice switches between the two (not on a root mount install,
  which keeps the original manifest).
- **Defaults: selected, switched off.** A new patch is selected in Manager by default and its
  switch starts off, so a freshly patched app behaves like the stock one until you turn
  things on. The description ends with "Starts off. Turn it on in Lurk settings > <Section>."
  Switches start on only for lockout protection (Block update prompts), privacy that stays on
  the phone (Don't save searches), nags (rating prompts) and restoring behavior users expect
  (resuming videos when signed out). A patch with the same name in another app takes the same
  defaults.

  Not every existing patch follows this. They keep the defaults they shipped with, because a
  changed default changes the app for everyone who already uses the patch; follow the rule for a
  new patch and don't copy these:
  - Twitch's older patches that hide things are not selected by default, and their switch is on
    once the patch is included: *Hide Clips*, *Hide chat highlights*, *Hide Home sections* (its
    Stories and Recommended switches; the others start off), *Hide subscription upsells*, *Hide
    Bits tipping*, *Hide player buttons* (not Cast) and *Show video stats*. Kick's and Rumble's
    patches of those names are selected with the switch off. Twitch's *Hide mature content
    warning* is not selected either, and its switch starts off.
  - *Chat keywords* and *Chat timestamps* start on in Twitch and Rumble and off in Kick. *Disable
    autoplay* starts on in Twitch and Kick and off in Rumble. *Default video quality* is not
    selected by default in Twitch and Kick and is selected in Rumble, where it starts at Rumble's
    own default.
  - Other switches start on today as well: *Disable analytics*, *Block cookie notice*, *Clean
    share links*, *Refresh stream* and *Show deleted messages* in every app that has them,
    Twitch's ad patches (not *Playlist proxy*) and Rumble's *Block ads*, Twitch's fixes, *Watch
    without signing in*, *VOD chapters*, *Keep Drops banner*, *Chat
    appearance* and *Use native player*, Kick's *Background audio* and *Lurk in account menu*, and
    Rumble's *Unlock Premium*, *Hide Premium upsells* and *Remote control*.
- **Never rename a settings key.** Users' values are stored under it, and a renamed key resets
  them on the next update without a word. Change the title and summary as you like; the key
  stays.
- **Build injected calls with `invokeStatic()`.** Morphe drops a non-range `invoke-*` whose
  register is above v15 without an error: the patch applies and the call is missing. Use
  `invokeStatic()` (or `invoke()`) from `patches/shared/Registers.kt`, which emits the `/range`
  form when it has to, and guard a hand-written `invoke-static { p0, p1 }` with
  `requireLowRegisters()` or `requireLowParameterRegisters()`. Insert smali with the
  `addInstructions`, `addInstructionsWithLabels` and `replaceInstruction` of
  `patches/shared/Smali.kt`, never Morphe's own: they fail the patch when a line doesn't compile
  (`tests/verify_smali_imports.py` checks the imports). Name a parameter with
  `argumentRegister(i)` rather than a literal `pN`, which means another parameter once R8 makes
  the method static. List each new hook in
  `tests/<app>/expected-hooks.txt` (`Class.method`, one per line, under your patch's setting
  key); `bin/verify-hooks` checks that a patched APK calls every one, and fails on an extension
  method the app calls that the list doesn't have.
- **Give fingerprint strings whole.** Each string in a fingerprint's `strings = listOf(...)` is a
  complete string of the app's dex, never a prefix: Morphe Patcher 2.0 compares them exactly.
  After adding or changing one, run `python3 tests/verify_fingerprint_strings.py --update` (it
  reads the app's stored APK) and commit `tests/<app>/fingerprint-strings.json` with your change:
  the build has no APK and checks your strings against that file.
- **Record what you matched.** The apps' match helpers (`twitchMatch`, `kickMatch`, Rumble's
  `single`) record the method a fingerprint matched as `<app>.match.<fingerprint>`. When a patch
  finds an obfuscated class or method any other way, record
  it with `Locators.record("<app>.<patch>.<what>", ...)` from `patches/shared/Locators.kt`. The
  app's settings patch writes the records into the patched APK as `assets/lurk/locators.json`,
  and probes read names from there instead of hard-coding R8's, so the next app version doesn't
  mean rewriting them.
- **App versions live in `shared/Constants.kt` only.** Code and messages that need the version
  read it from `COMPATIBILITY_<APP>.targets`. `bin/test-host` fails on a literal like `"31.7.0"`
  anywhere else under `patches/src`.
- **Target only versions APKMirror lists as stable.** Manager's download button asks Morphe's
  API for the target version, and the API finds versions through APKMirror: a Google Play release
  APKMirror hasn't posted yet sends people to a beta with the same number or to a web search.
  `bin/manager-link <app> <version>` shows where the link ends; wait until it passes.
- **Describe honestly.** The patch description is what users read in Manager: say what it
  does and what it doesn't. "Blocks the requests for display ads; ads stitched into the
  stream by the server still play" beats "Blocks ads".
- **Kotlin in `patches/`, Java in `extensions/`.** Code that runs inside the app is plain Java
  in `extensions/shared/`; the Kotlin standard library must not end up in the patched APK.
- **Don't edit generated files**: `patches-list.json`, `patches-bundle.json`, `CHANGELOG.md`
  and the patch list in `README.md` are written by the release workflow. Don't create tags
  or releases by hand.

### Testing

Patch the supported version and try it on a device or the workspace emulator, with the
setting on and off:

```sh
bin/emu start                                  # boots in seconds from its last state
bin/patch twitch --install=emulator-5580
bin/ui launch twitch && bin/ui tree            # the screen as text; bin/ui tap "…", bin/ui wait "…"
bin/ui lurk twitch                             # the Lurk settings screen
bin/ui log --dump                              # logcat, tag lurk
```

`bin/emu save NAME` keeps a prepared state (signed in, on a channel) that `bin/emu start NAME`
boots into; see [docs/development.md](docs/development.md#testing).

Where something is worth pinning, add a check under `tests/<app>/`: the Python scripts
inspect patched output, the Java and Kotlin probes run real app methods on the emulator
through `bin/test-<app>*`. Say in the PR what you ran and what you couldn't (signed-in
flows, for example).

### Documenting

Each app has a page under `docs/` that records, per patch, what it hooks, how the hook is
found without obfuscated names, and how it was tested. Add your patch there; it is what the
next person reads when the app updates and the fingerprint breaks.

### Commit messages

[Conventional commits](https://www.conventionalcommits.org/) with the app slug as scope:

```
feat(twitch): add Chat timestamps
fix(kick): keep the Default video quality after a restart
bump(rumble): support Rumble 3.22.0
chore(rumble): document the tipping hooks
```

`feat`, `fix`, `perf`, `bump` and `revert` on `dev` publish a pre-release automatically, and so
does `git revert` of such a commit with the subject Git writes (`Revert "fix(kick): ..."`);
`build`, `chore`, `ci`, `docs`, `refactor`, `style` and `test` don't. Use
`bump(<app>): support <App> <version>` for a commit that moves an app to a new version: it
releases by itself and gets its own "Updated App Support" section in the release notes. The type
is lowercase and directly followed by the scope or the colon: `Fix(kick): ...` or
`fix (kick): ...` is no conventional commit, releases nothing, and the release run warns about it.

The subjects become the release notes Manager shows, grouped by the app in the scope (no
scope, or a scope that isn't an app, lands under "Shared"). Write them for users: say what
changed, not how. Name the patch the way Manager shows it when the change is about one patch,
either in the sentence (`keep the Sleep timer running in picture-in-picture`) or as a label
(`Sleep timer: keep running in picture-in-picture`); the notes set it in bold. Keep the
subject under about 70 characters and explain the why in the body when the diff doesn't.

## Releases

The maintainer merges `dev` into `main` with a merge commit; the release workflow builds the
bundle, writes the changelog and patch list, and publishes the GitHub release that Manager
picks up. Pre-releases come from `dev` the same way. A squash or rebase merge of `dev` gives
`main` the files without the commits the release is made from: the workflow refuses it and
prints the one merge that repairs it.

## Licensing

Contributions are licensed under the [GPL-3.0](LICENSE) like the rest of the project. See
[NOTICE](NOTICE) for the Morphe naming terms: "Morphe" only ever appears descriptively.
