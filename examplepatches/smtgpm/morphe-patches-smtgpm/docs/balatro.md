# Balatro on Android

These patches support **[AN1](https://an1.com/7388-balatro-apk.html) and [APKVision](https://apkvision.org/games/strategy/balatro-116978/download/v1.9-apk/) 1.9, build 48 (ARM64)**. The [Play Store experiment](#play-store-experiment) uses separate patches.
Check your file against the [tested APK hashes](balatro-cleanup.md). Cleanup removes known additions but cannot guarantee a third-party APK is safe.

## Play Store experiment

**Startup failed on the Android 14 x86_64 emulator with ARM64 translation. Do not uninstall the purchased app.**
The original four splits passed the signature check and started GameActivity. The merged Pokermon APK
and a control set of re-signed splits without mods both crashed with SIGSEGV at the same address
before GameActivity started. This isolates the failure to the signing change on this emulator.
It does not establish which native component crashed or how a physical device would behave.

The experimental target accepts Play Store **1.8, build 47, ARM64**. It changes Lua and assets only.
Morphe merges the splits and signs the result with a different key. The original licensing code
remains active and may reject the install. **Keep the purchased app installed.** Test the result
on a disposable emulator without personal data. It cannot update the purchased app in place.

From a directory containing the extracted APKs from a single installation, run:

```sh
zip -0 ../balatro-play-1.8.apkm base.apk split_config.*.apk
```

Open the APKM in Morphe with the local patch bundle. Select **In-game mods (Play Store)**,
**Skip intro animation (Play Store)** or **Pokermon (Play Store)**. All three are opt-in.
Pokermon includes the mods catalog. Relaunch the app manually after switching Pokermon modes.
The repack cleanup and offline sandbox do not apply. This build retains network access.

## Repack setup

1. Back up your progress before replacing an installation. Uninstalling can erase local saves.
2. In [Morphe Manager](../README.md), select your APK. Keep **Remove potential malicious code (AN1 or APKVision)** and **Offline sandbox** enabled. Cleanup alone leaves internet access on.
3. Select **In-game mods**. Leave **Skip intro animation** on if you want to go straight to the menu.
4. For Pokémon cards, also select **Pokermon**. Morphe downloads and verifies about 55 MB the first time. No ZIP selection is needed.
5. Patch and install. All catalog entries start switched off.

## In-game mods

Tap **Mods** on the title screen or **Options → Settings → Mods** during a run.
Choose a category, tap a mod and turn on **Enable**. Green means on. Blue means off.
**Back** returns to the same category. You can combine mods and change them without patching again.

[All 17 mods and their settings](balatro-mods.md#individual-mods) · [Screenshots](balatro-mods.md#screenshots)

![Balatro Mods menu with category filters](balatro/catalog.png)

| To try | Where to go |
|---|---|
| Hand labels, suit badges or scoring speed | **Quality of life** |
| Pick your first shop Joker or hold cards between shops | **Gameplay** |
| Unlock a challenge or change starting money and slots | **Cheats** |
| Add a Grove Pack to new runs | **Cards & packs → [Pocket Grove](balatro-mods.md#pocket-grove) → New runs** |
| Switch to Pokémon cards | **Cards & packs → [Pokermon](balatro-mods.md#pokermon) → Enable**, then close the menu |

## Saves and restarts

- **Offline sandbox** keeps saves on your device. Google sign-in and cloud sync are disabled.
- **Easy Mode**, **Extra Slots**, **Choose First Shop Joker** and **Pocket Grove** apply to new runs.
- **Unlocks** persist after you switch the mod off. **Unlock All** permanently disables achievements for that profile after confirmation.
- **Pokermon** uses separate profiles. Switch back to resume your normal run. Switch modes from the title screen for an immediate reload. During a run, the change waits until the next launch.

Missing Pokermon? Check that you selected its separate patch in Manager. [Pokermon setup and troubleshooting](../tools/pokermon/README.md)

[Technical notes and cleanup checks](balatro-cleanup.md) · [Earlier AN1 audit](balatro-security-audit.md)
