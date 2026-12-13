/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/media/SaveVoiceButtonPatch.kt
// Kotlin / Morphe Patcher 2.7 / Add direct Save action button inside voice-message More/context menu

package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.IMMUTABLE_LIST
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_MENUS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MENU_DIALOG_PARAMS = "Lcom/facebook/messaging/dialog/MenuDialogParams;"

@Suppress("unused")
val saveVoiceButtonPatch = bytecodePatch(
    name = "Voice message quick-save button",
    description = "Hooks Messenger's message More/context menu params so voice messages expose a direct non-root Save audio action into Music/Messenger. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch, saveVoiceMessagesPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SAVE_VOICE_BUTTON)
        val paramsCls = classDefByOrNull(MENU_DIALOG_PARAMS)
            ?: throw PatchException("Messenger saveVoiceButton: Missing $MENU_DIALOG_PARAMS")
        val ctor = paramsCls.methods.firstOrNull { m ->
            m.name == "<init>" && m.implementation != null &&
                m.implementation!!.instructions.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == IMMUTABLE_LIST && it.name == "copyOf"
                    } == true
                }
        } ?: throw PatchException("Messenger saveVoiceButton: Missing MenuDialogParams.<init> ImmutableList.copyOf")

        var foundMoreSheet = false
        classDefForEach { cls ->
            if (foundMoreSheet || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.methods.any { "MORE_ACTION_DRAWER_MENU_DIALOG_TAG" in it.stringConstants() }) {
                foundMoreSheet = true
            }
        }
        if (!foundMoreSheet) {
            throw PatchException("Messenger saveVoiceButton: Missing MORE_ACTION_DRAWER_MENU_DIALOG_TAG anchor")
        }

        val m = mutableClassDefBy(paramsCls).methods.first { it.hookId() == ctor.hookId() }
        val code = m.implementation!!.instructions.toList()
        val copyIdx = code.indexOfFirst { ins ->
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.definingClass == IMMUTABLE_LIST && it.name == "copyOf"
            } == true
        }
        if (copyIdx < 0 || code.getOrNull(copyIdx + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Messenger saveVoiceButton: Unexpected MenuDialogParams.copyOf layout")
        }
        val listReg = (code[copyIdx + 1] as OneRegisterInstruction).registerA
        m.addInstructions(
            copyIdx + 2,
            """
                invoke-static/range {v$listReg .. v$listReg}, $MEDIA_MENUS_CLASS->injectSaveVoiceAction(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$listReg
                check-cast v$listReg, $IMMUTABLE_LIST
            """.trimIndent(),
        )
    }
}
