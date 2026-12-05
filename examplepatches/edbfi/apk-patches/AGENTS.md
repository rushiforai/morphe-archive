# Agent instructions

Patches by edbfi for several Android apps. The independent Gradle builds in `revanced/`, `morphe/` and `reseam/`
produce `patches-<version>.rvp`, `patches-<version>.mpp` and `edbfi-patches.reseam`. Each has its own code, extensions
and tests. Morphe and Reseam share `catalog/`, which lists what each app's patches are and do, and the app pages made
from it; the release is shared too.
CI comes from [edbfi-ci](https://github.com/edbfi/edbfi-ci); its rules apply here. `CLAUDE.md` is a symlink to this
file.

## Layout

- Each bundle tree has its own Gradle wrapper and configuration. Paths in Patches and in each tree's section are
  relative to the tree.
- At the root are `catalog/<app>.toml`, `docs/<app>.md` made from it,
  `behaviour/` for code Morphe and Reseam both compile,
  `keys/release-signing.asc` for the ReVanced and Morphe GPG key, `scripts/` for the catalog, the release and REA,
  `justfile`, and `.github/`.
- ReVanced and Morphe each load their bundles into a shared class loader. A bundle file with a conflicting path can be
  read in place of ours. Both trees use `edbfi` in resource and extension paths, checked by `PatchMetadataTest`.

## Local files

- Never commit APKs, bundles, keystores or app code. Local files go in the main checkout's ignored `tmp/`:
  `inputs/<name>-<version>/` for downloads, one version per directory; `decompiled/<app>-<version>/`;
  `repos/` for other projects' clones; `tools/<purpose>/` for our scripts; `evidence/<feature>/`;
  `releases/<version>/` for release assets and notes; and `archive/` for finished work. `<app>` is as in its
  package dir; `<name>` is `<app>` for our apps and the project's repo name otherwise (`revanced-manager`).
  `just revanced-patch`, `just morphe-patch` and `just reseam-patch` write to the current checkout’s `tmp/out/`.
  Device-test skills write to `tmp/device-test/<run>/`.
- Fetch an APK yourself with `agent-browser`, which runs cloakbrowser for Cloudflare's check, from APKMirror,
  APKPure or a similar site.

## Patches

All trees follow the naming and matching rules. Use the Reseam section for its layout and API.

- The name says what the patch does ("Remove ads"); the description says it in third person ("Removes ads.").
  Every named patch has a description and a compatibility naming the app, its package and the versions it was tested
  on. `PatchMetadataTest` checks these and that names are unique per app.
- Match on stable facts: strings, types, access flags, opcodes. Use an obfuscated name only when nothing stable
  exists, and say so in a comment.
- In ReVanced and Morphe, put substantial injected logic in extension Java and call it from smali.
- Resolve and check every target before editing. In ReVanced and Morphe, throw `PatchException` for missing or
  ambiguous matches. ReVanced CLI can still write the APK after a failed patch, so validate before the first edit.
  Keep shared hooks inert until a feature enables them.
- Helpers are `internal`; only patches are public.
- In ReVanced and Morphe, a patch lives in `patches/src/main/kotlin/app/edbfi/patches/<app>/<area>/<feature>/`.
  `<app>` is a short lowercase name such as `syncforreddit`. Group features by area (`ads`, `api`, `layout`, `misc`).
  Put resources in `patches/src/main/resources/edbfi/<app>/<feature>/` and shared code in `patches/…/patches/shared/`.
- In ReVanced and Morphe, Java that runs inside an app goes in `extensions/<app>/`, package
  `app.edbfi.extension.<app>`, with compile-only stubs of the app's classes in its `stub/` subproject. Add it with
  the first patch that needs it, name its file with the plugin's `extension { name }` as each tree says, and keep
  kotlin-stdlib out of its runtime classpath. A tree's extension modules share its `extensions/proguard-rules.pro`
  and `build.gradle.kts`'s `android.library apply false`; building them needs an Android SDK (`ANDROID_HOME`).

## Commands

- On the shared machine, run one build, patch run or test-device boot at a time. Coordinate with other agents.
- `just check` runs the prek hooks and the three bundle checks. `just build` builds all three bundles. Each tree's
  section names its own recipes. Run `./gradlew` from the corresponding tree.
- ReVanced and Morphe read `githubPackagesUsername` and `githubPackagesPassword` from `~/.gradle/gradle.properties`.
  Use a classic PAT with only `read:packages`. Both run their Gradle daemon on JDK 25
  (`gradle/gradle-daemon-jvm.properties` in each tree); point `org.gradle.java.installations.paths` there at a JDK 25
  that Gradle doesn't find by itself, such as Homebrew's.

## Test device

- `just device` starts Android 15 in Docker with a two-CPU limit using
  [Redroid](https://github.com/remote-android/redroid-doc) (no VM or KVM) and connects adb on loopback.
  Use `ANDROID_SERIAL=127.0.0.1:5600`. Agents share it and take turns.
  `just device-reset` deletes it and its data, the owner's login included: run it only when the owner asks.
- Test a bundle on it with the device-test skill for its ecosystem: `revanced-device-test` or `morphe-device-test`.
  All three patch recipes call `just test-keystore` to create or reuse the main checkout’s `tmp/test-signing.p12`.
  On upgrade it imports the key from `tmp/test-signing.keystore` (BKS), compares certificates and keeps the original.
  The PKCS#12 alias is `edbfi-test`, with store and entry password `edbfi-local-test`. ReVanced CLI needs a BKS
  copy, which its recipe creates temporarily with the same credentials. For ReVanced Manager, source
  `scripts/test-signing.sh` in Bash and run `export_revanced_keystore "$(just test-keystore)" "$scratch/test.bks"`
  in a private scratch directory. Import the BKS with the same alias and password, then delete the copy.
  Verify the APK certificate against the installed copy before updating with `adb install -r`.
- The host kernel needs binderfs and PSI; where PSI is off by default, boot with `psi=1`. On arm64 Linux, use a
  native `adb` on `PATH`, not the SDK's x86_64 one.
- It renders in software, and playing a video crashes its SurfaceFlinger
  ([redroid-doc#920](https://github.com/remote-android/redroid-doc/issues/920)): turn autoplay off and check
  videos through downloaded files and logs.
- Reddit's login page rejects Redroid's WebView (Chromium 128), so on arm64 `just device` installs a pinned
  Chromium WebView over it, re-signed with AOSP's public test key; the first run needs `ANDROID_HOME` for
  `apksigner`.
- Agents never type account credentials. The owner logs in through scrcpy; the agent then keeps the login by
  updating with `adb install -r`, never uninstalling.
- After changing Sync's Gfycat previews, check each edition as a guest through a proxy. Load a listing holding a
  lowercase Gfycat link post without a Reddit preview, a mixed-case one and one with a Reddit preview, first with a
  build without the patch and then updated over it with `adb install -r`, and again after clearing the app's data;
  open each post. Put Gfycat links, the Gfycat homepage and a look-alike host such as `notgfycat.com` in a
  proxy-injected comment and self post. Check that the posts show as plain links or with Reddit's preview, that the
  Gfycat and look-alike links get no preview while other links keep theirs, and that nothing asks thumbs.gfycat.com,
  a post's Gfycat link or Sync's image server, whose requests show only in logcat.
- After changing Disable ads, check each app and edition as a guest through a proxy. Check that the feed, in list and
  cards, has no ad row; that there is no banner (Sync's in the feed and a thread, rif's under the feed with a theme
  that puts it at the bottom); that an album has no ad slot and Sync's drawer and account picker no **Remove ads**;
  that no consent form shows; and through logs and the proxy that no ad SDK starts and no ad host is asked. Check
  that rif's **Revoke data consent for ads** is gone from Security & privacy and Settings Search, and shows in a
  build without the patch, and that Sync's **Purchases** lists "Ads removed".
- After changing Keep typed text in view, check the four layouts in each edition with an instrumented inflate in
  rif's process: no padding, the margin in its place, and the last of many typed lines whole after moving the caret.
  Every box needs a login, so the owner then types a reply longer than the space above the keyboard in rif's reply,
  comment edit, self-post edit, new message (with its markdown bar shown and hidden) and, where the account moderates,
  new modmail and modmail reply boxes, then cancels, and checks that the typed line stays whole and nothing crashes.
- After changing Fix YouTube player, with autoplay off and rif's YouTube player set to WebView, open a `watch`, an
  `m.youtube.com`, a `youtu.be` and a `shorts` link as a guest in rif in each edition, and check through logs that the
  player page loads with the app's origin and no error 0 toast shows.
- After changing Enable golden platinum, check each edition as a guest through a proxy. On a build without it, turn on
  Synccit with a made-up username and key and new post notifications, then ads off; update over it with
  `adb install -r`, then check a fresh install. Check that no Synccit, new post notifications or Upgrade to Pro row,
  menu item or drawer badge shows, nor a Settings Search result for them while others show; that Cards, native albums,
  the tablet layout, moderator tools and themes work with **Show ads** off; that **Show ads** switches only feed,
  banner and album ads, and Disable ads wins; and through the proxy that nothing asks api.synccit.com,
  rifnotifier.talklittle.com or redditthemes.com. Then run the Settings Search check
  (`reseam/tests/android-framework/run.sh`, Reseam section) on each edition's APK.
- After changing Enable Sync Ultra, check each edition as a guest through a proxy, on a fresh install and updated over a
  build without the patch that holds a tag and a paint. Open every settings screen, Ultra, Backup and Settings Search;
  check the Settings entry summary and that no **Get Sync Ultra** shows in the drawer, account picker or Ultra. Check
  that Ultra describes local tags and paints without the cloud shortcut, terms or renewal text, that Backup shows no
  cloud row, and that Search finds no cloud backup, Restore or purchase row and still finds others, such as
  **Backup now** and **Website previews**, which open. Save a local backup, change a harmless setting, restore the
  backup and check the saved value after a cold start. Paint a user and add, edit and remove a tag, checking the author
  after a cold start each time; **Force refresh** does nothing where shown, **Clear all** keeps entries and shows
  “TODO”, and the tag menu hides **Import local**. Restore comment shows on no comment. Open an AMP link and a Rickroll
  link and check each dialog. Nothing asks Firebase Functions or `*.syncforreddit.com`, except Developer options' stock
  `ap.syncforreddit.com/stats.json`.
- After changing Sync's website previews, check each edition as a guest through a proxy that can inject comments, on
  a fresh install. Show a comment link to a page with a public `og:image`, inline and in Link options, and one to a
  page with only `twitter:image`; check retry after an image fails. Turn **Website previews** in Sync Ultra off and on,
  and check Settings Search opens it. Check with DNS over HTTPS on and off; with a proxy configured, that previews stay
  blank and the link actions work; and that a link to a private or loopback address or a `.local` name is never asked.
  Tenor previews, Imgur album thumbnails and YouTube previews still show, and nothing asks
  `ap.syncforreddit.com/image`.
- After changing Sync's Translate, check each edition as a guest through a proxy, on a fresh install. Translate a
  German comment and text post (r/de): without Google Play services, a message names it and **Translate from** opens;
  choosing German downloads its model and adds the English text below the original, ending in plain "Translated by
  Google". Check **Translate all**'s closing message, and turn it off and on with **Action visibility → Translate**.
  Delay another language's model through the proxy, then rotate, and in another run close the sheet: the translation
  is saved and nothing crashes. With Play services, check automatic detection and that Translate all says
  "Translation complete". Nothing asks `*.syncforreddit.com` or Firebase Functions.
- After changing Sync's Extract text, check each edition as a guest through a proxy. On a loaded image, check the
  message naming why without Play services, or with them the text, selection and **Copy text**. Fail the image through
  the proxy with the sheet open: it closes with "Error extracting text". Open Extract text twice on the same image,
  and rotate after the image loads: the second sheet answers. Delay the image, and a failure, past closing the sheet
  and past rotating it: no late message, no crash, and a recreated sheet shows its own answer.

## rea

- `.mcp.json`, `.codex/config.toml` and `opencode.json` start `scripts/rea.sh`, which runs rea from the main
  checkout's ignored `.rea/install/`, shared by every worktree. `just setup-rea` installs the current checkout's
  pin (`.rea/package.json`) there, fetches its JADX bridge, re-syncs `.agents/skills/reverse-engineer-anything`
  from the installed package, and checks Ghidra and JADX.
- Machine tools: Homebrew `openjdk@25`, Ghidra 12.2 or later, `apktool`, and `adb`. `scripts/rea.sh` prefers a
  Homebrew Ghidra installation and accepts an official release extracted under `~/.local/opt` through
  `GHIDRA_INSTALL_DIR`; on arm64, build its decompiler with `support/gradle/gradlew buildNatives`.
- On arm64 Linux, x86_64 Android tools such as aapt2 run through `qemu-user-binfmt` with `libc6-amd64-cross`.
- Bump rea by hand: change `.rea/package.json`, refresh the lock with
  `npm install --package-lock-only --prefix .rea`, run `just setup-rea`, and commit the skill changes with it.

## Docs

- Docs hold only what the code can't say: this file, `README.md` and `docs/` for users, and short comments next to
  the code they explain. No reports, plans or notes in the repo: evidence goes in the PR body.
- When a fact changes, fix or delete every other statement of it; never append history.
- `README.md` lists each app in Supported apps: its name, its package, and a column each for Morphe and Reseam that links
  the app's page, named by its number of patches, or holds `—` where the bundle has none. It also holds what all apps
  share, such as Install for each manager and CLI.
- Morphe and Reseam share one page per app, `docs/<app>.md` (`<app>` as in its package dir), which
  `python3 scripts/catalog/render.py` writes from `catalog/<app>.toml`; never edit it by hand. Its top holds what both
  editions share: versions, Patches (name, description and On/Off default, † where an edition differs), shared Options
  text (what options are for, not their defaults) and Known issues (bold symptom, then cause; deleted once fixed).
  Each edition's differences, own options text, notes and known issues go in its collapsed section.
  A prek hook fails on a stale page.
- Use `Compatible version` for Reseam until the build has runtime evidence for every listed version.
- Keep the product name "edbfi patches" (`apk-patches` for the repository). Morphe's NOTICE forbids "Morphe" in a
  project, bundle or product name; secondary wording such as "for use with Morphe" is fine.

## Catalog

- `catalog/<app>.toml` lists each patch once: `id` and `area` (`ads`, `api`, `media`, `links`, `layout`,
  `features`), name, description, default, the editions it is in, Reseam's manifest id, and options with each
  edition's key. Its values hold for every edition unless a `[[patch.difference]]` gives one edition another value for
  a field or an option's field. Declare a difference only where an edition really differs, and remove it once it
  doesn't. `scripts/catalog/catalog.py` documents the schema and checks it.
- Each edition's check compares its built bundle with the catalog and its README column with
  `scripts/catalog/parity.py`: Morphe matches patches by name, which Morphe Manager stores selections under, and
  Reseam by manifest id, which must be `app.edbfi.patches.<app>.<area>.<id>.<property>`. Only patches users see count.
  A change to a patch's name, description, default, versions or options changes the catalog in the same commit, and
  the page is rendered again.

## Behaviour

- `behaviour/<runs>/<domain>/<area>/` holds Java that Morphe and Reseam both compile: `app/` runs inside the patched
  app, `patch/` inside the patcher. It is pure logic on strings, bytes, JSON and parsed XML: only `java.*`, `org.json`
  and `org.w3c.dom` nodes the app has already parsed (tests may parse with `javax.xml.parsers`), no `android.*`, app
  stubs, hooks, `@Export` or Kotlin. `app/` uses only APIs Android API 21 (rif's minSdk) has; `patch/` may use Java
  17's APIs, which both patchers run on. Each leaf has `src/{main,test}/java/app/edbfi/behaviour/<domain>/<area>/`,
  with JUnit 4 tests.
- Morphe adds an `app/` leaf's `src/main/java` and `src/test/java` as source folders of each app extension that uses
  it: its settings plugin makes every project under `extensions/` an app extension, so a leaf is no module there. Lint
  then checks the leaf against that app's minSdk. Smali calls extension classes, never `app.edbfi.behaviour.*`, which
  R8 keeps only when extension code reaches it.
- Reseam compiles each `app/` leaf once, in `reseam/shared/behaviour-<domain>-<area>/`, which each app's patch module
  adds to `reseamExtensions`. Extensions take it `compileOnly` and wrap it with `@Export`.
- `morphe/patches` and each Reseam app patch module whose patches call a `patch/` leaf add its `src/main/java` as a
  source folder. `morphe/patches` and one of those Reseam modules also add its `src/test/java`, so both checks run its
  JUnit 4 tests (Morphe's through the vintage engine). Patches call it directly, without an extension or `@Export`.
- Move logic into `behaviour/` with its tests unchanged, and delete each edition's own copy in the same PR. ReVanced's
  frozen copy stays until ReVanced is deleted.
- After changing `AppToken`, load rif's front page logged out on a fresh install of each edition. After changing
  `OAuthRedirect` or `AppTokenClient`, as a guest in each app and edition, check through a proxy that a fresh install
  loads the front page with one token POST to www.reddit.com/api/v1/access_token carrying Basic of the client ID option
  and the User-Agent option, and that rif updated with another client ID gets a new token. Open Login, check the
  authorize URL's host, `client_id` and `redirect_uri`, and type nothing. Navigate the login WebView to the redirect URI
  with a forged state and an `error=`, and with a malformed answer: the login stays open with no message. With a forged
  state and a `code=`, the app shows its own login error. The owner then logs in and forces a token refresh, and checks
  its Basic header and host through the proxy.
  After changing `PostPage`, open a multi-image gallery as a guest in each app and edition, and check rif's inline
  video loads its stream (through logs; playback crashes Redroid). After changing `GalleryRepair`, open a gallery with
  failed images (post 1xnx8tw) and one with a lost image (1xwzq2o) as a guest in each app and edition. After changing
  `ImgurLinks` or `ImgurAlbums`, open a titled album link, a gallery link to a single image, an `m.imgur.com` link, a
  `/t/<tag>/<id>` link and one with trailing junk such as `#0` as a guest in each app and edition, and check
  rif's album thumbnail in a listing and Sync's comment preview of a titled album. After changing `RedgifsTokens`,
  `RedgifsApi`, `RedgifsGifs`, `RedgifsRequests` or `RedgifsAutoplay`, open a mixed-case Redgifs watch link as a
  guest in each app and edition and check through logs and a proxy that it resolves to an MP4 from Redgifs' API with a
  temporary token; save it in rif, peek and download it in Sync, and check Enhanced autoplay resolves its video.
  After changing `TenorLinks` or `TenorThumbnails`, show a comment's Tenor view link, locale view link, share link,
  `.gif` link, `http://` link and `media.tenor.com` link as a guest in Sync in each edition, and check through a proxy
  that only tenor.com/oembed, one HEAD for a share link, and Tenor's media hosts are asked, never a GIF's page or
  ap.syncforreddit.com; that a failed preview scrolled back within 5 minutes fetches nothing; and that previews load
  with DNS over HTTPS on and off.
  After changing `ShareLinks`, open an `/r/…/s/` link from a comment and from another app (`adb shell am start -a
  android.intent.action.VIEW -d <link>`), an `np.` or `m.` link, an `old.` link and a `/u/…/s/` link as a guest in
  each app and edition, and check through a proxy that each is requested once, from www.reddit.com, and opens its
  post; that one opened offline shows a failure toast, after which rif opens the link in its browser; and that rif
  left mid-resolve opens the post on return.
  After changing `MoreComments`, expand a nested, a sibling and a top-level "more" row in a large thread as a guest in
  each app and edition; the owner checks it logged in. Check through a proxy that only `/comments/<post>/_/<id>.json`
  pages are requested and no `morechildren`, and that a failure leaves the row to tap again.
  After changing `MarkdownLinks`, open as a guest in rif in each edition comments 19tf547ol90jn (post 1y987vo),
  pe1lml4 (1wubcvf) and 19tkbbtna2n7n (1ybqr7m), and a proxy-injected comment, self post and sidebar holding
  `[label](r/x)` and `[label](u/x)` as Reddit renders them, an escaped `\[label\](https://…)` link and a code span;
  check each label shows as one link that opens its target, and the code stays literal. After changing `MediaLinks`,
  tap in a proxy-injected comment `reddit.com/media?url=` links to i.redd.it and preview.redd.it and one to another
  host in rif in each edition, and check the first two open rif's image viewer and the third stays as it is.
  After changing `OpenGraph` or `PublicAddress`, run Sync's website-previews check (Test device).
  After changing `MlKitMessages`, run Sync's Translate and Extract text checks (Test device).
  After changing `OtherDiscussions`, open Other discussions of a link post from its discussion actions and from the
  "Edit current" sheet's chip as a guest in Sync in each edition, and check through a proxy that each sends one
  `oauth.reddit.com/search.json?q=url:` request with the token and no `submit.json?url=`, lists the link's posts under
  its stock title, and pages.
  After changing `Mpd`, with autoplay off and without opening the player, share as a guest in Sync in each edition
  through a post's Share → Image a current v.redd.it video, the 2020 video fdbh95823fa51 (post hpte63) and the
  silent 6acynbtucoj11 (post 9c5lzd), and download another current one from Swipe mode's download button. Check
  through a proxy that each requests from v.redd.it its `DASHPlaylist.mpd`, then a `CMAF_<height>` and a
  `CMAF_AUDIO_*` file, a `DASH_<height>` and an `audio` file, or only its video, and with `ffprobe` on the saved MP4
  that it has a video track, and an audio track where the post has one.

## Commits and releases

- Conventional Commits with a DCO sign-off (`git commit -s`), through a PR. Scope a change to one app's patches with
  its ecosystem and app, `<ecosystem>-<app>` (`fix(morphe-syncforreddit): …`, `feat(revanced-rifisfun): …`), a change
  to a whole tree with `revanced`, `morphe` or `reseam`, and the rest by area (`behaviour`, `catalog`, `ci`, `rea`,
  `docs`).
- New source files carry `SPDX-License-Identifier: AGPL-3.0-or-later`. Other patch repos are reference only:
  nothing is copied from them.
- The bundles share one [SemVer](https://semver.org/) version. Publish a GitHub release from main tagged `vX.Y.Z`.
  The release workflow builds and signs the assets, attaches ReVanced's feed, and pushes Morphe's feed,
  `patches-bundle.json` at the root of main, with a deploy key. Never edit that file by hand. Never move, delete
  or reuse a tag. Fix a bad release with a new one.
- While releases include the frozen `.rvp`, the release workflow adds the ReVanced deprecation notice and migration
  link to the release notes and Manager feeds.
- Bump from all commits since the last tag, whichever tree they touch: breaking → major (minor while the version is
  `0.y.z`), `feat` → minor, `fix` or `perf` → patch. A release sets the same version on each bundle. A change is
  breaking when users must act on it: a removed or renamed patch or option, or a
  dropped app version. Mark it with `!`.

## ReVanced (`revanced/`)

This edition is deprecated. Keep its patches and dependencies frozen until the breaking release that removes it.

- ReVanced Patcher v22 API only: `bytecodePatch`/`resourcePatch` with `apply {}` and declarative method matchers,
  never `execute {}` or `fingerprint {}`. A feature's matchers go in `Matchers.kt` beside its `<Feature>Patch.kt`.
- Each patch's `compatibleWith` names the package and the versions it was tested on.
- An extension's file is `extensions/edbfi/<app>.rve`.
- `just revanced-check` lints, tests and builds the bundle; `just revanced-build` builds
  `revanced/patches/build/libs/patches-<version>.rvp`. `just revanced-patch <apk>` applies it with the pinned
  revanced-cli into `tmp/out/`, signed with the shared test key.

## Morphe (`morphe/`)

- Morphe Patcher API only, at the version `gradle/libs.versions.toml` pins: `patch(...)` with `execute {}`. A
  feature's `Fingerprint` objects go in `Fingerprints.kt` beside its `<Feature>Patch.kt`; code one app's fingerprints
  share goes in `<app>/`.
- Resolve every lookup to exactly one match: `matchSingle()`, or `matchAll()`/`matchAllOrNull()` and an explicit
  check of the count. Never take the default first match.
- A fingerprint's `accessFlags` must equal the method's flags exactly. Where only some flags matter, check them with
  `shared/Matching.kt`'s `hasFlags` in `custom`.
- Look up and check everything before the first change: collect the changes as `Edit`s (`shared/Edit.kt`), check
  their counts, and apply them last.
- Each patch's `compatibleWith` takes the app's `Compatibility`, defined once per app in `<app>/`, whose `targets` are
  the versions it was tested on.
- Class files are Java 17 or older: Morphe Manager runs patches on Java 17.
- An extension's file is `extensions/edbfi/<app>.mpe`.
- Pin `morphe-patcher` (`gradle/libs.versions.toml`) only to a version the latest released Morphe Manager and Morphe
  desktop both ship, and bump it by hand: Manager warns on a bundle whose `Patcher-Version` is newer than its own.
  The justfile's `morphe_cli_version` pins the Morphe desktop jar that `just morphe-patch` and the release's signature
  check use.
- Its README column is Morphe. `CatalogExportTest` writes the bundle's patches to
  `patches/build/catalog/morphe.json`, and the `catalogParity` task, part of `./gradlew check`, compares them with
  `catalog/`. It needs Python 3.11 or later as `python3`.
- `just morphe-check` lints, tests and builds the bundle; `just morphe-build` builds
  `morphe/patches/build/libs/patches-<version>.mpp`, unsigned. `just morphe-patch <apk>` applies it with the pinned
  Morphe CLI into `tmp/out/`, signed with the shared `tmp/test-signing.p12`.
- The release writes an Ed25519 signature into the `.mpp`'s zip comment. Morphe Manager and the Morphe CLI check it
  when they download the bundle and pin the key; its public half is `morphe-signing.pub`.

## Reseam (`reseam/`)

- Pin the `app.reseam.workspace` plugin and the CLI together at Reseam's latest stable release, now `1.4.0`. A PR
  that changes `reseam/` moves every pin to it first: `reseam/settings.gradle.kts`, the justfile's version and
  checksums, `scripts/reseam-release.sh`, the README, and this section's guide link and arm64 snippet. The workspace
  uses JDK 17. See the [pinned SDK guide](https://github.com/Reseam/reseam/tree/v1.4.0/docs).
- Point `JAVA_HOME` at a native JDK 17. On arm64 Linux the CLI runs under QEMU and loads an x64 JVM from
  `tmp/inputs/temurin-17-x64` in the main checkout. Set `RESEAM_X64_JAVA_HOME` to change that path or
  `RESEAM_BIN` to use a compatible CLI executable instead of the platform default.
  For direct CLI commands on arm64 from the repo root, run:

  ```sh
  export RESEAM_X64_BIN="$(just _reseam-cli)"
  export RESEAM_X64_JAVA_HOME="${RESEAM_X64_BIN%/reseam-1.4.0/reseam}/temurin-17-x64"
  reseam() { "$PWD/scripts/reseam-arm64.sh" "$@"; }
  reseam --version
  ```
- App patches live in `apps/<app>/patch/`. Export public top-level `val`s using `patch { execute { … } }`, with English
  user-visible strings in `src/main/strings/values/strings.xml`. Keep published Kotlin package and property names
  stable because they form patch IDs. Use unnamed patches for dependencies and keep other helpers internal.
- Pin each app's package and supported version in `compatibleWith`. Resolve required targets uniquely before
  editing. Use SDK targets, points and typed code blocks where they express the edit. Put in-app code in
  `apps/<app>/extensions/<name>/` and call it through generated bindings when needed.
- Its README column is Reseam preview. `just reseam-check` runs the workspace’s JVM tests and checks the compiled
  bundle against `catalog/` with `scripts/catalog/parity.py` and Python 3.11 or later. CI runs it on every pull
  request and on `main`, and the release gates on it.
  Put JVM regression tests in the extension’s `src/test/`. `just reseam-build` writes
  `reseam/build/reseam/unsigned/edbfi-patches.reseam`. `just reseam-patch <apk>` uses temporary EC signing for the
  CLI output, then re-signs it with the shared test certificate using `apksigner` from Build Tools in `ANDROID_HOME`.
- Run the on-demand Redroid check after changing rif’s Settings Search or the rows Enable golden platinum hides. It runs
  rif’s own search over its settings screens and checks the hidden rows are left out. Install SDK Platform 36 and Build
  Tools 36.0.0 under `ANDROID_HOME`, patch rif 5.6.22 with either edition’s built bundle, set `ANDROID_SERIAL` and run
  `bash reseam/tests/android-framework/run.sh <patched rif APK>`.
- Reseam's release job signs the bundle with its own key and attaches `edbfi-patches.reseam` and the Reseam source
  index `patches.json` to the GitHub release. For each release, check the authorized publisher public key in
  `keys/reseam-signing.pub` at the release tag. Before signing, the job verifies that the repository Actions secret
  `RESEAM_SIGNING_KEY_B64` holds the matching signing key. Local checks use a temporary key.
