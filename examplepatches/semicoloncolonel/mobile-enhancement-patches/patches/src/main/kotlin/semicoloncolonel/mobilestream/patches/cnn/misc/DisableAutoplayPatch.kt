package semicoloncolonel.mobilestream.patches.cnn.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.cnn.shared.Constants

// CNN 26.24.0. The Top Stories feed plays its lead "video loop" cards on their
// own: VideoLoopViewModel builds an androidx.media3 ExoPlayer for the card's
// loopUrl and starts it muted, with no setting to turn it off. initializePlayer
// is the one entry point that creates and starts that player (detachPlayer tears
// it down). Returning before it runs leaves VideoLoopViewState.player null, so
// the card shows its still frame and plays nothing until the card is opened.
// Tapping a card opens the full video through a separate path (VideoLeaf), which
// is unaffected, so videos still play when you tap them.
internal object InitializeLoopPlayerFingerprint : Fingerprint(
    definingClass =
        "Lcom/cnn/mobile/android/phone/eight/core/components/viewmodels/VideoLoopViewModel;",
    name = "initializePlayer",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
)

@Suppress("unused")
val disableAutoplayPatch = bytecodePatch(
    name = "Disable autoplay",
    description = "Stops the lead videos in the Top Stories feed from playing on their own. They play when you tap them.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        InitializeLoopPlayerFingerprint.method.addInstructions(0, "return-void")
    }
}
