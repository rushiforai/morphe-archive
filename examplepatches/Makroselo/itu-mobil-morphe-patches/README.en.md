# İTÜ Mobil Morphe Patches

**English** | **[Türkçe](README.md)**

Morphe patches for **İTÜ Mobil** (`com.v2.itumobil` v4.2.1).

## ❓ About

Community Morphe patches integrating İTÜ web services directly into İTÜ Mobil with quality-of-life improvements:

- **Webmail & Auto-Login (Remember Me):**
  - Persistent cookies and system Autofill support across WebViews so you don't have to sign in every time.
  - Optional **"Remember Me"** with **Android Keystore (AES-256-GCM)** encrypted storage for `girisv3.itu.edu.tr` and `webmail.itu.edu.tr` (automatically cleared on logout).
  - Auto-submit when filled via a password manager.
- **Kepler Auto Select Latest Semester:**
  - Automatically selects the latest semester in Kepler grade and course screens.
- **Kampüs Kart Integration:**
  - Tapping the Card Balance bar on Home or balance tile on Profile opens Kampüs Kart directly inside the app.
  - **Quick Top-Up (`+` / `=`):** One-tap buttons to add fixed amounts or top up to a target balance.
  - **Home `Fill Up` button & color indicators:** Defaults to `Threshold: 240 ₺ · Target: 840 ₺ · Meal: 60 ₺`, with automatic meal price detection from İTÜ Portal.
  - **Low balance notification:** Optional notification when your balance drops below the threshold (or below 1 meal price), with toggle inside `Edit`.
  - **Instant balance sync:** Updates the Home balance bar immediately after top-up without restarting the app.
  - **`Top up in Browser`:** Optional button to open Kampüs Kart in your default browser's Custom Tab (for browser-saved cards).
- **İTÜ Portal Integration:**
  - Replaces `İTÜ 250th Anniversary` with **İTÜ Portal** in the Drawer and Home `Add Shortcut` screen.
  - Long-press any card/link inside Portal to add custom sub-shortcuts (listed under **İTÜ Portal** or pinned to Home).
  - Opens **Sanal POS İşlemleri** directly inside the app instead of an external browser.

### How to use these patches

Click the button below, or manually add this repo url to [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases/latest): https://github.com/Makroselo/itu-mobil-morphe-patches

<a href="https://morphe.software/add-source?github=Makroselo/itu-mobil-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

> [!WARNING]
> **İTÜ Mobil's APK is not available online yet** — it will be added soon (e.g. via APKMirror). Until then, you must create your own single `.apk` from the Play Store app before patching (see **Getting the APK** below). Regular APK extractors cause `INSTALL_FAILED_MISSING_SPLIT`.

### Getting the APK
Play Store installs İTÜ Mobil as **split APKs**. Merge them into one file first:
1. Install and open [AntiSplit-M](https://github.com/AbdurazaaqMohammed/AntiSplit-M) on your phone.
2. Tap **Select from installed apps** → **İTÜ Mobil** → save as a single merged `.apk`.

### Installation
1. Uninstall the original Play Store **İTÜ Mobil** app (signature differs).
2. Download/open [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases/latest), select the **merged İTÜ Mobil `.apk`** (not AntiSplit-M's installer!), apply the patches, and install.

## 🩹 Patches list

For the latest release and full patch details, see [Releases](https://github.com/Makroselo/itu-mobil-morphe-patches/releases/latest) and [PATCHES.md](PATCHES.md).

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Makroselo İTÜ Mobil Patches are licensed under the [GNU General Public License v3.0](LICENSE)
