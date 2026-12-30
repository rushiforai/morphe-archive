package app.template.patches.yahoosports.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_YAHOO_SPORTS
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches
import com.android.tools.smali.dexlib2.AccessFlags

private const val PATCH = "Disable telemetry"
internal const val YAHOO_ANALYTICS_PACKAGE = "Lcom/oath/mobile/analytics/"
internal const val TIMED_EVENT = "evtimed"
internal const val EVENT_SEQUENCE_ID = "snpy_event_seq_id"
internal const val COMSCORE_ANALYTICS = "Lcom/comscore/Analytics;"
internal const val EMBRACE = "Lio/embrace/android/embracesdk/Embrace;"

// The forwarder that hands every logged event to Yahoo's uploader (12.31.0: a0.c). App events, screen
// views, timed events and the app start / stop events all end here; login only logs through it.
internal object YahooEventForwarderFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string(EVENT_SEQUENCE_ID), string(TIMED_EVENT)),
    custom = { method, classDef -> classDef.type.startsWith(YAHOO_ANALYTICS_PACKAGE) && method.parameterTypes.size == 1 },
)

// Embrace (crash and performance reports): its only start; the app and the SDK's own start hook both call it.
internal object EmbraceStartFingerprint : Fingerprint(
    definingClass = EMBRACE,
    name = "start",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = PATCH,
    description = "Disables analytics, tracking and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_YAHOO_SPORTS)

    execute {
        // 1. Yahoo's own analytics: no event reaches the uploader.
        YahooEventForwarderFingerprint.method.returnEarly()

        // 2. comScore: every static void (start, the view and hidden events, ...) returns at once.
        // getConfiguration stays; the app null-checks the publisher configuration it asks for.
        val comScore = mutableClassDefByOrNull(COMSCORE_ANALYTICS)
            ?: throw PatchException("$PATCH: $COMSCORE_ANALYTICS not found")
        val events = comScore.methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.implementation != null && it.name != "<clinit>"
        }
        if (events.none { it.name == "start" }) throw PatchException("$PATCH: no concrete $COMSCORE_ANALYTICS->start")
        events.forEach { it.returnEarly() }

        // 3. Embrace never starts; its calls before a start are no-ops in the SDK.
        EmbraceStartFingerprint.method.returnEarly()

        // 4. Firebase Analytics reads as deactivated. The app has no other Firebase reporting SDK.
        forceFirebaseManifestSwitches(
            app = "Yahoo Sports",
            analytics = true,
            crashlytics = false,
            sessions = false,
            performance = false,
        )
    }
}
