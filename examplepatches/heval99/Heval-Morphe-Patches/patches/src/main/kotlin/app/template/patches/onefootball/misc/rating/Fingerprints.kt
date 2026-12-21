package app.template.patches.onefootball.misc.rating

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

// The activity observer that shows the "Rate OneFootball" bottom sheet: it asks the launch counter
// whether the threshold is reached, then shows the sheet under its fragment tag.
internal object ShowReviewReminderFingerprint : Fingerprint(
    definingClass = "Lcom/onefootball/android/activity/observer/ShowReviewReminder;",
    name = "onStart",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
    filters = listOf(
        methodCall(
            definingClass = "Lde/motain/iliga/utils/Review;",
            name = "reachedThreshold",
            parameters = listOf("Landroid/content/Context;"),
            returnType = "Z",
        ),
        string("ReviewBottomSheetDialogFragment"),
    ),
)
