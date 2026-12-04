package app.brokenn.patches.angrybirds.drm

import app.brokenn.patches.angrybirds.shared.Constants.COMPATIBILITY_ANGRY_BIRDS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

/**
 * The Amazon build starts the Kiwi licensing framework from `App.onCreate`. Without the
 * Amazon Appstore installed Kiwi opens a non-dismissable "Amazon Appstore required" prompt
 * and the game never leaves the background, so `onCreate` is stubbed out and Kiwi never
 * initialises.
 *
 * Every other Kiwi lifecycle hook (`onResume`, `onPause`, ...) routes through
 * `Kiwi.preProcess()`, which bails out while `isInitialized()` is false, so they all become
 * inert on their own and do not need patching.
 */
internal object KiwiCreateFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/android/Kiwi;",
    name = "onCreate",
    parameters = listOf("Landroid/app/Activity;", "Z"),
    returnType = "V",
)

@Suppress("unused")
val removeAmazonKiwiPatch = bytecodePatch(
    name = "Remove Amazon Appstore check",
    description = "Removes the Amazon Appstore licensing check so the game can launch without " +
        "the Amazon Appstore installed.",
) {
    compatibleWith(COMPATIBILITY_ANGRY_BIRDS)

    execute {
        KiwiCreateFingerprint.method.addInstructions(0, "return-void")
    }
}
