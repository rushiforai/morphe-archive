<div align="center">

# Tabby Patches

**Community Morphe patches for Hungarian Android apps.**

🇭🇺 Made for everyday use in Hungary — cleaner interfaces, AMOLED themes, privacy controls and quality-of-life improvements.

[![Release](https://img.shields.io/github/v/release/TabbyEgg/tabby-patches?label=Release&color=blue)](https://github.com/TabbyEgg/tabby-patches/releases/latest)
[![Supported apps](https://img.shields.io/badge/Apps-2-red)](#supported-apps)
[![Patches](https://img.shields.io/badge/Patches-12-brightgreen)](#available-patches)
[![Issues](https://img.shields.io/github/issues/TabbyEgg/tabby-patches)](https://github.com/TabbyEgg/tabby-patches/issues)

[![Add to Morphe](https://img.shields.io/badge/Add%20to%20Morphe-7C4DFF?style=for-the-badge)](https://morphe.software/add-source?github=TabbyEgg/tabby-patches&name=Tabby%20Patches)

[Download latest release](https://github.com/TabbyEgg/tabby-patches/releases/latest) · [Report an issue](https://github.com/TabbyEgg/tabby-patches/issues) · [Morphe Manager](https://github.com/MorpheApp/morphe-manager)

</div>

## About

Tabby Patches is an independent patch bundle for [Morphe Manager](https://github.com/MorpheApp/morphe-manager), focused on Android apps used in Hungary. It aims to improve the everyday experience without replacing the apps' core functionality.

## Supported apps

Compatibility for **v1.1.6**:

| Application | Package name | Supported version | Patches |
| --- | --- | --- | ---: |
| Burger King Magyarország | `com.expremio.burgerking` | `6.0.784` (ARM64) | 9 |
| MySPAR Hungary | `hu.spar.mobile` | `7.15.0` | 3 |

Use the listed app versions. Newer or older versions may not be compatible, even if Morphe allows patching them.

## Installation

### Recommended: Add directly to Morphe

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases/latest).
2. On your Android device, tap [**Add Tabby Patches to Morphe**](https://morphe.software/add-source?github=TabbyEgg/tabby-patches&name=Tabby%20Patches) and confirm.
3. Select a supported app and provide its original APK at the compatible version.
4. Review the patches and their options, then patch and install the app.

### Manual remote source

In Morphe Manager, open **Sources → + → Remote**, then paste:

```text
https://github.com/TabbyEgg/tabby-patches
```

If repository discovery fails, try the direct manifest URL:

```text
https://raw.githubusercontent.com/TabbyEgg/tabby-patches/main/patches-bundle.json
```

### Local installation

Download the `.mpp` file from [GitHub Releases](https://github.com/TabbyEgg/tabby-patches/releases/latest), open **Sources → + → Local**, and select the downloaded bundle. Local bundles must be updated manually.

> Patched APKs may use a different signing key from the original app. Android may require uninstalling the original before installation, which can remove locally stored data. Back up anything important and make sure you can sign in again.

## Available patches

### 🍔 Burger King Magyarország

| Patch | Description |
| --- | --- |
| AMOLED dark mode | Black main backgrounds and charcoal surfaces in dark mode. |
| Automatically open Spice up your order | Opens available BK Bonus choices on the product page while keeping the existing choice controls. |
| Clean up Home and put Coupons first | Removes the top promotional carousel and Last Order card, with configurable Home tile order. |
| Coupon sorting | Sorts coupons by nearest expiration within each group, or retains the original app order. |
| Disable carousel autoplay | Stops automatic carousel movement while retaining manual navigation. |
| Plain startup screen | Replaces promotional startup artwork with a solid background in both themes. |
| Reduce analytics and diagnostics | Disables mParticle analytics and batch uploads, Firebase Sessions and selected Firebase and Meta diagnostics, and Google Advertising ID retrieval. |
| Shorten screen animations | Reduces Flutter animation-controller durations by half. |
| Whole-number crown badge | Hides fractional crown digits without rounding up. |

All nine Burger King patches are enabled by default in v1.1.6. The native patches target ARM64.

<details>
<summary><b>Configurable Burger King patch options</b></summary>

| Option | Choices | Default |
| --- | --- | --- |
| Home tile order | Coupons first; Have you tried? then Coupons; Original tile order | Coupons first |
| Coupon sort order | Default (original app order); Expiring soon | Expiring soon |

</details>

### 🛒 MySPAR Hungary

| Patch | Description | Default |
| --- | --- | --- |
| MySPAR AMOLED dark mode | Black backgrounds and dark cards on Home and the coupon list, including when Android is in light mode. | On |
| MySPAR telemetry controls | Disables selected app analytics, Firebase collection, Facebook automatic events and advertising ID access. | On |
| Auto activate MySPAR coupons | Attempts to activate eligible standard coupons when the signed-in coupon list loads. | Off |

> Automatic coupon activation is opt-in. It uses existing eligible coupons and does not create discounts or change coupon eligibility. Activation remains subject to the app's normal rules and server responses. If you experience sign-in or coupon-list issues, disable this patch and try again.

The themes and other modifications may not cover every screen. Telemetry controls are limited to the targeted components and are not a guarantee of zero data collection.

## Updates

For remote sources, open **Sources**, find Tabby Patches and tap **Update** to check for a new bundle. Repatch your app with the updated bundle when appropriate. Keep the supported app version in mind before upgrading the original app.

See the [release notes](https://github.com/TabbyEgg/tabby-patches/releases) for changes and compatibility updates.

## Reporting issues and requesting patches

Please use [GitHub Issues](https://github.com/TabbyEgg/tabby-patches/issues) for bugs, suggestions and requests for additional Hungarian apps.

When reporting a problem, include:

- App name and exact version
- Tabby Patches and Morphe Manager versions
- Device model and Android version
- Enabled patches and selected options
- Steps to reproduce, screenshots or relevant logs

Remove account details, coupon codes, authentication tokens and other private information from logs or screenshots before posting.

## Repository structure

| File or directory | Purpose |
| --- | --- |
| `patches-bundle.json` | Remote bundle metadata and download location |
| `patches-list.json` | Patch catalogue for Morphe community discovery |
| `source/bkhu/privacy/` | Burger King telemetry patch implementation |
| `source/myspar/` | MySPAR patch implementation |
| [Releases](https://github.com/TabbyEgg/tabby-patches/releases) | Compiled `.mpp` bundles |

The remaining Burger King patches are distributed as compiled components of the release bundle.

## Credits and disclaimer

- [Morphe](https://github.com/MorpheApp) — the patching ecosystem and manager.
- [TabbyEgg](https://github.com/TabbyEgg) — Tabby Patches maintainer.

Tabby Patches is an unofficial, independently maintained project. It is not affiliated with or endorsed by Morphe, Burger King or SPAR. The original apps, trademarks and services belong to their respective owners. No original or pre-patched APKs are distributed here.

Use these patches at your own discretion. App updates, service changes and device differences may affect compatibility.

---

<div align="center">

If you find Tabby Patches useful, consider starring the repository. ⭐

</div>
