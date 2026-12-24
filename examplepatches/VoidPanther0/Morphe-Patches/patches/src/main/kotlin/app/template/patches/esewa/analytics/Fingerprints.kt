package app.template.patches.esewa.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance

/*
 * The only shell sink that forwards events to FirebaseAnalytics. The class,
 * name and parameters already pin it; the filters keep the match on the
 * Firebase call even if the method is moved or overloaded.
 */
object FirebaseAnalyticsTrackerLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/esewa/analytics/internal/tracker/FirebaseAnalyticsTracker;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
    filters = listOf(
        newInstance(type = "Landroid/os/Bundle;"),
        methodCall(
            definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
            name = "logEvent",
            parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
            returnType = "V",
        ),
    ),
)
