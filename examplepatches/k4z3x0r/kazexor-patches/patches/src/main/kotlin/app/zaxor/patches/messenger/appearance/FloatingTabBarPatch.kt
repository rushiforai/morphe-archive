/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/FloatingTabBarPatch.kt
// Kotlin / Morphe Patcher 2.7 / Unlock Messenger's native floating pill tab bar (0 hardcoded MC IDs)

package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_W3_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.redexOriginalName
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val floatingTabBarPatch = bytecodePatch(
    name = "Native floating tab bar",
    description = "Enables Messenger's built-in floating pill navigation bar and overlay container using structural M4TabNavigationFragment discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.FLOATING_TAB_BAR)
        var target: Pair<String, String>? = null
        classDefForEach { cls ->
            if (target != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.redexOriginalName() != "M4TabNavigationFragment") return@classDefForEach
            val m = cls.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == "onCreateView" &&
                    it.returnType == "Landroid/view/View;" &&
                    it.implementation != null
            }
            if (m != null) target = cls.type to m.hookId()
        }
        val (clsType, methodId) = target
            ?: throw PatchException("Messenger floatingTabBar: Could not locate M4TabNavigationFragment.onCreateView")

        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        val sites = mutableListOf<Triple<Int, Int, Boolean>>() // (insertAt, reg, isHatchKitGate)

        // 1) Lazy<Boolean>.getValue() -> check-cast Boolean -> booleanValue() -> move-result (overlay gate)
        for (i in 0 until code.size - 4) {
            val c1 = (code[i] as? ReferenceInstruction)?.reference as? MethodReference
            if (c1?.name == "getValue" &&
                code[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                code[i + 2].opcode == Opcode.CHECK_CAST &&
                ((code[i + 2] as ReferenceInstruction).reference as? TypeReference)?.type == "Ljava/lang/Boolean;" &&
                ((code[i + 3] as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == "Ljava/lang/Boolean;->booleanValue()Z" &&
                code[i + 4].opcode == Opcode.MOVE_RESULT
            ) {
                val r = (code[i + 4] as OneRegisterInstruction).registerA
                sites.add(Triple(i + 5, r, false))
            }
        }

        // 2) MobileConfigUnsafeContext->*(J)Z -> move-result inside onCreateView
        // Structurally detect the HatchKit eligibility gate (followed by MessengerHatchKitSession within 26 insns)
        // and force it FALSE (bypass HatchKit rejection) instead of TRUE!
        for (i in 0 until code.size - 1) {
            val ref = (code[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.returnType == "Z" &&
                (ref.definingClass == "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;" ||
                    ref.parameterTypes.lastOrNull()?.toString() == "J") &&
                code[i + 1].opcode == Opcode.MOVE_RESULT
            ) {
                val r = (code[i + 1] as OneRegisterInstruction).registerA
                if (sites.none { it.first == i + 2 }) {
                    val isHatchKitGate = (i + 2 until minOf(code.size, i + 26)).any { j ->
                        val rStr = (code[j] as? ReferenceInstruction)?.reference?.toString()
                        rStr != null && "MessengerHatchKitSession" in rStr
                    }
                    sites.add(Triple(i + 2, r, isHatchKitGate))
                }
            }
        }

        if (sites.isEmpty()) {
            throw PatchException("Messenger floatingTabBar: Matched M4TabNavigationFragment.onCreateView but found 0 pill/overlay boolean gates")
        }

        for ((insertAt, r, isHatchKitGate) in sites.sortedByDescending { it.first }) {
            val helperMethod = if (isHatchKitGate) "floatingTabBarBypassHatchKit" else "floatingTabBarFlag"
            m.addInstructions(
                insertAt,
                """
                    invoke-static/range {v$r .. v$r}, $APPEARANCE_W3_CLASS->$helperMethod(Z)Z
                    move-result v$r
                """.trimIndent(),
            )
        }
    }
}
