package app.agcclean.patches.photos

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

/** Photos has an old and a new version of the method that asks. The new one takes a fourth boolean. */
private open class AskBeforeTrashingFingerprint(booleans: Int) : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L") + List(booleans) { "Z" },
    strings = listOf("confirm_move_to_trash"),
)

private object OldAskBeforeTrashingFingerprint : AskBeforeTrashingFingerprint(3)

private object NewAskBeforeTrashingFingerprint : AskBeforeTrashingFingerprint(4)

@Suppress("unused")
val skipTrashConfirmationPatch = patch(
    name = "Skip trash confirmation",
    description = "Moves photos to the trash without asking first. They can still be restored from the trash.",
    default = true,
) {
    compatibleWith(GOOGLE_PHOTOS)

    execute {
        // The first boolean parameter says that the user has already confirmed.
        listOf(OldAskBeforeTrashingFingerprint, NewAskBeforeTrashingFingerprint).forEach {
            it.method.addInstruction(0, "const/4 p3, 0x1")
        }
    }
}
