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
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object AutoReplyNotifPosterFingerprint : Fingerprint(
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
val smartAutoReplyPatch = patch(
    name = "Smart auto-reply",
    description = "Opt-in Away / Driving auto-reply that responds to incoming direct message notifications via Android's official RemoteInput Quick Reply action with per-chat cooldown and loop protection.",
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
        registerApplied(PatchId.SMART_AUTO_REPLY)
        check(AutoReplyNotifPosterFingerprint.matchAll(1..1).size == 1)
        val post = AutoReplyNotifPosterFingerprint.method
        check(post.parameters.map { it.type }.take(2) == listOf("I", "Landroid/app/Notification;"))
        val myuType = post.parameterTypes[2].toString()

        // Structurally resolve Lmyu;->Q()Ljava/lang/String; (unique highest-frequency String getter on myu in Lpzu.f).
        val postCode = post.implementation!!.instructions.toList()
        val cidCounts = postCode.mapNotNull { ins ->
            if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@mapNotNull null
            ((ins as ReferenceInstruction).reference as? MethodReference)?.takeIf {
                it.definingClass == myuType && it.parameterTypes.isEmpty() &&
                    it.returnType == "Ljava/lang/String;" && it.name != "toString"
            }?.name
        }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }
        check(cidCounts.isNotEmpty() && (cidCounts.size == 1 || cidCounts[0].value > cidCounts[1].value)) {
            "SmartAutoReply: ambiguous CID getter on $myuType: $cidCounts"
        }
        bakeStringStub(SMART_AUTO_REPLY, "bakedCidGetter", cidCounts[0].key)

        // Hook right before NotificationPrivacyShield.apply (if already patched) or NotificationManager dispatch
        // (Le7i.d) so SmartAutoReply runs AFTER Zalo's notify_skipped / uid_changed / NotificationRules guards
        // and BEFORE NotificationPrivacyShield strips RemoteInput quick-reply actions.
        var dispatchIndices = postCode.withIndex().filter { (_, insn) ->
            (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == NOTIFICATION_PRIVACY && ref.name == "apply"
                } == true
        }.map { it.index }
        if (dispatchIndices.isEmpty()) {
            dispatchIndices = postCode.withIndex().filter { (_, insn) ->
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.returnType == "V" &&
                            ref.parameterTypes.map(CharSequence::toString) == listOf("I", "Landroid/app/Notification;")
                    } == true
            }.map { it.index }
        }
        check(dispatchIndices.isNotEmpty()) { "SmartAutoReply: notification dispatch site not found" }

        val totalRegs = post.implementation!!.registerCount
        val p1 = totalRegs - 3
        val p2 = totalRegs - 2
        val p3 = totalRegs - 1
        val maxDispatch = dispatchIndices.max()
        assertRegistersNotWritten(postCode.take(maxDispatch), intArrayOf(p1, p2, p3), "SmartAutoReply")

        for (idx in dispatchIndices.sortedDescending()) {
            val insn = postCode[idx]
            val refStr = (insn as ReferenceInstruction).reference.toString()
            val originalInvoke = when (insn.opcode) {
                Opcode.INVOKE_STATIC -> {
                    val f = insn as FiveRegisterInstruction
                    val regs = listOf(f.registerC, f.registerD, f.registerE, f.registerF, f.registerG)
                        .take(f.registerCount)
                        .joinToString(", ") { "v$it" }
                    "invoke-static {$regs}, $refStr"
                }
                Opcode.INVOKE_STATIC_RANGE -> {
                    val r = insn as RegisterRangeInstruction
                    "invoke-static/range {v${r.startRegister} .. v${r.startRegister + r.registerCount - 1}}, $refStr"
                }
                Opcode.INVOKE_VIRTUAL -> {
                    val f = insn as FiveRegisterInstruction
                    "invoke-virtual {v${f.registerC}, v${f.registerD}, v${f.registerE}}, $refStr"
                }
                Opcode.INVOKE_VIRTUAL_RANGE -> {
                    val r = insn as RegisterRangeInstruction
                    "invoke-virtual/range {v${r.startRegister} .. v${r.startRegister + r.registerCount - 1}}, $refStr"
                }
                else -> error("Unexpected dispatch opcode at $idx: ${insn.opcode}")
            }
            post.replaceInstruction(
                idx,
                "invoke-static/range {p1 .. p3}, $SMART_AUTO_REPLY->onNotificationPosted(ILandroid/app/Notification;Ljava/lang/Object;)V",
            )
            post.addInstructions(idx + 1, originalInvoke)
        }
        registerHooks(PatchId.SMART_AUTO_REPLY, post)
        attachZaxorSettings("attachSmartAutoReply")
    }
}
