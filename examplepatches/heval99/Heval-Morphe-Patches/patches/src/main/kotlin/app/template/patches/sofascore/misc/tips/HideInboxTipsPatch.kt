package app.template.patches.sofascore.misc.tips

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.addHevalGate
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.Opcode

internal val HIDE_INBOX_TIPS = HevalFeature(
    id = "sofascore.hide_inbox_tips",
    name = "Hide inbox tips",
    description = "Stops the app from adding its own tips to your inbox.",
    category = SofascoreControlsCategory.POPUPS,
    icon = "tag",
    calm = true,
)

// The coroutine that writes the app's own inbox messages (26.12.07: dyc.invokeSuspend): it walks a fixed
// list (welcome, "no favourites yet", "you have not opened a player yet", ...), skips those already stored
// and saves the next one whose conditions hold. Messages from Sofascore's server are stored elsewhere.
// Another coroutine also looks for "app_session", but only this one tests for the local welcome type.
internal object LocalInboxMessagesFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("app_session", StringComparisonType.EQUALS),
        fieldAccess(
            definingClass = "Lcom/sofascore/model/newNetwork/InboxMessageType;",
            name = "LOCAL_WELCOME",
            opcode = Opcode.SGET_OBJECT,
        ),
    ),
)

// Returning Unit at once is what the coroutine does itself when there is no tip to add. Tips that are
// already in the inbox stay; they can be deleted there.
@Suppress("unused")
val hideInboxTipsPatch = sofascoreControls.featurePatch(HIDE_INBOX_TIPS, default = false) {
    LocalInboxMessagesFingerprint.method.addHevalGate(HIDE_INBOX_TIPS.id) { v ->
        """
            sget-object $v, Lkotlin/Unit;->a:Lkotlin/Unit;
            return-object $v
        """.trimIndent()
    }
}
