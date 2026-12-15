# 🛍️ Menzac Patches

[![Latest Release](https://img.shields.io/github/v/release/mmenzyns/morphe-patches?color=00A651&logo=github&label=Release)](https://github.com/mmenzyns/morphe-patches/releases)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Compatible App](https://img.shields.io/badge/App-Alza.cz%20%2F%20Alza.sk-00A651.svg)](https://play.google.com/store/apps/details?id=cz.alza.eshop)
[![Powered by](https://img.shields.io/badge/Powered%20by-Hlídač%20shopů%20%26%20FxAlza-FF5E00.svg)](https://www.hlidacshopu.cz/)

Custom [Morphe](https://github.com/MorpheApp) patch bundle with two sets of patches:

- **Alza (CZ / SK)** — price history, benefit prices, and smart link sharing for the official **Alza** Android app (`cz.alza.eshop`).
- **PeptIQ** — a small patch for the **PeptIQ** Android app (paywall skip).

---

## Alza — Features & Included Patches

### 1. 📈 Alza Hlídač shopů Price History (CZ / SK)
- **Native price history chart (Hlídač shopů)**: Inserts a hardware-accelerated interactive chart of the last 365 days of price history directly into the product detail.
- **Real discount calculation (EU Omnibus Directive)**: Reveals artificially inflated original prices and computes the actual discount from the lowest price in the 30 days before the promotion.
- **3 display modes in settings**:
  - **Off**: The chart is completely hidden and Alza's original layout is shown.
  - **Large**: A large interactive chart under the price tag with a collapse option.
  - **Compact**: Replaces the installment offer (HomeCredit) with an elegant mini-chart right next to the price tag with precise alignment.

---

### 2. 🏷️ Alza Benefit Prices (CZ / SK)
- **Loyalty and partner price comparator**: Displays a button with a price label (e.g. *GOLD: 3 199 Kč* or *Same price*) in the product detail and opens a dialog with a complete table of all tiers:
  - **Gold, Silver, ISIC, Bronze, B2B and Basic**.
- **Smart price-tier grouping**: Automatically merges tiers with the same price (e.g. *Gold + Silver* or *OTHERS*) for maximum clarity.
- **Automatic promo accounting**: Supports **AlzaPlus+**, discount coupons, cashback and trade-in bonus with interactive toggles right in the dialog.
- **One-click copying**:
  - *Copy offer*: Copies a complete structured overview of all tier prices with a link.
  - *Copy link*: Copies the clean product URL (or FxAlza link).

---

### 3. 🔗 Alza Smart Link Sharing (FxAlza & Clean) (CZ / SK)
- **FxAlza link support (`fxalza.cz` / `sk.fxalza.cz`)**:
  - Rewrites shared and copied links from `alza.cz` to `fxalza.cz` (or `sk.fxalza.cz`), which creates beautiful rich previews (embeds with photo and current price) on Discord, Telegram, WhatsApp and other networks.
- **Promotional text removal (Clean links)**:
  - Automatically removes the annoying promotional text `Odesláno z aplikace Alza: ... A s členstvím AlzaPlus+ ti to doručí zdarma...` when sharing and copying.
- **Independently configurable**: Both options can be toggled separately in the app settings.
- **AlzaPlus+ code window**: The preview in the share sheet matches the actually sent text, and the window can be re-enabled in settings even after choosing "Don't ask again".

---

### 4. ✨ Small tweaks
- **Hide Alzee assistant**: Optionally hides the floating AI assistant bubble.
- **Faster animations**: Speeds up in-app animations, e.g. opening products (2×, 4× or off).
- **No seasonal splash screen**: Optionally skips the Christmas splash that delays app startup.

---

## ⚙️ In-App Settings

All features can be configured directly in the Alza app under **Menu → Settings and security**:
- **Chart mode toggle**: A three-state segmented control (*Off* / *Large* / *Compact*).
- **Alza price list button**: Option to hide/show the button in the product detail.
- **Links via fxalza.cz**: Toggle for enabling rich preview link generation.
- **Clean links when sharing**: Toggle for removing the "Odesláno z aplikace Alza" text.
- **Offer AlzaPlus+ code sharing**, **Hide Alzee assistant**, **Animation speed** and **Skip Christmas splash** (all off by default, matching Alza's original behavior).

---

## 📲 How to Use

### 1. Add the source

Tap the button below on your Android device to add this repository to **Morphe Manager**:

<a href="https://morphe.software/add-source?github=mmenzyns/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or add the URL manually in **Morphe Manager** (`Settings → Sources → Add Source`):
```
https://github.com/mmenzyns/morphe-patches
```

### 2. Apply patches to Alza

1. In Morphe Manager, select the **Alza** app (`cz.alza.eshop`).
2. Select a supported version (see the table below).
3. All patches are enabled by default (or pick only the ones you prefer).
4. Tap **Patch** and install the created APK.

---

## PeptIQ

A small patch for the **PeptIQ** Android app (paywall skip).

---

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.12.2](https://github.com/mmenzyns/morphe-patches/releases/tag/v1.12.2)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;9 patches total
<details open>
<summary>📦 Alza&nbsp;&nbsp;•&nbsp;&nbsp;6 patches</summary>
<br>

**Package name:** `cz.alza.eshop`

**🎯 Supported versions:**

| 2026.25.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Alza Benefit Prices (CZ / SK)](#alza-benefit-prices-cz-sk) | Displays benefit prices and tiers (Gold, Silver, ISIC, Bronze, B2B, Basic) with active promotions and coupons in product detail screen for Czech Republic and Slovakia. |  |
| [Alza Fix Links After Restore (CZ / SK)](#alza-fix-links-after-restore-cz-sk) | Opens the linked product when Alza is restored after Android stopped it in the background. Without the fix Alza shows the screen it was on before and ignores the link. |  |
| [Alza Hide Alzee Assistant (CZ / SK)](#alza-hide-alzee-assistant-cz-sk) | Adds a setting to hide the floating Alzee AI assistant bubble. Off by default; turn it on in Menu settings. |  |
| [Alza Hlídač shopů Price History (CZ / SK)](#alza-hl-da-shop-price-history-cz-sk) | Displays inline price history chart from Hlídač shopů in product detail screen for Czech Republic and Slovakia (alza.cz / alza.sk). Includes compact/large mode replacing HomeCredit installments and settings in Menu. |  |
| [Alza Smart Link Sharing (FxAlza & Clean) (CZ / SK)](#alza-smart-link-sharing-fxalza-clean-cz-sk) | Enhances shared and copied Alza product links: enables fxalza.cz (or sk.fxalza.cz) domain for rich embeds on Discord and social media, and removes the 'Odesláno z aplikace Alza' promotional text. Configurable in Menu settings. |  |
| [Alza Startup & Animation Tweaks (CZ / SK)](#alza-startup-animation-tweaks-cz-sk) | Adds settings to skip the seasonal (Christmas) splash screen and to speed up in-app animations such as opening products. Both are off by default; configure in Menu settings. |  |

</details>

<details open>
<summary>📦 PeptIQ&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**Package name:** `com.krischase.peptiq`

**🎯 Supported versions:**

| 1.0.88 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [PeptIQ Bypass Paywall](#peptiq-bypass-paywall) | Skips PeptIQ's onboarding paywall and premium gates by patching the Hermes bundle. |  |
| [PeptIQ Bypass Play License Check](#peptiq-bypass-play-license-check) | Disables the PairIP/Play licensing check so PeptIQ runs when installed outside the Play Store. |  |
| [PeptIQ Disable OTA Updates](#peptiq-disable-ota-updates) | Disables Expo OTA updates so PeptIQ keeps the patched embedded bundle. |  |

</details>

<!-- PATCHES_END -->

---

## 🛠️ Local build

Compile and create the `.mpp` bundle:

```bash
# Build the Android patch bundle (.mpp)
./gradlew :patches:buildAndroid --no-daemon
```

The resulting `.mpp` file is located at:
```
patches/build/libs/patches-*.mpp
```

---

## 📜 License & Credits

- Price history data and methodology: [Hlídač shopů](https://www.hlidacshopu.cz/) (TopMonks, Apify, Keboola).
- Benefit price calculation and display (Gold, Silver, ISIC, Bronze, B2B, Basic): adapted from the [Alza Benefit Prices](https://github.com/DeRus0/Alza-Benefit-Prices) userscript by [DeRus0](https://github.com/DeRus0).
- Link preview service: [fxalza.cz](https://fxalza.cz/).
- Patch and extension development: [Mark Menzynski](https://github.com/mmenzyns), with AI assistance from Google Gemini (earlier development) and Anthropic Claude (current development).
- Licensed under the [GNU General Public License v3.0](LICENSE).
