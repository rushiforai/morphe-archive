package app.unopatches.patches.uno

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.unopatches.patches.shared.Constants.COMPATIBILITY_UNO

/**
 * The class of the Java extension, as the injected smali sees it.
 */
private const val EXTENSION = "Lapp/unopatches/extension/extension/UnoAdExtension;"

/**
 * The amount of seconds an ad is shown.
 *
 * <p>The countdown of the ad of the game is shortened to the same amount of seconds, so the ad
 * of the game and an ad of an ad network are skipped at the same moment.</p>
 */
private const val AD_HOLD_SECONDS = 5

/**
 * Fast Skip.
 *
 * An ad is only shown for a few seconds. The close button of the ad is used afterwards, so the ad
 * is closed the way the game expects it:
 *
 * <ul>
 *     <li>The game gets the same callbacks as with an ad that was watched completely, the ad
 *     counts as watched and a rewarded ad still gives its reward.</li>
 *     <li>The ad is still requested, loaded and reported to the ad network as usual, so the
 *     impression of the ad is registered.</li>
 * </ul>
 *
 * The close button stays visible and usable the whole time, so the ad can also be closed by hand
 * at any moment.
 *
 * A rewarded ad of an ad network is never closed automatically, because the reward of a rewarded
 * ad is only granted when the ad is watched.
 */
@Suppress("unused")
val fastSkipPatch = patch(
    name = "Fast Skip",
    description = "Shows an ad for $AD_HOLD_SECONDS seconds only and closes it afterwards. " +
            "The ad still counts as watched and the close button stays usable.",
    default = true
) {
    compatibleWith(COMPATIBILITY_UNO)

    category("Ads")

    extendWith("extensions/extension.mpe")

    execute {
        var hooked = 0

        /* ---------------------------------------------------------------- */
        /* The countdown of the ad of the game                               */
        /* ---------------------------------------------------------------- */

        // The countdown of the default ad of the game. The ad is shown for the amount of seconds
        // of the countdown, the close button becomes usable when the countdown is over.
        hooked += hook("DefaultAdParam.getCloseDelay", DefaultAdParamCloseDelayFingerprint) { method ->
            forceIntResult(method, AD_HOLD_SECONDS)
        }

        // The countdown of the material of the default ad of the game, it is the source of the
        // countdown of the ad.
        hooked += hook("MaterialItem.getCloseDelay", MaterialItemCloseDelayFingerprint) { method ->
            forceIntResult(method, AD_HOLD_SECONDS)
        }

        // The countdown of the ad of the cross promotion SDK.
        hooked += hook(
            "InterstitialAdSourceData.getCloseDelay",
            InterstitialAdSourceDataCloseDelayFingerprint
        ) { method ->
            forceIntResult(method, AD_HOLD_SECONDS)
        }

        /* ---------------------------------------------------------------- */
        /* The close button of the ad of the game is used                    */
        /* ---------------------------------------------------------------- */

        // The default ad of the game. The close button of the ad is used a moment after the
        // countdown is over, so the game gets the close event of the ad.
        hooked += hook("DefaultImageAd.onCreate", DefaultImageAdFingerprint) { method ->
            method.addInstructions(
                endIndex(method),
                """
                    invoke-static {p0}, $EXTENSION->scheduleFastSkip(Landroid/app/Dialog;)V
                """.trimIndent()
            )
        }

        // The interstitial ad of the cross promotion SDK, the countdown starts here.
        hooked += hook("Cross promotion interstitial", CrossPromotionInterstitialFingerprint) { method ->
            method.addInstruction(
                injectionIndex(method),
                "invoke-static {p0}, $EXTENSION->scheduleFastSkip(Landroid/app/Dialog;)V"
            )
        }

        // The video ad of the cross promotion SDK, the countdown starts here.
        hooked += hook("Cross promotion video dialog", CrossPromotionVideoShowFingerprint) { method ->
            method.addInstruction(
                injectionIndex(method),
                "invoke-static {p0}, $EXTENSION->scheduleFastSkip(Landroid/app/Dialog;)V"
            )
        }

        /* ---------------------------------------------------------------- */
        /* The ads of the ad networks                                          */
        /* ---------------------------------------------------------------- */

        // The activity of the game, the extension watches the lifecycle of the app from there,
        // so an ad of an ad network is found and closed as well.
        hooked += hook("UnityPlayerActivity.onCreate", UnityPlayerActivityOnCreateFingerprint) { method ->
            method.addInstructions(
                injectionIndex(method),
                """
                    invoke-static {}, $EXTENSION->enableFastSkip()V
                    invoke-static {p0}, $EXTENSION->start(Landroid/app/Activity;)V
                """.trimIndent()
            )
        }

        // The init of the ad SDK of the game, it hands over the activity of the game.
        hooked += hook("MattelAdSdk.init", MattelAdSdkInitFingerprint) { method ->
            method.addInstructions(
                injectionIndex(method),
                """
                    invoke-static {}, $EXTENSION->enableFastSkip()V
                    invoke-static {p1}, $EXTENSION->start(Landroid/app/Activity;)V
                """.trimIndent()
            )
        }

        // Every ad request arms the generic handling. An interstitial ad of an ad network is
        // closed after the amount of seconds of the ad, a rewarded ad is only closed by hand,
        // because its reward would be lost.
        hooked += hook("MattelAdSdk.showInterstitialAd", ShowInterstitialAdFingerprint) { method ->
            method.addInstruction(
                injectionIndex(method),
                "invoke-static {p1}, $EXTENSION->armInterstitialAd(Landroid/app/Activity;)V"
            )
        }

        hooked += hook("MattelAdSdk.showDefaultAd", ShowDefaultAdFingerprint) { method ->
            method.addInstruction(
                injectionIndex(method),
                "invoke-static {p1, p2}, $EXTENSION->armAd(Landroid/app/Activity;I)V"
            )
        }

        hooked += hook("MattelAdSdk.showRewardedAd", ShowRewardedAdFingerprint) { method ->
            method.addInstruction(
                injectionIndex(method),
                "invoke-static {p1}, $EXTENSION->armRewardedAd(Landroid/app/Activity;)V"
            )
        }

        if (hooked == 0) {
            throw PatchException("Could not find the ad code of the game.")
        }
    }
}
