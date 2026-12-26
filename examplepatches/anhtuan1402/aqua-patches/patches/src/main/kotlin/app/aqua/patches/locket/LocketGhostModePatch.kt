package app.aqua.patches.locket

import app.aqua.patches.shared.Constants.COMPATIBILITY_LOCKET
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val LOCKET_PRIVACY = "$LOCKET_EXT/privacy/LocketPrivacy;"

@Suppress("unused")
val locketGhostModePatch = patch(
    name = "Ghost mode (Lockets & Chat)",
    description = "Prevents sending viewed/read receipts for Lockets and group chats (configurable in Aqua Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    dependsOn(locketSettingsCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerLocketSetting("privacyPatchRegistered")

        // 1. Ghost mode for Lockets (block markMomentAsViewed)
        run {
            val method = LocketMarkMomentViewedFingerprint.matchSingle().method
            val body = method.instructions.toList()
            val index = body.indexOfFirst { insn ->
                (insn as? ReferenceInstruction)?.reference?.toString() == "markMomentAsViewed"
            }
            if (index < 0) {
                throw PatchException("Could not locate markMomentAsViewed callable load.")
            }
            val scratch = (body[index] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Viewed-receipt lambda has no target register.")
            method.addInstructions(
                index,
                """
                    invoke-static {}, $LOCKET_PRIVACY->shouldBlockViewedMoment()Z
                    move-result v$scratch
                    if-eqz v$scratch, :send_viewed
                    sget-object v$scratch, Lkotlin/Unit;->a:Lkotlin/Unit;
                    return-object v$scratch
                    :send_viewed
                    nop
                """.trimIndent(),
            )
        }

        // 2. Ghost mode for Chat (block markAsRead)
        run {
            val method = LocketGroupMarkAsReadFingerprint.matchSingle().method
            val body = method.instructions.toList()
            val insertions = body.indices.filter { index ->
                body[index].opcode == Opcode.NEW_INSTANCE &&
                    (body[index] as? ReferenceInstruction)?.reference?.toString() == "Lfa;"
            }
            if (insertions.isEmpty()) {
                throw PatchException("Could not locate markAsRead command sites.")
            }
            for (index in insertions.sortedDescending()) {
                val scratch = (body[index] as OneRegisterInstruction).registerA
                method.addInstructions(
                    index,
                    """
                        invoke-static {}, $LOCKET_PRIVACY->shouldBlockGroupRead()Z
                        move-result v$scratch
                        if-eqz v$scratch, :send_read
                        sget-object v$scratch, Lkotlin/Unit;->a:Lkotlin/Unit;
                        return-object v$scratch
                        :send_read
                        nop
                    """.trimIndent(),
                )
            }
        }
    }
}
