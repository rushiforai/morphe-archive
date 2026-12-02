# FantaLab Morphe patches

A [Morphe](https://morphe.software) patch source for **FantaLab Manager** (`com.fantalab.app`).
It is community maintained and is not affiliated with FantaLab or the Morphe project. It
publishes patch code only, never the app.

<a href="https://morphe.software/add-source?github=MarioZuccon/fantalab-morphe-patches">
  <img src="https://img.shields.io/badge/%E2%9E%95%20%20Add%20to%20Morphe-1E5AA8?style=for-the-badge" height="46" alt="Add to Morphe">
</a>

| Field | Value |
|---|---|
| Package | `com.fantalab.app` |
| Supported release | 2.11.6 (versionCode 457, minSdk 24) |
| Signing certificate SHA-256 | `62839b49d5c56f48a6f086f42fa31920922dc66e9f084ea6028c55327ddfd81b` |
| Patcher minimum | 2.6.0 |
| Bundle version | 1.0.0 |

## Patches

| Patch | What it changes |
|---|---|
| **Unlock premium** | Edits the Hermes code inside `assets/index.android.bundle`. `lockState` returns `open`, the premium selectors return true or `premium_full`, and the boolean lock helpers report open. Table contents still come from the API. |
| **Disable CodePush (use embedded bundle)** | Makes React Native load the JS bundle from the APK instead of the one CodePush stores in app data. The deployment key is blanked and `codePush.checkForUpdate()` reports no update, so the required-update dialog stays away. |
| **Block promotional popups** | Removes the Manager-mode advertising: the "TRY THE MANAGER MODE" dialog and banner, the premium upsell modal, the "GO TO THE LIVE" widget and the Manager-mode live takeover. `blockUpsellPopups` and `blockLivePromos` default to on; `blockDynamicPopups` is opt-in. |
| **Change package name** | Installs the patched build under its own package (default `com.fantalab.app.morphe`), so the original can stay. Config splits are renamed with `renameSplitApk`. |
| **Hide Manager button** | Removes the floating FLM button from the bottom-right corner of the main screens, leaving the four navigation tabs. |
| **Clean home screen** | Hides the promotional cards on the Asta dashboard: the Magic Auction card with its FREE ACCESS badge and x/10 counter, the Live Auctions strip and the news cards row. The Data Center and Serie A tiles, the bottom navigation and the auction screens are untouched. |
| **Disable analytics** | Stops usage analytics: disables the app's JS event queue that reports events to FantaLab's collector and the Facebook App Events logger, including its automatic launch and session events. Login, push messaging, Remote Config and crash reporting are untouched. |

FantaLab starts by fetching a JS bundle from CodePush and runs that copy, not the one in the
APK. Without **Disable CodePush** the premium patch edits an asset the app never loads.
`PATCHES.md` has every option in detail; `patches-list.json` carries the same data.

## Install

1. Obtain the stock split set for 2.11.6: `base.apk`, `split_config.arm64_v8a.apk`,
   `split_config.en.apk`, `split_config.it.apk` and `split_config.xxhdpi.apk`.
2. Add the built `.mpp` in Morphe Manager, or open it with Morphe Desktop.
3. Pick the patches and patch the bundle.
4. Install the result:

   * **Replace the current app.** The new signature differs from the stock one, so uninstall
     first. Local app data is lost; the account lives on the server.
   * **Keep both apps.** Enable **Change package name** and install the patched build as
     `com.fantalab.app.morphe`. The original remains as it is:

     ```bash
     adb install-multiple -r base.apk split_config.arm64_v8a.apk \
         split_config.en.apk split_config.it.apk split_config.xxhdpi.apk
     ```

## Build

Morphe publishes its Gradle plugin, patcher and smali only on GitHub Packages, which wants a
`read:packages` token. This repository builds them from local clones instead:

```bash
git clone https://github.com/MarioZuccon/fantalab-morphe-patches.git
cd fantalab-morphe-patches

scripts/bootstrap-deps.sh          # clones the Morphe sources next to the repository
./gradlew :patches:buildAndroid    # -> patches/build/libs/patches-<version>.mpp
```

The tooling is expected in `../` unless `morphe.toolingDir` is set in the ignored
`local.properties`, or `-PmorpheTooling=/absolute/path` is passed. `morphe-signing.key` is
gitignored; put the Base64 Ed25519 private key in the repository root to sign with it, and keep
the public half in `morphe-signing.pub`.

### Checks

```bash
# patch the stock APK and write an unsigned result
./gradlew :patches:validatePatches \
    -PstockApk=/path/to/fantalab-base.apk \
    -PpatchedApk=/tmp/fantalab-patched-unsigned.apk \
    -PnewPackageName=com.fantalab.app.morphe

# join split APKs into one file
./gradlew :patches:mergeBundle -PbundleDir=/path/to/apks -PmergedApk=/tmp/merged.apk

# rewrite the package in a split (ARSCLib; the patcher cannot read split manifests)
./gradlew :patches:renameSplitApk -PsplitApk=/path/to/split.apk \
    -PrenamedSplitApk=/tmp/split.apk -PnewPackageName=com.fantalab.app.morphe

# rebuild patches-list.json, patches-bundle.json and PATCHES.md
./gradlew :patches:generatePatchesList

# inspect the .mpp, and load it the way Morphe Manager imports a source
./gradlew :patches:inspectBundle
./gradlew :patches:verifyManagerLoad
```

## Releases

The `.mpp` files are release assets, not repository files. A tag such as `v1.0.0` marks the
build commit; `.github/workflows/release.yml` rebuilds and signs it, then attaches the bundle
and `SHA256SUMS.txt`.

Morphe Manager follows an **Add to Morphe** link to `main` and reads
`https://raw.githubusercontent.com/MarioZuccon/fantalab-morphe-patches/main/patches-bundle.json`.
That file must point at the newest asset and carry the matching public key.

The workflow regenerates the metadata files from the new bundle, commits them to `main`, then
confirms that `patches-bundle.json` names the released tag. Set a `MORPHE_SIGNING_KEY` secret
holding the Base64 raw Ed25519 private key; without it the build works but stays unsigned, and
Morphe Manager will not load the result.

## Limits

* **Premium is unlocked only in the client.** Server-gated data and actions still fail for an
  account without a subscription. The Play purchase state and billing client are not altered.
* **Re-signing breaks Google and Play services.** Google sign-in (Credential Manager, Google
  Identity), Play Games, Play Billing and Play Integrity stop working. Email and password login
  still works.
* **A clone starts empty.** It does not share the login session with the original app, so sign
  in again.
* **The bundled JS is older than CodePush.** With updates disabled, backend and OTA changes
  will not appear until a new APK is patched.
* **Probable Lineups still locks its deployability index.** The auction guide, listone,
  matchings and simulation open, but the 1 to 10 index uses a component prop the helpers do not
  touch.
* **RevenueCat and Play Billing are unusable in a clone.** The premium patch does not need them;
  RevenueCat logs a configuration warning at startup.
* Only **2.11.6** (versionCode 457) is declared compatible.
* **The bytecode patcher is tied to this version.** It matches functions by name and strings by
  content, and stops with an error if they are absent rather than editing the wrong bytes.

## Credits

* [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches): the *Clone app* patch
  used as the basis for the rename patch, plus repository conventions. GPLv3, notices kept.
* [P1sec/hermes-dec](https://github.com/P1sec/hermes-dec): offline checks of the Hermes v96
  header, tables and SHA-1 footer; the layout itself is from
  [facebook/hermes](https://github.com/facebook/hermes) `BytecodeFileFormat.h`.
* [MorpheApp/morphe-patcher](https://github.com/MorpheApp/morphe-patcher),
  `morphe-patches-gradle-plugin`, `smali` and `ARSCLib`: the patcher and build tools.
* [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template):
  the release and metadata layout. [ReVanced](https://revanced.app) is where Morphe comes from.

## License

GNU General Public License v3.0. See `LICENSE` and `NOTICE`.
