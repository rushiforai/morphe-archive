package app.morphe.patches.youtube.layout

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.ads.EngagementPanelShowFingerprint
import app.morphe.patches.youtube.ads.installLithoComponentFilter
import app.morphe.patches.youtube.settings.PATCHLAB_PREFS_DESCRIPTOR
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.patches.youtube.settings.registerInstalledPatchKey
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val hidePlayablesPatch = patch(
    name = "Hide Playables and Games",
    description = "Hides YouTube Playables mini-game shelves, cards, and play-next engagement panels " +
        "(PAmini_app_play_next_panel / FEmini_app_destination) with a toggle in PatchLab settings.",
    default = false,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)
    extendWith(::playablesBlockHelperDex)

    execute {
        registerInstalledPatchKey("hide_playables")

        installLithoComponentFilter(
            helperMethodName = "patchlab_filterPlayablesComponent",
            predicateDescriptor = PLAYABLES_BLOCK_HELPER_DESCRIPTOR,
            predicateMethodName = "isPlayablesLithoComponent",
            enabledCheckDescriptor = PATCHLAB_PREFS_DESCRIPTOR,
            enabledCheckMethodName = "isHidePlayables",
        )

        EngagementPanelShowFingerprint.methodOrNull?.let { method ->
            val insns = method.instructions.toList()
            val initCallIdx = insns.indexOfFirst { insn ->
                (insn.opcode == Opcode.INVOKE_DIRECT || insn.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                    insn.getReference<MethodReference>()?.let { mr ->
                        mr.name == "<init>" &&
                            mr.parameterTypes.size == 3 &&
                            mr.parameterTypes[1].toString() == "Ljava/lang/String;"
                    } == true
            }
            if (initCallIdx > 0) {
                val initRef = insns[initCallIdx].getReference<MethodReference>()!!
                val newInstIdx = (initCallIdx - 1 downTo 0).firstOrNull { idx ->
                    insns[idx].opcode == Opcode.NEW_INSTANCE &&
                        insns[idx].getReference<TypeReference>()?.type == initRef.definingClass
                } ?: throw PatchException("Missing NEW_INSTANCE for ${initRef.definingClass}")
                val scratchReg = (insns[newInstIdx] as OneRegisterInstruction).registerA
                val idReg = (insns[initCallIdx] as FiveRegisterInstruction).registerE
                val moveCmd = if (scratchReg <= 15 && idReg <= 15) {
                    "move-object v$scratchReg, v$idReg"
                } else {
                    "move-object/from16 v$scratchReg, v$idReg"
                }
                method.addInstructionsWithLabels(
                    newInstIdx,
                    """
                        $moveCmd
                        check-cast v$scratchReg, Ljava/lang/String;
                        invoke-static/range { v$scratchReg .. v$scratchReg }, $PLAYABLES_BLOCK_HELPER_DESCRIPTOR->shouldHidePlayablesPanel(Ljava/lang/String;)Z
                        move-result v$scratchReg
                        if-eqz v$scratchReg, :allow_playables_panel
                        const/4 v0, 0x0
                        return-object v0
                        :allow_playables_panel
                        nop
                    """.trimIndent(),
                )
            }
        }
    }
}
