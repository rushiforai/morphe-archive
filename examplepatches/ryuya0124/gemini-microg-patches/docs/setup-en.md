# Supported setup (English)

Gemini is a launcher. Its native assistant/chat implementation is in the **Google app**. These patches redirect the launcher to a separately installed Google clone. They do not move the Google implementation into the Gemini APK.

`Gemini Standalone Support` means **installable without Gemini's resource splits**, not “independent of the Google app.” Keep the original system Google app installed. Do not remove it to work around an installation error.

## Input versions and variants

Use **Gemini 1.0.411.1041356000.0-release (444)** with a Google APK listed for your patch version. **Google 17.86.11.sa.arm64** requires 0.3.36 or later. With 0.3.35, choose 17.86.10.ve or 17.86.10.sa (beta), or 17.84.16.ve or 17.84.16.sa (stable). Gemini 444 has three different minimum Android versions under the same version code. On Android 12 (API 31), use the Google standalone APK for Android 11+ with the Android 9+ or 10+ variant of Gemini 444. The 12L+ input cannot be installed on API 31. [Exact supported versions and codes](versions/README.md)

| Component | Current local build input / tested version | Minimum Android |
| --- | --- | --- |
| Google app, [standalone stable APK](https://www.apkmirror.com/apk/google-inc/google-search/google-app-17-86-11-release/google-app-17-86-11-sa-arm64-3-android-apk-download/) | `17.86.11.sa.arm64` / versionCode `301855509` | API 30 |
| Google app, default standalone input (beta) | `17.86.10.ve.arm64` / versionCode `301855468` | API 30 |
| Google app, standalone beta | `17.86.10.sa.arm64` / versionCode `301855473` | API 30 |
| Google app, standalone beta | `17.85.20.ve.arm64` / versionCode `301853776` | API 30 |
| Google app, standalone beta | `17.85.20.sa.arm64` / versionCode `301853781` | API 30 |
| Google app, standalone beta | `17.85.19.ve.arm64` / versionCode `301853740` | API 30 |
| Google app, standalone | `17.84.16.ve.arm64` / versionCode `301851796` | API 30 |
| Google app, standalone | `17.84.16.sa.arm64` / versionCode `301851801` | API 30 |
| Gemini 444, Android 9+ | [Android 9+ bundle](https://www.apkmirror.com/apk/google-inc/google-gemini/google-gemini-1-0-411-1041356000-0-release-release/google-gemini-1-0-411-1041356000-0-release-android-apk-download/) | API 28 |
| Gemini 444, Android 10+ | [Android 10+ bundle](https://www.apkmirror.com/apk/google-inc/google-gemini/google-gemini-1-0-411-1041356000-0-release-release/google-gemini-1-0-411-1041356000-0-release-3-android-apk-download/) | API 29 |
| Gemini 444, Android 12L+ | Play Store base used for the initial 444 tests | API 32 |
| Gemini launcher, default input | `1.0.995038376` / versionCode `345` | API 32 (Android 12L) |
| Gemini launcher, arm64/arm variant | Same version; [Android 10+ download](https://www.apkmirror.com/apk/google-inc/google-gemini/google-gemini-1-0-995038376-release/google-gemini-1-0-995038376-3-android-apk-download/) | API 29 |
| Morphe MicroG 8.x (recommended) | [Latest stable release](https://github.com/MorpheApp/morphe-microg/releases/latest), package `app.morphe.android.gms` | Check microG's own requirements |
| microG RE 7.x (supported, not recommended) | [7.x releases](https://github.com/MorpheApp/morphe-microg/releases), package `app.revanced.android.gms` | Check microG's own requirements |

The default Gemini build input requires Android 12L or later. For Android 12, choose one of the compatible variants above. [Signed-in tests](testing/google-17.86.10.md#signed-in-tests)

No root operation or de-Googled ROM is required by the install procedure. The Issue #8 regression passed on Google APIs emulators running **Android 12 / API 31** and API 36, with the original Google system app present, using shell UID 2000 and without `adb root`/`su`. The API 31 run used the API 30/API 29 variants above and passed all 26 assertions. See the [Android 12 verification and exact input hashes](testing/issue-8-android12.md). Account login/chat and the reporter's physical OnePlus 8 were not tested in these emulators.

The Google 17.82.19.ve.arm64 standalone APK requires Android 11 or later. [Download and variant details](testing/apps-2026-12-12.md)

The Google 17.82.15.ve.arm64 standalone APK requires Android 11 or later. The recorded arm64/mdpi split bundle requires Android 12L or later. Gemini 1.0.1029085851 has recorded API 28 and 32 bases. [Downloads and variant details](testing/apps-2026-12-10.md)

## Morphe Manager configuration

Use the current stable patch bundle with **Morphe Manager 2.7.1 or newer** and the matching original APKs. The official patches bundle is optional for normal patching. [Add the source from GitHub, GitLab, or Forgejo](../README.md#installation)

For **both** Google and Gemini:

1. Add this source and keep its compatible **default patch selection**, including **Automatic Clone Setup**.
2. Patch and install. No Expert mode, official Clone app selection, or custom clone options are needed.

Automatic Clone Setup fixes the package name, declared custom permissions and provider authorities. The dependent bytecode patches also update owned permission references. Original permission protection levels are preserved. If an older saved selection still includes official Clone app, its `Default` package setting works with both its untouched options and the previous true/true settings while Automatic Clone Setup remains selected. Custom package names are rejected.

Expected installed packages:

- Google: `com.google.android.googlequicksearchbox.morphe`
- Gemini: `com.google.android.apps.bard.morphe`
- microG: `app.revanced.android.gms`

Custom clone names such as `com.quicksearch.bond` are **not supported**. DEX references and launcher visibility target the fixed `.morphe` packages.

Install the Google clone, Gemini clone and microG in the same Android user/profile. The Google nodpi APK above includes resources and needs no separate resource split. For the default API32 split input, also install its repackaged xxhdpi resource split. The verified pipeline signs Google, its split and Gemini with the same key; retain that existing key for updates. The local scripts handle the split. A bare base extracted from a resource-split bundle is not the complete verified resource setup.

Never enable these historical experiments:

- `Account ID Fallback for Clone`
- `Account Switch Lock Bypass`
- `Account Sync Binder Loop Fix`

They previously broke synchronization or token acquisition. They are disabled by default, and the patcher now rejects them before modifying DEX. “Select every patch” is not a supported configuration.

The default GmsCore redirect selects Morphe MicroG 8.x (`app.morphe.android.gms`) when it is the available provider. microG RE 7.x (`app.revanced.android.gms`) remains supported but is not recommended. Install the chosen provider in the same profile as Gemini. If both are installed, the patch prefers the provider with an accessible account and otherwise falls back to 7.x. A 7.x account does not transfer to 8.x; sign in to 8.x separately.

If the selected microG is missing from the current profile, its download prompt opens the official release page. In Secure Folder, install it inside the folder too. If it is disabled, **Open App info** takes you to its settings. Some devices require using the same tool you used to disable it. These checks run locally. Dismissing the prompt mutes that condition for 24 hours.

In builds with the update check, the default **MicroG Account Permissions** patch checks the public GitHub Releases API for MorpheApp/morphe-microg in the background when Gemini starts. It caches a successful response for 24 hours. If the check fails, Gemini can still open and it retries on a later launch after at least one hour. The request does not include your Google account or installed version. GitHub receives the normal network request, including your IP address.

If an update is available for your installed series, **View update** opens the official release page. **Not now** dismisses that version. No APK is downloaded or installed automatically. If the account permission dialog is open, the update prompt waits until a later launch.

## Initial account permissions

Choose **Continue** in the account-access explanation to open Android's permission prompts. Android may call GET_ACCOUNTS **Contacts** and microG's account permission **an unknown action**. The second wording comes from a missing permission description in microG RE, not an app error. This setup requests account access; it does not add a contact-reading request. The Android wording itself is unchanged.

**Not now**, Back and permission denial are respected across restarts. To allow access later, open Android app info for **Google (Morphe)** in the same profile and change its permissions; microG's permission may appear under Additional permissions. Existing grants are preserved, and already-authorized installations skip the explanation. See the [permission UI investigation](testing/issue-8-permission-ui.md).

## Optional Play Store update blocking

Keep this source's default **Compatible Play Store Update Blocking** selected. If you want update blocking, also select the official Morphe **Disable Play Store updates** patch for the desired app; it remains optional and is not enabled by this source. In Manager's Expert selection, keep the source defaults and add that one universal patch. Official Clone app, installer spoofing and signature spoofing are not required.

Use the same bundle version (v0.3.5 or newer) on both Google and Gemini when combining update blocking. Earlier universal behavior could make Gemini read Google's maximum version code as Gemini's original code and display a false **Update your Google app** screen. Repatch original APKs using the same signing key. When updating an existing maximum-code installation, keep its update-blocking selection; a normal lower-code APK is rejected as a downgrade.

The `.morphe` clones are separate packages from the official Store apps. The update-blocking patch does not change the original packages' updates. A genuine missing/outdated Google-clone warning still requires installing or repatching the supported clone as described above; its native Store link may have no listing for the clone. See the [signed-in Play Store investigation](testing/issue-8-play-store.md).

## Verified local build

See the [developer guide](development.md) for building from source, signing, and checking APKs exported from Manager.

## Troubleshooting installation

If the duplicate-permission error persists, provide your exact Google/Gemini/patch/Morphe versions, final package name, selected patches and Clone app option values. Do not publish signing keys, account tokens or full authentication logs.
