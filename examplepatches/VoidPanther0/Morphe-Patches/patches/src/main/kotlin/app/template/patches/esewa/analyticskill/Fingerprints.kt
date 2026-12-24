package app.template.patches.esewa.analyticskill

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall

/*
 * AnalyticsManager.a(Event) fans one event out to the Firebase, Facebook and
 * Plotline trackers. The mapped target field and the tracker call pin it.
 */
object AnalyticsManagerDispatchFingerprint : Fingerprint(
    definingClass = "Lcom/esewa/analytics/publicapi/AnalyticsManager;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lcom/esewa/analytics/publicapi/model/Event;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Lcom/esewa/analytics/publicapi/model/Event;",
            name = "c",
            type = "Lcom/esewa/analytics/publicapi/model/Target;",
        ),
        methodCall(
            definingClass = "Lcom/esewa/analytics/internal/tracker/AnalyticsTracker;",
            name = "logEvent",
            parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
        ),
    ),
)
