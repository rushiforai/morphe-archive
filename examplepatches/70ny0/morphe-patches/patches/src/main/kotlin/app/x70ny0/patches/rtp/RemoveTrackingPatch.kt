package app.x70ny0.patches.rtp

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.rtpcommon.convivaProcessLaunchProvider
import app.x70ny0.patches.rtpcommon.noOpConvivaInit
import app.x70ny0.patches.rtpcommon.noOpGemiusInit
import app.x70ny0.patches.shared.noOp
import app.x70ny0.patches.shared.returnNull

// Tracking removal for RTP Play TV: Gemius, Conviva
// and the app's SSO telemetria gate. Conviva analytics builders return null, so the two playback
// activities' setPlayer / reportPlaybackRequested calls on those (now null) objects are removed.
//
// Non-obfuscated SDK classes are matched by name. The app's own obfuscated helpers (uf/a, ag/w)
// are referenced by their 1.0.70 names, matching the pinned target.

private const val CONVIVA = "Lcom/conviva/sdk/ConvivaAnalytics;"
private const val CONVIVA_VIDEO = "Lcom/conviva/sdk/ConvivaVideoAnalytics;"

@Suppress("unused")
val removeTrackingPatch = patch(
    name = "Remove tracking",
    description = "Disables the Gemius and Conviva analytics SDKs and the app's SSO telemetry, so " +
        "no audience, playback or usage tracking is initialised or sent.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_TV)

    execute {
        fun removeCall(definingClass: String, callClass: String, callName: String) {
            val fp = Fingerprint(
                definingClass = definingClass,
                filters = listOf(methodCall(definingClass = callClass, name = callName)),
            )
            fp.method.removeInstruction(fp.instructionMatches.single().index)
        }

        // Gemius.
        noOpGemiusInit()

        // The app's Gemius config and AudienceEvent send wrappers (obfuscated, pinned to 1.0.70).
        noOp("Luf/a;", "a")
        noOp("Luf/a;", "b", "Ljava/lang/String;")

        // Conviva: never initialise, report or configure.
        noOpConvivaInit()
        noOp(CONVIVA, "configureExistingClient", "Lcom/conviva/sdk/ClientAPI;")
        noOp(CONVIVA, "release")
        noOp(CONVIVA, "reportAppBackgrounded")
        noOp(CONVIVA, "reportAppForegrounded")
        noOp(CONVIVA, "reportAppEvent", "Ljava/lang/String;", "Ljava/util/Map;")
        noOp(CONVIVA, "setDeviceInfo", "Ljava/util/Map;")
        noOp(CONVIVA, "setUserPreferenceForDataCollection", "Ljava/util/Map;")
        noOp(CONVIVA, "setUserPreferenceForDataDeletion", "Ljava/util/Map;")

        // Conviva analytics builders return null.
        returnNull(CONVIVA, "buildVideoAnalytics", CONVIVA_VIDEO, "Landroid/content/Context;")
        returnNull(
            CONVIVA,
            "buildAdAnalytics",
            "Lcom/conviva/sdk/ConvivaAdAnalytics;",
            "Landroid/content/Context;",
            CONVIVA_VIDEO,
        )

        // Conviva process-observer provider: report started without registering the observer.
        convivaProcessLaunchProvider()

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
