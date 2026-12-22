<div align="center">

# Blue's Patches

**Custom fonts for browsers and note apps, plus small fixes for things that get in the way. Patches for use with Morphe.**

[![License: GPLv3](https://img.shields.io/badge/license-GPLv3-blue.svg)](LICENSE)
![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)
![Morphe](https://img.shields.io/badge/for%20use%20with-Morphe-7C4DFF)
![Apps](https://img.shields.io/badge/apps-9-orange)

<a href="https://morphe.software/add-source?github=zimza1abim/blue-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

[Supported apps](#-supported-apps) · [Features](#-features) · [Getting started](#-getting-started) · [Supported versions](#-supported-versions) · [FAQ](#-faq)

</div>

> [!TIP]
> **Add to Morphe:** tap the button above, or Sources → **+** → Remote → `github.com/zimza1abim/blue-morphe-patches`
>
> Each `.mpp` on [Releases](../../releases) is built by GitHub Actions from the source in this repository and signed. Morphe checks the signature before installing an update. Development happens elsewhere and is synced here on every release.

---

## 📱 Supported apps

| | App | Package | Highlights |
|:---:|---|---|---|
| 🧩 | **Anytype** | `io.anytype.app` | App-wide custom font |
| 🌐 | **Bare Browser** | `org.barebrowser` | Custom webpage fonts · Auto-hiding address and bottom bars · Skip welcome screens |
| 🔐 | **Bitwarden** | `com.x8bit.bitwarden` | Passphrase length · Custom special characters · Passkeys in patched browsers |
| 🦁 | **Brave Browser** | `com.brave.browser` | Custom webpage fonts · Auto-hiding address bar · Search engine icons · Dark theme colors · External downloader · No ads popup or telemetry · Origin premium · Stable new tab background |
| 🗒️ | **Joplin** | `net.cozic.joplin` | Flash-free custom font · Blush Pink theme |
| 📓 | **Notesnook** | `com.streetwriters.notesnook` | App-wide custom font |
| 🤖 | **OpenBot** | `run.openbot.mobile` | App-wide custom font · System default · Installed fonts |
| 🐋 | **Orca** | `dev.orca.app` | App-wide font · Installed fonts · TTF import · Bot pictures on Home |
| 🛰️ | **Titanium Browser** | `io.github.jqssun.helium` | Custom webpage fonts · Auto-hiding address bar · No tab-close undo bar |

Get the original APKs from each app's official GitHub releases.

| App | Where | File |
|---|---|---|
| Brave | [brave/brave-browser](https://github.com/brave/brave-browser/releases) (`Release v…`) | `Bravearm64Universal.apk` |
| Bare | [BareBrowser/bare-browser](https://github.com/BareBrowser/bare-browser/releases) | `Bare-<version>-arm64-v8a.apk` |
| Titanium | [jqssun/android-titanium-browser](https://github.com/jqssun/android-titanium-browser/releases) | `…-arm64-v8a.apk` |
| Notesnook | [streetwriters/notesnook](https://github.com/streetwriters/notesnook/releases) (`Notesnook Android v…`) | `notesnook-arm64-v8a.apk` |
| Joplin | [laurent22/joplin-android](https://github.com/laurent22/joplin-android/releases) | `joplin-v<version>.apk` |
| Anytype | [anyproto/anytype-kotlin](https://github.com/anyproto/anytype-kotlin/releases) | `anytype-<version>-arm64-v8a.apk` |
| OpenBot | [nightly-labs/openbot](https://github.com/nightly-labs/openbot/releases) (`OpenBot for Android …`) | `OpenBot-<version>.apk` |
| Orca | [stablyai/orca](https://github.com/stablyai/orca/releases) (`Orca Mobile Android …`) | `app-release.apk` |
| Bitwarden | [bitwarden/android](https://github.com/bitwarden/android/releases) (`Password Manager …`) | `com.x8bit.bitwarden.apk` |

> [!IMPORTANT]
> Always start from the **original, unpatched APK**. Patching an APK that was already patched can fail or misbehave.

---

## ✨ Features

### 🔤 Fonts

<table>
<tr>
<th width="33%">🌍 Browsers (Brave · Bare · Titanium)</th>
<th width="33%">📝 Notes (Notesnook · Joplin)</th>
<th width="33%">🧩 Anytype · 🤖 OpenBot · 🐋 Orca</th>
</tr>
<tr valign="top">
<td>

- Applies your font to **webpages**
- Web icons, emoji and glyphs your font lacks keep their original fonts
- Use an installed **font APK** (such as Samsung FlipFont fonts) or a **TTF, OTF or TTC file**
- Picker with search and previews

</td>
<td>

- Covers the **whole app**: UI, note list, editor and reader
- Applied before the first frame is drawn, so **text never flashes** in the old font
- Icon fonts, emoji and math (KaTeX) keep their own fonts

</td>
<td>

- Adds a **Font** row to the settings
- Anytype: pick a TTF or OTF file
- OpenBot: follow the phone font, or use an installed **font APK** or a **TTF file**
- Orca: the phone font, bundled Pretendard, an installed **font APK**, a system font or a **TTF file**, applied to every screen including chats, code and the terminal; each row previews its own face; the Feed tab's bots and the Bots tab draw each bot's own picture
- The chosen file is validated and copied into the app's private storage

</td>
</tr>
</table>

### 🧭 Browser tweaks

| Feature | Apps | What it does |
|---|---|---|
| Auto-hiding address bar | Brave · Bare · Titanium | The address bar hides while scrolling **even when an accessibility service that performs gestures is enabled**. Bare hides its bottom bar too. It still stays put on `chrome://` pages, while an input is focused, and on error pages. |
| Search engine icons | Brave | Shows the site icon in the address bar for search engines that have none, such as **Naver** and **Daum**. The icon is fetched once from the engine's site and kept on the device. |
| Dark theme colors | Brave | In dark mode, paints Brave's backgrounds, menus and settings cards in black or a chosen dark color, with an optional accent color. Android 11 or later. |
| External downloader | Brave | Sends downloads to another app from Settings → Downloads. Off until you turn it on. |
| Disable ads | Brave | Hides the Brave Rewards ads signup popup. |
| Disable telemetry | Brave | Turns off usage analytics, crash reports, P3A telemetry, the daily usage ping and install-referrer attribution. |
| Origin premium | Brave | Unlocks Brave Origin without a subscription and applies its policies. |
| Stable new tab background | Brave | Crops the new tab background once and keeps it fixed. |
| Skip welcome screens | Bare | Stops the welcome and setup pages from appearing at startup. Existing settings are kept. |
| No tab-close undo bar | Titanium | Removes the "Closed tab / Undo" bar shown after closing tabs. Closed tabs remain available in **Recent tabs**. |

### 🔐 Bitwarden

| Feature | What it does |
|---|---|
| Passphrase total length | Shows the **total character count** (words, separators and number) above a generated passphrase. |
| Custom special characters | Adds a button beside the generator's special characters toggle to choose which characters are used. Leave it empty to restore the default `!@#$%^&*`. |
| Passkeys in patched browsers | Lets browsers patched with Morphe use Bitwarden passkeys. [Details ↓](#-bitwarden-passkeys-in-patched-browsers) |

---

## 🚀 Getting started

```mermaid
flowchart LR
    A["📦 Get the original APK"] --> B["🔗 Add the bundle to Morphe"]
    B --> C["📲 Open the app in Morphe"]
    C --> D["✅ Select patches and patch"]
    D --> E["🎉 Install and enjoy"]
```

1. Download the **original APK** from the table above.
2. In Morphe, **add the repository** above as a remote source, or download the `.mpp` from [Releases](../../releases).
3. Choose the app, select the patches you want, and patch.
4. Install the result and turn the feature on from the location below.

### 📍 Where to find the font settings

| App | Location | Notes |
|---|---|---|
| Brave | <kbd>Settings</kbd> → <kbd>Appearance</kbd> → <kbd>Font</kbd> | **Fully restart** the browser after changing fonts |
| Brave | <kbd>Settings</kbd> → <kbd>Appearance</kbd> → <kbd>Dark theme colors</kbd> | Dark mode only, Android 11 or later; tap <kbd>Apply and restart</kbd> |
| Brave | <kbd>Settings</kbd> → <kbd>Downloads</kbd> → <kbd>External downloader</kbd> | Off by default |
| Bare | <kbd>Settings</kbd> → <kbd>Appearance</kbd> → <kbd>Look & feel</kbd> → <kbd>Custom font</kbd> | **Fully restart** the browser after changing fonts |
| Titanium | <kbd>Settings</kbd> → <kbd>Appearance</kbd> → <kbd>Custom font</kbd> | **Fully restart** the browser after changing fonts |
| Notesnook | <kbd>Settings</kbd> → <kbd>Customization</kbd> → <kbd>Appearance</kbd> → <kbd>Font</kbd><br>or long-press the app icon → <kbd>Font</kbd> | Tap <kbd>Restart</kbd> to redraw open screens |
| Joplin | <kbd>Settings</kbd> → <kbd>Appearance</kbd> → <kbd>Custom font</kbd> | Blush Pink is in the theme list |
| Anytype | <kbd>Settings</kbd> → <kbd>Application</kbd> → <kbd>Font</kbd> → <kbd>Choose custom font…</kbd> | TTF or OTF files |
| OpenBot | <kbd>Settings</kbd> → <kbd>Appearance</kbd> → <kbd>Font</kbd> | System default follows the phone font |
| Orca | <kbd>Settings</kbd> → <kbd>Appearance</kbd> → <kbd>Font</kbd> | Tap <kbd>Restart Orca</kbd> to redraw open screens |

> [!TIP]
> To go back to the original font, pick the default option on the same screen (Joplin: <kbd>Turn off custom font</kbd>).

### 🔑 Bitwarden passkeys in patched browsers

Morphe re-signs every app it patches. Bitwarden checks well-known browsers such as Brave against their **official signing certificates**, so a patched Brave normally fails with *"browser signature does not match"* and cannot use passkeys.

With **Bitwarden trust re-signed browsers for passkeys** applied:

```mermaid
sequenceDiagram
    participant B as Patched browser
    participant W as Bitwarden (patched)
    B->>W: Passkey request
    W-->>W: Compare with the official list: mismatch
    W->>B: Ask "Trust this browser?"
    Note over W: On trust, store the package name<br/>and its actual certificate
    B->>W: Later requests
    W-->>B: ✅ Accepted
```

- The package name is stored **together with the actual certificate**, so another app with the same package name is still rejected.
- Trusted browsers can be managed from the privileged apps list in Bitwarden's autofill settings.

> [!WARNING]
> A patched Bitwarden is re-signed as well, so **syncing with the Bitwarden Authenticator app does not work**. Authenticator only accepts a password manager signed with Bitwarden's official certificate.

---

## 📋 Supported versions

Each listed version passed patching and verification. Other versions may fail to patch or may not work.

<!-- VERSIONS_START -->
| App | Package | Supported versions |
|---|---|---|
| Anytype | `io.anytype.app` | `0.50.4` `0.50.6` `0.50.7` |
| Bare Browser | `org.barebrowser` | `2.0.10` `2.1.1` `2.2.0` |
| Bitwarden | `com.x8bit.bitwarden` | `2026.10.1` `2026.11.1` `2026.12.0` |
| Brave Browser | `com.brave.browser` | `1.101.62` `1.101.63` `1.102.72` |
| Joplin | `net.cozic.joplin` | `3.7.11` `3.7.12` `3.7.15` |
| Notesnook | `com.streetwriters.notesnook` | `3.4.16` `3.4.17` `3.4.18` |
| OpenBot | `run.openbot.mobile` | `1.4.13` `1.4.14` `1.4.15` |
| Orca | `dev.orca.app` | `0.0.78` `0.0.79` `0.0.81` |
| Titanium Browser | `io.github.jqssun.helium` | `159.0.8154.58` `159.0.8154.107` `159.0.8154.112` |
<!-- VERSIONS_END -->

> [!NOTE]
> New releases are **checked automatically every day** in the development repository. Each new APK is patched and its rewritten dex is verified. For browsers, the check also confirms that the font engine can locate the code it hooks. Only versions that pass are added here.

## 🩹 Patches

<!-- PATCHES_START -->
> **[v0.7.2](../../releases/tag/v0.7.2)**&nbsp;&nbsp;•&nbsp;&nbsp;26 patches total
<details>
<summary>📦 Anytype&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 0.50.4 | 0.50.6 | 0.50.7 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Anytype custom font](#anytype-custom-font) | Use a TTF or OTF font across Anytype. Settings > Application > Font. |  |

</details>

<details>
<summary>📦 Bare Browser&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 2.0.10 | 2.1.1 | 2.2.0 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bare auto-hide toolbar with accessibility services](#bare-auto-hide-toolbar-with-accessibility-services) | Lets the address bar auto-hide while an accessibility service is on. |  |
| [Bare custom webpage fonts](#bare-custom-webpage-fonts) | Renders webpages in your chosen font. Icons and emoji keep theirs. Restart the browser after changing. |  |
| [Bare font picker in settings](#bare-font-picker-in-settings) | Adds Settings > Appearance > Look & feel > Custom font. Use a font APK or a TTF, OTF or TTC file. |  |
| [Skip Bare welcome screens](#skip-bare-welcome-screens) | Skips the welcome and setup pages at startup. |  |

</details>

<details>
<summary>📦 Bitwarden&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 2026.10.1 | 2026.11.1 | 2026.12.0 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bitwarden custom special characters](#bitwarden-custom-special-characters) | Choose which special characters the password generator uses. |  |
| [Bitwarden passphrase total length](#bitwarden-passphrase-total-length) | Shows the total character count above a generated passphrase. |  |
| [Bitwarden trust re-signed browsers for passkeys](#bitwarden-trust-re-signed-browsers-for-passkeys) | Lets you trust Morphe-patched browsers for passkeys instead of failing the signature check. |  |

</details>

<details>
<summary>📦 Brave Browser&nbsp;&nbsp;•&nbsp;&nbsp;10 patches</summary>
<br>

**🎯 Supported versions:**

| 1.101.62 | 1.101.63 | 1.102.72 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Brave auto-hide toolbar with accessibility services](#brave-auto-hide-toolbar-with-accessibility-services) | Lets the address bar auto-hide while an accessibility service is on. |  |
| [Brave custom webpage fonts](#brave-custom-webpage-fonts) | Renders webpages in your chosen font. Icons and emoji keep theirs. Restart the browser after changing. |  |
| [Brave dark theme colors](#brave-dark-theme-colors) | Adds Settings > Appearance > Dark theme colors: black or custom dark background and accent colors. Android 11 or later. |  |
| [Brave disable ads](#brave-disable-ads) | Hides the Brave Rewards ads signup popup. |  |
| [Brave disable telemetry](#brave-disable-telemetry) | Disables usage analytics, crash reports, Brave's P3A telemetry, the daily usage ping and install-referrer attribution. |  |
| [Brave enable Origin premium](#brave-enable-origin-premium) | Unlocks Brave Origin without a subscription and applies its policies. |  |
| [Brave external downloader](#brave-external-downloader) | Sends downloads to another app. Off until you turn it on in Downloads settings. |  |
| [Brave font picker in settings](#brave-font-picker-in-settings) | Adds Settings > Appearance > Font. Use a font APK or a TTF, OTF or TTC file. |  |
| [Brave search engine icons](#brave-search-engine-icons) | Shows site icons for search engines without one, such as Naver and Daum. |  |
| [Brave stable new tab background](#brave-stable-new-tab-background) | Applies the new tab background crop once and then keeps it fixed. |  |

</details>

<details>
<summary>📦 Joplin&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 3.7.11 | 3.7.12 | 3.7.15 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Joplin zero-flash custom font](#joplin-zero-flash-custom-font) | Flash-free custom font for all Joplin text, plus the Blush Pink theme. |  |

</details>

<details>
<summary>📦 Notesnook&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 3.4.16 | 3.4.17 | 3.4.18 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Notesnook custom font](#notesnook-custom-font) | Use a device font or a TTF, OTF or TTC file across Notesnook. Icons, emoji and math keep theirs. |  |

</details>

<details>
<summary>📦 OpenBot&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.4.13 | 1.4.14 | 1.4.15 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [OpenBot custom font](#openbot-custom-font) | Follow the system font or choose an installed device font in Settings > Appearance > Font. |  |

</details>

<details>
<summary>📦 Orca&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 0.0.78 | 0.0.79 | 0.0.81 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Orca font and bot pictures](#orca-font-and-bot-pictures) | Choose a system, installed or imported font in Settings > Appearance > Font, and see each bot's picture on Home and in its notifications. Code and icon fonts keep their faces. |  |

</details>

<details>
<summary>📦 Titanium Browser&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 159.0.8154.58 | 159.0.8154.107 | 159.0.8154.112 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Auto-hide toolbar with accessibility services](#auto-hide-toolbar-with-accessibility-services) | Lets the address bar auto-hide while an accessibility service is on. |  |
| [Hide tab close undo snackbar](#hide-tab-close-undo-snackbar) | Hides the Undo bar after closing a tab. Closed tabs stay in Recent tabs. |  |
| [Titanium custom webpage fonts](#titanium-custom-webpage-fonts) | Renders webpages in your chosen font. Icons and emoji keep theirs. Restart the browser after changing. |  |
| [Titanium font picker in settings](#titanium-font-picker-in-settings) | Adds Settings > Appearance > Custom font. Use a font APK or a TTF, OTF or TTC file. |  |

</details>

<!-- PATCHES_END -->

---

## 🛠️ Building from source

<details>
<summary><b>Requirements and build command</b></summary>
<br>

| Requirement | Version |
|---|---|
| JDK | 21 |
| Android SDK | 36 (`sdk.dir` in `local.properties`, or `ANDROID_HOME`) |
| GitHub token | `read:packages`, set as `gpr.user` and `gpr.key` in `~/.gradle/gradle.properties` (Morphe libraries come from GitHub Packages) |

```shell
git clone <this repository>
cd <repository folder>
./gradlew buildAndroid
```

The bundle is written to `patches/build/libs/patches-<version>.mpp`.

The browser font engines (`.so`) are committed prebuilt, so no NDK is needed. To rebuild an engine yourself, see `native/brave/font/build-arm64.sh`.

> [!CAUTION]
> `./gradlew :patches:build` produces a bundle without `classes.dex`. Always use `buildAndroid`.

</details>

---

## ❓ FAQ

<details>
<summary><b>Can I update a patched app from the store?</b></summary>
<br>

No. A patched app has a different signature, so the original app's updates cannot install over it. When a new version comes out, patch that version's original APK and install it. Patching with the same Morphe signing key keeps your app data.

</details>

<details>
<summary><b>Will switching from the original app to the patched one erase my data?</b></summary>
<br>

The first time, yes. The original app has to be uninstalled before the patched one can be installed, which removes its local data. Sync or back up first if the app supports it.

</details>

<details>
<summary><b>Why are the browser fonts ARM64 only?</b></summary>
<br>

Webpage fonts are applied by hooking the browser's native rendering code (`libchrome.so`), and the engine that does this is built for ARM64 only. Almost all modern Android devices are ARM64.

</details>

<details>
<summary><b>I changed the font, but only some text changed.</b></summary>
<br>

- Browsers apply the new font only after they are **fully closed and reopened**.
- Icons, emoji and characters missing from your font intentionally keep their original fonts, so that no text turns into empty boxes (□).

</details>

<details>
<summary><b>Is my font or any usage data sent anywhere?</b></summary>
<br>

No. The patch code makes no network requests. The font you choose is stored only in the app's private storage.

</details>

---

## 🧾 Third-party

| Component | License | Where |
|---|---|---|
| [ShadowHook](https://github.com/bytedance/android-inline-hook) (ByteDance) | MIT | `libshadowhook.so`, `native/brave/font/include/shadowhook.h` |
| [Joplin](https://github.com/laurent22/joplin) | AGPL-3.0 | `patches/src/main/resources/joplin/` adapters (deltas against the official bundle), built from the official `android-v<version>` tags with `scripts/joplin/` |
| [Notesnook](https://github.com/streetwriters/notesnook) | GPL-3.0 | `patches/src/main/resources/notesnook/` adapters (deltas against the official bundle), built from the official `<version>-android` tags with `scripts/notesnook/` |
| [Orca](https://github.com/stablyai/orca) | MIT | `patches/src/main/resources/orca/adapters/` adapters (deltas against the official bundle), built from the official `android-v<version>` tags with `orca/build-bundle.cjs` |
| [Pretendard](https://github.com/orioncactus/pretendard) | OFL-1.1 | `patches/src/main/resources/orca/fonts/`, unmodified, with `OFL.txt` |

---

## 📄 License

Released under [GPLv3](LICENSE).

This is a collection of patches for use with [Morphe](https://github.com/MorpheApp). It is not made or endorsed by the Morphe project. App names and trademarks belong to their respective owners.
