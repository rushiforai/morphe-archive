package app.template.patches.futbin.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal const val COMSCORE_ANALYTICS = "Lcom/comscore/Analytics;"

// FbApplication's comScore starter: builds the publisher configuration for the app's publisher ID
// ("7161055"), adds it to Analytics.getConfiguration() and calls Analytics.start(Context). The comScore
// SDK keeps its class names; the app method is R8-renamed, so it is matched by the ID and the calls.
internal object ComScoreStartFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("7161055"),
        methodCall(definingClass = COMSCORE_ANALYTICS, name = "getConfiguration"),
        methodCall(definingClass = COMSCORE_ANALYTICS, name = "start", parameters = listOf("Landroid/content/Context;")),
    ),
)
