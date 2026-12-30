package app.template.patches.sofascore.details

import app.morphe.patcher.Fingerprint
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.hevalcontrols.hevalReturnEarly
import app.template.patches.shared.hevalcontrols.previewPicturesPatch
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls

internal val HIDE_PREDICTIONS = HevalFeature(
    id = "sofascore.hide_predictions",
    name = "Hide predictions and challenges",
    description = "Hides fan predictions, Pick'em and the weekly challenge reminders.",
    category = SofascoreControlsCategory.MATCH_PAGE,
    default = false,
    icon = "eye_off",
)

// The weekly challenge reminder (a manifest receiver, so its name is kept): onReceive posts the
// "play the weekly challenge" notification.
internal object WeeklyAlarmReceiverFingerprint : Fingerprint(
    definingClass = "Lcom/sofascore/results/weeklyChallenge/WeeklyAlarmReceiver;",
    name = "onReceive",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
)

// The weekly challenge worker's check (26.11.16: WeeklyChallengeWorker.f()Z, kept class): true when the
// user's "weekly_challenge" notification setting exists, is not blocked and its channel is on; the
// work method posts the notification only then. The class's only ()Z method holds that setting name.
internal object WeeklyChallengeWorkerCheckFingerprint : Fingerprint(
    definingClass = "Lcom/sofascore/results/service/WeeklyChallengeWorker;",
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("weekly_challenge"),
)

// A Heval Controls feature, off by default (2026-11-29). The PREDICTIONS Details module and the PICKEM
// quick link are dropped by name at the shared hooks (DetailHooks.kt); the weekly challenge reminder
// receiver returns at once and the worker's "notifications are on" check answers false.
// MMA_POSTMATCH_VOTING is left alone: it is a fan vote on who won, not confirmed as the same feature.
@Suppress("unused")
val hidePredictionsPatch = sofascoreControls.featurePatch(
    HIDE_PREDICTIONS,
    name = "Hide predictions and challenges",
    description = "Hides fan predictions, Pick'em and the weekly challenge reminders.",
    default = true,
    dependencies = setOf(detailModulesHookPatch, quickLinksHookPatch, previewPicturesPatch("sofascore", "hide_predictions")),
) {
    val alarm = WeeklyAlarmReceiverFingerprint.method
    val worker = WeeklyChallengeWorkerCheckFingerprint.method
    alarm.hevalReturnEarly(HIDE_PREDICTIONS.id)
    worker.hevalReturnEarly(HIDE_PREDICTIONS.id, false)
}
