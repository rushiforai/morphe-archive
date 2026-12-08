package app.czyeru.patches.simpletimetracker

import app.czyeru.patches.shared.Constants.COMPATIBILITY_SIMPLE_TIME_TRACKER
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val WALLPAPER_PALETTE = "Lapp/czyeru/extension/simpletimetracker/WallpaperPalette;"

@Suppress("unused")
val paletteMaterialYouPatch = bytecodePatch(
    name = "Wallpaper colors in color picker",
    description = "Adds a row of 9 wallpaper colors to the activity color picker on Android 12+. " +
        "A picked color is saved as a fixed color and does not change with later wallpapers.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)

    extendWith("extensions/extension.mpe")

    execute {
        ColorViewDataInteractorGetColorsViewDataFingerprint.method.apply {
            // The base swatch mapper is built with (instance, customSelected, selectedAppColor, darkMode); those registers
            // are only read until the method returns its list.
            val mapper = instructions.lastOrNull { insn ->
                insn.opcode == Opcode.INVOKE_DIRECT &&
                    ((insn as ReferenceInstruction).reference as MethodReference).let {
                        it.name == "<init>" && it.definingClass.endsWith("ColorViewDataInteractor\$getColorsViewData\$7;")
                    }
            } as? FiveRegisterInstruction
                ?: throw PatchException("getColorsViewData base swatch mapper not found.")

            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (returnIndex < 0) throw PatchException("getColorsViewData has no return-object.")
            val list = (instructions[returnIndex] as OneRegisterInstruction).registerA

            // Replace in place so the branches that jump straight to the return also run the call.
            replaceInstruction(
                returnIndex,
                "invoke-static {v$list, v${mapper.registerD}, v${mapper.registerE}}, " +
                    "$WALLPAPER_PALETTE->addTo(Ljava/util/List;ZLjava/lang/Object;)V"
            )
            addInstruction(returnIndex + 1, "return-object v$list")
        }
    }
}
