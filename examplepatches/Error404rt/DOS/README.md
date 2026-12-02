# 👋🧩 UNO Patches

Patches for [UNO](https://play.google.com/store/apps/details?id=com.matteljv.uno) by Mattel.

## ❓ About

This repository contains two patches that change how advertisements behave in UNO:

| Patch | What it does |
|---|---|
| **Dark Curtains** | Shows a black screen instead of the ad while it is playing. The countdown and close button (X) remain visible and usable, so the ad can be closed normally and the game still counts it as watched. |
| **Mute at sound** | Mutes the game's music and sound effects while an ad is shown. Game audio is restored when the ad ends; audio outside ads is not changed. |

These patches modify the app on your device only. They do not block ad requests or change anything on the game's servers: ads are still requested, loaded, and reported to the ad network as usual.

## 📲 How to install and use

1. Install and open [Morphe Manager](https://github.com/MorpheApp/morphe-manager).
2. Open **Patch sources** in Morphe Manager.
3. Add this repository: `https://github.com/Error404rt/DOS`.

   You can also add it directly with the button below:

<a href="https://morphe.software/add-source?github=Error404rt/DOS">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

4. Open this repository in the patch sources list and select the UNO patches you want to use.
5. Follow Morphe Manager's instructions to patch your installed copy of UNO and install the resulting app.

You can use **Dark Curtains**, **Mute at sound**, or both. The patches are listed separately, so you can choose the behavior you prefer.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.1](https://github.com/Error404rt/DOS/releases/tag/v1.0.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**UNO**](PATCHES.md#uno-commatteljvuno) | 2 | — | [`com.matteljv.uno`](https://play.google.com/store/apps/details?id=com.matteljv.uno) |
<!-- PATCHES_END -->

## 🧩 How the patches work

The game shows its ads with Mattel's ad SDK (`com.mattel.ad`) and its cross-promotion SDK (`com.mattel.crosspromotion`). The ad is displayed in a fullscreen dialog containing the ad creative, a countdown, and the close button.

**Dark Curtains** hooks the creation of that dialog. The ad creative is hidden and the dialog is painted black. The close button and countdown are not modified.

Ads from mediation networks are shown in a separate activity by the Google Mobile Ads SDK. That activity is hooked as well, so the black screen is also shown for those ads. The creative is hidden after it has loaded, because it is added to the activity after the activity is created.

**Mute at sound** hooks the game's ad callbacks. The app's audio stream is muted when an ad is shown and restored when the ad is closed. Music and sound effects are not affected outside an ad.

Both patches use an extension (`extensions/extension.mpe`), which contains the code that runs on the device.

## 🛠️ Technical details

The patches use fingerprints, so they can keep working when the game's ad code changes:

| Fingerprint | Method |
|---|---|
| `DefaultImageAdFingerprint` | `com.mattel.ad.custom.DefaultImageAd.onCreate` — the default ad of the game |
| `CrossPromotionVideoFingerprint` | The video ad of the cross-promotion SDK |
| `AdMobAdActivityFingerprint` | `com.google.android.gms.ads.AdActivity.onCreate` — ads from a mediation network |
| `AdShownFingerprint` | `com.mattel.ad.listener.impl.OnDefaultInterstitialAdShowListenerImpl.onAdShowedFullScreenContent` |
| `AdDismissedFingerprint` | `com.mattel.ad.listener.impl.OnDefaultInterstitialAdShowListenerImpl.onAdDismissedFullScreenContent` |
| `AdFailedToShowFingerprint` | `com.mattel.ad.listener.impl.OnDefaultInterstitialAdShowListenerImpl.onAdFailedToShowFullScreenContent` |
| `ShowInterstitialAdFingerprint` | `com.mattel.ad.MattelAdSdk.showInterstitialAd` |
| `ShowDefaultAdFingerprint` | `com.mattel.ad.MattelAdSdk.showDefaultAd` |

Every hook is optional: if a fingerprint does not match, the patch skips it and logs a message. The patch only fails when none of its hooks match.

## 🧑‍💻 Building locally

To build the patch bundle locally:

- Run `./gradlew buildAndroid`.
- The generated `.mpp` file is located in `patches/build/libs/patches-*.mpp`.
- Apply the bundle using [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop), like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

UNO Patches are licensed under the [GNU General Public License v3.0](LICENSE).
