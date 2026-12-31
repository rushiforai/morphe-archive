/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/media/FixPhotosPickerPatch.kt
// Independent KazeXor Fragment picker dispatch bridge for non-root Messenger media selection.

package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TYPE_INTENT = "Landroid/content/Intent;"
private const val TYPE_FRAGMENT = "Landroidx/fragment/app/Fragment;"

@Suppress("unused")
val kzxFragmentPickerBridgePatch = bytecodePatch(
    name = "KazeXor Fragment Picker Bridge",
    description = "Route legacy Messenger photo picker dispatches through Fragment.startActivityForResult so external gallery pickers return properly.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    extendWith(EXTENSION_FILE)
    dependsOn(messengerSettingsMenuPatch)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.FIX_PHOTOS_PICKER)

        // KazeXor structural scan: locate Fragment wrapper dispatchers taking (Intent, I)V
        // that read an inner Fragment field and invoke a guarded activity launcher.
        val targets = mutableListOf<Triple<String, String, Int>>()
        classDefForEach { cd ->
            for (m in cd.methods) {
                if (m.returnType != "V" || m.parameterTypes != listOf(TYPE_INTENT, "I")) continue
                val insns = m.implementation?.instructions?.toList() ?: continue
                var hasSelfFragmentField = false
                var callIdx = -1
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn.opcode == Opcode.IGET_OBJECT) {
                        val fref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                        if (fref != null && fref.definingClass == cd.type && fref.type == TYPE_FRAGMENT) {
                            hasSelfFragmentField = true
                        }
                    }
                    if (hasSelfFragmentField && (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_INTERFACE)) {
                        val mref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        if (mref.parameterTypes.size == 3 &&
                            mref.parameterTypes[0] == TYPE_INTENT &&
                            mref.parameterTypes[1] == "I" &&
                            mref.parameterTypes[2] == TYPE_FRAGMENT &&
                            mref.returnType == "Z"
                        ) {
                            callIdx = i
                            break
                        }
                    }
                }
                if (callIdx >= 0) {
                    targets += Triple(cd.type, m.name, callIdx)
                }
            }
        }

        for ((clsType, methodName, idx) in targets) {
            val mutCls = mutableClassDefBy(clsType)
            val mutMethod = mutCls.methods.firstOrNull {
                it.name == methodName && it.parameterTypes == listOf(TYPE_INTENT, "I") && it.returnType == "V"
            } ?: continue
            val insns = mutMethod.instructions.toList()
            val call = insns.getOrNull(idx) as? FiveRegisterInstruction ?: continue
            mutMethod.replaceInstruction(
                idx,
                "invoke-virtual {v${call.registerE}, v${call.registerC}, v${call.registerD}}, " +
                    "$TYPE_FRAGMENT->startActivityForResult(${TYPE_INTENT}I)V",
            )
            if (insns.getOrNull(idx + 1)?.opcode == Opcode.MOVE_RESULT) {
                mutMethod.removeInstruction(idx + 1)
            }
        }
    }
}
