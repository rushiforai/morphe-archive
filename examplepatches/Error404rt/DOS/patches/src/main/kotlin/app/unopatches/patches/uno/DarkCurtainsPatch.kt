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
 * Dark Curtains.
 *
 * The ad of the game is shown in a fullscreen dialog. This patch hides the creative of the ad and
 * paints the ad window black, so nothing of the ad is visible anymore.
 *
 * The countdown and the close button are not touched, so the ad is closed the usual way and the
 * game still counts the ad as watched.
 *
 * The dialog of the cross promotion SDK is covered as well, the video, the web view and the
 * images of the ad are hidden while the close button and the countdown stay visible.
 *
 * The ads of the mediation networks are shown in an own activity of the network SDK. They are
 * covered by the generic handling of the extension, which watches the activity lifecycle of the
 * app and curtains every activity of an ad network. The activities of the ad networks are
 * detected by their class, so an ad is covered even when the game shows it without asking the ad
 * SDK first. A new ad network is therefore covered without a new fingerprint.
 *
 * The patch does not change anything on the server side of the game.
 */
@Suppress("unused")
val darkCurtainsPatch = patch(
    name = "Dark Curtains",
    description = "Shows a black screen instead of the ad. The countdown and the close button stay usable.",
    default = true
) {
    compatibleWith(COMPATIBILITY_UNO)

    category("Ads")

    extendWith("extensions/extension.mpe")

    execute {
        var hooked = 0

        /* ---------------------------------------------------------------- */
        /* The generic handling, it covers every ad network                  */
        /* ---------------------------------------------------------------- */

        // The activity of the game. The extension uses it to tell the activities of the ad
        // networks apart from the activities of the game, and it watches the lifecycle of the
        // app from there.
        hooked += hook("UnityPlayerActivity.onCreate", UnityPlayerActivityOnCreateFingerprint) { method ->
            method.addInstructions(
                injectionIndex(method),
                """
                    invoke-static {}, $EXTENSION->enableCurtain()V
                    invoke-static {p0}, $EXTENSION->start(Landroid/app/Activity;)V
                """.trimIndent()
            )
        }

        // The init of the ad SDK of the game, it also hands over the activity of the game.
        hooked += hook("MattelAdSdk.init", MattelAdSdkInitFingerprint) { method ->
            method.addInstructions(
                injectionIndex(method),
                """
                    invoke-static {}, $EXTENSION->enableCurtain()V
                    invoke-static {p1}, $EXTENSION->start(Landroid/app/Activity;)V
                """.trimIndent()
            )
        }

        // Every ad request arms the generic handling. The ad of a network is loaded
        // asynchronously, so the request stays armed until the ad appears.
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

        /* ---------------------------------------------------------------- */
        /* The ad dialogs of the game                                        */
        /* ---------------------------------------------------------------- */

        // The default ad of the game, an image ad with a countdown and a close button.
        hooked += hook("DefaultImageAd.onCreate", DefaultImageAdFingerprint) { method ->
            method.addInstructions(
                endIndex(method),
                """
                    iget-object v0, p0, Lcom/mattel/ad/custom/DefaultImageAd;->closeContainerView:Landroid/view/View;
                    iget-object v1, p0, Lcom/mattel/ad/custom/DefaultImageAd;->countDownView:Lcom/mattel/ad/custom/CountDownProgressBar;
                    invoke-static {p0, v0, v1}, $EXTENSION->applyDarkCurtain(Landroid/app/Dialog;Landroid/view/View;Landroid/view/View;)V
                """.trimIndent()
            )
        }

        // The interstitial ad of the cross promotion SDK, the dialog is created here.
        hooked += hook(
            "Cross promotion interstitial",
            CrossPromotionInterstitialOnCreateFingerprint
        ) { method ->
            method.addInstruction(
                injectionIndex(method),
                "invoke-static {p0}, $EXTENSION->applyDarkCurtain(Landroid/app/Dialog;)V"
            )
        }

        // The video ad of the cross promotion SDK, the dialog is created here.
        hooked += hook(
            "Cross promotion video dialog",
            CrossPromotionVideoOnCreateFingerprint
        ) { method ->
            method.addInstruction(
                injectionIndex(method),
                "invoke-static {p0}, $EXTENSION->applyDarkCurtain(Landroid/app/Dialog;)V"
            )
        }

        // The video of the cross promotion SDK is started when the ad is shown.
        hooked += hook("Cross promotion video", CrossPromotionVideoFingerprint) { method ->
            method.addInstruction(
                injectionIndex(method),
                "invoke-static {p0}, $EXTENSION->applyDarkCurtain(Landroid/app/Dialog;)V"
            )
        }

        /* ---------------------------------------------------------------- */
        /* The activities of the ad networks                                  */
        /* ---------------------------------------------------------------- */

        // Ads of a mediation network are shown in an own activity. The Google Mobile Ads SDK is
        // hooked directly as well, so the curtain also works when the lifecycle of the app
        // cannot be watched.
        hooked += hook("AdMob AdActivity", AdMobAdActivityFingerprint) { method ->
            method.addInstruction(
                injectionIndex(method),
                "invoke-static {p0}, $EXTENSION->applyDarkCurtain(Landroid/app/Activity;)V"
            )
        }

        if (hooked == 0) {
            throw PatchException("Could not find the ad code of the game.")
        }
    }
}
