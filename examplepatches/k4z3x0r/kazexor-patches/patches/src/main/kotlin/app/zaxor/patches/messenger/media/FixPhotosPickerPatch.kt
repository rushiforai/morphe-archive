/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/media/FixPhotosPickerPatch.kt
// Kotlin / Morphe Patcher / Clean-Room KazeXor direct external Gallery picker launcher bridge

package app.zaxor.patches.messenger.media

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchFirst
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TYPE_EXTERNAL_PICKER_EVENT =
    "Lcom/facebook/xapp/messaging/feature/externalmedia/events/LaunchExternalMediaPickerEvent;"
private const val TYPE_ANDROIDX_FRAGMENT = "Landroidx/fragment/app/Fragment;"
private const val TYPE_ANDROID_INTENT = "Landroid/content/Intent;"

internal object LegacyPickerDispatchFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf(TYPE_ANDROID_INTENT, "I"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", location = MatchFirst()),
        methodCall(parameters = listOf(TYPE_ANDROID_INTENT, TYPE_ANDROIDX_FRAGMENT, "I"), returnType = "Z"),
    ),
    custom = { method, _ -> (method.implementation?.instructions?.count() ?: 0) <= 12 },
)

private fun Instruction.readsExternalPickerIntent(): Boolean {
    if (opcode != Opcode.IGET_OBJECT) return false
    val field = (this as ReferenceInstruction).reference as? FieldReference ?: return false
    return field.definingClass == TYPE_EXTERNAL_PICKER_EVENT && field.type == TYPE_ANDROID_INTENT
}

private fun Instruction.invokesGuardedFragmentLaunch(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL) return false
    val call = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return call.returnType == "Z" &&
        call.parameterTypes.map { it.toString() } == listOf(TYPE_ANDROID_INTENT, TYPE_ANDROIDX_FRAGMENT, "I") &&
        (this as FiveRegisterInstruction).registerCount == 4
}

@Suppress("unused")
val fixPhotosPickerPatch = bytecodePatch(
    name = "Direct external Gallery picker bridge",
    description = "Routes external Gallery/Photos picker intents directly through Fragment.startActivityForResult so tapping Photos/Gallery always launches cleanly on re-signed builds.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.FIX_PHOTOS_PICKER)
        var rewritten = 0

        // 1) Modern xapp event-driven picker handlers
        val eventHandlerTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.methods.any { m -> m.implementation?.instructions?.any { it.readsExternalPickerIntent() } == true }) {
                eventHandlerTypes += cls.type
            }
        }

        for (ownerType in eventHandlerTypes) {
            for (method in mutableClassDefBy(ownerType).methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                val intentReadIdx = insns.indexOfFirst { it.readsExternalPickerIntent() }
                if (intentReadIdx < 0) continue
                val windowEnd = minOf(intentReadIdx + 16, insns.size)
                val dispatchIdx = (intentReadIdx until windowEnd).firstOrNull { insns[it].invokesGuardedFragmentLaunch() }
                    ?: continue
                val call = insns[dispatchIdx] as FiveRegisterInstruction
                method.replaceInstruction(
                    dispatchIdx,
                    "invoke-virtual {v${call.registerE}, v${call.registerD}, v${call.registerF}}, " +
                        "$TYPE_ANDROIDX_FRAGMENT->startActivityForResult(${TYPE_ANDROID_INTENT}I)V",
                )
                if (insns.getOrNull(dispatchIdx + 1)?.opcode == Opcode.MOVE_RESULT) {
                    method.removeInstruction(dispatchIdx + 1)
                }
                rewritten++
            }
        }

        // 2) Legacy fragment picker adapter
        LegacyPickerDispatchFingerprint.methodOrNull?.let { adapter ->
            val fieldIdx = LegacyPickerDispatchFingerprint.instructionMatches[0].index
            val callIdx = LegacyPickerDispatchFingerprint.instructionMatches[1].index
            val fragmentReg = adapter.getInstruction<TwoRegisterInstruction>(fieldIdx).registerA
            val callInsn = adapter.getInstruction<FiveRegisterInstruction>(callIdx)
            val intentReg = adapter.parameterRegister(1)
            val reqCodeReg = adapter.parameterRegister(2)
            if (fragmentReg == callInsn.registerE && fragmentReg <= 15 && intentReg <= 15 && reqCodeReg <= 15) {
                adapter.addInstructions(
                    fieldIdx + 1,
                    """
                        invoke-virtual {v$fragmentReg, v$intentReg, v$reqCodeReg}, $TYPE_ANDROIDX_FRAGMENT->startActivityForResult(${TYPE_ANDROID_INTENT}I)V
                        return-void
                    """.trimIndent(),
                )
                rewritten++
            }
        }

        if (rewritten == 0) {
            throw PatchException("Messenger fixPhotosPicker: No external media picker dispatchers matched")
        }
    }
}
