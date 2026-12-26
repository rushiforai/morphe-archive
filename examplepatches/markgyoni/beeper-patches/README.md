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

## Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.2.0](https://github.com/markgyoni/beeper-patches/releases/tag/v1.2.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;5 patches total
<details open>
<summary>📦 Beeper&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**Package name:** `com.beeper.android`

**🎯 Supported versions:**

| 4.70.3 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable telemetry](#disable-telemetry) | Turns off the Sentry crash reports and the RudderStack usage analytics. |  |
| [Hide merge suggestions](#hide-merge-suggestions) | Hides the card in chats that suggests to merge the chat with another one. Chats can still be merged by hand. |  |
| [Hide rating and update popups](#hide-rating-and-update-popups) | Hides the "Rate Beeper" and Google Play update popups in the inbox. Popups about sync, verification and the recovery code are kept. |  |
| [Hide transcribe button](#hide-transcribe-button) | Hides the transcribe button below voice messages in chats. Existing transcriptions and auto-transcribe are not changed. |  |
| [Inbox order option](#inbox-order-option) | Adds an "Oldest first" item to the menu of the inbox title. When it is on, the main inbox shows the oldest chats first. Pinned chats and the other spaces keep their order. |  |

</details>

<!-- PATCHES_END -->

## Development

1. Set up a GitHub personal access token with the `read:packages` scope, as the
   [patcher setup guide](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_1_setup.md#-prepare-the-environment) describes.
   The Morphe libraries come from GitHub Packages.
2. Build the patch bundle with `./gradlew :patches:buildAndroid`.
   The bundle is at `patches/build/libs/patches-*.mpp`.
3. Apply the bundle with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop), or load it in Morphe Manager.

Releases are made by `release.yml` with semantic-release. Use [conventional commit](https://www.conventionalcommits.org) messages:
`feat:` and `fix:` make a new release, and `chore:` does not.

The "Disable telemetry" and "Hide rating and update popups" patches were written after looking at the Beeper patches in
[zee-morphe-patches](https://github.com/zahid450/zee-morphe-patches) (GPLv3).

This project is based on the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).
It is not part of the Morphe project.
