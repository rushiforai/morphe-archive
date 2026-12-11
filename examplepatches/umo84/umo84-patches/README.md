<h1 align="center">🧩 umo84 Patches</h1>

<p align="center"><strong>A collection of Android app patches for <a href="https://morphe.software">Morphe</a>.</strong></p>

<!-- BADGES_START -->
<p align="center">
  <a href="https://github.com/umo84/umo84-patches/releases/latest"><img src="https://img.shields.io/github/v/release/umo84/umo84-patches?label=RELEASE&style=flat-square&color=D4A72C" alt="Latest release"></a>
  <img src="https://img.shields.io/github/downloads/umo84/umo84-patches/latest/total?label=DOWNLOADS&style=flat-square&color=2F80ED" alt="Downloads">
  <img src="https://img.shields.io/github/last-commit/umo84/umo84-patches?label=UPDATED&style=flat-square&color=42B85A" alt="Updated">
</p>

<p align="center">
  <a href="https://github.com/umo84/umo84-patches/stargazers"><img src="https://img.shields.io/github/stars/umo84/umo84-patches?label=STARS&style=flat-square&color=D4A72C" alt="Stars"></a>
  <img src="https://img.shields.io/badge/PATCHES-16-D05A9B?style=flat-square" alt="Patches">
</p>

<p align="center">
  <a href="https://github.com/umo84/umo84-patches/actions/workflows/build-test-mpp.yml"><img src="https://img.shields.io/github/actions/workflow/status/umo84/umo84-patches/build-test-mpp.yml?label=BUILD&style=flat-square" alt="Build status"></a>
  <a href="https://github.com/umo84/umo84-patches/blob/main/LICENSE"><img src="https://img.shields.io/badge/LICENSE-GPLv3-42B85A?style=flat-square" alt="GPLv3 license"></a>
</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=umo84/umo84-patches"><img src="https://img.shields.io/badge/MORPHE-ADD%20THIS%20SOURCE-18AEEB?style=flat-square" alt="Add this source to Morphe"></a>
</p>
<!-- BADGES_END -->

## ❓ About

I maintain these patches primarily for personal use, experimentation, compatibility testing, and development. The repository may expand with additional patches and supported applications over time.

**This is a modified version (fork) of [rahul9999xda/morphe-patches](https://github.com/rahul9999xda/morphe-patches)**, released under the same GPLv3 license. The original patch collection is the work of rahul9999xda and the contributors credited below. Changes made in this version include: Telegram 13.4.3 / 13.4.4 / 13.4.6 support (new fingerprints for all Telegram patches), a reworked Anti-delete patch, and helper tools for checking and updating the patches for new Telegram releases (`tools/dex-audit`, see `docs/UPDATING.md`). This project is independent and is not an official Morphe project.

Based on the Morphe patches ecosystem and prior Android patching work by ReVanced. Changes and their dates are recorded in the Git history.

## 🚀 How to use

Click the **ADD THIS SOURCE** button above to add these patches to Morphe.

Or manually add this repository URL as a patch source in Morphe:

```text
https://github.com/umo84/umo84-patches
```

## Releases

Releases and test builds are produced through the repository's configured build workflows. Use release artifacts appropriate to the purpose of the build and verify compatibility before regular use.

<!-- PATCHES_START -->
## 🩹 Patches list

> [v1.19.0](https://github.com/umo84/umo84-patches/releases/tag/v1.19.0) · `main` · **16 patches total**


<details>
<summary><strong>Telegram</strong> · 16 patches</summary>

🎯 **Supported versions:**

`13.3.1`

---

| 💊 Patch | 📜 Description |
| --- | --- |
| **Anti-delete messages** | Ignores incoming remote deletion updates while leaving the local delete action path intact. |
| **Anti-disappearing media** | Keeps secret media in local storage after viewing without disabling Telegram's media viewer or read-state setup. |
| **Anti-screenshot notification** | Blocks screenshot notifications from being sent to the other user. |
| **Bypass channel restrictions** | Allows opening and viewing content from restricted, sensitive, and copyright-restricted channels. |
| **Bypass content restrictions** | Allows saving and forwarding content from restricted channels, chats, and users. |
| **Bypass integrity check** | Spoofs certificate fingerprint and SafetyNet results so login works on patched APK. |
| **Disable auto-update** | Disables Telegram update availability, update-version storage and proxy sponsor-channel insertion. |
| **Disable channel switching** | Currently a compatibility-safe no-op: the channel-switch gesture target still needs a verified implementation. |
| **Disable telemetry and analytics** | Disables Firebase Analytics and Crashlytics collection where bundled and blocks app telemetry logging entry points. |
| **Download speed boost** | Increases download chunk size to 1 MB and max concurrent requests to 12. |
| **Hide Stories read status** | Prevents the client from processing and sending Stories read receipts. |
| **Hide typing indicator** | Blocks Telegram's controller-level sendTyping dispatch on audited Telegram/Web 13.2.2 and Plus 13.2.2.1 builds. |
| **Morphe Settings** | Adds Morphe Settings to Telegram Android and Telegram Web and initializes forwarding at startup. |
| **Remove ads** | Removes sponsored messages and video ads. On Telegram Plus also blocks current and legacy Plus ad-loader entry points. |
| **Unlock Premium** | Unlocks the local Premium entitlement gates and supported legacy Premium conveniences. |
| **Voice to music** | Plays voice notes through the music-player path while preserving Raise-to-Listen. |

</details>

<details>
<summary><strong>Telegram Plus</strong> · 15 patches</summary>

🎯 **Supported versions:**

`13.1.1.1`

---

| 💊 Patch | 📜 Description |
| --- | --- |
| **Anti-delete messages** | Ignores incoming remote deletion updates while leaving the local delete action path intact. |
| **Anti-disappearing media** | Keeps secret media in local storage after viewing without disabling Telegram's media viewer or read-state setup. |
| **Anti-screenshot notification** | Blocks screenshot notifications from being sent to the other user. |
| **Bypass channel restrictions** | Allows opening and viewing content from restricted, sensitive, and copyright-restricted channels. |
| **Bypass content restrictions** | Allows saving and forwarding content from restricted channels, chats, and users. |
| **Bypass integrity check** | Spoofs certificate fingerprint and SafetyNet results so login works on patched APK. |
| **Disable auto-update** | Disables Telegram update availability, update-version storage and proxy sponsor-channel insertion. |
| **Disable channel switching** | Currently a compatibility-safe no-op: the channel-switch gesture target still needs a verified implementation. |
| **Disable telemetry and analytics** | Disables Firebase Analytics and Crashlytics collection where bundled and blocks app telemetry logging entry points. |
| **Download speed boost** | Increases download chunk size to 1 MB and max concurrent requests to 12. |
| **Hide Stories read status** | Prevents the client from processing and sending Stories read receipts. |
| **Hide typing indicator** | Blocks Telegram's controller-level sendTyping dispatch on audited Telegram/Web 13.2.2 and Plus 13.2.2.1 builds. |
| **Remove ads** | Removes sponsored messages and video ads. On Telegram Plus also blocks current and legacy Plus ad-loader entry points. |
| **Unlock Premium** | Unlocks the local Premium entitlement gates and supported legacy Premium conveniences. |
| **Voice to music** | Plays voice notes through the music-player path while preserving Raise-to-Listen. |

</details>

<details>
<summary><strong>Telegram Web</strong> · 16 patches</summary>

🎯 **Supported versions:**

`13.3.1`

---

| 💊 Patch | 📜 Description |
| --- | --- |
| **Anti-delete messages** | Ignores incoming remote deletion updates while leaving the local delete action path intact. |
| **Anti-disappearing media** | Keeps secret media in local storage after viewing without disabling Telegram's media viewer or read-state setup. |
| **Anti-screenshot notification** | Blocks screenshot notifications from being sent to the other user. |
| **Bypass channel restrictions** | Allows opening and viewing content from restricted, sensitive, and copyright-restricted channels. |
| **Bypass content restrictions** | Allows saving and forwarding content from restricted channels, chats, and users. |
| **Bypass integrity check** | Spoofs certificate fingerprint and SafetyNet results so login works on patched APK. |
| **Disable auto-update** | Disables Telegram update availability, update-version storage and proxy sponsor-channel insertion. |
| **Disable channel switching** | Currently a compatibility-safe no-op: the channel-switch gesture target still needs a verified implementation. |
| **Disable telemetry and analytics** | Disables Firebase Analytics and Crashlytics collection where bundled and blocks app telemetry logging entry points. |
| **Download speed boost** | Increases download chunk size to 1 MB and max concurrent requests to 12. |
| **Hide Stories read status** | Prevents the client from processing and sending Stories read receipts. |
| **Hide typing indicator** | Blocks Telegram's controller-level sendTyping dispatch on audited Telegram/Web 13.2.2 and Plus 13.2.2.1 builds. |
| **Morphe Settings** | Adds Morphe Settings to Telegram Android and Telegram Web and initializes forwarding at startup. |
| **Remove ads** | Removes sponsored messages and video ads. On Telegram Plus also blocks current and legacy Plus ad-loader entry points. |
| **Unlock Premium** | Unlocks the local Premium entitlement gates and supported legacy Premium conveniences. |
| **Voice to music** | Plays voice notes through the music-player path while preserving Raise-to-Listen. |

</details>
<!-- PATCHES_END -->

## FAQ

### How do I use the patches?

Install [Morphe Manager](https://morphe.software), add a compatible patch source, and use the available patches when creating a patched APK.

### Which application versions are supported?

Compatibility depends on the patches and fingerprints maintained for each application version. A patch working on one version should not automatically be assumed to work on another.

### What APK version or format should I use?

Use a clean APK corresponding to a supported application build whenever possible. Prefer the appropriate architecture for the device and avoid already-modded or repacked APKs when testing patch compatibility.

### Why can a patched app behave differently from the original app?

Morphe patches modify application bytecode and the resulting application is re-signed. Features that depend on the original signing certificate, Google Play Services, server-side validation, remote configuration, or backend behaviour may not work the same way as in the unmodified application.

### Why can't every feature be modified?

Not every feature is controlled by client-side code. Server-side functionality, account permissions, remote configuration, and backend validation cannot necessarily be changed by an APK patch.

### Why does a patch work on one application build but not another?

Applications frequently change their internal classes, methods, instructions, and structure. A fingerprint that matches one version can stop matching after an update. Version-specific fingerprints and compatibility data may therefore be required.

### Where should I get APKs for testing?

Use clean APKs from reputable sources and verify that the package, version, architecture, and signing state are what you expect before patching.

### Is this repository affiliated with the applications being patched?

No. This repository is independent and is not affiliated with or endorsed by the developers or companies behind third-party applications that may be patched.

## Disclaimer

> **⚠️ Legal Notice**
>
> This project is provided for **personal, educational, research, and testing purposes**. The patches modify third-party applications and may change their behaviour or conflict with the terms of service of those applications.
>
> - This project is **not affiliated with, endorsed by, or sponsored by** the developers or companies behind third-party applications.
> - Use these patches **at your own risk**. The author is not responsible for data loss, account restrictions, application instability, device issues, or any other consequences resulting from their use.
> - Some patched functionality may depend on client-side implementation and may stop working when an application is updated.
> - Server-side functionality, account permissions, and remote services remain outside the control of this repository.
> - Users should respect the terms, licenses, copyrights, and applicable laws associated with the applications they modify.
> - Where appropriate, users are encouraged to support the original developers and services they use.

## ❤️ Credits

This repository would not be possible without the work of the projects and developers whose tools, research, and infrastructure make Android patching possible.

Thanks to:

- [rahul9999xda](https://github.com/rahul9999xda/morphe-patches) — original author of the patch collection this repository is based on
- [Morphe](https://github.com/MorpheApp/) — patching framework and ecosystem
- [ReVanced](https://github.com/ReVanced) — inspiration, tooling, and prior Android patching research
- Doom's Morphe Patches — original repository structure and patch references used as a starting point for this project
- Morphe and ReVanced contributors and the wider Android patching community
- Everyone who tests compatibility and provides useful technical feedback

## 📜 License

`umo84 Patches` is licensed under the [GNU General Public License v3.0](LICENSE).

The license applies to the original source code in this repository. Third-party applications, trademarks, source code, and other intellectual property referenced by the patches remain the property of their respective owners.

