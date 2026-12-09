package com.topgboard.voicefirst.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

val fullTranscriptChipPatch = bytecodePatch(
    name = "Full Transcript Suggestion Chip",
    description = "Surfaces Gboard's native momentary 'Full transcript' chip whenever Rambler AI altered what you said, letting you swap to verbatim in one tap.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(voiceFirstExtensionCarrierPatch, voiceFirstFlagsPatch)

    execute {
        // Discover bblt enum's INTENT_REWRITE field dynamically
        val bbltClass = findClassByPredicate("Rambler UserIntent enum") { cls ->
            cls.containsString("INTENT_REWRITE") && cls.containsString("DEFAULT_INTENT_DICTATION")
        }
        val bbltClinit = bbltClass.findMethod("<clinit>") { it.name == "<clinit>" }
        val rewriteFieldRef = run {
            val insns = bbltClinit.implementation!!.instructions
            var found: String? = null
            for (i in insns.indices) {
                if (insns[i].stringLiteralOrNull() == "INTENT_REWRITE") {
                    for (j in i + 1 until minOf(insns.size, i + 8)) {
                        val ref = insns[j].fieldRefOrNull()
                        if (insns[j].opcode == Opcode.SPUT_OBJECT && ref?.definingClass == bbltClass.type) {
                            found = ref.toString()
                            break
                        }
                    }
                }
                if (found != null) break
            }
            found ?: error("INTENT_REWRITE field not found in ${bbltClass.type}")
        }

        // Discover AgenticDictationExtension (kov) and its text-commit method (G)
        val kovClass = findClassByPredicate("AgenticDictationExtension (kov)") { cls ->
            cls.containsString("com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationExtension") &&
                cls.methods.any { m ->
                    m.implementation?.instructions?.any {
                        it.opcode == Opcode.SGET_OBJECT && it.fieldRefOrNull()?.toString() == rewriteFieldRef
                    } == true
                }
        }
        val commitMethod = kovClass.findMethod("AgenticDictationExtension.commitVoiceText") { m ->
            m.implementation?.instructions?.any {
                it.opcode == Opcode.SGET_OBJECT && it.fieldRefOrNull()?.toString() == rewriteFieldRef
            } == true
        }

        val insns = commitMethod.implementation!!.instructions
        val sgetIdx = insns.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT && it.fieldRefOrNull()?.toString() == rewriteFieldRef
        }
        check(sgetIdx >= 2) { "INTENT_REWRITE comparison not found in ${kovClass.type}->${commitMethod.name}" }

        // Pattern around sgetIdx:
        //   sgetIdx - 1: move-object vCommitted, vSrc      (str11 = committed text)
        //   sgetIdx    : sget-object vBool, Lbblt;->d:Lbblt;
        //   sgetIdx + 1: if-ne vIntent, vBool, +4
        //   sgetIdx + 2: const/4 vBool, 0x1
        //   sgetIdx + 3: goto +2
        //   sgetIdx + 4: const/4 vBool, 0x0
        //   sgetIdx + 5: if-eqz vBool, :skip_chip
        check(
            insns[sgetIdx + 1].opcode == Opcode.IF_NE &&
                insns[sgetIdx + 2].opcode == Opcode.CONST_4 &&
                insns[sgetIdx + 3].opcode == Opcode.GOTO &&
                insns[sgetIdx + 4].opcode == Opcode.CONST_4 &&
                insns[sgetIdx + 5].opcode == Opcode.IF_EQZ,
        ) { "Unexpected INTENT_REWRITE branch shape in ${kovClass.type}->${commitMethod.name}" }

        val boolReg = (insns[sgetIdx + 5] as OneRegisterInstruction).registerA
        val committedReg = (insns[sgetIdx - 1] as TwoRegisterInstruction).registerA

        // Discover `move/from16 vAppended, vScratch` just before sgetIdx (sgetIdx - 3)
        val moveAppended = insns.subList(maxOf(0, sgetIdx - 6), sgetIdx)
            .lastOrNull { it.opcode == Opcode.MOVE_FROM16 } as? TwoRegisterInstruction
            ?: error("Could not find isAppendedSpan register before INTENT_REWRITE")
        val appendedHighReg = moveAppended.registerA
        val scratchLowReg = moveAppended.registerB

        // Discover `iget-object vRaw, vBbht, Lbbht;->d:Ljava/lang/String;` just after sgetIdx + 5
        val rawFieldInstIdx = (sgetIdx + 6 until minOf(insns.size, sgetIdx + 30)).firstOrNull { idx ->
            insns[idx].opcode == Opcode.IGET_OBJECT &&
                insns[idx].fieldRefOrNull()?.type == "Ljava/lang/String;"
        } ?: error("Could not find bbht.d raw transcript field read after INTENT_REWRITE")
        val rawFieldInst = insns[rawFieldInstIdx] as TwoRegisterInstruction
        val bbhtReg = rawFieldInst.registerB
        val rawFieldRef = insns[rawFieldInstIdx].fieldRefOrNull()!!

        // Inject right at sgetIdx + 5 (just before `if-eqz vBool, :skip_chip`):
        // If not already INTENT_REWRITE, check VoiceFirstRuntime.shouldShowFullTranscriptForDictation(...)
        val targetIfEqz = insns[sgetIdx + 5]
        commitMethod.addInstructionsWithLabels(
            sgetIdx + 5,
            """
            if-nez v$boolReg, :vf_keep_rewrite
            iget-object v$boolReg, v$bbhtReg, $rawFieldRef
            move/from16 v$scratchLowReg, v$appendedHighReg
            invoke-static {v$boolReg, v$committedReg, v$scratchLowReg}, ${Constants.RUNTIME_CLASS}->shouldShowFullTranscriptForDictation(Ljava/lang/String;Ljava/lang/String;Z)Z
            move-result v$boolReg
            """.trimIndent(),
            ExternalLabel("vf_keep_rewrite", targetIfEqz),
        )
    }
}
