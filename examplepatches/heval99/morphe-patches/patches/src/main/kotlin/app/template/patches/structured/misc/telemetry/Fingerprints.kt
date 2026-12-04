package app.template.patches.structured.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal const val ARRAY_LIST = "Ljava/util/ArrayList;"

/**
 * The PostHog event upload ("posthog-java"; only its data classes keep their names): a void
 * method taking the queued events as an ArrayList and POSTing them to <host>/batch. It throws on
 * an HTTP error and returns normally on success, so a skipped call counts as "uploaded" and the
 * queue drops the events. The "/batch" path is the anchor; the class is R8-renamed.
 */
internal object PostHogBatchUploadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(ARRAY_LIST),
    filters = listOf(string("/batch")),
)

/**
 * Sentry's SentryAndroid.init(Context, ILogger, OptionsConfiguration): the single static entry
 * that both SentryInitProvider.onCreate and the app's Application.onCreate call. The class is
 * R8-renamed in this build, the two log strings are the SDK's own and stay.
 */
internal object SentryAndroidInitFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    filters = listOf(string("Fatal error during SentryAndroid.init(...)")),
)
