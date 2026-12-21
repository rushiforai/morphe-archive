package app.template.patches.castbox.misc.rating

import app.morphe.patcher.Fingerprint

// The app's own rater (R8-renamed; Castbox 11.27: v6/c, Podcast Republic 9.17: U3/g) keeps its
// state in the "app.rater" preferences. Its gate reads all three rater_* keys (show time, last
// rating, remind count) and answers whether the "rate us" dialog is due: Castbox passes a Context,
// Podcast Republic an Activity. A true answer also starts the timer that later schedules the
// dialog and, after a high rating in it, the Play in-app review. Shared with Podcast Republic,
// which is built on the same code base.
internal object RaterGateFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf("rater_show_time", "rater_last_rate", "rater_remind_times"),
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

// The rater's show(activity): inflates the star dialog, shows it, logs "rate_imp" and stores the
// show time. BaseActivity.onResume calls it directly when the timer flagged the dialog as pending.
internal object RaterShowFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
    strings = listOf("app.rater", "rate_imp", "rater_show_time"),
)
