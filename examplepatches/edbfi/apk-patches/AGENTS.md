# Agent instructions

edbfi patches has two editions, one for Morphe and one for Reseam. They share the catalog, app pages, behaviour
and release version. Each edition implements its own matching, hooks and extensions and builds its own bundle.
The rules from [edbfi-ci](https://github.com/edbfi/edbfi-ci) apply here. `CLAUDE.md` is a symlink to this file.

## Layout

Keep an ecosystem's Gradle wrapper, build, scripts, tests and `recipes.just` module together under
`ecosystems/`. The root justfile loads both modules. Paths in each ecosystem section are relative to that
ecosystem unless marked as repository paths. Commands run from the repository root use repository paths.

```text
catalog/              One TOML file per app
behaviour/            Shared Java and its tests, grouped by where it runs, then by domain and area
ecosystems/morphe/    Morphe patches and app extensions
ecosystems/reseam/    Reseam workspace, app patches, extensions and Android framework tests
docs/                 Generated app pages and the install guides in install/
scripts/catalog/      Catalog validation, bundle parity and page generation
scripts/release/      Feed tests
scripts/dev/          Project skill updater, REA launcher and test-keystore tools
keys/                 Public signing keys
assets/               README artwork
.github/              CI, release workflows and issue forms
justfile              Shared recipes and aliases for the two ecosystem modules
patches-bundle.json   Morphe Manager feed on main
```

Keep `.github`, `.agents`, `.rea`, `.claude` and `.codex` at the root where their tools expect them. edbfi-ci
requires the VirusTotal script at `scripts/release-virustotal.sh`.

Run `just` commands from the repository root and `./gradlew` from the ecosystem directory.
Use `just hooks-install` to install the Git hooks. `just check` runs the prek hooks, the release feed
fixture and both bundle checks. `just build` builds both bundles. Coordinate use of the shared machine so only
one build, patch run or test-device boot runs at a time.

## Catalog

1. Add the patch to `catalog/<app>.toml`. Use the app's lowercase directory name, such as `syncforreddit`. Give the
   patch an `id`, an `area` (`ads`, `api`, `media`, `links`, `layout` or `features`), a name, description, default
   and the editions that include it. Record app compatibility per edition, the manifest id for Reseam and each
   option's key per edition. Use `[[patch.difference]]` only when an edition differs on a patch or option field.
   Remove the difference when the editions agree. See the schema in `scripts/catalog/catalog.py`.
2. Put shared logic and its tests in `behaviour/`. Implement the matching, edits and app integration in each
   supported edition.
3. When a patch's name, description, default, supported versions or options change, update the catalog and run
   `python3 scripts/catalog/render.py` in the same commit as the patch change. Update the README patch counts as
   needed. Each bundle check runs `scripts/catalog/parity.py` with Python 3.11 or later against the built bundle
   and its README column. Only user-visible patches count.
4. Run the affected editions' checks and the relevant cases under Test device.

## Behaviour

- Each leaf in `behaviour/{app,patch}/<domain>/<area>/` contains pure Java in
  `src/main/java/app/edbfi/behaviour/<domain>/<area>/` with JUnit 4 tests under `src/test/java/`. When extracting
  existing logic, move its tests unchanged and remove each edition's copy in the same PR.
- Work with strings, bytes, JSON and parsed XML using `java.*`, `org.json` and `org.w3c.dom` nodes the app has
  already parsed. Tests may parse XML with `javax.xml.parsers`. Keep Android and app types, stubs, hooks, Kotlin
  and `@Export` out of shared behaviour. Code in `app/` must work on Android API 21, rif's minSdk. Code in
  `patch/` runs in the patcher and may use Java 17 APIs. Patches call it directly.
- Both toolchains run the leaf tests. Add a patch-time leaf's main sources to Morphe's patches module and each
  Reseam patch module that uses it. Add its test sources to the Morphe module (JUnit vintage engine) and one of the
  consuming Reseam modules. The app-time wiring is described under each edition.

## Patches

Give each named patch a unique name within its app, in the imperative (“Remove ads”), and a third-person description
(“Removes ads.”). Declare compatibility with the app, package and supported versions. Match on stable strings,
types, access flags and opcodes. If only an obfuscated name is available, explain the match in a comment.
Resolve every target uniquely and validate every edit before changing the app. Keep shared hooks inert until a
feature enables them. Expose patches and keep patch helpers internal.

## Morphe (`ecosystems/morphe/`)

Paths here are relative to the Morphe tree. Use the pinned Morphe Patcher API.

- Use `patch(...)` with `execute {}` in `patches/src/main/kotlin/app/edbfi/patches/<app>/<area>/<feature>/`.
  Group features by area (`ads`, `api`, `layout`, `misc`). Put `Fingerprint` objects in `Fingerprints.kt`
  beside `<Feature>Patch.kt`. Put an app's shared fingerprints and
  `Compatibility` in its package. Pass that compatibility to `compatibleWith`, with tested versions in `targets`.
  Put cross-app patch helpers in the sibling `shared/` package.
- Use `matchSingle()` or check the result count of `matchAll()` or `matchAllOrNull()`. Throw `PatchException` on
  missing or ambiguous matches. Never take the default first match. Fingerprint `accessFlags` match exactly.
  For a subset use `hasFlags` from `shared/Matching.kt` in `custom`. Collect the changes as `Edit`s
  (`shared/Edit.kt`), check counts, then apply.
- Other bundles share the class loader. Put patch resources in `patches/src/main/resources/edbfi/<app>/<feature>/`.
  Set the extension plugin's `extension { name }` to `extensions/edbfi/<app>.mpe`. `PatchMetadataTest` checks bundle
  paths, patch descriptions, compatibility and unique names.
- Add an app extension with the first patch that needs it. Put substantial injected logic in `extensions/<app>/`,
  package `app.edbfi.extension.<app>`, and call it from smali. Keep app stubs in its `stub/` subproject as
  compile-only dependencies. Share `extensions/proguard-rules.pro` and the root build's Android library plugin
  declaration. Exclude kotlin-stdlib from the extension runtime classpath.
- The settings plugin treats projects under `extensions/` as app extensions. Add each app behaviour leaf's main
  and test Java directories directly to the consuming extension's source sets. Lint checks the app's minSdk.
  Smali must call extension classes so R8 can follow their references into shared behaviour.
- Set `ANDROID_HOME` to the Android SDK. Set `githubPackagesUsername` and `githubPackagesPassword` in
  `~/.gradle/gradle.properties` with a classic PAT limited to `read:packages`. The Gradle daemon uses JDK 25 as
  pinned in `gradle/gradle-daemon-jvm.properties`. If Gradle cannot find it, set `org.gradle.java.installations.paths`
  to the JDK. Keep patch class files at Java 17 or older for Morphe Manager.
- Bump `morphe-patcher` in `gradle/libs.versions.toml` by hand to a version shipped by both the latest released
  Manager and desktop. Manager warns if the bundle's `Patcher-Version` is newer. The `recipes.just` module’s
  `morphe_cli_version` pins the desktop jar for local patching and release signature verification.
- `just morphe-check` lints, tests and builds. `CatalogExportTest` writes `patches/build/catalog/morphe.json` and
  Gradle's `catalogParity` checks it against the repository catalog and the Morphe column. Morphe stores
  selections by patch name and options by key. `just morphe-build` writes the unsigned
  `patches/build/libs/patches-<version>.mpp`. `just morphe-patch <apk>` applies it with the pinned CLI into
  the current checkout's `tmp/out/`, signed with the shared `tmp/test-signing.p12` from the main checkout.

## Reseam (`ecosystems/reseam/`)

Paths here are relative to the Reseam tree. Pin the `app.reseam.workspace` plugin and CLI together (currently 1.4.0).
A PR touching this tree first brings every pin to the latest stable release. Update `settings.gradle.kts`,
the CLI version and checksums in `recipes.just`, `scripts/reseam-release.sh`, the repository's
`docs/install/reseam.md`, the arm64 example and the
[pinned SDK guide](https://github.com/Reseam/reseam/tree/v1.4.0/docs).

- Set `JAVA_HOME` to a native JDK 17 for Gradle. On arm64 Linux the CLI runs under QEMU with an x64 JVM in the main
  checkout's `tmp/inputs/temurin-17-x64`. Override the JVM with `RESEAM_X64_JAVA_HOME` or supply a compatible
  executable with `RESEAM_BIN`. For direct calls to the pinned CLI on arm64 from the repository root, run:

  ```sh
  export RESEAM_X64_BIN="$(just _reseam-cli)"
  export RESEAM_X64_JAVA_HOME="${RESEAM_X64_BIN%/reseam-1.4.0/reseam}/temurin-17-x64"
  reseam() { "$PWD/ecosystems/reseam/scripts/reseam-arm64.sh" "$@"; }
  reseam --version
  ```

- Define patches in `apps/<app>/patch/` using public top-level `val`s and `patch { execute { … } }`. Keep English
  strings in the module's `src/main/strings/values/strings.xml`. Use unnamed patches for dependencies. The published
  Kotlin package and property form the manifest id, `app.edbfi.patches.<app>.<area>.<id>.<property>`. Keep both stable.
- Pin the package and supported version in `compatibleWith`. Use SDK targets, points and typed code blocks where
  they express the edit. Put in-app code in `apps/<app>/extensions/<name>/`, call it through generated bindings,
  and keep its JVM regression tests in `src/test/`.
- Compile each app behaviour leaf once in `shared/behaviour-<domain>-<area>/`. Add it once per consuming app's
  patch module through `reseamExtensions`. Extensions take it `compileOnly` and wrap it with `@Export`.
- `just reseam-check` builds, runs JVM tests, checks the signed bundle and index with a temporary key, and rejects an
  unrelated publisher key. It checks parity with the repository catalog and Reseam preview column using the
  repository's `scripts/catalog/parity.py` and Python 3.11 or later. CI runs it on PRs and on main, and the release
  gates on it. `just reseam-build` writes `build/reseam/unsigned/edbfi-patches.reseam`.
  `just reseam-patch <apk>` applies the local bundle with temporary EC APK signing, then re-signs the APK with
  the shared test certificate using `apksigner` from Build Tools in `ANDROID_HOME`.

## Docs

Keep user guidance in the README and install guides, app-specific content in the catalog, and short explanations
beside the code. Keep reports, plans and notes out of the repository. Put evidence in the PR body. When a fact
changes, update or remove every statement of it in place. Keep history in Git.

- The README lists each app and package. Its **Morphe** and **Reseam preview** columns link to the app page with
  the number of patches, or show `—` for an empty edition. Keep shared update instructions and short install links
  here. Manager and CLI instructions belong in `docs/install/<ecosystem>.md`.
- The renderer owns all of `docs/<app>.md`. Edit the catalog and regenerate. A prek hook detects stale pages.
  Shared content goes first: versions, patch names, descriptions and On/Off defaults († for differences), option
  guidance and known issues (bold symptom, then cause). Explain the purpose of options in the guidance. Defaults
  are specified in patch metadata. Each edition's own option text, differences, notes and known issues go in its
  collapsed section. Remove fixed issues.
- Use `Compatible version` for Reseam until every listed version has runtime evidence. Keep the product name
  “edbfi patches” and the repository name “apk-patches”. Morphe's NOTICE allows “for use with Morphe” as
  secondary wording and forbids “Morphe” in a project, bundle or product name.

## Local files

Keep APKs, bundles, keystores and app code out of Git. Under the main checkout's ignored `tmp/`, use:

- `inputs/<name>-<version>/` for downloads, one version per directory. Use the app's package directory name for
  patched apps and the repository name for other projects, such as `morphe-desktop`.
- `decompiled/<app>-<version>/` for app code, `repos/` for other projects' clones and `tools/<purpose>/` for scripts.
- `evidence/<feature>/` for observations, `releases/<version>/` for release assets and notes, and `archive/` for
  finished work.

Both patch recipes write to the current checkout's `tmp/out/`. Fetch an APK yourself with `agent-browser`, which
runs cloakbrowser for Cloudflare's check, from APKMirror, APKPure or a similar site.

## Project skills

Run `just skills-install` with Bun in each new checkout or worktree. It restores `morphe-device-test`
and `reverse-engineer-anything` from `skills-lock.json`. Git ignores the skill folders under `.agents/skills/`
and their Claude Code links. A frozen restore leaves old skills in place. If you restored the retired
`revanced-device-test`, remove its generated folder under `.agents/skills/` and its link under
`.claude/skills/` after checking for local edits.

To preview a Morphe skill update, run `just skills-update --check` (0 unchanged, 1 available, 2 error).
Run `just skills-update` in a terminal to review the diff and confirm. Check both app checklists against
the pages in `docs/` before committing `skills-lock.json`. REA upgrades stay with the runtime.
The prek hook checks pins and ignore rules offline. Pull and run `just skills-install` elsewhere.
Save local skill edits first because a frozen install can replace them.

## Test device

The device and signing rules below apply to both editions.

- `just device` starts Android 15 in Docker with a two-CPU limit using
  [Redroid](https://github.com/remote-android/redroid-doc) (no VM or KVM) and connects adb on loopback.
  Use `ANDROID_SERIAL=127.0.0.1:5600`. Agents share it and take turns.
  `just device-reset` deletes it and its data, the owner's login included: run it only when the owner asks.
- Use `morphe-device-test` only for the Morphe bundle. Its examples use an older layout. Here the project
  is in `ecosystems/morphe/`, the install guide is `docs/install/morphe.md` and each app guide lives
  at `docs/<app>.md`.
- Both patch recipes call `just test-keystore` to create or reuse the main checkout’s `tmp/test-signing.p12`.
  When migrating from `tmp/test-signing.keystore` (BKS), it imports the key, compares certificate SHA-256 digests
  and keeps the original BKS file.
  The PKCS#12 alias is `edbfi-test`, with store and entry password `edbfi-local-test`.
  Verify the update's APK signing certificate against that of the installed APK before updating with `adb install -r`.
- The host kernel needs binderfs and PSI; where PSI is off by default, boot with `psi=1`. On arm64 Linux, use a
  native `adb` on `PATH`, not the SDK's x86_64 one.
- It renders in software, and playing a video crashes its SurfaceFlinger
  ([redroid-doc#920](https://github.com/remote-android/redroid-doc/issues/920)): turn autoplay off and check
  videos through downloaded files and logs.
- Reddit's login page rejects Redroid's WebView (Chromium 128), so on arm64 `just device` installs a pinned
  Chromium WebView over it, re-signed with AOSP's public test key; the first run needs `ANDROID_HOME` for
  `apksigner`.
- Agents never type account credentials. The owner logs in through scrcpy; the agent then keeps the login by
  updating with `adb install -r` and keeping the same Spoof client options. Never uninstall or clear data on the
  owner's installation. Run fresh-install and clear-data checks on a separate Android user or test device with clean
  guest data. On a shared device, verify the guest user ID with `adb shell pm list users`, then clear only that
  user's app data with `adb shell pm clear --user <guest-id> <package>`.

Run the relevant checks on a device in both editions. Use the edition's Manager for Manager checks. Use a
guest installation for the cases below except where the owner checks logged-in behaviour.

### Patch checks

- **Sync's Gfycat previews.** Use a proxy. Load a listing holding a lowercase Gfycat link post without a Reddit
  preview, a mixed-case one and one with a Reddit preview, first with a build without the patch and then updated over
  it with `adb install -r`, and again after clearing the app's data; open each post. Put Gfycat links, the Gfycat
  homepage and a look-alike host such as `notgfycat.com` in a proxy-injected comment and self post. Check that the
  posts show as plain links or with Reddit's preview, that the Gfycat and look-alike links get no preview while other
  links keep theirs, and that nothing asks thumbs.gfycat.com, a post's Gfycat link or Sync's image server, whose
  requests show only in logcat.
- **Disable ads.** Check both apps through a proxy. Check that the feed, in list and cards, has
  no ad row; that there is no banner (Sync's in the feed and a thread, rif's under the feed with a theme that puts it
  at the bottom); that an album has no ad slot and Sync's drawer and account picker no **Remove ads**; that no consent
  form shows; and through logs and the proxy that no ad SDK starts and no ad host is asked. Check that rif's **Revoke
  data consent for ads** is gone from Security & privacy and Settings Search, and shows in a build without the patch,
  and that Sync's **Purchases** lists "Ads removed".
- **Keep typed text in view.** Check the four layouts with an instrumented inflate in rif's process: no padding, the
  margin in its place, and the last of many typed lines whole after moving the caret. Every box needs a login, so the
  owner then types a reply longer than the space above the keyboard in rif's reply, comment edit, self-post edit, new
  message (with its markdown bar shown and hidden) and, where the account moderates, new modmail and modmail reply
  boxes, then cancels, and checks that the typed line stays whole and nothing crashes.
- **Fix YouTube player.** With autoplay off and rif's YouTube player set to WebView, open a `watch`, an
  `m.youtube.com`, a `youtu.be` and a `shorts` link in rif, and check through logs that the player page loads with the
  app's origin and no error 0 toast shows.
- **Enable golden platinum.** Use a proxy. On a build without it, turn on Synccit with a made-up username and key and
  new post notifications, then ads off; update over it with `adb install -r`, then check a fresh install. Check that
  no Synccit, new post notifications or Upgrade to Pro row, menu item or drawer badge shows, nor a Settings Search
  result for them while others show; that Cards, native albums, the tablet layout, moderator tools and themes work
  with **Show ads** off; that **Show ads** switches only feed, banner and album ads, and Disable ads wins; and through
  the proxy that nothing asks api.synccit.com, rifnotifier.talklittle.com or redditthemes.com. Then run the
  rif Settings Search check on each edition's APK.
- **rif Settings Search.** After changing the search or the rows Enable golden platinum hides, run rif's own
  search over its settings screens and check the hidden rows are left out. Install SDK Platform 36 and
  Build Tools 36.0.0 under `ANDROID_HOME`, patch rif 5.6.22 with each edition’s built bundle in turn, set
  `ANDROID_SERIAL` and run `bash ecosystems/reseam/tests/android-framework/run.sh <patched rif APK>` from
  the repository root.
- **Enable Sync Ultra.** Use a proxy on a fresh install and updated over a build
  without the patch that holds a tag and a paint. Open every settings screen, Ultra, Backup and Settings Search; check
  the Settings entry summary and that no **Get Sync Ultra** shows in the drawer, account picker or Ultra. Check that
  Ultra describes local tags and paints without the cloud shortcut, terms or renewal text, that Backup shows no cloud
  row, and that Search finds no cloud backup, Restore or purchase row and still finds others, such as **Backup now**
  and **Website previews**, which open. Save a local backup, change a harmless setting, restore the backup and check
  the saved value after a cold start. Paint a user and add, edit and remove a tag, checking the author after a cold
  start each time; **Force refresh** does nothing where shown, **Clear all** keeps entries and shows “TODO”, and the
  tag menu hides **Import local**. Restore comment shows on no comment. Open an AMP link and a Rickroll link and check
  each dialog. Nothing asks Firebase Functions or `*.syncforreddit.com`, except Developer options' stock
  `ap.syncforreddit.com/stats.json`.
- **Sync's website previews, `OpenGraph` or `PublicAddress`.** Use a fresh install and a proxy that
  can inject comments. Show a comment link to a page with a public `og:image`, inline and in Link
  options, and one to a page with only `twitter:image`; check retry after an image fails. Turn **Website previews** in
  Sync Ultra off and on, and check Settings Search opens it. Check with DNS over HTTPS on and off; with a proxy
  configured, that previews stay blank and the link actions work; and that a link to a private or loopback address or
  a `.local` name is never asked. Tenor previews, Imgur album thumbnails and YouTube previews still show, and nothing
  asks `ap.syncforreddit.com/image`.
- **Sync's Translate or `MlKitMessages`.** Use a proxy on a fresh install.
  Translate a German comment and text post (r/de): without Google Play services, a message names it and **Translate
  from** opens; choosing German downloads its model and adds the English text below the original, ending in plain
  "Translated by Google". Check **Translate all**'s closing message, and turn it off and on with **Action visibility →
  Translate**. Delay another language's model through the proxy, then rotate, and in another run close the sheet: the
  translation is saved and nothing crashes. With Play services, check automatic detection and that Translate all says
  "Translation complete". Nothing asks `*.syncforreddit.com` or Firebase Functions.
- **Sync's Extract text or `MlKitMessages`.** Use a proxy. On a loaded image, check the message naming why without
  Play services, or with them the text, selection and **Copy text**. Fail the image through the proxy with the sheet
  open: it closes with "Error extracting text". Open Extract text twice on the same image, and rotate after the image
  loads: the second sheet answers. Delay the image, and a failure, past closing the sheet and past rotating it: no
  late message, no crash, and a recreated sheet shows its own answer.

### Shared behaviour checks

- **`AppToken`.** Load rif's front page logged out on a fresh install.
- **`OAuthRedirect` or `AppTokenClient`.** In both apps, check through a proxy that a fresh install loads the front
  page with one token POST to www.reddit.com/api/v1/access_token carrying Basic of the client ID option and the
  User-Agent option, and that rif updated with another client ID gets a new token. Open Login, check the authorize
  URL's host, `client_id` and `redirect_uri`, and type nothing. Navigate the login WebView to the redirect URI with a
  forged state and an `error=`, and with a malformed answer: the login stays open with no message. With a forged state
  and a `code=`, the app shows its own login error. The owner then logs in and forces a token refresh, and checks its
  Basic header and host through the proxy.
- **`PostPage`.** Open a multi-image gallery in both apps, and check rif's inline video loads its stream (through
  logs; playback crashes Redroid).
- **`GalleryRepair`.** Open a gallery with failed images (post 1xnx8tw) and one with a lost image (1xwzq2o) in both
  apps.
- **`ImgurLinks` or `ImgurAlbums`.** Open a titled album link, a gallery link to a single image, an `m.imgur.com`
  link, a `/t/<tag>/<id>` link and one with trailing junk such as `#0` in both apps, and check rif's album thumbnail
  in a listing and Sync's comment preview of a titled album.
- **`RedgifsTokens`, `RedgifsApi`, `RedgifsGifs`, `RedgifsRequests` or `RedgifsAutoplay`.** Open a mixed-case Redgifs
  watch link in both apps and check through logs and a proxy that it resolves to an MP4 from Redgifs' API with a
  temporary token; save it in rif, peek and download it in Sync, and check Enhanced autoplay resolves its video.
- **`TenorLinks` or `TenorThumbnails`.** Show a comment's Tenor view link, locale view link, share link, `.gif` link,
  `http://` link and `media.tenor.com` link in Sync, and check through a proxy that only tenor.com/oembed, one HEAD
  for a share link, and Tenor's media hosts are asked, never a GIF's page or ap.syncforreddit.com; that a failed
  preview scrolled back within 5 minutes fetches nothing; and that previews load with DNS over HTTPS on and off.
- **`ShareLinks`.** Open an `/r/…/s/` link from a comment and from another app (`adb shell am start -a
  android.intent.action.VIEW -d <link>`), an `np.` or `m.` link, an `old.` link and a `/u/…/s/` link in both apps, and
  check through a proxy that each is requested once, from www.reddit.com, and opens its post; that one opened offline
  shows a failure toast, after which rif opens the link in its browser; and that rif left mid-resolve opens the post
  on return.
- **`MoreComments`.** Expand a nested, a sibling and a top-level "more" row in a large thread in both apps; the owner
  checks it logged in. Check through a proxy that only `/comments/<post>/_/<id>.json` pages are requested and no
  `morechildren`, and that a failure leaves the row to tap again.
- **`MarkdownLinks`.** Open in rif comments 19tf547ol90jn (post 1y987vo), pe1lml4 (1wubcvf) and 19tkbbtna2n7n
  (1ybqr7m), and a proxy-injected comment, self post and sidebar holding `[label](r/x)` and `[label](u/x)` as Reddit
  renders them, an escaped `\[label\](https://…)` link and a code span; check each label shows as one link that opens
  its target, and the code stays literal.
- **`MediaLinks`.** Tap in a proxy-injected comment `reddit.com/media?url=` links to i.redd.it and preview.redd.it and
  one to another host in rif, and check the first two open rif's image viewer and the third stays as it is.
- **`OtherDiscussions`.** Open Other discussions of a link post from its discussion actions and from the "Edit
  current" sheet's chip in Sync, and check through a proxy that each sends one `oauth.reddit.com/search.json?q=url:`
  request with the token and no `submit.json?url=`, lists the link's posts under its stock title, and pages.
- **`Mpd`.** With autoplay off and without opening the player, share in Sync through a post's Share → Image a current
  v.redd.it video, the 2020 video fdbh95823fa51 (post hpte63) and the silent 6acynbtucoj11 (post 9c5lzd), and download
  another current one from Swipe mode's download button. Check through a proxy that each requests from v.redd.it its
  `DASHPlaylist.mpd`, then a `CMAF_<height>` and a `CMAF_AUDIO_*` file, a `DASH_<height>` and an `audio` file, or only
  its video, and with `ffprobe` on the saved MP4 that it has a video track, and an audio track where the post has one.

## rea

- `.mcp.json`, `.codex/config.toml` and `opencode.json` start `scripts/dev/rea.sh`, which runs rea from the main
  checkout's ignored `.rea/install/`, shared by every worktree. `just setup-rea` checks the archive pins
  and restores the project skills before installing the current checkout's pin (`.rea/package.json`) there.
  It fetches the JADX bridge, compares the skill with the installed package and checks Ghidra and JADX.
- Machine tools: Homebrew `openjdk` (or `openjdk@25`), Ghidra 12.x starting at 12.2, `apktool`, and native `adb`.
  `scripts/dev/rea.sh` prefers Homebrew Ghidra and accepts an official release extracted under `~/.local/opt` through
  `GHIDRA_INSTALL_DIR`; on arm64, build its decompiler with `support/gradle/gradlew buildNatives`.
- On arm64 Linux, x86_64 Android tools such as aapt2 run through `qemu-user-binfmt` with `libc6-amd64-cross`.
- To bump rea, change `.rea/package.json`, run `npm install --package-lock-only --prefix .rea`, then use the
  published tarball from the refreshed npm lock to update the skill. The Git tag lacks release metadata.

  ```sh
  archive=$(jq -r '.packages["node_modules/rea-agents"].resolved' .rea/package-lock.json)
  DO_NOT_TRACK=1 SKILLS_DOWNLOAD_MAX_BYTES=51000000 SKILLS_EXTRACT_MAX_BYTES=210000000 \
    SKILLS_EXTRACT_MAX_FILES=11500 bunx --bun skills@1.10.1 add "$archive" -s reverse-engineer-anything -a codex claude-code -y
  just setup-rea
  ```

  Check the package license against `.rea/reverse-engineer-anything.LICENSE`. Commit any notice update,
  `.rea/package.json`, `.rea/package-lock.json` and `skills-lock.json` together.

## Commits and releases

- Use Conventional Commits with a DCO sign-off (`git commit -s`) through a PR. Scope a change to one app's patches
  with its ecosystem and app, `<ecosystem>-<app>` (e.g. `fix(morphe-syncforreddit)`), a change to a whole tree with
  `morphe` or `reseam`, and the rest by area (`behaviour`, `catalog`, `ci`, `rea`, `docs`). New source files
  carry `SPDX-License-Identifier: AGPL-3.0-or-later`. Other patch repositories are reference only.
  Never copy their source.
- Both bundles share one SemVer version. Determine the bump from all commits since the last tag. A breaking change
  takes a major bump (minor on `0.y.z`), a `feat` takes a minor bump and a `fix` or `perf` takes a patch bump.
  Use `!` for changes requiring user action, including a removed or renamed patch or option, or a dropped app version.
  Publish from main tagged `vX.Y.Z`. Never move, delete or reuse a tag. Fix a bad release with a new one.
- Both signing jobs use the same Ed25519 publisher key. CI must pass on the tagged commit before either signs.
  Morphe signs the unsigned bundle digest and puts its Ed25519 signature in the zip comment.
  The release verifies the assembled bundle against `keys/morphe-signing.pub` with Morphe's verifier and attests the
  signed bundle. Manager and the CLI verify downloaded bundles and pin the source key. The release publishes the
  bundle with the detached GPG signature `patches-<version>.mpp.asc`, which it checks against the public key in
  `keys/release-signing.asc`. The release scans the Morphe bundle with VirusTotal and includes the result in its
  notes.
- After publishing the assets, the workflow uses a deploy key to update `patches-bundle.json` at the root of main
  with the tag-specific Morphe bundle download URL and the public key. Never edit it by hand. During Morphe key
  rotation, this feed keeps the previous release's public key until a release publishes the new one.
- Until v1.0.0, releases also attach `.github/release/patches-bundle.json` as `patches-bundle.json` for existing
  ReVanced Manager users. The attachment is available at `releases/latest/download/patches-bundle.json` and points
  to the archived v0.4.0 bundle and its signature.
- For each Reseam release, check the authorized publisher public key in `keys/reseam-signing.pub` at the release
  tag. The release job verifies that `APK_PATCHES_PUBLISHER_KEY_B64` matches it before signing, verifies the signed
  bundle against that public key and attaches `edbfi-patches.reseam` and its source index `patches.json`.
  Manager reads the index at `releases/latest/download/patches.json`.
