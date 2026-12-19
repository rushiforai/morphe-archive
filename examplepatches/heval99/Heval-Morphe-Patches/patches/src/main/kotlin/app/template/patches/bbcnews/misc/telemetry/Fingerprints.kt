package app.template.patches.bbcnews.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

// The app's ActivityLifecycleCallbacks (R8-renamed, registered in MainApplication.onCreate) starts
// comScore on the first resumed activity: it builds the publisher configuration, calls
// com.comscore.Analytics.start(Context) and sets the "started" flag that the consent and auth
// helpers check before they touch comScore. It is the only app-side caller of Analytics.start.
object ComscoreStartFingerprint : Fingerprint(
    name = "onActivityResumed",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/comscore/Analytics;", name = "start"),
    ),
)
