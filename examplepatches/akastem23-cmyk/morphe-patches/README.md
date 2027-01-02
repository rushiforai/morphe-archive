<p align="center">
<img src="patches-bundle.png" width="190" alt="Akash Babu's Morphe Patches logo">
</p>

# 👋🧩 Akash Babu's Morphe Patches
<p align="center">

![GitHub Release](https://img.shields.io/github/v/release/akastem23-cmyk/morphe-patches?style=for-the-badge)
![License](https://img.shields.io/github/license/akastem23-cmyk/morphe-patches?style=for-the-badge)
![GitHub Stars](https://img.shields.io/github/stars/akastem23-cmyk/morphe-patches?style=for-the-badge)
![GitHub Forks](https://img.shields.io/github/forks/akastem23-cmyk/morphe-patches?style=for-the-badge)
![GitHub Issues](https://img.shields.io/github/issues/akastem23-cmyk/morphe-patches?style=for-the-badge)

</p>
<br/>

> [!NOTE]
>
> My personal collection of patches for **Morphe**, for a small set of apps I use.
>
> This repo is based on [Doom's Morphe Patches](https://github.com/rushiranpise/morphe-patches) by
> rushiranpise (GPLv3). Changes: trimmed to the apps below, 1Tap Cleaner Turbo mode fix,
> Crashlytics collection disabled.

**हिंदी में पढ़ने के लिए:** [हिंदी सेक्शन](#-हिंदी)

## Contents

- [About](#about)
- [How to use these patches](#how-to-use-these-patches)
- [Apps covered](#apps-covered)
- [Patches list](#-patches-list)
- [How to update / add a new patch](#how-to-update--add-a-new-patch)
- [Reporting bugs](#reporting-bugs)
- [FAQ](#faq)
- [Disclaimer](#disclaimer)
- [Credits](#-credits)
- [License](#-license)
- [हिंदी](#-हिंदी)

## About

This is a trimmed copy of [Doom's Morphe Patches](https://github.com/rushiranpise/morphe-patches):
only the apps listed below are kept, plus a few changes of my own.

- 1Tap Cleaner: Turbo mode switch fixed (the license flags are set true)
- 1Tap Cleaner: Firebase Crashlytics collection disabled
- Everything else (PairIP kill, isPro / isAdFree, upgrade dialogs, signature spoof) is unchanged

## How to use these patches

Click here to add these patches to Morphe: https://morphe.software/add-source?github=akastem23-cmyk/morphe-patches

Or manually add this repository URL as a patch source in Morphe: https://github.com/akastem23-cmyk/morphe-patches

Install [Morphe Manager](https://morphe.software), add this repo as a patch source, then select an
app and the patch to apply.

> Only one source should provide a patch for an app at a time — if you also use another source
> (e.g. hxreborn's), do not enable the same patch from two sources together.

## Apps covered

| App | Package |
|---|---|
| 1Tap Cleaner | `com.a0soft.gphone.acc.free` |
| AccuWeather | `com.accuweather.android` |
| AdGuard | `com.adguard.android` |
| AmoledPix | `com.androholic.amoledpix` |
| Amazon Shopping | `com.amazon.mShop.android.shopping` |
| Amazon India | `in.amazon.mShop.android.shopping` |
| Server Auditor | `com.server.auditor.ssh.client` |
| Telegram / Telegram Plus / Telegram Web | `org.telegram.messenger` · `org.telegram.plus` · `org.telegram.messenger.web` |
| Canva | `com.canva.editor` |
| PLAYit | `com.playit.videoplayer` |
| Proton VPN | `ch.protonvpn.android` |

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.5](https://github.com/akastem23-cmyk/morphe-patches/releases/tag/v1.0.5)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**74 patches** across **13 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**1Tap Cleaner**](PATCHES.md#1tap-cleaner-coma0softgphoneaccfree) | 1 | `5.22` | [`com.a0soft.gphone.acc.free`](https://play.google.com/store/apps/details?id=com.a0soft.gphone.acc.free) |
| 2 | [**AccuWeather**](PATCHES.md#accuweather-comaccuweatherandroid) | 1 | `21.1.15-3-rc` | [`com.accuweather.android`](https://play.google.com/store/apps/details?id=com.accuweather.android) |
| 3 | [**AdGuard**](PATCHES.md#adguard-comadguardandroid) | 1 | `4.14.68` | [`com.adguard.android`](https://play.google.com/store/apps/details?id=com.adguard.android) |
| 4 | [**Amazon India**](PATCHES.md#amazon-india-inamazonmshopandroidshopping) | 8 | `32.19.0.300` | [`in.amazon.mShop.android.shopping`](https://play.google.com/store/apps/details?id=in.amazon.mShop.android.shopping) |
| 5 | [**Amazon Shopping**](PATCHES.md#amazon-shopping-comamazonmshopandroidshopping) | 8 | `32.19.0.100` | [`com.amazon.mShop.android.shopping`](https://play.google.com/store/apps/details?id=com.amazon.mShop.android.shopping) |
| 6 | [**AmoledPix**](PATCHES.md#amoledpix-comandroholicamoledpix) | 1 | `7.3` | [`com.androholic.amoledpix`](https://play.google.com/store/apps/details?id=com.androholic.amoledpix) |
| 7 | [**Canva**](PATCHES.md#canva-comcanvaeditor) | 1 | `2.377.0` | [`com.canva.editor`](https://play.google.com/store/apps/details?id=com.canva.editor) |
| 8 | [**PLAYit**](PATCHES.md#playit-complayitvideoplayer) | 1 | `2.7.50.12` | [`com.playit.videoplayer`](https://play.google.com/store/apps/details?id=com.playit.videoplayer) |
| 9 | [**Proton VPN**](PATCHES.md#proton-vpn-chprotonvpnandroid) | 1 | `5.19.78.0` | [`ch.protonvpn.android`](https://play.google.com/store/apps/details?id=ch.protonvpn.android) |
| 10 | [**Server Auditor**](PATCHES.md#server-auditor-comserverauditorsshclient) | 1 | `7.11.2` | [`com.server.auditor.ssh.client`](https://play.google.com/store/apps/details?id=com.server.auditor.ssh.client) |
| 11 | [**Telegram**](PATCHES.md#telegram-orgtelegrammessenger) | 14 | `12.10.1` | [`org.telegram.messenger`](https://play.google.com/store/apps/details?id=org.telegram.messenger) |
| 12 | [**Telegram Plus**](PATCHES.md#telegram-plus-orgtelegramplus) | 15 | `12.10.1.1` | [`org.telegram.plus`](https://play.google.com/store/apps/details?id=org.telegram.plus) |
| 13 | [**Telegram Web**](PATCHES.md#telegram-web-orgtelegrammessengerweb) | 14 | `12.10.1` | [`org.telegram.messenger.web`](https://play.google.com/store/apps/details?id=org.telegram.messenger.web) |
| 14 | [**Universal**](PATCHES.md#universal) | 7 | — | — |
<!-- PATCHES_END -->

## How to update / add a new patch

The patches list above is generated automatically on every release — do not edit it by hand.

1. Edit or add a patch under `patches/src/main/kotlin/app/template/patches/<app>/`.
2. Commit with a conventional message, e.g. `fix(accpro): ...` or `feat(accpro): ...`.
3. Push, then run **Actions → Release → Run workflow** (branch `main`).
4. The workflow builds `patches-<version>.mpp` and regenerates the patches list in this README.
5. Morphe picks up the new release from this repository as the patch source.

## Reporting bugs

Open an issue with:

- Logs (see [Capture logs](https://github.com/MorpheApp/morphe-documentation/blob/main/docs/morphe-resources/questions.md#40-capture-logs))
- App name and app version
- Patch source release used to create the patched APK, for example `v1.0.1`
- APK source/type, for example `APKMirror APKM arm64-v8a`

## FAQ

### How do I use this?
Install [Morphe Manager](https://morphe.software), add this repo as a patch source, then select an app to patch.

### What APK version or format should I use?
Use the suggested app versions. Download clean APK, XAPK, or APKM files from a reputable source, prefer `arm64-v8a` for modern phones, and avoid already-modded or repacked APKs when reporting bugs.

### Why can't I log in with my Google account? Why doesn't Google Drive work?
MicroG integration is needed for features that require Google Play Services.
Patched apps are re-signed, which breaks Google Play Services authentication. This is a known limitation for all patched apps.

### Why does a patched app ask to update or fail signature checks?
A patched APK is re-signed, so the original signature no longer matches. Use the "Disable Play Store updates" universal patch if you want to keep the patched build.

### Can you make a patch for [Super Cool App Goes Here]?
Maybe — but many features use server-side functionality that cannot be modified. Check the existing issues first.

## Disclaimer

> **⚠️ Legal Notice**
>
> This project is provided for **educational and research purposes only**. The patches in this repository modify third-party applications and may violate the terms of service of those applications.
>
> - This project is **not affiliated** with any of the app developers listed above.
> - Use these patches **at your own risk**. The author is not responsible for any consequences.
> - If you are a developer or rights holder and believe this project infringes on your rights, open an issue and the relevant patch will be removed.
> - Users are encouraged to **support developers** by purchasing legitimate subscriptions if they find the apps useful.

## ❤️ Credits

- Original patches: [rushiranpise / Doom's Morphe Patches](https://github.com/rushiranpise/morphe-patches) (GPLv3)
- Modifications: Akash Babu
- [Morphe](https://github.com/MorpheApp/) · [ReVanced](https://github.com/revanced) · contributors and everyone who reports bugs

## 📜 License

Licensed under the [GNU General Public License v3.0](LICENSE)

---

# 🇮🇳 हिंदी

<p align="center">
<img src="patches-bundle.png" width="150" alt="Akash Babu's Morphe Patches logo">
</p>

यह मेरा अपना **Morphe** patch collection है — उन कुछ apps के लिए जो मैं इस्तेमाल करता हूँ।

यह repo [Doom's Morphe Patches](https://github.com/rushiranpise/morphe-patches) (GPLv3) की छोटी copy है —
सिर्फ़ नीचे दिए apps रखे गए हैं, और कुछ बदलाव मेरे अपने हैं:

- 1Tap Cleaner: Turbo mode switch ठीक किया (license flags true सेट होते हैं)
- 1Tap Cleaner: Firebase Crashlytics collection बंद
- बाकी सब (PairIP kill, isPro / isAdFree, upgrade dialogs, signature spoof) पहले जैसा है

## इन patches को कैसे इस्तेमाल करें

Morphe में जोड़ने के लिए यह link खोलो: https://morphe.software/add-source?github=akastem23-cmyk/morphe-patches

या Morphe में **Add source** से यह URL डालो: https://github.com/akastem23-cmyk/morphe-patches

[Morphe Manager](https://morphe.software) install करो, यह repo patch source के तौर पर add करो,
फिर app चुनकर patch लगाओ।

> एक app का patch एक ही source से on करो — अगर कोई दूसरा source भी है (जैसे hxreborn का),
> तो एक ही patch दोनों जगह से एक साथ enable मत करो।

## कौन से apps हैं

1Tap Cleaner, AccuWeather, AdGuard, AmoledPix, Amazon Shopping, Amazon India, Server Auditor,
Telegram (Telegram Plus, Telegram Web सहित), Canva, PLAYit, Proton VPN.
पूरी package list ऊपर English section की table में है।

## Patch list

Patch list ऊपर English section में है — वह हर release पर अपने आप बनती है, उसे हाथ से मत बदलो।

## नया patch जोड़ें या update करें

1. `patches/src/main/kotlin/app/template/patches/<app>/` में code बदलो या नया folder बनाओ।
2. `fix(...)` या `feat(...)` वाले message से commit करो।
3. Push करके GitHub → **Actions → Release → Run workflow** (branch `main`) चलाओ।
4. Workflow `patches-<version>.mpp` बनाता है और README की patch list अपने आप update हो जाती है।
5. Morphe नया release अपने आप इस repo से ले लेता है।

## Bug कैसे report करें

Issue खोलो और लिखो:

- Logs
- App का नाम और version
- इस्तेमाल किया patch source release, जैसे `v1.0.1`
- APK का source/type, जैसे `APKMirror APKM arm64-v8a`

## सवाल-जवाब

### इसे इस्तेमाल कैसे करें?
[Morphe Manager](https://morphe.software) install करो, यह repo patch source में add करो, app चुनो और patch लगाओ।

### कौन सा APK version या format चाहिए?
वही version जो patch में supported लिखा है। साफ़ APK, XAPK या APKM किसी भरोसेमंद source से लो,
नए phones के लिए `arm64-v8a` ठीक है, और पहले से modded APK से बचो।

### Google account से login क्यों नहीं होता? Google Drive क्यों नहीं चलता?
Google Play Services वाले features के लिए MicroG चाहिए। Patched app दोबारा sign होती है,
इसलिए Google Play Services की authentication टूट जाती है — यह सभी patched apps की जानी-मानी सीमा है।

### Patched app update माँगे या signature fail हो?
Patched APK दोबारा sign होता है, इसलिए original signature मेल नहीं खाता।
"Disable Play Store updates" universal patch on कर लो।

### क्या [यह app] का patch बन सकता है?
शायद — पर कई features server-side होते हैं जिन्हें बदला नहीं जा सकता। पहले मौजूदा issues देखो।

## अस्वीकरण

> **⚠️ कानूनी नोट**
>
> यह project सिर्फ़ **educational और research** काम के लिए है। इस repo के patches third-party apps को
> बदलते हैं और उन apps की terms of service का उल्लंघन कर सकते हैं।
>
> - यह project किसी भी app developer से **जुड़ा नहीं** है।
> - इन patches को **अपने जोखिम पर** इस्तेमाल करो; लेखक किसी परिणाम के लिए ज़िम्मेदार नहीं है।
> - अगर आप developer या rights holder हैं और लगता है कि कोई patch आपके अधिकार का उल्लंघन करता है,
>   तो issue खोलो — वह patch हटा दिया जाएगा।
> - अगर app आपके काम की है तो **developer को support करो** और असली subscription लो।

## श्रेय

- Original patches: [rushiranpise / Doom's Morphe Patches](https://github.com/rushiranpise/morphe-patches) (GPLv3)
- बदलाव: Akash Babu
- [Morphe](https://github.com/MorpheApp/) · [ReVanced](https://github.com/revanced) · contributors और सभी bug report करने वाले

## लाइसेंस

[GNU General Public License v3.0](LICENSE) के तहत।
