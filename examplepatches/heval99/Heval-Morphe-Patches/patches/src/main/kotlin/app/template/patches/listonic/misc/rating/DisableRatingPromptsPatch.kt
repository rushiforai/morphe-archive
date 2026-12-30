// Based on JoFSlash/morphe-patches (GPL-3.0), https://github.com/JoFSlash/morphe-patches:
// patches/src/main/kotlin/app/jofslash/patches/listonic/prompts/HidePromptsPatch.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: re-anchored on 9.27.1, a patch of its own.

package app.template.patches.listonic.misc.rating

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.listonic.shared.ProfileCarouselFingerprint
import app.template.patches.listonic.shared.dropAddsOfConstant
import app.template.patches.listonic.shared.profileCardEnum
import app.template.patches.shared.Constants.COMPATIBILITY_LISTONIC
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.morphe.patcher.util.findFreeRegister

// The name the rating prompt's trigger sequence is registered under.
internal const val REVIEW_TRAP = "ReviewTrap"

// TriggersManager.register(name, sequence, callback): the kept class's only void
// (String, TriggerSequence, callback) method (the method name itself is R8-renamed).
internal object TriggerRegisterFingerprint : Fingerprint(
    definingClass = "Lcom/listonic/trigger/TriggersManager;",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/listonic/trigger/model/TriggerSequence;", "L"),
    custom = { method, _ -> method.implementation != null },
)

@Suppress("unused")
val disableRatingPromptsPatch = bytecodePatch(
    name = "Disable rating prompts",
    description = "Disables the rating prompt and the rating card on the profile screen.",
) {
    compatibleWith(COMPATIBILITY_LISTONIC)

    execute {
        // 1. The automatic rating prompt is the "ReviewTrap" trigger sequence (app opens, items added,
        // items checked). It is never registered, so it never fires; other sequences register as before.
        TriggerRegisterFingerprint.method.apply {
            val scratch = findFreeRegister(0)
            if (scratch > 15) throw PatchException("Disable rating prompts: no low scratch register in $definingClass->$name")
            addInstructionsWithLabelsChecked(
                0,
                """
                    const-string v$scratch, "$REVIEW_TRAP"
                    invoke-virtual {v$scratch, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v$scratch
                    if-eqz v$scratch, :register
                    return-void
                    :register
                    nop
                """,
            )
        }

        // 2. The profile screen's "Love Listonic?" card is left out of the card row.
        ProfileCarouselFingerprint.method.apply { dropAddsOfConstant(profileCardEnum(), "RateApp") }
    }
}
