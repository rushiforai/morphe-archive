package app.czyeru.patches.simpletimetracker

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.czyeru.patches.shared.Constants.COMPATIBILITY_SIMPLE_TIME_TRACKER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PALETTE_EXTENSION = "Lapp/czyeru/extension/simpletimetracker/OledPalette;"

@Suppress("unused")
val expandedPalettePatch = bytecodePatch(
    name = "Expanded activity palette",
    description = "Adds 12 OLED neon, pastel, and dark slate swatches to the activity color picker.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Return negative ints (opaque 0xFFRRGGBB ARGB colors) as-is before ContextCompat.getColor lookup.
        ResourceRepoGetColorFingerprint.method.addInstructionsWithLabels(
            0,
            """
                if-gez p1, :res_lookup
                return p1
            """,
            ExternalLabel("res_lookup", ResourceRepoGetColorFingerprint.method.getInstruction(0))
        )

        // 2. Append extra swatches to ColorMapper.availableColors before sput-object.
        ColorMapperClinitFingerprint.method.apply {
            val sputIndex = instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.SPUT_OBJECT &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.name == "availableColors"
            }
            if (sputIndex < 0) throw PatchException("ColorMapper.availableColors sput-object not found.")
            val listReg = (instructions[sputIndex] as OneRegisterInstruction).registerA

            addInstructions(
                sputIndex,
                """
                    invoke-static {v$listReg}, $PALETTE_EXTENSION->extend(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$listReg
                """
            )
        }
    }
}
