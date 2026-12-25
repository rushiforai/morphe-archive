# Supported apps — main branch

This page records the functional target scope and the verification evidence documented for the promoted stable branch.

| App | Android package ID | Patch | Available | Working well |
|---|---|---|:---:|:---:|
| Instagram | `com.instagram.android` | AMOLED theme | 🟢 ✓ | 🟢 ✓ |
| Instagram | `com.instagram.android` | Add Mods menu | 🟢 ✓ | 🟢 ✓ |
| Instagram | `com.instagram.android` | Change channel name | 🟢 ✓ | 🟢 ✓ |
| Instagram | `com.instagram.android` | Clone package | 🟢 ✓ | 🟢 ✓ |
| Instagram | `com.instagram.android` | Save Instants to gallery | 🟢 ✓ | 🟢 ✓ |
| Instagram | `com.instagram.android` | Remove ads | 🟢 ✓ | 🟢 ✓ |
| Instagram | `com.instagram.android` | Remove snooze warning | 🟢 ✓ | 🟢 ✓ |
| Instagram | `com.instagram.android` | Unlock developer options | 🟢 ✓ | 🟢 ✓ |
| Instagram | `com.instagram.android` | Upload Instants from Gallery | 🟢 ✓ | 🟢 ✓ |
| Instagram Instants | `com.instagram.moonshot` | Instants Mod | 🟢 ✓ | 🔴 ✗ |
| Threads | — | — | 🚧 Under development | — |

Edits is not currently included in this stable release line.

## Instagram

The Instagram target includes the developer-options/MobileConfig runtime path, Mods menu extension, theme and channel-label modifications, ad-pod suppression, snooze-warning removal, and a selectable gallery-upload patch for the Instants camera inside the main Instagram app.

The runtime writer installs the bundled configuration to:

```text
<filesDir>/mobileconfig/mc_overrides.json
```

The app-private path is intentional: the previous removable-storage/SAF design was removed because the extension's dex-only merge does not deliver the host app's assets to the target app.

The **Upload Instants from Gallery** patch explicitly targets `com.instagram.android`. It adds gallery selection to Instagram's built-in Instants camera. It is separate from the **Instants Mod** patch, which targets `com.instagram.moonshot`.

The **Clone package** patch (ported from the beta line) renames the package (default `com.metapaches.insta`), app name (default `insta by meta`) and optionally the launcher icon so the patched app can install beside the original; disabling "install beside original" keeps `com.instagram.android` and replaces the installed app. Harness-verified on 461.0.0.0.65 (output APK carries the new package name and label).

The **Save Instants to gallery** patch (ported from the beta line) adds a "Save to gallery" row to the Instants viewer menu. Instagram 461 removed the `Media`/`MediaExtKt` types the beta patch anchored on, so discovery and the extension runtime were adapted to the generated media model: the saved image is the largest `ExtendedImageUrl` candidate (not the small display image), and videos resolve through the view-model helper or an `.mp4` URL found on the model. Harness-verified on 461.0.0.0.65; device confirmation pending. The beta backup-export menu (Mods menu → Misc → Import/export backup) is included as well.

Instagram builds are distributed as split bundles: the compatibility declaration prefers the APKM file type (base APK plus arch/dpi config splits) because the base APK alone carries no native libraries - patching only the base would lose every `.so` in the arm64 split. A single standalone APK is still accepted. Instagram `461.0.0.0.65` is declared as a target and harness-verified (all patches apply to its `base.apk`, patched DEX passes dexdump verification, no new hierarchy issues over stock); device confirmation for 461 is still pending.

## Instagram Instants

The Instants Mod is a port of the functional parts of [Wagg13Patch_Morphe](https://github.com/WaggBR/Wagg13Patch_Morphe) (GPL-3). It adds a gallery picker to the camera flow and a save-to-gallery action for friends' Instants. The patch declares a version-agnostic target, but the documented harness check against 455.0.0.55.95 is not a guarantee for future releases. Device verification remains pending in the project notes.

## Verification terminology

- **Declared:** Morphe metadata registers the package/target.
- **Harness verified:** the project's APK-oriented build/test harness completed for the recorded input.
- **Device confirmed:** the behavior was observed on a physical device and exact app build.

Do not promote a feature from one evidence level to another without new test results. See [feature-status.md](feature-status.md) and [implementation-plan.md](implementation-plan.md).
