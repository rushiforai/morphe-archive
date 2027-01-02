# Bino Morphe Patch

**Bino Morphe Patch** is an open-source collection of custom [Morphe](https://morphe.software/) patches for Android apps written in Kotlin by [binolus](https://github.com/binolus). Add one repository source in Morphe Manager to remove paywalls and ads, unlock premium features, disable analytics, and restore Google Sign-In via MicroG-RE across supported Android APKs and XAPKs under GPL-3.0.

- **Official Page**: https://binolus.loc.cc/bino-morphe-patch/
- **Latest Release (`.mpp`)**: https://github.com/binolus/bino-morphe-patch/releases/latest
- **More Projects**: https://binolus.loc.cc/

## Add Source to Morphe Manager

In **Morphe Manager**, add this repository URL as a patch source:

```text
https://github.com/binolus/bino-morphe-patch
```

<a href="https://morphe.software/add-source?github=binolus/bino-morphe-patch">
  <img src=".github/assets/add-to-morphe.svg" alt="Add Bino Morphe Patch repository source directly to Morphe Manager" height="48">
</a>

Or download the latest compiled `.mpp` bundle directly from [GitHub Releases](https://github.com/binolus/bino-morphe-patch/releases/latest) and import it manually.

## Supported Apps & Patches

| App | Package Name | Target Version | Included Patches |
| :--- | :--- | :--- | :--- |
| **Badminton 27** | `com.projecthibiya.badminton` | `1.2.1` (XAPK) | Remove paywall and ads; Google login via MicroG-RE |
| **Yoga for Weight Loss** | `yogaworkout.dailyyoga.go.weightloss.loseweight` | `1.10.9`, `1.10.8` (APK) | Unlock Premium; Bypass certificate & native signature checks; Google login via MicroG-RE |
| **Lose Weight App for Men** | `menloseweight.loseweightappformen.weightlossformen` | `2.4.45` (XAPK) | Unlock Premium; Bypass certificate & native signature checks; Google login via MicroG-RE |
| **Warung Life Simulator** | `com.neopawstudio.warunglife` | `2.0` (APK) | Clone; Instant ad rewards; Legendary fish chance; Google login via MicroG-RE; Disable analytics; Skip intro; Warga Peduli status (local) |

More supported apps and patch updates are added over time.

## Technical Specifications

| Attribute | Details |
| :--- | :--- |
| **Platform** | Android (Morphe Manager / `.mpp` bundle) |
| **Language** | Kotlin (Android Gradle) |
| **Google Sign-In** | MicroG-RE (`app.revanced.android.gms` & `app.morphe.android.gms`) |
| **License** | GNU General Public License v3.0 ([LICENSE](LICENSE)) |

## Build from Source

### Compile `.mpp` Bundle

```bash
./gradlew buildAndroid
```

Output: `patches/build/libs/patches-*.mpp` (contains `classes.dex`, required by Morphe Manager).

### Regenerate Patch Manifest

```bash
./gradlew generatePatchesList
```

## Notes

- Base APKs and XAPKs are **not** distributed in this repository.
- When installing split APKs manually outside Morphe Manager, re-sign all split files with the same keystore.

## License

Released under **GNU GPLv3** ([LICENSE](LICENSE)).
