# CLAUDE.md

Guidance for Claude Code when working in this repository.

## What this is

Sync Up is a [Morphe](https://github.com/MorpheApp) patch bundle for **Sync for Reddit**
(`com.laurencedawson.reddit_sync`, the free build only). It is a derivative
of [Patcheddit](https://github.com/wchill/patcheddit), reduced to only the Sync for Reddit
patches.

Morphe is a fork of ReVanced. A patch bundle is a `.mpp` file: a JAR of Kotlin patch
definitions plus DEX'd "extension" code that gets injected into the target APK. Patches
locate methods in the obfuscated app with **fingerprints** and rewrite their smali.

## Layout

```
patches/src/main/kotlin/app/morphe/patches/
  all/misc/debugging/            Universal patch (applies to any app)
  reddit/customclients/          Reusable patch builders shared across Reddit clients
    Constants.kt                 Extension method descriptors
    SpoofClientPatch.kt          The client-id / redirect-uri / user-agent option set
    ModifyWebViewPatch.kt        Redirects WebView.loadUrl through the extension
    FixRedgifsApiPatch.kt        Enables the shared Redgifs interceptor
    FixSLinksPatch.kt            Enables the shared /s/ link resolver
    sync/                        Sync-family patches
      Constants.kt               Compatibility declarations (the supported packages)
      ads/, detection/piracy/    Shared across the Sync family; piracy detection is a
                                 dependency-only patch (it has no name, so it is not
                                 user-selectable)
      syncforreddit/             The Sync for Reddit patches themselves
        http/                    Interceptor based patches; InterceptHttpRequests installs the
                                 hook the others depend on, and has no name so it is not
                                 user-selectable
        ui/                      Patches that change Sync's own views
patches/src/main/resources/branding-license/   License texts bundled into the .mpp
extensions/shared/library/       Java injected into every patched app (shared base classes)
extensions/shared/               Wrapper project that packages the library as an extension
extensions/syncforreddit/        Sync-specific injected Java
  http/                          The interceptors, one per patch, each gated on its own
                                 isPatchIncluded so an unselected patch passes requests through
  ui/                            Code that manipulates Sync's views at runtime
extensions/syncforreddit/stub/   Compile-only stubs of app classes the extension references,
                                 declaring only the members actually used
test/test_all_apks.py            Rebuild the bundle and patch APKs dropped into test/
.github/scripts/                 README patch list generator, run by the release
```

Each patch directory pairs a `Fingerprints.kt` (how to find the code) with the patch file
(what to do to it). Follow that split when adding patches.

Extension classes must stay under `app.morphe.extension.*` — the Morphe extensions library
provides `app.morphe.extension.shared.{Logger,Utils}` and the patches reference extension
classes by their exact smali descriptor, e.g.
`Lapp/morphe/extension/syncforreddit/FixSLinksPatch;`. Renaming a package or class means
updating the descriptor string in the corresponding patch.

`extensions/*/build.gradle.kts` files are auto-discovered by the Morphe settings plugin, which
scans `extensions/` for build files. Nested projects such as `:extensions:syncforreddit:stub`
do not need to be listed in `settings.gradle.kts`.

## Commands

| Task | Command |
| --- | --- |
| Build the bundle | `./gradlew buildAndroid` → `patches/build/libs/patches-*.mpp` |
| Regenerate the patch list | `./gradlew generatePatchesList` → `patches-list.json` |
| Patch real APKs | `uv run test/test_all_apks.py` (APKs go in `test/`) |
| Apply patches by hand | See [Verifying changes](#️-verifying-changes) — the only way to catch smali errors |
| Before-and-after images and videos for an issue | The `before-after-images` skill in `.claude/skills/` |
| Read the target APK | `uv run --with androguard==4.1.4 python ...` — see [Inspecting the APK](#inspecting-the-apk) |
| Refresh the README patch list | `uv run .github/scripts/generate_patches_readme.py RashKash103/sync-up dev patches-list.json README.md` |

Building needs **JDK 21**, an **Android SDK** with platform 36, and a GitHub PAT with
`read:packages`, exported as `GITHUB_ACTOR` / `GITHUB_TOKEN` or set as `gpr.user` / `gpr.key`
in `~/.gradle/gradle.properties`; the Morphe plugin and libraries come from GitHub Packages.
There is no `~/.gradle/gradle.properties` on this machine, and where `gh` is authenticated
`GITHUB_ACTOR=$(gh api user -q .login)` and `GITHUB_TOKEN=$(gh auth token)` serve. Without them
the Morphe plugin fails to resolve and the build dies with an unhelpful
`IllegalArgumentException (no error message)` before it starts.

Use `uv run` for Python, not bare `python3`.

## ✅ New patch checklist

**Go through [docs/new-patch-checklist.md](docs/new-patch-checklist.md) for every new patch**,
and for any change that adds a setting, a screen, a stored value, or something shown on screen.
It is the short form of the rules this file explains. When a new rule is learnt the hard way,
add it to the checklist as well as explaining it here, or the next patch misses it.

## ⚠️ Verifying changes

**The build passing does not mean a patch works.** There are three separate layers, and each
catches a different class of error. Skipping the later ones is how broken patches ship.

| Layer | Catches | Misses |
| --- | --- | --- |
| `./gradlew buildAndroid` (and CI) | Kotlin and extension Java compile errors | Everything below |
| Running the patcher against a real APK | Smali syntax, unresolved fingerprints, register errors | Runtime behaviour |
| Installing on a device | Whether it actually works | — |

The middle layer is the one that is easy to forget and the one that hurts. **The smali inside
those Kotlin string literals is not assembled until a patch executes against an APK**, so a
malformed instruction compiles perfectly and fails only at patch time. A patch that has only
been built has not been tested in any meaningful sense.

Note that a device is only ever *one* device. The app's `minSdk` is 23, so extension code can
call a method that does not exist on most of the range it is offered to and still work
perfectly on whatever is to hand. `./gradlew :extensions:syncforreddit:lintRelease` is what
answers that question — its `NewApi` check reads every call against `minSdk` — and
`buildAndroid` does not run it, so it has to be asked for. It found three: `Map.computeIfAbsent`,
`List.sort` and `Outline.getRadius`, all API 24, all shipped. D8 *outlines* such a call into a
`$$ExternalSyntheticApiModelOutline0` rather than desugaring it, so it is still the real method
and still throws below the level it needs; seeing that name in the dex is not reassurance.
Being inside a `catch` is not reassurance either, since a `NoSuchMethodError` is an `Error` and
walks straight through a `catch (Exception)`. R8 does quietly fix some of it — `Map.of()`
becomes `Collections.EMPTY_MAP` — so what the dex holds is worth reading before changing
anything.

### Everything must be tried in tablet mode as well

**Tablet mode is a different app, not a wider one.** `pa.d.S3()` reads `tablet_mode` from the
`PreferencesTabletFragment` file, defaulting to a bool resource, and screens branch on it —
`PreferencesGeneralFragment.C3` hides the whole of the `drawer` category *and* the whole of the
`bottom` category in a single pair of calls when it is true. A settings row added inside one of
those categories is therefore simply gone on a tablet or an unfolded foldable, which is exactly
where it is most wanted: tablet mode is when the rail is drawn. Anything of ours that is to
survive goes in a category of its own, as a sibling rather than a child.

The bar and the rail diverge the same way — two bars built at once, different item order, a fifth
item on the rail — so a patch touching navigation has to be run both ways round, and so does its
**settings screen**, not merely its behaviour. v1.12.0-dev.1 shipped five rows nobody with a
foldable could see, because the rail's behaviour was driven from the settings *file* across 81
combinations while the settings *screen* was only ever opened with `tablet_mode` false.

`adb shell "run-as <pkg> ..."` to write `tablet_mode` into the per-account file, force-stop, and
launch: the whole switch costs a few seconds, and it belongs in every run that touches a screen.

**A searched setting landed on the wrong row wherever rows above it were hidden, and that was
Sync's counting.** `pa.d.b4` works out where the row is by counting every row and category in
front of it, hidden ones included, and only one category deep; `o2` then scrolls the list to that
count, and the list leaves hidden rows out. General in tablet mode hides two whole categories, so
a search for `Autohide FAB` landed among the gestures, on a control build as on ours, while
portrait was right. `searchedRowPatch` (`SearchedRow`) stands in for that scroll, counting only
the rows shown, to any depth, a frame later, and puts the row a quarter of the way down. The
same path serves `sync-settings://` links. `o2` skipped the scroll wherever `b4` found nothing,
which is any row more than one category deep, so that test is taken out (no row in Sync's XML is
nested that deep today; anything built at run time is). **The highlight is Sync's too**: a plain
`ColorDrawable` set as the row's foreground on every bind, so on Glass's and Expressive's rounded
rows its square corners stood out; `RoundedHighlight` gives it the row's shape.

### A patch that touches the settings must be tested against Backup

**Back up and restore on a device before shipping anything that adds, moves, hides or changes a
settings row.** Sync's Backup screen walks every setting it knows and writes them out, and its
Restore reads them back, so a row that is not where the app expects breaks a screen that has
nothing to do with the patch. Taking the Ultra subscription rows out is what crashed the Backup
screen the moment it opened, and that shipped in v1.7.0 because the change was tested on the
screen it altered and nowhere else.

Open Settings → Backup, *Backup now* through to **Backup complete**, then *Restore from backup*
through to **Settings restored**, and check the written file is valid JSON holding the new keys.
It is a couple of minutes and it is the only thing that catches this.

### Measure, do not infer

Reading the app is how a patch gets written. It is not how a broken one gets diagnosed, and
mistaking the one for the other is expensive: an address in a post that would not draw as a link
took nine prereleases, and the ones that shipped a cause inferred from the bytecode were wasted,
including a patch that had to be withdrawn. The link was being made correctly every time and
thrown away afterwards, by a call that reading the code had already dismissed.

The tell is two readings that cannot both be true — a span applied to a builder, and the same
builder returning text with no spans. At that point stop reading and instrument. What settles it
is the object's own state at the moment it is used: identity (`System.identityHashCode`), the
thread, fields read by reflection rather than deduced, and `new Throwable().getStackTrace()` to
name the path that got there. Reflection over `getDeclaredFields()` by type works where names
cannot, since the app's are obfuscated and change with every build.

Make the instrument prove itself: log the first few calls unconditionally, so that a capture
showing nothing means the diagnostic is not running rather than that the code never ran. That
distinction cost two rounds on its own, once to a hook that was never reached.

### Local toolchain

None of this is in the repository; recreate it in a scratch directory as needed. It is worth
the setup time, since it turns a CI round trip into a few seconds.

1. **JDK 21** — Gradle needs it, and morphe-desktop is compiled for class file version 65.
   The system JDK may be older.
   `curl -L "https://api.adoptium.net/v3/binary/latest/21/ga/linux/x64/jdk/hotspot/normal/eclipse" | tar xz`
2. **Android SDK** — the extension modules are `com.android.library` projects and need
   platform 36. Install `commandlinetools-linux`, accept the licences, then
   `sdkmanager "platforms;android-36" "build-tools;34.0.0"`. Point `ANDROID_HOME` at it.
3. **A GitHub token with `read:packages`** — the Morphe plugin and libraries come from GitHub
   Packages. Export as `GITHUB_ACTOR` / `GITHUB_TOKEN`. Without the scope the plugin will not
   resolve and the build fails before it starts.
4. **morphe-desktop** — the patcher, for actually applying patches. Grab the `-all.jar` from
   the latest release of `MorpheApp/morphe-desktop`. **Sign with the keystore kept at
   `~/.android/sync-up/morphe.keystore`** — pass `--keystore=$HOME/.android/sync-up/morphe.keystore`
   — rather than letting the patcher make one. It lives outside the scratch directory on purpose:
   a scratch directory is wiped between sessions, and a new key means `adb install -r` is refused
   as a signature mismatch, which costs an uninstall and a reinstall of the app's data to get
   back to a device that is still signed in. The copy there signs as `CN=Morphe`, SHA-256
   `dde016e1…b482`, which is what is on the test device.
5. **A Sync APK** — the supported build, `v23.06.30-13:39`. One is at
   `~/Downloads/sync-revanced/` on this machine.

   **Sign in, or half of what is worth measuring never happens.** Reddit answers the API 401
   unauthenticated, so the feed is empty, nothing draws, and anything watching a view per frame
   is being read on a screen that produces a frame or two a second. A build patched with the
   `AAAAAAAAAAAAAAAAAAAAAA` placeholder from the recipe above **cannot** sign in — the authorize
   page comes back blank, and the only thing that says why is the WebView's own console line in
   logcat naming `client_id=AAAA…`. Patch with the real `client-id` and it loads. The account's
   credentials are in `~/reddit-creds.txt`; **never commit either, and never write the client id
   into a file in the repository** — pass it on the command line. The fresh account's Frontpage
   is nearly as quiet as no account at all, so switch it to the All feed.

   Two things about typing them in: `adb shell ime disable` is the wrong move here, because with
   no enabled keyboard the system puts up its input-method chooser over the form and eats the
   rest of what is typed. The password field disables suggestions by itself, so leave the
   keyboard alone and move between the two fields with `KEYCODE_TAB`.
6. **The emulator comes up locked, and a locked device has no app.** The AVD here carries a
   device lock, so after a cold boot the user is `RUNNING_LOCKED` and credential-encrypted
   storage is shut. In that state Sync's components are not registered at all: `am start`
   answers `Activity class ... does not exist`, `monkey` says *No activities found to run*, and
   `screencap` returns a black image. None of that is the patch — the stock APK does exactly
   the same. `adb shell cmd lock_settings verify --old <pin>` unlocks the user, and
   `input swipe` plus the PIN dismisses the keyguard. Typing with `input text` goes through the
   keyboard's autocorrect, which mangles a username; `adb shell ime disable <the IME>` while
   typing credentials avoids it, and it has to be enabled again afterwards.

Building and patching, with all of the above exported:

```sh
./gradlew buildAndroid                       # -> patches/build/libs/patches-*.mpp
java -jar morphe-desktop.jar patch \
  -p patches/build/libs/patches-*.mpp \
  -O client-id=AAAAAAAAAAAAAAAAAAAAAA -e "Spoof client" \
  -e "<any patch that is off by default>" \
  --unsigned -o out.apk <the Sync APK>
```

`Spoof client` validates its `client-id` against `^[\w-]{22}$`, so any 22 character string
gets past it. The result is not a usable app, but patch application is what is being tested.
Grep the output for `Applied:` and `FAILED`.

### Building a copy to test

**A change is tried in a build of the whole thing before a prerelease goes out**, unless asked
otherwise. A patch that applies cleanly is not a patch that works, and the only thing that
settles it is the app running on a device. The emulator here is a phone, and half of what this
bundle touches behaves differently in tablet mode, so it does not answer everything on its own.

Build it as a **clone**, so it installs beside an existing copy rather than asking to replace
it. `Clone Sync app` with `.testing` and the name `Sync Testing` is what that means here: the
package becomes `com.laurencedawson.reddit_sync.testing`, the home screen says *Sync Testing*,
and the two sit side by side with their own settings and their own account. That also sidesteps
the signing key: an install can only replace a copy signed with the same key as the build, so a
copy built anywhere else is refused however the package is named.

Options go in a **file**, not on the command line. `-O` binds to the `-e` that follows it and
silently reaches nothing where no `-e` follows, which reads exactly like an option that was
ignored: a run died on `The option clone-package-name requires a value` with the value plainly
given. Generate the file, fill it in, and pass it:

```sh
java -jar morphe-desktop.jar options-create -p patches/build/libs/patches-*.mpp \
  -f com.laurencedawson.reddit_sync -o opts.json
# set client-id, enable "Clone Sync app", and give it
#   packageName=com.laurencedawson.reddit_sync.testing, appName=Sync Testing
java -jar morphe-desktop.jar patch -p patches/build/libs/patches-*.mpp \
  --options-file opts.json --keystore=$HOME/.android/sync-up/morphe.keystore \
  -o sync-testing.apk <the Sync APK>
```

The options file carries the client id, so **keep it outside the repository** — scratch
directory only, and never committed.

**`--options-update` silently resets the clone's own options, and the build then replaces the
real app.** Passing it to bring an options file up to date with a newer bundle rewrites
`Clone Sync app`'s `packageName` back to `Default` and its `appName` to nothing. The run still
succeeds and still says `Clone Sync app succeeded`, so there is nothing to notice — but what
comes out is either the default `.morphe` clone or, where the clone patch is dropped altogether,
**a build carrying the original package name**. Installing that over a device's real Sync
replaces it, and `adb install` reports `Success` while the app you meant to update is untouched,
which reads as the stale-install trap described above and is not.

It has happened twice here: once leaving a stray `.morphe` package behind, once replacing the
emulator's own `com.laurencedawson.reddit_sync`. **Check the package before installing anything**
— `aapt2 dump packagename <apk>` is one line — and re-check the clone options after every
`--options-update`. Note also that a clone built with `updateProviders` off cannot install beside
the original at all: it fails as `INSTALL_FAILED_CONFLICTING_PROVIDER`, naming
`RedditProvider`, because both packages would declare the same provider authority.

Two things to check before handing the build over, both of which have been wrong here:

- **The patch list.** `grep -c '^INFO: Applied'` and compare against what `list-patches` says is
  on by default, rather than trusting the run to be silent about a failure.
- **What is in the dex.** A diagnostic left in, or a stale bundle patched by name, is invisible
  in the log. `unzip -p out.apk classes*.dex | strings | grep` for the class the change added and
  for whatever the diagnostic printed.

Where the change is one whose effect can be reasoned about but not seen, compare the dex against
a build already measured: two builds whose `classes*.dex` hash alike behave alike, which is what
carried a device measurement across a patch being rewritten.

### Inspecting the APK

Fingerprints have to be written against real bytecode, never guessed. `androguard` via
`uv run --with androguard==4.1.4` reads the DEX directly; disable its logging first with
`from loguru import logger; logger.remove()` or it floods stdout.

Two properties of Sync's build make this tractable:

- **Source file names are retained.** Classes are obfuscated (`La8/a;`), but `classDef.sourceFile`
  still says `OkHttpHelper.java`. Several existing fingerprints match on it, and it is usually
  the most stable thing available.
- **Field names often survive where method names do not.** `MaterialRow`'s setters are `d`, `k`
  and so on, but they assign `mTitle` and `mIcon`, which is how the right ones were identified.
  When a method is ambiguous, look at the fields it touches.

### Compile checking extension Java without Gradle

For a fast loop on extension code alone, compile it against the real okhttp and `android.jar`
with the Eclipse compiler (`ecj`, a single jar that runs on any JRE), stubbing the Morphe
shared library from this repository's own sources. This catches things like lambda capture of
a non-effectively-final local, or a subclass reaching a protected member through a superclass
typed reference, both of which have happened here.

### Smali gotchas

- **A weak map whose value leads back to its key never lets go of it.** `WeakHashMap` holds its
  values strongly, so a listener holding the view, a record of the view's parent, or a saved
  background that holds its view keeps the key, and its whole screen, in memory for good. Every
  thread and subreddit window opened stayed alive this way until the heap (512MB on a Fold)
  filled and the app crashed, wherever it next asked for memory: a reader's log showed
  `OutOfMemoryError` in ExoPlayer, Crashlytics, and a touch, none of which was the cause.
  **Use `ui/ScreenMap` for every weak map keyed by a view, a screen, or a window**: it forgets a
  screen's entries as Android destroys it. A listener handed to `SyncUpSettings.whenChanged`
  lives for the process, so one that holds a view uses the form taking the view as its owner.
- **Sync leaks every thread on its own**, through `TTSView`: its `TextToSpeech` is made with the
  screen and only ever stopped, and the speech service's binder keeps the connection, the engine
  and the screen. Shutting it down is not enough, since the service lets go when it chooses, so
  `releaseSpeechPatch` makes it with the application's context and a listener that forgets
  Sync's once used, and shuts it down as the screen is destroyed.
- **A pre-draw listener that writes to a view on every frame never lets the screen rest.** Any
  write that invalidates asks for the next frame, which runs the listener again.
  `setClipToOutline(false)` does so even where it is already false, and so do `invalidateSelf`,
  `setColorFilter`, and a tint. The picture viewer looped at the display's full rate this way for
  as long as a picture was open, in every style, from one unguarded line in `GlassMedia` and one
  in `MorphIcon`. Ask first, then write. **`gfxinfo` can say 0 frames while it loops**, where nothing drawn is
  damaged, so read the main thread's wakeups (`voluntary_ctxt_switches`) and CPU too.
  Two more looped the same way: every open Glass sheet, from asking for its outline again each
  frame, and a settings page after a style was changed without a restart, from the style that was
  off taking back the highlight the other had just shaped. **A style gives back only what it put
  there itself** (`RoundedHighlight` notes whose it is). `uiautomator dump` answering *could not
  get idle state* on a still screen is the cheapest sign of a loop. Measure idle with a sheet
  open, and after switching styles both ways, not only on a screen freshly opened.
- **What a frame costs is the lookups, not the drawing.** `Resources.getIdentifier` searches every
  name in the table, `getSimpleName` works the name out afresh, and a walk of the window per id
  is dozens of walks. Use `Ids.id`, `Ids.drawable`, `Ids.className`, and the styles' `all`, which
  answers from one walk a frame (`ViewIndex`). `Tones` and `SyncUpSettings.store` are cached.
  To see it, patch without *Enable Android debugging*, `cmd package compile -m speed -f <pkg>`,
  `adb root`, and `simpleperf record -p <pid> -g`; `report-sample --show-callchain` names our
  classes.
- **Measure a leak with a heap dump, not with memory figures.** `dumpsys meminfo <pkg>` counts
  `Activities:`; open and close a screen a few times, then `am dumpheap -g <pkg> <file>` (the
  `-g` collects first) and count again. A build carrying `Enable Android debugging` can be dumped.
  `hprof-conv` turns it into the standard form, and a breadth-first walk from the GC roots that
  skips `Reference.referent` names every chain holding a closed screen; anything else (the heap
  size, the place an `OutOfMemoryError` was thrown) only says that something is held.

Errors found the hard way, all of which compiled cleanly and failed at patch or run time:

- **Field references need a colon**: `->fieldName:Ltype;`. Androguard prints them with a space,
  so copying its output verbatim produces `missing COLON` at patch time.
- **Check whether a type is an interface before using `invoke-interface`.** `Lxa/d;` looks like
  one but is a `public abstract` class, so it takes `invoke-virtual`. The wrong choice patches
  successfully and fails verification at runtime, which looks like an unrelated bug.
- **Check the register count** before using `v0` in injected code. `get_registers_size()` minus
  the parameters is what is free.
- **A parameter register is not still the parameter later in the method.** Sync's compiler
  reuses them as scratch locals: in `PostMoreBottomSheetFragment.o2`, `p1` holds the view that
  was passed in for exactly two instructions before it is overwritten. Injecting at the end and
  reading `p1` silently handed the extension the wrong object, and because it was still a
  `View` subclass nothing complained. Disassemble the *patched* APK and read the registers at
  the injection site rather than trusting `p1` to mean what it says.
- **`SyncPreference.S` reuses the holder's register for its own view two instructions from the
  end.** Injecting before the final return and passing `p1` therefore hands a `View` where an
  `androidx.preference.h` is declared, and the class fails to verify the moment the settings
  open — `VerifyError: register v5 has type Reference: android.view.View but expected
  Reference: androidx.preference.h`, which takes the app down rather than the screen. Reading
  the disassembly is not enough here: the last few instructions *do* use that register as the
  holder, through an `iget-object v5, v5, ...itemView` that quietly redefines it. Inject at the
  start, and `post()` anything that has to happen after the row has drawn.
- **Do not add a `new-instance`** to a method another patch fingerprints by counting them. The
  Redgifs fingerprint counts `NEW_INSTANCE == 1` in the method it hooks.
- **Injecting before the final `return` does not cover every path.** `Loc/b;->F` jumps from the
  middle of the method straight to the return when the view measures its text ahead of time, so
  a call placed in front of that return is never reached by the path that matters, and nothing
  is logged at all. Anchor on an instruction every path executes — the one that reads the value
  being passed around is usually it — and resolve the branch targets before choosing an index.
- **An extension class the patch points a call at has to be `public`.** It is reached from
  whatever app package the call was injected into, so a package-private one throws
  `IllegalAccessError: Illegal class access` the first time that call runs — which for anything
  on a startup path means the app will not open. `translate/TranslatePatch.kt` checks the access
  flags of every class it calls into before it injects anything, which turns this into a patch
  failure rather than a crash on a device. The same applies in reverse to app methods the
  extension calls: see the two accessors on `Lda/d;`, opened by that patch.
- **A call's descriptor must be the one the extension declares, not the type of the register
  being handed over.** `invoke-static` resolves by the exact descriptor, so
  `perform(Landroidx/fragment/app/FragmentActivity; I)Z` reaches nothing where the extension
  declares `perform(Landroid/app/Activity; I)Z` — and **nothing catches it**: the Kotlin
  compiles, the extension compiles, the smali assembles, the patch applies and reports
  `Applied`, and the class verifies. It throws `NoSuchMethodError` the first time the
  instruction is reached, which is on a device, and a `NoSuchMethodError` is an `Error` that
  walks straight through the app's own `catch (Exception)` — so nothing is logged either.

  It shipped exactly once, and it was expensive because of *where* it sat: the hook is the
  first instruction of `ActionsBottomSheetFragment.w4`, which is the one method **every** action
  in the app goes through. So the floating button's actions, the navigation bar's actions and
  Sync's own all stopped doing anything at once, while the bar's real destinations — Posts and
  Inbox, which go through `Lhc/a;->b` — went on working, which reads as the patch having broken
  some buttons rather than one call having broken all of them.

  `patches/util/Extension.kt` turns this into a patch failure naming both descriptors;
  `requireExtensionMethods(...)` at the top of an `execute` block is the whole cost. Note the
  temptation it removes: the register being passed genuinely *is* a `FragmentActivity`, and the
  fingerprint matching Sync's method genuinely does have to say so, so the two descriptors sit
  a few lines apart and look as though they should agree.

  `test/check_extension_calls.py <patched.apk>` is the sweep for the whole bundle, and is worth
  a run after adding any injected call: it resolves every call the dex makes into
  `app.morphe.extension.*` against what is declared there. It found this one among 4,109 and
  reports eleven standing false positives — `Enum.clone()`, from the compiler's own `values()`.

- **An injected call cannot go into a method that takes an array.** What assembles inline smali
  builds a method around the instruction out of the target method's own parameters, and does not
  read an array among them. It fails as `NoSuchElementException: Collection is empty` from
  `InlineSmaliCompiler.compile` — nothing about arrays, and nothing about the line at fault
  beyond the patch's own stack frame. Naming the register by number rather than as `pN` does not
  help, since the signature is built either way. `RedditProvider.bulkInsert(Uri, ContentValues[])`
  cannot be hooked; its callers, which take no arrays, can.
- **okio is in the app under another name, so never name it.** okhttp is there under its own
  name and compiles fine against the extension, but `okio.Buffer` throws
  `NoClassDefFoundError: Lokio/Buffer;` the first time it is reached and takes the app down —
  which for an interceptor means a crash on whatever the user just tapped. Reading a request
  body is where this comes up, since writing one to a sink is the documented way. Read the bytes
  off the body object instead: what `RequestBody.create(MediaType, byte[])` returns holds them
  in a field, found by its type rather than its name, since the names do not survive R8.
- **A values file holding nothing but `<item type="id">` is refused when the resource table is
written back**, as `XmlEncodeException` naming the file and the line, and the patcher then
rebuilds the whole table as a fallback. Declare an id where it is used — `@+id/name` in the
layout — which costs no file at all and is what the id is for.

**Most of the app's drawables are not there any more.** R8's resource shrinker left every
  unused one's name and id in place and replaced the drawing with `<x/>`, a stub whose element
  names a class that was shrunk away too. A row given one patches perfectly and takes its whole
  settings screen down the moment it is opened, with
  `InflateException: Class not found x` and nothing naming the drawable. Only the drawables the
  app still uses itself survived as a real `<vector>` — `outline_vpn_key_24` is a stub,
  `outline_lock_24` is not — and nothing in the name says which. `patches/util/Drawables.kt`
  reads the drawable and answers with nothing where there is no real drawing, so the row goes
  without an icon rather than the screen coming down; name icons through it. Nothing cosmetic
  should be able to fail a patch: `Spoof client` is what lets the app sign in at all, and a
  credit line or a row's icon failing to find what it expected would take that down with it and
  leave the app unable to reach Reddit. Check the tint too:
  a surviving vector whose `fillColor` is a literal `#FF000000` or `#FFFFFFFF` disappears in one
  of the two themes, while the ones Sync uses on its own rows carry
  `android:tint="?attr/..."` and follow the theme.
- **Never take a view out of its parent while that view's own touch is being dispatched.** A
  drag list that moved the dragged row on `ACTION_UP` took the app down: removing it has the
  parent cancel the touch, the cancel arrives back in the same listener, and it moved the row
  again mid-removal. Move the neighbors the dragged row passes instead, never the row itself (`ButtonsSheet`, `ActionsEditor`).
- **Another bundle may have wrapped the method first.** Patcheddit's *Fix broken markdown links*
  wraps Sync's HTML parse (`Lnc/c;->a`): the body moves into a `private static`
  `morpheOriginal_a_0`, and `a` becomes a call to the extension and then to it. When that ran
  before `richContent`, our fingerprint (class, signature, `PUBLIC STATIC`) found the stub, and
  every patch drawing into a body failed with `Could not find instruction index` (issue #74).
  The manager and the CLI order patches differently, so the CLI never showed it. Anchor on a
  string the body holds, and leave out `accessFlags`, since Morphe compares them exactly and the
  moved body is private. To reproduce, patch with the other bundles alone, then apply ours to
  that APK with `--exclusive -e`. Of what Patcheddit 2.6.1 and HK Morphe Patches 1.10.0 wrap,
  only this one was found by shape. Their Spoof client wraps `Lw8/b;->c`/`->f` and the
  user-agent getter, and ours follow the strings into the moved body.
- **Two methods on a class can have the same signature.** `Loc/c;` has both `u()V` and `p()V`,
  so a predicate matching "no parameters, returns void, on `Loc/c;`" finds the wrong one. Anchor
  on what guards or surrounds the call instead.

**Material's floating button refuses a background set from outside, and says so every time.**
`FloatingActionButton.setBackground` logs *Setting a custom background is not supported* and
keeps its own, so `getBackground()` is never null afterwards. Code that clears it "where it is
still set" on every pre-draw therefore runs every frame: a reader's log carried the line about
120 times a second, from the extra actions' surface. Ask once per background, not per frame.

**A screen rebuilt by a fold restores the feed's header before the header exists.**
`PostsAppBarLayout.f0(Parcelable)` reads the app bar's behavior out of Material's field `K` and
hands it the saved state, and after a fold `K` is still empty, since the behavior is made at the
first layout. Sync catches the `NullPointerException` (it prints `OH NO MY DRAWER`), so nothing
crashes and the header simply comes back open. Measured on a control build carrying only
*Spoof client*. `keepHeaderStatePatch` waits for the layout.

**An app reads only its own process's log, so a crash is gone once the app has restarted.**
*Save what just happened* after a crash hands back a log beginning with the new process's
`Zygote: Process ... created` and nothing of the one that died. And **a Galaxy Fold can be set to
lock on folding**, after which unlocking lands on the home screen: that reads exactly like a
crash, and was reported as one. Ask what was seen before looking for a stack trace.

**Room around words is measured, never assumed.** A rule giving every settings row 12dp above
and below its words padded rows that already had it, from a minimum height or the preference
library's own padding, and made a page half as tall again. Add only the difference between the
room the words have and the room wanted (`Parts.roomAround`).

**Importing a reader's settings file into the emulator breaks Sync's own settings.** The JSON a
reader sends cannot say whether a number was stored as text or as a number, Sync throws on the
wrong one and falls back to defaults, and the app no longer looks like theirs. Set the handful
of keys a test needs instead, and keep the account file from before so it can be put back.

## How Sync is put together

Findings from reading the APK, recorded so they do not have to be rediscovered.

**Networking.** Sync bundles a *modified* Volley whose `BasicNetwork.performRequest` builds
okhttp3 requests directly rather than using `HttpURLConnection`. It obtains its client from
`OkHttpHelper` (`La8/a;`), so a single interceptor there sees every Reddit API request. This is
what `interceptHttpRequests` hooks, anchored on `BasicNetwork` because Volley is not obfuscated,
unlike the four near identical client builders in `OkHttpHelper`.

**Images do not go through the Volley client.** Sync registers its own Glide loader in
`YourAppGlideModule` and hands it `OkHttpHelper.a()`, a *different* client again. The Glide
OkHttp integration is declared in the manifest and its `OkHttpUrlLoader$Factory` builds a
client of its own, but Sync's registration supersedes it, so hooking that one alone does
nothing. Anything touching images has to hook the client passed in `YourAppGlideModule`.
That class keeps its name, since Glide's generated code refers to it.

There are at least three distinct OkHttp clients in play: Volley's, Glide's, and the several
`OkHttpHelper` builds for other purposes. Before assuming an interceptor will see a request,
find out which client actually issues it.

**Reddit only answers with what was asked for, and Sync always asks for the same two things.**
Every request Sync makes for comments carries `?always_show_media=1&profile_img=true` — the
thread, and the `/api/morechildren` this bundle stands in for. `profile_img=true` is what puts
each author's picture into the answer, as `profile_img` on the comment itself, and
`PostParserHelper` stores it from there into `post_author_profile_pic` and from nowhere else:
nothing goes back for it afterwards. So a replacement request that leaves the parameter off
produces comments that are drawn with no picture beside the name, for good, while the ones that
came with the thread have theirs. That is what made avatars disappear below a "view more", and
anything else that stands in for one of Sync's requests has to carry what Sync asked for.

**Reddit escapes the text it sends, because Sync never asks for it raw.** No request the app
makes carries `raw_json=1`, so every string in every answer arrives with `<`, `>` and `&` written
as `&lt;`, `&gt;` and `&amp;`. Anything of ours that takes a string from the API and puts it
through an encoder on the way into HTML escapes the ampersand a second time, and the reader is
shown `(&gt;80%)` where the option said `(>80%)`.

**An apostrophe hides this.** Reddit sends `'` as itself, so it survives one encoding and reads
correctly while its neighbours do not — a poll whose options read `don't` and `(>80%)` showed the
first right and the second wrong, which looks like a bug in the encoder rather than in what was
handed to it. Read the stored `selftext_processed` rather than the screen: `don&#39;t` beside
`(&amp;gt;80%)` says exactly which of the two was escaped twice.

Take Reddit's escaping off before doing anything else with a string — `&lt;`, `&gt;`, `&quot;`,
`&#39;`, and `&amp;` **last**, or what the others put back is unescaped twice — and shorten it
only afterwards, so a cut can never fall in the middle of an entity. `Polls.readable` is the one
that exists.

Note that the archives do not show this: Arctic Shift hands back the same option as `(>80%)`,
already unescaped, so a payload read from there looks clean and a payload read from Reddit does
not. Check against the device, not against the archive.

**Requests are Volley `Request` subclasses**, one per endpoint, named for what they do
(`OAuthCommentsRequest`, `GrabRedgifRequest`, `ImgurGalleryRequest`). They parse with
`org.json`, and Sync reads raw markdown: `body` and `selftext`, never `body_html`. It has no
`removed_by_category` field at all.

**Thread URLs are `/r/<sub>/comments/<id>/_/...json`** against `oauth.reddit.com`. Patcheddit's
Boost patches match `^https?://\w+\.reddit\.com/comments/`, which never fires on Sync.

**Every settings screen is a `pa.d`, and `pa.d.t3(int)` is where its rows come to exist.**
A screen of Sync's own is its own fragment, so there is nowhere of ours to run code from on one
— unlike the translation screen, which is a fragment of ours and can therefore turn its own rows
on and off directly. `t3` loads the screen's XML, has a single return that every path reaches,
and runs for every screen there is, so a call placed before that return is handed the fragment
with its rows already loaded. A screen that does not hold the rows in question is left alone.
`y(key)` is `findPreference` and `Preference.q0(boolean)` is `setEnabled`; `SettingsRows` fades
whatever is turned off, since Sync colours every row's words as it draws them whatever state the
row is in.

**Where a setting lives decides whether it travels, and both answers are sometimes right for
one feature.** The Instagram mirror is the worked example: the address, the password and the
client certificate are in `sync_up_servers`, which Sync has never heard of, while the switches
saying a password or a certificate is *needed* are `SyncCheckBoxPreference`s in Sync's own XML
and so travel. That is deliberate rather than an oversight — a restored copy that already knows
to ask for a password leaves only the password to fill in — but it is exactly what makes a
restored copy look broken, so each missing secret raises a `SettingsAlert` naming it. Check the
written backup rather than reasoning about it: it should hold the booleans and none of the
secrets.

**A backup restores by key, so moving a row between screens costs nothing and renaming one
costs everything.** `PreferencesBackupFragment.i4()` reads `SharedPreferences.getAll()`, not the
preference tree, so *Show it in menus* moving from the main screen to *Everything else* left
every backup ever made working. What would break a restore is a key whose **type** changed,
since `getBoolean` on what is now a string throws. Checked across every `sync_up_*` key this
bundle has ever declared, back to v1.6.0: all six that existed then are still the same kind of
row. A v1.6.0-era backup was restored onto the current build and every screen this bundle
touches was opened afterwards — no crash, and the keys it did not carry kept their current
values, since a restore merges rather than replaces.

**Two gates on one feature is one too many.** The mirror is on when a switch says so *and* an
address is set, and a reader who typed in the address of a server they run and did not notice a
switch elsewhere would have got nothing — which is indistinguishable from a broken feature. So
setting a first address turns the switch on, and a copy set up before the switch existed adopts
what the address already said. Both happen exactly once, so a switch deliberately turned off is
not turned back on by correcting a port.

**Sync's Backup writes out the per-account settings file, so anything kept there travels in
it.** The file is handed to whoever is helping and copied between devices, so nothing of ours
that is a secret belongs in it: the client id and the three things beside it live in
`sync_up_client`, and a PIN in `sync_up_locks`, both files of our own that Sync has never heard
of and therefore cannot write out. A PIN of four digits beside the salt it was hashed with is
worked out from such a file in no time. Both classes move anything an older build of ours left
in Sync's settings across on first use and take it out of Sync's, so a backup made afterwards is
clean; check by reading the written file rather than by reasoning about it.

**⚠️ That rule was broken twice, and a real backup is what showed it.** The DeepL and Google
translation keys were kept in Sync's per-account file, and a reader's DeepL key was found in
plain text in an ordinary `sync_backup_*.txt`. Self-typed Rimgo instances, which may be the
reader's own server, were kept there too, along with the two keys that repeat them (the chosen
list and the last one that worked). Every backup ever made carried them: Sync's own, the
automatic folder backups, and S3. Nothing about the feature looked wrong, which is why it went
unnoticed. **So it is now enforced rather than remembered:**

- **Register every secret in `settings/PrivateSettings`**: a key, a password, a passphrase, a
  certificate, a token, or the address of anything the reader runs or chose themselves. A key
  registered with a home is kept in that file of ours (`PrivateSettings.text`/`put`), and is
  moved out of **every** Sync settings file once each process as the app starts, not just the
  signed-in account's, since a secret typed while another account was signed in sits in that
  account's file. A key registered without a home (`OWN_MIGRATION`) belongs to a class that
  moves its own (the client, a PIN, S3, mirrors). The sweep never touches it, and it is still
  dropped from every backup.
- **A patch that stores a secret depends on `privateSettingsPatch`.** That injects the sweep into
  `RedditApplication.onCreate` and filters Sync's own *Backup now* (`pa.q.i4`) whether or not
  `Back up every setting` is applied. `AutoBackup.settings()` (and so S3) and
  `CompleteBackups.withDefaults` both filter as well, so the order of the hooks never decides it.
- **`uv run test/check_private_settings.py` must pass.** It reads every `sync_up_*` key in the
  extension and fails where one whose name looks private (`key`, `password`, `certificate`,
  `_instance`, `_own`, `endpoint`, and the rest) is not registered. A name that looks private
  and is not, such as a row or a switch, is listed there with the reason. Name a new key so the
  check can see it, rather than wording around it.
- **Prove it on a device with planted strings.** Write a distinctive value under the key into
  the app-wide settings file *and* into a second account's file, start the app, and
  `grep -ri` the whole of `shared_prefs`: it must appear only in the file of ours. Then save a
  new value through the screen and grep again. Measured for this fix: three planted strings in
  two files moved by the sweep (`private: moved 3 secrets out of Sync's own settings`), and a
  key typed into the dialog afterwards landed in `sync_up_translate_keys` and nowhere else.

**A restored copy says what did not come across, because the backup says what it left
behind.** `PrivateSettings.withoutPrivate` adds a plain switch, `sync_up_had_<name>`, for each
thing that was set up where the backup was made, and leaves out the switch for anything that was
not. A restore writes those switches into Sync's file like any other setting, and
`RestoredWithout.whatIsWrong` raises a settings alert for each one whose thing is not set up
here. The wording says the copy the backup came from **had** it, not just that a restore
happened. The switch is removed once the thing is set up again, so clearing it on purpose later
does not bring the alert back. There are seven: the DeepL key, the Google key, Rimgo instances,
Rimgo client certificates, the Imgur proxy's sign-in, S3, and a PIN. A mirror's address,
password, and certificate, and the proxy's address and certificate, are not in that list,
because the switch that turns each of them on already travels and already raises its own alert
when there is nothing behind it. The proxy's sign-in has no switch, and the list of Rimgo
instances with a certificate names the instances, so neither of those can travel. That list,
`sync_up_redirect_imgur_rimgo_certified`, used to be kept in Sync's file, and was a third way
a self-hosted Rimgo address reached a backup. It is registered now. A backup made before then
still carries it, and each instance it names raises its own alert, so the general Rimgo
certificate alert stands back while any of those are showing.

**A mirror's alerts were missing whenever Settings was the first thing opened.** Each site
registers itself with `MirrorSites` as its class loads, and that only happened once something
had used the mirror: its first request, or its own settings screen being drawn. Settings opened
straight from a fresh start therefore found no mirrors, and a restored copy with Kittygram
turned on and no address said nothing at all. Measured both ways: no alerts from a cold start,
then all three once the feed had loaded first. `MirrorSites.all()` now loads every site's class
by name, outside its lock (loading one inside it could deadlock against a thread loading the same
class), and returns only the sites whose patch is in the build. That keeps what the list held
before. **A new secret with no alert of its own gets an entry in
`RestoredWithout.KEPT`**, or a reader who restores is left with a feature that quietly does
nothing. Measured: a backup made with a DeepL key set held `"sync_up_had_deepl": true`, no key,
and no switch for the S3 storage or the PIN, neither of which was set up.

**Settings alerts are drawn as Sync's own callout.** The *"Sync has had quite a big update!"*
card at the top of the settings is `RootLegacyTooltipPreference`, whose `TooltipView` inflates
`layout/view_tooltip`: a Material card rounded at 16dp, with a 32dp icon, the words, and a close
button. `AlertCard` is a preference of ours whose layout includes that same `view_tooltip`, and
colours it the way `TooltipView.onFinishInflate` does: `MaterialCardView.y(gb.i.m())` for the
background, `N(0)` for no outline, and `gb.i.z()` for the words, the icon and the close button.
Both colours follow the theme and Monet. `TooltipView` itself cannot be used: it reads a
setting of Sync's by name and hides itself for good once that setting says it was closed. The
heading is the same type as the rest, separated by a blank line, as in Sync's own card. The cards
sit directly under Sync's callout, in a category whose layout is a 0dp view. A category without
a heading still takes up a heading's space, which pushed the first card further from the callout
than the cards are from each other. `Sync Up`'s own row steps past the alerts by key, so the
order comes out the same whichever patch runs first. Measured in light and dark, and in tablet
mode, where the cards wrap with the narrow pane exactly as Sync's own does.

**Moving a key out of Sync's file means it no longer travels in a backup, and that is the
trade.** The chosen Rimgo instances used to be restored with everything else. They now stay on
the device, as a mirror's address always has, because the list can hold the reader's own server.
A backup restored from before this fix puts the keys back into Sync's file, and the next start
moves them out again. Where ours already holds a value, the restored copy is thrown away rather
than kept.

**Sync's own Backup screen is a button, a folder, and five public statics, which is why
automating it costs almost nothing.** `PreferencesBackupFragment.i4()` (`Lpa/q;->i4`) builds a
`JSONObject` out of `t7.z.g("PreferencesBackupFragment").getAll()`, writes each `String`,
`Boolean`, `Integer`, `Long`, and `Float` as itself and each string set as a `JSONArray`, names
the file `sync_backup_<yyyyMMdd-HHmmss>`, and writes `toString(4)` into it. Everything it needs
is reachable from outside:

| What | Where | Does |
| --- | --- | --- |
| the folder | `Lh8/a;->a()Landroid/net/Uri;` | the tree the reader chose through the picker |
| a file in it | `Lh8/a;->b(String)DocumentFile` | appends `.txt`, asks for `text/plain` |
| is one chosen | `Lh8/a;->c()Z` | set, and still readable and writable |
| what may travel | `Lpa/q;->j4(String)Z` | the key filter |
| the settings | `Lt7/z;->g(String)SharedPreferences` | whichever account is signed in |

All five are `public static` (`0x9`), so an extension calls them with a compile-only stub and no
access widening; `autoBackupPatch` resolves each as a fingerprint carrying
`accessFlags = [PUBLIC, STATIC]` first, so a build where one of them moved fails at patch time
rather than on a device. `androidx.documentfile` is in the app, since Sync's own backup uses it.

**Ask `j4` rather than copying what it drops.** It takes out the account's name, the purchase
token (`u7.g.g()` and `->h()`), `freshness`, `lat`/`lon`/`acc`, the cached `subredddit_icon` and
`subredddit_color` (Sync's own spelling, with three `d`s), `backers`, `ultra_testers`,
`top_subreddits`, and anything beginning `SAF_`. **`refresh_token` is not in a written backup**
— checked against a real one — so the file Sync writes carries no credential, unlike the
`shared_prefs` file it is built from.

**A backup holds only what was ever written, and a restore merges — so a restore can leave
someone else's settings behind.** `getAll()` has no key for a setting nobody touched, and the
restore in `Lpa/q$g;->run` writes each key it finds on top of what is there. A copy that had
another reader's backup restored into it kept that reader's Slides text sizes (`slide_size_*`
at 5) through two restores of the owner's own backup, because the owner had never changed
theirs and so their backup said nothing about them — reported as text one size smaller in posts
and subreddits and nowhere else, since the feed was r/all and r/all was in Small cards.

`completeBackupsPatch` fills the gaps on the way **out**, never the way in, so every older
backup restores as it did. The defaults are read at patch time out of every `getBoolean`,
`getInt`, `getLong`, `getFloat` and `getString` in Sync's own classes whose key and default are
both constants in the same block — 362 of them — and a key is dropped where its reads disagree,
where any read works its default out at run time (`fontsize_preference` and `tablet_mode`
follow the screen size), where the app asks `contains` about it, where it is a hint
(`first_time_*`, onboarding), and for a short named list: `username` (whose default is the words
*Logged out*), the flags Sync's servers set, and `ultra_website_previews`, which Sync reads as on
and this bundle reads as off. The XML defaults are never used: `slide_size_title` is on no
settings screen at all, and the ones that are can disagree with the code. Measured: a backup
went from 180 keys to 442, restoring it put a planted `slide_size_title` of 5 back to 3, and an
old 180-key backup restored over the same plant with *Settings restored* and left it at 5.

**The folder is remembered, so a second backup asks nothing.** `directory_backup` holds a
persisted tree uri (`content://com.android.externalstorage.documents/tree/primary%3A…`), and a
second *Backup now* went straight to *Backup complete* with the folder's file count going 6 to
7. So every press writes a new dated file and nothing is ever replaced or deleted — which is
where a history comes from for free, and why anything automating it has to offer to prune.

**It is the per-account settings that travel.** The written file held 359 keys including
`ui_mode_new`, which lives in the per-account file, so a backup is one account's settings and
no other's. Anything counting the time since the last one has to count it per account, or the
second account waits out the first's interval before anything of theirs is ever written.

### Android's own Auto Backup: measured, built, and then shelved

A patch letting Android's Auto Backup carry Sync's settings to the reader's Google account was
written, measured end to end, and taken back out again — the setup it asks of a reader is out of
proportion to what it gives. It is kept on the local branch `shelved/google-account-backup`, and
what follows is what it cost to find out, so starting again costs reading.

- **`android:allowBackup` is `false` in Sync's manifest**, which is the whole of why issue #58
  had nothing to point at but Sync's cloud backup, which is behind the subscription and served
  by machines that are off. Turning it on means `fullBackupContent` (read from API 23 to 30) and
  `dataExtractionRules` (from 31) **both**, each ignored by the half of the range the other
  covers, and the latter needs the same list twice, under `cloud-backup` and `device-transfer`.
- **The account's refresh token is in `com.laurencedawson.reddit_sync_preferences.xml`**, an
  ordinary string beside the 269 settings there, so `<include domain="sharedpref" path="."/>`
  takes it. Measured through `bmgr`: it came back on a reinstalled copy byte for byte from a
  backup carrying no databases at all. A rule file can exclude a file and never a key, so the
  answer was a `BackupAgentHelper` filling a file of our own with everything allowed, letting
  `super.onFullBackup` take that, and merging it back in `onRestoreFinished` — which runs
  *before the app is ever started*. `android:backupAgent` is a string nothing validates, so a
  name resolving to nothing leaves the APK building and the restore silently failing.
- **A restore is matched on two things and no others**: the package name, which the dataset is
  keyed by, and the signing certificate. A copy patched with another key logged
  `Restore manifest signatures do not match installed application` and restored nothing; a copy
  patched without the patch was found ineligible. **Neither mistake costs the backup** —
  installing the right copy afterwards restored everything both times.
- **And the key is Morphe's, generated on first use.** Installing Morphe on another phone, or
  clearing its data, makes a different one, so a reader who repatches on a new phone without
  carrying the old key across is refused the restore. Morphe exports it under Settings → Signing
  key. That is the step out of proportion, and it is why this was shelved.
- **`bmgr` settles the round trip in a couple of minutes and needs no Google account.**
  `bmgr enable true`, `bmgr transport com.android.localtransport/.LocalTransport`,
  `bmgr backupnow <pkg>`, then uninstall and install again. Put the transport back to
  `com.google.android.gms/.backup.BackupTransportService` afterwards. Note that
  `Backup is not allowed` is a force-stopped app rather than a manifest fault: a package in the
  stopped state is skipped, so the message follows every `am force-stop`.
- **Patching changes no version code** (stock and patched both report `versionCode=23033`), so
  `android:restoreAnyVersion` was never needed, and **a clone's backup is a different backup**,
  since the dataset is keyed by package name.
- **Not being on Play costs the automation, not the mechanism.** Restore-at-install works for a
  sideloaded package like any other, measured a dozen times with `adb install`. What Play
  provides is the setup wizard reinstalling the app so the restore happens by itself.

### Snapshots: built, shipped, and taken out again

`snapshotsPatch` kept dated copies of the settings in `files/sync_up_snapshots/`, listed on the
Backup screen and put back with one tap. Once a backup carried every setting and could be taken
on a schedule, the two did the same job, and the snapshots were taken out of `dev`. They are kept
on the local branch `shelved/settings-snapshots`, which still holds the patch, its rows, its
secret filter (`SnapshotSecrets`, with an offline test), and the notes on how its files were
named and written. Two things it did that nothing here does now: it covered the app-wide settings
file as well as the account's, and it took a copy of what was set before a restore, so a restore
could be undone. A copy installed while it was in may still hold the folder; nothing reads it.

**The settings open as two panes in tablet mode, and a tap scrolls the wrong one.** The left
pane is the screen list and the right is the screen; on a 1080px emulator the split is at about
x=540, so a sweep that scrolls at x=540 or taps a row found anywhere in the dump drives the
content pane and lands on an unrelated screen. Scroll the left pane at x≈270 and insist a tapped
row's centre is left of the divide.

**`Backup is not allowed` from `bmgr backupnow` is a force-stopped app, not a manifest fault.** A
package in the stopped state is skipped, so the message follows every `am force-stop` and reads
exactly like `allowBackup` not having taken. Launch the app and ask again; `dumpsys package <pkg>`
listing `ALLOW_BACKUP` among its flags is what says the manifest is right.

**Save the app's data before testing a restore.** The uninstall costs the device its sign-in, and
`run-as <pkg> sh -c 'cd shared_prefs && tar cf - .'` through `adb exec-out` — not `adb shell`,
which mangles the bytes — writes both directories out and back again in one line each. `run-as`
cannot write into `/data/local/tmp`, so the tar goes over the wire rather than through a file.

**An activity that is stopped before it builds its screen has no window of its own.**
`HomeActivity.h0` decides what to ask for before the app opens, and the path that asks calls
neither `l0()` nor anything else that sets a content view, so until the lock is satisfied the
activity has nothing. Sync can do that because a `BiometricPrompt` is the system's window and
goes on taking input; a dialog of ours is the app's own, and when it goes the app has no window
at all. Input dispatch then times out — `ANR in ... Reason: Input dispatching timed out
(Application does not have a focused window)` — and the app is bricked until it is force stopped.
A dialog shown from inside `onCreate` is also torn off as a leaked window the first time the
activity is rebuilt, which a foldable does merely by being opened. Anything of ours that locks
the way in has to let the app build its screen first, or not lock there at all.

What works is to cover `MainActivity` instead: hook its `onCreate`, post, and put up a full
screen opaque `Dialog` over a screen that is already whole. Only Sync's *reading* of
`biometric_start` is answered in `h0`, never where it goes next, so the app always reaches what
builds its screen. Losing the cover then leaves a working app rather than a brick, which is the
right way round. Two things that only show up once it is full screen: an `EditText` needs
`IME_FLAG_NO_EXTRACT_UI` or the keyboard takes the whole screen for a field of its own in
landscape and what is being asked goes with it, and the content needs a `ScrollView` or the way
out is pushed off the bottom with the keyboard up. **Force a rotation** —
`settings put system accelerometer_rotation 0; settings put system user_rotation 1` — as the
stand-in for a device that folds; both of those were found that way and neither shows in
portrait.

**Changing account builds the screen again, and sometimes the whole process again.** The logs
say `Start proc` for the one and leave `MainActivity` created afresh for the other, and which of
the two happens is not consistent. Anything hooked on `MainActivity.onCreate` therefore runs a
moment after an account has been changed, so a lock asked there asks a second time for what the
account switch has just been given. A flag in the process does not survive the restart; what
does is a note left in our own settings and thrown away as it is read, so that it can only ever
excuse the one prompt, with a minute's expiry in case nothing reads it. Keep the in-process flag
as well for the rebuilds that do not restart anything — a foldable being opened is one.

**A local bundle is named after the version in `gradle.properties`, which the release moves.**
Patching with `patches-<the version you last typed>.mpp` goes on succeeding against a file from
hours ago, and what is then tested is not what was just built. Take the newest instead:
`ls -t patches/build/libs/patches-*.mpp | grep -v -e sources -e javadoc | head -1`. Two fixes
were "verified" here against a stale bundle before this was noticed.

**Sync's own fingerprint prompt can be stood down by answering the setting for it.** Each of the
three sites reads `SharedPreferences.getBoolean("biometric"/"biometric_start", false)` with the
same three registers, so that one instruction is swapped for a static of ours taking the same
three. Answering `false` is what lets a prompt of ours offer the fingerprint *instead of* Sync's
rather than after it. `androidx.biometric` is in the app and its callback class is public, so a
compile-only stub naming the obfuscated members — `s` is authenticate, `e$a` is the builder with
`d`/`c`/`b`/`a`, and the callback's `c` is onAuthenticationSucceeded — is enough to put that
prompt up. The account being unlocked has to be remembered between the two injections, because
the register holding its name is reused a couple of instructions later.

**`HomeActivity` is not where the app ends up.** An ordinary run opens it, it sends the app on
to `MainActivity` and finishes itself, and `MainActivity` is what stays on the screen. Anything
shown from `HomeActivity.onCreate` is therefore taken off the screen a moment after it arrives —
a dialog posted from there is gone before it can be read, while having already counted as shown.
`OnboardingActivity` is the first run's, and it stays. Read `dumpsys activity activities` for
`topResumedActivity` rather than assuming the first activity named is the one in front.

**Every tab lives in the same container, and the app hides the feed rather than taking it
away.** `activity_casual.xml` holds one `PostsFragmentFrameLayout`, and `MainActivity.d()` — the
inbox, reached from `Lhc/a;->b` — hides the posts fragment and shows `MessagingFragment` in that
same frame. So anything of ours added *beside* the feed rather than inside it stays on the screen
when the reader leaves the feed, and hangs over whatever arrives next. That is exactly what
happened to the subreddit banner, reported as issue #53: the strip cannot go inside the feed's own
view, because `fragment_posts_vertical.xml` is a `SwipeRefreshLayout`, which lays out its list and
the refresh circle and nothing else, so an extra child is measured and never drawn. It goes in the
container instead and is told to go — `View.isShown()` on the feed, read from the strip's own
pre-draw listener, since that listener belongs to the window and goes on being called when the
view it was added through is not being drawn. Which feed to ask is kept on the strip rather than
captured in the listener: the posts are given a new view whenever the app rebuilds them, and a
listener holding the old one leaves the strip hidden for good.

**A subreddit opened in a new window leaves the old feed drawing, so "on the screen" does not
mean "being looked at".** Holding a subreddit in the search panel starts `CasualActivity` over
`MainActivity`, and Sync makes it translucent for its own swipe-back — `SwipeBack: setTranslucent(true)
answered true` in the log — so the activity underneath is never stopped and its feed answers
`isShown()` with true throughout. Anything of ours that walks every feed on the screen therefore
reaches both windows at once: the banner was kept as one value for the app, and opening r/pics in
a new window drew r/pics over the r/all the reader had left behind, where it was found on going
back and scrolling to the top. The tell in the log is `banner: drawn for r/pics` twice in the same
millisecond, one per window.

What a feed is about is therefore kept **per window** — the activity the view belongs to, found by
unwrapping the view's context, held weakly — and the strip is only ever drawn with what its own
window is showing. `PostsFab.Q(I, String)` is handed the button as well as the name for exactly
this reason: the button says which window settled it. Reading `hasWindowFocus()` instead would not
do, since the announcement arrives while the window being opened has not taken focus yet.

**The posts list's top padding belongs to Sync, and it takes it back.** The banner is drawn in
a strip over the feed and the posts are started below it by padding the list, which is fine
until the app writes that padding itself — *Slides* does, setting 21px on a 420dpi screen, and
it does so after a view type change and on paths a feed is rebuilt on. The first post is then
drawn under the banner, which is what issue #53's reporter and this repository's own user both
saw, in Slides and nowhere else. Measured: `banner: the posts had come back up to 21`. Asking
for the room once is therefore not enough; it is asked for again on every pre-draw, and only
ever increased, so a layout that wants the posts further down than the strip needs keeps its
own.

**Changing the view type takes the strip off the screen until something draws it again.** No
`onViewCreated` runs, so nothing of ours is called, and the strip's own pre-draw listener stops
being reached — the container it was added to is not the one on the screen any more. Changing
subreddit puts it back, since that draws from the feed's current parent, and so does a restart.
Worth knowing before chasing a banner that is missing right after the view was changed.

**The feed keeps its place as a row number, and the cache is swept from under it.**
`RedditProvider.delete` runs `DELETE FROM tbl_posts WHERE age <= '<now - 48h>'` and the same for
`tbl_lists`, plus `tbl_viewed_new` at 168h, and the only thing that calls it is `bulkInsert` —
so every new page of posts sweeps whatever has aged out. `VerticalPostsFragment` saves its place
as a `LinearLayoutManager` anchor *position* under the key `"SyncRecyclerView"`, in `w0` from
`n2()` and in `u0` from `l2(Bundle)`, and `M3(Cursor)` reads it back. A position stops meaning
the same post once rows above it are swept, and androidx then drops a pending position that is
no longer a real row and lays out from the top. `Restore position` does not appear with it,
because that snackbar is only ever built by `q4()`, the deliberate jump to the top.

`M3` is the *only* caller of the adapter's `S(Cursor)`, so it is the one place to hook, and
`PostAdapter.o(int)` is `getItemId` answered out of the `hash` column — a post identifier that
survives its neighbours being deleted, and is what `keepFeedPositionPatch` anchors on.

Three things about that method were found the hard way, and all three cost a round:

- **Opening a post does not stop the feed.** Sync shows `CommentsActivity` translucently over
  it, so `n2()` never runs and `M3` never restores on that path — the position is kept simply
  because nothing was destroyed. The restore only happens when the screen is genuinely rebuilt,
  which is what makes the bug rare, and it means a note held in memory under the old fragment is
  gone by the time the new one asks. The note has to travel in the bundles themselves.
- **`M3` holds one `return` but several ways of reaching it.** `if-nez v0` jumps from the middle
  straight to that return whenever the feed already had posts — every time but the first, and so
  exactly the times that matter. Counting `return` opcodes does not catch this. Worse, moving the
  call earlier does not help either: the branches that skip the restore are retargeted onto
  whatever is inserted in front of their target, so a call placed before the `Bundle.remove` run
  is jumped over too. What works is to inject only at index 0, where nothing can branch over it,
  and `post()` the rest.
- **The adapter is already empty by the second save.** The app saves twice as a screen goes away
  and `getItemCount()` is 0 on the second, which is the call that carries the outState bundle —
  the one the rebuilt screen reads back. Working the position out afresh there yields nothing, so
  the second call has to fall back to what the first worked out or the note never reaches the
  bundle at all.

**To reproduce it, shorten the window rather than waiting two days.** `Calendar.add` is reached
twice in `delete` with a shared `const/16 v0, -48` and `const/16 v3, 11` (`HOUR_OF_DAY`); writing
`12` (`MINUTE`) and `-2` in front of each of the two calls that go on to run the `tbl_posts` and
`tbl_lists` statements makes the whole thing happen in the time it takes to read a post, and
leaves the `tbl_viewed_new` week alone because that branch never crosses the insertions. Scroll
to load a few pages, wait out the window, then scroll to the bottom: the next page load sweeps
the rest and the list collapses — measured here from 50 rows to 25, with the reader's post moving
from row 24 to row 5.

**The recycler's own members, since the classes keep their names but nothing else does.**
`RecyclerView.e0()` is getAdapter and `r0()` getLayoutManager; on `RecyclerView$h` (Adapter)
`n()` is getItemCount and `o(I)J` getItemId; on `RecyclerView$p` (LayoutManager) `n0(View)` is
getPosition and `D1(I)` scrollToPosition; `LinearLayoutManager.G2(I I)` is
scrollToPositionWithOffset (it also invalidates any pending `SavedState`, so it settles where the
list lands rather than racing a restore) and `g2()` findFirstVisibleItemPosition.
`LinearLayoutManager$SavedState` keeps its name too, with `a`/`b`/`c` for the anchor position,
offset and from-end flag. Sync's own `PostsRecyclerView.h2()` already answers
findFirstVisibleItemPosition across all three of its `Custom*LayoutManager`s.

**"Could not load video" is ExoPlayer's failure with the cause unrecognised, not a diagnosis.**
`ImageErrors.a(int)` (`Lh8/b;`) maps Sync's error numbers to the words shown in the middle of the
viewer, and 14 is that one. It is raised in exactly one place: the **last** branch of
`CustomExoPlayerView$a.onPlayerError`, reached once the cause has been found not to be an
`EOFException` (20), a `FileDataSourceException` (19), a `DecoderInitializationException`
(33/34/35/32) or `PlaybackException.errorCode` 0, 1 or 2. So it carries no information about what
went wrong beyond "the player gave up" — a refusal from the CDN lands here exactly as a malformed
stream does. The instruction before it hands the cause's `getSimpleName()` to
`OnErrorListener.b(String)` (`Lsc/a;`), which is the only thing that says which, so that is what
to read.

Being unable to play a `v.redd.it` post that a browser plays is therefore not evidence of
anything in this bundle, and has been seen to clear up on its own within the hour — measured
against the same post, which played on the first try on the emulator with nothing changed.
`adb logcat` around the tap says whether it was ours: a patched build logs its interceptors by
name, and a stock failure logs nothing of ours at all. Opening the post is one command, since
Sync registers the deep link:
`adb shell am start -a android.intent.action.VIEW -d "<the post url>" -n
com.laurencedawson.reddit_sync/.ui.activities.IntentActivity`.

**And a share of videos have no HLS playlist at all, which is what issue #68 turned out to be.**
Sync builds every Reddit video's address as `https://v.redd.it/<id>/HLSPlaylist.m3u8`, and for
some videos that object is simply not on Reddit's storage. Probed over 97 videos taken an hour
old from two subreddits: **75** served both the playlist and `/DASHPlaylist.mpd`, **21** served
neither, and **one** served the manifest and refused the playlist. Not one did the reverse. So
the DASH manifest is the address that is always there, and `playDashVideoPatch` builds with that
instead.

**Two different 403s, and the body is what tells them apart.** A video whose media has been
pulled answers Reddit's own `Access denied` — thirteen bytes, `server: snooserv-ps`, the same for
the playlist and the manifest, and still refused twenty minutes later. A video that merely has no
playlist answers S3's `<Error><Code>AccessDenied</Code>…` at 263 bytes for the playlist alone.
Both carry `cache-control: max-age=600`, so a refusal is held at the edge for ten minutes, which
is worth knowing before reading anything into a failure that comes and goes. Neither depends on
the `User-Agent`: a browser's, `Dalvik/2.1.0` and `ExoPlayerLib/2.18.1` were all refused alike.

**The report reads as three separate oddities and is one.** *It will not play inline* is the
playlist being missing; *it downloads perfectly* is the download job reading the manifest and the
files it names, which are there; *and it plays after being downloaded* is the file on the device
being played instead of anything on Reddit. A reader comparing against another client sees it
work there because the other client plays the manifest.

**Reddit's own signed `hls_url` is no better.** It carries `?f=sd,subsAll,hlsSpecOrder,vp9&v=1&a=…`
with an expiry about a month out, and for a video with no playlist it is refused exactly as the
bare address is — so there is nothing to be gained by keeping the signature Sync throws away.
Note that Sync does keep it sometimes: `tbl_posts` holds both shapes, the signed `hls_url` as it
arrived and the bare one the parser rebuilds, which is a red herring when reading the cache.

**Proved on a device, both ways round on the same post.** r/sports `1ycf6l5` answered its
playlist `403` and its manifest `200`, and the two builds were run against it minutes apart: a
control carrying only `Spoof client` and `Enable Android debugging` drew **COULD NOT LOAD VIDEO**,
and the build carrying `Play Reddit videos that have no HLS playlist` played it to the end.
A second such post played as well.

**A video played once is played from the cache afterwards, so the control has to go first.**
ExoPlayer keeps what it fetched — `databases/exoplayer_internal.db` — so the control build played
a post that had just been played by the patched one, playlist still `403` throughout, which reads
exactly as the fix making no difference. Run the control on a post neither build has opened.

**The refusal heals, which is the whole of why issue #68 is occasional.** The post the original
reading was taken from answered `403` for its playlist and `200` for its manifest, and a day later
answered `200` for both; a second, found refusing at two and a half hours old, was serving its
playlist again a few hours after that. So the window is hours rather than for ever, a sweep run
twice gives different answers, and a reader who tries the same post again tomorrow finds it fixed.
Of 683 recent videos swept for the shape, every one that failed failed as `403` on **both**, which
is the pulled-media case rather than this one; the three that were refusing only the playlist were
all found within a day of being posted.

**`v.redd.it` files are `CMAF_*.mp4` now, not `DASH_*`.** `Ly7/a;->k` strips the old names and
then takes the last path segment, so a modern address comes out as the file rather than the id —
which is what `Show videos posted in comments` already answers, and why that patch's id reader is
load bearing for every v.redd.it address in the app rather than only for a comment's.

**The video viewer's position bar is animated, and the animation is what makes it stall.**
`ImageViewerFragment.L4()` is the one place the clock and the bar are written, driven by a
runnable that reposts itself every 30ms and never stops while the viewer is open — Sync's own
`isVideoPlaying()` answers whether there is a player at all, so the loop's own guard is always
true. `L4` writes the clock with `setText` and then, from API 24, moves the bar with
`SeekBar.setProgress(int, true)`; below 24 it calls the plain `setProgress(int)` a few
instructions further down. The animated form hands the move to an 80ms `ObjectAnimator` with
`setAutoCancel(true)`, so each of the thirty asks a second replaces the animator the one before
it started. Where they are replaced faster than they are given a frame to run in, none of them
ever writes anything: the bar sits still while the clock counts on, then jumps the whole way
when one survives. Measured here on a 2:35 video — the thumb's centroid held at exactly 367.00
for 2.0s and then moved 13px in one step, which is precisely the motion it had missed.

Two things about diagnosing it. **The clock advancing while the bar does not is not enough to
blame `D0`**, the fragment's "the reader is dragging the bar" flag and `L4`'s only gate: a real
stuck drag freezes the clock too, because `onStartTrackingTouch` pauses the video, and that was
measured before it was ruled out. And **`adb shell input` cancels whatever stream is already in
flight**, so a drag left deliberately unfinished cannot be held across a later injected tap —
which is also why a touch anywhere repairs the bar on a device.

What answers it is the thumb's **centroid**, read sub-pixel from `screenrecord` frames rather
than from screenshots: `screencap` costs 5-10s a go here, far too coarse for a stall of a
second or two, while `ffmpeg -vf "fps=5,crop=..."` over a recording gives both the bar and the
clock on the same timeline for the price of one run. The rightmost bright pixel quantises
badly; the intensity-weighted centroid of the thumb's own row does not. Do not try to settle
it by turning `animator_duration_scale` down — a scale of 0 still waits for one animation
frame, so the stall survives it and only the catch-up changes.

**The floating button's place jumps about on its own, and anything standing in for it inherits
that.** On a refresh, on a jump to the top and on taking the *Restore position* offer, Sync lays
the button out at the place it sits when the bottom bar is away — `y=2190` on a 2400 tall screen,
which is inside the bar — for a frame or three, then moves it up to where it is shown (`1917` or
`1762`). It is drawn at full size and full opacity while it is down there, and the excursion
repeats several times over a refresh. `translationY` stays `-63` throughout, so nothing is
fighting over the offset; it is the laid-out position that moves.

**That is the app's own, not this bundle's.** Measured with `extraFabActionsPatch` applied but
inert — a fresh process with no extra actions chosen, so no surface is built and `over()` returns
before it touches the button — and the excursions are still there, unchanged. The earlier reading
that Sync fades the button in, and that the fade covers those frames, was wrong: the fade seen in
a capture is Sync's animator interpolating up from the zero *this patch writes*, and with the
alpha left alone the button reads `1.0` the whole way. The surface damps the jump instead: a step
of about the button's own size or less is followed at once, and anything further has to stay
where it jumped to for a few frames running before the surface goes with it. The surface then
sits still through the wobble while the button underneath it bounces.

**Damp both directions.** The first go at this followed a jump *upwards* at once and only made a
drop wait, on the reasoning that a drop is what the wobble does. It is not the only thing that
does: a screen change lays the button out high for a moment, the surface took that at once, and
the slow release then left it stranded about twelve hundred pixels above the button for several
frames — which reads as the button having vanished. Measured as `held=948` while the button sat
at 1917. A rule that is instant one way and patient the other latches onto whichever transient
goes the instant way.

**Counting frames is not enough, because the button genuinely stays there.** On a *pull* to
refresh the button sits at the lower place for as long as a finger keeps moving, so any patience
runs out and the surface follows it down across the bar — measured as the settle counter
reaching its limit and `held` going to 2041 at frame 517 of a drag. The rule that actually holds
is physical rather than timed: read where the bottom bar is and never put the surface over it.
`SyncBottomNavigationView` sits at `y=2127 h=273` on a 2400 tall screen while this happens, so
the button at `y=2190` is plainly inside it and the button at `1917` is not. The bar is found by
shape, not by name — the showing child as wide as its parent, against the bottom of it — so a bar
sliding away carries its own position with it and the room reappears as it goes, which is what
lets the surface follow the button down when the bar really has gone.

**A soft keyboard moves the button most of the way up the screen, and the window does not
shrink.** Opening the search sheet and tapping its field puts Sync's button at `y=1097` on a
2400 tall screen, from the `1917` it was resting at, and back again when the keyboard goes —
measured frame by frame. A surface that follows it is a surface stranded in the middle of the
feed, which is exactly what a reader sees, at about 45% down.

Two readings matter about how to tell. The button's **parent stays 2400 tall throughout**, so
nothing about the window's own height says a keyboard is up; the coordinator passes the inset
to its children instead. What does say it is `getRootWindowInsets()`: `883/63`
(`getSystemWindowInsetBottom()`/`getStableInsetBottom()`) with the keyboard up against `63/63`
without it, so the difference between what the system is taking now and what it always takes is
decisive and needs nothing past API 23 — `WindowInsets.Type.ime()` is API 30 and this is offered
from 23.

**The sheet is read as the bottom bar while it is up**, which moves `noLowerThan` from `1980` to
`1160`. That is conservative rather than wrong — it only makes the surface stay put more often —
but it is why the number moves, and it is not the keyboard shrinking anything.

**The emulator cannot finish this one, and the reason is worth knowing.** The search sheet
covers the whole screen on a phone, so the activity behind stops drawing and only two or three
pre-draws land while the keyboard is up — short of the four a jump needs before it is followed.
A fold leaves the feed visible beside the sheet, which supplies the frames. So the half that can
be measured here is the beginning of the move: the settle counter reaching `settlingAt=1097
settling=1` where the surface is allowed to follow, and staying at `settling=0` where it is not.

**"Autohide FAB" turned off hides the button, and that is Sync's — but it is ours to put
right.** Measured with the patch inert — *Show FAB* on, *Autohide FAB* off, no extra actions
chosen so no surface is built and `over()` returns before touching anything — and the button is
still `vis=4`. With autohide off the app never runs the path that shows its button, so it is
left invisible for good and there is no floating button at all. Nothing here writes the button's
visibility and the surface only mirrors it, so the surface went the same way.

It is put right rather than merely attributed: `SettingsSingleton.x()` hands back a `Settings`
whose fields keep their names, and `mainFab` with `mainFabAutohide` say exactly whether the
reader asked for a button that never hides. Where they do and the button is invisible, it is
shown. Where autohide is on, being invisible is the app doing what it was told and nothing is
touched.

**A smooth recording of an animation is the emulator's own recorder on slowed animations.**
`adb shell screenrecord` catches 10 to 15 frames a second here, and the app itself draws only a
few frames of a short animation on this emulator, so neither alone gives a smooth clip. Set
`animator_duration_scale`, `transition_animation_scale`, and `window_animation_scale` to 10,
record with `adb emu screenrecord start --fps 60 --size 720x1138 <file>.webm` (written on the
host) and `adb emu screenrecord stop`, then `ffmpeg -vf "setpts=PTS/10,fps=60"` back to true
speed: every output frame then differs. **A sleeping device records solid black**, from the
emulator's recorder and its screenshot alike, which reads as a broken recorder; wake it and
`svc power stayon true` first.

**A flicker cannot be seen in a screenshot, and `screenrecord` drops the frame.** What settles it
is logging the button's position, opacity, visibility and scale on every `OnPreDrawListener`
call, printing only when the line changes and the first few unconditionally. A capture of the
same recipe before and after is what shows a two-frame excursion going away; a video of it does
not, since the recorder never captured the frame in the first place.

**An interceptor never sees a picture that is already kept.** Glide looks in its own cache on
disk before it goes to the network, so every route in this bundle — the Imgur unblocking above
all — is simply skipped for anything fetched once before. Measured: the same feed of
`/domain/imgur.com` opened twice produces the full set of requests the first time and **nothing
at all** the second, with the interceptor not reached once.

That is what a reader sees as thumbnails still showing Imgur's refusal while opening the same
post works. The two are different addresses — Sync asks for `i.imgur.com/<id>h.jpeg` for the
thumbnail and `i.imgur.com/<id>.jpeg` for the picture, the `h` being Imgur's own size suffix —
so the thumbnail is the one that was fetched and kept while the region was refused, and the
larger one was never fetched before and is routed normally. Imgur answers a refused region with
a notice that is a perfectly good image, so Glide keeps it like any other.

Both addresses do reach the interceptor and are read as `PICTURE`, and DuckDuckGo serves the
suffixed one as readily as the plain one — checked against both. Nothing about the thumbnail is
special except that it was already kept. `CachedPictures.watch()` therefore throws the kept
pictures away when a setting that decides *how* one is fetched changes, which is the only moment
the answer to an address can differ. Confirmed on a device: a reload that made no requests at all
made 42 after the toggle, and 40 of them were routed once the unblocking was turned back on.

Glide is `Lcom/bumptech/glide/b;` — the package survives, the members do not. `d(Context)` is
`get`, `b()` is `clearDiskCache` and insists on *not* being on the drawing thread, `c()` is
`clearMemory` and insists that it *is*. Only the settings that change how a picture is fetched
count: throwing every picture away because somebody changed whether an address is handed out when
sharing would cost a reader everything they have for nothing.

**Reddit holds an uploaded picture rather than publishing it.** `api/media/asset.json` hands
back a lease — `args.action` naming an S3 bucket with no scheme, `args.fields` to send back
verbatim and in order, and `asset.asset_id` — and a multipart POST of those fields plus the file
answers **201**. The key and the asset id are the same string. What is *not* true is that the
picture is then available: `i.redd.it/<asset_id>.<ext>` is the shape a finished post really does
carry, and measured straight after an upload from the app it answers **404**, with
`preview.redd.it` answering 403, and goes on doing so however long one waits. The object is
`acl: private` until a submission claims it.

So an upload is only worth anything where something claims it in the same breath, and there are
two such things. **A picture post** is `api/submit` with `kind=image` and the S3 address, which
is what `SubmitPicturePatch` rewrites Sync's `kind=link` into. **A picture in a comment or a
body** is sent as `richtext_json` rather than as `text`: the markdown is rewritten so the
upload's address becomes `![img](<asset id>)`, handed to `api/convert_rte_body_format` with
`output_mode=rtjson`, and the `output` it answers is sent. That is `InsertPicturePatch`.

**A picture must stand on its own line, and this one silently eats the reader's words.** Reddit's
converter treats a picture as a block, so `Third try:![img](id)` converted to a document holding
the picture and *nothing else* — measured, and the comment would have gone out with the words
missing. A blank line either side keeps them.

**A subreddit can refuse media in comments**, as `META_MEDIA_TYPE_NOT_ALLOWED` — "This submission
contains media types that aren't allowed in this subreddit" — which says nothing to a reader who
put a picture in a comment, so it is reworded. Reddit also answers the comment itself with
`_Processing img <id>…_` in the body until the picture is ready; that is Reddit's own placeholder
and resolves on its own.

**Reddit answers a rich text comment in a different shape.** One sent as `text` comes back
wrapped — `{"json":{"errors":[],"data":{"things":[…]}}}` — and one sent as `richtext_json` comes
back as the bare comment object. `OAuthCommentRequest` (`Ly8/e;`, which serves both `api/comment`
and `api/editusertext`) decides a comment failed by `StringUtils.contains(answer, "\"errors\": []")`
— **the literal string, with the space** — and reads the comment out of
`json.data.things[0].data`. So the bare form reads as a failure and the comment appears not to
have posted although it has. It is wrapped back up, with that string written exactly as Sync
looks for it.

**Reddit now answers some comments in a second, compact shape, and Sync drops every one of them
(issue #83).** `{"json":{"data":{"things":[...]}}}` — no `errors` key at all, no spaces,
`"likes": null`, and whole-second `created_utc` — arrived for about half of the comments posted in
a row on one thread, unpredictably, and on a control build carrying only `Spoof client` as much as
on ours. Sync's `"errors": []` test fails, so the comment is posted and never stored or drawn; the
only word is Sync's *Error submitting comment* notification, which a copy without the notification
permission never shows. The tell is that the stored row is simply missing (`tbl_posts` read with
`run-as`), while Sync's own parser handles the compact comment perfectly when handed it.
`PostedCommentPatch` writes such an answer back with the literal Sync looks for. Measuring it took
a diagnostic logging the answer body at index 0 of `Ly8/e;->parseNetworkResponse`; comparing the
bodies of stored and dropped comments named it in one run, where reading the parser had not.

**An image submission does not answer with the post.** Sync reads `json.data.id` and raises a
parse error without it; Reddit answers `kind=image` with `json.data.websocket_url` instead,
because the picture has to be processed first. The socket sends
`{"type":"success","payload":{"redirect":"…/comments/<id>/…"}}` within a few seconds — measured
at about six — and the answer is rewritten into the shape Sync reads. Cancelling the socket after
it has said its piece raises `SocketException: Socket is closed` through `onFailure`, which is
noise rather than a failure. okhttp's `WebSocketListener` can be subclassed safely as long as
only the `String` form of `onMessage` is overridden: the binary one is declared in terms of a
class okio is in the app under another name for.

**Both uploads go through one method.**
`UploadManager.a(Context, Uri, Response$Listener, Response$ErrorListener)` (`Lu8/d;->a`) is the
single entry point, used by `SubmitFragment` for a picture post and by
`UploadImageDialogFragment` for an address written into some text. Nothing at that method says
which, and nothing needs to: both are answered, and which correction applies is decided later by
what the request carries. The dialog inserts `[<the address>](<the address>)` — the address as
both the label and the target — so anything matching an uploaded address has to tolerate that
shape as well as a bare one.

**An account is stored in the database, its settings are not, and only one of the two is
replaced on a second sign-in.** `tbl_accounts(account_id integer primary key, account_name text,
account_subs, account_mods, account_multis, account_refresh_token)` is reached through
`RedditProvider.S`. The login sheet `Lw8/c;->F4()V` is the only thing that writes one: it builds
a `ContentValues` of `account_name` and `account_refresh_token`, **inserts** it, then calls
`AccountSingleton.l(name, token, true)` (`Lcom/laurencedawson/reddit_sync/singleton/a;`) to make
it the session, and `t7/z.k(name)` to point the per-account settings file at it.

Nothing about `account_name` is unique, so signing in to an account that is already there adds a
**second row** — measured on a device: two identical names in the account switcher, carrying
different refresh tokens. `replaceAccountPatch` takes the old row out in front of the insert,
which turns it into a replacement; the registers are read off the insert instruction itself, so
no obfuscated field name is written down and no register has to be borrowed.

`RedditProvider.delete` on that uri runs
`DELETE FROM tbl_accounts WHERE UPPER(account_name)=UPPER('<the selection>')` — the name goes
into the SQL as text, so anything of ours passing one checks it first — and it answers with a
**fixed value rather than a count**, since it goes through `execSQL`. A diagnostic reporting
"took out 0" there is reporting nothing.

**Sync never deletes a per-account settings file.** There is no `deleteSharedPreferences` and no
file deletion anywhere in the app. Measured by writing a marker into the file, removing the
account, and signing back in: the marker survived. So logging out does not lose a reader's
settings, and the backup/restore people reach for is not needed. **What overwrites them is the
*Start setup* button** on the *Account added* sheet — the highlighted, "(recommended)" one, which
re-runs the onboarding wizard and writes its own answers over header type, navigation style and
post view type. *Skip* touches nothing.

**Volley hands one answer to every request for the same address, so two requests must never
share one.** A cacheable request that arrives while another for the same address is in flight
waits, and is then given the *first one's parsed object*. Sync's profile header
(`OAuthUserInfoRequest`, `Ly8/c1;`, which parses into `ua.c`) asked for `u/<name>/about.json`,
and the Premium check behind *mark as read with Reddit* (`OAuthHasGoldRequest`, `Ly8/s;`, which
parses into a `Boolean`) asked for `user/<name>/about.json`. `Use /user/ endpoint` rewrote the
first into the second, so opening your own profile while a post was being marked read crashed
the app with `ClassCastException: ua.c cannot be cast to java.lang.Boolean` in
`t7.y$b.onResponse`. That patch now asks the Premium check for `?raw_json=1` as well, which keeps
the two addresses apart and changes nothing about a yes-or-no. **Any patch that rewrites an
address has to check that it does not land on one another request already asks for.**

**Reddit already applies a subreddit's suggested comment sort, through the post.** A post's
`suggested_sort` is its own where a moderator set one and its subreddit's otherwise: measured,
all 23 ordinary posts in r/AmItheAsshole (which asks for `top`) carried `top`, while its two
pinned posts carried their own `new`. With the reader's sort on *Suggested*, Sync asks for no
sort at all and Reddit sorts by that, so nothing needs adding. `Sort comments the way the
subreddit asks` was written on the opposite belief — having measured that subreddits *have* a
suggestion, not whether it was already applied — and replaced the request's sort with the
subreddit's, which overrode every pinned post's own. **And some subreddits answer
`suggested_comment_sort` as the word `blank`**: r/Genshin_Impact_Leaks does, the patch asked for
`&sort=blank`, and Reddit fell back to Best — issue #70, a megathread suggesting New read in
Best. The patch was removed. The cached posts are the quickest check of what a subreddit
suggests: `tbl_posts.suggested_sort`, grouped by `subreddit`.

**What Sync shows of the sort is its own guess, and was wrong three ways.**
`CommentsFragment.F(sort, suggested)` writes the toolbar: the suggestion as Reddit spelled it
where the reader's sort defers, and *Top* where nothing is suggested. The sort sheet (`Lt9/u;`,
found by `" (suggested) "`) is opened from `CommentsFragment$d.onMenuItemClick` with the same
guess, and `A4` compares that one sort twice per entry, once for the words and once for whether
it is selected — so *(suggested)* landed on the selected sort, and a post suggesting
`confidence` matched nothing, the sheet calling it `best`. `commentSortLabelsPatch` answers the
toolbar whole, passes `best` for the guess, spells what the sheet is opened with its way, and
points the first of each pair of reads at the post's suggestion. It also writes Sync's
` (suggested) ` as ` (Suggested)`, the name of the setting it stands for, beside sorts that are
all capitalised, and takes it off again when the entry is tapped, since the sheet hands back the
entry's words as the sort. A read is the words' where the
entry's `StringBuilder.toString` comes before its constructor. The setting behind the reader's
sort is `comment_sort_preference` in the app-wide settings file: 0 Top, 1 Best, 2 New, 3 Old,
4 Controversial, 5 Q&A, 6 Suggested.

**Sync asks for no `modself` or `modmail` scope.** The authorize URL names
`identity,edit,flair,history,modcontributors,modconfig,modflair,modlog,modposts,modwiki,
mysubreddits,privatemessages,read,report,save,submit,subscribe,vote,wikiedit,wikiread,account`.
So accepting a moderator invite answers **403** — measured — and new modmail
(`api/mod/conversations`) would too. Anything of ours needing either has to patch that string and
have the reader sign in again; legacy modmail under `privatemessages`, which is what Sync already
reads, is the only part that works as shipped.

**Sync's way out of the app leads back into it.** `Ly7/a;->X` ("Opening link externally") is a
bare `ACTION_VIEW`, and `->W` is a Custom Tab (`Ls/d;->a(Context, Uri)`, androidx's
`launchUrl`) with no package. `IntentActivity` claims the whole of `reddit.com` (and `www.`,
`old.`, `np.`, `m.`, `amp.`), `redd.it`, `v.redd.it`, `imgur.com`, `i.imgur.com`, `gfycat.com`,
and three Reddit media hosts, with no paths and no `autoVerify`. So once a reader turns on "Open
supported links" for Sync, every one of those addresses comes back to Sync: a text post's and a
comment's *Open in browser*, the viewer's, the peek's, the web view's, an album that failed, and
the `reddit.com/poll/` and `/link/…/video/` links `Ly7/b;->c` deliberately lets out.
`openInBrowserPatch` aims the request just before it is sent, after the mirrors' rewrite at
index 0 of `X`, and only where Android's answer for it includes this app's package.

**With no default browser, a chooser built from the address offers only Sync.** From Android 12,
once an app is approved for a domain, `queryIntentActivities` for an address on it answers that
app alone and filters every browser out, so `EXTRA_EXCLUDE_COMPONENTS` leaves an empty chooser.
The chooser is built from the browsers instead (`Browsers.all`, which asks about
`sync-up.invalid`), one request per browser with its package named. Measured with two F-Droid
browsers and Chrome disabled: the chooser offered both and not Sync. The emulator's browser role
falls back to Chrome the moment it is cleared, so disabling Chrome is the only way to reach that
state there. Without a browser that supports Custom Tabs, Sync's `W` opens its own web view
rather than a tab, which is Sync's design.
To reproduce it, `pm set-app-links-user-selection --user 0 --package <pkg> true all`, then put
it back to `false`. A link opened from an `am start` into a thread that is already open lands on
the running screen, so force-stop first.

**Every media error Sync shows goes through two methods, and both are handed the address.**
`ImageViewerFragment.q4(String, int)` and `ImagePeekDialogFragment.X3(String, int)` take the
address and Sync's error number, and look the words up in `h8/b.a(int)`, a table of about forty
fixed phrases ("Error connecting to Redgifs" is 40, "Could not load video" 14, "Glide failed to
grab this image" 37). `missingMediaPatch` calls `MissingMedia.failed` at index 0 of each, and a
`Cause` per service asks once, after the failure, why, then writes over `mErrorMessage` (a
ButterKnife name, on both screens). Asking again rather than reading the original answer is
deliberate: the failure may come from Volley, Glide, or ExoPlayer's own connection, and asking
needs none of them. A new service is one `Cause` in `MissingMedia.CAUSES`.

What each service answers for missing media, measured over 6,000 top-of-all-time posts:
RedGifs 410 `GifDeleted` and 404 `GifNotFound`; `i.redd.it` 404 with a small PNG; `v.redd.it`
403 with the thirteen bytes `Access denied` (not S3's 263-byte XML, which is a missing playlist);
Imgur a 302 to `removed.png` for a picture and a 301 to `https://imgur.com/` for a video; and
Streamable's API a 404 whose plain text says why (`violating the TOS`, `claim of copyright
infringement`). Top-of-all-time lists of media subreddits are where to find such posts. **Do not
open a working RedGifs id on the emulator**: old Gfycat ids now point at explicit content.
Imgur deletions are mostly recovered already by the undelete patch, so the Imgur case worth
testing is a made-up id, which no archive has.

**A removed gallery arrives with no pictures, and the album says only "Error loading album".**
Reddit strips `gallery_data` and `media_metadata` from a removed post and keeps its
`reddit.com/gallery/` address, so a post cached as a gallery before it was removed opens an
album with nothing in it. The album asks `api/info.json?id=t3_<id>` (`Ly8/q;`), and that answer
still carries `removed_by_category`. `MissingAlbums` reads it where `GalleryRepair` does and
says who removed it in place of Sync's words (`MultiImageActivity.y1`, whose screen's address is
the `url_content` extra). `Automatically undelete Reddit content` puts the pictures back from
the archive first where it has them, each pointed at `i.redd.it`, which a moderator's removal
leaves serving. A fresh copy of such a post is drawn as a link, which opens in the browser, so
reproducing the album means writing `sync_type` 10 and a `?is_gallery=true` url into its cached
row, and tapping it before the thread refreshes the row.

**Whether mature content is already on is two reads**: `/api/v1/me` `is_mod` and
`/api/v1/me/prefs` `over_18`. `MatureContent.check` asks both as Settings or the setup page
opens, so the row says it is on and the dialog says there is nothing to do.

**Sync's post menu marks a set state only in words** (*Unsave*, *Unhide*, *Unwatch*), with the
same outline icon either way. `IconSets.sheetStarting`, at the start of every sheet (`s9.f.m2`),
gives a saved post's row `outline_bookmark_24` and a voted post's vote rows their `_on`
drawing, read from `xa.d.K0()`, `Z()` and `W()` and the ButterKnife fields `mSave`, `mUpvote`
and `mDownvote`. The dropdown copies the rows' icons, so it follows.

**Creating a subreddit works through the API with the permissions Sync already asks for.**
`/api/site_admin` takes `modconfig`, which is in Sync's list, and made a private subreddit on the
test account. It answers `SUBREDDIT_EXISTS` for a taken name, `BAD_SR_NAME` for a hyphen or more
than 21 characters, and `NO_TEXT` without a title, all without creating anything, so those can be
measured freely. `/api/v1/me` says `is_mod`, and `/api/v1/me/prefs` holds `over_18`.

**Reddit hides an NSFW subreddit with a post, not a refusal.** To an account that moderates
nothing (an app-only token shows it), `r/<nsfw>/hot` answers 200 with a listing of one post,
always `t3_14m5j89` by `u/redditmaturecontent` in `u_redditmaturecontent`, titled *Go to Reddit
to view mature content*; it turns up inside search results too. `matureContentPatch` looks at the
first 2KB of a subreddit's listing for that subreddit, rewords the post, and offers to turn
mature content on (`MatureNotice`, `MatureContentDialog`). The test account moderates a
subreddit, so the notice cannot be reached with it: a build of this was tested by answering a
made-up subreddit's `about` with r/pics' (renamed, or Sync goes on to ask r/pics for posts) and
its listing with `user/redditmaturecontent/submitted`, which is that one post. Note that
`HttpURLConnection` refuses `PATCH`, which `/api/v1/me/prefs` wants, so those calls go through
okhttp, which is in the app under its own name.

**A comment's GIF has a video, at a signed address only.** Sync hands `i.redd.it/<id>.gif` to its
GIF decoder, which has no position bar; only an address ending `.mp4` reaches the player
(`J4`, the first `(String)V` of its own `ImageViewerFragment`'s dispatcher calls). Reddit sends
the MP4 beside the comment in `media_metadata` (`s.mp4`, a `preview.redd.it` address with
`&s=`). The unsigned address answers 403 and any extra parameter breaks the signature, so it
cannot be made to end in `.mp4`: `gifVideosPatch` notes the pairs as threads arrive and calls
`J4` itself at the top of the dispatcher.

### Sync's setup: how it is built and what adding to it taught

**The setup is a list of classes.** `OnboardingActivity.onCreate` fills `c0`, an `ArrayList` of
page classes (Landing, Terms, Purchases, Header, Navigation, View type, Settings, Tablet on a
tablet, Finally), and the adapter builds each by reflection from a `(ViewGroup)` constructor and
calls `bind()` by name. `onboardingPatch` hands the list to `OnboardingPages.arrange` just after
the last `add`, and pages of ours are extension classes extending `AbstractOnboardingViewHolder`
(a compile-only stub), which draws Sync's frame: icon (tinted with `gb.i.q()`), title,
description, a `ChipGroup` (protected, so a subclass reaches it), and `id/content`. Choices are
`ContentChip`s with `setSelected`, and pictures sit in an `OnboardingFrameLayout`, 32dp in, 160dp
tall, as Sync's own.

**Sync's constructor calls `setup()` before the subclass's field initializers run**, so a field
given a value where it is declared is wiped after `setup()` filled it. Every page's fields are
declared bare and made inside `setup()`.

**A Sync page can be subclassed rather than copied.** *Navigation type* is
`NavigationModeViewHolder`, public, whose chips hold a listener calling `onChipClicked(View)` on
the page: `NavigationPage` overrides it, so it hears Sync's chips and adds *Floating*, which
chooses Bottom underneath and swaps `id/preview_bottom`'s picture. *Settings* holds a whole
settings screen dropped into the page (`qa.c`), and its flair and awards rows are wired by
listeners setting `flairModern`/`flairMinimal`/`flairNone` through `SettingsSingleton.y`;
`SettingsPage` copies both rows and that wiring and leaves Crashlytics out.

**Pictures are drawn like Sync's**: a 66 by 110 phone, `#d8dadd` body, `#f0f2f4` bezel, a
`#9ba0a5` screen, white blocks, black dots at 42%, copied from Sync's `navigation_bottom`.
`StylePreviews` writes them, and each shows the defaults: the floating bar is off in every style,
so the bar runs along the bottom with the floating button above it on the right.

**Resources are decoded as they are asked for, so `res/xml` holds only what something touched.**
Listing the folder in a `finalize` found 37 files and missed `cat_onboarding_settings` entirely.
Name the screens a row lives on and read each with `document()`, which decodes it, skipping one
that is not in the build.

**Most of Sync's icons are stubs here too**: `outline_explicit_24`, `outline_tune_24`, the
hearts, and the coffee cup all are. The pages' icons are Material outlines written as drawables
of ours (`writeIcons`), tinted `?attr/colorControlNormal` as Sync's are, and `Pages.icon` loads a
drawable before handing it over.

**Show the setup again** by writing `show___onboarding` true in the app-wide settings file;
`HomeActivity.k0` reads it and starts the setup. Next is at about (1076, 1822) on a 1248 wide
screen. Note that a zsh loop variable named `path` replaces `PATH`.

**Google Lens cannot be reached with an address, and `lens.google` is the trap.** Sync's image
search button asks a retired endpoint; `fixImageSearchPatch` sends it to
`lens.google.com/uploadbyurl?url=`, which answers a 303 on to the real results — in a browser.
Making it open Google's own Lens instead looks like a one-line change, because the host the
Google app lists under *Open by default* is **`lens.google`**, with no `.com`. It is not.

Two measurements. The Google app auto-verifies `lens.google` for the literal paths `/aboutlens`
and `/trylens` **only**, so `/uploadbyurl` matches no filter however the intent is built — naming
the package merely turns it into an `ActivityNotFoundException`. And on a device, both of those
paths opened a browser anyway, following a 301 to `search.google/ways-to-search/lens/`, a page
*about* Lens carrying no result. So `lens.google` must never be handed to a browser, and handing
it to the app gains nothing. A patch doing this was written, shipped to a device, and dropped.

**Lens is only ever entered with a picture, and only through the share sheet's own door.** Two
of the three ways in are dead ends, and both look plausible enough to be tried again:

- `com.google.android.apps.photos.SEARCH_IMAGE` over `image/jpeg|png|heic` is declared by the
  Google app and reads like the obvious answer. It is not. The app **accepts the intent, returns
  cleanly, shows nothing and leaves no task behind** — measured on a device across png, jpg and
  jpeg, with the picture offered as a data uri, as `EXTRA_STREAM` and as `ClipData`, so the
  payload was never the question. It is named for Photos and appears to be honoured only for
  Google's own callers.
- An address reaches nothing at all; see the note above.

What works is an ordinary **`ACTION_SEND`** of the picture — what the share sheet offers, where it
reads as *Search image*. `NativeLens` sends exactly what the sheet sends: the picture as
`EXTRA_STREAM` and the same uri as `ClipData`, which is what carries the read grant across.
Measured: `LensShareEntryPointActivity` starts and goes on to start `LensActivity` itself, which
the `SEARCH_IMAGE` route never did.

**The Google app has more than one share handler for a picture** — Lens, and *Save to Google* —
so naming the package alone leaves the reader choosing between them. The Lens one is picked out
by having `lens` in its class name, **discovered at runtime and never written down**: Google can
rename the class freely, and what would have to change to break it is Lens moving out of a
package called `lens`, which falls back to the browser rather than failing.

Three things about getting the picture there, none of which needed a manifest change:

- **The app's own `FileProvider` publishes `external-cache-path`**, so anything written into
  `getExternalCacheDir()` can be handed over as a content uri with a read grant.
- **`FileProvider.getUriForFile` cannot be called.** Sync declares the provider and never calls
  the helper, so R8 stripped the static: reaching for it throws `NoSuchMethodError` at runtime,
  after the picture has already been fetched. The uri is built by hand instead.
- **`provider_paths.xml` gives two roots the same name**, `external_files` — one
  `external-cache-path` and one `external-path` — so which root that name resolves to depends on
  load order. Rather than reason about it, each candidate uri is opened through the resolver
  before being offered; the external-storage form is the one that answers.

No `<queries>` entry of ours is needed: Sync already declares one for `VIEW` over `https`, which
the Google app matches many times over, so it is visible for both querying and starting. Lint
asks for one anyway, and that warning is suppressed where it is raised. Whether Lens is there at
all is asked **before** the fetch, so a reader without it waits for the browser rather than for a
download they will not use. The browser route stays as the fallback for a gif, a webp, an address
with no ending, or a device with no Lens.

### What asks about Sync Ultra, and what must not be answered

`Luc/b;->j()` — whether the copy is paid for — is asked at **43 call sites**, and
`unlockUltraPatch` answers 7 of them. The rest were traced; what follows is why each is left, so
the sweep does not have to be done again.

**One of them closes the settings screen, and answering it would be a brick.** `Lpa/o1;->C3`
holds `if (t7.d0.d()) if (uc.b.j()) if (the account is not a ".AO-" one) getActivity().finish()`
— an anti-tamper check that shuts Settings on anyone who looks subscribed without being the
developer. It is inert only because `d0.d()` is off for everyone. **Never answer `uc.b.j()`
blanket-wise**, and never add a class/method pair to `unlockUltraPatch` without reading what the
answer is used for: this one would take the settings screen away the moment that flag was
flipped.

**Diagnostics must keep telling the truth.** `EditorView.onInfoClicked` builds the *Device
information* block a reader pastes into a bug report, where `uc.b.j()` is printed as
`Ultra user: `. Answering it would make every bug report filed from a patched copy claim a
subscription.

**Already covered elsewhere, so not this patch's to answer**: `Lt7/h;->f` (whether the translate
quick action is offered) and `PostMoreBottomSheetFragment.o2` (the `mTranslate` row on a post)
are both handled by `translatePatch`, which replaces Sync's translating rather than unlocking it.

**Storing a thing and drawing it are two different gates, and the second is easy to miss.**
`Ld8/z;->r(String)` — *does this user have a paint?* — is what `Lq8/e;` asks before it lays the
colour over a name, and it carries the same three questions. Unlocking only the menu entry
therefore gives a reader a colour picker that says *Painted!* and changes nothing, which is how
it was reported. `Ld8/z;->m(String)`, which hands back the colour, is not gated at all, so `r`
is the whole of it. **That one also punishes the wrong answer**: where the flag answers yes and
the token is not a developer's, it calls `clear()` on the paint map before returning, so every
colour the reader has chosen is thrown away. Anything else that is stored locally wants the same
check — find who *reads* it, not only who writes it.

**The lists of painted and tagged users are Sync's, and they were never cloud features.**
`Lja/e;` (paints) and `Lka/e;` (tags) are `AbstractSearchSelectionDialogBottomSheet`s that list
`Ld8/z;->n()` and `Ld8/m;->t()`, the maps already on the phone. They were written up here as
cloud sheets, and they are not: listing, searching, tapping a name (the colour picker, or the
`Lka/a;` tag box), and the row's *Edit*, *Remove*, and *Profile* all work on the phone, and so
does *Add* (it asks Reddit for the user's `about.json`, as painting from a comment's menu does).
Sync opened them from the *Paint users* and *Tag users* rows of `cat_ultra.xml`, which
`ultraSettingsPatch` hides, and from a **long press** on a profile's paint or tag chip
(`ProfileChipGroup.onPaintLongClicked`), which nothing points to. Their `w4` closes the sheet
only where `t7.d0.d()` is on, which it is not. Only the list's own menu speaks to the servers:
*Force refresh* (`UltraGrab*Job.m`), *Import local* (uploads an older version's list), and
*Clear all*, which says `TODO` unless the copy is paid for and otherwise shows a confirmation
(`Lja/b;`, `Lka/b;`) whose progress sheet (`Lja/h;`, `Lka/h;`) calls a Firebase function and clears
nothing on the phone. `paintsAndTagsPatch` hides the first two by their words and answers the
confirmation's button with `Ld8/z;->l` or `Ld8/m;->n` (clear the account's map, save it, and tell
the list to redraw), Sync's own *User paints cleared!*, and a dismiss.

**A full page drawn exactly like one of these sheets is built from the sheet's own parts.** The
sheet cannot be hosted in a page: `s9.f.o2` reads its own views back out of `z3()`, the dialog.
`UsersPage` is a settings screen (`pa.d`) that hides the preference list and inflates
`abstract_search_selection_dialog_bottom_sheet` over it, then fills
`abstract_selection_dialog_bottom_sheet_item` rows the way the sheet's holder does: `MaterialRow.p`
with whether it is dark, `k` the title, `h` the line under it, `m` and `l(name)` for the avatar,
`n` for the row's own more button (the `mMoreButton` field, which ButterKnife keeps named), and
the indicator beside it gone. A paint's title is the name under `mb.f(colour)` with
`SPAN_EXCLUSIVE_EXCLUSIVE` and then a space; an inclusive span swallows the space and the title is
laid out at zero size. Menus are `gb.j.c(anchor, 5)`, Sync's own pop-up. `PreferencesActivity.L0`
opens a screen by number as a row leading to one does, in the right-hand pane on a tablet.
**Build the page a frame after `o2`**: switching dark and light with it open rebuilt it before
Sync had settled the new theme, and it drew the title and the add button in the old one.

**Settings > Comments is `cat_comment_view_customization.xml`, not `cat_comments.xml`.** The latter
is the screen for moving through a thread. A row put on the wrong one is simply not there.

**Two on the tag manager must never be answered.** `Ld8/m;->r()` and `->s()` look like gates and
are not: they choose *which key* tags are stored under, `###USER_TAG_ULTRA###`/`user_tags_ultra`
against `###USER_TAG###`/`user_tags`. Answering them moves the store and orphans every tag the
reader already has.

**Correctly left gated** because they need servers that no longer answer: `UltraGrabPaintsJob.m`,
`UltraGrabTagsJob.m`, the cloud halves of the tag and paint managers (`Ld8/m;->y`, `->G`, `->m`,
and `Ld8/z;->u`, `->B`), and `Lpa/q;` (cloud backup). Note that `->B` and `->G` remove the paint
or tag on the phone **first** and only then ask the servers, so *Remove* works. What `Lt9/s;->A4` unlocks is the
**`Paint user`** entry in a comment's menu, which `Ld8/z;` writes into the per-account settings
under `user_paint_ultra` and so works on the device; `Tag user` beside it was never gated at
all, being added unconditionally a few instructions earlier with only its wording turning on
whether a tag is already set.

**Painting is offered in two places, and the second was written up here as a cloud feature by
mistake.** `ProfileChipGroup.y` is the paint chip on a profile's own toolbar, and it carries the
same three questions in the same order as the other two sites — so it is unlocked the same way,
and was shipped hidden until v1.17.0-dev.4 while the comment menu's entry worked. What sits
behind it is local: `onPaintClicked` calls `Ld8/z;->F(Context, String)`, which asks `t7.d0.d()`
and, where it is off, jumps straight past its own `.AO-` token check to the colour picker. The
tell on a device is a profile offering **Tag user** and nothing to paint with, while a comment by
the same account offers both.

**The third question is a purchase token, and answering it yes is what hid two features for
four months.** The shape at the two sites kept back from everyone is
`if (uc.b.j()) if (t7.d0.d()) if (containsIgnoreCase(<the stored token>, ".AO-"))`, and the
string handed to that last call is **not** an account name: `u7.g.h()` builds a key out of
`android_id`, `_sync_purchase_token` and the package, hashed twice, and `t7.z.c().getString` of
it is Sync's record of a Google Play purchase. So the flag does not gate the feature — it
**arms** a tamper check, and `if-eqz` on a flag that is off for everyone jumps straight to the
branch that turns the feature on. That is how a real subscriber gets it.

Answering the flag *yes* therefore routes into `isEmpty(the token)`, which a patched copy always
fails, and lands on the branch that leaves the feature off — so `Select text from images` and
`Paint user` were invisible in every release from v1.7.0 to v1.17.0, while the patch applied
cleanly and reported success. **Answer `uc.b.j()` yes and `t7.d0.d()` no**, and leave the token
check alone: it is then unreachable, and pinning the flag keeps it unreachable even if Sync ever
turns the flag on.

Resolve the branch targets by **code offset** before believing any of this. Read by eye, the
three `if`s look like three locks in series; the offsets say two of the four branches land on the
*enabled* move and two on the *disabled* one, and which is which is not guessable from the
source order. `Lcom/laurencedawson/reddit_sync/ui/fragments/ImageViewerFragment;->o2` is the
worked example: `if-eqz` at `0x246` jumps to `0x264`, one instruction past the `move v3, v2` that
turns the chip off.

**Developer-only paths**, which lead nowhere for anyone else: `BaseActivity.onCreate`,
`Lpa/i0;->C3` (the *Ultra status* row on Developer options), and `Lpa/u0;->C3` (credits).
`Lpa/l1;` is the Sync Ultra screen itself, which `ultraSettingsPatch` hides outright.

**A row was shipped hidden with nothing to reveal it.** The `Extended privacy` category in
`res/xml/cat_analytics.xml`, holding `ultra_default_to_logged_out` (*Log out on exit*), carries
`app:isPreferenceVisible="false"` that no code ever undoes, so the switch could not be reached by
anyone while `HomeActivity.l0` read the setting behind it. `ultraSettingsPatch` now reveals that
category. **`preview_sites` (*Incognito Mode*) in `cat_ultra.xml` looks like the same case and is
not**: its key is read by nothing whatever in the app, so revealing it would offer a switch that
cannot do anything.

**A website preview card is one `ReplacementSpan` built with a width, and the height follows.**
`Lnc/d;->e` is the `<a>` handler in the SAX parse; where `wc.q.a(url)` says the address is worth
previewing it builds `Lnb/h;(url, width, number)` — the width being `Lnc/a;->e`, the room the
paragraph has — and the card works its height out as `width × e()/l()`, which is 350/600
ordinarily and 600/1200 for a `github.com` address, the one host it draws in a wider shape. Note
the cap of **five previews per body**, counted over the `nb.h` spans already in the list. The
third argument is `gathered.size() + 1` — the card's own 1-based place in that same list, which
the layout then walks in order, so two cards whose numbers run on are two cards side by side in
the walk. That is the only thing that says which of a row of pictures is the first.

**Scaling the width was the first answer and is the wrong one.** A narrower card is a smaller
card in both directions, and what a reader with a few links wants turned down is the *height*:
the column the words sit in is not the thing in the way. The whole of the geometry is in two
methods, so each part of it is answered where it is settled — the width is the one `int` the
constructor takes, the height is the field it works out from that width and keeps, and the
drawing is one method that is stood in for whole. `websitePreviewsPatch` holds all three, and
`WebsitePreviews` draws the two row shapes and the picture on its own.

**`getSize`'s static is the room *above* the card, not beneath it.** It writes
`ascent = -(height + G)` with `descent = 0`, so the line reaches that far above the baseline and
no distance at all below it, and `draw` then translates to `bottom - height` — which puts `G`, a
flat 12dp, between the card and whatever is above. Answering it to nothing for the smallest shape
read as a gap being removed from under a picture and was in fact the padding over the row of
them, which on a device sat hard against the last line of the words. Nothing is hooked there any
more.

**A row of pictures wraps, because what separates them is a space.** The smallest shape writes
one line break in front of the first picture and an ordinary space between the rest, and a space
is where the line breaker is allowed to break — so a column too narrow for the row simply carries
it onto a second line, with every picture still inside the bubble. Measured on a four-link post
at three widths: four on one line at 1080px, two and two at `wm size 420x1100` with
`wm density 320`, and one per line at `wm density 560`, which leaves a column of about 280px
against a picture of 217px. Shrinking the display is the way to test this, since a deeply nested
comment is the only thing that produces such a column naturally and is awkward to find on demand.
The one case that would overflow is a column narrower than a single picture, which at 56dp cannot
happen anywhere in Sync.

**The card draws its own icon where it has no picture, and the smaller shapes must too.** It
keeps two, built and tinted in the constructor — `outline_link_24` while there is still something
to wait for, and `file_image_remove_outline` once Glide has failed — and centres one of them at
36dp over the panel, choosing between them on its single `iget-boolean`. They are the only
`Drawable`s `draw` reads besides the picture itself, which is how the patch finds them; the
branch falls through to the first of the two, so that is the one shown while the flag is false. A
shape of ours drawing a bare panel instead reads as the patches having broken something, which is
how it was reported.

**The crossed-out picture is never drawn now, in any shape, and a failure is tried twice more
first.** A reader took the crossed-out picture for something broken, where it only meant the page
offered no picture. So the card's `iget-boolean` is answered with `const/4 0` in place (same
register, no branch moves) and the link stays, and only the link is handed to the smaller shapes.
Sync asks Glide once and treats the first `onLoadFailed` as final. That is the card's one
`(Drawable)V` that writes the flag, and `WebsitePreviews.tryAgain` is asked at its index 0. The
retry is Sync's own request: the straight run of calls in `Loc/c;->o` after the card is told its
`TextView` (context, `Glide.with`, `load(h())`, priority, `override(l(), e())`, `centerCrop`,
`into(card)`) is copied by the patch into a `run()` on the card, and the card is made a
`Runnable`. So no Glide member is ever written down, and the extension posts the card with no
stub. Count tries **per card, not per address**. Sync builds a body's text several times as a
thread settles, each build makes its own cards, and counted by address they used up one another's
tries in under two seconds.

**`WebsitePreviewImagePatch` used to remember a failed read as "names no picture", which made any
retry useless.** With the connection dropped as a post opened, every later try was answered from
its memory without the page being asked. It now remembers an answer only for a page it actually
read. To test the recovery, clear `cache/newGlideCache` (Sync's Glide disk cache, which an
interceptor never sees past). Open the feed, `svc wifi disable` and `svc data disable`, tap the
post so its body is drawn from the cache, then enable both again within a second or so. The
GitHub previews on r/selfhosted `1yfbd3w` failed twice and drew their pictures on the 1.5s retry;
its Wikipedia link, which names no picture, gave up after three tries and stayed a link.

**Sync's own picture row is what the rows are modelled on, and it cannot be borrowed.** `Lnb/d;`
is the span Sync draws for a link straight to a picture — a 56dp thumbnail with the left corners
rounded, the address beside it, a bubble behind the line — which is exactly the shape issue #64
asked for. Its size is settled in two places, one of them the Glide request `Loc/c;->o` makes for
it (`override(56dp, 56dp)`, `CenterCrop`, `RoundedCorners(12,0,0,12)`), so bending it to a second
size would bend Sync's own picture rows with it. The card's own drawing is stood in for instead,
since the card is only ever built for a website preview.

**Everything the drawing needs is handed over from smali, not read by reflection.** The card's
fields are private and named by the minifier, so the patch finds each by what the card does with
it — the picture is the only `Drawable` it is *handed*, the height is the `iput` after the one
`float-to-int`, the card's colour is the field read just before the first `Paint.setColor`, the
text colour is the field written from `getCurrentTextColor`, and the two stand-in icons are the
only other `Drawable`s the drawing reads — and injects an `iget` per field in front of the call. `draw`'s nine arguments are contiguous, so they go as one
`invoke-static/range { p1 .. p9 }`.

**`this` is not an object yet at index 0 of a constructor.** Handing `p0` to an extension method
declared as taking `Ljava/lang/Object;` there is a class that will not verify —
`register v4 has type Uninitialized This Reference: nb.h but expected Reference
java.lang.Object` — and it takes the app down the first time a body holding a link is drawn, with
nothing said at patch time. Inject after the superclass constructor instead; nothing can branch
over index 1 either, since the instruction in front of it is that call.

**The parse writes a line break in front of everything it lays out, and it is one instruction.**
`Lnc/d;->c()` finishes by walking the `Lnc/b;` list — preview cards, Sync's own picture rows, its
icons — appending `"\n"` and then the object-replacement character with the span over it. So a
preview meant to read as part of the paragraph is a column down the left of it until that break
is answered, and it must be answered **per thing laid out** rather than wholesale, because every
one of Sync's own spans in that same list wants its own line. What the loop is holding is cast a
few instructions earlier, so the class of the thing being laid out is to hand.

**A value a reader has stored outlives the build that wrote it.** The shapes are read by name,
and a value left behind by a shelved way of doing this — the percentages the first go offered —
read as "not a card" and drew a picture the height of the whole card. Anything unrecognised is
Sync's own card.

Everything about that class is the minifier's — single-letter fields and methods, and the width
is an ordinary `int` — so `github.com` is the only thing to fingerprint on, narrowed by the class
extending `ReplacementSpan` so that it is the card being asked and not something else that
mentions the host.

**A `LineHeightSpan` must say a floor, not a subtraction, and `setText` is why.**
`TextView.setText` hands a `Spanned` to `TextUtils.stringOrSpannedString`, which wraps it in a
`SpannedString` of its own — so the text read back afterwards is never the object that was handed
over, and a guard asking "have I already given *this* text room" can never match. A span that
subtracts from `metrics.ascent` is then laid over the same words again on every bind, and each
one subtracts again: a post body carrying four reference markers came out with gaps between its
lines several times the height of the text, growing every time the row was reused. Ask for a
floor instead — `metrics.ascent = min(metrics.ascent, wanted)` — so saying it twice says what
saying it once said, and ask the *text* whether it already carries the span rather than keeping a
note beside the view, since the wrap copies the spans across.

**`getLayout()` answers at that moment and what it answers is wrong.** Asked, from inside a
`post()` on the view, which line each of a post body's three reference markers sat on, it said
the first for all three — so a span meant for one line was laid across the whole paragraph. What
is certainly on the line with nothing above it is what the text *opens with*, so `start == 0` is
the question to ask.

**Turning on a setting nobody could reach before is how a patch's own bug surfaces.** This one
shipped in v1.17.0-dev.5 and was reported on issue #64 as `Show website previews` misbehaving
when a comment thread is collapsed and opened. It is not the previews: a preview marks each link
with a superscript number, which is the first time a *post body* carries one, and collapsing a
thread is simply what binds the row again. **The control build settles it** — every patch but
`Make room for a superscript`, same post, same settings — and the body there is drawn tight and
correct. Measure the line bands rather than diffing the screenshots: the fix shifts everything
down by a few pixels, so a pixel diff says 20% differ either way, while the gaps between text
lines read `16, 15, 8, 7, 50, …` for the control, `106, 150, 196` for the broken build, and the
control's own numbers again once it is fixed.

**And what is left of it did not reproduce here, measured against the reporter's own settings and
the reporter's own post.** Their backup was written into the per-account file whole — 348 keys,
including `sync_up_website_preview_size=wide_row`, `ultra_website_previews=true`,
`sync_up_inline_comment_media=true`, `comments_body_space=1.05` and `ui_mode_new=5` (Slides) —
and the post from the video opened by its id. Five collapse-and-open cycles on a comment below the
body, ten taps as fast as `input` will send them, and a full scroll to the end of the thread and
back, all with the body's two preview rows on the screen: the panels measured `667-897` and
`929-1159`, 231px each at 88dp on a 2.625 density, before and after, byte for byte. The same on a
comment carrying a preview of its own. So whatever is left is not reached by collapsing a thread
with the previews on, and the next step is a recording from the reporter rather than another go
here.

**What a thread does under rapid collapsing is broken, and it is Sync's own.** Thirty
collapse-and-open pairs sent as fast as `adb shell input tap` will send them leave the comment
collapsed with a screen-high blank where the rest of the thread was, and scrolling away and back
does not repair it. That is the nearest thing to the report seen here — and a **control build
carrying only `Spoof client` and `Enable Android debugging`**, which draws no preview at all and
has no superscript room, does exactly the same thing on the same thread with the same script. So
it is the app's own collapse racing itself, not anything this bundle draws, and a reader who taps
quickly can reach it with the patches nowhere in sight.

Measured against the slow case for contrast: six collapse-and-open cycles with a second between
them, on four threads whose comments carry links — AskHistorians, r/programming, r/wikipedia and
the r/selfhosted megathread — changed **not one pixel**, previews and all, and neither did
scrolling the thread away and back afterwards.

**A tap at the left margin of a comment lands on the post itself in a link post**, which opens
the browser and makes the whole screen differ. One of the four threads read as a dramatic
regression for exactly that reason. Look at the capture before believing a diff.

**A preview row's picture reads as spilling out of its panel in a scaled-down screenshot and does
not.** The og image is cropped square and the crop is close enough to the panel's edge that a
thumbnail makes the two look like different boxes. Read the colour bands at full size — the
picture and the panel both run `667-897` — rather than believing a shrunk capture.

**ML Kit's language identification is a module Play services downloads on first use**, and the
emulator here (a `google_apis` image, no Play Store) never gets it: `ZappDownloader: No successful
Zapp module downloads`, with or without a proxy. A phone without Play services is the same. So
`OnDeviceTranslator.languageOf` answers `und` where the identifier is not there rather than
throwing, and through DeepL or Google Cloud the text is sent with no language and `Detected`
keeps what the service says it found (`detected_source_language`, `detectedSourceLanguage`) for
the line under the author. On-device translation still stops at a language it cannot tell.

### The search panel, and opening what is typed into it

**Sync already opened a link from search, half way.** `Leb/g;->n(Lh7/f0;)V` rebuilds the panel's
results on every keystroke (it is the only thing that logs `Subs changed!!!!`), and its Actions
section is one `query.startsWith("https://")`: yes builds a single `open-url###<query>` row
(`d7.d.e`), which `SearchItemHolder.g` draws as *Open link*; no builds the *Open u/* and *Open r/*
pair. A tapped row reaches `VerticalPostsFragment.onSubredditSelected`, which hands the address to
`Ly7/b;->b` — the same method a link tapped in a comment goes through, and the one the mirrors
hook at index 0. So anything recognised as an address only has to be keyed as that row, and
Instagram, X, Imgur, and Reddit all follow from Sync's own dispatch.

**The button and the keyboard do not go through the rows.** The big *Search all* button is
`SearchOptionsSection$SearchOptionsHolder.bind()`, which knows nothing of the query and posts
`q7.a` (all) or `q7.b` (this subreddit) on Sync's event bus; the keyboard's search key posts the
same two. They arrive at `submitSearch`/`submitSearchAll` on `SubredditsBottomSheetFragment` (the
sheet Explore opens, phone and tablet alike) and on `DrawerEditText` (the drawer's own field).
The names survive because the bus finds them by annotation. Each reads the field, trims it, and
asks `wc.m.a` whether it is empty, and the answer register of that question is free in front of
it — which is where `openLinksFromSearchPatch` asks first. Its `isLink` stands in for the
`startsWith` and keeps the query it was asked about; `bind()` is run again on every keystroke, so
reading that query there is enough to have the button say *Open URL* and go back to *Search all*.

**What counts as an address is deliberately narrow**, since a wrong yes is a search the reader
cannot run: nothing with a space in it, a Reddit path only from `r/`, `u/`, `user/` or
`comments/`, and a host with no path only where its ending is a common one. `SearchLinksTest`
holds both lists.

**Turned off, every answer is Sync's own, and each is decided separately.** The switch is
`sync_up_search_links`, in a category of its own straight after Sync's *Search* one on
`cat_history` — the only screen where Sync keeps a setting about its search panel, and one of the
twenty-five its settings search reaches. Off, `isLink` answers `query.startsWith(prefix)` with
the prefix Sync passed, `openRowFor` builds exactly what `d7.d.e` builds, `rowSays` says *Open
link*, and the button and the keyboard search. It is read on every call, so a change applies the
next time a key is typed, with no restart. Measured both ways on a device, and through a backup
written with it off and restored over it on.

**`exec-out` does not carry stdin**, so `adb exec-out run-as <pkg> sh -c 'tar xf -' < x.tar` waits
for ever. Push the tar to `/data/local/tmp` with `chmod 644` and extract it from there. And
**the emulator refuses an install below about a tenth free** as
`INSTALL_FAILED_INSUFFICIENT_STORAGE` with 400 MB still available; `pm trim-caches` and clearing
Chrome freed almost nothing, while saving the test copy's data, uninstalling it, installing, and
putting the data back worked.

### Sync opens its settings at a row from a link, and the documentation site uses it

**`sync-settings://<screen>-<key>` is Sync's own**, and `PreferencesActivity` is exported for it
as `BROWSABLE`, so a tap in a phone's browser opens Sync on that screen, scrolled to the row and
highlighted. `onCreate` strips the scheme, splits on `-`, and hands the number and the key to
`PreferenceWrapperFragment.F3(I, String)`, which keeps the key in its one `String` field. Each of
Sync's screens is then built by a static factory taking that key (`pa.o0.f4(String)` and the
rest), which puts it under `pa.d.B0` with `setArguments`, and the base class's loader `t3` reads
it back and scrolls. The screen numbers are the `@integer/` resources the rows leading to each
screen name: `GENERAL` 5, `IMAGES` 10, `COMMENTS` 3 (Comment options), `COMMENT_VIEW_OPTIONS` 26
(Comments), `POST_VIEW_OPTIONS` 14, and ours from 8000 (`SYNC_UP_GLASS` 8600, and so on).

**A screen of ours was built with no key, so it opened at the top.** `answerTheScreenLookupWith`
now reads the wrapper's key and hands it to `LinkedRow.given`, which puts it under `pa.d.B0` as
Sync's factories do; `t3` does the rest. The lookup method has one register of its own, so the
key is read into the screen's number, which nothing needs once the screen is had. Measured on a
device: Glass, Expressive, and Rimgo (two pages deep) each open scrolled to the row, highlighted.

**The documentation site** (`docs/site/`) is generated: `generate.py` writes a page per patch
from `docs/patches/<slug>.md`, and each page's settings are drawn from `docs/settings-list.json`,
which `settings_from_apk.py` reads out of a patched APK beside stock Sync (Sync's own rows are
kept only where a patch makes them reachable). Each row carries its `sync-settings://` link,
shown on a phone as an *Open in Sync* button. `test/check_docs.py` keeps the pages, the paths,
and the list in step.

### The documentation's screenshots are taken in a made-up Reddit, through a proxy

**Android ignores a certificate a user installs for an app targeting API 24 or later, so the
certificate goes inside the app.** `docs/sample-data/` is a second, tiny bundle that is never
released, with one patch, *Trust the sample data proxy*: it writes mitmproxy's certificate as a
raw resource and a network security config naming it beside the system's, with cleartext still
allowed (Sync declares no config, only `usesCleartextTraffic`, which a config replaces). Sync then
talks to `docs/sample-data/proxy/sample_reddit.py`, which answers every request from
`world/world.yml` and refuses everything else, with `connection_strategy=lazy` and
`upstream_cert=false` so nothing ever reaches a real server. Measured: Sync's own requests,
Firebase's included, were all answered; other apps' traffic was refused, as it should be.

That beats hooking okhttp because it catches everything: Volley, Glide, ExoPlayer, the WebView,
and every `HttpURLConnection` of ours. The screenshot copy is a clone,
`com.laurencedawson.reddit_sync.docs`, so the test copy's account is never touched.
`docs/sample-data/capture.py` writes each shot's settings (from the page's `capture:` or
`compare:` front matter) over a slate with every shot's keys taken out, opens the screen, and
keeps the crop. Three things that cost a round: a bare `https://www.reddit.com/` is not an
address Sync claims, so Android hands it to Chrome (use `open: feed`); the first answers from a
proxy just started are slow (a warm-up opening comes first); and a shot inherited the last
shot's settings until every key any shot sets was cleared before each.

**A shot is taken when the screen has finished loading, not on a timer.** CI's emulator renders in
software and is several times slower, and timed shots came out with spinners, blank pictures, and
taps landing on whatever was there for the moment. The sample proxy touches
`docs/sample-data/build/last-request` on every request; the extension's `LoadingState`, the
outermost interceptor, logs `loading: idle` and `loading: busy` in debug mode only (nothing waiting
on an answer and no refresh or viewer spinner for a second), and `capture.py` turns debug logging
on and waits for both after opening a screen, before every tap, swipe, or gesture, and again
before the picture if anything was asked for while it settled. **Never wait between the moves of
a held gesture**: a gap after `DOWN` is read as a long press and opens the post's menu. Prefer
`tap: <words>` or `tap-id:` to coordinates, which shift as pictures arrive. Tablet shots wait until
`dumpsys window displays` reports the new size, since Sync decides on two panes as its screen is
built. **The unfolded size is all but square**, and Sync (targeting API 33) is handed the height
left after the system bars, so one emulator reads it as landscape and CI's as portrait, where
Sync draws one pane; tablet shots turn on *Dual pane (portrait)* so they have two either way.
`SAMPLE_PROXY_DELAY=<seconds>` slows every answer, to try a shot against a world as slow as
CI's.

**The screenshot copy is signed in as `sample_reader`, without signing in.** Sync counts an
account as signed in where the app-wide settings hold a `refresh_token`
(`AccountSingleton.j(Context)`), and `PlainSubredditChipGroup` hides its *Join* and *Flairs*
chips otherwise, which is why the flair list could not be shot at first. `capture.py` writes
`username` and `refresh_token` into the app-wide file for every shot, and the proxy answers
`/api/v1/me` and the rest. Nothing sets up a settings file of the account's own (`t7.z.i()`
stays false), so the settings each shot writes into the app-wide file are still the ones read.

**Its pictures and videos are real, public domain or CC0, from Wikimedia Commons**, kept in
`docs/sample-data/media/` with a row each in `CREDITS.md`; nothing AI-made and nothing under a
license that asks more. Wikimedia refuses an automated download without a contact in the
User-Agent (`SyncUpDocs/1.0 (<the repository's address>)` is what worked), and Blender's server
refuses scripted downloads of its films outright, which is why the clips are from Commons.

### The settings search reaches twenty-five screens, and rows on any other cannot be found

**Searching the settings is not a search of the settings.** `Lpa/o1;` is the fragment that holds
it, and `C3` names **exactly twenty-five** screens as it is built, handing each to
`O3(xmlId, ArrayList)` — which loads that screen's XML, reads every row into a list of its own,
and takes the row off again. `S3(query)` then calls `L3(query, screenName, list, icon, screen,
dark)` once per list on every keystroke, matching `title.toLowerCase().contains(query)` and
**skipping anything with no title or no key**. A tapped result goes to
`PreferencesActivity.M0(screen, key)`, where `screen` is the integer a row leading there carries
— which is why a screen of ours can be navigated to at all.

The twenty-five, read off `C3` and resolved: `cat_ultra` (only when the copy is paid for),
`cat_general`, `cat_experimental`, `cat_animations`, `cat_tablet`, `cat_monet_advanced`, the six
`cat_post_*_view`, `cat_comment_view_customization`, `cat_awards`, `cat_posts`, `cat_comments`,
`cat_messaging`, `cat_images`, `cat_links`, `cat_history`, `cat_data`, `cat_filters`,
`cat_backup`, `cat_security`, and `cat_dark`. **`cat_other`, `cat_analytics`, `cat_root` and
`cat_developer` are not among them**, and neither is any screen this bundle writes — so the
client credentials, *Log out on exit*, the translation screen, both mirror screens and all five
redirect screens were unfindable, which reads exactly like a setting that was never added.
`settingsSearchPatch` names each of those screens once more in both places; `GatheredSettings.searchOn`
is how a patch asks for it, and every id is looked up by name on the device because a resource this
bundle adds has no id to compile against.

**`O3` only descends one level.** It walks the screen's top-level children and, for each
`PreferenceCategory`, that category's children — and no further. A row nested deeper is indexed
by nothing, so a sub-category is a row nobody can search for.

**Answer the `ultra_` filter per key, never as a blanket.** `N3` drops every key beginning
`ultra_` unless the copy is paid for, and `ultra_disabled*` always. Answering it wholesale was
tried and reverted: searching `cloud` then offered *Cloud backup now*, *Restore from cloud
backup* and *Remove cloud backup*, three rows taken out of the screen on purpose because the
servers are gone. What is answered instead is a named key at a time, generated from what each
patch declared it `unlocks`.

**And `N3` is handed a null key.** A `PreferenceCategory` carries none, so Sync's own
`StringUtils.startsWith` tolerating null is load bearing: an injected `key.equals("...")` threw
`NullPointerException` on the first category of the first screen indexed and **took the app down
the moment the search was opened**. Ask the constant, not the key.

**Three ways a device sweep of the search lies, all of which cost a round here.** The query is
echoed into the field, so grepping the dump for the title finds the *field* whenever the query
is the title — every "found" in the first two sweeps was that. `adb shell input text` is run
through the device's shell, so a query holding `'`, `(` or `)` is mangled and the search comes
back empty, which reads as a missing row. And the match is `contains`, so a query that is not
literally a substring of the title finds nothing — "media in comments" does not match *Show
media in a comment where it sits*. Read result rows below the search field, skip the `EditText`,
and build each query out of the title itself.

**A row offered for a setting of Sync's own must not write a default, or upgrading changes
behaviour.** `Show website previews` is the worked example. `ultra_website_previews` is Sync's
own key, declared in `cat_ultra.xml` with **`android:defaultValue="true"`** — but that screen is
hidden outright, so on an ordinary device the key is never written, and
`UltraFeatures.websitePreviewFor` reads it with a default of **false**. Previews are therefore
off unless something wrote the key.

Offering the switch somewhere reachable is what issue #64 asked for, and the trap is that a row
carrying `android:defaultValue` would be written by `setDefaultValues` the first time its screen
is inflated — turning previews **on** for everybody who upgrades, which is a behaviour change
nobody asked for and which looks exactly like the bug being reported. The row this bundle adds
therefore declares **no default at all**, so it draws what is stored and writes nothing.

Measured rather than reasoned: the key was absent before, the row was drawn on two screens, and
the key was still absent afterwards. The read in `websitePreviewFor` is byte-identical to
v1.16.0's, so an upgrade from 1.16.0 to 1.17.0 changes nothing about when a preview is drawn.

**And it belongs on `cat_links` under `Link styles`, not among the comment settings.** It first
went on `cat_comments`, which says the setting is about comments — and it is not: a post's own
body draws a card under every link in it just the same, measured on a post carrying six of them.
`Link styles` already holds Sync's `Expanded comment links` and `Expanded selftext links`, which
is this question asked about each of the two places, so the switch reads as the pair's
companion. Verified both ways on ordinary Reddit comments rather than on a mirrored post: cards
drawn with it on, none with it off, same thread and same links.

### Moderator features: measured, and deliberately not built

A patch adding the six moderator scopes was written, tried on a device and then **taken out
again**, because each thing it would unlock turned out to need work of its own well beyond the
scope. None of that is lost: what follows is everything that was established, so starting again
costs reading rather than measuring.

**Reddit grants thirty scopes and Sync asks for twenty-one.** `reddit.com/api/v1/scopes` is the
authoritative list, and it answers a browser-like or `Dalvik/2.1.0` User-Agent while refusing an
unadorned curl with 403. The nine Sync never asks for are `announcements`, `creddits`,
`livemanage`, `modmail`, `modnote`, `modothers`, `modself`, `modtraffic`, and `structuredstyles`.
Check any name against it before adding one: an unknown scope is refused on the authorize page,
which costs a reader their sign-in rather than a patch its fingerprint.

The list is one `const-string` in `Lw8/b;->d(Landroid/content/Context;)Ljava/lang/String;` —
`OAuthLoginHelper`, which holds two `(Context)String` methods, so the right one is found by the
scope list itself rather than by shape. It has to be **read off the app and added to** rather
than written down, since it is version dependent and the whole of it cannot be matched as a
fingerprint string anyway. A build adding scopes was confirmed on a device: every name appeared
on the authorize page, and the token exchange completed with the app working afterwards.

**Any scope change costs the reader a sign-out and sign-in**, because what an account has
permitted is settled when it is authorised and never revisited. That is the whole reason this
is expensive, and why adding scopes one feature at a time is worse than adding them together.

**Sync's Mod inbox is two rows that are not always there.** The Messages filter sheet is
`Lt9/w0;->A4()`, which counts to **8** where `Ld8/c;->e()` is true and to **6** where it is not,
handing each number to `Ld7/d;->n(I)` for its words: 0 `All`, 1 `Unread`, 2 `DMs`, 3 `Sent`,
4 `Comment replies`, 5 `Post replies`, 6 `Mentions`, 7 `Mod`, 8 `Mod unread`. So the two Mod rows
exist only for an account the app believes moderates something, and their absence reads exactly
like a build that dropped them.

`e()` is the size of the list `Ld8/c;` holds, loaded in its constructor from `user_moderated` in
the per-account settings file and written in exactly one place, `Ld8/c;->a(Lgb/q;)V`, whose only
caller is `CheckSubredditsJob`. That job runs on a launch and **overwrites whatever is there**,
so a value written into the file by hand is gone within half a minute.

**Sync never asks Reddit which subreddits the account moderates.** `La9/d;` requests
`subreddits/mine/subscriber?limit=100` and builds three lists out of that one listing — `Lo8/i;`
field `b` from `display_name`, `c` from `user_has_favorited` and **`d` from `user_is_moderator`**
— and `d` is the one handed to `Ld8/c;->a()`. `subreddits/mine/moderator` appears nowhere in the
app. So **moderating a subreddit is invisible to Sync until the account also subscribes to it**,
because the flag is only ever read off a subscription.

Measured end to end on a subreddit the account genuinely moderates but had not joined: the job
reported `Worker result SUCCESS` and wrote an empty set; joining through the app answered
`/api/subscribe` with `{}`; the next launch wrote the subreddit into `user_moderated` and put
`Mod` and `Mod unread` on the sheet. **An empty set after a successful run therefore says nothing
about whether the account moderates anything** — check what it is subscribed to first.

**Legacy modmail is empty where new modmail is not, so the `Mod` row is not the inbox it looks
like.** With the account moderating and subscribed, `Mod` asked `/message/moderator.json` and was
answered with **122 characters** — the empty listing — for a subreddit whose new modmail held a
conversation. Sync reads only the legacy endpoint, here and in `ModMessageJobService`, whose
`Ly8/h0;` is named `OAuthNewModMailRequest.java` but requests
`message/moderator/unread.json?mark=false` into `tbl_mod_mail` and raises a notification rather
than filling a screen. That job is gated by `Lz7/b;->h(Context)Z` on being signed in, on
`Ld8/c;->e()`, and on `message_mod_mail` — a row in `res/xml-v26/cat_messaging.xml` titled
*Check for mod mail (notifications)*, `android:defaultValue="false"`. Nothing in the app calls
`api/mod/conversations`, so a message sent through current modmail cannot appear anywhere in
Sync.

**A moderator invitation cannot be accepted inside Sync at all.** It arrives as an ordinary
message whose overflow menu offers only Reply, Profile, Block, and Delete, and the *Accept the
invitation* link in the body is a reddit.com address, which `LinkHelper` opens as a post rather
than letting it out to a browser. Accepting needs `api/accept_moderator_invite` and therefore
`modself`.

So a worthwhile moderator feature is at least three things at once — the scopes and their
re-login, a screen reading `api/mod/conversations`, and something to accept an invitation — and
the subscription quirk above means even the rows Sync already has behave in a way readers will
report as a bug. Weigh that before starting again.

**What an interceptor can scrape off the wire is `Basic <client id>`, not the account's token.**
Reddit answers a *read* with it, so the subreddit banner fetches perfectly and nothing looks
wrong, and it is easy to conclude the header is good for anything. A *write* as the account is
refused, because it names the app rather than the reader. The token is written down in plain form
in exactly one place — `Lcom/laurencedawson/reddit_sync/singleton/a;->e(String)HashMap`, a public
static whose one parameter is the token and which builds `Authorization: bearer <token>` (note
the lower case and the trailing space). `redditCredentialsPatch` takes it from there, and
`RedditCredentials.asTheReader()` is what anything writing must use; `authorization()` falls back
to the scraped header and is for reads only.

**A poll is in the API in full, and casting a vote is not.** `poll_data` sits on the post beside
everything else — `options` with an `id`, `text` and `vote_count` each, `total_vote_count`,
`user_selection` and `voting_end_timestamp` in milliseconds — and the whole of Sync holds no such
string, so a poll arrives as a self post whose `selftext` is usually empty and is drawn as
nothing. Reading it is therefore the whole of the work. **Voting is not reachable**: PRAW's
endpoint table, which is the fullest map of the public API there is, carries `api/submit_poll_post`
for making a poll and `api/vote/` for the arrows beside a post, and nothing whatever for choosing
an option. That lives on Reddit's private GraphQL, which wants the official app's credentials.
Do not go looking again.

**Reddit keeps the counts back rather than sending nought.** A running poll answers with no
`vote_count` key at all until the reader has voted or it has closed, so the absence is the
signal and a sum of zeroes is not. Measured on the same two posts: a poll closing in three days
gave no counts, and one that closed in November 2025 gave all six.

**`reddit.com/poll/` is all but the one link shape Sync lets out of the app.** `LinkHelper`
(`Ly7/b;->c`) keeps exactly two escapes — a `reddit.com/link/…/video/` address and
`reddit.com/poll/` — and nothing else. It tests for them by name and hands them to `Ly7/a;->W`,
which opens a Custom Tab — the escape Sync keeps
for a post it cannot draw, and what Reddit's own `[View Poll](...)` in the body relies on.
Everything else carrying `reddit.com` is opened as a post *inside* Sync, and that includes
`sh.reddit.com`, since the test is `contains`.

**`/poll/<id>` is not only for polls.** Reddit answers it with a 301 to `/comments/<id>` whatever
the post is — checked against two interactive posts that have no poll in them. So it is the way
to hand a reader *any* post in a browser from inside Sync, and `interactive/InteractivePosts`
uses it for that. An address that says poll and lands on a game is ugly; a permalink that reopens
the post the reader is already on is broken. **Do not tidy one into the other.** A link of ours to the thread by permalink therefore
reopened the post the reader was already on, which on a device is indistinguishable from a tap
that did nothing — measured, and the reason the poll block links the way Reddit does rather than
the way the fallback text for an interactive post does.

**The body is built three times over in `PostParserHelper.a`,** once per kind of post it knows,
each as the pair `const-string "selftext_processed"` then `ContentValues.put`. The method runs to
4835 instructions across 37 registers and reuses them freely, so the only safe place to read
either the values or the body is off that `put` itself. `_id` is written at instruction 22, from
the JSON's `id`, so it is there to key on by the time any body is stored — which is what makes a
poll recorded at the top of the method findable at the bottom, and survives the method calling
*itself* for a crosspost.

**A crossposted gallery was drawn with no picture, because Sync asks the original first.**
Reddit puts `gallery_data` and `media_metadata` only on the copy of the original under
`crosspost_parent_list`; the crosspost itself has none, a `thumbnail` of `default`, and a `url`
of `reddit.com/gallery/<original>`. `PostParserHelper` (`Lc9/c;`) reads that copy's `is_gallery`
first and, where it is true, writes `sync_type` 6 with the original's thread `?is_gallery=true`
and no `preview_url`, skipping its ordinary gallery path, which reads the post's *own*
`is_gallery` and stores the first picture as type 10. `crosspostGalleriesPatch` copies the
gallery onto the crosspost and answers the copy's `is_gallery` false, so the ordinary path runs.
Rows already cached stay type 6 until the feed is fetched again, which reads as the fix not
working. `tbl_posts.sync_type` beside `post_cross_link` says which path a row took.

**A call written against `pN` is refused where one against `vN` is not.** `addInstructions(0,
"invoke-static { p2 }, ...")` on that method died as `NoSuchElementException: Collection is empty`
from `InlineSmaliCompiler.compile`, the same failure the array note below describes, in a method
that takes no array. Anchoring on the instruction that reads the value into a `v` register and
using that register works. Prefer it anyway: it proves what the register holds.

**`adb install -r` can answer nothing and change nothing.** A reinstall over a running app printed
`Performing Streamed Install` with no `Success`, exited zero, and left the old APK in place — and
two rounds were then spent "fixing" text that was never on the device. `pm path` even reported the
same directory. Compare `md5sum` of the built APK against the installed one before believing a
measurement; the path changes on a real reinstall.

**Note that `android:dependency` is not an answer here.** It only keys off a checkbox, so a row
that should follow a list preference's value has to be turned on and off in code.

**A colour the app draws may be a literal in a layout rather than a colour resource.** The grey
the album overview puts behind each picture is `#FF444442`, and it is written straight into
`res/layout/fragment_image_grid_item.xml` as the background of the frame each one sits in.
Searching the resource table for it finds nothing — of 741 colour entries the 205 carrying a
literal hold `#ff424242` twice and nothing nearer — which is easy to read as "composed at draw
time" and is simply the wrong place to have looked. `aapt2 dump resources` lists the colours;
the layouts have to be unpacked and printed separately.

**The picture viewer draws a still in the subsampling view, not in the PhotoView, and neither
of the two obvious hooks reaches it.** `ImageViewerFragment` holds both — `mImageView`, a
`uk.co.senab.photoview.PhotoView` inside a drag layout, and `mSubsamplingImageView`, a
`com.davemorrissey.labs.subscaleview.SubsamplingScaleImageView`. Both libraries keep their own
names. A still goes to the subsampling one, which is handed a *file* and decodes it itself, so
there is no drawable to wrap: `PhotoView.setImageDrawable` was hooked first and never once ran,
measured with a log that fired unconditionally so that silence meant "not called".

**`setTileBackgroundColor` is not the way to colour behind it, however much it looks like it.**
Sync already calls it with white in `t4`, the library paints it behind every tile, and setting
it to red for every picture put not one red pixel on the screen. What does work is the view's
own background: the same red filled 8,099 of 8,192 sampled pixels. So the backdrop is a
`Drawable` set as the view's background which, on each draw, asks the view where the picture is
and fills only that — giving a matte the size of the picture that pans and zooms with it, rather
than a screen that changes colour.

Two details of that view, both found the hard way: **`sourceToViewRect` is private** while
`sourceToViewCoord(float, float)` is public, so the two corners are mapped instead of the
rectangle; and **`ImageSource.getUri()` is `protected`**, so it is read by reflection rather
than through a stub — a call written against a stub compiles and then throws at run time, which
is the failure this repository has paid for more than once.

**And the gallery's pager cannot be driven by an ordinary swipe.** `adb shell input swipe` along
the middle pans the zoomable picture, a slow one is read as the swipe-back and dismisses the
viewer, and the chrome auto-hides so the `1 / 3` indicator is usually not in the capture to
check against. Three measurements were taken of "image 2" that were image 1 before the
indicator was read. Confirm the page before believing a capture of it.

**A see-through window at the root of a task shows the wallpaper, and Sync asks for one for
the whole time a screen is visible.** `BaseMaterialDragActivity.onPostResume` posts a runnable
that calls `wc.n.b` -> `wc.n.c` (convertToTranslucent) and `onStop` calls `I0` -> `wc.n.a`
(convertFromTranslucent), so a window carries translucency for its entire visible life rather
than only while a drag is in flight; `CommentsActivity.startingDrag` asks again on the drag
itself. That is right for a post drawn over the feed, which is in the same task — the feed is
what shows through. **A subreddit held in the search panel is started in a task of its own**,
though, and a see-through window at the root of a task has nothing behind it but whatever the
system is compositing: the home screen, or another task. Reported as the wallpaper appearing for
a frame or two while a post was opening, and as "a completely different window" the rest of the
time.

It is this bundle's to answer because `swipeBackPatch` is what makes the request land at all —
Sync's own hidden call stopped working, so stock is opaque everywhere. Measured with
`dumpsys activity activities`, reading `mOccludesParent` per `ActivityRecord`, which says
outright whether a window is see-through **at rest** with no drag anywhere near it:

| build | `CasualActivity` |
| --- | --- |
| patch on | `occludesParent=false` |
| patch off | `occludesParent=true` |
| patch on, declining a task root | `occludesParent=true`, with the post over it still `false` |

**Note the separate task is Sync's own** — the control build puts that screen in its own task
too — so the task is not the thing to change.

**Declining every task root took the swipe back's transparency with it**, which is the case the
window is see-through *for*: held in the search panel, the subreddit's task is started directly
over the feed's, so the feed is what shows through as it is swiped away. It is the same window
in the same state both times; what differs is what the compositor has beneath it, and that only
changes when **the whole app leaves the screen**. So a task root is see-through where it was
opened over another task of ours and the app has not been off the screen since.
`SwipeBack.Watcher` is an `ActivityLifecycleCallbacks` registered at index 0 of
`RedditApplication.onCreate`, which is before any activity exists: a window created while
another of ours was in front, not finishing, and in a different task, notes its task id, and the
started count reaching nought clears every note.

Three things about choosing those signals:

- **Not focus.** Every one of Sync's sheets and menus, any dialog and the notification shade take
  focus without anything beneath changing, so a focus rule turns a subreddit opaque the first
  time its menu is opened.
- **Not the window's own stop.** An opaque screen of Sync's over the subreddit stops it while
  the feed stays beneath it; measured by opening Settings over one and closing it again, after
  which it was still `occludesParent=false` with the feed `visibleRequested=true`.
- **Not a rotation or a fold.** Rebuilding stops every activity, so an app with one window on
  the screen passes through having none; `isChangingConfigurations()` exempts it, and the note
  is keyed by task id because the task survives the rebuild and the activity does not. Measured
  through two rotations: the window was rebuilt each time and stayed see-through.

`HomeActivity` handing over to the feed is the reason for the "not finishing" test: it finishes
itself as it starts `MainActivity`, which would otherwise be noted as opened over ours with the
launcher about to be beneath it. Anything the watcher cannot see — a process rebuilt after
being killed, a window opened from outside — is opaque, which is what the fix was before. Note
that **a subreddit opened from an outside link is not a task root at all**: it opens inside the
feed's own task, measured, and is see-through over the feed like any post.

Measured, `occludesParent` for `CasualActivity`: `false` opened from the panel, `true` after
home and back through recents with the log saying the note was cleared, `false` through two
rotations, `false` after Settings over it, and mid-swipe the feed's own window, rail and all, is
what is revealed.

**Every change of translucency is a window transition, and two of Sync's landed on the ones
that open and close screens.** Turn on the window manager's own log —
`adb shell wm logging enable-text WM_DEBUG_WINDOW_TRANSITIONS`, which works on the `user` emulator
image — and every `setTranslucent` shows up as a `TO_BACK` or `TO_FRONT` of the task beneath.
Measured opening posts from a subreddit held in the search panel:

- **Sync makes a window opaque just before it starts another screen** (`Ly7/a;->c0` calls
  `BaseMaterialDragActivity.I0`) **and just before it closes** (`finish` calls `wc.n.a`, then
  finishes on the next frame). That `TO_BACK` was still animating when the new screen was asked
  for, so the open or close was collected into it and never had a transition of its own: three
  opens in five, and one close in eight. A post then arrived see-through over a feed sliding
  away. Both requests are now declined, noted from a call injected just before each, and the
  window is made opaque in `onStop`, behind whatever covered it.
- **A screen makes itself see-through 280ms after it resumes**, from `onPostResume`, while its
  own entry is still animating. The shell **merged** that `TO_FRONT` into the `OPEN`, which ended
  100ms in where it takes 450. Seen from the other side, a subreddit coming back made itself
  see-through 6ms after the reader had tapped a picture, and the main feed slid across the
  screen as the viewer opened. The request is now held until `onEnterAnimationComplete`, which
  the patch adds to `BaseMaterialDragActivity` since none of Sync's screens override it. **Only a
  window that has just been created is told its entry is over**; one coming back is not, so it
  waits 650ms, and a pause drops whatever it was owed.

After both: ten opens and ten closes each had a transition of their own, nothing merged, and
the swipe still shows the feed behind a post and the main feed behind a subreddit. Note that a
drag from the very edge of the screen is Android's own back gesture, not Sync's, so a test drag
has to start a little way in.

**The flash itself could not be reproduced here in eleven tries**, scripted through the reported
sequence with `screenrecord` at 30fps and every frame compared against a capture of the home
screen. `mOccludesParent` is what settled it instead: the state that allows the flash is
measurable at rest, where the flash is a race that needs the compositor to be caught out. Prefer
asking the window manager what a window *is* over trying to catch what it momentarily *draws*.

**Sync's gates are shut where there is no column to draw into, and forcing them open leaves a
bare object-replacement character on the screen.** `Lnc/d;->e` asks `Lnc/a;->b` and then
`inlineImagePreviews` before it will lay anything out beside a link, and
`inlineCommentMediaPatch` answers both so that its own widened test is the one that decides.
Both are shut in a **link post's body**, which is drawn with an option set carrying **no width at
all** — so Sync built its own picture row into a column of zero width, the row drew nothing, and
what was left was the `￼` the row was to be laid over. Two of them at the end of a post, which
is issue #67. Measured: the links that showed boxes were handed `width=0`, the same links in a
comment and in a self post's body were handed `996`. `roomToDraw` is the whole of the fix, and
it only ever withholds this bundle's own widening — Sync's own yes is passed through, so nothing
Sync would have drawn is taken away.

**A bare `￼` means no `ReplacementSpan` covered it, not a span that drew nothing.** The layout
loop always lays `Lnc/b$a;->a` over that character, so a visible box says the item was gathered
and its span never drew — which is a different fault from a picture that fails to load, where
the row still draws its bubble. Worth knowing which of the two is being looked at before
reading any further.

**The settings toggle is the cheapest bisect there is.** One tap turned the boxes on and off,
which localised this to a single patch in one round after a day of not reproducing it; what
settled the branch afterwards was logging both decisions at once — `wanted=true canDraw=false
width=0` named the condition outright. Note that the reproduction needs a post whose *body*
carries a bare `i.redd.it` image link, since that is what makes Sync reach the block at all.

**A website preview is drawn in a self post's body and not in a link post's, and that is
Sync's own.** It reads as a patch that has stopped working — a post full of links and not one
card — so it is worth knowing where the gate is. `Lnc/d;->e` asks `wc.q.a(url)` first, which is
the setting and Sync's own filter of hosts and endings, and then asks the option set the body is
being drawn with: `Lnc/a;->a` and a width in `Lnc/a;->e`. A link post's body is drawn with an
option set that says no, and no marker is appended either.

Measured rather than read, by swapping one post's `selftext` in the interceptor for two links —
the same address bare and with words — and logging what `websitePreviewFor` answered. On
r/wikipedia's link post both answered `worth=true` and neither drew a card or a superscript
marker; on r/technology's self post the identical pair drew both. So the address, the setting
and the markdown shape were all cleared, and only the kind of post was left. **A worded
markdown link previews exactly as a bare address does** — that was the other hypothesis and it
is wrong.

**Sync's markdown mishandles a backslash escape inside `^( … )` and nowhere else.** Measured
one shape per line of one post's words, by swapping a post's `selftext` in the interceptor for a
battery and reading the view's own text back:

| written | drawn |
| --- | --- |
| `^(\[2\])` | `\2])` — the `[` eaten, the `\` kept, the `)` leaked |
| `[^(\[2\])](url)` | `\2])`, superscripted and linked |
| `\[2\]` | `[2]` |
| `[\[2\]](url)` | `[2]`, linked, **not** superscripted |
| `[^([2])](url)` | `[2]`, superscripted and linked — what a citation should look like |
| `[[2]](url)` | `[2]` |
| `[a \(b\) c](url)` | `a (b) c` |
| `^([2](url))` | the raw markdown, unparsed — a superscript *around* a link does not work |

So the correction is to take the backslash off a bracket that is inside a superscript, and
nothing else: `\*` unescaped would ask for emphasis where the writer asked for an asterisk, and
`\)` unescaped would end the superscript early. `superscriptBracketsPatch` is that one rule.

**The two rewrites have to agree about where a link's words end.** Taking the escape off a
citation's brackets leaves a *bare* `]` among the words, and `tappableLinksPatch` read the words
as "anything but a `]`" — so it stopped at the wrong one, failed to recognise the link, and
wrapped its address a second time, which is the same doubled address by another road. Markdown's
own rule is the one both follow now: the words end at the `]` that a `(` follows. The order
matters only in that the superscript rewrite runs first — on the response path the *innermost*
interceptor runs first, so the one added later is the one that sees the wire.

**A battery is how to settle what the app's markdown does.** Swapping one post's `selftext` for
a numbered list of shapes, in the interceptor and gated on that post's id, renders them all in
one run and `uiautomator dump` reads them back as characters. That is a `chore:` diagnostic and
is deleted once it has answered; it cost one round to get the escaping of the battery *itself*
wrong, so check that what reaches the device is `\[` and not `\\[`.

**`Rebuilding APK failed: Failed to decode res/...` is the temp filesystem being full, not a
resource fault.** It named `mtrl_navigation_bar_colored_item_tint.xml`, which nothing here
touches, and it was reproducible until a gigabyte of old APKs was taken off `/tmp` — a tmpfs on
this machine, which the scratch directory lives on. Each patched Sync is 70 MB, so a day's
builds fill it. Check `df -h /tmp` before believing a resource error.

**A link's words may carry an escaped bracket, and reading them as "anything but a bracket"
wraps the link a second time.** `tappableLinksPatch` matches a markdown link whole and puts it
back untouched, precisely so the address inside one is never also seen as a bare address — but
its run of link words stopped at the first `]`, and Wikipedia's citations arrive as
`[^(\[2\])](https://en.wikipedia.org/…)`, whose words are a Reddit superscript holding an
escaped `[2]`. The run therefore stopped *inside* the words, the link went unrecognised, and its
address was wrapped again: `[^(\[2\])]([https://…](https://…))`. Sync draws that as `,\2]))`
with the link's source gone, which reads as this bundle having eaten part of the sentence.

Three things about diagnosing it. **Sync mangles that citation on its own** — a control build
carrying only `Spoof client` renders `\2]) (en.wikipedia.org)`, so the `\2]` and the stray `)`
are Sync's handling of `^(` and `\[` inside link words and not ours; only the *missing source*
was. **Read the characters, not the screen**: `uiautomator dump` gives the view's own text, and
one `)` against ` (en.wikipedia.org)` is what named the fault, where the pixels only said
"weird". And **bisecting the options file is quick** — the three control patches plus half the
rest, five rounds over 52 patches, about four minutes each. `test/test_request_parsing.py` now
pins the shape; the words are read as a run of either an escape and what it escapes or any other
character that is not a bracket.

**Sharing and copying both go through `RedditHelper` (`Ld7/f;`)**, which is where an address
handed out can be changed. `u(Context, subject, url)` builds the SEND intent for a link — it is
the one that rebuilds a `v.redd.it` address, which is how to tell it from `t`, the one that
shares arbitrary text — and `a`, `b` and `c` put something on the clipboard, told apart by
whether they announce *URL copied to clipboard* or *Text copied to clipboard*. All five names
are the minifier's, so fingerprint them on those strings rather than on the names.

Anything hooked there runs on the thread that drew the menu, so it must not touch the network:
asking a Rimgo instance whether it is answering from one of these is a `NetworkOnMainThread`
away from taking the app down. Say what is already known instead. And change only a string that
is *wholly* an address — `a` and `b` carry comment text as readily as links.

**The navigation bar is a real menu, and the app settles what is on it exactly once.** There are
two of them and both keep their names: `SyncBottomNavigationView` extends Material's
`BottomNavigationView`, `SyncNavigationRailView` extends `NavigationRailView`, and both inherit
`NavigationBarView`, whose `g()` is `getMenu()` and is public, so an extension can reach the
items from outside Material's package. The bar inflates `res/menu/main_bottom_actions.xml` —
Posts, Actions, Explore, Inbox, as `menu_posts`, `menu_actions`, `menu_explore`,
`menu_messages` — and the rail takes `res/menu/main_rail.xml` through `app:menu` in
`activity_main_tablet.xml`, which is the same four plus `menu_settings`. `res/menu/main_bottom.xml`
is one of the shrinker's `<x/>` stubs and is not used by anything.

`MenuItem.setVisible` appears **twice in the whole of both classes**, both in the bar's
constructor: Actions unless `navigationBottomActions` is set, and Inbox while nobody is signed
in. The rail hides nothing at all, so in tablet mode the inbox item is there even signed out.
Nothing afterwards changes an item's visibility, which is what makes it safe to read the bar
once and treat that as what the app meant to draw.

The place to hook is the method that dresses the bar — the only one on either class that hands
Material a `ColorStateList`, which is how `bottomNavigationItemsPatch` finds it rather than by
its minified name. It runs as the bar is built, after the constructor's own hiding, and again
through `h()` whenever the theme or the settings change, and its single return is reached by
every path on both classes. In tablet mode **both** bars are built, so anything keyed on the
view has to expect two.

**A settings row of ours must not live inside one of Sync's categories.**
`PreferencesGeneralFragment.C3` hides the `drawer` and `bottom` categories whole when
`pa.d.S3()` says tablet mode, so rows added inside `bottom` vanish on a foldable — see
[Everything must be tried in tablet mode as well](#everything-must-be-tried-in-tablet-mode-as-well).
`bottomNavigationItemsSettingsPatch` builds a `PreferenceCategory` of its own, with a
`CategoryHeaderPreference app:categoryTitle=...` as Sync's own categories do, and inserts it as
the next sibling of `bottom` so it still reads as a continuation of it.

**The two bars do not draw the same four items in the same order.** The bottom bar inflates
Posts, Actions, Explore, Inbox; the rail inflates Posts, Explore, Inbox, Actions, Settings. So
nothing keyed on position may assume either order, and because both bars are dressed in tablet
mode, a diagnostic that does not name which bar it is reading alternates between them and looks
like a bug — an 81 case sweep reported one failure that was only the rail's line being read for
the bottom bar's.

**Material caps the items, and hiding one does not make room.** `BottomNavigationView.f()` is
`getMaxItemCount()` and answers **5**; the rail's answers **7**. The check is in
`NavigationBarMenu.a()` — `menu.size() + 1 > cap`, throwing `IllegalArgumentException` — and
`size()` counts every item in the menu whether the bar is drawing it or not. A bar that declares
four therefore has room for exactly one more however many are hidden. What gets past the cap is
*replacing* an item rather than adding one: an item already in the menu, given another name, icon
and meaning, costs nothing.

**One method answers a tap on either bar.** Both bars are their own `OnItemSelectedListener` and
both hand the item straight to `Lhc/a;->b(Context, ta.d, MenuItem)Z` — `NavigationViewHelper.java`,
which the build keeps, and the only method on that class taking three parameters. It compares the
id against six: `menu_posts`, `menu_messages`, `menu_explore`, `menu_search`, `menu_settings` and
`menu_actions` — note that **`menu_search` is in no menu at all** and `menu_settings` only on the
rail, so both are finished destinations nothing shows. Anything it does not recognise falls
through to `return false`, so an id of our own was already harmless before anything was injected.

Mind which way round Material reads that answer: the listener returning **true** is what makes
Material draw the item as the selected one, so a button that carries out an action rather than
going somewhere must answer **false**.

**The unread badge is built by id, from one method per bar.** `SyncBottomNavigationView.P()` and
`SyncNavigationRailView.Y()` — the only `()V` on either that asks `NavigationBarView.k(I)`
(`getOrCreateBadge`) — call it with `menu_messages`, then `L(true)`, `E(3)`,
`I(SizeHelper.c(4))`, `B(SizeHelper.c(3))`, `F(MessageCountHelper.a())`, `z(-42495)`, `A(-1)`, or
`o(id)` (`removeBadge`) where the count is not positive. The dressing method calls it, a message
arriving calls it, and the bar being attached calls it, so a correction appended to one path is
undone by the next: `bottomNavigationItemsPatch` stands in for the whole method instead and
reproduces those calls exactly. `getOrCreateBadge` is safe on an item the bar is not drawing — the
badge is simply attached to nothing — so it never has to be guarded.

**Leave the selected pill alone.** Material keeps the selected item **twice** — by id, which
draws the filled icon, and by position, which draws the pill — and reconciles the two only on a
real selection event. Any menu change can leave the position stale while the id stays right, and
a menu of ours changes whenever a row is turned over.

An attempt to control the pill cost four bug reports in a row and was taken out again. It had
been reasonable on the face of it: Sync marks a destination through `O(I)` on the bar and `X(I)`
on the rail, each eight instructions ending in `MenuItem.setChecked(true)`, and a button carrying
an action is not a screen. But neither of those runs at startup — Material's own `buildMenuView`
re-checks the item at the position it last had one, measured with the hook never once reached —
and a check cannot simply be removed, since every nav item is exclusive-checkable and
`setChecked(false)` on one of those *checks* it. What was shipped instead was a hidden item to
park the mark on, with `BottomNavigationView.f()` answered as 6 rather than 5 to make room for it.
On a device that produced a pill on the newly added button while the feed was still on Posts, a
pill that would not move when Posts was tapped, and a pill and a filled icon on different buttons
at once; tapping another destination and back repaired it every time, which is the tell that the
two halves had drifted apart.

So nothing here writes `setChecked`, adds an item for the mark, or touches the cap. What is left
is one static wrongness — replacing the first button leaves the pill on the replacement at
startup — and it is worth far less than the instability of trying to fix it. Fixing it properly
would mean writing `NavigationBarMenuView`'s remembered position directly, which is a private
member of an internal Material class.

**A setting of Sync's can be taken over, and hidden rather than removed.** `Show actions` under
Experimental writes `navigation_bottom_actions`, and that key appears as a string in exactly one
place — `SettingsSingleton.p`, which reads it into the cached `Settings` — while the field it
lands in, `navigationBottomActions`, is read in exactly one more: `SyncBottomNavigationView`'s
constructor. So the whole setting is one switch with one consumer, and
`bottomNavigationItemsPatch` answers it from a row of its own instead.

Two things make that safe to do. **Backup reads `SharedPreferences.getAll()`**, in
`PreferencesBackupFragment.i4()`, not the preference tree — so a row taken out of the XML does not
take its key out of a backup, and the key goes on travelling whatever happens to the row. And
`isPreferenceVisible` is in the resource table, so `app:isPreferenceVisible="false"` on the
element hides the row where it stands. Hiding beats removing: nothing in the app looks this one up
by name, so removing it would not have thrown, but a row still in the tree is a row anything
expecting it still finds — and taking rows out of a settings screen is what brought the Backup
screen down in v1.7.0.

Taking a setting over means writing it, not merely ignoring it: the bar's constructor reads it at
the next start, so a row saying one thing while the setting says another comes back as a bug a
restart later. It also means migrating — the row adopts whatever the setting already said the
first time it is read, or everyone who had turned it on silently loses it.

**Sync's actions are a numbered table with everything needed already in it.** `Lt7/b;` is
`ActionsManager.java`: `h(n)` is the name (carrying a `\n` where the sheet shows two lines),
`d(n)` the drawable id, `f(n)` whether the reader left it on under *Action visibility*, and
`ActionsBottomSheetFragment.w4(activity, manager, subreddit, n, null)` carries one out. Both
`h` and `d` answer a number they do not know by throwing `RuntimeException("Unknown action")`.
The numbering is in `patches/.../ui/SyncActions.kt`, shared by the floating button and the
navigation bar so the two cannot drift; it is read from the jump table, which runs the *reverse*
of the order the names appear in the code.

Those icons are safer than the ones a settings row wants: they are drawables Sync still draws
itself, so the resource shrinker left them whole, and Material tints a navigation item's icon from
the `ColorStateList` the bar is handed — so even one with a literal black fill follows the theme
on a bar, which it would not on a row.

**Menus are layouts, not lists.** The post overflow sheet is
`res/layout/dialog_bottom_post_more.xml`, a `LinearLayout` of `MaterialRow` views dispatched by
`view.getId()` in `onItemClicked`. Adding an entry the way Boost does is not possible; rows are
built and inserted at runtime instead, which avoids introducing an id resource.

**A menu opened from the toolbar is a different thing from the same menu opened anywhere else.**
`Ls9/f;` is the base of Sync's sheet menus, and `P1` sets `L0` — read back through `d4()` — when
the last touch was above the bottom of `id/toolbar`. In that mode the sheet is a *top* sheet:
`A3()` hands back `MaterialTopSheet` rather than `MaterialBottomSheet`, `C3()` skips colouring
the dialog's navigation bar, and `o2()` takes the behaviour off `id/design_bottom_sheet`
(`CoordinatorLayout$f->q(null)`). Both sheet themes inherit `enableEdgeToEdge`, so Material
registers `BottomSheetDialog$1` on the sheet, and the first insets it is handed build an
`EdgeToEdgeCallback`, whose constructor calls `BottomSheetBehavior.from` on the sheet that no
longer has one: `IllegalArgumentException: The view is not associated with BottomSheetBehavior`,
on the main thread, which is the whole app. Whether the insets ever reach the sheet is
device-dependent — the emulator here never dispatches them that deep, on either navigation style
and with or without a cutout, so the crash cannot be reproduced locally even though the
behaviour is demonstrably gone. `toolbarMenuCrashPatch` answers Material's lookup before it is
made. The sort chip under the subreddit title never enters this mode, which is why only the two
toolbar buttons were ever affected. The reporter confirmed on v1.10.0-dev.11 that the crash is
gone on a device that had it, so the mechanism read out of the bytecode was the right one — a
fix shipped on `build(Needs bump):` precisely because it could not be reproduced here, and
confirmed by the one person who could.

**Text is built, then handed to a view.** `Loc/c;` is a builder: characters in a `StringBuilder`
and a list of spans beside them. `Loc/c;->d()` returns a `SpannableString` when that list holds
anything and a plain `String` when it does not. `Loc/b;` is the text view that reads it — `A()`
hands back the builder *after resetting it*, `F()` takes the built text and sets it. Sync finds
its own tappable spans in `Loc/b;->onTouchEvent` through the `Lnb/a;` interface, which the link
span `Lmb/d;` implements. `Lmb/d;` paints with nothing but the view's `textColorLink` and adds no
underline, so a link that has lost its span is indistinguishable from the words around it.

**A preview is drawn in full and then stripped.** `Lnc/d;->c()` runs the SAX parse and, when
`Lnc/a;->d` is set, finishes by calling `Loc/c;->p()`, which drops every span and keeps the
characters. `Lnc/a;->c()` sets that flag, and it is the option set used by both
`SimpleSelftextPreviewTextView` and `CardSelftextPreviewTextView`, so a post's body was drawn as
inert text in every layout until `keepSelftextLinksPatch`. `SimpleHolder` draws the post header
in `CommentsActivity` as well as feed rows, so the post screen was affected too, and Sync's
`slideSelftextPreviews` setting only chooses between two paths that both end at the strip.

**Interceptors must not assume how a response is labelled or written.** A rewrite that reached
threads was skipping listings, and either of two guards could account for it; Reddit no longer
answers the API unauthenticated, so which one it was could not be established, and both were
dropped. Do not gate on `Content-Type` being `application/json` — the undelete interceptor asks
nothing about the kind and works on every listing — and let a regex over a body tolerate `\/`,
since JSON may escape the slashes in a URL. Writing them back unescaped is valid either way.

**Requests made while answering a request do not pass through the interceptor.** `ImgurAlbum`
asks Imgur what an album holds from inside the answer to Sync's own album request, over
`HttpURLConnection` — so none of the routes saw it, and a reader with a proxy configured still
could not open an album. Anything of ours that reaches the network from outside an okhttp chain
has to be offered the routes explicitly; `ImgurFetch` is where that is done.

**A profile's chip row is a layout, so a chip can be added to it.**
`res/layout/view_chip_group_profile.xml` is a `<merge>` of `ContentChip` views with an id each,
inflated into `ProfileChipGroup` — so a chip of ours is declared beside Sync's own and found by
`findViewById`, with `@+id/` declaring the id where it is used rather than in a values file. The
tap needs a listener of ours, since Sync binds its own by id to `onPaintClicked` and the rest and
a chip the app has never heard of has no binding.

**The chip row's three parameters are the feed, the sort, and the span — and the app's own log
line beside them says otherwise.** `AbstractChipGroup.y(a, b, c)` stores all three and hands
`(b, c)` to `z`, which logs them as `ACCESS:` and `SORT:`. That is simply wrong: `z` passes the
pair to `t7.i0.a`, which matches its **second** against `Hour`, `Day`, `Week` and `Month`, so the
first of the two is the sort and the other is the span. `a` is the feed, written as
`user###Overview###<name>###null`, which `d7.d.u` and `->v` cut the section and the author out of
(both `public static`, both throwing `RuntimeException("This was not a profile: ")` for anything
else; `AbstractChipGroup.u()` is `protected` and so out of reach from an extension).

Hook **both** `ProfileChipGroup.y` and `AbstractChipGroup.z`: a sort being changed does not
always dress the row again, and `z` is the one place every change of sort on every feed goes
through. `z` is the base of all of them, so what is injected there has to ask whether the row is
one it has been told about. Inject at index 0 in each — `ProfileChipGroup.y` overwrites `p1` with
the section chip's own text a few instructions in.

**A feed is refreshed by calling the listener the `SwipeRefreshLayout` holds.**
`VerticalPostsFragment` implements `androidx.swiperefreshlayout.widget.SwipeRefreshLayout$j`,
whose single method is `i0()V` — `onRefresh()` under the minifier — and it is four instructions.
It is public because it implements an interface, so a compile-only stub naming `i0()` reaches it
with no injection at all. The listener is found by walking the window's content for a
`SwipeRefreshLayout` and reading the field whose **type** is that interface (`b`, on the base
class). **Walk the superclasses:** Sync wraps its feed in a subclass of its own, and
`getDeclaredFields()` on the class in hand found the layout and then nothing on it. Refreshing
takes the list back to the top, which is right for a deliberate tap and wrong for anything
automatic.

**The sort sheet is one of the selection sheets.** `AbstractChipGroup.onSort` shows `Lt9/o2;`
through `s9.g.e(Class, manager, Bundle)`, and that class extends
`AbstractSelectionDialogBottomSheet` — so adding an entry and answering a tap before Sync sees it
are both the patterns already used here, through `Lt9/o2;->r0(h)V` and a `return-void` to
consume. It is shared with subreddits and search, so anything done to it must be guarded on the
sheet being a profile's; `getTitle()` answers `Profile sort`, `Subreddit sort`, `Search sort` or
`Multireddit sort`, which is also how the class is confirmed to be it at patch time.

**What the sheet is about is in its own arguments, and every one of the three keys is
misnamed.** `o2.C4(a, b, c)` writes `subreddit = a`, `access = b` and `sort = c`, and the values
handed in are the **feed**, the **sort** and the **span** in that order. So the key called
`subreddit` holds `user###Overview###<name>###null`, the key called `access` holds `New`, and the
key called `sort` holds the span. Asking for `access` expecting the feed answered `New`, which
cost a round; the same scrambling is why `z`'s log line prints its two parameters as `ACCESS:`
and `SORT:` when they are the sort and the span. **Read `C4` rather than the key names.**
Reaching the bundle is the renamed part — a fragment's accessor for it is shrunk — so it is found
by shape, as a public method taking nothing and answering a `Bundle`.

**`gb.p.d(String)` is how the app says something in passing** — it is what says *You must be
online to perform this action* — so a notice of ours said through it looks like Sync talking. It
must be called on the drawing thread.

**Arctic Shift can only sort by time, and its scores are frozen near capture.**
`sort_type` answers `400` naming what it accepts: `default, created_utc`. So a profile merged
into Reddit's listing can only be merged into one ordered by time — Top would mean pulling the
whole history and ranking locally, and even then the ranking would be wrong, because the archive
keeps the score it saw. Measured on one post: the app showed **2859** where the archive held
**2556**, and a post caught seconds after it was written sits at **1** for ever. Hot is not a
field anywhere, being Reddit's own decayed ranking, so there is nothing to merge on at all.

**A free archive answers `422` under load, which reads exactly like a bad request.** The same
`posts/search?author=…` that failed on the device answered 200 from the host a minute later, and
`author` is not case sensitive — both spellings answer. So do not go looking for a malformed
query: `ArchiveRequests` logs the whole URL beside the code, which is the thing to read. Anything
of ours that reports a state to the reader has to undo it when the archive fails, or the row goes
on claiming that something was put back when nothing was.

**So `ArcticShift.get` asks again on `422`, `429` and `5xx`**, after a second and then after two
and a half. Paging a profile served wholly from the archive measured nine of those in twelve
pages, every one answered on the next ask; without the retry the profile simply ended wherever
the archive was busy, which a reader reported as an account whose history stopped six days back
while the archive held over a year of it.

**And a later page that still fails is answered `503`, never with Reddit's empty listing.** An
empty page is the end of a profile to Sync, which then never asks past it. A `503` is drawn as
Sync's own *Error loading page: 503* with a *Retry* that asks for the same cursor again —
measured by forcing a failure on page two, tapping *Retry*, and paging on to the tenth. The first
page still falls back to what Reddit sent, since a refresh asks again from the top.

**Reddit hides a whole thread's worth of activity, not one post.** Measured on an account whose
most recent post was absent from its own profile: the post was missing from `submitted`, and
**every comment the author had left on it** was missing from `comments` and from `overview` too —
sixteen and twenty-three entries respectively on one page. So filling a profile in from the
archive is not a matter of one row appearing at the top, and a reader who taps for it gets a
day's conversation back at once.

**An Instagram post can be read as a thread, because Sync draws whatever Reddit-shaped JSON
reaches it.** `instagramPatch` rewrites a post's address into
`reddit.com/r/instagram/comments/<id>/_/` and answers the request that follows out of a Kittygram
the reader hosts. Measured on a device: a caption, its picture and its comments drawn as an
ordinary thread, with the author's handle as the subreddit.

- **The link is caught at `Ly7/b;->b(Context, String)Z`, never at `->c`.** `c` is the method
  that decides what to do with an address, and it **cannot carry an injected call at all**: it
  takes a `[Lr0/d;`, so inline smali fails as `NoSuchElementException: Collection is empty`.
  `b` takes no array, holds the address in `p1`, and copies it into the call afterwards — so
  rewriting the parameter at index 0 reaches everything. It is reached from
  `IntentActivity.onCreate` for a link arriving from outside and from `Ly7/a;->y` for one tapped
  inside, so one hook covers both doors.
- **An interceptor has to be added to `OkHttpRequestHook.getInterceptors()`**, and being *first*
  is what lets it short-circuit: the first added is the outermost, so a fabricated answer never
  runs past the undelete and the rest. Depending on `interceptHttpRequests` installs the hook but
  registers nothing.
- **Sync decides what to draw by the ending of `url`.** A proxied address has none, so the post
  was taken for a link to a website that happens to carry a picture and was drawn with the whole
  address in a strip underneath. A trailing parameter ending in `.jpg` fixes it, and the instance
  ignores a parameter it does not know.
- **Mark a mirrored post `locked` and `archived`.** Sync then draws *This is an archived post.
  You will not be able to vote or comment* and withholds the affordances itself, which is most of
  the write suppression for nothing. The rest is refused in the interceptor, since an id of ours
  would otherwise be sent to Reddit about a post it has never heard of.
- **Never hand Sync a `cdninstagram.com` address.** Glide would fetch it straight from Meta with
  the reader's own connection, which is the whole of what a frontend exists to avoid. Everything
  goes through `<instance>/mediaproxy?url=…`, which answers `image/jpeg`.
- **Everything Sync hands out has to be swapped back.** Three methods on `Ld7/f;` copy —
  `a(Context, CharSequence, Z)` and `b(CharSequence, Context)` say *Text copied to clipboard*,
  `c(Context, String)` says *URL copied* — and three share: `s(Context, String)`,
  `t(Context, String, String)`, and `u`, which is the one that rebuilds a `v.redd.it` address.
  All six are static, and Sync's *Copy…* list (title, permalink, link, username) arrives at
  them, so hooking the six covers every menu. `ImgurShare.insteadOf` already hooks the same
  ones; two rewrites on one method coexist.
- **`Copy link` hands out the picture's address, which is the reader's own server.** That is a
  leak rather than an untidiness: it tells whoever receives it that the reader runs an instance
  and where. The shortcode is therefore written into the proxied address as an ignored parameter
  when it is built, so the whole thing can be turned back into Instagram's own post address with
  nothing remembered. `test/test_instagram_links.py` holds that guarantee, because an emulator
  under load is a poor place to prove something that must always hold.
- **The archived strip is drawn in `Lpb/a;->z(Lya/c;)V`, and its `const-string` writes over the
  thread's own register.** The method tests `ya.c.u0()` and then loads the words into the very
  register the thread arrived in, so a call placed after it is handed the string twice and the
  class fails to verify — which takes the app down the moment any thread is opened, and says
  nothing at patch time. The thread is copied into `v0`, which the branch just above has
  finished with, before the string is loaded. Verified by alternating a mirrored post and a
  genuinely archived Reddit post four times in one process: each keeps its own wording.
- **The address is kept in `sync_up_servers`, a file of our own.** Sync's Backup walks the
  settings it knows and writes them all out, and that file is handed to whoever is helping: the
  address of a server the reader runs says that they run one and where. Same reasoning as the
  client id.

### Reading X in Sync: what the real pages taught

The parser was written against a Shitter with a mocked X behind it, which got the markup right
and the content wrong. Seven real pages, scraped once each, broke eight separate things. What
follows is what they say, so the next question is answered by reading rather than by scraping.

**A post ends where the next item begins, not where the replies do.** X lets somebody post a
thread of their own and the instance writes each continuation as another `timeline-item` under
`after-tweet`, before `class="replies"`. Reading everything down to the replies as one post gave
the first tweet the pictures and the video of the whole thread: measured as 30 pictures
attributed to a post that has four, and a video played from it that belonged to a tweet much
further down.

**Replies are grouped into conversations.** Each `<div class="reply thread…">` is one chain and
the items inside answer one another in order; only the first carries `Replying to`. A real post
had 16 conversations, the longest three deep. Split on `reply thread` rather than on `reply` —
`replying-to` begins with the same letters and splitting on that found 58 where there were 29.

**A reply can be nothing but a gif, and the content block is then genuinely empty.** The picture
lives in a `<source src>` inside `<video class="gif">`, with its still in that video's `poster`.
Four replies running on one real thread were exactly this, and reading only the words drew an
author line with a blank underneath.

**Media has three shapes, and only one of them is the obvious one.** A photo is
`class="still-image" href="/pic/orig/…"`; a video is `<video … data-url>` pointing at an **HLS
playlist**, with the mp4 beside it as `class="video-download" href`; a gif is the `<source>`
above. The download link is signed — `/video/<hmac>/<encoded url>` — and tolerates an extra
query parameter, measured as `200 video/mp4` with and without one. The instance ignores `Range`
and answers 200 for a range request, which ExoPlayer copes with.

**Links in a post are already marked up, in three kinds**: a mention as `href="/Name"`, a
hashtag as `href="/search?f=tweets&q=%23tag"`, and an address as itself. Stripping the tags took
every one of them with it. They are rewritten to X's own addresses rather than the instance's,
since an address of the reader's server has no business in anything they tap or pass on.

**A quote is a post inside a post**: `class="quote quote-big"` with a `quote-link`, the quoted
author's `username`, and `quote-text`. Where X would not give it the card reads
`class="quote unavailable"`.

**X says why it refuses a post, and the page carries the words.** A suspended author answers
with `class="unavailable-box"` holding *This post is from a suspended account.* — and that page
holds no `timeline-item` at all, so every other pattern finds nothing and the reader was told
only that there was no post on the page. Read the refusal before anything else.

**A profile page parses from the same patterns** plus the card above it: `profile-card-avatar`
(an address on **pbs.twimg.com**, not a proxied path), `profile-card-fullname`,
`profile-card-username`, `profile-bio`, four `profile-stat-num` in the order posts, following,
followers, likes, and `class="show-more"><a href="?cursor=…"` for the next page.

### A mirrored video, and the rebuild that swallowed it

**Sync rebuilds a video address at parse time, and nothing downstream ever sees the instance.**
`Lc8/b;->a(JSONObject, I, I, I)Lwa/a;` asks whether the address contains `v.redd.it` and, where
it does, replaces it with `https://v.redd.it/<last path segment>/HLSPlaylist.m3u8`. A mirrored
video borrows that host so Sync will draw it as something to play at all — the app classifies by
host and never by what the file is — so every mirrored video was handed to the player as a
Reddit address built out of a fragment of an X one. Measured by logging what the player was
asked about: `https://v.redd.it/HBXscuR_HAOYNdOP.mp4%3Ftag=29/HLSPlaylist.m3u8`. It is the same
rebuild that made *Copy link* hand out nonsense.

**The two hooks that existed sat downstream of it.** `CustomExoPlayerView.initPlayer` and the
viewer's own dispatch were both being handed the rebuilt address, which is why answering them
changed nothing. Answer the parser's test instead, and the address survives to the player.

**And answer it for every mirrored site.** `readsAsRedditVideo` asked only whether the address
was Instagram's, so an address on any other instance fell through, found the borrowed marker and
was rebuilt anyway. That one line is the whole of why X video was broken while Instagram video
worked.

`ImageViewerFragment.X3(String)` is the viewer's dispatcher and reads like a map of what it can
play: `mediadownloads.mlb.com` **and** an address ending `.mp4` go to `J4`, which plays a file
directly; `v.redd.it` rebuilds and goes to the same `J4`; gfycat and redgifs to `i4`;
`redditmedia.com` and `preview.redd.it` to `s4`; `.gif` to `o4`. Dropping the borrowed marker
is not an answer: the post is then drawn as a link to a website with the reader's own server
written across the bottom of it, measured on a device.

**A signed media path carries its query escaped, so an ending has to be read past `%3F`.**
Shitter serves a video from `/video/<hmac>/<the escaped original>`, which ends
`…x.mp4%3Ftag=29` — there is no literal `?` in it, so reading the ending only to a `?` found
none and called a video a picture. Both spellings are cut before the last dot is looked for.

**And the word under a profile's name is told by the `about`, which only one mirror was
saying.** `MirroredProfiles.notice` is what makes the header read `followers` rather than
`karma`, and it is called from the `about` claim — the X mirror never called it, so a mirrored X
profile read `5596025 karma` while the Instagram mirror's read `997 followers`, for the same kind
of number in the same place.

### Two mirrors, one `@`, and whose account it is

**A mirrored feed is named with a leading `@` and nothing else**, which is what keeps it from
ever being taken for a subreddit — and nothing in it says *which* service. With both mirrors
installed each claimed every handle Sync asked about, and whichever interceptor was registered
first answered: tapping the author of an **X** post logged `instagram: asking who <handle> is`,
Kittygram was asked for an account it has never had, and the screen said *There doesn't seem to
be anything here*. Every mirrored X profile was broken that way, and the Instagram one was
broken in exactly the same way in the other order — the symptom is indistinguishable from the
feature simply not existing.

So a handle is claimed only by the service a post carrying it was actually read from.
`MirroredHandles` is written wherever a feed name is minted — `X.feedFor` and
`Instagram.feedFor`, which is the same moment the reader is given a name to tap.
`test_instagram_links.py` holds the ownership rules, because which mirror loses depends on
registration order and is a poor thing to settle on a device.

**Ambiguity only exists where two mirrors are set up, and the one-mirror case is worth
answering.** With one address set, an `@` can mean nothing else — Reddit has never allowed the
character in a username — so an unread handle is still that service's, and the two cases where
nothing was noted are answered rather than refused: an account typed into the search panel as
*Open u/@handle*, and any account at all after the process has been rebuilt. Measured both ways
on a device: with both mirrors set, a searched handle opens a blank Reddit profile and logs
nothing; with one, it opens that account's own timeline.

**`Mirrored.is` answers about a post's id, not about a feed.** Reading it as "is this name one
of ours" answers no for every account: the row's picture was found, logged, and thrown away on
the next line. What proves a feed is ours is that something was noted against it, since only
this bundle mints those keys.

### The circle at the head of a row, and three ways not to fill it

**It is the subreddit's picture, and Sync fills it from the reader's subscriptions** — so an
account on another service is in none of them and every row on a mirrored timeline drew a grey
circle with an `r` in it, beside a heading that drew the account's own picture correctly.

Three things that look like the answer:

- **Answering `/r/@handle/about` does not reach it.** Measured on a device: the app never asks
  for one. It is answered anyway, because it was being answered *wrongly* — the path carries no
  `comments`, so it read as a request for the feed itself and was handed a listing where Sync
  reads one subreddit.
- **A drawable set by hand does not stick.** The view is `SubView`, which extends Sync's own
  `CustomImageView`: it is driven by the app's Glide pipeline and by `onSubredditIconsUpdated`,
  an event the app raises whenever its icons change, so what is set by hand is replaced the
  moment either speaks. The picture was fetched, drawn, and gone, with nothing logged at all.
- **Hooking the method that takes a feed's name is half of it.** `SubView` has `K(String)` for a
  feed and `M(String)` for an account, both of the same shape, and a row under a profile goes
  through the second. `L(Lxa/d;)V` is the one handed the post and **has two registers**, so
  nothing can be read back there; `K` and `M` have four, which is what makes an answer readable.

What works is to ask the app to fetch it: `CustomImageView.o(String)` is its own loader, so the
instance's password and client certificate are offered, the picture is cached on disk like every
other, and the request is cancelled with the row. `f()` beside it takes back whatever was being
fetched, which matters because a recycled row otherwise draws the account's picture under the
colour filter the letter path left behind.

### Shared mirror machinery must not live in one mirror's patch

Every hook that dresses Sync's views for a mirrored post answers through the `Mirrored*`
extension classes, which ask what service a post came from rather than assuming one — so none of
it belongs to either mirror. It all lived inside `instagramPatch` regardless, and a build
carrying only `Read X posts in Sync` therefore held, measured in the dex, **no call site at all**
for the chip, the toolbar, or the menus. On a device that is `0 points • 0 comments`, an `r/` in
front of an account's name, arrows where a heart belongs, and menu entries answering 404.

`MirroredOutwards` was among them, which is worse than cosmetic: it is the rewrite that takes the
reader's own server out of every address the app hands over, so an X-only build would have copied
and shared the instance's address. `mirroredViewsPatch` now carries all of it and both mirrors
depend on it. **The check is one command**: patch with each mirror alone and count the call sites
per extension class in the dex; the two must come out identical.

### A link in a comment is drawn as a card with its address written across it

**Sync draws any link inside a comment as a preview card, and the card carries the URL as its
text.** For a mirrored reply that means the reader's own server is written on the screen, under
words like `GIF¹` — measured on a real X thread, where a reply carrying a gif read
`(1) https://<the instance>/pic/video.twimg.com%2F…`. A picture reply reads the same way with a
thumbnail beside it.

**`Show media in a comment where it sits` is what answers it, and two things stood in the way.**
That patch already draws a Reddit link as the picture it points at, and the mirror's link is no
different in kind — so the whole of the work was letting it reach one.

**The shape has to be known before the comment is drawn, and for a mirror nothing said it.**
`CommentMediaSizes` reads the sizes Reddit sends beside the comments off the reply and waits,
bounded, for the few Reddit did not send — so by the time a comment reaches the screen every size
is in hand and a picture goes in at the right shape the first time. **A mirrored thread never
reaches that interceptor**: ours is registered first and answers the request outright, so the
body it fabricates is never read by anything downstream. Measured as `the shape of
…tweet_video…mp4 is not known yet, leaving it as Sync drew it`, six replies running, with each
still measured half a second later — after the text had been built. Nothing draws a comment
twice, so the card stood. `MirroredMedia` starts the measuring as the thread is parsed and waits
for it where the thread is handed back, which is the same bargain the Reddit path strikes.

**And where it cannot be drawn, the link must not point at the instance at all.** A build
without that patch, or a reader who has left it off, is otherwise handed a card naming their own
server — which is how this was first measured, with the setting off. The link then points at the
reply on X instead, which anybody can follow and which says nothing about the reader. Note that
`measure()` fetches through `HttpURLConnection`, which `MirrorTls` has installed a host-aware
factory and an `Authenticator` on, so an instance behind mutual TLS or a password is measured
like any other.

**Ending the address in the kind of file it is was tried first and is not the answer on its
own** — the ending is what Sync classifies media by, and it is right for a post, but a comment's
card is drawn from the link regardless. It is still needed: `isMedia` reads the ending, so a
proxied `/pic/…mp4` is recognised because the ending survived into the path.

### What the six-shape sweep found on a mirrored feed

Run after the mirror work was otherwise finished, against a mirrored profile with real counts,
with a Reddit feed in the same shape as the control. Three things, none of which showed in the
shape the work had been checked in.

**Half the shapes were throwing real counts away.** `PostDescriptionTextView.H`'s fifth
parameter gates the score-and-comments block, and it was answered for every mirrored post — the
right answer for an Instagram grid item, which has neither and so read `0 points • 0 comments`,
and the wrong one for an X timeline, where the instance writes the likes, the replies and the
reposts into every row. List, Compact and Smaller cards keep their counts in that line and the
other three keep them in a view of their own, so it went wrong in exactly half the shapes.
Measured: a mirrored row said `@jack • 2y • x` where a Reddit row in the same shape said
`7 points • 25 comments`. The question is now asked of the post rather than of its being a
mirror, and the word is corrected a frame later — the hook runs at the top of the method that
writes the line, so there is nothing to reword yet when it runs.

**The repost chip was spaced unlike its neighbours**, by the same mistake the heart had made and
in the other direction: it copied the comment chip's compound drawable padding straight across
without adding back the empty edge of that chip's own box. Measured in Slides at 18 pixels
against the comment chip's 26; 26 against 26 after.

**A mirrored poll's own vote link was being read into the feed row's preview**, where a Reddit
poll says nothing of the kind — `hideLinkFromPlain` wraps Reddit's own *View Poll* in a `swap`
and the one this bundle adds was not wrapped. A card read `Poll · 482 votes …` and then
`Vote on this poll on X` underneath it.

**Note what the shapes actually do**, since it is not guessable and the earlier note here was
written from a subreddit feed: on a mirrored profile, List, Compact and Smaller cards put the
counts in the line under the title, Small cards and Cards write them as their own lines, and
**only Slides draws them as chips**. So the heart chip is reachable in Slides and in the post
screen, and nowhere else.

### A pinned post is Reddit's `stickied`, and a timeline row is a copy that forgot

**Sync already badges a stickied post and the badge is drawn from the title line**, which every
shape of row and the post screen both use: `Lq8/e;->h` appends an icon span and the word `Pinned`
where `Lxa/d;->U0()` is true, then `Archived` and `Locked` from `d()` and `m0()`. So a post the
account has pinned to the top of its own page needs no drawing of its own — `stickied: true` in
the fabricated post is the whole of it, and the row then reads exactly as a pinned Reddit post's
does. Confirmed side by side against r/announcements: the same blue pin. The mirror's guard in
that method skips the archived and locked badges and sits after the pinned one, so nothing had to
move.

**Only a timeline says a post is pinned.** The instance writes `<div class="pinned">` into the
row on a profile page; a post asked for on its own carries no such mark, so reading it anywhere
else invents one.

**And `XThreads.copyInto` is how a timeline's rows are made, which makes anything left out of it
invisible on a profile and present on the same post opened as a thread.** It had been copying
twelve of the post's twenty fields: a row on a profile had already lost whether its video was a
looping gif and lost the quoted post entirely, and the pinned mark and the poll would have gone
the same way. **Anything added to `XStatus.Post` has to be added there too** — the symptom is not
a crash or a log line, it is a profile that quietly reads as a thinner thing than a thread.

### A poll on a mirrored post is Reddit's poll, handed over in Reddit's shape

**Nothing draws it twice.** This bundle already reads `poll_data` off a Reddit post and draws the
options, the bars and the heading into the body, so a mirrored poll written into the same shape is
drawn by that — identically, and with nothing to drift apart. The whole of the work is translating
what the instance writes.

The markup is `<div class="poll">` holding one `<div class="poll-meter">` per option — with
` leader` on the winning one — each carrying `poll-choice-bar` (whose width is the share),
`poll-choice-value` and `poll-choice-option`, and closed by
`<span class="poll-info">482 votes • 2 days</span>`. The separator is U+2022. The status is
`Final results` once it has closed and otherwise how long is left, written as coarsely as `58
seconds`, `1 hour`, `1 day`, `4 weeks`.

**Two things do not translate, and both are carried beside the rest rather than faked.** The
instance gives words where Reddit gives a closing moment, so a timestamp built back out of `1
hour` would be a guess drawn as a fact; and X has no equivalent of `reddit.com/poll/<id>`, so the
way to vote is the post on X — which must carry `MirrorAddress.LEAVES_THE_APP`, or this bundle's
own rewriting catches it and reopens the post the reader is already on. `Polls` reads three keys
of ours (`sync_up_poll_says`, `sync_up_poll_closed`, `sync_up_poll_on`) and leaves a Reddit poll
exactly as it was.

**The counts have to be handed out so that they add up.** The page holds whole percents and one
total, so rounding each share on its own gives 121, 299, 58 and 5 of a stated 482 — and the
drawer then reports `483 votes`, because it takes whichever of the sum and the stated total is
larger. The remainder goes to the options that lost most to rounding instead.

**Where `Show polls` is not in the build, or is turned off, a mirrored poll is simply not drawn**,
exactly as a Reddit poll is not. That is the reader's own choice and nothing here overrides it.

**A poll card can be put in front of a real Shitter rather than guessed at.** The mock X behind
`test/fixtures/shitter/mockx.py` takes a `card.legacy` with `name: poll4choice_text_only` and
`binding_values` carrying `choice{n}_label`, `choice{n}_count`, `end_datetime_utc` and
`counts_are_final`, and the instance then renders its own markup — which is where
`poll_running.html` and `poll_closed.html` came from. Flush the instance's redis between
renders or the page is served from its cache.

### Two things about dressing Sync's own views

**The chip is dressed at `VotingChip.p(Lxa/d;)`, and the sweep that dresses a row runs earlier.**
A heart set from the row sweep was overwritten: measured as the chip reading `0 likes` at that
moment and `3551 likes` by the time a reader saw it, because the app writes the number
afterwards. `VotingChip` is one class which *is* the text view, so that is the one place to wait.

**A size read off the view it is about to be written into shrinks a little every time.** The
heart is sized from the box one of Sync's own chip icons takes, which is read off whatever the
chip is carrying — the arrows the first time, and the heart this bundle put there every time
after. The heart is three quarters of that box by design, so a chip dressed twice drew 37, then
28, then 21, then 16, while the number beside it stayed where it was. The post screen does
exactly that: opening the picture and closing it binds the chip afresh, so a reader who opens
the media four times is left with a heart a quarter of the size. Reported on an Instagram post
and confirmed on an X one, which is the same code either way. The box is measured once and kept
beside the other things a recycled row has to be given back; it cannot be measured again,
because by then there is nothing in the chip but the answer.

**A chip of Sync's asks for a minimum width, and that is what makes a replacement read
wrongly.** `VotingChip` asks for 231 pixels whatever is in it — which is what an up arrow, a gap,
the number, a gap and a down arrow come to — and it draws its content centred. Replacing the two
arrows with one heart leaves the content 104 pixels narrower than the chip, so the heart sits 52
pixels in from the left and the number 52 in from the right: an icon-to-number gap of 73 against
the comment chip's 25 standing right beside it, which is what a reader sees as the heart being
spaced unlike everything else. **Nothing re-measures it**, because `wrap_content` cannot go below
a minimum, so taking the drawables away is not enough — the minimum has to go too, and be given
back when a recycled row is handed a Reddit post. Measured after: 30 pixels against the bubble's
29.

**And the gap itself is read off the row rather than guessed.** Sync's comment chip carries a
compound drawable padding of 10 and draws its bubble well inside a box of 63, so what is seen is
that 10 plus the empty edge of the box. An icon scaled to *ink* what the bubble inks has next to
no empty edge of its own, so copying the 10 straight across draws it tighter than its neighbour;
the box's own margin is added back.

**`setTag(int, Object)` demands a key that is a real resource id** and throws
`IllegalArgumentException` for anything else — so marking a view with a hash of our own throws on
the first call and does nothing, silently, because the throw is caught and logged where nothing
is reading. Keep such a mark in a `WeakHashMap` keyed by the view, as the rest of this bundle
does.

### A hostname whose CNAME target carries an underscore does not resolve on Android

Two instances were unreachable from the app and from Firefox while Chrome and curl were fine:
both names were `CNAME` to `_fauna.…`, and a leading underscore is legal in DNS but not in a
*hostname*. Android's resolver and Firefox's DoH refuse it; glibc, Chrome and curl follow it.
Measured on the device as `No address associated with hostname` for the name beside a clean
ping of its address. Nothing in the app can work round it — the fix is an A record or a CNAME
target without the underscore — so check this before believing a reachability bug.

**A mirrored X timeline is built and renders. What follows is why it took three goes, since
each of the three reads as the feature simply not existing.**

**It is asked for by name, never by address.** Opening a mirrored account through
*Open u/@handle* logged **not one request** at first: `CasualActivity.e1(Context, String)`
builds the `user###Overview###<name>###null` descriptor, and claiming `/user/@handle` rather
than `/r/@handle` was necessary and not sufficient. The screen drew its chips and said
*There doesn't seem to be anything here* without asking anybody anything.

**And with two mirrors installed, whichever interceptor was registered first answered for every
handle** — so an X account was asked of Kittygram, which has never had it. See *Two mirrors,
one `@`, and whose account it is*: a handle is claimed only by the service a post carrying it
was read from, and where only one mirror is set up an unread handle goes to it.

**Verification is against pages scraped once, not against the mock.** The profile route asks X
for `UserResultByScreenNameQuery` and then `UserWithProfileTweetsQueryV2` (the names are in
Shitter's `consts.nim`), and a locally mocked X answers `User "<handle>" not found` for every
payload tried — including ones carrying the account at `user_result.result`,
`user_results.result`, `user.result` and `user_result_by_screen_name.result`, at the top level
and inside `data`, with both a `legacy` and a `core` block, which between them cover every path
the binary's own strings mention. **The thread route works from the same mock**, so this is
something inside the profile route rather than the session or the proxy, and it is still
unsolved. A real page replayed from disk is what the timeline is checked against instead, which
is also what `test/fixtures/shitter/real_profile.html` is.

The paths, read off Shitter's source so they do not have to be found again: a user is parsed by
`parseGraphUser`, which reads `user_result.result` then `user_results.result` then the node
itself where it has a `core`; a profile timeline is read from
`data.user_result.result.timeline_response.timeline.instructions`. The two payloads are in
`test/fixtures/shitter/payloads/`, so an attempt starts from them.

**Both mirrors answer a timeline.** `InstagramPatch.timeline` and `XPatch`'s equivalent each
claim the account feed Sync asks for, and both were measured on a device — `@natgeo` with
267.1M followers and its posts listed, and `@jack` the same. The note that used to stand here
saying the Instagram half was unbuilt was simply out of date; check before repeating it.

**Two things about Kittygram itself, both upstream bugs, both worth knowing before running one.**
The image build fails at `lapis migrate` with `Don't know column type 'id'`, because the
migrations use `types.id` and lapis's sqlite backend has no such type — the last migration drops
that column anyway. And **most of the environment variables its own config documents silently do
nothing**: OpenResty only exposes what `nginx.conf` declares with `env`, and only eight are
declared, which does not include `REQUIRE_API_TOKEN` or `SECRET`. `ALLOW_JSON` is one of the
eight, which is why `/p/<shortcode>?json=true` is what this builds on rather than the
token-gated `/api/posts/`. **It defaults to off and is read as a literal string** —
`allow_json = os.getenv("ALLOW_JSON") == "true" or false` in `config.lua` — so an instance
started without it serves its website perfectly and answers nothing this bundle can read. That
is the first thing to check against an instance that looks reachable and gives nothing, and it
is said on the reader's own page in the README rather than only here. It needs no Instagram
credentials at all: `web_session.cookies`
defaults to false and comments are fetched anonymously.

**An error page is the only thing that says why, and it is written so that reading it carelessly
reports the version number.** An error on `/p/<shortcode>` can never arrive as JSON — the
`json=true` branch sits after the error check — so the reason has to be read out of the HTML
card, which `views/widgets/error_card.etlua` builds as a closed `<h2>` followed by
`<p><%= description %>` **with no closing tag**, then a *More Details* block holding
`error.error_info.message`, a link to another instance, and `<p>v1.3.0-unstable</p>`. Insisting
on a `</p>` therefore skips the description and takes the details instead — and where those are
empty the template writes the literal word `nil`, which is too short to match, so the next
closed paragraph is the **version**. Measured against a real page: `Page not found.` was reported
to the reader as `Page not found.` followed by `v1.3.0-unstable`. Read up to the next tag rather
than to a closing one, and refuse anything that looks like a version or reads `nil`.
`InstagramReasonsTest` holds the three cards an instance actually answers with.

The error types and their codes, from `app.lua`'s `render_error`: `not_found` and
`route_not_defined` 404, `ratelimited` 503, `null_content` 410, `blocked` 502, everything else
500. A rate limit is the instance's own counter rather than Instagram's answer — 194 requests in
an 11 minute sliding window, kept in an nginx shared dict rather than in redis, so it cannot be
forced from outside and `/api/status` is what says whether one is in force.

**The emulator reaches a container on the docker bridge, and that is how a self-hosted instance
is tested.** `printf 'GET /api/info HTTP/1.0\r\n\r\n' | toybox nc -w 5 <container ip> 80`
answered from the device with no ports published on the host at all. Note that `toybox wget`
answers nothing even where the connection plainly works, so a failed `wget` says nothing.

**Sync registers `imgur.com` and `i.imgur.com` as deep links**, on
`.ui.activities.IntentActivity`. `adb shell am start -a android.intent.action.VIEW -d
"https://imgur.com/a/<id>" -n com.laurencedawson.reddit_sync/.ui.activities.IntentActivity`
therefore opens any Imgur address of any kind straight into Sync's own viewer, which beats
hunting for a post that happens to link one. Without `-n` the default browser takes it.

**Imgur refuses whole regions**, the United Kingdom among them, and what arrives is a notice
rather than the picture. Three ways round it, and they do not cover the same ground — measured,
not assumed:

- **DuckDuckGo's image proxy**, `external-content.duckduckgo.com/iu/?u=<address>`, serves one
  still picture. Asked for an album page, a video, a dead id or an address with no scheme it
  answers **400 with a small SVG**, and an SVG apology handed to an image decoder draws as a
  broken picture rather than as nothing — so it is only ever offered a picture. It takes the
  address raw or encoded, and ignores whether the ending matches the real type, which is why
  the browser extensions append `.png` to a bare id. An **animated GIF comes back byte for
  byte** — measured against a known one, same length, same `image/gif` — so a gif needs no
  other route. What looks like it mangling one is Imgur: asked for the `.gif` of a video post,
  Imgur itself answers `image/jpeg`, and Rimgo hands back the same bytes.

  **So videos and albums cannot be served by this route at all**, and no amount of code changes
  that. `.mp4`, `.gifv`, `/a/<id>` and `api.imgur.com` each answer 400 with the SVG.
- **Rimgo** serves media at `/<name>.<ext>` and keeps Imgur's own shape for pages, so an album
  is `/a/<id>` or `/gallery/<id>` as HTML, each item written as `src="/<id>.<ext>"` — which is
  how an album is recovered in a refusing region, where the page, the embed and the API are all
  refused and the archive only holds what someone captured. `.gifv` is **not** media to an
  instance: it answers with the same page Imgur does, so a route has to ask for the `.mp4`.

  **Serving media and serving albums are two different abilities.** Of the 23 published
  instances, one served an album page whole, two served media perfectly while answering 403 to
  every album, and the rest were rate limited, refusing or gone — so an album has to be asked of
  each chosen instance rather than only of the one that is carrying the pictures, and an instance
  that cannot do albums must be rested rather than dropped.
- **A proxy** carries the request itself, so it answers anything including the API. An
  interceptor cannot change the proxy of the client it sits on, so the request is carried out on
  a client of our own and the reply handed back to the chain.

**ImgBB serves a thumbnail to anyone who did not come from its site.** `i.ibb.co/<id>/<name>.png`
answers a 176 by 176 picture (48,675 bytes) with no `Referer`, or with Reddit's, and the full
picture (602,945 bytes) with `Referer: https://ibb.co/`, at the same address with the same
`content-type`. The header that varies is the referer; the reply's `vary: Sec-Fetch-Dest` looks
like the cause and is not, since every `Sec-Fetch-Dest` answered the thumbnail. Reddit's own
preview of the link is sharp because Reddit fetched it as a browser does, so the feed looked right
while the viewer did not. `imgbbFullSizePatch` sends the referer.

**Of the icons an alert would want, only some survived.** `outline_report_24`,
`outline_info_24` and `outline_close_24` are real vectors carrying `android:tint="?attr/..."`;
`outline_warning_24`, `outline_error_24` and every `chevron`/`arrow_forward`/`navigate_next` of
that family are stubs. The one real chevron, `material_ic_keyboard_arrow_right_black_24dp`,
has a literal black fill and so disappears in the dark theme — tint it at runtime with the
colour the row's own title has just been given, which is what the app sets from the theme.

**An instance answers differently depending on who is asking.** Several Rimgo instances hand a
browser-like `User-Agent` a 7 KB error page and hand `Dalvik/2.1.0` the real one — measured on
the same address a second apart. A survey run from a desktop with curl therefore reports
instances as broken that work perfectly in the app, which is how the first count of them came
out far too low.

**Being on the published instance list says almost nothing about working.** Asked for the same
picture, the 23 instances LibRedirect publishes answered nine different ways: nine served it,
several answered 429 because Imgur rate limits them, some 403, 404 or 500, four did not resolve
at all — and **two answered 200 with a page of HTML**, because they route a media address to
their post handler. So a health check must ask what the reply *is*, not merely whether it
arrived: status 200 **and** `Content-Type: image/*`. `/removed.png` is the thing to ask for —
Imgur's own placeholder for something taken down, tiny, permanent, and it exercises the whole
path including whether Imgur is answering that instance at all.

**`RootPreference` takes the screen's id for its own key.** It reads `preference_ref` as an
integer and calls `setKey(Integer.toString(it))` in its constructor, so an `android:key` written
in the XML is replaced and `findPreference("my_key")` finds nothing. Look one up by the id as
text instead. It is usable from a screen of ours, though: what it does by default is cast the
activity to `PreferencesActivity` and call its screen lookup, and our screens are in that
activity.

The library's own members, established the same way and used by the alerts: `G0` is setTitle,
`E` getTitle, `H0` setVisible (final) and `L` isVisible, `s0` setIcon by id, `t0` by drawable,
`C0` setSelectable, `B0` setOrder, `u` getParent; on `PreferenceGroup`, `P0` is addPreference,
`X0` removePreference, `Q0` findPreference, `T0` getPreference and `U0` getPreferenceCount.

Looking one up by a key of our own does not fail loudly — `y(key)` simply answers nothing, and
whatever was to be done to the row is quietly not done. That is how the three route rows went on
answering a tap with the whole thing switched off: `q0(false)` was being called on nothing. It
also draws its own title, summary and icon, so `fadeDisabledRowsPatch` has to cover it as well
or a row that refuses to be tapped looks exactly like one that would.

**`PreferencesNewRootFragment.C3` sets five of the main screen's rows visible itself, so
`app:isPreferenceVisible` is not the last word there.** It looks each up by
`Integer.toString(RedditApplication.g(@integer/NAME))` and calls `Preference.H0(Z)` — *Restore
purchases* unconditionally true, three others false, and the developer row on whether the
account is one of nine named in the method. Hiding one of those five in the XML is therefore
undone a moment after the screen is built. Replacing each of those calls with a static of ours
taking the same two registers is what works: same shape, so no branch in the method moves and
nothing has to be worked out about what the registers hold. Rows on every *other* screen are
not touched this way, and the attribute alone is enough for them.

**A row of ours on the main screen does not line up with Sync's.** Its rows are
`RootPreference`, drawn from `preference_root.xml` — an icon column 56dp wide with 16dp of
padding in front of it, so the icon's middle lands at 36dp — while a `SyncPreference` is drawn
from the preference library's own layout, which puts it about eight density pixels further
left. The layout cannot simply be borrowed: `preference_root.xml` names Sync's own view ids
rather than the framework's, so androidx would find no title, summary or icon in it and draw an
empty row. What works is moving the icon as the row is drawn, measured against the row itself
with `getLocationInWindow` and taking any move already made back out, so a recycled row cannot
drift. `SettingsRows.drawEnabled` is already called on every bind and is where this goes.

**The words are out of line too, and by an amount that depends on the pane.** The library's
layout starts the title further right than Sync's, measured at 14 px on a Fold's two-pane
settings at 360 dpi, and draws it a size smaller. `SettingsRows.lineTheWordsUp` reads where
most of the neighbouring rows start their title, and the sizes of their title and summary, and
moves and resizes ours to match, so it holds at any width or density.

**A fragment is rebuilt from its class name**, so a settings screen has to be its own class.
One class told which screen it is — through arguments or a field — comes back from a rotation
not knowing, and loads the wrong screen. That is why the redirect screens are five subclasses of
one base rather than one class with an id.

**Nothing on the device can read a file you name by path.** Sync asks for no storage permission
at all and targets Android 13, so there is no path a certificate or a key could be read from.
What needs no permission is the system's document picker, which hands back the one file that was
chosen — `ACTION_OPEN_DOCUMENT`, then `ContentResolver.openInputStream`. Pasting the text in
remains the other way, and is the only one for the API keys.

**The one place a picker's answer can be caught is `ComponentActivity.onActivityResult`.** A
result is delivered to the activity, and the members a fragment is handed one through are
renamed by the minifier — `androidx.fragment.app.Fragment.onActivityResult` is not in the dex at
all. `onActivityResult` itself overrides a method of the framework's, so its name is fixed, and
`androidx/activity/ComponentActivity` carries one that every activity in the app inherits;
`PickAFile.whatCameBack` is called from there and answers to one request code of its own. Keep
that code under 65536: `FragmentActivity.onActivityResult` dispatches anything with the top
sixteen bits set to a fragment and never reaches `super`.

**A multi-line `EditText` with no maximum fills the dialog it is in.** A certificate read out of
a file is four thousand characters, and a field given only `setMinLines` grows to all of them —
a swipe over it then scrolls the field rather than the dialog, and the password row underneath
becomes unreachable, in the one dialog where a password is needed. `setMaxLines` as well as
`setMinLines`.

**`trimIndent()` is applied after interpolation**, so a template holding `${rows}` is indented
by however far the rows are. For a written XML file that puts four spaces in front of the
declaration, and the patch then fails while the APK is rebuilt with
`Unexpected token (position:[1:5])` — naming neither the file nor the line. Build such a file
line by line instead.

**`chain.proceed` throws where a region is blocked at the connection**, rather than returning a
reply to inspect. A route that reads the reply to decide whether to step in therefore has to
catch `IOException` as well, or it will fail to do anything in exactly the case it exists for.

**A client certificate is per host, never per service.** The server decides when to ask for
one, and the certificate names whoever holds it, so a certificate kept for "Rimgo" would be
handed over by whichever instance asked for one — including an instance asking precisely in
order to find out who is reading. Each instance is offered the certificate attached to it and
nothing else.

**Testing the emulator's networking against the host is a trap.** `10.0.2.2` is slirp's alias
for the host's loopback and is unreliable under load: the proxy accepts the connection, the
guest never completes it, and the app eventually fails with `ECONNABORTED (Software caused
connection abort)` while the proxy logs a read timeout — from the same device where
`toybox nc 10.0.2.2 <port>` answers fine. `adb reverse` did not forward either. What works is a
container with **no published ports**: the emulator reaches it on the docker bridge
(`172.17.0.2`) and nothing is bound on a host interface. The same run then worked first time.

**`adb shell input text` truncates at about 100 characters**, and a second call does not append
— it inserts wherever the cursor is, so chunking interleaves the text. Anything longer than a
password cannot be typed into the app from a script, which means a pasted certificate cannot be
got onto the device through the test harness at all. The certificate reading is covered by
`test/test_request_parsing.py` instead, where it is deterministic.

**`uiautomator dump` leaves the last dump behind when it fails, and reading it back is
indistinguishable from reading the screen.** It refuses to dump until the window goes idle, and
a window with an autoplaying video in it never does — so the command writes nothing, the
previous `/sdcard/ui.xml` is still there, and `cat` hands back a screen from several minutes
ago that looks entirely plausible. That is how a dialog that `dumpsys window` said was not
focused went on appearing in every reading. Delete the file first and refuse an answer that
holds no `<hierarchy`; where it will not dump at all, `screencap` is the thing that always
tells the truth.

**The guest's own numbers say whether the emulator is actually starved.** `adb shell top` and
`adb shell cat /proc/loadavg` are a few seconds and settle in one go what the host's load
average only suggests: an emulator that was reported as CPU-starved was in fact **383% idle at
a guest load of 1.15**, and swapping inside its own 2.5 GB — the AVD's memory is fixed whatever
the host has spare. `am kill-all` and force-stopping Chrome freed 700 MB of it.

**Every `adb install -r` leaves the app running interpreted.** ART compiles it in the
background, and until it has, a first launch is slow enough to be declared unresponsive —
which is why ANRs cluster immediately after a reinstall and look like whatever was just
changed. `adb shell cmd package compile -m speed -f com.laurencedawson.reddit_sync` takes about
nine seconds and takes the question away. `wm size 540x1200` with `wm density 240` quarters
what a software-rendered emulator has to draw, and `wm size reset` puts it back.

**An ANR on this emulator is usually the host.** Every one seen here read
`Waited 5000ms for FocusEvent`, with the skipped frames and the `Davey!` lines belonging to
`system_server` rather than to the app, and one of them landed on Sync's own Backup screen
before any patched screen had been opened. Check `/proc/loadavg` before believing a patch
caused it; software rendering plus a loaded host is enough on its own, and `uiautomator dump`
forces a main-thread traversal every time it is called. The ANR trace names the thread that was
stuck: one read here was the main thread inside `hwui`'s `RenderProxy`, waiting on the render
thread, with nothing of ours anywhere on the stack. `adb shell dumpsys dropbox --print` is where
to read it from.

**The emulator leaves stale tiles, which read as views drawn in the wrong place.** A capture
taken after the bar's items were laid out again showed a navigation item's icon, complete with
its selected pill, floating in the content area a third of the way down the screen. There was no
such view: `uiautomator dump` showed a clean hierarchy with the item only in the bar. It is the
software renderer failing to clear what it drew. Forcing a full redraw — a rotation does it —
takes it away, which is what tells a stale tile from a layout bug, and a control run with the
patch changing nothing shows it just the same.

**`printDebug` is off unless the device says otherwise, and nothing says so.** The shared
library gates it on `morphe_debug`, which this bundle has no settings UI for, so a diagnostic
written with `Logger.printDebug` produces nothing at all and reads exactly like code that never
ran. Writing `<boolean name="morphe_debug" value="true" />` into
`shared_prefs/morphe_prefs.xml` turns it on for the whole extension. `printInfo` is always
logged, which is why the toastless `printInfo` is also what a diagnostic should use if the
device cannot be reached.

**Settings can be driven from a script without root.** `adb root` is refused on this image, but
a build carrying `Enable Android debugging` can be reached with `run-as`, which makes the
per-account settings file readable and writable — so a patch with settings can be put through
every combination of them by force-stopping the app, writing the file, and launching again,
rather than by tapping switches. `run-as` cannot read `/sdcard`, so the file goes via
`/data/local/tmp` with `chmod 644`. Tapping a `SyncCheckBoxPreference`'s switch directly often
does not register on this emulator; tapping the row's words does.

**YouTube's embedded player refuses a page that has no origin of its own, and that is the whole
of why it would not play.** Sync's own YouTube player is the retired Android Player API, which
binds to a service the YouTube app no longer has, so it never starts and a stand-in has to put
the embed up itself. Four ways of doing that were measured against the same video, and three of
them answer *This video is unavailable, error 152 - 4*:

| how the page holding the embed is loaded | plays |
| --- | --- |
| `loadDataWithBaseURL`, whatever base URL is named | no |
| the embed itself as the whole document, with or without a `Referer` | no |
| served by `shouldInterceptRequest` at an address on `youtube.com` | no |
| served by `shouldInterceptRequest` at an address on any other host | **yes** |

So it is the *origin* that decides, not the host the embed is asked of —
`youtube-nocookie.com` fails from an opaque origin and the ordinary host plays from a real one.
A base URL does not give a document an origin: content handed to a WebView is opaque whatever is
named beside it. Being framed by `youtube.com` itself is refused too, since an embed is built to
be framed by a third party. The only way to be one in a WebView is to answer for an address
rather than to hand over a document, and the address needs no owner: `sync-up.invalid` is a
reserved name that can never resolve, nothing is ever asked of it, and it plays.

`m.youtube.com/watch` plays as well and needs none of this, but it is the whole mobile site —
masthead, comments, Shorts, recommendations — so it is a fallback rather than a player.

**A WebView draws its own poster over a video that has not started, and it is stretched.** Before
the first frame arrives the view puts a grey play button over the `<video>` element, scaled to
whatever shape that element is, so on a full width player it is a wide grey band with a smeared
ellipse in it — which reads as something being broken rather than as something loading. It cannot
be turned off, but what is drawn is whatever `WebChromeClient.getDefaultVideoPoster()` hands
back, so handing back a single transparent pixel takes it away. Measured by capturing thirty
frames across a cold start, twice each way: ten of thirty frames carried the grey box without the
override and none did with it — the one grey frame left was the film's own title card.

**Dead endpoints Sync still calls.** Worth knowing before diagnosing a media bug:

- `api.gfycat.com` and `gfycat.com` — DNS no longer resolves at all.
- `api.redgifs.com/info` — 404, removed. Sync calls it first when opening a RedGifs link.
- `images.syncforreddit.com` — DNS no longer resolves. Sync's Imgur proxy, answered locally by
  `FixImgurProxyPatch`.
- `ap.syncforreddit.com` — Sync's own proxy, still up but answers 401 to everything without a
  subscriber token. `/stats.json` is open and says what it is: a cache of website previews.
  **One host, three jobs**, all through `/image?url=`, and each needs different handling:
  an Imgur picture or album (`imgur-album-<id>`), a whole page whose picture is wanted, and
  `redgifs-<id>` / `gfycat-<id>`, which Sync asks for the *video* when the `enhancedAutoPlay`
  setting is on. Three interceptors of ours want that one path, so each claims only its own and
  passes the rest down the chain: `FixImgurProxyPatch` first, then `RedirectGfycatPatch` for the
  two video tokens, then `WebsitePreviewImagePatch` for a page. Reissuing the request against
  whatever `url=` holds is right for a picture and hands HTML to an image decoder for a page. A
  preview that draws a broken image with no sign of our interceptor in the log is this: another
  interceptor took it first.
- `api.pushshift.io` — 403 without moderator credentials. Sync's own *Restore comment* row asks
  it, but that row is behind `t7.d0.e()`, a remote flag that is off, so it never appears; the
  Ultra unlock does not turn it on, since it only rewrites `t7.d0.d()` where `uc.b.j()` is asked
  beside it. `UndeleteRedditPatch` covers the same need from Arctic Shift and the Wayback
  Machine.
- `imgur-apiv3.p.rapidapi.com/3/image` — where the *stock* app uploads a picture. Its RapidAPI
  subscription lapsed (403 *You are not subscribed to this API*), but `Spoof client` has always
  rewritten that URL to `api.imgur.com/3/image`, so a patched copy never asks it. What was left
  failing is the Client-ID beside it: Sync's `981c2f80e996ca3` is shared by every copy and spent
  — Imgur answers an upload with it `x-ratelimit-clientremaining: 0`, while the identical request
  with a fresh ID answers 200 and returns the `data.link` Sync reads. `Spoof client` now carries
  an `imgur-client-id` option for that, defaulting to Sync's own so nothing borrowed is shipped.
  The stale `x-rapidapi-*` headers are still sent and Imgur ignores them. The upload also sits
  behind a remote switch, `reddit-sync-development/master/api/upload.json`, currently
  `{"enabled": true}` — when that is false Sync says *Upload to Imgur is not currently
  available* and never issues the request at all.

  **Rate limits will lie to you here.** Both RapidAPI and Imgur answer a burst of probes with
  *Too many requests*, which reads exactly like a dead key. Space the calls out and re-read
  before concluding anything: `api.tumblr.com` was written up as broken on a single 429 and is
  in fact fine.
- `sli.mg`, `api.eroshare.com`, `i.lvme.me`, `picsarus.com`, `vid.me` — services that shut down
  years ago. Nothing to route them to; the content is gone at the source.
- `67.205.181.214` — a house ad loaded into a WebView when AdMob fails. Dead, and unreachable
  anyway once `Disable ads` is applied.

**A wiki page can exist on the website and be missing from the API.** Since May 2025 a
subreddit has a new wiki beside the old one, and the two no longer share pages; the API every
app reads, `/r/<name>/wiki/<page>`, serves only the old. A page written on the new one answers
`{"reason":"PAGE_NOT_FOUND"}` there and is not in `/wiki/pages`, while `www.reddit.com` shows
it — measured on r/ClashOfClans `resourcesandtools`, linked from the subreddit's own pinned post
(issue #93). Sync's `WikiBottomSheetFragment.onErrorResponse` only said *Error loading wiki*;
`wikiPagesPatch` opens a 404 or 403 in a browser instead. Its `X3()` (the base sheet's string)
holds the tapped link, and Volley keeps `networkResponse` and `statusCode` by name. A wiki link on
`sh.reddit.com` goes to the browser from index 0 of `Ly7/b;->b` before Sync is asked: the
subreddit's old index links its new one that way, and Sync opened the old index again. Every
page the sheet draws gets an *Open the new wiki* `ContentChip` above it, added to `mContent`
(ButterKnife-named, an `HtmlTableView` that is a `LinearLayout`) from the end of `onResponse`.
Sync fills a chip in its sheets' own color, so the chip is given an outline (`Chip.S`/`T`) or it
has no edge; checked in all three styles, light and dark, and in tablet mode.

**Searching subreddits empties out under a burst, and that is Reddit's.** `/subreddits/search.json`
answers 200 with a 122 character listing holding no children once it has been asked a few times
in quick succession, which Sync draws as the search's own title over *This sub has no posts*. It
looks exactly like a search that is broken, and it is not: the suggestions underneath the search
field come from `/api/search_subreddits`, which goes on answering normally throughout, so the
account and the connection are plainly fine. Measured here — two queries answered with 250 KB,
every query after that with 122 bytes for several minutes including across a one minute pause,
then 211 KB and 250 KB again with nothing changed. Nothing of ours touches it: the undelete
interceptor passes a listing it has not changed straight through, and its log line says how many
characters came off the wire. Wait it out rather than looking for a patch to blame.

**Not dead, despite appearances.** Checked and working, so do not "fix" them:

- `todo.syncforreddit.com` — serves the launcher icons, `licenses.html`, and the translate
  marker images. Alive.
- `backend.deviantart.com/oembed` — alive over **https**; Sync asks over `http` and OkHttp
  follows the 301, and the manifest sets `usesCleartextTraffic="true"` so the request starts.
  A made-up deviation URL answers 404, which is easy to mistake for a retired endpoint.
- `api.tumblr.com` — Sync's shared `api_key` still works. It answers 429 *Limit Exceeded* under
  a burst, which is a shared key being busy, not a retired one.
- `raw.githubusercontent.com/laurencedawson/reddit-sync-development`, `api.streamable.com`,
  `reddit.statuspage.io`, `syncapps.io`, `api.redgifs.com` itself — all answering.

### The flair list: two endpoints, a 403, and a cache

**The Flairs chip's list asks `/r/<name>/api/link_flair.json` and reads `text` alone**
(`Ly8/j0;`, sheet `Lt9/i1;`), so a flair of emoji and words was drawn as its codes and still
escaped. `link_flair_v2` (what the posting picker `Ly8/i0;` uses) carries `richtext` with each
emoji's `a` code and `u` picture, so `FlairListPatch` asks it first and notes the pictures, and
`FlairEmoji` covers each code in the list's words with an `ImageSpan`, leaving the characters,
since a tap searches `flair:"<text>"` and Reddit stores the codes.

**Reddit answers both lists 403 wherever readers cannot pick their own post flair**, measured on
r/interestingasfuck, r/wholesomememes, and others. The flairs a subreddit uses are on its posts
(`link_flair_text`, `link_flair_richtext`), so its hot and new posts are read instead, and a
subreddit whose posts carry none (r/interestingasfuck uses none) is said to have none, through
the sheet's own error toast, rather than *Error loading post flairs*.

**Sync keeps the list for an hour and reads it back without asking** (`setShouldCache(1)` and a
one-hour cache entry), so after a restart the interceptor never runs and nothing would say which
picture a code is. The pictures are kept in `sync_up_flair_emoji`, a file of ours: public
addresses, nothing a backup needs to leave out. Note when testing that the list is cached by
subreddit, and a subreddit already opened in the hour shows what was cached.

### Predictive back everywhere: how it is built, and what it found

**The libraries cannot be upgraded to get it for free.** androidx.activity 1.5, fragment 1.3.6
and Material 1.9.0-alpha01 predate predictive back, and R8 merged and renamed them into Sync's
own code, which calls their members by those renamed names: swapping a newer version in would
leave every call reaching nothing. Everything here is framework API: `OnBackAnimationCallback`
from Android 14, a plain `OnBackInvokedCallback` on 13.

**Every screen opts in, and each works out what back does on every frame.** `PredictiveBack`
attaches to every `BaseActivity` and settles one of three modes in a pre-draw listener:
*inside* (Sync's back would act within the screen: the main feed's tab, home feed, drawer or
exit confirmation, read from `MainActivity.onKeyUp`'s own branches; a subreddit window's panel;
a web page's history), *peek* (the screen closes and what is beneath can be drawn), or *none*
(no callback of ours, so Android does what it does, which at the root is its own way home).
*Inside* and every screen named by the patch as handling back itself hand the screen a back key
through `onKeyUp`, so what back did before is exactly what it does now. A screen opaque because
Sync's *Swipe to dismiss* is off is made see-through as the gesture starts, through the same
switch Sync's swipe flips, and put back if the gesture is let go of.

**The viewer is handed to Sync's own close.** Carrying the viewer off and then calling its back
played two closes, the second being Sync's shared-element return into the thumbnail, with a black
frame between. The picture shrinks in place with the finger instead, comes back to full size in
90ms on release, and `Q0` takes it from there.

**Every dialog and popup the app shows is found by its call site.** `Dialog.show()`, a builder's
`show()` (the dialog is the `move-result`), and `PopupWindow.showAsDropDown`/`showAtLocation` are
each followed by a call to `BackWindows`, which registers a callback on that window's own
dispatcher: a bottom sheet sinks and narrows, a top sheet rises, a dropdown or popup shrinks toward
where it opened, a dialog shrinks toward its middle, and the dim behind lightens. 61 dialog sites
and 4 popup sites, androidx's `DialogFragment` among them, which covers every sheet.

**With predictive back on, no window is sent the back key, and Sync's dialogs listen for it.**
`EditFragment`'s key listener asks about a typed draft (*Discard?*, with *Save draft*) before the
comment editor closes, and `SubredditsBottomSheetFragment`'s clears the Explore search before the
sheet closes. The opt-in this bundle shipped in v1.19.0 silenced both, so a back in the editor
threw a typed comment away unasked, measured on a build of that code. `BackWindows.keyTaken` hands
a dialog a back key, down then up, as the gesture completes and before anything is drawn going; a
dialog that takes it stays and is drawn back into place, and only one that does not is closed. A
dialog with no listener takes nothing, since `Dialog.onKeyUp` does nothing with back once
predictive back is on. Any new dialog listening for back is covered by this; a new screen that
handles back in `onKeyUp` or `onKeyDown` is named by the patch from the bytecode.

**Whether a dialog can be cancelled cannot be asked on Android 17**: `Dialog.mCancelable` is not
reachable by reflection (`NoSuchFieldException`). The patch notes it where the app says it: each
`setCancelable(boolean)` on a dialog, each on a builder, and the builder a `show()` is called on.
A dialog that cannot be cancelled is never drawn going, and nor is anything covering the screen,
which is what the PIN lock is: shrinking it would show the app behind the lock. Measured with a
PIN set: the cover held whole through a held gesture and a completed one.

**A back gesture's first touch reaches the app before Android claims it.** A popup closes on any
touch outside it, and the Expressive dropdown closed on its outside layer's `ACTION_DOWN`, so both
were gone before the gesture could draw them. The popup ignores an outside touch in the screen's
back-gesture edges (read off the screen it opened over, since a popup's own window is not told
them), and the dropdown closes on `ACTION_UP`.

**Driving it from a script, three things that read as bugs and are not.** A thread reopened by
its link comes back scrolled where it was left, with the toolbar collapsed, so a tap on its menu
lands on nothing. A swipe injected while a screen is still opening can be dropped. And a Chrome
first-run screen left in a task from an earlier tap sits under Sync's and is what back lands on.
`ba/sweep.sh`-style sweeps (open, cancel a gesture, complete one, check the screen in front and the
crash buffer) across the three styles, swipe to dismiss on and off, and tablet mode are what this
was checked with: 66 phone and 42 tablet checks, all passing with no crashes.

**Predictive back: Android draws the peek only over an opaque window, and Sync's are not.**
Opting in (`android:enableOnBackInvokedCallback`) works: every screen still goes back, and
Android 13 and later stop sending the back key to the screens that opt in. But the thread reports
`occludesParent=false`, because Sync makes it see-through for its own swipe back, and the window
manager's log (`wm logging enable-text WM_DEBUG_BACK_PREVIEW`) shows `backType=TYPE_CALLBACK`, so
the system draws the arrow and nothing else. The system Settings app, opaque, animated in the same
gesture. What is underneath is already being drawn, though, so `PredictiveBack` registers an
`OnBackAnimationCallback` on the screens that only close on back and moves the window itself:
shrunk, rounded, and shifted with the finger, then carried off and closed, or put back.
`SwipeBack.isSeeThrough` says whether the window really is see-through, since one that is not
would show black around it. Settings search has none because Sync never makes it see-through.

**The peek dims what is beneath the way Sync's own drag does**, by moving the window's content
rather than the window and drawing Sync's shade (black, `(1 - moved / width) × 0.6`) as the
window's background behind it. Being in the top window, it dims a sheet left open beneath as
well. **The shade's 60% has to be in the color, not only in its alpha**: a window decides whether
its background is opaque as it is handed one, and an opaque black faded afterwards drew solid
black behind the screen instead of the feed, measured. Every child of the decor view moves as one,
pivoting on the decor's middle, and only the largest is given round corners.

**The *Copy...* sheet is `Lt9/y;`**, built in `A4`: *Copy title* and *Copy permalink*, then
*Copy selftext* where `xa.d.Y0()` is 2 (a text post) or *Copy link* otherwise, then *Copy
username*. Its tap handler copies `xa.d.N0()` whatever the post is, so `copyPostTextPatch` only
adds the text entry after the link where `N0()` is not empty. It is inserted where the jump from
the text-post branch lands, so a text post steps over it and keeps one entry.

**Settings and a subreddit's own window are given the peek too.** On a phone every settings
screen is a `PreferencesActivity` of its own (`M0` starts one with a `mode` extra), and on a
tablet a screen replaces the right pane with no back stack, so back closes either way; reading it
as "steps out of a screen first" was wrong. `CasualActivity` handled back in `onKeyUp` only to
close its side panel or drawer first (`a()` asks, `O0()` closes, both public), so it is no
longer excluded from the opt-in, and the peek asks `a()` itself and calls `O0()` instead of
moving the window. A subreddit held in the search panel is a task of its own, so the screen
beneath is looked for in another task where none is in the same one. **A slide always leaves to
the right**, the way a screen comes in, whichever edge the gesture began at. **A screen beneath with a
sheet up is left still**: a sheet is a window of its own, and moving the screen under it pulled
the two apart. A subreddit held in the search panel on a Fold opens with the panel still up, which
is how it was seen; on the emulator the panel closes as the subreddit opens. `hasSheetUp` finds a
sheet by shape: the fragment manager's one public method answering a `List` (`u0`) is its
fragments, and a sheet is a fragment holding a showing `Dialog`. The panel and drawer path
could not be reached on the emulator: with drawer navigation on, a subreddit window uses
`activity_casual_drawer`, but every drag from either edge is taken by Android's back gesture or
by Sync's own swipe back, and in three-button navigation by the swipe back alone. **Dragging a
post sideways in a feed hides it**, so test swipes in a feed leave hidden posts on the account;
unhide them from the profile's *Hidden* section.

**These screens do not close when asked to, which made the first version close twice.**
`BaseMaterialDragActivity.finish` posts the closing to the next frame (`m9/b` → `J0`), and `J0`
calls `finish` and sets Sync's slide with `overridePendingTransition` in the same breath. Asking
for no animation a frame later is too late. And `onBackPressed` goes through Android's
`finishAfterTransition`, later still, so checking `isFinishing` after it found a screen not yet
closing and put the window back. Measured from a reader's recording and on the emulator: the
post was carried off, came back at full size, and slid away again. Now the peek calls `finish`
itself, and the drag base's `overridePendingTransition` calls go through `PredictiveBack.closing`,
which asks for none only for the screen a peek has just carried off.

**The patch is applied by default and the peek is a choice, Slide until changed**
(`sync_up_predictive_back_style`: `off`, `shrink`, or `slide`, in a *Predictive back* category
after *Gestures* on General). With it off the screens still opt in, so a gesture shows Android's
arrow and closes the screen as before. **Slide** moves the screen beneath as well: it is one of
the app's own windows in the same process, found as the newest screen opened before this one in
the same task and not closing, and its decor view is moved from a quarter of its width aside into
place. Its translation is put back to nought whatever the gesture does, before closing as well
as on a cancel. A gesture begun while a screen is already being carried off is ignored, since
cancelling that animation would drop the close it ends in.

**Sync's drag shade starts as opaque black.** `ac/a` is the drag layout; `t()` ("Starting drag")
puts `D`, a black `ColorDrawable`, behind the screen, and only `computeScroll` sets its alpha, to
`(1 - left / width) * 0.6`. A frame drawn between the two shows the full black over a
see-through window, which a reader saw as a black flash when dragging a post away slowly.
`SwipeBack.scrimAtStart` sets the alpha before it goes behind. The emulator draws both in one
frame, so it cannot show the flash: the left strip measured 246 at rest and 103 on the drag's
first frame, before the fix and after alike. Note that `r()`, called from `onResume` through
`kb/b.c`, is what makes the window background transparent, so the window is clear at rest.

**A window kept opaque is still dragged with that clear background, which smears.** A subreddit
held open from the search panel is kept opaque once the app has been off the screen, since
nothing of ours is behind it, and Sync's swipe back then dragged it across a strip nothing ever
drew over: a reader's recording showed every frame of the screen left behind it. At the start
of a drag over a window that is not see-through, `SwipeBack` gives it a black background, as
dark as Sync's own shade at its darkest, and hands the old one back before the window is next
made see-through. Reproduced by holding a subreddit in the search panel, going home, coming
back through Recents, and dragging: the log says `dragged over black` and nothing smears.

**A screen beneath a see-through one is laid out around a keyboard that has gone.** Only the
screen in front is told the keyboard has gone, and the system goes on handing a covered screen
the keyboard's space: on a Fold the feed was told `ime:null` and then `ime:[0,0,0,870]` again
50ms later, under a subreddit held open from the search panel, with nothing in the app asking.
Behind an opaque screen nobody sees that; behind a see-through one the feed's bottom bar floated
where the keyboard had been and snapped down on the way back. Withdrawing the feed's own request
for the keyboard (`WindowInsetsController.hide`) took on the emulator and changed nothing on the
Fold, since the space came from the system. What works is `SwipeBack.cover`: from the moment a
screen of ours opens over another until that one resumes, its decor view's insets listener
leaves the keyboard out of what it is told. Measured on an Android 17 emulator at the Fold's
size: 208ms after the subreddit opened, the covered feed was handed 756 pixels of keyboard and
the listener left them out.

**It took a long round to reproduce, so note what was needed.** Android 16 never handed the
space back; an Android 17 image did, and only at `sw558dp` with the search opened from a bar
button. The image is `system-images;android-37.0;google_apis;x86_64`, whose metadata the old
`avdmanager` cannot read, so the AVD was made by copying `medium_phone.avd/config.ini`. Nor was
it a fresh install, a setting, a patch selection, or debugging: all were ruled out by builds
before the Android version was.

Screens that handle back in `onKeyUp`, `onKeyDown`, `dispatchKeyEvent`, or `onBackPressed` keep
the old behavior, found from the bytecode as the patch runs. The thread's `dispatchKeyEvent` handles
only the volume keys, so the test is whether the method asks about key 4. Note that
`opcode.name` is the smali name (`const/4`), so compare the `Opcode` itself. Hold a gesture
mid-way with `input motionevent DOWN`/`MOVE`, then take a screenshot, to see what it draws.

**Sync says "copied" through `gb.p`, in three shapes.** `c(Context, String)`, `d(String)` and
`e(String, Context)` are its passing messages; `Ld7/f;` `a`/`b`/`c`, `Lt9/y2;->r0`, the post
holders' select-text dialogs, `ShareReceiver` and Volley's error dialog each say a copy through
one of them. `copiedMessagesPatch` finds every method holding *copied to clipboard* or *Text
copied* and stands in for the call, so Android 13's own clipboard preview is not said twice.
Measured: an unpatched copy shows *Text copied to clipboard* on top of Android's preview.

**All of Sync's text shares end in `Intent.createChooser` on `Ld7/f;`** (`s`, `t` and `u`), so
one stand-in reaches every share. Android 14's `EXTRA_CHOOSER_CUSTOM_ACTIONS` takes
`ChooserAction`s; the sheet tints their icons itself, in both themes. The sheet already copies
the shared text, so only actions it cannot do are worth adding. A copy action needs a receiver
of ours declared in the manifest (`exported=false` works, since the `PendingIntent` is sent as
the app).

**A download's progress is `AbstractDownloadMediaJob.C(words, max, progress)`**, posting with
`NotificationManager.notify(int, Notification)`; `B(words, progress)` calls it with 100. A video
always passes -1, so its bar is indeterminate; an album counts pictures. Every ending cancels the
id first (`z` success, `A` failure, `onStopped`), so a promoted notification cannot outlive the
download. **Android 16 promotes it only with `POST_PROMOTED_NOTIFICATIONS`, an ongoing flag and
the extra `android.requestPromotedOngoing`** — `setRequestPromotedOngoing` is not in the API 36
SDK this builds against. Sync cancels a download by the notification's delete intent, which an
ongoing one cannot fire, so it is offered as a button. **The emulator saves a 100 MB video in a
couple of seconds**, and `adb emu network speed` does nothing on Wi-Fi; a slow CONNECT proxy set
with `settings put global http_proxy 10.0.2.2:<port>` is what holds a download open, and a video
already played is copied out of ExoPlayer's cache in a second whatever the network does.

**Sync asks for a picture with `GET_CONTENT` in two places**: `UploadImageDialogFragment
.onGalleryButtonClicked` (`image/*`) and the submit screen's `ma/n$f.onClick` (`*/*` with
`EXTRA_MIME_TYPES` png/jpg/jpeg). **Android 14 and later already route an `image/*`
`GET_CONTENT` to the photo picker**, so the patch matters most for the submit screen and older
versions. `ACTION_PICK_IMAGES` honors `EXTRA_MIME_TYPES` (measured: GIF, WebP and HEIC left out)
and wants *Done* tapped even for one picture. **Reddit's `api/media/asset.json` answers 403 with
a web page now and then**, to an unpatched copy as readily as a patched one; do not blame the
picker for it.

**A long press on a picture in the viewer is Sync's**: `SubsamplingViewVerticalDragLayout.f(Lbc/d;)`
sets it, and `ImageViewerFragment$p` shows or hides the controls. The zooming view's address is
its one `Uri` field, a `file://` into Sync's own cache. **The Files app refuses a dropped file
that is not from a storage provider** (`Reporting drop result: false`), so test a drop with a
message being written in Google Messages; `wm shell splitscreen moveToSideStage <task> 1` puts
an app beside Sync on the phone emulator.

**Picture-in-picture: the viewer stops the player only in its `onStop` (`ImageViewerFragment.n2`)**,
and a window in picture-in-picture is paused, not stopped, so playback carries on. Sync's
`isVideoPlaying()` answers whether there is a player, so ask ExoPlayer's own `isPlaying()` through
the view's `mPlayer`; ExoPlayer keeps its member names (`getVideoSize`). The viewers declared
`configChanges=uiMode` only, so they would be built again on the way into the small window; they
now handle size and orientation too, and **a zooming picture keeps the zoom of the old shape
unless `resetScaleAndCenter` is called** after a rotation or a fold. **Closing the small window
stops the viewer before it says it has left picture-in-picture**, so the viewer is finished when
it is stopped while still in it with the screen on; a screen switched off stops it too and must
not close it.

**The home gesture never calls for picture-in-picture in time; only auto-enter works there.**
From Android 12, swiping home takes the app off the screen before `onUserLeaveHint` can enter
anything, so the window has to have said beforehand, with `setAutoEnterEnabled(true)`. The
viewer says so every half second while it is resumed, and only while the video is playing. The
Home key, `input keyevent HOME`, and opening another app from a notification all still go
through `onUserLeaveHint`, which is why the first test passed: **test with a real swipe**, a
fast `input swipe` from the bottom edge (`624 1960 624 700 200` at 1248x1972). A slow one made
of `input motionevent` steps is read as Recents.

**Sync's download Delete button (`DeleteReceiver`) deletes nothing.** It calls
`DocumentFile.fromSingleUri(uri).delete()` on an address that is not a document, which fails
with `Unsupported call: android:deleteDocument`, ignores the answer, and says *Deleted!*.
`deleteDownloadPatch` stands in for the whole `onReceive`. Sync always asks for a folder before
it saves, so there is always a write grant for the folder the file is in.

**Sync's own comment navigation is four public members of `CommentsFragment`.**
`onNextClicked()`/`onPreviousClicked()` (which call `P3`/`Q3`) follow the reader's navigation
mode, as the volume keys do, and `nextLongPressed()`/`previousLongPressed()` jump to the end and
the top. ButterKnife binds them, so they keep their names. `navigationPillPatch` reaches them
through a stub, and checks at patch time that all four are still public.

**An album's pager has one page more than it has pictures.** `MultiImageActivity$j.c()` answers
the count plus one wherever there is more than one, and the last page is the grid of every
picture. A "last picture" that goes to `count - 1` opens the grid. The pager is
`HackyViewPager`, which only the album uses. On `ViewPager`, `t()` is getCurrentItem, `q()`
getAdapter, and `S(int, boolean)` setCurrentItem; on its adapter `a`, `c()` is getCount.

**A feed is stepped a post at a time with framework calls alone, and collapses the header as a
finger does.** The next post is the laid-out row starting nearest below the top. The previous one
is not laid out while the current row sits exactly at the top, so a `scrollBy` of one pixel
brings it in first. Each frame is reported through `startNestedScroll`,
`dispatchNestedPreScroll`, and `dispatchNestedScroll`, which RecyclerView keeps under the
framework's names: the header takes what it wants of each step and the list moves the rest, so
the header and the bottom bar collapse and come back exactly as under a finger. A plain
`scrollBy` leaves them where they were.

Two things about where "the top" is. The list runs under the status bar once the header has
collapsed, so the line is below the window's top inset, measured with `getLocationInWindow`.
And a subreddit's banner pads the list without clipping to it, so that padding scrolls away and
only counts where `getClipToPadding()` is true. Because the header moves the list while it
scrolls, the step is worked out again on every frame from where the row really is, rather than
as a distance fixed at the start.

**At the very top, the header has to be put away before the first post can be "at the top".**
The first post already sits at the top of the list there, so measuring in the list's own terms
finds nothing to move to and takes a press or two to get going. The next post is chosen on the
screen instead, by its distance from the status bar, so one press collapses the header and leaves
the first post at the top. Anything the list cannot take at the top is a pull to refresh:
`SwipeRefreshLayout` is the list's own nested-scroll parent, so `openHeader` (Top and Refresh)
sends the header's share from the refresh layout itself to the screen around it, past the
spinner, with one pixel reported as taken because Material's hide-on-scroll bar reads only
`dyConsumed`.

**Going up moves the list alone.** It used to scroll with the header as a finger does, which
brought back Sync's slim toolbar on the way and the whole large header at the top, and the
reader asked for neither. A plain `scrollBy` with no nested scroll started leaves the header and
the bottom bar where they are. Up stops at the first post rather than scrolling into the room a
subreddit's banner leaves above it, and dims there: `FIRST_AT` keeps the scroll offset at which
each list has its first post at the top.

**Whether the pill has faded is the app's, not the screen's.** Each screen has its own pill, and
each used to start bright and keep its own clock: a covered screen's fade went on counting, a new
page undid a fade, going back from a post that had faded showed the feed's pill bright, and a
pill that closed itself after fading came back as a bright button that then faded again. A
static `faded` is set by the fade and cleared only by a touch on the pill, every pill takes it
on from its first frame, and `resume` runs the clocks on the screen in front alone.

**A move timed by the clock jumps whenever a frame is slow, and Slides makes slow frames.** Its
posts are taller than the screen and frames of 150 to 350 ms come while they are laid out. The
first frame after such a stall carried the whole step, measured by logging the post's position
on every pre-draw: 487 px in one frame. A move now advances by at most 20 ms of its curve per
drawn frame, so a stall delays it rather than skipping part of it. Measured in all six view
types after the change: 14 to 22 frames per step, no frame carrying more than about a quarter of
a step, and nothing going backwards. `screenrecord` cannot settle this: the emulator recorded
35 frames in 3.3 seconds. **And a row can be rebound in the middle of a move**: Cards did it
once, and a move aimed at the old view stopped a third of the way. What was left is now carried
on from the list's scroll offset and the header's movement.

**Never ask the vibrator anything on the drawing thread.** Every call to it is a round trip to
another process, and the tick past each post is asked for from inside a frame, so on a phone a
slow drag across a row's edge stalled the thread and left it repainting in pieces (issue #87).
`Shaped` keeps what Android says (Touch feedback re-read twice a second, the motor and each
primitive once) and plays every effect from a thread of its own, `Shaped.send`.

**Every button on the bars is felt alike, through `Haptics.button`**: the bottom bar and the
side bar (`navigated`), Sync's floating button (`PostsFab.onClick`), its extras (`carryOut`),
the Expressive menu, and the comment bar (a touch listener, since its click listeners are Sync's
and `onNextClicked` is also what the volume keys and the pill call). A sheet a button opens does
not also swell, or the buttons that open sheets felt stronger than the rest. Measured with
`dumpsys vibrator_manager`, which lists each effect played with its primitive and scale.

**Sync's only vibration is a 10 ms one-shot buzz, and there is a log that proves a tap.**
`Lwc/o;->c(Z)V` (found by its `"vibrator"` string) asks `haptic_feedback_enabled`, then calls
`VibrationEffect.createOneShot(10, -1)`; its swipe actions (`gb/m.u`, `gb/k.u`) call it at each
step crossed, both ways, and the image peek calls it through `b()`. `hapticsPatch` answers both. **Every haptic has a switch of its own**: a key in `Haptics`, passed to
`felt`/`perform`/`allows` wherever it is played, and a row in the patch's `TRIGGERS`, which
writes the *Haptic feedback* page. A new one without both cannot be turned off. Nearly every message Sync pops up goes
through `gb.p`'s `c`, `d` and `e`, so a message saying something went wrong is felt from there
by its words; *Error loading album* is `MultiImageActivity.z1` calling `e`.
**`dumpsys vibrator_manager` lists every recent vibration** with the app, the usage, and what was
played (`Prebaked=TICK`, `[Primitive=QUICK_RISE(scale=0.30),Primitive=CLICK(...)]`), so a tap
can be measured on the emulator although nothing can be felt there. Its vibrator supports every
primitive, so a shaped tap is checked there and the fallback has to be reasoned about. Two things
of androidx keep their class names and are worth knowing: `SwipeRefreshLayout`'s drag is the
private `(F)V` reading the float field its release compares against, and
`TwoStatePreference.T()` is a switch row's click, calling the setter only where the change is
accepted. `MultiImageActivity$i.c(I)` is the album's page-selected.

**The two drag-to-close layouts are `ac/a` and `bc/a`, and what they drag is their first child.**
`ac/a` is the post's swipe back (the class its `"Starting drag"` log is in), moving its child
sideways; `bc/a` is the base of the viewer's `SubsamplingViewVerticalDragLayout` and
`CustomPhotoViewVerticalDragLayout`, moving it up or down. `Motion` registers each from its
constructors and reads the child's offset on every pre-draw, which sees a drag as it happens:
`computeScroll` is not a reliable place, since a hardware-drawn child moves without its parent
redrawing. A fling can finish within a frame or two on the emulator, which is why the first
frame of any drag plays a detent of its own. **Sync's video player has no gestures**: no double
tap and no volume swipe, and nothing in its code sets the volume. Its controls are buttons that
ButterKnife binds by name on `ImageViewerFragment` (`onGifButtonClicked`, `onVolumeButtonClicked`,
`onSpeedPlusClicked`, `onSpeedMinusClicked`, `onGifBackButtonClicked`), and the player's own
`pause`, `resume`, `mute` and `unmute` on `CustomExoPlayerView` are also called by the viewer
itself, so a change is only felt straight after a press. **On Android 17.0,
`View.setBackdropRenderEffect` is a blocked hidden API**, logged as `hiddenapi: ... denied`; it
is public from 37.2, and `getMethod` failing on 17.0 is what keeps the frosting off there.
**Two panes are told apart by `id/second_pane`** being shown, which is where Sync opens a post
beside the feed; `ya/a.v(post)` opens it there, and adds one of Sync's tabs for each.

**The bottom bar already sits over the feed, and Sync stops the screen above the gesture
handle.** The bar and the floating button are children of `activity_casual`'s
`CustomCoordinatorLayout`, over the feed: the list runs to y=1918 under a bar starting at 1738 on
a 1972 tall screen. The strip below 1918 is the system's own navigation bar background, colored
by Sync from several places (`BaseMaterialActivity.F0`, `BaseActivity.x0` and more), because
Sync targets API 33 and is not laid out edge to edge. `floatingBarPatch` asks the window for
`SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION` and a clear navigation bar while the floating bar shows,
and the list then runs to the bottom while the bar stays where it was. It is kept to on every
frame, since Sync colors the band again. `BottomNavigationBehavior` hides the bar by moving it
down its own height, so the floating bar is drawn inside the full-width view rather than by
shrinking it, and hides the same way.

**Sync paints the bar from its constructor**, in `SyncBottomNavigationView.R()`, which reads
`gb.i.F()` into `setBackgroundColor` and is called again through `h()`. The first call is before
the bar has a parent, so nothing beside it, such as the floating button, can be found then.
**Material centers the bar's row of buttons and caps each button's width**, so the row is often
narrower than the room it is given: three buttons came to 1137 of 1176 pixels. Uneven margins
move a centered child by half their difference, and a start gravity leaves the row against one
end of the floating bar. Equal margins and a `translationX` on the row and the shell together
keep the row in the middle of the floating bar wherever the bar is moved.
**The floating button's color is not its tint**: `setBackgroundTintList` with less alpha
changed nothing, while `getBackground().setAlpha` fades the fill and leaves the icon solid.
`setOutlineProvider` with an oval and `setClipToOutline(true)` makes Material's rounded square
round, shadow and all.

**A completed gesture carries on from what is drawn, never from a formula of the progress.**
Letting go of a dropdown jumped it in one frame from 95% size and 89% opacity to 92% and 58%,
because the close worked its start out from the gesture's progress with a different formula from
the drag's, and then faded from there: read on a device as the menu growing and then vanishing.
Measured by logging the view's scale and alpha on every pre-draw. Each close now reads the view's
own scale, alpha, and translation as it starts. Nothing here says whether a device sends
progress after the finger lifts (the emulator does not), and reading the view settles it either
way.

**The close's curve decides whether a slow screen shows a jump.** A decelerating curve puts most
of its change in the first frame, and in a thread, whose first frame after letting go came 30ms
late, a dropdown lost two thirds of its opacity at once; an accelerating one puts it in the last
frame, and the window went while the menu was still a third opaque. Material's standard curve
(0.4, 0, 0.2, 1), slow at both ends, is what holds on a busy screen. The feed draws fast enough
to hide either mistake, so test closes in a thread.

**A sheet's direction is read from the screen, not its parent.** With Glass's sheets along the
bottom the window runs under the status bar, so a sheet dropped from the toolbar sits 54px down in
its parent and was taken for a bottom sheet: it slid down, and since its distance was worked out
from its parent too, vanished half way. Its side and its distance off now come from
`getLocationInWindow` as the gesture starts.

**Going back inside the main screen is drawn on the content, not the window.** The Posts tab after
another, and the home feed after a subreddit opened in place, are the same `MainActivity`, so
nothing is beneath to show. `MainScreen.swaps` picks those two out of `keeps` (the side panel,
the drawer, and *Exit confirmation* change nothing on the screen), and the gesture shrinks and
dims the page: `content_wrapper` (`PostsFragmentFrameLayout`) and `appbar` (`PostsAppBarLayout`)
together, each pivoted on the coordinator's middle so they stay in register, while the bar and
the floating button stay still. Moving the content alone left an inbox's title, toolbar, and chips
standing while its list shrank, seen on a reader's Fold. The inbox is a tab of the main screen
only where the bar carries Sync's own Inbox (`sync_up_nav_inbox` at `-2`); an action standing
in for it opens `MessagingActivity`, which is a screen of its own and slides like any other. On release it fades out, back is handed over, and the content
grows in only once the feed's first post id (`RecyclerView.e0().o(0)`) has changed, since Sync
fetches the feed after back: growing in at once showed the old posts again, then a spinner.

**The Sync Up page holds at most twelve pages of gathered settings.** Each is a class of its own
(`SyncUpScreen.Group1` to `Group12`, ids 8001 to 8012) because androidx rebuilds a fragment from its
class name, and `SyncUpScreenPatch.MOST_GROUPS` holds the patch to it. Predictive back's eight
rows made it the ninth page, which failed the patch until four more were added.

**The audit.** `test/device/predictive-back-audit/` holds the per-menu runner and its judge; put
the `pbaudit` logger back into `BackWindows` to use it (it is removed before committing). Measured
on 2026-12-22 across Stock, Glass (floating and along the bottom), and Expressive, with menus as
dropdowns and as sheets, phone and tablet: every feed, thread, and comment menu, the account
switcher, Explore, the editor's *Discard?* sheet, and the pane handle's popup, each completed and
cancelled, with no jump, nothing left on screen, and every cancel back where it started.

**A sheet's window stays up while Material hides it.** Asked a frame after back, a sheet that
had just slid off read as still showing, and was drawn back into place. Whether back left a
window up is asked for up to 700ms before anything is put back.

**Sheets slide, the rest shrink.** A sheet follows the finger down by a quarter of its way off
(up, for one dropped from the top) at full size, and carries on off its edge; dropdowns and
popups shrink toward their button, and dialogs toward their middle.

**The viewer closes two ways, and its intent says which.** `AbstractImageActivity` reads the
boolean extra `transition`: true where it opened from a picture in the feed, which Sync's close
draws it back into, and false where Sync's close is a fade at full size (List, and an album from
a thumbnail). Growing the picture back to full size before either close read as it swelling
before it went. With the return, the gesture hands over at once and eases its shrink out while
the return runs; with the fade, the picture is carried on shrinking and fading from where it was
let go, and Sync's fade (`AbstractImageActivity.Q0`'s `overridePendingTransition`) is answered
with none through `PredictiveBack.closing`, as a screen's slide is.

### Seven smaller patches, and what the device said

**`r/random` and `r/randnsfw` are retired, and Sync never says so.** The random sheet (`Lt9/m1;`)
asks for `r/random.json` or `r/randnsfw.json` through `Lr8/d;` and reads
`data.children[0].data.subreddit` out of the answer; Reddit now refuses both, and Sync closes the
sheet without a word. `RandomSubredditPatch` answers that request with a one-post listing naming
a subreddit, so everything after it is Sync's own. The pick comes from RedditRand
(`api.redditrand.com/reddit-runner/rand?nsfw=0|1`, answering `{"url":"/r/name/"}`), or from
Reddit's own subreddit search with a random word, which leans toward larger subreddits. Measured
on a device: three taps, three different subreddits, nothing sent to RedditRand with the setting
on Reddit search. **Random NSFW is an action, not a link.** It appears in *More actions* only where
`actions_random_nsfw` is on, and a link or search for `r/randnsfw` opens a subreddit of that name,
which is Sync's own behavior and never reaches the sheet.

**Other discussions asked a host that no longer answers.** `Ly8/k0;` builds
`https://ssl.reddit.com/submit.json?url=<link>`, which is a 301 to nothing useful.
`oauth.reddit.com/search.json?q=url:<link>` answers the same listing shape, and found 10 posts on
one link where `duplicates` found 9. `api/info?url=` answers 403, so it is not an alternative.

**A video uploaded into text is a `reddit.com/link/<post>/video/<id>/player` address**, which Sync
hands to a browser. `https://v.redd.it/<id>` plays in Sync's own viewer, so the address is
rewritten at index 0 of `Ly7/b;->b`, where the mirrors also hook. Whatever is injected there last
runs first. Uploaded videos are rare in text: a week of several large subreddits held none, and
a test address was built from an ordinary video post's id instead, which Reddit serves the same way.

**Sync throws a preview picture's caption away.** A Reddit picture in text is written
`[caption](https://preview.redd.it/…)`, and Sync's parser appends `&height=` to the address when
the size is known. The `&height` branch of `Lnc/d;->e` then reads the link's words with
`Loc/c;->r` and discards the result. `move-result-object` after that call is the only way to the
words, and the register chosen has to be written before it is next read. `v5` looked free across
the branch and held a float a few instructions later, which failed verification as
`register v5 has type Reference: java.lang.String but expected Float` and took the app down on
the first body with a picture. The patch now picks a register whose next touch is a write, and
hands the words to the extension at once.

**A picture span made taller for its caption must still be decoded at the picture's height.**
`shapeFor` asks Glide for the span's size and center-crops, so asking for the whole span, caption
room included, cut that much off the picture's sides. The 8dp gap under every picture had always
done this, too little to notice; a caption made it obvious.

**Most phones need no help here.** On a Galaxy Fold on Android 17, the refresh rate overlay
read 120 Hz in Sync with and without the patch: Samsung marks a scrolling window
`setFrameRateCategory category=high` by itself. The patch is for phones that keep an app at 60
unless it asks, which is why it is named for them.

**The emulator offers one display mode, at 60 Hz**, so a request for a higher refresh rate cannot
be seen there. Each window logs what it asked for, which is all the emulator can confirm.

**Predictive back: Android draws the peek only over an opaque window, and Sync's are not.**
Opting in (`android:enableOnBackInvokedCallback`) works: every screen still goes back, and
Android 13 and later stop sending the back key to the screens that opt in. But the thread reports
`occludesParent=false`, because Sync makes it see-through for its own swipe back, and the window
manager's log (`wm logging enable-text WM_DEBUG_BACK_PREVIEW`) shows `backType=TYPE_CALLBACK`, so
the system draws the arrow and nothing else. The system Settings app, opaque, animated in the same
gesture. What is underneath is already being drawn, though, so `PredictiveBack` registers an
`OnBackAnimationCallback` on the screens that only close on back and moves the window itself:
shrunk, rounded, and shifted with the finger, then carried off and closed, or put back.
`SwipeBack.isSeeThrough` says whether the window really is see-through, since one that is not
would show black around it. Settings search has none because Sync never makes it see-through.

**The peek dims what is beneath the way Sync's own drag does**, by moving the window's content
rather than the window and drawing Sync's shade (black, `(1 - moved / width) × 0.6`) as the
window's background behind it. Being in the top window, it dims a sheet left open beneath as
well. **The shade's 60% has to be in the color, not only in its alpha**: a window decides whether
its background is opaque as it is handed one, and an opaque black faded afterwards drew solid
black behind the screen instead of the feed, measured. Every child of the decor view moves as one,
pivoting on the decor's middle, and only the largest is given round corners.

**The *Copy...* sheet is `Lt9/y;`**, built in `A4`: *Copy title* and *Copy permalink*, then
*Copy selftext* where `xa.d.Y0()` is 2 (a text post) or *Copy link* otherwise, then *Copy
username*. Its tap handler copies `xa.d.N0()` whatever the post is, so `copyPostTextPatch` only
adds the text entry after the link where `N0()` is not empty. It is inserted where the jump from
the text-post branch lands, so a text post steps over it and keeps one entry.

**Settings and a subreddit's own window are given the peek too.** On a phone every settings
screen is a `PreferencesActivity` of its own (`M0` starts one with a `mode` extra), and on a
tablet a screen replaces the right pane with no back stack, so back closes either way; reading it
as "steps out of a screen first" was wrong. `CasualActivity` handled back in `onKeyUp` only to
close its side panel or drawer first (`a()` asks, `O0()` closes, both public), so it is no
longer excluded from the opt-in, and the peek asks `a()` itself and calls `O0()` instead of
moving the window. A subreddit held in the search panel is a task of its own, so the screen
beneath is looked for in another task where none is in the same one. **A slide always leaves to
the right**, the way a screen comes in, whichever edge the gesture began at. **A screen beneath with a
sheet up is left still**: a sheet is a window of its own, and moving the screen under it pulled
the two apart. A subreddit held in the search panel on a Fold opens with the panel still up, which
is how it was seen; on the emulator the panel closes as the subreddit opens. `hasSheetUp` finds a
sheet by shape: the fragment manager's one public method answering a `List` (`u0`) is its
fragments, and a sheet is a fragment holding a showing `Dialog`. The panel and drawer path
could not be reached on the emulator: with drawer navigation on, a subreddit window uses
`activity_casual_drawer`, but every drag from either edge is taken by Android's back gesture or
by Sync's own swipe back, and in three-button navigation by the swipe back alone. **Dragging a
post sideways in a feed hides it**, so test swipes in a feed leave hidden posts on the account;
unhide them from the profile's *Hidden* section.

**These screens do not close when asked to, which made the first version close twice.**
`BaseMaterialDragActivity.finish` posts the closing to the next frame (`m9/b` → `J0`), and `J0`
calls `finish` and sets Sync's slide with `overridePendingTransition` in the same breath. Asking
for no animation a frame later is too late. And `onBackPressed` goes through Android's
`finishAfterTransition`, later still, so checking `isFinishing` after it found a screen not yet
closing and put the window back. Measured from a reader's recording and on the emulator: the
post was carried off, came back at full size, and slid away again. Now the peek calls `finish`
itself, and the drag base's `overridePendingTransition` calls go through `PredictiveBack.closing`,
which asks for none only for the screen a peek has just carried off.

**The patch is applied by default and the peek is a choice, Slide until changed**
(`sync_up_predictive_back_style`: `off`, `shrink`, or `slide`, in a *Predictive back* category
after *Gestures* on General). With it off the screens still opt in, so a gesture shows Android's
arrow and closes the screen as before. **Slide** moves the screen beneath as well: it is one of
the app's own windows in the same process, found as the newest screen opened before this one in
the same task and not closing, and its decor view is moved from a quarter of its width aside into
place. Its translation is put back to nought whatever the gesture does, before closing as well
as on a cancel. A gesture begun while a screen is already being carried off is ignored, since
cancelling that animation would drop the close it ends in.

**Sync's drag shade starts as opaque black.** `ac/a` is the drag layout; `t()` ("Starting drag")
puts `D`, a black `ColorDrawable`, behind the screen, and only `computeScroll` sets its alpha, to
`(1 - left / width) * 0.6`. A frame drawn between the two shows the full black over a
see-through window, which a reader saw as a black flash when dragging a post away slowly.
`SwipeBack.scrimAtStart` sets the alpha before it goes behind. The emulator draws both in one
frame, so it cannot show the flash: the left strip measured 246 at rest and 103 on the drag's
first frame, before the fix and after alike. Note that `r()`, called from `onResume` through
`kb/b.c`, is what makes the window background transparent, so the window is clear at rest.

**A window kept opaque is still dragged with that clear background, which smears.** A subreddit
held open from the search panel is kept opaque once the app has been off the screen, since
nothing of ours is behind it, and Sync's swipe back then dragged it across a strip nothing ever
drew over: a reader's recording showed every frame of the screen left behind it. At the start
of a drag over a window that is not see-through, `SwipeBack` gives it a black background, as
dark as Sync's own shade at its darkest, and hands the old one back before the window is next
made see-through. Reproduced by holding a subreddit in the search panel, going home, coming
back through Recents, and dragging: the log says `dragged over black` and nothing smears.

**A screen beneath a see-through one is laid out around a keyboard that has gone.** Only the
screen in front is told the keyboard has gone, and the system goes on handing a covered screen
the keyboard's space: on a Fold the feed was told `ime:null` and then `ime:[0,0,0,870]` again
50ms later, under a subreddit held open from the search panel, with nothing in the app asking.
Behind an opaque screen nobody sees that; behind a see-through one the feed's bottom bar floated
where the keyboard had been and snapped down on the way back. Withdrawing the feed's own request
for the keyboard (`WindowInsetsController.hide`) took on the emulator and changed nothing on the
Fold, since the space came from the system. What works is `SwipeBack.cover`: from the moment a
screen of ours opens over another until that one resumes, its decor view's insets listener
leaves the keyboard out of what it is told. Measured on an Android 17 emulator at the Fold's
size: 208ms after the subreddit opened, the covered feed was handed 756 pixels of keyboard and
the listener left them out.

**It took a long round to reproduce, so note what was needed.** Android 16 never handed the
space back; an Android 17 image did, and only at `sw558dp` with the search opened from a bar
button. The image is `system-images;android-37.0;google_apis;x86_64`, whose metadata the old
`avdmanager` cannot read, so the AVD was made by copying `medium_phone.avd/config.ini`. Nor was
it a fresh install, a setting, a patch selection, or debugging: all were ruled out by builds
before the Android version was.

Screens that handle back in `onKeyUp`, `onKeyDown`, `dispatchKeyEvent`, or `onBackPressed` keep
the old behavior, found from the bytecode as the patch runs. The thread's `dispatchKeyEvent` handles
only the volume keys, so the test is whether the method asks about key 4. Note that
`opcode.name` is the smali name (`const/4`), so compare the `Opcode` itself. Hold a gesture
mid-way with `input motionevent DOWN`/`MOVE`, then take a screenshot, to see what it draws.

**Sync says "copied" through `gb.p`, in three shapes.** `c(Context, String)`, `d(String)` and
`e(String, Context)` are its passing messages; `Ld7/f;` `a`/`b`/`c`, `Lt9/y2;->r0`, the post
holders' select-text dialogs, `ShareReceiver` and Volley's error dialog each say a copy through
one of them. `copiedMessagesPatch` finds every method holding *copied to clipboard* or *Text
copied* and stands in for the call, so Android 13's own clipboard preview is not said twice.
Measured: an unpatched copy shows *Text copied to clipboard* on top of Android's preview.

**All of Sync's text shares end in `Intent.createChooser` on `Ld7/f;`** (`s`, `t` and `u`), so
one stand-in reaches every share. Android 14's `EXTRA_CHOOSER_CUSTOM_ACTIONS` takes
`ChooserAction`s; the sheet tints their icons itself, in both themes. The sheet already copies
the shared text, so only actions it cannot do are worth adding. A copy action needs a receiver
of ours declared in the manifest (`exported=false` works, since the `PendingIntent` is sent as
the app).

**A download's progress is `AbstractDownloadMediaJob.C(words, max, progress)`**, posting with
`NotificationManager.notify(int, Notification)`; `B(words, progress)` calls it with 100. A video
always passes -1, so its bar is indeterminate; an album counts pictures. Every ending cancels the
id first (`z` success, `A` failure, `onStopped`), so a promoted notification cannot outlive the
download. **Android 16 promotes it only with `POST_PROMOTED_NOTIFICATIONS`, an ongoing flag and
the extra `android.requestPromotedOngoing`** — `setRequestPromotedOngoing` is not in the API 36
SDK this builds against. Sync cancels a download by the notification's delete intent, which an
ongoing one cannot fire, so it is offered as a button. **The emulator saves a 100 MB video in a
couple of seconds**, and `adb emu network speed` does nothing on Wi-Fi; a slow CONNECT proxy set
with `settings put global http_proxy 10.0.2.2:<port>` is what holds a download open, and a video
already played is copied out of ExoPlayer's cache in a second whatever the network does.

**Sync asks for a picture with `GET_CONTENT` in two places**: `UploadImageDialogFragment
.onGalleryButtonClicked` (`image/*`) and the submit screen's `ma/n$f.onClick` (`*/*` with
`EXTRA_MIME_TYPES` png/jpg/jpeg). **Android 14 and later already route an `image/*`
`GET_CONTENT` to the photo picker**, so the patch matters most for the submit screen and older
versions. `ACTION_PICK_IMAGES` honors `EXTRA_MIME_TYPES` (measured: GIF, WebP and HEIC left out)
and wants *Done* tapped even for one picture. **Reddit's `api/media/asset.json` answers 403 with
a web page now and then**, to an unpatched copy as readily as a patched one; do not blame the
picker for it.

**A long press on a picture in the viewer is Sync's**: `SubsamplingViewVerticalDragLayout.f(Lbc/d;)`
sets it, and `ImageViewerFragment$p` shows or hides the controls. The zooming view's address is
its one `Uri` field, a `file://` into Sync's own cache. **The Files app refuses a dropped file
that is not from a storage provider** (`Reporting drop result: false`), so test a drop with a
message being written in Google Messages; `wm shell splitscreen moveToSideStage <task> 1` puts
an app beside Sync on the phone emulator.

**Picture-in-picture: the viewer stops the player only in its `onStop` (`ImageViewerFragment.n2`)**,
and a window in picture-in-picture is paused, not stopped, so playback carries on. Sync's
`isVideoPlaying()` answers whether there is a player, so ask ExoPlayer's own `isPlaying()` through
the view's `mPlayer`; ExoPlayer keeps its member names (`getVideoSize`). The viewers declared
`configChanges=uiMode` only, so they would be built again on the way into the small window; they
now handle size and orientation too, and **a zooming picture keeps the zoom of the old shape
unless `resetScaleAndCenter` is called** after a rotation or a fold. **Closing the small window
stops the viewer before it says it has left picture-in-picture**, so the viewer is finished when
it is stopped while still in it with the screen on; a screen switched off stops it too and must
not close it.

**The home gesture never calls for picture-in-picture in time; only auto-enter works there.**
From Android 12, swiping home takes the app off the screen before `onUserLeaveHint` can enter
anything, so the window has to have said beforehand, with `setAutoEnterEnabled(true)`. The
viewer says so every half second while it is resumed, and only while the video is playing. The
Home key, `input keyevent HOME`, and opening another app from a notification all still go
through `onUserLeaveHint`, which is why the first test passed: **test with a real swipe**, a
fast `input swipe` from the bottom edge (`624 1960 624 700 200` at 1248x1972). A slow one made
of `input motionevent` steps is read as Recents.

**Sync's download Delete button (`DeleteReceiver`) deletes nothing.** It calls
`DocumentFile.fromSingleUri(uri).delete()` on an address that is not a document, which fails
with `Unsupported call: android:deleteDocument`, ignores the answer, and says *Deleted!*.
`deleteDownloadPatch` stands in for the whole `onReceive`. Sync always asks for a folder before
it saves, so there is always a write grant for the folder the file is in.

**Sync's own comment navigation is four public members of `CommentsFragment`.**
`onNextClicked()`/`onPreviousClicked()` (which call `P3`/`Q3`) follow the reader's navigation
mode, as the volume keys do, and `nextLongPressed()`/`previousLongPressed()` jump to the end and
the top. ButterKnife binds them, so they keep their names. `navigationPillPatch` reaches them
through a stub, and checks at patch time that all four are still public.

**An album's pager has one page more than it has pictures.** `MultiImageActivity$j.c()` answers
the count plus one wherever there is more than one, and the last page is the grid of every
picture. A "last picture" that goes to `count - 1` opens the grid. The pager is
`HackyViewPager`, which only the album uses. On `ViewPager`, `t()` is getCurrentItem, `q()`
getAdapter, and `S(int, boolean)` setCurrentItem; on its adapter `a`, `c()` is getCount.

**A feed is stepped a post at a time with framework calls alone, and collapses the header as a
finger does.** The next post is the laid-out row starting nearest below the top. The previous one
is not laid out while the current row sits exactly at the top, so a `scrollBy` of one pixel
brings it in first. Each frame is reported through `startNestedScroll`,
`dispatchNestedPreScroll`, and `dispatchNestedScroll`, which RecyclerView keeps under the
framework's names: the header takes what it wants of each step and the list moves the rest, so
the header and the bottom bar collapse and come back exactly as under a finger. A plain
`scrollBy` leaves them where they were.

Two things about where "the top" is. The list runs under the status bar once the header has
collapsed, so the line is below the window's top inset, measured with `getLocationInWindow`.
And a subreddit's banner pads the list without clipping to it, so that padding scrolls away and
only counts where `getClipToPadding()` is true. Because the header moves the list while it
scrolls, the step is worked out again on every frame from where the row really is, rather than
as a distance fixed at the start.

**At the very top, the header has to be put away before the first post can be "at the top".**
The first post already sits at the top of the list there, so measuring in the list's own terms
finds nothing to move to and takes a press or two to get going. The next post is chosen on the
screen instead, by its distance from the status bar, so one press collapses the header and leaves
the first post at the top. Anything the list cannot take at the top is a pull to refresh:
`SwipeRefreshLayout` is the list's own nested-scroll parent, so `openHeader` (Top and Refresh)
sends the header's share from the refresh layout itself to the screen around it, past the
spinner, with one pixel reported as taken because Material's hide-on-scroll bar reads only
`dyConsumed`.

**Going up moves the list alone.** It used to scroll with the header as a finger does, which
brought back Sync's slim toolbar on the way and the whole large header at the top, and the
reader asked for neither. A plain `scrollBy` with no nested scroll started leaves the header and
the bottom bar where they are. Up stops at the first post rather than scrolling into the room a
subreddit's banner leaves above it, and dims there: `FIRST_AT` keeps the scroll offset at which
each list has its first post at the top.

**Whether the pill has faded is the app's, not the screen's.** Each screen has its own pill, and
each used to start bright and keep its own clock: a covered screen's fade went on counting, a new
page undid a fade, going back from a post that had faded showed the feed's pill bright, and a
pill that closed itself after fading came back as a bright button that then faded again. A
static `faded` is set by the fade and cleared only by a touch on the pill, every pill takes it
on from its first frame, and `resume` runs the clocks on the screen in front alone.

**A move timed by the clock jumps whenever a frame is slow, and Slides makes slow frames.** Its
posts are taller than the screen and frames of 150 to 350 ms come while they are laid out. The
first frame after such a stall carried the whole step, measured by logging the post's position
on every pre-draw: 487 px in one frame. A move now advances by at most 20 ms of its curve per
drawn frame, so a stall delays it rather than skipping part of it. Measured in all six view
types after the change: 14 to 22 frames per step, no frame carrying more than about a quarter of
a step, and nothing going backwards. `screenrecord` cannot settle this: the emulator recorded
35 frames in 3.3 seconds. **And a row can be rebound in the middle of a move**: Cards did it
once, and a move aimed at the old view stopped a third of the way. What was left is now carried
on from the list's scroll offset and the header's movement.

**Sync's only vibration is a 10 ms one-shot buzz, and there is a log that proves a tap.**
`Lwc/o;->c(Z)V` (found by its `"vibrator"` string) asks `haptic_feedback_enabled`, then calls
`VibrationEffect.createOneShot(10, -1)`; its swipe actions (`gb/m.u`, `gb/k.u`) call it at each
step crossed, both ways, and the image peek calls it through `b()`. `hapticsPatch` answers both. **Every haptic has a switch of its own**: a key in `Haptics`, passed to
`felt`/`perform`/`allows` wherever it is played, and a row in the patch's `TRIGGERS`, which
writes the *Haptic feedback* page. A new one without both cannot be turned off. Nearly every message Sync pops up goes
through `gb.p`'s `c`, `d` and `e`, so a message saying something went wrong is felt from there
by its words; *Error loading album* is `MultiImageActivity.z1` calling `e`.
**`dumpsys vibrator_manager` lists every recent vibration** with the app, the usage, and what was
played (`Prebaked=TICK`, `[Primitive=QUICK_RISE(scale=0.30),Primitive=CLICK(...)]`), so a tap
can be measured on the emulator although nothing can be felt there. Its vibrator supports every
primitive, so a shaped tap is checked there and the fallback has to be reasoned about. Two things
of androidx keep their class names and are worth knowing: `SwipeRefreshLayout`'s drag is the
private `(F)V` reading the float field its release compares against, and
`TwoStatePreference.T()` is a switch row's click, calling the setter only where the change is
accepted. `MultiImageActivity$i.c(I)` is the album's page-selected.

**The two drag-to-close layouts are `ac/a` and `bc/a`, and what they drag is their first child.**
`ac/a` is the post's swipe back (the class its `"Starting drag"` log is in), moving its child
sideways; `bc/a` is the base of the viewer's `SubsamplingViewVerticalDragLayout` and
`CustomPhotoViewVerticalDragLayout`, moving it up or down. `Motion` registers each from its
constructors and reads the child's offset on every pre-draw, which sees a drag as it happens:
`computeScroll` is not a reliable place, since a hardware-drawn child moves without its parent
redrawing. A fling can finish within a frame or two on the emulator, which is why the first
frame of any drag plays a detent of its own. **Sync's video player has no gestures**: no double
tap and no volume swipe, and nothing in its code sets the volume. Its controls are buttons that
ButterKnife binds by name on `ImageViewerFragment` (`onGifButtonClicked`, `onVolumeButtonClicked`,
`onSpeedPlusClicked`, `onSpeedMinusClicked`, `onGifBackButtonClicked`), and the player's own
`pause`, `resume`, `mute` and `unmute` on `CustomExoPlayerView` are also called by the viewer
itself, so a change is only felt straight after a press. **On Android 17.0,
`View.setBackdropRenderEffect` is a blocked hidden API**, logged as `hiddenapi: ... denied`; it
is public from 37.2, and `getMethod` failing on 17.0 is what keeps the frosting off there.
**Two panes are told apart by `id/second_pane`** being shown, which is where Sync opens a post
beside the feed; `ya/a.v(post)` opens it there, and adds one of Sync's tabs for each.

**The bottom bar already sits over the feed, and Sync stops the screen above the gesture
handle.** The bar and the floating button are children of `activity_casual`'s
`CustomCoordinatorLayout`, over the feed: the list runs to y=1918 under a bar starting at 1738 on
a 1972 tall screen. The strip below 1918 is the system's own navigation bar background, colored
by Sync from several places (`BaseMaterialActivity.F0`, `BaseActivity.x0` and more), because
Sync targets API 33 and is not laid out edge to edge. `floatingBarPatch` asks the window for
`SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION` and a clear navigation bar while the floating bar shows,
and the list then runs to the bottom while the bar stays where it was. It is kept to on every
frame, since Sync colors the band again. `BottomNavigationBehavior` hides the bar by moving it
down its own height, so the floating bar is drawn inside the full-width view rather than by
shrinking it, and hides the same way.

**Sync paints the bar from its constructor**, in `SyncBottomNavigationView.R()`, which reads
`gb.i.F()` into `setBackgroundColor` and is called again through `h()`. The first call is before
the bar has a parent, so nothing beside it, such as the floating button, can be found then.
**Material centers the bar's row of buttons and caps each button's width**, so the row is often
narrower than the room it is given: three buttons came to 1137 of 1176 pixels. Uneven margins
move a centered child by half their difference, and a start gravity leaves the row against one
end of the floating bar. Equal margins and a `translationX` on the row and the shell together
keep the row in the middle of the floating bar wherever the bar is moved.
**The floating button's color is not its tint**: `setBackgroundTintList` with less alpha
changed nothing, while `getBackground().setAlpha` fades the fill and leaves the icon solid.
`setOutlineProvider` with an oval and `setClipToOutline(true)` makes Material's rounded square
round, shadow and all.

### Hidden previews and media badges: what Sync draws over a picture

**A hidden NSFW preview is the real picture under a color filter.** Sync loads it as usual and
`CustomImageView.getColorFilter` hands back a `PorterDuffColorFilter` painting the whole of it one
color wherever `i()` (the hide flag, set from `xa/d.Y()` by `PostThumbnailView.H` and
`kc/a.K`) says so. So a blur needs nothing reloaded: the filter is asked for as though the
picture were not hidden and the view is given a `RenderEffect` blur (Android 12 and later).
Sync never hides a spoiler's preview; `xa/d.T0()` is the spoiler flag, and answering `Y()` there
hides one the same way. A thread's own post is never covered, and Reddit already sends a
spoiler's picture blurred, so test covering in a feed, never in a thread (issue #89).

**The head of a thread is never asked whether it is hidden.** `kc/a.S()` marks the media view
`y` and calls `CustomImageView.A(true)`, and `getColorFilter` reads that flag back through `j()`
before `i()`: where it is set, the hide question is skipped and the filter is null. Covering it
there means answering that `j()` read, and the cover has to be put on again whenever the picture
changes, since Sync puts its filter on only as `w(Drawable)` sets a picture.

**Sync's media badge is one of a dozen pictures decoded once.** `RedditApplication.i()` decodes
each `play_*` drawable with `BitmapFactory.decodeResource` into a static, and `IndicatorView.b`
hands one to the badge view, a `wrap_content` view centered in its frame in all three layouts
that hold one. Which kind was handed over is read back by decoding the same drawables the same
way and comparing with `Bitmap.sameAs`, so none of Sync's tests is repeated and no minified field
name is written down (issue #90).

### Labeling AI pictures: a port of an open-source detector, checked against it

**`ui/aipatterns/PatternMatch` is a plain Java port of the quick check of Rinne414's
SynthID-detector** (MIT, 2.2.0, commit 196307b): the whole picture in eight orientations, then
unscaled crops of the generators' native sizes. Its slow search for screenshots is left out. The
patterns are upstream's `docs/patterns.bin`, bundled in `patches/src/main/resources/
sync_up_ai_patterns/` with its license and the datasets they were averaged from, and written into
the app's assets. Nothing in it touches Android, so it is checked on a desktop: a harness reading
each file with ImageIO and calling `check` agreed with the Python program on every one of 318
Reddit pictures, with no strength apart by more than 0.15. Repeat that whenever the patterns or
the arithmetic change. Google's official API (Verify AI) is allowlisted, and OpenAI has no
general detection endpoint, which is why it is done this way.

**Measured on Reddit's own files**: r/aiArt's top 100 of a month, 53 labeled; 100 photography
posts, 1 labeled (a 1254 x 1254 news picture, GPT Image's native size); every hit came from the
whole-picture stage, none from the crops. The 640-wide feed previews lose a third of the hits,
which is why only the viewer's full file is checked.

**Three things about speed, each worth a round.** A debuggable build (*Enable Android
debugging*) is never compiled ahead of time, so the check ran interpreted at 23s and seemed to
ignore every optimization; `dumpsys package` saying `status=verify` after `pm compile -m speed`
is the tell, and timing has to be done on a build without it (3.5s on the loaded emulator). A
PNG cannot be read from the middle, so `BitmapRegionDecoder` strips decoded it from the top once
per strip: pictures up to 8MP are decoded whole. And the eight orientations are worked out from
one transform, since a flip only negates a frequency and adds a phase.

**Only the picture on the screen is checked, and only one at a time.** A gallery's pager loads
the pages beside the one in view, each calling `setImage`, so a check is parked until its view is
more than half on screen (a pre-draw listener), and a newer request stops the running check,
which `PatternMatch.Stop` asks between steps. Measured: swiping three pages of a gallery fast
gave up on the two passed over and checked the third. **A preference screen writes its list's
default the first time it is opened**, so whether the reader chose *every* cannot be told from
the key being there; the one-off speed test (`sync_up_ai_device`, a file of ours that no backup
reads) therefore moves *every* to *asked* where the phone is slow.

**The deeper look is upstream's wide stage**, about 4,300 original sizes for a picture of a
megapixel or two, two patterns each, stopping at the first match. On the desktop it agreed with
the Python program on a hit (a Nano Banana grid, 8.63 against 8.34 needed) and a miss; on the
emulator it ran 8 minutes, so it is only ever asked for, with progress in the pill and the row.

**The online services, as their references say (December 2026).** OpenAI: `POST
https://api.openai.com/v1/content_provenance_checks`, `Authorization: Bearer <key>`, multipart
with one field, `file`; the answer's `results[]` each have `type` (`c2pa` or `synthid`) and
`outcome` (`detected` or `not_detected`), and know only OpenAI's own pictures. Google: `POST
https://aiplatform.googleapis.com/v1/projects/<project>/locations/global/publishers/google/models/ai-content-detection:detectContent`
with `{"content":{"parts":[{"inlineData":{"mimeType","data"}}]}}` (JPEG, PNG, or WebP only),
answering `aiGeneratedLikelihood` (`VERY_LOW` to `VERY_HIGH`) and `c2pa[]`. **Verify AI takes an
OAuth token, not an API key**, and is allowlisted per project, so `OnlineCheck` signs a JWT with
a pasted service account's key and swaps it at `token_uri` for a token. A wrong OpenAI key
answers 401, measured; the Google path has not been run against an allowed project.

**The viewer's own theme draws a dialog's title and buttons white**, and a style may dress a
dialog after it is shown, so `AiPatterns.explain` colors both from the message's own color,
then again a frame later.

### The glass look: what drawing over Sync's own views taught

`glassLookPatch` restyles Sync without replacing anything: a pre-draw listener on each screen
that carries a feed, a post, settings, or media finds views by their resource ids and gives them
what they should be wearing, remembering what was there. Several things about that are not
guessable.

- **One id can be on the screen more than once.** A subreddit's own window holds a second
  `recyclerView` beside its feed, and `findViewById` stops at the first, so the feed was never
  reached. `GlassLook.all` walks the window for every view with the id, stopping at lists.
- **A row can be the card.** In some view types each row is the post's own
  `holder_card_generic_wrapper` `CardView`, so looking inside the row for the card finds the row
  itself. Clearing the "inner" card then cleared the row, which was then taken as already dressed.
- **Sync rounds pictures and avatars by painting their corners in the card's color.** On glass
  those corners show as white squares. Cutting the view to its outline (`setClipToOutline`) cuts
  the painted corners away with the rest.
- **A Material `Chip` ignores a background given from outside.** Sync colors its chips in
  `ContentChip.l0(Z)` (ordinary) and `n0(Z)` (chosen), through the chip's `N` (background), `S`
  (stroke color), and `T` (stroke width); glass is given through the same three, straight after.
- **The strip under the status bar is drawn by `CustomCoordinatorLayout` itself**, with two
  `Paint` fields, colored in `n0()` and faded in as the header scrolls away in `l0(float)`. The
  window's own status bar color is already clear.
- **The coordinator has no plain background of its own**, so the look's colors come from
  `gb.i.Q(dark)`, which also follows a background chosen in Theme management. `t7.s.e()` lags a
  live switch of the system's dark mode while the text has already followed it; that is Sync's,
  and a restart settles it.
- **Settings rows are told apart by what they hold.** A category heading has `title_textview`,
  an ordinary row `title` or `android:id/title`, and the thin spacer between categories holds a
  hidden title, so a row is also required to be taller than 32dp. The page's own big title is in
  `title_wrapper`.
- **Every sheet goes through `s9.f.o2`**, and is a window of its own, so it is dressed a frame
  later through `design_bottom_sheet`.
- **Sync's fonts are numbers.** `t7.r0.d(I)` hands out the typeface for 1 to 15 and throws for any
  other; the picker's names and numbers are `array/typeface` and `array/typeface_values`.
  Nearly all of Sync's own text asks it (47 call sites: settings rows, the toolbar, chips,
  comments, the drawer, and the base text views), so `fontsPatch` answers every number at index
  0 of `d`. Sync's Roboto and Google Sans numbers each say a weight (1 light, 9 and 11 regular,
  2 and 12 medium, 3 and 13 bold, 8 and 14 italic), which is how the app font follows them;
  Slab, Condensed, and Mono are left. A family picked for a part is kept as
  `1000 + family × 10 + weight`, carried from the weight the part had; 100 to 109 are what the
  earlier *Modern fonts* kept and still draw.
- **A read post's title is Sync's secondary text.** `BaseTextView.m(IZ)` colors the main text
  through `j9.g.a(Context, read)` (`StyleSingleton`), which answers `gb.i.K()` (secondary text)
  for a read post and `gb.i.E(dark)` otherwise; the read flag is `post.a0()`, set by
  `PostTitleTextView.G`. Glass answers the one `K()` there with `ThemeColours.readTitle`.
- **A family's kept number must never meet the list's own entries.** The list offers each family
  as `300 + family`, and families were first kept from 200, so with eleven of them Roboto Mono was
  kept as 300 to 305 and read back as Roboto. They are kept from 1000 now, and `Fonts.current`
  turns a 200-era number into today's. Add a family before Slab, Condensed, and Mono only by
  moving those three constants with it.
- **A font whose license reserves its name is never scaled.** Lora's OFL reserves "Lora", and
  changing `unitsPerEm` makes a modified version, which could not keep the name; the script reads
  each font's license and leaves such a font as published.
- **The bundled font files are made to take the room Roboto Regular does** by
  `.github/scripts/normalize_fonts.py`: units per em for the size (x-height and word width together,
  as a geometric mean), Roboto's ascender, descender, and gap for the line height, and the head
  box trimmed to Roboto's, since Android pads every text view by that box. Playpen Sans reaches
  0.67 em below the baseline and spaced every paragraph out until it was trimmed. Run it on any
  font added, with `MORE_AXES` matching `Fonts.moreAxes`.
- **A font whose letters overhang their advance is clipped at the end of a text view.** Caveat
  slants, its letters reach 0.25 em past their advance, and a final "d" lost its ascender, so
  "upvoted" read "upvotea". Widening the letters in the file would open gaps after every "f"
  mid-word, so the view is answered instead: `Fonts.overhangs` names such a font, and
  `Everywhere.room` has a view drawn in it measure by its letters' reach
  (`setUseBoundsForWidth`, Android 15) or pads its end below that. Measure `xMax - advance` over
  the letters before adding a font, and note it in `Fonts.note` if it reaches past about 0.07 em.
- **`fontsize_preference` is kept in the account's settings file as well as the app's**, and the
  account's is the one read. Writing the app-wide one in a test changes nothing, which reads as
  *Base font size* ignoring a font; it does not.
- **The app font's row is a `SyncPreference` opening `FontPicker`**, which draws each family's
  pangram in itself; it keeps the same text under `sync_up_font`, so backups are unchanged.
- **The font picker is `ea/b` and throws for a kept number not in its list** (*Could not find
  selected value*), so it is answered both ways: the number it reads by key is shown as the
  entry it falls under, and the entry it keeps is turned into a number with a weight. It also
  draws each entry by asking `t7.r0.d` for the entry's own value (299 for *App font*, 300 and up
  for each family), which has to be answered too or the list throws *Typeface not supported*.
  **The size picker `ea/a` is headed *Select typeface* as well**, a slip in Sync; a fingerprint on
  the words alone found it first and would have rewritten sizes as fonts. The font picker is the
  one that calls `t7.r0.d`.
- **`SyncUpSettings.whenChanged` does nothing when there are no settings yet**, which is the case
  as the app starts, so anything listening from there registers again once a screen exists, and
  again when the account changes, since the store does.
- **A screen rebuilt while one of Sync's sheets is still closing brings the sheet back.** The
  app font's list is one, so the screens are rebuilt a moment after it has gone.
- **The patcher refuses a new file among the animators** (`Local resource not defined:
  @animator/...`, and the rebuild then fails too), while a new drawable is fine. An animator is
  read by id wherever it came from, so one can be kept with the drawables.
- **New attributes and styles go into the patcher's own `attrs.xml` and `styles.xml`, in its
  own words.** A `res/values` file of our own holding `<attr name="x" format="reference"/>` is
  refused as `XmlEncodeException` at the attribute's line. The patcher decodes the table into
  its own form, which calls an attribute's kind `formats` (`<attr name="x"
  formats="reference" />`); appended to its `attrs.xml`, and a `<style>` appended to its
  `styles.xml`, both come out in the table, and a drawable naming `?attr/x` resolves.
- **A set of icons is a theme, so it can be changed while the app runs.** `iconSetsPatch` turns
  each icon of Sync's it replaces into a `layer-list` naming a theme attribute, keeps Sync's own
  drawing as `sync_up_icon_stock_<name>`, and writes one style per set naming its drawings.
  Stock Sync's style is merged into Sync's own themes (`RedditSync.*`, the image activity's, the
  sheets', the popups', the dialogs'), so a context nobody applied a set to still draws Sync's
  icons rather than nothing. The chosen set is applied in `onActivityCreated`, which is after
  Sync calls `setTheme` in `onCreate`: applied before, Sync's theme puts stock back over it.
  Every one of those icons is a single `res/drawable/<name>.xml`, with no pictures in density
  folders, which is what makes the indirection reach every place it is drawn.
- **A vote is drawn by recoloring one arrow**, through `UpvoteButton.f(Z)`/`DownvoteButton.f(Z)`
  and a `PorterDuffColorFilter`. So the vote arrows are a selector between the outline and the
  filled arrow on `state_activated`, and `f` activates the button alongside. The bookmark needs
  nothing: Sync already swaps `outline_bookmark_border_24` for `outline_bookmark_24`.
- **Sync's vote flash is a view of its own, revealed as a circle, so it is cut to the strip.**
  In Cards and Small cards, `holder_card_generic_buttons_expand` sits behind the buttons, as
  wide as the card and exactly as tall as the button strip, with a plain color background; a
  vote reveals it as a circle growing from the button. A circular reveal cannot reach past its
  own view, which is why the disc was cut flat at the top and bottom, and why letting the strip
  draw past itself or making the button's ripple unbounded changed nothing. It was found by
  logging every view in the card the moment the vote landed. Where the ripples are on it is
  hidden, and the ripple starts as the same disc. Slides' chip has no such view: its fill is the
  chip's own press ripple, recolored to the vote in `VotingChip.onTouchEvent`.
- **Remix Icon is no longer Apache 2.0.** Its v4 package carries a *Remix Icon License* with
  restrictions of its own, so it is not offered; Material Design Icons is in its place. Check a
  set's license file, not only its `package.json`, before bundling one.
- **The navigation rail is painted from its constructor too**, before it has a parent, so its
  layout parameters are still null then. The floating rail is settled on its first frames instead,
  from a pre-draw listener that only redoes the work when something it depends on has changed.
- **A color row of Sync's own can be put anywhere**, as long as its key begins `sync_up_theme_`:
  `MonetDarkColorOverridePreference` asks `ThemeColours` about every such key (read, write, and
  automatic), so the glass look's wash is `sync_up_theme_glass_wash`, copied from Theme
  management's highlight row, and depends on `themeColoursPatch` for the asking to be there.
- **Sync's color dialog nests its swatch two layers down**: a vertical `LinearLayout` holds a
  `RelativeLayout` holding the `RelativeLayout` the hex field is in. The presets go after the
  column's child that holds the swatch.
- **The viewer's colorful background is a color it is handed.** `AbstractImageActivity.G0()`
  answers `dom_color` from the intent where *Use colorful backgrounds*
  (`image_colorful_background`, `Settings.imageColorfulBackground`) is on, and black otherwise.
  `AbstractImageActivity.z0` **always** puts `dom_color` in the intent, so whether it is there
  says nothing: a row that has not worked a color out of its picture hands over `0xFF000000`.
  Measured as exactly that from both Small cards and Slides on the same post, so the test is
  the value. Asking `hasExtra` shipped a fix that only ever applied by accident. `G0` is asked
  from the transitions and the drag as well as at the start, so the sampled color is answered
  there rather than painted once.
- **The bottom bar's icons are selectors** (`home_icon`, `messaging_icon`) between an outline and a
  filled drawable on `state_checked`. The pop as one is chosen moves the item's icon view rather
  than the drawing, so it works for every icon set: an animated vector would have to be drawn
  from one set's paths.
- **The pill's moves never put the feed in a scrolling state**, so Sync's scroll listener
  (`VerticalPostsFragment$a`) never hears it come to rest. That listener calls
  `PostsRecyclerView.p2()` (*Refreshing children*) on any state but settling, which is what
  starts a preview playing; the pill calls it itself when a move ends.

**Reddit does not serve Ultra HDR, so an HDR viewer would never switch on.** Of 150 recent
`i.redd.it` JPEGs from photo subreddits, none carried a gain map (`hdrgm` or ISO 21496-1), and of
40, none carried EXIF or XMP at all: Reddit re-encodes and strips the metadata a gain map lives
in. One carried an MPF block, which was a camera's own and held no gain map. Measured against
the archive's addresses with `curl -r`, so the next look starts there rather than in the viewer.

**Android 17's new pieces, as they are reached here.** None is in the SDK this is built against,
so each is found by name and its presence is the test. `platform-37.2_r02.zip` from
`dl.google.com/android/repository/` is the jar to `javap` for signatures, and the 37.2 emulator
image exists only as `google_apis_ps16k`, which shows a 16 KB page-size notice for Sync's native
libraries that is not ours. The eyedropper is `android.intent.action.OPEN_EYE_DROPPER`, answering
`android.intent.extra.COLOR`, and is there from 37.0 (`com.android.eyedropper`). Sync's color
dialog (`r9/c`, found by its three `SeekBar` fields) redraws everything from its hex field, so
writing the hex is the whole of using a picked color. Handoff asks a screen through
`onHandoffActivityDataRequested`, which `BaseActivity` is given, and asks again whenever a screen
stops, so going home is how to see the answer in the log. `View.setBackdropRenderEffect` is
37.2, which `SDK_INT` cannot say, so the method being there is the test.

**`ui_mode_new` is an `int`**, not a string like Sync's list settings. Writing it as text takes
the app down at startup with `ClassCastException` in `RedditApplication.onCreate`.

**A bundle's setting keys are claimed by prefix on the gathered screen.** The bottom bar's group
claims `sync_up_nav_`, so a pill whose keys began `sync_up_nav_pill` was put on the bar's page.
Pick a prefix no other group starts with.

**Each screen is a window, and a view lives in one window.** A new screen slides in as a window
of its own, covering the old screen's pill at once (a pill on the right edge is the first thing
the incoming window covers). Nothing in the app can keep one pill still through the change
without a window over other apps. What the pill does instead is get onto the new screen before
its first frame, from a one-shot pre-draw listener in `onActivityStarted` that cancels that
frame, borrowing the last screen's shape until its own target has loaded. Measured: the old
screen's last frame and the new screen's first both have a pill, where there were six frames
without one before.

**The pill is placed by the end it keeps still, not by its corner.** A stacked pill stores its
bottom edge and one side by side the edge on its side of the screen (`sync_up_pill_across` below
500 is the left), both as fractions of the room the window leaves. Storing the top-left corner
as a fraction of where that corner may go moved every button whenever the number of buttons
changed. The one-button style grows and shrinks by animating the layout's length with its
gravity at the kept end: a `LinearLayout` shorter than its children lays them out past its far
edge and clips them, and its rounded background follows the length, so nothing has to be
clipped by hand. Measured: the closed button, the close button on the feed, and the close button
in the viewer all centered at y=1022.

**A screen still loading borrows the last pill, so only screens that can have one may.** It is
how a post arrives with its pill, and it put the feed's pill over Settings and every page of it
for the 2.5 s a screen is allowed to load. `mayHavePill` names the four that can carry one
(`MainActivity`, `CasualActivity`, `CommentsActivity`, and the two viewers).

**A post taller than the screen hides the next one from Down.** Only rows on the screen are
laid out, so there was no next post to aim at, and Down fell back to a page at a time and left
a tall picture half shown. It is aimed at the tall row's bottom and the space between posts
(read off two rows laid out side by side) instead, and `lineUpNext` corrects the landing once
the next row exists. Measured in Slides at the Fold's size on r/OldSchoolCool, whose first post
is taller than the screen.

**Predictive back moves every view in the window by its translation, and the pill is placed by
its own.** The peek wrote over the pill's translation, so the pill flew to the corner during
the gesture and sat at nought after a cancel. `placePanes` now adds the peek to whatever each
view had and gives that back on reset, so the pill rides along with its page.

**A move can run into the end of what the feed has loaded.** On a cold start Cards had three
posts in the adapter: `canScrollVertically(1)` answered false with the scroll range at
1977 px, the step stopped 23 px into 659, and the next posts arrived about a second later with
the range at 5272. It reads exactly like the header or the nested scroll eating the move, and
two rounds of logging went into that before the range said otherwise. `finishWhenLoaded` waits
for them and chases the rest. Each post stops `GAP_DP` below the top line, which `line()` and
the status line used by `down()` both carry.

**The close button's X is the closed button's two arrows, met.** `PillIcon.arrowsToX` draws
both: the up arrow moves down until its point is at the middle and becomes the X's lower half,
the down arrow the upper half. CLOSE is drawn by the same method, so the two ends of the morph
are the same drawing, and `resize` turns it over the same curve as the length.

**The credits come with the shared extension.** `sharedExtensionPatch` wraps the library's
builder and brings `creditRowsPatch`, which writes the three rows on *Everything else*, and
wires them as each settings screen loads. Eight patches that needed no extension depend on it
for that alone. *Enable Android debugging* does not, since it is universal and would fail on
any app without Sync's settings screens. Measured: a build with only *Fix post thumbnails*
carries the rows and the `Credits` class.

**An elevation shadow is clipped to the parent's box**, so a pill in a row that clips its
children draws a square end under a round one. The settings preview turns `clipChildren` off.

**The picture viewer is handed its post as `comments_url`.** `AbstractImageActivity` reads it
from the intent, so the viewer can open the post's comments with Sync's own link handler,
`y7.b.b(Context, String)`, with no patch of its own.

**A feed row opens through the feed's own callbacks.** Every post row's holder extends `tb/a`,
which holds the post (`j()`) and the feed's callback (`k()`, protected, so it is read by
reflection by its return type). On that callback, `ya/a.k(Pair[], post)` opens the viewer, and
passing no views is what Sync's small cards do. `ya/a.v(post)` opens the comments. The holder is
reached through the row's `RecyclerView.LayoutParams`, by the field whose type is the
ViewHolder. `xa/d.Y0()` is the kind Sync wrote as `sync_type` (`Lc8/e;->h`): 1 is a picture, 2
text, 3 and 9 links, 4 a video or GIF, 6 an Imgur album, and 10 a Reddit gallery. **Comment rows
share that base** (`CommentHolder` and `PostCommentHolder` keep their names), and **a thread's
header row is `pb/a`, whose `j()` answers nothing**. A thread's post is `CommentsFragment.A3()`,
the thread, then `ya/c.e0()`, and `y7/b.d(Context, Pair[], post)` opens it in the viewer.

**`collapsed` in `tbl_posts` means "left out", not "folded".** The thread's query selects
`collapsed='0'` (`Lq8/c;->b`), so a comment written with `collapsed=1` is simply not there, and
its replies stay, stranded under nothing. Sync's own user filter writes `comment_filtered='1'`,
which draws the author with `[Filtered]` under it and keeps the replies in place, so that is the
default here. That word is one `const-string` in `CommentHolder.S`, and this patch writes it as
`[filtered]`, in lower case like Sync's `[deleted]` and `[score hidden]`. Leaving a comment out takes its replies with it, by remembering the left-out ids:
a thread is parsed parent first.

**A "load more" row passes through the comment filter.** It is stored like a comment, with
`_id` `more_<id>`, kind `9`, no author, no body, and a score of nought, so a lower score limit
marked every one of them and would have taken away the way to their replies. Anything filtering
comments has to skip a row with no author. The rules live in the per-account settings file,
travel in a backup, and are kept per account: measured by switching to *Anonymous* and back.

## Styles, fonts, and icon sets

**Every change that draws something is tested in every released style** (Stock, Glass, and Expressive), light
and dark, and a new feature works in every style unless it belongs to one style alone; see
[Every change, in every style](docs/styles.md#every-change-in-every-style).
**[docs/fonts.md](docs/fonts.md)** and **[docs/icon-sets.md](docs/icon-sets.md)** are the guides to
the Fonts and Icon sets patches and to adding a font or a set; update them with any change there,
as for styles below. A font's number is its place in `IDS` and `Fonts.FAMILIES`, which only grow
at the end; where it is shown is `ORDER` and `FontPicker`, free to change; `uv run
test/check_fonts.py` fails if the two numbering lists disagree.

**A locked setting has to be untappable, not only faded, and that was missed twice.** A style
holds settings through `StyleLocks` (Expressive holds the font, the icon set, and the bar's
shape), and the row is drawn faded and turned off. A row with a tap handler of its own
(`Preference.A0`) still ran it: the font's row shipped pressable, and then the icon set's did the
same way. `SettingsRows.showTheLock` now takes the tap off every locked row as it is drawn, and a
handler of ours also asks `StyleLocks.locked(key)` first. Any new lock is tapped on a device,
locked and unlocked, before it ships; it is on the
[new patch checklist](docs/new-patch-checklist.md).

**[docs/styles.md](docs/styles.md) is the guide to making a style**, built from everything Glass
covers: how a style is chosen and gated, the three ways it reaches Sync, every surface it has to
style with its hook and its pitfalls, its colors, and how to test it. **Update it with every
change to Glass**, in the same commit: a new surface goes under *What a style has to cover*, a new
trap under *Traps*. `test/device/settings_combos.py` is the device sweep for a style's settings;
add each new key to its `DOMAIN`.

## Frameworks this bundle provides

Reusable machinery that already exists here. Prefer adding to one of these over building a
parallel way of doing the same thing.

| Framework | What it gives you | Where |
| --- | --- | --- |
| `interceptHttpRequests` | Every Reddit API request and response, as okhttp interceptors, one per patch and each gated on its own `isPatchIncluded` | `http/`, `extensions/.../http/` |
| `richContent` | Anything **drawn** inside the body of a post or a comment | `ui/rich/`, `extensions/.../ui/rich/` |
| `SyncUpSettings` / `SettingsRows` | Settings of our own, kept out of Sync's own files so they never travel in a backup | `settings/` |
| `PickAFile` | The system document picker, answered through `ComponentActivity.onActivityResult` | `extensions/.../api/` |
| `helpPatch` / `Help.show` | A help page from `docs/help/`, drawn natively in a window of its own | `help/`, `extensions/.../help/`, `docs/help/` |
| `ButtonsEditor` | Choosing a set of buttons and their order, in the Customize actions sheet, with a limit | `extensions/.../settings/ButtonsEditor`, `ui/expressive/ButtonsSheet` |

### Drawing into a post or a comment: `richContent`

**Use this instead of injecting a view.** Sync has no slot for a widget: a body is drawn by one
text view out of one builder, and the converter understands a fixed set of HTML tags — `a b big
blockquote br cite code del div em hr i img li ol p s small strong sub sup tt u ul` — with no tag
of our own and no colour attribute anywhere. Putting a real view in instead means the feed's
recycled rows, **one layout per Sync view type** (`holder_simple`, `holder_card_*`,
`holder_small_card_thumbnail_left`/`_right`, `holder_smaller_cards`, `holder_post_comment_*` …),
and the comments screen besides. That was measured before the poll bars were written and judged
not worth it for something cosmetic.

How it works: a patch writes a marker into the HTML it is already building, from
`RichContent.open(kind, payload)` and `RichContent.close()`. They are private-use characters, so
no real post can hold them, and they are valid XML, which matters because the converter is a SAX
parse that would refuse a control character. `RichContent.decorate` then runs the moment the
parse has filled the builder and lays the kind's span over whatever the markers enclosed.

Three things about it that are not guessable:

- **The hook is the parse, not the builder's own finishing method.** `Loc/c;->d()` looks like the
  obvious place and is wrong: it is reached for a title, a flair and every comment, and **never
  for a post's body**, because the view is handed the builder itself rather than the text built
  out of it. Hooking it produces a diagnostic that fires dozens of times while the one body that
  matters sails past untouched. `Lnc/c;->a(Loc/c; Lnc/a; String)` — `SyncHtmlParser` — is the one
  place everything goes through.
- **A marker is covered over, not cut out.** The builder can set a span over a run but has no way
  to remove one, so each marker keeps its characters and is covered by a `ReplacementSpan` of
  zero width that draws nothing. An unknown kind is covered the same way, so a body cached by a
  build that had a drawer and read by one that does not still reads as a post rather than as a
  row of empty boxes.
- **`LineBackgroundSpan`, not `ReplacementSpan`, for anything that should reach the edge.** A
  replacement is asked how wide it is while the text is being measured, before anything knows how
  wide the view will be, so it can only guess. A line background is handed the line's `left` and
  `right` as it draws, so it is exactly as wide as the text column on any view, layout, screen or
  fold — at the cost of drawing *behind* the line, which is why a bar's own line carries nothing
  but a zero-width space and everything seen is drawn rather than written.

Adding a kind is a `Drawer` plus one line in `RichContent`'s registry; the patch that writes the
marker needs no bytecode of its own beyond `dependsOn(richContent)`. Two exist, both deliberately
general rather than poll-shaped:

| Kind | Payload | Draws |
| --- | --- | --- |
| `bar` | `share,chosen,label` | A proportional bar across the line, the label against its right-hand end, and where it is the reader's own a hard fill, a ring and a tick |
| `right` | the words | Those words against the right-hand end of the line they are written on |
| `swap` | the words, or nothing | Nothing. It is the seam between the two forms: wrapping words with an empty payload draws them and leaves them out of the plain form, and wrapping a zero-width space with words draws nothing and puts those words into the plain form alone |

`right` exists because **a text view lays out one line left to right and no span moves part of a
line to the other end** — setting the paragraph's alignment takes everything in front of it along
too. Drawing is the only way to have one line read from both ends, which is what a heading like
`Poll · 209 votes … closed Nov 11, 2025` wants.

**A `Drawer` answers twice: `spanFor` for what is drawn, and `plain` for where nothing can be.**
Sync keeps a shortened plain-text copy of every body for the row under a feed —
`selftext_processed_preview`, made in `PostParserHelper` by stripping the tags out of the built
HTML — and that copy is drawn **without ever being parsed again**, so nothing can be drawn into
it and a marker left in it is shown to the reader exactly as written. A feed of polls came out as
`Poll · 114 votes冇right灌closes in 7 days鉮浼`. `richContent` therefore hooks that column as well
and substitutes each drawer's `plain`, so the preview reads `Poll · 114 votes · closes in 7
days`. **Any new place a body is turned into plain text needs the same treatment.**

`plain` replaces the marker **and what it enclosed**, because what is drawn is not always what
should be read. A feed row has three lines and no room for a bar, so a poll that drew six named
bars was showing the heading and then one option's words sitting alone underneath, which reads as
something gone wrong rather than as a poll. The options are now wrapped in `swap` so they are
drawn and not read, and a `swap` carrying the choices run together — `rice · bread · chicken ·
other` — is drawn as nothing and read as the row's second line. **Treat the two forms as separate
writing**, not as one with bits taken out.

**Anything written into a payload is written into HTML.** A bare `<` opens a tag and the SAX
parse swallows everything after it: a `<1%` label ate the two options following it. Escape it.

### Help pages: `docs/help/`, shown inside Sync

**A help page is a Markdown file in `docs/help/`, and that file is the only copy.** The patches
build copies the folder into the bundle (`processResources`, with an `index.txt` and the bundle's
version beside it, since a patch cannot list a folder inside a jar), and `helpPatch` writes each
page into the app's assets under `sync_up_help/`. So what Sync shows is the file as it stood when
the bundle was built, nothing is fetched while the app runs, and the two cannot drift apart. A
page added to the folder is in the next build with no code at all; a row that wants one calls
`Help.show(context, "<file name without .md>")` and its patch depends on `helpPatch`.

**It is read as structure and drawn natively, not rendered as Markdown.** `HelpDocument` parses
headings, paragraphs, numbered and bulleted lists (whose items may hold code and lists of their
own), fenced code, GitHub's `> [!NOTE]`/`TIP`/`IMPORTANT`/`WARNING`/`CAUTION` alerts, and bold,
code, and links within a line. `HelpWindow` turns each into a view: numbered steps with the number
in a circle, code in a box that copies itself when tapped, alerts as coloured callouts. Anything
else is drawn as a paragraph, so keep pages to that subset.

**Two things live in HTML comments or plain text that GitHub shows harmlessly**, so the file reads
as an ordinary page there:

- `<!-- choose: A question -->` up to `<!-- end -->` turns the headings inside it into a grid of
  cards; only the picked card's steps are shown, and the pick is remembered per page.
- A heading ending in `(untested)` is drawn as a card with an *Untested* badge and a warning above
  its steps. It stays visible as text on GitHub, which is the point.

Links to another `docs/help/*.md` open that page in the app; anything on the web opens in the
browser. The footer links the page on the documentation site (`help/<page>/`), as does a help
row whose page cannot be read; the site is published from the same file. The Sync Up screen
opens with a row leading to the site, and *Everything else* has one beside the credits.

**Two theme readings that were wrong first.** `android:colorAccent` is not set in Sync's theme and
its Material `colorPrimary` is grey in the light theme, so the window drew every accent grey.
`gb.i.q()` is what Sync titles its settings categories in, follows its Monet settings, and is a
public static — that is the accent. Light or dark is read off the screen's own `colorBackground`.

`test/test_request_parsing.py` reads every page in `docs/help/` with the same parser and fails on
a choice with fewer than two options, an empty option, step, or callout, or a comment or fence
that would be drawn as words.

### Backups in S3

`s3BackupPatch` sends the same backup `AutoBackup` writes to a bucket in S3-compatible storage.
What was learned building it:

- **Signing is written out, not taken from an SDK** — `S3Signer`, checked offline against the two
  worked examples AWS publishes for Signature Version 4 on S3. Requests go over
  `HttpURLConnection`, never the app's okhttp, because a request body written through okhttp
  names okio.
- **Patch-time values are never copied into storage.** Unlike the client id, the `baked*`
  statics on `S3Settings` are asked every time, so nothing given while patching can be read out
  of `shared_prefs` or off a row. Typed values go in `sync_up_s3`, a file Sync never backs up.
  The lock only holds over a whole connection (endpoint, bucket, both keys).
- **`t7.z.i()` does not mean "somebody is signed in".** It asks whether the account's own settings
  file has been set up, and answers false for a signed-in account still on the default file — so
  `SyncUpSettings.account()` is null for that reader and the first backups went under
  `signed-out/`. `t7.z.a()` is the signed-in name, in lower case. Such an account's settings, and
  therefore its backup and restore, really are the default file: editing that reader's
  per-account file in a test changes nothing the app reads.
- **Sync's restore drops every float**, because org.json reads a number with a point as a
  `Double` and the restore only knows `Float`. The S3 restore does exactly the same rather than
  restoring more than a file restore would.
- **`android:dependency` is not used on these rows**: the gathered Sync Up screen copies rows by
  key, and a dependency on a row that is not on the same screen takes the screen down.

**Self-hosted S3 is tested against Garage, and Garage is the self-hosted server the docs name.**
A Garage container on the docker bridge is reachable from the emulator with no ports published:

```sh
docker run -d --name garage -v $PWD/garage.toml:/etc/garage.toml dxflrs/garage:v2.1.0
docker exec garage /garage layout assign -z dc1 -c 1G <node id>
docker exec garage /garage layout apply --version 1
docker exec garage /garage bucket create sync-backups
docker exec garage /garage key create sync-up-test
docker exec garage /garage bucket allow --read --write --owner sync-backups --key sync-up-test
```

The endpoint is then `http://<container ip>:3900` with path-style addressing on. **Garage
refuses every region but its own `s3_region`**, as `400 Authorization header malformed, unexpected
scope`, and Garage's own example sets that to `garage`, so the app's default of `us-east-1` fails
against a stock install. It was written up here as accepting any region because `boto3` gets
through regardless: it retries with the region Garage hints at, which the app does not. Garage
also answers a wrong secret and an unknown key as `AccessDenied`, with `Invalid signature` or
`No such key` in the `<Message>`, which is what `S3Client.explain` reads to tell those apart from
a real refusal. Its `--write` permission includes deleting, so a key that writes and cannot
prune cannot be made in Garage. `boto3` from the host (`uv run --with boto3`) lists, fetches, and plants objects, which
is how per-account filtering and a wrong passphrase were tested. Measured on a device: in-app
setup in tablet and phone layouts, light and dark; plain and encrypted backups; restoring through
Sync's own *Settings restored*; a locked build ignoring values typed earlier and doing nothing
when its rows are tapped; an unlocked build preferring what was typed and offering *Use the
patched one*; per-account filtering hiding a newer backup of another account; a backup encrypted
with another passphrase refused by name; and an automatic backup written to the folder and the
bucket from one launch.

### Sets of buttons: one list each, and the settings older builds still read

The bottom bar, the side bar, the floating button's extra actions, the comment navigation bar,
and the navigation pill are each chosen in one sheet, `ButtonsEditor`: the buttons shown in
order with a handle and a switch each, the rest beneath them, and a limit where there is one.
It is drawn as Expressive's *Customize actions* sheet is, in every style, from the same frame,
switch, and handle (`ActionsEditor.frame`, `Toggle`, `Grip`). **A new set of buttons uses it.** The two ends of the
list are labeled by where they land (*Left*, *Bottom on the phone, top on the side bar*), worked
out by `Ends` from the same settings the drawing reads; words like "the button itself" were
read as meaningless. Reset always asks first (`ActionsEditor.confirmReset`). A set with one row
goes in the feature's own category rather than a category of its own. The post menu and the
swipe actions use it too.

**A row switched off stays where it is until the sheet is reopened.** It is dimmed in place and
can still be dragged, so a switch turned off by mistake is turned back on where it was; it does
not count towards a limit, and *Done* saves only the rows that are on, so on reopening it is
under *Not shown*. A row turned on from *Not shown* joins the end at once, having no place yet.
`Sheet.off` holds them. **One entry may repeat** (`Spec.repeatable`), which the post menu's
dividers are: a thin row added with a button and removed with its own ×, never under *Not
shown*, and two let go side by side merge into one. Tested on every list with
`sheettest.py`-style scripts that read each row's content description (`<name>, shown` or
`<name>, not shown`) from `uiautomator`: note that searching the settings for a row's own words
leaves those words in the search field, so the first match on the next screen is the field.

**Each set keeps the settings an older build reads, so a backup goes both ways.** The comment
bar and the pill kept a switch per button and only gained an order (`sync_up_comment_bar_order`,
`sync_up_pill_show_order`), so their switches are still the truth. The floating button's list is
Sync's `main_fab_action` for its first (0 to 2 are Sync's Submit, Hide read, and More actions, and
3 on are the actions in `ActionChoices.all()` order), `sync_up_fab_slot_1` to `_5` for the rest,
of which an older build reads three, and Sync's `main_fab_display` for whether the list is empty.
Their two rows are hidden where they stand, since Sync looks them up by name. Sync's button can
do two things no action of Sync's numbers, so they are actions of ours, `MORE_ACTIONS` (1002,
`ActionsBottomSheetFragment.z4(Context)`, the sheet) and `HIDE_READ` (1003, an `n7.a` posted on
`j9.a.a()`, which hides the read posts **on Reddit**, through `/api/hide`, so a test of it is a
write to the account). Standing first, all three of Sync's own are written back as Sync's 0 to 2. **A floating button
Sync has taken away is laid out at nothing in the top corner**, so anything that follows it has to
ask its visibility before its size, or it is left drawn over the status bar. The
bars are the one set whose storage changed: `sync_up_nav_buttons` is the bottom bar's list
(destinations by name, actions by number), and `sync_up_nav_rail_mode` with `_rail_more` or
`_rail_buttons` is the side bar's. The older per-button settings (`sync_up_nav_posts` to
`_inbox`, `_extra`, `_settings`) are worked out from the bottom bar's list and written beside it.

**What was last written into the older settings is noted, and a mismatch means a restore.**
`sync_up_nav_written` and `sync_up_fab_slots_written` hold what this build last wrote into the
settings an older build knows. Where those no longer say that, something that only knows them
(Sync restoring an older backup, or an older build) wrote them since: the bars' list is made
again from them, and the floating button's last two places are emptied. A restore merges, so
without this an older backup would leave the newer list standing over what it restored. Measured
on the emulator with a real backup from before the change: *Settings restored*, and the bar and
the button came back as that build drew them.

**A bar is put in order by taking its menu's items out and putting them back.** A `MenuItem` has
no way to move, and Material draws a bar's items in the order its menu holds them. So
`BottomNavigationItems.inOrder` snapshots each item (group, title, icon, checkable, visible,
enabled), `clear()`s the menu, adds them back in order, and checks again the one that was
checked. Material rebuilds the buttons and checks whatever sits where the checked one was, so
that last step is what keeps the mark on the screen the reader is on. It runs only when the order
differs. Each of Sync's destinations stays on its own item, so Sync's dispatch, its checked mark,
and the unread badge all go on finding it by id; an action takes whichever item is left. The side
bar is given a second item of ours, since Material allows it seven.

### Actions of our own, beside Sync's

`syncUpActionsPatch` lets this bundle put its own actions anywhere Sync offers one of its own —
the floating button, the navigation bar, the actions sheet. It is machinery with no name, so it
is not offered on its own.

**An action of ours is a number Sync's table has never heard of.** `ActionsManager` answers three
questions about a number — `h(n)` what it is called, `d(n)` what it draws with, `f(n)` whether
the reader left it on — and `ActionsBottomSheetFragment.w4` carries one out. Each of those is
answered for ours **before** Sync is asked. That ordering is not a preference: `h` and `d` throw
`RuntimeException("Unknown action")` for a number they do not know, so falling through takes the
app down rather than leaving the action undone.

Ours start at **1000**, far above Sync's, which stop in the twenties. All four methods have a
spare register, so borrowing `v0` at the top of each is safe.

Adding one is a number in `SYNC_UP_ACTIONS`, three answers in `SyncUpActions`, and something to
do in `perform`. It then appears in every list of ours without those lists knowing anything about
it — they already store nothing but the number. **Anything offering one must depend on
`syncUpActionsPatch`**, or the app throws the moment the list is drawn.

Note the name carries a `\n` where it is shown on two lines, which is what the bar and the sheet
both do, and that a bar tints an action's icon from the colours it is handed — so an icon with a
flat fill still follows the theme there, which it would not on a settings row.

### Recording a problem

`recordProblemPatch`, part of `Report a Sync problem`, records what the app logs while a reader
makes a problem happen, and the screen as well if they ask. Then it offers the files cleaned.
`ui/feedback/record/` holds all of it. What was learnt building it:

- **Any app may read its own log.** `logcat` run from the app, with no permission, hands back
  only its own entries. That covers Sync, the patches, what Android says about the app, and a
  crash. The log is kept by Android rather than by the process, so after a crash the next start
  still reads what was said before it. `logcat -d` is what *Save what just happened* is.
- **Sync's own logging is two emptied methods, and handing them back costs one call each.**
  `Lwc/i;` holds two static `(String, String)V` that are a bare `return-void`. They are found
  through the `(String)V` siblings that pass them the tag `reddit_sync`. Over a thousand call
  sites then reach the log while recording, as `Sync/<tag>`, and nothing at all otherwise.
  `wc.i.d(Exception, Z)` is what hands Sync's caught failures to Crashlytics, and is hooked the
  same way.
- **Android 14 and later offer "Share one app", and it cannot share the app asking.** Choosing
  Sync Testing there stopped the projection at once: `Stopped MediaProjection due to failing to
  set ContentRecordingSession - id= -1 type=RECORD_CONTENT_TASK`. On 34 and later the intent is
  built with `MediaProjectionConfig.createConfigForDefaultDisplay()`, so only the whole screen
  is offered, and the row says to close anything private first.
- **Android's answer about the screen arrives only once the app is in front again**, so a
  notification-permission prompt stacked on top held it back until that prompt was answered.
  The notification prompt is asked after the screen answer.
- **Sync clears its external cache by itself.** A recording kept there was gone within seconds
  on a freshly installed copy. Recordings live under `getExternalFilesDir`, which is still under
  the external-storage root the app's file provider publishes, so they can still be shared.
- **Sync's sheet helper silently declines to show a sheet whose tag is still in the manager.**
  `s9.g.e` looks the class's simple name up with `FragmentManager.j0` (findFragmentByTag) and
  does nothing if one is there. A sheet being closed stays there for its whole closing
  animation, so a choice that opens another report sheet waits until the first has gone.
  `Problems.choose` is how any list of ours is offered in Sync's own sheet.
- **Its 10 MB cap is what GitHub takes for a video on a free account**, about a minute at 1.2
  Mbps and 1280 on the longer side. The reader is told before recording, not after.
- **A video that stops while the log goes on has to say so everywhere the recording shows.**
  The cap, Android ending the projection, and the screen never starting at all each left the
  pill's red dot and both clocks running, so a reader on a Fold recorded for a minute and a half
  and got no video and no word of it. `Recording.screenCutShort` and `screenFailed` turn the
  pill grey with *Log only*, retitle the notification, and put the reason in the log's header
  and the report.
- **The video is kept as a run of pieces, so a recording can wait for a problem.** From
  Android 8 `MediaRecorder.setNextOutputFile` moves the recorder on to a new file with no
  frame lost, so `ScreenPieces` keeps the newest five pieces of 2 MB and joins them with
  `MediaMuxer` once the recording stops — however long it ran, the video is the last minute or
  so and fits what GitHub takes. *Done* on the floating button and the notification marks
  the moment, records ten seconds more, and the report says where in the video it fell. It is
  the only button: a Stop beside it did the same thing without saying when the problem
  happened, so once tapped the same button reads *Stop now* for anyone who will not wait. It was
  briefly *Save it*, which read as though the files were saved by default. Keeping only the last
  minute is said at every turn where someone could expect the whole: the Record a problem row
  before starting, *Last minute kept* in small words above the clock once the first piece is let go of
  (*Finishing up…* once *Done* is tapped),
  the notification, and "the last 0:54 of 3:12 recorded" in the log and the report.
  **Do not wait for `MEDIA_RECORDER_INFO_MAX_FILESIZE_APPROACHING`**, which the documentation
  says to: on the emulator it never arrived, the recorder logged `No FileDescriptor for next
  recording` and stopped five seconds in. The next piece is handed over as each one begins
  instead, and the recorder holds it until it is needed. Each piece starts on a keyframe, and a
  piece left half written by a crash is left out of the join rather than failing it.
- **The log loses its own beginning unless it is told not to.** `logcat` without `-T` hands
  back everything the app has said since it opened, and Sync logs about 30 KB a second, so on a
  phone where the app had been open a while the 5 MB of rotating halves held nothing from
  before the last minute — including every line saying whether the screen began to be
  recorded. The log now starts five seconds before the recording and keeps its first 256 KB in
  a file that is never dropped, with a line marking where the middle went.

**While the screen is being recorded, nothing private is drawn.** `OnScreen` is built from the
same `Secrets` the log is cleaned with. Every settings row passes through
`SettingsRows.drawEnabled` as it draws, so each row's title and summary are cleaned once the row
has written them, and an address reads `https://[your server]`. A dialog that would put a secret
in a field to edit it declines to open, because blanking the field instead would let a save wipe
the setting. Measured on the Instagram mirror screen and the Rimgo instance list.

**Account names are hidden across the whole app, at the window and not at the source.**
Every activity coming to the front, and every one of Sync's sheets (through `s9.f.o2`, its
onViewCreated, since a sheet is a window of its own), is watched with a pre-draw listener. While
the screen is being recorded, it replaces each account name, server, and secret in the window's
text views with `[you]`, `[your server]`, and `[removed]`. The copy keeps the text's spans, and
the frame in which anything changed is cancelled, so the recording only ever holds the changed
text. Measured frame by frame on a profile opened mid-recording: 589 frames, 31 distinct header
images, and every one *Record a problem*, `[you]`, or blank. Text fields are never touched.

**None of it touches the app when nothing is being recorded.** A listener is attached only
while the screen is being recorded, and each one takes itself off on the first frame after the
recording stops. Everything that was replaced is put back as it was when the recording stops,
unless the app has written something else there since. Measured both ways: with no recording,
the profile and the Instagram screen showed the planted name and address. During one they read
`[you]` and `[your server]`. After stopping from the notification, the profile read the name
again without being left.

**Dialogs and messages are windows of their own.** Every dialog this bundle builds is shown
through `OnScreen.show` or `OnScreen.shown`, which watches its window. A toast or Sync's
`gb.p.d` is drawn by the system and cannot be hidden once shown, so anything built from a value
goes through `OnScreen.said` first. The audit found three that would have leaked: the S3
restore list (`u/<account>` when backups are not kept per account), the S3 results (the
endpoint or the bucket), and *Dismissed alerts* (titles such as "No password for <host>").
Measured: that last list read "No password for [your server]" while recording and the real host
after. `check_private_settings.py` counts both.

Intercepting the call that hands out the username was considered and is wrong.
`t7.z.a()` also chooses the per-account settings file, builds profile and inbox requests, and
decides whether a comment is the reader's own, so a false name breaks all three mid-recording.
Most names on the screen do not come from it anyway: a comment's author is what Reddit sent, a
profile header is from Reddit's answer, and the account switcher reads `tbl_accounts`. The
window's text is the one place every one of them ends up.

**This is registry-driven, and has to stay that way.** `Secrets` reads every file
`PrivateSettings.files()` names, using each key's `Kind`. So a secret registered there is out of
backups, out of logs, out of reports, and off the screen during a recording, with nothing else to
change. A value shown anywhere other than a settings row has to go through `OnScreen` as well, and
`check_private_settings.py` fails on a file that reads a private value and puts text on the screen
without it. Both are items on the [new patch checklist](docs/new-patch-checklist.md).

**Two existing bugs turned up while testing it.** A mirror's settings screen opened from a cold
start, or rebuilt by Android after the process had been killed on it, took the app down with
*Unsupported preference fragment*. Its screen only registered once some other settings screen had
been drawn. `MirrorScreen` and `MirrorSites` now load every site's class by name before looking
anything up.

**A recording carries on across every screen, task, and app, and that is measured, not assumed.**
`test/device/recording_across_screens.sh <package> <planted name> <out dir>` drives two
recordings through every way of moving about, keeping a screenshot, the screen's text, the
activity in front, and the device time at each step, and then pulls each recording's files.
`uv run test/device/check_recording_evidence.py <out dir> <planted name>` reads that folder and
checks the log, the video, the screen, and the files against the steps. It needs the name planted
as `username` in the app-wide settings file, `sync_up_record_screen` on, and notifications
allowed. What one run (`0 failed`) established:

| Step | Front, and task | Log | Video and screen |
| --- | --- | --- | --- |
| Search typed, then results | `CasualActivity`, same task | Sync's `onResume` for it | `[you]` throughout |
| Back from the results | `MainActivity` | resumed | hidden |
| A subreddit held in the search panel | `CasualActivity`, **a task of its own** | resumed | hidden |
| Recents, then back to the task before | `MainActivity` or the held subreddit | resumed, except landing on the task that was in front, which never paused | cards blank (below) |
| Home, then the profile from a link | `CasualActivity` | resumed | home screen recorded raw, profile `[you]` |
| Home, then the app's icon | the task left | resumed | hidden |
| Another app, then back through Recents | system Settings, then the app | no lines from the other app, and the log goes on | the other app recorded raw |

The log is one `logcat` process living as long as the app's, so nothing about an activity
changing touches it; the video is a whole-screen projection, so the same is true of it. What the
screen shows of the app is hidden because `Recording.Watching` attaches the walker on every
`onActivityResumed`, whichever task the activity is in.

**Recents showed what was on the screen before the recording began.** Android keeps a picture of
each task as it is left, and a profile left before *Start recording* was drawn in Recents with the
name on it, mid-recording, since the walker can only change a window that is drawing. While the
screen is recorded every activity of ours not in front is now `FLAG_SECURE`, so its card is blank
and so is its frame in a transition, and from API 33 `setRecentsScreenshotEnabled(false)` stops new
pictures being taken. Both are undone when the recording stops. Checked frame by frame across both
recordings: the planted name is in no frame.

**Only a screen that has left the screen is covered, never one still in sight.** Covering every
screen not in front covered the feed beneath a subreddit held open from the search panel, which
is see-through, so the secure feed was on the screen beneath it. Samsung then refused a
screenshot of the whole screen with *This app doesn't allow screenshots*, and the recording drew
that part black. A screen is covered as it stops and uncovered as it starts, which a screen
beneath a see-through one does before it is ever in front.

**What is being typed cannot be hidden.** The search field and the keyboard's own suggestion strip
show the name as it is typed — the field on purpose, since changing it would change what is
searched, and the strip because it is another app's window. The help page says to avoid typing
anything private while recording.

**The two recordings are because of the 10 MB cap.** The whole sequence as one ran past it at
about two minutes, measured, and the last three steps were in the log but not in the video, which
ended with *the screen recording reached 10 MB* logged at that moment. That is the cap working:
the log carried on to the stop.

Two things about driving it. **Clear Recents with its own *Clear all*.** `am stack remove` silently
left a system Settings task behind, which then sat between two of the app's and was the one
switched to. And **press Recents twice rather than tapping a card**: which side the previous task
lies on changed between openings. A recording left unfinished by an earlier run is offered as the
app starts and its sheet covers everything, so the script deletes the note first.

**Samsung names the animator row differently, so one key does not highlight it everywhere.**
Developer options are opened with `:settings:fragment_args_key` naming the row. Stock Android
calls it `animator_duration_scale`; One UI calls it `animator_duration_scale_pref_key`, read out
of `SecSettings.apk`'s `res/xml/development_settings.xml`, while `show_touches` is the same in
both. So on a Fold, *Show taps* landed on its row and *Slow down animations* opened at the top.
`Animations.keyFor` reads the settings app's own screen for whichever key it declares. That
works without a `<queries>` entry, as measured on the emulator. Where it can't read the screen,
Samsung phones are given Samsung's key.

**The Stop notification is posted before the reader has allowed notifications.** The screen
prompt is answered first, the service then posts its notification, and only then is
`POST_NOTIFICATIONS` asked for, and Android drops a notification posted without it rather than
holding it. Nothing used to post it again, so allowing notifications still left no Stop button.
`RecordingService.showIfAllowedNow` posts it again the next time a screen of ours comes to the
front, which is what happens as the prompt is answered. Measured on the emulator by revoking the
permission, starting a recording, and tapping Allow.

### Reporting a problem from inside the app

`reportProblemPatch` puts a row in Sync's menus that offers the handful of things that commonly
go wrong where it was opened from, and opens a prepared GitHub issue with the answer, a link and
the build already in it. `Problems.Area` holds one list per place.

**A new patch means revisiting the list its area belongs to.** A feature that can go wrong and
has nothing in its list cannot be reported in a way anyone can triage, so it either takes a free
slot or replaces the weakest line there. The lists are deliberately **six to eight** entries: one
nobody reads to the end is worse than a short one with a box to type in.

**Nothing about the reader goes in a report.** `Diagnostics` names every field one at a time, and
that is the rule rather than a style: no reading of settings files, no iterating of whatever
happens to be stored. The one exception is `record/Secrets`, which reads the private files in
bulk precisely in order to take what they hold out of a recording, and writes none of it
anywhere. Never the account name, never anything out of `sync_up_client`, which holds
the client id, and never anything out of `sync_up_locks`, which holds a PIN's hash and its salt.

Three things that cost a round each:

- **The row goes in where the menu binds its views, not at the end of the method.**
  `PostMoreBottomSheetFragment.o2` reuses `p1` as a scratch local two instructions in, so a call
  placed before the final return is handed a different view, finds none of the rows, and reports
  that it could not find its anchor. Anchor just after the `ButterKnife` call, as the archive
  rows do.
- **The ids are not what they read like.** The row saying *Report* is `more_profile`; `report` is
  not an id at all. Ours is appended to the list rather than placed beside a named row, which
  also keeps it clear of the two rows the archive patch inserts.
- **No two of our lists may offer the same words.** `Offer reasons when reporting` hooks the same
  `t9.z1.r0`, both inject at the top, and each declines a row that is not its own — so the last
  row here is *Describe it myself…* rather than Sync's own *Something else…*.

**The sheet is Sync's own, and its heading is a constant.** `t9.z1.getTitle()` answers
`Report reasons`, which is wrong over a list about Sync itself, so it is answered while ours is
up. It has a spare register, so borrowing `v0` there is safe.

**Sync's menus come in two shapes, and only one of them is a layout.** The post menu is a
`LinearLayout` of `MaterialRow` views, which is what the note above is about. Everything else —
a comment's menu, a subreddit's menu, the report reasons, thirty-odd of them — is a subclass of
`AbstractSelectionDialogBottomSheet`, where an entry is an **object** rather than a view:
`A4()V` builds them, `t4(h)` registers one and hands it back, `r0(h)V` is told which was tapped,
and `h.b()` says what it reads. So an entry of ours is registered the way Sync registers its
own and the tap is answered before Sync sees it. The ones used here are `Lt9/s;` (*Comment
options*), `Lt9/e1;` (*Subreddit options*) and `Lt9/z1;` (*Report reasons*, which is the sheet
our own list is drawn in). Each is found by a string it is the only thing to write — the heading
is usually it — rather than by its name, which is the minifier's.

**Do not hook the end of one of those `A4` methods.** It reads as the obvious place and it is
wrong: `Lt9/s;->A4` holds a single `return-void` shared with its own catch handler, and the
`goto` that ends the ordinary path jumps **straight to that return**, so a call placed in front
of it is reached only when Sync's own building has thrown. The patched dex says so plainly — the
call sits between `wc.i.c(Exception)` and the return — and nothing about the patch log does. What
works is the **base** class: `AbstractSelectionDialogBottomSheet.o2(View, Bundle)` ends by
calling `A4()` and then returns, nothing branches to that return, and the call site is one
instruction. Inject just after it, guarded on `instance-of` against the sheet wanted, because
this is the base of every selection sheet there is — including the one our own list is drawn in,
where a *Report a Sync problem* entry inside the list of things to report would be absurd.

**A sheet of ours can be one of Sync's own, because the helper builds it reflectively.**
`s9.g.e(Class, manager, Bundle)` tags a sheet by `Class.getSimpleName()`, builds it with
**`Class.newInstance()`**, casts it to `Ls9/f;`, sets the arguments and shows it — so it reaches
any public class with a public no-argument constructor, an extension class included. Nothing has
to be injected to put one up.

The one worth subclassing is `AbstractInputDialogBottomSheet`, Sync's panel for typing a single
thing in: a heading, a labelled field and a button. Sync's own *Report* box (`Lt9/y1;`) is
nothing more than a subclass of it overriding four members, which is the whole contract —
`getTitle()` the heading, `b()` the button, `c()` the field's label, and `F4(String)` called with
what was typed. The first three are abstract on `Lv9/b;`, so a subclass must supply all three.
`Ls9/f;->V3()` reads back the string the sheet was shown with, and `x3()` closes it. That is how
*Describe it myself…* stopped being an `AlertDialog` with a bare `EditText`: the panel, the
field, the button and the keyboard behaviour are the app's, which also sidesteps the
`IME_FLAG_NO_EXTRACT_UI` and `ScrollView` problems a dialog of ours has to solve for itself.

**That contract has three more members worth knowing, and one of them is the hook for anything
the sheet needs doing once it is built.** `o2` ends by calling `E4()V`, which is **empty** on the
base class — so a subclass overriding it is handed a sheet whose field exists, whose listeners
are bound and whose keyboard has been asked for. `H4(String)V` writes the field and leaves the
cursor after it, reading the argument's length without checking it, so nothing may be passed.
`z4()` is the *second* field's label, `w4()`/`x4()` are suggestion arrays for the two fields, and
`y4()` is the cancel button's words (`Cancel`). **Cancel closes the sheet without putting the keyboard away**: it
calls `x3()`, the bottom sheet's dismiss, which is public and can be overridden. Measured on a
sheet whose field takes numbers: the number pad stayed on the screen as the sheet slid off, and
turned into the full keyboard for a frame before it went. `ScoreLimitInput` hides the keyboard
in `x3()` before calling `super`. The two fields are `mTextInputEditText` and
`mTextInputEditTextSecond`, both **public** and both ButterKnife-named, so they survive the
minifier and can be reached directly — but `E4` plus `H4` is the app's own way and needs no field
at all. A sheet that asks for something already set has to use it: *Your Kittygram* came up with
an empty field over an address that was plainly shown on the row beneath, and saving over that
empty field would have cleared the setting.

Two things that are load bearing rather than stylistic. **The class must stay public with a
public no-argument constructor**, since `newInstance()` needs both and androidx rebuilds a
fragment from its class name after the process has been away; `reportProblemPatch` checks the
access flags of both rather than leaving it to fail on a device. And **what the sheet is about
belongs in its arguments, not in a static of ours** — the arguments survive that rebuild and a
static does not. `s9.g.g(Class, manager, String)` is the convenient form, and it throws
`RuntimeException("Missing post ID: ")` on an empty string, so whatever leads has to be
non-empty.

**Show it on the manager of the activity being looked at**, found by shape the same way, rather
than on the last manager Sync happened to hand over: that one may belong to an activity which is
still alive but behind this one, and a sheet shown on it is a sheet nobody can see. **The
settings row is where that bites**, and it is worth knowing which way round the symptom appears:
tapping it did nothing at all, and the sheet was found sitting open on the way out of Settings,
because the remembered manager belonged to whatever sheet had been opened before Settings was
entered. The rule was already written down here and one of the two paths simply did not follow
it, so a note that is right is not the same as code that is.

**A sheet's activity is found by shape.** It is a fragment, and androidx's accessors are renamed
with everything else, so what is asked for is a public method taking nothing and answering an
`Activity` subclass — tried in turn, since some of them throw where the fragment is not
attached.

**The subreddit menu knows nothing about its subreddit.** `Lt9/e1;` holds seven entry fields and
no model at all; the name is read out of its arguments when a tap needs it. So the feed's report
carries the area and no link, rather than a guess at which subreddit it was — the reader says in
their own words, and a wrong subreddit in a report is worse than none.

**The picture and video viewer is deliberately not an entry point.** Its panel is neither a
`MaterialRow` layout nor one of these sheets, so it would need a view built by hand against a
layout nothing else here touches. A reader meeting a picture that will not load reaches the post
menu, which already chooses the *Pictures* or *Video* list off the post's own address — so the
cost buys very little.

**The link must be opened in a browser, by name, and GitHub's own app is why.** A template
carrying a `body:` is an issue *form*, and a form is prefilled by naming each of its fields in
the address — which is a feature of the website alone. Android hands a `github.com` address to
the GitHub app wherever it is installed, and that app's composer understands the **title and
nothing else**, so the area, the answer, the link, and the build are all dropped silently and the
reader is handed a blank issue to write themselves. Sync's own `Ly7/a;->X` is a bare `ACTION_VIEW`
with no package — it logs *Opening link externally* — so app links take it every time.

The browser is found by asking who opens `https://sync-up.invalid/`: a host that can never exist,
so nothing has verified an app link for it and only a browser can answer. Prefer the reader's own
default, but **skip the `android` package**, which is the system's chooser and answers whenever
there are several browsers and no default — handing it the address puts the GitHub app back on the
list. No `<queries>` entry is needed, since Sync already declares one for `VIEW` over `https`.

**Templates are served from the default branch only**, so a form that exists on `dev` and not on
`main` is not found at all and every field is dropped even in a browser. That is a second,
independent way for the same symptom to appear, and the two look identical from the device.
Editing the template therefore means writing it on `main` as well as on `dev`, byte for byte, or
the next stable merge is an add/add conflict.

**Only an `input` or a `textarea` can be filled from the address.** A `dropdown` and a
`checkboxes` are both ignored — the option's own words and its index alike — so a dropdown in a
form the app fills in arrives blank every time, which reads as the one field the app forgot
rather than as a thing GitHub does not do. `Area` was a dropdown and is a text field for exactly
this reason. Note that `labels=` is no way round it either: it is honoured only for somebody with
triage rights on the repository, which a reporter filing a bug does not have.

**A url is nowhere near long enough to worry about**, because the template splits the body into
fields: a real report measured **449 characters**. The only unbounded part is what a reader types,
and that is capped.

## Patcher version

`gradle/libs.versions.toml` tracks Morphe Patcher and the patches library at **2.1.0**, which is
what the manager ships and what the template builds against. It was pinned at patcher `1.3.3`
for a long time because the ported sources were written against that API; that migration is
done, and the pin is no longer something to preserve.

**Build against the same major as everything else loaded.** Morphe applies the behaviour of the
newest patcher any loaded bundle was built for to *every* loaded bundle, and a bundle built for
an older one is called out in a warning rather than an error:

```
WARNING: Patches built for an older version of Morphe Patcher are applied with the behavior of
Morphe Patcher 2.0.0 that Morphe Patches 2.0.0 was built for, and may not work as intended:
  Sync Up 1.9.2, built for Morphe Patcher 1.3.3
    - Fingerprint strings must equal a string of the method, instead of only being contained in one
    - Fingerprint instruction filters before a filter that does not match are retried with their
      next matching instruction, instead of only the first filter
```

Almost nobody runs this bundle alone — it is loaded alongside Morphe Patches for the Clone app
patch — so that warning is what a user sees, and the behaviours it names are the ones that
actually apply.

**A fingerprint string has to equal a whole string of the method, not a fragment of one.** This
is true on 2.x regardless, so it is worth keeping right even though the warning is gone.
`Spoof client` broke exactly this way before the migration: it matched on
`"authorize.compact?client_id"` and on `"Basic"` where the app holds the whole authorization url
and `"Basic "` with its trailing space.

Checking a string against the APK is not enough on its own: it can be an exact string of the app
somewhere else while being only a fragment within the class the fingerprint targets, which is
what `"Basic"` was — exact in okhttp's `Credentials`, a fragment in Sync's own. Read the strings
of the *target* class. Where the whole string cannot be written down because it names the package
or the version — the user agent does both — match with `custom` over the method's instructions
instead, which is not string matching at all and so reads the same under either behaviour.

### The manager draws an option from its words, not only its type

**A text option whose description says `folder` is drawn as a folder picker.** Morphe Manager's
`resolveOptionKind` (in `morphe-manager`, with `OptionKindTest` beside it) gives a plain
`stringOption` with no presets a picker over `/storage/emulated/0/folder` wherever its
description contains `folder`, `image`, `mipmap` or `drawable`, or its key contains `icon` or
`header`; `file path` in the description makes it a file picker, `separated by commas` a list,
and `color` in the key or the title a colour picker. There is no way for a patch to say "this is
text", so the words are the only lever. It shipped in v1.17.0-dev.9: the S3 bucket folder, both
keys and the passphrase all asked for a folder, the last three because the warning they share
said *in this one bucket and folder*. The desktop patcher draws nothing, so only the manager
shows it.

`java -jar morphe-desktop.jar list-patches --patches=<bundle> -o -d -x -u` prints every option
with its description straight from the bundle, and is what to sweep. A local
`./gradlew generatePatchesList` is not: run here, it left out the two newest patches while the
release's own run listed all of them.

### What the 1.3.3 to 2.x migration moved

Only four things, and the compiler finds all of them:

- `returnEarly` and `getReference` moved out of the patches library into the patcher:
  `app.morphe.util.*` becomes `app.morphe.patcher.util.*`.
- `indexOfFirstInstruction` and `indexOfFirstInstructionOrThrow` stayed in
  `app.morphe.util`, so those imports are left alone.
- `writeRegister` and `registersUsed` were dropped with nothing to replace them. They are
  reimplemented in `patches/util/Instructions.kt`, since what they say is what the ported
  patches were written to say.
- `PatchListGeneratorKt` is still `app.morphe.util.PatchListGeneratorKt` here. The template
  names it `util.PatchListGeneratorKt`, but the template does not depend on the patches library
  and takes it from the plugin instead — following the template there breaks the task.

The cheapest way to check all of it is to patch with both bundles loaded and `--validate`, which
also catches a fingerprint that matches more than one method:
`java -jar morphe-desktop.jar patch -p patches-*.mpp -p patches-<morphe>.mpp --options-file
opts.json --validate --continue-on-error`. Options are keyed per bundle, so generate `opts.json`
with `--options-update` *while both are loaded* or `-O client-id=` never reaches the patch and
the run dies on a missing option long before it reaches a fingerprint.

## Relationship to Patcheddit

The patch logic is a faithful port. Where this repository intentionally differs:

- Only Sync for Reddit is targeted. All other client patches, the Sync for Lemmy target, and
  the shared code only those used, are dropped. The `.pro` and `.dev` packages were carried over
  as targets at first, at any version; they are dropped too. Neither was ever patched or run,
  every fingerprint is written against the free build, and the paid builds are obfuscated
  separately, so declaring them promised something nobody could check. See `sync/Constants.kt`.
- Patches with no Patcheddit equivalent, written for problems specific to Sync: the RedGifs
  `/info` emulation and the Gfycat to RedGifs redirect. Both came out of endpoints Sync depends
  on that no longer exist. Also the translation patch, and `Unlock Sync Ultra`.
- **Sync Ultra is asked about in three ways**, and a feature kept back may be behind any or all
  of them: `uc.b.j()` (paid for, asked in 43 places), `t7.d0.*` (flags set from afar, all off),
  and a purchase token containing `.AO-` (the developer's own). Where all three are asked
  together the flag **arms** a tamper check rather than gating the feature, so the first is
  answered yes and the second **no** — see the note above, which cost two features four months
  of being invisible. Where only the first is asked
  it is usually a small local thing. What needs Sync's own servers — copying paints and tags
  to them, cloud backup, and Sync's own *Restore comment* button — is left gated, since those
  services answer 401 or nothing at all. Painting and tagging on the phone both work, and removed
  comments are restored by `Automatically undelete Reddit content`. Say it in those words: a
  reader took "paints and tags are left alone" to mean neither worked (issue #76).
- The Boost patches that were worth porting are reworked rather than copied, because Sync
  differs at every hook point: no JRAW, a different thread URL shape, raw markdown instead of
  the `_html` fields, Glide on its own client, and a layout driven menu. `org.json` is used
  rather than Jackson, and caches are in memory rather than Room, so the bundle takes on no new
  dependencies.
- Boost's *Fix audio in downloads* is not ported: Sync has its own MPD parser fix. Its
  */r/all* patch is not ported either; it addresses a Boost specific bug, and there is no
  evidence Sync has it.
- Identity: project name, `rootProject.name`, the bundle `about` block, and Gradle group
  (`app.syncup`) are this project's. Required by the upstream Section 7 name restrictions.
- The `Spoof client` option help text says "Sync Up documentation" rather than the upstream
  project's name.
- Release plumbing follows the current
  [morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template) rather than
  Patcheddit's older setup: `.releaserc`, `release.yml`, `open_pull_request.yml`,
  `package.json`, and the README patch list generator all come from there. No GPG signing is
  configured, so `signatureUrlTemplate` is empty.
- `patches/api/patches.api`, the settings and `addresources` resource trees, and the unused
  `:patches:stub` project are not carried over. The API dump was stale upstream; the resources
  belong to settings patches this bundle does not use.
- `test/test_all_apks.py` points at `morphe-desktop` (morphe-cli was renamed), tolerates a
  missing `test/config.json`, and carries a PEP 723 header.

When porting a fix from upstream, keep the `Copyright 2026 wchill` headers on ported files —
that attribution is what the upstream license requires.

## Licensing constraints

GPLv3 with Section 7 conditions inherited from **both** Patcheddit and Morphe; the full text
is in [NOTICE](NOTICE). Two things constrain the code:

- **7c name restriction.** Do not name this project, its bundle, or its branding after
  "Patcheddit" or "Morphe". Descriptive references ("compatible with Morphe", "derived from
  Patcheddit") are fine. Note that `app.morphe.*` package names and the
  `PatchedditInterceptor` class name are inherited identifiers in ported code, not project
  identity — leave them alone.
- **7b attribution.** Both upstream notices must stay reachable: `NOTICE`, the README license
  section, and the license texts bundled into the `.mpp` under
  `patches/src/main/resources/branding-license/`.

## Conventions

- Semantic commit messages; the release version and changelog are generated from them.
  `feat:` minor, `fix:`/`bump:`/`perf:` patch, `chore:` no release.
- Work on `dev`. `main` is stable releases only, reached by merging `dev` (not squashing).
- **Squash the steps of a fix before `main` sees them.** A bug that took several attempts
  belongs in the stable changelog as the fix that worked, not as the attempts: `main` is merged
  rather than squashed, so every commit on `dev` reaches the notes. Prefer not creating the
  noise in the first place — ship an attempt on `build(Needs bump):`, which publishes a
  prerelease and is hidden from the notes, and keep `fix:`/`feat:` for the version confirmed to
  work. Where attempts have already gone out under those types, fold them together on `dev`
  before opening the merge. Rewriting commits that have already been released strands the git
  notes semantic-release keys by commit SHA (`refs/notes/semantic-release-*`), and the next
  release fails until they are re-attached, so squash before the prerelease that supersedes
  them rather than after.
- **Diagnostics go on `chore:` commits.** Because `main` is merged rather than squashed, every
  commit on `dev` appears in the stable changelog, and a release that reads as six entries about
  a diagnostic that no longer exists is worse than no entry at all. A patch written to answer a
  question is `default = false` while it exists and is deleted once it has answered, before the
  release that would ship it. A `chore:` commit publishes nothing, so a diagnostic that has to
  reach a device goes on `build(Needs bump):`, which releases a prerelease and is hidden from
  the notes — the scope has to be exactly that for `.releaserc` to match it.
- **Every patch names a category, and a new one joins an existing group rather than starting
  its own.** `category("...")` in the patch builder is what the manager groups the list by, and
  a bundle where some patches are grouped and others are loose reads as a mistake. The nine in
  use, with what belongs in each:

  | Category | What goes in it |
  | --- | --- |
  | `1. Essentials` | Without it the app is broken or cannot reach Reddit at all |
  | `2. Media` | Pictures and video: loading them, playing them, drawing them |
  | `3. Archives` | Recovers what Reddit or Imgur no longer serves, by asking a third-party archive |
  | `4. Feed` | The list of posts itself — what it shows and where it sits |
  | `5. Interface` | Sync's own controls: the bars, the buttons, the gestures |
  | `6. Styles` | A whole look for Sync, chosen under *Settings > Style*: Glass and Expressive |
  | `7. Text` | The words of a post or comment, and what is done to them |
  | `8. Privacy` | Keeps something from being seen or handed out |
  | `9. Advanced` | Changes the build rather than the app: cloning, debugging |

  **The number is load bearing and is shown to the reader.** The manager sorts the groups by
  the category string itself — `byCategory.keys.filterNotNull().sortedBy { it.lowercase() }` in
  `PatchesListShared.kt`, with `title = category` drawn raw — and there is no ordering field, so
  without the number the groups come out alphabetically and `Advanced` leads the list. A ninth
  category takes the next number; renumbering to insert one in the middle means touching every
  patch in the groups below it, so add at the end unless the order really matters.

  A patch takes exactly one, so file it under what it is *for* rather than everything it
  touches — *Unblock Imgur* goes in `Media` though it routes through proxies, because what it
  does for the reader is make a picture appear. Add a tenth category only where a patch fits
  none of these, never to give one patch a group of its own. The *What the patches do* section
  of `README.md` carries the same nine headings, so a patch moved between groups moves in both
  places.

- **Patch descriptions are one or two sentences of what the patch does.** They are read in the
  manager by someone choosing patches, not by someone maintaining them: no reasoning about why
  the patch exists, no account of what was learnt writing it. The detail — what a patch changes
  and where it stops — goes in the hand-written *What the patches do* section of `README.md`,
  below the `PATCHES_END` marker.
- **Every list of three or more in text this bundle writes takes the Oxford comma**, in patch
  descriptions, settings rows, banners, issue templates, and the README alike. Sync's own stock
  text is left as it is. It is worth a regex sweep over the string literals in `extensions/` and
  `patches/` rather than only the sentence being edited: `Open it there to like, comment or
  follow` shipped in the Instagram banner months after the rule was set, because the rule was
  applied to new text and never swept across what was already there.
- **Text this bundle writes uses US spelling**: *color*, *behavior*, *favorite*, *center*,
  *gray*, *canceled*, and *-ize*, in patch names, descriptions, settings rows, messages, help
  pages, and the README. A patch shipped as *More theme colours* while every row it added said
  *color*. Identifiers such as `ThemeColours` are not read by anyone choosing patches and stay as
  they are. Renaming a patch costs readers their saved choice for it in the manager, so get the
  name right before it ships.
- **No toasts in a stable release.** `Logger.printException` raises one, and it is not
  conditional in practice: it is gated on `BaseSettings.DEBUG_TOAST_ON_ERROR`, which defaults to
  `true` and has no settings UI in this bundle to turn off. Use `printInfo`, which logs the same
  message and exception without the toast. Toasts are acceptable in a prerelease being tested;
  the extension carried none into v1.7.0.
- Never hand-edit `CHANGELOG.md`, `patches-list.json`, `patches-bundle.json`, or the region
  between the `PATCHES_START` / `PATCHES_END` markers in `README.md`. The release writes them.
- Do not create releases by hand.

## Known rough edges

Inherited from upstream:

- The `sync/ads/DisableAdsPatch.kt` builder plus its `syncforreddit/ads` wrapper is now an
  indirection with a single caller, since the Lemmy target is gone.

The `println` in `ModifyWebViewPatch.kt` and the unused `CREATE_NEW_CLIENT_METHOD` in
`reddit/customclients/Constants.kt` were removed before v1.7.0.

Current, from this project's own patches:

- Tapping an archive row in the post menu opens the browser but does not dismiss the sheet.
  That patch is handed the sheet's root view rather than the sheet, so it has nothing to close.
  Closing one is possible where the sheet itself is to hand: `x3()` resolves through a stub on
  `s9/f`, and an androidx stub costs nothing since the stubs are compile only.
- **Sync classifies media by host, never by what the file is.** `Lc8/e;->h` is the classifier
  and it writes `sync_type`; the verdict for a video comes from `Ly7/c;->u`, which is
  `url.contains("v.redd.it")`, with `->m` for `mixtape.moe` and the gif family beside it. **An
  address ending in `.mp4` is never a video on its own**, which is why giving a post Reddit's
  `is_video` and its whole `reddit_video` block changed nothing — twice, before the classifier
  was read rather than guessed at. An image is `Ly7/c;->j`, which does accept an extension, which
  is why pictures worked and video did not. Note that `wc.p.a` only unescapes entities, so the
  query survives into every one of these tests.

  A mirrored video therefore carries `v.redd.it` as a parameter the instance ignores, which is
  what makes it draw as a video. **The cost is that Sync then badges it `reddit ▶`**, since it
  believes it is one — noted below as cosmetic.
- **A mirrored video would be badged `reddit ▶`, and `MirroredViews.settleBadge` answers it.**
  The consequence of the above: Sync picks the badge from the host of the media, which is
  Reddit's for anything a mirror wants played. The plain `play_video` badge Sync already carries
  for what it cannot name is drawn instead, keyed on the marker both mirrors write rather than on
  either of them — so it covers X and Instagram alike, which was measured rather than assumed.
  **Sync asks in two of the six shapes**: `IndicatorView.b` is reached from `SimpleHolder.h`,
  `CardImageHolder.h` and `SmartMediaView.b`, and across a sweep of all six on a mirrored feed it
  ran in Cards and Slides and in none of the other four. So a shape showing no badge at all is
  Sync's doing, not this bundle's.
- **Instagram's several-pictures post is Reddit's gallery, and the contract is exact.** A
  carousel carries neither `image_url` nor `video_url` but an `images` array; four of twenty real
  posts were these. Sync reads `gallery_data.items[].media_id` as a key into `media_metadata`,
  and within each the **last** entry of `p` — with the *throwing* getters, `getJSONObject` and
  `getString`, so a field left out takes the row down rather than drawing without it. The post's
  `url` must be `reddit.com/gallery/<id>`, which is what a gallery is recognised by.

  **Tapping one makes Sync ask Reddit about the post by id**, `api/info.json?id=t3_…`, rather
  than using what it already has — which answered 404 and opened nothing. That endpoint is now
  claimed too, and answers in the single-listing shape it uses rather than the two a thread is
  read from. Measured: `MultiImageActivity` opens and reads `1 / 3`.
- **An Instagram story is not a post.** `instagram.com/stories/<name>/<id>` is left alone and
  opens in a browser. Kittygram has a `/stories/:id` route, but stories need a signed-in session,
  so this is only worth doing for an instance configured with one.
- **Instagram's comment count includes replies and the instance's list does not.** A post saying
  five comments can show four, and that is not a page missing: the flat list the instance
  answers with holds top-level comments only.
- **A username and a shortcode are not written in the same alphabet, and they differ in both
directions.** A username holds letters, digits, underscores, and **periods**, never ending in
one and never two running, up to thirty characters; a post's shortcode holds letters, digits,
underscores, and **hyphens**. Checking an address against the shortcode's alphabet to decide
whether it names an account therefore rejected every handle with a period in it, and the tap
fell through to Sync, which handed the address to a browser — measured on the same post, where
`@majorly.mc` opened a browser while `@paramountplus` opened in the app. The rule lives in
`InstagramCaptions.isHandle` and is asked of a caption and an address alike, so that a handle
this bundle makes a link of is one it will also open; it was already right for the caption,
which is what made the two disagree.

**An account named in a mirrored post opens inside Sync.** `XLinks.opensAccount` and
`InstagramLinks.opensAccount` catch a tap on an account's own address at `Ly7/b;->b` and hand
the handle to `CasualActivity.e1`, consuming the tap — there is no address that reaches a
mirrored feed, so it cannot be done by rewriting. What counts as an account is kept on each
service rather than shared: X allows fifteen characters of letters, digits and underscores and
keeps a list of paths for itself, where Instagram allows thirty and periods and keeps a different
one. Note that both this and the rewrite are injected at index 0 of the same method, so whichever
goes in **last runs first** — the account question has to be asked before the rewrite turns a
mention into something it no longer recognises.

**A mirrored account's own feed is reached only by tapping the author.** An address of the
  form `reddit.com/r/@name` is not recognised by `LinkHelper` as a subreddit — its matching
  rejects the `@` — so such a link opens Sync's own WebView showing reddit.com instead. Tapping
  the author row works, because Sync opens a profile by name rather than by address, and
  `/user/@name` is claimed by the interceptor. **Measured both ways.** A mention therefore still
  points at `instagram.com/<name>` or `x.com/<name>`, which is right for anything handed out, and
  the tap on one is answered rather than rewritten — see `opensAccount` above.
- **A mirrored feed row shows no counts, and an age that is approximate.** A grid item is a
  thinner thing than a post: Instagram gives it no timestamp and no counts at all, only when a
  post is asked for by itself. The age is recovered from the media id, which carries the moment
  in its high bits — `(id >> 23) + 1314220021721` in milliseconds, measured as **1,903 seconds**
  out against the real timestamp, which is nothing against a row reading days and visible on one
  reading hours. Without it Sync draws the word `null` where the age belongs. There are no
  counts to draw, so the row does not draw any: `PostDescriptionTextView.H`'s fifth parameter is
  answered false, which takes the score, the bullet and the comment count out together, and
  `PostStatsTextView.G` — the card and slide families' own counts view, which that gate does not
  reach — is hidden where both are nought and reworded from `points` to `likes` where they are
  not.
- **Nothing on a mirrored post can be pressed, and the buttons are found by class rather than by
  holder.** `UpvoteButton`, `DownvoteButton`, `SaveButton`, `ReplyButton`, `HideButton` and
  `ModButton` are hidden by the simple name of the view's class, which is why one sweep covers
  all six shapes without naming a field on any holder — see
  [Six shapes of feed row](#six-shapes-of-feed-row-and-how-to-sweep-them). Note there are two
  unrelated `SaveButton` classes, one for a simple row and one for a card. What this bundle hid
  is remembered in a `WeakHashMap`, because rows are recycled and Sync hides some of these
  itself — a `Mod` button to anybody who is not a moderator above all, so putting back whatever
  happened to be invisible would offer a reader something they are not allowed.
- The undelete patches call Arctic Shift and the Wayback Machine, both free community
  services. Results are cached and only fetched when a thread actually contains removed
  content. Keep it that way; do not add speculative prefetching.
- **The undelete interceptor holds the comments while it asks.** It reads the reply, calls the
  archive, and only then hands the thread back, so whatever the archive takes is time the
  comments are not on screen. Arctic Shift went down for an afternoon and every thread holding
  anything removed sat for sixteen seconds — the old fifteen second read timeout, paid again on
  each thread, since only a success was remembered. The wait is five seconds now and a host that
  has failed twice is left alone for five minutes, so an outage costs one wait rather than one
  per thread. Anything added here has to stay bounded the same way: these services are free and
  being briefly down is normal, not exceptional.

  **That was not enough on a large old thread, so the interceptor no longer waits for the
  archive.** It asked for the thread's whole comment tree, which for r/pics `l77fdv` (6,617
  comments) is 10.5 MB. The five second timeout only bounds a silence, so a download that keeps
  arriving was never cut off. A reader saw no comments for over fifteen seconds. Two changes:

  - **Only the taken-down comments are asked for, by id**, as `comments/ids`, up to 500 per
    request. 100 and 500 ids both answered in about 1.3s. The by-id answer has the tree's shape,
    and each comment is remembered whether or not the archive has it.
  - **The archive gets 1.5 seconds** (`RestoreInPlace.IN_TIME_MS`). If it answers in time, the
    restore goes into the JSON as before. If not, Sync gets Reddit's comments unchanged and
    `RestoreInPlace` writes each restored row when the answer arrives. Comments are rows of
    `tbl_posts` behind a `CursorLoader` on `RedditProvider.B` (`q8/c`), so `update(q, values,
    id)` followed by `notifyChange(B)` redraws a comment where it sits. Translation already
    rewrites a comment this way, and Sync collapses one this way. A row is written as Sync's
    parse writes it: `body_raw = wc.p.a(body)`, then `body_processed = d7.f.r(_, body_raw)`.
    The first argument to `r` is unused.

  **`update` on `q` always returns 0**, so it cannot say whether a row exists. Rows may not be
  stored yet when the archive answers, and a post's row already exists from the feed and is
  written again when the thread is stored. `RestoreInPlace` therefore reads the rows back through
  `B` with its own projection and selection, which that query passes straight through. It writes
  again whatever has not kept its value, until two readings in a row find everything in place,
  for eight seconds at most. A *View more* goes through the same path but never waits: the
  reader is already scrolling, so it is handed back at once and the archive's answer is written
  in where it sits, unless every comment in it was already asked about, when it goes in at once.

  Measured on the emulator on `l77fdv`: comments on screen in 6 to 11 seconds, against 9 to 21
  with the old interceptor and 4 to 12 with undelete left out, under the same host load. 13 of
  the 14 names came back in place every time. On a second open in the same process, everything
  is restored before the first draw. A removed AskHistorians comment came back with its text
  drawn like its neighbours. Note that the restored text skips `tappableLinksPatch` and
  `superscriptBracketsPatch` on either path, because undelete is the outer interceptor and they
  only ever see Reddit's placeholder.

  **One run logged "not all of them settled", and it would not happen again.** All 13 rows were
  restored correctly in that run; only the read-back timed out before it saw two clean readings
  in a row. Six later attempts did not reproduce it: cold opens, scrolling straight after
  opening, and first opens after a reinstall. Each read-back reading is now logged at debug
  level, giving what was found, which ids were missing, and what was written again. Turn on
  `morphe_debug` and that line explains the next one.
- **The stand-in for `/api/morechildren` could not page, which is what a "load more" stuck on
  *Loading…* was.** `fixMoreCommentsPatch` used to fetch the parent comment, or the whole thread
  for top-level comments, with `limit=500`, then cut the answer down to the ids Sync named.
  Reddit answers a thread or a comment with its first few hundred replies and cannot be asked
  for the ones after them. On `l77fdv` the first load got 230 of 1,815 from a 1.27 MB answer.
  Every later load asked for the remaining 1,777, was sent the same 1.27 MB, found only the
  trailing "more" among it, and handed that back, 3 to 4 seconds a time, in a loop, so the end
  of the thread could not be reached. A smaller `limit` cannot fix this, because it reaches
  fewer comments rather than later ones.

  Now the first 10 named comments are each fetched by
  `/comments/<link>/_/<id>?limit=50&context=0`, all at once, on a client of the patch's own,
  because one interceptor chain cannot carry several requests at a time. Nothing inside it
  rewrites a thread's answer, so nothing is skipped. The rest go back as a synthesised "more".
  Sync stores a "more" as the row `more_<id>`, keeps its `children` in `commentMoreIds`, and
  reads only `children`, `id` and `parent_id`. So the synthesised one takes the first remaining
  id as its own, as Reddit's do, which keeps it apart from the one it replaces. A comment that
  could not be read goes back into that list rather than being lost. Measured: batches of 10
  in 0.5 to 2.3 seconds, the count going 1,815, 1,805, 1,795 and on, exactly one top-level
  "more" left in the database each time, and no comment stored twice. A nested *View more (2)*
  fetched both comments with their replies and left nothing over. A single named comment is
  still one request at `limit=500`.
- Restored text is marked by a coloured note appended to the line under the author, built with
  Sync's own header builder, because Sync has no equivalent of the model field Boost renders its
  markers in. The wording comes from Reddit's own placeholder (`[ Removed by moderator ]`), so
  it says what actually happened rather than guessing.

### Reading Instagram in Sync: what was learned the hard way

- **The patch is ticked in the patcher and the feature is off in the app**, which are two
  different switches and are easy to confuse. A build where the patch was left out looks
  exactly like one where the feature broke — the link is handed straight out to a browser —
  and half an hour went into "what regressed" before the patch log answered it. Check
  `Skipping disabled:` in the patcher output first.

  Both mirrors became `default = true` so that a reader who never scrolls the patch list still
  learns the feature exists: applying the patch is what puts the switch and the way in to the
  instance screen into Sync's own settings. The rows are written
  `app:isPreferenceVisible="false"` and revealed by `XSettings.settle` / `InstagramSettings
  .settle` as any settings screen loads — unconditionally, so the hidden attribute only keeps
  them away on a build whose extension is not running, not until an address is set.

  **Applied with nothing configured is indistinguishable from not applied**, measured rather
  than argued: a feed, a post and a comment box come out pixel-identical bar the clock and a
  blinking caret, and not one line is logged. Both interceptors ask the host, then
  `instance == null || !isOn()`, then `chain.proceed` without reading the body; the per-row
  hooks go through `Mirrored.is`, which is two `startsWith` tests on the post id.
- **An inserted instruction is jumped over.** Inserting at an index that something branches to
  does not put the new code on that path — the branch is adjusted past it and lands exactly
  where it did before. A guard put in the middle of `Lq8/e;->h` to skip the archived and locked
  badges was never reached, because the test above it jumps straight to the badge it guards.
  Index 0 is always safe. Anywhere else, prefer `replaceInstruction` with a call of the same
  shape: the question `post.d()` becomes `archivedBadge(post)` and every branch stays put.
- **`Lq8/e;->h` draws the title, not only the badges.** Returning early from it takes the post's
  title with it. The flair, the author's tick and the pinned, archived and locked markers are
  all appended there, in that order.
- **Some of Sync's fields keep their names.** Anything ButterKnife binds survives the minifier:
  `mFab`, `mButtonUpvote`, `mButtonDownvote`, `mButtonSave`, `mButtonReply`, `mCommentActions`.
  So does every view id (`comment_actions_upvote`, `toolbar_sort_small`). Reaching a view by
  name is steadier than hunting the layout, and `uiautomator dump` on the running app is the
  quickest way to find the name.
- **A register count of two means `v0` is `p0`.** `onReplyClickedEvent` holds two registers, so
  a `move-result v0` replaces the fragment itself and the class will not verify. Sync overwrites
  `p1` with its own first result two instructions later, so that is the free one. Read the
  register count before choosing a scratch register, every time.
- **The thread arrives before its post does.** A fragment is handed its thread in `onCreate` and
  that thread knows nothing yet; the post lands later. So anything deciding from the post as the
  views are bound decides from nothing. Asking again before each frame, with a pre-draw listener
  that takes itself off once there is an answer, is cheap and is what the reply button does.
- **The toolbar is written three times.** `n`, `o` and `s` on `PostsSmallSubredditToolbarView`
  all write it, and a thread is named twice: the feed it was opened from while the post is being
  fetched, and the real name once it arrives. All three are hooked and all three defer.
- **Play badges are static bitmaps.** `RedditApplication.i()` decodes each `play_*` drawable once
  into a static, and `IndicatorView.b` picks one from the kind of post and the host of its media.
  `play_video` is the plain one, with no service name on it.
- **`(instagram.com)` after a link is Sync's own.** The `inlineLinkSources` setting appends the
  source to any link whose text does not already contain it, on Reddit posts exactly the same
  way. It is not something this bundle does and it is not a mirror-only oddity.

### Sheets, chips and the comment header: what the menu work taught

- **A row hidden after a sheet has been measured leaves the sheet floating.** Material offsets
  the sheet to `parentHeight - childHeight`, and the slide-in animates towards the figure worked
  out when it began, so content that shrinks a frame later pulls the bottom up while the top
  offset stays. Measured on a 2400 tall screen: a `Post options` sheet running from y=245 to
  y=1707 with 630px of the comments showing through underneath, where Reddit's own ran to 2337.
  **Asking for a layout at that moment does not fix it** — the sheet is still settling and
  Material keeps the position it is animating towards, which is why `setVisibility(GONE)`,
  which requests a layout by itself, did not already correct it. Forcing a full re-layout later
  snapped it to `[0,875][1080,2337]`, which is how the mechanism was confirmed. The correction
  has to be asked for on each frame until the sheet is against an edge again. A sheet opened
  from the toolbar is against the *top*, and while one is sliding in its bottom is past the
  bottom of the screen — so "flush with either edge" is the test, and "below the screen" must
  not count as settled or the listener removes itself before the frame that matters.
- **Reading a container's words gives you its first child's.** A walk that asks each child what
  it says, to decide whether to hide it, must first ask whether the child *is* a row: the
  thread's own `More actions` sheet is a grid of twelve whose first cell says `Reply`, so the
  container was read as saying `Reply` and the whole grid was hidden, leaving a heading with
  nothing under it. Counting the words inside distinguishes them — a row carries one title, a
  grid carries twelve. The post's own menu escaped this only because its first row says
  `Mark as read`, which matches nothing.
- **The bullet between a name and a score is a setting, and the score going leaves it behind.**
  `Lq8/e;->d(Loc/c; TextView; Lxa/d; Lxa/d; Z)V` builds a comment's header, and it reads
  `SettingsSingleton.x().delimitCommentScores` — *Delimit scores with a bullet point*, in
  `res/xml/cat_comment_view_customization.xml` under `delimit_preference` — then writes
  `"• "`, then the score or `[score hidden]`, then `" • "` and the age. So answering the score
  as nothing with that setting on reads `@name •  • 1h`. Write over the `const-string` rather
  than skipping it, so the branch that already skips it when the setting is off stays pointed
  where it was. **Sync writes no bullet after the name when the setting is off** — measured,
  `flower---child [score hidden] • 13h` — so a missing one is not evidence of anything.
- **Reddit hides comment scores on everything reachable for testing.** Every thread tried here,
  including a three-year-old pinned one, answered `[score hidden]`, so the `N points` form
  cannot be got on demand. Read `Lq8/e;->d` instead of hunting for a thread.
- **`CasualActivity.e1(Context, String)` opens a profile by name**, building the
  `user###Overview###<name>###null` descriptor itself. It is the only way in: both addresses
  that look as though they should work were measured and neither does —
  `reddit.com/r/@name` is not recognised as a subreddit, and `reddit.com/user/@name` opens
  Sync's own `WebViewActivity` showing reddit.com. `Ly7/a;->s` is called first and only
  rewrites a string that *contains* `reddit.com/u/` or `reddit.com/user/`, so a bare `@handle`
  passes through.
- **`Ly7/b;->b`'s answer is discarded by every caller**, so consuming a link tap is a matter of
  returning before `->c` runs, not of what is returned. `LinkHelper.y` calls it and returns
  void, `ImageDownloadErrorReceiver` ignores it, and the recursive calls inside `c` hand back a
  register of their own.
- **The profile's chip row is `Overview ▾, New ▾, About, Trophies, Paint user, Tag user,
  Follow, Friend, Block, Share`**, declared in `res/layout/view_chip_group_profile.xml` with
  those exact words — the app writes no `Unfollow`, `Unblock` or `Unfriend` for any of them, so
  matching on the declared word is enough. On a mirror, `Message`, `Trophies`, `Follow`,
  `Friend` and `Block` are all dead, and the last three are writes about a username Reddit has
  never had.
- **Tagging and painting an author are local and work on any name at all.** Both are kept in
  the per-account settings under the name as written, so `@handle` is fine. Measured: painting
  a mirrored author from the profile chip draws the name painted on the post underneath. They
  had been written up as "stored against a Reddit account" and hidden, which left the profile
  row offering both while a comment by the same account offered neither.
- **`uiautomator dump` refuses far more often on a profile than on a feed**, and a loop of
  dump-swipe-dump mostly produced `No such file`. Where the question is "which chips are
  there", `screencap` of the row at two or three scroll positions answers it and cannot lie.
  Note that a left-to-right swipe is Sync's own swipe-back, so a row can only be scanned by
  swiping one way: scroll right-to-left and re-open the screen to start again.

### Six shapes of feed row, and how to sweep them

**A post is drawn by one of six holders and they share almost nothing.** *Change view* offers
List, Compact, Smaller cards, Small cards, Cards and Slides, and the setting behind it is
`ui_mode_new` — `0` to `5` in that order — in the **per-account** settings file. `tablet_mode`
is in the same file, not in the default one, which is worth knowing before writing it somewhere
it will be ignored.

So a change to anything a post draws has to be tried in all six. Writing the setting and
relaunching is a few seconds a go, so there is no excuse for checking one:

```sh
adb shell am force-stop <pkg>
# read shared_prefs/<account>.xml with run-as, set ui_mode_new, push it back via
# /data/local/tmp with chmod 644, then launch
```

That sweep is what found five separate things wrong with work that had been "verified" in one
shape, and all five were invisible in the shape it was verified in.

**The buttons are different classes in different shapes.** `posts/simple/SaveButton` is the
bookmark on a simple row and `ui/views/buttons/SaveButton` is the one on a card — unrelated
classes with the same name, and the card family also carries `UpvoteButton`, `DownvoteButton`,
`ReplyButton`, `HideButton` and `ModButton` from that second package. Hooking one reaches three
shapes of six. The classes keep their names, because the layouts name them, so **finding them by
the simple name of the view's class** covers every shape at once and needs no field name from
any holder. The holders keep their names too, and their ButterKnife fields: `AbstractCardPostHolder`
has `mUpvoteButton`/`mSaveButton`/`mStats`, `CompactHolder` has `mUpvote`/`mSave`, `SimpleHolder`
has `voting`/`save`/`comments`.

**`ui/views/buttons/*Button` is handed no post**, so nothing can be decided from inside one —
its methods are `c()V`, `f(Z)V`, `g(Z)V`. The decision has to come from something that knows the
post, and the one view every holder binds is the description:
`PostDescriptionTextView.H(Lxa/d; I Z Z Z)V`, which is handed the post and is itself a view in
the row. Walking up from it to the row — stopping short of anything whose name holds
`RecyclerView` or `ViewPager` — reaches every button in that row and nothing in a neighbour's.

**Two of `H`'s three booleans are gates worth knowing.** They are handed straight to
`Lq8/e;->g(Loc/c; TextView; Lxa/d; I Z Z Z Z)V`, where each is read in exactly one place:
`H`'s third parameter gates the whole subreddit segment and its trailing bullet, and its fifth
gates the whole score-and-comments block — the line break, the score, the bullet and the count
together, in one `if-eqz`. Answering those two is far cleaner than trying to unpick the text
afterwards, and it is how `0 points • 0 comments` and `@natgeo • @natgeo` were taken off a
mirrored row.

**A card and a slide keep their counts somewhere else.** `PostStatsTextView.G(Lya/a; Lxa/d; Z)V`
is a view of its own, so the description's gate does not reach it; it is handed the post, and
the counts in it are *real* where the post has been read as a thread. `Lt7/e0;` is where the
wording comes from — `a(I)` and `c(I)` both answer `N point(s)`, `b(I)` and `d(I)` shorten a
number — and all four take nothing but an `int`, so the word cannot be decided there and has to
be corrected on the view afterwards.

**An instance method keeps `this` in a register of its own**, in front of the parameters, and
`parameters` does not count it — so the first parameter register is `registerCount -
parameters.size - 1`, one lower than on a static. Reading it as a static put a write at v14 of
14 and the class would not verify, which takes down every feed there is: `VerifyError: register
index out of range (14 >= 14)`. The existing note about parameters beginning where the locals
end is about a *static* method and does not carry over.

**Hiding a view in a row means remembering that you hid it.** Rows are recycled, so a view
hidden for a mirrored post can be handed a Reddit one — but Sync hides some of these itself, a
`Mod` button to anybody who is not a moderator above all, so putting back whatever happened to
be invisible would offer a reader something they are not allowed. A `WeakHashMap` of the views
this bundle hid is the whole of it, and weak keys mean a view that has gone takes its entry with
it.

**`uiautomator dump` is the wrong tool for a chip row or a frontpage.** It refuses while a
window is not idle, which an autoplaying video guarantees, and a loop of dump-swipe-dump mostly
produced `No such file`. `screencap` of the row at two or three scroll positions answers
"which chips are there" and cannot lie. Note also that **a left-to-right swipe is Sync's own
swipe-back**, so a horizontally scrolling row can only be scanned by swiping right-to-left and
re-opening the screen to start again.

**Sync's *Restore from backup* is the system document picker, not a list of its own.** It opens
`ACTION_OPEN_DOCUMENT` and reads whatever file is chosen, so a backup written by anything at all
is restorable as long as the JSON is the shape `i4` writes. Measured on a device: a file written
by `autoBackupPatch` was picked out of the folder and Sync answered *Settings restored*. The
written file carried 180 keys against the 175 of one Sync had written minutes before, the five
being the rows this bundle has since added, with the same four-space indentation and no key
missing either way.

**A summary written as a screen loads must not say what a switch beside it says.** The
automatic backup row carried `Off.` in its summary and the state in its switch, and tapping the
switch left the two disagreeing until the screen was opened again — `pa.d.t3` runs when a screen
is built and at no other time. Either a change listener or a summary that says something a
switch cannot; the second is the one that cannot drift.

**An escaped query in a signed media path hides the ending twice over, and the second place was
missed for months.** `X.endingOf` reads past `%3F` when it writes the ending onto a mirrored
address; `InlineCommentMediaPatch.isMedia` cut the address at a literal `?` and did not. So
`/video/<hmac>/https%3A%2F%2F…%2Fx.mp4%3Ftag%3D29?v.redd.it=1&sync-up=.mp4` came out as
`…x.mp4%3ftag%3d29`, matched no ending, and was never claimed — while a gif in the reply above
it drew perfectly, because a gif is served from `/pic/…mp4` with no escaped query in the path.
The reader sees one reply draw its video and the next say `Video¹` over a card with their own
server's address written across it.

**The tell is silence, not a refusal.** `inline comments: … is not known yet` means the shape
was asked for and did not arrive; **no log line at all** naming the address means `isMedia` said
no and nothing ever considered it. Grep the capture for the media id before reading anything
into which message appeared.

### The theme: one palette class, one summary, and Sync's own colour row

**Every colour Sync draws comes out of `gb.i`, as a pair.** A no-argument method asks whether the
app is dark (`t7.s.e()`) and calls a `(Z)I` method with the answer, so answering the `(Z)I` one at
index 0 recolours that part everywhere it is drawn, in both modes. `themeColoursPatch`
(`ui/theme/`) does that for six of them. Which part each is was **measured**, by painting one at a
time magenta and reading the screen, because the names and callers do not say:

| `(Z)I` | Paints |
| --- | --- |
| `Q` | the background behind everything, status bar area included |
| `g` | post and comment cards, and the *Hot* / *Change view* / *Random* buttons |
| `i` | vote and comment chips, a post's text box, code blocks, the search box |
| `y` | icons and numbers on those chips, and the save and menu buttons |
| `G` | bottom bar, rail, the status bar once scrolled, a thread's toolbar coming back over comments |
| `N` | the selected pill on the bar and the rail |
| `E` / `L` / `r` | primary text, secondary text, highlight: Sync's own overrides already cover these |

`G` is **not** the settings toolbar, which stays on the background and turns grey on scroll; that
grey comes from somewhere else. `A`, `n`, `c` and `w` drew nothing on any screen tried. Links are
not a palette method: `BaseTextView.x()` sets `setLinkTextColor` from its private `o()`, which
answers `gb.i.q()`, so the link colour is answered there and falls back to the highlight. The
theme preview (`SingleThemePreferencePreview`) asks `gb.i.r` once for its link example, which is
swapped for one call of the same shape.

**A screen is redrawn only when `gb.i.s()` changes.** That is a hash of Sync's own theme settings,
noted by every `BaseMaterialActivity` as it is built and compared on the theme broadcast and on
every `onStart`. A colour of ours left out of it changed nothing on the screen until the screen
was rebuilt, which reads as the setting not saving. Ours are folded in before its one return.

**Sync's colour row is reusable, but three things about it assume Sync's six keys.**
`MonetDarkColorOverridePreference` draws, picks, resets (*Auto*) and saves through
`SettingsSingleton.C` (the `#RRGGBB` text, in the per-account file) and then
`SettingsSingleton.v`/`.e`, which find a field of that name on `Settings` by reflection and throw
for any other; `Q0` gives the automatic colour and throws `Unexpected color key` for any other.
All three are answered for `sync_up_theme_*` keys first. Its title and icon are `app:title` and
`app:icon`, not the `android:` names, and the `app:` ones win.

**Read the colours through `t7.z.g`, the accessor Sync's row writes with**, so that whichever
account is signed in the two agree. And force full opacity on what is read: a picked `#000000`
is otherwise 0, which means automatic.

*Share theme* exports only keys beginning `monet_`, read by reflection, and *Load theme* applies
only those, so ours are added and read at each end. *Reset* on Theme management removes every key
on the screen, ours included, then reloads, which needs nothing. Measured on a device: all six
view types in both modes, tablet dual and single pane, the gathered page, search, a backup
carrying all thirteen keys set and a restore putting changed ones back, share, load, reset, and
the background winning over *AMOLED black*.

**The Glass style has a set of colors of its own, kept beside Stock's rather than over them.**
`ThemeColours` answers from `sync_up_theme_glass_<mode>_<part>` while `GlassConfig.styled()` is
true and from the Stock keys otherwise, so choosing a style never rewrites a color and switching
back gives Theme management exactly as it was. Glass also answers `E`, `L`, and `r` (text,
secondary text, highlight), which Stock leaves to Sync's own overrides, so nothing of ours is ever
answered for them there. On *Auto* a Glass part is the wallpaper's, read from
`android.R.color.system_accent*` and `system_neutral*` from API 31, and 0 below it, which lets
Sync work it out. Glass panes are drawn in a white fill, so a color chosen for posts and
comments tints that fill and keeps its alpha; on *Auto* the panes are white as before.

**The glass's hue is its own shade of the palette, not the cards color.** In Glass the *Posts
and comments* row answers Sync's `gb.i.g` as well, which Sync draws in places that are not panes
(the *Hot* and *Change view* buttons among them), so a bright Auto there lights those up in dark
mode. `ThemeColours.glassTint` therefore gives the panes `system_accent1_10` in light mode and
`system_accent1_500` in dark, while the row's Auto stays a neutral; a color picked on the row
tints both. In dark mode the pane is the tint at 5 to 24%, so how light the tint is decides how
bright the panes read behind light text, and `accent1_100` read as too bright.

**A setting written with `putInt` and read with `getString` throws, and the throw was caught.**
The wash's strength slider wrote an `int`; `SyncUpSettings.number` reads a list's text, so every
read threw `ClassCastException`, was logged, and fell back to *Subtle*. The slider moved and the
row's summary changed, and nothing else did. `SyncUpSettings.count` reads either.

**The wash's color is not one of Glass's palette parts, so it has to be in the theme hash.**
Sync redraws a screen when `gb.i.s()` changes, and Glass's colors are folded into it; the wash
was not, so picking one changed the page's own wash (which `GlassConfig` follows by listener) and
left the preview and the row drawn as they were.

**A comment paints its own opaque background, so it was never glass until that was answered.**
`CommentRow` has no background; its indentation helper (`Lcom/laurencedawson/reddit_sync/ui/views/comments/a;`,
the method taking a `Canvas`) fills the whole row in `gb.i.f()`, the card color, then shades
each indent band in a color its private `a(I)I` works out, then draws the bars in `gb.i.P()` and
Sync's own dividers in `gb.i.t()`. That fill covered the glass pane a comment was given, so a
comment in Glass was Sync's card grey with a rounded edge, and in dark mode on Auto that grey was
what read as too bright. The fill's `gb.i.f()` is swapped for `GlassLook.commentFill` there and
only there, since `f()` is asked all over the app, and each band's color is answered where it
lands. Logging every view's background in a row is what found it: every one said `none`.

**The helper asks its depth color twice, and only the first is a band.** `a(I)I` gives the shaded
band before the loop that reads `colorfulComments`, and inside that loop it gives each indent
line's color, which with the setting off is `gb.i.t()` at alpha `0x55`. Clearing every result of
`a(I)I` hid the colored lines with the band, so only the calls before that `iget-boolean` are
answered. Each line is one `drawRect` (an `invoke-virtual/range`) after it, which is swapped for
`GlassLook.indentLine` over the same registers: Sync's rectangle where glass is off, and an etch
in the line's color with a glow to its right where it is on.

**One pane per thread is drawn as the list's background, not on the rows.** `ThreadPanes` walks
the list's children on each draw, groups them by indent, and draws a rounded pane per run and an
etched line (a dark hairline over a light one) between rows; the rows wear a press ripple and
nothing else. A top-level comment is the one indented least, and since the first comment under
the post always is one, the smallest indent a list has shown is kept per list. A comment's
indent is where `comment_row_info` starts within the row, 36px at the top level and 36px more per
level at 2.25 density; a *View more* row is a `LoadingTextView`, indented by its padding. A
list's background is only redrawn when the list redraws, which a fold's translations do not
cause, so `ThreadPanes.follow` hashes where every row is drawn on each frame and invalidates the
list when it moves. **The comments list is on Glass's list of views made clear**, which runs
first each frame and would leave the panes nowhere to be drawn, so it is skipped there while
threads are chosen.

**A post's flair is a `PostFlairTextView`, and is colored two ways.** `M(String)` is handed
Reddit's color, tints the box to it at `0x66` and blends the text toward white or black, or uses
`gb.i.h()` (Sync's flair gray) for none; `I()` builds the box afresh, and the base view calls it
on its own. On a thread's own post the flair was colored without `M` ever running, so Glass
notes the color at `M`'s top where it can, dresses at the end of both, and otherwise reads the
color off the box Sync painted, which needs Android 7 for `GradientDrawable.getColor`.

**The viewer's scrub bar runs along the top of the details pane, inside its rounded corners**,
so on glass its ends crossed the curve. Its track is padded in by the pane's side inset plus half
its corner radius, the same at both ends. It sits in `image_gif_seek_wrapper`, a strip over the
top of `image_bottomsheet` in the coordinator, and the details button (`image_options_button`) is
144px tall against the others' 78, so a bubble filling it reached up into the bar's row; it is
drawn at the others' size, centered. **A seek bar only works out its track when its size
changes**, so padding given to one already laid out moves nothing until it is laid out again at
another size, which is what `padSides` does. The round buttons there kept Sync's small padding and so filled their bubbles;
each icon is now about half its bubble's diameter, scaled `FIT_CENTER`, with Sync's padding and
scaling given back off glass.

**The scrub bar is `GlassScrub`'s, a `LayerDrawable` with Android's three ids.** The background,
the buffered part (`secondaryProgress`), and the played part each draw a band across the middle of
their bounds, the last two clipped by `ClipDrawable` to their level. Sync tints all three and the
knob, so the tints are cleared first, and `setSplitTrack(false)` keeps the track whole under a
knob that can be seen through. Sync's own track layer is drawn so faint that the unplayed part was
all but invisible. **A shader is drawn at the paint's own alpha**, so a translucent shape drawn just
before it with the same paint leaves the next one translucent too; the played fill and the knob
came out a muted grey until the paint was made opaque again in between.

**The spinners are three different things.** Pull to refresh is androidx's: its circle is the
one `ImageView` child of each `MonetSwipeRefreshLayout` (`swipeRefresh`,
`fragment_comments_swipe_refresh_layout`, `fragment_messages_str`), and Sync's `K()` colors it with
`setBackgroundColor`, which only reaches androidx's own oval, so a disc of ours stays once worn.
The arc is drawn at 8.75dp, 2.5dp wide, which is where the disc's groove goes. The viewer's
`ImageProgressBar` holds a Material spinner (`ipb_indeterminate`), a determinate ring
(`ipb_downloading`), and an icon, in a holder that can fill the screen, so the disc behind them is
drawn at its own size around whichever ring shows, never as the holder's background shape; that
first went out as a screen-sized ellipse. Material's `BaseProgressIndicator` keeps its class name
and renames its setters: `s(int[])` is the indicator's colors and `u(int)` the track's, which the
glass patch checks for at patch time.

**The video gesture overlay is dressed through `GlassMedia.gesturePane`**, a viewer pane frosted
where the phone can blur, only where `GlassConfig.styled()` and the viewer's glass are both on;
Stock keeps Sync's black box.

**Sync's floating button is `MonetFab`, painted in its one method that calls
`setBackgroundTintList`**: `gb.i.b()` for the fill, `v()` for the icon, `H()` for the ripple.
`gb.i.c` looks like the button's color in the theme preview and is not; only the preview and a
progress bar ask it. Glass repaints it at that method's return with `gb.i.F()`, the bar. Its icon is `gb.i.D()`, the bottom bar's own icon color (both of
`SyncBottomNavigationView.R()`'s states), set as the image's **tint**: the surface of extra actions
reads the tint, and a color filter left those icons in Sync's accent, reported as purple on a
beige theme. The feed's button is `PostsFab`, and **`main_fab_hide` on (autohide) leaves it
invisible on a feed too short to scroll**, which reads as the button being gone. The floating bar
rounds the button and gives its actions round ends only beside a bar; `FloatingBar.alone`, hooked
on the same `MonetFab` method, does it on screens with no bar (the inbox), once the button is laid
out. As the bar slides away the button follows it by the bar's own height, which took a lone
button off the screen but left a surface of actions standing above it cut off at the bottom edge;
`lineUpTheButton` adds the surface's height above the button in proportion to how far the bar has
gone, so the stack leaves and comes back whole.

**The button is matched to the bar by its size, color, and shadow.** Material's row of icons with
labels is about 60dp tall and Sync's button 48dp, so a matched pair meant growing the button.
`setCustomSize` was removed by R8, but Material's size method `FloatingActionButton.u(I)I` returns
the field `v` (the custom size) wherever it is not zero, so the floating bar writes `v` by
reflection and asks for a layout, and gives the original back when the bar is off. The surface of
extra actions builds its parts at the button's size, so its rebuild key carries the button's
height. *Joined* puts the button above the see-through shell: at its elevation or below it, the
shell is drawn over it and the disc and its icon come out faint, so a see-through joined button
is lifted with an outline drawn at zero opacity (`ROUND_UNSHADED`), which keeps it above and casts
nothing. Beside the bar, the button keeps the shell's shadow even when see-through, since the
shell keeps its own and the pair otherwise read as two materials. Joined, the actions are laid out in a row
inside the pill rather than in a column over the button, which stood up out of the bar as a second
shape (`FloatingBar.holdsTheActions`, asked by `ExtraFabActions.vertical`). The surface is rebuilt
after the bar first makes room, so `lineUpTheButton` places the bar again whenever the surface's
width changes; without that the bar's icons ran under the actions.

**A button beside the floating bar is kept shown, because it travels with the bar.** With
*Autohide FAB* on, Sync hides and shows its button by a scroll-direction rule of its own, apart
from the bar sliding in and out, so on a slow scroll up the bar came back with an empty space at
its end and the button grew into it a moment later. Beside the bar, `keepShown` holds it visible
at full size (and opaque where no surface of actions stands in for it), so the two leave and
arrive together. **Only with Autohide FAB on** (`main_fab_hide`, `Settings.mainFabAutohide`): with it off the
reader has asked for a button that never leaves, so the button is lined up with where the bar
rests (`bar.getY()` less its translation) rather than where it is drawn, and stays on the screen
while the bar slides away, beside the bar and joined to it alike. Making it travel with the bar
regardless broke that setting.

**The surface of extra actions is a copy of the button's own Material shape**, made with
whatever tint the button had when it was copied, so in Stock it kept Sync's button color beside a
bar of another color (Glass hid this by repainting the button first). The floating bar tints that
copy as well as a plain shape, and gives the button's and the actions' icons the bar's icon color
(`gb.i.D()`). **The floating rail is fitted to its buttons each frame** rather than left to wrap:
it is measured before the buttons of ours are settled, and a wrapping rail kept the height of
three and cut Settings off below them. **The button in the side bar is a stand-in, not Sync's button moved.** The feed's
`PostsFab` lives in the feed's coordinator, clipped well short of the rail, and its behaviors
place and hide it there; `RailButton` leaves it in place at alpha 0 taking no taps, adds a column
of parts to the rail (the rail is a `FrameLayout`), and pushes the rail's menu down with a top
margin: Material's rail only moves its menu down to clear the header, never up, so a larger
margin holds. `ExtraFabActions.over` returns early while `RailButton.holds` the button, or its
surface and its never-hidden rule fight the stand-in. Note the account's file is the one these
keys live in: a test helper writing the app-wide file changes nothing the app reads.

**The floating bar's size shortens Material's row of buttons, and the rest follows it.**
`FloatingBar.sized` sets the row's layout height to a share of the height Material first gave it,
never below an icon plus any label shown plus a little room (with labels on, a smaller row put them
over the icons), and gives the layout height back when the bar is off. **The row sits at the top of the bar's frame**, so a shortened row (and the shell, which
copies its gravity) rose away from the bottom of the screen; its gravity is set to the bottom while
it is shortened and given back after. The shell and the button
take their heights from the row. The actions' icons are drawn at the bar's own icon size, measured
off the row (`FloatingBar.iconFor`): they were 44% of their part, so they grew when the button grew
to the bar's height. `lineUpTheButton` also moves the surface of actions by as much as it moves the
button in the same frame: the surface is placed by a listener of its own, which can run first and
place it where the button was, a step behind while the bar slides in.

**The Glass colors page reuses Sync's own preview row, and its key is the class's name.**
`ThemePreviewPreference`'s constructor calls `w0` (setKey) with its own simple name, so an
`android:key` in the XML is replaced and `y("ThemePreviewPreference")` is how a page finds it.
`PanePreview.begin` runs at index 0 of `SingleThemePreferencePreview.b()` and says which style's
colors the mock screen is drawn in for that one call: Glass for a screen in a row marked with
`forGlass`, Stock for every other, so Theme management's preview shows Stock's colors while Glass
is chosen. `dress` clears it. A Glass row hides Sync's *Automatic* and *Manual selection* buttons,
which choose Sync's theme, keeps the *One pane* and *Two panes* pair, and calls `b()` on each
screen again, which is public. `GlassPreview` then lays the wash, the panes, and the floating bar
over Sync's coloring, and with two panes chosen glazes the rail, post, and comment the split adds. A color
picked on the page redraws the preview at once.

The style key, the colors, and Theme management's own keys all travel in a
backup: measured by backing up, changing all three, and restoring. The Style row stands in for
Theme management on the root and leads to it as *Stock*, which keeps its own keys untouched.

**Two panes add only two things a colour can be set for, and neither is a palette method.** In
dual pane every other part already takes one of the colours above: the rail takes `G`, its pill
`N`, the feed `Q` and `g`, the thread pane `g`, and the tabs at its foot `G`. The rail asks for
it in exactly one place, `SyncNavigationRailView`'s single `gb.i.F()` (the no-argument `G`), so
that answer is handed to `ThemeColours.rail`, which keeps it where no rail colour is chosen. The
line between the panes is a bare 2dp `View` in `activity_main_tablet.xml` with
`@drawable/shadow_vertical` (a fixed `#22212121` gradient), used nowhere else; the patch gives it
an id and colours it from the same hook, posted, putting the shadow back on *Auto*.

**The preview is two mock screens and a pair of Sync's own buttons, and both can be added to.**
`preference_theme_preview.xml` holds `ThemePreferencePreview`, a row of two
`SingleThemePreferencePreview`s (light, then dark; `a` is the dark flag, and its views are
ButterKnife-named: `toolbar`, `contentOne` to `contentThree`, `fab`, `bottomNav`), and Sync's
*Automatic* and *Manual selection* `MonetContentBackgroundButton`s, which show which is chosen
with `setSelected`. The patch copies that pair for *One pane* and *Two panes*, and `PanePreview`
redraws each mock screen at the end of its colouring method `b()`, which runs whenever the
preview is bound. Two panes stacks the pair, 210dp each, and adds a rail, a divider, and a
thread to each. **Split only once a mock screen spans its row:** the second of the two found the
row already stacked and was split at its old, half width, so one thread pane came out far
narrower than the other.

**The Sync Up screen leads to Theme management itself.** Its rows were copied onto a page of their
own at first, which left out the preview, *Share theme*, *Load theme*, and *Reset*.
`GatheredSettings.page` naming `MONET_ADVANCED` and the screen's file is the whole of it.

### Two panes are two weights, and the handle is laid over them

**Sync's tablet screen is `activity_main_tablet.xml`: an `InsetTabletLinearLayout` holding the
side bar and the feed in one `FrameLayout`, and `TabletSecondPaneFrameLayout` beside it, both
`match_parent` and weighted one.** So the split is always the middle, and with both children
asking for the whole width, weights work backwards; `PaneSplit` sets both widths to 0 before
giving its own weights. The second pane is `GONE` in single pane, and the first then takes
everything whatever its weight. Nothing of Sync's can take a drag at the seam, so the handle is a
view of ours added to the content frame the layout sits in, placed over the second pane's left
edge each frame. **The layout's constructor jumps straight to its return where *Advanced insets*
is off**, so the hook sits right after the superclass's constructor rather than before the
return, which is jumped over. The share is kept per orientation in the account's settings, so it
travels in a backup (measured: written, changed, restored with *Settings restored*).

**The side bar is widened by giving it a width and moving the feed's margin by as much**, and
its names are `TextView`s of ours added first in each `NavigationRailItemView`, so the pill they
draw when chosen sits behind Material's icon. Material's own pill is hidden (`INVISIBLE`, which
it never sets itself, so `VISIBLE` gives it back) and its color is read by drawing its drawable
into a bitmap: the copied drawable drew its pill offset from where its bounds said. The inbox
shares the feed's coordinator, and Sync hides the feed's button there, so the side bar's copy of
it is left out while `fragment_messages_str` is shown. Sync's thin line between the panes is a
bare `View` inside the feed's frame, not the first pane's own child. **Do not cancel the frame while a handle is
held**: the layout listener returns false when it changes a margin, which is right once and left
every move of a drag a frame behind, which read as the drag lagging. A drag also never holds the
edge at a snap point; it follows the finger on a spring and lights where it would land. **While the side bar's handle is held, the feed slides rather than being laid out again**
(`railDragFrom`): a new width reflows every post on the screen, and a drag laid out at each step
ran at a few frames a second; the feed takes its width when the handle is let go. **Start
an animation once per change of state, never once per move.** A real finger sends moves faster
than a `ViewPropertyAnimator` starts, so `animate()` called on every move restarted the fade
before its first frame and the highlight only appeared once the finger stopped. A script of
`input motionevent` with pauses in it cannot show this; a loop of moves with no pause can.

**Never take a view out of its parent from `onViewDetachedFromWindow`.** The parent is walking
its children to detach them as that is called, and a child taken out of the walk leaves a hole
it then calls into: `NullPointerException` in `ViewGroup.dispatchDetachedFromWindow`, from
`handleRelaunchActivity`, which took the app down on every fold. The handles are siblings of the
tablet screen in the content frame, so they are let go of there and taken off a message later.
Reproduce a fold with `wm size` while the app is open.

**A handle's menu opens from where its anchor is laid out, not where it is drawn.** Holding a
handle still opens Sync's pop-up menu (`gb.j.c`) with *Lock size* or *Unlock size*. The handle
runs the full height of the panes at y=0 and is moved by its translation, so a menu anchored on
it opened at the top of the screen, measured as the handle's `getY()` reading 0 with its dots at
1038. The menu is anchored on an empty view laid out around the finger instead, and is shown
only after that view's next layout: shown straight away, the view is still at 0,0. The menu
stays up after the finger lifts, so a second hold sent from a script only closes it.

### A comment's width is worked out from the screen, which is wrong on every tablet layout

**`CommentsHtmlTextView.J` sizes a comment's text as `t7.y0.b()` less the row's paddings, and
`y0.b()` is `Display.getWidth()`.** `HtmlTableView.h`, which a body holding a table goes through,
does the same. Everything built to that width follows it: a picture drawn where it sits, a
website preview card, and a giphy. That is right while the comments have the screen to
themselves and wrong in both of a tablet's other layouts, which is issue #72:

| Layout | What the rows really get, at 2560x1600 |
| --- | --- |
| Dual pane | the second pane, `TabletSecondPaneFrameLayout` (`id/second_pane`), 1280 |
| A thread opened on its own, landscape | 1708: `CommentsFragment.O3` pads the list by `y0.b() / 6` each side |
| Portrait, or a phone | the screen, so nothing changes |

So a picture at *same width* was built for 2560 less the paddings and cut off on the right, as
a flat edge where its rounded corners should be. `commentColumnPatch` answers the question with
the width of the list the row is in, **less the list's own padding**. A row is filled before it
is added to the list, so it cannot be found by walking up from the row. Instead each of the four
builders that make a thread's rows (`CommentHolder.W` and `X`, `CardSelftextHolder.I`, and
`pb.a.B`, each a static handed the list as a `ViewGroup`) notes the list before its `inflate`,
and the row after it. The note goes before the inflate because the `move-result-object`
overwrites the list's register with the row.

Measured at the reporter's 2560x1600 at 400dpi: `drawing text 1280 wide` in dual pane, `1708` in
the standalone thread, and nothing logged in portrait or on a phone, where the answer is the
screen's as before. Reproduce it with `wm size 2560x1600`, `wm density 400`, and `tablet_mode` in
the app-wide settings file.

**Two things in tablet mode look wrong while a sheet is up, and both are Sync's.** A light band
runs along the bottom of the whole screen, and a sliver shows to the right of a sheet in the
second pane. A control build carrying only `Spoof client` and `Enable Android debugging` draws
both identically. The band is the sheet's window keeping an opaque navigation bar, which Sync
gives it in tablet mode; the Expressive style clears it and lays the window out under the bar
(`ExpressiveSheets.underTheHandle`), and Material then pads the sheet's foot itself.

### A feed's own view, and what Sync's sheet did with it

**A feed's own view is `PerSubViewModeHelper` (`Lb8/c;`)**, a static map from the feed's name in
lower case to a view (0 List to 5 Slides), saved as one string under `per_sub_views_`
(`name###mode,...`) in the account's settings, so it travels in a backup. A feed with no entry
follows the default. `b(name)` answers a feed's view, `c(name)` whether it has its own,
`h(name, mode)` sets one and `f(name)` takes it away; all four are `public static`. The default is
`ui_mode_new`, read and written through `UiSingleton` (`com.laurencedawson.reddit_sync.singleton.c`:
`a().e()` and `a().n(mode)`), which keeps it in a static, so a change applies at once.

**Sync's *Change view* sheet (`Lt9/q;`) is not told which feed it was opened on**, and marks the
default as chosen (seven reads of `UiSingleton.e()` in `G4`). A pick posts `Lh7/q` on the bus,
and `VerticalPostsFragment.onUiModeChanged` re-modes the feed with `J3(mode)` and then makes the
pick the default with `UiSingleton.n`. So a pick on a feed with a view of its own changed the
default instead, and left the feed's own view untouched. `viewsPerFeedPatch` finds the feed by
walking the window's fragments for a `VerticalPostsFragment` whose `recyclerView` is shown, and
asks `B3()` for its name.

**Customize view opens one screen for all six views**, `POST_VIEW_OPTIONS`, and
`PreferenceWrapperFragment.B3(int)` picks which by reading the default; its `View type` chips
(`ViewChipGroundPreference`, `Q0` to mark, `P0` to tap) asked to make the tapped view the default.
Each view's settings keys are its own, apart from three shared by List, Compact, and Smaller
cards, so showing a view's screen that is not the default's edits it safely. Posting Sync's own
`Lh7/i0` on the bus (`j9.a.a().i(...)`) has the screen built again.

**A window behind keeps the view it had** until it comes back to the front, where
`BaseActivity.onResume` re-modes any feed without a view of its own whose view differs from the
default, and leaves feeds with their own alone; so a feed's own view changed from its page is
applied with `J3` straight away.

### Collapsing a comment ghosts because Sync animates it, and the animator is Sync's own

**`CommentsFragment.R()` and `->u0()` swap a custom `ItemAnimator` onto the comments recycler
immediately before a collapse and an expand**, each gated on
`SettingsSingleton.x().animateCommentCollapse` — *Animate comment collapse* in Sync's own
settings, which is on by default. The classes keep their names:
`com.laurencedawson.reddit_sync.ui.util.animation.recycler.comments.CommentsCollapseAnimator`
and `…CommentsExpandAnimator`, set through `RecyclerView.E1` (`setItemAnimator`). Where the
setting is off, `CommentsFragment.d()` is called instead. Sync even logs it:
`t7.k.b(4, "item-animator", "Setting CollapseAnimation")`.

**What that animator draws is a cross-fade, and it is what the report is about.** Read from a
reporter's own recording at 120fps, one frame at full size: two entirely different comment
stacks are drawn over each other at partial alpha, one fading out and one fading in, for about
0.2s on every collapse — both legible, neither in its final place. That is the transparency
looking wrong and the comments not moving properly, in one mechanism. Eight collapses in the
recording, every one the same, each 24 frames.

**Nothing in this bundle touches any of it.** A sweep over `extensions/` and `patches/src` finds
no `notifyItem*`, no `notifyDataSetChanged`, no `ItemAnimator`, no `setItemAnimator`, and no
read or write of `animate_comment_collapse` — the only mention of collapsing anywhere is a
sentence in a comment in `Superscripts.java`.

**The one-tap test is the setting, not a build.** Turning *Animate comment collapse* off
replaces the animator, so if the ghosting goes with it the mechanism is confirmed on the device
that has it. What is worth ruling out second is whether anything of ours changes a comment row's
height between the animator's first and last measure, which would make the same cross-fade more
visible rather than cause it: `Make room for a superscript` is the only candidate, so turning
*Show website previews* off is the second test.

**Do not try to film this on the emulator.** `screenrecord` managed 12 frames in 8 seconds at
full size and 57 in 8 seconds at `wm size 540x1200`, against the 24 frames the animation needs;
`screencap` is one frame per couple of seconds. Raising `animator_duration_scale` to 5 or 10
stretches the animation to a second or two, which is what makes a single `screencap` land inside
it — but `wm size` rebuilds the activity and scrolls the thread back to the top, so change the
size first and find the comment afterwards. Note also that **a long press is what collapses**:
a tap opens the comment's action bar, which reads as the collapse not working.

**And the two animators are not symmetrical, which is why uncollapsing looks different from
collapsing.** Both run for 180ms (`getDuration`), neither staggers, neither delays, and both are
`RecyclerView.ItemAnimator`s over `ObjectAnimator`:

| | `CommentsCollapseAnimator` | `CommentsExpandAnimator` |
| --- | --- | --- |
| `animateAdd` sets | `alpha = 0` on every added holder | `alpha = 0` on every added holder |
| add animator, rows **above** the change | `ALPHA -> 1`, `setStartDelay(180)` | `ALPHA -> 1` |
| add animator, rows **below** the change | `setAlpha(1)`, `setTranslationY(mRemovalHeight)`, then `TRANSLATION_Y -> 0` | the same `ALPHA -> 1`; **no translation at all** |
| remove animator | `ALPHA -> 0`, no movement | `TRANSLATION_Y -> +mAdditionsHeight`, **no alpha** |

So a collapse moves the rows that stay and fades the rows that go, from a starting translation
the animator sets itself. An expand never sets a starting translation: the revealed rows fade up
from nothing where they already are, and the old copies of the rows being pushed down slide
*away* from where they sit towards where the new copies already are. Read off a reporter's
recording:

- **The first frames of an expand show a comment sliced through the middle of a line**, drawn
  at its full height with the next comment hard against it and no gap, because the rows below
  have not travelled yet. It is a clip, not a fade, which is why it reads as a transform rather
  than as transparency.
- **The frames after it show the revealed rows visibly dimmer than their neighbours**, which is
  the `ALPHA -> 1` halfway through.

**Turning the setting off is `setItemAnimator(null)`.** `CommentsFragment.d()` logs
`item-animator / Setting no animation` and passes null, so with *Animate comment collapse* off
there is no animator at all and both directions snap. That is the whole of the remedy available
without standing in for one of Sync's animators, and a patch forcing it would take away
something some readers like — the two `iget-boolean` sites in `R` and `->u0` are where it would
go, answered the way `Lock an account with a PIN` answers Sync's own biometric setting.

**The ghosting is one mechanism in both directions, and Sync built the cure and switched it
off.** Read off the device rather than the bytecode, because the bytecode cannot settle it:
`wc.i.f(String, String)` is Sync's own debug log and R8 stripped its body to `return-void`, so
the animator base class's own counts are thrown away. It is a `public static` taking two strings
and holding one instruction, so standing in for it hands every line back for the price of one
`invoke-static` -- which is how all of the following was measured, and is worth repeating for
anything else inside Sync that logs through it.

What a gesture actually dispatches, measured on a four-deep chain:

| | removals | moves | additions |
| --- | --- | --- | --- |
| collapse | 3 (the subtree) | 7 (the rows below) | 2 (rows arriving at the bottom) |
| expand | 2 (rows leaving at the bottom) | 7 (the rows below) | 3 (the subtree) |

So the rows below come through as **moves**, which the base class handles correctly -- it
pre-translates each to where it came from and animates it to zero. The subtree is the add or the
remove, and both animators do the same thing to it: **fade it, in place, at its full height**.
`getStaggerAnimations()` answers false on both, so all three phases start in the same
millisecond. The subtree therefore sits there at full height fading while every row below it
slides straight through it at full opacity.

Caught mid-animation with `animator_duration_scale` at 25: on a collapse the three condemned
comments were drawn at ~35% in their original places with the two rows below drawn opaque on top
of them, text over text. On an expand the revealed block was drawn sliced horizontally through
the middle of a line, with the next comment hard against it and no gap -- the moving row's own
top edge, painting over it. That second one is exactly the frame a reporter's recording showed,
reproduced on a build carrying nothing but `Spoof client` and `Enable Android debugging`.

**So it is not an asymmetry between the two animators.** Reading the two `getAddAnimator`s side
by side suggests one sets a starting translation and the other does not, and that is true of the
code and beside the point: those branches are reached only by the handful of rows entering or
leaving at the screen edge, never by the rows being displaced. One cause, two appearances.

**Sequencing the three phases works, and it buys the cure with the gesture's speed.** The base
class reads `getStaggerAnimations()` in exactly two places, both in `runPendingAnimations`, and
both do nothing but add a start delay -- removals at 0, moves after one duration, additions
after two. Answering true therefore separates the three and changes nothing else, and that is
what shipped first. It takes a collapse from 180ms to a measured **411ms** and an expand to
**444ms**. It is kept here because it is the cheapest thing that works and because it says what
the overlap is: a symptom. The phases overlapping was never the fault.

**Translating the subtree reads as the real fix and is not: it relocates the ghost.** Moved up
by its own height over the same time, the folding block abuts the rows rising to meet it on
every frame -- and covers the parent comment above instead. Worked through on the four-deep
chain above: parent at y 0-100, subtree at 100-280, rows below starting at 280 and ending at
100. Untranslated, the subtree still occupies 100-280 halfway through while the rows below are
drawn at 190, so 190-280 holds two legible comments. Translated, it occupies 10-190 and the rows
below start at 190 -- and 10-100 is now drawn over the parent. The same ninety pixels of
double-drawn text, one row further up. Do not ship this one twice.

**What removes it is compressing the block into its own band.** Each row is drawn at
`top + offset * showing` and clipped to `height * showing`, so every row's top lands exactly on
its predecessor's clipped bottom and the last one's bottom lands at `top + blockHeight *
showing` -- which is where the base class has already put the rows below, since it translates
them by that same block height against that same curve. Nothing outside the block's own 180
pixels is ever touched.

**The packing needs no height read and no state kept.** The offsets come from the holders the
base class is still holding: `mPendingRemovals` on a collapse and `mPendingAdditions` on an
expand are each exactly the subtree, and `runPendingAnimations` clears each list only after
every animator in it has been built and starts none of them until all three sets are. So the
block's top is read eagerly inside `getRemoveAnimator`/`getAddAnimator`, out of the list the
method's own class was told the rows through -- which also means the field is named by an
instruction already in the class and the minified base class never has to be written down.
`RecyclerView.ViewHolder.itemView` survives the minifier, so the view is reached by name.

**The easing has to be handed in, not chosen.** The base sets an interpolator on the move
animators and on nothing else, so a compression left with `ObjectAnimator`'s default is at a
different place mid-flight from the rows it is supposed to meet and a little of the overlap
comes back. The patch reads the curve off the `new-instance` in front of the base's own
`setInterpolator` and passes it over, and the extension drives everything from
`getAnimatedFraction()`, which is the interpolated one.

**And the clip cannot be stranded on a recycled row**, which is the only thing here that would
matter -- a leftover clip is a comment that never draws again. It is applied solely from a
running animator's own update, and an animator that has started always ends or cancels; both
release it. Nothing applies a clip that is not also on the hook for removing it. That is what
makes this safe where reasoning about `onAnimatorFinished` does not: it restores alpha,
translationX and translationY and **nothing else**.

**Measured on a device in both directions, at `animator_duration_scale` 50.** Expanding, the
block grows from the top with the first reply clipped through the middle of a line, the second
packed hard against that clipped edge, and the next top-level comment hard against *that* --
three rows meeting exactly, no doubled text anywhere. Collapsing, the two condemned rows are a
thin faded band of their two author lines packed together, with the row below against its bottom
edge. Nine collapse-and-open cycles at normal speed left every row back at its original pixel
bounds to the pixel, with no crash and nothing logged.

**Note what must not be touched.** `EnterExitAnimator`, the feed's, extends the same base; it is
left alone, and the patch names the two comment animator classes outright rather than the base.

**The space the block folds into is not its own band, and `collapse_parent` is why.** Sync's
*Collapse parent comment* setting makes a collapse hide the tapped comment's own body as well as
its replies, and that body goes in a single frame: the base class's `animateChange` is
`public final`, and where the new holder is an `ob.b` it hands the row to `animateMove`, which
translates and never fades. So the rows below travel the subtree's height **plus** that body,
while a block compressed inside its own original band shrinks by only the first of those. The
rows below catch it up and pass through it, and a hole sits above it in the meantime.

**It is off by default and the reporter had it on, which is the whole of why this could not be
reproduced here at first.** The key is `collapse_parent` in the per-account settings file; write
it with `run-as`, force-stop and relaunch, and the hole appears exactly as in the report. Note
`run-as` cannot write to `/data/local/tmp`, so the rewrite goes through a temporary file in the
app's own directory.

**So the block is pinned to the nearest row below it rather than to its own top**, found in
`mPendingMoves`. With the block's bottom against a row travelling the full distance, its top
comes out at the folded comment's new bottom exactly as the fold ends, so the hole closes as the
block shrinks into it, and nothing has to know how tall the body was.

**`runPendingAnimations` throws the moved rows away halfway through itself, which is why
unfolding grew upwards.** It builds the removals, **clears `mPendingMoves`**, builds the moves,
clears that list too, and only then builds the additions -- so a collapse, which is built in the
first of those, finds the rows below where they lie, and an expand, which is built in the last,
finds an empty list. With nothing to pin to it fell back to its own band with its bottom edge
fixed, so the comments came out of the bottom of that edge and travelled *up* to where they
belonged: the exact opposite of what a reader expects, and reported as such on the build that
fixed the collapse. The rows are therefore taken down at index 0 of `runPendingAnimations`, as
two numbers each -- `getTop()` and `getTranslationY()` -- so nothing of a thread that has been
folded is held until the next one is. `animateMove` sets the pre-translation during the layout
pass rather than when its animator is built, so those numbers are already right when the pass
opens.

**Unfolding, the block may have no room for itself yet, and must take only what there is.** With
*Collapse parent comment* on, the body being revealed is drawn whole on the first frame while
the rows below are still on their way down, so for a moment the space between the two is shorter
than the block -- and a band sized by the fraction alone would reach up over the body. The band
is held at the block's own laid-out top and takes whatever is left beneath it, which is nothing
at all until the rows below have travelled past the body's height. Where that setting is off the
two agree exactly and the limit never binds, so the common case is untouched. Measured both ways
on a real thread at `animator_duration_scale` 100: the block clipped mid-line with the comment
below hard against the clipped edge on every frame, growing downwards, with the setting on and
off alike.

**Where the block is laid out cannot be trusted, and reading it is what put it over the rows
below.** Sync folds a thread with `notifyDataSetChanged`, so there is no pre-layout: the
recycler has nowhere to put the rows it is taking away and lays them wherever it likes.
Measured with a frame-by-frame harness over the whole list -- a block laid out at `1566..2404`
while the rows below it came from `2091`, **313px** apart, so the block was drawn across them and
the rows sliding up went straight through it. That is the cross-fade the original report was
about, reappearing in the one case the block's own position is wrong.

So nothing is read off the block but its rows' **heights and order**. Everything else comes from
the row the block has to meet: the first one below the fold, found by its travel rather than by
where anything is laid out, since the rows above a fold do not move at all. The block's bottom is
that row's drawn top on every frame, and each of its rows sits at its own offset within the band
-- which is the same arithmetic as before, with the anchor's position standing in for the block's
own.

**The first row below a fold is not always one that moved.** Where the rows below arrive from off
the screen they are *additions*, and Sync starts each one exactly the removed block's height below
where it belongs and brings it up on the same curve -- so one of those is the row to meet, with
the block's own height for its travel. Without that the fold fell back to its own laid-out band,
which is the one thing here that cannot be trusted: measured as four arriving rows drawn across
the block for the first frames of a collapse.

**The first frame is drawn before any animator runs.** An animator does not get its first update
until a frame or two after the pass is built, and the layout it is correcting is drawn in the
meantime -- measured as three frames of a 51px overlap before anything of ours had been applied.
The block is therefore placed as the animator is *built*, at a fraction of zero, as well as on
every update.

**What the harness is, since it is worth writing again.** An `OnPreDrawListener` on the comments
recycler that prints every child on every frame -- its laid-out bounds, translation, alpha,
visibility, clip and the first words it says -- and then flags every pair whose drawn bands
overlap. It is about eighty lines, it costs one build, and it turned "some comments overlap and
it looks weird" into `OVERLAP #8 and #14 by 123px` beside the two rows' numbers in one run. Two
sweeps of thirty folds afterwards, with the setting on and off, read **0 overlaps in 517 frames**
except for passes carrying no fold of ours at all.

**Take the row below's position once and work it out from your own fraction. Never read it
live.** Update listeners run in the order their animators were started -- removals before moves
-- so a live read is always one frame stale. Measured on the emulator with a diagnostic: this
row's own fraction had reached 0.31 while the row below still read its resting position, and the
block's bottom edge held at 1494 instead of following. That is a few pixels on a healthy device
and a whole comment on a machine dropping frames, which is exactly what a reader reports. The
travel is a constant, so `anchorTop + anchorTravel * (1 - fraction)` is both lag-free and exact:
measured across a fold, the block's drawn bottom equalled the computed edge on every frame while
the live reading trailed it by one frame's worth of movement.

**There is only a row below when the block's bottom is on the screen, and what it falls back to
must hold the block's *top*.** A subtree running past the bottom of the viewport has nothing laid
out beneath it, so `mPendingMoves` holds nothing below the block and there is nothing there to be
drawn over either -- but holding its *bottom* edge still, which is what the pinned case does
through its anchor, then walks the comments down the screen as they fade, away from the comment
they belong to. That shipped, and was reported as collapsing being wrong on long threads only
while short ones were perfect: a short thread always has a row below, so the fallback is never
reached. The top is held instead, in both directions, which is the same arithmetic the pinned
case produces whenever the rows below travel exactly the block's height.

**Forcing that path on the emulator takes a short viewport.** Every subtree in a portrait 2400px
screen had a row laid out below it, across a dozen folds; rotating to landscape produced
`pinned=false moved=-1` on the fourth try. `wm size 1080x1000` is not the way -- input stops
landing on the rows after it, so a long press does nothing at all and reads exactly like a
collapse that failed.

**The row below a fold keeps the room above it.** The block is pinned to the row below, and that
row may be the first of the next thread, which stands a thread's gap below the block. Folding the
block to that row's own top squeezed it by the gap on the first frame, so the replies dropped by
it (18px, measured) before folding at all, which a reader saw as the parent and its first reply
moving apart. A collapse now ends at the row's final top less the gap it had (`settle`); opening
already kept it. Tracking the band below the parent frame to frame, recorded at
`animator_duration_scale` 20, is what flags it: a downward step during a collapse.

**And the tapped comment's body still goes in one frame.** `animateChange` is `final` on a base
class the feed's own `EnterExitAnimator` shares, so fading it would mean rewriting a method two
animators run. What the pinning buys is that the hole it leaves is swallowed by the fold rather
than sitting open, which is the part a reader sees.

**That one frame is what is left to report, and it is worst where the body is a picture.** With
*Show media in a comment where it sits* on, a comment whose body is a gif is as tall as the
screen, so collapsing it opens a screen-high gap in a single frame before anything else has
moved -- which reads as the thread jumping about even though the fold itself is smooth. Measured
off a reporter's 15fps recording by tracking one line of the folding block: `1040, 1035, 1008,
944, 830, 695, 586` over seven frames, an ordinary ease with no step in it, while the gap was
fully open from the first frame. Nothing of ours is capable of it either: at fraction 0 the
compression is the identity -- the clip is the row's whole height and the translation is zero --
so the gap on the first frame is drawn before this patch has done anything at all. Turning
*Collapse parent comment* off removes it outright, and that is also the control: with it off
there is no gap at any point of the fold.

**The gap is not drawn by anything -- it is slack in the travel, and the fold closes it by
moving.** The rows below a fold are pre-translated to where they came from and animated back to
zero, so they travel the whole distance the layout moved them: the block's own height **plus**
the body that went in the layout pass. There are therefore `span + body` pixels of room for
`span` pixels of comment. Taking that difference out of every moved row's starting translation
was tried first, and it does close the gap -- at the price of the thread jumping the body's
height in a single frame before anything animates, which is what a reader reported as the
children snapping up before the fold began. It was taken out again. What closes the gap without
a jump is pinning the block's bottom to the row below and letting its **top** interpolate: the
block then stands exactly where it was drawn on the first frame and arrives at the folded
comment's new bottom on the last, so the space the body left is filled by the children moving
into it rather than by everything else lurching upwards. Measured on a 468px subtree whose
parent's body was 177px: the block's top ran 475 to 298 while its bottom ran 943 to 298, with
nothing drawn over anything at any frame.

**The row below the fold is told by how far it travels, never by where it sits.** Everything
below a fold is carried the block's whole height and the spacing the subtree takes with it;
everything above it is carried the tapped comment's own body, or nothing at all. Ranking the
moved rows by position and taking the topmost therefore picked the **tapped comment itself** --
126 pixels of body standing in for a 645 pixel fold -- and the block was drawn from -149 to 319
on a 2400px screen, which is a subtree that leaves the top of the screen the instant it is
touched. All three of the reports that followed v1.17.0-dev.8pre are that one mistake: the
children snapping away before the animation, the comment appearing to lose its bounds, and the
fold happening on the far side of the separator. A candidate is now a row going the fold's way
by at least the block's own height, and the nearest of those is the one to meet.

**Each end of a fold is read from the layout that can be trusted for it.** The recycler lays a
disappearing row out where it was last drawn and an arriving row out where it is going -- so a
collapse knows exactly where it begins and an unfold knows exactly where it must end, and the
other end of each comes from the row below. Reading both ends off the anchor is what left an
unfold ending on the row below's top rather than on its own, a divider's 21 pixels short, and
`release()` then snapped it the rest of the way as the animator finished: reported as the
children jumping back up at the very end with a phantom divider that disappears. Reading both
ends off the block is the other failure, since a block laid out somewhere unhelpful is then
drawn there.

**A collapse whose rows below are *arriving* cannot be settled when it is built.** Sync gives an
arriving row its starting translation in `getAddAnimator`, which the base class builds after the
removals -- so at the moment our half runs every one of them is still at nought and the fold
reads as having nothing below it. Measured on a thread whose replies had been recycled: the
block was drawn across the comment rising to meet it by 67px for the whole fold. They are
therefore looked for once more on the first frame, live, where what Sync did to them can be seen
-- a row still carrying most of the block's height is one coming from below it -- and the fold
re-settles then. In practice that first frame is at a fraction of 0.0, so nothing is drawn in
the wrong place first.

**Unfolding, the block takes only the room there is.** The body comes back whole in one frame
while the rows below have the whole duration to move down, so a block given its proportional
share would be drawn across the body for the first third of the fold -- measured at 82px. Its
height is therefore the lesser of its share and the distance to the row below.

**Sync's own two halves send their rows the wrong distance, and that is the last of the
overlaps.** An arriving row is started at `mRemovalHeight` and a departing one is sent to
`mAdditionsHeight` -- the block's own height, where everything below a fold travels the block
**and** the tapped comment's body. Those rows are therefore drawn the body's height out of step
with the rows beside them for the whole fold: two comments over one another, measured at 92 to
162 pixels in the middle of the screen on a thread whose parent carried a code block, and it
predates this patch rather than being its doing. Each of the two methods reads that height once,
through a single `int-to-float`, so the answer is corrected in the register it lands in --
`asFarAsTheRest` hands back the longest travel this pass is moving anything, or Sync's own figure
where there is nothing longer, so a fold with no body taken away is untouched by construction.

**And the travel is the whole of the test for which side of a fold a row is on.** Asking where
the block is laid out as well reads as a safety check and is a liability: measured with the block
laid out at 1887 while it was being drawn at 1128 -- the body's height away, the recycler having
put the disappearing rows after the staying ones -- every row below it then looked as though it
were above, and the fold pinned itself to a *View more* row three comments down and was drawn
across the comment rising to meet it by 156 pixels. Nothing above a fold travels the block's own
height, so the travel alone says it.

**Unfolding, the body is let out rather than animated, and that is a different thing.** The
attempt below is about claiming the *change* the recycler dispatches, which cannot be done. What
can be done costs nothing: the body is already in the view, so the comment the fold belongs to is
clipped back to the height it had while it was folded and let out again on the fold's own curve.
It is the mirror of the gap a collapse leaves -- there the body is gone from the view and there
is nothing to draw -- and until it was answered a comment whose body is a picture was drawn whole
from the first frame with the comment below it drawn straight across the middle of it, for the
whole fold. Reported as the picture appearing behind the comment underneath, measured on a
comment body of 162 pixels and again on one of several hundred.

Three things make it safe. The row is found by shape -- the nearest row laid out immediately
above the block, within 48 pixels of it -- and nothing happens at all where no such row is laid
out. Only the **topmost** row of the block is given it to do, so it happens once however many
rows are folding. And only the clip is ever written: the comment may be being moved by the base
class at the same time, so touching its translation would be to put it somewhere of our own
choosing. The block comes up with it, by its own laid-out top less whatever of the body is still
held back, or the three would move as two and leave a band of empty list between them --
measured at exactly the body's height, half way through a fold.

**Animating the body itself is not possible, and this was built far enough to prove it.** The plan was the obvious one: answer `canReuseUpdatedViewHolder` false for the two comment
animators so the recycler keeps the old view, claim the change in `animateChange`, clip the
taller of the two views from one height to the other on the base's own curve, and dispatch
`dispatchChangeFinished` for both holders. It was written, applied and run on a device, and the
device said no twice over:

- **`canReuseUpdatedViewHolder` is never asked.** A log on the patched method printed nothing at
  all across a collapse, while `animateChange` went on arriving with `same=true`. Sync collapses
  with `notifyDataSetChanged` on an adapter with stable ids, and in that state RecyclerView sends
  every row that stayed through `animateChange(holder, holder, ...)` and never consults the reuse
  question. The removals, moves and additions the fold works from still appear, because the
  stable ids let it match what left and what arrived.
- **So there is no old view.** The one holder has already been rebound to the collapsed content
  by the time anything is asked to animate it -- `same=true oldH=452 newH=452` -- and
  `SimpleItemAnimator` hands on four coordinates that say nothing about either height. There is
  nothing left to fold.

Two things from that attempt are worth keeping. **A change must never be finished inside
`animateChange`**: calling `dispatchChangeFinished` there ran before the recycler had taken
charge of the old view, so the removal reached nothing and the body stayed on the screen for
good, which is exactly the failure this is most afraid of. Anything claiming a change has to
finish it from `runPendingAnimations` or later. And **claiming a change means claiming every one
that animator sees**, since Sync's own `animateChange` answers by calling `animateMove`, which
dispatches a *move* as finished where the recycler is waiting to hear about a *change*.

**What closes the gap is a picture of the list taken before the rebind, drawn only in the
gap.** `CommentsFragment.R()`, which swaps the collapse animator in, runs before Sync rebinds the
tapped row, so `CollapseSnapshot` draws the comments list into a bitmap there. For the length of
one fold (three times Sync's 180ms, scaled by the animator scale, plus a little) a pre-draw
listener works out the vertical gaps between the rows as they are drawn (each row's top,
translation, and clip bounds) and the list's overlay draws the picture clipped to each gap, moved
by however far the row below the gap has moved since the picture was taken. So what is drawn just
above a row is always what used to be just above it: the body rising under its comment as the
rows come up, and at the end the gutter that is really there, so the overlay can go at its
timeout without anything changing. **Do not let it stop at a size**: the first version drew the
picture standing still and only in gaps wider than 12dp, and the gray gutter between two cards
then appeared in a single frame as the gap shrank past the cut-off, which a reader saw as a snap.
A row the picture never saw (rebound to another view) gets nothing drawn above it. No class every list shares is touched. Measured
at `animator_duration_scale` 10 on AutoModerator's tall body with *Collapse parent comment* on:
the body stayed drawn and was closed over, where it had been blank.
