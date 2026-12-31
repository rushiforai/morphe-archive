# Beeper patches for Morphe

Patches for the [Beeper](https://play.google.com/store/apps/details?id=com.beeper.android) Android app (`com.beeper.android`), for use with [Morphe](https://morphe.software).

This is a fork of [CharlesAttend/beeper-morphe-patch](https://github.com/CharlesAttend/beeper-morphe-patch), updated for newer Beeper versions and with more patches.
The original "Hide transcribe button" and "Inbox order option" patches are by CharlesAttend.

## How to use these patches

Click the button below, or add this repository URL to Morphe Manager manually: https://github.com/markgyoni/beeper-patches

<a href="https://morphe.software/add-source?github=markgyoni/beeper-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

> [!IMPORTANT]
> A patched app has a different signature, so it cannot be installed over the Play Store version.
> You must uninstall Beeper first, which removes its local data. **Save your Beeper recovery code before you do that**, or you can lose access to encrypted chats.

### Settings

The "Morphe settings" patch adds a **Morphe** page at the bottom of the Beeper settings. You can turn the other patches on and off there, without patching the app again.

### Google login

Google Play services refuse the login of an app with a different signature. The "Google login" patch uses MicroG for the login instead:

1. Install [MicroG](https://github.com/MorpheApp/MicroG-RE/releases/latest) **8.0.0 or newer** (`app.morphe.android.gms`). Older versions have another package name and do not work.
2. Tap "Continue with Google" in Beeper, and add your Google account to MicroG when it asks.

Only the login uses MicroG. Notifications still use Google Play services.

## Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.3.0](https://github.com/markgyoni/beeper-patches/releases/tag/v1.3.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;15 patches total
<details open>
<summary>📦 Beeper&nbsp;&nbsp;•&nbsp;&nbsp;15 patches</summary>
<br>

**Package name:** `com.beeper.android`

**🎯 Supported versions:**

| 4.70.3 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [App icon](#app-icon) | Unlock the custom app icons of Beeper Plus. |  |
| [Developer tools](#developer-tools) | Show the developer tools of Beeper in its settings. Off by default. |  |
| [Disable usage analytics](#disable-usage-analytics) | Turn off the RudderStack usage analytics. |  |
| [Edit history](#edit-history) | Save the old text of edited messages. Off by default. |  |
| [Google login](#google-login) | Make "Continue with Google" work with MicroG 8 or newer. |  |
| [Hide merge suggestions](#hide-merge-suggestions) | Hide the suggestions to merge chats. |  |
| [Hide rating and update popups](#hide-rating-and-update-popups) | Hide the "Rate Beeper" and update popups in the inbox. |  |
| [Hide transcribe button](#hide-transcribe-button) | Hide the transcribe button below voice messages. |  |
| [Hide upgrade banners](#hide-upgrade-banners) | Hide the Beeper Plus adverts and the subscription warning. |  |
| [Inbox order option](#inbox-order-option) | Add an "Oldest first" option to the inbox menu. |  |
| [Incognito](#incognito) | Unlock the incognito mode of Beeper Plus. |  |
| [Keep deleted messages](#keep-deleted-messages) | Keep the text of deleted and disappearing messages. Off by default. |  |
| [Labels](#labels) | Unlock the labels of Beeper Plus. |  |
| [Merged chats](#merged-chats) | Keep all merged chats merged, without the free plan limit. |  |
| [Morphe settings](#morphe-settings) | Add a Morphe page to the Beeper settings to control the patches. |  |

</details>

<!-- PATCHES_END -->

## Development

To add a patch to the Morphe settings page, let it depend on `settingsRegistryPatch`, call `registerSwitch` in its `execute` block,
and check `Settings.isEnabled(key)` in the app code (`returnEarlyIfEnabled` does this for simple patches).

1. Set up a GitHub personal access token with the `read:packages` scope, as the
   [patcher setup guide](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_1_setup.md#-prepare-the-environment) describes.
   The Morphe libraries come from GitHub Packages.
2. Build the patch bundle with `./gradlew :patches:buildAndroid`.
   The bundle is at `patches/build/libs/patches-*.mpp`.
3. Apply the bundle with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop), or load it in Morphe Manager.

Changes go to the `dev` branch first, which makes pre-releases. Merge `dev` into `main` to make a stable release.
Releases are made by `release.yml` with semantic-release. Use [conventional commit](https://www.conventionalcommits.org) messages:
`feat:` and `fix:` make a new release, and `chore:` does not.

The "Disable usage analytics", "Hide rating and update popups", "Hide upgrade banners" and "Developer tools" patches were written after looking at the Beeper patches in
[zee-morphe-patches](https://github.com/zahid450/zee-morphe-patches) (GPLv3).
The "Google login" patch is a changed copy of the "GmsCore support" patch from the same project, which is based on the
[Morphe patches](https://github.com/MorpheApp/morphe-patches). The source files have the original notices.

This project is based on the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).
It is not part of the Morphe project.
