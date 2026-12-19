package app.template.patches.onefootball.misc.time

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess

// The home-screen news widget's own "5m" formatter (Context, time, now, minResolution, transition);
// the only relative time that does not go through DateUtils. Its R$plurals reads are unique to it.
internal object WidgetRelativeTimeFingerprint : Fingerprint(
    definingClass = "Lde/motain/iliga/utils/DateTimeUtils;",
    name = "formatRelativeTime",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;", "J", "J", "J", "J"),
    filters = listOf(
        fieldAccess(definingClass = "Lcom/onefootball/android/core/R\$plurals;", name = "date_relative_minute"),
    ),
)
