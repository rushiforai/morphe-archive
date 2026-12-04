package app.template.patches.monefy.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Sentry's SentryAndroid.init(Context, ILogger, OptionsConfiguration): the single static entry that
 * SentryInitProvider.onCreate reaches (through the 2-argument overload); the app's own code never
 * calls it. The class is R8-renamed (io.sentry.android.core.y1 in 1.23.4), the SDK's own log
 * string stays.
 */
internal object SentryAndroidInitFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    filters = listOf(string("Fatal error during SentryAndroid.init(...)")),
)
