package app.x70ny0.patches.rtp

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

// Tracking removal for RTP Play TV: Gemius, Conviva
// and the app's SSO telemetria gate. Conviva analytics builders return null, so the two playback
// activities' setPlayer / reportPlaybackRequested calls on those (now null) objects are removed.
//
// Non-obfuscated SDK classes are matched by name. The app's own obfuscated helpers (uf/a, ag/w)
// are referenced by their 1.0.70 names, matching the pinned target.

private const val RETURN_NULL = "const/4 v0, 0x0\nreturn-object v0"

private const val CONVIVA = "Lcom/conviva/sdk/ConvivaAnalytics;"
private const val CONVIVA_VIDEO = "Lcom/conviva/sdk/ConvivaVideoAnalytics;"

@Suppress("unused")
val removeTrackingPatch = patch(
    name = "Remove tracking SDKs",
    description = "Disables the Gemius and Conviva analytics SDKs and the app's SSO telemetry, so " +
        "no audience, playback or usage tracking is initialised or sent.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_TV)

    execute {
        fun noOpVoid(definingClass: String, name: String, parameters: List<String>) =
            Fingerprint(
                definingClass = definingClass,
                name = name,
                returnType = "V",
                parameters = parameters,
            ).method.returnEarly()

        fun returnNull(definingClass: String, name: String, parameters: List<String>, returnType: String) =
            Fingerprint(
                definingClass = definingClass,
                name = name,
                returnType = returnType,
                parameters = parameters,
            ).method.addInstructions(0, RETURN_NULL)

        fun removeCall(definingClass: String, callClass: String, callName: String) {
            val fp = Fingerprint(
                definingClass = definingClass,
                filters = listOf(methodCall(definingClass = callClass, name = callName)),
            )
            fp.method.removeInstruction(fp.instructionMatches.first().index)
        }

        // Gemius.
        noOpVoid("Lcom/gemius/sdk/GemiusSdk;", "init", listOf("Landroid/content/Context;"))
        noOpVoid(
            "Lcom/gemius/sdk/Config;",
            "setDataProcessingConsentSource",
            listOf("Lcom/gemius/sdk/usertracking/DataProcessingConsentSource;"),
        )

        // The app's Gemius config and AudienceEvent send wrappers (obfuscated, pinned to 1.0.70).
        noOpVoid("Luf/a;", "a", listOf())
        noOpVoid("Luf/a;", "b", listOf("Ljava/lang/String;"))

        // Conviva: never initialise, report or configure.
        noOpVoid(CONVIVA, "init", listOf("Landroid/content/Context;", "Ljava/lang/String;"))
        noOpVoid(CONVIVA, "init", listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;"))
        noOpVoid(
            CONVIVA,
            "init",
            listOf(
                "Landroid/content/Context;",
                "Ljava/lang/String;",
                "Ljava/util/Map;",
                "Lcom/conviva/api/system/SystemInterface;",
            ),
        )
        noOpVoid(CONVIVA, "configureExistingClient", listOf("Lcom/conviva/sdk/ClientAPI;"))
        noOpVoid(CONVIVA, "release", listOf())
        noOpVoid(CONVIVA, "reportAppBackgrounded", listOf())
        noOpVoid(CONVIVA, "reportAppForegrounded", listOf())
        noOpVoid(CONVIVA, "reportAppEvent", listOf("Ljava/lang/String;", "Ljava/util/Map;"))
        noOpVoid(CONVIVA, "setDeviceInfo", listOf("Ljava/util/Map;"))
        noOpVoid(CONVIVA, "setUserPreferenceForDataCollection", listOf("Ljava/util/Map;"))
        noOpVoid(CONVIVA, "setUserPreferenceForDataDeletion", listOf("Ljava/util/Map;"))

        // Conviva analytics builders return null.
        returnNull(CONVIVA, "buildVideoAnalytics", listOf("Landroid/content/Context;"), CONVIVA_VIDEO)
        returnNull(
            CONVIVA,
            "buildAdAnalytics",
            listOf("Landroid/content/Context;", CONVIVA_VIDEO),
            "Lcom/conviva/sdk/ConvivaAdAnalytics;",
        )

        // Conviva process-observer provider: report started without registering the observer.
        Fingerprint(
            definingClass = "Lcom/conviva/platforms/android/ProcessLaunchProvider;",
            name = "onCreate",
            returnType = "Z",
            parameters = listOf(),
        ).method.returnEarly(true)

        // The app's own telemetry send wrappers (uf/a above) are already no-ops, so no SSO
        // telemetry leaves the device regardless of the login state. The login gate ag/w.x() is
        // set to true by the local guest account patch, so it is not touched here.

        // The now-null Conviva video analytics is no longer touched during playback.
        removeCall("Lpt/rtp/play/PlaybackActivity;", CONVIVA_VIDEO, "setPlayer")
        removeCall("Lpt/rtp/play/PlaybackActivity;", CONVIVA_VIDEO, "reportPlaybackRequested")
        removeCall("Lpt/rtp/play/PlaybackStreamActivity;", CONVIVA_VIDEO, "setPlayer")
        removeCall("Lpt/rtp/play/PlaybackStreamActivity;", CONVIVA_VIDEO, "reportPlaybackRequested")
    }
}
