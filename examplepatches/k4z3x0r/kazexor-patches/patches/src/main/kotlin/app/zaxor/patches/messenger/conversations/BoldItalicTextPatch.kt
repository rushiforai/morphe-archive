/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/BoldItalicTextPatch.kt
package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_NAV_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val boldItalicTextPatch = bytecodePatch(
    name = "Markdown bold & italic chat composer",
    description = "Adds Bold and Italic Unicode formatting actions to the text selection menu inside Messenger's composer. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.BOLD_ITALIC_TEXT)

        val targets = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.superclass != "Landroid/widget/EditText;") return@classDefForEach
            val hasRemeasure = cls.methods.any { m ->
                "updateState:TextInputComponent.remeasureForUpdatedText" in m.stringConstants() ||
                    m.implementation?.instructions?.any { ins ->
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                        ref.definingClass == cls.type && cls.methods.any { helper ->
                            helper.name == ref.name &&
                                "updateState:TextInputComponent.remeasureForUpdatedText" in helper.stringConstants()
                        }
                    } == true
            }
            if (!hasRemeasure) return@classDefForEach
            val onSel = cls.methods.firstOrNull {
                it.name == "onSelectionChanged" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("I", "I") &&
                    it.implementation != null
            } ?: return@classDefForEach
            targets.add(cls.type to onSel.hookId())
        }

        if (targets.isEmpty()) {
            throw PatchException("Messenger boldItalicText: Could not find TextInputComponent EditText.onSelectionChanged")
        }
        for ((clsType, methodId) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val selfReg = m.parameterRegister(0)
            m.addInstruction(
                0,
                "invoke-static/range {v$selfReg .. v$selfReg}, $APPEARANCE_NAV_CLASS->onTextFieldSelected(Landroid/view/View;)V",
            )
        }
    }
}
