package app.x70ny0.patches.rtpcommon

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.returnEarly
import app.x70ny0.patches.shared.noOp

private const val CONVIVA = "Lcom/conviva/sdk/ConvivaAnalytics;"
private const val SYSTEM_INTERFACE = "Lcom/conviva/api/system/SystemInterface;"

// The Gemius and Conviva analytics SDKs ship in both the RTP Play TV and mobile builds with the
// same non-obfuscated class and method names, so these no-op recipes are shared. Each app's own
// obfuscated wrappers and any extra, build-specific calls stay in that app's patch.

/** GemiusSdk.init and the Gemius consent-source config do nothing, so Gemius never initialises. */
internal fun noOpGemiusInit() {
    noOp("Lcom/gemius/sdk/GemiusSdk;", "init", "Landroid/content/Context;")
    noOp(
        "Lcom/gemius/sdk/Config;",
        "setDataProcessingConsentSource",
        "Lcom/gemius/sdk/usertracking/DataProcessingConsentSource;",
    )
}

/** All three Conviva init overloads do nothing, which leaves its client null. */
internal fun noOpConvivaInit() {
    noOp(CONVIVA, "init", "Landroid/content/Context;", "Ljava/lang/String;")
    noOp(CONVIVA, "init", "Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;")
    noOp(CONVIVA, "init", "Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;", SYSTEM_INTERFACE)
}

/** Conviva's process-observer provider reports started without registering the observer. */
internal fun convivaProcessLaunchProvider() {
    Fingerprint(
        definingClass = "Lcom/conviva/platforms/android/ProcessLaunchProvider;",
        name = "onCreate",
        returnType = "Z",
        parameters = listOf(),
    ).method.returnEarly(true)
}
