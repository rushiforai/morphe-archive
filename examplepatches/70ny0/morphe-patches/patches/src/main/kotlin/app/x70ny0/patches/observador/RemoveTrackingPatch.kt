package app.x70ny0.patches.observador

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.x70ny0.patches.shared.APPLICATION
import app.x70ny0.patches.shared.CONTEXT
import app.x70ny0.patches.shared.PROMISE
import app.x70ny0.patches.shared.READABLE_MAP
import app.x70ny0.patches.shared.STRING
import app.x70ny0.patches.shared.accessesField
import app.x70ny0.patches.shared.indexOfOnly
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.method
import app.x70ny0.patches.shared.noOp
import app.x70ny0.patches.shared.resolveNull
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val TELEMETRY = "Lapp/x70ny0/extension/observador/Telemetry;"

private const val NETWORKING_MODULE = "Lcom/facebook/react/modules/network/NetworkingModule;"
private const val OK_HTTP_CLIENT = "Lokhttp3/OkHttpClient;"
private const val REACT_CONTEXT = "Lcom/facebook/react/bridge/ReactApplicationContext;"

private const val SENTRY_MODULE = "Lio/sentry/react/RNSentryModule;"
private const val CHARTBEAT_TRACKER = "Lcom/chartbeat/androidsdk/Tracker;"
private const val GEMIUS_EVENT = "Lcom/gemius/sdk/audience/AudienceEvent;"
private const val GEMIUS_MODULE = "Lpt/observador/mobile/android/modules/GemiusModule;"
private const val ACRA = "Lorg/acra/ACRA;"

// Sentry auto-init providers and the ACRA crash sender components are removed. Chartbeat and
// Gemius have no manifest components, they start from code and are stopped below.
private val trackingManifestPatch = manifestPatch(
    remove = setOf(
        "io.sentry.android.core.SentryInitProvider",
        "io.sentry.android.core.SentryPerformanceProvider",
        "io.sentry.ndk.SentryNdkPreloadProvider",
        "io.sentry.auto-init",
        "org.acra.sender.LegacySenderService",
        "org.acra.sender.JobSenderService",
        "org.acra.attachment.AcraContentProvider",
    ),
)

@Suppress("unused")
val removeTrackingPatch = patch(
    name = "Remove tracking",
    description = "Stops Sentry, Chartbeat audience measurement, Gemius audience measurement and " +
        "ACRA crash reporting from starting, and drops the app's analytics beacons before they " +
        "leave the device.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OBSERVADOR)

    extendWith(EXTENSION)

    dependsOn(trackingManifestPatch)

    execute {
        // Sentry: The native SDK init from JavaScript resolves with null and starts nothing.
        resolveNull(SENTRY_MODULE, "initNativeSdk", READABLE_MAP, PROMISE)

        // Chartbeat. The tracker never initializes, so the static calls the React bridge makes
        // are no-ops too, instead of throwing on an uninitialized tracker.
        noOp(CHARTBEAT_TRACKER, "setupTracker", STRING, STRING, CONTEXT)
        noOp(CHARTBEAT_TRACKER, "setupTracker", STRING, STRING, CONTEXT, "Z")
        noOp(CHARTBEAT_TRACKER, "setAuthors", "Ljava/util/Collection;")
        noOp(CHARTBEAT_TRACKER, "setSections", "Ljava/util/Collection;")
        noOp(CHARTBEAT_TRACKER, "setAuthors", STRING)
        noOp(CHARTBEAT_TRACKER, "setSections", STRING)
        noOp(CHARTBEAT_TRACKER, "setPushReferrer", STRING)
        noOp(CHARTBEAT_TRACKER, "setUserAnonymous")
        noOp(CHARTBEAT_TRACKER, "setUserLoggedIn")
        noOp(CHARTBEAT_TRACKER, "setUserPaid")
        noOp(CHARTBEAT_TRACKER, "trackView", CONTEXT, STRING, STRING)
        noOp(CHARTBEAT_TRACKER, "trackView", CONTEXT, STRING, STRING, "I", "I", "I", "I")
        noOp(CHARTBEAT_TRACKER, "userInteracted")

        // Gemius. The native module starts the SDK from its constructor and sends events from a
        // handler; stopping setup and both event entry points keeps the SDK out of the process.
        noOp(GEMIUS_MODULE, "initializeSdk")
        noOp(GEMIUS_MODULE, "sendEvent", STRING, STRING)
        noOp(GEMIUS_EVENT, "sendEvent")

        // ACRA. tn0 and un0 are the obfuscated ACRA config classes (pinned to 4.12.3).
        noOp(ACRA, "init", APPLICATION)
        noOp(ACRA, "init", APPLICATION, "Ltn0;")
        noOp(ACRA, "init", APPLICATION, "Ltn0;", "Z")
        noOp(ACRA, "init", APPLICATION, "Lun0;")
        noOp(ACRA, "init", APPLICATION, "Lun0;", "Z")

        // The React Native OkHttp client drops analytics beacons. This is a separate wrap from the
        // Local access interceptor so either switch can be turned off on its own.
        method(
            NETWORKING_MODULE,
            "<init>",
            "V",
            REACT_CONTEXT,
            STRING,
            OK_HTTP_CLIENT,
            "Ljava/util/List;",
        ).apply {
            val store = indexOfOnly("write of client") { it.accessesField(NETWORKING_MODULE, "client") }
            val client = getInstruction<TwoRegisterInstruction>(store).registerA
            addInstructionsAtControlFlowLabel(
                store,
                """
                    invoke-static { v$client }, $TELEMETRY->wrap($OK_HTTP_CLIENT)$OK_HTTP_CLIENT
                    move-result-object v$client
                """.trimIndent(),
            )
        }
    }
}
