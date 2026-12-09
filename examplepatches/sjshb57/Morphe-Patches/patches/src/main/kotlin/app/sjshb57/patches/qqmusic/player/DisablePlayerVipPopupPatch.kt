package app.sjshb57.patches.qqmusic.player

import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.Opcode

private object PlayerVipPopupDecisionFingerprint : Fingerprint(
    definingClass = "Lcom/tencent/qqmusiclite/activity/player/MusicPlayerActivity;",
    name = "showDialog",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/tencent/qqmusiclite/business/playerpopup/PlayerPageVipPopupRepo;",
            returnType = "Z",
            parameters = listOf("Lcom/tencent/qqmusic/core/song/SongInfo;", "Z")
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately())
    )
)

@Suppress("unused")
val disablePlayerVipPopupPatch = patch(
    name = "Hide Player Membership Promotions",
    description = "Suppresses the membership marketing popup in the player.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("Player")

    execute {
        val method = PlayerVipPopupDecisionFingerprint.method
        val match = PlayerVipPopupDecisionFingerprint.instructionMatches.last()
        val register = (method.implementation!!.instructions[match.index] as OneRegisterInstruction).registerA
        val opcode = if (register <= 15) "const/4" else "const/16"
        method.replaceInstruction(match.index, "$opcode ${method.registerName(register)}, 0x0")
    }
}
