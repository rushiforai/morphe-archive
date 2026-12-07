package app.fyfix.patches.hidive.player

import app.fyfix.patches.hidive.shared.Constants.COMPATIBILITY_HIDIVE
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val TOGGLES_VIEW_MODEL = "Lcom/diceplatform/doris/ui/view/viewmodels/mutable/TogglesViewModel;"

/**
 * The player settings dialog only shows its developer section, which holds
 * the nerd stats switch, when this flag is on. The flag is off by default and
 * the app never turns it on for normal users.
 */
@Suppress("unused")
val enableNerdStatsPatch = patch(
    name = "Enable nerd stats",
    description = "Shows the developer section that the app hides in the player settings. It " +
        "adds a 'Nerd stats' switch that overlays live playback statistics, such as " +
        "resolution, bitrate, codecs and dropped frames, on the video.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HIDIVE)

    execute {
        val constructor = mutableClassDefBy(TOGGLES_VIEW_MODEL).methods
            .singleOrNull { it.name == "<init>" && it.parameterTypes.isEmpty() }
            ?: throw PatchException("Could not find the constructor of the player toggles.")

        val instructions = constructor.implementation!!.instructions
        val flagIndex = instructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                instruction.opcode == Opcode.IPUT_BOOLEAN &&
                (instruction.reference as? FieldReference)?.let {
                    it.definingClass == TOGGLES_VIEW_MODEL && it.name == "isDevSettingsEnabled"
                } == true
        }

        if (flagIndex < 0) {
            throw PatchException("Could not find where the developer settings flag is set.")
        }

        val register = (instructions.elementAt(flagIndex) as OneRegisterInstruction).registerA

        // The constructor stores the same value in the fields that follow, so
        // the flag is only turned on for its own store and the value is put
        // back right after it.
        constructor.addInstruction(flagIndex, "const/4 v$register, 0x1")
        constructor.addInstruction(flagIndex + 2, "const/4 v$register, 0x0")
    }
}
