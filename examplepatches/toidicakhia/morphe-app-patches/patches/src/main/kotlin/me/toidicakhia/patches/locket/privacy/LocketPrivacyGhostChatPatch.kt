package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Suppresses group-chat read receipts. The mark-as-read flow builds its
 * `markAsRead` command at two sites and sends it through the generic command
 * sender; while Ghost mode is on, both sites return CONFIRMED instead, so
 * the other person is not told the messages were read. The switch defaults
 * to off.
 */
@Suppress("unused")
val locketPrivacyGhostChatPatch = bytecodePatch(
    name = "Ghost mode for chat",
    description = "Stops Locket from telling the other person that you read their chat " +
        "messages. Your own unread state still updates. Off by default; enable it in " +
        "Locket Extra. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markGhostChatPatchApplied()V")
        }

        val method = LocketGroupMarkAsReadFingerprint.matchSingle().method
        val body = method.instructions.toList()
        val insertions = body.indices.filter { index ->
            body[index].opcode == Opcode.NEW_INSTANCE &&
                (body[index] as? ReferenceInstruction)?.reference?.toString() == "Lha;"
        }
        if (insertions.isEmpty()) {
            throw PatchException("Could not locate the markAsRead command sites.")
        }
        for (index in insertions.sortedDescending()) {
            // The new-instance at the insertion point writes its destination
            // register next, so that register is dead there and safe as scratch.
            val scratch = (body[index] as OneRegisterInstruction).registerA
            method.addInstructions(
                index,
                """
                    invoke-static {}, $SETTINGS->isGhostChatActive()Z
                    move-result v$scratch
                    if-eqz v$scratch, :send
                    sget-object v$scratch, Lnw6;->a:Lnw6;
                    return-object v$scratch
                    :send
                    nop
                """.trimIndent()
            )
        }
    }
}
