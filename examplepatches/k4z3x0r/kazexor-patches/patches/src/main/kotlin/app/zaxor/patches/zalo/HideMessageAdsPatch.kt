/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private data class MessageAdsMatch(
    val method: MutableMethod,
    val insertionIndex: Int,
    val nextIndex: Int,
)

@Suppress("unused")
val hideMessageAdsPatch = patch(
    name = "Hide ads in Messages",
    description = "Hide Z Instant Ads rows in Zalo's Messages page when enabled in Zaxor Settings.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.HIDE_ADS_IN_MESSAGES)
        var adRowClass: String? = null
        classDefForEach { classDef ->
            if (classDef.superclass != "Ljava/lang/Object;" && classDef.type != "Ljava/lang/Object;") {
                val hasStableAdId = classDef.methods.any { method ->
                    method.returnType == "Ljava/lang/String;" &&
                        method.implementation?.instructions?.any { instruction ->
                            instruction.opcode == Opcode.CONST_STRING &&
                                (instruction as? ReferenceInstruction)?.reference.toString() == "zinstant_ads"
                        } == true
                }
                if (hasStableAdId) {
                    check(adRowClass == null)
                    adRowClass = classDef.type
                }
            }
        }
        val rowClass = checkNotNull(adRowClass)
        val matches = mutableListOf<MessageAdsMatch>()

        classDefForEach { classDef ->
            classDef.methods
                .filter { method ->
                    method.accessFlags and AccessFlags.ABSTRACT.value == 0 &&
                        method.returnType == "V" &&
                        method.parameterTypes == listOf("Ljava/util/ArrayList;") &&
                        method.implementation != null
                }
                .forEach { original ->
                    val instructions = original.implementation!!.instructions.toList()
                    instructions.indices.filter { index ->
                        index + 5 < instructions.size &&
                            instructions[index].opcode == Opcode.NEW_INSTANCE &&
                            (instructions[index] as? ReferenceInstruction)?.reference.toString() == rowClass &&
                            instructions[index + 1].opcode == Opcode.INVOKE_DIRECT &&
                            ((instructions[index + 1] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                                it.definingClass == rowClass && it.name == "<init>" &&
                                    it.parameterTypes.size == 1
                            } == true &&
                            instructions[index + 2].opcode == Opcode.ADD_INT_LIT8 &&
                            instructions[index + 3].opcode == Opcode.INVOKE_VIRTUAL &&
                            (instructions[index + 3] as? ReferenceInstruction)?.reference.toString() ==
                                "Ljava/util/ArrayList;->add(ILjava/lang/Object;)V" &&
                            instructions[index + 4].opcode == Opcode.MOVE &&
                            instructions[index + 5].opcode == Opcode.GOTO
                    }.forEach { index ->
                        val mutableClassDef = mutableClassDefBy(classDef)
                        val method = mutableClassDef.methods.single {
                            it.name == original.name &&
                                it.parameterTypes == original.parameterTypes &&
                                it.returnType == original.returnType
                        }
                        matches.add(MessageAdsMatch(method, index, index + 5))
                    }
                }
        }

        check(matches.size == 1) { "Expected one Messages ad row builder, found ${matches.size}" }
        val match = matches.single()
        val instructions = match.method.implementation!!.instructions.toList()
        val scratchReg = (instructions[match.insertionIndex] as OneRegisterInstruction).registerA
        check(scratchReg < 16) { "Ad row register v$scratchReg out of invoke range" }
        match.method.addInstructionsWithLabels(match.insertionIndex, """
            invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
            move-result-object v$scratchReg
            invoke-static {v$scratchReg}, $MESSAGES_TAB->isMessageAdsHidden(Landroid/content/Context;)Z
            move-result v$scratchReg
            if-eqz v$scratchReg, :zaxor_show_message_ad
            goto :zaxor_next_message_ad
        """.trimIndent(),
            ExternalLabel("zaxor_show_message_ad", instructions[match.insertionIndex]),
            ExternalLabel("zaxor_next_message_ad", instructions[match.nextIndex]),
        )

        registerHooks(PatchId.HIDE_ADS_IN_MESSAGES, match.method)
        attachZaxorSettings("attachMessageAds")
    }
}
