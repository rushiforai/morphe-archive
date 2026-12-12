package app.ilko.patches.reddit.notifications

import app.ilko.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val fixPhoneLinkNotificationsPatch = patch(
    name = "Fix Phone Link notifications",
    description = "Prevents Reddit from setting FLAG_GROUP_SUMMARY on individual notifications so Link to Windows forwards them to PC.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)

    execute {
        NotificationSetGroupSummaryFingerprint.let { fp ->
            val callIndex = fp.instructionMatches.first().index
            fp.method.apply {
                val callInsn = getInstruction(callIndex)
                val boolReg = when (callInsn) {
                    is FiveRegisterInstruction -> callInsn.registerD
                    is RegisterRangeInstruction -> callInsn.startRegister + 1
                    else -> error("Unexpected setGroupSummary instruction: ${callInsn.opcode}")
                }
                val constZero = if (boolReg < 16) {
                    "const/4 v$boolReg, 0x0"
                } else {
                    "const/16 v$boolReg, 0x0"
                }

                if (callIndex > 0) {
                    val prev = getInstruction(callIndex - 1)
                    if (prev.opcode == Opcode.IGET_BOOLEAN &&
                        prev is TwoRegisterInstruction &&
                        prev.registerA == boolReg
                    ) {
                        replaceInstruction(callIndex - 1, constZero)
                        return@apply
                    }
                }
                addInstruction(callIndex, constZero)
            }
        }
    }
}

@Suppress("unused")
val highImportanceNotificationsChannelPatch = patch(
    name = "High-importance notifications channel",
    description = "Creates the default Reddit notifications channel with IMPORTANCE_HIGH (4) so Windows Phone Link shows banners on fresh installs.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)

    execute {
        CreateNotificationChannelsFingerprint.let { fp ->
            val callIndex = fp.instructionMatches.last().index
            fp.method.apply {
                val callInsn = getInstruction(callIndex)
                val impReg = when (callInsn) {
                    is FiveRegisterInstruction -> callInsn.registerF
                    is RegisterRangeInstruction -> callInsn.startRegister + 3
                    else -> error("Unexpected NotificationChannel.<init> instruction: ${callInsn.opcode}")
                }
                val constHigh = if (impReg < 16) {
                    "const/4 v$impReg, 0x4"
                } else {
                    "const/16 v$impReg, 0x4"
                }
                addInstruction(callIndex, constHigh)
            }
        }
    }
}
