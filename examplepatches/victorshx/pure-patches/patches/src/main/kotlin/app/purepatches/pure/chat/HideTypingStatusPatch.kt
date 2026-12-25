package app.purepatches.pure.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.purepatches.pure.settings.patchesSettingsPatch
import app.purepatches.pure.shared.Constants.COMPATIBILITY_PURE
import app.purepatches.pure.shared.PREFS_CLASS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal object OutgoingTypingFingerprint : Fingerprint(
    definingClass = "Lapp/pure/core/messages/helpers/TypingManagerImpl\$observeOutgoingTyping\$1;",
    name = "invokeSuspend",
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Lkotlin/Unit;", type = "Lkotlin/Unit;")
    )
)

@Suppress("unused")
val hideTypingStatusPatch = patch(
    name = "Hide typing status",
    description = "Stops telling your chat partner when you are typing or recording.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PURE)

    dependsOn(patchesSettingsPatch)

    execute {
        OutgoingTypingFingerprint.let {
            val unit = it.method.getInstruction<ReferenceInstruction>(it.instructionMatches.first().index).reference
            it.method.addInstructions(
                0,
                """
                    invoke-static { }, $PREFS_CLASS->typing()Z
                    move-result t0
                    if-eqz t0, :vs_off
                    sget-object v0, $unit
                    return-object v0
                    :vs_off
                """
            )
        }
    }
}
