# Shop patches

Personal [Morphe](https://github.com/MorpheApp) patches for Shopify's **Shop** Android app (`com.shopify.arrive`).

Shop 3.x is a Kotlin app (`com.shopify.shopnativeandroid`), not React Native. The bottom bar is a four-value tab enum (`Home`, `Agent` / `AiSearch`, `Explore` / `Search`, `Orders`). These patches use Morphe fingerprints against stable strings and resource names, so they do not depend on the obfuscated class names from one build.

## Add this source in Morphe Manager

Paste this into Morphe Manager, under **Sources → Add source**:

```text
https://github.com/Fyrhtu/morphe-shop-patches
```

Or open the one-tap link: <https://morphe.software/add-source?github=Fyrhtu/morphe-shop-patches>

Manager turns that repository address into the bundle manifest on `main`. The release workflow writes the manifest. It contains a `version`, a `download_url` for `patches-<version>.mpp` on a GitHub Release, a `created_at`, and a `description`. `signature_download_url` stays empty unless the release is signed.

If the repository address does not add the source, paste the manifest directly. Use the `/main/` form so Manager keeps the branch for updates and release channels:

```text
https://raw.githubusercontent.com/Fyrhtu/morphe-shop-patches/main/patches-bundle.json
```

After the source is added, select **Shop** (`com.shopify.arrive`). Manager expects an **XAPK**. Leave both patches enabled and patch. Shop is signed by Shopify, so the patched build cannot update over the Play Store install.

## Patches

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/Fyrhtu/morphe-shop-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Shop**](PATCHES.md#shop-comshopifyarrive) | 2 | `3.21.0` | [`com.shopify.arrive`](https://play.google.com/store/apps/details?id=com.shopify.arrive) |
<!-- PATCHES_END -->

Both patches are on by default.

## Tested version

| | |
| --- | --- |
| App | Shop: Track, Pay, Discover |
| Package | `com.shopify.arrive` |
| Version | **3.21.0** (versionCode **3690985**) |
| minSdk | 29 |
| Source | Public APKPure XAPK, armeabi-v7a + hdpi split |
| Patcher | Morphe Patcher 2.7.0, Morphe Desktop CLI 2.5.0 |
| Result | Both patches applied. `--validate` reported a single match for each fingerprint. The patched base APK's default-tab constructor is `const-string "Orders"`, and the three promotional section methods begin with `return-void`. |

Only 3.21.0 is declared compatible. Nearby releases may still match, because the fingerprints key off the enum name `Home` and the two string resource names, but they have not been run.

## Apply with Morphe Desktop CLI

This is the manual path. The intended path is the source above.

Morphe Desktop 2.5.0 was used for the test run. Patch the base module, or the XAPK if your CLI build accepts bundles:

```sh
java -jar morphe-desktop-all.jar patch \
  --patches patches-1.0.0.mpp \
  --validate \
  --out shop-patched.apk \
  com.shopify.arrive.apk
```

`--force` skips the version check. Use it only when you accept that an unlisted Shop version may fail to fingerprint.

A successful run looks like this:

```text
INFO: Filtering patches for com.shopify.arrive v3.21.0...
INFO: Applying 2 patches...
INFO: Applied: Default to Orders tab
INFO: Applied: Hide suggested deals on Orders tab
INFO: Saved to shop-patched.apk
```

## Build the bundle

The project follows the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template) (`app.morphe.patches` 2.1.2, patcher 2.7.0). There is no extension module: neither patch injects classes, so `buildAndroid` does not need an Android SDK.

Morphe publishes the Gradle plugin and `app.morphe:morphe-patcher` to GitHub Packages. That registry returns 401 without a token, including for public packages:

```sh
export GITHUB_ACTOR=<github-user>
export GITHUB_TOKEN=<token with read:packages>
./gradlew buildAndroid
```

The bundle is `patches/build/libs/patches-<version>.mpp`.

Releases are created by [`.github/workflows/release.yml`](.github/workflows/release.yml) on a push to `main` that contains a `feat` or `fix` commit. semantic-release writes `patches-bundle.json`, builds the `.mpp`, and uploads it to a GitHub Release. Do not hand-edit `patches-bundle.json` or upload a bundle by hand.

## Limitations

- **Not checked on a device.** The 3.21.0 file available from the public mirror used here is an armeabi-v7a XAPK. This environment has no Android emulator image, so the patched app was not installed and the Orders screen was not screenshotted. What was checked is the patch run itself and the resulting bytecode.
- **A saved tab can win.** If Shop restores a previously selected tab from its own state (the shell reads that string from a `State` value rather than the default constructor), a session that last used Home, Explore, or Chat can reopen there. A fresh install, and any launch that uses the hardcoded default, opens Orders. Deeplinks that name another tab still do.
- **Buy again is treated as the recommendations rail.** On 3.21.0 the product suggestions on the Orders tab are the "Buy again" section. Hiding it also hides reordering from that rail. Per-order "Buy again" actions on an order detail screen are a different function and stay.
- **"Review your order"** is not a deals section and is left alone.
- Other Shop versions are not in the compatibility list until someone re-runs the patcher against them.
