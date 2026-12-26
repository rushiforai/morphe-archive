package app.template.patches.esewa.plotline

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance

/*
 * The single sink that forwards analytics events to Plotline. Disabling it
 * stops tracking but can also remove Plotline in-app messages and flows.
 */
object PlotlineTrackerLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/esewa/analytics/internal/tracker/PlotlineTracker;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
    filters = listOf(
        newInstance(type = "Lorg/json/JSONObject;"),
        methodCall(
            definingClass = "Lcom/esewa/analytics/plotline/manager/PlotlineManager;",
            name = "d",
            parameters = listOf("Ljava/lang/String;", "Lorg/json/JSONObject;"),
            returnType = "V",
        ),
    ),
)
