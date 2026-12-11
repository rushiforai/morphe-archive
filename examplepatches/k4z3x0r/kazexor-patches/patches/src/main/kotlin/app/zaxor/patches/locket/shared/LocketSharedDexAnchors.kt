/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/LocketSharedDexAnchors.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Shared DEX fingerprints and notification call-site extractors for Locket

package app.zaxor.patches.locket.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LOCKET_NOTIFICATION_TYPE = "Landroid/app/Notification;"
private const val LOCKET_NOTIFICATION_MANAGER_TYPE = "Landroid/app/NotificationManager;"
private const val LOCKET_STRING_TYPE = "Ljava/lang/String;"

/**
 * Shared DEX anchors reused across multiple Locket patches so Firebase Storage upload hooks,
 * VisionCamera Nitro controller hooks, and FCM background notification display hooks resolve once
 * through a single canonical contract.
 */
internal object LocketSharedDexAnchors {

    val firebaseStoragePutFileFingerprint = Fingerprint(
        definingClass = "Lio/invertase/firebase/storage/ReactNativeFirebaseStorageModule;",
        name = "putFile",
        parameters = listOf(
            LOCKET_STRING_TYPE,
            LOCKET_STRING_TYPE,
            LOCKET_STRING_TYPE,
            "Lcom/facebook/react/bridge/ReadableMap;",
            "I",
            "Lcom/facebook/react/bridge/Promise;",
        ),
        returnType = "V",
        accessFlags = listOf(AccessFlags.PUBLIC),
    )

    val nitroCameraControllerSetZoomFingerprint = Fingerprint(
        name = "setZoom",
        parameters = listOf("D"),
        returnType = "Lcom/margelo/nitro/core/Promise;",
        filters = listOf(opcode(Opcode.NEW_INSTANCE)),
    )

    val fcmBackgroundDisplayNotificationFingerprint = Fingerprint(
        strings = listOf("Showing notification"),
        filters = listOf(
            methodCall(
                definingClass = LOCKET_NOTIFICATION_MANAGER_TYPE,
                name = "notify",
            ),
        ),
    )

    /**
     * Extracts the register holding the `android.app.Notification` argument from a 2-arg
     * `NotificationManager.notify(int, Notification)` or 3-arg `notify(String, int, Notification)` call.
     */
    fun extractNotificationRegFromNotifyCall(insn: Instruction): Int? {
        if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return null
        if (ref.definingClass != LOCKET_NOTIFICATION_MANAGER_TYPE || ref.name != "notify") return null
        val twoArg = ref.parameterTypes.size == 2 &&
            ref.parameterTypes[0].toString() == "I" &&
            ref.parameterTypes[1].toString() == LOCKET_NOTIFICATION_TYPE
        val threeArg = ref.parameterTypes.size == 3 &&
            ref.parameterTypes[0].toString() == LOCKET_STRING_TYPE &&
            ref.parameterTypes[1].toString() == "I" &&
            ref.parameterTypes[2].toString() == LOCKET_NOTIFICATION_TYPE
        if (!twoArg && !threeArg) return null
        return when (insn) {
            is FiveRegisterInstruction -> if (twoArg) insn.registerE else insn.registerF
            is RegisterRangeInstruction -> if (twoArg) insn.startRegister + 2 else insn.startRegister + 3
            else -> null
        }
    }
}
