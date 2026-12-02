package app.unopatches.patches.uno

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * Fingerprints of the ad code of the game.
 *
 * The game uses the ad SDK of Mattel (`com.mattel.ad`) and the cross promotion SDK
 * (`com.mattel.crosspromotion`). The ad itself is shown in a fullscreen dialog that contains
 * the creative, a countdown view and the close button.
 *
 * The ads of the mediation networks are shown in an own activity of the network SDK. Those are
 * not fingerprinted one by one, the patch watches the activity lifecycle of the app instead, so
 * a new ad network is covered without a new fingerprint.
 */

/**
 * The default ad of the game, an image ad with a countdown and a close button.
 *
 * The dialog is created in `DefaultImageAd.onCreate`, where the close button container and the
 * countdown view are looked up. Both are needed to hide the creative without hiding the close
 * button.
 */
object DefaultImageAdFingerprint : Fingerprint(
    definingClass = "Lcom/mattel/ad/custom/DefaultImageAd;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf(
        "closeContainerView",
        "countDownView"
    )
)

/**
 * The video ad of the cross promotion SDK.
 *
 * The video is started when the dialog is shown. The first parameter of the method is the dialog.
 */
object CrossPromotionVideoFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Landroid/content/DialogInterface;"),
    strings = listOf("start the adVideoView"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/widget/VideoView;",
            name = "start"
        )
    )
)

/**
 * Ads of a mediation network are shown in an own activity by the Google Mobile Ads SDK.
 */
object AdMobAdActivityFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/AdActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf("AdActivity onCreate")
)

/**
 * The launcher activity of the game.
 *
 * The game is a Unity game, so the activity of the game is the activity of the Unity player.
 * The patch uses it to tell the activities of the ad networks apart from the activities of the
 * game, and to watch the lifecycle of the app.
 */
object UnityPlayerActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/unity3d/player/UnityPlayerActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

/**
 * The init of the ad SDK of the game.
 *
 * The SDK is initialized with the activity of the game, which the patch uses as the host
 * activity of the generic ad handling.
 */
object MattelAdSdkInitFingerprint : Fingerprint(
    definingClass = "Lcom/mattel/ad/MattelAdSdk;",
    name = "init",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Lcom/mattel/ad/bean/InitParams;",
        "Lcom/mattel/ad/listener/OnSdkInitCompleteListener;"
    ),
    strings = listOf("sdk_requestadinit")
)

/**
 * The ad of the game is reported to the application with this listener.
 */
object AdShownFingerprint : Fingerprint(
    definingClass = "Lcom/mattel/ad/listener/impl/OnDefaultInterstitialAdShowListenerImpl;",
    name = "onAdShowedFullScreenContent",
    parameters = listOf("Lcom/mattel/ad/bean/AdData;"),
    strings = listOf("sdk_adplay")
)

/** The ad was closed. */
object AdDismissedFingerprint : Fingerprint(
    definingClass = "Lcom/mattel/ad/listener/impl/OnDefaultInterstitialAdShowListenerImpl;",
    name = "onAdDismissedFullScreenContent",
    parameters = listOf("Lcom/mattel/ad/bean/AdData;"),
    strings = listOf("sdk_adclosed")
)

/** The ad could not be shown, for example because there was no ad to fill the request. */
object AdFailedToShowFingerprint : Fingerprint(
    definingClass = "Lcom/mattel/ad/listener/impl/OnDefaultInterstitialAdShowListenerImpl;",
    name = "onAdFailedToShowFullScreenContent",
    parameters = listOf(
        "Lcom/mattel/ad/bean/AdData;",
        "Lcom/mattel/ad/bean/MattelAdError;"
    )
)

/** The game asks the ad SDK to show an interstitial ad of a mediation network. */
object ShowInterstitialAdFingerprint : Fingerprint(
    definingClass = "Lcom/mattel/ad/MattelAdSdk;",
    name = "showInterstitialAd",
    parameters = listOf("Landroid/app/Activity;"),
    strings = listOf("Call show interstitial ad, mediation=")
)

/** The game asks the ad SDK to show a rewarded ad of a mediation network. */
object ShowRewardedAdFingerprint : Fingerprint(
    definingClass = "Lcom/mattel/ad/MattelAdSdk;",
    name = "showRewardedAd",
    parameters = listOf("Landroid/app/Activity;"),
    strings = listOf("Call show reward ad, mediation=")
)

/** The game asks the ad SDK to show the default ad of the game. */
object ShowDefaultAdFingerprint : Fingerprint(
    definingClass = "Lcom/mattel/ad/MattelAdSdk;",
    name = "showDefaultAd",
    parameters = listOf("Landroid/app/Activity;", "I"),
    strings = listOf("showDefaultAd fail, adType is not support.AdType = ")
)
