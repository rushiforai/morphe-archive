/*
 * Adapted from mnhqngl/quang-patches (GPL-3.0). See NOTICE and docs/messenger/THIRD_PARTY_NOTICES.md.
 */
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

private const val LAUNCH_EXTERNAL_MEDIA_PICKER_EVENT =
    "Lcom/facebook/xapp/messaging/feature/externalmedia/events/LaunchExternalMediaPickerEvent;"
private const val FRAGMENT = "Landroidx/fragment/app/Fragment;"
private const val INTENT = "Landroid/content/Intent;"

internal object MediaPickerLaunchForResultFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf(INTENT, "I"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", location = MatchFirst()),
        methodCall(parameters = listOf(INTENT, FRAGMENT, "I"), returnType = "Z"),
    ),
    custom = { method, _ -> (method.implementation?.instructions?.count() ?: 0) <= 12 },
)

private fun Instruction.isEventIntentGet(): Boolean {
    if (opcode != Opcode.IGET_OBJECT) return false
    val ref = (this as ReferenceInstruction).reference as? FieldReference ?: return false
    return ref.definingClass == LAUNCH_EXTERNAL_MEDIA_PICKER_EVENT && ref.type == INTENT
}

private fun Instruction.isSecureLaunchForResult(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL) return false
    val ref = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return ref.returnType == "Z" &&
        ref.parameterTypes.map { it.toString() } == listOf(INTENT, FRAGMENT, "I") &&
        (this as FiveRegisterInstruction).registerCount == 4
}

@Suppress("unused")
val fixPhotosPickerPatch = bytecodePatch(
    name = "Fix Photos picker button not opening",
    description = "Bypasses Meta's SecureContextHelper IntentScope filter on both xapp and legacy media pickers so tapping Photos/Gallery always launches cleanly.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.FIX_PHOTOS_PICKER)

        val candidateTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.methods.any { m -> m.implementation?.instructions?.any { it.isEventIntentGet() } == true }) {
                candidateTypes.add(cls.type)
            }
        }

        var patched = 0
        for (type in candidateTypes) {
            for (method in mutableClassDefBy(type).methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                val getIdx = insns.indexOfFirst { it.isEventIntentGet() }
                if (getIdx < 0) continue
                val callIdx = (getIdx until minOf(getIdx + 16, insns.size))
                    .firstOrNull { insns[it].isSecureLaunchForResult() } ?: continue
                val call = insns[callIdx] as FiveRegisterInstruction
                method.replaceInstruction(
                    callIdx,
                    "invoke-virtual {v${call.registerE}, v${call.registerD}, v${call.registerF}}, " +
                        "$FRAGMENT->startActivityForResult(${INTENT}I)V",
                )
                if (insns.getOrNull(callIdx + 1)?.opcode == Opcode.MOVE_RESULT) {
                    method.removeInstruction(callIdx + 1)
                }
                patched++
            }
        }

        MediaPickerLaunchForResultFingerprint.methodOrNull?.let { m ->
            val igetIdx = MediaPickerLaunchForResultFingerprint.instructionMatches[0].index
            val callIdx = MediaPickerLaunchForResultFingerprint.instructionMatches[1].index
            val fragReg = m.getInstruction<TwoRegisterInstruction>(igetIdx).registerA
            val callInsn = m.getInstruction<FiveRegisterInstruction>(callIdx)
            val p1 = m.parameterRegister(1)
            val p2 = m.parameterRegister(2)
            if (fragReg == callInsn.registerE && fragReg <= 15 && p1 <= 15 && p2 <= 15) {
                m.addInstructions(
                    igetIdx + 1,
                    """
                        invoke-virtual {v$fragReg, v$p1, v$p2}, $FRAGMENT->startActivityForResult(${INTENT}I)V
                        return-void
                    """.trimIndent(),
                )
                patched++
            }
        }

        if (patched == 0) {
            throw PatchException("Messenger fixPhotosPicker: Could not match xapp or legacy media picker handlers")
        }
    }
}
