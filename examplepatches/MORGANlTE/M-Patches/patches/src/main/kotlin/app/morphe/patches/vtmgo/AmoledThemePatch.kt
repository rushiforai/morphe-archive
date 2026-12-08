package app.morphe.patches.vtmgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodeContext
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

private const val STYLE_DICTIONARY_CLASS = "Lbe/persgroep/vtmgo/theme/gen/LargeStyleDictionary;"

@Suppress("unused")
val amoledThemePatch = patch(
    name = "AMOLED pure-black theme",
    description = "Replaces VTM GO's dark purple backgrounds and surfaces with pure black (#000000) " +
            "for OLED screens. Toggleable at runtime in M-Patches settings."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)
    dependsOn(vtmGoSettingsPatch)

    execute {
        val styleDict = bytecodeContext.mutableClassDefBy(STYLE_DICTIONARY_CLASS)
        var patchedCount = 0

        for (method in styleDict.methods) {
            val isPrimaryBg = method.name.startsWith("getCoreColorNeutrals5")
            val isSurface = method.name.startsWith("getCoreColorNeutrals15") ||
                method.name.startsWith("getCoreColorNeutrals20")
            if (!isPrimaryBg && !isSurface) continue

            val instructions = method.implementation?.instructions?.toList() ?: continue
            val literalIdx = instructions.indexOfFirst { it is WideLiteralInstruction }
            if (literalIdx == -1) continue
            val reg = (instructions[literalIdx] as? OneRegisterInstruction)?.registerA ?: continue

            val helperName = if (isPrimaryBg) {
                "overrideDarkBackgroundColor"
            } else {
                "overrideDarkSurfaceColor"
            }
            method.addInstructions(
                literalIdx + 1,
                """
                    invoke-static {v$reg, v${reg + 1}}, $VTMGO_EXTENSION_UI->$helperName(J)J
                    move-result-wide v$reg
                """
            )
            patchedCount++
        }

        if (patchedCount == 0) {
            throw PatchException("No dark neutral color getters found in $STYLE_DICTIONARY_CLASS")
        }
    }
}
