package app.schweizerle.patches.beeper.badges

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.schweizerle.patches.beeper.settings.EXTENSION_PACKAGE
import app.schweizerle.patches.beeper.settings.settingsPatch
import app.schweizerle.patches.shared.Constants.COMPATIBILITY_BEEPER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val BADGES_CLASS = "${EXTENSION_PACKAGE}Badges;"
private const val THEME_COLOR_READS = 3

@Suppress("unused")
val networkBadgePatch = patch(
    name = "Messenger badge",
    description = "Turns the messenger logo at the corner of each avatar into frosted glass, or hides it. " +
        "The style is set in the patch settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        val method = NetworkBadgeFingerprint.method

        // The composer is cast first; its own long field (the composition hash) is skipped. The
        // remaining long reads are theme colors: the disc, the inner disc of monochrome logos and
        // then their tint, which stays. Later index first, so the earlier index stays valid.
        val instructions = method.implementation!!.instructions.toList()
        val composer = instructions.first { it.opcode == Opcode.CHECK_CAST }
            .getReference<TypeReference>()!!.type
        val colorReads = instructions.withIndex()
            .filter { it.value.opcode == Opcode.IGET_WIDE }
            .filter { it.value.getReference<FieldReference>()!!.definingClass != composer }
            .map { it.index }
        if (colorReads.size != THEME_COLOR_READS) {
            throw PatchException("Expected $THEME_COLOR_READS theme color reads in the badge, found ${colorReads.size}")
        }
        listOf("fill" to colorReads[1], "ring" to colorReads[0]).forEach { (hook, index) ->
            val register = method.getInstruction<TwoRegisterInstruction>(index).registerA
            method.addInstructions(
                index + 1,
                """
                    invoke-static/range { v$register .. v${register + 1} }, $BADGES_CLASS->$hook(J)J
                    move-result-wide v$register
                """,
            )
        }

        // v0 is written by the first instruction, so it is free on entry. Returning before the
        // composable opens its group is safe: the style only changes with a restart.
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $BADGES_CLASS->isHidden()Z
                move-result v0
                if-eqz v0, :show
                return-void
            """,
            ExternalLabel("show", method.getInstruction(0)),
        )
    }
}
