/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object PerContactCompatBuilderFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(definingClass = "Landroid/app/Notification\$Builder;", name = "setSmallIcon",
            parameters = listOf("I", "I")),
        methodCall(definingClass = "Landroid/app/Notification\$Builder;", name = "setColor"),
    ),
)

private object PerContactNotifPosterFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I", "Landroid/app/Notification;", "L"),
    filters = listOf(
        string("notify_skipped"),
        string("uid_changed"),
        string("com.zing.zalo.intent.action.DELETE_NOTIFICATION"),
        string("com.zing.zalo.intent.action.OPEN_NOTIFICATION"),
        string("EXTRA_DATA_WRAP_NOTIFICATION_AUTO_CANCEL"),
    ),
)

@Suppress("unused")
val perContactSoundPatch = patch(
    name = "Per-contact sounds",
    description = "Assign unique notification alert sounds per contact or VIP group via Chat Info, Conversation long-press menu, and Zaxor Settings.",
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

    dependsOn(nativeSignaturePatch, customSoundsPatch, chatInfoRowsPatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.PER_CONTACT_SOUNDS)
        check(PerContactCompatBuilderFingerprint.matchAll(1..1).size == 1)
        check(PerContactNotifPosterFingerprint.matchAll(1..1).size == 1)

        val post = PerContactNotifPosterFingerprint.originalMethod
        val myuType = post.parameterTypes[2].toString()
        val cidCounts = post.implementation!!.instructions.mapNotNull { ins ->
            if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@mapNotNull null
            ((ins as ReferenceInstruction).reference as? MethodReference)?.takeIf {
                it.definingClass == myuType && it.parameterTypes.isEmpty() &&
                    it.returnType == "Ljava/lang/String;" && it.name != "toString"
            }?.name
        }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }
        check(cidCounts.isNotEmpty() && (cidCounts.size == 1 || cidCounts[0].value > cidCounts[1].value)) {
            "PerContactSound: ambiguous CID getter on $myuType: $cidCounts"
        }
        bakeStringStub(
            PER_CONTACT_SOUNDS,
            "bakedMyuClassName",
            myuType.removePrefix("L").removeSuffix(";").replace('/', '.'),
        )
        bakeStringStub(PER_CONTACT_SOUNDS, "bakedCidGetter", cidCounts[0].key)

        val compatInit = PerContactCompatBuilderFingerprint.method
        val insns = compatInit.implementation!!.instructions.toList()
        val factoryIdx = insns.indices.single { idx ->
            val ins = insns[idx]
            (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                    ref.returnType == "Landroid/app/Notification\$Builder;" &&
                        ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "Ljava/lang/String;")
                } == true
        }
        check(insns[factoryIdx + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        val p1Reg = compatInit.implementation!!.registerCount - 1
        assertRegistersNotWritten(insns.take(factoryIdx), intArrayOf(p1Reg), "PerContactSound compatInit")
        val factoryInsn = insns[factoryIdx]
        val factoryRef = (factoryInsn as ReferenceInstruction).reference.toString()
        val originalFactoryInvoke = when (factoryInsn) {
            is FiveRegisterInstruction -> "invoke-static {v${factoryInsn.registerC}, v${factoryInsn.registerD}}, $factoryRef"
            is RegisterRangeInstruction ->
                "invoke-static/range {v${factoryInsn.startRegister} .. v${factoryInsn.startRegister + factoryInsn.registerCount - 1}}, $factoryRef"
            else -> error("Unexpected factory invoke format at $factoryIdx")
        }
        // Insert pop after move-result-object first, then replace factoryIdx in-place with push + original invoke
        // so any branch targeting factoryIdx always executes pushCompatBuilder first.
        compatInit.addInstructions(
            factoryIdx + 2,
            "invoke-static {}, $PER_CONTACT_SOUNDS->popCompatBuilder()V",
        )
        compatInit.replaceInstruction(
            factoryIdx,
            "invoke-static/range {p1 .. p1}, $PER_CONTACT_SOUNDS->pushCompatBuilder(Ljava/lang/Object;)V",
        )
        compatInit.addInstructions(factoryIdx + 1, originalFactoryInvoke)

        installSharedConversationMenuHook(PatchId.PER_CONTACT_SOUNDS)
        enableConversationMenuContributor("isPerContactSoundPatchApplied")
        registerChatInfoRowFeature(PatchId.PER_CONTACT_SOUNDS, PER_CONTACT_SOUNDS)
        registerHooks(PatchId.PER_CONTACT_SOUNDS, compatInit)
        attachZaxorSettings("attachPerContactSounds")
    }
}
