package app.sjshb57.patches.qqmusic.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.util.registersUsed

private object VocalAccompanyBadgeFingerprint : Fingerprint(
    definingClass = $$"Lcom/tencent/qqmusiclite/activity/player/song/PlayerSongFragment$viewModelDataSet$1;",
    name = "invoke",
    returnType = "V",
    parameters = listOf("Lcom/tencent/qqmusic/core/song/SongInfo;"),
    filters = listOf(
        methodCall(
            smali = "Lcom/tencent/qqmusiclite/activity/player/accompany/PlayerVocalAccomAdjustManager;->showRedDotOnScene(Ljava/lang/String;)Z"
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately())
    )
)

@Suppress("unused")
val hideVocalAccompanyBadgePatch = patch(
    name = "Hide Vocal Accompaniment Badge",
    description = "Hides the vocal accompaniment badge in the player.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("Player")

    execute {
        val method = VocalAccompanyBadgeFingerprint.method
        val index = VocalAccompanyBadgeFingerprint.instructionMatches[1].index
        val register = method.implementation!!.instructions[index].registersUsed.single()
        method.replaceInstruction(index, "const/4 ${method.registerName(register)}, 0x0")
    }
}
