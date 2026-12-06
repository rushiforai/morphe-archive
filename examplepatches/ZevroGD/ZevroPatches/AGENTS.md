# Instructions for AI coding agents

Read this whole file and `CHANGELOG.md` before changing patch code, patch metadata, documentation or workflows.

## 1. What this repository is

Zevro Patches is a [Morphe](https://github.com/MorpheApp) patch bundle (Kotlin, built with Gradle) for three Android apps. It compiles to a single `.mpp` file that Morphe Manager loads from a source.

| App | Package | Supported version | Patches |
|---|---|---|---|
| Duolingo | `com.duolingo` | `6.98.4 (2463)` | 9 |
| Organic Maps | `app.organicmaps` | all versions with the supported map toolbar layout | 1 |
| Acode | `com.foxdebug.acode` | `1.13.5` (stable, Cordova-based only) | 1 |

Treat the counts as a snapshot. The truth is the patch sources and `patches-list.json`.

## 2. Hard rules

- Work on the branch the user asked for. Do not create pull requests unless asked.
- Do not claim a patch is compatible, built, tested or working unless that check was actually completed. "CI passed" and "I tested it on a device" are different statements; say which one you mean.
- Keep changes scoped to this repository and the request. Do not delete files you did not create (for example the unrelated images at the repository root).
- Secrets: a user may paste a GitHub token in chat. Use it only for this repository and the task at hand. Never write it to a file, a commit, a git remote URL or the changelog, never echo it in command output (mask it when piping `git push` output), and remind the user to revoke it afterwards.
- Pushing anything under `.github/workflows/` needs a token with the `workflow` permission. If GitHub rejects the push for that reason, stop and tell the user; do not look for a way around it.
- Bots commit to both branches (`chore: archive changelog …`, `chore: update Morphe source metadata …`). Always `git fetch` and rebase or branch from the current remote head before pushing.
- Do not merge `dev` into `main` wholesale (see section 4).

## 3. Repository layout

```
patches/src/main/kotlin/app/template/patches/
  duolingo/      DuolingoCommon.kt, Fingerprints.kt, *Patches.kt
  organicmaps/   OrganicMapsCommon.kt, OrganicMapsPatches.kt
  acode/         AcodeCommon.kt, AcodeStoragePatches.kt
patches/src/test/kotlin/.../duolingo/MppBundleLoaderTest.kt   loads the built .mpp and checks patch names
patches/build.gradle.kts, settings.gradle.kts                 bundle metadata, Morphe plugin app.morphe.patches
patches-list.json     patch catalog (must match the bundle; the release workflow sets its version)
patches-bundle.json   Morphe source metadata (written by release workflows, do not edit by hand)
CHANGELOG.md          user-visible changes, see section 5
.github/workflows/    validate.yml, publish-prerelease.yml, build.yml
plugin/               sample Gradle plugin project from `gradle init`; not part of the build (settings include only `:patches`), leave it alone
```

Each app has a `*Common.kt` that defines its `Compatibility` (display name, package, supported versions). The display name matters: Morphe matches changelog scopes against it (section 5).

## 4. Branches and channels

- `main` is the stable channel. Stable releases are started manually (section 6).
- `dev` is the pre-release channel. A workflow publishes betas from it automatically.
- Both branches currently contain the same patch sources. They have diverged in history (workflows, metadata, tests), so promote changes by copying files instead of merging `dev` into `main`. A merge would bring `dev`'s bundle metadata and workflow differences into `main`.

Promoting a patch from `dev` to `main`:

1. Copy the patch source file(s).
2. Add the patch name to the hardcoded `expectedPatchNames` set in `main`'s `MppBundleLoaderTest.kt` (`dev`'s copy is relaxed and does not need this).
3. Copy the patch's entry into `main`'s `patches-list.json`. Keep `main`'s `version` field; do not take `dev`'s.
4. Add an entry under `## Unreleased` in `main`'s `CHANGELOG.md` (section 5).
5. Push, then confirm "Validate Morphe Patch Bundle" succeeds on `main`.
6. Do not start the stable release unless the user asks.

## 5. Changelog rules

`CHANGELOG.md` is the source of truth for user-visible changes that have not been published yet.

Whenever you add, modify or remove a patch:

1. Update the `## Unreleased` section in the same change set.
2. Group entries under a `### App Name` heading.
3. Explain the user-visible behaviour change and its practical effect.
4. Use concise bullets in exactly this format: `- **App Name - Patch name:** What changed and what users will notice.`
5. Record removals and compatibility changes when they affect users.
6. Do not add entries for internal refactoring, documentation or CI changes.
7. Do not invent behaviour, compatibility or test results.
8. Preserve all existing unreleased entries. Combine duplicates only when they describe the same change.

Do not create release-version headings, move entries out of `Unreleased`, or clear the section. The release workflows do that.

**Why the bullet format matters.** Morphe Manager decides whether to show "new patches" for an installed app by reading the changelog. Per entry it reads only bullets that start with a bold scope (`**Scope:**`). A scope matches an app when it equals the app's compatibility name (`Acode`, `Duolingo`, `Organic Maps`) or starts with it followed by ` - `. `### App` headings are not used for matching. A bullet scoped by the patch name alone never matches, so no badge appears. The scope must be exactly the display name from the app's `Compatibility`.

Other changelog details:

- The marker comment under `## Unreleased` differs between branches (`main`: "Add user-visible changes here…", `dev`: "Add new user-visible changes here…"). On `dev` the same marker text also appears further down. When editing programmatically, anchor on the first `## Unreleased` section and do not assume the comment text.
- Do not rewrite archived release entries.

## 6. How releases and metadata work

**Pre-release (`dev`).** `publish-prerelease.yml` runs on pushes to `dev` (ignoring changes to `CHANGELOG.md`, `patches-bundle.json`, `patches-list.json`), on a schedule (`17 */12 * * *`, UTC) and on manual dispatch. It publishes only when `## Unreleased` has entries. The version is the latest stable version with the patch number plus one, suffixed `-dev.N` (for example `1.5.3-dev.1` after `v1.5.2`). After publishing, a bot archives the notes under `## [x.y.z-dev.N]`, clears `Unreleased`, and updates `patches-bundle.json` and `patches-list.json` on `dev`. A push that changes only the changelog does not trigger a build.

**Stable (`main`).** The "Build and Release Morphe Patches" workflow in `build.yml` is started manually from `main` with a required `version` input (a new stable version without a `v` prefix, for example `1.2.0`). It requires a non-empty `## Unreleased`, builds, verifies and tests the bundle, creates the GitHub release, archives the changelog under `## [x.y.z]`, and updates the metadata on `main`. Its last step copies the new `## [x.y.z]` entry into `dev`'s `CHANGELOG.md` (non-fatal, safe to repeat). If that step fails, add the entry to `dev` by hand under its `## Unreleased` section.

**Validation.** "Validate Morphe Patch Bundle" builds the bundle and runs `:patches:test` on pushes. After pushing, check that it succeeded before reporting success.

**How Morphe reads this source** (from reading Morphe Manager's code, not from running it):

- With **Pre-release patches** off, it reads `main`. With it on, it takes the higher of the `dev` and `main` metadata versions, but reads the changelog from `dev`.
- An app is offered an update when the source version is newer than the version it was patched with and a changelog entry newer than that version has a bullet scoped to the app (section 5). When the newest release is stable, `dev`'s changelog must contain that stable entry for the badge to work; the stable workflow's sync step does that.
- GitHub's raw host caches files for about 5 minutes, and Morphe caches changelogs for about 10 minutes. Allow for both before concluding that something failed.

## 7. Patch catalog and tests

- `patches-list.json` must list every patch in the bundle with the same name and description. The release workflows update only its `version`.
- `MppBundleLoaderTest` loads the built `.mpp` and asserts that the set of patch names matches an expected set and that every patch has a description. On `main` the set is hardcoded: update it whenever you add, rename or remove a patch.
- Patch names are user-visible and appear in saved patch selections in Morphe. Do not rename a patch unless the user asks.
- Every patch needs a description.

## 8. Building and testing

- Java 21. Gradle credentials for the Morphe GitHub Packages registry are required: put `gpr.user` and `gpr.key` in `~/.gradle/gradle.properties` (a GitHub username and a token that can read packages). CI supplies them from the workflow token.
- Build: `./gradlew -Pversion=0.0.0 :patches:buildAndroid --no-daemon --no-configuration-cache`
- Test: `./gradlew :patches:test --no-daemon --no-configuration-cache --stacktrace`
- If you cannot build locally (no registry access or credentials, or a restricted sandbox), say so, push, and rely on the CI result. Never report a build or test as passing without evidence.

## 9. Patch implementation notes

### Duolingo (`6.98.4`)

- Fingerprints in `Fingerprints.kt` match obfuscated method names (`a`, `b`, `c`, …) plus string constants, so they are fragile. Moving to another Duolingo version requires re-checking every fingerprint.
- "Remove video call path nodes (experimental)" is off by default. "Constant speed lesson progress" has options `fullBarMs` (default `5000`) and `maxStepMs` (default `0`, meaning no cap).
- "Instant lesson end buttons" hooks `k3b.<init>` (the `DelaySessionEndCtaConfig` constructor) and `hl3.u` (the 0 to 1 fade of one button). It only writes parameter registers in `k3b.<init>`, because that constructor has no locals; `hl3.u` has locals, so `v0` is free at entry. Pages on the shared button bar read the config's first flag (`shouldShowCtaAnimation`). The lesson summary builds its fade with `hl3.t`/`hl3.u` during setup and plays it after its stat cards, so `hl3.u` makes the button visible up front. Pages that do their own Continue logic elsewhere (roleplay and video call end pages) are not covered.

### Organic Maps

One patch ("Hide Organic Maps help button"). Compatibility has no version list.

### Acode (`1.13.5`)

- Only the stable Cordova-based `v1.13.5` is supported. Upstream removed Cordova in commit `e8180bf9` (2026-11-27); newer nightlies have a different native layout (Gradle project under `platforms/android`, manifests under `platforms/android/app/src/{main,free,store}`, provider package changed). Do not claim support for them without inspecting the new APK.
- **Storage patch.** In the stable APK the file provider is `Lcom/foxdebug/acode/rk/exec/terminal/AlpineDocumentProvider;` (in `classes.dex`). Its `deleteDocument` called `File.delete()`, which cannot remove non-empty folders; the patch swaps that call for a recursive helper that does not follow symlinks. The patch also adds `android.permission.MANAGE_EXTERNAL_STORAGE` to the manifest and a startup hook in `MainActivity.onCreate` (after the `CordovaActivity.onCreate` call) that opens Android's all-files access page when the permission is missing. The permission still has to be granted by the user.
- Bytecode rules: Morphe's `addMethod` computes register counts from the smali you pass. Try/catch blocks (`.catch`) in smali snippets are dropped, because only the instructions are kept, so do not rely on them. Code that runs at startup must not be able to crash the app (for example an uncaught `startActivity` failure); a patched app that crashes immediately is the usual symptom.
- **Built-in features.** Check what Acode already offers before writing a patch. Terminal Settings has an "All file access" entry: it checks whether `MANAGE_EXTERNAL_STORAGE` is declared in the manifest and shows "This feature is not available" if not, otherwise it opens Android's all-files access page. The Shortcut buttons editor lets users add any quick-tool (Paste is under Commands). A removed patch, "Make Paste a default quick-tool", only changed the default layout and terminal paste routing.
- **Release APK variants** (checked with `androguard` on the v1.13.5 release assets): `app-fdroid.apk` (about 18.65 MB) has targetSdk 28 and already declares `MANAGE_EXTERNAL_STORAGE`; `app-normal.apk` (about 35 MB) has targetSdk 36 and does not. The manifest part of the storage patch therefore only matters for the normal variant.
- **Editing the JavaScript bundle.** The UI lives in `assets/www/build/main.js`, a minified webpack bundle (about 3.3 MB). Source names such as `setQuicktoolsUsed` do not exist in it. Rules for any patch that edits it:
  - Anchor only on text that survives minification (string and number literals, structure), never on source function names.
  - Require exactly one match and `check(...)` it, so a changed bundle fails the patch instead of silently doing nothing or corrupting the file. A failed check throws before the file is written, so none of that patch's edits apply.
  - Make every edit an expression, never a statement; the code sits inside minified comma chains and a stray `if` is a syntax error that breaks the whole app.
  - Match identifiers with wildcards (`\w+`) and back-references, because minified names change between builds.
  - Verify the transformed bundle with `node --check` against the real `main.js` from the release APK.
- Acode saves its settings (including the quick-tools layout) to `settings.json` on first launch, so changing a built-in default only affects fresh installs.

## 10. Licensing and attribution

The repository is GPLv3. Code copied from `MorpheApp/morphe-patches` is GPLv3 with additional Section 7 terms in its `NOTICE` file: keep their `NOTICE` text with the copied code, mark modifications and do not misrepresent the origin, and do not use the "Morphe" name or logos as your own branding. Check that `NOTICE` before copying.

## 11. Definition of done

Before reporting a change as finished:

1. The changelog is updated if a patch changed, in the format of section 5.
2. `patches-list.json` and the expected names in `MppBundleLoaderTest` match the bundle on that branch.
3. The change is pushed to the requested branch, and CI succeeded (or you state that it did not or could not run).
4. Your summary says what was verified (CI, a local `node --check`, a device test) and what was not.
