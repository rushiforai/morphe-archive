// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/HideBlockedPicturesPatch.kt
package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_SAFETY_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.branchTarget
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideBlockedPicturesPatch = bytecodePatch(
    name = "Hide pictures on Blocked list",
    description = "Hides profile pictures on the Blocked accounts list while keeping names and the Unblock button. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_BLOCKED_PICTURES)

        var target: Pair<String, String>? = null
        classDefForEach { cls ->
            if (target != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null) continue
                val strs = m.stringConstants()
                if ("BlockPeopleV2PresenterImpl" in strs &&
                    "user id/phone-number is null/empty when trying to parse the id" in strs
                ) {
                    target = cls.type to m.hookId()
                    break
                }
            }
        }
        val (clsType, methodId) = target
            ?: throw PatchException("Messenger hideBlockedPictures: Missing BlockPeopleV2PresenterImpl builder")

        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        var hooked = false
        for (i in 0 until (code.size - 5).coerceAtLeast(0)) {
            val call = (code[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (call.returnType != "Lcom/facebook/user/model/User;") continue
            if (code[i + 1].opcode != Opcode.MOVE_RESULT_OBJECT) continue
            if (code[i + 2].opcode != Opcode.IF_NEZ) continue
            if (code[i + 3].opcode != Opcode.CONST_4) continue
            if (code[i + 4].opcode != Opcode.IPUT_OBJECT) continue
            val picReg = (code[i + 3] as OneRegisterInstruction).registerA
            val iput = code[i + 4] as TwoRegisterInstruction
            if (iput.registerA != picReg) continue
            val picType = ((code[i + 4] as ReferenceInstruction).reference as? FieldReference)?.type ?: continue
            val storeIdx = i + 4
            // Find the goto jumping back to storeIdx (the known-user path writing a non-null picture)
            val gotoIdx = (storeIdx + 1 until code.size).firstOrNull { j ->
                val op = code[j].opcode
                (op == Opcode.GOTO || op == Opcode.GOTO_16 || op == Opcode.GOTO_32) &&
                    code.branchTarget(j) == storeIdx
            }
            if (gotoIdx != null) {
                m.addInstructions(
                    gotoIdx,
                    """
                        invoke-static/range {v$picReg .. v$picReg}, $PRIVACY_SAFETY_CLASS->filterBlockedListPicture(Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$picReg
                        check-cast v$picReg, $picType
                    """.trimIndent(),
                )
                hooked = true
                break
            }
        }
        if (!hooked) {
            throw PatchException("Messenger hideBlockedPictures: Could not match User->picture store pattern")
        }
    }
}
