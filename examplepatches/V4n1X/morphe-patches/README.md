# 🍃 V4n1X Patches

Android patches for [Morphe](https://morphe.software).

**[Add to Morphe](https://morphe.software/add-source?github=V4n1X/morphe-patches)**

To add the source manually, use `https://github.com/V4n1X/morphe-patches` under **Morphe Manager → Sources**.

## Available patches

<!-- PATCHES_START -->
**Bundle:** [v1.8.1](https://github.com/V4n1X/morphe-patches/releases/tag/v1.8.1) · 15 patches

| App | Supported versions | Patches |
| --- | --- | --- |
| **ABRP** | 🧪 `8.0.3` | Allow custom Android Auto hosts<br>Developer role selector<br>Disable analytics collection<br>Disable expo-updates<br>Force dark theme<br>Unlock Premium |
| **Chargeprice** | `4.5.1`<br>`4.5.2` | Disable analytics and Crashlytics<br>Unlock Premium features |
| **Native Camera** | `1.4.8` | Unlock Native Camera Pro |
| **Parcello** | 🧪 `2.2.20` | Disable ads |
| **SoundCloud** | `2026.11.02-release`<br>`2026.08.26-release`<br>🧪 `2026.09.23-release`<br>`2026.11.20-release` | AMOLED dark theme<br>Disable analytics<br>Disable consent popup<br>Enable SoundCloud Go<br>Material You dynamic theme |

🧪 Experimental support.
<!-- PATCHES_END -->

See the [patch catalog](patches-list.json) for descriptions, per-patch compatibility, and options.

### ABRP Developer role selector options

The optional experimental **Developer role selector** patch adds a **Developer / Role** dropdown to ABRP's Developer options:

| Option | Meaning |
| --- | --- |
| `Default` | Uses the signed-in account's ABRP roles (no local override). |
| `premium` | Grants ABRP's Premium role (`isPremiumUserSelector`). |
| `admin` | ABRP also treats the admin role as Premium. |
| `a5` | Shows ABRP 5 features (`showAbrp5FeatureSelector`). |
| `tester` | Enables the tester role (`isTesterUserSelector`). |
| `devel` | Enables developer role UI (`hasDeveloperRoleSelector` / `isDeveloperUserSelector`). |
| `auto` | Enables the auto-tester role (`isAutoTesterUserSelector`). |
| `referral` | Enables referral features (`isReferralUserSelector`). |

The selected override applies to the current app process and resets to `Default` on a cold start. While the patch is enabled, route plan requests omit `developerSettings` for all accounts (including server-side developers), so selecting `devel` does not break ABRP's planner.

## ⚖️ Disclaimer

This project is provided for **educational purposes only**. The patches are intended to help developers
understand Android bytecode modification and the Morphe patching framework.

- **No affiliation** — This project is not affiliated with, endorsed by, or connected to any of the patched applications or their developers.
- **No warranty** — These patches are provided "as is" without warranty of any kind. Use at your own risk.
- **Terms of Service** — Using modified versions of applications may violate their Terms of Service. It is your responsibility to review and comply with applicable terms.
- **No redistribution** — The patched APK files should not be redistributed. These patches are meant to be applied by end users to their own legally obtained APKs.
- **Fair use** — These patches are developed through independent reverse engineering for interoperability and personal use, consistent with fair use principles.

The author assumes no liability for any consequences resulting from the use of these patches.

## 🙏 Credits

Based on patches from:

- [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches) — AMOLED dark theme, analytics/telemetry patch
- [kondratjev/morphe-patches](https://github.com/kondratjev/morphe-patches) — Enable SoundCloud Go, consent popup & analytics patches
- [johninnld/nl-morphe-patches](https://gitlab.com/johninnld/nl-morphe-patches) — SoundCloud Go reference implementation, ad-config handling and plan-transition hooks; ABRP Android Auto host and automotive premium references
- [nullroute3/morphe-patches](https://github.com/nullroute3/morphe-patches) — ABRP Hermes bytecode premium unlock, expo-updates and analytics manifest patches
- [WaggBR/Wagg13Patch_Morphe](https://github.com/WaggBR/Wagg13Patch_Morphe) and [heval99/Heval-Morphe-Patches](https://github.com/heval99/Heval-Morphe-Patches) — Native Camera premium and PairIP license-check reference implementations

Built on the official [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template).

## 🛠️ Building

```sh
./gradlew buildAndroid
```

The built `.mpp` file will be at `patches/build/libs/`.
Use **JDK 21**, as in CI. The Morphe dependency registry requires `gpr.user` / `gpr.key`
Gradle properties or the `GITHUB_ACTOR` / `GITHUB_TOKEN` environment variables.

## 📜 License

V4n1X Patches are licensed under the [GNU General Public License v3.0](LICENSE)
