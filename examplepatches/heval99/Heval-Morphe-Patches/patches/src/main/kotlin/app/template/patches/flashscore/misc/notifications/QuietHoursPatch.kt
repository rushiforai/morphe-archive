package app.template.patches.flashscore.misc.notifications

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.flashscore.controls.FlashscoreControlsCategory
import app.template.patches.flashscore.controls.flashscoreControls
import app.template.patches.flashscore.spoiler.classByToString
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeatureKind
import app.template.patches.shared.hevalcontrols.HevalListFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt

internal const val QUIET_HOURS = "Lapp/template/extension/hevalcontrols/QuietHours;"

/** NotificationDataCustom.toString() starts with this: the data every own alert is shown from. */
internal const val ALERT_DATA_TO_STRING = "NotificationDataCustom(channelId="

internal val FLASHSCORE_QUIET_HOURS = HevalListFeature(
    id = "flashscore.quiet_hours",
    name = "Quiet hours",
    description = "Drops alerts between two times you pick. They don't arrive later.",
    category = FlashscoreControlsCategory.NOTIFICATIONS,
    icon = "bell",
    kind = HevalFeatureKind.HOURS,
)

/** `if (QuietHours.active(id)) <quiet>` at entry; v0 is a local and nothing is live yet. */
private fun MutableMethod.quietGate(quiet: String) = addInstructionsWithLabelsChecked(
    0,
    """
        const-string v0, "${FLASHSCORE_QUIET_HOURS.id}"
        invoke-static { v0 }, $QUIET_HOURS->active(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :heval_stock
    """.trimIndent() + "\n" + quiet,
    ExternalLabel("heval_stock", getInstruction(0)),
)

// Quiet hours (2026-12-24, owner request): no times picked is stock. Between the two times
// 1. the one method that shows the app's alerts (match, race, news and marketing pushes) returns at once, and
// 2. the check whether an alert may be spoken answers false.
// Audio commentary, casting, the player and background work use other channels and stay. A push that Android shows by
// itself (one with its own notification part) never reaches the app, so it still arrives.
@Suppress("unused")
val quietHoursPatch = flashscoreControls.featurePatch(
    FLASHSCORE_QUIET_HOURS,
    description = "Adds quiet hours for match and news alerts.",
    default = true,
) {
    classDefBy(QUIET_HOURS)

    val post = PostAlertFingerprint.method
    val data = classByToString(ALERT_DATA_TO_STRING)
    if (post.parameterTypes[1].toString() != data.type) {
        throw PatchException("${post.definingClass}->${post.name} shows ${post.parameterTypes[1]}, expected ${data.type}")
    }
    val voice = VoiceAlertFingerprint.method
    // Both are instance methods: `this` and the parameters (a long takes two registers).
    listOf(post to 3, voice to 4).forEach { (method, parameters) ->
        if (method.implementation!!.registerCount <= parameters) throw PatchException("${method.definingClass}->${method.name} has no local register for the quiet hours gate")
        method.requireNoBranchTargetAt(0, "Quiet hours gate")
    }

    post.quietGate("return-void")
    voice.quietGate("const/4 v0, 0x0\nreturn v0")
}
