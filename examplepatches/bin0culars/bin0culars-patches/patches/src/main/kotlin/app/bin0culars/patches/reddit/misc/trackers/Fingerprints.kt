package app.bin0culars.patches.reddit.misc.trackers

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

object AppsFlyerInitFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Lcom/appsflyer/AppsFlyerLib;",
            name = "init",
        ),
    ),
)

object AppsFlyerStartFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lcom/appsflyer/AppsFlyerLib;",
            name = "start",
            parameters = listOf("Lcom/appsflyer/share/attribution/AppsFlyerRequestListener;"),
        ),
    ),
)
