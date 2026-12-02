package id.ikuradachi.patches.crunchyroll.player.keepawake

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

object PlayerEventListenerOnPlayWhenReadyChangedFingerprint : Fingerprint(
    name = "onPlayWhenReadyChanged",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Z", "I"),
    filters = listOf(
        string("\$this\$set"),
        methodCall(name = "isPlaying", returnType = "Z"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Landroidx/media3/ui/PlayerView;"),
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "setKeepScreenOn",
            parameters = listOf("Z"),
            returnType = "V",
        ),
    ),
)

fun createBasePlayerIsPlayingFingerprint(basePlayerClass: String) = Fingerprint(
    definingClass = basePlayerClass,
    name = "isPlaying",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        methodCall(returnType = "I"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
        literal(3, location = InstructionLocation.MatchAfterImmediately()),
        opcode(Opcode.IF_NE, InstructionLocation.MatchAfterImmediately()),
        methodCall(returnType = "Z", location = InstructionLocation.MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, InstructionLocation.MatchAfterImmediately()),
        methodCall(returnType = "I", location = InstructionLocation.MatchAfterImmediately()),
    ),
)
