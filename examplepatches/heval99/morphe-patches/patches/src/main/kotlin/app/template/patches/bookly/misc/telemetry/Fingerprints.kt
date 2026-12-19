package app.template.patches.bookly.misc.telemetry

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// Crashlytics' DataCollectionArbiter.isAutomaticDataCollectionEnabled(): the arbiter's only no-arg
// boolean instance method, synchronized. R8 stripped the "Crashlytics automatic data collection "
// log line the shared helper searches for, but kept the class name.
internal object CrashlyticsDataCollectionFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/internal/common/DataCollectionArbiter;",
    returnType = "Z",
    parameters = listOf(),
    custom = { method, _ ->
        AccessFlags.DECLARED_SYNCHRONIZED.isSet(method.accessFlags) &&
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.implementation != null
    },
)

// Superwall's EventsQueue.addIfAllowed(EventData, Trackable): buffers a tracked event for the batched
// upload, or returns false when the SDK's tracking behaviour does not allow it. Kept library names.
internal object SuperwallEnqueueFingerprint : Fingerprint(
    definingClass = "Lcom/superwall/sdk/storage/EventsQueue;",
    name = "addIfAllowed",
    returnType = "Z",
    parameters = listOf(
        "Lcom/superwall/sdk/models/events/EventData;",
        "Lcom/superwall/sdk/analytics/internal/trackable/Trackable;",
    ),
)
