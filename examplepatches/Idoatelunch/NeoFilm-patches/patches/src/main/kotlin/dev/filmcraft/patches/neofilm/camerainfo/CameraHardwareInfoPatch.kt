package dev.filmcraft.patches.neofilm.camerainfo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.filmcraft.patches.neofilm.shared.SENTINEL_CAMERA_HARDWARE_INFO
import dev.filmcraft.patches.neofilm.shared.SettingsAboutCardFingerprint
import dev.filmcraft.patches.neofilm.shared.resolveSettingsActionHandles
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigBoolean
import dev.filmcraft.patches.neofilm.shared.settingsActionDispatcherPatch
import dev.filmcraft.patches.neofilm.shared.pairIpCompatibilityPatch
import dev.filmcraft.patches.shared.Constants

private const val CAMERA_INFO_CLASS = "Ldev/filmcraft/extension/neofilm/CameraInfoDialog;"

@Suppress("unused")
val cameraHardwareInfoPatch = patch(
    name = "Camera hardware info",
    description = "Adds read-only Camera2 diagnostics showing real sensors, lenses, focal lengths, RAW/manual support, ISO and shutter ranges, resolutions and Camera2 Extensions. Open or copy the hardware report in NeoFilm Settings → FilmCraft → Camera hardware, or tap VERSION in About & Support. This tool changes no hardware capabilities.",
    default = true
) {
    compatibleWith(Constants.COMPATIBILITY_NEOFILM)
    dependsOn(pairIpCompatibilityPatch, settingsActionDispatcherPatch)

    execute {
        setFilmCraftConfigBoolean("isCameraInfoPatchInstalled", true)

        val handles = resolveSettingsActionHandles()
        val aboutMatch = SettingsAboutCardFingerprint
        val aboutMethod = aboutMatch.method
        val insns = aboutMethod.implementation!!.instructions.toList()

        val permIdx = aboutMatch.instructionMatches[1].index
        val versionTitleIdx = aboutMatch.instructionMatches[2].index
        val versionTemplateIdx = aboutMatch.instructionMatches[3].index

        val contextField = aboutMatch.originalClassDef.instanceFields.firstOrNull {
            it.type == "Landroid/content/Context;"
        } ?: throw PatchException("Could not locate Context field on Settings About card")

        var modifierCompanionReg = -1
        for (i in versionTitleIdx - 1 downTo permIdx) {
            val insn = insns[i]
            if (insn.opcode == Opcode.INVOKE_STATIC && insn is ReferenceInstruction) {
                val ref = insn.reference as? MethodReference ?: continue
                if (ref == handles.clickableMethod) {
                    modifierCompanionReg = insn.registersUsed[0]
                    break
                }
            }
        }
        if (modifierCompanionReg < 0) {
            throw PatchException("Could not locate Modifier.Companion register in Settings About card")
        }

        var versionRowIndex = -1
        for (i in (versionTemplateIdx + 1)..insns.lastIndex) {
            val insn = insns[i]
            if ((insn.opcode == Opcode.INVOKE_STATIC_RANGE || insn.opcode == Opcode.INVOKE_STATIC) &&
                insn is ReferenceInstruction
            ) {
                val ref = insn.reference as? MethodReference ?: continue
                if (ref.parameterTypes.size == 7 &&
                    ref.parameterTypes[0] == "Ljava/lang/String;" &&
                    ref.parameterTypes[1] == "Ljava/lang/String;" &&
                    ref.parameterTypes[5] == "I" &&
                    ref.parameterTypes[6] == "I"
                ) {
                    versionRowIndex = i
                    break
                }
            }
        }
        if (versionRowIndex < 0) {
            throw PatchException("Could not locate VERSION SettingsRow invocation")
        }

        val rowRegs = insns[versionRowIndex].registersUsed
        val subtitleReg = rowRegs[1]
        val modifierReg = rowRegs[2]
        val defaultMaskReg = rowRegs[6]

        val p0Reg = aboutMethod.implementation!!.registerCount - (1 + aboutMethod.parameterTypes.size)
        val excluded = (rowRegs + modifierCompanionReg + p0Reg).distinct().toIntArray()
        val regProvider = aboutMethod.getFreeRegisterProvider(versionRowIndex, 4, *excluded)
        val ctxReg = regProvider.getFreeRegister4Bit()
        val handlerReg = regProvider.getFreeRegister4Bit()
        val caseReg = regProvider.getFreeRegister4Bit()
        val nullReg = regProvider.getFreeRegister4Bit()

        val clickableDesc =
            "${handles.clickableMethod.definingClass}->${handles.clickableMethod.name}(${handles.clickableMethod.parameterTypes.joinToString("")})${handles.clickableMethod.returnType}"

        aboutMethod.addInstructions(
            versionRowIndex,
            """
                invoke-static/range { v$subtitleReg .. v$subtitleReg }, $CAMERA_INFO_CLASS->formatVersionSubtitle(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$subtitleReg
                move-object/from16 v$ctxReg, p0
                iget-object v$ctxReg, v$ctxReg, ${aboutMatch.originalClassDef.type}->${contextField.name}:Landroid/content/Context;
                new-instance v$handlerReg, ${handles.lambdaCtor.definingClass}
                const/16 v$caseReg, $SENTINEL_CAMERA_HARDWARE_INFO
                invoke-direct { v$handlerReg, v$ctxReg, v$caseReg }, ${handles.lambdaCtor.definingClass}-><init>(Landroid/content/Context;I)V
                const/4 v$ctxReg, 0x0
                const/4 v$nullReg, 0x0
                const/4 v$caseReg, 0x7
                invoke-static { v$modifierCompanionReg, v$ctxReg, v$nullReg, v$handlerReg, v$caseReg }, $clickableDesc
                move-result-object v$modifierReg
                const/4 v$defaultMaskReg, 0x0
            """
        )
    }
}
