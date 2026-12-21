# 🛡️ Focus Guard Patches

Custom [Morphe](https://github.com/MorpheApp) patches that add friction to defeating your own focus tools in Firefox for Android: they block attempts to disable or uninstall **LeechBlock NG**, and lock Firefox to a **custom DNS-over-HTTPS resolver** so DNS settings cannot be switched away from it.

> This repository is independently maintained and is not affiliated with, endorsed by, or an official project of Morphe, Mozilla, or the LeechBlock developer.

## ❓ About

The patch set currently contains four patches, all for Firefox (`org.mozilla.firefox`):

| Patch | Behaviour |
|---|---|
| Protect LeechBlock NG | Rejects disable and uninstall requests and keeps private browsing access enabled for the LeechBlock NG add-on ID; other add-ons keep working normally. |
| DNS filter | Forces a custom DNS-over-HTTPS resolver in strict (TRR-only) mode with an empty exclusion list, and makes the settings screen report maximum DNS protection. |
| Enable about:config | Makes the GeckoView settings builder store true for `general.aboutConfig.enable` whatever the release-channel check in GeckoProvider computed, so the about:config page opens on every channel. |
| Remove bloat | Disables telemetry and crash-report uploads, sponsored-content fetching and the Nimbus message worker, so their background services stop holding memory and waking up. |

The patches are deliberately **Firefox-version independent**: every code address, register number, parameter position and callback shape is derived at patch time from the methods the fingerprints match. When Firefox changes something the patches cannot verify, they fail with a clear `PatchException` naming what changed instead of guessing — they never patch a method partially or based on assumptions. 160.0 is the version the patches were developed and audited against; any other version is advertised as experimental.

Firefox 162 is the first release that obfuscates mozilla-components with R8, so the engine classes and fields the patches target are renamed in the release DEX. The fingerprints anchor on the GeckoView APIs these methods call — which every Firefox build must keep readable — and resolve the renamed WebExtension class and its id field from the code that uses them, so the patches keep working across obfuscated and un-obfuscated versions alike.

### How to use these patches

Add this repo url to Morphe Manager: `https://github.com/dusk-beep/morphe-patch`

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v0.3.0](https://github.com/dusk-beep/morphe-patch/releases/tag/v0.3.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Firefox**](PATCHES.md#firefox-orgmozillafirefox) | 4 | `160.0`, `experimental 162.0` | [`org.mozilla.firefox`](https://play.google.com/store/apps/details?id=org.mozilla.firefox) |
<!-- PATCHES_END -->

## 🚀 Getting development started

To start developing on these patches:

1. Set up your development environment, including adding a GitHub PAT with `read:packages` access to `~/.gradle/gradle.properties` as described in the [Morphe documentation](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_1_setup.md):

   ```properties
   gpr.user=YOUR_GITHUB_USERNAME
   gpr.key=YOUR_GITHUB_TOKEN
   ```

2. Update the [README.md](README.md) and the `about` block in [patches/build.gradle.kts](patches/build.gradle.kts) if you fork this repository.

## 🧑‍💻 Dev usage

* **Make all changes to the `dev` branch** (or work on `main` only; the release workflow handles both).
* Build the patches locally with `./gradlew buildAndroid`. The `.mpp` bundle is written to `patches/build/libs/`.
* Apply the bundle locally with [Morphe Desktop](https://github.com/MorpheApp) like any other patch bundle.
* Always use [semantic commit](https://www.conventionalcommits.org) messages. To keep it simple, use only three types:
  * `feat: Added a new feature`
  * `fix: Some problem now fixed`
  * `chore: Random change you do not want in the user facing changelog`
* Commits of `fix:` and `feat:` automatically generate new (pre-)releases; `chore:` does not create a release.
* **Always use semantic release ([release.yml](.github/workflows/release.yml))**. Do not create releases by hand: many generated files (`patches-list.json`, `README.md`, `CHANGELOG.md`, `patches-bundle.json`) must stay in sync and the workflow handles all of them.

## 🧪 Patch behaviour and error handling

The patches are written to fail loudly and never silently:

* All fingerprints are resolved and verified **before** anything is modified, and all mismatches are reported together, so a Firefox update can never leave the app half patched.
* Each fingerprint must match **exactly one** method. An ambiguous match aborts the patch instead of patching the first hit.
* When the error callback of a GeckoEngine method can be verified to implement a Kotlin `Function0`/`Function1`/`Function2` interface, a rejected disable/uninstall is reported through it so the add-ons manager shows an error. If the callback shape or the required registers cannot be verified, the operation is still blocked, but not reported; the patch logs a warning.
* The DNS patch skips only the *cosmetic* settings-screen part (with a warning) if Firefox renames that getter; the enforced DNS behavior is unaffected.

### What the patches do not do

This is deliberate friction, not a tamper-proof control. The patches do not prevent:

* clearing Firefox app data or deleting the Firefox profile;
* uninstalling Firefox, replacing its APK, or installing a different browser;
* disabling site access or otherwise interfering with LeechBlock outside the patched engine methods;
* bypasses added by future Mozilla changes or alternate extension-management code paths.

### Post-patch device validation

CI proves the patch project builds; it cannot prove runtime behaviour on your device. After applying the patch, verify:

1. LeechBlock NG remains enabled after attempting to disable it.
2. LeechBlock NG remains installed after attempting to uninstall it.
3. The add-ons manager handles the rejected operations without crashing Firefox.
4. A non-LeechBlock add-on can still be disabled and uninstalled normally.
5. Firefox restarts and normal browsing still work.
6. DNS queries still resolve, and switching the DNS/DoH settings in Firefox has no effect.

If any of these fail, do not rely on the patch as a restriction, and please open an issue with your exact Firefox version.

## 🛠️ Building locally

* Run `./gradlew buildAndroid`
* The built patches `.mpp` file is found in `patches/build/libs/`
* Patch the `.mpp` file using [Morphe Desktop](https://github.com/MorpheApp) like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-patcher/blob/main/docs) for more information.

## 📜 License

Focus Guard Patches are licensed under the [GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE) for attribution details.
