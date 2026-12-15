package app.brokenn.patches.angrybirds.drm

import app.brokenn.patches.angrybirds.shared.Constants.COMPATIBILITY_ANGRY_BIRDS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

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
