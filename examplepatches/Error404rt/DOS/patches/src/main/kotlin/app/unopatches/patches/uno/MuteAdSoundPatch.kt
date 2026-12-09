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
 * Mute at sound.
 *
 * Mutes the sound of the game while an ad is on screen and restores it afterwards.
 *
 * The music and the sounds of the game are not affected outside of an ad, they are only muted
 * while the ad is shown.
 *
 * The ads of the mediation networks are shown in an own activity of the network SDK. The
 * extension mutes the audio when such an activity appears and restores it when the ad is gone, so
 * every ad network is covered without a new fingerprint.
 */
@Suppress("unused")
val muteAdSoundPatch = patch(
    name = "Mute at sound",
    description = "Mutes the sound of the game while an ad is shown.",
    default = true
) {
    compatibleWith(COMPATIBILITY_UNO)

    category("Ads")

    extendWith("extensions/extension.mpe")

    execute {
        var hooked = 0

        // The default ad of the game is shown in a dialog.
        // The dialog does not report a close event, so the audio is restored by a watcher.
        hooked += hook("DefaultImageAd.onCreate", DefaultImageAdFingerprint) { method ->
            method.addInstructions(
                endIndex(method),
                """
                    invoke-static {p0}, $EXTENSION->muteAudioAndWatchDialog(Landroid/app/Dialog;)V
                """.trimIndent()
            )
        }

        // The interstitial ad of the cross promotion SDK is shown in a dialog as well.
        hooked += hook(
            "Cross promotion interstitial",
            CrossPromotionInterstitialOnCreateFingerprint
        ) { method ->
            method.addInstruction(
                injectionIndex(method),
                "invoke-static {p0}, $EXTENSION->muteAudioAndWatchDialog(Landroid/app/Dialog;)V"
            )
        }

        // The video ad of the cross promotion SDK is shown in a dialog as well.
        hooked += hook(
            "Cross promotion video dialog",
            CrossPromotionVideoOnCreateFingerprint
        ) { method ->
            method.addInstruction(
                injectionIndex(method),
                "invoke-static {p0}, $EXTENSION->muteAudioAndWatchDialog(Landroid/app/Dialog;)V"
            )
        }

        // Every ad request arms the generic handling, it mutes the audio as soon as the ad of a
        // network appears and restores it when the ad is gone.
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

        // The activity of the game, the extension watches the lifecycle of the app from there,
        // so the audio of an ad of a network is muted as well.
        hooked += hook("UnityPlayerActivity.onCreate", UnityPlayerActivityOnCreateFingerprint) { method ->
            method.addInstructions(
                injectionIndex(method),
                """
                    invoke-static {}, $EXTENSION->enableMute()V
                    invoke-static {p0}, $EXTENSION->start(Landroid/app/Activity;)V
                """.trimIndent()
            )
        }

        // The init of the ad SDK of the game, it hands over the activity of the game.
        hooked += hook("MattelAdSdk.init", MattelAdSdkInitFingerprint) { method ->
            method.addInstructions(
                injectionIndex(method),
                """
                    invoke-static {}, $EXTENSION->enableMute()V
                    invoke-static {p1}, $EXTENSION->start(Landroid/app/Activity;)V
                """.trimIndent()
            )
        }

        // The ad of the game is on screen.
        hooked += hook("onAdShowedFullScreenContent", AdShownFingerprint) { method ->
            method.addInstruction(
                injectionIndex(method),
                "invoke-static {}, $EXTENSION->muteAudio(Landroid/content/Context;)V"
            )
        }

        // The ad was closed.
        hooked += hook("onAdDismissedFullScreenContent", AdDismissedFingerprint) { method ->
            method.addInstructions(
                injectionIndex(method),
                """
                    invoke-static {}, $EXTENSION->unmuteAudio()V
                    invoke-static {}, $EXTENSION->disarmAd()V
                """.trimIndent()
            )
        }

        // The ad could not be shown, for example because there was no ad to fill the request.
        hooked += hook("onAdFailedToShowFullScreenContent", AdFailedToShowFingerprint) { method ->
            method.addInstructions(
                injectionIndex(method),
                """
                    invoke-static {}, $EXTENSION->unmuteAudio()V
                    invoke-static {}, $EXTENSION->disarmAd()V
                """.trimIndent()
            )
        }

        if (hooked == 0) {
            throw PatchException("Could not find the ad callbacks of the game.")
        }
    }
}
