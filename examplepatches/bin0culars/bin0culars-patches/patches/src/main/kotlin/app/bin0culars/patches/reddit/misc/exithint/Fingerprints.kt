package app.bin0culars.patches.reddit.misc.exithint

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private fun exitHintToastFilters() = listOf(
    resourceLiteral(ResourceType.STRING, "tap_again_to_exit"),
    methodCall(
        parameters = listOf("Ljava/lang/CharSequence;", "[Ljava/lang/Object;"),
        location = MatchAfterWithin(5),
    ),
    opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    opcode(Opcode.IPUT_OBJECT, MatchAfterImmediately()),
)

object HomeExitHintFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
    filters = exitHintToastFilters() + listOf(
        string("onBackPressedHandler"),
        newInstance("Lcom/reddit/feedslegacy/switcher/impl/exitapp/RedditExitAppOnDoubleBackClickDelegate\$handleAppExit\$1;"),
    ),
)

object BottomNavExitHintFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/launch/bottomnav/BottomNavBackExitDelegate\$onBackPressedHandler\$1;",
    name = "invoke",
    returnType = "V",
    parameters = listOf(),
    filters = exitHintToastFilters(),
)
