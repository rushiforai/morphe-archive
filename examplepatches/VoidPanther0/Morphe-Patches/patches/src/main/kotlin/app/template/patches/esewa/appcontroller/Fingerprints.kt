package app.template.patches.esewa.appcontroller

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall

/*
 * AppController.onCreate is large, so the fingerprint anchors on the only
 * boolean literal passed to FirebaseAnalytics.setAnalyticsCollectionEnabled.
 */
object AppControllerOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/f1soft/esewa/resource/volley/AppController;",
    name = "onCreate",
    returnType = "V",
    filters = listOf(
        literal(1),
        methodCall(
            definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
            name = "setAnalyticsCollectionEnabled",
            parameters = listOf("Z"),
            returnType = "V",
        ),
    ),
)
