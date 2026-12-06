package app.bin0culars.patches.reddit.misc.settingsname

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

object DrawerAdapterBindFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "I"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/reddit/screens/drawer/community/HeaderItem;",
            name = "getTitleResId",
        ),
        methodCall(
            definingClass = "Landroid/widget/TextView;",
            name = "setText",
            parameters = listOf("I"),
        ),
    ),
)

object SettingsRowTitleFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "label_content_policy"),
        methodCall(
            returnType = "Ljava/lang/String;",
            location = MatchAfterWithin(3),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)
