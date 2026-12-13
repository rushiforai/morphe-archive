/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/HideTabLabelsPatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_NAV_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val hideTabLabelsPatch = bytecodePatch(
    name = "Icon-only bottom navigation bar",
    description = "Removes text labels beneath bottom navigation icons while keeping accessibility descriptions intact. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_TAB_LABELS)

        var target: Pair<String, String>? = null
        classDefForEach { cls ->
            if (target != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.name != "<init>" || m.implementation == null) continue
                val pts = m.parameterTypes.map { it.toString() }
                if (pts.size == 4 && pts[1] == "Ljava/lang/String;" &&
                    pts[2] == "Ljava/lang/String;" && pts[3] == "Z"
                ) {
                    val strs = m.stringConstants()
                    if ("tabIconContentDescription" in strs && "title" in strs) {
                        target = cls.type to m.hookId()
                        break
                    }
                }
            }
        }
        val (clsType, methodId) = target
            ?: throw PatchException("Messenger hideTabLabels: Could not locate tab descriptor constructor")

        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val titleReg = m.parameterRegister(3)
        val code = m.implementation!!.instructions.toList()
        val storeIdx = code.indexOfFirst { ins ->
            ins.opcode == Opcode.IPUT_OBJECT &&
                (ins as TwoRegisterInstruction).registerA == titleReg &&
                ((ins as ReferenceInstruction).reference as? FieldReference)?.type == "Ljava/lang/String;"
        }
        if (storeIdx < 0) {
            throw PatchException("Messenger hideTabLabels: Could not locate title field store")
        }
        m.addInstructions(
            storeIdx,
            """
                invoke-static/range {v$titleReg .. v$titleReg}, $APPEARANCE_NAV_CLASS->filterTabLabel(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$titleReg
            """.trimIndent(),
        )
    }
}
