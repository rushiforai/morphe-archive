# 👋🧩 UNO Patches

Patches for [UNO](https://play.google.com/store/apps/details?id=com.matteljv.uno) by Mattel.

## ❓ About

This repository contains three patches that change how advertisements behave in UNO:

| Patch | What it does |
|---|---|
| **Dark Curtains** | Shows a black screen instead of the ad while it is playing. The countdown and close button (X) remain visible and usable, so the ad can be closed normally and the game still counts it as watched. |
| **Fast Skip** | Shows an ad for 5 seconds only and closes it afterwards. The close button is used for it, so the game gets the same events as with a fully watched ad: the ad counts as watched and a rewarded ad still gives its reward. |
| **Mute at sound** | Mutes the game's music and sound effects while an ad is shown. Game audio is restored when the ad ends; audio outside ads is not changed. |

These patches modify the app on your device only. They do not block ad requests or change anything on the game's servers: ads are still requested, loaded, and reported to the ad network as usual.

The patches were checked against the game version 1.18.7042 (version code 187042).

## 📲 How to install and use

1. Install and open [Morphe Manager](https://github.com/MorpheApp/morphe-manager).
2. Open **Patch sources** in Morphe Manager.
3. Add this repository: `https://github.com/Error404rt/DOS`.

   You can also add it directly with the button below:

<a href="https://morphe.software/add-source?github=Error404rt%2FDOS">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

4. Open this repository in the patch sources list and select the UNO patches you want to use.
5. Follow Morphe Manager's instructions to patch your installed copy of UNO and install the resulting app.

You can use **Dark Curtains**, **Fast Skip**, **Mute at sound**, or any combination of them. The patches are listed separately, so you can choose the behavior you prefer.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.1.1](https://github.com/Error404rt/DOS/releases/tag/v1.1.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**3 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**UNO**](PATCHES.md#uno-commatteljvuno) | 3 | — | [`com.matteljv.uno`](https://play.google.com/store/apps/details?id=com.matteljv.uno) |
<!-- PATCHES_END -->

## 🧩 How the patches work

The game shows its ads with Mattel's ad SDK (`com.mattel.ad`) and its cross-promotion SDK (`com.mattel.crosspromotion`). The ad of the game is displayed in a fullscreen dialog containing the ad creative, a countdown, and the close button.

**Dark Curtains** hooks the creation of that dialog. The ad creative is hidden and the dialog is painted black. The close button and countdown are not modified, in portrait as well as in landscape.

The dialog of the cross-promotion SDK (video, web and image ads) is covered as well.

Ads from mediation networks are shown in a separate activity by the ad network SDK. The patch watches the lifecycle of the app and curtains every activity that belongs to an ad network. The activities are detected by their class, so an ad is covered even when the game shows it without asking the ad SDK first. Covered are AdMob, AppLovin, InMobi, IronSource and BidMachine, Mbridge, Moloco, Liftoff and Vungle, Unity Ads, the Unity services of the game and Facebook Audience Network. The activity is covered with a black overlay right away, so not a single pixel of the ad is seen, and the curtain is applied again and again while the ad is on the screen, because the creative of the ad is loaded after the activity was resumed. The close button and the countdown of the ad stay visible and usable.

**Fast Skip** shortens the countdown of the ad of the game to 5 seconds, so the close button becomes usable after 5 seconds instead of after the whole ad. The close button is then used, so the ad is closed the way the game expects it: the game gets its close event, the ad counts as watched and a rewarded ad still gives its reward, because the game grants the reward of a rewarded ad when its countdown is over. The close button stays visible and usable the whole time, so the ad can also be closed by hand at any moment.

An ad of a mediation network is closed after the same 5 seconds, but only with the close button of the ad itself. The back button is never used to close an ad, because it would close the ad without the events of the ad and the game would not get the impression of the ad. A rewarded ad of a mediation network is never closed automatically, because its reward is only granted when the ad is watched.

**Mute at sound** hooks the ads of the game and the ad callbacks of the game. The audio of the game is muted while an ad is on the screen and restored when the ad is gone. The mute is counted, so the audio is only restored when every ad that muted it is gone. The streams are muted and not turned down, so the volume of the device stays the way the user set it. Music and sound effects are not affected outside an ad.

All patches use an extension (`extensions/extension.mpe`), which contains the code that runs on the device.

## 🛠️ Technical details

The patches use fingerprints, so they can keep working when the game's ad code changes:

| Fingerprint | Method |
|---|---|
| `DefaultImageAdFingerprint` | `com.mattel.ad.custom.DefaultImageAd.onCreate` — the default ad of the game |
| `DefaultAdParamCloseDelayFingerprint` | `com.mattel.ad.custom.DefaultAdParam.getCloseDelay` — the countdown of the default ad of the game |
| `MaterialItemCloseDelayFingerprint` | `com.mattel.ad.custom.MaterialItem.getCloseDelay` — the countdown of the material of the default ad of the game |
| `CrossPromotionVideoFingerprint` | The video ad of the cross-promotion SDK |
| `CrossPromotionInterstitialFingerprint` | The interstitial ad of the cross-promotion SDK |
| `CrossPromotionInterstitialOnCreateFingerprint` | The dialog of the interstitial ad of the cross-promotion SDK |
| `CrossPromotionVideoShowFingerprint` | The dialog of the video ad of the cross-promotion SDK |
| `CrossPromotionVideoOnCreateFingerprint` | The creation of the dialog of the video ad of the cross-promotion SDK |
| `InterstitialAdSourceDataCloseDelayFingerprint` | `com.mattel.crosspromotion.bean.InterstitialAdSourceData.getCloseDelay` — the countdown of the cross-promotion ad |
| `AdMobAdActivityFingerprint` | `com.google.android.gms.ads.AdActivity.onCreate` — ads from a mediation network |
| `UnityPlayerActivityOnCreateFingerprint` | `com.unity3d.player.UnityPlayerActivity.onCreate` — the activity of the game |
| `MattelAdSdkInitFingerprint` | `com.mattel.ad.MattelAdSdk.init` |
| `AdShownFingerprint` | `com.mattel.ad.listener.impl.OnDefaultInterstitialAdShowListenerImpl.onAdShowedFullScreenContent` |
| `AdDismissedFingerprint` | `com.mattel.ad.listener.impl.OnDefaultInterstitialAdShowListenerImpl.onAdDismissedFullScreenContent` |
| `AdFailedToShowFingerprint` | `com.mattel.ad.listener.impl.OnDefaultInterstitialAdShowListenerImpl.onAdFailedToShowFullScreenContent` |
| `ShowInterstitialAdFingerprint` | `com.mattel.ad.MattelAdSdk.showInterstitialAd` |
| `ShowRewardedAdFingerprint` | `com.mattel.ad.MattelAdSdk.showRewardedAd` |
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
