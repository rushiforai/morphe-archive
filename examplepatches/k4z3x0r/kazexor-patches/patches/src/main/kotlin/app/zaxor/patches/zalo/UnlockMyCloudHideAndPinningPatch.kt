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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val TAB_MSG_CONTEXT_MENU = "Lcom/zing/zalo/ui/maintab/msg/TabMsgContextMenuView;"
private const val HIDDEN_MY_CLOUD_PREFIX = "ENABLE_HIDDEN_CHAT_MY_CLOUD_"
private const val PIN_STRANGER_KEY = "features@pin_setting@enable_pin_stranger"
private const val PIN_OA_KEY = "features@pin_setting@enablePinOA"
private const val PIN_OTHER_KEY = "features@pin_setting@enablePinOther"
private const val PIN_MAX_OTHER_KEY = "features@pin_setting@maxPinOther"

private object TabMsgContextMenuPinHideFingerprint : Fingerprint(
    definingClass = TAB_MSG_CONTEXT_MENU,
    returnType = "Ljava/util/List;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string(HIDDEN_MY_CLOUD_PREFIX),
        string(PIN_STRANGER_KEY),
    ),
)

private object PinEnableOaFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string(PIN_OA_KEY)),
)

private object PinEnableOtherFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string(PIN_OTHER_KEY)),
)

private object PinMaxOtherFingerprint : Fingerprint(
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string(PIN_MAX_OTHER_KEY)),
)

@Suppress("unused")
val unlockMyCloudHideAndPinningPatch = patch(
    name = "Unlock My Cloud hide and pinning",
    description = "Opt-in toggle in Zaxor Settings to allow hiding My Cloud behind a PIN and unlock pinning OA and stranger conversations (up to 10).",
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
        registerApplied(PatchId.UNLOCK_MY_CLOUD_HIDE_AND_PINNING)
        check(TabMsgContextMenuPinHideFingerprint.matchAll(1..1).size == 1)
        check(PinEnableOaFingerprint.matchAll(1..1).size == 1)
        check(PinEnableOtherFingerprint.matchAll(1..1).size == 1)
        check(PinMaxOtherFingerprint.matchAll(1..1).size == 1)

        // 1. TabMsgContextMenuView context menu: My Cloud hide flag (StringBuilder) + pin-stranger flag (String, I).
        val menuMethod = TabMsgContextMenuPinHideFingerprint.method
        val menuInsns = menuMethod.implementation!!.instructions.toList()
        val menuSites = mutableListOf<Pair<Int, Int>>()

        val cloudKeyIdx = menuInsns.indices.single { idx ->
            ((menuInsns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == HIDDEN_MY_CLOUD_PREFIX
        }
        val cloudKeyReg = (menuInsns[cloudKeyIdx] as OneRegisterInstruction).registerA
        val cloudSbIdx = (cloudKeyIdx + 1 until minOf(cloudKeyIdx + 8, menuInsns.size)).first { idx ->
            val ins = menuInsns[idx]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            val secondArg = (ins as? FiveRegisterInstruction)?.registerD
                ?: (ins as? RegisterRangeInstruction)?.let { it.startRegister + 1 }
            ins.opcode in setOf(
                Opcode.INVOKE_DIRECT,
                Opcode.INVOKE_DIRECT_RANGE,
                Opcode.INVOKE_VIRTUAL,
                Opcode.INVOKE_VIRTUAL_RANGE,
            ) &&
                ref != null &&
                ref.definingClass == "Ljava/lang/StringBuilder;" &&
                ref.name in setOf("<init>", "append") &&
                ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                secondArg == cloudKeyReg
        }
        val cloudSbReg = (menuInsns[cloudSbIdx] as? FiveRegisterInstruction)?.registerC
            ?: (menuInsns[cloudSbIdx] as RegisterRangeInstruction).startRegister
        val cloudInvokeIdx = (cloudSbIdx + 1 until minOf(cloudSbIdx + 12, menuInsns.size - 1)).first { idx ->
            val ins = menuInsns[idx]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            val firstArg = (ins as? FiveRegisterInstruction)?.registerC
                ?: (ins as? RegisterRangeInstruction)?.startRegister
            ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                ref != null &&
                ref.returnType == "I" &&
                ref.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/StringBuilder;" &&
                firstArg == cloudSbReg &&
                menuInsns[idx + 1].opcode == Opcode.MOVE_RESULT
        }
        menuSites += (cloudInvokeIdx + 2) to (menuInsns[cloudInvokeIdx + 1] as OneRegisterInstruction).registerA

        val strangerKeyIdx = menuInsns.indices.single { idx ->
            ((menuInsns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == PIN_STRANGER_KEY
        }
        val strangerKeyReg = (menuInsns[strangerKeyIdx] as OneRegisterInstruction).registerA
        val strangerInvokeIdx = (strangerKeyIdx + 1 until minOf(strangerKeyIdx + 16, menuInsns.size - 1)).first { idx ->
            val ins = menuInsns[idx]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            val firstArg = (ins as? FiveRegisterInstruction)?.registerC
                ?: (ins as? RegisterRangeInstruction)?.startRegister
            ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                ref != null &&
                ref.returnType == "I" &&
                ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "I") &&
                firstArg == strangerKeyReg &&
                menuInsns[idx + 1].opcode == Opcode.MOVE_RESULT
        }
        menuSites += (strangerInvokeIdx + 2) to (menuInsns[strangerInvokeIdx + 1] as OneRegisterInstruction).registerA

        menuSites.sortedByDescending { it.first }.forEach { (insertAt, reg) ->
            menuMethod.addInstructions(
                insertAt,
                """
                    invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->unlockMyCloudHideAndPinFlag(I)I
                    move-result v$reg
                """.trimIndent(),
            )
        }

        // 2. Pin-setting gate accessors: enablePinOA()Z, enablePinOther()Z, and maxPinOther()I (Math.max(orig, 10)).
        fun prependBoolTrue(
            method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
            label: String,
        ) {
            val impl = method.implementation!!
            check(impl.registerCount - 1 >= 1) { "${method.definingClass}->${method.name} lacks a free local register" }
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $ZAXOR_EXTRAS->isMyCloudHideAndPinningUnlocked()Z
                    move-result v0
                    if-eqz v0, :$label
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel(label, impl.instructions.first()),
            )
        }

        val pinOaMethod = PinEnableOaFingerprint.method
        val pinOtherMethod = PinEnableOtherFingerprint.method
        val maxPinMethod = PinMaxOtherFingerprint.method

        prependBoolTrue(pinOaMethod, "zaxor_stock_pin_oa")
        prependBoolTrue(pinOtherMethod, "zaxor_stock_pin_other")

        val maxPinInsns = maxPinMethod.implementation!!.instructions.toList()
        val maxKeyIdx = maxPinInsns.indices.single { idx ->
            ((maxPinInsns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == PIN_MAX_OTHER_KEY
        }
        val maxKeyReg = (maxPinInsns[maxKeyIdx] as OneRegisterInstruction).registerA
        val maxInvokeIdx = (maxKeyIdx + 1 until minOf(maxKeyIdx + 12, maxPinInsns.size - 1)).first { idx ->
            val ins = maxPinInsns[idx]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            val firstArg = (ins as? FiveRegisterInstruction)?.registerC
                ?: (ins as? RegisterRangeInstruction)?.startRegister
            ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                ref != null &&
                ref.returnType == "I" &&
                ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "I") &&
                firstArg == maxKeyReg &&
                maxPinInsns[idx + 1].opcode == Opcode.MOVE_RESULT
        }
        val maxPinReg = (maxPinInsns[maxInvokeIdx + 1] as OneRegisterInstruction).registerA
        maxPinMethod.addInstructions(
            maxInvokeIdx + 2,
            """
                invoke-static/range {v$maxPinReg .. v$maxPinReg}, $ZAXOR_EXTRAS->unlockMyCloudMaxPinOther(I)I
                move-result v$maxPinReg
            """.trimIndent(),
        )

        registerHooks(
            PatchId.UNLOCK_MY_CLOUD_HIDE_AND_PINNING,
            menuMethod,
            pinOaMethod,
            pinOtherMethod,
            maxPinMethod,
        )
        attachZaxorSettings("attachUnlockMyCloudPinning")
    }
}
