package app.schweizerle.patches.beeper.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

/**
 * Composable lambda that builds the rows of the main settings screen.
 * The last filter is the call that emits the "Labs" row:
 * row(modifier, ?, icon, title, subtitle, trailing, bool, bool, float, onClick, composer, changed, changed1, default).
 */
internal object SettingsRowsFingerprint : Fingerprint(
    filters = listOf(
        // painterResource(id, composer, changed) for the icon of the Labs row.
        methodCall(
            returnType = "Landroidx/compose/ui/graphics/painter/",
            parameters = listOf("I", "L", "I"),
            opcode = Opcode.INVOKE_STATIC,
        ),
        resourceLiteral(ResourceType.STRING, "pref_category_labs", location = MatchAfterWithin(4)),
        methodCall(
            definingClass = "Lcom/beeper/chat/booper/settings/",
            returnType = "V",
            opcode = Opcode.INVOKE_STATIC_RANGE,
            location = MatchAfterWithin(40),
        ),
    ),
)
