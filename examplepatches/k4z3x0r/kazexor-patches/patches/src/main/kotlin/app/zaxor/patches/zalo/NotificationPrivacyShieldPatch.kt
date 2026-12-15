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
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private object NotificationPrivacyPostFingerprint : Fingerprint(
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

internal val notificationPrivacyShieldPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.NOTIFICATION_PRIVACY_SHIELD)
        check(NotificationPrivacyPostFingerprint.matchAll(1..1).size == 1)
        val post = NotificationPrivacyPostFingerprint.method
        val insns = post.implementation!!.instructions.toList()
        val myuType = post.parameterTypes.getOrNull(2)?.toString()
        val hasMyuModel = myuType != null && myuType.startsWith("L")
        if (hasMyuModel) {
            val cidCounts = insns.mapNotNull { ins ->
                if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@mapNotNull null
                ((ins as ReferenceInstruction).reference as? MethodReference)?.takeIf {
                    it.definingClass == myuType && it.parameterTypes.isEmpty() &&
                        it.returnType == "Ljava/lang/String;" && it.name != "toString"
                }?.name
            }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }
            check(cidCounts.isNotEmpty() && (cidCounts.size == 1 || cidCounts[0].value > cidCounts[1].value)) {
                "NotificationPrivacyShield: ambiguous CID getter on $myuType: $cidCounts"
            }
            bakeStringStub(NOTIFICATION_PRIVACY, "bakedCidGetter", cidCounts[0].key)
        }
        // Hook every NotificationManager dispatch site in-place (replaceInstruction + addInstructions)
        // so incoming branch labels always land on NotificationPrivacyShield.apply first, while
        // entry-point hooks (NotificationHistory & NotificationCooldown) still read unmasked content.
        val dispatchIndices = insns.withIndex().filter { (_, insn) ->
            (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.returnType == "V" &&
                        ref.parameterTypes.map(CharSequence::toString) == listOf("I", "Landroid/app/Notification;")
                } == true
        }.map { it.index }
        check(dispatchIndices.isNotEmpty()) { "NotificationManager dispatch call not found in notification poster" }

        val paramStart = post.implementation!!.registerCount -
            (1 + post.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 })
        val p3Reg = paramStart + 3
        val maxDispatch = dispatchIndices.max()
        val p3SafeAtDispatch = hasMyuModel && p3Reg < 16 && runCatching {
            assertRegistersNotWritten(insns.take(maxDispatch), intArrayOf(p3Reg), "NotificationPrivacyShield")
            true
        }.getOrDefault(false)
        var needsEntryContextHook = false
        for (dispatchIdx in dispatchIndices.sortedDescending()) {
            val dispatchInsn = insns[dispatchIdx]
            val ref = (dispatchInsn as ReferenceInstruction).reference as MethodReference
            val refDesc = "${ref.definingClass}->${ref.name}(ILandroid/app/Notification;)V"
            val (recvReg, idReg, notifReg) = when (dispatchInsn) {
                is FiveRegisterInstruction -> Triple(dispatchInsn.registerC, dispatchInsn.registerD, dispatchInsn.registerE)
                is RegisterRangeInstruction -> Triple(
                    dispatchInsn.startRegister,
                    dispatchInsn.startRegister + 1,
                    dispatchInsn.startRegister + 2,
                )
                else -> error("Unexpected invoke instruction format at index $dispatchIdx")
            }
            val applyCall = if (idReg < 16 && notifReg < 16 && p3SafeAtDispatch) {
                "invoke-static {v$idReg, v$notifReg, p3}, $NOTIFICATION_PRIVACY->apply(ILandroid/app/Notification;Ljava/lang/Object;)Landroid/app/Notification;"
            } else if (idReg < 16 && notifReg < 16) {
                if (hasMyuModel) needsEntryContextHook = true
                "invoke-static {v$idReg, v$notifReg}, $NOTIFICATION_PRIVACY->apply(ILandroid/app/Notification;)Landroid/app/Notification;"
            } else {
                check(notifReg == idReg + 1) { "Non-adjacent high registers v$idReg, v$notifReg at notification dispatch" }
                if (hasMyuModel) needsEntryContextHook = true
                "invoke-static/range {v$idReg .. v$notifReg}, $NOTIFICATION_PRIVACY->apply(ILandroid/app/Notification;)Landroid/app/Notification;"
            }
            val originalInvoke = if (recvReg < 16 && idReg < 16 && notifReg < 16) {
                "invoke-virtual {v$recvReg, v$idReg, v$notifReg}, $refDesc"
            } else {
                check(idReg == recvReg + 1 && notifReg == recvReg + 2) {
                    "Non-adjacent high registers v$recvReg, v$idReg, v$notifReg at notification dispatch"
                }
                "invoke-virtual/range {v$recvReg .. v$notifReg}, $refDesc"
            }
            post.replaceInstruction(dispatchIdx, applyCall)
            post.addInstructions(
                dispatchIdx + 1,
                """
                    move-result-object v$notifReg
                    $originalInvoke
                """.trimIndent(),
            )
        }
        if (needsEntryContextHook) {
            post.addInstructions(
                0,
                "invoke-static/range {p3 .. p3}, $NOTIFICATION_PRIVACY->enterPostContext(Ljava/lang/Object;)V",
            )
        }
        registerHooks(PatchId.NOTIFICATION_PRIVACY_SHIELD, post)
        attachZaxorSettings("attachNotificationPrivacyShield")

        // Issue #222: Declare Android 16+ POST_PROMOTED_NOTIFICATIONS permission in AndroidManifest.xml
        // so Honor MagicOS Magic Capsule, Samsung Now Bar, and Android 16/17 Live Updates recognize Zalo
        // in system settings and allow promoted capsule notifications outside the app.
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement ?: return@use
            val permName = "android.permission.POST_PROMOTED_NOTIFICATIONS"
            val existing = root.getElementsByTagName("uses-permission")
            var present = false
            for (i in 0 until existing.length) {
                val el = existing.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == permName) {
                    present = true
                    break
                }
            }
            if (!present) {
                val permEl = manifest.createElement("uses-permission")
                permEl.setAttribute("android:name", permName)
                root.appendChild(permEl)
            }
        }
    }
}
