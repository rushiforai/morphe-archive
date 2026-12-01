# Messages Patches

An independent patch bundle for Google Messages that can be loaded in [Morphe Manager](https://morphe.software/) or [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop).

| Patch | Behavior |
| --- | --- |
| Customize quick reactions | Set the first five long-press reaction shortcuts. The full emoji picker is still available, and Google Messages uses its normal reaction action when you tap a shortcut. |
| Hide Always snoozed banner | Hides the banner inside indefinitely snoozed individual and group chats. Use chat details to stop snoozing. Timed snoozes still show their usual banner. |

## Supported build

- Package `com.google.android.apps.messaging`
- Version `messages.android_20261113_00_RC00.phone_samsung_dynamic` (329290900)
- [Matching standalone APK on APKMirror](https://www.apkmirror.com/apk/google-inc/messenger-google-inc/google-messages-20261113_00_rc00-release/google-messages-messages-android_20261113_00_rc00-phone_samsung_dynamic-2-android-apk-download/)

## Use the bundle

1. In Morphe Manager, open **Sources → + → Remote** and enter `https://github.com/BryceKrispy9/messages-patches`. Alternatively, import the `.mpp` from [Releases](https://github.com/BryceKrispy9/messages-patches/releases) as a local source.
2. Select the matching stock APK and enable either or both patches.
3. To customize reactions, enter one distinct emoji in each slot, counting from the left. Edit the options and run the patch again whenever you want a different row.

Morphe's signing key differs from Google's, so Android can block a regular install over the existing Messages app. A Google Messages copy preinstalled as a system app can also block a standard install of the patched package. Test installation and RCS on a spare device before relying on this build for daily messaging.

## Verification

The patches were applied to the matching stock APK with Morphe Desktop 2.4.0. The output APK signature and the modified DEX instructions were checked. On-device UI behavior and RCS setup are pending verification.

## Build from source

With JDK 21, run `./gradlew bundle` or `.\gradlew.bat bundle` on Windows. The output is `build/libs/patches-0.1.0.mpp`. Gradle downloads and verifies the Morphe Desktop tooling used to compile the patches. You can build the bundle without a Google Messages APK.

Licensed under GPL-3.0. Google Messages is a product of Google LLC.
