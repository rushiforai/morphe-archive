package app.x70ny0.patches.rtpmobile

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.x70ny0.patches.rtpcommon.convivaProcessLaunchProvider
import app.x70ny0.patches.rtpcommon.noOpConvivaInit
import app.x70ny0.patches.rtpcommon.noOpGemiusInit

// Stops every always-on tracker in the mobile app: Gemius (both the SDK and the Audience event
// path), Conviva and Chartbeat. None is initialised or sent.
//
//   - Conviva: init is a no-op across all three overloads, which leaves its client null. The
//     analytics objects are left in place (not nulled), so the playback screens that report to
//     them keep working, they just report into an SDK that was never configured and the reports
//     are dropped. Its class and method names are not obfuscated.
//   - Gemius: GemiusSdk.init is a no-op, but the app also sends audience hits through a separate
//     path, pt.rtp.play.utils.q, which builds a Gemius AudienceEvent directly and posts it. That
//     wrapper is the only caller of AudienceEvent, so its two methods are no-ops.
//   - Chartbeat: the app drives it only through pt.rtp.play.utils.c, the only caller of the
//     Chartbeat Tracker, so its three methods are no-ops.
//
// The app wrappers q and c are obfuscated, pinned to 2.0.75. The app's SSO telemetry and Firebase
// are handled elsewhere: Firebase by the collection flags in the Remove Firebase patch, and SSO
// telemetry only runs for a signed-in account, which a guest never is.
@Suppress("unused")
val removeTrackingPatch = patch(
    name = "Remove tracking",
    description = "Stops the Gemius, Conviva and Chartbeat analytics from initialising or sending, " +
        "so no audience, playback or usage tracking leaves the device.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_MOBILE)

    execute {
        fun noOpVoid(definingClass: String, name: String, parameters: List<String>) =
            Fingerprint(
                definingClass = definingClass,
                name = name,
                returnType = "V",
                parameters = parameters,
            ).method.returnEarly()

        // Gemius never initialises.
        noOpGemiusInit()

        // Conviva never initialises, across all three init overloads.
        noOpConvivaInit()

        // Conviva's process-observer provider reports started without registering the observer.
        convivaProcessLaunchProvider()

        // Gemius Audience: the app's only AudienceEvent builder and sender does nothing.
        noOpVoid("Lpt/rtp/play/utils/q;", "a", listOf())
        noOpVoid("Lpt/rtp/play/utils/q;", "b", listOf("Ljava/lang/String;"))

        // Chartbeat: the app's only Chartbeat wrapper does nothing.
        noOpVoid("Lpt/rtp/play/utils/c;", "a", listOf())
        noOpVoid("Lpt/rtp/play/utils/c;", "b", listOf("Ljava/lang/String;"))
        noOpVoid("Lpt/rtp/play/utils/c;", "c", listOf("Ljava/lang/String;", "Ljava/lang/String;"))
    }
}
