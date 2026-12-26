/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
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

/** Resolve the field passed as the value of Bundle.putString for a notification model key. */
internal fun notificationModelStringGetter(model: ClassDef, extraKey: String): String {
    val field = model.methods.flatMap { method ->
        val body = method.implementation?.instructions?.toList().orEmpty()
        body.windowed(3).mapNotNull { (key, read, put) ->
            if (key.opcode != Opcode.CONST_STRING && key.opcode != Opcode.CONST_STRING_JUMBO) return@mapNotNull null
            if (((key as ReferenceInstruction).reference as? StringReference)?.string !=
                extraKey || read.opcode != Opcode.IGET_OBJECT ||
                put.opcode != Opcode.INVOKE_VIRTUAL) return@mapNotNull null
            val methodRef = (put as ReferenceInstruction).reference as? MethodReference ?: return@mapNotNull null
            if (methodRef.definingClass !in setOf("Landroid/os/BaseBundle;", "Landroid/os/Bundle;") ||
                methodRef.name != "putString" || methodRef.returnType != "V" ||
                methodRef.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;", "Ljava/lang/String;")
            ) return@mapNotNull null
            val invoke = put as FiveRegisterInstruction
            if (invoke.registerCount != 3 || invoke.registerD != (key as OneRegisterInstruction).registerA ||
                invoke.registerE != (read as TwoRegisterInstruction).registerA) return@mapNotNull null
            ((read as ReferenceInstruction).reference as? FieldReference)?.takeIf {
                it.definingClass == model.type && it.type == "Ljava/lang/String;"
            }?.name
        }
    }.distinct().single()
    return model.methods.single { method ->
        if (method.returnType != "Ljava/lang/String;" || method.parameterTypes.isNotEmpty() ||
            AccessFlags.STATIC.isSet(method.accessFlags)) return@single false
        val implementation = method.implementation ?: return@single false
        val body = implementation.instructions.toList()
        if (body.size != 2 || body[0].opcode != Opcode.IGET_OBJECT ||
            body[1].opcode != Opcode.RETURN_OBJECT) return@single false
        val read = body[0] as TwoRegisterInstruction
        val ref = (body[0] as ReferenceInstruction).reference as? FieldReference
        ref != null && ref.name == field && ref.definingClass == model.type && ref.type == "Ljava/lang/String;" &&
            read.registerB == implementation.registerCount - 1 &&
            read.registerA == (body[1] as OneRegisterInstruction).registerA
    }.name
}

internal fun notificationSubtypeGetter(model: ClassDef): String =
    notificationModelStringGetter(model, "EXTRA_KEY_SUB_TYPE")

internal val notificationPrivacyShieldPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    // The dispatcher and manifest edits do not require native patches.
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.NOTIFICATION_PRIVACY_SHIELD)
        check(NotificationPrivacyPostFingerprint.matchAll(1..1).size == 1)
        val post = NotificationPrivacyPostFingerprint.method
        val insns = post.implementation!!.instructions.toList()
        val myuType = post.parameterTypes.getOrNull(2)?.toString()
        val hasMyuModel = myuType != null && myuType.startsWith("L")
        if (hasMyuModel) {
            bakeStringStub(NOTIFICATION_PRIVACY, "bakedCidGetter", notificationSubtypeGetter(classDefBy(checkNotNull(myuType))))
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
                    if-nez v$notifReg, :aurora_notify
                    invoke-static {}, $NOTIFICATION_PRIVACY->takeSuppressedOriginal()Landroid/app/Notification;
                    move-result-object v$notifReg
                    goto :aurora_after_notify
                    :aurora_notify
                    $originalInvoke
                    :aurora_after_notify
                    nop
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
