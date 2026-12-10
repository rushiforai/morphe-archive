package me.toidicakhia.patches.locket.fixes

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Moments opened from History are past moments ("memory recap"), so a
 * reaction sent from History must carry `from_memory: true`; without the
 * flag the server treats it as a live reaction and the reaction is not
 * registered for the recipient. The native request builder supports the
 * flag but the History sender never sets it.
 *
 * <p>The History sender marks the next request before launching the shared
 * reactToMoment coroutine, and the request constructor consumes the mark
 * by setting its `from_memory` field.
 */
@Suppress("unused")
val locketHistoryReactionPatch = bytecodePatch(
    name = "Fix reactions in History",
    description = "Adds the from_memory flag to reactions sent from History so they " +
        "register for the recipient.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FIXES)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markHistoryReactionPatchApplied()V")
        }

        // Mark History origin right before the shared reaction coroutine is
        // constructed by the History sender.
        val senderMethod = LocketHistoryReactionSenderFingerprint.matchSingle().method
        val senderBody = senderMethod.instructions.toList()
        val launchIndex = senderBody.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString()
                ?.contains("Li75;-><init>") == true
        }
        if (launchIndex < 0) {
            throw PatchException("Could not locate the History reaction launch.")
        }
        senderMethod.addInstruction(
            launchIndex,
            "invoke-static {}, $SETTINGS->markHistoryReactionContext()V"
        )

        // Consume the mark in the request constructor: set the from_memory
        // mask bit and supply Boolean.TRUE as the wrapped value.
        LocketReactToMomentRequestFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {}, $SETTINGS->consumeHistoryReaction()Z
                move-result v0
                if-eqz v0, :stock
                or-int/lit8 p1, p1, 0x8
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                new-instance v1, Lh0g;
                invoke-direct {v1, v0}, Lh0g;-><init>(Ljava/lang/Object;)V
                move-object p5, v1
                :stock
                nop
            """.trimIndent()
        )
    }
}
