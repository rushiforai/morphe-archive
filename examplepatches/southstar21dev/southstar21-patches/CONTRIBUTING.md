# Contributing

Thanks for helping out. Bug reports, ideas and code are all welcome. Following these few rules keeps issues quick to act on.

## Before you open an issue

- **Search first.** Check [open and closed issues](https://github.com/southstar21dev/southstar21-patches/issues?q=is%3Aissue). Duplicates get closed.
- **One thing per issue.** One bug, or one idea. Lists of ideas get closed; open one issue for each.
- **Use a supported version.** Only the app versions listed under [Patches](README.md#patches) in the README are supported. Update before reporting.
- **Only Instagram, YouTube Music, Reddit, X, YouTube and Pinterest.** Requests for other apps are closed.

## Reporting a bug

On Instagram with the Community patch included, the easiest way is **Report a bug** in the southstar21 Patches menu: it fills in your phone, the app and patches versions and the patch's settings for you, takes screenshots, and needs no GitHub account. Reports are checked before they become issues here.

Otherwise, use the [bug report form](https://github.com/southstar21dev/southstar21-patches/issues/new?template=bug_report.yml). A good report has:

1. The app, its version, and the patches version from Morphe Manager.
2. Your phone and Android version. The glass looks different below Android 13.
3. What happened, what you expected, and the steps to make it happen again.
4. A screen recording for anything visual. Most glass bugs can't be fixed from a description alone.

<details>
<summary>Getting logs for a crash</summary>

With USB or wireless debugging on, run this right after the crash and attach `log.txt` to the issue:

```sh
adb logcat -d > log.txt
```

</details>

## Requesting a feature

Use the [feature request form](https://github.com/southstar21dev/southstar21-patches/issues/new?template=feature_request.yml): one idea, for one of the supported apps, with what it should do and why.

## Translating

The settings menu can be translated: see [i18n/README.md](i18n/README.md).

## Contributing code

```sh
GITHUB_ACTOR=<you> GITHUB_TOKEN=<token> ./gradlew :patches:buildAndroid
```

The Morphe Gradle plugin needs a GitHub token with `read:packages`, see the [Morphe setup docs](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_1_setup.md#-prepare-the-environment). The patch bundle lands in `patches/build/libs/patches-<version>.mpp`.

- Branch off `dev` and open your pull request against `dev`, never `main`.
- Use [conventional commits](https://www.conventionalcommits.org): `feat`, `fix`, `perf`, `bump`, `build`, `chore`, `ci`, `docs`, `refactor`, `revert`, `style` or `test`. `feat` makes a minor release; `fix`, `perf` and `bump` (a new supported app version) make a patch release; the rest are left out of the changelog.
- A released type has to name its app in the scope, as `fix(Instagram - Mascot): ...`, `fix(Instagram): ...` or `feat(YouTube Music - Player tweaks): ...`, because Morphe Manager only tells people about an update when the changelog names their app. Enable the commit-msg hook once per clone with `git config core.hooksPath .githooks`: it checks the type and the scope against the files you changed (a change in `extensions/shared` counts for every app). `commits.yml` checks the same on a pull request, and its title too.
- A push builds the patches, runs the tests and patches the apps your branch changed (all of them for a change to what they share). Pull requests from forks can't reach the test APKs, so those are only built and tested.
- `main` releases on every push. `dev` only releases when the Release workflow is started by hand (workflow dispatch), as a pre-release. A release builds once, patches every app with that bundle and publishes the same file.
- Run [ktlint](https://github.com/pinterest/ktlint) before pushing: `ktlint`.
- Run the tests before pushing: `./gradlew :buildSrc:test test` (JUnit, with the same token as the build and the Android SDK) and `node --test .github/scripts/*.test.mjs` (the release scripts, nothing to install). Tests for extension code go in `extensions/<app>/src/test/java/` and run on the JVM against Android's stubs, so keep them to plain logic.
- Don't edit generated files by hand: `patches-list.json`, `patches-bundle.json`, `CHANGELOG.md` or the patch list in the README (between `PATCHES_START` and `PATCHES_END`). Releases rewrite them. A patch's description in the README table and in Morphe Manager is the `description` of its Kotlin patch, so change it there; `./gradlew generatePatchesList` and `.github/scripts/generate_patches_readme.py` bring the two files up to date.
- Menu text is written in English in the code and translated from `i18n/` (see [i18n/README.md](i18n/README.md)). A sentence with a value in it is `Tr.f("%s changes", count)`, never `count + " changes"`. After changing menu text run `node .github/scripts/i18n.mjs sync`, which CI checks.
- Patch options in Kotlin (`intOption`, `booleanOption`) only set where the matching in-app setting starts. Say so in the option's description, and keep the option table in [the guide](docs/guide.md) in step.

<details>
<summary>Repository layout</summary>

```
patches/src/main/kotlin/app/southstar21/patches/
  <app>/
    shared/              Compatibility (app versions) and fingerprints shared by the app's patches
    misc/extension/      sharedExtensionPatch: bundles extensions/<app>.mpe into the app
    layout/<patch>/      UI patches (one folder per patch: the patch and its Fingerprints.kt)
    misc/<patch>/        Everything else
extensions/<app>/        Java code injected into the app, one Gradle module per app
  src/main/java/app/southstar21/extension/<app>/<patch>/
```

</details>

<details>
<summary>Adding a patch</summary>

1. **New app?** Create `extensions/<app>/` (copy `extensions/instagram/build.gradle.kts` and change the name and namespace), plus `patches/.../<app>/shared/Constants.kt` with its `Compatibility` and `misc/extension/SharedExtensionPatch.kt`. Add the app's folder to `.github/scripts/apps.json` and `.github/scripts/test-apps.json`, which then needs the app in the test-apks repository and a list in `.github/hooks/` (see *Supporting a new app version*). Reddit, X, YouTube and Pinterest share the floating bar and the settings menu from `extensions/shared/src/bar` and `extensions/shared/src/menu`.
2. Add the patch under `patches/.../<app>/layout/<patch>/` or `misc/<patch>/`, with `compatibleWith(...)` and, if it runs extension code, `dependsOn(sharedExtensionPatch)`.
3. Put its extension code in `extensions/<app>/src/main/java/app/southstar21/extension/<app>/<patch>/`.
4. Keep the extension class's descriptor in a `const val` (`private const val EXTENSION_CLASS = "Lapp/southstar21/extension/<app>/<patch>/<Class>;"`) and write each smali reference to it as one string, like `"invoke-static { v0 }, $EXTENSION_CLASS->hook(Landroid/view/View;)V"`. `checkExtensionReferences` (part of `buildAndroid`) reads those strings from the compiled patches and checks every class, method and field against the extension's dex, so a renamed Java method fails the build instead of the app. A reference built at patch time from pieces it can't see whole isn't checked.
5. If a hook may legitimately be missing on some app version, find it with `optionalHook` (`OptionalHooks.kt`) and, after adding, renaming or removing one, update the expected lists in `.github/hooks/` from a patch run's log (`.github/scripts/check_hooks.sh` checks them).
6. Describe the patch in its Kotlin `description`, then check [the guide](docs/guide.md): it has a section for each patch, and the README's table is generated from the descriptions. Add the patch to the bug report form's list in `.github/ISSUE_TEMPLATE/bug_report.yml`.
7. Commit with a conventional commit message that names the app, as above.

</details>

<details>
<summary>Adding a YouTube Music patch</summary>

On top of the steps above:

1. Start the patch's `execute` with `markYouTubeMusicPatchIncluded(EXTENSION_CLASS)`, so the extension's `isIncluded()` returns true. The patch is `dependsOn(youTubeMusicSharedExtensionPatch)`.
2. End it with `finalize { requireGmsCoreSupport() }`: YouTube Music only signs in through Morphe Patches' MicroG support, and without it the build stops with a message. Say so in the description: "Requires Morphe Patches with MicroG support, applied together in Expert mode."
3. In the extension, add an `isIncluded()` and an `onMainActivityReady(Activity)` to the patch's class, and start it in `YouTubeMusicHooks.onMainActivityWindowFocusChanged` next to the others, in its own `start(...)` so a failing patch doesn't stop the rest. Include it in the line that decides whether the menu starts.
4. Give it a `PatchSettings` entry in `settings/Patches.java` (`Patches.all()`, in the order the menu shows) and its keys in `settings/Settings.java`.
5. Only 9.40.51, 9.35.54 and 9.51.51 (experimental) are offered (`Constants.kt`), so check the patch on all three builds. Their obfuscated names differ, and some code too: find it by its shape, and where that differs, write one variant for each and pick by what is found.

</details>

<details>
<summary>Showing an Instagram patch in the settings menu</summary>

1. In its extension class, add `public static boolean isIncluded() { return false; }` and a `public static final PatchSettings SETTINGS = new PatchSettings("<key>", "<Title>", "<description>", <Class>::isIncluded, ...settings)`, using `BooleanSetting` / `IntSetting` from `app.southstar21.extension.instagram.settings`. Pass `SettingsGroup`s instead of plain settings to split the page into titled sections, and chain `.icon(Icons.Glyph.X, color)` to give it an icon. Read values with `.get()`; mark settings `requiresRestart` if they're only read at startup.
2. Add `<Class>.SETTINGS` to the list in `settings/Settings.java`.
3. If the patch needs the main activity, start it from `InstagramHooks.onMainActivityWindowFocusChanged` behind `if (<Class>.SETTINGS.isActive())`.
4. In the Kotlin patch, call `markPatchIncluded(EXTENSION_CLASS)` in `execute`. Patch options can feed setting defaults by having the patch overwrite a static method the setting's default calls (see `LiquidGlassNavBarPatch`).

</details>

<details>
<summary>Supporting a new app version</summary>

1. Change or add the version in `<app>/shared/Constants.kt` (Instagram also keeps its "any version" target).
2. Add the APKM (or the APK, for a version APKMirror has as one) as a release tagged `<app folder>-<version>` in the test-apks repository, one file per version code, named as APKMirror does (`<package>_<version>-<version code>_....apkm` or `.apk`). `verify.yml` patches every version `patches-list.json` lists.
3. Patch it, then copy the `HOOK` lines of the CLI's output into `.github/hooks/<app>-<version>-<version code>.txt`.
4. Search the Java extensions, the README and the guide for the old version: `compat/Compatibility.java` names the HushGram and Piko versions the Compatibility pages were tried with.
5. Commit as `bump(<app>): ...`.

</details>

<details>
<summary>Signing the patch bundle (owner)</summary>

Morphe Manager checks the signature of a bundle, if it has one: it trusts the key of the first signed bundle a source installs and then refuses bundles signed by another key, or not signed at all, until the user trusts the new key. The release signs the `.mpp` when the repository secret `MORPHE_SIGNING_KEY` is set. Without it the bundle stays unsigned and the release works as before.

1. Create the key pair once, on your own machine: `GITHUB_ACTOR=<you> GITHUB_TOKEN=<token> ./gradlew :patches:generateSigningKey`. It writes `morphe-signing.key` (private, git-ignored) and `morphe-signing.pub` in the repository root.
2. Add the private key as the repository secret `MORPHE_SIGNING_KEY` (Settings, Secrets and variables, Actions), or with `gh secret set MORPHE_SIGNING_KEY < morphe-signing.key`. The value is the one line of `morphe-signing.key`, a Base64 Ed25519 key.
3. Commit `morphe-signing.pub` to `dev`. The next release publishes it as `public_key` in `patches-bundle.json`.
4. Keep a copy of `morphe-signing.key` somewhere safe, then delete it from the checkout. Lose it and every user has to trust a new key by hand.

The release fails if the secret's key does not match `morphe-signing.pub`. Don't change the key without a reason: it is what users pin.

</details>

